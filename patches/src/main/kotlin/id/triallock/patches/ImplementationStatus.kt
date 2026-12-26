package id.triallock.patches

/**
 * Temporary marker while the lifecycle injection implementation is being developed.
 *
 * This is deliberately not exposed as a selectable patch. A build of this bootstrap
 * repository is not a functional trial-lock package and must not be released as one.
 */
internal object ImplementationStatus {
    const val IS_PRODUCTION_READY = false
    const val MESSAGE = "Trial-Lock runtime and APK lifecycle injection are not implemented yet."
}
