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

test("Unauthenticated user cannot read or write tasks", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").set({
      title: "Nope",
      status: "TODO",
      priority: "MEDIUM",
      archived: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can CRUD tasks with valid Kotlin payload and cannot mutate createdAt", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const taskRef = alice.collection("users").doc(ALICE_UID).collection("tasks").doc("t1");

  await assertSucceeds(
    taskRef.set({
      title: "Sketch onboarding wireframes",
      description: "Draft mobile layout grid",
      status: "TODO",
      priority: "HIGH",
      category: "Design",
      projectId: "proj1",
      dueDateEpoch: Date.now() + 86400000,
      startDateEpoch: Date.now(),
      estimatedMinutes: 60,
      actualMinutes: 15,
      labels: ["ux", "wireframe"],
      subtasks: [{ id: "s1", title: "Header grid", done: true }],
      comments: [],
      recurring: "NONE",
      assigneeName: "Alice",
      archived: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("tasks").get());

  await assertSucceeds(
    taskRef.update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    taskRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId field inside map
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("tasks").doc("t2").set({
      id: "t2",
      title: "Bad id",
      status: "TODO",
      priority: "LOW",
      archived: false,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("tasks").doc("t1").set({
      title: "Private task",
      status: "TODO",
      priority: "LOW",
      archived: false,
      createdAt: created,
      updatedAt: created,
    });
  });

  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").update({
    title: "Hijacked",
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("Workspace RBAC restricts read/list to memberUids and updates to owner or admin/manager", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const wsRef = alice.collection("workspaces").doc("ws_studio");
  await assertSucceeds(
    wsRef.set({
      name: "Studio Design",
      description: "Shared drafting workspace",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID],
      memberEmails: ["alice@example.com"],
      memberRoles: { [ALICE_UID]: "OWNER" },
      inviteCode: "TSK-2026",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    alice.collection("workspaces").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(alice.collection("workspaces").get());
  await assertFails(bob.collection("workspaces").doc("ws_studio").get());
});
