package com.iqra.deenlipi.services

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

enum class LocationDetectMode {
    NETWORK,
    GPS
}

data class DetectedLocationResult(
    val latitude: Double,
    val longitude: Double,
    val nearestDistrictId: String,
    val nearestDistrictNameBn: String,
    val areaDisplayName: String,
    val mode: LocationDetectMode
)

/**
 * Clean Network & GPS location detector with reverse-geocoded locality/upazila naming
 * (e.g., "তাম্বুলখানা, ফরিদপুর") stored safely in SharedPreferences without altering Room schema.
 */
object LocationLookupService {

    private const val PREFS_NAME = "deenlipi_location_prefs"
    private const val KEY_CUSTOM_AREA_NAME = "custom_area_name_bn"

    fun saveAreaName(context: Context, areaName: String) {
        val clean = areaName.trim()
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_AREA_NAME, clean)
            .apply()
        PrayerTimesService.setResolvedCustomAreaName(clean.ifBlank { null })
    }

    fun getSavedAreaName(context: Context): String {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CUSTOM_AREA_NAME, "")
            ?.trim()
            .orEmpty()
    }

    fun clearSavedAreaName(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_CUSTOM_AREA_NAME)
            .apply()
        PrayerTimesService.setResolvedCustomAreaName(null)
    }

    fun syncCachedAreaToPrayerService(context: Context) {
        val saved = getSavedAreaName(context)
        PrayerTimesService.setResolvedCustomAreaName(saved.ifBlank { null })
    }

    fun hasLocationPermission(context: Context, mode: LocationDetectMode): Boolean {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return when (mode) {
            LocationDetectMode.NETWORK -> hasCoarse || hasFine
            LocationDetectMode.GPS -> hasFine || hasCoarse
        }
    }

    fun detectCurrentLocation(
        context: Context,
        mode: LocationDetectMode,
        scope: CoroutineScope,
        onSuccess: (DetectedLocationResult) -> Unit,
        onError: (String) -> Unit
    ) {
        val appContext = context.applicationContext
        val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (locationManager == null) {
            onError("লোকেশন সার্ভিস পাওয়া যায়নি। নিচ থেকে জেলা নির্বাচন করুন।")
            return
        }

        val hasFine = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) {
            onError("লোকেশন অনুমতি প্রয়োজন।")
            return
        }

        fun finalizeLocation(loc: Location) {
            scope.launch {
                val nearest = PrayerTimesService.findNearestDistrict(loc.latitude, loc.longitude)
                val areaLabel = withContext(Dispatchers.IO) {
                    resolveLocalityLabel(
                        context = appContext,
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        fallbackDistrictBn = nearest.nameBn
                    )
                }
                saveAreaName(appContext, areaLabel)
                onSuccess(
                    DetectedLocationResult(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        nearestDistrictId = nearest.id,
                        nearestDistrictNameBn = nearest.nameBn,
                        areaDisplayName = areaLabel,
                        mode = mode
                    )
                )
            }
        }

        val preferredProviders = when (mode) {
            LocationDetectMode.NETWORK -> buildList {
                add(LocationManager.NETWORK_PROVIDER)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
                if (hasFine) add(LocationManager.GPS_PROVIDER)
                add(LocationManager.PASSIVE_PROVIDER)
            }
            LocationDetectMode.GPS -> buildList {
                if (hasFine) add(LocationManager.GPS_PROVIDER)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
                add(LocationManager.NETWORK_PROVIDER)
                add(LocationManager.PASSIVE_PROVIDER)
            }
        }

        val lastKnown = try {
            preferredProviders.mapNotNull { provider ->
                runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
            }.maxByOrNull { it.time }
        } catch (_: SecurityException) {
            null
        }

        val isFreshEnough = lastKnown != null && (System.currentTimeMillis() - lastKnown.time) in 0L..(3L * 60_000L)
        if (isFreshEnough) {
            finalizeLocation(lastKnown!!)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val activeProvider = preferredProviders.firstOrNull { provider ->
                runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
            }
            if (activeProvider != null) {
                try {
                    locationManager.getCurrentLocation(
                        activeProvider,
                        null,
                        ContextCompat.getMainExecutor(appContext)
                    ) { fresh ->
                        when {
                            fresh != null -> finalizeLocation(fresh)
                            lastKnown != null -> finalizeLocation(lastKnown)
                            else -> onError(
                                if (mode == LocationDetectMode.GPS) {
                                    "জিপিএস সিগন্যাল পাওয়া যায়নি। ফোনের Location চালু করে খোলা জায়গায় চেষ্টা করুন অথবা নিচ থেকে জেলা বেছে নিন।"
                                } else {
                                    "নেটওয়ার্ক থেকে অবস্থান পাওয়া যায়নি। ইন্টারনেট ও Location চালু আছে কি না দেখুন।"
                                }
                            )
                        }
                    }
                    return
                } catch (_: SecurityException) {
                    // fall through to lastKnown
                } catch (_: Exception) {
                    // fall through to lastKnown
                }
            }
        }

        if (lastKnown != null) {
            finalizeLocation(lastKnown)
        } else {
            onError("বর্তমান অবস্থান পাওয়া যায়নি। ফোনের লোকেশন (GPS) চালু করুন বা নিচ থেকে জেলা নির্বাচন করুন।")
        }
    }

    /**
     * Resolves a concise human-readable local area name (e.g., "তাম্বুলখানা, ফরিদপুর" or "Tambulkhana")
     * using Android's platform Geocoder with clean offline fallback.
     */
    fun resolveLocalityLabel(
        context: Context,
        latitude: Double,
        longitude: Double,
        fallbackDistrictBn: String
    ): String {
        val isInsideBangladesh = latitude in 20.3..26.7 && longitude in 88.0..92.8
        if (!Geocoder.isPresent()) {
            return if (isInsideBangladesh) fallbackDistrictBn else "বর্তমান অবস্থান"
        }

        val localesToTry = listOf(Locale("bn", "BD"), Locale.ENGLISH)
        for (loc in localesToTry) {
            val resolved = runCatching {
                val geocoder = Geocoder(context, loc)
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                val addr = addresses?.firstOrNull()
                if (addr != null) {
                    formatBestAreaLabel(
                        subLocality = addr.subLocality,
                        locality = addr.locality,
                        subAdminArea = addr.subAdminArea,
                        adminArea = addr.adminArea,
                        fallbackDistrictBn = fallbackDistrictBn,
                        isInsideBangladesh = isInsideBangladesh
                    )
                } else null
            }.getOrNull()
            if (!resolved.isNullOrBlank()) return resolved
        }
        return if (isInsideBangladesh) fallbackDistrictBn else "বর্তমান অবস্থান"
    }

    internal fun formatBestAreaLabel(
        subLocality: String?,
        locality: String?,
        subAdminArea: String?,
        adminArea: String?,
        fallbackDistrictBn: String,
        isInsideBangladesh: Boolean
    ): String {
        val primary = listOf(subLocality, locality, subAdminArea, adminArea)
            .mapNotNull { it?.trim()?.takeIf { s -> s.isNotBlank() && !s.equals("Unnamed Road", ignoreCase = true) } }
            .firstOrNull()

        return when {
            primary.isNullOrBlank() -> if (isInsideBangladesh) fallbackDistrictBn else "বর্তমান অবস্থান"
            isInsideBangladesh && !primary.contains(fallbackDistrictBn, ignoreCase = true) && primary.length <= 20 ->
                "$primary, $fallbackDistrictBn"
            else -> primary
        }
    }
}
