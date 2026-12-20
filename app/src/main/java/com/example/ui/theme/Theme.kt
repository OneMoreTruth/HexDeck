package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HexDeckDarkColorScheme = darkColorScheme(
    primary = AntiqueBronze,
    onPrimary = HexBackground,
    primaryContainer = BurgundyContainer,
    onPrimaryContainer = TextPrimary,
    secondary = AgedBrass,
    onSecondary = HexBackground,
    secondaryContainer = HexSurfaceHigh,
    onSecondaryContainer = MutedParchment,
    tertiary = RarityUltraRareColor,
    onTertiary = TextPrimary,
    background = HexBackground,
    onBackground = TextPrimary,
    surface = HexSurface,
    onSurface = TextPrimary,
    surfaceVariant = HexCharcoal,
    onSurfaceVariant = TextSecondary,
    outline = HexBorder,
    outlineVariant = DeepBurgundy,
    error = StatusDanger,
    onError = TextPrimary
)

private val HexDeckShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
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
