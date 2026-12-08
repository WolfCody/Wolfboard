# WolfBoard privacy notice

**Scope:** this notice describes the current WolfBoard development source line. It is not a statement about future releases or third-party services that a user may open independently.

## Keyboard input

WolfBoard is an input method. Text typed into a keyboard can be sensitive. WolfBoard has no cloud-sync, no analytics and no automatic translation: ordinary typing never leaves the device.

## Translator (Stage 4)

The translate bar is the only part of WolfBoard that uses the network, and it sends text only after the user opens it (the globe button in the Smartbar).

- **What is sent:** only the text typed into the translate bar (or the text that was selected in the field when the bar was opened), together with the chosen source and target language. Text typed anywhere else is never sent.
- **Who receives it:** by default Google Translate (`translate.googleapis.com`, an unofficial key-less endpoint); if that fails, MyMemory (`api.mymemory.translated.net`). The user can restrict this to one of the two in Settings > Translator. Those services have their own privacy policies and may log requests and IP addresses.
- **When it is not available:** the translate bar refuses to open in password fields and in incognito mode, and in fields that are not text fields (numbers, phone, date).
- **Consent:** a notice is shown the first time the bar is opened. Translating while typing can be switched off; then text is sent only when the user presses the translate button or Enter.
- **What is stored:** nothing. Translations are not saved, not added to the personal dictionary and not logged. Only the language choices are kept as settings.
- **Transport:** HTTPS only, short timeouts, no cookies, no account, no API key.

## Crash information

The app's crash handler records diagnostic information locally so that a user can inspect and copy it. It does not contain an automatic crash-upload service in the current WolfBoard changes. A user may choose to copy a report and submit it manually to GitHub; review and redact it before sharing.

## Clipboard and local settings

Keyboard settings, customizations, and clipboard features are managed by the app on the device. The operating system clipboard and any third-party app used with Android's share interface remain subject to their own behaviour and privacy policies.

## Network and external links

The application manifest requests the Android `INTERNET` permission solely for the translate bar described above. Some buttons may open GitHub or other web pages in the user's browser; those sites are governed by their own privacy policies. This notice does not cover browser activity or third-party extension content.

## Changes to this notice

This notice must be reviewed whenever WolfBoard adds a network service, translation provider, analytics, telemetry, crash upload, or cloud feature. Such functionality must be disclosed before release.
