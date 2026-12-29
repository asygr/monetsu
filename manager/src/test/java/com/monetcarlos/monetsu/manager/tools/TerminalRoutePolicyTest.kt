package com.monetcarlos.monetsu.manager.tools

import org.junit.Assert.*
import org.junit.Test

class TerminalRoutePolicyTest {
    @Test fun rootRequiresActualRootBinder() {
        for (mode in TerminalMode.entries) {
            assertTrue(TerminalRoutePolicy.canRun(TerminalIdentity.ROOT, mode, 0, false))
            assertFalse(TerminalRoutePolicy.canRun(TerminalIdentity.ROOT, mode, 2000, true))
            assertFalse(TerminalRoutePolicy.canRun(TerminalIdentity.ROOT, mode, null, true))
        }
    }

    @Test fun adbShellDoesNotSilentlyUseRoot() {
        assertFalse(TerminalRoutePolicy.canRun(TerminalIdentity.ADB, TerminalMode.SHELL, 0, false))
        assertTrue(TerminalRoutePolicy.canRun(TerminalIdentity.ADB, TerminalMode.SHELL, 0, true))
        assertTrue(TerminalRoutePolicy.canRun(TerminalIdentity.ADB, TerminalMode.SHELL, 2000, false))
        assertEquals("id", LocalAdbCommand.parse("adb shell id")?.shellArgument)
        assertNull(LocalAdbCommand.parse("adb devices")?.shellArgument)
        assertNull(LocalAdbCommand.forShell("id\u0000"))
    }
}
