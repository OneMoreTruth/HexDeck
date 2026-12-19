package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CryptDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = BoneWhite,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = BoneWhite,
    secondary = RarityLegendaryGold,
    onSecondary = Obsidian,
    secondaryContainer = CryptSurfaceHigh,
    onSecondaryContainer = CoinGold,
    tertiary = RarityUltraRareColor,
    onTertiary = BoneWhite,
    background = Obsidian,
    onBackground = BoneWhite,
    surface = CryptSurface,
    onSurface = BoneWhite,
    surfaceVariant = CryptSurfaceHigh,
    onSurfaceVariant = AshGray,
    outline = ZincBorder,
    outlineVariant = DeepCrimson,
    error = BloodGlow,
    onError = BoneWhite
)

private val CryptShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CryptDeckTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CryptDarkColorScheme,
        typography = Typography,
        shapes = CryptShapes,
        content = content
    )
}
