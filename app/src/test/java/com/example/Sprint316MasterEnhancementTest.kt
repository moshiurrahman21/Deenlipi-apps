package com.example

import com.example.config.BengaliFormat
import com.example.services.GardenType
import com.example.services.GrowthStage
import com.example.services.HafeziPageMapping
import com.example.services.JannahGardenService
import com.example.services.LifeGrowthService
import com.example.services.ProphetLifestyleService
import com.example.services.SleepManagementService
import com.example.services.SmartAlarmItem
import com.example.services.SmartAlarmService
import com.example.ui.dialogs.MathChallenge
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
    // 2. Amar Bagan Advanced Continuous Gamification (Requirement 11)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun amarBagan_growthStages_expandBeyondStage5Continuously() {
        val stages = GrowthStage.entries
        assertTrue("Must have at least 9 stages", stages.size >= 9)

        val dormant = GrowthStage.fromId("DORMANT")
        val mature = GrowthStage.fromId("MATURE")
        val flowering = GrowthStage.fromId("FLOWERING")
        val fruitful = GrowthStage.fromId("FRUITFUL")
        val orchard = GrowthStage.fromId("LUSH_ORCHARD")
        val eternal = GrowthStage.fromId("ETERNAL_BLOSSOM")

        assertEquals(0, dormant.visualTier)
        assertEquals(4, mature.visualTier)
        assertEquals(5, flowering.visualTier)
        assertEquals(6, fruitful.visualTier)
        assertEquals(7, orchard.visualTier)
        assertEquals(8, eternal.visualTier)

        assertEquals("পুষ্পিত স্তর", flowering.labelBn)
        assertEquals("ফলবান বৃক্ষ", fruitful.labelBn)
        assertEquals("সমৃদ্ধ কানন", orchard.labelBn)
        assertEquals("চিরসবুজ বাগান", eternal.labelBn)
    }

    @Test
    fun jannahGarden_calculatesAdvancedStages() {
        assertEquals(GrowthStage.DORMANT, JannahGardenService.calculateSymbolicStage(0))
        assertEquals(GrowthStage.SEED, JannahGardenService.calculateSymbolicStage(2))
        assertEquals(GrowthStage.SPROUT, JannahGardenService.calculateSymbolicStage(9))
        assertEquals(GrowthStage.GROWING, JannahGardenService.calculateSymbolicStage(32))
        assertEquals(GrowthStage.MATURE, JannahGardenService.calculateSymbolicStage(120))
        assertEquals(GrowthStage.FLOWERING, JannahGardenService.calculateSymbolicStage(250))
        assertEquals(GrowthStage.FRUITFUL, JannahGardenService.calculateSymbolicStage(500))
        assertEquals(GrowthStage.LUSH_ORCHARD, JannahGardenService.calculateSymbolicStage(1000))
        assertEquals(GrowthStage.ETERNAL_BLOSSOM, JannahGardenService.calculateSymbolicStage(2000))
    }

    @Test
    fun lifeGarden_calculatesAdvancedStages() {
        assertEquals(GrowthStage.DORMANT, LifeGrowthService.calculateStage(0))
        assertEquals(GrowthStage.SEED, LifeGrowthService.calculateStage(2))
        assertEquals(GrowthStage.SPROUT, LifeGrowthService.calculateStage(6))
        assertEquals(GrowthStage.GROWING, LifeGrowthService.calculateStage(14))
        assertEquals(GrowthStage.MATURE, LifeGrowthService.calculateStage(30))
        assertEquals(GrowthStage.FLOWERING, LifeGrowthService.calculateStage(50))
        assertEquals(GrowthStage.FRUITFUL, LifeGrowthService.calculateStage(100))
        assertEquals(GrowthStage.LUSH_ORCHARD, LifeGrowthService.calculateStage(200))
        assertEquals(GrowthStage.ETERNAL_BLOSSOM, LifeGrowthService.calculateStage(500))
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. Smart Wake-up Alarm & Dismissal Challenge (Requirements 3 & 4)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun smartAlarmService_hasAuthenticWakeUpDuaAndSunnahMetadata() {
        assertTrue(SmartAlarmService.WAKE_UP_DUA_ARABIC.isNotBlank())
        assertTrue(SmartAlarmService.WAKE_UP_DUA_TRANSLITERATION.contains("আলহামদুলিল্লাহিল্লাজি"))
        assertTrue(SmartAlarmService.WAKE_UP_DUA_MEANING.contains("জীবিত করলেন"))
        assertTrue(SmartAlarmService.WAKE_UP_DUA_SOURCE.contains("বুখারী"))
        assertTrue(SmartAlarmService.SUNNAH_FACE_WIPE_REMINDER.contains("মুখমণ্ডল"))

        val defaultAlarms = SmartAlarmService.getDefaultAlarms()
        assertTrue(defaultAlarms.isNotEmpty())
        val fajrAlarm = defaultAlarms.first { it.id == "fajr_wake_alarm" }
        assertEquals("04:45", fajrAlarm.time24)
        assertTrue(fajrAlarm.isIslamicWakeUpDuaEnabled)
        assertTrue(fajrAlarm.isMathChallengeEnabled)
    }

    @Test
    fun mathChallenge_generatesCorrectQuestionsAndAnswers() {
        val addChallenge = MathChallenge(num1 = 15, num2 = 8, isAddition = true)
        assertEquals(23, addChallenge.correctAnswer)
        assertTrue(addChallenge.questionTextBn.contains("+"))

        val subChallenge = MathChallenge(num1 = 30, num2 = 12, isAddition = false)
        assertEquals(18, subChallenge.correctAnswer)
        assertTrue(subChallenge.questionTextBn.contains("-"))
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4. Sleep Cycle & Sleep Management (Requirement 5)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun sleepManagementService_calculatesDurationAccurately() {
        // Same night
        val dur1 = SleepManagementService.calculateDurationMinutes("21:00", "23:30")
        assertEquals(150, dur1)

        // Across midnight: 22:30 to 04:45 -> 1.5h + 4.75h = 6h 15m = 375 mins
        val durCross = SleepManagementService.calculateDurationMinutes("22:30", "04:45")
        assertEquals(375, durCross)

        // 23:00 to 05:00 -> 360 mins (6 hours)
        val dur6 = SleepManagementService.calculateDurationMinutes("23:00", "05:00")
        assertEquals(360, dur6)
    }

    @Test
    fun sleepManagementService_hasAuthenticSunnahPrinciplesAndNoFalseClaims() {
        val principles = SleepManagementService.verifiedSunnahSleepPrinciples
        assertEquals(6, principles.size)

        principles.forEach { p ->
            assertTrue(p.titleBn.isNotBlank())
            assertTrue(p.descriptionBn.isNotBlank())
            assertTrue(p.hadithSourceBn.contains("বুখারী") || p.hadithSourceBn.contains("মুসলিম") || p.hadithSourceBn.contains("তিরমিযী"))
        }

        // Grounding disclaimer
        assertTrue(SleepManagementService.SLEEP_CYCLE_DISCLAIMER_BN.contains("ইইজি (EEG)"))
        assertTrue(SleepManagementService.SLEEP_CYCLE_DISCLAIMER_BN.contains("সুন্নাহ"))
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
        assertEquals(3, HafeziPageMapping.FIRST_QURAN_PDF_PAGE)
        assertEquals(613, HafeziPageMapping.LAST_QURAN_PDF_PAGE)
        assertEquals(614, HafeziPageMapping.KHATMUL_QURAN_PDF_PAGE)

        val meta1 = HafeziPageMapping.getPageMetadata(1, emptyList())
        assertEquals(1, meta1.pdfPageNumber)
        assertTrue(meta1.displayTitleBn.contains("হাফেজী কুরআন"))

        val p3 = HafeziPageMapping.getPageMetadata(3, emptyList())
        assertEquals(3, p3.pdfPageNumber)
        assertEquals(1, p3.quranPageNumber)
        assertEquals(1, p3.juzNumber)
        assertTrue(p3.displaySubtitleBn.contains("পারা ১"))

        val p614 = HafeziPageMapping.getPageMetadata(614, emptyList())
        assertEquals(614, p614.pdfPageNumber)
        assertEquals(30, p614.juzNumber)
        assertTrue(p614.displayTitleBn.contains("খতমুল কুরআন দুআ"))
    }
}
