package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HorrorCard
import com.example.model.Rarity
import com.example.ui.theme.AshGray
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import kotlinx.coroutines.delay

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
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "card_flip"
    )
    val glowSpec = remember(card.rarity) { getRarityGlowSpec(card.rarity) }
    val revealBurst = remember(card.id) { Animatable(0f) }

    LaunchedEffect(isRevealed, glowSpec.triggersRevealBurst) {
        if (isRevealed && glowSpec.triggersRevealBurst) {
            // Fire right as the card face crosses 90° and finishes revealing
            delay(200)
            revealBurst.snapTo(1f)
            revealBurst.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = if (card.rarity == Rarity.LEGENDARY) 950 else 720,
                    easing = FastOutSlowInEasing
                )
            )
        } else if (!isRevealed) {
            revealBurst.snapTo(0f)
        }
    }

    val density = LocalDensity.current.density
    val corner = if (isCompact) 14.dp else 20.dp
    val showParticles = isRevealed && (card.rarity == Rarity.ULTRA_RARE || card.rarity == Rarity.LEGENDARY)

    Box(
        modifier = modifier
            .aspectRatio(0.71f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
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
            if (showParticles) {
                ParticleBurst(
                    triggerKey = card.id,
                    color = card.rarity.color,
                    secondaryColor = card.rarity.secondaryColor,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            // Minimalist obsidian card-back placeholder (no stock image)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .clip(RoundedCornerShape(corner))
                    .background(CryptSurface)
                    .border(1.5.dp, CrimsonPrimary.copy(alpha = 0.6f), RoundedCornerShape(corner))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = CrimsonPrimary.copy(alpha = 0.25f)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.28f
                    drawCircle(c, r, Offset(cx, cy), style = Stroke(width = 2f))
                    drawLine(c, Offset(cx, cy - r * 1.4f), Offset(cx, cy + r * 1.4f), 1.5f)
                    drawLine(c, Offset(cx - r * 1.2f, cy), Offset(cx + r * 1.2f, cy), 1.5f)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "CRYPT",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = CinzelFontFamily,
                            fontSize = if (isCompact) 10.sp else 14.sp,
                            letterSpacing = 2.sp,
                            color = AshGray
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "DECK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = CinzelFontFamily,
                            fontSize = if (isCompact) 8.sp else 11.sp,
                            letterSpacing = 2.sp,
                            color = CrimsonPrimary
                        )
                    )
                }
            }
        }
    }
}
