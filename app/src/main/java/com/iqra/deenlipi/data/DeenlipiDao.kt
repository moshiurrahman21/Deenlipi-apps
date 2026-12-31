package com.iqra.deenlipi.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DeenlipiDao {

    // --- Settings ---
    @Query("SELECT * FROM app_settings WHERE id = 'default_settings' LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 'default_settings' LIMIT 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    // --- Sync Queue ---
    @Query("SELECT * FROM sync_queue WHERE status = 'PENDING' ORDER BY createdAt ASC LIMIT :limit")
    fun getPendingSyncItems(limit: Int): Flow<List<SyncQueueEntity>>

    @Query("UPDATE sync_queue SET status = :status, retryCount = :retryCount WHERE id = :id")
    suspend fun updateSyncQueueStatus(id: String, status: String, retryCount: Int)

    @Query("DELETE FROM sync_queue WHERE id = :id")
    suspend fun deleteSyncQueueItem(id: String)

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

    // --- Barakah Financial Ledger, Qarz-e-Hasana & Purification ---
    @Query("SELECT * FROM barakah_transactions ORDER BY dateKey DESC, createdAt DESC")
    fun observeAllBarakahTransactions(): Flow<List<BarakahTransactionEntity>>

    @Query("SELECT * FROM barakah_transactions ORDER BY dateKey DESC, createdAt DESC")
    suspend fun getAllBarakahTransactionsOnce(): List<BarakahTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBarakahTransaction(tx: BarakahTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBarakahTransactions(list: List<BarakahTransactionEntity>)

    @Query("DELETE FROM barakah_transactions WHERE id = :id")
    suspend fun deleteBarakahTransaction(id: String)

    @Query("DELETE FROM barakah_transactions")
    suspend fun clearBarakahTransactions()

    @Query("SELECT * FROM qarz_hasana_entries ORDER BY settled ASC, createdAt DESC")
    fun observeAllQarzHasana(): Flow<List<QarzHasanaEntity>>

    @Query("SELECT * FROM qarz_hasana_entries ORDER BY settled ASC, createdAt DESC")
    suspend fun getAllQarzHasanaOnce(): List<QarzHasanaEntity>

    @Query("SELECT * FROM qarz_hasana_entries WHERE id = :id LIMIT 1")
    suspend fun getQarzHasanaById(id: String): QarzHasanaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQarzHasana(entry: QarzHasanaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQarzHasanaEntries(list: List<QarzHasanaEntity>)

    @Query("DELETE FROM qarz_hasana_entries WHERE id = :id")
    suspend fun deleteQarzHasana(id: String)

    @Query("DELETE FROM qarz_hasana_entries")
    suspend fun clearQarzHasana()

    @Query("SELECT * FROM interest_purifications ORDER BY cleared ASC, createdAt DESC")
    fun observeAllInterestPurifications(): Flow<List<InterestPurificationEntity>>

    @Query("SELECT * FROM interest_purifications ORDER BY cleared ASC, createdAt DESC")
    suspend fun getAllInterestPurificationsOnce(): List<InterestPurificationEntity>

    @Query("SELECT * FROM interest_purifications WHERE id = :id LIMIT 1")
    suspend fun getInterestPurificationById(id: String): InterestPurificationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInterestPurification(item: InterestPurificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInterestPurifications(list: List<InterestPurificationEntity>)

    @Query("DELETE FROM interest_purifications WHERE id = :id")
    suspend fun deleteInterestPurification(id: String)

    @Query("DELETE FROM interest_purifications")
    suspend fun clearInterestPurifications()

    // --- Dawah Outreach CRM & Rijalul Fajr Hub (Schema v20) ---
    @Query("SELECT * FROM dawah_campaigns ORDER BY isActive DESC, createdAt DESC")
    fun observeAllDawahCampaigns(): Flow<List<DawahCampaignEntity>>

    @Query("SELECT * FROM dawah_campaigns ORDER BY isActive DESC, createdAt DESC")
    suspend fun getAllDawahCampaignsOnce(): List<DawahCampaignEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDawahCampaign(campaign: DawahCampaignEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDawahCampaigns(list: List<DawahCampaignEntity>)

    @Query("DELETE FROM dawah_campaigns WHERE id = :id")
    suspend fun deleteDawahCampaign(id: String)

    @Query("DELETE FROM dawah_campaigns")
    suspend fun clearDawahCampaigns()

    @Query("SELECT * FROM rijalul_fajr_children ORDER BY isActive DESC, createdAt DESC")
    fun observeAllRijalulFajrChildren(): Flow<List<RijalulFajrChildEntity>>

    @Query("SELECT * FROM rijalul_fajr_children ORDER BY isActive DESC, createdAt DESC")
    suspend fun getAllRijalulFajrChildrenOnce(): List<RijalulFajrChildEntity>

    @Query("SELECT * FROM rijalul_fajr_children WHERE campaignId = :campaignId ORDER BY isActive DESC, createdAt DESC")
    suspend fun getChildrenForCampaignOnce(campaignId: String): List<RijalulFajrChildEntity>

    @Query("SELECT * FROM rijalul_fajr_children WHERE id = :id LIMIT 1")
    suspend fun getRijalulFajrChildById(id: String): RijalulFajrChildEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRijalulFajrChild(child: RijalulFajrChildEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRijalulFajrChildren(list: List<RijalulFajrChildEntity>)

    @Query("DELETE FROM rijalul_fajr_children WHERE id = :id")
    suspend fun deleteRijalulFajrChild(id: String)

    @Query("DELETE FROM rijalul_fajr_attendance WHERE childId = :childId")
    suspend fun deleteAttendanceForChild(childId: String)

    @Query("DELETE FROM rijalul_fajr_children")
    suspend fun clearRijalulFajrChildren()

    @Query("SELECT * FROM rijalul_fajr_attendance ORDER BY dateKey DESC, updatedAt DESC")
    fun observeAllRijalulFajrAttendances(): Flow<List<RijalulFajrAttendanceEntity>>

    @Query("SELECT * FROM rijalul_fajr_attendance ORDER BY dateKey DESC, updatedAt DESC")
    suspend fun getAllRijalulFajrAttendancesOnce(): List<RijalulFajrAttendanceEntity>

    @Query("SELECT * FROM rijalul_fajr_attendance WHERE childId = :childId AND dateKey = :dateKey LIMIT 1")
    suspend fun getChildAttendanceForDate(childId: String, dateKey: String): RijalulFajrAttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRijalulFajrAttendance(record: RijalulFajrAttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRijalulFajrAttendances(list: List<RijalulFajrAttendanceEntity>)

    @Query("DELETE FROM rijalul_fajr_attendance WHERE childId = :childId AND dateKey = :dateKey")
    suspend fun deleteChildAttendanceForDate(childId: String, dateKey: String)

    @Query("DELETE FROM rijalul_fajr_attendance")
    suspend fun clearRijalulFajrAttendances()

    @Query("SELECT * FROM dawah_contacts ORDER BY updatedAt DESC")
    fun observeAllDawahContacts(): Flow<List<DawahContactEntity>>

    @Query("SELECT * FROM dawah_contacts ORDER BY updatedAt DESC")
    suspend fun getAllDawahContactsOnce(): List<DawahContactEntity>

    @Query("SELECT * FROM dawah_contacts WHERE id = :id LIMIT 1")
    suspend fun getDawahContactById(id: String): DawahContactEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDawahContact(contact: DawahContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDawahContacts(list: List<DawahContactEntity>)

    @Query("DELETE FROM dawah_contacts WHERE id = :id")
    suspend fun deleteDawahContact(id: String)

    @Query("DELETE FROM dawah_contacts")
    suspend fun clearDawahContacts()

    @Query("SELECT * FROM dawah_daily_checklists ORDER BY dateKey DESC")
    fun observeAllDawahChecklists(): Flow<List<DawahDailyChecklistEntity>>

    @Query("SELECT * FROM dawah_daily_checklists ORDER BY dateKey DESC")
    suspend fun getAllDawahChecklistsOnce(): List<DawahDailyChecklistEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDawahChecklist(item: DawahDailyChecklistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDawahChecklists(list: List<DawahDailyChecklistEntity>)

    @Query("DELETE FROM dawah_daily_checklists WHERE campaignId = :campaignId AND dateKey = :dateKey AND itemId = :itemId")
    suspend fun deleteDawahChecklistItem(campaignId: String, dateKey: String, itemId: String)

    @Query("DELETE FROM dawah_daily_checklists")
    suspend fun clearDawahChecklists()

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

    @Query("UPDATE dhikrs SET currentCount = :count, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateDhikrCountOnly(id: String, count: Int, updatedAt: Long)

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
        session: FocusSessionEntity
    ): Boolean {
        val insertedRowId = insertFocusSessionIgnoreConflict(session)
        clearActiveFocusSession()
        return insertedRowId != -1L
    }

    // --- Mosque Settings & Community Hub ---
    @Query("SELECT * FROM mosque_settings WHERE id = 'default' LIMIT 1")
    fun observeMosqueSettings(): Flow<MosqueSettingsEntity?>

    @Query("SELECT * FROM mosque_settings WHERE id = 'default' LIMIT 1")
    suspend fun getMosqueSettingsOnce(): MosqueSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMosqueSettings(settings: MosqueSettingsEntity)

    @Query("DELETE FROM mosque_settings")
    suspend fun clearMosqueSettings()

    // --- Local Attendance ---
    @Query("SELECT * FROM local_attendance ORDER BY dateKey DESC, updatedAt DESC")
    fun observeAllLocalAttendance(): Flow<List<LocalAttendanceEntity>>

    @Query("SELECT * FROM local_attendance WHERE dateKey = :dateKey ORDER BY updatedAt DESC")
    fun observeLocalAttendanceForDate(dateKey: String): Flow<List<LocalAttendanceEntity>>

    @Query("SELECT * FROM local_attendance")
    suspend fun getAllLocalAttendanceOnce(): List<LocalAttendanceEntity>

    @Query("SELECT * FROM local_attendance WHERE dateKey = :dateKey")
    suspend fun getLocalAttendanceForDateOnce(dateKey: String): List<LocalAttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocalAttendance(attendance: LocalAttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocalAttendances(attendances: List<LocalAttendanceEntity>)

    @Query("DELETE FROM local_attendance WHERE id = :id")
    suspend fun deleteLocalAttendance(id: String)

    @Query("DELETE FROM local_attendance")
    suspend fun clearLocalAttendance()

    // --- Sync Queue ---
    @Query("SELECT * FROM sync_queue WHERE status = 'PENDING' ORDER BY createdAt ASC")
    fun observePendingSyncQueue(): Flow<List<SyncQueueEntity>>

    @Query("SELECT * FROM sync_queue ORDER BY createdAt ASC")
    suspend fun getAllSyncQueueOnce(): List<SyncQueueEntity>

    @Query("SELECT * FROM sync_queue WHERE status = 'PENDING' ORDER BY createdAt ASC")
    suspend fun getPendingSyncQueueOnce(): List<SyncQueueEntity>

    @Query("SELECT * FROM sync_queue WHERE status = 'PENDING' ORDER BY createdAt ASC LIMIT :limit")
    suspend fun getPendingSyncQueueOnce(limit: Int): List<SyncQueueEntity>

    @Query("UPDATE sync_queue SET status = :status, retryCount = :retryCount, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateSyncQueueStatus(id: String, status: String, retryCount: Int, updatedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncQueue(item: SyncQueueEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncQueueList(items: List<SyncQueueEntity>)

    @Query("DELETE FROM sync_queue WHERE id = :id")
    suspend fun deleteSyncQueue(id: String)

    @Query("DELETE FROM sync_queue")
    suspend fun clearSyncQueue()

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
        clearActiveFocusSession()
        clearFocusSessions()
        clearFavoriteDuas()
        clearRamadanDayLogs()
        clearAcademyProgress()
        clearBarakahTransactions()
        clearQarzHasana()
        clearInterestPurifications()
        clearDawahChecklists()
        clearDawahContacts()
        clearRijalulFajrAttendances()
        clearRijalulFajrChildren()
        clearDawahCampaigns()
        clearMosqueSettings()
        clearLocalAttendance()
        clearSyncQueue()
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
        focusSessions: List<FocusSessionEntity> = emptyList(),
        quranDailyAyahProgress: List<QuranDailyAyahProgressEntity> = emptyList(),
        favoriteDuas: List<FavoriteDuaEntity> = emptyList(),
        ramadanDayLogs: List<RamadanDayLogEntity> = emptyList(),
        academyProgress: List<AcademyProgressEntity> = emptyList(),
        barakahTransactions: List<BarakahTransactionEntity> = emptyList(),
        qarzHasanaEntries: List<QarzHasanaEntity> = emptyList(),
        interestPurifications: List<InterestPurificationEntity> = emptyList(),
        dawahCampaigns: List<DawahCampaignEntity> = emptyList(),
        rijalulFajrChildren: List<RijalulFajrChildEntity> = emptyList(),
        rijalulFajrAttendances: List<RijalulFajrAttendanceEntity> = emptyList(),
        dawahContacts: List<DawahContactEntity> = emptyList(),
        dawahChecklists: List<DawahDailyChecklistEntity> = emptyList(),
        mosqueSettings: MosqueSettingsEntity? = null,
        localAttendance: List<LocalAttendanceEntity> = emptyList(),
        syncQueue: List<SyncQueueEntity> = emptyList()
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
        clearActiveFocusSession()
        clearFocusSessions()
        clearFavoriteDuas()
        clearRamadanDayLogs()
        clearAcademyProgress()
        clearBarakahTransactions()
        clearQarzHasana()
        clearInterestPurifications()
        clearDawahChecklists()
        clearDawahContacts()
        clearRijalulFajrAttendances()
        clearRijalulFajrChildren()
        clearDawahCampaigns()
        clearMosqueSettings()
        clearLocalAttendance()
        clearSyncQueue()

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
        insertFocusSessionsIgnore(focusSessions.distinctBy { it.dedupKey })
        insertFavoriteDuas(favoriteDuas.distinctBy { it.duaId })
        insertRamadanDayLogs(ramadanDayLogs.distinctBy { it.dateKey })
        insertAcademyProgressList(academyProgress.distinctBy { it.lessonId })
        insertBarakahTransactions(barakahTransactions.distinctBy { it.id })
        insertQarzHasanaEntries(qarzHasanaEntries.distinctBy { it.id })
        insertInterestPurifications(interestPurifications.distinctBy { it.id })
        insertDawahCampaigns(dawahCampaigns.distinctBy { it.id })
        insertRijalulFajrChildren(rijalulFajrChildren.distinctBy { it.id })
        insertRijalulFajrAttendances(rijalulFajrAttendances.distinctBy { "${it.childId}_${it.dateKey}" })
        insertDawahContacts(dawahContacts.distinctBy { it.id })
        insertDawahChecklists(dawahChecklists.distinctBy { "${it.campaignId}_${it.dateKey}_${it.itemId}" })
        if (mosqueSettings != null) {
            upsertMosqueSettings(mosqueSettings)
        }
        insertLocalAttendances(localAttendance.distinctBy { it.id })
        insertSyncQueueList(syncQueue.distinctBy { it.id })
    }

    // --- Surgical Sample Data Deletion (Never touches user's real records) ---
    @Query("DELETE FROM deeds WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoDeeds()

    @Query("DELETE FROM habit_logs WHERE substr(id, 1, 5) = 'demo_' OR substr(habitId, 1, 5) = 'demo_'")
    suspend fun deleteDemoHabitLogs()

    @Query("DELETE FROM habits WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoHabits()

    @Query("UPDATE tasks SET goalId = NULL WHERE substr(goalId, 1, 5) = 'demo_' AND substr(id, 1, 5) != 'demo_'")
    suspend fun unlinkUserTasksFromDemoGoals()

    @Query("DELETE FROM tasks WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoTasks()

    @Query("DELETE FROM goals WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoGoals()

    @Query("DELETE FROM routine_logs WHERE substr(id, 1, 5) = 'demo_' OR substr(routineId, 1, 5) = 'demo_'")
    suspend fun deleteDemoRoutineLogs()

    @Query("DELETE FROM routines WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoRoutines()

    @Query("DELETE FROM reviews WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoReviews()

    @Query("DELETE FROM savings_deposits WHERE substr(id, 1, 5) = 'demo_' OR substr(savingsGoalId, 1, 5) = 'demo_'")
    suspend fun deleteDemoSavingsDeposits()

    @Query("DELETE FROM savings_goals WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoSavingsGoals()

    @Query("DELETE FROM prayer_records WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoPrayerRecords()

    @Query("DELETE FROM sunnah_records WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoSunnahRecords()

    @Query("DELETE FROM after_prayer_amal_logs WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoAfterPrayerAmalLogs()

    @Query("DELETE FROM morning_evening_adhkar_logs WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoMorningEveningAdhkarLogs()

    @Query("DELETE FROM tasbih_sessions WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoTasbihSessions()

    @Query("DELETE FROM focus_sessions WHERE substr(id, 1, 5) = 'demo_' OR substr(dedupKey, 1, 5) = 'demo_'")
    suspend fun deleteDemoFocusSessions()

    @Query("DELETE FROM quran_bookmarks WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoQuranBookmarks()

    @Query("DELETE FROM quran_history WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoQuranHistory()

    @Query("DELETE FROM quran_daily_ayah_progress WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoQuranDailyAyahProgress()

    @Query("DELETE FROM barakah_transactions WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoBarakahTransactions()

    @Query("DELETE FROM qarz_hasana_entries WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoQarzHasana()

    @Query("DELETE FROM interest_purifications WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoInterestPurifications()

    @Query("DELETE FROM rijalul_fajr_attendance WHERE substr(id, 1, 5) = 'demo_' OR substr(childId, 1, 5) = 'demo_'")
    suspend fun deleteDemoRijalulFajrAttendances()

    @Query("DELETE FROM rijalul_fajr_children WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoRijalulFajrChildren()

    @Query("DELETE FROM dawah_contacts WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoDawahContacts()

    @Query("DELETE FROM dawah_daily_checklists WHERE substr(id, 1, 5) = 'demo_'")
    suspend fun deleteDemoDawahChecklists()

    @Query("DELETE FROM ramadan_day_logs WHERE dateKey = :dateKey")
    suspend fun deleteRamadanDayLog(dateKey: String)

    @Query("DELETE FROM ramadan_day_logs WHERE substr(note, 1, 7) = '[নমুনা]'")
    suspend fun deleteDemoMarkedRamadanLogs()

    @Query("DELETE FROM academy_progress WHERE lessonId = :lessonId")
    suspend fun deleteAcademyProgressByLessonId(lessonId: String)

    @Transaction
    suspend fun clearAllSampleDataTransaction(
        trackedFavoriteDuaIds: List<String>,
        trackedAcademyLessonIds: List<String>,
        trackedRamadanDates: List<String>,
        clearSampleQuranLastRead: Boolean
    ) {
        deleteDemoDeeds()
        deleteDemoHabitLogs()
        deleteDemoHabits()
        unlinkUserTasksFromDemoGoals()
        deleteDemoTasks()
        deleteDemoGoals()
        deleteDemoRoutineLogs()
        deleteDemoRoutines()
        deleteDemoReviews()
        deleteDemoSavingsDeposits()
        deleteDemoSavingsGoals()
        deleteDemoPrayerRecords()
        deleteDemoSunnahRecords()
        deleteDemoAfterPrayerAmalLogs()
        deleteDemoMorningEveningAdhkarLogs()
        deleteDemoTasbihSessions()
        deleteDemoFocusSessions()
        deleteDemoQuranBookmarks()
        deleteDemoQuranHistory()
        deleteDemoQuranDailyAyahProgress()
        deleteDemoBarakahTransactions()
        deleteDemoQarzHasana()
        deleteDemoInterestPurifications()
        deleteDemoRijalulFajrAttendances()
        deleteDemoRijalulFajrChildren()
        deleteDemoDawahContacts()
        deleteDemoDawahChecklists()
        deleteDemoMarkedRamadanLogs()
        trackedRamadanDates.forEach { deleteRamadanDayLog(it) }
        trackedAcademyLessonIds.forEach { deleteAcademyProgressByLessonId(it) }
        trackedFavoriteDuaIds.forEach { deleteFavoriteDua(it) }
        if (clearSampleQuranLastRead) {
            clearQuranLastRead()
        }
    }
}
