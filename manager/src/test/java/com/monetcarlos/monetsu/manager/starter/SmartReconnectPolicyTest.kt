package com.monetcarlos.monetsu.manager.starter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartReconnectPolicyTest {
    private fun eligible(
        optedIn: Boolean = true, foreground: Boolean = true, primaryUser: Boolean = true,
        unlocked: Boolean = true, lastAdb: Boolean = true, stopped: Boolean = true,
        allowed: Boolean = true, developerOptions: Boolean = true, paused: Boolean = false,
        restricted: Boolean = false, bootKnown: Boolean = true, bootPending: Boolean = false,
        rootBoot: Boolean = false, recoveryPending: Boolean = false,
    ) = SmartReconnectPolicy.eligible(optedIn, foreground, primaryUser, unlocked, lastAdb,
        stopped, allowed, developerOptions, paused, restricted, bootKnown, bootPending, rootBoot, recoveryPending)

    @Test fun enabledByDefaultButRespectsDisabledPreferenceAndSafeForegroundState() {
        assertTrue(SmartReconnectPolicy.DEFAULT)
        assertTrue(eligible())
        assertFalse(eligible(optedIn = false))
        assertFalse(eligible(foreground = false))
        assertFalse(eligible(primaryUser = false))
        assertFalse(eligible(unlocked = false))
        assertFalse(eligible(lastAdb = false))
        assertFalse(eligible(stopped = false))
        assertFalse(eligible(allowed = false))
        assertFalse(eligible(developerOptions = false))
        assertFalse(eligible(paused = true))
        assertFalse(eligible(restricted = true))
        assertFalse(eligible(bootKnown = false))
        assertFalse(eligible(bootPending = true))
        assertFalse(eligible(rootBoot = true))
        assertFalse(eligible(recoveryPending = true))
    }

    private fun route(
        tcpAuthorized: Boolean = false, tcp: Int? = null,
        paired: Boolean = false, wifiDebugging: Boolean = false, configuredTls: Int? = null,
        localNetwork: Boolean = false, systemTls: Int? = null, wifiConnected: Boolean = false,
        offlineHelperReady: Boolean = false,
    ) = SmartReconnectPolicy.route(tcpAuthorized, tcp, paired, wifiDebugging, configuredTls,
        localNetwork, systemTls, wifiConnected, offlineHelperReady)

    @Test fun existingTcpWorksOfflineButRequiresPriorAuthorizationAndValidPort() {
        assertEquals(SmartReconnectPolicy.Route.TCP, route(tcpAuthorized = true, tcp = 30475))
        assertNull(route(tcp = 30475))
        assertNull(route(tcpAuthorized = true))
        assertNull(route(tcpAuthorized = true, tcp = 65536))
        assertNull(route(tcpAuthorized = true, tcp = 1023))
        assertEquals(SmartReconnectPolicy.Route.TCP, route(tcpAuthorized = true, tcp = 5555,
            paired = true, wifiDebugging = true, configuredTls = 31234))
    }

    @Test fun preparedHelperIsPreferredEvenWithoutWifiOrTcp() {
        assertEquals(SmartReconnectPolicy.Route.OFFLINE, route(offlineHelperReady = true))
        assertEquals(SmartReconnectPolicy.Route.OFFLINE,
            route(tcpAuthorized = true, tcp = 5555, paired = true, wifiDebugging = true,
                configuredTls = 41000, offlineHelperReady = true))
        assertNull(route(offlineHelperReady = false))
    }

    @Test fun tlsRequiresPairingAndAlreadyEnabledWirelessDebugging() {
        assertEquals(SmartReconnectPolicy.Route.TLS,
            route(paired = true, wifiDebugging = true, configuredTls = 41000))
        assertEquals(SmartReconnectPolicy.Route.TLS,
            route(paired = true, wifiDebugging = true, localNetwork = true, systemTls = 41000))
        assertEquals(SmartReconnectPolicy.Route.TLS,
            route(paired = true, wifiDebugging = true, localNetwork = true, wifiConnected = true))
        assertNull(route(wifiDebugging = true, configuredTls = 41000))
        assertNull(route(paired = true, configuredTls = 41000))
        assertNull(route(paired = true, wifiDebugging = true, systemTls = 41000))
        assertNull(route(paired = true, wifiDebugging = true, wifiConnected = true))
        assertNull(route(paired = true, wifiDebugging = true, localNetwork = true))
    }

    @Test fun wifiWaitingYieldsToLocalRoutesAndRequiresExistingAuthorization() {
        assertTrue(SmartReconnectPolicy.shouldWaitForWifi(true, true, true, false, false, true))
        assertFalse(SmartReconnectPolicy.shouldWaitForWifi(false, true, true, false, false, true))
        assertFalse(SmartReconnectPolicy.shouldWaitForWifi(true, false, true, false, false, true))
        assertFalse(SmartReconnectPolicy.shouldWaitForWifi(true, true, false, false, false, true))
        assertFalse(SmartReconnectPolicy.shouldWaitForWifi(true, true, true, true, false, true))
        assertFalse(SmartReconnectPolicy.shouldWaitForWifi(true, true, true, false, true, true))
        assertFalse(SmartReconnectPolicy.shouldWaitForWifi(true, true, true, false, false, false))
    }

    @Test fun cooldownAndInFlightGatePreventRepeatedResumeAttempts() {
        val gate = SmartReconnectPolicy.AttemptGate(60_000L)
        assertTrue(gate.tryBegin(0L))
        assertFalse(gate.tryBegin(60_001L))
        gate.finish()
        assertFalse(gate.tryBegin(59_999L))
        assertTrue(gate.tryBegin(60_000L))
        gate.finish()
        assertFalse(gate.tryBegin(119_999L))
        assertTrue(gate.tryBegin(120_000L))
    }
}
