# DepositPact: guide for Claude

Android app for every country that gives a tenant and a room owner shared proof of a room's condition and the deposit amount. The first idea, written for India only, is in `rent-deposit-app-idea.md`; where it differs, this file is right. User-facing docs and the roadmap are in `README.md`.

## Commands

Gradle needs a JDK between 17 and 24. On this machine use the one inside Android Studio:

```bash
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
./gradlew assembleDebug        # build
./gradlew testDebugUnitTest    # unit and Robolectric tests, no device needed
./gradlew lintDebug            # Android lint, must be clean of errors
./gradlew installDebug         # install on a running emulator or phone
```

`local.properties` must contain `sdk.dir`. It is not in git.

## Ticket workflow

Every change goes through this loop. Work on one ticket at a time.

1. Create a GitHub issue: why, scope checklist, "done when". Label it `feat`, `fix`, `security` or `chore`.
2. Branch from an up-to-date `master`: `<issue>-<type>-<short-title>`, for example `2-feat-add-room`.
3. Write the code and its tests.
4. Update `README.md` (roadmap, setup) and this file when behaviour, setup or architecture changes.
5. Run build, tests and lint. For UI changes, also run the app on an emulator and look at it.
6. Commit as `<type>: <what changed> (#<issue>)`.
7. Open a PR to `master`. Title as in step 6; body has a description, how it was tested, and `Closes #<issue>`.
8. Squash-merge, delete the branch, pull `master`, pick the next ticket.

Never commit straight to `master`, and never merge with a failing build or test. If something was not tested, say so in the PR.

## Architecture

One Gradle module, package `com.depositpact`:

| Package | Holds | May depend on |
|---|---|---|
| `domain` | Plain Kotlin models, rules, repository interfaces | nothing Android |
| `data` | Room, Firebase, files, repository implementations | `domain` |
| `presentation` | Compose screens, one ViewModel per screen, theme, navigation | `domain` |
| `text` | How dates and labels are written, for screens and the PDF | `domain` |
| `di` | Hilt modules | all |

Packages are added when a ticket needs them, not in advance.

- ViewModels expose one `StateFlow` of UI state. Screens collect it with `collectAsStateWithLifecycle`.
- Dependency versions live only in `gradle/libs.versions.toml`. They are chosen to work together and with Android Studio 2025.2, so do not raise one alone.
- User-visible text goes in `strings.xml`, so it can be translated.
- Nothing may assume one country. Phone numbers are stored as E.164 (`PhoneNumbers`), dates are shown with `display()`.
- Changing a Room entity needs a higher database version and a migration. Commit the JSON written to `app/schemas/`.
- Cuts have no currency of their own; they use the deposit's. `SettlementDao` enforces the limits in one transaction, so add new rules there and not only in the screen.
- `PdfReportCreator` writes to `cacheDir/reports`, the only folder that `FileProvider` may share. The report must say what the owner has and has not confirmed.
- `ReminderWorker` runs once a day. The rules for which reminder is due are in `Rental.reminderFor`; `sent_reminders` stops repeats.
- Photos come only from the in-app camera, live in `filesDir/photos/<rentalId>/` and are never edited. `PhotoEntity.sha256` is the fingerprint of the original file.
- Money is the `Money` class: a whole number of the smallest unit plus the currency code, never a floating-point type. Never change the decimals of a currency in `Currencies`; it would change saved amounts.

## Firebase

- `google-services.json` is not in git. Without it, `BuildConfig.USE_FIREBASE_EMULATOR` is true and `FirebaseSetup` uses the project `demo-depositpact`, which can only reach local emulators.
- The app never connects with a database connection string. Firestore access is controlled by login and security rules.

## Product rules

- **Works alone.** The app must be useful even if the owner never agrees.
- **Owner installs nothing.** The owner uses a web page opened from a link that the tenant shares with any app.
- **Private data.** Photos of homes and phone numbers: no logging, no backup, no public access, and a way to delete them.
- **No legal promises.** Never say that a report will win a case.
- **Own domains only.** Never put a domain in the app that the project does not control.

## Never commit

`google-services.json`, keystores, `keystore.properties`, `local.properties`, service account keys, `firebase-debug.log` (it can contain login tokens). The repository is public.
