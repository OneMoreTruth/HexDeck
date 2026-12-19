package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BinderOwnershipFilter
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.StatCategory
import com.example.ui.components.HorrorCardView
import com.example.ui.components.statColor
import com.example.ui.components.statIcon
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.Obsidian
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.ZincBorder

@Composable
fun BinderScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    ownershipFilter: BinderOwnershipFilter,
    rarityFilter: Rarity?,
    onSetOwnershipFilter: (BinderOwnershipFilter) -> Unit,
    onSetRarityFilter: (Rarity?) -> Unit,
    onSacrificeDuplicate: (String) -> Unit,
    onCraftCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var inspectedCard by remember { mutableStateOf<HorrorCard?>(null) }

    val discoveredCount = remember(catalog, collection) {
        catalog.count { (collection[it.id] ?: 0) > 0 }
    }
    val totalCopies = remember(collection) { collection.values.sum() }
    val progress = if (catalog.isEmpty()) 0f else discoveredCount.toFloat() / catalog.size.toFloat()

    val filteredCards = remember(catalog, collection, ownershipFilter, rarityFilter) {
        catalog.filter { card ->
            val owned = (collection[card.id] ?: 0) > 0
            val matchesOwner = when (ownershipFilter) {
                BinderOwnershipFilter.ALL -> true
                BinderOwnershipFilter.OWNED -> owned
                BinderOwnershipFilter.MISSING -> !owned
            }
            val matchesRarity = rarityFilter == null || card.rarity == rarityFilter
            matchesOwner && matchesRarity
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text("Collection Binder", style = MaterialTheme.typography.displayMedium)
                Text(
                    "$discoveredCount / ${catalog.size}",
                    style = MaterialTheme.typography.titleLarge.copy(color = CrimsonPrimary)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = CrimsonPrimary,
                trackColor = Color(0xFF1F1F23)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "$totalCopies total cards stored",
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BinderOwnershipFilter.entries.forEach { filter ->
                val selected = ownershipFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onSetOwnershipFilter(filter) },
                    label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonPrimary,
                        selectedLabelColor = BoneWhite,
                        containerColor = CryptSurface,
                        labelColor = AshGray
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = ZincBorder,
                        selectedBorderColor = CrimsonPrimary
                    ),
                    modifier = Modifier.testTag("filter_owner_${filter.name.lowercase()}")
                )
            }
            Rarity.entries.forEach { rarity ->
                val selected = rarityFilter == rarity
                FilterChip(
                    selected = selected,
                    onClick = { onSetRarityFilter(rarity) },
                    leadingIcon = {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(rarity.color))
                    },
                    label = { Text(rarity.displayName, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = rarity.color.copy(alpha = 0.25f),
                        selectedLabelColor = BoneWhite,
                        containerColor = CryptSurface,
                        labelColor = AshGray
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = ZincBorder,
                        selectedBorderColor = rarity.color
                    ),
                    modifier = Modifier.testTag("filter_rarity_${rarity.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (catalog.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = Color(0xFF52525B), modifier = Modifier.size(44.dp))
                    Text("No Cards Loaded", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                    Text(
                        "Stock cards have been removed.\nYour custom trading cards will appear here once added.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = AshGray),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (filteredCards.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No cards match this filter.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = AshGray),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 112.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredCards, key = { it.id }) { card ->
                    val qty = collection[card.id] ?: 0
                    val owned = qty > 0
                    Box(
                        modifier = Modifier
                            .clickable { inspectedCard = card }
                            .testTag("binder_card_${card.id}")
                    ) {
                        HorrorCardView(
                            card = card,
                            isOwned = owned,
                            ownedCount = if (owned) qty else null,
                            isCompact = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    val currentInspected = inspectedCard
    if (currentInspected != null) {
        val qty = collection[currentInspected.id] ?: 0
        CardInspectModal(
            card = currentInspected,
            ownedQty = qty,
            shards = player.shards,
            onDismiss = { inspectedCard = null },
            onSacrifice = { onSacrificeDuplicate(currentInspected.id) },
            onCraft = { onCraftCard(currentInspected.id) }
        )
    }
}

@Composable
private fun CardInspectModal(
    card: HorrorCard,
    ownedQty: Int,
    shards: Int,
    onDismiss: () -> Unit,
    onSacrifice: () -> Unit,
    onCraft: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val isOwned = ownedQty > 0
    val canSacrifice = ownedQty > 1
    val canCraft = shards >= card.rarity.craftCost

    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    var glare by remember { mutableStateOf<Offset?>(null) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Obsidian.copy(alpha = 0.94f))) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isOwned) "OWNED: x$ownedQty" else "UNDISCOVERED",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (isOwned) card.rarity.color else AshGray,
                            letterSpacing = 1.4.sp
                        )
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_inspect_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close inspection", tint = BoneWhite)
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                HorrorCardView(
                    card = card,
                    isOwned = isOwned,
                    ownedCount = if (isOwned) ownedQty else null,
                    isCompact = false,
                    extraGlareOffset = glare,
                    modifier = Modifier
                        .fillMaxWidth(0.74f)
                        .onSizeChanged { boxSize = it }
                        .graphicsLayer {
                            rotationX = tiltX
                            rotationY = tiltY
                            cameraDistance = 14f * density
                        }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = { tiltX = 0f; tiltY = 0f; glare = null },
                                onDragCancel = { tiltX = 0f; tiltY = 0f; glare = null }
                            ) { change, _ ->
                                change.consume()
                                if (boxSize.width > 0 && boxSize.height > 0) {
                                    val nx = (change.position.x / boxSize.width - 0.5f).coerceIn(-0.5f, 0.5f)
                                    val ny = (change.position.y / boxSize.height - 0.5f).coerceIn(-0.5f, 0.5f)
                                    tiltY = nx * 24f
                                    tiltX = -ny * 24f
                                    glare = change.position
                                }
                            }
                        }
                )
                Spacer(modifier = Modifier.height(22.dp))
                Text("Drag card to tilt foil reflection", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF71717A)))
                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CryptSurface)
                        .border(1.dp, ZincBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        if (isOwned) "${card.rarity.displayName.uppercase()} · ${card.category.displayName.uppercase()}" else "Locked Card",
                        style = MaterialTheme.typography.labelLarge.copy(color = if (isOwned) card.rarity.color else AshGray, fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        if (isOwned) "\"${card.lore.ifBlank { "No lore added yet." }}\""
                        else "Pull from packs or craft with Soul Shards.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = BoneWhite.copy(alpha = 0.9f), fontStyle = FontStyle.Italic)
                    )
                    if (isOwned) {
                        Spacer(modifier = Modifier.height(14.dp))
                        StatCategory.entries.forEachIndexed { index, category ->
                            if (index > 0) Spacer(modifier = Modifier.height(8.dp))
                            BinderStatRow(
                                label = category.label,
                                value = card.statValue(category),
                                icon = statIcon(category),
                                color = statColor(category)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "TOTAL RATING",
                                style = MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.sp)
                            )
                            Text(
                                "${card.totalPower} / 500",
                                style = MaterialTheme.typography.labelLarge.copy(color = BoneWhite, fontSize = 12.sp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { haptics.performHapticFeedback(HapticFeedbackType.LongPress); onSacrifice() },
                        enabled = canSacrifice,
                        modifier = Modifier.weight(1f).height(52.dp).testTag("sacrifice_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Whatshot, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (canSacrifice) CrimsonPrimary else Color(0xFF52525B))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (canSacrifice) "BURN +${card.rarity.burnValue}" else "KEEP LAST",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = if (canSacrifice) BoneWhite else Color(0xFF52525B))
                        )
                    }
                    Button(
                        onClick = { haptics.performHapticFeedback(HapticFeedbackType.LongPress); onCraft() },
                        enabled = canCraft,
                        modifier = Modifier.weight(1f).height(52.dp).testTag("craft_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShardViolet,
                            contentColor = Obsidian,
                            disabledContainerColor = Color(0xFF27272A),
                            disabledContentColor = AshGray
                        )
                    ) {
                        Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isOwned) "COPY (${card.rarity.craftCost})" else "CRAFT (${card.rarity.craftCost})",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = if (canCraft) Obsidian else AshGray)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Soul Shards available: $shards", style = MaterialTheme.typography.bodySmall.copy(color = ShardViolet))
            }
        }
    }
}

@Composable
private fun BinderStatRow(
    label: String,
    value: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium.copy(color = AshGray), modifier = Modifier.width(68.dp))
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Obsidian
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(value.toString(), style = MaterialTheme.typography.labelMedium.copy(color = BoneWhite, fontWeight = FontWeight.Bold), modifier = Modifier.width(26.dp), textAlign = TextAlign.End)
    }
}
