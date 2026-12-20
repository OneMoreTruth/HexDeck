package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.AppConfig
import com.example.model.HorrorCard
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.formatCount
import com.example.model.formatPackCountdown
import com.example.ui.components.CardTile
import com.example.ui.components.CollectionProgress
import com.example.ui.components.EmptyCollectionState
import com.example.ui.components.FeaturedPackCard
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.BurgundyContainer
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
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    recentPulls: List<HorrorCard>,
    dailyBonusAvailable: Boolean,
    onClaimDailyBonus: () -> Unit,
    onOpenPack: (PackTier, Boolean, Boolean) -> Unit,
    onInspectPack: (PackTier) -> Unit,
    onInspectCard: (HorrorCard) -> Unit,
    onNavigateCollection: () -> Unit,
    onNavigateMarket: () -> Unit,
    onNavigateBattles: () -> Unit,
    modifier: Modifier = Modifier,
    contentTopPadding: Dp = 14.dp,
    contentBottomPadding: Dp = 24.dp
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(player.lastTimedPackClaimAtMs) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val timedRemainingMs = player.timedFreePackRemainingMs(nowMs)
    val timedPackReady = timedRemainingMs == 0L
    val ownedUniqueCount = remember(collection, catalog) {
        catalog.count { (collection[it.id] ?: 0) > 0 }
    }
    val featuredPack = PackTier.BLOOD_MOON
    val canAffordFeatured = player.coins >= featuredPack.cost

    // Featured catalog highlights prioritize cards with bundled artwork & higher rarity
    val featuredCards = remember(catalog) {
        catalog
            .sortedWith(
                compareByDescending<HorrorCard> { it.artResId != null }
                    .thenByDescending { it.rarity.rank }
                    .thenByDescending { it.totalPower }
            )
            .take(8)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(
            start = HexDeckTokens.ScreenHorizontalPadding,
            end = HexDeckTokens.ScreenHorizontalPadding,
            top = contentTopPadding,
            bottom = contentBottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(HexDeckTokens.SectionSpacing)
    ) {
        // Editorial Greeting + Compact Collection Summary
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "WELCOME BACK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = AgedBrass,
                            letterSpacing = 1.4.sp
                        )
                    )
                    Text(
                        text = player.username.ifBlank { "Collector" },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = CinzelFontFamily,
                            color = TextPrimary
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(HexDeckTokens.CardCorner))
                        .background(HexSurface)
                        .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.CardCorner))
                        .clickable(onClick = onNavigateCollection)
                        .padding(14.dp)
                        .testTag("home_collection_progress_card")
                ) {
                    CollectionProgress(
                        ownedUnique = ownedUniqueCount,
                        totalCatalog = catalog.size
                    )
                }
            }
        }

        // Featured Booster Pack Hero Experience
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Featured Drop",
                    subtitle = "High-stakes guaranteed rarity slot",
                    actionLabel = "Market",
                    onAction = onNavigateMarket
                )
                FeaturedPackCard(
                    tier = featuredPack,
                    eyebrow = "FEATURED",
                    ctaLabel = if (canAffordFeatured) "OPEN" else "VIEW PACK",
                    secondaryLabel = "ALL PACKS",
                    onInspect = { onInspectPack(featuredPack) },
                    onPrimaryAction = {
                        if (canAffordFeatured) onOpenPack(featuredPack, false, false)
                        else onInspectPack(featuredPack)
                    },
                    onSecondaryAction = onNavigateMarket,
                    testTag = "home_featured_pack"
                )
            }
        }

        // Quick Access 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Quick Access")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessTile(
                            title = "My Collection",
                            subtitle = "$ownedUniqueCount cards owned",
                            icon = Icons.Default.CollectionsBookmark,
                            accent = AgedBrass,
                            onClick = onNavigateCollection,
                            modifier = Modifier.weight(1f).testTag("home_quick_collection")
                        )
                        QuickAccessTile(
                            title = "Open Packs",
                            subtitle = if (player.freePacks > 0) "${player.freePacks} starter ready" else if (timedPackReady) "Free pack ready" else "Browse packs",
                            icon = Icons.Default.Style,
                            accent = DeepBurgundy,
                            onClick = {
                                when {
                                    player.freePacks > 0 -> onOpenPack(PackTier.STANDARD, true, false)
                                    timedPackReady -> onOpenPack(PackTier.STANDARD, false, true)
                                    else -> onNavigateMarket()
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("home_quick_packs")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessTile(
                            title = "Battles",
                            subtitle = "${player.wins}W · ${player.losses}L",
                            icon = Icons.Default.Shield,
                            accent = Rarity.RARE.color,
                            onClick = onNavigateBattles,
                            modifier = Modifier.weight(1f).testTag("home_quick_battles")
                        )
                        QuickAccessTile(
                            title = "Marketplace",
                            subtitle = "${PackTier.entries.size} packs & trades",
                            icon = Icons.Default.Storefront,
                            accent = AntiqueBronze,
                            onClick = onNavigateMarket,
                            modifier = Modifier.weight(1f).testTag("home_quick_market")
                        )
                    }
                }
            }
        }

        // Daily Rewards & 4-Hour Free Pack Drop
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Daily Rewards")

                // Daily Tribute Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                        .background(
                            Brush.horizontalGradient(
                                if (dailyBonusAvailable) listOf(BurgundyContainer.copy(alpha = 0.65f), HexSurface)
                                else listOf(HexSurface, HexCharcoal)
                            )
                        )
                        .border(
                            1.dp,
                            if (dailyBonusAvailable) AgedBrass.copy(alpha = 0.65f) else HexBorder,
                            RoundedCornerShape(HexDeckTokens.LargeCardCorner)
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (dailyBonusAvailable) AgedBrass.copy(alpha = 0.16f) else HexBackground)
                            .border(
                                1.dp,
                                if (dailyBonusAvailable) AgedBrass.copy(alpha = 0.55f) else HexBorder,
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (dailyBonusAvailable) Icons.Default.CardGiftcard else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (dailyBonusAvailable) AgedBrass else SuccessEmerald,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Daily Crypt Tribute",
                            style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                        )
                        Text(
                            text = if (dailyBonusAvailable) {
                                "Ready · +${formatCount(AppConfig.DAILY_LOGIN_REWARD_COINS)} Coins"
                            } else {
                                "Claimed today · Come back tomorrow"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (dailyBonusAvailable) AgedBrass else TextSecondary
                            )
                        )
                    }
                    if (dailyBonusAvailable) {
                        PrimaryActionButton(
                            text = "CLAIM",
                            onClick = onClaimDailyBonus,
                            containerColor = AntiqueBronze,
                            contentColor = HexBackground,
                            modifier = Modifier.testTag("home_claim_daily_bonus")
                        )
                    } else {
                        StatusPill(label = "Claimed", color = SuccessEmerald)
                    }
                }

                // 4-Hour Free Pack Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                        .background(HexSurface)
                        .border(
                            1.dp,
                            if (timedPackReady || player.freePacks > 0) AntiqueBronze.copy(alpha = 0.55f) else HexBorder,
                            RoundedCornerShape(HexDeckTokens.LargeCardCorner)
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(HexBackground)
                            .border(1.dp, HexBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (timedPackReady || player.freePacks > 0) Icons.Default.MonetizationOn else Icons.Default.Schedule,
                            contentDescription = null,
                            tint = if (timedPackReady || player.freePacks > 0) AgedBrass else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (player.freePacks > 0) "Starter Crypt Pack" else "4-Hour Free Pack",
                            style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                        )
                        Text(
                            text = when {
                                player.freePacks > 0 -> "${player.freePacks} starter pack${if (player.freePacks == 1) "" else "s"} ready to rip"
                                timedPackReady -> "Ready to open · Standard Crypt (5 cards)"
                                else -> "Next pack in ${formatPackCountdown(timedRemainingMs)}"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (timedPackReady || player.freePacks > 0) SuccessEmerald else TextSecondary
                            )
                        )
                    }
                    if (player.freePacks > 0 || timedPackReady) {
                        PrimaryActionButton(
                            text = "OPEN",
                            onClick = {
                                if (player.freePacks > 0) onOpenPack(PackTier.STANDARD, true, false)
                                else onOpenPack(PackTier.STANDARD, false, true)
                            },
                            containerColor = DeepBurgundy,
                            modifier = Modifier.testTag("home_open_free_pack")
                        )
                    } else {
                        StatusPill(label = "Cooling", color = TextMuted)
                    }
                }
            }
        }

        // Recently Collected Horizontal Rail (real session pulls only)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Recently Collected",
                    subtitle = if (recentPulls.isEmpty()) "Open a pack to reveal new pulls here" else "${recentPulls.size} recent discoveries",
                    actionLabel = "View Vault",
                    onAction = onNavigateCollection
                )
                if (recentPulls.isEmpty()) {
                    EmptyCollectionState(
                        title = "No recent pulls yet",
                        subtitle = "Rip a free or marketplace booster pack to populate your latest finds.",
                        icon = Icons.Default.Style,
                        actionLabel = "BROWSE PACKS",
                        onAction = onNavigateMarket
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(recentPulls, key = { it.id }) { card ->
                            CardTile(
                                card = card,
                                cardIndex = card.cardNumber.takeIf { it > 0 },
                                isOwned = true,
                                ownedCount = collection[card.id] ?: 1,
                                isNew = (collection[card.id] ?: 0) == 1,
                                onClick = { onInspectCard(card) },
                                modifier = Modifier.width(136.dp)
                            )
                        }
                    }
                }
            }
        }

        // Featured Archive Cards Highlight
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Featured Archive",
                    subtitle = "Signature entities in the ${catalog.size}-card catalog",
                    actionLabel = "See All",
                    onAction = onNavigateCollection
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(featuredCards, key = { it.id }) { card ->
                        val ownedQty = collection[card.id] ?: 0
                        CardTile(
                            card = card,
                            cardIndex = card.cardNumber.takeIf { it > 0 },
                            isOwned = ownedQty > 0,
                            ownedCount = ownedQty,
                            onClick = { onInspectCard(card) },
                            modifier = Modifier.width(136.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(HexDeckTokens.CardCorner)
    Column(
        modifier = modifier
            .clip(shape)
            .background(HexSurface)
            .border(1.dp, HexBorder, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(0.75.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (accent == DeepBurgundy) MutedParchment else accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
            )
            Text(
                text = subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    fontSize = 10.5.sp
                )
            )
        }
    }
}
