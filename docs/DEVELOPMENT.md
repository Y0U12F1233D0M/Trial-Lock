# Development guide

## Requirements

- JDK 21 (use the same major version as CI).
- Android SDK / Android build tooling required by the Morphe patch build.
- Git and a working Gradle wrapper.
- Morphe Desktop or a compatible patch manager for end-to-end APK testing.

## Build

```bash
./gradlew buildAndroid
```

Expected output: a versioned `.mpp` file under `patches/build/libs/`.

## Validation checklist

- [ ] Gradle build completes successfully.
- [ ] Patch bundle contains the expected patch metadata.
- [ ] Patch is visible to Morphe Desktop/Manager.
- [ ] Supported APK patches without fingerprint errors.
- [ ] Unsupported APK fails with a clear compatibility message.
- [ ] First launch starts the trial exactly once.
- [ ] Relaunch does not reset the start timestamp.
- [ ] Expiry dialog text and EXIT action match the specification.
- [ ] Clearing app data resets the trial state.
- [ ] No network access is required for the timer.

## Release policy

A release is not ready until the `.mpp` artifact has been generated and tested. The release workflow must attach the generated artifact, not a placeholder or renamed source file.
