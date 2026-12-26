# Trial-Lock

Independent Android patch project for creating a configurable, first-launch trial gate as a Morphe-compatible patch package (`.mpp`).

> **Project status: bootstrap / implementation in progress.** The repository infrastructure is being initialized. No production `.mpp` package is published yet.

## Intended behavior

- Configure the trial duration when building/applying the patch (supported range planned: 1–90 days).
- Start the trial clock on the first app launch after patching.
- Persist the first-launch timestamp locally using Android app-private preferences.
- Keep the check offline; no account, server, or network dependency.
- After expiry, show a native Android dialog:
  - Title: **Application Error**
  - Message: **An unexpected problem occurred. Please close this application.**
  - Button: **EXIT**
- Clearing the target app's data resets its local trial state.

## Important compatibility note

A truly universal Android patch cannot safely assume every APK has the same lifecycle entry point or bytecode layout. The implementation must identify supported application/activity entry points, fail clearly when a target is unsupported, and be tested against representative APKs before being described as universal.

## Build

The project uses the official Morphe patch project structure and Gradle task conventions.

```bash
./gradlew buildAndroid
```

The Morphe patch bundle is generated under `patches/build/libs/` as a versioned `.mpp` file.

## Applying

Load the generated `.mpp` package in Morphe Desktop or a compatible Morphe patch manager, select a supported target APK, and inspect the patcher's compatibility result before applying it.

## Development

- Source code is maintained in this repository.
- Build/runtime requirements and implementation decisions are documented in [docs/](docs/).
- Do not commit generated APKs, signing private keys, Gradle caches, or local credentials.
- Releases must include the compiled `.mpp` artifact and source code for the corresponding version.

## Compatibility and safety

This project is intended for testing and controlling trial behavior in apps you own or are authorized to modify. It does not remove a vendor's server-side entitlement checks or grant access to paid services. The patch only governs the local behavior implemented in the patched APK.

## License and attribution

This project is independently maintained and is not affiliated with or endorsed by Morphe. Morphe is referenced only to describe patch-package compatibility. See [NOTICE](NOTICE) for the upstream naming restriction and [LICENSE](LICENSE) for licensing details.
