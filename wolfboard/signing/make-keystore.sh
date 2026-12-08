#!/usr/bin/env bash
# WolfBoard: create YOUR OWN signing key and the three values for GitHub Secrets.
# Run it once, on your own device. The key never goes into the repository (it is public).
#
#   Termux:  pkg install openjdk-17     (once, gives you "keytool")
#   Then:    bash wolfboard/signing/make-keystore.sh
#
# Output folder (default ~/wolfboard-signing, or pass another path as the first argument):
#   wolfboard.jks                      the key itself - BACK IT UP, do not lose it
#   WOLFBOARD_KEYSTORE_BASE64.txt      -> GitHub secret WOLFBOARD_KEYSTORE_BASE64
#   WOLFBOARD_KEYSTORE_PASSWORD.txt    -> GitHub secret WOLFBOARD_KEYSTORE_PASSWORD
#   WOLFBOARD_KEY_ALIAS.txt            -> GitHub secret WOLFBOARD_KEY_ALIAS
# Full steps: wolfboard/SIGNING.md
set -euo pipefail

OUT_DIR="${1:-$HOME/wolfboard-signing}"
ALIAS="wolfboard"
KEYSTORE="$OUT_DIR/wolfboard.jks"

if ! command -v keytool >/dev/null 2>&1; then
  echo "keytool not found. Install a JDK first (Termux: pkg install openjdk-17)." >&2
  exit 1
fi
if [ -e "$KEYSTORE" ]; then
  echo "$KEYSTORE already exists - not overwriting it. Move it away first." >&2
  exit 1
fi

mkdir -p "$OUT_DIR"
chmod 700 "$OUT_DIR"

# 28 random letters/digits. PKCS12 uses one password for store and key.
PASS="$(head -c 96 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 28)"
if [ "${#PASS}" -ne 28 ]; then
  echo "Could not generate a password." >&2
  exit 1
fi

echo "Creating the key (RSA 3072, valid ~100 years). This can take a few seconds..."
keytool -genkeypair -noprompt \
  -keystore "$KEYSTORE" -storetype PKCS12 \
  -alias "$ALIAS" -keyalg RSA -keysize 3072 -validity 36500 \
  -storepass "$PASS" -keypass "$PASS" \
  -dname "CN=WolfBoard"

# One line, no wrapping (portable: works with GNU and BSD base64).
base64 < "$KEYSTORE" | tr -d '\n' > "$OUT_DIR/WOLFBOARD_KEYSTORE_BASE64.txt"
printf '%s' "$PASS" > "$OUT_DIR/WOLFBOARD_KEYSTORE_PASSWORD.txt"
printf '%s' "$ALIAS" > "$OUT_DIR/WOLFBOARD_KEY_ALIAS.txt"
chmod 600 "$KEYSTORE" "$OUT_DIR"/WOLFBOARD_*.txt

echo
echo "Done. Files are in: $OUT_DIR"
echo
echo "1) Back up wolfboard.jks and WOLFBOARD_KEYSTORE_PASSWORD.txt somewhere safe and private."
echo "   Lose them and every future build needs the old app uninstalled first."
echo "2) On GitHub: repo > Settings > Secrets and variables > Actions > New repository secret."
echo "   Add three secrets, each named like its file, value = the text inside the file:"
echo "     WOLFBOARD_KEYSTORE_BASE64   WOLFBOARD_KEYSTORE_PASSWORD   WOLFBOARD_KEY_ALIAS"
if command -v termux-clipboard-set >/dev/null 2>&1; then
  echo "   Handy: termux-clipboard-set < $OUT_DIR/WOLFBOARD_KEYSTORE_BASE64.txt   (then paste into GitHub)"
fi
echo "3) Never commit these files or paste them into a chat."
