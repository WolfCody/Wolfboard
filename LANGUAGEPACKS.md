# Languages and keyboard layouts

WolfBoard keeps its built-in keyboard layouts and localized interface resources in the application source tree.

## Keyboard layouts

Built-in layout definitions are stored under:

`app/src/main/assets/ime/keyboard/`

They include character, numeric, phone, and symbol layouts for multiple languages and input methods. Layout identifiers are part of the extension format; do not rename them casually because saved user configurations and imported extensions may refer to those IDs.

## Chinese input

The standard WolfBoard build currently includes one built-in Simplified Chinese shape-based input method: Zhengma (郑码, `zh_CN_zhengma`). Traditional Chinese shape-based methods are excluded from this build; a broader Chinese-focused edition can be maintained separately.

The source SQLite database is archived at `wolfboard/reference/base-apk/han-full.sqlite3`. During the Android build, `utils/prune_han_dictionary.py` creates the runtime `han.sqlite3` asset containing only the Zhengma table and runs SQLite `VACUUM` to remove unused pages. The original source database is not packaged into the APK.

## Interface translations

Android interface strings are stored in:

`app/src/main/res/values*/strings.xml`

The base English resources are in `values/strings.xml`. Locale-specific resources use Android's `values-<locale>` directory convention.

## Adding or correcting a layout

When adding a layout, preserve the extension schema, modifier references, locale mapping, and required metadata. Validate the JSON and test both the main layout and its symbol/number layers on an Android device.

## Translation workflow

WolfBoard does not currently use a hosted translation platform. Translation files are maintained with the WolfBoard source. Any future translation workflow should use WolfBoard-owned project settings and credentials.
