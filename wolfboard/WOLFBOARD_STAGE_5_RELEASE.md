# WolfBoard — Stage 5: BRAND & RELEASE (handoff)

Status: **source changes merged; CI and physical-device acceptance pending.** GitHub Actions is the authoritative compile/test/signature check. A successful main CI run automatically starts the signed stable-release workflow and creates a draft `v0.5.2-wolf1` release. The draft remains unpublished until physical-device installation, keyboard activation, typing, translation, and backup/restore checks pass.

## What the owner gets
- **Red lasers removed.** The glowing-eye overlay in `WolfCompanionView` was drawn at guessed positions (about 0.42 / 0.58 of the sprite width) while Jack's real red pupils sit near 0.60 / 0.70, so the glow floated beside his face. The overlay code is deleted; his own red pupils and the soft red aura behind him stay.
- **Name:** nothing visible is still called FlorisBoard. Launcher label `WolfBoard` (release), `WolfBoard Debug`, `WolfBoard Beta`; the About screen got a credit line.
- **Version `0.5.2-wolf1`** (`gradle.properties`; versionCode stays 117). Debug builds show `0.5.2-wolf1-debug+<hash>` in the HUD BUILD line and in About.
- **Persistent signing (opt-in).** The repo is public, so no key is committed. A helper script makes your own key, you paste three values into GitHub Secrets, and from then on every CI APK has the same signature and installs over the previous one with settings kept. Without the secrets nothing changes (temporary debug key). Steps: `wolfboard/SIGNING.md`.
- **CI/release:** `android.yml` prepares the persistent key from secrets, tests and builds the debug APK, verifies signatures, and builds the signed release APK on trusted main runs. `release.yml` runs after a successful main CI (or manual dispatch), re-tests and re-builds the signed APK, verifies the certificate and creates a draft stable release `v0.5.2-wolf1`.
- **Credits:** About shows "A DZW keyboard · fork of FlorisBoard"; Settings ▸ About ▸ **License and credits** shows a credits/notice block before the Apache 2.0 text; README and `NOTICE-WOLFBOARD.md` carry the same attribution; ROADMAP and the repo overview were brought up to date.

## Android application identity — migrated

The owner selected `com.dzekiwolf.wolfboard` as the WolfBoard-owned Android application ID.

- Release: `com.dzekiwolf.wolfboard`
- Debug: `com.dzekiwolf.wolfboard.debug`
- Beta: `com.dzekiwolf.wolfboard.beta`
- Gradle `namespace`, app source package names, manifest component classes, and shared-library packages remain unchanged for now. They are internal source/resource identities, not the public Android install ID.
- Provider authorities already use `${applicationId}`; IME registration checks `BuildConfig.APPLICATION_ID`, so they follow the new ID automatically.
- Restore accepts both `com.dzekiwolf.wolfboard` and the previous `dev.patrickgold.florisboard` package families.
- Obtainium stable and preview metadata now point to the matching new release and beta IDs.

**Install consequence:** this is a new Android app identity, not an in-place update over an installation using `dev.patrickgold.florisboard`. Export a backup first (Settings ▸ Advanced ▸ Backup), install the new WolfBoard APK, enable WolfBoard again in Android keyboard settings, and import the backup. The previous installation can remain installed until the new one is verified.


## Files
New: `.github/workflows/release.yml`, `wolfboard/SIGNING.md`, `wolfboard/signing/make-keystore.sh`, this file.
Deleted: `.github/workflows/release-size-audit.yml`.
Changed: `.github/workflows/android.yml`, `.gitignore` (more key file names), `app/build.gradle.kts` (key lookup from env/Gradle properties, `signingConfigs`, `signingConfig` on debug/beta/release, debug version suffix), `gradle.properties`, `app/src/main/kotlin/dev/patrickgold/dzekiwolf/app/pet/WolfPetCompanion.kt`, `…/florisboard/app/settings/about/AboutScreen.kt`, `app/src/main/res/values/strings.xml` (3 strings), `app/src/main/assets/license/project_license.txt` (credits block in front of the license; the root `LICENSE` is untouched), `README.md`, `ROADMAP.md`, `wolfboard/NOTICE-WOLFBOARD.md`, `wolfboard/WOLF_PET_COMPANION.md`, `wolfboard/WOLFBOARD_00_MASTER.md` (repo overview).

## Check first on the phone
1. Confirm the current `main` CI run is green, including unit tests, debug APK signing, release assembly, and release signature verification.
2. Wolf card on the settings home: no red dots beside his face, aura still pulses, tap still makes him jump.
3. About: credit line under the name; "License and credits" opens the notice, then the Apache text.
4. Confirm the signing certificate subject is `CN=WolfBoard` and its SHA-256 fingerprint remains identical across trusted builds. Back up the previous installation, install the new application ID, enable the keyboard again, and import the backup.
5. After green main CI, review the automatically prepared draft stable release `v0.5.2-wolf1`; do not publish it until device acceptance is complete.

## Known limits
- The release build is minified (R8) and has never been run on a device; the debug APK stays the safe daily driver until it is tested.
- Without secrets (or with only one or two of the three) the debug build silently keeps the temporary key; the CI log warns or errors accordingly.
- Other-language `strings.xml` files keep the old wording of the two renamed About strings.
- The key password is assumed equal to the store password (the script creates PKCS12 that way); a separate `WOLFBOARD_KEY_PASSWORD` secret is supported but optional.
- Losing the key only costs one more uninstall (the app's settings are lost, nothing else).
