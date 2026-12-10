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
const ADMIN_UID = "admin_owner";
const ADMIN_EMAIL = "porwalgaurav607@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfile(uid, email = "alice@gmail.com", phoneNumber = "") {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    email,
    phoneNumber,
    displayName: phoneNumber || "Alice",
    photoUrl: "",
    planId: "free",
    unlimitedAccess: false,
    planExpiresAtMillis: 0,
    imagesUsedToday: 0,
    lastImageDate: "2026-12-05",
    lastPaymentId: "",
    lastPaymentAmountInr: 0,
    chatsCount: 0,
    tasksCount: 0,
    notebooksCount: 0,
    imagesCount: 0,
    createdAt: now,
    updatedAt: now,
  };
}

function validGlobalConfig(extra = {}) {
  return {
    customLogoBase64: "",
    chatBackgroundBase64: "",
    chatBackgroundType: "animated_aurora",
    chatBackgroundVideoUrl: "",
    companySupportGmail: "shreejiaitech@gmail.com",
    secondaryAdminEmail: "",
    globalUnlimitedMode: false,
    trendingPhoto1: "",
    trendingPhoto2: "",
    trendingPhoto3: "",
    trendingPhoto4: "",
    trendingTitle1: "Diwali Tech Portrait",
    trendingTitle2: "",
    trendingTitle3: "",
    trendingTitle4: "",
    festivalBannerText: "Happy Diwali from Shree Ji AI!",
    customSpokenGreeting: "Happy Diwali! Welcome to Shree Ji AI.",
    appThemePreset: "cyber_matrix",
    adsEnabled: true,
    imageGenEnabled: true,
    adBannerCode: "<div>banner</div>",
    adInterstitialCode: "<div>interstitial</div>",
    razorpayKeyId: "rzp_test_123",
    razorpayMerchantName: "Shree Ji AI Technology World",
    freeDailyLimit: 5,
    pro7PriceInr: 99,
    pro7DailyLimit: 10,
    pro15PriceInr: 179,
    pro15DailyLimit: 14,
    pro30PriceInr: 299,
    pro30DailyLimit: 20,
    updatedAt: new Date(Date.now() - 2000),
  };
}

function validAdminSecrets() {
  return {
    chatProvider: "gemini_rest",
    chatApiKey: "AIzaTestKey123",
    chatModel: "gemini-2.5-flash",
    chatBaseUrl: "https://api.openai.com/v1",
    imageProvider: "gemini_rest",
    imageApiKey: "AIzaTestImageKey123",
    imageModel: "gemini-2.5-flash-image",
    razorpayKeySecret: "secret_123",
    bankAccountHolder: "Gaurav Porwal",
    bankName: "State Bank of India",
    bankAccountNumber: "123456789012",
    bankIfsc: "SBIN0001234",
    businessUpiId: "shreejiai@upi",
    updatedAt: new Date(Date.now() - 2000),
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot access private data or adminSecrets, only public appConfig/global", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(unauth.collection("appConfig").doc("global").get());
  await assertFails(unauth.collection("appConfig").doc("global").set(validGlobalConfig()));
  await assertFails(unauth.collection("adminSecrets").doc("config").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID)));
});

test("User profile isolation: owner create/update works; cross-user read/list/write fails", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com", email_verified: true }).firestore();

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID)));
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      planId: "pro_7",
      planExpiresAtMillis: Date.now() + 7 * 86400000,
      lastPaymentId: "pay_123",
      lastPaymentAmountInr: 99,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / self-granting unlimitedAccess / immutable createdAt / cross-user access
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      unlimitedAccess: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(alice.collection("users").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: new Date(Date.now() - 1000) }));
});

test("User subcollections: chats, messages, tasks, notebooks, generatedImages are owner-isolated", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Study math",
      priority: "High",
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("notebooks").doc("nb_1").set({
      userId: ALICE_UID,
      title: "Business Plan",
      content: "Launch MVP",
      lastAiOutput: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("chats").doc("chat_1").set({
      userId: ALICE_UID,
      title: "Welcome",
      modeHint: "General",
      lastMessagePreview: "Hello",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("chats").doc("chat_1").collection("messages").doc("msg_1").set({
      userId: ALICE_UID,
      role: "user",
      content: "Hello Shree Ji AI",
      createdAt: now,
    })
  );

  // Bob cannot read or write Alice's data
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("notebooks").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("chats").get());
});

test("Strictly Private Admin Panel: only verified owner Gmail accesses adminSecrets & writes appConfig", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const spoofedAdmin = testEnv.authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  // Normal user & unverified spoofed email cannot write appConfig or touch adminSecrets
  await assertFails(alice.collection("appConfig").doc("global").set(validGlobalConfig()));
  await assertFails(spoofedAdmin.collection("appConfig").doc("global").set(validGlobalConfig()));
  await assertFails(alice.collection("adminSecrets").doc("config").set(validAdminSecrets()));
  await assertFails(spoofedAdmin.collection("adminSecrets").doc("config").set(validAdminSecrets()));

  // Real verified Admin can write both
  await assertSucceeds(realAdmin.collection("appConfig").doc("global").set(validGlobalConfig()));
  await assertSucceeds(realAdmin.collection("adminSecrets").doc("config").set(validAdminSecrets()));
  await assertSucceeds(realAdmin.collection("adminSecrets").doc("config").get());

  // Normal signed-in user can read appConfig/global, NEVER adminSecrets/config
  await assertSucceeds(alice.collection("appConfig").doc("global").get());
  await assertFails(alice.collection("adminSecrets").doc("config").get());

  // Real verified Admin can list user records and update user plans
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID)));
  await assertSucceeds(realAdmin.collection("users").get());
  await assertSucceeds(
    realAdmin.collection("users").doc(ALICE_UID).update({
      planId: "pro_30",
      unlimitedAccess: true,
      planExpiresAtMillis: Date.now() + 30 * 86400000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Phone OTP user can create & read own profile, never access adminSecrets
  const phoneUid = "phone_user_999";
  const phoneCtx = testEnv.authenticatedContext(phoneUid, { phone_number: "+919876543210" }).firestore();
  await assertSucceeds(phoneCtx.collection("users").doc(phoneUid).set(validUserProfile(phoneUid, "", "+919876543210")));
  await assertFails(phoneCtx.collection("adminSecrets").doc("config").get());
  await assertFails(phoneCtx.collection("appConfig").doc("global").set(validGlobalConfig()));

  // Secondary Admin Gmail authorized by Primary Admin gets verified admin access
  const NEW_ADMIN_EMAIL = "shreejiaitech@gmail.com";
  const secAdminCtx = testEnv.authenticatedContext("sec_admin_1", { email: NEW_ADMIN_EMAIL, email_verified: true }).firestore();
  const unverifiedSecCtx = testEnv.authenticatedContext("sec_admin_2", { email: NEW_ADMIN_EMAIL, email_verified: false }).firestore();

  await assertFails(secAdminCtx.collection("adminSecrets").doc("config").get());
  await assertSucceeds(
    realAdmin.collection("appConfig").doc("global").update({
      secondaryAdminEmail: NEW_ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    realAdmin.collection("appConfig").doc("global").update({
      chatBackgroundType: "animated_agg_inferno",
      trendingAnnouncementText: "Nayi Trending Photo Live!",
      trendingAnnouncementVersion: 1,
      newAnimationBannerText: "New Animation Live: Inferno Rage",
      newAnimationVersion: 1,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    realAdmin.collection("adminSecrets").doc("config").update({
      chatProvider: "custom_assistant",
      chatBaseUrl: "https://my-custom-ai.example.com/chat",
      externalBridgeEnabled: true,
      externalBridgeName: "My Video App & Assistant",
      externalWebhookUrl: "https://example.com/shreejiai-hook",
      externalBridgeToken: "sjai_test_token_123456",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertSucceeds(secAdminCtx.collection("adminSecrets").doc("config").get());
  await assertSucceeds(secAdminCtx.collection("users").get());
  await assertFails(unverifiedSecCtx.collection("adminSecrets").doc("config").get());
});
