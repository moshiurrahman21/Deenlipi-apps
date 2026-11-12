package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActiveFocusSessionEntity
import com.example.data.AppSettingsEntity
import com.example.data.DinlipiDatabase
import com.example.data.FocusSessionEntity
import com.example.data.repositories.DinlipiRepository
import com.example.services.ActiveFocusStatus
import com.example.services.BackupRestoreService
import com.example.services.FocusAnalyticsService
import com.example.services.FocusCategory
import com.example.services.FocusSessionStatus
import com.example.services.FocusTimerEngine
import com.example.services.GardenType
import com.example.state.DinlipiUiState
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.FocusSessionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyLifeScreen
import com.example.ui.theme.DinlipiTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint26FocusRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun roomMigration_7to8_preservesAllExistingDataAndValidatesV8Schema() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "sprint26_mig_7_8_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        try {
            val v7Helper = object : SQLiteOpenHelper(context, dbName, null, 7) {
                override fun onCreate(db: SQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, `onboardingCompleted` INTEGER NOT NULL, `districtId` TEXT NOT NULL, `calculationMethod` TEXT NOT NULL, `asrMethod` TEXT NOT NULL, `fajrOffsetMin` INTEGER NOT NULL, `dhuhrOffsetMin` INTEGER NOT NULL, `asrOffsetMin` INTEGER NOT NULL, `maghribOffsetMin` INTEGER NOT NULL, `ishaOffsetMin` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderEveryMin` INTEGER NOT NULL, `systemNotifEnabled` INTEGER NOT NULL, `inAppOverlayEnabled` INTEGER NOT NULL, `quietStart` TEXT NOT NULL, `quietEnd` TEXT NOT NULL, `dailyReminderCap` INTEGER NOT NULL, `remindersSentTodayDate` TEXT NOT NULL, `remindersSentTodayCount` INTEGER NOT NULL, `dismissedBannerDate` TEXT NOT NULL, `shareIncludeName` INTEGER NOT NULL, `challengeTitle` TEXT NOT NULL, `challengeHabitId` TEXT NOT NULL, `challengeDays` INTEGER NOT NULL, `challengeStartDate` TEXT NOT NULL, `tasbihCount` INTEGER NOT NULL, `tasbihTarget` INTEGER NOT NULL, `tasbihPhrase` TEXT NOT NULL, `tasbihVibration` INTEGER NOT NULL, `darkThemeEnabled` INTEGER NOT NULL, `prayerNotifEnabled` INTEGER NOT NULL, `prayerPrepNotifEnabled` INTEGER NOT NULL, `prayerPrepMinutesBefore` INTEGER NOT NULL, `morningAmalNotifEnabled` INTEGER NOT NULL, `eveningAmalNotifEnabled` INTEGER NOT NULL, `gardenAnimationEnabled` INTEGER NOT NULL, `gardenReminderEnabled` INTEGER NOT NULL, `preferredGarden` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `deeds` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `type` TEXT NOT NULL, `title` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_deeds_date_type` ON `deeds` (`date`, `type`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `habits` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `dailyTarget` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, `archived` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `habit_logs` (`id` TEXT NOT NULL, `habitId` TEXT NOT NULL, `date` TEXT NOT NULL, `count` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_habit_logs_habitId_date` ON `habit_logs` (`habitId`, `date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `goals` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `deadline` TEXT NOT NULL, `manualProgress` INTEGER NOT NULL, `done` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `tasks` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `deadline` TEXT NOT NULL, `priority` TEXT NOT NULL, `category` TEXT NOT NULL, `goalId` TEXT, `done` INTEGER NOT NULL, `doneAt` INTEGER, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_deadline` ON `tasks` (`deadline`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_goalId` ON `tasks` (`goalId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `routines` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `startTime` TEXT NOT NULL, `endTime` TEXT NOT NULL, `daysOfWeek` TEXT NOT NULL, `reminderEnabled` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `routine_logs` (`id` TEXT NOT NULL, `routineId` TEXT NOT NULL, `date` TEXT NOT NULL, `completed` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_routine_logs_routineId_date` ON `routine_logs` (`routineId`, `date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `reviews` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `goodDone` TEXT NOT NULL, `toCorrect` TEXT NOT NULL, `timeUsedProperly` TEXT NOT NULL, `importantTasksFinished` TEXT NOT NULL, `improveTomorrow` TEXT NOT NULL, `privateNote` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_reviews_date` ON `reviews` (`date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `savings_goals` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `targetAmount` REAL NOT NULL, `deadline` TEXT NOT NULL, `donated` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `savings_deposits` (`id` TEXT NOT NULL, `savingsGoalId` TEXT NOT NULL, `date` TEXT NOT NULL, `amount` REAL NOT NULL, `note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_savings_deposits_savingsGoalId` ON `savings_deposits` (`savingsGoalId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `prayer_records` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `prayerKey` TEXT NOT NULL, `status` TEXT NOT NULL, `isJamaat` INTEGER NOT NULL, `note` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_prayer_records_date_prayerKey` ON `prayer_records` (`date`, `prayerKey`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_prayer_records_date` ON `prayer_records` (`date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `sunnah_records` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `sunnahKey` TEXT NOT NULL, `completed` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_sunnah_records_date_sunnahKey` ON `sunnah_records` (`date`, `sunnahKey`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_sunnah_records_date` ON `sunnah_records` (`date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `quran_bookmarks` (`id` TEXT NOT NULL, `surahNumber` INTEGER NOT NULL, `ayahNumber` INTEGER NOT NULL, `surahNameBn` TEXT NOT NULL, `note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_quran_bookmarks_surahNumber_ayahNumber` ON `quran_bookmarks` (`surahNumber`, `ayahNumber`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `quran_history` (`id` TEXT NOT NULL, `surahNumber` INTEGER NOT NULL, `ayahNumber` INTEGER NOT NULL, `surahNameBn` TEXT NOT NULL, `readAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_quran_history_readAt` ON `quran_history` (`readAt`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `quran_last_read` (`id` TEXT NOT NULL, `surahNumber` INTEGER NOT NULL, `ayahNumber` INTEGER NOT NULL, `surahNameBn` TEXT NOT NULL, `surahNameAr` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `quran_goals` (`id` TEXT NOT NULL, `dailyTargetAyahs` INTEGER NOT NULL, `khatamTargetDays` INTEGER NOT NULL, `khatamStartDate` TEXT NOT NULL, `arabicFontSize` REAL NOT NULL, `bengaliFontSize` REAL NOT NULL, `showTranslation` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `after_prayer_amal_logs` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `prayerKey` TEXT NOT NULL, `amalId` TEXT NOT NULL, `completed` INTEGER NOT NULL, `count` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_after_prayer_amal_logs_date_prayerKey_amalId` ON `after_prayer_amal_logs` (`date`, `prayerKey`, `amalId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_after_prayer_amal_logs_date_prayerKey` ON `after_prayer_amal_logs` (`date`, `prayerKey`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `dhikrs` (`id` TEXT NOT NULL, `nameBn` TEXT NOT NULL, `arabicText` TEXT NOT NULL, `pronunciationBn` TEXT NOT NULL, `meaningBn` TEXT NOT NULL, `targetCount` INTEGER NOT NULL, `currentCount` INTEGER NOT NULL, `isCustom` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `tasbih_sessions` (`id` TEXT NOT NULL, `dhikrId` TEXT NOT NULL, `dhikrNameBn` TEXT NOT NULL, `date` TEXT NOT NULL, `count` INTEGER NOT NULL, `target` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasbih_sessions_dhikrId` ON `tasbih_sessions` (`dhikrId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasbih_sessions_date` ON `tasbih_sessions` (`date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `morning_evening_adhkar_logs` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `period` TEXT NOT NULL, `adhkarId` TEXT NOT NULL, `completed` INTEGER NOT NULL, `completedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_morning_evening_adhkar_logs_date_period_adhkarId` ON `morning_evening_adhkar_logs` (`date`, `period`, `adhkarId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `garden_plants` (`id` TEXT NOT NULL, `gardenType` TEXT NOT NULL, `plantType` TEXT NOT NULL, `category` TEXT NOT NULL, `title` TEXT NOT NULL, `relatedDhikrId` TEXT, `totalActionsCount` INTEGER NOT NULL, `growthStage` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `isActive` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_garden_plants_gardenType` ON `garden_plants` (`gardenType`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_garden_plants_category` ON `garden_plants` (`category`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_garden_plants_relatedDhikrId` ON `garden_plants` (`relatedDhikrId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `garden_activities` (`id` TEXT NOT NULL, `gardenType` TEXT NOT NULL, `category` TEXT NOT NULL, `activityType` TEXT NOT NULL, `relatedActivityId` TEXT, `activityDate` TEXT NOT NULL, `activityCount` INTEGER NOT NULL, `dedupKey` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_garden_activities_gardenType_activityDate` ON `garden_activities` (`gardenType`, `activityDate`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_garden_activities_category` ON `garden_activities` (`category`)")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_garden_activities_dedupKey` ON `garden_activities` (`dedupKey`)")

                    // Seed v7 rows cleanly
                    db.execSQL("INSERT INTO `app_settings` VALUES ('default_settings','তালহা',1,'dhaka','KARACHI','HANAFI',0,0,0,0,0,0,30,0,1,'22:00','05:00',3,'',0,'',1,'','','7','',0,33,'সুবহানাল্লাহ',1,0,1,1,15,0,0,1,0,'JANNAH',1000,1000)")
                    db.execSQL("INSERT INTO `garden_plants` VALUES ('jannah_plant_palm_azim','JANNAH','DATE_PALM','jannah_plant_palm_azim','প্রতীকী খেজুর বৃক্ষ','jannah_dhikr_subhanallah_azim',4,'SPROUT',1000,1000,1)")
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }
            v7Helper.writableDatabase.close()

            val db = Room.databaseBuilder(context, DinlipiDatabase::class.java, dbName)
                .addMigrations(
                    DinlipiDatabase.MIGRATION_7_8,
                    DinlipiDatabase.MIGRATION_8_9,
                    DinlipiDatabase.MIGRATION_9_10,
                    DinlipiDatabase.MIGRATION_10_11,
                    DinlipiDatabase.MIGRATION_11_12
                )
                .allowMainThreadQueries()
                .build()

            try {
                val dao = db.dao()
                val settings = dao.getSettingsOnce()
                assertNotNull(settings)
                assertEquals("তালহা", settings?.userName)
                assertEquals(60, settings?.focusDailyGoalMinutes)
                assertEquals(false, settings?.focusCompletionNotifEnabled)

                val gardenPlants = dao.getAllGardenPlantsOnce()
                assertTrue(gardenPlants.any { it.id == "jannah_plant_palm_azim" && it.totalActionsCount == 4 })
                assertEquals(0, dao.getAllFocusSessionsOnce().size)
                assertNull(dao.getActiveFocusSessionOnce())
            } finally {
                db.close()
            }
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun repository_focusLifecycleDuplicatePreventionProcessRecoveryAndLifeGardenSync() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DinlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = db.dao()
            val repo1 = DinlipiRepository(dao)
            repo1.ensureInitialized()

            // 1. Start Focus session
            val started = repo1.startFocusSession(
                category = FocusCategory.QURAN,
                plannedMinutes = 25,
                topicTitle = "সূরা কাহফ",
                relatedSurahNumber = 18,
                relatedAyahNumber = 1,
                nowWallMs = 1_000_000L,
                nowMonoMs = 10_000L
            )
            assertTrue(started.isSuccess)

            // 2. Duplicate start attempt MUST fail while active
            val dupStart = repo1.startFocusSession(
                category = FocusCategory.STUDY,
                plannedMinutes = 50,
                topicTitle = "দ্বিতীয় সেশন",
                nowWallMs = 1_005_000L,
                nowMonoMs = 15_000L
            )
            assertTrue("Duplicate concurrent timer must be blocked", dupStart.isFailure)

            // 3. Process death / recreation recovery using a fresh repository instance reading DB
            val repo2 = DinlipiRepository(dao)
            val recovered = repo2.getActiveFocusSessionOnce()
            assertNotNull(recovered)
            assertEquals("সূরা কাহফ", recovered?.topicTitle)
            assertEquals(ActiveFocusStatus.RUNNING, recovered?.status)

            // Pause & complete session 1
            repo2.pauseActiveFocusSession(nowWallMs = 1_600_000L, nowMonoMs = 610_000L)
            val completedRes = repo2.finalizeActiveFocusSession(
                status = FocusSessionStatus.COMPLETED,
                reflectionNote = "সূরা কাহফ প্রথম ২০ আয়াত পড়া হয়েছে",
                nowWallMs = 1_600_000L,
                nowMonoMs = 610_000L
            )
            assertTrue(completedRes.isSuccess)
            assertNull(dao.getActiveFocusSessionOnce())

            // Verify Life Growth updated ONLY, Jannah Garden untouched
            val plantsAfterS1 = dao.getAllGardenPlantsOnce()
            assertEquals(1, plantsAfterS1.size)
            assertEquals(GardenType.LIFE.id, plantsAfterS1[0].gardenType)
            assertEquals("life_plant_focus", plantsAfterS1[0].id)
            assertEquals(1, plantsAfterS1[0].totalActionsCount)
            assertFalse(plantsAfterS1.any { it.gardenType == GardenType.JANNAH.id })

            // Duplicate insert with identical dedupKey must be blocked cleanly
            val savedSession = completedRes.getOrThrow()
            val dupInsertResult = dao.finalizeFocusSessionTransaction(
                session = savedSession,
                lifeGardenActivity = null,
                computeLifeStage = { "SEED" }
            )
            assertFalse(dupInsertResult)
            assertEquals(1, dao.getAllFocusSessionsOnce().size)

            // 4. Start and CANCEL another session -> must NOT add to Life Growth or completed stats
            repo2.startFocusSession(
                category = FocusCategory.WORK,
                plannedMinutes = 25,
                topicTitle = "বাতিল পরীক্ষা",
                nowWallMs = 2_000_000L,
                nowMonoMs = 700_000L
            )
            val cancelRes = repo2.finalizeActiveFocusSession(
                status = FocusSessionStatus.CANCELLED,
                reflectionNote = "",
                nowWallMs = 2_120_000L,
                nowMonoMs = 820_000L
            )
            assertTrue(cancelRes.isSuccess)
            assertEquals(2, dao.getAllFocusSessionsOnce().size)
            assertEquals(1, dao.getGardenPlantById("life_plant_focus")?.totalActionsCount)

            // 5. Full Backup Export -> Reset -> Restore round-trip
            val backupJson = BackupRestoreService.exportBackupJson(dao)
            repo2.resetToFreshStart()
            assertEquals(0, dao.getAllFocusSessionsOnce().size)
            assertNull(dao.getGardenPlantById("life_plant_focus"))

            val preview = BackupRestoreService.validateAndPreviewBackup(backupJson).getOrThrow()
            assertEquals(2, preview.focusSessionsCount)
            BackupRestoreService.applyRestore(dao, preview.payload)
            assertEquals(2, dao.getAllFocusSessionsOnce().size)
            assertEquals(1, dao.getGardenPlantById("life_plant_focus")?.totalActionsCount)

            // 6. Delete completed session updates Life Growth & stats consistently
            repo2.deleteFocusSession(savedSession.id)
            assertEquals(1, dao.getAllFocusSessionsOnce().size)
            assertNull(dao.getGardenPlantById("life_plant_focus"))
        } finally {
            db.close()
        }
    }

    @Test
    fun composeUi_focusScreen_emptyState_invalidDurationError_historyReportsAndWellbeing() {
        val emptyState = DinlipiUiState(
            settings = AppSettingsEntity(darkThemeEnabled = false),
            focusSessions = emptyList(),
            focusSummary = FocusAnalyticsService.computeDashboardSummary(emptyList(), "2026-11-11")
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                FocusScreen(
                    state = emptyState,
                    quranLastRead = null,
                    onStartFocusSession = { _, _, _, _, _, _ -> },
                    onOpenActiveSession = {},
                    onDeleteSession = {},
                    onUpdateGoalMinutes = {},
                    onUpdateSettings = {},
                    onShowToast = {}
                )
            }
        }

        composeRule.onNodeWithTag("focus_hero_card").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_dashboard_list")
            .performScrollToNode(hasTestTag("focus_empty_state"))
        composeRule.onNodeWithTag("focus_empty_state").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_dashboard_list")
            .performScrollToNode(hasTestTag("focus_hero_card"))

        // Open Start dialog via Quick Start & validate custom invalid 0 minute input cleanly
        composeRule.onNodeWithTag("focus_quick_start_button").performClick()
        composeRule.onNodeWithTag("focus_duration_custom_chip").performScrollTo().performClick()
        composeRule.onNodeWithTag("focus_custom_minutes_input").performScrollTo().performTextReplacement("0")
        composeRule.onNodeWithTag("focus_dialog_start_button").performClick()
        assertTrue(composeRule.onAllNodesWithText("কমপক্ষে ১ মিনিট", substring = true).fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithTag("focus_custom_minutes_input").performScrollTo().performTextReplacement("200")
        composeRule.onNodeWithTag("focus_dialog_start_button").performClick()
        assertTrue(composeRule.onAllNodesWithText("১৮০ মিনিট", substring = true).fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithText("বাতিল").performClick()

        // Switch across History, Reports, Wellbeing sub-views
        composeRule.onNodeWithTag("focus_subview_HISTORY").performClick()
        composeRule.onNodeWithText("কোনো সেশন পাওয়া যায়নি").assertIsDisplayed()

        composeRule.onNodeWithTag("focus_subview_REPORTS").performClick()
        composeRule.onNodeWithText("রিপোর্টের জন্য এখনো কোনো সম্পন্ন সেশন নেই").assertIsDisplayed()

        composeRule.onNodeWithTag("focus_subview_WELLBEING").performClick()
        composeRule.onNodeWithTag("focus_wellbeing_foundation").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("গোপনে সংগ্রহ করে না", substring = true).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun composeUi_focusSessionScreen_darkThemeCompactWidthLargeFontAndCompletion() {
        var finalizedNote: String? = null
        var finalizedStatus: String? = null
        var pausedCalled = false

        val awaitingSession = ActiveFocusSessionEntity(
            sessionUuid = "sess_1",
            category = FocusCategory.STUDY.id,
            topicTitle = "হাদিস অধ্যয়ন",
            plannedDurationSeconds = 1500,
            accumulatedElapsedMs = 1500_000L,
            startedAtMillis = 1000L,
            status = ActiveFocusStatus.AWAITING_COMPLETION
        )
        val awaitingSnapshot = FocusTimerEngine.computeSnapshot(awaitingSession, 2000L, 2000L)

        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 1.4f)) {
                DinlipiTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(320.dp)) {
                        FocusSessionScreen(
                            snapshot = awaitingSnapshot,
                            darkThemeEnabled = true,
                            quranBookmarks = emptyList(),
                            quranGoal = com.example.data.QuranGoalEntity(),
                            onPause = { pausedCalled = true },
                            onResume = {},
                            onFinishEarly = {},
                            onFinalize = { s, note ->
                                finalizedStatus = s
                                finalizedNote = note
                            },
                            onToggleQuranBookmark = { _, _, _, _ -> },
                            onRecordQuranRead = { _, _, _, _ -> },
                            onUpdateQuranDisplaySettings = { _, _, _ -> },
                            onBackToDashboard = {}
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("focus_completion_screen").assertIsDisplayed()
        composeRule.onNodeWithText("আপনি কী সম্পন্ন করেছেন?").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("focus_completion_note_input").performScrollTo().performTextInput("রিয়াদুস সালেহীন ২টি অধ্যায়")
        composeRule.onNodeWithTag("focus_save_session_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(FocusSessionStatus.COMPLETED, finalizedStatus)
        assertEquals("রিয়াদুস সালেহীন ২টি অধ্যায়", finalizedNote)
        assertFalse(pausedCalled)
    }

    @Test
    fun composeUi_homeCardAndMyLifeFourTabsRenderCleanly() {
        val sampleSession = FocusSessionEntity(
            id = "h_1",
            category = FocusCategory.WORK.id,
            topicTitle = "রিপোর্ট",
            plannedDurationMinutes = 25,
            actualDurationSeconds = 1500,
            startedAtMillis = 1000L,
            endedAtMillis = 2000L,
            dateKey = "2026-11-11",
            status = FocusSessionStatus.COMPLETED
        )
        val uiState = DinlipiUiState(
            focusSessions = listOf(sampleSession),
            focusSummary = FocusAnalyticsService.computeDashboardSummary(listOf(sampleSession), "2026-11-11")
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                MyLifeScreen(
                    state = uiState,
                    selectedSubTab = 3,
                    onSelectSubTab = {},
                    onSaveRoutine = { _, _, _, _, _, _ -> },
                    onToggleRoutineToday = {},
                    onDeleteRoutine = {},
                    onSaveTask = { _, _, _, _, _, _ -> },
                    onToggleTaskDone = {},
                    onDeleteTask = {},
                    onSaveGoal = { _, _, _, _, _, _ -> },
                    onToggleGoalDone = {},
                    onDeleteGoal = {}
                )
            }
        }

        composeRule.onNodeWithTag("life_subtab_0").assertIsDisplayed()
        composeRule.onNodeWithTag("life_subtab_1").assertIsDisplayed()
        composeRule.onNodeWithTag("life_subtab_2").assertIsDisplayed()
        composeRule.onNodeWithTag("life_subtab_3").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_screen").assertIsDisplayed()
    }

    @Test
    fun composeUi_homeScreen_displaysFocusCardAndQuickStart() {
        var quickStarted = false
        val uiState = DinlipiUiState(
            settings = AppSettingsEntity(onboardingCompleted = true),
            focusSummary = FocusAnalyticsService.computeDashboardSummary(emptyList(), "2026-11-11")
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                HomeScreen(
                    state = uiState,
                    onBellClick = {},
                    onSettingsClick = {},
                    onDismissBannerToday = {},
                    onNavigateToPendingItem = {},
                    onSaveDeed = { _, _, _ -> },
                    onDeleteDeed = {},
                    onOpenShareCard = {},
                    onSelectDistrict = {},
                    onToggleTaskDone = {},
                    onGoToTasks = {},
                    onQuickStartFocus = { quickStarted = true }
                )
            }
        }

        composeRule.onNodeWithTag("home_lazy_list")
            .performScrollToNode(hasTestTag("home_focus_shortcut_card"))
        composeRule.onNodeWithTag("home_focus_shortcut_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_focus_quick_start_button").performClick()
        assertTrue(quickStarted)
    }

    @Test
    fun composeUi_runningFocusTimerScreen_showsCountdownAndSupportsPause() {
        var pauseClicked = false
        val runningSession = ActiveFocusSessionEntity(
            sessionUuid = "run_1",
            category = FocusCategory.WORK.id,
            topicTitle = "গভীর কাজ",
            plannedDurationSeconds = 1500,
            accumulatedElapsedMs = 0L,
            segmentStartWallMs = 10_000L,
            segmentStartElapsedMs = 10_000L,
            startedAtMillis = 10_000L,
            status = ActiveFocusStatus.RUNNING
        )
        val snap = FocusTimerEngine.computeSnapshot(runningSession, 10_000L, 10_000L)

        composeRule.setContent {
            DinlipiTheme(darkTheme = true) {
                FocusSessionScreen(
                    snapshot = snap,
                    darkThemeEnabled = true,
                    quranBookmarks = emptyList(),
                    quranGoal = com.example.data.QuranGoalEntity(),
                    onPause = { pauseClicked = true },
                    onResume = {},
                    onFinishEarly = {},
                    onFinalize = { _, _ -> },
                    onToggleQuranBookmark = { _, _, _, _ -> },
                    onRecordQuranRead = { _, _, _, _ -> },
                    onUpdateQuranDisplaySettings = { _, _, _ -> },
                    onBackToDashboard = {}
                )
            }
        }

        composeRule.onNodeWithTag("focus_timer_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_timer_countdown").assertIsDisplayed()
        composeRule.onNodeWithText("২৫:০০").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_pause_resume_button").performClick()
        assertTrue(pauseClicked)
    }
}
