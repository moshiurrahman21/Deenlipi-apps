package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppSettingsEntity
import com.example.data.QuranGoalEntity
import com.example.services.HafeziPageMapping
import com.example.services.IslamicCalendarService
import com.example.services.PrayerTimelineCategory
import com.example.services.QuranEditionManager
import com.example.services.QuranEditionType
import com.example.services.QuranService
import com.example.state.DinlipiUiState
import com.example.ui.screens.AmalScreen
import com.example.ui.screens.HafeziJumpDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuranHomeScreen
import com.example.ui.theme.DinlipiTheme
import com.example.ui.theme.MushafAccentGreen
import com.example.ui.theme.MushafDarkAccent
import com.example.ui.theme.MushafDarkBg
import com.example.ui.theme.MushafDarkTextPrimary
import com.example.ui.theme.MushafParchment
import com.example.ui.theme.MushafTextPrimary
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
        assertEquals(0xFFFAF7EE.toInt(), MushafParchment.value.shr(32).toInt())
        assertEquals(0xFF26382D.toInt(), MushafTextPrimary.value.shr(32).toInt())
        assertEquals(0xFF52765B.toInt(), MushafAccentGreen.value.shr(32).toInt())
        assertEquals(0xFF131518.toInt(), MushafDarkBg.value.shr(32).toInt())
        assertEquals(0xFFF3F0E8.toInt(), MushafDarkTextPrimary.value.shr(32).toInt())
        assertEquals(0xFF73A37D.toInt(), MushafDarkAccent.value.shr(32).toInt())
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

        // 1. Mushaf <-> PDF page accuracy
        assertEquals(3, HafeziPageMapping.mushafPageToPdfPage(1))
        assertEquals(47, HafeziPageMapping.mushafPageToPdfPage(45))
        assertEquals(613, HafeziPageMapping.mushafPageToPdfPage(611))
        assertNull(HafeziPageMapping.pdfPageToMushafPage(1))
        assertNull(HafeziPageMapping.pdfPageToMushafPage(2))
        assertEquals(1, HafeziPageMapping.pdfPageToMushafPage(3))
        assertEquals(611, HafeziPageMapping.pdfPageToMushafPage(613))
        assertNull(HafeziPageMapping.pdfPageToMushafPage(614))

        // 2. Surah Al-Fatihah Bismillah & Ayah 1-7 verification
        val fatihah = QuranService.loadSurah(context, 1)!!
        assertEquals(7, fatihah.totalAyahs)
        assertEquals(7, fatihah.ayahs.size)
        assertFalse("Surah Al-Fatihah must NOT duplicate Bismillah header", QuranService.shouldShowHeaderBismillah(1))
        assertFalse("Surah At-Tawbah must NOT show Bismillah header", QuranService.shouldShowHeaderBismillah(9))
        assertTrue("Surah Al-Baqarah MUST show Bismillah header", QuranService.shouldShowHeaderBismillah(2))
        assertTrue(fatihah.ayahs[0].textAr.startsWith("بِسْمِ"))

        // 3. SHA-256 verification & corrupted PDF rejection
        val badFile = File(context.cacheDir, "corrupt_test.pdf").apply { writeText("NOT_A_PDF") }
        assertFalse(QuranEditionManager.hasValidPdfHeader(badFile))
        badFile.delete()

        val hafeziStatus = QuranEditionManager.verifyEditionIntegrity(context, QuranEditionType.HAFEZI_15_LINE)
        assertTrue("Bundled Hafezi PDF must be installed", hafeziStatus.isInstalledOffline)
        assertTrue("Bundled Hafezi PDF SHA-256 integrity must pass", hafeziStatus.isIntegrityVerified)
    }

    @Test
    fun homeDashboard_displaysDateCardTimelineAndOpensMonthlyCalendar() {
        val state = DinlipiUiState(
            isInitialized = true,
            todayDate = "2026-11-18",
            todayReadableBn = "১৮ নভেম্বর, ২০২৬"
        )
        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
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
    fun quranHomeScreen_displaysBothHafiziAndNooraniEditionsAndAttribution() {
        composeRule.setContent {
            DinlipiTheme(darkTheme = true) {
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
        composeRule.onNodeWithTag("noorani_mushaf_banner_card").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_source_attribution").assertIsDisplayed()
    }

    @Test
    fun hafeziJumpDialog_supportsMushafPageConversionMode() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val surahs = QuranService.getSurahsMeta(context)
        var resolvedPdfPage: Int? = null

        composeRule.setContent {
            DinlipiTheme {
                HafeziJumpDialog(
                    currentPage = 3,
                    surahsMeta = surahs,
                    bookmarkedPages = emptySet(),
                    onDismiss = {},
                    onSelectPage = { resolvedPdfPage = it }
                )
            }
        }

        // Switch to Mushaf page mode (1..611): typing "১" must resolve to PDF page 3
        composeRule.onNodeWithTag("jump_mode_mushaf_btn").performClick()
        composeRule.onNodeWithTag("jump_page_input").performTextInput("১")
        composeRule.onNodeWithTag("jump_page_submit_btn").performClick()
        assertEquals("Mushaf page 1 must jump to PDF page 3", 3, resolvedPdfPage)
    }

    @Test
    fun amalScreen_consolidatesTasbihAndExpandsOverviewDashboard() {
        var openedUnifiedTasbih = false
        composeRule.setContent {
            DinlipiTheme {
                AmalScreen(
                    state = DinlipiUiState(isInitialized = true, todayDate = "2026-11-18"),
                    selectedSubTab = 3,
                    onSelectSubTab = {},
                    onRecordPrayer = { _, _, _, _, _ -> },
                    onClearPrayerRecord = { _, _ -> },
                    onToggleSunnah = { _, _, _ -> },
                    onUpdateSettings = {},
                    onShowToast = {},
                    onSaveHabit = { _, _, _ -> },
                    onDeleteHabit = {},
                    onAdjustHabitCount = { _, _ -> },
                    onSelectDistrict = {},
                    onIncrementTasbih = {},
                    onResetTasbih = {},
                    onUpdateTasbihConfig = { _, _, _ -> },
                    onSaveSavingsGoal = { _, _, _, _ -> },
                    onAddSavingsDeposit = { _, _, _ -> },
                    onMarkSavingsGoalDonated = {},
                    onDeleteSavingsGoal = {},
                    onGoToTasbih = { openedUnifiedTasbih = true }
                )
            }
        }

        // Collapsible overview bar works
        composeRule.onNodeWithTag("amal_overview_dashboard_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("amal_overview_toggle").performClick()

        // Duplicate inline tasbih tap counter is gone; tapping tasbih_card launches single unified DigitalTasbihScreen
        composeRule.onNodeWithTag("tasbih_tap_button").assertDoesNotExist()
        composeRule.onNodeWithTag("islamic_corner_lazy_list")
            .performScrollToNode(hasTestTag("tasbih_card"))
        composeRule.onNodeWithTag("tasbih_card").assertIsDisplayed().performClick()
        assertTrue("Tapping tasbih_card must open unified DigitalTasbihScreen", openedUnifiedTasbih)
    }
}
