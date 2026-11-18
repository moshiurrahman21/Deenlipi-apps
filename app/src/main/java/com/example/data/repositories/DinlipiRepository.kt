package com.example.data.repositories

import com.example.config.BengaliFormat
import com.example.data.AcademyProgressEntity
import com.example.data.ActiveFocusSessionEntity
import com.example.data.AfterPrayerAmalLogEntity
import com.example.data.AppSettingsEntity
import com.example.data.DeedEntity
import com.example.data.DhikrEntity
import com.example.data.DinlipiDao
import com.example.data.FavoriteDuaEntity
import com.example.data.FocusSessionEntity
import com.example.data.GardenActivityEntity
import com.example.data.GardenPlantEntity
import com.example.data.GoalEntity
import com.example.data.HabitEntity
import com.example.data.HabitLogEntity
import com.example.data.MorningEveningAdhkarLogEntity
import com.example.data.PrayerRecordEntity
import com.example.data.QuranBookmarkEntity
import com.example.data.QuranDailyAyahProgressEntity
import com.example.data.QuranGoalEntity
import com.example.data.QuranHistoryEntity
import com.example.data.QuranLastReadEntity
import com.example.data.RamadanDayLogEntity
import com.example.data.ReviewEntity
import com.example.data.RoutineEntity
import com.example.data.RoutineLogEntity
import com.example.data.SavingsDepositEntity
import com.example.data.SavingsGoalEntity
import com.example.data.SunnahRecordEntity
import com.example.data.TasbihSessionEntity
import com.example.data.TaskEntity
import com.example.services.ActiveFocusStatus
import com.example.services.FocusAnalyticsService
import com.example.services.FocusCategory
import com.example.services.FocusSessionPhase
import com.example.services.FocusSessionStatus
import com.example.services.FocusTimerEngine
import com.example.services.GardenType
import com.example.services.IslamicAcademyService
import com.example.services.JannahGardenService
import com.example.services.LifeGrowthService
import com.example.services.MasnunDuaItem
import com.example.services.QuranProgressService
import com.example.services.ReflectionWellbeingService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/**
 * Repository layer isolating UI and ViewModels from direct Room/SQLite calls.
 * Can be swapped for Firebase/Supabase/REST later by replacing this implementation.
 */
class DinlipiRepository(private val dao: DinlipiDao) {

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
    val gardenPlantsFlow: Flow<List<GardenPlantEntity>> = dao.observeAllGardenPlants()
    val gardenActivitiesFlow: Flow<List<GardenActivityEntity>> = dao.observeAllGardenActivities()
    val focusSessionsFlow: Flow<List<FocusSessionEntity>> = dao.observeAllFocusSessions()
    val activeFocusSessionFlow: Flow<ActiveFocusSessionEntity?> = dao.observeActiveFocusSession()
    val favoriteDuasFlow: Flow<List<FavoriteDuaEntity>> = dao.observeAllFavoriteDuas()
    val ramadanDayLogsFlow: Flow<List<RamadanDayLogEntity>> = dao.observeAllRamadanDayLogs()
    val academyProgressFlow: Flow<List<AcademyProgressEntity>> = dao.observeAllAcademyProgress()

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
        val normalizedDays = if (daysOfWeek.isEmpty()) {
            "1,2,3,4,5,6,7"
        } else {
            daysOfWeek.filter { it in 1..7 }.distinct().sorted().joinToString(",")
                .ifBlank { "1,2,3,4,5,6,7" }
        }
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

    // --- Demo Data, Reset & Backup Access ---
    suspend fun loadDemoData() {
        val today = BengaliFormat.todayDateKey()
        val yesterday = BengaliFormat.dateKeyForOffsetDays(-1)
        val twoDaysAgo = BengaliFormat.dateKeyForOffsetDays(-2)
        val tomorrow = BengaliFormat.dateKeyForOffsetDays(1)
        val nextMonth = BengaliFormat.dateKeyForOffsetDays(30)
        val now = System.currentTimeMillis()

        val demoHabit1 = HabitEntity(
            id = "demo_habit_fajr",
            title = "[ডেমো] ফজরের নামাজ জামাতে আদায়",
            dailyTarget = 1,
            sortOrder = 1,
            createdAt = now,
            updatedAt = now
        )
        val demoHabit2 = HabitEntity(
            id = "demo_habit_salat",
            title = "[ডেমো] ৫ ওয়াক্ত ফরজ নামাজ",
            dailyTarget = 5,
            sortOrder = 2,
            createdAt = now,
            updatedAt = now
        )
        val demoHabit3 = HabitEntity(
            id = "demo_habit_quran",
            title = "[ডেমো] প্রতিদিন ১০ আয়াত তিলাওয়াত",
            dailyTarget = 1,
            sortOrder = 3,
            createdAt = now,
            updatedAt = now
        )

        dao.insertHabits(listOf(demoHabit1, demoHabit2, demoHabit3))
        dao.insertHabitLogs(
            listOf(
                HabitLogEntity(habitId = demoHabit1.id, date = twoDaysAgo, count = 1),
                HabitLogEntity(habitId = demoHabit1.id, date = yesterday, count = 1),
                HabitLogEntity(habitId = demoHabit1.id, date = today, count = 1),
                HabitLogEntity(habitId = demoHabit2.id, date = yesterday, count = 5),
                HabitLogEntity(habitId = demoHabit2.id, date = today, count = 3),
                HabitLogEntity(habitId = demoHabit3.id, date = today, count = 1)
            )
        )

        dao.insertDeeds(
            listOf(
                DeedEntity(
                    id = "demo_deed_good_1",
                    date = today,
                    type = "good",
                    title = "[ডেমো] মা-বাবার খোঁজখবর নেওয়া ও সালাম দেওয়া"
                ),
                DeedEntity(
                    id = "demo_deed_good_2",
                    date = today,
                    type = "good",
                    title = "[ডেমো] সহপাঠীকে পড়াশোনায় সাহায্য করা"
                ),
                DeedEntity(
                    id = "demo_deed_corr_1",
                    date = today,
                    type = "correction",
                    title = "[ডেমো] অহেতুক সোশ্যাল মিডিয়ায় সময় নষ্ট কমানো"
                )
            )
        )

        val demoGoalDeen = GoalEntity(
            id = "demo_goal_deen",
            title = "[ডেমো] নামাজে খুশু ও ধারাবাহিকতা অর্জন",
            category = "দ্বীন",
            deadline = nextMonth,
            manualProgress = 50
        )
        val demoGoalStudy = GoalEntity(
            id = "demo_goal_study",
            title = "[ডেমো] সেমিস্টার পরীক্ষার প্রস্তুতি সম্পন্ন করা",
            category = "শিক্ষা",
            deadline = nextMonth,
            manualProgress = 40
        )
        dao.insertGoals(listOf(demoGoalDeen, demoGoalStudy))

        dao.insertTasks(
            listOf(
                TaskEntity(
                    id = "demo_task_1",
                    title = "[ডেমো] সূরা মূলক অর্থসহ পাঠ",
                    deadline = today,
                    priority = "MUST_DO",
                    category = "দ্বীন",
                    goalId = demoGoalDeen.id,
                    done = true,
                    doneAt = now
                ),
                TaskEntity(
                    id = "demo_task_2",
                    title = "[ডেমো] অধ্যায় ৩-এর নোট রিভিশন করা",
                    deadline = today,
                    priority = "MUST_DO",
                    category = "শিক্ষা",
                    goalId = demoGoalStudy.id,
                    done = false
                ),
                TaskEntity(
                    id = "demo_task_3",
                    title = "[ডেমো] পরিবারের জন্য বাজার সম্পন্ন করা",
                    deadline = tomorrow,
                    priority = "SHOULD_DO",
                    category = "পরিবার",
                    goalId = null,
                    done = false
                )
            )
        )

        val routine1 = RoutineEntity(
            id = "demo_routine_1",
            title = "[ডেমো] ফজর ও সকালের কুরআন তিলাওয়াত",
            startTime = "05:15",
            endTime = "06:00",
            daysOfWeek = "1,2,3,4,5,6,7",
            reminderEnabled = false
        )
        val routine2 = RoutineEntity(
            id = "demo_routine_2",
            title = "[ডেমো] মনোযোগী পড়াশোনা / কাজ (Deep Work)",
            startTime = "09:00",
            endTime = "12:00",
            daysOfWeek = "1,2,3,4,5,6,7",
            reminderEnabled = false
        )
        val routine3 = RoutineEntity(
            id = "demo_routine_3",
            title = "[ডেমো] মাগরিব পরবর্তী পরিবার ও আত্মসমালোচনা",
            startTime = "18:30",
            endTime = "19:30",
            daysOfWeek = "1,2,3,4,5,6,7",
            reminderEnabled = false
        )
        dao.insertRoutines(listOf(routine1, routine2, routine3))
        dao.insertRoutineLogs(
            listOf(
                RoutineLogEntity(routineId = routine1.id, date = today, completed = true)
            )
        )

        val savingsGoal = SavingsGoalEntity(
            id = "demo_savings_1",
            title = "[ডেমো] মাসিক গোপন সদকা তহবিল",
            targetAmount = 1000.0,
            deadline = nextMonth,
            donated = false
        )
        dao.insertSavingsGoals(listOf(savingsGoal))
        dao.insertSavingsDeposits(
            listOf(
                SavingsDepositEntity(
                    id = "demo_deposit_1",
                    savingsGoalId = savingsGoal.id,
                    date = yesterday,
                    amount = 200.0,
                    note = "[ডেমো] প্রথম সঞ্চয়"
                ),
                SavingsDepositEntity(
                    id = "demo_deposit_2",
                    savingsGoalId = savingsGoal.id,
                    date = today,
                    amount = 150.0,
                    note = "[ডেমো] জুমার সদকা সঞ্চয়"
                )
            )
        )

        dao.upsertReview(
            ReviewEntity(
                id = "demo_review_yesterday",
                date = yesterday,
                goodDone = "[ডেমো] জামাতে ফজর ও মা-বাবার খেদমত",
                toCorrect = "[ডেমো] ঘুমানোর আগে ফোন ব্যবহার কমানো",
                timeUsedProperly = "আংশিক",
                importantTasksFinished = "হ্যাঁ",
                improveTomorrow = "[ডেমো] সকাল ৯টার মধ্যে প্রধান কাজ শুরু করা",
                privateNote = "[ডেমো] আলহামদুলিল্লাহ, ছোট পদক্ষেপে এগিয়ে যাচ্ছি।"
            )
        )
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
    ) {
        val cleanName = nameBn.trim()
        require(cleanName.isNotBlank()) { "যিকিরের নাম লিখুন" }
        val now = System.currentTimeMillis()
        val existing = id?.let { dao.getDhikrById(it) }
        val entity = DhikrEntity(
            id = id ?: UUID.randomUUID().toString(),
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
    }

    suspend fun updateDhikrCount(id: String, count: Int) {
        val existing = dao.getDhikrById(id) ?: return
        dao.upsertDhikr(
            existing.copy(
                currentCount = count.coerceAtLeast(0),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetDhikrSession(id: String) {
        val existing = dao.getDhikrById(id) ?: return
        dao.upsertDhikr(
            existing.copy(
                currentCount = 0,
                updatedAt = System.currentTimeMillis()
            )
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

        // Explicit audit gate: ONLY verified Jannah-linked dhikr IDs contribute to Jannah Garden
        if (JannahGardenService.isEligibleDhikrId(dhikrId)) {
            recordVerifiedJannahDhikrCompletion(
                dhikrId = dhikrId,
                date = date,
                count = count,
                eventDedupKey = "JANNAH:TASBIH:$sessionId"
            )
        }
    }

    /**
     * Records a completed authentic Jannah-linked dhikr explicitly.
     * Strictly rejects unverified or unrelated dhikr IDs so generic habits/tasbih never plant Jannah trees.
     */
    suspend fun recordVerifiedJannahDhikrCompletion(
        dhikrId: String,
        date: String,
        count: Int = 1,
        eventDedupKey: String? = null
    ): Result<Boolean> {
        if (!JannahGardenService.isEligibleDhikrId(dhikrId)) {
            return Result.failure(
                IllegalArgumentException("শুধুমাত্র নির্দিষ্ট প্রামাণ্য জিকিরই জান্নাতের বাগানে যুক্ত হতে পারে।")
            )
        }
        val archetype = JannahGardenService.findArchetypeByDhikrId(dhikrId)
            ?: return Result.failure(IllegalArgumentException("অজানা জিকির আইডি"))
        val safeCount = count.coerceAtLeast(1)
        val dedup = eventDedupKey ?: "JANNAH:${dhikrId}:${date}:${UUID.randomUUID()}"
        val activity = GardenActivityEntity(
            gardenType = GardenType.JANNAH.id,
            category = archetype.plantId,
            activityType = "VERIFIED_DHIKR",
            relatedActivityId = dhikrId,
            activityDate = date,
            activityCount = safeCount,
            dedupKey = dedup,
            createdAt = System.currentTimeMillis()
        )
        val recorded = dao.recordGardenPlantActivityTransaction(
            plantId = archetype.plantId,
            gardenType = GardenType.JANNAH.id,
            plantType = archetype.visualType.id,
            category = archetype.plantId,
            title = archetype.plantTitleBn,
            relatedDhikrId = dhikrId,
            activity = activity,
            computeStage = { total -> JannahGardenService.calculateSymbolicStage(total).id }
        )
        return Result.success(recorded)
    }

    /**
     * Persists a non-punitive snapshot for a Life Growth category plant when its real activity count > 0.
     */
    suspend fun syncLifeGrowthPlantSnapshot(
        plantId: String,
        categoryKey: String,
        titleBn: String,
        visualTypeId: String,
        activityCount: Int,
        stageId: String
    ) {
        if (activityCount <= 0) return
        val existing = dao.getGardenPlantById(plantId)
        val now = System.currentTimeMillis()
        if (existing != null && existing.totalActionsCount == activityCount && existing.growthStage == stageId) {
            return
        }
        dao.upsertGardenPlant(
            GardenPlantEntity(
                id = plantId,
                gardenType = GardenType.LIFE.id,
                plantType = visualTypeId,
                category = categoryKey,
                title = titleBn,
                relatedDhikrId = null,
                totalActionsCount = activityCount,
                growthStage = stageId,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
                isActive = true
            )
        )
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

    /**
     * Finalizes active session as COMPLETED or CANCELLED atomically.
     * ONLY COMPLETED FOCUS sessions contribute to Life Growth Garden ("FOCUS");
     * Break phases are never stored in focus_sessions and never create Jannah trees.
     */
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

        val gardenActivity = if (status == FocusSessionStatus.COMPLETED && finalized.actualDurationSeconds > 0) {
            GardenActivityEntity(
                gardenType = GardenType.LIFE.id,
                category = "FOCUS",
                activityType = "FOCUS",
                relatedActivityId = finalized.id,
                activityDate = finalized.dateKey,
                activityCount = 1,
                dedupKey = "LIFE:FOCUS:${finalized.id}",
                createdAt = nowWallMs
            )
        } else {
            null
        }

        dao.finalizeFocusSessionTransaction(
            session = finalized,
            lifeGardenActivity = gardenActivity,
            computeLifeStage = { total -> LifeGrowthService.calculateStage(total).id }
        )
        return Result.success(finalized)
    }

    suspend fun deleteFocusSession(sessionId: String) {
        dao.deleteFocusSessionAndSyncGardenTransaction(
            sessionId = sessionId,
            computeLifeStage = { total -> LifeGrowthService.calculateStage(total).id }
        )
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

    suspend fun getDaoForBackup(): DinlipiDao = dao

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

    companion object {
        /**
         * Seeds default verified dhikrs when the table is empty (e.g. fresh install or v1-v5 restore)
         * and ensures the Jannah-linked dhikr entry is always present without overwriting custom items.
         */
        suspend fun ensureDefaultDhikrsSeeded(dao: DinlipiDao) {
            val existingDhikrs = dao.getAllDhikrsOnce()
            if (existingDhikrs.isEmpty()) {
                val defaults = listOf(
                    DhikrEntity(id = "default_subhanallah", nameBn = "সুবহানাল্লাহ", arabicText = "سُبْحَانَ اللَّهِ", pronunciationBn = "সুবহানাল্লাহ", meaningBn = "আল্লাহ মহাপবিত্র", targetCount = 33),
                    DhikrEntity(id = "default_alhamdulillah", nameBn = "আলহামদুলিল্লাহ", arabicText = "الْحَمْدُ لِلَّهِ", pronunciationBn = "আলহামদুলিল্লাহ", meaningBn = "সকল প্রশংসা কেবল আল্লাহর", targetCount = 33),
                    DhikrEntity(id = "default_allahuakbar", nameBn = "আল্লাহু আকবার", arabicText = "اللَّهُ أَكْبَرُ", pronunciationBn = "আল্লাহু আকবার", meaningBn = "আল্লাহ সর্বশ্রেষ্ঠ", targetCount = 34),
                    DhikrEntity(id = "default_tahlil", nameBn = "লা ইলাহা ইল্লাল্লাহ", arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ", pronunciationBn = "লা ইলাহা ইল্লাল্লাহ", meaningBn = "আল্লাহ ছাড়া সত্য কোনো উপাস্য নেই", targetCount = 100),
                    DhikrEntity(id = "default_istighfar", nameBn = "আস্তাগফিরুল্লাহ", arabicText = "أَسْتَغْفِرُ اللَّهَ", pronunciationBn = "আস্তাগফিরুল্লাহ", meaningBn = "আমি আল্লাহর নিকট ক্ষমা প্রার্থনা করছি", targetCount = 100),
                    DhikrEntity(id = "default_subhanallahi_bihamdihi", nameBn = "সুবহানাল্লাহি ওয়া বিহামদিহি", arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহি", meaningBn = "আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি", targetCount = 100),
                    DhikrEntity(id = "default_durood", nameBn = "দরূদ শরীফ", arabicText = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", pronunciationBn = "আল্লাহুম্মা সাল্লি আলা মুহাম্মাদ", meaningBn = "হে আল্লাহ, মুহাম্মাদের ওপর শান্তি বর্ষণ করুন", targetCount = 100),
                    DhikrEntity(id = "default_hawqala", nameBn = "লা হাওলা ওয়ালা কুওয়াতা ইল্লা বিল্লাহ", arabicText = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", pronunciationBn = "লা হাওলা ওয়ালা কুওয়াতা ইল্লা বিল্লাহ", meaningBn = "আল্লাহর সাহায্য ছাড়া পাপ থেকে বাঁচার বা পুণ্য করার কোনো শক্তি নেই", targetCount = 100)
                )
                dao.insertDhikrs(defaults)
            }
            if (dao.getDhikrById("jannah_dhikr_subhanallah_azim") == null) {
                dao.upsertDhikr(
                    DhikrEntity(
                        id = "jannah_dhikr_subhanallah_azim",
                        nameBn = "সুবহানাল্লাহিল আজীম ওয়া বিহামদিহী (জান্নাতের বাগান)",
                        arabicText = "سُبْحَانَ اللَّهِ الْعَظِيمِ وَبِحَمْدِهِ",
                        pronunciationBn = "সুবহানাল্লাহিল আজীম ওয়া বিহামদিহী",
                        meaningBn = "মহা-মহিমাময় আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি",
                        targetCount = 33,
                        isCustom = false
                    )
                )
            }
        }
    }
}
