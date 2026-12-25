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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.config.AppConfig
import com.example.model.AccountProgression
import com.example.model.BottomTab
import com.example.model.HorrorCard
import com.example.model.PackTier
import com.example.notifications.FreePackNotificationHelper
import com.example.ui.components.CardDetailView
import com.example.ui.components.ChallengesBottomSheet
import com.example.ui.components.GemsComingSoonDialog
import com.example.ui.components.HEXDECKBottomNavigation
import com.example.ui.components.HEXDECKTopBar
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.LevelUpCelebrationSheet
import com.example.ui.components.LiquidGlassSheetHost
import com.example.ui.components.LiquidGlassSheetHostState
import com.example.ui.components.LiquidGlassTokens
import com.example.ui.components.LocalLiquidGlassSheetHost
import com.example.ui.components.PackDetailScreen
import com.example.ui.components.PackDropRatesDialog
import com.example.ui.components.ScrollEdgeEffect
import com.example.ui.components.ScrollEdgePosition
import com.example.ui.components.ScrollEdgeStyle
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.BinderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.FriendBinderScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.PackScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TutorialOverlay
import com.example.model.MarketSubTab
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexSurface
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch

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

    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("hexdeck_prefs", Context.MODE_PRIVATE)
    }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showTutorial by remember { mutableStateOf(false) }
    var checkedTutorialForUser by remember { mutableStateOf<String?>(null) }
    var homeInspectedCard by remember { mutableStateOf<HorrorCard?>(null) }
    var homeInspectedPack by remember { mutableStateOf<PackTier?>(null) }
    var dropRatesPack by remember { mutableStateOf<PackTier?>(null) }
    var showGemsComingSoon by remember { mutableStateOf(false) }
    var showHomeChallengesSheet by remember { mutableStateOf(false) }
    var showDailyRewardsDialog by remember { mutableStateOf(false) }
    var lastClaimedDailyOutcome by remember { mutableStateOf<com.example.service.DailyBonusOutcome?>(null) }

    val isClaimingDailyReward by viewModel.isClaimingDailyReward.collectAsStateWithLifecycle()
    val dailyLoginState = player.dailyLoginState()
    val dailyBonusAvailable = player.userId.isNotBlank() && dailyLoginState.canClaimToday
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

    if (!showTutorial && !isPackOverlayOpen && !isFriendBinderOpen && currentTab != BottomTab.HOME) {
        BackHandler { viewModel.selectTab(BottomTab.HOME) }
    }

    val statusTopInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val floatingTopClearance = statusTopInset + LiquidGlassTokens.TopRowHeight + 12.dp
    val floatingBottomClearance = navBottomInset + LiquidGlassTokens.FloatingBarHeight + LiquidGlassTokens.FloatingBarBottomMargin + 22.dp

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

    val backdrop = rememberLayerBackdrop()
    val sheetHostState = remember { LiquidGlassSheetHostState() }

    // Edge-to-edge canvas: backdrop source (Layer 1), floating chrome (Layers 3-4), and root modal sheets (Layer 5) are siblings
    CompositionLocalProvider(LocalLiquidGlassSheetHost provides sheetHostState) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        // Layer 1 (Backdrop source): full-bleed near-black background + scrollable tab content extending behind floating bars
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(HexBackground)
                .background(
                    Brush.radialGradient(
                        colors = listOf(BurgundyContainer.copy(alpha = 0.22f), HexBackground),
                        radius = 1500f
                    )
                ),
            contentAlignment = Alignment.TopCenter
        ) {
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
                            onInspectPack = { homeInspectedPack = it },
                            onInspectCard = { homeInspectedCard = it },
                            onNavigateCollection = { viewModel.selectTab(BottomTab.COLLECTION) },
                            onNavigateMarket = {
                                viewModel.selectMarketSubTab(com.example.model.MarketSubTab.PACKS)
                                viewModel.selectTab(BottomTab.MARKET)
                            },
                            onNavigateBattles = { viewModel.selectTab(BottomTab.BATTLES) },
                            onNavigateProfile = { viewModel.selectTab(BottomTab.PROFILE) },
                            claimableChallengeCount = claimableChallengeCount,
                            onOpenChallenges = { showHomeChallengesSheet = true },
                            contentTopPadding = floatingTopClearance,
                            contentBottomPadding = floatingBottomClearance
                        )

                        BottomTab.COLLECTION -> BinderScreen(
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
                            contentBottomPadding = floatingBottomClearance,
                            modifier = Modifier.padding(top = floatingTopClearance)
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
                            onDeclineTrade = viewModel::declineTradeListing,
                            onCancelTrade = viewModel::cancelTradeListing,
                            onCreateTrade = viewModel::createTradeListing,
                            onSendFriendRequest = viewModel::sendFriendRequest,
                            onRespondToFriendRequest = viewModel::respondToFriendRequest,
                            onBlockFriend = viewModel::blockFriend,
                            onOpenFriendsInProfile = { viewModel.selectTab(BottomTab.PROFILE) },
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
                            contentBottomPadding = floatingBottomClearance,
                            modifier = Modifier.padding(top = floatingTopClearance)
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
                            onPlayDuelCard = viewModel::playDuelCard,
                            onAdvanceRound = viewModel::advanceBattleRound,
                            onReturnToDeck = viewModel::returnToDeckSelect,
                            onGoToPacks = { viewModel.selectTab(BottomTab.MARKET) },
                            contentBottomPadding = floatingBottomClearance,
                            modifier = Modifier.padding(top = floatingTopClearance)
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
                            onClaimChallenge = viewModel::claimChallenge,
                            onOpenTradeTab = viewModel::openMarketTrades,
                            onViewFriendBinder = viewModel::openFriendBinder,
                            onGiftFriend = { friend -> viewModel.startFriendGift(friendId = friend.id) },
                            onOpenTutorial = { showTutorial = true },
                            onSignOut = onSignOut,
                            contentBottomPadding = floatingBottomClearance,
                            modifier = Modifier.padding(top = floatingTopClearance)
                        )
                    }
                }
            }
        }

        // Layer 2: Soft top scroll-edge fade behind floating top chrome (omitted on Home so the full-bleed hero gradient & drips show cleanly)
        if (!isPackOverlayOpen) {
            if (currentTab != BottomTab.HOME) {
                ScrollEdgeEffect(
                    edge = ScrollEdgePosition.TOP,
                    height = floatingTopClearance + 22.dp,
                    style = ScrollEdgeStyle.SOFT,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            // Layer 3: Floating Liquid Glass top navigation controls + Pirata One title
            HEXDECKTopBar(
                coins = player.coins,
                shards = player.shards,
                username = player.username,
                notificationsEnabled = notificationsEnabled,
                hasActionableNotification = dailyBonusAvailable ||
                    timedPackReady ||
                    player.freePacks > 0 ||
                    friendRequests.isNotEmpty() ||
                    pendingTradeAndGiftAlerts > 0,
                onNotificationClick = toggleNotifications,
                onProfileClick = { viewModel.selectTab(BottomTab.PROFILE) },
                title = topBarTitle,
                subtitle = topBarSubtitle,
                showBackButton = currentTab != BottomTab.HOME,
                onBackClick = { viewModel.selectTab(BottomTab.HOME) },
                backdrop = backdrop,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 640.dp)
                    .statusBarsPadding()
                    .padding(top = 4.dp)
            )

            // Layer 3b: Dismissible in-app trade & gift alert banner
            val showTradeAlertBanner = pendingTradeAndGiftAlerts > 0 &&
                !isFriendBinderOpen &&
                !showTutorial &&
                !sheetHostState.isShowing &&
                dismissedAlertFingerprint != alertFingerprint &&
                !(currentTab == BottomTab.MARKET && marketSubTab == MarketSubTab.TRADES)

            AnimatedVisibility(
                visible = showTradeAlertBanner,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 640.dp)
                    .padding(top = floatingTopClearance + 2.dp, start = 16.dp, end = 16.dp)
            ) {
                val hasTrades = incomingTrades.isNotEmpty()
                val hasGifts = incomingGifts.isNotEmpty()
                val bannerTitle = when {
                    hasTrades && hasGifts -> "${incomingTrades.size} Trade & ${incomingGifts.size} Gift Waiting"
                    incomingTrades.size == 1 -> "Trade Request from ${incomingTrades.first().sellerName}"
                    incomingTrades.size > 1 -> "${incomingTrades.size} Incoming Trade Requests"
                    incomingGifts.size == 1 -> "Friend Gift from ${incomingGifts.first().senderName}"
                    else -> "${incomingGifts.size} Friend Gifts Waiting"
                }
                val bannerSub = when {
                    hasTrades -> "Tap View to accept or refuse in Market"
                    else -> "Tap View to claim your gift in Market"
                }
                val bannerShape = RoundedCornerShape(HexDeckTokens.TileCorner)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(bannerShape)
                        .background(HexSurface.copy(alpha = 0.96f))
                        .border(1.dp, if (hasTrades) BrightCrimson.copy(alpha = 0.8f) else TarnishedGold.copy(alpha = 0.8f), bannerShape)
                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                        .testTag("incoming_trade_alert_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (hasTrades) Icons.Default.SwapHoriz else Icons.Default.CardGiftcard,
                        contentDescription = null,
                        tint = if (hasTrades) BrightCrimson else TarnishedGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bannerTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            )
                        )
                        Text(
                            text = bannerSub,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        )
                    }
                    TextButton(
                        onClick = { viewModel.openMarketTrades() },
                        modifier = Modifier.testTag("incoming_trade_banner_view")
                    ) {
                        Text(
                            text = "VIEW",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TarnishedGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                    IconButton(
                        onClick = { dismissedAlertFingerprint = alertFingerprint },
                        modifier = Modifier.testTag("incoming_trade_banner_dismiss")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss trade notification",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Layer 4 (Sibling of backdrop): Floating Liquid Glass bottom nav bar (hidden whenever a modal sheet is open so it never overlaps sheet buttons)
            AnimatedVisibility(
                visible = !sheetHostState.isShowing,
                enter = fadeIn(tween(160)),
                exit = fadeOut(tween(120)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 640.dp)
            ) {
                HEXDECKBottomNavigation(
                    currentTab = currentTab,
                    pendingFriendRequests = friendRequests.size,
                    pendingTradeAlerts = pendingTradeAndGiftAlerts,
                    onSelectTab = viewModel::selectTab,
                    backdrop = backdrop
                )
            }
        }

        // Layer 5 (Sibling of backdrop, ABOVE top bar & bottom nav): Root Liquid Glass Bottom Sheets
        LiquidGlassSheetHost(
            state = sheetHostState,
            backdrop = backdrop,
            modifier = Modifier.fillMaxSize()
        )

        if (showHomeChallengesSheet && !isPackOverlayOpen) {
            ChallengesBottomSheet(
                backdrop = backdrop,
                challenges = progressionChallenges,
                onClaimChallenge = viewModel::claimChallenge,
                onDismiss = { showHomeChallengesSheet = false }
            )
        }

        val pendingLevelUp = levelUpEvent
        if (pendingLevelUp != null && !isPackOverlayOpen && !showTutorial) {
            LevelUpCelebrationSheet(
                backdrop = backdrop,
                outcome = pendingLevelUp,
                onDismiss = viewModel::dismissLevelUpEvent
            )
        }

        // Layer 5b: Full-screen Friend Binder & Wishlist Inspector Overlay (above top bar & bottom nav, below snackbars)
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
                    onStartTrade = viewModel::startFriendTrade,
                    onGiftFriend = viewModel::startFriendGift,
                    onBack = viewModel::closeFriendBinder
                )
            }
        }

        // Layer 6: Snackbars cleanly elevated above the floating bottom tab bar & overlays
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 640.dp)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (isPackOverlayOpen || isFriendBinderOpen || sheetHostState.isShowing) navBottomInset + 16.dp else floatingBottomClearance + 4.dp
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

    homeInspectedCard?.let { card ->
        val qty = collection[card.id] ?: 0
        CardDetailView(
            card = card,
            cardIndex = card.cardNumber.takeIf { it > 0 },
            ownedQty = qty,
            isWishlisted = card.id in wishlist,
            onToggleWishlist = { viewModel.toggleWishlist(card.id) },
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
                    viewModel.selectTab(targetTab)
                }
            }
        )
    }
}
