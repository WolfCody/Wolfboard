# WolfBoard roadmap

WolfBoard is developed in focused stages. This roadmap describes the intended project direction; planned items are not promises of a release date.

## Status at a glance

| Stage | Focus | Status |
| --- | --- | --- |
| 1 — LOOK | Theme, key appearance, hints, one-handed panel | Implemented; static review complete |
| 2 — FEEL | Sound, haptics, popups, input responsiveness | Next |
| 3 — SMARTBAR | Typing candidates and quick actions | Planned |
| 4 — TRANSLATOR | Manually triggered text translation | Planned |
| 5 — BRAND & RELEASE | App identity, signing, CI, release packaging | Planned |

> **Validation note:** Stage 1 has been statically reviewed, but a successful Gradle build and real-device validation have not yet been confirmed for this revision. A stage must not be described as release-ready until its build and device checks pass.

## Stage 1 — LOOK

**Goal:** establish the WolfBoard visual identity while preserving the underlying keyboard behavior.

- [x] Add the Wolf Red theme with an AMOLED-black background and red accents.
- [x] Introduce capsule-style key surfaces, outlines, and pressed states.
- [x] Improve the visibility and spacing of digit and punctuation hints.
- [x] Refine the one-handed panel with a slimmer, dark-gray appearance.
- [x] Set the long-press default to 200 ms.
- [x] Disable haptic feedback by default.
- [x] Keep the original red theme variants available.
- [x] Perform static stylesheet and configuration checks.
- [ ] Build the debug APK successfully.
- [ ] Verify keyboard behavior and layout on a physical Android device.

Implementation details and the device checklist are in [WOLFBOARD_STAGE_1_LOOK.md](wolfboard/WOLFBOARD_STAGE_1_LOOK.md).

## Stage 2 — FEEL

**Goal:** make key interaction feel responsive and consistent.

- [ ] Integrate the available paw-style key sounds through a managed audio playback component.
- [ ] Respect the user's audio-feedback preference and configured volume.
- [ ] Remove vibration behavior and its permission rather than relying only on a disabled default.
- [ ] Improve long-press popup information and alternative-key visibility.
- [ ] Review touch timing, key spacing, and gesture thresholds.
- [ ] Test audio loading, fallback behavior, and cleanup on service shutdown.
- [ ] Validate that no vibration occurs during normal typing or special-key actions.

## Stage 3 — SMARTBAR

**Goal:** make the smartbar useful in both typing and editing states.

- [ ] Show the candidate row while text is being entered.
- [ ] Restore quick-edit actions when the editor is empty or the user is not actively typing.
- [ ] Avoid blank candidate areas and unnecessary layout flicker.
- [ ] Preserve the existing animation and respect the relevant user preferences.

## Stage 4 — TRANSLATOR

**Goal:** provide a clear, manually controlled translation action from the keyboard.

- [ ] Add a translation action to the smartbar.
- [ ] Make translation user-triggered by default; any live preview must be optional and off by default.
- [ ] Provide clear source/target language behavior and an editable result.
- [ ] Never send text from password, visible-password, or incognito fields.
- [ ] Explain when text will leave the device before the first translation request.
- [ ] Handle network errors, timeouts, long text, and provider fallback without blocking the keyboard UI.

## Stage 5 — BRAND & RELEASE

**Goal:** make the application identity and release process consistent with the WolfBoard project.

- [ ] Finalize the app name, icon, package/application ID, and in-app credits.
- [ ] Decide how existing installations and user settings will be affected by any package ID change.
- [ ] Configure a stable signing and release process.
- [ ] Keep CI focused on workflows that are used by WolfBoard.
- [ ] Verify license and third-party attribution notices in source and packaged builds.
- [ ] Complete clean-install, upgrade, and real-device testing.
- [ ] Publish a release only after build, signing, and device checks pass.

## Release criteria

A release should not be marked stable until all of the following are true:

- The intended build variant completes successfully in CI.
- The keyboard installs, enables, and works on supported Android devices.
- Layouts, themes, one-handed mode, popups, and input feedback have been checked.
- Sensitive-field handling and any network-dependent features have been reviewed.
- Signing, package identity, versioning, and attribution are documented.
