package com.example.ui

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.config.AppConfig
import com.example.model.BottomTab
import com.example.model.HorrorCard
import com.example.model.PackTier
import com.example.notifications.FreePackNotificationHelper
import com.example.ui.components.CardDetailView
import com.example.ui.components.GemsComingSoonDialog
import com.example.ui.components.HEXDECKBottomNavigation
import com.example.ui.components.HEXDECKTopBar
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.LiquidGlassTokens
import com.example.ui.components.PackDetailScreen
import com.example.ui.components.PackDropRatesDialog
import com.example.ui.components.ScrollEdgeEffect
import com.example.ui.components.ScrollEdgePosition
import com.example.ui.components.ScrollEdgeStyle
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.BinderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.PackScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TutorialOverlay
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexSurface
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch

@Composable
fun CryptDeckApp(
    viewModel: CryptDeckViewModel,
    onSignOut: () -> Unit
) {
    val player by viewModel.player.collectAsStateWithLifecycle()
    val catalog by viewModel.catalog.collectAsStateWithLifecycle()
    val collection by viewModel.collection.collectAsStateWithLifecycle()
    val recentPullCardIds by viewModel.recentPullCardIds.collectAsStateWithLifecycle()
    val trades by viewModel.trades.collectAsStateWithLifecycle()
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    val friendRequests by viewModel.friendRequests.collectAsStateWithLifecycle()
    val tradeHistory by viewModel.tradeHistory.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val marketSubTab by viewModel.marketSubTab.collectAsStateWithLifecycle()
    val preselectedWantedCardId by viewModel.preselectedWantedCardId.collectAsStateWithLifecycle()
    val packStage by viewModel.packStage.collectAsStateWithLifecycle()
    val selectedPackTier by viewModel.selectedPackTier.collectAsStateWithLifecycle()
    val ownershipFilter by viewModel.ownershipFilter.collectAsStateWithLifecycle()
    val rarityFilter by viewModel.rarityFilter.collectAsStateWithLifecycle()
    val selectedDeck by viewModel.selectedDeck.collectAsStateWithLifecycle()
    val battleMode by viewModel.battleMode.collectAsStateWithLifecycle()
    val botDifficulty by viewModel.botDifficulty.collectAsStateWithLifecycle()
    val waitingMatches by viewModel.waitingMatches.collectAsStateWithLifecycle()
    val battleStage by viewModel.battleStage.collectAsStateWithLifecycle()

    val recentPulls = remember(recentPullCardIds, catalog) {
        recentPullCardIds.mapNotNull { id -> catalog.firstOrNull { it.id == id } }
    }

    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("hexdeck_prefs", Context.MODE_PRIVATE)
    }
    val todayKey = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
    }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showTutorial by remember { mutableStateOf(false) }
    var checkedTutorialForUser by remember { mutableStateOf<String?>(null) }
    var homeInspectedCard by remember { mutableStateOf<HorrorCard?>(null) }
    var homeInspectedPack by remember { mutableStateOf<PackTier?>(null) }
    var dropRatesPack by remember { mutableStateOf<PackTier?>(null) }
    var showGemsComingSoon by remember { mutableStateOf(false) }

    var dailyBonusClaimedKey by remember(player.userId) {
        mutableStateOf(
            if (player.userId.isNotBlank()) prefs.getString("daily_bonus_${player.userId}", null)
            else null
        )
    }
    val dailyBonusAvailable = player.userId.isNotBlank() && dailyBonusClaimedKey != todayKey
    val timedPackReady = player.timedFreePackRemainingMs() == 0L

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
                snackbarHostState.showSnackbar("Notifications disabled. You can still track timers on Home.")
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

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val isPackOverlayOpen = packStage !is PackStage.Idle

    if (!showTutorial && !isPackOverlayOpen && currentTab != BottomTab.HOME) {
        BackHandler { viewModel.selectTab(BottomTab.HOME) }
    }

    val statusTopInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val floatingTopClearance = statusTopInset + LiquidGlassTokens.TopRowHeight + 10.dp
    val floatingBottomClearance = navBottomInset + LiquidGlassTokens.FloatingBarHeight + LiquidGlassTokens.FloatingBarBottomMargin + 14.dp

    val topBarTitle = when (currentTab) {
        BottomTab.HOME -> AppConfig.APP_TITLE.uppercase()
        BottomTab.COLLECTION -> "VAULT"
        BottomTab.MARKET -> "MARKET"
        BottomTab.BATTLES -> "ARENA"
        BottomTab.PROFILE -> "PROFILE"
    }
    val topBarSubtitle = when (currentTab) {
        BottomTab.HOME -> null
        BottomTab.COLLECTION -> "${collection.count { it.value > 0 }}/${catalog.size} collected"
        BottomTab.MARKET -> "Packs & Trades"
        BottomTab.BATTLES -> "PvE & Duels"
        BottomTab.PROFILE -> player.friendCode.takeIf { it.isNotBlank() }?.let { "ID $it" }
    }

    // Edge-to-edge canvas with floating Liquid Glass navigation chrome layered above scrolling content
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(BurgundyContainer.copy(alpha = 0.28f), HexBackground),
                    radius = 1400f
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        // Layer 1: Full-bleed page content running underneath status bar & floating glass chrome
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            Crossfade(
                targetState = currentTab,
                animationSpec = tween(HexDeckTokens.TabTransitionMs),
                label = "main_tabs",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
                when (tab) {
                    BottomTab.HOME -> HomeScreen(
                        player = player,
                        catalog = catalog,
                        collection = collection,
                        recentPulls = recentPulls,
                        dailyBonusAvailable = dailyBonusAvailable,
                        onClaimDailyBonus = {
                            val uid = player.userId
                            if (uid.isNotBlank()) {
                                viewModel.claimDailyLoginBonus {
                                    prefs.edit().putString("daily_bonus_$uid", todayKey).apply()
                                    dailyBonusClaimedKey = todayKey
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
                        onInspectPack = { homeInspectedPack = it },
                        onInspectCard = { homeInspectedCard = it },
                        onNavigateCollection = { viewModel.selectTab(BottomTab.COLLECTION) },
                        onNavigateMarket = {
                            viewModel.selectMarketSubTab(com.example.model.MarketSubTab.PACKS)
                            viewModel.selectTab(BottomTab.MARKET)
                        },
                        onNavigateBattles = { viewModel.selectTab(BottomTab.BATTLES) },
                        contentTopPadding = floatingTopClearance,
                        contentBottomPadding = floatingBottomClearance
                    )

                    BottomTab.COLLECTION -> BinderScreen(
                        player = player,
                        catalog = catalog,
                        collection = collection,
                        recentPullCardIds = recentPullCardIds,
                        ownershipFilter = ownershipFilter,
                        rarityFilter = rarityFilter,
                        onSetOwnershipFilter = viewModel::setOwnershipFilter,
                        onSetRarityFilter = viewModel::setRarityFilter,
                        onSacrificeDuplicate = viewModel::sacrificeDuplicate,
                        onBulkBurnDuplicates = viewModel::bulkBurnDuplicates,
                        onRequestTrade = viewModel::requestTradeForCard,
                        modifier = Modifier.padding(top = floatingTopClearance, bottom = floatingBottomClearance)
                    )

                    BottomTab.MARKET -> MarketplaceScreen(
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
                        onCancelTrade = viewModel::cancelTradeListing,
                        onCreateTrade = viewModel::createTradeListing,
                        onSendFriendRequest = viewModel::sendFriendRequest,
                        onRespondToFriendRequest = viewModel::respondToFriendRequest,
                        onBlockFriend = viewModel::blockFriend,
                        onOpenFriendsInProfile = { viewModel.selectTab(BottomTab.PROFILE) },
                        preselectedWantedCardId = preselectedWantedCardId,
                        onClearPreselectedWantedCard = viewModel::clearPreselectedWantedCard,
                        modifier = Modifier.padding(top = floatingTopClearance, bottom = floatingBottomClearance)
                    )

                    BottomTab.BATTLES -> BattleScreen(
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
                        onAdvanceRound = viewModel::advanceBattleRound,
                        onReturnToDeck = viewModel::returnToDeckSelect,
                        onGoToPacks = { viewModel.selectTab(BottomTab.MARKET) },
                        modifier = Modifier.padding(top = floatingTopClearance, bottom = floatingBottomClearance)
                    )

                    BottomTab.PROFILE -> ProfileScreen(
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
                        onOpenTradeTab = viewModel::openMarketTrades,
                        onOpenTutorial = { showTutorial = true },
                        onSignOut = onSignOut,
                        modifier = Modifier.padding(top = floatingTopClearance, bottom = floatingBottomClearance)
                    )
                }
            }
        }

        // Layer 2: Soft scroll-edge gradients behind floating chrome (no bar background or hairline)
        if (!isPackOverlayOpen) {
            ScrollEdgeEffect(
                edge = ScrollEdgePosition.TOP,
                height = floatingTopClearance + 26.dp,
                style = ScrollEdgeStyle.SOFT,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            ScrollEdgeEffect(
                edge = ScrollEdgePosition.BOTTOM,
                height = floatingBottomClearance + 18.dp,
                style = ScrollEdgeStyle.SOFT,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Layer 3: Floating Liquid Glass top navigation controls + unboxed title
            HEXDECKTopBar(
                coins = player.coins,
                shards = player.shards,
                username = player.username,
                notificationsEnabled = notificationsEnabled,
                hasActionableNotification = dailyBonusAvailable || timedPackReady || player.freePacks > 0 || friendRequests.isNotEmpty(),
                onNotificationClick = toggleNotifications,
                onProfileClick = { viewModel.selectTab(BottomTab.PROFILE) },
                title = topBarTitle,
                subtitle = topBarSubtitle,
                showBackButton = currentTab != BottomTab.HOME,
                onBackClick = { viewModel.selectTab(BottomTab.HOME) },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 640.dp)
                    .statusBarsPadding()
                    .padding(top = 4.dp)
            )

            // Layer 4: Floating Liquid Glass capsule tab bar with sliding lens highlight
            HEXDECKBottomNavigation(
                currentTab = currentTab,
                pendingFriendRequests = friendRequests.size,
                onSelectTab = viewModel::selectTab,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 640.dp)
            )
        }

        // Layer 5: Snackbars cleanly elevated above the floating bottom tab capsule
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 640.dp)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (isPackOverlayOpen) navBottomInset + 16.dp else floatingBottomClearance + 4.dp
                )
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = HexSurface,
                contentColor = TextPrimary,
                actionColor = AgedBrass
            )
        }
    }

    // Full-screen Immersive Pack Rip & Reveal Experience (works when opened from Home or Market)
    AnimatedVisibility(
        visible = isPackOverlayOpen,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(220))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HexBackground)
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
                    viewModel.selectTab(BottomTab.MARKET)
                },
                dailyBonusAvailable = dailyBonusAvailable,
                onClaimDailyBonus = {}
            )
        }
    }

    homeInspectedCard?.let { card ->
        val qty = collection[card.id] ?: 0
        CardDetailView(
            card = card,
            cardIndex = card.cardNumber.takeIf { it > 0 },
            ownedQty = qty,
            onDismiss = { homeInspectedCard = null },
            onBurnOne = if (qty > 1) {
                { viewModel.sacrificeDuplicate(card.id) }
            } else null,
            onBurnAllDuplicates = if (qty > 2) {
                {
                    viewModel.bulkBurnDuplicates(setOf(card.id))
                    homeInspectedCard = null
                }
            } else null,
            onRequestTrade = if (qty == 0) {
                {
                    homeInspectedCard = null
                    viewModel.requestTradeForCard(card.id)
                }
            } else null
        )
    }

    homeInspectedPack?.let { tier ->
        PackDetailScreen(
            tier = tier,
            player = player,
            catalogCount = catalog.size,
            onDismiss = { homeInspectedPack = null },
            onShowFullRules = { dropRatesPack = tier },
            onBuy = {
                homeInspectedPack = null
                viewModel.purchasePack(tier = tier)
            },
            onGemsClick = {
                homeInspectedPack = null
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
                    viewModel.selectTab(targetTab)
                }
            }
        )
    }
}
