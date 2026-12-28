package com.monetcarlos.monetsu.manager.diagnostics

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StartupCrashPolicyTest {
    @Test fun actualStartupCrashRequiresMatchingPriorProcessAndTime() {
        assertTrue(StartupCrashPolicy.confirmedStartupCrash(1_000, 41, 42, 2_000, 41, true))
        assertFalse(StartupCrashPolicy.confirmedStartupCrash(1_000, 41, 41, 2_000, 41, true))
        assertFalse(StartupCrashPolicy.confirmedStartupCrash(1_000, 41, 42, 2_000, 40, true))
        assertFalse(StartupCrashPolicy.confirmedStartupCrash(1_000, 41, 42, 999, 41, true))
    }

    @Test fun normalStopOrMissingEvidenceMustNotChangeMode() {
        assertFalse(StartupCrashPolicy.confirmedStartupCrash(1_000, 41, 42, 2_000, 41, false))
        assertFalse(StartupCrashPolicy.confirmedStartupCrash(1_000, 41, 42, null, 41, true))
        assertFalse(StartupCrashPolicy.confirmedStartupCrash(0, 0, 42, 2_000, 41, true))
    }

    @Test fun lateCrashOutsideStartupWindowDoesNotChangeMode() {
        val late = 1_000L + StartupCrashPolicy.WINDOW_MS + 1
        assertFalse(StartupCrashPolicy.confirmedStartupCrash(1_000, 41, 42, late, 41, true))
    }
}
