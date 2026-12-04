# Saved from the owner's base.apk (FlorisBoard 0.5.2 + "BlackRedPaw" mod)
- `themes/floris_pure_night.json` → "Black & Red (key caps)"; `floris_night.json` and `floris_day.json` → "Black & Red (borderless)"
  (the look in the owner's screenshot: keys have transparent backgrounds). `extension.json` = the APK's theme registry/labels.
- Live copies in the app: `wolf_red_classic` (= floris_pure_night.json) and `wolf_red_borderless` (= floris_night.json), byte-identical.
- Customizations vs stock v0.5.2: new red palette in `@defines`; Enter key red; backspace icon red; pressed states use `--surface-variant`;
  shared-actions toggle red; clear-all dialog button red; clipboard item max 5 lines; borderless variants make keys transparent.
- `dict/en.tsv`, `dict/ru.tsv`: custom dictionaries found in the APK (unused by the app).
- Paw sounds are in `app/src/main/assets/ime/sfx/`.
