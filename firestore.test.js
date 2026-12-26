const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function validUser(uid) {
  const ts = pastDate();
  return {
    userId: uid,
    displayName: "نور أحمد",
    bio: "مقدمة حفلات صوتية وبث مباشر",
    coins: 1200,
    diamonds: 0,
    level: 1,
    followersCount: 0,
    followingCount: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validRoom(hostId, overrides = {}) {
  const ts = pastDate();
  return {
    hostId,
    hostName: "نور أحمد",
    hostLevel: 12,
    title: "سهرة صوتية وموسيقى",
    category: "PARTY",
    roomType: "PARTY",
    status: "live",
    themeIndex: 1,
    viewerCount: 1,
    likesCount: 0,
    pkScoreHost: 0,
    pkScoreOpponent: 0,
    seatCount: 8,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("rooms").where("status", "==", "live").get());
  await assertFails(unauthDb.collection("moments").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUser(ALICE_UID)));
});

test("User profile: owner isolation, schema check, and immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUser(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Cross-user read & update rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ bio: "hacked", updatedAt: pastDate(1000) }));

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "تحديث السيرة الذاتية",
      coins: 1500,
      lastCheckInDay: "2026-12-18",
      updatedAt: pastDate(1000),
    })
  );

  // Reject ghost field / role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject excessive starting coins on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({ ...validUser(BOB_UID), coins: 999999 })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(200),
      updatedAt: pastDate(200),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("User subcollections: following and gift_logs strict owner scoping", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("following").doc("host_1").set({
      targetId: "host_1",
      targetName: "سارة لايف",
      targetLevel: 18,
      createdAt: pastDate(),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("following").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("following").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("gift_logs").doc("log_1").set({
      roomId: "room_1",
      roomTitle: "حفلة ليلية",
      giftId: "crown",
      giftName: "تاج ملكي",
      giftEmoji: "👑",
      cost: 500,
      combo: 1,
      recipientName: "سارة لايف",
      createdAt: pastDate(),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("gift_logs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("gift_logs").get());
});

test("Live rooms: query alignment, host/viewer update rules, and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("rooms").doc("room_1").set(validRoom(ALICE_UID)));

  // Aligned list query succeeds
  await assertSucceeds(bobDb.collection("rooms").where("status", "==", "live").get());
  // Unfiltered list query fails
  await assertFails(bobDb.collection("rooms").get());

  // Viewer can increment likes/PK score on live room
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_1").update({
      likesCount: 5,
      pkScoreHost: 100,
      updatedAt: pastDate(1000),
    })
  );

  // Viewer cannot change room title or end room
  await assertFails(
    bobDb.collection("rooms").doc("room_1").update({
      title: "Hijacked title",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("rooms").doc("room_1").update({
      status: "ended",
      updatedAt: pastDate(1000),
    })
  );

  // Host can end room; once ended, terminal lock blocks further updates
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_1").update({
      status: "ended",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("rooms").doc("room_1").update({
      status: "live",
      updatedAt: pastDate(200),
    })
  );
});

test("Room messages and voice seats: parent gate, ownership, and immutable chat", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("rooms").doc("room_live").set(validRoom(ALICE_UID)));

  // Chat message create + aligned query
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_live").collection("messages").doc("msg_1").set({
      senderId: BOB_UID,
      senderName: "طارق",
      senderLevel: 5,
      text: "أهلاً بالجميع في البث!",
      msgType: "CHAT",
      roomStatus: "live",
      createdAt: pastDate(),
    })
  );
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_live").collection("messages").where("roomStatus", "==", "live").get()
  );
  await assertFails(
    bobDb.collection("rooms").doc("room_live").collection("messages").doc("msg_1").update({
      text: "tampered",
    })
  );
  await assertFails(
    bobDb.collection("rooms").doc("room_live").collection("messages").doc("msg_spoof").set({
      senderId: ALICE_UID,
      senderName: "Spoof",
      senderLevel: 1,
      text: "spoof",
      msgType: "CHAT",
      roomStatus: "live",
      createdAt: pastDate(),
    })
  );

  // Voice seat create/occupy/update
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_live").collection("seats").doc("seat_0").set({
      seatIndex: 0,
      occupantId: BOB_UID,
      occupantName: "طارق",
      occupantLevel: 5,
      muted: false,
      roomStatus: "live",
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_live").collection("seats").where("roomStatus", "==", "live").get()
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_live").collection("seats").doc("seat_0").update({
      muted: true,
      updatedAt: pastDate(500),
    })
  );
});

test("Moments: public aligned queries, likes, and author delete protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    aliceDb.collection("moments").doc("m_1").set({
      authorId: ALICE_UID,
      authorName: "نور أحمد",
      authorLevel: 12,
      caption: "بث صوتي جديد الليلة الساعة 10!",
      tag: "LIVE",
      visibility: "public",
      likesCount: 0,
      themeIndex: 2,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(bobDb.collection("moments").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("moments").get());

  // Bob can like
  await assertSucceeds(
    bobDb.collection("moments").doc("m_1").update({
      likesCount: 1,
      updatedAt: pastDate(500),
    })
  );
  // Bob cannot edit caption or delete
  await assertFails(
    bobDb.collection("moments").doc("m_1").update({
      caption: "hijacked",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(bobDb.collection("moments").doc("m_1").delete());
  // Alice can delete her own post
  await assertSucceeds(aliceDb.collection("moments").doc("m_1").delete());
});
