package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppSettingsEntity
import com.example.data.HabitEntity
import com.example.data.QuranGoalEntity
import com.example.services.Ayah
import com.example.services.InspirationQuote
import com.example.services.IslamicInspirationShareService
import com.example.services.MasnunDuaService
import com.example.services.QuoteCategory
import com.example.services.ShareCardTemplate
import com.example.services.SurahDetail
import com.example.state.DinlipiUiState
import com.example.ui.dialogs.ShareCardDialog
import com.example.ui.screens.AmalScreen
import com.example.ui.screens.MasnunDuaScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.theme.DinlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint311ShareCardsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun curatedQuotesIntegrity_includesAllCategoriesWithAuthenticCitations() {
        val quotes = IslamicInspirationShareService.curatedQuotes
        assertTrue("Curated quotes should not be empty", quotes.isNotEmpty())

        val categoriesPresent = quotes.map { it.category }.toSet()
        assertTrue("Must include QURAN", categoriesPresent.contains(QuoteCategory.QURAN))
        assertTrue("Must include HADITH", categoriesPresent.contains(QuoteCategory.HADITH))
        assertTrue("Must include DUA", categoriesPresent.contains(QuoteCategory.DUA))
        assertTrue("Must include EID", categoriesPresent.contains(QuoteCategory.EID))
        assertTrue("Must include REFLECTION", categoriesPresent.contains(QuoteCategory.REFLECTION))

        // Verify Eid Takbirat & greetings
        val eidQuotes = quotes.filter { it.category == QuoteCategory.EID }
        assertTrue("Must have at least 2 Eid quotes", eidQuotes.size >= 2)
        assertTrue(eidQuotes.any { it.sourceBn.contains("আত-তারগীব") || it.sourceBn.contains("মুসান্নাফ") })

        // Verify Dua quotes have transliterations
        val duaQuotes = quotes.filter { it.category == QuoteCategory.DUA }
        assertTrue("Dua quotes should exist", duaQuotes.isNotEmpty())
        duaQuotes.forEach { dua ->
            assertNotNull("Dua must have transliteration", dua.transliteration)
            assertTrue("Transliteration must not be blank", dua.transliteration!!.isNotBlank())
        }
    }

    @Test
    fun renderInspirationBitmap_allTemplatesGenerate1080x1080Bitmaps() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sampleDua = InspirationQuote(
            id = "test_dua",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً",
            bengaliText = "হে আমাদের রব! আমাদের দুনিয়াতে কল্যাণ দান করুন।",
            sourceBn = "সূরা আল-বাকারা: ২০১",
            category = QuoteCategory.DUA,
            transliteration = "রাব্বানা আতিনা ফিদ-দুনয়া হাসানাহ"
        )
        val sampleEid = InspirationQuote(
            id = "test_eid",
            arabicText = "تَقَبَّلَ اللَّهُ مِنَّا وَمِنْكُمْ",
            bengaliText = "আল্লাহ আমাদের ও আপনাদের নেক আমলসমূহ কবুল করুন।",
            sourceBn = "সহীহ আত-তারগীব: ৯৫৪",
            category = QuoteCategory.EID
        )

        for (template in ShareCardTemplate.entries) {
            val duaBitmap = IslamicInspirationShareService.renderInspirationBitmap(
                context = context,
                quote = sampleDua,
                template = template,
                customNote = "আজকের দুআ"
            )
            assertNotNull(duaBitmap)
            assertEquals(1080, duaBitmap.width)
            assertEquals(1080, duaBitmap.height)

            val eidBitmap = IslamicInspirationShareService.renderInspirationBitmap(
                context = context,
                quote = sampleEid,
                template = template,
                customNote = "মুসাফির ও পরিবার"
            )
            assertNotNull(eidBitmap)
            assertEquals(1080, eidBitmap.width)
            assertEquals(1080, eidBitmap.height)
        }
    }

    @Test
    fun buildInspirationShareCaption_formatsAccuratelyForQuranDuaAndEid() {
        val quranQuote = InspirationQuote(
            id = "q1",
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
            bengaliText = "নিশ্চয় কষ্টের সাথেই স্বস্তি রয়েছে।",
            sourceBn = "সূরা আশ-শারহ্: ৫",
            category = QuoteCategory.QURAN
        )
        val quranCaption = IslamicInspirationShareService.buildInspirationShareCaption(quranQuote, "প্রশান্তির বার্তা")
        assertTrue(quranCaption.contains("কুরআনের বাণী"))
        assertTrue(quranCaption.contains("সূরা আশ-শারহ্: ৫"))
        assertTrue(quranCaption.contains("ব্যক্তিগত অনুভূতি: প্রশান্তির বার্তা"))

        val duaQuote = InspirationQuote(
            id = "d1",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا",
            bengaliText = "হে আল্লাহ! আমি উপকারী জ্ঞান চাই।",
            sourceBn = "সুনান ইবনে মাজাহ: ৯২৫",
            category = QuoteCategory.DUA,
            transliteration = "আল্লাহুম্মা ইন্নি আসআলুকা ইলমান নাফি'আ"
        )
        val duaCaption = IslamicInspirationShareService.buildInspirationShareCaption(duaQuote)
        assertTrue(duaCaption.contains("মাসনূন দুআ"))
        assertTrue(duaCaption.contains("উচ্চারণ: আল্লাহুম্মা ইন্নি আসআলুকা ইলমান নাফি'আ"))

        val eidQuote = InspirationQuote(
            id = "e1",
            arabicText = "تَقَبَّلَ اللَّهُ مِنَّا وَمِنْكُمْ",
            bengaliText = "আল্লাহ আমাদের ও আপনাদের নেক আমল কবুল করুন।",
            sourceBn = "সহীহ আত-তারগীব: ৯৫৪",
            category = QuoteCategory.EID
        )
        val eidCaption = IslamicInspirationShareService.buildInspirationShareCaption(eidQuote, "মুসাফির")
        assertTrue(eidCaption.contains("ঈদ ও উৎসব"))
        assertTrue(eidCaption.contains("শুভেচ্ছান্তে: মুসাফির"))
    }

    @Test
    fun shareCardDialog_rendersCategoryChipsAndFiltersCorrectly() {
        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                ShareCardDialog(
                    onDismiss = {}
                )
            }
        }

        // Preview and container elements
        composeRule.onNodeWithTag("share_card_dialog_surface").assertIsDisplayed()
        composeRule.onNodeWithTag("share_card_preview_card").assertIsDisplayed()
        composeRule.onNodeWithTag("share_card_templates_row").assertIsDisplayed()
        composeRule.onNodeWithTag("share_card_categories_row").assertIsDisplayed()
        composeRule.onNodeWithTag("share_card_quotes_row").assertIsDisplayed()

        // Filter by Eid category
        composeRule.onNodeWithTag("category_filter_EID").performClick()

        // Custom note input should have appropriate testTag
        composeRule.onNodeWithTag("share_card_custom_note_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("share_card_custom_note_input").performTextInput("মুসাফির")

        // Action buttons
        composeRule.onNodeWithTag("share_card_save_gallery_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("share_card_confirm_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun shareCardDialog_preloadedWithCustomAyahQuote() {
        val customAyahQuote = InspirationQuote(
            id = "ayah_1_1",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            bengaliText = "পরম করুণাময় অসীম দয়ালু আল্লাহর নামে",
            sourceBn = "সূরা আল-ফাতিহা: আয়াত ১",
            category = QuoteCategory.QURAN
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                ShareCardDialog(
                    initialQuote = customAyahQuote,
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("share_card_dialog_surface").assertIsDisplayed()
        composeRule.onNodeWithTag("share_card_preview_card").assertIsDisplayed()
        composeRule.onNodeWithTag("quote_ayah_1_1").assertIsDisplayed()
    }

    @Test
    fun quranReaderScreen_ayahShareButton_displaysShareDialog() {
        val sampleSurah = SurahDetail(
            number = 1,
            nameAr = "الفاتحة",
            nameBn = "আল-ফাতিহা",
            nameEn = "Al-Faatiha",
            transliterationBn = "আল-ফাতিহা",
            meaningBn = "সূচনা",
            totalAyahs = 1,
            revelationTypeBn = "মাক্কী",
            ayahs = listOf(
                Ayah(
                    number = 1,
                    numberInSurah = 1,
                    textAr = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    textBn = "শুরু করছি আল্লাহর নামে যিনি পরম করুণাময়, অতি দয়ালু।",
                    juz = 1,
                    page = 1,
                    sajda = false
                )
            )
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                QuranReaderScreen(
                    surahDetail = sampleSurah,
                    initialAyahNumber = 1,
                    goal = QuranGoalEntity(id = 1, targetAyahsPerDay = 5),
                    onRecordRead = { _, _, _, _ -> },
                    onToggleBookmark = { _, _, _, _ -> },
                    onNavigateSurah = { _, _ -> },
                    onBack = {}
                )
            }
        }

        // Verify share button exists on the Ayah item
        composeRule.onNodeWithTag("ayah_share_btn_1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("ayah_share_btn_1").performClick()

        // Clicking it should display the ShareCardDialog
        composeRule.onNodeWithTag("share_card_dialog_surface").assertIsDisplayed()
        composeRule.onNodeWithTag("share_card_preview_card").assertIsDisplayed()
    }

    @Test
    fun masnunDuaScreen_duaShareButton_displaysShareDialog() {
        val sampleDua = MasnunDuaService.allDuas.first()

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                MasnunDuaScreen(
                    favoriteDuaIds = emptySet(),
                    habits = emptyList(),
                    onToggleFavorite = {},
                    onAddDuaToAmal = { _, _, _ -> },
                    onBack = {}
                )
            }
        }

        // Click the share button on the first dua card
        val shareTag = "dua_share_${sampleDua.id}"
        composeRule.onNodeWithTag(shareTag).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(shareTag).performClick()

        // Share dialog should open
        composeRule.onNodeWithTag("share_card_dialog_surface").assertIsDisplayed()
        composeRule.onNodeWithTag("share_card_preview_card").assertIsDisplayed()
    }

    @Test
    fun amalScreen_islamicCorner_shareCardShortcut_displaysShareDialog() {
        val sampleState = DinlipiUiState(
            isInitialized = true,
            todayDate = "2026-11-13",
            todayReadableBn = "১৩ নভেম্বর, ২০২৬",
            settings = AppSettingsEntity(darkThemeEnabled = false)
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                AmalScreen(
                    state = sampleState,
                    selectedSubTab = 3, // Islamic Corner
                    onSelectSubTab = {},
                    onRecordPrayer = { _, _, _ -> },
                    onSaveHabit = { _, _, _ -> },
                    onDeleteHabit = {},
                    onAdjustHabitCount = { _, _ -> },
                    onSaveSavingsGoal = { _, _, _, _ -> },
                    onAddSavingsDeposit = { _, _, _ -> },
                    onMarkSavingsGoalDonated = {},
                    onDeleteSavingsGoal = {}
                )
            }
        }

        // Scroll to amal_share_card_entry in the Islamic Corner list
        composeRule.onNodeWithTag("islamic_corner_lazy_list")
            .performScrollToNode(hasTestTag("amal_share_card_entry"))

        composeRule.onNodeWithTag("amal_share_card_entry").assertIsDisplayed()
        composeRule.onNodeWithTag("amal_share_card_entry").performClick()

        // Share dialog should open
        composeRule.onNodeWithTag("share_card_dialog_surface").assertIsDisplayed()
        composeRule.onNodeWithTag("share_card_preview_card").assertIsDisplayed()
    }
}
