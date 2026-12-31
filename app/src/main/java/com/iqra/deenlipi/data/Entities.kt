package com.iqra.deenlipi.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass
import java.util.UUID

@JsonClass(generateAdapter = true)
@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: String = "default_settings",
    val userName: String = "",
    val onboardingCompleted: Boolean = false,
    val districtId: String = "dhaka",
    val calculationMethod: String = "KARACHI", // KARACHI, MWL, ISNA, UMM_AL_QURA, EGYPT
    val asrMethod: String = "HANAFI",          // HANAFI, SHAFI
    val fajrOffsetMin: Int = 0,
    val dhuhrOffsetMin: Int = 0,
    val asrOffsetMin: Int = 0,
    val maghribOffsetMin: Int = 0,
    val ishaOffsetMin: Int = 0,
    val reminderEnabled: Boolean = false,
    val reminderEveryMin: Int = 60,            // 15, 30, 60, 120
    val systemNotifEnabled: Boolean = false,
    val inAppOverlayEnabled: Boolean = false,
    val quietStart: String = "22:00",
    val quietEnd: String = "05:00",
    val dailyReminderCap: Int = 3,
    val remindersSentTodayDate: String = "",
    val remindersSentTodayCount: Int = 0,
    val dismissedBannerDate: String = "",
    val shareIncludeName: Boolean = true,
    val challengeTitle: String = "৩০ দিনের আমল চ্যালেঞ্জ",
    val challengeHabitId: String = "ALL",
    val challengeDays: Int = 30,
    val challengeStartDate: String = "",
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihPhrase: String = "সুবহানাল্লাহ",
    val tasbihVibration: Boolean = true,
    val darkThemeEnabled: Boolean = false,
    val prayerNotifEnabled: Boolean = true,
    val prayerPrepNotifEnabled: Boolean = false,
    val prayerPrepMinutesBefore: Int = 15,
    val morningAmalNotifEnabled: Boolean = true,
    val eveningAmalNotifEnabled: Boolean = true,
    val gardenAnimationEnabled: Boolean = true,
    val gardenReminderEnabled: Boolean = false,
    val preferredGarden: String = "JANNAH",
    val focusDailyGoalMinutes: Int = 60,
    val focusCompletionNotifEnabled: Boolean = false,
    val wellbeingEnabled: Boolean = false,
    val wellbeingDailyLimitMinutes: Int = 180,
    val wellbeingLimitReminderEnabled: Boolean = true,
    val wellbeingLastLimitNotifiedDate: String = "",
    val wellbeingBannerDismissedDate: String = "",
    val pomodoroEnabled: Boolean = false,
    val pomodoroFocusMinutes: Int = 25,
    val pomodoroShortBreakMinutes: Int = 5,
    val pomodoroLongBreakMinutes: Int = 15,
    val pomodoroSessionsBeforeLongBreak: Int = 4,
    val pomodoroAutoStartBreak: Boolean = false,
    val pomodoroSoundEnabled: Boolean = true,
    val pomodoroVibrationEnabled: Boolean = true,
    val pomodoroBreakReminderEnabled: Boolean = true,
    val tasbihCompletionSoundEnabled: Boolean = true,
    val taskCompletionSoundEnabled: Boolean = true,
    val quizFeedbackSoundEnabled: Boolean = true,
    val quizSpokenAlhamdulillahEnabled: Boolean = true,
    val quizFeedbackHapticEnabled: Boolean = true,
    val quranArabicFontStyle: String = "INDOPAK",
    val lastAudioType: String = "",
    val lastAudioTrackId: String = "",
    val lastAudioReciterId: String = "alafasy",
    val lastAudioSurahNumber: Int = 1,
    val lastAudioPositionMs: Long = 0L,
    val useGpsCoordinates: Boolean = false,
    val gpsLatitude: Double? = null,
    val gpsLongitude: Double? = null,
    val ramadanModeEnabled: Boolean = false,
    val ramadanHijriDayOffset: Int = 0,
    val profileAvatarPath: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "deeds",
    indices = [Index(value = ["date", "type"])]
)
data class DeedEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String, // YYYY-MM-DD in Asia/Dhaka
    val type: String, // "good" | "correction"
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "habits",
    indices = [Index(value = ["sourceDuaId"])]
)
data class HabitEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val dailyTarget: Int = 1,
    val sortOrder: Int = 0,
    val archived: Boolean = false,
    val sourceDuaId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "habit_logs",
    indices = [Index(value = ["habitId", "date"], unique = true)]
)
data class HabitLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val date: String, // YYYY-MM-DD
    val count: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String, // দ্বীন, ক্যারিয়ার, শিক্ষা, আর্থিক, স্বাস্থ্য, পরিবার, ব্যক্তিগত উন্নয়ন
    val deadline: String = "", // YYYY-MM-DD or empty
    val manualProgress: Int = 0, // 0..100 (used when no tasks linked)
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "tasks",
    indices = [Index(value = ["deadline"]), Index(value = ["goalId"])]
)
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val deadline: String, // YYYY-MM-DD
    val priority: String = "MUST_DO", // MUST_DO (অবশ্যই করণীয়), SHOULD_DO (করা উচিত), OPTIONAL (ঐচ্ছিক)
    val category: String = "সাধারণ",
    val goalId: String? = null,
    val done: Boolean = false,
    val doneAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val startTime: String, // HH:mm (24h)
    val endTime: String,   // HH:mm (24h)
    val daysOfWeek: String = "1,2,3,4,5,6,7", // comma-separated 1..7 (Mon..Sun)
    val reminderEnabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun activeDaysList(): List<Int> =
        daysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }

    fun isCurrentlyActive(currentTime24: String): Boolean {
        return if (startTime <= endTime) {
            currentTime24 in startTime..endTime
        } else {
            // Crosses midnight (e.g. 23:30 to 00:30)
            currentTime24 >= startTime || currentTime24 <= endTime
        }
    }
}

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "routine_logs",
    indices = [Index(value = ["routineId", "date"], unique = true)]
)
data class RoutineLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val routineId: String,
    val date: String, // YYYY-MM-DD
    val completed: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "reviews",
    indices = [Index(value = ["date"], unique = true)]
)
data class ReviewEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String, // YYYY-MM-DD
    val goodDone: String,
    val toCorrect: String,
    val timeUsedProperly: String, // হ্যাঁ | আংশিক | না
    val importantTasksFinished: String, // হ্যাঁ | আংশিক | না
    val improveTomorrow: String,
    val privateNote: String = "",
    val moodLevel: Int = 0, // 0 = unset, 1..5 mood/energy rating
    val gratitudeNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val targetAmount: Double,
    val deadline: String = "", // YYYY-MM-DD optional
    val donated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "savings_deposits",
    indices = [Index(value = ["savingsGoalId"])]
)
data class SavingsDepositEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val savingsGoalId: String,
    val date: String, // YYYY-MM-DD
    val amount: Double,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "prayer_records",
    indices = [
        Index(value = ["date", "prayerKey"], unique = true),
        Index(value = ["date"])
    ]
)
data class PrayerRecordEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String, // YYYY-MM-DD in Asia/Dhaka
    val prayerKey: String, // "fajr", "dhuhr", "asr", "maghrib", "isha"
    val status: String, // "COMPLETED", "MISSED", "QADA"
    val isJamaat: Boolean = false,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "after_prayer_amal_logs",
    indices = [
        Index(value = ["date", "prayerKey", "amalId"], unique = true),
        Index(value = ["date", "prayerKey"])
    ]
)
data class AfterPrayerAmalLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String, // YYYY-MM-DD
    val prayerKey: String, // "fajr", "dhuhr", "asr", "maghrib", "isha"
    val amalId: String,
    val completed: Boolean = true,
    val count: Int = 1,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "sunnah_records",
    indices = [
        Index(value = ["date", "sunnahKey"], unique = true),
        Index(value = ["date"])
    ]
)
data class SunnahRecordEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String, // YYYY-MM-DD in Asia/Dhaka
    val sunnahKey: String, // "fajr_sunnah", "dhuhr_sunnah_pre", "dhuhr_sunnah_post", etc.
    val completed: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "quran_bookmarks",
    indices = [
        Index(value = ["surahNumber", "ayahNumber"], unique = true)
    ]
)
data class QuranBookmarkEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameBn: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "quran_history",
    indices = [
        Index(value = ["readAt"])
    ]
)
data class QuranHistoryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameBn: String,
    val readAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "quran_last_read")
data class QuranLastReadEntity(
    @PrimaryKey val id: String = "last_read",
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameBn: String,
    val surahNameAr: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "quran_goals")
data class QuranGoalEntity(
    @PrimaryKey val id: String = "default_goal",
    val dailyTargetAyahs: Int = 10,
    val khatamTargetDays: Int = 30,
    val khatamStartDate: String = "",
    val arabicFontSize: Float = 26f,
    val bengaliFontSize: Float = 16f,
    val showTranslation: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "dhikrs")
data class DhikrEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nameBn: String,
    val arabicText: String = "",
    val pronunciationBn: String = "",
    val meaningBn: String = "",
    val targetCount: Int = 33,
    val currentCount: Int = 0,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "tasbih_sessions",
    indices = [
        Index(value = ["dhikrId"]),
        Index(value = ["date"])
    ]
)
data class TasbihSessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dhikrId: String,
    val dhikrNameBn: String,
    val date: String, // yyyy-MM-dd
    val count: Int,
    val target: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "morning_evening_adhkar_logs",
    indices = [
        Index(value = ["date", "period", "adhkarId"], unique = true)
    ]
)
data class MorningEveningAdhkarLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String, // yyyy-MM-dd
    val period: String, // "MORNING" or "EVENING"
    val adhkarId: String,
    val completed: Boolean = true,
    val completedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "focus_sessions",
    indices = [
        Index(value = ["dateKey", "status"]),
        Index(value = ["category"]),
        Index(value = ["endedAtMillis"]),
        Index(value = ["dedupKey"], unique = true)
    ]
)
data class FocusSessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val category: String, // "QURAN", "STUDY", "WORK", "PERSONAL_GROWTH", "CUSTOM"
    val topicTitle: String = "",
    val relatedSurahNumber: Int? = null,
    val relatedAyahNumber: Int? = null,
    val relatedTaskId: String? = null,
    val plannedDurationMinutes: Int,
    val actualDurationSeconds: Int,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val dateKey: String, // yyyy-MM-dd in device local timezone
    val status: String, // "COMPLETED" | "CANCELLED"
    val reflectionNote: String = "",
    val dedupKey: String = UUID.randomUUID().toString(),
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "active_focus_session")
data class ActiveFocusSessionEntity(
    @PrimaryKey val id: String = "active_session",
    val sessionUuid: String = UUID.randomUUID().toString(),
    val category: String,
    val topicTitle: String = "",
    val relatedSurahNumber: Int? = null,
    val relatedAyahNumber: Int? = null,
    val relatedTaskId: String? = null,
    val plannedDurationSeconds: Int,
    val accumulatedElapsedMs: Long = 0L,
    val segmentStartWallMs: Long? = null,
    val segmentStartElapsedMs: Long? = null,
    val startedAtMillis: Long,
    val status: String = "RUNNING", // "RUNNING" | "PAUSED" | "AWAITING_COMPLETION"
    val sessionPhase: String = "FOCUS", // "FOCUS" | "SHORT_BREAK" | "LONG_BREAK"
    val pomodoroCycleCount: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "quran_daily_ayah_progress",
    indices = [
        Index(value = ["dateKey", "surahNumber", "ayahNumber", "progressType"], unique = true),
        Index(value = ["dateKey", "progressType"])
    ]
)
data class QuranDailyAyahProgressEntity(
    @PrimaryKey val id: String,
    val dateKey: String, // yyyy-MM-dd in device local timezone
    val surahNumber: Int,
    val ayahNumber: Int,
    val progressType: String = "READING", // "READING" | "MEMORIZATION"
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "favorite_duas")
data class FavoriteDuaEntity(
    @PrimaryKey val duaId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "ramadan_day_logs")
data class RamadanDayLogEntity(
    @PrimaryKey val dateKey: String, // YYYY-MM-DD in Asia/Dhaka
    val ramadanDayNumber: Int? = null, // 1..30 optional
    val fastingCompleted: Boolean = false,
    val sehriHad: Boolean = false,
    val iftarSupplicated: Boolean = false,
    val taraweehRakat: Int = 0, // 0..40 (typically 8 or 20)
    val tahajjudDone: Boolean = false,
    val charityDone: Boolean = false,
    val quranJuzCompleted: Int = 0, // 0..30 daily/attributed juz count
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "barakah_transactions",
    indices = [
        Index(value = ["dateKey"]),
        Index(value = ["type"])
    ]
)
data class BarakahTransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val type: String, // "INCOME" | "EXPENSE" | "SADAQAH"
    val title: String,
    val categoryTag: String,
    val iconEmoji: String = "🪙",
    val amount: Double,
    val isUnnecessary: Boolean = false,
    val dateKey: String, // YYYY-MM-DD in Asia/Dhaka
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "qarz_hasana_entries",
    indices = [Index(value = ["direction", "settled"])]
)
data class QarzHasanaEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val personName: String,
    val direction: String, // "GIVEN" (আমি পাবো) | "TAKEN" (দিতে হবে)
    val totalAmount: Double,
    val paidAmount: Double = 0.0,
    val dueDateText: String = "",
    val note: String = "",
    val settled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "interest_purifications",
    indices = [Index(value = ["cleared"])]
)
data class InterestPurificationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sourceTitle: String,
    val amount: Double,
    val cleared: Boolean = false,
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// ============================================================================
// Dawah Outreach CRM & Rijalul Fajr Youth Mosque Hub (Schema v20)
// ============================================================================

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "dawah_campaigns",
    indices = [Index(value = ["isActive"])]
)
data class DawahCampaignEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val campaignType: String = "RIJALUL_FAJR", // "RIJALUL_FAJR" | "MAHALLA_DAWAH" | "PERSONAL_DAWAH"
    val mosqueOrArea: String = "",
    val targetDays: Int = 40,
    val dailyDawahTarget: Int = 3,
    val rewardSummary: String = "",
    val sponsorNote: String = "",
    val startDateKey: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "rijalul_fajr_children",
    indices = [Index(value = ["campaignId"])]
)
data class RijalulFajrChildEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val campaignId: String,
    val childName: String,
    val ageYears: Int = 10,
    val guardianNameAndArea: String = "",
    val guardianPhone: String = "",
    val fajrBuddyName: String = "",
    val goalDays: Int = 40,
    val photoPath: String = "",
    val priorCompletedDays: Int = 0,
    val dawahTargetCount: Int = 5,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "rijalul_fajr_attendance",
    indices = [
        Index(value = ["childId", "dateKey"], unique = true),
        Index(value = ["dateKey"]),
        Index(value = ["campaignId"])
    ]
)
data class RijalulFajrAttendanceEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val childId: String,
    val campaignId: String,
    val dateKey: String,
    val status: String = "PRESENT", // "PRESENT" | "EXCUSED" | "ABSENT"
    val morningSnackGiven: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "dawah_contacts",
    indices = [
        Index(value = ["stage"]),
        Index(value = ["createdDateKey"]),
        Index(value = ["inviterChildId"])
    ]
)
data class DawahContactEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val campaignId: String = "",
    val inviterChildId: String = "",
    val personName: String,
    val guardianName: String = "",
    val phoneNumber: String = "",
    val relationOrArea: String = "প্রতিবেশী",
    val dawahTopic: String = "জামাতে নামাজের আহ্বান",
    val stage: String = "NEW", // "NEW" | "INTERESTED" | "VISITED_MOSQUE" | "REGULAR"
    val inviteTargetCount: Int = 1,
    val outreachCount: Int = 1,
    val followUpDateKey: String = "",
    val lastContactDateKey: String,
    val createdDateKey: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "dawah_daily_checklists",
    indices = [Index(value = ["campaignId", "dateKey", "itemId"], unique = true)]
)
data class DawahDailyChecklistEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val campaignId: String,
    val dateKey: String,
    val itemId: String,
    val completed: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "mosque_settings")
data class MosqueSettingsEntity(
    @PrimaryKey val id: String = "default",
    val mosqueName: String = "মহল্লা জামে মসজিদ",
    val district: String = "ফরিদপুর",
    val joinCode: String = "RF-40",
    val fajrJamaatTime: String = "৫:১৫",
    val role: String = "IMAM",
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "local_attendance",
    indices = [
        Index(value = ["dateKey", "personId"], unique = true),
        Index(value = ["dateKey"])
    ]
)
data class LocalAttendanceEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val personId: String,
    val personName: String = "",
    val status: String = "PRESENT", // "PRESENT" | "ABSENT" | "EXCUSED"
    val notes: String = "",
    val synced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "sync_queue",
    indices = [
        Index(value = ["status"]),
        Index(value = ["createdAt"])
    ]
)
data class SyncQueueEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val entityType: String,
    val entityId: String,
    val action: String = "UPSERT", // "INSERT" | "UPDATE" | "DELETE" | "UPSERT"
    val payload: String = "",
    val status: String = "PENDING", // "PENDING" | "COMPLETED" | "FAILED"
    val retryCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

