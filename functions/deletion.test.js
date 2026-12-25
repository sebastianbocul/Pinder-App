const assert = require("node:assert/strict");
const { test } = require("node:test");
const { createCleaner } = require("./deletion");

function clean(ids, profile) {
  const updates = [];
  const cleaner = createCleaner({
    readIds: async (path) => (path === "Geofire" ? ids : assert.fail(path)),
    update: async (changes) => { updates.push(changes); },
  });
  return cleaner.profileDeleted("me", profile).then(() => updates);
}

test("everybody forgets the deleted person", async () => {
  assert.deepEqual(await clean(["me", "adam"], { name: "Ola" }), [{
    "Users/adam/connections/yes/me": null,
    "Users/adam/connections/nope/me": null,
    "Users/adam/connections/blocked/me": null,
  }]);
});

test("matches forget what they have read", async () => {
  const profile = { connections: { matches: { adam: { ChatId: "chat" }, broken: { mutualTags: { bike: true } } } } };
  assert.deepEqual(await clean([], profile), [{ "LastRead/adam/chat": null }]);
});

test("many people are changed in parts", async () => {
  const updates = await clean(Array.from({ length: 1200 }, (_, i) => `person${i}`), {});
  assert.deepEqual(updates.map((changes) => Object.keys(changes).length), [1500, 1500, 600]);
  assert.equal(new Set(updates.flatMap(Object.keys)).size, 3600);
});

test("nothing is saved when there is nobody else", async () => {
  assert.deepEqual(await clean(["me"], null), []);
});
