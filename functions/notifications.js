/** What notifications contain and who gets them. Talking to Firebase is in index.js. */

const LONGEST_TEXT = 500; // One notification can have at most 4 KB

/** @returns the other person in the chat, or undefined when the chat was removed or nobody else is in it */
function otherMember(members, userId) {
  if (!members || !members[userId]) return undefined;
  return Object.keys(members).find((id) => id !== userId);
}

/**
 * The app decides how to show it, so there is only data in it. Without a text the app writes that it is a new match.
 *
 * @param from the person whom the notification is about, with `id`, `name` and `profileImageUrl`
 */
function notification(token, to, from, text) {
  const data = {
    sent: to,
    user: from.id,
    title: from.name || "",
    profileImageUrl: from.profileImageUrl || "default",
  };
  if (text) data.body = text.length > LONGEST_TEXT ? `${text.slice(0, LONGEST_TEXT)}…` : text;
  // Without the high priority a sleeping phone shows it much later
  return { token, data, android: { priority: "high" } };
}

/** The app was removed from the phone, or the token was replaced. */
function isTokenGone(error) {
  return ["messaging/registration-token-not-registered", "messaging/invalid-registration-token"].includes(error.code);
}

/**
 * @param read reads a path of the database
 * @param remove removes a path of the database
 * @param send sends a notification
 */
function createSender({ read, remove, send }) {
  async function notify(to, fromId, text) {
    const [token, name, profileImageUrl] = await Promise.all([
      read(`Tokens/${to}/token`),
      read(`Users/${fromId}/name`),
      read(`Users/${fromId}/profileImageUrl`),
    ]);
    // Signed out, or has an account but has never opened the main screen
    if (!token) return;
    try {
      await send(notification(token, to, { id: fromId, name, profileImageUrl }, text));
    } catch (error) {
      if (!isTokenGone(error)) throw error;
      await remove(`Tokens/${to}/token`);
    }
  }

  return {
    async messageWritten(chatId, message) {
      if (!message || !message.createdByUser || !message.text) return;
      const to = otherMember(await read(`ChatMembers/${chatId}`), message.createdByUser);
      if (to) await notify(to, message.createdByUser, message.text);
    },

    /** Both people have the match saved, so it is called for each of them. An open app shows no notification. */
    async matchCreated(userId, matchId) {
      await notify(userId, matchId);
    },
  };
}

module.exports = { createSender };
