package com.iqra.deenlipi.services

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Real-time, validated Internet Connectivity observer.
 * Explicitly verifies NET_CAPABILITY_INTERNET and NET_CAPABILITY_VALIDATED so Wi-Fi/cellular
 * connections without actual internet access are accurately reported as Offline rather than Online.
 * Never returns optimistic `true` on security or platform lookup errors.
 */
object NetworkConnectivityObserver {

    const val OFFLINE_BENGALI_MESSAGE =
        "ইন্টারনেট সংযোগ নেই। দয়া করে মোবাইল ডাটা বা ওয়াই-ফাই চালু করে আবার চেষ্টা করুন।"

    internal fun hasValidatedInternetCapabilities(caps: NetworkCapabilities?): Boolean {
        if (caps == null) return false
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        if (!hasInternet) return false
        val hasValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val hasTransport = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        return hasValidated && hasTransport
    }

    @Suppress("DEPRECATION")
    fun isInternetConnected(context: Context): Boolean {
        return runCatching {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE)
                as? ConnectivityManager ?: return false
            val activeNetwork = cm.activeNetwork
            if (activeNetwork != null) {
                val caps = cm.getNetworkCapabilities(activeNetwork)
                return hasValidatedInternetCapabilities(caps)
            }
            false
        }.getOrDefault(false)
    }

    fun observeIsConnected(context: Context): Flow<Boolean> = callbackFlow {
        val appContext = context.applicationContext
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            trySend(false)
            awaitClose { }
            return@callbackFlow
        }

        trySend(isInternetConnected(appContext))

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val caps = runCatching { cm.getNetworkCapabilities(network) }.getOrNull()
                trySend(hasValidatedInternetCapabilities(caps) || isInternetConnected(appContext))
            }

            override fun onLost(network: Network) {
                trySend(isInternetConnected(appContext))
            }

            override fun onUnavailable() {
                trySend(false)
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(hasValidatedInternetCapabilities(networkCapabilities))
            }
        }

        val registered = runCatching {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(request, callback)
            true
        }.getOrDefault(false)

        if (!registered) {
            trySend(isInternetConnected(appContext))
        }

        awaitClose {
            if (registered) {
                runCatching { cm.unregisterNetworkCallback(callback) }
            }
        }
    }.distinctUntilChanged()
}
