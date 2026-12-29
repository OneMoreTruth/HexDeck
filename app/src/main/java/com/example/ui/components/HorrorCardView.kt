package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HorrorCard
import com.example.model.Rarity
import com.example.model.StatCategory
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.Obsidian
import com.example.ui.theme.RarityCursedAsh
import com.example.ui.theme.RarityCursedCrimson
import com.example.ui.theme.RarityCursedVoid
import com.example.ui.theme.RarityLegendaryBlood
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.StatFearColor
import com.example.ui.theme.StatHealthColor
import com.example.ui.theme.StatOccultColor
import com.example.ui.theme.StatPowerColor
import com.example.ui.theme.StatSpeedColor
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.ZincBorder

fun statIcon(category: StatCategory): ImageVector = when (category) {
    StatCategory.POWER -> Icons.Default.LocalFireDepartment
    StatCategory.HEALTH -> Icons.Default.Favorite
    StatCategory.FEAR -> Icons.Default.Visibility
    StatCategory.SPEED -> Icons.Default.Bolt
    StatCategory.OCCULT -> Icons.Default.AutoAwesome
}

fun statColor(category: StatCategory): Color = when (category) {
    StatCategory.POWER -> StatPowerColor
    StatCategory.HEALTH -> StatHealthColor
    StatCategory.FEAR -> StatFearColor
    StatCategory.SPEED -> StatSpeedColor
    StatCategory.OCCULT -> StatOccultColor
}

private val SWAPPED_ARTWORK_NUMBERS = setOf(7, 8, 9, 10)

@Composable
fun HorrorCardView(
    card: HorrorCard,
    modifier: Modifier = Modifier,
    isOwned: Boolean = true,
    ownedCount: Int? = null,
    pullBadge: String? = null,
    isCompact: Boolean = false,
    isSelected: Boolean = false,
    extraGlareOffset: Offset? = null,
    revealBurstIntensity: Float = 0f,
    animateAmbientEffects: Boolean = true
) {
    val cornerRadius = if (isCompact) 14.dp else 20.dp
    val shape = RoundedCornerShape(cornerRadius)
    val glowSpec = if (isOwned) getRarityGlowSpec(card.rarity) else null

    val infiniteTransition = rememberInfiniteTransition(label = "rarity_fx_${card.id}")
    val pulseFraction = if (animateAmbientEffects && glowSpec != null && glowSpec.isPulsing) {
        val animated by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = glowSpec.pulseDurationMs, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        animated
    } else {
        0f
    }

    val shimmerShift = if (animateAmbientEffects && glowSpec != null && glowSpec.hasShimmer) {
        val animated by infiniteTransition.animateFloat(
            initialValue = -0.8f,
            targetValue = 1.9f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = glowSpec.shimmerDurationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer"
        )
        animated
    } else {
        -2f
    }

    val edgeGlintPhase = if (animateAmbientEffects && glowSpec != null && glowSpec.hasEdgeGlints) {
        val animated by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "edge_glint"
        )
        animated
    } else {
        0f
    }

    val borderBrush = when {
        !isOwned -> Brush.linearGradient(listOf(ZincBorder, Color(0xFF1F1F23)))
        isSelected -> Brush.linearGradient(listOf(BoneWhite, CrimsonPrimary, BoneWhite))
        card.rarity == Rarity.CURSED -> {
            val peakAlpha = 0.78f + 0.22f * pulseFraction
            Brush.linearGradient(
                colors = listOf(
                    RarityCursedCrimson.copy(alpha = peakAlpha),
                    RarityCursedVoid,
                    RarityCursedAsh.copy(alpha = 0.9f),
                    RarityCursedCrimson,
                    RarityCursedVoid
                )
            )
        }
        card.rarity == Rarity.LEGENDARY -> {
            val peakAlpha = 0.72f + 0.28f * pulseFraction
            Brush.linearGradient(
                colors = listOf(
                    RarityLegendaryGold.copy(alpha = peakAlpha),
                    RarityLegendaryBlood.copy(alpha = 0.85f),
                    RarityLegendaryGold,
                    RarityLegendaryBlood.copy(alpha = peakAlpha)
                )
            )
        }
        card.rarity == Rarity.ULTRA_RARE -> Brush.linearGradient(
            colors = listOf(
                glowSpec!!.borderColor,
                glowSpec.secondaryBorderColor.copy(alpha = 0.8f + 0.2f * pulseFraction),
                glowSpec.borderColor
            )
        )
        else -> Brush.linearGradient(listOf(glowSpec!!.borderColor, glowSpec.secondaryBorderColor))
    }

    val bgBrush = if (isOwned) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF17171E), Color(0xFF0E0E12), Obsidian)
        )
    } else {
        Brush.verticalGradient(listOf(Color(0xFF161514), Obsidian))
    }

    val borderWidth = when {
        isSelected -> 2.5.dp
        isOwned && card.rarity == Rarity.CURSED -> 3.dp
        isOwned && card.rarity == Rarity.LEGENDARY -> 2.5.dp
        isOwned && card.rarity == Rarity.ULTRA_RARE -> 2.dp
        isOwned && card.rarity == Rarity.RARE -> 1.75.dp
        else -> 1.5.dp
    }

    Box(
        modifier = modifier
            .aspectRatio(0.71f)
            .rarityOuterGlow(
                spec = glowSpec,
                cornerRadius = cornerRadius,
                pulseFraction = pulseFraction,
                burstIntensity = if (isOwned) revealBurstIntensity else 0f,
                isCompact = isCompact
            )
            .clip(shape)
            .background(bgBrush)
            .border(width = borderWidth, brush = borderBrush, shape = shape)
            .drawWithContent {
                drawContent()

                // Diagonal animated holographic sheen for Ultra Rare (3.5s) and Legendary (2.6s)
                if (glowSpec != null && glowSpec.hasShimmer) {
                    val startX = size.width * shimmerShift
                    val foilColors = when (card.rarity) {
                        Rarity.CURSED -> listOf(
                            Color.Transparent,
                            RarityCursedCrimson.copy(alpha = 0.24f),
                            RarityCursedAsh.copy(alpha = 0.36f),
                            RarityCursedCrimson.copy(alpha = 0.28f),
                            RarityCursedVoid.copy(alpha = 0.22f),
                            Color.Transparent
                        )
                        Rarity.LEGENDARY -> listOf(
                            Color.Transparent,
                            RarityLegendaryGold.copy(alpha = 0.16f),
                            Color(0xFFFFFBEB).copy(alpha = 0.28f),
                            RarityLegendaryGold.copy(alpha = 0.22f),
                            RarityLegendaryBlood.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                        else -> listOf(
                            Color.Transparent,
                            glowSpec.borderColor.copy(alpha = 0.22f),
                            Color(0xFFE9D5FF).copy(alpha = 0.26f),
                            glowSpec.secondaryBorderColor.copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    }
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = foilColors,
                            start = Offset(startX, 0f),
                            end = Offset(startX + size.width * 0.58f, size.height)
                        )
                    )
                }

                // Subtle golden edge sparkle/glints for Legendary cards
                if (glowSpec != null && glowSpec.hasEdgeGlints) {
                    drawLegendaryEdgeGlints(phase = edgeGlintPhase, isCompact = isCompact)
                }

                // Brief bright flash across the card surface when a Rare+ card flips open
                if (isOwned && revealBurstIntensity > 0.01f) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.34f * revealBurstIntensity),
                                (glowSpec?.glowColor ?: Color.White).copy(alpha = 0.24f * revealBurstIntensity),
                                Color.Transparent
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.maxDimension * 0.85f
                        )
                    )
                }

                // Interactive glare reflection for full-screen Card Inspect modal tilt
                if (extraGlareOffset != null && isOwned) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                            center = extraGlareOffset,
                            radius = size.maxDimension * 0.65f
                        ),
                        radius = size.maxDimension * 0.65f,
                        center = extraGlareOffset
                    )
                }
            }
    ) {
        val artResId = card.artResId
        if (artResId != null) {
            val unownedColorFilter = remember {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.22f) })
            }
            // Imported full-bleed trading card artwork (already contains frame, stats, and lore)
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                FastDrawableImage(
                    resId = artResId,
                    contentDescription = if (isOwned) card.name else "${card.name} (Missing)",
                    maxWidthPx = if (isCompact) 360 else 640,
                    preferRgb565 = true,
                    contentScale = ContentScale.Fit,
                    alpha = if (isOwned) 1f else 0.68f,
                    colorFilter = if (isOwned) null else unownedColorFilter,
                    modifier = Modifier.fillMaxSize()
                )
                if (!isOwned) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0A0A0C).copy(alpha = 0.24f))
                    )
                }
                // Cards #7-#10 have swapped legacy numbers baked into their imported corner shield
                // (Static Girl shows #10, Attic Toy shows #7, Plague Doctor shows #8, Bog Stalker shows #9).
                // Overlay the corrected authoritative roster number cleanly in that corner shield
                // without modifying or regenerating the original artwork files.
                if (card.cardNumber in SWAPPED_ARTWORK_NUMBERS) {
                    Box(
                        modifier = Modifier
                            .offset(x = maxWidth * 0.025f, y = maxHeight * 0.020f)
                            .size(width = maxWidth * 0.125f, height = maxHeight * 0.072f)
                            .clip(RoundedCornerShape(if (isCompact) 4.dp else 7.dp))
                            .background(Color(0xFF1A1614))
                            .border(
                                width = if (isCompact) 0.9.dp else 1.4.dp,
                                color = Color(0xFFB39567),
                                shape = RoundedCornerShape(if (isCompact) 4.dp else 7.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${card.cardNumber}",
                            maxLines = 1,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = CinzelFontFamily,
                                fontSize = if (isCompact) 8.sp else 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE7D7B9),
                                letterSpacing = 0.sp
                            )
                        )
                    }
                }
            }
            // Keep compact pull/duplicate/missing badges cleanly positioned in the top-right corner
            if (pullBadge != null || (ownedCount != null && ownedCount > 1) || !isOwned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(if (isCompact) 6.dp else 10.dp)
                ) {
                    if (pullBadge != null) {
                        val isNew = pullBadge == "NEW"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isNew) SuccessEmerald else Color(0xCC27272A))
                                .border(0.75.dp, BoneWhite.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = pullBadge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isCompact) 9.sp else 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isNew) Obsidian else BoneWhite
                                )
                            )
                        }
                    } else if (ownedCount != null && ownedCount > 1) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Obsidian.copy(alpha = 0.88f))
                                .border(1.dp, BoneWhite.copy(alpha = 0.4f), CircleShape)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "x$ownedCount",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isCompact) 9.sp else 11.sp,
                                    color = BoneWhite
                                )
                            )
                        }
                    } else if (!isOwned) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Obsidian.copy(alpha = 0.88f))
                                .border(1.dp, Color(0xFFB39567).copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                                .padding(horizontal = if (isCompact) 6.dp else 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "MISSING",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isCompact) 8.sp else 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD6B982),
                                    letterSpacing = 0.6.sp
                                )
                            )
                        }
                    }
                }
            }
            return@Box
        }

        Canvas(modifier = Modifier.fillMaxSize().padding(if (isCompact) 5.dp else 8.dp)) {
            val c = if (isOwned) card.rarity.color.copy(alpha = 0.35f) else Color(0xFF27272A)
            val l = if (isCompact) 10.dp.toPx() else 16.dp.toPx()
            val sw = 1.2.dp.toPx()
            drawLine(c, Offset(0f, 0f), Offset(l, 0f), sw)
            drawLine(c, Offset(0f, 0f), Offset(0f, l), sw)
            drawLine(c, Offset(size.width, 0f), Offset(size.width - l, 0f), sw)
            drawLine(c, Offset(size.width, 0f), Offset(size.width, l), sw)
            drawLine(c, Offset(0f, size.height), Offset(l, size.height), sw)
            drawLine(c, Offset(0f, size.height), Offset(0f, size.height - l), sw)
            drawLine(c, Offset(size.width, size.height), Offset(size.width - l, size.height), sw)
            drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - l), sw)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isCompact) 8.dp else 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 3.dp else 5.dp)
                ) {
                    if (card.cardNumber > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Obsidian.copy(alpha = 0.85f))
                                .border(
                                    width = 0.75.dp,
                                    color = if (isOwned) Color(0xFFB39567).copy(alpha = 0.65f) else ZincBorder,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = if (isCompact) 4.dp else 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "#${card.cardNumber.toString().padStart(3, '0')}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isCompact) 8.sp else 10.sp,
                                    color = if (isOwned) BoneWhite else AshGray,
                                    letterSpacing = 0.4.sp
                                )
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isOwned) card.rarity.color.copy(alpha = 0.18f)
                                else Color(0xFF1F1F23)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isOwned) card.rarity.color.copy(alpha = 0.65f) else ZincBorder,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = if (isCompact) 5.dp else 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isCompact) card.rarity.shortCode else card.rarity.displayName.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (isCompact) 9.sp else 10.sp,
                                color = if (isOwned) card.rarity.color else AshGray,
                                letterSpacing = 0.8.sp
                            )
                        )
                    }
                }

                when {
                    pullBadge != null -> {
                        val isNew = pullBadge == "NEW"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isNew) SuccessEmerald else Color(0xFF3F3F46))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = pullBadge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isNew) Obsidian else BoneWhite
                                )
                            )
                        }
                    }
                    ownedCount != null && ownedCount > 1 -> {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Obsidian.copy(alpha = 0.85f))
                                .border(1.dp, BoneWhite.copy(alpha = 0.35f), CircleShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "x$ownedCount",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    color = BoneWhite
                                )
                            )
                        }
                    }
                    !isOwned -> {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = Color(0xFF52525B),
                            modifier = Modifier.size(if (isCompact) 13.dp else 16.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = if (isCompact) 4.dp else 8.dp),
                contentAlignment = Alignment.Center
            ) {
                CardArtworkPlaceholder(
                    accentColor = card.rarity.color,
                    isLocked = !isOwned,
                    isCompact = isCompact,
                    assetHint = if (!isCompact) card.imageUrl else null
                )
                Text(
                    text = card.name.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString(""),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = CinzelFontFamily,
                        fontSize = if (isCompact) 18.sp else 26.sp,
                        color = if (isOwned) BoneWhite.copy(alpha = 0.35f) else AshGray.copy(alpha = 0.45f),
                        letterSpacing = 3.sp
                    )
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = CinzelFontFamily,
                        fontSize = if (isCompact) 11.sp else 16.sp,
                        lineHeight = if (isCompact) 13.sp else 20.sp,
                        color = if (isOwned) BoneWhite else AshGray
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isCompact) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = card.category.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            color = card.rarity.color.copy(alpha = if (isOwned) 0.85f else 0.55f),
                            letterSpacing = 1.2.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(if (isCompact) 5.dp else 8.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Obsidian.copy(alpha = 0.72f))
                        .border(0.75.dp, if (isOwned) ZincBorder else Color(0xFF27272A), RoundedCornerShape(8.dp))
                        .padding(vertical = if (isCompact) 4.dp else 6.dp, horizontal = if (isCompact) 3.dp else 6.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniStatCell(StatCategory.POWER, card.power.toString(), isCompact)
                        MiniStatCell(StatCategory.HEALTH, card.health.toString(), isCompact)
                        MiniStatCell(StatCategory.FEAR, card.fear.toString(), isCompact)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniStatCell(StatCategory.SPEED, card.speed.toString(), isCompact)
                        MiniStatCell(StatCategory.OCCULT, card.occult.toString(), isCompact)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatCell(
    category: StatCategory,
    value: String,
    isCompact: Boolean
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = statIcon(category),
            contentDescription = category.label,
            tint = statColor(category),
            modifier = Modifier.size(if (isCompact) 9.dp else 12.dp)
        )
        Spacer(modifier = Modifier.width(if (isCompact) 2.dp else 3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = if (isCompact) 9.sp else 11.sp,
                fontWeight = FontWeight.Bold,
                color = BoneWhite
            )
        )
    }
}
