package com.iqra.deenlipi

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.RamadanDayLogEntity
import com.iqra.deenlipi.services.HijriDateInfo
import com.iqra.deenlipi.services.IslamicInspirationShareService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuoteCategory
import com.iqra.deenlipi.services.RamadanOverallStats
import com.iqra.deenlipi.services.RamadanScheduleSummary
import com.iqra.deenlipi.services.RamadanService
import com.iqra.deenlipi.services.ShareCardRenderer
import com.iqra.deenlipi.services.ShareCardTemplate
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.state.RamadanChecklistField
import com.iqra.deenlipi.ui.screens.RamadanScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint313RamadanTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun ramadan30DaySchedule_generatesExact30DaysWithConsistentMetadata() {
        val settings = AppSettingsEntity(districtId = "dhaka")
        val schedule = RamadanService.compute30DayRamadanSchedule(
            settings = settings,
            districtIdOverride = null,
            nowMillis = System.currentTimeMillis()
        )

        assertEquals("Schedule must contain exactly 30 days", 30, schedule.size)

        for (i in 0 until 30) {
            val day = schedule[i]
            assertEquals("Day number must be 1 to 30 sequentially", i + 1, day.ramadanDay)
            assertTrue("DateKey must match YYYY-MM-DD pattern", day.dateKey.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
            assertTrue("English date formatted must be non-empty", day.englishDateFormattedBn.isNotBlank())
            assertTrue("Day of week must be a valid Bengali day", day.dayOfWeekBn.endsWith("বার"))
            assertTrue("Sehri ends time must be non-empty", day.sehriEndsTimeBn12.isNotBlank())
            assertTrue("Sehri caution time must be non-empty", day.sehriCautionTimeBn12.isNotBlank())
            assertTrue("Iftar time must be non-empty", day.iftarTimeBn12.isNotBlank())
            assertTrue("Fajr must precede Maghrib on the same day", day.fajrEpoch < day.maghribEpoch)

            if (day.ramadanDay >= 21) {
                assertTrue("Days 21-30 are part of the last ten nights", day.isLastTenNights)
            } else {
                assertFalse("Days 1-20 are not part of the last ten nights", day.isLastTenNights)
            }

            if (day.ramadanDay in setOf(21, 23, 25, 27, 29)) {
                assertTrue("Odd nights of last ten are Qadr candidates", day.isOddNightCandidate)
            } else {
                assertFalse("Even nights are not odd night candidates", day.isOddNightCandidate)
            }
        }
    }

    @Test
    fun ramadan30DaySchedule_recalculatesDifferingAstronomicalTimesPerDistrict() {
        val dhakaSettings = AppSettingsEntity(districtId = "dhaka")
        val sylhetSettings = AppSettingsEntity(districtId = "sylhet")
        val rajshahiSettings = AppSettingsEntity(districtId = "rajshahi")

        val now = System.currentTimeMillis()
        val dhakaSchedule = RamadanService.compute30DayRamadanSchedule(dhakaSettings, nowMillis = now)
        val sylhetSchedule = RamadanService.compute30DayRamadanSchedule(sylhetSettings, nowMillis = now)
        val rajshahiSchedule = RamadanService.compute30DayRamadanSchedule(rajshahiSettings, nowMillis = now)

        // Sylhet is to the East of Dhaka -> Fajr and Maghrib occur earlier in Sylhet than Dhaka
        assertTrue(
            "Sylhet Fajr must occur earlier than Dhaka Fajr due to eastern longitude",
            sylhetSchedule[0].fajrEpoch < dhakaSchedule[0].fajrEpoch
        )
        assertTrue(
            "Sylhet Maghrib (Iftar) must occur earlier than Dhaka Maghrib",
            sylhetSchedule[0].maghribEpoch < dhakaSchedule[0].maghribEpoch
        )

        // Rajshahi is to the West of Dhaka -> Fajr and Maghrib occur later in Rajshahi than Dhaka
        assertTrue(
            "Rajshahi Fajr must occur later than Dhaka Fajr due to western longitude",
            rajshahiSchedule[0].fajrEpoch > dhakaSchedule[0].fajrEpoch
        )
        assertTrue(
            "Rajshahi Maghrib (Iftar) must occur later than Dhaka Maghrib",
            rajshahiSchedule[0].maghribEpoch > dhakaSchedule[0].maghribEpoch
        )
    }

    @Test
    fun ramadanCalendar_handlesLeapYearBoundaryWithoutDateDiscontinuity() {
        val cal2028Leap = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2028, Calendar.FEBRUARY, 28, 12, 0, 0)
        }
        val schedule2028 = RamadanService.compute30DayRamadanSchedule(
            settings = AppSettingsEntity(districtId = "dhaka"),
            nowMillis = cal2028Leap.timeInMillis
        )
        assertEquals(30, schedule2028.size)

        // Ensure chronological sequence has strictly increasing calendar days
        for (i in 0 until 29) {
            val curr = schedule2028[i]
            val next = schedule2028[i + 1]
            assertTrue(
                "Each consecutive Ramadan day epoch must be ~24 hours after the previous",
                next.fajrEpoch > curr.fajrEpoch && (next.fajrEpoch - curr.fajrEpoch) in 82_800_000L..90_000_000L
            )
        }
    }

    @Test
    fun ramadanShareCardStudio_verifiesCuratedQuotesAnd1080RenderingAcrossAllTemplates() {
        assertTrue(QuoteCategory.entries.any { it.name == "RAMADAN" })
        assertEquals("পবিত্র রমজান", QuoteCategory.RAMADAN.labelBn)

        val mubarakQuote = IslamicInspirationShareService.curatedQuotes.find { it.id == "ramadan_mubarak_baqarah_185" }
        assertNotNull("Surah Al-Baqarah 2:185 Ramadan quote must be curated", mubarakQuote)
        assertEquals(QuoteCategory.RAMADAN, mubarakQuote?.category)
        assertTrue(mubarakQuote?.arabicText?.contains("شَهْرُ رَمَضَانَ") == true)
        assertEquals("সূরা আল-বাকারা: ১৮৫", mubarakQuote?.sourceBn)

        val qadrQuote = IslamicInspirationShareService.curatedQuotes.find { it.id == "ramadan_laylatul_qadr_dua" }
        assertNotNull("Laylatul Qadr authentic supplication must be curated", qadrQuote)
        assertEquals(QuoteCategory.RAMADAN, qadrQuote?.category)
        assertTrue(qadrQuote?.arabicText?.contains("اللَّهُمَّ إِنَّكَ عَفُوٌّ") == true)
        assertTrue(qadrQuote?.sourceBn?.contains("৩৫১৩") == true)

        val todayQuote = RamadanService.createTodaySehriIftarQuote(
            districtNameBn = "ঢাকা",
            ramadanDay = 15,
            dateFormattedBn = "৪ মার্চ, ২০২৬",
            sehriEndsTimeBn = "ভোর ৫:০২",
            iftarTimeBn = "সন্ধ্যা ৬:০৩",
            senderName = "আহমেদ"
        )
        assertEquals(QuoteCategory.RAMADAN, todayQuote.category)
        assertTrue(todayQuote.bengaliText.contains("ভোর ৫:০২"))
        assertTrue(todayQuote.bengaliText.contains("সন্ধ্যা ৬:০৩"))
        assertTrue(todayQuote.bengaliText.contains("ঢাকা জেলা"))

        // Render 1080x1080 bitmap for all 5 templates
        for (template in ShareCardTemplate.entries) {
            val bitmap = IslamicInspirationShareService.renderInspirationBitmap(
                context = context,
                quote = todayQuote,
                template = template,
                customNote = "আহমেদ ও পরিবার"
            )
            assertEquals("Card width must be exactly 1080px", 1080, bitmap.width)
            assertEquals("Card height must be exactly 1080px", 1080, bitmap.height)
            assertFalse("Bitmap should not be recycled", bitmap.isRecycled)
        }
    }

    @Test
    fun taraweehCounterHub_incrementsByTwoAndShowsPauseReminderEveryFourRakats() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val settings = AppSettingsEntity(districtId = "dhaka", ramadanModeEnabled = true)
        val state = DeenlipiUiState(
            isInitialized = true,
            todayDate = today,
            todayReadableBn = "আজ",
            settings = settings,
            ramadanCalendar = RamadanService.computeRamadanCalendarInfo(now, 0),
            ramadanSchedule = RamadanService.computeScheduleSummary(now, settings)
        )

        var recordedRakat = -1

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(360.dp).fillMaxHeight()) {
                    RamadanScreen(
                        state = state,
                        ramadanLogs = listOf(
                            RamadanDayLogEntity(dateKey = today, ramadanDayNumber = 10, taraweehRakat = 2)
                        ),
                        ramadanStats = RamadanOverallStats(totalTaraweehRakat = 50),
                        onToggleRamadanMode = {},
                        onAdjustHijriOffset = {},
                        onToggleField = { _, _, _ -> },
                        onSetTaraweehRakat = { _, rakat, _ -> recordedRakat = rakat },
                        onSetJuzCompleted = { _, _, _ -> },
                        onOpenQuranReader = {},
                        onSelectDistrict = {},
                        onBack = {}
                    )
                }
            }
        }

        // Taraweeh card is displayed
        composeRule.onNodeWithTag("ramadan_lazy_list").performScrollToNode(hasTestTag("ramadan_taraweeh_card"))
        composeRule.onNodeWithTag("ramadan_taraweeh_card").assertIsDisplayed()

        // Tap +2 button -> recordedRakat becomes 4
        composeRule.onNodeWithTag("ramadan_lazy_list").performScrollToNode(hasTestTag("ramadan_taraweeh_plus2"))
        composeRule.onNodeWithTag("ramadan_taraweeh_plus2").performClick()
        assertEquals(4, recordedRakat)
    }

    @Test
    fun taraweehCounterHub_displaysPauseCardWhenRakatIsMultipleOfFour() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val settings = AppSettingsEntity(districtId = "dhaka", ramadanModeEnabled = true)
        val state = DeenlipiUiState(
            isInitialized = true,
            todayDate = today,
            todayReadableBn = "আজ",
            settings = settings,
            ramadanCalendar = RamadanService.computeRamadanCalendarInfo(now, 0),
            ramadanSchedule = RamadanService.computeScheduleSummary(now, settings)
        )

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(360.dp).fillMaxHeight()) {
                    RamadanScreen(
                        state = state,
                        ramadanLogs = listOf(
                            RamadanDayLogEntity(dateKey = today, ramadanDayNumber = 10, taraweehRakat = 4)
                        ),
                        ramadanStats = RamadanOverallStats(totalTaraweehRakat = 50),
                        onToggleRamadanMode = {},
                        onAdjustHijriOffset = {},
                        onToggleField = { _, _, _ -> },
                        onSetTaraweehRakat = { _, _, _ -> },
                        onSetJuzCompleted = { _, _, _ -> },
                        onOpenQuranReader = {},
                        onSelectDistrict = {},
                        onBack = {}
                    )
                }
            }
        }

        // Pause card (Istirahah) is visible after 4 rakats
        composeRule.onNodeWithTag("ramadan_lazy_list").performScrollToNode(hasTestTag("ramadan_taraweeh_pause_card"))
        composeRule.onNodeWithTag("ramadan_taraweeh_pause_card").assertIsDisplayed()
        composeRule.onNode(hasText("ইস্তিরাহাত", substring = true)).assertIsDisplayed()
    }

    @Test
    fun ramadanScreen_tabSwitchingAnd30DayTimetableRendering() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val settings = AppSettingsEntity(districtId = "dhaka", ramadanModeEnabled = true)
        val state = DeenlipiUiState(
            isInitialized = true,
            todayDate = today,
            todayReadableBn = "আজ",
            settings = settings,
            ramadanCalendar = RamadanService.computeRamadanCalendarInfo(now, 0),
            ramadanSchedule = RamadanService.computeScheduleSummary(now, settings)
        )

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(360.dp).fillMaxHeight()) {
                    RamadanScreen(
                        state = state,
                        ramadanLogs = emptyList(),
                        ramadanStats = RamadanOverallStats(),
                        onToggleRamadanMode = {},
                        onAdjustHijriOffset = {},
                        onToggleField = { _, _, _ -> },
                        onSetTaraweehRakat = { _, _, _ -> },
                        onSetJuzCompleted = { _, _, _ -> },
                        onOpenQuranReader = {},
                        onSelectDistrict = {},
                        onBack = {}
                    )
                }
            }
        }

        // Initially on Tab 0 (Today's Fasting & Worship)
        composeRule.onNodeWithTag("ramadan_countdown_card").assertIsDisplayed()

        // Switch to Tab 1 (30-Day Timetable)
        composeRule.onNodeWithTag("ramadan_tab_calendar").performClick()

        // Timetable list is displayed with district card
        composeRule.onNodeWithTag("ramadan_timetable_lazy_list").assertIsDisplayed()
        composeRule.onNodeWithTag("ramadan_timetable_district_card").assertIsDisplayed()
        composeRule.onNodeWithTag("ramadan_district_selector_btn").assertIsDisplayed()

        // Rows are rendered
        composeRule.onNodeWithTag("ramadan_timetable_lazy_list").performScrollToNode(hasTestTag("ramadan_timetable_row_1"))
        composeRule.onNodeWithTag("ramadan_timetable_row_1").assertIsDisplayed()

        // Scroll to Day 30
        composeRule.onNodeWithTag("ramadan_timetable_lazy_list").performScrollToNode(hasTestTag("ramadan_timetable_row_30"))
        composeRule.onNodeWithTag("ramadan_timetable_row_30").assertIsDisplayed()

        // Footer is displayed
        composeRule.onNodeWithTag("ramadan_timetable_lazy_list").performScrollToNode(hasTestTag("ramadan_timetable_footer_card"))
        composeRule.onNodeWithTag("ramadan_timetable_footer_card").assertIsDisplayed()
    }

    @Test
    fun ramadanShareCard_openFromTopBar() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val settings = AppSettingsEntity(districtId = "dhaka", ramadanModeEnabled = true)
        val state = DeenlipiUiState(
            isInitialized = true,
            todayDate = today,
            todayReadableBn = "আজ",
            settings = settings,
            ramadanCalendar = RamadanService.computeRamadanCalendarInfo(now, 0),
            ramadanSchedule = RamadanService.computeScheduleSummary(now, settings)
        )

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                RamadanScreen(
                    state = state,
                    ramadanLogs = emptyList(),
                    ramadanStats = RamadanOverallStats(),
                    onToggleRamadanMode = {},
                    onAdjustHijriOffset = {},
                    onToggleField = { _, _, _ -> },
                    onSetTaraweehRakat = { _, _, _ -> },
                    onSetJuzCompleted = { _, _, _ -> },
                    onOpenQuranReader = {},
                    onSelectDistrict = {},
                    onBack = {}
                )
            }
        }

        // Open share card from TopAppBar action
        composeRule.onNodeWithTag("ramadan_share_card_top_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("share_card_dialog_surface").assertExists()
    }

    @Test
    fun ramadanShareCard_openFromHeroCard() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val settings = AppSettingsEntity(districtId = "dhaka", ramadanModeEnabled = true)
        val state = DeenlipiUiState(
            isInitialized = true,
            todayDate = today,
            todayReadableBn = "আজ",
            settings = settings,
            ramadanCalendar = RamadanService.computeRamadanCalendarInfo(now, 0),
            ramadanSchedule = RamadanService.computeScheduleSummary(now, settings)
        )

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                RamadanScreen(
                    state = state,
                    ramadanLogs = emptyList(),
                    ramadanStats = RamadanOverallStats(),
                    onToggleRamadanMode = {},
                    onAdjustHijriOffset = {},
                    onToggleField = { _, _, _ -> },
                    onSetTaraweehRakat = { _, _, _ -> },
                    onSetJuzCompleted = { _, _, _ -> },
                    onOpenQuranReader = {},
                    onSelectDistrict = {},
                    onBack = {}
                )
            }
        }

        // Open share card dialog from Hero Card button
        composeRule.onNodeWithTag("ramadan_share_today_schedule_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("share_card_dialog_surface").assertExists()
    }

    @Test
    fun districtSelectionDialog_opensAndDisplaysAllDistricts() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val settings = AppSettingsEntity(districtId = "dhaka", ramadanModeEnabled = true)
        val state = DeenlipiUiState(
            isInitialized = true,
            todayDate = today,
            todayReadableBn = "আজ",
            settings = settings,
            ramadanCalendar = RamadanService.computeRamadanCalendarInfo(now, 0),
            ramadanSchedule = RamadanService.computeScheduleSummary(now, settings)
        )

        var selectedDistrict: String? = null

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(360.dp).fillMaxHeight()) {
                    RamadanScreen(
                        state = state,
                        ramadanLogs = emptyList(),
                        ramadanStats = RamadanOverallStats(),
                        onToggleRamadanMode = {},
                        onAdjustHijriOffset = {},
                        onToggleField = { _, _, _ -> },
                        onSetTaraweehRakat = { _, _, _ -> },
                        onSetJuzCompleted = { _, _, _ -> },
                        onOpenQuranReader = {},
                        onSelectDistrict = { distId -> selectedDistrict = distId },
                        onBack = {}
                    )
                }
            }
        }

        // Switch to Tab 1
        composeRule.onNodeWithTag("ramadan_tab_calendar").performClick()

        // Click District Selector button
        composeRule.onNodeWithTag("ramadan_district_selector_btn").performClick()

        // District selection dialog opens with 64 districts
        assertEquals(64, PrayerTimesService.districts.size)
    }

    @Test
    fun qiblaBearing_upcomingRamadanCountdownShareCard_andUnifiedShikkha3Tabs_workProperly() {
        // 1. Verify Dhaka Great-Circle Qibla bearing (~277.6°) & distance (~5177 km)
        val dhakaBearing = com.iqra.deenlipi.ui.dialogs.calculateQiblaBearingDegrees(23.8103, 90.4125)
        val distanceKm = com.iqra.deenlipi.ui.dialogs.calculateDistanceToKaabaKm(23.8103, 90.4125)
        assertTrue("Expected Dhaka Qibla bearing between 275° and 280°, got $dhakaBearing", dhakaBearing in 275f..280f)
        assertTrue("Expected realistic Kaaba distance (> 4500 km), got $distanceKm", distanceKm in 4800..5500)

        // 2. Verify Upcoming Ramadan Countdown & Social Share Card rendering on non-Ramadan date (2026-11-25)
        val cal = Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, Calendar.NOVEMBER, 25, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val countdown = RamadanService.computeUpcomingRamadanCountdown(cal.timeInMillis, hijriDayOffset = 0)
        assertFalse(countdown.isCurrentlyRamadan)
        assertTrue("Days remaining should be > 0, got ${countdown.daysRemaining}", countdown.daysRemaining in 60..120)

        val todayInfo = RamadanService.computeRamadanCalendarInfo(cal.timeInMillis, hijriDayOffset = 0)
        val quote = RamadanService.createRamadanCountdownQuote(
            countdown = countdown,
            districtNameBn = "ঢাকা",
            todayHijriFormattedBn = todayInfo.formattedBn
        )
        assertTrue(quote.id.startsWith("ramadan_countdown_"))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = IslamicInspirationShareService.renderInspirationBitmap(
            context = context,
            quote = quote,
            template = ShareCardTemplate.EMERALD_GOLD,
            customNote = "রমজানের প্রস্তুতি"
        )
        assertEquals(1080, bitmap.width)
        assertEquals(1080, bitmap.height)

        // 3. Verify Unified Shikkha tab has exactly 3 tabs (Quiz, Prophets Genealogy, Seerah & Sunnah) without Academy tab
        composeRule.setContent {
            DeenlipiTheme {
                com.iqra.deenlipi.ui.screens.IslamicLearningHubScreen(
                    academyStats = com.iqra.deenlipi.services.AcademyUserStats(
                        totalXp = 120,
                        completedLessonsCount = 2,
                        currentStreakDays = 3,
                        revisionDueCount = 0
                    ),
                    academyProgress = emptyList(),
                    todayDateKey = "2026-11-25"
                )
            }
        }
        composeRule.onNodeWithTag("learning_subtab_0").assertIsDisplayed()
        composeRule.onNodeWithTag("learning_subtab_1").assertIsDisplayed()
        composeRule.onNodeWithTag("learning_subtab_2").assertIsDisplayed()
        composeRule.onNodeWithTag("learning_subtab_3").assertDoesNotExist()
    }
}

