package com.example.model

/**
 * Deterministic Account Progression engine for HexDeck.
 *
 * Computes level thresholds, gothic ranks & collector titles, level-up rewards
 * (Coins + Crypt Packs), XP payouts across every gameplay loop, and trackable
 * collector challenges.
 */
data class LevelReward(
    val targetLevel: Int,
    val coins: Int,
    val cryptPacks: Int
)

data class AccountProgressSnapshot(
    val totalXp: Int,
    val level: Int,
    val xpIntoLevel: Int,
    val xpRequiredForNextLevel: Int,
    val xpToNextLevel: Int,
    val progressFraction: Float,
    val rankBadge: String,
    val title: String,
    val nextLevelReward: LevelReward
)

data class XpRewardOutcome(
    val xpGained: Int,
    val newTotalXp: Int,
    val previousLevel: Int,
    val newLevel: Int,
    val levelUpCoinsEarned: Int,
    val levelUpPacksEarned: Int,
    val reason: String
) {
    val didLevelUp: Boolean get() = newLevel > previousLevel
}

enum class ChallengeMetric {
    PACKS_OPENED,
    UNIQUE_CARDS,
    BATTLE_WINS,
    TRADES_COMPLETED,
    CARDS_BURNED,
    ACTIVE_FRIENDS
}

data class ProgressionChallenge(
    val id: String,
    val title: String,
    val description: String,
    val metric: ChallengeMetric,
    val target: Int,
    val xpReward: Int
)

data class ChallengeProgress(
    val challenge: ProgressionChallenge,
    val currentValue: Int,
    val isClaimed: Boolean
) {
    val clampedValue: Int get() = currentValue.coerceAtMost(challenge.target)
    val isCompleted: Boolean get() = currentValue >= challenge.target
    val isClaimable: Boolean get() = isCompleted && !isClaimed
    val fraction: Float
        get() = if (challenge.target <= 0) 1f else (clampedValue.toFloat() / challenge.target.toFloat()).coerceIn(0f, 1f)
}

object AccountProgression {
    const val MAX_LEVEL = 1000

    // XP payouts across all core gameplay loops
    const val XP_PACK_OPENED = 60
    const val XP_NEW_CARD_DISCOVERED = 40
    const val XP_BATTLE_WIN = 100
    const val XP_BATTLE_DRAW = 50
    const val XP_BATTLE_LOSS = 30
    const val XP_TRADE_COMPLETED = 75
    const val XP_TRADE_LISTED = 25
    const val XP_GIFT_SENT = 20
    const val XP_DAILY_TRIBUTE = 40
    const val XP_DUPLICATE_BURNED = 10
    const val XP_BULK_BURN_CAP = 150

    fun bonusXpForRarity(rarity: Rarity): Int = when (rarity) {
        Rarity.COMMON -> 0
        Rarity.UNCOMMON -> 5
        Rarity.RARE -> 15
        Rarity.ULTRA_RARE -> 35
        Rarity.LEGENDARY -> 75
        Rarity.CURSED -> 250
    }

    /** XP required to advance from [level] to [level] + 1 (steeper progression curve). */
    fun xpRequiredForLevelStep(level: Int): Int {
        val safeLevel = level.coerceIn(1, MAX_LEVEL)
        val step = safeLevel - 1
        return 400 + step * 200 + (step * step * 15)
    }

    /** Cumulative XP required to reach [targetLevel] (Level 1 starts at 0 XP). */
    fun cumulativeXpForLevel(targetLevel: Int): Int {
        val safeTarget = targetLevel.coerceIn(1, MAX_LEVEL)
        var total = 0
        for (lvl in 1 until safeTarget) {
            total += xpRequiredForLevelStep(lvl)
        }
        return total
    }

    /** Computes the full progression snapshot from raw total [totalXp]. */
    fun snapshotFromXp(totalXp: Int): AccountProgressSnapshot {
        val safeXp = totalXp.coerceAtLeast(0)
        var level = 1
        var remaining = safeXp
        while (level < MAX_LEVEL) {
            val needed = xpRequiredForLevelStep(level)
            if (remaining >= needed) {
                remaining -= needed
                level += 1
            } else {
                break
            }
        }
        val requiredNext = xpRequiredForLevelStep(level)
        val toNext = (requiredNext - remaining).coerceAtLeast(0)
        val fraction = if (requiredNext > 0) (remaining.toFloat() / requiredNext.toFloat()).coerceIn(0f, 1f) else 1f
        return AccountProgressSnapshot(
            totalXp = safeXp,
            level = level,
            xpIntoLevel = remaining,
            xpRequiredForNextLevel = requiredNext,
            xpToNextLevel = toNext,
            progressFraction = fraction,
            rankBadge = rankBadgeForLevel(level),
            title = titleForLevel(level),
            nextLevelReward = rewardForLevel(level + 1)
        )
    }

    fun rankBadgeForLevel(level: Int): String = when {
        level >= 30 -> "ELDER CURATOR"
        level >= 23 -> "BLOOD SOVEREIGN"
        level >= 17 -> "RELIC WARDEN"
        level >= 12 -> "CRYPT KEEPER"
        level >= 8 -> "BONE ARCHIVIST"
        level >= 4 -> "CRYPT WATCHER"
        else -> "GRAVE INITIATE"
    }

    fun titleForLevel(level: Int): String = when {
        level >= 30 -> "The Immortal Archivist"
        level >= 23 -> "The Crimson Sovereign"
        level >= 17 -> "The Ossuary Lord"
        level >= 12 -> "The Grave Collector"
        level >= 8 -> "The Reliquary Scribe"
        level >= 4 -> "The Shroud Seeker"
        else -> "The Lantern Bearer"
    }

    /** Reward granted automatically upon reaching [targetLevel] (>= 2). */
    fun rewardForLevel(targetLevel: Int): LevelReward {
        val safeLevel = targetLevel.coerceIn(2, MAX_LEVEL + 1)
        val coins = 100 + ((safeLevel - 1) / 2) * 25
        val cryptPacks = if (safeLevel % 5 == 0) 2 else 1
        return LevelReward(
            targetLevel = safeLevel,
            coins = coins,
            cryptPacks = cryptPacks
        )
    }

    /**
     * Applies [xpDelta] to [currentXp] (respecting any stored [currentLevel]) and calculates
     * cumulative Coins & Crypt Packs earned across every newly crossed level.
     */
    fun computeXpAward(
        currentXp: Int,
        currentLevel: Int,
        xpDelta: Int,
        reason: String
    ): XpRewardOutcome {
        val safeXp = currentXp.coerceAtLeast(0)
        val safeDelta = xpDelta.coerceAtLeast(0)
        val previousSnapshot = snapshotFromXp(safeXp)
        val previousLevel = maxOf(currentLevel.coerceAtLeast(1), previousSnapshot.level)
        val newTotalXp = safeXp + safeDelta
        val newSnapshot = snapshotFromXp(newTotalXp)
        val newLevel = maxOf(previousLevel, newSnapshot.level)

        var coinsEarned = 0
        var packsEarned = 0
        if (newLevel > previousLevel) {
            for (lvl in (previousLevel + 1)..newLevel) {
                val reward = rewardForLevel(lvl)
                coinsEarned += reward.coins
                packsEarned += reward.cryptPacks
            }
        }

        return XpRewardOutcome(
            xpGained = safeDelta,
            newTotalXp = newTotalXp,
            previousLevel = previousLevel,
            newLevel = newLevel,
            levelUpCoinsEarned = coinsEarned,
            levelUpPacksEarned = packsEarned,
            reason = reason
        )
    }

    /** Calculates XP earned from opening a pack of pulled cards. */
    fun xpForPackPulls(pulls: List<PulledCard>): Int {
        val newCardXp = pulls.count { it.isNew } * XP_NEW_CARD_DISCOVERED
        val rarityXp = pulls.sumOf { bonusXpForRarity(it.card.rarity) }
        return XP_PACK_OPENED + newCardXp + rarityXp
    }

    val challenges: List<ProgressionChallenge> = listOf(
        ProgressionChallenge(
            id = "pack_opener_1",
            title = "First Rip",
            description = "Open your first booster pack",
            metric = ChallengeMetric.PACKS_OPENED,
            target = 1,
            xpReward = 100
        ),
        ProgressionChallenge(
            id = "pack_opener_5",
            title = "Coffin Breaker",
            description = "Open 5 booster packs",
            metric = ChallengeMetric.PACKS_OPENED,
            target = 5,
            xpReward = 200
        ),
        ProgressionChallenge(
            id = "pack_opener_15",
            title = "Relentless Ripper",
            description = "Open 15 booster packs",
            metric = ChallengeMetric.PACKS_OPENED,
            target = 15,
            xpReward = 350
        ),
        ProgressionChallenge(
            id = "collector_10",
            title = "Novice Vault",
            description = "Collect 10 unique horror cards",
            metric = ChallengeMetric.UNIQUE_CARDS,
            target = 10,
            xpReward = 150
        ),
        ProgressionChallenge(
            id = "collector_25",
            title = "Ossuary Curator",
            description = "Collect 25 unique horror cards",
            metric = ChallengeMetric.UNIQUE_CARDS,
            target = 25,
            xpReward = 275
        ),
        ProgressionChallenge(
            id = "collector_50",
            title = "Grave Archivist",
            description = "Collect 50 unique horror cards",
            metric = ChallengeMetric.UNIQUE_CARDS,
            target = 50,
            xpReward = 450
        ),
        ProgressionChallenge(
            id = "collector_100",
            title = "Master of the Crypt",
            description = "Collect 100 unique horror cards",
            metric = ChallengeMetric.UNIQUE_CARDS,
            target = 100,
            xpReward = 750
        ),
        ProgressionChallenge(
            id = "battle_win_1",
            title = "First Blood",
            description = "Win 1 arena battle",
            metric = ChallengeMetric.BATTLE_WINS,
            target = 1,
            xpReward = 150
        ),
        ProgressionChallenge(
            id = "battle_win_5",
            title = "Arena Executioner",
            description = "Win 5 arena battles",
            metric = ChallengeMetric.BATTLE_WINS,
            target = 5,
            xpReward = 275
        ),
        ProgressionChallenge(
            id = "battle_win_15",
            title = "Lord of the Pit",
            description = "Win 15 arena battles",
            metric = ChallengeMetric.BATTLE_WINS,
            target = 15,
            xpReward = 450
        ),
        ProgressionChallenge(
            id = "trader_1",
            title = "Pact Sealed",
            description = "Complete 1 friend trade",
            metric = ChallengeMetric.TRADES_COMPLETED,
            target = 1,
            xpReward = 175
        ),
        ProgressionChallenge(
            id = "trader_5",
            title = "Black-Market Broker",
            description = "Complete 5 friend trades",
            metric = ChallengeMetric.TRADES_COMPLETED,
            target = 5,
            xpReward = 350
        ),
        ProgressionChallenge(
            id = "alchemist_5",
            title = "Soul Alchemist",
            description = "Burn 5 duplicate cards for Shards",
            metric = ChallengeMetric.CARDS_BURNED,
            target = 5,
            xpReward = 150
        ),
        ProgressionChallenge(
            id = "alchemist_25",
            title = "Pyre Master",
            description = "Burn 25 duplicate cards for Shards",
            metric = ChallengeMetric.CARDS_BURNED,
            target = 25,
            xpReward = 300
        ),
        ProgressionChallenge(
            id = "friends_3",
            title = "Coven Circle",
            description = "Have 3 accepted friends",
            metric = ChallengeMetric.ACTIVE_FRIENDS,
            target = 3,
            xpReward = 225
        )
    )

    fun challengeById(id: String): ProgressionChallenge? = challenges.firstOrNull { it.id == id }

    fun evaluateChallenges(
        player: PlayerProfile,
        ownedUniqueCards: Int,
        activeFriendsCount: Int
    ): List<ChallengeProgress> {
        val claimedSet = player.claimedChallengeIds.toSet()
        return challenges.map { challenge ->
            val current = when (challenge.metric) {
                ChallengeMetric.PACKS_OPENED -> player.packsOpened
                ChallengeMetric.UNIQUE_CARDS -> ownedUniqueCards
                ChallengeMetric.BATTLE_WINS -> player.wins
                ChallengeMetric.TRADES_COMPLETED -> player.tradesCompleted
                ChallengeMetric.CARDS_BURNED -> player.cardsBurned
                ChallengeMetric.ACTIVE_FRIENDS -> activeFriendsCount
            }
            ChallengeProgress(
                challenge = challenge,
                currentValue = current,
                isClaimed = challenge.id in claimedSet
            )
        }.sortedWith(
            compareByDescending<ChallengeProgress> { it.isClaimable }
                .thenBy { it.isClaimed }
                .thenByDescending { it.fraction }
        )
    }

    fun upcomingRewards(currentLevel: Int, count: Int = 5): List<LevelReward> {
        val start = currentLevel.coerceAtLeast(1) + 1
        return (0 until count).map { offset -> rewardForLevel(start + offset) }
    }
}
