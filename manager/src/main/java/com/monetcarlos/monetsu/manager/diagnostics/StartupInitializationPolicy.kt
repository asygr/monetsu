package com.monetcarlos.monetsu.manager.diagnostics

/** UI policy only; ServiceStartup still validates actual authorization and transport. */
internal object StartupInitializationPolicy {
    const val GUARD_DEFAULT = false

    fun needsDiscoveryPermission(tcp: Int?, fixedWireless: Int?, required: Boolean?, granted: Boolean?): Boolean =
        tcp == null && fixedWireless == null && required != false && granted != true
}
