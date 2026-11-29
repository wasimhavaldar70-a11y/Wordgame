package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightGameColorScheme = lightColorScheme(
    primary = CandyIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = InkDeep,
    secondary = CoralPop,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4E8),
    onSecondaryContainer = Color(0xFF881337),
    tertiary = SunnyAmber,
    onTertiary = InkDeep,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = CreamCanvas,
    onBackground = InkDeep,
    surface = CardWhite,
    onSurface = InkDeep,
    surfaceVariant = SoftCloud,
    onSurfaceVariant = InkMuted,
    outline = BoardCellBorder,
    error = CoralPopDark,
    onError = Color.White
)

private val DarkGameColorScheme = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = InkDeep,
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFFFF7A93),
    onSecondary = InkDeep,
    secondaryContainer = Color(0xFF881337),
    onSecondaryContainer = Color(0xFFFFE4E8),
    tertiary = SunnyAmber,
    onTertiary = InkDeep,
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = CosmicBg,
    onBackground = CosmicText,
    surface = CosmicSurface,
    onSurface = CosmicText,
    surfaceVariant = CosmicCard,
    onSurfaceVariant = CosmicMuted,
    outline = Color(0xFF4338CA),
    error = Color(0xFFFF6B81),
    onError = InkDeep
)

val WordHuntShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun WordHuntTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkGameColorScheme else LightGameColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WordHuntTypography,
        shapes = WordHuntShapes,
        content = content
    )
}
