# Holy Bible Verse Widgets

A fully offline Android app that puts a daily King James Version Bible verse on your home screen — as a widget, a wallpaper, or a quiet daily reading habit.

[![Android](https://img.shields.io/badge/Android-8.0%2B-brightgreen)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-blue)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)](https://developer.android.com/jetpack/compose)

**Website:** https://holy-bible-verse-widgets.netlify.app
**Package:** `com.holybibleversewidgets.app`

## Screenshots

| Daily Verse | Widgets | Wallpapers |
|---|---|---|
| ![Daily Verse](docs/screenshots/01-your-verse-your-look.jpg) | ![Widgets](docs/screenshots/02-home-screen-widgets.jpg) | ![Wallpapers](docs/screenshots/03-beautiful-verse-wallpapers.jpg) |

## Features

- **Daily Verse** — a new verse every day, rotating automatically at midnight; browse previous/next days and jump back to today.
- **200 Old Testament KJV verses** (public domain) with instant search and topic filters (Peace, Strength, Hope, Faith, Guidance, Comfort, Gratitude, Courage).
- **6 resizable home-screen widgets** — Small, Square, Medium, Large, Banner, and Wide Strip layouts. Widgets auto-update at midnight and match the active app theme.
- **Verse wallpapers** — ready-made wallpapers plus a Wallpaper Maker for any verse in Phone (9:16) or Square (1:1), with Home/Lock/Both setters and Gallery export.
- **5 unified themes** — Warm Parchment, Midnight Sanctuary, Olive Grove, Still Waters, Royal Cedar. One theme styles the app, widgets, and wallpapers together.
- **Daily reminder** at any chosen time, **reading streak** tracking, favourites, and adjustable reading text size.
- **100% offline** — no account, no ads, no tracking. Optional tips via Google Play Billing.

## Tech stack

- Kotlin + Jetpack Compose (Material 3)
- Android App Widgets (`AppWidgetProvider` + RemoteViews) with WorkManager midnight updates
- Google Play Billing 8 (consumable tip products)
- Min SDK 26 (Android 8.0), target/compile SDK 36
- Unit tests for verse rotation, streak logic, billing tiers, and crash reporting

## Build

Requirements: JDK 17, Android SDK 36.

```bash
./gradlew testDebugUnitTest   # unit tests
./gradlew assembleDebug       # debug APK
```

Release builds are signed in CI from GitHub Secrets (keystore is never committed to this repository).

## Project structure

```
app/src/main/java/com/holybibleversewidgets/app/
├── billing/        Google Play Billing (tips)
├── crash/          On-device crash reporting (no third-party SDK)
├── data/           Verse repository, preferences, streak logic
├── model/          Verse + theme models
├── notifications/  Daily reminder scheduling
├── ui/             Compose screens and components
├── wallpaper/      Wallpaper rendering + setters
└── widget/         Home-screen widget providers + midnight updater
```

## Development history

This app was developed in a private repository from November 2026 and opened publicly in December 2026. Release history (Google Play closed testing):

- **v1.0.3 – v1.0.10** (Nov–Dec 2026) — core app: daily verse rotation, 4 widget sizes, themes, favourites, reminders
- **v1.0.11** (29 Nov 2026) — Google Play Billing tips, signed AAB CI pipeline, unit-test suite
- **v1.0.13** (Dec 2026) — 200 verses, resizable widgets, wallpaper fixes, public website launch

The app is in Google Play closed testing with a public website at https://holy-bible-verse-widgets.netlify.app. Development continues in the open in this repository.

## Contributing

Issues and pull requests are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first. Good first contributions: new verse topic filters, widget layout improvements, accessibility fixes, and translations of UI strings.

## Privacy

The app works fully offline and collects no personal data. See the privacy policy linked in the app's Settings screen.

## License

The King James Version text is public domain. Application code licensing: see [LICENSE](LICENSE).
