#!/usr/bin/env python3
"""Lists who belongs to each existing chat, for the ChatMembers node used by database.rules.json.

Usage: chat_members.py <database export.json> > members.json
Then import members.json at /ChatMembers. Only reads the file and connects to nothing.
"""
import json
import sys


def chat_id(users, a, b):
    match = users.get(a, {}).get("connections", {}).get("matches", {}).get(b, {})
    return match.get("ChatId")


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    with open(sys.argv[1], encoding="utf-8") as file:
        users = json.load(file).get("Users", {})
    members, skipped = {}, 0
    for uid, user in users.items():
        for other in user.get("connections", {}).get("matches", {}):
            chat = chat_id(users, uid, other)
            # Both sides have to agree, otherwise anyone could have pointed at a chat of others
            if chat and chat == chat_id(users, other, uid):
                members[chat] = {uid: True, other: True}
            else:
                skipped += 1
    json.dump(members, sys.stdout, indent=2)
    print(f"{len(members)} chats, {skipped} one-sided matches skipped", file=sys.stderr)


if __name__ == "__main__":
    main()
