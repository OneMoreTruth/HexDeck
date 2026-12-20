package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// --- HEXDECK Core Surfaces ---
val HexBackground = Color(0xFF101010)      // Near black primary canvas
val HexCharcoal = Color(0xFF181818)        // Dark charcoal bars & sheets
val HexSurface = Color(0xFF222222)         // Secondary card & panel surface
val HexSurfaceHigh = Color(0xFF2C2A28)     // Elevated interactive surface
val HexBorder = Color(0xFF34312D)          // Subtle warm iron divider
val HexBorderStrong = Color(0xFF47423B)    // Emphasized hairline border

// --- HEXDECK Brand Accents ---
val AntiqueBronze = Color(0xFF9A7950)
val AgedBrass = Color(0xFFB08B58)
val DeepBurgundy = Color(0xFF5C2028)
val BurgundyHover = Color(0xFF752933)
val BurgundyContainer = Color(0xFF2B1518)
val MutedParchment = Color(0xFFC7B99F)

// --- Text Hierarchy ---
val TextPrimary = Color(0xFFF2EEE7)
val TextSecondary = Color(0xFFA6A19A)
val TextMuted = Color(0xFF706C67)

// --- Legacy Aliases (mapped cleanly to the new HEXDECK identity) ---
val Obsidian = HexBackground
val ObsidianElevated = HexCharcoal
val CryptSurface = HexSurface
val CryptSurfaceHigh = HexSurfaceHigh
val ZincBorder = HexBorder
val ZincMuted = TextMuted
val AshGray = TextSecondary
val BoneWhite = TextPrimary

val CrimsonPrimary = DeepBurgundy
val DeepCrimson = Color(0xFF3E151B)
val BloodGlow = Color(0xFF9E424D)
val CrimsonContainer = BurgundyContainer

// --- Muted Card Rarity Identity ---
val RarityCommonColor = Color(0xFF83878C)      // Weathered slate grey & pewter
val RarityCommonBorder = Color(0xFF666A70)
val RarityCommonSecondary = Color(0xFF505459)

val RarityUncommonColor = Color(0xFFA86442)    // Burnt copper & rust orange
val RarityUncommonSecondary = Color(0xFF6E3E26)

val RarityRareColor = Color(0xFF4E8264)        // Muted forest green
val RarityRareSecondary = Color(0xFF30523F)

val RarityUltraRareColor = Color(0xFF7C5187)   // Muted deep aubergine purple
val RarityUltraRareSecondary = Color(0xFF4F3058)
val RarityUltraRareCyan = Color(0xFF8B7399)

val RarityLegendaryGold = AgedBrass            // Muted aged brass (5th tier harmony)
val RarityLegendaryBlood = DeepBurgundy

// --- Currencies & Semantics (muted premium tones) ---
val CoinGold = AgedBrass
val ShardViolet = Color(0xFF9A77A6)            // Muted aubergine tint for Soul Shards
val WarningAmber = AntiqueBronze
val SuccessEmerald = Color(0xFF5C8D70)         // Muted sage/forest confirmation
val StatusDanger = Color(0xFFA34B54)           // Muted crimson warning/error

// --- Stat Accent Tokens (refined & desaturated) ---
val StatPowerColor = Color(0xFF9E4750)
val StatHealthColor = Color(0xFF5C8D70)
val StatFearColor = Color(0xFF6D8394)
val StatSpeedColor = AgedBrass
val StatOccultColor = Color(0xFF9A77A6)
