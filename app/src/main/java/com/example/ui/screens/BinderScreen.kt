package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BinderOwnershipFilter
import com.example.model.BinderSortOption
import com.example.model.FriendProfile
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.formatCount
import com.example.ui.components.CardDetailView
import com.example.ui.components.CardTile
import com.example.ui.components.CollectionProgress
import com.example.ui.components.EmptyCollectionState
import com.example.ui.components.GothicSegmentedTabs
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.LiquidGlassBottomSheet
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun BinderScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    wishlist: Set<String> = emptySet(),
    friends: List<FriendProfile> = emptyList(),
    recentPullCardIds: List<String>,
    ownershipFilter: BinderOwnershipFilter,
    rarityFilter: Rarity?,
    onSetOwnershipFilter: (BinderOwnershipFilter) -> Unit,
    onSetRarityFilter: (Rarity?) -> Unit,
    onSacrificeDuplicate: (String) -> Unit,
    onBulkBurnDuplicates: (Set<String>) -> Unit,
    onToggleWishlist: (String) -> Unit = {},
    onOpenFriendBinder: (FriendProfile) -> Unit = {},
    onRequestTrade: (String) -> Unit = {},
    contentBottomPadding: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var sortOption by remember { mutableStateOf(BinderSortOption.NUMBER) }
    var recentOnly by remember { mutableStateOf(false) }
    var wishlistOnly by remember { mutableStateOf(false) }
    var inspectedCardId by remember { mutableStateOf<String?>(null) }
    var showBulkBurnSheet by remember { mutableStateOf(false) }

    val vaultBackdrop = rememberLayerBackdrop()
    val activeFriends = remember(friends) { friends.filter { it.status == "ACTIVE" } }

    val ownedUniqueCount = remember(collection, catalog) {
        catalog.count { (collection[it.id] ?: 0) > 0 }
    }
    val missingCount = (catalog.size - ownedUniqueCount).coerceAtLeast(0)
    val rarityCounts = remember(collection, catalog) {
        Rarity.entries.associateWith { r ->
            catalog.count { it.rarity == r && (collection[it.id] ?: 0) > 0 }
        }
    }
    val duplicateCards = remember(catalog, collection) {
        catalog.filter { (collection[it.id] ?: 0) > 1 }
    }
    val totalDuplicateCopies = remember(duplicateCards, collection) {
        duplicateCards.sumOf { ((collection[it.id] ?: 0) - 1).coerceAtLeast(0) }
    }
    val totalDuplicateShardValue = remember(duplicateCards, collection) {
        duplicateCards.sumOf { card ->
            val dups = ((collection[card.id] ?: 0) - 1).coerceAtLeast(0)
            dups * card.rarity.burnValue
        }
    }
    val recentSet = remember(recentPullCardIds) { recentPullCardIds.toSet() }

    val filteredCards = remember(catalog, collection, wishlist, ownershipFilter, rarityFilter, searchQuery, sortOption, recentOnly, wishlistOnly, recentSet) {
        val q = searchQuery.trim().lowercase()
        val base = catalog.filter { card ->
            val owned = (collection[card.id] ?: 0) > 0
            val matchesOwnership = when (ownershipFilter) {
                BinderOwnershipFilter.ALL -> true
                BinderOwnershipFilter.OWNED -> owned
                BinderOwnershipFilter.MISSING -> !owned
            }
            val matchesRarity = rarityFilter == null || card.rarity == rarityFilter
            val matchesRecent = !recentOnly || card.id in recentSet
            val matchesWishlist = !wishlistOnly || card.id in wishlist
            val formattedNumber = if (card.cardNumber > 0) "#${card.cardNumber.toString().padStart(3, '0')}" else ""
            val matchesSearch = q.isEmpty() ||
                card.name.lowercase().contains(q) ||
                card.category.displayName.lowercase().contains(q) ||
                card.rarity.displayName.lowercase().contains(q) ||
                (card.cardNumber > 0 && (card.cardNumber.toString().contains(q) || formattedNumber.contains(q)))
            matchesOwnership && matchesRarity && matchesRecent && matchesWishlist && matchesSearch
        }
        when (sortOption) {
            BinderSortOption.NUMBER -> base.sortedWith(
                compareBy<HorrorCard> { if (it.cardNumber > 0) it.cardNumber else Int.MAX_VALUE }
                    .thenBy { it.name }
            )
            BinderSortOption.RARITY -> base.sortedWith(
                compareByDescending<HorrorCard> { it.rarity.rank }
                    .thenBy { if (it.cardNumber > 0) it.cardNumber else Int.MAX_VALUE }
                    .thenBy { it.name }
            )
            BinderSortOption.POWER -> base.sortedByDescending { it.totalPower }
            BinderSortOption.NAME -> base.sortedBy { it.name }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(vaultBackdrop)
                .testTag("binder_screen")
        ) {
            // Vault Header, Segmented Filter Tabs, Rarity Chips & Search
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
                    Text(
                        text = "Card Vault",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = PirataOneFontFamily,
                            color = TextPrimary,
                            fontSize = 26.sp
                        )
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(HexDeckTokens.ButtonCorner))
                            .background(HexBackground)
                            .border(0.8.dp, ShardViolet.copy(alpha = 0.45f), RoundedCornerShape(HexDeckTokens.ButtonCorner))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${formatCount(player.shards)} Shards",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ShardViolet,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                CollectionProgress(ownedUnique = ownedUniqueCount, totalCatalog = catalog.size)

                // Segmented Ownership Tabs (All / Owned / Missing)
                GothicSegmentedTabs(
                    options = BinderOwnershipFilter.entries,
                    selected = ownershipFilter,
                    labelFor = { filter ->
                        when (filter) {
                            BinderOwnershipFilter.ALL -> "All (${catalog.size})"
                            BinderOwnershipFilter.OWNED -> "Owned ($ownedUniqueCount)"
                            BinderOwnershipFilter.MISSING -> "Missing ($missingCount)"
                        }
                    },
                    onSelect = { filter ->
                        recentOnly = false
                        wishlistOnly = false
                        onSetOwnershipFilter(filter)
                    },
                    testTagPrefix = "binder_filter"
                )

                // Compact rarity filter counters (6dp corners)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Rarity.entries.forEach { rarity ->
                        val count = rarityCounts[rarity] ?: 0
                        val total = catalog.count { it.rarity == rarity }
                        val isSelected = rarityFilter == rarity
                        val chipShape = RoundedCornerShape(HexDeckTokens.ButtonCorner)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(chipShape)
                                .background(if (isSelected) rarity.color.copy(alpha = 0.22f) else HexBackground)
                                .border(
                                    width = if (isSelected) 1.2.dp else 0.8.dp,
                                    color = if (isSelected) rarity.color else AntiqueBorder.copy(alpha = 0.5f),
                                    shape = chipShape
                                )
                                .clickable { onSetRarityFilter(rarity) }
                                .padding(vertical = 6.dp, horizontal = 2.dp)
                                .testTag("binder_rarity_stat_${rarity.key}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = rarity.shortCode,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = rarity.color,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "$count/$total",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextPrimary,
                                    fontSize = 8.5.sp
                                )
                            )
                        }
                    }
                }

                // Gothic Search Field (10dp corners)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Search cards, missing, # or type…",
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
                        .testTag("binder_search_input")
                )

                // Wishlist + Recent + Sort compact chips (6dp corners)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = wishlistOnly,
                            onClick = { wishlistOnly = !wishlistOnly },
                            shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = if (wishlistOnly) TextPrimary else BrightCrimson,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            label = {
                                Text(
                                    if (wishlist.isNotEmpty()) "Wishlist (${wishlist.size})" else "Wishlist",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = HexBackground,
                                labelColor = TextSecondary,
                                selectedContainerColor = BloodRed,
                                selectedLabelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = wishlistOnly,
                                borderColor = HexBorder,
                                selectedBorderColor = BrightCrimson
                            ),
                            modifier = Modifier.testTag("binder_filter_wishlist")
                        )
                    }
                    item {
                        FilterChip(
                            selected = recentOnly,
                            onClick = { recentOnly = !recentOnly },
                            shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                            label = { Text("Recent", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = HexBackground,
                                labelColor = TextSecondary,
                                selectedContainerColor = BloodRed,
                                selectedLabelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = recentOnly,
                                borderColor = HexBorder,
                                selectedBorderColor = BrightCrimson
                            ),
                            modifier = Modifier.testTag("binder_filter_recent")
                        )
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .height(20.dp)
                                .width(1.dp)
                                .background(HexBorder)
                        )
                    }
                    items(BinderSortOption.entries) { option ->
                        val selected = sortOption == option
                        FilterChip(
                            selected = selected,
                            onClick = { sortOption = option },
                            shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                            label = { Text("Sort: ${option.label}", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = HexBackground,
                                labelColor = TextSecondary,
                                selectedContainerColor = HexSurfaceHigh,
                                selectedLabelColor = TarnishedGold
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HexBorder,
                                selectedBorderColor = TarnishedGold.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.testTag("binder_sort_${option.name.lowercase()}")
                        )
                    }
                }

                // Quick-Open Friends' Binders Strip (when user has accepted friends)
                if (activeFriends.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = null,
                                    tint = TarnishedGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "FRIENDS:",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TarnishedGold,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.8.sp
                                    )
                                )
                            }
                        }
                        items(activeFriends, key = { it.id }) { friend ->
                            FilterChip(
                                selected = false,
                                onClick = { onOpenFriendBinder(friend) },
                                shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                                label = {
                                    Text(
                                        text = "${friend.name}'s Vault",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = HexSurfaceHigh,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = TarnishedGold.copy(alpha = 0.45f),
                                    selectedBorderColor = TarnishedGold
                                ),
                                modifier = Modifier.testTag("binder_open_friend_${friend.id}")
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = HexBorder, thickness = 0.75.dp)

            // Bulk Burn Banner (only when duplicates exist)
            if (totalDuplicateCopies > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HexSurfaceHigh.copy(alpha = 0.65f))
                        .clickable { showBulkBurnSheet = true }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("binder_bulk_burn_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = BrightCrimson, modifier = Modifier.size(18.dp))
                        Column {
                            Text(
                                text = "$totalDuplicateCopies duplicate${if (totalDuplicateCopies == 1) "" else "s"} ready to burn",
                                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontSize = 12.sp)
                            )
                            Text(
                                text = "Worth +${formatCount(totalDuplicateShardValue)} Soul Shards · 1 copy always kept",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 10.5.sp)
                            )
                        }
                    }
                    PrimaryActionButton(
                        text = "BULK BURN",
                        onClick = { showBulkBurnSheet = true },
                        containerColor = BloodRed,
                        height = 48.dp,
                        modifier = Modifier.testTag("binder_bulk_burn_button")
                    )
                }
                HorizontalDivider(color = HexBorder, thickness = 0.75.dp)
            }

            // Responsive 2/3-Column Card Grid
            if (filteredCards.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = 20.dp,
                            end = 20.dp,
                            top = 20.dp,
                            bottom = 20.dp + contentBottomPadding
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyCollectionState(
                        title = "No cards match your filters",
                        subtitle = "Try clearing your search or switching rarity and ownership filters.",
                        actionLabel = "RESET FILTERS",
                        onAction = {
                            searchQuery = ""
                            recentOnly = false
                            wishlistOnly = false
                            onSetOwnershipFilter(BinderOwnershipFilter.ALL)
                            if (rarityFilter != null) onSetRarityFilter(null)
                        }
                    )
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val columnCount = if (maxWidth >= 520.dp) 3 else 2
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columnCount),
                        contentPadding = PaddingValues(
                            start = 14.dp,
                            end = 14.dp,
                            top = 14.dp,
                            bottom = 14.dp + contentBottomPadding
                        ),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("binder_card_grid")
                    ) {
                        items(filteredCards, key = { it.id }) { card ->
                            val qty = collection[card.id] ?: 0
                            CardTile(
                                card = card,
                                cardIndex = card.cardNumber.takeIf { it > 0 },
                                isOwned = qty > 0,
                                ownedCount = qty,
                                isNew = card.id in recentSet && qty == 1,
                                isWishlisted = card.id in wishlist,
                                onClick = { inspectedCardId = card.id },
                                modifier = Modifier.testTag("binder_card_${card.id}")
                            )
                        }
                    }
                }
            }
        }

        // Liquid Glass Bottom Sheet for Bulk Burn Duplicates (sibling of vaultBackdrop)
        if (showBulkBurnSheet) {
            BulkBurnLiquidGlassSheet(
                backdrop = vaultBackdrop,
                duplicateCards = duplicateCards,
                collection = collection,
                onDismiss = { showBulkBurnSheet = false },
                onConfirmBurn = { selectedIds ->
                    showBulkBurnSheet = false
                    onBulkBurnDuplicates(selectedIds)
                }
            )
        }
    }

    // Full-screen Card Detail Showcase
    inspectedCardId?.let { cardId ->
        val card = catalog.firstOrNull { it.id == cardId }
        if (card != null) {
            val qty = collection[card.id] ?: 0
            CardDetailView(
                card = card,
                cardIndex = card.cardNumber.takeIf { it > 0 },
                ownedQty = qty,
                isWishlisted = card.id in wishlist,
                onToggleWishlist = { onToggleWishlist(card.id) },
                onDismiss = { inspectedCardId = null },
                onBurnOne = if (qty > 1) {
                    { onSacrificeDuplicate(card.id) }
                } else null,
                onBurnAllDuplicates = if (qty > 2) {
                    {
                        onBulkBurnDuplicates(setOf(card.id))
                        inspectedCardId = null
                    }
                } else null,
                onRequestTrade = if (qty == 0) {
                    {
                        inspectedCardId = null
                        onRequestTrade(card.id)
                    }
                } else null
            )
        }
    }
}

@Composable
private fun BulkBurnLiquidGlassSheet(
    backdrop: com.kyant.backdrop.Backdrop,
    duplicateCards: List<HorrorCard>,
    collection: Map<String, Int>,
    onDismiss: () -> Unit,
    onConfirmBurn: (Set<String>) -> Unit
) {
    var selectedRarities by remember {
        mutableStateOf(setOf(Rarity.COMMON, Rarity.UNCOMMON))
    }

    val matchingCards = remember(duplicateCards, selectedRarities) {
        duplicateCards.filter { it.rarity in selectedRarities }
    }
    val copiesToBurn = remember(matchingCards, collection) {
        matchingCards.sumOf { ((collection[it.id] ?: 0) - 1).coerceAtLeast(0) }
    }
    val shardsToEarn = remember(matchingCards, collection) {
        matchingCards.sumOf { card ->
            val dups = ((collection[card.id] ?: 0) - 1).coerceAtLeast(0)
            dups * card.rarity.burnValue
        }
    }

    LiquidGlassBottomSheet(
        backdrop = backdrop,
        title = "Bulk Burn Duplicates",
        subtitle = "One copy of every card always stays safe in your Vault.",
        onDismiss = onDismiss
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryActionButton(
                text = "SAFE (C–U)",
                onClick = { selectedRarities = setOf(Rarity.COMMON, Rarity.UNCOMMON) },
                borderColor = TarnishedGold.copy(alpha = 0.55f),
                height = 48.dp,
                modifier = Modifier.weight(1f)
            )
            SecondaryActionButton(
                text = "ALL RARITIES",
                onClick = { selectedRarities = Rarity.entries.toSet() },
                borderColor = HexBorder,
                height = 48.dp,
                modifier = Modifier.weight(1f)
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(Rarity.entries) { rarity ->
                val active = rarity in selectedRarities
                FilterChip(
                    selected = active,
                    onClick = {
                        selectedRarities = if (active) selectedRarities - rarity else selectedRarities + rarity
                    },
                    shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                    label = { Text(rarity.shortCode, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = HexBackground,
                        labelColor = TextSecondary,
                        selectedContainerColor = rarity.color.copy(alpha = 0.28f),
                        selectedLabelColor = TextPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = active,
                        borderColor = HexBorder,
                        selectedBorderColor = rarity.color
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                .background(HexBackground)
                .border(1.dp, AntiqueBorder.copy(alpha = 0.55f), RoundedCornerShape(HexDeckTokens.TileCorner))
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$copiesToBurn cop${if (copiesToBurn == 1) "y" else "ies"}",
                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                )
                Text(
                    text = "selected to burn",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+${formatCount(shardsToEarn)} Shards",
                    style = MaterialTheme.typography.titleMedium.copy(color = ShardViolet, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "for pack purchases",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryActionButton(
                text = "CANCEL",
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            )
            PrimaryActionButton(
                text = if (copiesToBurn > 0) "BURN $copiesToBurn" else "NONE",
                enabled = copiesToBurn > 0,
                onClick = { onConfirmBurn(matchingCards.map { it.id }.toSet()) },
                containerColor = BloodRed,
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("bulk_burn_confirm_button")
            )
        }
    }
}
