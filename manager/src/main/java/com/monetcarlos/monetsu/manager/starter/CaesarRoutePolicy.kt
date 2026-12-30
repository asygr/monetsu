package com.monetcarlos.monetsu.manager.starter

internal object CaesarRoutePolicy {
    enum class Route { HELPER, TCP }

    /** A remembered listener is only a candidate; the real startup performs
     * the authenticated loopback handshake. A configured port alone is not consent. */
    fun route(helperReady: Boolean, tcpAuthorized: Boolean, candidatePort: Int?): Route? = when {
        helperReady -> Route.HELPER
        tcpAuthorized && candidatePort != null && candidatePort in 1024..65535 -> Route.TCP
        else -> null
    }

    // A pending Wi-Fi job cannot block a ready local route. The existing
    // serialized startup lock and no-replace policy handle a later job.
    fun blockedByPendingBoot(bootPending: Boolean, localRoute: Boolean): Boolean =
        bootPending && !localRoute
}
