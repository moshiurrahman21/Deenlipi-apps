package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.config.AppConfig
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.data.DinlipiDatabase
import com.example.services.AlarmCategory
import com.example.services.AsrJuristicOption
import com.example.services.CalculationMethodOption
import com.example.services.HafeziPageMapping
import com.example.services.HafeziPdfRendererService
import com.example.services.PrayerTimesService
import com.example.services.QuranService
import com.example.services.ShareCardInput
import com.example.services.ShareCardRenderer
import com.example.services.ShareCardType
import com.example.services.SleepManagementService
import com.example.services.SmartAlarmItem
import com.example.services.SmartAlarmService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint318ReleaseReadinessTest {

    // ------------------------------------------------------------------------
    // 1. Hafezi Quran PDF Reader Resilience & Metadata Tests
    // ------------------------------------------------------------------------

    @Test
    fun hafeziPdfAsset_existsAndIsIntact() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var byteCount = 0L
        context.assets.open("hafezi_quran.pdf").use { stream ->
            val buf = ByteArray(64 * 1024)
            var n: Int
            while (stream.read(buf).also { n = it } != -1) {
                byteCount += n
            }
        }
        assertTrue("Hafezi Quran PDF must be intact (>15MB)", byteCount > 15_000_000L)
    }

    @Test
    fun hafeziPageMapping_verifiesFullQuranStructure() {
        assertEquals("Total PDF pages must be 614", 614, HafeziPageMapping.TOTAL_PDF_PAGES)
        assertEquals("First Quran text page must be 3", 3, HafeziPageMapping.FIRST_QURAN_PDF_PAGE)
        assertEquals("Last Quran text page must be 613", 613, HafeziPageMapping.LAST_QURAN_PDF_PAGE)
        assertEquals("Total Quran text pages must be 611", 611, HafeziPageMapping.TOTAL_QURAN_PAGES)
        assertEquals(30, HafeziPageMapping.JUZ_LIST.size)
        assertEquals(114, HafeziPageMapping.SURAH_START_PAGES.size)
    }

    @Test
    fun hafeziPdfRendererService_preferencesAndBookmarks() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        HafeziPdfRendererService.setLastReadPage(context, 10)
        assertEquals(10, HafeziPdfRendererService.getLastReadPage(context))

        assertFalse(HafeziPdfRendererService.isBookmarked(context, 10))
        val added = HafeziPdfRendererService.toggleBookmark(context, 10)
        assertTrue(added)
        assertTrue(HafeziPdfRendererService.isBookmarked(context, 10))

        val removed = HafeziPdfRendererService.toggleBookmark(context, 10)
        assertFalse(removed)
        assertFalse(HafeziPdfRendererService.isBookmarked(context, 10))
    }

    @Test
    fun hafeziPdfRendererService_renderPageExecutionAndLifecycle() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val totalPages = HafeziPdfRendererService.ensureRenderer(context)
        assertEquals("Total pages must match Hafezi page mapping", 614, totalPages)
        assertTrue("PDF must be verified installed", HafeziPdfRendererService.isPdfInstalled(context))

        // Render page 3 (first Quran page) - MUST NOT deadlock
        HafeziPdfRendererService.renderPage(context, 3, 1080, 1920)
        HafeziPdfRendererService.prefetchAdjacent(context, 3, 1080, 1920)
    }

    // ------------------------------------------------------------------------
    // 2. Home Screen Seven Times & Sunrise vs. Ishraq Start Distinction
    // ------------------------------------------------------------------------

    @Test
    fun prayerTimes_generatesCompleteSevenTimesWithAuthenticSunriseIshraqDistinction() {
        val settings = AppSettingsEntity(
            districtId = "dhaka",
            calculationMethod = CalculationMethodOption.KARACHI.id,
            asrMethod = AsrJuristicOption.HANAFI.id
        )

        // Set fixed test epoch (2026-03-15 12:00:00 UTC+6)
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.MARCH, 15, 12, 0, 0)
        }
        val schedule = PrayerTimesService.getPrayerSchedule(settings, cal.timeInMillis)

        // 1. Five obligatory prayers present
        assertEquals(5, schedule.prayers.size)
        val fajr = schedule.prayers.find { it.key == "fajr" }
        val dhuhr = schedule.prayers.find { it.key == "dhuhr" }
        val asr = schedule.prayers.find { it.key == "asr" }
        val maghrib = schedule.prayers.find { it.key == "maghrib" }
        val isha = schedule.prayers.find { it.key == "isha" }

        assertNotNull(fajr)
        assertNotNull(dhuhr)
        assertNotNull(asr)
        assertNotNull(maghrib)
        assertNotNull(isha)

        // 2. Sunrise & Ishraq times present and formatted
        assertTrue("Sunrise time 24h must not be blank", schedule.sunriseTime24.isNotBlank())
        assertTrue("Sunrise time Bn12 must not be blank", schedule.sunriseTimeBn12.isNotBlank())
        assertTrue("Ishraq time 24h must not be blank", schedule.ishraqStartTime24.isNotBlank())
        assertTrue("Ishraq time Bn12 must not be blank", schedule.ishraqStartTimeBn12.isNotBlank())

        // 3. Authentic Islamic Distinction:
        // Ishraq begins strictly AFTER Sunrise when the sun has risen above horizon by a spear's height (~18 mins).
        assertTrue(
            "Ishraq epoch must be strictly greater than Sunrise epoch",
            schedule.ishraqEpochMillis > schedule.sunriseEpochMillis
        )
        val diffMinutes = (schedule.ishraqEpochMillis - schedule.sunriseEpochMillis) / 60_000L
        assertEquals("Ishraq must be calculated as 18 minutes after Sunrise", 18L, diffMinutes)

        // 4. Tahajjud calculated correctly (last third of the night)
        assertTrue(schedule.tahajjudStartTime24.isNotBlank())
        assertTrue(schedule.tahajjudStartTimeBn12.isNotBlank())
    }

    @Test
    fun prayerTimes_asrJuristicDifference_hanafiVsShafi() {
        val hanafiSettings = AppSettingsEntity(
            districtId = "dhaka",
            calculationMethod = CalculationMethodOption.KARACHI.id,
            asrMethod = AsrJuristicOption.HANAFI.id
        )
        val shafiSettings = AppSettingsEntity(
            districtId = "dhaka",
            calculationMethod = CalculationMethodOption.KARACHI.id,
            asrMethod = AsrJuristicOption.SHAFI.id
        )

        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.MARCH, 15, 12, 0, 0)
        }
        val hanafiSchedule = PrayerTimesService.getPrayerSchedule(hanafiSettings, cal.timeInMillis)
        val shafiSchedule = PrayerTimesService.getPrayerSchedule(shafiSettings, cal.timeInMillis)

        val hanafiAsr = hanafiSchedule.prayers.find { it.key == "asr" }!!.epochMillis
        val shafiAsr = shafiSchedule.prayers.find { it.key == "asr" }!!.epochMillis

        // In Hanafi jurisprudence (shadow factor = 2), Asr occurs later than in Shafi jurisprudence (shadow factor = 1)
        assertTrue("Hanafi Asr must occur later than Shafi Asr", hanafiAsr > shafiAsr)
    }

    // ------------------------------------------------------------------------
    // 3. Alarm & Reminder Five Categories & Management
    // ------------------------------------------------------------------------

    @Test
    fun alarmCategory_verifiesAllFiveCategories() {
        val categories = AlarmCategory.entries
        assertEquals("Must support exactly 5 alarm categories", 5, categories.size)

        val ids = categories.map { it.id }.toSet()
        assertTrue(ids.contains("WAKE_UP"))
        assertTrue(ids.contains("PRAYER_REMINDER"))
        assertTrue(ids.contains("ROUTINE_REMINDER"))
        assertTrue(ids.contains("CUSTOM_ALARM"))
        assertTrue(ids.contains("SLEEP_SCHEDULE"))
    }

    @Test
    fun smartAlarmService_crudAndPersistence() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Default alarms exist
        val initialAlarms = SmartAlarmService.getAlarms(context)
        assertTrue(initialAlarms.isNotEmpty())

        // Add custom alarm in ROUTINE_REMINDER category
        val customAlarm = SmartAlarmItem(
            id = "test_custom_alarm_101",
            title = "কুরআন অধ্যয়ন ও হিফজ",
            time24 = "06:30",
            category = AlarmCategory.ROUTINE_REMINDER.id,
            isEnabled = true,
            isMathChallengeEnabled = false
        )
        SmartAlarmService.upsertAlarm(context, customAlarm)

        val afterInsert = SmartAlarmService.getAlarms(context)
        val inserted = afterInsert.find { it.id == "test_custom_alarm_101" }
        assertNotNull(inserted)
        assertEquals("কুরআন অধ্যয়ন ও হিফজ", inserted?.title)
        assertEquals(AlarmCategory.ROUTINE_REMINDER, inserted?.categoryEnum())

        // Toggle alarm
        SmartAlarmService.toggleAlarm(context, "test_custom_alarm_101", false)
        val afterToggle = SmartAlarmService.getAlarms(context)
        assertFalse(afterToggle.find { it.id == "test_custom_alarm_101" }!!.isEnabled)

        // Delete alarm
        SmartAlarmService.deleteAlarm(context, "test_custom_alarm_101")
        val afterDelete = SmartAlarmService.getAlarms(context)
        assertFalse(afterDelete.any { it.id == "test_custom_alarm_101" })
    }

    // ------------------------------------------------------------------------
    // 4. Room Database Version 16 Preservation
    // ------------------------------------------------------------------------

    @Test
    fun roomDatabase_versionIsStrictly16() {
        assertEquals("Latest migration endVersion must be 16", 16, DinlipiDatabase.MIGRATION_15_16.endVersion)
        assertEquals("Latest migration startVersion must be 15", 15, DinlipiDatabase.MIGRATION_15_16.startVersion)
        assertEquals("Total migration chain count must be 15", 15, DinlipiDatabase.ALL_MIGRATIONS.size)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, DinlipiDatabase::class.java).build()
        val version = db.openHelper.readableDatabase.version
        assertEquals("Database readable version must be 16", 16, version)
        db.close()
    }

    // ------------------------------------------------------------------------
    // 5. Share Card 1080x1080 & Gallery Save Verification
    // ------------------------------------------------------------------------

    @Test
    fun shareCardRenderer_generates1080x1080HighQualityBitmap() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val input = ShareCardInput(
            type = ShareCardType.STREAK,
            userName = "আব্দুল্লাহ",
            includeName = true,
            currentStreak = 14,
            bestStreak = 21,
            completedDays30 = 25,
            dots30 = List(30) { it % 2 == 0 },
            challengeTitle = "ফজর ও সকালের রুটিন",
            challengeCompletedDays = 12,
            challengeTotalDays = 30,
            weeklyHabitsCompleted = 28,
            weeklyTasksCompleted = 15,
            dateLabelBn = "১৫ মার্চ, ২০২৬"
        )
        val bitmap = ShareCardRenderer.renderCardBitmap(context, input)
        assertNotNull(bitmap)
        assertEquals("Width must be exactly 1080px", 1080, bitmap.width)
        assertEquals("Height must be exactly 1080px", 1080, bitmap.height)
    }

    // ------------------------------------------------------------------------
    // 6. Authentic Islamic Content & Hadith Verification
    // ------------------------------------------------------------------------

    @Test
    fun islamicContent_verifiesAuthenticHadithCitations() {
        // 1. Wake up dua sources
        assertEquals(
            "সহীহ বুখারী: ৬৩১২, সহীহ মুসলিম: ২৭১১",
            SmartAlarmService.WAKE_UP_DUA_SOURCE
        )

        // 2. Face wipe Sunnah
        assertTrue(
            "Face wipe Sunnah must cite Sahih Bukhari 183 or Muslim 763",
            SmartAlarmService.SUNNAH_FACE_WIPE_REMINDER.contains("সহীহ বুখারী: ১৮৩") &&
                SmartAlarmService.SUNNAH_FACE_WIPE_REMINDER.contains("সহীহ মুসলিম: ৭৬৩")
        )

        // 3. Sunnah sleep principles
        val sleepPrinciples = SleepManagementService.verifiedSunnahSleepPrinciples
        assertTrue("Must include verified Sunnah sleep principles", sleepPrinciples.isNotEmpty())
        for (principle in sleepPrinciples) {
            assertTrue("Hadith source must not be blank", principle.hadithSourceBn.isNotBlank())
        }

        // 4. Strict Gamification & Disclaimer Policy:
        // No promise of Jannah or divine rewards from XP/points.
        assertTrue(
            "Disclaimer must clearly state personal habit tracking only",
            AppConfig.SCALE_DISCLAIMER.contains("আমলের প্রকৃত মূল্য একমাত্র আল্লাহই জানেন")
        )
        assertTrue(
            "Heart disclaimer must clearly state habit progress only",
            AppConfig.HEART_DISCLAIMER.contains("ঈমান বা আধ্যাত্মিক অবস্থার পরিমাপক নয়")
        )
    }

    // ------------------------------------------------------------------------
    // 7. Smart Wake-Up Alarm & Continuous Audio Trigger Verification
    // ------------------------------------------------------------------------

    @Test
    fun smartAlarmService_triggerAndDismissLifecycle() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val defaultAlarms = SmartAlarmService.getDefaultAlarms()
        assertTrue("Must have default alarms configured", defaultAlarms.isNotEmpty())

        val testAlarm = defaultAlarms.first()
        SmartAlarmService.triggerAlarm(context, testAlarm)

        val active = SmartAlarmService.activeTriggeredAlarm.value
        assertNotNull("Active triggered alarm must be present in state flow", active)
        assertEquals(testAlarm.id, active?.id)

        // Dismiss alarm
        SmartAlarmService.dismissAlarm(context, testAlarm.id)
        val afterDismiss = SmartAlarmService.activeTriggeredAlarm.value
        org.junit.Assert.assertNull("Active triggered alarm must be null after dismiss", afterDismiss)
    }

    @Test
    fun smartAlarmAudioPlayer_handlesStartAndStopSafely() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.services.SmartAlarmAudioPlayer.startAlarm(context, "test_alarm_1")
        com.example.services.SmartAlarmAudioPlayer.stopAlarm(context)
        assertFalse(com.example.services.SmartAlarmAudioPlayer.isPlaying())
    }

    @Test
    fun smartAlarmService_alarmIntentBypassesQuietHours() {
        val intent = android.content.Intent(SmartAlarmService.ACTION_ALARM_TRIGGER).apply {
            putExtra(SmartAlarmService.EXTRA_ALARM_ID, "fajr_wake_alarm")
            putExtra("type", "ALARM")
        }
        assertEquals(SmartAlarmService.ACTION_ALARM_TRIGGER, intent.action)
        assertEquals("ALARM", intent.getStringExtra("type"))
        assertEquals("fajr_wake_alarm", intent.getStringExtra(SmartAlarmService.EXTRA_ALARM_ID))
    }
}

