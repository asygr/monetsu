package com.monetcarlos.monetsu.manager.lsposed

/** Eligibility is not a privilege grant. Even READY requires ordinary su authorization. */
internal object LsposedStartupPolicy {
    const val ENABLED = "lsposed_startup_enabled"
    const val DEFAULT = false
    const val HOST_PACKAGE = "com.monetcarlos.monetsu"
    const val MODULE_PACKAGE = "$HOST_PACKAGE.lsposed"

    enum class Status { UNAVAILABLE, MISSING, MISMATCHED, NOT_LOADED, READY }

    fun status(hostProcess: Boolean, primaryUnlockedUser: Boolean, modulePresent: Boolean,
               matchingSignature: Boolean, matchingVersion: Boolean, loadedMarker: Boolean): Status = when {
        !hostProcess || !primaryUnlockedUser -> Status.UNAVAILABLE
        !modulePresent -> Status.MISSING
        !matchingSignature || !matchingVersion -> Status.MISMATCHED
        !loadedMarker -> Status.NOT_LOADED
        else -> Status.READY
    }

    fun allowed(status: Status, optedIn: Boolean, requestedExplicitly: Boolean): Boolean =
        status == Status.READY && optedIn && requestedExplicitly
}
