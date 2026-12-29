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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.RarityCursedAsh
import com.example.ui.theme.RarityCursedCrimson
import com.example.ui.theme.RarityCursedVoid
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TileMatBruisePurple
import com.example.ui.theme.TileMatMidnightBlue
import com.example.ui.theme.TileMatOxblood
import com.example.ui.theme.TileMatRotGreen

/**
 * Deterministically assigns one of the 4 gothic mat tones behind each card's artwork
 * (deep oxblood, bruise purple, rot green, midnight blue) in place of pastel frames.
 */
fun gothicMatColorFor(card: HorrorCard): Color = when (card.rarity) {
    Rarity.CURSED -> TileMatOxblood
    Rarity.LEGENDARY -> TileMatOxblood
    Rarity.ULTRA_RARE -> TileMatBruisePurple
    Rarity.RARE -> TileMatRotGreen
    Rarity.UNCOMMON -> if (card.cardNumber % 2 == 0) TileMatMidnightBlue else TileMatOxblood
    Rarity.COMMON -> when (card.cardNumber % 4) {
        0 -> TileMatMidnightBlue
        1 -> TileMatRotGreen
        2 -> TileMatBruisePurple
        else -> TileMatOxblood
    }
}

/**
 * Gothic card tile matching the reference card anatomy:
 * - Clean full-bleed card artwork framed on a deep gothic mat (never covered by glass)
 * - 10dp tile corners, thin antique border, red glow on selected cards
 * - Title, compact metadata row, power/rarity chip, and optional 6dp blood-red action button
 */
@Composable
fun CardTile(
    card: HorrorCard,
    cardIndex: Int? = null,
    isOwned: Boolean = true,
    ownedCount: Int = 0,
    isNew: Boolean = false,
    isSelected: Boolean = false,
    isWishlisted: Boolean = false,
    contextBadge: String? = null,
    contextBadgeColor: Color = BrightCrimson,
    onClick: (() -> Unit)? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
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
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.24f) })
    }

    val matColor = remember(card.id, card.rarity, card.cardNumber) { gothicMatColorFor(card) }
    val tileShape = RoundedCornerShape(HexDeckTokens.TileCorner)
    val artFrameShape = RoundedCornerShape(8.dp)

    val borderBrush = when {
        isSelected -> Brush.linearGradient(listOf(BrightCrimson, BloodRed, BrightCrimson))
        !isOwned -> Brush.linearGradient(listOf(HexBorder, AntiqueBorder.copy(alpha = 0.45f)))
        card.rarity == Rarity.CURSED -> Brush.linearGradient(
            listOf(RarityCursedCrimson, RarityCursedVoid, RarityCursedAsh, RarityCursedCrimson)
        )
        card.rarity == Rarity.LEGENDARY -> Brush.linearGradient(
            listOf(TarnishedGold, BloodRed, TarnishedGold)
        )
        card.rarity == Rarity.ULTRA_RARE -> Brush.linearGradient(
            listOf(card.rarity.color, card.rarity.secondaryColor, card.rarity.color.copy(alpha = 0.85f))
        )
        else -> Brush.linearGradient(
            listOf(AntiqueBorder.copy(alpha = 0.72f), HexBorder)
        )
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (isSelected) {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = tileShape,
                        ambientColor = BrightCrimson.copy(alpha = 0.65f),
                        spotColor = BrightCrimson.copy(alpha = 0.78f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(tileShape)
            .background(HexSurface)
            .border(
                width = when {
                    isSelected -> 1.75.dp
                    isOwned && card.rarity == Rarity.CURSED -> 1.75.dp
                    isOwned && card.rarity == Rarity.LEGENDARY -> 1.4.dp
                    else -> 1.dp
                },
                brush = borderBrush,
                shape = tileShape
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = BrightCrimson),
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(7.dp)
    ) {
        // Artwork framed on one of the 4 deep gothic mats (no glass over artwork)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.76f)
                .clip(artFrameShape)
                .background(
                    Brush.verticalGradient(
                        colors = if (isOwned) {
                            listOf(matColor, matColor.copy(alpha = 0.72f), HexBackground.copy(alpha = 0.92f))
                        } else {
                            listOf(matColor.copy(alpha = 0.45f), HexBackground)
                        }
                    )
                )
                .border(0.75.dp, AntiqueBorder.copy(alpha = 0.4f), artFrameShape)
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            val artRes = card.artResId
            if (artRes != null) {
                FastDrawableImage(
                    resId = artRes,
                    contentDescription = if (isOwned) card.name else "${card.name} (Missing)",
                    maxWidthPx = 420,
                    preferRgb565 = true,
                    contentScale = ContentScale.Fit,
                    alpha = if (isOwned) 1f else 0.58f,
                    colorFilter = if (isOwned) null else unownedColorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(6.dp))
                )
                if (!isOwned) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(HexBackground.copy(alpha = 0.30f))
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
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
                            fontFamily = PirataOneFontFamily,
                            color = TextPrimary.copy(alpha = if (isOwned) 0.65f else 0.35f),
                            letterSpacing = 1.5.sp
                        )
                    )
                    if (!isOwned) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Missing card",
                            tint = TextMuted,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(13.dp)
                        )
                    }
                }
            }

            // Top-left card number chip
            if (cardIndex != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(4.dp))
                        .background(HexBackground.copy(alpha = 0.84f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "#${cardIndex.toString().padStart(3, '0')}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            color = TextSecondary,
                            letterSpacing = 0.35.sp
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
                            .clip(RoundedCornerShape(4.dp))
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
                            .clip(RoundedCornerShape(4.dp))
                            .background(HexBackground.copy(alpha = 0.88f))
                            .border(0.75.dp, TarnishedGold.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "×$ownedCount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                color = TarnishedGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
                !isOwned -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(4.dp))
                            .background(HexBackground.copy(alpha = 0.88f))
                            .border(0.75.dp, TarnishedGold.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "MISSING",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 7.5.sp,
                                color = TarnishedGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // Bottom-left wishlist heart indicator
            if (isWishlisted) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clip(RoundedCornerShape(4.dp))
                        .background(HexBackground.copy(alpha = 0.88f))
                        .border(0.75.dp, BrightCrimson.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Wishlisted",
                        tint = BrightCrimson,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }

            // Bottom-right context badge (e.g., YOU NEED, THEY WANT, SPARE)
            if (!contextBadge.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(RoundedCornerShape(4.dp))
                        .background(HexBackground.copy(alpha = 0.90f))
                        .border(0.75.dp, contextBadgeColor.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = contextBadge,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.5.sp,
                            color = contextBadgeColor,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Card title & metadata
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = card.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 12.5.sp,
                    color = if (isOwned) TextPrimary else TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = "${card.category.displayName} · ${card.rarity.displayName}",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            )

            // Stat / Rarity chip strip (mirrors the reference tile's tinted metadata bar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(HexDeckTokens.ButtonCorner))
                    .background(matColor.copy(alpha = 0.42f))
                    .border(0.75.dp, card.rarity.color.copy(alpha = 0.35f), RoundedCornerShape(HexDeckTokens.ButtonCorner))
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = card.rarity.displayName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        color = if (card.rarity == Rarity.LEGENDARY) TarnishedGold else card.rarity.color,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(HexBackground.copy(alpha = 0.72f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "${card.totalPower}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            color = TarnishedGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Optional compact 6dp action button row (used on Home carousels matching reference layout)
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(34.dp)
                            .clip(RoundedCornerShape(HexDeckTokens.ButtonCorner))
                            .background(BloodRed)
                            .border(0.8.dp, BrightCrimson.copy(alpha = 0.5f), RoundedCornerShape(HexDeckTokens.ButtonCorner))
                            .clickable(onClick = onActionClick)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        FitButtonText(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextPrimary,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            ),
                            minFontSize = 8.5.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(HexDeckTokens.ButtonCorner))
                            .background(HexSurfaceHigh)
                            .border(0.8.dp, HexBorder, RoundedCornerShape(HexDeckTokens.ButtonCorner)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isOwned) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isOwned) "Owned" else "Not owned",
                            tint = if (isOwned) TarnishedGold else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
