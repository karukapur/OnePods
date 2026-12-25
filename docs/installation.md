# Install the public beta

1. Check [compatibility](compatibility.md). Download the APK and SHA256SUMS from the [beta release](https://github.com/karukapur/OnePods/releases/tag/v1.1.0-beta.1).
2. Compare the APK hash with the published value. On macOS use `shasum -a 256 OnePods-1.1.0-beta.1.apk`. On Linux use `sha256sum OnePods-1.1.0-beta.1.apk`.
3. Open the APK on your phone. Allow installation from the chosen file manager if prompted. You can turn this permission off again after installation.
4. Pair the AirPods in Android Bluetooth settings, open OnePods and allow Nearby devices. Enable notifications for alerts. Only enable overlays and phone access if you use those features.
5. In Settings → Connection alerts, try Preview on Home screen. On the tested OxygenOS build, enable Live Updates for OnePods and choose Open app for capsule taps. The latter setting affects other apps too.

## Switching from a personal build

The public release uses a dedicated certificate and the same app ID as earlier OnePods debug builds. Android rejects an update signed with another key. Keep the debug build if you need its data. Moving to the public APK requires recording your preferences and removing the debug install first, which erases local data. Restore preferences manually and add widgets and the Quick Settings tile again. No automatic transfer from other companion apps is supported.

For future updates, install a newer public release over the current one. Keep only one AirPods companion active at a time.
