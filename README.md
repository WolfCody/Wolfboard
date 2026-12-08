<div align="center">
  <img src="docs/media/wolfboard-hero.webp" alt="WolfBoard wolf mascot artwork" width="420" />
  <h1>WolfBoard</h1>
  <p><strong>A wolf-inspired Android keyboard with a bold red identity.</strong></p>
  <p>Personalized look. Familiar typing tools. A keyboard project built with its own character.</p>
  <p>
    <a href="https://github.com/WolfCody/Wolfboard/actions/workflows/android.yml"><img alt="WolfBoard CI" src="https://github.com/WolfCody/Wolfboard/actions/workflows/android.yml/badge.svg?branch=main" /></a>
    <a href="LICENSE"><img alt="Apache 2.0 license" src="https://img.shields.io/badge/license-Apache--2.0-blue.svg" /></a>
    <img alt="Android" src="https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white" />
    <img alt="Version 0.5.2-wolf1" src="https://img.shields.io/badge/version-0.5.2--wolf1-8B1D2C" />
  </p>
  <p>
    <a href="#features">Features</a> ·
    <a href="#build-from-source">Build</a> ·
    <a href="#privacy">Privacy</a> ·
    <a href="#project-documents">Project docs</a>
  </p>
</div>

---

## About

**WolfBoard** is an Android keyboard project based on FlorisBoard v0.5.2, with a distinct visual identity and a focused set of WolfBoard-specific improvements.

The project is in active development. **A stable public APK release has not been announced.** The inherited keyboard engine and its existing capabilities are being retained and reviewed while the WolfBoard experience is refined.

## Features

| Area | What is included |
| --- | --- |
| **LOOK** | A red visual theme, refined key appearance, key hints, and a one-handed panel |
| **FEEL** | Low-latency paw key sounds, dedicated Space/Delete/Enter sounds, no keyboard vibration, and clearer long-press hints |
| **SMARTBAR** | Word candidates while typing and quick actions when the input field is empty |
| **TRANSLATOR** | An opt-in translation bar with a live preview in the actual text field |
| **KEYBOARD ENGINE** | Multiple layouts, language switching, emoji input, clipboard tools, themes, gestures, and extension import |

## Build from source

### Requirements

- JDK 17
- Android SDK with the project's compile SDK
- Android NDK and CMake versions declared in `gradle/tools.versions.toml`
- Git

### Build a debug APK

Clone the repository with its submodules, then build from the repository root:

```bash
git clone --recurse-submodules https://github.com/WolfCody/Wolfboard.git
cd Wolfboard
./gradlew :app:assembleDebug
```

The debug APK is normally created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions and APK signing

### Continuous integration

**WolfBoard CI** runs for pushes to `main`, pull requests targeting `main`, and manual dispatch. It validates the Gradle wrapper, runs the debug unit tests, builds the debug APK, and uploads the `wolfboard-debug-apk` artifact.

### Release build

**WolfBoard Release** is a separate manual workflow. It builds the minified release APK and uploads the `wolfboard-release-apk` artifact. It requires the persistent signing secrets described in [the signing guide](wolfboard/SIGNING.md).

The release build has **not yet been validated on a physical device**. Treat it as a test build until that check is completed.

### Keeping the same signing key

A stable signing key lets Android install future APKs as updates instead of treating each build as a different app. The private keystore and passwords must stay outside the repository; configure them as GitHub Actions secrets by following [wolfboard/SIGNING.md](wolfboard/SIGNING.md).

Never commit `.jks` files, signing-password files, or secret values.

## Privacy

The translator is opt-in. When it is used, the text entered into its translation field is sent to the configured translation service. Read [PRIVACY.md](PRIVACY.md) for the development privacy notice and its exact scope.

## Project documents

| Document | Description |
| --- | --- |
| [ROADMAP.md](ROADMAP.md) | Project direction and planned work |
| [wolfboard/THEMES.md](wolfboard/THEMES.md) | Theme notes and customization details |
| [LANGUAGEPACKS.md](LANGUAGEPACKS.md) | Language-pack information |
| [wolfboard/SIGNING.md](wolfboard/SIGNING.md) | Persistent APK signing setup |
| [wolfboard/NOTICE-WOLFBOARD.md](wolfboard/NOTICE-WOLFBOARD.md) | WolfBoard attribution and notices |
| [PRIVACY.md](PRIVACY.md) | Development privacy notice |

## Feedback

Found a bug or have an idea? Open an issue in [WolfBoard Issues](https://github.com/WolfCody/Wolfboard/issues). Include the WolfBoard version, Android version, device model, and steps to reproduce. Do not include passwords, private messages, or other sensitive information.

## License and credits

WolfBoard is distributed under the **Apache License 2.0**. It is based on **FlorisBoard v0.5.2** by the FlorisBoard Contributors. Upstream copyright and license notices are retained where required. See [LICENSE](LICENSE) and [wolfboard/NOTICE-WOLFBOARD.md](wolfboard/NOTICE-WOLFBOARD.md).
