package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AfterPrayerAmalLogEntity
import com.iqra.deenlipi.data.DeedEntity
import com.iqra.deenlipi.data.FocusSessionEntity
import com.iqra.deenlipi.data.GoalEntity
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.HabitLogEntity
import com.iqra.deenlipi.data.MorningEveningAdhkarLogEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.QuranDailyAyahProgressEntity
import com.iqra.deenlipi.data.QuranHistoryEntity
import com.iqra.deenlipi.data.ReviewEntity
import com.iqra.deenlipi.data.RoutineLogEntity
import com.iqra.deenlipi.data.SavingsDepositEntity
import com.iqra.deenlipi.data.SunnahRecordEntity
import com.iqra.deenlipi.data.TasbihSessionEntity
import com.iqra.deenlipi.data.TaskEntity

enum class NoorLevel(
    val tier: Int,
    val titleBn: String,
    val subtitleBn: String,
    val minPoints: Int,
    val nextLevelPoints: Int?
) {
    SEEKER(1, "নবীন অভিযাত্রী", "ছোট ছোট ভালো কাজ দিয়ে প্রতিদিনের যাত্রা শুরু", 0, 150),
    STEADY(2, "নিষ্ঠাবান সাধক", "সালাত ও ভালো অভ্যাসে নিয়মানুবর্তিতার চর্চা", 150, 400),
    DEVOTED(3, "ধারাবাহিক মুমিন", "কুরআন, জিকির ও দৈনন্দিন দায়িত্বে ভারসাম্য", 400, 800),
    LUMINOUS(4, "আলোকিত পথিক", "নিয়মিত ইবাদত, ফোকাস ও আত্মশুদ্ধির দৃঢ় পথচলা", 800, 1500),
    IHSAN(5, "ইহসান অগ্রযাত্রী", "অটল ধারাবাহিকতা ও কল্যাণময় জীবনের উজ্জ্বল অনুশীলন", 1500, null);

    companion object {
        fun forPoints(points: Int): NoorLevel {
            val safe = points.coerceAtLeast(0)
            return entries.lastOrNull { safe >= it.minPoints } ?: SEEKER
        }
    }
}

data class GamificationMission(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val current: Int,
    val target: Int,
    val rewardNoorPoints: Int,
    val domainLabelBn: String,
    val targetTabIndex: Int,
    val targetSubTabIndex: Int = 0
) {
    val isCompleted: Boolean get() = target > 0 && current >= target
    val progressFraction: Float
        get() = if (target <= 0) 0f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

data class AchievementMilestone(
    val id: String,
    val titleBn: String,
    val descriptionBn: String,
    val currentProgress: Int,
    val requiredProgress: Int,
    val domainLabelBn: String
) {
    val unlocked: Boolean get() = currentProgress >= requiredProgress
    val progressFraction: Float
        get() = if (requiredProgress <= 0) 0f else (currentProgress.toFloat() / requiredProgress.toFloat()).coerceIn(0f, 1f)
}

data class GamificationSummary(
    val totalNoorPoints: Int = 0,
    val deenPoints: Int = 0,
    val lifeDisciplinePoints: Int = 0,
    val level: NoorLevel = NoorLevel.SEEKER,
    val levelProgressFraction: Float = 0f,
    val pointsToNextLevel: Int = 150,
    val todayEarnedPoints: Int = 0,
    val dailyMissions: List<GamificationMission> = emptyList(),
    val weeklyMissions: List<GamificationMission> = emptyList(),
    val milestones: List<AchievementMilestone> = emptyList(),
    val disclaimerBn: String = ETHICAL_DISCLAIMER_BN
) {
    val completedDailyCount: Int get() = dailyMissions.count { it.isCompleted }
    val completedWeeklyCount: Int get() = weeklyMissions.count { it.isCompleted }
    val unlockedMilestonesCount: Int get() = milestones.count { it.unlocked }

    companion object {
        const val ETHICAL_DISCLAIMER_BN =
            "দ্বীনলিপি নূর ও অর্জনসমূহ কেবল নিজের ধারাবাহিকতা বোঝা ও ভালো কাজে উৎসাহ পাওয়ার একটি প্রতীকী ব্যবস্থা। কোনো ইবাদত কবুল হওয়া বা আখিরাতের মর্যাদা কোনো অ্যাপ নির্ধারণ করে না।"
    }
}

/**
 * Pure, non-punitive, accumulative gamification engine computed from persisted Room entities.
 * Respects strict separation: NEVER merges JannahGardenService's paradise-tree gate with
 * LifeGrowthService's habit/discipline indicators, and NEVER deducts points on missed days.
 */
object GamificationService {

    fun computeSummary(
        todayDate: String,
        prayerRecords: List<PrayerRecordEntity> = emptyList(),
        sunnahRecords: List<SunnahRecordEntity> = emptyList(),
        quranHistory: List<QuranHistoryEntity> = emptyList(),
        quranDailyAyahProgress: List<QuranDailyAyahProgressEntity> = emptyList(),
        afterPrayerAmalLogs: List<AfterPrayerAmalLogEntity> = emptyList(),
        morningEveningAdhkarLogs: List<MorningEveningAdhkarLogEntity> = emptyList(),
        tasbihSessions: List<TasbihSessionEntity> = emptyList(),
        habits: List<HabitEntity> = emptyList(),
        habitLogs: List<HabitLogEntity> = emptyList(),
        deeds: List<DeedEntity> = emptyList(),
        routineLogs: List<RoutineLogEntity> = emptyList(),
        tasks: List<TaskEntity> = emptyList(),
        goals: List<GoalEntity> = emptyList(),
        focusSessions: List<FocusSessionEntity> = emptyList(),
        savingsDeposits: List<SavingsDepositEntity> = emptyList(),
        reviews: List<ReviewEntity> = emptyList(),
        journeyHeart: JourneyHeartStatus? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): GamificationSummary {
        val last7Dates = BengaliFormat.lastNDates(7, nowMillis).toSet()
        val habitsById = habits.associateBy { it.id }

        // --- Cumulative Deen Points (Never decremented on missed days) ---
        val fardCompletedTotal = prayerRecords.count { it.status == "COMPLETED" }
        val jamaatBonusTotal = prayerRecords.count { it.status == "COMPLETED" && it.isJamaat }
        val sunnahCompletedTotal = sunnahRecords.count { it.completed }
        val quranUnitsTotal = maxOf(quranHistory.size, quranDailyAyahProgress.size)
        val adhkarUnitsTotal = morningEveningAdhkarLogs.count { it.completed } +
            afterPrayerAmalLogs.count { it.completed }
        val tasbihCountTotal = tasbihSessions.sumOf { it.count.coerceAtLeast(0) }
        val charityDepositsTotal = savingsDeposits.size

        val deenPoints = (
            (fardCompletedTotal * 10) +
                (jamaatBonusTotal * 3) +
                (sunnahCompletedTotal * 4) +
                (quranUnitsTotal * 5) +
                (adhkarUnitsTotal * 5) +
                ((tasbihCountTotal / 33) * 4) +
                (charityDepositsTotal * 12)
            ).coerceAtLeast(0)

        // --- Cumulative Life Discipline Points (Never decremented on missed days) ---
        val habitCompletedLogsTotal = habitLogs.count { log ->
            val target = habitsById[log.habitId]?.dailyTarget ?: 1
            log.count >= target.coerceAtLeast(1)
        }
        val routinesCompletedTotal = routineLogs.count { it.completed }
        val tasksDoneTotal = tasks.count { it.done }
        val goalsDoneTotal = goals.count { it.done }
        val focusCompletedTotal = focusSessions.count { it.status == FocusSessionStatus.COMPLETED }
        val reviewsTotal = reviews.size
        val goodDeedsTotal = deeds.count { it.type == "good" }

        val lifeDisciplinePoints = (
            (habitCompletedLogsTotal * 8) +
                (routinesCompletedTotal * 6) +
                (tasksDoneTotal * 7) +
                (goalsDoneTotal * 25) +
                (focusCompletedTotal * 10) +
                (reviewsTotal * 10) +
                (goodDeedsTotal * 5)
            ).coerceAtLeast(0)

        val totalNoorPoints = deenPoints + lifeDisciplinePoints
        val level = NoorLevel.forPoints(totalNoorPoints)
        val levelProgressFraction = if (level.nextLevelPoints == null) {
            1f
        } else {
            val span = (level.nextLevelPoints - level.minPoints).coerceAtLeast(1)
            ((totalNoorPoints - level.minPoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
        val pointsToNextLevel = level.nextLevelPoints?.let { (it - totalNoorPoints).coerceAtLeast(0) } ?: 0

        // --- Today Metrics ---
        val todayPrayers = prayerRecords.count { it.date == todayDate && it.status == "COMPLETED" }
        val todayQuranAyahs = quranDailyAyahProgress.count { it.dateKey == todayDate }
        val todayAdhkarOrTasbih = morningEveningAdhkarLogs.count { it.date == todayDate && it.completed } +
            afterPrayerAmalLogs.count { it.date == todayDate && it.completed } +
            tasbihSessions.count { it.date == todayDate && it.count > 0 }
        val todayCompletedHabits = habitLogs.count { log ->
            if (log.date != todayDate) false
            else {
                val target = habitsById[log.habitId]?.dailyTarget ?: 1
                log.count >= target.coerceAtLeast(1)
            }
        }
        val todayRoutineDone = routineLogs.count { it.date == todayDate && it.completed }
        val todayFocusDone = focusSessions.count {
            it.status == FocusSessionStatus.COMPLETED && it.dateKey == todayDate
        }
        val todayTasksDone = tasks.count { it.done && it.deadline == todayDate }
        val todayDisciplineActions = todayRoutineDone + todayFocusDone + todayTasksDone

        val todayEarnedPoints = (todayPrayers * 10) +
            (todayQuranAyahs * 5) +
            (todayAdhkarOrTasbih * 5) +
            (todayCompletedHabits * 8) +
            (todayRoutineDone * 6) +
            (todayFocusDone * 10) +
            (todayTasksDone * 7)

        // --- Weekly Metrics (last 7 days in Asia/Dhaka) ---
        val weeklyPrayers = prayerRecords.count { it.date in last7Dates && it.status == "COMPLETED" }
        val weeklyQuranUnits = maxOf(
            quranDailyAyahProgress.count { it.dateKey in last7Dates },
            quranHistory.count {
                BengaliFormat.todayDateKey(it.readAt) in last7Dates
            }
        )
        val weeklyActiveAmalDays = (
            prayerRecords.filter { it.status == "COMPLETED" && it.date in last7Dates }.map { it.date } +
                habitLogs.filter { it.count > 0 && it.date in last7Dates }.map { it.date }
            ).distinct().size
        val weeklyGenerosityOrReview = savingsDeposits.count { it.date in last7Dates } +
            reviews.count { it.date in last7Dates } +
            deeds.count { it.type == "good" && it.date in last7Dates }

        val dailyMissions = listOf(
            GamificationMission(
                id = "daily_prayers",
                titleBn = "আজ অন্তত ৩ ওয়াক্ত ফরজ সালাত",
                subtitleBn = "নামাজ ট্র্যাকারে ওয়াক্ত সম্পন্ন হিসেবে রেকর্ড করুন",
                current = todayPrayers.coerceAtMost(3),
                target = 3,
                rewardNoorPoints = 30,
                domainLabelBn = "দীন",
                targetTabIndex = 2,
                targetSubTabIndex = 0
            ),
            GamificationMission(
                id = "daily_quran",
                titleBn = "কুরআন তিলাওয়াত বা আয়াত পাঠ",
                subtitleBn = "কুরআন রিডার থেকে অন্তত ১টি আয়াত চিহ্নিত করুন",
                current = todayQuranAyahs.coerceAtMost(1),
                target = 1,
                rewardNoorPoints = 15,
                domainLabelBn = "দীন",
                targetTabIndex = 5,
                targetSubTabIndex = 0
            ),
            GamificationMission(
                id = "daily_adhkar",
                titleBn = "সকাল-সন্ধ্যার জিকির বা আমল",
                subtitleBn = "ইবাদত ট্যাব থেকে সকাল-সন্ধ্যার আমল সম্পন্ন করুন",
                current = todayAdhkarOrTasbih.coerceAtMost(1),
                target = 1,
                rewardNoorPoints = 15,
                domainLabelBn = "দীন",
                targetTabIndex = 2,
                targetSubTabIndex = 2
            ),
            GamificationMission(
                id = "daily_habit",
                titleBn = "দৈনিক ১টি আমল বা অভ্যাস সম্পন্ন",
                subtitleBn = "জীবন ট্যাবের অভ্যাস অংশে লক্ষ্য পূরণ করুন",
                current = todayCompletedHabits.coerceAtMost(1),
                target = 1,
                rewardNoorPoints = 15,
                domainLabelBn = "দীন ও চরিত্র",
                targetTabIndex = 1,
                targetSubTabIndex = 4
            ),
            GamificationMission(
                id = "daily_discipline",
                titleBn = "১টি রুটিন, কাজ বা ফোকাস সেশন",
                subtitleBn = "জীবন ব্যবস্থাপনা ও গভীর মনোযোগ বজায় রাখুন",
                current = todayDisciplineActions.coerceAtMost(1),
                target = 1,
                rewardNoorPoints = 20,
                domainLabelBn = "জীবন শৃঙ্খলা",
                targetTabIndex = 1,
                targetSubTabIndex = 0
            )
        )

        val weeklyMissions = listOf(
            GamificationMission(
                id = "weekly_prayers",
                titleBn = "সপ্তাহে ১৫+ ওয়াক্ত সালাতের ধারাবাহিকতা",
                subtitleBn = "বিগত ৭ দিনে আদায় করা মোট ফরজ সালাত",
                current = weeklyPrayers.coerceAtMost(15),
                target = 15,
                rewardNoorPoints = 50,
                domainLabelBn = "দীন",
                targetTabIndex = 2,
                targetSubTabIndex = 0
            ),
            GamificationMission(
                id = "weekly_quran",
                titleBn = "সপ্তাহে কুরআনের ১০টি আয়াত বা পাঠ",
                subtitleBn = "নিয়মিত তিলাওয়াত ও বুঝে পড়ার চর্চা",
                current = weeklyQuranUnits.coerceAtMost(10),
                target = 10,
                rewardNoorPoints = 40,
                domainLabelBn = "দীন",
                targetTabIndex = 5,
                targetSubTabIndex = 0
            ),
            GamificationMission(
                id = "weekly_active_days",
                titleBn = "সপ্তাহে ৫ দিন নিয়মিত আমল ও চর্চা",
                subtitleBn = "সক্রিয় দিনের ভিত্তিতে সাপ্তাহিক স্থিরতা",
                current = weeklyActiveAmalDays.coerceAtMost(5),
                target = 5,
                rewardNoorPoints = 45,
                domainLabelBn = "ধারাবাহিকতা",
                targetTabIndex = 1,
                targetSubTabIndex = 4
            ),
            GamificationMission(
                id = "weekly_charity_review",
                titleBn = "বারাকাহ সদকা বা দৈনিক মুহাসাবাহ",
                subtitleBn = "সপ্তাহে অন্তত ১টি সদকা, ভালো কাজ বা আত্মমূল্যায়ন",
                current = weeklyGenerosityOrReview.coerceAtMost(1),
                target = 1,
                rewardNoorPoints = 25,
                domainLabelBn = "কল্যাণ ও আত্মশুদ্ধি",
                targetTabIndex = 6,
                targetSubTabIndex = 0
            )
        )

        val bestStreak = maxOf(
            journeyHeart?.bestStreak ?: 0,
            journeyHeart?.currentStreak ?: 0
        )
        val totalCompletedHabitDays = journeyHeart?.completedDaysCount ?: habitLogs.map { it.date }.distinct().size

        val milestones = listOf(
            AchievementMilestone(
                id = "milestone_first_prayer",
                titleBn = "প্রথম সালাত লগ",
                descriptionBn = "নামাজ ট্র্যাকারে প্রথম ওয়াক্ত সম্পন্ন হিসেবে রেকর্ড",
                currentProgress = fardCompletedTotal.coerceAtMost(1),
                requiredProgress = 1,
                domainLabelBn = "সালাত"
            ),
            AchievementMilestone(
                id = "milestone_quran_companion",
                titleBn = "কুরআনের সাথী",
                descriptionBn = "মোট ৩০টি কুরআন আয়াত বা তিলাওয়াত সেশন সম্পন্ন",
                currentProgress = quranUnitsTotal.coerceAtMost(30),
                requiredProgress = 30,
                domainLabelBn = "কুরআন"
            ),
            AchievementMilestone(
                id = "milestone_7_day_streak",
                titleBn = "৭ দিনের ধারাবাহিকতা",
                descriptionBn = "টানা ৭ দিন অন্তত একটি ভালো অভ্যাস সম্পন্ন",
                currentProgress = bestStreak.coerceAtMost(7),
                requiredProgress = 7,
                domainLabelBn = "ধারাবাহিকতা"
            ),
            AchievementMilestone(
                id = "milestone_30_day_journey",
                titleBn = "৩০ দিনের অটল যাত্রা",
                descriptionBn = "৩০ দিনের যাত্রা হৃদয়ে অন্তত ২০টি সক্রিয় দিন পূর্ণ",
                currentProgress = totalCompletedHabitDays.coerceAtMost(20),
                requiredProgress = 20,
                domainLabelBn = "স্থিরতা"
            ),
            AchievementMilestone(
                id = "milestone_tasbih_100",
                titleBn = "তাসবীহ শতক",
                descriptionBn = "ডিজিটাল তাসবীহে মোট ৩০০+ বার আল্লাহর স্মরণ",
                currentProgress = tasbihCountTotal.coerceAtMost(300),
                requiredProgress = 300,
                domainLabelBn = "যিকির"
            ),
            AchievementMilestone(
                id = "milestone_sadaqah",
                titleBn = "দাতার হাত (সদকা)",
                descriptionBn = "সদকা সঞ্চয়ে অন্তত ৩টি জমা রেকর্ড",
                currentProgress = charityDepositsTotal.coerceAtMost(3),
                requiredProgress = 3,
                domainLabelBn = "সদকা"
            ),
            AchievementMilestone(
                id = "milestone_focus_master",
                titleBn = "গভীর মনোযোগী",
                descriptionBn = "৫টি ফোকাস সেশন সম্পন্ন করা",
                currentProgress = focusCompletedTotal.coerceAtMost(5),
                requiredProgress = 5,
                domainLabelBn = "ফোকাস"
            ),
            AchievementMilestone(
                id = "milestone_muhasabah",
                titleBn = "দৈনিক আত্মসমালোচক",
                descriptionBn = "৩ দিন দৈনিক রিভিউ (মুহাসাবাহ) সম্পন্ন করা",
                currentProgress = reviewsTotal.coerceAtMost(3),
                requiredProgress = 3,
                domainLabelBn = "আত্মশুদ্ধি"
            )
        )

        return GamificationSummary(
            totalNoorPoints = totalNoorPoints,
            deenPoints = deenPoints,
            lifeDisciplinePoints = lifeDisciplinePoints,
            level = level,
            levelProgressFraction = levelProgressFraction,
            pointsToNextLevel = pointsToNextLevel,
            todayEarnedPoints = todayEarnedPoints,
            dailyMissions = dailyMissions,
            weeklyMissions = weeklyMissions,
            milestones = milestones
        )
    }
}

