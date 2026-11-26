const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_UID = "admin_uid_999";
const ADMIN_EMAIL = "saktikatual924@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makeUserPayload(uid, username, ffUid, referralCode, extra = {}) {
  const ts = pastDate(5000);
  return {
    userId: uid,
    username,
    email: `${username.toLowerCase()}@gmail.com`,
    freeFireUid: ffUid,
    phone: "9876543210",
    upiId: `${username.toLowerCase()}@okicici`,
    referralCode,
    walletBalance: 0,
    promoBalance: 0,
    totalDeposits: 0,
    totalWithdrawals: 0,
    totalEarnings: 0,
    referralEarnings: 0,
    matchesPlayed: 0,
    wins: 0,
    kills: 0,
    referralCount: 0,
    bannedAccount: false,
    createdAt: ts,
    updatedAt: ts,
    ...extra,
  };
}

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("tournaments").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID, "AliceFF", "123456789", "ALICE123"))
  );
});

test("User registration, UID uniqueness, profile edit, and balance tamper protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com", email_verified: true }).firestore();

  // Valid user creation with zero initial balances
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID, "AliceFF", "123456789", "ALICE123"))
  );
  await assertSucceeds(
    aliceDb.collection("uidRegistry").doc("123456789").set({
      freeFireUid: "123456789",
      userId: ALICE_UID,
      username: "AliceFF",
      bannedUid: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Reject creating user with non-zero starting walletBalance
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(
      makeUserPayload(BOB_UID, "BobFF", "987654321", "BOB12345", { walletBalance: 500 })
    )
  );

  // Reject cross-user read and update (PII isolation)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ username: "Hijacked", updatedAt: pastDate(1000) })
  );

  // Reject self-crediting walletBalance or unbanning
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ walletBalance: 9999, updatedAt: pastDate(1000) })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ bannedAccount: true, updatedAt: pastDate(1000) })
  );

  // Allow owner profile update (username, phone, upiId)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "AlicePro",
      upiId: "alicepro@ybl",
      updatedAt: pastDate(1000),
    })
  );
});

test("Atomic Rs.5 referral reward credits referrer once and blocks self-referral", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID, "AliceFF", "123456789", "ALICE123"))
  );
  await assertSucceeds(
    aliceDb.collection("referralCodes").doc("ALICE123").set({
      code: "ALICE123",
      ownerUserId: ALICE_UID,
      ownerUsername: "AliceFF",
      createdAt: pastDate(),
    })
  );

  // Self-referral fails
  await assertFails(
    aliceDb.collection("referrals").doc(ALICE_UID).set({
      referrerUserId: ALICE_UID,
      refereeUserId: ALICE_UID,
      refereeUsername: "AliceFF",
      referralCode: "ALICE123",
      rewardAmount: 5,
      status: "credited",
      createdAt: pastDate(),
    })
  );

  // Bob registers and atomically credits Alice +5 promoBalance
  await assertSucceeds(
    bobDb.runTransaction(async (tx) => {
      const aliceRef = bobDb.collection("users").doc(ALICE_UID);
      const bobRef = bobDb.collection("users").doc(BOB_UID);
      const referralRef = bobDb.collection("referrals").doc(BOB_UID);
      const txRef = bobDb.collection("transactions").doc("tx_ref_bob");
      const notifRef = bobDb.collection("notifications").doc("notif_ref_bob");

      tx.set(bobRef, makeUserPayload(BOB_UID, "BobFF", "222333444", "BOB12345", { referredBy: "ALICE123" }));
      tx.set(referralRef, {
        referrerUserId: ALICE_UID,
        refereeUserId: BOB_UID,
        refereeUsername: "BobFF",
        referralCode: "ALICE123",
        rewardAmount: 5,
        status: "credited",
        createdAt: pastDate(1000),
      });
      tx.update(aliceRef, {
        promoBalance: 5,
        referralEarnings: 5,
        referralCount: 1,
        updatedAt: pastDate(1000),
      });
      tx.set(txRef, {
        userId: ALICE_UID,
        type: "REFERRAL",
        amount: 5,
        balanceType: "PROMO",
        status: "SUCCESSFUL",
        description: "Referral bonus from BobFF",
        referenceId: BOB_UID,
        createdAt: pastDate(1000),
      });
      tx.set(notifRef, {
        userId: ALICE_UID,
        title: "Referral Bonus Credited",
        message: "You earned 5 promo coins from BobFF",
        category: "REFERRAL",
        readFlag: false,
        createdAt: pastDate(1000),
      });
    })
  );
});

test("Tournament creation (admin only), slot booking, and room credential isolation", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(
      makeUserPayload(ALICE_UID, "AliceFF", "111222333", "ALICE123", { walletBalance: 100 })
    );
    await db.collection("uidRegistry").doc("111222333").set({
      freeFireUid: "111222333",
      userId: ALICE_UID,
      username: "AliceFF",
      bannedUid: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    });
    await db.collection("users").doc(BOB_UID).set(
      makeUserPayload(BOB_UID, "BobFF", "444555666", "BOB12345", { walletBalance: 100 })
    );
    await db.collection("uidRegistry").doc("444555666").set({
      freeFireUid: "444555666",
      userId: BOB_UID,
      username: "BobFF",
      bannedUid: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    });
  });

  // Non-admin cannot create tournament
  await assertFails(
    aliceDb.collection("tournaments").doc("t1").set({
      title: "Fake Cup",
      category: "BATTLE_ROYALE",
      mode: "Solo",
      entryFee: 20,
      prizePool: 800,
      winnerReward: 500,
      perKillReward: 10,
      totalSlots: 50,
      joinedCount: 0,
      status: "OPEN",
      matchTimeMillis: Date.now() + 3600000,
      mapName: "Bermuda",
      rulesSummary: "Fair play",
      roomPublished: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Admin creates tournament & private room credentials
  await assertSucceeds(
    adminDb.collection("tournaments").doc("t1").set({
      title: "Bermuda Pro Solo",
      category: "BATTLE_ROYALE",
      mode: "Solo",
      entryFee: 20,
      prizePool: 800,
      winnerReward: 500,
      perKillReward: 10,
      totalSlots: 50,
      joinedCount: 0,
      status: "OPEN",
      matchTimeMillis: Date.now() + 3600000,
      mapName: "Bermuda",
      rulesSummary: "No hacks or teaming",
      roomPublished: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    adminDb.collection("tournaments").doc("t1").collection("roomCredentials").doc("info").set({
      tournamentId: "t1",
      roomId: "99887766",
      roomPassword: "CCPRO",
      notes: "Join 10 mins early",
      publishedAt: pastDate(),
    })
  );

  // Neither Alice nor Bob can read room credentials before joining
  await assertFails(aliceDb.collection("tournaments").doc("t1").collection("roomCredentials").doc("info").get());

  // Alice joins slot 1 atomically
  await assertSucceeds(
    aliceDb.runTransaction(async (tx) => {
      tx.update(aliceDb.collection("users").doc(ALICE_UID), {
        walletBalance: 80,
        matchesPlayed: 1,
        updatedAt: pastDate(1000),
      });
      tx.update(aliceDb.collection("tournaments").doc("t1"), {
        joinedCount: 1,
        status: "OPEN",
        updatedAt: pastDate(1000),
      });
      tx.set(aliceDb.collection("tournaments").doc("t1").collection("slots").doc(ALICE_UID), {
        tournamentId: "t1",
        userId: ALICE_UID,
        username: "AliceFF",
        freeFireUid: "111222333",
        slotNumber: 1,
        entryFee: 20,
        joinedAt: pastDate(1000),
      });
      tx.set(aliceDb.collection("tournaments").doc("t1").collection("slotNumbers").doc("1"), {
        tournamentId: "t1",
        slotNumber: 1,
        userId: ALICE_UID,
        joinedAt: pastDate(1000),
      });
      tx.set(aliceDb.collection("joinHistory").doc("join_1"), {
        tournamentId: "t1",
        tournamentTitle: "Bermuda Pro Solo",
        userId: ALICE_UID,
        username: "AliceFF",
        freeFireUid: "111222333",
        slotNumber: 1,
        entryFee: 20,
        status: "CONFIRMED",
        joinedAt: pastDate(1000),
      });
    })
  );

  // Now Alice CAN read room credentials, while unjoined Bob CANNOT
  await assertSucceeds(aliceDb.collection("tournaments").doc("t1").collection("roomCredentials").doc("info").get());
  await assertFails(bobDb.collection("tournaments").doc("t1").collection("roomCredentials").doc("info").get());
});

test("Scoped queries succeed for owner and fail when unfiltered", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("transactions").doc("tx1").set({
      userId: ALICE_UID,
      type: "DEPOSIT",
      amount: 100,
      balanceType: "WALLET",
      status: "PENDING",
      description: "UPI Add Coins",
      referenceId: "dep1",
      createdAt: pastDate(),
    });
  });

  await assertSucceeds(aliceDb.collection("transactions").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("transactions").get());
  await assertSucceeds(adminDb.collection("transactions").get());
});
