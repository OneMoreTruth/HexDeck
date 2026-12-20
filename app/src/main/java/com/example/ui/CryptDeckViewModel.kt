package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.AppConfig
import com.example.data.CardRoster
import com.example.model.BattleMatch
import com.example.model.BattleMode
import com.example.model.BattleSummary
import com.example.model.BinderOwnershipFilter
import com.example.model.BotDifficulty
import com.example.model.BottomTab
import com.example.model.HorrorCard
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.MarketSubTab
import com.example.model.TradeHistoryEntry
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.PulledCard
import com.example.model.Rarity
import com.example.model.TRADE_REQUEST_NO_OFFER
import com.example.model.TradeListing
import com.example.service.GameService
import com.example.service.buildPvpSummary
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PackStage {
    data object Idle : PackStage
    data class SealedReady(
        val tier: PackTier,
        val pulls: List<PulledCard>,
        val isFreePack: Boolean = false,
        val isTimedFreePack: Boolean = false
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
    data class Clashing(val summary: BattleSummary, val currentRoundIndex: Int) : BattleStage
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

    val trades: StateFlow<List<TradeListing>> = gameService.observeActiveTrades()
        .unwrapFirestoreErrors("trades")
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

    private val _preselectedWantedCardId = MutableStateFlow<String?>(null)
    val preselectedWantedCardId: StateFlow<String?> = _preselectedWantedCardId.asStateFlow()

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
    private val awardedMatchIds = mutableSetOf<String>()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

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
        _preselectedWantedCardId.value = cardId
        _marketSubTab.value = MarketSubTab.TRADES
        _currentTab.value = BottomTab.MARKET
    }

    fun clearPreselectedWantedCard() {
        _preselectedWantedCardId.value = null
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
                .onSuccess { pulls ->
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
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to open pack.")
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
                .onSuccess { gained ->
                    val name = catalog.value.firstOrNull { it.id == cardId }?.name ?: "Card"
                    _messages.tryEmit("Sacrificed $name for +$gained Soul Shards")
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Cannot sacrifice card.")
                }
        }
    }

    fun claimDailyLoginBonus(onClaimed: () -> Unit) {
        viewModelScope.launch {
            gameService.claimDailyLoginBonus()
                .onSuccess { gained ->
                    _messages.tryEmit("Daily Crypt Tribute claimed! +$gained Coins")
                    onClaimed()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Could not claim daily tribute.")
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
        viewModelScope.launch {
            gameService.submitBattle(deck, catalog.value, _botDifficulty.value)
                .onSuccess { summary ->
                    _battleStage.value = BattleStage.Clashing(summary, currentRoundIndex = 0)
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
            gameService.findOrCreatePublicMatch(deck, catalog.value)
                .onSuccess { (match, summary) ->
                    if (summary != null) {
                        awardedMatchIds.add(match.id)
                        _battleStage.value = BattleStage.Clashing(summary, currentRoundIndex = 0)
                    } else {
                        _battleStage.value = BattleStage.WaitingOpponent(match)
                        watchHostedMatch(match.id)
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
                    watchHostedMatch(match.id)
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
            gameService.joinFriendMatchByCode(roomCode, deck, catalog.value)
                .onSuccess { (match, summary) ->
                    awardedMatchIds.add(match.id)
                    _battleStage.value = BattleStage.Clashing(summary, currentRoundIndex = 0)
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
            gameService.joinMatchById(matchId, deck, catalog.value)
                .onSuccess { (match, summary) ->
                    awardedMatchIds.add(match.id)
                    _battleStage.value = BattleStage.Clashing(summary, currentRoundIndex = 0)
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Could not join match.")
                }
        }
    }

    fun cancelWaitingMatch() {
        val current = _battleStage.value
        hostedMatchJob?.cancel()
        hostedMatchJob = null
        _battleStage.value = BattleStage.DeckSelect
        if (current is BattleStage.WaitingOpponent) {
            viewModelScope.launch {
                gameService.cancelBattleMatch(current.match.id)
                    .onFailure { err ->
                        _messages.tryEmit(err.message ?: "Could not cancel duel.")
                    }
            }
        }
    }

    private fun watchHostedMatch(matchId: String) {
        hostedMatchJob?.cancel()
        hostedMatchJob = viewModelScope.launch {
            gameService.observeMatch(matchId)
                .unwrapFirestoreErrors("match room")
                .collect { match ->
                    if (match == null || match.status == "CANCELLED") {
                        if (_battleStage.value is BattleStage.WaitingOpponent) {
                            _battleStage.value = BattleStage.DeckSelect
                        }
                        return@collect
                    }
                    if (match.status == "RESOLVED" && !match.guestDeck.isNullOrEmpty()) {
                        val summary = buildPvpSummary(
                            match = match,
                            viewerIsHost = true,
                            catalog = catalog.value
                        )
                        if (awardedMatchIds.add(match.id)) {
                            gameService.recordPvpOutcome(summary.isVictory)
                        }
                        _battleStage.value = BattleStage.Clashing(summary, currentRoundIndex = 0)
                        hostedMatchJob?.cancel()
                        hostedMatchJob = null
                    }
                }
        }
    }

    fun advanceBattleRound() {
        val stage = _battleStage.value
        if (stage is BattleStage.Clashing) {
            val next = stage.currentRoundIndex + 1
            if (next < stage.summary.rounds.size) {
                _battleStage.value = stage.copy(currentRoundIndex = next)
            } else {
                _battleStage.value = BattleStage.Finished(stage.summary)
            }
        }
    }

    fun returnToDeckSelect(keepDeck: Boolean = true) {
        hostedMatchJob?.cancel()
        hostedMatchJob = null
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
                .onSuccess {
                    val isRequest = offeredCardId == TRADE_REQUEST_NO_OFFER
                    val label = when {
                        isRequest && !targetFriendCode.isNullOrBlank() -> "Card request sent to ${targetFriendCode.uppercase()}"
                        !targetFriendCode.isNullOrBlank() -> "Direct trade sent to ${targetFriendCode.uppercase()}"
                        else -> "Listing posted to Marketplace"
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
                    _messages.tryEmit("Trade cancelled.")
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Unable to cancel trade.")
                }
        }
    }

    fun acceptTrade(listingId: String) {
        viewModelScope.launch {
            gameService.acceptTrade(listingId)
                .onSuccess { listing ->
                    if (listing.isCardRequest) {
                        val wantedName = catalog.value.firstOrNull { it.id == listing.wantedCardId }?.name ?: "card"
                        _messages.tryEmit("Sent $wantedName to ${listing.sellerName}!")
                    } else {
                        val name = catalog.value.firstOrNull { it.id == listing.offeredCardId }?.name ?: "card"
                        _messages.tryEmit("Trade complete! Received $name.")
                    }
                }
                .onFailure { err ->
                    _messages.tryEmit(err.message ?: "Trade failed.")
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
                .onSuccess { summary ->
                    _messages.tryEmit(
                        "Burned ${summary.cardsBurned} duplicate${if (summary.cardsBurned == 1) "" else "s"} for +${summary.shardsEarned} Soul Shards"
                    )
                }
                .onFailure { _messages.tryEmit(it.message ?: "Could not bulk burn duplicates.") }
        }
    }
}
