package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NabdDarkColorScheme = darkColorScheme(
    primary = CoralPrimary,
    onPrimary = TextPrimary,
    primaryContainer = Color(0xFF4A1331),
    onPrimaryContainer = CoralGlow,
    secondary = AmethystSecondary,
    onSecondary = TextPrimary,
    secondaryContainer = DeepViolet,
    onSecondaryContainer = TextPrimary,
    tertiary = GoldCoin,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedPlum,
    onSurfaceVariant = TextSecondary,
    outline = DividerPlum,
    error = LiveCrimson,
    onError = TextPrimary
)

private val NabdShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NabdLiveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NabdDarkColorScheme,
        typography = AppTypography,
        shapes = NabdShapes,
        content = content
    )
}
