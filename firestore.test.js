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

test("Trade listings: lifecycle, filtered list, cancel, accept, and terminal state lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Create listing with coins requested
  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("tr_01").set({
      sellerId: ALICE_UID,
      sellerName: "Alice",
      sellerCode: "CRYPT-ALIC",
      offeredCardId: "card_1",
      wantedCoins: 100,
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cannot impersonate another seller
  await assertFails(
    bobDb.collection("trade_listings").doc("tr_spoof").set({
      sellerId: ALICE_UID,
      sellerName: "Bob",
      sellerCode: "CRYPT-BOB0",
      offeredCardId: "card_1",
      wantedCoins: 50,
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query matches rule; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("trade_listings").where("status", "==", "ACTIVE").get()
  );
  await assertFails(bobDb.collection("trade_listings").get());

  // Bob cannot cancel Alice's trade
  await assertFails(
    bobDb.collection("trade_listings").doc("tr_01").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob accepts trade -> COMPLETED with buyerId
  await assertSucceeds(
    bobDb.collection("trade_listings").doc("tr_01").update({
      status: "COMPLETED",
      buyerId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state locked: cannot reopen or cancel after completion
  await assertFails(
    aliceDb.collection("trade_listings").doc("tr_01").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Create second listing and let seller cancel it
  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("tr_02").set({
      sellerId: ALICE_UID,
      sellerName: "Alice",
      sellerCode: "CRYPT-ALIC",
      offeredCardId: "card_2",
      wantedCardId: "card_3",
      status: "ACTIVE",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("tr_02").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Battle matches: create, lobby list, join resolution, self-join denial, and terminal lock", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const matchPayload = {
    mode: "PUBLIC",
    roomCode: "PUB-1234",
    status: "WAITING",
    hostId: ALICE_UID,
    hostName: "Alice",
    hostCode: "CRYPT-ALIC",
    hostDeck: ["count-dracula", "cthulhu", "krampus"],
    categories: ["POWER", "FEAR", "OCCULT"],
    createdAt: created,
    updatedAt: created,
  };

  // Unauthenticated blocked
  await assertFails(unauthDb.collection("battle_matches").where("status", "==", "WAITING").get());
  await assertFails(unauthDb.collection("battle_matches").doc("bm_01").set(matchPayload));

  // Host creates public waiting match
  await assertSucceeds(aliceDb.collection("battle_matches").doc("bm_01").set(matchPayload));

  // Filtered lobby query succeeds; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("battle_matches").where("status", "==", "WAITING").get()
  );
  await assertFails(bobDb.collection("battle_matches").get());

  // Host cannot join their own match
  await assertFails(
    aliceDb.collection("battle_matches").doc("bm_01").update({
      status: "RESOLVED",
      guestId: ALICE_UID,
      guestName: "Alice",
      guestCode: "CRYPT-ALIC",
      guestDeck: ["nosferatu", "the-camp-stalker", "the-static-girl"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Guest joins and resolves match
  await assertSucceeds(
    bobDb.collection("battle_matches").doc("bm_01").update({
      status: "RESOLVED",
      guestId: BOB_UID,
      guestName: "Bob",
      guestCode: "CRYPT-BOB0",
      guestDeck: ["nosferatu", "the-camp-stalker", "the-static-girl"],
      updatedAt: new Date(Date.now() - 800),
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
