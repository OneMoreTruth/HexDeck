package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.HorrorCard
import com.example.model.StatCategory
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

/**
 * Full-screen gothic card presentation showcase.
 * Preserves full original artwork without glass overlays, redrawing, stretching, or cropping.
 * Floating back button and burn confirmation sheets use sibling Liquid Glass refraction.
 */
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
    var tiltX by remember { mutableStateOf(0f) }
    var tiltY by remember { mutableStateOf(0f) }
    var glareOffset by remember { mutableStateOf<Offset?>(null) }
    var showBurnOneConfirm by remember { mutableStateOf(false) }
    var showBurnAllConfirm by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        CompositionLocalProvider(LocalLiquidGlassSheetHost provides null) {
        BackHandler(onBack = onDismiss)
        val detailBackdrop = rememberLayerBackdrop()
        val matColor = remember(card.id, card.rarity, card.cardNumber) { gothicMatColorFor(card) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HexBackground),
            contentAlignment = Alignment.TopCenter
        ) {
            // Backdrop source layer: scrollable card showcase
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(detailBackdrop)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                matColor.copy(alpha = if (isOwned) 0.52f else 0.20f),
                                HexBackground,
                                HexBackground
                            )
                        )
                    ),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(start = 20.dp, end = 20.dp, top = 66.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Large Interactive Card Showcase (drag to tilt glare; zero glass over artwork)
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(240)),
                        exit = fadeOut(tween(180))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .graphicsLayer {
                                    rotationX = tiltX
                                    rotationY = tiltY
                                    cameraDistance = 16f * density
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            tiltX = 0f
                                            tiltY = 0f
                                            glareOffset = null
                                        },
                                        onDragCancel = {
                                            tiltX = 0f
                                            tiltY = 0f
                                            glareOffset = null
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val nx = (change.position.x / size.width.coerceAtLeast(1)) - 0.5f
                                            val ny = (change.position.y / size.height.coerceAtLeast(1)) - 0.5f
                                            tiltY = (nx * 18f).coerceIn(-12f, 12f)
                                            tiltX = (-ny * 18f).coerceIn(-12f, 12f)
                                            glareOffset = change.position
                                        }
                                    )
                                }
                        ) {
                            HorrorCardView(
                                card = card,
                                isOwned = isOwned,
                                ownedCount = if (ownedQty > 1) ownedQty else null,
                                isCompact = false,
                                extraGlareOffset = glareOffset,
                                animateAmbientEffects = isOwned,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Title, Rarity Banner, Category & Ownership
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RarityBadge(rarity = card.rarity)
                        Text(
                            text = card.name,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = PirataOneFontFamily,
                                fontSize = 32.sp,
                                color = if (isOwned) TextPrimary else TextSecondary
                            )
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(label = card.category.displayName, color = TextSecondary)
                            StatusPill(
                                label = if (isOwned) "Owned ×$ownedQty" else "Missing",
                                color = TarnishedGold
                            )
                            StatusPill(label = "${card.totalPower} OVR", color = TextPrimary)
                        }
                    }

                    // Lore Panel (16dp panel, thin antique border)
                    if (card.lore.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HexDeckTokens.PanelCorner))
                                .background(HexSurface)
                                .border(1.dp, AntiqueBorder.copy(alpha = 0.6f), RoundedCornerShape(HexDeckTokens.PanelCorner))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "“${card.lore}”",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = TextPrimary.copy(alpha = 0.88f),
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 20.sp
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Combat Statistics Breakdown (16dp panel)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(HexDeckTokens.PanelCorner))
                            .background(HexSurface)
                            .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.PanelCorner))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "COMBAT STATISTICS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TarnishedGold,
                                letterSpacing = 1.4.sp
                            )
                        )
                        StatCategory.entries.forEach { category ->
                            val value = card.statValue(category)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = statIcon(category),
                                    contentDescription = category.label,
                                    tint = statColor(category),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                    modifier = Modifier.width(56.dp)
                                )
                                LinearProgressIndicator(
                                    progress = { (value / 100f).coerceIn(0f, 1f) },
                                    color = statColor(category),
                                    trackColor = HexBackground,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Text(
                                    text = value.toString(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(28.dp)
                                )
                            }
                        }
                    }

                    // Ask to Trade & Wishlist panel for missing/unowned cards
                    if (!isOwned && (onRequestTrade != null || onToggleWishlist != null)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HexDeckTokens.PanelCorner))
                                .background(HexCharcoal)
                                .border(1.dp, TarnishedGold.copy(alpha = 0.45f), RoundedCornerShape(HexDeckTokens.PanelCorner))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Missing from your Vault. Add ${card.name} to your Wishlist so friends can see you want it, or ask a friend to trade directly.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HorizontalDivider(color = HexBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (onToggleWishlist != null) {
                                    SecondaryActionButton(
                                        text = if (isWishlisted) "WISHLISTED" else "WISHLIST",
                                        onClick = onToggleWishlist,
                                        icon = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        borderColor = if (isWishlisted) BrightCrimson else TarnishedGold.copy(alpha = 0.6f),
                                        contentColor = if (isWishlisted) BrightCrimson else TextPrimary,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("card_detail_wishlist_button")
                                    )
                                }
                                if (onRequestTrade != null) {
                                    PrimaryActionButton(
                                        text = "ASK TO TRADE",
                                        onClick = onRequestTrade,
                                        icon = Icons.Default.SwapHoriz,
                                        containerColor = BloodRed,
                                        modifier = Modifier
                                            .weight(1.15f)
                                            .testTag("card_detail_request_trade")
                                    )
                                }
                            }
                        }
                    }

                    // Duplicate Burn Actions
                    if (duplicateCount > 0 && (onBurnOne != null || onBurnAllDuplicates != null)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HexDeckTokens.PanelCorner))
                                .background(HexCharcoal)
                                .border(1.dp, ShardViolet.copy(alpha = 0.45f), RoundedCornerShape(HexDeckTokens.PanelCorner))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "$duplicateCount duplicate${if (duplicateCount == 1) "" else "s"} available. Burn extras into Soul Shards to buy packs.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HorizontalDivider(color = HexBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (onBurnOne != null) {
                                    SecondaryActionButton(
                                        text = "BURN 1 (+${card.rarity.burnValue})",
                                        onClick = { showBurnOneConfirm = true },
                                        icon = Icons.Default.LocalFireDepartment,
                                        borderColor = ShardViolet.copy(alpha = 0.55f),
                                        contentColor = ShardViolet,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("card_detail_burn_one")
                                    )
                                }
                                if (duplicateCount > 1 && onBurnAllDuplicates != null) {
                                    PrimaryActionButton(
                                        text = "BURN $duplicateCount (+${duplicateCount * card.rarity.burnValue})",
                                        onClick = { showBurnAllConfirm = true },
                                        containerColor = BloodRed,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("card_detail_burn_all")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Sibling Floating Liquid Glass Back Bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LiquidGlassFloatingIconButton(
                    backdrop = detailBackdrop,
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Back",
                    onClick = onDismiss,
                    iconSize = 24.dp,
                    modifier = Modifier.testTag("card_detail_back_button")
                )
                Text(
                    text = if (cardIndex != null) "ARCHIVE #${cardIndex.toString().padStart(3, '0')}" else "CARD DETAIL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TarnishedGold,
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                if (onToggleWishlist != null) {
                    LiquidGlassFloatingIconButton(
                        backdrop = detailBackdrop,
                        icon = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
                        tint = if (isWishlisted) BrightCrimson else TextPrimary,
                        onClick = onToggleWishlist,
                        iconSize = 21.dp,
                        modifier = Modifier.testTag("card_detail_top_wishlist_button")
                    )
                } else {
                    Box(modifier = Modifier.size(48.dp))
                }
            }

            // Sibling Liquid Glass Burn Confirmation Sheets
            if (showBurnOneConfirm && onBurnOne != null) {
                LiquidGlassBottomSheet(
                    backdrop = detailBackdrop,
                    title = "Burn Duplicate?",
                    onDismiss = { showBurnOneConfirm = false }
                ) {
                    Text(
                        text = "Burn 1 duplicate of ${card.name} for +${card.rarity.burnValue} Soul Shards? You will keep ${ownedQty - 1} cop${if (ownedQty - 1 == 1) "y" else "ies"}.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SecondaryActionButton(
                            text = "CANCEL",
                            onClick = { showBurnOneConfirm = false },
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryActionButton(
                            text = "BURN (+${card.rarity.burnValue})",
                            onClick = {
                                showBurnOneConfirm = false
                                onBurnOne()
                            },
                            containerColor = BloodRed,
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                }
            }

            if (showBurnAllConfirm && onBurnAllDuplicates != null) {
                LiquidGlassBottomSheet(
                    backdrop = detailBackdrop,
                    title = "Burn All Duplicates?",
                    onDismiss = { showBurnAllConfirm = false }
                ) {
                    Text(
                        text = "Burn all $duplicateCount duplicates of ${card.name} for +${duplicateCount * card.rarity.burnValue} Soul Shards? One copy will remain safe in your Vault.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SecondaryActionButton(
                            text = "CANCEL",
                            onClick = { showBurnAllConfirm = false },
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryActionButton(
                            text = "BURN ALL",
                            onClick = {
                                showBurnAllConfirm = false
                                onBurnAllDuplicates()
                            },
                            containerColor = BloodRed,
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                }
            }
        }
        }
    }
}
