package com.monetcarlos.monetsu.manager.receiver

import org.junit.Assert.*
import org.junit.Test

class ForegroundBootRecoveryPolicyTest {
    @Test fun previousConnectionOrCurrentBootJobPermitsFallback() {
        assertTrue(ForegroundBootRecoveryPolicy.allowed(35, 34, -1, -1, true))
        assertTrue(ForegroundBootRecoveryPolicy.allowed(35, -1, 35, -1, true))
        assertFalse(ForegroundBootRecoveryPolicy.allowed(35, -1, -1, -1, true))
    }

    @Test fun noRetryAfterRealConnectionOrPreviousAttemptThisBoot() {
        assertFalse(ForegroundBootRecoveryPolicy.allowed(35, 35, 35, -1, true))
        assertFalse(ForegroundBootRecoveryPolicy.allowed(35, 34, 35, 35, true))
    }

    @Test fun manualStopAndUnknownBootPreventFallback() {
        assertFalse(ForegroundBootRecoveryPolicy.allowed(35, 34, 35, -1, false))
        assertFalse(ForegroundBootRecoveryPolicy.allowed(0, -1, 0, -1, true))
    }
}
