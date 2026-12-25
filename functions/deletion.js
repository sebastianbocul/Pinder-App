/** Forgetting people who deleted their accounts. Talking to Firebase is in index.js. */

const PEOPLE_AT_ONCE = 500;
const ANSWERS = ["yes", "nope", "blocked"];

/**
 * The app deletes the profile, matches and chats itself. It does not know who else has something about the person,
 * because likes are saved under the one who was liked, and nobody may download everybody.
 *
 * @param readIds gives the keys under a path of the database
 * @param update saves values under many paths at once
 */
function createCleaner({ readIds, update }) {
  return {
    /** @param profile what was deleted */
    async profileDeleted(userId, profile) {
      const matches = Object.entries(profile?.connections?.matches ?? {});
      const paths = matches.filter(([, match]) => match?.ChatId).map(([id, match]) => `LastRead/${id}/${match.ChatId}`);
      // Everybody who can be on a card is there, and it is much smaller than the profiles
      for (const id of await readIds("Geofire")) {
        if (id !== userId) paths.push(...ANSWERS.map((answer) => `Users/${id}/connections/${answer}/${userId}`));
      }
      const atOnce = PEOPLE_AT_ONCE * ANSWERS.length;
      for (let i = 0; i < paths.length; i += atOnce) {
        await update(Object.fromEntries(paths.slice(i, i + atOnce).map((path) => [path, null])));
      }
    },
  };
}

module.exports = { createCleaner };
