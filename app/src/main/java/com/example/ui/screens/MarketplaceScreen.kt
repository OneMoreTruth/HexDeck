package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.components.GemsComingSoonDialog
import com.example.ui.components.PackDropRatesDialog
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.Obsidian
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.ZincBorder

private enum class MarketFilter(val label: String) {
    ALL("All Packs"),
    COINS("Coins"),
    SHARDS("Shards"),
    GEMS("Gems (Soon)"),
    HIGH_ODDS("High Odds")
}

@Composable
fun MarketplaceScreen(
    player: PlayerProfile,
    catalogCount: Int,
    onBuyPack: (PackTier) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableStateOf(MarketFilter.ALL) }
    var inspectedPack by remember { mutableStateOf<PackTier?>(null) }
    var dropRatesPack by remember { mutableStateOf<PackTier?>(null) }
    var showGemsComingSoon by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    val filteredPacks = remember(activeFilter) {
        when (activeFilter) {
            MarketFilter.ALL -> PackTier.entries
            MarketFilter.COINS -> PackTier.entries.filter { !it.usesShards && !it.isGemsOnly }
            MarketFilter.SHARDS -> PackTier.entries.filter { it.usesShards }
            MarketFilter.GEMS -> PackTier.entries.filter { it.acceptsGems }
            MarketFilter.HIGH_ODDS -> listOf(
                PackTier.BLOOD_MOON,
                PackTier.BONE_BRASS_RELIQUARY,
                PackTier.CURSED_FOIL_BUNDLE
            )
        }
    }

    val pairedRows = remember(filteredPacks) { filteredPacks.chunked(2) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("marketplace_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Gems status pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = RarityLegendaryGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text("Marketplace", style = MaterialTheme.typography.displayMedium)
                    }
                    Text(
                        text = "Coins: ${formatCount(player.coins)} · Shards: ${formatCount(player.shards)}",
                        style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CryptSurface)
                        .border(1.dp, CoinGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable { showGemsComingSoon = true }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("market_gems_coming_soon_chip"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CoinGold, modifier = Modifier.size(14.dp))
                    Text(
                        text = "GEMS · SOON",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CoinGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    )
                }
            }
        }

        // Featured Showcase Card (Cursed Foil Bundle — honest Gem disclosure, no fake discounts)
        item {
            FeaturedPackBanner(
                tier = PackTier.CURSED_FOIL_BUNDLE,
                onInspect = { inspectedPack = PackTier.CURSED_FOIL_BUNDLE },
                onShowDropRates = { dropRatesPack = PackTier.CURSED_FOIL_BUNDLE },
                onGemsClick = { showGemsComingSoon = true }
            )
        }

        // Filter Chips
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MarketFilter.entries) { filter ->
                    val selected = activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { activeFilter = filter },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CryptSurface,
                            labelColor = AshGray,
                            selectedContainerColor = CrimsonPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = BoneWhite
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ZincBorder,
                            selectedBorderColor = CrimsonPrimary
                        ),
                        modifier = Modifier.testTag("market_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        // 2-Column Pack Grid
        items(pairedRows) { rowPacks ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowPacks.forEach { tier ->
                    MarketplacePackCard(
                        tier = tier,
                        player = player,
                        catalogCount = catalogCount,
                        onInspect = { inspectedPack = tier },
                        onShowDropRates = { dropRatesPack = tier },
                        onBuy = {
                            if (tier.isGemsOnly) {
                                showGemsComingSoon = true
                            } else {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onBuyPack(tier)
                            }
                        },
                        onGemsClick = { showGemsComingSoon = true },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowPacks.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Economy Transparency Footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CryptSurface)
                    .border(1.dp, ZincBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = RarityLegendaryGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Store Transparency",
                        style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite, fontWeight = FontWeight.Bold)
                    )
                }
                Text(
                    text = "Earn ~1–2 Standard Crypt Packs per day from Battle Arena clashes (+${AppConfig.BATTLE_WIN_COINS} Hunter / +${AppConfig.BATTLE_PVP_WIN_COINS} PvP win) and the Daily Crypt Tribute (+${AppConfig.DAILY_LOGIN_REWARD_COINS} Coins). Gems are not live yet — ${AppConfig.GEMS_PRICE_DISCLOSURE.lowercase()}.",
                    style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 11.sp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    inspectedPack?.let { tier ->
        PackDetailDialog(
            tier = tier,
            player = player,
            catalogCount = catalogCount,
            onDismiss = { inspectedPack = null },
            onShowDropRates = { dropRatesPack = tier },
            onBuy = {
                inspectedPack = null
                if (tier.isGemsOnly) {
                    showGemsComingSoon = true
                } else {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onBuyPack(tier)
                }
            },
            onGemsClick = {
                inspectedPack = null
                showGemsComingSoon = true
            }
        )
    }

    dropRatesPack?.let { tier ->
        PackDropRatesDialog(tier = tier, onDismiss = { dropRatesPack = null })
    }

    if (showGemsComingSoon) {
        GemsComingSoonDialog(onDismiss = { showGemsComingSoon = false })
    }
}

@Composable
private fun FeaturedPackBanner(
    tier: PackTier,
    onInspect: () -> Unit,
    onShowDropRates: () -> Unit,
    onGemsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF281236), CryptSurface, Color(0xFF261A08))
                )
            )
            .border(1.5.dp, tier.accentColor.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
            .clickable(onClick = onInspect)
            .padding(14.dp)
            .testTag("market_featured_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .width(92.dp)
                .aspectRatio(0.67f)
                .rotate(-2f)
                .shadow(16.dp, RoundedCornerShape(10.dp), ambientColor = tier.accentColor, spotColor = tier.accentColor)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, tier.accentColor.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
        ) {
            Image(
                painter = painterResource(id = tier.artResId ?: PackOpeningConfig.PACK_TEXTURE_RES_ID),
                contentDescription = tier.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(tier.accentColor.copy(alpha = 0.2f))
                        .border(0.75.dp, tier.accentColor.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${tier.cost} GEMS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = tier.accentColor,
                            fontSize = 8.sp,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Text(
                    text = "COMING SOON",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = AshGray,
                        fontSize = 8.sp,
                        letterSpacing = 0.8.sp
                    )
                )
            }
            Text(
                text = tier.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = CinzelFontFamily,
                    color = BoneWhite
                ),
                maxLines = 2
            )
            Text(
                text = "${tier.cardCount} cards · +${AppConfig.CURSED_FOIL_DUP_SHARD_BONUS} dup Shards · ${AppConfig.GEMS_PRICE_DISCLOSURE}",
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 10.sp),
                maxLines = 2
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onShowDropRates,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("market_featured_drop_rates")
                ) {
                    Text(
                        text = "RATES",
                        style = MaterialTheme.typography.labelSmall.copy(color = BoneWhite, fontSize = 10.sp),
                        maxLines = 1
                    )
                }
                Button(
                    onClick = onGemsClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF27272A),
                        contentColor = CoinGold
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("market_featured_buy_button")
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = CoinGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "GEMS SOON",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CoinGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MarketplacePackCard(
    tier: PackTier,
    player: PlayerProfile,
    catalogCount: Int,
    onInspect: () -> Unit,
    onShowDropRates: () -> Unit,
    onBuy: () -> Unit,
    onGemsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
        PackTier.BONE_BRASS_RELIQUARY -> "HIGH ODDS"
        PackTier.CURSED_FOIL_BUNDLE -> "GEMS SOON"
        PackTier.FOUND_FOOTAGE, PackTier.OLD_WORLD_FOLIO -> "BIAS"
        PackTier.GRAVEYARD_SHIFT -> "COMBAT"
        PackTier.STANDARD -> "BASE"
    }
    val affordabilityText = when {
        tier.isGemsOnly -> "Gems coming soon"
        canAfford -> "Ready to unlock"
        tier.usesShards -> "Missing ${formatCount(missingAmount)} Shards"
        else -> "Missing ${formatCount(missingAmount)} Coins"
    }
    val affordabilityColor = when {
        tier.isGemsOnly -> CoinGold
        canAfford -> SuccessEmerald
        else -> CrimsonPrimary
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianElevated)
            .border(1.dp, tier.accentColor.copy(alpha = if (canAfford) 0.65f else 0.35f), RoundedCornerShape(16.dp))
            .clickable(onClick = onInspect)
            .padding(10.dp)
            .testTag("market_pack_card_${tier.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(10.dp))
                .background(Obsidian)
                .border(1.dp, tier.accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
        ) {
            Image(
                painter = painterResource(id = tier.artResId ?: PackOpeningConfig.PACK_TEXTURE_RES_ID),
                contentDescription = tier.title,
                contentScale = ContentScale.Crop,
                alpha = if (canAfford || tier.isGemsOnly) 1f else 0.72f,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Obsidian.copy(alpha = 0.88f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${tier.cardCount} CARDS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = BoneWhite,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(tier.accentColor.copy(alpha = 0.92f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (tier == PackTier.BLOOD_MOON || tier == PackTier.BONE_BRASS_RELIQUARY) BoneWhite else Obsidian,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = tier.shortTitle(),
            style = MaterialTheme.typography.titleSmall.copy(
                color = BoneWhite,
                fontFamily = CinzelFontFamily,
                fontSize = 12.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Clear affordability / missing amount line
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = when {
                    tier.isGemsOnly -> Icons.Default.Schedule
                    canAfford -> Icons.Default.CheckCircle
                    else -> Icons.Default.Lock
                },
                contentDescription = null,
                tint = affordabilityColor,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = affordabilityText,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = affordabilityColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Primary buy / coming soon CTA
        Button(
            onClick = onBuy,
            enabled = tier.isGemsOnly || canOpen,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = when {
                    tier.isGemsOnly -> Color(0xFF27272A)
                    tier.usesShards -> ShardViolet
                    else -> CrimsonPrimary
                },
                contentColor = if (tier.isGemsOnly) CoinGold else BoneWhite,
                disabledContainerColor = Color(0xFF27272A),
                disabledContentColor = AshGray
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("market_buy_${tier.id}")
        ) {
            Icon(
                imageVector = when {
                    tier.isGemsOnly -> Icons.Default.AutoAwesome
                    !canAfford -> Icons.Default.Lock
                    tier.usesShards -> Icons.Default.Diamond
                    else -> Icons.Default.MonetizationOn
                },
                contentDescription = null,
                tint = when {
                    tier.isGemsOnly -> CoinGold
                    canOpen && tier.usesShards -> BoneWhite
                    canOpen -> CoinGold
                    else -> AshGray
                },
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${formatCount(tier.cost)} $currencyUnit",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = when {
                        tier.isGemsOnly -> CoinGold
                        canOpen -> BoneWhite
                        else -> AshGray
                    },
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }

        // Optional dual-currency Gems badge for Bone & Brass Reliquary
        if (!tier.isGemsOnly && tier.gemCost != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "or ${tier.gemCost} Gems (Soon)",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = CoinGold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onGemsClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("market_gems_alt_${tier.id}")
            )
        }

        // Dedicated per-pack Drop Rates transparency button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onShowDropRates)
                .padding(vertical = 8.dp)
                .testTag("market_drop_rates_${tier.id}"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Info, contentDescription = "View drop rates for ${tier.title}", tint = AshGray, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "DROP RATES",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = AshGray,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun PackDetailDialog(
    tier: PackTier,
    player: PlayerProfile,
    catalogCount: Int,
    onDismiss: () -> Unit,
    onShowDropRates: () -> Unit,
    onBuy: () -> Unit,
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(tier.accentColor.copy(alpha = 0.16f), CryptSurface, ObsidianElevated)
                    )
                )
                .border(1.5.dp, tier.accentColor.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tier.guaranteeText.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = tier.accentColor,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("market_detail_close")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close pack details", tint = AshGray)
                }
            }

            Box(
                modifier = Modifier
                    .width(148.dp)
                    .aspectRatio(0.67f)
                    .shadow(20.dp, RoundedCornerShape(14.dp), ambientColor = tier.accentColor, spotColor = tier.accentColor)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, tier.accentColor.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = tier.artResId ?: PackOpeningConfig.PACK_TEXTURE_RES_ID),
                    contentDescription = tier.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Text(
                text = tier.title,
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = CinzelFontFamily, color = BoneWhite),
                textAlign = TextAlign.Center
            )
            Text(
                text = tier.tagline,
                style = MaterialTheme.typography.bodyMedium.copy(color = tier.accentColor, fontWeight = FontWeight.Medium),
                textAlign = TextAlign.Center
            )
            Text(
                text = tier.description,
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray),
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Rarity.entries.forEach { rarity ->
                    val pct = rates[rarity] ?: 0.0
                    val rateLabel = if (pct % 1.0 == 0.0) "${pct.toInt()}%" else "$pct%"
                    MarketOddsPill(rarity.shortCode, rateLabel, rarity.color, Modifier.weight(1f))
                }
            }

            Text(
                text = tier.oddsDisclosure,
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 11.sp),
                textAlign = TextAlign.Center
            )

            if (tier.acceptsGems) {
                Text(
                    text = "Gem disclosure: ${AppConfig.GEMS_PRICE_DISCLOSURE}",
                    style = MaterialTheme.typography.labelSmall.copy(color = CoinGold, fontSize = 10.sp),
                    textAlign = TextAlign.Center
                )
            }

            OutlinedButton(
                onClick = onShowDropRates,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = BoneWhite)
                Spacer(modifier = Modifier.width(6.dp))
                Text("FULL DROP RATES & SHARD RULES", style = MaterialTheme.typography.labelLarge.copy(color = BoneWhite, fontSize = 11.sp))
            }

            Button(
                onClick = onBuy,
                enabled = tier.isGemsOnly || canOpen,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        tier.isGemsOnly -> Color(0xFF27272A)
                        tier.usesShards -> ShardViolet
                        else -> CrimsonPrimary
                    },
                    contentColor = if (tier.isGemsOnly) CoinGold else BoneWhite,
                    disabledContainerColor = Color(0xFF27272A),
                    disabledContentColor = AshGray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("market_detail_buy_button")
            ) {
                Icon(
                    imageVector = when {
                        tier.isGemsOnly -> Icons.Default.AutoAwesome
                        !canAfford -> Icons.Default.Lock
                        tier.usesShards -> Icons.Default.Diamond
                        else -> Icons.Default.Style
                    },
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        tier.isGemsOnly -> "${formatCount(tier.cost)} GEMS · COMING SOON"
                        catalogCount == 0 -> "AWAITING CARD CATALOG"
                        canAfford -> "BUY & RIP · ${formatCount(tier.cost)} $currencyLabel"
                        else -> "MISSING ${formatCount(missingAmount)} $currencyLabel"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = when {
                            tier.isGemsOnly -> CoinGold
                            canOpen -> BoneWhite
                            else -> AshGray
                        }
                    )
                )
            }

            if (!tier.isGemsOnly && tier.gemCost != null) {
                OutlinedButton(
                    onClick = onGemsClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = "OR ${tier.gemCost} GEMS · COMING SOON",
                        style = MaterialTheme.typography.labelLarge.copy(color = CoinGold, fontSize = 11.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MarketOddsPill(label: String, rate: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Obsidian.copy(alpha = 0.72f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(color = color, fontSize = 8.sp))
        Text(rate, style = MaterialTheme.typography.labelMedium.copy(color = BoneWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp))
    }
}
