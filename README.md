# Trial-Lock

Independent Android patch project that adds a configurable, first-launch local trial gate to an APK through a Morphe-compatible patch bundle (`.mpp`).

## Project status

- The Gradle build currently produces `patches-0.1.0.mpp`.
- The patch is a **universal patch**: it does not declare a fixed target package, because it is intended to be selected for an app chosen by the user.
- A successful bundle build confirms compilation and packaging only. APK-level runtime validation is still pending; treat this build as experimental.

## Important: why Morphe may show "No patches"

Trial-Lock is universal, not an app-specific patch source. Morphe Manager may therefore show no app-specific patches for an ordinary app card, or hide the patch under its universal-patches section.

To use it:

1. Add the `.mpp` file as a local patch bundle in Morphe Manager.
2. Enable **Advanced / Expert mode** if the app-selection flow requires it.
3. Use **Other apps** to select the APK or installed app you want to test. This flow is intended for apps without app-specific patch metadata.
4. In the patch-selection screen, expand or enable **Show universal patches** and select **Trial Lock**.
5. If Trial Lock is still absent, open the bundle/source details and confirm that the source is enabled and finished loading. Update Morphe Manager to a version that supports `.mpp` bundles.

Morphe Manager documentation:
- [Patch sources](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md)
- [Home screen and Other apps](https://github.com/MorpheApp/morphe-manager/blob/main/docs/home-screen.md)

The desktop CLI can independently list universal patches with `list-patches --with-universal-patches`. A normal package-name filter will not make a universal patch app-specific.

## Intended behavior

- Configure the trial duration at patch time (1–90 days; default 7).
- Start the trial clock on the first launch after patching.
- Persist the first-launch timestamp locally in app-private preferences.
- Keep the check offline; no account, server, or network dependency.
- After expiry, show a native Android dialog:
  - Title: **Application Error**
  - Message: **An unexpected problem occurred. Please close this application.**
  - Button: **EXIT**
- Clearing the target app's data resets its local trial state.

## Compatibility limitations

A truly universal Android patch cannot safely assume every APK has the same lifecycle entry point or bytecode layout. The current implementation locates the MAIN/LAUNCHER activity and injects the check into its own `onCreate(Bundle)` method. Apps whose launcher activity inherits that method, or use unusual launch flows, will fail with an explicit compatibility error.

The patch has not yet been applied to representative real APKs. Runtime behavior, dex verification, installability, and the exact dialog flow remain unverified.

The local timer cannot obtain trusted time without a server. Moving the device clock forward can cause early expiry. Clearing the target app's data resets the stored trial timestamp by design.

## Build

The project uses the Morphe patch project structure and Gradle task conventions.

```bash
./gradlew :patches:buildAndroid
```

The bundle is generated under `patches/build/libs/` as a versioned `.mpp` file.

## Releases

GitHub Actions currently uploads the generated `.mpp` as a workflow artifact. A GitHub Release is not published until APK-level validation is complete. Do not treat a green Gradle build as proof of runtime compatibility.

## Development and safety

- Source code is maintained in this repository.
- Do not commit generated APKs, signing private keys, Gradle caches, or local credentials.
- This project is intended for testing and controlling trial behavior in apps you own or are authorized to modify. It does not remove server-side entitlement checks or grant access to paid services.
- This project is independent and is not affiliated with or endorsed by Morphe. See [NOTICE](NOTICE) and [LICENSE](LICENSE).
