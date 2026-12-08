# WolfBoard — Stage 4: TRANSLATOR (handoff)

Status: **implemented, not compiled.** Pure logic is unit-tested (18 tests pass with kotlinc); everything that touches Compose, Snygg, JetPref or project classes was only parse-checked. GitHub CI is the real compile. Nothing was run on a device, and the network services were not called from the sandbox.

## What the owner gets
- **Globe button** (quick action, formerly the dead autocorrect toggle `KeyCode.TOGGLE_AUTOCORRECT`) is now the *sticky* Smartbar button, always visible at the right end. Voice input moved into the list. This default only applies on a fresh install.
- **Translate bar** replaces the Smartbar while open (Gboard-like, two rows):
  - row 1: red ← (close, keeps the translation) · `[Source]` ⇄ `[Target]` · status (`…` / `нет сети` / `ошибка`) · red ✓ (insert)
  - row 2: field with the typed text (last 60 chars) · ✕ (clear)
  - tap a language = next language in "My languages"; ⇄ swaps.
- **Typing goes into the bar.** Letters, digits, symbols, space, delete (and word delete), glide-typed words and Enter edit the bar's buffer instead of the field. Layout switching, shift, emoji, etc. work as before.
- **Live translation:** ~0.55 s after the last key (0.12 s after a space or punctuation) the translation appears **underlined in the real field**. Enter inserts it as final text plus a space and the bar stays open for the next phrase; Enter on an empty bar behaves as normal Enter (send / new line).
- **Selected text:** open the bar with text selected → it is pre-filled and the translation replaces the selection. ✕ or closing with the field unchanged puts the original text back.
- **Opening language pair:** source = language of the active keyboard layout if it is one of "My languages", target = last used (never equal to the source). Default languages: Russian, English, Hebrew.
- **Settings ▸ Translator** (also a tile on the settings home): on/off, translate while typing on/off, "My languages" picker (16 languages, minimum 2), service (Google then MyMemory / only Google / only MyMemory), privacy text.
- **New icon:** red-blue wolf made from the owner's armored-wolf drawing (blue storm, red cape and eye), adaptive + themed + round variants.

## Privacy rules implemented
- Network only inside the translate bar; `INTERNET` permission added to the manifest solely for it. HTTPS only, 3 s connect / 6 s read timeouts, no cookies, no logging.
- Refuses to open in password / visible-password / web-password fields, in incognito mode, and in non-text fields (number, phone, date). Shows a short toast.
- One-time toast on first open saying that text leaves the device.
- Nothing is stored: translations are not saved or learned; only language choices and a `notice shown` flag are preferences.
- `PRIVACY.md`, `README.md`, `ROADMAP.md` updated.
- **Deviation from the earlier plan:** the master said "manual trigger, live off by default". The owner showed the Gboard bar and asked for maximum convenience, so *opening the bar* is the explicit action and live translation is **on** by default. Turning "Translate while typing" off makes text leave the device only on ✓/Enter or the bar's translate button.

## Files
New (`app/src/main/kotlin/dev/patrickgold/`):
- `dzekiwolf/ime/translate/TranslationLanguages.kt` — language list, codes (Hebrew = `iw` for Google), favorites parsing.
- `…/TranslatorLogic.kt` — pure rules: delete char/word, language cycling, opening pair, UTF-8-aware lossless text splitting, entity decoding.
- `…/MiniJson.kt`, `…/TranslationProvider.kt` — tiny JSON reader, `HttpTransport`, `GoogleTranslateProvider` (`translate_a/single?client=gtx`, 1200-byte pieces), `MyMemoryProvider` (450-byte pieces), `TranslationService` (fallback, whitespace kept, offline detection).
- `…/TranslatorSession.kt` — state machine (`StateFlow`), debounce, stale-answer guard, preview/commit logic; talks to the keyboard through `TranslatorHost` / `TranslatorSettings` interfaces.
- `…/KeyboardTranslatorBridge.kt` — real host (editor, password/incognito checks, keyboard language) and prefs adapter.
- `…/TranslateBar.kt` — the two-row Compose bar.
- `florisboard/app/settings/translator/TranslatorScreen.kt` — settings screen.
- Tests: `app/src/test/kotlin/dev/patrickgold/dzekiwolf/ime/translate/{TranslatorLogicTest,TranslationProviderTest}.kt`.

Changed:
- `K/ime/keyboard/KeyboardManager.kt` — `val translator`, `handleTranslatorKey()` at the top of `onInputKeyUp`, glide words routed to the bar, `handleToggleAutocorrect()` toggles the bar.
- `K/ime/editor/AbstractEditorInstance.kt` — hook `keepsExternalComposing()` so the editor sync does not drop the underlined preview (also skipped in `refreshComposing`).
- `K/ime/editor/EditorInstance.kt` — `setTranslationPreview / finishTranslationPreview / clearTranslationPreview`, `reset()` closes the bar silently when the field changes.
- `K/ime/smartbar/Smartbar.kt` — shows `TranslateBar` while active.
- `K/app/AppPrefs.kt` (`translator__*` prefs), `Routes.kt` (`settings/translator` with its required `@Deeplink`), `HomeScreen.kt`, `HellWolfHomeView.kt`/`HellWolfHomeContent.kt` (tile "Переводчик").
- Theme: new elements `smartbar-translate-chip` and `smartbar-translate-field` in `FlorisImeUi`, base style, and the three `wolf_red*.json` stylesheets (they have no string resource, the theme editor shows the raw name).
- `ComputingEvaluator.kt` (Translate icon), `QuickActionArrangement.kt` (sticky = translate), `strings.xml` (action label "Translate"), `AndroidManifest.xml`, icon webp files in `res/drawable-nodpi/` and `ic_app_icon_debug-playstore.webp`.

## Known limits / things to check first on the phone
1. Build: if CI fails, paste the log. Most likely spots are the Compose/Snygg calls in `TranslateBar.kt` and `TranslatorScreen.kt`.
2. Editors without underlined text support (`isRawInputEditor`, some terminals/games): no live preview; Enter inserts the translation directly.
3. If a host app finishes the composing text on its own, the next live update would insert a second copy; closing and reopening the bar resets it.
4. Hebrew/Arabic text is shown by the system's bidi rules; not visually checked.
5. Google's key-less endpoint is unofficial and can throttle; MyMemory has a daily limit; both failing shows `ошибка`/`нет сети` in the bar and nothing is inserted.
6. Not done: LibreTranslate, auto-switching the keyboard layout to the source language, translating text that is already in the field without selecting it, the Gboard bottom row (emoji key, `.!?` hint).
7. Other-language `strings.xml` files still say "Autocorrect" (only the default English file was changed).
8. Install the new APK after uninstalling the old one (debug signing changes per CI run); defaults (sticky translate button) apply on a fresh install only.
