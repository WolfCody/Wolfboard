# WolfBoard themes

The built-in theme extension is located under `app/src/main/assets/ime/theme/`. WolfBoard's red themes are the default visual direction:

- `wolf_red` — primary red capsule theme
- `wolf_red_day` — light-mode slot
- `wolf_red_classic` — classic key-cap variant
- `wolf_red_borderless` — borderless variant

Theme stylesheets use the project's Snygg theme format. The existing theme editor remains part of the inherited app; theme and extension identifiers are kept stable for compatibility with saved preferences and imported extensions.

When changing a theme, test normal keys, pressed keys, popup previews, hints, smartbar items, and one-handed mode. Do not delete older registered theme IDs until there is a migration plan for users who may have selected them previously.
