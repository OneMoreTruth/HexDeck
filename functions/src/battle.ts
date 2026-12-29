import * as crypto from "crypto";
import { FieldValue, Timestamp } from "firebase-admin/firestore";
import { onCall, HttpsError } from "firebase-functions/v2/https";
import {
  APP_CONFIG,
  CATALOG_BY_ID,
  RARITY_RANK,
  StatKey,
  XP_CONFIG,
  computeXpAward,
} from "./config";
import {
  ENFORCE_APP_CHECK,
  assertNotBanned,
  getDb,
  isValidDocId,
  requireAuthUid,
} from "./db";

const STAT_CATEGORIES: StatKey[] = ["power", "health", "fear", "speed", "occult"];

function shortId(prefix: string): string {
  return `${prefix}_${crypto.randomBytes(6).toString("hex")}`;
}

function generateRoomCode(prefix: string | null): string {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  const len = prefix ? 4 : 6;
  let code = "";
  for (let i = 0; i < len; i++) {
    code += chars[crypto.randomInt(0, chars.length)];
  }
  return prefix ? `${prefix}-${code}` : code;
}

function pickBattleCategories(): string[] {
  const pool = [...STAT_CATEGORIES];
  for (let i = pool.length - 1; i > 0; i--) {
    const j = crypto.randomInt(0, i + 1);
    [pool[i], pool[j]] = [pool[j], pool[i]];
  }
  return pool.slice(0, APP_CONFIG.BATTLE_ROUNDS).map((c) => c.toUpperCase());
}

async function verifyOwnedDeck(
  tx: FirebaseFirestore.Transaction,
  userRef: FirebaseFirestore.DocumentReference,
  deck: unknown
): Promise<string[]> {
  if (!Array.isArray(deck) || deck.length !== APP_CONFIG.BATTLE_DECK_SIZE) {
    throw new HttpsError(
      "invalid-argument",
      `Deck must contain exactly ${APP_CONFIG.BATTLE_DECK_SIZE} cards.`
    );
  }
  const counts = new Map<string, number>();
  const cleanDeck: string[] = [];
  for (const item of deck) {
    if (!isValidDocId(item) || !CATALOG_BY_ID.has(item)) {
      throw new HttpsError("invalid-argument", `Invalid card in deck: ${String(item)}`);
    }
    cleanDeck.push(item);
    counts.set(item, (counts.get(item) ?? 0) + 1);
  }

  for (const [cardId, needed] of counts.entries()) {
    const snap = await tx.get(userRef.collection("collection").doc(cardId));
    const owned = Number(snap.data()?.quantity ?? 0);
    if (owned < needed) {
      throw new HttpsError("failed-precondition", `Insufficient copies of ${cardId}.`);
    }
  }
  return cleanDeck;
}

function resolvePvpRounds(
  hostMoves: string[],
  guestMoves: string[],
  categories: string[]
): { hostWins: number; guestWins: number } {
  let hostWins = 0;
  let guestWins = 0;
  const count = Math.min(APP_CONFIG.BATTLE_ROUNDS, hostMoves.length, guestMoves.length);
  for (let i = 0; i < count; i++) {
    const hCard = CATALOG_BY_ID.get(hostMoves[i]);
    const gCard = CATALOG_BY_ID.get(guestMoves[i]);
    if (!hCard || !gCard) continue;
    const cat = (categories[i] || "POWER").toLowerCase() as StatKey;
    const hStat = hCard.stats[cat] ?? 0;
    const gStat = gCard.stats[cat] ?? 0;
    if (hStat > gStat) {
      hostWins++;
    } else if (gStat > hStat) {
      guestWins++;
    } else {
      const hRank = RARITY_RANK[hCard.rarity] ?? 1;
      const gRank = RARITY_RANK[gCard.rarity] ?? 1;
      if (hRank > gRank) hostWins++;
      else if (gRank > hRank) guestWins++;
    }
  }
  return { hostWins, guestWins };
}

export const createBattleMatch = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const mode = request.data?.mode === "FRIEND" ? "FRIEND" : "PUBLIC";
    const db = getDb();
    const userRef = db.collection("users").doc(uid);

    return await db.runTransaction(async (tx) => {
      await assertNotBanned(tx, db, "battle_bans", uid);
      const userSnap = await tx.get(userRef);
      if (!userSnap.exists) throw new HttpsError("failed-precondition", "Profile missing.");
      const deck = await verifyOwnedDeck(tx, userRef, request.data?.deck);

      const user = userSnap.data() || {};
      const matchId = shortId("bm");
      const roomCode = generateRoomCode(mode === "PUBLIC" ? "PUB" : null);
      const categories = pickBattleCategories();

      // Store deck & categories in server-only secret doc until an opponent joins (prevents deck spying)
      tx.set(db.collection("battle_match_secrets").doc(matchId), {
        hostId: uid,
        hostDeck: deck,
        categories,
        createdAt: FieldValue.serverTimestamp(),
      });

      tx.set(db.collection("battle_matches").doc(matchId), {
        mode,
        roomCode,
        status: "WAITING",
        hostId: uid,
        hostName: String(user.displayName || "Player").slice(0, 60),
        hostCode: String(user.friendCode || "").slice(0, 20),
        hostDeck: [],
        categories: [],
        hostMoves: [],
        guestMoves: [],
        rewardsSettled: false,
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      });

      return { matchId, mode, roomCode };
    });
  }
);

export const joinBattleMatch = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const guestId = requireAuthUid(request);
    const matchId = request.data?.matchId;
    if (!isValidDocId(matchId)) {
      throw new HttpsError("invalid-argument", "Invalid matchId.");
    }

    const db = getDb();
    const matchRef = db.collection("battle_matches").doc(matchId);
    const secretRef = db.collection("battle_match_secrets").doc(matchId);
    const guestRef = db.collection("users").doc(guestId);

    return await db.runTransaction(async (tx) => {
      await assertNotBanned(tx, db, "battle_bans", guestId);
      const [matchSnap, secretSnap, guestSnap] = await Promise.all([
        tx.get(matchRef),
        tx.get(secretRef),
        tx.get(guestRef),
      ]);
      if (!matchSnap.exists) throw new HttpsError("not-found", "Match not found.");
      if (!guestSnap.exists) throw new HttpsError("failed-precondition", "Profile missing.");

      const match = matchSnap.data() || {};
      if (match.status !== "WAITING") {
        throw new HttpsError("failed-precondition", "Match is no longer waiting for a challenger.");
      }
      if (match.hostId === guestId) {
        throw new HttpsError("invalid-argument", "Cannot join your own match.");
      }

      const guestDeck = await verifyOwnedDeck(tx, guestRef, request.data?.deck);
      const secret = secretSnap.data() || {};
      const hostDeck: string[] = Array.isArray(secret.hostDeck)
        ? secret.hostDeck
        : Array.isArray(match.hostDeck)
        ? match.hostDeck
        : [];
      const categories: string[] = Array.isArray(secret.categories)
        ? secret.categories
        : Array.isArray(match.categories)
        ? match.categories
        : pickBattleCategories();

      const guest = guestSnap.data() || {};
      tx.update(matchRef, {
        status: "IN_PROGRESS",
        hostDeck,
        categories,
        guestId,
        guestName: String(guest.displayName || "Player").slice(0, 60),
        guestCode: String(guest.friendCode || "").slice(0, 20),
        guestDeck,
        updatedAt: FieldValue.serverTimestamp(),
      });

      return { matchId, status: "IN_PROGRESS" };
    });
  }
);

export const submitPvpMove = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const matchId = request.data?.matchId;
    const cardId = request.data?.cardId;
    if (!isValidDocId(matchId) || !isValidDocId(cardId)) {
      throw new HttpsError("invalid-argument", "Invalid matchId or cardId.");
    }

    const db = getDb();
    const matchRef = db.collection("battle_matches").doc(matchId);

    return await db.runTransaction(async (tx) => {
      const matchSnap = await tx.get(matchRef);
      if (!matchSnap.exists) throw new HttpsError("not-found", "Match not found.");
      const match = matchSnap.data() || {};
      if (match.status !== "IN_PROGRESS") {
        throw new HttpsError("failed-precondition", "Match is not in progress.");
      }

      const hostId = String(match.hostId || "");
      const guestId = String(match.guestId || "");
      const isHost = hostId === uid;
      const isGuest = guestId === uid;
      if (!isHost && !isGuest) {
        throw new HttpsError("permission-denied", "You are not a participant in this match.");
      }

      const hostMoves: string[] = Array.isArray(match.hostMoves) ? [...match.hostMoves] : [];
      const guestMoves: string[] = Array.isArray(match.guestMoves) ? [...match.guestMoves] : [];
      const hLen = hostMoves.length;
      const gLen = guestMoves.length;
      const roundIdx = Math.min(hLen, gLen);

      const hostTurn =
        roundIdx < APP_CONFIG.BATTLE_ROUNDS &&
        ((roundIdx % 2 === 0 && hLen === gLen) || (roundIdx % 2 === 1 && gLen === hLen + 1));
      const guestTurn =
        roundIdx < APP_CONFIG.BATTLE_ROUNDS &&
        ((roundIdx % 2 === 1 && gLen === hLen) || (roundIdx % 2 === 0 && hLen === gLen + 1));

      if (isHost && !hostTurn) {
        throw new HttpsError("failed-precondition", "Not host's turn.");
      }
      if (isGuest && !guestTurn) {
        throw new HttpsError("failed-precondition", "Not guest's turn.");
      }

      const myDeck: string[] = isHost
        ? Array.isArray(match.hostDeck)
          ? match.hostDeck
          : []
        : Array.isArray(match.guestDeck)
        ? match.guestDeck
        : [];
      const myMoves = isHost ? hostMoves : guestMoves;
      const inDeckCount = myDeck.filter((id) => id === cardId).length;
      const alreadyPlayedCount = myMoves.filter((id) => id === cardId).length;
      if (inDeckCount <= alreadyPlayedCount) {
        throw new HttpsError("failed-precondition", "Card is not available in your remaining hand.");
      }

      if (isHost) hostMoves.push(cardId);
      else guestMoves.push(cardId);

      const resolved =
        hostMoves.length === APP_CONFIG.BATTLE_ROUNDS &&
        guestMoves.length === APP_CONFIG.BATTLE_ROUNDS;

      if (!resolved) {
        tx.update(matchRef, {
          hostMoves,
          guestMoves,
          updatedAt: FieldValue.serverTimestamp(),
        });
        return { matchId, status: "IN_PROGRESS" };
      }

      // Match completed: resolve deterministically and atomically reward BOTH host and guest!
      const categories: string[] = Array.isArray(match.categories) ? match.categories : [];
      const { hostWins, guestWins } = resolvePvpRounds(hostMoves, guestMoves, categories);
      const isDraw = hostWins === guestWins;
      const hostWon = hostWins > guestWins;
      const guestWon = guestWins > hostWins;

      const drawCoins = Math.floor(
        (APP_CONFIG.BATTLE_PVP_WIN_COINS + APP_CONFIG.BATTLE_PVP_LOSS_COINS) / 2
      );
      const hostCoins = hostWon
        ? APP_CONFIG.BATTLE_PVP_WIN_COINS
        : isDraw
        ? drawCoins
        : APP_CONFIG.BATTLE_PVP_LOSS_COINS;
      const guestCoins = guestWon
        ? APP_CONFIG.BATTLE_PVP_WIN_COINS
        : isDraw
        ? drawCoins
        : APP_CONFIG.BATTLE_PVP_LOSS_COINS;

      const hostXpDelta = hostWon
        ? XP_CONFIG.XP_BATTLE_WIN
        : isDraw
        ? XP_CONFIG.XP_BATTLE_DRAW
        : XP_CONFIG.XP_BATTLE_LOSS;
      const guestXpDelta = guestWon
        ? XP_CONFIG.XP_BATTLE_WIN
        : isDraw
        ? XP_CONFIG.XP_BATTLE_DRAW
        : XP_CONFIG.XP_BATTLE_LOSS;

      const hostRef = db.collection("users").doc(hostId);
      const guestRef = db.collection("users").doc(guestId);
      const [hostSnap, guestSnap] = await Promise.all([tx.get(hostRef), tx.get(guestRef)]);

      if (hostSnap.exists && !match.rewardsSettled) {
        const h = hostSnap.data() || {};
        const hXp = computeXpAward(Number(h.xp ?? 0), Number(h.level ?? 1), hostXpDelta, "PvP Battle");
        tx.update(hostRef, {
          coins: Number(h.coins ?? 0) + hostCoins + hXp.levelUpCoinsEarned,
          freePacks: Number(h.freePacks ?? 0) + hXp.levelUpPacksEarned,
          wins: Number(h.wins ?? 0) + (hostWon ? 1 : 0),
          losses: Number(h.losses ?? 0) + (guestWon ? 1 : 0), // draws do NOT count as a loss
          xp: hXp.newTotalXp,
          level: hXp.newLevel,
          updatedAt: FieldValue.serverTimestamp(),
        });
      }

      if (guestSnap.exists && !match.rewardsSettled) {
        const g = guestSnap.data() || {};
        const gXp = computeXpAward(Number(g.xp ?? 0), Number(g.level ?? 1), guestXpDelta, "PvP Battle");
        tx.update(guestRef, {
          coins: Number(g.coins ?? 0) + guestCoins + gXp.levelUpCoinsEarned,
          freePacks: Number(g.freePacks ?? 0) + gXp.levelUpPacksEarned,
          wins: Number(g.wins ?? 0) + (guestWon ? 1 : 0),
          losses: Number(g.losses ?? 0) + (hostWon ? 1 : 0), // draws do NOT count as a loss
          xp: gXp.newTotalXp,
          level: gXp.newLevel,
          updatedAt: FieldValue.serverTimestamp(),
        });
      }

      tx.update(matchRef, {
        hostMoves,
        guestMoves,
        status: "RESOLVED",
        hostWins,
        guestWins,
        rewardsSettled: true,
        updatedAt: FieldValue.serverTimestamp(),
      });

      return { matchId, status: "RESOLVED", hostWins, guestWins, isDraw };
    });
  }
);

export const cancelBattleMatch = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const matchId = request.data?.matchId;
    if (!isValidDocId(matchId)) {
      throw new HttpsError("invalid-argument", "Invalid matchId.");
    }

    const db = getDb();
    const matchRef = db.collection("battle_matches").doc(matchId);

    return await db.runTransaction(async (tx) => {
      const snap = await tx.get(matchRef);
      if (!snap.exists) return { matchId, status: "CANCELLED" };
      const match = snap.data() || {};
      const isParticipant = match.hostId === uid || match.guestId === uid;
      if (!isParticipant) {
        throw new HttpsError("permission-denied", "Only match participants can cancel.");
      }
      if (match.status === "RESOLVED" || match.status === "CANCELLED") {
        return { matchId, status: match.status };
      }
      tx.update(matchRef, {
        status: "CANCELLED",
        updatedAt: FieldValue.serverTimestamp(),
      });
      return { matchId, status: "CANCELLED" };
    });
  }
);

export const submitBotBattleOutcome = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const difficulty =
      typeof request.data?.difficulty === "string"
        ? request.data.difficulty.toUpperCase()
        : "HUNTER";
    const payout = APP_CONFIG.BOT_PAYOUTS[difficulty];
    if (!payout) {
      throw new HttpsError("invalid-argument", `Unknown bot difficulty: ${difficulty}`);
    }
    const outcome =
      request.data?.outcome === "WIN" || request.data?.outcome === "DRAW"
        ? request.data.outcome
        : "LOSS";

    const db = getDb();
    const userRef = db.collection("users").doc(uid);

    return await db.runTransaction(async (tx) => {
      await assertNotBanned(tx, db, "battle_bans", uid);
      const userSnap = await tx.get(userRef);
      if (!userSnap.exists) throw new HttpsError("failed-precondition", "Profile missing.");
      await verifyOwnedDeck(tx, userRef, request.data?.deck);

      const user = userSnap.data() || {};
      // Basic anti-spam throttle: minimum 10 seconds between bot battle payouts
      const lastBotAt = user.lastBotBattleAt as Timestamp | null | undefined;
      if (lastBotAt && Date.now() - lastBotAt.toMillis() < 10_000) {
        throw new HttpsError("resource-exhausted", "Please wait a moment before submitting another battle.");
      }

      const isWin = outcome === "WIN";
      const isDraw = outcome === "DRAW";
      const coinsAwarded = isWin
        ? payout.win
        : isDraw
        ? Math.floor((payout.win + payout.loss) / 2)
        : payout.loss;
      const xpDelta = isWin
        ? XP_CONFIG.XP_BATTLE_WIN
        : isDraw
        ? XP_CONFIG.XP_BATTLE_DRAW
        : XP_CONFIG.XP_BATTLE_LOSS;
      const xpOutcome = computeXpAward(
        Number(user.xp ?? 0),
        Number(user.level ?? 1),
        xpDelta,
        `Bot Battle (${difficulty})`
      );

      tx.update(userRef, {
        coins: Number(user.coins ?? 0) + coinsAwarded + xpOutcome.levelUpCoinsEarned,
        freePacks: Number(user.freePacks ?? 0) + xpOutcome.levelUpPacksEarned,
        wins: Number(user.wins ?? 0) + (isWin ? 1 : 0),
        losses: Number(user.losses ?? 0) + (!isWin && !isDraw ? 1 : 0),
        xp: xpOutcome.newTotalXp,
        level: xpOutcome.newLevel,
        lastBotBattleAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      });

      return { coinsAwarded, xpOutcome };
    });
  }
);
