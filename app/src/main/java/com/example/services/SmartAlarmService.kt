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

/**
 * Lifecycle states for single-trigger alarm architecture.
 * SCHEDULED -> RINGING -> DISMISSED
 * SCHEDULED -> MISSED (if overdue beyond grace period)
 */
enum class AlarmTriggerState {
    SCHEDULED,
    RINGING,
    DISMISSED,
    MISSED;

    companion object {
        fun fromString(value: String?): AlarmTriggerState =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: SCHEDULED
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
    const val EXTRA_TRIGGER_TOKEN = "dinlipi_extra_trigger_token"
    const val EXTRA_SCHEDULED_EPOCH = "dinlipi_extra_scheduled_epoch"
    const val CHANNEL_ID_ALARM = "dinlipi_smart_wake_alarm_v3"
    const val NOTIFICATION_ID_ALARM = 8800

    /**
     * Maximum grace period (15 minutes). If an alarm trigger arrives after this period,
     * it is transitioned directly to MISSED and will NOT play loud audio.
     */
    const val ALARM_DELIVERY_GRACE_PERIOD_MS = 15 * 60 * 1000L

    private const val PREFS_KEY_ACTIVE_RINGING_TOKEN = "active_ringing_token"
    private const val PREFS_KEY_STATE_PREFIX = "alarm_trigger_state_"
    private const val PREFS_KEY_EPOCH_PREFIX = "alarm_scheduled_epoch_"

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

    // -------------------------------------------------------------------------
    // Single-Trigger Lifecycle State Helpers
    // -------------------------------------------------------------------------

    fun makeTriggerToken(alarmId: String, scheduledEpochMs: Long): String =
        "${alarmId}_${scheduledEpochMs}"

    fun getTriggerState(context: Context, triggerToken: String): AlarmTriggerState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(PREFS_KEY_STATE_PREFIX + triggerToken, null)
        return AlarmTriggerState.fromString(raw)
    }

    fun setTriggerState(context: Context, triggerToken: String, state: AlarmTriggerState) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(PREFS_KEY_STATE_PREFIX + triggerToken, state.name).apply()
        Log.d(TAG, "Alarm state updated: $triggerToken -> $state")
    }

    fun getActiveRingingToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(PREFS_KEY_ACTIVE_RINGING_TOKEN, null)
    }

    private fun setActiveRingingToken(context: Context, token: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (token == null) {
            prefs.edit().remove(PREFS_KEY_ACTIVE_RINGING_TOKEN).apply()
        } else {
            prefs.edit().putString(PREFS_KEY_ACTIVE_RINGING_TOKEN, token).apply()
        }
    }

    fun setActiveAlarmForUi(alarm: SmartAlarmItem?) {
        _activeTriggeredAlarm.value = alarm
    }

    /**
     * Reconciles expired alarms on app startup or reboot.
     * If an alarm was in RINGING state from a past session or has been overdue for > 15m,
     * it is marked MISSED without starting audio.
     */
    fun reconcileExpiredAlarms(context: Context) {
        val appContext = context.applicationContext
        val activeToken = getActiveRingingToken(appContext)
        if (activeToken != null) {
            val isAudioPlaying = SmartAlarmAudioPlayer.isPlaying()
            if (!isAudioPlaying) {
                Log.i(TAG, "Reconciling stale ringing token on app startup: $activeToken -> MISSED")
                setTriggerState(appContext, activeToken, AlarmTriggerState.MISSED)
                setActiveRingingToken(appContext, null)
                if (_activeTriggeredAlarm.value != null) {
                    _activeTriggeredAlarm.value = null
                }
            }
        }
    }

    /**
     * Idempotently triggers an alarm.
     * Transitions state: SCHEDULED -> RINGING.
     * If already RINGING, DISMISSED, or MISSED, this operation is a safe NO-OP.
     * If overdue beyond grace period, transitions directly to MISSED without playing audio.
     *
     * @return true if alarm successfully transitioned to RINGING and started audio; false otherwise.
     */
    @Synchronized
    fun triggerAlarm(
        context: Context,
        alarm: SmartAlarmItem,
        triggerToken: String? = null,
        scheduledEpochMs: Long = 0L
    ): Boolean {
        val appContext = context.applicationContext
        val now = System.currentTimeMillis()
        val token = triggerToken ?: makeTriggerToken(alarm.id, if (scheduledEpochMs > 0L) scheduledEpochMs else now)

        val currentState = getTriggerState(appContext, token)

        // Idempotency check 1: Already actively ringing
        if (currentState == AlarmTriggerState.RINGING) {
            Log.d(TAG, "Alarm $token is already in RINGING state. Ignoring duplicate trigger request.")
            _activeTriggeredAlarm.value = alarm
            return false
        }

        // Idempotency check 2: Already dismissed or marked missed
        if (currentState == AlarmTriggerState.DISMISSED || currentState == AlarmTriggerState.MISSED) {
            Log.d(TAG, "Alarm $token has already transitioned to $currentState. Ignoring replay request.")
            return false
        }

        // Overdue check: If alarm trigger arrived beyond grace period (e.g. device was off for hours)
        if (scheduledEpochMs > 0L && now - scheduledEpochMs > ALARM_DELIVERY_GRACE_PERIOD_MS) {
            Log.w(TAG, "Alarm $token arrived overdue by ${(now - scheduledEpochMs) / 60000} minutes. Marking as MISSED without starting audio.")
            markAlarmMissed(appContext, token, alarm)
            return false
        }

        // Transition state to RINGING
        setTriggerState(appContext, token, AlarmTriggerState.RINGING)
        setActiveRingingToken(appContext, token)
        _activeTriggeredAlarm.value = alarm

        // 1. Start audio and vibration engine
        SmartAlarmAudioPlayer.startAlarm(appContext, token)

        // 2. Show high-priority alarm notification (compliant with Google Play policies)
        showAlarmNotification(appContext, alarm, token)

        Log.i(TAG, "Alarm successfully transitioned to RINGING: $token")
        return true
    }

    /**
     * Atomically marks an overdue alarm as MISSED.
     * Never plays loud audio.
     */
    fun markAlarmMissed(context: Context, triggerToken: String, alarm: SmartAlarmItem) {
        val appContext = context.applicationContext
        setTriggerState(appContext, triggerToken, AlarmTriggerState.MISSED)
        if (getActiveRingingToken(appContext) == triggerToken) {
            setActiveRingingToken(appContext, null)
        }
        if (_activeTriggeredAlarm.value?.id == alarm.id) {
            _activeTriggeredAlarm.value = null
        }
        cancelAlarmNotification(appContext)
        Log.i(TAG, "Alarm marked MISSED: $triggerToken")
    }

    /**
     * Completely stops ringing sound, cancels notification, and marks trigger state DISMISSED.
     * Idempotent: can be called multiple times safely.
     */
    @Synchronized
    fun dismissAlarm(context: Context, alarmId: String, triggerToken: String? = null) {
        val appContext = context.applicationContext
        val token = triggerToken ?: getActiveRingingToken(appContext) ?: makeTriggerToken(alarmId, System.currentTimeMillis())

        // Stop audio & vibration engine
        SmartAlarmAudioPlayer.stopAlarm(appContext)

        // Cancel notification
        cancelAlarmNotification(appContext)

        // Atomically mark trigger state as DISMISSED
        setTriggerState(appContext, token, AlarmTriggerState.DISMISSED)
        setActiveRingingToken(appContext, null)

        // Clear UI state
        if (_activeTriggeredAlarm.value?.id == alarmId || alarmId.isBlank()) {
            _activeTriggeredAlarm.value = null
        }

        Log.i(TAG, "Alarm successfully DISMISSED: $token")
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

            val scheduledEpoch = alarmCal.timeInMillis
            val triggerToken = makeTriggerToken(alarm.id, scheduledEpoch)

            // Register SCHEDULED state in persistent storage
            setTriggerState(context, triggerToken, AlarmTriggerState.SCHEDULED)

            val intent = Intent(ACTION_ALARM_TRIGGER).apply {
                setPackage(context.packageName)
                putExtra(EXTRA_ALARM_ID, alarm.id)
                putExtra(EXTRA_TRIGGER_TOKEN, triggerToken)
                putExtra(EXTRA_SCHEDULED_EPOCH, scheduledEpoch)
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

            // Policy audit: Check exact alarm permission on Android 12+ (API 31+)
            val canScheduleExact = ReminderService.canScheduleExactAlarms(context)

            if (canScheduleExact) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        val showIntent = Intent(context, com.example.MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(EXTRA_ALARM_ID, alarm.id)
                            putExtra(EXTRA_TRIGGER_TOKEN, triggerToken)
                            putExtra(EXTRA_SCHEDULED_EPOCH, scheduledEpoch)
                        }
                        val showPendingIntent = PendingIntent.getActivity(
                            context,
                            alarm.id.hashCode() + 30,
                            showIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
                        )
                        val clockInfo = AlarmManager.AlarmClockInfo(scheduledEpoch, showPendingIntent)
                        alarmManager.setAlarmClock(clockInfo, pendingIntent)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, scheduledEpoch, pendingIntent)
                    } else {
                        alarmManager.setExact(AlarmManager.RTC_WAKEUP, scheduledEpoch, pendingIntent)
                    }
                } catch (e: SecurityException) {
                    Log.w(TAG, "SecurityException scheduling exact alarm. Falling back to setAndAllowWhileIdle: ${e.message}")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, scheduledEpoch, pendingIntent)
                    } else {
                        alarmManager.set(AlarmManager.RTC_WAKEUP, scheduledEpoch, pendingIntent)
                    }
                }
            } else {
                Log.i(TAG, "Exact alarm permission not granted; using inexact idle alarm for ${alarm.id}")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, scheduledEpoch, pendingIntent)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, scheduledEpoch, pendingIntent)
                }
            }

            Log.i(TAG, "Scheduled alarm ${alarm.id} ($triggerToken) for ${alarmCal.time}")
        } catch (e: Exception) {
            Log.w(TAG, "Cannot set alarm: ${e.message}")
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

            // Also cancel legacy pending intent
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

    /**
     * Displays a high-priority alarm notification with sound and vibration.
     * Google Play Policy Compliance:
     * - Does NOT use Full-Screen Intent (avoids full-screen takeover).
     * - Uses setContentIntent so tapping opens the wake-up screen cleanly.
     * - Direct dismiss action button allows stopping the alarm from notification.
     */
    fun showAlarmNotification(context: Context, alarm: SmartAlarmItem, triggerToken: String? = null) {
        try {
            val appContext = context.applicationContext
            createNotificationChannelIfNeeded(appContext)

            val openIntent = Intent(appContext, com.example.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_ALARM_ID, alarm.id)
                if (triggerToken != null) {
                    putExtra(EXTRA_TRIGGER_TOKEN, triggerToken)
                }
                putExtra(ReminderService.EXTRA_NAV_FULLSCREEN, "wake_alarm_challenge")
            }
            val contentPendingIntent = PendingIntent.getActivity(
                appContext,
                alarm.id.hashCode() + 10,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )

            val dismissIntent = Intent(ACTION_DISMISS_ALARM).apply {
                setPackage(appContext.packageName)
                putExtra(EXTRA_ALARM_ID, alarm.id)
                if (triggerToken != null) {
                    putExtra(EXTRA_TRIGGER_TOKEN, triggerToken)
                }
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
                .setContentIntent(contentPendingIntent)
                .addAction(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    "অ্যালার্ম বন্ধ",
                    dismissPendingIntent
                )
                .addAction(
                    android.R.drawable.ic_media_play,
                    "ওয়েক-আপ স্ক্রিন",
                    contentPendingIntent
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

    /**
     * Configures notification channel for Smart Alarms.
     * Google Play Policy Compliance:
     * - Respects user's system DND settings (NO setBypassDnd(true)).
     * - Sound and vibration attributes are assigned to USAGE_ALARM.
     */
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
                    // DND Policy Compliance: Do NOT automatically bypass user system DND
                }
                notificationManager.createNotificationChannel(channel)
            }
        }
    }
}
