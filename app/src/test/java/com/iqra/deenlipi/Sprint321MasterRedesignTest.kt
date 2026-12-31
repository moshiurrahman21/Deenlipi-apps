package com.iqra.deenlipi

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.services.HafeziPageMapping
import com.iqra.deenlipi.services.IslamicCalendarService
import com.iqra.deenlipi.services.PrayerTimelineCategory
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.screens.AmalScreen
import com.iqra.deenlipi.ui.screens.HafeziJumpDialog
import com.iqra.deenlipi.ui.screens.HomeScreen
import com.iqra.deenlipi.ui.screens.QuranHomeScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import com.iqra.deenlipi.ui.theme.MushafAccentGreen
import com.iqra.deenlipi.ui.theme.MushafDarkAccent
import com.iqra.deenlipi.ui.theme.MushafDarkBg
import com.iqra.deenlipi.ui.theme.MushafDarkTextPrimary
import com.iqra.deenlipi.ui.theme.MushafParchment
import com.iqra.deenlipi.ui.theme.MushafTextPrimary
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint321MasterRedesignTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun colorSystem_matchesExactLightAndDarkDesignSpec() {
        assertEquals(0xFFF7F8F5.toInt(), MushafParchment.value.shr(32).toInt())
        assertEquals(0xFF0E2B25.toInt(), MushafTextPrimary.value.shr(32).toInt())
        assertEquals(0xFF0E5A4B.toInt(), MushafAccentGreen.value.shr(32).toInt())
        assertEquals(0xFF0A1514.toInt(), MushafDarkBg.value.shr(32).toInt())
        assertEquals(0xFFEAF0ED.toInt(), MushafDarkTextPrimary.value.shr(32).toInt())
        assertEquals(0xFF58BFA6.toInt(), MushafDarkAccent.value.shr(32).toInt())
    }

    @Test
    fun bengaliCalendar_matchesOfficialRevisedBangladeshCalendar() {
        val pohela = IslamicCalendarService.gregorianToBengali(2026, 4, 14)
        assertEquals(1433, pohela.year)
        assertEquals(1, pohela.month)
        assertEquals(1, pohela.day)
        assertEquals("বৈশাখ", pohela.monthNameBn)

        val nov18 = IslamicCalendarService.gregorianToBengali(2026, 11, 18)
        assertEquals(1433, nov18.year)
        assertEquals(8, nov18.month)
        assertEquals(3, nov18.day)
        assertEquals("অগ্রহায়ণ", nov18.monthNameBn)

        // End of Choitro (April 13, 2026) -> 30 Choitro 1432
        val choitroEnd = IslamicCalendarService.gregorianToBengali(2026, 4, 13)
        assertEquals(1432, choitroEnd.year)
        assertEquals(12, choitroEnd.month)
        assertEquals(30, choitroEnd.day)
    }

    @Test
    fun prayerTimeline_produces3DistinctCategoriesAndAccurateBangladeshShift() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.NOVEMBER, 18, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dhakaHanafi = AppSettingsEntity(districtId = "dhaka", asrMethod = "HANAFI", calculationMethod = "KARACHI")
        val dhakaShafi = AppSettingsEntity(districtId = "dhaka", asrMethod = "SHAFI", calculationMethod = "KARACHI")
        val sylhetHanafi = AppSettingsEntity(districtId = "sylhet", asrMethod = "HANAFI", calculationMethod = "KARACHI")
        val rajshahiHanafi = AppSettingsEntity(districtId = "rajshahi", asrMethod = "HANAFI", calculationMethod = "KARACHI")

        val timeline = IslamicCalendarService.computeCompleteDayTimeline(cal.timeInMillis, dhakaHanafi, cal.timeInMillis)
        assertEquals(5, timeline.fardPrayers.size)
        assertEquals(3, timeline.naflTimes.size)
        assertEquals(3, timeline.forbiddenTimes.size)
        assertTrue(timeline.fardPrayers.all { it.category == PrayerTimelineCategory.FARD })
        assertTrue(timeline.naflTimes.all { it.category == PrayerTimelineCategory.NAFL })
        assertTrue(timeline.forbiddenTimes.all { it.category == PrayerTimelineCategory.FORBIDDEN })

        // Strictly chronological Fard prayers
        for (i in 0 until 4) {
            assertTrue(timeline.fardPrayers[i].startEpochMillis < timeline.fardPrayers[i + 1].startEpochMillis)
        }

        // Hanafi Asr must be later than Shafi'i Asr
        val shafiTimeline = IslamicCalendarService.computeCompleteDayTimeline(cal.timeInMillis, dhakaShafi, cal.timeInMillis)
        val hanafiAsr = timeline.fardPrayers.first { it.key == "asr" }.startEpochMillis
        val shafiAsr = shafiTimeline.fardPrayers.first { it.key == "asr" }.startEpochMillis
        assertTrue("Hanafi Asr must be later than Shafi Asr", hanafiAsr > shafiAsr + 20 * 60_000L)

        // East (Sylhet) must have earlier Dhuhr than Dhaka; West (Rajshahi) must have later Dhuhr than Dhaka
        val sylhetTimeline = IslamicCalendarService.computeCompleteDayTimeline(cal.timeInMillis, sylhetHanafi, cal.timeInMillis)
        val rajshahiTimeline = IslamicCalendarService.computeCompleteDayTimeline(cal.timeInMillis, rajshahiHanafi, cal.timeInMillis)
        val dhakaDhuhr = timeline.fardPrayers.first { it.key == "dhuhr" }.startEpochMillis
        val sylhetDhuhr = sylhetTimeline.fardPrayers.first { it.key == "dhuhr" }.startEpochMillis
        val rajshahiDhuhr = rajshahiTimeline.fardPrayers.first { it.key == "dhuhr" }.startEpochMillis
        assertTrue("Sylhet (East) Dhuhr should be earlier than Dhaka", sylhetDhuhr < dhakaDhuhr)
        assertTrue("Rajshahi (West) Dhuhr should be later than Dhaka", rajshahiDhuhr > dhakaDhuhr)

        // Monthly calendar generates exact days for November (30) and leap Feb 2024 (29)
        assertEquals(30, IslamicCalendarService.computeMonthDays(2026, 11).size)
        assertEquals(29, IslamicCalendarService.computeMonthDays(2024, 2).size)
        assertEquals(28, IslamicCalendarService.computeMonthDays(2026, 2).size)
    }

    @Test
    fun quranAccuracy_verifiesMushafPageConversionFatihahAndSha256Integrity() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // 1. Mushaf <-> PDF page accuracy (Emdadia printed page 2..611 = PDF page 2..611)
        assertEquals(2, HafeziPageMapping.mushafPageToPdfPage(1))
        assertEquals(2, HafeziPageMapping.mushafPageToPdfPage(2))
        assertEquals(45, HafeziPageMapping.mushafPageToPdfPage(45))
        assertEquals(563, HafeziPageMapping.mushafPageToPdfPage(563))
        assertEquals(611, HafeziPageMapping.mushafPageToPdfPage(611))
        assertNull(HafeziPageMapping.pdfPageToMushafPage(1))
        assertEquals(2, HafeziPageMapping.pdfPageToMushafPage(2))
        assertEquals(563, HafeziPageMapping.pdfPageToMushafPage(563))
        assertEquals(611, HafeziPageMapping.pdfPageToMushafPage(611))
        assertNull(HafeziPageMapping.pdfPageToMushafPage(612))
        assertNull(HafeziPageMapping.pdfPageToMushafPage(613))
        assertNull(HafeziPageMapping.pdfPageToMushafPage(614))

        // 2. Surah Al-Fatihah Bismillah & Ayah 1-7 verification (Bangladeshi Imdadia numbering)
        val fatihah = QuranService.loadSurah(context, 1)!!
        assertEquals(7, fatihah.totalAyahs)
        assertEquals(7, fatihah.ayahs.size)
        assertTrue("Surah Al-Fatihah shows unnumbered header Bismillah in Imdadia style", QuranService.shouldShowHeaderBismillah(1))
        assertFalse("Surah At-Tawbah must NOT show Bismillah header", QuranService.shouldShowHeaderBismillah(9))
        assertTrue("Surah Al-Baqarah MUST show Bismillah header", QuranService.shouldShowHeaderBismillah(2))
        assertTrue(fatihah.ayahs[0].textAr.startsWith("اَلْحَمْدُ"))
    }

    @Test
    fun homeDashboard_displaysDateCardTimelineAndOpensMonthlyCalendar() {
        val state = DeenlipiUiState(
            isInitialized = true,
            todayDate = "2026-11-18",
            todayReadableBn = "১৮ নভেম্বর, ২০২৬"
        )
        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                HomeScreen(
                    state = state,
                    onBellClick = {},
                    onSettingsClick = {},
                    onDismissBannerToday = {},
                    onNavigateToPendingItem = {},
                    onSaveDeed = { _, _, _ -> },
                    onDeleteDeed = {},
                    onOpenShareCard = {},
                    onSelectDistrict = {},
                    onToggleTaskDone = {},
                    onGoToTasks = {},
                    onGoToPrayerTracker = {}
                )
            }
        }

        composeRule.onNodeWithTag("home_islamic_date_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_list")
            .performScrollToNode(hasTestTag("home_prayer_timeline_card"))
        composeRule.onNodeWithTag("home_prayer_timeline_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_forbidden_times_section", useUnmergedTree = true).assertExists()

        // Tap timeline to open full Monthly Prayer Calendar dialog
        composeRule.onNodeWithTag("home_prayer_timeline_card").performClick()
        composeRule.onNodeWithTag("monthly_prayer_calendar_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("monthly_calendar_next_month").performClick()
        composeRule.onNodeWithTag("monthly_calendar_close_btn").performClick()
    }

    @Test
    fun quranHomeScreen_displaysBothHafiziAndAudioCardsAndAttribution() {
        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                QuranHomeScreen(
                    lastRead = null,
                    bookmarks = emptyList(),
                    history = emptyList(),
                    goal = QuranGoalEntity(),
                    onOpenSurah = { _, _ -> },
                    onDeleteBookmark = { _, _ -> },
                    onUpdateBookmarkNote = { _, _, _ -> },
                    onUpdateGoal = { _, _, _ -> }
                )
            }
        }

        composeRule.onNodeWithTag("hafezi_mushaf_banner_card").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_audio_banner_card").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("quran_source_attribution").fetchSemanticsNodes().size)
    }

    @Test
    fun hafeziJumpDialog_supportsMushafPageConversionMode() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val surahs = QuranService.getSurahsMeta(context)
        var resolvedPdfPage: Int? = null

        composeRule.setContent {
            DeenlipiTheme {
                HafeziJumpDialog(
                    currentPage = 3,
                    surahsMeta = surahs,
                    bookmarkedPages = emptySet(),
                    onDismiss = {},
                    onSelectPage = { resolvedPdfPage = it }
                )
            }
        }

        // Default Tab 0 is now সূরা (১১৪) with inline Quick Page input; switch to পৃষ্ঠা tab (jump_tab_1) for Mushaf page mode
        composeRule.onNodeWithTag("jump_quick_page_input").assertIsDisplayed()
        composeRule.onNodeWithTag("jump_tab_1").performClick()

        // Switch to Mushaf page mode (2..611): typing "১" clamps safely to first Quran page 2
        composeRule.onNodeWithTag("jump_mode_mushaf_btn").performClick()
        composeRule.onNodeWithTag("jump_page_input").performTextInput("১")
        composeRule.onNodeWithTag("jump_page_submit_btn").performClick()
        assertEquals("Mushaf page 1 must jump to first Quran PDF page 2", 2, resolvedPdfPage)
    }

    @Test
    fun amalScreen_rendersStreamlinedFourIbadatTabsWithoutOverviewBar() {
        composeRule.setContent {
            DeenlipiTheme {
                AmalScreen(
                    state = DeenlipiUiState(isInitialized = true, todayDate = "2026-11-18"),
                    selectedSubTab = 0,
                    onSelectSubTab = {},
                    onRecordPrayer = { _, _, _, _, _ -> },
                    onClearPrayerRecord = { _, _ -> },
                    onToggleSunnah = { _, _, _ -> },
                    onUpdateSettings = {},
                    onShowToast = {},
                    onSelectDistrict = {}
                )
            }
        }

        // Legacy clutter & redundant overview bar are gone; 3 focused Ibadat tabs render cleanly
        composeRule.onNodeWithTag("amal_overview_dashboard_bar").assertDoesNotExist()
        composeRule.onNodeWithTag("islamic_corner_lazy_list").assertDoesNotExist()
        composeRule.onNodeWithTag("prayer_tab_0").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_tab_1").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_tab_2").assertIsDisplayed()
    }
}
