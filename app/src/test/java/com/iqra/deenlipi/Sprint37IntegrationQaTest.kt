package com.iqra.deenlipi

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Looper
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.session.MediaSessionService
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.data.AfterPrayerAmalLogEntity
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeedEntity
import com.iqra.deenlipi.data.DhikrEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.FavoriteDuaEntity
import com.iqra.deenlipi.data.FocusSessionEntity
import com.iqra.deenlipi.data.GoalEntity
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.HabitLogEntity
import com.iqra.deenlipi.data.MorningEveningAdhkarLogEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.QuranBookmarkEntity
import com.iqra.deenlipi.data.QuranDailyAyahProgressEntity
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.data.QuranHistoryEntity
import com.iqra.deenlipi.data.QuranLastReadEntity
import com.iqra.deenlipi.data.RamadanDayLogEntity
import com.iqra.deenlipi.data.ReviewEntity
import com.iqra.deenlipi.data.RoutineEntity
import com.iqra.deenlipi.data.RoutineLogEntity
import com.iqra.deenlipi.data.SavingsDepositEntity
import com.iqra.deenlipi.data.SavingsGoalEntity
import com.iqra.deenlipi.data.SunnahRecordEntity
import com.iqra.deenlipi.data.TasbihSessionEntity
import com.iqra.deenlipi.data.TaskEntity
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.AudioContentType
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.BalanceScaleStatus
import com.iqra.deenlipi.services.DailyPrayerSchedule
import com.iqra.deenlipi.services.DeenlipiAudioController
import com.iqra.deenlipi.services.DeenlipiMediaPlaybackService
import com.iqra.deenlipi.services.GamificationService
import com.iqra.deenlipi.services.JourneyHeartStatus
import com.iqra.deenlipi.services.PendingNudgeItem
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.ReflectionWellbeingService
import com.iqra.deenlipi.services.ReminderService
import com.iqra.deenlipi.services.ShareCardInput
import com.iqra.deenlipi.services.ShareCardType
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.screens.AmalScreen
import com.iqra.deenlipi.ui.screens.HomeScreen
import com.iqra.deenlipi.ui.screens.MiniAudioPlayerBar
import com.iqra.deenlipi.ui.screens.MyLifeScreen
import com.iqra.deenlipi.ui.screens.ProfileScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.android.controller.ServiceController
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-mdpi")
class Sprint37IntegrationQaTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private val dbName = "sprint37_full_v1_to_v14.db"

    private fun startAndBindPlaybackService(): ServiceController<DeenlipiMediaPlaybackService> {
        val controller = Robolectric.buildService(DeenlipiMediaPlaybackService::class.java).create()
        val service = controller.get()
        val binder = service.onBind(Intent(MediaSessionService.SERVICE_INTERFACE))
        Shadows.shadowOf(context as Application).setComponentNameAndServiceForBindService(
            ComponentName(context, DeenlipiMediaPlaybackService::class.java),
            binder
        )
        return controller
    }

    private fun cleanupService(controller: ServiceController<DeenlipiMediaPlaybackService>) {
        DeenlipiAudioController.stopPlayback(context, clearBookmark = true)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        controller.destroy()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(dbName)
        DeenlipiAudioController.setPersistCallback(null)
        DeenlipiMediaPlaybackService.setServiceRunningForTest(false)
        DeenlipiAudioController.stopPlayback(context, clearBookmark = true)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(dbName)
        DeenlipiAudioController.setPersistCallback(null)
        DeenlipiMediaPlaybackService.setServiceRunningForTest(false)
        DeenlipiAudioController.stopPlayback(context, clearBookmark = true)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun fullMigrationChain_v1ToV14_preservesAllLegacyTablesAndData() = runBlocking {
        // Seed real Room v1 database directly from 1.json DDL
        val legacyDb = SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(dbName), null)
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, `onboardingCompleted` INTEGER NOT NULL, `districtId` TEXT NOT NULL, `calculationMethod` TEXT NOT NULL, `asrMethod` TEXT NOT NULL, `fajrOffsetMin` INTEGER NOT NULL, `dhuhrOffsetMin` INTEGER NOT NULL, `asrOffsetMin` INTEGER NOT NULL, `maghribOffsetMin` INTEGER NOT NULL, `ishaOffsetMin` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderEveryMin` INTEGER NOT NULL, `systemNotifEnabled` INTEGER NOT NULL, `inAppOverlayEnabled` INTEGER NOT NULL, `quietStart` TEXT NOT NULL, `quietEnd` TEXT NOT NULL, `dailyReminderCap` INTEGER NOT NULL, `remindersSentTodayDate` TEXT NOT NULL, `remindersSentTodayCount` INTEGER NOT NULL, `dismissedBannerDate` TEXT NOT NULL, `shareIncludeName` INTEGER NOT NULL, `challengeTitle` TEXT NOT NULL, `challengeHabitId` TEXT NOT NULL, `challengeDays` INTEGER NOT NULL, `challengeStartDate` TEXT NOT NULL, `tasbihCount` INTEGER NOT NULL, `tasbihTarget` INTEGER NOT NULL, `tasbihPhrase` TEXT NOT NULL, `tasbihVibration` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `deeds` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `type` TEXT NOT NULL, `title` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_deeds_date_type` ON `deeds` (`date`, `type`)")
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `habits` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `dailyTarget` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, `archived` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `habit_logs` (`id` TEXT NOT NULL, `habitId` TEXT NOT NULL, `date` TEXT NOT NULL, `count` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_habit_logs_habitId_date` ON `habit_logs` (`habitId`, `date`)")
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `goals` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `deadline` TEXT NOT NULL, `manualProgress` INTEGER NOT NULL, `done` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tasks` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `deadline` TEXT NOT NULL, `priority` TEXT NOT NULL, `category` TEXT NOT NULL, `goalId` TEXT, `done` INTEGER NOT NULL, `doneAt` INTEGER, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_deadline` ON `tasks` (`deadline`)")
        legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_goalId` ON `tasks` (`goalId`)")
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `routines` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `startTime` TEXT NOT NULL, `endTime` TEXT NOT NULL, `daysOfWeek` TEXT NOT NULL, `reminderEnabled` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `routine_logs` (`id` TEXT NOT NULL, `routineId` TEXT NOT NULL, `date` TEXT NOT NULL, `completed` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_routine_logs_routineId_date` ON `routine_logs` (`routineId`, `date`)")
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `reviews` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `goodDone` TEXT NOT NULL, `toCorrect` TEXT NOT NULL, `timeUsedProperly` TEXT NOT NULL, `importantTasksFinished` TEXT NOT NULL, `improveTomorrow` TEXT NOT NULL, `privateNote` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_reviews_date` ON `reviews` (`date`)")
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `savings_goals` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `targetAmount` REAL NOT NULL, `deadline` TEXT NOT NULL, `donated` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `savings_deposits` (`id` TEXT NOT NULL, `savingsGoalId` TEXT NOT NULL, `date` TEXT NOT NULL, `amount` REAL NOT NULL, `note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))
            """.trimIndent()
        )
        legacyDb.execSQL("CREATE INDEX IF NOT EXISTS `index_savings_deposits_savingsGoalId` ON `savings_deposits` (`savingsGoalId`)")

        legacyDb.execSQL(
            """
            INSERT INTO app_settings VALUES ('default_settings', 'উম্মে হাবিবা', 1, 'dhaka', 'KARACHI', 'HANAFI', 0, 0, 0, 0, 0, 1, 120, 1, 1, '22:00', '05:00', 4, '', 0, '', 1, '৩০ দিনের আমল', 'h_legacy', 30, '2026-11-01', 12, 33, 'সুবহানাল্লাহ', 1, 1000, 1000)
            """.trimIndent()
        )
        legacyDb.execSQL("INSERT INTO deeds VALUES ('d_v1', '2026-11-10', 'GOOD', 'মায়ের সেবা', 1000, 1000)")
        legacyDb.execSQL("INSERT INTO habits VALUES ('h_v1', 'সকাল-সন্ধ্যার দোয়া', 2, 0, 0, 1000, 1000)")
        legacyDb.execSQL("INSERT INTO habit_logs VALUES ('hl_v1', 'h_v1', '2026-11-10', 2, 1000, 1000)")
        legacyDb.execSQL("INSERT INTO goals VALUES ('g_v1', 'সীরাতে রাসূল (সা.) শেষ করা', 'DEEN', '2026-12-30', 40, 0, 1000, 1000)")
        legacyDb.execSQL("INSERT INTO tasks VALUES ('t_v1', 'প্রথম অধ্যায় পড়া', '2026-11-12', 'MUST_DO', 'DEEN', 'g_v1', 0, NULL, 1000, 1000)")
        legacyDb.execSQL("INSERT INTO routines VALUES ('rt_v1', 'ফজরের পর তিলাওয়াত', '05:30', '06:00', '[1,2,3,4,5,6,7]', 1, 1000, 1000)")
        legacyDb.execSQL("INSERT INTO routine_logs VALUES ('rl_v1', 'rt_v1', '2026-11-10', 1, 1000, 1000)")
        legacyDb.execSQL("INSERT INTO reviews VALUES ('rev_v1', '2026-11-10', 'সময়মতো নামাজ', 'মোবাইল কম দেখা', 'হ্যাঁ', 'হ্যাঁ', 'ফজরের পর স্ক্রিন না দেখা', 'গোপন ব্যক্তিগত নোট', 1000, 1000)")
        legacyDb.execSQL("INSERT INTO savings_goals VALUES ('sg_v1', 'মসজিদে দান', 5000.0, '2026-12-31', 0, 1000, 1000)")
        legacyDb.execSQL("INSERT INTO savings_deposits VALUES ('sd_v1', 'sg_v1', '2026-11-10', 500.0, 'শুক্রবার সঞ্চয়', 1000, 1000)")
        legacyDb.version = 1
        legacyDb.close()

        val dbV14 = Room.databaseBuilder(context, DeenlipiDatabase::class.java, dbName)
            .addMigrations(*DeenlipiDatabase.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = dbV14.dao()
            val settings = dao.getSettingsOnce()!!
            assertEquals("উম্মে হাবিবা", settings.userName)
            assertEquals(false, settings.darkThemeEnabled)
            assertEquals(false, settings.ramadanModeEnabled)
            assertEquals(1, dao.getAllDeedsOnce().size)
            assertEquals("মায়ের সেবা", dao.getAllDeedsOnce().first().title)
            assertEquals("সকাল-সন্ধ্যার দোয়া", dao.getAllHabitsOnce().first().title)
            assertEquals(2, dao.getAllHabitLogsOnce().first().count)
            assertEquals("সীরাতে রাসূল (সা.) শেষ করা", dao.getAllGoalsOnce().first().title)
            assertEquals("প্রথম অধ্যায় পড়া", dao.getAllTasksOnce().first().title)
            assertEquals("ফজরের পর তিলাওয়াত", dao.getAllRoutinesOnce().first().title)
            assertTrue(dao.getAllRoutineLogsOnce().first().completed)
            val review = dao.getAllReviewsOnce().first()
            assertEquals("গোপন ব্যক্তিগত নোট", review.privateNote)
            assertEquals(0, review.moodLevel)
            assertEquals("", review.gratitudeNote)
            assertEquals(500.0, dao.getAllSavingsDepositsOnce().first().amount, 0.01)
            assertTrue(dao.getAllFavoriteDuasOnce().isEmpty())
            assertTrue(dao.getAllRamadanDayLogsOnce().isEmpty())
        } finally {
            dbV14.close()
        }
    }

    @Test
    fun fullAppBackupRestore_v14RoundTripAndPrivacy_preservesEveryModuleAndRejectsTamperedData() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.dao()
            val repo = DeenlipiRepository(dao)

            dao.upsertSettings(
                AppSettingsEntity(
                    userName = "আবদুল্লাহ",
                    onboardingCompleted = true,
                    darkThemeEnabled = true,
                    ramadanModeEnabled = true,
                    ramadanHijriDayOffset = -1,
                    wellbeingEnabled = true,
                    wellbeingDailyLimitMinutes = 150,
                    wellbeingLastLimitNotifiedDate = "2026-11-12",
                    wellbeingBannerDismissedDate = "2026-11-12",
                    lastAudioType = AudioContentType.QURAN_SURAH.id,
                    lastAudioTrackId = "quran_alafasy_36",
                    lastAudioReciterId = "alafasy",
                    lastAudioSurahNumber = 36,
                    lastAudioPositionMs = 42_000L
                )
            )
            dao.upsertDeed(DeedEntity(id = "d1", date = "2026-11-12", type = "GOOD", title = "সদকা"))
            dao.upsertHabit(HabitEntity(id = "h1", title = "কুরআন তিলাওয়াত", dailyTarget = 1, sourceDuaId = "dua_salam"))
            dao.upsertHabitLog(HabitLogEntity(id = "hl1", habitId = "h1", date = "2026-11-12", count = 1))
            dao.upsertGoal(GoalEntity(id = "g1", title = "রমজান প্রস্তুতি", category = "DEEN", deadline = "2026-12-30", manualProgress = 50))
            dao.upsertTask(TaskEntity(id = "t1", title = "সূচি তৈরি", deadline = "2026-11-12", priority = "MUST_DO", category = "DEEN", goalId = "g1"))
            dao.upsertRoutine(RoutineEntity(id = "r1", title = "তাহাজ্জুদ", startTime = "04:00", endTime = "04:30", daysOfWeek = "[1,2,3]"))
            dao.upsertRoutineLog(RoutineLogEntity(id = "rl1", routineId = "r1", date = "2026-11-12", completed = true))
            repo.saveReview(
                id = "rev1",
                date = "2026-11-12",
                goodDone = "জামাতে ফজর",
                toCorrect = "অপ্রয়োজনীয় স্ক্রল",
                timeUsedProperly = "হ্যাঁ",
                importantTasksFinished = "হ্যাঁ",
                improveTomorrow = "দৈনিক ৩০ মিনিট পড়া",
                privateNote = "অত্যন্ত ব্যক্তিগত চিন্তা",
                moodLevel = 5,
                gratitudeNote = "আলহামদুলিল্লাহ, সুস্থতা"
            )
            dao.upsertSavingsGoal(SavingsGoalEntity(id = "sg1", title = "এতিম তহবিল", targetAmount = 1000.0, deadline = "2026-12-31"))
            dao.upsertSavingsDeposit(SavingsDepositEntity(id = "sd1", savingsGoalId = "sg1", date = "2026-11-12", amount = 250.0, note = "প্রথম কিস্তি"))
            dao.upsertPrayerRecord(PrayerRecordEntity(id = "pr1", date = "2026-11-12", prayerKey = "fajr", status = "COMPLETED", isJamaat = true))
            dao.upsertSunnahRecord(SunnahRecordEntity(id = "sr1", date = "2026-11-12", sunnahKey = "fajr_sunnah", completed = true))
            dao.insertAmalLogs(listOf(AfterPrayerAmalLogEntity(id = "ap1", date = "2026-11-12", prayerKey = "fajr", amalId = "ayat_al_kursi")))
            dao.upsertDhikr(DhikrEntity(id = "dh1", nameBn = "সুবহানাল্লাহ", targetCount = 33, currentCount = 15))
            dao.upsertTasbihSession(TasbihSessionEntity(id = "ts1", dhikrId = "dh1", dhikrNameBn = "সুবহানাল্লাহ", date = "2026-11-12", count = 33, target = 33))
            dao.upsertMorningEveningAdhkarLog(MorningEveningAdhkarLogEntity(id = "ad1", date = "2026-11-12", period = "MORNING", adhkarId = "morning_1"))
            dao.upsertQuranBookmark(QuranBookmarkEntity(id = "qb1", surahNumber = 36, ayahNumber = 1, surahNameBn = "ইয়াসিন", note = "প্রিয়"))
            dao.insertQuranHistory(QuranHistoryEntity(id = "qh1", surahNumber = 36, ayahNumber = 1, surahNameBn = "ইয়াসিন"))
            dao.upsertQuranLastRead(QuranLastReadEntity(surahNumber = 36, ayahNumber = 1, surahNameBn = "ইয়াসিন", surahNameAr = "يس"))
            dao.upsertQuranGoal(QuranGoalEntity(dailyTargetAyahs = 20, khatamTargetDays = 30))
            dao.insertQuranDailyAyahProgressIgnore(
                QuranDailyAyahProgressEntity(id = "qdp1", dateKey = "2026-11-12", surahNumber = 36, ayahNumber = 1)
            )
            dao.insertFocusSessionIgnoreConflict(
                FocusSessionEntity(
                    id = "fs1", category = "QURAN", topicTitle = "তাফসির", plannedDurationMinutes = 25,
                    actualDurationSeconds = 1500, startedAtMillis = 1000L, endedAtMillis = 1501000L,
                    dateKey = "2026-11-12", status = "COMPLETED", dedupKey = "f_dedup_1"
                )
            )
            dao.upsertFavoriteDua(FavoriteDuaEntity(duaId = "dua_salam"))
            dao.upsertRamadanDayLog(RamadanDayLogEntity(dateKey = "2026-03-01", ramadanDayNumber = 1, fastingCompleted = true, taraweehRakat = 20, quranJuzCompleted = 2))

            val exportedJson = BackupRestoreService.exportBackupJson(dao)
            assertTrue(
                exportedJson.contains("\"schemaVersion\": ${AppConfig.BACKUP_SCHEMA_VERSION}") ||
                exportedJson.contains("\"schemaVersion\":${AppConfig.BACKUP_SCHEMA_VERSION}")
            )

            // Tampered / malformed payloads must be rejected safely
            assertTrue(BackupRestoreService.validateAndPreviewBackup("").isFailure)
            assertTrue(BackupRestoreService.validateAndPreviewBackup("{not_json").isFailure)
            val tamperedVersionJson = exportedJson
                .replace("\"schemaVersion\": ${AppConfig.BACKUP_SCHEMA_VERSION}", "\"schemaVersion\": 999")
                .replace("\"schemaVersion\":${AppConfig.BACKUP_SCHEMA_VERSION}", "\"schemaVersion\":999")
            assertTrue(BackupRestoreService.validateAndPreviewBackup(tamperedVersionJson).isFailure)
            assertTrue(
                BackupRestoreService.validateAndPreviewBackup(
                    exportedJson.replace("\"moodLevel\": 5", "\"moodLevel\": 9")
                ).isFailure
            )
            assertTrue(
                BackupRestoreService.validateAndPreviewBackup(
                    exportedJson.replace("\"ramadanHijriDayOffset\": -1", "\"ramadanHijriDayOffset\": 7")
                ).isFailure
            )

            val preview = BackupRestoreService.validateAndPreviewBackup(exportedJson).getOrThrow()
            // Device-local alert suppression dates are scrubbed before export/restore
            assertEquals("", preview.payload.settings.wellbeingBannerDismissedDate)
            assertEquals("", preview.payload.settings.wellbeingLastLimitNotifiedDate)

            repo.resetToFreshStart()
            assertTrue(dao.getAllRamadanDayLogsOnce().isEmpty())

            BackupRestoreService.applyRestore(dao, preview.payload)

            val restoredSettings = dao.getSettingsOnce()!!
            assertEquals("আবদুল্লাহ", restoredSettings.userName)
            assertEquals(true, restoredSettings.darkThemeEnabled)
            assertEquals(-1, restoredSettings.ramadanHijriDayOffset)
            assertEquals(36, restoredSettings.lastAudioSurahNumber)
            assertEquals(1, dao.getAllDeedsOnce().size)
            assertEquals(1, dao.getAllPrayerRecordsOnce().size)
            assertEquals(1, dao.getAllSunnahRecordsOnce().size)
            assertEquals(1, dao.getAllAmalLogsOnce().size)
            assertEquals(1, dao.getAllQuranBookmarksOnce().size)
            assertEquals(1, dao.getAllFavoriteDuasOnce().size)
            assertEquals(1, dao.getAllRamadanDayLogsOnce().size)
            assertEquals(20, dao.getAllRamadanDayLogsOnce().first().taraweehRakat)
            assertEquals(5, dao.getAllReviewsOnce().first().moodLevel)
            assertEquals("আলহামদুলিল্লাহ, সুস্থতা", dao.getAllReviewsOnce().first().gratitudeNote)
            assertEquals("অত্যন্ত ব্যক্তিগত চিন্তা", dao.getAllReviewsOnce().first().privateNote)

            // Privacy isolation check: share card never contains privateNote or gratitudeNote
            val shareCard = ShareCardInput(
                type = ShareCardType.STREAK,
                userName = restoredSettings.userName,
                includeName = true,
                currentStreak = 4,
                bestStreak = 7,
                completedDays30 = 12,
                dots30 = List(30) { it < 12 },
                challengeTitle = restoredSettings.challengeTitle,
                challengeCompletedDays = 12,
                challengeTotalDays = 30,
                weeklyHabitsCompleted = 5,
                weeklyTasksCompleted = 3,
                dateLabelBn = "১২ নভেম্বর"
            )
            assertFalse(shareCard.toString().contains("অত্যন্ত ব্যক্তিগত চিন্তা"))
            assertFalse(shareCard.toString().contains("আলহামদুলিল্লাহ, সুস্থতা"))
        } finally {
            db.close()
        }
    }

    @Test
    fun notificationDeepLinks_andPendingNudgeSubTabs_targetExactDestinations() {
        val taskNudge = ReminderService.findTopPendingItem(
            todayDate = "2026-11-12",
            tasks = listOf(TaskEntity(id = "t1", title = "গুরুত্বপূর্ণ কাজ", deadline = "2026-11-12", priority = "MUST_DO", category = "WORK")),
            routines = emptyList(),
            routineLogs = emptyList(),
            habits = listOf(HabitEntity(id = "h1", title = "তিলাওয়াত", dailyTarget = 1)),
            habitLogs = emptyList()
        )!!
        assertEquals(1, taskNudge.targetTabIndex)
        assertEquals(1, taskNudge.targetSubTabIndex) // জীবন > কাজ

        val habitNudge = ReminderService.findTopPendingItem(
            todayDate = "2026-11-12",
            tasks = emptyList(),
            routines = listOf(RoutineEntity(id = "r1", title = "সকাল রুটিন", startTime = "06:00", endTime = "06:30", daysOfWeek = "[]")),
            routineLogs = emptyList(),
            habits = listOf(HabitEntity(id = "h1", title = "তিলাওয়াত", dailyTarget = 1)),
            habitLogs = emptyList()
        )!!
        assertEquals(1, habitNudge.targetTabIndex)
        assertEquals(4, habitNudge.targetSubTabIndex) // জীবন > অভ্যাস

        val routineNudge = ReminderService.findTopPendingItem(
            todayDate = "2026-11-12",
            tasks = emptyList(),
            routines = listOf(RoutineEntity(id = "r1", title = "সকাল রুটিন", startTime = "06:00", endTime = "06:30", daysOfWeek = "[]")),
            routineLogs = emptyList(),
            habits = emptyList(),
            habitLogs = emptyList()
        )!!
        assertEquals(1, routineNudge.targetTabIndex)
        assertEquals(0, routineNudge.targetSubTabIndex) // জীবন > রুটিন

        // Notification deep-link extraction & clearing
        val prayerIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(ReminderService.EXTRA_NAV_TAB, 2)
            putExtra(ReminderService.EXTRA_NAV_SUBTAB, 0)
        }
        val prayerLink = ReminderService.extractNotificationDeepLink(prayerIntent)!!
        assertEquals(2, prayerLink.tabIndex)
        assertEquals(0, prayerLink.subTabIndex)
        assertNull(prayerLink.fullScreenRoute)
        ReminderService.clearNotificationDeepLinkExtras(prayerIntent)
        assertNull(ReminderService.extractNotificationDeepLink(prayerIntent))

        val adhkarIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(ReminderService.EXTRA_NAV_TAB, 2)
            putExtra(ReminderService.EXTRA_NAV_SUBTAB, 2)
            putExtra(ReminderService.EXTRA_NAV_FULLSCREEN, "ibadat_adhkar_MORNING")
        }
        val adhkarLink = ReminderService.extractNotificationDeepLink(adhkarIntent)!!
        assertEquals("ibadat_adhkar_MORNING", adhkarLink.fullScreenRoute)
        assertEquals(2, adhkarLink.tabIndex)
        assertEquals(2, adhkarLink.subTabIndex)
    }

    @Test
    fun crossModuleDomainGuardrails_audioLifecycle_gamificationIntegrity() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.dao()
            val repo = DeenlipiRepository(dao)
            repo.ensureInitialized()

            // Non-punitive gamification on 0-activity baseline
            val gSummary = GamificationService.computeSummary(
                todayDate = "2026-11-12",
                prayerRecords = emptyList(),
                sunnahRecords = emptyList(),
                quranHistory = emptyList(),
                quranDailyAyahProgress = emptyList(),
                afterPrayerAmalLogs = emptyList(),
                morningEveningAdhkarLogs = emptyList(),
                tasbihSessions = emptyList(),
                habits = emptyList(),
                habitLogs = emptyList(),
                deeds = emptyList(),
                routineLogs = emptyList(),
                tasks = emptyList(),
                goals = emptyList(),
                focusSessions = emptyList(),
                savingsDeposits = emptyList(),
                reviews = emptyList(),
                journeyHeart = JourneyHeartStatus(
                    dots30Days = emptyList(),
                    completedDaysCount = 0,
                    currentStreak = 0,
                    bestStreak = 0,
                    progressPercent = 0,
                    glowIntensity = 0f
                )
            )
            assertEquals(0, gSummary.totalNoorPoints)
            assertTrue(gSummary.disclaimerBn.isNotBlank())

            // Audio close vs stop lifecycle
            val surahs = QuranService.getSurahsMeta(context)
            val serviceController = startAndBindPlaybackService()
            try {
                DeenlipiAudioController.playQuranSurah(context, surahs.first(), surahs, "alafasy", 5_000L)
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                assertTrue(DeenlipiAudioController.uiState.value.hasActiveTrack)
                assertTrue(DeenlipiAudioController.uiState.value.shouldShowMiniPlayer)

                DeenlipiAudioController.dismissMiniPlayer()
                assertTrue(DeenlipiAudioController.uiState.value.hasActiveTrack)
                assertFalse(DeenlipiAudioController.uiState.value.shouldShowMiniPlayer)
                assertNotNull(DeenlipiAudioController.uiState.value.resumeBookmark)

                DeenlipiAudioController.stopPlayback(context, clearBookmark = false)
                assertFalse(DeenlipiAudioController.uiState.value.hasActiveTrack)
                assertFalse(DeenlipiAudioController.uiState.value.shouldShowMiniPlayer)
                assertNotNull(DeenlipiAudioController.uiState.value.resumeBookmark)
            } finally {
                cleanupService(serviceController)
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun crossScreenUi_darkAndLightThemes_narrowViewport_largeFont_renderCleanly() {
        var darkMode by mutableStateOf(true)
        var navigatedTab by mutableIntStateOf(-1)
        var navigatedSubTab by mutableIntStateOf(-1)
        val surahs = QuranService.getSurahsMeta(context)
        val serviceController = startAndBindPlaybackService()
        try {
            DeenlipiAudioController.playQuranSurah(context, surahs.first(), surahs, "alafasy", 2_000L)
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            composeRule.setContent {
            val audioState by DeenlipiAudioController.uiState.collectAsStateWithLifecycle()
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 1.3f)) {
                DeenlipiTheme(darkTheme = darkMode) {
                    val uiState = DeenlipiUiState(
                        isInitialized = true,
                        todayDate = "2026-11-12",
                        todayReadableBn = "১২ নভেম্বর, ২০২৬",
                        settings = AppSettingsEntity(
                            userName = "সালেহ",
                            onboardingCompleted = true,
                            darkThemeEnabled = darkMode,
                            ramadanModeEnabled = true
                        ),
                        prayerSchedule = PrayerTimesService.getPrayerSchedule(
                            settings = AppSettingsEntity(districtId = "dhaka"),
                            nowMillis = 1_762_940_000_000L
                        ),
                        balanceScale = BalanceScaleStatus(
                            goodCount = 3,
                            correctionCount = 1,
                            completedHabitCountToday = 2,
                            manualGoodDeedsToday = emptyList(),
                            manualCorrectionsToday = emptyList(),
                            tiltDegrees = -5f,
                            motivationalLineBn = "মাশাআল্লাহ, ভালো কাজের পাল্লা ভারী"
                        ),
                        journeyHeart = JourneyHeartStatus(
                            dots30Days = emptyList(),
                            completedDaysCount = 10,
                            currentStreak = 3,
                            bestStreak = 5,
                            progressPercent = 33,
                            glowIntensity = 0.5f
                        ),
                        topPendingItem = PendingNudgeItem(
                            titleBn = "গুরুত্বপূর্ণ আমল",
                            subtitleBn = "আজকের অভ্যাস",
                            motivationalMessageBn = "এখনই সম্পন্ন করুন",
                            targetTabIndex = 1,
                            targetSubTabIndex = 4
                        )
                    )

                    HomeScreen(
                        state = uiState,
                        onBellClick = {},
                        onSettingsClick = {},
                        onDismissBannerToday = {},
                        onNavigateToPendingItem = { tab -> navigatedTab = tab },
                        onSaveDeed = { _, _, _ -> },
                        onDeleteDeed = {},
                        onOpenShareCard = {},
                        onSelectDistrict = {},
                        onToggleTaskDone = {},
                        onGoToTasks = {},
                        onNavigateToPendingDestination = { tab, sub ->
                            navigatedTab = tab
                            navigatedSubTab = sub
                        }
                    )
                    MiniAudioPlayerBar(
                        audioState = audioState,
                        onOpenAudioLibrary = {},
                        onTogglePlayPause = {},
                        onSkipNext = {},
                        onDismiss = { DeenlipiAudioController.dismissMiniPlayer() },
                        onStop = { DeenlipiAudioController.stopPlayback(context) }
                    )
                }
            }
        }

        // Switch from Dark to Light theme on HomeScreen + MiniAudioPlayerBar and verify pending Habit navigation -> (1, 4)
        composeRule.onNodeWithTag("home_lazy_list").assertIsDisplayed()
        darkMode = false
        composeRule.waitForIdle()
        composeRule.onNodeWithText("এখনই সম্পন্ন করুন →").performScrollTo().performClick()
        assertEquals(1, navigatedTab)
        assertEquals(4, navigatedSubTab)

        // Verify Mini Player renders cleanly and Close keeps active state
        composeRule.onNodeWithTag("mini_audio_player_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("mini_audio_close_btn").performClick()
        assertTrue(DeenlipiAudioController.uiState.value.hasActiveTrack)
        } finally {
            cleanupService(serviceController)
        }
    }

    @Test
    fun amalLifeAndProfileScreens_lightAndDark_narrowViewport_renderCoreControls() {
        var screenMode by mutableIntStateOf(0) // 0=Amal, 1=Life(Habits), 2=Profile
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 1.3f)) {
                DeenlipiTheme(darkTheme = screenMode == 2) {
                    val uiState = DeenlipiUiState(
                        isInitialized = true,
                        todayDate = "2026-11-12",
                        settings = AppSettingsEntity(onboardingCompleted = true, darkThemeEnabled = screenMode == 2),
                        habits = listOf(HabitEntity(id = "h_default", title = "ফজরের নামাজ", dailyTarget = 1))
                    )
                    when (screenMode) {
                        0 -> AmalScreen(
                            state = uiState,
                            selectedSubTab = 0,
                            onSelectSubTab = {},
                            onRecordPrayer = { _, _, _, _, _ -> },
                            onClearPrayerRecord = { _, _ -> },
                            onToggleSunnah = { _, _, _ -> },
                            onSelectDistrict = {},
                            onUpdateSettings = {},
                            onShowToast = {}
                        )
                        1 -> MyLifeScreen(
                            state = uiState,
                            selectedSubTab = 4,
                            onSelectSubTab = {},
                            onSaveRoutine = { _, _, _, _, _, _ -> },
                            onToggleRoutineToday = {},
                            onDeleteRoutine = {},
                            onSaveTask = { _, _, _, _, _, _ -> },
                            onToggleTaskDone = {},
                            onDeleteTask = {},
                            onSaveGoal = { _, _, _, _, _, _ -> },
                            onToggleGoalDone = {},
                            onDeleteGoal = {},
                            onSaveHabit = { _, _, _ -> },
                            onDeleteHabit = {},
                            onAdjustHabitCount = { _, _ -> }
                        )
                        else -> ProfileScreen(
                            state = uiState,
                            backupPreview = null,
                            onUpdateSettings = {},
                            onExportBackupJson = {},
                            onPreviewRestoreJson = {},
                            onConfirmRestore = {},
                            onCancelRestorePreview = {},
                            onLoadDemoData = {},
                            onResetAllData = {},
                            onTriggerOverlayTest = {},
                            onShowToast = {}
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("prayer_tab_0").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_tab_2").assertIsDisplayed()

        screenMode = 1
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("life_subtab_4").assertIsDisplayed()
        composeRule.onNodeWithText("ফজরের নামাজ").assertIsDisplayed()

        screenMode = 2
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_lazy_list").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToNode(hasTestTag("export_backup_button"))
        composeRule.onNodeWithTag("export_backup_button").assertIsDisplayed()
    }
}

