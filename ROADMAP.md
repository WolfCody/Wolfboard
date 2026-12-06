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

**Planned**

- Show word candidates while the user is composing text.
- Return to useful keyboard actions when there is no active composing text.
- Avoid empty candidate rows, flicker, and unnecessary layout changes.
- Keep suggestions responsive and respect the user's typing preferences.

## Stage 4 — TRANSLATOR

**Planned**

- Open a translator inside the keyboard rather than launching a separate app.
- Provide source/target language selection, swap, preview, and an explicit insert/replace action.
- Do not translate automatically or transmit text without a user action.
- Never send text from password, visible-password, or incognito fields.
- Explain when text leaves the device and document the selected translation provider before release.

## Stage 5 — IDENTITY & RELEASE

**Planned**

- Finalize WolfBoard name, icons, application identity, and versioning.
- Decide package-ID migration separately because changing it affects installation, upgrades, and existing preferences.
- Set up reproducible CI builds and a secure signing process.
- Publish release notes, privacy information, and required license notices.

## Continuous engineering work

- Measure key-down-to-sound latency, key event handling, backspace repeat, and long-session stability.
- Prevent dropped or duplicated key presses and avoid regressions in typing responsiveness.
- Reduce APK size by removing genuinely unused code and dependencies, not by deleting features blindly.
- Replace legacy third-party integrations with WolfBoard-owned or AndroidX implementations after equivalent behaviour and tests exist.
- Preserve language layouts, accessibility, clipboard, emoji, gestures, and core keyboard functions during cleanup.

## Release policy

A milestone is not considered release-ready solely because its source changes are committed. Build checks, runtime tests, and real-device validation are required before calling it stable.
