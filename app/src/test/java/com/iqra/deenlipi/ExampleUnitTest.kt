package com.iqra.deenlipi

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AfterPrayerAmalLogEntity
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeedEntity
import com.iqra.deenlipi.data.DhikrEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.GoalEntity
import com.iqra.deenlipi.data.HabitEntity
import com.iqra.deenlipi.data.HabitLogEntity
import com.iqra.deenlipi.data.MorningEveningAdhkarLogEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.QuranBookmarkEntity
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.data.QuranHistoryEntity
import com.iqra.deenlipi.data.QuranLastReadEntity
import com.iqra.deenlipi.data.RoutineEntity
import com.iqra.deenlipi.data.SunnahRecordEntity
import com.iqra.deenlipi.data.TasbihSessionEntity
import com.iqra.deenlipi.data.TaskEntity
import com.iqra.deenlipi.services.AfterPrayerAmalService
import com.iqra.deenlipi.services.AmalAvailabilityService
import com.iqra.deenlipi.services.Ayah
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.DeenlipiBackupPayload
import com.iqra.deenlipi.services.IslamicInspirationShareService
import com.iqra.deenlipi.services.JuzMeta
import com.iqra.deenlipi.services.PrayerAnalyticsService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuoteCategory
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.ReminderService
import com.iqra.deenlipi.services.ShareCardTemplate
import com.iqra.deenlipi.services.StreakAndProgressService
import com.iqra.deenlipi.services.SurahDetail
import com.iqra.deenlipi.services.SurahMeta
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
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
              "appName": "Deenlipi",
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
              "appName": "Deenlipi",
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
              "appName": "Deenlipi",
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
        assertEquals(1, DeenlipiDatabase.MIGRATION_1_2.startVersion)
        assertEquals(2, DeenlipiDatabase.MIGRATION_1_2.endVersion)
    }

    @Test
    fun appSettings_darkThemeDefaultsToFalseAndFeatureFlagIsEnabled() {
        val settings = AppSettingsEntity()
        assertFalse(settings.darkThemeEnabled)
        assertTrue(com.iqra.deenlipi.config.FeatureFlags.DARK_THEME_ENABLED)
    }

    @Test
    fun backupRestore_all11EntitiesFromPreviousVersionArePreserved() {
        // Complete realistic backup payload from version 1 containing all 11 tables
        val fullBackupJson = """
            {
              "appName": "Deenlipi",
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
        assertEquals(2, DeenlipiDatabase.MIGRATION_2_3.startVersion)
        assertEquals(3, DeenlipiDatabase.MIGRATION_2_3.endVersion)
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
        val expectedMonthCompleted = records.count { it.date.startsWith(currentMonth) && it.status == "COMPLETED" }
        val expectedMonthMissed = records.count { it.date.startsWith(currentMonth) && it.status == "MISSED" }
        val monthly = PrayerAnalyticsService.calculateMonthlySummary(currentMonth, records)
        assertTrue(monthly.totalCompleted > 0)
        assertEquals(expectedMonthCompleted, monthly.totalCompleted)
        assertEquals(expectedMonthMissed, monthly.totalMissed)
    }

    @Test
    fun backupRestore_includesPrayerAndSunnahRecords() {
        val backupJsonWithPrayers = """
            {
              "appName": "Deenlipi",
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

    @Test
    fun quranDataset_114Surahs_integrityAndTotalAyahsCount() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter<List<SurahMeta>>(
            Types.newParameterizedType(List::class.java, SurahMeta::class.java)
        )

        val metaFile = File("src/main/assets/quran/surahs_meta.json")
        assertTrue("surahs_meta.json must exist in assets", metaFile.exists())

        val surahs = adapter.fromJson(metaFile.readText(Charsets.UTF_8))
        assertNotNull(surahs)
        assertEquals("Must contain exactly 114 Surahs", 114, surahs!!.size)

        val totalAyahs = surahs.sumOf { it.totalAyahs }
        assertEquals("Total Quran Ayahs must be exactly 6,236", 6236, totalAyahs)

        // Verify first and last surah metadata
        val fatiha = surahs.first()
        assertEquals(1, fatiha.number)
        assertEquals("আল-ফাতিহা", fatiha.nameBn)
        assertEquals("سُورَةُ ٱلْفَاتِحَةِ", fatiha.nameAr)
        assertEquals(7, fatiha.totalAyahs)
        assertEquals("Meccan", fatiha.revelationType)

        val naas = surahs.last()
        assertEquals(114, naas.number)
        assertEquals("আন-নাস", naas.nameBn)
        assertEquals(6, naas.totalAyahs)
    }

    @Test
    fun quranDataset_30Juz_boundaryVerification() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter<List<JuzMeta>>(
            Types.newParameterizedType(List::class.java, JuzMeta::class.java)
        )

        val juzFile = File("src/main/assets/quran/juz_meta.json")
        assertTrue("juz_meta.json must exist in assets", juzFile.exists())

        val juzList = adapter.fromJson(juzFile.readText(Charsets.UTF_8))
        assertNotNull(juzList)
        assertEquals("Must contain exactly 30 Juz", 30, juzList!!.size)

        // Juz 1 boundary: Surah 1 Ayah 1 to Surah 2 Ayah 141
        val juz1 = juzList.first()
        assertEquals(1, juz1.juzNumber)
        assertEquals(1, juz1.startSurah)
        assertEquals(1, juz1.startAyah)
        assertEquals(2, juz1.endSurah)
        assertEquals(141, juz1.endAyah)

        // Juz 30 boundary: Surah 78 Ayah 1 to Surah 114 Ayah 6
        val juz30 = juzList.last()
        assertEquals(30, juz30.juzNumber)
        assertEquals(78, juz30.startSurah)
        assertEquals(1, juz30.startAyah)
        assertEquals(114, juz30.endSurah)
        assertEquals(6, juz30.endAyah)
    }

    @Test
    fun quranDataset_surah1_and_surah114_authenticity() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(SurahDetail::class.java)

        val s1File = File("src/main/assets/quran/surahs/1.json")
        assertTrue("1.json must exist", s1File.exists())
        val s1 = adapter.fromJson(s1File.readText(Charsets.UTF_8))
        assertNotNull(s1)
        assertEquals("আল-ফাতিহা", s1!!.nameBn)
        assertEquals(7, s1.ayahs.size)

        // Verify Ayah 1 text authenticity (Bangladeshi Imdadia Hafezi numbering starts at Alhamdulillah)
        val a1 = s1.ayahs[0]
        assertEquals(1, a1.numberInSurah)
        assertTrue(a1.textAr.startsWith("اَلْحَمْدُ"))
        assertTrue(a1.textBn.contains("প্রশংসা"))

        val s114File = File("src/main/assets/quran/surahs/114.json")
        assertTrue("114.json must exist", s114File.exists())
        val s114 = adapter.fromJson(s114File.readText(Charsets.UTF_8))
        assertNotNull(s114)
        assertEquals("আন-নাস", s114!!.nameBn)
        assertEquals(6, s114.ayahs.size)
    }

    @Test
    fun quranAudioUrl_everyAyahFormat() {
        val urlFatiha = QuranService.getAudioUrl(1, 1)
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/001002.mp3", urlFatiha)

        val urlNaas = QuranService.getAudioUrl(114, 6)
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/114006.mp3", urlNaas)
    }

    @Test
    fun quranBookmark_creationAndEditing() {
        val bookmark = QuranBookmarkEntity(
            surahNumber = 2,
            ayahNumber = 255,
            surahNameBn = "আল-বাকারা",
            note = "আয়াতুল কুরসী"
        )
        assertEquals(2, bookmark.surahNumber)
        assertEquals(255, bookmark.ayahNumber)
        assertEquals("আল-বাকারা", bookmark.surahNameBn)
        assertEquals("আয়াতুল কুরসী", bookmark.note)

        val updated = bookmark.copy(note = "প্রতি নামাজের পর পাঠ্য")
        assertEquals("প্রতি নামাজের পর পাঠ্য", updated.note)
    }

    @Test
    fun quranGoalAndKhatam_paceCalculation() {
        val goal30 = QuranGoalEntity(dailyTargetAyahs = 10, khatamTargetDays = 30)
        val dailyNeeded30 = (6236.0 / goal30.khatamTargetDays).toInt()
        assertEquals(207, dailyNeeded30)

        val goal365 = QuranGoalEntity(dailyTargetAyahs = 20, khatamTargetDays = 365)
        val dailyNeeded365 = (6236.0 / goal365.khatamTargetDays).toInt()
        assertEquals(17, dailyNeeded365)
    }

    @Test
    fun backupRestore_includesQuranDataAndMaintainsBackwardCompatibility() {
        // 1. Full payload with Quran data
        val fullJson = """
            {
              "appName": "Deenlipi",
              "appVersion": "1.0.0",
              "schemaVersion": 1,
              "exportedAtMillis": 1700000000000,
              "exportedDateBn": "১০ নভেম্বর, ২০২৬",
              "settings": { "id": "default_settings" },
              "quranBookmarks": [
                {
                  "id": "b1",
                  "surahNumber": 18,
                  "ayahNumber": 1,
                  "surahNameBn": "আল-কাহফ",
                  "note": "শুক্রবার পাঠ্য",
                  "createdAt": 1700000000000
                }
              ],
              "quranHistory": [
                {
                  "id": "h1",
                  "surahNumber": 36,
                  "ayahNumber": 1,
                  "surahNameBn": "ইয়াসীন",
                  "readAt": 1700000000000
                }
              ],
              "quranLastRead": {
                "id": "last_read",
                "surahNumber": 36,
                "ayahNumber": 12,
                "surahNameBn": "ইয়াসীন",
                "surahNameAr": "يس",
                "updatedAt": 1700000000000
              },
              "quranGoal": {
                "id": "default_goal",
                "dailyTargetAyahs": 15,
                "khatamTargetDays": 60,
                "khatamStartDate": "2026-11-10",
                "arabicFontSize": 28.0,
                "bengaliFontSize": 17.0,
                "showTranslation": true,
                "updatedAt": 1700000000000
              }
            }
        """.trimIndent()

        val result = BackupRestoreService.validateAndPreviewBackup(fullJson)
        assertTrue("Full backup with Quran data must validate", result.isSuccess)
        val summary = result.getOrThrow()
        assertEquals(1, summary.payload.quranBookmarks.size)
        assertEquals("আল-কাহফ", summary.payload.quranBookmarks[0].surahNameBn)
        assertEquals("শুক্রবার পাঠ্য", summary.payload.quranBookmarks[0].note)
        assertEquals(1, summary.payload.quranHistory.size)
        assertNotNull(summary.payload.quranLastRead)
        assertEquals(36, summary.payload.quranLastRead?.surahNumber)
        assertNotNull(summary.payload.quranGoal)
        assertEquals(15, summary.payload.quranGoal?.dailyTargetAyahs)

        // 2. Backward compatibility: Old Phase 1 backup without Quran fields must still validate
        val oldJson = """
            {
              "appName": "Deenlipi",
              "appVersion": "1.0.0",
              "schemaVersion": 1,
              "exportedAtMillis": 1700000000000,
              "exportedDateBn": "৭ নভেম্বর, ২০২৬",
              "settings": { "id": "default_settings" },
              "habits": [
                { "id": "default_fajr_habit", "title": "ফজরের নামাজ", "dailyTarget": 1 }
              ]
            }
        """.trimIndent()

        val oldResult = BackupRestoreService.validateAndPreviewBackup(oldJson)
        assertTrue("Old backup without Quran fields must validate seamlessly", oldResult.isSuccess)
        val oldSummary = oldResult.getOrThrow()
        assertTrue(oldSummary.payload.quranBookmarks.isEmpty())
        assertTrue(oldSummary.payload.quranHistory.isEmpty())
        assertEquals(null, oldSummary.payload.quranLastRead)
        assertEquals(null, oldSummary.payload.quranGoal)
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // SPRINT 2.3 TESTS: PRAYER TIME & DAILY AMAL FOUNDATION
    // ─────────────────────────────────────────────────────────────────────────────

    @Test
    fun prayerTimes_computesAccurateSunriseAndDayEpochs() {
        val settings = AppSettingsEntity(districtId = "dhaka")
        val nowMillis = System.currentTimeMillis()
        val schedule = PrayerTimesService.getPrayerSchedule(settings, nowMillis)

        assertNotNull("Sunrise 24-hr time must not be null", schedule.sunriseTime24)
        assertNotNull("Sunrise Bengali 12-hr time must not be null", schedule.sunriseTimeBn12)
        assertTrue("Sunrise 24-hr time must be HH:mm format", schedule.sunriseTime24.matches(Regex("\\d{2}:\\d{2}")))
        assertTrue("Sunrise 12-hr Bengali format must not be blank", schedule.sunriseTimeBn12.isNotBlank())

        val epochs = PrayerTimesService.computeDayPrayerEpochs(nowMillis, settings)
        assertTrue("Fajr must be earlier than sunrise", epochs.fajrEpoch < epochs.sunriseEpoch)
        assertTrue("Sunrise must be earlier than Dhuhr", epochs.sunriseEpoch < epochs.dhuhrEpoch)
        assertTrue("Dhuhr must be earlier than Asr", epochs.dhuhrEpoch < epochs.asrEpoch)
        assertTrue("Asr must be earlier than Maghrib", epochs.asrEpoch < epochs.maghribEpoch)
        assertTrue("Maghrib must be earlier than Isha", epochs.maghribEpoch < epochs.ishaEpoch)
    }

    @Test
    fun prayerTimes_findNearestDistrict_matchesCoordinatesAccurately() {
        // Dhaka coordinates (23.8103, 90.4125)
        val nearestDhaka = PrayerTimesService.findNearestDistrict(23.8103, 90.4125)
        assertEquals("dhaka", nearestDhaka.id)
        assertEquals("ঢাকা", nearestDhaka.nameBn)

        // Chittagong coordinates (22.3569, 91.7832)
        val nearestCtg = PrayerTimesService.findNearestDistrict(22.3569, 91.7832)
        assertEquals("chattogram", nearestCtg.id)
        assertEquals("চট্টগ্রাম", nearestCtg.nameBn)

        // Sylhet coordinates (24.8949, 91.8687)
        val nearestSylhet = PrayerTimesService.findNearestDistrict(24.8949, 91.8687)
        assertEquals("sylhet", nearestSylhet.id)
    }

    @Test
    fun afterPrayerAmal_authenticHadithAdhkarIntegrity() {
        val amals = AfterPrayerAmalService.verifiedAmalList
        assertEquals("Must contain all 12 authentic after-prayer supplications (6 universal + 6 waqt-specific)", 12, amals.size)

        val expectedUniversalIds = listOf(
            "astaghfirullah_salam",
            "ayatul_kursi",
            "tasbih_fatima",
            "muawwidhat",
            "allahumma_ainni",
            "la_ilaha_illallah_wahdahu"
        )
        assertTrue(expectedUniversalIds.all { id -> amals.any { it.id == id } })
        assertTrue(AfterPrayerAmalService.amalsForPrayer("fajr").any { it.id == "fajr_ilman_nafian" })
        assertTrue(AfterPrayerAmalService.amalsForPrayer("dhuhr").any { it.id == "dhuhr_rabbana_taqabbal" })

        amals.forEach { item ->
            assertTrue("ID must not be blank", item.id.isNotBlank())
            assertTrue("Title must not be blank", item.titleBn.isNotBlank())
            assertTrue("Arabic text must not be blank", item.arabicText.isNotBlank())
            assertTrue("Pronunciation must not be blank", item.pronunciationBn.isNotBlank())
            assertTrue("Meaning must not be blank", item.meaningBn.isNotBlank())
            assertTrue("Reference must not be blank", item.referenceBn.isNotBlank())
            assertTrue("Target count must be at least 1", item.targetCount >= 1)
        }

        // Spot-check references
        val salamAmal = amals.first { it.id == "astaghfirullah_salam" }
        assertTrue(salamAmal.referenceBn.contains("মুসলিম") && salamAmal.referenceBn.contains("৫৯১"))
        val kursiAmal = amals.first { it.id == "ayatul_kursi" }
        assertTrue(kursiAmal.referenceBn.contains("৯৮৪৮"))
        val fatimaAmal = amals.first { it.id == "tasbih_fatima" }
        assertTrue(fatimaAmal.referenceBn.contains("৫৯৭"))
    }

    @Test
    fun prayerRecord_personalNote_persistenceAndBackwardCompatibility() {
        val defaultRecord = PrayerRecordEntity(
            prayerKey = "fajr",
            date = "2026-11-11",
            status = "COMPLETED"
        )
        assertEquals("Default personal note must be empty string", "", defaultRecord.note)

        val recordWithNote = defaultRecord.copy(
            note = "মসজিদে প্রথম কাতারে জামাতে আদায় করেছি, আলহামদুলিল্লাহ।"
        )
        assertEquals("Personal note must be correctly retained", "মসজিদে প্রথম কাতারে জামাতে আদায় করেছি, আলহামদুলিল্লাহ।", recordWithNote.note)
    }

    @Test
    fun afterPrayerAmalLog_toggleAndDeduplication() {
        val log = AfterPrayerAmalLogEntity(
            id = "fajr_ayatul_kursi_2026-11-11",
            date = "2026-11-11",
            prayerKey = "fajr",
            amalId = "ayatul_kursi",
            completed = true
        )
        assertEquals("fajr_ayatul_kursi_2026-11-11", log.id)
        assertTrue(log.completed)

        val toggled = log.copy(completed = false)
        assertFalse(toggled.completed)
    }

    @Test
    fun backupRestore_v5_afterPrayerAmalLogs_backwardCompatibility() {
        val v5Json = """
            {
              "appName": "Deenlipi",
              "appVersion": "1.0.0",
              "schemaVersion": 1,
              "exportedAtMillis": 1700000000000,
              "exportedDateBn": "১১ নভেম্বর, ২০২৬",
              "settings": { "id": "default_settings", "prayerNotifEnabled": true, "morningAmalNotifEnabled": true },
              "afterPrayerAmalLogs": [
                {
                  "id": "fajr_ayatul_kursi_2026-11-11",
                  "date": "2026-11-11",
                  "prayerKey": "fajr",
                  "amalId": "ayatul_kursi",
                  "completed": true,
                  "completedAt": 1700000000000
                }
              ]
            }
        """.trimIndent()

        val result = BackupRestoreService.validateAndPreviewBackup(v5Json)
        assertTrue("Backup with After-Prayer Amal logs must validate", result.isSuccess)
        val summary = result.getOrThrow()
        assertEquals(1, summary.payload.afterPrayerAmalLogs.size)
        assertEquals("ayatul_kursi", summary.payload.afterPrayerAmalLogs[0].amalId)
        assertTrue(summary.payload.afterPrayerAmalLogs[0].completed)

        // Old JSON without afterPrayerAmalLogs defaults to empty list
        val oldJson = """
            {
              "appName": "Deenlipi",
              "appVersion": "1.0.0",
              "schemaVersion": 1,
              "exportedAtMillis": 1700000000000,
              "exportedDateBn": "১১ নভেম্বর, ২০২৬",
              "settings": { "id": "default_settings" }
            }
        """.trimIndent()
        val oldResult = BackupRestoreService.validateAndPreviewBackup(oldJson)
        assertTrue("Old backup without afterPrayerAmalLogs must validate", oldResult.isSuccess)
        val oldSummary = oldResult.getOrThrow()
        assertTrue("After-prayer amal logs must default to empty", oldSummary.payload.afterPrayerAmalLogs.isEmpty())
    }

    // --- Sprint 2.4 Tests ---

    @Test
    fun amalAvailabilityService_morningAdhkarWindowRules() {
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone)

        // 06:00 AM - inside morning window (04:00 - 13:00)
        cal.set(Calendar.HOUR_OF_DAY, 6)
        cal.set(Calendar.MINUTE, 30)
        val morningResult = AmalAvailabilityService.isMorningAdhkarAvailable(cal.timeInMillis)
        assertTrue("Morning adhkar should be available at 06:30", morningResult.isAvailable)

        // 14:00 (02:00 PM) - outside morning window
        cal.set(Calendar.HOUR_OF_DAY, 14)
        val afternoonResult = AmalAvailabilityService.isMorningAdhkarAvailable(cal.timeInMillis)
        assertFalse("Morning adhkar should NOT be available at 14:00", afternoonResult.isAvailable)
        assertEquals(AmalAvailabilityService.UNAVAILABLE_MESSAGE_BN, afternoonResult.reasonBn)
    }

    @Test
    fun amalAvailabilityService_eveningAdhkarWindowRules() {
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone)

        // 17:00 (05:00 PM) - inside evening window (15:00 - 24:00)
        cal.set(Calendar.HOUR_OF_DAY, 17)
        val eveningResult = AmalAvailabilityService.isEveningAdhkarAvailable(cal.timeInMillis)
        assertTrue("Evening adhkar should be available at 17:00", eveningResult.isAvailable)

        // 10:00 AM - outside evening window
        cal.set(Calendar.HOUR_OF_DAY, 10)
        val morningResult = AmalAvailabilityService.isEveningAdhkarAvailable(cal.timeInMillis)
        assertFalse("Evening adhkar should NOT be available at 10:00", morningResult.isAvailable)
        assertEquals(AmalAvailabilityService.UNAVAILABLE_MESSAGE_BN, morningResult.reasonBn)
    }

    @Test
    fun digitalTasbih2_switchingDhikrsMaintainsIndependentSessions() {
        // Dhikr 1: Subhanallah
        val dhikr1 = DhikrEntity(
            id = "d1",
            nameBn = "সুবহানাল্লাহ",
            currentCount = 33,
            targetCount = 33
        )
        // Dhikr 2: Alhamdulillah
        val dhikr2 = DhikrEntity(
            id = "d2",
            nameBn = "আলহামদুলিল্লাহ",
            currentCount = 0,
            targetCount = 33
        )

        // Verify independent counts
        assertEquals(33, dhikr1.currentCount)
        assertEquals(0, dhikr2.currentCount)

        // Increment Dhikr 2
        val updatedDhikr2 = dhikr2.copy(currentCount = dhikr2.currentCount + 1)
        assertEquals(1, updatedDhikr2.currentCount)
        assertEquals(33, dhikr1.currentCount) // Dhikr 1 is untouched

        // Decrement (undo) Dhikr 2
        val undoneDhikr2 = updatedDhikr2.copy(currentCount = (updatedDhikr2.currentCount - 1).coerceAtLeast(0))
        assertEquals(0, undoneDhikr2.currentCount)

        // Undo cannot go below 0
        val minZeroDhikr2 = undoneDhikr2.copy(currentCount = (undoneDhikr2.currentCount - 1).coerceAtLeast(0))
        assertEquals(0, minZeroDhikr2.currentCount)
    }

    @Test
    fun tasbihSessionEntity_recordsCompletedTargetAccurately() {
        val session = TasbihSessionEntity(
            id = "sess_1",
            dhikrId = "d1",
            dhikrNameBn = "সুবহানাল্লাহ",
            date = "2026-11-11",
            count = 33,
            target = 33
        )
        assertEquals("d1", session.dhikrId)
        assertEquals(33, session.count)
        assertEquals(33, session.target)
        assertEquals("2026-11-11", session.date)
    }

    @Test
    fun islamicInspirationShareService_quotesIntegrityAndTemplates() {
        val quotes = IslamicInspirationShareService.curatedQuotes
        assertTrue("Curated quotes list must not be empty", quotes.isNotEmpty())

        // Every quote must have non-blank bengali text and source
        for (q in quotes) {
            assertTrue("Quote text must not be blank", q.bengaliText.isNotBlank())
            assertTrue("Quote source must not be blank", q.sourceBn.isNotBlank())
            assertNotNull("Category must be defined", q.category)

            if (q.category == QuoteCategory.QURAN) {
                assertTrue("Quran quote source must cite Surah", q.sourceBn.contains("সূরা"))
            } else if (q.category == QuoteCategory.HADITH) {
                assertTrue("Hadith quote source must cite Hadith collection",
                    q.sourceBn.contains("বুখারী") || q.sourceBn.contains("মুসলিম") || q.sourceBn.contains("দাউদ") || q.sourceBn.contains("তিরমিযী")
                )
            } else if (q.category == QuoteCategory.REFLECTION) {
                assertTrue("Reflection must be clearly labeled as Deenlipi thought", q.sourceBn.contains("দ্বীনলিপি"))
            }
        }

        // Must have all 5 design templates
        val templates = ShareCardTemplate.values()
        assertEquals(5, templates.size)
        assertTrue(templates.any { it == ShareCardTemplate.EMERALD_GOLD })
        assertTrue(templates.any { it == ShareCardTemplate.WARM_CREAM })
        assertTrue(templates.any { it == ShareCardTemplate.DARK_CALLIGRAPHY })
        assertTrue(templates.any { it == ShareCardTemplate.GEOMETRIC })
        assertTrue(templates.any { it == ShareCardTemplate.DAWN_GRADIENT })
    }

    @Test
    fun backupRestore_v6BackwardCompatibility() {
        // v6 Backup JSON with dhikrs, tasbihSessions, and morningEveningAdhkarLogs
        val v6Json = """
            {
              "appName": "Deenlipi",
              "appVersion": "2.4.0",
              "schemaVersion": 6,
              "exportedAtMillis": 1700000000000,
              "exportedDateBn": "১১ নভেম্বর, ২০২৬",
              "settings": { "id": "default_settings" },
              "dhikrs": [
                {
                  "id": "dhikr_1",
                  "nameBn": "সুবহানাল্লাহ",
                  "arabicText": "سُبْحَانَ اللَّهِ",
                  "targetCount": 33,
                  "currentCount": 10
                }
              ],
              "tasbihSessions": [
                {
                  "id": "sess_1",
                  "dhikrId": "dhikr_1",
                  "dhikrNameBn": "সুবহানাল্লাহ",
                  "date": "2026-11-11",
                  "count": 33,
                  "target": 33
                }
              ],
              "morningEveningAdhkarLogs": [
                {
                  "id": "log_1",
                  "date": "2026-11-11",
                  "period": "MORNING",
                  "adhkarId": "sayyidul_istighfar",
                  "completed": true
                }
              ]
            }
        """.trimIndent()

        val result = BackupRestoreService.validateAndPreviewBackup(v6Json)
        assertTrue("v6 backup must validate successfully", result.isSuccess)
        val summary = result.getOrThrow()
        assertEquals(1, summary.payload.dhikrs.size)
        assertEquals("সুবহানাল্লাহ", summary.payload.dhikrs[0].nameBn)
        assertEquals(1, summary.payload.tasbihSessions.size)
        assertEquals(33, summary.payload.tasbihSessions[0].count)
        assertEquals(1, summary.payload.morningEveningAdhkarLogs.size)
        assertEquals("MORNING", summary.payload.morningEveningAdhkarLogs[0].period)
    }
}
