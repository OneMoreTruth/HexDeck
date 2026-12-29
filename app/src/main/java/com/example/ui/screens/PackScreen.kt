package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.ui.components.FastDrawableImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HexDeckAudioManager
import com.example.config.AppConfig
import com.example.config.PackOpeningConfig
import com.example.model.HorrorCard
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.PulledCard
import com.example.model.Rarity
import com.example.model.formatCount
import com.example.model.formatPackCountdown
import com.example.ui.PackStage
import kotlinx.coroutines.delay
import com.example.ui.components.CursedFoilPackRip3DScreen
import com.example.ui.components.FitButtonText
import com.example.ui.components.FlippableCard
import com.example.ui.components.GemsComingSoonDialog
import com.example.ui.components.InteractivePackRipView
import com.example.ui.components.PackDropRatesDialog
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.Obsidian
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.ZincBorder

@Composable
fun PackScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    recentPulls: List<HorrorCard> = emptyList(),
    stage: PackStage,
    selectedTier: PackTier,
    notificationsEnabled: Boolean,
    onToggleNotifications: () -> Unit,
    onSelectTier: (PackTier) -> Unit,
    onBuyPack: (PackTier, Boolean, Boolean) -> Unit,
    onTearPack: () -> Unit,
    onRevealCard: (Int) -> Unit,
    onFlipAll: () -> Unit,
    onCloseReveal: () -> Unit,
    onOpenMarketplace: () -> Unit = {},
    dailyBonusAvailable: Boolean = false,
    onClaimDailyBonus: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showOddsDialog by remember { mutableStateOf(false) }
    var dropRatesPack by remember { mutableStateOf<PackTier?>(null) }
    var showGemsComingSoon by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    if (stage !is PackStage.Idle) {
        BackHandler {
            if (stage is PackStage.Revealing && stage.pulls.any { !it.isRevealed }) {
                onFlipAll()
            } else {
                onCloseReveal()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = stage,
            transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
            label = "pack_stage"
        ) { currentStage ->
            when (currentStage) {
                is PackStage.Idle -> PackVaultView(
                    player = player,
                    catalogCount = catalog.size,
                    selectedTier = selectedTier,
                    notificationsEnabled = notificationsEnabled,
                    onToggleNotifications = onToggleNotifications,
                    onSelectTier = onSelectTier,
                    onBuyPack = { tier, useFree, useTimedFree ->
                        if (tier.isGemsOnly && !useFree && !useTimedFree) {
                            showGemsComingSoon = true
                        } else {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onBuyPack(tier, useFree, useTimedFree)
                        }
                    },
                    onShowOdds = { showOddsDialog = true },
                    onShowPackRates = { dropRatesPack = it },
                    onShowGemsComingSoon = { showGemsComingSoon = true },
                    onOpenMarketplace = onOpenMarketplace,
                    dailyBonusAvailable = dailyBonusAvailable,
                    onClaimDailyBonus = onClaimDailyBonus
                )
                is PackStage.SealedReady -> {
                    val effectiveTier = if (currentStage.isFreePack || currentStage.isTimedFreePack) {
                        PackTier.STANDARD
                    } else {
                        currentStage.tier
                    }
                    if (effectiveTier == PackTier.CURSED_FOIL_BUNDLE) {
                        CursedFoilPackRip3DScreen(
                            pulls = currentStage.pulls,
                            onRipFinished = onTearPack
                        )
                    } else {
                        val highestRarity = currentStage.pulls.maxByOrNull { it.card.rarity.rank }?.card?.rarity ?: Rarity.COMMON
                        InteractivePackRipView(
                            tier = effectiveTier,
                            isFreePack = currentStage.isFreePack || currentStage.isTimedFreePack,
                            highestRarity = highestRarity,
                            customTitle = when {
                                currentStage.isTimedFreePack -> "4H STANDARD CRYPT"
                                currentStage.isFreePack -> "FREE STANDARD CRYPT"
                                else -> null
                            },
                            cardCount = currentStage.pulls.size,
                            onRipFinished = onTearPack
                        )
                    }
                }
                is PackStage.Revealing -> PackRevealGridView(
                    tier = currentStage.tier,
                    isFreePack = currentStage.isFreePack,
                    isTimedFreePack = currentStage.isTimedFreePack,
                    freePacksRemaining = player.freePacks,
                    pulls = currentStage.pulls,
                    canBuyAgain = !currentStage.isTimedFreePack && catalog.isNotEmpty() && when {
                        currentStage.isFreePack -> player.freePacks > 0
                        currentStage.tier.usesShards -> player.shards >= currentStage.tier.cost
                        else -> player.coins >= currentStage.tier.cost
                    },
                    onFlipCard = { idx ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val flipped = currentStage.pulls.getOrNull(idx)
                        if (flipped != null && !flipped.isRevealed) {
                            HexDeckAudioManager.playRarityReveal(flipped.card.rarity)
                        }
                        onRevealCard(idx)
                    },
                    onFlipAll = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        val topUnrevealed = currentStage.pulls
                            .filter { !it.isRevealed }
                            .maxByOrNull { it.card.rarity.rank }
                            ?.card?.rarity
                        if (topUnrevealed != null) {
                            HexDeckAudioManager.playRarityReveal(topUnrevealed)
                        }
                        onFlipAll()
                    },
                    onReturn = onCloseReveal,
                    onOpenAnother = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onBuyPack(
                            currentStage.tier,
                            currentStage.isFreePack && player.freePacks > 0,
                            false
                        )
                    }
                )
            }
        }
    }

    if (showOddsDialog) {
        DropOddsDialog(onDismiss = { showOddsDialog = false })
    }
    dropRatesPack?.let { tier ->
        PackDropRatesDialog(tier = tier, onDismiss = { dropRatesPack = null })
    }
    if (showGemsComingSoon) {
        GemsComingSoonDialog(onDismiss = { showGemsComingSoon = false })
    }
}

@Composable
private fun PackArtPlaceholder(
    tier: PackTier,
    isFreePack: Boolean = false,
    freeBadgeLabel: String = "FREE STARTER",
    isLockedByCoins: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = when {
        isFreePack -> RarityLegendaryGold
        else -> tier.accentColor
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Obsidian)
            .border(1.dp, accent.copy(alpha = if (isLockedByCoins) 0.25f else 0.7f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        FastDrawableImage(
            resId = tier.artResId ?: PackOpeningConfig.PACK_TEXTURE_RES_ID,
            contentDescription = tier.title,
            maxWidthPx = 480,
            preferRgb565 = false,
            contentScale = ContentScale.Crop,
            alpha = if (isLockedByCoins) 0.38f else 1f,
            modifier = Modifier.fillMaxSize()
        )
        if (!isFreePack && tier != PackTier.STANDARD) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(tier.accentColor.copy(alpha = 0.08f))
            )
        }
        if (isLockedByCoins) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Obsidian.copy(alpha = 0.85f))
                    .border(1.dp, AshGray.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked pack",
                        tint = AshGray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "LOCKED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                            color = AshGray
                        )
                    )
                }
            }
        }
        when {
            isFreePack -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(RarityLegendaryGold)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = freeBadgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, color = Obsidian, fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
            tier.guaranteedRarePlus -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CrimsonPrimary.copy(alpha = 0.92f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "RARE+ GUARANTEED",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, color = BoneWhite)
                    )
                }
            }
            tier != PackTier.STANDARD -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Obsidian.copy(alpha = 0.88f))
                        .border(0.75.dp, tier.accentColor.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${tier.cardCount} CARDS",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, color = tier.accentColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun PackVaultView(
    player: PlayerProfile,
    catalogCount: Int,
    selectedTier: PackTier,
    notificationsEnabled: Boolean,
    onToggleNotifications: () -> Unit,
    onSelectTier: (PackTier) -> Unit,
    onBuyPack: (PackTier, Boolean, Boolean) -> Unit,
    onShowOdds: () -> Unit,
    onShowPackRates: (PackTier) -> Unit,
    onShowGemsComingSoon: () -> Unit,
    onOpenMarketplace: () -> Unit,
    dailyBonusAvailable: Boolean,
    onClaimDailyBonus: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Pack Vault", style = MaterialTheme.typography.displayMedium)
                Text(
                    "Packs Opened: ${player.packsOpened}",
                    style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                val soundOn by HexDeckAudioManager.isSoundEnabled.collectAsState()
                IconButton(
                    onClick = { HexDeckAudioManager.toggleSound() },
                    modifier = Modifier.testTag("pack_sound_toggle_button")
                ) {
                    Icon(
                        imageVector = if (soundOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = if (soundOn) "Mute sound effects and ambience" else "Unmute sound effects and ambience",
                        tint = if (soundOn) BoneWhite else AshGray
                    )
                }
                IconButton(
                    onClick = onShowOdds,
                    modifier = Modifier.testTag("odds_info_button")
                ) {
                    Icon(Icons.Default.Info, contentDescription = "View pack drop rates", tint = AshGray)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 7-Day Daily Login Reward Banner
        val dailyState = player.dailyLoginState()
        val dailyReward = dailyState.activeRewardDay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        if (dailyBonusAvailable) {
                            listOf(Color(0xFF281E07), CryptSurface)
                        } else {
                            listOf(CryptSurface, CryptSurface)
                        }
                    )
                )
                .border(
                    1.dp,
                    if (dailyBonusAvailable) CoinGold.copy(alpha = 0.72f) else ZincBorder,
                    RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("daily_bonus_card"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MonetizationOn,
                contentDescription = null,
                tint = if (dailyBonusAvailable) CoinGold else AshGray,
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "7-Day Login · Day ${dailyReward.day} of 7",
                    style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = if (dailyBonusAvailable) dailyReward.summaryLine()
                    else "Claimed today · Day ${dailyReward.day} unlocks tomorrow",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (dailyBonusAvailable) CoinGold else AshGray,
                        fontSize = 11.sp
                    )
                )
            }
            Button(
                onClick = onClaimDailyBonus,
                enabled = dailyBonusAvailable,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoinGold,
                    contentColor = Obsidian,
                    disabledContainerColor = Color(0xFF27272A),
                    disabledContentColor = AshGray
                ),
                modifier = Modifier.height(48.dp).testTag("claim_daily_bonus_button")
            ) {
                FitButtonText(
                    text = if (dailyBonusAvailable) "CLAIM" else "DONE",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (dailyBonusAvailable) Obsidian else AshGray,
                        fontSize = 11.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Repeating 4-Hour Free Pack with live countdown & notification toggle
        TimedFreePackCard(
            player = player,
            catalogCount = catalogCount,
            notificationsEnabled = notificationsEnabled,
            onToggleNotifications = onToggleNotifications,
            onClaimTimedPack = { onBuyPack(PackTier.STANDARD, false, true) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Dedicated Free Starter Packs card (new users start with 5 free packs)
        if (player.freePacks > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF2B1C08), CryptSurface, Color(0xFF240B0E))
                        )
                    )
                    .border(1.5.dp, RarityLegendaryGold.copy(alpha = 0.78f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PackArtPlaceholder(
                    tier = PackTier.STANDARD,
                    isFreePack = true,
                    modifier = Modifier.width(86.dp).aspectRatio(0.75f)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = RarityLegendaryGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "${player.freePacks} / ${AppConfig.STARTING_FREE_PACKS} FREE PACKS",
                            style = MaterialTheme.typography.labelLarge.copy(color = RarityLegendaryGold, fontSize = 11.sp)
                        )
                    }
                    Text(
                        "Standard Crypt Starter Packs",
                        style = MaterialTheme.typography.titleMedium.copy(color = BoneWhite)
                    )
                    Text(
                        "5 cards each · Standard odds · No Coins required",
                        style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                    )
                    Button(
                        onClick = { onBuyPack(PackTier.STANDARD, true, false) },
                        enabled = catalogCount > 0,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("claim_free_pack_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RarityLegendaryGold,
                            contentColor = Obsidian,
                            disabledContainerColor = Color(0xFF27272A),
                            disabledContentColor = AshGray
                        )
                    ) {
                        FitButtonText(
                            text = "OPEN STANDARD CRYPT",
                            style = MaterialTheme.typography.labelLarge.copy(color = Obsidian, fontSize = 11.sp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CryptSurface)
                    .border(1.dp, ZincBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = AshGray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Standard Crypt Starter Packs", style = MaterialTheme.typography.bodySmall.copy(color = AshGray))
                }
                Text("0 / ${AppConfig.STARTING_FREE_PACKS} CLAIMED", style = MaterialTheme.typography.labelSmall.copy(color = SuccessEmerald))
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF210F14), CryptSurface, Color(0xFF1D150A))
                    )
                )
                .border(1.dp, RarityLegendaryGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenMarketplace)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("vault_open_marketplace_banner"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Storefront,
                contentDescription = null,
                tint = RarityLegendaryGold,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Explore the Marketplace",
                    style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Browse all ${PackTier.entries.size} illustrated packs & filter by Coins or Shards",
                    style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 11.sp)
                )
            }
            Text(
                text = "SHOP",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = RarityLegendaryGold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            "PACK ARCHIVE (${PackTier.entries.size} PACKS)",
            style = MaterialTheme.typography.labelLarge.copy(color = AshGray, letterSpacing = 1.6.sp, fontSize = 11.sp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(PackTier.entries, key = { it.id }) { tier ->
                val isSelected = selectedTier == tier
                val balance = when {
                    tier.isGemsOnly -> player.gems
                    tier.usesShards -> player.shards
                    else -> player.coins
                }
                val tierUnlocked = !tier.isGemsOnly && balance >= tier.cost
                val currencyTint = when {
                    tier.isGemsOnly -> CoinGold
                    tier.usesShards -> Color(0xFFA855F7)
                    else -> CoinGold
                }
                Column(
                    modifier = Modifier
                        .width(126.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CryptSurface)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) tier.accentColor else ZincBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectTier(tier) }
                        .padding(8.dp)
                        .testTag("pack_tier_${tier.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PackArtPlaceholder(
                        tier = tier,
                        isLockedByCoins = !tierUnlocked && !tier.isGemsOnly,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.67f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tier.shortTitle(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 11.sp,
                            color = if (isSelected) BoneWhite else AshGray
                        ),
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.height(30.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when {
                                tier.isGemsOnly -> Icons.Default.AutoAwesome
                                !tierUnlocked -> Icons.Default.Lock
                                tier.usesShards -> Icons.Default.Diamond
                                else -> Icons.Default.MonetizationOn
                            },
                            contentDescription = null,
                            tint = if (tierUnlocked || tier.isGemsOnly) currencyTint else AshGray,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = when {
                                tier.isGemsOnly -> "${formatCount(tier.cost)} G"
                                tier.usesShards -> "${formatCount(tier.cost)} SH"
                                else -> formatCount(tier.cost)
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (tierUnlocked || tier.isGemsOnly) currencyTint else AshGray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val playerBalance = when {
            selectedTier.isGemsOnly -> player.gems
            selectedTier.usesShards -> player.shards
            else -> player.coins
        }
        val canAfford = !selectedTier.isGemsOnly && playerBalance >= selectedTier.cost
        val missingCount = (selectedTier.cost - playerBalance).coerceAtLeast(0)
        val canOpen = canAfford && catalogCount > 0
        val currencyLabel = when {
            selectedTier.isGemsOnly -> "GEMS"
            selectedTier.usesShards -> "SHARDS"
            else -> "COINS"
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(selectedTier.accentColor.copy(alpha = 0.14f), CryptSurface)
                    )
                )
                .border(1.dp, selectedTier.accentColor.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                selectedTier.title.uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = CinzelFontFamily, letterSpacing = 1.2.sp),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                selectedTier.tagline,
                style = MaterialTheme.typography.bodyMedium.copy(color = selectedTier.accentColor, fontWeight = FontWeight.Medium),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                selectedTier.description,
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PackMetaBadge("CARDS", "${selectedTier.cardCount}", BoneWhite, Modifier.weight(0.7f))
                PackMetaBadge("GUARANTEE", selectedTier.guaranteeText, selectedTier.accentColor, Modifier.weight(1.2f))
                PackMetaBadge("POOL", selectedTier.poolFocus, BoneWhite, Modifier.weight(1.2f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Rarity.entries.forEach { rarity ->
                    val label = AppConfig.formatCompactRarityDropRate(rarity, selectedTier.id)
                    OddsChip(rarity.shortCode, label, rarity.color, Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = { onShowPackRates(selectedTier) }) {
                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(14.dp), tint = BoneWhite)
                Spacer(modifier = Modifier.width(6.dp))
                FitButtonText(
                    text = "VIEW FULL DROP RATES & SHARD RULES",
                    style = MaterialTheme.typography.labelSmall.copy(color = BoneWhite, letterSpacing = 0.6.sp),
                    minFontSize = 8.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    if (selectedTier.isGemsOnly) {
                        onShowGemsComingSoon()
                    } else {
                        onBuyPack(selectedTier, false, false)
                    }
                },
                enabled = selectedTier.isGemsOnly || canOpen,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("open_pack_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        selectedTier.isGemsOnly -> Color(0xFF27272A)
                        selectedTier.usesShards -> Color(0xFF7C5187)
                        else -> CrimsonPrimary
                    },
                    contentColor = if (selectedTier.isGemsOnly) CoinGold else BoneWhite,
                    disabledContainerColor = Color(0xFF27272A),
                    disabledContentColor = AshGray
                )
            ) {
                Icon(
                    imageVector = when {
                        selectedTier.isGemsOnly -> Icons.Default.AutoAwesome
                        !canAfford -> Icons.Default.Lock
                        selectedTier.usesShards -> Icons.Default.Diamond
                        else -> Icons.Default.Style
                    },
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                FitButtonText(
                    text = when {
                        selectedTier.isGemsOnly -> "${formatCount(selectedTier.cost)} GEMS · COMING SOON"
                        catalogCount == 0 -> "AWAITING CARD CATALOG"
                        canAfford -> "UNLOCK FOR ${formatCount(selectedTier.cost)} $currencyLabel"
                        else -> "MISSING ${formatCount(missingCount)} $currencyLabel"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = when {
                            selectedTier.isGemsOnly -> CoinGold
                            !canOpen -> AshGray
                            else -> BoneWhite
                        }
                    )
                )
            }
            if (!selectedTier.isGemsOnly && selectedTier.gemCost != null) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onShowGemsComingSoon,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    FitButtonText(
                        text = "OR ${selectedTier.gemCost} GEMS · COMING SOON",
                        style = MaterialTheme.typography.labelLarge.copy(color = CoinGold, fontSize = 11.sp)
                    )
                }
            }
            if (catalogCount == 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No stock cards included. Add your trading cards to enable pack opening.",
                    style = MaterialTheme.typography.bodySmall.copy(color = AshGray),
                    textAlign = TextAlign.Center
                )
            } else if (!selectedTier.isGemsOnly && !canAfford) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (selectedTier.usesShards) {
                        "Sacrifice duplicate cards in your Binder to earn Soul Shards."
                    } else {
                        "Claim your Daily Tribute or win Battle Arena clashes to earn Coins."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = selectedTier.accentColor),
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun PackMetaBadge(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Obsidian.copy(alpha = 0.72f))
            .border(1.dp, ZincBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = AshGray, fontSize = 8.sp, letterSpacing = 0.8.sp))
        Text(
            value,
            style = MaterialTheme.typography.labelSmall.copy(color = valueColor, fontSize = 9.sp, fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun TimedFreePackCard(
    player: PlayerProfile,
    catalogCount: Int,
    notificationsEnabled: Boolean,
    onToggleNotifications: () -> Unit,
    onClaimTimedPack: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val nextReadyAtMs = player.nextTimedFreePackAtMs

    LaunchedEffect(nextReadyAtMs) {
        nowMs = System.currentTimeMillis()
        if (nextReadyAtMs != null && nextReadyAtMs > nowMs) {
            while (System.currentTimeMillis() < nextReadyAtMs) {
                delay(1000L)
                nowMs = System.currentTimeMillis()
            }
            nowMs = System.currentTimeMillis()
        }
    }

    val remainingMs = player.timedFreePackRemainingMs(nowMs)
    val isReady = remainingMs <= 0L
    val progress = if (isReady) {
        1f
    } else {
        (1f - remainingMs.toFloat() / AppConfig.FREE_PACK_COOLDOWN_MS.toFloat()).coerceIn(0f, 1f)
    }
    val accent = if (isReady) SuccessEmerald else CrimsonPrimary
    val countdownText = formatPackCountdown(remainingMs)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    if (isReady) {
                        listOf(Color(0xFF0A241A), CryptSurface, Color(0xFF0F291E))
                    } else {
                        listOf(Color(0xFF1A1014), CryptSurface, Color(0xFF121216))
                    }
                )
            )
            .border(1.5.dp, accent.copy(alpha = if (isReady) 0.85f else 0.45f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PackArtPlaceholder(
                tier = PackTier.STANDARD,
                isFreePack = isReady,
                freeBadgeLabel = "4H FREE",
                isLockedByCoins = !isReady,
                modifier = Modifier
                    .width(74.dp)
                    .aspectRatio(0.75f)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isReady) "READY TO CLAIM" else "EVERY ${AppConfig.FREE_PACK_COOLDOWN_HOURS} HOURS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accent,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    IconButton(
                        onClick = onToggleNotifications,
                        modifier = Modifier.testTag("timed_pack_notify_toggle")
                    ) {
                        Icon(
                            imageVector = if (notificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                            contentDescription = if (notificationsEnabled) {
                                "Disable free pack countdown notifications"
                            } else {
                                "Enable free pack countdown notifications"
                            },
                            tint = if (notificationsEnabled) SuccessEmerald else AshGray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = "${AppConfig.FREE_PACK_COOLDOWN_HOURS}-Hour Standard Crypt Pack",
                    style = MaterialTheme.typography.titleMedium.copy(color = BoneWhite)
                )
                if (isReady) {
                    Text(
                        text = "5 cards · Standard Crypt odds · Resets when claimed",
                        style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                    )
                } else {
                    Text(
                        text = countdownText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = BoneWhite,
                            fontFamily = CinzelFontFamily,
                            letterSpacing = 2.sp
                        ),
                        modifier = Modifier.testTag("timed_pack_countdown_text")
                    )
                }
            }
        }

        if (!isReady) {
            LinearProgressIndicator(
                progress = { progress },
                color = CrimsonPrimary,
                trackColor = Color(0xFF27272A),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (notificationsEnabled) "Countdown alerts active" else "Tap bell for countdown alerts",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (notificationsEnabled) SuccessEmerald else AshGray,
                        fontSize = 11.sp
                    )
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(color = AshGray, fontSize = 10.sp)
                )
            }
        }

        Button(
            onClick = onClaimTimedPack,
            enabled = isReady && catalogCount > 0,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("claim_timed_free_pack_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SuccessEmerald,
                contentColor = Obsidian,
                disabledContainerColor = Color(0xFF27272A),
                disabledContentColor = AshGray
            )
        ) {
            Icon(
                imageVector = if (isReady) Icons.Default.CardGiftcard else Icons.Default.Schedule,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            FitButtonText(
                text = when {
                    catalogCount == 0 -> "AWAITING CARD CATALOG"
                    isReady -> "CLAIM FREE PACK"
                    else -> "NEXT PACK IN $countdownText"
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (isReady && catalogCount > 0) Obsidian else AshGray,
                    fontSize = 12.sp
                )
            )
        }
    }
}

@Composable
private fun OddsChip(label: String, rate: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Obsidian.copy(alpha = 0.7f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(color = color, fontSize = 8.sp))
        Text(rate, style = MaterialTheme.typography.labelMedium.copy(color = BoneWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp))
    }
}

@Composable
private fun PackRevealGridView(
    tier: PackTier,
    isFreePack: Boolean,
    isTimedFreePack: Boolean,
    freePacksRemaining: Int,
    pulls: List<PulledCard>,
    canBuyAgain: Boolean,
    onFlipCard: (Int) -> Unit,
    onFlipAll: () -> Unit,
    onReturn: () -> Unit,
    onOpenAnother: () -> Unit
) {
    val allRevealed = pulls.all { it.isRevealed }
    val highestRarity = pulls.filter { it.isRevealed }.maxByOrNull { it.card.rarity.rank }?.card?.rarity
    val density = LocalDensity.current.density

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(if (allRevealed) "Summoning Complete" else "Tap Cards to Reveal", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(2.dp))
        val newCount = pulls.count { it.isRevealed && it.isNew }
        Text(
            text = if (allRevealed) "$newCount new · ${pulls.size - newCount} duplicate${if (pulls.size - newCount == 1) "" else "s"}"
            else "${pulls.count { it.isRevealed }} / ${pulls.size} revealed",
            style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
        )
        Spacer(modifier = Modifier.height(18.dp))

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (i in 0 until minOf(3, pulls.size)) {
                val p = pulls[i]
                DealtCardSlot3D(
                    index = i,
                    total = pulls.size,
                    density = density,
                    modifier = Modifier.weight(1f)
                ) {
                    FlippableCard(
                        card = p.card,
                        isRevealed = p.isRevealed,
                        onFlip = { onFlipCard(i) },
                        pullBadge = if (p.isNew) "NEW" else "DUP",
                        isCompact = true,
                        modifier = Modifier.fillMaxWidth().testTag("pulled_card_$i")
                    )
                }
            }
        }
        if (pulls.size > 3) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(0.72f), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                for (i in 3 until pulls.size) {
                    val p = pulls[i]
                    DealtCardSlot3D(
                        index = i,
                        total = pulls.size,
                        density = density,
                        modifier = Modifier.weight(1f)
                    ) {
                        FlippableCard(
                            card = p.card,
                            isRevealed = p.isRevealed,
                            onFlip = { onFlipCard(i) },
                            pullBadge = if (p.isNew) "NEW" else "DUP",
                            isCompact = true,
                            modifier = Modifier.fillMaxWidth().testTag("pulled_card_$i")
                        )
                    }
                }
            }
        }

        if (highestRarity != null && highestRarity.rank >= Rarity.ULTRA_RARE.rank) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(highestRarity.color.copy(alpha = 0.16f))
                    .border(1.dp, highestRarity.color, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = highestRarity.color, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "${highestRarity.displayName.uppercase()} PULL!",
                        style = MaterialTheme.typography.labelLarge.copy(color = highestRarity.color, fontSize = 12.sp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        if (!allRevealed) {
            Button(
                onClick = onFlipAll,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("flip_all_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                FitButtonText(text = "REVEAL ALL", style = MaterialTheme.typography.labelLarge)
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onReturn,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("return_to_vault_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    FitButtonText(text = "VAULT", style = MaterialTheme.typography.labelLarge)
                }
                val unitSuffix = when {
                    tier.isGemsOnly -> " G"
                    tier.usesShards -> " SH"
                    else -> ""
                }
                val formattedCost = formatCount(tier.cost)
                Button(
                    onClick = onOpenAnother,
                    enabled = canBuyAgain && !tier.isGemsOnly,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1.3f).height(50.dp).testTag("open_another_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (tier.usesShards && !isFreePack && !isTimedFreePack) Color(0xFF7C5187) else CrimsonPrimary,
                        disabledContainerColor = Color(0xFF27272A)
                    )
                ) {
                    FitButtonText(
                        text = when {
                            isTimedFreePack -> "NEXT IN ${AppConfig.FREE_PACK_COOLDOWN_HOURS}H"
                            isFreePack && freePacksRemaining > 0 -> "OPEN FREE ($freePacksRemaining)"
                            isFreePack -> "NO FREE LEFT"
                            tier.isGemsOnly -> "GEMS COMING SOON"
                            canBuyAgain -> "UNLOCK ($formattedCost$unitSuffix)"
                            else -> "NEED $formattedCost$unitSuffix"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DealtCardSlot3D(
    index: Int,
    total: Int,
    density: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val dealProgress = remember(index) { Animatable(0f) }
    LaunchedEffect(index) {
        delay((index * 75L).coerceAtMost(420L))
        dealProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val t = dealProgress.value
    val mid = (total - 1) / 2f
    val spread = index - mid

    Box(
        modifier = modifier.graphicsLayer {
            translationY = (1f - t) * 190f
            translationX = (1f - t) * (-spread * 28f)
            rotationX = (1f - t) * 42f
            rotationY = (1f - t) * (spread * -16f)
            rotationZ = (1f - t) * (spread * 6f)
            scaleX = 0.72f + 0.28f * t
            scaleY = 0.72f + 0.28f * t
            alpha = (t * 1.6f).coerceIn(0f, 1f)
            cameraDistance = 13f * density
        }
    ) {
        content()
    }
}

@Composable
private fun DropOddsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CryptSurface,
        title = { Text("Pack Info & Drop Rates", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Base rarity weights used by Standard Crypt Packs (including all starter and 4-hour free packs):",
                    style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                )
                Rarity.entries.forEach { rarity ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(rarity.color))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(rarity.displayName, style = MaterialTheme.typography.titleSmall.copy(color = rarity.color))
                                Text(
                                    "Burn: +${rarity.burnValue} Soul Shards",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)
                                )
                            }
                        }
                        Text(
                            AppConfig.formatRarityDropRate(rarity),
                            style = MaterialTheme.typography.labelMedium.copy(color = BoneWhite, fontWeight = FontWeight.Bold)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Pack Disclosures", style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite))
                PackTier.entries.forEach { pack ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "${pack.title} (${pack.cardCount} cards · ${pack.guaranteeText})",
                            style = MaterialTheme.typography.labelSmall.copy(color = pack.accentColor, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            pack.oddsDisclosure,
                            style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 10.sp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CLOSE", style = MaterialTheme.typography.labelLarge.copy(color = CrimsonPrimary))
            }
        }
    )
}
