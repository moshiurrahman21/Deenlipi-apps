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
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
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

    fun syncScheduledReminders(context: Context, settings: AppSettingsEntity) {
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
            se.printStackTrace()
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
                        e.printStackTrace()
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
        }
    }
}
