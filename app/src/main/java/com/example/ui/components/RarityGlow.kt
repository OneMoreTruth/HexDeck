package com.example.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.Rarity
import com.example.ui.theme.RarityCommonBorder
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.RarityRareColor
import com.example.ui.theme.RarityUltraRareColor
import com.example.ui.theme.RarityUncommonColor
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

/**
 * Centralized rarity glow, border, shimmer, and edge-glint tokens.
 * Native Compose equivalent of CSS glow classes and @keyframes animations.
 */
data class RarityGlowSpec(
    val borderColor: Color,
    val secondaryBorderColor: Color,
    val glowColor: Color,
    val minGlowRadius: Dp,
    val maxGlowRadius: Dp,
    val minGlowAlpha: Float,
    val maxGlowAlpha: Float,
    val secondaryGlowColor: Color? = null,
    val secondaryMinGlowRadius: Dp = 0.dp,
    val secondaryMaxGlowRadius: Dp = 0.dp,
    val secondaryMinGlowAlpha: Float = 0f,
    val secondaryMaxGlowAlpha: Float = 0f,
    val pulseDurationMs: Int = 0,
    val shimmerDurationMs: Int = 0,
    val hasEdgeGlints: Boolean = false,
    val triggersRevealBurst: Boolean = false
) {
    val isPulsing: Boolean get() = pulseDurationMs > 0
    val hasShimmer: Boolean get() = shimmerDurationMs > 0
}

/**
 * Single source of truth for rarity-based card glow & foil styling across every screen.
 */
fun getRarityGlowSpec(rarity: Rarity): RarityGlowSpec = when (rarity) {
    Rarity.COMMON -> RarityGlowSpec(
        borderColor = RarityCommonBorder,
        secondaryBorderColor = Color(0xFF52525B),
        glowColor = RarityCommonBorder,
        minGlowRadius = 8.dp,
        maxGlowRadius = 8.dp,
        minGlowAlpha = 0.20f,
        maxGlowAlpha = 0.20f
    )
    Rarity.UNCOMMON -> RarityGlowSpec(
        borderColor = RarityUncommonColor,
        secondaryBorderColor = Color(0xFF059669),
        glowColor = RarityUncommonColor,
        minGlowRadius = 14.dp,
        maxGlowRadius = 14.dp,
        minGlowAlpha = 0.35f,
        maxGlowAlpha = 0.35f
    )
    Rarity.RARE -> RarityGlowSpec(
        borderColor = RarityRareColor,
        secondaryBorderColor = Color(0xFF991B1B),
        glowColor = RarityRareColor,
        minGlowRadius = 14.dp,
        maxGlowRadius = 24.dp,
        minGlowAlpha = 0.40f,
        maxGlowAlpha = 0.70f,
        pulseDurationMs = 2200,
        triggersRevealBurst = true
    )
    Rarity.ULTRA_RARE -> RarityGlowSpec(
        borderColor = RarityUltraRareColor,
        secondaryBorderColor = Color(0xFFC084FC),
        glowColor = RarityUltraRareColor,
        minGlowRadius = 18.dp,
        maxGlowRadius = 28.dp,
        minGlowAlpha = 0.48f,
        maxGlowAlpha = 0.80f,
        pulseDurationMs = 1900,
        shimmerDurationMs = 3500,
        triggersRevealBurst = true
    )
    Rarity.LEGENDARY -> RarityGlowSpec(
        borderColor = RarityLegendaryGold,
        secondaryBorderColor = RarityRareColor,
        glowColor = RarityLegendaryGold,
        minGlowRadius = 20.dp,
        maxGlowRadius = 26.dp,
        minGlowAlpha = 0.58f,
        maxGlowAlpha = 0.78f,
        secondaryGlowColor = RarityRareColor,
        secondaryMinGlowRadius = 32.dp,
        secondaryMaxGlowRadius = 42.dp,
        secondaryMinGlowAlpha = 0.38f,
        secondaryMaxGlowAlpha = 0.55f,
        pulseDurationMs = 1600,
        shimmerDurationMs = 2600,
        hasEdgeGlints = true,
        triggersRevealBurst = true
    )
}

/**
 * Draws soft feathered outer rarity glows behind a card using layered rounded-rect passes,
 * avoiding API-dependent BlurMaskFilter clipping issues across all Android renderers.
 */
fun Modifier.rarityOuterGlow(
    spec: RarityGlowSpec?,
    cornerRadius: Dp,
    pulseFraction: Float,
    burstIntensity: Float = 0f,
    isCompact: Boolean = false
): Modifier {
    if (spec == null) return this
    val scale = if (isCompact) 0.58f else 1f

    return this.drawBehind {
        val baseCornerPx = cornerRadius.toPx()
        val t = pulseFraction.coerceIn(0f, 1f)
        val burst = burstIntensity.coerceIn(0f, 1f)

        // Optional outer deep blood-crimson aura for Legendary dual-glow
        val secColor = spec.secondaryGlowColor
        if (secColor != null) {
            val secRadiusPx = lerp(
                spec.secondaryMinGlowRadius.toPx(),
                spec.secondaryMaxGlowRadius.toPx(),
                t
            ) * scale + (14.dp.toPx() * scale * burst)
            val secAlpha = (lerp(
                spec.secondaryMinGlowAlpha,
                spec.secondaryMaxGlowAlpha,
                t
            ) + 0.25f * burst).coerceIn(0f, 0.9f)
            drawFeatheredHalo(
                color = secColor,
                maxSpreadPx = secRadiusPx,
                peakAlpha = secAlpha,
                baseCornerPx = baseCornerPx,
                layers = 7
            )
        }

        // Primary rarity outer glow
        val primaryRadiusPx = lerp(
            spec.minGlowRadius.toPx(),
            spec.maxGlowRadius.toPx(),
            t
        ) * scale + (12.dp.toPx() * scale * burst)
        val primaryAlpha = (lerp(
            spec.minGlowAlpha,
            spec.maxGlowAlpha,
            t
        ) + 0.28f * burst).coerceIn(0f, 0.95f)

        drawFeatheredHalo(
            color = spec.glowColor,
            maxSpreadPx = primaryRadiusPx,
            peakAlpha = primaryAlpha,
            baseCornerPx = baseCornerPx,
            layers = 6
        )

        // Bright inner rim bloom during flip-reveal burst
        if (burst > 0.02f) {
            val rimSpread = 3.dp.toPx()
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f * burst),
                topLeft = Offset(-rimSpread, -rimSpread),
                size = Size(size.width + rimSpread * 2f, size.height + rimSpread * 2f),
                cornerRadius = CornerRadius(baseCornerPx + rimSpread),
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
    }
}

private fun DrawScope.drawFeatheredHalo(
    color: Color,
    maxSpreadPx: Float,
    peakAlpha: Float,
    baseCornerPx: Float,
    layers: Int
) {
    if (maxSpreadPx <= 0f || peakAlpha <= 0f) return
    val stepWeight = 1f / layers
    for (i in layers downTo 1) {
        val ratio = i.toFloat() / layers.toFloat()
        val spread = maxSpreadPx * ratio
        // Falloff concentrated softly near the card border for an authentic CSS box-shadow look
        val falloff = (1f - ratio * 0.72f)
        val layerAlpha = (peakAlpha * stepWeight * 1.45f * falloff).coerceIn(0f, 0.45f)
        drawRoundRect(
            color = color.copy(alpha = layerAlpha),
            topLeft = Offset(-spread, -spread),
            size = Size(size.width + spread * 2f, size.height + spread * 2f),
            cornerRadius = CornerRadius(baseCornerPx + spread)
        )
    }
}

/**
 * Draws crisp golden 4-point edge sparkle/glints orbiting a Legendary card's perimeter.
 */
fun DrawScope.drawLegendaryEdgeGlints(
    phase: Float,
    isCompact: Boolean
) {
    val inset = 2.dp.toPx()
    val w = max(size.width - inset * 2f, 1f)
    val h = max(size.height - inset * 2f, 1f)
    val perimeter = 2f * (w + h)
    val glintCount = if (isCompact) 3 else 5
    val maxArm = if (isCompact) 5.5.dp.toPx() else 9.dp.toPx()

    for (i in 0 until glintCount) {
        val offsetPhase = (phase + i.toFloat() / glintCount) % 1f
        val d = offsetPhase * perimeter
        val pt = pointOnRoundedBorder(d, w, h, inset)
        val twinkle = ((sin((offsetPhase * 6f * PI) + i * 1.9) + 1.0) / 2.0).toFloat()
        val alpha = 0.25f + 0.75f * twinkle
        val arm = maxArm * (0.45f + 0.55f * twinkle)
        val stroke = if (isCompact) 1.dp.toPx() else 1.4.dp.toPx()

        drawCircle(
            color = RarityLegendaryGold.copy(alpha = alpha * 0.42f),
            radius = arm * 0.9f,
            center = pt
        )
        drawLine(
            color = Color(0xFFFFFBEB).copy(alpha = alpha),
            start = Offset(pt.x - arm, pt.y),
            end = Offset(pt.x + arm, pt.y),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFFFFBEB).copy(alpha = alpha),
            start = Offset(pt.x, pt.y - arm),
            end = Offset(pt.x, pt.y + arm),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

private fun pointOnRoundedBorder(d: Float, w: Float, h: Float, inset: Float): Offset = when {
    d < w -> Offset(inset + d, inset)
    d < w + h -> Offset(inset + w, inset + (d - w))
    d < 2f * w + h -> Offset(inset + w - (d - (w + h)), inset + h)
    else -> Offset(inset, inset + h - (d - (2f * w + h)))
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
