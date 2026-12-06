# WolfBoard Stage 3 — SMARTBAR

## Goal

Keep the shared Smartbar useful while typing: show candidates during active composition and show quick actions when the editor is idle, selected, or does not permit suggestions.

This stage changes the candidate/toolbar decision and typed-word presentation. It does not introduce cloud NLP, telemetry, or a new native library.

## Behaviour

| Editor state | Shared Smartbar |
|---|---|
| A safe text field has an active composing word | Candidates row |
| A fresh clipboard suggestion is available in an otherwise empty editor | Clipboard candidate row |
| Android inline suggestions are available and allowed | Inline suggestions row |
| The editor is empty | Quick actions toolbar |
| Text selection is active | Quick actions toolbar |
| Suggestions are disabled and no clipboard candidate exists | Quick actions toolbar |
| Password / visible-password / web-password field | Quick actions toolbar; no text is analysed or displayed |
| Numeric or phone input | Quick actions toolbar |
| Raw, autocomplete-owned, or NO_SUGGESTIONS field | Quick actions toolbar |

The current composing word is represented by a non-destructive first candidate chip. It is not marked auto-commit and cannot be removed by long-press. It is kept at the leading edge even when it is the only candidate. Dictionary completions follow it and exact duplicates are removed.

## Automatic and manual switching

The automatic switch is controlled by the existing **Auto-expand/collapse** preference on the shared Smartbar settings screen.

- When enabled, the default mode is resolved from the stable editor situation (composing, clipboard-only, inline suggestions, empty, selection, or unsupported field).
- Typing another character does not count as a new situation, so a manual toggle is not immediately overwritten on the next keystroke.
- A manual choice remains in effect until the situation changes or a new editor field starts.
- Preference writes occur only when the target expanded/collapsed value actually changes.
- When automatic switching is disabled, the manual toggle remains available.

## Input safety

The candidate path rejects raw editors, non-text input classes, password variations, Android autocomplete-owned fields, and fields that explicitly disable suggestions. Numeric and phone fields are therefore not sent through the word or emoji suggestion pipeline. Clipboard suggestions are also suppressed for restricted fields and incognito sessions.

## Implementation

- `SmartbarModePolicy.kt` holds pure state-to-mode rules and a testable manual-override state machine without Android dependencies.
- `NlpManager.kt` builds the typed-word chip, filters current candidates, applies the mode policy, and tracks a manual override per editor situation.
- `SuggestionCandidate.isCurrentWordChip` marks the active composing word without changing normal candidate behavior.
- `CandidatesRow.kt` anchors that chip at the leading edge.
- `Smartbar.kt` routes manual toggles through the NLP manager and suppresses inline suggestions in unsupported fields.
- `SmartbarScreen.kt` restores the existing auto-expand/collapse preference.
- `EditorInstance.kt` respects Android autocomplete and no-suggestions input flags.

## Automated tests

`SmartbarModePolicyTest.kt` covers 16 pure JVM cases:
1. Composing word displays candidates.
2. Current-word mode remains collapsed.
3. Empty editor displays the toolbar.
4. Selection displays the toolbar.
5. Selection has priority over clipboard.
6. Unsupported fields display the toolbar.
7. Disabled suggestions display the toolbar.
8. Fresh clipboard suggestion displays candidates.
9. Clipboard candidate is evaluated separately from word suggestions.
10. Inline suggestions display candidates.
11. Disabled suggestions suppress inline mode.
12. Selection has priority over inline suggestions.
13. Manual choice survives keystrokes while the situation remains the same.
14. Manual choice resets when the situation changes.
15. Manual choice resets when a new editor field starts.
16. An explicit reset clears the manual override.

## Device acceptance checklist

- [ ] Type an incomplete English word; current word stays first, completions follow.
- [ ] Finish typing a word that exists in the dictionary; the row does not disappear just because no completion remains.
- [ ] Type a Russian word and verify the current-word chip remains visible.
- [ ] Delete the composing word completely; the toolbar returns.
- [ ] Select text; the toolbar appears.
- [ ] With an eligible fresh clipboard item and an empty editor, the clipboard candidate row appears.
- [ ] Disable suggestions; dictionary/emoji candidates disappear and the toolbar appears (clipboard remains governed by its own preference).
- [ ] Password, visible-password, web-password, numeric, and phone fields never show typed text in Smartbar.
- [ ] Autocomplete-owned and NO_SUGGESTIONS fields do not show WolfBoard suggestions.
- [ ] Manually toggle while typing; the choice is not overwritten on each keystroke.
- [ ] Change the editor situation or open a new input field; automatic mode may resolve again.
- [ ] Disable Auto-expand/collapse and verify manual toggling still works.
- [ ] Verify keyboard input, space/delete/enter, swipe gestures, PawSoundBank, and clipboard insertion remain functional.

## Limitations

This stage does not yet implement context-based next-word prediction. It fixes the active-word/completion row and toolbar switching. The on-device checklist must still be completed on the target Android device after CI passes.
