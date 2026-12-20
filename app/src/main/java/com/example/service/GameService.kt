package com.example.service

import com.example.config.AppConfig
import com.example.data.CardRoster
import com.example.model.BattleMatch
import com.example.model.BattleRoundResult
import com.example.model.BattleSummary
import com.example.model.BotDifficulty
import com.example.model.BulkBurnSummary
import com.example.model.FirestoreBattleMatchDoc
import com.example.model.FirestoreCardDoc
import com.example.model.FirestoreFriendRequestDoc
import com.example.model.FirestoreFriendshipDoc
import com.example.model.FirestoreOwnedCardDoc
import com.example.model.FirestoreTradeHistoryDoc
import com.example.model.FirestoreTradeListingDoc
import com.example.model.FirestoreUserDoc
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.HorrorCard
import com.example.model.PackTier
import com.example.model.PlayerProfile
import com.example.model.PulledCard
import com.example.model.Rarity
import com.example.model.RoundOutcome
import com.example.model.StatCategory
import com.example.model.TRADE_REQUEST_NO_OFFER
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
    fun observeWaitingMatches(): Flow<List<BattleMatch>>
    fun observeMatch(matchId: String): Flow<BattleMatch?>

    suspend fun openPack(
        packTier: PackTier,
        catalog: List<HorrorCard>,
        useFreePack: Boolean = false,
        useTimedFreePack: Boolean = false
    ): Result<List<PulledCard>>
    suspend fun sacrificeDuplicate(cardId: String, catalog: List<HorrorCard>): Result<Int>
    suspend fun bulkSacrificeDuplicates(cardIds: Set<String>, catalog: List<HorrorCard>): Result<BulkBurnSummary>
    suspend fun claimDailyLoginBonus(): Result<Int>
    suspend fun claimFriendMilestoneReward(): Result<Int>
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
    suspend fun sendFriendRequest(friendCode: String): Result<Unit>
    suspend fun respondToFriendRequest(requestId: String, accept: Boolean): Result<Unit>
    suspend fun blockFriend(friendId: String): Result<Unit>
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

    private suspend fun allocateUniqueFriendCode(uid: String, preferred: String? = null): String {
        val candidateClean = preferred?.trim()?.uppercase()?.takeIf { it.length in 4..20 }
        if (candidateClean != null) {
            val snap = db.collection("friend_code_index").document(candidateClean).get().await()
            if (!snap.exists() || snap.getString("userId") == uid) {
                return candidateClean
            }
        }
        val uidBase = uid.replace(Regex("[^A-Za-z0-9]"), "").uppercase().take(4).padEnd(4, '0')
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        repeat(8) { attempt ->
            val code = if (attempt == 0) {
                "CRYPT-$uidBase"
            } else {
                val tail = buildString(6) {
                    repeat(6) { append(alphabet[random.nextInt(alphabet.length)]) }
                }
                "CRYPT-$tail"
            }
            val snap = db.collection("friend_code_index").document(code).get().await()
            if (!snap.exists() || snap.getString("userId") == uid) {
                return code
            }
        }
        return "CRYPT-${UUID.randomUUID().toString().replace("-", "").uppercase().take(8)}"
    }

    private suspend fun registerFriendCodeIndex(uid: String, friendCode: String, displayName: String) {
        val indexRef = db.collection("friend_code_index").document(friendCode)
        val indexSnap = indexRef.get().await()
        if (!indexSnap.exists() || indexSnap.getString("userId") == uid) {
            indexRef.set(
                mapOf(
                    "userId" to uid,
                    "friendCode" to friendCode,
                    "displayName" to displayName.take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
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
            if (!snap.exists()) {
                val displayName = deriveDisplayName()
                val uniqueCode = allocateUniqueFriendCode(uid)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "friendCode" to uniqueCode,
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
                registerFriendCodeIndex(uid, uniqueCode, displayName)
            } else {
                val existingName = (snap.getString("displayName")?.takeIf { it.isNotBlank() } ?: deriveDisplayName()).take(60)
                val existingCode = snap.getString("friendCode")?.trim()?.uppercase()?.takeIf { it.length in 4..20 }
                val resolvedCode = allocateUniqueFriendCode(uid, existingCode)
                val updates = mutableMapOf<String, Any>()
                if (!snap.contains("freePacks")) {
                    updates["freePacks"] = AppConfig.STARTING_FREE_PACKS.toLong()
                }
                if (resolvedCode != existingCode) {
                    updates["friendCode"] = resolvedCode
                }
                if (updates.isNotEmpty()) {
                    updates["updatedAt"] = FieldValue.serverTimestamp()
                    docRef.update(updates).await()
                }
                registerFriendCodeIndex(uid, resolvedCode, existingName)
            }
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
                        lastTimedPackClaimAtMs = doc?.lastTimedPackClaimAt?.toDate()?.time,
                        friendMilestoneClaimed = doc?.friendMilestoneClaimed == true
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
                        if (remote.slug in CardRoster.legacyIdAliases || remote.id in CardRoster.legacyIdAliases) {
                            return@forEach
                        }
                        val canonical = mergedBySlug[remote.slug]
                        if (canonical != null) {
                            // Keep authoritative #1-#130 number, name, rarity, category, stats, and bundled artResId;
                            // still allow remote catalog entries to supply updated image URLs or custom lore.
                            mergedBySlug[remote.slug] = canonical.copy(
                                imageUrl = remote.imageUrl.ifBlank { canonical.imageUrl },
                                lore = if (canonical.lore.startsWith("A haunting presence known as") && remote.lore.isNotBlank()) {
                                    remote.lore
                                } else {
                                    canonical.lore
                                },
                                artResId = canonical.artResId ?: remote.artResId
                            )
                        } else {
                            mergedBySlug[remote.slug] = remote
                        }
                    }
                    mergedBySlug.values
                        .sortedWith(
                            compareBy<HorrorCard> { if (it.cardNumber > 0) it.cardNumber else Int.MAX_VALUE }
                                .thenBy { it.name }
                        )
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
        val outgoingFlow = db.collection(colPath)
            .whereEqualTo("status", "ACTIVE")
            .whereEqualTo("sellerId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreTradeListingDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
        val incomingFlow = db.collection(colPath)
            .whereEqualTo("status", "ACTIVE")
            .whereEqualTo("targetFriendId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreTradeListingDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
        emitAll(
            combine(outgoingFlow, incomingFlow) { outgoing, incoming ->
                (outgoing + incoming)
                    .distinctBy { it.id }
                    .map { doc ->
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
                    }.sortedByDescending { it.createdAt }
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
                        val otherId = doc.memberIds.firstOrNull { it != uid } ?: return@mapNotNull null
                        FriendProfile(
                            id = otherId,
                            name = doc.memberNames[otherId].orEmpty().ifBlank { "Collector" },
                            friendCode = doc.memberCodes[otherId].orEmpty(),
                            status = doc.status,
                            blockedBy = doc.blockedBy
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
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreFriendRequestDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .filter { it.status == "PENDING" }
                        .map { doc ->
                            FriendRequest(
                                id = doc.id,
                                senderId = doc.senderId,
                                senderName = doc.senderName.ifBlank { "Collector" },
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

    override suspend fun bulkSacrificeDuplicates(
        cardIds: Set<String>,
        catalog: List<HorrorCard>
    ): Result<BulkBurnSummary> {
        var path = "users/$currentUserId/collection"
        return try {
            val uid = requireUserId()
            if (cardIds.isEmpty()) {
                return Result.failure(IllegalStateException("Select at least one duplicate card to burn."))
            }
            val catalogById = catalog.associateBy { it.id }
            val userRef = db.collection("users").document(uid)
            val colRef = userRef.collection("collection")
            path = colRef.path

            val colSnap = colRef.get().await()
            val burnTargets = mutableListOf<Triple<String, Int, Int>>() // cardId, burnCount, shardGain
            for (doc in colSnap.documents) {
                val cardId = doc.getString("cardId")?.takeIf { it.isNotBlank() } ?: doc.id
                if (cardId !in cardIds) continue
                val card = catalogById[cardId] ?: continue
                val qty = (doc.getLong("quantity") ?: 0L).toInt()
                if (qty <= 1) continue
                val burnCount = qty - 1
                burnTargets.add(Triple(cardId, burnCount, burnCount * card.rarity.burnValue))
            }

            if (burnTargets.isEmpty()) {
                return Result.failure(IllegalStateException("No duplicate copies available to burn in this selection."))
            }

            val totalBurned = burnTargets.sumOf { it.second }
            val totalShards = burnTargets.sumOf { it.third }

            // Commit in safe chunks (Firestore max 500 ops/batch) keeping 1 copy of every card
            burnTargets.chunked(400).forEach { chunk ->
                val batch = db.batch()
                for ((cardId, _, _) in chunk) {
                    batch.update(
                        colRef.document(cardId),
                        mapOf(
                            "quantity" to 1L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }

            val userSnap = userRef.get().await()
            val currentShards = userSnap.getLong("shards") ?: 0L
            userRef.update(
                mapOf(
                    "shards" to (currentShards + totalShards.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(BulkBurnSummary(cardsBurned = totalBurned, shardsEarned = totalShards))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun claimFriendMilestoneReward(): Result<Int> {
        var path = "users/$currentUserId"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val reward = AppConfig.FRIEND_MILESTONE_REWARD_COINS
            val friendshipsSnap = db.collection("friendships")
                .whereArrayContains("memberIds", uid)
                .get()
                .await()
            val activeFriendCount = friendshipsSnap.documents.count { it.getString("status") == "ACTIVE" }
            if (activeFriendCount < AppConfig.FRIEND_MILESTONE_TARGET) {
                val needed = AppConfig.FRIEND_MILESTONE_TARGET - activeFriendCount
                return Result.failure(
                    IllegalStateException("Add $needed more friend${if (needed == 1) "" else "s"} to unlock this reward.")
                )
            }

            db.runTransaction { tx ->
                val txSnap = tx.get(userRef)
                if (txSnap.getBoolean("friendMilestoneClaimed") == true) {
                    throw IllegalStateException("Friend milestone reward already claimed.")
                }
                val currentCoins = txSnap.getLong("coins") ?: 0L
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to (currentCoins + reward.toLong()),
                        "friendMilestoneClaimed" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(reward)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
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
            val isCardRequest = offeredCardId == TRADE_REQUEST_NO_OFFER
            if (isCardRequest && wantedCardId.isNullOrBlank()) {
                return Result.failure(IllegalStateException("Choose the missing card you want to ask your friend for."))
            }
            if (!isCardRequest && wantedCardId.isNullOrBlank() && (wantedCoins == null || wantedCoins <= 0)) {
                return Result.failure(IllegalStateException("Specify a card or coin amount wanted in return."))
            }

            val userRef = db.collection("users").document(uid)
            var escrowedCardRef: com.google.firebase.firestore.DocumentReference? = null
            var escrowedQty = 0
            if (!isCardRequest) {
                val cardRef = userRef.collection("collection").document(offeredCardId)
                val cardSnap = cardRef.get().await()
                val qty = (cardSnap.getLong("quantity") ?: 0L).toInt()
                if (qty <= 1) {
                    return Result.failure(IllegalStateException("You can only trade duplicate cards (keep at least 1 copy)."))
                }
                escrowedCardRef = cardRef
                escrowedQty = qty
            }

            val userSnap = userRef.get().await()
            val sellerName = (userSnap.getString("displayName") ?: deriveDisplayName()).take(60)
            val sellerCode = (userSnap.getString("friendCode") ?: deriveFriendCode(uid)).take(20)
            val cleanedTarget = targetFriendCode?.trim()?.uppercase()?.take(30)?.takeIf { it.isNotEmpty() }
                ?: return Result.failure(IllegalStateException("Choose an accepted friend to trade with. Only friends can trade."))
            if (cleanedTarget == sellerCode.uppercase()) {
                return Result.failure(IllegalStateException("You cannot send a trade to yourself."))
            }

            val indexSnap = db.collection("friend_code_index").document(cleanedTarget).get().await()
            val targetFriendId = indexSnap.getString("userId")
                ?: return Result.failure(IllegalStateException("Friend code $cleanedTarget was not found."))
            if (targetFriendId == uid) {
                return Result.failure(IllegalStateException("You cannot send a trade to yourself."))
            }

            val fId = friendshipIdFor(uid, targetFriendId)
            val friendshipSnap = db.collection("friendships").document(fId).get().await()
            if (!friendshipSnap.exists() || friendshipSnap.getString("status") != "ACTIVE") {
                return Result.failure(IllegalStateException("Only accepted friends can trade. Add them on the Friends tab first."))
            }

            val expiresAtDate = Date(System.currentTimeMillis() + 7L * 24L * 60L * 60L * 1000L)
            val listingId = "tr_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val listingRef = db.collection("trade_listings").document(listingId)
            path = listingRef.path

            val payload = mapOf<String, Any?>(
                "sellerId" to uid,
                "sellerName" to sellerName,
                "sellerCode" to sellerCode,
                "offeredCardId" to offeredCardId,
                "wantedCardId" to wantedCardId?.takeIf { it.isNotBlank() },
                "wantedCoins" to if (isCardRequest) null else wantedCoins?.toLong(),
                "targetFriendCode" to cleanedTarget,
                "targetFriendId" to targetFriendId,
                "friendshipId" to fId,
                "expiresAt" to Timestamp(expiresAtDate),
                "status" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            // Escrow duplicate card when offering a swap; pure card requests require no upfront card.
            if (escrowedCardRef != null) {
                escrowedCardRef.update(
                    mapOf(
                        "quantity" to (escrowedQty - 1).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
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
                    expiresAt = expiresAtDate.time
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

            listingRef.update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (offeredCardId != TRADE_REQUEST_NO_OFFER) {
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
            }

            val historyId = "th_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            db.collection("trade_history").document(historyId).set(
                mapOf<String, Any?>(
                    "participantIds" to listOfNotNull(uid, snap.getString("targetFriendId")).distinct(),
                    "sellerId" to uid,
                    "buyerId" to null,
                    "offeredCardId" to offeredCardId,
                    "wantedCardId" to snap.getString("wantedCardId"),
                    "wantedCoins" to snap.getLong("wantedCoins"),
                    "outcome" to "CANCELLED",
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
            ).await()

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

            if (offeredCardId != TRADE_REQUEST_NO_OFFER) {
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
            }

            val historyId = "th_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            db.collection("trade_history").document(historyId).set(
                mapOf<String, Any?>(
                    "participantIds" to listOf(sellerId, uid).distinct(),
                    "sellerId" to sellerId,
                    "buyerId" to uid,
                    "offeredCardId" to offeredCardId,
                    "wantedCardId" to wantedCardId,
                    "wantedCoins" to wantedCoins?.toLong(),
                    "outcome" to "COMPLETED",
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
            ).await()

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
                    createdAt = snap.getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis(),
                    expiresAt = snap.getTimestamp("expiresAt")?.toDate()?.time ?: 0L
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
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

    private fun friendshipIdFor(uidA: String, uidB: String): String =
        listOf(uidA, uidB).sorted().joinToString("_")

    override suspend fun sendFriendRequest(friendCode: String): Result<Unit> {
        var path = "friend_requests"
        return try {
            val uid = requireUserId()
            val cleanedCode = friendCode.trim().uppercase()
            if (cleanedCode.isBlank()) {
                return Result.failure(IllegalArgumentException("Enter a friend code."))
            }

            val indexRef = db.collection("friend_code_index").document(cleanedCode)
            path = indexRef.path
            val indexSnap = indexRef.get().await()
            val recipientId = indexSnap.getString("userId")
                ?: return Result.failure(IllegalStateException("Friend code not found."))
            if (recipientId == uid) {
                return Result.failure(IllegalStateException("You cannot add your own friend code."))
            }

            val mySnap = db.collection("users").document(uid).get().await()
            val myName = (mySnap.getString("displayName") ?: deriveDisplayName()).take(60)
            val myCode = (mySnap.getString("friendCode") ?: deriveFriendCode(uid)).take(20)
            val recipientName = (indexSnap.getString("displayName") ?: "Collector").take(60)

            val requestId = "fr_${friendshipIdFor(uid, recipientId)}"
            val reqRef = db.collection("friend_requests").document(requestId)
            path = reqRef.path
            reqRef.set(
                mapOf(
                    "participantIds" to listOf(uid, recipientId),
                    "senderId" to uid,
                    "senderName" to myName,
                    "senderCode" to myCode,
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
            val reqSnap = reqRef.get().await()
            val senderId = reqSnap.getString("senderId")
                ?: return Result.failure(IllegalStateException("Friend request not found."))
            val senderName = (reqSnap.getString("senderName") ?: "Collector").take(60)
            val senderCode = (reqSnap.getString("senderCode") ?: "").take(20)
            val recipientName = (reqSnap.getString("recipientName") ?: deriveDisplayName()).take(60)
            val recipientCode = (reqSnap.getString("recipientCode") ?: deriveFriendCode(uid)).take(20)

            reqRef.update(
                mapOf(
                    "status" to if (accept) "ACCEPTED" else "DECLINED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (accept) {
                val fId = friendshipIdFor(uid, senderId)
                val friendRef = db.collection("friendships").document(fId)
                path = friendRef.path
                friendRef.set(
                    mapOf(
                        "memberIds" to listOf(uid, senderId).sorted(),
                        "memberNames" to mapOf(uid to recipientName, senderId to senderName),
                        "memberCodes" to mapOf(uid to recipientCode, senderId to senderCode),
                        "status" to "ACTIVE",
                        "blockedBy" to null,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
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
        val fId = friendshipIdFor(uid, friendId)
        val path = "friendships/$fId"
        return try {
            db.collection("friendships").document(fId).update(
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
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
