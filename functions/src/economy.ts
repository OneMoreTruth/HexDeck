import * as crypto from "crypto";
import { FieldValue, Timestamp } from "firebase-admin/firestore";
import { onCall, HttpsError } from "firebase-functions/v2/https";
import {
  APP_CONFIG,
  CATALOG,
  CATALOG_BY_ID,
  CHALLENGES,
  CatalogCard,
  DAILY_LOGIN_DAYS,
  PACK_TIERS,
  PackTierSpec,
  RarityKey,
  XP_CONFIG,
  computeXpAward,
} from "./config";
import {
  ENFORCE_APP_CHECK,
  getDb,
  isValidDocId,
  requireAuthUid,
  utcDayKey,
  yesterdayUtcDayKey,
} from "./db";

function secureRandomFloat(): number {
  return crypto.randomBytes(6).readUIntBE(0, 6) / 0x1000000000000;
}

function generateFriendCode(uid: string, attempt: number): string {
  const alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  if (attempt === 0) {
    const clean = uid.replace(/[^A-Za-z0-9]/g, "").toUpperCase().slice(0, 4).padEnd(4, "0");
    return `CRYPT-${clean}`;
  }
  let suffix = "";
  for (let i = 0; i < 6; i++) {
    suffix += alphabet[crypto.randomInt(0, alphabet.length)];
  }
  return `CRYPT-${suffix}`;
}

function rollCardForPack(pack: PackTierSpec, rarePlusOnly: boolean): CatalogCard {
  // Exact 1-in-3,000 roll for CURSED on every card draw across all packs
  const cursedPool = CATALOG.filter((c) => c.rarity === "cursed");
  if (cursedPool.length > 0 && crypto.randomInt(0, APP_CONFIG.CURSED_PULL_DENOMINATOR) === 0) {
    return cursedPool[crypto.randomInt(0, cursedPool.length)];
  }

  let rarity: RarityKey;
  if (rarePlusOnly) {
    const rareW = pack.dropRates.rare;
    const ultraW = pack.dropRates.ultra_rare;
    const legW = pack.dropRates.legendary;
    const roll = secureRandomFloat() * (rareW + ultraW + legW);
    rarity = roll < rareW ? "rare" : roll < rareW + ultraW ? "ultra_rare" : "legendary";
  } else {
    const order: Array<Exclude<RarityKey, "cursed">> = [
      "common",
      "uncommon",
      "rare",
      "ultra_rare",
      "legendary",
    ];
    const total = order.reduce((acc, r) => acc + (pack.dropRates[r] || 0), 0);
    const roll = secureRandomFloat() * Math.max(1, total);
    let cumulative = 0;
    rarity = "common";
    for (const r of order) {
      cumulative += pack.dropRates[r] || 0;
      if (roll < cumulative) {
        rarity = r;
        break;
      }
    }
  }

  let pool = CATALOG.filter((c) => c.rarity === rarity);
  if (pool.length === 0) {
    pool = rarePlusOnly
      ? CATALOG.filter((c) => c.rarity === "rare" || c.rarity === "ultra_rare" || c.rarity === "legendary")
      : CATALOG;
  }
  if (pool.length <= 1) return pool[0];

  const weights = pool.map((card) => {
    if (pack.id === "found-footage") return card.category === "original" ? 3.5 : 1.0;
    if (pack.id === "old-world-folio") {
      return card.category === "public_domain" || card.category === "folklore" ? 3.5 : 1.0;
    }
    if (pack.id === "graveyard-shift") {
      const combatScore = card.stats.power + card.stats.health + card.stats.speed;
      return Math.max(0.6, combatScore / 120.0);
    }
    return 1.0;
  });

  const totalW = weights.reduce((a, b) => a + b, 0);
  let pick = secureRandomFloat() * totalW;
  for (let i = 0; i < pool.length; i++) {
    pick -= weights[i];
    if (pick <= 0) return pool[i];
  }
  return pool[pool.length - 1];
}

export const initializeAccount = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const db = getDb();
    const userRef = db.collection("users").doc(uid);

    const rawName =
      typeof request.data?.displayName === "string" ? request.data.displayName.trim() : "";
    const tokenName =
      typeof request.auth?.token?.name === "string" ? request.auth.token.name.trim() : "";
    const tokenEmailPrefix =
      typeof request.auth?.token?.email === "string"
        ? request.auth.token.email.split("@")[0]
        : "";
    const fallbackName = (rawName || tokenName || tokenEmailPrefix || "Player").slice(0, 60);

    return await db.runTransaction(async (tx) => {
      const userSnap = await tx.get(userRef);
      if (userSnap.exists) {
        const data = userSnap.data() || {};
        const existingCode = typeof data.friendCode === "string" ? data.friendCode : "";
        if (existingCode) {
          const idxRef = db.collection("friend_code_index").doc(existingCode);
          const idxSnap = await tx.get(idxRef);
          if (!idxSnap.exists) {
            tx.set(idxRef, {
              userId: uid,
              displayName: data.displayName || fallbackName,
              friendCode: existingCode,
              updatedAt: FieldValue.serverTimestamp(),
            });
          }
          return { userId: uid, friendCode: existingCode, created: false };
        }
      }

      let allocatedCode = "";
      for (let attempt = 0; attempt < 12; attempt++) {
        const candidate = generateFriendCode(uid, attempt);
        const idxRef = db.collection("friend_code_index").doc(candidate);
        const idxSnap = await tx.get(idxRef);
        if (!idxSnap.exists || idxSnap.data()?.userId === uid) {
          allocatedCode = candidate;
          tx.set(idxRef, {
            userId: uid,
            displayName: fallbackName,
            friendCode: candidate,
            updatedAt: FieldValue.serverTimestamp(),
          });
          break;
        }
      }
      if (!allocatedCode) {
        throw new HttpsError("resource-exhausted", "Unable to allocate a unique friend code.");
      }

      if (!userSnap.exists) {
        tx.set(userRef, {
          userId: uid,
          displayName: fallbackName,
          friendCode: allocatedCode,
          coins: APP_CONFIG.STARTING_COINS,
          shards: APP_CONFIG.STARTING_SHARDS,
          wins: 0,
          losses: 0,
          packsOpened: 0,
          freePacks: APP_CONFIG.STARTING_FREE_PACKS,
          xp: 0,
          level: 1,
          tradesCompleted: 0,
          cardsBurned: 0,
          claimedChallengeIds: [],
          createdAt: FieldValue.serverTimestamp(),
          updatedAt: FieldValue.serverTimestamp(),
        });
      } else {
        tx.update(userRef, {
          friendCode: allocatedCode,
          updatedAt: FieldValue.serverTimestamp(),
        });
      }

      return { userId: uid, friendCode: allocatedCode, created: !userSnap.exists };
    });
  }
);

export const openPack = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const packTierId = typeof request.data?.packTierId === "string" ? request.data.packTierId : "standard-crypt";
    const useFreePack = request.data?.useFreePack === true;
    const useTimedFreePack = request.data?.useTimedFreePack === true;

    const effectiveTierId = useFreePack || useTimedFreePack ? "standard-crypt" : packTierId;
    const pack = PACK_TIERS[effectiveTierId];
    if (!pack) {
      throw new HttpsError("invalid-argument", `Unknown pack tier: ${effectiveTierId}`);
    }
    if (!useFreePack && !useTimedFreePack && pack.currency === "gems") {
      throw new HttpsError("failed-precondition", "Gems are not live yet.");
    }

    const db = getDb();
    const userRef = db.collection("users").doc(uid);

    return await db.runTransaction(async (tx) => {
      const userSnap = await tx.get(userRef);
      if (!userSnap.exists) {
        throw new HttpsError("failed-precondition", "Player profile not initialized.");
      }
      const user = userSnap.data() || {};
      const coins = Number(user.coins ?? 0);
      const shards = Number(user.shards ?? 0);
      const freePacks = Number(user.freePacks ?? 0);
      const packsOpened = Number(user.packsOpened ?? 0);
      const xp = Number(user.xp ?? 0);
      const level = Number(user.level ?? 1);

      if (useTimedFreePack) {
        const lastClaim = user.lastTimedPackClaimAt as Timestamp | null | undefined;
        if (lastClaim) {
          const remainingMs =
            lastClaim.toMillis() + APP_CONFIG.FREE_PACK_COOLDOWN_MS - Date.now();
          if (remainingMs > 0) {
            throw new HttpsError(
              "failed-precondition",
              "Timed free pack is still on cooldown."
            );
          }
        }
      } else if (useFreePack) {
        if (freePacks <= 0) {
          throw new HttpsError("failed-precondition", "No free packs remaining.");
        }
      } else if (pack.currency === "shards") {
        if (shards < pack.cost) {
          throw new HttpsError("failed-precondition", "Insufficient Soul Shards.");
        }
      } else if (coins < pack.cost) {
        throw new HttpsError("failed-precondition", "Insufficient Coins.");
      }

      // Roll cards with server CSPRNG
      const rolledCards: CatalogCard[] = [];
      for (let slot = 0; slot < pack.cardCount; slot++) {
        const isGuaranteed =
          !useFreePack &&
          !useTimedFreePack &&
          pack.guaranteedRarePlus &&
          slot === pack.cardCount - 1;
        rolledCards.push(rollCardForPack(pack, isGuaranteed));
      }

      // Read current quantities for unique rolled card IDs inside the transaction
      const uniqueIds = Array.from(new Set(rolledCards.map((c) => c.id)));
      const existingQty = new Map<string, number>();
      const existingDoc = new Map<string, boolean>();
      for (const cardId of uniqueIds) {
        const snap = await tx.get(userRef.collection("collection").doc(cardId));
        existingDoc.set(cardId, snap.exists);
        existingQty.set(cardId, snap.exists ? Number(snap.data()?.quantity ?? 0) : 0);
      }

      const runningQty = new Map(existingQty);
      let newDiscoveries = 0;
      let rarityBonusXp = 0;
      const pulls = rolledCards.map((card) => {
        const prev = runningQty.get(card.id) ?? 0;
        const next = prev + 1;
        runningQty.set(card.id, next);
        const isNew = prev === 0;
        if (isNew) newDiscoveries++;
        rarityBonusXp += XP_CONFIG.RARITY_BONUS[card.rarity] || 0;
        return { cardId: card.id, isNew, newTotalOwned: next };
      });

      const xpDelta =
        XP_CONFIG.XP_PACK_OPENED +
        newDiscoveries * XP_CONFIG.XP_NEW_CARD_DISCOVERED +
        rarityBonusXp;
      const xpOutcome = computeXpAward(xp, level, xpDelta, "Pack Opened");

      let nextCoins = coins + xpOutcome.levelUpCoinsEarned;
      let nextShards = shards;
      let nextFreePacks = freePacks + xpOutcome.levelUpPacksEarned;

      if (useFreePack) {
        nextFreePacks -= 1;
      } else if (!useTimedFreePack) {
        if (pack.currency === "shards") nextShards -= pack.cost;
        else nextCoins -= pack.cost;
      }

      const profileUpdate: Record<string, unknown> = {
        coins: nextCoins,
        shards: nextShards,
        freePacks: nextFreePacks,
        packsOpened: packsOpened + 1,
        xp: xpOutcome.newTotalXp,
        level: xpOutcome.newLevel,
        updatedAt: FieldValue.serverTimestamp(),
      };
      if (useTimedFreePack) {
        profileUpdate.lastTimedPackClaimAt = FieldValue.serverTimestamp();
      }
      tx.update(userRef, profileUpdate);

      for (const cardId of uniqueIds) {
        const cardRef = userRef.collection("collection").doc(cardId);
        const qty = runningQty.get(cardId) ?? 1;
        if (existingDoc.get(cardId)) {
          tx.update(cardRef, { quantity: qty, updatedAt: FieldValue.serverTimestamp() });
        } else {
          tx.set(cardRef, {
            cardId,
            quantity: qty,
            updatedAt: FieldValue.serverTimestamp(),
          });
        }
      }

      return { pulls, xpOutcome };
    });
  }
);

export const sacrificeDuplicate = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const cardId = request.data?.cardId;
    if (!isValidDocId(cardId)) {
      throw new HttpsError("invalid-argument", "Invalid cardId.");
    }
    const card = CATALOG_BY_ID.get(cardId);
    if (!card) {
      throw new HttpsError("not-found", "Card not found in catalog.");
    }

    const db = getDb();
    const userRef = db.collection("users").doc(uid);
    const cardRef = userRef.collection("collection").doc(cardId);

    return await db.runTransaction(async (tx) => {
      const [userSnap, cardSnap] = await Promise.all([tx.get(userRef), tx.get(cardRef)]);
      if (!userSnap.exists) throw new HttpsError("failed-precondition", "Profile missing.");
      const qty = Number(cardSnap.data()?.quantity ?? 0);
      if (qty <= 1) {
        throw new HttpsError("failed-precondition", "Cannot sacrifice your last copy.");
      }

      const user = userSnap.data() || {};
      const shardGain = APP_CONFIG.BURN_VALUES[card.rarity] ?? 5;
      const xpOutcome = computeXpAward(
        Number(user.xp ?? 0),
        Number(user.level ?? 1),
        XP_CONFIG.XP_DUPLICATE_BURNED,
        "Duplicate Burned"
      );

      tx.update(cardRef, { quantity: qty - 1, updatedAt: FieldValue.serverTimestamp() });
      tx.update(userRef, {
        shards: Number(user.shards ?? 0) + shardGain,
        coins: Number(user.coins ?? 0) + xpOutcome.levelUpCoinsEarned,
        freePacks: Number(user.freePacks ?? 0) + xpOutcome.levelUpPacksEarned,
        cardsBurned: Number(user.cardsBurned ?? 0) + 1,
        xp: xpOutcome.newTotalXp,
        level: xpOutcome.newLevel,
        updatedAt: FieldValue.serverTimestamp(),
      });

      return { shardsEarned: shardGain, xpOutcome };
    });
  }
);

export const bulkSacrificeDuplicates = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const rawIds: unknown[] = Array.isArray(request.data?.cardIds) ? request.data.cardIds : [];
    const cardIds: string[] = Array.from(
      new Set<string>(rawIds.filter((id): id is string => isValidDocId(id)))
    ).slice(0, 150);
    if (cardIds.length === 0) {
      throw new HttpsError("invalid-argument", "Provide at least one valid cardId.");
    }

    const db = getDb();
    const userRef = db.collection("users").doc(uid);

    return await db.runTransaction(async (tx) => {
      const userSnap = await tx.get(userRef);
      if (!userSnap.exists) throw new HttpsError("failed-precondition", "Profile missing.");
      const user = userSnap.data() || {};

      let totalBurned = 0;
      let totalShards = 0;
      const updates: Array<{ ref: FirebaseFirestore.DocumentReference; newQty: number }> = [];

      for (const cardId of cardIds) {
        const card = CATALOG_BY_ID.get(cardId);
        if (!card) continue;
        const cardRef = userRef.collection("collection").doc(cardId);
        const snap = await tx.get(cardRef);
        const qty = Number(snap.data()?.quantity ?? 0);
        if (qty > 1) {
          const burnCount = qty - 1;
          totalBurned += burnCount;
          totalShards += burnCount * (APP_CONFIG.BURN_VALUES[card.rarity] ?? 5);
          updates.push({ ref: cardRef, newQty: 1 });
        }
      }

      if (totalBurned === 0) {
        throw new HttpsError("failed-precondition", "No duplicate copies available to burn.");
      }

      const xpDelta = Math.min(
        XP_CONFIG.XP_BULK_BURN_CAP,
        totalBurned * XP_CONFIG.XP_DUPLICATE_BURNED
      );
      const xpOutcome = computeXpAward(
        Number(user.xp ?? 0),
        Number(user.level ?? 1),
        xpDelta,
        "Bulk Duplicate Burn"
      );

      for (const u of updates) {
        tx.update(u.ref, { quantity: u.newQty, updatedAt: FieldValue.serverTimestamp() });
      }
      tx.update(userRef, {
        shards: Number(user.shards ?? 0) + totalShards,
        coins: Number(user.coins ?? 0) + xpOutcome.levelUpCoinsEarned,
        freePacks: Number(user.freePacks ?? 0) + xpOutcome.levelUpPacksEarned,
        cardsBurned: Number(user.cardsBurned ?? 0) + totalBurned,
        xp: xpOutcome.newTotalXp,
        level: xpOutcome.newLevel,
        updatedAt: FieldValue.serverTimestamp(),
      });

      return {
        cardsBurned: totalBurned,
        shardsEarned: totalShards,
        xpOutcome,
      };
    });
  }
);

export const craftCard = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const cardId = request.data?.cardId;
    if (!isValidDocId(cardId)) {
      throw new HttpsError("invalid-argument", "Invalid cardId.");
    }
    const card = CATALOG_BY_ID.get(cardId);
    if (!card) {
      throw new HttpsError("not-found", "Card not found in catalog.");
    }
    const cost = APP_CONFIG.CRAFT_COSTS[card.rarity];

    const db = getDb();
    const userRef = db.collection("users").doc(uid);
    const cardRef = userRef.collection("collection").doc(cardId);

    return await db.runTransaction(async (tx) => {
      const [userSnap, cardSnap] = await Promise.all([tx.get(userRef), tx.get(cardRef)]);
      if (!userSnap.exists) throw new HttpsError("failed-precondition", "Profile missing.");
      const user = userSnap.data() || {};
      const shards = Number(user.shards ?? 0);
      if (shards < cost) {
        throw new HttpsError("failed-precondition", `Need ${cost} Soul Shards to craft ${card.name}.`);
      }

      const prevQty = Number(cardSnap.data()?.quantity ?? 0);
      const isNew = prevQty === 0;
      const xpOutcome = computeXpAward(
        Number(user.xp ?? 0),
        Number(user.level ?? 1),
        isNew ? XP_CONFIG.XP_NEW_CARD_DISCOVERED : 0,
        "Card Crafted"
      );

      tx.update(userRef, {
        shards: shards - cost,
        coins: Number(user.coins ?? 0) + xpOutcome.levelUpCoinsEarned,
        freePacks: Number(user.freePacks ?? 0) + xpOutcome.levelUpPacksEarned,
        xp: xpOutcome.newTotalXp,
        level: xpOutcome.newLevel,
        updatedAt: FieldValue.serverTimestamp(),
      });

      if (cardSnap.exists) {
        tx.update(cardRef, { quantity: prevQty + 1, updatedAt: FieldValue.serverTimestamp() });
      } else {
        tx.set(cardRef, { cardId, quantity: 1, updatedAt: FieldValue.serverTimestamp() });
      }

      return { cardId, cost, newQuantity: prevQty + 1, xpOutcome };
    });
  }
);

export const claimDailyLoginBonus = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const db = getDb();
    const userRef = db.collection("users").doc(uid);

    const now = new Date();
    const todayKey = utcDayKey(now);
    const yesterdayKey = yesterdayUtcDayKey(now);

    return await db.runTransaction(async (tx) => {
      const snap = await tx.get(userRef);
      if (!snap.exists) throw new HttpsError("failed-precondition", "Profile missing.");
      const user = snap.data() || {};

      const lastKey = typeof user.dailyLoginDayKey === "string" ? user.dailyLoginDayKey : "";
      const lastStreak = Number(user.dailyLoginStreak ?? 0);

      if (lastKey && lastKey >= todayKey) {
        throw new HttpsError("failed-precondition", "Daily login reward already claimed today.");
      }

      let nextDay = 1;
      if (lastKey === yesterdayKey && lastStreak >= 1 && lastStreak < 7) {
        nextDay = lastStreak + 1;
      }

      const reward = DAILY_LOGIN_DAYS[nextDay - 1];
      const xpOutcome = computeXpAward(
        Number(user.xp ?? 0),
        Number(user.level ?? 1),
        reward.xp,
        `Daily Tribute Day ${reward.day}`
      );

      tx.update(userRef, {
        coins: Number(user.coins ?? 0) + reward.coins + xpOutcome.levelUpCoinsEarned,
        shards: Number(user.shards ?? 0) + reward.shards,
        freePacks:
          Number(user.freePacks ?? 0) + reward.freePacks + xpOutcome.levelUpPacksEarned,
        xp: xpOutcome.newTotalXp,
        level: xpOutcome.newLevel,
        dailyLoginDayKey: todayKey,
        dailyLoginStreak: nextDay,
        updatedAt: FieldValue.serverTimestamp(),
      });

      return {
        dayNumber: reward.day,
        rewardTitle: reward.title,
        coinsEarned: reward.coins,
        shardsEarned: reward.shards,
        freePacksEarned: reward.freePacks,
        xpOutcome,
      };
    });
  }
);

export const claimFriendMilestoneReward = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const db = getDb();
    const userRef = db.collection("users").doc(uid);

    const friendshipsSnap = await db
      .collection("friendships")
      .where("memberIds", "array-contains", uid)
      .where("status", "==", "ACTIVE")
      .get();

    if (friendshipsSnap.size < APP_CONFIG.FRIEND_MILESTONE_TARGET) {
      throw new HttpsError(
        "failed-precondition",
        `Need ${APP_CONFIG.FRIEND_MILESTONE_TARGET} active friends to claim this milestone.`
      );
    }

    return await db.runTransaction(async (tx) => {
      const userSnap = await tx.get(userRef);
      if (!userSnap.exists) throw new HttpsError("failed-precondition", "Profile missing.");
      const user = userSnap.data() || {};
      if (user.friendMilestoneClaimed === true) {
        throw new HttpsError("already-exists", "Friend milestone already claimed.");
      }

      tx.update(userRef, {
        coins: Number(user.coins ?? 0) + APP_CONFIG.FRIEND_MILESTONE_REWARD_COINS,
        friendMilestoneClaimed: true,
        updatedAt: FieldValue.serverTimestamp(),
      });

      return { coinsAwarded: APP_CONFIG.FRIEND_MILESTONE_REWARD_COINS };
    });
  }
);

export const claimChallenge = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const challengeId = request.data?.challengeId;
    if (typeof challengeId !== "string" || !CHALLENGES[challengeId]) {
      throw new HttpsError("invalid-argument", "Invalid challengeId.");
    }
    const spec = CHALLENGES[challengeId];
    const db = getDb();
    const userRef = db.collection("users").doc(uid);

    // Pre-fetch collection/friends count server-side if required by the challenge metric
    let metricOverride: number | null = null;
    if (spec.metric === "UNIQUE_CARDS") {
      const colSnap = await userRef.collection("collection").where("quantity", ">", 0).get();
      metricOverride = colSnap.size;
    } else if (spec.metric === "ACTIVE_FRIENDS") {
      const fSnap = await db
        .collection("friendships")
        .where("memberIds", "array-contains", uid)
        .where("status", "==", "ACTIVE")
        .get();
      metricOverride = fSnap.size;
    }

    return await db.runTransaction(async (tx) => {
      const userSnap = await tx.get(userRef);
      if (!userSnap.exists) throw new HttpsError("failed-precondition", "Profile missing.");
      const user = userSnap.data() || {};
      const claimed: string[] = Array.isArray(user.claimedChallengeIds)
        ? user.claimedChallengeIds
        : [];
      if (claimed.includes(challengeId)) {
        throw new HttpsError("already-exists", "Challenge already claimed.");
      }

      let currentVal = 0;
      if (metricOverride !== null) {
        currentVal = metricOverride;
      } else if (spec.metric === "PACKS_OPENED") {
        currentVal = Number(user.packsOpened ?? 0);
      } else if (spec.metric === "BATTLE_WINS") {
        currentVal = Number(user.wins ?? 0);
      } else if (spec.metric === "TRADES_COMPLETED") {
        currentVal = Number(user.tradesCompleted ?? 0);
      } else if (spec.metric === "CARDS_BURNED") {
        currentVal = Number(user.cardsBurned ?? 0);
      }

      if (currentVal < spec.target) {
        throw new HttpsError("failed-precondition", "Challenge requirements not yet met.");
      }

      const xpOutcome = computeXpAward(
        Number(user.xp ?? 0),
        Number(user.level ?? 1),
        spec.xpReward,
        `Challenge: ${spec.id}`
      );

      tx.update(userRef, {
        claimedChallengeIds: [...claimed, challengeId],
        coins: Number(user.coins ?? 0) + xpOutcome.levelUpCoinsEarned,
        freePacks: Number(user.freePacks ?? 0) + xpOutcome.levelUpPacksEarned,
        xp: xpOutcome.newTotalXp,
        level: xpOutcome.newLevel,
        updatedAt: FieldValue.serverTimestamp(),
      });

      return { xpOutcome };
    });
  }
);
