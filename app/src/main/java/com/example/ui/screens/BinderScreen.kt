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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.components.GlassAccentButton
import com.example.ui.components.GlassCapsuleButton
import com.example.ui.components.GlassCardTile
import com.example.ui.components.GlassGroupedList
import com.example.ui.components.GlassHeader
import com.example.ui.components.GlassListRow
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.LiquidSheetDefaults
import com.example.ui.components.LocalGlassTint
import com.example.ui.components.LocalHazeState
import com.example.ui.components.Segmented
import com.example.ui.theme.Accent
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.RingCollectionColor
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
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
    onProfileClick: () -> Unit = {},
    profileBadgeCount: Int = 0,
    contentBottomPadding: Dp = 120.dp,
    modifier: Modifier = Modifier
) {
    val haze = LocalHazeState.current
    val tint = LocalGlassTint.current

    var sortOption by remember { mutableStateOf(BinderSortOption.NUMBER) }
    var recentOnly by remember { mutableStateOf(false) }
    var wishlistOnly by remember { mutableStateOf(false) }
    var inspectedCardId by remember { mutableStateOf<String?>(null) }
    var showBulkBurnSheet by remember { mutableStateOf(false) }

    val activeFriends = remember(friends) { friends.filter { it.status == "ACTIVE" } }
    val ownedUniqueCount = remember(collection, catalog) {
        catalog.count { (collection[it.id] ?: 0) > 0 }
    }
    val rarityCounts = remember(collection, catalog) {
        Rarity.entries.associateWith { r ->
            val inRarity = catalog.filter { it.rarity == r }
            val ownedInRarity = inRarity.count { (collection[it.id] ?: 0) > 0 }
            ownedInRarity to inRarity.size
        }
    }
    val duplicateCards = remember(collection, catalog) {
        catalog.filter { (collection[it.id] ?: 0) > 1 }
    }
    val totalDuplicateCopies = remember(duplicateCards, collection) {
        duplicateCards.sumOf { ((collection[it.id] ?: 0) - 1).coerceAtLeast(0) }
    }
    val totalDuplicateShards = remember(duplicateCards, collection) {
        duplicateCards.sumOf { card ->
            val extras = ((collection[card.id] ?: 0) - 1).coerceAtLeast(0)
            extras * card.rarity.burnValue
        }
    }

    val filteredCards = remember(
        catalog,
        collection,
        wishlist,
        recentPullCardIds,
        ownershipFilter,
        rarityFilter,
        sortOption,
        recentOnly,
        wishlistOnly
    ) {
        val base = catalog.filter { card ->
            val owned = (collection[card.id] ?: 0) > 0
            val ownershipOk = when (ownershipFilter) {
                BinderOwnershipFilter.ALL -> true
                BinderOwnershipFilter.OWNED -> owned
                BinderOwnershipFilter.MISSING -> !owned
            }
            val rarityOk = rarityFilter == null || card.rarity == rarityFilter
            val recentOk = !recentOnly || card.id in recentPullCardIds
            val wishlistOk = !wishlistOnly || card.id in wishlist
            ownershipOk && rarityOk && recentOk && wishlistOk
        }

        when (sortOption) {
            BinderSortOption.NUMBER -> base.sortedWith(
                compareBy<HorrorCard> { if (it.cardNumber > 0) it.cardNumber else Int.MAX_VALUE }
                    .thenBy { it.name }
            )
            BinderSortOption.RARITY -> base.sortedWith(
                compareByDescending<HorrorCard> { it.rarity.rank }
                    .thenByDescending { it.totalPower }
            )
            BinderSortOption.POWER -> base.sortedWith(
                compareByDescending<HorrorCard> { it.totalPower }
                    .thenByDescending { it.rarity.rank }
            )
            BinderSortOption.NAME -> base.sortedBy { it.name.lowercase() }
        }
    }

    val ownershipLabels = remember { BinderOwnershipFilter.entries.map { it.label } }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier
            .fillMaxSize()
            .testTag("vault_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 0.dp,
            bottom = contentBottomPadding
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "vault_header") {
            GlassHeader(
                title = "Vault",
                coins = player.coins,
                shards = player.shards,
                username = player.username,
                profileBadgeCount = profileBadgeCount,
                onProfileClick = onProfileClick
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }, key = "vault_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Segmented All / Owned / Missing
                Segmented(
                    options = ownershipLabels,
                    selected = ownershipFilter.label,
                    haze = haze,
                    tint = tint,
                    onSelect = { label ->
                        BinderOwnershipFilter.entries
                            .firstOrNull { it.label == label }
                            ?.let(onSetOwnershipFilter)
                    }
                )

                // Rarity chips with owned/total counts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassCapsuleButton(
                        text = "All $ownedUniqueCount/${catalog.size}",
                        selected = rarityFilter == null,
                        onClick = { onSetRarityFilter(null) },
                        modifier = Modifier.testTag("vault_rarity_all")
                    )
                    Rarity.entries.forEach { rarity ->
                        val (owned, total) = rarityCounts[rarity] ?: (0 to 0)
                        val isSelected = rarityFilter == rarity
                        GlassCapsuleButton(
                            text = "${rarity.displayName} $owned/$total",
                            selected = isSelected,
                            accentColor = rarity.color,
                            textColor = rarity.color,
                            onClick = {
                                onSetRarityFilter(if (isSelected) null else rarity)
                            },
                            modifier = Modifier.testTag("vault_rarity_${rarity.key}")
                        )
                    }
                }

                // Utility strip: Sort, Wishlist, Recent, Bulk Burn
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassCapsuleButton(
                        text = "Sort: ${sortOption.label}",
                        leadingIcon = Icons.Outlined.SwapVert,
                        onClick = {
                            val all = BinderSortOption.entries
                            val nextIdx = (all.indexOf(sortOption) + 1) % all.size
                            sortOption = all[nextIdx]
                        },
                        modifier = Modifier.testTag("vault_sort_button")
                    )
                    GlassCapsuleButton(
                        text = "Wishlist (${wishlist.size})",
                        selected = wishlistOnly,
                        accentColor = RingCollectionColor,
                        leadingIcon = Icons.Filled.Bookmark,
                        onClick = { wishlistOnly = !wishlistOnly },
                        modifier = Modifier.testTag("vault_wishlist_filter")
                    )
                    if (recentPullCardIds.isNotEmpty()) {
                        GlassCapsuleButton(
                            text = "Recent",
                            selected = recentOnly,
                            accentColor = Accent,
                            leadingIcon = Icons.Outlined.AutoAwesome,
                            onClick = { recentOnly = !recentOnly },
                            modifier = Modifier.testTag("vault_recent_filter")
                        )
                    }
                    if (totalDuplicateCopies > 0) {
                        GlassCapsuleButton(
                            text = "Burn $totalDuplicateCopies dup${if (totalDuplicateCopies > 1) "s" else ""}",
                            accentColor = Accent,
                            leadingIcon = Icons.Filled.LocalFireDepartment,
                            onClick = { showBulkBurnSheet = true },
                            modifier = Modifier.testTag("vault_bulk_burn_button")
                        )
                    }
                }

                // Friends' Vaults horizontal chip strip
                if (activeFriends.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        activeFriends.forEach { friend ->
                            GlassCapsuleButton(
                                text = "${friend.name}'s vault",
                                leadingIcon = Icons.Outlined.People,
                                onClick = { onOpenFriendBinder(friend) },
                                modifier = Modifier.testTag("vault_friend_${friend.id}")
                            )
                        }
                    }
                }

                Text(
                    text = "${filteredCards.size} of ${catalog.size} cards",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp)
                )
            }
        }

        if (filteredCards.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "vault_empty") {
                GlassPanel(
                    modifier = Modifier.padding(top = 8.dp),
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Text(
                        text = "No cards match these filters",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Reset a rarity, wishlist, or ownership filter to see more cards.",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassPrimaryButton(
                            text = "Reset filters",
                            onClick = {
                                onSetOwnershipFilter(BinderOwnershipFilter.ALL)
                                onSetRarityFilter(null)
                                recentOnly = false
                                wishlistOnly = false
                            }
                        )
                    }
                }
            }
        } else {
            items(
                items = filteredCards,
                key = { it.id },
                contentType = { "card_tile" }
            ) { card ->
                val qty = collection[card.id] ?: 0
                GlassCardTile(
                    card = card,
                    isOwned = qty > 0,
                    ownedCount = qty,
                    isWishlisted = card.id in wishlist,
                    isNew = card.id in recentPullCardIds && qty == 1,
                    onClick = { inspectedCardId = card.id }
                )
            }
        }
    }

    // Card Detail Modal Bottom Sheet
    val inspectedCard = remember(inspectedCardId, catalog) {
        inspectedCardId?.let { id -> catalog.firstOrNull { it.id == id } }
    }
    if (inspectedCard != null) {
        val qty = collection[inspectedCard.id] ?: 0
        CardDetailView(
            card = inspectedCard,
            cardIndex = inspectedCard.cardNumber.takeIf { it > 0 },
            ownedQty = qty,
            isWishlisted = inspectedCard.id in wishlist,
            onToggleWishlist = { onToggleWishlist(inspectedCard.id) },
            onDismiss = { inspectedCardId = null },
            onBurnOne = if (qty > 1) {
                { onSacrificeDuplicate(inspectedCard.id) }
            } else null,
            onBurnAllDuplicates = if (qty > 2) {
                {
                    onBulkBurnDuplicates(setOf(inspectedCard.id))
                    inspectedCardId = null
                }
            } else null,
            onRequestTrade = if (qty == 0) {
                {
                    inspectedCardId = null
                    onRequestTrade(inspectedCard.id)
                }
            } else null
        )
    }

    // Bulk Burn Duplicates Modal Bottom Sheet (Liquid Glass 36dp top corners)
    if (showBulkBurnSheet && duplicateCards.isNotEmpty()) {
        BulkBurnGlassSheet(
            duplicateCards = duplicateCards,
            collection = collection,
            totalDuplicateShards = totalDuplicateShards,
            onConfirmBurn = { selectedIds ->
                onBulkBurnDuplicates(selectedIds)
                showBulkBurnSheet = false
            },
            onDismiss = { showBulkBurnSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BulkBurnGlassSheet(
    duplicateCards: List<HorrorCard>,
    collection: Map<String, Int>,
    totalDuplicateShards: Int,
    onConfirmBurn: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedIds by remember(duplicateCards) {
        mutableStateOf(duplicateCards.map { it.id }.toSet())
    }
    val selectedSummary = remember(selectedIds, duplicateCards, collection) {
        var copies = 0
        var shards = 0
        duplicateCards.forEach { card ->
            if (card.id in selectedIds) {
                val extras = ((collection[card.id] ?: 0) - 1).coerceAtLeast(0)
                copies += extras
                shards += extras * card.rarity.burnValue
            }
        }
        copies to shards
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = LiquidSheetDefaults.Shape,
        containerColor = LiquidSheetDefaults.ContainerColor,
        contentColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 40.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.4f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Burn duplicates",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Keeps 1 copy of each card and converts extras into Soul Shards (up to ${formatCount(totalDuplicateShards)} shards).",
                color = TextSecondary,
                fontSize = 14.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassCapsuleButton(
                    text = "Select all",
                    selected = selectedIds.size == duplicateCards.size,
                    onClick = { selectedIds = duplicateCards.map { it.id }.toSet() }
                )
                GlassCapsuleButton(
                    text = "Clear",
                    selected = selectedIds.isEmpty(),
                    onClick = { selectedIds = emptySet() }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                items(duplicateCards, key = { it.id }) { card ->
                    val extras = ((collection[card.id] ?: 0) - 1).coerceAtLeast(0)
                    val shardGain = extras * card.rarity.burnValue
                    val checked = card.id in selectedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .clickable(role = Role.Checkbox) {
                                selectedIds = if (checked) selectedIds - card.id else selectedIds + card.id
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = card.name,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${card.rarity.displayName} • Burn $extras extra (+${formatCount(shardGain)} shards)",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(if (checked) Accent else Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (checked) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = GlassDivider)
                }
            }

            GlassAccentButton(
                text = if (selectedSummary.first > 0) {
                    "Burn ${selectedSummary.first} for +${formatCount(selectedSummary.second)} shards"
                } else {
                    "Select cards to burn"
                },
                enabled = selectedSummary.first > 0,
                onClick = { onConfirmBurn(selectedIds) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_bulk_burn_button")
            )
            GlassPrimaryButton(
                text = "Done",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
