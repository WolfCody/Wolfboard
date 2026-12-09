# WolfBoard roadmap

WolfBoard is developed in small, reviewable stages. Stability, typing responsiveness, privacy, and a compact Android build take priority over adding features quickly.

## Stage 1 — LOOK

**Status: implemented in the development branch**

- WolfBoard red visual identity and theme.
- Refined key shapes, spacing, hints, and the one-handed panel.
- Preserve readable layouts and existing keyboard behaviour.

## Stage 2 — FEEL

**Status: implemented in the development branch; full device validation remains ongoing**

- Paw sounds for letter keys, with dedicated Space, Delete, and Enter sounds.
- No keyboard vibration or haptic input feedback.
- Informative long-press hints and tuned key spacing.
- Keep swipe gestures and input dispatch behaviour intact.

## Stage 3 — SMARTBAR

**Done — accepted on a device**

- Show word candidates while the user is composing text.
- Return to useful keyboard actions when there is no active composing text.
- Avoid empty candidate rows, flicker, and unnecessary layout changes.
- Keep suggestions responsive and respect the user's typing preferences.

## Stage 4 — TRANSLATOR

**Done — builds in CI and works on a device** (see `wolfboard/WOLFBOARD_STAGE_4_TRANSLATOR.md`)

- The translate button (globe) in the Smartbar opens a two-row translate bar inside the keyboard: language pair with swap, and the typed text. The translation appears underlined in the real field; Enter inserts it.
- Text is sent only after the user opens the bar and types in it. "Translate while typing" can be switched off, then text is sent only on the translate button or Enter.
- Never sends text from password, visible-password or incognito fields, or from non-text fields.
- A notice explains on first use that text leaves the device; the provider and behaviour are documented in `PRIVACY.md`.

## Stage 5 — IDENTITY & RELEASE

**Navigation-bar contrast fix and release 0.5.3 candidate prepared; CI and physical-device acceptance pending** (see `wolfboard/WOLFBOARD_STAGE_5_RELEASE.md`)

- WolfBoard name, version `0.5.3-wolf1`, red-blue icon, and in-app attribution are in place.
- Release application ID: `com.dzekiwolf.wolfboard` (debug and beta use `.debug` and `.beta` suffixes).
- Successful main CI automatically starts the signed release workflow and prepares a **draft stable release** tagged `v0.5.3-wolf1`.
- The draft remains unpublished until physical-device checks pass: install, keyboard activation, normal typing, translator privacy, and backup/restore.
- Old-package backup archives remain importable. See the install/backup migration notes in the README.

## Continuous engineering work

- Measure key-down-to-sound latency, key event handling, backspace repeat, and long-session stability.
- Prevent dropped or duplicated key presses and avoid regressions in typing responsiveness.
- Reduce APK size by removing genuinely unused code and dependencies, not by deleting features blindly.
- Replace legacy third-party integrations with WolfBoard-owned or AndroidX implementations after equivalent behaviour and tests exist.
- Preserve language layouts, accessibility, clipboard, emoji, gestures, and core keyboard functions during cleanup.

## Release policy

A milestone is not considered release-ready solely because its source changes are committed. Build checks, runtime tests, and real-device validation are required before calling it stable.
