package com.iqra.deenlipi

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.iqra.deenlipi.data.catalog.ProphetBranchType
import com.iqra.deenlipi.data.catalog.ProphetCatalog
import com.iqra.deenlipi.ui.screens.ProphetsGenealogyScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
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
class ProphetsGenealogyTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun prophetCatalog_hasExactly25ProphetsInSequentialOrder() {
        val all = ProphetCatalog.prophets
        assertEquals("Quran mentions 25 specific Prophets and Messengers", 25, all.size)

        all.forEachIndexed { index, prophet ->
            assertEquals("Order number must be sequential 1..25", index + 1, prophet.orderNumber)
            assertTrue("Name Bn cannot be empty", prophet.nameBn.isNotBlank())
            assertTrue("Name Ar cannot be empty", prophet.nameAr.isNotBlank())
            assertTrue("Title Bn cannot be empty", prophet.titleBn.isNotBlank())
            assertTrue("Brief description cannot be empty", prophet.briefDescription.isNotBlank())
            assertTrue("Must contain at least one miracle/lesson", prophet.miraclesAndLessons.isNotEmpty())
            assertTrue("Must have Quran reference", prophet.quranRefText.isNotBlank())
        }
    }

    @Test
    fun prophetCatalog_specialMilestoneProphetsIntegrity() {
        // 1. Adam (A.)
        val adam = ProphetCatalog.getProphetById("adam")
        assertNotNull(adam)
        assertEquals(1, adam?.orderNumber)
        assertEquals(ProphetBranchType.ADI_MAIN, adam?.branchType)
        assertEquals("آدم", adam?.nameAr)

        // 6. Ibrahim (A.) - Center
        val ibrahim = ProphetCatalog.getProphetById("ibrahim")
        assertNotNull(ibrahim)
        assertEquals(6, ibrahim?.orderNumber)
        assertEquals(ProphetBranchType.IBRAHIM_CENTER, ibrahim?.branchType)
        assertEquals("إبراهيم", ibrahim?.nameAr)

        // 8. Ismail (A.) - Ismaili
        val ismail = ProphetCatalog.getProphetById("ismail")
        assertNotNull(ismail)
        assertEquals(ProphetBranchType.ISMAILI, ismail?.branchType)

        // 9. Ishaq (A.) - Ishaqi
        val ishaq = ProphetCatalog.getProphetById("ishaq")
        assertNotNull(ishaq)
        assertEquals(ProphetBranchType.ISHAQI, ishaq?.branchType)

        // 14. Musa (A.) - Most mentioned in Quran (136 times)
        val musa = ProphetCatalog.getProphetById("musa")
        assertNotNull(musa)
        assertEquals(136, musa?.quranMentionsCount)
        assertEquals("তাওরাত", musa?.scriptureBook)

        // 25. Muhammad (PBUH) - Seal of the Prophets
        val muhammad = ProphetCatalog.getProphetById("muhammad")
        assertNotNull(muhammad)
        assertEquals(25, muhammad?.orderNumber)
        assertEquals(ProphetBranchType.ISMAILI, muhammad?.branchType)
        assertEquals("আল-কুরআনুল কারীম", muhammad?.scriptureBook)
    }

    @Test
    fun prophetCatalog_branchFilteringWorks() {
        val adimain = ProphetCatalog.filterByBranch(ProphetBranchType.ADI_MAIN)
        assertTrue(adimain.any { it.id == "adam" })
        assertTrue(adimain.any { it.id == "nuh" })

        val ismaili = ProphetCatalog.filterByBranch(ProphetBranchType.ISMAILI)
        assertTrue(ismaili.any { it.id == "ismail" })
        assertTrue(ismaili.any { it.id == "muhammad" })

        val ishaqi = ProphetCatalog.filterByBranch(ProphetBranchType.ISHAQI)
        assertTrue(ishaqi.any { it.id == "ishaq" })
        assertTrue(ishaqi.any { it.id == "yusuf" })
        assertTrue(ishaqi.any { it.id == "musa" })
        assertTrue(ishaqi.any { it.id == "isa" })
    }

    @Test
    fun composeUi_prophetsGenealogyScreenRendersAndOpensDetailDialog() {
        composeRule.setContent {
            DeenlipiTheme {
                ProphetsGenealogyScreen()
            }
        }

        // Screen and Hero title are displayed
        composeRule.onNodeWithTag("prophets_genealogy_screen").assertIsDisplayed()
        composeRule.onNodeWithText("নবীদের পবিত্র বংশলতিকা ও সিলসিলা").assertIsDisplayed()

        // Adam (A.) timeline card is displayed
        composeRule.onNodeWithTag("prophet_item_adam").assertIsDisplayed().performClick()

        // Detail Dialog appears with Quranic reference
        composeRule.onNodeWithTag("prophet_detail_dialog").assertIsDisplayed()
        composeRule.onNode(
            hasText("মানবজাতির আদিপিতা ও প্রথম নবী") and hasAnyAncestor(hasTestTag("prophet_detail_dialog"))
        ).assertIsDisplayed()

        // Close dialog
        composeRule.onNodeWithTag("prophet_dialog_close_btn").performClick()
        composeRule.onNodeWithTag("prophet_detail_dialog").assertDoesNotExist()

        // Search filtering works
        composeRule.onNodeWithTag("prophet_search_bar").performTextInput("মুসা")
        composeRule.onNodeWithTag("prophet_item_musa").assertIsDisplayed()
        composeRule.onNodeWithTag("prophet_item_adam").assertDoesNotExist()
    }
}
