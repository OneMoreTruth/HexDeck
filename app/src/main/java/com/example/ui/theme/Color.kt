package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// --- HEXDECK Gothic Bloody Core Palette (Dark Theme Only) ---
val HexBackground = Color(0xFF0B0809)       // Near-black canvas
val HexCharcoal = Color(0xFF171012)         // Dried-blood charcoal surface
val HexSurface = Color(0xFF171012)          // Primary card & panel surface
val HexSurfaceHigh = Color(0xFF22171A)      // Raised interactive surface
val HexBorder = Color(0xFF332326)           // Thin antique dark border
val HexBorderStrong = Color(0xFF4B3338)     // Emphasized antique hairline border
val AntiqueBorder = Color(0xFF4C3A32)       // Warm tarnished-iron hairline

// --- Blood & Crimson Brand Accents ---
val BloodRed = Color(0xFF8E0E18)            // Primary buttons & selected nav item
val BrightCrimson = Color(0xFFD11F2D)       // Highlights (borders, icons, focus — used sparingly)
val DeepBurgundy = BloodRed                 // Mapped cleanly to Blood Red
val BurgundyHover = Color(0xFFA81521)
val BurgundyContainer = Color(0xFF2B0A0E)
val TarnishedGold = Color(0xFFB08D57)       // Rare accents & rewards
val AntiqueBronze = Color(0xFF947447)
val AgedBrass = TarnishedGold
val MutedParchment = Color(0xFFD9CCBC)

// --- Hero Banner Gradient Stops ---
val HeroGradientStart = Color(0xFF050304)
val HeroGradientMid = Color(0xFF4A050C)
val HeroGradientEnd = Color(0xFF8E0E18)

// --- Gothic Card Tile Artwork Mat Backgrounds (Replaces Pastels) ---
val TileMatOxblood = Color(0xFF3A0A10)
val TileMatBruisePurple = Color(0xFF241530)
val TileMatRotGreen = Color(0xFF17241A)
val TileMatMidnightBlue = Color(0xFF101C2C)

// --- Liquid Glass Smoked Black & Faint Crimson Rim ---
val GlassSmokedBlack = Color(0xFF0B0809).copy(alpha = 0.36f)
val GlassCrimsonRim = Color(0xFFD11F2D).copy(alpha = 0.34f)
val GlassFallbackTop = Color(0xFF1E1416).copy(alpha = 0.90f)
val GlassFallbackBottom = Color(0xFF110B0C).copy(alpha = 0.94f)

// --- Text Hierarchy ---
val TextPrimary = Color(0xFFEDE3D5)         // Bone white
val TextSecondary = Color(0xFFA8999A)       // Secondary ash
val TextMuted = Color(0xFF726466)           // Muted ash

// --- Legacy Aliases (mapped cleanly to the gothic bloody palette) ---
val Obsidian = HexBackground
val ObsidianElevated = HexCharcoal
val CryptSurface = HexSurface
val CryptSurfaceHigh = HexSurfaceHigh
val ZincBorder = HexBorder
val ZincMuted = TextMuted
val AshGray = TextSecondary
val BoneWhite = TextPrimary

val CrimsonPrimary = BloodRed
val DeepCrimson = Color(0xFF4A050C)
val BloodGlow = BrightCrimson
val CrimsonContainer = BurgundyContainer

// --- Card Rarity Identity ---
val RarityCommonColor = Color(0xFF938A8B)
val RarityCommonBorder = Color(0xFF6B6264)
val RarityCommonSecondary = Color(0xFF4A4345)

val RarityUncommonColor = Color(0xFFB56B45)
val RarityUncommonSecondary = Color(0xFF6E3B23)

val RarityRareColor = Color(0xFF538E6B)
val RarityRareSecondary = Color(0xFF2E543E)

val RarityUltraRareColor = Color(0xFF915FA0)
val RarityUltraRareSecondary = Color(0xFF533160)
val RarityUltraRareCyan = Color(0xFF9B7BA8)

val RarityLegendaryGold = TarnishedGold
val RarityLegendaryBlood = BloodRed

val RarityCursedCrimson = Color(0xFFE11D48)    // Electric blood-crimson (rarest 1-in-3,000 tier)
val RarityCursedVoid = Color(0xFF14050A)       // Abyssal void black
val RarityCursedAsh = Color(0xFFFDA4AF)        // Bone-rose cursed glint

// --- Currencies & Semantics ---
val CoinGold = TarnishedGold
val ShardViolet = Color(0xFFA67EB5)
val WarningAmber = TarnishedGold
val SuccessEmerald = Color(0xFF5A9470)
val StatusDanger = BrightCrimson

// --- Stat Accent Tokens ---
val StatPowerColor = BrightCrimson
val StatHealthColor = Color(0xFF5A9470)
val StatFearColor = Color(0xFF758DA1)
val StatSpeedColor = TarnishedGold
val StatOccultColor = Color(0xFFA67EB5)
