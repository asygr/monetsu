package com.monetcarlos.monetsu.manager.starter

import org.junit.Assert.assertEquals
import org.junit.Test

class LegacyTcpDiscoveryPolicyTest {
    @Test fun includesUnsavedEnteredAndShellReportedPorts() {
        assertEquals(listOf(43869, 59001, 59002, 5555, 30475),
            LegacyTcpDiscoveryPolicy.candidates(null, 43869, emptyList(), listOf(59001, 59002), 5555, 59001, 30475))
    }
    @Test fun invalidAndDuplicatePortsAreDiscarded() {
        assertEquals(listOf(5555, 30475), LegacyTcpDiscoveryPolicy.candidates(null, 70000,
            listOf(-1, 5555), listOf(2, 5555), null, 0, 30475))
        assertEquals(listOf(40792), LegacyTcpDiscoveryPolicy.parseReportedPorts("-1\n40792\n5555"))
    }
    @Test fun recordedPortIsVerifiedWithoutReplacingItsOwnership() {
        assertEquals(listOf(5555), LegacyTcpDiscoveryPolicy.candidates(5555, 43869,
            listOf(30475), listOf(40000), 38475, null, 30475))
    }
}
