const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_sroy";
const ADMIN_EMAIL = "sroy22000@gmail.com";
const USER_UID = "advocate_user_1";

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

function adminCtx() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminCtx() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function regularUserCtx() {
  return testEnv.authenticatedContext(USER_UID, {
    email: "advocate@example.com",
    email_verified: true,
  });
}

function sampleSectionPayload(status = "published") {
  const ts = new Date(Date.now() - 2000);
  return {
    actId: "bns_2023",
    actCode: "BNS",
    chapterId: "bns_ch_6",
    sectionNumber: "103",
    sectionOrder: 103,
    titleEn: "Punishment for murder",
    titleBn: "হত্যার শাস্তি",
    bareActText: "(1) Whoever commits murder shall be punished with death or imprisonment for life, and shall also be liable to fine.",
    verificationStatus: "verified",
    status,
    version: 1,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write legal collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("legal_sections").where("status", "==", "published").get());
  await assertFails(db.collection("legal_sections").doc("bns_103").set(sampleSectionPayload()));
});

test("Verified admin can create, update, and verify legal sections; spoofed email is blocked", async () => {
  const adminDb = adminCtx().firestore();
  await assertSucceeds(adminDb.collection("legal_sections").doc("bns_103").set(sampleSectionPayload()));

  // Partial update preserving createdAt
  await assertSucceeds(
    adminDb.collection("legal_sections").doc("bns_103").update({
      titleEn: "Punishment for murder (verified)",
      version: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    adminDb.collection("legal_sections").doc("bns_103").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Spoofed unverified admin email rejected
  const spoofDb = spoofedAdminCtx().firestore();
  await assertFails(spoofDb.collection("legal_sections").doc("bns_104").set(sampleSectionPayload()));

  // Ghost field / @DocumentId 'id' rejected
  await assertFails(
    adminDb.collection("legal_sections").doc("bns_105").set({
      ...sampleSectionPayload(),
      id: "bns_105",
    })
  );
});

test("Regular signed-in user can query published sections only and cannot write or view drafts/audit logs", async () => {
  const adminDb = adminCtx().firestore();
  await assertSucceeds(adminDb.collection("legal_sections").doc("bns_103").set(sampleSectionPayload("published")));
  await assertSucceeds(adminDb.collection("legal_sections").doc("bns_104").set(sampleSectionPayload("draft")));

  const userDb = regularUserCtx().firestore();
  // Aligned filtered query succeeds
  await assertSucceeds(
    userDb.collection("legal_sections").where("status", "==", "published").get()
  );
  // Unfiltered query fails
  await assertFails(userDb.collection("legal_sections").get());
  // Draft read fails
  await assertFails(userDb.collection("legal_sections").doc("bns_104").get());
  // Write fails
  await assertFails(userDb.collection("legal_sections").doc("bns_106").set(sampleSectionPayload()));
  // Audit logs strictly admin-only
  await assertFails(userDb.collection("legal_audit_logs").get());
  // Cannot self-assign admin doc
  await assertFails(userDb.collection("admins").doc(USER_UID).set({ role: "admin" }));
});

test("Admin can create audit log, verification record, and staged import job with progress update", async () => {
  const adminDb = adminCtx().firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    adminDb.collection("legal_audit_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      actorEmail: ADMIN_EMAIL,
      action: "CREATE_SECTION",
      targetCollection: "legal_sections",
      targetId: "bns_103",
      summary: "Created BNS Section 103",
      version: 1,
      createdAt: ts,
    })
  );

  // Audit logs are append-only (update/delete blocked)
  await assertFails(adminDb.collection("legal_audit_logs").doc("log_1").update({ summary: "tampered" }));

  await assertSucceeds(
    adminDb.collection("legal_import_jobs").doc("job_1").set({
      actorUid: ADMIN_UID,
      sourceLabel: "india_code_bns.json",
      actId: "bns_2023",
      totalRecords: 358,
      processedRecords: 100,
      failedRecords: 0,
      jobStatus: "running",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("legal_import_jobs").doc("job_1").update({
      processedRecords: 358,
      jobStatus: "completed",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Future timestamp rejected
  await assertFails(
    adminDb.collection("legal_import_jobs").doc("job_2").set({
      actorUid: ADMIN_UID,
      sourceLabel: "future.json",
      totalRecords: 10,
      processedRecords: 0,
      failedRecords: 0,
      jobStatus: "running",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
