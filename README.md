<div align="center">
  <img src="docs/media/wolfboard-hero.webp" alt="WolfBoard wolf mascot artwork" width="420" />
  <h1>WolfBoard</h1>
  <p><strong>A wolf-inspired Android keyboard with a bold red identity.</strong></p>
  <p>Personalized look. Familiar typing tools. A keyboard project built with its own character.</p>
  <p>
    <a href="https://github.com/WolfCody/Wolfboard/actions/workflows/android.yml"><img alt="WolfBoard CI" src="https://github.com/WolfCody/Wolfboard/actions/workflows/android.yml/badge.svg?branch=main" /></a>
    <a href="LICENSE"><img alt="Apache 2.0 license" src="https://img.shields.io/badge/license-Apache--2.0-blue.svg" /></a>
    <img alt="Android" src="https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white" />
    <img alt="Version 0.5.3-wolf1" src="https://img.shields.io/badge/version-0.5.3--wolf1-8B1D2C" />
  </p>
  <p>
    <a href="docs/index.html">Project page</a> ·
    <a href="https://github.com/WolfCody/Wolfboard/releases">Releases</a> ·
    <a href="https://github.com/WolfCody/Wolfboard/actions">Builds</a> ·
    <a href="#features">Features</a> ·
    <a href="#privacy">Privacy</a>
  </p>
</div>

---

## About

**WolfBoard** is an independent Android keyboard project based on FlorisBoard v0.5.2, with its own Wolf Red identity and a focused set of WolfBoard-specific improvements.

### Current release status

| Item | Value |
| --- | --- |
| App version | <code>0.5.3-wolf1</code> |
| Android version code | <code>118</code> |
| Release application ID | <code>com.dzekiwolf.wolfboard</code> |
| Minimum Android version | Android 8.0 (API 26) |
| Release state | **Draft stable candidate `v0.5.3-wolf1`; `v0.5.2-wolf1` remains the latest published stable until device checks pass** |

A signed stable release candidate (`v0.5.3-wolf1`) is prepared automatically after a successful Android CI run on `main`. The previously published `v0.5.2-wolf1` remains the latest public stable release until the new candidate passes physical-device acceptance and is published. The workflow runs unit tests, builds the minified APK, verifies the persistent WolfBoard signing certificate, and attaches the APK to a draft GitHub Release.

## Features

| Area | What is included |
| --- | --- |
| **LOOK** | Wolf Red visual identity, refined key appearance, key hints, and a one-handed panel with adjustable keyboard width |
| **FEEL** | Paw key sounds, dedicated Space/Delete/Enter sounds, no keyboard vibration, and clearer long-press hints |
| **SMARTBAR** | Word candidates while typing and quick actions when the input field is empty |
| **TRANSLATOR** | An opt-in translation bar with a live preview in the actual text field |
| **JACK COMPANION** | Animated wolf companion card in the keyboard settings |
| **KEYBOARD ENGINE** | Multiple layouts, language switching, emoji input, clipboard tools, themes, gestures, and extension import |

## First install and backup

The WolfBoard release ID is <code>com.dzekiwolf.wolfboard</code>. It is intentionally different from the previous <code>dev.patrickgold.florisboard</code> ID, so Android treats it as a separate app.

When moving from the previous package:

1. Export a backup in the old app (Settings → Advanced → Backup).
2. Install the WolfBoard APK.
3. Enable **WolfBoard** again in Android's keyboard settings and select it as the active keyboard.
4. Import the backup in WolfBoard.

Keep the previous installation until the new one has been checked. The restore flow accepts backups from the old and new package families.

## Build from source

### Requirements

- JDK 17
- Android SDK with the project's compile SDK
- Android NDK and CMake versions declared in <code>gradle/tools.versions.toml</code>
- Git

### Build a debug APK

Clone the repository with its submodules, then build from the repository root:

    git clone --recurse-submodules https://github.com/WolfCody/Wolfboard.git
    cd Wolfboard
    ./gradlew clean :app:testDebugUnitTest :app:assembleDebug

The debug APK is normally created at:

    app/build/outputs/apk/debug/app-debug.apk

## GitHub Actions and APK signing

### Continuous integration

**WolfBoard CI** runs for pushes to <code>main</code>, pull requests targeting <code>main</code>, and manual dispatch. It validates the Gradle wrapper, runs debug unit tests, builds the debug APK, verifies its signature where applicable, and uploads the artifact.

### Stable release draft

**WolfBoard Release** runs automatically after a successful **WolfBoard CI** run on `main`, and can also be started manually. It runs unit tests, builds the minified signed APK, verifies the persistent WolfBoard certificate, and creates a **draft stable release** tagged <code>v0.5.3-wolf1</code> with the APK attached. The draft is not public. Install it on a physical device, verify normal typing, the translator, and the dark system navigation area, and test backup/restore before publishing it.

The workflow requires the signing secrets described in [the signing guide](wolfboard/SIGNING.md). The private keystore and passwords must never be committed to this repository.

### Project page

The responsive project page is in [docs/index.html](docs/index.html). GitHub Pages deployment is configured in [publish-page.yml](.github/workflows/publish-page.yml). Follow [the one-time Pages setup](docs/PUBLISHING.md) if the repository has not enabled GitHub Pages yet.

## Privacy

Ordinary keyboard typing stays on the device. The translator is opt-in: when it is opened, text typed into the translation field (and any selected text brought into it) is sent to the configured translation provider. Translation services have their own privacy policies and may log requests and IP addresses. Read [PRIVACY.md](PRIVACY.md) before enabling the translator.

## Project documents

| Document | Description |
| --- | --- |
| [ROADMAP.md](ROADMAP.md) | Project direction and planned work |
| [docs/releases/v0.5.3-wolf1.md](docs/releases/v0.5.3-wolf1.md) | Draft release notes |
| [wolfboard/THEMES.md](wolfboard/THEMES.md) | Theme notes and customization details |
| [LANGUAGEPACKS.md](LANGUAGEPACKS.md) | Language-pack information |
| [wolfboard/SIGNING.md](wolfboard/SIGNING.md) | Persistent APK signing setup |
| [wolfboard/NOTICE-WOLFBOARD.md](wolfboard/NOTICE-WOLFBOARD.md) | WolfBoard attribution and notices |
| [PRIVACY.md](PRIVACY.md) | Development privacy notice |

## Feedback

Found a bug or have an idea? Open an issue in [WolfBoard Issues](https://github.com/WolfCody/Wolfboard/issues). Include the WolfBoard version, Android version, device model, and steps to reproduce. Do not include passwords, private messages, or other sensitive information.

## License and credits

WolfBoard is distributed under the **Apache License 2.0**. It is based on **FlorisBoard v0.5.2** by the FlorisBoard Contributors. Upstream copyright and license notices are retained where required. See [LICENSE](LICENSE) and [wolfboard/NOTICE-WOLFBOARD.md](wolfboard/NOTICE-WOLFBOARD.md).
