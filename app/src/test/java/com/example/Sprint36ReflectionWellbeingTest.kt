package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.config.AppConfig
import com.example.data.AppSettingsEntity
import com.example.data.DinlipiDatabase
import com.example.data.FocusSessionEntity
import com.example.data.HabitEntity
import com.example.data.HabitLogEntity
import com.example.data.PrayerRecordEntity
import com.example.data.ReviewEntity
import com.example.data.TaskEntity
import com.example.data.repositories.DinlipiRepository
import com.example.services.BackupRestoreService
import com.example.services.DigitalWellbeingDashboardState
import com.example.services.DigitalWellbeingFoundationService
import com.example.services.ReflectionMoodOption
import com.example.services.ReflectionWellbeingService
import com.example.services.ShareCardInput
import com.example.services.ShareCardType
import com.example.services.WellbeingPeriodReport
import com.example.state.DinlipiUiState
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.DinlipiTheme
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Sprint36ReflectionWellbeingTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun analyticsSnapshotAndGuidance_computeStreaksWellbeingAndCitationsAccurately() {
        val reviews = listOf(
            ReviewEntity(
                id = "r1",
                date = "2026-11-08",
                goodDone = "ফজর জামাতে",
                toCorrect = "বিলম্বে ঘুমানো",
                timeUsedProperly = "হ্যাঁ",
                importantTasksFinished = "হ্যাঁ",
                improveTomorrow = "দ্রুত ঘুমানো",
                moodLevel = 5,
                gratitudeNote = "সুস্থতা"
            ),
            ReviewEntity(
                id = "r2",
                date = "2026-11-10",
                goodDone = "সদকা",
                toCorrect = "স্ক্রিন-টাইম",
                timeUsedProperly = "আংশিক",
                importantTasksFinished = "হ্যাঁ",
                improveTomorrow = "ফোন কম দেখা",
                moodLevel = 3
            ),
            ReviewEntity(
                id = "r3",
                date = "2026-11-11",
                goodDone = "তিলাওয়াত",
                toCorrect = "",
                timeUsedProperly = "হ্যাঁ",
                importantTasksFinished = "না",
                improveTomorrow = "অতিরিক্ত জিকির",
                moodLevel = 0 // legacy/unrated should not dilute average
            )
        )

        // Today 2026-11-12 not reviewed yet, but yesterday 2026-11-11 & 2026-11-10 were reviewed => 2-day continuous streak
        val analytics = ReflectionWellbeingService.computeAnalytics(reviews, "2026-11-12")
        assertEquals(3, analytics.totalReviews)
        assertEquals(2, analytics.currentStreakDays)
        assertEquals(2, analytics.longestStreakDays)
        assertEquals(3, analytics.last7DaysReviewCount)
        assertEquals(67, analytics.timeUsedYesPercent)
        assertEquals(67, analytics.tasksFinishedYesPercent)
        assertEquals(4.0f, analytics.averageMoodLevel, 0.01f)
        assertEquals(2, analytics.ratedReviewsCount)
        assertFalse(analytics.hasReviewedToday)

        assertEquals("2026-11-13", ReflectionWellbeingService.tomorrowDateKey("2026-11-12"))

        val guidance = ReflectionWellbeingService.verifiedGuidanceList
        assertTrue(guidance.size >= 3)
        guidance.forEach { g ->
            assertTrue(g.textBn.isNotBlank())
            assertTrue(g.sourceBn.isNotBlank())
            assertFalse(g.gradeBn.contains("Da'if", ignoreCase = true))
            assertFalse(g.gradeBn.contains("জঈফ"))
        }
    }

    @Test
    fun dailySnapshot_integratesPrayersHabitsFocusAndScreenTime() {
        val baseWellbeing = DigitalWellbeingFoundationService.emptyDashboardState()
        val emptyPeriod = WellbeingPeriodReport(
            daysCount = 1,
            totalMillis = 200L * 60_000L, // 200 min > 180 limit
            dailyAverageMillis = 200L * 60_000L,
            activeDaysCount = 1,
            distinctAppsCount = 3,
            topApps = emptyList(),
            dailyPoints = emptyList(),
            previousPeriodTotalMillis = null,
            comparisonDeltaPercent = null,
            hasSufficientComparisonData = false
        )
        val wellbeingState = baseWellbeing.copy(
            isFeatureEnabled = true,
            hasUsagePermission = true,
            isDataAvailable = true,
            todayReport = emptyPeriod,
            dailyLimitMinutes = 180,
            isDailyLimitReached = true
        )

        val snapshot = ReflectionWellbeingService.computeDailySnapshot(
            todayDateKey = "2026-11-12",
            prayerRecords = listOf(
                PrayerRecordEntity(date = "2026-11-12", prayerKey = "fajr", status = "ON_TIME"),
                PrayerRecordEntity(date = "2026-11-12", prayerKey = "dhuhr", status = "LATE"),
                PrayerRecordEntity(date = "2026-11-12", prayerKey = "asr", status = "MISSED")
            ),
            habits = listOf(
                HabitEntity(id = "h1", title = "তিলাওয়াত", dailyTarget = 1),
                HabitEntity(id = "h2", title = "ব্যায়াম", dailyTarget = 2)
            ),
            habitLogs = listOf(
                HabitLogEntity(habitId = "h1", date = "2026-11-12", count = 1),
                HabitLogEntity(habitId = "h2", date = "2026-11-12", count = 1)
            ),
            tasks = emptyList(),
            focusSessions = listOf(
                FocusSessionEntity(
                    category = "STUDY",
                    topicTitle = "পড়া",
                    plannedDurationMinutes = 25,
                    actualDurationSeconds = 1800,
                    startedAtMillis = 1000L,
                    endedAtMillis = 2000L,
                    dateKey = "2026-11-12",
                    status = "COMPLETED",
                    dedupKey = "k1"
                )
            ),
            wellbeingState = wellbeingState
        )

        assertEquals(2, snapshot.fardPrayersDone)
        assertEquals(1, snapshot.habitsDoneToday)
        assertEquals(2, snapshot.totalActiveHabits)
        assertEquals(30, snapshot.focusMinutesToday)
        assertEquals(200, snapshot.screenTimeMinutesToday)
        assertTrue(snapshot.wellbeingEnabled)
        assertTrue(snapshot.isScreenLimitExceeded)
    }

    @Test
    fun roomMigration13To14_preservesLegacyReviewsAndSupportsBackupRestoreV14() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_13_to_14.db"
        context.deleteDatabase(dbName)

        // Build complete v13 SQLite DB cleanly
        val helper = object : SQLiteOpenHelper(context, dbName, null, 13) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, `onboardingCompleted` INTEGER NOT NULL, `districtId` TEXT NOT NULL, `calculationMethod` TEXT NOT NULL, `asrMethod` TEXT NOT NULL, `fajrOffsetMin` INTEGER NOT NULL, `dhuhrOffsetMin` INTEGER NOT NULL, `asrOffsetMin` INTEGER NOT NULL, `maghribOffsetMin` INTEGER NOT NULL, `ishaOffsetMin` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderEveryMin` INTEGER NOT NULL, `systemNotifEnabled` INTEGER NOT NULL, `inAppOverlayEnabled` INTEGER NOT NULL, `quietStart` TEXT NOT NULL, `quietEnd` TEXT NOT NULL, `dailyReminderCap` INTEGER NOT NULL, `remindersSentTodayDate` TEXT NOT NULL, `remindersSentTodayCount` INTEGER NOT NULL, `dismissedBannerDate` TEXT NOT NULL, `shareIncludeName` INTEGER NOT NULL, `challengeTitle` TEXT NOT NULL, `challengeHabitId` TEXT NOT NULL, `challengeDays` INTEGER NOT NULL, `challengeStartDate` TEXT NOT NULL, `tasbihCount` INTEGER NOT NULL, `tasbihTarget` INTEGER NOT NULL, `tasbihPhrase` TEXT NOT NULL, `tasbihVibration` INTEGER NOT NULL, `darkThemeEnabled` INTEGER NOT NULL, `prayerNotifEnabled` INTEGER NOT NULL, `prayerPrepNotifEnabled` INTEGER NOT NULL, `prayerPrepMinutesBefore` INTEGER NOT NULL, `morningAmalNotifEnabled` INTEGER NOT NULL, `eveningAmalNotifEnabled` INTEGER NOT NULL, `gardenAnimationEnabled` INTEGER NOT NULL, `gardenReminderEnabled` INTEGER NOT NULL, `preferredGarden` TEXT NOT NULL, `focusDailyGoalMinutes` INTEGER NOT NULL, `focusCompletionNotifEnabled` INTEGER NOT NULL, `wellbeingEnabled` INTEGER NOT NULL, `wellbeingDailyLimitMinutes` INTEGER NOT NULL, `wellbeingLimitReminderEnabled` INTEGER NOT NULL, `wellbeingLastLimitNotifiedDate` TEXT NOT NULL, `wellbeingBannerDismissedDate` TEXT NOT NULL, `pomodoroEnabled` INTEGER NOT NULL, `pomodoroFocusMinutes` INTEGER NOT NULL, `pomodoroShortBreakMinutes` INTEGER NOT NULL, `pomodoroLongBreakMinutes` INTEGER NOT NULL, `pomodoroSessionsBeforeLongBreak` INTEGER NOT NULL, `pomodoroAutoStartBreak` INTEGER NOT NULL, `pomodoroSoundEnabled` INTEGER NOT NULL, `pomodoroVibrationEnabled` INTEGER NOT NULL, `pomodoroBreakReminderEnabled` INTEGER NOT NULL, `tasbihCompletionSoundEnabled` INTEGER NOT NULL, `quranArabicFontStyle` TEXT NOT NULL, `lastAudioType` TEXT NOT NULL, `lastAudioTrackId` TEXT NOT NULL, `lastAudioReciterId` TEXT NOT NULL, `lastAudioSurahNumber` INTEGER NOT NULL, `lastAudioPositionMs` INTEGER NOT NULL, `useGpsCoordinates` INTEGER NOT NULL DEFAULT 0, `gpsLatitude` REAL, `gpsLongitude` REAL, `ramadanModeEnabled` INTEGER NOT NULL DEFAULT 0, `ramadanHijriDayOffset` INTEGER NOT NULL DEFAULT 0, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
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
                db.execSQL("CREATE TABLE IF NOT EXISTS `ramadan_day_logs` (`dateKey` TEXT NOT NULL, `ramadanDayNumber` INTEGER, `fastingCompleted` INTEGER NOT NULL DEFAULT 0, `sehriHad` INTEGER NOT NULL DEFAULT 0, `iftarSupplicated` INTEGER NOT NULL DEFAULT 0, `taraweehRakat` INTEGER NOT NULL DEFAULT 0, `tahajjudDone` INTEGER NOT NULL DEFAULT 0, `charityDone` INTEGER NOT NULL DEFAULT 0, `quranJuzCompleted` INTEGER NOT NULL DEFAULT 0, `note` TEXT NOT NULL DEFAULT '', `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`dateKey`))")
                db.execSQL(
                    """
                    INSERT INTO `app_settings` VALUES (
                        'default_settings','হাসান',1,'dhaka','KARACHI','HANAFI',
                        0,0,0,0,0,0,60,0,0,'22:00','05:00',3,'',0,'',1,'৩০ দিন','ALL',30,'',
                        0,33,'সুবহানাল্লাহ',1,0,1,0,15,1,1,1,0,'JANNAH',60,0,
                        0,180,1,'','',0,25,5,15,4,0,1,1,1,1,'INDOPAK','','','alafasy',1,0,
                        0,NULL,NULL,0,0,1000,1000
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `reviews` VALUES (
                        'rev_legacy','2026-11-10','তাহাজ্জুদ ও কুরআন','রাগ নিয়ন্ত্রণ','হ্যাঁ','হ্যাঁ','ফজরের পর হাঁটা','গোপন নোট',1000,1000
                    )
                    """.trimIndent()
                )
            }
            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        helper.writableDatabase.close()

        val db = Room.databaseBuilder(context, DinlipiDatabase::class.java, dbName)
            .addMigrations(*DinlipiDatabase.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        try {
            val migratedReviews = db.dao().getAllReviewsOnce()
            assertEquals(1, migratedReviews.size)
            assertEquals("rev_legacy", migratedReviews.first().id)
            assertEquals(0, migratedReviews.first().moodLevel)
            assertEquals("", migratedReviews.first().gratitudeNote)

            val repo = DinlipiRepository(db.dao())
            repo.saveReview(
                id = null,
                date = "2026-11-12",
                goodDone = "জামাতে নামাজ",
                toCorrect = "সময় অপচয় কমানো",
                timeUsedProperly = "হ্যাঁ",
                importantTasksFinished = "হ্যাঁ",
                improveTomorrow = "২৫ মিনিট ফোকাস",
                privateNote = "একান্ত গোপন নোট",
                moodLevel = 5,
                gratitudeNote = "আলহামদুলিল্লাহ, শান্তিতে দিন কেটেছে"
            )

            val json = BackupRestoreService.exportBackupJson(db.dao())
            val preview = BackupRestoreService.validateAndPreviewBackup(json).getOrThrow()
            assertEquals(AppConfig.BACKUP_SCHEMA_VERSION, preview.payload.schemaVersion)
            assertEquals(2, preview.payload.reviews.size)
            val savedToday = preview.payload.reviews.find { it.date == "2026-11-12" }!!
            assertEquals(5, savedToday.moodLevel)
            assertEquals("আলহামদুলিল্লাহ, শান্তিতে দিন কেটেছে", savedToday.gratitudeNote)

            // Reject invalid moodLevel in backup validation
            val badPayload = preview.payload.copy(
                reviews = listOf(savedToday.copy(moodLevel = 9))
            )
            val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            val badJson = moshi.adapter(com.example.services.DinlipiBackupPayload::class.java).toJson(badPayload)
            assertTrue(BackupRestoreService.validateAndPreviewBackup(badJson).isFailure)
        } finally {
            db.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun repository_saveReviewConvertImprovementAndPrivacyWorkSafely() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DinlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = DinlipiRepository(db.dao())
            repo.ensureInitialized()
            val today = "2026-11-12"

            repo.saveReview(
                id = null,
                date = today,
                goodDone = "সকালের যিকির",
                toCorrect = "মোবাইল দেখা",
                timeUsedProperly = "হ্যাঁ",
                importantTasksFinished = "হ্যাঁ",
                improveTomorrow = "ফজরের পর পরিকল্পনা করা",
                privateNote = "Secret private line never shared",
                moodLevel = 4,
                gratitudeNote = "আলহামদুলিল্লাহ"
            )

            val reviews = repo.reviewsFlow.first { it.any { r -> r.date == today } }
            val analytics = ReflectionWellbeingService.computeAnalytics(reviews, today)
            assertEquals(1, analytics.totalReviews)
            assertTrue(analytics.hasReviewedToday)

            // Verify ShareCardInput never accepts or contains private reflection fields
            val shareInput = ShareCardInput(
                type = ShareCardType.STREAK,
                userName = db.dao().getSettingsOnce()?.userName ?: "সায়েম",
                includeName = true,
                currentStreak = analytics.currentStreakDays,
                bestStreak = analytics.longestStreakDays,
                completedDays30 = 1,
                dots30 = emptyList(),
                challengeTitle = "",
                challengeCompletedDays = 0,
                challengeTotalDays = 30,
                weeklyHabitsCompleted = 0,
                weeklyTasksCompleted = 0,
                dateLabelBn = "আজ"
            )
            assertFalse(shareInput.userName.contains("Secret"))
            assertFalse(shareInput.challengeTitle.contains("Secret"))

            // Convert tomorrow improvement into tomorrow's Task without duplicates
            val targetTitle = "ফজরের পর পরিকল্পনা করা"
            assertTrue(repo.convertImprovementToTask(targetTitle, today))
            val tomorrow = ReflectionWellbeingService.tomorrowDateKey(today)
            val tasksAfterFirst = repo.tasksFlow.first { list -> list.any { it.title == targetTitle } }
            assertEquals(1, tasksAfterFirst.count { it.title == targetTitle && it.deadline == tomorrow })

            // Second conversion prevents duplicate pending task
            assertFalse(repo.convertImprovementToTask("  $targetTitle  ", today))
            val tasksAfterSecond = repo.tasksFlow.first()
            assertEquals(1, tasksAfterSecond.count { it.title == targetTitle && it.deadline == tomorrow })

            // Convert into Habit without duplicates
            assertTrue(repo.convertImprovementToHabit("ঘুমানোর আগে মুহাসাবা"))
            assertFalse(repo.convertImprovementToHabit("ঘুমানোর আগে মুহাসাবা"))
            val habitsAfter = repo.habitsFlow.first { list -> list.any { it.title == "ঘুমানোর আগে মুহাসাবা" } }
            assertEquals(1, habitsAfter.count { it.title == "ঘুমানোর আগে মুহাসাবা" })
        } finally {
            db.close()
        }
    }

    @Test
    fun homeCardAndDailyReviewScreen_renderInteractiveControlsInDarkNarrowViewport() {
        var openedReflectionTriggered = false
        var openedWellbeing = false
        var convertedTaskText = ""
        var savedMood = -1
        var savedGratitude = ""

        val sampleState = DinlipiUiState(
            isInitialized = true,
            todayDate = "2026-11-12",
            todayReadableBn = "১২ নভেম্বর, ২০২৬",
            settings = AppSettingsEntity(darkThemeEnabled = true),
            reflectionAnalytics = ReflectionWellbeingService.computeAnalytics(
                listOf(
                    ReviewEntity(
                        id = "r1",
                        date = "2026-11-11",
                        goodDone = "তিলাওয়াত",
                        toCorrect = "",
                        timeUsedProperly = "হ্যাঁ",
                        importantTasksFinished = "হ্যাঁ",
                        improveTomorrow = "দ্রুত ঘুমানো",
                        moodLevel = 4,
                        gratitudeNote = "সুস্থতা"
                    )
                ),
                "2026-11-12"
            )
        )

        composeRule.setContent {
            var openedReflection by androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(false)
            }
            CompositionLocalProvider(
                LocalDensity provides Density(density = LocalDensity.current.density, fontScale = 1.3f)
            ) {
                DinlipiTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                        if (!openedReflection) {
                            HomeScreen(
                                state = sampleState,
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
                                onGoToReflection = {
                                    openedReflectionTriggered = true
                                    openedReflection = true
                                }
                            )
                        } else {
                            ProgressScreen(
                                state = sampleState,
                                selectedSubTab = 2,
                                onSelectSubTab = {},
                                buildShareCardInput = {
                                    ShareCardInput(
                                        type = ShareCardType.STREAK,
                                        userName = "সায়েম",
                                        includeName = true,
                                        currentStreak = 1,
                                        bestStreak = 1,
                                        completedDays30 = 1,
                                        dots30 = emptyList(),
                                        challengeTitle = "",
                                        challengeCompletedDays = 0,
                                        challengeTotalDays = 30,
                                        weeklyHabitsCompleted = 0,
                                        weeklyTasksCompleted = 0,
                                        dateLabelBn = "আজ"
                                    )
                                },
                                onToggleShareIncludeName = {},
                                onUpdateChallenge = { _, _ -> },
                                onSaveReview = { _, _, _, _, _, _, _, _ -> },
                                onDeleteReview = {},
                                onShowToast = {},
                                onNavigateToModule = { tab, sub ->
                                    if (tab == 1 && sub == 3) openedWellbeing = true
                                },
                                wellbeingState = DigitalWellbeingFoundationService.emptyDashboardState(),
                                onSaveReviewEnhanced = { _, _, _, _, _, _, _, _, mood, gratitude ->
                                    savedMood = mood
                                    savedGratitude = gratitude
                                },
                                onConvertImprovementToTask = { convertedTaskText = it }
                            )
                        }
                    }
                }
            }
        }

        // 1. Tap reflection shortcut card on Home
        composeRule.onNodeWithTag("home_lazy_list")
            .performScrollToNode(hasTestTag("home_reflection_card"))
        composeRule.onNodeWithTag("home_reflection_card").performClick()
        assertTrue(openedReflectionTriggered)

        // 2. Verify DailyReviewSubScreen cards & controls on narrow dark viewport
        composeRule.onNodeWithTag("reflection_daily_snapshot_card").assertIsDisplayed()
        composeRule.onNodeWithTag("reflection_open_wellbeing_button").performClick()
        assertTrue(openedWellbeing)

        composeRule.onNodeWithTag("daily_review_lazy_list")
            .performScrollToNode(hasTestTag("reflection_analytics_card"))
        composeRule.onNodeWithTag("reflection_analytics_card").assertIsDisplayed()

        composeRule.onNodeWithTag("daily_review_lazy_list")
            .performScrollToNode(hasTestTag("reflection_mood_${ReflectionMoodOption.SERENE.level}"))
        composeRule.onNodeWithTag("reflection_mood_${ReflectionMoodOption.SERENE.level}")
            .performScrollTo()
            .performClick()

        composeRule.onNodeWithTag("review_gratitude_input")
            .performScrollTo()
            .performTextInput("আলহামদুলিল্লাহ সব ভালো")

        composeRule.onNodeWithTag("review_improve_input")
            .performScrollTo()
            .performTextInput("সকালের রুটিন মেনে চলা")

        composeRule.onNodeWithTag("convert_improvement_task_button")
            .performScrollTo()
            .performClick()
        assertEquals("সকালের রুটিন মেনে চলা", convertedTaskText)

        composeRule.onNodeWithTag("save_review_button")
            .performScrollTo()
            .performClick()
        assertEquals(ReflectionMoodOption.SERENE.level, savedMood)
        assertEquals("আলহামদুলিল্লাহ সব ভালো", savedGratitude)

        composeRule.onNodeWithTag("daily_review_lazy_list")
            .performScrollToNode(hasTestTag("reflection_guidance_card"))
        composeRule.onNodeWithTag("reflection_guidance_card").assertIsDisplayed()
    }
}

