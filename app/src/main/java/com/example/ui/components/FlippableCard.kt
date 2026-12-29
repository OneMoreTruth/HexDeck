package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.model.HorrorCard
import com.example.model.Rarity
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.Obsidian
import com.example.ui.theme.TarnishedGold
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun FlippableCard(
    card: HorrorCard,
    isRevealed: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier,
    pullBadge: String? = null,
    isCompact: Boolean = true
) {
    val rotation by animateFloatAsState(
        targetValue = if (isRevealed) 0f else 180f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessLow
        ),
        label = "card_flip_3d"
    )
    val glowSpec = remember(card.rarity) { getRarityGlowSpec(card.rarity) }
    val revealBurst = remember(card.id) { Animatable(0f) }

    LaunchedEffect(isRevealed, glowSpec.triggersRevealBurst) {
        if (isRevealed && glowSpec.triggersRevealBurst) {
            delay(180)
            revealBurst.snapTo(1f)
            revealBurst.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = when (card.rarity) {
                        Rarity.CURSED -> 1150
                        Rarity.LEGENDARY -> 950
                        else -> 720
                    },
                    easing = FastOutSlowInEasing
                )
            )
        } else if (!isRevealed) {
            revealBurst.snapTo(0f)
        }
    }

    val density = LocalDensity.current.density
    val corner = if (isCompact) 14.dp else 20.dp
    val showParticles = isRevealed && card.rarity.rank >= Rarity.ULTRA_RARE.rank

    // True-3D physical lift, subtle pitch, and specular catchlight peak mid-flip (90°)
    val midFlipLift = sin((rotation.coerceIn(0f, 180f) * PI / 180.0)).toFloat().coerceIn(0f, 1f)
    val liftScale = 1f + midFlipLift * 0.13f
    val dynamicPitchX = midFlipLift * 8f
    val isHighRarityBackHint = card.rarity.rank >= Rarity.ULTRA_RARE.rank
    val backAccent = if (isHighRarityBackHint) card.rarity.color else CrimsonPrimary

    Box(
        modifier = modifier
            .aspectRatio(0.71f)
            .graphicsLayer {
                rotationY = rotation
                rotationX = dynamicPitchX
                scaleX = liftScale
                scaleY = liftScale
                cameraDistance = 13f * density
            }
            .clickable(enabled = !isRevealed, onClick = onFlip),
        contentAlignment = Alignment.Center
    ) {
        if (rotation <= 90f) {
            HorrorCardView(
                card = card,
                isOwned = true,
                pullBadge = pullBadge,
                isCompact = isCompact,
                revealBurstIntensity = revealBurst.value,
                modifier = Modifier.fillMaxSize()
            )
            // Dynamic specular light sweep across the face as the card lands flat
            if (midFlipLift > 0.04f) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(corner))
                ) {
                    val sweepX = size.width * (1f - (rotation / 90f))
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.34f * midFlipLift),
                                Color.Transparent
                            ),
                            start = Offset(sweepX - size.width * 0.35f, 0f),
                            end = Offset(sweepX + size.width * 0.35f, size.height)
                        )
                    )
                }
            }
            if (showParticles) {
                ParticleBurst(
                    triggerKey = card.id,
                    color = card.rarity.color,
                    secondaryColor = card.rarity.secondaryColor,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            // Ornate metallic gothic HexDeck card back with subtle rarity rim hint
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .clip(RoundedCornerShape(corner))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1F1418), HexCharcoal, Obsidian)
                        )
                    )
                    .border(
                        width = if (isHighRarityBackHint) 1.8.dp else 1.3.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                backAccent.copy(alpha = 0.85f),
                                TarnishedGold.copy(alpha = 0.45f),
                                backAccent.copy(alpha = 0.72f)
                            )
                        ),
                        shape = RoundedCornerShape(corner)
                    ),
                contentAlignment = Alignment.Center
            ) {
                HexDeckCardBackArtwork(
                    accentColor = backAccent,
                    isCompact = isCompact,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
