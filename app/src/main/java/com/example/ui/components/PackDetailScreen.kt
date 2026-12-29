package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.formatCount
import com.example.ui.theme.TextSecondary
import java.util.Locale

/**
 * Liquid Glass Booster Pack Detail Bottom Sheet:
 * - 36dp top corners, containerColor #EB231620
 * - Interactive 3D-tilting pack art (TiltArt, up to 12 deg on drag)
 * - Switches root blurred backdrop to this pack's artwork while open
 * - Real drop rates, currency validation, and purchase / gems callbacks
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackDetailScreen(
    tier: PackTier,
    player: PlayerProfile,
    catalogCount: Int,
    onDismiss: () -> Unit,
    onBuy: () -> Unit,
    onShowFullRules: () -> Unit,
    onGemsClick: () -> Unit
) {
    val balance = when {
        tier.isGemsOnly -> player.gems
        tier.usesShards -> player.shards
        else -> player.coins
    }
    val canAfford = !tier.isGemsOnly && balance >= tier.cost
    val missingAmount = (tier.cost - balance).coerceAtLeast(0)
    val canOpen = canAfford && catalogCount > 0
    val currencyLabel = when {
        tier.isGemsOnly -> "gems"
        tier.usesShards -> "shards"
        else -> "coins"
    }
    val rates = tier.dropRates
    val artRes = tier.artResId ?: R.drawable.pack_standard_crypt

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val setBackdropOverride = LocalBackdropOverride.current
    DisposableEffect(artRes) {
        setBackdropOverride(artRes)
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
                .testTag("pack_detail_sheet"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (tier == PackTier.CURSED_FOIL_BUNDLE) {
                CursedFoilPack3DView(
                    playRipOpen = false,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(320.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .testTag("cursed_foil_3d_preview")
                )
            } else {
                TiltArtResource(
                    resId = artRes,
                    description = tier.title,
                    aspectRatio = 2f / 3f,
                    contentScale = ContentScale.Fit,
                    preferRgb565 = false
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tier.title,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${tier.cardCount} cards · ${tier.guaranteeText} · ${formatCount(tier.cost)} $currencyLabel",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            Text(
                text = tier.description,
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // Drop rate preview bars
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Drop rates",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = tier.poolFocus,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Rarity.entries.forEach { rarity ->
                    val pct = rates[rarity] ?: rarity.dropRatePercent
                    val formatted = if (pct < 1.0) {
                        String.format(Locale.US, "%.2f%%", pct)
                    } else {
                        String.format(Locale.US, "%.0f%%", pct)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = rarity.displayName,
                                color = rarity.color,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = formatted,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (pct / 100.0).toFloat().coerceIn(0.01f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                            color = rarity.color,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }

            GlassListRow(
                title = "Full odds & transparency rules",
                trailingText = "Details",
                showDividerAbove = false,
                onClick = onShowFullRules,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 16.dp)
                    .testTag("pack_detail_full_rules")
            )

            // Primary Buy / Gems CTA
            if (tier.isGemsOnly) {
                GlassCapsuleButton(
                    text = "${formatCount(tier.cost)} gems · Coming soon",
                    leadingIcon = Icons.Filled.Diamond,
                    onClick = onGemsClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pack_detail_gems_only")
                )
            } else {
                val buyText = when {
                    catalogCount == 0 -> "Catalog loading..."
                    canAfford -> "Open pack · ${formatCount(tier.cost)} $currencyLabel"
                    else -> "Need ${formatCount(missingAmount)} more $currencyLabel"
                }
                GlassAccentButton(
                    text = buyText,
                    enabled = canOpen,
                    onClick = onBuy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pack_detail_buy_button")
                )

                if (tier.acceptsGems && tier.gemCost != null) {
                    GlassCapsuleButton(
                        text = "${formatCount(tier.gemCost)} gems option · Coming soon",
                        leadingIcon = Icons.Filled.Diamond,
                        onClick = onGemsClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pack_detail_gems_secondary")
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            GlassPrimaryButton(
                text = "Done",
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pack_detail_done")
            )
        }
    }
}
