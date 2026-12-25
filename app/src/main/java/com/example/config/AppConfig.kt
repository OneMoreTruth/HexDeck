package com.example.config

import com.example.model.Rarity

/**
 * Central configuration file for HexDeck economy, pack pricing, rewards, and drop rates.
 * Single source of truth used by both GameService rolls and Store Transparency UI.
 */
object AppConfig {
    const val APP_TITLE = "HexDeck"
    const val APP_SUBTITLE = "TRADING CARD ARCHIVE"

    // Starting balances for newly authenticated accounts
    const val STARTING_COINS = 1000
    const val STARTING_SHARDS = 0
    const val STARTING_GEMS = 0
    const val STARTING_FREE_PACKS = 5
    const val FREE_PACK_COOLDOWN_HOURS = 4
    const val FREE_PACK_COOLDOWN_MS = FREE_PACK_COOLDOWN_HOURS * 60L * 60L * 1000L

    // Daily login reward (paired with battle rewards for ~1 to 2 Standard Crypt Packs/day)
    const val DAILY_LOGIN_REWARD_COINS = 300
    const val DAILY_LOGIN_COOLDOWN_MS = 24L * 60L * 60L * 1000L

    // Friends milestone reward & daily friend gifting limits
    const val FRIEND_MILESTONE_TARGET = 5
    const val FRIEND_MILESTONE_REWARD_COINS = 1000
    const val MAX_DAILY_GIFT_CARDS = 5
    const val MAX_DAILY_GIFT_COINS = 600

    // High-stakes pack pricing & sizes
    const val STANDARD_PACK_COST = 1000
    const val STANDARD_PACK_SIZE = 5
    const val GRAVEYARD_SHIFT_PACK_COST = 1500
    const val GRAVEYARD_SHIFT_PACK_SIZE = 5
    const val FOUND_FOOTAGE_PACK_COST = 1800
    const val FOUND_FOOTAGE_PACK_SIZE = 5
    const val OLD_WORLD_FOLIO_PACK_COST = 2000
    const val OLD_WORLD_FOLIO_PACK_SIZE = 5
    const val BLOOD_MOON_PACK_COST = 3500
    const val BLOOD_MOON_PACK_SIZE = 5
    const val BONE_BRASS_RELIQUARY_SHARD_COST = 450
    const val BONE_BRASS_RELIQUARY_GEM_COST = 300
    const val BONE_BRASS_RELIQUARY_SIZE = 3
    const val CURSED_FOIL_BUNDLE_GEM_COST = 500
    const val CURSED_FOIL_BUNDLE_SIZE = 3
    const val CURSED_FOIL_DUP_SHARD_BONUS = 10

    // Rebalanced battle payouts (~1 to 2 Standard Crypt Packs/day with active play + daily bonus)
    const val BATTLE_NOVICE_WIN_COINS = 110
    const val BATTLE_NOVICE_LOSS_COINS = 25
    const val BATTLE_WIN_COINS = 160
    const val BATTLE_LOSS_COINS = 35
    const val BATTLE_NIGHTMARE_WIN_COINS = 240
    const val BATTLE_NIGHTMARE_LOSS_COINS = 50
    const val BATTLE_PVP_WIN_COINS = 220
    const val BATTLE_PVP_LOSS_COINS = 55
    const val BATTLE_DECK_SIZE = 6
    const val BATTLE_ROUNDS = 5

    // Exact 1-in-3,000 odds for the rarest card tier (CURSED) on every card draw across all packs
    const val CURSED_PULL_WEIGHT = 1
    const val CURSED_PULL_DENOMINATOR = 3000
    const val CURSED_DROP_RATE_PERCENT = 100.0 / CURSED_PULL_DENOMINATOR.toDouble()

    // Exact base rarity drop rates for standard tiers (sum = 100.0%)
    val RARITY_DROP_RATES: Map<Rarity, Double> = mapOf(
        Rarity.COMMON to 65.0,
        Rarity.UNCOMMON to 22.0,
        Rarity.RARE to 9.0,
        Rarity.ULTRA_RARE to 3.2,
        Rarity.LEGENDARY to 0.8
    )

    val BONE_BRASS_DROP_RATES: Map<Rarity, Double> = mapOf(
        Rarity.COMMON to 20.0,
        Rarity.UNCOMMON to 30.0,
        Rarity.RARE to 26.0,
        Rarity.ULTRA_RARE to 18.0,
        Rarity.LEGENDARY to 6.0
    )

    val CURSED_FOIL_DROP_RATES: Map<Rarity, Double> = mapOf(
        Rarity.COMMON to 30.0,
        Rarity.UNCOMMON to 31.0,
        Rarity.RARE to 24.0,
        Rarity.ULTRA_RARE to 12.0,
        Rarity.LEGENDARY to 3.0
    )

    fun dropRatesForPack(packId: String): Map<Rarity, Double> = when (packId) {
        "bone-brass-reliquary" -> BONE_BRASS_DROP_RATES
        "cursed-foil-bundle" -> CURSED_FOIL_DROP_RATES
        else -> RARITY_DROP_RATES
    }

    fun formatRarityDropRate(rarity: Rarity, packId: String? = null): String {
        if (rarity == Rarity.CURSED) {
            return "1 in 3,000 (0.033%)"
        }
        val pct = if (packId != null) dropRatesForPack(packId)[rarity] ?: 0.0 else rarity.dropRatePercent
        return if (pct % 1.0 == 0.0) "${pct.toInt()}%" else "$pct%"
    }

    fun formatCompactRarityDropRate(rarity: Rarity, packId: String? = null): String {
        if (rarity == Rarity.CURSED) {
            return "1/3K"
        }
        val pct = if (packId != null) dropRatesForPack(packId)[rarity] ?: 0.0 else rarity.dropRatePercent
        return if (pct % 1.0 == 0.0) "${pct.toInt()}%" else "$pct%"
    }

    // Lower duplicate Soul Shard burn values so Common/Uncommon duplicates don't rush Reliquary packs
    val RARITY_BURN_VALUES: Map<Rarity, Int> = mapOf(
        Rarity.COMMON to 5,
        Rarity.UNCOMMON to 12,
        Rarity.RARE to 40,
        Rarity.ULTRA_RARE to 120,
        Rarity.LEGENDARY to 300,
        Rarity.CURSED to 750
    )

    // Higher-stakes Soul Shard crafting costs
    val RARITY_CRAFT_COSTS: Map<Rarity, Int> = mapOf(
        Rarity.COMMON to 40,
        Rarity.UNCOMMON to 100,
        Rarity.RARE to 280,
        Rarity.ULTRA_RARE to 750,
        Rarity.LEGENDARY to 1600,
        Rarity.CURSED to 4000
    )

    // Transparent Gems placeholder disclosure (no live IAP or earning method yet)
    const val GEMS_COMING_SOON_TITLE = "Gems — Coming Soon"
    const val GEMS_PRICE_DISCLOSURE = "Price TBD · No live earning or purchase method yet"
    const val GEMS_COMING_SOON_MESSAGE =
        "Gems are planned for a future update and cannot be earned or purchased yet. Real-money pricing and exact Gem rewards will be disclosed clearly here before launch."
}
