package com.example.service

import com.example.config.AppConfig
import com.example.data.CardRoster
import com.example.model.BattleHandCard
import com.example.model.BattleMatch
import com.example.model.BattleRoundResult
import com.example.model.BattleSummary
import com.example.model.BotDifficulty
import com.example.model.HorrorCard
import com.example.model.RoundOutcome
import com.example.model.StatCategory
import kotlin.math.abs
import kotlin.random.Random

/**
 * Deterministic single-round Top Trumps resolver shared by Bots, Strangers, and Friends duels.
 * Guarantees host and guest see identical stat categories, round outcomes, and rarity tiebreaks.
 */
fun resolveSingleRound(
    roundNumber: Int,
    statCategory: StatCategory,
    playerCard: HorrorCard,
    opponentCard: HorrorCard,
    playerLed: Boolean = true
): BattleRoundResult {
    val pStat = playerCard.statValue(statCategory)
    val oStat = opponentCard.statValue(statCategory)
    var tiebreak = false
    val outcome = when {
        pStat > oStat -> RoundOutcome.WIN
        pStat < oStat -> RoundOutcome.LOSS
        playerCard.rarity.rank > opponentCard.rarity.rank -> {
            tiebreak = true
            RoundOutcome.WIN
        }
        playerCard.rarity.rank < opponentCard.rarity.rank -> {
            tiebreak = true
            RoundOutcome.LOSS
        }
        else -> RoundOutcome.DRAW
    }

    return BattleRoundResult(
        roundNumber = roundNumber,
        statCategory = statCategory,
        playerCard = playerCard,
        aiCard = opponentCard,
        playerStat = pStat,
        aiStat = oStat,
        outcome = outcome,
        wonByRarityTiebreak = tiebreak,
        playerLed = playerLed
    )
}

fun buildBattleSummaryFromRounds(
    rounds: List<BattleRoundResult>,
    opponentName: String,
    modeLabel: String,
    winCoins: Int,
    lossCoins: Int
): BattleSummary {
    val playerWins = rounds.count { it.outcome == RoundOutcome.WIN }
    val opponentWins = rounds.count { it.outcome == RoundOutcome.LOSS }
    val isDraw = playerWins == opponentWins
    val isVictory = playerWins > opponentWins
    val coinsAwarded = when {
        isVictory -> winCoins
        isDraw -> (winCoins + lossCoins) / 2
        else -> lossCoins
    }

    return BattleSummary(
        rounds = rounds,
        playerWins = playerWins,
        aiWins = opponentWins,
        isVictory = isVictory,
        coinsAwarded = coinsAwarded,
        opponentName = opponentName,
        modeLabel = modeLabel,
        isDraw = isDraw
    )
}

/**
 * Deterministic multi-round Top Trumps clash resolver shared by Bots, Strangers, and Friends duels.
 */
fun resolveBattleSummary(
    playerCards: List<HorrorCard>,
    opponentCards: List<HorrorCard>,
    categories: List<StatCategory>,
    opponentName: String,
    modeLabel: String,
    winCoins: Int,
    lossCoins: Int,
    playerLeadsFirstRound: Boolean = true
): BattleSummary {
    val roundCount = minOf(AppConfig.BATTLE_ROUNDS, playerCards.size, opponentCards.size)
    val rounds = (0 until roundCount).map { i ->
        val category = categories.getOrElse(i) { StatCategory.entries[i % StatCategory.entries.size] }
        val playerLed = if (playerLeadsFirstRound) i % 2 == 0 else i % 2 == 1
        resolveSingleRound(
            roundNumber = i + 1,
            statCategory = category,
            playerCard = playerCards[i],
            opponentCard = opponentCards[i],
            playerLed = playerLed
        )
    }
    return buildBattleSummaryFromRounds(
        rounds = rounds,
        opponentName = opponentName,
        modeLabel = modeLabel,
        winCoins = winCoins,
        lossCoins = lossCoins
    )
}

fun buildBotDeck(
    playerCards: List<HorrorCard>,
    catalog: List<HorrorCard>,
    difficulty: BotDifficulty,
    random: Random = Random.Default
): List<HorrorCard> {
    val deckSize = AppConfig.BATTLE_DECK_SIZE
    val avgPower = playerCards.map { it.totalPower }.average().takeIf { !it.isNaN() } ?: 280.0
    return when (difficulty) {
        BotDifficulty.NOVICE -> {
            catalog.sortedBy { it.totalPower }
                .take(maxOf(deckSize, catalog.size / 2 + 1))
                .shuffled(random)
                .let { pool -> List(deckSize) { idx -> pool[idx % pool.size] } }
        }
        BotDifficulty.HUNTER -> {
            catalog.sortedBy { abs(it.totalPower - avgPower) + random.nextInt(-22, 26) }
                .let { sorted -> List(deckSize) { idx -> sorted[idx % sorted.size] } }
                .shuffled(random)
        }
        BotDifficulty.NIGHTMARE -> {
            catalog.sortedByDescending { it.totalPower }
                .take(maxOf(deckSize, 12))
                .shuffled(random)
                .let { pool -> List(deckSize) { idx -> pool[idx % pool.size] } }
        }
    }
}

/**
 * Tactical card picker for AI opponents during alternating lead/counter rounds.
 */
fun chooseBotCard(
    remainingBotHand: List<BattleHandCard>,
    category: StatCategory,
    difficulty: BotDifficulty,
    revealedPlayerCard: HorrorCard?,
    random: Random = Random.Default
): BattleHandCard {
    require(remainingBotHand.isNotEmpty()) { "Bot hand cannot be empty" }
    if (remainingBotHand.size == 1) return remainingBotHand.first()

    if (revealedPlayerCard == null) {
        // Bot leads first
        return when (difficulty) {
            BotDifficulty.NOVICE -> remainingBotHand[random.nextInt(remainingBotHand.size)]
            BotDifficulty.HUNTER -> {
                val sorted = remainingBotHand.sortedByDescending { it.card.statValue(category) }
                val poolSize = minOf(3, sorted.size)
                sorted[random.nextInt(poolSize)]
            }
            BotDifficulty.NIGHTMARE -> {
                val sorted = remainingBotHand.sortedByDescending {
                    it.card.statValue(category) * 10 + it.card.rarity.rank
                }
                if (random.nextFloat() < 0.72f) sorted.first() else sorted[minOf(1, sorted.lastIndex)]
            }
        }
    } else {
        // Bot counters a revealed player card
        val playerVal = revealedPlayerCard.statValue(category)
        val winners = remainingBotHand.filter { candidate ->
            val botVal = candidate.card.statValue(category)
            botVal > playerVal || (botVal == playerVal && candidate.card.rarity.rank > revealedPlayerCard.rarity.rank)
        }
        return when (difficulty) {
            BotDifficulty.NOVICE -> {
                if (winners.isNotEmpty() && random.nextFloat() < 0.40f) {
                    winners[random.nextInt(winners.size)]
                } else {
                    remainingBotHand[random.nextInt(remainingBotHand.size)]
                }
            }
            BotDifficulty.HUNTER -> {
                if (winners.isNotEmpty() && random.nextFloat() < 0.80f) {
                    // Win efficiently without wasting strongest ace
                    winners.minBy { it.card.statValue(category) * 10 + it.card.rarity.rank }
                } else {
                    // Concede cheaply with lowest stat card
                    remainingBotHand.minBy { it.card.statValue(category) }
                }
            }
            BotDifficulty.NIGHTMARE -> {
                if (winners.isNotEmpty()) {
                    // Optimal minimal-overkill counter
                    winners.minBy {
                        (it.card.statValue(category) - playerVal) * 1000 + it.card.totalPower
                    }
                } else {
                    // Dump lowest overall card to preserve powerhouses for future rounds
                    remainingBotHand.minBy { it.card.totalPower }
                }
            }
        }
    }
}

fun buildPvpSummary(
    match: BattleMatch,
    viewerIsHost: Boolean,
    catalog: List<HorrorCard>
): BattleSummary {
    val byId = catalog.associateBy { it.id }
    val hostIds = if (match.hostMoves.isNotEmpty()) match.hostMoves else match.hostDeck
    val guestIds = if (match.guestMoves.isNotEmpty()) match.guestMoves else match.guestDeck.orEmpty()
    val hostCards = hostIds.mapNotNull { byId[it] ?: CardRoster.getById(it, catalog) }
    val guestCards = guestIds.mapNotNull { byId[it] ?: CardRoster.getById(it, catalog) }
    val categories = match.categories.mapNotNull { raw ->
        StatCategory.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
    }

    val playerCards = if (viewerIsHost) hostCards else guestCards
    val opponentCards = if (viewerIsHost) guestCards else hostCards
    val opponentName = if (viewerIsHost) {
        match.guestName?.ifBlank { "Challenger" } ?: "Challenger"
    } else {
        match.hostName.ifBlank { "Host" }
    }
    val modeLabel = if (match.mode == "FRIEND") "Friend Duel · ${match.roomCode}" else "Quick Match · Online"

    return resolveBattleSummary(
        playerCards = playerCards,
        opponentCards = opponentCards,
        categories = categories,
        opponentName = opponentName,
        modeLabel = modeLabel,
        winCoins = AppConfig.BATTLE_PVP_WIN_COINS,
        lossCoins = AppConfig.BATTLE_PVP_LOSS_COINS,
        playerLeadsFirstRound = viewerIsHost
    )
}
