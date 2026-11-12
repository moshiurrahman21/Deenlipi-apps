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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DinlipiLightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OffWhite,
    primaryContainer = LightGreen,
    onPrimaryContainer = DeepEmerald,
    secondary = DeepEmerald,
    onSecondary = OffWhite,
    secondaryContainer = SoftGold,
    onSecondaryContainer = DeepEmerald,
    tertiary = SupportAmber,
    onTertiary = OffWhite,
    tertiaryContainer = SupportAmberLight,
    onTertiaryContainer = DarkText,
    background = OffWhite,
    onBackground = DarkText,
    surface = CardWhite,
    onSurface = DarkText,
    surfaceVariant = LightGreen,
    onSurfaceVariant = MutedText,
    outline = LightGreenBorder,
    outlineVariant = LightGreenBorder,
    error = DangerRed
)

private val DinlipiDarkColorScheme = darkColorScheme(
    primary = DarkPrimaryGreen,
    onPrimary = DarkSurface,
    primaryContainer = DarkLightGreen,
    onPrimaryContainer = DarkSoftGold,
    secondary = DarkDeepEmerald,
    onSecondary = DarkSurface,
    secondaryContainer = DarkCard,
    onSecondaryContainer = DarkSoftGold,
    tertiary = DarkSupportAmber,
    onTertiary = DarkSurface,
    tertiaryContainer = DarkSupportAmberLight,
    onTertiaryContainer = DarkTextPrimary,
    background = DarkSurface,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkLightGreenBorder,
    outlineVariant = DarkLightGreenBorder,
    error = DarkDangerRed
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
