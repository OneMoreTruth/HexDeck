package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FriendBinderState
import com.example.model.HorrorCard
import com.example.model.Rarity
import com.example.ui.components.BackdropResource
import com.example.ui.components.GlassAccentButton
import com.example.ui.components.GlassCapsuleButton
import com.example.ui.components.GlassCardTile
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.LiquidSheetDefaults
import com.example.ui.components.LocalBackdropOverride
import com.example.ui.components.LocalGlassTint
import com.example.ui.components.LocalHazeState
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.Segmented
import com.example.ui.components.TiltArtResource
import com.example.ui.components.glass
import com.example.ui.theme.Accent
import com.example.ui.theme.GlassCanvas
import com.example.ui.theme.RingCollectionColor
import com.example.ui.theme.TextSecondary
import dev.chrisbanes.haze.HazeState

private enum class FriendBinderTab(val label: String) {
    OWNED("Owned"),
    WISHLIST("Wishlist"),
    YOU_NEED("You need"),
    SPARES("Spares")
}

@OptIn(ExperimentalMaterial3Api::class)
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
    var inspectedCardId by remember(state.friend.id) { mutableStateOf<String?>(null) }

    val friend = state.friend
    val friendCollection = state.collection
    val friendWishlist = state.wishlist
    val tint = LocalGlassTint.current
    val reduceMotion = LocalReduceMotion.current
    val localHaze = remember { HazeState() }

    val inspectedCard = remember(inspectedCardId, catalog) {
        inspectedCardId?.let { id -> catalog.firstOrNull { it.id == id } }
    }
    val backdropRes = inspectedCard?.artResId ?: R.drawable.card_count_dracula

    val cardsForTab = remember(catalog, friendCollection, friendWishlist, myCollection, selectedTab, rarityFilter) {
        val base = when (selectedTab) {
            FriendBinderTab.OWNED -> catalog.filter { (friendCollection[it.id] ?: 0) > 0 }
            FriendBinderTab.WISHLIST -> catalog.filter { it.id in friendWishlist }
            FriendBinderTab.YOU_NEED -> catalog.filter {
                (friendCollection[it.id] ?: 0) > 1 && (myCollection[it.id] ?: 0) == 0
            }
            FriendBinderTab.SPARES -> catalog.filter { (friendCollection[it.id] ?: 0) > 1 }
        }
        base.filter { rarityFilter == null || it.rarity == rarityFilter }
            .sortedWith(compareByDescending<HorrorCard> { it.rarity.rank }.thenByDescending { it.totalPower })
    }

    val tabOptions = remember { FriendBinderTab.entries.map { it.label } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlassCanvas),
        contentAlignment = Alignment.TopCenter
    ) {
        BackdropResource(
            artResId = backdropRes,
            haze = localHaze,
            reduceMotion = reduceMotion
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .testTag("friend_binder_screen"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "friend_binder_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .glass(haze = localHaze, shape = CircleShape, tint = tint)
                                    .clickable(role = Role.Button, onClick = onBack)
                                    .testTag("friend_binder_back"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${friend.name}'s Vault",
                                    color = Color.White,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${friendCollection.count { it.value > 0 }}/${catalog.size} collected • ${friend.friendCode}",
                                    color = TextSecondary,
                                    fontSize = 14.sp
                                )
                            }
                            GlassCapsuleButton(
                                text = "Gift",
                                leadingIcon = Icons.Filled.CardGiftcard,
                                haze = localHaze,
                                tint = tint,
                                onClick = { onGiftFriend(friend.id, null, true) },
                                modifier = Modifier.testTag("friend_binder_gift_coins")
                            )
                        }

                        Segmented(
                            options = tabOptions,
                            selected = selectedTab.label,
                            haze = localHaze,
                            tint = tint,
                            onSelect = { label ->
                                FriendBinderTab.entries.firstOrNull { it.label == label }?.let {
                                    selectedTab = it
                                }
                            }
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassCapsuleButton(
                                text = "All",
                                selected = rarityFilter == null,
                                haze = localHaze,
                                tint = tint,
                                onClick = { rarityFilter = null }
                            )
                            Rarity.entries.forEach { rarity ->
                                val isSel = rarityFilter == rarity
                                GlassCapsuleButton(
                                    text = rarity.displayName,
                                    selected = isSel,
                                    accentColor = rarity.color,
                                    textColor = rarity.color,
                                    haze = localHaze,
                                    tint = tint,
                                    onClick = { rarityFilter = if (isSel) null else rarity }
                                )
                            }
                        }
                    }
                }

                when {
                    state.isLoading -> {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "friend_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color.White)
                            }
                        }
                    }

                    state.errorMessage != null -> {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "friend_error") {
                            GlassPanel(haze = localHaze, tint = tint) {
                                Text(
                                    text = state.errorMessage,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    cardsForTab.isEmpty() -> {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "friend_empty") {
                            GlassPanel(haze = localHaze, tint = tint) {
                                Text(
                                    text = if (state.isNotSyncedYet) {
                                        "${friend.name} hasn't synced their vault yet."
                                    } else {
                                        "No cards in ${selectedTab.label.lowercase()} right now."
                                    },
                                    color = TextSecondary,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    else -> {
                        items(
                            items = cardsForTab,
                            key = { it.id },
                            contentType = { "card_tile" }
                        ) { card ->
                            val friendQty = friendCollection[card.id] ?: 0
                            val myQty = myCollection[card.id] ?: 0
                            val badge = when {
                                selectedTab == FriendBinderTab.WISHLIST && myQty > 1 -> "You have spare"
                                friendQty > 1 && myQty == 0 -> "Tradeable"
                                else -> null
                            }
                            GlassCardTile(
                                card = card,
                                isOwned = friendQty > 0 || selectedTab == FriendBinderTab.WISHLIST,
                                ownedCount = friendQty,
                                isWishlisted = card.id in myWishlist,
                                badgeText = badge,
                                onClick = { inspectedCardId = card.id }
                            )
                        }
                    }
                }
            }
        }
    }

    if (inspectedCard != null) {
        val friendQty = friendCollection[inspectedCard.id] ?: 0
        val myQty = myCollection[inspectedCard.id] ?: 0
        val isWishlisted = inspectedCard.id in myWishlist
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val setBackdrop = LocalBackdropOverride.current
        DisposableEffect(inspectedCard.artResId) {
            setBackdrop(inspectedCard.artResId)
            onDispose { setBackdrop(null) }
        }

        ModalBottomSheet(
            onDismissRequest = { inspectedCardId = null },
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                inspectedCard.artResId?.let { res ->
                    TiltArtResource(
                        resId = res,
                        description = inspectedCard.name,
                        preferRgb565 = true
                    )
                }
                Text(
                    text = inspectedCard.name,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${inspectedCard.rarity.displayName} • Total power ${inspectedCard.totalPower} • ${friend.name} owns $friendQty • You own $myQty",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                if (friendQty > 1) {
                    GlassAccentButton(
                        text = "Request trade from ${friend.name}",
                        leadingIcon = Icons.Filled.SwapHoriz,
                        onClick = {
                            inspectedCardId = null
                            onStartTrade(friend.friendCode, inspectedCard.id, null)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (myQty > 1) {
                    GlassCapsuleButton(
                        text = "Gift spare copy to ${friend.name}",
                        leadingIcon = Icons.Filled.CardGiftcard,
                        haze = localHaze,
                        tint = tint,
                        onClick = {
                            inspectedCardId = null
                            onGiftFriend(friend.id, inspectedCard.id, false)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                GlassCapsuleButton(
                    text = if (isWishlisted) "Remove from wishlist" else "Add to my wishlist",
                    leadingIcon = if (isWishlisted) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    accentColor = RingCollectionColor,
                    selected = isWishlisted,
                    haze = localHaze,
                    tint = tint,
                    onClick = { onToggleMyWishlist(inspectedCard.id) },
                    modifier = Modifier.fillMaxWidth()
                )
                GlassPrimaryButton(
                    text = "Done",
                    onClick = { inspectedCardId = null },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
