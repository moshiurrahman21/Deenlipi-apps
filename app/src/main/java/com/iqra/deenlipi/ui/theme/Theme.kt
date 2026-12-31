package com.iqra.deenlipi.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Curated eye-soothing Islamic color palettes users can switch anytime from Profile/Settings.
 * Persisted in SharedPreferences so zero Room DB migration is required.
 */
enum class DeenlipiAppPalette(
    val id: String,
    val titleBn: String,
    val previewPrimaryHex: Long,
    val previewAccentHex: Long,
    val previewSurfaceHex: Long
) {
    EMERALD("EMERALD", "ফজর এমেরাল্ড", 0xFF0E5A4B, 0xFFC9A048, 0xFFE6F3EE),
    SERENE_TEAL("SERENE_TEAL", "প্রশান্ত টিল", 0xFF0F6B7A, 0xFF38A3A5, 0xFFE5F4F6),
    WARM_AMBER("WARM_AMBER", "সোনালি অলিভ", 0xFF6B5B1F, 0xFFD4A039, 0xFFF7F2E4),
    ROYAL_INDIGO("ROYAL_INDIGO", "রজনী নীল", 0xFF28436E, 0xFFD4AF6A, 0xFFEAF0F7);

    companion object {
        fun fromId(id: String?): DeenlipiAppPalette =
            entries.firstOrNull { it.id == id } ?: EMERALD
    }
}

object DeenlipiThemePrefs {
    private const val PREFS_NAME = "deenlipi_theme_prefs"
    private const val KEY_PALETTE = "selected_app_palette"
    private val _paletteFlow = MutableStateFlow(DeenlipiAppPalette.EMERALD)
    val paletteFlow: StateFlow<DeenlipiAppPalette> = _paletteFlow.asStateFlow()

    fun load(context: Context): DeenlipiAppPalette {
        val saved = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PALETTE, DeenlipiAppPalette.EMERALD.id)
        val parsed = DeenlipiAppPalette.fromId(saved)
        _paletteFlow.value = parsed
        return parsed
    }

    fun setPalette(context: Context, palette: DeenlipiAppPalette) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PALETTE, palette.id)
            .apply()
        _paletteFlow.value = palette
    }
}

private fun buildLightScheme(palette: DeenlipiAppPalette): ColorScheme = when (palette) {
    DeenlipiAppPalette.EMERALD -> lightColorScheme(
        primary = MushafAccentGreen,
        onPrimary = MushafParchment,
        primaryContainer = LightGreen,
        onPrimaryContainer = MushafTextPrimary,
        secondary = DeepEmerald,
        onSecondary = MushafParchment,
        secondaryContainer = Color(0xFFF2EAD5),
        onSecondaryContainer = MushafTextPrimary,
        tertiary = SupportAmber,
        onTertiary = MushafParchment,
        tertiaryContainer = SupportAmberLight,
        onTertiaryContainer = MushafTextPrimary,
        background = MushafParchment,
        onBackground = MushafTextPrimary,
        surface = MushafCardBg,
        onSurface = MushafTextPrimary,
        surfaceVariant = MushafSurfaceVariant,
        onSurfaceVariant = MutedText,
        outline = MushafBorderSoft,
        outlineVariant = MushafBorderSoft,
        error = DangerRed,
        errorContainer = ForbiddenBgLight,
        onErrorContainer = DangerRed
    )
    DeenlipiAppPalette.SERENE_TEAL -> lightColorScheme(
        primary = Color(0xFF0F6B7A),
        onPrimary = Color(0xFFF4FAFB),
        primaryContainer = Color(0xFFDCF0F3),
        onPrimaryContainer = Color(0xFF0C343D),
        secondary = Color(0xFF1A4F59),
        onSecondary = Color(0xFFF4FAFB),
        secondaryContainer = Color(0xFFE1F3F2),
        onSecondaryContainer = Color(0xFF0C343D),
        tertiary = Color(0xFF2B8A82),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFE0F4F2),
        onTertiaryContainer = Color(0xFF0D3B38),
        background = Color(0xFFF4F8F9),
        onBackground = Color(0xFF102A30),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF102A30),
        surfaceVariant = Color(0xFFE6F1F3),
        onSurfaceVariant = Color(0xFF476369),
        outline = Color(0xFFCDE0E4),
        outlineVariant = Color(0xFFCDE0E4),
        error = DangerRed,
        errorContainer = ForbiddenBgLight,
        onErrorContainer = DangerRed
    )
    DeenlipiAppPalette.WARM_AMBER -> lightColorScheme(
        primary = Color(0xFF6B5B1F),
        onPrimary = Color(0xFFFCF9F0),
        primaryContainer = Color(0xFFF1E8CD),
        onPrimaryContainer = Color(0xFF332A0B),
        secondary = Color(0xFF4C5926),
        onSecondary = Color(0xFFFCF9F0),
        secondaryContainer = Color(0xFFEBEFD9),
        onSecondaryContainer = Color(0xFF262E11),
        tertiary = Color(0xFFB37422),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFBF0DA),
        onTertiaryContainer = Color(0xFF42290A),
        background = Color(0xFFFAF7F0),
        onBackground = Color(0xFF2A2416),
        surface = Color(0xFFFFFDF8),
        onSurface = Color(0xFF2A2416),
        surfaceVariant = Color(0xFFF2ECE0),
        onSurfaceVariant = Color(0xFF665C47),
        outline = Color(0xFFE2D8C3),
        outlineVariant = Color(0xFFE2D8C3),
        error = DangerRed,
        errorContainer = ForbiddenBgLight,
        onErrorContainer = DangerRed
    )
    DeenlipiAppPalette.ROYAL_INDIGO -> lightColorScheme(
        primary = Color(0xFF28436E),
        onPrimary = Color(0xFFF5F7FB),
        primaryContainer = Color(0xFFDFE7F4),
        onPrimaryContainer = Color(0xFF14243D),
        secondary = Color(0xFF1D3354),
        onSecondary = Color(0xFFF5F7FB),
        secondaryContainer = Color(0xFFEFE8D6),
        onSecondaryContainer = Color(0xFF1D2C44),
        tertiary = Color(0xFF9C7B32),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFF6EFE0),
        onTertiaryContainer = Color(0xFF3B2D10),
        background = Color(0xFFF5F7FA),
        onBackground = Color(0xFF142238),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF142238),
        surfaceVariant = Color(0xFFE9EEF5),
        onSurfaceVariant = Color(0xFF4F6078),
        outline = Color(0xFFD2DCE8),
        outlineVariant = Color(0xFFD2DCE8),
        error = DangerRed,
        errorContainer = ForbiddenBgLight,
        onErrorContainer = DangerRed
    )
}

private fun buildDarkScheme(palette: DeenlipiAppPalette): ColorScheme = when (palette) {
    DeenlipiAppPalette.EMERALD -> darkColorScheme(
        primary = MushafDarkAccent,
        onPrimary = MushafDarkBg,
        primaryContainer = DarkLightGreen,
        onPrimaryContainer = MushafDarkTextPrimary,
        secondary = MushafDarkAccent,
        onSecondary = MushafDarkBg,
        secondaryContainer = Color(0xFF1C2F2B),
        onSecondaryContainer = MushafDarkGold,
        tertiary = DarkSupportAmber,
        onTertiary = MushafDarkBg,
        tertiaryContainer = DarkSupportAmberLight,
        onTertiaryContainer = MushafDarkTextPrimary,
        background = MushafDarkBg,
        onBackground = MushafDarkTextPrimary,
        surface = MushafDarkCard,
        onSurface = MushafDarkTextPrimary,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = MushafDarkTextMuted,
        outline = MushafDarkBorder,
        outlineVariant = MushafDarkBorder,
        error = DarkDangerRed,
        errorContainer = ForbiddenBgDark,
        onErrorContainer = DarkDangerRed
    )
    DeenlipiAppPalette.SERENE_TEAL -> darkColorScheme(
        primary = Color(0xFF56C1D0),
        onPrimary = Color(0xFF071A1E),
        primaryContainer = Color(0xFF143840),
        onPrimaryContainer = Color(0xFFE3F5F8),
        secondary = Color(0xFF56C1D0),
        onSecondary = Color(0xFF071A1E),
        secondaryContainer = Color(0xFF16353C),
        onSecondaryContainer = Color(0xFFA7E3EB),
        tertiary = DarkSupportAmber,
        onTertiary = Color(0xFF071A1E),
        tertiaryContainer = Color(0xFF282218),
        onTertiaryContainer = Color(0xFFEAF4F6),
        background = Color(0xFF081417),
        onBackground = Color(0xFFE6F1F3),
        surface = Color(0xFF102227),
        onSurface = Color(0xFFE6F1F3),
        surfaceVariant = Color(0xFF163037),
        onSurfaceVariant = Color(0xFF93AEB4),
        outline = Color(0xFF203E46),
        outlineVariant = Color(0xFF203E46),
        error = DarkDangerRed,
        errorContainer = ForbiddenBgDark,
        onErrorContainer = DarkDangerRed
    )
    DeenlipiAppPalette.WARM_AMBER -> darkColorScheme(
        primary = Color(0xFFE2BE68),
        onPrimary = Color(0xFF1B1508),
        primaryContainer = Color(0xFF332B14),
        onPrimaryContainer = Color(0xFFF6EFDE),
        secondary = Color(0xFFC2CE84),
        onSecondary = Color(0xFF1B1508),
        secondaryContainer = Color(0xFF2B2D18),
        onSecondaryContainer = Color(0xFFEDE6CE),
        tertiary = Color(0xFFE5A456),
        onTertiary = Color(0xFF1B1508),
        tertiaryContainer = Color(0xFF362614),
        onTertiaryContainer = Color(0xFFF6EFDE),
        background = Color(0xFF12100B),
        onBackground = Color(0xFFF3ECE0),
        surface = Color(0xFF1C1810),
        onSurface = Color(0xFFF3ECE0),
        surfaceVariant = Color(0xFF2A2418),
        onSurfaceVariant = Color(0xFFB3A68E),
        outline = Color(0xFF3B3324),
        outlineVariant = Color(0xFF3B3324),
        error = DarkDangerRed,
        errorContainer = ForbiddenBgDark,
        onErrorContainer = DarkDangerRed
    )
    DeenlipiAppPalette.ROYAL_INDIGO -> darkColorScheme(
        primary = Color(0xFF8FB0E6),
        onPrimary = Color(0xFF0A1424),
        primaryContainer = Color(0xFF1C2C45),
        onPrimaryContainer = Color(0xFFE8EEF8),
        secondary = Color(0xFFE0C47F),
        onSecondary = Color(0xFF0A1424),
        secondaryContainer = Color(0xFF222D3D),
        onSecondaryContainer = Color(0xFFEAD49A),
        tertiary = Color(0xFFE0B46A),
        onTertiary = Color(0xFF0A1424),
        tertiaryContainer = Color(0xFF2F281A),
        onTertiaryContainer = Color(0xFFE8EEF8),
        background = Color(0xFF0B111B),
        onBackground = Color(0xFFE8EEF6),
        surface = Color(0xFF131D2D),
        onSurface = Color(0xFFE8EEF6),
        surfaceVariant = Color(0xFF1B293E),
        onSurfaceVariant = Color(0xFF96A6BE),
        outline = Color(0xFF273954),
        outlineVariant = Color(0xFF273954),
        error = DarkDangerRed,
        errorContainer = ForbiddenBgDark,
        onErrorContainer = DarkDangerRed
    )
}

val DeenlipiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DeenlipiTheme(
    darkTheme: Boolean = false,
    palette: DeenlipiAppPalette = DeenlipiAppPalette.EMERALD,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) buildDarkScheme(palette) else buildLightScheme(palette)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = findWindowActivity(view.context)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
                @Suppress("DEPRECATION")
                if (Build.VERSION.SDK_INT < 35) {
                    window.navigationBarColor = colorScheme.surface.toArgb()
                }
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DeenlipiShapes,
        content = content
    )
}

private tailrec fun findWindowActivity(context: Context): Activity? = when (context) {
    is Activity -> context
    is ContextWrapper -> findWindowActivity(context.baseContext)
    else -> null
}
