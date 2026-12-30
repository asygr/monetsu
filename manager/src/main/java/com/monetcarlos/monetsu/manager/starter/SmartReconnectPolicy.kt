package com.monetcarlos.monetsu.manager.starter

/** Foreground reconnect uses an existing authorization and never prepares a new route. */
internal object SmartReconnectPolicy {
    const val DEFAULT = true
    const val COOLDOWN_MS = 60_000L

    enum class Route { OFFLINE, TCP, TLS }

    fun eligible(
        optedIn: Boolean,
        foreground: Boolean,
        primaryUser: Boolean,
        unlocked: Boolean,
        lastAdb: Boolean,
        serviceStopped: Boolean,
        automaticAllowed: Boolean,
        developerOptionsEnabled: Boolean,
        debuggingPaused: Boolean,
        debuggingRestricted: Boolean,
        bootKnown: Boolean,
        bootStartupPending: Boolean,
        rootBootSelected: Boolean,
        recoveryPending: Boolean = false,
    ): Boolean = optedIn && foreground && primaryUser && unlocked && lastAdb &&
        serviceStopped && automaticAllowed && developerOptionsEnabled &&
        !debuggingPaused && !debuggingRestricted && bootKnown && !bootStartupPending &&
        !rootBootSelected && !recoveryPending

    // Wait only for a foreground, previously authorized wireless route. A
    // ready local helper or TCP route must never depend on Wi-Fi.
    fun shouldWaitForWifi(enabled: Boolean, eligible: Boolean, paired: Boolean,
        wifiConnected: Boolean, localRouteReady: Boolean, discoveryAllowed: Boolean): Boolean =
        enabled && eligible && paired && !wifiConnected && !localRouteReady && discoveryAllowed

    /** A stored TCP candidate still requires a fresh authenticated handshake.
     * TLS requires the system's existing listener and either a known port or
     * permission to discover its local advertisement. No listener is opened. */
    fun route(
        tcpAuthorized: Boolean,
        rememberedTcpPort: Int?,
        paired: Boolean,
        wirelessEnabled: Boolean,
        configuredTlsPort: Int?,
        localNetworkGranted: Boolean,
        systemTlsPort: Int?,
        wifiConnected: Boolean,
        offlineHelperReady: Boolean = false,
    ): Route? = when {
        offlineHelperReady -> Route.OFFLINE
        tcpAuthorized && rememberedTcpPort != null && rememberedTcpPort in 1024..65535 ->
            Route.TCP
        paired && wirelessEnabled &&
            ((configuredTlsPort != null && configuredTlsPort in 1..65535) ||
                (localNetworkGranted &&
                    ((systemTlsPort != null && systemTlsPort in 1..65535) || wifiConnected))) ->
            Route.TLS
        else -> null
    }

    /** One attempt at a time, with cooldown across Activity resumes/recreation. */
    class AttemptGate(private val cooldownMs: Long = COOLDOWN_MS) {
        private var lastAttempt: Long? = null
        private var inProgress = false

        @Synchronized
        fun tryBegin(nowMs: Long): Boolean {
            val previous = lastAttempt
            if (inProgress || (previous != null && nowMs - previous < cooldownMs)) return false
            lastAttempt = nowMs
            inProgress = true
            return true
        }

        @Synchronized
        fun finish() {
            inProgress = false
        }
    }
}
