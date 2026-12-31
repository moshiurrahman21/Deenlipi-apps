package com.iqra.deenlipi

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.HafeziPageMapping
import com.iqra.deenlipi.services.ProphetLifestyleService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Sprint316MasterEnhancementTest {

    // ─────────────────────────────────────────────────────────────────────────
    // 1. বাংলা সময়ের নাম সংশোধন (Bengali Time Names Correction)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun bengaliTimeNames_fajrAndEarlyDawn_isBhorNotSokal() {
        // Dawn hours: 04:00 - 05:59 must be ভোর
        assertEquals("ভোর", BengaliFormat.getBengaliTimePeriod(4, 0))
        assertEquals("ভোর", BengaliFormat.getBengaliTimePeriod(4, 45))
        assertEquals("ভোর", BengaliFormat.getBengaliTimePeriod(5, 0))
        assertEquals("ভোর", BengaliFormat.getBengaliTimePeriod(5, 30))

        val formatted5 = BengaliFormat.formatTime24ToBn12("05:00")
        assertEquals("ভোর ৫:০০", formatted5)
        assertFalse("Cannot contain সকাল", formatted5.contains("সকাল"))

        val hour5 = BengaliFormat.formatHourBn(5)
        assertEquals("ভোর ৫টা", hour5)
    }

    @Test
    fun bengaliTimeNames_morningMiddayAfternoonNight_areAccurate() {
        // সকাল: 06:00 - 11:59
        assertEquals("সকাল", BengaliFormat.getBengaliTimePeriod(6, 0))
        assertEquals("সকাল", BengaliFormat.getBengaliTimePeriod(11, 45))

        // দুপুর: 12:00 - 15:29
        assertEquals("দুপুর", BengaliFormat.getBengaliTimePeriod(12, 0))
        assertEquals("দুপুর", BengaliFormat.getBengaliTimePeriod(13, 15))
        assertEquals("দুপুর", BengaliFormat.getBengaliTimePeriod(15, 20))

        // বিকেল: 15:30 - 17:14
        assertEquals("বিকেল", BengaliFormat.getBengaliTimePeriod(15, 35))
        assertEquals("বিকেল", BengaliFormat.getBengaliTimePeriod(16, 45))

        // রাত: 19:15 - 03:59
        assertEquals("রাত", BengaliFormat.getBengaliTimePeriod(20, 0))
        assertEquals("রাত", BengaliFormat.getBengaliTimePeriod(23, 30))
        assertEquals("রাত", BengaliFormat.getBengaliTimePeriod(2, 0))
    }

    @Test
    fun bengaliTimeNames_maghrib_isShondhaNotBikal() {
        // Maghrib dusk hours: 17:15 - 19:14 must be সন্ধ্যা
        assertEquals("সন্ধ্যা", BengaliFormat.getBengaliTimePeriod(17, 30))
        assertEquals("সন্ধ্যা", BengaliFormat.getBengaliTimePeriod(18, 0))
        assertEquals("সন্ধ্যা", BengaliFormat.getBengaliTimePeriod(18, 45))

        // When prayerKey is provided, Maghrib is ALWAYS সন্ধ্যা
        assertEquals("সন্ধ্যা", BengaliFormat.getBengaliTimePeriod(17, 10, "maghrib"))
        assertEquals("সন্ধ্যা", BengaliFormat.getBengaliTimePeriod(18, 15, "maghrib"))

        val maghribFormatted = BengaliFormat.formatTime24ToBn12("17:45", "maghrib")
        assertEquals("সন্ধ্যা ৫:৪৫", maghribFormatted)
        assertFalse("Maghrib cannot be বিকাল", maghribFormatted.contains("বিকাল"))
        assertFalse("Maghrib cannot be বিকেল", maghribFormatted.contains("বিকেল"))
    }

    @Test
    fun bengaliTimeNames_prayerKeys_formatCorrectly() {
        assertEquals("ভোর", BengaliFormat.getBengaliTimePeriod(5, 15, "fajr"))
        assertEquals("দুপুর", BengaliFormat.getBengaliTimePeriod(13, 0, "dhuhr"))
        assertEquals("বিকেল", BengaliFormat.getBengaliTimePeriod(16, 30, "asr"))
        assertEquals("সন্ধ্যা", BengaliFormat.getBengaliTimePeriod(18, 10, "maghrib"))
        assertEquals("রাত", BengaliFormat.getBengaliTimePeriod(19, 45, "isha"))
        assertEquals("রাত", BengaliFormat.getBengaliTimePeriod(3, 30, "tahajjud"))
        assertEquals("ভোর", BengaliFormat.getBengaliTimePeriod(4, 30, "sehri"))
        assertEquals("সন্ধ্যা", BengaliFormat.getBengaliTimePeriod(18, 5, "iftar"))
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 5. Prophet Muhammad ﷺ — 24-Hour Lifestyle & Sunnah (Requirement 7)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun prophetLifestyleService_hasVerifiedTimeSegmentsAndHadiths() {
        val segments = ProphetLifestyleService.lifestyleSegments
        assertEquals(5, segments.size)

        segments.forEach { seg ->
            assertTrue(seg.titleBn.isNotBlank())
            assertTrue(seg.periodBn.isNotBlank())
            assertTrue(seg.practices.isNotEmpty())
            seg.practices.forEach { practice ->
                assertTrue(practice.titleBn.isNotBlank())
                assertTrue(practice.hadithSourceBn.isNotBlank())
            }
        }

        val checklist = ProphetLifestyleService.dailySunnahChecklist
        assertEquals(8, checklist.size)
        checklist.forEach { item ->
            assertTrue(item.titleBn.isNotBlank())
            assertTrue(item.hadithCitationBn.isNotBlank())
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 6. Hafezi Quran Page Mapping & Integrity (Requirement 8)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun hafeziPageMapping_verifiesPages() {
        assertEquals(614, HafeziPageMapping.TOTAL_PDF_PAGES)
        assertEquals(2, HafeziPageMapping.FIRST_QURAN_PDF_PAGE)
        assertEquals(611, HafeziPageMapping.LAST_QURAN_PDF_PAGE)
        assertEquals(612, HafeziPageMapping.KHATMUL_QURAN_PDF_PAGE)

        val meta1 = HafeziPageMapping.getPageMetadata(1, emptyList())
        assertEquals(1, meta1.pdfPageNumber)
        assertTrue(meta1.displayTitleBn.contains("হাফেজী কুরআন"))

        val p2 = HafeziPageMapping.getPageMetadata(2, emptyList())
        assertEquals(2, p2.pdfPageNumber)
        assertEquals(2, p2.quranPageNumber)
        assertEquals(1, p2.juzNumber)
        assertTrue(p2.displaySubtitleBn.contains("পারা ১"))

        val p612 = HafeziPageMapping.getPageMetadata(612, emptyList())
        assertEquals(612, p612.pdfPageNumber)
        assertEquals(30, p612.juzNumber)
        assertTrue(p612.displayTitleBn.contains("খতমুল কুরআন দুআ"))
    }
}
