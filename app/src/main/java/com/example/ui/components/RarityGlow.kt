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
import com.example.ui.theme.DeepBurgundy
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.RarityCommonBorder
import com.example.ui.theme.RarityCommonSecondary
import com.example.ui.theme.RarityCursedCrimson
import com.example.ui.theme.RarityCursedVoid
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.RarityRareColor
import com.example.ui.theme.RarityRareSecondary
import com.example.ui.theme.RarityUltraRareColor
import com.example.ui.theme.RarityUltraRareSecondary
import com.example.ui.theme.RarityUncommonColor
import com.example.ui.theme.RarityUncommonSecondary
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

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

fun getRarityGlowSpec(rarity: Rarity): RarityGlowSpec = when (rarity) {
    Rarity.COMMON -> RarityGlowSpec(
        borderColor = RarityCommonBorder,
        secondaryBorderColor = RarityCommonSecondary,
        glowColor = RarityCommonBorder,
        minGlowRadius = 6.dp,
        maxGlowRadius = 6.dp,
        minGlowAlpha = 0.14f,
        maxGlowAlpha = 0.14f
    )
    Rarity.UNCOMMON -> RarityGlowSpec(
        borderColor = RarityUncommonColor,
        secondaryBorderColor = RarityUncommonSecondary,
        glowColor = RarityUncommonColor,
        minGlowRadius = 10.dp,
        maxGlowRadius = 10.dp,
        minGlowAlpha = 0.22f,
        maxGlowAlpha = 0.22f
    )
    Rarity.RARE -> RarityGlowSpec(
        borderColor = RarityRareColor,
        secondaryBorderColor = RarityRareSecondary,
        glowColor = RarityRareColor,
        minGlowRadius = 12.dp,
        maxGlowRadius = 18.dp,
        minGlowAlpha = 0.26f,
        maxGlowAlpha = 0.44f,
        pulseDurationMs = 2600,
        triggersRevealBurst = true
    )
    Rarity.ULTRA_RARE -> RarityGlowSpec(
        borderColor = RarityUltraRareColor,
        secondaryBorderColor = RarityUltraRareSecondary,
        glowColor = RarityUltraRareColor,
        minGlowRadius = 14.dp,
        maxGlowRadius = 22.dp,
        minGlowAlpha = 0.34f,
        maxGlowAlpha = 0.56f,
        pulseDurationMs = 2200,
        shimmerDurationMs = 3800,
        triggersRevealBurst = true
    )
    Rarity.LEGENDARY -> RarityGlowSpec(
        borderColor = RarityLegendaryGold,
        secondaryBorderColor = DeepBurgundy,
        glowColor = RarityLegendaryGold,
        minGlowRadius = 16.dp,
        maxGlowRadius = 24.dp,
        minGlowAlpha = 0.40f,
        maxGlowAlpha = 0.60f,
        secondaryGlowColor = DeepBurgundy,
        secondaryMinGlowRadius = 24.dp,
        secondaryMaxGlowRadius = 34.dp,
        secondaryMinGlowAlpha = 0.28f,
        secondaryMaxGlowAlpha = 0.44f,
        pulseDurationMs = 1900,
        shimmerDurationMs = 3000,
        hasEdgeGlints = true,
        triggersRevealBurst = true
    )
    Rarity.CURSED -> RarityGlowSpec(
        borderColor = RarityCursedCrimson,
        secondaryBorderColor = RarityCursedVoid,
        glowColor = RarityCursedCrimson,
        minGlowRadius = 20.dp,
        maxGlowRadius = 30.dp,
        minGlowAlpha = 0.52f,
        maxGlowAlpha = 0.78f,
        secondaryGlowColor = RarityCursedVoid,
        secondaryMinGlowRadius = 28.dp,
        secondaryMaxGlowRadius = 40.dp,
        secondaryMinGlowAlpha = 0.42f,
        secondaryMaxGlowAlpha = 0.64f,
        pulseDurationMs = 1450,
        shimmerDurationMs = 2200,
        hasEdgeGlints = true,
        triggersRevealBurst = true
    )
}

fun Modifier.rarityOuterGlow(
    spec: RarityGlowSpec?,
    cornerRadius: Dp,
    pulseFraction: Float,
    burstIntensity: Float = 0f,
    isCompact: Boolean = false
): Modifier {
    if (spec == null) return this
    val scale = if (isCompact) 0.5f else 1f

    return this.drawBehind {
        val baseCornerPx = cornerRadius.toPx()
        val t = pulseFraction.coerceIn(0f, 1f)
        val burst = burstIntensity.coerceIn(0f, 1f)

        val secColor = spec.secondaryGlowColor
        if (secColor != null) {
            val secRadiusPx = lerp(
                spec.secondaryMinGlowRadius.toPx(),
                spec.secondaryMaxGlowRadius.toPx(),
                t
            ) * scale + (12.dp.toPx() * scale * burst)
            val secAlpha = (lerp(
                spec.secondaryMinGlowAlpha,
                spec.secondaryMaxGlowAlpha,
                t
            ) + 0.22f * burst).coerceIn(0f, 0.85f)
            drawFeatheredHalo(
                color = secColor,
                maxSpreadPx = secRadiusPx,
                peakAlpha = secAlpha,
                baseCornerPx = baseCornerPx,
                layers = 6
            )
        }

        val primaryRadiusPx = lerp(
            spec.minGlowRadius.toPx(),
            spec.maxGlowRadius.toPx(),
            t
        ) * scale + (10.dp.toPx() * scale * burst)
        val primaryAlpha = (lerp(
            spec.minGlowAlpha,
            spec.maxGlowAlpha,
            t
        ) + 0.24f * burst).coerceIn(0f, 0.9f)

        drawFeatheredHalo(
            color = spec.glowColor,
            maxSpreadPx = primaryRadiusPx,
            peakAlpha = primaryAlpha,
            baseCornerPx = baseCornerPx,
            layers = 5
        )

        if (burst > 0.02f) {
            val rimSpread = 2.5.dp.toPx()
            drawRoundRect(
                color = MutedParchment.copy(alpha = 0.45f * burst),
                topLeft = Offset(-rimSpread, -rimSpread),
                size = Size(size.width + rimSpread * 2f, size.height + rimSpread * 2f),
                cornerRadius = CornerRadius(baseCornerPx + rimSpread),
                style = Stroke(width = 2.dp.toPx())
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
        val falloff = (1f - ratio * 0.75f)
        val layerAlpha = (peakAlpha * stepWeight * 1.35f * falloff).coerceIn(0f, 0.35f)
        drawRoundRect(
            color = color.copy(alpha = layerAlpha),
            topLeft = Offset(-spread, -spread),
            size = Size(size.width + spread * 2f, size.height + spread * 2f),
            cornerRadius = CornerRadius(baseCornerPx + spread)
        )
    }
}

fun DrawScope.drawLegendaryEdgeGlints(
    phase: Float,
    isCompact: Boolean
) {
    val inset = 2.dp.toPx()
    val w = max(size.width - inset * 2f, 1f)
    val h = max(size.height - inset * 2f, 1f)
    val perimeter = 2f * (w + h)
    val glintCount = if (isCompact) 3 else 4
    val maxArm = if (isCompact) 4.5.dp.toPx() else 7.5.dp.toPx()

    for (i in 0 until glintCount) {
        val offsetPhase = (phase + i.toFloat() / glintCount) % 1f
        val d = offsetPhase * perimeter
        val pt = pointOnRoundedBorder(d, w, h, inset)
        val twinkle = ((sin((offsetPhase * 6f * PI) + i * 1.9) + 1.0) / 2.0).toFloat()
        val alpha = 0.22f + 0.68f * twinkle
        val arm = maxArm * (0.45f + 0.55f * twinkle)
        val stroke = if (isCompact) 0.9.dp.toPx() else 1.2.dp.toPx()

        drawCircle(
            color = RarityLegendaryGold.copy(alpha = alpha * 0.35f),
            radius = arm * 0.85f,
            center = pt
        )
        drawLine(
            color = MutedParchment.copy(alpha = alpha),
            start = Offset(pt.x - arm, pt.y),
            end = Offset(pt.x + arm, pt.y),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = MutedParchment.copy(alpha = alpha),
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
