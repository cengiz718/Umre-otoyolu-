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

function validPostPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    authorId: uid,
    authorName: "Ahmet Y.",
    title: "Cilvegözü ve Halat Ammar geçiş tecrübesi",
    body: "Sabah 07:00 civarında giriş yaptık, evraklarımız tam olduğu için işlemler toplam 2 saatte tamamlandı.",
    category: "Sınır Geçişi",
    travelYear: "2026",
    vehicleType: "SUV",
    visibility: "PUBLIC",
    likesCount: 0,
    commentsCount: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated users cannot read or write forum posts or likes", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("forumPosts").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("forumPosts").doc("post_1").set(validPostPayload(ALICE_UID)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("likedPosts").get());
});

test("Signed-in author can create, list (filtered), update own post, and delete", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(alice.collection("forumPosts").doc("post_1").set(validPostPayload(ALICE_UID)));

  // Aligned filtered query succeeds; unfiltered query fails
  await assertSucceeds(alice.collection("forumPosts").where("visibility", "==", "PUBLIC").get());
  await assertFails(alice.collection("forumPosts").get());

  // Author partial update succeeds
  await assertSucceeds(
    alice.collection("forumPosts").doc("post_1").update({
      title: "Güncellenmiş Cilvegözü geçiş notları",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Author cannot mutate immutable authorId or add ghost field
  await assertFails(
    alice.collection("forumPosts").doc("post_1").update({
      authorId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    alice.collection("forumPosts").doc("post_2").set(validPostPayload(ALICE_UID, { isVerified: true }))
  );
  // Reject @DocumentId "id" key inside payload
  await assertFails(
    alice.collection("forumPosts").doc("post_3").set(validPostPayload(ALICE_UID, { id: "post_3" }))
  );
  // Reject tampered future timestamp
  await assertFails(
    alice.collection("forumPosts").doc("post_4").set(validPostPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Author delete succeeds
  await assertSucceeds(alice.collection("forumPosts").doc("post_1").delete());
});

test("Other users cannot edit/delete someone else's post, but can increment like count by 1", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(alice.collection("forumPosts").doc("post_1").set(validPostPayload(ALICE_UID)));

  // Bob cannot edit title or delete Alice's post
  await assertFails(
    bob.collection("forumPosts").doc("post_1").update({
      title: "Hijacked title",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bob.collection("forumPosts").doc("post_1").delete());

  // Bob can increment likesCount by exactly +1 and write private likedPosts marker
  await assertSucceeds(
    bob.collection("forumPosts").doc("post_1").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bob.collection("users").doc(BOB_UID).collection("likedPosts").doc("post_1").set({
      postId: "post_1",
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot jump likesCount by +10
  await assertFails(
    bob.collection("forumPosts").doc("post_1").update({
      likesCount: 11,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice cannot read Bob's private likedPosts
  await assertFails(alice.collection("users").doc(BOB_UID).collection("likedPosts").get());
});

test("Comments require existing parent post and author ownership for delete", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Orphan comment fails
  await assertFails(
    bob.collection("forumPosts").doc("missing_post").collection("comments").doc("c1").set({
      postId: "missing_post",
      authorId: BOB_UID,
      authorName: "Mehmet K.",
      body: "Teşekkürler!",
      visibility: "PUBLIC",
      createdAt: now,
    })
  );

  await assertSucceeds(alice.collection("forumPosts").doc("post_1").set(validPostPayload(ALICE_UID)));

  await assertSucceeds(
    bob.collection("forumPosts").doc("post_1").collection("comments").doc("c1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Mehmet K.",
      body: "Çok faydalı bilgi, Allah razı olsun!",
      visibility: "PUBLIC",
      createdAt: now,
    })
  );
  await assertSucceeds(
    bob.collection("forumPosts").doc("post_1").collection("comments").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(bob.collection("forumPosts").doc("post_1").collection("comments").doc("c1").update({ body: "Değiştirildi" }));
  await assertFails(alice.collection("forumPosts").doc("post_1").collection("comments").doc("c1").delete());
  await assertSucceeds(bob.collection("forumPosts").doc("post_1").collection("comments").doc("c1").delete());
});
