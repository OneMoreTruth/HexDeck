package com.example.service

import com.example.config.AppConfig
import com.example.data.CardRoster
import com.example.model.BattleMatch
import com.example.model.BattleRoundResult
import com.example.model.BattleSummary
import com.example.model.BotDifficulty
import com.example.model.FirestoreBattleMatchDoc
import com.example.model.FirestoreCardDoc
import com.example.model.FirestoreFriendChatMessageDoc
import com.example.model.FirestoreFriendRequestDoc
import com.example.model.FirestoreFriendshipDoc
import com.example.model.FirestoreOwnedCardDoc
import com.example.model.FirestoreTradeHistoryDoc
import com.example.model.FirestoreTradeListingDoc
import com.example.model.FirestoreUserDoc
import com.example.model.FriendChatMessage
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.HorrorCard
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.PulledCard
import com.example.model.Rarity
import com.example.model.RoundOutcome
import com.example.model.StatCategory
import com.example.model.TradeHistoryEntry
import com.example.model.TradeListing
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

/**
 * Clean backend abstraction for all CryptDeck operations.
 * Backed by Cloud Firestore (named enterprise database) and gated strictly behind Google Sign-In.
 */
interface GameService {
    suspend fun ensureInitialized(): Result<Unit>
    fun observePlayer(): Flow<PlayerProfile>
    fun observeCatalog(): Flow<List<HorrorCard>>
    fun observeCollection(): Flow<Map<String, Int>>
    fun observeActiveTrades(): Flow<List<TradeListing>>
    fun observeFriends(): Flow<List<FriendProfile>>
    fun observeFriendRequests(): Flow<List<FriendRequest>>
    fun observeTradeHistory(): Flow<List<TradeHistoryEntry>>
    fun observeFriendMessages(friendshipId: String): Flow<List<FriendChatMessage>>
    fun observeWaitingMatches(): Flow<List<BattleMatch>>
    fun observeMatch(matchId: String): Flow<BattleMatch?>

    suspend fun openPack(
        packTier: PackTier,
        catalog: List<HorrorCard>,
        useFreePack: Boolean = false,
        useTimedFreePack: Boolean = false
    ): Result<List<PulledCard>>
    suspend fun sacrificeDuplicate(cardId: String, catalog: List<HorrorCard>): Result<Int>
    suspend fun craftCard(cardId: String, catalog: List<HorrorCard>): Result<Int>
    suspend fun claimDailyLoginBonus(): Result<Int>
    suspend fun submitBattle(
        playerCardIds: List<String>,
        catalog: List<HorrorCard>,
        difficulty: BotDifficulty = BotDifficulty.HUNTER
    ): Result<BattleSummary>
    suspend fun findOrCreatePublicMatch(
        playerCardIds: List<String>,
        catalog: List<HorrorCard>
    ): Result<Pair<BattleMatch, BattleSummary?>>
    suspend fun createFriendMatch(playerCardIds: List<String>): Result<BattleMatch>
    suspend fun joinMatchById(
        matchId: String,
        playerCardIds: List<String>,
        catalog: List<HorrorCard>
    ): Result<Pair<BattleMatch, BattleSummary>>
    suspend fun joinFriendMatchByCode(
        roomCode: String,
        playerCardIds: List<String>,
        catalog: List<HorrorCard>
    ): Result<Pair<BattleMatch, BattleSummary>>
    suspend fun cancelBattleMatch(matchId: String): Result<Unit>
    suspend fun recordPvpOutcome(isVictory: Boolean): Result<Int>
    suspend fun createTradeListing(
        offeredCardId: String,
        wantedCardId: String?,
        wantedCoins: Int?,
        targetFriendCode: String?
    ): Result<TradeListing>
    suspend fun cancelTradeListing(listingId: String): Result<Unit>
    suspend fun acceptTrade(listingId: String): Result<TradeListing>
    suspend fun settleCompletedSellerTrades(): Result<Int>
    suspend fun sendFriendRequest(friendCode: String): Result<Unit>
    suspend fun respondToFriendRequest(requestId: String, accept: Boolean): Result<Unit>
    suspend fun blockFriend(friendId: String): Result<Unit>
    suspend fun sendFriendMessage(friendshipId: String, text: String): Result<Unit>
}

class FirestoreGameService(
    private val db: FirebaseFirestore,
    private val currentUserId: String,
    private val auth: FirebaseAuth = Firebase.auth,
    private val random: Random = Random.Default
) : GameService {

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == currentUserId) { "Signed-in user changed; refusing cross-user operation." }
        return uid
    }

    private fun deriveFriendCode(uid: String): String {
        val suffix = uid.replace(Regex("[^A-Za-z0-9]"), "").uppercase().take(4).padEnd(4, '0')
        return "CRYPT-$suffix"
    }

    private fun deriveDisplayName(): String {
        val user = auth.currentUser
        return (user?.displayName?.takeIf { it.isNotBlank() }
            ?: user?.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: "Player")
            .take(60)
    }

    override suspend fun ensureInitialized(): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docRef = db.collection("users").document(uid)
        return try {
            val snap = docRef.get().await()
            val resolvedName: String
            val resolvedCode: String
            if (!snap.exists()) {
                resolvedName = deriveDisplayName()
                resolvedCode = deriveFriendCode(uid)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to resolvedName,
                    "friendCode" to resolvedCode,
                    "coins" to AppConfig.STARTING_COINS.toLong(),
                    "shards" to AppConfig.STARTING_SHARDS.toLong(),
                    "wins" to 0L,
                    "losses" to 0L,
                    "packsOpened" to 0L,
                    "freePacks" to AppConfig.STARTING_FREE_PACKS.toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                resolvedName = snap.getString("displayName")?.takeIf { it.isNotBlank() } ?: deriveDisplayName()
                resolvedCode = snap.getString("friendCode")?.takeIf { it.isNotBlank() } ?: deriveFriendCode(uid)
                if (!snap.contains("freePacks")) {
                    // One-time backfill so existing accounts also receive the 5 starter free packs
                    docRef.update(
                        mapOf(
                            "freePacks" to AppConfig.STARTING_FREE_PACKS.toLong(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            // Ensure the player's friend code is discoverable in /friend_code_index
            db.collection("friend_code_index").document(resolvedCode).set(
                mapOf(
                    "userId" to uid,
                    "displayName" to resolvedName,
                    "friendCode" to resolvedCode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    override fun observePlayer(): Flow<PlayerProfile> = flow {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    val doc = snapshot.toObject(
                        FirestoreUserDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    PlayerProfile(
                        userId = uid,
                        username = doc?.displayName?.ifBlank { deriveDisplayName() } ?: deriveDisplayName(),
                        email = auth.currentUser?.email.orEmpty(),
                        friendCode = doc?.friendCode?.ifBlank { deriveFriendCode(uid) } ?: deriveFriendCode(uid),
                        coins = (doc?.coins ?: AppConfig.STARTING_COINS.toLong()).toInt(),
                        shards = (doc?.shards ?: AppConfig.STARTING_SHARDS.toLong()).toInt(),
                        wins = (doc?.wins ?: 0L).toInt(),
                        losses = (doc?.losses ?: 0L).toInt(),
                        packsOpened = (doc?.packsOpened ?: 0L).toInt(),
                        freePacks = (doc?.freePacks ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt(),
                        lastTimedPackClaimAtMs = doc?.lastTimedPackClaimAt?.toDate()?.time
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, docRef.path, uid)
                    throw error
                }
        )
    }

    override fun observeCatalog(): Flow<List<HorrorCard>> = flow {
        val uid = requireUserId()
        val colPath = "cards"
        emitAll(
            db.collection(colPath)
                .snapshots()
                .map { snapshot ->
                    val remoteCards = snapshot.toObjects(
                        FirestoreCardDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .filter { it.id.isNotBlank() || it.slug.isNotBlank() }
                        .map { doc ->
                            val domain = doc.toDomain()
                            val localArt = CardRoster.getById(domain.slug)?.artResId
                            domain.copy(artResId = localArt)
                        }
                    val mergedBySlug = CardRoster.allCards
                        .associateBy { it.slug }
                        .toMutableMap()
                    remoteCards.forEach { remote ->
                        mergedBySlug[remote.slug] = remote
                    }
                    mergedBySlug.values
                        .sortedWith(compareBy<HorrorCard> { it.rarity.rank }.thenBy { it.name })
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, colPath, uid)
                    throw error
                }
        )
    }

    override fun observeCollection(): Flow<Map<String, Int>> = flow {
        val uid = requireUserId()
        val colPath = "users/$uid/collection"
        emitAll(
            db.collection("users").document(uid).collection("collection")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreOwnedCardDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .filter { it.quantity > 0L }
                        .associate { (it.cardId.ifBlank { it.docId }) to it.quantity.toInt() }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, colPath, uid)
                    throw error
                }
        )
    }

    override fun observeActiveTrades(): Flow<List<TradeListing>> = flow {
        val uid = requireUserId()
        val colPath = "trade_listings"
        val mapDoc: (FirestoreTradeListingDoc) -> TradeListing = { doc ->
            TradeListing(
                id = doc.id,
                sellerId = doc.sellerId,
                sellerName = doc.sellerName,
                sellerCode = doc.sellerCode,
                isMine = doc.sellerId == uid,
                offeredCardId = doc.offeredCardId,
                wantedCardId = doc.wantedCardId,
                wantedCoins = doc.wantedCoins?.toInt(),
                targetFriendCode = doc.targetFriendCode,
                status = doc.status,
                createdAt = doc.createdAt?.toDate()?.time ?: 0L,
                expiresAt = doc.expiresAt?.toDate()?.time ?: 0L
            )
        }
        val outgoingFlow = db.collection(colPath)
            .whereEqualTo("status", "ACTIVE")
            .whereEqualTo("sellerId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreTradeListingDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map(mapDoc)
            }
        val incomingFlow = db.collection(colPath)
            .whereEqualTo("status", "ACTIVE")
            .whereEqualTo("targetFriendId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreTradeListingDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map(mapDoc)
            }
        emitAll(
            combine(outgoingFlow, incomingFlow) { outgoing, incoming ->
                (outgoing + incoming)
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAt }
            }.catch { error ->
                logStreamError(error, OperationType.LIST, colPath, uid)
                throw error
            }
        )
    }

    override fun observeFriends(): Flow<List<FriendProfile>> = flow {
        val uid = requireUserId()
        val colPath = "friendships"
        emitAll(
            db.collection(colPath)
                .whereArrayContains("memberIds", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreFriendshipDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).mapNotNull { doc ->
                        val otherUid = doc.memberIds.firstOrNull { it != uid } ?: return@mapNotNull null
                        FriendProfile(
                            id = otherUid,
                            name = doc.memberNames[otherUid]?.ifBlank { "Player" } ?: "Player",
                            friendCode = doc.memberCodes[otherUid].orEmpty(),
                            status = doc.status,
                            blockedBy = doc.blockedBy,
                            friendshipId = doc.id
                        )
                    }.sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, colPath, uid)
                    throw error
                }
        )
    }

    override fun observeFriendRequests(): Flow<List<FriendRequest>> = flow {
        val uid = requireUserId()
        val colPath = "friend_requests"
        emitAll(
            db.collection(colPath)
                .whereEqualTo("recipientId", uid)
                .whereEqualTo("status", "PENDING")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreFriendRequestDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { doc ->
                        FriendRequest(
                            id = doc.id,
                            senderId = doc.senderId,
                            senderName = doc.senderName.ifBlank { "Player" },
                            senderCode = doc.senderCode,
                            recipientId = doc.recipientId,
                            recipientName = doc.recipientName,
                            recipientCode = doc.recipientCode,
                            status = doc.status,
                            createdAt = doc.createdAt?.toDate()?.time ?: 0L
                        )
                    }.sortedByDescending { it.createdAt }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, colPath, uid)
                    throw error
                }
        )
    }

    override fun observeTradeHistory(): Flow<List<TradeHistoryEntry>> = flow {
        val uid = requireUserId()
        val colPath = "trade_history"
        emitAll(
            db.collection(colPath)
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreTradeHistoryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { doc ->
                        TradeHistoryEntry(
                            id = doc.id,
                            sellerId = doc.sellerId,
                            buyerId = doc.buyerId,
                            offeredCardId = doc.offeredCardId,
                            wantedCardId = doc.wantedCardId,
                            wantedCoins = doc.wantedCoins?.toInt(),
                            outcome = doc.outcome,
                            createdAt = doc.createdAt?.toDate()?.time ?: 0L
                        )
                    }.sortedByDescending { it.createdAt }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, colPath, uid)
                    throw error
                }
        )
    }

    override fun observeFriendMessages(friendshipId: String): Flow<List<FriendChatMessage>> = flow {
        val uid = requireUserId()
        val colPath = "friendships/$friendshipId/messages"
        emitAll(
            db.collection("friendships")
                .document(friendshipId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limitToLast(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreFriendChatMessageDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { doc ->
                        FriendChatMessage(
                            id = doc.id,
                            senderId = doc.senderId,
                            senderName = doc.senderName.ifBlank { "Player" },
                            text = doc.text,
                            isMine = doc.senderId == uid,
                            createdAt = doc.createdAt?.toDate()?.time ?: 0L
                        )
                    }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, colPath, uid)
                    throw error
                }
        )
    }

    override fun observeWaitingMatches(): Flow<List<BattleMatch>> = flow {
        val uid = requireUserId()
        val colPath = "battle_matches"
        emitAll(
            db.collection(colPath)
                .whereEqualTo("status", "WAITING")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreBattleMatchDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .map { it.toDomain(uid) }
                        .sortedByDescending { it.createdAt }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, colPath, uid)
                    throw error
                }
        )
    }

    override fun observeMatch(matchId: String): Flow<BattleMatch?> = flow {
        val uid = requireUserId()
        val docRef = db.collection("battle_matches").document(matchId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        FirestoreBattleMatchDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDomain(uid)
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, docRef.path, uid)
                    throw error
                }
        )
    }

    override suspend fun openPack(
        packTier: PackTier,
        catalog: List<HorrorCard>,
        useFreePack: Boolean,
        useTimedFreePack: Boolean
    ): Result<List<PulledCard>> {
        var path = "users/$currentUserId"
        return try {
            val uid = requireUserId()
            if (catalog.isEmpty()) {
                return Result.failure(IllegalStateException("No trading cards loaded yet. Add cards to open packs."))
            }
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val userSnap = userRef.get().await()
            val coins = (userSnap.getLong("coins") ?: 0L).toInt()
            val shards = (userSnap.getLong("shards") ?: 0L).toInt()
            val freePacks = (userSnap.getLong("freePacks") ?: 0L).toInt()
            val effectiveTier = if (useFreePack || useTimedFreePack) PackTier.STANDARD else packTier
            when {
                useTimedFreePack -> {
                    val lastClaimMs = userSnap.getTimestamp("lastTimedPackClaimAt")?.toDate()?.time
                    if (lastClaimMs != null) {
                        val remainingMs = (lastClaimMs + AppConfig.FREE_PACK_COOLDOWN_MS) - System.currentTimeMillis()
                        if (remainingMs > 0L) {
                            return Result.failure(
                                IllegalStateException(
                                    "Next Standard Crypt Pack ready in ${com.example.model.formatPackCountdown(remainingMs)}."
                                )
                            )
                        }
                    }
                }
                useFreePack -> {
                    if (freePacks <= 0) {
                        return Result.failure(IllegalStateException("No free Standard Crypt Packs remaining."))
                    }
                }
                effectiveTier.isGemsOnly -> {
                    return Result.failure(
                        IllegalStateException("Gems aren't available yet. There is currently no way to earn or purchase Gems.")
                    )
                }
                effectiveTier.usesShards -> {
                    if (shards < effectiveTier.cost) {
                        val missing = effectiveTier.cost - shards
                        return Result.failure(
                            IllegalStateException("Missing $missing Soul Shards. Need ${effectiveTier.cost}, you have $shards.")
                        )
                    }
                }
                coins < effectiveTier.cost -> {
                    val missing = effectiveTier.cost - coins
                    return Result.failure(
                        IllegalStateException("Missing $missing Coins. Need ${effectiveTier.cost}, you have $coins.")
                    )
                }
            }
            val packsOpened = userSnap.getLong("packsOpened") ?: 0L

            val colSnap = userRef.collection("collection").get().await()
            val currentCounts = colSnap.documents.associate {
                it.id to ((it.getLong("quantity") ?: 0L).toInt())
            }.toMutableMap()

            val pulls = mutableListOf<PulledCard>()
            val touchedCardIds = mutableSetOf<String>()
            var bonusShardsFromDups = 0

            for (slot in 0 until effectiveTier.cardCount) {
                val isGuaranteed = !useFreePack && !useTimedFreePack &&
                    effectiveTier.guaranteedRarePlus && slot == effectiveTier.cardCount - 1
                val card = pickCardForPack(catalog, effectiveTier, isGuaranteed)
                val previousQty = currentCounts[card.id] ?: 0
                val newQty = previousQty + 1
                currentCounts[card.id] = newQty
                touchedCardIds.add(card.id)
                if (effectiveTier == PackTier.CURSED_FOIL_BUNDLE && previousQty > 0) {
                    bonusShardsFromDups += AppConfig.CURSED_FOIL_DUP_SHARD_BONUS
                }
                pulls.add(
                    PulledCard(
                        card = card,
                        isNew = previousQty == 0,
                        newTotalOwned = newQty,
                        isRevealed = false
                    )
                )
            }

            val profileUpdate = when {
                useTimedFreePack -> mapOf(
                    "lastTimedPackClaimAt" to FieldValue.serverTimestamp(),
                    "packsOpened" to (packsOpened + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                useFreePack -> mapOf(
                    "freePacks" to (freePacks - 1).toLong(),
                    "packsOpened" to (packsOpened + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                effectiveTier.usesShards -> mapOf(
                    "shards" to (shards - effectiveTier.cost).toLong(),
                    "packsOpened" to (packsOpened + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                bonusShardsFromDups > 0 -> mapOf(
                    "coins" to (coins - effectiveTier.cost).toLong(),
                    "shards" to (shards + bonusShardsFromDups).toLong(),
                    "packsOpened" to (packsOpened + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                else -> mapOf(
                    "coins" to (coins - effectiveTier.cost).toLong(),
                    "packsOpened" to (packsOpened + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            userRef.update(profileUpdate).await()

            for (cardId in touchedCardIds) {
                val cardRef = userRef.collection("collection").document(cardId)
                val qty = (currentCounts[cardId] ?: 1).toLong()
                val existing = colSnap.documents.any { it.id == cardId }
                if (existing) {
                    cardRef.update(
                        mapOf(
                            "quantity" to qty,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    cardRef.set(
                        mapOf(
                            "cardId" to cardId,
                            "quantity" to qty,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(pulls)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun sacrificeDuplicate(cardId: String, catalog: List<HorrorCard>): Result<Int> {
        var path = "users/$currentUserId/collection/$cardId"
        return try {
            val uid = requireUserId()
            val card = catalog.firstOrNull { it.id == cardId }
                ?: return Result.failure(IllegalStateException("Card not found in catalog."))
            val userRef = db.collection("users").document(uid)
            val cardRef = userRef.collection("collection").document(cardId)
            path = cardRef.path

            val cardSnap = cardRef.get().await()
            val qty = (cardSnap.getLong("quantity") ?: 0L).toInt()
            if (qty <= 1) {
                return Result.failure(IllegalStateException("Cannot sacrifice your last copy."))
            }

            val userSnap = userRef.get().await()
            val currentShards = userSnap.getLong("shards") ?: 0L
            val shardGain = card.rarity.burnValue

            cardRef.update(
                mapOf(
                    "quantity" to (qty - 1).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            userRef.update(
                mapOf(
                    "shards" to (currentShards + shardGain.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(shardGain)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun craftCard(cardId: String, catalog: List<HorrorCard>): Result<Int> {
        var path = "users/$currentUserId/collection/$cardId"
        return try {
            val uid = requireUserId()
            val card = catalog.firstOrNull { it.id == cardId }
                ?: return Result.failure(IllegalStateException("Card not found in catalog."))
            val userRef = db.collection("users").document(uid)
            val cardRef = userRef.collection("collection").document(cardId)
            path = userRef.path

            val userSnap = userRef.get().await()
            val shards = (userSnap.getLong("shards") ?: 0L).toInt()
            val cost = card.rarity.craftCost
            if (shards < cost) {
                return Result.failure(IllegalStateException("Need $cost Soul Shards to craft ${card.name}."))
            }

            val cardSnap = cardRef.get().await()
            val existingQty = cardSnap.getLong("quantity") ?: 0L
            userRef.update(
                mapOf(
                    "shards" to (shards - cost).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (cardSnap.exists()) {
                cardRef.update(
                    mapOf(
                        "quantity" to (existingQty + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                cardRef.set(
                    mapOf(
                        "cardId" to cardId,
                        "quantity" to 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(cost)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun claimDailyLoginBonus(): Result<Int> {
        var path = "users/$currentUserId"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val snap = userRef.get().await()
            val coins = snap.getLong("coins") ?: 0L
            val bonus = AppConfig.DAILY_LOGIN_REWARD_COINS
            userRef.update(
                mapOf(
                    "coins" to (coins + bonus.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(bonus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun submitBattle(
        playerCardIds: List<String>,
        catalog: List<HorrorCard>,
        difficulty: BotDifficulty
    ): Result<BattleSummary> {
        var path = "users/$currentUserId"
        return try {
            val uid = requireUserId()
            if (playerCardIds.size != AppConfig.BATTLE_DECK_SIZE) {
                return Result.failure(IllegalStateException("Select ${AppConfig.BATTLE_DECK_SIZE} cards for your deck."))
            }
            if (catalog.isEmpty()) {
                return Result.failure(IllegalStateException("Card catalog is empty."))
            }

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            validateOwnedDeck(userRef, playerCardIds)?.let { return Result.failure(it) }

            val byId = catalog.associateBy { it.id }
            val playerCards = playerCardIds.mapNotNull { byId[it] }
            val avgPower = playerCards.map { it.totalPower }.average()

            val aiCards = when (difficulty) {
                BotDifficulty.NOVICE -> {
                    catalog.sortedBy { it.totalPower }
                        .take(maxOf(AppConfig.BATTLE_DECK_SIZE, catalog.size / 2 + 1))
                        .shuffled(random)
                        .let { pool -> List(AppConfig.BATTLE_DECK_SIZE) { idx -> pool[idx % pool.size] } }
                }
                BotDifficulty.HUNTER -> {
                    catalog.sortedBy { abs(it.totalPower - avgPower) + random.nextInt(-18, 22) }
                        .let { sorted -> List(AppConfig.BATTLE_DECK_SIZE) { idx -> sorted[idx % sorted.size] } }
                        .shuffled(random)
                }
                BotDifficulty.NIGHTMARE -> {
                    catalog.sortedByDescending { it.totalPower }
                        .take(maxOf(AppConfig.BATTLE_DECK_SIZE, 5))
                        .shuffled(random)
                        .let { pool -> List(AppConfig.BATTLE_DECK_SIZE) { idx -> pool[idx % pool.size] } }
                }
            }

            val categories = StatCategory.entries.shuffled(random).take(AppConfig.BATTLE_DECK_SIZE)
            val summary = resolveBattleSummary(
                playerCards = playerCards,
                opponentCards = aiCards,
                categories = categories,
                opponentName = difficulty.rivalName,
                modeLabel = "Bot · ${difficulty.label}",
                winCoins = difficulty.winCoins,
                lossCoins = difficulty.lossCoins
            )

            updatePlayerBattleRecord(userRef, summary.isVictory, summary.coinsAwarded)
            Result.success(summary)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun findOrCreatePublicMatch(
        playerCardIds: List<String>,
        catalog: List<HorrorCard>
    ): Result<Pair<BattleMatch, BattleSummary?>> {
        var path = "battle_matches"
        return try {
            val uid = requireUserId()
            if (playerCardIds.size != AppConfig.BATTLE_DECK_SIZE) {
                return Result.failure(IllegalStateException("Select ${AppConfig.BATTLE_DECK_SIZE} cards for your deck."))
            }
            val userRef = db.collection("users").document(uid)
            validateOwnedDeck(userRef, playerCardIds)?.let { return Result.failure(it) }

            val waitingSnap = db.collection("battle_matches")
                .whereEqualTo("status", "WAITING")
                .get()
                .await()

            val candidate = waitingSnap.documents
                .mapNotNull {
                    it.toObject(
                        FirestoreBattleMatchDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDomain(uid)
                }
                .firstOrNull { it.mode == "PUBLIC" && it.hostId != uid }

            if (candidate != null) {
                val joined = joinMatchById(candidate.id, playerCardIds, catalog)
                return joined.map { (m, summary) -> m to summary }
            }

            val match = createHostedMatch(uid, playerCardIds, mode = "PUBLIC", roomCode = generateRoomCode("PUB"))
            Result.success(match to null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun createFriendMatch(playerCardIds: List<String>): Result<BattleMatch> {
        val path = "battle_matches"
        return try {
            val uid = requireUserId()
            if (playerCardIds.size != AppConfig.BATTLE_DECK_SIZE) {
                return Result.failure(IllegalStateException("Select ${AppConfig.BATTLE_DECK_SIZE} cards for your deck."))
            }
            val userRef = db.collection("users").document(uid)
            validateOwnedDeck(userRef, playerCardIds)?.let { return Result.failure(it) }

            val match = createHostedMatch(uid, playerCardIds, mode = "FRIEND", roomCode = generateRoomCode(null))
            Result.success(match)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun joinFriendMatchByCode(
        roomCode: String,
        playerCardIds: List<String>,
        catalog: List<HorrorCard>
    ): Result<Pair<BattleMatch, BattleSummary>> {
        val cleaned = roomCode.trim().uppercase().replace(" ", "")
        if (cleaned.length < 4) {
            return Result.failure(IllegalStateException("Enter a valid room code."))
        }
        return try {
            val uid = requireUserId()
            val waitingSnap = db.collection("battle_matches")
                .whereEqualTo("status", "WAITING")
                .get()
                .await()

            val target = waitingSnap.documents
                .mapNotNull {
                    it.toObject(
                        FirestoreBattleMatchDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDomain(uid)
                }
                .firstOrNull { it.roomCode.equals(cleaned, ignoreCase = true) }
                ?: return Result.failure(IllegalStateException("Room '$cleaned' not found or already started."))

            if (target.hostId == uid) {
                return Result.failure(IllegalStateException("Share this code with a friend — you cannot join your own duel."))
            }

            joinMatchById(target.id, playerCardIds, catalog)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "battle_matches")
            Result.failure(e)
        }
    }

    override suspend fun joinMatchById(
        matchId: String,
        playerCardIds: List<String>,
        catalog: List<HorrorCard>
    ): Result<Pair<BattleMatch, BattleSummary>> {
        val matchRef = db.collection("battle_matches").document(matchId)
        return try {
            val uid = requireUserId()
            if (playerCardIds.size != AppConfig.BATTLE_DECK_SIZE) {
                return Result.failure(IllegalStateException("Select ${AppConfig.BATTLE_DECK_SIZE} cards for your deck."))
            }
            val userRef = db.collection("users").document(uid)
            validateOwnedDeck(userRef, playerCardIds)?.let { return Result.failure(it) }

            val snap = matchRef.get().await()
            val matchDoc = snap.toObject(
                FirestoreBattleMatchDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalStateException("Match no longer exists."))

            if (matchDoc.status != "WAITING") {
                return Result.failure(IllegalStateException("Match is no longer waiting for a challenger."))
            }
            if (matchDoc.hostId == uid) {
                return Result.failure(IllegalStateException("You cannot join your own match."))
            }

            val userSnap = userRef.get().await()
            val guestName = (userSnap.getString("displayName") ?: deriveDisplayName()).take(60)
            val guestCode = (userSnap.getString("friendCode") ?: deriveFriendCode(uid)).take(20)

            matchRef.update(
                mapOf(
                    "status" to "RESOLVED",
                    "guestId" to uid,
                    "guestName" to guestName,
                    "guestCode" to guestCode,
                    "guestDeck" to playerCardIds,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val resolvedMatch = matchDoc.toDomain(uid).copy(
                status = "RESOLVED",
                guestId = uid,
                guestName = guestName,
                guestCode = guestCode,
                guestDeck = playerCardIds
            )
            val summary = buildPvpSummary(
                match = resolvedMatch,
                viewerIsHost = false,
                catalog = catalog
            )
            updatePlayerBattleRecord(userRef, summary.isVictory, summary.coinsAwarded)
            Result.success(resolvedMatch to summary)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, matchRef.path)
            Result.failure(e)
        }
    }

    override suspend fun cancelBattleMatch(matchId: String): Result<Unit> {
        val matchRef = db.collection("battle_matches").document(matchId)
        return try {
            val uid = requireUserId()
            val snap = matchRef.get().await()
            if (!snap.exists()) return Result.success(Unit)
            if (snap.getString("hostId") != uid) {
                return Result.failure(IllegalStateException("Only the host can cancel this duel."))
            }
            if (snap.getString("status") != "WAITING") return Result.success(Unit)

            matchRef.update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, matchRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordPvpOutcome(isVictory: Boolean): Result<Int> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val coins = if (isVictory) AppConfig.BATTLE_PVP_WIN_COINS else AppConfig.BATTLE_PVP_LOSS_COINS
            updatePlayerBattleRecord(userRef, isVictory, coins)
            Result.success(coins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    private suspend fun createHostedMatch(
        uid: String,
        playerCardIds: List<String>,
        mode: String,
        roomCode: String
    ): BattleMatch {
        val userRef = db.collection("users").document(uid)
        val userSnap = userRef.get().await()
        val hostName = (userSnap.getString("displayName") ?: deriveDisplayName()).take(60)
        val hostCode = (userSnap.getString("friendCode") ?: deriveFriendCode(uid)).take(20)
        val categories = StatCategory.entries.shuffled(random).take(AppConfig.BATTLE_DECK_SIZE).map { it.name }

        val matchId = "bm_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val payload = mapOf(
            "mode" to mode,
            "roomCode" to roomCode,
            "status" to "WAITING",
            "hostId" to uid,
            "hostName" to hostName,
            "hostCode" to hostCode,
            "hostDeck" to playerCardIds,
            "categories" to categories,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("battle_matches").document(matchId).set(payload).await()
        return BattleMatch(
            id = matchId,
            mode = mode,
            roomCode = roomCode,
            status = "WAITING",
            hostId = uid,
            hostName = hostName,
            hostCode = hostCode,
            hostDeck = playerCardIds,
            categories = categories,
            guestId = null,
            guestName = null,
            guestCode = null,
            guestDeck = null,
            isMine = true,
            createdAt = System.currentTimeMillis()
        )
    }

    private suspend fun validateOwnedDeck(
        userRef: com.google.firebase.firestore.DocumentReference,
        playerCardIds: List<String>
    ): Exception? {
        val colSnap = userRef.collection("collection").get().await()
        val ownedMap = colSnap.documents.associate { it.id to ((it.getLong("quantity") ?: 0L).toInt()) }
        val needed = playerCardIds.groupingBy { it }.eachCount()
        for ((cardId, count) in needed) {
            if ((ownedMap[cardId] ?: 0) < count) {
                return IllegalStateException("Insufficient copies of selected card.")
            }
        }
        return null
    }

    private suspend fun updatePlayerBattleRecord(
        userRef: com.google.firebase.firestore.DocumentReference,
        isVictory: Boolean,
        coinsAwarded: Int
    ) {
        val userSnap = userRef.get().await()
        val coins = userSnap.getLong("coins") ?: 0L
        val wins = userSnap.getLong("wins") ?: 0L
        val losses = userSnap.getLong("losses") ?: 0L
        userRef.update(
            mapOf(
                "coins" to (coins + coinsAwarded.toLong()),
                "wins" to (wins + if (isVictory) 1L else 0L),
                "losses" to (losses + if (isVictory) 0L else 1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private fun generateRoomCode(prefix: String?): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val code = buildString {
            repeat(if (prefix == null) 6 else 4) {
                append(chars[random.nextInt(chars.length)])
            }
        }
        return if (prefix != null) "$prefix-$code" else code
    }

    private fun FirestoreBattleMatchDoc.toDomain(viewerUid: String): BattleMatch = BattleMatch(
        id = id,
        mode = mode,
        roomCode = roomCode,
        status = status,
        hostId = hostId,
        hostName = hostName.ifBlank { "Player" },
        hostCode = hostCode,
        hostDeck = hostDeck,
        categories = categories,
        guestId = guestId,
        guestName = guestName,
        guestCode = guestCode,
        guestDeck = guestDeck,
        isMine = hostId == viewerUid,
        createdAt = createdAt?.toDate()?.time ?: 0L
    )

    override suspend fun createTradeListing(
        offeredCardId: String,
        wantedCardId: String?,
        wantedCoins: Int?,
        targetFriendCode: String?
    ): Result<TradeListing> {
        var path = "trade_listings"
        return try {
            val uid = requireUserId()
            if (wantedCardId.isNullOrBlank() && (wantedCoins == null || wantedCoins <= 0)) {
                return Result.failure(IllegalStateException("Specify a card or coin amount wanted in return."))
            }

            val userRef = db.collection("users").document(uid)
            val cardRef = userRef.collection("collection").document(offeredCardId)
            val cardSnap = cardRef.get().await()
            val qty = (cardSnap.getLong("quantity") ?: 0L).toInt()
            if (qty <= 1) {
                return Result.failure(IllegalStateException("You can only trade duplicate cards (keep at least 1 copy)."))
            }

            val userSnap = userRef.get().await()
            val sellerName = (userSnap.getString("displayName") ?: deriveDisplayName()).take(60)
            val sellerCode = (userSnap.getString("friendCode") ?: deriveFriendCode(uid)).take(20)
            val cleanedTarget = targetFriendCode?.trim()?.uppercase()?.take(30)?.takeIf { it.isNotEmpty() }
                ?: return Result.failure(IllegalStateException("Enter an accepted friend's code to send a trade."))
            if (cleanedTarget == sellerCode) {
                return Result.failure(IllegalStateException("You cannot trade with yourself."))
            }

            val indexSnap = db.collection("friend_code_index").document(cleanedTarget).get().await()
            val targetFriendId = indexSnap.getString("userId")?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalStateException("No player found with friend code $cleanedTarget."))

            val friendshipId = friendshipDocId(uid, targetFriendId)
            val friendshipSnap = db.collection("friendships").document(friendshipId).get().await()
            if (!friendshipSnap.exists() || friendshipSnap.getString("status") != "ACTIVE") {
                return Result.failure(IllegalStateException("You can only trade with accepted friends."))
            }

            val listingId = "tr_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val listingRef = db.collection("trade_listings").document(listingId)
            path = listingRef.path
            val expiresAtMs = System.currentTimeMillis() + 7L * 24L * 60L * 60L * 1000L

            val payload = mapOf<String, Any?>(
                "sellerId" to uid,
                "sellerName" to sellerName,
                "sellerCode" to sellerCode,
                "offeredCardId" to offeredCardId,
                "wantedCardId" to wantedCardId?.takeIf { it.isNotBlank() },
                "wantedCoins" to wantedCoins?.toLong(),
                "targetFriendCode" to cleanedTarget,
                "targetFriendId" to targetFriendId,
                "friendshipId" to friendshipId,
                "expiresAt" to Timestamp(Date(expiresAtMs)),
                "status" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            // Escrow duplicate card & publish listing
            cardRef.update(
                mapOf(
                    "quantity" to (qty - 1).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            listingRef.set(payload).await()

            Result.success(
                TradeListing(
                    id = listingId,
                    sellerId = uid,
                    sellerName = sellerName,
                    sellerCode = sellerCode,
                    isMine = true,
                    offeredCardId = offeredCardId,
                    wantedCardId = wantedCardId,
                    wantedCoins = wantedCoins,
                    targetFriendCode = cleanedTarget,
                    status = "ACTIVE",
                    createdAt = System.currentTimeMillis(),
                    expiresAt = expiresAtMs
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun cancelTradeListing(listingId: String): Result<Unit> {
        var path = "trade_listings/$listingId"
        return try {
            val uid = requireUserId()
            val listingRef = db.collection("trade_listings").document(listingId)
            path = listingRef.path
            val snap = listingRef.get().await()
            if (!snap.exists()) return Result.failure(IllegalStateException("Listing not found."))
            if (snap.getString("sellerId") != uid) return Result.failure(IllegalStateException("Cannot cancel another player's trade."))
            if (snap.getString("status") != "ACTIVE") return Result.failure(IllegalStateException("Trade is no longer active."))

            val offeredCardId = snap.getString("offeredCardId") ?: return Result.failure(IllegalStateException("Listing missing card ID."))
            val targetFriendId = snap.getString("targetFriendId")
            val wantedCardId = snap.getString("wantedCardId")
            val wantedCoins = snap.getLong("wantedCoins")

            listingRef.update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val cardRef = db.collection("users").document(uid).collection("collection").document(offeredCardId)
            val cardSnap = cardRef.get().await()
            val currentQty = cardSnap.getLong("quantity") ?: 0L
            if (cardSnap.exists()) {
                cardRef.update(
                    mapOf("quantity" to (currentQty + 1L), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            } else {
                cardRef.set(
                    mapOf("cardId" to offeredCardId, "quantity" to 1L, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }

            recordTradeHistory(
                participantIds = listOfNotNull(uid, targetFriendId).distinct(),
                sellerId = uid,
                buyerId = null,
                offeredCardId = offeredCardId,
                wantedCardId = wantedCardId,
                wantedCoins = wantedCoins,
                outcome = "CANCELLED"
            )

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun acceptTrade(listingId: String): Result<TradeListing> {
        var path = "trade_listings/$listingId"
        return try {
            val uid = requireUserId()
            val listingRef = db.collection("trade_listings").document(listingId)
            path = listingRef.path
            val snap = listingRef.get().await()
            if (!snap.exists() || snap.getString("status") != "ACTIVE") {
                return Result.failure(IllegalStateException("Listing is no longer available."))
            }
            val sellerId = snap.getString("sellerId") ?: return Result.failure(IllegalStateException("Invalid seller."))
            if (sellerId == uid) return Result.failure(IllegalStateException("Cannot accept your own listing."))

            val offeredCardId = snap.getString("offeredCardId") ?: return Result.failure(IllegalStateException("Invalid card."))
            val wantedCardId = snap.getString("wantedCardId")
            val wantedCoins = snap.getLong("wantedCoins")?.toInt()

            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()

            if (wantedCoins != null && wantedCoins > 0) {
                val coins = (userSnap.getLong("coins") ?: 0L).toInt()
                if (coins < wantedCoins) {
                    return Result.failure(IllegalStateException("Need $wantedCoins Coins to accept this trade."))
                }
                userRef.update(
                    mapOf("coins" to (coins - wantedCoins).toLong(), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            } else if (!wantedCardId.isNullOrBlank()) {
                val wantedRef = userRef.collection("collection").document(wantedCardId)
                val wantedSnap = wantedRef.get().await()
                val qty = (wantedSnap.getLong("quantity") ?: 0L).toInt()
                if (qty <= 0) {
                    return Result.failure(IllegalStateException("You do not own the requested card."))
                }
                if (qty == 1) {
                    wantedRef.delete().await()
                } else {
                    wantedRef.update(
                        mapOf("quantity" to (qty - 1).toLong(), "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }

            listingRef.update(
                mapOf(
                    "status" to "COMPLETED",
                    "buyerId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val offeredRef = userRef.collection("collection").document(offeredCardId)
            val offeredSnap = offeredRef.get().await()
            val offeredQty = offeredSnap.getLong("quantity") ?: 0L
            if (offeredSnap.exists()) {
                offeredRef.update(
                    mapOf("quantity" to (offeredQty + 1L), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            } else {
                offeredRef.set(
                    mapOf("cardId" to offeredCardId, "quantity" to 1L, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }

            recordTradeHistory(
                participantIds = listOf(sellerId, uid).distinct(),
                sellerId = sellerId,
                buyerId = uid,
                offeredCardId = offeredCardId,
                wantedCardId = wantedCardId,
                wantedCoins = wantedCoins?.toLong(),
                outcome = "COMPLETED"
            )

            Result.success(
                TradeListing(
                    id = listingId,
                    sellerId = sellerId,
                    sellerName = snap.getString("sellerName").orEmpty(),
                    sellerCode = snap.getString("sellerCode").orEmpty(),
                    isMine = false,
                    offeredCardId = offeredCardId,
                    wantedCardId = wantedCardId,
                    wantedCoins = wantedCoins,
                    targetFriendCode = snap.getString("targetFriendCode"),
                    status = "COMPLETED",
                    createdAt = snap.getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun settleCompletedSellerTrades(): Result<Int> {
        var path = "trade_listings"
        return try {
            val uid = requireUserId()
            val completed = db.collection("trade_listings")
                .whereEqualTo("sellerId", uid)
                .whereEqualTo("status", "COMPLETED")
                .get()
                .await()
            var settledCount = 0
            for (doc in completed.documents) {
                path = doc.reference.path
                val wantedCoins = doc.getLong("wantedCoins")?.toInt()
                val wantedCardId = doc.getString("wantedCardId")

                doc.reference.update(
                    mapOf(
                        "status" to "SETTLED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                val userRef = db.collection("users").document(uid)
                if (wantedCoins != null && wantedCoins > 0) {
                    val userSnap = userRef.get().await()
                    val coins = userSnap.getLong("coins") ?: 0L
                    userRef.update(
                        mapOf(
                            "coins" to (coins + wantedCoins.toLong()),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else if (!wantedCardId.isNullOrBlank()) {
                    val cardRef = userRef.collection("collection").document(wantedCardId)
                    val cardSnap = cardRef.get().await()
                    val qty = cardSnap.getLong("quantity") ?: 0L
                    if (cardSnap.exists()) {
                        cardRef.update(
                            mapOf("quantity" to (qty + 1L), "updatedAt" to FieldValue.serverTimestamp())
                        ).await()
                    } else {
                        cardRef.set(
                            mapOf("cardId" to wantedCardId, "quantity" to 1L, "updatedAt" to FieldValue.serverTimestamp())
                        ).await()
                    }
                }
                settledCount++
            }
            Result.success(settledCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun sendFriendRequest(friendCode: String): Result<Unit> {
        var path = "friend_code_index"
        return try {
            val uid = requireUserId()
            val cleanedCode = friendCode.trim().uppercase()
            if (cleanedCode.length < 4) {
                return Result.failure(IllegalStateException("Enter a valid friend code."))
            }

            val indexRef = db.collection("friend_code_index").document(cleanedCode)
            path = indexRef.path
            val indexSnap = indexRef.get().await()
            if (!indexSnap.exists()) {
                return Result.failure(IllegalStateException("No player found with code $cleanedCode."))
            }

            val recipientId = indexSnap.getString("userId")?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalStateException("Friend profile is incomplete."))
            if (recipientId == uid) {
                return Result.failure(IllegalStateException("You cannot add yourself as a friend."))
            }

            val recipientName = (indexSnap.getString("displayName") ?: "Player").take(60)
            val friendshipId = friendshipDocId(uid, recipientId)
            val friendshipSnap = db.collection("friendships").document(friendshipId).get().await()
            if (friendshipSnap.exists()) {
                val status = friendshipSnap.getString("status")
                if (status == "ACTIVE") {
                    return Result.failure(IllegalStateException("You are already friends with $recipientName."))
                }
                if (status == "BLOCKED") {
                    return Result.failure(IllegalStateException("Unable to send friend request to this player."))
                }
            }

            val senderSnap = db.collection("users").document(uid).get().await()
            val senderName = (senderSnap.getString("displayName") ?: deriveDisplayName()).take(60)
            val senderCode = (senderSnap.getString("friendCode") ?: deriveFriendCode(uid)).take(20)

            val requestId = "fr_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val requestRef = db.collection("friend_requests").document(requestId)
            path = requestRef.path
            requestRef.set(
                mapOf(
                    "participantIds" to listOf(uid, recipientId),
                    "senderId" to uid,
                    "senderName" to senderName,
                    "senderCode" to senderCode,
                    "recipientId" to recipientId,
                    "recipientName" to recipientName,
                    "recipientCode" to cleanedCode,
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun respondToFriendRequest(requestId: String, accept: Boolean): Result<Unit> {
        var path = "friend_requests/$requestId"
        return try {
            val uid = requireUserId()
            val reqRef = db.collection("friend_requests").document(requestId)
            val snap = reqRef.get().await()
            if (!snap.exists()) return Result.failure(IllegalStateException("Friend request not found."))
            if (snap.getString("recipientId") != uid) {
                return Result.failure(IllegalStateException("Only the recipient can respond to this request."))
            }
            if (snap.getString("status") != "PENDING") {
                return Result.failure(IllegalStateException("This request has already been handled."))
            }

            val senderId = snap.getString("senderId").orEmpty()
            val senderName = snap.getString("senderName").orEmpty().ifBlank { "Player" }
            val senderCode = snap.getString("senderCode").orEmpty()
            val recipientName = snap.getString("recipientName").orEmpty().ifBlank { deriveDisplayName() }
            val recipientCode = snap.getString("recipientCode").orEmpty().ifBlank { deriveFriendCode(uid) }

            reqRef.update(
                mapOf(
                    "status" to if (accept) "ACCEPTED" else "DECLINED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (accept && senderId.isNotBlank()) {
                val friendshipId = friendshipDocId(uid, senderId)
                val friendshipRef = db.collection("friendships").document(friendshipId)
                path = friendshipRef.path
                val existingFriendship = friendshipRef.get().await()
                if (!existingFriendship.exists()) {
                    friendshipRef.set(
                        mapOf(
                            "memberIds" to listOf(senderId, uid).sorted(),
                            "memberNames" to mapOf(senderId to senderName, uid to recipientName),
                            "memberCodes" to mapOf(senderId to senderCode, uid to recipientCode),
                            "status" to "ACTIVE",
                            "blockedBy" to null,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    friendshipRef.update(
                        mapOf(
                            "status" to "ACTIVE",
                            "blockedBy" to null,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun blockFriend(friendId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val friendshipId = friendshipDocId(uid, friendId)
        val friendshipRef = db.collection("friendships").document(friendshipId)
        return try {
            friendshipRef.update(
                mapOf(
                    "status" to "BLOCKED",
                    "blockedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, friendshipRef.path)
            Result.failure(e)
        }
    }

    override suspend fun sendFriendMessage(friendshipId: String, text: String): Result<Unit> {
        var path = "friendships/$friendshipId/messages"
        return try {
            val uid = requireUserId()
            val cleaned = text.trim()
            if (cleaned.isEmpty()) return Result.failure(IllegalStateException("Message cannot be empty."))
            if (cleaned.length > 500) return Result.failure(IllegalStateException("Message is too long (max 500 characters)."))

            val userSnap = db.collection("users").document(uid).get().await()
            val senderName = (userSnap.getString("displayName") ?: deriveDisplayName()).take(60)
            val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val msgRef = db.collection("friendships").document(friendshipId).collection("messages").document(msgId)
            path = msgRef.path

            msgRef.set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to senderName,
                    "text" to cleaned,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private fun friendshipDocId(uidA: String, uidB: String): String =
        listOf(uidA, uidB).sorted().joinToString("_")

    private suspend fun recordTradeHistory(
        participantIds: List<String>,
        sellerId: String,
        buyerId: String?,
        offeredCardId: String,
        wantedCardId: String?,
        wantedCoins: Long?,
        outcome: String
    ) {
        val historyId = "th_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        db.collection("trade_history").document(historyId).set(
            mapOf(
                "participantIds" to participantIds,
                "sellerId" to sellerId,
                "buyerId" to buyerId,
                "offeredCardId" to offeredCardId,
                "wantedCardId" to wantedCardId,
                "wantedCoins" to wantedCoins,
                "outcome" to outcome,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private fun pickCardForPack(
        catalog: List<HorrorCard>,
        packTier: PackTier,
        rarePlusOnly: Boolean
    ): HorrorCard {
        val rarity = when {
            rarePlusOnly -> rollRarePlusRarity()
            else -> rollFromMap(AppConfig.dropRatesForPack(packTier.id))
        }
        val exactPool = catalog.filter { it.rarity == rarity }
        val candidatePool = if (exactPool.isNotEmpty()) {
            exactPool
        } else if (rarePlusOnly) {
            catalog.filter { it.rarity.rank >= Rarity.RARE.rank }.ifEmpty { catalog }
        } else {
            catalog
        }
        return pickWeightedCard(candidatePool, packTier)
    }

    private fun pickWeightedCard(pool: List<HorrorCard>, packTier: PackTier): HorrorCard {
        if (pool.size <= 1) return pool.first()
        val weights = pool.map { card ->
            when (packTier) {
                PackTier.FOUND_FOOTAGE ->
                    if (card.category == com.example.model.CardCategory.ORIGINAL) 3.5 else 1.0
                PackTier.OLD_WORLD_FOLIO ->
                    if (card.category == com.example.model.CardCategory.PUBLIC_DOMAIN ||
                        card.category == com.example.model.CardCategory.FOLKLORE
                    ) 3.5 else 1.0
                PackTier.GRAVEYARD_SHIFT -> {
                    val combatScore = card.power + card.health + card.speed
                    (combatScore / 120.0).coerceAtLeast(0.6)
                }
                else -> 1.0
            }
        }
        val total = weights.sum()
        if (total <= 0.0) return pool[random.nextInt(pool.size)]
        var roll = random.nextDouble(0.0, total)
        for (i in pool.indices) {
            roll -= weights[i]
            if (roll <= 0.0) return pool[i]
        }
        return pool.last()
    }

    private fun rollFromMap(rates: Map<Rarity, Double>): Rarity {
        val total = rates.values.sum()
        val roll = random.nextDouble(0.0, total.coerceAtLeast(1.0))
        var cumulative = 0.0
        for (rarity in Rarity.entries) {
            cumulative += rates[rarity] ?: 0.0
            if (roll < cumulative) return rarity
        }
        return Rarity.COMMON
    }

    private fun rollRarePlusRarity(): Rarity {
        val rareWeight = Rarity.RARE.dropRatePercent
        val ultraWeight = Rarity.ULTRA_RARE.dropRatePercent
        val legendaryWeight = Rarity.LEGENDARY.dropRatePercent
        val total = rareWeight + ultraWeight + legendaryWeight
        val roll = random.nextDouble(0.0, total)
        return when {
            roll < rareWeight -> Rarity.RARE
            roll < rareWeight + ultraWeight -> Rarity.ULTRA_RARE
            else -> Rarity.LEGENDARY
        }
    }

    private fun logStreamError(error: Throwable, operation: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
    }
}
