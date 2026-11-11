package com.example.services

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.MainActivity
import com.example.R
import com.example.config.AppConfig
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.data.HabitEntity
import com.example.data.HabitLogEntity
import com.example.data.RoutineEntity
import com.example.data.RoutineLogEntity
import com.example.data.TaskEntity
import com.example.data.DinlipiDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

data class PendingNudgeItem(
    val titleBn: String,
    val subtitleBn: String,
    val motivationalMessageBn: String,
    val targetTabIndex: Int // 1 = My Life, 2 = Amal, 3 = Progress (Review)
)

object ReminderService {

    const val CHANNEL_ID = "dinlipi_gentle_reminders"
    const val PRAYER_CHANNEL_ID = "dinlipi_prayer_reminders"
    const val ACTION_PRAYER_ALERT = "com.aistudio.dinlipi.ACTION_PRAYER_ALERT"
    const val ACTION_GARDEN_REMINDER = "com.aistudio.dinlipi.ACTION_GARDEN_REMINDER"
    const val ACTION_FOCUS_COMPLETED = "com.aistudio.dinlipi.ACTION_FOCUS_COMPLETED"
    const val GARDEN_NOTIF_ID = 3401
    const val FOCUS_NOTIF_ID = 3501
    const val FOCUS_BREAK_NOTIF_ID = 3502
    const val WELLBEING_LIMIT_NOTIF_ID = 3601

    val encouragingMessagesBn: List<String> = listOf(
        "আপনার কাজটি এখনও শেষ করেননি — একটু সময় বের করে শেষ করে ফেলুন।",
        "এখনও অল্প সময় বাকি আছে, দ্রুত শেষ করুন।",
        "ছোট একটি পদক্ষেপই আজকের জন্য যথেষ্ট। এখনই শুরু করুন।",
        "আজকের লক্ষ্যটি আপনার অপেক্ষায় আছে।",
        "আপনি পারবেন — আর একটু বাকি।"
    )

    fun pickMessage(seed: Int = (System.currentTimeMillis() / 60000L).toInt()): String {
        val index = (seed.mod(encouragingMessagesBn.size) + encouragingMessagesBn.size) % encouragingMessagesBn.size
        return encouragingMessagesBn[index]
    }

    /**
     * Checks if current Asia/Dhaka time falls within user's configured quiet hours (e.g. 22:00 - 05:00).
     */
    fun isWithinQuietHours(
        quietStart: String,
        quietEnd: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone)
        cal.timeInMillis = nowMillis
        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val startMinutes = parseTimeMinutes(quietStart) ?: (22 * 60)
        val endMinutes = parseTimeMinutes(quietEnd) ?: (5 * 60)

        return if (startMinutes <= endMinutes) {
            currentMinutes in startMinutes..endMinutes
        } else {
            // Crosses midnight (e.g. 22:00 to 05:00)
            currentMinutes >= startMinutes || currentMinutes <= endMinutes
        }
    }

    private fun parseTimeMinutes(hhmm: String): Int? {
        val parts = hhmm.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return h * 60 + m
    }

    /**
     * Computes the top pending item for the Home reminder banner and optional in-app overlay.
     */
    fun findTopPendingItem(
        todayDate: String,
        tasks: List<TaskEntity>,
        routines: List<RoutineEntity>,
        routineLogs: List<RoutineLogEntity>,
        habits: List<HabitEntity>,
        habitLogs: List<HabitLogEntity>
    ): PendingNudgeItem? {
        // 1. Must-Do or today's incomplete task
        val pendingTask = tasks
            .filter { !it.done && it.deadline <= todayDate }
            .sortedWith(
                compareBy<TaskEntity> {
                    when (it.priority) {
                        "MUST_DO" -> 0
                        "SHOULD_DO" -> 1
                        else -> 2
                    }
                }.thenBy { it.deadline }
            )
            .firstOrNull()

        if (pendingTask != null) {
            return PendingNudgeItem(
                titleBn = pendingTask.title,
                subtitleBn = "আজকের বাকি থাকা কাজ",
                motivationalMessageBn = pickMessage(pendingTask.title.hashCode()),
                targetTabIndex = 1
            )
        }

        // 2. Incomplete habit today
        val todayHabitLogs = habitLogs.filter { it.date == todayDate }.associateBy { it.habitId }
        val pendingHabit = habits.firstOrNull { habit ->
            (todayHabitLogs[habit.id]?.count ?: 0) < habit.dailyTarget
        }
        if (pendingHabit != null) {
            return PendingNudgeItem(
                titleBn = pendingHabit.title,
                subtitleBn = "আজকের আমল ও অভ্যাস",
                motivationalMessageBn = pickMessage(pendingHabit.title.hashCode()),
                targetTabIndex = 2
            )
        }

        // 3. Incomplete routine today
        val completedRoutineIds = routineLogs.filter { it.date == todayDate && it.completed }.map { it.routineId }.toSet()
        val pendingRoutine = routines.firstOrNull { it.id !in completedRoutineIds }
        if (pendingRoutine != null) {
            return PendingNudgeItem(
                titleBn = pendingRoutine.title,
                subtitleBn = "রুটিন (${BengaliFormat.formatTime24ToBn12(pendingRoutine.startTime)})",
                motivationalMessageBn = pickMessage(pendingRoutine.title.hashCode()),
                targetTabIndex = 1
            )
        }

        return null
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "${AppConfig.APP_NAME_BN} রিমাইন্ডার",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "রুটিন, কাজ ও দৈনিক আত্মসমালোচনার মৃদু রিমাইন্ডার"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun sendLocalNotification(
        context: Context,
        title: String,
        body: String,
        notificationId: Int = 1001
    ): Result<Unit> {
        if (!hasNotificationPermission(context)) {
            return Result.failure(IllegalStateException("নোটিফিকেশন অনুমতি দেওয়া হয়নি।"))
        }
        ensureNotificationChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("${AppConfig.APP_NAME_BN} · $title")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            Result.success(Unit)
        } catch (se: SecurityException) {
            Result.failure(se)
        }
    }

    fun ensurePrayerNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                PRAYER_CHANNEL_ID,
                "নামাজের ওয়াক্ত ও আমল",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "ফরজ নামাজের ওয়াক্ত, প্রস্তুতি ও সকাল-সন্ধ্যার আমল রিমাইন্ডার"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun sendPrayerNotification(
        context: Context,
        title: String,
        body: String,
        notificationId: Int = 3001
    ): Result<Unit> {
        if (!hasNotificationPermission(context)) {
            return Result.failure(IllegalStateException("নোটিফিকেশন অনুমতি দেওয়া হয়নি।"))
        }
        ensurePrayerNotificationChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, PRAYER_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("${AppConfig.APP_NAME_BN} · $title")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            Result.success(Unit)
        } catch (se: SecurityException) {
            Result.failure(se)
        }
    }

    fun syncPrayerReminders(context: Context, settings: AppSettingsEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        if (!settings.prayerNotifEnabled && !settings.prayerPrepNotifEnabled &&
            !settings.morningAmalNotifEnabled && !settings.eveningAmalNotifEnabled) {
            return
        }

        val now = System.currentTimeMillis()
        val schedule = PrayerTimesService.getPrayerSchedule(settings, now)

        val prayers = listOf(
            Triple("fajr", "ফজর", schedule.prayers.find { it.key == "fajr" }),
            Triple("dhuhr", "যোহর", schedule.prayers.find { it.key == "dhuhr" }),
            Triple("asr", "আসর", schedule.prayers.find { it.key == "asr" }),
            Triple("maghrib", "মাগরিব", schedule.prayers.find { it.key == "maghrib" }),
            Triple("isha", "এশা", schedule.prayers.find { it.key == "isha" })
        )

        val dayEpochs = PrayerTimesService.computeDayPrayerEpochs(now, settings)

        prayers.forEachIndexed { idx, (key, nameBn, prayerItem) ->
            val epoch = when (key) {
                "fajr" -> dayEpochs.fajrEpoch
                "dhuhr" -> dayEpochs.dhuhrEpoch
                "asr" -> dayEpochs.asrEpoch
                "maghrib" -> dayEpochs.maghribEpoch
                "isha" -> dayEpochs.ishaEpoch
                else -> 0L
            }

            // 1. Prayer start alarm
            if (settings.prayerNotifEnabled && epoch > now) {
                val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
                    action = ACTION_PRAYER_ALERT
                    putExtra("title", "$nameBn নামাজের ওয়াক্ত হয়েছে")
                    putExtra("body", "$nameBn নামাজের ওয়াক্ত শুরু হয়েছে (${prayerItem?.timeBn12 ?: ""})। নামাজে মনোযোগী হোন।")
                    putExtra("notifId", 3100 + idx)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    3100 + idx,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                try {
                    if (canScheduleExactAlarms(context)) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, epoch, pi)
                    } else {
                        alarmManager.set(AlarmManager.RTC_WAKEUP, epoch, pi)
                    }
                } catch (e: SecurityException) {
                    if (BuildConfig.DEBUG) e.printStackTrace()
                }
            }

            // 2. Prayer preparation alarm (e.g. 15 min before)
            val prepMinutes = settings.prayerPrepMinutesBefore.coerceIn(5, 30)
            val prepEpoch = epoch - (prepMinutes * 60_000L)
            if (settings.prayerPrepNotifEnabled && prepEpoch > now) {
                val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
                    action = ACTION_PRAYER_ALERT
                    putExtra("title", "$nameBn নামাজের প্রস্তুতি")
                    putExtra("body", "আর ${BengaliFormat.number(prepMinutes)} মিনিট পর $nameBn শুরু হবে। ওজু ও প্রস্তুতি সম্পন্ন করুন।")
                    putExtra("notifId", 3200 + idx)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    3200 + idx,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                try {
                    if (canScheduleExactAlarms(context)) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, prepEpoch, pi)
                    } else {
                        alarmManager.set(AlarmManager.RTC_WAKEUP, prepEpoch, pi)
                    }
                } catch (e: SecurityException) {
                    if (BuildConfig.DEBUG) e.printStackTrace()
                }
            }
        }

        // 3. Morning Amal Reminder (Fajr + 20 min)
        if (settings.morningAmalNotifEnabled) {
            val morningAmalEpoch = dayEpochs.fajrEpoch + (20 * 60_000L)
            if (morningAmalEpoch > now) {
                val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
                    action = ACTION_PRAYER_ALERT
                    putExtra("title", "সকালবেলার মাসনূন জিকির ও আমল")
                    putExtra("body", "ফজর পরবর্তী মাসনূন জিকির ও আমল দিয়ে দিনটি বরকতময় করুন।")
                    putExtra("notifId", 3301)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    3301,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                try {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, morningAmalEpoch, pi)
                } catch (e: SecurityException) {
                    if (BuildConfig.DEBUG) e.printStackTrace()
                }
            }
        }

        // 4. Evening Amal Reminder (Maghrib + 15 min)
        if (settings.eveningAmalNotifEnabled) {
            val eveningAmalEpoch = dayEpochs.maghribEpoch + (15 * 60_000L)
            if (eveningAmalEpoch > now) {
                val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
                    action = ACTION_PRAYER_ALERT
                    putExtra("title", "সন্ধ্যাবেলার মাসনূন জিকির ও আমল")
                    putExtra("body", "মাগরিব পরবর্তী মাসনূন জিকির, দোয়া ও দিনের আত্মপর্যালোচনা করুন।")
                    putExtra("notifId", 3302)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    3302,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                try {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, eveningAmalEpoch, pi)
                } catch (e: SecurityException) {
                    if (BuildConfig.DEBUG) e.printStackTrace()
                }
            }
        }
    }

    fun syncGardenReminder(context: Context, settings: AppSettingsEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_GARDEN_REMINDER
            putExtra("quietStart", settings.quietStart)
            putExtra("quietEnd", settings.quietEnd)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            GARDEN_NOTIF_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
        if (!settings.gardenReminderEnabled || !hasNotificationPermission(context)) return

        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(Calendar.HOUR_OF_DAY, 17)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        try {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pi
            )
        } catch (se: SecurityException) {
            if (BuildConfig.DEBUG) se.printStackTrace()
        }
    }

    fun scheduleFocusCompletionAlert(
        context: Context,
        targetEndWallMs: Long,
        sessionUuid: String,
        categoryTitleBn: String,
        settings: AppSettingsEntity,
        sessionPhase: String = FocusSessionPhase.FOCUS
    ) {
        cancelFocusCompletionAlert(context)
        val shouldNotify = if (FocusSessionPhase.isBreak(sessionPhase)) {
            settings.pomodoroBreakReminderEnabled
        } else {
            settings.focusCompletionNotifEnabled
        }
        if (!shouldNotify || !hasNotificationPermission(context)) return
        if (targetEndWallMs <= System.currentTimeMillis() + 1_000L) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_FOCUS_COMPLETED
            putExtra("sessionUuid", sessionUuid)
            putExtra("categoryTitleBn", categoryTitleBn)
            putExtra("sessionPhase", sessionPhase)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            FOCUS_NOTIF_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, targetEndWallMs, pi)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, targetEndWallMs, pi)
            }
        } catch (se: SecurityException) {
            if (BuildConfig.DEBUG) se.printStackTrace()
        }
    }

    /**
     * Gentle once-per-day screen-time awareness reminder. Respects user toggle,
     * POST_NOTIFICATIONS permission, quiet hours, and per-day deduplication.
     */
    fun sendWellbeingLimitNotification(
        context: Context,
        settings: AppSettingsEntity,
        dailyLimitMinutes: Int,
        todayDateKey: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (!settings.wellbeingEnabled || !settings.wellbeingLimitReminderEnabled) return false
        if (settings.wellbeingLastLimitNotifiedDate == todayDateKey) return false
        if (!hasNotificationPermission(context)) return false
        if (isWithinQuietHours(settings.quietStart, settings.quietEnd, nowMillis)) return false

        val limitText = BengaliFormat.number(dailyLimitMinutes)
        return sendLocalNotification(
            context = context,
            title = "দৈনিক স্ক্রিন-টাইম স্মরণ",
            body = "আজকের আনুমানিক স্ক্রিন ব্যবহার নির্ধারিত $limitText মিনিট সীমা অতিক্রম করেছে। চাইলে একটু বিরতি নিতে পারেন।",
            notificationId = WELLBEING_LIMIT_NOTIF_ID
        ).isSuccess
    }

    /**
     * Plays an optional calm sound / gentle vibration when a Focus or Break timer completes
     * in the foreground, without relying on background services or crashing on hardware restrictions.
     */
    fun playFocusCompletionCue(
        context: Context,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean
    ) {
        if (soundEnabled) {
            try {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                RingtoneManager.getRingtone(context, uri)?.play()
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) e.printStackTrace()
            }
        }
        if (vibrationEnabled) {
            try {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    manager?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                if (vibrator?.hasVibrator() == true) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(
                            VibrationEffect.createOneShot(220L, VibrationEffect.DEFAULT_AMPLITUDE)
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(220L)
                    }
                }
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) e.printStackTrace()
            }
        }
    }

    fun cancelFocusCompletionAlert(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_FOCUS_COMPLETED
        }
        val pi = PendingIntent.getBroadcast(
            context,
            FOCUS_NOTIF_ID,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    fun syncScheduledReminders(context: Context, settings: AppSettingsEntity) {
        syncPrayerReminders(context, settings)
        syncGardenReminder(context, settings)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = "com.aistudio.dinlipi.ACTION_REMINDER"
            putExtra("title", "আজকের লক্ষ্য ও রিভিউ")
            putExtra("body", pickMessage())
            putExtra("quietStart", settings.quietStart)
            putExtra("quietEnd", settings.quietEnd)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            2001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        if (!settings.reminderEnabled || !settings.systemNotifEnabled) return

        val intervalMillis = settings.reminderEveryMin.coerceAtLeast(15) * 60_000L
        val triggerAt = System.currentTimeMillis() + intervalMillis
        try {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                intervalMillis,
                pendingIntent
            )
        } catch (se: SecurityException) {
            // Protect against Android 12+ / 14+ restricted alarm exceptions
            if (BuildConfig.DEBUG) se.printStackTrace()
        }
    }
}

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        when (action) {
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.BOOT_COMPLETED",
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.intent.action.MY_PACKAGE_REPLACED" -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = DinlipiDatabase.getInstance(context.applicationContext)
                        val settings = db.dao().getSettingsOnce() ?: AppSettingsEntity()
                        ReminderService.syncScheduledReminders(context.applicationContext, settings)
                    } catch (e: Exception) {
                        if (BuildConfig.DEBUG) e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            "com.aistudio.dinlipi.ACTION_REMINDER" -> {
                val quietStart = intent.getStringExtra("quietStart") ?: "22:00"
                val quietEnd = intent.getStringExtra("quietEnd") ?: "05:00"
                if (ReminderService.isWithinQuietHours(quietStart, quietEnd)) {
                    return
                }
                val title = intent.getStringExtra("title") ?: "মৃদু স্মরণ"
                val body = intent.getStringExtra("body") ?: ReminderService.pickMessage()
                // Use fixed ID (2001) to update notification in-place and avoid duplicate notifications
                ReminderService.sendLocalNotification(context, title, body, 2001)
            }
            ReminderService.ACTION_PRAYER_ALERT -> {
                val title = intent.getStringExtra("title") ?: "নামাজের সময়"
                val body = intent.getStringExtra("body") ?: "নামাজের ওয়াক্ত হয়েছে"
                val notifId = intent.getIntExtra("notifId", 3001)
                ReminderService.sendPrayerNotification(context, title, body, notifId)
            }
            ReminderService.ACTION_GARDEN_REMINDER -> {
                val quietStart = intent.getStringExtra("quietStart") ?: "22:00"
                val quietEnd = intent.getStringExtra("quietEnd") ?: "05:00"
                if (ReminderService.isWithinQuietHours(quietStart, quietEnd)) {
                    return
                }
                ReminderService.sendLocalNotification(
                    context = context,
                    title = "আমার বাগান",
                    body = JannahGardenService.GARDEN_GENTLE_REMINDER_BN,
                    notificationId = ReminderService.GARDEN_NOTIF_ID
                )
            }
            ReminderService.ACTION_FOCUS_COMPLETED -> {
                val expectedUuid = intent.getStringExtra("sessionUuid")
                val categoryTitle = intent.getStringExtra("categoryTitleBn") ?: "ফোকাস"
                val phaseExtra = intent.getStringExtra("sessionPhase") ?: FocusSessionPhase.FOCUS
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val appContext = context.applicationContext
                        val db = DinlipiDatabase.getInstance(appContext)
                        val active = db.dao().getActiveFocusSessionOnce()
                        if (active != null &&
                            active.status == ActiveFocusStatus.RUNNING &&
                            (expectedUuid == null || active.sessionUuid == expectedUuid)
                        ) {
                            val actualPhase = active.sessionPhase.ifBlank { phaseExtra }
                            if (FocusSessionPhase.isBreak(actualPhase)) {
                                val breakTitle = if (actualPhase == FocusSessionPhase.LONG_BREAK) {
                                    "দীর্ঘ বিরতি সম্পন্ন"
                                } else {
                                    "বিরতি সম্পন্ন"
                                }
                                ReminderService.sendLocalNotification(
                                    context = appContext,
                                    title = breakTitle,
                                    body = "আপনার বিরতির সময় সম্পন্ন হয়েছে। চাইলে পরবর্তী ফোকাস সেশন শুরু করতে পারেন।",
                                    notificationId = ReminderService.FOCUS_BREAK_NOTIF_ID
                                )
                            } else {
                                ReminderService.sendLocalNotification(
                                    context = appContext,
                                    title = "ফোকাস সম্পন্ন",
                                    body = "আপনার $categoryTitle সেশনটি সম্পন্ন হয়েছে। আলহামদুলিল্লাহ, এখন অনুভূতি সংরক্ষণ করতে পারেন।",
                                    notificationId = ReminderService.FOCUS_NOTIF_ID
                                )
                            }
                        }
                    } catch (e: Exception) {
                        if (BuildConfig.DEBUG) e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
