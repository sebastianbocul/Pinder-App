const assert = require("node:assert/strict");
const { beforeEach, test } = require("node:test");
const { geohashForLocation } = require("geofire-common");
const { ageOn, createSearch } = require("./people");

const ANYONE = { gender: "Any", minAge: "18", maxAge: "99", maxDistance: "100" };
let users, findPeople;

beforeEach(() => {
  users = {};
  add("me", { sex: "Female" });
  findPeople = createSearch({
    read: async (path) => users[path.replace("Users/", "")] ?? null,
    readArea: async (start, end) => Object.fromEntries(Object.entries(users)
      .map(([id, { location: { latitude, longitude } }]) => [id, { g: geohashForLocation([latitude, longitude]), l: [latitude, longitude] }])
      .filter(([, { g }]) => g >= start && g <= end)),
    today: () => new Date("2026-12-25T12:00:00Z"),
  });
});

function add(id, changes = {}) {
  users[id] = {
    name: id, sex: "Male", dateOfBirth: "01/01/1995", location: { latitude: 52.2, longitude: 21, locality: "Warsaw" },
    tags: { default: ANYONE }, connections: {}, ...changes,
  };
  return users[id];
}

const at = (latitude, longitude = 21) => ({ location: { latitude, longitude } });
const search = (after = null, tag = "default") => findPeople("me", tag, after);
const ids = (result) => result.people.map((person) => person.userId);

test("a card has what the app shows, and nothing more", async () => {
  add("adam", {
    images: [{ uri: "a.jpg", name: "a" }], profileImageUrl: "a.jpg", description: "Hi", email: "adam@example.com",
    connections: { yes: { ola: true } }, ...at(52.3),
  }).location.locality = "Legionowo";
  assert.deepEqual((await search()).people, [{
    userId: "adam", name: "adam", profileImageUrl: "a.jpg", images: ["a.jpg"], gender: "Male", dateOfBirth: "01/01/1995",
    mutualTags: ["default"], distance: 11, location: "Legionowo", likesMe: false, description: "Hi",
  }]);
});

test("the nearest are first, and those too far away are left out", async () => {
  add("far", at(52.9));
  add("near", at(52.21));
  add("tooFar", at(53.3));
  assert.deepEqual(ids(await search()), ["near", "far"]);
});

test("who likes me is found also when farther than others, but only once", async () => {
  add("near");
  add("fan", at(52.9));
  users.me.connections = { yes: { fan: true } };
  const { people } = await search();
  assert.deepEqual(people.map(({ userId, likesMe }) => [userId, likesMe]), [["fan", true], ["near", false]]);
});

test("answered, matched and blocked people are not found", async () => {
  add("liked", { connections: { yes: { me: true } } });
  add("disliked", { connections: { nope: { me: true } } });
  add("blockedMe", { connections: { blocked: { me: true } } });
  add("iBlocked");
  add("matched", { connections: { yes: { me: true } } });
  add("dislikedFan", { connections: { nope: { me: true } } });
  users.me.connections = { yes: { matched: true, dislikedFan: true, iBlocked: true }, matches: { matched: { ChatId: "c" } }, blocked: { iBlocked: true } };
  assert.deepEqual(ids(await search()), []);
});

test("both sides have to suit each other", async () => {
  add("wantsMen", { tags: { default: { ...ANYONE, gender: "Male" } } });
  add("wantsOlder", { tags: { default: { ...ANYONE, minAge: "32" } } });
  add("wantsNearer", { ...at(52.5), tags: { default: { ...ANYONE, maxDistance: "10" } } });
  add("tooOld", { dateOfBirth: "01/01/1950" });
  add("ewa", { sex: "Female" });
  add("adam");
  users.me.tags.default = { ...ANYONE, gender: "Male", maxAge: "40" };
  assert.deepEqual(ids(await search()), ["adam"]);
});

test("broken and incomplete accounts are left out", async () => {
  add("noName", { name: null });
  add("noDate", { dateOfBirth: undefined });
  add("noTags", { tags: null });
  add("brokenTag", { tags: { default: { ...ANYONE, minAge: "young" } } });
  add("emptyDistance", { tags: { default: { ...ANYONE, maxDistance: "" } } });
  assert.deepEqual(ids(await search()), []);
});

test("many people come in parts, each of them once", async () => {
  users.me.tags.default = { ...ANYONE, maxDistance: "100000" };
  // Some in the same place, and some on the other side of the world
  for (let i = 0; i < 70; i++) add(`p${i}`, { ...at(i < 50 ? 52.2 : -30 - i / 10), tags: { default: { ...ANYONE, maxDistance: "100000" } } });
  const found = [];
  let next = null;
  let parts = 0;
  do {
    const result = await search(next);
    found.push(...ids(result));
    next = result.next;
    parts++;
  } while (next);
  assert.equal(found.length, 70);
  assert.equal(new Set(found).size, 70);
  assert.ok(parts >= 4, `${parts} parts`);
});

test("without a place there is no answer, and without tags nobody", async () => {
  users.me.tags = null;
  assert.deepEqual(await search(), { people: [], next: null });
  users.me.location = null;
  assert.equal(await findPeople("me", null, null), null);
  assert.equal(await findPeople("nobody", null, null), null);
});

test("any shared tag is enough when no tag is chosen", async () => {
  add("biker", { tags: { bike: ANYONE } });
  users.me.tags = { Bike: ANYONE };
  assert.deepEqual((await search(null, null)).people[0].mutualTags, ["bike"]);
  assert.deepEqual(ids(await search()), []);
});

test("the age changes on the birthday", () => {
  const today = new Date("2026-12-25T00:00:00Z");
  assert.equal(ageOn(today, "25/12/2000"), 26);
  assert.equal(ageOn(today, "26/12/2000"), 25);
  assert.equal(ageOn(today, "1/01/2000"), 26);
  for (const broken of [undefined, "", "31/02/2000", "2000-01-01", "01/0M/YYYY"]) assert.equal(ageOn(today, broken), null);
});
