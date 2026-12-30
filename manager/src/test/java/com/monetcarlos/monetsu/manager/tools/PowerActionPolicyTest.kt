package com.monetcarlos.monetsu.manager.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PowerActionPolicyTest {
    @Test fun commandsAreFixedAndScreenSleepCannotToggleTheDisplayOn() {
        assertEquals(listOf(
            "/system/bin/svc power reboot",
            "/system/bin/svc power reboot recovery",
            "/system/bin/svc power reboot bootloader",
            "/system/bin/svc power shutdown",
            "/system/bin/input keyevent KEYCODE_SLEEP",
        ), PowerAction.entries.map { it.command })
    }

    private fun permitted(
        action: PowerAction = PowerAction.REBOOT,
        uid: Int? = 2000,
        sameBinder: Boolean = true,
        primaryUser: Boolean = true,
        unlocked: Boolean = true,
        foreground: Boolean = true,
        confirmed: Boolean = true,
        granted: Set<String> = action.permissions,
    ) = PowerActionPolicy.permitted(action, uid, sameBinder, primaryUser, unlocked, foreground,
        confirmed, granted)

    @Test fun permitsOnlyConfirmedLiveShellOrRootWithRealPermission() {
        PowerAction.entries.forEach { action ->
            assertTrue(permitted(action))
            assertTrue(permitted(action, uid = 0))
            assertFalse(permitted(action, uid = null))
            assertFalse(permitted(action, uid = 1000))
            assertFalse(permitted(action, uid = 10000))
            assertFalse(permitted(action, sameBinder = false))
            assertFalse(permitted(action, primaryUser = false))
            assertFalse(permitted(action, unlocked = false))
            assertFalse(permitted(action, foreground = false))
            assertFalse(permitted(action, confirmed = false))
            assertFalse(permitted(action, granted = emptySet()))
        }
    }

    @Test fun recoveryNeedsRecoveryAsWellAsRebootAndSleepNeedsInjectEvents() {
        val reboot = setOf("android.permission.REBOOT")
        val recovery = setOf("android.permission.RECOVERY")
        val inject = setOf("android.permission.INJECT_EVENTS")
        assertFalse(permitted(PowerAction.RECOVERY, granted = reboot))
        assertFalse(permitted(PowerAction.RECOVERY, granted = recovery))
        assertTrue(permitted(PowerAction.RECOVERY, granted = reboot + recovery))
        assertFalse(permitted(PowerAction.SLEEP, granted = reboot + recovery))
        assertTrue(permitted(PowerAction.SLEEP, granted = inject))
        assertFalse(permitted(PowerAction.SHUTDOWN, granted = inject))
        assertTrue(permitted(PowerAction.SHUTDOWN, granted = reboot))
    }

    @Test fun nonzeroIncompleteAndPrintedDiagnosticsNeverClaimSuccess() {
        assertEquals(PowerActionPolicy.Outcome.REQUEST_SENT, PowerActionPolicy.outcome(true, 0, false, ""))
        assertEquals(PowerActionPolicy.Outcome.FAILED, PowerActionPolicy.outcome(true, 1, false, "Denied"))
        assertEquals(PowerActionPolicy.Outcome.UNKNOWN, PowerActionPolicy.outcome(false, null, false, ""))
        assertEquals(PowerActionPolicy.Outcome.UNKNOWN, PowerActionPolicy.outcome(true, 0, true, ""))
        assertEquals(PowerActionPolicy.Outcome.UNKNOWN,
            PowerActionPolicy.outcome(true, 0, false, "Failed to reboot"))
    }
}
