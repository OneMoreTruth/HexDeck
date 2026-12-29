package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.AppConfig
import com.example.data.CardRoster
import com.example.model.AccountProgression
import com.example.model.BattleHandCard
import com.example.model.BattleMatch
import com.example.model.BattleMode
import com.example.model.BattleRoundResult
import com.example.model.BattleSummary
import com.example.model.BinderOwnershipFilter
import com.example.model.BotDifficulty
import com.example.model.BottomTab
import com.example.model.DuelTurnPhase
import com.example.model.FriendBinderState
import com.example.model.FriendGift
import com.example.model.HorrorCard
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.GiftDraft
import com.example.model.MarketSubTab
import com.example.model.TradeDraft
import com.example.model.TradeHistoryEntry
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.PulledCard
import com.example.model.Rarity
import com.example.model.RoundOutcome
import com.example.model.StatCategory
import com.example.model.TRADE_REQUEST_NO_OFFER
import com.example.model.TradeListing
import com.example.model.XpRewardOutcome
import com.example.service.GameService
import com.example.service.buildBattleSummaryFromRounds
import com.example.service.chooseBotCard
import com.example.service.resolveSingleRound
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PackRipState {
    SEALED,
    TEARING,
    OPENED
}

sealed interface PackStage {
    data object Idle : PackStage
    data class SealedReady(
        val tier: PackTier,
        val pulls: List<PulledCard>,
        val isFreePack: Boolean = false,
        val isTimedFreePack: Boolean = false,
        val ripState: PackRipState = PackRipState.SEALED
    ) : PackStage
    data class Revealing(
        val tier: PackTier,
        val pulls: List<PulledCard>,
        val isFreePack: Boolean = false,
        val isTimedFreePack: Boolean = false
    ) : PackStage
}

sealed interface BattleStage {
    data object DeckSelect : BattleStage
    data class WaitingOpponent(val match: BattleMatch) : BattleStage
    data class ActiveDuel(
        val matchId: String?,
        val viewerIsHost: Boolean,
        val opponentName: String,
        val modeLabel: String,
        val winCoins: Int,
        val lossCoins: Int,
        val botDifficulty: BotDifficulty?,
        val categories: List<StatCategory>,
        val playerHand: List<BattleHandCard>,
        val opponentHand: List<BattleHandCard>,
        val usedPlayerSlots: Set<Int> = emptySet(),
        val usedOpponentSlots: Set<Int> = emptySet(),
        val currentRoundIndex: Int = 0,
        val pendingPlayerCard: BattleHandCard? = null,
        val pendingOpponentCard: BattleHandCard? = null,
        val resolvedCurrentRound: BattleRoundResult? = null,
        val completedRounds: List<BattleRoundResult> = emptyList(),
        val isSubmittingMove: Boolean = false
    ) : BattleStage {
        val totalRounds: Int get() = categories.size.coerceAtLeast(1)
        val currentCategory: StatCategory
            get() = categories.getOrElse(currentRoundIndex) { StatCategory.entries[currentRoundIndex % StatCategory.entries.size] }
        val playerLeadsThisRound: Boolean
            get() = if (viewerIsHost) currentRoundIndex % 2 == 0 else currentRoundIndex % 2 == 1
        val remainingPlayerHand: List<BattleHandCard>
            get() = playerHand.filter { it.slotIndex !in usedPlayerSlots }
        val remainingOpponentHand: List<BattleHandCard>
            get() = opponentHand.filter { it.slotIndex !in usedOpponentSlots }
        val turnPhase: DuelTurnPhase
            get() = when {
                resolvedCurrentRound != null -> DuelTurnPhase.ROUND_CLASH
                playerLeadsThisRound && pendingPlayerCard == null -> DuelTurnPhase.YOUR_LEAD
                playerLeadsThisRound && pendingPlayerCard != null -> DuelTurnPhase.WAITING_OPPONENT_COUNTER
                !playerLeadsThisRound && pendingOpponentCard == null -> DuelTurnPhase.WAITING_OPPONENT_LEAD
                else -> DuelTurnPhase.YOUR_COUNTER
            }
        val playerWins: Int get() = completedRounds.count { it.outcome == RoundOutcome.WIN }
        val opponentWins: Int get() = completedRounds.count { it.outcome == RoundOutcome.LOSS }
    }
    data class Finished(val summary: BattleSummary) : BattleStage
}

class CryptDeckViewModel(
    private val gameService: GameService,
    private val currentUserId: String
) : ViewModel() {

    private var permissionWarningShown = false

    private fun <T> Flow<T>.unwrapFirestoreErrors(label: String): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w("CryptDeckVM", "Stream error in $label", rootError)
        if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            if (!permissionWarningShown) {
                permissionWarningShown = true
                _messages.tryEmit("Cloud access is unavailable. Please publish the latest Firestore rules.")
            }
        } else {
            _messages.tryEmit(rootError.localizedMessage ?: "Failed to sync $label.")
        }
    }

    val player: StateFlow<PlayerProfile> = gameService.observePlayer()
        .unwrapFirestoreErrors("profile")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = PlayerProfile(userId = currentUserId)
        )

    val catalog: StateFlow<List<HorrorCard>> = gameService.observeCatalog()
        .unwrapFirestoreErrors("card catalog")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CardRoster.allCards
        )

    val collection: StateFlow<Map<String, Int>> = gameService.observeCollection()
        .unwrapFirestoreErrors("collection")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyMap()
        )

    val wishlist: StateFlow<Set<String>> = gameService.observeWishlist()
        .unwrapFirestoreErrors("wishlist")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptySet()
        )

    val trades: StateFlow<List<TradeListing>> = gameService.observeActiveTrades()
        .unwrapFirestoreErrors("trades")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val friendGifts: StateFlow<List<FriendGift>> = gameService.observeFriendGifts()
        .unwrapFirestoreErrors("friend gifts")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val friends: StateFlow<List<FriendProfile>> = gameService.observeFriends()
        .unwrapFirestoreErrors("friends")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val friendRequests: StateFlow<List<FriendRequest>> = gameService.observeFriendRequests()
        .unwrapFirestoreErrors("friend requests")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val tradeHistory: StateFlow<List<TradeHistoryEntry>> = gameService.observeTradeHistory()
        .unwrapFirestoreErrors("trade history")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Session-scoped pull history. It starts empty for every signed-in UID and is only
    // populated when this account actually opens a pack; the UI must never use the
    // global catalog as a fake recent-pulls source.
    private val _recentPullCardIds = MutableStateFlow<List<String>>(emptyList())
    val recentPullCardIds: StateFlow<List<String>> = _recentPullCardIds.asStateFlow()

    val waitingMatches: StateFlow<List<BattleMatch>> = gameService.observeWaitingMatches()
        .unwrapFirestoreErrors("arena lobby")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val _currentTab = MutableStateFlow(BottomTab.HOME)
    val currentTab: StateFlow<BottomTab> = _currentTab.asStateFlow()

    private val _marketSubTab = MutableStateFlow(MarketSubTab.PACKS)
    val marketSubTab: StateFlow<MarketSubTab> = _marketSubTab.asStateFlow()

    private val _tradeDraft = MutableStateFlow<TradeDraft?>(null)
    val tradeDraft: StateFlow<TradeDraft?> = _tradeDraft.asStateFlow()

    private val _giftDraft = MutableStateFlow<GiftDraft?>(null)
    val giftDraft: StateFlow<GiftDraft?> = _giftDraft.asStateFlow()

    private val _tradeTargetBinder = MutableStateFlow<FriendBinderState?>(null)
    val tradeTargetBinder: StateFlow<FriendBinderState?> = _tradeTargetBinder.asStateFlow()

    private var tradeTargetBinderJob: Job? = null
    private val autoReclaimingTradeIds = mutableSetOf<String>()

    private val _inspectedFriendBinder = MutableStateFlow<FriendBinderState?>(null)
    val inspectedFriendBinder: StateFlow<FriendBinderState?> = _inspectedFriendBinder.asStateFlow()

    private var friendBinderJob: Job? = null

    private val _packStage = MutableStateFlow<PackStage>(PackStage.Idle)
    val packStage: StateFlow<PackStage> = _packStage.asStateFlow()

    private val _selectedPackTier = MutableStateFlow(PackTier.STANDARD)
    val selectedPackTier: StateFlow<PackTier> = _selectedPackTier.asStateFlow()

    private val _ownershipFilter = MutableStateFlow(BinderOwnershipFilter.ALL)
    val ownershipFilter: StateFlow<BinderOwnershipFilter> = _ownershipFilter.asStateFlow()

    private val _rarityFilter = MutableStateFlow<Rarity?>(null)
    val rarityFilter: StateFlow<Rarity?> = _rarityFilter.asStateFlow()

    private val _selectedDeck = MutableStateFlow<List<String>>(emptyList())
    val selectedDeck: StateFlow<List<String>> = _selectedDeck.asStateFlow()

    private val _battleMode = MutableStateFlow(BattleMode.BOT)
    val battleMode: StateFlow<BattleMode> = _battleMode.asStateFlow()

    private val _botDifficulty = MutableStateFlow(BotDifficulty.HUNTER)
    val botDifficulty: StateFlow<BotDifficulty> = _botDifficulty.asStateFlow()

    private val _battleStage = MutableStateFlow<BattleStage>(BattleStage.DeckSelect)
    val battleStage: StateFlow<BattleStage> = _battleStage.asStateFlow()

    private var hostedMatchJob: Job? = null
    private var botTurnJob: Job? = null
    private var latestOnlineMatch: BattleMatch? = null
    private val awardedMatchIds = mutableSetOf<String>()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    private val _levelUpEvent = MutableStateFlow<XpRewardOutcome?>(null)
    val levelUpEvent: StateFlow<XpRewardOutcome?> = _levelUpEvent.asStateFlow()

    private fun handleXpOutcome(outcome: XpRewardOutcome) {
        if (outcome.didLevelUp) {
            _levelUpEvent.update { pending ->
                if (pending == null) {
                    outcome
                } else {
                    pending.copy(
                        xpGained = pending.xpGained + outcome.xpGained,
                        newTotalXp = outcome.newTotalXp,
                        newLevel = maxOf(pending.newLevel, outcome.newLevel),
                        levelUpCoinsEarned = pending.levelUpCoinsEarned + outcome.levelUpCoinsEarned,
                        levelUpPacksEarned = pending.levelUpPacksEarned + outcome.levelUpPacksEarned,
                        reason = outcome.reason
                    )
                }
            }
        }
    }

    fun dismissLevelUpEvent() {
        _levelUpEvent.value = null
    }

    init {
        viewModelScope.launch {
            gameService.ensureInitialized().onFailure { err ->
                val firestoreError = generateSequence(err) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    if (!permissionWarningShown) {
                        permissionWarningShown = true
                        _messages.tryEmit("Cloud access is unavailable. Publish the latest Firestore rules to continue.")
                    }
                } else {
                    _messages.tryEmit(err.localizedMessage ?: "Failed to initialize account.")
                }
            }
        }
        // Keep the user's single-document /friend_binders/{uid} showcase live-synced for accepted friends
        viewModelScope.launch {
            combine(
                gameService.observeCollection(),
                gameService.observeWishlist()
            ) { col, wish -> col to wish }
                .distinctUntilChanged()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w("CryptDeckVM", "Friend binder auto-sync stream paused", firestoreError ?: error)
                }
                .collect { (col, wish) ->
                    gameService.syncMyFriendBinder(col, wish)
                }
        }
        // Automatically reclaim escrowed cards when a recipient refuses a trade
        viewModelScope.launch {
            trades.collect { list ->
                val declinedMine = list.filter { it.isMine && it.status == "DECLINED" }
                declinedMine.forEach { listing ->
                    if (autoReclaimingTradeIds.add(listing.id)) {
                        viewModelScope.launch {
                            gameService.cancelTradeListing(listing.id)
                                .onSuccess {
                                    val msg = if (listing.isCardRequest) {
                                        "Your card request to ${listing.targetFriendCode ?: "your friend"} was refused."
                                    } else {
                                        val cardName = catalog.value.firstOrNull { it.id == listing.offeredCardId }?.name ?: "card"
                                        "Your trade was refused — $cardName returned to your Vault."
                                    }
                                    _messages.tryEmit(msg)
                                }
                                .onFailure {
                                    autoReclaimingTradeIds.remove(listing.id)
                                }
                        }
                    }
                }
            }
        }
    }

    fun selectTab(tab: BottomTab) {
        _currentTab.value = tab
    }

    fun selectMarketSubTab(subTab: MarketSubTab) {
        _marketSubTab.value = subTab
    }

    fun openMarketTrades() {
        _marketSubTab.value = MarketSubTab.TRADES
        _currentTab.value = BottomTab.MARKET
    }

    fun requestTradeForCard(cardId: String) {
        _tradeDraft.value = TradeDraft(wantedCardId = cardId)
        _marketSubTab.value = MarketSubTab.TRADES
        _currentTab.value = BottomTab.MARKET
    }

    fun startFriendTrade(
        friendCode: String,
        wantedCardId: String? = null,
        offeredCardId: String? = null
    ) {
        closeFriendBinder()
        _tradeDraft.value = TradeDraft(
            targetFriendCode = friendCode,
            wantedCardId = wantedCardId,
            offeredCardId = offeredCardId
        )
        _marketSubTab.value = MarketSubTab.TRADES
        _currentTab.value = BottomTab.MARKET
    }

    fun clearTradeDraft() {
        _tradeDraft.value = null
    }

    fun startFriendGift(
        friendId: String? = null,
        cardId: String? = null,
        preferCoins: Boolean = false
    ) {
        closeFriendBinder()
        _giftDraft.value = GiftDraft(
            friendId = friendId,
            cardId = cardId,
            preferCoins = preferCoins
        )
        _marketSubTab.value = MarketSubTab.TRADES
        _currentTab.value = BottomTab.MARKET
    }

    fun clearGiftDraft() {
        _giftDraft.value = null
    }

    fun loadTradeTargetBinder(friend: FriendProfile?) {
        tradeTargetBinderJob?.cancel()
        if (friend == null) {
            _tradeTargetBinder.value = null
            return
        }
        _tradeTargetBinder.value = FriendBinderState(friend = friend, isLoading = true)
        tradeTargetBinderJob = viewModelScope.launch {
            gameService.getFriendBinderSnapshot(friend.id)
                .onSuccess { snap ->
                    _tradeTargetBinder.value = FriendBinderState(
                        friend = friend,
                        collection = snap.collection,
                        wishlist = snap.wishlist,
                        isLoading = false,
                        isNotSyncedYet = !snap.isSynced,
                        errorMessage = null
                    )
                }
                .onFailure { err ->
                    _tradeTargetBinder.value = FriendBinderState(
                        friend = friend,
                        isLoading = false,
                        errorMessage = err.message ?: "Unable to read ${friend.name}'s duplicates."
                    )
                }
        }
    }

    fun toggleWishlist(cardId: String) {
        val wasWishlisted = cardId in wishlist.value
        val cardName = catalog.value.firstOrNull { it.id == cardId }?.name ?: "Card"
        viewModelScope.launch {
            gameService.toggleWishlist(cardId, currentlyWishlisted = wasWishlisted)
                .onSuccess { nowWishlisted ->
                    _messages.tryEmit(
                        if (nowWishlisted) "Added $cardName to your wishlist."
                        else "Removed $cardName from your wishlist."
                    )
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to update wishlist.")
                }
        }
    }

    fun openFriendBinder(friend: FriendProfile) {
        if (friend.status != "ACTIVE") {
            _messages.tryEmit("You can only view binders of accepted friends.")
            return
        }
        friendBinderJob?.cancel()
        _inspectedFriendBinder.value = FriendBinderState(friend = friend, isLoading = true)
        friendBinderJob = viewModelScope.launch {
            gameService.observeFriendBinder(friend.id)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w("CryptDeckVM", "Failed to observe friend binder for ${friend.id}", firestoreError ?: error)
                    val msg = if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        "Unable to open ${friend.name}'s binder. Make sure you are still accepted friends."
                    } else {
                        (firestoreError ?: error).localizedMessage ?: "Unable to load ${friend.name}'s binder."
                    }
                    _inspectedFriendBinder.value = FriendBinderState(
                        friend = friend,
                        isLoading = false,
                        errorMessage = msg
                    )
                }
                .collect { snapshot ->
                    _inspectedFriendBinder.value = FriendBinderState(
                        friend = friend,
                        collection = snapshot.collection,
                        wishlist = snapshot.wishlist,
                        isLoading = false,
                        isNotSyncedYet = !snapshot.isSynced,
                        errorMessage = null
                    )
                }
        }
    }

    fun closeFriendBinder() {
        friendBinderJob?.cancel()
        friendBinderJob = null
        _inspectedFriendBinder.value = null
    }

    fun selectPackTier(tier: PackTier) {
        _selectedPackTier.value = tier
    }

    fun purchasePack(
        tier: PackTier,
        useFreePack: Boolean = false,
        useTimedFreePack: Boolean = false
    ) {
        viewModelScope.launch {
            gameService.openPack(
                packTier = tier,
                catalog = catalog.value,
                useFreePack = useFreePack,
                useTimedFreePack = useTimedFreePack
            )
                .onSuccess { outcome ->
                    val pulls = outcome.pulls
                    _recentPullCardIds.value = (pulls.map { it.card.id } + _recentPullCardIds.value)
                        .distinct()
                        .take(12)
                    _selectedPackTier.value = if (useFreePack || useTimedFreePack) PackTier.STANDARD else tier
                    _packStage.value = PackStage.SealedReady(
                        tier = tier,
                        pulls = pulls,
                        isFreePack = useFreePack,
                        isTimedFreePack = useTimedFreePack
                    )
                    _currentTab.value = BottomTab.HOME
                    handleXpOutcome(outcome.xpOutcome)
                    if (outcome.xpOutcome.xpGained > 0) {
                        _messages.tryEmit("+${outcome.xpOutcome.xpGained} XP earned from pack opening")
                    }
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to open pack.")
                }
        }
    }

    fun setPackRipState(newState: PackRipState) {
        _packStage.update { stage ->
            if (stage is PackStage.SealedReady) {
                // Once OPENED, ripping cannot be undone back to SEALED or TEARING
                if (stage.ripState == PackRipState.OPENED && newState != PackRipState.OPENED) {
                    stage
                } else {
                    stage.copy(ripState = newState)
                }
            } else {
                stage
            }
        }
    }

    fun tearPackOpen() {
        val current = _packStage.value
        if (current is PackStage.SealedReady) {
            _packStage.value = PackStage.Revealing(
                tier = current.tier,
                pulls = current.pulls,
                isFreePack = current.isFreePack,
                isTimedFreePack = current.isTimedFreePack
            )
        }
    }

    fun revealPulledCard(index: Int) {
        _packStage.update { stage ->
            if (stage is PackStage.Revealing && index in stage.pulls.indices) {
                val updated = stage.pulls.toMutableList()
                updated[index] = updated[index].copy(isRevealed = true)
                stage.copy(pulls = updated)
            } else {
                stage
            }
        }
    }

    fun flipAllPulledCards() {
        _packStage.update { stage ->
            if (stage is PackStage.Revealing) {
                stage.copy(pulls = stage.pulls.map { it.copy(isRevealed = true) })
            } else {
                stage
            }
        }
    }

    fun closePackReveal() {
        _packStage.value = PackStage.Idle
    }

    fun setOwnershipFilter(filter: BinderOwnershipFilter) {
        _ownershipFilter.value = filter
    }

    fun setRarityFilter(rarity: Rarity?) {
        _rarityFilter.value = if (_rarityFilter.value == rarity) null else rarity
    }

    fun sacrificeDuplicate(cardId: String) {
        viewModelScope.launch {
            gameService.sacrificeDuplicate(cardId, catalog.value)
                .onSuccess { outcome ->
                    val name = catalog.value.firstOrNull { it.id == cardId }?.name ?: "Card"
                    handleXpOutcome(outcome.xpOutcome)
                    _messages.tryEmit("Sacrificed $name for +${outcome.shardsEarned} Soul Shards · +${outcome.xpOutcome.xpGained} XP")
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Cannot sacrifice card.")
                }
        }
    }

    private val _isClaimingDailyReward = MutableStateFlow(false)
    val isClaimingDailyReward: StateFlow<Boolean> = _isClaimingDailyReward.asStateFlow()

    fun claimDailyLoginBonus(onClaimed: (com.example.service.DailyBonusOutcome) -> Unit = {}) {
        if (_isClaimingDailyReward.value) return
        viewModelScope.launch {
            _isClaimingDailyReward.value = true
            try {
                gameService.claimDailyLoginBonus()
                    .onSuccess { outcome ->
                        handleXpOutcome(outcome.xpOutcome)
                        val rewardParts = buildList {
                            if (outcome.freePacksEarned > 0) {
                                add("+${outcome.freePacksEarned} Free Pack${if (outcome.freePacksEarned > 1) "s" else ""}")
                            }
                            if (outcome.coinsEarned > 0) add("+${com.example.model.formatCount(outcome.coinsEarned)} Coins")
                            if (outcome.shardsEarned > 0) add("+${outcome.shardsEarned} Shards")
                            add("+${outcome.xpOutcome.xpGained} XP")
                        }.joinToString(" · ")
                        _messages.tryEmit("Day ${outcome.dayNumber} claimed (${outcome.rewardTitle}): $rewardParts")
                        onClaimed(outcome)
                    }
                    .onFailure { err ->
                        _messages.tryEmit(err.message ?: "Could not claim daily reward.")
                    }
            } finally {
                _isClaimingDailyReward.value = false
            }
        }
    }

    fun claimChallenge(challengeId: String) {
        viewModelScope.launch {
            val ownedUniqueCount = catalog.value.count { (collection.value[it.id] ?: 0) > 0 }
            val activeFriendsCount = friends.value.count { it.status == "ACTIVE" }
            gameService.claimChallenge(
                challengeId = challengeId,
                ownedUniqueCount = ownedUniqueCount,
                activeFriendsCount = activeFriendsCount
            )
                .onSuccess { xpOutcome ->
                    handleXpOutcome(xpOutcome)
                    _messages.tryEmit("${xpOutcome.reason} claimed! +${xpOutcome.xpGained} XP")
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Could not claim challenge.")
                }
        }
    }

    fun toggleCardInDeck(cardId: String) {
        val current = _selectedDeck.value.toMutableList()
        val ownedQty = collection.value[cardId] ?: 0
        if (ownedQty <= 0) return

        val alreadyInDeck = current.count { it == cardId }
        if (alreadyInDeck > 0 && (current.size >= AppConfig.BATTLE_DECK_SIZE || alreadyInDeck >= ownedQty)) {
            current.remove(cardId)
        } else if (current.size < AppConfig.BATTLE_DECK_SIZE && alreadyInDeck < ownedQty) {
            current.add(cardId)
        } else if (alreadyInDeck > 0) {
            current.remove(cardId)
        }
        _selectedDeck.value = current
    }

    fun clearDeck() {
        _selectedDeck.value = emptyList()
    }

    fun autoPickBestDeck() {
        val ownedEntries = mutableListOf<String>()
        val sortedCards = catalog.value.sortedByDescending { it.totalPower }
        for (card in sortedCards) {
            val qty = collection.value[card.id] ?: 0
            repeat(qty) {
                if (ownedEntries.size < AppConfig.BATTLE_DECK_SIZE) {
                    ownedEntries.add(card.id)
                }
            }
            if (ownedEntries.size >= AppConfig.BATTLE_DECK_SIZE) break
        }
        _selectedDeck.value = ownedEntries
    }

    fun selectBattleMode(mode: BattleMode) {
        _battleMode.value = mode
    }

    fun selectBotDifficulty(difficulty: BotDifficulty) {
        _botDifficulty.value = difficulty
    }

    fun startBattle() {
        val deck = _selectedDeck.value
        if (deck.size != AppConfig.BATTLE_DECK_SIZE) {
            _messages.tryEmit("Select ${AppConfig.BATTLE_DECK_SIZE} cards first.")
            return
        }
        hostedMatchJob?.cancel()
        hostedMatchJob = null
        botTurnJob?.cancel()
        botTurnJob = null
        latestOnlineMatch = null

        viewModelScope.launch {
            gameService.prepareBotBattle(deck, catalog.value, _botDifficulty.value)
                .onSuccess { setup ->
                    _battleStage.value = BattleStage.ActiveDuel(
                        matchId = null,
                        viewerIsHost = true,
                        opponentName = setup.difficulty.rivalName,
                        modeLabel = "Bot · ${setup.difficulty.label}",
                        winCoins = setup.difficulty.winCoins,
                        lossCoins = setup.difficulty.lossCoins,
                        botDifficulty = setup.difficulty,
                        categories = setup.categories,
                        playerHand = setup.playerHand,
                        opponentHand = setup.opponentHand,
                        currentRoundIndex = 0
                    )
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Could not start battle.")
                }
        }
    }

    fun startQuickMatch() {
        val deck = _selectedDeck.value
        if (deck.size != AppConfig.BATTLE_DECK_SIZE) {
            _messages.tryEmit("Select ${AppConfig.BATTLE_DECK_SIZE} cards first.")
            return
        }
        viewModelScope.launch {
            gameService.findOrCreatePublicMatch(deck)
                .onSuccess { match ->
                    if (match.status == "IN_PROGRESS") {
                        enterOnlineDuel(match, viewerIsHost = false)
                        watchOnlineMatch(match.id, viewerIsHost = false)
                    } else {
                        _battleStage.value = BattleStage.WaitingOpponent(match)
                        watchOnlineMatch(match.id, viewerIsHost = true)
                    }
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Could not start quick match.")
                }
        }
    }

    fun createFriendDuel() {
        val deck = _selectedDeck.value
        if (deck.size != AppConfig.BATTLE_DECK_SIZE) {
            _messages.tryEmit("Select ${AppConfig.BATTLE_DECK_SIZE} cards first.")
            return
        }
        viewModelScope.launch {
            gameService.createFriendMatch(deck)
                .onSuccess { match ->
                    _battleStage.value = BattleStage.WaitingOpponent(match)
                    watchOnlineMatch(match.id, viewerIsHost = true)
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Could not create friend duel.")
                }
        }
    }

    fun joinFriendDuel(roomCode: String) {
        val deck = _selectedDeck.value
        if (deck.size != AppConfig.BATTLE_DECK_SIZE) {
            _messages.tryEmit("Select ${AppConfig.BATTLE_DECK_SIZE} cards first.")
            return
        }
        viewModelScope.launch {
            gameService.joinFriendMatchByCode(roomCode, deck)
                .onSuccess { match ->
                    enterOnlineDuel(match, viewerIsHost = false)
                    watchOnlineMatch(match.id, viewerIsHost = false)
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Could not join friend duel.")
                }
        }
    }

    fun joinLobbyMatch(matchId: String) {
        val deck = _selectedDeck.value
        if (deck.size != AppConfig.BATTLE_DECK_SIZE) {
            _messages.tryEmit("Select ${AppConfig.BATTLE_DECK_SIZE} cards first.")
            return
        }
        viewModelScope.launch {
            gameService.joinMatchById(matchId, deck)
                .onSuccess { match ->
                    enterOnlineDuel(match, viewerIsHost = false)
                    watchOnlineMatch(match.id, viewerIsHost = false)
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Could not join match.")
                }
        }
    }

    fun playDuelCard(handCard: BattleHandCard) {
        val current = _battleStage.value as? BattleStage.ActiveDuel ?: return
        if (current.isSubmittingMove) return
        if (current.turnPhase != DuelTurnPhase.YOUR_LEAD && current.turnPhase != DuelTurnPhase.YOUR_COUNTER) return
        if (handCard.slotIndex in current.usedPlayerSlots) return

        // Online PvP move
        if (current.matchId != null) {
            _battleStage.value = current.copy(isSubmittingMove = true)
            viewModelScope.launch {
                gameService.submitPvpMove(current.matchId, handCard.card.id)
                    .onSuccess { updatedMatch ->
                        latestOnlineMatch = updatedMatch
                        syncOnlineMatchIntoDuel(updatedMatch)
                    }
                    .onFailure { err ->
                        val latest = _battleStage.value as? BattleStage.ActiveDuel
                        if (latest != null) {
                            _battleStage.value = latest.copy(isSubmittingMove = false)
                        }
                        _messages.tryEmit(err.message ?: "Could not play card.")
                    }
            }
            return
        }

        // Bot duel move
        val difficulty = current.botDifficulty ?: BotDifficulty.HUNTER
        val nextUsedPlayer = current.usedPlayerSlots + handCard.slotIndex
        if (current.turnPhase == DuelTurnPhase.YOUR_LEAD) {
            // Player leads first -> reveal player card, then bot evaluates & counters
            val afterLead = current.copy(
                usedPlayerSlots = nextUsedPlayer,
                pendingPlayerCard = handCard
            )
            _battleStage.value = afterLead

            botTurnJob?.cancel()
            botTurnJob = viewModelScope.launch {
                delay(520L)
                val live = _battleStage.value as? BattleStage.ActiveDuel ?: return@launch
                if (live.currentRoundIndex != afterLead.currentRoundIndex || live.resolvedCurrentRound != null) return@launch
                val botPick = chooseBotCard(
                    remainingBotHand = live.remainingOpponentHand,
                    category = live.currentCategory,
                    difficulty = difficulty,
                    revealedPlayerCard = handCard.card
                )
                val result = resolveSingleRound(
                    roundNumber = live.currentRoundIndex + 1,
                    statCategory = live.currentCategory,
                    playerCard = handCard.card,
                    opponentCard = botPick.card,
                    playerLed = true
                )
                _battleStage.value = live.copy(
                    usedOpponentSlots = live.usedOpponentSlots + botPick.slotIndex,
                    pendingOpponentCard = botPick,
                    resolvedCurrentRound = result,
                    completedRounds = live.completedRounds + result
                )
            }
        } else {
            // Player counters revealed bot lead card -> immediately clash!
            val oppCard = current.pendingOpponentCard ?: return
            val result = resolveSingleRound(
                roundNumber = current.currentRoundIndex + 1,
                statCategory = current.currentCategory,
                playerCard = handCard.card,
                opponentCard = oppCard.card,
                playerLed = false
            )
            _battleStage.value = current.copy(
                usedPlayerSlots = nextUsedPlayer,
                pendingPlayerCard = handCard,
                resolvedCurrentRound = result,
                completedRounds = current.completedRounds + result
            )
        }
    }

    fun cancelWaitingMatch() {
        val current = _battleStage.value
        hostedMatchJob?.cancel()
        hostedMatchJob = null
        botTurnJob?.cancel()
        botTurnJob = null
        latestOnlineMatch = null
        _battleStage.value = BattleStage.DeckSelect
        val matchIdToCancel = when (current) {
            is BattleStage.WaitingOpponent -> current.match.id
            is BattleStage.ActiveDuel -> current.matchId
            else -> null
        }
        if (matchIdToCancel != null) {
            viewModelScope.launch {
                gameService.cancelBattleMatch(matchIdToCancel)
                    .onFailure { err ->
                        _messages.tryEmit(err.message ?: "Could not cancel duel.")
                    }
            }
        }
    }

    private fun enterOnlineDuel(match: BattleMatch, viewerIsHost: Boolean) {
        botTurnJob?.cancel()
        botTurnJob = null
        latestOnlineMatch = match

        val allCards = catalog.value
        val byId = allCards.associateBy { it.id }
        val hostCards = match.hostDeck.mapIndexedNotNull { idx, id ->
            (byId[id] ?: CardRoster.getById(id, allCards))?.let { BattleHandCard(idx, it) }
        }
        val guestCards = match.guestDeck.orEmpty().mapIndexedNotNull { idx, id ->
            (byId[id] ?: CardRoster.getById(id, allCards))?.let { BattleHandCard(idx, it) }
        }
        val categories = match.categories.mapNotNull { raw ->
            StatCategory.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
        }.ifEmpty { StatCategory.entries.take(AppConfig.BATTLE_ROUNDS) }

        val opponentName = if (viewerIsHost) {
            match.guestName?.ifBlank { "Challenger" } ?: "Challenger"
        } else {
            match.hostName.ifBlank { "Host" }
        }
        val modeLabel = if (match.mode == "FRIEND") "Friend Duel · ${match.roomCode}" else "Quick Match · Online"

        val duel = BattleStage.ActiveDuel(
            matchId = match.id,
            viewerIsHost = viewerIsHost,
            opponentName = opponentName,
            modeLabel = modeLabel,
            winCoins = AppConfig.BATTLE_PVP_WIN_COINS,
            lossCoins = AppConfig.BATTLE_PVP_LOSS_COINS,
            botDifficulty = null,
            categories = categories,
            playerHand = if (viewerIsHost) hostCards else guestCards,
            opponentHand = if (viewerIsHost) guestCards else hostCards,
            currentRoundIndex = 0
        )
        _battleStage.value = duel
        syncOnlineMatchIntoDuel(match)
    }

    private fun watchOnlineMatch(matchId: String, viewerIsHost: Boolean) {
        hostedMatchJob?.cancel()
        hostedMatchJob = viewModelScope.launch {
            gameService.observeMatch(matchId)
                .unwrapFirestoreErrors("match room")
                .collect { match ->
                    if (match == null || match.status == "CANCELLED") {
                        val stage = _battleStage.value
                        if (stage is BattleStage.WaitingOpponent || (stage is BattleStage.ActiveDuel && stage.matchId == matchId)) {
                            _messages.tryEmit("The duel was cancelled.")
                            _battleStage.value = BattleStage.DeckSelect
                        }
                        latestOnlineMatch = null
                        return@collect
                    }
                    latestOnlineMatch = match
                    when (val stage = _battleStage.value) {
                        is BattleStage.WaitingOpponent -> {
                            if (match.status == "IN_PROGRESS" || match.status == "RESOLVED") {
                                enterOnlineDuel(match, viewerIsHost = viewerIsHost)
                            }
                        }
                        is BattleStage.ActiveDuel -> {
                            if (stage.matchId == match.id) {
                                syncOnlineMatchIntoDuel(match)
                            }
                        }
                        else -> Unit
                    }
                }
        }
    }

    private fun mapMovesToHandSlots(
        hand: List<BattleHandCard>,
        moves: List<String>
    ): List<BattleHandCard> {
        val used = mutableSetOf<Int>()
        return moves.mapNotNull { cardId ->
            val slot = hand.firstOrNull { it.card.id == cardId && it.slotIndex !in used }
                ?: hand.firstOrNull { it.slotIndex !in used }
            if (slot != null) {
                used.add(slot.slotIndex)
            }
            slot
        }
    }

    private fun syncOnlineMatchIntoDuel(match: BattleMatch) {
        val current = _battleStage.value as? BattleStage.ActiveDuel ?: return
        if (current.matchId != match.id) return

        val r = current.currentRoundIndex
        val myMoves = if (current.viewerIsHost) match.hostMoves else match.guestMoves
        val oppMoves = if (current.viewerIsHost) match.guestMoves else match.hostMoves

        val mySlotsUpToRound = mapMovesToHandSlots(current.playerHand, myMoves.take(r + 1))
        val oppSlotsUpToRound = mapMovesToHandSlots(current.opponentHand, oppMoves.take(r + 1))

        val myCardForRound = mySlotsUpToRound.getOrNull(r)
        val oppCardForRound = oppSlotsUpToRound.getOrNull(r)

        val resolvedCount = minOf(mySlotsUpToRound.size, oppSlotsUpToRound.size)
        val completed = (0 until resolvedCount).map { idx ->
            val cat = current.categories.getOrElse(idx) { StatCategory.entries[idx % StatCategory.entries.size] }
            val pLed = if (current.viewerIsHost) idx % 2 == 0 else idx % 2 == 1
            resolveSingleRound(
                roundNumber = idx + 1,
                statCategory = cat,
                playerCard = mySlotsUpToRound[idx].card,
                opponentCard = oppSlotsUpToRound[idx].card,
                playerLed = pLed
            )
        }
        val currentResolved = completed.getOrNull(r)

        _battleStage.value = current.copy(
            usedPlayerSlots = mySlotsUpToRound.map { it.slotIndex }.toSet(),
            usedOpponentSlots = oppSlotsUpToRound.map { it.slotIndex }.toSet(),
            pendingPlayerCard = myCardForRound,
            pendingOpponentCard = oppCardForRound,
            resolvedCurrentRound = currentResolved,
            completedRounds = completed,
            isSubmittingMove = false
        )
    }

    fun advanceBattleRound() {
        val stage = _battleStage.value as? BattleStage.ActiveDuel ?: return
        if (stage.resolvedCurrentRound == null) return

        val nextIndex = stage.currentRoundIndex + 1
        if (nextIndex < stage.totalRounds) {
            val advanced = stage.copy(
                currentRoundIndex = nextIndex,
                pendingPlayerCard = null,
                pendingOpponentCard = null,
                resolvedCurrentRound = null,
                isSubmittingMove = false
            )
            _battleStage.value = advanced

            if (advanced.matchId != null) {
                latestOnlineMatch?.let { syncOnlineMatchIntoDuel(it) }
            } else if (!advanced.playerLeadsThisRound) {
                scheduleBotLead(advanced)
            }
        } else {
            val summary = buildBattleSummaryFromRounds(
                rounds = stage.completedRounds,
                opponentName = stage.opponentName,
                modeLabel = stage.modeLabel,
                winCoins = stage.winCoins,
                lossCoins = stage.lossCoins
            )
            val awardKey = stage.matchId ?: "bot_${System.currentTimeMillis()}"
            if (awardedMatchIds.add(awardKey)) {
                viewModelScope.launch {
                    gameService.recordBattleOutcome(
                        isVictory = summary.isVictory,
                        isDraw = summary.isDraw,
                        coinsAwarded = summary.coinsAwarded
                    ).onSuccess { xpOutcome ->
                        handleXpOutcome(xpOutcome)
                        _messages.tryEmit("+${xpOutcome.xpGained} XP earned from battle")
                    }
                }
            }
            hostedMatchJob?.cancel()
            hostedMatchJob = null
            botTurnJob?.cancel()
            botTurnJob = null
            latestOnlineMatch = null
            _battleStage.value = BattleStage.Finished(summary)
        }
    }

    private fun scheduleBotLead(duel: BattleStage.ActiveDuel) {
        val difficulty = duel.botDifficulty ?: BotDifficulty.HUNTER
        botTurnJob?.cancel()
        botTurnJob = viewModelScope.launch {
            delay(480L)
            val live = _battleStage.value as? BattleStage.ActiveDuel ?: return@launch
            if (live.currentRoundIndex != duel.currentRoundIndex || live.pendingOpponentCard != null) return@launch
            val botLead = chooseBotCard(
                remainingBotHand = live.remainingOpponentHand,
                category = live.currentCategory,
                difficulty = difficulty,
                revealedPlayerCard = null
            )
            _battleStage.value = live.copy(
                usedOpponentSlots = live.usedOpponentSlots + botLead.slotIndex,
                pendingOpponentCard = botLead
            )
        }
    }

    fun returnToDeckSelect(keepDeck: Boolean = true) {
        val current = _battleStage.value
        hostedMatchJob?.cancel()
        hostedMatchJob = null
        botTurnJob?.cancel()
        botTurnJob = null
        latestOnlineMatch = null
        if (current is BattleStage.ActiveDuel && current.matchId != null) {
            viewModelScope.launch {
                gameService.cancelBattleMatch(current.matchId)
            }
        }
        if (!keepDeck) _selectedDeck.value = emptyList()
        _battleStage.value = BattleStage.DeckSelect
    }

    fun createTradeListing(
        offeredCardId: String,
        wantedCardId: String?,
        wantedCoins: Int?,
        targetFriendCode: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            gameService.createTradeListing(offeredCardId, wantedCardId, wantedCoins, targetFriendCode)
                .onSuccess { outcome ->
                    handleXpOutcome(outcome.xpOutcome)
                    val isRequest = offeredCardId == TRADE_REQUEST_NO_OFFER
                    val label = when {
                        isRequest && !targetFriendCode.isNullOrBlank() -> "Card request sent to ${targetFriendCode.uppercase()} · +${outcome.xpOutcome.xpGained} XP"
                        !targetFriendCode.isNullOrBlank() -> "Direct trade sent to ${targetFriendCode.uppercase()} · +${outcome.xpOutcome.xpGained} XP"
                        else -> "Listing posted · +${outcome.xpOutcome.xpGained} XP"
                    }
                    _messages.tryEmit(label)
                    onSuccess()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Could not create trade.")
                }
        }
    }

    fun cancelTradeListing(listingId: String) {
        viewModelScope.launch {
            gameService.cancelTradeListing(listingId)
                .onSuccess {
                    _messages.tryEmit("Trade cancelled and card returned to your Vault.")
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to cancel trade.")
                }
        }
    }

    fun declineTradeListing(listingId: String) {
        viewModelScope.launch {
            gameService.declineTradeListing(listingId)
                .onSuccess {
                    _messages.tryEmit("Trade refused.")
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to refuse trade.")
                }
        }
    }

    fun acceptTrade(listingId: String) {
        viewModelScope.launch {
            gameService.acceptTrade(listingId)
                .onSuccess { outcome ->
                    handleXpOutcome(outcome.xpOutcome)
                    val listing = outcome.listing
                    if (listing.isCardRequest) {
                        val wantedName = catalog.value.firstOrNull { it.id == listing.wantedCardId }?.name ?: "card"
                        _messages.tryEmit("Sent $wantedName to ${listing.sellerName}! +${outcome.xpOutcome.xpGained} XP")
                    } else {
                        val name = catalog.value.firstOrNull { it.id == listing.offeredCardId }?.name ?: "card"
                        _messages.tryEmit("Trade complete! Received $name · +${outcome.xpOutcome.xpGained} XP")
                    }
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Trade failed.")
                }
        }
    }

    fun sendCardGift(
        friendId: String,
        cardId: String,
        message: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            gameService.sendCardGift(friendId, cardId, message)
                .onSuccess { outcome ->
                    handleXpOutcome(outcome.xpOutcome)
                    val cardName = catalog.value.firstOrNull { it.id == cardId }?.name ?: "Card"
                    _messages.tryEmit("Gifted $cardName to ${outcome.gift.recipientName}! +${outcome.xpOutcome.xpGained} XP")
                    onSuccess()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to send card gift.")
                }
        }
    }

    fun sendCoinGift(
        friendId: String,
        coins: Int,
        message: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            gameService.sendCoinGift(friendId, coins, message)
                .onSuccess { outcome ->
                    handleXpOutcome(outcome.xpOutcome)
                    _messages.tryEmit("Gifted $coins Coins to ${outcome.gift.recipientName}! +${outcome.xpOutcome.xpGained} XP")
                    onSuccess()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to send coin gift.")
                }
        }
    }

    fun claimFriendGift(giftId: String) {
        viewModelScope.launch {
            gameService.claimFriendGift(giftId)
                .onSuccess { outcome ->
                    outcome.xpOutcome?.let { handleXpOutcome(it) }
                    val gift = outcome.gift
                    if (gift.isCardGift) {
                        val cardName = catalog.value.firstOrNull { it.id == gift.cardId }?.name ?: "Card"
                        val suffix = if (outcome.discoveredNewCard) " (NEW! +${AccountProgression.XP_NEW_CARD_DISCOVERED} XP)" else ""
                        _messages.tryEmit("Claimed $cardName from ${gift.senderName}$suffix")
                    } else {
                        _messages.tryEmit("Claimed +${gift.coins ?: 0} Coins from ${gift.senderName}!")
                    }
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to claim gift.")
                }
        }
    }

    fun cancelFriendGift(giftId: String) {
        viewModelScope.launch {
            gameService.cancelFriendGift(giftId)
                .onSuccess {
                    _messages.tryEmit("Gift cancelled and returned to your account.")
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to cancel gift.")
                }
        }
    }

    fun sendFriendRequest(friendCode: String) {
        viewModelScope.launch {
            gameService.sendFriendRequest(friendCode)
                .onSuccess { _messages.tryEmit("Friend request sent.") }
                .onFailure { _messages.tryEmit(it.message ?: "Could not send friend request.") }
        }
    }

    fun respondToFriendRequest(requestId: String, accept: Boolean) {
        viewModelScope.launch {
            gameService.respondToFriendRequest(requestId, accept)
                .onSuccess { _messages.tryEmit(if (accept) "Friend request accepted." else "Friend request declined.") }
                .onFailure { _messages.tryEmit(it.message ?: "Could not update friend request.") }
        }
    }

    fun blockFriend(friendId: String) {
        viewModelScope.launch {
            gameService.blockFriend(friendId)
                .onSuccess { _messages.tryEmit("Friend blocked. Existing friend trades are no longer usable.") }
                .onFailure { _messages.tryEmit(it.message ?: "Could not block friend.") }
        }
    }

    fun claimFriendMilestoneReward() {
        viewModelScope.launch {
            gameService.claimFriendMilestoneReward()
                .onSuccess { coins ->
                    _messages.tryEmit("5-Friend Milestone unlocked! +${coins} Coins")
                }
                .onFailure { _messages.tryEmit(it.message ?: "Unable to claim milestone reward.") }
        }
    }

    fun bulkBurnDuplicates(cardIds: Set<String>) {
        viewModelScope.launch {
            gameService.bulkSacrificeDuplicates(cardIds, catalog.value)
                .onSuccess { outcome ->
                    handleXpOutcome(outcome.xpOutcome)
                    val summary = outcome.summary
                    _messages.tryEmit(
                        "Burned ${summary.cardsBurned} duplicate${if (summary.cardsBurned == 1) "" else "s"} for +${summary.shardsEarned} Soul Shards · +${outcome.xpOutcome.xpGained} XP"
                    )
                }
                .onFailure { _messages.tryEmit(it.message ?: "Could not bulk burn duplicates.") }
        }
    }
}
