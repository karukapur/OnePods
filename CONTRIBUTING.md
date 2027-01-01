# Contributing


Use the [build instructions](README.md#build-locally). Keep changes focused, include tests and document the Android version, earbud model and permissions used for verification. Test light and dark modes and missing battery readings. Report limitations honestly. Submit only work you can distribute under the project license.

## Release builds

The release variant is unsigned unless the local maintainer has configured `~/.onepods/signing.properties`. Supply RELEASE_STORE_FILE (absolute path), RELEASE_KEY_ALIAS, RELEASE_STORE_PASSWORD and RELEASE_KEY_PASSWORD outside the repository. Protect the keystore and password file and keep encrypted offline backups. Debug builds use the Android debug key. Never upload credentials or Gradle caches.

1. Update `android/version.properties` and the changelog. Run `./gradlew assembleDebug testDebugUnitTest lintDebug assembleRelease bundleRelease releaseSource` from android with JDK 21.
2. Inspect the release manifest. Run `apksigner verify --verbose --print-certs` on the release APK and compare the signer against the previous public release.
3. Run `python3 ../tools/check_release.py` from `android/`. Review all changed dependencies and media for redistribution rights. Include the corresponding source for bundled third-party code where required, along with its license and attribution.
4. Tag the tested commit. Publish the matching ZIP from `app/build/outputs/source/` beside the APK, with checksums and clear download instructions. Provide equally accessible source at no extra charge for every binary distribution, including store builds. Keep older releases paired with their own source. Never reuse a published version for a changed build.

Build, install and test from this repository’s `android/` directory. Check the version and signing certificate of the exact APK before uploading. A sibling Android checkout is not required.

Run `python3 tools/media.py` from the root to stage gesture sounds in `artifacts/sounds/raw/`. The script uses only the Python standard library and leaves the Android resources untouched.
