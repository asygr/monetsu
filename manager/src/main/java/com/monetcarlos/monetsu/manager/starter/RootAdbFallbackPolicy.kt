package com.monetcarlos.monetsu.manager.starter

/** Opt-in downgrade to an already authorized Shell connection; never a new pairing. */
internal object RootAdbFallbackPolicy {
    const val ENABLED = "root_adb_fallback"
    const val DEFAULT = false

    fun eligible(source: StartSource, failure: StartFailure, requested: Boolean,
                 ready: Boolean, replacing: Boolean, specialRoute: Boolean): Boolean =
        requested && (source == StartSource.MANUAL || source == StartSource.BOOT) &&
            failure == StartFailure.ROOT_DENIED && ready && !replacing && !specialRoute

    fun ready(optedIn: Boolean, primaryUser: Boolean, unlocked: Boolean, automaticAllowed: Boolean,
              developerOptionsEnabled: Boolean, wirelessEnabled: Boolean,
              debuggingPaused: Boolean, debuggingRestricted: Boolean, paired: Boolean): Boolean =
        optedIn && primaryUser && unlocked && automaticAllowed && developerOptionsEnabled &&
            wirelessEnabled && !debuggingPaused && !debuggingRestricted && paired
}
