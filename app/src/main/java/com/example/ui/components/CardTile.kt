package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HorrorCard
import com.example.model.Rarity
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeepBurgundy
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Clean, grid-performant card tile designed for Home rails and the 2/3-column Collection vault.
 * Avoids running infinite shimmer loops inside scrolling grids so frame pacing stays smooth.
 */
@Composable
fun CardTile(
    card: HorrorCard,
    cardIndex: Int? = null,
    isOwned: Boolean = true,
    ownedCount: Int = 0,
    isNew: Boolean = false,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.97f else 1f,
        animationSpec = tween(90),
        label = "card_tile_press"
    )
    val unownedColorFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.22f) })
    }

    val borderBrush = when {
        isSelected -> Brush.linearGradient(listOf(MutedParchment, AgedBrass))
        !isOwned -> Brush.linearGradient(listOf(card.rarity.color.copy(alpha = 0.28f), HexBorder))
        card.rarity == Rarity.LEGENDARY -> Brush.linearGradient(listOf(AgedBrass, DeepBurgundy, AgedBrass))
        card.rarity == Rarity.ULTRA_RARE -> Brush.linearGradient(
            listOf(card.rarity.color, card.rarity.secondaryColor, card.rarity.color.copy(alpha = 0.85f))
        )
        else -> Brush.linearGradient(listOf(card.rarity.color.copy(alpha = 0.72f), card.rarity.secondaryColor.copy(alpha = 0.72f)))
    }

    val shape = RoundedCornerShape(HexDeckTokens.CardCorner)

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(HexSurface)
            .border(if (isSelected || card.rarity == Rarity.LEGENDARY && isOwned) 1.5.dp else 1.dp, borderBrush, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = AgedBrass),
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(6.dp)
    ) {
        // Artwork frame (exact 0.71 trading card aspect ratio; Fit preserves full original illustration)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.71f)
                .clip(RoundedCornerShape(9.dp))
                .background(
                    Brush.verticalGradient(
                        if (isOwned) listOf(Color(0xFF191817), HexBackground)
                        else listOf(Color(0xFF151414), Color(0xFF0E0E0E))
                    )
                )
        ) {
            val artRes = card.artResId
            if (artRes != null) {
                Image(
                    painter = painterResource(id = artRes),
                    contentDescription = if (isOwned) card.name else "${card.name} (Missing)",
                    contentScale = ContentScale.Fit,
                    alpha = if (isOwned) 1f else 0.62f,
                    colorFilter = if (isOwned) null else unownedColorFilter,
                    modifier = Modifier.fillMaxSize()
                )
                if (!isOwned) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0A0A0C).copy(alpha = 0.28f))
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CardArtworkPlaceholder(
                        accentColor = if (isOwned) card.rarity.color else card.rarity.color.copy(alpha = 0.5f),
                        isLocked = !isOwned,
                        isCompact = true,
                        assetHint = null
                    )
                    Text(
                        text = card.name.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString(""),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = CinzelFontFamily,
                            color = MutedParchment.copy(alpha = if (isOwned) 0.55f else 0.36f),
                            letterSpacing = 2.sp
                        )
                    )
                    if (!isOwned) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Missing card",
                            tint = TextMuted.copy(alpha = 0.8f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(2.dp)
                                .size(13.dp)
                        )
                    }
                }
            }

            // Top-left card number pill
            if (cardIndex != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(HexBackground.copy(alpha = 0.82f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "#${cardIndex.toString().padStart(3, '0')}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            color = TextSecondary,
                            letterSpacing = 0.4.sp
                        )
                    )
                }
            }

            // Top-right badge: NEW, owned count, or MISSING
            when {
                isNew -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(SuccessEmerald)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "NEW",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                color = HexBackground,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                ownedCount > 1 -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(HexBackground.copy(alpha = 0.88f))
                            .border(0.75.dp, AgedBrass.copy(alpha = 0.55f), RoundedCornerShape(5.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "×$ownedCount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                color = MutedParchment,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
                !isOwned -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(HexBackground.copy(alpha = 0.88f))
                            .border(0.75.dp, AgedBrass.copy(alpha = 0.45f), RoundedCornerShape(5.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "MISSING",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 7.5.sp,
                                color = AgedBrass,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        // Editorial metadata footer below art frame
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp, vertical = 1.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = card.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 11.5.sp,
                    color = if (isOwned) TextPrimary else TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RarityBadge(rarity = card.rarity, compact = true)
                Text(
                    text = "${card.totalPower} OVR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        color = if (isOwned) TextSecondary else TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
