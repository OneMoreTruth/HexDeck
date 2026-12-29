package com.example.ui.screens

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HorrorCard
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.formatCount
import com.example.model.formatPackCountdown
import com.example.ui.components.FastDrawableImage
import com.example.ui.components.GlassCardTile
import com.example.ui.components.GlassGroupedList
import com.example.ui.components.GlassHeader
import com.example.ui.components.GlassListRow
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.GlassSectionHeading
import com.example.ui.components.LocalGlassTint
import com.example.ui.components.LocalHazeState
import com.example.ui.components.ProgressRingsPanel
import com.example.ui.components.glass
import com.example.ui.theme.Accent
import com.example.ui.theme.RingCollectionColor
import com.example.ui.theme.TextSecondary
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
    contentBottomPadding: Dp = 120.dp
) {
    val haze = LocalHazeState.current
    val tint = LocalGlassTint.current

    val ownedUniqueCount = remember(collection, catalog) {
        catalog.count { (collection[it.id] ?: 0) > 0 }
    }
    val duplicateStats = remember(collection, catalog) {
        var extraCopies = 0
        var totalShards = 0
        catalog.forEach { card ->
            val qty = collection[card.id] ?: 0
            if (qty > 1) {
                val extras = qty - 1
                extraCopies += extras
                totalShards += extras * card.rarity.burnValue
            }
        }
        extraCopies to totalShards
    }

    val carouselPacks = remember {
        listOf(
            PackTier.BLOOD_MOON,
            PackTier.CURSED_FOIL_BUNDLE,
            PackTier.GRAVEYARD_SHIFT,
            PackTier.STANDARD,
            PackTier.BONE_BRASS_RELIQUARY,
            PackTier.FOUND_FOOTAGE,
            PackTier.OLD_WORLD_FOLIO
        )
    }

    val popularCards = remember(catalog) {
        catalog
            .sortedWith(
                compareByDescending<HorrorCard> { it.artResId != null }
                    .thenByDescending { it.rarity.rank }
                    .thenByDescending { it.totalPower }
            )
            .take(9)
    }
    val popularRows = remember(popularCards) { popularCards.chunked(3) }

    val dailyState = remember(player.dailyLoginDayKey, player.dailyLoginStreak) {
        player.dailyLoginState()
    }
    val nextLevelReward = player.progression.nextLevelReward

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(
            top = contentTopPadding,
            bottom = contentBottomPadding
        )
    ) {
        // Header: "Today" + Coins/Shards capsule + Round Avatar
        item(key = "home_header") {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                GlassHeader(
                    title = "Today",
                    coins = player.coins,
                    shards = player.shards,
                    username = player.username,
                    profileBadgeCount = claimableChallengeCount,
                    onCurrencyClick = onNavigateMarket,
                    onProfileClick = onNavigateProfile
                )
            }
        }

        // Snapping horizontal pack carousel (pages 82% wide, max 340dp, art 290dp high, white "View pack")
        item(key = "home_pack_carousel") {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                val pageWidth = (maxWidth * 0.82f).coerceAtMost(340.dp)
                val rowState = rememberLazyListState()
                val flingBehavior = rememberSnapFlingBehavior(lazyListState = rowState)

                LazyRow(
                    state = rowState,
                    flingBehavior = flingBehavior,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_pack_carousel")
                ) {
                    items(
                        items = carouselPacks,
                        key = { it.id },
                        contentType = { "pack_slide" }
                    ) { tier ->
                        Column(
                            modifier = Modifier
                                .width(pageWidth)
                                .glass(haze = haze, shape = RoundedCornerShape(28.dp), tint = tint)
                                .padding(18.dp)
                                .testTag("home_carousel_pack_${tier.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            FastDrawableImage(
                                resId = tier.artResId ?: R.drawable.pack_standard_crypt,
                                contentDescription = tier.title,
                                maxWidthPx = 560,
                                preferRgb565 = false,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(290.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = tier.shortTitle(),
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${tier.cardCount} cards, ${tier.guaranteeText.lowercase()}",
                                color = TextSecondary,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            GlassPrimaryButton(
                                text = "View pack",
                                onClick = { onInspectPack(tier) },
                                modifier = Modifier.testTag("home_view_pack_${tier.id}")
                            )
                        }
                    }
                }
            }
        }

        // Three Progress Rings: Level, Collection, Win Rate
        item(key = "home_progress_rings") {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                ProgressRingsPanel(
                    player = player,
                    ownedUniqueCount = ownedUniqueCount,
                    totalCatalogCount = catalog.size,
                    haze = haze,
                    tint = tint
                )
            }
        }

        // "For you" grouped glass list
        item(key = "home_for_you") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                GlassSectionHeading(title = "For you")
                GlassGroupedList(haze = haze, tint = tint) {
                    val dayReward = dailyState.activeRewardDay
                    val dailyTrailing = when {
                        isClaimingDailyReward -> "Claiming..."
                        dailyBonusAvailable -> "Claim Day ${dayReward.day}"
                        else -> "Day ${dailyState.claimedDaysInCycle}/7 claimed"
                    }
                    GlassListRow(
                        title = "7-Day Login Reward",
                        subtitle = if (dailyBonusAvailable) dayReward.summaryLine() else "Streak active • Come back tomorrow",
                        trailingText = dailyTrailing,
                        accentTextColor = if (dailyBonusAvailable) RingCollectionColor else TextSecondary,
                        showDividerAbove = false,
                        onClick = onOpenDailyRewards,
                        modifier = Modifier.testTag("home_for_you_daily_reward")
                    )

                    FreePackForYouRow(
                        player = player,
                        onOpenPack = onOpenPack,
                        onNavigateMarket = onNavigateMarket
                    )

                    val levelRewardSummary = buildString {
                        append("${formatCount(nextLevelReward.coins)} coins")
                        if (nextLevelReward.cryptPacks > 0) {
                            append(" & ${nextLevelReward.cryptPacks} pack")
                            if (nextLevelReward.cryptPacks > 1) append("s")
                        }
                    }
                    GlassListRow(
                        title = "Level ${nextLevelReward.targetLevel} reward",
                        trailingText = levelRewardSummary,
                        showDividerAbove = true,
                        onClick = onNavigateBattles,
                        modifier = Modifier.testTag("home_for_you_level_reward")
                    )

                    GlassListRow(
                        title = "Collector challenges",
                        trailingText = if (claimableChallengeCount > 0) "Claim XP" else "View all",
                        badgeCount = claimableChallengeCount,
                        accentTextColor = if (claimableChallengeCount > 0) RingCollectionColor else TextSecondary,
                        showDividerAbove = true,
                        onClick = onOpenChallenges,
                        modifier = Modifier.testTag("home_for_you_challenges")
                    )

                    if (duplicateStats.first > 0) {
                        GlassListRow(
                            title = "Burn ${duplicateStats.first} duplicate${if (duplicateStats.first > 1) "s" else ""}",
                            trailingText = "${formatCount(duplicateStats.second)} shards",
                            showDividerAbove = true,
                            onClick = onNavigateCollection,
                            modifier = Modifier.testTag("home_for_you_burn_duplicates")
                        )
                    }
                }
            }
        }

        // Recent Pulls strip (when player recently opened packs)
        if (recentPulls.isNotEmpty()) {
            item(key = "home_recent_pulls") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    GlassSectionHeading(title = "Recent pulls")
                    val rows = remember(recentPulls) { recentPulls.take(6).chunked(3) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowCards ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowCards.forEach { card ->
                                    val qty = collection[card.id] ?: 0
                                    GlassCardTile(
                                        card = card,
                                        isOwned = qty > 0,
                                        ownedCount = qty,
                                        isNew = qty == 1,
                                        onClick = { onInspectCard(card) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(3 - rowCards.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // "Popular" 3-column grid
        item(key = "home_popular_heading") {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                GlassSectionHeading(title = "Popular")
            }
        }

        items(
            items = popularRows,
            key = { row -> "popular_row_${row.first().id}" },
            contentType = { "popular_row" }
        ) { rowCards ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowCards.forEach { card ->
                    val qty = collection[card.id] ?: 0
                    GlassCardTile(
                        card = card,
                        isOwned = qty > 0,
                        ownedCount = qty,
                        onClick = { onInspectCard(card) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowCards.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Isolated countdown row so the 1-second timer only recomposes this single row
 * (and only runs while a countdown is actually active), never the entire HomeScreen.
 */
@Composable
private fun FreePackForYouRow(
    player: PlayerProfile,
    onOpenPack: (PackTier, Boolean, Boolean) -> Unit,
    onNavigateMarket: () -> Unit
) {
    var nowMs by remember(player.lastTimedPackClaimAtMs) {
        mutableLongStateOf(System.currentTimeMillis())
    }
    val initialRemaining = player.timedFreePackRemainingMs(nowMs)
    LaunchedEffect(player.lastTimedPackClaimAtMs, player.freePacks) {
        if (player.freePacks > 0) return@LaunchedEffect
        while (player.timedFreePackRemainingMs(System.currentTimeMillis()) > 0L) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
        nowMs = System.currentTimeMillis()
    }

    val timedRemainingMs = initialRemaining
    val timedPackReady = timedRemainingMs == 0L
    val freePackTitle = when {
        player.freePacks > 0 -> "Starter Crypt Pack"
        timedPackReady -> "Free 4-Hour Crypt Pack"
        else -> "Next Free Crypt Pack"
    }
    val freePackTrailing = when {
        player.freePacks > 0 -> "${player.freePacks} ready"
        timedPackReady -> "Open now"
        else -> formatPackCountdown(timedRemainingMs)
    }
    GlassListRow(
        title = freePackTitle,
        trailingText = freePackTrailing,
        accentTextColor = if (player.freePacks > 0 || timedPackReady) Accent else TextSecondary,
        showDividerAbove = true,
        onClick = {
            when {
                player.freePacks > 0 -> onOpenPack(PackTier.STANDARD, true, false)
                timedPackReady -> onOpenPack(PackTier.STANDARD, false, true)
                else -> onNavigateMarket()
            }
        },
        modifier = Modifier.testTag("home_for_you_free_pack")
    )
}
