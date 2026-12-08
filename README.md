# WolfBoard

<p align="center">
  <img src=".github/repo_icon.webp" alt="WolfBoard wolf signature" width="160" />
</p>

**WolfBoard** is an Android keyboard project in active development, with its own design, features, roadmap, and release process.

The repository is currently a development project. A stable public APK release has not been announced.

## Project status

The current development line includes:

- **LOOK:** WolfBoard's red visual theme, refined key appearance, key hints, and one-handed panel.
- **FEEL:** low-latency paw key sounds, dedicated sounds for Space/Delete/Enter, no keyboard vibration, and clearer long-press hints.
- **SMARTBAR:** word candidates while typing, quick actions when the field is empty.
- **TRANSLATOR:** a Gboard-style translate bar with a live preview in the real field (opt-in, see Privacy).
- **IDENTITY & RELEASE:** WolfBoard name and icon, version `0.5.2-wolf1`, optional persistent signing key, and a manual release workflow.
- Existing keyboard foundations are being retained while WolfBoard-specific code replaces legacy project integrations.

The package ID is still the inherited one; changing it is a separate, deliberate decision. See [ROADMAP.md](ROADMAP.md).

## Core keyboard capabilities

The project retains the underlying keyboard engine and its existing facilities, including multiple layouts, language switching, emoji input, clipboard tools, themes, gestures, and extension import. These inherited capabilities are being reviewed and adapted rather than removed simply because they originated in the upstream project.

## Build from source

Use a development machine with:

- JDK 17
- Android SDK with the project compile SDK
- Android NDK and CMake versions declared in `gradle/tools.versions.toml`
- Git and the bundled Gradle wrapper

Build a debug APK from the repository root:

```bash
./gradlew :app:assembleDebug
```

The output is normally written under `app/build/outputs/apk/debug/`.

### GitHub Actions

- Every push to `main` runs **WolfBoard CI** (unit tests + debug APK, artifact `wolfboard-debug-apk`).
- With the signing secrets from [wolfboard/SIGNING.md](wolfboard/SIGNING.md) every build is signed with the same key, so a new APK installs over the old one and keeps the settings. Without them the APK gets a temporary debug key and the previous build must be uninstalled first.
- **WolfBoard Release** (manual, Actions tab) builds the minified, signed release APK.

Do not commit signing keys, local SDK configuration, generated build output, or personal Gradle properties.

## Privacy

The current development snapshot includes an opt-in translator bar that sends the text typed in it to a translation service. Read [PRIVACY.md](PRIVACY.md) for the current development privacy notice and its scope.

## Feedback and bug reports

Please report bugs and suggest improvements through [WolfBoard Issues](https://github.com/WolfCody/Wolfboard/issues). Include the WolfBoard version, Android version, device model, and steps to reproduce. Do not attach passwords, private messages, or other sensitive content.

## License and credits

WolfBoard is distributed under the Apache License 2.0. This project is based on FlorisBoard v0.5.2 by the FlorisBoard Contributors; upstream copyright and license notices are retained in source files where required. The same credits are shown in the app under Settings > About > License and credits. See [LICENSE](LICENSE) and [wolfboard/NOTICE-WOLFBOARD.md](wolfboard/NOTICE-WOLFBOARD.md).
