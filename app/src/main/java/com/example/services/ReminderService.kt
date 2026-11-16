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
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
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
    val targetTabIndex: Int, // 1 = My Life, 2 = Amal, 3 = Progress (Review)
    val targetSubTabIndex: Int = 0
)

data class NotificationDeepLink(
    val tabIndex: Int? = null,
    val subTabIndex: Int? = null,
    val fullScreenRoute: String? = null
)

object ReminderService {

    const val CHANNEL_ID = "dinlipi_gentle_reminders"
    const val PRAYER_CHANNEL_ID = "dinlipi_prayer_reminders"
    const val ACTION_PRAYER_ALERT = "com.aistudio.dinlipi.ACTION_PRAYER_ALERT"
    const val ACTION_GARDEN_REMINDER = "com.aistudio.dinlipi.ACTION_GARDEN_REMINDER"
    const val ACTION_FOCUS_COMPLETED = "com.aistudio.dinlipi.ACTION_FOCUS_COMPLETED"
    const val EXTRA_NAV_TAB = "dinlipi_extra_nav_tab"
    const val EXTRA_NAV_SUBTAB = "dinlipi_extra_nav_subtab"
    const val EXTRA_NAV_FULLSCREEN = "dinlipi_extra_nav_fullscreen"
    const val GARDEN_NOTIF_ID = 3401
    const val FOCUS_NOTIF_ID = 3501
    const val FOCUS_BREAK_NOTIF_ID = 3502
    const val WELLBEING_LIMIT_NOTIF_ID = 3601

    fun extractNotificationDeepLink(intent: Intent?): NotificationDeepLink? {
        if (intent == null) return null
        val tab = if (intent.hasExtra(EXTRA_NAV_TAB)) intent.getIntExtra(EXTRA_NAV_TAB, -1).takeIf { it >= 0 } else null
        val subTab = if (intent.hasExtra(EXTRA_NAV_SUBTAB)) intent.getIntExtra(EXTRA_NAV_SUBTAB, -1).takeIf { it >= 0 } else null
        val fullScreen = intent.getStringExtra(EXTRA_NAV_FULLSCREEN)?.takeIf { it.isNotBlank() }
        if (tab == null && subTab == null && fullScreen == null) return null
        return NotificationDeepLink(tabIndex = tab, subTabIndex = subTab, fullScreenRoute = fullScreen)
    }

    fun clearNotificationDeepLinkExtras(intent: Intent?) {
        if (intent == null) return
        intent.removeExtra(EXTRA_NAV_TAB)
        intent.removeExtra(EXTRA_NAV_SUBTAB)
        intent.removeExtra(EXTRA_NAV_FULLSCREEN)
    }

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
                targetTabIndex = 1,
                targetSubTabIndex = 1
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
                targetTabIndex = 2,
                targetSubTabIndex = 2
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
                targetTabIndex = 1,
                targetSubTabIndex = 0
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

    fun openExactAlarmSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        return runCatching {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun cancelPendingAlert(
        context: Context,
        alarmManager: AlarmManager,
        action: String,
        requestCode: Int
    ) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            this.action = action
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun scheduleRtcAlarm(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMs: Long,
        pendingIntent: PendingIntent,
        preferExact: Boolean
    ) {
        try {
            if (preferExact && canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            }
        } catch (se: SecurityException) {
            if (BuildConfig.DEBUG) se.printStackTrace()
        }
    }

    private fun epochForPrayerKey(epochs: DayPrayerEpochs, key: String): Long = when (key) {
        "fajr" -> epochs.fajrEpoch
        "dhuhr" -> epochs.dhuhrEpoch
        "asr" -> epochs.asrEpoch
        "maghrib" -> epochs.maghribEpoch
        "isha" -> epochs.ishaEpoch
        else -> 0L
    }

    internal fun tryConsumeDailyReminderQuota(
        context: Context,
        dailyCap: Int,
        todayKey: String = BengaliFormat.todayDateKey()
    ): Boolean {
        val safeCap = dailyCap.coerceIn(1, 20)
        val prefs = context.getSharedPreferences("dinlipi_notif_cap_prefs", Context.MODE_PRIVATE)
        val storedDate = prefs.getString("last_date", "")
        val currentCount = if (storedDate == todayKey) prefs.getInt("count", 0) else 0
        if (currentCount >= safeCap) return false
        prefs.edit()
            .putString("last_date", todayKey)
            .putInt("count", currentCount + 1)
            .apply()
        return true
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

    private fun buildNotificationLaunchIntent(
        context: Context,
        notificationId: Int,
        targetTab: Int = -1,
        targetSubTab: Int = -1,
        targetFullScreen: String? = null
    ): PendingIntent {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (targetTab >= 0) putExtra(EXTRA_NAV_TAB, targetTab)
            if (targetSubTab >= 0) putExtra(EXTRA_NAV_SUBTAB, targetSubTab)
            if (!targetFullScreen.isNullOrBlank()) putExtra(EXTRA_NAV_FULLSCREEN, targetFullScreen)
        }
        return PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun sendLocalNotification(
        context: Context,
        title: String,
        body: String,
        notificationId: Int = 1001,
        targetTab: Int = -1,
        targetSubTab: Int = -1,
        targetFullScreen: String? = null
    ): Result<Unit> {
        if (!hasNotificationPermission(context)) {
            return Result.failure(IllegalStateException("নোটিফিকেশন অনুমতি দেওয়া হয়নি।"))
        }
        ensureNotificationChannel(context)
        val pendingIntent = buildNotificationLaunchIntent(
            context = context,
            notificationId = notificationId,
            targetTab = targetTab,
            targetSubTab = targetSubTab,
            targetFullScreen = targetFullScreen
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_dinlipi)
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
        notificationId: Int = 3001,
        targetTab: Int = 2,
        targetSubTab: Int = 0,
        targetFullScreen: String? = null
    ): Result<Unit> {
        if (!hasNotificationPermission(context)) {
            return Result.failure(IllegalStateException("নোটিফিকেশন অনুমতি দেওয়া হয়নি।"))
        }
        ensurePrayerNotificationChannel(context)
        val pendingIntent = buildNotificationLaunchIntent(
            context = context,
            notificationId = notificationId,
            targetTab = targetTab,
            targetSubTab = targetSubTab,
            targetFullScreen = targetFullScreen
        )

        val notification = NotificationCompat.Builder(context, PRAYER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_dinlipi)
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
        for (idx in 0 until 5) {
            cancelPendingAlert(context, alarmManager, ACTION_PRAYER_ALERT, 3100 + idx)
            cancelPendingAlert(context, alarmManager, ACTION_PRAYER_ALERT, 3200 + idx)
        }
        cancelPendingAlert(context, alarmManager, ACTION_PRAYER_ALERT, 3301)
        cancelPendingAlert(context, alarmManager, ACTION_PRAYER_ALERT, 3302)

        if (!settings.prayerNotifEnabled && !settings.prayerPrepNotifEnabled &&
            !settings.morningAmalNotifEnabled && !settings.eveningAmalNotifEnabled
        ) {
            return
        }

        val now = System.currentTimeMillis()
        val schedule = PrayerTimesService.getPrayerSchedule(settings, now)
        val prayers = listOf(
            Triple("fajr", "ফজর", schedule.prayers.find { it.key == "fajr" }),
            Triple("dhuhr", "যোহর", schedule.prayers.find { it.key == "dhuhr" }),
            Triple("asr", "আসর", schedule.prayers.find { it.key == "asr" }),
            Triple("maghrib", "মাগরিব", schedule.prayers.find { it.key == "maghrib" }),
            Triple("isha", "ইশা", schedule.prayers.find { it.key == "isha" })
        )

        val todayEpochs = PrayerTimesService.computeDayPrayerEpochs(now, settings)
        val tomorrowEpochs = PrayerTimesService.computeDayPrayerEpochs(now + 86_400_000L, settings)
        val prepMinutes = settings.prayerPrepMinutesBefore.coerceIn(5, 30)

        prayers.forEachIndexed { idx, (key, nameBn, prayerItem) ->
            val todayEpoch = epochForPrayerKey(todayEpochs, key)
            val tomorrowEpoch = epochForPrayerKey(tomorrowEpochs, key)

            // 1. Prayer start alarm (rolls to tomorrow if today's prayer has already passed)
            if (settings.prayerNotifEnabled) {
                val targetEpoch = if (todayEpoch > now) todayEpoch else tomorrowEpoch
                if (targetEpoch > now) {
                    val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
                        action = ACTION_PRAYER_ALERT
                        putExtra("title", "$nameBn নামাজের ওয়াক্ত হয়েছে")
                        putExtra(
                            "body",
                            "$nameBn নামাজের ওয়াক্ত শুরু হয়েছে (${prayerItem?.timeBn12 ?: ""})। নামাজে মনোযোগী হোন।"
                        )
                        putExtra("notifId", 3100 + idx)
                    }
                    val pi = PendingIntent.getBroadcast(
                        context,
                        3100 + idx,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    scheduleRtcAlarm(context, alarmManager, targetEpoch, pi, preferExact = true)
                }
            }

            // 2. Prayer preparation alarm (e.g. 15 min before; rolls to tomorrow cleanly)
            if (settings.prayerPrepNotifEnabled) {
                val todayPrep = todayEpoch - (prepMinutes * 60_000L)
                val tomorrowPrep = tomorrowEpoch - (prepMinutes * 60_000L)
                val targetPrep = if (todayPrep > now) todayPrep else tomorrowPrep
                if (targetPrep > now) {
                    val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
                        action = ACTION_PRAYER_ALERT
                        putExtra("title", "$nameBn নামাজের প্রস্তুতি")
                        putExtra(
                            "body",
                            "আর ${BengaliFormat.number(prepMinutes)} মিনিট পর $nameBn শুরু হবে। ওজু ও প্রস্তুতি সম্পন্ন করুন।"
                        )
                        putExtra("notifId", 3200 + idx)
                    }
                    val pi = PendingIntent.getBroadcast(
                        context,
                        3200 + idx,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    scheduleRtcAlarm(context, alarmManager, targetPrep, pi, preferExact = true)
                }
            }
        }

        // 3. Morning Amal Reminder (Fajr + 20 min, rolls to tomorrow)
        if (settings.morningAmalNotifEnabled) {
            val todayMorning = todayEpochs.fajrEpoch + (20 * 60_000L)
            val tomorrowMorning = tomorrowEpochs.fajrEpoch + (20 * 60_000L)
            val morningAmalEpoch = if (todayMorning > now) todayMorning else tomorrowMorning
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
                scheduleRtcAlarm(context, alarmManager, morningAmalEpoch, pi, preferExact = false)
            }
        }

        // 4. Evening Amal Reminder (Maghrib + 15 min, rolls to tomorrow)
        if (settings.eveningAmalNotifEnabled) {
            val todayEvening = todayEpochs.maghribEpoch + (15 * 60_000L)
            val tomorrowEvening = tomorrowEpochs.maghribEpoch + (15 * 60_000L)
            val eveningAmalEpoch = if (todayEvening > now) todayEvening else tomorrowEvening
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
                scheduleRtcAlarm(context, alarmManager, eveningAmalEpoch, pi, preferExact = false)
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
            notificationId = WELLBEING_LIMIT_NOTIF_ID,
            targetTab = 1,
            targetSubTab = 3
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
                        val activeFocus = db.dao().getActiveFocusSessionOnce()
                        if (activeFocus != null && activeFocus.status == ActiveFocusStatus.RUNNING) {
                            val nowWall = System.currentTimeMillis()
                            val nowMono = FocusTimerEngine.currentMonotonicMs(nowWall)
                            val endMs = FocusTimerEngine.targetEndWallMs(activeFocus, nowWall, nowMono)
                            if (endMs != null && endMs > nowWall + 1_000L) {
                                ReminderService.scheduleFocusCompletionAlert(
                                    context = context.applicationContext,
                                    targetEndWallMs = endMs,
                                    sessionUuid = activeFocus.sessionUuid,
                                    categoryTitleBn = FocusCategory.fromId(activeFocus.category).titleBn,
                                    settings = settings,
                                    sessionPhase = activeFocus.sessionPhase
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
            SmartAlarmService.ACTION_ALARM_TRIGGER,
            "com.aistudio.dinlipi.ACTION_ALARM_TRIGGER" -> {
                handleAlarmTrigger(context, intent)
            }
            SmartAlarmService.ACTION_DISMISS_ALARM,
            "com.aistudio.dinlipi.ACTION_DISMISS_ALARM" -> {
                handleAlarmDismiss(context, intent)
            }
            "com.aistudio.dinlipi.ACTION_REMINDER" -> {
                if (intent.getStringExtra("type") == "ALARM") {
                    handleAlarmTrigger(context, intent)
                    return
                }
                val quietStart = intent.getStringExtra("quietStart") ?: "22:00"
                val quietEnd = intent.getStringExtra("quietEnd") ?: "05:00"
                if (ReminderService.isWithinQuietHours(quietStart, quietEnd)) {
                    return
                }
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val appContext = context.applicationContext
                        val db = DinlipiDatabase.getInstance(appContext)
                        val settings = db.dao().getSettingsOnce() ?: AppSettingsEntity()
                        if (!ReminderService.tryConsumeDailyReminderQuota(appContext, settings.dailyReminderCap)) {
                            return@launch
                        }
                        val title = intent.getStringExtra("title") ?: "মৃদু স্মরণ"
                        val body = intent.getStringExtra("body") ?: ReminderService.pickMessage()
                        // Use fixed ID (2001) to update notification in-place and avoid duplicate notifications
                        ReminderService.sendLocalNotification(
                            context = appContext,
                            title = title,
                            body = body,
                            notificationId = 2001,
                            targetTab = 3,
                            targetSubTab = 2
                        )
                    } catch (e: Exception) {
                        if (BuildConfig.DEBUG) e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            ReminderService.ACTION_PRAYER_ALERT -> {
                val title = intent.getStringExtra("title") ?: "নামাজের সময়"
                val body = intent.getStringExtra("body") ?: "নামাজের ওয়াক্ত হয়েছে"
                val notifId = intent.getIntExtra("notifId", 3001)
                val prayerFullScreen = when (notifId) {
                    3301 -> "adhkar_MORNING"
                    3302 -> "adhkar_EVENING"
                    else -> null
                }
                ReminderService.sendPrayerNotification(
                    context = context,
                    title = title,
                    body = body,
                    notificationId = notifId,
                    targetTab = 2,
                    targetSubTab = 0,
                    targetFullScreen = prayerFullScreen
                )
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val appContext = context.applicationContext
                        val settings = DinlipiDatabase.getInstance(appContext).dao().getSettingsOnce()
                            ?: AppSettingsEntity()
                        ReminderService.syncPrayerReminders(appContext, settings)
                    } catch (e: Exception) {
                        if (BuildConfig.DEBUG) e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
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
                    notificationId = ReminderService.GARDEN_NOTIF_ID,
                    targetFullScreen = "garden_JANNAH"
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
                                    notificationId = ReminderService.FOCUS_BREAK_NOTIF_ID,
                                    targetTab = 1,
                                    targetSubTab = 3,
                                    targetFullScreen = "focus_session"
                                )
                            } else {
                                ReminderService.sendLocalNotification(
                                    context = appContext,
                                    title = "ফোকাস সম্পন্ন",
                                    body = "আপনার $categoryTitle সেশনটি সম্পন্ন হয়েছে। আলহামদুলিল্লাহ, এখন অনুভূতি সংরক্ষণ করতে পারেন।",
                                    notificationId = ReminderService.FOCUS_NOTIF_ID,
                                    targetTab = 1,
                                    targetSubTab = 3,
                                    targetFullScreen = "focus_session"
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

    private fun handleAlarmTrigger(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val alarmId = intent.getStringExtra(SmartAlarmService.EXTRA_ALARM_ID)
            ?: intent.getStringExtra("id")
            ?: "fajr_wake_alarm"
        val triggerToken = intent.getStringExtra(SmartAlarmService.EXTRA_TRIGGER_TOKEN)
        val scheduledEpoch = intent.getLongExtra(SmartAlarmService.EXTRA_SCHEDULED_EPOCH, 0L)

        val alarms = SmartAlarmService.getAlarms(appContext)
        val targetAlarm = alarms.find { it.id == alarmId }
            ?: SmartAlarmService.getDefaultAlarms().find { it.id == alarmId }
            ?: SmartAlarmItem(
                id = alarmId,
                title = intent.getStringExtra("title") ?: "ফজর ও ভোরের জাগ্রত অ্যালার্ম",
                time24 = "04:45",
                category = "WAKE_UP"
            )

        // Policy-compliant single trigger: starts audio, posts high-priority notification with sound & vibration.
        // Google Play Compliance: Does NOT force-launch Activity in the foreground from background receiver.
        // Tapping the notification opens MainActivity and the wake-up challenge dialog.
        SmartAlarmService.triggerAlarm(appContext, targetAlarm, triggerToken, scheduledEpoch)
    }

    private fun handleAlarmDismiss(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val alarmId = intent.getStringExtra(SmartAlarmService.EXTRA_ALARM_ID)
            ?: intent.getStringExtra("id")
            ?: ""
        val triggerToken = intent.getStringExtra(SmartAlarmService.EXTRA_TRIGGER_TOKEN)
        SmartAlarmService.dismissAlarm(appContext, alarmId, triggerToken)
    }
}
