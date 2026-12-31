package com.iqra.deenlipi

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.FavoriteDuaEntity
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.DeenlipiBackupPayload
import com.iqra.deenlipi.services.DuaCategory
import com.iqra.deenlipi.services.MasnunDuaService
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.screens.AmalScreen
import com.iqra.deenlipi.ui.screens.MasnunDuaScreen
import com.iqra.deenlipi.ui.screens.MyLifeScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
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
class Sprint33MasnunDuaTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun duaCatalog_allItemsHaveVerifiedFieldsAndNoWeakGradings() {
        val duas = MasnunDuaService.verifiedDuas
        assertTrue(duas.size >= 25)

        // Unique IDs
        assertEquals(duas.size, duas.map { it.id }.toSet().size)

        // Every category covered
        val coveredCategories = duas.map { it.category }.toSet()
        assertEquals(DuaCategory.values().toSet(), coveredCategories)

        // Strict integrity checks
        val forbiddenWeakTerms = listOf("যঈফ", "জাল", "দুর্বল", "Da'if", "Mawdu")
        duas.forEach { dua ->
            assertTrue(dua.id.isNotBlank())
            assertTrue(dua.titleBn.isNotBlank())
            assertTrue(dua.arabicText.isNotBlank())
            assertTrue(dua.pronunciationBn.isNotBlank())
            assertTrue(dua.meaningBn.isNotBlank())
            assertTrue(dua.occasionBn.isNotBlank())
            assertTrue(dua.referenceBn.isNotBlank())
            assertTrue(dua.hadithGradingBn.isNotBlank())
            assertTrue(dua.benefitBn.isNotBlank())
            assertTrue(dua.recommendedDailyTarget >= 1)
            forbiddenWeakTerms.forEach { weak ->
                assertFalse(
                    "Dua ${dua.id} should not include weak grading $weak",
                    dua.hadithGradingBn.contains(weak, ignoreCase = true)
                )
            }
        }
    }

    @Test
    fun duaFiltering_searchCategoryAndFavoritesFilterAccurately() {
        val all = MasnunDuaService.filterDuas()
        assertEquals(MasnunDuaService.verifiedDuas.size, all.size)

        val sleepOnly = MasnunDuaService.filterDuas(selectedCategory = DuaCategory.SLEEP_WAKING)
        assertTrue(sleepOnly.isNotEmpty())
        assertTrue(sleepOnly.all { it.category == DuaCategory.SLEEP_WAKING })

        val searchByRef = MasnunDuaService.filterDuas(query = "৬৩২৪")
        assertTrue(searchByRef.any { it.id == "before_sleep" })
        assertTrue(searchByRef.any { it.id == "waking_up" })

        val favs = MasnunDuaService.filterDuas(
            favoritesOnly = true,
            favoriteIds = setOf("before_sleep", "leaving_home")
        )
        assertEquals(setOf("before_sleep", "leaving_home"), favs.map { it.id }.toSet())

        val noMatch = MasnunDuaService.filterDuas(query = "non_existent_dua_xyz_999")
        assertTrue(noMatch.isEmpty())
    }

    @Test
    fun roomMigration_11to12_preservesExistingHabitsAndAddsFavoriteDuasTable() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "sprint33_mig_11_12_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        try {
            val v11Helper = object : SQLiteOpenHelper(context, dbName, null, 11) {
                override fun onCreate(db: SQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, `onboardingCompleted` INTEGER NOT NULL, `districtId` TEXT NOT NULL, `calculationMethod` TEXT NOT NULL, `asrMethod` TEXT NOT NULL, `fajrOffsetMin` INTEGER NOT NULL, `dhuhrOffsetMin` INTEGER NOT NULL, `asrOffsetMin` INTEGER NOT NULL, `maghribOffsetMin` INTEGER NOT NULL, `ishaOffsetMin` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderEveryMin` INTEGER NOT NULL, `systemNotifEnabled` INTEGER NOT NULL, `inAppOverlayEnabled` INTEGER NOT NULL, `quietStart` TEXT NOT NULL, `quietEnd` TEXT NOT NULL, `dailyReminderCap` INTEGER NOT NULL, `remindersSentTodayDate` TEXT NOT NULL, `remindersSentTodayCount` INTEGER NOT NULL, `dismissedBannerDate` TEXT NOT NULL, `shareIncludeName` INTEGER NOT NULL, `challengeTitle` TEXT NOT NULL, `challengeHabitId` TEXT NOT NULL, `challengeDays` INTEGER NOT NULL, `challengeStartDate` TEXT NOT NULL, `tasbihCount` INTEGER NOT NULL, `tasbihTarget` INTEGER NOT NULL, `tasbihPhrase` TEXT NOT NULL, `tasbihVibration` INTEGER NOT NULL, `darkThemeEnabled` INTEGER NOT NULL, `prayerNotifEnabled` INTEGER NOT NULL, `prayerPrepNotifEnabled` INTEGER NOT NULL, `prayerPrepMinutesBefore` INTEGER NOT NULL, `morningAmalNotifEnabled` INTEGER NOT NULL, `eveningAmalNotifEnabled` INTEGER NOT NULL, `gardenAnimationEnabled` INTEGER NOT NULL, `gardenReminderEnabled` INTEGER NOT NULL, `preferredGarden` TEXT NOT NULL, `focusDailyGoalMinutes` INTEGER NOT NULL, `focusCompletionNotifEnabled` INTEGER NOT NULL, `wellbeingEnabled` INTEGER NOT NULL, `wellbeingDailyLimitMinutes` INTEGER NOT NULL, `wellbeingLimitReminderEnabled` INTEGER NOT NULL, `wellbeingLastLimitNotifiedDate` TEXT NOT NULL, `wellbeingBannerDismissedDate` TEXT NOT NULL, `pomodoroEnabled` INTEGER NOT NULL, `pomodoroFocusMinutes` INTEGER NOT NULL, `pomodoroShortBreakMinutes` INTEGER NOT NULL, `pomodoroLongBreakMinutes` INTEGER NOT NULL, `pomodoroSessionsBeforeLongBreak` INTEGER NOT NULL, `pomodoroAutoStartBreak` INTEGER NOT NULL, `pomodoroSoundEnabled` INTEGER NOT NULL, `pomodoroVibrationEnabled` INTEGER NOT NULL, `pomodoroBreakReminderEnabled` INTEGER NOT NULL, `tasbihCompletionSoundEnabled` INTEGER NOT NULL, `quranArabicFontStyle` TEXT NOT NULL, `lastAudioType` TEXT NOT NULL, `lastAudioTrackId` TEXT NOT NULL, `lastAudioReciterId` TEXT NOT NULL, `lastAudioSurahNumber` INTEGER NOT NULL, `lastAudioPositionMs` INTEGER NOT NULL, `useGpsCoordinates` INTEGER NOT NULL DEFAULT 0, `gpsLatitude` REAL, `gpsLongitude` REAL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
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
                    db.execSQL("CREATE TABLE IF NOT EXISTS `focus_sessions` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `topicTitle` TEXT NOT NULL, `relatedSurahNumber` INTEGER, `relatedAyahNumber` INTEGER, `relatedTaskId` TEXT, `plannedDurationMinutes` INTEGER NOT NULL, `actualDurationSeconds` INTEGER NOT NULL, `startedAtMillis` INTEGER NOT NULL, `endedAtMillis` INTEGER NOT NULL, `dateKey` TEXT NOT NULL, `status` TEXT NOT NULL, `reflectionNote` TEXT NOT NULL, `dedupKey` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_focus_sessions_dateKey_status` ON `focus_sessions` (`dateKey`, `status`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_focus_sessions_category` ON `focus_sessions` (`category`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_focus_sessions_endedAtMillis` ON `focus_sessions` (`endedAtMillis`)")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_focus_sessions_dedupKey` ON `focus_sessions` (`dedupKey`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `active_focus_session` (`id` TEXT NOT NULL, `sessionUuid` TEXT NOT NULL, `category` TEXT NOT NULL, `topicTitle` TEXT NOT NULL, `relatedSurahNumber` INTEGER, `relatedAyahNumber` INTEGER, `relatedTaskId` TEXT, `plannedDurationSeconds` INTEGER NOT NULL, `accumulatedElapsedMs` INTEGER NOT NULL, `segmentStartWallMs` INTEGER, `segmentStartElapsedMs` INTEGER, `startedAtMillis` INTEGER NOT NULL, `status` TEXT NOT NULL, `updatedAtMillis` INTEGER NOT NULL, `sessionPhase` TEXT NOT NULL DEFAULT 'FOCUS', `pomodoroCycleCount` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `quran_daily_ayah_progress` (`id` TEXT NOT NULL, `dateKey` TEXT NOT NULL, `surahNumber` INTEGER NOT NULL, `ayahNumber` INTEGER NOT NULL, `progressType` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_quran_daily_ayah_progress_dateKey_surahNumber_ayahNumber_progressType` ON `quran_daily_ayah_progress` (`dateKey`, `surahNumber`, `ayahNumber`, `progressType`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_quran_daily_ayah_progress_dateKey_progressType` ON `quran_daily_ayah_progress` (`dateKey`, `progressType`)")

                    db.execSQL(
                        """
                        INSERT INTO `app_settings` VALUES (
                            'default_settings','আনাস',1,'dhaka','KARACHI','HANAFI',0,0,0,0,0,
                            0,30,0,1,'22:00','05:00',3,'',0,'',1,'','','7','',0,33,'সুবহানাল্লাহ',1,
                            0,1,0,15,1,1,1,0,'JANNAH',60,0,0,180,1,'','',
                            0,25,5,15,4,0,1,1,1,1,'UTHMANI','QURAN','track1','alafasy',1,0,0,NULL,NULL,1000,1000
                        )
                        """.trimIndent()
                    )
                    db.execSQL("INSERT INTO `habits` VALUES ('h_legacy', 'ফজরের নামাজ', 1, 0, 0, 1000, 1000)")
                    db.execSQL("INSERT INTO `habit_logs` VALUES ('hl_1', 'h_legacy', '2026-11-12', 1, 1000, 1000)")
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }
            v11Helper.writableDatabase.close()

            val db = Room.databaseBuilder(context, DeenlipiDatabase::class.java, dbName)
                .addMigrations(*DeenlipiDatabase.ALL_MIGRATIONS)
                .allowMainThreadQueries()
                .build()

            try {
                val dao = db.dao()
                val habits = dao.getAllHabitsOnce()
                assertEquals(1, habits.size)
                assertEquals("ফজরের নামাজ", habits.first().title)
                assertNull(habits.first().sourceDuaId)

                val logs = dao.getAllHabitLogsOnce()
                assertEquals(1, logs.size)

                // Verify newly created favorite_duas table works seamlessly
                dao.upsertFavoriteDua(FavoriteDuaEntity(duaId = "before_sleep", createdAt = 2000L))
                val favs = dao.getAllFavoriteDuasOnce()
                assertEquals(listOf("before_sleep"), favs.map { it.duaId })
            } finally {
                db.close()
            }
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun repository_addDuaToAmalPreventsDuplicatesPreservesExistingAndSurvivesDelete() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = DeenlipiRepository(db.dao())
            repo.ensureInitialized()

            // Existing custom habit must remain intact
            repo.saveHabit(id = null, title = "দৈনিক কুরআন তিলাওয়াত", dailyTarget = 10)

            val sleepDua = MasnunDuaService.findById("before_sleep")!!
            val favAdded = repo.toggleFavoriteDua(sleepDua.id)
            assertTrue(favAdded)

            // First add -> Added with custom target 7
            val res1 = repo.addDuaToAmalList(sleepDua, dailyTarget = 7, updateIfExists = false)
            assertTrue(res1 is DeenlipiRepository.AddDuaToAmalResult.Added)
            val createdHabit = (res1 as DeenlipiRepository.AddDuaToAmalResult.Added).habit
            assertEquals("before_sleep", createdHabit.sourceDuaId)
            assertEquals(7, createdHabit.dailyTarget)

            // Duplicate add with updateIfExists=false -> AlreadyLinked, no duplicate row created
            val res2 = repo.addDuaToAmalList(sleepDua, dailyTarget = 12, updateIfExists = false)
            assertTrue(res2 is DeenlipiRepository.AddDuaToAmalResult.AlreadyLinked)
            assertEquals(1, repo.habitsFlow.first().count { it.sourceDuaId == "before_sleep" })

            // Update existing linked habit target -> UpdatedTarget, still single row
            val res3 = repo.addDuaToAmalList(sleepDua, dailyTarget = 12, updateIfExists = true)
            assertTrue(res3 is DeenlipiRepository.AddDuaToAmalResult.UpdatedTarget)
            assertEquals(12, repo.habitsFlow.first().first { it.sourceDuaId == "before_sleep" }.dailyTarget)
            assertEquals(1, repo.habitsFlow.first().count { it.sourceDuaId == "before_sleep" })

            // Existing habits preserved
            assertTrue(repo.habitsFlow.first().any { it.title == "দৈনিক কুরআন তিলাওয়াত" })

            // Simulate reload via fresh repository instance pointing to same Room DB
            val reloadedRepo = DeenlipiRepository(db.dao())
            assertTrue(reloadedRepo.favoriteDuasFlow.first().any { it.duaId == "before_sleep" })
            assertEquals(12, reloadedRepo.habitsFlow.first().first { it.sourceDuaId == "before_sleep" }.dailyTarget)

            // Deleting the linked habit never deletes the Dua or Favorite record
            reloadedRepo.deleteHabit(createdHabit.id)
            assertNull(reloadedRepo.habitsFlow.first().firstOrNull { it.sourceDuaId == "before_sleep" })
            assertTrue(reloadedRepo.favoriteDuasFlow.first().any { it.duaId == "before_sleep" })
            assertNotNull(MasnunDuaService.findById("before_sleep"))

            // Backup & Restore round-trip (v12 + v11 backward compatibility)
            reloadedRepo.addDuaToAmalList(MasnunDuaService.findById("leaving_home")!!, dailyTarget = 3)
            val exportedJson = BackupRestoreService.exportBackupJson(db.dao())
            val preview12 = BackupRestoreService.validateAndPreviewBackup(exportedJson)
            assertTrue(preview12.isSuccess)
            assertEquals(AppConfig.BACKUP_SCHEMA_VERSION, preview12.getOrNull()?.payload?.schemaVersion)
            assertTrue(preview12.getOrNull()?.payload?.favoriteDuas?.any { it.duaId == "before_sleep" } == true)
            assertTrue(preview12.getOrNull()?.payload?.habits?.any { it.sourceDuaId == "leaving_home" } == true)

            // Restore into clean state
            BackupRestoreService.applyRestore(db.dao(), preview12.getOrThrow().payload)
            assertTrue(db.dao().getAllFavoriteDuasOnce().any { it.duaId == "before_sleep" })
            assertEquals(3, db.dao().getActiveHabitBySourceDuaId("leaving_home")?.dailyTarget)

            // Backward-compatible v11 backup restore
            val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            val payload11 = DeenlipiBackupPayload(
                schemaVersion = 11,
                settings = AppSettingsEntity(districtId = "dhaka"),
                habits = listOf(HabitEntity(id = "h_v11", title = "তাহাজ্জুদ", dailyTarget = 1))
            )
            val preview11 = BackupRestoreService.validateAndPreviewBackup(
                moshi.adapter(DeenlipiBackupPayload::class.java).toJson(payload11)
            )
            assertTrue(preview11.isSuccess)
            BackupRestoreService.applyRestore(db.dao(), preview11.getOrThrow().payload)
            assertTrue(db.dao().getAllFavoriteDuasOnce().isEmpty())
            assertEquals("তাহাজ্জুদ", db.dao().getAllHabitsOnce().first().title)
        } finally {
            db.close()
        }
    }

    @Test
    fun composeUi_masnunDuaScreen_searchFavoriteDetailsAndAddToAmalWorkInDarkAndNarrowFontScale() {
        var favoriteSet by mutableStateOf(emptySet<String>())
        var linkedHabits by mutableStateOf(emptyList<HabitEntity>())
        var capturedTarget: Int? = null

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.3f)
            ) {
                DeenlipiTheme(darkTheme = true) {
                    Box(
                        modifier = Modifier
                            .width(320.dp)
                            .fillMaxHeight()
                    ) {
                        MasnunDuaScreen(
                            favoriteDuaIds = favoriteSet,
                            habits = linkedHabits,
                            onToggleFavorite = { id ->
                                favoriteSet = if (id in favoriteSet) favoriteSet - id else favoriteSet + id
                            },
                            onAddDuaToAmal = { dua, target, _ ->
                                capturedTarget = target
                                linkedHabits = listOf(
                                    HabitEntity(
                                        id = "h_new",
                                        title = dua.titleBn,
                                        dailyTarget = target,
                                        sourceDuaId = dua.id
                                    )
                                )
                            },
                            onBack = {}
                        )
                    }
                }
            }
        }

        // Search filters down to Sleep Dua
        composeRule.onNodeWithTag("dua_search_input").performTextReplacement("ঘুমানোর")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dua_list").performScrollToNode(hasTestTag("dua_card_before_sleep"))
        composeRule.onNodeWithTag("dua_card_before_sleep").assertIsDisplayed()

        // Toggle favorite
        composeRule.onNodeWithTag("dua_fav_before_sleep").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue("before_sleep" in favoriteSet)

        // Open details modal & close
        composeRule.onNodeWithTag("dua_detail_before_sleep").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("বন্ধ করুন").assertIsDisplayed()
        composeRule.onNodeWithText("বন্ধ করুন").performClick()

        // Open Add-to-Amal modal, reject invalid target 0, then save target 7
        composeRule.onNodeWithTag("dua_add_amal_before_sleep").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dua_target_input").performTextReplacement("0")
        composeRule.onNodeWithTag("dua_confirm_add_amal").performClick()
        composeRule.onNodeWithText("দয়া করে ১ থেকে ৯৯৯ এর মধ্যে একটি সংখ্যা দিন").assertIsDisplayed()

        composeRule.onNodeWithTag("dua_target_preset_7").performClick()
        composeRule.onNodeWithTag("dua_confirm_add_amal").performClick()
        composeRule.waitForIdle()

        assertEquals(7, capturedTarget)
        assertEquals(1, linkedHabits.size)

        // Favorites filter shows favorited Dua; clearing search and checking empty state on garbage query
        composeRule.onNodeWithTag("dua_search_input").performTextReplacement("xyz_unknown_query_123")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dua_empty_state").assertIsDisplayed()
    }

    @Test
    fun composeUi_amalScreenShowsDuaTabAndLifeScreenShowsLinkedHabitBadge() {
        val linkedHabit = HabitEntity(
            id = "h_dua",
            title = "ঘুমানোর দোয়া",
            dailyTarget = 3,
            sourceDuaId = "before_sleep"
        )

        var showLifeHabits by mutableStateOf(false)

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                if (!showLifeHabits) {
                    AmalScreen(
                        state = DeenlipiUiState(habits = listOf(linkedHabit)),
                        selectedSubTab = 3,
                        onSelectSubTab = {},
                        onRecordPrayer = { _, _, _, _, _ -> },
                        onClearPrayerRecord = { _, _ -> },
                        onToggleSunnah = { _, _, _ -> },
                        onToggleAfterPrayerAmal = { _, _, _, _ -> },
                        onSelectDistrict = {},
                        onUpdateSettings = {},
                        onShowToast = {}
                    )
                } else {
                    MyLifeScreen(
                        state = DeenlipiUiState(habits = listOf(linkedHabit)),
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
                }
            }
        }

        // Ibadat subtab 2 directly embeds the Masnun Dua library cleanly
        composeRule.onNodeWithTag("prayer_tab_2").assertIsDisplayed()
        composeRule.onNodeWithTag("dua_list").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("/content/dua", substring = true).fetchSemanticsNodes().isEmpty())

        // Switch to MyLifeScreen Habit subtab (index 4) and verify Dua-linked badge is displayed
        showLifeHabits = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("life_subtab_4").assertIsDisplayed()
        composeRule.onNodeWithText("মাসনূন দোয়া সংযুক্ত").assertIsDisplayed()
    }
}

