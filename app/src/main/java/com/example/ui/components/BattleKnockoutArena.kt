package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.audio.HexDeckAudioManager
import com.example.model.BattleRoundResult
import com.example.model.DuelTurnPhase
import com.example.model.HorrorCard
import com.example.model.RoundOutcome
import com.example.model.StatCategory
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.Obsidian
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.ZincBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Face-to-face duel arena with choreographed knockout animations:
 * - Shows lead/counter card slots clearly as each player locks in their choice
 * - On round clash, animates wind-up charge -> lunge collision -> shockwave/sparks + arena shake ->
 *   losing card cracks, spins, and gets knocked out of the arena with a K.O. stamp.
 */
@Composable
fun BattleKnockoutArena(
    roundNumber: Int,
    statCategory: StatCategory,
    playerCard: HorrorCard?,
    opponentCard: HorrorCard?,
    opponentName: String,
    turnPhase: DuelTurnPhase,
    resolvedRound: BattleRoundResult?,
    onClashAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val catColor = statColor(statCategory)

    // Animated physical state for both cards
    val playerTx = remember(roundNumber) { Animatable(0f) }
    val playerTy = remember(roundNumber) { Animatable(0f) }
    val playerRot = remember(roundNumber) { Animatable(0f) }
    val playerScale = remember(roundNumber) { Animatable(1f) }
    val playerAlpha = remember(roundNumber) { Animatable(1f) }

    val oppTx = remember(roundNumber) { Animatable(0f) }
    val oppTy = remember(roundNumber) { Animatable(0f) }
    val oppRot = remember(roundNumber) { Animatable(0f) }
    val oppScale = remember(roundNumber) { Animatable(1f) }
    val oppAlpha = remember(roundNumber) { Animatable(1f) }

    // Camera shake, impact shockwave, fracture lines, and KO stamp
    val shakeX = remember(roundNumber) { Animatable(0f) }
    val shakeY = remember(roundNumber) { Animatable(0f) }
    val shockwave = remember(roundNumber) { Animatable(0f) }
    val impactFlash = remember(roundNumber) { Animatable(0f) }
    val crackAlpha = remember(roundNumber) { Animatable(0f) }
    var showKoStamp by remember(roundNumber) { mutableStateOf(false) }

    // Subtle idle pulse on empty awaiting slot
    val infinite = rememberInfiniteTransition(label = "arena_idle")
    val slotPulse by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "slot_pulse"
    )

    // Entry pop when a card lands on its pedestal
    LaunchedEffect(roundNumber, playerCard?.id) {
        if (playerCard != null && resolvedRound == null) {
            playerTy.snapTo(48f)
            playerScale.snapTo(0.84f)
            launch { playerTy.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = 420f)) }
            launch { playerScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 420f)) }
        }
    }
    LaunchedEffect(roundNumber, opponentCard?.id) {
        if (opponentCard != null && resolvedRound == null) {
            oppTy.snapTo(-48f)
            oppScale.snapTo(0.84f)
            launch { oppTy.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = 420f)) }
            launch { oppScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 420f)) }
        }
    }

    // Main Knockout Clash Choreography
    LaunchedEffect(resolvedRound?.roundNumber, resolvedRound?.outcome) {
        val round = resolvedRound ?: return@LaunchedEffect
        val px = density.density
        showKoStamp = false

        // Reset clean baseline
        playerTx.snapTo(0f); playerTy.snapTo(0f); playerRot.snapTo(0f); playerScale.snapTo(1f); playerAlpha.snapTo(1f)
        oppTx.snapTo(0f); oppTy.snapTo(0f); oppRot.snapTo(0f); oppScale.snapTo(1f); oppAlpha.snapTo(1f)
        shockwave.snapTo(0f); impactFlash.snapTo(0f); crackAlpha.snapTo(0f)

        // Phase 1: Brief dramatic lock-in beat so player sees both cards face-to-face
        delay(280)

        when (round.outcome) {
            RoundOutcome.WIN -> {
                // Phase 2: Player card winds back with energy
                launch { playerTx.animateTo(-22f * px, tween(210, easing = FastOutSlowInEasing)) }
                launch { playerRot.animateTo(-9f, tween(210, easing = FastOutSlowInEasing)) }
                launch { playerScale.animateTo(1.09f, tween(210, easing = FastOutSlowInEasing)) }
                delay(220)

                // Phase 3: Explosive lunge into opponent's card
                launch { playerTx.animateTo(92f * px, tween(135, easing = FastOutLinearInEasing)) }
                launch { playerRot.animateTo(12f, tween(135, easing = FastOutLinearInEasing)) }
                launch { playerScale.animateTo(1.16f, tween(135, easing = FastOutLinearInEasing)) }
                delay(130)

                // IMPACT!
                HexDeckAudioManager.playClashImpact()
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                launch {
                    impactFlash.snapTo(1f)
                    impactFlash.animateTo(0f, tween(340, easing = LinearOutSlowInEasing))
                }
                launch {
                    shockwave.snapTo(0.01f)
                    shockwave.animateTo(1f, tween(560, easing = LinearOutSlowInEasing))
                }
                launch {
                    crackAlpha.snapTo(1f)
                }
                // Arena camera shake
                launch {
                    val shakes = listOf(12f, -11f, 8f, -6f, 3f, 0f)
                    shakes.forEach { mag ->
                        shakeX.animateTo(mag * px, tween(36))
                        shakeY.animateTo((mag * 0.45f) * px, tween(36))
                    }
                }

                // Phase 4: Opponent's card gets KNOCKED OUT flying off right edge; Player rebounds heroically
                launch {
                    oppTx.animateTo(250f * px, tween(520, easing = FastOutSlowInEasing))
                }
                launch {
                    oppTy.animateTo(-58f * px, tween(520, easing = FastOutSlowInEasing))
                }
                launch {
                    oppRot.animateTo(62f, tween(520, easing = FastOutSlowInEasing))
                }
                launch {
                    oppScale.animateTo(0.46f, tween(520, easing = FastOutSlowInEasing))
                }
                launch {
                    oppAlpha.animateTo(0.14f, tween(480, easing = FastOutSlowInEasing))
                }

                launch {
                    playerTx.animateTo(8f * px, spring(dampingRatio = 0.56f, stiffness = 320f))
                }
                launch {
                    playerRot.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 340f))
                }
                launch {
                    playerScale.animateTo(1.07f, spring(dampingRatio = 0.6f, stiffness = 340f))
                }

                delay(240)
                showKoStamp = true
                delay(240)
                HexDeckAudioManager.playRoundOutcome(RoundOutcome.WIN)
                onClashAnimationFinished()
            }

            RoundOutcome.LOSS -> {
                // Phase 2: Rival card winds back menacingly
                launch { oppTx.animateTo(22f * px, tween(210, easing = FastOutSlowInEasing)) }
                launch { oppRot.animateTo(9f, tween(210, easing = FastOutSlowInEasing)) }
                launch { oppScale.animateTo(1.09f, tween(210, easing = FastOutSlowInEasing)) }
                delay(220)

                // Phase 3: Rival lunges left into player's card
                launch { oppTx.animateTo(-92f * px, tween(135, easing = FastOutLinearInEasing)) }
                launch { oppRot.animateTo(-12f, tween(135, easing = FastOutLinearInEasing)) }
                launch { oppScale.animateTo(1.16f, tween(135, easing = FastOutLinearInEasing)) }
                delay(130)

                // IMPACT!
                HexDeckAudioManager.playClashImpact()
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                launch {
                    impactFlash.snapTo(1f)
                    impactFlash.animateTo(0f, tween(340, easing = LinearOutSlowInEasing))
                }
                launch {
                    shockwave.snapTo(0.01f)
                    shockwave.animateTo(1f, tween(560, easing = LinearOutSlowInEasing))
                }
                launch {
                    crackAlpha.snapTo(1f)
                }
                launch {
                    val shakes = listOf(-12f, 11f, -8f, 6f, -3f, 0f)
                    shakes.forEach { mag ->
                        shakeX.animateTo(mag * px, tween(36))
                        shakeY.animateTo((mag * 0.45f) * px, tween(36))
                    }
                }

                // Phase 4: Player's card gets KNOCKED OUT flying off left edge; Rival rebounds victoriously
                launch {
                    playerTx.animateTo(-250f * px, tween(520, easing = FastOutSlowInEasing))
                }
                launch {
                    playerTy.animateTo(-58f * px, tween(520, easing = FastOutSlowInEasing))
                }
                launch {
                    playerRot.animateTo(-62f, tween(520, easing = FastOutSlowInEasing))
                }
                launch {
                    playerScale.animateTo(0.46f, tween(520, easing = FastOutSlowInEasing))
                }
                launch {
                    playerAlpha.animateTo(0.14f, tween(480, easing = FastOutSlowInEasing))
                }

                launch {
                    oppTx.animateTo(-8f * px, spring(dampingRatio = 0.56f, stiffness = 320f))
                }
                launch {
                    oppRot.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 340f))
                }
                launch {
                    oppScale.animateTo(1.07f, spring(dampingRatio = 0.6f, stiffness = 340f))
                }

                delay(240)
                showKoStamp = true
                delay(240)
                HexDeckAudioManager.playRoundOutcome(RoundOutcome.LOSS)
                onClashAnimationFinished()
            }

            RoundOutcome.DRAW -> {
                // Both cards wind back and collide head-on in the center!
                launch { playerTx.animateTo(-16f * px, tween(180)) }
                launch { oppTx.animateTo(16f * px, tween(180)) }
                delay(180)
                launch { playerTx.animateTo(38f * px, tween(130, easing = FastOutLinearInEasing)) }
                launch { oppTx.animateTo(-38f * px, tween(130, easing = FastOutLinearInEasing)) }
                delay(130)

                HexDeckAudioManager.playClashImpact()
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                launch {
                    impactFlash.snapTo(0.85f)
                    impactFlash.animateTo(0f, tween(320))
                }
                launch {
                    shockwave.snapTo(0.01f)
                    shockwave.animateTo(1f, tween(520, easing = LinearOutSlowInEasing))
                }
                launch {
                    val shakes = listOf(8f, -8f, 5f, -3f, 0f)
                    shakes.forEach { mag ->
                        shakeX.animateTo(mag * px, tween(34))
                    }
                }
                launch { playerTx.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 320f)) }
                launch { oppTx.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 320f)) }

                delay(240)
                showKoStamp = true
                delay(200)
                HexDeckAudioManager.playRoundOutcome(RoundOutcome.DRAW)
                onClashAnimationFinished()
            }
        }
    }

    val shockColor = when (resolvedRound?.outcome) {
        RoundOutcome.WIN -> SuccessEmerald
        RoundOutcome.LOSS -> CrimsonPrimary
        RoundOutcome.DRAW -> CoinGold
        null -> catColor
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clipToBounds()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        DeepCrimson.copy(alpha = 0.24f),
                        CryptSurface.copy(alpha = 0.94f),
                        Obsidian
                    )
                )
            )
            .border(1.dp, ZincBorder, RoundedCornerShape(22.dp))
            .graphicsLayer {
                translationX = shakeX.value
                translationY = shakeY.value
            }
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag("battle_knockout_arena")
    ) {
        // Gothic occult arena ring + subtle duel floor geometry
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.44f
            drawCircle(
                color = catColor.copy(alpha = 0.14f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = ZincBorder.copy(alpha = 0.28f),
                radius = r * 0.72f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )
            drawLine(
                color = ZincBorder.copy(alpha = 0.25f),
                start = Offset(cx, 12.dp.toPx()),
                end = Offset(cx, size.height - 12.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT PEDESTAL: YOU
            Column(
                modifier = Modifier
                    .weight(1f)
                    .zIndex(if (resolvedRound?.outcome == RoundOutcome.WIN) 12f else 4f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PedestalHeader(
                    label = "YOU",
                    sublabel = if (turnPhase == DuelTurnPhase.YOUR_LEAD || (resolvedRound?.playerLed == true)) "LEAD" else "COUNTER",
                    accent = SuccessEmerald
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.71f),
                    contentAlignment = Alignment.Center
                ) {
                    if (playerCard != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationX = playerTx.value
                                    translationY = playerTy.value
                                    rotationZ = playerRot.value
                                    scaleX = playerScale.value
                                    scaleY = playerScale.value
                                    alpha = playerAlpha.value
                                }
                        ) {
                            HorrorCardView(
                                card = playerCard,
                                isOwned = true,
                                isCompact = true,
                                isSelected = resolvedRound?.outcome == RoundOutcome.WIN,
                                animateAmbientEffects = resolvedRound?.outcome == RoundOutcome.WIN,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (resolvedRound?.outcome == RoundOutcome.LOSS && crackAlpha.value > 0f) {
                                CardShatterOverlay(
                                    color = CrimsonPrimary,
                                    alpha = crackAlpha.value,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        // K.O. stamp over your empty knocked-out pedestal when you lose
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showKoStamp && resolvedRound?.outcome == RoundOutcome.LOSS,
                            enter = scaleIn(initialScale = 2.1f, animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f)) + fadeIn(tween(140))
                        ) {
                            KnockoutBadge(text = "K.O.", color = CrimsonPrimary)
                        }
                    } else {
                        EmptyArenaSlot(
                            title = if (turnPhase == DuelTurnPhase.YOUR_LEAD || turnPhase == DuelTurnPhase.YOUR_COUNTER) "PICK CARD" else "STANDBY",
                            accent = if (turnPhase == DuelTurnPhase.YOUR_LEAD || turnPhase == DuelTurnPhase.YOUR_COUNTER) SuccessEmerald else AshGray,
                            pulseAlpha = slotPulse
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                ArenaStatBadge(
                    value = playerCard?.statValue(statCategory),
                    category = statCategory,
                    isWinner = resolvedRound?.outcome == RoundOutcome.WIN,
                    isLoser = resolvedRound?.outcome == RoundOutcome.LOSS
                )
            }

            // CENTER VS EMBLEM
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.width(42.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Obsidian)
                        .border(1.5.dp, catColor.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = CinzelFontFamily,
                            color = BoneWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
                if (showKoStamp && resolvedRound?.outcome == RoundOutcome.DRAW) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "DRAW",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CoinGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp
                        )
                    )
                }
            }

            // RIGHT PEDESTAL: OPPONENT
            Column(
                modifier = Modifier
                    .weight(1f)
                    .zIndex(if (resolvedRound?.outcome == RoundOutcome.LOSS) 12f else 4f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PedestalHeader(
                    label = opponentName.uppercase(),
                    sublabel = if (turnPhase == DuelTurnPhase.WAITING_OPPONENT_LEAD || (resolvedRound?.playerLed == false)) "LEAD" else "COUNTER",
                    accent = CrimsonPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.71f),
                    contentAlignment = Alignment.Center
                ) {
                    if (opponentCard != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationX = oppTx.value
                                    translationY = oppTy.value
                                    rotationZ = oppRot.value
                                    scaleX = oppScale.value
                                    scaleY = oppScale.value
                                    alpha = oppAlpha.value
                                }
                        ) {
                            HorrorCardView(
                                card = opponentCard,
                                isOwned = true,
                                isCompact = true,
                                isSelected = resolvedRound?.outcome == RoundOutcome.LOSS,
                                animateAmbientEffects = resolvedRound?.outcome == RoundOutcome.LOSS,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (resolvedRound?.outcome == RoundOutcome.WIN && crackAlpha.value > 0f) {
                                CardShatterOverlay(
                                    color = RarityLegendaryGold,
                                    alpha = crackAlpha.value,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        // K.O. stamp over opponent's knocked-out pedestal when you win!
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showKoStamp && resolvedRound?.outcome == RoundOutcome.WIN,
                            enter = scaleIn(initialScale = 2.1f, animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f)) + fadeIn(tween(140))
                        ) {
                            KnockoutBadge(text = "K.O.", color = RarityLegendaryGold)
                        }
                    } else {
                        val waitingForOpp = turnPhase == DuelTurnPhase.WAITING_OPPONENT_LEAD ||
                            turnPhase == DuelTurnPhase.WAITING_OPPONENT_COUNTER
                        EmptyArenaSlot(
                            title = if (waitingForOpp) "CHOOSING..." else "AWAITING",
                            accent = if (waitingForOpp) CrimsonPrimary else AshGray,
                            pulseAlpha = slotPulse,
                            isOpponent = true
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                ArenaStatBadge(
                    value = opponentCard?.statValue(statCategory),
                    category = statCategory,
                    isWinner = resolvedRound?.outcome == RoundOutcome.LOSS,
                    isLoser = resolvedRound?.outcome == RoundOutcome.WIN
                )
            }
        }

        // Full-arena Collision Shockwave, Radial Impact Lines, Sparks & Impact Flash Overlay
        if (shockwave.value > 0f && shockwave.value < 1f || impactFlash.value > 0f) {
            ClashImpactEffectsCanvas(
                progress = shockwave.value,
                flashAlpha = impactFlash.value,
                color = shockColor,
                seed = roundNumber * 97 + statCategory.ordinal,
                modifier = Modifier
                    .matchParentSize()
                    .zIndex(25f)
            )
        }
    }
}

@Composable
private fun PedestalHeader(label: String, sublabel: String, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(0.75.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accent,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
            )
        }
    }
}

@Composable
private fun EmptyArenaSlot(
    title: String,
    accent: Color,
    pulseAlpha: Float,
    isOpponent: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(Obsidian.copy(alpha = 0.72f))
            .border(
                width = 1.5.dp,
                color = accent.copy(alpha = 0.35f + 0.45f * pulseAlpha),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                imageVector = if (isOpponent) Icons.Default.HourglassTop else Icons.Default.HelpOutline,
                contentDescription = null,
                tint = accent.copy(alpha = 0.6f + 0.35f * pulseAlpha),
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    letterSpacing = 1.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ArenaStatBadge(
    value: Int?,
    category: StatCategory,
    isWinner: Boolean,
    isLoser: Boolean
) {
    val color = when {
        isWinner -> SuccessEmerald
        isLoser -> CrimsonPrimary
        else -> statColor(category)
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (value != null) color.copy(alpha = 0.16f) else Obsidian.copy(alpha = 0.6f))
            .border(1.dp, if (value != null) color.copy(alpha = 0.7f) else ZincBorder, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(statIcon(category), contentDescription = null, tint = if (value != null) color else AshGray, modifier = Modifier.size(13.dp))
        Text(
            text = value?.toString() ?: "—",
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (value != null) BoneWhite else AshGray,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
        )
    }
}

@Composable
private fun KnockoutBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .graphicsLayer { rotationZ = -12f }
            .clip(RoundedCornerShape(10.dp))
            .background(Obsidian.copy(alpha = 0.9f))
            .border(2.dp, color, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Default.Bolt, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = CinzelFontFamily,
                    color = color,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            )
        }
    }
}

@Composable
private fun CardShatterOverlay(color: Color, alpha: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.48f
        val cy = size.height * 0.46f
        val crackPath = Path().apply {
            moveTo(cx, cy)
            lineTo(cx - size.width * 0.34f, cy - size.height * 0.28f)
            moveTo(cx, cy)
            lineTo(cx + size.width * 0.36f, cy - size.height * 0.22f)
            moveTo(cx, cy)
            lineTo(cx + size.width * 0.28f, cy + size.height * 0.34f)
            moveTo(cx, cy)
            lineTo(cx - size.width * 0.32f, cy + size.height * 0.26f)
            moveTo(cx - size.width * 0.14f, cy - size.height * 0.12f)
            lineTo(cx - size.width * 0.38f, cy + size.height * 0.04f)
        }
        drawPath(
            path = crackPath,
            color = BoneWhite.copy(alpha = 0.85f * alpha),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = crackPath,
            color = color.copy(alpha = 0.7f * alpha),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun ClashImpactEffectsCanvas(
    progress: Float,
    flashAlpha: Float,
    color: Color,
    seed: Int,
    modifier: Modifier = Modifier
) {
    val sparks = remember(seed) {
        val rng = Random(seed)
        List(26) {
            Triple(
                rng.nextFloat() * 2f * PI.toFloat(),
                0.35f + rng.nextFloat() * 0.85f,
                2.5f + rng.nextFloat() * 4.5f
            )
        }
    }

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.48f
        val maxR = size.minDimension * 0.72f

        if (flashAlpha > 0f) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BoneWhite.copy(alpha = 0.42f * flashAlpha),
                        color.copy(alpha = 0.24f * flashAlpha),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = maxR * 1.15f
                )
            )
        }

        if (progress in 0.001f..0.999f) {
            val fade = (1f - progress).coerceIn(0f, 1f)
            // Primary shockwave ring
            drawCircle(
                color = color.copy(alpha = 0.85f * fade),
                radius = maxR * progress,
                center = Offset(cx, cy),
                style = Stroke(width = (7.dp.toPx() * fade).coerceAtLeast(1.5f))
            )
            // Secondary bright inner ring
            drawCircle(
                color = BoneWhite.copy(alpha = 0.75f * fade),
                radius = maxR * progress * 0.65f,
                center = Offset(cx, cy),
                style = Stroke(width = (3.dp.toPx() * fade).coerceAtLeast(1f))
            )
            // Radial impact sparks
            sparks.forEachIndexed { idx, (angle, speed, radius) ->
                val dist = maxR * speed * progress
                val sx = cx + cos(angle) * dist
                val sy = cy + sin(angle) * dist
                val sparkColor = if (idx % 3 == 0) BoneWhite else color
                drawCircle(
                    color = sparkColor.copy(alpha = fade),
                    radius = radius.dp.toPx() * 0.45f * (1f - progress * 0.4f),
                    center = Offset(sx, sy)
                )
                // Speed streak tail
                val tailDist = (dist - 14.dp.toPx() * fade).coerceAtLeast(0f)
                drawLine(
                    color = sparkColor.copy(alpha = fade * 0.65f),
                    start = Offset(cx + cos(angle) * tailDist, cy + sin(angle) * tailDist),
                    end = Offset(sx, sy),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
