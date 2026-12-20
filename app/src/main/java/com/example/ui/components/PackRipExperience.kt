package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwipeRight
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HexDeckAudioManager
import com.example.config.PackOpeningConfig
import com.example.config.getRarityLightLeakSpec
import com.example.model.PackTier
import com.example.model.Rarity
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.Obsidian
import com.example.ui.theme.RarityLegendaryGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class RipSequenceStage {
    READY,
    RIP_AND_SPLIT,
    LIGHT_LEAK,
    EXTRACTING
}

/**
 * Interactive 4-stage 3D booster pack opening sequence:
 * 1. Ready — 3D perspective tilt, foil sweep, glowing tear seam
 * 2. Rip & Split — drag across top crimp (or tap button) to slice the jagged foil strip off
 * 3. Rarity Light Leak — volumetric beam tinted by the pack's highest pulled rarity + camera shake
 * 4. Card Extraction — gothic card stack glides up out of the opening into the 3D flip reveal
 */
@Composable
fun InteractivePackRipView(
    tier: PackTier,
    isFreePack: Boolean,
    highestRarity: Rarity,
    onRipFinished: () -> Unit,
    modifier: Modifier = Modifier,
    customTitle: String? = null
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val lightLeakSpec = remember(highestRarity) { getRarityLightLeakSpec(highestRarity) }

    var stage by remember { mutableStateOf(RipSequenceStage.READY) }
    var tearProgress by remember { mutableFloatStateOf(0f) }
    var lastHapticTick by remember { mutableIntStateOf(0) }
    var packSize by remember { mutableStateOf(IntSize.Zero) }

    // Idle 3D tilt angles driven by pointer/touch drag on the pack body
    val tiltX = remember { Animatable(0f) }
    val tiltY = remember { Animatable(0f) }

    // Stage animation drivers (GPU-composited via graphicsLayer)
    val stripSlice = remember { Animatable(0f) }
    val splitOpen = remember { Animatable(0f) }
    val lightBeam = remember { Animatable(0f) }
    val cardExtract = remember { Animatable(0f) }
    val shakePhase = remember { Animatable(0f) }
    val cameraZoom = remember { Animatable(1f) }
    var burstSeed by remember { mutableIntStateOf(0) }

    val inf = rememberInfiniteTransition(label = "pack_idle")
    val floatY by inf.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatY"
    )
    val seamPulse by inf.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(820), RepeatMode.Reverse),
        label = "seamPulse"
    )
    val foilSweep by inf.animateFloat(
        initialValue = -0.9f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(tween(PackOpeningConfig.SPECULAR_SWEEP_MS, easing = LinearEasing), RepeatMode.Restart),
        label = "foilSweep"
    )

    val triggerRipSequence: () -> Unit = {
        if (stage == RipSequenceStage.READY) {
            stage = RipSequenceStage.RIP_AND_SPLIT
            tearProgress = 1f
            burstSeed++
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    LaunchedEffect(stage) {
        when (stage) {
            RipSequenceStage.RIP_AND_SPLIT -> {
                HexDeckAudioManager.playPackRip()
                // Reset tilt cleanly so split looks cinematic
                launch { tiltX.animateTo(0f, tween(200)) }
                launch { tiltY.animateTo(0f, tween(200)) }
                launch {
                    stripSlice.animateTo(
                        1f,
                        tween(PackOpeningConfig.RIP_SLICE_DURATION_MS, easing = FastOutLinearInEasing)
                    )
                }
                splitOpen.animateTo(
                    1f,
                    tween(PackOpeningConfig.RIP_SLICE_DURATION_MS, easing = FastOutSlowInEasing)
                )
                stage = RipSequenceStage.LIGHT_LEAK
            }
            RipSequenceStage.LIGHT_LEAK -> {
                HexDeckAudioManager.playLightLeak(highestRarity)
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                launch {
                    lightBeam.animateTo(
                        1f,
                        tween(PackOpeningConfig.LIGHT_LEAK_SURGE_MS, easing = LinearOutSlowInEasing)
                    )
                }
                if (lightLeakSpec.shouldShake) {
                    launch {
                        cameraZoom.animateTo(1.07f, tween(220, easing = FastOutSlowInEasing))
                        cameraZoom.animateTo(1.0f, tween(340, easing = FastOutSlowInEasing))
                    }
                    launch {
                        shakePhase.snapTo(0f)
                        shakePhase.animateTo(
                            1f,
                            tween(PackOpeningConfig.SHAKE_DURATION_MS, easing = LinearEasing)
                        )
                    }
                }
                delay(PackOpeningConfig.LIGHT_LEAK_SURGE_MS.toLong())
                stage = RipSequenceStage.EXTRACTING
            }
            RipSequenceStage.EXTRACTING -> {
                cardExtract.animateTo(
                    1f,
                    tween(PackOpeningConfig.CARD_EXTRACT_MS, easing = FastOutSlowInEasing)
                )
                delay(120)
                onRipFinished()
            }
            RipSequenceStage.READY -> Unit
        }
    }

    val shakeOffsetX = if (lightLeakSpec.shouldShake && shakePhase.value > 0f && shakePhase.value < 1f) {
        val decay = 1f - shakePhase.value
        (sin(shakePhase.value * 42f) * 14f * decay)
    } else 0f
    val shakeOffsetY = if (lightLeakSpec.shouldShake && shakePhase.value > 0f && shakePhase.value < 1f) {
        val decay = 1f - shakePhase.value
        (cos(shakePhase.value * 36f) * 7f * decay)
    } else 0f

    val seamColor = when {
        isFreePack -> RarityLegendaryGold
        tier == PackTier.BLOOD_MOON -> CrimsonPrimary
        else -> Color(0xFFE4E4E7)
    }

    val titleText = when {
        customTitle != null -> customTitle
        isFreePack -> "FREE STANDARD CRYPT"
        else -> tier.title.uppercase()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        if (lightBeam.value > 0.05f) {
                            lightLeakSpec.primaryColor.copy(alpha = 0.24f * lightBeam.value)
                        } else {
                            CrimsonPrimary.copy(alpha = 0.16f)
                        },
                        Color(0xFF14090B),
                        Obsidian
                    )
                )
            )
            .graphicsLayer {
                scaleX = cameraZoom.value
                scaleY = cameraZoom.value
                translationX = shakeOffsetX
                translationY = shakeOffsetY
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = CinzelFontFamily,
                    letterSpacing = 2.sp,
                    color = if (isFreePack) RarityLegendaryGold else BoneWhite
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when (stage) {
                    RipSequenceStage.READY -> "Swipe across the top crimp to rip"
                    RipSequenceStage.RIP_AND_SPLIT -> "Tearing seal..."
                    RipSequenceStage.LIGHT_LEAK -> when (highestRarity) {
                        Rarity.LEGENDARY -> "LEGENDARY PRESENCE DETECTED"
                        Rarity.ULTRA_RARE -> "ULTRA RARE SURGE"
                        Rarity.RARE -> "RARE AURA EMERGING"
                        else -> "Revealing 5 cards..."
                    }
                    RipSequenceStage.EXTRACTING -> "Drawing cards..."
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (stage == RipSequenceStage.LIGHT_LEAK) lightLeakSpec.primaryColor else AshGray,
                    fontWeight = if (stage == RipSequenceStage.LIGHT_LEAK && highestRarity.rank >= Rarity.RARE.rank) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Normal
                    },
                    letterSpacing = if (stage == RipSequenceStage.LIGHT_LEAK) 1.sp else 0.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(22.dp))

            // 3D Pack Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.74f)
                    .aspectRatio(PackOpeningConfig.PACK_ASPECT_RATIO)
                    .onSizeChanged { packSize = it }
                    .graphicsLayer {
                        val idleY = if (stage == RipSequenceStage.READY) floatY else 0f
                        translationY = idleY + (splitOpen.value * 24f)
                        rotationX = tiltX.value
                        rotationY = tiltY.value
                        cameraDistance = 15f * density
                    },
                contentAlignment = Alignment.Center
            ) {
                // Stage 3: Volumetric rarity-tinted light leak shooting upward from the torn opening
                if (lightBeam.value > 0.01f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val seamY = size.height * PackOpeningConfig.TEAR_LINE_FRACTION
                        val beamAlpha = lightBeam.value.coerceIn(0f, 1f)
                        val beamHeight = size.height * (0.95f + 0.5f * beamAlpha)
                        val topHalfSpread = size.width * (0.48f + 0.45f * beamAlpha)

                        val beamPath = Path().apply {
                            moveTo(size.width * 0.14f, seamY + 12f)
                            lineTo(size.width * 0.86f, seamY + 12f)
                            lineTo(size.width / 2f + topHalfSpread, seamY - beamHeight)
                            lineTo(size.width / 2f - topHalfSpread, seamY - beamHeight)
                            close()
                        }
                        drawPath(
                            path = beamPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    lightLeakSpec.secondaryColor.copy(alpha = 0.25f * beamAlpha),
                                    lightLeakSpec.primaryColor.copy(alpha = 0.58f * beamAlpha),
                                    lightLeakSpec.coreColor.copy(alpha = 0.90f * beamAlpha)
                                ),
                                startY = seamY - beamHeight,
                                endY = seamY + 18f
                            )
                        )
                        // Bright inner core bloom right at the tear seam
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    lightLeakSpec.coreColor.copy(alpha = 0.92f * beamAlpha),
                                    lightLeakSpec.primaryColor.copy(alpha = 0.65f * beamAlpha),
                                    Color.Transparent
                                ),
                                center = Offset(size.width / 2f, seamY),
                                radius = size.width * 0.65f
                            ),
                            topLeft = Offset(size.width * -0.15f, seamY - size.height * 0.14f),
                            size = Size(size.width * 1.3f, size.height * 0.28f)
                        )
                    }
                }

                // Stage 4: Extracted 5-card gothic stack gliding upward out of the torn pack
                if (cardExtract.value > 0.01f) {
                    val risePx = -cardExtract.value * 260f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .aspectRatio(0.71f)
                            .graphicsLayer {
                                translationY = risePx
                                scaleX = 0.82f + 0.18f * cardExtract.value
                                scaleY = 0.82f + 0.18f * cardExtract.value
                                alpha = (cardExtract.value * 1.4f).coerceIn(0f, 1f)
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF15151B))
                            .border(2.dp, lightLeakSpec.primaryColor, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "HEX",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = CinzelFontFamily,
                                    color = BoneWhite,
                                    letterSpacing = 4.sp
                                )
                            )
                            Text(
                                "DECK",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = CinzelFontFamily,
                                    color = lightLeakSpec.primaryColor,
                                    letterSpacing = 4.sp
                                )
                            )
                        }
                    }
                }

                // Lower pack body (clipped along the jagged tear seam when ripped)
                val bodyShape = remember { JaggedPackBodyShape(PackOpeningConfig.TEAR_LINE_FRACTION) }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // Subtle 3D spread/tilt as pack splits open
                            val s = splitOpen.value
                            rotationX = -10f * s
                            scaleX = 1f + 0.04f * s
                            alpha = (1f - cardExtract.value * 0.45f).coerceIn(0.35f, 1f)
                        }
                        .clip(if (stage == RipSequenceStage.READY && tearProgress == 0f) RoundedCornerShape(16.dp) else bodyShape)
                        .pointerInput(stage) {
                            if (stage == RipSequenceStage.READY) {
                                detectDragGestures(
                                    onDragEnd = {
                                        scope.launch { tiltX.animateTo(0f, tween(280)) }
                                        scope.launch { tiltY.animateTo(0f, tween(280)) }
                                    },
                                    onDragCancel = {
                                        scope.launch { tiltX.animateTo(0f, tween(280)) }
                                        scope.launch { tiltY.animateTo(0f, tween(280)) }
                                    }
                                ) { change, _ ->
                                    if (packSize.width > 0 && packSize.height > 0) {
                                        val isInTearZone = change.position.y <= packSize.height * 0.28f
                                        if (!isInTearZone) {
                                            val nx = (change.position.x / packSize.width - 0.5f).coerceIn(-0.5f, 0.5f)
                                            val ny = (change.position.y / packSize.height - 0.5f).coerceIn(-0.5f, 0.5f)
                                            scope.launch {
                                                tiltY.snapTo(nx * PackOpeningConfig.MAX_TILT_DEGREES * 2f)
                                                tiltX.snapTo(-ny * PackOpeningConfig.MAX_TILT_DEGREES * 2f)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    Image(
                        painter = painterResource(id = tier.artResId ?: PackOpeningConfig.PACK_TEXTURE_RES_ID),
                        contentDescription = "HexDeck Booster Pack",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Specular diagonal foil sweep
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sx = size.width * foilSweep
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.08f),
                                    (if (isFreePack) RarityLegendaryGold else Color.White).copy(alpha = 0.20f),
                                    Color.Transparent
                                ),
                                start = Offset(sx, 0f),
                                end = Offset(sx + size.width * 0.45f, size.height)
                            )
                        )
                    }
                    // Subtle rim glow framing the pack tier
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(
                                width = if (isFreePack || tier == PackTier.BLOOD_MOON) 1.5.dp else 1.dp,
                                color = seamColor.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(16.dp)
                            )
                    )
                }

                // Sliced top crimp strip (tears jaggedly off and tumbles upward/right in 3D)
                val stripShape = remember { JaggedPackStripShape(PackOpeningConfig.TEAR_LINE_FRACTION) }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = stripSlice.value
                            val dragLift = tearProgress * 18f
                            translationX = s * size.width * 0.42f + tearProgress * 22f
                            translationY = -s * size.height * 0.34f - dragLift
                            rotationZ = s * 28f + tearProgress * 4f
                            rotationX = s * 24f
                            alpha = (1f - s * 1.15f).coerceIn(0f, 1f)
                        }
                        .clip(stripShape)
                ) {
                    Image(
                        painter = painterResource(id = PackOpeningConfig.PACK_TEXTURE_RES_ID),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Stage 1: Interactive glowing tear seam across the top crimp
                if (stage == RipSequenceStage.READY) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(78.dp)
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (tearProgress >= PackOpeningConfig.TEAR_COMPLETE_THRESHOLD) {
                                            triggerRipSequence()
                                        } else {
                                            tearProgress = 0f
                                            lastHapticTick = 0
                                        }
                                    },
                                    onDragCancel = {
                                        tearProgress = 0f
                                        lastHapticTick = 0
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        val width = packSize.width.coerceAtLeast(1)
                                        val next = (tearProgress + kotlin.math.abs(dragAmount) / width.toFloat()).coerceIn(0f, 1f)
                                        tearProgress = next
                                        val tick = (next * 6).toInt()
                                        if (tick > lastHapticTick) {
                                            lastHapticTick = tick
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            HexDeckAudioManager.playTearTick(next)
                                        }
                                        if (next >= PackOpeningConfig.TEAR_COMPLETE_THRESHOLD) {
                                            triggerRipSequence()
                                        }
                                    }
                                )
                            }
                            .clickable(onClick = triggerRipSequence)
                            .testTag("tear_pack_surface")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val y = size.height * 0.62f
                            // Background dashed/glowing seam guide
                            drawLine(
                                color = seamColor.copy(alpha = 0.4f + 0.5f * seamPulse),
                                start = Offset(6f, y),
                                end = Offset(size.width - 6f, y),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            // Active rip glow advancing left -> right
                            if (tearProgress > 0.01f) {
                                val endX = (size.width * tearProgress).coerceIn(6f, size.width)
                                drawLine(
                                    color = Color.White,
                                    start = Offset(0f, y),
                                    end = Offset(endX, y),
                                    strokeWidth = 4.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawCircle(
                                    color = lightLeakSpec.primaryColor,
                                    radius = 12.dp.toPx(),
                                    center = Offset(endX, y)
                                )
                            }
                        }

                        // Subtle swipe-to-rip pill badge floating over the seam
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset { IntOffset((tearProgress * 80f).roundToInt(), 4) }
                                .clip(RoundedCornerShape(16.dp))
                                .background(Obsidian.copy(alpha = 0.85f))
                                .border(1.dp, seamColor.copy(alpha = seamPulse), RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwipeRight,
                                contentDescription = null,
                                tint = seamColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (tearProgress > 0.05f) "${(tearProgress * 100).roundToInt()}%" else "DRAG TO RIP",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    color = BoneWhite,
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                    }
                }

                // Stage 2: Ember & crimson particles bursting out of the torn seam
                if (burstSeed > 0) {
                    RipEmberBurst(
                        triggerKey = burstSeed,
                        primaryColor = lightLeakSpec.primaryColor,
                        secondaryColor = CrimsonPrimary,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Accessible tap fallback button
            if (stage == RipSequenceStage.READY) {
                Button(
                    onClick = triggerRipSequence,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFreePack) RarityLegendaryGold else CrimsonPrimary,
                        contentColor = if (isFreePack) Obsidian else BoneWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .height(50.dp)
                        .testTag("tap_rip_button")
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    FitButtonText(
                        text = "TAP TO RIP OPEN",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (isFreePack) Obsidian else BoneWhite
                        )
                    )
                }
            }
        }
    }
}

private class JaggedPackStripShape(private val tearFraction: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val baseY = size.height * tearFraction
        val teeth = 14
        val step = size.width / teeth
        val amp = size.height * 0.014f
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

private class JaggedPackBodyShape(private val tearFraction: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val baseY = size.height * tearFraction
        val teeth = 14
        val step = size.width / teeth
        val amp = size.height * 0.014f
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

private data class RipEmber(
    val xFrac: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val usePrimary: Boolean
)

@Composable
private fun RipEmberBurst(
    triggerKey: Int,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = remember(triggerKey) { Animatable(0f) }
    val embers = remember(triggerKey) {
        val rng = Random(triggerKey * 31 + 7)
        List(30) {
            RipEmber(
                xFrac = 0.08f + rng.nextFloat() * 0.84f,
                vx = (rng.nextFloat() - 0.5f) * 260f,
                vy = -(120f + rng.nextFloat() * 340f),
                radius = 2.5f + rng.nextFloat() * 5f,
                usePrimary = rng.nextBoolean()
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900, easing = LinearOutSlowInEasing))
    }

    Canvas(modifier = modifier) {
        val t = progress.value
        if (t <= 0f || t >= 1f) return@Canvas
        val seamY = size.height * PackOpeningConfig.TEAR_LINE_FRACTION
        val alpha = (1f - t).coerceIn(0f, 1f)
        embers.forEach { e ->
            val px = size.width * e.xFrac + e.vx * t
            val py = seamY + e.vy * t + 180f * t * t
            drawCircle(
                color = (if (e.usePrimary) primaryColor else secondaryColor).copy(alpha = alpha),
                radius = e.radius * (1f - t * 0.45f),
                center = Offset(px, py)
            )
        }
    }
}
