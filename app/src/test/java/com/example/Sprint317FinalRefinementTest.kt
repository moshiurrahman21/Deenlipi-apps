package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.services.AlarmCategory
import com.example.services.AsrJuristicOption
import com.example.services.CalculationMethodOption
import com.example.services.HafeziPageMapping
import com.example.services.HafeziPdfRendererService
import com.example.services.PrayerTimesService
import com.example.services.SmartAlarmItem
import com.example.services.SmartAlarmService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Sprint317FinalRefinementTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
    }

    // --- 1. Hafezi PDF Reader & Service Resilience Tests ---

    @Test
    fun testHafeziPageMappingTotalsAndBounds() {
        assertEquals(614, HafeziPageMapping.TOTAL_PDF_PAGES)
        assertEquals(3, HafeziPageMapping.FIRST_QURAN_PDF_PAGE)
        assertEquals(613, HafeziPageMapping.LAST_QURAN_PDF_PAGE)
        assertEquals(30, HafeziPageMapping.JUZ_LIST.size)

        // First Juz starts at page 3, last Juz ends at 613
        assertEquals(3, HafeziPageMapping.JUZ_LIST.first().startPdfPage)
        assertEquals(613, HafeziPageMapping.JUZ_LIST.last().endPdfPage)
        assertEquals(114, HafeziPageMapping.SURAH_START_PAGES.size)
    }

    @Test
    fun testHafeziPersistenceBookmarksAndLastRead() {
        // Default last read page should be 3 (First Quran PDF page)
        val defaultPage = HafeziPdfRendererService.getLastReadPage(context)
        assertEquals(HafeziPageMapping.FIRST_QURAN_PDF_PAGE, defaultPage)

        // Set last read page
        HafeziPdfRendererService.setLastReadPage(context, 125)
        assertEquals(125, HafeziPdfRendererService.getLastReadPage(context))

        // Clamping to valid range
        HafeziPdfRendererService.setLastReadPage(context, 9999)
        assertEquals(614, HafeziPdfRendererService.getLastReadPage(context))

        // Bookmark toggle
        assertFalse(HafeziPdfRendererService.isBookmarked(context, 125))
        val bookmarked = HafeziPdfRendererService.toggleBookmark(context, 125)
        assertTrue(bookmarked)
        assertTrue(HafeziPdfRendererService.isBookmarked(context, 125))
        assertTrue(HafeziPdfRendererService.getBookmarkedPages(context).contains(125))

        val unbookmarked = HafeziPdfRendererService.toggleBookmark(context, 125)
        assertFalse(unbookmarked)
        assertFalse(HafeziPdfRendererService.isBookmarked(context, 125))
    }

    // --- 2. Asr Madhhab Calculation Tests ---

    @Test
    fun testAsrMadhhabShadowFactorsAndRecalculation() {
        assertEquals(2, AsrJuristicOption.HANAFI.shadowFactor)
        assertEquals(1, AsrJuristicOption.SHAFI.shadowFactor)

        val baseSettings = AppSettingsEntity(
            districtId = "dhaka",
            calculationMethod = "KARACHI",
            asrMethod = "HANAFI"
        )

        // Fixed test date: 2026-03-15 at 12:00 in Asia/Dhaka
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.MARCH, 15, 12, 0, 0)
        }
        val testMillis = cal.timeInMillis

        val hanafiSchedule = PrayerTimesService.getPrayerSchedule(baseSettings, testMillis)
        val hanafiAsrEpoch = hanafiSchedule.prayers.find { it.key == "asr" }?.epochMillis ?: 0L

        val shafiSettings = baseSettings.copy(asrMethod = "SHAFI")
        val shafiSchedule = PrayerTimesService.getPrayerSchedule(shafiSettings, testMillis)
        val shafiAsrEpoch = shafiSchedule.prayers.find { it.key == "asr" }?.epochMillis ?: 0L

        // In Shafi (1x shadow factor), Asr starts earlier than Hanafi (2x shadow factor)
        assertTrue("Shafi Asr must be earlier than Hanafi Asr", shafiAsrEpoch < hanafiAsrEpoch)

        val diffMinutes = (hanafiAsrEpoch - shafiAsrEpoch) / 60_000L
        // In Bangladesh in March, the difference between 1x and 2x shadow is approximately 50-65 minutes
        assertTrue("Asr difference should be between 40 and 75 minutes, was $diffMinutes", diffMinutes in 40..75)
    }

    // --- 3. Tahajjud Calculation & Boundaries Tests ---

    @Test
    fun testTahajjudCalculationLastThirdOfNight() {
        val settings = AppSettingsEntity(
            districtId = "dhaka",
            calculationMethod = "KARACHI",
            asrMethod = "HANAFI"
        )

        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.OCTOBER, 10, 12, 0, 0)
        }
        val testMillis = cal.timeInMillis

        val schedule = PrayerTimesService.getPrayerSchedule(settings, testMillis)

        val maghribEpoch = schedule.prayers.find { it.key == "maghrib" }?.epochMillis ?: 0L
        val tahajjudEpoch = schedule.tahajjudEpochMillis

        assertTrue("Tahajjud epoch must be after Maghrib", tahajjudEpoch > maghribEpoch)
        assertTrue("Tahajjud start time Bn must not be blank", schedule.tahajjudStartTimeBn12.isNotBlank())
        assertTrue("Tahajjud end time Bn must not be blank", schedule.tahajjudEndTimeBn12.isNotBlank())
        assertTrue("Tahajjud start prefix must be রাত", schedule.tahajjudStartTimeBn12.startsWith("রাত"))
    }

    // --- 4. Centralized 12-Hour Bengali Time Formatter Tests ---

    @Test
    fun testBengali12HourTimePeriodsExactBoundaries() {
        // ভোর: 04:00 - 05:59
        assertEquals("ভোর ৪:০০", BengaliFormat.formatTime24ToBn12("04:00"))
        assertEquals("ভোর ৪:৩০", BengaliFormat.formatTime24ToBn12("04:30"))
        assertEquals("ভোর ৫:৫৯", BengaliFormat.formatTime24ToBn12("05:59"))

        // সকাল: 06:00 - 11:59
        assertEquals("সকাল ৬:০০", BengaliFormat.formatTime24ToBn12("06:00"))
        assertEquals("সকাল ৯:১৫", BengaliFormat.formatTime24ToBn12("09:15"))
        assertEquals("সকাল ১১:৫৯", BengaliFormat.formatTime24ToBn12("11:59"))

        // দুপুর: 12:00 - 15:29
        assertEquals("দুপুর ১২:০০", BengaliFormat.formatTime24ToBn12("12:00"))
        assertEquals("দুপুর ১:৩০", BengaliFormat.formatTime24ToBn12("13:30"))
        assertEquals("দুপুর ৩:২৯", BengaliFormat.formatTime24ToBn12("15:29"))

        // বিকেল: 15:30 - 17:29
        assertEquals("বিকেল ৩:৩০", BengaliFormat.formatTime24ToBn12("15:30"))
        assertEquals("বিকেল ৪:৪৫", BengaliFormat.formatTime24ToBn12("16:45"))
        assertEquals("বিকেল ৫:২৯", BengaliFormat.formatTime24ToBn12("17:29"))

        // সন্ধ্যা: 17:30 - 19:29
        assertEquals("সন্ধ্যা ৫:৩০", BengaliFormat.formatTime24ToBn12("17:30"))
        assertEquals("সন্ধ্যা ৬:১৫", BengaliFormat.formatTime24ToBn12("18:15"))
        assertEquals("সন্ধ্যা ৭:২৯", BengaliFormat.formatTime24ToBn12("19:29"))

        // রাত: 19:30 - 03:59
        assertEquals("রাত ৭:৩০", BengaliFormat.formatTime24ToBn12("19:30"))
        assertEquals("রাত ১০:৪৫", BengaliFormat.formatTime24ToBn12("22:45"))
        assertEquals("রাত ১২:০০", BengaliFormat.formatTime24ToBn12("00:00"))
        assertEquals("রাত ২:১৫", BengaliFormat.formatTime24ToBn12("02:15"))
        assertEquals("রাত ৩:৫৯", BengaliFormat.formatTime24ToBn12("03:59"))
    }

    // --- 5. Prayer Time Accuracy Audit Across 5 Districts ---

    @Test
    fun testDistrictPrayerTimesAccuracyAndOffsets() {
        val districtsToTest = listOf("dhaka", "faridpur", "chattogram", "sylhet", "rajshahi")
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.MAY, 20, 12, 0, 0)
        }
        val testMillis = cal.timeInMillis

        val results = mutableMapOf<String, Map<String, String>>()

        districtsToTest.forEach { distKey ->
            val settings = AppSettingsEntity(
                districtId = distKey,
                calculationMethod = "KARACHI",
                asrMethod = "HANAFI"
            )
            val schedule = PrayerTimesService.getPrayerSchedule(settings, testMillis)
            val map = schedule.prayers.associate { it.key to it.time24 }
            results[distKey] = map
        }

        // Chattogram is east of Dhaka (longitude ~91.78 vs ~90.41)
        // Therefore sunrise, dhuhr, maghrib occur earlier in Chattogram than Dhaka
        val dhakaDhuhr = results["dhaka"]!!["dhuhr"]!!
        val chittagongDhuhr = results["chattogram"]!!["dhuhr"]!!
        assertTrue("Chattogram Dhuhr ($chittagongDhuhr) should be <= Dhaka Dhuhr ($dhakaDhuhr)", chittagongDhuhr <= dhakaDhuhr)

        // Sylhet is northeast of Dhaka (longitude ~91.86)
        val sylhetFajr = results["sylhet"]!!["fajr"]!!
        val dhakaFajr = results["dhaka"]!!["fajr"]!!
        assertTrue("Sylhet Fajr ($sylhetFajr) should be <= Dhaka Fajr ($dhakaFajr)", sylhetFajr <= dhakaFajr)

        // Rajshahi is west of Dhaka (longitude ~88.60 vs ~90.41)
        // Therefore sunset and prayer times occur later in Rajshahi than Dhaka
        val rajshahiMaghrib = results["rajshahi"]!!["maghrib"]!!
        val dhakaMaghrib = results["dhaka"]!!["maghrib"]!!
        assertTrue("Rajshahi Maghrib ($rajshahiMaghrib) should be >= Dhaka Maghrib ($dhakaMaghrib)", rajshahiMaghrib >= dhakaMaghrib)
    }

    // --- 6. Smart Alarm Categorization Tests ---

    @Test
    fun testSmartAlarmCategorizationAndTags() {
        val defaultAlarms = SmartAlarmService.getDefaultAlarms()
        assertTrue("Default alarms must include at least 2 items", defaultAlarms.size >= 2)

        val wakeUpAlarm = defaultAlarms.find { it.category == "WAKE_UP" }
        assertNotNull(wakeUpAlarm)
        assertEquals(AlarmCategory.WAKE_UP, wakeUpAlarm?.categoryEnum())
        assertEquals("জাগ্রত অ্যালার্ম", wakeUpAlarm?.categoryEnum()?.tagBn)

        val routineAlarm = defaultAlarms.find { it.category == "ROUTINE_REMINDER" }
        assertNotNull(routineAlarm)
        assertEquals(AlarmCategory.ROUTINE_REMINDER, routineAlarm?.categoryEnum())
        assertEquals("রুটিন রিমাইন্ডার", routineAlarm?.categoryEnum()?.tagBn)

        val sleepAlarm = defaultAlarms.find { it.category == "SLEEP_SCHEDULE" }
        assertNotNull(sleepAlarm)
        assertEquals(AlarmCategory.SLEEP_SCHEDULE, sleepAlarm?.categoryEnum())
        assertEquals("ঘুমের শিডিউল", sleepAlarm?.categoryEnum()?.tagBn)

        // Check saving and retrieving alarms preserves categories
        val customAlarm = SmartAlarmItem(
            id = "custom_test_alarm_1",
            title = "বিশেষ দোয়া ও ইস্তিগফার",
            time24 = "16:30",
            category = "CUSTOM_ALARM"
        )
        SmartAlarmService.upsertAlarm(context, customAlarm)

        val retrieved = SmartAlarmService.getAlarms(context)
        val found = retrieved.find { it.id == "custom_test_alarm_1" }
        assertNotNull(found)
        assertEquals("CUSTOM_ALARM", found?.category)
        assertEquals(AlarmCategory.CUSTOM_ALARM, found?.categoryEnum())
        assertEquals("কাস্টম অ্যালার্ম", found?.categoryEnum()?.tagBn)
    }
}

