# Archived source-reference assets

This folder contains reference assets extracted from the baseline test APK and source data retained for controlled build-time processing.

- `themes/` contains theme JSON files used for comparison while creating the WolfBoard red variants.
- `dict/en.tsv` and `dict/ru.tsv` are reference dictionaries. They are **not loaded by the current application build**.
- `han-full.sqlite3` is the full upstream Chinese shape-based source database. It is **not packaged into the APK**. The build-time pruning script retains only the Simplified Chinese Zhengma table and produces the runtime database.
- The active WolfBoard sounds are maintained in `app/src/main/assets/ime/sfx/`.

Runtime keyboard assets live under `app/src/main/assets/ime/`.
