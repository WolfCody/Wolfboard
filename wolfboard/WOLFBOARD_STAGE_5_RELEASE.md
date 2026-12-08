# WolfBoard — Stage 5: BRAND & RELEASE (handoff)

Status: **implemented, not compiled.** Checked here: both workflows parse as YAML, `app/build.gradle.kts` and the edited Kotlin files parse cleanly, the keystore helper script ran end to end with a throwaway key (then deleted), and the apksigner lookup used in CI was tested against a fake SDK folder. Not possible here: the Gradle build itself, real signing by AGP, GitHub Secrets. GitHub CI is the real compile.

## What the owner gets
- **Red lasers removed.** The glowing-eye overlay in `WolfCompanionView` was drawn at guessed positions (about 0.42 / 0.58 of the sprite width) while Jack's real red pupils sit near 0.60 / 0.70, so the glow floated beside his face. The overlay code is deleted; his own red pupils and the soft red aura behind him stay.
- **Name:** nothing visible is still called FlorisBoard. Launcher label `WolfBoard` (release), `WolfBoard Debug`, `WolfBoard Beta`; the About screen got a credit line.
- **Version `0.5.2-wolf1`** (`gradle.properties`; versionCode stays 117). Debug builds show `0.5.2-wolf1-debug+<hash>` in the HUD BUILD line and in About.
- **Persistent signing (opt-in).** The repo is public, so no key is committed. A helper script makes your own key, you paste three values into GitHub Secrets, and from then on every CI APK has the same signature and installs over the previous one with settings kept. Without the secrets nothing changes (temporary debug key). Steps: `wolfboard/SIGNING.md`.
- **CI:** `android.yml` prepares the key from secrets (clear error if only some secrets exist), builds as before, prints the certificate SHA-256 in the job summary, and no longer triggers on the `wolfboard-cleanup` branch. New manual `release.yml` builds the minified, signed release APK. `release-size-audit.yml` is deleted.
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
1. CI is green. The only compile risk is the new signing block at the top of `app/build.gradle.kts` and inside `android { signingConfigs … }`; paste the log if it fails.
2. Wolf card on the settings home: no red dots beside his face, aura still pulses, tap still makes him jump.
3. About: credit line under the name; "License and credits" opens the notice, then the Apache text.
4. Add the three secrets, push, and confirm the job summary shows `CN=WolfBoard` with the same SHA-256 on two runs. Uninstall the old WolfBoard once, install, enable the keyboard; the next APK must install over it.
5. Optional: run **WolfBoard Release** and try the release APK.

## Known limits
- The release build is minified (R8) and has never been run on a device; the debug APK stays the safe daily driver until it is tested.
- Without secrets (or with only one or two of the three) the debug build silently keeps the temporary key; the CI log warns or errors accordingly.
- Other-language `strings.xml` files keep the old wording of the two renamed About strings.
- The key password is assumed equal to the store password (the script creates PKCS12 that way); a separate `WOLFBOARD_KEY_PASSWORD` secret is supported but optional.
- Losing the key only costs one more uninstall (the app's settings are lost, nothing else).
