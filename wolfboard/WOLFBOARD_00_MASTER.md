# WolfBoard development guide

This document records the technical baseline and implementation direction for contributors. It describes the repository as it currently exists; planned work is identified separately from completed work.

## 1. Project baseline

- Project: WolfBoard
- Upstream foundation: FlorisBoard **v0.5.2**
- Upstream repository: https://github.com/florisboard/florisboard
- Android minimum SDK: 26
- Compile SDK: 36
- Target SDK: 36
- Android Gradle Plugin: 8.12.0
- Kotlin: 2.2.20
- CI JDK: 17
- Project version code/name in the current Gradle configuration: 117 / 0.5.2

The Android module still uses the upstream namespace and application ID, **dev.patrickgold.florisboard**. The debug variant appends **.debug**. A WolfBoard-specific package migration is not complete and must be planned as a separate compatibility change.

## 2. Design direction

The current visual direction is **Wolf Red**:

- Deep-black background with restrained red accents.
- Capsule-shaped keys with subtle borders and clear pressed states.
- Readable digit and punctuation hints.
- A slim, dark-gray one-handed panel.
- Fast, comfortable input with haptic feedback disabled by default.

Avoid changing established visual decisions without checking the Stage 1 notes and testing on a device.

## 3. Source map

The main Android application is under **app/**. Important source areas in the current upstream-based layout include:

| Area | Main source location |
| --- | --- |
| Application preferences | **app/src/main/kotlin/dev/patrickgold/florisboard/app/AppPrefs.kt** |
| Keyboard layout | **.../ime/text/keyboard/TextKeyboardLayout.kt** |
| Theme UI and styling | **.../ime/theme/** and **app/src/main/assets/ime/theme/** |
| One-handed panel | **.../ime/onehanded/** |
| Smartbar and candidates | **.../ime/smartbar/** |
| Input events and feedback | **.../ime/input/** |
| Popup UI | **.../ime/popup/** |
| NLP and suggestions | **.../ime/nlp/** |

The repository includes shared libraries and build modules in addition to the application. Preserve the existing module structure unless a change requires otherwise.

## 4. Stage 1 implementation values

The current LOOK stage includes:

- Main Wolf Red theme with capsule keys.
- Standard key fill: **#1f1f24**; function-key fill: **#2a2a30**; outline: **#3b3b43**.
- Key hint color: **#d2d2d8**, 13 sp, bold.
- Pressed key styling with a dark-red fill and red outline.
- One-handed panel background: **#121214**; button fill: **#222226**; icon foreground: **#b4b4ba**.
- Long-press default: 200 ms.
- Haptic-feedback preference default: disabled.
- One-handed mode scale default: 91, with the slider range extended to 94.

The original red theme variants are retained. The complete Stage 1 change list, static-check summary, and device checklist are in [WOLFBOARD_STAGE_1_LOOK.md](WOLFBOARD_STAGE_1_LOOK.md).

## 5. Planned implementation

### FEEL

The next stage is intended to:
- Integrate key sounds with controlled loading, playback, fallback, and cleanup.
- Remove vibration behavior and the related permission, not merely disable the default preference.
- Improve key popup content.
- Review touch-down/touch-up handling, key spacing, and gesture thresholds.

### SMARTBAR

The smartbar should distinguish active typing from an empty/editing state. Candidate content should appear while typing; quick-edit actions should return when the editor is empty. Avoid flicker and respect user preferences.

### TRANSLATOR

Translation should be explicitly triggered by the user by default. Never transmit text from password, visible-password, or incognito fields. Make the network behavior clear before the first request, keep network work off the UI thread, and handle errors and timeouts.

### BRAND & RELEASE

Finalize the app-facing name and icon, package/application ID, signing process, CI workflow, in-app attribution, and release checks. Treat a package ID change as a migration because Android will regard the new ID as a different app installation.

## 6. Build and validation

The CI workflow uses JDK 17, CMake/Ninja, and:

~~~bash
./gradlew clean assembleDebug
~~~

Expected debug APK output:

~~~text
app/build/outputs/apk/debug/app-debug.apk
~~~

Static checks can catch configuration and stylesheet mistakes, but they do not prove that the app compiles or behaves correctly. For every stage:

1. Run the relevant static checks.
2. Build the intended variant.
3. Install on a physical Android device.
4. Check keyboard enablement, typing, settings, layouts, popups, and input feedback.
5. Record failures and device/Android details before marking the stage complete.

Do not describe a stage as device-verified unless those checks were actually performed.

## 7. Attribution

Retain upstream copyright headers, license files, and notices. See [NOTICE-WOLFBOARD.md](NOTICE-WOLFBOARD.md) and the repository's [LICENSE](../LICENSE).
