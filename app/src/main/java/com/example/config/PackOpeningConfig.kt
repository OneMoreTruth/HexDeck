package com.example.config

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.Rarity
import com.example.ui.theme.RarityCommonColor
import com.example.ui.theme.RarityCursedAsh
import com.example.ui.theme.RarityCursedCrimson
import com.example.ui.theme.RarityCursedVoid
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.RarityRareColor
import com.example.ui.theme.RarityUltraRareColor
import com.example.ui.theme.RarityUncommonColor

/**
 * Centralized timing, tear threshold, texture path, and rarity light-leak configs
 * for the interactive 3D Pack Opening & Rip Reveal experience.
 */
object PackOpeningConfig {
    /** Single swap point for the booster pack foil texture image. */
    @DrawableRes
    val PACK_TEXTURE_RES_ID: Int = R.drawable.pack_hexdeck

    /** Exact aspect ratio of the imported 1024x1536 HEXDECK booster pack image (2:3). */
    const val PACK_ASPECT_RATIO: Float = 1024f / 1536f

    /** Vertical position (0..1) of the top tear seam beneath the crimp. */
    const val TEAR_LINE_FRACTION: Float = 0.125f

    /** Horizontal drag progress (0..1) required to snap the foil strip completely free. */
    const val TEAR_COMPLETE_THRESHOLD: Float = 0.72f

    // Stage timing constants (ms)
    const val ARRIVAL_SPIN_DURATION_MS: Int = 620
    const val RIP_SLICE_DURATION_MS: Int = 560
    const val LIGHT_LEAK_SURGE_MS: Int = 680
    const val CARD_EXTRACT_MS: Int = 720
    const val SHAKE_DURATION_MS: Int = 480
    const val SPECULAR_SWEEP_MS: Int = 3200

    /** Maximum 3D pitch angle (degrees) when inspecting/tilting the sealed pack. */
    const val MAX_TILT_DEGREES: Float = 24f
}

data class RarityLightLeakSpec(
    val primaryColor: Color,
    val secondaryColor: Color,
    val coreColor: Color,
    val shouldShake: Boolean
)

fun getRarityLightLeakSpec(rarity: Rarity): RarityLightLeakSpec = when (rarity) {
    Rarity.COMMON -> RarityLightLeakSpec(
        primaryColor = RarityCommonColor,
        secondaryColor = Color(0xFFD4D4D8),
        coreColor = Color(0xFFF4F4F5),
        shouldShake = false
    )
    Rarity.UNCOMMON -> RarityLightLeakSpec(
        primaryColor = RarityUncommonColor,
        secondaryColor = Color(0xFFC4825E),
        coreColor = Color(0xFFF5EAE3),
        shouldShake = false
    )
    Rarity.RARE -> RarityLightLeakSpec(
        primaryColor = RarityRareColor,
        secondaryColor = Color(0xFF7AA88D),
        coreColor = Color(0xFFEAF3EE),
        shouldShake = false
    )
    Rarity.ULTRA_RARE -> RarityLightLeakSpec(
        primaryColor = RarityUltraRareColor,
        secondaryColor = Color(0xFFA67FB0),
        coreColor = Color(0xFFF2ECF4),
        shouldShake = true
    )
    Rarity.LEGENDARY -> RarityLightLeakSpec(
        primaryColor = RarityLegendaryGold,
        secondaryColor = RarityRareColor,
        coreColor = Color(0xFFFFFBEB),
        shouldShake = true
    )
    Rarity.CURSED -> RarityLightLeakSpec(
        primaryColor = RarityCursedCrimson,
        secondaryColor = RarityCursedVoid,
        coreColor = RarityCursedAsh,
        shouldShake = true
    )
}
