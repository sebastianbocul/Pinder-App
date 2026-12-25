const assert = require("node:assert/strict");
const { beforeEach, test } = require("node:test");
const { createSender } = require("./notifications");

let data, sent, failure, sender;

beforeEach(() => {
  data = {
    "ChatMembers/chat": { ola: true, adam: true },
    "Tokens/ola/token": "ola-phone",
    "Users/adam/name": "Adam",
    "Users/adam/profileImageUrl": "https://example.com/adam.jpg",
  };
  sent = [];
  failure = undefined;
  sender = createSender({
    read: async (path) => data[path] ?? null,
    remove: async (path) => { delete data[path]; },
    send: async (message) => {
      if (failure) throw failure;
      sent.push(message);
    },
  });
});

const fromAdam = (text) => sender.messageWritten("chat", { createdByUser: "adam", text });

test("the other person gets the message", async () => {
  await fromAdam("Hi!");
  assert.deepEqual(sent, [{
    token: "ola-phone",
    data: { sent: "ola", user: "adam", title: "Adam", profileImageUrl: "https://example.com/adam.jpg", body: "Hi!" },
    android: { priority: "high" },
  }]);
});

test("a new match has no text", async () => {
  await sender.matchCreated("ola", "adam");
  assert.equal(sent.length, 1);
  assert.equal(sent[0].data.user, "adam");
  assert.ok(!("body" in sent[0].data));
});

test("somebody without a name or a photo can write too", async () => {
  delete data["Users/adam/name"];
  delete data["Users/adam/profileImageUrl"];
  await fromAdam("Hi!");
  assert.equal(sent[0].data.title, "");
  assert.equal(sent[0].data.profileImageUrl, "default");
});

test("a long message is cut", async () => {
  await fromAdam("a".repeat(5000));
  assert.equal(sent[0].data.body, `${"a".repeat(500)}…`);
});

test("a person who signed out gets nothing", async () => {
  delete data["Tokens/ola/token"];
  await fromAdam("Hi!");
  assert.deepEqual(sent, []);
});

test("nothing is sent from a removed chat, or by a person outside of it", async () => {
  await sender.messageWritten("chat", { createdByUser: "eva", text: "Hi!" });
  delete data["ChatMembers/chat"];
  await fromAdam("Hi!");
  assert.deepEqual(sent, []);
});

test("a message without a text or an author is skipped", async () => {
  await sender.messageWritten("chat", null);
  await sender.messageWritten("chat", { createdByUser: "adam" });
  await sender.messageWritten("chat", { text: "Hi!" });
  assert.deepEqual(sent, []);
});

test("a token which does not work any more is removed", async () => {
  failure = Object.assign(new Error(), { code: "messaging/registration-token-not-registered" });
  await fromAdam("Hi!");
  assert.ok(!("Tokens/ola/token" in data));
});

test("after another error the token stays, and the error is visible in the logs", async () => {
  failure = Object.assign(new Error(), { code: "messaging/internal-error" });
  await assert.rejects(fromAdam("Hi!"));
  assert.equal(data["Tokens/ola/token"], "ola-phone");
});
