# Compatibility

Android 13 or higher is required to install. Bluetooth audio alone does not establish a control connection.

| Setup | Evidence |
| --- | --- |
| OnePlus 13s, OxygenOS 17, AirPods Pro 2 | Development build showed live earbud percentages, listening controls, settings and a timed notification. The case did not report during that check. |
| Other Android phones and earbud generations | Untested. Firmware and the phone’s Bluetooth stack determine available controls. |
| Calls and automatic switching | Require matching phone events and earbud states. Phone permissions are needed for calls. Physical handoff and call gestures remain unverified. |
| Optional system integrations | Some Transparency and Loud Sound Reduction controls require an active Xposed vendor ID hook. Audio disconnect when unworn requires privileged Bluetooth permission. |

A dash means no current reading. The beta is not a certified hearing protection device. The signed public build has been checked at build time only.
