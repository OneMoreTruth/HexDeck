package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import com.example.ui.components.FastDrawableImage
import com.example.ui.components.GemsComingSoonDialog
import com.example.ui.components.GlassGroupedList
import com.example.ui.components.GlassHeader
import com.example.ui.components.GlassListRow
import com.example.ui.components.GlassSectionHeading
import com.example.ui.components.LocalGlassTint
import com.example.ui.components.LocalHazeState
import com.example.ui.components.PackDetailScreen
import com.example.ui.components.PackDropRatesDialog
import com.example.ui.components.Segmented
import com.example.ui.components.glass
import com.example.ui.theme.TextSecondary

private enum class MarketCurrencyFilter(val label: String) {
    ALL("All"),
    COINS("Coins"),
    SHARDS("Shards"),
    GEMS("Gems")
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
    onProfileClick: () -> Unit = onOpenFriendsInProfile,
    profileBadgeCount: Int = 0,
    contentBottomPadding: Dp = 120.dp,
    modifier: Modifier = Modifier
) {
    val haze = LocalHazeState.current
    val tint = LocalGlassTint.current
    val haptics = LocalHapticFeedback.current

    var activeFilter by remember { mutableStateOf(MarketCurrencyFilter.ALL) }
    var inspectedPack by remember { mutableStateOf<PackTier?>(null) }
    var dropRatesPack by remember { mutableStateOf<PackTier?>(null) }
    var showGemsComingSoon by remember { mutableStateOf(false) }

    val pendingTradeAndGiftCount = remember(trades, friendGifts) {
        trades.count { !it.isMine && it.status == "ACTIVE" } +
            friendGifts.count { !it.isMine && it.status == "PENDING" }
    }

    val filteredPacks = remember(activeFilter) {
        when (activeFilter) {
            MarketCurrencyFilter.ALL -> PackTier.entries
            MarketCurrencyFilter.COINS -> PackTier.entries.filter { !it.usesShards && !it.isGemsOnly }
            MarketCurrencyFilter.SHARDS -> PackTier.entries.filter { it.usesShards }
            MarketCurrencyFilter.GEMS -> PackTier.entries.filter { it.acceptsGems }
        }
    }
    val pairedRows = remember(filteredPacks) { filteredPacks.chunked(2) }

    val packsTabLabel = "Packs"
    val tradesTabLabel = if (pendingTradeAndGiftCount > 0) {
        "Trades & Gifts ($pendingTradeAndGiftCount)"
    } else {
        "Trades & Gifts"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("marketplace_screen")
    ) {
        // Header + Packs / Trades & Gifts switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassHeader(
                title = "Market",
                coins = player.coins,
                shards = player.shards,
                username = player.username,
                profileBadgeCount = profileBadgeCount,
                onProfileClick = onProfileClick
            )

            Segmented(
                options = listOf(packsTabLabel, tradesTabLabel),
                selected = if (activeSubTab == MarketSubTab.PACKS) packsTabLabel else tradesTabLabel,
                haze = haze,
                tint = tint,
                onSelect = { label ->
                    onSelectSubTab(
                        if (label == packsTabLabel) MarketSubTab.PACKS else MarketSubTab.TRADES
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (activeSubTab == MarketSubTab.TRADES) {
            TradeScreen(
                player = player,
                catalog = catalog,
                collection = collection,
                wishlist = wishlist,
                trades = trades,
                friends = friends,
                friendRequests = friendRequests,
                tradeHistory = tradeHistory,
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
                onAcceptTrade = onAcceptTrade,
                onDeclineTrade = onDeclineTrade,
                onCancelTrade = onCancelTrade,
                onCreateTrade = onCreateTrade,
                onSendFriendRequest = onSendFriendRequest,
                onRespondToFriendRequest = onRespondToFriendRequest,
                onBlockFriend = onBlockFriend,
                contentBottomPadding = contentBottomPadding,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("market_packs_list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 2.dp,
                    bottom = contentBottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "market_currency_filter") {
                    Segmented(
                        options = MarketCurrencyFilter.entries.map { it.label },
                        selected = activeFilter.label,
                        haze = haze,
                        tint = tint,
                        onSelect = { label ->
                            MarketCurrencyFilter.entries.firstOrNull { it.label == label }?.let {
                                activeFilter = it
                            }
                        }
                    )
                }

                items(
                    items = pairedRows,
                    key = { row -> "pack_row_${row.first().id}" },
                    contentType = { "pack_row" }
                ) { rowPacks ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowPacks.forEach { tier ->
                            GlassPackTile(
                                tier = tier,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    inspectedPack = tier
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowPacks.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                item(key = "market_odds_info") {
                    Column {
                        GlassSectionHeading(title = "Odds & details")
                        GlassGroupedList(haze = haze, tint = tint) {
                            GlassListRow(
                                title = "Standard Crypt drop rates",
                                trailingText = "View odds",
                                showDividerAbove = false,
                                onClick = { dropRatesPack = PackTier.STANDARD },
                                modifier = Modifier.testTag("market_odds_standard")
                            )
                            GlassListRow(
                                title = "Blood Moon drop rates",
                                trailingText = "1+ Rare+",
                                showDividerAbove = true,
                                onClick = { dropRatesPack = PackTier.BLOOD_MOON },
                                modifier = Modifier.testTag("market_odds_blood_moon")
                            )
                            GlassListRow(
                                title = "Gems currency",
                                trailingText = "Coming soon",
                                showDividerAbove = true,
                                onClick = { showGemsComingSoon = true },
                                modifier = Modifier.testTag("market_gems_info")
                            )
                        }
                    }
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
                onBuyPack(tier)
            },
            onGemsClick = {
                inspectedPack = null
                showGemsComingSoon = true
            }
        )
    }

    dropRatesPack?.let { tier ->
        PackDropRatesDialog(
            tier = tier,
            onDismiss = { dropRatesPack = null }
        )
    }

    if (showGemsComingSoon) {
        GemsComingSoonDialog(onDismiss = { showGemsComingSoon = false })
    }
}

@Composable
private fun GlassPackTile(
    tier: PackTier,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haze = LocalHazeState.current
    val tint = LocalGlassTint.current
    val priceText = when {
        tier.isGemsOnly -> "${formatCount(tier.cost)} gems · soon"
        tier.usesShards -> "${formatCount(tier.cost)} shards"
        else -> "${formatCount(tier.cost)} coins"
    }

    Column(
        modifier = modifier
            .glass(haze = haze, shape = RoundedCornerShape(28.dp), tint = tint)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp)
            .testTag("market_pack_tile_${tier.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FastDrawableImage(
            resId = tier.artResId ?: R.drawable.pack_standard_crypt,
            contentDescription = tier.title,
            maxWidthPx = 440,
            preferRgb565 = false,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(16.dp))
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = tier.shortTitle(),
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = priceText,
            color = TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
