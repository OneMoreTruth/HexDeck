package com.example.service

import com.example.config.AppConfig
import com.example.data.CardRoster
import com.example.model.AccountProgression
import com.example.model.BattleHandCard
import com.example.model.BattleMatch
import com.example.model.BattleRoundResult
import com.example.model.BattleSummary
import com.example.model.BotBattleSetup
import com.example.model.BotDifficulty
import com.example.model.BulkBurnSummary
import com.example.model.ChallengeMetric
import com.example.model.FirestoreBattleMatchDoc
import com.example.model.FirestoreCardDoc
import com.example.model.FirestoreFriendBinderDoc
import com.example.model.FirestoreFriendGiftDoc
import com.example.model.FirestoreFriendRequestDoc
import com.example.model.FirestoreFriendshipDoc
import com.example.model.FirestoreOwnedCardDoc
import com.example.model.FirestoreTradeHistoryDoc
import com.example.model.FirestoreTradeListingDoc
import com.example.model.FirestoreUserDoc
import com.example.model.FirestoreWishlistCardDoc
import com.example.model.FriendBinderSnapshot
import com.example.model.FriendGift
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
import com.example.model.XpRewardOutcome
import com.example.model.currentUtcGiftDayKey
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

data class PackOpenOutcome(
    val pulls: List<PulledCard>,
    val xpOutcome: XpRewardOutcome
)

data class TradeActionOutcome(
    val listing: TradeListing,
    val xpOutcome: XpRewardOutcome
)

data class SingleBurnOutcome(
    val shardsEarned: Int,
    val xpOutcome: XpRewardOutcome
)

data class BulkBurnOutcome(
    val summary: BulkBurnSummary,
    val xpOutcome: XpRewardOutcome
)

data class DailyBonusOutcome(
    val dayNumber: Int,
    val rewardTitle: String,
    val coinsEarned: Int,
    val shardsEarned: Int = 0,
    val freePacksEarned: Int = 0,
    val xpOutcome: XpRewardOutcome
)

data class GiftSendOutcome(
    val gift: FriendGift,
    val xpOutcome: XpRewardOutcome
)

data class GiftClaimOutcome(
    val gift: FriendGift,
    val discoveredNewCard: Boolean,
    val xpOutcome: XpRewardOutcome?
)

/**
 * Clean backend abstraction for all CryptDeck operations.
 * Backed by Cloud Firestore (named enterprise database) and gated strictly behind Google Sign-In.
 */
interface GameService {
    suspend fun ensureInitialized(): Result<Unit>
    fun observePlayer(): Flow<PlayerProfile>
    fun observeCatalog(): Flow<List<HorrorCard>>
    fun observeCollection(): Flow<Map<String, Int>>
    fun observeWishlist(): Flow<Set<String>>
    fun observeFriendBinder(friendId: String): Flow<FriendBinderSnapshot>
    suspend fun getFriendBinderSnapshot(friendId: String): Result<FriendBinderSnapshot>
    fun observeActiveTrades(): Flow<List<TradeListing>>
    fun observeFriendGifts(): Flow<List<FriendGift>>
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
    ): Result<PackOpenOutcome>
    suspend fun sacrificeDuplicate(cardId: String, catalog: List<HorrorCard>): Result<SingleBurnOutcome>
    suspend fun bulkSacrificeDuplicates(cardIds: Set<String>, catalog: List<HorrorCard>): Result<BulkBurnOutcome>
    suspend fun claimDailyLoginBonus(): Result<DailyBonusOutcome>
    suspend fun claimFriendMilestoneReward(): Result<Int>
    suspend fun claimChallenge(
        challengeId: String,
        ownedUniqueCount: Int,
        activeFriendsCount: Int
    ): Result<XpRewardOutcome>
    suspend fun prepareBotBattle(
        playerCardIds: List<String>,
        catalog: List<HorrorCard>,
        difficulty: BotDifficulty = BotDifficulty.HUNTER
    ): Result<BotBattleSetup>
    suspend fun recordBattleOutcome(
        isVictory: Boolean,
        isDraw: Boolean = false,
        coinsAwarded: Int
    ): Result<XpRewardOutcome>
    suspend fun findOrCreatePublicMatch(
        playerCardIds: List<String>
    ): Result<BattleMatch>
    suspend fun createFriendMatch(playerCardIds: List<String>): Result<BattleMatch>
    suspend fun joinMatchById(
        matchId: String,
        playerCardIds: List<String>
    ): Result<BattleMatch>
    suspend fun joinFriendMatchByCode(
        roomCode: String,
        playerCardIds: List<String>
    ): Result<BattleMatch>
    suspend fun submitPvpMove(
        matchId: String,
        cardId: String
    ): Result<BattleMatch>
    suspend fun cancelBattleMatch(matchId: String): Result<Unit>
    suspend fun createTradeListing(
        offeredCardId: String,
        wantedCardId: String?,
        wantedCoins: Int?,
        targetFriendCode: String?
    ): Result<TradeActionOutcome>
    suspend fun cancelTradeListing(listingId: String): Result<Unit>
    suspend fun declineTradeListing(listingId: String): Result<Unit>
    suspend fun acceptTrade(listingId: String): Result<TradeActionOutcome>
    suspend fun sendCardGift(friendId: String, cardId: String, message: String? = null): Result<GiftSendOutcome>
    suspend fun sendCoinGift(friendId: String, coins: Int, message: String? = null): Result<GiftSendOutcome>
    suspend fun claimFriendGift(giftId: String): Result<GiftClaimOutcome>
    suspend fun cancelFriendGift(giftId: String): Result<Unit>
    suspend fun toggleWishlist(cardId: String, currentlyWishlisted: Boolean): Result<Boolean>
    suspend fun syncMyFriendBinder(collection: Map<String, Int>, wishlist: Set<String>): Result<Unit>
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
                    "xp" to 0L,
                    "level" to 1L,
                    "tradesCompleted" to 0L,
                    "cardsBurned" to 0L,
                    "claimedChallengeIds" to emptyList<String>(),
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
                    val xp = (doc?.xp ?: 0L).toInt().coerceAtLeast(0)
                    val derivedLevel = AccountProgression.snapshotFromXp(xp).level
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
                        friendMilestoneClaimed = doc?.friendMilestoneClaimed == true,
                        xp = xp,
                        level = maxOf((doc?.level ?: 1L).toInt(), derivedLevel),
                        tradesCompleted = (doc?.tradesCompleted ?: 0L).toInt().coerceAtLeast(0),
                        cardsBurned = (doc?.cardsBurned ?: 0L).toInt().coerceAtLeast(0),
                        claimedChallengeIds = doc?.claimedChallengeIds.orEmpty(),
                        giftDayKey = doc?.giftDayKey,
                        dailyCardsGifted = (doc?.dailyCardsGifted ?: 0L).toInt().coerceAtLeast(0),
                        dailyCoinsGifted = (doc?.dailyCoinsGifted ?: 0L).toInt().coerceAtLeast(0),
                        dailyLoginDayKey = doc?.dailyLoginDayKey,
                        dailyLoginStreak = (doc?.dailyLoginStreak ?: 0L).toInt().coerceIn(0, com.example.model.DailyLoginSchedule.CYCLE_LENGTH)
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

    override fun observeWishlist(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val colPath = "users/$uid/wishlist"
        emitAll(
            db.collection("users").document(uid).collection("wishlist")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreWishlistCardDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .mapNotNull { doc -> doc.cardId.ifBlank { doc.docId }.takeIf { it.isNotBlank() } }
                        .toSet()
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, colPath, uid)
                    throw error
                }
        )
    }

    private suspend fun ensureCanonicalFriendship(uid: String, friendId: String) {
        val canonicalId = friendshipIdFor(uid, friendId)
        try {
            val canonicalRef = db.collection("friendships").document(canonicalId)
            val canonicalSnap = canonicalRef.get().await()
            if (canonicalSnap.exists() && canonicalSnap.getString("status") == "ACTIVE") return

            val myFriendships = db.collection("friendships")
                .whereArrayContains("memberIds", uid)
                .get()
                .await()
            val legacyDoc = myFriendships.documents.firstOrNull { doc ->
                val members = (doc.get("memberIds") as? List<*>)?.filterIsInstance<String>().orEmpty()
                doc.getString("status") == "ACTIVE" && friendId in members
            } ?: return

            if (legacyDoc.id != canonicalId) {
                val names = (legacyDoc.get("memberNames") as? Map<*, *>)
                    ?.entries
                    ?.mapNotNull { (k, v) -> if (k is String && v is String) k to v else null }
                    ?.toMap()
                    ?: emptyMap()
                val codes = (legacyDoc.get("memberCodes") as? Map<*, *>)
                    ?.entries
                    ?.mapNotNull { (k, v) -> if (k is String && v is String) k to v else null }
                    ?.toMap()
                    ?: emptyMap()
                canonicalRef.set(
                    mapOf(
                        "memberIds" to listOf(uid, friendId).sorted(),
                        "memberNames" to names,
                        "memberCodes" to codes,
                        "status" to "ACTIVE",
                        "blockedBy" to null,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort legacy friendship self-heal; main single-doc listener proceeds either way.
        }
    }

    override fun observeFriendBinder(friendId: String): Flow<FriendBinderSnapshot> = flow {
        val uid = requireUserId()
        val cleanFriendId = friendId.trim()
        require(cleanFriendId.isNotBlank() && cleanFriendId != uid) { "Invalid friend ID." }
        ensureCanonicalFriendship(uid, cleanFriendId)
        val docPath = "friend_binders/$cleanFriendId"
        emitAll(
            db.collection("friend_binders").document(cleanFriendId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        FriendBinderSnapshot(
                            collection = emptyMap(),
                            wishlist = emptySet(),
                            isSynced = false
                        )
                    } else {
                        val doc = snapshot.toObject(
                            FirestoreFriendBinderDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                        val cards = doc?.cards
                            ?.filterValues { it > 0L }
                            ?.mapValues { it.value.toInt() }
                            ?: emptyMap()
                        val wish = doc?.wishlist
                            ?.filter { it.isNotBlank() }
                            ?.toSet()
                            ?: emptySet()
                        FriendBinderSnapshot(
                            collection = cards,
                            wishlist = wish,
                            isSynced = true
                        )
                    }
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, docPath, uid)
                    throw error
                }
        )
    }

    override suspend fun getFriendBinderSnapshot(friendId: String): Result<FriendBinderSnapshot> {
        val cleanFriendId = friendId.trim()
        var path = "friend_binders/$cleanFriendId"
        return try {
            val uid = requireUserId()
            if (cleanFriendId.isBlank() || cleanFriendId == uid) {
                return Result.failure(IllegalArgumentException("Invalid friend ID."))
            }
            ensureCanonicalFriendship(uid, cleanFriendId)
            val snapshot = db.collection("friend_binders").document(cleanFriendId).get().await()
            if (!snapshot.exists()) {
                Result.success(FriendBinderSnapshot(isSynced = false))
            } else {
                val doc = snapshot.toObject(
                    FirestoreFriendBinderDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                val cards = doc?.cards
                    ?.filterValues { it > 0L }
                    ?.mapValues { it.value.toInt() }
                    ?: emptyMap()
                val wish = doc?.wishlist
                    ?.filter { it.isNotBlank() }
                    ?.toSet()
                    ?: emptySet()
                Result.success(FriendBinderSnapshot(collection = cards, wishlist = wish, isSynced = true))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    override suspend fun syncMyFriendBinder(
        collection: Map<String, Int>,
        wishlist: Set<String>
    ): Result<Unit> {
        var path = "friend_binders/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("friend_binders").document(uid)
            path = ref.path
            val idRegex = Regex("^[a-zA-Z0-9_-]{1,128}$")
            val sanitizedCards = collection.entries
                .filter { (cardId, qty) -> qty > 0 && cardId.matches(idRegex) }
                .take(300)
                .associate { (cardId, qty) -> cardId to qty.toLong() }
            val sanitizedWishlist = wishlist
                .filter { it.matches(idRegex) }
                .sorted()
                .take(300)
            ref.set(
                mapOf(
                    "userId" to uid,
                    "cards" to sanitizedCards,
                    "wishlist" to sanitizedWishlist,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun toggleWishlist(cardId: String, currentlyWishlisted: Boolean): Result<Boolean> {
        val cleanId = cardId.trim()
        if (!cleanId.matches(Regex("^[a-zA-Z0-9_-]{1,128}$"))) {
            return Result.failure(IllegalArgumentException("Invalid card ID."))
        }
        var path = "users/unknown/wishlist/$cleanId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("wishlist").document(cleanId)
            path = ref.path
            if (currentlyWishlisted) {
                ref.delete().await()
                Result.success(false)
            } else {
                ref.set(
                    mapOf(
                        "cardId" to cleanId,
                        "addedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlyWishlisted) OperationType.DELETE else OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override fun observeActiveTrades(): Flow<List<TradeListing>> = flow {
        val uid = requireUserId()
        val colPath = "trade_listings"
        val outgoingFlow = db.collection(colPath)
            .whereEqualTo("sellerId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreTradeListingDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
        val incomingFlow = db.collection(colPath)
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
                val activeOutgoing = outgoing.filter { it.status == "ACTIVE" || it.status == "DECLINED" }
                val activeIncoming = incoming.filter { it.status == "ACTIVE" }
                (activeOutgoing + activeIncoming)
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

    override fun observeFriendGifts(): Flow<List<FriendGift>> = flow {
        val uid = requireUserId()
        val colPath = "friend_gifts"
        val incomingFlow = db.collection(colPath)
            .whereEqualTo("recipientId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreFriendGiftDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
        val outgoingFlow = db.collection(colPath)
            .whereEqualTo("senderId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreFriendGiftDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
        emitAll(
            combine(incomingFlow, outgoingFlow) { incoming, outgoing ->
                (incoming + outgoing)
                    .distinctBy { it.id }
                    .filter { it.status == "PENDING" }
                    .map { doc ->
                        FriendGift(
                            id = doc.id,
                            senderId = doc.senderId,
                            senderName = doc.senderName.ifBlank { "Collector" },
                            senderCode = doc.senderCode,
                            recipientId = doc.recipientId,
                            recipientName = doc.recipientName.ifBlank { "Collector" },
                            recipientCode = doc.recipientCode,
                            giftType = doc.giftType,
                            cardId = doc.cardId,
                            coins = doc.coins?.toInt(),
                            message = doc.message,
                            status = doc.status,
                            isMine = doc.senderId == uid,
                            createdAt = doc.createdAt?.toDate()?.time ?: 0L
                        )
                    }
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
                        val otherId = doc.memberIds.firstOrNull { it != uid } ?: return@mapNotNull null
                        FriendProfile(
                            id = otherId,
                            name = doc.memberNames[otherId].orEmpty().ifBlank { "Collector" },
                            friendCode = doc.memberCodes[otherId].orEmpty(),
                            status = doc.status,
                            blockedBy = doc.blockedBy,
                            friendshipId = doc.id
                        )
                    }
                        .groupBy { it.id }
                        .values
                        .map { dupes ->
                            dupes.maxWithOrNull(
                                compareBy<FriendProfile> { it.status == "ACTIVE" }
                                    .thenBy { it.friendshipId == friendshipIdFor(uid, it.id) }
                            ) ?: dupes.first()
                        }
                        .sortedBy { it.name.lowercase() }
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

    private fun applyProgressionToUpdateMap(
        userSnap: DocumentSnapshot,
        updates: MutableMap<String, Any>,
        xpDelta: Int,
        baseCoins: Int,
        baseFreePacks: Int,
        reason: String
    ): XpRewardOutcome {
        val currentXp = (userSnap.getLong("xp") ?: 0L).toInt().coerceAtLeast(0)
        val currentLevel = (userSnap.getLong("level") ?: 1L).toInt().coerceAtLeast(1)
        val outcome = AccountProgression.computeXpAward(
            currentXp = currentXp,
            currentLevel = currentLevel,
            xpDelta = xpDelta,
            reason = reason
        )
        updates["xp"] = outcome.newTotalXp.toLong()
        updates["level"] = outcome.newLevel.toLong()
        if (outcome.levelUpCoinsEarned > 0) {
            updates["coins"] = (baseCoins + outcome.levelUpCoinsEarned).toLong()
        }
        if (outcome.levelUpPacksEarned > 0) {
            updates["freePacks"] = (baseFreePacks + outcome.levelUpPacksEarned).toLong()
        }
        return outcome
    }

    override suspend fun openPack(
        packTier: PackTier,
        catalog: List<HorrorCard>,
        useFreePack: Boolean,
        useTimedFreePack: Boolean
    ): Result<PackOpenOutcome> {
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
            val freePacks = (userSnap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()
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

            val xpGained = AccountProgression.xpForPackPulls(pulls)
            val baseCoinsAfterSpend = when {
                useTimedFreePack || useFreePack || effectiveTier.usesShards -> coins
                else -> coins - effectiveTier.cost
            }
            val baseFreePacksAfterSpend = if (useFreePack) freePacks - 1 else freePacks

            val profileUpdate = mutableMapOf<String, Any>(
                "packsOpened" to (packsOpened + 1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            when {
                useTimedFreePack -> {
                    profileUpdate["lastTimedPackClaimAt"] = FieldValue.serverTimestamp()
                }
                useFreePack -> {
                    profileUpdate["freePacks"] = baseFreePacksAfterSpend.toLong()
                }
                effectiveTier.usesShards -> {
                    profileUpdate["shards"] = (shards - effectiveTier.cost).toLong()
                }
                bonusShardsFromDups > 0 -> {
                    profileUpdate["coins"] = baseCoinsAfterSpend.toLong()
                    profileUpdate["shards"] = (shards + bonusShardsFromDups).toLong()
                }
                else -> {
                    profileUpdate["coins"] = baseCoinsAfterSpend.toLong()
                }
            }

            val xpOutcome = applyProgressionToUpdateMap(
                userSnap = userSnap,
                updates = profileUpdate,
                xpDelta = xpGained,
                baseCoins = baseCoinsAfterSpend,
                baseFreePacks = baseFreePacksAfterSpend,
                reason = "Opened ${effectiveTier.shortTitle()}"
            )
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

            Result.success(PackOpenOutcome(pulls = pulls, xpOutcome = xpOutcome))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun sacrificeDuplicate(cardId: String, catalog: List<HorrorCard>): Result<SingleBurnOutcome> {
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
            val currentCoins = (userSnap.getLong("coins") ?: 0L).toInt()
            val currentFreePacks = (userSnap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()
            val currentBurned = userSnap.getLong("cardsBurned") ?: 0L
            val shardGain = card.rarity.burnValue

            cardRef.update(
                mapOf(
                    "quantity" to (qty - 1).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val updates = mutableMapOf<String, Any>(
                "shards" to (currentShards + shardGain.toLong()),
                "cardsBurned" to (currentBurned + 1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val xpOutcome = applyProgressionToUpdateMap(
                userSnap = userSnap,
                updates = updates,
                xpDelta = AccountProgression.XP_DUPLICATE_BURNED,
                baseCoins = currentCoins,
                baseFreePacks = currentFreePacks,
                reason = "Sacrificed duplicate"
            )
            userRef.update(updates).await()

            Result.success(SingleBurnOutcome(shardsEarned = shardGain, xpOutcome = xpOutcome))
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
    ): Result<BulkBurnOutcome> {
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
            val currentCoins = (userSnap.getLong("coins") ?: 0L).toInt()
            val currentFreePacks = (userSnap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()
            val currentBurned = userSnap.getLong("cardsBurned") ?: 0L
            val burnXp = (totalBurned * AccountProgression.XP_DUPLICATE_BURNED)
                .coerceAtMost(AccountProgression.XP_BULK_BURN_CAP)

            val updates = mutableMapOf<String, Any>(
                "shards" to (currentShards + totalShards.toLong()),
                "cardsBurned" to (currentBurned + totalBurned.toLong()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val xpOutcome = applyProgressionToUpdateMap(
                userSnap = userSnap,
                updates = updates,
                xpDelta = burnXp,
                baseCoins = currentCoins,
                baseFreePacks = currentFreePacks,
                reason = "Burned $totalBurned duplicates"
            )
            userRef.update(updates).await()

            Result.success(
                BulkBurnOutcome(
                    summary = BulkBurnSummary(cardsBurned = totalBurned, shardsEarned = totalShards),
                    xpOutcome = xpOutcome
                )
            )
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

    override suspend fun claimDailyLoginBonus(): Result<DailyBonusOutcome> {
        var path = "users/$currentUserId"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val nowMs = System.currentTimeMillis()
            val todayKey = com.example.model.DailyLoginSchedule.utcDayKey(nowMs)
            val yesterdayKey = com.example.model.DailyLoginSchedule.yesterdayUtcDayKey(nowMs)

            val outcome = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val lastDayKey = snap.getString("dailyLoginDayKey")
                val lastStreak = (snap.getLong("dailyLoginStreak") ?: 0L).toInt()
                val streakState = com.example.model.DailyLoginSchedule.computeState(
                    lastClaimDayKey = lastDayKey,
                    lastStreak = lastStreak,
                    todayUtcKey = todayKey,
                    yesterdayUtcKey = yesterdayKey
                )
                val nextDay = streakState.claimableDay
                    ?: throw IllegalStateException("You already claimed today's login reward. Return tomorrow!")
                val reward = com.example.model.DailyLoginSchedule.rewardForDay(nextDay)

                val currentCoins = (snap.getLong("coins") ?: 0L).toInt()
                val currentShards = (snap.getLong("shards") ?: 0L).toInt()
                val currentFreePacks = (snap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()

                val baseCoins = currentCoins + reward.coins
                val baseShards = currentShards + reward.shards
                val baseFreePacks = currentFreePacks + reward.freePacks

                val updates = mutableMapOf<String, Any>(
                    "coins" to baseCoins.toLong(),
                    "dailyLoginDayKey" to todayKey,
                    "dailyLoginStreak" to nextDay.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (reward.shards > 0) {
                    updates["shards"] = baseShards.toLong()
                }
                if (reward.freePacks > 0) {
                    updates["freePacks"] = baseFreePacks.toLong()
                }

                val xpOutcome = applyProgressionToUpdateMap(
                    userSnap = snap,
                    updates = updates,
                    xpDelta = reward.xp,
                    baseCoins = baseCoins,
                    baseFreePacks = baseFreePacks,
                    reason = "Day $nextDay Login: ${reward.title}"
                )
                tx.update(userRef, updates)

                DailyBonusOutcome(
                    dayNumber = nextDay,
                    rewardTitle = reward.title,
                    coinsEarned = reward.coins,
                    shardsEarned = reward.shards,
                    freePacksEarned = reward.freePacks,
                    xpOutcome = xpOutcome
                )
            }.await()

            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun claimChallenge(
        challengeId: String,
        ownedUniqueCount: Int,
        activeFriendsCount: Int
    ): Result<XpRewardOutcome> {
        var path = "users/$currentUserId"
        return try {
            val uid = requireUserId()
            val challenge = AccountProgression.challengeById(challengeId)
                ?: return Result.failure(IllegalArgumentException("Unknown challenge."))
            val userRef = db.collection("users").document(uid)
            path = userRef.path

            val outcome = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val existingClaimed = (snap.get("claimedChallengeIds") as? List<*>)
                    ?.filterIsInstance<String>()
                    .orEmpty()
                if (challengeId in existingClaimed) {
                    throw IllegalStateException("Challenge reward already claimed.")
                }

                val currentMetric = when (challenge.metric) {
                    ChallengeMetric.PACKS_OPENED -> (snap.getLong("packsOpened") ?: 0L).toInt()
                    ChallengeMetric.UNIQUE_CARDS -> ownedUniqueCount
                    ChallengeMetric.BATTLE_WINS -> (snap.getLong("wins") ?: 0L).toInt()
                    ChallengeMetric.TRADES_COMPLETED -> (snap.getLong("tradesCompleted") ?: 0L).toInt()
                    ChallengeMetric.CARDS_BURNED -> (snap.getLong("cardsBurned") ?: 0L).toInt()
                    ChallengeMetric.ACTIVE_FRIENDS -> activeFriendsCount
                }
                if (currentMetric < challenge.target) {
                    throw IllegalStateException("Complete this challenge first ($currentMetric/${challenge.target}).")
                }

                val baseCoins = (snap.getLong("coins") ?: 0L).toInt()
                val baseFreePacks = (snap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()
                val updates = mutableMapOf<String, Any>(
                    "claimedChallengeIds" to (existingClaimed + challengeId).distinct(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val xpOutcome = applyProgressionToUpdateMap(
                    userSnap = snap,
                    updates = updates,
                    xpDelta = challenge.xpReward,
                    baseCoins = baseCoins,
                    baseFreePacks = baseFreePacks,
                    reason = "Challenge: ${challenge.title}"
                )
                tx.update(userRef, updates)
                xpOutcome
            }.await()

            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun prepareBotBattle(
        playerCardIds: List<String>,
        catalog: List<HorrorCard>,
        difficulty: BotDifficulty
    ): Result<BotBattleSetup> {
        var path = "users/$currentUserId"
        return try {
            val uid = requireUserId()
            if (playerCardIds.size != AppConfig.BATTLE_DECK_SIZE) {
                return Result.failure(IllegalStateException("Select ${AppConfig.BATTLE_DECK_SIZE} cards for your battle hand."))
            }
            if (catalog.isEmpty()) {
                return Result.failure(IllegalStateException("Card catalog is empty."))
            }

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            validateOwnedDeck(userRef, playerCardIds)?.let { return Result.failure(it) }

            val byId = catalog.associateBy { it.id }
            val playerCards = playerCardIds.mapNotNull { byId[it] ?: CardRoster.getById(it, catalog) }
            if (playerCards.size != AppConfig.BATTLE_DECK_SIZE) {
                return Result.failure(IllegalStateException("One or more selected cards could not be loaded."))
            }

            val aiCards = buildBotDeck(
                playerCards = playerCards,
                catalog = catalog,
                difficulty = difficulty,
                random = random
            )
            val categories = StatCategory.entries.shuffled(random).take(AppConfig.BATTLE_ROUNDS)

            Result.success(
                BotBattleSetup(
                    playerHand = playerCards.mapIndexed { idx, card -> BattleHandCard(idx, card) },
                    opponentHand = aiCards.mapIndexed { idx, card -> BattleHandCard(idx, card) },
                    categories = categories,
                    difficulty = difficulty
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    override suspend fun recordBattleOutcome(
        isVictory: Boolean,
        isDraw: Boolean,
        coinsAwarded: Int
    ): Result<XpRewardOutcome> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val outcome = updatePlayerBattleRecord(userRef, isVictory = isVictory, isDraw = isDraw, coinsAwarded = coinsAwarded)
            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun findOrCreatePublicMatch(
        playerCardIds: List<String>
    ): Result<BattleMatch> {
        val path = "battle_matches"
        return try {
            val uid = requireUserId()
            if (playerCardIds.size != AppConfig.BATTLE_DECK_SIZE) {
                return Result.failure(IllegalStateException("Select ${AppConfig.BATTLE_DECK_SIZE} cards for your battle hand."))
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
                .firstOrNull {
                    it.mode == "PUBLIC" &&
                        it.hostId != uid &&
                        it.hostDeck.size == AppConfig.BATTLE_DECK_SIZE &&
                        it.categories.size == AppConfig.BATTLE_ROUNDS
                }

            if (candidate != null) {
                return joinMatchById(candidate.id, playerCardIds)
            }

            val match = createHostedMatch(uid, playerCardIds, mode = "PUBLIC", roomCode = generateRoomCode("PUB"))
            Result.success(match)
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
                return Result.failure(IllegalStateException("Select ${AppConfig.BATTLE_DECK_SIZE} cards for your battle hand."))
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
        playerCardIds: List<String>
    ): Result<BattleMatch> {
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

            joinMatchById(target.id, playerCardIds)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "battle_matches")
            Result.failure(e)
        }
    }

    override suspend fun joinMatchById(
        matchId: String,
        playerCardIds: List<String>
    ): Result<BattleMatch> {
        val matchRef = db.collection("battle_matches").document(matchId)
        return try {
            val uid = requireUserId()
            if (playerCardIds.size != AppConfig.BATTLE_DECK_SIZE) {
                return Result.failure(IllegalStateException("Select ${AppConfig.BATTLE_DECK_SIZE} cards for your battle hand."))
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
            if (matchDoc.hostDeck.size != AppConfig.BATTLE_DECK_SIZE) {
                return Result.failure(IllegalStateException("That match uses an older deck format."))
            }

            val userSnap = userRef.get().await()
            val guestName = (userSnap.getString("displayName") ?: deriveDisplayName()).take(60)
            val guestCode = (userSnap.getString("friendCode") ?: deriveFriendCode(uid)).take(20)

            matchRef.update(
                mapOf(
                    "status" to "IN_PROGRESS",
                    "guestId" to uid,
                    "guestName" to guestName,
                    "guestCode" to guestCode,
                    "guestDeck" to playerCardIds,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val activeMatch = matchDoc.toDomain(uid).copy(
                status = "IN_PROGRESS",
                guestId = uid,
                guestName = guestName,
                guestCode = guestCode,
                guestDeck = playerCardIds
            )
            Result.success(activeMatch)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, matchRef.path)
            Result.failure(e)
        }
    }

    override suspend fun submitPvpMove(
        matchId: String,
        cardId: String
    ): Result<BattleMatch> {
        val matchRef = db.collection("battle_matches").document(matchId)
        return try {
            val uid = requireUserId()
            val snap = matchRef.get().await()
            val doc = snap.toObject(
                FirestoreBattleMatchDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalStateException("Match no longer exists."))

            if (doc.status != "IN_PROGRESS") {
                return Result.failure(IllegalStateException("Match is not active."))
            }

            val isHost = doc.hostId == uid
            val isGuest = doc.guestId == uid
            if (!isHost && !isGuest) {
                return Result.failure(IllegalStateException("You are not a participant in this duel."))
            }

            val hLen = doc.hostMoves.size
            val gLen = doc.guestMoves.size
            val roundIndex = minOf(hLen, gLen)
            if (roundIndex >= AppConfig.BATTLE_ROUNDS) {
                return Result.failure(IllegalStateException("All 5 rounds have already been played."))
            }

            val hostLeads = roundIndex % 2 == 0
            val hostTurn = (hostLeads && hLen == gLen) || (!hostLeads && gLen == hLen + 1)
            val guestTurn = (!hostLeads && gLen == hLen) || (hostLeads && hLen == gLen + 1)

            if (isHost && !hostTurn) {
                return Result.failure(IllegalStateException("Wait for your opponent's move."))
            }
            if (isGuest && !guestTurn) {
                return Result.failure(IllegalStateException("Wait for your opponent's move."))
            }

            val myDeck = if (isHost) doc.hostDeck else doc.guestDeck.orEmpty()
            val myMoves = if (isHost) doc.hostMoves else doc.guestMoves
            val allowedCopies = myDeck.count { it == cardId }
            val alreadyPlayed = myMoves.count { it == cardId }
            if (alreadyPlayed >= allowedCopies) {
                return Result.failure(IllegalStateException("That card has already been played."))
            }

            val nextHostMoves = if (isHost) doc.hostMoves + cardId else doc.hostMoves
            val nextGuestMoves = if (isGuest) doc.guestMoves + cardId else doc.guestMoves
            val nextStatus = if (nextHostMoves.size == AppConfig.BATTLE_ROUNDS && nextGuestMoves.size == AppConfig.BATTLE_ROUNDS) {
                "RESOLVED"
            } else {
                "IN_PROGRESS"
            }

            val updates = if (isHost) {
                mapOf(
                    "hostMoves" to nextHostMoves,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "guestMoves" to nextGuestMoves,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }

            matchRef.update(updates).await()
            Result.success(
                doc.toDomain(uid).copy(
                    hostMoves = nextHostMoves,
                    guestMoves = nextGuestMoves,
                    status = nextStatus
                )
            )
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
            val status = snap.getString("status")
            val hostId = snap.getString("hostId")
            val guestId = snap.getString("guestId")
            if (status == "WAITING" && hostId != uid) {
                return Result.failure(IllegalStateException("Only the host can cancel this duel."))
            }
            if (status == "IN_PROGRESS" && hostId != uid && guestId != uid) {
                return Result.failure(IllegalStateException("Only a duel participant can leave this match."))
            }
            if (status != "WAITING" && status != "IN_PROGRESS") return Result.success(Unit)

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
        val categories = StatCategory.entries.shuffled(random).take(AppConfig.BATTLE_ROUNDS).map { it.name }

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
            "hostMoves" to emptyList<String>(),
            "guestMoves" to emptyList<String>(),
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
            hostMoves = emptyList(),
            guestMoves = emptyList(),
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
        isDraw: Boolean,
        coinsAwarded: Int
    ): XpRewardOutcome {
        val userSnap = userRef.get().await()
        val coins = (userSnap.getLong("coins") ?: 0L).toInt()
        val freePacks = (userSnap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()
        val wins = userSnap.getLong("wins") ?: 0L
        val losses = userSnap.getLong("losses") ?: 0L
        val baseCoins = coins + coinsAwarded
        val xpDelta = when {
            isVictory -> AccountProgression.XP_BATTLE_WIN
            isDraw -> AccountProgression.XP_BATTLE_DRAW
            else -> AccountProgression.XP_BATTLE_LOSS
        }
        val updates = mutableMapOf<String, Any>(
            "coins" to baseCoins.toLong(),
            "wins" to (wins + if (isVictory) 1L else 0L),
            "losses" to (losses + if (!isVictory && !isDraw) 1L else 0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val xpOutcome = applyProgressionToUpdateMap(
            userSnap = userSnap,
            updates = updates,
            xpDelta = xpDelta,
            baseCoins = baseCoins,
            baseFreePacks = freePacks,
            reason = when {
                isVictory -> "Battle Victory"
                isDraw -> "Battle Draw"
                else -> "Battle Played"
            }
        )
        userRef.update(updates).await()
        return xpOutcome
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
        hostMoves = hostMoves,
        guestMoves = guestMoves,
        isMine = hostId == viewerUid,
        createdAt = createdAt?.toDate()?.time ?: 0L
    )

    override suspend fun createTradeListing(
        offeredCardId: String,
        wantedCardId: String?,
        wantedCoins: Int?,
        targetFriendCode: String?
    ): Result<TradeActionOutcome> {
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
                path = cardRef.path
                val cardSnap = cardRef.get().await()
                val qty = (cardSnap.getLong("quantity") ?: 0L).toInt()
                if (qty <= 1) {
                    return Result.failure(IllegalStateException("You can only trade duplicate cards (keep at least 1 copy)."))
                }
                escrowedCardRef = cardRef
                escrowedQty = qty
            }

            path = userRef.path
            val userSnap = userRef.get().await()
            val sellerName = (userSnap.getString("displayName")?.takeIf { it.isNotBlank() } ?: deriveDisplayName()).take(60)
            val sellerCode = (userSnap.getString("friendCode")?.trim()?.uppercase()?.takeIf { it.length in 4..20 }
                ?: deriveFriendCode(uid)).take(20)
            val cleanedTarget = targetFriendCode?.trim()?.uppercase()?.take(30)?.takeIf { it.isNotEmpty() }
                ?: return Result.failure(IllegalStateException("Choose an accepted friend to trade with. Only friends can trade."))
            if (cleanedTarget == sellerCode) {
                return Result.failure(IllegalStateException("You cannot send a trade to yourself."))
            }

            // Resolve friend UID via friend_code_index first, falling back to active friendships if index wasn't registered yet.
            path = "friend_code_index/$cleanedTarget"
            val indexSnap = db.collection("friend_code_index").document(cleanedTarget).get().await()
            var targetFriendId = indexSnap.getString("userId")?.takeIf { it.isNotBlank() }
            if (targetFriendId == null) {
                path = "friendships"
                val myFriendships = db.collection("friendships")
                    .whereArrayContains("memberIds", uid)
                    .get()
                    .await()
                for (doc in myFriendships.documents) {
                    if (doc.getString("status") != "ACTIVE") continue
                    val members = (doc.get("memberIds") as? List<*>)?.filterIsInstance<String>().orEmpty()
                    val codes = (doc.get("memberCodes") as? Map<*, *>) ?: emptyMap<Any, Any>()
                    val otherId = members.firstOrNull { it != uid } ?: continue
                    val otherCode = (codes[otherId] as? String)?.trim()?.uppercase()
                    if (otherCode == cleanedTarget) {
                        targetFriendId = otherId
                        break
                    }
                }
            }
            val resolvedTargetFriendId = targetFriendId
                ?: return Result.failure(IllegalStateException("Friend code $cleanedTarget was not found."))
            if (resolvedTargetFriendId == uid) {
                return Result.failure(IllegalStateException("You cannot send a trade to yourself."))
            }

            ensureCanonicalFriendship(uid, resolvedTargetFriendId)
            val fId = friendshipIdFor(uid, resolvedTargetFriendId)
            path = "friendships/$fId"
            val friendshipSnap = db.collection("friendships").document(fId).get().await()
            if (!friendshipSnap.exists() || friendshipSnap.getString("status") != "ACTIVE") {
                return Result.failure(IllegalStateException("Only accepted friends can trade. Add them on the Friends tab first."))
            }

            // Duplicate-only card request rule: verify the target friend actually owns 2+ copies of the wanted card.
            if (!wantedCardId.isNullOrBlank()) {
                path = "friend_binders/$resolvedTargetFriendId"
                val binderSnap = db.collection("friend_binders").document(resolvedTargetFriendId).get().await()
                if (!binderSnap.exists()) {
                    return Result.failure(
                        IllegalStateException("Your friend's binder hasn't synced yet. Ask them to open HexDeck before requesting a card.")
                    )
                }
                val binderDoc = binderSnap.toObject(
                    FirestoreFriendBinderDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                val friendQty = (binderDoc?.cards?.get(wantedCardId) ?: 0L).toInt()
                if (friendQty < 2) {
                    return Result.failure(
                        IllegalStateException("You can only request cards that your friend owns a duplicate of (2+ copies).")
                    )
                }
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
                "wantedCoins" to if (isCardRequest) null else wantedCoins?.takeIf { it > 0 }?.toLong(),
                "targetFriendCode" to cleanedTarget,
                "targetFriendId" to resolvedTargetFriendId,
                "friendshipId" to fId,
                "expiresAt" to Timestamp(expiresAtDate),
                "status" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            // Create listing FIRST so a failed write can never deduct an escrowed card.
            listingRef.set(payload).await()

            // Escrow duplicate card after the listing is accepted by Firestore.
            if (escrowedCardRef != null) {
                path = escrowedCardRef.path
                escrowedCardRef.update(
                    mapOf(
                        "quantity" to (escrowedQty - 1).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Award trade creation XP cleanly
            path = userRef.path
            val baseCoins = (userSnap.getLong("coins") ?: 0L).toInt()
            val baseFreePacks = (userSnap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()
            val xpUpdates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            val xpOutcome = applyProgressionToUpdateMap(
                userSnap = userSnap,
                updates = xpUpdates,
                xpDelta = AccountProgression.XP_TRADE_LISTED,
                baseCoins = baseCoins,
                baseFreePacks = baseFreePacks,
                reason = "Sent Friend Trade"
            )
            userRef.update(xpUpdates).await()

            Result.success(
                TradeActionOutcome(
                    listing = TradeListing(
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
                    ),
                    xpOutcome = xpOutcome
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
            val prevStatus = snap.getString("status")
            if (prevStatus != "ACTIVE" && prevStatus != "DECLINED") {
                return Result.failure(IllegalStateException("Trade is no longer active."))
            }

            val offeredCardId = snap.getString("offeredCardId") ?: return Result.failure(IllegalStateException("Listing missing card ID."))

            listingRef.update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (offeredCardId != TRADE_REQUEST_NO_OFFER) {
                val cardRef = db.collection("users").document(uid).collection("collection").document(offeredCardId)
                path = cardRef.path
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

            if (prevStatus == "ACTIVE") {
                val historyId = "th_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                val historyRef = db.collection("trade_history").document(historyId)
                runCatching {
                    historyRef.set(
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
                }.onFailure { err ->
                    if (err is CancellationException) throw err
                    android.util.Log.w("GameService", "Non-fatal trade_history write error on cancel: ${err.message}")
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

    override suspend fun declineTradeListing(listingId: String): Result<Unit> {
        var path = "trade_listings/$listingId"
        return try {
            val uid = requireUserId()
            val listingRef = db.collection("trade_listings").document(listingId)
            path = listingRef.path
            val snap = listingRef.get().await()
            if (!snap.exists() || snap.getString("status") != "ACTIVE") {
                return Result.failure(IllegalStateException("Trade is no longer active."))
            }
            val sellerId = snap.getString("sellerId") ?: return Result.failure(IllegalStateException("Invalid seller."))
            val targetFriendId = snap.getString("targetFriendId")
            if (targetFriendId != uid) {
                return Result.failure(IllegalStateException("Only the recipient can refuse this trade."))
            }

            listingRef.update(
                mapOf(
                    "status" to "DECLINED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val historyId = "th_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val historyRef = db.collection("trade_history").document(historyId)
            runCatching {
                historyRef.set(
                    mapOf<String, Any?>(
                        "participantIds" to listOf(sellerId, uid).distinct(),
                        "sellerId" to sellerId,
                        "buyerId" to uid,
                        "offeredCardId" to (snap.getString("offeredCardId") ?: TRADE_REQUEST_NO_OFFER),
                        "wantedCardId" to snap.getString("wantedCardId"),
                        "wantedCoins" to snap.getLong("wantedCoins"),
                        "outcome" to "DECLINED",
                        "createdAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                ).await()
            }.onFailure { err ->
                if (err is CancellationException) throw err
                android.util.Log.w("GameService", "Non-fatal trade_history write error on decline: ${err.message}")
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun acceptTrade(listingId: String): Result<TradeActionOutcome> {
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

            val targetFriendId = snap.getString("targetFriendId")
            if (targetFriendId != uid) {
                return Result.failure(IllegalStateException("This trade was sent to another collector."))
            }
            val expiresAtMs = snap.getTimestamp("expiresAt")?.toDate()?.time ?: 0L
            if (expiresAtMs > 0L && expiresAtMs <= System.currentTimeMillis()) {
                return Result.failure(IllegalStateException("This trade offer has expired."))
            }
            val friendshipId = snap.getString("friendshipId") ?: friendshipIdFor(uid, sellerId)
            path = "friendships/$friendshipId"
            val friendshipSnap = db.collection("friendships").document(friendshipId).get().await()
            if (!friendshipSnap.exists() || friendshipSnap.getString("status") != "ACTIVE") {
                return Result.failure(IllegalStateException("You must be active friends to complete this trade."))
            }

            val offeredCardId = snap.getString("offeredCardId") ?: return Result.failure(IllegalStateException("Invalid card."))
            val wantedCardId = snap.getString("wantedCardId")
            val wantedCoins = snap.getLong("wantedCoins")?.toInt()

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val userSnap = userRef.get().await()
            val currentCoins = (userSnap.getLong("coins") ?: 0L).toInt()
            val currentFreePacks = (userSnap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()
            val currentTradesCompleted = userSnap.getLong("tradesCompleted") ?: 0L

            // Pre-validate buyer funds/card ownership BEFORE committing the trade listing update.
            var wantedCardQty = 0
            if (wantedCoins != null && wantedCoins > 0) {
                if (currentCoins < wantedCoins) {
                    return Result.failure(IllegalStateException("Need $wantedCoins Coins to accept this trade."))
                }
            } else if (!wantedCardId.isNullOrBlank()) {
                val wantedRef = userRef.collection("collection").document(wantedCardId)
                path = wantedRef.path
                val wantedSnap = wantedRef.get().await()
                wantedCardQty = (wantedSnap.getLong("quantity") ?: 0L).toInt()
                if (wantedCardQty <= 0) {
                    return Result.failure(IllegalStateException("You do not own the requested card."))
                }
            }

            // Complete the listing FIRST so a permission or race failure never deducts buyer coins/cards.
            path = listingRef.path
            listingRef.update(
                mapOf(
                    "status" to "COMPLETED",
                    "buyerId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Deduct requested card if applicable
            if ((wantedCoins == null || wantedCoins <= 0) && !wantedCardId.isNullOrBlank()) {
                val wantedRef = userRef.collection("collection").document(wantedCardId)
                path = wantedRef.path
                if (wantedCardQty <= 1) {
                    wantedRef.delete().await()
                } else {
                    wantedRef.update(
                        mapOf("quantity" to (wantedCardQty - 1).toLong(), "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }

            // Credit offered card if not a pure card request
            var discoveredNewCard = false
            if (offeredCardId != TRADE_REQUEST_NO_OFFER) {
                val offeredRef = userRef.collection("collection").document(offeredCardId)
                path = offeredRef.path
                val offeredSnap = offeredRef.get().await()
                val offeredQty = offeredSnap.getLong("quantity") ?: 0L
                if (offeredSnap.exists()) {
                    offeredRef.update(
                        mapOf("quantity" to (offeredQty + 1L), "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                } else {
                    discoveredNewCard = true
                    offeredRef.set(
                        mapOf("cardId" to offeredCardId, "quantity" to 1L, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }

            // Update buyer profile (coins spent if any, tradesCompleted + 1, trade XP + new card XP)
            path = userRef.path
            val baseCoinsAfterTrade = if (wantedCoins != null && wantedCoins > 0) currentCoins - wantedCoins else currentCoins
            val tradeXp = AccountProgression.XP_TRADE_COMPLETED +
                if (discoveredNewCard) AccountProgression.XP_NEW_CARD_DISCOVERED else 0
            val userUpdates = mutableMapOf<String, Any>(
                "tradesCompleted" to (currentTradesCompleted + 1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (wantedCoins != null && wantedCoins > 0) {
                userUpdates["coins"] = baseCoinsAfterTrade.toLong()
            }
            val xpOutcome = applyProgressionToUpdateMap(
                userSnap = userSnap,
                updates = userUpdates,
                xpDelta = tradeXp,
                baseCoins = baseCoinsAfterTrade,
                baseFreePacks = currentFreePacks,
                reason = "Completed Friend Trade"
            )
            userRef.update(userUpdates).await()

            val historyId = "th_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val historyRef = db.collection("trade_history").document(historyId)
            path = historyRef.path
            historyRef.set(
                mapOf<String, Any?>(
                    "participantIds" to listOf(sellerId, uid).distinct(),
                    "sellerId" to sellerId,
                    "buyerId" to uid,
                    "offeredCardId" to offeredCardId,
                    "wantedCardId" to wantedCardId,
                    "wantedCoins" to wantedCoins?.takeIf { it > 0 }?.toLong(),
                    "outcome" to "COMPLETED",
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
            ).await()

            Result.success(
                TradeActionOutcome(
                    listing = TradeListing(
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
                        expiresAt = expiresAtMs
                    ),
                    xpOutcome = xpOutcome
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun sendCardGift(
        friendId: String,
        cardId: String,
        message: String?
    ): Result<GiftSendOutcome> {
        var path = "friend_gifts"
        return try {
            val uid = requireUserId()
            val cleanFriendId = friendId.trim()
            val cleanCardId = cardId.trim()
            if (cleanFriendId.isBlank() || cleanFriendId == uid) {
                return Result.failure(IllegalArgumentException("Select an accepted friend to gift."))
            }
            if (cleanCardId.isBlank()) {
                return Result.failure(IllegalArgumentException("Select a trading card to gift."))
            }

            ensureCanonicalFriendship(uid, cleanFriendId)
            val fId = friendshipIdFor(uid, cleanFriendId)
            path = "friendships/$fId"
            val fSnap = db.collection("friendships").document(fId).get().await()
            if (!fSnap.exists() || fSnap.getString("status") != "ACTIVE") {
                return Result.failure(IllegalStateException("Gifts can only be sent to accepted friends."))
            }
            val memberNames = (fSnap.get("memberNames") as? Map<*, *>) ?: emptyMap<Any, Any>()
            val memberCodes = (fSnap.get("memberCodes") as? Map<*, *>) ?: emptyMap<Any, Any>()
            val recipientName = ((memberNames[cleanFriendId] as? String)?.takeIf { it.isNotBlank() } ?: "Collector").take(60)
            val recipientCode = ((memberCodes[cleanFriendId] as? String)?.trim()?.uppercase()?.takeIf { it.length in 4..20 }
                ?: deriveFriendCode(cleanFriendId)).take(20)

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val userSnap = userRef.get().await()
            val todayKey = currentUtcGiftDayKey()
            val storedDayKey = userSnap.getString("giftDayKey")
            val sameDay = storedDayKey == todayKey
            val usedCardsToday = if (sameDay) (userSnap.getLong("dailyCardsGifted") ?: 0L).toInt().coerceAtLeast(0) else 0
            val usedCoinsToday = if (sameDay) (userSnap.getLong("dailyCoinsGifted") ?: 0L).toInt().coerceAtLeast(0) else 0
            if (usedCardsToday + 1 > AppConfig.MAX_DAILY_GIFT_CARDS) {
                return Result.failure(
                    IllegalStateException("Daily card gift cap reached (${AppConfig.MAX_DAILY_GIFT_CARDS} cards/day). Try again tomorrow!")
                )
            }

            val cardRef = userRef.collection("collection").document(cleanCardId)
            path = cardRef.path
            val cardSnap = cardRef.get().await()
            val ownedQty = (cardSnap.getLong("quantity") ?: 0L).toInt()
            if (ownedQty <= 0) {
                return Result.failure(IllegalStateException("You do not own a copy of this card to gift."))
            }

            val senderName = (userSnap.getString("displayName")?.takeIf { it.isNotBlank() } ?: deriveDisplayName()).take(60)
            val senderCode = (userSnap.getString("friendCode")?.trim()?.uppercase()?.takeIf { it.length in 4..20 }
                ?: deriveFriendCode(uid)).take(20)
            val cleanMessage = message?.trim()?.take(120)?.takeIf { it.isNotEmpty() }

            val giftId = "fg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val giftRef = db.collection("friend_gifts").document(giftId)
            path = giftRef.path
            val payload = mapOf<String, Any?>(
                "senderId" to uid,
                "senderName" to senderName,
                "senderCode" to senderCode,
                "recipientId" to cleanFriendId,
                "recipientName" to recipientName,
                "recipientCode" to recipientCode,
                "friendshipId" to fId,
                "giftType" to "CARD",
                "cardId" to cleanCardId,
                "message" to cleanMessage,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            // Create gift document FIRST so any rule/friendship failure never deducts the card.
            giftRef.set(payload).await()

            // Deduct 1 copy from sender's collection
            path = cardRef.path
            if (ownedQty <= 1) {
                cardRef.delete().await()
            } else {
                cardRef.update(
                    mapOf("quantity" to (ownedQty - 1).toLong(), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }

            // Update sender daily cap + XP
            path = userRef.path
            val baseCoins = (userSnap.getLong("coins") ?: 0L).toInt()
            val baseFreePacks = (userSnap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()
            val updates = mutableMapOf<String, Any>(
                "giftDayKey" to todayKey,
                "dailyCardsGifted" to (usedCardsToday + 1).toLong(),
                "dailyCoinsGifted" to usedCoinsToday.toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val xpOutcome = applyProgressionToUpdateMap(
                userSnap = userSnap,
                updates = updates,
                xpDelta = AccountProgression.XP_GIFT_SENT,
                baseCoins = baseCoins,
                baseFreePacks = baseFreePacks,
                reason = "Gifted Card to $recipientName"
            )
            userRef.update(updates).await()

            Result.success(
                GiftSendOutcome(
                    gift = FriendGift(
                        id = giftId,
                        senderId = uid,
                        senderName = senderName,
                        senderCode = senderCode,
                        recipientId = cleanFriendId,
                        recipientName = recipientName,
                        recipientCode = recipientCode,
                        giftType = "CARD",
                        cardId = cleanCardId,
                        coins = null,
                        message = cleanMessage,
                        status = "PENDING",
                        isMine = true,
                        createdAt = System.currentTimeMillis()
                    ),
                    xpOutcome = xpOutcome
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun sendCoinGift(
        friendId: String,
        coins: Int,
        message: String?
    ): Result<GiftSendOutcome> {
        var path = "friend_gifts"
        return try {
            val uid = requireUserId()
            val cleanFriendId = friendId.trim()
            if (cleanFriendId.isBlank() || cleanFriendId == uid) {
                return Result.failure(IllegalArgumentException("Select an accepted friend to gift."))
            }
            if (coins <= 0 || coins > AppConfig.MAX_DAILY_GIFT_COINS) {
                return Result.failure(
                    IllegalArgumentException("Coin gifts must be between 1 and ${AppConfig.MAX_DAILY_GIFT_COINS} Coins.")
                )
            }

            ensureCanonicalFriendship(uid, cleanFriendId)
            val fId = friendshipIdFor(uid, cleanFriendId)
            path = "friendships/$fId"
            val fSnap = db.collection("friendships").document(fId).get().await()
            if (!fSnap.exists() || fSnap.getString("status") != "ACTIVE") {
                return Result.failure(IllegalStateException("Gifts can only be sent to accepted friends."))
            }
            val memberNames = (fSnap.get("memberNames") as? Map<*, *>) ?: emptyMap<Any, Any>()
            val memberCodes = (fSnap.get("memberCodes") as? Map<*, *>) ?: emptyMap<Any, Any>()
            val recipientName = ((memberNames[cleanFriendId] as? String)?.takeIf { it.isNotBlank() } ?: "Collector").take(60)
            val recipientCode = ((memberCodes[cleanFriendId] as? String)?.trim()?.uppercase()?.takeIf { it.length in 4..20 }
                ?: deriveFriendCode(cleanFriendId)).take(20)

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val userSnap = userRef.get().await()
            val currentCoins = (userSnap.getLong("coins") ?: 0L).toInt()
            if (currentCoins < coins) {
                return Result.failure(IllegalStateException("Not enough Coins. You have $currentCoins Coins."))
            }

            val todayKey = currentUtcGiftDayKey()
            val storedDayKey = userSnap.getString("giftDayKey")
            val sameDay = storedDayKey == todayKey
            val usedCardsToday = if (sameDay) (userSnap.getLong("dailyCardsGifted") ?: 0L).toInt().coerceAtLeast(0) else 0
            val usedCoinsToday = if (sameDay) (userSnap.getLong("dailyCoinsGifted") ?: 0L).toInt().coerceAtLeast(0) else 0
            val remainingCoins = (AppConfig.MAX_DAILY_GIFT_COINS - usedCoinsToday).coerceAtLeast(0)
            if (coins > remainingCoins) {
                return Result.failure(
                    IllegalStateException("Daily coin gift cap is ${AppConfig.MAX_DAILY_GIFT_COINS}/day ($remainingCoins Coins remaining today).")
                )
            }

            val senderName = (userSnap.getString("displayName")?.takeIf { it.isNotBlank() } ?: deriveDisplayName()).take(60)
            val senderCode = (userSnap.getString("friendCode")?.trim()?.uppercase()?.takeIf { it.length in 4..20 }
                ?: deriveFriendCode(uid)).take(20)
            val cleanMessage = message?.trim()?.take(120)?.takeIf { it.isNotEmpty() }

            val giftId = "fg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val giftRef = db.collection("friend_gifts").document(giftId)
            path = giftRef.path
            val payload = mapOf<String, Any?>(
                "senderId" to uid,
                "senderName" to senderName,
                "senderCode" to senderCode,
                "recipientId" to cleanFriendId,
                "recipientName" to recipientName,
                "recipientCode" to recipientCode,
                "friendshipId" to fId,
                "giftType" to "COINS",
                "coins" to coins.toLong(),
                "message" to cleanMessage,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            // Create gift FIRST
            giftRef.set(payload).await()

            // Deduct coins, update daily counter, award XP
            path = userRef.path
            val baseCoinsAfterGift = currentCoins - coins
            val baseFreePacks = (userSnap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()
            val updates = mutableMapOf<String, Any>(
                "coins" to baseCoinsAfterGift.toLong(),
                "giftDayKey" to todayKey,
                "dailyCardsGifted" to usedCardsToday.toLong(),
                "dailyCoinsGifted" to (usedCoinsToday + coins).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val xpOutcome = applyProgressionToUpdateMap(
                userSnap = userSnap,
                updates = updates,
                xpDelta = AccountProgression.XP_GIFT_SENT,
                baseCoins = baseCoinsAfterGift,
                baseFreePacks = baseFreePacks,
                reason = "Gifted Coins to $recipientName"
            )
            userRef.update(updates).await()

            Result.success(
                GiftSendOutcome(
                    gift = FriendGift(
                        id = giftId,
                        senderId = uid,
                        senderName = senderName,
                        senderCode = senderCode,
                        recipientId = cleanFriendId,
                        recipientName = recipientName,
                        recipientCode = recipientCode,
                        giftType = "COINS",
                        cardId = null,
                        coins = coins,
                        message = cleanMessage,
                        status = "PENDING",
                        isMine = true,
                        createdAt = System.currentTimeMillis()
                    ),
                    xpOutcome = xpOutcome
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun claimFriendGift(giftId: String): Result<GiftClaimOutcome> {
        var path = "friend_gifts/$giftId"
        return try {
            val uid = requireUserId()
            val giftRef = db.collection("friend_gifts").document(giftId)
            path = giftRef.path
            val snap = giftRef.get().await()
            if (!snap.exists() || snap.getString("status") != "PENDING") {
                return Result.failure(IllegalStateException("This gift has already been claimed or cancelled."))
            }
            if (snap.getString("recipientId") != uid) {
                return Result.failure(IllegalStateException("This gift was addressed to another collector."))
            }

            val giftType = snap.getString("giftType") ?: "CARD"
            val cardId = snap.getString("cardId")
            val coins = snap.getLong("coins")?.toInt()

            // Mark CLAIMED first so it can never be claimed twice.
            giftRef.update(
                mapOf(
                    "status" to "CLAIMED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val userRef = db.collection("users").document(uid)
            var discoveredNew = false
            var xpOutcome: XpRewardOutcome? = null

            if (giftType == "CARD" && !cardId.isNullOrBlank()) {
                val cardRef = userRef.collection("collection").document(cardId)
                path = cardRef.path
                val cardSnap = cardRef.get().await()
                val existingQty = cardSnap.getLong("quantity") ?: 0L
                if (cardSnap.exists()) {
                    cardRef.update(
                        mapOf("quantity" to (existingQty + 1L), "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                } else {
                    discoveredNew = true
                    cardRef.set(
                        mapOf("cardId" to cardId, "quantity" to 1L, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
                if (discoveredNew) {
                    path = userRef.path
                    val userSnap = userRef.get().await()
                    val baseCoins = (userSnap.getLong("coins") ?: 0L).toInt()
                    val baseFreePacks = (userSnap.getLong("freePacks") ?: AppConfig.STARTING_FREE_PACKS.toLong()).toInt()
                    val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                    xpOutcome = applyProgressionToUpdateMap(
                        userSnap = userSnap,
                        updates = updates,
                        xpDelta = AccountProgression.XP_NEW_CARD_DISCOVERED,
                        baseCoins = baseCoins,
                        baseFreePacks = baseFreePacks,
                        reason = "New Card from Friend Gift"
                    )
                    userRef.update(updates).await()
                }
            } else if (giftType == "COINS" && coins != null && coins > 0) {
                path = userRef.path
                val userSnap = userRef.get().await()
                val currentCoins = (userSnap.getLong("coins") ?: 0L).toInt()
                userRef.update(
                    mapOf(
                        "coins" to (currentCoins + coins).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val claimedGift = FriendGift(
                id = giftId,
                senderId = snap.getString("senderId").orEmpty(),
                senderName = snap.getString("senderName").orEmpty().ifBlank { "Friend" },
                senderCode = snap.getString("senderCode").orEmpty(),
                recipientId = uid,
                recipientName = snap.getString("recipientName").orEmpty(),
                recipientCode = snap.getString("recipientCode").orEmpty(),
                giftType = giftType,
                cardId = cardId,
                coins = coins,
                message = snap.getString("message"),
                status = "CLAIMED",
                isMine = false,
                createdAt = snap.getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis()
            )
            Result.success(GiftClaimOutcome(gift = claimedGift, discoveredNewCard = discoveredNew, xpOutcome = xpOutcome))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun cancelFriendGift(giftId: String): Result<Unit> {
        var path = "friend_gifts/$giftId"
        return try {
            val uid = requireUserId()
            val giftRef = db.collection("friend_gifts").document(giftId)
            path = giftRef.path
            val snap = giftRef.get().await()
            if (!snap.exists() || snap.getString("status") != "PENDING") {
                return Result.failure(IllegalStateException("Gift is no longer pending."))
            }
            if (snap.getString("senderId") != uid) {
                return Result.failure(IllegalStateException("Only the sender can cancel this gift."))
            }

            val giftType = snap.getString("giftType") ?: "CARD"
            val cardId = snap.getString("cardId")
            val coins = snap.getLong("coins")?.toInt()

            giftRef.update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val userRef = db.collection("users").document(uid)
            if (giftType == "CARD" && !cardId.isNullOrBlank()) {
                val cardRef = userRef.collection("collection").document(cardId)
                path = cardRef.path
                val cardSnap = cardRef.get().await()
                val qty = cardSnap.getLong("quantity") ?: 0L
                if (cardSnap.exists()) {
                    cardRef.update(
                        mapOf("quantity" to (qty + 1L), "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                } else {
                    cardRef.set(
                        mapOf("cardId" to cardId, "quantity" to 1L, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            } else if (giftType == "COINS" && coins != null && coins > 0) {
                path = userRef.path
                val userSnap = userRef.get().await()
                val currentCoins = (userSnap.getLong("coins") ?: 0L).toInt()
                userRef.update(
                    mapOf(
                        "coins" to (currentCoins + coins).toLong(),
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

    private fun pickCardForPack(
        catalog: List<HorrorCard>,
        packTier: PackTier,
        rarePlusOnly: Boolean
    ): HorrorCard = rollCardForPack(
        catalog = catalog,
        packTier = packTier,
        rarePlusOnly = rarePlusOnly,
        random = random
    )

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

            val fId = friendshipIdFor(uid, recipientId)
            path = "friendships/$fId"
            val existingFriendship = db.collection("friendships").document(fId).get().await()
            if (existingFriendship.exists() && existingFriendship.getString("status") == "ACTIVE") {
                return Result.failure(IllegalStateException("You are already friends with this collector."))
            }

            val mySnap = db.collection("users").document(uid).get().await()
            val myName = (mySnap.getString("displayName")?.takeIf { it.isNotBlank() } ?: deriveDisplayName()).take(60)
            val myCode = (mySnap.getString("friendCode")?.trim()?.uppercase()?.takeIf { it.length in 4..20 }
                ?: deriveFriendCode(uid)).take(20)
            val recipientName = (indexSnap.getString("displayName")?.takeIf { it.isNotBlank() } ?: "Collector").take(60)

            val requestId = "fr_$fId"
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
            val senderName = (reqSnap.getString("senderName")?.takeIf { it.isNotBlank() } ?: "Collector").take(60)
            val senderCode = (reqSnap.getString("senderCode")?.trim()?.uppercase() ?: "").take(20)
            val recipientName = (reqSnap.getString("recipientName")?.takeIf { it.isNotBlank() } ?: deriveDisplayName()).take(60)
            val recipientCode = (reqSnap.getString("recipientCode")?.trim()?.uppercase()?.takeIf { it.length in 4..20 }
                ?: deriveFriendCode(uid)).take(20)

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
                val existingFriendship = friendRef.get().await()
                if (existingFriendship.exists()) {
                    friendRef.update(
                        mapOf(
                            "memberNames" to mapOf(uid to recipientName, senderId to senderName),
                            "memberCodes" to mapOf(uid to recipientCode, senderId to senderCode),
                            "status" to "ACTIVE",
                            "blockedBy" to null,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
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

/**
 * Pure pack-slot roll logic used by [FirestoreGameService.openPack].
 *
 * Guarantees that [Rarity.CURSED] cards (e.g., Art the Clown) have an exact
 * 1-in-3,000 chance ([AppConfig.CURSED_PULL_DENOMINATOR]) on every card draw
 * across all pack tiers, and are strictly excluded from all non-CURSED rarity
 * pools, pack biases, guaranteed Rare+ slots, and fallback pools.
 */
internal fun rollCardForPack(
    catalog: List<HorrorCard>,
    packTier: PackTier,
    rarePlusOnly: Boolean,
    random: Random = Random.Default
): HorrorCard {
    val cursedPool = catalog.filter { it.rarity == Rarity.CURSED }
    if (cursedPool.isNotEmpty() && random.nextInt(AppConfig.CURSED_PULL_DENOMINATOR) == 0) {
        return pickWeightedCursedCard(cursedPool, random)
    }

    val standardCatalog = catalog.filter { it.rarity != Rarity.CURSED }
    if (standardCatalog.isEmpty()) {
        return cursedPool.first()
    }

    val rarity = when {
        rarePlusOnly -> rollRarePlusStandardRarity(random)
        else -> rollStandardRarityFromMap(AppConfig.dropRatesForPack(packTier.id), random)
    }
    val exactPool = standardCatalog.filter { it.rarity == rarity }
    val candidatePool = if (exactPool.isNotEmpty()) {
        exactPool
    } else if (rarePlusOnly) {
        standardCatalog.filter { it.rarity.rank >= Rarity.RARE.rank }.ifEmpty { standardCatalog }
    } else {
        standardCatalog
    }
    return pickWeightedStandardCard(candidatePool, packTier, random)
}

private fun pickWeightedCursedCard(cursedPool: List<HorrorCard>, random: Random): HorrorCard {
    if (cursedPool.size <= 1) return cursedPool.first()
    val weights = cursedPool.map { it.pullWeight.coerceAtLeast(0.0) }
    val total = weights.sum()
    if (total <= 0.0) return cursedPool[random.nextInt(cursedPool.size)]
    var roll = random.nextDouble(0.0, total)
    for (i in cursedPool.indices) {
        roll -= weights[i]
        if (roll <= 0.0) return cursedPool[i]
    }
    return cursedPool.last()
}

private fun pickWeightedStandardCard(
    pool: List<HorrorCard>,
    packTier: PackTier,
    random: Random
): HorrorCard {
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

private fun rollStandardRarityFromMap(rates: Map<Rarity, Double>, random: Random): Rarity {
    val standardRarities = Rarity.entries.filter { it != Rarity.CURSED }
    val total = standardRarities.sumOf { rates[it] ?: 0.0 }
    val roll = random.nextDouble(0.0, total.coerceAtLeast(1.0))
    var cumulative = 0.0
    for (rarity in standardRarities) {
        cumulative += rates[rarity] ?: 0.0
        if (roll < cumulative) return rarity
    }
    return Rarity.COMMON
}

private fun rollRarePlusStandardRarity(random: Random): Rarity {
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

