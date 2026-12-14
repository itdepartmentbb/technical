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
const ADMIN_UID = "admin_789";
const ADMIN_EMAIL = "itdepartmentbba@gmail.com";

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

function buildValidCreatePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    employeeFullName: "أحمد محمد العلي",
    departmentName: "تكنولوجيا المعلومات",
    requestType: "INDIVIDUAL_MISSION",
    requestDate: "2026-12-14",
    startTime: "08:30",
    endTime: "14:00",
    reason: "متابعة صيانة الخوادم",
    notes: "ملاحظة اختبارية",
    status: "PENDING_DEPT_HEAD",
    createdByEmail: "alice@example.com",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user cannot read or write work_requests", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("work_requests").get());
  await assertFails(
    unauthDb
      .collection("work_requests")
      .doc("req_unauth")
      .set(buildValidCreatePayload(ALICE_UID))
  );
});

test("Authenticated owner: valid create, deptHead forward, manager approve, and terminal state lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb.collection("work_requests").doc("req_1");

  // Create request matching Kotlin WorkRequestRepository.submitRequest()
  await assertSucceeds(docRef.set(buildValidCreatePayload(ALICE_UID)));

  // Reject @DocumentId 'id' or ghost field in create payload
  await assertFails(
    aliceDb
      .collection("work_requests")
      .doc("req_ghost")
      .set(buildValidCreatePayload(ALICE_UID, { id: "req_ghost" }))
  );

  // Reject initial status shortcutting (cannot create directly as APPROVED)
  await assertFails(
    aliceDb
      .collection("work_requests")
      .doc("req_shortcut")
      .set(buildValidCreatePayload(ALICE_UID, { status: "APPROVED" }))
  );

  // Reject invalid date or 24h time format
  await assertFails(
    aliceDb
      .collection("work_requests")
      .doc("req_bad_date")
      .set(buildValidCreatePayload(ALICE_UID, { requestDate: "14-12-2026" }))
  );
  await assertFails(
    aliceDb
      .collection("work_requests")
      .doc("req_bad_time")
      .set(buildValidCreatePayload(ALICE_UID, { startTime: "25:00" }))
  );

  // Department head forward to Manager (matching reviewByDeptHead)
  const t1 = new Date(Date.now() - 1000);
  await assertSucceeds(
    docRef.update({
      status: "PENDING_MANAGER",
      deptHeadNote: "موافق ومحال للمدير",
      deptHeadReviewedAt: t1,
      updatedAt: t1,
    })
  );

  // Reject immutable createdAt / userId tampering
  await assertFails(
    docRef.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Manager final approval (matching reviewByManager)
  const t2 = new Date(Date.now() - 500);
  await assertSucceeds(
    docRef.update({
      status: "APPROVED",
      managerNote: "معتمد نهائياً",
      managerReviewedAt: t2,
      updatedAt: t2,
    })
  );

  // Terminal state lock: non-admin cannot mutate APPROVED request
  await assertFails(
    docRef.update({
      status: "REJECTED",
      managerNote: "تراجع غير مصرح",
      managerReviewedAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Cross-user isolation: Bob cannot read, list, update, or delete Alice's request", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("work_requests")
      .doc("alice_req")
      .set(buildValidCreatePayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(bobDb.collection("work_requests").doc("alice_req").get());
  await assertFails(bobDb.collection("work_requests").get());
  await assertFails(
    bobDb.collection("work_requests").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(
    bobDb.collection("work_requests").doc("alice_req").update({
      status: "REJECTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("work_requests").doc("alice_req").delete());

  // Scoped query for Alice succeeds
  await assertSucceeds(
    aliceDb.collection("work_requests").where("userId", "==", ALICE_UID).get()
  );
  // Bob's own scoped query succeeds even if empty
  await assertSucceeds(
    bobDb.collection("work_requests").where("userId", "==", BOB_UID).get()
  );
});

test("Email spoofing test & verified admin organization-wide access", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("work_requests")
      .doc("alice_req")
      .set(buildValidCreatePayload(ALICE_UID));
  });

  // Spoofed unverified email must be denied
  const spoofedDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  await assertFails(spoofedDb.collection("work_requests").get());

  // Verified admin email can list and review all requests
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(adminDb.collection("work_requests").get());
  await assertSucceeds(
    adminDb.collection("work_requests").doc("alice_req").update({
      status: "APPROVED",
      managerNote: "اعتماد الإدارة",
      managerReviewedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
