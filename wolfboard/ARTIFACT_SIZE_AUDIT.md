# WolfBoard APK size audit

## Measurement

A successful CI artifact from the pre-suggestion baseline build (run `47657029033`, commit `ba3cc29b76f87186c2e4489c6a0246b41e7008b6`) was inspected directly.

- `app-debug.apk`: **36,653,184 bytes** (about 34.95 MiB).
- APK entries total: **95,211,497 bytes** uncompressed.
- This is the **Debug** variant produced by `./gradlew clean :app:assembleDebug`.

This measured artifact is the same universal Debug build type used by the repository CI at the time of measurement. The owner-reported 15 MB baseline APK has not been re-inspected in this audit, so the two sizes should not be treated as an apples-to-apples comparison until build type, ABI set, and bundled language data are matched.

## Largest contributors observed inside the APK

| Entry | Uncompressed | Compressed in APK | Notes |
|---|---:|---:|---|
| `classes.dex` | 40.76 MiB | 10.44 MiB | Debug build is not minified |
| `classes25.dex` | 15.02 MiB | 5.95 MiB | Debug build is not minified |
| `classes26.dex` | 8.83 MiB | 3.31 MiB | Debug build is not minified |
| Han shape language pack SQLite | 7.09 MiB | 3.15 MiB | Provides Zhengma, Boshiamy, and Cangjie basic tables |
| Four `libfl_native.so` files | 6.29 MiB total | stored | Native test module only called `dummyAdd(3,4)` |
| `resources.arsc` | 2.29 MiB | stored | Android resource table/localizations |

The Debug build type does not enable minification or resource shrinking. The Beta and Release build types do enable R8 minification and resource shrinking. Therefore, a large Debug APK is not evidence that all those unused classes remain in a production build.

## Safe cleanup in this change

The `lib:native` module, its Rust/CMake build, and the `libnative/dummy` crate implemented only the test JNI function `dummyAdd`. The app loaded the native library on startup and immediately logged the dummy addition result; no keyboard feature called this API.

Removing this test-only module:
- removes four packaged ABI variants of `libfl_native.so` (about **6.29 MiB** uncompressed in the measured APK);
- removes the unused Rust/CMake/NDK build setup from the app build;
- removes the dummy startup call and its log entry;
- does not remove any keyboard, input method, spell-checker, emoji, clipboard, or language-pack feature.

## Intentionally retained

- `han.sqlite3`: not dead data; it supports three built-in Chinese shape-based input methods. Deleting it would remove those methods.
- Emoji locale data: consumed by the emoji suggestion UI and kept.
- Localized Android string resources: used by the settings UI.
- `baseline-prof.txt` and ProfileInstaller: performance assets, not dead debug logs.
- The standalone `benchmark/` module and directory were removed in PR #20; they were not APK inputs. The leftover app-level `benchmark` build type was unused after that removal and is removed by the follow-up cleanup. Neither change removes runtime keyboard code or assets, and neither should be counted as an APK-size reduction.
- Files under `wolfboard/reference/` are outside the Android asset source set and are not packaged into the APK.


## Follow-up measurement — HellWolfUi integration (2026-12-06)

Two successful artifacts from the same GitHub Actions workflow were compared. Both are universal Debug APKs produced by `./gradlew clean :app:testDebugUnitTest :app:assembleDebug`.

| Artifact | Workflow run | APK size |
|---|---:|---:|
| Before HellWolfUi | [47668915970](https://github.com/WolfCody/Wolfboard/actions/runs/47668915970) | 28,530,080 bytes |
| After HellWolfUi | [47672385493](https://github.com/WolfCody/Wolfboard/actions/runs/47672385493) | 28,573,382 bytes |

The HellWolfUi home screen and paired companion increased the Debug APK by **43,302 bytes** (about **0.152%**). The new paired WebP is 10,271 bytes in the APK. The remaining difference is primarily compiled DEX code, offset slightly by smaller classes in other DEX files.

This comparison measures the UI change only; it is not evidence that the benchmark build-type cleanup reduces APK size. No keyboard feature, dictionary, layout, emoji dataset, or localization was removed for this measurement.


## Follow-up measurement — paired companion asset cleanup (2026-12-06)

A successful Debug artifact from the same workflow was inspected after removing the obsolete single-wolf sprite and replacing the malformed paired WebP with the verified balanced image.

| Artifact | Workflow run | APK size |
|---|---:|---:|
| HellWolfUi before asset cleanup | [47672385493](https://github.com/WolfCody/Wolfboard/actions/runs/47672385493) | 28,573,382 bytes |
| Paired asset repaired; old sprite removed | [47674411922](https://github.com/WolfCody/Wolfboard/actions/runs/47674411922) | 28,556,417 bytes |

The measured Debug APK is **16,965 bytes smaller** than the pre-cleanup HellWolfUi artifact. The obsolete `wolf_pet.webp` (14,822 bytes) is no longer packaged. The new `wolf_pet_pair.webp` is 8,376 bytes, is RGBA 288×144, and was extracted from the APK and decoded successfully. The difference between APK totals also includes small DEX/build-output variations; do not treat the whole delta as the image-file saving.

Compared with the pre-HellWolfUi Debug baseline (28,530,080 bytes), the current build is **26,337 bytes larger** overall. This remains a small net increase for the new home-screen code and paired companion, without removing keyboard functions or language support.

## Next measurement

Build a Beta or Release APK after the cleanup and compare it with the original mod using the same ABI target. Do not remove language packs or locale resources solely to force a smaller number.
