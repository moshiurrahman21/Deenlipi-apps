package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AcademyProgressEntity
import com.iqra.deenlipi.data.AfterPrayerAmalLogEntity
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.BarakahTransactionEntity
import com.iqra.deenlipi.data.DawahCampaignEntity
import com.iqra.deenlipi.data.DawahContactEntity
import com.iqra.deenlipi.data.DawahDailyChecklistEntity
import com.iqra.deenlipi.data.DeedEntity
import com.iqra.deenlipi.data.DeenlipiDao
import com.iqra.deenlipi.data.DhikrEntity
import com.iqra.deenlipi.data.FavoriteDuaEntity
import com.iqra.deenlipi.data.FocusSessionEntity
import com.iqra.deenlipi.data.GoalEntity
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.HabitLogEntity
import com.iqra.deenlipi.data.InterestPurificationEntity
import com.iqra.deenlipi.data.LocalAttendanceEntity
import com.iqra.deenlipi.data.MorningEveningAdhkarLogEntity
import com.iqra.deenlipi.data.MosqueSettingsEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.QarzHasanaEntity
import com.iqra.deenlipi.data.QuranBookmarkEntity
import com.iqra.deenlipi.data.QuranDailyAyahProgressEntity
import com.iqra.deenlipi.data.QuranGoalEntity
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
import com.iqra.deenlipi.data.SyncQueueEntity
import com.iqra.deenlipi.data.TaskEntity
import com.iqra.deenlipi.data.TasbihSessionEntity
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class DeenlipiBackupPayload(
    val appName: String = AppConfig.APP_NAME,
    val appVersion: String = AppConfig.APP_VERSION,
    val schemaVersion: Int = AppConfig.BACKUP_SCHEMA_VERSION,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val exportedDateBn: String = BengaliFormat.formatReadableDateBn(BengaliFormat.todayDateKey()),
    val settings: AppSettingsEntity,
    val deeds: List<DeedEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val routines: List<RoutineEntity> = emptyList(),
    val routineLogs: List<RoutineLogEntity> = emptyList(),
    val reviews: List<ReviewEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val savingsDeposits: List<SavingsDepositEntity> = emptyList(),
    val prayerRecords: List<PrayerRecordEntity> = emptyList(),
    val sunnahRecords: List<SunnahRecordEntity> = emptyList(),
    val quranBookmarks: List<QuranBookmarkEntity> = emptyList(),
    val quranHistory: List<QuranHistoryEntity> = emptyList(),
    val quranLastRead: QuranLastReadEntity? = null,
    val quranGoal: QuranGoalEntity? = null,
    val afterPrayerAmalLogs: List<AfterPrayerAmalLogEntity> = emptyList(),
    val dhikrs: List<DhikrEntity> = emptyList(),
    val tasbihSessions: List<TasbihSessionEntity> = emptyList(),
    val morningEveningAdhkarLogs: List<MorningEveningAdhkarLogEntity> = emptyList(),
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val quranDailyAyahProgress: List<QuranDailyAyahProgressEntity> = emptyList(),
    val favoriteDuas: List<FavoriteDuaEntity> = emptyList(),
    val ramadanDayLogs: List<RamadanDayLogEntity> = emptyList(),
    val academyProgress: List<AcademyProgressEntity> = emptyList(),
    val barakahTransactions: List<BarakahTransactionEntity> = emptyList(),
    val qarzHasanaEntries: List<QarzHasanaEntity> = emptyList(),
    val interestPurifications: List<InterestPurificationEntity> = emptyList(),
    val dawahCampaigns: List<DawahCampaignEntity> = emptyList(),
    val rijalulFajrChildren: List<RijalulFajrChildEntity> = emptyList(),
    val rijalulFajrAttendances: List<RijalulFajrAttendanceEntity> = emptyList(),
    val dawahContacts: List<DawahContactEntity> = emptyList(),
    val dawahChecklists: List<DawahDailyChecklistEntity> = emptyList(),
    val mosqueSettings: MosqueSettingsEntity? = null,
    val localAttendance: List<LocalAttendanceEntity> = emptyList(),
    val syncQueue: List<SyncQueueEntity> = emptyList()
)

data class BackupPreviewSummary(
    val payload: DeenlipiBackupPayload,
    val exportedDateBn: String,
    val habitsCount: Int,
    val tasksCount: Int,
    val goalsCount: Int,
    val routinesCount: Int,
    val reviewsCount: Int,
    val savingsCount: Int,
    val focusSessionsCount: Int = 0
)

object BackupRestoreService {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(DeenlipiBackupPayload::class.java).indent("  ")

    suspend fun exportBackupJson(dao: DeenlipiDao): String {
        val rawSettings = dao.getSettingsOnce() ?: AppSettingsEntity()
        // Never leak device-local alert suppression dates across backups; external usage stats are never stored/exported
        val settingsForBackup = rawSettings.copy(
            wellbeingLastLimitNotifiedDate = "",
            wellbeingBannerDismissedDate = ""
        )
        val payload = DeenlipiBackupPayload(
            settings = settingsForBackup,
            deeds = dao.getAllDeedsOnce(),
            habits = dao.getAllHabitsOnce(),
            habitLogs = dao.getAllHabitLogsOnce(),
            goals = dao.getAllGoalsOnce(),
            tasks = dao.getAllTasksOnce(),
            routines = dao.getAllRoutinesOnce(),
            routineLogs = dao.getAllRoutineLogsOnce(),
            reviews = dao.getAllReviewsOnce(),
            savingsGoals = dao.getAllSavingsGoalsOnce(),
            savingsDeposits = dao.getAllSavingsDepositsOnce(),
            prayerRecords = dao.getAllPrayerRecordsOnce(),
            sunnahRecords = dao.getAllSunnahRecordsOnce(),
            quranBookmarks = dao.getAllQuranBookmarksOnce(),
            quranHistory = dao.getAllQuranHistoryOnce(),
            quranLastRead = dao.getQuranLastReadOnce(),
            quranGoal = dao.getQuranGoalOnce(),
            afterPrayerAmalLogs = dao.getAllAmalLogsOnce(),
            dhikrs = dao.getAllDhikrsOnce(),
            tasbihSessions = dao.getAllTasbihSessionsOnce(),
            morningEveningAdhkarLogs = dao.getAllMorningEveningAdhkarLogsOnce(),
            focusSessions = dao.getAllFocusSessionsOnce(),
            quranDailyAyahProgress = dao.getAllQuranDailyAyahProgressOnce(),
            favoriteDuas = dao.getAllFavoriteDuasOnce(),
            ramadanDayLogs = dao.getAllRamadanDayLogsOnce(),
            academyProgress = dao.getAllAcademyProgressOnce(),
            barakahTransactions = dao.getAllBarakahTransactionsOnce(),
            qarzHasanaEntries = dao.getAllQarzHasanaOnce(),
            interestPurifications = dao.getAllInterestPurificationsOnce(),
            dawahCampaigns = dao.getAllDawahCampaignsOnce(),
            rijalulFajrChildren = dao.getAllRijalulFajrChildrenOnce(),
            rijalulFajrAttendances = dao.getAllRijalulFajrAttendancesOnce(),
            dawahContacts = dao.getAllDawahContactsOnce(),
            dawahChecklists = dao.getAllDawahChecklistsOnce(),
            mosqueSettings = dao.getMosqueSettingsOnce(),
            localAttendance = dao.getAllLocalAttendanceOnce(),
            syncQueue = dao.getAllSyncQueueOnce()
        )
        return adapter.toJson(payload)
    }

    /**
     * Validates a raw JSON string and returns a preview summary before replacing user data.
     */
    fun validateAndPreviewBackup(rawJson: String): Result<BackupPreviewSummary> {
        return try {
            val trimmed = rawJson.trim()
            if (trimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("ব্যাকআপ ফাইলটি খালি।"))
            }
            if (trimmed.length > 10 * 1024 * 1024) {
                return Result.failure(IllegalArgumentException("ব্যাকআপ ফাইলটি অনুমোদিত আকারের চেয়ে বড়।"))
            }
            val payload = adapter.fromJson(trimmed)
                ?: return Result.failure(IllegalArgumentException("অকার্যকর ব্যাকআপ ফরম্যাট।"))

            if (payload.schemaVersion !in 1..AppConfig.BACKUP_SCHEMA_VERSION) {
                return Result.failure(
                    IllegalArgumentException("ব্যাকআপ স্কিমা ভার্সন (${payload.schemaVersion}) সমর্থিত নয়।")
                )
            }
            val lat = payload.settings.gpsLatitude
            val lon = payload.settings.gpsLongitude
            if ((lat != null && (!lat.isFinite() || lat !in -90.0..90.0)) ||
                (lon != null && (!lon.isFinite() || lon !in -180.0..180.0))
            ) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে সংরক্ষিত ভৌগোলিক স্থানাঙ্ক সঠিক নয়।"))
            }
            if (payload.settings.pomodoroFocusMinutes !in 1..180 ||
                payload.settings.pomodoroShortBreakMinutes !in 1..60 ||
                payload.settings.pomodoroLongBreakMinutes !in 1..90 ||
                payload.settings.pomodoroSessionsBeforeLongBreak !in 1..12 ||
                payload.settings.wellbeingDailyLimitMinutes !in 15..720 ||
                payload.settings.prayerPrepMinutesBefore !in 5..30 ||
                payload.settings.dailyReminderCap !in 1..20 ||
                payload.settings.lastAudioSurahNumber !in 1..114 ||
                payload.settings.lastAudioPositionMs < 0L ||
                payload.settings.ramadanHijriDayOffset !in -2..2
            ) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে ফোকাস বা ডিজিটাল সুস্থতার সময়সীমা সঠিক নয়।"))
            }
            if (payload.habits.any { it.title.isBlank() || it.dailyTarget < 1 }) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে অভ্যাসের তথ্য অসম্পূর্ণ।"))
            }
            if (payload.goals.any { it.title.isBlank() } || payload.tasks.any { it.title.isBlank() }) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে লক্ষ্য বা কাজের শিরোনাম অসম্পূর্ণ।"))
            }
            if (payload.savingsGoals.any { it.title.isBlank() || !it.targetAmount.isFinite() || it.targetAmount <= 0.0 } ||
                payload.savingsDeposits.any { !it.amount.isFinite() || it.amount <= 0.0 }
            ) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে সদকা বা সঞ্চয়ের তথ্য সঠিক নয়।"))
            }
            if (payload.dhikrs.any { it.nameBn.isBlank() || it.targetCount < 0 }) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে জিকিরের তথ্য অসম্পূর্ণ।"))
            }
            if (payload.focusSessions.any { it.plannedDurationMinutes <= 0 || it.actualDurationSeconds < 0 }) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে ফোকাস সেশনের সময় সঠিক নয়।"))
            }
            if (payload.ramadanDayLogs.any { it.taraweehRakat !in 0..40 || it.quranJuzCompleted !in 0..30 }) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে রমজানের রাকাত বা জুজ সংখ্যা সঠিক নয়।"))
            }
            if (payload.reviews.any { it.moodLevel !in 0..5 }) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে দৈনিক রিভিউয়ের মানসিক প্রশান্তির মান সঠিক নয়।"))
            }
            if (payload.barakahTransactions.any { it.title.isBlank() || !it.amount.isFinite() || it.amount <= 0.0 }) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে বারাকাহ লেনদেনের তথ্য সঠিক নয়।"))
            }
            if (payload.qarzHasanaEntries.any {
                    it.personName.isBlank() ||
                        !it.totalAmount.isFinite() || it.totalAmount <= 0.0 ||
                        !it.paidAmount.isFinite() || it.paidAmount < 0.0 || it.paidAmount > it.totalAmount
                }
            ) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে করযে হাসানার তথ্য সঠিক নয়।"))
            }
            if (payload.interestPurifications.any { it.sourceTitle.isBlank() || !it.amount.isFinite() || it.amount <= 0.0 }) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে শোধন তথ্যের অংক সঠিক নয়।"))
            }
            if (payload.dawahCampaigns.any { it.title.isBlank() || it.targetDays !in 1..365 } ||
                payload.rijalulFajrChildren.any { it.childName.isBlank() || it.goalDays !in 1..365 } ||
                payload.dawahContacts.any { it.personName.isBlank() }
            ) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে দাওয়াহ বা রিজালুল ফজরের তথ্য অসম্পূর্ণ।"))
            }
            val timeRegex = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
            if (payload.routines.any {
                it.title.isBlank() ||
                !timeRegex.matches(it.startTime.trim()) ||
                !timeRegex.matches(it.endTime.trim()) ||
                it.startTime.trim() == it.endTime.trim()
            }) {
                return Result.failure(IllegalArgumentException("ব্যাকআপে রুটিনের সময় সঠিক নয়।"))
            }

            Result.success(
                BackupPreviewSummary(
                    payload = payload,
                    exportedDateBn = payload.exportedDateBn,
                    habitsCount = payload.habits.size,
                    tasksCount = payload.tasks.size,
                    goalsCount = payload.goals.size,
                    routinesCount = payload.routines.size,
                    reviewsCount = payload.reviews.size,
                    savingsCount = payload.savingsGoals.size,
                    focusSessionsCount = payload.focusSessions.size
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalArgumentException("সঠিক দ্বীনলিপি JSON ব্যাকআপ ফাইল নির্বাচন করুন: ${e.localizedMessage ?: "ত্রুটি"}")
            )
        }
    }

    suspend fun applyRestore(dao: DeenlipiDao, payload: DeenlipiBackupPayload) {
        val habitsToRestore = payload.habits.ifEmpty {
            listOf(
                HabitEntity(
                    id = "default_fajr_habit",
                    title = "ফজরের নামাজ",
                    dailyTarget = 1,
                    sortOrder = 0
                )
            )
        }
        val hasValidGpsCoords = payload.settings.useGpsCoordinates &&
            payload.settings.gpsLatitude != null &&
            payload.settings.gpsLongitude != null &&
            payload.settings.gpsLatitude.isFinite() &&
            payload.settings.gpsLongitude.isFinite() &&
            payload.settings.gpsLatitude in -90.0..90.0 &&
            payload.settings.gpsLongitude in -180.0..180.0

        val restoredSettings = payload.settings.copy(
            id = "default_settings",
            onboardingCompleted = true,
            useGpsCoordinates = hasValidGpsCoords,
            gpsLatitude = if (hasValidGpsCoords) payload.settings.gpsLatitude else null,
            gpsLongitude = if (hasValidGpsCoords) payload.settings.gpsLongitude else null,
            wellbeingLastLimitNotifiedDate = "",
            wellbeingBannerDismissedDate = ""
        )

        val isLegacyBackupWithoutMosqueTables = payload.schemaVersion < 16
        val preservedMosqueSettings = if (isLegacyBackupWithoutMosqueTables) {
            dao.getMosqueSettingsOnce()
        } else {
            payload.mosqueSettings
        }
        val preservedLocalAttendance = if (isLegacyBackupWithoutMosqueTables) {
            dao.getAllLocalAttendanceOnce()
        } else {
            payload.localAttendance
        }
        val existingPendingSync = dao.getAllSyncQueueOnce().filter { it.status == "PENDING" }
        val mergedSyncQueue = (payload.syncQueue + existingPendingSync).distinctBy { it.id }

        dao.replaceAllDataTransaction(
            settings = restoredSettings,
            deeds = payload.deeds.distinctBy { it.id },
            habits = habitsToRestore.distinctBy { it.id },
            habitLogs = payload.habitLogs.distinctBy { "${it.habitId}_${it.date}" },
            goals = payload.goals.distinctBy { it.id },
            tasks = payload.tasks.distinctBy { it.id },
            routines = payload.routines.distinctBy { it.id },
            routineLogs = payload.routineLogs.distinctBy { "${it.routineId}_${it.date}" },
            reviews = payload.reviews.distinctBy { it.date },
            savingsGoals = payload.savingsGoals.distinctBy { it.id },
            savingsDeposits = payload.savingsDeposits.distinctBy { it.id },
            prayerRecords = payload.prayerRecords.distinctBy { "${it.date}_${it.prayerKey}" },
            sunnahRecords = payload.sunnahRecords.distinctBy { "${it.date}_${it.sunnahKey}" },
            quranBookmarks = payload.quranBookmarks.distinctBy { "${it.surahNumber}_${it.ayahNumber}" },
            quranHistory = payload.quranHistory.distinctBy { it.id },
            quranLastRead = payload.quranLastRead?.copy(id = "last_read"),
            quranGoal = payload.quranGoal?.copy(id = "default_goal"),
            afterPrayerAmalLogs = payload.afterPrayerAmalLogs.distinctBy { "${it.date}_${it.prayerKey}_${it.amalId}" },
            dhikrs = payload.dhikrs.distinctBy { it.id },
            tasbihSessions = payload.tasbihSessions.distinctBy { it.id },
            morningEveningAdhkarLogs = payload.morningEveningAdhkarLogs.distinctBy { "${it.date}_${it.period}_${it.adhkarId}" },
            focusSessions = payload.focusSessions.distinctBy { it.dedupKey },
            quranDailyAyahProgress = payload.quranDailyAyahProgress.distinctBy {
                "${it.dateKey}_${it.surahNumber}_${it.ayahNumber}_${it.progressType}"
            },
            favoriteDuas = payload.favoriteDuas.distinctBy { it.duaId },
            ramadanDayLogs = payload.ramadanDayLogs.distinctBy { it.dateKey },
            academyProgress = payload.academyProgress.distinctBy { it.lessonId },
            barakahTransactions = payload.barakahTransactions.distinctBy { it.id },
            qarzHasanaEntries = payload.qarzHasanaEntries.distinctBy { it.id },
            interestPurifications = payload.interestPurifications.distinctBy { it.id },
            dawahCampaigns = payload.dawahCampaigns.distinctBy { it.id },
            rijalulFajrChildren = payload.rijalulFajrChildren.distinctBy { it.id },
            rijalulFajrAttendances = payload.rijalulFajrAttendances.distinctBy { "${it.childId}_${it.dateKey}" },
            dawahContacts = payload.dawahContacts.distinctBy { it.id },
            dawahChecklists = payload.dawahChecklists.distinctBy { "${it.campaignId}_${it.dateKey}_${it.itemId}" },
            mosqueSettings = preservedMosqueSettings,
            localAttendance = preservedLocalAttendance.distinctBy { "${it.dateKey}_${it.personId}" },
            syncQueue = mergedSyncQueue
        )
        DeenlipiRepository.ensureDefaultDhikrsSeeded(dao)
        DeenlipiRepository.ensureDefaultDawahCampaignSeeded(dao)
    }
}
