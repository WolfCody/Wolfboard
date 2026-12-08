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
- **Stage 3 — SMARTBAR:** implementation in review; active-word chip, context-aware candidates/actions switching, manual override, and sensitive-field guards are in `WOLFBOARD_STAGE_3_SMARTBAR.md`. CI and on-device acceptance are still pending.
- **Stage 4 — TRANSLATOR:** implemented (translate bar, Google/MyMemory, settings, new red-blue icon), awaiting CI and on-device acceptance; see `WOLFBOARD_STAGE_4_TRANSLATOR.md`.
- **Stage 5 — IDENTITY & RELEASE:** app branding, package identity decision, CI, signing, and release process.

See the root [ROADMAP.md](../ROADMAP.md) for the current status and acceptance expectations.

## Repository structure

- `app/` — Android application and keyboard implementation.
- `lib/` — shared Android, Compose, Kotlin, color, and theme infrastructure.
- `libnative/` — native integration.
- `gradle/` — Gradle wrapper and version catalogs.
- `wolfboard/` — WolfBoard-specific project documentation.

## Important migration note

The Android namespace and application ID still use the upstream package identity in this development line. Changing them is a separate migration because it affects Android component names, upgrades, stored preferences, providers, database schemas, and extension identifiers. Do not perform a global text replacement without a migration plan and tests.
