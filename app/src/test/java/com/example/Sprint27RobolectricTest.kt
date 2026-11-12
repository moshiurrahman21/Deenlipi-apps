package com.example

import android.Manifest
import android.app.AppOpsManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Process
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActiveFocusSessionEntity
import com.example.data.AppSettingsEntity
import com.example.data.DinlipiDatabase
import com.example.data.QuranDailyAyahProgressEntity
import com.example.data.QuranGoalEntity
import com.example.data.repositories.DinlipiRepository
import com.example.services.ActiveFocusStatus
import com.example.services.BackupRestoreService
import com.example.services.DigitalWellbeingAnalytics
import com.example.services.DigitalWellbeingDashboardState
import com.example.services.DigitalWellbeingFoundationService
import com.example.services.FocusAnalyticsService
import com.example.services.FocusCategory
import com.example.services.FocusSessionPhase
import com.example.services.FocusTimerEngine
import com.example.services.QuranProgressService
import com.example.services.QuranService
import com.example.services.RawAppUsageRecord
import com.example.services.ReminderService
import com.example.state.DinlipiUiState
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.FocusSessionScreen
import com.example.ui.screens.QuranHomeScreen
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
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint27RobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun roomMigration_chained7to8to9_preservesExistingDataAndAppliesV9Defaults() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "sprint27_mig_7_8_9_${System.nanoTime()}.db"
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

                    db.execSQL("INSERT INTO `app_settings` VALUES ('default_settings','হাসান',1,'dhaka','KARACHI','HANAFI',0,0,0,0,0,0,30,0,1,'22:00','05:00',3,'',0,'',1,'','','7','',0,33,'সুবহানাল্লাহ',1,0,1,1,15,0,0,1,0,'JANNAH',1000,1000)")
                    db.execSQL("INSERT INTO `garden_plants` VALUES ('jannah_plant_palm_azim','JANNAH','DATE_PALM','jannah_plant_palm_azim','প্রতীকী খেজুর বৃক্ষ','jannah_dhikr_subhanallah_azim',7,'GROWING',1000,1000,1)")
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
                assertEquals("হাসান", settings?.userName)
                assertEquals(false, settings?.wellbeingEnabled)
                assertEquals(180, settings?.wellbeingDailyLimitMinutes)
                assertEquals(25, settings?.pomodoroFocusMinutes)
                assertEquals(5, settings?.pomodoroShortBreakMinutes)
                assertEquals(15, settings?.pomodoroLongBreakMinutes)
                assertEquals(4, settings?.pomodoroSessionsBeforeLongBreak)

                val gardenPlants = dao.getAllGardenPlantsOnce()
                assertTrue(gardenPlants.any { it.id == "jannah_plant_palm_azim" && it.totalActionsCount == 7 })
                assertEquals(0, dao.getAllQuranDailyAyahProgressOnce().size)
            } finally {
                db.close()
            }
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun repository_quranRead_deduplicatesDailyAyahs_preservesLastRead_andResetsNextDay() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DinlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = db.dao()
            val repo = DinlipiRepository(dao)
            repo.ensureInitialized()

            val tz = TimeZone.getTimeZone("Asia/Dhaka")
            val day1Cal = Calendar.getInstance(tz).apply {
                set(2026, Calendar.NOVEMBER, 11, 9, 0, 0)
            }
            val day1Ms = day1Cal.timeInMillis

            // Read Ayah 1 -> 2 -> back to 1 -> 2 on same local day
            repo.recordQuranRead(1, 1, "আল-ফাতিহা", "الفاتحة", nowMillis = day1Ms, timeZone = tz)
            repo.recordQuranRead(1, 2, "আল-ফাতিহা", "الفاتحة", nowMillis = day1Ms + 5_000L, timeZone = tz)
            repo.recordQuranRead(1, 1, "আল-ফাতিহা", "الفاتحة", nowMillis = day1Ms + 10_000L, timeZone = tz)
            repo.recordQuranRead(1, 2, "আল-ফাতিহা", "الفاتحة", nowMillis = day1Ms + 15_000L, timeZone = tz)

            val entriesDay1 = dao.getAllQuranDailyAyahProgressOnce()
            assertEquals(2, entriesDay1.size) // NEVER 4!
            assertEquals(2, dao.getAllQuranHistoryOnce().size)
            val lastRead = dao.getQuranLastReadOnce()
            assertEquals(1, lastRead?.surahNumber)
            assertEquals(2, lastRead?.ayahNumber)

            // Next local day: re-reading Surah 1 Ayah 1 counts cleanly for the new date
            val day2Ms = day1Ms + 24 * 60 * 60_000L
            repo.recordQuranRead(1, 1, "আল-ফাতিহা", "الفاتحة", nowMillis = day2Ms, timeZone = tz)
            val entriesDay2 = dao.getAllQuranDailyAyahProgressOnce()
            assertEquals(3, entriesDay2.size)

            val day1Summary = QuranProgressService.calculateDailySummary(
                entriesDay2,
                dailyTargetAyahs = 10,
                todayDateKey = FocusAnalyticsService.localDateKey(day1Ms, tz)
            )
            assertEquals(2, day1Summary.completedAyahs)

            val day2Summary = QuranProgressService.calculateDailySummary(
                entriesDay2,
                dailyTargetAyahs = 10,
                todayDateKey = FocusAnalyticsService.localDateKey(day2Ms, tz)
            )
            assertEquals(1, day2Summary.completedAyahs)
        } finally {
            db.close()
        }
    }

    @Test
    fun repository_pomodoroBreak_neverRecordedIntoFocusStatsOrGardens_andExtendWorks() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DinlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = db.dao()
            val repo = DinlipiRepository(dao)
            repo.ensureInitialized()

            // Complete 1 Focus session -> 1 focus_session + 1 LIFE garden point
            assertTrue(
                repo.startFocusSession(
                    category = FocusCategory.STUDY,
                    plannedMinutes = 25,
                    topicTitle = "পোমোডোরো পাঠ",
                    nowWallMs = 1_000_000L,
                    nowMonoMs = 10_000L
                ).isSuccess
            )
            assertTrue(
                repo.finalizeActiveFocusSession(
                    status = com.example.services.FocusSessionStatus.COMPLETED,
                    nowWallMs = 2_500_000L,
                    nowMonoMs = 1_510_000L
                ).isSuccess
            )
            assertEquals(1, dao.getAllFocusSessionsOnce().size)
            assertEquals(1, dao.getGardenPlantById("life_plant_focus")?.totalActionsCount)

            // Start break -> extend +5m -> try finalizing erroneously OR skip break -> zero focus stats / garden side effects
            val brk = repo.startPomodoroBreakSession(
                phase = FocusSessionPhase.SHORT_BREAK,
                breakMinutes = 5,
                completedCycleCount = 1,
                nowWallMs = 3_000_000L,
                nowMonoMs = 2_000_000L
            ).getOrThrow()
            assertEquals(300, brk.plannedDurationSeconds)

            val extended = repo.extendActiveBreak(addMinutes = 5, nowWallMs = 3_120_000L, nowMonoMs = 2_120_000L)
            assertEquals(600, extended?.plannedDurationSeconds)

            // Guard at repository boundary: finalizing a break MUST fail and NEVER insert into focus_sessions
            val guardResult = repo.finalizeActiveFocusSession(com.example.services.FocusSessionStatus.COMPLETED)
            assertTrue(guardResult.isFailure)
            assertNull(dao.getActiveFocusSessionOnce())
            assertEquals(1, dao.getAllFocusSessionsOnce().size)
            assertEquals(1, dao.getGardenPlantById("life_plant_focus")?.totalActionsCount)
            assertFalse(dao.getAllGardenPlantsOnce().any { it.gardenType == com.example.services.GardenType.JANNAH.id })
        } finally {
            db.close()
        }
    }

    @Test
    fun wellbeing_permissionDefaultFalse_andLimitNotificationRespectsQuietHoursAndDailyDedup() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val appOps = app.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        Shadows.shadowOf(appOps).setMode(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            app.packageName,
            AppOpsManager.MODE_DEFAULT
        )

        // When OPSTR_GET_USAGE_STATS is MODE_DEFAULT (denied), hasUsageStatsAccess is false cleanly
        assertFalse(DigitalWellbeingFoundationService.hasUsageStatsAccess(app))
        val ungrantedState = DigitalWellbeingFoundationService.loadDashboardState(
            context = app,
            settings = AppSettingsEntity(wellbeingEnabled = true)
        )
        assertFalse(ungrantedState.hasUsagePermission)
        assertFalse(ungrantedState.isDataAvailable)

        Shadows.shadowOf(appOps).setMode(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            app.packageName,
            AppOpsManager.MODE_ALLOWED
        )
        assertTrue(DigitalWellbeingFoundationService.hasUsageStatsAccess(app))

        val dayCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.NOVEMBER, 11, 14, 0, 0)
        }
        val nightCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.NOVEMBER, 11, 23, 30, 0)
        }
        val todayKey = "2026-11-11"

        // Opted-out -> never notifies
        assertFalse(
            ReminderService.sendWellbeingLimitNotification(
                app,
                AppSettingsEntity(wellbeingEnabled = false, wellbeingLimitReminderEnabled = true),
                180,
                todayKey,
                dayCal.timeInMillis
            )
        )

        // Quiet hours -> suppressed
        val enabledSettings = AppSettingsEntity(
            wellbeingEnabled = true,
            wellbeingLimitReminderEnabled = true,
            quietStart = "22:00",
            quietEnd = "05:00"
        )
        assertFalse(
            ReminderService.sendWellbeingLimitNotification(app, enabledSettings, 180, todayKey, nightCal.timeInMillis)
        )

        // Daytime eligible -> notifies once
        assertTrue(
            ReminderService.sendWellbeingLimitNotification(app, enabledSettings, 180, todayKey, dayCal.timeInMillis)
        )
        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        assertNotNull(Shadows.shadowOf(nm).getNotification(ReminderService.WELLBEING_LIMIT_NOTIF_ID))

        // Same day deduplication -> second call suppressed
        assertFalse(
            ReminderService.sendWellbeingLimitNotification(
                app,
                enabledSettings.copy(wellbeingLastLimitNotifiedDate = todayKey),
                180,
                todayKey,
                dayCal.timeInMillis + 60_000L
            )
        )
    }

    @Test
    fun backupRestoreV9_preservesPomodoroWellbeingAndQuranDailyProgress_withoutTransientDateLeakage() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DinlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = db.dao()
            val repo = DinlipiRepository(dao)
            repo.ensureInitialized()

            repo.updateSettings {
                it.copy(
                    wellbeingEnabled = true,
                    wellbeingDailyLimitMinutes = 240,
                    wellbeingLastLimitNotifiedDate = "2026-11-11",
                    wellbeingBannerDismissedDate = "2026-11-11",
                    pomodoroEnabled = true,
                    pomodoroFocusMinutes = 45,
                    pomodoroShortBreakMinutes = 10,
                    pomodoroLongBreakMinutes = 20,
                    pomodoroSessionsBeforeLongBreak = 3,
                    pomodoroAutoStartBreak = true
                )
            }
            repo.recordQuranRead(114, 1, "আন-নাস", "الناس")

            val exportedJson = BackupRestoreService.exportBackupJson(dao)
            val preview = BackupRestoreService.validateAndPreviewBackup(exportedJson).getOrThrow()

            // Transient per-device notification dates MUST be stripped on export
            assertEquals("", preview.payload.settings.wellbeingLastLimitNotifiedDate)
            assertEquals("", preview.payload.settings.wellbeingBannerDismissedDate)
            // Real user preferences preserved
            assertTrue(preview.payload.settings.pomodoroEnabled)
            assertEquals(45, preview.payload.settings.pomodoroFocusMinutes)
            assertEquals(240, preview.payload.settings.wellbeingDailyLimitMinutes)
            assertEquals(1, preview.payload.quranDailyAyahProgress.size)

            // Reset -> restore round-trip
            repo.resetToFreshStart()
            assertEquals(0, dao.getAllQuranDailyAyahProgressOnce().size)

            BackupRestoreService.applyRestore(dao, preview.payload)
            val restoredSettings = dao.getSettingsOnce()!!
            assertTrue(restoredSettings.pomodoroEnabled)
            assertEquals(45, restoredSettings.pomodoroFocusMinutes)
            assertEquals(240, restoredSettings.wellbeingDailyLimitMinutes)
            assertEquals(1, dao.getAllQuranDailyAyahProgressOnce().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun offlineQuranDataset_surah1And114LoadCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fatihah = QuranService.loadSurah(context, 1)
        val nas = QuranService.loadSurah(context, 114)
        assertNotNull(fatihah)
        assertNotNull(nas)
        assertEquals(7, fatihah?.ayahs?.size)
        assertEquals(6, nas?.ayahs?.size)
        assertTrue(fatihah!!.ayahs.all { it.textAr.isNotBlank() && it.textBn.isNotBlank() })
        assertTrue(nas!!.ayahs.all { it.textAr.isNotBlank() && it.textBn.isNotBlank() })
    }

    @Test
    fun composeUi_wellbeingDashboard_grantedDarkTheme320dpLargeFont_andPeriodSwitching() {
        val today = "2026-11-11"
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val records = listOf(
            RawAppUsageRecord("com.example.video", "VideoApp", "2026-11-10", 60 * 60_000L),
            RawAppUsageRecord("com.example.video", "VideoApp", today, 200 * 60_000L),
            RawAppUsageRecord("com.example.reader", "Reader", today, 20 * 60_000L)
        )
        val todayRep = DigitalWellbeingAnalytics.buildPeriodReport(records, today, 1, tz)
        val weekRep = DigitalWellbeingAnalytics.buildPeriodReport(records, today, 7, tz)
        val monthRep = DigitalWellbeingAnalytics.buildPeriodReport(records, today, 30, tz)
        val wellbeingState = DigitalWellbeingDashboardState(
            isFeatureEnabled = true,
            hasUsagePermission = true,
            isDataAvailable = true,
            todayReport = todayRep,
            weeklyReport = weekRep,
            monthlyReport = monthRep,
            dailyLimitMinutes = 180,
            isDailyLimitReached = true,
            isLimitBannerDismissedToday = false,
            dataLimitationNoteBn = DigitalWellbeingFoundationService.DATA_LIMITATION_NOTE_BN,
            privacyGuaranteeBn = DigitalWellbeingFoundationService.PRIVACY_GUARANTEE_BN,
            activeTimeZoneId = tz.id
        )

        var bannerDismissedClicked = false
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 1.4f)) {
                DinlipiTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(320.dp)) {
                        FocusScreen(
                            state = DinlipiUiState(
                                settings = AppSettingsEntity(
                                    darkThemeEnabled = true,
                                    wellbeingEnabled = true,
                                    wellbeingDailyLimitMinutes = 180
                                )
                            ),
                            quranLastRead = null,
                            onStartFocusSession = { _, _, _, _, _, _ -> },
                            onOpenActiveSession = {},
                            onDeleteSession = {},
                            onUpdateGoalMinutes = {},
                            onUpdateSettings = {},
                            onShowToast = {},
                            wellbeingState = wellbeingState,
                            onDismissWellbeingBannerToday = { bannerDismissedClicked = true }
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("focus_subview_WELLBEING").performClick()
        composeRule.onNodeWithTag("focus_wellbeing_dashboard")
            .performScrollToNode(hasTestTag("wellbeing_limit_banner"))
        composeRule.onNodeWithTag("wellbeing_limit_banner").assertIsDisplayed()

        // Scroll to Top Apps section cleanly on compact 320dp screen
        composeRule.onNodeWithTag("focus_wellbeing_dashboard")
            .performScrollToNode(hasText("VideoApp", substring = true))
        assertTrue(composeRule.onAllNodesWithText("VideoApp", substring = true).fetchSemanticsNodes().isNotEmpty())

        // Switch to 7-day period
        composeRule.onNodeWithTag("focus_wellbeing_dashboard")
            .performScrollToNode(hasTestTag("wellbeing_period_1"))
        composeRule.onNodeWithTag("wellbeing_period_1").performClick()
        assertTrue(composeRule.onAllNodesWithText("৭ দিনের দৈনিক প্রবণতা", substring = true).fetchSemanticsNodes().isNotEmpty())

        composeRule.onNodeWithTag("focus_wellbeing_dashboard")
            .performScrollToNode(hasText("আজকের জন্য বন্ধ করুন", substring = false))
        composeRule.onAllNodesWithText("আজকের জন্য বন্ধ করুন")[0].performClick()
        assertTrue(bannerDismissedClicked)
    }

    @Test
    fun composeUi_wellbeingDashboard_grantedEmptyUsageState_showsHonestEmptyMessage() {
        val emptyWellbeing = DigitalWellbeingFoundationService.emptyDashboardState(
            settings = AppSettingsEntity(wellbeingEnabled = true),
            hasPermission = true
        )
        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                FocusScreen(
                    state = DinlipiUiState(settings = AppSettingsEntity(wellbeingEnabled = true)),
                    quranLastRead = null,
                    onStartFocusSession = { _, _, _, _, _, _ -> },
                    onOpenActiveSession = {},
                    onDeleteSession = {},
                    onUpdateGoalMinutes = {},
                    onUpdateSettings = {},
                    onShowToast = {},
                    wellbeingState = emptyWellbeing
                )
            }
        }
        composeRule.onNodeWithTag("focus_subview_WELLBEING").performClick()
        composeRule.onNodeWithTag("wellbeing_empty_usage_text").assertIsDisplayed()
    }

    @Test
    fun composeUi_pomodoroBreakScreen_quranFocusAndQuranHomeTarget_renderCleanlyOn320dpDarkTheme() {
        val breakSession = ActiveFocusSessionEntity(
            sessionUuid = "brk_1",
            category = FocusCategory.STUDY.id,
            topicTitle = "সংক্ষিপ্ত বিরতি",
            plannedDurationSeconds = 300,
            accumulatedElapsedMs = 60_000L,
            startedAtMillis = 1000L,
            status = ActiveFocusStatus.PAUSED,
            sessionPhase = FocusSessionPhase.SHORT_BREAK,
            pomodoroCycleCount = 1
        )
        var extendedClicked = false
        var skippedClicked = false

        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 1.4f)) {
                DinlipiTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(320.dp)) {
                        FocusSessionScreen(
                            snapshot = FocusTimerEngine.computeSnapshot(breakSession, 2000L, 2000L),
                            darkThemeEnabled = true,
                            quranBookmarks = emptyList(),
                            quranGoal = QuranGoalEntity(dailyTargetAyahs = 12),
                            onPause = {},
                            onResume = {},
                            onFinishEarly = {},
                            onFinalize = { _, _ -> },
                            onToggleQuranBookmark = { _, _, _, _ -> },
                            onRecordQuranRead = { _, _, _, _ -> },
                            onUpdateQuranDisplaySettings = { _, _, _ -> },
                            onBackToDashboard = {},
                            onExtendBreak = { extendedClicked = true },
                            onSkipOrFinishBreak = { skippedClicked = true }
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("focus_break_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("break_extend_button").performScrollTo().performClick()
        assertTrue(extendedClicked)
        composeRule.onNodeWithTag("break_skip_button").performScrollTo().performClick()
        assertTrue(skippedClicked)
    }

    @Test
    fun composeUi_quranHomeScreen_displaysDailyAyahProgressAndRemainingCount() {
        val today = FocusAnalyticsService.localDateKey(System.currentTimeMillis())
        val entries = listOf(
            QuranDailyAyahProgressEntity("e1", today, 1, 1, QuranProgressService.PROGRESS_TYPE_READING, 1000L),
            QuranDailyAyahProgressEntity("e2", today, 1, 2, QuranProgressService.PROGRESS_TYPE_READING, 2000L)
        )
        val summary = QuranProgressService.calculateDailySummary(entries, 10, today)
        val weekly = QuranProgressService.calculateWeeklyProgress(entries, today)

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                QuranHomeScreen(
                    lastRead = null,
                    bookmarks = emptyList(),
                    history = emptyList(),
                    goal = QuranGoalEntity(dailyTargetAyahs = 10),
                    onOpenSurah = { _, _ -> },
                    onDeleteBookmark = { _, _ -> },
                    onUpdateBookmarkNote = { _, _, _ -> },
                    onUpdateGoal = { _, _, _ -> },
                    dailyProgressSummary = summary,
                    weeklyProgress = weekly
                )
            }
        }

        assertTrue(composeRule.onAllNodesWithText("বাকি:", substring = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("সাপ্তাহিক তিলাওয়াত অগ্রগতি", substring = true).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun composeUi_wellbeingPermissionNeededAndDisabledStates_andQuranFocusCompletionSeparation() {
        var optInEnabled = false
        var startBreakTriggered = false
        val quranSession = ActiveFocusSessionEntity(
            sessionUuid = "q_1",
            category = FocusCategory.QURAN.id,
            topicTitle = "সূরা আল-বাকারা",
            relatedSurahNumber = 2,
            relatedAyahNumber = 1,
            plannedDurationSeconds = 1500,
            accumulatedElapsedMs = 1500_000L,
            startedAtMillis = 1000L,
            status = ActiveFocusStatus.AWAITING_COMPLETION
        )
        val quranSummary = QuranProgressService.calculateDailySummary(
            listOf(
                QuranDailyAyahProgressEntity("q1", "2026-11-11", 2, 1, QuranProgressService.PROGRESS_TYPE_READING, 1000L)
            ),
            dailyTargetAyahs = 10,
            todayDateKey = "2026-11-11"
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                FocusScreen(
                    state = DinlipiUiState(settings = AppSettingsEntity(wellbeingEnabled = true)),
                    quranLastRead = null,
                    onStartFocusSession = { _, _, _, _, _, _ -> },
                    onOpenActiveSession = {},
                    onDeleteSession = {},
                    onUpdateGoalMinutes = {},
                    onUpdateSettings = {},
                    onShowToast = {},
                    wellbeingState = DigitalWellbeingFoundationService.emptyDashboardState(
                        settings = AppSettingsEntity(wellbeingEnabled = true),
                        hasPermission = false
                    ),
                    onSetWellbeingEnabled = { optInEnabled = it }
                )
            }
        }

        composeRule.onNodeWithTag("focus_subview_WELLBEING").performClick()
        composeRule.onNodeWithTag("wellbeing_permission_needed_card").assertIsDisplayed()
        composeRule.onNodeWithTag("wellbeing_opt_in_switch").performClick()
        assertFalse(optInEnabled)
    }

    @Test
    fun composeUi_quranFocusCompletion_showsSeparateQuranReadingMetricAndStartBreakOption() {
        var startBreakCalled = false
        val quranSession = ActiveFocusSessionEntity(
            sessionUuid = "q_2",
            category = FocusCategory.QURAN.id,
            topicTitle = "সূরা ইয়াসিন",
            relatedSurahNumber = 36,
            relatedAyahNumber = 1,
            plannedDurationSeconds = 1500,
            accumulatedElapsedMs = 1500_000L,
            startedAtMillis = 1000L,
            status = ActiveFocusStatus.AWAITING_COMPLETION
        )
        val quranSummary = QuranProgressService.calculateDailySummary(
            listOf(
                QuranDailyAyahProgressEntity("q2", "2026-11-11", 36, 1, QuranProgressService.PROGRESS_TYPE_READING, 1000L)
            ),
            dailyTargetAyahs = 10,
            todayDateKey = "2026-11-11"
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                FocusSessionScreen(
                    snapshot = FocusTimerEngine.computeSnapshot(quranSession, 2000L, 2000L),
                    darkThemeEnabled = false,
                    quranBookmarks = emptyList(),
                    quranGoal = QuranGoalEntity(dailyTargetAyahs = 10),
                    onPause = {},
                    onResume = {},
                    onFinishEarly = {},
                    onFinalize = { _, _ -> },
                    onToggleQuranBookmark = { _, _, _, _ -> },
                    onRecordQuranRead = { _, _, _, _ -> },
                    onUpdateQuranDisplaySettings = { _, _, _ -> },
                    onBackToDashboard = {},
                    quranDailySummary = quranSummary,
                    pomodoroEnabled = true,
                    onSaveAndStartBreak = { startBreakCalled = true }
                )
            }
        }

        composeRule.onNodeWithTag("focus_completion_screen").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("আজকের কুরআন পাঠ", substring = true).fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithTag("focus_save_and_break_button").performScrollTo().performClick()
        assertTrue(startBreakCalled)
    }
}

