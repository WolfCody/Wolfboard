# WolfBoard — Stage 3 HUD and Jack follow-up

This follow-up restores the wolfmeji-style home page as a lightweight Android View hosted by the existing Compose settings screen.

## Included

- `HellWolfHomeContent.kt` now hosts `HellWolfHomeView` through one `AndroidView`, preserving the existing HomeScreen callback contract.
- `HellWolfHomeView.kt` supplies the Russian settings module list, IME enabled/selected states, and one Choreographer frame loop.
- `HellWolfHud.kt` provides the black/red grid backdrop, slow scan band, caution stripe, status row, pulsing chamfered buttons, and typed terminal.
- `JackMotion.kt` contains deterministic, Android-free companion movement logic. Five JVM tests cover bounds, idle/look/walk states, movement direction, tap jump/flash, and deterministic seeds.
- `WolfPetCompanion.kt` adds the tappable Jack companion view and reuses the existing paired sprite resource, cropping its left dark-wolf panel. The separate `wolf_jack.webp` binary was not added in this patch; the source artwork is therefore not pixel-identical to the intended standalone Jack image.

## Kept from current main

The existing `SmartbarModePolicy` implementation and its 16 tests remain authoritative. Current password/unsupported-field guards, the owner's optimized English/Russian dictionaries, and the merged PR #35/#36 dictionary optimizations are not replaced by the older Stage 3 ZIP contents.

## Validation and limits

- The HUD and motion source files were compared against the supplied ZIP.
- The pure Kotlin motion tests are included for CI.
- Full Gradle/Android compilation and device rendering are left to GitHub Actions and the target Android device; this environment cannot fetch the pinned Gradle distribution.
- No Rust/JNI module is introduced: the new work is Android UI and small state logic, not a heavy compute path.
