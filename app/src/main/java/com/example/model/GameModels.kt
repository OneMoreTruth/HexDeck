package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.config.AppConfig
import com.example.ui.theme.RarityCommonColor
import com.example.ui.theme.RarityLegendaryBlood
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.RarityRareColor
import com.example.ui.theme.RarityUltraRareColor
import com.example.ui.theme.RarityUncommonColor
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class Rarity(
    val key: String,
    val displayName: String,
    val rank: Int,
    val color: Color,
    val secondaryColor: Color,
    val shortCode: String
) {
    COMMON("common", "Common", 1, RarityCommonColor, Color(0xFF505459), "C"),
    UNCOMMON("uncommon", "Uncommon", 2, RarityUncommonColor, Color(0xFF6E3E26), "U"),
    RARE("rare", "Rare", 3, RarityRareColor, Color(0xFF30523F), "R"),
    ULTRA_RARE("ultra_rare", "Ultra Rare", 4, RarityUltraRareColor, Color(0xFF4F3058), "UR"),
    LEGENDARY("legendary", "Legendary", 5, RarityLegendaryGold, RarityLegendaryBlood, "L");

    val dropRatePercent: Double get() = AppConfig.RARITY_DROP_RATES[this] ?: 0.0
    val burnValue: Int get() = AppConfig.RARITY_BURN_VALUES[this] ?: 10
    val craftCost: Int get() = AppConfig.RARITY_CRAFT_COSTS[this] ?: 40

    companion object {
        fun fromRaw(raw: String?): Rarity =
            entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) || it.key.equals(raw, ignoreCase = true)
            } ?: COMMON
    }
}

enum class CardCategory(
    val key: String,
    val displayName: String
) {
    PUBLIC_DOMAIN("public_domain", "Public Domain"),
    FOLKLORE("folklore", "Folklore"),
    ORIGINAL("original", "Original");

    companion object {
        fun fromRaw(raw: String?): CardCategory =
            entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) || it.key.equals(raw, ignoreCase = true)
            } ?: ORIGINAL
    }
}

enum class StatCategory(val label: String, val shortLabel: String) {
    POWER("Power", "PWR"),
    HEALTH("Health", "HP"),
    FEAR("Fear", "FEAR"),
    SPEED("Speed", "SPD"),
    OCCULT("Occult", "OCC")
}

data class CardStats(
    val power: Int,
    val health: Int,
    val fear: Int,
    val speed: Int,
    val occult: Int
) {
    val total: Int get() = power + health + fear + speed + occult

    fun valueFor(category: StatCategory): Int = when (category) {
        StatCategory.POWER -> power
        StatCategory.HEALTH -> health
        StatCategory.FEAR -> fear
        StatCategory.SPEED -> speed
        StatCategory.OCCULT -> occult
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreCardDoc(
    @DocumentId val id: String = "",
    val slug: String = "",
    val name: String = "",
    val rarity: String = "common",
    val category: String = "original",
    val imageUrl: String = "",
    val lore: String = "",
    val cardNumber: Long = 0L,
    val stats: Map<String, Long>? = null,
    val power: Long = 0L,
    val health: Long = 0L,
    val fear: Long = 0L,
    val speed: Long = 0L,
    val occult: Long = 0L
) {
    fun toDomain(): HorrorCard {
        val resolvedSlug = slug.ifBlank { id }
        val resolvedStats = CardStats(
            power = (stats?.get("power") ?: power).toInt(),
            health = (stats?.get("health") ?: health).toInt(),
            fear = (stats?.get("fear") ?: fear).toInt(),
            speed = (stats?.get("speed") ?: speed).toInt(),
            occult = (stats?.get("occult") ?: occult).toInt()
        )
        return HorrorCard(
            id = resolvedSlug,
            slug = resolvedSlug,
            cardNumber = cardNumber.toInt().coerceAtLeast(0),
            name = name.ifBlank { resolvedSlug },
            rarity = Rarity.fromRaw(rarity),
            category = CardCategory.fromRaw(category),
            imageUrl = imageUrl,
            lore = lore,
            stats = resolvedStats
        )
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreUserDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val friendCode: String = "",
    val coins: Long = AppConfig.STARTING_COINS.toLong(),
    val shards: Long = AppConfig.STARTING_SHARDS.toLong(),
    val wins: Long = 0L,
    val losses: Long = 0L,
    val packsOpened: Long = 0L,
    val freePacks: Long? = null,
    val lastTimedPackClaimAt: Timestamp? = null,
    val friendMilestoneClaimed: Boolean? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreOwnedCardDoc(
    @DocumentId val docId: String = "",
    val cardId: String = "",
    val quantity: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreTradeListingDoc(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerCode: String = "",
    val offeredCardId: String = "",
    val wantedCardId: String? = null,
    val wantedCoins: Long? = null,
    val targetFriendCode: String? = null,
    val targetFriendId: String? = null,
    val friendshipId: String? = null,
    val status: String = "ACTIVE",
    val buyerId: String? = null,
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreFriendRequestDoc(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val senderCode: String = "",
    val recipientId: String = "",
    val recipientName: String = "",
    val recipientCode: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreFriendshipDoc(
    @DocumentId val id: String = "",
    val memberIds: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val memberCodes: Map<String, String> = emptyMap(),
    val status: String = "ACTIVE",
    val blockedBy: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreFriendChatMessageDoc(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreTradeHistoryDoc(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val sellerId: String = "",
    val buyerId: String? = null,
    val offeredCardId: String = "",
    val wantedCardId: String? = null,
    val wantedCoins: Long? = null,
    val outcome: String = "COMPLETED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreBattleMatchDoc(
    @DocumentId val id: String = "",
    val mode: String = "PUBLIC",
    val roomCode: String = "",
    val status: String = "WAITING",
    val hostId: String = "",
    val hostName: String = "",
    val hostCode: String = "",
    val hostDeck: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    val guestId: String? = null,
    val guestName: String? = null,
    val guestCode: String? = null,
    val guestDeck: List<String>? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class BattleMatch(
    val id: String,
    val mode: String,
    val roomCode: String,
    val status: String,
    val hostId: String,
    val hostName: String,
    val hostCode: String,
    val hostDeck: List<String>,
    val categories: List<String>,
    val guestId: String?,
    val guestName: String?,
    val guestCode: String?,
    val guestDeck: List<String>?,
    val isMine: Boolean,
    val createdAt: Long
)

enum class BattleMode(val label: String) {
    BOT("Bots"),
    STRANGER("Strangers"),
    FRIEND("Friends")
}

enum class BotDifficulty(
    val label: String,
    val subtitle: String,
    val winCoins: Int,
    val lossCoins: Int,
    val rivalName: String
) {
    NOVICE(
        label = "Novice",
        subtitle = "Easy · +${AppConfig.BATTLE_NOVICE_WIN_COINS} Coins",
        winCoins = AppConfig.BATTLE_NOVICE_WIN_COINS,
        lossCoins = AppConfig.BATTLE_NOVICE_LOSS_COINS,
        rivalName = "Crypt Initiate (Bot)"
    ),
    HUNTER(
        label = "Hunter",
        subtitle = "Balanced · +${AppConfig.BATTLE_WIN_COINS} Coins",
        winCoins = AppConfig.BATTLE_WIN_COINS,
        lossCoins = AppConfig.BATTLE_LOSS_COINS,
        rivalName = "Night Hunter (Bot)"
    ),
    NIGHTMARE(
        label = "Nightmare",
        subtitle = "Hard · +${AppConfig.BATTLE_NIGHTMARE_WIN_COINS} Coins",
        winCoins = AppConfig.BATTLE_NIGHTMARE_WIN_COINS,
        lossCoins = AppConfig.BATTLE_NIGHTMARE_LOSS_COINS,
        rivalName = "Abyssal Lord (Bot)"
    )
}

data class HorrorCard(
    val id: String,
    val slug: String = id,
    /** Authoritative roster card number (1..130). */
    val cardNumber: Int = 0,
    val name: String,
    val rarity: Rarity,
    val category: CardCategory,
    /** Path ready for custom PNG artwork (e.g., /cards/count-dracula.png). */
    val imageUrl: String,
    val lore: String,
    val stats: CardStats,
    /** Imported Android drawable resource when custom full-card artwork is bundled. */
    @param:DrawableRes val artResId: Int? = null
) {
    val power: Int get() = stats.power
    val health: Int get() = stats.health
    val fear: Int get() = stats.fear
    val speed: Int get() = stats.speed
    val occult: Int get() = stats.occult

    fun statValue(category: StatCategory): Int = stats.valueFor(category)

    val totalPower: Int get() = stats.total
}

enum class PackCurrency(val key: String, val label: String) {
    COINS("coins", "Coins"),
    SHARDS("shards", "Shards"),
    GEMS("gems", "Gems")
}

enum class PackTier(
    val id: String,
    val title: String,
    val tagline: String,
    val description: String,
    val cost: Int,
    val cardCount: Int,
    val guaranteeText: String,
    val poolFocus: String,
    val currency: PackCurrency,
    val oddsDisclosure: String,
    val accentColor: Color,
    val guaranteedRarePlus: Boolean = false,
    val gemCost: Int? = null,
    /** Optional per-pack drawable override; falls back to PackOpeningConfig.PACK_TEXTURE_RES_ID. */
    @param:DrawableRes val artResId: Int? = null
) {
    STANDARD(
        id = "standard-crypt",
        title = "Standard Crypt Pack",
        tagline = "The everyday coffin rip for building your binder.",
        description = "Five horror cards pulled from the full HexDeck catalog at baseline odds. Best for newcomers, steady coin spending, and gathering extra copies to burn for Soul Shards or list on the trade board.",
        cost = AppConfig.STANDARD_PACK_COST,
        cardCount = AppConfig.STANDARD_PACK_SIZE,
        guaranteeText = "Standard odds",
        poolFocus = "Full catalog",
        currency = PackCurrency.COINS,
        oddsDisclosure = "Uses base rarity weights. Duplicate burns yield Soul Shards.",
        accentColor = Color(0xFFA6A19A),
        guaranteedRarePlus = false,
        artResId = R.drawable.pack_standard_crypt
    ),
    GRAVEYARD_SHIFT(
        id = "graveyard-shift",
        title = "Graveyard Shift Pack",
        tagline = "Built for 1v1 clashes, not just shelf display.",
        description = "Tuned around Top Trumps matchups, raising your odds of pulling cards with spiked Power, Health, or Speed profiles.",
        cost = AppConfig.GRAVEYARD_SHIFT_PACK_COST,
        cardCount = AppConfig.GRAVEYARD_SHIFT_PACK_SIZE,
        guaranteeText = "Stat-tuned pool",
        poolFocus = "Duelist archetypes",
        currency = PackCurrency.COINS,
        oddsDisclosure = "Base rarity weights; higher appearance weight for combat/speed cards.",
        accentColor = Color(0xFF6D8394),
        artResId = R.drawable.pack_graveyard_shift
    ),
    FOUND_FOOTAGE(
        id = "found-footage",
        title = "Found Footage Pack",
        tagline = "Grainy tapes, ringers in the dark, and things that shouldn't move.",
        description = "Weighted toward modern and original horror archetypes—slashers, haunted toys, urban legends, and cursed broadcasts.",
        cost = AppConfig.FOUND_FOOTAGE_PACK_COST,
        cardCount = AppConfig.FOUND_FOOTAGE_PACK_SIZE,
        guaranteeText = "Pool bias",
        poolFocus = "Original & modern horror",
        currency = PackCurrency.COINS,
        oddsDisclosure = "Base rarity weights; 3.5× appearance weight for original category cards.",
        accentColor = Color(0xFF4E8264),
        artResId = R.drawable.pack_found_footage
    ),
    OLD_WORLD_FOLIO(
        id = "old-world-folio",
        title = "Old World Folio",
        tagline = "Leather-bound myths from before the cameras rolled.",
        description = "Draws heavily from public-domain gothic icons, ancient folktales, and eldritch horrors with strong Occult and Fear lines.",
        cost = AppConfig.OLD_WORLD_FOLIO_PACK_COST,
        cardCount = AppConfig.OLD_WORLD_FOLIO_PACK_SIZE,
        guaranteeText = "Pool bias",
        poolFocus = "Public domain & folklore",
        currency = PackCurrency.COINS,
        oddsDisclosure = "Base rarity weights; 3.5× appearance weight for public domain & folklore cards.",
        accentColor = Color(0xFFA86442),
        artResId = R.drawable.pack_old_world_folio
    ),
    BLOOD_MOON(
        id = "blood-moon",
        title = "Blood Moon Pack",
        tagline = "Crimson skies, sharper teeth, and a guaranteed hit.",
        description = "A higher-stakes pack tuned toward mid- and upper-tier nightmares, guaranteeing at least one Rare or better in every rip.",
        cost = AppConfig.BLOOD_MOON_PACK_COST,
        cardCount = AppConfig.BLOOD_MOON_PACK_SIZE,
        guaranteeText = "1+ Rare or higher",
        poolFocus = "Full catalog (weighted up)",
        currency = PackCurrency.COINS,
        oddsDisclosure = "Slots 1–4 use base odds. Final slot rolls Rare+, normalized from Rare/Ultra Rare/Legendary.",
        accentColor = Color(0xFF8C3540),
        guaranteedRarePlus = true,
        artResId = R.drawable.pack_blood_moon
    ),
    BONE_BRASS_RELIQUARY(
        id = "bone-brass-reliquary",
        title = "Bone & Brass Reliquary",
        tagline = "Fewer cards. Far heavier weight in the dark.",
        description = "A tight vault pack stripped of filler with noticeably stronger odds for Ultra Rare and Legendary pulls.",
        cost = AppConfig.BONE_BRASS_RELIQUARY_SHARD_COST,
        cardCount = AppConfig.BONE_BRASS_RELIQUARY_SIZE,
        guaranteeText = "Boosted high-tier odds",
        poolFocus = "High-rarity chase",
        currency = PackCurrency.SHARDS,
        oddsDisclosure = "Reduced 3-card count with elevated Ultra Rare (18%) and Legendary (6%) rates. Gem option coming soon.",
        accentColor = Color(0xFF7C5187),
        gemCost = AppConfig.BONE_BRASS_RELIQUARY_GEM_COST,
        artResId = R.drawable.pack_bone_brass_reliquary
    ),
    CURSED_FOIL_BUNDLE(
        id = "cursed-foil-bundle",
        title = "Cursed Foil Bundle",
        tagline = "Same nightmares, dressed for the trade showcase.",
        description = "A compact collector's drop focused on foil/border finishes, elevated rarity chances, and a +${AppConfig.CURSED_FOIL_DUP_SHARD_BONUS} duplicate Shard cushion.",
        cost = AppConfig.CURSED_FOIL_BUNDLE_GEM_COST,
        cardCount = AppConfig.CURSED_FOIL_BUNDLE_SIZE,
        guaranteeText = "Foil/variant focus",
        poolFocus = "Collector & trade",
        currency = PackCurrency.GEMS,
        oddsDisclosure = "3-card bundle with elevated odds & +${AppConfig.CURSED_FOIL_DUP_SHARD_BONUS} Shards per duplicate. Gems & pricing TBD (coming soon).",
        accentColor = Color(0xFFB08B58),
        gemCost = AppConfig.CURSED_FOIL_BUNDLE_GEM_COST,
        artResId = R.drawable.pack_cursed_foil_bundle
    );

    val usesShards: Boolean get() = currency == PackCurrency.SHARDS
    val isGemsOnly: Boolean get() = currency == PackCurrency.GEMS
    val acceptsGems: Boolean get() = gemCost != null
    val dropRates: Map<Rarity, Double> get() = AppConfig.dropRatesForPack(id)

    fun shortTitle(): String = title.removeSuffix(" Pack")
}

data class PulledCard(
    val card: HorrorCard,
    val isNew: Boolean,
    val newTotalOwned: Int,
    val isRevealed: Boolean = false
)

data class PlayerProfile(
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val friendCode: String = "",
    val coins: Int = AppConfig.STARTING_COINS,
    val shards: Int = AppConfig.STARTING_SHARDS,
    val gems: Int = AppConfig.STARTING_GEMS,
    val wins: Int = 0,
    val losses: Int = 0,
    val packsOpened: Int = 0,
    val freePacks: Int = AppConfig.STARTING_FREE_PACKS,
    val lastTimedPackClaimAtMs: Long? = null,
    val friendMilestoneClaimed: Boolean = false
) {
    /** Epoch ms when the next 4-hour timed free pack becomes claimable (null = ready now). */
    val nextTimedFreePackAtMs: Long?
        get() = lastTimedPackClaimAtMs?.let { it + AppConfig.FREE_PACK_COOLDOWN_MS }

    fun timedFreePackRemainingMs(nowMs: Long = System.currentTimeMillis()): Long {
        val nextAt = nextTimedFreePackAtMs ?: return 0L
        return (nextAt - nowMs).coerceAtLeast(0L)
    }
}

fun formatCount(value: Int): String =
    String.format(java.util.Locale.US, "%,d", value)

fun formatPackCountdown(remainingMs: Long): String {
    val totalSeconds = (remainingMs / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return String.format(java.util.Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

const val TRADE_REQUEST_NO_OFFER = "request_only"

data class TradeListing(
    val id: String,
    val sellerId: String,
    val sellerName: String,
    val sellerCode: String,
    val isMine: Boolean,
    val offeredCardId: String,
    val wantedCardId: String?,
    val wantedCoins: Int?,
    val targetFriendCode: String?,
    val status: String,
    val createdAt: Long,
    val expiresAt: Long = 0L
) {
    val isCardRequest: Boolean get() = offeredCardId == TRADE_REQUEST_NO_OFFER
}

data class FriendRequest(
    val id: String,
    val senderId: String,
    val senderName: String,
    val senderCode: String,
    val recipientId: String,
    val recipientName: String,
    val recipientCode: String,
    val status: String,
    val createdAt: Long
)

data class FriendProfile(
    val id: String,
    val name: String,
    val friendCode: String,
    val status: String,
    val blockedBy: String? = null,
    val friendshipId: String = ""
)

data class FriendChatMessage(
    val id: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val isMine: Boolean,
    val createdAt: Long
)

data class TradeHistoryEntry(
    val id: String,
    val sellerId: String,
    val buyerId: String?,
    val offeredCardId: String,
    val wantedCardId: String?,
    val wantedCoins: Int?,
    val outcome: String,
    val createdAt: Long
) {
    val isCardRequest: Boolean get() = offeredCardId == TRADE_REQUEST_NO_OFFER
}

data class BulkBurnSummary(
    val cardsBurned: Int,
    val shardsEarned: Int
)

enum class RoundOutcome {
    WIN, LOSS, DRAW
}

data class BattleRoundResult(
    val roundNumber: Int,
    val statCategory: StatCategory,
    val playerCard: HorrorCard,
    val aiCard: HorrorCard,
    val playerStat: Int,
    val aiStat: Int,
    val outcome: RoundOutcome,
    val wonByRarityTiebreak: Boolean = false
)

data class BattleSummary(
    val rounds: List<BattleRoundResult>,
    val playerWins: Int,
    val aiWins: Int,
    val isVictory: Boolean,
    val coinsAwarded: Int,
    val opponentName: String,
    val modeLabel: String = "Bot Arena",
    val isDraw: Boolean = false
)

enum class BottomTab(val label: String) {
    HOME("Home"),
    COLLECTION("Collection"),
    MARKET("Market"),
    BATTLES("Battles"),
    PROFILE("Profile")
}

enum class MarketSubTab(val label: String) {
    PACKS("Packs"),
    TRADES("Trades")
}

enum class BinderSortOption(val label: String) {
    NUMBER("Number"),
    RARITY("Rarity"),
    POWER("Power"),
    NAME("Name")
}

enum class BinderOwnershipFilter(val label: String) {
    ALL("All"),
    OWNED("Owned"),
    MISSING("Missing")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
