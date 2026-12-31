package com.iqra.deenlipi

import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.QuranDailyAyahProgressEntity
import com.iqra.deenlipi.services.ActiveFocusStatus
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.DigitalWellbeingAnalytics
import com.iqra.deenlipi.services.DigitalWellbeingFoundationService
import com.iqra.deenlipi.services.FocusAnalyticsService
import com.iqra.deenlipi.services.FocusCategory
import com.iqra.deenlipi.services.FocusSessionPhase
import com.iqra.deenlipi.services.FocusTimerEngine
import com.iqra.deenlipi.services.QuranProgressService
import com.iqra.deenlipi.services.RawAppUsageRecord
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class Sprint27UnitTest {

    // -------------------------------------------------------------------------
    // PART A — DIGITAL WELLBEING ANALYTICS & LOCAL PRIVACY
    // -------------------------------------------------------------------------

    @Test
    fun wellbeingAnalytics_midnightSplit_separatesYesterdayAndTodayInLocalTimezone() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.NOVEMBER, 10, 23, 45, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMs = cal.timeInMillis
        val endMs = startMs + 30 * 60_000L // crosses 00:00 -> 15m Nov 10 + 15m Nov 11

        val buckets = mutableMapOf<Pair<String, String>, Long>()
        DigitalWellbeingFoundationService.addIntervalAcrossLocalDays(
            pkg = "com.iqra.deenlipi.reader",
            startMs = startMs,
            endMs = endMs,
            timeZone = tz,
            target = buckets
        )

        assertEquals(15 * 60_000L, buckets["com.iqra.deenlipi.reader" to "2026-11-10"])
        assertEquals(15 * 60_000L, buckets["com.iqra.deenlipi.reader" to "2026-11-11"])
    }

    @Test
    fun wellbeingAnalytics_buildsTodayWeeklyMonthlyReports_andSuppressesComparisonWithoutPreviousData() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val today = "2026-11-11"

        // Case 1: Only today has data -> NO sufficient comparison data (must NOT fabricate 0% or fake change)
        val todayOnlyRecords = listOf(
            RawAppUsageRecord("com.social.app", "Social", today, 90 * 60_000L),
            RawAppUsageRecord("com.study.app", "Study", today, 30 * 60_000L)
        )
        val todayNoPrevReport = DigitalWellbeingAnalytics.buildPeriodReport(todayOnlyRecords, today, 1, tz)
        assertEquals(120 * 60_000L, todayNoPrevReport.totalMillis)
        assertEquals(2, todayNoPrevReport.distinctAppsCount)
        assertFalse(todayNoPrevReport.hasSufficientComparisonData)
        assertNull(todayNoPrevReport.comparisonDeltaPercent)
        assertEquals("com.social.app", todayNoPrevReport.topApps.first().packageName)

        // Case 2: Yesterday = 60m, Today = 90m -> +50% real comparison
        val withYesterdayRecords = listOf(
            RawAppUsageRecord("com.social.app", "Social", "2026-11-10", 60 * 60_000L),
            RawAppUsageRecord("com.social.app", "Social", today, 90 * 60_000L),
            RawAppUsageRecord("com.study.app", "Study", "2026-11-06", 120 * 60_000L)
        )
        val todayWithPrev = DigitalWellbeingAnalytics.buildPeriodReport(withYesterdayRecords, today, 1, tz)
        assertTrue(todayWithPrev.hasSufficientComparisonData)
        assertEquals(50, todayWithPrev.comparisonDeltaPercent)

        val weeklyReport = DigitalWellbeingAnalytics.buildPeriodReport(withYesterdayRecords, today, 7, tz)
        assertEquals(7, weeklyReport.daysCount)
        assertEquals(270 * 60_000L, weeklyReport.totalMillis)
        assertEquals(90 * 60_000L, weeklyReport.dailyAverageMillis) // divided cleanly across 3 active days

        val monthlyReport = DigitalWellbeingAnalytics.buildPeriodReport(withYesterdayRecords, today, 30, tz)
        assertEquals(30, monthlyReport.daysCount)
        assertEquals(270 * 60_000L, monthlyReport.totalMillis)
    }

    @Test
    fun wellbeingAnalytics_emptyUsageStateAndDailyLimitValidation() {
        val emptyReport = DigitalWellbeingAnalytics.buildPeriodReport(
            records = emptyList(),
            endDateKey = "2026-11-11",
            daysCount = 7
        )
        assertEquals(0L, emptyReport.totalMillis)
        assertEquals(0, emptyReport.distinctAppsCount)
        assertTrue(emptyReport.topApps.isEmpty())
        assertFalse(emptyReport.hasSufficientComparisonData)

        assertTrue(DigitalWellbeingAnalytics.validateDailyLimitMinutes(14).isFailure)
        assertTrue(DigitalWellbeingAnalytics.validateDailyLimitMinutes(-5).isFailure)
        assertTrue(DigitalWellbeingAnalytics.validateDailyLimitMinutes(721).isFailure)
        assertEquals(180, DigitalWellbeingAnalytics.validateDailyLimitMinutes(180).getOrThrow())
        assertEquals("WhatsApp", DigitalWellbeingAnalytics.extractReadableAppName("com.whatsapp"))
    }

    // -------------------------------------------------------------------------
    // PART B — POMODORO ENGINE & BREAK CYCLES
    // -------------------------------------------------------------------------

    @Test
    fun pomodoro_breakValidationCycleTransitionExtendAndClockSafety() {
        assertTrue(FocusTimerEngine.validateBreakMinutes(0, isLongBreak = false).isFailure)
        assertTrue(FocusTimerEngine.validateBreakMinutes(61, isLongBreak = false).isFailure)
        assertTrue(FocusTimerEngine.validateBreakMinutes(0, isLongBreak = true).isFailure)
        assertTrue(FocusTimerEngine.validateBreakMinutes(91, isLongBreak = true).isFailure)
        assertEquals(5, FocusTimerEngine.validateBreakMinutes(5, isLongBreak = false).getOrThrow())
        assertEquals(15, FocusTimerEngine.validateBreakMinutes(15, isLongBreak = true).getOrThrow())

        // Cycle transition: 1..3 -> SHORT_BREAK, 4 -> LONG_BREAK
        assertEquals(FocusSessionPhase.SHORT_BREAK, FocusSessionPhase.nextBreakPhase(1, 4))
        assertEquals(FocusSessionPhase.SHORT_BREAK, FocusSessionPhase.nextBreakPhase(3, 4))
        assertEquals(FocusSessionPhase.LONG_BREAK, FocusSessionPhase.nextBreakPhase(4, 4))
        assertEquals(FocusSessionPhase.LONG_BREAK, FocusSessionPhase.nextBreakPhase(8, 4))

        val breakSession = FocusTimerEngine.createActiveSession(
            category = FocusCategory.STUDY,
            plannedMinutes = 5,
            topicTitle = "সংক্ষিপ্ত বিরতি",
            sessionPhase = FocusSessionPhase.SHORT_BREAK,
            pomodoroCycleCount = 1,
            nowWallMs = 1_000_000L,
            nowMonoMs = 10_000L
        ).getOrThrow()

        assertTrue(FocusSessionPhase.isBreak(breakSession.sessionPhase))
        assertEquals(300, breakSession.plannedDurationSeconds)

        // Extend active break by +5 minutes
        val extended = FocusTimerEngine.extendActiveBreak(
            session = breakSession,
            addMinutes = 5,
            nowWallMs = 1_120_000L,
            nowMonoMs = 130_000L
        )
        assertEquals(600, extended.plannedDurationSeconds)
        val snap = FocusTimerEngine.computeSnapshot(extended, 1_120_000L, 130_000L)
        assertEquals(120, snap.elapsedSeconds)
        assertEquals(480, snap.remainingSeconds)
        assertFalse(snap.hasReachedTarget)

        // Focus sessions are unaffected by extendActiveBreak
        val focusSession = FocusTimerEngine.createActiveSession(
            category = FocusCategory.WORK,
            plannedMinutes = 25,
            topicTitle = "কোডিং",
            sessionPhase = FocusSessionPhase.FOCUS
        ).getOrThrow()
        assertEquals(focusSession, FocusTimerEngine.extendActiveBreak(focusSession, 5))
    }

    // -------------------------------------------------------------------------
    // PART C — QURAN DAILY AYAH TARGET & READING VS MEMORIZATION SEPARATION
    // -------------------------------------------------------------------------

    @Test
    fun quranProgress_uniqueDailyCounting_noDoubleCount_resetsNextDay_andSeparatesMemorization() {
        val today = "2026-11-11"
        val yesterday = "2026-11-10"

        val entries = listOf(
            QuranDailyAyahProgressEntity(
                id = QuranProgressService.buildEntryId(today, 1, 1),
                dateKey = today,
                surahNumber = 1,
                ayahNumber = 1,
                progressType = QuranProgressService.PROGRESS_TYPE_READING,
                createdAtMillis = 1000L
            ),
            // Same Ayah same day (duplicate id / object) -> must NOT double-count
            QuranDailyAyahProgressEntity(
                id = "dup_manual",
                dateKey = today,
                surahNumber = 1,
                ayahNumber = 1,
                progressType = QuranProgressService.PROGRESS_TYPE_READING,
                createdAtMillis = 2000L
            ),
            QuranDailyAyahProgressEntity(
                id = QuranProgressService.buildEntryId(today, 1, 2),
                dateKey = today,
                surahNumber = 1,
                ayahNumber = 2,
                progressType = QuranProgressService.PROGRESS_TYPE_READING,
                createdAtMillis = 3000L
            ),
            // Memorization entry on same day must NOT inflate daily reading target!
            QuranDailyAyahProgressEntity(
                id = QuranProgressService.buildEntryId(today, 1, 3, QuranProgressService.PROGRESS_TYPE_MEMORIZATION),
                dateKey = today,
                surahNumber = 1,
                ayahNumber = 3,
                progressType = QuranProgressService.PROGRESS_TYPE_MEMORIZATION,
                createdAtMillis = 4000L
            ),
            // Yesterday reading must NOT inflate today
            QuranDailyAyahProgressEntity(
                id = QuranProgressService.buildEntryId(yesterday, 2, 1),
                dateKey = yesterday,
                surahNumber = 2,
                ayahNumber = 1,
                progressType = QuranProgressService.PROGRESS_TYPE_READING,
                createdAtMillis = 500L
            )
        )

        val todaySummary = QuranProgressService.calculateDailySummary(entries, dailyTargetAyahs = 5, todayDateKey = today)
        assertEquals(2, todaySummary.completedAyahs)
        assertEquals(3, todaySummary.remainingAyahs)
        assertEquals(0.4f, todaySummary.progressFraction, 0.001f)
        assertFalse(todaySummary.isTargetMet)

        // Next day reset: zero reading entries on 2026-11-12
        val tomorrowSummary = QuranProgressService.calculateDailySummary(entries, dailyTargetAyahs = 5, todayDateKey = "2026-11-12")
        assertEquals(0, tomorrowSummary.completedAyahs)
        assertEquals(5, tomorrowSummary.remainingAyahs)

        // Surah-specific read highlight set
        assertEquals(setOf(1, 2), QuranProgressService.todayReadAyahsForSurah(entries, 1, today))
        assertTrue(QuranProgressService.todayReadAyahsForSurah(entries, 2, today).isEmpty())

        // Weekly summary aggregates per day cleanly
        val weekly = QuranProgressService.calculateWeeklyProgress(entries, today, TimeZone.getTimeZone("Asia/Dhaka"))
        assertEquals(7, weekly.size)
        assertEquals(1, weekly.first { it.dateKey == yesterday }.ayahsReadCount)
        assertEquals(2, weekly.first { it.dateKey == today }.ayahsReadCount)
    }

    // -------------------------------------------------------------------------
    // PART D — BACKUP VALIDATION FOR SPRINT 2.7 FIELDS
    // -------------------------------------------------------------------------

    @Test
    fun backupValidation_rejectsCorruptedPomodoroAndWellbeingBounds() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(com.iqra.deenlipi.services.DeenlipiBackupPayload::class.java)

        val badLimitPayload = com.iqra.deenlipi.services.DeenlipiBackupPayload(
            schemaVersion = 9,
            settings = AppSettingsEntity(wellbeingDailyLimitMinutes = 999) // exceeds max 720
        )
        assertTrue(BackupRestoreService.validateAndPreviewBackup(adapter.toJson(badLimitPayload)).isFailure)

        val badPomodoroPayload = com.iqra.deenlipi.services.DeenlipiBackupPayload(
            schemaVersion = 9,
            settings = AppSettingsEntity(pomodoroFocusMinutes = 0)
        )
        assertTrue(BackupRestoreService.validateAndPreviewBackup(adapter.toJson(badPomodoroPayload)).isFailure)
    }
}
