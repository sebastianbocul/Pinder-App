#!/usr/bin/env python3
"""Checks database.rules.json on the local Firebase, in a separate database.

Start config/local-firebase/start.sh first. The data of the local app is not touched.
"""
import base64
import json
import pathlib
import sys
import time
import urllib.error
import urllib.request

NAMESPACE = "rules-test"
RULES = pathlib.Path(__file__).with_name("database.rules.json")
failed = []


def token(uid):
    """The emulator accepts unsigned tokens, so no accounts are needed."""
    now = int(time.time())
    claims = {"sub": uid, "user_id": uid, "iat": now, "exp": now + 3600, "auth_time": now, "aud": NAMESPACE,
              "iss": "https://securetoken.google.com/" + NAMESPACE, "firebase": {"sign_in_provider": "password"}}
    return ".".join(base64.urlsafe_b64encode(json.dumps(part).encode()).rstrip(b"=").decode()
                    for part in ({"alg": "none", "typ": "JWT"}, claims)) + "."


def call(who, method, path, body=None, query=""):
    """Returns True when allowed. `who` is a user id, "owner" (ignores rules) or None (not signed in)."""
    url = f"http://127.0.0.1:9000/{path}.json?ns={NAMESPACE}{query}"
    data = None if method == "GET" else json.dumps(body).encode()
    headers = {"Authorization": "Bearer owner"} if who == "owner" else {}
    if who not in (None, "owner"):
        # Not in the header: there the emulator takes every token for an administrator's
        url += "&auth=" + token(who)
    try:
        urllib.request.urlopen(urllib.request.Request(url, data, headers, method=method)).read()
        return True
    except urllib.error.HTTPError as error:
        message = error.read().decode()
        if error.code in (401, 403) and "ermission denied" in message:
            return False
        sys.exit(f"{method} {path}: {error.code} {message}")


def check(expected, description, who, method, path, body=None, query=""):
    allowed = call(who, method, path, body, query)
    if allowed != expected:
        failed.append(description)
    print("ok  " if allowed == expected else "FAIL", "allowed" if allowed else "denied ", description)


def reset():
    """ann and bob like each other and have a match; cid likes ann; eve knows nobody."""
    def user(name, **connections):
        return {"name": name, "location": {"latitude": 1.5}, "connections": connections}

    call("owner", "PUT", "", {
        "Users": {
            "ann": user("Ann", yes={"bob": True, "cid": True}, matches={"bob": {"ChatId": "c1"}}),
            "bob": user("Bob", yes={"ann": True}, matches={"ann": {"ChatId": "c1"}}),
            "cid": user("Cid"),
            "eve": user("Eve"),
        },
        "ChatMembers": {"c1": {"ann": True, "bob": True}},
        "Chat": {"c1": {"m1": {"createdByUser": "ann", "text": "Hi"}}},
        "Geofire": {"ann": {"g": "abc", "l": [1.5, 1.5]}},
        "Tokens": {"ann": {"token": "t"}},
        "Tags": {"default": {"ann": True}},
    })


def match(a, b, chat):
    return {f"ChatMembers/{chat}": {a: True, b: True},
            f"Users/{a}/connections/matches/{b}": {"ChatId": chat, "mutualTags": {"default": True}},
            f"Users/{b}/connections/matches/{a}": {"ChatId": chat, "mutualTags": {"default": True}}}


def unmatch(me, other, chat):
    return {f"Chat/{chat}": None, f"ChatMembers/{chat}": None,
            f"Users/{me}/connections/matches/{other}": None, f"Users/{me}/connections/yes/{other}": None,
            f"Users/{me}/connections/nope/{other}": True,
            f"Users/{other}/connections/matches/{me}": None, f"Users/{other}/connections/yes/{me}": None,
            f"Users/{other}/connections/nope/{me}": True}


def main():
    urllib.request.urlopen(urllib.request.Request(
        f"http://127.0.0.1:9000/.settings/rules.json?ns={NAMESPACE}", RULES.read_bytes(),
        {"Authorization": "Bearer owner"}, method="PUT")).read()
    reset()
    message = {"createdByUser": "bob", "text": "Hello"}
    report = {"reportedBy": "ann", "message": "Spam", "date": "2026-01-01"}

    print("\nNot signed in")
    for path in ("", "Users", "Users/ann", "Chat/c1", "Geofire", "Tags", "Tokens/ann"):
        check(False, f"read /{path}", None, "GET", path)
    check(False, "write a profile", None, "PUT", "Users/ann/name", "X")

    print("\nProfiles")
    check(True, "read another profile", "eve", "GET", "Users/ann")
    check(False, "download all users", "eve", "GET", "Users")
    check(True, "change my profile", "ann", "PATCH", "Users/ann", {"name": "Anna", "description": "Hi"})
    check(True, "save my area", "ann", "PATCH", "Users/ann/location", {"latitude": 1.5, "address": None})
    check(False, "save a street address", "ann", "PATCH", "Users/ann/location", {"address": "1 Street"})
    check(False, "move another user", "eve", "PUT", "Users/ann/location/latitude", 9.5)
    check(True, "register", "new", "PATCH", "Users/new", {"name": "New", "sex": "Male", "showMyLocation": True})
    check(False, "change another profile", "eve", "PUT", "Users/ann/name", "X")
    check(False, "delete another profile", "eve", "DELETE", "Users/ann")

    print("\nLikes and matches")
    check(True, "like", "eve", "PUT", "Users/ann/connections/yes/eve", True)
    check(True, "dislike", "eve", "PUT", "Users/bob/connections/nope/eve", True)
    check(False, "like in another user's name", "eve", "PUT", "Users/ann/connections/yes/bob", True)
    check(False, "add a like to myself", "eve", "PUT", "Users/eve/connections/yes/ann", True)
    check(True, "undo my dislike", "eve", "DELETE", "Users/bob/connections/nope/eve")
    check(True, "dislike again", "eve", "PUT", "Users/bob/connections/nope/eve", True)
    check(False, "undo another user's dislike", "bob", "DELETE", "Users/bob/connections/nope/eve")
    check(False, "match without a like from both", "eve", "PATCH", "", match("eve", "ann", "c2"))
    check(True, "like back", "ann", "PUT", "Users/cid/connections/yes/ann", True)
    check(False, "match in the name of others", "eve", "PATCH", "", match("ann", "cid", "c2"))
    check(False, "match without chat members", "ann", "PUT", "Users/ann/connections/matches/cid", {"ChatId": "c2"})
    check(False, "match pointing at another chat", "cid", "PUT", "Users/cid/connections/matches/ann", {"ChatId": "c1"})
    check(True, "match after both likes", "ann", "PATCH", "", match("ann", "cid", "c2"))
    check(False, "replace an existing match", "cid", "PATCH", "", match("ann", "cid", "c3"))

    print("\nChat")
    check(True, "read my chat", "bob", "GET", "Chat/c1")
    check(True, "send a message", "bob", "PUT", "Chat/c1/m2", message)
    check(False, "read another chat", "eve", "GET", "Chat/c1")
    check(False, "download all chats", "ann", "GET", "Chat")
    check(False, "join another chat", "eve", "PUT", "ChatMembers/c1/eve", True)
    check(False, "replace chat members", "eve", "PUT", "ChatMembers/c1", {"eve": True})
    check(False, "write in another chat", "eve", "PUT", "Chat/c1/m3", {"createdByUser": "eve", "text": "Hi"})
    check(False, "write as the other person", "ann", "PUT", "Chat/c1/m3", message)
    check(False, "change a sent message", "bob", "PUT", "Chat/c1/m2/text", "Changed")
    check(False, "send an empty message", "bob", "PUT", "Chat/c1/m3", {"createdByUser": "bob", "text": ""})
    check(True, "send the longest message", "bob", "PUT", "Chat/c1/m4", {"createdByUser": "bob", "text": "a" * 2000})
    check(False, "send a longer message", "bob", "PUT", "Chat/c1/m5", {"createdByUser": "bob", "text": "a" * 2001})
    check(False, "claim a chat without members", "eve", "PATCH", "", {"ChatMembers/c9": {"eve": True, "ann": True}})

    check(True, "save what I have read", "bob", "PUT", "LastRead/bob/c1", "m1")
    check(True, "see what I have read", "bob", "GET", "LastRead/bob")
    check(False, "see what the other person has read", "ann", "GET", "LastRead/bob")
    check(False, "change what the other person has read", "ann", "PUT", "LastRead/bob/c1", "m2")
    check(False, "save something else than a message", "bob", "PUT", "LastRead/bob/c1", {"a": True})

    print("\nUnmatch")
    check(False, "unmatch others", "eve", "PATCH", "", unmatch("ann", "bob", "c1"))
    check(True, "unmatch", "ann", "PATCH", "", unmatch("ann", "bob", "c1"))
    check(False, "read the chat after unmatching", "bob", "GET", "Chat/c1")

    print("\nBlock")
    reset()
    block = {path: value for path, value in unmatch("ann", "bob", "c1").items() if "/nope/" not in path}
    block["Users/ann/connections/blocked/bob"] = True
    check(False, "block in another user's name", "eve", "PATCH", "", block)
    check(True, "block a match", "ann", "PATCH", "", block)
    check(True, "block somebody unknown", "ann", "PUT", "Users/ann/connections/blocked/eve", True)
    check(False, "undo being blocked", "bob", "DELETE", "Users/ann/connections/blocked/bob")
    check(False, "like somebody who blocked me", "bob", "PUT", "Users/ann/connections/yes/bob", True)
    check(False, "like somebody I blocked", "ann", "PUT", "Users/bob/connections/yes/ann", True)
    check(False, "read the chat after being blocked", "bob", "GET", "Chat/c1")

    unblock = {"Users/ann/connections/blocked/bob": None, "Users/bob/connections/nope/ann": None}
    check(True, "dislike somebody I blocked", "ann", "PUT", "Users/bob/connections/nope/ann", True)
    check(False, "unblock in another user's name", "bob", "PATCH", "", unblock)
    check(True, "unblock", "ann", "PATCH", "", unblock)
    check(True, "like somebody who unblocked me", "bob", "PUT", "Users/ann/connections/yes/bob", True)

    print("\nOther data")
    check(True, "search by location", "eve", "GET", "Geofire", query='&orderBy="g"&startAt="a"&endAt="b"')
    check(False, "download all locations", "eve", "GET", "Geofire")
    check(True, "save my location", "ann", "PUT", "Geofire/ann", {"g": "abd", "l": [2.5, 2.5]})
    check(False, "change another location", "eve", "PUT", "Geofire/ann", {"g": "x", "l": [0, 0]})
    check(True, "count popular tags", "eve", "GET", "Tags")
    check(True, "add my tag", "eve", "PUT", "Tags/bike/eve", True)
    check(False, "remove another user's tag", "eve", "DELETE", "Tags/default/ann")
    check(True, "save my token", "ann", "PUT", "Tokens/ann", {"token": "t2"})
    check(False, "read another token", "eve", "GET", "Tokens/ann")
    check(True, "report a user", "ann", "POST", "Reports/eve", report)
    check(False, "report in another user's name", "bob", "POST", "Reports/eve", report)
    check(False, "send an empty report", "ann", "POST", "Reports/eve", dict(report, message=""))
    check(False, "read reports", "eve", "GET", "Reports/eve")
    check(True, "read the settings of the app", "eve", "GET", "Settings/searchOnServer")
    check(False, "read the settings without signing in", None, "GET", "Settings/searchOnServer")
    check(False, "change the settings of the app", "eve", "PUT", "Settings/searchOnServer", True)
    check(True, "send a bug report", "ann", "POST", "BugsAndImprovements", report)

    print("\nDeleting an account")
    reset()
    deletion = {"Users/bob": None, "Geofire/bob": None, "Tokens/bob": None, "Tags/default/bob": None,
                "Users/ann/connections/matches/bob": None, "Users/ann/connections/yes/bob": None,
                "Chat/c1": None, "ChatMembers/c1": None}
    check(False, "delete another account", "eve", "PATCH", "", deletion)
    check(True, "delete my account", "bob", "PATCH", "", deletion)

    call("owner", "PUT", "", None)
    if failed:
        sys.exit(f"\n{len(failed)} failed: " + "; ".join(failed))
    print("\nAll checks passed")


if __name__ == "__main__":
    main()
