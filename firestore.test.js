const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function makeProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "TestPlayer",
    friendCode: "CRYPT-TEST",
    coins: 500,
    shards: 0,
    wins: 0,
    losses: 0,
    packsOpened: 0,
    freePacks: 5,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users are blocked from all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(makeProfile(ALICE_UID, past)));
  await assertFails(db.collection("users").doc(ALICE_UID).collection("collection").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("wishlist").get());
  await assertFails(db.collection("friend_binders").doc(ALICE_UID).get());
  await assertFails(db.collection("friend_binders").get());
  await assertFails(db.collection("cards").get());
  await assertFails(db.collection("trade_listings").where("status", "==", "ACTIVE").get());
});

test("User profile: owner create, partial update, immutability, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create succeeds with exact Kotlin payload
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeProfile(ALICE_UID, created)));

  // Future timestamp rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(makeProfile(BOB_UID, new Date(Date.now() + 60000)))
  );

  // Ghost field rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...makeProfile(BOB_UID, created),
      isAdmin: true,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 400,
      packsOpened: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Spending a free pack succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      freePacks: 4,
      packsOpened: 2,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Increasing free packs is denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      freePacks: 99,
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or mutate Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 99999 }));
});

test("Timed 4-hour free pack: first claim allowed, early re-claim blocked, post-cooldown allowed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const aliceRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(aliceRef.set(makeProfile(ALICE_UID, created)));

  // Future timestamp rejected
  await assertFails(
    aliceRef.update({
      lastTimedPackClaimAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // First timed free pack claim succeeds
  await assertSucceeds(
    aliceRef.update({
      lastTimedPackClaimAt: new Date(Date.now() - 2000),
      packsOpened: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Re-claiming immediately before 4 hours elapses is denied
  await assertFails(
    aliceRef.update({
      lastTimedPackClaimAt: new Date(Date.now() - 500),
      packsOpened: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // After 4+ hours elapse, claiming again succeeds
  const overFourHoursAgo = new Date(Date.now() - (4 * 60 * 60 * 1000 + 60 * 1000));
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).update({
      lastTimedPackClaimAt: overFourHoursAgo,
    });
  });

  await assertSucceeds(
    aliceRef.update({
      lastTimedPackClaimAt: new Date(Date.now() - 500),
      packsOpened: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User collection: empty list allowed for owner; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  // Empty subcollection list succeeds for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("collection").get());

  // Add card
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("collection").doc("card_1").set({
      cardId: "card_1",
      quantity: 2,
      updatedAt: past,
    })
  );

  // Update quantity
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("collection").doc("card_1").update({
      quantity: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("collection").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("collection").doc("card_1").get()
  );
});

test("Cards catalog: authenticated read-only; client writes blocked", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("cards").doc("count-dracula").set({
      slug: "count-dracula",
      name: "Count Dracula",
      rarity: "legendary",
      category: "public_domain",
      imageUrl: "/cards/count-dracula.png",
      lore: "Lord of Castle Dracula who commands the wolves and the night.",
      stats: { power: 88, health: 92, fear: 95, speed: 84, occult: 96 },
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("cards").get());
  await assertSucceeds(aliceDb.collection("cards").doc("count-dracula").get());
  await assertFails(
    aliceDb.collection("cards").doc("hacked_card").set({
      slug: "hacked_card",
      name: "Hacked",
      rarity: "legendary",
      category: "original",
      imageUrl: "/cards/hacked.png",
      lore: "Unauthorized write",
      stats: { power: 100, health: 100, fear: 100, speed: 100, occult: 100 },
    })
  );
});

test("Friends system: unique friend codes, requests, friendships, milestone lock, and friend-only trades", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_uid_003").firestore();
  const created = new Date(Date.now() - 5000);
  const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeProfile(ALICE_UID, created)));
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      ...makeProfile(BOB_UID, created),
      friendCode: "CRYPT-BOB0",
    })
  );

  // Friend code index: owner create ok, another user cannot hijack
  await assertSucceeds(
    aliceDb.collection("friend_code_index").doc("CRYPT-TEST").set({
      userId: ALICE_UID,
      friendCode: "CRYPT-TEST",
      displayName: "Alice",
      updatedAt: created,
    })
  );
  await assertFails(
    bobDb.collection("friend_code_index").doc("CRYPT-TEST").set({
      userId: BOB_UID,
      friendCode: "CRYPT-TEST",
      displayName: "Bob",
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("friend_code_index").doc("CRYPT-BOB0").set({
      userId: BOB_UID,
      friendCode: "CRYPT-BOB0",
      displayName: "Bob",
      updatedAt: created,
    })
  );

  // One-time friend milestone reward claim
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 1500,
      friendMilestoneClaimed: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Once claimed, friendMilestoneClaimed cannot be reset back to false
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      friendMilestoneClaimed: false,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Friend request & accept -> active friendship
  await assertSucceeds(
    aliceDb.collection("friend_requests").doc("fr_alice_bob").set({
      participantIds: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderName: "Alice",
      senderCode: "CRYPT-TEST",
      recipientId: BOB_UID,
      recipientName: "Bob",
      recipientCode: "CRYPT-BOB0",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("friend_requests").doc("fr_alice_bob").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const friendshipId = [ALICE_UID, BOB_UID].sort().join("_");
  await assertSucceeds(
    bobDb.collection("friendships").doc(friendshipId).set({
      memberIds: [ALICE_UID, BOB_UID].sort(),
      memberNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      memberCodes: { [ALICE_UID]: "CRYPT-TEST", [BOB_UID]: "CRYPT-BOB0" },
      status: "ACTIVE",
      blockedBy: null,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Non-existent friendship/trade existence checks must NOT throw PERMISSION_DENIED
  await assertSucceeds(
    aliceDb.collection("friendships").doc("alice_uid_001_nonexistent").get()
  );
  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("tr_does_not_exist").get()
  );

  // Declining a friend request and re-sending it later succeeds
  await assertSucceeds(
    aliceDb.collection("friend_requests").doc("fr_alice_charlie").set({
      participantIds: [ALICE_UID, "charlie_uid_003"],
      senderId: ALICE_UID,
      senderName: "Alice",
      senderCode: "CRYPT-TEST",
      recipientId: "charlie_uid_003",
      recipientName: "Charlie",
      recipientCode: "CRYPT-CHAR",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    charlieDb.collection("friend_requests").doc("fr_alice_charlie").update({
      status: "DECLINED",
      updatedAt: new Date(Date.now() - 800),
    })
  );
  await assertSucceeds(
    aliceDb.collection("friend_requests").doc("fr_alice_charlie").set({
      participantIds: [ALICE_UID, "charlie_uid_003"],
      senderId: ALICE_UID,
      senderName: "Alice",
      senderCode: "CRYPT-TEST",
      recipientId: "charlie_uid_003",
      recipientName: "Charlie",
      recipientCode: "CRYPT-CHAR",
      status: "PENDING",
      createdAt: created,
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Trade requires active friendship
  await assertFails(
    aliceDb.collection("trade_listings").doc("tr_nonfriend").set({
      sellerId: ALICE_UID,
      sellerName: "Alice",
      sellerCode: "CRYPT-TEST",
      offeredCardId: "card_1",
      wantedCoins: 100,
      targetFriendCode: "CRYPT-CHAR",
      targetFriendId: "charlie_uid_003",
      friendshipId: "missing_fs",
      expiresAt,
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("tr_01").set({
      sellerId: ALICE_UID,
      sellerName: "Alice",
      sellerCode: "CRYPT-TEST",
      offeredCardId: "card_1",
      wantedCoins: 100,
      targetFriendCode: "CRYPT-BOB0",
      targetFriendId: BOB_UID,
      friendshipId,
      expiresAt,
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Pure card request ("request_only") also succeeds
  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("tr_req_01").set({
      sellerId: ALICE_UID,
      sellerName: "Alice",
      sellerCode: "CRYPT-TEST",
      offeredCardId: "request_only",
      wantedCardId: "count-dracula",
      targetFriendCode: "CRYPT-BOB0",
      targetFriendId: BOB_UID,
      friendshipId,
      expiresAt,
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Recipient can query incoming active trades; stranger cannot
  await assertSucceeds(
    bobDb.collection("trade_listings").where("status", "==", "ACTIVE").where("targetFriendId", "==", BOB_UID).get()
  );
  await assertFails(
    charlieDb.collection("trade_listings").where("status", "==", "ACTIVE").get()
  );

  // Even if Bob's friendCode changed later, Bob (authenticated by targetFriendId) can still accept
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      friendCode: "CRYPT-BOB9",
      updatedAt: new Date(Date.now() - 450),
    })
  );
  await assertSucceeds(
    bobDb.collection("trade_listings").doc("tr_01").update({
      status: "COMPLETED",
      buyerId: BOB_UID,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Stranger Charlie cannot accept a trade addressed to Bob
  await assertFails(
    charlieDb.collection("trade_listings").doc("tr_req_01").update({
      status: "COMPLETED",
      buyerId: "charlie_uid_003",
      updatedAt: new Date(Date.now() - 350),
    })
  );

  // Terminal state locked
  await assertFails(
    aliceDb.collection("trade_listings").doc("tr_01").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Account progression: monotonic XP/level, bounded level-up Crypt Pack grant, and locked challenge claims", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const aliceRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    aliceRef.set({
      ...makeProfile(ALICE_UID, created),
      xp: 0,
      level: 1,
      tradesCompleted: 0,
      cardsBurned: 0,
      claimedChallengeIds: [],
    })
  );

  // Earning XP + leveling up to Level 2 grants +1 Crypt Pack and +100 Coins
  await assertSucceeds(
    aliceRef.update({
      xp: 180,
      level: 2,
      coins: 600,
      freePacks: 6,
      claimedChallengeIds: ["pack_opener_1"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Inflating freePacks WITHOUT leveling up is strictly denied
  await assertFails(
    aliceRef.update({
      freePacks: 7,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Inflating freePacks by more than 2 per level gained is strictly denied
  await assertFails(
    aliceRef.update({
      xp: 450,
      level: 3,
      freePacks: 10,
      updatedAt: new Date(Date.now() - 700),
    })
  );

  // Decreasing XP or un-claiming challenges is strictly denied
  await assertFails(
    aliceRef.update({
      xp: 100,
      updatedAt: new Date(Date.now() - 600),
    })
  );
  await assertFails(
    aliceRef.update({
      claimedChallengeIds: [],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Legitimate next level-up + additional challenge claim succeeds
  await assertSucceeds(
    aliceRef.update({
      xp: 410,
      level: 3,
      coins: 725,
      freePacks: 7,
      tradesCompleted: 1,
      cardsBurned: 2,
      claimedChallengeIds: ["pack_opener_1", "trader_1"],
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Battle matches: 6-card 5-round create, join, alternating turn enforcement, and terminal lock", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const hostDeck = [
    "count-dracula",
    "cthulhu",
    "krampus",
    "nosferatu",
    "the-camp-stalker",
    "the-static-girl",
  ];
  const guestDeck = [
    "the-midnight-caller",
    "the-attic-toy",
    "the-plague-doctor",
    "the-bog-stalker",
    "count-dracula",
    "krampus",
  ];

  const matchPayload = {
    mode: "PUBLIC",
    roomCode: "PUB-1234",
    status: "WAITING",
    hostId: ALICE_UID,
    hostName: "Alice",
    hostCode: "CRYPT-ALIC",
    hostDeck,
    categories: ["POWER", "HEALTH", "FEAR", "SPEED", "OCCULT"],
    hostMoves: [],
    guestMoves: [],
    createdAt: created,
    updatedAt: created,
  };

  // Unauthenticated blocked
  await assertFails(unauthDb.collection("battle_matches").where("status", "==", "WAITING").get());
  await assertFails(unauthDb.collection("battle_matches").doc("bm_01").set(matchPayload));

  // Host creates public waiting match (6-card deck, 5 categories)
  await assertSucceeds(aliceDb.collection("battle_matches").doc("bm_01").set(matchPayload));

  // Filtered lobby query succeeds; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("battle_matches").where("status", "==", "WAITING").get()
  );
  await assertFails(bobDb.collection("battle_matches").get());

  // Host cannot join their own match
  await assertFails(
    aliceDb.collection("battle_matches").doc("bm_01").update({
      status: "IN_PROGRESS",
      guestId: ALICE_UID,
      guestName: "Alice",
      guestCode: "CRYPT-ALIC",
      guestDeck,
      updatedAt: new Date(Date.now() - 8000),
    })
  );

  // Guest joins -> IN_PROGRESS
  await assertSucceeds(
    bobDb.collection("battle_matches").doc("bm_01").update({
      status: "IN_PROGRESS",
      guestId: BOB_UID,
      guestName: "Bob",
      guestCode: "CRYPT-BOB0",
      guestDeck,
      updatedAt: new Date(Date.now() - 7500),
    })
  );

  // Round 1: Host leads first -> Guest acting out of turn fails
  await assertFails(
    bobDb.collection("battle_matches").doc("bm_01").update({
      guestMoves: [guestDeck[0]],
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 7000),
    })
  );

  // Round 1: Host leads, then Guest counters
  await assertSucceeds(
    aliceDb.collection("battle_matches").doc("bm_01").update({
      hostMoves: [hostDeck[0]],
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 6500),
    })
  );
  await assertSucceeds(
    bobDb.collection("battle_matches").doc("bm_01").update({
      guestMoves: [guestDeck[0]],
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 6000),
    })
  );

  // Round 2: Roles swap! Guest leads first -> Host acting out of turn fails
  await assertFails(
    aliceDb.collection("battle_matches").doc("bm_01").update({
      hostMoves: [hostDeck[0], hostDeck[1]],
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 5500),
    })
  );

  // Round 2: Guest leads, then Host counters
  await assertSucceeds(
    bobDb.collection("battle_matches").doc("bm_01").update({
      guestMoves: [guestDeck[0], guestDeck[1]],
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 5000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("battle_matches").doc("bm_01").update({
      hostMoves: [hostDeck[0], hostDeck[1]],
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 4500),
    })
  );

  // Round 3: Host leads, Guest counters
  await assertSucceeds(
    aliceDb.collection("battle_matches").doc("bm_01").update({
      hostMoves: hostDeck.slice(0, 3),
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 4000),
    })
  );
  await assertSucceeds(
    bobDb.collection("battle_matches").doc("bm_01").update({
      guestMoves: guestDeck.slice(0, 3),
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 3500),
    })
  );

  // Round 4: Guest leads, Host counters
  await assertSucceeds(
    bobDb.collection("battle_matches").doc("bm_01").update({
      guestMoves: guestDeck.slice(0, 4),
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 3000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("battle_matches").doc("bm_01").update({
      hostMoves: hostDeck.slice(0, 4),
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 2500),
    })
  );

  // Round 5: Host leads, Guest counters -> RESOLVED
  await assertSucceeds(
    aliceDb.collection("battle_matches").doc("bm_01").update({
      hostMoves: hostDeck.slice(0, 5),
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 2000),
    })
  );
  await assertSucceeds(
    bobDb.collection("battle_matches").doc("bm_01").update({
      guestMoves: guestDeck.slice(0, 5),
      status: "RESOLVED",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Terminal state locked: cannot cancel after resolved
  await assertFails(
    aliceDb.collection("battle_matches").doc("bm_01").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Host can create and cancel a private friend duel
  const friendMatch = {
    ...matchPayload,
    mode: "FRIEND",
    roomCode: "HEX999",
  };
  await assertSucceeds(aliceDb.collection("battle_matches").doc("bm_02").set(friendMatch));
  await assertSucceeds(
    aliceDb.collection("battle_matches").doc("bm_02").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Friend binders & wishlist: active friends can read /friend_binders/{uid} via get; list, strangers, blocked users, and writes denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_uid_003").firestore();
  const past = new Date(Date.now() - 10000);

  // Alice creates her profile, owns Dracula (x2), and wishlists Art the Clown
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeProfile(ALICE_UID, past)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("collection").doc("count-dracula").set({
      cardId: "count-dracula",
      quantity: 2,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("art-the-clown").set({
      cardId: "art-the-clown",
      addedAt: past,
    })
  );

  // Ghost field or mismatched cardId in wishlist rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("nosferatu").set({
      cardId: "wrong-id",
      addedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("nosferatu").set({
      cardId: "nosferatu",
      addedAt: past,
      extra: true,
    })
  );

  // Ghost field or mismatched userId in friend_binders rejected
  await assertFails(
    aliceDb.collection("friend_binders").doc(ALICE_UID).set({
      userId: BOB_UID,
      cards: { "count-dracula": 2 },
      wishlist: ["art-the-clown"],
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("friend_binders").doc(ALICE_UID).set({
      userId: ALICE_UID,
      cards: { "count-dracula": 2 },
      wishlist: ["art-the-clown"],
      updatedAt: past,
      extra: true,
    })
  );

  // Before becoming friends, Bob is denied reading Alice's binder, collection, and wishlist
  await assertFails(bobDb.collection("friend_binders").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("collection").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("wishlist").get());

  // Establish ACTIVE friendship between Alice and Bob
  const fId = [ALICE_UID, BOB_UID].sort().join("_");
  await assertSucceeds(
    aliceDb.collection("friendships").doc(fId).set({
      memberIds: [ALICE_UID, BOB_UID],
      memberNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      memberCodes: { [ALICE_UID]: "CRYPT-ALIC", [BOB_UID]: "CRYPT-BOBB" },
      status: "ACTIVE",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Even before Alice syncs her friend_binders doc, active friend Bob's get() succeeds cleanly (returns non-existent doc)
  await assertSucceeds(bobDb.collection("friend_binders").doc(ALICE_UID).get());

  // Owner Alice syncs her single-document friend_binders snapshot
  await assertSucceeds(
    aliceDb.collection("friend_binders").doc(ALICE_UID).set({
      userId: ALICE_UID,
      cards: { "count-dracula": 2 },
      wishlist: ["art-the-clown"],
      updatedAt: past,
    })
  );

  // Active friend Bob can get Alice's friend_binders doc
  await assertSucceeds(bobDb.collection("friend_binders").doc(ALICE_UID).get());

  // Listing /friend_binders is denied for everyone (even owners and friends)
  await assertFails(aliceDb.collection("friend_binders").get());
  await assertFails(bobDb.collection("friend_binders").get());

  // Private user profile and raw subcollections remain strictly owner-only even for friends
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("collection").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("wishlist").get());

  // Active friend Bob is strictly denied writing or deleting Alice's binder or wishlist
  await assertFails(
    bobDb.collection("friend_binders").doc(ALICE_UID).update({
      cards: { "count-dracula": 1 },
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("art-the-clown").delete()
  );

  // Non-friend Charlie is strictly denied reading Alice's friend_binders doc
  await assertFails(charlieDb.collection("friend_binders").doc(ALICE_UID).get());

  // Reversed legacy friendship ID (charlie_alice vs alice_charlie) also works when status is ACTIVE
  const reversedId = `${"charlie_uid_003"}_${ALICE_UID}`;
  await assertSucceeds(
    aliceDb.collection("friendships").doc(reversedId).set({
      memberIds: [ALICE_UID, "charlie_uid_003"],
      memberNames: { [ALICE_UID]: "Alice", charlie_uid_003: "Charlie" },
      memberCodes: { [ALICE_UID]: "CRYPT-ALIC", charlie_uid_003: "CRYPT-CHAR" },
      status: "ACTIVE",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(charlieDb.collection("friend_binders").doc(ALICE_UID).get());

  // Owner Alice can delete her own wishlist entry and update her binder
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("art-the-clown").delete()
  );
  await assertSucceeds(
    aliceDb.collection("friend_binders").doc(ALICE_UID).set({
      userId: ALICE_UID,
      cards: { "count-dracula": 2 },
      wishlist: [],
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Blocking Bob immediately revokes his access to Alice's friend binder
  await assertSucceeds(
    aliceDb.collection("friendships").doc(fId).update({
      status: "BLOCKED",
      blockedBy: ALICE_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("friend_binders").doc(ALICE_UID).get());
});

test("Trade refusal (DECLINED) & seller reclaim, plus friend-only gifting with 5 cards/day & 600 coins/day caps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_uid_003").firestore();
  const past = new Date(Date.now() - 10000);
  const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeProfile(ALICE_UID, past)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set({ ...makeProfile(BOB_UID, past), friendCode: "CRYPT-BOB0" }));

  const fId = [ALICE_UID, BOB_UID].sort().join("_");
  await assertSucceeds(
    aliceDb.collection("friendships").doc(fId).set({
      memberIds: [ALICE_UID, BOB_UID].sort(),
      memberNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      memberCodes: { [ALICE_UID]: "CRYPT-TEST", [BOB_UID]: "CRYPT-BOB0" },
      status: "ACTIVE",
      blockedBy: null,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Alice sends a trade to Bob; stranger Charlie cannot refuse it; Bob refuses it -> DECLINED
  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("tr_refuse_01").set({
      sellerId: ALICE_UID,
      sellerName: "Alice",
      sellerCode: "CRYPT-TEST",
      offeredCardId: "count-dracula",
      wantedCardId: "nosferatu",
      targetFriendCode: "CRYPT-BOB0",
      targetFriendId: BOB_UID,
      friendshipId: fId,
      expiresAt,
      status: "ACTIVE",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    charlieDb.collection("trade_listings").doc("tr_refuse_01").update({
      status: "DECLINED",
      updatedAt: new Date(Date.now() - 800),
    })
  );
  await assertSucceeds(
    bobDb.collection("trade_listings").doc("tr_refuse_01").update({
      status: "DECLINED",
      updatedAt: new Date(Date.now() - 700),
    })
  );

  // Alice & Bob can query their trades with single-field participant filters; Charlie cannot list unfiltered
  await assertSucceeds(
    aliceDb.collection("trade_listings").where("sellerId", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("trade_listings").where("targetFriendId", "==", BOB_UID).get()
  );
  await assertFails(
    charlieDb.collection("trade_listings").where("sellerId", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("tr_refuse_01").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Friend gifting: daily cap fields on /users/{uid} enforced at <= 5 cards/day and <= 600 coins/day
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      giftDayKey: "2026-12-22",
      dailyCardsGifted: 5,
      dailyCoinsGifted: 600,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      giftDayKey: "2026-12-22",
      dailyCardsGifted: 6,
      updatedAt: new Date(Date.now() - 450),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      giftDayKey: "2026-12-22",
      dailyCoinsGifted: 601,
      updatedAt: new Date(Date.now() - 440),
    })
  );
  // Rolling giftDayKey backwards or decrementing daily count on same day is blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      giftDayKey: "2026-12-21",
      dailyCardsGifted: 0,
      updatedAt: new Date(Date.now() - 430),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      giftDayKey: "2026-12-22",
      dailyCardsGifted: 1,
      updatedAt: new Date(Date.now() - 420),
    })
  );
  // Next day resets counters cleanly
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      giftDayKey: "2026-12-23",
      dailyCardsGifted: 1,
      dailyCoinsGifted: 100,
      updatedAt: new Date(Date.now() - 410),
    })
  );

  // Sending card gift & coin gift between active friends succeeds
  await assertSucceeds(
    aliceDb.collection("friend_gifts").doc("fg_card_01").set({
      senderId: ALICE_UID,
      senderName: "Alice",
      senderCode: "CRYPT-TEST",
      recipientId: BOB_UID,
      recipientName: "Bob",
      recipientCode: "CRYPT-BOB0",
      friendshipId: fId,
      giftType: "CARD",
      cardId: "count-dracula",
      message: "For your vault!",
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("friend_gifts").doc("fg_coins_01").set({
      senderId: ALICE_UID,
      senderName: "Alice",
      senderCode: "CRYPT-TEST",
      recipientId: BOB_UID,
      recipientName: "Bob",
      recipientCode: "CRYPT-BOB0",
      friendshipId: fId,
      giftType: "COINS",
      coins: 600,
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Coin gift above 600 rejected; gift to non-friend Charlie rejected
  await assertFails(
    aliceDb.collection("friend_gifts").doc("fg_coins_over").set({
      senderId: ALICE_UID,
      senderName: "Alice",
      senderCode: "CRYPT-TEST",
      recipientId: BOB_UID,
      recipientName: "Bob",
      recipientCode: "CRYPT-BOB0",
      friendshipId: fId,
      giftType: "COINS",
      coins: 601,
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("friend_gifts").doc("fg_stranger").set({
      senderId: ALICE_UID,
      senderName: "Alice",
      senderCode: "CRYPT-TEST",
      recipientId: "charlie_uid_003",
      recipientName: "Charlie",
      recipientCode: "CRYPT-CHAR",
      friendshipId: "no_such_friendship",
      giftType: "CARD",
      cardId: "count-dracula",
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Sender Alice & Recipient Bob list their gifts with single-field participant filters; stranger Charlie cannot
  await assertSucceeds(aliceDb.collection("friend_gifts").where("senderId", "==", ALICE_UID).get());
  await assertSucceeds(bobDb.collection("friend_gifts").where("recipientId", "==", BOB_UID).get());
  await assertFails(charlieDb.collection("friend_gifts").where("recipientId", "==", BOB_UID).get());
  await assertFails(charlieDb.collection("friend_gifts").get());
  await assertFails(charlieDb.collection("friend_gifts").doc("fg_card_01").get());
  await assertSucceeds(
    bobDb.collection("friend_gifts").doc("fg_card_01").update({
      status: "CLAIMED",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  // Sender can cancel an unclaimed gift; once claimed it cannot be modified
  await assertSucceeds(
    aliceDb.collection("friend_gifts").doc("fg_coins_01").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 250),
    })
  );
  await assertFails(
    aliceDb.collection("friend_gifts").doc("fg_card_01").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Legacy trade listings: target friend can refuse & seller can reclaim even if legacy fields are missing, while tampering/strangers remain blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_uid_003").firestore();
  const past = new Date(Date.now() - 10000);

  // Seed a legacy trade listing missing expiresAt, friendshipId, and createdAt
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("trade_listings").doc("tr_legacy_01").set({
      sellerId: ALICE_UID,
      sellerName: "Alice",
      sellerCode: "AL",
      offeredCardId: "count-dracula",
      wantedCardId: "nosferatu",
      wantedCoins: 0,
      targetFriendId: BOB_UID,
      status: "ACTIVE",
      updatedAt: past,
    });
  });

  // Stranger Charlie cannot refuse the legacy trade
  await assertFails(
    charlieDb.collection("trade_listings").doc("tr_legacy_01").update({
      status: "DECLINED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Target friend Bob cannot tamper with offeredCardId while refusing
  await assertFails(
    bobDb.collection("trade_listings").doc("tr_legacy_01").update({
      status: "DECLINED",
      offeredCardId: "cthulhu",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future updatedAt timestamp is rejected
  await assertFails(
    bobDb.collection("trade_listings").doc("tr_legacy_01").update({
      status: "DECLINED",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Target friend Bob cleanly refuses the legacy trade -> DECLINED
  await assertSucceeds(
    bobDb.collection("trade_listings").doc("tr_legacy_01").update({
      status: "DECLINED",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Seller Alice cleanly reclaims/cancels the refused legacy trade -> CANCELLED
  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("tr_legacy_01").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("7-day daily login rewards: monotonic day progression, Day 4 (+1) & Day 7 (+2) pack grants, and anti-abuse locks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const aliceRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(aliceRef.set(makeProfile(ALICE_UID, created)));

  // Day 1 claim succeeds (+300 coins, no extra freePacks)
  await assertSucceeds(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-17",
      dailyLoginStreak: 1,
      coins: 800,
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Re-claiming on the same UTC date or rolling date backwards is strictly blocked
  await assertFails(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-17",
      dailyLoginStreak: 2,
      coins: 1150,
      updatedAt: new Date(Date.now() - 850),
    })
  );
  await assertFails(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-16",
      dailyLoginStreak: 2,
      coins: 1150,
      updatedAt: new Date(Date.now() - 840),
    })
  );

  // Skipping ahead from Day 1 straight to Day 4 or Day 7 is blocked
  await assertFails(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-18",
      dailyLoginStreak: 4,
      freePacks: 6,
      updatedAt: new Date(Date.now() - 830),
    })
  );

  // Sneaking an extra freePack on Day 2 is blocked
  await assertFails(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-18",
      dailyLoginStreak: 2,
      freePacks: 6,
      updatedAt: new Date(Date.now() - 820),
    })
  );

  // Legitimate Day 2 -> Day 3 -> Day 4 (+1 freePack) succeeds
  await assertSucceeds(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-18",
      dailyLoginStreak: 2,
      coins: 1150,
      shards: 30,
      updatedAt: new Date(Date.now() - 780),
    })
  );
  await assertSucceeds(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-19",
      dailyLoginStreak: 3,
      coins: 1600,
      updatedAt: new Date(Date.now() - 740),
    })
  );
  await assertSucceeds(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-20",
      dailyLoginStreak: 4,
      coins: 1800,
      freePacks: 6,
      updatedAt: new Date(Date.now() - 700),
    })
  );

  // Day 5 -> Day 6 -> Day 7 (+2 freePacks) succeeds
  await assertSucceeds(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-21",
      dailyLoginStreak: 5,
      coins: 2300,
      shards: 90,
      updatedAt: new Date(Date.now() - 660),
    })
  );
  await assertSucceeds(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-22",
      dailyLoginStreak: 6,
      coins: 2950,
      shards: 190,
      updatedAt: new Date(Date.now() - 620),
    })
  );
  // Day 7 (+2 freePacks) combined with XP level-up (+1 freePack => +3 total) succeeds in a single update
  await assertSucceeds(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-23",
      dailyLoginStreak: 7,
      coins: 4050,
      shards: 340,
      xp: 350,
      level: 2,
      freePacks: 9,
      updatedAt: new Date(Date.now() - 580),
    })
  );

  // Modifying dailyLoginStreak without advancing dailyLoginDayKey is blocked
  await assertFails(
    aliceRef.update({
      dailyLoginStreak: 1,
      updatedAt: new Date(Date.now() - 560),
    })
  );

  // Trying to repeat Day 7 again on the next day is blocked; must cycle back to Day 1
  await assertFails(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-24",
      dailyLoginStreak: 7,
      freePacks: 11,
      updatedAt: new Date(Date.now() - 540),
    })
  );
  await assertSucceeds(
    aliceRef.update({
      dailyLoginDayKey: "2026-12-24",
      dailyLoginStreak: 1,
      coins: 4350,
      xp: 390,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});



