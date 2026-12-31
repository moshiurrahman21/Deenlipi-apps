package com.iqra.deenlipi

import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.iqra.deenlipi.services.AudioRepeatOption
import com.iqra.deenlipi.services.DeenlipiAudioController
import com.iqra.deenlipi.services.IslamicWallpaperService
import com.iqra.deenlipi.services.WallpaperCategory
import com.iqra.deenlipi.services.WallpaperLayoutStyle
import com.iqra.deenlipi.services.WallpaperPalette
import com.iqra.deenlipi.ui.screens.IslamicWallpaperScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint48IslamicWallpaperTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun catalog_hasDiverseWallpapersPalettesAndLayouts() {
        assertEquals("Expected 23 bundled offline cinematic wallpapers", 23, IslamicWallpaperService.CATALOG.size)
        assertEquals(8, WallpaperPalette.entries.size)
        assertEquals(7, WallpaperLayoutStyle.entries.size)

        // Every category has at least 1 curated cinematic wallpaper
        WallpaperCategory.entries
            .filter { it != WallpaperCategory.ALL }
            .forEach { cat ->
                val items = IslamicWallpaperService.filterByCategory(cat)
                assertTrue("Category ${cat.id} should not be empty", items.isNotEmpty())
            }

        // Verify all 23 bundled cinematic wallpaper assets exist in app assets
        val ctx = RuntimeEnvironment.getApplication()
        val cinematicItems = IslamicWallpaperService.filterByCategory(WallpaperCategory.CINEMATIC)
        assertEquals(23, cinematicItems.size)
        cinematicItems.forEach { item ->
            val assetPath = item.assetPath!!
            ctx.assets.open(assetPath).use { stream ->
                assertTrue("Asset $assetPath should have bytes", stream.available() > 1000)
            }
        }
    }

    @Test
    fun renderWallpaperBitmap_rendersAllPalettesAndLayoutsCleanly() {
        val sample = com.iqra.deenlipi.services.IslamicWallpaperItem(
            id = "custom_test",
            category = WallpaperCategory.DUA,
            arabicText = "سُبْحَانَ اللّٰهِ",
            banglaHeadline = "সুবহানাল্লাহ",
            banglaSubtitle = "আল্লাহর পবিত্রতা ঘোষণা করছি",
            referenceBn = "কাস্টম প্রিভিউ",
            defaultPalette = WallpaperPalette.AMOLED_GOLD,
            defaultLayout = WallpaperLayoutStyle.CALLIGRAPHY_HALO
        )
        WallpaperLayoutStyle.entries.forEach { layout ->
            val palette = WallpaperPalette.entries[layout.ordinal % WallpaperPalette.entries.size]
            val bmp = IslamicWallpaperService.renderWallpaperBitmap(
                item = sample,
                palette = palette,
                layoutStyle = layout,
                width = 540,
                height = 1080,
                includeWatermark = true
            )
            assertEquals(540, bmp.width)
            assertEquals(1080, bmp.height)
            bmp.recycle()
        }

        // Verify AMOLED_GOLD keeps pure pitch-black background configuration for OLED battery savings
        assertEquals(Color.BLACK, WallpaperPalette.AMOLED_GOLD.bgTop)
        assertEquals(Color.BLACK, WallpaperPalette.AMOLED_GOLD.bgBottom)
        val amoled = IslamicWallpaperService.renderWallpaperBitmap(
            item = sample,
            palette = WallpaperPalette.AMOLED_GOLD,
            layoutStyle = WallpaperLayoutStyle.CALLIGRAPHY_HALO,
            width = 540,
            height = 1080
        )
        assertEquals(540, amoled.width)
        assertEquals(1080, amoled.height)
        // Verify Bangla-only rendering when showArabic = false
        val banglaOnly = IslamicWallpaperService.renderWallpaperBitmap(
            item = sample,
            palette = WallpaperPalette.SAGE_MINIMAL,
            layoutStyle = WallpaperLayoutStyle.GLASS_CARD,
            width = 540,
            height = 1080,
            context = RuntimeEnvironment.getApplication(),
            showArabic = false
        )
        assertEquals(540, banglaOnly.width)
        assertEquals(1080, banglaOnly.height)
        banglaOnly.recycle()
    }

    @Test
    fun audioRepeatOption_cyclesCleanlyThroughAllModes() {
        DeenlipiAudioController.setRepeatOption(AudioRepeatOption.ONCE)
        assertEquals(AudioRepeatOption.ONCE, DeenlipiAudioController.uiState.value.repeatOption)
        assertEquals(AudioRepeatOption.TWO, DeenlipiAudioController.cycleRepeatOption())
        assertEquals(AudioRepeatOption.THREE, DeenlipiAudioController.cycleRepeatOption())
        assertEquals(AudioRepeatOption.FOUR, DeenlipiAudioController.cycleRepeatOption())
        assertEquals(AudioRepeatOption.FIVE, DeenlipiAudioController.cycleRepeatOption())
        assertEquals(AudioRepeatOption.INFINITE, DeenlipiAudioController.cycleRepeatOption())
        assertEquals(AudioRepeatOption.ONCE, DeenlipiAudioController.cycleRepeatOption())
    }

    @Test
    fun resolveTargetWallpaperSize_returnsResponsiveFullHdDimensions() {
        val ctx = RuntimeEnvironment.getApplication()
        val (w, h) = IslamicWallpaperService.resolveTargetWallpaperSize(ctx)
        assertEquals(1080, w)
        assertTrue("Height should be Full HD portrait range", h in 1920..2520)
    }

    @Test
    fun composeUi_wallpaperScreenFiltersAndOpensPreviewAndCustomCreator() {
        composeRule.setContent {
            DeenlipiTheme {
                IslamicWallpaperScreen(onBack = {})
            }
        }

        composeRule.onNodeWithTag("islamic_wallpaper_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("wallpaper_grid").assertIsDisplayed()
        composeRule.onNodeWithTag("wallpaper_cat_sabr").performClick()

        // Open custom creator dialog
        composeRule.onNodeWithTag("wallpaper_custom_btn").performClick()
        composeRule.onNodeWithTag("wallpaper_custom_creator_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("wallpaper_custom_generate_btn").performScrollTo().performClick()

        // Full-screen live preview opens with Apply, Save, Share controls
        composeRule.onNodeWithTag("wallpaper_full_preview_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("wallpaper_apply_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("wallpaper_save_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("wallpaper_share_btn").assertIsDisplayed()
    }
}
