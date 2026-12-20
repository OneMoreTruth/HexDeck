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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.PackOpeningConfig
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.formatCount
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DeepBurgundy
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Tiered prestige booster pack tile for the Marketplace.
 * Premium packs (Blood Moon, Reliquary, Cursed Foil) carry deeper atmospheric lighting and brass/burgundy accents.
 */
@Composable
fun BoosterPackTile(
    tier: PackTier,
    player: PlayerProfile,
    catalogCount: Int,
    onInspect: () -> Unit,
    onShowDropRates: () -> Unit,
    onBuy: () -> Unit,
    onGemsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPremium = tier == PackTier.BLOOD_MOON ||
        tier == PackTier.BONE_BRASS_RELIQUARY ||
        tier == PackTier.CURSED_FOIL_BUNDLE
    val balance = when {
        tier.isGemsOnly -> player.gems
        tier.usesShards -> player.shards
        else -> player.coins
    }
    val canAfford = !tier.isGemsOnly && balance >= tier.cost
    val missingAmount = (tier.cost - balance).coerceAtLeast(0)
    val canOpen = canAfford && catalogCount > 0
    val currencyUnit = when {
        tier.isGemsOnly -> "GEMS"
        tier.usesShards -> "SH"
        else -> "COINS"
    }
    val badgeText = when (tier) {
        PackTier.BLOOD_MOON -> "1+ RARE"
        PackTier.BONE_BRASS_RELIQUARY -> "VAULT"
        PackTier.CURSED_FOIL_BUNDLE -> "COLLECTOR"
        PackTier.FOUND_FOOTAGE, PackTier.OLD_WORLD_FOLIO -> "BIAS"
        PackTier.GRAVEYARD_SHIFT -> "COMBAT"
        PackTier.STANDARD -> "STANDARD"
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = tween(100),
        label = "pack_tile_scale"
    )

    val cardBg = if (isPremium) {
        Brush.verticalGradient(
            listOf(tier.accentColor.copy(alpha = 0.16f), HexSurface, HexCharcoal)
        )
    } else {
        Brush.verticalGradient(listOf(HexSurface, HexCharcoal))
    }

    val borderBrush = if (isPremium) {
        Brush.linearGradient(listOf(tier.accentColor.copy(alpha = 0.72f), HexBorder, tier.accentColor.copy(alpha = 0.45f)))
    } else {
        Brush.linearGradient(listOf(tier.accentColor.copy(alpha = 0.32f), HexBorder))
    }

    val shape = RoundedCornerShape(HexDeckTokens.LargeCardCorner)

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(cardBg)
            .border(if (isPremium) 1.25.dp else 1.dp, borderBrush, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = AgedBrass),
                onClick = onInspect
            )
            .padding(10.dp)
            .testTag("market_pack_card_${tier.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Pack Artwork container with subtle lighting & badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.radialGradient(
                        listOf(tier.accentColor.copy(alpha = if (isPremium) 0.24f else 0.10f), HexBackground)
                    )
                )
                .padding(4.dp)
        ) {
            Image(
                painter = painterResource(id = tier.artResId ?: PackOpeningConfig.PACK_TEXTURE_RES_ID),
                contentDescription = tier.title,
                contentScale = ContentScale.Fit,
                alpha = if (canAfford || tier.isGemsOnly) 1f else 0.76f,
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(if (isPremium) 12.dp else 6.dp, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(HexBackground.copy(alpha = 0.86f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${tier.cardCount} CARDS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MutedParchment,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            if (isPremium) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(tier.accentColor.copy(alpha = 0.92f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (tier == PackTier.CURSED_FOIL_BUNDLE) HexBackground else TextPrimary,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = tier.shortTitle(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = CinzelFontFamily,
                fontSize = 12.sp,
                color = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = when {
                tier.isGemsOnly -> "Gems coming soon"
                canAfford -> "Available now"
                tier.usesShards -> "Need ${formatCount(missingAmount)} more"
                else -> "Need ${formatCount(missingAmount)} more"
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall.copy(
                color = when {
                    tier.isGemsOnly -> AgedBrass
                    canAfford -> SuccessEmerald
                    else -> StatusDanger
                },
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Primary buy / inspect CTA
        Button(
            onClick = onBuy,
            enabled = tier.isGemsOnly || canOpen,
            shape = RoundedCornerShape(HexDeckTokens.PillCorner),
            contentPadding = PaddingValues(horizontal = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = when {
                    tier.isGemsOnly -> HexSurfaceHigh
                    tier.usesShards -> tier.accentColor
                    isPremium -> DeepBurgundy
                    else -> AntiqueBronze
                },
                contentColor = when {
                    tier.isGemsOnly -> AgedBrass
                    isPremium || tier.usesShards -> TextPrimary
                    else -> HexBackground
                },
                disabledContainerColor = HexSurfaceHigh,
                disabledContentColor = TextMuted
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("market_buy_${tier.id}")
        ) {
            Icon(
                imageVector = when {
                    tier.isGemsOnly -> Icons.Default.Schedule
                    !canAfford -> Icons.Default.Lock
                    tier.usesShards -> Icons.Default.Diamond
                    else -> Icons.Default.MonetizationOn
                },
                contentDescription = null,
                tint = when {
                    tier.isGemsOnly -> AgedBrass
                    !canAfford -> TextMuted
                    isPremium || tier.usesShards -> MutedParchment
                    else -> HexBackground
                },
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            FitButtonText(
                text = "${formatCount(tier.cost)} $currencyUnit",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 10.5.sp,
                    color = when {
                        tier.isGemsOnly -> AgedBrass
                        !canAfford -> TextMuted
                        isPremium || tier.usesShards -> TextPrimary
                        else -> HexBackground
                    }
                ),
                minFontSize = 8.sp
            )
        }

        // Optional dual-currency disclosure link
        if (!tier.isGemsOnly && tier.gemCost != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onGemsClick)
                    .padding(vertical = 6.dp)
                    .testTag("market_gems_alt_${tier.id}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "or ${tier.gemCost} Gems (Soon)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = CoinGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        } else {
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Drop rates transparency trigger (generous hit area)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onShowDropRates)
                .testTag("market_drop_rates_${tier.id}"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Drop rates for ${tier.title}",
                tint = TextSecondary,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "DROP RATES",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextSecondary,
                    fontSize = 9.sp,
                    letterSpacing = 0.7.sp
                )
            )
        }
    }
}
