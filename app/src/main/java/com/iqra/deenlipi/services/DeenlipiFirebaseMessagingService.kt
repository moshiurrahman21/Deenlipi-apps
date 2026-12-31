package com.iqra.deenlipi.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.iqra.deenlipi.MainActivity
import com.iqra.deenlipi.R

/**
 * Receives free Firebase Cloud Messaging (FCM) topic broadcasts for the user's connected Mosque
 * (topic format: mosque_<lowercase_code>) and displays a clean Bengali notification.
 */
class DeenlipiFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Re-subscribe to active mosque topic if connected
        val activeCode = MosqueCloudRepository.getConnectedMosqueCode(applicationContext)
        if (activeCode.isNotBlank()) {
            MosqueCloudRepository.subscribeMosqueTopic(activeCode)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "রিজালুল ফজর · মসজিদ নোটিশ"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: return
        showMosqueNoticeNotification(applicationContext, title, body)
    }

    companion object {
        const val CHANNEL_ID_MOSQUE_NOTICES = "deenlipi_mosque_notices"

        fun showMosqueNoticeNotification(context: Context, title: String, body: String) {
            runCatching {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val channel = NotificationChannel(
                        CHANNEL_ID_MOSQUE_NOTICES,
                        "মসজিদ কমিউনিটি নোটিশ",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "ইমাম সাহেব ও মসজিদ প্রতিনিধির জরুরি ফজর ঘোষণা"
                    }
                    nm.createNotificationChannel(channel)
                }

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("shortcut_destination", "dawah_hub")
                }
                val pi = PendingIntent.getActivity(
                    context,
                    4401,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notif = NotificationCompat.Builder(context, CHANNEL_ID_MOSQUE_NOTICES)
                    .setSmallIcon(R.drawable.ic_notification_deenlipi)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(pi)
                    .build()

                nm.notify((System.currentTimeMillis() and 0x7FFF).toInt() + 4400, notif)
            }
        }
    }
}
