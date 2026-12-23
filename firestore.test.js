const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_athlete_01";
const BOB_UID = "bob_athlete_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ts(offsetMs = -5000) {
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

// --- Unauthenticated & Cross-User Isolation ---

test("Unauthenticated users are denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = ts();
  await assertFails(db.doc(`users/${ALICE_UID}`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/activities`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/savedRoutes`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/workouts`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/fuelLogs`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/scheduledRuns`).get());
  await assertFails(
    db.doc(`users/${ALICE_UID}/fuelLogs/log_1`).set({
      userId: ALICE_UID,
      dateKey: "2026-12-22",
      category: "WATER",
      label: "Glass",
      amount: 250,
      calories: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Cross-user reads, lists, updates, and deletes are rejected", async () => {
  const now = ts(-10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.doc(`users/${BOB_UID}`).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      weightKg: 75,
      heightCm: 180,
      unitSystem: "METRIC",
      dailyWaterGoalMl: 2500,
      dailyProteinGoalG: 140,
      dailyCalorieBurnGoal: 600,
      remindersEnabled: true,
      createdAt: now,
      updatedAt: now,
    });
    await db.doc(`users/${BOB_UID}/activities/act_bob`).set({
      userId: BOB_UID,
      type: "RUN",
      title: "Morning Tempo",
      distanceMeters: 5200,
      durationSeconds: 1620,
      avgPaceSecPerKm: 311,
      elevationGainMeters: 42,
      caloriesBurned: 380,
      routePoints: [],
      splits: [],
      notes: "",
      syncedToHealth: false,
      startedAtMillis: Date.now() - 3600000,
      createdAt: now,
      updatedAt: now,
    });
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(alice.doc(`users/${BOB_UID}`).get());
  await assertFails(alice.doc(`users/${BOB_UID}/activities/act_bob`).get());
  await assertFails(alice.collection(`users/${BOB_UID}/activities`).get());
  await assertFails(
    alice.doc(`users/${BOB_UID}/activities/act_bob`).update({
      title: "Hijacked",
      updatedAt: ts(),
    })
  );
  await assertFails(alice.doc(`users/${BOB_UID}/activities/act_bob`).delete());
});

// --- User Profile ---

test("Owner can create and partially update profile; invalid payloads and ghost fields fail", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = ts(-10000);

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}`).set({
      userId: ALICE_UID,
      displayName: "Alice Runner",
      email: "alice@example.com",
      weightKg: 62.5,
      heightCm: 168,
      unitSystem: "METRIC",
      dailyWaterGoalMl: 2500,
      dailyProteinGoalG: 120,
      dailyCalorieBurnGoal: 500,
      remindersEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserves immutable fields
  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}`).update({
      dailyWaterGoalMl: 3000,
      unitSystem: "IMPERIAL",
      updatedAt: ts(),
    })
  );

  // List on /users is denied (PII protection)
  await assertFails(alice.collection("users").get());

  // Ghost field rejected
  await assertFails(
    alice.doc(`users/${ALICE_UID}`).update({
      isAdmin: true,
      updatedAt: ts(),
    })
  );

  // Future timestamp rejected
  await assertFails(
    alice.doc(`users/${ALICE_UID}`).update({
      displayName: "Future Alice",
      updatedAt: ts(120000),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    alice.doc(`users/${ALICE_UID}`).update({
      createdAt: ts(-1000),
      updatedAt: ts(),
    })
  );
});

// --- Activities ---

test("Activities: Kotlin-mirrored create, empty list, partial updates, and validation bounds", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = ts(-10000);

  // Empty subcollection list must succeed (no resource.data reference in allow list)
  await assertSucceeds(alice.collection(`users/${ALICE_UID}/activities`).get());

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/activities/run_01`).set({
      userId: ALICE_UID,
      type: "RUN",
      title: "Bridge Loop 5K",
      distanceMeters: 5050,
      durationSeconds: 1520,
      avgPaceSecPerKm: 301,
      elevationGainMeters: 54,
      caloriesBurned: 365,
      routePoints: [{ lat: 37.7749, lng: -122.4194, alt: 12.0, t: 0 }],
      splits: [{ km: 1, sec: 298 }],
      notes: "Crisp morning wind",
      syncedToHealth: false,
      startedAtMillis: Date.now() - 1800000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Sync flag partial update
  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/activities/run_01`).update({
      syncedToHealth: true,
      updatedAt: ts(),
    })
  );

  // Title/notes partial update
  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/activities/run_01`).update({
      title: "Sunrise Bridge 5K",
      notes: "Felt strong",
      updatedAt: ts(),
    })
  );

  // Reject @DocumentId 'id' written into map
  await assertFails(
    alice.doc(`users/${ALICE_UID}/activities/run_bad_id`).set({
      id: "run_bad_id",
      userId: ALICE_UID,
      type: "RUN",
      title: "Bad ID",
      distanceMeters: 1000,
      durationSeconds: 300,
      avgPaceSecPerKm: 300,
      elevationGainMeters: 5,
      caloriesBurned: 80,
      routePoints: [],
      splits: [],
      notes: "",
      syncedToHealth: false,
      startedAtMillis: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject mutating distanceMeters after creation
  await assertFails(
    alice.doc(`users/${ALICE_UID}/activities/run_01`).update({
      distanceMeters: 99999,
      updatedAt: ts(),
    })
  );

  // Reject invalid activity enum
  await assertFails(
    alice.doc(`users/${ALICE_UID}/activities/run_bad_type`).set({
      userId: ALICE_UID,
      type: "SWIM",
      title: "Invalid",
      distanceMeters: 1000,
      durationSeconds: 300,
      avgPaceSecPerKm: 300,
      elevationGainMeters: 0,
      caloriesBurned: 100,
      routePoints: [],
      splits: [],
      notes: "",
      syncedToHealth: false,
      startedAtMillis: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );
});

// --- Saved Routes ---

test("SavedRoutes: create, update, list, and delete succeed for owner", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = ts(-10000);

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/savedRoutes/route_1`).set({
      userId: ALICE_UID,
      name: "Embarcadero Tempo Loop",
      activityType: "RUN",
      distanceKm: 6.4,
      elevationGainM: 48,
      difficulty: "MODERATE",
      terrainType: "Scenic Loop",
      surface: "Paved waterfront",
      summary: "Flat harbor sprint with hill finish.",
      safetyNotes: "Well-lit bike lane separated from traffic.",
      waypoints: [{ lat: 37.7955, lng: -122.3937, alt: 4 }],
      aiSuggested: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/savedRoutes/route_1`).update({
      name: "Bayfront Tempo",
      updatedAt: ts(),
    })
  );

  await assertSucceeds(alice.collection(`users/${ALICE_UID}/savedRoutes`).get());
  await assertSucceeds(alice.doc(`users/${ALICE_UID}/savedRoutes/route_1`).delete());
});

// --- Workouts, Fuel Logs, Scheduled Runs ---

test("Workouts, FuelLogs, and ScheduledRuns enforce schema parity and bounds", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = ts(-10000);

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/workouts/wo_1`).set({
      userId: ALICE_UID,
      title: "Push Power",
      environment: "GYM",
      durationSeconds: 2700,
      caloriesBurned: 290,
      totalVolumeKg: 4200,
      muscleGroupLoad: { Chest: 0.9, Shoulders: 0.7, Triceps: 0.8 },
      exercises: [
        {
          name: "Bench Press",
          muscleGroup: "Chest",
          sets: [{ reps: 8, weightKg: 70, done: true }],
        },
      ],
      syncedToHealth: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/workouts/wo_1`).update({
      syncedToHealth: true,
      updatedAt: ts(),
    })
  );

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/fuelLogs/fuel_1`).set({
      userId: ALICE_UID,
      dateKey: "2026-12-22",
      category: "WATER",
      label: "Hydration Bottle",
      amount: 500,
      calories: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject malformed dateKey
  await assertFails(
    alice.doc(`users/${ALICE_UID}/fuelLogs/fuel_bad`).set({
      userId: ALICE_UID,
      dateKey: "22-12-2026",
      category: "WATER",
      label: "Bad date",
      amount: 250,
      calories: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject zero or negative intake amount
  await assertFails(
    alice.doc(`users/${ALICE_UID}/fuelLogs/fuel_zero`).set({
      userId: ALICE_UID,
      dateKey: "2026-12-22",
      category: "PROTEIN",
      label: "Zero shake",
      amount: 0,
      calories: 120,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/scheduledRuns/sched_1`).set({
      userId: ALICE_UID,
      title: "Track Intervals",
      activityType: "RUN",
      targetDistanceKm: 8.0,
      scheduledTimeMillis: Date.now() + 86400000,
      reminderMinutesBefore: 30,
      calendarAdded: true,
      notificationScheduled: true,
      createdAt: created,
      updatedAt: created,
    })
  );
});

// --- Community Arena: Leaderboard, Challenges, Clubs, Ghost Runs ---

test("Community leaderboard enforces ownership, weekKey format, and score bounds", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const anon = testEnv.unauthenticatedContext().firestore();
  const created = ts(-10000);
  const entryId = `2026-W52_${ALICE_UID}`;

  // Unauthenticated read denied
  await assertFails(anon.collection("leaderboard").get());

  // Alice creates her own weekly entry
  await assertSucceeds(
    alice.doc(`leaderboard/${entryId}`).set({
      userId: ALICE_UID,
      weekKey: "2026-W52",
      displayName: "Alice Runner",
      primaryMode: "RUN",
      score: 640,
      distanceKm: 5.2,
      streakDays: 4,
      activityCount: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob can read leaderboard, but cannot update Alice's entry
  await assertSucceeds(bob.collection("leaderboard").get());
  await assertFails(
    bob.doc(`leaderboard/${entryId}`).update({ score: 99999, updatedAt: ts() })
  );

  // Bob cannot spoof Alice's entry ID
  await assertFails(
    bob.doc(`leaderboard/2026-W52_${ALICE_UID}`).set({
      userId: BOB_UID,
      weekKey: "2026-W52",
      displayName: "Bob",
      primaryMode: "RUN",
      score: 100,
      distanceKm: 1.0,
      streakDays: 1,
      activityCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice updates her own score
  await assertSucceeds(
    alice.doc(`leaderboard/${entryId}`).update({
      score: 980,
      distanceKm: 8.6,
      activityCount: 3,
      updatedAt: ts(),
    })
  );
});

test("Group challenges and private clubs enforce invite codes and additive membership", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = ts(-10000);

  // Challenge create & Bob join
  await assertSucceeds(
    alice.doc("challenges/ch_5k_dash").set({
      title: "5K Sunrise Dash",
      description: "Complete 5 km together this week.",
      activityType: "RUN",
      targetKm: 5.0,
      endsAtMillis: Date.now() + 7 * 86400000,
      creatorUid: ALICE_UID,
      memberUids: [ALICE_UID],
      memberNames: { [ALICE_UID]: "Alice" },
      memberProgressKm: { [ALICE_UID]: 2.0 },
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    bob.doc("challenges/ch_5k_dash").update({
      memberUids: [ALICE_UID, BOB_UID],
      memberNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      memberProgressKm: { [ALICE_UID]: 2.0, [BOB_UID]: 0.0 },
      updatedAt: ts(),
    })
  );

  // Cannot drop existing members
  await assertFails(
    bob.doc("challenges/ch_5k_dash").update({
      memberUids: [BOB_UID],
      updatedAt: ts(),
    })
  );

  // Club create with 6-char uppercase code
  await assertSucceeds(
    alice.doc("clubs/RUN777").set({
      code: "RUN777",
      name: "Night Owls RC",
      description: "Evening city tempo crew.",
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID],
      memberNames: { [ALICE_UID]: "Alice" },
      createdAt: created,
      updatedAt: created,
    })
  );

  // Invalid lowercase club code fails
  await assertFails(
    alice.doc("clubs/run777").set({
      code: "run777",
      name: "Bad Code",
      description: "",
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID],
      memberNames: { [ALICE_UID]: "Alice" },
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob can look up by exact code and join
  await assertSucceeds(bob.doc("clubs/RUN777").get());
  await assertSucceeds(
    bob.doc("clubs/RUN777").update({
      memberUids: [ALICE_UID, BOB_UID],
      memberNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      updatedAt: ts(),
    })
  );

  // Ghost run create, read by Bob, immutable update denied
  await assertSucceeds(
    alice.doc("ghostRuns/ghost_1").set({
      userId: ALICE_UID,
      displayName: "Alice",
      title: "Park Loop Tempo",
      activityType: "RUN",
      distanceKm: 5.0,
      durationSeconds: 1500,
      avgPaceSecPerKm: 300,
      elevationGainM: 42,
      splitPaceSecs: [295, 302, 301, 298, 304],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(bob.collection("ghostRuns").get());
  await assertFails(
    alice.doc("ghostRuns/ghost_1").update({ avgPaceSecPerKm: 200, updatedAt: ts() })
  );
});

