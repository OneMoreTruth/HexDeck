package com.example

import com.example.config.AppConfig
import com.example.data.CardRoster
import com.example.model.CardCategory
import com.example.model.PackTier
import com.example.model.Rarity
import com.example.model.StatCategory
import com.example.service.resolveBattleSummary
import com.example.service.rollCardForPack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class CardRosterAuditTest {

    private data class SqlCardRow(
        val cardNumber: Int,
        val name: String,
        val poolTag: String,
        val rarity: String,
        val power: Int,
        val health: Int,
        val fear: Int,
        val speed: Int,
        val occult: Int,
        val pullWeight: Double,
        val lore: String
    )

    private class FixedCursedRollRandom(
        private val cursedOutcome: Int,
        private val fallback: Random = Random(42)
    ) : Random() {
        var cursedBoundObserved: Int? = null
        private var consumedFirstInt = false

        override fun nextBits(bitCount: Int): Int = fallback.nextBits(bitCount)

        override fun nextInt(until: Int): Int {
            if (!consumedFirstInt && until == AppConfig.CURSED_PULL_DENOMINATOR) {
                consumedFirstInt = true
                cursedBoundObserved = until
                return cursedOutcome
            }
            return fallback.nextInt(until)
        }
    }

    private fun findWorkspaceFile(relativePath: String): File {
        val candidates = listOf(
            File(relativePath),
            File("..", relativePath),
            File("../..", relativePath)
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate $relativePath from ${File(".").absolutePath}")
    }

    private fun parseSqlRows(file: File): List<SqlCardRow> {
        val text = file.readText(Charsets.UTF_8)
        val regex = Regex(
            """\(\s*(\d+),\s*'((?:[^']|'')*)',\s*'([^']*)',\s*'([^']*)',\s*(\d+),\s*(\d+),\s*(\d+),\s*(\d+),\s*(\d+),\s*([0-9.]+),\s*'((?:[^']|'')*)'\s*\)"""
        )
        return regex.findAll(text).map { m ->
            SqlCardRow(
                cardNumber = m.groupValues[1].toInt(),
                name = m.groupValues[2].replace("''", "'"),
                poolTag = m.groupValues[3],
                rarity = m.groupValues[4],
                power = m.groupValues[5].toInt(),
                health = m.groupValues[6].toInt(),
                fear = m.groupValues[7].toInt(),
                speed = m.groupValues[8].toInt(),
                occult = m.groupValues[9].toInt(),
                pullWeight = m.groupValues[10].toDouble(),
                lore = m.groupValues[11].replace("''", "'")
            )
        }.toList()
    }

    @Test
    fun rosterHasExactly131UniqueConsecutiveCards() {
        val cards = CardRoster.allCards
        assertEquals("Expected 131 cards", 131, cards.size)
        assertEquals("Expected consecutive card numbers 1..131", (1..131).toList(), cards.map { it.cardNumber })
        assertEquals("Expected 131 unique IDs", 131, cards.map { it.id }.toSet().size)
        assertEquals("Expected 131 unique slugs", 131, cards.map { it.slug }.toSet().size)
        assertEquals("Expected 131 unique names", 131, cards.map { it.name }.toSet().size)
        assertTrue("All IDs must be valid Firestore IDs", cards.all { it.id.matches(Regex("^[a-zA-Z0-9_-]+$")) })
    }

    @Test
    fun rosterMatchesAuthoritativeAndRootSqlExactly() {
        val authoritativeFile = findWorkspaceFile("public/assets/aistudio/hexdeck_cards_1_130_corrected_upsert_18951f12.sql")
        val rootSqlFile = findWorkspaceFile("hexdeck_cards_1_130_upsert.sql")

        val authoritativeRows = parseSqlRows(authoritativeFile)
        val rootRows = parseSqlRows(rootSqlFile)

        assertEquals(130, authoritativeRows.size)
        assertEquals(131, rootRows.size)
        assertEquals("Root SQL rows #1-#130 must match authoritative SQL rows", authoritativeRows, rootRows.take(130))

        val cardsByNumber = CardRoster.allCards.associateBy { it.cardNumber }
        rootRows.forEach { row ->
            val card = cardsByNumber[row.cardNumber]
            assertNotNull("Missing card #${row.cardNumber}", card)
            card!!
            assertEquals("Name mismatch for #${row.cardNumber}", row.name, card.name)
            assertEquals("Category mismatch for #${row.cardNumber}", row.poolTag, card.category.key)
            assertEquals("Rarity mismatch for #${row.cardNumber}", row.rarity, card.rarity.key)
            assertEquals("Power mismatch for #${row.cardNumber}", row.power, card.power)
            assertEquals("Health mismatch for #${row.cardNumber}", row.health, card.health)
            assertEquals("Fear mismatch for #${row.cardNumber}", row.fear, card.fear)
            assertEquals("Speed mismatch for #${row.cardNumber}", row.speed, card.speed)
            assertEquals("Occult mismatch for #${row.cardNumber}", row.occult, card.occult)
            assertEquals("Lore mismatch for #${row.cardNumber}", row.lore, card.lore)
            val expectedWeight = if (card.rarity == Rarity.CURSED) {
                AppConfig.CURSED_PULL_WEIGHT.toDouble()
            } else {
                AppConfig.RARITY_DROP_RATES[card.rarity]!!
            }
            assertEquals(
                "SQL pull_weight mismatch for #${row.cardNumber} (${row.rarity})",
                expectedWeight,
                row.pullWeight,
                0.0001
            )
        }
    }

    @Test
    fun artTheClownIsCursedWithExactStatsAndStrict1In3000PullOdds() {
        val art = CardRoster.getById("art-the-clown")
        assertNotNull("Art the Clown must exist in CardRoster", art)
        art!!
        assertEquals(131, art.cardNumber)
        assertEquals("Art the Clown", art.name)
        assertEquals(Rarity.CURSED, art.rarity)
        assertTrue("CURSED must outrank LEGENDARY", Rarity.CURSED.rank > Rarity.LEGENDARY.rank)
        assertEquals(Rarity.CURSED, Rarity.fromRaw("CURSED"))
        assertEquals(96, art.power)
        assertEquals(88, art.health)
        assertEquals(99, art.fear)
        assertEquals(82, art.speed)
        assertEquals(75, art.occult)
        assertEquals(1.0, art.pullWeight, 0.0001)
        assertEquals(3000, AppConfig.CURSED_PULL_DENOMINATOR)

        // Exhaustively verify every 1-in-3,000 outcome across all PackTiers and rarePlusOnly flags
        for (tier in PackTier.entries) {
            for (rarePlusOnly in listOf(false, true)) {
                var cursedHits = 0
                for (outcome in 0 until AppConfig.CURSED_PULL_DENOMINATOR) {
                    val rng = FixedCursedRollRandom(outcome)
                    val pulled = rollCardForPack(
                        catalog = CardRoster.allCards,
                        packTier = tier,
                        rarePlusOnly = rarePlusOnly,
                        random = rng
                    )
                    assertEquals(3000, rng.cursedBoundObserved)
                    if (outcome == 0) {
                        assertEquals("Expected Art the Clown on exact 1-in-3000 hit", "art-the-clown", pulled.id)
                        assertEquals(Rarity.CURSED, pulled.rarity)
                        cursedHits++
                    } else {
                        assertNotEquals(
                            "CURSED must never leak into non-hit draw #$outcome for ${tier.id} (rarePlus=$rarePlusOnly)",
                            Rarity.CURSED,
                            pulled.rarity
                        )
                    }
                }
                assertEquals("Expected exactly 1 hit out of 3,000 for ${tier.id} (rarePlus=$rarePlusOnly)", 1, cursedHits)
            }
        }
    }

    @Test
    fun firstTenCardsPreserveBundledArtworkAndExactSpotChecks() {
        assertEquals("Count Dracula", CardRoster.getByNumber(1)?.name)
        assertEquals("Cthulhu", CardRoster.getByNumber(2)?.name)
        assertEquals("Krampus", CardRoster.getByNumber(3)?.name)
        assertEquals("Nosferatu (Count Orlok)", CardRoster.getByNumber(4)?.name)
        assertEquals("nosferatu", CardRoster.getByNumber(4)?.id)
        assertEquals("The Camp Stalker", CardRoster.getByNumber(5)?.name)
        assertEquals("The Midnight Caller", CardRoster.getByNumber(6)?.name)
        assertEquals("The Static Girl", CardRoster.getByNumber(7)?.name)
        assertEquals("The Attic Toy", CardRoster.getByNumber(8)?.name)
        assertEquals("The Plague Doctor", CardRoster.getByNumber(9)?.name)
        assertEquals("The Bog Stalker", CardRoster.getByNumber(10)?.name)
        assertEquals(CardCategory.PUBLIC_DOMAIN, CardRoster.getByNumber(11)?.category)
        assertEquals("The Banshee", CardRoster.getByNumber(11)?.name)
        assertEquals("The Dead Drop", CardRoster.getByNumber(21)?.name)
        assertEquals("The Cursed Cartographer", CardRoster.getByNumber(130)?.name)
        assertEquals("Art the Clown", CardRoster.getByNumber(131)?.name)

        val cardsWithBundledArt = (1..10).toSet() + (31..110).toSet() + setOf(131)
        (1..131).forEach { num ->
            if (num in cardsWithBundledArt) {
                assertNotNull("Expected bundled artwork for #$num", CardRoster.getByNumber(num)?.artResId)
            } else {
                assertEquals("Unexpected bundled artwork on #$num", null, CardRoster.getByNumber(num)?.artResId)
            }
        }
    }

    @Test
    fun dropRatesAndLegacyAliasesAndBattleResolverAreValid() {
        val total = AppConfig.RARITY_DROP_RATES.values.sum()
        assertEquals(100.0, total, 0.0001)

        // Legacy duplicate IDs resolve safely to canonical cards
        assertEquals("count-dracula", CardRoster.getById("count-dracula-26")?.id)
        assertEquals("the-banshee", CardRoster.getById("the-banshee-38")?.id)
        assertEquals("nosferatu", CardRoster.getById("nosferatu-78")?.id)
        assertEquals("the-static-girl", CardRoster.getById("the-static-girl-99")?.id)

        // Deterministic battle uses corrected stats
        val dracula = CardRoster.getByNumber(1)!!
        val bogStalker = CardRoster.getByNumber(10)!!
        val cthulhu = CardRoster.getByNumber(2)!!
        val banshee = CardRoster.getByNumber(11)!!
        val nurseMercy = CardRoster.getByNumber(19)!!
        val deadDrop = CardRoster.getByNumber(21)!!

        val summary = resolveBattleSummary(
            playerCards = listOf(dracula, cthulhu, banshee),
            opponentCards = listOf(bogStalker, nurseMercy, deadDrop),
            categories = listOf(StatCategory.POWER, StatCategory.OCCULT, StatCategory.FEAR),
            opponentName = "Test Rival",
            modeLabel = "Audit",
            winCoins = AppConfig.BATTLE_WIN_COINS,
            lossCoins = AppConfig.BATTLE_LOSS_COINS
        )
        assertTrue(summary.isVictory)
        assertEquals(3, summary.playerWins)
        assertEquals(88, summary.rounds[0].playerStat)
        assertEquals(58, summary.rounds[0].aiStat)
        assertEquals(98, summary.rounds[1].playerStat)
        assertEquals(88, summary.rounds[2].playerStat)
    }

    @Test
    fun rarityDistributionMatchesCorrectedRoster() {
        val counts = CardRoster.allCards.groupingBy { it.rarity }.eachCount()
        assertEquals(25, counts[Rarity.COMMON])
        assertEquals(32, counts[Rarity.UNCOMMON])
        assertEquals(41, counts[Rarity.RARE])
        assertEquals(22, counts[Rarity.ULTRA_RARE])
        assertEquals(10, counts[Rarity.LEGENDARY])
        assertEquals(1, counts[Rarity.CURSED])
    }
}
