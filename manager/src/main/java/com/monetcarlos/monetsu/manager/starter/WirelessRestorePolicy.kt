package com.monetcarlos.monetsu.manager.starter

/** The app can request the system wireless setting only after existing authorization. */
internal object WirelessRestorePolicy {
    fun allowed(
        sdk: Int,
        requested: Boolean,
        primaryUser: Boolean,
        unlocked: Boolean,
        paired: Boolean,
        hasSettingsPermission: Boolean,
        developerOptionsEnabled: Boolean,
        developerOptionsPaused: Boolean,
        debuggingRestricted: Boolean,
    ): Boolean = sdk >= 30 && requested && primaryUser && unlocked && paired && hasSettingsPermission &&
        developerOptionsEnabled && !developerOptionsPaused && !debuggingRestricted
}
