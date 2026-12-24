# DepositPact

An Android app that helps tenants and room owners avoid fights over the rent deposit, in any country. Both sides agree on the room's condition and the deposit on move-in day, and get a before-and-after report on move-out day.

**Status:** in development, not on the Play Store yet.

## How it will work

1. On move-in day the tenant photographs each room and enters the deposit and dates.
2. The owner opens a link sent by WhatsApp, SMS, email or any other app, checks the photos and agrees. No app needed.
3. Before move-out, the tenant is reminded and can remind the owner the same way.
4. On move-out day the tenant takes the photos again and both sides record any agreed cuts.
5. The app makes a PDF with the photos, the deposit, the cuts and the amount to return.
6. When the money is paid, it is marked as returned.

The app stays useful with only the tenant's photos if the owner does not respond.

## Roadmap

Each row becomes one GitHub issue, one branch and one pull request.

| Step | Work | State |
|---|---|---|
| 1 | Project builds, workflow documented | Done |
| 2 | Add a room with deposit and dates, saved on the phone | Done |
| 3 | Move-in and move-out photos with date and time | Done |
| 4 | New name, every country, currency and phone format | Done |
| 5 | Agreed cuts and marking the deposit as returned | Done |
| 6 | PDF report | Done |
| 7 | Move-out reminders | Done |
| 8 | Sign in with Google or email | Planned |
| 9 | Cloud sync with security rules | Planned |
| 10 | Owner web page and shared link | Planned |
| 11 | Delete account and data, privacy policy | Planned |
| 12 | Release build and Play Store listing | Planned |

Not in the first version: online payments, chat, rent tracking, iPhone app, AI damage check.

## Technology

| Part | Choice |
|---|---|
| App | Kotlin, Jetpack Compose, Material 3 |
| Structure | One module: `domain`, `data`, `presentation`; Hilt for wiring |
| On the phone | Room database and private photo files, works offline |
| Camera | CameraX inside the app; photos cannot be picked from the gallery |
| Report | PDF made on the phone, shared with any app |
| Reminders | Daily check on the phone with WorkManager |
| Backend | Firebase, with local emulators for development |
| Build | Gradle 9.1, Android Gradle Plugin 8.13 |
| Android versions | 8.0 (API 26) and newer; targets API 36 |

Exact library versions are in [gradle/libs.versions.toml](gradle/libs.versions.toml).

## Run it

You need Android Studio 2025.2 or newer with Android SDK 36.

```bash
git clone https://github.com/sanket-gole/deposit-saathi.git
cd deposit-saathi
./gradlew assembleDebug testDebugUnitTest lintDebug
```

Or open the folder in Android Studio and press **Run**. If Gradle complains about Java, set `JAVA_HOME` to the `jbr` folder inside Android Studio.

### Firebase

The app builds without a Firebase project and then uses local emulators. To use a real project, register an Android app with the package name `com.depositpact` and put its `google-services.json` in `app/`. That file is ignored by git.

## Contributing

One issue, one branch (`<issue>-<type>-<title>`), one pull request that closes the issue. The full workflow and architecture rules are in [CLAUDE.md](CLAUDE.md).

## Good to know

- The project began as "Deposit Saathi" for India, so the repository still has that name. The original idea, pricing guesses and risks are in [rent-deposit-app-idea.md](rent-deposit-app-idea.md).
- The report is a record of what both sides agreed. It is not legal advice and does not promise a result in a dispute.
