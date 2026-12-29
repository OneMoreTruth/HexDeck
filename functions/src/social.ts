import * as crypto from "crypto";
import { FieldValue, Timestamp } from "firebase-admin/firestore";
import { onCall, HttpsError } from "firebase-functions/v2/https";
import { APP_CONFIG, CATALOG_BY_ID, XP_CONFIG, computeXpAward } from "./config";
import {
  ENFORCE_APP_CHECK,
  assertNotBanned,
  friendshipDocId,
  getDb,
  isValidDocId,
  requireAuthUid,
  utcDayKey,
} from "./db";

function shortId(prefix: string): string {
  return `${prefix}_${crypto.randomBytes(6).toString("hex")}`;
}

export const createTradeListing = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const offeredCardId = request.data?.offeredCardId;
    const wantedCardId =
      typeof request.data?.wantedCardId === "string" && request.data.wantedCardId.trim()
        ? request.data.wantedCardId.trim()
        : null;
    const wantedCoins =
      typeof request.data?.wantedCoins === "number" && Number.isInteger(request.data.wantedCoins)
        ? request.data.wantedCoins
        : null;
    const targetFriendCode =
      typeof request.data?.targetFriendCode === "string"
        ? request.data.targetFriendCode.trim().toUpperCase()
        : "";

    if (!isValidDocId(offeredCardId) || !CATALOG_BY_ID.has(offeredCardId)) {
      throw new HttpsError("invalid-argument", "Invalid offered card.");
    }
    if (!wantedCardId && (!wantedCoins || wantedCoins <= 0)) {
      throw new HttpsError("invalid-argument", "Specify a wanted card or positive coin price.");
    }
    if (wantedCardId && (!isValidDocId(wantedCardId) || !CATALOG_BY_ID.has(wantedCardId))) {
      throw new HttpsError("invalid-argument", "Invalid wanted card.");
    }
    if (wantedCoins !== null && (wantedCoins <= 0 || wantedCoins > 10_000_000)) {
      throw new HttpsError("invalid-argument", "Wanted coins out of range.");
    }
    if (!targetFriendCode || targetFriendCode.length < 4 || targetFriendCode.length > 30) {
      throw new HttpsError("invalid-argument", "Valid target friend code required.");
    }

    const db = getDb();
    const userRef = db.collection("users").doc(uid);
    const cardRef = userRef.collection("collection").doc(offeredCardId);
    const idxRef = db.collection("friend_code_index").doc(targetFriendCode);

    return await db.runTransaction(async (tx) => {
      await assertNotBanned(tx, db, "trade_bans", uid);
      const [userSnap, cardSnap, idxSnap] = await Promise.all([
        tx.get(userRef),
        tx.get(cardRef),
        tx.get(idxRef),
      ]);
      if (!userSnap.exists) throw new HttpsError("failed-precondition", "Profile missing.");
      const qty = Number(cardSnap.data()?.quantity ?? 0);
      if (qty <= 1) {
        throw new HttpsError("failed-precondition", "You can only trade duplicate cards (keep at least 1 copy).");
      }
      const targetFriendId = idxSnap.data()?.userId;
      if (typeof targetFriendId !== "string" || !targetFriendId) {
        throw new HttpsError("not-found", `No player found with code ${targetFriendCode}.`);
      }
      if (targetFriendId === uid) {
        throw new HttpsError("invalid-argument", "You cannot trade with yourself.");
      }

      const fId = friendshipDocId(uid, targetFriendId);
      const fSnap = await tx.get(db.collection("friendships").doc(fId));
      if (!fSnap.exists || fSnap.data()?.status !== "ACTIVE") {
        throw new HttpsError("permission-denied", "You can only trade with accepted friends.");
      }

      const user = userSnap.data() || {};
      const listingId = shortId("tr");
      const expiresAt = Timestamp.fromMillis(Date.now() + 7 * 24 * 60 * 60 * 1000);
      const xpOutcome = computeXpAward(
        Number(user.xp ?? 0),
        Number(user.level ?? 1),
        XP_CONFIG.XP_TRADE_LISTED,
        "Trade Listed"
      );

      // Atomically escrow seller's card & publish listing
      tx.update(cardRef, { quantity: qty - 1, updatedAt: FieldValue.serverTimestamp() });
      tx.update(userRef, {
        coins: Number(user.coins ?? 0) + xpOutcome.levelUpCoinsEarned,
        freePacks: Number(user.freePacks ?? 0) + xpOutcome.levelUpPacksEarned,
        xp: xpOutcome.newTotalXp,
        level: xpOutcome.newLevel,
        updatedAt: FieldValue.serverTimestamp(),
      });
      tx.set(db.collection("trade_listings").doc(listingId), {
        sellerId: uid,
        sellerName: String(user.displayName || "Player").slice(0, 60),
        sellerCode: String(user.friendCode || "").slice(0, 20),
        offeredCardId,
        ...(wantedCardId ? { wantedCardId } : {}),
        ...(wantedCoins ? { wantedCoins } : {}),
        targetFriendCode,
        targetFriendId,
        friendshipId: fId,
        expiresAt,
        status: "ACTIVE",
        escrowed: true,
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      });

      return { listingId, expiresAtMs: expiresAt.toMillis(), xpOutcome };
    });
  }
);

export const acceptTrade = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const buyerId = requireAuthUid(request);
    const listingId = request.data?.listingId;
    if (!isValidDocId(listingId)) {
      throw new HttpsError("invalid-argument", "Invalid listingId.");
    }

    const db = getDb();
    const listingRef = db.collection("trade_listings").doc(listingId);

    return await db.runTransaction(async (tx) => {
      await assertNotBanned(tx, db, "trade_bans", buyerId);
      const listingSnap = await tx.get(listingRef);
      if (!listingSnap.exists) throw new HttpsError("not-found", "Trade listing not found.");
      const listing = listingSnap.data() || {};
      if (listing.status !== "ACTIVE") {
        throw new HttpsError("failed-precondition", "Trade listing is no longer active.");
      }
      const sellerId = String(listing.sellerId || "");
      if (sellerId === buyerId || listing.targetFriendId !== buyerId) {
        throw new HttpsError("permission-denied", "You are not the intended recipient of this trade.");
      }
      const expiresAt = listing.expiresAt as Timestamp | null | undefined;
      if (expiresAt && expiresAt.toMillis() <= Date.now()) {
        throw new HttpsError("failed-precondition", "Trade listing has expired.");
      }

      const fId = String(listing.friendshipId || friendshipDocId(sellerId, buyerId));
      const fSnap = await tx.get(db.collection("friendships").doc(fId));
      if (!fSnap.exists || fSnap.data()?.status !== "ACTIVE") {
        throw new HttpsError("permission-denied", "Friendship is no longer active.");
      }

      const offeredCardId = String(listing.offeredCardId || "");
      const wantedCardId = typeof listing.wantedCardId === "string" ? listing.wantedCardId : null;
      const wantedCoins = typeof listing.wantedCoins === "number" ? listing.wantedCoins : null;

      const buyerRef = db.collection("users").doc(buyerId);
      const sellerRef = db.collection("users").doc(sellerId);
      const buyerOfferedRef = buyerRef.collection("collection").doc(offeredCardId);
      const buyerWantedRef = wantedCardId ? buyerRef.collection("collection").doc(wantedCardId) : null;
      const sellerWantedRef = wantedCardId ? sellerRef.collection("collection").doc(wantedCardId) : null;

      const [buyerSnap, sellerSnap, buyerOfferedSnap, buyerWantedSnap, sellerWantedSnap] =
        await Promise.all([
          tx.get(buyerRef),
          tx.get(sellerRef),
          tx.get(buyerOfferedRef),
          buyerWantedRef ? tx.get(buyerWantedRef) : Promise.resolve(null),
          sellerWantedRef ? tx.get(sellerWantedRef) : Promise.resolve(null),
        ]);

      if (!buyerSnap.exists || !sellerSnap.exists) {
        throw new HttpsError("failed-precondition", "Player profile missing.");
      }
      const buyer = buyerSnap.data() || {};
      const seller = sellerSnap.data() || {};

      // Validate buyer can pay BOTH coins and card if both are requested
      if (wantedCoins && wantedCoins > 0) {
        if (Number(buyer.coins ?? 0) < wantedCoins) {
          throw new HttpsError("failed-precondition", `Need ${wantedCoins} Coins to accept this trade.`);
        }
      }
      if (wantedCardId && buyerWantedSnap) {
        const buyerWantedQty = Number(buyerWantedSnap.data()?.quantity ?? 0);
        if (buyerWantedQty <= 1) {
          throw new HttpsError(
            "failed-precondition",
            "You need a duplicate copy of the requested card (keep at least 1 copy)."
          );
        }
      }

      const buyerXp = computeXpAward(
        Number(buyer.xp ?? 0),
        Number(buyer.level ?? 1),
        XP_CONFIG.XP_TRADE_COMPLETED,
        "Trade Completed"
      );
      const sellerXp = computeXpAward(
        Number(seller.xp ?? 0),
        Number(seller.level ?? 1),
        XP_CONFIG.XP_TRADE_COMPLETED,
        "Trade Completed"
      );

      // Atomic swap: debit buyer, credit seller, transfer escrowed card to buyer
      tx.update(buyerRef, {
        coins: Number(buyer.coins ?? 0) - (wantedCoins || 0) + buyerXp.levelUpCoinsEarned,
        freePacks: Number(buyer.freePacks ?? 0) + buyerXp.levelUpPacksEarned,
        tradesCompleted: Number(buyer.tradesCompleted ?? 0) + 1,
        xp: buyerXp.newTotalXp,
        level: buyerXp.newLevel,
        updatedAt: FieldValue.serverTimestamp(),
      });
      tx.update(sellerRef, {
        coins: Number(seller.coins ?? 0) + (wantedCoins || 0) + sellerXp.levelUpCoinsEarned,
        freePacks: Number(seller.freePacks ?? 0) + sellerXp.levelUpPacksEarned,
        tradesCompleted: Number(seller.tradesCompleted ?? 0) + 1,
        xp: sellerXp.newTotalXp,
        level: sellerXp.newLevel,
        updatedAt: FieldValue.serverTimestamp(),
      });

      if (wantedCardId && buyerWantedRef && buyerWantedSnap && sellerWantedRef && sellerWantedSnap) {
        const bQty = Number(buyerWantedSnap.data()?.quantity ?? 0);
        tx.update(buyerWantedRef, { quantity: bQty - 1, updatedAt: FieldValue.serverTimestamp() });
        const sQty = Number(sellerWantedSnap.data()?.quantity ?? 0);
        if (sellerWantedSnap.exists) {
          tx.update(sellerWantedRef, { quantity: sQty + 1, updatedAt: FieldValue.serverTimestamp() });
        } else {
          tx.set(sellerWantedRef, {
            cardId: wantedCardId,
            quantity: 1,
            updatedAt: FieldValue.serverTimestamp(),
          });
        }
      }

      const bOfferedQty = Number(buyerOfferedSnap.data()?.quantity ?? 0);
      if (buyerOfferedSnap.exists) {
        tx.update(buyerOfferedRef, {
          quantity: bOfferedQty + 1,
          updatedAt: FieldValue.serverTimestamp(),
        });
      } else {
        tx.set(buyerOfferedRef, {
          cardId: offeredCardId,
          quantity: 1,
          updatedAt: FieldValue.serverTimestamp(),
        });
      }

      tx.update(listingRef, {
        status: "COMPLETED",
        buyerId,
        escrowed: false,
        updatedAt: FieldValue.serverTimestamp(),
      });

      tx.set(db.collection("trade_history").doc(shortId("th")), {
        participantIds: [sellerId, buyerId],
        sellerId,
        buyerId,
        offeredCardId,
        wantedCardId,
        wantedCoins,
        outcome: "COMPLETED",
        createdAt: FieldValue.serverTimestamp(),
      });

      return { listingId, offeredCardId, xpOutcome: buyerXp };
    });
  }
);

export const cancelTradeListing = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const listingId = request.data?.listingId;
    if (!isValidDocId(listingId)) {
      throw new HttpsError("invalid-argument", "Invalid listingId.");
    }

    const db = getDb();
    const listingRef = db.collection("trade_listings").doc(listingId);

    return await db.runTransaction(async (tx) => {
      const snap = await tx.get(listingRef);
      if (!snap.exists) throw new HttpsError("not-found", "Listing not found.");
      const listing = snap.data() || {};
      if (listing.sellerId !== uid) {
        throw new HttpsError("permission-denied", "Only the seller can cancel this listing.");
      }
      if (listing.status !== "ACTIVE" && listing.status !== "DECLINED") {
        throw new HttpsError("failed-precondition", "Listing cannot be cancelled.");
      }

      const offeredCardId = String(listing.offeredCardId || "");
      const cardRef = db.collection("users").doc(uid).collection("collection").doc(offeredCardId);
      const cardSnap = await tx.get(cardRef);

      tx.update(listingRef, {
        status: "CANCELLED",
        escrowed: false,
        updatedAt: FieldValue.serverTimestamp(),
      });

      if (cardSnap.exists) {
        tx.update(cardRef, {
          quantity: Number(cardSnap.data()?.quantity ?? 0) + 1,
          updatedAt: FieldValue.serverTimestamp(),
        });
      } else {
        tx.set(cardRef, {
          cardId: offeredCardId,
          quantity: 1,
          updatedAt: FieldValue.serverTimestamp(),
        });
      }

      tx.set(db.collection("trade_history").doc(shortId("th")), {
        participantIds: [uid, String(listing.targetFriendId || "")].filter(Boolean),
        sellerId: uid,
        buyerId: null,
        offeredCardId,
        wantedCardId: listing.wantedCardId ?? null,
        wantedCoins: listing.wantedCoins ?? null,
        outcome: "CANCELLED",
        createdAt: FieldValue.serverTimestamp(),
      });

      return { listingId, status: "CANCELLED" };
    });
  }
);

export const declineTradeListing = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const listingId = request.data?.listingId;
    if (!isValidDocId(listingId)) {
      throw new HttpsError("invalid-argument", "Invalid listingId.");
    }

    const db = getDb();
    const listingRef = db.collection("trade_listings").doc(listingId);

    return await db.runTransaction(async (tx) => {
      const snap = await tx.get(listingRef);
      if (!snap.exists) throw new HttpsError("not-found", "Listing not found.");
      const listing = snap.data() || {};
      if (listing.targetFriendId !== uid) {
        throw new HttpsError("permission-denied", "Only the recipient can decline this trade.");
      }
      if (listing.status !== "ACTIVE") {
        throw new HttpsError("failed-precondition", "Listing is no longer active.");
      }

      // Refund escrowed card immediately to seller on decline
      const sellerId = String(listing.sellerId || "");
      const offeredCardId = String(listing.offeredCardId || "");
      const sellerCardRef = db.collection("users").doc(sellerId).collection("collection").doc(offeredCardId);
      const sellerCardSnap = await tx.get(sellerCardRef);

      tx.update(listingRef, {
        status: "DECLINED",
        escrowed: false,
        updatedAt: FieldValue.serverTimestamp(),
      });
      if (sellerCardSnap.exists) {
        tx.update(sellerCardRef, {
          quantity: Number(sellerCardSnap.data()?.quantity ?? 0) + 1,
          updatedAt: FieldValue.serverTimestamp(),
        });
      } else {
        tx.set(sellerCardRef, {
          cardId: offeredCardId,
          quantity: 1,
          updatedAt: FieldValue.serverTimestamp(),
        });
      }

      return { listingId, status: "DECLINED" };
    });
  }
);

export const sendCardGift = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const senderId = requireAuthUid(request);
    const friendId = request.data?.friendId;
    const cardId = request.data?.cardId;
    const message =
      typeof request.data?.message === "string" ? request.data.message.trim().slice(0, 120) : null;

    if (!isValidDocId(friendId) || friendId === senderId) {
      throw new HttpsError("invalid-argument", "Invalid friendId.");
    }
    if (!isValidDocId(cardId) || !CATALOG_BY_ID.has(cardId)) {
      throw new HttpsError("invalid-argument", "Invalid cardId.");
    }

    const db = getDb();
    const todayKey = utcDayKey();
    const senderRef = db.collection("users").doc(senderId);
    const recipientRef = db.collection("users").doc(friendId);
    const cardRef = senderRef.collection("collection").doc(cardId);
    const fId = friendshipDocId(senderId, friendId);
    const fRef = db.collection("friendships").doc(fId);

    return await db.runTransaction(async (tx) => {
      await assertNotBanned(tx, db, "trade_bans", senderId);
      const [senderSnap, recipientSnap, cardSnap, fSnap] = await Promise.all([
        tx.get(senderRef),
        tx.get(recipientRef),
        tx.get(cardRef),
        tx.get(fRef),
      ]);
      if (!senderSnap.exists || !recipientSnap.exists) {
        throw new HttpsError("failed-precondition", "Player profile missing.");
      }
      if (!fSnap.exists || fSnap.data()?.status !== "ACTIVE") {
        throw new HttpsError("permission-denied", "You can only gift accepted friends.");
      }

      const qty = Number(cardSnap.data()?.quantity ?? 0);
      if (qty <= 1) {
        throw new HttpsError("failed-precondition", "You can only gift duplicate cards.");
      }

      const sender = senderSnap.data() || {};
      const recipient = recipientSnap.data() || {};
      const sameDay = sender.giftDayKey === todayKey;
      const cardsToday = sameDay ? Number(sender.dailyCardsGifted ?? 0) : 0;
      const coinsToday = sameDay ? Number(sender.dailyCoinsGifted ?? 0) : 0;
      if (cardsToday >= APP_CONFIG.MAX_DAILY_GIFT_CARDS) {
        throw new HttpsError(
          "resource-exhausted",
          `Daily card gift limit reached (${APP_CONFIG.MAX_DAILY_GIFT_CARDS}/day).`
        );
      }

      const xpOutcome = computeXpAward(
        Number(sender.xp ?? 0),
        Number(sender.level ?? 1),
        XP_CONFIG.XP_GIFT_SENT,
        "Card Gift Sent"
      );
      const giftId = shortId("fg");

      tx.update(cardRef, { quantity: qty - 1, updatedAt: FieldValue.serverTimestamp() });
      tx.update(senderRef, {
        giftDayKey: todayKey,
        dailyCardsGifted: cardsToday + 1,
        dailyCoinsGifted: coinsToday,
        coins: Number(sender.coins ?? 0) + xpOutcome.levelUpCoinsEarned,
        freePacks: Number(sender.freePacks ?? 0) + xpOutcome.levelUpPacksEarned,
        xp: xpOutcome.newTotalXp,
        level: xpOutcome.newLevel,
        updatedAt: FieldValue.serverTimestamp(),
      });
      tx.set(db.collection("friend_gifts").doc(giftId), {
        senderId,
        senderName: String(sender.displayName || "Player").slice(0, 60),
        senderCode: String(sender.friendCode || "").slice(0, 20),
        recipientId: friendId,
        recipientName: String(recipient.displayName || "Player").slice(0, 60),
        recipientCode: String(recipient.friendCode || "").slice(0, 20),
        friendshipId: fId,
        giftType: "CARD",
        cardId,
        ...(message ? { message } : {}),
        status: "PENDING",
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      });

      return { giftId, xpOutcome };
    });
  }
);

export const sendCoinGift = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const senderId = requireAuthUid(request);
    const friendId = request.data?.friendId;
    const coins = request.data?.coins;
    const message =
      typeof request.data?.message === "string" ? request.data.message.trim().slice(0, 120) : null;

    if (!isValidDocId(friendId) || friendId === senderId) {
      throw new HttpsError("invalid-argument", "Invalid friendId.");
    }
    if (typeof coins !== "number" || !Number.isInteger(coins) || coins < 1 || coins > APP_CONFIG.MAX_DAILY_GIFT_COINS) {
      throw new HttpsError("invalid-argument", `Coin gift must be between 1 and ${APP_CONFIG.MAX_DAILY_GIFT_COINS}.`);
    }

    const db = getDb();
    const todayKey = utcDayKey();
    const senderRef = db.collection("users").doc(senderId);
    const recipientRef = db.collection("users").doc(friendId);
    const fId = friendshipDocId(senderId, friendId);
    const fRef = db.collection("friendships").doc(fId);

    return await db.runTransaction(async (tx) => {
      await assertNotBanned(tx, db, "trade_bans", senderId);
      const [senderSnap, recipientSnap, fSnap] = await Promise.all([
        tx.get(senderRef),
        tx.get(recipientRef),
        tx.get(fRef),
      ]);
      if (!senderSnap.exists || !recipientSnap.exists) {
        throw new HttpsError("failed-precondition", "Player profile missing.");
      }
      if (!fSnap.exists || fSnap.data()?.status !== "ACTIVE") {
        throw new HttpsError("permission-denied", "You can only gift accepted friends.");
      }

      const sender = senderSnap.data() || {};
      const recipient = recipientSnap.data() || {};
      if (Number(sender.coins ?? 0) < coins) {
        throw new HttpsError("failed-precondition", "Insufficient Coins.");
      }

      const sameDay = sender.giftDayKey === todayKey;
      const cardsToday = sameDay ? Number(sender.dailyCardsGifted ?? 0) : 0;
      const coinsToday = sameDay ? Number(sender.dailyCoinsGifted ?? 0) : 0;
      if (coinsToday + coins > APP_CONFIG.MAX_DAILY_GIFT_COINS) {
        throw new HttpsError(
          "resource-exhausted",
          `Daily coin gift limit exceeded (${APP_CONFIG.MAX_DAILY_GIFT_COINS}/day).`
        );
      }

      const xpOutcome = computeXpAward(
        Number(sender.xp ?? 0),
        Number(sender.level ?? 1),
        XP_CONFIG.XP_GIFT_SENT,
        "Coin Gift Sent"
      );
      const giftId = shortId("fg");

      tx.update(senderRef, {
        coins: Number(sender.coins ?? 0) - coins + xpOutcome.levelUpCoinsEarned,
        freePacks: Number(sender.freePacks ?? 0) + xpOutcome.levelUpPacksEarned,
        giftDayKey: todayKey,
        dailyCardsGifted: cardsToday,
        dailyCoinsGifted: coinsToday + coins,
        xp: xpOutcome.newTotalXp,
        level: xpOutcome.newLevel,
        updatedAt: FieldValue.serverTimestamp(),
      });
      tx.set(db.collection("friend_gifts").doc(giftId), {
        senderId,
        senderName: String(sender.displayName || "Player").slice(0, 60),
        senderCode: String(sender.friendCode || "").slice(0, 20),
        recipientId: friendId,
        recipientName: String(recipient.displayName || "Player").slice(0, 60),
        recipientCode: String(recipient.friendCode || "").slice(0, 20),
        friendshipId: fId,
        giftType: "COINS",
        coins,
        ...(message ? { message } : {}),
        status: "PENDING",
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      });

      return { giftId, xpOutcome };
    });
  }
);

export const claimFriendGift = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const giftId = request.data?.giftId;
    if (!isValidDocId(giftId)) {
      throw new HttpsError("invalid-argument", "Invalid giftId.");
    }

    const db = getDb();
    const giftRef = db.collection("friend_gifts").doc(giftId);

    return await db.runTransaction(async (tx) => {
      const giftSnap = await tx.get(giftRef);
      if (!giftSnap.exists) throw new HttpsError("not-found", "Gift not found.");
      const gift = giftSnap.data() || {};
      if (gift.recipientId !== uid) {
        throw new HttpsError("permission-denied", "Only the recipient can claim this gift.");
      }
      if (gift.status !== "PENDING") {
        throw new HttpsError("failed-precondition", "Gift has already been claimed or cancelled.");
      }

      const userRef = db.collection("users").doc(uid);
      const userSnap = await tx.get(userRef);
      if (!userSnap.exists) throw new HttpsError("failed-precondition", "Profile missing.");
      const user = userSnap.data() || {};

      let discoveredNewCard = false;
      let xpOutcome = null;

      if (gift.giftType === "CARD" && typeof gift.cardId === "string") {
        const cardRef = userRef.collection("collection").doc(gift.cardId);
        const cardSnap = await tx.get(cardRef);
        const prevQty = Number(cardSnap.data()?.quantity ?? 0);
        discoveredNewCard = prevQty === 0;
        if (cardSnap.exists) {
          tx.update(cardRef, { quantity: prevQty + 1, updatedAt: FieldValue.serverTimestamp() });
        } else {
          tx.set(cardRef, {
            cardId: gift.cardId,
            quantity: 1,
            updatedAt: FieldValue.serverTimestamp(),
          });
        }
        if (discoveredNewCard) {
          xpOutcome = computeXpAward(
            Number(user.xp ?? 0),
            Number(user.level ?? 1),
            XP_CONFIG.XP_NEW_CARD_DISCOVERED,
            "New Card Discovered"
          );
          tx.update(userRef, {
            coins: Number(user.coins ?? 0) + xpOutcome.levelUpCoinsEarned,
            freePacks: Number(user.freePacks ?? 0) + xpOutcome.levelUpPacksEarned,
            xp: xpOutcome.newTotalXp,
            level: xpOutcome.newLevel,
            updatedAt: FieldValue.serverTimestamp(),
          });
        }
      } else if (gift.giftType === "COINS" && typeof gift.coins === "number") {
        tx.update(userRef, {
          coins: Number(user.coins ?? 0) + gift.coins,
          updatedAt: FieldValue.serverTimestamp(),
        });
      }

      tx.update(giftRef, { status: "CLAIMED", updatedAt: FieldValue.serverTimestamp() });
      return { giftId, discoveredNewCard, xpOutcome };
    });
  }
);

export const cancelFriendGift = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const giftId = request.data?.giftId;
    if (!isValidDocId(giftId)) {
      throw new HttpsError("invalid-argument", "Invalid giftId.");
    }

    const db = getDb();
    const giftRef = db.collection("friend_gifts").doc(giftId);

    return await db.runTransaction(async (tx) => {
      const giftSnap = await tx.get(giftRef);
      if (!giftSnap.exists) throw new HttpsError("not-found", "Gift not found.");
      const gift = giftSnap.data() || {};
      if (gift.senderId !== uid) {
        throw new HttpsError("permission-denied", "Only the sender can cancel this gift.");
      }
      if (gift.status !== "PENDING") {
        throw new HttpsError("failed-precondition", "Gift cannot be cancelled.");
      }

      const senderRef = db.collection("users").doc(uid);
      if (gift.giftType === "CARD" && typeof gift.cardId === "string") {
        const cardRef = senderRef.collection("collection").doc(gift.cardId);
        const cardSnap = await tx.get(cardRef);
        if (cardSnap.exists) {
          tx.update(cardRef, {
            quantity: Number(cardSnap.data()?.quantity ?? 0) + 1,
            updatedAt: FieldValue.serverTimestamp(),
          });
        } else {
          tx.set(cardRef, {
            cardId: gift.cardId,
            quantity: 1,
            updatedAt: FieldValue.serverTimestamp(),
          });
        }
      } else if (gift.giftType === "COINS" && typeof gift.coins === "number") {
        const senderSnap = await tx.get(senderRef);
        tx.update(senderRef, {
          coins: Number(senderSnap.data()?.coins ?? 0) + gift.coins,
          updatedAt: FieldValue.serverTimestamp(),
        });
      }

      tx.update(giftRef, { status: "CANCELLED", updatedAt: FieldValue.serverTimestamp() });
      return { giftId, status: "CANCELLED" };
    });
  }
);

export const respondToFriendRequest = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const requestId = request.data?.requestId;
    const accept = request.data?.accept === true;
    if (!isValidDocId(requestId)) {
      throw new HttpsError("invalid-argument", "Invalid requestId.");
    }

    const db = getDb();
    const reqRef = db.collection("friend_requests").doc(requestId);

    return await db.runTransaction(async (tx) => {
      const reqSnap = await tx.get(reqRef);
      if (!reqSnap.exists) throw new HttpsError("not-found", "Friend request not found.");
      const req = reqSnap.data() || {};
      if (req.recipientId !== uid) {
        throw new HttpsError("permission-denied", "Only the recipient can respond.");
      }
      if (req.status !== "PENDING") {
        throw new HttpsError("failed-precondition", "Request already handled.");
      }

      tx.update(reqRef, {
        status: accept ? "ACCEPTED" : "DECLINED",
        updatedAt: FieldValue.serverTimestamp(),
      });

      if (accept) {
        const senderId = String(req.senderId || "");
        const fId = friendshipDocId(senderId, uid);
        const fRef = db.collection("friendships").doc(fId);
        const fSnap = await tx.get(fRef);
        const memberIds = [senderId, uid].sort();
        const memberNames = {
          [senderId]: String(req.senderName || "Player").slice(0, 60),
          [uid]: String(req.recipientName || "Player").slice(0, 60),
        };
        const memberCodes = {
          [senderId]: String(req.senderCode || "").slice(0, 20),
          [uid]: String(req.recipientCode || "").slice(0, 20),
        };

        if (!fSnap.exists) {
          tx.set(fRef, {
            memberIds,
            memberNames,
            memberCodes,
            status: "ACTIVE",
            blockedBy: null,
            createdAt: FieldValue.serverTimestamp(),
            updatedAt: FieldValue.serverTimestamp(),
          });
        } else {
          // Do not allow unblocking if blocked by the other party
          const existing = fSnap.data() || {};
          if (existing.status === "BLOCKED" && existing.blockedBy && existing.blockedBy !== uid) {
            throw new HttpsError("permission-denied", "Cannot re-activate a blocked friendship.");
          }
          tx.update(fRef, {
            memberNames,
            memberCodes,
            status: "ACTIVE",
            blockedBy: null,
            updatedAt: FieldValue.serverTimestamp(),
          });
        }
      }

      return { requestId, status: accept ? "ACCEPTED" : "DECLINED" };
    });
  }
);

export const blockFriend = onCall(
  { enforceAppCheck: ENFORCE_APP_CHECK },
  async (request) => {
    const uid = requireAuthUid(request);
    const friendId = request.data?.friendId;
    if (!isValidDocId(friendId) || friendId === uid) {
      throw new HttpsError("invalid-argument", "Invalid friendId.");
    }

    const db = getDb();
    const fRef = db.collection("friendships").doc(friendshipDocId(uid, friendId));

    return await db.runTransaction(async (tx) => {
      const fSnap = await tx.get(fRef);
      if (!fSnap.exists) throw new HttpsError("not-found", "Friendship not found.");
      const members: string[] = Array.isArray(fSnap.data()?.memberIds) ? fSnap.data()?.memberIds : [];
      if (!members.includes(uid)) {
        throw new HttpsError("permission-denied", "Not a member of this friendship.");
      }
      tx.update(fRef, {
        status: "BLOCKED",
        blockedBy: uid,
        updatedAt: FieldValue.serverTimestamp(),
      });
      return { blocked: true };
    });
  }
);
