package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// --- Liquid Glass Core Palette ---
val Accent = Color(0xFFE3263F)
val GlassCanvas = Color(0xFF07060B)
val GlassFallback = Color(0xFF24171F)
val GlassSheetContainer = Color(0xEB231620)
val GlassTrayContainer = Color(0xCC21141C)
val GlassButtonTextDark = Color(0xFF111111)
val GlassDivider = Color(0x1CFFFFFF)

// --- Progress Ring Colors ---
val RingLevelColor = Color(0xFFFF375F)
val RingCollectionColor = Color(0xFFFFD60A)
val RingWinRateColor = Color(0xFF64D2FF)

// --- Core Surfaces (mapped cleanly to Liquid Glass dark theme) ---
val HexBackground = GlassCanvas
val HexCharcoal = Color(0xFF160E15)
val HexSurface = Color(0xFF1C131B)
val HexSurfaceHigh = GlassFallback
val HexBorder = Color(0x24FFFFFF)
val HexBorderStrong = Color(0x40FFFFFF)
val AntiqueBorder = Color(0x2EFFFFFF)

// --- Brand Accents ---
val BloodRed = Accent
val BrightCrimson = Accent
val DeepBurgundy = Accent
val BurgundyHover = Color(0xFFF03C54)
val BurgundyContainer = Color(0x3DE3263F)
val TarnishedGold = Color(0xFFC4A062)
val AntiqueBronze = Color(0xFFC98455)
val AgedBrass = TarnishedGold
val MutedParchment = Color(0xFFEAEAEA)

// --- Hero Banner Gradient Stops ---
val HeroGradientStart = GlassCanvas
val HeroGradientMid = Color(0xFF2B0E17)
val HeroGradientEnd = Accent

// --- Card Tile Artwork Mat Backgrounds ---
val TileMatOxblood = Color(0xFF2D1018)
val TileMatBruisePurple = Color(0xFF241530)
val TileMatRotGreen = Color(0xFF17241A)
val TileMatMidnightBlue = Color(0xFF121828)

// --- Legacy Glass Tokens (kept for compatibility across components) ---
val GlassSmokedBlack = Color(0x1FFFFFFF)
val GlassCrimsonRim = Color(0x24FFFFFF)
val GlassFallbackTop = GlassFallback
val GlassFallbackBottom = Color(0xFF191016)

// --- Text Hierarchy ---
val TextPrimary = Color.White
val TextSecondary = Color(0xB0FFFFFF)       // White 69%
val TextMuted = Color(0x88FFFFFF)

// --- Legacy Aliases ---
val Obsidian = HexBackground
val ObsidianElevated = HexCharcoal
val CryptSurface = HexSurface
val CryptSurfaceHigh = HexSurfaceHigh
val ZincBorder = HexBorder
val ZincMuted = TextMuted
val AshGray = TextSecondary
val BoneWhite = TextPrimary

val CrimsonPrimary = Accent
val DeepCrimson = Color(0xFF5A0B18)
val BloodGlow = Accent
val CrimsonContainer = BurgundyContainer

// --- Card Rarity Identity (Liquid Glass exact spec) ---
val RarityCommonColor = Color(0xFF9A9294)
val RarityCommonBorder = Color(0xFF9A9294)
val RarityCommonSecondary = Color(0xFF4A4345)

val RarityUncommonColor = Color(0xFFC98455)
val RarityUncommonSecondary = Color(0xFF6E4428)

val RarityRareColor = Color(0xFF5FA878)
val RarityRareSecondary = Color(0xFF2D563C)

val RarityUltraRareColor = Color(0xFFA678C8)
val RarityUltraRareSecondary = Color(0xFF523569)
val RarityUltraRareCyan = Color(0xFFA678C8)

val RarityLegendaryGold = Color(0xFFC4A062)
val RarityLegendaryBlood = Accent

val RarityCursedCrimson = Color(0xFFE0415A)
val RarityCursedVoid = Color(0xFF160912)
val RarityCursedAsh = Color(0xFFFFA5B4)

// --- Currencies & Semantics ---
val CoinGold = Color(0xFFFFD60A)
val ShardViolet = Color(0xFFA678C8)
val WarningAmber = Color(0xFFFFD60A)
val SuccessEmerald = Color(0xFF5FA878)
val StatusDanger = Accent

// --- Stat Accent Tokens ---
val StatPowerColor = Accent
val StatHealthColor = Color(0xFF5FA878)
val StatFearColor = Color(0xFF64D2FF)
val StatSpeedColor = Color(0xFFFFD60A)
val StatOccultColor = Color(0xFFA678C8)
