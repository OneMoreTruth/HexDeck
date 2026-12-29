import catalogRaw from "./catalog.json";

export type RarityKey =
  | "common"
  | "uncommon"
  | "rare"
  | "ultra_rare"
  | "legendary"
  | "cursed";

export type CardCategoryKey = "public_domain" | "folklore" | "original";

export type StatKey = "power" | "health" | "fear" | "speed" | "occult";

export interface CatalogCard {
  id: string;
  slug: string;
  cardNumber: number;
  name: string;
  rarity: RarityKey;
  category: CardCategoryKey;
  stats: Record<StatKey, number>;
}

export const CATALOG: CatalogCard[] = catalogRaw as CatalogCard[];
export const CATALOG_BY_ID: Map<string, CatalogCard> = new Map(
  CATALOG.map((c) => [c.id, c])
);

export const RARITY_RANK: Record<RarityKey, number> = {
  common: 1,
  uncommon: 2,
  rare: 3,
  ultra_rare: 4,
  legendary: 5,
  cursed: 6,
};

export const APP_CONFIG = {
  STARTING_COINS: 1000,
  STARTING_SHARDS: 0,
  STARTING_FREE_PACKS: 5,
  FREE_PACK_COOLDOWN_MS: 4 * 60 * 60 * 1000,
  FRIEND_MILESTONE_TARGET: 5,
  FRIEND_MILESTONE_REWARD_COINS: 1000,
  MAX_DAILY_GIFT_CARDS: 5,
  MAX_DAILY_GIFT_COINS: 600,
  CURSED_PULL_DENOMINATOR: 3000,
  CURSED_FOIL_DUP_SHARD_BONUS: 10,
  BATTLE_DECK_SIZE: 6,
  BATTLE_ROUNDS: 5,
  BATTLE_PVP_WIN_COINS: 220,
  BATTLE_PVP_LOSS_COINS: 55,
  BOT_PAYOUTS: {
    NOVICE: { win: 110, loss: 25 },
    HUNTER: { win: 160, loss: 35 },
    NIGHTMARE: { win: 240, loss: 50 },
  } as Record<string, { win: number; loss: number }>,
  BURN_VALUES: {
    common: 5,
    uncommon: 12,
    rare: 40,
    ultra_rare: 120,
    legendary: 300,
    cursed: 750,
  } as Record<RarityKey, number>,
  CRAFT_COSTS: {
    common: 40,
    uncommon: 100,
    rare: 280,
    ultra_rare: 750,
    legendary: 1600,
    cursed: 4000,
  } as Record<RarityKey, number>,
};

export interface PackTierSpec {
  id: string;
  cost: number;
  cardCount: number;
  currency: "coins" | "shards" | "gems";
  guaranteedRarePlus: boolean;
  dropRates: Record<Exclude<RarityKey, "cursed">, number>;
}

const BASE_RATES: Record<Exclude<RarityKey, "cursed">, number> = {
  common: 65.0,
  uncommon: 22.0,
  rare: 9.0,
  ultra_rare: 3.2,
  legendary: 0.8,
};

const BONE_BRASS_RATES: Record<Exclude<RarityKey, "cursed">, number> = {
  common: 20.0,
  uncommon: 30.0,
  rare: 26.0,
  ultra_rare: 18.0,
  legendary: 6.0,
};

const CURSED_FOIL_RATES: Record<Exclude<RarityKey, "cursed">, number> = {
  common: 30.0,
  uncommon: 31.0,
  rare: 24.0,
  ultra_rare: 12.0,
  legendary: 3.0,
};

export const PACK_TIERS: Record<string, PackTierSpec> = {
  "standard-crypt": {
    id: "standard-crypt",
    cost: 1000,
    cardCount: 5,
    currency: "coins",
    guaranteedRarePlus: false,
    dropRates: BASE_RATES,
  },
  "graveyard-shift": {
    id: "graveyard-shift",
    cost: 1500,
    cardCount: 5,
    currency: "coins",
    guaranteedRarePlus: false,
    dropRates: BASE_RATES,
  },
  "found-footage": {
    id: "found-footage",
    cost: 1800,
    cardCount: 5,
    currency: "coins",
    guaranteedRarePlus: false,
    dropRates: BASE_RATES,
  },
  "old-world-folio": {
    id: "old-world-folio",
    cost: 2000,
    cardCount: 5,
    currency: "coins",
    guaranteedRarePlus: false,
    dropRates: BASE_RATES,
  },
  "blood-moon": {
    id: "blood-moon",
    cost: 3500,
    cardCount: 5,
    currency: "coins",
    guaranteedRarePlus: true,
    dropRates: BASE_RATES,
  },
  "bone-brass-reliquary": {
    id: "bone-brass-reliquary",
    cost: 450,
    cardCount: 3,
    currency: "shards",
    guaranteedRarePlus: false,
    dropRates: BONE_BRASS_RATES,
  },
  "cursed-foil-bundle": {
    id: "cursed-foil-bundle",
    cost: 500,
    cardCount: 3,
    currency: "gems",
    guaranteedRarePlus: false,
    dropRates: CURSED_FOIL_RATES,
  },
};

export const XP_CONFIG = {
  MAX_LEVEL: 1000,
  XP_PACK_OPENED: 60,
  XP_NEW_CARD_DISCOVERED: 40,
  XP_BATTLE_WIN: 100,
  XP_BATTLE_DRAW: 50,
  XP_BATTLE_LOSS: 30,
  XP_TRADE_COMPLETED: 75,
  XP_TRADE_LISTED: 25,
  XP_GIFT_SENT: 20,
  XP_DAILY_TRIBUTE: 40,
  XP_DUPLICATE_BURNED: 10,
  XP_BULK_BURN_CAP: 150,
  RARITY_BONUS: {
    common: 0,
    uncommon: 5,
    rare: 15,
    ultra_rare: 35,
    legendary: 75,
    cursed: 250,
  } as Record<RarityKey, number>,
};

export function xpRequiredForLevelStep(level: number): number {
  const safe = Math.max(1, Math.min(XP_CONFIG.MAX_LEVEL, level));
  const step = safe - 1;
  return 400 + step * 200 + step * step * 15;
}

export function levelFromXp(totalXp: number): number {
  let level = 1;
  let remaining = Math.max(0, totalXp);
  while (level < XP_CONFIG.MAX_LEVEL) {
    const needed = xpRequiredForLevelStep(level);
    if (remaining >= needed) {
      remaining -= needed;
      level += 1;
    } else {
      break;
    }
  }
  return level;
}

export function rewardForLevel(targetLevel: number): {
  coins: number;
  cryptPacks: number;
} {
  const safe = Math.max(2, Math.min(XP_CONFIG.MAX_LEVEL + 1, targetLevel));
  const coins = 100 + Math.floor((safe - 1) / 2) * 25;
  const cryptPacks = safe % 5 === 0 ? 2 : 1;
  return { coins, cryptPacks };
}

export interface XpOutcome {
  xpGained: number;
  newTotalXp: number;
  previousLevel: number;
  newLevel: number;
  levelUpCoinsEarned: number;
  levelUpPacksEarned: number;
  reason: string;
}

export function computeXpAward(
  currentXp: number,
  currentLevel: number,
  xpDelta: number,
  reason: string
): XpOutcome {
  const safeXp = Math.max(0, currentXp);
  const safeDelta = Math.max(0, xpDelta);
  const prevLevel = Math.max(Math.max(1, currentLevel), levelFromXp(safeXp));
  const newTotalXp = safeXp + safeDelta;
  const newLevel = Math.max(prevLevel, levelFromXp(newTotalXp));

  let levelUpCoinsEarned = 0;
  let levelUpPacksEarned = 0;
  for (let lvl = prevLevel + 1; lvl <= newLevel; lvl++) {
    const reward = rewardForLevel(lvl);
    levelUpCoinsEarned += reward.coins;
    levelUpPacksEarned += reward.cryptPacks;
  }

  return {
    xpGained: safeDelta,
    newTotalXp,
    previousLevel: prevLevel,
    newLevel,
    levelUpCoinsEarned,
    levelUpPacksEarned,
    reason,
  };
}

export interface DailyRewardDay {
  day: number;
  title: string;
  coins: number;
  shards: number;
  freePacks: number;
  xp: number;
}

export const DAILY_LOGIN_DAYS: DailyRewardDay[] = [
  { day: 1, title: "First Omen", coins: 300, shards: 0, freePacks: 0, xp: 40 },
  { day: 2, title: "Crypt Dust", coins: 350, shards: 30, freePacks: 0, xp: 50 },
  { day: 3, title: "Blood Offering", coins: 450, shards: 0, freePacks: 0, xp: 60 },
  { day: 4, title: "Sealed Reliquary", coins: 200, shards: 0, freePacks: 1, xp: 75 },
  { day: 5, title: "Soul Harvest", coins: 500, shards: 60, freePacks: 0, xp: 85 },
  { day: 6, title: "Midnight Tithe", coins: 650, shards: 100, freePacks: 0, xp: 100 },
  { day: 7, title: "Grand Covenant", coins: 1000, shards: 150, freePacks: 2, xp: 200 },
];

export interface ChallengeSpec {
  id: string;
  metric:
    | "PACKS_OPENED"
    | "UNIQUE_CARDS"
    | "BATTLE_WINS"
    | "TRADES_COMPLETED"
    | "CARDS_BURNED"
    | "ACTIVE_FRIENDS";
  target: number;
  xpReward: number;
}

export const CHALLENGES: Record<string, ChallengeSpec> = {
  pack_opener_1: { id: "pack_opener_1", metric: "PACKS_OPENED", target: 1, xpReward: 100 },
  pack_opener_5: { id: "pack_opener_5", metric: "PACKS_OPENED", target: 5, xpReward: 200 },
  pack_opener_15: { id: "pack_opener_15", metric: "PACKS_OPENED", target: 15, xpReward: 350 },
  collector_10: { id: "collector_10", metric: "UNIQUE_CARDS", target: 10, xpReward: 150 },
  collector_25: { id: "collector_25", metric: "UNIQUE_CARDS", target: 25, xpReward: 275 },
  collector_50: { id: "collector_50", metric: "UNIQUE_CARDS", target: 50, xpReward: 450 },
  collector_100: { id: "collector_100", metric: "UNIQUE_CARDS", target: 100, xpReward: 750 },
  battle_win_1: { id: "battle_win_1", metric: "BATTLE_WINS", target: 1, xpReward: 150 },
  battle_win_5: { id: "battle_win_5", metric: "BATTLE_WINS", target: 5, xpReward: 275 },
  battle_win_15: { id: "battle_win_15", metric: "BATTLE_WINS", target: 15, xpReward: 450 },
  trader_1: { id: "trader_1", metric: "TRADES_COMPLETED", target: 1, xpReward: 175 },
  trader_5: { id: "trader_5", metric: "TRADES_COMPLETED", target: 5, xpReward: 350 },
  alchemist_5: { id: "alchemist_5", metric: "CARDS_BURNED", target: 5, xpReward: 150 },
  alchemist_25: { id: "alchemist_25", metric: "CARDS_BURNED", target: 25, xpReward: 300 },
  friends_3: { id: "friends_3", metric: "ACTIVE_FRIENDS", target: 3, xpReward: 225 },
};
