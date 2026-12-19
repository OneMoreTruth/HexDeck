package com.example.config

import com.example.model.Rarity

/**
 * Central configuration file for HexDeck.
 * Swap [APP_TITLE], economy numbers, and drop probabilities here.
 */
object AppConfig {
    const val APP_TITLE = "HexDeck"
    const val APP_SUBTITLE = "TRADING CARD ARCHIVE"

    // Starting balances for newly authenticated accounts
    const val STARTING_COINS = 500
    const val STARTING_SHARDS = 0
    const val STARTING_FREE_PACKS = 5
    const val FREE_PACK_COOLDOWN_HOURS = 4
    const val FREE_PACK_COOLDOWN_MS = FREE_PACK_COOLDOWN_HOURS * 60L * 60L * 1000L

    // Pack configuration (Standard Crypt Pack & Blood Moon Pack preserved)
    const val STANDARD_PACK_COST = 100
    const val STANDARD_PACK_SIZE = 5
    const val BLOOD_MOON_PACK_COST = 250
    const val BLOOD_MOON_PACK_SIZE = 5
    const val FOUND_FOOTAGE_PACK_COST = 150
    const val FOUND_FOOTAGE_PACK_SIZE = 5
    const val OLD_WORLD_FOLIO_PACK_COST = 150
    const val OLD_WORLD_FOLIO_PACK_SIZE = 5
    const val BONE_BRASS_RELIQUARY_SHARD_COST = 180
    const val BONE_BRASS_RELIQUARY_SIZE = 3
    const val GRAVEYARD_SHIFT_PACK_COST = 175
    const val GRAVEYARD_SHIFT_PACK_SIZE = 5
    const val CURSED_FOIL_BUNDLE_COST = 320
    const val CURSED_FOIL_BUNDLE_SIZE = 3
    const val CURSED_FOIL_DUP_SHARD_BONUS = 15

    // Battle payouts
    const val BATTLE_WIN_COINS = 60
    const val BATTLE_LOSS_COINS = 15
    const val BATTLE_NOVICE_WIN_COINS = 40
    const val BATTLE_NOVICE_LOSS_COINS = 10
    const val BATTLE_NIGHTMARE_WIN_COINS = 100
    const val BATTLE_NIGHTMARE_LOSS_COINS = 20
    const val BATTLE_PVP_WIN_COINS = 90
    const val BATTLE_PVP_LOSS_COINS = 25
    const val BATTLE_DECK_SIZE = 3

    // Exact rarity drop rates (sum = 100.0%)
    val RARITY_DROP_RATES: Map<Rarity, Double> = mapOf(
        Rarity.COMMON to 65.0,
        Rarity.UNCOMMON to 22.0,
        Rarity.RARE to 9.0,
        Rarity.ULTRA_RARE to 3.2,
        Rarity.LEGENDARY to 0.8
    )

    // Soul Shard burn (sacrifice) values
    val RARITY_BURN_VALUES: Map<Rarity, Int> = mapOf(
        Rarity.COMMON to 10,
        Rarity.UNCOMMON to 25,
        Rarity.RARE to 75,
        Rarity.ULTRA_RARE to 200,
        Rarity.LEGENDARY to 500
    )

    // Soul Shard crafting costs
    val RARITY_CRAFT_COSTS: Map<Rarity, Int> = mapOf(
        Rarity.COMMON to 40,
        Rarity.UNCOMMON to 100,
        Rarity.RARE to 260,
        Rarity.ULTRA_RARE to 650,
        Rarity.LEGENDARY to 1400
    )
}
