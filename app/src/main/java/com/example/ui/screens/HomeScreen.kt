package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.AppConfig
import com.example.model.HorrorCard
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.formatCount
import com.example.model.formatPackCountdown
import com.example.ui.components.CardTile
import com.example.ui.components.CollectionProgress
import com.example.ui.components.EmptyCollectionState
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.HomeProgressionCard
import com.example.ui.components.LiquidGlassSearchField
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.HeroGradientEnd
import com.example.ui.theme.HeroGradientMid
import com.example.ui.theme.HeroGradientStart
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    recentPulls: List<HorrorCard>,
    dailyBonusAvailable: Boolean,
    onClaimDailyBonus: () -> Unit,
    onOpenDailyRewards: () -> Unit = {},
    isClaimingDailyReward: Boolean = false,
    onOpenPack: (PackTier, Boolean, Boolean) -> Unit,
    onInspectPack: (PackTier) -> Unit,
    onInspectCard: (HorrorCard) -> Unit,
    onNavigateCollection: () -> Unit,
    onNavigateMarket: () -> Unit,
    onNavigateBattles: () -> Unit,
    onNavigateProfile: () -> Unit = {},
    claimableChallengeCount: Int = 0,
    onOpenChallenges: () -> Unit = {},
    modifier: Modifier = Modifier,
    contentTopPadding: Dp = 14.dp,
    contentBottomPadding: Dp = 24.dp
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(player.lastTimedPackClaimAtMs) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }

    val timedRemainingMs = player.timedFreePackRemainingMs(nowMs)
    val timedPackReady = timedRemainingMs == 0L
    val ownedUniqueCount = remember(collection, catalog) {
        catalog.count { (collection[it.id] ?: 0) > 0 }
    }

    val heroPacks = remember {
        listOf(
            PackTier.BLOOD_MOON,
            PackTier.FOUND_FOOTAGE,
            PackTier.OLD_WORLD_FOLIO
        )
    }

    // Popular / signature cards prioritize cards with bundled artwork & higher rarity
    val popularCards = remember(catalog) {
        catalog
            .sortedWith(
                compareByDescending<HorrorCard> { it.artResId != null }
                    .thenByDescending { it.rarity.rank }
                    .thenByDescending { it.totalPower }
            )
            .take(10)
    }

    // Live search across the real HexDeck card catalog
    val searchResults = remember(searchQuery, catalog) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            emptyList()
        } else {
            catalog.filter { card ->
                card.name.lowercase().contains(q) ||
                    card.lore.lowercase().contains(q) ||
                    card.category.displayName.lowercase().contains(q) ||
                    card.rarity.displayName.lowercase().contains(q)
            }.take(16)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = contentBottomPadding),
        verticalArrangement = Arrangement.spacedBy(HexDeckTokens.SectionSpacing)
    ) {
        // 1. Full-bleed Gothic Hero Banner with subtle blood drips, pack carousel, page dots, and overlapping Liquid Glass search bar
        item {
            HomeHeroBannerWithSearch(
                heroPacks = heroPacks,
                playerCoins = player.coins,
                contentTopPadding = contentTopPadding,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onInspectPack = onInspectPack,
                onOpenPack = { tier -> onOpenPack(tier, false, false) }
            )
        }

        // Live Search Results (only shown when the user enters a query)
        if (searchQuery.isNotBlank()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = "Archive Search",
                        subtitle = "${searchResults.size} matching card${if (searchResults.size == 1) "" else "s"}",
                        actionLabel = "Vault",
                        onAction = onNavigateCollection,
                        modifier = Modifier.padding(horizontal = HexDeckTokens.ScreenHorizontalPadding)
                    )
                    if (searchResults.isEmpty()) {
                        EmptyCollectionState(
                            title = "No matching cards",
                            subtitle = "Try searching by monster name, folklore origin, or rarity.",
                            icon = Icons.Default.SearchOff,
                            modifier = Modifier.padding(horizontal = HexDeckTokens.ScreenHorizontalPadding)
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = HexDeckTokens.ScreenHorizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(searchResults, key = { "search_${it.id}" }) { card ->
                                val ownedQty = collection[card.id] ?: 0
                                CardTile(
                                    card = card,
                                    cardIndex = card.cardNumber.takeIf { it > 0 },
                                    isOwned = ownedQty > 0,
                                    ownedCount = ownedQty,
                                    onClick = { onInspectCard(card) },
                                    actionLabel = if (ownedQty > 0) "Inspect" else "View Card",
                                    onActionClick = { onInspectCard(card) },
                                    modifier = Modifier.width(172.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Popular Section (Reference horizontal card carousel with deep gothic mats + action button)
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = HexDeckTokens.ScreenHorizontalPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = BrightCrimson,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    SectionHeader(
                        title = "Popular",
                        actionLabel = "See more",
                        onAction = onNavigateCollection,
                        modifier = Modifier.weight(1f)
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = HexDeckTokens.ScreenHorizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(popularCards, key = { "pop_${it.id}" }) { card ->
                        val ownedQty = collection[card.id] ?: 0
                        CardTile(
                            card = card,
                            cardIndex = card.cardNumber.takeIf { it > 0 },
                            isOwned = ownedQty > 0,
                            ownedCount = ownedQty,
                            onClick = { onInspectCard(card) },
                            actionLabel = if (ownedQty > 0) "Inspect" else "View Card",
                            onActionClick = { onInspectCard(card) },
                            modifier = Modifier.width(172.dp)
                        )
                    }
                }
            }
        }

        // 3. Vault Progress & Daily Rituals (16dp panels with thin antique borders & tarnished gold rewards)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HexDeckTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Crypt Rituals",
                    subtitle = "Welcome back, ${player.username.ifBlank { "Collector" }}",
                    actionLabel = "Market",
                    onAction = onNavigateMarket
                )

                // Account Progression Strip (Rank, Level, XP bar, Next Level Reward, Ready Challenges)
                HomeProgressionCard(
                    snapshot = player.progression,
                    claimableChallenges = claimableChallengeCount,
                    onOpenChallenges = onOpenChallenges,
                    onOpenProfile = onNavigateProfile
                )

                // Compact Vault Completion Panel
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(HexDeckTokens.PanelCorner))
                        .background(HexSurface)
                        .border(1.dp, AntiqueBorder.copy(alpha = 0.65f), RoundedCornerShape(HexDeckTokens.PanelCorner))
                        .clickable(onClick = onNavigateCollection)
                        .padding(14.dp)
                        .testTag("home_collection_progress_card")
                ) {
                    CollectionProgress(
                        ownedUnique = ownedUniqueCount,
                        totalCatalog = catalog.size
                    )
                }

                // 7-Day Daily Login Streak Card (tap card to open full 7-day calendar)
                com.example.ui.components.DailyLoginHomeCard(
                    streakState = player.dailyLoginState(nowMs),
                    isClaiming = isClaimingDailyReward,
                    onOpenCalendar = onOpenDailyRewards,
                    onClaimNow = onClaimDailyBonus
                )

                // Starter / 4-Hour Free Pack Panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(HexDeckTokens.PanelCorner))
                        .background(HexSurface)
                        .border(
                            1.dp,
                            if (timedPackReady || player.freePacks > 0) BrightCrimson.copy(alpha = 0.50f) else HexBorder,
                            RoundedCornerShape(HexDeckTokens.PanelCorner)
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                            .background(HexBackground)
                            .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.TileCorner)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (timedPackReady || player.freePacks > 0) Icons.Default.MonetizationOn else Icons.Default.Schedule,
                            contentDescription = null,
                            tint = if (timedPackReady || player.freePacks > 0) TarnishedGold else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (player.freePacks > 0) "Starter Crypt Pack" else "4-Hour Free Pack",
                            style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                        )
                        Text(
                            text = when {
                                player.freePacks > 0 -> "${player.freePacks} starter pack${if (player.freePacks == 1) "" else "s"} ready to rip"
                                timedPackReady -> "Ready to open · Standard Crypt (5 cards)"
                                else -> "Next pack in ${formatPackCountdown(timedRemainingMs)}"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (timedPackReady || player.freePacks > 0) SuccessEmerald else TextSecondary
                            )
                        )
                    }
                    if (player.freePacks > 0 || timedPackReady) {
                        PrimaryActionButton(
                            text = "OPEN",
                            onClick = {
                                if (player.freePacks > 0) onOpenPack(PackTier.STANDARD, true, false)
                                else onOpenPack(PackTier.STANDARD, false, true)
                            },
                            containerColor = BloodRed,
                            modifier = Modifier.testTag("home_open_free_pack")
                        )
                    } else {
                        StatusPill(label = "Cooling", color = TextMuted)
                    }
                }
            }
        }

        // 4. Recently Collected Horizontal Rail
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Recently Collected",
                    subtitle = if (recentPulls.isEmpty()) "Open a pack to reveal new pulls here" else "${recentPulls.size} recent discoveries",
                    actionLabel = "See more",
                    onAction = onNavigateCollection,
                    modifier = Modifier.padding(horizontal = HexDeckTokens.ScreenHorizontalPadding)
                )
                if (recentPulls.isEmpty()) {
                    EmptyCollectionState(
                        title = "No recent pulls yet",
                        subtitle = "Rip a free or marketplace booster pack to populate your latest finds.",
                        icon = Icons.Default.Style,
                        actionLabel = "BROWSE PACKS",
                        onAction = onNavigateMarket,
                        modifier = Modifier.padding(horizontal = HexDeckTokens.ScreenHorizontalPadding)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = HexDeckTokens.ScreenHorizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recentPulls, key = { "recent_${it.id}" }) { card ->
                            CardTile(
                                card = card,
                                cardIndex = card.cardNumber.takeIf { it > 0 },
                                isOwned = true,
                                ownedCount = collection[card.id] ?: 1,
                                isNew = (collection[card.id] ?: 0) == 1,
                                onClick = { onInspectCard(card) },
                                actionLabel = "Inspect",
                                onActionClick = { onInspectCard(card) },
                                modifier = Modifier.width(166.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Quick Access 2×2 Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HexDeckTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Quick Access")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessTile(
                            title = "My Vault",
                            subtitle = "$ownedUniqueCount cards owned",
                            icon = Icons.Default.CollectionsBookmark,
                            accent = TarnishedGold,
                            onClick = onNavigateCollection,
                            modifier = Modifier.weight(1f).testTag("home_quick_collection")
                        )
                        QuickAccessTile(
                            title = "Open Packs",
                            subtitle = if (player.freePacks > 0) "${player.freePacks} starter ready" else if (timedPackReady) "Free pack ready" else "Browse packs",
                            icon = Icons.Default.Style,
                            accent = BrightCrimson,
                            onClick = {
                                when {
                                    player.freePacks > 0 -> onOpenPack(PackTier.STANDARD, true, false)
                                    timedPackReady -> onOpenPack(PackTier.STANDARD, false, true)
                                    else -> onNavigateMarket()
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("home_quick_packs")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessTile(
                            title = "Arena Duels",
                            subtitle = "${player.wins}W · ${player.losses}L",
                            icon = Icons.Default.Shield,
                            accent = Rarity.RARE.color,
                            onClick = onNavigateBattles,
                            modifier = Modifier.weight(1f).testTag("home_quick_battles")
                        )
                        QuickAccessTile(
                            title = "Marketplace",
                            subtitle = "${PackTier.entries.size} packs & trades",
                            icon = Icons.Default.Storefront,
                            accent = TarnishedGold,
                            onClick = onNavigateMarket,
                            modifier = Modifier.weight(1f).testTag("home_quick_market")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-bleed gothic bloody Hero Banner with:
 * - #050304 -> #4A050C -> #8E0E18 gradient + subtle vignette + restrained top-edge blood drips (hero banner only)
 * - HorizontalPager of featured HexDeck packs + page dots
 * - Overlapping LiquidGlassSearchField rendered strictly as a sibling of the `layerBackdrop(heroBackdrop)` layer
 */
@Composable
private fun HomeHeroBannerWithSearch(
    heroPacks: List<PackTier>,
    playerCoins: Int,
    contentTopPadding: Dp,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onInspectPack: (PackTier) -> Unit,
    onOpenPack: (PackTier) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { heroPacks.size })
    val heroBackdrop = rememberLayerBackdrop()
    val bannerBottomRadius = HexDeckTokens.PanelCorner

    Box(modifier = Modifier.fillMaxWidth()) {
        // Backdrop source layer: hero banner + dark overlap skirt sampled by the sibling Liquid Glass search bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .layerBackdrop(heroBackdrop)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = bannerBottomRadius, bottomEnd = bannerBottomRadius))
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to HeroGradientStart,
                                0.52f to HeroGradientMid,
                                1.0f to HeroGradientEnd
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, BrightCrimson.copy(alpha = 0.35f))
                        ),
                        shape = RoundedCornerShape(bottomStart = bannerBottomRadius, bottomEnd = bannerBottomRadius)
                    )
            ) {
                // Atmospheric vignette, faint gothic diagonal slash framing, and a few subtle blood drips (hero banner only)
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle diagonal crimson framing lines mirroring the reference hero banner's edge energy
                    val slashStroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                    val leftSlash = Path().apply {
                        moveTo(0f, h * 0.24f)
                        lineTo(w * 0.13f, h * 0.44f)
                        lineTo(w * 0.06f, h * 0.48f)
                        lineTo(w * 0.18f, h * 0.72f)
                        lineTo(0f, h * 0.60f)
                        close()
                    }
                    drawPath(leftSlash, color = HeroGradientEnd.copy(alpha = 0.38f))
                    drawPath(leftSlash, color = BrightCrimson.copy(alpha = 0.42f), style = slashStroke)

                    val rightSlash = Path().apply {
                        moveTo(w, h * 0.18f)
                        lineTo(w * 0.87f, h * 0.38f)
                        lineTo(w * 0.94f, h * 0.42f)
                        lineTo(w * 0.82f, h * 0.66f)
                        lineTo(w, h * 0.54f)
                        close()
                    }
                    drawPath(rightSlash, color = HeroGradientEnd.copy(alpha = 0.38f))
                    drawPath(rightSlash, color = BrightCrimson.copy(alpha = 0.42f), style = slashStroke)

                    // Subtle dark radial vignette around corners
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF050304).copy(alpha = 0.56f)
                            ),
                            center = Offset(w * 0.5f, h * 0.48f),
                            radius = maxOf(w, h) * 0.78f
                        )
                    )

                    // A few restrained, organic blood drips hanging from the top edge of the hero banner ONLY
                    val dripBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF6A0810),
                            BloodRed,
                            BrightCrimson.copy(alpha = 0.88f)
                        )
                    )
                    val drips = listOf(
                        Triple(0.11f, 0.14f, 6.5.dp.toPx()),
                        Triple(0.16f, 0.08f, 4.5.dp.toPx()),
                        Triple(0.79f, 0.11f, 5.5.dp.toPx()),
                        Triple(0.86f, 0.19f, 7.5.dp.toPx()),
                        Triple(0.91f, 0.10f, 4.dp.toPx())
                    )
                    drips.forEach { (xFrac, lenFrac, halfWidth) ->
                        val cx = w * xFrac
                        val dripH = (h * lenFrac).coerceIn(22.dp.toPx(), 64.dp.toPx())
                        val dripPath = Path().apply {
                            moveTo(cx - halfWidth * 1.45f, 0f)
                            cubicTo(
                                cx - halfWidth * 0.9f, dripH * 0.25f,
                                cx - halfWidth * 0.55f, dripH * 0.72f,
                                cx - halfWidth * 0.72f, dripH - halfWidth * 0.85f
                            )
                            cubicTo(
                                cx - halfWidth * 0.82f, dripH + halfWidth * 0.2f,
                                cx + halfWidth * 0.82f, dripH + halfWidth * 0.2f,
                                cx + halfWidth * 0.72f, dripH - halfWidth * 0.85f
                            )
                            cubicTo(
                                cx + halfWidth * 0.55f, dripH * 0.72f,
                                cx + halfWidth * 0.9f, dripH * 0.25f,
                                cx + halfWidth * 1.45f, 0f
                            )
                            close()
                        }
                        drawPath(path = dripPath, brush = dripBrush)
                        // Subtle wet highlight dot near the bottom bulb
                        drawCircle(
                            color = Color(0xFFFF8A94).copy(alpha = 0.28f),
                            radius = halfWidth * 0.22f,
                            center = Offset(cx - halfWidth * 0.22f, dripH - halfWidth * 0.75f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = contentTopPadding + 10.dp, bottom = 42.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_hero_pager")
                    ) { page ->
                        val tier = heroPacks[page]
                        val canAfford = playerCoins >= tier.cost
                        HeroPackSlide(
                            tier = tier,
                            canAfford = canAfford,
                            onInspect = { onInspectPack(tier) },
                            onPrimaryAction = {
                                if (canAfford) onOpenPack(tier) else onInspectPack(tier)
                            }
                        )
                    }

                    // Page indicator dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("home_hero_page_dots")
                    ) {
                        repeat(heroPacks.size) { idx ->
                            val isSelected = pagerState.currentPage == idx
                            val dotWidth by animateDpAsState(
                                targetValue = if (isSelected) 18.dp else 7.dp,
                                animationSpec = tween(200),
                                label = "hero_dot_w_$idx"
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (isSelected) TextPrimary else TextSecondary.copy(alpha = 0.45f),
                                animationSpec = tween(200),
                                label = "hero_dot_c_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .width(dotWidth)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }
            }

            // Bottom skirt under the overlapping search bar so the glass refracts both hero red and #0B0809 background
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .background(HexBackground)
            )
        }

        // Sibling Liquid Glass Search Bar overlapping the bottom edge of the Hero Banner
        LiquidGlassSearchField(
            backdrop = heroBackdrop,
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            placeholder = "Search cards, lore, rarities...",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = HexDeckTokens.ScreenHorizontalPadding)
                .testTag("home_search_field")
        )
    }
}

@Composable
private fun HeroPackSlide(
    tier: PackTier,
    canAfford: Boolean,
    onInspect: () -> Unit,
    onPrimaryAction: () -> Unit
) {
    val eyebrow = when (tier) {
        PackTier.BLOOD_MOON -> "HEXDECK — FEATURED DROP"
        PackTier.FOUND_FOOTAGE -> "HEXDECK — CURSED ARCHIVE"
        PackTier.OLD_WORLD_FOLIO -> "HEXDECK — FOLKLORE FOLIO"
        else -> "HEXDECK — BOOSTER DROP"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .padding(horizontal = 24.dp)
            .testTag("home_featured_pack_${tier.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = eyebrow,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TarnishedGold,
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        Text(
            text = tier.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = PirataOneFontFamily,
                color = TextPrimary,
                fontSize = 32.sp,
                letterSpacing = 0.6.sp
            )
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Pack artwork + quick info & CTA pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val packArt = tier.artResId ?: R.drawable.hexdeck_logo
            Box(
                modifier = Modifier
                    .size(width = 86.dp, height = 114.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                        ambientColor = Color.Black.copy(alpha = 0.8f),
                        spotColor = BrightCrimson.copy(alpha = 0.55f)
                    )
                    .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                    .background(HexBackground)
                    .border(
                        1.dp,
                        Brush.verticalGradient(listOf(TarnishedGold.copy(alpha = 0.78f), BrightCrimson.copy(alpha = 0.55f))),
                        RoundedCornerShape(HexDeckTokens.TileCorner)
                    )
            ) {
                Image(
                    painter = painterResource(id = packArt),
                    contentDescription = tier.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(HexDeckTokens.ButtonCorner))
                        .background(HexBackground.copy(alpha = 0.58f))
                        .border(0.8.dp, TarnishedGold.copy(alpha = 0.55f), RoundedCornerShape(HexDeckTokens.ButtonCorner))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${tier.cardCount} CARDS · ${tier.guaranteeText.uppercase()}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TarnishedGold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.6.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Text(
                    text = tier.tagline,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextPrimary.copy(alpha = 0.88f),
                        lineHeight = 16.sp
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrimaryActionButton(
                        text = if (canAfford) "OPEN · ${formatCount(tier.cost)}" else "VIEW · ${formatCount(tier.cost)}",
                        onClick = onPrimaryAction,
                        containerColor = if (canAfford) BloodRed else HexSurfaceHigh,
                        contentColor = TextPrimary,
                        height = 48.dp,
                        modifier = Modifier.testTag("home_featured_pack")
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(HexDeckTokens.TileCorner)
    Column(
        modifier = modifier
            .clip(shape)
            .background(HexSurface)
            .border(1.dp, AntiqueBorder.copy(alpha = 0.55f), shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.14f))
                .border(0.8.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(19.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
            )
            Text(
                text = subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            )
        }
    }
}
