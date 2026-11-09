package com.example

import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.data.DeedEntity
import com.example.data.DinlipiDatabase
import com.example.data.GoalEntity
import com.example.data.HabitEntity
import com.example.data.HabitLogEntity
import com.example.data.PrayerRecordEntity
import com.example.data.RoutineEntity
import com.example.data.SunnahRecordEntity
import com.example.data.TaskEntity
import com.example.services.BackupRestoreService
import com.example.services.DinlipiBackupPayload
import com.example.services.PrayerAnalyticsService
import com.example.services.PrayerTimesService
import com.example.services.ReminderService
import com.example.services.StreakAndProgressService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

    @Test
    fun balanceScale_deduplicatesCompletedHabitAndTiltsCorrectly() {
        val today = "2026-11-07"
        val fajrHabit = HabitEntity(id = "h1", title = "ফজরের নামাজ", dailyTarget = 1)
        val habitLogs = listOf(HabitLogEntity(habitId = "h1", date = today, count = 1))

        // Equal counts -> level (0 degrees)
        val equalStatus = StreakAndProgressService.calculateBalanceScale(
            todayDate = today,
            allDeeds = listOf(DeedEntity(date = today, type = "correction", title = "দেরিতে ঘুম")),
            activeHabits = listOf(fajrHabit),
            allHabitLogs = habitLogs
        )
        assertEquals(1, equalStatus.goodCount)
        assertEquals(1, equalStatus.correctionCount)
        assertEquals(0f, equalStatus.tiltDegrees, 0.01f)

        // Adding a manual deed with the exact same title as the completed habit must NOT double-count
        val dedupStatus = StreakAndProgressService.calculateBalanceScale(
            todayDate = today,
            allDeeds = listOf(
                DeedEntity(date = today, type = "good", title = "ফজরের নামাজ"),
                DeedEntity(date = today, type = "good", title = "সদকা করা")
            ),
            activeHabits = listOf(fajrHabit),
            allHabitLogs = habitLogs
        )
        assertEquals(2, dedupStatus.goodCount) // 1 completed habit + 1 unique manual deed
        assertTrue(dedupStatus.tiltDegrees < 0f) // Left pan goes down when good > correction
    }

    @Test
    fun journeyHeart_missedDayNeverErasesPastProgress() {
        val baseCal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.NOVEMBER, 7, 12, 0, 0)
        }
        val nowMillis = baseCal.timeInMillis
        val today = BengaliFormat.todayDateKey(nowMillis)
        val dayMinus2 = BengaliFormat.dateKeyForOffsetDays(-2, nowMillis)
        val dayMinus3 = BengaliFormat.dateKeyForOffsetDays(-3, nowMillis)

        val habit = HabitEntity(id = "h1", title = "ফজরের নামাজ", dailyTarget = 1)
        // Completed 3 days ago and 2 days ago, missed yesterday, completed today
        val logs = listOf(
            HabitLogEntity(habitId = "h1", date = dayMinus3, count = 1),
            HabitLogEntity(habitId = "h1", date = dayMinus2, count = 1),
            HabitLogEntity(habitId = "h1", date = today, count = 1)
        )

        val heart = StreakAndProgressService.calculateJourneyHeart(
            todayDate = today,
            activeHabits = listOf(habit),
            allHabitLogs = logs,
            nowMillis = nowMillis
        )
        assertEquals(3, heart.completedDaysCount)
        assertEquals(1, heart.currentStreak)
        assertEquals(2, heart.bestStreak)
        assertEquals(10, heart.progressPercent)
    }

    @Test
    fun goalProgress_autoCalculatedFromLinkedTasks() {
        val goal = GoalEntity(id = "g1", title = "দ্বীনি শিক্ষা", category = "দ্বীন", manualProgress = 25)
        val tasks = listOf(
            TaskEntity(id = "t1", title = "কাজ ১", deadline = "2026-11-07", goalId = "g1", done = true),
            TaskEntity(id = "t2", title = "কাজ ২", deadline = "2026-11-07", goalId = "g1", done = false)
        )
        val result = StreakAndProgressService.computeGoalsWithProgress(listOf(goal), tasks).first()
        assertEquals(2, result.linkedTaskCount)
        assertEquals(1, result.completedLinkedTaskCount)
        assertEquals(50, result.computedProgressPercent)
    }

    @Test
    fun prayerTimes_dhakaNextPrayerBeforeFajrAndAfterIsha() {
        val settings = AppSettingsEntity(
            districtId = "dhaka",
            calculationMethod = "KARACHI",
            asrMethod = "HANAFI"
        )

        // 03:30 AM Dhaka time -> Next prayer is Fajr
        val beforeFajrCal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.NOVEMBER, 7, 3, 30, 0)
        }
        val scheduleMorning = PrayerTimesService.getPrayerSchedule(settings, beforeFajrCal.timeInMillis)
        assertEquals("ফজর", scheduleMorning.nextPrayerNameBn)
        assertTrue(scheduleMorning.countdownSeconds > 0)

        // 22:30 PM Dhaka time (after Isha) -> Next prayer rolls over to tomorrow's Fajr
        val afterIshaCal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.NOVEMBER, 7, 22, 30, 0)
        }
        val scheduleNight = PrayerTimesService.getPrayerSchedule(settings, afterIshaCal.timeInMillis)
        assertEquals("ফজর (আগামীকাল)", scheduleNight.nextPrayerNameBn)
        assertTrue(scheduleNight.countdownSeconds > 3600)
    }

    @Test
    fun quietHours_respectsOvernightRange() {
        val nightCal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.NOVEMBER, 7, 23, 15, 0)
        }
        val dayCal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.NOVEMBER, 7, 14, 0, 0)
        }
        assertTrue(ReminderService.isWithinQuietHours("22:00", "05:00", nightCal.timeInMillis))
        assertFalse(ReminderService.isWithinQuietHours("22:00", "05:00", dayCal.timeInMillis))
    }

    @Test
    fun backupValidation_rejectsInvalidSchemaAndAcceptsValidPayload() {
        val badResult = BackupRestoreService.validateAndPreviewBackup("{ \"schemaVersion\": 999 }")
        assertTrue(badResult.isFailure)

        val validJson = """
            {
              "appName": "Dinlipi",
              "appVersion": "1.0.0",
              "schemaVersion": 1,
              "exportedAtMillis": 1700000000000,
              "exportedDateBn": "৭ নভেম্বর, ২০২৬",
              "settings": { "id": "default_settings", "userName": "আহমেদ" },
              "habits": [{ "id": "h1", "title": "ফজরের নামাজ", "dailyTarget": 1 }]
            }
        """.trimIndent()
        val okResult = BackupRestoreService.validateAndPreviewBackup(validJson)
        assertTrue(okResult.isSuccess)
        assertEquals(1, okResult.getOrThrow().habitsCount)
    }

    @Test
    fun overnightRoutine_backupValidationAndActiveCheck() {
        // Routine spanning midnight (e.g. 23:30 to 00:30) must be accepted by backup validation
        val jsonWithOvernightRoutine = """
            {
              "appName": "Dinlipi",
              "appVersion": "1.0.0",
              "schemaVersion": 1,
              "exportedAtMillis": 1700000000000,
              "exportedDateBn": "৭ নভেম্বর, ২০২৬",
              "settings": { "id": "default_settings", "userName": "আহমেদ" },
              "habits": [{ "id": "h1", "title": "ফজরের নামাজ", "dailyTarget": 1 }],
              "routines": [
                {
                  "id": "r_night",
                  "title": "তাহাজ্জুদ ও কুরআন পাঠ",
                  "startTime": "23:30",
                  "endTime": "00:30",
                  "daysOfWeek": "1,2,3,4,5,6,7",
                  "reminderEnabled": false
                }
              ]
            }
        """.trimIndent()
        val result = BackupRestoreService.validateAndPreviewBackup(jsonWithOvernightRoutine)
        assertTrue("Overnight routine should be valid in backup", result.isSuccess)
        assertEquals(1, result.getOrThrow().routinesCount)

        // Routine active check should handle midnight-crossing correctly
        val overnightRoutine = RoutineEntity(
            id = "r_night",
            title = "তাহাজ্জুদ",
            startTime = "23:30",
            endTime = "00:30"
        )
        assertTrue(overnightRoutine.isCurrentlyActive("23:45"))
        assertTrue(overnightRoutine.isCurrentlyActive("00:15"))
        assertFalse(overnightRoutine.isCurrentlyActive("12:00"))
        assertFalse(overnightRoutine.isCurrentlyActive("22:00"))

        // Standard daytime routine check
        val dayRoutine = RoutineEntity(
            id = "r_day",
            title = "সকালের হাঁটা",
            startTime = "06:00",
            endTime = "07:00"
        )
        assertTrue(dayRoutine.isCurrentlyActive("06:30"))
        assertFalse(dayRoutine.isCurrentlyActive("08:00"))
    }

    @Test
    fun overnightRoutine_rejectsIdenticalStartAndEndTime() {
        val jsonWithZeroDuration = """
            {
              "appName": "Dinlipi",
              "appVersion": "1.0.0",
              "schemaVersion": 1,
              "exportedAtMillis": 1700000000000,
              "exportedDateBn": "৭ নভেম্বর, ২০২৬",
              "settings": { "id": "default_settings" },
              "routines": [
                {
                  "id": "r_bad",
                  "title": "ভুল রুটিন",
                  "startTime": "06:00",
                  "endTime": "06:00"
                }
              ]
            }
        """.trimIndent()
        val result = BackupRestoreService.validateAndPreviewBackup(jsonWithZeroDuration)
        assertTrue("Routines with same start and end time must fail validation", result.isFailure)
    }

    @Test
    fun databaseSafety_migration1To2IsConfigured() {
        assertEquals(1, DinlipiDatabase.MIGRATION_1_2.startVersion)
        assertEquals(2, DinlipiDatabase.MIGRATION_1_2.endVersion)
    }

    @Test
    fun appSettings_darkThemeDefaultsToFalseAndFeatureFlagIsEnabled() {
        val settings = AppSettingsEntity()
        assertFalse(settings.darkThemeEnabled)
        assertTrue(com.example.config.FeatureFlags.DARK_THEME_ENABLED)
    }

    @Test
    fun backupRestore_all11EntitiesFromPreviousVersionArePreserved() {
        // Complete realistic backup payload from version 1 containing all 11 tables
        val fullBackupJson = """
            {
              "appName": "Dinlipi",
              "appVersion": "1.0.0",
              "schemaVersion": 1,
              "exportedAtMillis": 1700000000000,
              "exportedDateBn": "৭ নভেম্বর, ২০২৬",
              "settings": {
                "id": "default_settings",
                "userName": "মুহাম্মদ",
                "districtId": "dhaka",
                "reminderEnabled": true,
                "quietStart": "22:00",
                "quietEnd": "05:00"
              },
              "deeds": [
                { "id": "d1", "date": "2026-11-07", "type": "good", "title": "কুরআন তিলাওয়াত" },
                { "id": "d2", "date": "2026-11-07", "type": "correction", "title": "দেরিতে ঘুমানো" }
              ],
              "habits": [
                { "id": "h1", "title": "ফজরের জামাত", "dailyTarget": 1, "sortOrder": 0 }
              ],
              "habitLogs": [
                { "id": "hl1", "habitId": "h1", "date": "2026-11-07", "count": 1 }
              ],
              "goals": [
                { "id": "g1", "title": "হিফজ রিভিশন", "category": "দ্বীন", "manualProgress": 40 }
              ],
              "tasks": [
                { "id": "t1", "title": "প্যারা ১ রিভিশন", "deadline": "2026-11-07", "priority": "MUST_DO", "goalId": "g1", "done": true }
              ],
              "routines": [
                { "id": "r1", "title": "তাহাজ্জুদ", "startTime": "23:30", "endTime": "00:30", "daysOfWeek": "1,2,3,4,5,6,7", "reminderEnabled": true }
              ],
              "routineLogs": [
                { "id": "rl1", "routineId": "r1", "date": "2026-11-07", "completed": true }
              ],
              "reviews": [
                { "id": "rev1", "date": "2026-11-07", "goodDone": "আলহামদুলিল্লাহ ভালো দিন", "toCorrect": "সময় সচেতনতা", "timeUsedProperly": "হ্যাঁ", "importantTasksFinished": "হ্যাঁ", "improveTomorrow": "সকালে দ্রুত ওঠা" }
              ],
              "savingsGoals": [
                { "id": "sg1", "title": "এতিমখানার সহায়তা", "targetAmount": 5000.0, "donated": false }
              ],
              "savingsDeposits": [
                { "id": "sd1", "savingsGoalId": "sg1", "date": "2026-11-07", "amount": 500.0, "note": "নভেম্বরের প্রথম জমা" }
              ]
            }
        """.trimIndent()

        val previewResult = BackupRestoreService.validateAndPreviewBackup(fullBackupJson)
        assertTrue("Full backup validation must succeed", previewResult.isSuccess)
        val summary = previewResult.getOrThrow()

        assertEquals("মুহাম্মদ", summary.payload.settings.userName)
        assertEquals(2, summary.payload.deeds.size)
        assertEquals(1, summary.habitsCount)
        assertEquals(1, summary.payload.habitLogs.size)
        assertEquals(1, summary.goalsCount)
        assertEquals(1, summary.tasksCount)
        assertEquals(1, summary.routinesCount)
        assertEquals(1, summary.payload.routineLogs.size)
        assertEquals(1, summary.reviewsCount)
        assertEquals(1, summary.savingsCount)
        assertEquals(1, summary.payload.savingsDeposits.size)
    }

    @Test
    fun databaseSafety_migration2To3IsConfigured() {
        assertEquals(2, DinlipiDatabase.MIGRATION_2_3.startVersion)
        assertEquals(3, DinlipiDatabase.MIGRATION_2_3.endVersion)
    }

    @Test
    fun prayerRecord_creationAndEditing_retainsCorrectStatusAndJamaat() {
        val today = "2026-11-08"
        val fajrRecord = PrayerRecordEntity(
            date = today,
            prayerKey = "fajr",
            status = "COMPLETED",
            isJamaat = true
        )
        assertEquals(today, fajrRecord.date)
        assertEquals("fajr", fajrRecord.prayerKey)
        assertEquals("COMPLETED", fajrRecord.status)
        assertTrue(fajrRecord.isJamaat)

        // Editing to alone
        val editedRecord = fajrRecord.copy(isJamaat = false)
        assertEquals("COMPLETED", editedRecord.status)
        assertFalse(editedRecord.isJamaat)

        // Editing to QADA
        val qadaRecord = fajrRecord.copy(status = "QADA", isJamaat = false)
        assertEquals("QADA", qadaRecord.status)
        assertFalse(qadaRecord.isJamaat)
    }

    @Test
    fun prayerRecord_supportsCompletedMissedAndQadaStatuses() {
        val today = "2026-11-08"
        val records = listOf(
            PrayerRecordEntity(date = today, prayerKey = "fajr", status = "COMPLETED", isJamaat = true),
            PrayerRecordEntity(date = today, prayerKey = "dhuhr", status = "COMPLETED", isJamaat = false),
            PrayerRecordEntity(date = today, prayerKey = "asr", status = "QADA", isJamaat = false),
            PrayerRecordEntity(date = today, prayerKey = "maghrib", status = "MISSED", isJamaat = false)
        )
        val overview = PrayerAnalyticsService.calculateDayOverview(today, records, emptyList())
        assertEquals(2, overview.completedCount)
        assertEquals(1, overview.jamaatCount)
        assertEquals(1, overview.qadaCount)
        assertEquals(1, overview.missedCount)
        assertEquals(1, overview.unrecordedCount) // Isha is unrecorded (5 - 4 = 1)
        assertFalse(overview.allObligatoryCompleted)
    }

    @Test
    fun sunnahRecord_strictlySeparatedFromObligatoryPrayerStatistics() {
        val today = "2026-11-08"
        val obligatoryRecords = listOf(
            PrayerRecordEntity(date = today, prayerKey = "fajr", status = "COMPLETED", isJamaat = true),
            PrayerRecordEntity(date = today, prayerKey = "dhuhr", status = "COMPLETED", isJamaat = true),
            PrayerRecordEntity(date = today, prayerKey = "asr", status = "COMPLETED", isJamaat = false),
            PrayerRecordEntity(date = today, prayerKey = "maghrib", status = "COMPLETED", isJamaat = true),
            PrayerRecordEntity(date = today, prayerKey = "isha", status = "COMPLETED", isJamaat = true)
        )
        val sunnahRecords = listOf(
            SunnahRecordEntity(date = today, sunnahKey = "fajr_sunnah", completed = true),
            SunnahRecordEntity(date = today, sunnahKey = "witr", completed = true),
            SunnahRecordEntity(date = today, sunnahKey = "tahajjud", completed = true)
        )

        val overview = PrayerAnalyticsService.calculateDayOverview(today, obligatoryRecords, sunnahRecords)
        // Obligatory prayers count is strictly 5
        assertEquals(5, overview.completedCount)
        assertTrue(overview.allObligatoryCompleted)
        assertEquals(4, overview.jamaatCount)

        // Sunnah count is 3 and does NOT alter obligatory completedCount
        assertEquals(3, overview.sunnahCount)
    }

    @Test
    fun prayerAnalytics_weeklyAndMonthlySummaryCalculation() {
        val today = BengaliFormat.todayDateKey()
        val records = mutableListOf<PrayerRecordEntity>()

        // 7 days of 5 prayers
        val last7Days = BengaliFormat.lastNDates(7)
        last7Days.forEachIndexed { dayIdx, date ->
            PrayerAnalyticsService.OBLIGATORY_PRAYERS.forEach { p ->
                val status = if (dayIdx == 0 && p.key == "fajr") "MISSED" else "COMPLETED"
                records.add(
                    PrayerRecordEntity(
                        date = date,
                        prayerKey = p.key,
                        status = status,
                        isJamaat = (p.key in listOf("fajr", "maghrib", "isha"))
                    )
                )
            }
        }

        val weekly = PrayerAnalyticsService.calculateWeeklySummary(
            baseMillis = System.currentTimeMillis(),
            allRecords = records,
            allSunnahRecords = emptyList()
        )
        assertEquals(35, weekly.totalObligatoryPrayers)
        assertEquals(34, weekly.completedCount)
        assertEquals(1, weekly.missedCount)
        assertTrue(weekly.completionPercentage >= 97)

        val currentMonth = today.substring(0, 7)
        val monthly = PrayerAnalyticsService.calculateMonthlySummary(currentMonth, records)
        assertEquals(34, monthly.totalCompleted)
        assertEquals(1, monthly.totalMissed)
    }

    @Test
    fun backupRestore_includesPrayerAndSunnahRecords() {
        val backupJsonWithPrayers = """
            {
              "appName": "Dinlipi",
              "appVersion": "1.0.0",
              "schemaVersion": 1,
              "exportedAtMillis": 1700000000000,
              "exportedDateBn": "৮ নভেম্বর, ২০২৬",
              "settings": { "id": "default_settings" },
              "prayerRecords": [
                { "id": "pr1", "date": "2026-11-08", "prayerKey": "fajr", "status": "COMPLETED", "isJamaat": true }
              ],
              "sunnahRecords": [
                { "id": "sr1", "date": "2026-11-08", "sunnahKey": "fajr_sunnah", "completed": true }
              ]
            }
        """.trimIndent()

        val previewResult = BackupRestoreService.validateAndPreviewBackup(backupJsonWithPrayers)
        assertTrue("Backup validation with prayer records must succeed", previewResult.isSuccess)
        val summary = previewResult.getOrThrow()
        assertEquals(1, summary.payload.prayerRecords.size)
        assertEquals("fajr", summary.payload.prayerRecords[0].prayerKey)
        assertTrue(summary.payload.prayerRecords[0].isJamaat)
        assertEquals(1, summary.payload.sunnahRecords.size)
    }
}
