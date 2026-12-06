# WolfBoard — Stage 2: FEEL (DONE — new sound code compile-checked, UI parts static-checked, not built)

Base for this stage: `wolfboard-src-stage1.zip` (FlorisBoard v0.5.2 + Stage 1 look). Reference for comfort: owner's screenshot 1 (Gboard-style keyboard).

## Result
- **Paw sounds** (`PawSoundBank.kt`, new): the 7 WAVs in `assets/ime/sfx/` play through a `SoundPool` at the moment the finger **touches** the key
  (no thread hop). Letters rotate between `paw_a…d` (never the same twice in a row), space → `paw_space`, delete → `paw_delete`,
  enter → `paw_enter`. Sounds load in the background when the keyboard is shown; if they can't load (or aren't ready yet) the old
  system key click is used. The pool is released when the keyboard service is destroyed.
- **No vibration anywhere**: no vibrator code, `VIBRATE` permission stripped from the merged manifest (`tools:node="remove"`),
  haptic settings/prefs/enum deleted, a no-op `LocalHapticFeedback` for everything drawn in the keyboard window.
- **Informative key popup**: pressing a key with a long-press alternative now shows that alternative (the digit, symbol or accent
  that a long press types) as a small hint in the top-right corner of the preview bubble, in the same style as the key hints.
- **Closer to screenshot 1**: the number/symbol hint now sits **centered above the letter** (letter nudged slightly down to make room),
  and the gap between key rows is **10 dp → 6 dp**, so the capsules are taller (horizontal gap unchanged, 4 dp).
- **Audio defaults**: sounds always on (ignore the system "touch sounds" switch; silent ringer mode still mutes them), volume 50 → **80 %**
  (the paw WAVs peak at about 45 % of full scale), a soft sound when a **long press fires** (it replaces the vibration "tick").

## Changed / added / deleted files (`K/` = `app/src/main/kotlin/dev/patrickgold/florisboard/`)
| File | Change |
|---|---|
| `K/ime/input/PawSoundBank.kt` | **NEW** self-contained SoundPool player (only needs a `Context`) |
| `K/ime/input/InputFeedbackController.kt` | rewritten: audio only, uses `PawSoundBank`, system click fallback, `release()` |
| `K/FlorisImeService.kt` | `inputFeedbackController.release()` in `onDestroy`; `NoHapticFeedback` provided as `LocalHapticFeedback`; `isHapticFeedbackEnabled = false` ×3 |
| `K/ime/popup/PopupUiController.kt`, `PopupUi.kt` | long-press hint in the key preview (`BaseRenderInfo.popupHint`, `PopupBaseBox(hintLabel)`) |
| `K/ime/text/keyboard/TextKeyboardLayout.kt` | hint `TopEnd` → `TopCenter`; letter `BiasAlignment(0f, 0.4f)` when the key has a hint |
| `K/app/AppPrefs.kt` | audio defaults (see above), vertical key spacing 5.0 → 3.0, **all `haptic*` prefs removed** |
| `K/app/EnumDisplayEntries.kt` | haptic enum entries removed |
| `K/app/settings/keyboard/InputFeedbackScreen.kt` | haptic group removed; screen is now audio only |
| `K/ime/input/HapticVibrationMode.kt`, `lib/android/.../Vibrator.kt` | **DELETED** |
| `app/src/main/AndroidManifest.xml`, `lib/android/src/main/AndroidManifest.xml` | `VIBRATE` removed / stripped |
| `app/src/main/res/values/strings.xml` | screen title "Sounds & Vibration" → "Sounds" (obsolete haptic strings removed from the default English resources during repository cleanup) |
| `.../stylesheets/wolf_red.json` | `key-hint` padding `0dp 3dp 5dp 0dp` → `1dp 0dp 0dp 0dp` (hint is centered now) |
| `wolfboard/**` | this file, updated master, `patches/stage2.patch` (diff vs the Stage 1 tree) |

## Checks performed — and what was NOT possible
- **Compiled for real** (kotlinc 2.2.20 against `android.jar` API 34): `PawSoundBank.kt` alone, and `InputFeedbackController.kt` together with it
  (project classes replaced by tiny stubs with the real signatures) → 0 errors, 0 warnings.
- All 9 changed `.kt` files parse with 0 syntax errors; every call site of the controller (`keyPress`, `keyLongPress`, `keyRepeatedAction`,
  `gestureMovingSwipe`, `updateSystemPrefsState`, `release`) matches the new API; no `haptic`/`vibrat` leftovers except the manifest strip,
  `NoHapticFeedback` and `isHapticFeedbackEnabled = false`. Manifests, `strings.xml` and all theme JSON are well-formed.
- **NOT done**: Gradle build. The Compose UI edits (`PopupUi`, `PopupUiController`, `TextKeyboardLayout`, `FlorisImeService`) could not be type-checked
  because the Compose libraries are unreachable here; they only reuse APIs already used next to them. If CI fails, paste the log into the next chat.

## Test checklist (on a phone, fresh install)
1. Type letters → a paw sound the instant you touch each key, neighbours sound different; space, delete and enter have their own sound. No vibration.
2. Ringer on silent → silent (expected: the sound uses the system/touch-sound volume). No sound at normal ringer → raise **System volume**, then
   Settings ▸ Sounds ▸ volume.
3. Press (don't release) a top-row letter, e.g. `Й`: bubble shows the letter and a small `1` top-right; hold ~0.2 s → alternatives appear with a soft tick.
4. Keys: hint centered above each letter, letter slightly lower, rows separated by a thinner gap than before.
5. Settings ▸ Sounds shows only the audio group. Optional check: `adb shell dumpsys package <app id> | grep VIBRATE` → nothing.

## Tuning knobs
- Letter/hint spacing: `TextKeyboardLayout.kt` `BiasAlignment(0f, 0.4f)` (0 = centered, 0.6 = lower). Hint size/colour: `key-hint` in `wolf_red.json`.
- Row gap: Settings ▸ Keyboard ▸ Key spacing (vertical value × 2 = gap in dp; default 3).
- Loudness: Settings ▸ Sounds ▸ volume; the WAVs are quiet by design (peak ≈ 0.45), 100 % is the maximum the files allow.
- Parallel sounds while typing fast: `PawSoundBank.MAX_STREAMS` (6).

## Reviewed but intentionally NOT changed
- **Touch latency**: key feedback is already fired on touch-down and the letter is committed on release (standard keyboard behaviour); no change needed.
- **Gestures**: `swipe_distance_threshold` 32 and `swipe_velocity_threshold` 1900 left as they are. Defaults swipe left/right on a letter = switch language,
  swipe down = hide keyboard. If you trigger them by accident while typing one-handed, switch them to "No action" in Settings ▸ Typing ▸ Gestures
  (or tell the next chat and the defaults will be changed).
- Bottom row of screenshot 1 (emoji key, mic and `.!?` hints on `,` and `.`) is layout-JSON work and was not part of this stage.

## Known risks / notes
- The first key press right after the keyboard appears may use the plain system click if the WAVs are still decoding (tens of ms).
- Existing installs keep their old saved settings (old audio defaults, old key spacing) → fresh install or change them by hand.
- Sound is `USAGE_ASSISTANCE_SONIFICATION` (same family as normal key clicks): it follows the system sound volume and ringer mode.

## Next: Stage 3 (SMARTBAR) — see master §7.
