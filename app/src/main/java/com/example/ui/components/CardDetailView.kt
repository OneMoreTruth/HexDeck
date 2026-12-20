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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeepBurgundy
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Full-screen premium card presentation showcase.
 * Preserves full original artwork without redrawing, stretching, or cropping.
 */
@Composable
fun CardDetailView(
    card: HorrorCard,
    cardIndex: Int?,
    ownedQty: Int,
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
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            card.rarity.color.copy(alpha = if (isOwned) 0.16f else 0.05f),
                            HexBackground,
                            HexBackground
                        )
                    )
                )
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
            ) {
                // Floating Liquid Glass Back Control + unboxed title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LiquidGlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back",
                        onClick = onDismiss,
                        iconSize = 24.dp,
                        modifier = Modifier.testTag("card_detail_back_button")
                    )
                    Text(
                        text = if (cardIndex != null) "ARCHIVE #${cardIndex.toString().padStart(3, '0')}" else "CARD DETAIL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MutedParchment,
                            letterSpacing = 1.4.sp
                        )
                    )
                    Box(modifier = Modifier.size(48.dp))
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Large Interactive Card Showcase (drag to tilt glare)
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
                                fontFamily = CinzelFontFamily,
                                color = if (isOwned) TextPrimary else MutedParchment
                            )
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(label = card.category.displayName, color = TextSecondary)
                            StatusPill(
                                label = if (isOwned) "Owned ×$ownedQty" else "Missing",
                                color = if (isOwned) AgedBrass else AntiqueBronze
                            )
                            StatusPill(label = "${card.totalPower} OVR", color = MutedParchment)
                        }
                    }

                    // Lore Panel
                    if (card.lore.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HexDeckTokens.CardCorner))
                                .background(HexSurface)
                                .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.CardCorner))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "“${card.lore}”",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MutedParchment,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 20.sp
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Combat Statistics Breakdown
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                            .background(HexSurface)
                            .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "COMBAT STATISTICS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AgedBrass,
                                letterSpacing = 1.2.sp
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

                    // Ask to Trade panel for missing/unowned cards
                    if (!isOwned && onRequestTrade != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                                .background(HexCharcoal)
                                .border(1.dp, AgedBrass.copy(alpha = 0.45f), RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Missing from your collection. Ask an accepted friend for ${card.name} directly, or offer a duplicate card in return.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HorizontalDivider(color = HexBorder)
                            PrimaryActionButton(
                                text = "ASK TO TRADE",
                                onClick = onRequestTrade,
                                icon = Icons.Default.SwapHoriz,
                                containerColor = DeepBurgundy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("card_detail_request_trade")
                            )
                        }
                    }

                    // Duplicate Burn Actions (when duplicates exist & callbacks provided)
                    if (duplicateCount > 0 && (onBurnOne != null || onBurnAllDuplicates != null)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                                .background(HexCharcoal)
                                .border(1.dp, ShardViolet.copy(alpha = 0.4f), RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "$duplicateCount duplicate${if (duplicateCount == 1) "" else "s"} available. Duplicates can only be burned for Soul Shards to buy packs.",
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
                                        containerColor = DeepBurgundy,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("card_detail_burn_all")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showBurnOneConfirm && onBurnOne != null) {
        AlertDialog(
            onDismissRequest = { showBurnOneConfirm = false },
            containerColor = HexSurface,
            title = { Text("Burn Duplicate?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "Burn 1 duplicate of ${card.name} for +${card.rarity.burnValue} Soul Shards? You will keep ${ownedQty - 1} cop${if (ownedQty - 1 == 1) "y" else "ies"}.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showBurnOneConfirm = false
                        onBurnOne()
                    }
                ) {
                    Text("BURN", color = AgedBrass, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBurnOneConfirm = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            }
        )
    }

    if (showBurnAllConfirm && onBurnAllDuplicates != null) {
        AlertDialog(
            onDismissRequest = { showBurnAllConfirm = false },
            containerColor = HexSurface,
            title = { Text("Burn All Duplicates?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "Burn all $duplicateCount duplicates of ${card.name} for +${duplicateCount * card.rarity.burnValue} Soul Shards? One copy will remain safe in your collection.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showBurnAllConfirm = false
                        onBurnAllDuplicates()
                    }
                ) {
                    Text("BURN ALL", color = AgedBrass, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBurnAllConfirm = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            }
        )
    }
}
