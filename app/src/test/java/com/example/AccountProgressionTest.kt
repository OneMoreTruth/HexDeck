package com.example

import com.example.model.AccountProgression
import com.example.model.CardCategory
import com.example.model.CardStats
import com.example.model.ChallengeMetric
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.PulledCard
import com.example.model.Rarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountProgressionTest {

    @Test
    fun snapshotAtZeroXpStartsAtLevelOne() {
        val snap = AccountProgression.snapshotFromXp(0)
        assertEquals(1, snap.level)
        assertEquals(0, snap.xpIntoLevel)
        assertEquals(400, snap.xpRequiredForNextLevel)
        assertEquals(400, snap.xpToNextLevel)
        assertEquals("GRAVE INITIATE", snap.rankBadge)
        assertEquals("The Lantern Bearer", snap.title)
        assertEquals(2, snap.nextLevelReward.targetLevel)
    }

    @Test
    fun levelTwelveMatchesCryptKeeperAndGraveCollectorWithLevelThirteenReward() {
        val xpForLevel12 = AccountProgression.cumulativeXpForLevel(12)
        val snap = AccountProgression.snapshotFromXp(xpForLevel12)
        assertEquals(12, snap.level)
        assertEquals("CRYPT KEEPER", snap.rankBadge)
        assertEquals("The Grave Collector", snap.title)
        assertEquals(13, snap.nextLevelReward.targetLevel)
        assertEquals(250, snap.nextLevelReward.coins)
        assertEquals(1, snap.nextLevelReward.cryptPacks)
    }

    @Test
    fun milestoneLevelsDivisibleByFiveAwardTwoCryptPacks() {
        val level5 = AccountProgression.rewardForLevel(5)
        val level10 = AccountProgression.rewardForLevel(10)
        val level15 = AccountProgression.rewardForLevel(15)
        val level14 = AccountProgression.rewardForLevel(14)

        assertEquals(2, level5.cryptPacks)
        assertEquals(2, level10.cryptPacks)
        assertEquals(2, level15.cryptPacks)
        assertEquals(1, level14.cryptPacks)
    }

    @Test
    fun computeXpAwardSumsRewardsAcrossMultipleLevels() {
        val xpToReachLevel5 = AccountProgression.cumulativeXpForLevel(5)
        val outcome = AccountProgression.computeXpAward(
            currentXp = 0,
            currentLevel = 1,
            xpDelta = xpToReachLevel5,
            reason = "Multi-level test"
        )
        assertTrue(outcome.didLevelUp)
        assertEquals(1, outcome.previousLevel)
        assertEquals(5, outcome.newLevel)

        val expectedCoins = (2..5).sumOf { AccountProgression.rewardForLevel(it).coins }
        val expectedPacks = (2..5).sumOf { AccountProgression.rewardForLevel(it).cryptPacks }
        assertEquals(expectedCoins, outcome.levelUpCoinsEarned)
        assertEquals(expectedPacks, outcome.levelUpPacksEarned)
        // Levels 2, 3, 4 award 1 pack each, level 5 awards 2 packs -> 5 total
        assertEquals(5, outcome.levelUpPacksEarned)
    }

    @Test
    fun xpForPackPullsIncludesBaseNewDiscoveriesAndRarityBonuses() {
        val stats = CardStats(power = 50, health = 50, fear = 50, speed = 50, occult = 50)
        val common = HorrorCard(
            id = "c1",
            name = "Common",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "",
            lore = "",
            stats = stats
        )
        val rare = HorrorCard(
            id = "r1",
            name = "Rare",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "",
            lore = "",
            stats = stats
        )
        val cursed = HorrorCard(
            id = "x1",
            name = "Art the Clown",
            rarity = Rarity.CURSED,
            category = CardCategory.ORIGINAL,
            imageUrl = "",
            lore = "",
            stats = stats
        )

        val pulls = listOf(
            PulledCard(card = common, isNew = false, newTotalOwned = 2),
            PulledCard(card = rare, isNew = true, newTotalOwned = 1),
            PulledCard(card = cursed, isNew = true, newTotalOwned = 1)
        )

        val expected = AccountProgression.XP_PACK_OPENED +
            2 * AccountProgression.XP_NEW_CARD_DISCOVERED +
            AccountProgression.bonusXpForRarity(Rarity.COMMON) +
            AccountProgression.bonusXpForRarity(Rarity.RARE) +
            AccountProgression.bonusXpForRarity(Rarity.CURSED)

        assertEquals(expected, AccountProgression.xpForPackPulls(pulls))
    }

    @Test
    fun evaluateChallengesTracksMetricsAndSortsClaimableFirst() {
        val player = PlayerProfile(
            userId = "u1",
            packsOpened = 5,
            wins = 1,
            tradesCompleted = 1,
            cardsBurned = 2,
            claimedChallengeIds = listOf("pack_opener_1")
        )
        val evaluated = AccountProgression.evaluateChallenges(
            player = player,
            ownedUniqueCards = 12,
            activeFriendsCount = 3
        )

        val claimedFirstRip = evaluated.first { it.challenge.id == "pack_opener_1" }
        assertTrue(claimedFirstRip.isClaimed)
        assertFalse(claimedFirstRip.isClaimable)

        val claimableIds = evaluated.filter { it.isClaimable }.map { it.challenge.id }.toSet()
        assertTrue("pack_opener_5" in claimableIds)
        assertTrue("collector_10" in claimableIds)
        assertTrue("battle_win_1" in claimableIds)
        assertTrue("trader_1" in claimableIds)
        assertTrue("friends_3" in claimableIds)
        assertFalse("alchemist_5" in claimableIds)

        // Claimable challenges must appear before unclaimed-incomplete and claimed challenges
        assertTrue(evaluated.first().isClaimable)
        assertTrue(evaluated.last().isClaimed)
        assertTrue(AccountProgression.challenges.any { it.metric == ChallengeMetric.TRADES_COMPLETED })
    }
}
