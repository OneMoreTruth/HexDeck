package com.example.ui

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AccountProgression
import com.example.model.BottomTab
import com.example.model.HorrorCard
import com.example.model.MarketSubTab
import com.example.model.PackTier
import com.example.notifications.FreePackNotificationHelper
import com.example.ui.components.BackdropResource
import com.example.ui.components.CardDetailView
import com.example.ui.components.ChallengesBottomSheet
import com.example.ui.components.GemsComingSoonDialog
import com.example.ui.components.GlassPreferences
import com.example.ui.components.GlassTabBar
import com.example.ui.components.LevelUpCelebrationSheet
import com.example.ui.components.LiquidGlassSheetHost
import com.example.ui.components.LiquidGlassSheetHostState
import com.example.ui.components.LocalBackdropOverride
import com.example.ui.components.LocalGlassTint
import com.example.ui.components.LocalGlassTintSetter
import com.example.ui.components.LocalHazeState
import com.example.ui.components.LocalLiquidGlassSheetHost
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.PackDetailScreen
import com.example.ui.components.PackDropRatesDialog
import com.example.ui.components.PreloadScreenBackdrops
import com.example.ui.components.Tab
import com.example.ui.components.glass
import com.example.ui.components.rememberReduceMotion
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.BinderScreen
import com.example.ui.screens.FriendBinderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.PackScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.TutorialOverlay
import com.example.ui.theme.Accent
import com.example.ui.theme.GlassCanvas
import com.example.ui.theme.GlassFallback
import com.example.ui.theme.RingCollectionColor
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

private enum class ActiveLiquidDestination {
    HOME,
    VAULT,
    MARKET,
    BATTLE,
    SEARCH,
    PROFILE
}

@Composable
fun CryptDeckApp(
    viewModel: CryptDeckViewModel,
    onSignOut: () -> Unit
) {
    val player by viewModel.player.collectAsStateWithLifecycle()
    val catalog by viewModel.catalog.collectAsStateWithLifecycle()
    val collection by viewModel.collection.collectAsStateWithLifecycle()
    val wishlist by viewModel.wishlist.collectAsStateWithLifecycle()
    val recentPullCardIds by viewModel.recentPullCardIds.collectAsStateWithLifecycle()
    val trades by viewModel.trades.collectAsStateWithLifecycle()
    val friendGifts by viewModel.friendGifts.collectAsStateWithLifecycle()
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    val friendRequests by viewModel.friendRequests.collectAsStateWithLifecycle()
    val tradeHistory by viewModel.tradeHistory.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val marketSubTab by viewModel.marketSubTab.collectAsStateWithLifecycle()
    val tradeDraft by viewModel.tradeDraft.collectAsStateWithLifecycle()
    val giftDraft by viewModel.giftDraft.collectAsStateWithLifecycle()
    val tradeTargetBinder by viewModel.tradeTargetBinder.collectAsStateWithLifecycle()
    val inspectedFriendBinder by viewModel.inspectedFriendBinder.collectAsStateWithLifecycle()
    val packStage by viewModel.packStage.collectAsStateWithLifecycle()
    val selectedPackTier by viewModel.selectedPackTier.collectAsStateWithLifecycle()
    val ownershipFilter by viewModel.ownershipFilter.collectAsStateWithLifecycle()
    val rarityFilter by viewModel.rarityFilter.collectAsStateWithLifecycle()
    val selectedDeck by viewModel.selectedDeck.collectAsStateWithLifecycle()
    val battleMode by viewModel.battleMode.collectAsStateWithLifecycle()
    val botDifficulty by viewModel.botDifficulty.collectAsStateWithLifecycle()
    val waitingMatches by viewModel.waitingMatches.collectAsStateWithLifecycle()
    val battleStage by viewModel.battleStage.collectAsStateWithLifecycle()
    val levelUpEvent by viewModel.levelUpEvent.collectAsStateWithLifecycle()

    val incomingTrades = remember(trades) {
        trades.filter { !it.isMine && it.status == "ACTIVE" }
    }
    val incomingGifts = remember(friendGifts) {
        friendGifts.filter { !it.isMine && it.status == "PENDING" }
    }
    val pendingTradeAndGiftAlerts = incomingTrades.size + incomingGifts.size
    val alertFingerprint = remember(incomingTrades, incomingGifts) {
        (incomingTrades.map { "t:${it.id}" } + incomingGifts.map { "g:${it.id}" }).sorted().joinToString(",")
    }
    var dismissedAlertFingerprint by remember(player.userId) { mutableStateOf("") }

    val recentPulls = remember(recentPullCardIds, catalog) {
        recentPullCardIds.mapNotNull { id -> catalog.firstOrNull { it.id == id } }
    }
    val ownedUniqueCount = remember(collection, catalog) {
        catalog.count { (collection[it.id] ?: 0) > 0 }
    }
    val activeFriendsCount = remember(friends) {
        friends.count { it.status == "ACTIVE" }
    }
    val progressionChallenges = remember(player, ownedUniqueCount, activeFriendsCount) {
        AccountProgression.evaluateChallenges(
            player = player,
            ownedUniqueCards = ownedUniqueCount,
            activeFriendsCount = activeFriendsCount
        )
    }
    val claimableChallengeCount = remember(progressionChallenges) {
        progressionChallenges.count { it.isClaimable }
    }
    val profileBadgeCount = friendRequests.size + claimableChallengeCount

    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("hexdeck_prefs", Context.MODE_PRIVATE)
    }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val reduceMotion = rememberReduceMotion()
    val hazeState = remember { HazeState() }
    var glassTint by remember(context) { mutableFloatStateOf(GlassPreferences.loadTint(context)) }
    val updateGlassTint: (Float) -> Unit = remember(context) {
        { value ->
            val clamped = value.coerceIn(GlassPreferences.MIN_TINT, GlassPreferences.MAX_TINT)
            glassTint = clamped
            GlassPreferences.saveTint(context, clamped)
        }
    }

    var isSearchActive by remember { mutableStateOf(false) }
    var backdropOverrideResId by remember { mutableStateOf<Int?>(null) }

    // Whenever ViewModel switches tabs (e.g. from trade/challenge actions), leave Search mode
    LaunchedEffect(currentTab) {
        isSearchActive = false
    }

    var showTutorial by remember { mutableStateOf(false) }
    var checkedTutorialForUser by remember { mutableStateOf<String?>(null) }
    var inspectedCard by remember { mutableStateOf<HorrorCard?>(null) }
    var inspectedPack by remember { mutableStateOf<PackTier?>(null) }
    var dropRatesPack by remember { mutableStateOf<PackTier?>(null) }
    var showGemsComingSoon by remember { mutableStateOf(false) }
    var showHomeChallengesSheet by remember { mutableStateOf(false) }
    var showDailyRewardsDialog by remember { mutableStateOf(false) }
    var lastClaimedDailyOutcome by remember { mutableStateOf<com.example.service.DailyBonusOutcome?>(null) }

    val isClaimingDailyReward by viewModel.isClaimingDailyReward.collectAsStateWithLifecycle()
    val dailyLoginState = remember(player.dailyLoginDayKey, player.dailyLoginStreak) {
        player.dailyLoginState()
    }
    val dailyBonusAvailable = player.userId.isNotBlank() && dailyLoginState.canClaimToday

    // Warm the 6 primary pre-blurred backdrops off the main thread once so tab switches are instant
    PreloadScreenBackdrops(
        remember {
            listOf(
                R.drawable.pack_blood_moon,
                R.drawable.card_count_dracula,
                R.drawable.pack_cursed_foil_bundle,
                R.drawable.card_cthulhu,
                R.drawable.pack_graveyard_shift,
                R.drawable.pack_standard_crypt
            )
        }
    )

    LaunchedEffect(player.userId) {
        val uid = player.userId
        if (uid.isNotBlank() && checkedTutorialForUser != uid) {
            checkedTutorialForUser = uid
            val key = "tutorial_completed_$uid"
            if (!prefs.getBoolean(key, false)) {
                showTutorial = true
            }
        }
    }

    // Auto-open the 7-Day Login Reward Calendar once per UTC day when a reward is ready
    LaunchedEffect(player.userId, dailyBonusAvailable, showTutorial, packStage) {
        val uid = player.userId
        if (uid.isNotBlank() && dailyBonusAvailable && !showTutorial && packStage is PackStage.Idle) {
            val popupKey = "daily_login_popup_${uid}"
            val todayUtc = dailyLoginState.todayUtcKey
            if (prefs.getString(popupKey, null) != todayUtc) {
                prefs.edit().putString(popupKey, todayUtc).apply()
                lastClaimedDailyOutcome = null
                showDailyRewardsDialog = true
            }
        }
    }

    var notificationsEnabled by remember {
        mutableStateOf(
            FreePackNotificationHelper.isNotificationsEnabled(context) &&
                FreePackNotificationHelper.hasNotificationPermission(context)
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            FreePackNotificationHelper.setNotificationsEnabled(context, true)
            notificationsEnabled = true
            FreePackNotificationHelper.syncCountdownNotification(context, player.nextTimedFreePackAtMs)
            scope.launch {
                snackbarHostState.showSnackbar("Free pack alerts enabled.")
            }
        } else {
            FreePackNotificationHelper.setNotificationsEnabled(context, false)
            notificationsEnabled = false
            scope.launch {
                snackbarHostState.showSnackbar("Notifications disabled. You can still track timers on Today.")
            }
        }
    }

    val toggleNotifications: () -> Unit = {
        if (notificationsEnabled) {
            FreePackNotificationHelper.setNotificationsEnabled(context, false)
            notificationsEnabled = false
            scope.launch {
                snackbarHostState.showSnackbar("Free pack alerts turned off.")
            }
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !FreePackNotificationHelper.hasNotificationPermission(context)
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                FreePackNotificationHelper.setNotificationsEnabled(context, true)
                notificationsEnabled = true
                FreePackNotificationHelper.syncCountdownNotification(
                    context,
                    player.nextTimedFreePackAtMs
                )
                scope.launch {
                    snackbarHostState.showSnackbar("Free pack alerts enabled.")
                }
            }
        }
    }

    LaunchedEffect(player.nextTimedFreePackAtMs, notificationsEnabled) {
        if (notificationsEnabled) {
            FreePackNotificationHelper.syncCountdownNotification(context, player.nextTimedFreePackAtMs)
        } else {
            FreePackNotificationHelper.cancelAll(context)
        }
    }

    // Fire local Android notifications whenever a new incoming friend trade arrives
    LaunchedEffect(player.userId, incomingTrades, catalog) {
        val uid = player.userId
        if (uid.isBlank() || incomingTrades.isEmpty()) return@LaunchedEffect
        val key = "notified_trade_ids_$uid"
        val notified = prefs.getStringSet(key, emptySet())?.toMutableSet() ?: mutableSetOf()
        val newlyArrived = incomingTrades.filter { it.id !in notified }
        if (newlyArrived.isNotEmpty()) {
            val latest = newlyArrived.first()
            val wantedName = latest.wantedCardId?.let { id -> catalog.firstOrNull { it.id == id }?.name }
            val offeredName = if (latest.isCardRequest) null else catalog.firstOrNull { it.id == latest.offeredCardId }?.name
            val summary = when {
                newlyArrived.size > 1 -> "You have ${incomingTrades.size} pending friend trade requests waiting in Market."
                latest.isCardRequest -> "${latest.sellerName} requested ${wantedName ?: "a duplicate card"} from your Vault."
                wantedName != null -> "${latest.sellerName} offered ${offeredName ?: "a card"} for your $wantedName."
                latest.wantedCoins != null -> "${latest.sellerName} offered ${offeredName ?: "a card"} for ${latest.wantedCoins} Coins."
                else -> "${latest.sellerName} sent you a trade request."
            }
            FreePackNotificationHelper.showIncomingTradeNotification(
                context = context,
                sellerName = latest.sellerName,
                summary = summary
            )
            notified.addAll(newlyArrived.map { it.id })
            prefs.edit().putStringSet(key, notified.toList().takeLast(80).toSet()).apply()
        }
    }

    // Fire local Android notifications whenever a new incoming friend gift arrives
    LaunchedEffect(player.userId, incomingGifts, catalog) {
        val uid = player.userId
        if (uid.isBlank() || incomingGifts.isEmpty()) return@LaunchedEffect
        val key = "notified_gift_ids_$uid"
        val notified = prefs.getStringSet(key, emptySet())?.toMutableSet() ?: mutableSetOf()
        val newlyArrived = incomingGifts.filter { it.id !in notified }
        if (newlyArrived.isNotEmpty()) {
            val latest = newlyArrived.first()
            val summary = when {
                newlyArrived.size > 1 -> "You have ${incomingGifts.size} unclaimed friend gifts waiting in Market."
                latest.isCardGift -> {
                    val cardName = catalog.firstOrNull { it.id == latest.cardId }?.name ?: "a trading card"
                    "${latest.senderName} gifted you $cardName!"
                }
                else -> "${latest.senderName} gifted you ${latest.coins ?: 0} Coins!"
            }
            FreePackNotificationHelper.showIncomingGiftNotification(
                context = context,
                senderName = latest.senderName,
                summary = summary
            )
            notified.addAll(newlyArrived.map { it.id })
            prefs.edit().putStringSet(key, notified.toList().takeLast(80).toSet()).apply()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val isPackOverlayOpen = packStage !is PackStage.Idle
    val isFriendBinderOpen = inspectedFriendBinder != null

    val activeDestination = when {
        isSearchActive -> ActiveLiquidDestination.SEARCH
        currentTab == BottomTab.HOME -> ActiveLiquidDestination.HOME
        currentTab == BottomTab.COLLECTION -> ActiveLiquidDestination.VAULT
        currentTab == BottomTab.MARKET -> ActiveLiquidDestination.MARKET
        currentTab == BottomTab.BATTLES -> ActiveLiquidDestination.BATTLE
        else -> ActiveLiquidDestination.PROFILE
    }

    if (!showTutorial && !isPackOverlayOpen && !isFriendBinderOpen && activeDestination != ActiveLiquidDestination.HOME) {
        BackHandler {
            isSearchActive = false
            viewModel.selectTab(BottomTab.HOME)
        }
    }

    val statusTopInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // Spec: Give lists 120dp bottom content padding (+ nav bar inset) so content clears the floating tab bar
    val floatingBottomClearance = navBottomInset + 120.dp

    // Exact key-art backdrop per screen, switching dynamically when inspecting any card or pack
    val defaultBackdropResId = when (activeDestination) {
        ActiveLiquidDestination.HOME -> R.drawable.pack_blood_moon
        ActiveLiquidDestination.VAULT -> R.drawable.card_count_dracula
        ActiveLiquidDestination.MARKET -> R.drawable.pack_cursed_foil_bundle
        ActiveLiquidDestination.BATTLE -> R.drawable.card_cthulhu
        ActiveLiquidDestination.SEARCH -> R.drawable.pack_graveyard_shift
        ActiveLiquidDestination.PROFILE -> R.drawable.pack_standard_crypt
    }
    val activeBackdropResId = inspectedCard?.artResId
        ?: inspectedPack?.artResId
        ?: backdropOverrideResId
        ?: defaultBackdropResId

    val tabs = remember(pendingTradeAndGiftAlerts) {
        listOf(
            Tab("Home", Icons.Outlined.Home, testTag = "tab_home"),
            Tab("Vault", Icons.Outlined.Style, testTag = "tab_vault"),
            Tab("Market", Icons.Outlined.ShoppingBag, badgeCount = pendingTradeAndGiftAlerts, testTag = "tab_market"),
            Tab("Battle", Icons.Outlined.Shield, testTag = "tab_battle"),
            Tab("Search", Icons.Outlined.Search, testTag = "tab_search")
        )
    }
    val selectedTabIndex = when (activeDestination) {
        ActiveLiquidDestination.HOME -> 0
        ActiveLiquidDestination.VAULT -> 1
        ActiveLiquidDestination.MARKET -> 2
        ActiveLiquidDestination.BATTLE -> 3
        ActiveLiquidDestination.SEARCH -> 4
        ActiveLiquidDestination.PROFILE -> -1
    }

    val navigateToProfile: () -> Unit = {
        isSearchActive = false
        viewModel.selectTab(BottomTab.PROFILE)
    }

    // Legacy sheet host kept wired until Step 8 finishes migrating remaining modal sheets
    val legacyBackdrop = rememberLayerBackdrop()
    val sheetHostState = remember { LiquidGlassSheetHostState() }

    CompositionLocalProvider(
        LocalHazeState provides hazeState,
        LocalGlassTint provides glassTint,
        LocalGlassTintSetter provides updateGlassTint,
        LocalReduceMotion provides reduceMotion,
        LocalBackdropOverride provides { resId -> backdropOverrideResId = resId },
        LocalLiquidGlassSheetHost provides sheetHostState
    ) {
        // Strict sibling layout: Box { Backdrop; screen content; banners; GlassTabBar; overlays }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GlassCanvas),
            contentAlignment = Alignment.TopCenter
        ) {
            // Sibling 1: Full-screen blurred & saturated key art (hazeSource)
            BackdropResource(
                artResId = activeBackdropResId,
                haze = hazeState,
                reduceMotion = reduceMotion
            )

            // Sibling 2: Active screen content (never inside hazeSource)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                Crossfade(
                    targetState = activeDestination,
                    animationSpec = if (reduceMotion) snap() else tween(110),
                    label = "liquid_destinations",
                    modifier = Modifier.fillMaxSize()
                ) { destination ->
                    when (destination) {
                        ActiveLiquidDestination.HOME -> HomeScreen(
                            player = player,
                            catalog = catalog,
                            collection = collection,
                            recentPulls = recentPulls,
                            dailyBonusAvailable = dailyBonusAvailable,
                            isClaimingDailyReward = isClaimingDailyReward,
                            onOpenDailyRewards = {
                                lastClaimedDailyOutcome = null
                                showDailyRewardsDialog = true
                            },
                            onClaimDailyBonus = {
                                if (player.userId.isNotBlank()) {
                                    viewModel.claimDailyLoginBonus { outcome ->
                                        lastClaimedDailyOutcome = outcome
                                        showDailyRewardsDialog = true
                                    }
                                }
                            },
                            onOpenPack = { tier, useFree, useTimedFree ->
                                if (useTimedFree) {
                                    FreePackNotificationHelper.cancelReadyNotification(context)
                                }
                                viewModel.purchasePack(
                                    tier = tier,
                                    useFreePack = useFree,
                                    useTimedFreePack = useTimedFree
                                )
                            },
                            onInspectPack = { inspectedPack = it },
                            onInspectCard = { inspectedCard = it },
                            onNavigateCollection = {
                                isSearchActive = false
                                viewModel.selectTab(BottomTab.COLLECTION)
                            },
                            onNavigateMarket = {
                                isSearchActive = false
                                viewModel.selectMarketSubTab(MarketSubTab.PACKS)
                                viewModel.selectTab(BottomTab.MARKET)
                            },
                            onNavigateBattles = {
                                isSearchActive = false
                                viewModel.selectTab(BottomTab.BATTLES)
                            },
                            onNavigateProfile = navigateToProfile,
                            claimableChallengeCount = claimableChallengeCount,
                            onOpenChallenges = { showHomeChallengesSheet = true },
                            contentTopPadding = statusTopInset + 8.dp,
                            contentBottomPadding = floatingBottomClearance
                        )

                        ActiveLiquidDestination.VAULT -> BinderScreen(
                            player = player,
                            catalog = catalog,
                            collection = collection,
                            wishlist = wishlist,
                            friends = friends,
                            recentPullCardIds = recentPullCardIds,
                            ownershipFilter = ownershipFilter,
                            rarityFilter = rarityFilter,
                            onSetOwnershipFilter = viewModel::setOwnershipFilter,
                            onSetRarityFilter = viewModel::setRarityFilter,
                            onSacrificeDuplicate = viewModel::sacrificeDuplicate,
                            onBulkBurnDuplicates = viewModel::bulkBurnDuplicates,
                            onToggleWishlist = viewModel::toggleWishlist,
                            onOpenFriendBinder = viewModel::openFriendBinder,
                            onRequestTrade = viewModel::requestTradeForCard,
                            onProfileClick = navigateToProfile,
                            profileBadgeCount = profileBadgeCount,
                            contentBottomPadding = floatingBottomClearance,
                            modifier = Modifier.padding(top = statusTopInset + 8.dp)
                        )

                        ActiveLiquidDestination.MARKET -> MarketplaceScreen(
                            player = player,
                            catalog = catalog,
                            collection = collection,
                            trades = trades,
                            friends = friends,
                            friendRequests = friendRequests,
                            tradeHistory = tradeHistory,
                            activeSubTab = marketSubTab,
                            onSelectSubTab = viewModel::selectMarketSubTab,
                            onBuyPack = { tier -> viewModel.purchasePack(tier = tier) },
                            onAcceptTrade = viewModel::acceptTrade,
                            onDeclineTrade = viewModel::declineTradeListing,
                            onCancelTrade = viewModel::cancelTradeListing,
                            onCreateTrade = viewModel::createTradeListing,
                            onSendFriendRequest = viewModel::sendFriendRequest,
                            onRespondToFriendRequest = viewModel::respondToFriendRequest,
                            onBlockFriend = viewModel::blockFriend,
                            onOpenFriendsInProfile = navigateToProfile,
                            wishlist = wishlist,
                            tradeDraft = tradeDraft,
                            onClearTradeDraft = viewModel::clearTradeDraft,
                            onOpenFriendBinder = viewModel::openFriendBinder,
                            friendGifts = friendGifts,
                            giftDraft = giftDraft,
                            tradeTargetBinder = tradeTargetBinder,
                            onLoadTradeTargetBinder = viewModel::loadTradeTargetBinder,
                            onClearGiftDraft = viewModel::clearGiftDraft,
                            onSendCardGift = viewModel::sendCardGift,
                            onSendCoinGift = viewModel::sendCoinGift,
                            onClaimFriendGift = viewModel::claimFriendGift,
                            onCancelFriendGift = viewModel::cancelFriendGift,
                            onProfileClick = navigateToProfile,
                            profileBadgeCount = profileBadgeCount,
                            contentBottomPadding = floatingBottomClearance,
                            modifier = Modifier.padding(top = statusTopInset + 8.dp)
                        )

                        ActiveLiquidDestination.BATTLE -> BattleScreen(
                            player = player,
                            catalog = catalog,
                            collection = collection,
                            selectedDeck = selectedDeck,
                            selectedMode = battleMode,
                            selectedDifficulty = botDifficulty,
                            waitingMatches = waitingMatches,
                            stage = battleStage,
                            onSelectMode = viewModel::selectBattleMode,
                            onSelectDifficulty = viewModel::selectBotDifficulty,
                            onToggleDeckCard = viewModel::toggleCardInDeck,
                            onAutoPick = viewModel::autoPickBestDeck,
                            onClearDeck = viewModel::clearDeck,
                            onStartBattle = viewModel::startBattle,
                            onStartQuickMatch = viewModel::startQuickMatch,
                            onCreateFriendDuel = viewModel::createFriendDuel,
                            onJoinFriendDuel = viewModel::joinFriendDuel,
                            onJoinLobbyMatch = viewModel::joinLobbyMatch,
                            onCancelWaitingMatch = viewModel::cancelWaitingMatch,
                            onPlayDuelCard = viewModel::playDuelCard,
                            onAdvanceRound = viewModel::advanceBattleRound,
                            onReturnToDeck = viewModel::returnToDeckSelect,
                            onGoToPacks = {
                                isSearchActive = false
                                viewModel.selectTab(BottomTab.MARKET)
                            },
                            onProfileClick = navigateToProfile,
                            profileBadgeCount = profileBadgeCount,
                            contentBottomPadding = floatingBottomClearance,
                            modifier = Modifier.padding(top = statusTopInset + 8.dp)
                        )

                        ActiveLiquidDestination.SEARCH -> SearchScreen(
                            player = player,
                            catalog = catalog,
                            collection = collection,
                            wishlist = wishlist,
                            recentPullCardIds = recentPullCardIds,
                            profileBadgeCount = profileBadgeCount,
                            onInspectCard = { inspectedCard = it },
                            onProfileClick = navigateToProfile,
                            contentBottomPadding = floatingBottomClearance
                        )

                        ActiveLiquidDestination.PROFILE -> ProfileScreen(
                            player = player,
                            catalog = catalog,
                            collection = collection,
                            friends = friends,
                            friendRequests = friendRequests,
                            tradeHistory = tradeHistory,
                            notificationsEnabled = notificationsEnabled,
                            onToggleNotifications = toggleNotifications,
                            onSendFriendRequest = viewModel::sendFriendRequest,
                            onRespondFriendRequest = viewModel::respondToFriendRequest,
                            onBlockFriend = viewModel::blockFriend,
                            onClaimFriendMilestone = viewModel::claimFriendMilestoneReward,
                            onClaimChallenge = viewModel::claimChallenge,
                            onOpenTradeTab = {
                                isSearchActive = false
                                viewModel.openMarketTrades()
                            },
                            onViewFriendBinder = viewModel::openFriendBinder,
                            onGiftFriend = { friend ->
                                isSearchActive = false
                                viewModel.startFriendGift(friendId = friend.id)
                            },
                            onOpenTutorial = { showTutorial = true },
                            onSignOut = onSignOut,
                            onNavigateMarket = {
                                isSearchActive = false
                                viewModel.selectMarketSubTab(MarketSubTab.PACKS)
                                viewModel.selectTab(BottomTab.MARKET)
                            },
                            onNavigateBattles = {
                                isSearchActive = false
                                viewModel.selectTab(BottomTab.BATTLES)
                            },
                            contentBottomPadding = floatingBottomClearance,
                            modifier = Modifier.padding(top = statusTopInset + 8.dp)
                        )
                    }
                }
            }

            // Sibling 3: Dismissible Liquid Glass Trade & Gift Alert Banner
            if (!isPackOverlayOpen) {
                val showTradeAlertBanner = pendingTradeAndGiftAlerts > 0 &&
                    !isFriendBinderOpen &&
                    !showTutorial &&
                    !sheetHostState.isShowing &&
                    dismissedAlertFingerprint != alertFingerprint &&
                    !(activeDestination == ActiveLiquidDestination.MARKET && marketSubTab == MarketSubTab.TRADES)

                AnimatedVisibility(
                    visible = showTradeAlertBanner,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(140)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .widthIn(max = 720.dp)
                        .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                ) {
                    val hasTrades = incomingTrades.isNotEmpty()
                    val hasGifts = incomingGifts.isNotEmpty()
                    val bannerTitle = when {
                        hasTrades && hasGifts -> "${incomingTrades.size} Trade & ${incomingGifts.size} Gift waiting"
                        incomingTrades.size == 1 -> "Trade request from ${incomingTrades.first().sellerName}"
                        incomingTrades.size > 1 -> "${incomingTrades.size} incoming trade requests"
                        incomingGifts.size == 1 -> "Friend gift from ${incomingGifts.first().senderName}"
                        else -> "${incomingGifts.size} friend gifts waiting"
                    }
                    val bannerSub = if (hasTrades) {
                        "Tap View to accept or refuse in Market"
                    } else {
                        "Tap View to claim your gift in Market"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glass(haze = hazeState, shape = RoundedCornerShape(24.dp), tint = (glassTint + 0.08f).coerceAtMost(0.45f))
                            .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                            .testTag("incoming_trade_alert_banner"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (hasTrades) Icons.Default.SwapHoriz else Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = if (hasTrades) Accent else RingCollectionColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bannerTitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = bannerSub,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(
                            onClick = {
                                isSearchActive = false
                                viewModel.openMarketTrades()
                            },
                            modifier = Modifier.testTag("incoming_trade_banner_view")
                        ) {
                            Text(
                                text = "View",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                        IconButton(
                            onClick = { dismissedAlertFingerprint = alertFingerprint },
                            modifier = Modifier.testTag("incoming_trade_banner_dismiss")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss notification",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Sibling 4: Floating Liquid Glass Tab Bar (never hides on scroll)
                GlassTabBar(
                    tabs = tabs,
                    selected = selectedTabIndex,
                    haze = hazeState,
                    tint = glassTint,
                    reduceMotion = reduceMotion,
                    onSelect = { index ->
                        when (index) {
                            0 -> {
                                isSearchActive = false
                                viewModel.selectTab(BottomTab.HOME)
                            }
                            1 -> {
                                isSearchActive = false
                                viewModel.selectTab(BottomTab.COLLECTION)
                            }
                            2 -> {
                                isSearchActive = false
                                viewModel.selectTab(BottomTab.MARKET)
                            }
                            3 -> {
                                isSearchActive = false
                                viewModel.selectTab(BottomTab.BATTLES)
                            }
                            4 -> {
                                isSearchActive = true
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            if (showHomeChallengesSheet && !isPackOverlayOpen) {
                ChallengesBottomSheet(
                    backdrop = legacyBackdrop,
                    challenges = progressionChallenges,
                    onClaimChallenge = viewModel::claimChallenge,
                    onDismiss = { showHomeChallengesSheet = false }
                )
            }

            val pendingLevelUp = levelUpEvent
            if (pendingLevelUp != null && !isPackOverlayOpen && !showTutorial) {
                LevelUpCelebrationSheet(
                    backdrop = legacyBackdrop,
                    outcome = pendingLevelUp,
                    onDismiss = viewModel::dismissLevelUpEvent
                )
            }

            // Full-screen Friend Binder Inspector Overlay
            AnimatedVisibility(
                visible = isFriendBinderOpen,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(180))
            ) {
                inspectedFriendBinder?.let { binderState ->
                    FriendBinderScreen(
                        state = binderState,
                        catalog = catalog,
                        myCollection = collection,
                        myWishlist = wishlist,
                        onToggleMyWishlist = viewModel::toggleWishlist,
                        onStartTrade = { friendCode, wantedCardId, offeredCardId ->
                            isSearchActive = false
                            viewModel.startFriendTrade(friendCode, wantedCardId, offeredCardId)
                        },
                        onGiftFriend = { friendId, cardId, preferCoins ->
                            isSearchActive = false
                            viewModel.startFriendGift(friendId, cardId, preferCoins)
                        },
                        onBack = viewModel::closeFriendBinder
                    )
                }
            }

            // Snackbars elevated above floating tab bar
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 560.dp)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = if (isPackOverlayOpen || isFriendBinderOpen) navBottomInset + 16.dp else navBottomInset + 94.dp
                    )
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = CircleShape,
                    containerColor = GlassFallback,
                    contentColor = Color.White,
                    actionColor = Color.White
                )
            }
        }

        // Full-screen Immersive Pack Rip & Reveal Experience
        AnimatedVisibility(
            visible = isPackOverlayOpen,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(220))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GlassCanvas)
            ) {
                PackScreen(
                    player = player,
                    catalog = catalog,
                    recentPulls = recentPulls,
                    stage = packStage,
                    selectedTier = selectedPackTier,
                    notificationsEnabled = notificationsEnabled,
                    onToggleNotifications = toggleNotifications,
                    onSelectTier = viewModel::selectPackTier,
                    onBuyPack = { tier, useFreePack, useTimedFreePack ->
                        if (useTimedFreePack) {
                            FreePackNotificationHelper.cancelReadyNotification(context)
                        }
                        viewModel.purchasePack(
                            tier = tier,
                            useFreePack = useFreePack,
                            useTimedFreePack = useTimedFreePack
                        )
                    },
                    onTearPack = viewModel::tearPackOpen,
                    onRevealCard = viewModel::revealPulledCard,
                    onFlipAll = viewModel::flipAllPulledCards,
                    onCloseReveal = viewModel::closePackReveal,
                    onOpenMarketplace = {
                        viewModel.closePackReveal()
                        isSearchActive = false
                        viewModel.selectTab(BottomTab.MARKET)
                    },
                    dailyBonusAvailable = dailyBonusAvailable,
                    onClaimDailyBonus = {
                        if (player.userId.isNotBlank()) {
                            viewModel.claimDailyLoginBonus { outcome ->
                                lastClaimedDailyOutcome = outcome
                            }
                        }
                    }
                )
            }
        }

        inspectedCard?.let { card ->
            val qty = collection[card.id] ?: 0
            CardDetailView(
                card = card,
                cardIndex = card.cardNumber.takeIf { it > 0 },
                ownedQty = qty,
                isWishlisted = card.id in wishlist,
                onToggleWishlist = { viewModel.toggleWishlist(card.id) },
                onDismiss = { inspectedCard = null },
                onBurnOne = if (qty > 1) {
                    { viewModel.sacrificeDuplicate(card.id) }
                } else null,
                onBurnAllDuplicates = if (qty > 2) {
                    {
                        viewModel.bulkBurnDuplicates(setOf(card.id))
                        inspectedCard = null
                    }
                } else null,
                onRequestTrade = if (qty == 0) {
                    {
                        inspectedCard = null
                        isSearchActive = false
                        viewModel.requestTradeForCard(card.id)
                    }
                } else null
            )
        }

        inspectedPack?.let { tier ->
            PackDetailScreen(
                tier = tier,
                player = player,
                catalogCount = catalog.size,
                onDismiss = { inspectedPack = null },
                onShowFullRules = { dropRatesPack = tier },
                onBuy = {
                    inspectedPack = null
                    viewModel.purchasePack(tier = tier)
                },
                onGemsClick = {
                    inspectedPack = null
                    showGemsComingSoon = true
                }
            )
        }

        dropRatesPack?.let { tier ->
            PackDropRatesDialog(tier = tier, onDismiss = { dropRatesPack = null })
        }

        if (showGemsComingSoon) {
            GemsComingSoonDialog(onDismiss = { showGemsComingSoon = false })
        }

        if (showDailyRewardsDialog) {
            com.example.ui.components.DailyLoginRewardDialog(
                streakState = dailyLoginState,
                isClaiming = isClaimingDailyReward,
                lastClaimedOutcome = lastClaimedDailyOutcome,
                onClaim = {
                    viewModel.claimDailyLoginBonus { outcome ->
                        lastClaimedDailyOutcome = outcome
                    }
                },
                onDismiss = {
                    showDailyRewardsDialog = false
                    lastClaimedDailyOutcome = null
                }
            )
        }

        AnimatedVisibility(
            visible = showTutorial,
            enter = fadeIn(tween(260)),
            exit = fadeOut(tween(220))
        ) {
            TutorialOverlay(
                onFinish = { targetTab ->
                    val uid = player.userId
                    if (uid.isNotBlank()) {
                        prefs.edit().putBoolean("tutorial_completed_$uid", true).apply()
                    }
                    showTutorial = false
                    if (targetTab != null) {
                        isSearchActive = false
                        viewModel.selectTab(targetTab)
                    }
                }
            )
        }
    }
}
