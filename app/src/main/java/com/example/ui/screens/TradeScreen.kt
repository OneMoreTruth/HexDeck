package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.FriendBinderState
import com.example.model.FriendGift
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.GiftDraft
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.TRADE_REQUEST_NO_OFFER
import com.example.model.TradeDraft
import com.example.model.TradeHistoryEntry
import com.example.model.TradeListing
import com.example.ui.components.FitButtonText
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.HorrorCardView
import com.example.ui.components.LiquidGlassBottomSheet
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.AshGray
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.Obsidian
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.ZincBorder
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun TradeScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    trades: List<TradeListing>,
    friends: List<FriendProfile>,
    friendRequests: List<FriendRequest>,
    tradeHistory: List<TradeHistoryEntry>,
    onAcceptTrade: (String) -> Unit,
    onDeclineTrade: (String) -> Unit = {},
    onCancelTrade: (String) -> Unit,
    onCreateTrade: (offeredId: String, wantedId: String?, wantedCoins: Int?, friendCode: String?, onDone: () -> Unit) -> Unit,
    onSendFriendRequest: (String) -> Unit,
    onRespondToFriendRequest: (String, Boolean) -> Unit,
    onBlockFriend: (String) -> Unit,
    onOpenFriends: () -> Unit = {},
    wishlist: Set<String> = emptySet(),
    tradeDraft: TradeDraft? = null,
    onClearTradeDraft: () -> Unit = {},
    onOpenFriendBinder: (FriendProfile) -> Unit = {},
    friendGifts: List<FriendGift> = emptyList(),
    giftDraft: GiftDraft? = null,
    tradeTargetBinder: FriendBinderState? = null,
    onLoadTradeTargetBinder: (FriendProfile?) -> Unit = {},
    onClearGiftDraft: () -> Unit = {},
    onSendCardGift: (friendId: String, cardId: String, message: String?, onDone: () -> Unit) -> Unit = { _, _, _, _ -> },
    onSendCoinGift: (friendId: String, coins: Int, message: String?, onDone: () -> Unit) -> Unit = { _, _, _, _ -> },
    onClaimFriendGift: (String) -> Unit = {},
    onCancelFriendGift: (String) -> Unit = {},
    contentBottomPadding: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var isDirectTradeMode by remember { mutableStateOf(false) }
    var activeModalDraft by remember { mutableStateOf<TradeDraft?>(null) }
    var showSendGiftDialog by remember { mutableStateOf(false) }
    var activeGiftDraft by remember { mutableStateOf<GiftDraft?>(null) }
    var confirmAcceptListing by remember { mutableStateOf<TradeListing?>(null) }
    var confirmDeclineListing by remember { mutableStateOf<TradeListing?>(null) }
    var showFriends by remember { mutableStateOf(false) }
    val tradeBackdrop = rememberLayerBackdrop()

    LaunchedEffect(tradeDraft) {
        if (tradeDraft != null) {
            activeModalDraft = tradeDraft
            isDirectTradeMode = true
            selectedTab = 1
            showCreateDialog = true
            onClearTradeDraft()
        }
    }

    LaunchedEffect(giftDraft) {
        if (giftDraft != null) {
            activeGiftDraft = giftDraft
            selectedTab = 2
            showSendGiftDialog = true
            onClearGiftDraft()
        }
    }

    val catalogById = remember(catalog) { catalog.associateBy { it.id } }
    val activeFriends = remember(friends) { friends.filter { it.status == "ACTIVE" } }
    val incomingTrades = remember(trades) { trades.filter { !it.isMine && it.status == "ACTIVE" } }
    val myTrades = remember(trades) { trades.filter { it.isMine && (it.status == "ACTIVE" || it.status == "DECLINED") } }
    val pendingIncomingGiftsCount = remember(friendGifts) {
        friendGifts.count { !it.isMine && it.status == "PENDING" }
    }
    val duplicateCards = remember(catalog, collection) {
        catalog.filter { (collection[it.id] ?: 0) > 1 }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(tradeBackdrop)
                .background(HexBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (player.friendCode.isNotBlank()) "Your Code: ${player.friendCode}" else "Loading code...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall.copy(color = TarnishedGold, fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        "Friend-code trades & gifts · Duplicate-only card requests",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 10.5.sp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrimaryActionButton(
                        text = "TRADE",
                        onClick = { activeModalDraft = null; isDirectTradeMode = true; showCreateDialog = true },
                        icon = Icons.AutoMirrored.Filled.Send,
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("direct_trade_button")
                    )
                    SecondaryActionButton(
                        text = "GIFT",
                        onClick = { activeGiftDraft = null; showSendGiftDialog = true },
                        icon = Icons.Default.CardGiftcard,
                        borderColor = TarnishedGold.copy(alpha = 0.7f),
                        contentColor = TarnishedGold,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_gift_modal_button")
                    )
                    SecondaryActionButton(
                        text = "FRIENDS",
                        onClick = { showFriends = true },
                        borderColor = AntiqueBorder,
                        modifier = Modifier
                            .weight(0.95f)
                            .testTag("friends_button")
                    )
                }

                // Quick-open Friends' Binders strip for effortless wishlist browsing & 1-tap trading
                if (activeFriends.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Style,
                                contentDescription = null,
                                tint = TarnishedGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "BINDERS:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TarnishedGold,
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.8.sp
                                )
                            )
                        }
                        activeFriends.forEach { friend ->
                            FilterChip(
                                selected = false,
                                onClick = { onOpenFriendBinder(friend) },
                                shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                                label = {
                                    Text(
                                        text = friend.name,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = HexSurface,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = TarnishedGold.copy(alpha = 0.5f),
                                    selectedBorderColor = TarnishedGold
                                ),
                                modifier = Modifier.testTag("trade_open_friend_binder_${friend.id}")
                            )
                        }
                    }
                }

                // Gothic Segmented Tab Strip (Incoming / Mine / Gifts / History)
                val segOuter = RoundedCornerShape(HexDeckTokens.TileCorner)
                val segInner = RoundedCornerShape(HexDeckTokens.ButtonCorner)
                val giftsLabel = if (pendingIncomingGiftsCount > 0) "Gifts ($pendingIncomingGiftsCount)" else "Gifts"
                val tabs = listOf(
                    Triple(0, "In (${incomingTrades.size})", "trade_tab_marketplace"),
                    Triple(1, "Mine (${myTrades.size})", "trade_tab_my_trades"),
                    Triple(2, giftsLabel, "trade_tab_gifts"),
                    Triple(3, "Log (${tradeHistory.size})", "trade_tab_history")
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(segOuter)
                        .background(HexCharcoal)
                        .border(1.dp, HexBorder, segOuter)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEach { (idx, label, tag) ->
                        val isSelected = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .minimumInteractiveComponentSize()
                                .clip(segInner)
                                .background(if (isSelected) BloodRed else Color.Transparent)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(0.9.dp, BrightCrimson.copy(alpha = 0.55f), segInner)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable(role = Role.Tab) { selectedTab = idx }
                                .padding(horizontal = 4.dp)
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            FitButtonText(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSelected) TextPrimary else TextSecondary,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 10.5.sp
                                ),
                                minFontSize = 8.sp
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                if (incomingTrades.isEmpty()) {
                    EmptyTradesPlaceholder(
                        message = "No incoming friend trades.\nTrades sent to your friend code will appear here.",
                        contentBottomPadding = contentBottomPadding
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 16.dp + contentBottomPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(incomingTrades, key = { it.id }) { listing ->
                            TradeListingCard(
                                listing = listing,
                                catalogById = catalogById,
                                playerCoins = player.coins,
                                collection = collection,
                                onAccept = { confirmAcceptListing = listing },
                                onDecline = { confirmDeclineListing = listing },
                                onCancel = {}
                            )
                        }
                    }
                }
            } else if (selectedTab == 1) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        PrimaryActionButton(
                            text = if (duplicateCards.isNotEmpty()) "ASK OR SWAP WITH FRIEND" else "ASK FRIEND FOR DUPLICATE",
                            onClick = { activeModalDraft = null; isDirectTradeMode = true; showCreateDialog = true },
                            icon = Icons.Default.Add,
                            height = 50.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("post_trade_button")
                        )
                    }
                    if (myTrades.isEmpty()) {
                        EmptyTradesPlaceholder(
                            message = "You have no active trade listings.",
                            contentBottomPadding = contentBottomPadding
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 12.dp + contentBottomPadding
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(myTrades, key = { it.id }) { listing ->
                                TradeListingCard(
                                    listing = listing,
                                    catalogById = catalogById,
                                    playerCoins = player.coins,
                                    collection = collection,
                                    onAccept = {},
                                    onDecline = {},
                                    onCancel = { onCancelTrade(listing.id) }
                                )
                            }
                        }
                    }
                }
            } else if (selectedTab == 2) {
                FriendGiftsPanel(
                    player = player,
                    catalogById = catalogById,
                    friendGifts = friendGifts,
                    activeFriendsCount = activeFriends.size,
                    onOpenSendGift = {
                        if (activeFriends.isEmpty()) {
                            onOpenFriends()
                        } else {
                            activeGiftDraft = null
                            showSendGiftDialog = true
                        }
                    },
                    onClaimGift = onClaimFriendGift,
                    onCancelGift = onCancelFriendGift,
                    contentBottomPadding = contentBottomPadding
                )
            } else {
                if (tradeHistory.isEmpty()) {
                    EmptyTradesPlaceholder(
                        message = "No completed, refused, or cancelled trades yet.",
                        contentBottomPadding = contentBottomPadding
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 16.dp + contentBottomPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(tradeHistory, key = { it.id }) { entry ->
                            val wantedLabel = entry.wantedCoins?.let { "$it coins" }
                                ?: entry.wantedCardId?.let { catalogById[it]?.name ?: it }
                                ?: "card swap"
                            val titleLabel = if (entry.isCardRequest) {
                                "Card Request"
                            } else {
                                catalogById[entry.offeredCardId]?.name ?: entry.offeredCardId
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                                    .background(HexSurface)
                                    .border(1.dp, AntiqueBorder.copy(alpha = 0.5f), RoundedCornerShape(HexDeckTokens.TileCorner))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(titleLabel, style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary))
                                    Text(
                                        entry.outcome,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = when (entry.outcome) {
                                                "COMPLETED" -> TarnishedGold
                                                "DECLINED" -> WarningAmber
                                                else -> TextSecondary
                                            }
                                        )
                                    )
                                }
                                Text(
                                    if (entry.isCardRequest) "Asked for $wantedLabel" else wantedLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sibling Liquid Glass Bottom Sheet for Confirm Exchange
        val pending = confirmAcceptListing
        if (pending != null) {
            val offered = catalogById[pending.offeredCardId]
            val wanted = pending.wantedCardId?.let { catalogById[it] }
            val isUnfair = !pending.isCardRequest && wanted != null && offered != null && offered.rarity != wanted.rarity

            LiquidGlassBottomSheet(
                backdrop = tradeBackdrop,
                title = if (pending.isCardRequest) "Fulfill Card Request" else "Confirm Exchange",
                subtitle = "Friend trade with ${pending.sellerName}",
                onDismiss = { confirmAcceptListing = null }
            ) {
                if (pending.isCardRequest) {
                    Text(
                        "Send ${wanted?.name ?: pending.wantedCardId ?: "card"} to ${pending.sellerName}?",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                    )
                    Text(
                        "Your friend asked for this duplicate card. You will give 1 copy from your collection.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                } else {
                    Text(
                        "Receive ${offered?.name ?: pending.offeredCardId} from ${pending.sellerName}?",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                    )
                    if (wanted != null) {
                        Text(
                            "You give: ${wanted.name} (${wanted.rarity.displayName})",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    } else if (pending.wantedCoins != null) {
                        Text(
                            "You pay: ${pending.wantedCoins} Coins",
                            style = MaterialTheme.typography.bodySmall.copy(color = TarnishedGold)
                        )
                    }
                    if (isUnfair) FairTradeWarningBanner()
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SecondaryActionButton(
                        text = "CANCEL",
                        onClick = { confirmAcceptListing = null },
                        borderColor = AntiqueBorder,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryActionButton(
                        text = if (pending.isCardRequest) "SEND CARD" else "ACCEPT",
                        onClick = { onAcceptTrade(pending.id); confirmAcceptListing = null },
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }
        }

        // Sibling Liquid Glass Bottom Sheet for Refuse / Decline Incoming Trade
        val declining = confirmDeclineListing
        if (declining != null) {
            val wanted = declining.wantedCardId?.let { catalogById[it] }
            val offered = if (declining.isCardRequest) null else catalogById[declining.offeredCardId]
            LiquidGlassBottomSheet(
                backdrop = tradeBackdrop,
                title = "Refuse Trade",
                subtitle = "From ${declining.sellerName}",
                onDismiss = { confirmDeclineListing = null }
            ) {
                Text(
                    text = if (declining.isCardRequest) {
                        "Decline ${declining.sellerName}'s request for ${wanted?.name ?: "this card"}?"
                    } else {
                        "Decline ${declining.sellerName}'s offer of ${offered?.name ?: declining.offeredCardId}?"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                )
                Text(
                    text = "Any card your friend put in escrow will be returned to their Vault automatically.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SecondaryActionButton(
                        text = "KEEP",
                        onClick = { confirmDeclineListing = null },
                        borderColor = AntiqueBorder,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryActionButton(
                        text = "REFUSE",
                        onClick = { onDeclineTrade(declining.id); confirmDeclineListing = null },
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("confirm_refuse_trade_button")
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateTradeModal(
            catalog = catalog,
            duplicateCards = duplicateCards,
            activeFriends = activeFriends,
            collection = collection,
            wishlist = wishlist,
            tradeTargetBinder = tradeTargetBinder,
            onLoadTradeTargetBinder = onLoadTradeTargetBinder,
            initialDirectMode = true,
            initialDraft = activeModalDraft,
            onGoToFriends = {
                showCreateDialog = false
                activeModalDraft = null
                onOpenFriends()
            },
            onDismiss = {
                showCreateDialog = false
                activeModalDraft = null
            },
            onSubmit = { offered, wantedCard, wantedCoins, friendCode ->
                onCreateTrade(offered, wantedCard, wantedCoins, friendCode) {
                    showCreateDialog = false
                    activeModalDraft = null
                    selectedTab = 1
                }
            }
        )
    }

    if (showSendGiftDialog) {
        SendGiftModal(
            player = player,
            catalog = catalog,
            collection = collection,
            activeFriends = activeFriends,
            initialDraft = activeGiftDraft,
            onGoToFriends = {
                showSendGiftDialog = false
                activeGiftDraft = null
                onOpenFriends()
            },
            onDismiss = {
                showSendGiftDialog = false
                activeGiftDraft = null
            },
            onSendCardGift = { friendId, cardId, note ->
                onSendCardGift(friendId, cardId, note) {
                    showSendGiftDialog = false
                    activeGiftDraft = null
                    selectedTab = 2
                }
            },
            onSendCoinGift = { friendId, coins, note ->
                onSendCoinGift(friendId, coins, note) {
                    showSendGiftDialog = false
                    activeGiftDraft = null
                    selectedTab = 2
                }
            }
        )
    }

    if (showFriends) {
        FriendsDialog(
            friends = friends,
            requests = friendRequests,
            onSendRequest = onSendFriendRequest,
            onRespond = onRespondToFriendRequest,
            onBlock = onBlockFriend,
            onViewBinder = { friend ->
                showFriends = false
                onOpenFriendBinder(friend)
            },
            onGiftFriend = { friend ->
                showFriends = false
                activeGiftDraft = GiftDraft(friendId = friend.id)
                selectedTab = 2
                showSendGiftDialog = true
            },
            onDismiss = { showFriends = false }
        )
    }
}

@Composable
private fun TradeListingCard(
    listing: TradeListing,
    catalogById: Map<String, HorrorCard>,
    playerCoins: Int,
    collection: Map<String, Int>,
    onAccept: () -> Unit,
    onDecline: () -> Unit = {},
    onCancel: () -> Unit
) {
    val offered = if (listing.isCardRequest) null else catalogById[listing.offeredCardId]
    val wanted = listing.wantedCardId?.let { catalogById[it] }
    val isMismatch = !listing.isCardRequest && offered != null && wanted != null && offered.rarity != wanted.rarity

    val canAfford = if (listing.wantedCoins != null) {
        playerCoins >= listing.wantedCoins
    } else if (listing.wantedCardId != null) {
        (collection[listing.wantedCardId] ?: 0) > 0
    } else {
        false
    }

    val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(panelShape)
            .background(HexSurface)
            .border(1.dp, if (isMismatch) TarnishedGold.copy(alpha = 0.7f) else AntiqueBorder.copy(alpha = 0.55f), panelShape)
            .padding(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (listing.isMine) {
                    val prefix = if (listing.isCardRequest) "REQUEST → " else "DIRECT → "
                    if (listing.targetFriendCode != null) "$prefix${listing.targetFriendCode}" else "YOUR LISTING"
                } else listing.sellerName,
                style = MaterialTheme.typography.labelLarge.copy(color = if (listing.isMine) TarnishedGold else TextPrimary, fontSize = 11.sp)
            )
            Text(
                when {
                    listing.isMine && listing.status == "DECLINED" -> "REFUSED"
                    listing.isMine && listing.isCardRequest -> "REQUESTED"
                    listing.isMine -> "IN ESCROW"
                    listing.isCardRequest -> "CARD REQUEST"
                    else -> listing.sellerCode
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    color = when {
                        listing.status == "DECLINED" -> WarningAmber
                        listing.isCardRequest -> TarnishedGold
                        else -> TextSecondary
                    }
                )
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (listing.isCardRequest) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (wanted != null) {
                    HorrorCardView(
                        card = wanted,
                        isOwned = (collection[wanted.id] ?: 0) > 0,
                        isCompact = true,
                        animateAmbientEffects = false,
                        modifier = Modifier.width(88.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (listing.isMine) "ASKING FOR:" else "WANTS FROM YOU:",
                        style = MaterialTheme.typography.labelSmall.copy(color = TarnishedGold, fontSize = 9.sp, letterSpacing = 0.6.sp)
                    )
                    Text(wanted?.name ?: listing.wantedCardId ?: "Card", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (wanted != null) {
                        Text(wanted.rarity.displayName, style = MaterialTheme.typography.labelSmall.copy(color = wanted.rarity.color))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        if (listing.isMine) "Waiting for your friend to respond." else "No card offered in return (direct request).",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                    )
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (offered != null) {
                    HorrorCardView(card = offered, isOwned = true, isCompact = true, modifier = Modifier.width(88.dp))
                }
                Icon(Icons.Default.SwapHoriz, contentDescription = "for", tint = BrightCrimson, modifier = Modifier.size(22.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(offered?.name ?: listing.offeredCardId, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (offered != null) {
                        Text(offered.rarity.displayName, style = MaterialTheme.typography.labelSmall.copy(color = offered.rarity.color))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("WANTS IN RETURN:", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 9.sp))
                    if (wanted != null) {
                        Text(wanted.name, style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary))
                        Text(wanted.rarity.displayName, style = MaterialTheme.typography.labelSmall.copy(color = wanted.rarity.color))
                    } else if (listing.wantedCoins != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = TarnishedGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${listing.wantedCoins} Coins", style = MaterialTheme.typography.titleSmall.copy(color = TarnishedGold))
                        }
                    }
                }
            }
        }
        if (isMismatch) {
            Spacer(modifier = Modifier.height(10.dp))
            FairTradeWarningBanner()
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (listing.isMine) {
            SecondaryActionButton(
                text = when {
                    listing.status == "DECLINED" && listing.isCardRequest -> "DISMISS REFUSED REQUEST"
                    listing.status == "DECLINED" -> "RECLAIM REFUSED CARD"
                    listing.isCardRequest -> "CANCEL REQUEST"
                    else -> "CANCEL & RECLAIM"
                },
                onClick = onCancel,
                icon = Icons.Default.DeleteOutline,
                borderColor = BrightCrimson.copy(alpha = 0.55f),
                contentColor = TextPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cancel_trade_${listing.id}")
            )
        } else {
            val label = when {
                canAfford && listing.isCardRequest -> "SEND CARD"
                canAfford -> "ACCEPT"
                listing.wantedCoins != null -> "NEED ${listing.wantedCoins} COINS"
                else -> "MISSING CARD"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecondaryActionButton(
                    text = "REFUSE",
                    onClick = onDecline,
                    icon = Icons.Default.Close,
                    borderColor = BrightCrimson.copy(alpha = 0.6f),
                    contentColor = TextPrimary,
                    modifier = Modifier
                        .weight(0.95f)
                        .testTag("refuse_trade_${listing.id}")
                )
                PrimaryActionButton(
                    text = label,
                    onClick = onAccept,
                    enabled = canAfford,
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("accept_trade_${listing.id}")
                )
            }
        }
    }
}

@Composable
private fun FairTradeWarningBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
            .background(TarnishedGold.copy(alpha = 0.14f))
            .border(1.dp, TarnishedGold.copy(alpha = 0.65f), RoundedCornerShape(HexDeckTokens.TileCorner))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Warning, contentDescription = "Fair trade warning", tint = TarnishedGold, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Fair-Trade Warning: Rarity tiers do not match.", style = MaterialTheme.typography.bodySmall.copy(color = TarnishedGold, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun EmptyTradesPlaceholder(
    message: String,
    contentBottomPadding: Dp = 0.dp
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 32.dp,
                end = 32.dp,
                top = 32.dp,
                bottom = 32.dp + contentBottomPadding
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary), textAlign = TextAlign.Center)
    }
}

@Composable
private fun FriendsDialog(
    friends: List<FriendProfile>,
    requests: List<FriendRequest>,
    onSendRequest: (String) -> Unit,
    onRespond: (String, Boolean) -> Unit,
    onBlock: (String) -> Unit,
    onViewBinder: (FriendProfile) -> Unit = {},
    onGiftFriend: (FriendProfile) -> Unit = {},
    onDismiss: () -> Unit
) {
    var friendCode by remember { mutableStateOf("") }
    val dialogShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(dialogShape)
                .background(HexSurface)
                .border(1.dp, AntiqueBorder, dialogShape)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Friends",
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = PirataOneFontFamily, color = TextPrimary)
            )
            Text("Only accepted friends can send or receive trades.", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = friendCode,
                    onValueChange = { friendCode = it.uppercase() },
                    label = { Text("Friend code") },
                    singleLine = true,
                    shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrightCrimson,
                        unfocusedBorderColor = HexBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = BrightCrimson,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = BrightCrimson
                    )
                )
                Button(
                    onClick = { onSendRequest(friendCode); friendCode = "" },
                    enabled = friendCode.isNotBlank(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                ) {
                    FitButtonText(
                        text = "ADD",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = TextPrimary)
                    )
                }
            }
            if (requests.isNotEmpty()) {
                Text("REQUESTS", style = MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.sp))
                requests.forEach { request ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Obsidian).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                request.senderName,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite)
                            )
                            Text(
                                request.senderCode,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall.copy(color = CoinGold)
                            )
                        }
                        if (request.recipientId == request.senderId) {
                            Text("", modifier = Modifier.size(0.dp))
                        } else {
                            Button(
                                onClick = { onRespond(request.id, true) },
                                modifier = Modifier.height(48.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                            ) {
                                FitButtonText(
                                    text = "ACCEPT",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp, color = BoneWhite),
                                    minFontSize = 8.5.sp
                                )
                            }
                            OutlinedButton(
                                onClick = { onRespond(request.id, false) },
                                modifier = Modifier.height(48.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                FitButtonText(
                                    text = "DECLINE",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp, color = BoneWhite),
                                    minFontSize = 8.5.sp
                                )
                            }
                        }
                    }
                }
            }
            Text("FRIENDS", style = MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.sp))
            if (friends.isEmpty()) {
                Text("No accepted friends yet.", style = MaterialTheme.typography.bodySmall.copy(color = AshGray))
            } else {
                friends.filter { it.status == "ACTIVE" }.forEach { friend ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Obsidian).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                friend.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite)
                            )
                            Text(
                                friend.friendCode,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall.copy(color = CoinGold)
                            )
                        }
                        TextButton(onClick = { onViewBinder(friend) }) {
                            FitButtonText(
                                text = "BINDER",
                                style = MaterialTheme.typography.labelLarge.copy(color = CoinGold, fontSize = 10.sp)
                            )
                        }
                        TextButton(onClick = { onGiftFriend(friend) }) {
                            FitButtonText(
                                text = "GIFT",
                                style = MaterialTheme.typography.labelLarge.copy(color = BrightCrimson, fontSize = 10.sp)
                            )
                        }
                        TextButton(onClick = { onBlock(friend.id) }) {
                            FitButtonText(
                                text = "BLOCK",
                                style = MaterialTheme.typography.labelLarge.copy(color = WarningAmber, fontSize = 10.sp)
                            )
                        }
                    }
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("CLOSE", color = AshGray) }
        }
    }
}

@Composable
private fun CreateTradeModal(
    catalog: List<HorrorCard>,
    duplicateCards: List<HorrorCard>,
    activeFriends: List<FriendProfile>,
    collection: Map<String, Int>,
    wishlist: Set<String> = emptySet(),
    tradeTargetBinder: FriendBinderState? = null,
    onLoadTradeTargetBinder: (FriendProfile?) -> Unit = {},
    initialDirectMode: Boolean,
    initialDraft: TradeDraft? = null,
    onGoToFriends: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (offeredId: String, wantedCardId: String?, wantedCoins: Int?, friendCode: String?) -> Unit
) {
    val initialWantedCardId = initialDraft?.wantedCardId
    val initialOfferedCardId = initialDraft?.offeredCardId?.takeIf { offerId ->
        duplicateCards.any { it.id == offerId }
    }
    val initialFriendCode = initialDraft?.targetFriendCode?.takeIf { it.isNotBlank() }

    var requestOnlyMode by remember(initialWantedCardId, initialOfferedCardId, duplicateCards.isEmpty()) {
        mutableStateOf(
            when {
                duplicateCards.isEmpty() -> true
                initialOfferedCardId != null -> false
                initialWantedCardId != null -> true
                else -> false
            }
        )
    }
    var selectedOfferedId by remember(initialOfferedCardId, duplicateCards) {
        mutableStateOf(initialOfferedCardId ?: duplicateCards.firstOrNull()?.id)
    }
    var requestCoinsMode by remember { mutableStateOf(false) }
    var selectedWantedCardId by remember(initialWantedCardId) { mutableStateOf(initialWantedCardId) }
    var wantedSearchQuery by remember { mutableStateOf("") }
    var missingOnly by remember { mutableStateOf(false) }
    var wantedCoinsText by remember { mutableStateOf("100") }
    var friendCode by remember(initialFriendCode, activeFriends) {
        mutableStateOf(initialFriendCode ?: activeFriends.firstOrNull()?.friendCode.orEmpty())
    }

    val selectedFriend = remember(activeFriends, friendCode) {
        activeFriends.firstOrNull { it.friendCode.equals(friendCode, ignoreCase = true) }
    }

    LaunchedEffect(selectedFriend?.id) {
        onLoadTradeTargetBinder(selectedFriend)
    }

    val binderMatchesFriend = selectedFriend != null && tradeTargetBinder?.friend?.id == selectedFriend.id
    val binderLoading = selectedFriend != null && (!binderMatchesFriend || tradeTargetBinder?.isLoading == true)
    val binderNotSynced = binderMatchesFriend && tradeTargetBinder?.isLoading == false && tradeTargetBinder.isNotSyncedYet
    val binderError = if (binderMatchesFriend && tradeTargetBinder?.isLoading == false) tradeTargetBinder.errorMessage else null
    val binderReady = binderMatchesFriend &&
        tradeTargetBinder?.isLoading == false &&
        !tradeTargetBinder.isNotSyncedYet &&
        tradeTargetBinder.errorMessage == null

    val friendDuplicateCounts = remember(binderReady, tradeTargetBinder) {
        if (binderReady) {
            tradeTargetBinder!!.collection.filterValues { it >= 2 }
        } else {
            emptyMap()
        }
    }

    // Keep selectedWantedCardId strictly within the selected friend's duplicate pool (qty >= 2)
    LaunchedEffect(selectedFriend?.id, binderReady, friendDuplicateCounts) {
        if (!binderReady) return@LaunchedEffect
        val currentId = selectedWantedCardId
        if (currentId != null && (friendDuplicateCounts[currentId] ?: 0) >= 2) {
            return@LaunchedEffect
        }
        val preferred = initialWantedCardId?.takeIf { (friendDuplicateCounts[it] ?: 0) >= 2 }
            ?: catalog.firstOrNull { (friendDuplicateCounts[it.id] ?: 0) >= 2 && it.id in wishlist && (collection[it.id] ?: 0) == 0 }?.id
            ?: catalog.firstOrNull { (friendDuplicateCounts[it.id] ?: 0) >= 2 && (collection[it.id] ?: 0) == 0 }?.id
            ?: catalog.firstOrNull { (friendDuplicateCounts[it.id] ?: 0) >= 2 }?.id
        selectedWantedCardId = preferred
    }

    val byId = remember(catalog) { catalog.associateBy { it.id } }
    val preselectedCard = initialWantedCardId?.let { byId[it] }
    val offeredCard = if (!requestOnlyMode) selectedOfferedId?.let { byId[it] } else null
    val wantedCard = if (requestOnlyMode || !requestCoinsMode) selectedWantedCardId?.let { byId[it] } else null
    val isMismatch = !requestOnlyMode && offeredCard != null && wantedCard != null && offeredCard.rarity != wantedCard.rarity
    val parsedCoins = wantedCoinsText.toIntOrNull()?.takeIf { it > 0 }

    val friendDuplicateCards = remember(catalog, friendDuplicateCounts) {
        catalog.filter { (friendDuplicateCounts[it.id] ?: 0) >= 2 }
    }
    val missingDuplicateCount = remember(friendDuplicateCards, collection) {
        friendDuplicateCards.count { (collection[it.id] ?: 0) == 0 }
    }
    val filteredWantedCards = remember(
        friendDuplicateCards,
        collection,
        wishlist,
        selectedOfferedId,
        requestOnlyMode,
        wantedSearchQuery,
        missingOnly,
        selectedWantedCardId
    ) {
        val q = wantedSearchQuery.trim().lowercase()
        friendDuplicateCards.filter { card ->
            (requestOnlyMode || card.id != selectedOfferedId) &&
                (!missingOnly || (collection[card.id] ?: 0) == 0 || card.id == selectedWantedCardId) &&
                (q.isEmpty() ||
                    card.name.lowercase().contains(q) ||
                    card.category.displayName.lowercase().contains(q) ||
                    card.rarity.displayName.lowercase().contains(q) ||
                    (card.cardNumber > 0 && (card.cardNumber.toString().contains(q) || "#${card.cardNumber.toString().padStart(3, '0')}".contains(q))))
        }.sortedWith(
            compareByDescending<HorrorCard> { it.id == selectedWantedCardId }
                .thenByDescending { it.id in wishlist }
                .thenByDescending { (collection[it.id] ?: 0) == 0 }
                .thenBy { if (it.cardNumber > 0) it.cardNumber else Int.MAX_VALUE }
        )
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrightCrimson,
        unfocusedBorderColor = HexBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = BrightCrimson,
        unfocusedLabelColor = TextSecondary,
        cursorColor = BrightCrimson
    )

    val modalShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(modalShape)
                .background(HexSurface)
                .border(1.dp, AntiqueBorder, modalShape)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (requestOnlyMode || preselectedCard != null) "Request Duplicate from Friend" else "Send Friend Trade",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = PirataOneFontFamily,
                    color = TextPrimary
                )
            )

            if (preselectedCard != null) {
                val friendHasPreselectedDup = binderReady && (friendDuplicateCounts[preselectedCard.id] ?: 0) >= 2
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                        .background(HexBackground)
                        .border(1.dp, preselectedCard.rarity.color.copy(alpha = 0.45f), RoundedCornerShape(HexDeckTokens.TileCorner))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorrorCardView(
                        card = preselectedCard,
                        isOwned = (collection[preselectedCard.id] ?: 0) > 0,
                        isCompact = true,
                        animateAmbientEffects = false,
                        modifier = Modifier.width(56.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "TARGET CARD",
                            style = MaterialTheme.typography.labelSmall.copy(color = CoinGold, fontSize = 9.sp, letterSpacing = 0.8.sp)
                        )
                        Text(
                            text = preselectedCard.name,
                            style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val numberLabel = if (preselectedCard.cardNumber > 0) "#${preselectedCard.cardNumber.toString().padStart(3, '0')} · " else ""
                        Text(
                            text = "$numberLabel${preselectedCard.rarity.displayName} · ${preselectedCard.totalPower} OVR",
                            style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 11.sp)
                        )
                        if (selectedFriend != null && binderReady && !friendHasPreselectedDup) {
                            Text(
                                text = "${selectedFriend.name} does not own a duplicate (×2+) of this card.",
                                style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber, fontSize = 10.5.sp)
                            )
                        }
                    }
                }
            }

            if (activeFriends.isEmpty()) {
                Text(
                    if (preselectedCard != null) {
                        "Only accepted friends can trade cards. Add a friend using their friend code to ask them for ${preselectedCard.name}."
                    } else {
                        "Only accepted friends can trade cards. Add a friend using their unique friend code on the Friends tab first."
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(color = AshGray)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryActionButton(
                        text = "CLOSE",
                        onClick = onDismiss,
                        borderColor = AntiqueBorder,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryActionButton(
                        text = "GO TO FRIENDS",
                        onClick = onGoToFriends,
                        modifier = Modifier.weight(1.3f)
                    )
                }
                return@Column
            }

            Text("1. Select an Accepted Friend", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                activeFriends.forEach { friend ->
                    FilterChip(
                        selected = friendCode.equals(friend.friendCode, ignoreCase = true),
                        onClick = { friendCode = friend.friendCode },
                        label = { Text("${friend.name} (${friend.friendCode})", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoinGold.copy(alpha = 0.25f),
                            selectedLabelColor = CoinGold,
                            containerColor = Obsidian,
                            labelColor = AshGray
                        )
                    )
                }
            }

            Text("2. Trade Type", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = requestOnlyMode,
                    onClick = {
                        requestOnlyMode = true
                        requestCoinsMode = false
                    },
                    label = { Text("Just Ask") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoinGold.copy(alpha = 0.25f),
                        selectedLabelColor = CoinGold,
                        containerColor = Obsidian,
                        labelColor = AshGray
                    ),
                    modifier = Modifier.testTag("trade_mode_request_only")
                )
                FilterChip(
                    selected = !requestOnlyMode,
                    onClick = {
                        if (duplicateCards.isNotEmpty()) requestOnlyMode = false
                    },
                    enabled = duplicateCards.isNotEmpty(),
                    label = { Text(if (duplicateCards.isNotEmpty()) "Offer Duplicate" else "Offer Duplicate (0)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonPrimary,
                        selectedLabelColor = BoneWhite,
                        containerColor = Obsidian,
                        labelColor = AshGray
                    ),
                    modifier = Modifier.testTag("trade_mode_offer_duplicate")
                )
            }

            if (requestOnlyMode) {
                Text(
                    "No card needed upfront. You can only request a card that your friend owns a duplicate of (×2+).",
                    style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 11.sp)
                )
            } else {
                Text("3. Offer a Duplicate", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    duplicateCards.forEach { card ->
                        val qty = collection[card.id] ?: 0
                        FilterChip(
                            selected = selectedOfferedId == card.id,
                            onClick = { selectedOfferedId = card.id },
                            label = { Text("${card.name} (×$qty)", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = card.rarity.color.copy(alpha = 0.25f), selectedLabelColor = BoneWhite, containerColor = Obsidian, labelColor = AshGray)
                        )
                    }
                }
            }

            Text(
                if (requestOnlyMode) "3. Duplicate You're Asking For" else "4. Request in Return",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray)
            )
            if (!requestOnlyMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !requestCoinsMode, onClick = { requestCoinsMode = false }, label = { Text("Friend's Duplicate") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonPrimary, selectedLabelColor = BoneWhite, containerColor = Obsidian))
                    FilterChip(selected = requestCoinsMode, onClick = { requestCoinsMode = true }, label = { Text("Coins") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoinGold.copy(alpha = 0.25f), selectedLabelColor = CoinGold, containerColor = Obsidian))
                }
            }

            if (!requestOnlyMode && requestCoinsMode) {
                OutlinedTextField(
                    value = wantedCoinsText,
                    onValueChange = { wantedCoinsText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Coin Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = "Only cards ${selectedFriend?.name ?: "your friend"} owns a duplicate of (×2+) can be requested.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TarnishedGold, fontSize = 10.5.sp)
                )

                when {
                    selectedFriend == null -> {
                        Text(
                            text = "Select a friend above to see their available duplicates.",
                            style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                        )
                    }
                    binderLoading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            CircularProgressIndicator(
                                color = BrightCrimson,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Checking ${selectedFriend.name}'s duplicates…",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }
                    binderError != null -> {
                        Text(
                            text = binderError,
                            style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber)
                        )
                    }
                    binderNotSynced -> {
                        Text(
                            text = "${selectedFriend.name}'s binder hasn't synced yet. Ask them to open HexDeck once so their duplicates are visible, or trade for Coins instead.",
                            style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber)
                        )
                    }
                    friendDuplicateCards.isEmpty() -> {
                        Text(
                            text = "${selectedFriend.name} has no duplicate cards (×2+) available to request right now.",
                            style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber)
                        )
                    }
                    else -> {
                        OutlinedTextField(
                            value = wantedSearchQuery,
                            onValueChange = { wantedSearchQuery = it },
                            placeholder = { Text("Search ${selectedFriend.name}'s duplicates…", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (wantedSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { wantedSearchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                            colors = textFieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("trade_wanted_search_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = missingOnly,
                                onClick = { missingOnly = !missingOnly },
                                label = { Text("Missing for Me ($missingDuplicateCount)", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CoinGold.copy(alpha = 0.22f),
                                    selectedLabelColor = CoinGold,
                                    containerColor = Obsidian,
                                    labelColor = AshGray
                                ),
                                modifier = Modifier.testTag("trade_wanted_missing_chip")
                            )
                            Text(
                                text = "${filteredWantedCards.size} duplicate${if (filteredWantedCards.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 10.5.sp)
                            )
                        }
                        if (filteredWantedCards.isEmpty()) {
                            Text(
                                text = "No duplicates match your search.",
                                style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                            )
                        } else {
                            val displayedWantedCards = remember(filteredWantedCards, selectedWantedCardId) {
                                val selected = filteredWantedCards.firstOrNull { it.id == selectedWantedCardId }
                                if (selected != null) {
                                    (listOf(selected) + filteredWantedCards.filter { it.id != selectedWantedCardId }).take(40)
                                } else {
                                    filteredWantedCards.take(40)
                                }
                            }
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                displayedWantedCards.forEach { card ->
                                    val friendQty = friendDuplicateCounts[card.id] ?: 0
                                    val isMissing = (collection[card.id] ?: 0) == 0
                                    val isWishlisted = card.id in wishlist
                                    val wishTag = if (isWishlisted) "♥ " else ""
                                    FilterChip(
                                        selected = selectedWantedCardId == card.id,
                                        onClick = { selectedWantedCardId = card.id },
                                        label = {
                                            Text(
                                                text = "$wishTag${card.name} (×$friendQty)${if (isMissing) " · Missing" else ""}",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = card.rarity.color.copy(alpha = 0.25f),
                                            selectedLabelColor = BoneWhite,
                                            containerColor = Obsidian,
                                            labelColor = AshGray
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isMismatch) FairTradeWarningBanner()

            val effectiveOfferedId = if (requestOnlyMode) TRADE_REQUEST_NO_OFFER else selectedOfferedId
            val wantsCoins = !requestOnlyMode && requestCoinsMode
            val validWantedCard = selectedWantedCardId != null && binderReady && (friendDuplicateCounts[selectedWantedCardId] ?: 0) >= 2
            val canSubmit = effectiveOfferedId != null &&
                (!initialDirectMode || friendCode.isNotBlank()) &&
                (if (wantsCoins) parsedCoins != null else validWantedCard)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryActionButton(
                    text = "CANCEL",
                    onClick = onDismiss,
                    borderColor = AntiqueBorder,
                    modifier = Modifier.weight(1f)
                )
                PrimaryActionButton(
                    text = when {
                        requestOnlyMode -> "SEND REQUEST"
                        initialDirectMode -> "SEND"
                        else -> "POST"
                    },
                    onClick = {
                        onSubmit(
                            effectiveOfferedId!!,
                            if (wantsCoins) null else selectedWantedCardId,
                            if (wantsCoins) parsedCoins else null,
                            if (initialDirectMode) friendCode else null
                        )
                    },
                    enabled = canSubmit,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("submit_trade_button")
                )
            }
        }
    }
}
