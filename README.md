<div align="center">

# 🐺 WolfBoard

**Your keyboard. Your way.**

An independent Android keyboard project built on the open-source
[FlorisBoard v0.5.2](https://github.com/florisboard/florisboard) codebase.

[![Android CI](https://github.com/WolfCody/Wolfboard/actions/workflows/android.yml/badge.svg?branch=main)](https://github.com/WolfCody/Wolfboard/actions/workflows/android.yml)
[![Android](https://img.shields.io/badge/platform-Android%208%2B-3DDC84?logo=android&logoColor=white)](#requirements)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)

</div>

> **Unofficial project:** WolfBoard is independently developed. It is not an official FlorisBoard release and is not affiliated with, endorsed by, or maintained by the FlorisBoard developers.

## About

WolfBoard is a customized Android keyboard project focused on a distinctive dark interface, a red accent palette, comfortable key shapes, and practical one-handed use.

The project currently uses **FlorisBoard v0.5.2** as its technical foundation. It is being developed in stages; the current work is an early development build, not a finished production release.

## What is different

The first development stage, **LOOK**, introduces the current visual direction:

- **Wolf Red theme** — a deep-black background with restrained red accents.
- **Capsule-shaped keys** — rounded key surfaces, subtle outlines, and clear pressed states.
- **Readable key hints** — larger, brighter digit and punctuation hints.
- **Refined one-handed panel** — a slimmer dark-gray panel instead of a bright accent-colored strip.
- **Typing defaults** — a shorter 200 ms long-press delay and haptic feedback disabled by default.

The original red theme variants are retained alongside Wolf Red. See the [Stage 1 notes](wolfboard/WOLFBOARD_STAGE_1_LOOK.md) for the exact visual values and implementation details.

## Project status

| Area | Status |
| --- | --- |
| Stage 1 — LOOK | Implemented and statically reviewed |
| Gradle build | Not yet confirmed for this WolfBoard revision |
| Real-device testing | Pending |
| Stage 2 — FEEL | Planned |
| Stages 3–5 | Planned |

> **Important:** Static review is not the same as a successful build or device test. No stable release or verified APK is being advertised here. Check the Actions workflow and this README for updated validation status before using a build as a daily keyboard.

The app's Android namespace and application ID still use the upstream **dev.patrickgold.florisboard** identity. A complete WolfBoard app identity, signing setup, and release process are future work.

## Roadmap

Development is split into focused stages:

1. **LOOK** — theme, key styling, hints, and one-handed panel.
2. **FEEL** — audio feedback, haptic behavior, popups, and input tuning.
3. **SMARTBAR** — improve the balance between typing candidates and quick actions.
4. **TRANSLATOR** — add manually triggered text translation with safeguards for sensitive input fields.
5. **BRAND & RELEASE** — finalize app identity, signing, CI, credits, and release packaging.

See the full [WolfBoard roadmap](ROADMAP.md).

## Build from source

WolfBoard is currently intended to be built from source.

### Requirements

- JDK 17
- Android SDK with the configured Android 36 platform and build tools
- CMake and Ninja (also required by the repository's CI workflow)
- A compatible environment for the Gradle wrapper

### Build a debug APK

Clone the repository and build the debug variant:

~~~bash
git clone https://github.com/WolfCody/Wolfboard.git
cd Wolfboard
./gradlew clean assembleDebug
~~~

The expected APK output is:

~~~text
app/build/outputs/apk/debug/app-debug.apk
~~~

The CI workflow runs the same Gradle task on pull requests and pushes to **main**. A successful workflow run is the place to verify whether a given revision builds.

### Package identity

The debug variant currently uses:

~~~text
dev.patrickgold.florisboard.debug
~~~

The release variant retains the upstream application ID:

~~~text
dev.patrickgold.florisboard
~~~

These identifiers have not yet been migrated to a WolfBoard-specific package name. Do not assume that a debug build is a final branded release.

## Development notes

- [Development guide](wolfboard/WOLFBOARD_00_MASTER.md) — project structure, implementation notes, technical decisions, and validation rules.
- [Stage 1 — LOOK](wolfboard/WOLFBOARD_STAGE_1_LOOK.md) — implemented theme and keyboard appearance changes.
- [Stage 1 patch](wolfboard/patches/stage1.patch) — source diff for the first stage.
- [Project notice](wolfboard/NOTICE-WOLFBOARD.md) — upstream origin and attribution information.

## Contributing

Bug reports, feature proposals, and pull requests should follow the [WolfBoard contribution guidelines](CONTRIBUTING.md). Please remove typed private content and personal data from logs and screenshots.

## Credits and license

WolfBoard builds on [FlorisBoard](https://github.com/florisboard/florisboard), an open-source Android keyboard. Thanks to the FlorisBoard contributors and the upstream open-source ecosystem.

The repository includes code derived from FlorisBoard and retains its upstream copyright and license notices. The applicable license text is provided in [LICENSE](LICENSE); see the [WolfBoard project notice](wolfboard/NOTICE-WOLFBOARD.md) for additional attribution context.

---

<div align="center">

**WolfBoard** · Independent development by [@WolfCody](https://github.com/WolfCody)

</div>
