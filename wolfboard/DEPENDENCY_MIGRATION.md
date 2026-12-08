# Dependency migration plan

This document tracks the removal of legacy third-party integrations without destabilizing the keyboard or losing user settings.

## Safe removal completed

- The legacy FlorisBoard Addons Store entry point, remote extension-update lookup, and hard-coded beta store URL were removed. Local extension import, export, listing, and editing remain available.
- The `dev.patrickgold.compose.tooltip` library was used only by the Smartbar quick-action button. Its tooltip presentation has been replaced with the AndroidX Compose Material 3 tooltip API, and the Patrickgold tooltip dependency has been removed.
- The old haptic helper and vibration enum were removed as part of the FEEL stage. The manifest retains a merge-removal rule for `android.permission.VIBRATE`.

## Reproducible build pin

The source line originally referenced the unpublished snapshot `20251119T222500Z-SNAPSHOT`, which a clean GitHub Actions runner could not resolve. Pinning JetPref to the published `0.3.1` release made the artifacts resolvable, but that release pulls AndroidX 1.12 components requiring AGP 9.1 and compileSdk 37. This project currently uses AGP 8.12 and compileSdk 36, so the cleanup branch temporarily pins JetPref to the compatible published `0.3.0` release. This is only a reproducible-build compatibility pin; the JetPref migration is not complete.

## JetPref: do not remove until replaced

JetPref is not an isolated UI library. The current application uses it across the settings and preference architecture:

- `AppPrefs.kt` declares the preference model and its keys, types, defaults, custom serializers, and migration entries through JetPref annotations.
- `FlorisApplication.kt` initializes the preference store with JetPref's Android runtime before the settings UI is created.
- The KSP processor generates parts of the preference model and store integration.
- Many settings screens use JetPref state observation and preference composables for switches, lists, sliders, colors, dropdowns, and groups.
- Backup and restore use JetPref runtime storage/import APIs.
- The theme editor and localization flows use JetPref Material components such as dialogs, dropdowns, list items, and text fields.

Removing these artifacts from Gradle before replacing their functionality would break compilation and/or preference loading, settings screens, backups, and restore. It could also put existing user preferences at risk.

## Planned WolfBoard-owned replacement

1. **Inventory and freeze the schema.** Record every preference key, type, default, custom serializer, migration, storage filename, and backup representation. Add tests or fixtures for representative existing user data.
2. **Introduce a WolfBoard preference layer.** Build typed preference wrappers over maintained AndroidX DataStore APIs. Preserve existing persisted keys and conversion rules; do not silently reset values to defaults.
3. **Add WolfBoard Compose settings components.** Implement the common preference row, switch, list, slider, color, time, dropdown, dialog, and text-field patterns used by the current screens. Keep accessibility, keyboard navigation, and Material You behaviour.
4. **Migrate screens incrementally.** Move a small group of screens at a time and compare read/write behaviour against the legacy implementation.
5. **Preserve backup and restore compatibility.** Import existing archives, export equivalent values, and test round-trips across app versions. Keep recovery behaviour for unknown or removed preference keys.
6. **Remove JetPref and KSP last.** Delete the version aliases, artifacts, annotations, generated-model integration, and initialization only after the app contains no JetPref imports or generated references and the migration tests pass.

## Known compatibility issue

A previous development build encountered a runtime `NoSuchMethodError` in JetPref's Material dropdown integration involving `ExposedDropdownMenuBox`. The replacement settings components should use APIs aligned with the project's Compose BOM and be exercised on-device. Do not treat the old runtime failure as a reason to delete the preference system without migrating its data.

## Namespaces and extension identifiers

The Android `applicationId` is now WolfBoard-owned: release `com.dzekiwolf.wolfboard`, debug `com.dzekiwolf.wolfboard.debug`, and beta `com.dzekiwolf.wolfboard.beta`. The Gradle `namespace` and app source packages still use `dev.patrickgold.florisboard`; shared-library packages still use `org.florisboard.*`. Legacy extension IDs, MIME type, deep-link scheme, and Room schema class names also remain compatibility-sensitive. This is deliberate: an application ID change establishes a separate Android installation identity, while a source-namespace migration must be handled separately with manifest, database, extension, and backup compatibility tests.

## Acceptance criteria

- No JetPref imports or generated types remain in production source.
- Existing user preference values survive a clean upgrade and a backup/restore round-trip.
- All settings screens open, save values, and display correct defaults.
- No startup regression or settings-screen crash is introduced.
- The JetPref Gradle aliases and KSP processor can be removed without unresolved references.
