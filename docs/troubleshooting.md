# Troubleshooting


- **Bluetooth is off.** Tap **Turn on Bluetooth** and approve Android’s prompt. Keep your AirPods nearby. If they stay disconnected, tap the reconnect card.
- **OnePods needs access.** Allow Nearby devices in Android’s app permissions. If you see **Connect your AirPods**, open Bluetooth settings and select your AirPods.
- **Audio plays but controls are missing.** Confirm Nearby devices access, close other companion apps and reconnect the earbuds. Check the exact phone OS and earbud firmware before reporting a compatibility issue.
- **Hide the ongoing notification.** Tap the notification or go to OnePods → Settings → Connection alerts → Ongoing notification. In Android settings, turn off only **Background Service Status**. This hides the notification even when connected. Automatic detection stays enabled. Leave **Connection battery** enabled for Live Alerts.
- **Another device reversed a switch.** Tap Reconnect audio to this phone on the connected dashboard. Some phones require additional Bluetooth access.
- **An alert never appears.** Check notification access and Live Update settings. Enable Live connection alert, return to your Home screen and reconnect your AirPods. Android can suppress short alerts.
- **Switching does nothing.** Select at least one AirPods state and one phone event. Both must match. Unknown states and two unworn earbuds prevent automatic switching.
- **Calls are ignored.** Check Phone permission in Android settings. Answering and declining by gesture requires additional call handling access.
- **Installation fails.** Check the signing-key warning in [installation](installation.md).

## Connections missed after the phone sits idle

Check whether Bluetooth audio connects and whether OnePods controls work. If only the battery alert is missing, check notification settings first. If detection only recovers after opening OnePods, go to **Troubleshooting → Background activity**.

- **App info** opens Android settings for OnePods. Check battery usage and allow background use if restricted.
- **Battery optimization** opens Android’s optimization list. Select All apps if needed to find OnePods. Optimization is normally enabled. Change it only if missed connections persist, since exemptions may increase battery use.

Phone makers can impose additional limits. Menu names vary by model and software version. Try one change at a time and retest.

- **[Xiaomi / HyperOS](https://www.mi.com/global/support/faq/details/KA-497677/)** — Open Settings → Apps → Permissions → Background autostart and enable OnePods.
- **[vivo / Funtouch OS](https://asia-exstatic-vivofs.vivo.com/PSee2l50xoirPK7y/1709715366998/f9532f1c8e2f58c1c7f9b8a7cfeba7bc.pdf#page=24)** — In Battery → Background power consumption management, allow OnePods to run in the background.
- **[Samsung / One UI](https://www.samsung.com/us/support/galaxy-battery/optimization/)** — Under Battery → Background usage limits, remove OnePods from sleeping or deep sleeping apps and add it to Never sleeping apps if available.
- **[OnePlus / OxygenOS](https://service.oneplus.com/content/dam/support/user-manuals/common/OxygenOS_14.0_User_Manual.pdf#page=180)** — Open App info → Battery usage → Allow background activity. On older versions, look under Battery → More settings → App battery management → OnePods.

If you used Force stop or stopped OnePods from Android’s Active apps list, reopen OnePods before testing.

[Report a problem](https://github.com/karukapur/OnePods/issues/new/choose) with model, OS, firmware and steps. Do not post raw diagnostics, pairing data or device identifiers.
