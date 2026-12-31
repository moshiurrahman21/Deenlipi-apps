package com.iqra.deenlipi

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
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
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.services.HafeziPageMapping
import com.iqra.deenlipi.services.HafeziPdfRendererService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.ui.screens.HafeziJumpDialog
import com.iqra.deenlipi.ui.screens.HafeziPdfReaderScreen
import com.iqra.deenlipi.ui.screens.QuranHomeScreen
import com.iqra.deenlipi.ui.screens.QuranReaderScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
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
        assertEquals(2, HafeziPageMapping.FIRST_QURAN_PDF_PAGE)
        assertEquals(611, HafeziPageMapping.LAST_QURAN_PDF_PAGE)
        assertEquals(610, HafeziPageMapping.TOTAL_QURAN_PAGES)
        assertEquals(1, HafeziPageMapping.COVER_PDF_PAGE)
        assertEquals(612, HafeziPageMapping.KHATMUL_QURAN_PDF_PAGE)
        assertEquals(613, HafeziPageMapping.INDEX_PART1_PDF_PAGE)
        assertEquals(614, HafeziPageMapping.INDEX_PART2_PDF_PAGE)
    }

    @Test
    fun hafeziPageMapping_verifiesAll30JuzBoundaries() {
        val juzList = HafeziPageMapping.JUZ_LIST
        assertEquals(30, juzList.size)

        // Verify Juz 1 spans pages 2..22 in the Emdadia 15-Line edition
        assertEquals(1, juzList[0].juzNumber)
        assertEquals(2, juzList[0].startPdfPage)
        assertEquals(22, juzList[0].endPdfPage)
        assertEquals("আলিফ-লাম-মীম", juzList[0].nameBn)

        // Verify Juz 1..29 continuity & Juz 2..28 20-page structure + Juz 29 (24p) + Juz 30 (25p)
        for (i in 0 until 29) {
            val current = juzList[i]
            val next = juzList[i + 1]
            assertEquals(i + 1, current.juzNumber)
            assertEquals("Start of next Juz must follow previous Juz", current.endPdfPage + 1, next.startPdfPage)
        }
        for (i in 1 until 28) {
            val current = juzList[i]
            assertEquals("Juz ${current.juzNumber} has 20 pages", 20, current.endPdfPage - current.startPdfPage + 1)
        }

        val juz29 = juzList[28]
        assertEquals(29, juz29.juzNumber)
        assertEquals(563, juz29.startPdfPage)
        assertEquals(586, juz29.endPdfPage)

        // Verify Juz 30 starts on page 587 and ends on page 611
        val juz30 = juzList[29]
        assertEquals(30, juz30.juzNumber)
        assertEquals(587, juz30.startPdfPage)
        assertEquals(611, juz30.endPdfPage)
        assertEquals("আম্মা ইয়াতাসা-আলূন", juz30.nameBn)

        // Test getJuzNumberForPage
        assertEquals(1, HafeziPageMapping.getJuzNumberForPage(2))
        assertEquals(1, HafeziPageMapping.getJuzNumberForPage(22))
        assertEquals(2, HafeziPageMapping.getJuzNumberForPage(23))
        assertEquals(29, HafeziPageMapping.getJuzNumberForPage(563))
        assertEquals(29, HafeziPageMapping.getJuzNumberForPage(586))
        assertEquals(30, HafeziPageMapping.getJuzNumberForPage(587))
        assertEquals(30, HafeziPageMapping.getJuzNumberForPage(611))
        assertNull(HafeziPageMapping.getJuzNumberForPage(1))   // Cover
        assertNull(HafeziPageMapping.getJuzNumberForPage(612)) // Khatam
        assertNull(HafeziPageMapping.getJuzNumberForPage(613)) // Index 1
        assertNull(HafeziPageMapping.getJuzNumberForPage(614)) // Index 2
    }

    @Test
    fun hafeziPageMapping_verifiesSurahMappings() {
        assertEquals(114, HafeziPageMapping.SURAH_START_PAGES.size)
        // Surah 1 (Al-Fatiha) on PDF page 2, Surah 2 (Al-Baqarah) on PDF page 3
        assertEquals(2, HafeziPageMapping.getStartPageForSurah(1))
        assertEquals(3, HafeziPageMapping.getStartPageForSurah(2))
        // Surah 3 starts on page 51
        assertEquals(51, HafeziPageMapping.getStartPageForSurah(3))
        // Surah 18 (Al-Kahf) starts on page 294
        assertEquals(294, HafeziPageMapping.getStartPageForSurah(18))
        // Surah 36 (Ya-Sin) starts on page 441
        assertEquals(441, HafeziPageMapping.getStartPageForSurah(36))
        // Surah 67 (Al-Mulk) starts on page 563
        assertEquals(563, HafeziPageMapping.getStartPageForSurah(67))
        // Surah 78 (An-Naba / Para 30) starts on page 587
        assertEquals(587, HafeziPageMapping.getStartPageForSurah(78))
        // Surah 114 (An-Nas) starts on page 611
        assertEquals(611, HafeziPageMapping.getStartPageForSurah(114))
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

        // Quran text page 2 (First Quran page: Surah Al-Fatiha)
        val meta2 = HafeziPageMapping.getPageMetadata(2, surahs)
        assertEquals(2, meta2.pdfPageNumber)
        assertEquals(2, meta2.quranPageNumber)
        assertEquals(1, meta2.juzNumber)
        assertEquals(1, meta2.primarySurahNumber)
        assertTrue(meta2.displayTitleBn.contains("সূরা"))
        assertTrue(meta2.displaySubtitleBn.contains("পারা ১"))

        // Surah Al-Mulk page 563
        val meta563 = HafeziPageMapping.getPageMetadata(563, surahs)
        assertEquals(563, meta563.pdfPageNumber)
        assertEquals(563, meta563.quranPageNumber)
        assertEquals(29, meta563.juzNumber)
        assertEquals(67, meta563.primarySurahNumber)

        // Khatm page 612
        val meta612 = HafeziPageMapping.getPageMetadata(612, surahs)
        assertEquals(612, meta612.pdfPageNumber)
        assertTrue(meta612.displayTitleBn.contains("খতমুল কুরআন"))

        // Printed Index pages 613..614
        val meta613 = HafeziPageMapping.getPageMetadata(613, surahs)
        assertEquals(613, meta613.pdfPageNumber)
        assertNull(meta613.quranPageNumber)
        assertTrue(meta613.displayTitleBn.contains("সূচী-পত্র"))
    }

    @Test
    fun hafeziPdfRendererService_cropsOuterMarginsAndWhitensBottomWatermark() {
        val w = 400
        val h = 600
        val pixels = IntArray(w * h) { Color.WHITE }

        fun fillRect(left: Int, top: Int, right: Int, bottom: Int, color: Int) {
            for (y in top..bottom) {
                val rowOff = y * w
                for (x in left..right) {
                    pixels[rowOff + x] = color
                }
            }
        }

        // Mushaf text frame surrounded by generous outer whitespace margins (60..340, 40..560)
        fillRect(60, 40, 340, 43, Color.BLACK)
        fillRect(60, 557, 340, 560, Color.BLACK)
        fillRect(60, 40, 63, 560, Color.BLACK)
        fillRect(337, 40, 340, 560, Color.BLACK)
        // Simulated inner Quran ayah line near vertical center
        fillRect(90, 290, 310, 305, Color.BLACK)

        // Simulated bottom watermark strip (http://e-ilm.weebly.com/) at y=588..595
        fillRect(80, 588, 320, 595, Color.BLACK)

        val raw = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        raw.setPixels(pixels, 0, w, 0, 0, w, h)

        val cleaned = HafeziPdfRendererService.cropAndCleanPageBitmap(raw)
        assertTrue("Cropped width (${cleaned.width}) should trim outer white margins", cleaned.width < 320)
        assertTrue("Cropped height (${cleaned.height}) should trim top/bottom margins and watermark", cleaned.height < 550)

        // Verify the watermark strip at y=588..595 is completely cropped away while bottom Mushaf border + white padding remain clean
        for (y in (cleaned.height - 5) until cleaned.height) {
            for (x in 0 until cleaned.width) {
                assertEquals("Bottom outer padding row $y col $x must be pure white", Color.WHITE, cleaned.getPixel(x, y))
            }
        }
        var hasBottomBorder = false
        for (y in (cleaned.height - 15) until (cleaned.height - 5)) {
            for (x in 0 until cleaned.width) {
                if (cleaned.getPixel(x, y) == Color.BLACK) {
                    hasBottomBorder = true
                    break
                }
            }
            if (hasBottomBorder) break
        }
        assertTrue("Mushaf bottom border must remain intact after watermark removal", hasBottomBorder)

        // Verify Mushaf frame content is intact near vertical center
        var hasDarkContent = false
        val midY = cleaned.height / 2
        for (x in 0 until cleaned.width) {
            if (cleaned.getPixel(x, midY) != Color.WHITE) {
                hasDarkContent = true
                break
            }
        }
        assertTrue("Mushaf inner text/border must remain intact after cropping", hasDarkContent)

        // Guard against tiny bitmaps
        val tiny = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        assertEquals(16, HafeziPdfRendererService.cropAndCleanPageBitmap(tiny).width)
    }

    @Test
    fun hafeziPdfRendererService_preferencesAndBookmarks() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Default last read page should be 2 (first Quran page)
        val defaultPage = HafeziPdfRendererService.getLastReadPage(context)
        assertEquals(2, defaultPage)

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
            DeenlipiTheme {
                HafeziPdfReaderScreen(
                    initialPage = 2,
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
        // Page pill text should now display page 3
        composeTestRule.onNode(hasText("পৃষ্ঠা ৩ / ৬১৪")).assertIsDisplayed()
    }

    @Test
    fun hafeziJumpDialog_switchesTabsAndSelectsPages() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val surahs = QuranService.getSurahsMeta(context)
        var selectedTargetPage: Int? = null
        var dismissed = false

        composeTestRule.setContent {
            DeenlipiTheme {
                HafeziJumpDialog(
                    currentPage = 3,
                    surahsMeta = surahs,
                    bookmarkedPages = setOf(15, 45),
                    onDismiss = { dismissed = true },
                    onSelectPage = { selectedTargetPage = it }
                )
            }
        }

        // Verify dialog is visible: Surah-first with inline quick page input, followed by Page, Juz, Bookmark
        composeTestRule.onNodeWithTag("hafezi_jump_dialog_surface").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_tab_0").assertIsDisplayed() // Surah (+ Quick Page)
        composeTestRule.onNodeWithTag("jump_tab_1").assertIsDisplayed() // Page
        composeTestRule.onNodeWithTag("jump_tab_2").assertIsDisplayed() // Juz
        composeTestRule.onNodeWithTag("jump_tab_3").assertIsDisplayed() // Bookmark

        // 1. Test default Surah search tab -> Ayah popup (default 0 = start of Surah)
        composeTestRule.onNodeWithTag("jump_surah_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_quick_page_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_surah_item_1").performClick() // Opens Ayah popup for Surah 1
        composeTestRule.onNodeWithTag("hafezi_surah_ayah_popup").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_surah_ayah_go_btn").performClick() // Default 0 -> Surah 1 start (page 2)
        assertEquals(2, selectedTargetPage)

        // 2. Test direct page jump with Bengali digits in Page tab
        selectedTargetPage = null
        composeTestRule.onNodeWithTag("jump_tab_1").performClick()
        composeTestRule.onNodeWithTag("jump_page_input").performTextInput("৫০")
        composeTestRule.onNodeWithTag("jump_page_submit_btn").performClick()
        assertEquals(50, selectedTargetPage)

        // 3. Test Juz tab navigation
        selectedTargetPage = null
        composeTestRule.onNodeWithTag("jump_tab_2").performClick()
        composeTestRule.onNodeWithTag("jump_juz_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jump_juz_item_2").performClick() // Para 2 starts on page 23
        assertEquals(23, selectedTargetPage)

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
            DeenlipiTheme {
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
            DeenlipiTheme {
                QuranReaderScreen(
                    surahNumber = 18, // Surah Al-Kahf (page 294 in Emdadia 15-Line Hafezi)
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
        assertEquals("Surah 18 should map to Hafezi page 294", 294, switchedPdfPage)
    }
}
