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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user cannot read or write any user data, collections, or quizAttempts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("collections").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      favoriteElements: [1],
      recentElements: [],
      totalXp: 0,
      quizzesCompleted: 0,
      flashcardsMastered: [],
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: valid UserProfile create & partial update succeed; ghost/immutable writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Chem",
      favoriteElements: [1, 6, 79],
      recentElements: [79, 6],
      totalXp: 120,
      quizzesCompleted: 2,
      flashcardsMastered: [1, 2],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      favoriteElements: [1, 6, 79, 8],
      totalXp: 160,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject blanket list on /users
  await assertFails(aliceDb.collection("users").get());
});

test("Authenticated user cannot read or modify another user's profile, collections, or quizAttempts", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      favoriteElements: [11],
      recentElements: [],
      totalXp: 50,
      quizzesCompleted: 1,
      flashcardsMastered: [],
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(BOB_UID).collection("collections").doc("col_bob").set({
      userId: BOB_UID,
      name: "Halogens",
      elementNumbers: [9, 17, 35, 53],
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("collections").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("collections").doc("col_bob").update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: collections create, list, update, delete & quizAttempts create/list/immutable guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty subcollections list succeeds without undefined property error
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("collections").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());

  // Create collection (NO @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("collections").doc("col_1").set({
      userId: ALICE_UID,
      name: "Semiconductors",
      description: "Group 14 & III-V elements",
      elementNumbers: [14, 32, 31, 33],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update on collection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("collections").doc("col_1").update({
      elementNumbers: [14, 32, 31, 33, 49],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId `id` field inside collection document
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("collections").doc("col_2").set({
      id: "col_2",
      userId: ALICE_UID,
      name: "Invalid ID Field",
      elementNumbers: [1],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Create valid QuizAttempt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("att_1").set({
      userId: ALICE_UID,
      mode: "symbol",
      difficulty: "intermediate",
      score: 9,
      totalQuestions: 10,
      accuracyPercent: 90,
      createdAt: created,
    })
  );

  // Reject tampered score > totalQuestions
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("att_bad").set({
      userId: ALICE_UID,
      mode: "symbol",
      difficulty: "intermediate",
      score: 12,
      totalQuestions: 10,
      accuracyPercent: 100,
      createdAt: created,
    })
  );

  // Reject updating immutable QuizAttempt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("att_1").update({
      score: 10,
    })
  );

  // Delete collection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("collections").doc("col_1").delete()
  );
});
