package com.iqra.deenlipi

import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.ActiveFocusSessionEntity
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DhikrEntity
import com.iqra.deenlipi.data.RoutineEntity
import com.iqra.deenlipi.services.ActiveFocusStatus
import com.iqra.deenlipi.services.AmalAvailabilityService
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.DeenlipiBackupPayload
import com.iqra.deenlipi.services.FocusCategory
import com.iqra.deenlipi.services.FocusSessionPhase
import com.iqra.deenlipi.services.FocusTimerEngine
import com.iqra.deenlipi.services.PrayerAnalyticsService
import com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class Sprint30UnitTest {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val backupAdapter = moshi.adapter(DeenlipiBackupPayload::class.java)

    private fun dhakaEpoch(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun arabicScriptStyle_defaultsToIndopakWhilePreservingHafiziAndFallbackContract() {
        val defaultSettings = AppSettingsEntity()
        assertEquals(QuranArabicScriptStyle.INDOPAK.id, defaultSettings.quranArabicFontStyle)
        assertEquals(QuranArabicScriptStyle.INDOPAK, QuranArabicScriptStyle.fromId("INDOPAK"))
        assertTrue(QuranArabicScriptStyle.INDOPAK.labelBn.contains("DigitalKhatt") || QuranArabicScriptStyle.INDOPAK.labelBn.contains("ইন্দো-পাক"))
        assertEquals(QuranArabicScriptStyle.HAFIZI, QuranArabicScriptStyle.fromId("HAFIZI"))
        assertTrue(QuranArabicScriptStyle.HAFIZI.labelBn.contains("Scheherazade"))
        assertEquals(QuranArabicScriptStyle.UTHMANI, QuranArabicScriptStyle.fromId("UTHMANI"))
        assertTrue(QuranArabicScriptStyle.UTHMANI.labelBn.contains("Amiri Quran"))
        assertEquals(QuranArabicScriptStyle.UTHMANI, QuranArabicScriptStyle.fromId("UNKNOWN_STYLE"))
    }

    @Test
    fun amalAvailability_overnightRoutineWrapAroundAndGraceWindowsWorkProperly() {
        // Nov 9, 2026 is Monday (ISO day 1); Nov 10, 2026 is Tuesday (ISO day 2)
        val mondayNight = dhakaEpoch(2026, 11, 9, 23, 30)
        val mondayLateEarlyGrace = dhakaEpoch(2026, 11, 9, 21, 50)
        val tuesdayPreDawn = dhakaEpoch(2026, 11, 10, 3, 0)
        val tuesdayEndGrace = dhakaEpoch(2026, 11, 10, 5, 25)
        val tuesdayExpired = dhakaEpoch(2026, 11, 10, 5, 35)
        val tuesdayAfternoon = dhakaEpoch(2026, 11, 10, 14, 0)
        val sundayNight = dhakaEpoch(2026, 11, 8, 23, 30)

        val mondayOnlyDays = listOf(1)
        assertTrue(
            AmalAvailabilityService.isRoutineAvailable("22:00", "05:00", mondayLateEarlyGrace, mondayOnlyDays).isAvailable
        )
        assertTrue(
            AmalAvailabilityService.isRoutineAvailable("22:00", "05:00", mondayNight, mondayOnlyDays).isAvailable
        )
        assertTrue(
            AmalAvailabilityService.isRoutineAvailable("22:00", "05:00", tuesdayPreDawn, mondayOnlyDays).isAvailable
        )
        assertTrue(
            AmalAvailabilityService.isRoutineAvailable("22:00", "05:00", tuesdayEndGrace, mondayOnlyDays).isAvailable
        )
        assertFalse(
            AmalAvailabilityService.isRoutineAvailable("22:00", "05:00", tuesdayExpired, mondayOnlyDays).isAvailable
        )
        assertFalse(
            AmalAvailabilityService.isRoutineAvailable("22:00", "05:00", tuesdayAfternoon, mondayOnlyDays).isAvailable
        )
        assertFalse(
            AmalAvailabilityService.isRoutineAvailable("22:00", "05:00", sundayNight, mondayOnlyDays).isAvailable
        )
    }

    @Test
    fun focusTimerEngine_crossRebootRecoveryHandlesHighAndLowPostBootUptime() {
        val preRebootSession = ActiveFocusSessionEntity(
            category = FocusCategory.QURAN.id,
            topicTitle = "তিলাওয়াত",
            plannedDurationSeconds = 30 * 60,
            accumulatedElapsedMs = 0L,
            segmentStartWallMs = 10_000_000L,
            segmentStartElapsedMs = 60_000L,
            startedAtMillis = 10_000_000L,
            status = ActiveFocusStatus.RUNNING,
            sessionPhase = FocusSessionPhase.FOCUS
        )

        // Case 1: Reboot occurred at wall 10,720,000; now device has been up 180s (> old monoStart 60s!)
        val highUptimePostReboot = FocusTimerEngine.computeSnapshot(
            session = preRebootSession,
            nowWallMs = 10_900_000L, // +900s wall time since start
            nowMonoMs = 180_000L
        )
        assertEquals(900, highUptimePostReboot.elapsedSeconds)
        assertEquals(900, highUptimePostReboot.remainingSeconds)

        // Case 2: Reboot occurred recently so new mono uptime (15s) < old monoStart (60s)
        val lowUptimePostReboot = FocusTimerEngine.computeSnapshot(
            session = preRebootSession,
            nowWallMs = 10_600_000L, // +600s wall time since start
            nowMonoMs = 15_000L
        )
        assertEquals(600, lowUptimePostReboot.elapsedSeconds)
        assertEquals(1200, lowUptimePostReboot.remainingSeconds)
    }

    @Test
    fun backupRestore_validatesSettingsBoundsRoutineTimesDhikrTargetsAndTitles() {
        val validUnlimitedDhikr = DeenlipiBackupPayload(
            schemaVersion = AppConfig.BACKUP_SCHEMA_VERSION,
            settings = AppSettingsEntity(prayerPrepMinutesBefore = 20, dailyReminderCap = 5),
            dhikrs = listOf(DhikrEntity(id = "d_free", nameBn = "মুক্ত জিকির", targetCount = 0)),
            routines = listOf(RoutineEntity(id = "r_night", title = "তাহাজ্জুদ", startTime = "23:30", endTime = "01:15"))
        )
        assertTrue(BackupRestoreService.validateAndPreviewBackup(backupAdapter.toJson(validUnlimitedDhikr)).isSuccess)

        val invalidPrep = validUnlimitedDhikr.copy(
            settings = validUnlimitedDhikr.settings.copy(prayerPrepMinutesBefore = 3)
        )
        assertTrue(BackupRestoreService.validateAndPreviewBackup(backupAdapter.toJson(invalidPrep)).isFailure)

        val invalidCap = validUnlimitedDhikr.copy(
            settings = validUnlimitedDhikr.settings.copy(dailyReminderCap = 25)
        )
        assertTrue(BackupRestoreService.validateAndPreviewBackup(backupAdapter.toJson(invalidCap)).isFailure)

        val equalRoutineTimes = validUnlimitedDhikr.copy(
            routines = listOf(RoutineEntity(id = "r_bad", title = "কাজ", startTime = "08:00", endTime = "08:00"))
        )
        assertTrue(BackupRestoreService.validateAndPreviewBackup(backupAdapter.toJson(equalRoutineTimes)).isFailure)

        val negativeDhikrTarget = validUnlimitedDhikr.copy(
            dhikrs = listOf(DhikrEntity(id = "d_neg", nameBn = "ভুল", targetCount = -1))
        )
        assertTrue(BackupRestoreService.validateAndPreviewBackup(backupAdapter.toJson(negativeDhikrTarget)).isFailure)
    }

    @Test
    fun prayerAnalytics_leadingEmptyDaysAndMonthShiftAlignMondayFirstCalendar() {
        // Nov 1, 2026 is Sunday -> Monday-first grid requires 6 leading blank cells
        assertEquals(6, PrayerAnalyticsService.getLeadingEmptyDaysInMonth("2026-11"))
        assertEquals(30, PrayerAnalyticsService.getDaysInMonth("2026-11"))

        // June 1, 2026 is Monday -> 0 leading blank cells
        assertEquals(0, PrayerAnalyticsService.getLeadingEmptyDaysInMonth("2026-06"))

        // Oct 1, 2026 is Thursday -> 3 leading blank cells
        assertEquals(3, PrayerAnalyticsService.getLeadingEmptyDaysInMonth("2026-10"))

        assertEquals("2025-12", PrayerAnalyticsService.shiftYearMonth("2026-01", -1))
        assertEquals("2027-01", PrayerAnalyticsService.shiftYearMonth("2026-12", 1))
        val formatted = PrayerAnalyticsService.formatYearMonthBn("2026-11")
        assertTrue(formatted.contains("নভেম্বর"))
        assertTrue(formatted.contains("২০২৬"))
    }
}
