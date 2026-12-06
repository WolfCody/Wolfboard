# WolfBoard — Stage 1: LOOK (DONE, static-checked, not compiled)

## Result
- New default theme **Wolf Red** (`wolf_red`, day slot `wolf_red_day`): AMOLED black window, **capsule keys**
  (14 dp radius, `#1f1f24` fill, 1 dp `#3b3b43` outline, no shadow), function keys slightly lighter (`#2a2a30`), pill-shaped space + Enter,
  red Enter, red backspace icon, **pressed key = dark-red fill + 2 dp red ring**, caps-lock = red outline.
- **Hints** (digits/punctuation in the key corner): colour `#d2d2d8` (was `#888888`), 13 sp bold sans-serif (was 12 sp monospace), padded away from the corner.
- Key popup preview: 26 sp, red outline, softer corners; focused alternative = red with white text.
- **One-handed panel**: calm dark gray `#121214` with gray round buttons (`#222226`, icons `#b4b4ba`, pressed = dark red);
  width 13 % → **9 %** (`one_handed_mode_scale_factor` 87 → 91, slider max 94). Keys get wider (and a bit taller).
- The original red themes are kept 1:1 as `wolf_red_classic` and `wolf_red_borderless` and verbatim in `wolfboard/reference/base-apk/`.
- Quick wins in defaults: **vibration off**, **long-press 300 → 200 ms**.

## Changed / added files
| File | Change |
|---|---|
| `app/src/main/assets/ime/theme/org.florisboard.themes/stylesheets/wolf_red.json` | NEW main theme (based on the red key-caps theme) |
| `.../stylesheets/wolf_red_classic.json`, `wolf_red_borderless.json` | NEW, byte-identical copies of the APK's red themes |
| `.../org.florisboard.themes/extension.json` | +4 theme entries (`wolf_red`, `wolf_red_day`, `wolf_red_classic`, `wolf_red_borderless`) |
| `K/app/AppPrefs.kt` | theme defaults, haptic off, long-press 200, one-handed scale 91 |
| `K/app/settings/keyboard/KeyboardScreen.kt` | one-handed scale slider max 90 → 94 |
| `app/src/main/assets/ime/sfx/paw_*.wav` | NEW (copied from base.apk, used in Stage 2) |
| `wolfboard/**` | docs, notice, saved reference files, `patches/stage1.patch` (text diff vs v0.5.2) |

## Palette
| Variable | Original red | Wolf Red |
|---|---|---|
| `--primary` / `--primary-variant` / `--secondary` | `#e50914` / `#b0060f` / `#ff4b55` | same |
| `--surface` / `--surface-variant` | `#181818` / `#3a0d11` | same |
| `--on-surface-variant` | `#888888` | `#a6a6ab` |
| `--one-hand-background` | `#b0060f` | `#121214` |
| new: `--key-fill`, `--key-fill-fn`, `--key-border`, `--key-hint`, `--one-hand-button`, `--one-hand-foreground` | – | `#1f1f24`, `#2a2a30`, `#3b3b43`, `#d2d2d8`, `#222226`, `#b4b4ba` |

## Static checks performed
- All three stylesheets: every rule key matches the Snygg grammar, every element exists in `FlorisImeUi`, every property is a Snygg property,
  every `var(--x)` is defined; `extension.json` ids unique and all stylesheet paths exist. Kotlin diff is 6 constant changes.
- NOT done: Gradle build, on-device test.

## Test checklist (on device)
1. Build (see master §5), enable the keyboard, open any text field → keys show capsules, hints readable, Enter red.
2. Hold a letter for ~0.2 s → popup appears sooner than before; popup has a red outline.
3. Smartbar toolbar ▸ one-handed mode → slim dark-gray side panel, wider keys; panel buttons still tappable.
4. Settings ▸ Theme: all four Wolf/Black&Red themes selectable. No vibration on key press.

## Tuning knobs (edit `wolf_red.json`)
- Roundness: `key.shape` (14dp → 18dp = more capsule). Outline: `--key-border`. Pressed ring: `key:pressed` `border-width`.
- Hints: `--key-hint`, `key-hint.font-size`. Panel: `--one-hand-background`, `one-handed-panel-button.margin` (3dp → 1dp if icons feel cramped).
- Panel width: Settings ▸ Keyboard ▸ One-handed mode scale (70–94 %).

## Known risks / notes
- If a rule is ignored on-device (e.g. `one-handed-panel-button:pressed` if the icon button has no pressed state) the theme still loads; it just falls back.
- Existing installs keep old preferences → clear app data or switch theme/settings manually.
- 9 % panel ≈ 37 dp on a 411 dp-wide phone; raise the scale slider down to ~88 % if the buttons feel too small.

## Next: Stage 2 (FEEL) — see master §7.
