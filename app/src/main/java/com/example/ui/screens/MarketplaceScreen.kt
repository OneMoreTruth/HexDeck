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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.AppConfig
import com.example.model.FriendBinderState
import com.example.model.FriendGift
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.GiftDraft
import com.example.model.HorrorCard
import com.example.model.MarketSubTab
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.TradeDraft
import com.example.model.TradeHistoryEntry
import com.example.model.TradeListing
import com.example.model.formatCount
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.components.BoosterPackTile
import com.example.ui.components.FeaturedPackCard
import com.example.ui.components.FitButtonText
import com.example.ui.components.GemsComingSoonDialog
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.PackDetailScreen
import com.example.ui.components.PackDropRatesDialog
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class MarketFilter(val label: String) {
    ALL("All Packs"),
    COINS("Coins"),
    SHARDS("Shards"),
    GEMS("Gems (Soon)"),
    PREMIUM("High Odds")
}

@Composable
fun MarketplaceScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    trades: List<TradeListing>,
    friends: List<FriendProfile>,
    friendRequests: List<FriendRequest>,
    tradeHistory: List<TradeHistoryEntry>,
    activeSubTab: MarketSubTab,
    onSelectSubTab: (MarketSubTab) -> Unit,
    onBuyPack: (PackTier) -> Unit,
    onAcceptTrade: (String) -> Unit,
    onDeclineTrade: (String) -> Unit = {},
    onCancelTrade: (String) -> Unit,
    onCreateTrade: (String, String?, Int?, String?, () -> Unit) -> Unit,
    onSendFriendRequest: (String) -> Unit,
    onRespondToFriendRequest: (String, Boolean) -> Unit,
    onBlockFriend: (String) -> Unit,
    onOpenFriendsInProfile: () -> Unit,
    wishlist: Set<String> = emptySet(),
    tradeDraft: TradeDraft? = null,
    onClearTradeDraft: () -> Unit = {},
    onOpenFriendBinder: (FriendProfile) -> Unit = {},
    friendGifts: List<FriendGift> = emptyList(),
    giftDraft: GiftDraft? = null,
    tradeTargetBinder: FriendBinderState? = null,
    onLoadTradeTargetBinder: (FriendProfile?) -> Unit = {},
    onClearGiftDraft: () -> Unit = {},
    onSendCardGift: (String, String, String?, () -> Unit) -> Unit = { _, _, _, _ -> },
    onSendCoinGift: (String, Int, String?, () -> Unit) -> Unit = { _, _, _, _ -> },
    onClaimFriendGift: (String) -> Unit = {},
    onCancelFriendGift: (String) -> Unit = {},
    contentBottomPadding: Dp = 0.dp,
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
            MarketFilter.PREMIUM -> listOf(
                PackTier.BLOOD_MOON,
                PackTier.BONE_BRASS_RELIQUARY,
                PackTier.CURSED_FOIL_BUNDLE
            )
        }
    }
    val pairedRows = remember(filteredPacks) { filteredPacks.chunked(2) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("marketplace_screen")
    ) {
        // Header + Gothic Segmented Packs / Friend Trades Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HexCharcoal)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Marketplace",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = PirataOneFontFamily,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Coins: ${formatCount(player.coins)} · Shards: ${formatCount(player.shards)}",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(HexDeckTokens.ButtonCorner))
                        .background(HexBackground)
                        .border(1.dp, TarnishedGold.copy(alpha = 0.5f), RoundedCornerShape(HexDeckTokens.ButtonCorner))
                        .clickable(role = Role.Button) { showGemsComingSoon = true }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("market_gems_coming_soon_chip"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = TarnishedGold, modifier = Modifier.size(13.dp))
                    FitButtonText(
                        text = "GEMS · SOON",
                        style = MaterialTheme.typography.labelSmall.copy(color = TarnishedGold, fontSize = 9.sp),
                        minFontSize = 7.5.sp
                    )
                }
            }

            // Gothic Segmented Tab Strip (10dp frame, 6dp blood-red active pill)
            val segmentOuter = RoundedCornerShape(HexDeckTokens.TileCorner)
            val segmentInner = RoundedCornerShape(HexDeckTokens.ButtonCorner)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(segmentOuter)
                    .background(HexBackground)
                    .border(1.dp, AntiqueBorder.copy(alpha = 0.7f), segmentOuter)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MarketSubTab.entries.forEach { tab ->
                    val selected = activeSubTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .minimumInteractiveComponentSize()
                            .clip(segmentInner)
                            .background(if (selected) BloodRed else HexBackground)
                            .then(
                                if (selected) {
                                    Modifier.border(0.9.dp, BrightCrimson.copy(alpha = 0.55f), segmentInner)
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(role = Role.Tab) { onSelectSubTab(tab) }
                            .padding(horizontal = 8.dp)
                            .testTag("market_subtab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        val activeTradesAndGiftsCount = trades.count { it.status == "ACTIVE" } +
                            friendGifts.count { it.status == "PENDING" }
                        FitButtonText(
                            text = if (tab == MarketSubTab.TRADES && activeTradesAndGiftsCount > 0) {
                                "TRADES & GIFTS ($activeTradesAndGiftsCount)"
                            } else if (tab == MarketSubTab.TRADES) {
                                "TRADES & GIFTS"
                            } else tab.label.uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 11.sp,
                                color = if (selected) TextPrimary else TextSecondary,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                letterSpacing = 0.8.sp
                            )
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = HexBorder, thickness = 0.75.dp)

        if (activeSubTab == MarketSubTab.TRADES) {
            TradeScreen(
                player = player,
                catalog = catalog,
                collection = collection,
                trades = trades,
                friends = friends,
                friendRequests = friendRequests,
                tradeHistory = tradeHistory,
                onAcceptTrade = onAcceptTrade,
                onDeclineTrade = onDeclineTrade,
                onCancelTrade = onCancelTrade,
                onCreateTrade = onCreateTrade,
                onSendFriendRequest = onSendFriendRequest,
                onRespondToFriendRequest = onRespondToFriendRequest,
                onBlockFriend = onBlockFriend,
                onOpenFriends = onOpenFriendsInProfile,
                wishlist = wishlist,
                tradeDraft = tradeDraft,
                onClearTradeDraft = onClearTradeDraft,
                onOpenFriendBinder = onOpenFriendBinder,
                friendGifts = friendGifts,
                giftDraft = giftDraft,
                tradeTargetBinder = tradeTargetBinder,
                onLoadTradeTargetBinder = onLoadTradeTargetBinder,
                onClearGiftDraft = onClearGiftDraft,
                onSendCardGift = onSendCardGift,
                onSendCoinGift = onSendCoinGift,
                onClaimFriendGift = onClaimFriendGift,
                onCancelFriendGift = onCancelFriendGift,
                contentBottomPadding = contentBottomPadding,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = HexDeckTokens.ScreenHorizontalPadding,
                    end = HexDeckTokens.ScreenHorizontalPadding,
                    top = 14.dp,
                    bottom = 24.dp + contentBottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Featured Pack (Cursed Foil Bundle — honest Gem disclosure)
                item {
                    FeaturedPackCard(
                        tier = PackTier.CURSED_FOIL_BUNDLE,
                        eyebrow = "COLLECTOR",
                        ctaLabel = "GEMS SOON",
                        secondaryLabel = "RATES",
                        onInspect = { inspectedPack = PackTier.CURSED_FOIL_BUNDLE },
                        onPrimaryAction = { showGemsComingSoon = true },
                        onSecondaryAction = { dropRatesPack = PackTier.CURSED_FOIL_BUNDLE },
                        testTag = "market_featured_banner"
                    )
                }

                // Filter Chips (6dp gothic corners, blood red selected)
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MarketFilter.entries) { filter ->
                            val selected = activeFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { activeFilter = filter },
                                shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                                label = {
                                    Text(
                                        text = filter.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = HexSurface,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = BloodRed,
                                    selectedLabelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = HexBorder,
                                    selectedBorderColor = BrightCrimson.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier.testTag("market_filter_${filter.name.lowercase()}")
                            )
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Booster Packs",
                        subtitle = "${filteredPacks.size} available · Tap any pack for full odds"
                    )
                }

                // Tiered 2-Column Pack Grid
                items(pairedRows) { rowPacks ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowPacks.forEach { tier ->
                            BoosterPackTile(
                                tier = tier,
                                player = player,
                                catalogCount = catalog.size,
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
                    val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(panelShape)
                            .background(HexSurface)
                            .border(1.dp, AntiqueBorder.copy(alpha = 0.55f), panelShape)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = TarnishedGold, modifier = Modifier.size(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Store Transparency",
                                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                            )
                            Text(
                                text = "Earn ~1–2 Standard Crypt Packs per day from Battles (+${AppConfig.BATTLE_WIN_COINS} Hunter / +${AppConfig.BATTLE_PVP_WIN_COINS} PvP win) and the Daily Tribute (+${AppConfig.DAILY_LOGIN_REWARD_COINS} Coins). Duplicates can only be burned for Soul Shards to buy packs. Gems are coming soon (${AppConfig.GEMS_PRICE_DISCLOSURE.lowercase()}).",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }

    inspectedPack?.let { tier ->
        PackDetailScreen(
            tier = tier,
            player = player,
            catalogCount = catalog.size,
            onDismiss = { inspectedPack = null },
            onShowFullRules = { dropRatesPack = tier },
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
