package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.SwipeRight
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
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
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorderStrong
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.Obsidian
import com.example.ui.theme.RarityLegendaryGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class RipSequenceStage {
    ARRIVAL,
    READY,
    RIP_AND_SPLIT,
    LIGHT_LEAK,
    EXTRACTING
}

/**
 * Interactive 5-stage true-3D booster pack opening experience:
 * 0. Arrival — 3D heroic spin-in over a perspective-projected occult summoning altar
 * 1. Ready — 360° interactive 3D orbit/tilt inspection (front foil + crimped metallic back + 3D side spines)
 *            plus live 3D peeling top crimp tear seam
 * 2. Rip & Split — jagged top foil strip tumbles off in 3 axes as pack cavity flares open
 * 3. Rarity Light Leak — volumetric 3D god-rays, floor shockwave, and rarity camera zoom/shake
 * 4. 3D Card Extraction — fanned stack of gothic HexDeck card backs erupts from the torn pouch
 */
@Composable
fun InteractivePackRipView(
    tier: PackTier,
    isFreePack: Boolean,
    highestRarity: Rarity,
    onRipFinished: () -> Unit,
    modifier: Modifier = Modifier,
    customTitle: String? = null,
    cardCount: Int = tier.cardCount
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val lightLeakSpec = remember(highestRarity) { getRarityLightLeakSpec(highestRarity) }
    val packArtRes = tier.artResId ?: PackOpeningConfig.PACK_TEXTURE_RES_ID

    var stage by remember { mutableStateOf(RipSequenceStage.ARRIVAL) }
    var tearProgress by remember { mutableFloatStateOf(0f) }
    var lastHapticTick by remember { mutableIntStateOf(0) }
    var packSize by remember { mutableStateOf(IntSize.Zero) }
    var isInspectingBack by remember { mutableStateOf(false) }

    // 3D orientation & entrance animatables
    val rotX = remember { Animatable(24f) }
    val rotY = remember { Animatable(-220f) }
    val packScale = remember { Animatable(0.56f) }
    val packEntryY = remember { Animatable(-120f) }

    // Rip choreography animatables (GPU-composited via graphicsLayer)
    val stripSlice = remember { Animatable(0f) }
    val splitOpen = remember { Animatable(0f) }
    val lightBeam = remember { Animatable(0f) }
    val shockwave = remember { Animatable(0f) }
    val cardExtract = remember { Animatable(0f) }
    val shakePhase = remember { Animatable(0f) }
    val cameraZoom = remember { Animatable(1f) }
    var burstSeed by remember { mutableIntStateOf(0) }

    val inf = rememberInfiniteTransition(label = "pack_3d_idle")
    val floatY by inf.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatY"
    )
    val idleBreathRotY by inf.animateFloat(
        initialValue = -3.8f,
        targetValue = 3.8f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "idleBreathRotY"
    )
    val sigilRotation by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Restart),
        label = "sigilRotation"
    )
    val seamPulse by inf.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "seamPulse"
    )
    val foilSweep by inf.animateFloat(
        initialValue = -0.9f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            tween(PackOpeningConfig.SPECULAR_SWEEP_MS, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "foilSweep"
    )
    val ambientDrift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "ambientDrift"
    )

    val triggerRipSequence: () -> Unit = {
        if (stage == RipSequenceStage.READY) {
            stage = RipSequenceStage.RIP_AND_SPLIT
            tearProgress = 1f
            isInspectingBack = false
            burstSeed++
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val flipPack3D: () -> Unit = {
        if (stage == RipSequenceStage.READY) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val nextBack = !isInspectingBack
            isInspectingBack = nextBack
            scope.launch {
                launch {
                    rotX.animateTo(
                        0f,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
                    )
                }
                rotY.animateTo(
                    targetValue = if (nextBack) 180f else 0f,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }

    LaunchedEffect(stage) {
        when (stage) {
            RipSequenceStage.ARRIVAL -> {
                launch {
                    rotY.animateTo(
                        0f,
                        spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessLow)
                    )
                }
                launch {
                    rotX.animateTo(
                        0f,
                        spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow)
                    )
                }
                launch {
                    packScale.animateTo(
                        1f,
                        spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                    )
                }
                packEntryY.animateTo(
                    0f,
                    tween(PackOpeningConfig.ARRIVAL_SPIN_DURATION_MS, easing = FastOutSlowInEasing)
                )
                stage = RipSequenceStage.READY
            }

            RipSequenceStage.RIP_AND_SPLIT -> {
                // If user tapped rip while admiring the back face, spin cleanly to front first
                if (abs(normalizeAngleDeg(rotY.value)) > 25f) {
                    launch { rotX.animateTo(0f, tween(220, easing = FastOutSlowInEasing)) }
                    rotY.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
                } else {
                    launch { rotX.animateTo(0f, tween(180)) }
                    launch { rotY.animateTo(0f, tween(180)) }
                }

                HexDeckAudioManager.playPackRip()
                launch {
                    shockwave.snapTo(0f)
                    shockwave.animateTo(1f, tween(760, easing = LinearOutSlowInEasing))
                }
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
                launch {
                    shockwave.snapTo(0f)
                    shockwave.animateTo(1f, tween(820, easing = LinearOutSlowInEasing))
                }
                if (lightLeakSpec.shouldShake) {
                    launch {
                        cameraZoom.animateTo(1.08f, tween(220, easing = FastOutSlowInEasing))
                        cameraZoom.animateTo(1.0f, tween(380, easing = FastOutSlowInEasing))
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
                delay(140)
                onRipFinished()
            }

            RipSequenceStage.READY -> Unit
        }
    }

    val shakeOffsetX = if (lightLeakSpec.shouldShake && shakePhase.value > 0f && shakePhase.value < 1f) {
        val decay = 1f - shakePhase.value
        sin(shakePhase.value * 44f) * 15f * decay
    } else 0f
    val shakeOffsetY = if (lightLeakSpec.shouldShake && shakePhase.value > 0f && shakePhase.value < 1f) {
        val decay = 1f - shakePhase.value
        cos(shakePhase.value * 38f) * 8f * decay
    } else 0f

    val seamColor = when {
        isFreePack -> RarityLegendaryGold
        tier == PackTier.BLOOD_MOON -> CrimsonPrimary
        else -> tier.accentColor
    }

    val titleText = when {
        customTitle != null -> customTitle
        isFreePack -> "FREE STANDARD CRYPT"
        else -> tier.title.uppercase()
    }

    val effectiveRotY = rotY.value + if (stage == RipSequenceStage.READY) idleBreathRotY else 0f
    val normalizedY = normalizeAngleDeg(effectiveRotY)
    val showingBack = abs(normalizedY) > 90f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        if (lightBeam.value > 0.05f) {
                            lightLeakSpec.primaryColor.copy(alpha = 0.28f * lightBeam.value)
                        } else {
                            seamColor.copy(alpha = 0.16f)
                        },
                        Color(0xFF14090B),
                        HexBackground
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
        // Ambient floating 3D crypt motes rising through the chamber
        AmbientCryptMotes(
            driftPhase = ambientDrift,
            accentColor = if (lightBeam.value > 0.1f) lightLeakSpec.primaryColor else seamColor,
            intensity = 0.45f + lightBeam.value * 0.55f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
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
                    RipSequenceStage.ARRIVAL -> "Summoning sealed booster..."
                    RipSequenceStage.READY -> if (showingBack) {
                        "Drag to spin 360° · Flip to front to rip"
                    } else {
                        "Swipe top crimp to rip · Drag pack to rotate in 3D"
                    }
                    RipSequenceStage.RIP_AND_SPLIT -> "Tearing foil seal..."
                    RipSequenceStage.LIGHT_LEAK -> when (highestRarity) {
                        Rarity.CURSED -> "CURSED ANOMALY DETECTED — 1 IN 3,000"
                        Rarity.LEGENDARY -> "LEGENDARY PRESENCE DETECTED"
                        Rarity.ULTRA_RARE -> "ULTRA RARE SURGE"
                        Rarity.RARE -> "RARE AURA EMERGING"
                        else -> "Unsealing $cardCount cards..."
                    }
                    RipSequenceStage.EXTRACTING -> "Drawing $cardCount cards..."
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

            Spacer(modifier = Modifier.height(14.dp))

            // Full 3D Stage (Floor Altar + Volumetric Beam + 3D Booster Pack + Card Fan)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentAlignment = Alignment.Center
            ) {
                // Perspective 3D occult summoning altar & cast ground shadow beneath the pack
                SummoningAltarFloor3D(
                    sigilRotationDeg = sigilRotation,
                    floatFraction = floatY / 8f,
                    tiltYDeg = normalizedY.coerceIn(-35f, 35f),
                    lightBeam = lightBeam.value,
                    shockwave = shockwave.value,
                    accentColor = seamColor,
                    lightLeakSpec = lightLeakSpec,
                    density = density,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 38.dp)
                        .size(290.dp)
                )

                // Main 3D Pack Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .aspectRatio(PackOpeningConfig.PACK_ASPECT_RATIO)
                        .onSizeChanged { packSize = it }
                        .graphicsLayer {
                            val idleY = if (stage == RipSequenceStage.READY) floatY else 0f
                            val extractDrop = cardExtract.value * 95f
                            translationY = packEntryY.value + idleY + (splitOpen.value * 22f) + extractDrop
                            scaleX = packScale.value * (1f - cardExtract.value * 0.08f)
                            scaleY = packScale.value * (1f - cardExtract.value * 0.08f)
                            rotationX = rotX.value + (cardExtract.value * -14f)
                            rotationY = effectiveRotY
                            cameraDistance = 13.5f * density
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Volumetric 3D rarity god-rays shooting upward out of the torn seam
                    VolumetricLightLeak3D(
                        lightBeam = lightBeam.value,
                        rayPhase = ambientDrift,
                        lightLeakSpec = lightLeakSpec,
                        modifier = Modifier.fillMaxSize()
                    )

                    // 3D Fanned gothic card stack erupting out of the open pack mouth
                    ExtractedCardFan3D(
                        cardCount = cardCount,
                        extractProgress = cardExtract.value,
                        lightLeakSpec = lightLeakSpec,
                        density = density,
                        modifier = Modifier.fillMaxSize()
                    )

                    // 3D Metallic Side Thickness Spines (react dynamically to Y-axis angle)
                    PackDepthEdges3D(
                        normalizedRotY = normalizedY,
                        accentColor = seamColor,
                        alphaFactor = (1f - cardExtract.value * 0.7f).coerceIn(0f, 1f),
                        modifier = Modifier.fillMaxSize()
                    )

                    // Pack Body: switches smoothly between Front Foil Face and Crimped Metallic Back Face at ±90°
                    val bodyShape = remember { JaggedPackBodyShape(PackOpeningConfig.TEAR_LINE_FRACTION) }
                    val isTornOrPeeling = stage != RipSequenceStage.READY || tearProgress > 0.01f

                    if (showingBack && stage == RipSequenceStage.READY) {
                        BoosterPackBackFace3D(
                            tier = tier,
                            cardCount = cardCount,
                            isFreePack = isFreePack,
                            tiltXDeg = rotX.value,
                            tiltYDeg = normalizedY,
                            foilSweep = foilSweep,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationY = 180f }
                                .pointerInput(stage) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            val snapped = snapTargetAngleY(rotY.value)
                                            isInspectingBack = abs(normalizeAngleDeg(snapped)) > 90f
                                            scope.launch {
                                                launch {
                                                    rotX.animateTo(
                                                        0f,
                                                        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)
                                                    )
                                                }
                                                rotY.animateTo(
                                                    snapped,
                                                    spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)
                                                )
                                            }
                                        },
                                        onDragCancel = {
                                            val snapped = snapTargetAngleY(rotY.value)
                                            isInspectingBack = abs(normalizeAngleDeg(snapped)) > 90f
                                            scope.launch {
                                                launch { rotX.animateTo(0f, tween(260)) }
                                                rotY.animateTo(snapped, tween(280))
                                            }
                                        }
                                    ) { change, dragAmount ->
                                        change.consume()
                                        scope.launch {
                                            rotY.snapTo(rotY.value + dragAmount.x * 0.48f)
                                            rotX.snapTo(
                                                (rotX.value - dragAmount.y * 0.22f)
                                                    .coerceIn(-PackOpeningConfig.MAX_TILT_DEGREES, PackOpeningConfig.MAX_TILT_DEGREES)
                                            )
                                        }
                                    }
                                }
                        )
                    } else {
                        // Open 3D foil cavity behind front lip
                        OpenPackCavity3D(
                            splitOpen = splitOpen.value,
                            lightBeam = lightBeam.value,
                            lightLeakSpec = lightLeakSpec,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Lower Front Foil Pack Body (clips along jagged tear seam when peeling/torn)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = splitOpen.value
                                    rotationX = -15f * s
                                    scaleX = 1f + 0.045f * s
                                    alpha = (1f - cardExtract.value * 0.58f).coerceIn(0.22f, 1f)
                                    cameraDistance = 13f * density
                                }
                                .clip(if (!isTornOrPeeling) RoundedCornerShape(16.dp) else bodyShape)
                                .pointerInput(stage) {
                                    if (stage == RipSequenceStage.READY) {
                                        detectDragGestures(
                                            onDragEnd = {
                                                val snapped = snapTargetAngleY(rotY.value)
                                                isInspectingBack = abs(normalizeAngleDeg(snapped)) > 90f
                                                scope.launch {
                                                    launch {
                                                        rotX.animateTo(
                                                            0f,
                                                            spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)
                                                        )
                                                    }
                                                    rotY.animateTo(
                                                        snapped,
                                                        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)
                                                    )
                                                }
                                            },
                                            onDragCancel = {
                                                val snapped = snapTargetAngleY(rotY.value)
                                                isInspectingBack = abs(normalizeAngleDeg(snapped)) > 90f
                                                scope.launch {
                                                    launch { rotX.animateTo(0f, tween(260)) }
                                                    rotY.animateTo(snapped, tween(280))
                                                }
                                            }
                                        ) { change, dragAmount ->
                                            if (packSize.height > 0 && change.position.y > packSize.height * 0.24f) {
                                                change.consume()
                                                scope.launch {
                                                    rotY.snapTo(rotY.value + dragAmount.x * 0.48f)
                                                    rotX.snapTo(
                                                        (rotX.value - dragAmount.y * 0.22f)
                                                            .coerceIn(-PackOpeningConfig.MAX_TILT_DEGREES, PackOpeningConfig.MAX_TILT_DEGREES)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                        ) {
                            FastDrawableImage(
                                resId = packArtRes,
                                contentDescription = "HexDeck 3D Booster Pack",
                                maxWidthPx = 720,
                                preferRgb565 = false,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            FoilLightingOverlay3D(
                                tiltXDeg = rotX.value,
                                tiltYDeg = normalizedY,
                                foilSweep = foilSweep,
                                seamColor = seamColor,
                                isFreePack = isFreePack,
                                showTopCrimp = !isTornOrPeeling,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(
                                        width = if (isFreePack || tier == PackTier.BLOOD_MOON) 1.5.dp else 1.dp,
                                        color = seamColor.copy(alpha = 0.50f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                            )
                        }

                        // Glowing rarity light slit peeking through as the user actively drags the tear strip
                        if (stage == RipSequenceStage.READY && tearProgress > 0.03f) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val seamY = size.height * PackOpeningConfig.TEAR_LINE_FRACTION
                                val slitEnd = size.width * tearProgress
                                drawLine(
                                    color = lightLeakSpec.primaryColor.copy(alpha = 0.85f),
                                    start = Offset(4f, seamY),
                                    end = Offset(slitEnd, seamY),
                                    strokeWidth = (5f + 7f * tearProgress).dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = lightLeakSpec.coreColor,
                                    start = Offset(4f, seamY),
                                    end = Offset(slitEnd, seamY),
                                    strokeWidth = (2.5f + 2.5f * tearProgress).dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Top jagged foil crimp strip that peels in 3D & tumbles away using the pack's actual art
                        val stripShape = remember { JaggedPackStripShape(PackOpeningConfig.TEAR_LINE_FRACTION) }
                        TornTopStrip3D(
                            artResId = packArtRes,
                            tearProgress = tearProgress,
                            stripSlice = stripSlice.value,
                            tiltXDeg = rotX.value,
                            tiltYDeg = normalizedY,
                            foilSweep = foilSweep,
                            seamColor = seamColor,
                            isFreePack = isFreePack,
                            density = density,
                            stripShape = stripShape,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Interactive glowing tear seam overlay across the top crimp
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
                                                val next = (tearProgress + abs(dragAmount) / width.toFloat()).coerceIn(0f, 1f)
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
                                    drawLine(
                                        color = seamColor.copy(alpha = 0.42f + 0.52f * seamPulse),
                                        start = Offset(6f, y),
                                        end = Offset(size.width - 6f, y),
                                        strokeWidth = 3.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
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
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    Color.White,
                                                    lightLeakSpec.primaryColor,
                                                    Color.Transparent
                                                ),
                                                center = Offset(endX, y),
                                                radius = 18.dp.toPx()
                                            ),
                                            radius = 18.dp.toPx(),
                                            center = Offset(endX, y)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .offset { IntOffset((tearProgress * 76f).roundToInt(), 4) }
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Obsidian.copy(alpha = 0.88f))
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
                                        text = if (tearProgress > 0.05f) "${(tearProgress * 100).roundToInt()}%" else "SWIPE TO RIP",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            color = BoneWhite,
                                            letterSpacing = 1.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // 3D Ember & spark burst erupting from the torn foil seam
                    if (burstSeed > 0) {
                        RipEmberBurst3D(
                            triggerKey = burstSeed,
                            primaryColor = lightLeakSpec.primaryColor,
                            secondaryColor = CrimsonPrimary,
                            coreColor = lightLeakSpec.coreColor,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Interactive 3D controls: Flip 3D (front/back inspection) + Tap to Rip Open
            if (stage == RipSequenceStage.READY) {
                Row(
                    modifier = Modifier.fillMaxWidth(0.86f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = flipPack3D,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = HexSurfaceHigh.copy(alpha = 0.72f),
                            contentColor = BoneWhite
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HexBorderStrong),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("flip_pack_3d_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flip,
                            contentDescription = "Flip 3D booster pack",
                            tint = seamColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "3D FLIP",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = BoneWhite,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Button(
                        onClick = triggerRipSequence,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFreePack) RarityLegendaryGold else CrimsonPrimary,
                            contentColor = if (isFreePack) Obsidian else BoneWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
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
}

private fun normalizeAngleDeg(angle: Float): Float {
    var a = angle % 360f
    if (a > 180f) a -= 360f
    if (a < -180f) a += 360f
    return a
}

private fun snapTargetAngleY(currentAngle: Float): Float {
    val norm = normalizeAngleDeg(currentAngle)
    return if (abs(norm) > 105f) {
        if (currentAngle >= 0f) 180f else -180f
    } else {
        0f
    }
}

private data class AmbientMote(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val radius: Float,
    val swayAmp: Float
)

@Composable
private fun AmbientCryptMotes(
    driftPhase: Float,
    accentColor: Color,
    intensity: Float,
    modifier: Modifier = Modifier
) {
    val motes = remember {
        val rng = Random(4207)
        List(22) {
            AmbientMote(
                xFrac = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.6f + rng.nextFloat() * 0.9f,
                radius = 1.5f + rng.nextFloat() * 3.2f,
                swayAmp = 10f + rng.nextFloat() * 24f
            )
        }
    }
    Canvas(modifier = modifier) {
        motes.forEachIndexed { i, m ->
            val yFrac = (1f - ((m.yOffset + driftPhase * m.speed) % 1f))
            val px = size.width * m.xFrac + sin(driftPhase * 6.283f + i) * m.swayAmp
            val py = size.height * yFrac
            val edgeFade = sin(yFrac * kotlin.math.PI).toFloat().coerceIn(0f, 1f)
            drawCircle(
                color = accentColor.copy(alpha = 0.34f * intensity * edgeFade),
                radius = m.radius.dp.toPx(),
                center = Offset(px, py)
            )
        }
    }
}

private data class RipEmber3D(
    val xFrac: Float,
    val vx: Float,
    val vy: Float,
    val zScale: Float,
    val radius: Float,
    val colorSlot: Int
)

@Composable
private fun RipEmberBurst3D(
    triggerKey: Int,
    primaryColor: Color,
    secondaryColor: Color,
    coreColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = remember(triggerKey) { Animatable(0f) }
    val embers = remember(triggerKey) {
        val rng = Random(triggerKey * 37 + 13)
        List(44) {
            RipEmber3D(
                xFrac = 0.06f + rng.nextFloat() * 0.88f,
                vx = (rng.nextFloat() - 0.5f) * 340f,
                vy = -(130f + rng.nextFloat() * 420f),
                zScale = 0.65f + rng.nextFloat() * 0.9f,
                radius = 2.2f + rng.nextFloat() * 5.5f,
                colorSlot = rng.nextInt(3)
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(980, easing = LinearOutSlowInEasing))
    }

    Canvas(modifier = modifier) {
        val t = progress.value
        if (t <= 0f || t >= 1f) return@Canvas
        val seamY = size.height * PackOpeningConfig.TEAR_LINE_FRACTION
        val alpha = (1f - t).coerceIn(0f, 1f)
        embers.forEach { e ->
            val px = size.width * e.xFrac + e.vx * t * e.zScale
            val py = seamY + e.vy * t * e.zScale + 210f * t * t
            val col = when (e.colorSlot) {
                0 -> primaryColor
                1 -> secondaryColor
                else -> coreColor
            }
            val r = e.radius * e.zScale * (1f - t * 0.42f)
            drawCircle(
                color = col.copy(alpha = alpha),
                radius = r,
                center = Offset(px, py)
            )
        }
    }
}
