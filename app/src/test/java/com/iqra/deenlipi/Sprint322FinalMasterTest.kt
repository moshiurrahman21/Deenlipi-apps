package com.iqra.deenlipi

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.services.AcademyUserStats
import com.iqra.deenlipi.services.DuaCategory
import com.iqra.deenlipi.services.IslamicCalendarService
import com.iqra.deenlipi.services.IslamicQuizBankService
import com.iqra.deenlipi.services.MasnunDuaService
import com.iqra.deenlipi.services.QuizCategory
import com.iqra.deenlipi.services.QuizLevel
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.RamadanService
import com.iqra.deenlipi.ui.screens.IslamicLearningHubScreen
import com.iqra.deenlipi.ui.screens.MasnunDuaScreen
import com.iqra.deenlipi.ui.screens.NooraniQuranScreen
import com.iqra.deenlipi.ui.screens.QuranReaderScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class Sprint322FinalMasterTest {

    @get:Rule
    val composeRule = createComposeRule()

    // =========================================================================
    // PHASE 8: HIJRI DATE, ARABIC YEAR & MONTH STANDARDIZATION
    // =========================================================================

    @Test
    fun phase8_arabicDigitsAndHijriMonthStandardization_areAccurate() {
        assertEquals("١٤٤٨", BengaliFormat.toArabicDigits("1448"))
        assertEquals("١٤٤٨", BengaliFormat.arabicNumber(1448))

        // Check Jumada al-Akhirah (month 6) directly via calendar date (2026-11-18 -> Jumada al-Akhirah 1448)
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.NOVEMBER, 18, 12, 0, 0)
        }
        val hijri = RamadanService.computeRamadanCalendarInfo(
            nowMillis = cal.timeInMillis,
            hijriDayOffset = 0
        )
        assertEquals(6, hijri.hijriMonth)
        assertEquals("জুমাদাল আখিরাহ", hijri.monthNameBn)
        assertFalse(hijri.formattedBn.contains("জুমাদাস সানি"))
        assertTrue(hijri.monthNameAr.isNotBlank())
        assertTrue(
            "Arabic Hijri year must end with هـ",
            hijri.arabicYearFormatted.endsWith("هـ")
        )
        assertTrue(
            "Arabic Hijri date must contain Arabic month name",
            hijri.arabicDateFormatted.contains(hijri.monthNameAr)
        )
        assertTrue(
            "Moon-sighting advisory note must mention চাঁদ দেখা",
            IslamicCalendarService.HIJRI_MOON_SIGHTING_NOTE_BN.contains("চাঁদ দেখা")
        )
    }

    // =========================================================================
    // PHASE 6: EXPANDED MASNUN DUA LIBRARY (55 DUAS, 10 CATEGORIES, UI CONTROLS)
    // =========================================================================

    @Test
    fun phase6_masnunDuaLibrary_hasExpandedAuthenticCoverageAcrossAllCategories() {
        val duas = MasnunDuaService.verifiedDuas
        assertTrue("Expected at least 50 verified Masnun Duas, found ${duas.size}", duas.size >= 50)
        assertEquals("All Dua IDs must be unique", duas.size, duas.map { it.id }.toSet().size)

        // Every single category must be populated
        DuaCategory.entries.forEach { cat ->
            val inCat = duas.filter { it.category == cat }
            assertTrue("Category ${cat.name} must have at least 2 duas", inCat.size >= 2)
        }

        // Every dua must carry authentic Arabic, pronunciation, Bengali meaning, and reference
        duas.forEach { d ->
            assertTrue("Missing Arabic for ${d.id}", d.arabicText.isNotBlank())
            assertTrue("Missing pronunciation for ${d.id}", d.pronunciationBn.isNotBlank())
            assertTrue("Missing meaning for ${d.id}", d.meaningBn.isNotBlank())
            assertTrue("Missing reference for ${d.id}", d.referenceBn.isNotBlank())
            assertTrue("Missing hadith grading for ${d.id}", d.hadithGradingBn.isNotBlank())
        }

        val daily1 = MasnunDuaService.getDailyDua(1)
        val daily2 = MasnunDuaService.getDailyDua(2)
        assertTrue(daily1.id != daily2.id)
    }

    @Test
    fun phase6_masnunDuaScreen_rendersDailySpotlightAndInteractiveControls() {
        composeRule.setContent {
            DeenlipiTheme {
                MasnunDuaScreen(
                    favoriteDuaIds = emptySet(),
                    habits = emptyList(),
                    onToggleFavorite = {},
                    onAddDuaToAmal = { _, _, _ -> },
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("dua_daily_spotlight").assertIsDisplayed()
        composeRule.onNodeWithTag("dua_toggle_meaning_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("dua_font_plus").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("dua_font_minus").assertIsDisplayed().performClick()
    }

    // =========================================================================
    // PHASE 7: EXPANDED ISLAMIC QUIZ BANK (60 QUESTIONS, 15 CATEGORIES, 3 LEVELS)
    // =========================================================================

    @Test
    fun phase7_islamicQuizBank_has60NonRepetitiveQuestionsAcross15CategoriesAnd3Levels() {
        val questions = IslamicQuizBankService.allQuestions
        assertEquals("Expected exactly 60 researched quiz questions", 60, questions.size)
        assertEquals("All question IDs must be unique", 60, questions.map { it.id }.toSet().size)
        assertEquals("All question texts must be unique", 60, questions.map { it.questionBn }.toSet().size)
        assertEquals("Expected 15 Islamic learning categories", 15, QuizCategory.entries.size)

        // All 15 categories populated
        QuizCategory.entries.forEach { cat ->
            val count = questions.count { it.category == cat }
            assertTrue("Category ${cat.name} must have >= 4 questions (found $count)", count >= 4)
        }

        // All 3 difficulty levels populated (14 ADVANCED across non-kids categories, 20+ Beginner/Intermediate)
        QuizLevel.entries.forEach { lvl ->
            val count = questions.count { it.level == lvl }
            assertTrue("Level ${lvl.name} must have >= 14 questions (found $count)", count >= 14)
        }

        // Every question has valid options, correctIndex, explanation, reference, and honest alimReviewPending
        questions.forEach { q ->
            assertEquals("Each question must have 4 options: ${q.id}", 4, q.optionsBn.size)
            assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in 0..3)
            assertTrue("Missing explanation for ${q.id}", q.explanationBn.isNotBlank())
            assertTrue("Missing reference for ${q.id}", q.referenceBn.isNotBlank())
            assertTrue("Unreviewed questions must remain marked alimReviewPending: ${q.id}", q.alimReviewPending)
        }

        val daily = IslamicQuizBankService.getDailyQuiz(dayOfYear = 120, count = 5)
        assertEquals(5, daily.size)
        assertEquals(5, daily.map { it.id }.toSet().size)
    }

    @Test
    fun phase7_quizProgressAndWrongAnswerRevisionQueue_persistCorrectly() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("deenlipi_quiz_bank_prefs", android.content.Context.MODE_PRIVATE)
            .edit().clear().commit()

        val sampleQ = IslamicQuizBankService.allQuestions.first()

        // Answer wrongly -> added to wrongRevisionIds revision queue
        val afterWrong = IslamicQuizBankService.recordAnswer(
            context = context,
            questionId = sampleQ.id,
            isCorrect = false
        )
        assertTrue(sampleQ.id in afterWrong.wrongRevisionIds)
        assertEquals(1, afterWrong.answeredIds.size)
        assertEquals(0, afterWrong.correctIds.size)
        assertEquals(1, IslamicQuizBankService.getRevisionQuestions(context).size)

        // Retry and answer correctly -> removed from wrongRevisionIds, streak incremented
        val afterRight = IslamicQuizBankService.recordAnswer(
            context = context,
            questionId = sampleQ.id,
            isCorrect = true
        )
        assertFalse(sampleQ.id in afterRight.wrongRevisionIds)
        assertEquals(1, afterRight.answeredIds.size)
        assertEquals(1, afterRight.correctIds.size)
        assertEquals(1, afterRight.streakDays)
        assertEquals(0, IslamicQuizBankService.getRevisionQuestions(context).size)

        // Verify persistence reload
        val reloaded = IslamicQuizBankService.loadProgress(context)
        assertEquals(1, reloaded.answeredIds.size)
        assertEquals(1, reloaded.correctIds.size)
        assertEquals(1, reloaded.streakDays)
    }

    @Test
    fun phase7_islamicLearningHubScreen_launchesInteractiveDailyQuizAndShowsFeedback() {
        composeRule.setContent {
            DeenlipiTheme {
                IslamicLearningHubScreen(
                    academyStats = AcademyUserStats(
                        totalXp = 120,
                        completedLessonsCount = 3,
                        currentStreakDays = 2,
                        revisionDueCount = 0
                    ),
                    academyProgress = emptyList(),
                    todayDateKey = "2026-11-18",
                    onOpenAcademyLesson = {},
                    onOpenFullAcademy = {},
                    onOpenProphetLifestyle = {}
                )
            }
        }

        composeRule.onNodeWithTag("start_daily_quiz_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("quiz_session_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("quiz_opt_0").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("quiz_next_btn").assertExists()
    }

    // =========================================================================
    // PHASE 4: OFFLINE NOORANI QURAN & QAIDA + ENHANCED QURAN READER UX
    // =========================================================================

    @Test
    fun phase4_nooraniQuranScreen_works100PercentOfflineWithoutForcingPdfUpload() {
        var openedSurah = -1
        composeRule.setContent {
            DeenlipiTheme {
                NooraniQuranScreen(
                    onOpenSurahInNooraniStyle = { openedSurah = it },
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("noorani_quran_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("noorani_tab_qaida").assertIsDisplayed()
        composeRule.onNodeWithTag("noorani_tab_surahs").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("noorani_surah_1").assertIsDisplayed().performClick()
        assertEquals(1, openedSurah)
    }

    @Test
    fun phase4_quranReaderScreen_supportsFullScreenFloatingFontControlsAndWordMeaning() {
        var updatedArabicSize = 26f
        var updatedShowTranslation = true

        // Verify Bangladeshi Imdadia Al-Fatihah convention
        val context = RuntimeEnvironment.getApplication()
        val fatiha = QuranService.loadSurah(context, 1)
        assertEquals(7, fatiha?.ayahs?.size)
        assertTrue(QuranService.shouldShowHeaderBismillah(1))
        assertFalse(QuranService.shouldShowHeaderBismillah(9))
        assertTrue(QuranService.shouldShowHeaderBismillah(2))

        composeRule.setContent {
            DeenlipiTheme {
                QuranReaderScreen(
                    surahNumber = 1,
                    initialAyahNumber = 1,
                    bookmarks = emptyList(),
                    goal = QuranGoalEntity(arabicFontSize = 26f, bengaliFontSize = 16f, showTranslation = true),
                    onBack = {},
                    onNavigateSurah = { _, _ -> },
                    onToggleBookmark = { _, _, _, _ -> },
                    onRecordRead = { _, _, _, _ -> },
                    onUpdateDisplaySettings = { ar, _, tr ->
                        updatedArabicSize = ar
                        updatedShowTranslation = tr
                    }
                )
            }
        }

        // Test floating + Arabic font button
        composeRule.onNodeWithTag("quran_font_plus_btn").assertIsDisplayed().performClick()
        assertEquals(28f, updatedArabicSize, 0.01f)

        // Test quick Translation toggle
        composeRule.onNodeWithTag("quran_quick_translation_toggle").assertIsDisplayed().performClick()
        assertFalse(updatedShowTranslation)

        // Test Word-by-Word meaning toggle
        composeRule.onNodeWithTag("quran_quick_word_meaning_toggle").assertIsDisplayed().performClick()

        // Test Full-Screen toggle and Exit pill
        composeRule.onNodeWithTag("quran_reader_fullscreen_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("quran_reader_exit_fullscreen_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("quran_reader_fullscreen_btn").assertIsDisplayed()
    }
}
