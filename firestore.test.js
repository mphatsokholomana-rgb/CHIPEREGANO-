const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const GROUP_ID = "chiperegano_2026_2027";
const ADMIN_UID = "admin_mphatso";
const ADMIN_TOKEN = { email: "mphatsokholomana@gmail.com", email_verified: true };
const SPOOF_ADMIN_TOKEN = { email: "mphatsokholomana@gmail.com", email_verified: false };
const MEMBER_UID = "member_alice";
const MEMBER_TOKEN = { email: "alice@example.com", email_verified: true };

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("payouts").where("groupId", "==", GROUP_ID).get());
  await assertFails(unauthDb.collection("contributions").where("groupId", "==", GROUP_ID).get());
  await assertFails(unauthDb.collection("members").where("groupId", "==", GROUP_ID).get());
  await assertFails(unauthDb.collection("announcements").where("groupId", "==", GROUP_ID).get());
  await assertFails(unauthDb.collection("users").doc(MEMBER_UID).get());
});

test("Spoofed unverified admin email cannot write admin collections", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", SPOOF_ADMIN_TOKEN).firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("payouts").doc("november").set({
      groupId: GROUP_ID,
      monthId: "november",
      sortOrder: 0,
      shortName: "NOV",
      label: "November 2026",
      pot: 1000000,
      status: "completed",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Verified admin can create and update settings, announcements, members, payouts, and contributions", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, ADMIN_TOKEN).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("group_settings").doc("main").set({
      groupId: GROUP_ID,
      totalMembers: 10,
      duration: "5 months",
      monthlyCollection: 1000000,
      totalPaidOut: 5000000,
      dueDateRule: "Contributions are due 3 days after receiving salary, every month.",
      groupName: "CHIPEREGANO",
      groupSub: "GROUP",
      periodLabel: "NOV 2026 - MAR 2027",
      fullPeriodText: "November 2026 - March 2027",
      slogan: "Together We Achieve",
      specialArrangement: "Special arrangement",
      adminEmail: "mphatsokholomana@gmail.com",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("announcements").doc("current").set({
      groupId: GROUP_ID,
      message: "January contributions open",
      active: true,
      updatedBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("members").doc("member_0").set({
      groupId: GROUP_ID,
      name: "Malizani",
      standardPayAmount: 100000,
      sortOrder: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("payouts").doc("january").set({
      groupId: GROUP_ID,
      monthId: "january",
      sortOrder: 2,
      shortName: "JAN",
      label: "January 2027",
      pot: 1000000,
      status: "current",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("contributions").doc("january_0").set({
      groupId: GROUP_ID,
      monthId: "january",
      sortOrder: 0,
      name: "Malizani",
      payAmount: 100000,
      receiveAmount: 0,
      paid: false,
      paidTo: "Kholomana",
      through: "",
      beneficiary: false,
      remainingStyle: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("contributions").doc("january_0").update({
      paid: true,
      updatedAt: updated,
    })
  );

  // Reject ghost field & future timestamp
  await assertFails(
    adminDb.collection("payouts").doc("february").set({
      groupId: GROUP_ID,
      monthId: "february",
      sortOrder: 3,
      shortName: "FEB",
      label: "February 2027",
      pot: 1000000,
      status: "upcoming",
      ghostField: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    adminDb.collection("contributions").doc("january_0").update({
      paid: false,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Regular member can read group collections with groupId filter and manage own user preference only", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, ADMIN_TOKEN).firestore();
  const created = new Date(Date.now() - 5000);
  await adminDb.collection("payouts").doc("november").set({
    groupId: GROUP_ID,
    monthId: "november",
    sortOrder: 0,
    shortName: "NOV",
    label: "November 2026",
    pot: 1000000,
    status: "completed",
    createdAt: created,
    updatedAt: created,
  });

  const memberDb = testEnv.authenticatedContext(MEMBER_UID, MEMBER_TOKEN).firestore();

  // Filtered queries match Kotlin repositories
  await assertSucceeds(memberDb.collection("payouts").where("groupId", "==", GROUP_ID).get());
  // Unfiltered query fails
  await assertFails(memberDb.collection("payouts").get());
  // Member cannot mutate group data
  await assertFails(memberDb.collection("payouts").doc("november").update({ status: "pending", updatedAt: new Date(Date.now() - 1000) }));

  // Member can manage own user preference
  await assertSucceeds(
    memberDb.collection("users").doc(MEMBER_UID).set({
      userId: MEMBER_UID,
      displayName: "Alice",
      selectedMemberName: "Alice",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(memberDb.collection("users").doc(ADMIN_UID).get());
});

test("Verified admin can write auto-generated chiperegano and chiperegano_months reports while members can only read", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, ADMIN_TOKEN).firestore();
  const memberDb = testEnv.authenticatedContext(MEMBER_UID, MEMBER_TOKEN).firestore();
  const generatedAt = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("chiperegano").doc("summary").set({
      groupId: GROUP_ID,
      totalCollected: 1000000,
      totalExpected: 5000000,
      completedRounds: 1,
      totalRounds: 5,
      currentRoundLabel: "December 2026",
      nextBeneficiaries: "Kholomana (K600,000), Chitungu (K400,000)",
      receivedBeneficiaries: "Nazombe - NOV, Chikoko - NOV, Chitungu - NOV",
      waitingBeneficiaries: "Kholomana (DEC)",
      generatedAt,
    })
  );

  await assertSucceeds(
    adminDb.collection("chiperegano_months").doc("november").set({
      groupId: GROUP_ID,
      monthId: "november",
      label: "November 2026",
      status: "completed",
      pot: 1000000,
      totalExpected: 1000000,
      totalReceived: 1000000,
      totalOutstanding: 0,
      paidCount: 10,
      unpaidCount: 0,
      pct: 100,
      beneficiariesSummary: "Nazombe (K500,000)",
      reportText: "NOVEMBER REPORT",
      generatedAt,
    })
  );

  await assertSucceeds(memberDb.collection("chiperegano").where("groupId", "==", GROUP_ID).get());
  await assertSucceeds(memberDb.collection("chiperegano_months").where("groupId", "==", GROUP_ID).get());
  await assertFails(
    memberDb.collection("chiperegano").doc("summary").update({ totalCollected: 999, generatedAt })
  );
  await assertFails(
    memberDb.collection("chiperegano_months").doc("november").update({ pct: 0, generatedAt })
  );
});

