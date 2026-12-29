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
const EVE_UID = "eve_uid_003";
const PAIR_ID = `${ALICE_UID}_${BOB_UID}`; // alice < bob lexicographically

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function futureDate(offsetMs = 120000) {
  return new Date(Date.now() + offsetMs);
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

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("inviteCodes").doc("ABC123").get());
  await assertFails(unauth.collection("partnerLinks").doc(PAIR_ID).get());
  await assertFails(unauth.collection("tasks").get());
  await assertFails(unauth.collection("aiInsights").doc(ALICE_UID).get());
});

test("User profile is private to owner and blocks listing", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "आदित्य",
      email: "aditya@example.com",
      inviteCode: "SK7P9Q",
      reminderEnabled: true,
      reminderHour: 20,
      reminderMinute: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update with multiple reminder times succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      reminderHour: 12,
      reminderMinute: 0,
      reminderTimes: ["12:00", "16:00", "20:00"],
      updatedAt: pastDate(1000),
    })
  );

  // Invalid reminderTimes format is rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      reminderTimes: ["25:99"],
      updatedAt: pastDate(500),
    })
  );

  // More than 12 reminderTimes is rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      reminderTimes: [
        "06:00", "07:00", "08:00", "09:00", "10:00", "11:00",
        "12:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00",
      ],
      updatedAt: pastDate(500),
    })
  );

  // Bob cannot read or modify Alice's private profile
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );

  // Listing users collection is forbidden
  await assertFails(alice.collection("users").get());

  // Future timestamp rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      updatedAt: futureDate(),
    })
  );
});

test("Invite code allows exact-code get only and owner-only create/delete", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    alice.collection("inviteCodes").doc("SK7P9Q").set({
      code: "SK7P9Q",
      ownerUid: ALICE_UID,
      ownerName: "आदित्य",
      createdAt: now,
    })
  );

  // Bob can look up exact known code
  await assertSucceeds(bob.collection("inviteCodes").doc("SK7P9Q").get());
  // Bob cannot list/scrape invite codes
  await assertFails(bob.collection("inviteCodes").get());
  // Bob cannot delete Alice's code
  await assertFails(bob.collection("inviteCodes").doc("SK7P9Q").delete());
  // Invalid lowercase code fails
  await assertFails(
    alice.collection("inviteCodes").doc("bad123").set({
      code: "bad123",
      ownerUid: ALICE_UID,
      ownerName: "आदित्य",
      createdAt: now,
    })
  );
});

test("Partner linking and real-time task sync with approval workflow", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const eve = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = pastDate();

  // Create canonical partner link (alice < bob)
  await assertSucceeds(
    bob.collection("partnerLinks").doc(PAIR_ID).set({
      memberUids: [ALICE_UID, BOB_UID],
      userAUid: ALICE_UID,
      userAName: "आदित्य",
      userBUid: BOB_UID,
      userBName: "रोहित",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Unrelated user cannot read or list Alice/Bob's link
  await assertFails(eve.collection("partnerLinks").doc(PAIR_ID).get());
  await assertSucceeds(
    alice.collection("partnerLinks").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(alice.collection("partnerLinks").get());

  // Alice creates a self task shared with Bob
  await assertSucceeds(
    alice.collection("tasks").doc("task_self_1").set({
      ownerUid: ALICE_UID,
      createdByUid: ALICE_UID,
      createdByName: "आदित्य",
      viewerUids: [ALICE_UID, BOB_UID],
      title: "सुबह की दौड़",
      notes: "5 किमी जॉगिंग",
      category: "WORKOUT",
      dateKey: "2026-12-28",
      status: "PENDING",
      targetMinutes: 30,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice updates status to COMPLETED
  await assertSucceeds(
    alice.collection("tasks").doc("task_self_1").update({
      status: "COMPLETED",
      updatedAt: pastDate(1000),
    })
  );

  // Bob can view Alice's shared task via filtered query, Eve cannot
  await assertSucceeds(
    bob.collection("tasks").where("viewerUids", "array-contains", BOB_UID).get()
  );
  await assertFails(bob.collection("tasks").get());
  await assertFails(eve.collection("tasks").doc("task_self_1").get());

  // Bob sends a task to Alice (starts as PENDING_APPROVAL)
  await assertSucceeds(
    bob.collection("tasks").doc("task_partner_1").set({
      ownerUid: ALICE_UID,
      createdByUid: BOB_UID,
      createdByName: "रोहित",
      viewerUids: [ALICE_UID, BOB_UID],
      title: "मॉक टेस्ट हल करें",
      category: "STUDY",
      dateKey: "2026-12-28",
      status: "PENDING_APPROVAL",
      targetMinutes: 60,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot force status directly to COMPLETED when sending to Alice
  await assertFails(
    bob.collection("tasks").doc("task_partner_hack").set({
      ownerUid: ALICE_UID,
      createdByUid: BOB_UID,
      createdByName: "रोहित",
      viewerUids: [ALICE_UID, BOB_UID],
      title: "Forced task",
      category: "STUDY",
      dateKey: "2026-12-28",
      status: "COMPLETED",
      targetMinutes: 60,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice accepts partner task (PENDING_APPROVAL -> PENDING)
  await assertSucceeds(
    alice.collection("tasks").doc("task_partner_1").update({
      status: "PENDING",
      updatedAt: pastDate(500),
    })
  );

  // Reject immutable createdAt modification and ghost @DocumentId key
  await assertFails(
    alice.collection("tasks").doc("task_self_1").update({
      createdAt: pastDate(200),
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    alice.collection("tasks").doc("task_ghost_id").set({
      id: "task_ghost_id",
      ownerUid: ALICE_UID,
      createdByUid: ALICE_UID,
      createdByName: "आदित्य",
      viewerUids: [ALICE_UID],
      title: "Ghost ID",
      category: "GENERAL",
      dateKey: "2026-12-28",
      status: "PENDING",
      targetMinutes: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Eve cannot send task to Alice without a partnerLink
  await assertFails(
    eve.collection("tasks").doc("task_spam_1").set({
      ownerUid: ALICE_UID,
      createdByUid: EVE_UID,
      createdByName: "Spammer",
      viewerUids: [ALICE_UID, EVE_UID],
      title: "Spam",
      category: "GENERAL",
      dateKey: "2026-12-28",
      status: "PENDING_APPROVAL",
      targetMinutes: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("AI insights are strictly owner-only", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    alice.collection("aiInsights").doc(ALICE_UID).set({
      userId: ALICE_UID,
      summary: "आपका वर्कआउट अनुशासन शानदार है।",
      easyTasks: ["सुबह की दौड़"],
      needsWork: ["रात की रिवीज़न"],
      tips: ["स्टडी के लिए सुबह 20 मिनट तय करें।"],
      completionRate: 78,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(alice.collection("aiInsights").doc(ALICE_UID).get());
  await assertFails(bob.collection("aiInsights").doc(ALICE_UID).get());
  await assertFails(alice.collection("aiInsights").get());
  await assertFails(
    alice.collection("aiInsights").doc(ALICE_UID).update({
      completionRate: 150,
      updatedAt: pastDate(500),
    })
  );
});

test("Multi-partner hub-and-spoke keeps A and B strictly isolated from each other", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore(); // Partner A
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();     // Partner B
  const charlie = testEnv.authenticatedContext(EVE_UID).firestore(); // Hub C (linked to both A and B)
  const now = pastDate();

  // C <-> A and C <-> B links (NOTE: NO A <-> B link!)
  const pairAC = ALICE_UID < EVE_UID ? `${ALICE_UID}_${EVE_UID}` : `${EVE_UID}_${ALICE_UID}`;
  const pairBC = BOB_UID < EVE_UID ? `${BOB_UID}_${EVE_UID}` : `${EVE_UID}_${BOB_UID}`;

  await assertSucceeds(
    charlie.collection("partnerLinks").doc(pairAC).set({
      memberUids: [ALICE_UID, EVE_UID].sort(),
      userAUid: [ALICE_UID, EVE_UID].sort()[0],
      userAName: "A",
      userBUid: [ALICE_UID, EVE_UID].sort()[1],
      userBName: "C",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    charlie.collection("partnerLinks").doc(pairBC).set({
      memberUids: [BOB_UID, EVE_UID].sort(),
      userAUid: [BOB_UID, EVE_UID].sort()[0],
      userAName: "B",
      userBUid: [BOB_UID, EVE_UID].sort()[1],
      userBName: "C",
      createdAt: now,
      updatedAt: now,
    })
  );

  // C creates a self-task shared with both A and B
  await assertSucceeds(
    charlie.collection("tasks").doc("task_c_1").set({
      ownerUid: EVE_UID,
      createdByUid: EVE_UID,
      createdByName: "C",
      viewerUids: [EVE_UID, ALICE_UID, BOB_UID],
      title: "C's daily workout",
      category: "WORKOUT",
      dateKey: "2026-12-29",
      status: "PENDING",
      targetMinutes: 30,
      createdAt: now,
      updatedAt: now,
    })
  );

  // A creates a self-task shared ONLY with C
  await assertSucceeds(
    alice.collection("tasks").doc("task_a_1").set({
      ownerUid: ALICE_UID,
      createdByUid: ALICE_UID,
      createdByName: "A",
      viewerUids: [ALICE_UID, EVE_UID],
      title: "A's private study goal",
      category: "STUDY",
      dateKey: "2026-12-29",
      status: "COMPLETED",
      targetMinutes: 45,
      createdAt: now,
      updatedAt: now,
    })
  );

  // B creates a self-task shared ONLY with C
  await assertSucceeds(
    bob.collection("tasks").doc("task_b_1").set({
      ownerUid: BOB_UID,
      createdByUid: BOB_UID,
      createdByName: "B",
      viewerUids: [BOB_UID, EVE_UID],
      title: "B's morning run",
      category: "WORKOUT",
      dateKey: "2026-12-29",
      status: "PENDING",
      targetMinutes: 20,
      createdAt: now,
      updatedAt: now,
    })
  );

  // C can see both A's and B's tasks
  await assertSucceeds(charlie.collection("tasks").doc("task_a_1").get());
  await assertSucceeds(charlie.collection("tasks").doc("task_b_1").get());

  // Both A and B can see C's task
  await assertSucceeds(alice.collection("tasks").doc("task_c_1").get());
  await assertSucceeds(bob.collection("tasks").doc("task_c_1").get());

  // STRICT PRIVACY: A cannot read B's task, and B cannot read A's task!
  await assertFails(alice.collection("tasks").doc("task_b_1").get());
  await assertFails(bob.collection("tasks").doc("task_a_1").get());

  // A cannot sneak unlinked B into A's viewerUids!
  await assertFails(
    alice.collection("tasks").doc("task_a_leak").set({
      ownerUid: ALICE_UID,
      createdByUid: ALICE_UID,
      createdByName: "A",
      viewerUids: [ALICE_UID, EVE_UID, BOB_UID],
      title: "Leaked task",
      category: "GENERAL",
      dateKey: "2026-12-29",
      status: "PENDING",
      targetMinutes: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // C sends a private task ONLY to A -> B cannot read it
  await assertSucceeds(
    charlie.collection("tasks").doc("task_c_to_a").set({
      ownerUid: ALICE_UID,
      createdByUid: EVE_UID,
      createdByName: "C",
      viewerUids: [ALICE_UID, EVE_UID],
      title: "Private task for A",
      category: "GENERAL",
      dateKey: "2026-12-29",
      status: "PENDING_APPROVAL",
      targetMinutes: 15,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(alice.collection("tasks").doc("task_c_to_a").get());
  await assertFails(bob.collection("tasks").doc("task_c_to_a").get());

  // C can rotate inviteCode without breaking links
  await assertSucceeds(
    charlie.collection("users").doc(EVE_UID).set({
      userId: EVE_UID,
      displayName: "C",
      inviteCode: "CODE11",
      reminderEnabled: true,
      reminderHour: 12,
      reminderMinute: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    charlie.collection("users").doc(EVE_UID).update({
      inviteCode: "CODE22",
      updatedAt: pastDate(500),
    })
  );
});

test("User profile supports optional age, gender, Base64 DP, and partner DP sync", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();
  const fakeBase64Dp = "data_sample_base64_avatar_string_12345";

  // Create profile with profileCompleted = false
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "आदित्य वर्मा",
      email: "aditya@example.com",
      profileCompleted: false,
      inviteCode: "PR0123",
      reminderEnabled: true,
      reminderHour: 12,
      reminderMinute: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid update with age, gender, Base64 DP, profileCompleted = true
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      displayName: "आदित्य",
      age: 26,
      gender: "MALE",
      photoBase64: fakeBase64Dp,
      profileCompleted: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject out-of-range age and invalid gender
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      age: 2,
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      gender: "INVALID_OPTION",
      updatedAt: pastDate(200),
    })
  );

  // Reject oversized photoBase64 (> 100000 chars)
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      photoBase64: "A".repeat(100001),
      updatedAt: pastDate(200),
    })
  );

  // Partner link supports syncing DP without exposing email/age/gender
  await assertSucceeds(
    alice.collection("partnerLinks").doc(PAIR_ID).set({
      memberUids: [ALICE_UID, BOB_UID],
      userAUid: ALICE_UID,
      userAName: "आदित्य",
      userAPhotoBase64: fakeBase64Dp,
      userBUid: BOB_UID,
      userBName: "रोहित",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(bob.collection("partnerLinks").doc(PAIR_ID).get());
  await assertSucceeds(
    bob.collection("partnerLinks").doc(PAIR_ID).update({
      userBName: "रोहित शर्मा",
      userBPhotoBase64: fakeBase64Dp,
      updatedAt: pastDate(300),
    })
  );
  // Bob still cannot read Alice's private /users doc (email/age/gender stay private!)
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
});

test("User theme and frosted glass preferences validate allowed values", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "आदित्य",
      inviteCode: "THM123",
      reminderEnabled: true,
      reminderHour: 12,
      reminderMinute: 0,
      themePreset: "OCEAN_BLUE",
      darkModePref: "DARK",
      frostedGlassEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      themePreset: "ROYAL_PURPLE",
      darkModePref: "SYSTEM",
      frostedGlassEnabled: false,
      updatedAt: pastDate(500),
    })
  );

  // Reject invalid palette or darkMode values
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      themePreset: "NEON_INVALID",
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      darkModePref: "SEPIA",
      updatedAt: pastDate(200),
    })
  );
});

test("TaskItem missedReason validates max length and supports clearing", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    alice.collection("tasks").doc("task_missed_1").set({
      ownerUid: ALICE_UID,
      createdByUid: ALICE_UID,
      createdByName: "Alice",
      viewerUids: [ALICE_UID],
      title: "Evening Study",
      category: "STUDY",
      dateKey: "2026-12-29",
      status: "MISSED",
      targetMinutes: 45,
      missedReason: "Tired / Low Energy",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Clearing missedReason when restoring to PENDING succeeds
  await assertSucceeds(
    alice.collection("tasks").doc("task_missed_1").update({
      status: "PENDING",
      missedReason: null,
      updatedAt: pastDate(500),
    })
  );

  // Oversized missedReason (> 160 chars) is rejected
  await assertFails(
    alice.collection("tasks").doc("task_missed_1").update({
      status: "MISSED",
      missedReason: "X".repeat(161),
      updatedAt: pastDate(200),
    })
  );
});

test("TaskItem reminderType and reminderTime validate allowed values", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    alice.collection("tasks").doc("task_alarm_1").set({
      ownerUid: ALICE_UID,
      createdByUid: ALICE_UID,
      createdByName: "Alice",
      viewerUids: [ALICE_UID],
      title: "Morning Workout",
      category: "WORKOUT",
      dateKey: "2026-12-30",
      status: "PENDING",
      targetMinutes: 45,
      reminderType: "ALARM",
      reminderTime: "06:30",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Switch from ALARM to NOTIFICATION and clear reminderTime
  await assertSucceeds(
    alice.collection("tasks").doc("task_alarm_1").update({
      reminderType: "NOTIFICATION",
      reminderTime: null,
      updatedAt: pastDate(400),
    })
  );

  // Invalid reminderType rejected
  await assertFails(
    alice.collection("tasks").doc("task_alarm_1").update({
      reminderType: "SIREN",
      updatedAt: pastDate(200),
    })
  );

  // Invalid reminderTime format rejected
  await assertFails(
    alice.collection("tasks").doc("task_alarm_1").update({
      reminderTime: "99:12",
      updatedAt: pastDate(200),
    })
  );
});

