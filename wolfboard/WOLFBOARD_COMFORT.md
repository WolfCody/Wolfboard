# Comfort layout

Inspired by the owner's first screenshot: compact dark slate keycaps, a straight top toolbar, a second row for suggestions, and the full Russian ЙЦУКЕНГШЩЗХЪ row.

- Existing theme ID is retained: Wolf Red has a calmer slate/graphite color palette, 4dp corners, slimmer gaps, larger candidate text and no solid red Enter when idle. Red is retained for active/pressed states and the exact previous capsule theme and original classic/borderless themes remain selectable.
- A full 12-column Cyrillic row fits with a narrower base key width; the second row remains centered. Latin and numeric layouts keep their usual sizing. The key width policy does not alter the underlying hit-testing algorithm.
- A new display-only setting hides small labels above letters by default; long-press alternatives, including ё and punctuation, are unchanged. The labels can be restored under Settings → Keyboard. The existing hint enable/priority settings remain available.
- New default Smartbar: expanded two rows, most-used actions first (clipboard, translator, language, settings, layout, emoji); three suggestions in the row below. The existing shared/compact mode and custom arrangements remain selectable. Existing explicitly saved preferences are not erased. To reproduce the new defaults on a customized install, select extended actions above candidates, expand the action row, and reset/reorder the action list as desired.
- Emoji is the default lower utility key. The toolbar globe continues switching between keyboard languages even when the lower key is Emoji. The explicit “switch keyboard app” preference still works.
- Portrait base height is 90%; vertical/horizontal spacing defaults 2.5/1.5dp. Existing saved slider values are intentionally respected; adjust manually if already customized.

Acceptance on an actual device: type Й/Ъ/Ё (including Shift and long press), switch Russian/English with the globe, use Emoji/clipboard/translator and the overflow menu; test password/no-suggestions fields; hide/re-enable letter hints; verify landscape, numeric input and one-handed mode.
