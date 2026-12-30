# Contributing


Use the [build instructions](README.md#build-locally). Keep changes focused, include tests and document the Android version, earbud model and permissions used for verification. Test light and dark modes and missing battery readings. Report limitations honestly. Submit only work you can distribute under the project license.

## Release builds

The release variant is unsigned unless the local maintainer has configured `~/.onepods/signing.properties`. Supply RELEASE_STORE_FILE (absolute path), RELEASE_KEY_ALIAS, RELEASE_STORE_PASSWORD and RELEASE_KEY_PASSWORD outside the repository. Protect the keystore and password file and keep encrypted offline backups. Debug builds use the Android debug key. Never upload credentials or Gradle caches.

1. Update `android/version.properties` and the changelog. Run `./gradlew assembleDebug testDebugUnitTest lintDebug assembleRelease` from android with JDK 21.
2. Inspect the release manifest. Run `apksigner verify --verbose --print-certs` on the release APK and compare the signer against the previous public release.
3. Tag the exact tested commit. Export its source with `git archive`, including the Gradle wrapper. Publish the signed APK and source archive together with hashes and limitations.

Build, install and test from this repository’s `android/` directory. Check the version and signing certificate of the exact APK before uploading. A sibling Android checkout is not required.

The optional illustration and sound generator uses Python 3.12, Pillow 10.4 and ffmpeg with libx264. Run `python3 tools/media.py` from the root to generate alternatives in `artifacts/illustrations/`. This leaves the release resources untouched.
