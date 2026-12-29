package com.monetcarlos.monetsu.manager.starter

import org.junit.Assert.*
import org.junit.Test

class WirelessRootPolicyTest {
    @Test fun requiresExplicitManualWirelessChoice() {
        assertFalse(WirelessRootPolicy.DEFAULT)
        assertTrue(WirelessRootPolicy.eligible(true, true, false, false, false))
        assertFalse(WirelessRootPolicy.eligible(false, true, false, false, false))
        assertFalse(WirelessRootPolicy.eligible(true, false, false, false, false))
        assertFalse(WirelessRootPolicy.eligible(true, true, true, false, false))
        assertFalse(WirelessRootPolicy.eligible(true, true, false, true, false))
        assertFalse(WirelessRootPolicy.eligible(true, true, false, false, true))
    }

    @Test fun safeFallbackOnlyWithProvenDenialOrPreStartFailure() {
        val denied = WirelessRootPolicy.Observation()
        denied.append("permission denied\nMONETSU_WIRELESS_SU_EXIT=1\n")
        assertEquals(WirelessRootPolicy.Decision.SAFE_FALLBACK, denied.decision(true, false))
        assertEquals(WirelessRootPolicy.Decision.ROOT_PENDING, denied.decision(false, false))
        assertEquals(WirelessRootPolicy.Decision.ROOT_PENDING, denied.decision(true, true))
        val preflight = WirelessRootPolicy.Observation()
        preflight.append("MONETSU_WIRELESS_ROOT_")
        preflight.append("ENTERED\nMONETSU_WIRELESS_ROOT_EXIT=10\nMONETSU_WIRELESS_SU_EXIT=10\n")
        assertEquals(WirelessRootPolicy.Decision.SAFE_FALLBACK, preflight.decision(true, false))
        val late = WirelessRootPolicy.Observation()
        late.append("MONETSU_WIRELESS_ROOT_ENTERED\nMONETSU_WIRELESS_ROOT_EXIT=4\nMONETSU_WIRELESS_SU_EXIT=4\n")
        assertEquals(WirelessRootPolicy.Decision.FAILED_AFTER_ENTRY, late.decision(true, false))
        val unknown = WirelessRootPolicy.Observation()
        unknown.append("MONETSU_WIRELESS_SU_EXIT=0\n")
        assertEquals(WirelessRootPolicy.Decision.ROOT_PENDING, unknown.decision(true, false))
    }

    @Test fun rootCommandUsesFixedIdentityGuardAndShellQuoting() {
        val cmd = WirelessRootPolicy.command("/data/app/test/libmonetsu.so --if-stopped")
        assertTrue(cmd.startsWith("su -c "))
        assertTrue(cmd.contains("/system/bin/id -u"))
        assertTrue(cmd.contains("MONETSU_WIRELESS_ROOT_ENTERED"))
        assertEquals("'a'\\''b'", WirelessRootPolicy.quote("a'b"))
    }
}
