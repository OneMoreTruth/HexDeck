package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HexDeckDarkColorScheme = darkColorScheme(
    primary = BloodRed,
    onPrimary = TextPrimary,
    primaryContainer = BurgundyContainer,
    onPrimaryContainer = TextPrimary,
    secondary = TarnishedGold,
    onSecondary = HexBackground,
    secondaryContainer = HexSurfaceHigh,
    onSecondaryContainer = TextPrimary,
    tertiary = BrightCrimson,
    onTertiary = TextPrimary,
    background = HexBackground,
    onBackground = TextPrimary,
    surface = HexSurface,
    onSurface = TextPrimary,
    surfaceVariant = HexSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = HexBorder,
    outlineVariant = AntiqueBorder,
    error = BrightCrimson,
    onError = TextPrimary
)

// Tighter gothic corners: 6dp buttons/chips, 10dp tiles, 16dp panels/sheets
private val HexDeckShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(16.dp)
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
