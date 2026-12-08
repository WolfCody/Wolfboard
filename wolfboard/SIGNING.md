# WolfBoard signing (Stage 5)

**Why:** GitHub builds the APK on a fresh machine every time. Without a fixed key every APK has a new signature, Android refuses to install it over the old one, and you must uninstall first (settings lost). With one fixed key every build is a normal update and keeps the settings.

**Why not in the repo:** the repository is public, so the key must never be committed. It lives in GitHub Secrets. Without the secrets the build still works, it just uses a temporary debug key like before.

## One-time setup (about 5 minutes)

1. **Make the key on your own device** (Termux or any PC with JDK 17):
   ```bash
   pkg install openjdk-17 curl        # Termux only, once
   curl -O https://raw.githubusercontent.com/WolfCody/Wolfboard/main/wolfboard/signing/make-keystore.sh
   bash make-keystore.sh
   ```
   It writes four files to `~/wolfboard-signing/`. The script never prints the secret values.
2. **Add three GitHub secrets:** repo > Settings > Secrets and variables > Actions > New repository secret. Name = file name without `.txt`, value = the text inside the file (copy it with long-press, or `termux-clipboard-set < file` if Termux:API is installed):

   | Secret name | File |
   |---|---|
   | `WOLFBOARD_KEYSTORE_BASE64` | `WOLFBOARD_KEYSTORE_BASE64.txt` (one long line) |
   | `WOLFBOARD_KEYSTORE_PASSWORD` | `WOLFBOARD_KEYSTORE_PASSWORD.txt` |
   | `WOLFBOARD_KEY_ALIAS` | `WOLFBOARD_KEY_ALIAS.txt` (`wolfboard`) |

3. **Back up** `wolfboard.jks` and the password file somewhere private (not the repo, not a chat). If both are lost you can make a new key, but every install then needs one uninstall.
4. Push anything to `main` (or run **WolfBoard CI** by hand). In the job log, *Prepare signing key* must say `Persistent WolfBoard signing key found.` and the job summary shows `CN=WolfBoard` with a SHA-256 that is **identical on every run**.
5. **First install only:** uninstall the old WolfBoard build (it carries a temporary key), install the new APK, enable the keyboard again. From then on every new APK installs over the previous one and keeps the settings.

## Release build

Actions > **WolfBoard Release** > Run workflow. It builds the minified, signed APK (artifact `wolfboard-release-apk`, SHA-256 in the run summary) and stops with a clear message if a secret is missing.

- The release APK uses `com.dzekiwolf.wolfboard`; debug and beta use `com.dzekiwolf.wolfboard.debug` and `com.dzekiwolf.wolfboard.beta`. The separate suffixes let all three WolfBoard build variants be installed side by side.
- It is minified with R8 and has **not been run on a device yet**: try it before you rely on it. If something misbehaves only there, send me the symptom.

## Local builds

Put the same names into `~/.gradle/gradle.properties` (or environment variables) and run `./gradlew :app:assembleDebug`:

```properties
WOLFBOARD_KEYSTORE_FILE=/path/to/wolfboard.jks
WOLFBOARD_KEYSTORE_PASSWORD=...
WOLFBOARD_KEY_ALIAS=wolfboard
# WOLFBOARD_KEY_PASSWORD=...   only if the key password differs (the script uses one password for both)
```

If one of the three required values is missing, Gradle silently falls back to the default (temporary debug key, unsigned release).

## Rules

- Never commit `*.jks`, the `.txt` files or the password; `.gitignore` blocks the usual names.
- Never paste the key or password into a chat.
- Same key for debug and release builds; the different application ids keep them apart.
