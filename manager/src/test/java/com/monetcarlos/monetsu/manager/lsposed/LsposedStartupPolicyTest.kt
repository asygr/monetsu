package com.monetcarlos.monetsu.manager.lsposed

import org.junit.Assert.*
import org.junit.Test

class LsposedStartupPolicyTest {
    @Test fun defaultOffAndExplicitRequestRequired() {
        assertFalse(LsposedStartupPolicy.DEFAULT)
        val ready = LsposedStartupPolicy.Status.READY
        assertTrue(LsposedStartupPolicy.allowed(ready, true, true))
        assertFalse(LsposedStartupPolicy.allowed(ready, false, true))
        assertFalse(LsposedStartupPolicy.allowed(ready, true, false))
    }

    @Test fun eachMissingPrerequisiteFailsClosed() {
        val policy = LsposedStartupPolicy
        assertEquals(LsposedStartupPolicy.Status.READY, policy.status(true, true, true, true, true, true))
        for (index in 0..5) {
            val flags = BooleanArray(6) { it != index }
            val status = policy.status(flags[0], flags[1], flags[2], flags[3], flags[4], flags[5])
            assertNotEquals(LsposedStartupPolicy.Status.READY, status)
            assertFalse(policy.allowed(status, true, true))
        }
    }
}
