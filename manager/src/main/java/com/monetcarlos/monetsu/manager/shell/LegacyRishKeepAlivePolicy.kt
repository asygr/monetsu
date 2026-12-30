package com.monetcarlos.monetsu.manager.shell

/** A legacy-client compatibility service never starts or authorizes a privileged service. */
internal object LegacyRishKeepAlivePolicy {
    const val KEY = "legacy_rish_keepalive"
    const val DEFAULT_ENABLED = false

    fun allowed(optedIn: Boolean, unlocked: Boolean, liveBinder: Boolean,
                notificationsEnabled: Boolean, channelEnabled: Boolean): Boolean =
        optedIn && unlocked && liveBinder && notificationsEnabled && channelEnabled
}
