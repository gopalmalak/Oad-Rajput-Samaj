const { describe, it, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");

const PROJECT_ID = "oad-rajput-samaj-84053";

let testEnv;

function pastDate() {
  return new Date(Date.now() - 5000);
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: fs.readFileSync("firestore.rules", "utf8"),
      host: "127.0.0.1",
      port: 8085,
    },
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

describe("Oad Rajput Samaj — Zero-Trust Firestore Rules Suite", () => {
  it("denies all unauthenticated reads and writes", async () => {
    const anonDb = testEnv.unauthenticatedContext().firestore();
    const now = pastDate();

    await assertFails(anonDb.collection("users").doc("u1").get());
    await assertFails(anonDb.collection("members").where("visibility", "==", "PUBLIC").get());
    await assertFails(anonDb.collection("posts").where("visibility", "==", "PUBLIC").get());
    await assertFails(anonDb.collection("admin_config").doc("maintenance").get());
    await assertFails(
      anonDb.collection("posts").doc("p1").set({
        ownerUid: "u1",
        visibility: "PUBLIC",
        authorName: "Anon",
        captionHindi: "Test",
        likesCount: 0,
        createdAt: now,
        updatedAt: now,
      })
    );
  });

  it("enforces strict PII isolation and anti-escalation on /users/{uid}", async () => {
    const aliceDb = testEnv
      .authenticatedContext("alice", { email: "alice@example.com", email_verified: true })
      .firestore();
    const bobDb = testEnv
      .authenticatedContext("bob", { email: "bob@example.com", email_verified: true })
      .firestore();
    const now = pastDate();

    await assertSucceeds(
      aliceDb.collection("users").doc("alice").set({
        uid: "alice",
        fullName: "कुंवर एलिस सिंह",
        gender: "MALE",
        email: "alice@example.com",
        phone: "+919800000001",
        district: "जयपुर",
        createdAt: now,
        updatedAt: now,
      })
    );

    await assertSucceeds(aliceDb.collection("users").doc("alice").get());
    await assertSucceeds(bobDb.collection("users").doc("alice").get());
    await assertFails(
      bobDb.collection("users").doc("alice").update({
        fullName: "Tampered Name",
        updatedAt: now,
      })
    );
    await assertFails(bobDb.collection("users").doc("alice").delete());

    // Anti-escalation: user cannot set adminRole
    await assertFails(
      aliceDb.collection("users").doc("alice").set({
        uid: "alice",
        fullName: "कुंवर एलिस सिंह",
        adminRole: "SUPER_ADMIN",
        createdAt: now,
        updatedAt: now,
      })
    );

    // Account deletion by owner succeeds
    await assertSucceeds(aliceDb.collection("users").doc("alice").delete());
  });

  it("enforces /members directory public query parity and blocks PII email field", async () => {
    const aliceDb = testEnv.authenticatedContext("alice").firestore();
    const bobDb = testEnv.authenticatedContext("bob").firestore();
    const now = pastDate();

    // Reject if email PII is written to public directory
    await assertFails(
      aliceDb.collection("members").doc("alice").set({
        ownerUid: "alice",
        visibility: "PUBLIC",
        fullName: "ठाकुर एलिस",
        email: "leak@example.com",
        createdAt: now,
        updatedAt: now,
      })
    );

    // Valid public member entry with gender succeeds
    await assertSucceeds(
      aliceDb.collection("members").doc("alice").set({
        ownerUid: "alice",
        visibility: "PUBLIC",
        fullName: "ठाकुर एलिस",
        gender: "MALE",
        district: "जयपुर",
        createdAt: now,
        updatedAt: now,
      })
    );

    // Public directory query succeeds
    await assertSucceeds(bobDb.collection("members").where("visibility", "==", "PUBLIC").get());

    // Non-owner delete fails
    await assertFails(bobDb.collection("members").doc("alice").delete());
  });

  it("allows signed-in users to create posts, like/comment on others, and restricts delete to owner/admin", async () => {
    const aliceDb = testEnv.authenticatedContext("alice").firestore();
    const bobDb = testEnv.authenticatedContext("bob").firestore();
    const adminDb = testEnv
      .authenticatedContext("6H9FiZlPbmd6PTg3RrJ54hljcSC2", {
        email: "GopalMalak71@gmail.com",
        email_verified: true,
      })
      .firestore();
    const now = pastDate();

    await assertSucceeds(
      aliceDb.collection("posts").doc("post_1").set({
        ownerUid: "alice",
        visibility: "PUBLIC",
        authorName: "ठाकुर एलिस",
        captionHindi: "जय माता जसमा ओडन",
        likesCount: 0,
        likedByUids: [],
        comments: [],
        createdAt: now,
        updatedAt: now,
      })
    );

    await assertSucceeds(bobDb.collection("posts").where("visibility", "==", "PUBLIC").get());

    await assertSucceeds(
      bobDb.collection("posts").doc("post_1").update({
        likesCount: 1,
        likedByUids: ["bob"],
        updatedAt: pastDate(),
      })
    );

    await assertFails(
      bobDb.collection("posts").doc("post_1").update({
        captionHindi: "Tampered caption",
        updatedAt: pastDate(),
      })
    );
    await assertFails(bobDb.collection("posts").doc("post_1").delete());

    // Super Admin can moderate/delete
    await assertSucceeds(adminDb.collection("posts").doc("post_1").delete());
  });

  it("enforces user-scoped isolation on /donation_receipts and /dharmashala_bookings", async () => {
    const aliceDb = testEnv.authenticatedContext("alice").firestore();
    const bobDb = testEnv.authenticatedContext("bob").firestore();
    const now = pastDate();

    await assertSucceeds(
      aliceDb.collection("donation_receipts").doc("rcpt_1").set({
        userId: "alice",
        refId: "OAD-RCPT-2026-1001",
        amountInr: 1100,
        createdAt: now,
      })
    );

    await assertSucceeds(
      aliceDb.collection("dharmashala_bookings").doc("bk_1").set({
        userId: "alice",
        refId: "BK-OAD-1001",
        bhavanName: "पाटन धाम धर्मशाला",
        createdAt: now,
      })
    );

    await assertSucceeds(
      aliceDb.collection("donation_receipts").where("userId", "==", "alice").get()
    );
    await assertSucceeds(
      aliceDb.collection("dharmashala_bookings").where("userId", "==", "alice").get()
    );

    await assertFails(bobDb.collection("donation_receipts").doc("rcpt_1").get());
    await assertFails(bobDb.collection("dharmashala_bookings").doc("bk_1").get());
  });

  it("enforces participant-only access on private /chat_rooms and messages", async () => {
    const aliceDb = testEnv.authenticatedContext("alice").firestore();
    const bobDb = testEnv.authenticatedContext("bob").firestore();
    const eveDb = testEnv.authenticatedContext("eve").firestore();
    const now = pastDate();

    await assertSucceeds(
      aliceDb.collection("chat_rooms").doc("dm_alice_bob").set({
        chatId: "dm_alice_bob",
        type: "DIRECT_MESSAGE",
        title: "बॉब",
        isGroup: false,
        participantUids: ["alice", "bob"],
        createdAt: now,
        updatedAt: now,
      })
    );

    await assertSucceeds(
      aliceDb
        .collection("chat_rooms")
        .doc("dm_alice_bob")
        .collection("messages")
        .doc("m1")
        .set({
          senderId: "alice",
          senderName: "एलिस",
          text: "जय माता जसमा!",
          mediaType: "TEXT",
          mediaUrl: "",
          createdAt: now,
        })
    );
    // Image message without text caption succeeds
    await assertSucceeds(
      aliceDb
        .collection("chat_rooms")
        .doc("dm_alice_bob")
        .collection("messages")
        .doc("m_img")
        .set({
          senderId: "alice",
          senderName: "एलिस",
          text: "",
          mediaType: "IMAGE",
          mediaUrl: "https://firebasestorage.googleapis.com/v0/b/demo/o/photo.jpg",
          createdAt: now,
        })
    );
    // Video message with caption succeeds
    await assertSucceeds(
      bobDb
        .collection("chat_rooms")
        .doc("dm_alice_bob")
        .collection("messages")
        .doc("m_vid")
        .set({
          senderId: "bob",
          senderName: "बॉब",
          text: "समाज कार्यक्रम वीडियो",
          mediaType: "VIDEO",
          mediaUrl: "https://firebasestorage.googleapis.com/v0/b/demo/o/clip.mp4",
          createdAt: now,
        })
    );
    // Empty message with no text and no mediaUrl fails
    await assertFails(
      aliceDb
        .collection("chat_rooms")
        .doc("dm_alice_bob")
        .collection("messages")
        .doc("m_empty")
        .set({
          senderId: "alice",
          senderName: "एलिस",
          text: "",
          mediaType: "TEXT",
          mediaUrl: "",
          createdAt: now,
        })
    );
    await assertSucceeds(
      bobDb
        .collection("chat_rooms")
        .doc("dm_alice_bob")
        .collection("messages")
        .doc("m1")
        .get()
    );

    // Non-participant Eve is denied
    await assertFails(eveDb.collection("chat_rooms").doc("dm_alice_bob").get());
    await assertFails(
      eveDb
        .collection("chat_rooms")
        .doc("dm_alice_bob")
        .collection("messages")
        .doc("m1")
        .get()
    );
    await assertFails(
      eveDb
        .collection("chat_rooms")
        .doc("dm_alice_bob")
        .collection("messages")
        .doc("m2")
        .set({
          senderId: "eve",
          senderName: "ईव",
          text: "Intruder",
          createdAt: now,
        })
    );
  });

  it("restricts admin_config, announcements, sub_admins, and audit_logs to verified Admins", async () => {
    const regularDb = testEnv
      .authenticatedContext("regular_user", {
        email: "user@example.com",
        email_verified: true,
      })
      .firestore();
    const unverifiedAdminDb = testEnv
      .authenticatedContext("fake_admin", {
        email: "GopalMalak71@gmail.com",
        email_verified: false,
      })
      .firestore();
    const superAdminDb = testEnv
      .authenticatedContext("6H9FiZlPbmd6PTg3RrJ54hljcSC2", {
        email: "GopalMalak71@gmail.com",
        email_verified: true,
      })
      .firestore();
    const now = pastDate();

    await assertFails(regularDb.collection("admin_config").doc("super_admin").get());
    await assertFails(unverifiedAdminDb.collection("admin_config").doc("super_admin").get());
    await assertFails(
      regularDb.collection("admin_config").doc("maintenance").set({
        isMaintenanceModeEnabled: true,
        updatedAt: now,
      })
    );
    await assertFails(
      regularDb.collection("announcements").doc("ann_1").set({
        ownerUid: "regular_user",
        visibility: "PUBLIC",
        headlineHindi: "Unauthorized",
        messageHindi: "Blocked",
        isActive: true,
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertFails(regularDb.collection("sub_admins").get());
    await assertFails(regularDb.collection("audit_logs").get());

    // Regular user CANNOT read admin_config anymore (strict Super Admin only); can still submit UGC report
    await assertFails(regularDb.collection("admin_config").doc("maintenance").get());
    await assertSucceeds(
      regularDb.collection("moderation_queue").doc("rep_1").set({
        reporterUid: "regular_user",
        targetType: "POST",
        targetId: "post_1",
        reasonHindi: "Spam",
        createdAt: now,
      })
    );
    await assertFails(regularDb.collection("moderation_queue").get());

    // Verified Super Admin succeeds
    await assertSucceeds(superAdminDb.collection("admin_config").doc("super_admin").get());
    await assertSucceeds(
      superAdminDb.collection("admin_config").doc("maintenance").set({
        isMaintenanceModeEnabled: false,
        maintenanceNoticeHindi: "Live",
        updatedAt: now,
      })
    );
    await assertSucceeds(
      superAdminDb.collection("announcements").doc("ann_1").set({
        ownerUid: "6H9FiZlPbmd6PTg3RrJ54hljcSC2",
        visibility: "PUBLIC",
        headlineHindi: "माता जसमा जयंती महोत्सव",
        messageHindi: "सभी समाज बंधु सादर आमंत्रित हैं।",
        isActive: true,
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertSucceeds(
      superAdminDb.collection("sub_admins").doc("coord_1").set({
        leaderNameHindi: "प्रदेश प्रभारी",
        stateHindi: "राजस्थान",
        isActive: true,
        createdAt: now,
      })
    );
    await assertSucceeds(
      superAdminDb.collection("audit_logs").doc("aud_1").set({
        actorNameHindi: "मुख्य प्रशासक",
        actionSummaryHindi: "घोषणा प्रकाशित",
        createdAt: now,
      })
    );
    // Audit logs are immutable even for admins
    await assertFails(superAdminDb.collection("audit_logs").doc("aud_1").delete());
  });

  it("supports WebRTC call signaling, live GPS location, FCM token, and social mediaType", async () => {
    const aliceDb = testEnv.authenticatedContext("alice").firestore();
    const bobDb = testEnv.authenticatedContext("bob").firestore();
    const now = pastDate();

    // User profile with FCM token and live GPS location succeeds
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").set({
        uid: "alice",
        fullName: "ठाकुर एलिस",
        fcmToken: "fcm_token_sample_123456",
        latitude: 26.9124,
        longitude: 75.7873,
        liveLocationLabel: "जयपुर, राजस्थान",
        createdAt: now,
        updatedAt: now,
      })
    );

    // Public member entry with liveLocationLabel succeeds
    await assertSucceeds(
      aliceDb.collection("members").doc("alice").set({
        ownerUid: "alice",
        visibility: "PUBLIC",
        fullName: "ठाकुर एलिस",
        latitude: 26.9124,
        longitude: 75.7873,
        liveLocationLabel: "जयपुर, राजस्थान",
        createdAt: now,
        updatedAt: now,
      })
    );

    // Video reel and image story with valid mediaType succeed; invalid mediaType fails
    await assertSucceeds(
      aliceDb.collection("reels").doc("reel_vid_1").set({
        ownerUid: "alice",
        visibility: "PUBLIC",
        authorName: "ठाकुर एलिस",
        reelTitleHindi: "समाज कार्यक्रम वीडियो",
        mediaUrl: "https://firebasestorage.googleapis.com/v0/b/demo/o/reel.mp4",
        mediaType: "VIDEO",
        likesCount: 0,
        viewsCount: 1,
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertFails(
      aliceDb.collection("stories").doc("story_bad_1").set({
        ownerUid: "alice",
        visibility: "PUBLIC",
        authorName: "ठाकुर एलिस",
        titleHindi: "अवैध प्रकार",
        mediaType: "EXECUTABLE",
        viewsCount: 1,
        createdAt: now,
      })
    );

    // Create 1-on-1 call and exchange WebRTC SDP/ICE signals securely
    await assertSucceeds(
      aliceDb.collection("calls").doc("call_webrtc_1").set({
        callId: "call_webrtc_1",
        roomId: "dm_alice_bob",
        isGroupCall: false,
        callType: "VIDEO",
        callerUid: "alice",
        callerName: "एलिस",
        calleeUid: "bob",
        calleeName: "बॉब",
        participantUids: ["alice", "bob"],
        activeParticipantUids: ["alice"],
        status: "RINGING",
        createdAt: now,
        updatedAt: now,
      })
    );

    await assertSucceeds(
      aliceDb
        .collection("calls")
        .doc("call_webrtc_1")
        .collection("signals")
        .doc("sig_offer_1")
        .set({
          senderUid: "alice",
          senderName: "एलिस",
          targetUid: "bob",
          type: "OFFER",
          payload: "v=0\r\no=- 12345 2 IN IP4 127.0.0.1",
          createdAt: now,
        })
    );

    // Spoofed senderUid inside signal fails
    await assertFails(
      bobDb
        .collection("calls")
        .doc("call_webrtc_1")
        .collection("signals")
        .doc("sig_spoof")
        .set({
          senderUid: "alice",
          targetUid: "bob",
          type: "ANSWER",
          payload: "spoofed",
          createdAt: now,
        })
    );

    // Legitimate callee signal succeeds & caller can read it
    await assertSucceeds(
      bobDb
        .collection("calls")
        .doc("call_webrtc_1")
        .collection("signals")
        .doc("sig_answer_1")
        .set({
          senderUid: "bob",
          senderName: "बॉब",
          targetUid: "alice",
          type: "ANSWER",
          payload: "v=0\r\no=- 67890 2 IN IP4 127.0.0.1",
          createdAt: now,
        })
    );
    await assertSucceeds(
      aliceDb
        .collection("calls")
        .doc("call_webrtc_1")
        .collection("signals")
        .get()
    );
  });

  it("enforces strict one-time gender lock on /users & /members and Super Admin approval on /gender_change_requests", async () => {
    const aliceDb = testEnv.authenticatedContext("alice").firestore();
    const bobDb = testEnv.authenticatedContext("bob").firestore();
    const superAdminDb = testEnv
      .authenticatedContext("6H9FiZlPbmd6PTg3RrJ54hljcSC2", {
        email: "GopalMalak71@gmail.com",
        email_verified: true,
      })
      .firestore();
    const now = pastDate();

    // 1. First-time gender save on /users and /members succeeds
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").set({
        uid: "alice",
        fullName: "ठाकुर एलिस",
        gender: "MALE",
        genderLocked: true,
        district: "जयपुर",
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertSucceeds(
      aliceDb.collection("members").doc("alice").set({
        ownerUid: "alice",
        visibility: "PUBLIC",
        fullName: "ठाकुर एलिस",
        gender: "MALE",
        genderLocked: true,
        district: "जयपुर",
        createdAt: now,
        updatedAt: now,
      })
    );

    // 2. Owner can update non-gender fields while preserving locked gender
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").update({
        district: "जोधपुर",
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      aliceDb.collection("members").doc("alice").update({
        district: "जोधपुर",
        updatedAt: pastDate(),
      })
    );

    // 3. Owner is BLOCKED from changing locked gender directly on /users or /members
    await assertFails(
      aliceDb.collection("users").doc("alice").update({
        gender: "FEMALE",
        updatedAt: pastDate(),
      })
    );
    await assertFails(
      aliceDb.collection("members").doc("alice").update({
        gender: "FEMALE",
        updatedAt: pastDate(),
      })
    );

    // 4. Forged APPROVED gender change request or same-gender request fails
    await assertFails(
      aliceDb.collection("gender_change_requests").doc("gcr_forged").set({
        userId: "alice",
        userName: "ठाकुर एलिस",
        currentGender: "MALE",
        requestedGender: "FEMALE",
        reason: "गलती से चयन",
        status: "APPROVED",
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertFails(
      aliceDb.collection("gender_change_requests").doc("gcr_same").set({
        userId: "alice",
        userName: "ठाकुर एलिस",
        currentGender: "MALE",
        requestedGender: "MALE",
        reason: "अवैध",
        status: "PENDING",
        createdAt: now,
        updatedAt: now,
      })
    );

    // 5. Valid PENDING gender change request by owner succeeds; other users cannot read it
    await assertSucceeds(
      aliceDb.collection("gender_change_requests").doc("gcr_alice_1").set({
        userId: "alice",
        userName: "ठाकुर एलिस",
        userLocation: "जोधपुर, राजस्थान",
        userPhone: "+919800000001",
        currentGender: "MALE",
        requestedGender: "FEMALE",
        reason: "प्रोफाइल बनाते समय गलती से गलत जेंडर चुना गया था।",
        status: "PENDING",
        createdAtMillis: Date.now(),
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertSucceeds(
      aliceDb.collection("gender_change_requests").where("userId", "==", "alice").get()
    );
    await assertFails(
      bobDb.collection("gender_change_requests").doc("gcr_alice_1").get()
    );
    // Owner cannot self-approve their own request
    await assertFails(
      aliceDb.collection("gender_change_requests").doc("gcr_alice_1").update({
        status: "APPROVED",
        updatedAt: pastDate(),
      })
    );

    // 6. Verified Super Admin can list/approve request AND update target user's locked gender
    await assertSucceeds(
      superAdminDb.collection("gender_change_requests").get()
    );
    await assertSucceeds(
      superAdminDb.collection("gender_change_requests").doc("gcr_alice_1").update({
        status: "APPROVED",
        reviewedByUid: "6H9FiZlPbmd6PTg3RrJ54hljcSC2",
        reviewNote: "सत्यापित व स्वीकृत",
        reviewedAtMillis: Date.now(),
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      superAdminDb.collection("users").doc("alice").update({
        gender: "FEMALE",
        genderLocked: true,
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      superAdminDb.collection("members").doc("alice").update({
        gender: "FEMALE",
        genderLocked: true,
        updatedAt: pastDate(),
      })
    );
  });

  it("blocks unauthorized post/reel/story mutations, comment wiping, chat hijacking, and call signal snooping", async () => {
    const aliceDb = testEnv.authenticatedContext("alice").firestore();
    const bobDb = testEnv.authenticatedContext("bob").firestore();
    const eveDb = testEnv.authenticatedContext("eve").firestore();
    const superAdminDb = testEnv
      .authenticatedContext("6H9FiZlPbmd6PTg3RrJ54hljcSC2", {
        email: "GopalMalak71@gmail.com",
        email_verified: true,
      })
      .firestore();
    const now = pastDate();

    // 1. Alice creates a post with creative overlay and an initial comment
    await assertSucceeds(
      aliceDb.collection("posts").doc("post_sec_1").set({
        ownerUid: "alice",
        visibility: "PUBLIC",
        authorName: "ठाकुर एलिस",
        captionHindi: "ओड राजपूत समाज संदेश",
        mediaFilterId: "WARM",
        overlayText: "जय माता जसमा",
        overlayEmoji: "🙏",
        likesCount: 1,
        comments: [{ id: "c1", authorId: "alice", text: "पहली टिप्पणी" }],
        createdAt: now,
        updatedAt: now,
      })
    );

    // Non-owner Bob can append a comment
    await assertSucceeds(
      bobDb.collection("posts").doc("post_sec_1").update({
        comments: [
          { id: "c1", authorId: "alice", text: "पहली टिप्पणी" },
          { id: "c2", authorId: "bob", text: "बहुत सुंदर!" },
        ],
        updatedAt: pastDate(),
      })
    );

    // Non-owner Bob is BLOCKED from wiping/deleting existing comments
    await assertFails(
      bobDb.collection("posts").doc("post_sec_1").update({
        comments: [],
        updatedAt: pastDate(),
      })
    );

    // Non-owner Bob is BLOCKED from editing caption or deleting Alice's post
    await assertFails(
      bobDb.collection("posts").doc("post_sec_1").update({
        captionHindi: "Hacked caption",
        updatedAt: pastDate(),
      })
    );
    await assertFails(bobDb.collection("posts").doc("post_sec_1").delete());

    // Verified Super Admin CAN delete Alice's post
    await assertSucceeds(superAdminDb.collection("posts").doc("post_sec_1").delete());

    // 2. Non-owner Bob cannot edit or delete Alice's story
    await assertSucceeds(
      aliceDb.collection("stories").doc("story_sec_1").set({
        ownerUid: "alice",
        visibility: "PUBLIC",
        authorName: "ठाकुर एलिस",
        titleHindi: "आज की स्टोरी",
        audioTrackName: "राजपूती गीत",
        viewsCount: 1,
        createdAt: now,
      })
    );
    await assertFails(
      bobDb.collection("stories").doc("story_sec_1").update({
        titleHindi: "Tampered story",
      })
    );
    await assertFails(bobDb.collection("stories").doc("story_sec_1").delete());

    // 3. Non-admin cannot hijack/rename a community group chat room, while updating lastMessageText succeeds
    await assertSucceeds(
      aliceDb.collection("chat_rooms").doc("grp_sec_1").set({
        chatId: "grp_sec_1",
        type: "REGIONAL_GROUP",
        title: "राजस्थान प्रदेश ग्रुप",
        isGroup: true,
        participantUids: ["alice"],
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertFails(
      bobDb.collection("chat_rooms").doc("grp_sec_1").update({
        title: "Hijacked Group Name",
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      bobDb.collection("chat_rooms").doc("grp_sec_1").update({
        participantUids: ["alice", "bob"],
        memberCount: 2,
        lastMessageText: "नमस्कार सभी को!",
        updatedAt: pastDate(),
      })
    );

    // 4. Non-participant Eve is BLOCKED from reading or injecting private 1-on-1 call signals/candidates
    await assertSucceeds(
      aliceDb.collection("calls").doc("call_priv_1").set({
        callId: "call_priv_1",
        roomId: "dm_alice_bob",
        isGroupCall: false,
        callType: "AUDIO",
        callerUid: "alice",
        calleeUid: "bob",
        participantUids: ["alice", "bob"],
        status: "RINGING",
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertSucceeds(
      aliceDb
        .collection("calls")
        .doc("call_priv_1")
        .collection("signals")
        .doc("sig_1")
        .set({
          senderUid: "alice",
          targetUid: "bob",
          type: "OFFER",
          payload: "v=0",
          createdAt: now,
        })
    );
    await assertFails(
      eveDb.collection("calls").doc("call_priv_1").collection("signals").get()
    );
    await assertFails(
      eveDb
        .collection("calls")
        .doc("call_priv_1")
        .collection("candidates")
        .doc("cand_eve")
        .set({
          senderUid: "eve",
          candidate: "spoof",
          createdAt: now,
        })
    );
  });

  it("enforces Super Admin Blue Tick plan control, blocks self-granting, and allows verified activation", async () => {
    const aliceDb = testEnv.authenticatedContext("alice").firestore();
    const superAdminDb = testEnv
      .authenticatedContext("6H9FiZlPbmd6PTg3RrJ54hljcSC2", {
        email: "GopalMalak71@gmail.com",
        email_verified: true,
      })
      .firestore();
    const now = pastDate();
    const startMs = Date.now();
    const expiryMs = startMs + 30 * 24 * 60 * 60 * 1000;

    // Regular user CANNOT create a Blue Tick plan
    await assertFails(
      aliceDb.collection("blue_tick_plans").doc("plan_hack").set({
        id: "plan_hack",
        name: "Free Hack",
        durationDays: 365,
        priceInr: 0,
        googlePlayProductId: "blue_tick_1y",
        isActive: true,
        createdAt: now,
        updatedAt: now,
      })
    );

    // Super Admin creates Blue Tick plan and all signed-in users can read it
    await assertSucceeds(
      superAdminDb.collection("blue_tick_plans").doc("plan_1m").set({
        id: "plan_1m",
        name: "1 Month Blue Tick",
        durationDays: 30,
        priceInr: 99,
        googlePlayProductId: "oad_blue_tick_1m",
        isActive: true,
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertSucceeds(aliceDb.collection("blue_tick_plans").get());

    // Create Alice's base profile and directory entry
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").set({
        uid: "alice",
        fullName: "ठाकुर एलिस",
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertSucceeds(
      aliceDb.collection("members").doc("alice").set({
        ownerUid: "alice",
        visibility: "PUBLIC",
        fullName: "ठाकुर एलिस",
        createdAt: now,
        updatedAt: now,
      })
    );

    // Self-granting Blue Tick without verification record fails
    await assertFails(
      aliceDb.collection("users").doc("alice").update({
        hasBlueTick: true,
        blueTickPlanId: "plan_1m",
        blueTickDurationDays: 30,
        blueTickExpiryAtMillis: expiryMs,
        updatedAt: pastDate(),
      })
    );

    // Verified Play Billing purchase ledger + activation succeeds
    await assertSucceeds(
      aliceDb.collection("blue_tick_verifications").doc("ver_alice_1").set({
        userId: "alice",
        planId: "plan_1m",
        planName: "1 Month Blue Tick",
        durationDays: 30,
        productId: "oad_blue_tick_1m",
        orderId: "GPA.3311-2222-3333-44444",
        purchaseToken: "tok_sample_verified_token_12345",
        verifiedSource: "PLAY_BILLING",
        status: "VERIFIED",
        startAtMillis: startMs,
        expiryAtMillis: expiryMs,
        createdAt: now,
      })
    );
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").update({
        hasBlueTick: true,
        blueTickPlanId: "plan_1m",
        blueTickPlanName: "1 Month Blue Tick",
        blueTickDurationDays: 30,
        blueTickStartAtMillis: startMs,
        blueTickExpiryAtMillis: expiryMs,
        blueTickGrantedBy: "PLAY_BILLING",
        blueTickVerificationId: "ver_alice_1",
        updatedAt: pastDate(),
      })
    );

    // Super Admin can directly revoke Blue Tick
    await assertSucceeds(
      superAdminDb.collection("users").doc("alice").update({
        hasBlueTick: false,
        blueTickPlanId: "",
        blueTickPlanName: "",
        blueTickDurationDays: 0,
        blueTickStartAtMillis: 0,
        blueTickExpiryAtMillis: 0,
        blueTickGrantedBy: "SUPER_ADMIN_REVOKE",
        updatedAt: pastDate(),
      })
    );
  });

  it("allows owner presence/GPS/FCM/referral/device updates and verified admin moderation on /users/{userId}", async () => {
    const aliceDb = testEnv.authenticatedContext("alice").firestore();
    const bobDb = testEnv.authenticatedContext("bob").firestore();
    const eveDb = testEnv.authenticatedContext("eve").firestore();
    const subAdminDb = testEnv.authenticatedContext("subadmin_1").firestore();
    const now = pastDate();

    // Seed /users/alice, /users/bob, and verified admin /admins/subadmin_1 via security-rules-disabled context
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const adminFs = ctx.firestore();
      await adminFs.collection("admins").doc("subadmin_1").set({
        uid: "subadmin_1",
        role: "STATE_ADMIN",
        isActive: true,
      });
    });

    await assertSucceeds(
      aliceDb.collection("users").doc("alice").set({
        uid: "alice",
        fullName: "कुंवर एलिस सिंह",
        createdAt: now,
        updatedAt: now,
      })
    );
    await assertSucceeds(
      bobDb.collection("users").doc("bob").set({
        uid: "bob",
        fullName: "बॉब सिंह",
        createdAt: now,
        updatedAt: now,
      })
    );

    // 1. Owner presence (isOnline, lastSeen), FCM token, GPS & pro-page config succeed
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").update({
        isOnline: true,
        lastSeen: Date.now(),
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").update({
        fcmToken: "sample_fcm_tok_987",
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").update({
        latitude: 26.9124,
        longitude: 75.7873,
        locationUpdatedAt: pastDate(),
        locationUpdatedAtMillis: Date.now(),
        liveLocationLabel: "जयपुर",
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").update({
        publishAsProfessionalPage: true,
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").update({
        registeredAndroidId: "android_dev_001",
        updatedAt: pastDate(),
      })
    );

    // 2. Owner referral linking + Stage 1/2 referrer reward crediting
    await assertSucceeds(
      bobDb.collection("users").doc("bob").update({
        referredByCode: "OAD12345",
        referredByUid: "alice",
        deviceIdHash: "dev_hash_bob",
        activeDates: ["2026-12-26"],
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      bobDb.collection("referrals").doc("bob").set({
        referredUid: "bob",
        referrerUid: "alice",
        referralCodeUsed: "OAD12345",
        deviceIdHash: "dev_hash_bob",
        createdAtMillis: Date.now(),
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      bobDb.collection("users").doc("bob").update({
        profileCompletedRewarded: true,
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      bobDb.collection("users").doc("alice").update({
        referralWalletBalance: 5,
        referralTotalEarnedInr: 5,
        updatedAt: pastDate(),
      })
    );

    // Unlinked Eve CANNOT inflate Alice's referralWalletBalance
    await assertFails(
      eveDb.collection("users").doc("alice").update({
        referralWalletBalance: 500,
        referralTotalEarnedInr: 500,
        updatedAt: pastDate(),
      })
    );

    // 3. Verified Admin can verify & toggle referral block; regular user Bob cannot
    await assertFails(
      bobDb.collection("users").doc("alice").update({
        samajVerified: true,
        isVerified: true,
        isVerifiedMember: true,
        verificationStatus: "VERIFIED",
        updatedAt: pastDate(),
      })
    );
    await assertSucceeds(
      subAdminDb.collection("users").doc("alice").update({
        samajVerified: true,
        isVerified: true,
        isVerifiedMember: true,
        verificationStatus: "VERIFIED",
        verifiedAtMillis: Date.now(),
        verifiedByUid: "subadmin_1",
        referralBlocked: false,
        referralBlockedByUid: "subadmin_1",
        referralBlockedAtMillis: Date.now(),
        updatedAt: pastDate(),
      })
    );
  });

  it("enforces bottom catch-all deny, strict Super Admin collections, app_runtime_config, protected user fields, referrals, and crash_logs", async () => {
    const anonDb = testEnv.unauthenticatedContext().firestore();
    const aliceDb = testEnv
      .authenticatedContext("alice", { email: "alice@example.com", email_verified: true })
      .firestore();
    const subAdminDb = testEnv
      .authenticatedContext("subadmin_1", { email: "sub@example.com", email_verified: true })
      .firestore();
    const unverifiedEmailSuperDb = testEnv
      .authenticatedContext("spoof_uid", { email: "gopalmalak71@gmail.com", email_verified: false })
      .firestore();
    const verifiedSuperDb = testEnv
      .authenticatedContext("6H9FiZlPbmd6PTg3RrJ54hljcSC2", {
        email: "GopalMalak71@gmail.com",
        email_verified: true,
      })
      .firestore();
    const customClaimAdminDb = testEnv
      .authenticatedContext("claim_admin", {
        email: "ops@example.com",
        admin: true,
      })
      .firestore();
    const now = pastDate();

    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const adminFs = ctx.firestore();
      await adminFs.collection("admins").doc("subadmin_1").set({ uid: "subadmin_1", role: "STATE_ADMIN" });
      await adminFs.collection("users").doc("alice").set({
        uid: "alice",
        fullName: "ठाकुर एलिस",
        role: "MEMBER",
        isSuperAdmin: false,
        verifiedBadge: false,
        totalReferrals: 0,
        walletBalance: 0,
        createdAt: now,
        updatedAt: now,
      });
    });

    // 1. Default deny catch-all on unlisted collections
    await assertFails(verifiedSuperDb.collection("unlisted_collection").doc("x1").get());
    await assertFails(aliceDb.collection("unlisted_collection").doc("x1").set({ a: 1 }));

    // 2. app_runtime_config: authenticated read, Super Admin write only
    await assertFails(anonDb.collection("app_runtime_config").doc("global").get());
    await assertSucceeds(
      verifiedSuperDb.collection("app_runtime_config").doc("global").set({ forceSafeMode: false })
    );
    await assertSucceeds(aliceDb.collection("app_runtime_config").doc("global").get());
    await assertFails(
      aliceDb.collection("app_runtime_config").doc("global").update({ forceSafeMode: true })
    );
    await assertFails(
      subAdminDb.collection("app_runtime_config").doc("global").update({ forceSafeMode: true })
    );
    await assertFails(
      unverifiedEmailSuperDb.collection("app_runtime_config").doc("global").update({ forceSafeMode: true })
    );
    await assertSucceeds(
      customClaimAdminDb.collection("app_runtime_config").doc("global").update({ forceSafeMode: false })
    );

    // 3. Sensitive Super Admin collections (including recursive paths, admins, admin_config) locked strictly to isSuperAdmin()
    for (const col of ["super_admin_data", "admin_audit_logs", "payouts", "revenue_config", "admins", "admin_config"]) {
      await assertSucceeds(verifiedSuperDb.collection(col).doc("doc1").set({ secret: true }));
      await assertFails(aliceDb.collection(col).doc("doc1").get());
      await assertFails(subAdminDb.collection(col).doc("doc1").get());
      await assertFails(subAdminDb.collection(col).doc("doc1").set({ hacked: true }));
      await assertFails(unverifiedEmailSuperDb.collection(col).doc("doc1").get());
    }
    // Recursive nested path check
    await assertSucceeds(
      verifiedSuperDb.collection("super_admin_data").doc("root").collection("nested").doc("n1").set({ ok: true })
    );
    await assertFails(
      aliceDb.collection("super_admin_data").doc("root").collection("nested").doc("n1").get()
    );
    await assertFails(
      subAdminDb.collection("super_admin_data").doc("root").collection("nested").doc("n1").get()
    );

    // 4. Users cannot self-modify or peer-modify role, isSuperAdmin, verifiedBadge, totalReferrals, walletBalance
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore().collection("users").doc("monetized_creator").set({
        uid: "monetized_creator",
        fullName: "Creator",
        isMonetizationApproved: true,
        walletBalance: 100,
        totalEarnedInr: 100,
        createdAt: now,
        updatedAt: now,
      });
    });
    for (const fieldUpdate of [
      { role: "SUPER_ADMIN" },
      { isSuperAdmin: true },
      { verifiedBadge: true },
      { totalReferrals: 999 },
      { walletBalance: 50000 },
    ]) {
      await assertFails(
        aliceDb.collection("users").doc("alice").update({
          ...fieldUpdate,
          updatedAt: pastDate(),
        })
      );
    }
    // Peer cannot inflate monetized creator's walletBalance either
    await assertFails(
      aliceDb.collection("users").doc("monetized_creator").update({
        walletBalance: 150,
        totalEarnedInr: 150,
        updatedAt: pastDate(),
      })
    );
    // Super Admin CAN update protected fields
    await assertSucceeds(
      verifiedSuperDb.collection("users").doc("alice").update({
        verifiedBadge: true,
        totalReferrals: 3,
        updatedAt: pastDate(),
      })
    );
    // Owner CAN still update allowed profile fields
    await assertSucceeds(
      aliceDb.collection("users").doc("alice").update({
        district: "उदयपुर",
        updatedAt: pastDate(),
      })
    );

    // 5. Referrals & referral_claims: self-referral, wrong ID, duplicate claims & cross-user updates blocked
    await assertFails(
      aliceDb.collection("referrals").doc("alice").set({
        referredUid: "alice",
        referrerUid: "alice",
      })
    );
    await assertFails(
      aliceDb.collection("referrals").doc("other_uid").set({
        referredUid: "alice",
        referrerUid: "bob",
      })
    );
    await assertSucceeds(
      aliceDb.collection("referrals").doc("alice").set({
        referredUid: "alice",
        referrerUid: "bob",
      })
    );
    // Duplicate referral create blocked
    await assertFails(
      aliceDb.collection("referrals").doc("alice").set({
        referredUid: "alice",
        referrerUid: "charlie",
      })
    );
    await assertFails(
      aliceDb.collection("referrals").doc("alice").update({ profileCompleted: true })
    );
    await assertSucceeds(
      verifiedSuperDb.collection("referrals").doc("alice").update({ profileCompleted: true })
    );

    // Duplicate & spoofed referral_claims blocked
    await assertFails(
      aliceDb.collection("referral_claims").doc("dev_hash_1").set({ uid: "bob" })
    );
    await assertSucceeds(
      aliceDb.collection("referral_claims").doc("dev_hash_1").set({ uid: "alice" })
    );
    await assertFails(
      aliceDb.collection("referral_claims").doc("dev_hash_1").set({ uid: "alice" })
    );

    // 6. crash_logs & app_crash_logs: authenticated create only; read/update/delete strictly Super Admin
    await assertFails(anonDb.collection("crash_logs").doc("c1").set({ fileName: "Test.kt" }));
    await assertFails(anonDb.collection("app_crash_logs").doc("ac1").set({ fileName: "Test.kt" }));
    await assertSucceeds(aliceDb.collection("crash_logs").doc("c1").set({ fileName: "Test.kt" }));
    await assertSucceeds(aliceDb.collection("app_crash_logs").doc("ac1").set({ fileName: "Test.kt" }));
    await assertFails(aliceDb.collection("crash_logs").doc("c1").get());
    await assertFails(subAdminDb.collection("crash_logs").doc("c1").get());
    await assertFails(aliceDb.collection("crash_logs").doc("c1").delete());
    await assertSucceeds(verifiedSuperDb.collection("crash_logs").doc("c1").get());
    await assertSucceeds(
      verifiedSuperDb.collection("crash_logs").doc("c1").update({ resolved: true })
    );
    await assertSucceeds(verifiedSuperDb.collection("crash_logs").doc("c1").delete());
  });
});



