package com.iqra.deenlipi.data.repositories

import android.content.Context
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AcademyProgressEntity
import com.iqra.deenlipi.data.ActiveFocusSessionEntity
import com.iqra.deenlipi.data.AfterPrayerAmalLogEntity
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.BarakahTransactionEntity
import com.iqra.deenlipi.data.DawahCampaignEntity
import com.iqra.deenlipi.data.DawahContactEntity
import com.iqra.deenlipi.data.DawahDailyChecklistEntity
import com.iqra.deenlipi.data.DeedEntity
import com.iqra.deenlipi.data.DhikrEntity
import com.iqra.deenlipi.data.DeenlipiDao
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
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.data.QuranHistoryEntity
import com.iqra.deenlipi.data.QuranLastReadEntity
import com.iqra.deenlipi.workers.SyncWorker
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
import com.iqra.deenlipi.services.ActiveFocusStatus
import com.iqra.deenlipi.services.DawahRijalulFajrService
import com.iqra.deenlipi.services.FocusAnalyticsService
import com.iqra.deenlipi.services.FocusCategory
import com.iqra.deenlipi.services.FocusSessionPhase
import com.iqra.deenlipi.services.FocusSessionStatus
import com.iqra.deenlipi.services.FocusTimerEngine
import com.iqra.deenlipi.services.IslamicAcademyService
import com.iqra.deenlipi.services.MasnunDuaItem
import com.iqra.deenlipi.services.QuranProgressService
import com.iqra.deenlipi.services.ReflectionWellbeingService
import com.iqra.deenlipi.services.SampleDataService
import com.iqra.deenlipi.services.SampleDataTracker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/**
 * Repository layer isolating UI and ViewModels from direct Room/SQLite calls.
 * Can be swapped for Firebase/Supabase/REST later by replacing this implementation.
 */
class DeenlipiRepository(private val dao: DeenlipiDao) {

    private val settingsMutex = Mutex()

    val settingsFlow: Flow<AppSettingsEntity?> = dao.observeSettings()
    val deedsFlow: Flow<List<DeedEntity>> = dao.observeAllDeeds()
    val habitsFlow: Flow<List<HabitEntity>> = dao.observeActiveHabits()
    val habitLogsFlow: Flow<List<HabitLogEntity>> = dao.observeAllHabitLogs()
    val goalsFlow: Flow<List<GoalEntity>> = dao.observeAllGoals()
    val tasksFlow: Flow<List<TaskEntity>> = dao.observeAllTasks()
    val routinesFlow: Flow<List<RoutineEntity>> = dao.observeAllRoutines()
    val routineLogsFlow: Flow<List<RoutineLogEntity>> = dao.observeAllRoutineLogs()
    val reviewsFlow: Flow<List<ReviewEntity>> = dao.observeAllReviews()
    val savingsGoalsFlow: Flow<List<SavingsGoalEntity>> = dao.observeAllSavingsGoals()
    val savingsDepositsFlow: Flow<List<SavingsDepositEntity>> = dao.observeAllSavingsDeposits()
    val prayerRecordsFlow: Flow<List<PrayerRecordEntity>> = dao.observeAllPrayerRecords()
    val sunnahRecordsFlow: Flow<List<SunnahRecordEntity>> = dao.observeAllSunnahRecords()
    val quranBookmarksFlow: Flow<List<QuranBookmarkEntity>> = dao.observeAllQuranBookmarks()
    val quranHistoryFlow: Flow<List<QuranHistoryEntity>> = dao.observeQuranHistory(200)
    val quranLastReadFlow: Flow<QuranLastReadEntity?> = dao.observeQuranLastRead()
    val quranGoalFlow: Flow<QuranGoalEntity?> = dao.observeQuranGoal()
    val quranDailyAyahProgressFlow: Flow<List<QuranDailyAyahProgressEntity>> =
        dao.observeAllQuranDailyAyahProgress()
    val afterPrayerAmalLogsFlow: Flow<List<AfterPrayerAmalLogEntity>> = dao.observeAllAmalLogs()
    val dhikrsFlow: Flow<List<DhikrEntity>> = dao.observeAllDhikrs()
    val tasbihSessionsFlow: Flow<List<TasbihSessionEntity>> = dao.observeAllTasbihSessions()
    val morningEveningAdhkarLogsFlow: Flow<List<MorningEveningAdhkarLogEntity>> = dao.observeAllMorningEveningAdhkarLogs()
    val focusSessionsFlow: Flow<List<FocusSessionEntity>> = dao.observeAllFocusSessions()
    val activeFocusSessionFlow: Flow<ActiveFocusSessionEntity?> = dao.observeActiveFocusSession()
    val favoriteDuasFlow: Flow<List<FavoriteDuaEntity>> = dao.observeAllFavoriteDuas()
    val ramadanDayLogsFlow: Flow<List<RamadanDayLogEntity>> = dao.observeAllRamadanDayLogs()
    val academyProgressFlow: Flow<List<AcademyProgressEntity>> = dao.observeAllAcademyProgress()
    val barakahTransactionsFlow: Flow<List<BarakahTransactionEntity>> = dao.observeAllBarakahTransactions()
    val qarzHasanaFlow: Flow<List<QarzHasanaEntity>> = dao.observeAllQarzHasana()
    val interestPurificationsFlow: Flow<List<InterestPurificationEntity>> = dao.observeAllInterestPurifications()
    val dawahCampaignsFlow: Flow<List<DawahCampaignEntity>> = dao.observeAllDawahCampaigns()
    val rijalulFajrChildrenFlow: Flow<List<RijalulFajrChildEntity>> = dao.observeAllRijalulFajrChildren()
    val rijalulFajrAttendancesFlow: Flow<List<RijalulFajrAttendanceEntity>> = dao.observeAllRijalulFajrAttendances()
    val dawahContactsFlow: Flow<List<DawahContactEntity>> = dao.observeAllDawahContacts()
    val dawahChecklistsFlow: Flow<List<DawahDailyChecklistEntity>> = dao.observeAllDawahChecklists()

    sealed interface AddDuaToAmalResult {
        data class Added(val habit: HabitEntity) : AddDuaToAmalResult
        data class UpdatedTarget(val habit: HabitEntity) : AddDuaToAmalResult
        data class AlreadyLinked(val existingHabit: HabitEntity) : AddDuaToAmalResult
    }

    /**
     * Ensures initial settings, default habit, and default verified dhikrs exist.
     * Also seeds default dhikrs for users upgrading from older versions cleanly without overwriting custom items.
     */
    suspend fun ensureInitialized() {
        val currentSettings = dao.getSettingsOnce()
        if (currentSettings == null) {
            val today = BengaliFormat.todayDateKey()
            val initialSettings = AppSettingsEntity(
                id = "default_settings",
                challengeStartDate = today
            )
            dao.upsertSettings(initialSettings)
            val existingHabits = dao.getAllHabitsOnce()
            if (existingHabits.isEmpty()) {
                dao.upsertHabit(
                    HabitEntity(
                        id = "default_fajr_habit",
                        title = "ফজরের নামাজ",
                        dailyTarget = 1,
                        sortOrder = 0
                    )
                )
            }
        }
        ensureDefaultDhikrsSeeded(dao)
        ensureDefaultDawahCampaignSeeded(dao)

        // Safe one-time migration of legacy AppSettingsEntity.tasbihCount into Unified Digital Tasbih (DhikrEntity)
        val latestSettings = dao.getSettingsOnce()
        if (latestSettings != null && latestSettings.tasbihCount > 0) {
            val allDhikrs = dao.getAllDhikrsOnce()
            val targetDhikr = allDhikrs.firstOrNull {
                it.nameBn.equals(latestSettings.tasbihPhrase.trim(), ignoreCase = true)
            } ?: allDhikrs.firstOrNull()
            if (targetDhikr != null) {
                val migratedCount = latestSettings.tasbihCount
                dao.upsertDhikr(
                    targetDhikr.copy(
                        currentCount = targetDhikr.currentCount + migratedCount,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                dao.upsertTasbihSession(
                    TasbihSessionEntity(
                        dhikrId = targetDhikr.id,
                        dhikrNameBn = targetDhikr.nameBn,
                        date = BengaliFormat.todayDateKey(),
                        count = migratedCount,
                        target = latestSettings.tasbihTarget.coerceAtLeast(1)
                    )
                )
                dao.upsertSettings(
                    latestSettings.copy(
                        tasbihCount = 0,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    suspend fun getSettings(): AppSettingsEntity {
        return dao.getSettingsOnce() ?: AppSettingsEntity(
            id = "default_settings",
            challengeStartDate = BengaliFormat.todayDateKey()
        ).also { dao.upsertSettings(it) }
    }

    suspend fun updateSettings(transform: (AppSettingsEntity) -> AppSettingsEntity) {
        settingsMutex.withLock {
            val current = getSettings()
            val updated = transform(current).copy(updatedAt = System.currentTimeMillis())
            dao.upsertSettings(updated)
        }
    }

    // --- Deeds ---
    suspend fun saveDeed(id: String?, date: String, type: String, title: String) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "শিরোনাম খালি রাখা যাবে না" }
        val existing = id?.let { targetId -> dao.getAllDeedsOnce().find { it.id == targetId } }
        val now = System.currentTimeMillis()
        val entity = DeedEntity(
            id = id ?: UUID.randomUUID().toString(),
            date = date,
            type = type,
            title = cleanTitle,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertDeed(entity)
    }

    suspend fun deleteDeed(id: String) = dao.deleteDeed(id)

    // --- Habits ---
    suspend fun saveHabit(id: String?, title: String, dailyTarget: Int, firstHabitReplace: Boolean = false) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "অভ্যাসের নাম লিখুন" }
        val validTarget = dailyTarget.coerceIn(1, 100)
        val now = System.currentTimeMillis()
        if (firstHabitReplace) {
            val defaultHabit = dao.getAllHabitsOnce().firstOrNull { it.id == "default_fajr_habit" }
            if (defaultHabit != null) {
                dao.upsertHabit(
                    defaultHabit.copy(
                        title = cleanTitle,
                        dailyTarget = validTarget,
                        updatedAt = now
                    )
                )
                return
            }
        }
        val existing = dao.getAllHabitsOnce().find { it.id == id }
        val entity = HabitEntity(
            id = id ?: UUID.randomUUID().toString(),
            title = cleanTitle,
            dailyTarget = validTarget,
            sortOrder = existing?.sortOrder ?: dao.getAllHabitsOnce().size,
            archived = existing?.archived ?: false,
            sourceDuaId = existing?.sourceDuaId,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertHabit(entity)
    }

    suspend fun toggleFavoriteDua(duaId: String): Boolean {
        val cleanId = duaId.trim()
        require(cleanId.isNotEmpty()) { "দোয়ার আইডি সঠিক নয়" }
        val existing = dao.getFavoriteDuaById(cleanId)
        return if (existing != null) {
            dao.deleteFavoriteDua(cleanId)
            false
        } else {
            dao.upsertFavoriteDua(FavoriteDuaEntity(duaId = cleanId))
            true
        }
    }

    /**
     * Links a verified Masnun Dua to the user's daily Amal habit list with a custom daily target.
     * Prevents duplicate habits for the same [MasnunDuaItem.id]. When [updateIfExists] is true
     * and a linked habit already exists, updates its dailyTarget without creating duplicates.
     */
    suspend fun addDuaToAmalList(
        dua: MasnunDuaItem,
        dailyTarget: Int,
        updateIfExists: Boolean = false
    ): AddDuaToAmalResult {
        val validTarget = dailyTarget.coerceIn(1, 999)
        val existing = dao.getActiveHabitBySourceDuaId(dua.id)
        val now = System.currentTimeMillis()
        if (existing != null) {
            if (!updateIfExists || existing.dailyTarget == validTarget) {
                return AddDuaToAmalResult.AlreadyLinked(existing)
            }
            val updated = existing.copy(
                dailyTarget = validTarget,
                updatedAt = now
            )
            dao.upsertHabit(updated)
            return AddDuaToAmalResult.UpdatedTarget(updated)
        }
        val allHabits = dao.getAllHabitsOnce()
        val habit = HabitEntity(
            id = UUID.randomUUID().toString(),
            title = dua.titleBn,
            dailyTarget = validTarget,
            sortOrder = allHabits.size,
            archived = false,
            sourceDuaId = dua.id,
            createdAt = now,
            updatedAt = now
        )
        dao.upsertHabit(habit)
        return AddDuaToAmalResult.Added(habit)
    }

    suspend fun deleteHabit(id: String) {
        dao.deleteHabitTransaction(id)
    }

    suspend fun adjustHabitCount(habitId: String, date: String, delta: Int, maxTarget: Int) {
        val existing = dao.getHabitLog(habitId, date)
        val currentCount = existing?.count ?: 0
        val newCount = (currentCount + delta).coerceIn(0, maxTarget.coerceAtLeast(1))
        val now = System.currentTimeMillis()
        val log = HabitLogEntity(
            id = existing?.id ?: UUID.randomUUID().toString(),
            habitId = habitId,
            date = date,
            count = newCount,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertHabitLog(log)
    }

    // --- Routines ---
    suspend fun saveRoutine(
        id: String?,
        title: String,
        startTime: String,
        endTime: String,
        daysOfWeek: List<Int>,
        reminderEnabled: Boolean
    ) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "রুটিনের শিরোনাম লিখুন" }
        require(startTime != endTime) { "শুরু ও শেষের সময় একই হতে পারবে না" }
        val existing = id?.let { targetId -> dao.getAllRoutinesOnce().find { it.id == targetId } }
        val now = System.currentTimeMillis()
        val normalizedDays = daysOfWeek
            .filter { it in 1..7 }
            .distinct()
            .sorted()
            .joinToString(",")
        val entity = RoutineEntity(
            id = id ?: UUID.randomUUID().toString(),
            title = cleanTitle,
            startTime = startTime,
            endTime = endTime,
            daysOfWeek = normalizedDays,
            reminderEnabled = reminderEnabled,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertRoutine(entity)
    }

    suspend fun deleteRoutine(id: String) {
        dao.deleteRoutineTransaction(id)
    }

    suspend fun toggleRoutineCompletion(routineId: String, date: String) {
        val existing = dao.getRoutineLog(routineId, date)
        if (existing != null && existing.completed) {
            dao.deleteRoutineLog(routineId, date)
        } else {
            val now = System.currentTimeMillis()
            dao.upsertRoutineLog(
                RoutineLogEntity(
                    id = existing?.id ?: UUID.randomUUID().toString(),
                    routineId = routineId,
                    date = date,
                    completed = true,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    // --- Tasks ---
    suspend fun saveTask(
        id: String?,
        title: String,
        deadline: String,
        priority: String,
        category: String,
        goalId: String?
    ) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "কাজের শিরোনাম লিখুন" }
        val existing = dao.getAllTasksOnce().find { it.id == id }
        val now = System.currentTimeMillis()
        val entity = TaskEntity(
            id = id ?: UUID.randomUUID().toString(),
            title = cleanTitle,
            deadline = deadline.ifBlank { BengaliFormat.todayDateKey() },
            priority = priority,
            category = category.ifBlank { "সাধারণ" },
            goalId = goalId?.takeIf { it.isNotBlank() },
            done = existing?.done ?: false,
            doneAt = existing?.doneAt,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertTask(entity)
    }

    suspend fun toggleTaskDone(task: TaskEntity) {
        val newDone = !task.done
        val now = System.currentTimeMillis()
        dao.upsertTask(
            task.copy(
                done = newDone,
                doneAt = if (newDone) now else null,
                updatedAt = now
            )
        )
    }

    suspend fun deleteTask(id: String) = dao.deleteTask(id)

    // --- Goals ---
    suspend fun saveGoal(
        id: String?,
        title: String,
        category: String,
        deadline: String,
        manualProgress: Int,
        done: Boolean = false
    ) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "লক্ষ্যের শিরোনাম লিখুন" }
        val existing = dao.getAllGoalsOnce().find { it.id == id }
        val now = System.currentTimeMillis()
        val entity = GoalEntity(
            id = id ?: UUID.randomUUID().toString(),
            title = cleanTitle,
            category = category,
            deadline = deadline,
            manualProgress = manualProgress.coerceIn(0, 100),
            done = done,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertGoal(entity)
    }

    suspend fun toggleGoalDone(goal: GoalEntity) {
        val newDone = !goal.done
        dao.upsertGoal(
            goal.copy(
                done = newDone,
                manualProgress = if (newDone) 100 else goal.manualProgress,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteGoal(id: String) {
        dao.deleteGoalTransaction(id)
    }

    // --- Reviews ---
    suspend fun saveReview(
        id: String?,
        date: String,
        goodDone: String,
        toCorrect: String,
        timeUsedProperly: String,
        importantTasksFinished: String,
        improveTomorrow: String,
        privateNote: String,
        moodLevel: Int = 0,
        gratitudeNote: String = ""
    ) {
        val existingForDate = dao.getReviewForDate(date)
        val now = System.currentTimeMillis()
        val entity = ReviewEntity(
            id = id ?: existingForDate?.id ?: UUID.randomUUID().toString(),
            date = date,
            goodDone = goodDone.trim(),
            toCorrect = toCorrect.trim(),
            timeUsedProperly = timeUsedProperly,
            importantTasksFinished = importantTasksFinished,
            improveTomorrow = improveTomorrow.trim(),
            privateNote = privateNote.trim(),
            moodLevel = moodLevel.coerceIn(0, 5),
            gratitudeNote = gratitudeNote.trim(),
            createdAt = existingForDate?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertReview(entity)
    }

    suspend fun deleteReview(id: String) = dao.deleteReview(id)

    /**
     * Converts a reflection improvement goal into a pending Task for tomorrow.
     * Returns true if a new task was created, false if blank or an open duplicate exists.
     */
    suspend fun convertImprovementToTask(rawTitle: String, todayDateKey: String): Boolean {
        val cleanTitle = rawTitle.trim()
        if (cleanTitle.isEmpty()) return false
        val tomorrowDate = ReflectionWellbeingService.tomorrowDateKey(todayDateKey)
        val duplicateExists = dao.getAllTasksOnce().any { task ->
            !task.done &&
                task.deadline == tomorrowDate &&
                task.title.trim().equals(cleanTitle, ignoreCase = true)
        }
        if (duplicateExists) return false
        saveTask(
            id = null,
            title = cleanTitle,
            deadline = tomorrowDate,
            priority = "HIGH",
            category = "আত্মোন্নয়ন",
            goalId = null
        )
        return true
    }

    /**
     * Converts a reflection improvement goal into an active daily Habit (target 1/day).
     * Returns true if a new habit was created, false if blank or an active duplicate exists.
     */
    suspend fun convertImprovementToHabit(rawTitle: String): Boolean {
        val cleanTitle = rawTitle.trim()
        if (cleanTitle.isEmpty()) return false
        val duplicateExists = dao.getAllHabitsOnce().any { habit ->
            !habit.archived && habit.title.trim().equals(cleanTitle, ignoreCase = true)
        }
        if (duplicateExists) return false
        saveHabit(
            id = null,
            title = cleanTitle,
            dailyTarget = 1
        )
        return true
    }

    // --- Sadaqah Savings ---
    suspend fun saveSavingsGoal(
        id: String?,
        title: String,
        targetAmount: Double,
        deadline: String
    ) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "সদকা লক্ষ্যের নাম লিখুন" }
        require(targetAmount > 0) { "লক্ষ্যমাত্রা ০-এর বেশি হতে হবে" }
        val existing = dao.getAllSavingsGoalsOnce().find { it.id == id }
        val now = System.currentTimeMillis()
        val entity = SavingsGoalEntity(
            id = id ?: UUID.randomUUID().toString(),
            title = cleanTitle,
            targetAmount = targetAmount,
            deadline = deadline,
            donated = existing?.donated ?: false,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertSavingsGoal(entity)
    }

    suspend fun addSavingsDeposit(goalId: String, amount: Double, date: String, note: String) {
        require(amount > 0) { "জমার পরিমাণ ০-এর বেশি হতে হবে" }
        val now = System.currentTimeMillis()
        dao.upsertSavingsDeposit(
            SavingsDepositEntity(
                id = UUID.randomUUID().toString(),
                savingsGoalId = goalId,
                date = date,
                amount = amount,
                note = note.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun markSavingsGoalDonated(goal: SavingsGoalEntity) {
        dao.upsertSavingsGoal(
            goal.copy(
                donated = true,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSavingsGoal(id: String) {
        dao.deleteSavingsGoalTransaction(id)
    }

    suspend fun deleteSavingsDeposit(id: String) = dao.deleteSavingsDeposit(id)

    // --- Unified Sample Data (All Features, Idempotent & Surgically Deletable) ---
    suspend fun loadDemoData(context: Context? = null) {
        ensureDefaultDhikrsSeeded(dao)
        ensureDefaultDawahCampaignSeeded(dao)
        val activeCampaignId = dao.getAllDawahCampaignsOnce()
            .firstOrNull { it.isActive }?.id
            ?: dao.getAllDawahCampaignsOnce().firstOrNull()?.id
            ?: "default_rijalul_fajr_campaign"

        val payload = SampleDataService.buildFullSamplePayload(campaignId = activeCampaignId)

        // Core life, habits, goals, tasks, routines & deeds (deterministic demo_ IDs)
        dao.insertHabits(payload.habits)
        val existingHabitLogs = dao.getAllHabitLogsOnce().map { "${it.habitId}_${it.date}" }.toSet()
        dao.insertHabitLogs(payload.habitLogs.filter { "${it.habitId}_${it.date}" !in existingHabitLogs })

        dao.insertDeeds(payload.deeds)
        dao.insertGoals(payload.goals)
        dao.insertTasks(payload.tasks)

        dao.insertRoutines(payload.routines)
        val existingRoutineLogs = dao.getAllRoutineLogsOnce().map { "${it.routineId}_${it.date}" }.toSet()
        dao.insertRoutineLogs(payload.routineLogs.filter { "${it.routineId}_${it.date}" !in existingRoutineLogs })

        // Reviews (never overwrite any existing user review on that date)
        val existingReviewDates = dao.getAllReviewsOnce().map { it.date }.toSet()
        dao.insertReviews(payload.reviews.filter { it.date !in existingReviewDates })

        // Barakah financial ledger, Qarz-e-Hasana, interest purification & sadaqah savings
        dao.insertBarakahTransactions(payload.barakahTransactions)
        dao.insertQarzHasanaEntries(payload.qarzHasanaEntries)
        dao.insertInterestPurifications(payload.interestPurifications)
        dao.insertSavingsGoals(payload.savingsGoals)
        dao.insertSavingsDeposits(payload.savingsDeposits)

        // Prayer records, Sunnah, After-prayer amal & Morning/Evening Adhkar (never overwrite real records!)
        val existingPrayers = dao.getAllPrayerRecordsOnce().map { "${it.date}_${it.prayerKey}" }.toSet()
        dao.insertPrayerRecords(payload.prayerRecords.filter { "${it.date}_${it.prayerKey}" !in existingPrayers })

        val existingSunnahs = dao.getAllSunnahRecordsOnce().map { "${it.date}_${it.sunnahKey}" }.toSet()
        dao.insertSunnahRecords(payload.sunnahRecords.filter { "${it.date}_${it.sunnahKey}" !in existingSunnahs })

        val existingAmalLogs = dao.getAllAmalLogsOnce().map { "${it.date}_${it.prayerKey}_${it.amalId}" }.toSet()
        dao.insertAmalLogs(payload.afterPrayerAmalLogs.filter { "${it.date}_${it.prayerKey}_${it.amalId}" !in existingAmalLogs })

        val existingAdhkarLogs = dao.getAllMorningEveningAdhkarLogsOnce().map { "${it.date}_${it.period}_${it.adhkarId}" }.toSet()
        dao.insertMorningEveningAdhkarLogs(
            payload.morningEveningAdhkarLogs.filter { "${it.date}_${it.period}_${it.adhkarId}" !in existingAdhkarLogs }
        )

        // Tasbih & Focus sessions
        dao.insertTasbihSessions(payload.tasbihSessions)
        dao.insertFocusSessionsIgnore(payload.focusSessions)

        // Quran bookmarks, history, daily ayah progress & optional last read
        val existingBookmarks = dao.getAllQuranBookmarksOnce().map { "${it.surahNumber}_${it.ayahNumber}" }.toSet()
        dao.insertQuranBookmarks(payload.quranBookmarks.filter { "${it.surahNumber}_${it.ayahNumber}" !in existingBookmarks })
        dao.insertQuranHistories(payload.quranHistory)
        dao.insertQuranDailyAyahProgressListIgnore(payload.quranDailyAyahProgress)

        var insertedLastRead = false
        if (dao.getQuranLastReadOnce() == null) {
            dao.upsertQuranLastRead(payload.quranLastReadCandidate)
            insertedLastRead = true
        }

        // Favorite duas (track only newly inserted ones so user's own favorites stay intact)
        val existingFavDuaIds = dao.getAllFavoriteDuasOnce().map { it.duaId }.toSet()
        val newFavDuas = payload.favoriteDuaIds.filter { it !in existingFavDuaIds }
        if (newFavDuas.isNotEmpty()) {
            dao.insertFavoriteDuas(newFavDuas.map { FavoriteDuaEntity(duaId = it) })
        }

        // Ramadan logs (skip dates that already have user entries)
        val existingRamadanDates = dao.getAllRamadanDayLogsOnce().map { it.dateKey }.toSet()
        val newRamadanLogs = payload.ramadanLogs.filter { it.dateKey !in existingRamadanDates }
        if (newRamadanLogs.isNotEmpty()) {
            dao.insertRamadanDayLogs(newRamadanLogs)
        }

        // Academy progress (skip lessons already completed/unlocked by user)
        val existingAcademyLessons = dao.getAllAcademyProgressOnce().map { it.lessonId }.toSet()
        val newAcademyProgress = payload.academyProgress.filter { it.lessonId !in existingAcademyLessons }
        if (newAcademyProgress.isNotEmpty()) {
            dao.insertAcademyProgressList(newAcademyProgress)
        }

        // Rijalul Fajr & Dawah Hub (members, streaks/resets, 40-day certificate hero, contacts & checklist)
        dao.insertRijalulFajrChildren(payload.rijalulFajrChildren)
        val existingRfAtt = dao.getAllRijalulFajrAttendancesOnce().map { "${it.childId}_${it.dateKey}" }.toSet()
        dao.insertRijalulFajrAttendances(payload.rijalulFajrAttendances.filter { "${it.childId}_${it.dateKey}" !in existingRfAtt })
        dao.insertDawahContacts(payload.dawahContacts)
        val existingChecklists = dao.getAllDawahChecklistsOnce().map { "${it.campaignId}_${it.dateKey}_${it.itemId}" }.toSet()
        dao.insertDawahChecklists(payload.dawahChecklists.filter { "${it.campaignId}_${it.dateKey}_${it.itemId}" !in existingChecklists })

        if (context != null) {
            SampleDataTracker.recordTrackedExtras(
                context = context,
                insertedFavDuaIds = newFavDuas.toSet(),
                insertedAcademyLessonIds = newAcademyProgress.map { it.lessonId }.toSet(),
                insertedRamadanDates = newRamadanLogs.map { it.dateKey }.toSet(),
                insertedQuranLastRead = insertedLastRead
            )
        }
    }

    /**
     * Surgically deletes ONLY sample/demo data across every table without touching
     * any real record created by the user.
     */
    suspend fun clearSampleData(context: Context? = null) {
        val trackedFavDuas = SampleDataTracker.getTrackedFavoriteDuaIds(context).toList()
        val trackedAcademy = SampleDataTracker.getTrackedAcademyLessonIds(context).toList()
        val trackedRamadan = SampleDataTracker.getTrackedRamadanDates(context).toList()
        val lastRead = dao.getQuranLastReadOnce()
        val shouldClearLastRead = SampleDataTracker.didSampleSetQuranLastRead(context) &&
            lastRead != null &&
            lastRead.surahNumber == SampleDataTracker.SAMPLE_LAST_READ_SURAH &&
            lastRead.ayahNumber == SampleDataTracker.SAMPLE_LAST_READ_AYAH

        dao.clearAllSampleDataTransaction(
            trackedFavoriteDuaIds = trackedFavDuas,
            trackedAcademyLessonIds = trackedAcademy,
            trackedRamadanDates = trackedRamadan,
            clearSampleQuranLastRead = shouldClearLastRead
        )
        SampleDataTracker.clearTrackedExtras(context)
    }

    suspend fun resetToFreshStart() {
        val currentSettings = getSettings()
        val today = BengaliFormat.todayDateKey()
        val resetSettings = AppSettingsEntity(
            id = "default_settings",
            userName = currentSettings.userName,
            onboardingCompleted = true,
            districtId = currentSettings.districtId,
            calculationMethod = currentSettings.calculationMethod,
            asrMethod = currentSettings.asrMethod,
            challengeStartDate = today
        )
        val defaultHabit = HabitEntity(
            id = "default_fajr_habit",
            title = "ফজরের নামাজ",
            dailyTarget = 1,
            sortOrder = 0
        )
        dao.clearAllUserDataAndSeedDefaultHabit(defaultHabit, resetSettings)
        ensureDefaultDhikrsSeeded(dao)
        ensureDefaultDawahCampaignSeeded(dao)

        // Safe one-time migration of legacy AppSettingsEntity.tasbihCount into Unified Digital Tasbih (DhikrEntity)
        val latestSettings = dao.getSettingsOnce()
        if (latestSettings != null && latestSettings.tasbihCount > 0) {
            val allDhikrs = dao.getAllDhikrsOnce()
            val targetDhikr = allDhikrs.firstOrNull {
                it.nameBn.equals(latestSettings.tasbihPhrase.trim(), ignoreCase = true)
            } ?: allDhikrs.firstOrNull()
            if (targetDhikr != null) {
                val migratedCount = latestSettings.tasbihCount
                dao.upsertDhikr(
                    targetDhikr.copy(
                        currentCount = targetDhikr.currentCount + migratedCount,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                dao.upsertTasbihSession(
                    TasbihSessionEntity(
                        dhikrId = targetDhikr.id,
                        dhikrNameBn = targetDhikr.nameBn,
                        date = BengaliFormat.todayDateKey(),
                        count = migratedCount,
                        target = latestSettings.tasbihTarget.coerceAtLeast(1)
                    )
                )
                dao.upsertSettings(
                    latestSettings.copy(
                        tasbihCount = 0,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    // --- Prayer Records ---
    suspend fun recordPrayer(date: String, prayerKey: String, status: String, isJamaat: Boolean, note: String? = null) {
        val existing = dao.getPrayerRecordsForDateOnce(date).find { it.prayerKey == prayerKey }
        val record = PrayerRecordEntity(
            id = existing?.id ?: UUID.randomUUID().toString(),
            date = date,
            prayerKey = prayerKey,
            status = status,
            isJamaat = isJamaat,
            note = note ?: existing?.note ?: "",
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertPrayerRecord(record)
    }

    suspend fun clearPrayerRecord(date: String, prayerKey: String) {
        dao.deletePrayerRecord(date, prayerKey)
    }

    suspend fun toggleSunnah(date: String, sunnahKey: String, completed: Boolean) {
        if (completed) {
            val existing = dao.getSunnahRecordsForDateOnce(date).find { it.sunnahKey == sunnahKey }
            val record = SunnahRecordEntity(
                id = existing?.id ?: UUID.randomUUID().toString(),
                date = date,
                sunnahKey = sunnahKey,
                completed = true,
                updatedAt = System.currentTimeMillis()
            )
            dao.upsertSunnahRecord(record)
        } else {
            dao.deleteSunnahRecord(date, sunnahKey)
        }
    }

    // --- After Prayer Amal Operations ---
    suspend fun toggleAfterPrayerAmal(
        date: String,
        prayerKey: String,
        amalId: String,
        completed: Boolean,
        count: Int = 1
    ) {
        if (completed) {
            val existing = dao.getAmalLogsForPrayerOnce(date, prayerKey).find { it.amalId == amalId }
            val record = AfterPrayerAmalLogEntity(
                id = existing?.id ?: UUID.randomUUID().toString(),
                date = date,
                prayerKey = prayerKey,
                amalId = amalId,
                completed = true,
                count = count,
                updatedAt = System.currentTimeMillis()
            )
            dao.upsertAmalLog(record)
        } else {
            dao.deleteAmalLog(date, prayerKey, amalId)
        }
    }

    fun observeAmalLogsForDate(date: String): Flow<List<AfterPrayerAmalLogEntity>> =
        dao.observeAllAmalLogsForDate(date)

    // --- Quran Operations ---
    suspend fun getQuranBookmark(surahNumber: Int, ayahNumber: Int): QuranBookmarkEntity? {
        return dao.getQuranBookmark(surahNumber, ayahNumber)
    }

    suspend fun toggleQuranBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        surahNameBn: String,
        note: String = ""
    ) {
        val existing = dao.getQuranBookmark(surahNumber, ayahNumber)
        if (existing != null) {
            dao.deleteQuranBookmark(surahNumber, ayahNumber)
        } else {
            val entity = QuranBookmarkEntity(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                surahNameBn = surahNameBn,
                note = note
            )
            dao.upsertQuranBookmark(entity)
        }
    }

    suspend fun updateQuranBookmarkNote(
        surahNumber: Int,
        ayahNumber: Int,
        note: String
    ) {
        val existing = dao.getQuranBookmark(surahNumber, ayahNumber)
        if (existing != null) {
            dao.upsertQuranBookmark(existing.copy(note = note))
        }
    }

    suspend fun deleteQuranBookmark(surahNumber: Int, ayahNumber: Int) {
        dao.deleteQuranBookmark(surahNumber, ayahNumber)
    }

    suspend fun recordQuranRead(
        surahNumber: Int,
        ayahNumber: Int,
        surahNameBn: String,
        surahNameAr: String,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: java.util.TimeZone = java.util.TimeZone.getDefault()
    ) {
        val lastRead = QuranLastReadEntity(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            surahNameBn = surahNameBn,
            surahNameAr = surahNameAr,
            updatedAt = nowMillis
        )
        dao.upsertQuranLastRead(lastRead)

        val dateKey = FocusAnalyticsService.localDateKey(nowMillis, timeZone)
        val entryId = QuranProgressService.buildEntryId(
            dateKey = dateKey,
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            progressType = QuranProgressService.PROGRESS_TYPE_READING
        )
        val insertedRowId = dao.insertQuranDailyAyahProgressIgnore(
            QuranDailyAyahProgressEntity(
                id = entryId,
                dateKey = dateKey,
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                progressType = QuranProgressService.PROGRESS_TYPE_READING,
                createdAtMillis = nowMillis
            )
        )
        if (insertedRowId != -1L) {
            val history = QuranHistoryEntity(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                surahNameBn = surahNameBn,
                readAt = nowMillis
            )
            dao.insertQuranHistory(history)
        }
    }

    suspend fun updateQuranGoal(
        dailyTargetAyahs: Int,
        khatamTargetDays: Int,
        khatamStartDate: String
    ) {
        val current = dao.getQuranGoalOnce() ?: QuranGoalEntity()
        val updated = current.copy(
            dailyTargetAyahs = dailyTargetAyahs,
            khatamTargetDays = khatamTargetDays,
            khatamStartDate = khatamStartDate,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertQuranGoal(updated)
    }

    suspend fun updateQuranDisplaySettings(
        arabicFontSize: Float,
        bengaliFontSize: Float,
        showTranslation: Boolean
    ) {
        val current = dao.getQuranGoalOnce() ?: QuranGoalEntity()
        val updated = current.copy(
            arabicFontSize = arabicFontSize,
            bengaliFontSize = bengaliFontSize,
            showTranslation = showTranslation,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertQuranGoal(updated)
    }

    // --- Digital Tasbih 2.0 & Dhikrs ---
    suspend fun saveDhikr(
        id: String?,
        nameBn: String,
        arabicText: String,
        pronunciationBn: String,
        meaningBn: String,
        targetCount: Int
    ): String {
        val cleanName = nameBn.trim()
        require(cleanName.isNotBlank()) { "যিকিরের নাম লিখুন" }
        val now = System.currentTimeMillis()
        val existing = id?.let { dao.getDhikrById(it) }
        val savedId = id ?: UUID.randomUUID().toString()
        val entity = DhikrEntity(
            id = savedId,
            nameBn = cleanName,
            arabicText = arabicText.trim(),
            pronunciationBn = pronunciationBn.trim(),
            meaningBn = meaningBn.trim(),
            targetCount = targetCount.coerceAtLeast(0),
            currentCount = existing?.currentCount ?: 0,
            isCustom = existing?.isCustom ?: true,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertDhikr(entity)
        return savedId
    }

    suspend fun updateDhikrCount(id: String, count: Int) {
        dao.updateDhikrCountOnly(
            id = id,
            count = count.coerceAtLeast(0),
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun resetDhikrSession(id: String) {
        dao.updateDhikrCountOnly(
            id = id,
            count = 0,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun recordTasbihSession(
        dhikrId: String,
        dhikrNameBn: String,
        date: String,
        count: Int,
        target: Int
    ) {
        if (count <= 0) return
        val sessionId = UUID.randomUUID().toString()
        val session = TasbihSessionEntity(
            id = sessionId,
            dhikrId = dhikrId,
            dhikrNameBn = dhikrNameBn,
            date = date,
            count = count,
            target = target,
            timestamp = System.currentTimeMillis()
        )
        dao.upsertTasbihSession(session)
    }

    suspend fun deleteDhikr(id: String) {
        dao.deleteDhikr(id)
    }

    // --- Morning & Evening Adhkar Logs ---
    suspend fun toggleMorningEveningAdhkar(
        date: String,
        period: String,
        adhkarId: String,
        completed: Boolean
    ) {
        if (completed) {
            val log = MorningEveningAdhkarLogEntity(
                id = "${period.lowercase()}_${adhkarId}_$date",
                date = date,
                period = period,
                adhkarId = adhkarId,
                completed = true,
                completedAt = System.currentTimeMillis()
            )
            dao.upsertMorningEveningAdhkarLog(log)
        } else {
            dao.deleteMorningEveningAdhkarLog(date, period, adhkarId)
        }
    }

    // --- Focus & Deep Work Operations ---
    suspend fun getActiveFocusSessionOnce(): ActiveFocusSessionEntity? =
        dao.getActiveFocusSessionOnce()

    suspend fun startFocusSession(
        category: FocusCategory,
        plannedMinutes: Int,
        topicTitle: String,
        relatedSurahNumber: Int? = null,
        relatedAyahNumber: Int? = null,
        relatedTaskId: String? = null,
        pomodoroCycleCount: Int = 0,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = FocusTimerEngine.currentMonotonicMs(nowWallMs)
    ): Result<ActiveFocusSessionEntity> {
        val existing = dao.getActiveFocusSessionOnce()
        if (existing != null && existing.status != ActiveFocusStatus.AWAITING_COMPLETION) {
            // Prevent duplicate concurrent timers cleanly by returning existing session failure
            return Result.failure(IllegalStateException("ইতিমধ্যে একটি ফোকাস সেশন চালু আছে।"))
        }
        val created = FocusTimerEngine.createActiveSession(
            category = category,
            plannedMinutes = plannedMinutes,
            topicTitle = topicTitle,
            relatedSurahNumber = relatedSurahNumber,
            relatedAyahNumber = relatedAyahNumber,
            relatedTaskId = relatedTaskId,
            sessionPhase = FocusSessionPhase.FOCUS,
            pomodoroCycleCount = pomodoroCycleCount,
            nowWallMs = nowWallMs,
            nowMonoMs = nowMonoMs
        )
        created.onSuccess { session ->
            dao.upsertActiveFocusSession(session)
        }
        return created
    }

    suspend fun startPomodoroBreakSession(
        phase: String,
        breakMinutes: Int,
        completedCycleCount: Int,
        baseCategory: FocusCategory = FocusCategory.PERSONAL_GROWTH,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = FocusTimerEngine.currentMonotonicMs(nowWallMs)
    ): Result<ActiveFocusSessionEntity> {
        if (!FocusSessionPhase.isBreak(phase)) {
            return Result.failure(IllegalArgumentException("অবৈধ বিরতির ধরন।"))
        }
        val breakTitle = if (phase == FocusSessionPhase.LONG_BREAK) {
            "দীর্ঘ বিরতি"
        } else {
            "সংক্ষিপ্ত বিরতি"
        }
        val created = FocusTimerEngine.createActiveSession(
            category = baseCategory,
            plannedMinutes = breakMinutes,
            topicTitle = breakTitle,
            sessionPhase = phase,
            pomodoroCycleCount = completedCycleCount.coerceAtLeast(1),
            nowWallMs = nowWallMs,
            nowMonoMs = nowMonoMs
        )
        created.onSuccess { session ->
            dao.upsertActiveFocusSession(session)
        }
        return created
    }

    suspend fun extendActiveBreak(
        addMinutes: Int = 5,
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = FocusTimerEngine.currentMonotonicMs(nowWallMs)
    ): ActiveFocusSessionEntity? {
        val existing = dao.getActiveFocusSessionOnce() ?: return null
        val updated = FocusTimerEngine.extendActiveBreak(existing, addMinutes, nowWallMs, nowMonoMs)
        if (updated != existing) {
            dao.upsertActiveFocusSession(updated)
        }
        return updated
    }

    suspend fun completeOrSkipActiveBreak() {
        // Break sessions are calming rest periods and are NEVER persisted to focus_sessions or Life Growth.
        dao.clearActiveFocusSession()
    }

    suspend fun pauseActiveFocusSession(
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = FocusTimerEngine.currentMonotonicMs(nowWallMs)
    ): ActiveFocusSessionEntity? {
        val existing = dao.getActiveFocusSessionOnce() ?: return null
        val updated = FocusTimerEngine.pause(existing, nowWallMs, nowMonoMs)
        dao.upsertActiveFocusSession(updated)
        return updated
    }

    suspend fun resumeActiveFocusSession(
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = FocusTimerEngine.currentMonotonicMs(nowWallMs)
    ): ActiveFocusSessionEntity? {
        val existing = dao.getActiveFocusSessionOnce() ?: return null
        val updated = FocusTimerEngine.resume(existing, nowWallMs, nowMonoMs)
        dao.upsertActiveFocusSession(updated)
        return updated
    }

    suspend fun moveActiveFocusToCompletion(
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = FocusTimerEngine.currentMonotonicMs(nowWallMs)
    ): ActiveFocusSessionEntity? {
        val existing = dao.getActiveFocusSessionOnce() ?: return null
        val updated = FocusTimerEngine.moveToAwaitingCompletion(existing, nowWallMs, nowMonoMs)
        if (updated != existing) {
            dao.upsertActiveFocusSession(updated)
        }
        return updated
    }

    suspend fun finalizeActiveFocusSession(
        status: String,
        reflectionNote: String = "",
        nowWallMs: Long = System.currentTimeMillis(),
        nowMonoMs: Long = FocusTimerEngine.currentMonotonicMs(nowWallMs),
        timeZone: java.util.TimeZone = java.util.TimeZone.getDefault()
    ): Result<FocusSessionEntity> {
        val active = dao.getActiveFocusSessionOnce()
            ?: return Result.failure(IllegalStateException("কোনো চলমান ফোকাস সেশন পাওয়া যায়নি।"))

        if (FocusSessionPhase.isBreak(active.sessionPhase)) {
            dao.clearActiveFocusSession()
            return Result.failure(IllegalStateException("বিরতির সময় ফোকাস সেশন হিসেবে সংরক্ষিত হয় না।"))
        }

        val finalized = FocusTimerEngine.buildFinalizedSessionEntity(
            active = active,
            finalStatus = status,
            reflectionNote = reflectionNote,
            nowWallMs = nowWallMs,
            nowMonoMs = nowMonoMs,
            timeZone = timeZone
        )

        dao.finalizeFocusSessionTransaction(session = finalized)
        return Result.success(finalized)
    }

    suspend fun deleteFocusSession(sessionId: String) {
        dao.deleteFocusSessionById(sessionId)
    }

    // --- Digital Wellbeing Local Preferences ---
    suspend fun markWellbeingLimitNotifiedToday(dateKey: String) {
        updateSettings { it.copy(wellbeingLastLimitNotifiedDate = dateKey) }
    }

    suspend fun dismissWellbeingBannerToday(dateKey: String) {
        updateSettings { it.copy(wellbeingBannerDismissedDate = dateKey) }
    }

    suspend fun resetWellbeingPreferences() {
        updateSettings {
            it.copy(
                wellbeingEnabled = false,
                wellbeingDailyLimitMinutes = 180,
                wellbeingLimitReminderEnabled = true,
                wellbeingLastLimitNotifiedDate = "",
                wellbeingBannerDismissedDate = ""
            )
        }
    }

    suspend fun getDaoForBackup(): DeenlipiDao = dao

    // --- Ramadan Special Mode (Sprint 3.5) ---
    suspend fun saveRamadanDayLog(
        dateKey: String,
        ramadanDayNumber: Int? = null,
        fastingCompleted: Boolean,
        sehriHad: Boolean,
        iftarSupplicated: Boolean,
        taraweehRakat: Int,
        tahajjudDone: Boolean,
        charityDone: Boolean,
        quranJuzCompleted: Int,
        note: String = ""
    ) {
        val cleanDate = dateKey.trim()
        require(cleanDate.isNotEmpty()) { "তারিখ সঠিক নয়" }
        val log = RamadanDayLogEntity(
            dateKey = cleanDate,
            ramadanDayNumber = ramadanDayNumber?.coerceIn(1, 30),
            fastingCompleted = fastingCompleted,
            sehriHad = sehriHad,
            iftarSupplicated = iftarSupplicated,
            taraweehRakat = taraweehRakat.coerceIn(0, 40),
            tahajjudDone = tahajjudDone,
            charityDone = charityDone,
            quranJuzCompleted = quranJuzCompleted.coerceIn(0, 30),
            note = note.trim(),
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertRamadanDayLog(log)
    }

    suspend fun updateRamadanDay(
        dateKey: String,
        defaultRamadanDay: Int? = null,
        transform: (RamadanDayLogEntity) -> RamadanDayLogEntity
    ) {
        val current = dao.getRamadanDayLog(dateKey) ?: RamadanDayLogEntity(
            dateKey = dateKey,
            ramadanDayNumber = defaultRamadanDay
        )
        val updated = transform(current).copy(
            dateKey = dateKey,
            taraweehRakat = transform(current).taraweehRakat.coerceIn(0, 40),
            quranJuzCompleted = transform(current).quranJuzCompleted.coerceIn(0, 30),
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertRamadanDayLog(updated)
    }

    // --- Islamic Knowledge Academy Progress (Sprint 3.10) ---
    suspend fun getAcademyProgress(lessonId: String): AcademyProgressEntity? {
        return dao.getAcademyProgress(lessonId)
    }

    suspend fun recordAcademyLessonCompletion(
        lessonId: String,
        unitId: String,
        scorePercent: Int,
        xpEarned: Int
    ): AcademyProgressEntity {
        val existing = dao.getAcademyProgress(lessonId)
        val repCount = (existing?.repetitionsCount ?: 0) + 1
        val now = System.currentTimeMillis()
        val nextReview = IslamicAcademyService.getNextReviewTimeMillis(repCount, now)
        val updated = AcademyProgressEntity(
            lessonId = lessonId,
            unitId = unitId,
            isUnlocked = true,
            isCompleted = true,
            scorePercent = maxOf(scorePercent, existing?.scorePercent ?: 0),
            xpEarned = maxOf(xpEarned, existing?.xpEarned ?: 0),
            completedAtMillis = now,
            nextReviewAtMillis = nextReview,
            repetitionsCount = repCount,
            updatedAt = now
        )
        dao.upsertAcademyProgress(updated)
        return updated
    }

    // --- Barakah Financial Ledger, Qarz-e-Hasana & Purification ---
    suspend fun addBarakahTransaction(
        type: String,
        title: String,
        categoryTag: String,
        iconEmoji: String,
        amount: Double,
        isUnnecessary: Boolean = false,
        dateKey: String = BengaliFormat.todayDateKey()
    ): BarakahTransactionEntity {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "বিবরণ লিখুন" }
        require(amount.isFinite() && amount > 0.0) { "সঠিক টাকার পরিমাণ লিখুন" }
        val now = System.currentTimeMillis()
        val entity = BarakahTransactionEntity(
            type = type,
            title = cleanTitle,
            categoryTag = categoryTag.ifBlank { cleanTitle },
            iconEmoji = iconEmoji.ifBlank { "🪙" },
            amount = amount,
            isUnnecessary = type == "EXPENSE" && isUnnecessary,
            dateKey = dateKey.ifBlank { BengaliFormat.todayDateKey(now) },
            createdAt = now,
            updatedAt = now
        )
        dao.upsertBarakahTransaction(entity)
        return entity
    }

    suspend fun deleteBarakahTransaction(id: String) {
        dao.deleteBarakahTransaction(id)
    }

    suspend fun addQarzHasana(
        personName: String,
        direction: String,
        totalAmount: Double,
        dueDateText: String = "",
        note: String = ""
    ): QarzHasanaEntity {
        val cleanPerson = personName.trim()
        require(cleanPerson.isNotEmpty()) { "ব্যক্তির নাম লিখুন" }
        require(totalAmount.isFinite() && totalAmount > 0.0) { "সঠিক টাকার পরিমাণ লিখুন" }
        val now = System.currentTimeMillis()
        val entry = QarzHasanaEntity(
            personName = cleanPerson,
            direction = if (direction == "TAKEN") "TAKEN" else "GIVEN",
            totalAmount = totalAmount,
            paidAmount = 0.0,
            dueDateText = dueDateText.trim(),
            note = note.trim(),
            settled = false,
            createdAt = now,
            updatedAt = now
        )
        dao.upsertQarzHasana(entry)
        return entry
    }

    suspend fun recordQarzRepayment(id: String, payAmount: Double): QarzHasanaEntity? {
        require(payAmount.isFinite() && payAmount > 0.0) { "সঠিক পরিমাণ লিখুন" }
        val existing = dao.getQarzHasanaById(id) ?: return null
        val newPaid = (existing.paidAmount + payAmount).coerceIn(0.0, existing.totalAmount)
        val isSettled = (existing.totalAmount - newPaid) <= 0.01
        val updated = existing.copy(
            paidAmount = if (isSettled) existing.totalAmount else newPaid,
            settled = isSettled,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertQarzHasana(updated)
        return updated
    }

    suspend fun deleteQarzHasana(id: String) {
        dao.deleteQarzHasana(id)
    }

    suspend fun addInterestPurification(
        sourceTitle: String,
        amount: Double,
        dateKey: String = BengaliFormat.todayDateKey()
    ): InterestPurificationEntity {
        val cleanSource = sourceTitle.trim().ifBlank { "ব্যাংক সুদ / সন্দেহযুক্ত অংশ" }
        require(amount.isFinite() && amount > 0.0) { "সঠিক পরিমাণ লিখুন" }
        val now = System.currentTimeMillis()
        val entity = InterestPurificationEntity(
            sourceTitle = cleanSource,
            amount = amount,
            cleared = false,
            dateKey = dateKey.ifBlank { BengaliFormat.todayDateKey(now) },
            createdAt = now,
            updatedAt = now
        )
        dao.upsertInterestPurification(entity)
        return entity
    }

    suspend fun clearAllPendingInterestPurifications() {
        val now = System.currentTimeMillis()
        dao.getAllInterestPurificationsOnce()
            .filter { !it.cleared }
            .forEach { item ->
                dao.upsertInterestPurification(item.copy(cleared = true, updatedAt = now))
            }
    }

    suspend fun deleteInterestPurification(id: String) {
        dao.deleteInterestPurification(id)
    }

    // =========================================================================
    // Dawah Outreach CRM & Rijalul Fajr Youth Hub
    // =========================================================================

    suspend fun saveDawahCampaign(
        title: String,
        campaignType: String,
        mosqueOrArea: String,
        targetDays: Int,
        dailyDawahTarget: Int,
        rewardSummary: String,
        sponsorNote: String,
        carryOverFromCampaignId: String? = null
    ): DawahCampaignEntity {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotBlank()) { "ক্যাম্পেইনের নাম লিখুন" }
        val safeDays = targetDays.coerceIn(7, 365)
        val safeDailyTarget = dailyDawahTarget.coerceIn(1, 50)
        val now = System.currentTimeMillis()
        val entity = DawahCampaignEntity(
            title = cleanTitle,
            campaignType = campaignType,
            mosqueOrArea = mosqueOrArea.trim().ifBlank { "মহল্লা জামে মসজিদ" },
            targetDays = safeDays,
            dailyDawahTarget = safeDailyTarget,
            rewardSummary = rewardSummary.trim().ifBlank { "৪০ দিন: বই/সাইকেল ও সম্মাননা সনদ" },
            sponsorNote = sponsorNote.trim().ifBlank { "মসজিদ ও মহল্লা উদ্যোগ" },
            startDateKey = BengaliFormat.todayDateKey(now),
            isActive = true,
            createdAt = now,
            updatedAt = now
        )
        dao.upsertDawahCampaign(entity)
        if (!carryOverFromCampaignId.isNullOrBlank()) {
            val previousMembers = dao.getChildrenForCampaignOnce(carryOverFromCampaignId).filter { it.isActive }
            previousMembers.forEach { old ->
                dao.upsertRijalulFajrChild(
                    RijalulFajrChildEntity(
                        campaignId = entity.id,
                        childName = old.childName,
                        ageYears = old.ageYears,
                        guardianNameAndArea = old.guardianNameAndArea,
                        guardianPhone = old.guardianPhone,
                        fajrBuddyName = old.fajrBuddyName,
                        goalDays = safeDays,
                        photoPath = old.photoPath,
                        priorCompletedDays = 0,
                        dawahTargetCount = old.dawahTargetCount,
                        isActive = true,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        }
        return entity
    }

    suspend fun toggleCampaignActive(campaign: DawahCampaignEntity) {
        dao.upsertDawahCampaign(
            campaign.copy(
                isActive = !campaign.isActive,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteDawahCampaign(id: String) {
        dao.deleteDawahCampaign(id)
    }

    suspend fun registerRijalulFajrChild(
        campaignId: String,
        childName: String,
        ageYears: Int,
        guardianNameAndArea: String,
        guardianPhone: String,
        fajrBuddyName: String,
        goalDays: Int,
        photoPath: String = "",
        markTodayPresent: Boolean = true,
        priorCompletedDays: Int = 0,
        dawahTargetCount: Int = 5
    ): RijalulFajrChildEntity {
        val cleanName = childName.trim()
        require(cleanName.isNotBlank()) { "নাম লিখুন" }
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val child = RijalulFajrChildEntity(
            campaignId = campaignId,
            childName = cleanName,
            ageYears = ageYears.coerceIn(4, 99),
            guardianNameAndArea = guardianNameAndArea.trim().ifBlank { "মহল্লাবাসী" },
            guardianPhone = guardianPhone.trim(),
            fajrBuddyName = fajrBuddyName.trim(),
            goalDays = goalDays.coerceIn(7, 365),
            photoPath = photoPath.trim(),
            priorCompletedDays = priorCompletedDays.coerceIn(0, 365),
            dawahTargetCount = dawahTargetCount.coerceIn(1, 365),
            isActive = true,
            createdAt = now,
            updatedAt = now
        )
        dao.upsertRijalulFajrChild(child)
        if (markTodayPresent) {
            setRijalulFajrAttendance(
                childId = child.id,
                campaignId = campaignId,
                dateKey = today,
                status = DawahRijalulFajrService.ATTENDANCE_PRESENT
            )
        }
        return child
    }

    suspend fun updateRijalulFajrChild(
        childId: String,
        childName: String,
        ageYears: Int,
        guardianNameAndArea: String,
        guardianPhone: String,
        fajrBuddyName: String,
        goalDays: Int,
        photoPath: String,
        dawahTargetCount: Int? = null
    ): RijalulFajrChildEntity? {
        val existing = dao.getRijalulFajrChildById(childId) ?: return null
        val cleanName = childName.trim()
        require(cleanName.isNotBlank()) { "নাম লিখুন" }
        // Note: existing.priorCompletedDays is intentionally NEVER modified after registration.
        val updated = existing.copy(
            childName = cleanName,
            ageYears = ageYears.coerceIn(4, 99),
            guardianNameAndArea = guardianNameAndArea.trim().ifBlank { "মহল্লাবাসী" },
            guardianPhone = guardianPhone.trim(),
            fajrBuddyName = fajrBuddyName.trim(),
            goalDays = goalDays.coerceIn(7, 365),
            photoPath = photoPath.trim(),
            dawahTargetCount = (dawahTargetCount ?: existing.dawahTargetCount).coerceIn(1, 365),
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertRijalulFajrChild(updated)
        return updated
    }

    suspend fun deleteRijalulFajrChild(childId: String) {
        dao.deleteAttendanceForChild(childId)
        dao.deleteRijalulFajrChild(childId)
    }

    suspend fun setRijalulFajrAttendance(
        childId: String,
        campaignId: String,
        dateKey: String = BengaliFormat.todayDateKey(),
        status: String?,
        morningSnackGiven: Boolean = false
    ) {
        if (status == null) {
            dao.deleteChildAttendanceForDate(childId, dateKey)
            return
        }
        val existing = dao.getChildAttendanceForDate(childId, dateKey)
        val now = System.currentTimeMillis()
        val entry = if (existing != null) {
            existing.copy(
                status = status,
                morningSnackGiven = morningSnackGiven || existing.morningSnackGiven,
                updatedAt = now
            )
        } else {
            RijalulFajrAttendanceEntity(
                childId = childId,
                campaignId = campaignId,
                dateKey = dateKey,
                status = status,
                morningSnackGiven = morningSnackGiven,
                updatedAt = now
            )
        }
        dao.upsertRijalulFajrAttendance(entry)
    }

    suspend fun markAllChildrenPresentToday(
        campaignId: String,
        dateKey: String = BengaliFormat.todayDateKey()
    ): Int {
        val children = dao.getChildrenForCampaignOnce(campaignId).filter { it.isActive }
        var markedCount = 0
        children.forEach { child ->
            val existing = dao.getChildAttendanceForDate(child.id, dateKey)
            if (existing?.status != DawahRijalulFajrService.ATTENDANCE_PRESENT) {
                setRijalulFajrAttendance(
                    childId = child.id,
                    campaignId = campaignId,
                    dateKey = dateKey,
                    status = DawahRijalulFajrService.ATTENDANCE_PRESENT
                )
                markedCount++
            }
        }
        return markedCount
    }

    suspend fun saveDawahContact(
        campaignId: String,
        personName: String,
        relationOrArea: String,
        dawahTopic: String,
        stage: String,
        followUpDateKey: String,
        note: String,
        guardianName: String = "",
        phoneNumber: String = "",
        inviteTargetCount: Int = 1,
        inviterChildId: String = ""
    ): DawahContactEntity {
        val cleanName = personName.trim()
        require(cleanName.isNotBlank()) { "ব্যক্তির নাম বা পরিচিতি লিখুন" }
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val entry = DawahContactEntity(
            campaignId = campaignId,
            inviterChildId = inviterChildId.trim(),
            personName = cleanName,
            guardianName = guardianName.trim(),
            phoneNumber = phoneNumber.trim(),
            relationOrArea = relationOrArea.trim().ifBlank { "প্রতিবেশী / মহল্লা" },
            dawahTopic = dawahTopic.trim().ifBlank { "জামাতে নামাজের আহ্বান" },
            stage = stage,
            inviteTargetCount = inviteTargetCount.coerceIn(1, 365),
            outreachCount = 1,
            followUpDateKey = if (stage == DawahRijalulFajrService.STAGE_REGULAR) "" else followUpDateKey.trim(),
            lastContactDateKey = today,
            createdDateKey = today,
            note = note.trim(),
            createdAt = now,
            updatedAt = now
        )
        dao.upsertDawahContact(entry)
        return entry
    }

    suspend fun updateDawahContact(
        contactId: String,
        personName: String,
        guardianName: String,
        phoneNumber: String,
        relationOrArea: String,
        dawahTopic: String,
        stage: String,
        inviteTargetCount: Int,
        followUpDateKey: String,
        note: String,
        inviterChildId: String? = null
    ): DawahContactEntity? {
        val existing = dao.getDawahContactById(contactId) ?: return null
        val cleanName = personName.trim()
        require(cleanName.isNotBlank()) { "ব্যক্তির নাম বা পরিচিতি লিখুন" }
        val updated = existing.copy(
            personName = cleanName,
            guardianName = guardianName.trim(),
            phoneNumber = phoneNumber.trim(),
            relationOrArea = relationOrArea.trim().ifBlank { "প্রতিবেশী / মহল্লা" },
            dawahTopic = dawahTopic.trim().ifBlank { "জামাতে নামাজের আহ্বান" },
            stage = stage,
            inviteTargetCount = inviteTargetCount.coerceIn(1, 365),
            followUpDateKey = if (stage == DawahRijalulFajrService.STAGE_REGULAR) "" else followUpDateKey.trim(),
            note = note.trim(),
            inviterChildId = inviterChildId?.trim() ?: existing.inviterChildId,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertDawahContact(updated)
        return updated
    }

    suspend fun advanceDawahContactStage(contactId: String): DawahContactEntity? {
        val existing = dao.getDawahContactById(contactId) ?: return null
        val next = DawahRijalulFajrService.nextStage(existing.stage)
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val updated = existing.copy(
            stage = next,
            outreachCount = existing.outreachCount + 1,
            lastContactDateKey = today,
            followUpDateKey = if (next == DawahRijalulFajrService.STAGE_REGULAR) "" else existing.followUpDateKey,
            updatedAt = now
        )
        dao.upsertDawahContact(updated)
        return updated
    }

    suspend fun markDawahFollowUpDone(contactId: String, nextFollowUpDateKey: String) {
        val existing = dao.getDawahContactById(contactId) ?: return
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        dao.upsertDawahContact(
            existing.copy(
                outreachCount = existing.outreachCount + 1,
                lastContactDateKey = today,
                followUpDateKey = nextFollowUpDateKey.trim(),
                updatedAt = now
            )
        )
    }

    suspend fun deleteDawahContact(contactId: String) {
        dao.deleteDawahContact(contactId)
    }

    suspend fun toggleDawahChecklist(
        campaignId: String,
        dateKey: String,
        itemId: String,
        completed: Boolean
    ) {
        if (completed) {
            dao.upsertDawahChecklist(
                DawahDailyChecklistEntity(
                    campaignId = campaignId,
                    dateKey = dateKey,
                    itemId = itemId,
                    completed = true,
                    updatedAt = System.currentTimeMillis()
                )
            )
        } else {
            dao.deleteDawahChecklistItem(campaignId, dateKey, itemId)
        }
    }

    suspend fun loadSampleDawahStarterData(campaignId: String) {
        val payload = SampleDataService.buildFullSamplePayload(campaignId = campaignId)
        dao.insertRijalulFajrChildren(payload.rijalulFajrChildren)
        val existingAtt = dao.getAllRijalulFajrAttendancesOnce().map { "${it.childId}_${it.dateKey}" }.toSet()
        dao.insertRijalulFajrAttendances(payload.rijalulFajrAttendances.filter { "${it.childId}_${it.dateKey}" !in existingAtt })
        dao.insertDawahContacts(payload.dawahContacts)
        val existingChecklists = dao.getAllDawahChecklistsOnce().map { "${it.campaignId}_${it.dateKey}_${it.itemId}" }.toSet()
        dao.insertDawahChecklists(payload.dawahChecklists.filter { "${it.campaignId}_${it.dateKey}_${it.itemId}" !in existingChecklists })
    }

    companion object {
        suspend fun ensureDefaultDawahCampaignSeeded(dao: DeenlipiDao) {
            if (dao.getAllDawahCampaignsOnce().isEmpty()) {
                val now = System.currentTimeMillis()
                val today = BengaliFormat.todayDateKey(now)
                dao.upsertDawahCampaign(
                    DawahCampaignEntity(
                        id = "default_rijalul_fajr_campaign",
                        title = "মহল্লা মসজিদ — ৪০ দিন রিজালুল ফজর ও দাওয়াহ",
                        campaignType = DawahRijalulFajrService.CAMPAIGN_RIJALUL_FAJR,
                        mosqueOrArea = "আমার মহল্লা / জামে মসজিদ",
                        targetDays = 40,
                        dailyDawahTarget = 3,
                        rewardSummary = "৪০ দিনে সাইকেল/বই, সাপ্তাহিক নাস্তা ও ফজরের বীর সনদ",
                        sponsorNote = "মহল্লা ও পরিবার উদ্যোগ",
                        startDateKey = today,
                        isActive = true,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        }

        /**
         * Seeds default verified dhikrs when empty and cleans any legacy Garden labels from stored rows.
         */
        suspend fun ensureDefaultDhikrsSeeded(dao: DeenlipiDao) {
            val existingDhikrs = dao.getAllDhikrsOnce()
            if (existingDhikrs.isEmpty()) {
                val defaults = listOf(
                    DhikrEntity(id = "default_subhanallah", nameBn = "সুবহানাল্লাহ", arabicText = "سُبْحَانَ اللّٰهِ", pronunciationBn = "সুবহানাল্লাহ", meaningBn = "আল্লাহ মহাপবিত্র", targetCount = 33),
                    DhikrEntity(id = "default_alhamdulillah", nameBn = "আলহামদুলিল্লাহ", arabicText = "اَلْحَمْدُ لِلّٰهِ", pronunciationBn = "আলহামদুলিল্লাহ", meaningBn = "সকল প্রশংসা কেবল আল্লাহর", targetCount = 33),
                    DhikrEntity(id = "default_allahuakbar", nameBn = "আল্লাহু আকবার", arabicText = "اَللّٰهُ أَكْبَرُ", pronunciationBn = "আল্লাহু আকবার", meaningBn = "আল্লাহ সর্বশ্রেষ্ঠ", targetCount = 33),
                    DhikrEntity(id = "default_tahlil", nameBn = "লা ইলাহা ইল্লাল্লাহ", arabicText = "لَا إِلٰهَ إِلَّا اللّٰهُ", pronunciationBn = "লা ইলাহা ইল্লাল্লাহ", meaningBn = "আল্লাহ ছাড়া সত্য কোনো উপাস্য নেই", targetCount = 33),
                    DhikrEntity(id = "default_istighfar", nameBn = "আসতাগফিরুল্লাহ", arabicText = "أَسْتَغْفِرُ اللّٰهَ", pronunciationBn = "আসতাগফিরুল্লাহ", meaningBn = "আমি আল্লাহর নিকট ক্ষমা প্রার্থনা করছি", targetCount = 33),
                    DhikrEntity(id = "default_subhanallahi_bihamdihi", nameBn = "সুবহানাল্লাহি ওয়া বিহামদিহি", arabicText = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ", pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহি", meaningBn = "আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি", targetCount = 100),
                    DhikrEntity(id = "default_durood", nameBn = "দরুদ শরিফ", arabicText = "اَللّٰهُمَّ صَلِّ وَسَلِّمْ عَلٰى نَبِيِّنَا مُحَمَّدٍ", pronunciationBn = "আল্লাহুম্মা সাল্লি ওয়া সাল্লিম আলা নাবিয়্যিনা মুহাম্মাদ", meaningBn = "হে আল্লাহ, আমাদের নবী মুহাম্মাদ (সা.)-এর ওপর রহমত ও শান্তি বর্ষণ করুন", targetCount = 33),
                    DhikrEntity(id = "default_hawqala", nameBn = "লা হাওলা ওয়া লা কুউওয়াতা ইল্লা বিল্লাহ", arabicText = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ", pronunciationBn = "লা হাওলা ওয়া লা কুউওয়াতা ইল্লা বিল্লাহ", meaningBn = "আল্লাহর সাহায্য ছাড়া পাপ থেকে বাঁচার বা পুণ্য করার কোনো শক্তি নেই", targetCount = 33),
                    DhikrEntity(id = "jannah_dhikr_subhanallah_azim", nameBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম", arabicText = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ، سُبْحَانَ اللّٰهِ الْعَظِيْمِ", pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম", meaningBn = "আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি; মহান আল্লাহ সুমহান ও পবিত্র", targetCount = 33)
                )
                dao.insertDhikrs(defaults)
                return
            }

            fun syncOfflineQueue(context: Context) {
    // Enqueue the SyncWorker for immediate execution
    SyncWorker.enqueueImmediateSync(context)
}

    // Clean any lingering Garden phrase from previously installed DB rows
    val azimRow = dao.getDhikrById("jannah_dhikr_subhanallah_azim")
            if (azimRow == null) {
                dao.upsertDhikr(
                    DhikrEntity(
                        id = "jannah_dhikr_subhanallah_azim",
                        nameBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম",
                        arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                        pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম",
                        meaningBn = "আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি; মহান আল্লাহ পবিত্র",
                        targetCount = 33,
                        isCustom = false
                    )
                )
            } else if (azimRow.nameBn.contains("বাগান") || azimRow.meaningBn.contains("বাগান")) {
                dao.upsertDhikr(
                    azimRow.copy(
                        nameBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম",
                        arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                        pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম",
                        meaningBn = "আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি; মহান আল্লাহ পবিত্র"
                    )
                )
            }
        }
    }
}
