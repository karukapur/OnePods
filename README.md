<p align="center"><img src="docs/images/icon.png" width="100" alt="OnePods"></p>

# OnePods

**AirPods controls for Android, designed for OxygenOS.**

Check the charge in each earbud, switch listening modes, and decide when your AirPods should follow your phone. OnePods brings these controls together in a compact dashboard with a four-second connection alert.

[![Android](https://github.com/karukapur/OnePods/actions/workflows/android.yml/badge.svg)](https://github.com/karukapur/OnePods/actions/workflows/android.yml)
![Android 13 and higher](https://img.shields.io/badge/minimum-Android%2013-1469ed)
[![License GPLv3+](https://img.shields.io/badge/license-GPLv3%2B-1469ed)](LICENSE)

[Download the beta](https://github.com/karukapur/OnePods/releases/tag/v1.1.0-beta.1) · [Installation](docs/installation.md) · [Compatibility](docs/compatibility.md) · [Troubleshooting](docs/troubleshooting.md)

<p align="center">
<img width="31%" src="docs/images/audio.png" alt="Audio settings and listening modes">
<img width="31%" src="docs/images/settings.png" alt="Live connection alerts and battery widget">
<img width="31%" src="docs/images/switching.png" alt="Automatic switching preferences">
</p>

*OnePlus 13s development build. Artwork and typography may differ in the beta.*

## What you can do

- See left, right and case percentages when the AirPods report them.
- Switch between Transparency, Adaptive Audio, Noise Cancellation and Off on compatible models.
- Adjust Conversation Awareness, Personalized Volume and press-and-hold actions.
- Choose when calls or media can switch audio to your phone.
- Add battery and listening widgets or use the Quick Settings tile.

All supported controls are included without purchases. Android 13 is the installation minimum. Bluetooth compatibility varies, and some options require additional system access. The development build was tested on a OnePlus 13s running OxygenOS 17 with AirPods Pro 2. Other combinations need testing.

## Build locally

Install JDK 21, Android SDK platform 37, Build Tools 36.0.0, NDK 28.0.13004108 and CMake 3.22.1. Set ANDROID_HOME to your SDK path.

```sh
cd android
./gradlew assembleDebug testDebugUnitTest lintDebug
```

The debug APK is in `app/build/outputs/apk/debug/`. See [contributing and release builds](CONTRIBUTING.md), [privacy](PRIVACY.md), [security](SECURITY.md) and the [changelog](CHANGELOG.md).

## License and origins

OnePods is a modified version of LibrePods, updated 26 December 2026. The project is free software under [GPLv3 or later](LICENSE), without warranty. [Source credits and changes](NOTICE.md).
