package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DinlipiDao {

    // --- Settings ---
    @Query("SELECT * FROM app_settings WHERE id = 'default_settings' LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 'default_settings' LIMIT 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    // --- Deeds ---
    @Query("SELECT * FROM deeds ORDER BY date DESC, createdAt DESC")
    fun observeAllDeeds(): Flow<List<DeedEntity>>

    @Query("SELECT * FROM deeds")
    suspend fun getAllDeedsOnce(): List<DeedEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDeed(deed: DeedEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeeds(deeds: List<DeedEntity>)

    @Query("DELETE FROM deeds WHERE id = :id")
    suspend fun deleteDeed(id: String)

    // --- Habits & Habit Logs ---
    @Query("SELECT * FROM habits WHERE archived = 0 ORDER BY sortOrder ASC, createdAt ASC")
    fun observeActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits")
    suspend fun getAllHabitsOnce(): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE sourceDuaId = :sourceDuaId AND archived = 0 LIMIT 1")
    suspend fun getActiveHabitBySourceDuaId(sourceDuaId: String): HabitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<HabitEntity>)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: String)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteHabitLogsForHabit(habitId: String)

    @Transaction
    suspend fun deleteHabitTransaction(habitId: String) {
        deleteHabitLogsForHabit(habitId)
        deleteHabit(habitId)
    }

    @Query("SELECT * FROM habit_logs")
    fun observeAllHabitLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    suspend fun getAllHabitLogsOnce(): List<HabitLogEntity>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getHabitLog(habitId: String, date: String): HabitLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabitLog(log: HabitLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLogs(logs: List<HabitLogEntity>)

    // --- Goals ---
    @Query("SELECT * FROM goals ORDER BY done ASC, createdAt DESC")
    fun observeAllGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals")
    suspend fun getAllGoalsOnce(): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(goal: GoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<GoalEntity>)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteGoal(id: String)

    @Transaction
    suspend fun deleteGoalTransaction(goalId: String) {
        unlinkTasksFromGoal(goalId)
        deleteGoal(goalId)
    }

    // --- Tasks ---
    @Query("SELECT * FROM tasks ORDER BY done ASC, deadline ASC, createdAt DESC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasksOnce(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("UPDATE tasks SET goalId = NULL WHERE goalId = :goalId")
    suspend fun unlinkTasksFromGoal(goalId: String)

    // --- Routines & Routine Logs ---
    @Query("SELECT * FROM routines ORDER BY startTime ASC")
    fun observeAllRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines")
    suspend fun getAllRoutinesOnce(): List<RoutineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(routine: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutines(routines: List<RoutineEntity>)

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteRoutine(id: String)

    @Query("DELETE FROM routine_logs WHERE routineId = :routineId")
    suspend fun deleteRoutineLogsForRoutine(routineId: String)

    @Transaction
    suspend fun deleteRoutineTransaction(routineId: String) {
        deleteRoutineLogsForRoutine(routineId)
        deleteRoutine(routineId)
    }

    @Query("SELECT * FROM routine_logs")
    fun observeAllRoutineLogs(): Flow<List<RoutineLogEntity>>

    @Query("SELECT * FROM routine_logs")
    suspend fun getAllRoutineLogsOnce(): List<RoutineLogEntity>

    @Query("SELECT * FROM routine_logs WHERE routineId = :routineId AND date = :date LIMIT 1")
    suspend fun getRoutineLog(routineId: String, date: String): RoutineLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutineLog(log: RoutineLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineLogs(logs: List<RoutineLogEntity>)

    @Query("DELETE FROM routine_logs WHERE routineId = :routineId AND date = :date")
    suspend fun deleteRoutineLog(routineId: String, date: String)

    // --- Reviews ---
    @Query("SELECT * FROM reviews ORDER BY date DESC")
    fun observeAllReviews(): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews")
    suspend fun getAllReviewsOnce(): List<ReviewEntity>

    @Query("SELECT * FROM reviews WHERE date = :date LIMIT 1")
    suspend fun getReviewForDate(date: String): ReviewEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReview(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<ReviewEntity>)

    @Query("DELETE FROM reviews WHERE id = :id")
    suspend fun deleteReview(id: String)

    // --- Sadaqah Savings ---
    @Query("SELECT * FROM savings_goals ORDER BY donated ASC, createdAt DESC")
    fun observeAllSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals")
    suspend fun getAllSavingsGoalsOnce(): List<SavingsGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavingsGoal(goal: SavingsGoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoals(goals: List<SavingsGoalEntity>)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteSavingsGoal(id: String)

    @Query("SELECT * FROM savings_deposits ORDER BY date DESC, createdAt DESC")
    fun observeAllSavingsDeposits(): Flow<List<SavingsDepositEntity>>

    @Query("SELECT * FROM savings_deposits")
    suspend fun getAllSavingsDepositsOnce(): List<SavingsDepositEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavingsDeposit(deposit: SavingsDepositEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsDeposits(deposits: List<SavingsDepositEntity>)

    @Query("DELETE FROM savings_deposits WHERE savingsGoalId = :goalId")
    suspend fun deleteDepositsForGoal(goalId: String)

    @Transaction
    suspend fun deleteSavingsGoalTransaction(goalId: String) {
        deleteDepositsForGoal(goalId)
        deleteSavingsGoal(goalId)
    }

    @Query("DELETE FROM savings_deposits WHERE id = :id")
    suspend fun deleteSavingsDeposit(id: String)

    // --- Bulk Clear / Replace Operations ---
    @Query("DELETE FROM deeds")
    suspend fun clearDeeds()

    @Query("DELETE FROM habits")
    suspend fun clearHabits()

    @Query("DELETE FROM habit_logs")
    suspend fun clearHabitLogs()

    @Query("DELETE FROM goals")
    suspend fun clearGoals()

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    @Query("DELETE FROM routines")
    suspend fun clearRoutines()

    @Query("DELETE FROM routine_logs")
    suspend fun clearRoutineLogs()

    @Query("DELETE FROM reviews")
    suspend fun clearReviews()

    @Query("DELETE FROM savings_goals")
    suspend fun clearSavingsGoals()

    @Query("DELETE FROM savings_deposits")
    suspend fun clearSavingsDeposits()

    // --- Favorite Masnun Duas ---
    @Query("SELECT * FROM favorite_duas ORDER BY createdAt DESC")
    fun observeAllFavoriteDuas(): Flow<List<FavoriteDuaEntity>>

    @Query("SELECT * FROM favorite_duas")
    suspend fun getAllFavoriteDuasOnce(): List<FavoriteDuaEntity>

    @Query("SELECT * FROM favorite_duas WHERE duaId = :duaId LIMIT 1")
    suspend fun getFavoriteDuaById(duaId: String): FavoriteDuaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavoriteDua(favorite: FavoriteDuaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteDuas(favorites: List<FavoriteDuaEntity>)

    @Query("DELETE FROM favorite_duas WHERE duaId = :duaId")
    suspend fun deleteFavoriteDua(duaId: String)

    @Query("DELETE FROM favorite_duas")
    suspend fun clearFavoriteDuas()

    // --- Ramadan Daily Logs (Sprint 3.5) ---
    @Query("SELECT * FROM ramadan_day_logs ORDER BY dateKey DESC")
    fun observeAllRamadanDayLogs(): Flow<List<RamadanDayLogEntity>>

    @Query("SELECT * FROM ramadan_day_logs ORDER BY dateKey DESC")
    suspend fun getAllRamadanDayLogsOnce(): List<RamadanDayLogEntity>

    @Query("SELECT * FROM ramadan_day_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getRamadanDayLog(dateKey: String): RamadanDayLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRamadanDayLog(log: RamadanDayLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRamadanDayLogs(logs: List<RamadanDayLogEntity>)

    @Query("DELETE FROM ramadan_day_logs")
    suspend fun clearRamadanDayLogs()

    // --- Islamic Knowledge Academy Progress (Sprint 3.10) ---
    @Query("SELECT * FROM academy_progress ORDER BY updatedAt DESC")
    fun observeAllAcademyProgress(): Flow<List<AcademyProgressEntity>>

    @Query("SELECT * FROM academy_progress ORDER BY updatedAt DESC")
    suspend fun getAllAcademyProgressOnce(): List<AcademyProgressEntity>

    @Query("SELECT * FROM academy_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getAcademyProgress(lessonId: String): AcademyProgressEntity?

    @Query("SELECT * FROM academy_progress WHERE unitId = :unitId")
    suspend fun getAcademyProgressForUnitOnce(unitId: String): List<AcademyProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAcademyProgress(progress: AcademyProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAcademyProgressList(list: List<AcademyProgressEntity>)

    @Query("DELETE FROM academy_progress")
    suspend fun clearAcademyProgress()

    // --- Prayer Records ---
    @Query("SELECT * FROM prayer_records WHERE date = :date")
    fun observePrayerRecordsForDate(date: String): Flow<List<PrayerRecordEntity>>

    @Query("SELECT * FROM prayer_records ORDER BY date DESC, updatedAt DESC")
    fun observeAllPrayerRecords(): Flow<List<PrayerRecordEntity>>

    @Query("SELECT * FROM prayer_records")
    suspend fun getAllPrayerRecordsOnce(): List<PrayerRecordEntity>

    @Query("SELECT * FROM prayer_records WHERE date = :date")
    suspend fun getPrayerRecordsForDateOnce(date: String): List<PrayerRecordEntity>

    @Query("SELECT * FROM prayer_records WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun observePrayerRecordsBetween(startDate: String, endDate: String): Flow<List<PrayerRecordEntity>>

    @Query("SELECT * FROM prayer_records WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    suspend fun getPrayerRecordsBetweenOnce(startDate: String, endDate: String): List<PrayerRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerRecord(record: PrayerRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerRecords(records: List<PrayerRecordEntity>)

    @Query("DELETE FROM prayer_records WHERE date = :date AND prayerKey = :prayerKey")
    suspend fun deletePrayerRecord(date: String, prayerKey: String)

    @Query("DELETE FROM prayer_records")
    suspend fun clearPrayerRecords()

    // --- Sunnah Records ---
    @Query("SELECT * FROM sunnah_records WHERE date = :date")
    fun observeSunnahRecordsForDate(date: String): Flow<List<SunnahRecordEntity>>

    @Query("SELECT * FROM sunnah_records ORDER BY date DESC, updatedAt DESC")
    fun observeAllSunnahRecords(): Flow<List<SunnahRecordEntity>>

    @Query("SELECT * FROM sunnah_records")
    suspend fun getAllSunnahRecordsOnce(): List<SunnahRecordEntity>

    @Query("SELECT * FROM sunnah_records WHERE date = :date")
    suspend fun getSunnahRecordsForDateOnce(date: String): List<SunnahRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSunnahRecord(record: SunnahRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSunnahRecords(records: List<SunnahRecordEntity>)

    @Query("DELETE FROM sunnah_records WHERE date = :date AND sunnahKey = :sunnahKey")
    suspend fun deleteSunnahRecord(date: String, sunnahKey: String)

    @Query("DELETE FROM sunnah_records")
    suspend fun clearSunnahRecords()

    // --- Quran Bookmarks ---
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun observeAllQuranBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Query("SELECT * FROM quran_bookmarks")
    suspend fun getAllQuranBookmarksOnce(): List<QuranBookmarkEntity>

    @Query("SELECT * FROM quran_bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getQuranBookmark(surahNumber: Int, ayahNumber: Int): QuranBookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuranBookmark(bookmark: QuranBookmarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuranBookmarks(bookmarks: List<QuranBookmarkEntity>)

    @Query("DELETE FROM quran_bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteQuranBookmark(surahNumber: Int, ayahNumber: Int)

    @Query("DELETE FROM quran_bookmarks")
    suspend fun clearQuranBookmarks()

    // --- Quran History ---
    @Query("SELECT * FROM quran_history ORDER BY readAt DESC LIMIT :limit")
    fun observeQuranHistory(limit: Int = 30): Flow<List<QuranHistoryEntity>>

    @Query("SELECT * FROM quran_history ORDER BY readAt DESC")
    suspend fun getAllQuranHistoryOnce(): List<QuranHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuranHistory(history: QuranHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuranHistories(histories: List<QuranHistoryEntity>)

    @Query("DELETE FROM quran_history")
    suspend fun clearQuranHistory()

    // --- Quran Last Read ---
    @Query("SELECT * FROM quran_last_read WHERE id = 'last_read' LIMIT 1")
    fun observeQuranLastRead(): Flow<QuranLastReadEntity?>

    @Query("SELECT * FROM quran_last_read WHERE id = 'last_read' LIMIT 1")
    suspend fun getQuranLastReadOnce(): QuranLastReadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuranLastRead(lastRead: QuranLastReadEntity)

    @Query("DELETE FROM quran_last_read")
    suspend fun clearQuranLastRead()

    // --- Quran Goals & Preferences ---
    @Query("SELECT * FROM quran_goals WHERE id = 'default_goal' LIMIT 1")
    fun observeQuranGoal(): Flow<QuranGoalEntity?>

    @Query("SELECT * FROM quran_goals WHERE id = 'default_goal' LIMIT 1")
    suspend fun getQuranGoalOnce(): QuranGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuranGoal(goal: QuranGoalEntity)

    @Query("DELETE FROM quran_goals")
    suspend fun clearQuranGoal()

    // --- Quran Daily Unique Ayah Progress (Sprint 2.7) ---
    @Query("SELECT * FROM quran_daily_ayah_progress ORDER BY createdAtMillis DESC")
    fun observeAllQuranDailyAyahProgress(): Flow<List<QuranDailyAyahProgressEntity>>

    @Query("SELECT * FROM quran_daily_ayah_progress")
    suspend fun getAllQuranDailyAyahProgressOnce(): List<QuranDailyAyahProgressEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuranDailyAyahProgressIgnore(entry: QuranDailyAyahProgressEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuranDailyAyahProgressListIgnore(entries: List<QuranDailyAyahProgressEntity>)

    @Query("DELETE FROM quran_daily_ayah_progress")
    suspend fun clearQuranDailyAyahProgress()

    // --- After Prayer Amal Logs ---
    @Query("SELECT * FROM after_prayer_amal_logs WHERE date = :date AND prayerKey = :prayerKey")
    fun observeAmalLogsForPrayer(date: String, prayerKey: String): Flow<List<AfterPrayerAmalLogEntity>>

    @Query("SELECT * FROM after_prayer_amal_logs WHERE date = :date")
    fun observeAllAmalLogsForDate(date: String): Flow<List<AfterPrayerAmalLogEntity>>

    @Query("SELECT * FROM after_prayer_amal_logs ORDER BY date DESC, updatedAt DESC")
    fun observeAllAmalLogs(): Flow<List<AfterPrayerAmalLogEntity>>

    @Query("SELECT * FROM after_prayer_amal_logs")
    suspend fun getAllAmalLogsOnce(): List<AfterPrayerAmalLogEntity>

    @Query("SELECT * FROM after_prayer_amal_logs WHERE date = :date AND prayerKey = :prayerKey")
    suspend fun getAmalLogsForPrayerOnce(date: String, prayerKey: String): List<AfterPrayerAmalLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAmalLog(log: AfterPrayerAmalLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAmalLogs(logs: List<AfterPrayerAmalLogEntity>)

    @Query("DELETE FROM after_prayer_amal_logs WHERE date = :date AND prayerKey = :prayerKey AND amalId = :amalId")
    suspend fun deleteAmalLog(date: String, prayerKey: String, amalId: String)

    @Query("DELETE FROM after_prayer_amal_logs")
    suspend fun clearAfterPrayerAmalLogs()

    // --- Dhikrs (Digital Tasbih 2.0) ---
    @Query("SELECT * FROM dhikrs ORDER BY isCustom ASC, createdAt ASC")
    fun observeAllDhikrs(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM dhikrs ORDER BY isCustom ASC, createdAt ASC")
    suspend fun getAllDhikrsOnce(): List<DhikrEntity>

    @Query("SELECT * FROM dhikrs WHERE id = :id LIMIT 1")
    suspend fun getDhikrById(id: String): DhikrEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDhikr(dhikr: DhikrEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDhikrs(dhikrs: List<DhikrEntity>)

    @Query("DELETE FROM dhikrs WHERE id = :id")
    suspend fun deleteDhikr(id: String)

    @Query("DELETE FROM dhikrs")
    suspend fun clearDhikrs()

    // --- Tasbih Sessions ---
    @Query("SELECT * FROM tasbih_sessions ORDER BY timestamp DESC")
    fun observeAllTasbihSessions(): Flow<List<TasbihSessionEntity>>

    @Query("SELECT * FROM tasbih_sessions WHERE dhikrId = :dhikrId ORDER BY timestamp DESC")
    fun observeTasbihSessionsForDhikr(dhikrId: String): Flow<List<TasbihSessionEntity>>

    @Query("SELECT * FROM tasbih_sessions WHERE date = :date ORDER BY timestamp DESC")
    fun observeTasbihSessionsForDate(date: String): Flow<List<TasbihSessionEntity>>

    @Query("SELECT * FROM tasbih_sessions")
    suspend fun getAllTasbihSessionsOnce(): List<TasbihSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasbihSession(session: TasbihSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbihSessions(sessions: List<TasbihSessionEntity>)

    @Query("DELETE FROM tasbih_sessions")
    suspend fun clearTasbihSessions()

    // --- Morning & Evening Adhkar Logs ---
    @Query("SELECT * FROM morning_evening_adhkar_logs WHERE date = :date AND period = :period")
    fun observeMorningEveningAdhkarLogs(date: String, period: String): Flow<List<MorningEveningAdhkarLogEntity>>

    @Query("SELECT * FROM morning_evening_adhkar_logs WHERE date = :date")
    fun observeAllMorningEveningAdhkarLogsForDate(date: String): Flow<List<MorningEveningAdhkarLogEntity>>

    @Query("SELECT * FROM morning_evening_adhkar_logs ORDER BY completedAt DESC")
    fun observeAllMorningEveningAdhkarLogs(): Flow<List<MorningEveningAdhkarLogEntity>>

    @Query("SELECT * FROM morning_evening_adhkar_logs")
    suspend fun getAllMorningEveningAdhkarLogsOnce(): List<MorningEveningAdhkarLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMorningEveningAdhkarLog(log: MorningEveningAdhkarLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMorningEveningAdhkarLogs(logs: List<MorningEveningAdhkarLogEntity>)

    @Query("DELETE FROM morning_evening_adhkar_logs WHERE date = :date AND period = :period AND adhkarId = :adhkarId")
    suspend fun deleteMorningEveningAdhkarLog(date: String, period: String, adhkarId: String)

    @Query("DELETE FROM morning_evening_adhkar_logs")
    suspend fun clearMorningEveningAdhkarLogs()

    // --- Garden Plants & Activities (Sprint 2.5) ---
    @Query("SELECT * FROM garden_plants WHERE isActive = 1 ORDER BY createdAt ASC")
    fun observeAllGardenPlants(): Flow<List<GardenPlantEntity>>

    @Query("SELECT * FROM garden_plants")
    suspend fun getAllGardenPlantsOnce(): List<GardenPlantEntity>

    @Query("SELECT * FROM garden_plants WHERE id = :id LIMIT 1")
    suspend fun getGardenPlantById(id: String): GardenPlantEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGardenPlant(plant: GardenPlantEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGardenPlants(plants: List<GardenPlantEntity>)

    @Query("DELETE FROM garden_plants")
    suspend fun clearGardenPlants()

    @Query("SELECT * FROM garden_activities ORDER BY createdAt DESC")
    fun observeAllGardenActivities(): Flow<List<GardenActivityEntity>>

    @Query("SELECT * FROM garden_activities")
    suspend fun getAllGardenActivitiesOnce(): List<GardenActivityEntity>

    @Query("SELECT * FROM garden_activities WHERE dedupKey = :dedupKey LIMIT 1")
    suspend fun getGardenActivityByDedupKey(dedupKey: String): GardenActivityEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGardenActivityIgnoreConflict(activity: GardenActivityEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGardenActivitiesIgnore(activities: List<GardenActivityEntity>)

    @Query("DELETE FROM garden_activities")
    suspend fun clearGardenActivities()

    @Query("DELETE FROM garden_activities WHERE dedupKey = :dedupKey")
    suspend fun deleteGardenActivityByDedupKey(dedupKey: String)

    @Query("DELETE FROM garden_plants WHERE id = :id")
    suspend fun deleteGardenPlantById(id: String)

    // --- Focus & Deep Work Sessions (Sprint 2.6) ---
    @Query("SELECT * FROM focus_sessions ORDER BY endedAtMillis DESC")
    fun observeAllFocusSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY endedAtMillis DESC")
    suspend fun getAllFocusSessionsOnce(): List<FocusSessionEntity>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE status = 'COMPLETED'")
    suspend fun countCompletedFocusSessionsOnce(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFocusSessionIgnoreConflict(session: FocusSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFocusSessionsIgnore(sessions: List<FocusSessionEntity>)

    @Query("DELETE FROM focus_sessions WHERE id = :id")
    suspend fun deleteFocusSessionById(id: String)

    @Query("DELETE FROM focus_sessions")
    suspend fun clearFocusSessions()

    @Query("SELECT * FROM active_focus_session WHERE id = 'active_session' LIMIT 1")
    fun observeActiveFocusSession(): Flow<ActiveFocusSessionEntity?>

    @Query("SELECT * FROM active_focus_session WHERE id = 'active_session' LIMIT 1")
    suspend fun getActiveFocusSessionOnce(): ActiveFocusSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActiveFocusSession(session: ActiveFocusSessionEntity)

    @Query("DELETE FROM active_focus_session")
    suspend fun clearActiveFocusSession()

    @Transaction
    suspend fun finalizeFocusSessionTransaction(
        session: FocusSessionEntity,
        lifeGardenActivity: GardenActivityEntity?,
        computeLifeStage: (Int) -> String
    ): Boolean {
        val insertedRowId = insertFocusSessionIgnoreConflict(session)
        clearActiveFocusSession()
        if (insertedRowId == -1L) {
            return false // Duplicate save blocked atomically
        }
        // Strict rule: ONLY COMPLETED focus sessions contribute to LIFE GROWTH; NEVER touches Jannah Garden
        if (session.status == "COMPLETED" && lifeGardenActivity != null) {
            recordGardenPlantActivityTransaction(
                plantId = "life_plant_focus",
                gardenType = "LIFE",
                plantType = "FOCUS_LOTUS",
                category = "FOCUS",
                title = "মনোযোগ (ফোকাস) পদ্ম",
                relatedDhikrId = null,
                activity = lifeGardenActivity,
                computeStage = computeLifeStage
            )
        }
        return true
    }

    @Transaction
    suspend fun deleteFocusSessionAndSyncGardenTransaction(
        sessionId: String,
        computeLifeStage: (Int) -> String
    ) {
        deleteFocusSessionById(sessionId)
        deleteGardenActivityByDedupKey("LIFE:FOCUS:$sessionId")
        val remainingCompleted = countCompletedFocusSessionsOnce()
        val existingPlant = getGardenPlantById("life_plant_focus")
        if (existingPlant != null) {
            if (remainingCompleted <= 0) {
                deleteGardenPlantById("life_plant_focus")
            } else {
                upsertGardenPlant(
                    existingPlant.copy(
                        totalActionsCount = remainingCompleted,
                        growthStage = computeLifeStage(remainingCompleted),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    @Transaction
    suspend fun recordGardenPlantActivityTransaction(
        plantId: String,
        gardenType: String,
        plantType: String,
        category: String,
        title: String,
        relatedDhikrId: String?,
        activity: GardenActivityEntity,
        computeStage: (Int) -> String
    ): Boolean {
        val insertedRowId = insertGardenActivityIgnoreConflict(activity)
        if (insertedRowId == -1L) {
            return false // Duplicate activity blocked atomically
        }
        val now = System.currentTimeMillis()
        val existing = getGardenPlantById(plantId)
        val newTotal = (existing?.totalActionsCount ?: 0) + activity.activityCount
        val newStage = computeStage(newTotal)
        val updatedPlant = if (existing != null) {
            existing.copy(
                totalActionsCount = newTotal,
                growthStage = newStage,
                updatedAt = now,
                isActive = true
            )
        } else {
            GardenPlantEntity(
                id = plantId,
                gardenType = gardenType,
                plantType = plantType,
                category = category,
                title = title,
                relatedDhikrId = relatedDhikrId,
                totalActionsCount = newTotal,
                growthStage = newStage,
                createdAt = now,
                updatedAt = now,
                isActive = true
            )
        }
        upsertGardenPlant(updatedPlant)
        return true
    }

    @Transaction
    suspend fun clearAllUserDataAndSeedDefaultHabit(defaultHabit: HabitEntity, resetSettings: AppSettingsEntity) {
        clearDeeds()
        clearHabitLogs()
        clearHabits()
        clearTasks()
        clearGoals()
        clearRoutineLogs()
        clearRoutines()
        clearReviews()
        clearSavingsDeposits()
        clearSavingsGoals()
        clearPrayerRecords()
        clearSunnahRecords()
        clearQuranBookmarks()
        clearQuranHistory()
        clearQuranLastRead()
        clearQuranGoal()
        clearQuranDailyAyahProgress()
        clearAfterPrayerAmalLogs()
        clearDhikrs()
        clearTasbihSessions()
        clearMorningEveningAdhkarLogs()
        clearGardenActivities()
        clearGardenPlants()
        clearActiveFocusSession()
        clearFocusSessions()
        clearFavoriteDuas()
        clearRamadanDayLogs()
        clearAcademyProgress()
        upsertSettings(resetSettings)
        upsertHabit(defaultHabit)
    }

    @Transaction
    suspend fun replaceAllDataTransaction(
        settings: AppSettingsEntity,
        deeds: List<DeedEntity>,
        habits: List<HabitEntity>,
        habitLogs: List<HabitLogEntity>,
        goals: List<GoalEntity>,
        tasks: List<TaskEntity>,
        routines: List<RoutineEntity>,
        routineLogs: List<RoutineLogEntity>,
        reviews: List<ReviewEntity>,
        savingsGoals: List<SavingsGoalEntity>,
        savingsDeposits: List<SavingsDepositEntity>,
        prayerRecords: List<PrayerRecordEntity> = emptyList(),
        sunnahRecords: List<SunnahRecordEntity> = emptyList(),
        quranBookmarks: List<QuranBookmarkEntity> = emptyList(),
        quranHistory: List<QuranHistoryEntity> = emptyList(),
        quranLastRead: QuranLastReadEntity? = null,
        quranGoal: QuranGoalEntity? = null,
        afterPrayerAmalLogs: List<AfterPrayerAmalLogEntity> = emptyList(),
        dhikrs: List<DhikrEntity> = emptyList(),
        tasbihSessions: List<TasbihSessionEntity> = emptyList(),
        morningEveningAdhkarLogs: List<MorningEveningAdhkarLogEntity> = emptyList(),
        gardenPlants: List<GardenPlantEntity> = emptyList(),
        gardenActivities: List<GardenActivityEntity> = emptyList(),
        focusSessions: List<FocusSessionEntity> = emptyList(),
        quranDailyAyahProgress: List<QuranDailyAyahProgressEntity> = emptyList(),
        favoriteDuas: List<FavoriteDuaEntity> = emptyList(),
        ramadanDayLogs: List<RamadanDayLogEntity> = emptyList(),
        academyProgress: List<AcademyProgressEntity> = emptyList()
    ) {
        clearDeeds()
        clearHabitLogs()
        clearHabits()
        clearTasks()
        clearGoals()
        clearRoutineLogs()
        clearRoutines()
        clearReviews()
        clearSavingsDeposits()
        clearSavingsGoals()
        clearPrayerRecords()
        clearSunnahRecords()
        clearQuranBookmarks()
        clearQuranHistory()
        clearQuranLastRead()
        clearQuranGoal()
        clearQuranDailyAyahProgress()
        clearAfterPrayerAmalLogs()
        clearDhikrs()
        clearTasbihSessions()
        clearMorningEveningAdhkarLogs()
        clearGardenActivities()
        clearGardenPlants()
        clearActiveFocusSession()
        clearFocusSessions()
        clearFavoriteDuas()
        clearRamadanDayLogs()
        clearAcademyProgress()

        upsertSettings(settings)
        insertDeeds(deeds)
        insertHabits(habits)
        insertHabitLogs(habitLogs)
        insertGoals(goals)
        insertTasks(tasks)
        insertRoutines(routines)
        insertRoutineLogs(routineLogs)
        insertReviews(reviews)
        insertSavingsGoals(savingsGoals)
        insertSavingsDeposits(savingsDeposits)
        insertPrayerRecords(prayerRecords)
        insertSunnahRecords(sunnahRecords)
        insertQuranBookmarks(quranBookmarks)
        insertQuranHistories(quranHistory)
        if (quranLastRead != null) {
            upsertQuranLastRead(quranLastRead)
        }
        if (quranGoal != null) {
            upsertQuranGoal(quranGoal)
        }
        insertQuranDailyAyahProgressListIgnore(
            quranDailyAyahProgress.distinctBy { "${it.dateKey}_${it.surahNumber}_${it.ayahNumber}_${it.progressType}" }
        )
        insertAmalLogs(afterPrayerAmalLogs)
        insertDhikrs(dhikrs)
        insertTasbihSessions(tasbihSessions)
        insertMorningEveningAdhkarLogs(morningEveningAdhkarLogs)
        insertGardenPlants(gardenPlants.distinctBy { it.id })
        insertGardenActivitiesIgnore(gardenActivities.distinctBy { it.dedupKey })
        insertFocusSessionsIgnore(focusSessions.distinctBy { it.dedupKey })
        insertFavoriteDuas(favoriteDuas.distinctBy { it.duaId })
        insertRamadanDayLogs(ramadanDayLogs.distinctBy { it.dateKey })
        insertAcademyProgressList(academyProgress.distinctBy { it.lessonId })
    }
}
