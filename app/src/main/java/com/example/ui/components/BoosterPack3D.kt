package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.PackOpeningConfig
import com.example.config.RarityLightLeakSpec
import com.example.model.PackTier
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.Obsidian
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.TarnishedGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Perspective-foreshortened occult summoning sigil + ground shadow beneath the floating 3D pack.
 * Tilts into the 3D floor plane (`rotationX = 70f`) and reacts to pack float, tilt, and light-leak surge.
 */
@Composable
fun SummoningAltarFloor3D(
    sigilRotationDeg: Float,
    floatFraction: Float,
    tiltYDeg: Float,
    lightBeam: Float,
    shockwave: Float,
    accentColor: Color,
    lightLeakSpec: RarityLightLeakSpec,
    density: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.graphicsLayer {
            rotationX = 72f
            cameraDistance = 16f * density
        }
    ) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val maxR = size.minDimension * 0.46f

        // Dynamic cast shadow that subtly shifts and breathes with pack float + 3D Y tilt
        val shadowShiftX = -tiltYDeg * 0.65f
        val shadowScale = (1f - floatFraction * 0.08f).coerceIn(0.84f, 1.08f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.72f),
                    Color.Black.copy(alpha = 0.28f),
                    Color.Transparent
                ),
                center = Offset(cx + shadowShiftX, cy),
                radius = maxR * 0.68f * shadowScale
            ),
            topLeft = Offset(cx + shadowShiftX - maxR * 0.68f * shadowScale, cy - maxR * 0.68f * shadowScale),
            size = Size(maxR * 1.36f * shadowScale, maxR * 1.36f * shadowScale)
        )

        // Glowing altar aura driven by rarity beam
        val ringColor = if (lightBeam > 0.05f) lightLeakSpec.primaryColor else accentColor
        val baseAlpha = (0.28f + 0.58f * lightBeam).coerceIn(0f, 1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ringColor.copy(alpha = 0.32f * (0.35f + lightBeam)),
                    ringColor.copy(alpha = 0.12f * (0.35f + lightBeam)),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = maxR * (0.95f + 0.25f * lightBeam)
            ),
            radius = maxR * (0.95f + 0.25f * lightBeam),
            center = Offset(cx, cy)
        )

        // Outer & inner concentric gothic ritual rings
        drawCircle(
            color = ringColor.copy(alpha = baseAlpha),
            radius = maxR * 0.88f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = ringColor.copy(alpha = baseAlpha * 0.6f),
            radius = maxR * 0.72f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Rotating hexagram geometry on the altar floor
        val radOffset = sigilRotationDeg * (PI / 180.0)
        for (tri in 0..1) {
            val path = Path()
            for (v in 0 until 3) {
                val angle = radOffset + (v * 2.0 * PI / 3.0) + (tri * PI / 3.0)
                val px = cx + (cos(angle) * maxR * 0.72f).toFloat()
                val py = cy + (sin(angle) * maxR * 0.72f).toFloat()
                if (v == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(
                path = path,
                color = ringColor.copy(alpha = baseAlpha * 0.55f),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        // 12 radial rune tick marks around the perimeter
        for (i in 0 until 12) {
            val angle = radOffset + i * (2.0 * PI / 12.0)
            val cosA = cos(angle).toFloat()
            val sinA = sin(angle).toFloat()
            drawLine(
                color = ringColor.copy(alpha = baseAlpha * 0.75f),
                start = Offset(cx + cosA * maxR * 0.74f, cy + sinA * maxR * 0.74f),
                end = Offset(cx + cosA * maxR * 0.88f, cy + sinA * maxR * 0.88f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Expanding 3D floor shockwave when pack rips / rarity surges
        if (shockwave > 0.01f && shockwave < 0.99f) {
            val waveRadius = maxR * (0.28f + shockwave * 1.15f)
            val waveAlpha = (1f - shockwave).coerceIn(0f, 1f)
            drawCircle(
                color = lightLeakSpec.coreColor.copy(alpha = waveAlpha * 0.85f),
                radius = waveRadius,
                center = Offset(cx, cy),
                style = Stroke(width = (5f * (1f - shockwave * 0.65f)).dp.toPx())
            )
            drawCircle(
                color = lightLeakSpec.primaryColor.copy(alpha = waveAlpha * 0.55f),
                radius = waveRadius * 0.78f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

/**
 * Renders the extruded metallic 3D side spine walls of the foil booster pack.
 * Smoothly emerges on the left or right edge as the pack rotates along the Y axis,
 * giving physical pouch thickness and specular metallic edge catchlights.
 */
@Composable
fun PackDepthEdges3D(
    normalizedRotY: Float,
    accentColor: Color,
    alphaFactor: Float,
    modifier: Modifier = Modifier
) {
    val rad = normalizedRotY * (PI.toFloat() / 180f)
    val sinY = sin(rad)
    val thicknessStrength = abs(sinY).coerceIn(0f, 1f)
    if (thicknessStrength < 0.04f || alphaFactor <= 0.02f) return

    Canvas(modifier = modifier) {
        val maxEdgePx = 15.dp.toPx()
        val edgeWidth = (maxEdgePx * thicknessStrength).coerceAtLeast(1.5.dp.toPx())
        val isRightVisible = sinY > 0f
        val xLeft = if (isRightVisible) size.width - edgeWidth * 0.45f else -edgeWidth * 0.55f
        val topY = size.height * 0.015f
        val bottomY = size.height * 0.985f

        val spineBrush = Brush.horizontalGradient(
            colors = if (isRightVisible) {
                listOf(
                    Color(0xFF0A0607).copy(alpha = 0.95f * alphaFactor),
                    Color(0xFF3E3538).copy(alpha = 0.95f * alphaFactor),
                    accentColor.copy(alpha = 0.65f * alphaFactor),
                    Color(0xFF1A1215).copy(alpha = 0.95f * alphaFactor)
                )
            } else {
                listOf(
                    Color(0xFF1A1215).copy(alpha = 0.95f * alphaFactor),
                    accentColor.copy(alpha = 0.65f * alphaFactor),
                    Color(0xFF3E3538).copy(alpha = 0.95f * alphaFactor),
                    Color(0xFF0A0607).copy(alpha = 0.95f * alphaFactor)
                )
            },
            startX = xLeft,
            endX = xLeft + edgeWidth
        )

        drawRoundRect(
            brush = spineBrush,
            topLeft = Offset(xLeft, topY),
            size = Size(edgeWidth, bottomY - topY),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )

        // Metallic crimp ridge lines along top & bottom of the 3D thickness spine
        val crimpStep = 4.dp.toPx()
        var y = topY + 6.dp.toPx()
        val topCrimpEnd = size.height * 0.11f
        while (y < topCrimpEnd) {
            drawLine(
                color = Color.White.copy(alpha = 0.22f * alphaFactor),
                start = Offset(xLeft + 1f, y),
                end = Offset(xLeft + edgeWidth - 1f, y),
                strokeWidth = 1.dp.toPx()
            )
            y += crimpStep
        }
    }
}

/**
 * Interactive reactive 3D metallic foil overlay:
 * - Tilted specular glare band that tracks live `(tiltX, tiltY)` plus ambient foil sweep
 * - Embossed vertical foil crimp grooves along the top and bottom booster seals
 * - Rim lighting that brightens the edge angled toward the virtual overhead key light
 */
@Composable
fun FoilLightingOverlay3D(
    tiltXDeg: Float,
    tiltYDeg: Float,
    foilSweep: Float,
    seamColor: Color,
    isFreePack: Boolean,
    showTopCrimp: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Live tilt-coupled specular foil reflection band
        val tiltShiftX = (tiltYDeg / 35f) * w * 0.65f
        val tiltShiftY = (tiltXDeg / 35f) * h * 0.45f
        val sweepX = w * foilSweep + tiltShiftX
        val glareTint = if (isFreePack) RarityLegendaryGold else Color.White

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    glareTint.copy(alpha = 0.06f),
                    glareTint.copy(alpha = 0.26f),
                    seamColor.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                start = Offset(sweepX - w * 0.2f, tiltShiftY),
                end = Offset(sweepX + w * 0.38f, h + tiltShiftY)
            )
        )

        // 2. Reactive 3D directional lighting (brighter on the side tilted toward camera/key light)
        val lightCenterX = w * (0.5f - (tiltYDeg / 45f).coerceIn(-0.45f, 0.45f))
        val lightCenterY = h * (0.34f + (tiltXDeg / 45f).coerceIn(-0.35f, 0.35f))
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.15f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.28f)
                ),
                center = Offset(lightCenterX, lightCenterY),
                radius = h * 0.85f
            )
        )

        // 3. Subtle pouch pillow-puff vertical foil highlights near left & right folds
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.30f),
                    Color.White.copy(alpha = 0.07f),
                    Color.Transparent,
                    Color.Transparent,
                    Color.White.copy(alpha = 0.08f),
                    Color.Black.copy(alpha = 0.32f)
                )
            )
        )

        // 4. Metallic crimped seal grooves along top & bottom edges
        val grooveCount = 26
        val grooveStep = w / grooveCount
        val bottomCrimpTop = h * 0.915f
        val topCrimpBottom = h * 0.095f

        for (i in 0..grooveCount) {
            val gx = i * grooveStep
            val grooveAlpha = if (i % 2 == 0) 0.16f else 0.07f
            if (showTopCrimp) {
                drawLine(
                    color = Color.White.copy(alpha = grooveAlpha),
                    start = Offset(gx, 0f),
                    end = Offset(gx, topCrimpBottom),
                    strokeWidth = 1.dp.toPx()
                )
            }
            drawLine(
                color = Color.White.copy(alpha = grooveAlpha),
                start = Offset(gx, bottomCrimpTop),
                end = Offset(gx, h),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

/**
 * Custom gothic metallic back face of a 3D HexDeck booster pack.
 * Visible whenever the user spins the pack past ±90° on the Y axis during 3D inspection!
 */
@Composable
fun BoosterPackBackFace3D(
    tier: PackTier,
    cardCount: Int,
    isFreePack: Boolean,
    tiltXDeg: Float,
    tiltYDeg: Float,
    foilSweep: Float,
    modifier: Modifier = Modifier
) {
    val accent = if (isFreePack) RarityLegendaryGold else tier.accentColor
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1C1316),
                        HexCharcoal,
                        Color(0xFF0E090B),
                        Color(0xFF1A1013)
                    )
                )
            )
            .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
    ) {
        // Metallic center vertical heat-seal fin (authentic trading card booster back!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val finW = 14.dp.toPx()
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.65f),
                        Color(0xFF3A2D30),
                        Color.White.copy(alpha = 0.14f),
                        Color(0xFF211619),
                        Color.Black.copy(alpha = 0.55f)
                    ),
                    startX = cx - finW / 2f,
                    endX = cx + finW / 2f
                ),
                topLeft = Offset(cx - finW / 2f, 0f),
                size = Size(finW, size.height)
            )

            // Gothic corner filigree frame
            val pad = 16.dp.toPx()
            drawRoundRect(
                color = accent.copy(alpha = 0.25f),
                topLeft = Offset(pad, size.height * 0.13f),
                size = Size(size.width - pad * 2f, size.height * 0.74f),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "OFFICIAL SEALED CRYPT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = accent,
                        fontSize = 8.5.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tier.title.uppercase(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = CinzelFontFamily,
                        color = BoneWhite,
                        letterSpacing = 1.4.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }

            // Central embossed occult wax seal emblem
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(accent.copy(alpha = 0.26f), Obsidian.copy(alpha = 0.94f))
                        )
                    )
                    .border(1.5.dp, accent.copy(alpha = 0.78f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "HEX",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = CinzelFontFamily,
                            color = BoneWhite,
                            letterSpacing = 3.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "DECK",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = CinzelFontFamily,
                            color = accent,
                            letterSpacing = 3.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Bottom card count + authentic booster barcode strip
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "$cardCount COLLECTIBLE HORROR CARDS\n${tier.guaranteeText.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = AshGray,
                        fontSize = 8.5.sp,
                        letterSpacing = 0.9.sp,
                        lineHeight = 13.sp
                    ),
                    textAlign = TextAlign.Center
                )
                // Mini gothic foil barcode
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(22.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BoneWhite.copy(alpha = 0.08f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val bars = listOf(2, 1, 3, 1, 2, 1, 1, 3, 2, 1, 2, 3, 1, 2, 1, 2, 1, 3)
                    bars.forEachIndexed { idx, weight ->
                        Box(
                            modifier = Modifier
                                .weight(weight.toFloat())
                                .fillMaxHeight()
                                .background(
                                    if (idx % 2 == 0) BoneWhite.copy(alpha = 0.55f) else Color.Transparent
                                )
                        )
                    }
                }
            }
        }

        FoilLightingOverlay3D(
            tiltXDeg = tiltXDeg,
            tiltYDeg = tiltYDeg,
            foilSweep = foilSweep,
            seamColor = accent,
            isFreePack = isFreePack,
            showTopCrimp = true,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Glowing 3D interior cavity of the opened foil booster pack.
 * Visible once the top crimp tears away and the front & back foil lips flare apart in 3D.
 */
@Composable
fun OpenPackCavity3D(
    splitOpen: Float,
    lightBeam: Float,
    lightLeakSpec: RarityLightLeakSpec,
    modifier: Modifier = Modifier
) {
    if (splitOpen <= 0.02f) return
    Canvas(modifier = modifier) {
        val seamY = size.height * PackOpeningConfig.TEAR_LINE_FRACTION
        val cavityHeight = (size.height * 0.075f) * splitOpen
        val inset = size.width * 0.045f

        // Dark silver-foil inner back lip
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF3E3538),
                    Color(0xFF140D10),
                    HexBackground
                ),
                startY = seamY - cavityHeight * 0.6f,
                endY = seamY + cavityHeight * 0.7f
            ),
            topLeft = Offset(inset, seamY - cavityHeight * 0.5f),
            size = Size(size.width - inset * 2f, cavityHeight)
        )

        // Glowing rarity light well spilling out of the interior mouth
        val glowAlpha = (0.35f + 0.65f * lightBeam).coerceIn(0f, 1f) * splitOpen
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    lightLeakSpec.coreColor.copy(alpha = 0.95f * glowAlpha),
                    lightLeakSpec.primaryColor.copy(alpha = 0.75f * glowAlpha),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, seamY),
                radius = size.width * 0.48f
            ),
            topLeft = Offset(inset * 0.6f, seamY - cavityHeight * 0.55f),
            size = Size(size.width - inset * 1.2f, cavityHeight * 1.1f)
        )
    }
}

/**
 * Volumetric 3D god-rays + rotating celestial shafts shooting upward from the torn booster seam.
 */
@Composable
fun VolumetricLightLeak3D(
    lightBeam: Float,
    rayPhase: Float,
    lightLeakSpec: RarityLightLeakSpec,
    modifier: Modifier = Modifier
) {
    if (lightBeam <= 0.01f) return
    Canvas(modifier = modifier) {
        val seamY = size.height * PackOpeningConfig.TEAR_LINE_FRACTION
        val cx = size.width * 0.5f
        val beamAlpha = lightBeam.coerceIn(0f, 1f)
        val beamHeight = size.height * (1.05f + 0.65f * beamAlpha)
        val topHalfSpread = size.width * (0.52f + 0.58f * beamAlpha)

        // Primary volumetric light cone
        val mainCone = Path().apply {
            moveTo(size.width * 0.12f, seamY + 12f)
            lineTo(size.width * 0.88f, seamY + 12f)
            lineTo(cx + topHalfSpread, seamY - beamHeight)
            lineTo(cx - topHalfSpread, seamY - beamHeight)
            close()
        }
        drawPath(
            path = mainCone,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    lightLeakSpec.secondaryColor.copy(alpha = 0.24f * beamAlpha),
                    lightLeakSpec.primaryColor.copy(alpha = 0.58f * beamAlpha),
                    lightLeakSpec.coreColor.copy(alpha = 0.92f * beamAlpha)
                ),
                startY = seamY - beamHeight,
                endY = seamY + 20f
            )
        )

        // 5 shimmering diagonal god-ray shafts fanning out of the torn seam
        for (i in -2..2) {
            val sway = sin((rayPhase * 2f * PI + i * 1.1).toFloat()) * size.width * 0.06f
            val baseX = cx + i * size.width * 0.13f
            val topX = cx + i * size.width * 0.36f + sway
            val shaftHalfBase = size.width * 0.032f
            val shaftHalfTop = size.width * 0.095f
            val shaftPath = Path().apply {
                moveTo(baseX - shaftHalfBase, seamY + 6f)
                lineTo(baseX + shaftHalfBase, seamY + 6f)
                lineTo(topX + shaftHalfTop, seamY - beamHeight * 0.92f)
                lineTo(topX - shaftHalfTop, seamY - beamHeight * 0.92f)
                close()
            }
            drawPath(
                path = shaftPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        lightLeakSpec.coreColor.copy(alpha = 0.34f * beamAlpha),
                        lightLeakSpec.coreColor.copy(alpha = 0.72f * beamAlpha)
                    ),
                    startY = seamY - beamHeight * 0.92f,
                    endY = seamY + 8f
                )
            )
        }

        // Intense elliptical bloom sitting right on the torn foil seam
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    lightLeakSpec.coreColor.copy(alpha = 0.95f * beamAlpha),
                    lightLeakSpec.primaryColor.copy(alpha = 0.70f * beamAlpha),
                    Color.Transparent
                ),
                center = Offset(cx, seamY),
                radius = size.width * 0.72f
            ),
            topLeft = Offset(-size.width * 0.22f, seamY - size.height * 0.16f),
            size = Size(size.width * 1.44f, size.height * 0.32f)
        )
    }
}

/**
 * Extracted 3D fanned stack of gothic HexDeck card backs gliding upward out of the torn booster pack.
 * Each card fans out with staggered elevation, 3D Y/X tilt, and rarity rim glow.
 */
@Composable
fun ExtractedCardFan3D(
    cardCount: Int,
    extractProgress: Float,
    lightLeakSpec: RarityLightLeakSpec,
    density: Float,
    modifier: Modifier = Modifier
) {
    if (extractProgress <= 0.01f) return
    val visibleCards = cardCount.coerceIn(3, 6)
    val mid = (visibleCards - 1) / 2f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        for (index in 0 until visibleCards) {
            val offsetFromMid = index - mid
            val stagger = ((extractProgress * 1.25f) - (index * 0.055f)).coerceIn(0f, 1f)
            val risePx = -stagger * 250f - (visibleCards - index) * 4f
            val fanX = offsetFromMid * 26f * stagger
            val fanRotZ = offsetFromMid * 8.5f * stagger
            val fanRotY = offsetFromMid * -7f * stagger
            val fanRotX = 18f * (1f - stagger)
            val cardScale = 0.72f + 0.28f * stagger
            val isHeroTopCard = index == visibleCards - 1

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.74f)
                    .fillMaxHeight(0.72f)
                    .graphicsLayer {
                        translationX = fanX
                        translationY = risePx
                        rotationX = fanRotX
                        rotationY = fanRotY
                        rotationZ = fanRotZ
                        scaleX = cardScale
                        scaleY = cardScale
                        alpha = (stagger * 1.6f).coerceIn(0f, 1f)
                        cameraDistance = 14f * density
                    }
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1D1316), Color(0xFF0E090B), Color(0xFF190E12))
                        )
                    )
                    .border(
                        width = if (isHeroTopCard) 2.dp else 1.2.dp,
                        color = if (isHeroTopCard) lightLeakSpec.primaryColor else TarnishedGold.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                HexDeckCardBackArtwork(accentColor = lightLeakSpec.primaryColor)
            }
        }
    }
}

/**
 * Shared ornate gothic HexDeck card-back graphic used in both the 3D extraction fan and FlippableCard.
 */
@Composable
fun HexDeckCardBackArtwork(
    accentColor: Color = CrimsonPrimary,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(if (isCompact) 7.dp else 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val r = size.minDimension * 0.30f

            // Inner double gothic border
            drawRoundRect(
                color = accentColor.copy(alpha = 0.42f),
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(width = 1.2.dp.toPx())
            )
            // Radial summoning circle + hex diamond
            drawCircle(
                color = accentColor.copy(alpha = 0.30f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = TarnishedGold.copy(alpha = 0.24f),
                radius = r * 1.26f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )
            val diamond = Path().apply {
                moveTo(cx, cy - r * 1.48f)
                lineTo(cx + r * 0.95f, cy)
                lineTo(cx, cy + r * 1.48f)
                lineTo(cx - r * 0.95f, cy)
                close()
            }
            drawPath(
                path = diamond,
                color = accentColor.copy(alpha = 0.26f),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "HEX",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = CinzelFontFamily,
                    fontSize = if (isCompact) 11.sp else 18.sp,
                    letterSpacing = if (isCompact) 2.5.sp else 4.sp,
                    fontWeight = FontWeight.Bold,
                    color = BoneWhite
                )
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = "DECK",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = CinzelFontFamily,
                    fontSize = if (isCompact) 8.5.sp else 13.sp,
                    letterSpacing = if (isCompact) 2.5.sp else 4.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            )
        }
    }
}

/**
 * Top jagged foil crimp strip that curls and peels in 3D during interactive tear drag,
 * then detaches and tumbles away in 3 axes once torn free.
 */
@Composable
fun TornTopStrip3D(
    @DrawableRes artResId: Int,
    tearProgress: Float,
    stripSlice: Float,
    tiltXDeg: Float,
    tiltYDeg: Float,
    foilSweep: Float,
    seamColor: Color,
    isFreePack: Boolean,
    density: Float,
    stripShape: Shape,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.92f, 0.14f)
                val peel = tearProgress.coerceIn(0f, 1f)
                val s = stripSlice.coerceIn(0f, 1f)
                // Progressive 3D peel curl while dragging + 3-axis tumble launch when detached
                translationX = peel * 26f + s * size.width * 0.56f
                translationY = -peel * 24f - s * size.height * 0.44f
                rotationZ = peel * 11f + s * 42f
                rotationX = peel * 28f + s * 98f
                rotationY = -peel * 18f - s * 48f
                scaleX = 1f - s * 0.18f
                scaleY = 1f - s * 0.18f
                alpha = (1f - s * 1.18f).coerceIn(0f, 1f)
                cameraDistance = 13f * density
            }
            .clip(stripShape)
    ) {
        FastDrawableImage(
            resId = artResId,
            contentDescription = null,
            maxWidthPx = 720,
            preferRgb565 = false,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        FoilLightingOverlay3D(
            tiltXDeg = tiltXDeg + tearProgress * 18f,
            tiltYDeg = tiltYDeg - tearProgress * 14f,
            foilSweep = foilSweep,
            seamColor = seamColor,
            isFreePack = isFreePack,
            showTopCrimp = true,
            modifier = Modifier.fillMaxSize()
        )
    }
}

internal class JaggedPackStripShape(private val tearFraction: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val baseY = size.height * tearFraction
        val teeth = 16
        val step = size.width / teeth
        val amp = size.height * 0.015f
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, baseY)
            for (i in teeth downTo 0) {
                val x = i * step
                val dy = if (i % 2 == 0) amp else -amp
                lineTo(x, baseY + dy)
            }
            close()
        }
        return Outline.Generic(path)
    }
}

internal class JaggedPackBodyShape(private val tearFraction: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val baseY = size.height * tearFraction
        val teeth = 16
        val step = size.width / teeth
        val amp = size.height * 0.015f
        val path = Path().apply {
            moveTo(0f, baseY + amp)
            for (i in 0..teeth) {
                val x = i * step
                val dy = if (i % 2 == 0) amp else -amp
                lineTo(x, baseY + dy)
            }
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}
