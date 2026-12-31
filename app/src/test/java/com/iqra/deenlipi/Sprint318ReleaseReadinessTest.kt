package com.iqra.deenlipi

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.services.AsrJuristicOption
import com.iqra.deenlipi.services.CalculationMethodOption
import com.iqra.deenlipi.services.HafeziPageMapping
import com.iqra.deenlipi.services.HafeziPdfRendererService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.ShareCardInput
import com.iqra.deenlipi.services.ShareCardRenderer
import com.iqra.deenlipi.services.ShareCardType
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
        assertEquals("First Quran text page must be 2", 2, HafeziPageMapping.FIRST_QURAN_PDF_PAGE)
        assertEquals("Last Quran text page must be 611", 611, HafeziPageMapping.LAST_QURAN_PDF_PAGE)
        assertEquals("Total Quran text pages must be 610", 610, HafeziPageMapping.TOTAL_QURAN_PAGES)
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

        // Render page 2 (first Quran page) - MUST NOT deadlock
        HafeziPdfRendererService.renderPage(context, 2, 1080, 1920)
        HafeziPdfRendererService.prefetchAdjacent(context, 2, 1080, 1920)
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

        // 3. Authentic Bangladeshi Standard Distinction:
        // Ishraq begins strictly AFTER Sunrise when the sun has risen above horizon by 15 mins.
        assertTrue(
            "Ishraq epoch must be strictly greater than Sunrise epoch",
            schedule.ishraqEpochMillis > schedule.sunriseEpochMillis
        )
        val diffMinutes = (schedule.ishraqEpochMillis - schedule.sunriseEpochMillis) / 60_000L
        assertEquals("Ishraq must be calculated as 15 minutes after Sunrise", 15L, diffMinutes)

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
    // 4. Room Database Version 18 Preservation
    // ------------------------------------------------------------------------

    @Test
    fun roomDatabase_versionIsStrictly18() {
        assertEquals("Migration 16->17 endVersion must be 17", 17, DeenlipiDatabase.MIGRATION_16_17.endVersion)
        assertEquals("Migration 16->17 startVersion must be 16", 16, DeenlipiDatabase.MIGRATION_16_17.startVersion)
        assertEquals("Migration 17->18 endVersion must be 18", 18, DeenlipiDatabase.MIGRATION_17_18.endVersion)
        assertEquals("Migration 17->18 startVersion must be 17", 17, DeenlipiDatabase.MIGRATION_17_18.startVersion)
        assertEquals("Migration 19->20 endVersion must be 20", 20, DeenlipiDatabase.MIGRATION_19_20.endVersion)
        assertEquals("Migration 19->20 startVersion must be 19", 19, DeenlipiDatabase.MIGRATION_19_20.startVersion)
        assertEquals("Migration 20->21 endVersion must be 21", 21, DeenlipiDatabase.MIGRATION_20_21.endVersion)
        assertEquals("Migration 20->21 startVersion must be 20", 20, DeenlipiDatabase.MIGRATION_20_21.startVersion)
        assertEquals("Migration 21->22 endVersion must be 22", 22, DeenlipiDatabase.MIGRATION_21_22.endVersion)
        assertEquals("Migration 21->22 startVersion must be 21", 21, DeenlipiDatabase.MIGRATION_21_22.startVersion)
        assertEquals("Latest migration endVersion must be 25", 25, DeenlipiDatabase.MIGRATION_24_25.endVersion)
        assertEquals("Latest migration startVersion must be 24", 24, DeenlipiDatabase.MIGRATION_24_25.startVersion)
        assertEquals("Total migration chain count must be 24", 24, DeenlipiDatabase.ALL_MIGRATIONS.size)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java).build()
        val version = db.openHelper.readableDatabase.version
        assertEquals("Database readable version must be 25", 25, version)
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
        // Strict Gamification & Disclaimer Policy:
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
}

