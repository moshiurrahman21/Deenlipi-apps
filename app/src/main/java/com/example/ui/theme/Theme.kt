package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.shape.RoundedCornerShape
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

private val DinlipiLightColorScheme = lightColorScheme(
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

private val DinlipiDarkColorScheme = darkColorScheme(
    primary = MushafDarkAccent,
    onPrimary = MushafDarkBg,
    primaryContainer = DarkLightGreen,
    onPrimaryContainer = MushafDarkTextPrimary,
    secondary = MushafDarkAccent,
    onSecondary = MushafDarkBg,
    secondaryContainer = Color(0xFF28261E),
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

val DinlipiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DinlipiTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DinlipiDarkColorScheme else DinlipiLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = findWindowActivity(view.context)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DinlipiShapes,
        content = content
    )
}

private tailrec fun findWindowActivity(context: Context): Activity? = when (context) {
    is Activity -> context
    is ContextWrapper -> findWindowActivity(context.baseContext)
    else -> null
}
