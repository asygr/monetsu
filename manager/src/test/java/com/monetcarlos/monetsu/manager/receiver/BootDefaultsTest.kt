package com.monetcarlos.monetsu.manager.receiver

import org.junit.Assert.*
import org.junit.Test

class BootDefaultsTest {
    @Test fun unsetModeIsWirelessAndExplicitChoicesArePreserved() {
        assertEquals(BootMode.WIRELESS, BootMode.resolve(null, false, false, false))
        for (mode in BootMode.entries) {
            assertEquals(mode, BootMode.resolve(mode.name, false, false, false))
        }
        assertEquals(BootMode.OFF, BootMode.resolve("unknown", false, false, false))
        assertEquals(BootMode.OFF, BootMode.resolve(null, false, true, false))
        assertEquals(BootMode.OFF, BootMode.resolve(null, false, false, true))
        assertEquals(BootMode.BROADCAST, BootMode.resolve(null, true, false, false))
    }

    @Test fun implicitDefaultRequiresPreviouslyUsedWirelessService() {
        assertFalse(BootMode.canRun(BootMode.WIRELESS, false, false))
        assertTrue(BootMode.canRun(BootMode.WIRELESS, false, true))
        assertTrue(BootMode.canRun(BootMode.WIRELESS, true, false))
        assertFalse(BootMode.canRun(BootMode.OFF, true, true))
    }

    @Test fun implicitBootDefaultRespectsExplicitRestoreOff() {
        assertFalse(BootMode.mayRestoreWireless(false, false))
        assertTrue(BootMode.mayRestoreWireless(false, true))
        assertTrue(BootMode.mayRestoreWireless(true, false))
    }
}
