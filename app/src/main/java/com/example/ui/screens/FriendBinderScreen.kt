package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FriendBinderState
import com.example.model.HorrorCard
import com.example.model.Rarity
import com.example.ui.components.CardTile
import com.example.ui.components.CollectionProgress
import com.example.ui.components.EmptyCollectionState
import com.example.ui.components.GothicSegmentedTabs
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.HorrorCardView
import com.example.ui.components.LiquidGlassBottomSheet
import com.example.ui.components.LiquidGlassFloatingIconButton
import com.example.ui.components.LocalLiquidGlassSheetHost
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

private enum class FriendBinderTab {
    OWNED,
    WISHLIST,
    YOU_NEED,
    SPARES
}

@Composable
fun FriendBinderScreen(
    state: FriendBinderState,
    catalog: List<HorrorCard>,
    myCollection: Map<String, Int>,
    myWishlist: Set<String>,
    onToggleMyWishlist: (String) -> Unit,
    onStartTrade: (friendCode: String, wantedCardId: String?, offeredCardId: String?) -> Unit,
    onGiftFriend: (friendId: String, cardId: String?, preferCoins: Boolean) -> Unit = { _, _, _ -> },
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember(state.friend.id) { mutableStateOf(FriendBinderTab.OWNED) }
    var rarityFilter by remember(state.friend.id) { mutableStateOf<Rarity?>(null) }
    var searchQuery by remember(state.friend.id) { mutableStateOf("") }
    var inspectedCardId by remember(state.friend.id) { mutableStateOf<String?>(null) }

    val friendBackdrop = rememberLayerBackdrop()
    val friend = state.friend
    val friendCollection = state.collection
    val friendWishlist = state.wishlist

    val friendOwnedCards = remember(catalog, friendCollection) {
        catalog.filter { (friendCollection[it.id] ?: 0) > 0 }
    }
    val friendWishlistCards = remember(catalog, friendWishlist) {
        catalog.filter { it.id in friendWishlist }
    }
    val cardsYouNeed = remember(friendOwnedCards, myCollection, myWishlist, friendCollection) {
        friendOwnedCards
            .filter { (myCollection[it.id] ?: 0) == 0 }
            .sortedWith(
                compareByDescending<HorrorCard> { it.id in myWishlist }
                    .thenByDescending { (friendCollection[it.id] ?: 0) > 1 }
                    .thenByDescending { it.rarity.rank }
                    .thenBy { if (it.cardNumber > 0) it.cardNumber else Int.MAX_VALUE }
            )
    }
    val friendSpareCards = remember(friendOwnedCards, friendCollection, myCollection, myWishlist) {
        friendOwnedCards
            .filter { (friendCollection[it.id] ?: 0) > 1 }
            .sortedWith(
                compareByDescending<HorrorCard> { it.id in myWishlist }
                    .thenByDescending { (myCollection[it.id] ?: 0) == 0 }
                    .thenByDescending { it.rarity.rank }
                    .thenBy { if (it.cardNumber > 0) it.cardNumber else Int.MAX_VALUE }
            )
    }

    // Mutual trade helpers
    val myDuplicatesFriendWants = remember(friendWishlistCards, myCollection) {
        friendWishlistCards.filter { (myCollection[it.id] ?: 0) > 1 }
    }
    val friendSparesYouNeed = remember(cardsYouNeed, friendCollection) {
        cardsYouNeed.filter { (friendCollection[it.id] ?: 0) > 1 }
    }
    val friendHasOnMyWishlist = remember(friendOwnedCards, myWishlist) {
        friendOwnedCards.count { it.id in myWishlist }
    }

    val displayedCards = remember(
        selectedTab,
        friendOwnedCards,
        friendWishlistCards,
        cardsYouNeed,
        friendSpareCards,
        rarityFilter,
        searchQuery,
        myCollection
    ) {
        val q = searchQuery.trim().lowercase()
        val base = when (selectedTab) {
            FriendBinderTab.OWNED -> friendOwnedCards
            FriendBinderTab.WISHLIST -> friendWishlistCards.sortedWith(
                compareByDescending<HorrorCard> { (myCollection[it.id] ?: 0) > 1 }
                    .thenByDescending { (myCollection[it.id] ?: 0) > 0 }
                    .thenByDescending { it.rarity.rank }
            )
            FriendBinderTab.YOU_NEED -> cardsYouNeed
            FriendBinderTab.SPARES -> friendSpareCards
        }
        base.filter { card ->
            val matchesRarity = rarityFilter == null || card.rarity == rarityFilter
            val formattedNum = if (card.cardNumber > 0) "#${card.cardNumber.toString().padStart(3, '0')}" else ""
            val matchesSearch = q.isEmpty() ||
                card.name.lowercase().contains(q) ||
                card.category.displayName.lowercase().contains(q) ||
                card.rarity.displayName.lowercase().contains(q) ||
                (card.cardNumber > 0 && (card.cardNumber.toString().contains(q) || formattedNum.contains(q)))
            matchesRarity && matchesSearch
        }
    }

    // Keep LiquidGlassBottomSheet rendered inline inside this full-screen overlay as a sibling of friendBackdrop
    CompositionLocalProvider(LocalLiquidGlassSheetHost provides null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(HexBackground)
                .testTag("friend_binder_screen"),
            contentAlignment = Alignment.TopCenter
        ) {
            // Layer 1: Backdrop source content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .layerBackdrop(friendBackdrop)
            ) {
                // Header with safe top clearance for floating back button
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(BurgundyContainer.copy(alpha = 0.55f), HexCharcoal)
                            )
                        )
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 60.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${friend.name}'s Vault",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PirataOneFontFamily,
                                    color = TextPrimary,
                                    fontSize = 26.sp
                                )
                            )
                            Text(
                                text = "${friend.friendCode} · ${friendWishlist.size} wishlisted",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall.copy(color = TarnishedGold)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SecondaryActionButton(
                                text = "GIFT",
                                icon = Icons.Default.CardGiftcard,
                                borderColor = TarnishedGold.copy(alpha = 0.7f),
                                contentColor = TarnishedGold,
                                onClick = {
                                    val wishCard = myDuplicatesFriendWants.firstOrNull()?.id
                                    onGiftFriend(friend.id, wishCard, false)
                                },
                                height = 48.dp,
                                modifier = Modifier.testTag("friend_binder_gift_button")
                            )
                            PrimaryActionButton(
                                text = "TRADE",
                                icon = Icons.Default.SwapHoriz,
                                onClick = {
                                    // Duplicate-only rule: only auto-pick cards the friend has duplicates of (2+ copies)
                                    val autoWanted = friendSparesYouNeed.firstOrNull()?.id
                                    val autoOffer = myDuplicatesFriendWants.firstOrNull()?.id
                                    onStartTrade(friend.friendCode, autoWanted, autoOffer)
                                },
                                containerColor = BloodRed,
                                height = 48.dp,
                                modifier = Modifier.testTag("friend_binder_quick_trade_button")
                            )
                        }
                    }

                    CollectionProgress(ownedUnique = friendOwnedCards.size, totalCatalog = catalog.size)

                    // Smart Mutual Trade Highlights Strip
                    if (!state.isLoading && state.errorMessage == null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TradeMatchPill(
                                label = "YOU NEED",
                                count = cardsYouNeed.size,
                                subtext = if (friendHasOnMyWishlist > 0) "$friendHasOnMyWishlist on your wishlist" else "${friendSparesYouNeed.size} spare copies",
                                accentColor = if (friendHasOnMyWishlist > 0) BrightCrimson else TarnishedGold,
                                selected = selectedTab == FriendBinderTab.YOU_NEED,
                                onClick = { selectedTab = FriendBinderTab.YOU_NEED },
                                modifier = Modifier.weight(1f)
                            )
                            TradeMatchPill(
                                label = "THEY WANT",
                                count = friendWishlist.size,
                                subtext = if (myDuplicatesFriendWants.isNotEmpty()) "${myDuplicatesFriendWants.size} you can offer!" else "See their wishlist",
                                accentColor = if (myDuplicatesFriendWants.isNotEmpty()) SuccessEmerald else TarnishedGold,
                                selected = selectedTab == FriendBinderTab.WISHLIST,
                                onClick = { selectedTab = FriendBinderTab.WISHLIST },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Segmented Tabs
                    GothicSegmentedTabs(
                        options = FriendBinderTab.entries,
                        selected = selectedTab,
                        labelFor = { tab ->
                            when (tab) {
                                FriendBinderTab.OWNED -> "Vault (${friendOwnedCards.size})"
                                FriendBinderTab.WISHLIST -> "Wishlist (${friendWishlistCards.size})"
                                FriendBinderTab.YOU_NEED -> "Need (${cardsYouNeed.size})"
                                FriendBinderTab.SPARES -> "Spares (${friendSpareCards.size})"
                            }
                        },
                        onSelect = { selectedTab = it },
                        testTagPrefix = "friend_binder_tab"
                    )

                    // Compact Rarity Filter Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Rarity.entries.forEach { rarity ->
                            val isSelected = rarityFilter == rarity
                            val chipShape = RoundedCornerShape(HexDeckTokens.ButtonCorner)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(chipShape)
                                    .background(if (isSelected) rarity.color.copy(alpha = 0.22f) else HexBackground)
                                    .border(
                                        width = if (isSelected) 1.2.dp else 0.8.dp,
                                        color = if (isSelected) rarity.color else AntiqueBorder.copy(alpha = 0.5f),
                                        shape = chipShape
                                    )
                                    .clickable {
                                        rarityFilter = if (rarityFilter == rarity) null else rarity
                                    }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = rarity.shortCode,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = rarity.color,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    // Search Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Search ${friend.name}'s cards…",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrightCrimson,
                            unfocusedBorderColor = HexBorder,
                            focusedContainerColor = HexBackground,
                            unfocusedContainerColor = HexBackground,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = BrightCrimson
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("friend_binder_search_input")
                    )
                }
                HorizontalDivider(color = HexBorder, thickness = 0.75.dp)

                // Main Grid / Loading / Error / Empty
                when {
                    state.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = BrightCrimson)
                                Text(
                                    text = "Opening ${friend.name}'s Vault…",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                )
                            }
                        }
                    }

                    state.errorMessage != null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyCollectionState(
                                title = "Vault Unavailable",
                                subtitle = state.errorMessage,
                                actionLabel = "GO BACK",
                                onAction = onBack
                            )
                        }
                    }

                    state.isNotSyncedYet -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyCollectionState(
                                title = "Waiting for ${friend.name}'s Vault",
                                subtitle = "${friend.name} hasn't opened HexDeck since friend binders launched. Once they open the app, their live Vault & Wishlist will appear here automatically.",
                                actionLabel = "GO BACK",
                                onAction = onBack
                            )
                        }
                    }

                    displayedCards.isEmpty() -> {
                        val (emptyTitle, emptySubtitle) = when (selectedTab) {
                            FriendBinderTab.WISHLIST -> "No Wishlisted Cards Yet" to "${friend.name} hasn't added any cards to their wishlist yet."
                            FriendBinderTab.YOU_NEED -> "Nothing Missing Here" to "You already own every card shown in ${friend.name}'s Vault."
                            FriendBinderTab.SPARES -> "No Spare Duplicates" to "${friend.name} doesn't have duplicate copies matching these filters right now."
                            FriendBinderTab.OWNED -> "No Cards Found" to "Try clearing your search or rarity filter, or wait for ${friend.name} to open more packs."
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyCollectionState(
                                title = emptyTitle,
                                subtitle = emptySubtitle,
                                actionLabel = if (searchQuery.isNotEmpty() || rarityFilter != null) "RESET FILTERS" else null,
                                onAction = if (searchQuery.isNotEmpty() || rarityFilter != null) {
                                    {
                                        searchQuery = ""
                                        rarityFilter = null
                                    }
                                } else null
                            )
                        }
                    }

                    else -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val columnCount = if (maxWidth >= 520.dp) 3 else 2
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(columnCount),
                                contentPadding = PaddingValues(
                                    start = 14.dp,
                                    end = 14.dp,
                                    top = 14.dp,
                                    bottom = 24.dp
                                ),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .navigationBarsPadding()
                                    .testTag("friend_binder_card_grid")
                            ) {
                                items(displayedCards, key = { it.id }) { card ->
                                    val friendQty = friendCollection[card.id] ?: 0
                                    val myQty = myCollection[card.id] ?: 0
                                    val onMyWishlist = card.id in myWishlist
                                    val onTheirWishlist = card.id in friendWishlist

                                    val (badgeText, badgeColor) = when {
                                        selectedTab == FriendBinderTab.WISHLIST && myQty > 1 -> "YOU HAVE ×$myQty" to SuccessEmerald
                                        selectedTab == FriendBinderTab.WISHLIST && myQty == 1 -> "YOU OWN 1" to TarnishedGold
                                        onTheirWishlist && myQty > 1 -> "THEY WANT" to SuccessEmerald
                                        myQty == 0 && friendQty > 1 -> "SPARE · NEED" to TarnishedGold
                                        myQty == 0 && friendQty > 0 -> "YOU NEED" to BrightCrimson
                                        else -> null to BrightCrimson
                                    }

                                    val actionLabel = when {
                                        selectedTab == FriendBinderTab.WISHLIST && myQty > 1 -> "Offer / Gift"
                                        selectedTab == FriendBinderTab.WISHLIST && myQty == 1 -> "Gift Card"
                                        friendQty > 1 && myQty == 0 -> "Request"
                                        friendQty > 1 -> "Trade"
                                        else -> null
                                    }

                                    CardTile(
                                        card = card,
                                        cardIndex = card.cardNumber.takeIf { it > 0 },
                                        isOwned = friendQty > 0 || selectedTab == FriendBinderTab.WISHLIST,
                                        ownedCount = friendQty,
                                        isWishlisted = onMyWishlist,
                                        contextBadge = badgeText,
                                        contextBadgeColor = badgeColor,
                                        onClick = { inspectedCardId = card.id },
                                        actionLabel = actionLabel,
                                        onActionClick = actionLabel?.let {
                                            {
                                                if (selectedTab == FriendBinderTab.WISHLIST && myQty >= 1) {
                                                    onGiftFriend(friend.id, card.id, false)
                                                } else if (friendQty > 1) {
                                                    val suggestedOffer = myDuplicatesFriendWants.firstOrNull()?.id
                                                    onStartTrade(friend.friendCode, card.id, suggestedOffer)
                                                }
                                            }
                                        },
                                        modifier = Modifier.testTag("friend_binder_card_${card.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Layer 2: Floating Liquid Glass Back Bar (sibling of friendBackdrop)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LiquidGlassFloatingIconButton(
                    backdrop = friendBackdrop,
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Back from friend binder",
                    onClick = onBack,
                    iconSize = 24.dp,
                    modifier = Modifier.testTag("friend_binder_back_button")
                )
                Text(
                    text = "FRIEND BINDER",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TarnishedGold,
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Box(modifier = Modifier.size(48.dp))
            }

            // Layer 3: Liquid Glass Card Action Sheet (sibling of friendBackdrop)
            inspectedCardId?.let { cardId ->
                val card = catalog.firstOrNull { it.id == cardId }
                if (card != null) {
                    val friendQty = friendCollection[card.id] ?: 0
                    val myQty = myCollection[card.id] ?: 0
                    val onMyWishlist = card.id in myWishlist
                    val onTheirWishlist = card.id in friendWishlist
                    val suggestedOffer = myDuplicatesFriendWants.firstOrNull { it.id != card.id }
                    val suggestedWant = friendSparesYouNeed.firstOrNull { it.id != card.id }

                    LiquidGlassBottomSheet(
                        backdrop = friendBackdrop,
                        title = card.name,
                        subtitle = "${card.rarity.displayName} · ${card.totalPower} OVR",
                        onDismiss = { inspectedCardId = null }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorrorCardView(
                                card = card,
                                isOwned = true,
                                isCompact = true,
                                animateAmbientEffects = false,
                                modifier = Modifier.width(86.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${friend.name} owns: ×$friendQty",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (friendQty > 1) TarnishedGold else TextPrimary
                                    )
                                )
                                Text(
                                    text = "You own: ×$myQty",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (myQty == 0) BrightCrimson else TextSecondary
                                    )
                                )
                                if (onTheirWishlist) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = SuccessEmerald,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "On ${friend.name}'s Wishlist",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = SuccessEmerald,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                    }
                                }
                                if (card.lore.isNotBlank()) {
                                    Text(
                                        text = card.lore,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = HexBorder)

                        // Toggle on YOUR wishlist
                        SecondaryActionButton(
                            text = if (onMyWishlist) "REMOVE FROM MY WISHLIST" else "ADD TO MY WISHLIST",
                            icon = if (onMyWishlist) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            borderColor = if (onMyWishlist) BrightCrimson else TarnishedGold.copy(alpha = 0.6f),
                            contentColor = if (onMyWishlist) BrightCrimson else TextPrimary,
                            onClick = { onToggleMyWishlist(card.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("friend_card_toggle_wishlist")
                        )

                        // Gift directly to friend if you own a copy
                        if (myQty >= 1 && (onTheirWishlist || friendQty == 0)) {
                            SecondaryActionButton(
                                text = "GIFT THIS CARD TO ${friend.name.uppercase()}",
                                icon = Icons.Default.CardGiftcard,
                                borderColor = SuccessEmerald.copy(alpha = 0.7f),
                                contentColor = SuccessEmerald,
                                onClick = {
                                    inspectedCardId = null
                                    onGiftFriend(friend.id, card.id, false)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("friend_card_gift_action")
                            )
                        }

                        // Smart one-tap trade options
                        if (onTheirWishlist && myQty > 1) {
                            PrimaryActionButton(
                                text = "OFFER YOUR DUPLICATE TO ${friend.name.uppercase()}",
                                icon = Icons.Default.SwapHoriz,
                                containerColor = BloodRed,
                                onClick = {
                                    inspectedCardId = null
                                    onStartTrade(friend.friendCode, suggestedWant?.id, card.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("friend_card_offer_duplicate")
                            )
                        }

                        // Duplicate-only rule: friend must own 2+ copies before you can request it
                        if (friendQty >= 2) {
                            if (suggestedOffer != null) {
                                PrimaryActionButton(
                                    text = "SWAP ${suggestedOffer.name.uppercase()} FOR THIS",
                                    icon = Icons.Default.SwapHoriz,
                                    containerColor = BloodRed,
                                    onClick = {
                                        inspectedCardId = null
                                        onStartTrade(friend.friendCode, card.id, suggestedOffer.id)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("friend_card_smart_swap")
                                )
                                SecondaryActionButton(
                                    text = "JUST ASK ${friend.name.uppercase()} FOR DUPLICATE",
                                    borderColor = TarnishedGold.copy(alpha = 0.6f),
                                    contentColor = TarnishedGold,
                                    onClick = {
                                        inspectedCardId = null
                                        onStartTrade(friend.friendCode, card.id, null)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("friend_card_ask_only")
                                )
                            } else {
                                PrimaryActionButton(
                                    text = "REQUEST DUPLICATE FROM ${friend.name.uppercase()}",
                                    icon = Icons.Default.SwapHoriz,
                                    containerColor = BloodRed,
                                    onClick = {
                                        inspectedCardId = null
                                        onStartTrade(friend.friendCode, card.id, null)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("friend_card_request_trade")
                                )
                            }
                        } else if (friendQty == 1) {
                            Text(
                                text = "${friend.name} only owns 1 copy of this card. You can only request cards a friend has a duplicate of (×2+).",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TradeMatchPill(
    label: String,
    count: Int,
    subtext: String,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(HexDeckTokens.TileCorner)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) accentColor.copy(alpha = 0.16f) else HexSurface)
            .border(
                width = if (selected) 1.2.dp else 0.9.dp,
                color = if (selected) accentColor else AntiqueBorder.copy(alpha = 0.65f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accentColor,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Text(
            text = subtext,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextSecondary,
                fontSize = 10.sp
            )
        )
    }
}
