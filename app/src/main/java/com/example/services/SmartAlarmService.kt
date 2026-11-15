package com.example.services

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.config.BengaliFormat
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import java.util.UUID

enum class AlarmCategory(val id: String, val titleBn: String, val tagBn: String) {
    WAKE_UP("WAKE_UP", "জাগ্রত অ্যালার্ম (Wake-up)", "জাগ্রত অ্যালার্ম"),
    PRAYER_REMINDER("PRAYER_REMINDER", "নামাজ রিমাইন্ডার (Prayer)", "নামাজ রিমাইন্ডার"),
    ROUTINE_REMINDER("ROUTINE_REMINDER", "রুটিন ও অভ্যাস (Routine)", "রুটিন রিমাইন্ডার"),
    CUSTOM_ALARM("CUSTOM_ALARM", "কাস্টম অ্যালার্ম (Custom)", "কাস্টম অ্যালার্ম"),
    SLEEP_SCHEDULE("SLEEP_SCHEDULE", "শয়নকাল ও ঘুম (Sleep)", "ঘুমের শিডিউল");

    companion object {
        fun fromId(id: String?): AlarmCategory =
            entries.find { it.id.equals(id, ignoreCase = true) } ?: WAKE_UP
    }
}

data class SmartAlarmItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val time24: String, // HH:mm
    val daysOfWeek: String = "1,2,3,4,5,6,7", // comma separated 1..7 (Mon..Sun)
    val isEnabled: Boolean = true,
    val isIslamicWakeUpDuaEnabled: Boolean = true,
    val isMathChallengeEnabled: Boolean = true,
    val ringtone: String = "STANDARD", // STANDARD, GENTLE_CHIME, BIRD_CALL
    val linkedRoutineId: String? = null,
    val category: String = "WAKE_UP"
) {
    fun activeDaysList(): List<Int> =
        daysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }

    fun formattedTimeBn(): String =
        BengaliFormat.formatTime24ToBn12(time24)

    fun categoryEnum(): AlarmCategory =
        AlarmCategory.fromId(category)
}

object SmartAlarmService {
    private const val TAG = "SmartAlarmService"
    private const val PREFS_NAME = "dinlipi_smart_alarms_prefs"
    private const val KEY_ALARMS_JSON = "saved_alarms_json"

    const val ACTION_ALARM_TRIGGER = "com.aistudio.dinlipi.ACTION_ALARM_TRIGGER"
    const val ACTION_DISMISS_ALARM = "com.aistudio.dinlipi.ACTION_DISMISS_ALARM"
    const val EXTRA_ALARM_ID = "dinlipi_extra_alarm_id"
    const val CHANNEL_ID_ALARM = "dinlipi_smart_wake_alarm_v3"
    const val NOTIFICATION_ID_ALARM = 8800

    const val WAKE_UP_DUA_ARABIC = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ"
    const val WAKE_UP_DUA_TRANSLITERATION = "আলহামদুলিল্লাহিল্লাজি আহইয়ানা বা'দা মা আমাতানা ওয়া ইলাইহিন নুশুর"
    const val WAKE_UP_DUA_MEANING = "সমস্ত প্রশংসা আল্লাহর জন্য, যিনি আমাদের মৃত্যুর (ঘুমের) পর পুনরায় জীবিত করলেন এবং তাঁর দিকেই সবার পুনরুত্থান।"
    const val WAKE_UP_DUA_SOURCE = "সহীহ বুখারী: ৬৩১২, সহীহ মুসলিম: ২৭১১"
    const val SUNNAH_FACE_WIPE_REMINDER = "ঘুম ভাঙার পর বসে দুই হাত দিয়ে মুখমণ্ডলে হাত বুলিয়ে ঘুমের রেশ দূর করা সুন্নাহ (সহীহ বুখারী: ১৮৩, সহীহ মুসলিম: ৭৬৩)।"

    private val _activeTriggeredAlarm = MutableStateFlow<SmartAlarmItem?>(null)
    val activeTriggeredAlarm = _activeTriggeredAlarm.asStateFlow()

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, SmartAlarmItem::class.java)
    private val adapter = moshi.adapter<List<SmartAlarmItem>>(listType)

    fun getDefaultAlarms(): List<SmartAlarmItem> = listOf(
        SmartAlarmItem(
            id = "fajr_wake_alarm",
            title = "ফজর ও ভোরের জাগ্রত অ্যালার্ম",
            time24 = "04:45",
            daysOfWeek = "1,2,3,4,5,6,7",
            isEnabled = true,
            isIslamicWakeUpDuaEnabled = true,
            isMathChallengeEnabled = true,
            ringtone = "STANDARD",
            category = "WAKE_UP"
        ),
        SmartAlarmItem(
            id = "tahajjud_wake_alarm",
            title = "তাহাজ্জুদ ও রাতের ইবাদত",
            time24 = "03:45",
            daysOfWeek = "1,2,3,4,5,6,7",
            isEnabled = false,
            isIslamicWakeUpDuaEnabled = true,
            isMathChallengeEnabled = true,
            ringtone = "GENTLE_CHIME",
            category = "WAKE_UP"
        ),
        SmartAlarmItem(
            id = "morning_adhkar_alarm",
            title = "সকালের মাসনুন জিকির ও রুটিন",
            time24 = "06:15",
            daysOfWeek = "1,2,3,4,5,6,7",
            isEnabled = false,
            isIslamicWakeUpDuaEnabled = false,
            isMathChallengeEnabled = false,
            ringtone = "STANDARD",
            category = "ROUTINE_REMINDER"
        ),
        SmartAlarmItem(
            id = "night_sleep_schedule_alarm",
            title = "সুন্নাহ শয়নকাল ও নীরব সময়",
            time24 = "22:15",
            daysOfWeek = "1,2,3,4,5,6,7",
            isEnabled = false,
            isIslamicWakeUpDuaEnabled = false,
            isMathChallengeEnabled = false,
            ringtone = "GENTLE_CHIME",
            category = "SLEEP_SCHEDULE"
        )
    )

    fun getAlarms(context: Context): List<SmartAlarmItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_ALARMS_JSON, null) ?: return getDefaultAlarms()
        return try {
            adapter.fromJson(json) ?: getDefaultAlarms()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse alarms: ${e.message}", e)
            getDefaultAlarms()
        }
    }

    fun saveAlarms(context: Context, alarms: List<SmartAlarmItem>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = adapter.toJson(alarms)
        prefs.edit().putString(KEY_ALARMS_JSON, json).apply()
    }

    fun upsertAlarm(context: Context, item: SmartAlarmItem) {
        val current = getAlarms(context).toMutableList()
        val index = current.indexOfFirst { it.id == item.id }
        if (index >= 0) {
            current[index] = item
        } else {
            current.add(item)
        }
        saveAlarms(context, current)
        scheduleAlarmExact(context, item)
    }

    fun toggleAlarm(context: Context, alarmId: String, isEnabled: Boolean) {
        val current = getAlarms(context).map {
            if (it.id == alarmId) it.copy(isEnabled = isEnabled) else it
        }
        saveAlarms(context, current)
        val target = current.find { it.id == alarmId }
        if (target != null) {
            if (isEnabled) {
                scheduleAlarmExact(context, target)
            } else {
                cancelAlarm(context, target)
            }
        }
    }

    fun deleteAlarm(context: Context, alarmId: String) {
        val current = getAlarms(context)
        val target = current.find { it.id == alarmId }
        if (target != null) {
            cancelAlarm(context, target)
        }
        val updated = current.filterNot { it.id == alarmId }
        saveAlarms(context, updated)
    }

    /**
     * Actively triggers alarm ringing, sound, vibration, notification, and wake-up challenge dialog.
     */
    fun triggerAlarm(context: Context, alarm: SmartAlarmItem) {
        _activeTriggeredAlarm.value = alarm
        SmartAlarmAudioPlayer.startAlarm(context, alarm.id)
        showAlarmNotification(context, alarm)
    }

    /**
     * Completely stops ringing sound, cancels notification, and dismisses wake-up screen.
     */
    fun dismissAlarm(context: Context, alarmId: String) {
        SmartAlarmAudioPlayer.stopAlarm(context)
        cancelAlarmNotification(context)
        if (_activeTriggeredAlarm.value?.id == alarmId || alarmId.isBlank()) {
            _activeTriggeredAlarm.value = null
        }
    }

    fun scheduleAlarmExact(context: Context, alarm: SmartAlarmItem) {
        if (!alarm.isEnabled) return
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val parts = alarm.time24.split(":")
            if (parts.size < 2) return
            val hour = parts[0].toIntOrNull() ?: return
            val minute = parts[1].toIntOrNull() ?: return

            val nowCal = Calendar.getInstance(BengaliFormat.dhakaTimeZone)
            val alarmCal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (alarmCal.before(nowCal)) {
                alarmCal.add(Calendar.DAY_OF_YEAR, 1)
            }

            val intent = Intent(ACTION_ALARM_TRIGGER).apply {
                setPackage(context.packageName)
                putExtra(EXTRA_ALARM_ID, alarm.id)
                putExtra("id", alarm.id)
                putExtra("title", alarm.title)
                putExtra("body", "${alarm.formattedTimeBn()} • ${WAKE_UP_DUA_TRANSLITERATION}")
                putExtra("type", "ALARM")
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val showIntent = Intent(context, com.example.MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(EXTRA_ALARM_ID, alarm.id)
                    putExtra(ReminderService.EXTRA_NAV_FULLSCREEN, "wake_alarm_challenge")
                }
                val showPendingIntent = PendingIntent.getActivity(
                    context,
                    alarm.id.hashCode() + 30,
                    showIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
                )
                val clockInfo = AlarmManager.AlarmClockInfo(alarmCal.timeInMillis, showPendingIntent)
                try {
                    alarmManager.setAlarmClock(clockInfo, pendingIntent)
                } catch (e: Exception) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmCal.timeInMillis, pendingIntent)
                    } else {
                        alarmManager.setExact(AlarmManager.RTC_WAKEUP, alarmCal.timeInMillis, pendingIntent)
                    }
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmCal.timeInMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, alarmCal.timeInMillis, pendingIntent)
            }
            Log.i(TAG, "Scheduled exact wake-up alarm ${alarm.id} for ${alarmCal.time}")
        } catch (e: Exception) {
            Log.w(TAG, "Cannot set exact alarm (permission or security check): ${e.message}")
        }
    }

    fun cancelAlarm(context: Context, alarm: SmartAlarmItem) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(ACTION_ALARM_TRIGGER).apply {
                setPackage(context.packageName)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )
            alarmManager.cancel(pendingIntent)

            // Also cancel legacy action pending intent if any
            val legacyIntent = Intent("com.aistudio.dinlipi.ACTION_REMINDER").apply {
                setPackage(context.packageName)
            }
            val legacyPendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id.hashCode(),
                legacyIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )
            alarmManager.cancel(legacyPendingIntent)

            // Dismiss active ringing if this alarm is currently ringing
            dismissAlarm(context, alarm.id)
        } catch (e: Exception) {
            Log.w(TAG, "Cannot cancel alarm: ${e.message}")
        }
    }

    fun showAlarmNotification(context: Context, alarm: SmartAlarmItem) {
        try {
            val appContext = context.applicationContext
            createNotificationChannelIfNeeded(appContext)

            val fullScreenIntent = Intent(appContext, com.example.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_ALARM_ID, alarm.id)
                putExtra(ReminderService.EXTRA_NAV_FULLSCREEN, "wake_alarm_challenge")
            }
            val fullScreenPendingIntent = PendingIntent.getActivity(
                appContext,
                alarm.id.hashCode() + 10,
                fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )

            val dismissIntent = Intent(ACTION_DISMISS_ALARM).apply {
                setPackage(appContext.packageName)
                putExtra(EXTRA_ALARM_ID, alarm.id)
            }
            val dismissPendingIntent = PendingIntent.getBroadcast(
                appContext,
                alarm.id.hashCode() + 20,
                dismissIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )

            val alarmSoundUri = RingtoneManager.getActualDefaultRingtoneUri(appContext, RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

            val notification = NotificationCompat.Builder(appContext, CHANNEL_ID_ALARM)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("⏰ ${alarm.title}")
                .setContentText("${alarm.formattedTimeBn()} • ${WAKE_UP_DUA_TRANSLITERATION}")
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText("${WAKE_UP_DUA_ARABIC}\n\n${WAKE_UP_DUA_TRANSLITERATION}\n\n“${WAKE_UP_DUA_MEANING}”")
                        .setSummaryText(alarm.formattedTimeBn())
                )
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSound(alarmSoundUri)
                .setOngoing(true)
                .setAutoCancel(false)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setContentIntent(fullScreenPendingIntent)
                .addAction(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    "অ্যালার্ম বন্ধ",
                    dismissPendingIntent
                )
                .addAction(
                    android.R.drawable.ic_media_play,
                    "ওয়েক-আপ স্ক্রিন",
                    fullScreenPendingIntent
                )
                .build()

            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID_ALARM, notification)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to show alarm notification: ${e.message}", e)
        }
    }

    fun cancelAlarmNotification(context: Context) {
        try {
            NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID_ALARM)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to cancel alarm notification: ${e.message}")
        }
    }

    fun createNotificationChannelIfNeeded(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = notificationManager.getNotificationChannel(CHANNEL_ID_ALARM)
            if (existing == null) {
                val audioAttributes = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build()
                val alarmSoundUri = RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

                val channel = NotificationChannel(
                    CHANNEL_ID_ALARM,
                    "স্মার্ট ওয়েক-আপ অ্যালার্ম (Smart Wake-up Alarm)",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "দিনলিপির স্মার্ট ওয়েক-আপ অ্যালার্ম, ঘুম ভাঙার দুআ ও সুন্নাহ রিমাইন্ডার"
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 1000, 600, 1000, 600, 1000)
                    setSound(alarmSoundUri, audioAttributes)
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                    setBypassDnd(true)
                }
                notificationManager.createNotificationChannel(channel)
            }
        }
    }
}
