# GooLine

GooLine is an Android logistics marketplace connecting cargo clients with drivers. Clients can publish cargo requests, drivers can browse and manage orders, and participants can communicate in the app.

**Work in progress.** GooLine is under active development. Some features use demo services or still need production integrations.

## Features

- Phone and password account flows, registration, and password recovery
- Cargo browsing, filtering, details, and active orders
- Cargo publishing and management
- Chat inbox with unread badges, text and image messages, editing, deletion, timestamps, and read receipts
- Push notification handling for chat messages
- Wallet overview, transaction history, and saved cards
- Profile and settings screens
- Uzbek, English, and Russian resources

## Built with

- Kotlin and Jetpack Compose
- Material 3
- Android ViewModel, StateFlow, and Navigation Compose
- Hilt for dependency injection
- Supabase Auth, PostgREST, Realtime, and Storage
- Firebase Cloud Messaging
- Room and DataStore
- Gradle Kotlin DSL

## Project structure

| Module | Purpose |
| --- | --- |
| `app` | Android application, navigation, and dependency wiring |
| `core-designsystem` | Shared theme, colors, and typography |
| `feature-auth` | Login, registration, and account recovery |
| `feature-cargo` | Cargo listings, details, and active orders |
| `feature-chat` | Conversations, messages, and inbox |
| `feature-wallet` | Wallet, cards, and transaction screens |
| `feature-profile` | Profile and cargo publishing |
| `feature-settings` | Settings and app information |
| `supabase` | Database migrations |

## Getting started

1. Open the project in Android Studio.
2. Use JDK 17 and install Android SDK 36.
3. Configure your Supabase project. The app reads `SUPABASE_URL` and `SUPABASE_KEY` from `local.properties`. The values must be quoted Kotlin string literals for the Gradle build.
4. Configure Firebase for the application variant if you want to receive push notifications.
5. Sync Gradle and run the `demoDebug` variant on an Android device or emulator.

You can also compile the demo variant from the project root.

```bash
./gradlew :app:compileDemoDebugKotlin
```

The app supports Android 7.0 and newer (API 24+).

## Development status

- Phone OTP currently uses a demo implementation. The demo code is `123456`. Real SMS delivery requires an SMS provider.
- The demo and production payment variants are separate. Real top-ups require a payment provider and verified callback. Withdrawals currently create pending requests and require a payout integration to transfer funds.
- Some hosted Supabase configuration, including chat and notification setup, may need to be configured separately from the checked-in migrations.

## Screenshots

<img width="342" height="740" alt="image" src="https://github.com/user-attachments/assets/d31d7b38-4303-4e89-b3b9-17073dfb838a" />

<img width="338" height="739" alt="image" src="https://github.com/user-attachments/assets/a93c5ea4-6a22-40ec-bf6c-2197fc7b5c56" />

<img width="348" height="752" alt="image" src="https://github.com/user-attachments/assets/36312649-1dc1-49db-9c1d-314b3561ab4b" />
<img width="327" height="727" alt="image" src="https://github.com/user-attachments/assets/45bc42e0-ed6b-4a5b-ba65-cc04a0c40e62" />




Screenshots may show an earlier version of the interface as the design continues to evolve.
