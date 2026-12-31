package com.iqra.deenlipi

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.services.FeedbackAndRatingService
import com.iqra.deenlipi.services.FeedbackCategory
import com.iqra.deenlipi.services.FeedbackPromptState
import com.iqra.deenlipi.services.FeedbackRoute
import com.iqra.deenlipi.services.IslamicCalendarService
import com.iqra.deenlipi.services.LocationLookupService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.QuranTafsirAndTranslationService
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.components.DeenlipiSplashGuard
import com.iqra.deenlipi.ui.components.DeenlipiSplashScreen
import com.iqra.deenlipi.ui.dialogs.AyahActionBottomSheet
import com.iqra.deenlipi.ui.dialogs.QiblaCompassDialog
import com.iqra.deenlipi.ui.dialogs.ZakatCalculatorDialog
import com.iqra.deenlipi.ui.screens.DistrictSelectorDialog
import com.iqra.deenlipi.ui.screens.FeedbackAndRatingPage
import com.iqra.deenlipi.ui.screens.HafeziPdfReaderScreen
import com.iqra.deenlipi.ui.screens.HomeScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import com.iqra.deenlipi.widget.DeenlipiHomeWidgetProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint46AlimFeedbackAndPolishTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        LocationLookupService.clearSavedAreaName(context)
        FeedbackAndRatingService.resetForTest(context)
        DeenlipiSplashGuard.hasShownInProcess = false
    }

    @After
    fun tearDown() {
        LocationLookupService.clearSavedAreaName(context)
        FeedbackAndRatingService.resetForTest(context)
    }

    @Test
    fun locationLookup_formatsExactLocalityAndUpdatesPrayerResolvedLocation() {
        val label = LocationLookupService.formatBestAreaLabel(
            subLocality = "তাম্বুলখানা",
            locality = "ফরিদপুর সদর",
            subAdminArea = "ফরিদপুর",
            adminArea = "ঢাকা বিভাগ",
            fallbackDistrictBn = "ফরিদপুর",
            isInsideBangladesh = true
        )
        assertEquals("তাম্বুলখানা, ফরিদপুর", label)

        LocationLookupService.saveAreaName(context, label)
        val settings = AppSettingsEntity(
            districtId = "faridpur",
            useGpsCoordinates = true,
            gpsLatitude = 23.607,
            gpsLongitude = 89.842
        )
        val resolved = PrayerTimesService.resolveLocation(settings)
        assertEquals("তাম্বুলখানা, ফরিদপুর", resolved.displayNameBn)

        LocationLookupService.clearSavedAreaName(context)
        val manualResolved = PrayerTimesService.resolveLocation(settings.copy(useGpsCoordinates = false))
        assertTrue(manualResolved.displayNameBn.contains("ফরিদপুর"))
    }

    @Test
    fun quranTafsirAndTranslationService_parsesBothFormatsAndMapsImdadiaSurah1() {
        // Imdadia Surah 1 Ayah 1 (Alhamdulillah) maps to standard API Ayah 2
        assertEquals(2, QuranTafsirAndTranslationService.toStandardApiAyahNumber(1, 1))
        assertEquals(1, QuranTafsirAndTranslationService.toStandardApiAyahNumber(2, 1))

        // Top-level JSONArray format (e.g. Ibn Kathir / Ahsanul Bayan)
        val arrayJson = """[{"ayah":2,"text":"<p>সকল প্রশংসা আল্লাহর জন্য।</p>"},{"ayah":3,"text":"পরম করুণাময়"}]"""
        val parsedArray = QuranTafsirAndTranslationService.parseTafsirSurahJson(arrayJson)
        assertEquals("সকল প্রশংসা আল্লাহর জন্য।", parsedArray[2])
        assertEquals("পরম করুণাময়", parsedArray[3])

        // Object {"ayahs": [...]} format (e.g. Fathul Majid)
        val objJson = """{"ayahs":[{"ayah":2,"text":"<div>তাফসীর ফাতহুল মাজীদ</div>"}]}"""
        val parsedObj = QuranTafsirAndTranslationService.parseTafsirSurahJson(objJson)
        assertEquals("তাফসীর ফাতহুল মাজীদ", parsedObj[2])

        // Quran.com v4 translations JSON with <sup> footnotes stripped
        val quranComJson = """{"translations":[{"resource_id":161,"text":"সমস্ত প্রশংসা আল্লাহর জন্য<sup foot_note=1>১</sup>।"}]}"""
        val parsedTrans = QuranTafsirAndTranslationService.parseQuranComTranslationJson(quranComJson)
        assertEquals("সমস্ত প্রশংসা আল্লাহর জন্য।", parsedTrans[1])
    }

    @Test
    fun homeWidgetSnapshot_includesAllThreeDatesSunriseSunsetLocalityAndWaqt() {
        LocationLookupService.saveAreaName(context, "তাম্বুলখানা, ফরিদপুর")
        val settings = AppSettingsEntity(
            districtId = "faridpur",
            useGpsCoordinates = true,
            gpsLatitude = 23.607,
            gpsLongitude = 89.842
        )
        val snapshot = DeenlipiHomeWidgetProvider.buildSnapshot(settings)
        assertTrue(snapshot.hijriDateBn.isNotBlank())
        assertTrue(snapshot.bengaliDateBn.isNotBlank())
        assertTrue(snapshot.gregorianDateBn.isNotBlank())
        assertTrue(snapshot.sunriseBn.contains("সূর্যোদয়"))
        assertTrue(snapshot.sunsetBn.contains("সূর্যাস্ত"))
        assertEquals("তাম্বুলখানা, ফরিদপুর", snapshot.locationNameBn)
        assertTrue(snapshot.waqtLineBn.isNotBlank())
    }

    @Test
    fun feedbackAndRatingService_schedulesAfter2To3DaysAndRoutesConditionally() {
        val day0 = 1_700_000_000_000L
        val day1 = day0 + FeedbackAndRatingService.ONE_DAY_MS
        val day3 = day0 + (3L * FeedbackAndRatingService.ONE_DAY_MS)

        // Day 0 or <3 launches -> never prompt
        val tooEarly = FeedbackPromptState(
            firstLaunchMs = day0,
            launchCount = 5,
            lastPromptShownMs = 0L,
            lastFeedbackSentMs = 0L,
            hasRatedOnPlayStore = false
        )
        assertFalse(FeedbackAndRatingService.shouldShowPeriodicPrompt(tooEarly, day1))

        val tooFewLaunches = tooEarly.copy(launchCount = 2)
        assertFalse(FeedbackAndRatingService.shouldShowPeriodicPrompt(tooFewLaunches, day3))

        // After 2-3 days and >=3 launches -> prompt!
        assertTrue(FeedbackAndRatingService.shouldShowPeriodicPrompt(tooEarly, day3))

        // After dismissing/deferring -> cooldown 3 days
        val deferred = tooEarly.copy(lastPromptShownMs = day3)
        assertFalse(FeedbackAndRatingService.shouldShowPeriodicPrompt(deferred, day3 + FeedbackAndRatingService.ONE_DAY_MS))
        assertTrue(FeedbackAndRatingService.shouldShowPeriodicPrompt(deferred, day3 + 3L * FeedbackAndRatingService.ONE_DAY_MS))

        // Conditional routing: 4-5 stars -> Play Store; 1-3 stars -> Private Email
        assertEquals(FeedbackRoute.PLAY_STORE, FeedbackAndRatingService.determineRoutingOutcome(5))
        assertEquals(FeedbackRoute.PLAY_STORE, FeedbackAndRatingService.determineRoutingOutcome(4))
        assertEquals(FeedbackRoute.PRIVATE_EMAIL, FeedbackAndRatingService.determineRoutingOutcome(3))
        assertEquals(FeedbackRoute.PRIVATE_EMAIL, FeedbackAndRatingService.determineRoutingOutcome(2))
        assertEquals(FeedbackRoute.PRIVATE_EMAIL, FeedbackAndRatingService.determineRoutingOutcome(1))

        // Email URI targets iqrauserhelp@gmail.com
        val uri = FeedbackAndRatingService.buildFeedbackMailtoUri(
            category = FeedbackCategory.FEATURE,
            ratingStars = 3,
            message = "হিজরি ক্যালেন্ডার সুন্দর হয়েছে"
        )
        assertTrue(uri.toString().startsWith("mailto:${AppConfig.SUPPORT_EMAIL}"))
        assertTrue(uri.toString().contains("Feature%20Request"))
    }

    @Test
    fun feedbackAndRatingPage_routesFiveStarsToPlayStoreAndLowStarsToPrivateEmail() {
        var playStoreTriggered = false
        var emailedCategory: FeedbackCategory? = null
        var emailedMessage = ""

        composeRule.setContent {
            DeenlipiTheme {
                FeedbackAndRatingPage(
                    isPeriodicPrompt = true,
                    onDismiss = {},
                    onOpenPlayStoreOverride = { playStoreTriggered = true },
                    onSendEmailOverride = { cat, _, msg ->
                        emailedCategory = cat
                        emailedMessage = msg
                    }
                )
            }
        }

        // Tap 5 stars -> shows Play Store card
        composeRule.onNodeWithTag("feedback_star_5").performScrollTo().performClick()
        composeRule.onNodeWithTag("feedback_playstore_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("feedback_go_playstore_btn").performScrollTo().performClick()
        assertTrue(playStoreTriggered)

        // Now tap 2 stars -> shows private email form, never Play Store card
        playStoreTriggered = false
        composeRule.onNodeWithTag("feedback_star_2").performScrollTo().performClick()
        composeRule.onNodeWithTag("feedback_private_form").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("feedback_cat_feature").performScrollTo().performClick()
        composeRule.onNodeWithTag("feedback_message_input").performScrollTo().performTextInput("নতুন তাফসীর ফন্ট বড় করার অপশন চাই")
        composeRule.onNodeWithTag("feedback_send_email_btn").performScrollTo().performClick()

        assertFalse(playStoreTriggered)
        assertEquals(FeedbackCategory.FEATURE, emailedCategory)
        assertTrue(emailedMessage.contains("তাফসীর"))
    }

    @Test
    fun homeHeaderDisplaysArabicHijriDateUnderDeenlipiTitle() {
        val nowMs = System.currentTimeMillis()
        val settings = AppSettingsEntity(districtId = "dhaka")
        val schedule = PrayerTimesService.getPrayerSchedule(settings, nowMs)
        val expectedHijri = IslamicCalendarService.computeCompleteDayTimeline(
            targetDayMillis = nowMs,
            settings = settings,
            nowMillis = nowMs
        ).calendarDay.hijri.formattedBn

        val state = DeenlipiUiState(
            isInitialized = true,
            settings = settings,
            prayerSchedule = schedule,
            todayReadableBn = "৫ ডিসেম্বর, ২০২৬"
        )

        composeRule.setContent {
            DeenlipiTheme {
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
                    onGoToTasks = {}
                )
            }
        }

        composeRule.onNodeWithTag("home_header_hijri_date", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextContains(expectedHijri)
    }

    @Test
    fun locationPickerAndInteractivePagesRenderFullScreenWithControls() {
        composeRule.setContent {
            DeenlipiTheme {
                DistrictSelectorDialog(
                    currentDistrictId = "dhaka",
                    onSelect = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("location_selector_page").assertIsDisplayed()
        composeRule.onNodeWithTag("location_detect_network_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("location_detect_gps_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("location_search_input").assertIsDisplayed()
    }

    @Test
    fun qiblaAndZakatFullScreenPagesRenderCleanly() {
        composeRule.setContent {
            DeenlipiTheme {
                QiblaCompassDialog(districtName = "ফরিদপুর", onDismiss = {})
            }
        }
        composeRule.onNodeWithTag("qibla_compass_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("কিবলা কম্পাস").assertIsDisplayed()
    }

    @Test
    fun zakatFullScreenPageCalculatesTwoPointFivePercent() {
        composeRule.setContent {
            DeenlipiTheme {
                ZakatCalculatorDialog(onDismiss = {})
            }
        }
        composeRule.onNodeWithTag("zakat_calculator_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("zakat_cash_input").performScrollTo().performTextInput("100000")
        composeRule.onNodeWithTag("zakat_payable_amount").assertTextContains("২৫০০", substring = true)
    }

    @Test
    fun ayahActionBottomSheetExposesTafsirAudioAndShareActions() {
        var tafsirOpened = false
        val surah = QuranService.loadSurah(context, 1)!!
        val ayah = surah.ayahs.first()

        composeRule.setContent {
            DeenlipiTheme {
                AyahActionBottomSheet(
                    surah = surah,
                    ayah = ayah,
                    secondaryTranslationTitleBn = "তায়সীরুল কুরআন",
                    secondaryTranslationText = "সমস্ত প্রশংসা আল্লাহর জন্য।",
                    isBookmarked = false,
                    hasPrevAyah = false,
                    hasNextAyah = true,
                    canOpenMushafPdf = true,
                    onSelectPrevAyah = {},
                    onSelectNextAyah = {},
                    onPlayAudio = {},
                    onToggleBookmark = {},
                    onOpenTafsir = { tafsirOpened = true },
                    onShareAsImage = {},
                    onOpenMushafPdf = {},
                    onOpenTranslationChooser = {},
                    onActionFeedback = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("ayah_sheet_tafsir_btn").performClick()
        assertTrue(tafsirOpened)
    }

    @Test
    fun hafeziPdfReaderDisplaysCurlStepperButtonsAndAdvancesPage() {
        composeRule.setContent {
            DeenlipiTheme {
                HafeziPdfReaderScreen(
                    initialPage = 7,
                    onBack = {},
                    onSwitchToDigitalReader = {}
                )
            }
        }
        composeRule.onNodeWithTag("hafezi_pdf_page_pill").assertTextContains("৭", substring = true)
        composeRule.onNodeWithTag("hafezi_pdf_next_btn").performClick()
        composeRule.onNodeWithTag("hafezi_pdf_page_pill").assertTextContains("৮", substring = true)
        composeRule.onNodeWithTag("hafezi_pdf_next10_btn").performClick()
        composeRule.onNodeWithTag("hafezi_pdf_page_pill").assertTextContains("১৮", substring = true)
    }

    @Test
    fun splashScreenRendersImmediatelyAndDismissesQuickly() {
        var finished = false
        composeRule.setContent {
            DeenlipiTheme {
                DeenlipiSplashScreen(
                    isAppReady = true,
                    minimumDurationMs = 5_000L,
                    onFinished = { finished = true }
                )
            }
        }
        composeRule.onNodeWithTag("deenlipi_splash_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("deenlipi_splash_logo", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("deenlipi_splash_title", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("deenlipi_splash_screen").performClick()
        assertTrue(finished)
    }
}
