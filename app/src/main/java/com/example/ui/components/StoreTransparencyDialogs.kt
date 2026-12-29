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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.AppConfig
import com.example.model.PackTier
import com.example.model.Rarity
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexSurface
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Per-pack pre-purchase Drop Rates & Store Transparency modal.
 * Reads all probabilities and Soul Shard burn values directly from AppConfig.
 */
@Composable
fun PackDropRatesDialog(
    tier: PackTier,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = HexSurface,
        shape = RoundedCornerShape(HexDeckTokens.PanelCorner),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "DROP RATES & RULES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = tier.accentColor,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = tier.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = PirataOneFontFamily,
                        color = TextPrimary
                    )
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Guarantee & Pool Summary
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                        .background(HexBackground)
                        .border(1.dp, tier.accentColor.copy(alpha = 0.45f), RoundedCornerShape(HexDeckTokens.TileCorner))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${tier.cardCount} cards · ${tier.guaranteeText}",
                        style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Pool Focus: ${tier.poolFocus}",
                        style = MaterialTheme.typography.bodySmall.copy(color = tier.accentColor)
                    )
                    Text(
                        text = tier.oddsDisclosure,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                    )
                }

                Text(
                    text = "RARITY PROBABILITIES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Rarity.entries.forEach { rarity ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(rarity.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = rarity.displayName,
                                style = MaterialTheme.typography.bodyMedium.copy(color = rarity.color, fontWeight = FontWeight.Medium)
                            )
                        }
                        Text(
                            text = AppConfig.formatRarityDropRate(rarity, tier.id),
                            style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary)
                        )
                    }
                }

                Text(
                    text = "Cursed cards are the rarest tier in HexDeck with an exact 1 in 3,000 (0.033%) chance per card draw across all packs.",
                    style = MaterialTheme.typography.bodySmall.copy(color = Rarity.CURSED.color, fontSize = 11.sp)
                )

                if (tier.guaranteedRarePlus) {
                    Text(
                        text = "Final slot guarantee: draws strictly from Rare (69.2%), Ultra Rare (24.6%), or Legendary (6.2%) unless the 1 in 3,000 Cursed anomaly hits.",
                        style = MaterialTheme.typography.bodySmall.copy(color = BrightCrimson, fontSize = 11.sp)
                    )
                }

                HorizontalDivider(color = HexBorder)

                Text(
                    text = "DUPLICATE BURN & SHARD RULES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ShardViolet,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Extra copies (above 1 owned) can only be burned in the Binder (individually or in bulk) for Soul Shards to buy packs, or traded with accepted friends:",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Rarity.entries.forEach { rarity ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(rarity.displayName, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            Text(
                                "Burn +${rarity.burnValue} Shards",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                            )
                        }
                    }
                }
                if (tier == PackTier.CURSED_FOIL_BUNDLE) {
                    Text(
                        text = "Cursed Foil cushion: each duplicate pulled from this bundle grants +${AppConfig.CURSED_FOIL_DUP_SHARD_BONUS} bonus Soul Shards.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TarnishedGold, fontSize = 11.sp)
                    )
                }

                if (tier.acceptsGems) {
                    HorizontalDivider(color = HexBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                            .background(HexBackground)
                            .border(1.dp, TarnishedGold.copy(alpha = 0.45f), RoundedCornerShape(HexDeckTokens.TileCorner))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = TarnishedGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Gem option (${tier.gemCost} Gems): ${AppConfig.GEMS_PRICE_DISCLOSURE}.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("drop_rates_close_button")
            ) {
                Text("CLOSE", style = MaterialTheme.typography.labelLarge.copy(color = BrightCrimson))
            }
        }
    )
}

/**
 * Transparent Coming Soon prompt shown whenever the player interacts with the Gems currency
 * since there is not yet a live way to earn or purchase Gems.
 */
@Composable
fun GemsComingSoonDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = HexSurface,
        shape = RoundedCornerShape(HexDeckTokens.PanelCorner),
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(TarnishedGold.copy(alpha = 0.16f))
                        .border(1.5.dp, TarnishedGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = TarnishedGold,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = AppConfig.GEMS_COMING_SOON_TITLE,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = PirataOneFontFamily,
                        color = TarnishedGold
                    ),
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = AppConfig.GEMS_COMING_SOON_MESSAGE,
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                        .background(HexBackground)
                        .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.TileCorner))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = TarnishedGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = AppConfig.GEMS_PRICE_DISCLOSURE,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                    )
                }
                Text(
                    text = "For now, earn Coins from Battle Arena clashes and Daily Tributes, and burn duplicate cards for Soul Shards.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BloodRed,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                modifier = Modifier.testTag("gems_coming_soon_dismiss")
            ) {
                Text("GOT IT", style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary))
            }
        }
    )
}
