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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MonetizationOn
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.model.TradeListing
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
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var isDirectTradeMode by remember { mutableStateOf(false) }
    var confirmAcceptListing by remember { mutableStateOf<TradeListing?>(null) }
    var showFriends by remember { mutableStateOf(false) }

    val catalogById = remember(catalog) { catalog.associateBy { it.id } }
    val incomingTrades = remember(trades) { trades.filter { !it.isMine } }
    val myTrades = remember(trades) { trades.filter { it.isMine } }
    val duplicateCards = remember(catalog, collection) {
        catalog.filter { (collection[it.id] ?: 0) > 1 }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Trade Hub", style = MaterialTheme.typography.displayMedium)
                    Text(
                        if (player.friendCode.isNotBlank()) "Your Code: ${player.friendCode}" else "Loading code...",
                        style = MaterialTheme.typography.bodySmall.copy(color = CoinGold, fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        "Friend-code trades only · Incoming offers are addressed to you",
                        style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 10.sp)
                    )
                }
                OutlinedButton(
                    onClick = { isDirectTradeMode = true; showCreateDialog = true },
                    enabled = duplicateCards.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("direct_trade_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Direct Trade", tint = if (duplicateCards.isNotEmpty()) BoneWhite else AshGray, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("DIRECT", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                }
                OutlinedButton(
                    onClick = { showFriends = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("friends_button")
                ) {
                    Text("FRIENDS", style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp))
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
                text = { Text("Incoming (${incomingTrades.size})", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)) },
                modifier = Modifier.testTag("trade_tab_marketplace")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("My Trades (${myTrades.size})", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)) },
                modifier = Modifier.testTag("trade_tab_my_trades")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("History (${tradeHistory.size})", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)) },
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
                        onClick = { isDirectTradeMode = true; showCreateDialog = true },
                        enabled = duplicateCards.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("post_trade_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary, disabledContainerColor = Color(0xFF27272A))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (duplicateCards.isNotEmpty()) "SEND DUPLICATE TO FRIEND" else "NEED DUPLICATE TO SEND",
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
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CryptSurface).border(1.dp, ZincBorder, RoundedCornerShape(12.dp)).padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.offeredCardId, style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite))
                                Text(entry.outcome, style = MaterialTheme.typography.bodySmall.copy(color = if (entry.outcome == "COMPLETED") CoinGold else AshGray))
                            }
                            Text("${entry.wantedCoins?.let { "$it coins" } ?: entry.wantedCardId ?: "card swap"}", style = MaterialTheme.typography.bodySmall.copy(color = AshGray))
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
        val isUnfair = wanted != null && offered != null && offered.rarity != wanted.rarity

        AlertDialog(
            onDismissRequest = { confirmAcceptListing = null },
            containerColor = CryptSurface,
            title = { Text("Confirm Exchange", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            },
            confirmButton = {
                Button(
                    onClick = { onAcceptTrade(pending.id); confirmAcceptListing = null },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) { Text("ACCEPT", style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { confirmAcceptListing = null }) {
                    Text("CANCEL", style = MaterialTheme.typography.labelLarge.copy(color = AshGray))
                }
            }
        )
    }

    if (showCreateDialog) {
        CreateTradeModal(
            catalog = catalog,
            duplicateCards = duplicateCards,
            collection = collection,
            initialDirectMode = isDirectTradeMode,
            onDismiss = { showCreateDialog = false },
            onSubmit = { offered, wantedCard, wantedCoins, friendCode ->
                onCreateTrade(offered, wantedCard, wantedCoins, friendCode) {
                    showCreateDialog = false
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
    val offered = catalogById[listing.offeredCardId]
    val wanted = listing.wantedCardId?.let { catalogById[it] }
    val isMismatch = offered != null && wanted != null && offered.rarity != wanted.rarity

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
                    if (listing.targetFriendCode != null) "DIRECT → ${listing.targetFriendCode}" else "YOUR LISTING"
                } else listing.sellerName,
                style = MaterialTheme.typography.labelLarge.copy(color = if (listing.isMine) CoinGold else BoneWhite, fontSize = 11.sp)
            )
            Text(if (listing.isMine) "IN ESCROW" else listing.sellerCode, style = MaterialTheme.typography.labelSmall.copy(color = AshGray))
        }
        Spacer(modifier = Modifier.height(10.dp))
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
        if (isMismatch) {
            Spacer(modifier = Modifier.height(10.dp))
            FairTradeWarningBanner()
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (listing.isMine) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("cancel_trade_${listing.id}"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp), tint = CrimsonPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("CANCEL & RECLAIM", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
            }
        } else {
            Button(
                onClick = onAccept,
                enabled = canAfford,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("accept_trade_${listing.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary, disabledContainerColor = Color(0xFF27272A))
            ) {
                val label = when {
                    canAfford -> "ACCEPT TRADE"
                    listing.wantedCoins != null -> "NEED ${listing.wantedCoins} COINS"
                    else -> "MISSING REQUESTED CARD"
                }
                Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) { Text("ADD", style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp)) }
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
                            Text(request.senderName, style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite))
                            Text(request.senderCode, style = MaterialTheme.typography.bodySmall.copy(color = CoinGold))
                        }
                        if (request.recipientId == request.senderId) {
                            Text("", modifier = Modifier.size(0.dp))
                        } else {
                            Button(onClick = { onRespond(request.id, true) }, contentPadding = PaddingValues(horizontal = 10.dp), colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)) { Text("ACCEPT", fontSize = 9.sp) }
                            OutlinedButton(onClick = { onRespond(request.id, false) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("DECLINE", fontSize = 9.sp) }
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
                            Text(friend.name, style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite))
                            Text(friend.friendCode, style = MaterialTheme.typography.bodySmall.copy(color = CoinGold))
                        }
                        TextButton(onClick = { onBlock(friend.id) }) { Text("BLOCK", color = WarningAmber, fontSize = 10.sp) }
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
    collection: Map<String, Int>,
    initialDirectMode: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (offeredId: String, wantedCardId: String?, wantedCoins: Int?, friendCode: String?) -> Unit
) {
    var selectedOfferedId by remember { mutableStateOf(duplicateCards.firstOrNull()?.id) }
    var requestCoinsMode by remember { mutableStateOf(false) }
    var selectedWantedCardId by remember { mutableStateOf(catalog.firstOrNull()?.id) }
    var wantedCoinsText by remember { mutableStateOf("100") }
    var friendCode by remember { mutableStateOf("") }

    val byId = remember(catalog) { catalog.associateBy { it.id } }
    val offeredCard = selectedOfferedId?.let { byId[it] }
    val wantedCard = if (!requestCoinsMode) selectedWantedCardId?.let { byId[it] } else null
    val isMismatch = offeredCard != null && wantedCard != null && offeredCard.rarity != wantedCard.rarity
    val parsedCoins = wantedCoinsText.toIntOrNull()?.takeIf { it > 0 }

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
            Text(if (initialDirectMode) "Send Direct Trade" else "Create Trade Listing", style = MaterialTheme.typography.headlineMedium)

            if (duplicateCards.isEmpty()) {
                Text("You need at least 1 duplicate copy (x2 or more) of a card before offering it for trade.", style = MaterialTheme.typography.bodyMedium.copy(color = AshGray))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)) {
                    Text("GOT IT", style = MaterialTheme.typography.labelLarge)
                }
                return@Column
            }

            if (initialDirectMode) {
                OutlinedTextField(
                    value = friendCode,
                    onValueChange = { friendCode = it },
                    label = { Text("Friend Code or Username") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("friend_code_input")
                )
            }

            Text("1. Offer a Duplicate", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray))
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

            Text("2. Request in Return", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !requestCoinsMode, onClick = { requestCoinsMode = false }, label = { Text("Card Swap") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonPrimary, selectedLabelColor = BoneWhite, containerColor = Obsidian))
                FilterChip(selected = requestCoinsMode, onClick = { requestCoinsMode = true }, label = { Text("Coins") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoinGold.copy(alpha = 0.25f), selectedLabelColor = CoinGold, containerColor = Obsidian))
            }

            if (requestCoinsMode) {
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
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    catalog.filter { it.id != selectedOfferedId }.forEach { card ->
                        FilterChip(
                            selected = selectedWantedCardId == card.id,
                            onClick = { selectedWantedCardId = card.id },
                            label = { Text("${card.name} (${card.rarity.shortCode})", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = card.rarity.color.copy(alpha = 0.25f), selectedLabelColor = BoneWhite, containerColor = Obsidian, labelColor = AshGray)
                        )
                    }
                }
            }

            if (isMismatch) FairTradeWarningBanner()

            val canSubmit = selectedOfferedId != null &&
                (!initialDirectMode || friendCode.isNotBlank()) &&
                (if (requestCoinsMode) parsedCoins != null else selectedWantedCardId != null)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("CANCEL", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                }
                Button(
                    onClick = {
                        onSubmit(
                            selectedOfferedId!!,
                            if (requestCoinsMode) null else selectedWantedCardId,
                            if (requestCoinsMode) parsedCoins else null,
                            if (initialDirectMode) friendCode else null
                        )
                    },
                    enabled = canSubmit,
                    modifier = Modifier.weight(1.2f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Text(if (initialDirectMode) "SEND" else "POST", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
