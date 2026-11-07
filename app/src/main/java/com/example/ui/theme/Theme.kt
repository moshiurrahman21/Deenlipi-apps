package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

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
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DinlipiDarkColorScheme else DinlipiLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DinlipiShapes,
        content = content
    )
}
