package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppSettingsEntity
import com.example.data.DinlipiDatabase
import com.example.data.repositories.DinlipiRepository
import com.example.services.BackupRestoreService
import com.example.services.GardenType
import com.example.services.GrowthStage
import com.example.services.JannahGardenService
import com.example.services.LifeGrowthService
import com.example.state.DinlipiUiState
import com.example.ui.screens.GardenScreen
import com.example.ui.theme.DinlipiTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint25GardenRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun roomMigration_6to7_preservesExistingDataAndValidatesV7Schema() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "sprint25_mig_test_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        try {
            // 1. Create authentic v6 SQLite database & seed v6 user rows
            val v6Helper = object : SQLiteOpenHelper(context, dbName, null, 6) {
                override fun onCreate(db: SQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, `onboardingCompleted` INTEGER NOT NULL, `districtId` TEXT NOT NULL, `calculationMethod` TEXT NOT NULL, `asrMethod` TEXT NOT NULL, `fajrOffsetMin` INTEGER NOT NULL, `dhuhrOffsetMin` INTEGER NOT NULL, `asrOffsetMin` INTEGER NOT NULL, `maghribOffsetMin` INTEGER NOT NULL, `ishaOffsetMin` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderEveryMin` INTEGER NOT NULL, `systemNotifEnabled` INTEGER NOT NULL, `inAppOverlayEnabled` INTEGER NOT NULL, `quietStart` TEXT NOT NULL, `quietEnd` TEXT NOT NULL, `dailyReminderCap` INTEGER NOT NULL, `remindersSentTodayDate` TEXT NOT NULL, `remindersSentTodayCount` INTEGER NOT NULL, `dismissedBannerDate` TEXT NOT NULL, `shareIncludeName` INTEGER NOT NULL, `challengeTitle` TEXT NOT NULL, `challengeHabitId` TEXT NOT NULL, `challengeDays` INTEGER NOT NULL, `challengeStartDate` TEXT NOT NULL, `tasbihCount` INTEGER NOT NULL, `tasbihTarget` INTEGER NOT NULL, `tasbihPhrase` TEXT NOT NULL, `tasbihVibration` INTEGER NOT NULL, `darkThemeEnabled` INTEGER NOT NULL, `prayerNotifEnabled` INTEGER NOT NULL, `prayerPrepNotifEnabled` INTEGER NOT NULL, `prayerPrepMinutesBefore` INTEGER NOT NULL, `morningAmalNotifEnabled` INTEGER NOT NULL, `eveningAmalNotifEnabled` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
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

                    // Seed user rows before v6->v7 migration
                    db.execSQL("INSERT INTO `app_settings` VALUES ('default_settings','মুসাফির',1,'dhaka','KARACHI','HANAFI',0,0,0,0,0,0,30,0,1,'22:30','05:00',3,'',0,'',1,'','','7','',0,33,'সুবহানাল্লাহ',1,0,1,1,15,0,0,1000,1000)")
                    db.execSQL("INSERT INTO `dhikrs` VALUES ('custom_dhikr_u1','ব্যক্তিগত দোয়া','','','','33',5,1,1000,1000)")
                    db.execSQL("INSERT INTO `quran_bookmarks` VALUES ('bm_1',2,255,'আল-বাকারা','আয়াতুল কুরসি',1000)")
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }
            v6Helper.writableDatabase.close()

            // 2. Open with Room at current DB version using MIGRATION_6_7 + MIGRATION_7_8 + MIGRATION_8_9 — Room validates every column & index!
            val db = Room.databaseBuilder(context, DinlipiDatabase::class.java, dbName)
                .addMigrations(
                    DinlipiDatabase.MIGRATION_6_7,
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
                val migratedSettings = dao.getSettingsOnce()
                assertNotNull(migratedSettings)
                assertEquals("মুসাফির", migratedSettings?.userName)
                assertEquals(true, migratedSettings?.gardenAnimationEnabled)
                assertEquals(false, migratedSettings?.gardenReminderEnabled)
                assertEquals("JANNAH", migratedSettings?.preferredGarden)

                val migratedDhikrs = dao.getAllDhikrsOnce()
                assertTrue(migratedDhikrs.any { it.id == "custom_dhikr_u1" && it.currentCount == 5 })

                val migratedBookmarks = dao.getAllQuranBookmarksOnce()
                assertTrue(migratedBookmarks.any { it.id == "bm_1" && it.ayahNumber == 255 })

                // 3. Test upgrading-user seeding via repository
                val repo = DinlipiRepository(dao)
                repo.ensureInitialized()
                val dhikrsAfterInit = dao.getAllDhikrsOnce()
                assertTrue(
                    "Missing seeded Jannah Tasbih dhikr: jannah_dhikr_subhanallah_azim",
                    dhikrsAfterInit.any { it.id == "jannah_dhikr_subhanallah_azim" }
                )
                assertTrue("Custom dhikr wiped", dhikrsAfterInit.any { it.id == "custom_dhikr_u1" })
            } finally {
                db.close()
            }
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun repository_strictJannahGateDeduplicationAndBackupRestoreV7() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DinlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = db.dao()
            val repo = DinlipiRepository(dao)
            repo.ensureInitialized()

            // Generic Tasbih / non-verified IDs must NEVER create Jannah trees
            val genericResult = repo.recordVerifiedJannahDhikrCompletion("default_subhanallah", "2026-11-11", 33)
            assertTrue(genericResult.isFailure)
            repo.recordTasbihSession("default_hawqala", "লা হাওলা...", "2026-11-11", 33, 33)
            assertEquals(0, dao.getAllGardenPlantsOnce().size)

            // Verified dhikr creates plant & deduplicates identical key
            val ok1 = repo.recordVerifiedJannahDhikrCompletion(
                dhikrId = "jannah_dhikr_subhanallah_azim",
                date = "2026-11-11",
                count = 1,
                eventDedupKey = "same_key"
            )
            assertTrue(ok1.isSuccess)
            val dup = repo.recordVerifiedJannahDhikrCompletion(
                dhikrId = "jannah_dhikr_subhanallah_azim",
                date = "2026-11-11",
                count = 1,
                eventDedupKey = "same_key"
            )
            assertTrue(dup.isSuccess)
            assertFalse("Duplicate key must return false", dup.getOrThrow())

            // Verified dhikr via TasbihSession grows plant to MATURE (33 + 1 = 34)
            repo.recordTasbihSession("jannah_dhikr_subhanallah_azim", "সুবহানাল্লাহিল আজীম", "2026-11-11", 33, 33)
            val plants = dao.getAllGardenPlantsOnce()
            assertEquals(1, plants.size)
            assertEquals(34, plants[0].totalActionsCount)
            assertEquals(GrowthStage.MATURE.id, plants[0].growthStage)

            // End-to-end Backup Export -> Clear -> Restore v7
            val backupJson = BackupRestoreService.exportBackupJson(dao)
            repo.resetToFreshStart()
            assertEquals(0, dao.getAllGardenPlantsOnce().size)
            assertTrue(
                "Jannah Tasbih dhikr missing after reset",
                dao.getAllDhikrsOnce().any { it.id == "jannah_dhikr_subhanallah_azim" }
            )

            val preview = BackupRestoreService.validateAndPreviewBackup(backupJson).getOrThrow()
            BackupRestoreService.applyRestore(dao, preview.payload)

            val restoredPlants = dao.getAllGardenPlantsOnce()
            val restoredActs = dao.getAllGardenActivitiesOnce()
            assertEquals(1, restoredPlants.size)
            assertEquals(34, restoredPlants[0].totalActionsCount)
            assertEquals(2, restoredActs.size)
        } finally {
            db.close()
        }
    }

    @Test
    fun composeUi_gardenScreen_emptyStateTabSwitchActionAndDarkCompactAccessibility() {
        var recordedDhikr: String? = null
        var updatedGardenPref: String? = null

        val emptyUiState = DinlipiUiState(
            settings = AppSettingsEntity(darkThemeEnabled = false),
            jannahPlants = JannahGardenService.buildJannahPlantStates(emptyList(), emptyList()),
            lifeGrowthPlants = LifeGrowthService.buildLifeGrowthStates(
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            )
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                GardenScreen(
                    state = emptyUiState,
                    initialGardenType = GardenType.JANNAH,
                    onRecordVerifiedJannahDhikr = { recordedDhikr = it },
                    onUpdateSettings = { mutator ->
                        updatedGardenPref = mutator(emptyUiState.settings).preferredGarden
                    },
                    onNavigateToModule = { _, _ -> },
                    onSyncLifeSnapshot = {},
                    onShowToast = {},
                    onBack = {}
                )
            }
        }

        // Empty state & respectful disclaimer visible
        composeRule.onNodeWithTag("garden_screen").assertIsDisplayed()
        composeRule.onNodeWithText(JannahGardenService.JANNAH_DISCLAIMER_BN).assertIsDisplayed()
        composeRule.onNodeWithTag("garden_lazy_list")
            .performScrollToNode(hasTestTag("garden_empty_state"))
        composeRule.onNodeWithTag("garden_empty_state").assertIsDisplayed()
        composeRule.onNodeWithText("আজ থেকেই শুরু হোক তোমার ছোট ছোট ভালো কাজের যাত্রা।").assertIsDisplayed()

        // Complete verified dhikr triggers callback with verified ID
        composeRule.onNodeWithTag("garden_lazy_list")
            .performScrollToNode(hasTestTag("jannah_complete_jannah_dhikr_subhanallah_azim"))
        composeRule.onNodeWithTag("jannah_complete_jannah_dhikr_subhanallah_azim").performClick()
        assertEquals("jannah_dhikr_subhanallah_azim", recordedDhikr)

        // Switch to Life Growth Garden tab & verify empty Focus lotus reflects implemented module honestly
        composeRule.onNodeWithTag("garden_tab_LIFE").performClick()
        assertEquals(GardenType.LIFE.id, updatedGardenPref)
        composeRule.onNodeWithTag("garden_lazy_list")
            .performScrollToNode(hasText("জীবন উন্নয়নের সকল শাখা"))
        composeRule.onNodeWithText("জীবন উন্নয়নের সকল শাখা").assertIsDisplayed()
        composeRule.onNodeWithTag("garden_lazy_list")
            .performScrollToNode(hasText("মনোযোগ (ফোকাস) পদ্ম", substring = true))
        assertTrue(composeRule.onAllNodesWithText("প্রথম ফোকাস ও গভীর মনোযোগ সেশন শুরু করুন", substring = true).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun composeUi_gardenScreen_darkThemePlantedCompactWidthAndLargeFontScaleRendersCleanly() {
        val plantedState = JannahGardenService.buildJannahPlantStates(
            persistedPlants = emptyList(),
            activities = emptyList()
        ).mapIndexed { index, plant ->
            if (index == 0) plant.copy(recordedCount = 12, stage = GrowthStage.GROWING, isPlanted = true) else plant
        }
        val darkUiState = DinlipiUiState(
            settings = AppSettingsEntity(darkThemeEnabled = true, gardenAnimationEnabled = false),
            jannahPlants = plantedState,
            lifeGrowthPlants = emptyList()
        )

        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 1.4f)) {
                DinlipiTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(320.dp)) {
                        GardenScreen(
                            state = darkUiState,
                            initialGardenType = GardenType.JANNAH,
                            onRecordVerifiedJannahDhikr = {},
                            onUpdateSettings = {},
                            onNavigateToModule = { _, _ -> },
                            onSyncLifeSnapshot = {},
                            onShowToast = {},
                            onBack = {}
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("garden_canvas_card")
            .assertIsDisplayed()
            .assertContentDescriptionContains("১ টি বৃক্ষ", substring = true)
        composeRule.onNodeWithTag("garden_lazy_list")
            .performScrollToNode(hasTestTag("jannah_plant_detail_card"))
        composeRule.onNodeWithTag("jannah_plant_detail_card").assertIsDisplayed()
    }
}

