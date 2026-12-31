package com.iqra.deenlipi.services

import android.content.Context
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AcademyProgressEntity
import com.iqra.deenlipi.data.AfterPrayerAmalLogEntity
import com.iqra.deenlipi.data.BarakahTransactionEntity
import com.iqra.deenlipi.data.DawahContactEntity
import com.iqra.deenlipi.data.DawahDailyChecklistEntity
import com.iqra.deenlipi.data.DeedEntity
import com.iqra.deenlipi.data.FavoriteDuaEntity
import com.iqra.deenlipi.data.FocusSessionEntity
import com.iqra.deenlipi.data.GoalEntity
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.HabitLogEntity
import com.iqra.deenlipi.data.InterestPurificationEntity
import com.iqra.deenlipi.data.MorningEveningAdhkarLogEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.QarzHasanaEntity
import com.iqra.deenlipi.data.QuranBookmarkEntity
import com.iqra.deenlipi.data.QuranDailyAyahProgressEntity
import com.iqra.deenlipi.data.QuranHistoryEntity
import com.iqra.deenlipi.data.QuranLastReadEntity
import com.iqra.deenlipi.data.RamadanDayLogEntity
import com.iqra.deenlipi.data.ReviewEntity
import com.iqra.deenlipi.data.RijalulFajrAttendanceEntity
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import com.iqra.deenlipi.data.RoutineEntity
import com.iqra.deenlipi.data.RoutineLogEntity
import com.iqra.deenlipi.data.SavingsDepositEntity
import com.iqra.deenlipi.data.SavingsGoalEntity
import com.iqra.deenlipi.data.SunnahRecordEntity
import com.iqra.deenlipi.data.TasbihSessionEntity
import com.iqra.deenlipi.data.TaskEntity

/**
 * Enumerates every data-dependent module in Deenlipi so users can be invited
 * to explore functional sample data anywhere in the app and delete it cleanly later.
 */
enum class SampleDataFeature(
    val key: String,
    val titleBn: String,
    val promptTitleBn: String,
    val promptBodyBn: String
) {
    ALL(
        key = "all",
        titleBn = "সব ফিচার",
        promptTitleBn = "নমুনা ডেটা দিয়ে অ্যাপের সব ফিচার দেখবেন?",
        promptBodyBn = "নামাজ, রিজালুল ফজর, বারাকাহ খাতা, রুটিন, কুরআন ও অগ্রগতি—সব জায়গায় কার্যকরী নমুনা ডেটা লোড হবে। বুঝে নিলে পরে ১ ট্যাপে মুছে ফেলতে পারবেন।"
    ),
    HOME(
        key = "home",
        titleBn = "হোম ড্যাশবোর্ড",
        promptTitleBn = "অ্যাপটি সহজে বুঝতে নমুনা ডেটা দেখতে চান?",
        promptBodyBn = "সব ফিচারে বাস্তবসম্মত ও কার্যকরী নমুনা ডেটা যুক্ত হবে—যাতে প্রতিটি ফিচার কীভাবে কাজ করে তা সাথে সাথে বোঝা যায়। পরে ১ ট্যাপে সব নমুনা মুছে ফেলা যাবে।"
    ),
    PRAYER_IBADAT(
        key = "prayer_ibadat",
        titleBn = "ইবাদত ও ওয়াক্ত ট্র্যাকার",
        promptTitleBn = "ওয়াক্ত ট্র্যাকার ও আমল বুঝতে নমুনা ডেটা দেখবেন?",
        promptBodyBn = "বিগত কয়েক দিনের জামাত/একাকী নামাজ, সুন্নাত, নামাজের পরের আমল ও সকাল-সন্ধ্যার আযকারের কার্যকরী নমুনা যুক্ত হবে—পরে ১ ট্যাপে মুছতে পারবেন।"
    ),
    RIJALUL_FAJR_DAWAH(
        key = "rijalul_fajr_dawah",
        titleBn = "রিজালুল ফজর ও দাওয়াহ",
        promptTitleBn = "রিজালুল ফজর ও দাওয়াহ বুঝতে নমুনা ডেটা দেখবেন?",
        promptBodyBn = "৪ জন নমুনা মুসল্লি (ধারাবাহিক স্ট্রিক, গ্যাপ-রিসেট ও ৪০-দিন সনদ প্রস্তুত), দাওয়াহ তালিকা ও চেকলিস্ট লোড হবে—পরে ১ ট্যাপে মুছে ফেলা যাবে।"
    ),
    BARAKAH(
        key = "barakah",
        titleBn = "বারাকাহ আর্থিক খাতা",
        promptTitleBn = "আয়-ব্যয়, করজে হাসানা ও সদকা বুঝতে নমুনা ডেটা দেখবেন?",
        promptBodyBn = "হালাল আয়-ব্যয়, অপচয় সূচক, করজে হাসানা, সুদ পরিশুদ্ধি ও গোপন সদকা তহবিলের কার্যকরী নমুনা যুক্ত হবে—পরে ১ ট্যাপে মুছে ফেলতে পারবেন।"
    ),
    MY_LIFE(
        key = "my_life",
        titleBn = "জীবন (রুটিন, কাজ, লক্ষ্য ও ফোকাস)",
        promptTitleBn = "রুটিন, কাজ, লক্ষ্য ও ফোকাস বুঝতে নমুনা ডেটা দেখবেন?",
        promptBodyBn = "দৈনিক রুটিন, করণীয় কাজ, লক্ষ্য, অভ্যাস ও ফোকাস সেশনের কার্যকরী নমুনা ডেটা লোড হবে—পরে ১ ট্যাপে মুছতে পারবেন।"
    ),
    QURAN(
        key = "quran",
        titleBn = "কুরআন তিলাওয়াত ও বুকমার্ক",
        promptTitleBn = "কুরআন বুকমার্ক ও অগ্রগতি বুঝতে নমুনা ডেটা দেখবেন?",
        promptBodyBn = "প্রিয় আয়াত বুকমার্ক, পাঠের ইতিহাস ও সাপ্তাহিক তিলাওয়াত অগ্রগতির নমুনা যুক্ত হবে—পরে ১ ট্যাপে মুছে ফেলা যাবে।"
    ),
    PROGRESS_REVIEW(
        key = "progress_review",
        titleBn = "অগ্রগতি চার্ট ও আত্মসমালোচনা",
        promptTitleBn = "৭ দিনের চার্ট ও আত্মসমালোচনা বুঝতে নমুনা ডেটা দেখবেন?",
        promptBodyBn = "সাপ্তাহিক অগ্রগতির চার্ট, মুড ট্র্যাকার ও দৈনিক আত্মসমালোচনার কার্যকরী নমুনা লোড হবে—পরে ১ ট্যাপে মুছে ফেলতে পারবেন।"
    ),
    TASBIH(
        key = "tasbih",
        titleBn = "ডিজিটাল তাসবিহ",
        promptTitleBn = "তাসবিহ সেশন ও পরিসংখ্যান বুঝতে নমুনা ডেটা দেখবেন?",
        promptBodyBn = "গত কয়েক দিনের সম্পন্ন তাসবিহ সেশনের নমুনা যুক্ত হবে—পরে ১ ট্যাপে মুছতে পারবেন।"
    ),
    RAMADAN(
        key = "ramadan",
        titleBn = "রমজান আমল লগ",
        promptTitleBn = "রমজান আমল ট্র্যাকার বুঝতে নমুনা ডেটা দেখবেন?",
        promptBodyBn = "রোজা, তারাবীহ, সাহরি-ইফতার ও কুরআন পারা লগের কার্যকরী নমুনা যুক্ত হবে—পরে ১ ট্যাপে মুছতে পারবেন।"
    ),
    ACADEMY(
        key = "academy",
        titleBn = "ইসলামিক একাডেমি",
        promptTitleBn = "একাডেমি অগ্রগতি ও XP বুঝতে নমুনা ডেটা দেখবেন?",
        promptBodyBn = "সম্পন্ন পাঠ ও XP-এর নমুনা অগ্রগতি যুক্ত হবে—পরে ১ ট্যাপে মুছে ফেলতে পারবেন।"
    ),
    MASNUN_DUA(
        key = "masnun_dua",
        titleBn = "মাসনুন দোয়া",
        promptTitleBn = "প্রিয় দোয়া তালিকা বুঝতে নমুনা ডেটা দেখবেন?",
        promptBodyBn = "কয়েকটি জনপ্রিয় মাসনুন দোয়া প্রিয় তালিকায় নমুনা হিসেবে যুক্ত হবে—পরে ১ ট্যাপে মুছতে পারবেন।"
    )
}

/**
 * Snapshot describing whether any surgical sample records currently exist in the database.
 */
data class SampleDataState(
    val hasSampleData: Boolean = false,
    val sampleRecordCount: Int = 0
)

/**
 * Tracks non-prefix-keyed sample items (FavoriteDua, AcademyProgress, RamadanDayLog, QuranLastRead)
 * and user-dismissed feature prompts safely in SharedPreferences without touching Room schema.
 */
object SampleDataTracker {
    const val DEMO_ID_PREFIX = "demo_"
    const val DEMO_NOTE_TAG = "[নমুনা]"
    const val SAMPLE_LAST_READ_SURAH = 67
    const val SAMPLE_LAST_READ_AYAH = 1

    private const val PREFS_NAME = "deenlipi_sample_data_prefs"
    private const val KEY_FAV_DUA_IDS = "tracked_fav_dua_ids"
    private const val KEY_ACADEMY_LESSON_IDS = "tracked_academy_lesson_ids"
    private const val KEY_RAMADAN_DATES = "tracked_ramadan_dates"
    private const val KEY_SET_QURAN_LAST_READ = "tracked_set_quran_last_read"
    private const val KEY_DISMISSED_FEATURES = "dismissed_prompt_features"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isDemoId(id: String?): Boolean = id?.startsWith(DEMO_ID_PREFIX) == true

    fun recordTrackedExtras(
        context: Context,
        insertedFavDuaIds: Set<String>,
        insertedAcademyLessonIds: Set<String>,
        insertedRamadanDates: Set<String>,
        insertedQuranLastRead: Boolean
    ) {
        val p = prefs(context)
        val mergedDuas = getTrackedFavoriteDuaIds(context) + insertedFavDuaIds
        val mergedLessons = getTrackedAcademyLessonIds(context) + insertedAcademyLessonIds
        val mergedRamadan = getTrackedRamadanDates(context) + insertedRamadanDates
        p.edit()
            .putStringSet(KEY_FAV_DUA_IDS, mergedDuas)
            .putStringSet(KEY_ACADEMY_LESSON_IDS, mergedLessons)
            .putStringSet(KEY_RAMADAN_DATES, mergedRamadan)
            .putBoolean(KEY_SET_QURAN_LAST_READ, p.getBoolean(KEY_SET_QURAN_LAST_READ, false) || insertedQuranLastRead)
            .apply()
    }

    fun getTrackedFavoriteDuaIds(context: Context?): Set<String> {
        if (context == null) return emptySet()
        return prefs(context).getStringSet(KEY_FAV_DUA_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun getTrackedAcademyLessonIds(context: Context?): Set<String> {
        if (context == null) return emptySet()
        return prefs(context).getStringSet(KEY_ACADEMY_LESSON_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun getTrackedRamadanDates(context: Context?): Set<String> {
        if (context == null) return emptySet()
        return prefs(context).getStringSet(KEY_RAMADAN_DATES, emptySet())?.toSet() ?: emptySet()
    }

    fun didSampleSetQuranLastRead(context: Context?): Boolean {
        if (context == null) return false
        return prefs(context).getBoolean(KEY_SET_QURAN_LAST_READ, false)
    }

    fun clearTrackedExtras(context: Context?) {
        if (context == null) return
        prefs(context).edit()
            .remove(KEY_FAV_DUA_IDS)
            .remove(KEY_ACADEMY_LESSON_IDS)
            .remove(KEY_RAMADAN_DATES)
            .putBoolean(KEY_SET_QURAN_LAST_READ, false)
            .apply()
    }

    fun isPromptDismissed(context: Context?, feature: SampleDataFeature): Boolean {
        if (context == null) return false
        val dismissed = prefs(context).getStringSet(KEY_DISMISSED_FEATURES, emptySet()) ?: emptySet()
        return feature.key in dismissed
    }

    fun dismissPrompt(context: Context?, feature: SampleDataFeature) {
        if (context == null) return
        val p = prefs(context)
        val updated = (p.getStringSet(KEY_DISMISSED_FEATURES, emptySet()) ?: emptySet()) + feature.key
        p.edit().putStringSet(KEY_DISMISSED_FEATURES, updated).apply()
    }

    fun clearDismissedPrompts(context: Context?) {
        if (context == null) return
        prefs(context).edit().remove(KEY_DISMISSED_FEATURES).apply()
    }
}

data class SampleDataPayload(
    val deeds: List<DeedEntity>,
    val habits: List<HabitEntity>,
    val habitLogs: List<HabitLogEntity>,
    val goals: List<GoalEntity>,
    val tasks: List<TaskEntity>,
    val routines: List<RoutineEntity>,
    val routineLogs: List<RoutineLogEntity>,
    val reviews: List<ReviewEntity>,
    val savingsGoals: List<SavingsGoalEntity>,
    val savingsDeposits: List<SavingsDepositEntity>,
    val barakahTransactions: List<BarakahTransactionEntity>,
    val qarzHasanaEntries: List<QarzHasanaEntity>,
    val interestPurifications: List<InterestPurificationEntity>,
    val prayerRecords: List<PrayerRecordEntity>,
    val sunnahRecords: List<SunnahRecordEntity>,
    val afterPrayerAmalLogs: List<AfterPrayerAmalLogEntity>,
    val morningEveningAdhkarLogs: List<MorningEveningAdhkarLogEntity>,
    val tasbihSessions: List<TasbihSessionEntity>,
    val focusSessions: List<FocusSessionEntity>,
    val quranBookmarks: List<QuranBookmarkEntity>,
    val quranHistory: List<QuranHistoryEntity>,
    val quranDailyAyahProgress: List<QuranDailyAyahProgressEntity>,
    val quranLastReadCandidate: QuranLastReadEntity,
    val favoriteDuaIds: List<String>,
    val ramadanLogs: List<RamadanDayLogEntity>,
    val academyProgress: List<AcademyProgressEntity>,
    val rijalulFajrChildren: List<RijalulFajrChildEntity>,
    val rijalulFajrAttendances: List<RijalulFajrAttendanceEntity>,
    val dawahContacts: List<DawahContactEntity>,
    val dawahChecklists: List<DawahDailyChecklistEntity>
)

/**
 * Generates realistic, culturally authentic, fully interactive Bangladeshi Muslim sample data
 * across every data-driven feature in Deenlipi. Every item carries deterministic `demo_` IDs
 * so it can be inserted idempotently and deleted surgically without ever affecting user data.
 */
object SampleDataService {

    fun buildFullSamplePayload(
        campaignId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): SampleDataPayload {
        val today = BengaliFormat.todayDateKey(nowMillis)
        val yesterday = BengaliFormat.dateKeyForOffsetDays(-1, nowMillis)
        val twoDaysAgo = BengaliFormat.dateKeyForOffsetDays(-2, nowMillis)
        val threeDaysAgo = BengaliFormat.dateKeyForOffsetDays(-3, nowMillis)
        val fourDaysAgo = BengaliFormat.dateKeyForOffsetDays(-4, nowMillis)
        val fiveDaysAgo = BengaliFormat.dateKeyForOffsetDays(-5, nowMillis)
        val tomorrow = BengaliFormat.dateKeyForOffsetDays(1, nowMillis)
        val nextWeek = BengaliFormat.dateKeyForOffsetDays(7, nowMillis)
        val nextMonth = BengaliFormat.dateKeyForOffsetDays(30, nowMillis)
        val dayMs = 86_400_000L

        // 1. Habits & 5-day streak logs
        val habitFajr = HabitEntity(
            id = "demo_habit_fajr",
            title = "[নমুনা] ফজরের নামাজ জামাতে আদায়",
            dailyTarget = 1,
            sortOrder = 1,
            createdAt = nowMillis - 5 * dayMs,
            updatedAt = nowMillis
        )
        val habitQuran = HabitEntity(
            id = "demo_habit_quran",
            title = "[নমুনা] প্রতিদিন ১০ আয়াত কুরআন তিলাওয়াত",
            dailyTarget = 1,
            sortOrder = 2,
            createdAt = nowMillis - 5 * dayMs,
            updatedAt = nowMillis
        )
        val habitIstighfar = HabitEntity(
            id = "demo_habit_istighfar",
            title = "[নমুনা] সকাল-সন্ধ্যা ইস্তিগফার ও দরুদ",
            dailyTarget = 2,
            sortOrder = 3,
            createdAt = nowMillis - 4 * dayMs,
            updatedAt = nowMillis
        )
        val habits = listOf(habitFajr, habitQuran, habitIstighfar)
        val habitLogs = listOf(
            HabitLogEntity(id = "demo_hlog_fajr_0", habitId = habitFajr.id, date = today, count = 1, createdAt = nowMillis, updatedAt = nowMillis),
            HabitLogEntity(id = "demo_hlog_fajr_1", habitId = habitFajr.id, date = yesterday, count = 1, createdAt = nowMillis - dayMs, updatedAt = nowMillis - dayMs),
            HabitLogEntity(id = "demo_hlog_fajr_2", habitId = habitFajr.id, date = twoDaysAgo, count = 1, createdAt = nowMillis - 2 * dayMs, updatedAt = nowMillis - 2 * dayMs),
            HabitLogEntity(id = "demo_hlog_fajr_3", habitId = habitFajr.id, date = threeDaysAgo, count = 1, createdAt = nowMillis - 3 * dayMs, updatedAt = nowMillis - 3 * dayMs),
            HabitLogEntity(id = "demo_hlog_quran_0", habitId = habitQuran.id, date = today, count = 1, createdAt = nowMillis, updatedAt = nowMillis),
            HabitLogEntity(id = "demo_hlog_quran_1", habitId = habitQuran.id, date = yesterday, count = 1, createdAt = nowMillis - dayMs, updatedAt = nowMillis - dayMs),
            HabitLogEntity(id = "demo_hlog_quran_2", habitId = habitQuran.id, date = twoDaysAgo, count = 1, createdAt = nowMillis - 2 * dayMs, updatedAt = nowMillis - 2 * dayMs),
            HabitLogEntity(id = "demo_hlog_istighfar_0", habitId = habitIstighfar.id, date = today, count = 1, createdAt = nowMillis, updatedAt = nowMillis),
            HabitLogEntity(id = "demo_hlog_istighfar_1", habitId = habitIstighfar.id, date = yesterday, count = 2, createdAt = nowMillis - dayMs, updatedAt = nowMillis - dayMs)
        )

        // 2. Daily Good Deeds & Corrections
        val deeds = listOf(
            DeedEntity(
                id = "demo_deed_good_1",
                date = today,
                type = "good",
                title = "[নমুনা] মা-বাবার খোঁজখবর নেওয়া ও সালাম দেওয়া",
                createdAt = nowMillis - 7_200_000L,
                updatedAt = nowMillis - 7_200_000L
            ),
            DeedEntity(
                id = "demo_deed_good_2",
                date = today,
                type = "good",
                title = "[নমুনা] মসজিদের মুসল্লিদের সাথে হাসিমুখে কুশল বিনিময়",
                createdAt = nowMillis - 3_600_000L,
                updatedAt = nowMillis - 3_600_000L
            ),
            DeedEntity(
                id = "demo_deed_corr_1",
                date = today,
                type = "correction",
                title = "[নমুনা] ঘুমানোর আগে অপ্রয়োজনীয় ফোন স্ক্রল কমানো",
                createdAt = nowMillis - 1_800_000L,
                updatedAt = nowMillis - 1_800_000L
            ),
            DeedEntity(
                id = "demo_deed_good_3",
                date = yesterday,
                type = "good",
                title = "[নমুনা] গোপনে একজন অভাবী মানুষকে সাহায্য করা",
                createdAt = nowMillis - dayMs,
                updatedAt = nowMillis - dayMs
            )
        )

        // 3. Goals & Tasks
        val goalDeen = GoalEntity(
            id = "demo_goal_deen",
            title = "[নমুনা] ৪০ দিন ধারাবাহিক জামাতে ফজর ও সূরা মুলক আমল",
            category = "দ্বীন",
            deadline = nextMonth,
            manualProgress = 65,
            createdAt = nowMillis - 5 * dayMs,
            updatedAt = nowMillis
        )
        val goalStudy = GoalEntity(
            id = "demo_goal_study",
            title = "[নমুনা] দক্ষতা উন্নয়ন ও সাপ্তাহিক পড়াশোনার লক্ষ্য",
            category = "শিক্ষা",
            deadline = nextMonth,
            manualProgress = 45,
            createdAt = nowMillis - 4 * dayMs,
            updatedAt = nowMillis
        )
        val goals = listOf(goalDeen, goalStudy)
        val tasks = listOf(
            TaskEntity(
                id = "demo_task_1",
                title = "[নমুনা] এশার পর সূরা আল-মুলক অর্থসহ তিলাওয়াত",
                deadline = today,
                priority = "MUST_DO",
                category = "দ্বীন",
                goalId = goalDeen.id,
                done = true,
                doneAt = nowMillis - 1_200_000L,
                createdAt = nowMillis - dayMs,
                updatedAt = nowMillis
            ),
            TaskEntity(
                id = "demo_task_2",
                title = "[নমুনা] গুরুত্বপূর্ণ নোট ও প্রজেক্ট রিভিশন (৪৫ মিনিট)",
                deadline = today,
                priority = "MUST_DO",
                category = "শিক্ষা",
                goalId = goalStudy.id,
                done = false,
                createdAt = nowMillis - dayMs,
                updatedAt = nowMillis
            ),
            TaskEntity(
                id = "demo_task_3",
                title = "[নমুনা] পরিবারের জন্য সাপ্তাহিক বাজার ও খোঁজখবর",
                deadline = tomorrow,
                priority = "SHOULD_DO",
                category = "পরিবার",
                goalId = null,
                done = false,
                createdAt = nowMillis - dayMs,
                updatedAt = nowMillis
            ),
            TaskEntity(
                id = "demo_task_4",
                title = "[নমুনা] মহল্লার দুই ভাইকে ফজরের দাওয়াত দেওয়া",
                deadline = nextWeek,
                priority = "SHOULD_DO",
                category = "দ্বীন",
                goalId = goalDeen.id,
                done = false,
                createdAt = nowMillis,
                updatedAt = nowMillis
            )
        )

        // 4. Routines & Routine Logs
        val routine1 = RoutineEntity(
            id = "demo_routine_1",
            title = "[নমুনা] ফজর পরবর্তী কুরআন তিলাওয়াত ও সকালের আযকার",
            startTime = "05:15",
            endTime = "06:00",
            daysOfWeek = "1,2,3,4,5,6,7",
            reminderEnabled = false,
            createdAt = nowMillis - 5 * dayMs,
            updatedAt = nowMillis
        )
        val routine2 = RoutineEntity(
            id = "demo_routine_2",
            title = "[নমুনা] মনোযোগী পড়াশোনা / কাজ (Deep Work)",
            startTime = "09:00",
            endTime = "11:30",
            daysOfWeek = "1,2,3,4,5,6,7",
            reminderEnabled = false,
            createdAt = nowMillis - 5 * dayMs,
            updatedAt = nowMillis
        )
        val routine3 = RoutineEntity(
            id = "demo_routine_3",
            title = "[নমুনা] মাগরিব পরবর্তী পরিবার ও আত্মসমালোচনা",
            startTime = "18:30",
            endTime = "19:30",
            daysOfWeek = "1,2,3,4,5,6,7",
            reminderEnabled = false,
            createdAt = nowMillis - 5 * dayMs,
            updatedAt = nowMillis
        )
        val routines = listOf(routine1, routine2, routine3)
        val routineLogs = listOf(
            RoutineLogEntity(id = "demo_rlog_1_0", routineId = routine1.id, date = today, completed = true, createdAt = nowMillis, updatedAt = nowMillis),
            RoutineLogEntity(id = "demo_rlog_1_1", routineId = routine1.id, date = yesterday, completed = true, createdAt = nowMillis - dayMs, updatedAt = nowMillis - dayMs),
            RoutineLogEntity(id = "demo_rlog_2_1", routineId = routine2.id, date = yesterday, completed = true, createdAt = nowMillis - dayMs, updatedAt = nowMillis - dayMs)
        )

        // 5. Daily Reviews & Wellbeing Analytics (3 days for lively charts!)
        val reviews = listOf(
            ReviewEntity(
                id = "demo_review_1",
                date = yesterday,
                goodDone = "[নমুনা] ফজর ও মাগরিব জামাতে আদায় এবং মা-বাবার খেদমত",
                toCorrect = "[নমুনা] রাত ১১টার পর ফোন ব্যবহার কমানো",
                timeUsedProperly = "হ্যাঁ",
                importantTasksFinished = "হ্যাঁ",
                improveTomorrow = "[নমুনা] সকাল ৯টার মধ্যে প্রধান কাজ শেষ করা",
                privateNote = "[নমুনা] আলহামদুলিল্লাহ, রুটিন মানায় মন শান্ত ছিল।",
                moodLevel = 5,
                gratitudeNote = "[নমুনা] সুস্থতা, পরিবার এবং জামাতে নামাজের তাওফিকের জন্য শুকরিয়া।",
                createdAt = nowMillis - dayMs,
                updatedAt = nowMillis - dayMs
            ),
            ReviewEntity(
                id = "demo_review_2",
                date = twoDaysAgo,
                goodDone = "[নমুনা] ১০ আয়াত কুরআন ও সকালের আযকার সম্পন্ন",
                toCorrect = "[নমুনা] আসরের আগে কিছুটা তাড়াহুড়ো হয়েছিল",
                timeUsedProperly = "আংশিক",
                importantTasksFinished = "হ্যাঁ",
                improveTomorrow = "[নমুনা] আজানের ১০ মিনিট আগেই ওযু করে প্রস্তুতি নেওয়া",
                privateNote = "[নমুনা] ছোট ছোট আমলে স্থিরতা আসছে।",
                moodLevel = 4,
                gratitudeNote = "[নমুনা] হালাল রিজিক ও ভালো সঙ্গীদের জন্য আলহামদুলিল্লাহ।",
                createdAt = nowMillis - 2 * dayMs,
                updatedAt = nowMillis - 2 * dayMs
            ),
            ReviewEntity(
                id = "demo_review_3",
                date = threeDaysAgo,
                goodDone = "[নমুনা] গোপন সদকা ও একজন বন্ধুকে নামাজের দাওয়াত",
                toCorrect = "[নমুনা] দুপুরে বিশ্রাম কিছুটা দীর্ঘ হয়ে গিয়েছিল",
                timeUsedProperly = "আংশিক",
                importantTasksFinished = "আংশিক",
                improveTomorrow = "[নমুনা] ফোকাস টাইমার দিয়ে পড়াশোনা শুরু করা",
                privateNote = "[নমুনা] নমুনা আত্মসমালোচনা এন্ট্রি।",
                moodLevel = 4,
                gratitudeNote = "[নমুনা] নিরাপদ বাসস্থান ও শান্তির নিদ্রার জন্য শুকরিয়া।",
                createdAt = nowMillis - 3 * dayMs,
                updatedAt = nowMillis - 3 * dayMs
            )
        )

        // 6. Barakah Financial Ledger, Qarz-e-Hasana, Purification & Sadaqah Savings
        val barakahTransactions = listOf(
            BarakahTransactionEntity(
                id = "demo_barakah_tx_1",
                type = "INCOME",
                title = "[নমুনা] মাসিক হালাল বেতন / আয়",
                categoryTag = "বেতন / ব্যবসা",
                iconEmoji = "💼",
                amount = 28000.0,
                isUnnecessary = false,
                dateKey = threeDaysAgo,
                createdAt = nowMillis - 3 * dayMs,
                updatedAt = nowMillis - 3 * dayMs
            ),
            BarakahTransactionEntity(
                id = "demo_barakah_tx_2",
                type = "EXPENSE",
                title = "[নমুনা] পরিবারের মাসিক বাজার ও খাদ্য",
                categoryTag = "বাজার ও খাবার",
                iconEmoji = "🛒",
                amount = 7500.0,
                isUnnecessary = false,
                dateKey = twoDaysAgo,
                createdAt = nowMillis - 2 * dayMs,
                updatedAt = nowMillis - 2 * dayMs
            ),
            BarakahTransactionEntity(
                id = "demo_barakah_tx_3",
                type = "SADAQAH",
                title = "[নমুনা] মসজিদ ও এতিমখানা গোপন সদকা",
                categoryTag = "সদকা ও দান",
                iconEmoji = "🤲",
                amount = 1000.0,
                isUnnecessary = false,
                dateKey = yesterday,
                createdAt = nowMillis - dayMs,
                updatedAt = nowMillis - dayMs
            ),
            BarakahTransactionEntity(
                id = "demo_barakah_tx_4",
                type = "EXPENSE",
                title = "[নমুনা] বাইরে অপ্রয়োজনীয় ফাস্টফুড খরচ",
                categoryTag = "বাইরের খাবার",
                iconEmoji = "🍔",
                amount = 650.0,
                isUnnecessary = true,
                dateKey = today,
                createdAt = nowMillis - 3_600_000L,
                updatedAt = nowMillis - 3_600_000L
            )
        )
        val qarzHasanaEntries = listOf(
            QarzHasanaEntity(
                id = "demo_qarz_given_1",
                personName = "[নমুনা] রাশেদুল ইসলাম ভাই",
                direction = "GIVEN",
                totalAmount = 5000.0,
                paidAmount = 2000.0,
                dueDateText = nextMonth,
                note = "জরুরি চিকিৎসার জন্য করজে হাসানা — ২,০০০ টাকা ফেরত পেয়েছি",
                settled = false,
                createdAt = nowMillis - 4 * dayMs,
                updatedAt = nowMillis - dayMs
            ),
            QarzHasanaEntity(
                id = "demo_qarz_taken_1",
                personName = "[নমুনা] মামুন ভাই (বইয়ের দোকান)",
                direction = "TAKEN",
                totalAmount = 1200.0,
                paidAmount = 0.0,
                dueDateText = nextWeek,
                note = "ইসলামিক বই কেনার বাকি টাকা — বেতন হলেই পরিশোধ ইনশাআল্লাহ",
                settled = false,
                createdAt = nowMillis - 2 * dayMs,
                updatedAt = nowMillis - 2 * dayMs
            )
        )
        val interestPurifications = listOf(
            InterestPurificationEntity(
                id = "demo_purify_1",
                sourceTitle = "[নমুনা] ব্যাংক সেভিংস অ্যাকাউন্টের অনাকাঙ্ক্ষিত সুদ",
                amount = 320.0,
                cleared = false,
                dateKey = yesterday,
                createdAt = nowMillis - dayMs,
                updatedAt = nowMillis - dayMs
            )
        )
        val savingsGoal = SavingsGoalEntity(
            id = "demo_savings_1",
            title = "[নমুনা] মাসিক গোপন সদকা ও রিজালুল ফজর নাস্তা তহবিল",
            targetAmount = 2000.0,
            deadline = nextMonth,
            donated = false,
            createdAt = nowMillis - 4 * dayMs,
            updatedAt = nowMillis
        )
        val savingsGoals = listOf(savingsGoal)
        val savingsDeposits = listOf(
            SavingsDepositEntity(
                id = "demo_deposit_1",
                savingsGoalId = savingsGoal.id,
                date = twoDaysAgo,
                amount = 500.0,
                note = "[নমুনা] প্রথম সঞ্চয়",
                createdAt = nowMillis - 2 * dayMs,
                updatedAt = nowMillis - 2 * dayMs
            ),
            SavingsDepositEntity(
                id = "demo_deposit_2",
                savingsGoalId = savingsGoal.id,
                date = today,
                amount = 350.0,
                note = "[নমুনা] জুমার সদকা সঞ্চয়",
                createdAt = nowMillis - 3_600_000L,
                updatedAt = nowMillis - 3_600_000L
            )
        )

        // 7. Prayer Records (5 days history + today Fajr/Dhuhr — Jamaat & solo mix!)
        val prayerKeys = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
        val prayerRecords = mutableListOf<PrayerRecordEntity>()
        val historyDays = listOf(fiveDaysAgo, fourDaysAgo, threeDaysAgo, twoDaysAgo, yesterday)
        historyDays.forEachIndexed { dayIdx, dateKey ->
            prayerKeys.forEachIndexed { pIdx, pKey ->
                val isQada = dayIdx == 1 && pKey == "asr"
                val isJamaat = !isQada && (pKey == "fajr" || pKey == "maghrib" || pKey == "isha" || (dayIdx + pIdx) % 2 == 0)
                prayerRecords += PrayerRecordEntity(
                    id = "demo_prayer_${dateKey}_$pKey",
                    date = dateKey,
                    prayerKey = pKey,
                    status = if (isQada) "QADA" else "COMPLETED",
                    isJamaat = isJamaat,
                    note = if (isQada) "[নমুনা] সফরের কারণে কাজা আদায়" else "",
                    updatedAt = nowMillis - (5 - dayIdx) * dayMs
                )
            }
        }
        prayerRecords += PrayerRecordEntity(
            id = "demo_prayer_${today}_fajr",
            date = today,
            prayerKey = "fajr",
            status = "COMPLETED",
            isJamaat = true,
            note = "[নমুনা] মসজিদে জামাতে আদায়",
            updatedAt = nowMillis - 10_800_000L
        )
        prayerRecords += PrayerRecordEntity(
            id = "demo_prayer_${today}_dhuhr",
            date = today,
            prayerKey = "dhuhr",
            status = "COMPLETED",
            isJamaat = true,
            note = "",
            updatedAt = nowMillis - 3_600_000L
        )

        // 8. Sunnah Records
        val sunnahRecords = listOf(
            SunnahRecordEntity(id = "demo_sunnah_${today}_fajr", date = today, sunnahKey = "fajr_sunnah", completed = true, updatedAt = nowMillis),
            SunnahRecordEntity(id = "demo_sunnah_${today}_dhuhr_pre", date = today, sunnahKey = "dhuhr_sunnah_pre", completed = true, updatedAt = nowMillis),
            SunnahRecordEntity(id = "demo_sunnah_${yesterday}_fajr", date = yesterday, sunnahKey = "fajr_sunnah", completed = true, updatedAt = nowMillis - dayMs),
            SunnahRecordEntity(id = "demo_sunnah_${yesterday}_maghrib", date = yesterday, sunnahKey = "maghrib_sunnah", completed = true, updatedAt = nowMillis - dayMs),
            SunnahRecordEntity(id = "demo_sunnah_${yesterday}_witr", date = yesterday, sunnahKey = "witr", completed = true, updatedAt = nowMillis - dayMs)
        )

        // 9. After-Prayer Amal Logs (matching exact AfterPrayerAmalService IDs)
        val afterPrayerAmalLogs = listOf(
            AfterPrayerAmalLogEntity(id = "demo_amal_log_fajr_1", date = today, prayerKey = "fajr", amalId = "astaghfirullah_salam", completed = true, count = 3, updatedAt = nowMillis),
            AfterPrayerAmalLogEntity(id = "demo_amal_log_fajr_2", date = today, prayerKey = "fajr", amalId = "ayatul_kursi", completed = true, count = 1, updatedAt = nowMillis),
            AfterPrayerAmalLogEntity(id = "demo_amal_log_fajr_3", date = today, prayerKey = "fajr", amalId = "tasbih_fatima", completed = true, count = 1, updatedAt = nowMillis)
        )

        // 10. Morning & Evening Adhkar Logs (pulled directly from AfterPrayerAmalService catalog)
        val morningIds = AfterPrayerAmalService.morningAdhkarShortcuts.take(3).map { it.id }
        val eveningIds = AfterPrayerAmalService.eveningAdhkarShortcuts.take(2).map { it.id }
        val morningEveningAdhkarLogs = buildList {
            morningIds.forEachIndexed { idx, adhkarId ->
                add(
                    MorningEveningAdhkarLogEntity(
                        id = "demo_adhkar_log_m_$idx",
                        date = today,
                        period = "MORNING",
                        adhkarId = adhkarId,
                        completed = true,
                        completedAt = nowMillis - 7_200_000L
                    )
                )
            }
            eveningIds.forEachIndexed { idx, adhkarId ->
                add(
                    MorningEveningAdhkarLogEntity(
                        id = "demo_adhkar_log_e_$idx",
                        date = yesterday,
                        period = "EVENING",
                        adhkarId = adhkarId,
                        completed = true,
                        completedAt = nowMillis - dayMs
                    )
                )
            }
        }

        // 11. Tasbih Sessions
        val tasbihSessions = listOf(
            TasbihSessionEntity(
                id = "demo_tasbih_session_1",
                dhikrId = "default_subhanallah",
                dhikrNameBn = "সুবহানাল্লাহ",
                date = today,
                count = 33,
                target = 33,
                timestamp = nowMillis - 5_400_000L
            ),
            TasbihSessionEntity(
                id = "demo_tasbih_session_2",
                dhikrId = "default_alhamdulillah",
                dhikrNameBn = "আলহামদুলিল্লাহ",
                date = today,
                count = 33,
                target = 33,
                timestamp = nowMillis - 5_000_000L
            ),
            TasbihSessionEntity(
                id = "demo_tasbih_session_3",
                dhikrId = "default_istighfar",
                dhikrNameBn = "আসতাগফিরুল্লাহ",
                date = yesterday,
                count = 100,
                target = 100,
                timestamp = nowMillis - dayMs
            )
        )

        // 12. Focus & Deep Work Sessions (4 realistic sessions across categories)
        val focusSessions = listOf(
            FocusSessionEntity(
                id = "demo_focus_1",
                category = "QURAN",
                topicTitle = "[নমুনা] ফজর পরবর্তী সূরা ইয়াসিন ও মুলক তিলাওয়াত",
                relatedSurahNumber = 67,
                relatedAyahNumber = 1,
                plannedDurationMinutes = 25,
                actualDurationSeconds = 25 * 60,
                startedAtMillis = nowMillis - 9_000_000L,
                endedAtMillis = nowMillis - 7_500_000L,
                dateKey = today,
                status = "COMPLETED",
                reflectionNote = "[নমুনা] নিরিবিলি পরিবেশে মনোযোগ দিয়ে তিলাওয়াত সম্পন্ন।",
                dedupKey = "demo_focus_1",
                createdAt = nowMillis - 7_500_000L
            ),
            FocusSessionEntity(
                id = "demo_focus_2",
                category = "STUDY",
                topicTitle = "[নমুনা] তাফসীর ও একাডেমিক নোট অনুশীলন",
                plannedDurationMinutes = 40,
                actualDurationSeconds = 40 * 60,
                startedAtMillis = nowMillis - dayMs - 3_600_000L,
                endedAtMillis = nowMillis - dayMs - 1_200_000L,
                dateKey = yesterday,
                status = "COMPLETED",
                reflectionNote = "[নমুনা] ফোন দূরে রাখায় দারুণ মনোযোগ ছিল।",
                dedupKey = "demo_focus_2",
                createdAt = nowMillis - dayMs - 1_200_000L
            ),
            FocusSessionEntity(
                id = "demo_focus_3",
                category = "WORK",
                topicTitle = "[নমুনা] সকালের জরুরি ডিপ-ওয়ার্ক ব্লক",
                plannedDurationMinutes = 30,
                actualDurationSeconds = 30 * 60,
                startedAtMillis = nowMillis - 2 * dayMs - 3_600_000L,
                endedAtMillis = nowMillis - 2 * dayMs - 1_800_000L,
                dateKey = twoDaysAgo,
                status = "COMPLETED",
                reflectionNote = "[নমুনা] নির্ধারিত সময়ের আগেই কাজ শেষ।",
                dedupKey = "demo_focus_3",
                createdAt = nowMillis - 2 * dayMs - 1_800_000L
            ),
            FocusSessionEntity(
                id = "demo_focus_4",
                category = "QURAN",
                topicTitle = "[নমুনা] সূরা কাহফ তিলাওয়াত (জুমার আমল)",
                relatedSurahNumber = 18,
                relatedAyahNumber = 1,
                plannedDurationMinutes = 20,
                actualDurationSeconds = 20 * 60,
                startedAtMillis = nowMillis - 3 * dayMs - 3_600_000L,
                endedAtMillis = nowMillis - 3 * dayMs - 2_400_000L,
                dateKey = threeDaysAgo,
                status = "COMPLETED",
                reflectionNote = "[নমুনা] আলহামদুলিল্লাহ।",
                dedupKey = "demo_focus_4",
                createdAt = nowMillis - 3 * dayMs - 2_400_000L
            )
        )

        // 13. Quran Bookmarks, History, Daily Progress & Last Read
        val quranBookmarks = listOf(
            QuranBookmarkEntity(
                id = "demo_qbm_fatiha",
                surahNumber = 1,
                ayahNumber = 1,
                surahNameBn = "আল-ফাতিহা",
                note = "[নমুনা] প্রতিদিনের শুরুতে বিসমিল্লাহ ও আল-ফাতিহা",
                createdAt = nowMillis - 3 * dayMs
            ),
            QuranBookmarkEntity(
                id = "demo_qbm_kursi",
                surahNumber = 2,
                ayahNumber = 255,
                surahNameBn = "আল-বাকারা",
                note = "[নমুনা] আয়াতুল কুরসি — ফরজ নামাজের পর ও ঘুমানোর আগে",
                createdAt = nowMillis - 2 * dayMs
            ),
            QuranBookmarkEntity(
                id = "demo_qbm_mulk",
                surahNumber = 67,
                ayahNumber = 1,
                surahNameBn = "আল-মুলক",
                note = "[নমুনা] প্রতি রাতে তিলাওয়াতের আমল",
                createdAt = nowMillis - dayMs
            )
        )
        val quranHistory = listOf(
            QuranHistoryEntity(id = "demo_qhist_1", surahNumber = 67, ayahNumber = 1, surahNameBn = "আল-মুলক", readAt = nowMillis - 3_600_000L),
            QuranHistoryEntity(id = "demo_qhist_2", surahNumber = 36, ayahNumber = 1, surahNameBn = "ইয়াসীন", readAt = nowMillis - dayMs),
            QuranHistoryEntity(id = "demo_qhist_3", surahNumber = 18, ayahNumber = 1, surahNameBn = "আল-কাহফ", readAt = nowMillis - 2 * dayMs)
        )
        val quranDailyAyahProgress = mutableListOf<QuranDailyAyahProgressEntity>()
        val progressDates = listOf(fourDaysAgo, threeDaysAgo, twoDaysAgo, yesterday, today)
        progressDates.forEachIndexed { idx, dKey ->
            val ayahsForDay = if (dKey == today) 8 else 12
            for (ayah in 1..ayahsForDay) {
                quranDailyAyahProgress += QuranDailyAyahProgressEntity(
                    id = "demo_qprog_${dKey}_67_$ayah",
                    dateKey = dKey,
                    surahNumber = 67,
                    ayahNumber = ayah,
                    progressType = "READING",
                    createdAtMillis = nowMillis - (4 - idx) * dayMs
                )
            }
        }
        val quranLastReadCandidate = QuranLastReadEntity(
            id = "last_read",
            surahNumber = SampleDataTracker.SAMPLE_LAST_READ_SURAH,
            ayahNumber = SampleDataTracker.SAMPLE_LAST_READ_AYAH,
            surahNameBn = "আল-মুলক",
            surahNameAr = "الملك",
            updatedAt = nowMillis
        )

        // 14. Favorite Masnun Duas (3 well-known authentic duas)
        val favoriteDuaIds = listOf("asbahna_mulk", "bismillahillazi_la_yadurru", "before_sleep")

        // 15. Ramadan Daily Logs (5 realistic days marked cleanly with [নমুনা])
        val ramadanLogs = listOf(
            RamadanDayLogEntity(
                dateKey = fourDaysAgo,
                ramadanDayNumber = 1,
                fastingCompleted = true,
                sehriHad = true,
                iftarSupplicated = true,
                taraweehRakat = 20,
                tahajjudDone = false,
                charityDone = true,
                quranJuzCompleted = 1,
                note = "${SampleDataTracker.DEMO_NOTE_TAG} প্রথম রোজা শান্তিপূর্ণভাবে সম্পন্ন।",
                updatedAt = nowMillis - 4 * dayMs
            ),
            RamadanDayLogEntity(
                dateKey = threeDaysAgo,
                ramadanDayNumber = 2,
                fastingCompleted = true,
                sehriHad = true,
                iftarSupplicated = true,
                taraweehRakat = 20,
                tahajjudDone = true,
                charityDone = true,
                quranJuzCompleted = 1,
                note = "${SampleDataTracker.DEMO_NOTE_TAG} তাহাজ্জুদ ও তারাবীহ আদায়।",
                updatedAt = nowMillis - 3 * dayMs
            ),
            RamadanDayLogEntity(
                dateKey = twoDaysAgo,
                ramadanDayNumber = 3,
                fastingCompleted = true,
                sehriHad = true,
                iftarSupplicated = true,
                taraweehRakat = 8,
                tahajjudDone = false,
                charityDone = true,
                quranJuzCompleted = 1,
                note = "${SampleDataTracker.DEMO_NOTE_TAG} পরিবারের সাথে ইফতার ও দোয়া।",
                updatedAt = nowMillis - 2 * dayMs
            ),
            RamadanDayLogEntity(
                dateKey = yesterday,
                ramadanDayNumber = 4,
                fastingCompleted = true,
                sehriHad = true,
                iftarSupplicated = true,
                taraweehRakat = 20,
                tahajjudDone = true,
                charityDone = true,
                quranJuzCompleted = 1,
                note = "${SampleDataTracker.DEMO_NOTE_TAG} আলহামদুলিল্লাহ, সম্পূর্ণ আমল।",
                updatedAt = nowMillis - dayMs
            ),
            RamadanDayLogEntity(
                dateKey = today,
                ramadanDayNumber = 5,
                fastingCompleted = true,
                sehriHad = true,
                iftarSupplicated = false,
                taraweehRakat = 0,
                tahajjudDone = true,
                charityDone = true,
                quranJuzCompleted = 1,
                note = "${SampleDataTracker.DEMO_NOTE_TAG} আজকের রোজার প্রস্তুতি ও তিলাওয়াত।",
                updatedAt = nowMillis
            )
        )

        // 16. Islamic Academy Progress (first 2 lessons of Unit 1 completed cleanly)
        val academyProgress = buildList {
            val firstUnit = IslamicAcademyService.units.firstOrNull()
            if (firstUnit != null) {
                firstUnit.lessons.take(2).forEachIndexed { idx, lesson ->
                    add(
                        AcademyProgressEntity(
                            lessonId = lesson.id,
                            unitId = firstUnit.id,
                            isUnlocked = true,
                            isCompleted = true,
                            scorePercent = if (idx == 0) 100 else 90,
                            xpEarned = 50,
                            completedAtMillis = nowMillis - (2 - idx) * dayMs,
                            nextReviewAtMillis = nowMillis + 3 * dayMs,
                            repetitionsCount = 1,
                            updatedAt = nowMillis - (2 - idx) * dayMs
                        )
                    )
                }
            }
        }

        // 17. Rijalul Fajr & Dawah Hub (4 realistic members demonstrating ALL scenarios!)
        val child1 = RijalulFajrChildEntity(
            id = "demo_rf_child_1",
            campaignId = campaignId,
            childName = "আব্দুর রহমান [নমুনা]",
            ageYears = 10,
            guardianNameAndArea = "হাফেজ করিম (৪ নং রোড, উত্তরপাড়া)",
            guardianPhone = "01711-000101",
            fajrBuddyName = "আরিয়ান",
            goalDays = 40,
            priorCompletedDays = 0,
            dawahTargetCount = 5,
            isActive = true,
            createdAt = nowMillis - 14 * dayMs,
            updatedAt = nowMillis
        )
        val child2 = RijalulFajrChildEntity(
            id = "demo_rf_child_2",
            campaignId = campaignId,
            childName = "আরিয়ান ইসলাম [নমুনা]",
            ageYears = 9,
            guardianNameAndArea = "সেলিম উদ্দিন (মসজিদ গলি)",
            guardianPhone = "01812-000202",
            fajrBuddyName = "আব্দুর রহমান",
            goalDays = 40,
            priorCompletedDays = 0,
            dawahTargetCount = 5,
            isActive = true,
            createdAt = nowMillis - 10 * dayMs,
            updatedAt = nowMillis
        )
        // Demonstrates authentic 40-day consecutive streak reset after a missed day!
        val child3 = RijalulFajrChildEntity(
            id = "demo_rf_child_3",
            campaignId = campaignId,
            childName = "তালহা বিন জুবায়ের [নমুনা]",
            ageYears = 12,
            guardianNameAndArea = "মাসুদ ভাই (ব্লক বি)",
            guardianPhone = "01913-000303",
            fajrBuddyName = "রাফি",
            goalDays = 40,
            priorCompletedDays = 0,
            dawahTargetCount = 4,
            isActive = true,
            createdAt = nowMillis - 8 * dayMs,
            updatedAt = nowMillis
        )
        // Demonstrates a 40/40 Hero ready for 40-Day Certificate generation immediately!
        val child4 = RijalulFajrChildEntity(
            id = "demo_rf_child_4",
            campaignId = campaignId,
            childName = "মাহমুদুল হাসান [নমুনা]",
            ageYears = 11,
            guardianNameAndArea = "নজরুল ইসলাম (পূর্ব মহল্লা)",
            guardianPhone = "01614-000404",
            fajrBuddyName = "তালহা",
            goalDays = 40,
            priorCompletedDays = 32,
            dawahTargetCount = 5,
            isActive = true,
            createdAt = nowMillis - 2 * dayMs, // Newer createdAt so appears near top cleanly
            updatedAt = nowMillis
        )
        val rijalulFajrChildren = listOf(child1, child2, child3, child4)

        val rijalulFajrAttendances = mutableListOf<RijalulFajrAttendanceEntity>()
        // child1: 14 consecutive days (0..13)
        (0..13).forEach { offset ->
            val dKey = DawahRijalulFajrService.shiftDateKey(today, -offset)
            rijalulFajrAttendances += RijalulFajrAttendanceEntity(
                id = "demo_rf_att_c1_$offset",
                childId = child1.id,
                campaignId = campaignId,
                dateKey = dKey,
                status = DawahRijalulFajrService.ATTENDANCE_PRESENT,
                morningSnackGiven = offset % 7 == 0,
                updatedAt = nowMillis - offset * dayMs
            )
        }
        // child2: 8 days with 1 EXCUSED day preserved cleanly
        (0..8).forEach { offset ->
            val dKey = DawahRijalulFajrService.shiftDateKey(today, -offset)
            val st = if (offset == 3) DawahRijalulFajrService.ATTENDANCE_EXCUSED else DawahRijalulFajrService.ATTENDANCE_PRESENT
            rijalulFajrAttendances += RijalulFajrAttendanceEntity(
                id = "demo_rf_att_c2_$offset",
                childId = child2.id,
                campaignId = campaignId,
                dateKey = dKey,
                status = st,
                updatedAt = nowMillis - offset * dayMs
            )
        }
        // child3: 4 days run -> ABSENT 2 days ago (streak resets!) -> returned yesterday & today (2/40)
        listOf(6, 5, 4, 3).forEach { offset ->
            val dKey = DawahRijalulFajrService.shiftDateKey(today, -offset)
            rijalulFajrAttendances += RijalulFajrAttendanceEntity(
                id = "demo_rf_att_c3_$offset",
                childId = child3.id,
                campaignId = campaignId,
                dateKey = dKey,
                status = DawahRijalulFajrService.ATTENDANCE_PRESENT,
                updatedAt = nowMillis - offset * dayMs
            )
        }
        rijalulFajrAttendances += RijalulFajrAttendanceEntity(
            id = "demo_rf_att_c3_2",
            childId = child3.id,
            campaignId = campaignId,
            dateKey = twoDaysAgo,
            status = DawahRijalulFajrService.ATTENDANCE_ABSENT,
            updatedAt = nowMillis - 2 * dayMs
        )
        listOf(1, 0).forEach { offset ->
            val dKey = DawahRijalulFajrService.shiftDateKey(today, -offset)
            rijalulFajrAttendances += RijalulFajrAttendanceEntity(
                id = "demo_rf_att_c3_$offset",
                childId = child3.id,
                campaignId = campaignId,
                dateKey = dKey,
                status = DawahRijalulFajrService.ATTENDANCE_PRESENT,
                updatedAt = nowMillis - offset * dayMs
            )
        }
        // child4: prior 32 days + 8 recent days = 40/40 Certificate ready!
        (0..7).forEach { offset ->
            val dKey = DawahRijalulFajrService.shiftDateKey(today, -offset)
            rijalulFajrAttendances += RijalulFajrAttendanceEntity(
                id = "demo_rf_att_c4_$offset",
                childId = child4.id,
                campaignId = campaignId,
                dateKey = dKey,
                status = DawahRijalulFajrService.ATTENDANCE_PRESENT,
                morningSnackGiven = offset == 0,
                updatedAt = nowMillis - offset * dayMs
            )
        }

        val dawahContacts = listOf(
            DawahContactEntity(
                id = "demo_dawah_contact_1",
                campaignId = campaignId,
                inviterChildId = child1.id,
                personName = "তানভীর ভাই [নমুনা]",
                guardianName = "আবুল কালাম (অভিভাবক)",
                phoneNumber = "01711-000511",
                relationOrArea = "প্রতিবেশী / ৪ নং রোড",
                dawahTopic = "জামাতে ফজরের আহ্বান",
                stage = DawahRijalulFajrService.STAGE_INTERESTED,
                inviteTargetCount = 3,
                outreachCount = 2,
                followUpDateKey = today,
                lastContactDateKey = yesterday,
                createdDateKey = threeDaysAgo,
                note = "জুমআ ও ফজরে একসাথে মসজিদে যাওয়ার দাওয়াত দেওয়া হয়েছে।",
                createdAt = nowMillis - 3 * dayMs,
                updatedAt = nowMillis - dayMs
            ),
            DawahContactEntity(
                id = "demo_dawah_contact_2",
                campaignId = campaignId,
                inviterChildId = child1.id,
                personName = "সুমন ভাই [নমুনা]",
                guardianName = "",
                phoneNumber = "01812-000522",
                relationOrArea = "সহকর্মী / ব্যবসায়ী",
                dawahTopic = "সদাচরণ ও কুরআন/বই হাদিয়া",
                stage = DawahRijalulFajrService.STAGE_VISITED_MOSQUE,
                inviteTargetCount = 2,
                outreachCount = 2,
                followUpDateKey = DawahRijalulFajrService.shiftDateKey(today, 2),
                lastContactDateKey = today,
                createdDateKey = twoDaysAgo,
                note = "বাংলা অনুবাদসহ বই উপহার পেয়ে নিয়মিত আসার আগ্রহ দেখিয়েছেন।",
                createdAt = nowMillis - 2 * dayMs,
                updatedAt = nowMillis
            ),
            DawahContactEntity(
                id = "demo_dawah_contact_3",
                campaignId = campaignId,
                inviterChildId = child4.id,
                personName = "সাইফুল ইসলাম [নমুনা]",
                guardianName = "রফিকুল ইসলাম",
                phoneNumber = "01913-000533",
                relationOrArea = "ক্লাসমেট / পূর্ব মহল্লা",
                dawahTopic = "৪০ দিন ফজর চ্যালেঞ্জে অংশগ্রহণ",
                stage = DawahRijalulFajrService.STAGE_REGULAR,
                inviteTargetCount = 3,
                outreachCount = 3,
                followUpDateKey = "",
                lastContactDateKey = yesterday,
                createdDateKey = fiveDaysAgo,
                note = "আলহামদুলিল্লাহ, এখন নিয়মিত জামাতে ফজর পড়ছেন!",
                createdAt = nowMillis - 5 * dayMs,
                updatedAt = nowMillis - dayMs
            )
        )

        val dawahChecklists = listOf(
            DawahDailyChecklistEntity(
                id = "demo_dawah_chk_1",
                campaignId = campaignId,
                dateKey = today,
                itemId = "MORNING_SNACK",
                completed = true,
                updatedAt = nowMillis
            ),
            DawahDailyChecklistEntity(
                id = "demo_dawah_chk_2",
                campaignId = campaignId,
                dateKey = today,
                itemId = "BUDDY_CHECK",
                completed = true,
                updatedAt = nowMillis
            )
        )

        return SampleDataPayload(
            deeds = deeds,
            habits = habits,
            habitLogs = habitLogs,
            goals = goals,
            tasks = tasks,
            routines = routines,
            routineLogs = routineLogs,
            reviews = reviews,
            savingsGoals = savingsGoals,
            savingsDeposits = savingsDeposits,
            barakahTransactions = barakahTransactions,
            qarzHasanaEntries = qarzHasanaEntries,
            interestPurifications = interestPurifications,
            prayerRecords = prayerRecords,
            sunnahRecords = sunnahRecords,
            afterPrayerAmalLogs = afterPrayerAmalLogs,
            morningEveningAdhkarLogs = morningEveningAdhkarLogs,
            tasbihSessions = tasbihSessions,
            focusSessions = focusSessions,
            quranBookmarks = quranBookmarks,
            quranHistory = quranHistory,
            quranDailyAyahProgress = quranDailyAyahProgress,
            quranLastReadCandidate = quranLastReadCandidate,
            favoriteDuaIds = favoriteDuaIds,
            ramadanLogs = ramadanLogs,
            academyProgress = academyProgress,
            rijalulFajrChildren = rijalulFajrChildren,
            rijalulFajrAttendances = rijalulFajrAttendances,
            dawahContacts = dawahContacts,
            dawahChecklists = dawahChecklists
        )
    }
}
