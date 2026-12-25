package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.model.BattleHandCard
import com.example.model.HorrorCard
import com.example.model.StatCategory
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.ZincBorder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive fanned hand selector inspired by tactile Rive deckbuilding UI:
 * - Curved overlapping hand fan with spring-physics neighbor spread
 * - Tap or drag-scrub across cards to lift, straighten, 3D-tilt, and pulse the active monster card
 * - Swipe upward or tap the play pill to launch the selected card into the battle arena
 * - Live stat badge and counter matchup indicator when responding to a revealed opponent card
 */
@Composable
fun BattleCardFanPicker(
    remainingHand: List<BattleHandCard>,
    activeCategory: StatCategory,
    revealedOpponentCard: HorrorCard?,
    canPlayNow: Boolean,
    isCounterTurn: Boolean,
    onPlayCard: (BattleHandCard) -> Unit,
    modifier: Modifier = Modifier
) {
    if (remainingHand.isEmpty()) return

    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val catColor = statColor(activeCategory)
    val catIcon = statIcon(activeCategory)

    var focusedSlotIndex by remember { mutableIntStateOf(remainingHand[remainingHand.size / 2].slotIndex) }
    LaunchedEffect(remainingHand.map { it.slotIndex }) {
        if (remainingHand.none { it.slotIndex == focusedSlotIndex }) {
            focusedSlotIndex = remainingHand[remainingHand.size / 2].slotIndex
        }
    }

    val focusedPosition = remember(remainingHand, focusedSlotIndex) {
        remainingHand.indexOfFirst { it.slotIndex == focusedSlotIndex }.coerceAtLeast(0)
    }
    val focusedHandCard = remainingHand[focusedPosition]

    // Live vertical lift when dragging upward to launch, plus horizontal tilt during scrub
    var dragLiftPx by remember { mutableFloatStateOf(0f) }
    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var isDraggingUp by remember { mutableStateOf(false) }

    val smoothLiftPx by animateFloatAsState(
        targetValue = dragLiftPx,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "fan_drag_lift"
    )
    val smoothTilt by animateFloatAsState(
        targetValue = dragTiltX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "fan_drag_tilt"
    )

    // Subtle organic breathing & spectral rim animation for the focused monster card
    val infinite = rememberInfiniteTransition(label = "fan_monster_breath")
    val breathPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "breath_phase"
    )
    val auraAlpha by infinite.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "aura_alpha"
    )

    val launchThresholdPx = with(density) { 64.dp.toPx() }
    val launchProgress = ((-smoothLiftPx) / launchThresholdPx).coerceIn(0f, 1.25f)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Focused Card Spotlight & Matchup Preview Bar
        FocusedCardCallout(
            card = focusedHandCard.card,
            activeCategory = activeCategory,
            revealedOpponentCard = revealedOpponentCard,
            canPlayNow = canPlayNow,
            isLaunching = isDraggingUp && launchProgress > 0.45f
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Interactive Curved Card Fan Stage
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(206.dp)
                .pointerInput(remainingHand, canPlayNow, focusedSlotIndex) {
                    var scrubAccumX = 0f
                    var totalDragY = 0f
                    detectDragGestures(
                        onDragStart = {
                            scrubAccumX = 0f
                            totalDragY = 0f
                            isDraggingUp = false
                        },
                        onDragEnd = {
                            if (canPlayNow && totalDragY < -launchThresholdPx) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                remainingHand.firstOrNull { it.slotIndex == focusedSlotIndex }?.let { onPlayCard(it) }
                            }
                            dragLiftPx = 0f
                            dragTiltX = 0f
                            isDraggingUp = false
                        },
                        onDragCancel = {
                            dragLiftPx = 0f
                            dragTiltX = 0f
                            isDraggingUp = false
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scrubAccumX += dragAmount.x
                            totalDragY += dragAmount.y

                            if (canPlayNow && totalDragY < -14f && abs(totalDragY) > abs(scrubAccumX) * 0.75f) {
                                isDraggingUp = true
                                dragLiftPx = totalDragY.coerceIn(-launchThresholdPx * 1.45f, 0f)
                                dragTiltX = (dragAmount.x * 0.45f).coerceIn(-12f, 12f)
                            } else {
                                isDraggingUp = false
                                dragLiftPx = 0f
                                dragTiltX = (dragAmount.x * 0.65f).coerceIn(-14f, 14f)
                                val stepPx = (size.width.toFloat() / (remainingHand.size + 1).coerceAtLeast(2)).coerceAtLeast(48f)
                                if (abs(scrubAccumX) >= stepPx * 0.62f) {
                                    val dir = if (scrubAccumX > 0f) 1 else -1
                                    val curIdx = remainingHand.indexOfFirst { it.slotIndex == focusedSlotIndex }.coerceAtLeast(0)
                                    val nextIdx = (curIdx + dir).coerceIn(0, remainingHand.lastIndex)
                                    if (nextIdx != curIdx) {
                                        focusedSlotIndex = remainingHand[nextIdx].slotIndex
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    scrubAccumX = 0f
                                }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            val containerWidthDp = maxWidth
            val cardWidthDp = if (remainingHand.size >= 5) 98.dp else 108.dp
            val cardHeightDp = cardWidthDp / 0.71f
            val count = remainingHand.size
            val midIndex = (count - 1) / 2f

            // Dynamic horizontal spacing so all 6 cards stay comfortably inside the viewport
            val availableSpan = (containerWidthDp - cardWidthDp - 24.dp).coerceAtLeast(60.dp)
            val baseStepDp = if (count > 1) (availableSpan / (count - 1)).coerceAtMost(58.dp) else 0.dp

            // Subtle arena launch guide glow when swiping a card upward
            if (canPlayNow && launchProgress > 0.1f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(catColor.copy(alpha = 0.22f * launchProgress.coerceAtMost(1f)))
                        .border(1.dp, catColor.copy(alpha = 0.75f * launchProgress.coerceAtMost(1f)), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = catColor, modifier = Modifier.size(13.dp))
                        Text(
                            text = if (launchProgress >= 0.95f) "RELEASE TO PLAY!" else "SWIPE UP TO PLAY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = BoneWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }
            }

            remainingHand.forEachIndexed { idx, handCard ->
                val isFocused = handCard.slotIndex == focusedSlotIndex
                val deltaFromCenter = idx - midIndex
                val deltaFromFocused = idx - focusedPosition

                // Neighbor parting spread so focused card stands cleanly above the fan
                val spreadDp = when {
                    isFocused -> 0.dp
                    deltaFromFocused < 0 -> (-18).dp
                    else -> 18.dp
                }

                val targetX = (baseStepDp * deltaFromCenter) + spreadDp
                val archDropDp = (deltaFromCenter * deltaFromCenter * 5.2f).dp
                val restOffsetY = if (canPlayNow) 0.dp else 14.dp
                val targetY = if (isFocused) (-30).dp + restOffsetY else archDropDp + restOffsetY
                val targetRotation = if (isFocused) 0f else (deltaFromCenter * 5.8f)
                val targetScale = when {
                    isFocused && canPlayNow -> 1.18f + (launchProgress * 0.08f)
                    isFocused -> 1.08f
                    else -> 0.92f
                }

                val animX by animateDpAsState(
                    targetValue = targetX,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
                    label = "card_x_${handCard.slotIndex}"
                )
                val animY by animateDpAsState(
                    targetValue = targetY,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
                    label = "card_y_${handCard.slotIndex}"
                )
                val animRot by animateFloatAsState(
                    targetValue = targetRotation,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
                    label = "card_rot_${handCard.slotIndex}"
                )
                val animScale by animateFloatAsState(
                    targetValue = targetScale,
                    animationSpec = spring(dampingRatio = 0.64f, stiffness = 360f),
                    label = "card_scale_${handCard.slotIndex}"
                )

                val statVal = handCard.card.statValue(activeCategory)
                val beatsRevealed = revealedOpponentCard?.let { opp ->
                    val oppVal = opp.statValue(activeCategory)
                    statVal > oppVal || (statVal == oppVal && handCard.card.rarity.rank > opp.rarity.rank)
                }

                val breathingBobPx = if (isFocused && canPlayNow) sin(breathPhase) * with(density) { 3.5.dp.toPx() } else 0f
                val extraLiftPx = if (isFocused) smoothLiftPx else 0f

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .zIndex(if (isFocused) 30f else (10f - abs(deltaFromFocused)))
                        .offset {
                            IntOffset(
                                x = animX.roundToPx(),
                                y = (animY.toPx() + breathingBobPx + extraLiftPx).roundToInt()
                            )
                        }
                        .width(cardWidthDp)
                        .height(cardHeightDp)
                        .graphicsLayer {
                            scaleX = animScale
                            scaleY = animScale
                            rotationZ = animRot + if (isFocused) smoothTilt * 0.35f else 0f
                            rotationY = if (isFocused) smoothTilt else 0f
                            rotationX = if (isFocused && canPlayNow) 4f + (launchProgress * 10f) else 0f
                            cameraDistance = 14f * density.density
                            alpha = if (canPlayNow) 1f else if (isFocused) 0.92f else 0.65f
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (isFocused && canPlayNow) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPlayCard(handCard)
                            } else {
                                focusedSlotIndex = handCard.slotIndex
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                        .testTag("fan_hand_card_${handCard.slotIndex}")
                ) {
                    // Animated interactive monster spotlight aura behind focused card
                    if (isFocused) {
                        val auraColor = when {
                            !canPlayNow -> AshGray
                            beatsRevealed == true -> SuccessEmerald
                            beatsRevealed == false -> CrimsonPrimary
                            else -> handCard.card.rarity.color
                        }
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRoundRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        auraColor.copy(alpha = 0.55f * auraAlpha),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.maxDimension * 0.72f
                                ),
                                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                            )
                            drawRoundRect(
                                color = auraColor.copy(alpha = 0.85f * auraAlpha),
                                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                                style = Stroke(width = 2.2.dp.toPx())
                            )
                        }
                    }

                    HorrorCardView(
                        card = handCard.card,
                        isOwned = true,
                        isCompact = true,
                        isSelected = isFocused && canPlayNow,
                        animateAmbientEffects = isFocused,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Floating Clash-Stat Pill pinned to the top center of each card in hand
                    val pillBg = when {
                        beatsRevealed == true -> SuccessEmerald
                        beatsRevealed == false -> Color(0xFF2B1217)
                        isFocused -> catColor
                        else -> Obsidian.copy(alpha = 0.92f)
                    }
                    val pillFg = when {
                        beatsRevealed == true -> Obsidian
                        isFocused && beatsRevealed == null -> Obsidian
                        else -> BoneWhite
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-8).dp)
                            .clip(RoundedCornerShape(50))
                            .background(pillBg)
                            .border(
                                width = 1.dp,
                                color = if (beatsRevealed == false) CrimsonPrimary else BoneWhite.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = catIcon,
                            contentDescription = null,
                            tint = pillFg,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = statVal.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = pillFg,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }

        // Prominent Play / Counter Action Pill (accessible 50dp button + clear tap-or-swipe cue)
        Spacer(modifier = Modifier.height(6.dp))
        val ctaContainer by animateColorAsState(
            targetValue = when {
                !canPlayNow -> Color(0xFF27272A)
                isCounterTurn -> SuccessEmerald
                else -> CrimsonPrimary
            },
            label = "fan_cta_color"
        )
        val ctaContent = if (canPlayNow && isCounterTurn) Obsidian else BoneWhite

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onPlayCard(focusedHandCard)
            },
            enabled = canPlayNow,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ctaContainer,
                contentColor = ctaContent,
                disabledContainerColor = Color(0xFF27272A),
                disabledContentColor = AshGray
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("play_selected_battle_card_button")
        ) {
            Icon(
                imageVector = if (isCounterTurn) Icons.Default.Shield else Icons.Default.Bolt,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            FitButtonText(
                text = when {
                    !canPlayNow -> "WAITING FOR RIVAL..."
                    isCounterTurn -> "COUNTER WITH ${focusedHandCard.card.name.uppercase()}"
                    else -> "SEND ${focusedHandCard.card.name.uppercase()}"
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (canPlayNow) ctaContent else AshGray,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}

@Composable
private fun FocusedCardCallout(
    card: HorrorCard,
    activeCategory: StatCategory,
    revealedOpponentCard: HorrorCard?,
    canPlayNow: Boolean,
    isLaunching: Boolean
) {
    val myVal = card.statValue(activeCategory)
    val catColor = statColor(activeCategory)

    AnimatedContent(
        targetState = Triple(card.id, revealedOpponentCard?.id, isLaunching),
        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
        label = "focused_card_callout"
    ) { _ ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CryptSurface.copy(alpha = 0.92f))
                .border(
                    width = 1.dp,
                    color = if (isLaunching) catColor else ZincBorder,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = BoneWhite,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${activeCategory.label}: $myVal · ${card.rarity.displayName}" +
                        if (canPlayNow) " · Tap or swipe up" else "",
                    style = MaterialTheme.typography.labelSmall.copy(color = AshGray, fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (revealedOpponentCard != null) {
                val oppVal = revealedOpponentCard.statValue(activeCategory)
                val diff = myVal - oppVal
                val (badgeText, badgeColor, badgeIcon) = when {
                    diff > 0 -> Triple("BEATS +$diff", SuccessEmerald, Icons.Default.CheckCircle)
                    diff < 0 -> Triple("TRAILS $diff", CrimsonPrimary, Icons.Default.Warning)
                    card.rarity.rank > revealedOpponentCard.rarity.rank ->
                        Triple("RARITY WIN", SuccessEmerald, Icons.Default.CheckCircle)
                    card.rarity.rank < revealedOpponentCard.rarity.rank ->
                        Triple("RARITY LOSS", CrimsonPrimary, Icons.Default.Warning)
                    else -> Triple("EVEN TIE", CoinGold, Icons.Default.Bolt)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(badgeColor.copy(alpha = 0.16f))
                        .border(1.dp, badgeColor.copy(alpha = 0.7f), RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(badgeIcon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(12.dp))
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = badgeColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.5.sp
                        )
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(catColor.copy(alpha = 0.16f))
                        .border(1.dp, catColor.copy(alpha = 0.65f), CircleShape)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(statIcon(activeCategory), contentDescription = null, tint = catColor, modifier = Modifier.size(12.dp))
                    Text(
                        text = "$myVal",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = catColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}
