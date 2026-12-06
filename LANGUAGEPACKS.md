# Languages and keyboard layouts

WolfBoard keeps its built-in keyboard layouts and localized interface resources in the application source tree.

## Keyboard layouts

Built-in layout definitions are stored under:

`app/src/main/assets/ime/keyboard/`

They include character, numeric, phone, and symbol layouts for multiple languages and input methods. Layout identifiers are part of the extension format; do not rename them casually because saved user configurations and imported extensions may refer to those IDs.

## Interface translations

Android interface strings are stored in:

`app/src/main/res/values*/strings.xml`

The base English resources are in `values/strings.xml`. Locale-specific resources use Android's `values-<locale>` directory convention.

## Adding or correcting a layout

When adding a layout, preserve the extension schema, modifier references, locale mapping, and required metadata. Validate the JSON and test both the main layout and its symbol/number layers on an Android device.

## Translation workflow

WolfBoard currently does not use the upstream FlorisBoard Crowdin project. Translation files are maintained with the WolfBoard source. Do not add upstream Crowdin tokens, project IDs, or automation workflows to this repository.
