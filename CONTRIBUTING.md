# Contributing to WolfBoard

Thanks for taking an interest in WolfBoard.

## Report a bug or suggest a feature

Open an issue in the [WolfBoard issue tracker](https://github.com/WolfCody/Wolfboard/issues). For a useful bug report, include:

- WolfBoard commit or version, if known
- Device model and Android version
- Expected behaviour and what happened instead
- Minimal steps to reproduce the problem
- Relevant log output, after removing personal or sensitive data

Do not publish passwords, private messages, access tokens, signing keys, or unredacted personal data.

## Code changes

1. Create a focused branch from the development branch you are targeting.
2. Keep changes small enough to review.
3. Preserve upstream license headers and notices in derived files.
4. Do not add dependencies without documenting why they are needed.
5. Run the relevant Gradle checks and test the keyboard on an Android device when possible.
6. Open a pull request with a clear description, test results, and any known limitations.

## Development environment

The project currently uses the versions specified in its Gradle version catalogs. Use JDK 17, an Android SDK installation, and the Android NDK/CMake versions declared in `gradle/tools.versions.toml`.

Build a debug APK from the repository root:

```bash
./gradlew :app:assembleDebug
```

Run unit tests with:

```bash
./gradlew test
```

Some checks require a configured Android SDK/NDK and may not run in a minimal Termux environment.

## Project priorities

WolfBoard prioritizes reliable typing, low input latency, user privacy, Android compatibility, maintainable code, and a lean application package. Avoid removing a keyboard capability merely because it came from the upstream codebase; first confirm that it is unused and that no other feature depends on it.
