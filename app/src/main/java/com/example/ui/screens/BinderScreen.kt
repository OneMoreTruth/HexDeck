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
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BinderOwnershipFilter
import com.example.model.BinderSortOption
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.formatCount
import com.example.ui.components.CardDetailView
import com.example.ui.components.CardTile
import com.example.ui.components.CollectionProgress
import com.example.ui.components.EmptyCollectionState
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeepBurgundy
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BinderScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    recentPullCardIds: List<String>,
    ownershipFilter: BinderOwnershipFilter,
    rarityFilter: Rarity?,
    onSetOwnershipFilter: (BinderOwnershipFilter) -> Unit,
    onSetRarityFilter: (Rarity?) -> Unit,
    onSacrificeDuplicate: (String) -> Unit,
    onBulkBurnDuplicates: (Set<String>) -> Unit,
    onRequestTrade: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var sortOption by remember { mutableStateOf(BinderSortOption.NUMBER) }
    var recentOnly by remember { mutableStateOf(false) }
    var inspectedCardId by remember { mutableStateOf<String?>(null) }
    var showBulkBurnDialog by remember { mutableStateOf(false) }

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

    val filteredCards = remember(catalog, collection, ownershipFilter, rarityFilter, searchQuery, sortOption, recentOnly, recentSet) {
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
            val formattedNumber = if (card.cardNumber > 0) "#${card.cardNumber.toString().padStart(3, '0')}" else ""
            val matchesSearch = q.isEmpty() ||
                card.name.lowercase().contains(q) ||
                card.category.displayName.lowercase().contains(q) ||
                card.rarity.displayName.lowercase().contains(q) ||
                (card.cardNumber > 0 && (card.cardNumber.toString().contains(q) || formattedNumber.contains(q)))
            matchesOwnership && matchesRarity && matchesRecent && matchesSearch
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("binder_screen")
    ) {
        // Collection Vault Header & Stats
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
                    text = "Collection",
                    style = MaterialTheme.typography.displayMedium.copy(fontFamily = CinzelFontFamily, color = TextPrimary)
                )
                Text(
                    text = "${formatCount(player.shards)} Shards",
                    style = MaterialTheme.typography.labelMedium.copy(color = ShardViolet, fontWeight = FontWeight.SemiBold)
                )
            }

            CollectionProgress(ownedUnique = ownedUniqueCount, totalCatalog = catalog.size)

            // Compact rarity ownership counters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Rarity.entries.forEach { rarity ->
                    val count = rarityCounts[rarity] ?: 0
                    val total = catalog.count { it.rarity == rarity }
                    val isSelected = rarityFilter == rarity
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) rarity.color.copy(alpha = 0.22f) else HexBackground)
                            .border(
                                1.dp,
                                if (isSelected) rarity.color else HexBorder,
                                RoundedCornerShape(8.dp)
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
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "$count/$total",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextPrimary,
                                fontSize = 9.sp
                            )
                        )
                    }
                }
            }

            // Search input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        "Search all cards, missing, # or type…",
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
                shape = RoundedCornerShape(HexDeckTokens.PillCorner),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AgedBrass,
                    unfocusedBorderColor = HexBorder,
                    focusedContainerColor = HexBackground,
                    unfocusedContainerColor = HexBackground,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = AgedBrass
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("binder_search_input")
            )

            // Ownership + Recent + Sort filter row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(BinderOwnershipFilter.entries) { filter ->
                    val selected = !recentOnly && ownershipFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = {
                            recentOnly = false
                            onSetOwnershipFilter(filter)
                        },
                        label = {
                            val chipLabel = when (filter) {
                                BinderOwnershipFilter.ALL -> "${filter.label} (${catalog.size})"
                                BinderOwnershipFilter.OWNED -> "${filter.label} ($ownedUniqueCount)"
                                BinderOwnershipFilter.MISSING -> "${filter.label} ($missingCount)"
                            }
                            Text(chipLabel, style = MaterialTheme.typography.labelMedium)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = HexBackground,
                            labelColor = TextSecondary,
                            selectedContainerColor = DeepBurgundy,
                            selectedLabelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HexBorder,
                            selectedBorderColor = AntiqueBronze
                        ),
                        modifier = Modifier.testTag("binder_filter_${filter.name.lowercase()}")
                    )
                }
                item {
                    FilterChip(
                        selected = recentOnly,
                        onClick = { recentOnly = !recentOnly },
                        label = { Text("Recent", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = HexBackground,
                            labelColor = TextSecondary,
                            selectedContainerColor = DeepBurgundy,
                            selectedLabelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = recentOnly,
                            borderColor = HexBorder,
                            selectedBorderColor = AntiqueBronze
                        ),
                        modifier = Modifier.testTag("binder_filter_recent")
                    )
                }
                item {
                    Box(
                        modifier = Modifier
                            .height(22.dp)
                            .width(1.dp)
                            .background(HexBorder)
                    )
                }
                items(BinderSortOption.entries) { option ->
                    val selected = sortOption == option
                    FilterChip(
                        selected = selected,
                        onClick = { sortOption = option },
                        label = { Text("Sort: ${option.label}", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = HexBackground,
                            labelColor = TextSecondary,
                            selectedContainerColor = HexSurfaceHigh,
                            selectedLabelColor = AgedBrass
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HexBorder,
                            selectedBorderColor = AgedBrass.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("binder_sort_${option.name.lowercase()}")
                    )
                }
            }
        }
        HorizontalDivider(color = HexBorder, thickness = 0.75.dp)

        // Bulk Burn Banner (only when duplicate copies exist)
        if (totalDuplicateCopies > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ShardViolet.copy(alpha = 0.10f))
                    .clickable { showBulkBurnDialog = true }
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
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = ShardViolet, modifier = Modifier.size(18.dp))
                    Column {
                        Text(
                            text = "$totalDuplicateCopies duplicate${if (totalDuplicateCopies == 1) "" else "s"} ready to burn",
                            style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontSize = 12.sp)
                        )
                        Text(
                            text = "Worth +${formatCount(totalDuplicateShardValue)} Soul Shards for packs · 1 copy always kept",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 10.5.sp)
                        )
                    }
                }
                PrimaryActionButton(
                    text = "BULK BURN",
                    onClick = { showBulkBurnDialog = true },
                    containerColor = DeepBurgundy,
                    height = 40.dp,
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
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyCollectionState(
                    title = "No cards match your filters",
                    subtitle = "Try clearing your search or switching rarity and ownership filters.",
                    actionLabel = "RESET FILTERS",
                    onAction = {
                        searchQuery = ""
                        recentOnly = false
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
                    contentPadding = PaddingValues(14.dp),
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
                            onClick = { inspectedCardId = card.id },
                            modifier = Modifier.testTag("binder_card_${card.id}")
                        )
                    }
                }
            }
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

    if (showBulkBurnDialog) {
        BulkBurnDialog(
            duplicateCards = duplicateCards,
            collection = collection,
            onDismiss = { showBulkBurnDialog = false },
            onConfirmBurn = { selectedIds ->
                showBulkBurnDialog = false
                onBulkBurnDuplicates(selectedIds)
            }
        )
    }
}

@Composable
private fun BulkBurnDialog(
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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = HexSurface,
        title = {
            Text(
                text = "Bulk Burn Duplicates",
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = CinzelFontFamily, color = TextPrimary)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Select rarities to burn. One copy of every card always stays safe in your collection.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryActionButton(
                        text = "SAFE (C–U)",
                        onClick = { selectedRarities = setOf(Rarity.COMMON, Rarity.UNCOMMON) },
                        borderColor = AgedBrass.copy(alpha = 0.5f),
                        height = 40.dp,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryActionButton(
                        text = "ALL RARITIES",
                        onClick = { selectedRarities = Rarity.entries.toSet() },
                        borderColor = HexBorder,
                        height = 40.dp,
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
                        .clip(RoundedCornerShape(HexDeckTokens.CardCorner))
                        .background(HexBackground)
                        .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.CardCorner))
                        .padding(12.dp),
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
            }
        },
        confirmButton = {
            PrimaryActionButton(
                text = if (copiesToBurn > 0) "BURN $copiesToBurn" else "NONE",
                enabled = copiesToBurn > 0,
                onClick = { onConfirmBurn(matchingCards.map { it.id }.toSet()) },
                containerColor = DeepBurgundy,
                height = 44.dp,
                modifier = Modifier.testTag("bulk_burn_confirm_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = TextSecondary)
            }
        }
    )
}
