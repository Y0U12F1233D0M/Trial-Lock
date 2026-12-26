# Development progress

## 2026-12-26 — Repository bootstrap and first implementation pass

- Confirmed the GitHub repository was empty before setup.
- Confirmed the connected GitHub account matches the repository owner and reports push/admin permission.
- Initialized the repository on `main` with project documentation and Gradle/Morphe build structure.
- Added Gradle wrapper scripts, wrapper properties, and wrapper JAR.
- Added GitHub Actions build-verification and tagged-release workflows.
- Added the runtime component, `TrialLockRuntime`, with app-private first-launch persistence, a local duration check, and the approved native expiry dialog.
- Added the first patch entry point. It reads the target APK manifest, resolves the MAIN/LAUNCHER activity, and injects the runtime check before each normal return from that activity's `onCreate(Bundle)`.
- Added a patch-time duration option (1–90 days; default 7).
- Added the complete GPL-3.0 license text and independent-project notice.
- GitHub Actions build verification succeeded for commit `f115f7e23842b6717572d865f7421641666eb0c3` (run #17). The generated bundle `patches-0.1.0.mpp` was included in the workflow artifact `trial-lock-mpp` (artifact ID `17897126358`).

## Current implementation boundaries

- The current injection strategy requires the launcher activity to define its own `onCreate(Bundle)` method. APKs that inherit this method or use unusual launch flows will fail with an explicit compatibility error rather than silently producing a no-op patch.
- A successful Gradle build verifies compilation and bundle generation. It does not prove compatibility with every APK.
- The patch bundle has not yet been applied to a representative real APK. Runtime behavior, dex verification, installability, and the exact dialog flow remain unverified.
- The local timer cannot obtain trusted time without a server. Backward clock movement is clamped to the last observed time, but moving the device clock forward can still cause early expiry.
- Clearing the target app's data resets the stored trial timestamp by design.
- No GitHub Release has been published yet. The tagged-release workflow is ready to attach the generated `.mpp` file once a validated version is tagged.

## Next steps

1. Test the generated `.mpp` against at least two APKs with different launcher/activity structures.
2. Verify first-launch persistence, expiry behavior, dialog copy, EXIT action, and app-data reset.
3. Improve compatibility handling for inherited launcher lifecycle methods if practical.
4. Publish an explicitly experimental/pre-release first, then stable releases only after APK-level validation.
