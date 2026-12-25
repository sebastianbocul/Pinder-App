<img src="screenshots/landscapelogo.png" width="800" alt="Pinder" />

[![Android](https://github.com/sebastianbocul/Pinder-App/actions/workflows/android.yml/badge.svg?branch=develop)](https://github.com/sebastianbocul/Pinder-App/actions/workflows/android.yml)

Pinder is an Android app for meeting people nearby. You see one person at a time, answer yes or no, and when the answer is the same on both sides, you can write to each other.

In the first look, "Closer", hearts are one in another, and the closer somebody is, the closer to the middle. Next people are around: tap one to bring them to the middle.

There are 20 more looks to choose from in the settings, 10 everyday ones and 10 in the style of anime. A look changes more than colours: the card with a person, the buttons, the tabs, the list of matches and the bubbles in a chat are drawn differently.

| Discover | A new match | Matches | Chat |
|---|---|---|---|
| <img src="screenshots/main.jpg" width="190" alt="A person nearby" /> | <img src="screenshots/match.jpg" width="190" alt="A new match" /> | <img src="screenshots/matches.jpg" width="190" alt="List of matches" /> | <img src="screenshots/chat.jpg" width="190" alt="Chat with a match" /> |
| <img src="screenshots/main-dark.jpg" width="190" alt="A person nearby, dark" /> | <img src="screenshots/match-dark.jpg" width="190" alt="A new match, dark" /> | <img src="screenshots/matches-dark.jpg" width="190" alt="List of matches, dark" /> | <img src="screenshots/chat-dark.jpg" width="190" alt="Chat with a match, dark" /> |

<details>
<summary>More screens and looks</summary>

| Sign in | Registration | A person | Settings |
|---|---|---|---|
| <img src="screenshots/login.jpg" width="190" alt="Sign in screen" /> | <img src="screenshots/register.jpg" width="190" alt="Registration form" /> | <img src="screenshots/person.jpg" width="190" alt="Profile of a person" /> | <img src="screenshots/settings.jpg" width="190" alt="Settings" /> |

| | |
|---|---|
| Everyday | <img src="screenshots/looks-everyday.jpg" width="760" alt="Ten more everyday looks of the main screen" /> |
| Anime | <img src="screenshots/looks-anime.jpg" width="760" alt="Ten anime looks of the main screen" /> |

</details>

The people in the screenshots are drawings, and the data is made up.

## Features

- Sign in with email, phone number, Google or Facebook
- Cards with people nearby: swipe or tap to answer, tap a photo to see the next one
- Preferences: gender, age and distance, and both sides have to fit
- New matches, conversations and real-time chat
- A profile with photos and a description
- Notifications about new messages and matches. Sending them is ready, but not deployed yet
- 21 looks, each light and dark. Dark can be chosen in the app or be the same as in the phone

### Switched off

To keep the app simple, these parts are commented out. Their code and tests are still here:

| What | Where to uncomment it |
|---|---|
| Tags, popular tags and filtering matches by a tag | `Tab` in `MainScreen.kt`, `MainRoute.kt`, `MatchesRoute.kt`, and the last argument in `CardsModules.kt` |
| Map of matches | `MatchesRoute.kt`, its switch in `SettingsRoute.kt`, `PinderApp.kt`, `MapRoute.kt`, `MapScreen.kt`, `PeopleMap.kt`, the libraries in `app/build.gradle`, the key in `AndroidManifest.xml` and the line in `licences.xml`. The library has its own `LatLng`, so `PeopleMap.kt` has to change the one from `ApproximateLocation` into it |
| Ads | `MainRoute.kt`, `MainScreen.kt`, `CardsRoute.kt`, `AdBanner.kt`, `FullScreenAd.kt` and its test, the library in `app/build.gradle`, the permissions and the id in `AndroidManifest.xml`. The privacy policy has to mention them |

## Tech stack

| Area | Used |
|---|---|
| Language | Kotlin, tests too |
| UI | Jetpack Compose with Material 3; the looks are drawn in code, without pictures or downloaded fonts |
| Architecture | [Recommended by Google](https://developer.android.com/topic/architecture/recommendations): one activity, Navigation 3, view models with one `uiState`, repositories, StateFlow, coroutines |
| Dependency injection | Hilt |
| Backend | Firebase Authentication, Realtime Database, Storage, Cloud Messaging, Cloud Functions |
| Location | GeoFire, Play services location |
| Tests | JUnit 5, Mockito, Compose UI tests on Robolectric and on a device |
| Build | Gradle 9, Android Gradle Plugin 9, KSP, GitHub Actions |

## Architecture

```mermaid
flowchart LR
    A[MainActivity] --> N["PinderApp (Navigation 3)"]
    N --> UI["Compose screen"]
    UI -->|user actions| VM[ViewModel]
    VM -->|"uiState (StateFlow)"| UI
    VM --> R["Repository (interface)"]
    F["Firebase repository"] -->|implements| R
    F --> DB[("Firebase")]
```

Every feature has its own package with everything it needs:

- `…Screen` draws the state it is given and knows nothing about view models, so tests and previews can show it with made-up data
- `…Route` connects the screen with its view model and with other screens
- `…ViewModel` has one `uiState` for the whole screen. What should happen once, like a message, is a part of the state until the screen says it was shown
- the interface of the repository, its implementation with Firebase, and the Hilt module

All the places in the app are in [`Route`](app/src/main/java/com/pinder/app/main/Route.kt), and the ways between them in [`PinderApp`](app/src/main/java/com/pinder/app/main/PinderApp.kt).

| Package | Contents |
|---|---|
| `login` | Signing in, registration and asking for the location |
| `main` | The only activity, moving between screens, the tabs and ads |
| `cards` | People to like or dislike, the search and the matching rules |
| `matches`, `chat`, `map` | People who like each other, their messages and places |
| `tags`, `profile`, `settings` | What the user sets about themselves, also deleting the account |
| `userprofile` | Somebody else's profile, unmatching and reporting |
| `notifications`, `location` | Used by more than one feature |
| `ui`, `common` | Shared parts of screens, the looks in `ui/look`, and small helpers |

The matching rules are in [`MatchingRules`](app/src/main/java/com/pinder/app/cards/MatchingRules.kt), and the same ones for the server in [`people.js`](functions/people.js). The chat screen is a compact example of all the layers, starting from [`ChatViewModel`](app/src/main/java/com/pinder/app/chat/ChatViewModel.kt).

### Looks

A [`Look`](app/src/main/java/com/pinder/app/ui/look/Look.kt) says which colours, fonts, shapes and kinds of parts it uses, and `PinderTheme` gives it to all screens. Screens only use parts like `LookScreen`, `LookTitle` or `LookButton`, so they are the same for every look. To add one:

1. Add its colours to `Palettes`, light and dark. A test checks that texts can be read on them.
2. Add it to `Look`, with its background in `Backdrops.kt` and its card in `CardLooks.kt`. The compiler points out what is missing.

It appears in the settings by itself, and the tests in `EveryLookTest` run for it too.

## Building

You need Android Studio with its bundled JDK, or JDK 21, and the Android SDK. The app runs on Android 7.0 and newer.

Two files with project keys are not in the repository. To compile the app and run the unit tests, copy the placeholders:

```bash
cp config/placeholder/google-services.json app/google-services.json
cp config/placeholder/strings.xml app/src/main/res/values/strings.xml
./gradlew assembleDebug testDebugUnitTest
```

To see which lines the tests run, open `app/build/reports/coverage/test/debug/index.html` after:

```bash
./gradlew createDebugUnitTestCoverageReport -Pcoverage
```

### Running with a local Firebase

With the placeholders, debug builds use Firebase emulators on your computer, so you can register and sign in with email without a Firebase project. Install the [Firebase CLI](https://firebase.google.com/docs/cli), then run:

```bash
./config/local-firebase/start.sh
```

Start the app in the Android Emulator. After registering, run `./config/local-firebase/seed.py <your email>` to add made-up people to match and chat with. You can browse the data at http://127.0.0.1:4000. Stop the script with Ctrl+C to keep it for next time. It uses the draft rules described below.

### Tests on a device

These tests tap through the whole app: signing in, cards, matches, chat, profile and settings. Start the local Firebase and the Android Emulator, then run:

```bash
./gradlew connectedDebugAndroidTest
```

Every test adds its own user and people and removes them at the end, so your local data stays the same. Gradle uninstalls the app from the emulator afterwards, so you have to sign in again. The tests stop at once when the app is connected to a real Firebase project. They do not run in GitHub Actions.

`config/look-pictures.sh` saves pictures of all screens in all looks, like the ones above.

### Database rules

`config/firebase` has draft rules for the database and photo storage. The local Firebase uses them, but **they are not deployed** to the real project. Check a change with `./config/firebase/test_rules.py` while the local Firebase is running. GitHub Actions runs the same checks for every pull request.

With these rules only the two matched people can read a chat, nobody can change another person's data or like in their name, and all users, locations or chats cannot be downloaded at once. Which messages somebody has read is known only to them. Any signed-in user can still read a whole single profile, because the phone chooses people when there are no functions. That is why the app saves only the area someone is in, rounded to about 1 km, and no address.

Before deploying them:

1. Save a copy of the current rules and export the database to a JSON file in the Firebase console.
2. Run `./config/firebase/chat_members.py export.json > members.json` and import `members.json` at `/ChatMembers`. Without this nobody can open existing chats.
3. Make sure nobody uses an app version from before these rules: its matches would be rejected.

### Notifications

[`functions`](functions) has four Cloud Functions. Two of them wait for a new message or a new match in the database and send a notification to the other person. The app asks for the permission in the list of matches, when there is already somebody who can write, and it can be changed in the settings.

Install the libraries once and run the tests:

```bash
(cd functions && npm install && npm test)
```

After that `start.sh` starts the functions too. Notifications have no local version, so it only writes in the log what would be sent.

The functions are **not deployed**. Before `firebase deploy --only functions`:

1. The project needs the Blaze plan of Firebase, which can cost money, and the database rules from above, because the functions look for the other person in `ChatMembers`.
2. If the database is not in `us-central1`, set the same region in `functions/index.js`.

### Searching on the server

Another function, `findPeople`, chooses people for the cards. It has the same search and rules as the phone, but the phone gets only finished cards, so it downloads less and does not see the places and likes of others. The app uses it when `Settings/searchOnServer` is `true` in the database, and otherwise it searches on the phone, so it also works without functions. Set it only after the functions are deployed.

A match is still created by the app, and the database rules check it.

### Deleting an account

The app deletes the profile, photos, matches and chats itself. Likes and dislikes are saved under the people who got them, and the app cannot look for them, so the function `forgetDeletedPerson` removes them afterwards. Until the functions are deployed they stay in the database, but only as an id of somebody who does not exist.

The app has the text of the privacy policy, and [`docs`](docs) has the same one as a page, together with a page about deleting an account. Google Play asks for links to both. They are **not published**: read them first, and then turn on GitHub Pages for the folder `docs`, or put them on another server.

### Using a real Firebase project

Google, Facebook and phone sign-in and push notifications need real keys, and so do maps and ads if they are switched on. Replace:

- `app/google-services.json` with the file from a Firebase project that has an Android app `com.pinder.app`
- in `strings.xml`: `map_key` (Google Maps), `facebook_app_id`, `facebook_client_token` and `fb_login_protocol_scheme` (Facebook Login), `banner_ad` and `full_screen_ad` (AdMob)

## Project status

The app was written in 2020 and is being modernised on the `develop` branch.

- [x] Current build tools, working unit tests and continuous integration
- [x] Chat moved to MVVM
- [x] Current Firebase, AdMob and Facebook SDKs, `targetSdk` 36 (Android 7 or newer)
- [x] Screens reach Firebase data and accounts only through ViewModels
- [x] Logic moved to Kotlin
- [x] Screens redesigned in Jetpack Compose
- [x] One activity with Navigation 3, and everything in Kotlin
- [x] 21 looks to choose from
- [x] Notifications about messages and matches, sent by Cloud Functions
- [ ] Deploy the database rules and the functions to the real project

## Links and contact

Website: https://seba23495.wixsite.com/pinder \
Questions: seba23495@gmail.com

## License

The repository is public to support recruitment. It has [no license](https://choosealicense.com/no-permission/), so you may view the code and fork it on GitHub, but not use, modify or share it for other purposes.
