package com.example.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Single day entry in HexDeck's 7-Day Daily Login Reward cycle.
 */
data class DailyLoginRewardDay(
    val day: Int,
    val title: String,
    val coins: Int,
    val shards: Int = 0,
    val freePacks: Int = 0,
    val xp: Int
) {
    val isGrandFinale: Boolean get() = day == 7
    val grantsFreePack: Boolean get() = freePacks > 0

    fun primaryRewardLabel(): String = when {
        freePacks > 0 && coins > 0 -> "+$freePacks Pack${if (freePacks > 1) "s" else ""}"
        coins > 0 -> "+${formatCount(coins)}"
        shards > 0 -> "+$shards SH"
        else -> "+$xp XP"
    }

    fun summaryLine(): String {
        val parts = mutableListOf<String>()
        if (freePacks > 0) {
            parts += "+$freePacks Free Crypt Pack${if (freePacks > 1) "s" else ""}"
        }
        if (coins > 0) {
            parts += "+${formatCount(coins)} Coins"
        }
        if (shards > 0) {
            parts += "+${formatCount(shards)} Soul Shards"
        }
        return parts.joinToString(" · ")
    }
}

enum class DailyDayTileStatus {
    CLAIMED,
    CLAIMABLE_TODAY,
    LOCKED
}

/**
 * Computed 7-day daily login streak state for a player on a given UTC calendar date.
 */
data class DailyLoginStreakState(
    val todayUtcKey: String,
    val alreadyClaimedToday: Boolean,
    val claimedDaysInCycle: Int,
    val claimableDay: Int?,
    val nextDayNumber: Int,
    val streakWasReset: Boolean
) {
    val canClaimToday: Boolean get() = !alreadyClaimedToday && claimableDay != null

    val activeRewardDay: DailyLoginRewardDay
        get() = DailyLoginSchedule.rewardForDay(claimableDay ?: nextDayNumber)

    fun statusForDay(day: Int): DailyDayTileStatus = when {
        day <= claimedDaysInCycle -> DailyDayTileStatus.CLAIMED
        claimableDay == day -> DailyDayTileStatus.CLAIMABLE_TODAY
        else -> DailyDayTileStatus.LOCKED
    }
}

/**
 * Deterministic 7-Day Daily Login Reward schedule & UTC streak calculator.
 * Shared across FirestoreGameService, ViewModel, and Compose UI.
 */
object DailyLoginSchedule {
    const val CYCLE_LENGTH = 7

    val DAYS: List<DailyLoginRewardDay> = listOf(
        DailyLoginRewardDay(
            day = 1,
            title = "First Omen",
            coins = 300,
            shards = 0,
            freePacks = 0,
            xp = 40
        ),
        DailyLoginRewardDay(
            day = 2,
            title = "Crypt Dust",
            coins = 350,
            shards = 30,
            freePacks = 0,
            xp = 50
        ),
        DailyLoginRewardDay(
            day = 3,
            title = "Blood Offering",
            coins = 450,
            shards = 0,
            freePacks = 0,
            xp = 60
        ),
        DailyLoginRewardDay(
            day = 4,
            title = "Sealed Reliquary",
            coins = 200,
            shards = 0,
            freePacks = 1,
            xp = 75
        ),
        DailyLoginRewardDay(
            day = 5,
            title = "Soul Harvest",
            coins = 500,
            shards = 60,
            freePacks = 0,
            xp = 85
        ),
        DailyLoginRewardDay(
            day = 6,
            title = "Midnight Tithe",
            coins = 650,
            shards = 100,
            freePacks = 0,
            xp = 100
        ),
        DailyLoginRewardDay(
            day = 7,
            title = "Grand Covenant",
            coins = 1000,
            shards = 150,
            freePacks = 2,
            xp = 200
        )
    )

    fun rewardForDay(day: Int): DailyLoginRewardDay {
        val clamped = day.coerceIn(1, CYCLE_LENGTH)
        return DAYS[clamped - 1]
    }

    fun utcDayKey(epochMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(epochMs))
    }

    fun yesterdayUtcDayKey(nowMs: Long = System.currentTimeMillis()): String =
        utcDayKey(nowMs - 24L * 60L * 60L * 1000L)

    fun computeState(
        lastClaimDayKey: String?,
        lastStreak: Int,
        todayUtcKey: String = utcDayKey(),
        yesterdayUtcKey: String = yesterdayUtcDayKey()
    ): DailyLoginStreakState {
        val normalizedLastKey = lastClaimDayKey?.trim()?.takeIf { it.length == 10 }
        val safeStreak = lastStreak.coerceIn(0, CYCLE_LENGTH)

        // Already claimed today -> show days 1..safeStreak as completed
        if (normalizedLastKey != null && normalizedLastKey >= todayUtcKey) {
            val completed = safeStreak.coerceAtLeast(1)
            val nextTomorrow = if (completed >= CYCLE_LENGTH) 1 else completed + 1
            return DailyLoginStreakState(
                todayUtcKey = todayUtcKey,
                alreadyClaimedToday = true,
                claimedDaysInCycle = completed,
                claimableDay = null,
                nextDayNumber = nextTomorrow,
                streakWasReset = false
            )
        }

        // Claimed yesterday -> continue streak (or start a fresh 7-day cycle after Day 7)
        if (normalizedLastKey == yesterdayUtcKey && safeStreak in 1..CYCLE_LENGTH) {
            return if (safeStreak >= CYCLE_LENGTH) {
                DailyLoginStreakState(
                    todayUtcKey = todayUtcKey,
                    alreadyClaimedToday = false,
                    claimedDaysInCycle = 0,
                    claimableDay = 1,
                    nextDayNumber = 1,
                    streakWasReset = false
                )
            } else {
                val nextDay = safeStreak + 1
                DailyLoginStreakState(
                    todayUtcKey = todayUtcKey,
                    alreadyClaimedToday = false,
                    claimedDaysInCycle = safeStreak,
                    claimableDay = nextDay,
                    nextDayNumber = nextDay,
                    streakWasReset = false
                )
            }
        }

        // First-time claim OR missed one or more calendar days -> start at Day 1
        val wasReset = normalizedLastKey != null && safeStreak in 1 until CYCLE_LENGTH
        return DailyLoginStreakState(
            todayUtcKey = todayUtcKey,
            alreadyClaimedToday = false,
            claimedDaysInCycle = 0,
            claimableDay = 1,
            nextDayNumber = 1,
            streakWasReset = wasReset
        )
    }
}
