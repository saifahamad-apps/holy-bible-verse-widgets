# Contributing to Holy Bible Verse Widgets

Thanks for your interest in contributing! This project is maintained by a solo developer, so clear, focused contributions help a lot.

## Ways to contribute

- **Bug reports** — use the Bug Report issue template. Include your Android version, device, app version, and steps to reproduce.
- **Feature requests** — use the Feature Request template and explain the use case.
- **Code** — pick an open issue (look for `good first issue`), or open one first for larger changes.
- **Verse data** — corrections to verse references/text (KJV, public domain) are welcome; cite the reference (e.g. `Psalm 29:11`).

## Development setup

1. Install JDK 17 and Android SDK 36.
2. Clone the repository and open it in Android Studio (Ladybug or newer), or build from the CLI:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

3. Run the unit tests before opening a pull request. New logic (verse rotation, streaks, billing tiers) should come with tests.

## Pull request guidelines

- Keep PRs small and focused on one change.
- Follow the existing code style (Kotlin official style, Compose Material 3).
- Do not commit keystores, `local.properties`, API keys, or any secret. Signing happens in CI from GitHub Secrets.
- Describe what changed and how you tested it. Screenshots help for UI changes.

## Code of conduct

Be kind and respectful. This is a faith-adjacent project used by people of many backgrounds; keep discussion welcoming and on-topic.
