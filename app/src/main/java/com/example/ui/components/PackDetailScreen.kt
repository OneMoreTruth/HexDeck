package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.config.AppConfig
import com.example.config.PackOpeningConfig
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.formatCount
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

/**
 * Full-screen dedicated Booster Pack Detail showcase with sibling Liquid Glass top controls.
 */
@Composable
fun PackDetailScreen(
    tier: PackTier,
    player: PlayerProfile,
    catalogCount: Int,
    onDismiss: () -> Unit,
    onBuy: () -> Unit,
    onShowFullRules: () -> Unit,
    onGemsClick: () -> Unit
) {
    val balance = when {
        tier.isGemsOnly -> player.gems
        tier.usesShards -> player.shards
        else -> player.coins
    }
    val canAfford = !tier.isGemsOnly && balance >= tier.cost
    val missingAmount = (tier.cost - balance).coerceAtLeast(0)
    val canOpen = canAfford && catalogCount > 0
    val currencyLabel = when {
        tier.isGemsOnly -> "GEMS"
        tier.usesShards -> "SHARDS"
        else -> "COINS"
    }
    val rates = tier.dropRates
    val packBackdrop = rememberLayerBackdrop()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HexBackground)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
            ) {
                // Content + Sibling Liquid Glass top bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    // Backdrop source layer (scrollable pack showcase & odds)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(packBackdrop)
                            .background(
                                Brush.verticalGradient(
                                    listOf(tier.accentColor.copy(alpha = 0.22f), HexBackground, HexBackground)
                                )
                            )
                            .verticalScroll(rememberScrollState())
                            .padding(start = 20.dp, end = 20.dp, top = 66.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Large Hero Pack Art (10dp frame, no glass over art)
                        Box(
                            modifier = Modifier
                                .width(190.dp)
                                .aspectRatio(0.67f)
                                .shadow(
                                    elevation = 24.dp,
                                    shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                                    ambientColor = tier.accentColor,
                                    spotColor = tier.accentColor
                                )
                                .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                                .background(HexCharcoal)
                                .border(
                                    1.25.dp,
                                    tier.accentColor.copy(alpha = 0.65f),
                                    RoundedCornerShape(HexDeckTokens.TileCorner)
                                )
                                .padding(4.dp)
                        ) {
                            Image(
                                painter = painterResource(id = tier.artResId ?: PackOpeningConfig.PACK_TEXTURE_RES_ID),
                                contentDescription = tier.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Header info
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(label = "${tier.cardCount} Cards", color = MutedParchment)
                                StatusPill(label = tier.guaranteeText, color = tier.accentColor)
                            }
                            Text(
                                text = tier.title,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = PirataOneFontFamily,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = tier.tagline,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = TarnishedGold,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                            Text(
                                text = tier.description,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, lineHeight = 18.sp)
                            )
                        }

                        // Rarity Odds Breakdown Card (16dp panel)
                        val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(panelShape)
                                .background(HexSurface)
                                .border(1.dp, AntiqueBorder.copy(alpha = 0.6f), panelShape)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "RARITY DROP RATES",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TarnishedGold,
                                        letterSpacing = 1.2.sp
                                    )
                                )
                                Text(
                                    text = tier.poolFocus,
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                                )
                            }
                            Rarity.entries.forEach { rarity ->
                                val pct = if (rarity == Rarity.CURSED) AppConfig.CURSED_DROP_RATE_PERCENT else (rates[rarity] ?: 0.0)
                                val pctLabel = AppConfig.formatCompactRarityDropRate(rarity, tier.id)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = rarity.displayName,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = rarity.color,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        modifier = Modifier.width(76.dp)
                                    )
                                    LinearProgressIndicator(
                                        progress = { (pct / 100.0).toFloat().coerceIn(0f, 1f) },
                                        color = rarity.color,
                                        trackColor = HexBackground,
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                    )
                                    Text(
                                        text = pctLabel,
                                        textAlign = TextAlign.End,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        modifier = Modifier.widthIn(min = 48.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = HexBorder)
                            Text(
                                text = tier.oddsDisclosure,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                            )
                        }

                        if (tier.acceptsGems) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                                    .background(HexCharcoal)
                                    .border(
                                        1.dp,
                                        TarnishedGold.copy(alpha = 0.45f),
                                        RoundedCornerShape(HexDeckTokens.TileCorner)
                                    )
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = TarnishedGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Gem pricing disclosure: ${AppConfig.GEMS_PRICE_DISCLOSURE}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedParchment, fontSize = 11.sp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    // Sibling Liquid Glass Top Floating Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassFloatingIconButton(
                            backdrop = packBackdrop,
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            onClick = onDismiss,
                            modifier = Modifier.testTag("pack_detail_back_button")
                        )
                        Text(
                            text = "PACK DETAILS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MutedParchment,
                                letterSpacing = 1.4.sp
                            )
                        )
                        LiquidGlassFloatingIconButton(
                            backdrop = packBackdrop,
                            icon = Icons.Default.Info,
                            contentDescription = "Full drop rates and rules",
                            tint = TarnishedGold,
                            onClick = onShowFullRules,
                            modifier = Modifier.testTag("pack_detail_rules_icon")
                        )
                    }
                }

                // Sticky Purchase Footer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HexCharcoal)
                        .border(0.75.dp, HexBorder)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                tier.isGemsOnly -> "Gems not yet live"
                                canAfford -> "Ready to open"
                                else -> "Missing ${formatCount(missingAmount)} $currencyLabel"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = when {
                                    tier.isGemsOnly -> TarnishedGold
                                    canAfford -> SuccessEmerald
                                    else -> StatusDanger
                                },
                                fontWeight = FontWeight.Medium
                            )
                        )
                        if (!tier.isGemsOnly) {
                            Text(
                                text = "Balance: ${formatCount(balance)}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }
                    PrimaryActionButton(
                        text = when {
                            tier.isGemsOnly -> "${formatCount(tier.cost)} GEMS · COMING SOON"
                            catalogCount == 0 -> "AWAITING CATALOG"
                            canAfford -> "BUY & OPEN · ${formatCount(tier.cost)} $currencyLabel"
                            else -> "NEED ${formatCount(missingAmount)} $currencyLabel"
                        },
                        onClick = if (tier.isGemsOnly) onGemsClick else onBuy,
                        enabled = tier.isGemsOnly || canOpen,
                        icon = when {
                            tier.isGemsOnly -> Icons.Default.Schedule
                            !canAfford -> Icons.Default.Lock
                            tier.usesShards -> Icons.Default.Diamond
                            else -> Icons.Default.Style
                        },
                        containerColor = when {
                            tier.isGemsOnly -> HexSurface
                            tier.usesShards -> ShardViolet
                            else -> BloodRed
                        },
                        contentColor = if (tier.isGemsOnly) TarnishedGold else TextPrimary,
                        height = 52.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pack_detail_buy_button")
                    )
                    if (!tier.isGemsOnly && tier.gemCost != null) {
                        SecondaryActionButton(
                            text = "OR ${tier.gemCost} GEMS · COMING SOON",
                            onClick = onGemsClick,
                            borderColor = TarnishedGold.copy(alpha = 0.45f),
                            contentColor = TarnishedGold,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
