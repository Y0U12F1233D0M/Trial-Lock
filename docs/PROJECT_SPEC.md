# Project specification

## Confirmed product behavior

| Area | Decision |
|---|---|
| Trial duration | Chosen at patch time; planned range 1–90 days |
| Trial start | First launch of the patched app |
| Persistence | App-private local preferences |
| Network | No network dependency for the local timer |
| Expiration UI | Native Android alert dialog |
| Dialog title | Application Error |
| Dialog message | An unexpected problem occurred. Please close this application. |
| Dialog action | EXIT |
| Clear app data | Resets the locally stored trial timestamp |

## Architecture plan

1. **Patch layer (Kotlin):** inspect the target APK, locate a supported app lifecycle method, and inject a call into that method.
2. **Runtime layer (Java/Kotlin extension):** store the first-run timestamp, compare elapsed time against the configured duration, and present the expiration dialog.
3. **Build layer (Gradle):** compile the patch project into a Morphe-compatible `.mpp` bundle.
4. **Release layer (GitHub Actions):** build, verify, and attach the exact generated `.mpp` artifact to a versioned GitHub Release.

## Compatibility requirements

- Never silently publish a patch that has not compiled.
- Never claim universal compatibility based only on a successful build.
- Detect unsupported lifecycle layouts and stop with a useful patch error.
- Avoid hard-coded app package names unless a specific app integration requires one.
- Do not alter server-side licensing, payment, subscription, or entitlement systems.
- Preserve the app's existing lifecycle behavior and call order.

## Open engineering work

- Implement robust discovery of the launch lifecycle entry point across APKs.
- Define how the patch-time duration is exposed in the Morphe patch UI/CLI.
- Add runtime implementation and bytecode injection.
- Add unit tests for first launch, elapsed duration, clock rollback, and preference reset.
- Test against multiple APKs with different Application and Activity structures.
- Add CI build and release automation only after the project build is validated.
