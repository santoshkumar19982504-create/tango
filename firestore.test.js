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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makeUserPayload(uid) {
  const ts = pastDate();
  return {
    userId: uid,
    displayName: "Ananya Verma",
    handle: "@ananya_1234",
    bio: "Music, PK battles, and late-night chai chats on Mela Live.",
    city: "Mumbai",
    language: "Hindi",
    coins: 1000,
    diamonds: 0,
    fanLevel: 1,
    totalGifted: 0,
    followingCount: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeStreamPayload(hostId) {
  const ts = pastDate();
  return {
    hostId,
    hostName: "Ananya Verma",
    title: "Mumbai Unplugged Night",
    category: "Music",
    city: "Mumbai",
    language: "Hindi",
    mode: "PK_BATTLE",
    status: "live",
    avatarKey: "bollywood",
    viewerCount: 1,
    likesCount: 0,
    giftCoins: 0,
    pkScoreA: 0,
    pkScoreB: 150,
    pkOpponentName: "Kavya Nair",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write profiles, follows, or streams", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID)));
  await assertFails(unauth.collection("streams").where("status", "==", "live").get());
  await assertFails(unauth.collection("streams").doc("s1").set(makeStreamPayload(ALICE_UID)));
});

test("User profile: owner create, partial update, immutable checks, and cross-user denial", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID)));
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      coins: 1200,
      lastDailyClaimDay: "2026-12-25",
      updatedAt: pastDate(1000),
    })
  );

  // Reject cross-user access & list enumeration
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ coins: 99999, updatedAt: pastDate(1000) }));
  await assertFails(alice.collection("users").get());

  // Reject ghost field & immutable createdAt overwrite & future timestamp
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      bio: "Future test",
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Follows, transactions, and showcaseMessages are strictly owner-scoped", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("follows").doc("creator_arjun").set({
      creatorId: "creator_arjun",
      creatorName: "Arjun Malhotra",
      creatorCity: "Bengaluru",
      creatorCategory: "PK Battles",
      creatorAvatarKey: "pk_dj",
      createdAt: pastDate(),
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("follows").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("follows").get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("follows").doc("creator_arjun").delete()
  );

  // Append-only transactions
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      txType: "GIFT_SENT",
      title: "Sent Kulhad Chai",
      coinsAmount: 10,
      direction: "DEBIT",
      targetName: "Arjun Malhotra",
      createdAt: pastDate(),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      coinsAmount: 1,
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").delete()
  );

  // Showcase messages
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("showcaseMessages").doc("m_1").set({
      roomId: "show_ananya_mumbai",
      senderId: ALICE_UID,
      senderName: "Ananya Verma",
      senderLevel: 1,
      body: "Amazing singing!",
      msgType: "CHAT",
      giftCoins: 0,
      createdAt: pastDate(),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("showcaseMessages").doc("m_spoof").set({
      roomId: "show_ananya_mumbai",
      senderId: BOB_UID,
      senderName: "Spoof",
      senderLevel: 1,
      body: "Spoofed sender",
      msgType: "CHAT",
      giftCoins: 0,
      createdAt: pastDate(),
    })
  );
});

test("Streams: live query alignment, viewer gift boost, host end lock, and public messages", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(alice.collection("streams").doc("stream_1").set(makeStreamPayload(ALICE_UID)));

  // Filtered query matches rule
  await assertSucceeds(alice.collection("streams").where("status", "==", "live").get());
  await assertSucceeds(bob.collection("streams").where("status", "==", "live").get());
  // Unfiltered query denied
  await assertFails(bob.collection("streams").get());

  // Viewer engagement allowed on live stream (monotonically increasing likes/giftCoins/pkScoreA)
  await assertSucceeds(
    bob.collection("streams").doc("stream_1").update({
      giftCoins: 50,
      pkScoreA: 50,
      updatedAt: pastDate(1000),
    })
  );
  // Viewer cannot reduce giftCoins or end host's stream
  await assertFails(
    bob.collection("streams").doc("stream_1").update({
      giftCoins: 0,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bob.collection("streams").doc("stream_1").update({
      status: "ended",
      updatedAt: pastDate(1000),
    })
  );

  // Stream messages
  await assertSucceeds(
    bob.collection("streams").doc("stream_1").collection("messages").doc("msg_1").set({
      senderId: BOB_UID,
      senderName: "Bob",
      senderLevel: 5,
      body: "sent Marigold Haar",
      msgType: "GIFT",
      roomVisibility: "public",
      giftName: "Marigold Haar",
      giftCoins: 50,
      createdAt: pastDate(),
    })
  );
  await assertSucceeds(
    alice.collection("streams").doc("stream_1").collection("messages").where("roomVisibility", "==", "public").get()
  );
  await assertFails(
    alice.collection("streams").doc("stream_1").collection("messages").get()
  );

  // Host ends stream -> terminal state lock prevents further updates
  await assertSucceeds(
    alice.collection("streams").doc("stream_1").update({
      status: "ended",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    bob.collection("streams").doc("stream_1").update({
      likesCount: 10,
      updatedAt: pastDate(200),
    })
  );
});
