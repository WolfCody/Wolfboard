# WolfBoard — MASTER CONTEXT (read first in every new chat)

Created 2026-12-04 · Updated after Stage 2 (2026-12-06) · Base: FlorisBoard **v0.5.2** (official tag) · Language of the app/owner: Russian layout, English UI/chat.

**How to continue in a new chat:** attach this file + the newest `wolfboard-src-stageN.zip`, then paste the "Start prompt" at the bottom.

---

## 1. Goal (owner's wishes, condensed)
- Comfortable everyday + one-handed typing; maximum **tactile comfort / responsiveness WITHOUT vibration**.
- Keep the owner's **red theme** from `base.apk` (saved — see §4). Deep-black AMOLED background.
- Capsule keys (Material You / Gboard feel), more readable number/punctuation hints.
- One-handed side panel: calm dark gray (not bright red) and slimmer.
- Smartbar: candidates replace the toolbar while typing; quick-edit buttons come back when the field is empty.
- Faster long-press for digits/symbols; more informative key popup.
- Autocorrect never worked → replace it with an internet **translator** (internet is allowed).
- Staged work, one `.md` handoff per stage, new chat per stage (owner dislikes long chats).

## 2. BASE DECISION (important — don't undo without asking)
- The uploaded `florisboard-main.zip` is upstream **main = 0.6.0-alpha02**, an unfinished rewrite ("keyboard3"). Its
  `ime/keyboard3/extension/Loader.kt` is explicitly "placeholder testing code" that hard-codes ONE German `qwertz.xml`
  layout → **no Russian layout**; its one-handed/window system also differs ("compact" window mode) and many parts are TODO. Not usable as a daily keyboard.
- The uploaded `base.apk` is **FlorisBoard 0.5.2 + a custom "BlackRedPaw" mod** (AGP 8.12.0). The owner's screenshots,
  Russian layout, one-handed panel and Smartbar all come from this generation.
- Therefore WolfBoard = **official tag v0.5.2** (`https://codeload.github.com/florisboard/florisboard/zip/refs/tags/v0.5.2`):
  AGP 8.12.0, Kotlin 2.2.20, compileSdk 36, minSdk 26, versionCode 117. All packages the owner named exist there:
  `ime/keyboard`, `ime/text`, `ime/theme`, `ime/smartbar`, `ime/onehanded`, `ime/popup`, `ime/input`, `ime/nlp`.

## 3. Assistant sandbox limits
- Gradle/Maven hosts are blocked in the assistant sandbox → **nothing here has been compiled or run on a device.**
  Every stage is checked statically only (JSON grammar/element/property validation, diff review).
  If the first CI build fails, paste the error log into the next chat — expect at most small fixes.
- Since Stage 2: `kotlinc` 2.2.20 (GitHub release zip) and an `android.jar` (raw.githubusercontent.com/Sable/android-platforms) ARE downloadable in the
  sandbox, so Kotlin files that only need Android APIs (e.g. `PawSoundBank.kt`) can be really compiled; files using Compose/Snygg/project classes
  can only be parse-checked (tree-sitter-kotlin from PyPI) unless stubs are written.

## 4. What base.apk contained (and where it is saved)
| Found in base.apk | Saved as |
|---|---|
| Red themes "Black & Red" (modified `floris_day`, `floris_night`, `floris_pure_night`) | verbatim in `wolfboard/reference/base-apk/themes/`; live themes `wolf_red_classic` (key caps) and `wolf_red_borderless` |
| Paw sounds `assets/ime/sfx/paw_{a,b,c,d,delete,enter,space}.wav` | `app/src/main/assets/ime/sfx/`, played by `PawSoundBank.kt` (Stage 2) |
| Custom dictionaries `assets/ime/dict/en.tsv`, `ru.tsv` | `wolfboard/reference/base-apk/dict/` (not used by the app) |
| Class `mod/blackred/paw/PawSound` (message "paw sounds unavailable, using system click") | behaviour re-implemented as `PawSoundBank` + system-click fallback (Stage 2) |
| `VIBRATE` permission | removed in Stage 2 (stripped from the merged manifest) |

Red palette (original): primary `#e50914`, primary-variant `#b0060f`, secondary `#ff4b55`, secondary-variant `#7a0a10`,
background `#000000`, background-variant `#121212`, surface `#181818`, surface-variant `#3a0d11` (pressed), popup `#262626`,
focused-popup `#e50914`, one-hand-background `#b0060f` (the bright red side bar), on-surface-variant `#888888` (dim hints).

## 5. Build & install
- **GitHub Actions (owner's usual way):** push the repo to `main` → workflow "FlorisBoard CI"
  (`.github/workflows/android.yml`: JDK 17 + CMake/Ninja, `./gradlew clean assembleDebug`) → artifact `app-debug.apk`.
  `crowdin-upload.yml` / `validate-strings-no-translations.yml` are upstream chores; ignore or delete them in the fork.
- **Android Studio:** open the folder, JDK 17, *Build ▸ Build APK(s)* (debug).
- Debug build id = `dev.patrickgold.florisboard.debug` (installs next to a release build). CI debug keystores change per run,
  so each new CI APK must be installed after uninstalling the previous one (settings are lost) → fixed in Stage 5.
- After install: Settings ▸ System ▸ Languages & input ▸ On-screen keyboard → enable and select the keyboard.
- New defaults only apply on a fresh install — on an existing install clear the app's storage or change the settings by hand.

## 6. Repo map (v0.5.2) — exact files per task
Base path `app/src/main/kotlin/dev/patrickgold/florisboard/` is written as `K/`.
**Look (theme/keys/hints)**
- `app/src/main/assets/ime/theme/org.florisboard.themes/extension.json` — theme registry (id, label, isNight, optional `stylesheet`).
- `.../stylesheets/wolf_red.json` (main theme), `wolf_red_classic.json`, `wolf_red_borderless.json`, stock `floris_*.json`.
- `K/ime/theme/FlorisImeUi.kt` — every element name; selector attributes: `code`, `mode`, `shiftstate`.
- `K/ime/theme/FlorisImeThemeBaseStyle.kt` — fallbacks (one-handed panel default green at ~L335).
- `K/ime/text/keyboard/TextKeyboardLayout.kt` — key = `SnyggBox(FlorisImeUi.Key…)` (~L330); hint = `SnyggText(KeyHint)` aligned **TopCenter**, letter `BiasAlignment(0f, 0.4f)` when the key has a hint (~L345-375, Stage 2); touch controller class `TextKeyboardLayoutController` (feedback fires in `onTouchDownInternal`, text is committed on release).
- `lib/snygg/src/main/kotlin/org/florisboard/lib/snygg/ui/SnyggUi.kt` L283-350 — border (needs `border-color`), shadow, shape, padding.
- `K/app/AppPrefs.kt` — defaults: theme ids, `keyboard__key_spacing_vertical/horizontal` (**3.0**/2.0 dp per side since Stage 2; gap between keys = 2 × value), audio defaults (`input_feedback__*`), etc.
**One-handed**
- `K/ime/onehanded/OneHandedPanel.kt` (2 buttons: close, move side), `K/FlorisImeService.kt` ~L655-690 (panel weight = 1 − scaleFactor),
  `K/ime/keyboard/FlorisImeSizing.kt` L122-136 (scale factor also scales keyboard height), slider in `K/app/settings/keyboard/KeyboardScreen.kt`.
**Smartbar**
- `K/ime/smartbar/Smartbar.kt` (~L157-340 shared actions/candidates), `CandidatesRow.kt`, `quickaction/*`,
  `K/ime/nlp/NlpManager.kt` (`suggest()` ~L199, `autoExpandCollapseSmartbarActions()` ~L305 — pref check is commented out),
  `K/ime/editor/EditorInstance.kt` ~L117 (gated by `suggestion__enabled`, **default false**).
**Long-press / popups / feedback**
- `K/ime/input/InputEventDispatcher.kt` L64-71 (`determineLongPressDelay` = `keyboard__long_press_delay` × factor), `K/ime/popup/PopupUiController.kt`, `PopupUi.kt`.
- `K/ime/input/InputFeedbackController.kt` — audio only (Stage 2): `performAudioFeedback` → `PawSoundBank.play()`, falls back to `AudioManager.playSoundEffect`; `release()` is called from `FlorisImeService.onDestroy`. **No haptic code exists any more.**
- `K/ime/input/PawSoundBank.kt` — SoundPool player for `assets/ime/sfx/*.wav` (self-contained, only needs a `Context`).
- `K/ime/popup/PopupUiController.kt` (`BaseRenderInfo.popupHint`) + `PopupUi.kt` (`PopupBaseBox(hintLabel)`) — long-press hint inside the key preview.
- `app/src/main/AndroidManifest.xml` — `VIBRATE` is stripped with `tools:node="remove"`; has `POST_NOTIFICATIONS`; **no INTERNET yet** (Stage 4).

Snygg cheat-sheet: padding/margin = `start top end bottom` (2 values = horizontal vertical); shapes `rounded-corner(14dp, …)`, `rounded-corner(50%, …)`, `circle()`;
rule syntax `element[attr=1,2][attr=\`str\`]:pressed`; `var(--name)` from `@defines`; borders need BOTH `border-color` and `border-width`.

## 7. Stages
| # | Name | Status |
|---|---|---|
| 1 | LOOK — red theme saved, capsule keys, hints, calm slim one-handed panel, quick-win defaults | **DONE** (static-checked) → `WOLFBOARD_STAGE_1_LOOK.md` |
| 2 | FEEL — paw sounds via SoundPool, hard-remove vibration, popup info, key-spacing tuning | **DONE** (sound code compiled, UI static-checked) → `WOLFBOARD_STAGE_2_FEEL.md` |
| 3 | SMARTBAR — candidates ⇄ toolbar behaviour | **next** |
| 4 | TRANSLATOR — replaces autocorrect | planned |
| 5 | BRAND & RELEASE — name/icon/id, signing, CI cleanup, README/credits | planned |

### Stage 2 notes (DONE — details in `WOLFBOARD_STAGE_2_FEEL.md`)
- Implemented as designed: SoundPool paw sounds on touch-down, system-click fallback, release on service destroy; vibration removed completely; long-press hint in the key preview.
- Gestures/latency reviewed and left unchanged (swipe left/right on a letter = switch language, swipe down = hide keyboard — change in Settings ▸ Typing ▸ Gestures if they fire by accident).
- Still open from the owner's screenshot 1 (not done, only if the owner asks): emoji key on the bottom row, mic hint on `,`, `.!?` hint on `.` (layout-JSON work).
### Stage 3 design notes
- Make `autoExpandCollapseSmartbarActions` depend on editor content (text before cursor non-empty ⇒ candidates row, empty/selection ⇒ toolbar) instead of "candidates empty", re-enable the commented pref check, avoid flicker, keep animation.
- The candidates row must never be blank while typing: show suggestions if enabled, otherwise the translate chip (Stage 4).
### Stage 4 design notes (translator)
- **Manual trigger by default** (Smartbar quick action "Translate" replacing the dead autocorrect toggle `KeyCode.TOGGLE_AUTOCORRECT`), result appears as a candidate chip: tap = replace the source text, long-press = insert after. Optional live preview (debounced ~700 ms), **off by default**.
- Never send text from password / visible-password / incognito fields; one-time notice that text leaves the device when translating.
- `TranslationProvider` interface; providers: keyless Google `translate.googleapis.com/translate_a/single?client=gtx` (best quality, unofficial endpoint) and MyMemory `api.mymemory.translated.net/get` (official, 500-byte limit → split by sentence), automatic fallback, optional user-set LibreTranslate URL/key. Plain `HttpURLConnection` on `Dispatchers.IO`, 3 s timeouts, no new dependencies.
- Default direction (owner to confirm): Cyrillic → English, otherwise → Russian. Add `INTERNET` permission + a small "Translator" settings screen.
### Stage 5 design notes
- App name/icon "WolfBoard", decide applicationId (keep `dev.patrickgold.florisboard(.debug)` vs a new id — a new id means re-enabling the keyboard and fresh settings), persistent debug/release keystore via GitHub secrets, version `0.5.2-wolf1`, credits + license text in About, delete irrelevant workflows.

## 8. Decisions / values so far
- Default themes: night = `wolf_red`, day slot = `wolf_red_day` (same stylesheet, `isNight=false`).
- `keyboard__long_press_delay` 300 → **200 ms** (slider 100–700 unchanged). `input_feedback__haptic_enabled` → **false**.
- `keyboard__one_handed_mode_scale_factor` 87 → **91** (panel ≈ 9 % width), slider max 90 → 94.
- Screenshot 1 (Gboard-like, capsule keys, hint above letter) was taken as the *target look*; screenshot 2 is the current red borderless build.
- Stage 2: audio activation mode `IGNORE_SYSTEM_SETTINGS`, `input_feedback__audio_volume` 50 → **80**, `audio_feat_key_long_press` false → **true**.
- Stage 2: `keyboard__key_spacing_vertical` 5.0 → **3.0** (rows 6 dp apart, taller capsules); key hint centered above the letter; haptic prefs, `HapticVibrationMode`, `lib/android` `Vibrator.kt` and the `VIBRATE` permission are deleted — do not re-add.

## 9. License & policy
- Apache-2.0: keep `LICENSE` and upstream copyright headers; modified files carry `// WolfBoard:` notes; see `wolfboard/NOTICE-WOLFBOARD.md`.
- Upstream `AI_POLICY.md` forbids AI-written contributions to FlorisBoard itself → keep WolfBoard a private fork, don't open upstream PRs with this code.

## 10. Start prompt (copy into the next chat)
```
Continue WolfBoard. I attached WOLFBOARD_00_MASTER.md and wolfboard-src-stage2.zip (FlorisBoard v0.5.2 based).
Do Stage 3 (SMARTBAR) exactly as described in the master file, keep the red theme and "no vibration" rules,
create WOLFBOARD_STAGE_3_SMARTBAR.md and wolfboard-src-stage3.zip at the end, keep chat short.
```
