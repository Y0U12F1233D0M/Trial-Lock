package id.triallock.patches

/**
 * Build/release gate for the bootstrap implementation.
 *
 * This remains false until APK-level compatibility and runtime tests pass.
 */
internal object ImplementationStatus {
    const val IS_PRODUCTION_READY = false
    const val MESSAGE = "APK compatibility and end-to-end runtime validation are pending."
}
