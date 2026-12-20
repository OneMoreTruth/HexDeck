package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.AppConfig
import com.example.model.BottomTab
import com.example.model.Rarity
import com.example.ui.components.FitButtonText
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.Obsidian
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.ZincBorder
import kotlinx.coroutines.launch

private const val TUTORIAL_PAGE_COUNT = 6

@Composable
fun TutorialOverlay(
    onFinish: (navigateToTab: BottomTab?) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { TUTORIAL_PAGE_COUNT })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage == TUTORIAL_PAGE_COUNT - 1

    BackHandler {
        if (currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(currentPage - 1) }
        } else {
            onFinish(null)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF280B10), Color(0xFF100A0C), Obsidian),
                    radius = 1400f
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("tutorial_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header: Step label + Skip/Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.hexdeck_logo),
                        contentDescription = null,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.dp, CrimsonPrimary.copy(alpha = 0.6f), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = "GUIDE  ·  ${currentPage + 1} / $TUTORIAL_PAGE_COUNT",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = AshGray,
                            fontSize = 11.sp,
                            letterSpacing = 1.6.sp
                        )
                    )
                }

                if (!isLastPage) {
                    TextButton(
                        onClick = { onFinish(null) },
                        modifier = Modifier.testTag("tutorial_skip_button")
                    ) {
                        Text(
                            text = "SKIP",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = AshGray,
                                letterSpacing = 1.2.sp
                            )
                        )
                    }
                } else {
                    IconButton(
                        onClick = { onFinish(null) },
                        modifier = Modifier.testTag("tutorial_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close tutorial",
                            tint = AshGray
                        )
                    }
                }
            }

            // Main Pager Content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (page) {
                        0 -> TutorialWelcomePage()
                        1 -> TutorialPacksPage()
                        2 -> TutorialBinderRarityPage()
                        3 -> TutorialBattlePage()
                        4 -> TutorialTradePage()
                        else -> TutorialReadyPage(onSelectTab = { tab -> onFinish(tab) })
                    }
                }
            }

            // Bottom Pagination + Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 8.dp, bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(TUTORIAL_PAGE_COUNT) { idx ->
                        val active = idx == currentPage
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 24.dp else 8.dp,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                            label = "tutorial_dot_width"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (active) CrimsonPrimary else ZincBorder,
                            animationSpec = tween(220),
                            label = "tutorial_dot_color"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentPage > 0) {
                        OutlinedButton(
                            onClick = {
                                scope.launch { pagerState.animateScrollToPage(currentPage - 1) }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("tutorial_back_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ZincBorder)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = BoneWhite,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            FitButtonText(
                                text = "BACK",
                                style = MaterialTheme.typography.labelLarge.copy(color = BoneWhite)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isLastPage) {
                                onFinish(BottomTab.HOME)
                            } else {
                                scope.launch { pagerState.animateScrollToPage(currentPage + 1) }
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(if (currentPage > 0) 1.5f else 1f)
                            .height(50.dp)
                            .testTag(if (isLastPage) "tutorial_start_button" else "tutorial_next_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonPrimary,
                            contentColor = BoneWhite
                        )
                    ) {
                        FitButtonText(
                            text = if (isLastPage) "OPEN FREE PACKS" else "NEXT",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = BoneWhite,
                                letterSpacing = 0.9.sp
                            ),
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isLastPage) Icons.Default.CardGiftcard else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = BoneWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorialWelcomePage() {
    val infinite = rememberInfiniteTransition(label = "welcome_pulse")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "welcome_glow"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(144.dp)) {
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                CrimsonPrimary.copy(alpha = 0.48f * glowAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
            Image(
                painter = painterResource(id = R.drawable.hexdeck_logo),
                contentDescription = "HexDeck emblem",
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .border(2.dp, RarityLegendaryGold.copy(alpha = 0.78f), CircleShape),
                contentScale = ContentScale.Crop
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "WELCOME TO",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = CrimsonPrimary,
                    letterSpacing = 2.6.sp,
                    fontSize = 11.sp
                )
            )
            Text(
                text = AppConfig.APP_TITLE.uppercase(),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = CinzelFontFamily,
                    fontSize = 32.sp,
                    letterSpacing = 2.2.sp,
                    color = BoneWhite
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Collect gothic horror trading cards, battle 3-card decks, and trade rare pulls with other hunters.",
                style = MaterialTheme.typography.bodyMedium.copy(color = AshGray),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CryptSurface)
                .border(1.dp, RarityLegendaryGold.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "YOUR STARTER TREASURY",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = RarityLegendaryGold,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp
                )
            )
            TutorialFeatureRow(
                icon = Icons.Default.CardGiftcard,
                iconTint = RarityLegendaryGold,
                title = "${AppConfig.STARTING_FREE_PACKS} Free Standard Crypt Packs",
                subtitle = "Waiting in your Pack Vault right now — 5 cards each."
            )
            TutorialFeatureRow(
                icon = Icons.Default.MonetizationOn,
                iconTint = CoinGold,
                title = "${AppConfig.STARTING_COINS} Starting Coins",
                subtitle = "Spend Coins on themed packs or Trade Board bargains."
            )
            TutorialFeatureRow(
                icon = Icons.Default.Schedule,
                iconTint = SuccessEmerald,
                title = "Free Pack Every ${AppConfig.FREE_PACK_COOLDOWN_HOURS} Hours",
                subtitle = "Repeating Standard Crypt Pack with optional countdown alerts."
            )
        }
    }
}

@Composable
private fun TutorialPacksPage() {
    val infinite = rememberInfiniteTransition(label = "seam_pulse")
    val seamGlow by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "seam_alpha"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Trio of real HexDeck booster packs with glowing tear seam cue on center pack
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.pack_old_world_folio),
                contentDescription = "Old World Folio pack preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(104.dp)
                    .aspectRatio(0.67f)
                    .offset(x = (-74).dp, y = 10.dp)
                    .rotate(-11f)
                    .alpha(0.78f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, RarityLegendaryGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            )
            Image(
                painter = painterResource(id = R.drawable.pack_blood_moon),
                contentDescription = "Blood Moon Pack preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(104.dp)
                    .aspectRatio(0.67f)
                    .offset(x = 74.dp, y = 10.dp)
                    .rotate(11f)
                    .alpha(0.78f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CrimsonPrimary.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            )
            Box(
                modifier = Modifier
                    .width(136.dp)
                    .aspectRatio(0.67f)
                    .shadow(22.dp, RoundedCornerShape(14.dp), ambientColor = CrimsonPrimary, spotColor = CrimsonPrimary)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, CrimsonPrimary.copy(alpha = 0.78f), RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pack_standard_crypt),
                    contentDescription = "Standard Crypt Pack preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 20.dp)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    CrimsonPrimary.copy(alpha = seamGlow),
                                    BoneWhite.copy(alpha = seamGlow),
                                    CrimsonPrimary.copy(alpha = seamGlow),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 30.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Obsidian.copy(alpha = 0.88f))
                        .border(1.dp, CrimsonPrimary.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Swipe, contentDescription = null, tint = BoneWhite, modifier = Modifier.size(12.dp))
                        Text(
                            "SWIPE TOP SEAM",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, color = BoneWhite, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Rip Open Booster Packs",
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = CinzelFontFamily, color = BoneWhite),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Tilt the foil pack, swipe across the glowing top seam to rip it open, then tap cards to reveal your pulls.",
                style = MaterialTheme.typography.bodyMedium.copy(color = AshGray),
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CryptSurface)
                .border(1.dp, ZincBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TutorialFeatureRow(
                icon = Icons.Default.Storefront,
                iconTint = CrimsonPrimary,
                title = "7 Illustrated Packs in Marketplace",
                subtitle = "Visit the Market tab to buy Standard Crypt, Blood Moon (1+ Rare guaranteed), Found Footage, Old World Folio, Graveyard Shift, and Cursed Foil Bundle."
            )
            TutorialFeatureRow(
                icon = Icons.Default.Diamond,
                iconTint = ShardViolet,
                title = "Bone & Brass Reliquary",
                subtitle = "Unlocks with Soul Shards for boosted Ultra Rare and Legendary odds."
            )
            TutorialFeatureRow(
                icon = Icons.Default.NotificationsActive,
                iconTint = SuccessEmerald,
                title = "4-Hour Free Pack Alerts",
                subtitle = "Tap the bell icon on the timer card to get a live countdown notification when your next free pack charges."
            )
        }
    }
}

@Composable
private fun TutorialBinderRarityPage() {
    var selectedRarity by remember { mutableStateOf(Rarity.LEGENDARY) }
    val previewRes = when (selectedRarity) {
        Rarity.LEGENDARY -> R.drawable.card_count_dracula
        Rarity.ULTRA_RARE -> R.drawable.card_nosferatu
        Rarity.RARE -> R.drawable.card_plague_doctor
        Rarity.UNCOMMON -> R.drawable.card_static_girl
        Rarity.COMMON -> R.drawable.card_camp_stalker
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Fan showcase with live rarity border glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(186.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.card_static_girl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(96.dp)
                    .aspectRatio(0.71f)
                    .offset(x = (-68).dp, y = 10.dp)
                    .rotate(-12f)
                    .alpha(0.72f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Rarity.UNCOMMON.color.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            )
            Image(
                painter = painterResource(id = R.drawable.card_nosferatu),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(96.dp)
                    .aspectRatio(0.71f)
                    .offset(x = 68.dp, y = 10.dp)
                    .rotate(12f)
                    .alpha(0.72f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Rarity.ULTRA_RARE.color.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            )
            Box(
                modifier = Modifier
                    .width(122.dp)
                    .aspectRatio(0.71f)
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = selectedRarity.color,
                        spotColor = selectedRarity.color
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.5.dp, selectedRarity.color, RoundedCornerShape(12.dp))
            ) {
                Image(
                    painter = painterResource(id = previewRes),
                    contentDescription = "${selectedRarity.displayName} rarity card preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Rarity Glows & Binder",
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = CinzelFontFamily, color = BoneWhite),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Tap any rarity below to preview its glow and Soul Shard burn value.",
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray),
                textAlign = TextAlign.Center
            )
        }

        // Interactive Rarity Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Rarity.entries.forEach { rarity ->
                val active = selectedRarity == rarity
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) rarity.color.copy(alpha = 0.2f) else CryptSurface)
                        .border(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active) rarity.color else ZincBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedRarity = rarity }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("tutorial_rarity_${rarity.key}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = rarity.shortCode,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = rarity.color,
                            fontSize = 11.sp
                        )
                    )
                    Text(
                        text = "${rarity.dropRatePercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (active) BoneWhite else AshGray,
                            fontSize = 9.sp
                        )
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CryptSurface)
                .border(1.dp, selectedRarity.color.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedRarity.displayName.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = selectedRarity.color,
                        fontFamily = CinzelFontFamily
                    )
                )
                Text(
                    text = "Burn +${selectedRarity.burnValue} Shards",
                    style = MaterialTheme.typography.labelSmall.copy(color = BoneWhite, fontSize = 10.sp)
                )
            }
            Text(
                text = "Open the Binder tab to inspect stats & lore, filter Owned or Missing cards, and burn extra duplicates (individually or in bulk) into Soul Shards to buy more packs.",
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
            )
        }
    }
}

@Composable
private fun TutorialBattlePage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Dracula vs Cthulhu clash preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.card_count_dracula),
                contentDescription = "Count Dracula card",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(96.dp)
                    .aspectRatio(0.71f)
                    .rotate(-5f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, RarityLegendaryGold, RoundedCornerShape(10.dp))
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(CrimsonContainer)
                    .border(1.5.dp, CrimsonPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "VS",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = BoneWhite,
                        fontFamily = CinzelFontFamily,
                        fontSize = 14.sp
                    )
                )
            }
            Image(
                painter = painterResource(id = R.drawable.card_cthulhu),
                contentDescription = "Cthulhu card",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(96.dp)
                    .aspectRatio(0.71f)
                    .rotate(5f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, CrimsonPrimary, RoundedCornerShape(10.dp))
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "3-Card Arena Clashes",
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = CinzelFontFamily, color = BoneWhite),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Pick 3 cards (or tap Auto-Pick) to clash across 3 random stats: Power, Health, Fear, Speed, and Occult.",
                style = MaterialTheme.typography.bodyMedium.copy(color = AshGray),
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CryptSurface)
                .border(1.dp, ZincBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TutorialFeatureRow(
                icon = Icons.Default.SmartToy,
                iconTint = CoinGold,
                title = "Bots Arena (Instant)",
                subtitle = "Novice (+${AppConfig.BATTLE_NOVICE_WIN_COINS}), Hunter (+${AppConfig.BATTLE_WIN_COINS}), or Nightmare (+${AppConfig.BATTLE_NIGHTMARE_WIN_COINS} Coins on win)."
            )
            TutorialFeatureRow(
                icon = Icons.Default.Public,
                iconTint = CrimsonPrimary,
                title = "Strangers (Online PvP)",
                subtitle = "Use Quick Match or join an open lobby room. Earn +${AppConfig.BATTLE_PVP_WIN_COINS} Coins for victory."
            )
            TutorialFeatureRow(
                icon = Icons.Default.Groups,
                iconTint = SuccessEmerald,
                title = "Friends (Private Room Code)",
                subtitle = "Create a duel to generate a shareable code, or enter a friend's code to clash head-to-head."
            )
        }
    }
}

@Composable
private fun TutorialTradePage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Stylized Trade visual
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF1F122A), CryptSurface, Color(0xFF261214))
                    )
                )
                .border(1.dp, ShardViolet.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Obsidian)
                        .border(1.dp, RarityLegendaryGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Style, contentDescription = null, tint = RarityLegendaryGold, modifier = Modifier.size(30.dp))
                }
                Text("YOUR CARD", style = MaterialTheme.typography.labelSmall.copy(color = AshGray, fontSize = 9.sp))
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ShardViolet.copy(alpha = 0.2f))
                    .border(1.dp, ShardViolet, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = BoneWhite, modifier = Modifier.size(24.dp))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Obsidian)
                        .border(1.dp, CoinGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(30.dp))
                }
                Text("CARD OR COINS", style = MaterialTheme.typography.labelSmall.copy(color = AshGray, fontSize = 9.sp))
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Trade & Direct Swaps",
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = CinzelFontFamily, color = BoneWhite),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Turn duplicate pulls into the exact nightmares you need to finish your collection.",
                style = MaterialTheme.typography.bodyMedium.copy(color = AshGray),
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CryptSurface)
                .border(1.dp, ZincBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TutorialFeatureRow(
                icon = Icons.Default.Public,
                iconTint = CoinGold,
                title = "Public Marketplace",
                subtitle = "List any owned card for Coins or request a specific card in exchange."
            )
            TutorialFeatureRow(
                icon = Icons.Default.Groups,
                iconTint = ShardViolet,
                title = "Direct Friend Trades",
                subtitle = "Share your Friend Code from the Trade tab to send private offers only they can accept."
            )
            TutorialFeatureRow(
                icon = Icons.Default.AutoAwesome,
                iconTint = SuccessEmerald,
                title = "Safe Escrow Listings",
                subtitle = "Cancel your own active listing anytime and your card returns straight to your Binder."
            )
        }
    }
}

@Composable
private fun TutorialReadyPage(onSelectTab: (BottomTab) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(CrimsonContainer)
                .border(1.5.dp, RarityLegendaryGold.copy(alpha = 0.75f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Whatshot, contentDescription = null, tint = RarityLegendaryGold, modifier = Modifier.size(36.dp))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "You're Ready to Hunt",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = CinzelFontFamily,
                    color = BoneWhite
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Jump straight into any wing of HexDeck below. Tap the ? icon in the top bar anytime to replay this guide.",
                style = MaterialTheme.typography.bodyMedium.copy(color = AshGray),
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TutorialQuickJumpCard(
                icon = Icons.Default.Style,
                accent = RarityLegendaryGold,
                title = "Home Dashboard",
                subtitle = "Open your ${AppConfig.STARTING_FREE_PACKS} free Standard Crypt Packs",
                onClick = { onSelectTab(BottomTab.HOME) }
            )
            TutorialQuickJumpCard(
                icon = Icons.Default.Storefront,
                accent = CoinGold,
                title = "Marketplace",
                subtitle = "Browse all 7 booster packs & friend trades",
                onClick = { onSelectTab(BottomTab.MARKET) }
            )
            TutorialQuickJumpCard(
                icon = Icons.Default.MenuBook,
                accent = ShardViolet,
                title = "Collection Vault",
                subtitle = "Inspect art & burn duplicates for Soul Shards",
                onClick = { onSelectTab(BottomTab.COLLECTION) }
            )
            TutorialQuickJumpCard(
                icon = Icons.Default.Shield,
                accent = CrimsonPrimary,
                title = "Battles",
                subtitle = "Duel bots, strangers, or friends for Coins",
                onClick = { onSelectTab(BottomTab.BATTLES) }
            )
            TutorialQuickJumpCard(
                icon = Icons.Default.SwapHoriz,
                accent = SuccessEmerald,
                title = "Profile & Friends",
                subtitle = "Manage your friend code, 5-friend bonus & settings",
                onClick = { onSelectTab(BottomTab.PROFILE) }
            )
        }
    }
}

@Composable
private fun TutorialFeatureRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.14f))
                .border(1.dp, iconTint.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite, fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
            )
        }
    }
}

@Composable
private fun TutorialQuickJumpCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianElevated)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite, fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 11.sp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
    }
}
