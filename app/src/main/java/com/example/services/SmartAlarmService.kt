package com.example.services

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.config.BengaliFormat
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.Calendar
import java.util.Locale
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

    const val WAKE_UP_DUA_ARABIC = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ"
    const val WAKE_UP_DUA_TRANSLITERATION = "আলহামদুলিল্লাহিল্লাজি আহইয়ানা বা'দা মা আমাতানা ওয়া ইলাইহিন নুশুর"
    const val WAKE_UP_DUA_MEANING = "সমস্ত প্রশংসা আল্লাহর জন্য, যিনি আমাদের মৃত্যুর (ঘুমের) পর পুনরায় জীবিত করলেন এবং তাঁর দিকেই সবার পুনরুত্থান।"
    const val WAKE_UP_DUA_SOURCE = "সহীহ বুখারী: ৬৩১২, সহীহ মুসলিম: ২৭১১"
    const val SUNNAH_FACE_WIPE_REMINDER = "ঘুম ভাঙার পর বসে দুই হাত দিয়ে মুখমণ্ডলে হাত বুলিয়ে ঘুমের রেশ দূর করা সুন্নাহ (সহীহ বুখারী: ১৮৩, সহীহ মুসলিম: ৭৬৩)।"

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

            val intent = Intent("com.aistudio.dinlipi.ACTION_REMINDER").apply {
                setPackage(context.packageName)
                putExtra("id", alarm.id)
                putExtra("title", alarm.title)
                putExtra("body", "${alarm.formattedTimeBn()} • ${WAKE_UP_DUA_TRANSLITERATION}")
                putExtra("type", "ALARM")
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmCal.timeInMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, alarmCal.timeInMillis, pendingIntent)
            }
            Log.i(TAG, "Scheduled alarm ${alarm.id} at ${alarmCal.time}")
        } catch (e: Exception) {
            Log.w(TAG, "Cannot set exact alarm (permission or security check): ${e.message}")
        }
    }

    fun cancelAlarm(context: Context, alarm: SmartAlarmItem) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent("com.aistudio.dinlipi.ACTION_REMINDER").apply {
                setPackage(context.packageName)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        } catch (e: Exception) {
            Log.w(TAG, "Cannot cancel alarm: ${e.message}")
        }
    }
}
