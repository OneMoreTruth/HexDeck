package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.ui.components.GlassCapsuleButton
import com.example.ui.components.GlassCardTile
import com.example.ui.components.GlassHeader
import com.example.ui.components.GlassPanel
import com.example.ui.components.LocalGlassTint
import com.example.ui.components.LocalHazeState
import com.example.ui.components.glass
import com.example.ui.theme.TextSecondary

@Composable
fun SearchScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    wishlist: Set<String>,
    recentPullCardIds: List<String>,
    profileBadgeCount: Int,
    onInspectCard: (HorrorCard) -> Unit,
    onProfileClick: () -> Unit,
    contentBottomPadding: Dp = 120.dp,
    modifier: Modifier = Modifier
) {
    val haze = LocalHazeState.current
    val tint = LocalGlassTint.current
    val focusManager = LocalFocusManager.current

    var query by rememberSaveable { mutableStateOf("") }
    var selectedRarity by remember { mutableStateOf<Rarity?>(null) }

    val filteredCards = remember(catalog, collection, query, selectedRarity) {
        val trimmed = query.trim().lowercase()
        catalog.filter { card ->
            val rarityOk = selectedRarity == null || card.rarity == selectedRarity
            val queryOk = trimmed.isEmpty() ||
                card.name.lowercase().contains(trimmed) ||
                card.lore.lowercase().contains(trimmed) ||
                card.rarity.displayName.lowercase().contains(trimmed) ||
                card.category.displayName.lowercase().contains(trimmed) ||
                "#${card.cardNumber}".contains(trimmed)
            rarityOk && queryOk
        }.sortedWith(
            compareByDescending<HorrorCard> { (collection[it.id] ?: 0) > 0 }
                .thenByDescending { it.rarity.rank }
                .thenByDescending { it.totalPower }
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("search_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = contentBottomPadding
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "search_header") {
            GlassHeader(
                title = "Search",
                coins = player.coins,
                shards = player.shards,
                username = player.username,
                profileBadgeCount = profileBadgeCount,
                onProfileClick = onProfileClick
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }, key = "search_input") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .glass(haze = haze, shape = CircleShape, tint = tint)
                        .padding(start = 18.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Card name, rarity, or #number",
                                color = TextSecondary,
                                fontSize = 16.sp
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            cursorBrush = SolidColor(Color.White),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { contentDescription = "Search cards" }
                                .testTag("search_cards_input")
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.testTag("search_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Quick rarity filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassCapsuleButton(
                        text = "All (${catalog.size})",
                        selected = selectedRarity == null,
                        onClick = { selectedRarity = null },
                        modifier = Modifier.testTag("search_rarity_all")
                    )
                    Rarity.entries.forEach { rarity ->
                        val isSelected = selectedRarity == rarity
                        GlassCapsuleButton(
                            text = rarity.displayName,
                            selected = isSelected,
                            accentColor = rarity.color,
                            textColor = rarity.color,
                            onClick = {
                                selectedRarity = if (isSelected) null else rarity
                            },
                            modifier = Modifier.testTag("search_rarity_${rarity.key}")
                        )
                    }
                }

                Text(
                    text = "${filteredCards.size} ${if (filteredCards.size == 1) "card" else "cards"}",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp)
                )
            }
        }

        if (filteredCards.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "search_empty") {
                GlassPanel(
                    modifier = Modifier.padding(top = 8.dp),
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Text(
                        text = "No cards match \"$query\"",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Try another name, rarity, or clear your filter.",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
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
                    onClick = { onInspectCard(card) }
                )
            }
        }
    }
}
