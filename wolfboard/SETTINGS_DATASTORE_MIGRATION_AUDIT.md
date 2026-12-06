# WolfBoard settings storage migration: source audit and safety contract

**Status:** audit and architecture plan only. This document does not change runtime preference storage.
**Audited source revision:** `main` at `fb88f21644df44c4ff2a967dff692bd8ba156e4c` (2026-12-06).
**Goal:** replace JetPref with a WolfBoard-owned settings layer backed by AndroidX DataStore without resetting, corrupting, or silently dropping existing settings and backups.

## 1. Current preference schema

The current model is declared in `app/src/main/kotlin/dev/patrickgold/florisboard/app/AppPrefs.kt`.

- `FlorisPreferenceStore` is created with `jetprefDataStoreOf(FlorisPreferenceModel::class)`.
- `FlorisPreferenceModel.NAME` is `florisboard-app-prefs`.
- There are **138 active preference keys** across **17 groups**.
- The model is generated from the `@Preferences` declaration by the JetPref KSP processor.

| Value type | Active keys |
| --- | ---: |
| Boolean | 61 |
| Enum | 38 |
| Int | 23 |
| Custom serialized value | 6 |
| String | 5 |
| Float | 2 |
| Long | 1 |
| LocalTime | 2 |
| **Total** | **138** |

Current groups: `clipboard`, `correction`, `devtools`, `dictionary`, `emoji`, `gestures`, `glide`, `inputFeedback`, `internal`, `keyboard`, `localization`, `other`, `physicalKeyboard`, `smartbar`, `spelling`, `suggestion`, and `theme`.

Six custom preferences currently use four serializer implementations: `EmojiHistory.Serializer`, `ColorPreferenceSerializer`, `QuickActionArrangement.Serializer`, and `ExtensionComponentName.Serializer`. The new layer must preserve each serializer's representation and default behaviour, not merely its Kotlin type.

## 2. Existing initialization contract

`FlorisApplication.init()` calls `FlorisPreferenceStore.initAndroid(context, datastoreName = FlorisPreferenceModel.NAME)` from the application coroutine scope and only then raises `preferenceStoreLoaded`.

The replacement must preserve a single application-scoped store instance and a clear readiness signal. Keyboard services and settings UI must not observe a half-imported store or read defaults before migration finishes.

The current Gradle catalog uses JetPref `0.3.0`, AGP `8.12.0`, Kotlin `2.2.20`, KSP `2.2.20-2.0.3`, and Compose BOM `2025.11.00`. The dependency compatibility note in `DEPENDENCY_MIGRATION.md` explains why the JetPref `0.3.0` pin was used. Do not raise the build toolchain solely to make an intermediate JetPref version work.

## 3. Existing key migrations that must be preserved

The current `FlorisPreferenceModel.migrate()` has **24 legacy key cases**. They are not disposable cleanup code; existing installations may still contain these names.

| Legacy key(s) | Required conversion |
| --- | --- |
| `media__emoji_recently_used` | Convert the semicolon-separated recent emoji list into `EmojiHistory` and serialize it as `emoji__history_data`. |
| `media__emoji_recently_used_max_size` | Rename to `emoji__history_recent_max_size`. |
| `advanced__settings_theme`, `advanced__accent_color`, `advanced__settings_language`, `advanced__show_app_icon` | Rename into the `other__*` keys. |
| `advanced__incognito_mode`, `advanced__force_incognito_mode_from_dynamic` | Rename into the corresponding `suggestion__*` keys. |
| `suggestion__clipboard_content_enabled`, `suggestion__clipboard_content_timeout` | Rename into `clipboard__suggestion_enabled` and `clipboard__suggestion_timeout`. |
| `keyboard__one_handed_mode` | Reset the old `OFF` value; otherwise preserve the value. |
| `smartbar__action_arrangement` | Deserialize, migrate the old compact-layout action, ensure language-switch/forward-delete/hide-keyboard actions exist, remove duplicates, and serialize with the current JSON config. |
| `theme__editor_display_colors_as` | Convert the old `RGBA` representation to the current color representation; other values resolve to HEX. |
| `clipboard__sync_to_floris`, `clipboard__sync_to_system` | Convert old boolean strings into the current `ClipboardSyncBehavior` enum names and change the persisted type to string. |
| `clipboard__num_history_grid_columns_portrait`, `clipboard__num_history_grid_columns_landscape` | Rename to the current `clipboard__history_num_grid_columns_*` keys. |
| `clipboard__clean_up_old`, `clipboard__clean_up_after` | Rename to the current old-history cleanup keys. |
| `clipboard__auto_clean_sensitive`, `clipboard__auto_clean_sensitive_after` | Rename to the current sensitive-history cleanup keys. |
| `clipboard__limit_history_size`, `clipboard__max_history_size` | Rename to the current history size-limit keys. |
| `clipboard__clear_primary_clip_deletes_last_item` | Rename to `clipboard__clear_primary_clip_affects_history_if_unpinned`. |

Retain these conversions in a tested migration layer until the supported upgrade path and legacy backup fixtures prove they are no longer needed. Do not copy the migration comments' old target-version hints as an automatic deletion schedule.

## 4. Backup and restore contract

The current backup and restore screens call JetPref's `export()` and `import()` APIs through `FileBasedStorage`.

The preference backup file is built under the `jetpref_datastore` directory using the store name `florisboard-app-prefs` and JetPref's `JETPREF_FILE_EXT` constant. The exact extension and serialized file format must be verified against the pinned JetPref artifact before writing a legacy-file converter; do not infer either from the directory name.

The Android backup rules currently include:
- `root/jetpref_datastore` for the current preference store;
- `file/ime` for keyboard and theme extension data;
- `database/floris_user_dictionary` for the user dictionary.

The Android 12+ `data-extraction-rules` include the same data for both cloud backup and device transfer.

Restore defaults to `ImportStrategy.Merge` and also supports `ImportStrategy.Erase`. The replacement must preserve both semantics, the current archive metadata checks, and the other backup categories (keyboard/theme extensions and clipboard history/media). A settings migration must not accidentally turn a preference-only restore into a wipe of unrelated app data.

### Required backup transition

1. Continue to import existing JetPref-based ZIP archives.
2. Define a versioned WolfBoard-owned preference export format for new archives, with explicit schema version and typed values.
3. Verify old-to-new and new-to-new round trips, including both Merge and Erase modes.
4. Keep the old `root/jetpref_datastore` backup include during the compatibility window.
5. If the new DataStore file uses the standard `filesDir/datastore` location, add that location to both `backup_rules.xml` and `xml-v31/backup_rules.xml` for cloud backup and device transfer. Do not silently move storage outside the backup policy.

## 5. Proposed WolfBoard-owned architecture

Use AndroidX Preferences DataStore as the initial candidate because the current settings are a typed key/value model with named keys, defaults, and a small number of custom values. Restore type safety at the WolfBoard boundary with typed key definitions and serializers; do not expose untyped `Preferences` maps to UI or IME code.

The implementation should provide:

- one application-scoped DataStore instance;
- a typed `WolfPreferenceKey<T>` (or equivalent) describing stable key name, type, default, and encode/decode behaviour;
- `Flow<T>` reads and suspendable write/reset operations;
- typed serializers for enums, `LocalTime`, `EmojiHistory`, `Color`, `QuickActionArrangement`, and `ExtensionComponentName`;
- a store readiness/migration status that startup can await;
- a versioned schema and a versioned export representation for backup/restore;
- WolfBoard-owned Compose Material 3 preference components.

The concrete DataStore artifact version and file location must be selected only after the dependency graph is checked against the pinned AGP/SDK/Compose toolchain and the backup policy. See the official [DataStore architecture guide](https://developer.android.com/topic/libraries/architecture/datastore) and [Preferences DataStore API](https://developer.android.com/reference/androidx/datastore/preferences/core/PreferenceDataStoreFactory).

### Legacy data cutover: do not guess the on-disk format

Before implementing a converter, inspect the exact JetPref `0.3.0` runtime/source and capture a real test fixture from a development installation. Determine the serializer, filename extension, key/type encoding, null/default representation, and how `export()` handles unknown keys.

The migration must be idempotent and recoverable:
1. Keep the legacy source untouched while extracting and validating its values.
2. Convert through an explicit compatibility adapter; do not rename or reinterpret the old file as a DataStore file.
3. Write the destination store as one transaction.
4. Compare the migrated keys, types, and values against the source snapshot.
5. Set the migration-complete marker only after the comparison and write succeed.
6. On failure, leave the old store and marker untouched so the next launch can safely retry.
7. Preserve unknown legacy entries in a documented compatibility area or retain a legacy import path; never silently discard them.

AndroidX DataStore requires a single active instance per file, and migrations must tolerate being invoked more than once. Follow those constraints when implementing the owner and migration path; see the [PreferenceDataStoreFactory API contract](https://developer.android.com/reference/androidx/datastore/preferences/core/PreferenceDataStoreFactory).

## 6. Compose UI replacement

JetPref is used beyond persistence. The application currently depends on:
- `jetpref-datastore-model` for model/runtime types;
- `jetpref-datastore-model-processor` for KSP-generated model integration;
- `jetpref-datastore-ui` for Compose state and preference UI integration;
- `jetpref-material-ui` for Material widgets.

Replace the UI incrementally with WolfBoard-owned wrappers around AndroidX Compose Material 3. At minimum, inventory and cover: standard preference rows, switches, radio/list dialogs, dropdowns, text fields with validation, sliders, color picker, time input, grouped rows, and read-only information items. Preserve disabled/visibility conditions, summaries, accessibility semantics, keyboard navigation, and Material You theming.

Migrate a small group of screens at a time. A screen is complete only when reads, writes, reset-to-default behaviour, process recreation, and screen navigation all work against the new store.

## 7. Dependency removal boundary

JetPref must remain until:
- no production source imports its model, runtime, UI, or Material packages;
- all 138 settings have typed replacement definitions;
- custom serializers and all 24 legacy key cases have tests;
- old ZIP import and new ZIP round-trip tests pass;
- app startup and all migrated settings screens pass CI and on-device checks.

**KSP itself must not be removed with JetPref.** `app/build.gradle.kts` also applies KSP to `androidx.room:room-compiler`. Only the JetPref processor dependency can be removed as part of this migration; keep the KSP plugin and Room compiler integration unless Room's code generation is separately replaced.

## 8. Acceptance checklist for the migration PRs

- [ ] Schema manifest covers all 138 keys, their types, defaults, and serializers.
- [ ] Golden fixtures exist for legacy store files and legacy backup ZIPs.
- [ ] Every one of the 24 old-key conversion cases has a unit test.
- [ ] Each custom serializer has encode/decode and invalid-data tests.
- [ ] Migration is idempotent and retry-safe; failed migration never deletes the source.
- [ ] Merge and Erase restore semantics are tested.
- [ ] Existing backup categories still restore independently.
- [ ] New DataStore path is included in cloud and device-transfer backup rules.
- [ ] All screens are migrated from JetPref UI/state APIs.
- [ ] No production JetPref imports or generated references remain.
- [ ] JetPref dependencies are removed while KSP/Room remains buildable.
- [ ] Clean install, upgrade install, process restart, keyboard startup, and on-device settings checks pass.

**This audit intentionally does not implement the migration or remove JetPref.** The next code change should be a small, testable schema/store foundation plus legacy fixtures—not a bulk replacement of all settings screens.
