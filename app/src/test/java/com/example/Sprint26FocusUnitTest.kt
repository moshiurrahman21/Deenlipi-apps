package com.example

import com.example.data.AppSettingsEntity
import com.example.data.FocusSessionEntity
import com.example.data.GardenActivityEntity
import com.example.services.ActiveFocusStatus
import com.example.services.BackupRestoreService
import com.example.services.DinlipiBackupPayload
import com.example.services.FocusAnalyticsService
import com.example.services.FocusCategory
import com.example.services.FocusSessionStatus
import com.example.services.FocusTimerEngine
import com.example.services.GardenType
import com.example.services.GrowthStage
import com.example.services.JannahGardenService
import com.example.services.LifeGrowthService
import com.squareup.moshi.Moshi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class Sprint26FocusUnitTest {

    @Test
    fun timerEngine_validatesDurationsAndRejectsInvalidOrNegativeInputs() {
        assertTrue(FocusTimerEngine.validateDurationMinutes(1).isSuccess)
        assertTrue(FocusTimerEngine.validateDurationMinutes(25).isSuccess)
        assertTrue(FocusTimerEngine.validateDurationMinutes(50).isSuccess)
        assertTrue(FocusTimerEngine.validateDurationMinutes(180).isSuccess)

        assertTrue(FocusTimerEngine.validateDurationMinutes(0).isFailure)
        assertTrue(FocusTimerEngine.validateDurationMinutes(-15).isFailure)
        assertTrue(FocusTimerEngine.validateDurationMinutes(181).isFailure)

        val invalidStart = FocusTimerEngine.createActiveSession(
            category = FocusCategory.STUDY,
            plannedMinutes = 0,
            topicTitle = "Invalid",
            nowWallMs = 10_000L,
            nowMonoMs = 1_000L
        )
        assertTrue(invalidStart.isFailure)
    }

    @Test
    fun timerEngine_timeBasedCalculationImmuneToWallClockEditsAndHandlesPauseResume() {
        val created = FocusTimerEngine.createActiveSession(
            category = FocusCategory.WORK,
            plannedMinutes = 25,
            topicTitle = "প্রজেক্ট কাজ",
            nowWallMs = 1_000_000L,
            nowMonoMs = 50_000L
        ).getOrThrow()

        // Suppose device wall-clock jumps BACKWARDS 5 hours, while monotonic clock advances 10 minutes
        val tenMinMs = 10 * 60_000L
        val snapDuringClockJump = FocusTimerEngine.computeSnapshot(
            session = created,
            nowWallMs = 100_000L, // wall clock jumped backwards!
            nowMonoMs = 50_000L + tenMinMs
        )
        assertEquals(600, snapDuringClockJump.elapsedSeconds)
        assertEquals(900, snapDuringClockJump.remainingSeconds)
        assertFalse(snapDuringClockJump.hasReachedTarget)

        // Pause at +10 minutes
        val paused = FocusTimerEngine.pause(
            session = created,
            nowWallMs = 1_600_000L,
            nowMonoMs = 50_000L + tenMinMs
        )
        assertEquals(ActiveFocusStatus.PAUSED, paused.status)
        assertEquals(tenMinMs, paused.accumulatedElapsedMs)

        // While paused for 30 minutes, remaining must stay frozen at 15 minutes
        val snapWhilePaused = FocusTimerEngine.computeSnapshot(
            session = paused,
            nowWallMs = 3_400_000L,
            nowMonoMs = 50_000L + tenMinMs + 1_800_000L
        )
        assertEquals(600, snapWhilePaused.elapsedSeconds)
        assertEquals(900, snapWhilePaused.remainingSeconds)

        // Resume and advance another 15 minutes -> exact target reached
        val resumed = FocusTimerEngine.resume(
            session = paused,
            nowWallMs = 3_400_000L,
            nowMonoMs = 2_000_000L
        )
        val snapFinished = FocusTimerEngine.computeSnapshot(
            session = resumed,
            nowWallMs = 4_300_000L,
            nowMonoMs = 2_000_000L + (15 * 60_000L)
        )
        assertEquals(0, snapFinished.remainingSeconds)
        assertEquals(1500, snapFinished.elapsedSeconds)
        assertTrue(snapFinished.hasReachedTarget)

        // Simulate device reboot recovery (monotonic restarted small < segmentStartElapsedMs)
        val afterRebootSnap = FocusTimerEngine.computeSnapshot(
            session = resumed,
            nowWallMs = 3_400_000L + (5 * 60_000L),
            nowMonoMs = 10_000L // small boot elapsed
        )
        assertEquals(900, afterRebootSnap.elapsedSeconds) // 10m + 5m wall delta
        assertEquals(600, afterRebootSnap.remainingSeconds)
    }

    @Test
    fun focusAnalytics_calculatesDailyWeeklyMonthlyAndExcludesCancelledSessions() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val sessions = listOf(
            FocusSessionEntity(
                id = "s1",
                category = FocusCategory.QURAN.id,
                topicTitle = "সূরা কাহফ",
                plannedDurationMinutes = 25,
                actualDurationSeconds = 1500, // 25m
                startedAtMillis = 1000L,
                endedAtMillis = 2000L,
                dateKey = "2026-11-11",
                status = FocusSessionStatus.COMPLETED,
                dedupKey = "k1"
            ),
            FocusSessionEntity(
                id = "s2",
                category = FocusCategory.QURAN.id,
                topicTitle = "সূরা মুলক",
                plannedDurationMinutes = 20,
                actualDurationSeconds = 1200, // 20m
                startedAtMillis = 3000L,
                endedAtMillis = 4000L,
                dateKey = "2026-11-11",
                status = FocusSessionStatus.COMPLETED,
                dedupKey = "k2"
            ),
            FocusSessionEntity(
                id = "s3",
                category = FocusCategory.STUDY.id,
                topicTitle = "আরবি গ্রামার",
                plannedDurationMinutes = 50,
                actualDurationSeconds = 3000, // 50m
                startedAtMillis = 5000L,
                endedAtMillis = 6000L,
                dateKey = "2026-11-08", // within 7 days
                status = FocusSessionStatus.COMPLETED,
                dedupKey = "k3"
            ),
            FocusSessionEntity(
                id = "s4",
                category = FocusCategory.WORK.id,
                topicTitle = "অফিস কাজ",
                plannedDurationMinutes = 50,
                actualDurationSeconds = 3000, // 50m
                startedAtMillis = 7000L,
                endedAtMillis = 8000L,
                dateKey = "2026-10-25", // within 30d, outside 7d
                status = FocusSessionStatus.COMPLETED,
                dedupKey = "k4"
            ),
            FocusSessionEntity(
                id = "s_cancelled",
                category = FocusCategory.CUSTOM.id,
                topicTitle = "বাতিলকৃত সেশন",
                plannedDurationMinutes = 60,
                actualDurationSeconds = 1800,
                startedAtMillis = 9000L,
                endedAtMillis = 10000L,
                dateKey = "2026-11-11",
                status = FocusSessionStatus.CANCELLED,
                dedupKey = "k_cancel"
            )
        )

        val summary = FocusAnalyticsService.computeDashboardSummary(
            allSessions = sessions,
            todayDateKey = "2026-11-11",
            timeZone = tz
        )

        // Cancelled MUST be excluded from completed stats
        assertEquals(2700, summary.todayFocusSeconds) // 1500 + 1200
        assertEquals(45, summary.todayFocusMinutes)
        assertEquals(2, summary.todayCompletedCount)

        // Weekly: s1 + s2 + s3 = 5700s = 95 mins, 3 sessions, avg = 31m
        assertEquals(5700, summary.weeklyReport.totalSeconds)
        assertEquals(95, summary.weeklyReport.totalMinutes)
        assertEquals(3, summary.weeklyReport.completedCount)
        assertEquals(31, summary.weeklyReport.averageSessionMinutes)
        assertEquals(FocusCategory.STUDY, summary.weeklyReport.mostProductiveCategory) // 3000s > 2700s

        // Monthly: s1 + s2 + s3 + s4 = 8700s = 145 mins, 4 sessions
        assertEquals(8700, summary.monthlyReport.totalSeconds)
        assertEquals(145, summary.monthlyReport.totalMinutes)
        assertEquals(4, summary.monthlyReport.completedCount)
        assertEquals(36, summary.monthlyReport.averageSessionMinutes)
        assertEquals(3, summary.monthlyReport.categoryBreakdown.size)
        assertNull(summary.monthlyReport.categoryBreakdown.find { it.category == FocusCategory.CUSTOM })
    }

    @Test
    fun focusAnalytics_emptyStateAndTimezoneBoundary() {
        val empty = FocusAnalyticsService.computeDashboardSummary(emptyList(), "2026-11-11")
        assertEquals(0, empty.todayFocusSeconds)
        assertEquals(0, empty.todayCompletedCount)
        assertEquals(0, empty.weeklyReport.completedCount)
        assertEquals(0, empty.monthlyReport.averageSessionMinutes)
        assertNull(empty.weeklyReport.mostProductiveCategory)
        assertTrue(empty.weeklyReport.categoryBreakdown.isEmpty())

        // 2026-11-11 20:00:00 UTC -> 2026-11-12 02:00:00 in Asia/Dhaka (+06:00)
        val utcCal = java.util.Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, java.util.Calendar.NOVEMBER, 11, 20, 0, 0)
        }
        val utcKey = FocusAnalyticsService.localDateKey(utcCal.timeInMillis, TimeZone.getTimeZone("UTC"))
        val dhakaKey = FocusAnalyticsService.localDateKey(utcCal.timeInMillis, TimeZone.getTimeZone("Asia/Dhaka"))
        assertEquals("2026-11-11", utcKey)
        assertEquals("2026-11-12", dhakaKey)
    }

    @Test
    fun lifeGrowth_integratesCompletedFocusOnly_and_jannahRemainsStrictlySeparated() {
        val completed = FocusSessionEntity(
            id = "f1",
            category = FocusCategory.QURAN.id,
            topicTitle = "সূরা ইয়াসীন",
            plannedDurationMinutes = 25,
            actualDurationSeconds = 1500,
            startedAtMillis = 1000L,
            endedAtMillis = 2000L,
            dateKey = "2026-11-11",
            status = FocusSessionStatus.COMPLETED
        )
        val cancelled = completed.copy(
            id = "f2",
            status = FocusSessionStatus.CANCELLED,
            dedupKey = "f2_cancel"
        )

        val lifeStates = LifeGrowthService.buildLifeGrowthStates(
            emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(),
            emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(),
            focusSessions = listOf(completed, cancelled)
        )
        val focusPlant = lifeStates.first { it.categoryKey == "FOCUS" }
        assertTrue(focusPlant.isModuleImplemented)
        assertEquals(1, focusPlant.activityCount) // cancelled ignored
        assertEquals(GrowthStage.SEED, focusPlant.stage)

        // Focus MUST NEVER create Jannah Garden trees or pass verified dhikr eligibility
        assertFalse(JannahGardenService.isEligibleDhikrId("FOCUS"))
        assertFalse(JannahGardenService.isEligibleDhikrId(FocusCategory.QURAN.id))
        val jannahFromFocus = JannahGardenService.buildJannahPlantStates(
            persistedPlants = emptyList(),
            activities = listOf(
                GardenActivityEntity(
                    gardenType = GardenType.LIFE.id,
                    category = "FOCUS",
                    activityType = "FOCUS",
                    relatedActivityId = "f1",
                    activityDate = "2026-11-11",
                    activityCount = 1,
                    dedupKey = "LIFE:FOCUS:f1"
                )
            )
        )
        assertTrue("Focus must NEVER create any Jannah tree", jannahFromFocus.none { it.isPlanted })
    }

    @Test
    fun backupRestore_v8FocusSessionsRoundTripAndSchemaVersionCheck() {
        val session = FocusSessionEntity(
            id = "focus_1",
            category = FocusCategory.STUDY.id,
            topicTitle = "তাফসীর",
            plannedDurationMinutes = 50,
            actualDurationSeconds = 3000,
            startedAtMillis = 1000L,
            endedAtMillis = 4000L,
            dateKey = "2026-11-11",
            status = FocusSessionStatus.COMPLETED,
            reflectionNote = "সূরা ইউসুফ পড়া হয়েছে"
        )
        val payload = DinlipiBackupPayload(
            schemaVersion = 8,
            settings = AppSettingsEntity(focusDailyGoalMinutes = 90, focusCompletionNotifEnabled = true),
            focusSessions = listOf(session)
        )
        val json = Moshi.Builder().build().adapter(DinlipiBackupPayload::class.java).toJson(payload)
        val preview = BackupRestoreService.validateAndPreviewBackup(json)
        assertTrue(preview.isSuccess)
        val summary = preview.getOrThrow()
        assertEquals(1, summary.focusSessionsCount)
        assertEquals(90, summary.payload.settings.focusDailyGoalMinutes)
        assertEquals(true, summary.payload.settings.focusCompletionNotifEnabled)
        assertEquals("সূরা ইউসুফ পড়া হয়েছে", summary.payload.focusSessions[0].reflectionNote)
    }
}
