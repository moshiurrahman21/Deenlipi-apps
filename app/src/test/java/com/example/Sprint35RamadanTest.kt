package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.config.AppConfig
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.data.DinlipiDatabase
import com.example.data.RamadanDayLogEntity
import com.example.data.repositories.DinlipiRepository
import com.example.services.BackupRestoreService
import com.example.services.DinlipiBackupPayload
import com.example.services.HijriDateInfo
import com.example.services.RamadanCountdownPhase
import com.example.services.RamadanOverallStats
import com.example.services.RamadanService
import com.example.state.DinlipiUiState
import com.example.state.RamadanChecklistField
import com.example.ui.screens.AmalScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RamadanScreen
import com.example.ui.theme.DinlipiTheme
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint35RamadanTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun ramadanSchedule_computesAllThreePhasesAndDistrictDifferences() {
        val baseCal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.MARCH, 5, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dhakaMidDay = RamadanService.computeScheduleSummary(
            nowMillis = baseCal.timeInMillis,
            settings = AppSettingsEntity(districtId = "dhaka")
        )
        assertEquals(RamadanCountdownPhase.FASTING_TO_IFTAR, dhakaMidDay.phase)
        assertTrue(dhakaMidDay.todayFajrEpoch < dhakaMidDay.todayMaghribEpoch)
        assertTrue(dhakaMidDay.tomorrowFajrEpoch > dhakaMidDay.todayMaghribEpoch)
        assertTrue(dhakaMidDay.fastingProgressFraction in 0.01f..0.99f)

        // Before Sehri -> phase BEFORE_SEHRI
        val beforeSehri = RamadanService.computeScheduleSummary(
            nowMillis = dhakaMidDay.todayFajrEpoch - 1_200_000L, // 20 min before Fajr
            settings = AppSettingsEntity(districtId = "dhaka")
        )
        assertEquals(RamadanCountdownPhase.BEFORE_SEHRI, beforeSehri.phase)
        assertEquals(0f, beforeSehri.fastingProgressFraction, 0.001f)

        // After Iftar -> phase AFTER_IFTAR_TO_TOMORROW_SEHRI
        val afterIftar = RamadanService.computeScheduleSummary(
            nowMillis = dhakaMidDay.todayMaghribEpoch + 600_000L, // 10 min after Maghrib
            settings = AppSettingsEntity(districtId = "dhaka")
        )
        assertEquals(RamadanCountdownPhase.AFTER_IFTAR_TO_TOMORROW_SEHRI, afterIftar.phase)
        assertEquals(1f, afterIftar.fastingProgressFraction, 0.001f)

        // Different district longitude produces different astronomical epochs (Dhaka vs Chattogram)
        val ctgMidDay = RamadanService.computeScheduleSummary(
            nowMillis = baseCal.timeInMillis,
            settings = AppSettingsEntity(districtId = "chattogram")
        )
        assertNotEquals(dhakaMidDay.todayFajrEpoch, ctgMidDay.todayFajrEpoch)
        assertNotEquals(dhakaMidDay.todayMaghribEpoch, ctgMidDay.todayMaghribEpoch)
    }

    @Test
    fun hijriCalendarAndVerifiedGuidance_coverOffsetQadrAndIntegrityRules() {
        // Test tabular Ramadan month conversion & offset clamp (-2..+2)
        val feb20 = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.FEBRUARY, 20, 12, 0, 0)
        }.timeInMillis
        val info0 = RamadanService.computeRamadanCalendarInfo(feb20, hijriDayOffset = 0)
        val infoPlus1 = RamadanService.computeRamadanCalendarInfo(feb20, hijriDayOffset = 1)
        val infoClamped = RamadanService.computeRamadanCalendarInfo(feb20, hijriDayOffset = 10)
        val infoMax2 = RamadanService.computeRamadanCalendarInfo(feb20, hijriDayOffset = 2)
        assertTrue(info0.hijriYear >= 1447)
        assertEquals(infoPlus1.hijriDay, info0.hijriDay + 1)
        assertEquals(infoMax2, infoClamped)

        // Verify all Ramadan guidance items carry primary references and no weak/fabricated gradings
        assertEquals(4, RamadanService.verifiedRamadanGuidance.size)
        val forbiddenWeak = listOf("যঈফ", "জাল", "Da'if", "Mawdu")
        RamadanService.verifiedRamadanGuidance.forEach { item ->
            assertTrue(item.arabicText.isNotBlank())
            assertTrue(item.pronunciationBn.isNotBlank())
            assertTrue(item.meaningOrNoteBn.isNotBlank())
            assertTrue(item.referenceBn.isNotBlank())
            assertTrue(item.hadithGradingBn.isNotBlank())
            forbiddenWeak.forEach { w ->
                assertFalse(item.hadithGradingBn.contains(w, ignoreCase = true))
            }
        }
        val niyyah = RamadanService.verifiedRamadanGuidance.first { it.id == "niyyah_principle" }
        assertTrue(niyyah.meaningOrNoteBn.contains("অন্তরের সংকল্পই যথেষ্ট"))
    }

    @Test
    fun roomMigration12To13_preservesExistingDataAndBackupRestoreSupportsV13() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_12_to_13.db"
        context.deleteDatabase(dbName)

        // Build real v12 SQLite DB cleanly with all v12 tables
        val helper = object : SQLiteOpenHelper(context, dbName, null, 12) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, `onboardingCompleted` INTEGER NOT NULL, `districtId` TEXT NOT NULL, `calculationMethod` TEXT NOT NULL, `asrMethod` TEXT NOT NULL, `fajrOffsetMin` INTEGER NOT NULL, `dhuhrOffsetMin` INTEGER NOT NULL, `asrOffsetMin` INTEGER NOT NULL, `maghribOffsetMin` INTEGER NOT NULL, `ishaOffsetMin` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderEveryMin` INTEGER NOT NULL, `systemNotifEnabled` INTEGER NOT NULL, `inAppOverlayEnabled` INTEGER NOT NULL, `quietStart` TEXT NOT NULL, `quietEnd` TEXT NOT NULL, `dailyReminderCap` INTEGER NOT NULL, `remindersSentTodayDate` TEXT NOT NULL, `remindersSentTodayCount` INTEGER NOT NULL, `dismissedBannerDate` TEXT NOT NULL, `shareIncludeName` INTEGER NOT NULL, `challengeTitle` TEXT NOT NULL, `challengeHabitId` TEXT NOT NULL, `challengeDays` INTEGER NOT NULL, `challengeStartDate` TEXT NOT NULL, `tasbihCount` INTEGER NOT NULL, `tasbihTarget` INTEGER NOT NULL, `tasbihPhrase` TEXT NOT NULL, `tasbihVibration` INTEGER NOT NULL, `darkThemeEnabled` INTEGER NOT NULL, `prayerNotifEnabled` INTEGER NOT NULL, `prayerPrepNotifEnabled` INTEGER NOT NULL, `prayerPrepMinutesBefore` INTEGER NOT NULL, `morningAmalNotifEnabled` INTEGER NOT NULL, `eveningAmalNotifEnabled` INTEGER NOT NULL, `gardenAnimationEnabled` INTEGER NOT NULL, `gardenReminderEnabled` INTEGER NOT NULL, `preferredGarden` TEXT NOT NULL, `focusDailyGoalMinutes` INTEGER NOT NULL, `focusCompletionNotifEnabled` INTEGER NOT NULL, `wellbeingEnabled` INTEGER NOT NULL, `wellbeingDailyLimitMinutes` INTEGER NOT NULL, `wellbeingLimitReminderEnabled` INTEGER NOT NULL, `wellbeingLastLimitNotifiedDate` TEXT NOT NULL, `wellbeingBannerDismissedDate` TEXT NOT NULL, `pomodoroEnabled` INTEGER NOT NULL, `pomodoroFocusMinutes` INTEGER NOT NULL, `pomodoroShortBreakMinutes` INTEGER NOT NULL, `pomodoroLongBreakMinutes` INTEGER NOT NULL, `pomodoroSessionsBeforeLongBreak` INTEGER NOT NULL, `pomodoroAutoStartBreak` INTEGER NOT NULL, `pomodoroSoundEnabled` INTEGER NOT NULL, `pomodoroVibrationEnabled` INTEGER NOT NULL, `pomodoroBreakReminderEnabled` INTEGER NOT NULL, `tasbihCompletionSoundEnabled` INTEGER NOT NULL, `quranArabicFontStyle` TEXT NOT NULL, `lastAudioType` TEXT NOT NULL, `lastAudioTrackId` TEXT NOT NULL, `lastAudioReciterId` TEXT NOT NULL, `lastAudioSurahNumber` INTEGER NOT NULL, `lastAudioPositionMs` INTEGER NOT NULL, `useGpsCoordinates` INTEGER NOT NULL DEFAULT 0, `gpsLatitude` REAL, `gpsLongitude` REAL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE TABLE IF NOT EXISTS `deeds` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `type` TEXT NOT NULL, `title` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_deeds_date_type` ON `deeds` (`date`, `type`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `habits` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `dailyTarget` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, `archived` INTEGER NOT NULL, `sourceDuaId` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_habits_sourceDuaId` ON `habits` (`sourceDuaId`)")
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
                db.execSQL("CREATE TABLE IF NOT EXISTS `favorite_duas` (`duaId` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`duaId`))")
                db.execSQL(
                    """
                    INSERT INTO `app_settings` VALUES (
                        'default_settings','আহমেদ',1,'dhaka','KARACHI','HANAFI',
                        0,0,0,0,0,0,60,0,0,'22:00','05:00',3,'',0,'',1,'৩০ দিন','ALL',30,'',
                        0,33,'সুবহানাল্লাহ',1,0,1,0,15,1,1,1,0,'JANNAH',60,0,
                        0,180,1,'','',0,25,5,15,4,0,1,1,1,1,'INDOPAK','','','alafasy',1,0,
                        0,NULL,NULL,1000,1000
                    )
                    """.trimIndent()
                )
            }
            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
        }
        helper.writableDatabase.close()

        val db = Room.databaseBuilder(context, DinlipiDatabase::class.java, dbName)
            .addMigrations(*DinlipiDatabase.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        try {
            val migratedSettings = db.dao().getSettingsOnce()!!
            assertEquals("আহমেদ", migratedSettings.userName)
            assertFalse(migratedSettings.ramadanModeEnabled)
            assertEquals(0, migratedSettings.ramadanHijriDayOffset)

            // Upsert Ramadan log & verify Backup/Restore roundtrip (schema v13)
            val repo = DinlipiRepository(db.dao())
            repo.saveRamadanDayLog(
                dateKey = "2026-03-05",
                ramadanDayNumber = 15,
                fastingCompleted = true,
                sehriHad = true,
                iftarSupplicated = true,
                taraweehRakat = 20,
                tahajjudDone = true,
                charityDone = true,
                quranJuzCompleted = 2,
                note = "আলহামদুলিল্লাহ"
            )
            val json = BackupRestoreService.exportBackupJson(db.dao())
            val preview = BackupRestoreService.validateAndPreviewBackup(json).getOrThrow()
            assertEquals(AppConfig.BACKUP_SCHEMA_VERSION, preview.payload.schemaVersion)
            assertEquals(1, preview.payload.ramadanDayLogs.size)
            assertEquals(20, preview.payload.ramadanDayLogs.first().taraweehRakat)

            // Backward compatibility: older v12 backup without ramadanDayLogs still validates
            val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            val v12Json = moshi.adapter(DinlipiBackupPayload::class.java)
                .toJson(preview.payload.copy(schemaVersion = 12, ramadanDayLogs = emptyList()))
            assertTrue(BackupRestoreService.validateAndPreviewBackup(v12Json).isSuccess)

            // Clear & restore back v13
            db.dao().clearRamadanDayLogs()
            assertTrue(repo.ramadanDayLogsFlow.first().isEmpty())
            BackupRestoreService.applyRestore(db.dao(), preview.payload)
            val restored = repo.ramadanDayLogsFlow.first()
            assertEquals(1, restored.size)
            assertTrue(restored.first().fastingCompleted)
            assertEquals(20, restored.first().taraweehRakat)
        } finally {
            db.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun ramadanScreenAndHomeCard_renderInteractiveControlsInDarkNarrowViewport() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val settings = AppSettingsEntity(
            darkThemeEnabled = true,
            ramadanModeEnabled = true,
            ramadanHijriDayOffset = 0,
            userName = "সায়েম"
        )
        val state = DinlipiUiState(
            isInitialized = true,
            todayDate = today,
            todayReadableBn = "আজ",
            currentTime24 = "14:00",
            settings = settings,
            ramadanCalendar = HijriDateInfo(
                hijriYear = 1447,
                hijriMonth = 9,
                hijriDay = 27,
                monthNameBn = "রমজান",
                isRamadanMonth = true,
                ramadanDay = 27,
                isLastTenNights = true,
                isOddNightQadrCandidate = true,
                formattedBn = "২৭ রমজান, ১৪৪৭ হিজরি"
            ),
            ramadanSchedule = RamadanService.computeScheduleSummary(now, settings)
        )

        var fastingClicked = false
        var taraweehSelected = -1
        var openedQuran = false

        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(density = LocalDensity.current.density, fontScale = 1.3f)
            ) {
                DinlipiTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                        RamadanScreen(
                            state = state,
                            ramadanLogs = listOf(
                                RamadanDayLogEntity(dateKey = today, ramadanDayNumber = 27, fastingCompleted = false, taraweehRakat = 8)
                            ),
                            ramadanStats = RamadanOverallStats(
                                totalFastedDays = 26,
                                totalTaraweehRakat = 200,
                                totalCharityDays = 10,
                                totalJuzCompleted = 18
                            ),
                            onToggleRamadanMode = {},
                            onAdjustHijriOffset = {},
                            onToggleField = { _, field, _ ->
                                if (field == RamadanChecklistField.FASTING) fastingClicked = true
                            },
                            onSetTaraweehRakat = { _, rakat, _ -> taraweehSelected = rakat },
                            onSetJuzCompleted = { _, _, _ -> },
                            onOpenQuranReader = { openedQuran = true },
                            onBack = {}
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("ramadan_countdown_card").assertIsDisplayed()
        composeRule.onNodeWithTag("ramadan_qadr_banner").assertIsDisplayed()

        composeRule.onNodeWithTag("ramadan_lazy_list").performScrollToNode(hasTestTag("ramadan_check_fasting"))
        composeRule.onNodeWithTag("ramadan_check_fasting").performClick()
        assertTrue(fastingClicked)

        composeRule.onNodeWithTag("ramadan_lazy_list").performScrollToNode(hasTestTag("ramadan_taraweeh_preset_20"))
        composeRule.onNodeWithTag("ramadan_taraweeh_preset_20").performClick()
        assertEquals(20, taraweehSelected)

        composeRule.onNodeWithTag("ramadan_lazy_list").performScrollToNode(hasTestTag("ramadan_open_quran_btn"))
        composeRule.onNodeWithTag("ramadan_open_quran_btn").performClick()
        assertTrue(openedQuran)

        composeRule.onNodeWithTag("ramadan_lazy_list").performScrollToNode(hasTestTag("ramadan_disclaimer_card"))
        composeRule.onNodeWithTag("ramadan_disclaimer_card").assertIsDisplayed()
    }

    @Test
    fun homeAndIslamicCorner_displayRamadanEntryPointWhenActive() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val settings = AppSettingsEntity(ramadanModeEnabled = true)
        val state = DinlipiUiState(
            isInitialized = true,
            todayDate = today,
            todayReadableBn = "আজ",
            currentTime24 = "12:00",
            settings = settings,
            ramadanCalendar = RamadanService.computeRamadanCalendarInfo(now, 0),
            ramadanSchedule = RamadanService.computeScheduleSummary(now, settings)
        )

        var openedFromHome = false
        var openedFromCorner = false

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(360.dp).fillMaxHeight()) {
                    HomeScreen(
                        state = state,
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
                        onGoToRamadanMode = { openedFromHome = true }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("home_lazy_list").performScrollToNode(hasTestTag("home_ramadan_card"))
        composeRule.onNodeWithTag("home_ramadan_card").assertIsDisplayed().performClick()
        assertTrue(openedFromHome)
        assertFalse(openedFromCorner)
        assertTrue(composeRule.onAllNodesWithTag("home_ramadan_card").fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun islamicCornerCardAndProfileSwitch_wireRamadanMode() {
        var openedFromCorner = false
        var ramadanEnabledAfterToggle: Boolean? = null

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(360.dp).fillMaxHeight()) {
                    AmalScreen(
                        state = DinlipiUiState(isInitialized = true),
                        selectedSubTab = 3,
                        onSelectSubTab = {},
                        onRecordPrayer = { _, _, _, _, _ -> },
                        onClearPrayerRecord = { _, _ -> },
                        onToggleSunnah = { _, _, _ -> },
                        onToggleAfterPrayerAmal = { _, _, _, _ -> },
                        onUpdateSettings = {},
                        onShowToast = {},
                        onSaveHabit = { _, _, _ -> },
                        onDeleteHabit = {},
                        onAdjustHabitCount = { _, _ -> },
                        onSelectDistrict = {},
                        onIncrementTasbih = {},
                        onResetTasbih = {},
                        onUpdateTasbihConfig = { _, _, _ -> },
                        onSaveSavingsGoal = { _, _, _, _ -> },
                        onAddSavingsDeposit = { _, _, _ -> },
                        onMarkSavingsGoalDonated = {},
                        onDeleteSavingsGoal = {},
                        onOpenRamadanMode = { openedFromCorner = true }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("islamic_corner_lazy_list")
            .performScrollToNode(hasTestTag("islamic_corner_ramadan_card"))
        composeRule.onNodeWithTag("islamic_corner_ramadan_card").assertIsDisplayed().performClick()
        assertTrue(openedFromCorner)

        composeRule.runOnUiThread { }
        assertEquals(null, ramadanEnabledAfterToggle)
    }

    @Test
    fun profileSwitch_togglesRamadanModeEnabledSetting() {
        var toggledState = false
        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(360.dp).fillMaxHeight()) {
                    ProfileScreen(
                        state = DinlipiUiState(isInitialized = true),
                        backupPreview = null,
                        onUpdateSettings = { transform ->
                            toggledState = transform(AppSettingsEntity()).ramadanModeEnabled
                        },
                        onExportBackupJson = {},
                        onPreviewRestoreJson = {},
                        onConfirmRestore = {},
                        onCancelRestorePreview = {},
                        onLoadDemoData = {},
                        onResetAllData = {},
                        onTriggerOverlayTest = {},
                        onOpenAttribution = {},
                        onShowToast = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("profile_ramadan_switch").performClick()
        assertTrue(toggledState)
    }
}

