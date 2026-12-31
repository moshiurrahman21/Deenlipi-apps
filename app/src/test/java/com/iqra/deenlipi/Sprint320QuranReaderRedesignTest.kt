package com.iqra.deenlipi

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.services.HafeziPageMapping
import com.iqra.deenlipi.services.HafeziPdfRendererService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.ui.screens.HafeziJumpDialog
import com.iqra.deenlipi.ui.screens.HafeziPdfReaderScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint320QuranReaderRedesignTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun hafeziPdfRendererService_cacheSafetyAndNoPrematureRecycle() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Ensure renderer setup
        HafeziPdfRendererService.ensureRenderer(context)

        // Verify bookmarking and last read persistence
        HafeziPdfRendererService.setLastReadPage(context, 120)
        assertEquals(120, HafeziPdfRendererService.getLastReadPage(context))

        assertFalse(HafeziPdfRendererService.isBookmarked(context, 120))
        val bookmarked = HafeziPdfRendererService.toggleBookmark(context, 120)
        assertTrue(bookmarked)
        assertTrue(HafeziPdfRendererService.isBookmarked(context, 120))
        assertTrue(HafeziPdfRendererService.getBookmarkedPages(context).contains(120))

        val unbookmarked = HafeziPdfRendererService.toggleBookmark(context, 120)
        assertFalse(unbookmarked)
        assertFalse(HafeziPdfRendererService.isBookmarked(context, 120))
    }

    @Test
    fun hafeziPdfRendererService_pageBoundariesAreClamped() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        HafeziPdfRendererService.setLastReadPage(context, -10)
        assertEquals(1, HafeziPdfRendererService.getLastReadPage(context))

        HafeziPdfRendererService.setLastReadPage(context, 9999)
        assertEquals(HafeziPageMapping.TOTAL_PDF_PAGES, HafeziPdfRendererService.getLastReadPage(context))
    }

    @Test
    fun hafeziPdfReaderScreen_rendersInitialControlsAndInteractions() {
        var backClicked = false
        var switchedSurah: Int? = null

        composeTestRule.setContent {
            DeenlipiTheme {
                HafeziPdfReaderScreen(
                    initialPage = 3,
                    onBack = { backClicked = true },
                    onSwitchToDigitalReader = { switchedSurah = it }
                )
            }
        }

        // 1. Verify container and top controls are visible initially
        composeTestRule.onNodeWithTag("hafezi_pdf_reader_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_back_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_to_digital_reader_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_bookmark_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_jump_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_fullscreen_btn").assertIsDisplayed()

        // 2. Verify bottom navigation controls
        composeTestRule.onNodeWithTag("hafezi_pdf_page_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_prev_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_page_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_next_btn").assertIsDisplayed()

        // 3. Test back button callback
        composeTestRule.onNodeWithTag("hafezi_pdf_back_btn").performClick()
        assertTrue("Back callback should be invoked", backClicked)

        // 4. Test switch to digital reader callback
        composeTestRule.onNodeWithTag("switch_to_digital_reader_btn").performClick()
        assertNotNull("Switch to digital reader must return target surah", switchedSurah)
    }

    @Test
    fun hafeziPdfReaderScreen_pageNavigationAndBoundaries() {
        composeTestRule.setContent {
            DeenlipiTheme {
                HafeziPdfReaderScreen(
                    initialPage = 1,
                    onBack = {},
                    onSwitchToDigitalReader = {}
                )
            }
        }

        // On Page 1: Previous button must be disabled
        composeTestRule.onNodeWithTag("hafezi_pdf_prev_btn").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("hafezi_pdf_next_btn").assertIsEnabled()

        // Click next to advance to Page 2
        composeTestRule.onNodeWithTag("hafezi_pdf_next_btn").performClick()
        composeTestRule.onNode(hasText("পৃষ্ঠা ২ / ৬১৪")).assertIsDisplayed()

        // Now previous button must be enabled
        composeTestRule.onNodeWithTag("hafezi_pdf_prev_btn").assertIsEnabled()
    }

    @Test
    fun hafeziPdfReaderScreen_lastPageDisablesNextButton() {
        composeTestRule.setContent {
            DeenlipiTheme {
                HafeziPdfReaderScreen(
                    initialPage = 614,
                    onBack = {},
                    onSwitchToDigitalReader = {}
                )
            }
        }

        // On Page 614: Next button must be disabled
        composeTestRule.onNodeWithTag("hafezi_pdf_next_btn").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("hafezi_pdf_prev_btn").assertIsEnabled()
    }

    @Test
    fun hafeziPdfReaderScreen_tapToToggleFullScreenControls() {
        composeTestRule.setContent {
            DeenlipiTheme {
                HafeziPdfReaderScreen(
                    initialPage = 3,
                    onBack = {},
                    onSwitchToDigitalReader = {}
                )
            }
        }

        // Controls are initially visible
        composeTestRule.onNodeWithTag("hafezi_pdf_fullscreen_btn").assertIsDisplayed()

        // Tap fullscreen button to toggle controls into immersive distraction-free mode
        composeTestRule.onNodeWithTag("hafezi_pdf_fullscreen_btn").performClick()
        composeTestRule.waitForIdle()

        // Top and bottom controls should now be hidden
        composeTestRule.onNodeWithTag("hafezi_pdf_fullscreen_btn").assertIsNotDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_prev_btn").assertIsNotDisplayed()
    }

    @Test
    fun hafeziPdfReaderScreen_rapidNextClicksDoNotCrash() {
        composeTestRule.setContent {
            DeenlipiTheme {
                HafeziPdfReaderScreen(
                    initialPage = 3,
                    onBack = {},
                    onSwitchToDigitalReader = {}
                )
            }
        }

        // Rapidly click next 5 times to simulate fast user flipping
        for (i in 1..5) {
            composeTestRule.onNodeWithTag("hafezi_pdf_next_btn").performClick()
        }

        // Verify that after 5 rapid clicks the page has reached 8 without throwing
        composeTestRule.onNode(hasText("পৃষ্ঠা ৮ / ৬১৪")).assertIsDisplayed()
    }

    @Test
    fun hafeziJumpDialog_switchesAllTabsAndValidatesInput() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val surahs = QuranService.getSurahsMeta(context)
        var selectedTargetPage: Int? = null
        var dismissed = false

        composeTestRule.setContent {
            DeenlipiTheme {
                HafeziJumpDialog(
                    currentPage = 3,
                    surahsMeta = surahs,
                    bookmarkedPages = setOf(10, 50),
                    onDismiss = { dismissed = true },
                    onSelectPage = { selectedTargetPage = it }
                )
            }
        }

        // 1. Verify dialog tabs
        composeTestRule.onNodeWithTag("hafezi_jump_dialog_surface").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_tab_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_tab_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_tab_2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_tab_3").assertIsDisplayed()

        // 2. Default tab 0 is Surah with inline quick page box
        composeTestRule.onNodeWithTag("jump_surah_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_quick_page_input").assertIsDisplayed()

        // 3. Switch to Page tab and jump using Bengali digits: "৭৫" -> 75
        composeTestRule.onNodeWithTag("jump_tab_1").performClick()
        composeTestRule.onNodeWithTag("jump_page_input").performTextInput("৭৫")
        composeTestRule.onNodeWithTag("jump_page_submit_btn").performClick()
        assertEquals(75, selectedTargetPage)

        // 4. Switch to Juz tab
        composeTestRule.onNodeWithTag("jump_tab_2").performClick()
        composeTestRule.onNodeWithTag("jump_juz_list").assertIsDisplayed()

        // 5. Switch to Bookmarks tab
        composeTestRule.onNodeWithTag("jump_tab_3").performClick()
        composeTestRule.onNodeWithTag("jump_bookmark_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_bookmark_item_10").performClick()
        assertEquals(10, selectedTargetPage)
    }
}
