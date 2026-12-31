package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.HabitLogEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.ReviewEntity
import com.iqra.deenlipi.data.TaskEntity
import com.iqra.deenlipi.data.FocusSessionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

enum class ReflectionMoodOption(
    val level: Int,
    val labelBn: String,
    val shortBn: String
) {
    TIRED(level = 1, labelBn = "অশান্ত / ক্লান্ত", shortBn = "ক্লান্ত"),
    STRESSED(level = 2, labelBn = "চাপযুক্ত", shortBn = "চাপ"),
    BALANCED(level = 3, labelBn = "স্বাভাবিক", shortBn = "স্বাভাবিক"),
    GRATEFUL(level = 4, labelBn = "সন্তুষ্ট ও কৃতজ্ঞ", shortBn = "সন্তুষ্ট"),
    SERENE(level = 5, labelBn = "প্রশান্ত ও উদ্যমী", shortBn = "প্রশান্ত");

    companion object {
        fun fromLevel(level: Int): ReflectionMoodOption? = entries.find { it.level == level }
    }
}

data class VerifiedReflectionGuidance(
    val id: String,
    val titleBn: String,
    val textBn: String,
    val sourceBn: String,
    val gradeBn: String
)

data class ReflectionAnalyticsSummary(
    val totalReviews: Int = 0,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val last7DaysReviewCount: Int = 0,
    val timeUsedYesPercent: Int = 0,
    val tasksFinishedYesPercent: Int = 0,
    val averageMoodLevel: Float = 0f,
    val ratedReviewsCount: Int = 0,
    val hasReviewedToday: Boolean = false
)

data class DailyReflectionSnapshot(
    val fardPrayersDone: Int = 0,
    val habitsDoneToday: Int = 0,
    val totalActiveHabits: Int = 0,
    val tasksDoneToday: Int = 0,
    val focusMinutesToday: Int = 0,
    val screenTimeMinutesToday: Int = 0,
    val wellbeingEnabled: Boolean = false,
    val wellbeingLimitMinutes: Int = 180,
    val isScreenLimitExceeded: Boolean = false
)

/**
 * Pure domain logic for Sprint 3.6: Daily Muhasabah analytics, gratitude &
 * life-improvement templates, daily wellbeing snapshot, and verified guidance.
 */
object ReflectionWellbeingService {

    val gratitudeQuickChips: List<String> = listOf(
        "আলহামদুলিল্লাহ, সুস্থতা ও শান্তি পেয়েছি",
        "নামাজ ও কুরআনের সময় মিলেছে",
        "পরিবার ও প্রিয়জনদের ভালোবাসা",
        "আজকের কাজে মনোযোগ ও বরকত"
    )

    val improvementQuickTemplates: List<String> = listOf(
        "ফজরের পর মোবাইল না দেখে সকালের যিকির ও কাজ শুরু করা",
        "প্রতিদিন অন্তত ২৫ মিনিট গভীর মনোযোগে (Focus) কাজ করা",
        "নামাজের আযানের সাথে সাথে জামাত/সময়ের প্রস্তুতি নেওয়া",
        "ঘুমানোর ৩০ মিনিট আগে স্ক্রিন বন্ধ করে দৈনিক রিভিউ লেখা"
    )

    val verifiedGuidanceList: List<VerifiedReflectionGuidance> = listOf(
        VerifiedReflectionGuidance(
            id = "muhasabah_hashr_59_18",
            titleBn = "আগামীকালের জন্য আত্মসমালোচনা",
            textBn = "হে ঈমানদারগণ! আল্লাহকে ভয় করো এবং প্রত্যেকেই চিন্তা করে দেখুক আগামীকালের জন্য সে কী অগ্রিম পাঠিয়েছে।",
            sourceBn = "আল-কুরআন — সুরা আল-হাশর ৫৯:১৮",
            gradeBn = "কুরআন মাজিদ"
        ),
        VerifiedReflectionGuidance(
            id = "shukr_ibrahim_14_7",
            titleBn = "কৃতজ্ঞতায় নিয়ামত বৃদ্ধি",
            textBn = "যদি তোমরা কৃতজ্ঞতা (শুকরিয়া) আদায় করো, তবে আমি অবশ্যই তোমাদের জন্য আরও বাড়িয়ে দেব।",
            sourceBn = "আল-কুরআন — সুরা ইবরাহিম ১৪:৭",
            gradeBn = "কুরআন মাজিদ"
        ),
        VerifiedReflectionGuidance(
            id = "sabr_shukr_muslim_2999",
            titleBn = "শুকরিয়া ও ধৈর্যের ভারসাম্য",
            textBn = "মুমিনের বিষয়টি বিস্ময়কর! তার প্রতিটি অবস্থাই কল্যাণকর: সুখ এলে সে শুকরিয়া আদায় করে, আর কষ্ট এলে ধৈর্য ধারণ করে।",
            sourceBn = "সহিহ মুসলিম ২৯৯৯",
            gradeBn = "সহিহ"
        )
    )

    fun computeAnalytics(
        reviews: List<ReviewEntity>,
        todayDateKey: String
    ): ReflectionAnalyticsSummary {
        if (reviews.isEmpty()) {
            return ReflectionAnalyticsSummary()
        }

        val reviewedDates = reviews.map { it.date }.toSet()
        val hasToday = todayDateKey in reviewedDates
        val todayAnchorMs = parseDateStartMs(todayDateKey).let { if (it > 0L) it + 43_200_000L else System.currentTimeMillis() }
        val last7Keys = BengaliFormat.lastNDates(7, todayAnchorMs).toSet()
        val last7Count = reviews.count { it.date in last7Keys }

        val currentStreak = computeCurrentStreak(reviewedDates, todayDateKey)
        val longestStreak = computeLongestStreak(reviewedDates)

        val timeYesCount = reviews.count { it.timeUsedProperly.trim() == "হ্যাঁ" }
        val tasksYesCount = reviews.count { it.importantTasksFinished.trim() == "হ্যাঁ" }
        val total = reviews.size

        val ratedMoods = reviews.mapNotNull { rev ->
            rev.moodLevel.takeIf { it in 1..5 }
        }
        val avgMood = if (ratedMoods.isEmpty()) 0f else ratedMoods.average().toFloat()

        return ReflectionAnalyticsSummary(
            totalReviews = total,
            currentStreakDays = currentStreak,
            longestStreakDays = longestStreak,
            last7DaysReviewCount = last7Count,
            timeUsedYesPercent = ((timeYesCount * 100f) / total).roundToInt(),
            tasksFinishedYesPercent = ((tasksYesCount * 100f) / total).roundToInt(),
            averageMoodLevel = avgMood,
            ratedReviewsCount = ratedMoods.size,
            hasReviewedToday = hasToday
        )
    }

    fun computeDailySnapshot(
        todayDateKey: String,
        prayerRecords: List<PrayerRecordEntity>,
        habits: List<HabitEntity>,
        habitLogs: List<HabitLogEntity>,
        tasks: List<TaskEntity>,
        focusSessions: List<FocusSessionEntity>,
        wellbeingState: DigitalWellbeingDashboardState
    ): DailyReflectionSnapshot {
        val fardKeys = setOf("fajr", "dhuhr", "asr", "maghrib", "isha")
        val fardDone = prayerRecords.count {
            it.date == todayDateKey &&
                it.prayerKey in fardKeys &&
                (it.status == "ON_TIME" || it.status == "LATE")
        }

        val activeHabits = habits.filter { !it.archived }
        val logsByHabit = habitLogs
            .filter { it.date == todayDateKey }
            .associateBy { it.habitId }
        val habitsDone = activeHabits.count { habit ->
            (logsByHabit[habit.id]?.count ?: 0) >= habit.dailyTarget.coerceAtLeast(1)
        }

        val focusSecToday = focusSessions
            .filter { it.dateKey == todayDateKey && it.status == "COMPLETED" }
            .sumOf { it.actualDurationSeconds }
        val focusMinutes = focusSecToday / 60

        val todayStartMs = parseDateStartMs(todayDateKey)
        val tomorrowStartMs = todayStartMs + 86_400_000L
        val tasksDone = tasks.count { task ->
            task.done && (task.doneAt ?: task.updatedAt) in todayStartMs until tomorrowStartMs
        }

        val screenMinutes = (wellbeingState.todayReport.totalMillis / 60_000L).toInt()
        return DailyReflectionSnapshot(
            fardPrayersDone = fardDone,
            habitsDoneToday = habitsDone,
            totalActiveHabits = activeHabits.size,
            tasksDoneToday = tasksDone,
            focusMinutesToday = focusMinutes,
            screenTimeMinutesToday = screenMinutes,
            wellbeingEnabled = wellbeingState.isFeatureEnabled && wellbeingState.hasUsagePermission,
            wellbeingLimitMinutes = wellbeingState.dailyLimitMinutes,
            isScreenLimitExceeded = wellbeingState.isDailyLimitReached
        )
    }

    fun tomorrowDateKey(todayDateKey: String): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = BengaliFormat.dhakaTimeZone
            isLenient = false
        }
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone, Locale.US)
        val parsed = runCatching { fmt.parse(todayDateKey) }.getOrNull()
        if (parsed != null) {
            cal.time = parsed
        }
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return fmt.format(cal.time)
    }

    private fun computeCurrentStreak(reviewedDates: Set<String>, todayDateKey: String): Int {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = BengaliFormat.dhakaTimeZone
            isLenient = false
        }
        val startCal = Calendar.getInstance(BengaliFormat.dhakaTimeZone, Locale.US)
        val parsed = runCatching { fmt.parse(todayDateKey) }.getOrNull() ?: return 0
        startCal.time = parsed

        // Allow streak continuity if today isn't logged yet but yesterday was logged
        if (todayDateKey !in reviewedDates) {
            startCal.add(Calendar.DAY_OF_YEAR, -1)
        }

        var streak = 0
        while (fmt.format(startCal.time) in reviewedDates) {
            streak++
            startCal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    private fun computeLongestStreak(reviewedDates: Set<String>): Int {
        if (reviewedDates.isEmpty()) return 0
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = BengaliFormat.dhakaTimeZone
            isLenient = false
        }
        val sortedDates = reviewedDates.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sortedDates.size) {
            val prev = runCatching { fmt.parse(sortedDates[i - 1])?.time }.getOrNull()
            val curr = runCatching { fmt.parse(sortedDates[i])?.time }.getOrNull()
            if (prev != null && curr != null) {
                val dayDiff = ((curr - prev) / 86_400_000L).toInt()
                if (dayDiff == 1) {
                    current++
                    if (current > best) best = current
                } else if (dayDiff > 1) {
                    current = 1
                }
            }
        }
        return best
    }

    private fun parseDateStartMs(dateKey: String): Long {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = BengaliFormat.dhakaTimeZone
            isLenient = false
        }
        val parsed = runCatching { fmt.parse(dateKey) }.getOrNull() ?: return 0L
        return parsed.time
    }
}

