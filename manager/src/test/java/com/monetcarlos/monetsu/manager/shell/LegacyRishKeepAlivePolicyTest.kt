package com.monetcarlos.monetsu.manager.shell

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class LegacyRishKeepAlivePolicyTest {
    @Test
    fun neverEnabledByDefault() {
        assertFalse(LegacyRishKeepAlivePolicy.DEFAULT_ENABLED)
    }

    @Test
    fun onlyAllowedWhenAllConditionsAreTrue() {
        for (mask in 0..31) {
            assertEquals("mask=$mask", mask == 31,
                LegacyRishKeepAlivePolicy.allowed(
                    mask and 1 != 0,
                    mask and 2 != 0,
                    mask and 4 != 0,
                    mask and 8 != 0,
                    mask and 16 != 0))
        }
    }
}
