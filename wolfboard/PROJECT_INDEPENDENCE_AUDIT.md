# WolfBoard project-independence audit

**Audit baseline:** `main` at `7ec824e881927ed8629a3697d809272fdd037945`  
**Scope:** repository identity, source namespaces, legacy protocol identifiers, generated resources, and upstream attribution.  
**Status:** this audit records the current repository identity and compatibility boundaries. It is not a substitute for namespace, database, extension, or backup migration tests.

## Findings

The recursive Git tree contains 1,047 entries. A broad path scan found 669 matches for legacy `florisboard`, `Floris`, or `patrickgold` naming (files and directories; categories below overlap).

| Area | Observed state |
|---|---|
| App source package | `app/src/main/kotlin/dev/patrickgold/florisboard`; 291 matching paths including 228 files |
| Shared library source packages | `lib/*/src/.../org/florisboard`; the screenshot's `lib/android/src/main/kotlin/org/florisboard` is a real Kotlin package tree, not an accidental empty folder |
| App identity | `applicationId` is `com.dzekiwolf.wolfboard` (debug `.debug`, beta `.beta`); Gradle `namespace` remains `dev.patrickgold.florisboard` |
| Library namespaces | Android, color, compose, Kotlin, native, and Snygg modules still use the `org.florisboard` namespace family |
| Android manifest | Fully qualified component classes, `FlorisAppTheme`, `floris_app_name`, `floris_app_icon`, the `ui://florisboard` deep-link host, and the legacy extension MIME type remain |
| Bundled extension assets | IDs under `org.florisboard.*` remain in keyboard, language-pack, and theme asset paths |
| Theme assets | Built-in theme IDs and stylesheet names such as `floris_day` and `floris_night` remain |
| Room schemas | Schema directories still use `dev.patrickgold.florisboard.*` database class names |
| Other internal names | Several classes, Gradle resource aliases, and the `florisboard-lib-kotlin` artifact ID retain legacy naming |

The `patrickgold.jetpref.*` Gradle aliases refer to an external JetPref dependency. They are dependency coordinates, not WolfBoard's own package namespace; they should be removed only as part of the separately planned JetPref migration.

## Compatibility boundaries — do not mass-replace

1. **Treat the previous and current application IDs as separate Android apps.** New WolfBoard builds use `com.dzekiwolf.wolfboard` (plus `.debug` / `.beta`). An installation under `dev.patrickgold.florisboard` will not update in place; users should export a backup before installing the new identity and enable the keyboard again. The restore flow accepts archives from both package families.
2. **Keep legacy extension identifiers readable.** Existing user extensions and bundled assets may refer to `org.florisboard.*`; introduce WolfBoard-owned IDs only with aliases/migration and tests.
3. **Keep accepting the legacy extension MIME type and deep link during transition.** New WolfBoard identifiers can be added alongside the old ones before any removal is considered.
4. **Preserve Room data and schema history.** A class/package rename must not delete schemas or change the on-device database filename/schema unexpectedly.
5. **Preserve existing themes and user selections.** Theme package IDs and stylesheet references can be stored in user preferences or external theme packages.
6. **Preserve license and upstream attribution.** Remove obsolete product branding from UI and internal identifiers where appropriate, but do not erase required Apache-2.0 notices, copyright history, or third-party attribution.

## Recommended migration sequence

### Phase A — identity map and compatibility tests
- Define the new canonical Kotlin namespace before moving files.
- Add a repository scan/allowlist test that distinguishes active code identifiers from intentional compatibility IDs, dependency coordinates, and license notices.
- Capture current extension IDs, theme IDs, Room schemas, manifest entry points, and persisted preference references as fixtures.

### Phase B — source namespace migration
- Move the app and shared-library Kotlin packages in a coordinated change.
- Update imports, manifest component names, Gradle namespaces, generated Room schema configuration, tests, and benchmark configuration.
- Verify the WolfBoard-owned application IDs and debug/beta suffixes; verify updates between releases that use the same WolfBoard ID and signing key.

### Phase C — WolfBoard-owned internal naming
- Rename internal resource aliases, app theme symbols, app-owned class names, and project artifact identifiers in bounded batches.
- Keep public/serialized IDs and legacy input aliases until an explicit compatibility deprecation is justified.

### Phase D — protocol and data transition
- Add dual-read/dual-accept behavior for extension IDs, MIME types, deep links, and theme references.
- Migrate only with fixtures and tests proving old user data remains readable.
- Remove an old identifier only after usage and compatibility have been accounted for.

## Required acceptance checks

- Debug, Beta, and Release assemble successfully.
- Unit tests and available Android tests pass.
- Manifest contains valid component classes and intent filters.
- The old FlorisBoard ID and new WolfBoard ID install as separate apps; same-ID WolfBoard upgrades remain supported by the persistent signing key.
- Backup archives from both the legacy and WolfBoard package IDs are accepted.
- Existing Room databases, user preferences, themes, and user-installed extensions remain readable.
- A final repository scan reports only documented compatibility identifiers, dependency coordinates, and required attribution.

## Explicitly out of scope for this audit

The application ID change is completed. A Kotlin/Gradle namespace migration, Room schema migration, extension format change, user-preference rewrite, and deletion of upstream license notices remain out of scope until each has a tested compatibility plan.


## Follow-up — first WolfBoard-owned namespace boundary (2026-12-06)

The incremental namespace migration begins with the code authored specifically for WolfBoard. This change moves the in-app wolf companion, paw-sound bank, and bundled Latin dictionary index/correction model into:

`dev.patrickgold.dzekiwolf.*`

Their call sites and tests are updated. The FlorisBoard-derived application core and shared libraries are intentionally not mass-renamed in this step.

The Gradle resource namespace and legacy source package remain unchanged. The Android `applicationId` is now `com.dzekiwolf.wolfboard` (debug `.debug`, beta `.beta`), separating WolfBoard from a separately installed FlorisBoard. Existing legacy-package backups remain supported by the restore check.
