package com.iqra.deenlipi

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
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.data.AfterPrayerAmalLogEntity
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.FocusSessionEntity
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.HabitLogEntity
import com.iqra.deenlipi.data.MorningEveningAdhkarLogEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.QuranBookmarkEntity
import com.iqra.deenlipi.data.QuranDailyAyahProgressEntity
import com.iqra.deenlipi.data.ReviewEntity
import com.iqra.deenlipi.data.RoutineEntity
import com.iqra.deenlipi.data.RoutineLogEntity
import com.iqra.deenlipi.data.SunnahRecordEntity
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.AudioContentType
import com.iqra.deenlipi.services.AudioPlaybackUiState
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.DeenlipiAudioCatalog
import com.iqra.deenlipi.services.DeenlipiBackupPayload
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.screens.AudioAttributionScreen
import com.iqra.deenlipi.ui.screens.AudioLibraryScreen
import com.iqra.deenlipi.ui.screens.MiniAudioPlayerBar
import com.iqra.deenlipi.ui.screens.MorningEveningAdhkarScreen
import com.iqra.deenlipi.ui.screens.PrayerTrackerScreen
import com.iqra.deenlipi.ui.screens.ProfileScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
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
class Sprint29RobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun quranAssets_all114Surahs6236Ayahs30JuzAndAudioCatalogIntegrityAreValid() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val surahsMeta = QuranService.getSurahsMeta(context)
        val juzMeta = QuranService.getJuzMeta(context)

        assertEquals(114, surahsMeta.size)
        assertEquals(30, juzMeta.size)

        val catalogValidation = DeenlipiAudioCatalog.validateQuranCatalog(surahsMeta)
        assertTrue("Catalog errors: ${catalogValidation.errors}", catalogValidation.isValid)
        assertEquals(912, catalogValidation.totalEntries)

        var totalAyahsCount = 0
        var expectedGlobalNumber = 1
        var sajdaCount = 0

        surahsMeta.forEachIndexed { idx, meta ->
            val expectedSurahNo = idx + 1
            assertEquals(expectedSurahNo, meta.number)

            val detail = QuranService.loadSurah(context, expectedSurahNo)
            assertNotNull("Missing Surah JSON $expectedSurahNo", detail)
            detail!!
            assertEquals(expectedSurahNo, detail.number)
            assertEquals(meta.totalAyahs, detail.ayahs.size)

            detail.ayahs.forEachIndexed { aIdx, ayah ->
                assertEquals(aIdx + 1, ayah.numberInSurah)
                assertEquals(expectedGlobalNumber, ayah.number)
                expectedGlobalNumber++
                assertTrue("Empty Arabic text at $expectedSurahNo:${ayah.numberInSurah}", ayah.textAr.isNotBlank())
                assertTrue("Empty Bengali text at $expectedSurahNo:${ayah.numberInSurah}", ayah.textBn.isNotBlank())
                assertTrue(ayah.juz in 1..30)
                if (ayah.sajda) sajdaCount++
            }

            // Presentation helper preserves Surah 1:1 & 9:1 untouched while avoiding duplicate Bismillah for 2..114 (excl 9)
            val firstAyahDisplay = QuranService.formatAyahArabicForDisplay(
                surahNumber = detail.number,
                ayahNumberInSurah = 1,
                rawArabicText = detail.ayahs.first().textAr
            )
            assertTrue("First ayah display blank in Surah ${detail.number}", firstAyahDisplay.isNotBlank())
            if (detail.number != 1 && detail.number != 9) {
                assertFalse(
                    "Expected leading Bismillah stripped for display in Surah ${detail.number}",
                    firstAyahDisplay.startsWith("بِسْمِ") || firstAyahDisplay.startsWith("بِّسْمِ")
                )
            }

            totalAyahsCount += detail.ayahs.size
        }

        assertEquals(6236, totalAyahsCount)
        assertEquals(15, sajdaCount)
    }

    @Test
    fun roomMigration_10to11_preservesAllUserRowsAndAppliesGpsDefaults() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "sprint29_mig_10_11_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        try {
            val v10Helper = object : SQLiteOpenHelper(context, dbName, null, 10) {
                override fun onCreate(db: SQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, `onboardingCompleted` INTEGER NOT NULL, `districtId` TEXT NOT NULL, `calculationMethod` TEXT NOT NULL, `asrMethod` TEXT NOT NULL, `fajrOffsetMin` INTEGER NOT NULL, `dhuhrOffsetMin` INTEGER NOT NULL, `asrOffsetMin` INTEGER NOT NULL, `maghribOffsetMin` INTEGER NOT NULL, `ishaOffsetMin` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderEveryMin` INTEGER NOT NULL, `systemNotifEnabled` INTEGER NOT NULL, `inAppOverlayEnabled` INTEGER NOT NULL, `quietStart` TEXT NOT NULL, `quietEnd` TEXT NOT NULL, `dailyReminderCap` INTEGER NOT NULL, `remindersSentTodayDate` TEXT NOT NULL, `remindersSentTodayCount` INTEGER NOT NULL, `dismissedBannerDate` TEXT NOT NULL, `shareIncludeName` INTEGER NOT NULL, `challengeTitle` TEXT NOT NULL, `challengeHabitId` TEXT NOT NULL, `challengeDays` INTEGER NOT NULL, `challengeStartDate` TEXT NOT NULL, `tasbihCount` INTEGER NOT NULL, `tasbihTarget` INTEGER NOT NULL, `tasbihPhrase` TEXT NOT NULL, `tasbihVibration` INTEGER NOT NULL, `darkThemeEnabled` INTEGER NOT NULL, `prayerNotifEnabled` INTEGER NOT NULL, `prayerPrepNotifEnabled` INTEGER NOT NULL, `prayerPrepMinutesBefore` INTEGER NOT NULL, `morningAmalNotifEnabled` INTEGER NOT NULL, `eveningAmalNotifEnabled` INTEGER NOT NULL, `gardenAnimationEnabled` INTEGER NOT NULL, `gardenReminderEnabled` INTEGER NOT NULL, `preferredGarden` TEXT NOT NULL, `focusDailyGoalMinutes` INTEGER NOT NULL, `focusCompletionNotifEnabled` INTEGER NOT NULL, `wellbeingEnabled` INTEGER NOT NULL, `wellbeingDailyLimitMinutes` INTEGER NOT NULL, `wellbeingLimitReminderEnabled` INTEGER NOT NULL, `wellbeingLastLimitNotifiedDate` TEXT NOT NULL, `wellbeingBannerDismissedDate` TEXT NOT NULL, `pomodoroEnabled` INTEGER NOT NULL, `pomodoroFocusMinutes` INTEGER NOT NULL, `pomodoroShortBreakMinutes` INTEGER NOT NULL, `pomodoroLongBreakMinutes` INTEGER NOT NULL, `pomodoroSessionsBeforeLongBreak` INTEGER NOT NULL, `pomodoroAutoStartBreak` INTEGER NOT NULL, `pomodoroSoundEnabled` INTEGER NOT NULL, `pomodoroVibrationEnabled` INTEGER NOT NULL, `pomodoroBreakReminderEnabled` INTEGER NOT NULL, `tasbihCompletionSoundEnabled` INTEGER NOT NULL, `quranArabicFontStyle` TEXT NOT NULL, `lastAudioType` TEXT NOT NULL, `lastAudioTrackId` TEXT NOT NULL, `lastAudioReciterId` TEXT NOT NULL, `lastAudioSurahNumber` INTEGER NOT NULL, `lastAudioPositionMs` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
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
                            'default_settings','হামিদ',1,'sylhet','KARACHI','HANAFI',0,0,0,0,0,
                            0,30,0,1,'22:30','05:00',3,'',0,'',1,'৩০ দিনের চ্যালেঞ্জ','ALL',30,'',
                            0,33,'সুবহানাল্লাহ',1,1,1,0,15,1,1,1,0,'JANNAH',60,0,0,180,1,'','',
                            0,25,5,15,4,0,1,1,1,1,'HAFIZI','QURAN','quran_husary_36','husary',36,42000,1000,2000
                        )
                        """.trimIndent()
                    )
                    db.execSQL("INSERT INTO `quran_bookmarks` VALUES ('bm_v10', 36, 58, 'ইয়াসিন', 'সালামুন কাওলাম', 1500)")
                    db.execSQL("INSERT INTO `focus_sessions` VALUES ('fs_v10','QURAN','তাদাব্বুর',36,1,NULL,25,1500,1000,2500,'2026-11-11','COMPLETED','','dedup_fs_v10',2500)")
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }
            v10Helper.writableDatabase.close()

            val db = Room.databaseBuilder(context, DeenlipiDatabase::class.java, dbName)
                .addMigrations(*DeenlipiDatabase.ALL_MIGRATIONS)
                .allowMainThreadQueries()
                .build()

            try {
                val dao = db.dao()
                val settings = dao.getSettingsOnce()
                assertNotNull(settings)
                assertEquals("হামিদ", settings?.userName)
                assertEquals("sylhet", settings?.districtId)
                assertEquals("HAFIZI", settings?.quranArabicFontStyle)
                assertEquals("husary", settings?.lastAudioReciterId)
                assertEquals(36, settings?.lastAudioSurahNumber)
                assertEquals(42_000L, settings?.lastAudioPositionMs)

                // New Sprint 2.9 GPS columns have non-destructive defaults
                assertEquals(false, settings?.useGpsCoordinates)
                assertNull(settings?.gpsLatitude)
                assertNull(settings?.gpsLongitude)

                assertEquals(1, dao.getAllQuranBookmarksOnce().size)
                assertEquals(1, dao.getAllFocusSessionsOnce().size)
            } finally {
                db.close()
            }
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun repository_concurrentSettingsMutexAndDeduplicatedRestoreWorkSafely() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = db.dao()
            val repo = DeenlipiRepository(dao)
            repo.ensureInitialized()

            // Concurrent audio position updates + UI theme/GPS updates must not overwrite each other's fields
            val audioJob = async(Dispatchers.IO) {
                repeat(10) { idx ->
                    repo.updateSettings {
                        it.copy(
                            lastAudioType = "QURAN",
                            lastAudioTrackId = "quran_alafasy_18",
                            lastAudioPositionMs = (idx + 1) * 5_000L
                        )
                    }
                }
            }
            val gpsJob = async(Dispatchers.Default) {
                repo.updateSettings {
                    it.copy(
                        userName = "তাওহীদ",
                        darkThemeEnabled = true,
                        useGpsCoordinates = true,
                        gpsLatitude = 22.3569,
                        gpsLongitude = 91.7832
                    )
                }
            }
            awaitAll(audioJob, gpsJob)

            val merged = dao.getSettingsOnce()!!
            assertEquals("তাওহীদ", merged.userName)
            assertEquals(true, merged.darkThemeEnabled)
            assertEquals(true, merged.useGpsCoordinates)
            assertEquals(22.3569, merged.gpsLatitude ?: 0.0, 0.0001)
            assertEquals(91.7832, merged.gpsLongitude ?: 0.0, 0.0001)

            // Repeated restore with duplicate unique-key rows must deduplicate without SQLiteConstraintException
            val duplicatePayload = DeenlipiBackupPayload(
                schemaVersion = AppConfig.BACKUP_SCHEMA_VERSION,
                settings = AppSettingsEntity(
                    userName = "রিস্টোর",
                    useGpsCoordinates = true,
                    gpsLatitude = null,
                    gpsLongitude = null
                ),
                habits = listOf(HabitEntity(id = "h1", title = "ফজর", dailyTarget = 1)),
                habitLogs = listOf(
                    HabitLogEntity(id = "hl_1", habitId = "h1", date = "2026-11-11", count = 1),
                    HabitLogEntity(id = "hl_2", habitId = "h1", date = "2026-11-11", count = 2)
                ),
                routines = listOf(RoutineEntity(id = "r1", title = "তিলাওয়াত", startTime = "05:30", endTime = "06:00")),
                routineLogs = listOf(
                    RoutineLogEntity(id = "rl_1", routineId = "r1", date = "2026-11-11", completed = true),
                    RoutineLogEntity(id = "rl_2", routineId = "r1", date = "2026-11-11", completed = false)
                ),
                reviews = listOf(
                    ReviewEntity(id = "rv1", date = "2026-11-11", goodDone = "ক", toCorrect = "খ", timeUsedProperly = "হ্যাঁ", importantTasksFinished = "হ্যাঁ", improveTomorrow = "গ"),
                    ReviewEntity(id = "rv2", date = "2026-11-11", goodDone = "ঘ", toCorrect = "ঙ", timeUsedProperly = "আংশিক", importantTasksFinished = "হ্যাঁ", improveTomorrow = "চ")
                ),
                prayerRecords = listOf(
                    PrayerRecordEntity(id = "pr1", date = "2026-11-11", prayerKey = "fajr", status = "COMPLETED"),
                    PrayerRecordEntity(id = "pr2", date = "2026-11-11", prayerKey = "fajr", status = "QADA")
                ),
                sunnahRecords = listOf(
                    SunnahRecordEntity(id = "sr1", date = "2026-11-11", sunnahKey = "fajr_sunnah", completed = true),
                    SunnahRecordEntity(id = "sr2", date = "2026-11-11", sunnahKey = "fajr_sunnah", completed = false)
                ),
                quranBookmarks = listOf(
                    QuranBookmarkEntity(id = "qb1", surahNumber = 1, ayahNumber = 1, surahNameBn = "আল-ফাতিহা"),
                    QuranBookmarkEntity(id = "qb2", surahNumber = 1, ayahNumber = 1, surahNameBn = "আল-ফাতিহা")
                ),
                afterPrayerAmalLogs = listOf(
                    AfterPrayerAmalLogEntity(id = "ap1", date = "2026-11-11", prayerKey = "fajr", amalId = "ayatul_kursi"),
                    AfterPrayerAmalLogEntity(id = "ap2", date = "2026-11-11", prayerKey = "fajr", amalId = "ayatul_kursi")
                ),
                morningEveningAdhkarLogs = listOf(
                    MorningEveningAdhkarLogEntity(id = "me1", date = "2026-11-11", period = "MORNING", adhkarId = "m1"),
                    MorningEveningAdhkarLogEntity(id = "me2", date = "2026-11-11", period = "MORNING", adhkarId = "m1")
                ),
                focusSessions = listOf(
                    FocusSessionEntity(id = "fs1", category = "QURAN", topicTitle = "কুরআন", plannedDurationMinutes = 25, actualDurationSeconds = 1500, startedAtMillis = 100, endedAtMillis = 1600, dateKey = "2026-11-11", status = "COMPLETED", dedupKey = "same_fs"),
                    FocusSessionEntity(id = "fs2", category = "QURAN", topicTitle = "কুরআন", plannedDurationMinutes = 25, actualDurationSeconds = 1500, startedAtMillis = 100, endedAtMillis = 1600, dateKey = "2026-11-11", status = "COMPLETED", dedupKey = "same_fs")
                ),
                quranDailyAyahProgress = listOf(
                    QuranDailyAyahProgressEntity(id = "qp1", dateKey = "2026-11-11", surahNumber = 2, ayahNumber = 255, progressType = "READ"),
                    QuranDailyAyahProgressEntity(id = "qp2", dateKey = "2026-11-11", surahNumber = 2, ayahNumber = 255, progressType = "READ")
                )
            )

            BackupRestoreService.applyRestore(dao, duplicatePayload)
            BackupRestoreService.applyRestore(dao, duplicatePayload)

            val restoredSettings = dao.getSettingsOnce()!!
            assertEquals("রিস্টোর", restoredSettings.userName)
            // useGpsCoordinates = true without coordinates must be sanitized cleanly on restore
            assertFalse(restoredSettings.useGpsCoordinates)
            assertEquals(1, dao.getAllPrayerRecordsOnce().size)
            assertEquals(1, dao.getAllQuranBookmarksOnce().size)
            assertEquals(1, dao.getAllFocusSessionsOnce().size)
            assertEquals(1, dao.getAllQuranDailyAyahProgressOnce().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun composeUi_audioLibraryErrorRetryAndQuarantinedExclusion() {
        var attributionOpened = false
        var heroRetryClicked = false

        val errorAudioState = AudioPlaybackUiState(
            hasActiveTrack = true,
            contentType = AudioContentType.QURAN_SURAH,
            trackId = "quran_alafasy_18",
            titleBn = "সূরা আল-কাহফ",
            subtitleBn = "শাইখ মিশারি রশিদ আল-আফাসি",
            surahNumber = 18,
            reciterId = "alafasy",
            isPlaying = false,
            errorMessageBn = "নেটওয়ার্ক ত্রুটি"
        )

        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                AudioLibraryScreen(
                    audioState = errorAudioState,
                    preferredReciterId = "alafasy",
                    initialTab = 0,
                    onSelectReciter = {},
                    onPlayQuranSurah = { _, _, _ -> },
                    onPlayNasheed = {},
                    onTogglePlayPause = {},
                    onRetry = { heroRetryClicked = true },
                    onSeekTo = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onOpenSurahInReader = {},
                    onOpenAttribution = { attributionOpened = true },
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("audio_hero_retry_btn").assertIsDisplayed().performClick()
        assertTrue(heroRetryClicked)
        composeRule.onNodeWithTag("audio_attribution_btn").assertIsDisplayed().performClick()
        assertTrue(attributionOpened)
        composeRule.onNodeWithTag("audio_quran_lazy_list").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("audio_tab_nasheed").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun composeUi_audioAttributionScreenAndMiniPlayerRetry_workCleanly() {
        var attributionBackClicked = false
        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                AudioAttributionScreen(onBack = { attributionBackClicked = true })
            }
        }
        composeRule.onNodeWithTag("audio_attribution_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("attribution_compliance_card").assertIsDisplayed()
        composeRule.onNodeWithTag("audio_attribution_list")
            .performScrollToNode(hasTestTag("attribution_quran_text_card"))
        composeRule.onNodeWithTag("attribution_quran_text_card").assertIsDisplayed()
        composeRule.onNodeWithTag("audio_attribution_list")
            .performScrollToNode(hasTestTag("attribution_reciters_card"))
        composeRule.onNodeWithTag("attribution_reciters_card").assertIsDisplayed()
        composeRule.onNodeWithTag("audio_attribution_list")
            .performScrollToNode(hasTestTag("attribution_fonts_card"))
        composeRule.onNodeWithTag("attribution_fonts_card").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("everyayah.com/data", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("spa5k", substring = true).fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("audio_attribution_back_btn").performClick()
        assertTrue(attributionBackClicked)
    }

    @Test
    fun composeUi_miniAudioPlayerBar_triggersRetryOnPlaybackError() {
        var miniRetryClicked = false
        val errorAudioState = AudioPlaybackUiState(
            hasActiveTrack = true,
            contentType = AudioContentType.QURAN_SURAH,
            trackId = "quran_alafasy_18",
            titleBn = "সূরা আল-কাহফ",
            subtitleBn = "শাইখ মিশারি রশিদ আল-আফাসি",
            surahNumber = 18,
            reciterId = "alafasy",
            isPlaying = false,
            errorMessageBn = "নেটওয়ার্ক ত্রুটি"
        )
        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                MiniAudioPlayerBar(
                    audioState = errorAudioState,
                    onOpenAudioLibrary = {},
                    onTogglePlayPause = {},
                    onRetry = { miniRetryClicked = true },
                    onSkipNext = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("mini_audio_play_pause_btn").performClick()
        assertTrue(miniRetryClicked)
    }

    @Test
    fun composeUi_darkMode320dpHighFontScale_profileScreenShowsGpsAndAttribution() {
        var openAttributionCalled = false
        val darkGpsSettings = AppSettingsEntity(
            userName = "সালেহ",
            darkThemeEnabled = true,
            quranArabicFontStyle = "HAFIZI",
            useGpsCoordinates = true,
            gpsLatitude = 23.8103,
            gpsLongitude = 90.4125
        )
        val uiState = DeenlipiUiState(
            isInitialized = true,
            settings = darkGpsSettings
        )

        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                CompositionLocalProvider(LocalDensity provides Density(density = 2f, fontScale = 1.3f)) {
                    Box(modifier = Modifier.width(320.dp)) {
                        ProfileScreen(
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
                            onOpenAttribution = { openAttributionCalled = true },
                            onShowToast = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithTag("profile_lazy_list")
            .performScrollToNode(hasTestTag("profile_attribution_button"))
        composeRule.onNodeWithTag("profile_attribution_button").performClick()
        assertTrue(openAttributionCalled)
    }

    @Test
    fun composeUi_darkMode320dpHighFontScale_adhkarScreenRendersScheherazadeStyle() {
        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                CompositionLocalProvider(LocalDensity provides Density(density = 2f, fontScale = 1.3f)) {
                    Box(modifier = Modifier.width(320.dp)) {
                        MorningEveningAdhkarScreen(
                            initialPeriod = "MORNING",
                            todayDate = "2026-11-11",
                            adhkarLogs = emptyList(),
                            arabicFontStyleId = "HAFIZI",
                            onToggleAdhkar = { _, _, _, _ -> },
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithTag("adhkar_toggle_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun composeUi_darkMode320dp_prayerSettingsTabDisplaysGpsCoordinates() {
        val darkGpsSettings = AppSettingsEntity(
            userName = "সালেহ",
            darkThemeEnabled = true,
            quranArabicFontStyle = "HAFIZI",
            useGpsCoordinates = true,
            gpsLatitude = 23.8103,
            gpsLongitude = 90.4125
        )
        val uiState = DeenlipiUiState(
            isInitialized = true,
            settings = darkGpsSettings,
            prayerSchedule = PrayerTimesService.getPrayerSchedule(darkGpsSettings)
        )
        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                Box(modifier = Modifier.width(320.dp)) {
                    PrayerTrackerScreen(
                        state = uiState,
                        onRecordPrayer = { _, _, _, _, _ -> },
                        onClearPrayerRecord = { _, _ -> },
                        onToggleSunnah = { _, _, _ -> },
                        onToggleAfterPrayerAmal = { _, _, _, _ -> },
                        onSelectDistrict = {},
                        onUpdateSettings = {},
                        onShowToast = {}
                    )
                }
            }
        }
        composeRule.onNodeWithTag("prayer_tracker_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_settings_icon_btn").performClick()
        assertTrue(
            composeRule.onAllNodesWithText("GPS স্থানাঙ্ক:", substring = true).fetchSemanticsNodes().isNotEmpty()
        )
    }
}
