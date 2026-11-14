package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.QuranGoalEntity
import com.example.services.HafeziPageMapping
import com.example.services.HafeziPdfRendererService
import com.example.services.QuranService
import com.example.ui.screens.HafeziJumpDialog
import com.example.ui.screens.HafeziPdfReaderScreen
import com.example.ui.screens.QuranHomeScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.theme.DinlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint314PdfReaderTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun hafeziPdfAsset_existsAndHasValidSize() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var size = 0L
        context.assets.open("hafezi_quran.pdf").use { input ->
            val buf = ByteArray(8192)
            var read: Int
            while (input.read(buf).also { read = it } != -1) {
                size += read
            }
        }
        assertTrue("PDF asset must exist and be around 15MB", size > 15_000_000L)
    }

    @Test
    fun hafeziPageMapping_verifiesAllConstantsAndBoundaries() {
        assertEquals(614, HafeziPageMapping.TOTAL_PDF_PAGES)
        assertEquals(3, HafeziPageMapping.FIRST_QURAN_PDF_PAGE)
        assertEquals(613, HafeziPageMapping.LAST_QURAN_PDF_PAGE)
        assertEquals(611, HafeziPageMapping.TOTAL_QURAN_PAGES)
        assertEquals(1, HafeziPageMapping.COVER_PDF_PAGE)
        assertEquals(2, HafeziPageMapping.INTRO_PDF_PAGE)
        assertEquals(614, HafeziPageMapping.KHATMUL_QURAN_PDF_PAGE)
    }

    @Test
    fun hafeziPageMapping_verifiesAll30JuzBoundaries() {
        val juzList = HafeziPageMapping.JUZ_LIST
        assertEquals(30, juzList.size)

        // Verify Juz 1 starts on page 3
        assertEquals(1, juzList[0].juzNumber)
        assertEquals(3, juzList[0].startPdfPage)
        assertEquals(22, juzList[0].endPdfPage)
        assertEquals("আলিফ-লাম-মীম", juzList[0].nameBn)

        // Verify all 30 Juz sequence
        for (i in 0 until 29) {
            val current = juzList[i]
            val next = juzList[i + 1]
            assertEquals(i + 1, current.juzNumber)
            assertEquals("Start of next Juz must follow previous Juz", current.endPdfPage + 1, next.startPdfPage)
            assertEquals("Each Juz from 1 to 29 must have exactly 20 pages", 20, current.endPdfPage - current.startPdfPage + 1)
        }

        // Verify Juz 30 ends on page 613
        val juz30 = juzList[29]
        assertEquals(30, juz30.juzNumber)
        assertEquals(583, juz30.startPdfPage)
        assertEquals(613, juz30.endPdfPage)
        assertEquals("আম্মা ইয়াতাসা-আলূন", juz30.nameBn)

        // Test getJuzNumberForPage
        assertEquals(1, HafeziPageMapping.getJuzNumberForPage(3))
        assertEquals(1, HafeziPageMapping.getJuzNumberForPage(22))
        assertEquals(2, HafeziPageMapping.getJuzNumberForPage(23))
        assertEquals(30, HafeziPageMapping.getJuzNumberForPage(583))
        assertEquals(30, HafeziPageMapping.getJuzNumberForPage(613))
        assertNull(HafeziPageMapping.getJuzNumberForPage(1)) // Cover
        assertNull(HafeziPageMapping.getJuzNumberForPage(2)) // Intro
        assertNull(HafeziPageMapping.getJuzNumberForPage(614)) // Khatam
    }

    @Test
    fun hafeziPageMapping_verifiesSurahMappings() {
        assertEquals(114, HafeziPageMapping.SURAH_START_PAGES.size)
        // Surah 1 & 2 start on page 3
        assertEquals(3, HafeziPageMapping.getStartPageForSurah(1))
        assertEquals(3, HafeziPageMapping.getStartPageForSurah(2))
        // Surah 3 starts on page 52
        assertEquals(52, HafeziPageMapping.getStartPageForSurah(3))
        // Surah 18 (Al-Kahf) starts on page 295
        assertEquals(295, HafeziPageMapping.getStartPageForSurah(18))
        // Surah 36 (Ya-Sin) starts on page 442
        assertEquals(442, HafeziPageMapping.getStartPageForSurah(36))
        // Surah 114 (An-Nas) starts on page 606
        assertEquals(606, HafeziPageMapping.getStartPageForSurah(114))
    }

    @Test
    fun hafeziPageMapping_metadataPresentation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val surahs = QuranService.getSurahsMeta(context)

        // Cover page 1
        val meta1 = HafeziPageMapping.getPageMetadata(1, surahs)
        assertEquals(1, meta1.pdfPageNumber)
        assertNull(meta1.quranPageNumber)
        assertTrue(meta1.displayTitleBn.contains("হাফেজী কুরআন"))

        // Intro page 2
        val meta2 = HafeziPageMapping.getPageMetadata(2, surahs)
        assertEquals(2, meta2.pdfPageNumber)
        assertNull(meta2.quranPageNumber)
        assertTrue(meta2.displayTitleBn.contains("তিলাওয়াত"))

        // Quran text page 3 (First page of Quran text)
        val meta3 = HafeziPageMapping.getPageMetadata(3, surahs)
        assertEquals(3, meta3.pdfPageNumber)
        assertEquals(1, meta3.quranPageNumber)
        assertEquals(1, meta3.juzNumber)
        assertTrue(meta3.displayTitleBn.contains("সূরা"))
        assertTrue(meta3.displaySubtitleBn.contains("পারা ১"))

        // Khatm page 614
        val meta614 = HafeziPageMapping.getPageMetadata(614, surahs)
        assertEquals(614, meta614.pdfPageNumber)
        assertTrue(meta614.displayTitleBn.contains("খতমুল কুরআন"))
    }

    @Test
    fun hafeziPdfRendererService_preferencesAndBookmarks() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Default last read page should be 3 (first Quran page)
        val defaultPage = HafeziPdfRendererService.getLastReadPage(context)
        assertEquals(3, defaultPage)

        // Set last read page
        HafeziPdfRendererService.setLastReadPage(context, 45)
        assertEquals(45, HafeziPdfRendererService.getLastReadPage(context))

        // Bookmarks toggle
        assertFalse(HafeziPdfRendererService.isBookmarked(context, 45))
        val added = HafeziPdfRendererService.toggleBookmark(context, 45)
        assertTrue(added)
        assertTrue(HafeziPdfRendererService.isBookmarked(context, 45))
        assertTrue(HafeziPdfRendererService.getBookmarkedPages(context).contains(45))

        val removed = HafeziPdfRendererService.toggleBookmark(context, 45)
        assertFalse(removed)
        assertFalse(HafeziPdfRendererService.isBookmarked(context, 45))
    }

    @Test
    fun hafeziPdfReaderScreen_rendersControlsAndInteractions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var backClicked = false
        var switchedSurah: Int? = null

        composeTestRule.setContent {
            DinlipiTheme {
                HafeziPdfReaderScreen(
                    initialPage = 3,
                    onBack = { backClicked = true },
                    onSwitchToDigitalReader = { switchedSurah = it }
                )
            }
        }

        // Verify top bar & screen container exists
        composeTestRule.onNodeWithTag("hafezi_pdf_reader_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_back_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_to_digital_reader_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_bookmark_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_jump_btn").assertIsDisplayed()

        // Verify bottom bar controls
        composeTestRule.onNodeWithTag("hafezi_pdf_page_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_prev_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_page_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hafezi_pdf_next_btn").assertIsDisplayed()

        // Test back button
        composeTestRule.onNodeWithTag("hafezi_pdf_back_btn").performClick()
        assertTrue("Back callback should be invoked", backClicked)

        // Test switch to digital reader button
        composeTestRule.onNodeWithTag("switch_to_digital_reader_btn").performClick()
        assertNotNull("Switch callback should provide target surah", switchedSurah)

        // Test next page button
        composeTestRule.onNodeWithTag("hafezi_pdf_next_btn").performClick()
        // Page pill text should now display page 4
        composeTestRule.onNode(hasText("পৃষ্ঠা ৪ / ৬১৪")).assertIsDisplayed()
    }

    @Test
    fun hafeziJumpDialog_switchesTabsAndSelectsPages() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val surahs = QuranService.getSurahsMeta(context)
        var selectedTargetPage: Int? = null
        var dismissed = false

        composeTestRule.setContent {
            DinlipiTheme {
                HafeziJumpDialog(
                    currentPage = 3,
                    surahsMeta = surahs,
                    bookmarkedPages = setOf(15, 45),
                    onDismiss = { dismissed = true },
                    onSelectPage = { selectedTargetPage = it }
                )
            }
        }

        // Verify dialog is visible
        composeTestRule.onNodeWithTag("hafezi_jump_dialog_surface").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_tab_0").assertIsDisplayed() // Direct page
        composeTestRule.onNodeWithTag("jump_tab_1").assertIsDisplayed() // Juz
        composeTestRule.onNodeWithTag("jump_tab_2").assertIsDisplayed() // Surah
        composeTestRule.onNodeWithTag("jump_tab_3").assertIsDisplayed() // Bookmark

        // 1. Test direct page jump with Bengali digits
        composeTestRule.onNodeWithTag("jump_page_input").performTextInput("৫০")
        composeTestRule.onNodeWithTag("jump_page_submit_btn").performClick()
        assertEquals(50, selectedTargetPage)

        // 2. Test Juz tab navigation
        selectedTargetPage = null
        composeTestRule.onNodeWithTag("jump_tab_1").performClick()
        composeTestRule.onNodeWithTag("jump_juz_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_juz_item_2").performClick() // Para 2 starts on page 23
        assertEquals(23, selectedTargetPage)

        // 3. Test Surah tab navigation
        selectedTargetPage = null
        composeTestRule.onNodeWithTag("jump_tab_2").performClick()
        composeTestRule.onNodeWithTag("jump_surah_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_surah_item_1").performClick() // Surah 1 starts on page 3
        assertEquals(3, selectedTargetPage)

        // 4. Test Bookmarks tab navigation
        selectedTargetPage = null
        composeTestRule.onNodeWithTag("jump_tab_3").performClick()
        composeTestRule.onNodeWithTag("jump_bookmark_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_bookmark_item_15").performClick()
        assertEquals(15, selectedTargetPage)
    }

    @Test
    fun quranHomeScreen_displaysHafeziMushafCardAndNavigates() {
        var hafeziOpened = false

        composeTestRule.setContent {
            DinlipiTheme {
                QuranHomeScreen(
                    lastRead = null,
                    bookmarks = emptyList(),
                    history = emptyList(),
                    goal = QuranGoalEntity(),
                    onOpenSurah = { _, _ -> },
                    onDeleteBookmark = { _, _ -> },
                    onUpdateBookmarkNote = { _, _, _ -> },
                    onUpdateGoal = { _, _, _ -> },
                    onOpenHafeziPdf = { hafeziOpened = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("hafezi_mushaf_banner_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_hafezi_mushaf_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_hafezi_mushaf_btn").performClick()
        assertTrue("Clicking banner button should invoke onOpenHafeziPdf", hafeziOpened)
    }

    @Test
    fun quranReaderScreen_displaysHafeziSwitchButton() {
        var switchedPdfPage: Int? = null

        composeTestRule.setContent {
            DinlipiTheme {
                QuranReaderScreen(
                    surahNumber = 18, // Surah Al-Kahf (page 295 in Hafezi)
                    bookmarks = emptyList(),
                    goal = QuranGoalEntity(),
                    onBack = {},
                    onNavigateSurah = { _, _ -> },
                    onToggleBookmark = { _, _, _, _ -> },
                    onRecordRead = { _, _, _, _ -> },
                    onUpdateDisplaySettings = { _, _, _ -> },
                    onOpenHafeziPdf = { switchedPdfPage = it }
                )
            }
        }

        composeTestRule.onNodeWithTag("quran_reader_switch_to_pdf_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quran_reader_switch_to_pdf_btn").performClick()
        assertEquals("Surah 18 should map to Hafezi page 295", 295, switchedPdfPage)
    }
}
