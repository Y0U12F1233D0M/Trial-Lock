# Development progress

## 2026-12-26 — Repository bootstrap and first implementation pass

- Confirmed the GitHub repository was empty before setup.
- Confirmed the connected GitHub account matches the repository owner and reports push/admin permission.
- Initialized the repository on `main` with project documentation and Gradle/Morphe build structure.
- Added Gradle wrapper scripts, wrapper properties, and wrapper JAR.
- Added a GitHub Actions build-verification workflow.
- Added the first runtime component, `TrialLockRuntime`, with app-private first-launch persistence, a local duration check, and the approved native expiry dialog.
- Added the first patch entry point. It reads the target APK manifest, resolves the MAIN/LAUNCHER activity, and injects the runtime check before each normal return from that activity's `onCreate(Bundle)`.
- Added a patch-time duration option (1–90 days; default 7).
- Added a complete GPL-3.0 license text and independent-project notice.

## Current implementation boundaries

- The current injection strategy requires the launcher activity to define its own `onCreate(Bundle)` method. APKs that inherit this method or use unusual launch flows will fail with an explicit compatibility error rather than silently producing a no-op patch.
- A successful Gradle build only verifies compilation and bundle generation. It does not prove compatibility with every APK.
- The local timer cannot obtain trusted time without a server. Backward clock movement is clamped to the last observed time, but moving the device clock forward can still cause early expiry.
- Clearing the target app's data resets the stored trial timestamp by design.
- No stable GitHub Release has been published yet. The first generated `.mpp` must be validated against real APKs before release.

## Next steps

1. Confirm the initial GitHub Actions build completes and fix any compile/configuration errors.
2. Test the generated `.mpp` against at least two APKs with different launcher/activity structures.
3. Verify first-launch persistence, expiry behavior, dialog copy, EXIT action, and app-data reset.
4. Improve compatibility handling for inherited launcher lifecycle methods if practical.
5. Add a release workflow that attaches the built `.mpp` only after end-to-end validation.
