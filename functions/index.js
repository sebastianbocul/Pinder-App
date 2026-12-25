const { initializeApp } = require("firebase-admin/app");
const { getMessaging } = require("firebase-admin/messaging");
const { logger } = require("firebase-functions");
const { onValueCreated } = require("firebase-functions/database");
const { createSender } = require("./notifications");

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
