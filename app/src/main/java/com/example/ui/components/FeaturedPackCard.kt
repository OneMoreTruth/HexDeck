package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.PackOpeningConfig
import com.example.model.PackTier
import com.example.model.formatCount
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeepBurgundy
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Editorial CrownCards-inspired hero card showcasing a featured booster pack on Home & Market.
 */
@Composable
fun FeaturedPackCard(
    tier: PackTier,
    eyebrow: String,
    ctaLabel: String,
    secondaryLabel: String? = null,
    onInspect: () -> Unit,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: (() -> Unit)? = null,
    testTag: String = "featured_pack_card",
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(HexDeckTokens.LargeCardCorner)
    val currencyLabel = when {
        tier.isGemsOnly -> "${formatCount(tier.cost)} GEMS"
        tier.usesShards -> "${formatCount(tier.cost)} SHARDS"
        else -> "${formatCount(tier.cost)} COINS"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        tier.accentColor.copy(alpha = 0.22f),
                        BurgundyContainer.copy(alpha = 0.45f),
                        HexSurface,
                        HexCharcoal
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(AgedBrass.copy(alpha = 0.7f), tier.accentColor.copy(alpha = 0.3f), AntiqueBronze.copy(alpha = 0.55f))
                ),
                shape = shape
            )
            .clickable(onClick = onInspect)
            .padding(16.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Pack Art
            Box(
                modifier = Modifier
                    .width(102.dp)
                    .aspectRatio(0.67f)
                    .rotate(-2.5f)
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(10.dp),
                        ambientColor = tier.accentColor,
                        spotColor = tier.accentColor
                    )
                    .clip(RoundedCornerShape(10.dp))
                    .background(HexBackground)
                    .border(1.dp, AgedBrass.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            ) {
                Image(
                    painter = painterResource(id = tier.artResId ?: PackOpeningConfig.PACK_TEXTURE_RES_ID),
                    contentDescription = tier.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Editorial Content & Actions
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(label = eyebrow, color = AgedBrass)
                    StatusPill(label = currencyLabel, color = MutedParchment)
                }

                Text(
                    text = tier.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = CinzelFontFamily,
                        color = TextPrimary
                    )
                )

                Text(
                    text = "${tier.cardCount} cards · ${tier.guaranteeText}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = tier.accentColor,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                )

                Text(
                    text = tier.tagline,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontSize = 11.5.sp
                    )
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrimaryActionButton(
                        text = ctaLabel,
                        onClick = onPrimaryAction,
                        icon = if (tier.isGemsOnly) Icons.Default.Schedule else Icons.Default.Style,
                        containerColor = if (tier.isGemsOnly) HexSurface else DeepBurgundy,
                        contentColor = if (tier.isGemsOnly) AgedBrass else TextPrimary,
                        modifier = Modifier
                            .weight(1.35f)
                            .testTag("${testTag}_primary_cta")
                    )
                    if (secondaryLabel != null && onSecondaryAction != null) {
                        SecondaryActionButton(
                            text = secondaryLabel,
                            onClick = onSecondaryAction,
                            borderColor = AntiqueBronze.copy(alpha = 0.45f),
                            modifier = Modifier
                                .weight(0.95f)
                                .testTag("${testTag}_secondary_cta")
                        )
                    }
                }
            }
        }
    }
}
