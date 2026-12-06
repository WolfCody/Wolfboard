# WolfBoard privacy notice

**Scope:** this notice describes the current WolfBoard development source line. It is not a statement about future releases or third-party services that a user may open independently.

## Keyboard input

WolfBoard is an input method. Text typed into a keyboard can be sensitive. The current development work does not add an automatic cloud-sync or automatic translation feature.

The planned translator is not implemented in this development snapshot. Before a translator is released, its provider, network behaviour, consent flow, and handling of password/incognito fields must be documented here.

## Crash information

The app's crash handler records diagnostic information locally so that a user can inspect and copy it. It does not contain an automatic crash-upload service in the current WolfBoard changes. A user may choose to copy a report and submit it manually to GitHub; review and redact it before sharing.

## Clipboard and local settings

Keyboard settings, customizations, and clipboard features are managed by the app on the device. The operating system clipboard and any third-party app used with Android's share interface remain subject to their own behaviour and privacy policies.

## Network and external links

The current application manifest does not request the Android `INTERNET` permission. Some buttons may open GitHub or other web pages in the user's browser; those sites are governed by their own privacy policies. This notice does not cover browser activity or third-party extension content.

## Changes to this notice

This notice must be reviewed whenever WolfBoard adds a network service, translation provider, analytics, telemetry, crash upload, or cloud feature. Such functionality must be disclosed before release.
