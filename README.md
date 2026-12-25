<img src="screenshots/landscapelogo.png" width="800" alt="Pinder" />

[![Android](https://github.com/sebastianbocul/Pinder-App/actions/workflows/android.yml/badge.svg?branch=develop)](https://github.com/sebastianbocul/Pinder-App/actions/workflows/android.yml)

Pinder is an Android app for meeting people nearby who share your interests. You describe what you are looking for with tags, and each tag has its own preferences. The same person can look for a date within 20 km and a running partner of any gender within 5 km.

| Swipe | Match | Chat | My tags |
|---|---|---|---|
| <img src="screenshots/main.png" width="190" alt="Swiping through people nearby" /> | <img src="screenshots/match.png" width="190" alt="A new match" /> | <img src="screenshots/chat.png" width="190" alt="Chat with a match" /> | <img src="screenshots/mytags.png" width="190" alt="List of my tags" /> |

<details>
<summary>More screenshots</summary>

| Sign in | Registration | Matches | A match's profile |
|---|---|---|---|
| <img src="screenshots/login.png" width="190" alt="Sign in screen" /> | <img src="screenshots/register.png" width="190" alt="Registration form" /> | <img src="screenshots/matches.png" width="190" alt="List of matches" /> | <img src="screenshots/userprofile.png" width="190" alt="Profile of a match" /> |

| Popular tags | My profile |
|---|---|
| <img src="screenshots/populartags.png" width="190" alt="Popular tags" /> | <img src="screenshots/profile.png" width="190" alt="My profile" /> |

</details>

The people in the screenshots are drawings, and the data is made up.

## Features

- Sign in with email, phone number, Google or Facebook
- Tags with separate gender, age and distance preferences
- Cards with people nearby who share a tag, where both sides' preferences have to match
- Matches, filtered by tag, and real-time chat
- Popular tags, a map of matches, and a profile with photos

## Tech stack

| Area | Used |
|---|---|
| Languages | Kotlin (logic and new screens), Java (older screens) |
| UI | Jetpack Compose with Material 3 in the cards, tags, the matches list and the chat; XML layouts elsewhere, being replaced screen by screen |
| Architecture | MVVM, repositories, LiveData, RxJava 3 |
| Dependency injection | Hilt |
| Backend | Firebase Authentication, Realtime Database, Storage, Cloud Messaging |
| Location | GeoFire, Google Maps, Play services location |
| Tests | JUnit 5, Mockito, Compose UI tests on Robolectric, Espresso, MockK |
| Build | Gradle 9, Android Gradle Plugin 9, KSP, GitHub Actions |

## Architecture

```mermaid
flowchart LR
    UI["Activity / Fragment"] -->|user actions| VM[ViewModel]
    VM -->|LiveData| UI
    VM --> R[Repository]
    R --> F["Firebase data source"]
    F --> DB[("Firebase")]
```

| Package | Contents |
|---|---|
| `ui`, `adapters` | Fragments, dialogs and list adapters. Activities are in the root package. |
| `viewmodels` | Screen state and logic |
| `repository` | What the ViewModels use to reach data |
| `persistance` | Firebase data sources |
| `di` | Hilt modules |
| `util` | Matching rules, distance, age and sorting |

The matching rules are in [`ValidateUserByPreferences`](app/src/main/java/com/pinder/app/util/ValidateUserByPreferences.kt). The chat screen is a compact example of all the layers, starting from [`ChatViewModel`](app/src/main/java/com/pinder/app/viewmodels/ChatViewModel.kt).

## Building

You need Android Studio with its bundled JDK, or JDK 21, and the Android SDK. The app runs on Android 7.0 and newer.

Two files with project keys are not in the repository. To compile the app and run the unit tests, copy the placeholders:

```bash
cp config/placeholder/google-services.json app/google-services.json
cp config/placeholder/strings.xml app/src/main/res/values/strings.xml
./gradlew assembleDebug testDebugUnitTest
```

### Running with a local Firebase

With the placeholders, debug builds use Firebase emulators on your computer, so you can register and sign in with email without a Firebase project. Install the [Firebase CLI](https://firebase.google.com/docs/cli), then run:

```bash
./config/local-firebase/start.sh
```

Start the app in the Android Emulator. After registering, run `./config/local-firebase/seed.py <your email>` to add made-up people to match and chat with. You can browse the data at http://127.0.0.1:4000. Stop the script with Ctrl+C to keep it for next time. It uses the draft rules described below.

### Database rules

`config/firebase` has draft rules for the database and photo storage. The local Firebase uses them, but **they are not deployed** to the real project. Check a change with `./config/firebase/test_rules.py` while the local Firebase is running. GitHub Actions runs the same checks for every pull request.

With these rules only the two matched people can read a chat, nobody can change another person's data or like in their name, and all users, locations or chats cannot be downloaded at once. Any signed-in user can still read a whole single profile, because matching happens in the app. That is why the app saves only the area someone is in, rounded to about 1 km, and no address.

Before deploying them:

1. Save a copy of the current rules and export the database to a JSON file in the Firebase console.
2. Run `./config/firebase/chat_members.py export.json > members.json` and import `members.json` at `/ChatMembers`. Without this nobody can open existing chats.
3. Make sure nobody uses an app version from before these rules: its matches would be rejected.

### Using a real Firebase project

Google, Facebook and phone sign-in, maps, ads and push notifications need real keys. Replace:

- `app/google-services.json` with the file from a Firebase project that has an Android app `com.pinder.app`
- in `strings.xml`: `map_key` (Google Maps), `facebook_app_id`, `facebook_client_token` and `fb_login_protocol_scheme` (Facebook Login), `banner_ad` and `full_screen_ad` (AdMob)

## Project status

The app was written in 2020 and is being modernised on the `develop` branch.

- [x] Current build tools, working unit tests and continuous integration
- [x] Chat moved to MVVM
- [x] Current Firebase, AdMob and Facebook SDKs, `targetSdk` 36 (Android 7 or newer)
- [x] Screens reach Firebase data and accounts only through ViewModels
- [x] Logic moved to Kotlin
- [ ] Screens redesigned in Jetpack Compose; the cards, tags, the matches list and the chat are done
- [ ] Send push notifications from a backend; the app can currently only receive them

## Links and contact

Website: https://seba23495.wixsite.com/pinder \
Questions: seba23495@gmail.com

## License

The repository is public to support recruitment. It has [no license](https://choosealicense.com/no-permission/), so you may view the code and fork it on GitHub, but not use, modify or share it for other purposes.
