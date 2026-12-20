package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.HorrorCard
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.TradeHistoryEntry
import com.example.model.PlayerProfile
import com.example.model.TRADE_REQUEST_NO_OFFER
import com.example.model.TradeListing
import com.example.ui.components.FitButtonText
import com.example.ui.components.HorrorCardView
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.Obsidian
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.ZincBorder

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
    onCancelTrade: (String) -> Unit,
    onCreateTrade: (offeredId: String, wantedId: String?, wantedCoins: Int?, friendCode: String?, onDone: () -> Unit) -> Unit,
    onSendFriendRequest: (String) -> Unit,
    onRespondToFriendRequest: (String, Boolean) -> Unit,
    onBlockFriend: (String) -> Unit,
    onOpenFriends: () -> Unit = {},
    preselectedWantedCardId: String? = null,
    onClearPreselectedWantedCard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var isDirectTradeMode by remember { mutableStateOf(false) }
    var modalInitialWantedCardId by remember { mutableStateOf<String?>(null) }
    var confirmAcceptListing by remember { mutableStateOf<TradeListing?>(null) }
    var showFriends by remember { mutableStateOf(false) }

    LaunchedEffect(preselectedWantedCardId) {
        if (!preselectedWantedCardId.isNullOrBlank()) {
            modalInitialWantedCardId = preselectedWantedCardId
            isDirectTradeMode = true
            selectedTab = 1
            showCreateDialog = true
            onClearPreselectedWantedCard()
        }
    }

    val catalogById = remember(catalog) { catalog.associateBy { it.id } }
    val incomingTrades = remember(trades) { trades.filter { !it.isMine } }
    val myTrades = remember(trades) { trades.filter { it.isMine } }
    val duplicateCards = remember(catalog, collection) {
        catalog.filter { (collection[it.id] ?: 0) > 1 }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (player.friendCode.isNotBlank()) "Your Code: ${player.friendCode}" else "Loading code...",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall.copy(color = CoinGold, fontWeight = FontWeight.SemiBold)
                )
                Text(
                    "Friend-code trades only · Offers addressed to you",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 10.5.sp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { modalInitialWantedCardId = null; isDirectTradeMode = true; showCreateDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1.25f).height(48.dp).testTag("direct_trade_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Ask or Send Trade", tint = BoneWhite, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    FitButtonText(
                        text = "ASK / SEND",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = BoneWhite)
                    )
                }
                OutlinedButton(
                    onClick = { showFriends = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("friends_button")
                ) {
                    FitButtonText(
                        text = "FRIENDS",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = BoneWhite)
                    )
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Obsidian,
            contentColor = BoneWhite,
            indicator = { tabPositions ->
                SecondaryIndicator(modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]), color = CrimsonPrimary)
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    FitButtonText(
                        text = "Incoming (${incomingTrades.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                        minFontSize = 8.5.sp
                    )
                },
                modifier = Modifier.testTag("trade_tab_marketplace")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    FitButtonText(
                        text = "My Trades (${myTrades.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                        minFontSize = 8.5.sp
                    )
                },
                modifier = Modifier.testTag("trade_tab_my_trades")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = {
                    FitButtonText(
                        text = "History (${tradeHistory.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                        minFontSize = 8.5.sp
                    )
                },
                modifier = Modifier.testTag("trade_tab_history")
            )
        }

        if (selectedTab == 0) {
            if (incomingTrades.isEmpty()) {
                EmptyTradesPlaceholder("No incoming friend trades.\nTrades sent to your friend code will appear here.")
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                    items(incomingTrades, key = { it.id }) { listing ->
                        TradeListingCard(
                            listing = listing,
                            catalogById = catalogById,
                            playerCoins = player.coins,
                            collection = collection,
                            onAccept = { confirmAcceptListing = listing },
                            onCancel = {}
                        )
                    }
                }
            }
        } else if (selectedTab == 1) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Button(
                        onClick = { modalInitialWantedCardId = null; isDirectTradeMode = true; showCreateDialog = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("post_trade_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        FitButtonText(
                            text = if (duplicateCards.isNotEmpty()) "ASK OR SWAP WITH FRIEND" else "ASK FRIEND FOR A CARD",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                        )
                    }
                }
                if (myTrades.isEmpty()) {
                    EmptyTradesPlaceholder("You have no active trade listings.")
                } else {
                    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                        items(myTrades, key = { it.id }) { listing ->
                            TradeListingCard(
                                listing = listing,
                                catalogById = catalogById,
                                playerCoins = player.coins,
                                collection = collection,
                                onAccept = {},
                                onCancel = { onCancelTrade(listing.id) }
                            )
                        }
                    }
                }
            }
        } else {
            if (tradeHistory.isEmpty()) {
                EmptyTradesPlaceholder("No completed or cancelled trades yet.")
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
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
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CryptSurface).border(1.dp, ZincBorder, RoundedCornerShape(12.dp)).padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(titleLabel, style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite))
                                Text(entry.outcome, style = MaterialTheme.typography.bodySmall.copy(color = if (entry.outcome == "COMPLETED") CoinGold else AshGray))
                            }
                            Text(if (entry.isCardRequest) "Asked for $wantedLabel" else wantedLabel, style = MaterialTheme.typography.bodySmall.copy(color = AshGray))
                        }
                    }
                }
            }
        }
    }

    val pending = confirmAcceptListing
    if (pending != null) {
        val offered = catalogById[pending.offeredCardId]
        val wanted = pending.wantedCardId?.let { catalogById[it] }
        val isUnfair = !pending.isCardRequest && wanted != null && offered != null && offered.rarity != wanted.rarity

        AlertDialog(
            onDismissRequest = { confirmAcceptListing = null },
            containerColor = CryptSurface,
            title = { Text(if (pending.isCardRequest) "Fulfill Card Request" else "Confirm Exchange", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pending.isCardRequest) {
                        Text(
                            "Send ${wanted?.name ?: pending.wantedCardId ?: "card"} to ${pending.sellerName}?",
                            style = MaterialTheme.typography.bodyMedium.copy(color = BoneWhite)
                        )
                        Text(
                            "Your friend asked for this missing card. You will give 1 copy from your collection.",
                            style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                        )
                    } else {
                        Text(
                            "Receive ${offered?.name ?: pending.offeredCardId} from ${pending.sellerName}?",
                            style = MaterialTheme.typography.bodyMedium.copy(color = BoneWhite)
                        )
                        if (wanted != null) {
                            Text("You give: ${wanted.name} (${wanted.rarity.displayName})", style = MaterialTheme.typography.bodySmall.copy(color = AshGray))
                        } else if (pending.wantedCoins != null) {
                            Text("You pay: ${pending.wantedCoins} Coins", style = MaterialTheme.typography.bodySmall.copy(color = CoinGold))
                        }
                        if (isUnfair) FairTradeWarningBanner()
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onAcceptTrade(pending.id); confirmAcceptListing = null },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    FitButtonText(
                        text = if (pending.isCardRequest) "SEND CARD" else "ACCEPT",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmAcceptListing = null }) {
                    FitButtonText(text = "CANCEL", style = MaterialTheme.typography.labelLarge.copy(color = AshGray))
                }
            }
        )
    }

    if (showCreateDialog) {
        val activeFriends = remember(friends) { friends.filter { it.status == "ACTIVE" } }
        CreateTradeModal(
            catalog = catalog,
            duplicateCards = duplicateCards,
            activeFriends = activeFriends,
            collection = collection,
            initialDirectMode = true,
            initialWantedCardId = modalInitialWantedCardId,
            onGoToFriends = {
                showCreateDialog = false
                modalInitialWantedCardId = null
                onOpenFriends()
            },
            onDismiss = {
                showCreateDialog = false
                modalInitialWantedCardId = null
            },
            onSubmit = { offered, wantedCard, wantedCoins, friendCode ->
                onCreateTrade(offered, wantedCard, wantedCoins, friendCode) {
                    showCreateDialog = false
                    modalInitialWantedCardId = null
                    selectedTab = 1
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CryptSurface)
            .border(1.dp, if (isMismatch) WarningAmber.copy(alpha = 0.65f) else ZincBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (listing.isMine) {
                    val prefix = if (listing.isCardRequest) "REQUEST → " else "DIRECT → "
                    if (listing.targetFriendCode != null) "$prefix${listing.targetFriendCode}" else "YOUR LISTING"
                } else listing.sellerName,
                style = MaterialTheme.typography.labelLarge.copy(color = if (listing.isMine) CoinGold else BoneWhite, fontSize = 11.sp)
            )
            Text(
                when {
                    listing.isMine && listing.isCardRequest -> "REQUESTED"
                    listing.isMine -> "IN ESCROW"
                    listing.isCardRequest -> "CARD REQUEST"
                    else -> listing.sellerCode
                },
                style = MaterialTheme.typography.labelSmall.copy(color = if (listing.isCardRequest) CoinGold else AshGray)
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
                        style = MaterialTheme.typography.labelSmall.copy(color = CoinGold, fontSize = 9.sp, letterSpacing = 0.6.sp)
                    )
                    Text(wanted?.name ?: listing.wantedCardId ?: "Card", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (wanted != null) {
                        Text(wanted.rarity.displayName, style = MaterialTheme.typography.labelSmall.copy(color = wanted.rarity.color))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        if (listing.isMine) "Waiting for your friend to respond." else "No card offered in return (direct request).",
                        style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 11.sp)
                    )
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (offered != null) {
                    HorrorCardView(card = offered, isOwned = true, isCompact = true, modifier = Modifier.width(88.dp))
                }
                Icon(Icons.Default.SwapHoriz, contentDescription = "for", tint = CrimsonPrimary, modifier = Modifier.size(22.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(offered?.name ?: listing.offeredCardId, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (offered != null) {
                        Text(offered.rarity.displayName, style = MaterialTheme.typography.labelSmall.copy(color = offered.rarity.color))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("WANTS IN RETURN:", style = MaterialTheme.typography.labelSmall.copy(color = AshGray, fontSize = 9.sp))
                    if (wanted != null) {
                        Text(wanted.name, style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite))
                        Text(wanted.rarity.displayName, style = MaterialTheme.typography.labelSmall.copy(color = wanted.rarity.color))
                    } else if (listing.wantedCoins != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${listing.wantedCoins} Coins", style = MaterialTheme.typography.titleSmall.copy(color = CoinGold))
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
            OutlinedButton(
                onClick = onCancel,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("cancel_trade_${listing.id}"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp), tint = CrimsonPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                FitButtonText(
                    text = if (listing.isCardRequest) "CANCEL REQUEST" else "CANCEL & RECLAIM",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
                )
            }
        } else {
            Button(
                onClick = onAccept,
                enabled = canAfford,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("accept_trade_${listing.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary, disabledContainerColor = Color(0xFF27272A))
            ) {
                val label = when {
                    canAfford && listing.isCardRequest -> "SEND CARD"
                    canAfford -> "ACCEPT TRADE"
                    listing.wantedCoins != null -> "NEED ${listing.wantedCoins} COINS"
                    else -> "MISSING REQUESTED CARD"
                }
                FitButtonText(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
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
            .clip(RoundedCornerShape(10.dp))
            .background(WarningAmber.copy(alpha = 0.14f))
            .border(1.dp, WarningAmber.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Warning, contentDescription = "Fair trade warning", tint = WarningAmber, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Fair-Trade Warning: Rarity tiers do not match.", style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun EmptyTradesPlaceholder(message: String) {
    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(message, style = MaterialTheme.typography.bodyMedium.copy(color = AshGray), textAlign = TextAlign.Center)
    }
}

@Composable
private fun FriendsDialog(
    friends: List<FriendProfile>,
    requests: List<FriendRequest>,
    onSendRequest: (String) -> Unit,
    onRespond: (String, Boolean) -> Unit,
    onBlock: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var friendCode by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(20.dp))
                .background(CryptSurface)
                .border(1.dp, ZincBorder, RoundedCornerShape(20.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Friends", style = MaterialTheme.typography.headlineMedium)
            Text("Only accepted friends can send or receive trades.", style = MaterialTheme.typography.bodySmall.copy(color = AshGray))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = friendCode,
                    onValueChange = { friendCode = it.uppercase() },
                    label = { Text("Friend code") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonPrimary,
                        unfocusedBorderColor = ZincBorder,
                        focusedTextColor = BoneWhite,
                        unfocusedTextColor = BoneWhite,
                        focusedLabelColor = CrimsonPrimary,
                        unfocusedLabelColor = AshGray,
                        cursorColor = CrimsonPrimary
                    )
                )
                Button(
                    onClick = { onSendRequest(friendCode); friendCode = "" },
                    enabled = friendCode.isNotBlank(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    FitButtonText(
                        text = "ADD",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = BoneWhite)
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
                        TextButton(onClick = { onBlock(friend.id) }) {
                            FitButtonText(
                                text = "BLOCK",
                                style = MaterialTheme.typography.labelLarge.copy(color = WarningAmber, fontSize = 10.5.sp)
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
    initialDirectMode: Boolean,
    initialWantedCardId: String? = null,
    onGoToFriends: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (offeredId: String, wantedCardId: String?, wantedCoins: Int?, friendCode: String?) -> Unit
) {
    val defaultWantedId = remember(initialWantedCardId, catalog, collection) {
        initialWantedCardId
            ?: catalog.firstOrNull { (collection[it.id] ?: 0) == 0 }?.id
            ?: catalog.firstOrNull()?.id
    }
    var requestOnlyMode by remember(initialWantedCardId, duplicateCards.isEmpty()) {
        mutableStateOf(initialWantedCardId != null || duplicateCards.isEmpty())
    }
    var selectedOfferedId by remember { mutableStateOf(duplicateCards.firstOrNull()?.id) }
    var requestCoinsMode by remember { mutableStateOf(false) }
    var selectedWantedCardId by remember(defaultWantedId) { mutableStateOf(defaultWantedId) }
    var wantedSearchQuery by remember { mutableStateOf("") }
    var missingOnly by remember { mutableStateOf(true) }
    var wantedCoinsText by remember { mutableStateOf("100") }
    var friendCode by remember { mutableStateOf(activeFriends.firstOrNull()?.friendCode.orEmpty()) }

    val byId = remember(catalog) { catalog.associateBy { it.id } }
    val preselectedCard = initialWantedCardId?.let { byId[it] }
    val offeredCard = if (!requestOnlyMode) selectedOfferedId?.let { byId[it] } else null
    val wantedCard = if (requestOnlyMode || !requestCoinsMode) selectedWantedCardId?.let { byId[it] } else null
    val isMismatch = !requestOnlyMode && offeredCard != null && wantedCard != null && offeredCard.rarity != wantedCard.rarity
    val parsedCoins = wantedCoinsText.toIntOrNull()?.takeIf { it > 0 }

    val missingTotalCount = remember(catalog, collection) {
        catalog.count { (collection[it.id] ?: 0) == 0 }
    }
    val filteredWantedCards = remember(catalog, collection, selectedOfferedId, requestOnlyMode, wantedSearchQuery, missingOnly, selectedWantedCardId) {
        val q = wantedSearchQuery.trim().lowercase()
        catalog.filter { card ->
            (requestOnlyMode || card.id != selectedOfferedId) &&
                (!missingOnly || (collection[card.id] ?: 0) == 0 || card.id == selectedWantedCardId) &&
                (q.isEmpty() ||
                    card.name.lowercase().contains(q) ||
                    card.category.displayName.lowercase().contains(q) ||
                    card.rarity.displayName.lowercase().contains(q) ||
                    (card.cardNumber > 0 && (card.cardNumber.toString().contains(q) || "#${card.cardNumber.toString().padStart(3, '0')}".contains(q))))
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CrimsonPrimary,
        unfocusedBorderColor = ZincBorder,
        focusedTextColor = BoneWhite,
        unfocusedTextColor = BoneWhite,
        focusedLabelColor = CrimsonPrimary,
        unfocusedLabelColor = AshGray,
        cursorColor = CrimsonPrimary
    )

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(20.dp))
                .background(CryptSurface)
                .border(1.dp, ZincBorder, RoundedCornerShape(20.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (requestOnlyMode || preselectedCard != null) "Request Card from Friend" else "Send Friend Trade",
                style = MaterialTheme.typography.headlineMedium
            )

            if (preselectedCard != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Obsidian)
                        .border(1.dp, preselectedCard.rarity.color.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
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
                            text = "REQUESTING",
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
                    OutlinedButton(
                        onClick = onDismiss,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        FitButtonText(text = "CLOSE", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onGoToFriends,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.weight(1.3f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) {
                        FitButtonText(
                            text = "GO TO FRIENDS",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
                        )
                    }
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
                    "No card needed upfront. Your friend will see your request for the card you're missing.",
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
                            label = { Text("${card.name} (x$qty)", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = card.rarity.color.copy(alpha = 0.25f), selectedLabelColor = BoneWhite, containerColor = Obsidian, labelColor = AshGray)
                        )
                    }
                }
            }

            Text(
                if (requestOnlyMode) "3. Card You're Asking For" else "4. Request in Return",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray)
            )
            if (!requestOnlyMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !requestCoinsMode, onClick = { requestCoinsMode = false }, label = { Text("Card Swap") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonPrimary, selectedLabelColor = BoneWhite, containerColor = Obsidian))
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
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = wantedSearchQuery,
                    onValueChange = { wantedSearchQuery = it },
                    placeholder = { Text("Search missing cards by name or #…", style = MaterialTheme.typography.bodySmall.copy(color = AshGray)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AshGray, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (wantedSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { wantedSearchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = AshGray, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("trade_wanted_search_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = missingOnly,
                        onClick = { missingOnly = !missingOnly },
                        label = { Text("Missing Only ($missingTotalCount)", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoinGold.copy(alpha = 0.22f),
                            selectedLabelColor = CoinGold,
                            containerColor = Obsidian,
                            labelColor = AshGray
                        ),
                        modifier = Modifier.testTag("trade_wanted_missing_chip")
                    )
                    Text(
                        text = "${filteredWantedCards.size} shown",
                        style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 10.5.sp)
                    )
                }
                if (filteredWantedCards.isEmpty()) {
                    Text(
                        text = "No cards match your search.",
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
                            val isMissing = (collection[card.id] ?: 0) == 0
                            val numPrefix = if (card.cardNumber > 0) "#${card.cardNumber} " else ""
                            FilterChip(
                                selected = selectedWantedCardId == card.id,
                                onClick = { selectedWantedCardId = card.id },
                                label = {
                                    Text(
                                        text = "$numPrefix${card.name} (${card.rarity.shortCode})${if (isMissing) " · Missing" else ""}",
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

            if (isMismatch) FairTradeWarningBanner()

            val effectiveOfferedId = if (requestOnlyMode) TRADE_REQUEST_NO_OFFER else selectedOfferedId
            val canSubmit = effectiveOfferedId != null &&
                (!initialDirectMode || friendCode.isNotBlank()) &&
                (if (!requestOnlyMode && requestCoinsMode) parsedCoins != null else selectedWantedCardId != null)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    FitButtonText(text = "CANCEL", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                }
                Button(
                    onClick = {
                        onSubmit(
                            effectiveOfferedId!!,
                            if (!requestOnlyMode && requestCoinsMode) null else selectedWantedCardId,
                            if (!requestOnlyMode && requestCoinsMode) parsedCoins else null,
                            if (initialDirectMode) friendCode else null
                        )
                    },
                    enabled = canSubmit,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("submit_trade_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    FitButtonText(
                        text = when {
                            requestOnlyMode -> "SEND REQUEST"
                            initialDirectMode -> "SEND"
                            else -> "POST"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
