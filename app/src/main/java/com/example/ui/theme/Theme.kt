package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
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

val DinlipiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DinlipiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DinlipiLightColorScheme,
        typography = Typography,
        shapes = DinlipiShapes,
        content = content
    )
}
