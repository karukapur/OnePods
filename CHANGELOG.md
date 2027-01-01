# Changelog

## Unreleased · 1 January 2027

- Switched to Inter and restored project-generated gesture sounds.
- Added offline license texts, attribution and release source packaging.


## 1.1.0-beta.3 · 30 December 2026

- Added an optional interactive Live Alerts demo and settings shortcut during setup on Android 16 and later.
- Redesigned first-run privacy and permission screens. Nearby devices is the only required permission. Notifications, phone access and overlays are individually optional.
- Restored model-specific earbud and case images, typography, listening-mode icons, popup videos, widget artwork and gesture sounds.
- Added a subtle ten-second floating animation in the expanded alert and removed the grey tile.
- Smoothed Live Alert expansion, swipe dismissal and battery updates. Repeated identical readings no longer repost the notification.
- Moved audio reconnection after a reversed switch to the dashboard. The separate persistent battery notification is gone.
- Added a shortcut for Background Service Status under Connection alerts. It works before the first successful connection.
- Restored the equalizer preview in release notes and an issue composer that opens the Android share sheet.

## 1.1.0-beta.2 · 26 December 2026

- The dashboard explains when Bluetooth is off, Nearby devices access is missing or no saved AirPods are available. New prompts are translated for all supported locales.
- After you approve turning on Bluetooth, OnePods gives Android two seconds to connect before trying your saved AirPods once. Manual retry stays available if the attempt fails.
- The connection alert appears sooner and battery updates arrive without waiting for handshake retries. Swipe up to collapse the expanded controls.
- The expanded alert has a cleaner header and a comet trail on each battery bar. Low charge uses coral and unavailable readings stay unlit.
- Updated the app icon with the midnight navy glass design.

## 1.1.0-beta.1 · 26 December 2026

First OnePods public beta candidate.

- Glass dashboard with individual battery readings and quick listening modes.
- Four-second connection alerts with expanded controls on supported phones.
- Conversation Awareness, Adaptive Audio, stem controls and automatic switching preferences without purchases.
- Original earbud illustrations, connection animations and gesture feedback.
- A dedicated release signing identity, local diagnostic filters and permission prompts for call features.

See [compatibility](docs/compatibility.md) and [the debug-build migration warning](docs/installation.md).
