# WolfBoard development overview

## Project purpose

WolfBoard is an Android keyboard project based on FlorisBoard v0.5.2. The goal is to evolve the inherited keyboard engine into a separately maintained product with WolfBoard-owned design, settings experience, integrations, and release process.

## Engineering priorities

1. Preserve reliable text input and existing essential keyboard capabilities.
2. Keep key handling responsive and avoid dropped or duplicated input events.
3. Keep personal text on-device unless the user explicitly requests a network feature.
4. Replace obsolete upstream services and third-party integrations with maintained WolfBoard or AndroidX implementations.
5. Keep the app lean without removing useful layouts, languages, accessibility, or keyboard tools.

## Current stages

- **Stage 1 — LOOK:** WolfBoard visual theme, key presentation, hints, and one-handed panel.
- **Stage 2 — FEEL:** PawSoundBank, key feedback sounds, no keyboard vibration, popup hints, and spacing adjustments.
- **Stage 3 — SMARTBAR:** done and accepted on a device; active-word chip, context-aware candidates/actions switching, manual override, and sensitive-field guards are in `WOLFBOARD_STAGE_3_SMARTBAR.md`.
- **Stage 4 — TRANSLATOR:** done, builds in CI and works on a device (translate bar, Google/MyMemory, settings, new red-blue icon); see `WOLFBOARD_STAGE_4_TRANSLATOR.md`.
- **Stage 5 — IDENTITY & RELEASE:** WolfBoard name, version `0.5.3-wolf1`, in-app credits, and persistent signing are implemented. Release ID is `com.dzekiwolf.wolfboard`; a successful main CI run prepares a draft stable release `v0.5.3-wolf1` that stays unpublished until device acceptance. See `WOLFBOARD_STAGE_5_RELEASE.md` and `SIGNING.md`.

See the root [ROADMAP.md](../ROADMAP.md) for the current status and acceptance expectations.

## Repository structure

- `app/` — Android application and keyboard implementation.
- `lib/` — shared Android, Compose, Kotlin, color, and theme infrastructure.
- `gradle/` — Gradle wrapper and version catalogs.
- `wolfboard/` — WolfBoard-specific project documentation.

## Android application identity

The release application ID is `com.dzekiwolf.wolfboard`; debug and beta use `.debug` and `.beta` suffixes. The internal Gradle namespace and source package paths remain upstream-compatible for now.

This is a separate Android install identity from the previous `dev.patrickgold.florisboard` app, so it does not update that installation in place. Export a backup from the old app, install WolfBoard, enable it again in Android keyboard settings, and import the backup. Restore accepts archives from both package families.

Keep upstream source namespaces, legacy extension identifiers, provider compatibility, and Room database schema history intact unless a separately planned migration and tests cover them.
