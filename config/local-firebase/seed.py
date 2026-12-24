#!/usr/bin/env python3
"""Adds made-up people around a test user to the local Firebase database.

Usage: seed.py <email of a user registered in the local app>
Running it again resets these people and their matches and chats with that user.
"""
import json
import sys
import urllib.request

AUTH = "http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/projects/demo-pinder/accounts:query"
DATABASE = "http://127.0.0.1:9000/{}.json?ns=demo-pinder-default-rtdb"
BASE32 = "0123456789bcdefghjkmnpqrstuvwxyz"

# id, name, sex, looks for, birth date, offset in degrees, already likes the test user, description
PEOPLE = [
    ("test-marek", "Marek", "Male", "Female", "03/02/1995", 0.010, True, "Likes hiking"),
    ("test-tomek", "Tomek", "Male", "Female", "21/09/1996", 0.030, False, "Plays the guitar"),
    ("test-adam", "Adam", "Male", "Female", "11/11/1993", 0.060, True, "Coffee and books"),
    # These two should never be shown to a woman looking for men aged 18-99
    ("test-kasia", "Kasia", "Female", "Male", "08/07/1997", 0.015, True, "Wrong gender"),
    ("test-jan", "Jan", "Male", "Female", "08/07/1990", 0.015, False, "Looks for people aged 50+"),
]


def request(url, method="GET", body=None):
    data = None if body is None else json.dumps(body).encode()
    headers = {"Authorization": "Bearer owner", "Content-Type": "application/json"}
    with urllib.request.urlopen(urllib.request.Request(url, data, headers, method=method)) as response:
        return json.load(response)


def geohash(latitude, longitude, precision=10):
    lat, lon, result, bits, value, even = [-90.0, 90.0], [-180.0, 180.0], "", 0, 0, True
    while len(result) < precision:
        span, target = (lon, longitude) if even else (lat, latitude)
        middle = (span[0] + span[1]) / 2
        value = value * 2 + (target > middle)
        span[0 if target > middle else 1] = middle
        even, bits = not even, bits + 1
        if bits == 5:
            result, bits, value = result + BASE32[value], 0, 0
    return result


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    accounts = request(AUTH, "POST", {}).get("userInfo", [])
    me = next((a["localId"] for a in accounts if a.get("email") == sys.argv[1]), None)
    if me is None:
        sys.exit("No such user in the local Firebase: register in the app first")
    location = request(DATABASE.format(f"Users/{me}/location"))
    if not location:
        sys.exit("The user has no location yet: open the main screen in the app first")

    connections = request(DATABASE.format(f"Users/{me}/connections")) or {}
    updates = {}
    for uid, name, sex, looks_for, born, offset, likes_me, description in PEOPLE:
        chat = connections.get("matches", {}).get(uid, {}).get("ChatId")
        if chat:
            updates[f"Chat/{chat}"] = None
            updates[f"ChatMembers/{chat}"] = None
        updates[f"Users/{me}/connections/matches/{uid}"] = None
        updates[f"Users/{me}/connections/nope/{uid}"] = None
        updates[f"Users/{me}/connections/yes/{uid}"] = True if likes_me else None

        latitude, longitude = location["latitude"] + offset, location["longitude"] + offset
        updates[f"Users/{uid}"] = {
            "name": name, "sex": sex, "dateOfBirth": born, "description": description,
            "profileImageUrl": "default", "showMyLocation": True,
            "location": {"latitude": latitude, "longitude": longitude, "locality": "Test City",
                         "countryName": "Test Country", "address": "1 Test Street"},
            "tags": {"default": {"gender": looks_for, "minAge": "50" if uid == "test-jan" else "18",
                                 "maxAge": "99", "maxDistance": "100000"}},
        }
        updates[f"Geofire/{uid}"] = {"g": geohash(latitude, longitude), "l": [latitude, longitude]}
        updates[f"Tags/default/{uid}"] = True
    request(DATABASE.format(""), "PATCH", updates)
    print("Added:", ", ".join(person[1] for person in PEOPLE))


if __name__ == "__main__":
    main()
