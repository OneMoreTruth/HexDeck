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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.config.AppConfig
import com.example.model.FriendGift
import com.example.model.FriendProfile
import com.example.model.GiftDraft
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.formatCount
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.HorrorCardView
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.AshGray
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.Obsidian
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun FriendGiftsPanel(
    player: PlayerProfile,
    catalogById: Map<String, HorrorCard>,
    friendGifts: List<FriendGift>,
    activeFriendsCount: Int,
    onOpenSendGift: () -> Unit,
    onClaimGift: (String) -> Unit,
    onCancelGift: (String) -> Unit,
    contentBottomPadding: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val incomingGifts = remember(friendGifts) {
        friendGifts.filter { !it.isMine && it.status == "PENDING" }
    }
    val outgoingGifts = remember(friendGifts) {
        friendGifts.filter { it.isMine && it.status == "PENDING" }
    }
    val cardsUsed = player.cardsGiftedToday()
    val coinsUsed = player.coinsGiftedToday()
    val cardsRemaining = player.remainingDailyGiftCards()
    val coinsRemaining = player.remainingDailyGiftCoins()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("friend_gifts_panel"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 18.dp + contentBottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily Allowance Summary Card
        item(key = "gift_allowance_card") {
            val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(panelShape)
                    .background(HexSurface)
                    .border(1.dp, AntiqueBorder.copy(alpha = 0.6f), panelShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = TarnishedGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "DAILY GIFT ALLOWANCE",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TarnishedGold,
                                fontSize = 11.sp,
                                letterSpacing = 0.9.sp
                            )
                        )
                    }
                    Text(
                        text = "FRIENDS ONLY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontSize = 9.5.sp
                        )
                    )
                }

                // Cards cap bar
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Trading Cards Sent Today",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                        Text(
                            text = "$cardsUsed / ${AppConfig.MAX_DAILY_GIFT_CARDS} ($cardsRemaining left)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (cardsRemaining > 0) TextPrimary else WarningAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (cardsUsed.toFloat() / AppConfig.MAX_DAILY_GIFT_CARDS.toFloat()).coerceIn(0f, 1f) },
                        color = if (cardsRemaining > 0) BrightCrimson else WarningAmber,
                        trackColor = HexCharcoal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }

                // Coins cap bar
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Coins Sent Today",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                        Text(
                            text = "${formatCount(coinsUsed)} / ${formatCount(AppConfig.MAX_DAILY_GIFT_COINS)} (${formatCount(coinsRemaining)} left)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (coinsRemaining > 0) TarnishedGold else WarningAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (coinsUsed.toFloat() / AppConfig.MAX_DAILY_GIFT_COINS.toFloat()).coerceIn(0f, 1f) },
                        color = if (coinsRemaining > 0) TarnishedGold else WarningAmber,
                        trackColor = HexCharcoal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }

                PrimaryActionButton(
                    text = if (activeFriendsCount > 0) "SEND GIFT TO FRIEND" else "ADD A FRIEND TO GIFT",
                    onClick = onOpenSendGift,
                    icon = Icons.Default.CardGiftcard,
                    height = 48.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_send_gift_button")
                )
            }
        }

        // Incoming Pending Gifts
        if (incomingGifts.isNotEmpty()) {
            item(key = "incoming_gifts_header") {
                Text(
                    text = "INCOMING GIFTS (${incomingGifts.size})",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = TarnishedGold,
                        letterSpacing = 1.sp,
                        fontSize = 11.sp
                    )
                )
            }
            items(incomingGifts, key = { "in_${it.id}" }) { gift ->
                FriendGiftCard(
                    gift = gift,
                    card = gift.cardId?.let { catalogById[it] },
                    onClaim = { onClaimGift(gift.id) },
                    onCancel = {}
                )
            }
        }

        // Sent Pending Gifts
        if (outgoingGifts.isNotEmpty()) {
            item(key = "outgoing_gifts_header") {
                Text(
                    text = "SENT — AWAITING CLAIM (${outgoingGifts.size})",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = TextSecondary,
                        letterSpacing = 1.sp,
                        fontSize = 11.sp
                    )
                )
            }
            items(outgoingGifts, key = { "out_${it.id}" }) { gift ->
                FriendGiftCard(
                    gift = gift,
                    card = gift.cardId?.let { catalogById[it] },
                    onClaim = {},
                    onCancel = { onCancelGift(gift.id) }
                )
            }
        }

        if (incomingGifts.isEmpty() && outgoingGifts.isEmpty()) {
            item(key = "empty_gifts") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No pending friend gifts.\nSend trading cards (up to ${AppConfig.MAX_DAILY_GIFT_CARDS}/day) or coins (up to ${AppConfig.MAX_DAILY_GIFT_COINS}/day) to accepted friends.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendGiftCard(
    gift: FriendGift,
    card: HorrorCard?,
    onClaim: () -> Unit,
    onCancel: () -> Unit
) {
    val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(panelShape)
            .background(HexSurface)
            .border(
                1.dp,
                if (gift.isMine) AntiqueBorder.copy(alpha = 0.55f) else TarnishedGold.copy(alpha = 0.7f),
                panelShape
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (gift.isMine) "GIFT → ${gift.recipientName}" else "FROM ${gift.senderName}",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (gift.isMine) TextPrimary else TarnishedGold,
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (gift.isMine) "PENDING" else "READY TO CLAIM",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (gift.isMine) TextSecondary else BrightCrimson,
                    fontSize = 9.5.sp
                )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (gift.isCardGift && card != null) {
                HorrorCardView(
                    card = card,
                    isOwned = true,
                    isCompact = true,
                    animateAmbientEffects = false,
                    modifier = Modifier.width(82.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                        .background(HexBackground)
                        .border(1.dp, TarnishedGold.copy(alpha = 0.65f), RoundedCornerShape(HexDeckTokens.TileCorner)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (gift.isCoinGift) Icons.Default.MonetizationOn else Icons.Default.Style,
                        contentDescription = null,
                        tint = TarnishedGold,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (gift.isCardGift) {
                    Text(
                        text = card?.name ?: gift.cardId ?: "Trading Card",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (card != null) {
                        Text(
                            text = "${card.rarity.displayName} · ${card.totalPower} OVR",
                            style = MaterialTheme.typography.labelSmall.copy(color = card.rarity.color)
                        )
                    }
                } else {
                    Text(
                        text = "+${formatCount(gift.coins ?: 0)} Coins",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = TarnishedGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Coin tribute gift",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }

                if (!gift.message.isNullOrBlank()) {
                    Text(
                        text = "\"${gift.message}\"",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = BoneWhite.copy(alpha = 0.85f),
                            fontStyle = FontStyle.Italic
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (gift.isMine) {
            SecondaryActionButton(
                text = "CANCEL & RECLAIM",
                onClick = onCancel,
                icon = Icons.Default.DeleteOutline,
                borderColor = BrightCrimson.copy(alpha = 0.55f),
                contentColor = TextPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cancel_gift_${gift.id}")
            )
        } else {
            PrimaryActionButton(
                text = "CLAIM GIFT",
                onClick = onClaim,
                icon = Icons.Default.CardGiftcard,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("claim_gift_${gift.id}")
            )
        }
    }
}

@Composable
fun SendGiftModal(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    activeFriends: List<FriendProfile>,
    initialDraft: GiftDraft? = null,
    onGoToFriends: () -> Unit,
    onDismiss: () -> Unit,
    onSendCardGift: (friendId: String, cardId: String, message: String?) -> Unit,
    onSendCoinGift: (friendId: String, coins: Int, message: String?) -> Unit
) {
    val remainingCards = player.remainingDailyGiftCards()
    val remainingCoins = player.remainingDailyGiftCoins()
    val maxSendableCoins = minOf(remainingCoins, player.coins).coerceAtLeast(0)

    val ownedCards = remember(catalog, collection) {
        catalog
            .filter { (collection[it.id] ?: 0) > 0 }
            .sortedWith(
                compareByDescending<HorrorCard> { (collection[it.id] ?: 0) > 1 }
                    .thenByDescending { collection[it.id] ?: 0 }
                    .thenBy { if (it.cardNumber > 0) it.cardNumber else Int.MAX_VALUE }
            )
    }

    var selectedFriendId by remember(initialDraft, activeFriends) {
        mutableStateOf(
            initialDraft?.friendId?.takeIf { id -> activeFriends.any { it.id == id } }
                ?: activeFriends.firstOrNull()?.id
        )
    }
    var sendCoinsMode by remember(initialDraft, ownedCards.isEmpty(), remainingCards) {
        mutableStateOf(
            when {
                initialDraft?.cardId != null -> false
                initialDraft?.preferCoins == true -> true
                ownedCards.isEmpty() || remainingCards <= 0 -> true
                else -> false
            }
        )
    }
    var selectedCardId by remember(initialDraft, ownedCards) {
        mutableStateOf(
            initialDraft?.cardId?.takeIf { id -> (collection[id] ?: 0) > 0 }
                ?: ownedCards.firstOrNull()?.id
        )
    }
    var cardSearchQuery by remember { mutableStateOf("") }
    var sparesOnly by remember { mutableStateOf(false) }
    var coinsText by remember(maxSendableCoins) {
        mutableStateOf(minOf(100, maxSendableCoins).takeIf { it > 0 }?.toString() ?: "")
    }
    var giftNote by remember { mutableStateOf("") }

    val byId = remember(catalog) { catalog.associateBy { it.id } }
    val selectedCard = selectedCardId?.let { byId[it] }
    val parsedCoins = coinsText.toIntOrNull()?.takeIf { it > 0 }

    val filteredOwnedCards = remember(ownedCards, collection, cardSearchQuery, sparesOnly, selectedCardId) {
        val q = cardSearchQuery.trim().lowercase()
        ownedCards.filter { card ->
            val qty = collection[card.id] ?: 0
            (!sparesOnly || qty > 1 || card.id == selectedCardId) &&
                (q.isEmpty() ||
                    card.name.lowercase().contains(q) ||
                    card.rarity.displayName.lowercase().contains(q) ||
                    (card.cardNumber > 0 && (card.cardNumber.toString().contains(q) || "#${card.cardNumber.toString().padStart(3, '0')}".contains(q))))
        }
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
                text = "Send Friend Gift",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = PirataOneFontFamily,
                    color = TextPrimary
                )
            )
            Text(
                text = "Daily limits: ${remainingCards}/${AppConfig.MAX_DAILY_GIFT_CARDS} cards left · ${formatCount(remainingCoins)}/${formatCount(AppConfig.MAX_DAILY_GIFT_COINS)} coins left.",
                style = MaterialTheme.typography.bodySmall.copy(color = TarnishedGold)
            )

            if (activeFriends.isEmpty()) {
                Text(
                    text = "Gifts can only be sent to accepted friends. Add a friend using their friend code first.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = AshGray)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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

            Text(
                text = "1. Select an Accepted Friend",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray)
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeFriends.forEach { friend ->
                    FilterChip(
                        selected = selectedFriendId == friend.id,
                        onClick = { selectedFriendId = friend.id },
                        label = { Text("${friend.name} (${friend.friendCode})", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoinGold.copy(alpha = 0.25f),
                            selectedLabelColor = CoinGold,
                            containerColor = Obsidian,
                            labelColor = AshGray
                        ),
                        modifier = Modifier.testTag("gift_friend_chip_${friend.id}")
                    )
                }
            }

            Text(
                text = "2. Choose Gift Type",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !sendCoinsMode,
                    onClick = { sendCoinsMode = false },
                    label = { Text("Trading Card ($remainingCards left)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonPrimary,
                        selectedLabelColor = BoneWhite,
                        containerColor = Obsidian,
                        labelColor = AshGray
                    ),
                    modifier = Modifier.testTag("gift_type_card")
                )
                FilterChip(
                    selected = sendCoinsMode,
                    onClick = { sendCoinsMode = true },
                    label = { Text("Coins ($remainingCoins left)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoinGold.copy(alpha = 0.25f),
                        selectedLabelColor = CoinGold,
                        containerColor = Obsidian,
                        labelColor = AshGray
                    ),
                    modifier = Modifier.testTag("gift_type_coins")
                )
            }

            if (!sendCoinsMode) {
                if (remainingCards <= 0) {
                    GiftCapWarningBanner("Daily limit reached: you have already gifted ${AppConfig.MAX_DAILY_GIFT_CARDS} trading cards today.")
                } else if (ownedCards.isEmpty()) {
                    GiftCapWarningBanner("You have no cards in your Vault to gift yet. Open a booster pack first.")
                } else {
                    Text(
                        text = "3. Choose a Card to Gift",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray)
                    )
                    OutlinedTextField(
                        value = cardSearchQuery,
                        onValueChange = { cardSearchQuery = it },
                        placeholder = { Text("Search your cards by name or #…", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (cardSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { cardSearchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val spareCount = ownedCards.count { (collection[it.id] ?: 0) > 1 }
                        FilterChip(
                            selected = sparesOnly,
                            onClick = { sparesOnly = !sparesOnly },
                            label = { Text("Duplicates Only ($spareCount)", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoinGold.copy(alpha = 0.22f),
                                selectedLabelColor = CoinGold,
                                containerColor = Obsidian,
                                labelColor = AshGray
                            )
                        )
                        Text(
                            text = "${filteredOwnedCards.size} shown",
                            style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 10.5.sp)
                        )
                    }
                    if (filteredOwnedCards.isEmpty()) {
                        Text(
                            text = "No matching cards found.",
                            style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                        )
                    } else {
                        val shown = remember(filteredOwnedCards, selectedCardId) {
                            val current = filteredOwnedCards.firstOrNull { it.id == selectedCardId }
                            if (current != null) {
                                (listOf(current) + filteredOwnedCards.filter { it.id != selectedCardId }).take(40)
                            } else {
                                filteredOwnedCards.take(40)
                            }
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            shown.forEach { card ->
                                val qty = collection[card.id] ?: 0
                                val tag = if (qty > 1) "×$qty" else "Last"
                                FilterChip(
                                    selected = selectedCardId == card.id,
                                    onClick = { selectedCardId = card.id },
                                    label = {
                                        Text(
                                            text = "${card.name} ($tag)",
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

                    if (selectedCard != null) {
                        val qty = collection[selectedCard.id] ?: 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                                .background(HexBackground)
                                .border(1.dp, selectedCard.rarity.color.copy(alpha = 0.45f), RoundedCornerShape(HexDeckTokens.TileCorner))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorrorCardView(
                                card = selectedCard,
                                isOwned = true,
                                isCompact = true,
                                animateAmbientEffects = false,
                                modifier = Modifier.width(54.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = selectedCard.name,
                                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${selectedCard.rarity.displayName} · You own ×$qty",
                                    style = MaterialTheme.typography.bodySmall.copy(color = selectedCard.rarity.color)
                                )
                                if (qty == 1) {
                                    Text(
                                        text = "Note: Gifting your only copy removes it from your Vault.",
                                        style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber, fontSize = 10.5.sp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "3. Choose Coin Amount (Max ${AppConfig.MAX_DAILY_GIFT_COINS}/day)",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = AshGray)
                )
                if (remainingCoins <= 0) {
                    GiftCapWarningBanner("Daily limit reached: you have already gifted ${AppConfig.MAX_DAILY_GIFT_COINS} coins today.")
                } else if (player.coins <= 0) {
                    GiftCapWarningBanner("You don't have any coins available to gift right now.")
                } else {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(50, 100, 250, 600).forEach { preset ->
                            val allowed = preset <= maxSendableCoins
                            FilterChip(
                                selected = parsedCoins == preset,
                                onClick = { if (allowed) coinsText = preset.toString() },
                                enabled = allowed,
                                label = { Text("$preset Coins") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CoinGold.copy(alpha = 0.25f),
                                    selectedLabelColor = CoinGold,
                                    containerColor = Obsidian,
                                    labelColor = AshGray
                                ),
                                modifier = Modifier.testTag("gift_coin_preset_$preset")
                            )
                        }
                    }
                    OutlinedTextField(
                        value = coinsText,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(4)
                            coinsText = digits
                        },
                        label = { Text("Coins to Gift (1–$maxSendableCoins)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gift_coins_input")
                    )
                    if (parsedCoins != null && parsedCoins > maxSendableCoins) {
                        GiftCapWarningBanner(
                            if (parsedCoins > remainingCoins) {
                                "Exceeds your remaining daily coin gift cap (${formatCount(remainingCoins)} Coins left today)."
                            } else {
                                "Exceeds your current balance (${formatCount(player.coins)} Coins)."
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = giftNote,
                onValueChange = { if (it.length <= 120) giftNote = it },
                label = { Text("Optional Note (max 120 chars)") },
                singleLine = true,
                shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                colors = textFieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            val canSubmit = selectedFriendId != null && if (sendCoinsMode) {
                parsedCoins != null && parsedCoins in 1..maxSendableCoins
            } else {
                remainingCards > 0 && selectedCardId != null && (collection[selectedCardId] ?: 0) > 0
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryActionButton(
                    text = "CANCEL",
                    onClick = onDismiss,
                    borderColor = AntiqueBorder,
                    modifier = Modifier.weight(1f)
                )
                PrimaryActionButton(
                    text = if (sendCoinsMode) "GIFT COINS" else "GIFT CARD",
                    onClick = {
                        val friendId = selectedFriendId ?: return@PrimaryActionButton
                        val trimmedNote = giftNote.trim().ifBlank { null }
                        if (sendCoinsMode) {
                            val amount = parsedCoins ?: return@PrimaryActionButton
                            onSendCoinGift(friendId, amount, trimmedNote)
                        } else {
                            val cardId = selectedCardId ?: return@PrimaryActionButton
                            onSendCardGift(friendId, cardId, trimmedNote)
                        }
                    },
                    enabled = canSubmit,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("submit_gift_button")
                )
            }
        }
    }
}

@Composable
private fun GiftCapWarningBanner(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
            .background(WarningAmber.copy(alpha = 0.14f))
            .border(1.dp, WarningAmber.copy(alpha = 0.6f), RoundedCornerShape(HexDeckTokens.TileCorner))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = WarningAmber,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                color = WarningAmber,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
