package com.iqra.deenlipi

import android.app.AlarmManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.services.PrayerAutoSilentConfig
import com.iqra.deenlipi.services.PrayerAutoSilentService
import com.iqra.deenlipi.services.ReminderService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint47Phase3SmartReliabilityTest {

    @Test
    fun quietHours_respectsSuppliedTimezoneInsteadOfHardcodedDhaka() {
        // 03:30 UTC == 09:30 Asia/Dhaka (outside 22:00..05:00) == 22:30 EST (-5, inside 22:00..05:00)
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JANUARY, 15, 3, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val instant = utcCal.timeInMillis

        assertFalse(
            ReminderService.isWithinQuietHours(
                quietStart = "22:00",
                quietEnd = "05:00",
                nowMillis = instant,
                timeZone = TimeZone.getTimeZone("Asia/Dhaka")
            )
        )
        assertTrue(
            ReminderService.isWithinQuietHours(
                quietStart = "22:00",
                quietEnd = "05:00",
                nowMillis = instant,
                timeZone = TimeZone.getTimeZone("America/New_York")
            )
        )
    }

    @Test
    fun overnightAutoSilentWindow_computesExactMidnightRolloverAndPersistsConfig() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val utcTz = TimeZone.getTimeZone("UTC")
        val nowCal = Calendar.getInstance(utcTz).apply {
            set(2026, Calendar.FEBRUARY, 10, 20, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val window = PrayerAutoSilentService.computeNextOvernightWindow(
            start24 = "22:00",
            end24 = "05:00",
            timeZone = utcTz,
            nowMillis = nowCal.timeInMillis
        )
        assertNotNull(window)
        val (startEpoch, durationMin) = window!!
        assertEquals(420, durationMin)
        assertTrue(startEpoch > nowCal.timeInMillis)

        PrayerAutoSilentService.saveConfig(
            context,
            PrayerAutoSilentConfig(
                overnightSilentEnabled = true,
                overnightStart24 = "22:30",
                overnightEnd24 = "04:45"
            )
        )
        val reloaded = PrayerAutoSilentService.getConfig(context)
        assertTrue(reloaded.overnightSilentEnabled)
        assertEquals("22:30", reloaded.overnightStart24)
        assertEquals("04:45", reloaded.overnightEnd24)
    }

    @Test
    fun exactAlarmCheckAndTimezoneAwareAlarmScheduling_workSafely() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Just verify API 34 query path executes without throwing
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        assertEquals(am.canScheduleExactAlarms(), ReminderService.canScheduleExactAlarms(context))

        val settings = AppSettingsEntity(districtId = "dhaka")
        PrayerAutoSilentService.syncAutoSilentAlarms(context, settings)
    }
}
