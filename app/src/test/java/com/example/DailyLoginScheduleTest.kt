package com.example

import com.example.model.DailyDayTileStatus
import com.example.model.DailyLoginSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyLoginScheduleTest {

    @Test
    fun firstTimePlayerStartsOnDay1() {
        val state = DailyLoginSchedule.computeState(
            lastClaimDayKey = null,
            lastStreak = 0,
            todayUtcKey = "2026-12-23",
            yesterdayUtcKey = "2026-12-22"
        )
        assertTrue(state.canClaimToday)
        assertFalse(state.alreadyClaimedToday)
        assertEquals(1, state.claimableDay)
        assertEquals(0, state.claimedDaysInCycle)
        assertFalse(state.streakWasReset)
        assertEquals(DailyDayTileStatus.CLAIMABLE_TODAY, state.statusForDay(1))
        assertEquals(DailyDayTileStatus.LOCKED, state.statusForDay(2))
    }

    @Test
    fun consecutiveDailyLoginsAdvanceThroughDay7AndRollOverToDay1() {
        // Claimed Day 3 yesterday -> Day 4 ready today (+1 Free Pack)
        val day4State = DailyLoginSchedule.computeState(
            lastClaimDayKey = "2026-12-22",
            lastStreak = 3,
            todayUtcKey = "2026-12-23",
            yesterdayUtcKey = "2026-12-22"
        )
        assertEquals(4, day4State.claimableDay)
        assertEquals(3, day4State.claimedDaysInCycle)
        assertEquals(DailyDayTileStatus.CLAIMED, day4State.statusForDay(3))
        assertEquals(DailyDayTileStatus.CLAIMABLE_TODAY, day4State.statusForDay(4))
        assertEquals(1, day4State.activeRewardDay.freePacks)

        // Claimed Day 6 yesterday -> Day 7 Grand Covenant ready today (+2 Free Packs, 1000 Coins, 150 Shards)
        val day7State = DailyLoginSchedule.computeState(
            lastClaimDayKey = "2026-12-22",
            lastStreak = 6,
            todayUtcKey = "2026-12-23",
            yesterdayUtcKey = "2026-12-22"
        )
        assertEquals(7, day7State.claimableDay)
        assertEquals(2, day7State.activeRewardDay.freePacks)
        assertEquals(1000, day7State.activeRewardDay.coins)
        assertEquals(150, day7State.activeRewardDay.shards)

        // Claimed Day 7 yesterday -> rolls cleanly into a fresh Day 1 cycle today
        val rolloverState = DailyLoginSchedule.computeState(
            lastClaimDayKey = "2026-12-22",
            lastStreak = 7,
            todayUtcKey = "2026-12-23",
            yesterdayUtcKey = "2026-12-22"
        )
        assertTrue(rolloverState.canClaimToday)
        assertEquals(1, rolloverState.claimableDay)
        assertEquals(0, rolloverState.claimedDaysInCycle)
        assertFalse(rolloverState.streakWasReset)
    }

    @Test
    fun sameDayAlreadyClaimedBlocksSecondClaimAndShowsNextDay() {
        val claimedToday = DailyLoginSchedule.computeState(
            lastClaimDayKey = "2026-12-23",
            lastStreak = 4,
            todayUtcKey = "2026-12-23",
            yesterdayUtcKey = "2026-12-22"
        )
        assertTrue(claimedToday.alreadyClaimedToday)
        assertFalse(claimedToday.canClaimToday)
        assertNull(claimedToday.claimableDay)
        assertEquals(4, claimedToday.claimedDaysInCycle)
        assertEquals(5, claimedToday.nextDayNumber)
        assertEquals(DailyDayTileStatus.CLAIMED, claimedToday.statusForDay(4))
        assertEquals(DailyDayTileStatus.LOCKED, claimedToday.statusForDay(5))
    }

    @Test
    fun missingACalendarDayResetsStreakToDay1() {
        val missed = DailyLoginSchedule.computeState(
            lastClaimDayKey = "2026-12-20",
            lastStreak = 5,
            todayUtcKey = "2026-12-23",
            yesterdayUtcKey = "2026-12-22"
        )
        assertTrue(missed.canClaimToday)
        assertEquals(1, missed.claimableDay)
        assertEquals(0, missed.claimedDaysInCycle)
        assertTrue(missed.streakWasReset)
    }
}
