package com.monetcarlos.monetsu.manager.starter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CaesarRoutePolicyTest {
    @Test fun preparedHelperTakesPrecedenceOverRememberedTcp() {
        assertEquals(CaesarRoutePolicy.Route.HELPER, CaesarRoutePolicy.route(true, false, null))
        assertEquals(CaesarRoutePolicy.Route.HELPER, CaesarRoutePolicy.route(true, true, 5555))
    }

    @Test fun tcpCandidateRequiresPriorAuthorizationAndValidPort() {
        assertEquals(CaesarRoutePolicy.Route.TCP, CaesarRoutePolicy.route(false, true, 5555))
        assertNull(CaesarRoutePolicy.route(false, false, 5555))
        assertNull(CaesarRoutePolicy.route(false, true, null))
        assertNull(CaesarRoutePolicy.route(false, true, 1023))
        assertNull(CaesarRoutePolicy.route(false, true, 65536))
    }

    @Test fun queuedWifiStartupDoesNotBlockLocalAuthorizedRoute() {
        assertFalse(CaesarRoutePolicy.blockedByPendingBoot(true, true))
        assertTrue(CaesarRoutePolicy.blockedByPendingBoot(true, false))
        assertFalse(CaesarRoutePolicy.blockedByPendingBoot(false, false))
    }
}
