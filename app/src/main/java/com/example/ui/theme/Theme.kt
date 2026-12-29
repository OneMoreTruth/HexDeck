package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HexDeckDarkColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    primaryContainer = BurgundyContainer,
    onPrimaryContainer = Color.White,
    secondary = Color.White,
    onSecondary = GlassButtonTextDark,
    secondaryContainer = GlassFallback,
    onSecondaryContainer = Color.White,
    tertiary = RingWinRateColor,
    onTertiary = GlassButtonTextDark,
    background = GlassCanvas,
    onBackground = Color.White,
    surface = HexSurface,
    onSurface = Color.White,
    surfaceVariant = GlassFallback,
    onSurfaceVariant = TextSecondary,
    outline = HexBorder,
    outlineVariant = HexBorderStrong,
    error = Accent,
    onError = Color.White
)

// Liquid Glass geometry: 16dp cards, 28dp panels, 36dp sheets
private val HexDeckShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun CryptDeckTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HexDeckDarkColorScheme,
        typography = Typography,
        shapes = HexDeckShapes,
        content = content
    )
}
