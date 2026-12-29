package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HorrorCard
import com.example.model.StatCategory
import com.example.model.formatCount
import com.example.ui.theme.RingCollectionColor
import com.example.ui.theme.TextSecondary

/**
 * Liquid Glass Card Detail Bottom Sheet:
 * - 36dp top corners, containerColor #EB231620
 * - Large art tilting up to 12 degrees while dragged (TiltArt)
 * - Switches root blurred backdrop to this card's artwork while open
 * - Preserves full stats, lore, wishlist, duplicate burning, and trade request actions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailView(
    card: HorrorCard,
    cardIndex: Int?,
    ownedQty: Int,
    isWishlisted: Boolean = false,
    onToggleWishlist: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onBurnOne: (() -> Unit)? = null,
    onBurnAllDuplicates: (() -> Unit)? = null,
    onRequestTrade: (() -> Unit)? = null
) {
    val isOwned = ownedQty > 0
    val duplicateCount = (ownedQty - 1).coerceAtLeast(0)
    var confirmBurnOne by remember { mutableStateOf(false) }
    var confirmBurnAll by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val setBackdropOverride = LocalBackdropOverride.current
    DisposableEffect(card.artResId) {
        setBackdropOverride(card.artResId)
        onDispose { setBackdropOverride(null) }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp)
                .testTag("card_detail_sheet"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Interactive tilting card artwork (up to 12 deg on drag)
            val artRes = card.artResId
            if (artRes != null) {
                TiltArtResource(
                    resId = artRes,
                    description = card.name,
                    aspectRatio = 5f / 7f,
                    contentScale = ContentScale.Crop,
                    preferRgb565 = true
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.70f)
                        .aspectRatio(5f / 7f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(card.rarity.color.copy(alpha = 0.7f), Color(0xFF120A12))
                            )
                        )
                        .border(1.5.dp, card.rarity.color, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = card.name,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Title & metadata
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val numberPrefix = cardIndex?.takeIf { it > 0 }?.let { "#$it · " } ?: ""
                Text(
                    text = card.name,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "$numberPrefix${card.rarity.displayName} · Total power ${card.totalPower}",
                    color = card.rarity.color,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isOwned) {
                        "In your vault (x$ownedQty)"
                    } else {
                        "Not collected yet"
                    },
                    color = TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            if (card.lore.isNotBlank()) {
                Text(
                    text = card.lore,
                    color = TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // Five battle stats inside translucent card panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCategory.entries.forEach { category ->
                    val value = card.statValue(category)
                    val color = statColor(category)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = category.label,
                                color = TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "$value",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (value / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = color,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }

            // Contextual actions
            if (onToggleWishlist != null) {
                GlassCapsuleButton(
                    text = if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
                    selected = isWishlisted,
                    accentColor = RingCollectionColor,
                    leadingIcon = if (isWishlisted) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    onClick = onToggleWishlist,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_detail_wishlist_button")
                )
            }

            if (!isOwned && onRequestTrade != null) {
                GlassAccentButton(
                    text = "Request trade from a friend",
                    leadingIcon = Icons.Filled.SwapHoriz,
                    onClick = onRequestTrade,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_detail_request_trade")
                )
            }

            if (duplicateCount > 0 && onBurnOne != null) {
                if (confirmBurnOne) {
                    GlassAccentButton(
                        text = "Confirm burn 1 (+${formatCount(card.rarity.burnValue)} shards)",
                        leadingIcon = Icons.Filled.LocalFireDepartment,
                        onClick = {
                            confirmBurnOne = false
                            onBurnOne()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_detail_confirm_burn_one")
                    )
                } else {
                    GlassCapsuleButton(
                        text = "Burn 1 duplicate (+${formatCount(card.rarity.burnValue)} shards)",
                        leadingIcon = Icons.Filled.LocalFireDepartment,
                        onClick = {
                            confirmBurnOne = true
                            confirmBurnAll = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_detail_burn_one")
                    )
                }
            }

            if (duplicateCount > 1 && onBurnAllDuplicates != null) {
                val totalShards = duplicateCount * card.rarity.burnValue
                if (confirmBurnAll) {
                    GlassAccentButton(
                        text = "Confirm burn all $duplicateCount (+${formatCount(totalShards)} shards)",
                        leadingIcon = Icons.Filled.LocalFireDepartment,
                        onClick = {
                            confirmBurnAll = false
                            onBurnAllDuplicates()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_detail_confirm_burn_all")
                    )
                } else {
                    GlassCapsuleButton(
                        text = "Burn all $duplicateCount extras (+${formatCount(totalShards)} shards)",
                        leadingIcon = Icons.Filled.LocalFireDepartment,
                        onClick = {
                            confirmBurnAll = true
                            confirmBurnOne = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_detail_burn_all")
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            GlassPrimaryButton(
                text = "Done",
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_detail_done")
            )
        }
    }
}
