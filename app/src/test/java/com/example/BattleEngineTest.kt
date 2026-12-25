package com.example

import com.example.config.AppConfig
import com.example.data.CardRoster
import com.example.model.BattleHandCard
import com.example.model.BotDifficulty
import com.example.model.CardCategory
import com.example.model.CardStats
import com.example.model.DuelTurnPhase
import com.example.model.HorrorCard
import com.example.model.Rarity
import com.example.model.RoundOutcome
import com.example.model.StatCategory
import com.example.service.buildBotDeck
import com.example.service.chooseBotCard
import com.example.service.resolveBattleSummary
import com.example.service.resolveSingleRound
import com.example.ui.BattleStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BattleEngineTest {

    private fun testCard(
        id: String,
        rarity: Rarity,
        power: Int = 50,
        health: Int = 50,
        fear: Int = 50,
        speed: Int = 50,
        occult: Int = 50
    ) = HorrorCard(
        id = id,
        name = id,
        rarity = rarity,
        category = CardCategory.ORIGINAL,
        imageUrl = "/cards/$id.png",
        lore = "Lore",
        stats = CardStats(
            power = power,
            health = health,
            fear = fear,
            speed = speed,
            occult = occult
        )
    )

    @Test
    fun battleConfigUsesSixCardHandAndFiveRounds() {
        assertEquals(6, AppConfig.BATTLE_DECK_SIZE)
        assertEquals(5, AppConfig.BATTLE_ROUNDS)
    }

    @Test
    fun buildBotDeckAlwaysProducesSixCardsForEveryDifficulty() {
        val catalog = CardRoster.allCards
        val playerCards = catalog.take(AppConfig.BATTLE_DECK_SIZE)
        BotDifficulty.entries.forEach { diff ->
            val botDeck = buildBotDeck(playerCards, catalog, diff, Random(42))
            assertEquals("Expected 6 cards for $diff", AppConfig.BATTLE_DECK_SIZE, botDeck.size)
        }
    }

    @Test
    fun resolveSingleRoundHandlesDirectWinsLossesAndRarityTiebreaks() {
        val stronger = testCard("a", Rarity.COMMON, power = 80)
        val weaker = testCard("b", Rarity.LEGENDARY, power = 60)
        val directWin = resolveSingleRound(1, StatCategory.POWER, stronger, weaker, playerLed = true)
        assertEquals(RoundOutcome.WIN, directWin.outcome)
        assertFalse(directWin.wonByRarityTiebreak)
        assertTrue(directWin.playerLed)

        val sameStatHighRarity = testCard("c", Rarity.LEGENDARY, fear = 70)
        val sameStatLowRarity = testCard("d", Rarity.RARE, fear = 70)
        val rarityWin = resolveSingleRound(2, StatCategory.FEAR, sameStatHighRarity, sameStatLowRarity, playerLed = false)
        assertEquals(RoundOutcome.WIN, rarityWin.outcome)
        assertTrue(rarityWin.wonByRarityTiebreak)
        assertFalse(rarityWin.playerLed)

        val sameStatSameRarity = testCard("e", Rarity.RARE, fear = 70)
        val draw = resolveSingleRound(3, StatCategory.FEAR, sameStatLowRarity, sameStatSameRarity)
        assertEquals(RoundOutcome.DRAW, draw.outcome)
        assertFalse(draw.wonByRarityTiebreak)
    }

    @Test
    fun resolveBattleSummaryRunsFiveAlternatingRounds() {
        val catalog = CardRoster.allCards
        val playerSix = catalog.take(6)
        val oppSix = catalog.drop(6).take(6)
        val categories = StatCategory.entries.toList()

        val summary = resolveBattleSummary(
            playerCards = playerSix,
            opponentCards = oppSix,
            categories = categories,
            opponentName = "Shadow",
            modeLabel = "Bot Arena",
            winCoins = 60,
            lossCoins = 20,
            playerLeadsFirstRound = true
        )

        assertEquals(5, summary.rounds.size)
        assertEquals(listOf(true, false, true, false, true), summary.rounds.map { it.playerLed })
    }

    @Test
    fun nightmareBotPicksMinimalWinningCounterOrDumpsLowestWhenUnbeatable() {
        val playerLead = testCard("player", Rarity.RARE, speed = 70)
        val weakBot = BattleHandCard(0, testCard("weak", Rarity.COMMON, speed = 40, power = 30, health = 30, fear = 30, occult = 30))
        val exactCounter = BattleHandCard(1, testCard("exact", Rarity.RARE, speed = 74, power = 55, health = 55, fear = 55, occult = 55))
        val overkillAce = BattleHandCard(2, testCard("ace", Rarity.LEGENDARY, speed = 98, power = 95, health = 95, fear = 95, occult = 95))

        val picked = chooseBotCard(
            remainingBotHand = listOf(weakBot, exactCounter, overkillAce),
            category = StatCategory.SPEED,
            difficulty = BotDifficulty.NIGHTMARE,
            revealedPlayerCard = playerLead,
            random = Random(7)
        )
        assertEquals("exact", picked.card.id)

        val unbeatable = testCard("unbeatable", Rarity.LEGENDARY, speed = 99)
        val dumpPick = chooseBotCard(
            remainingBotHand = listOf(weakBot, exactCounter, overkillAce),
            category = StatCategory.SPEED,
            difficulty = BotDifficulty.NIGHTMARE,
            revealedPlayerCard = unbeatable,
            random = Random(7)
        )
        assertEquals("weak", dumpPick.card.id)
    }

    @Test
    fun activeDuelAlternatesLeadAndCounterTurnPhasesAcrossFiveRounds() {
        val hand = CardRoster.allCards.take(6).mapIndexed { idx, card -> BattleHandCard(idx, card) }
        val oppHand = CardRoster.allCards.drop(6).take(6).mapIndexed { idx, card -> BattleHandCard(idx, card) }

        val r1Host = BattleStage.ActiveDuel(
            matchId = null,
            viewerIsHost = true,
            opponentName = "Bot",
            modeLabel = "Bot Arena",
            winCoins = 60,
            lossCoins = 20,
            botDifficulty = BotDifficulty.HUNTER,
            categories = StatCategory.entries.toList(),
            playerHand = hand,
            opponentHand = oppHand,
            currentRoundIndex = 0
        )
        assertTrue(r1Host.playerLeadsThisRound)
        assertEquals(DuelTurnPhase.YOUR_LEAD, r1Host.turnPhase)

        val r1WaitingCounter = r1Host.copy(pendingPlayerCard = hand[0])
        assertEquals(DuelTurnPhase.WAITING_OPPONENT_COUNTER, r1WaitingCounter.turnPhase)

        val r2WaitingOppLead = r1Host.copy(currentRoundIndex = 1)
        assertFalse(r2WaitingOppLead.playerLeadsThisRound)
        assertEquals(DuelTurnPhase.WAITING_OPPONENT_LEAD, r2WaitingOppLead.turnPhase)

        val r2YourCounter = r2WaitingOppLead.copy(pendingOpponentCard = oppHand[0])
        assertEquals(DuelTurnPhase.YOUR_COUNTER, r2YourCounter.turnPhase)
    }
}
