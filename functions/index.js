const { initializeApp } = require("firebase-admin/app");
const { getDatabase, getDatabaseWithUrl } = require("firebase-admin/database");
const { getMessaging } = require("firebase-admin/messaging");
const { logger } = require("firebase-functions");
const { onValueCreated, onValueDeleted } = require("firebase-functions/database");
const { HttpsError, onCall } = require("firebase-functions/https");
const { createCleaner } = require("./deletion");
const { createSender } = require("./notifications");
const { createSearch } = require("./people");

initializeApp();

// Notifications have no local version, so the emulator only writes down what would be sent
const isLocal = process.env.FUNCTIONS_EMULATOR === "true";

/** Uses the same database in which something has changed. */
function senderFor(event) {
  const database = event.data.ref.root;
  return createSender({
    read: async (path) => (await database.child(path).get()).val(),
    remove: (path) => database.child(path).remove(),
    send: (message) => (isLocal ? logger.info("Would send", message.data) : getMessaging().send(message)),
  });
}

exports.notifyAboutMessage = onValueCreated("/Chat/{chatId}/{messageId}", (event) =>
  senderFor(event).messageWritten(event.params.chatId, event.data.val()));

exports.notifyAboutMatch = onValueCreated("/Users/{userId}/connections/matches/{matchId}", (event) =>
  senderFor(event).matchCreated(event.params.userId, event.params.matchId));

/** The app deletes the profile as a whole, together with the account. */
exports.forgetDeletedPerson = onValueDeleted("/Users/{userId}", async (event) => {
  const database = event.data.ref.root;
  const cleaner = createCleaner({
    readIds: async (path) => Object.keys((await database.child(path).get()).val() ?? {}),
    update: (changes) => database.update(changes),
  });
  await cleaner.profileDeleted(event.params.userId, event.data.val());
});

/** The emulator does not know which database is the default one, so this is the one from the app. */
const LOCAL_DATABASE = `http://${process.env.FIREBASE_DATABASE_EMULATOR_HOST}?ns=${process.env.GCLOUD_PROJECT}-default-rtdb`;

const isText = (value) => typeof value === "string" && value.length <= 100;

/** Used by the app when `Settings/searchOnServer` is true in the database. The limit of instances is also a limit of costs. */
exports.findPeople = onCall({ maxInstances: 10 }, async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in first");
  const { tag = null, after = null } = request.data || {};
  if (tag !== null && !isText(tag)) throw new HttpsError("invalid-argument", "Wrong tag");
  if (after !== null && !(Number.isFinite(after.distance) && isText(after.id))) throw new HttpsError("invalid-argument", "Wrong start");
  const database = (isLocal ? getDatabaseWithUrl(LOCAL_DATABASE) : getDatabase()).ref();
  const findPeople = createSearch({
    read: async (path) => (await database.child(path).get()).val(),
    readArea: async (start, end) => (await database.child("Geofire").orderByChild("g").startAt(start).endAt(end).get()).val(),
  });
  const result = await findPeople(request.auth.uid, tag, after);
  if (!result) throw new HttpsError("failed-precondition", "The place is not known yet");
  return result;
});
