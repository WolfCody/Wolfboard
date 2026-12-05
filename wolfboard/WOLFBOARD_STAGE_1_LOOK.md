# Stage 1 — LOOK

**Status:** implementation and static review complete; Gradle build and physical-device validation pending.

## Objective

Establish the WolfBoard visual direction on the FlorisBoard v0.5.2 foundation without replacing the keyboard's underlying input architecture.

## Implemented changes

### Wolf Red theme

- Deep-black AMOLED-style background with red accent color.
- Capsule key surfaces with 14 dp corner radius.
- Standard key fill: **#1f1f24**.
- Function key fill: **#2a2a30**.
- Key outline: **#3b3b43**, 1 dp.
- Pressed keys use a dark-red fill and a 2 dp red outline.
- Space and Enter use pill-shaped surfaces; Enter uses the red accent.
- Caps-lock state uses a red outline.

### Key hints and popup

- Digit and punctuation hints use **#d2d2d8**.
- Hint typography is 13 sp, bold, sans-serif.
- Hint placement includes additional spacing from the key corner.
- Key popup preview uses 26 sp text with a red outline and softer corners.
- The focused alternative uses a red background with white text.

### One-handed panel

- Panel background: **#121214**.
- Button background: **#222226**.
- Icon foreground: **#b4b4ba**.
- Pressed button state uses a dark-red accent.
- Default one-handed scale changed from 87 to 91, reducing the panel width and giving more room to the keyboard.
- Slider maximum increased from 90 to 94.

### Input defaults

- Long-press delay changed from 300 ms to 200 ms.
- Haptic-feedback preference is disabled by default.

**Scope note:** Stage 1 changes the default haptic preference; it does not yet remove the vibration permission or eliminate all vibration code. That work belongs to Stage 2.

### Theme availability

The project registers four Wolf/Red theme entries:

- **wolf_red**
- **wolf_red_day**
- **wolf_red_classic**
- **wolf_red_borderless**

The original red variants are retained alongside the new Wolf Red styling.

## Main files touched

| Area | Path |
| --- | --- |
| Theme registry and styles | **app/src/main/assets/ime/theme/org.florisboard.themes/** |
| Application defaults | **app/src/main/kotlin/dev/patrickgold/florisboard/app/AppPrefs.kt** |
| One-handed settings | **app/src/main/kotlin/dev/patrickgold/florisboard/app/settings/keyboard/KeyboardScreen.kt** |
| Stage patch | **wolfboard/patches/stage1.patch** |

## Static validation

The Stage 1 review recorded the following checks:

- Stylesheet rule keys checked against the Snygg grammar.
- Theme element names checked against **FlorisImeUi**.
- Style properties checked against supported Snygg properties.
- Theme variables checked for definitions.
- Theme registry IDs checked for uniqueness.
- Referenced stylesheet paths checked for existence.
- Kotlin changes reviewed as a small set of preference/default adjustments.

These are static checks only. They do not prove successful compilation or correct behavior on a device.

## Device validation checklist

- [ ] Build the debug APK successfully.
- [ ] Enable WolfBoard in Android keyboard settings and select it as the active keyboard.
- [ ] Confirm capsule keys, hint readability, and red Enter styling.
- [ ] Hold a key and confirm the revised long-press timing and popup appearance.
- [ ] Open one-handed mode and confirm the panel is slim, legible, and fully tappable.
- [ ] Confirm the four theme entries appear and can be selected.
- [ ] Confirm haptic feedback is disabled by default.
- [ ] Test both portrait and landscape layouts and more than one screen width.

## Known limitations

- Existing installations may retain previously saved preferences; defaults should be checked on a clean install as well as an upgrade.
- Theme rules that are unsupported by a specific UI element may fall back to the base style.
- The one-handed panel width should be judged on physical devices with different screen widths.
- The current app namespace and application ID still use the upstream FlorisBoard identity.

## Next stage

Proceed to [Stage 2 — FEEL](../ROADMAP.md#stage-2--feel) after the Stage 1 build and device checks are completed.
