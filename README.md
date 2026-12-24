# Deposit Saathi

> **Deposit Saathi** ("deposit helper" in Hindi) is an Android app that lets tenants and owners mutually agree on a room's condition on move-in day — and settle the deposit fairly on move-out day.

---

## The Problem

A tenant pays a large deposit for a flat or PG. When they leave, the owner claims damage. The tenant has no proof of the original condition. Neither does the owner. The result: a fight with no way to resolve it fairly.

## The Solution

Both sides agree on the room's condition on Day 1. Photos are locked with a timestamp. The owner confirms via a WhatsApp link — no app install required. Both sides get reminders. When it's time to leave, before-and-after photos produce a signed PDF, and the deposit is returned clearly.

---

## MVP Features

| # | Feature | Notes |
|---|---------|-------|
| 1 | Phone OTP sign-in | Firebase Auth — tenant only |
| 2 | Add room, deposit amount, dates | |
| 3 | Timestamped photos on move-in | CameraX |
| 4 | WhatsApp link for owner to agree | No install needed for owner |
| 5 | Move-out reminders | Firebase Cloud Messaging |
| 6 | PDF report (before + after photos) | Android PdfDocument API |
| 7 | Mark deposit returned | Both sides confirm |

**Left for later:** in-app payments, rent tracking, chat, iOS app, AI damage assessment.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose + Material Design 3 |
| Architecture | MVVM + Clean Architecture (data / domain / presentation) |
| DI | Hilt 2.52 |
| Local DB | Room 2.6 |
| Auth | Firebase Authentication (Phone OTP) |
| Remote DB | Firebase Firestore |
| File Storage | Firebase Storage |
| Push Notifications | Firebase Cloud Messaging |
| Camera | CameraX 1.4 |
| Image Loading | Coil 2.7 |
| PDF | Android PdfDocument API |
| WhatsApp | `wa.me` deep link (MVP) → Twilio WhatsApp API (later) |
| HTTP | Retrofit 2.11 + OkHttp |
| Async | Kotlin Coroutines + Flow |
| Build | Gradle 8.9 · AGP 8.5 · Kotlin DSL |
| Min SDK | API 24 (Android 7.0) — ~95 % of India |
| Target SDK | API 35 |

---

## Project Structure

```
deposit-saathi/
├── app/
│   └── src/main/java/com/depositsaathi/
│       ├── data/
│       │   ├── local/          # Room database, DAOs, entities
│       │   ├── remote/         # Firebase services, FCM
│       │   └── repository/     # Repository implementations
│       ├── domain/
│       │   ├── model/          # Pure Kotlin data classes
│       │   ├── repository/     # Repository interfaces
│       │   └── usecase/        # Business logic (one class per use case)
│       ├── presentation/
│       │   ├── navigation/     # Compose NavGraph
│       │   ├── screen/         # Screen + ViewModel pairs
│       │   └── theme/          # Material 3 colors, typography
│       └── di/                 # Hilt modules
├── gradle/
│   ├── libs.versions.toml      # Version catalog — single source of truth
│   └── wrapper/
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Getting Started

### Prerequisites

- Android Studio Ladybug (2024.2) or newer
- JDK 17
- A Firebase project (for auth, Firestore, Storage, FCM)

### Setup

1. **Clone the repo**
   ```bash
   git clone https://github.com/YOUR_USERNAME/deposit-saathi.git
   cd deposit-saathi
   ```

2. **Generate the Gradle wrapper** (if `gradlew` is missing)
   ```bash
   gradle wrapper --gradle-version 8.9
   ```

3. **Add Firebase config**
   - Create a project at [console.firebase.google.com](https://console.firebase.google.com)
   - Enable Phone Authentication, Firestore, Storage, Cloud Messaging
   - Download `google-services.json` and place it in `app/`
   - This file is in `.gitignore` — never commit it

4. **Build and run**
   ```bash
   ./gradlew assembleDebug
   ```
   Or open in Android Studio and press **Run**.

---

## Monetisation Plan (to be validated)

| Customer | Model | Price |
|---------|-------|-------|
| Tenant | First room free; pay per PDF | ~₹99 |
| PG owner / broker | Monthly subscription, unlimited rooms | ~₹299/month |

Prices are guesses — test with real users before finalising.

---

## Risks

- Owners may refuse to agree. The app still works with just the tenant's photos.
- Automatic WhatsApp/SMS messages cost money — check India rates before launch.
- Photos of homes are sensitive data — store safely and provide a deletion option.
- Do not claim the PDF has legal weight without a lawyer's review.

---

## Before Publishing

- [ ] Open a Google Play developer account (~$25, one-time)
- [ ] Run a closed test with ≥ 12 testers for 14 consecutive days
- [ ] Fill in the financial features declaration
- [ ] Write a privacy policy
- [ ] Review Google's payment policies for PDFs and subscriptions

---

## Validation Checklist (do this before building)

Talk to **10 tenants** and **5 PG owners** and ask:

1. Have you ever had a deposit dispute? What happened?
2. What proof did you have?
3. Would you pay ₹99 for a proof report? *(tenant)*
4. Would you pay ₹299/month to manage this for all your rooms? *(owner)*
5. Would you tap "I agree" on a link a tenant sends you? *(owner)*

**Build only if** at least 5 of 15 say they'd pay, and most owners say yes to question 5.

---

## Status

`idea only — not yet tested with real users`

---

## License

[MIT](LICENSE)
