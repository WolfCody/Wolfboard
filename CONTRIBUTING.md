# Contributing to WolfBoard

Thanks for taking the time to improve WolfBoard. The project is independently maintained, and every issue or pull request is reviewed on its own merits. A response or merge is not guaranteed.

## Before opening an issue

- Search existing issues for the same problem or proposal.
- Use the issue forms so important environment details are not missed.
- Keep one bug or feature proposal per issue.
- For bugs, include the exact steps to reproduce, expected behavior, actual behavior, device model, and Android version.
- Remove passwords, private messages, personal data, and other sensitive content from screenshots and logs before posting.

## Pull requests

- Keep changes focused and explain the reason for the change.
- Link the related issue when one exists.
- Describe all user-visible behavior changes.
- State which checks you ran: static review, Gradle build, and/or physical-device testing.
- Do not claim a test passed unless you actually ran it.
- Do not add APKs, generated build outputs, signing keys, credentials, local configuration files, or unredacted crash dumps.
- Preserve upstream copyright headers, license files, and third-party notices when modifying derived code.
- For significant changes to keyboard input, themes, or settings, include the affected device/API details and screenshots when practical.

## Build locally

### Requirements

- JDK 17
- Android SDK with Android 36 platform/build tools
- CMake and Ninja

### Debug build

~~~bash
./gradlew clean assembleDebug
~~~

The expected APK is written to:

~~~text
app/build/outputs/apk/debug/app-debug.apk
~~~

The repository's **WolfBoard Android CI** workflow runs this build for pull requests and pushes to the main branch.

## Project direction

Check [ROADMAP.md](ROADMAP.md) before proposing a large feature. The development guide and stage notes are in the [wolfboard directory](wolfboard/).

## Licensing and attribution

WolfBoard is based on FlorisBoard v0.5.2. Keep the upstream license and copyright notices intact. Read [LICENSE](LICENSE) and [the WolfBoard project notice](wolfboard/NOTICE-WOLFBOARD.md) before redistributing modified builds.
