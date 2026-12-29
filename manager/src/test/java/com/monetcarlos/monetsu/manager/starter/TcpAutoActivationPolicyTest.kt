package com.monetcarlos.monetsu.manager.starter

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TcpAutoActivationPolicyTest {
    @Test
    fun requiresOptInAuthorizationAndExactLiveRoute() {
        assertFalse(TcpAutoActivationPolicy.permitted(false, true, 37000, true, 2000))
        assertFalse(TcpAutoActivationPolicy.permitted(true, false, 37000, true, 2000))
        assertFalse(TcpAutoActivationPolicy.permitted(true, true, -1, true, 2000))
        assertFalse(TcpAutoActivationPolicy.permitted(true, true, 65536, true, 2000))
        assertFalse(TcpAutoActivationPolicy.permitted(true, true, 37000, false, 2000))
        assertFalse(TcpAutoActivationPolicy.permitted(true, true, 37000, true, 10000))
        assertFalse(TcpAutoActivationPolicy.permitted(true, true, 37000, true, -1))
    }

    @Test
    fun supportsBothLiveServiceModesWithoutChangingTlsRequirement() {
        assertTrue(TcpAutoActivationPolicy.permitted(true, true, 37000, true, 2000))
        assertTrue(TcpAutoActivationPolicy.permitted(true, true, 37000, true, 0))
    }
}
