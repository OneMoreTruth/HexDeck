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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.BottomTab
import com.example.notifications.FreePackNotificationHelper
import com.example.ui.components.TopCurrencyBar
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.BinderScreen
import com.example.ui.screens.MarketplaceScreen
import kotlinx.coroutines.launch
import com.example.ui.screens.PackScreen
import com.example.ui.screens.TradeScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.TutorialOverlay
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.Obsidian
import com.example.ui.theme.ObsidianElevated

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
    val activeChatFriend by viewModel.activeChatFriend.collectAsStateWithLifecycle()
    val friendMessages by viewModel.friendMessages.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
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
    var dailyBonusClaimedKey by remember(player.userId) {
        mutableStateOf(
            if (player.userId.isNotBlank()) prefs.getString("daily_bonus_${player.userId}", null)
            else null
        )
    }
    val dailyBonusAvailable = player.userId.isNotBlank() && dailyBonusClaimedKey != todayKey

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
                snackbarHostState.showSnackbar("Free pack countdown notifications enabled.")
            }
        } else {
            FreePackNotificationHelper.setNotificationsEnabled(context, false)
            notificationsEnabled = false
            scope.launch {
                snackbarHostState.showSnackbar("Notifications disabled. You can still track the timer here.")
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

    if (!showTutorial && currentTab != BottomTab.PACK) {
        BackHandler { viewModel.selectTab(BottomTab.PACK) }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(Obsidian),
        containerColor = Obsidian,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CryptSurface,
                    contentColor = BoneWhite,
                    actionColor = CrimsonPrimary
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = ObsidianElevated,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                BottomTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    val tabLabel = when (tab) {
                        BottomTab.PACK -> "Crypt"
                        else -> tab.label
                    }
                    val icon = when (tab) {
                        BottomTab.PACK -> if (selected) Icons.Filled.Style else Icons.Outlined.Style
                        BottomTab.MARKET -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
                        BottomTab.BINDER -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
                        BottomTab.BATTLE -> if (selected) Icons.Filled.Shield else Icons.Outlined.Shield
                        BottomTab.TRADE -> if (selected) Icons.Filled.SwapHoriz else Icons.Outlined.SwapHoriz
                        BottomTab.FRIENDS -> if (selected) Icons.Filled.People else Icons.Outlined.People
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = { Icon(icon, contentDescription = tabLabel) },
                        label = { Text(tabLabel, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BoneWhite,
                            selectedTextColor = CrimsonPrimary,
                            indicatorColor = CrimsonContainer,
                            unselectedIconColor = AshGray,
                            unselectedTextColor = AshGray
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.radialGradient(colors = listOf(Color(0xFF1C0A0D), Obsidian), radius = 1200f))
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).fillMaxSize()) {
                TopCurrencyBar(
                    coins = player.coins,
                    shards = player.shards,
                    username = player.username,
                    email = player.email,
                    onOpenTutorial = { showTutorial = true },
                    onSignOut = onSignOut
                )
                Crossfade(
                    targetState = currentTab,
                    animationSpec = tween(220),
                    label = "tab_content",
                    modifier = Modifier.weight(1f)
                ) { tab ->
                    when (tab) {
                        BottomTab.PACK -> PackScreen(
                            player = player,
                            catalog = catalog,
                            stage = packStage,
                            selectedTier = selectedPackTier,
                            notificationsEnabled = notificationsEnabled,
                            onToggleNotifications = {
                                if (notificationsEnabled) {
                                    FreePackNotificationHelper.setNotificationsEnabled(context, false)
                                    notificationsEnabled = false
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Free pack notifications turned off.")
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
                                            snackbarHostState.showSnackbar("Free pack countdown notifications enabled.")
                                        }
                                    }
                                }
                            },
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
                            onOpenMarketplace = { viewModel.selectTab(BottomTab.MARKET) },
                            dailyBonusAvailable = dailyBonusAvailable,
                            onClaimDailyBonus = {
                                val uid = player.userId
                                if (uid.isNotBlank()) {
                                    viewModel.claimDailyLoginBonus {
                                        prefs.edit().putString("daily_bonus_$uid", todayKey).apply()
                                        dailyBonusClaimedKey = todayKey
                                    }
                                }
                            }
                        )
                        BottomTab.MARKET -> MarketplaceScreen(
                            player = player,
                            catalogCount = catalog.size,
                            onBuyPack = { tier -> viewModel.purchasePack(tier = tier) }
                        )
                        BottomTab.BINDER -> BinderScreen(
                            player = player,
                            catalog = catalog,
                            collection = collection,
                            ownershipFilter = ownershipFilter,
                            rarityFilter = rarityFilter,
                            onSetOwnershipFilter = viewModel::setOwnershipFilter,
                            onSetRarityFilter = viewModel::setRarityFilter,
                            onSacrificeDuplicate = viewModel::sacrificeDuplicate,
                        )
                        BottomTab.BATTLE -> BattleScreen(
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
                            onGoToPacks = { viewModel.selectTab(BottomTab.PACK) }
                        )
                        BottomTab.TRADE -> TradeScreen(
                            player = player,
                            catalog = catalog,
                            collection = collection,
                            trades = trades,
                            friends = friends,
                            friendRequests = friendRequests,
                            tradeHistory = tradeHistory,
                            onAcceptTrade = viewModel::acceptTrade,
                            onCancelTrade = viewModel::cancelTradeListing,
                            onCreateTrade = viewModel::createTradeListing,
                            onSendFriendRequest = viewModel::sendFriendRequest,
                            onRespondToFriendRequest = viewModel::respondToFriendRequest,
                            onBlockFriend = viewModel::blockFriend
                        )
                        BottomTab.FRIENDS -> FriendsScreen(
                            ownFriendCode = player.friendCode,
                            friends = friends,
                            requests = friendRequests,
                            onSendRequest = viewModel::sendFriendRequest,
                            onRespond = viewModel::respondToFriendRequest,
                            onBlock = viewModel::blockFriend,
                            activeChatFriend = activeChatFriend,
                            friendMessages = friendMessages,
                            onOpenChat = viewModel::openFriendChat,
                            onCloseChat = viewModel::closeFriendChat,
                            onSendMessage = viewModel::sendFriendMessage,
                            onTradeWithFriend = { viewModel.selectTab(BottomTab.TRADE) },
                            onCopyFriendCode = { viewModel.notifyMessage("Friend code copied to clipboard.") }
                        )
                    }
                }
            }
        }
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
