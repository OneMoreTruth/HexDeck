package com.example.service

import com.example.config.AppConfig
import com.example.data.CardRoster
import com.example.model.BattleMatch
import com.example.model.BattleRoundResult
import com.example.model.BattleSummary
import com.example.model.HorrorCard
import com.example.model.RoundOutcome
import com.example.model.StatCategory

/**
 * Deterministic 3-round Top Trumps clash resolver shared by Bots, Strangers, and Friends duels.
 * Guarantees host and guest see identical stat categories, round outcomes, and rarity tiebreaks.
 */
fun resolveBattleSummary(
    playerCards: List<HorrorCard>,
    opponentCards: List<HorrorCard>,
    categories: List<StatCategory>,
    opponentName: String,
    modeLabel: String,
    winCoins: Int,
    lossCoins: Int
): BattleSummary {
    val rounds = mutableListOf<BattleRoundResult>()
    var playerWins = 0
    var opponentWins = 0

    val roundCount = minOf(AppConfig.BATTLE_DECK_SIZE, playerCards.size, opponentCards.size)
    for (i in 0 until roundCount) {
        val category = categories.getOrElse(i) { StatCategory.entries[i % StatCategory.entries.size] }
        val pCard = playerCards[i]
        val oCard = opponentCards[i]
        val pStat = pCard.statValue(category)
        val oStat = oCard.statValue(category)
        var tiebreak = false
        val outcome = when {
            pStat > oStat -> RoundOutcome.WIN
            pStat < oStat -> RoundOutcome.LOSS
            pCard.rarity.rank > oCard.rarity.rank -> {
                tiebreak = true
                RoundOutcome.WIN
            }
            pCard.rarity.rank < oCard.rarity.rank -> {
                tiebreak = true
                RoundOutcome.LOSS
            }
            else -> RoundOutcome.DRAW
        }
        if (outcome == RoundOutcome.WIN) playerWins++
        if (outcome == RoundOutcome.LOSS) opponentWins++

        rounds.add(
            BattleRoundResult(
                roundNumber = i + 1,
                statCategory = category,
                playerCard = pCard,
                aiCard = oCard,
                playerStat = pStat,
                aiStat = oStat,
                outcome = outcome,
                wonByRarityTiebreak = tiebreak
            )
        )
    }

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

fun buildPvpSummary(
    match: BattleMatch,
    viewerIsHost: Boolean,
    catalog: List<HorrorCard>
): BattleSummary {
    val byId = catalog.associateBy { it.id }
    val hostCards = match.hostDeck.mapNotNull { byId[it] ?: CardRoster.getById(it, catalog) }
    val guestCards = match.guestDeck.orEmpty().mapNotNull { byId[it] ?: CardRoster.getById(it, catalog) }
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
        lossCoins = AppConfig.BATTLE_PVP_LOSS_COINS
    )
}
