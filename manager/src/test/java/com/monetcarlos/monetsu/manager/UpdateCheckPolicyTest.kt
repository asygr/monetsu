package com.monetcarlos.monetsu.manager

import org.junit.Assert.*
import org.junit.Test

class UpdateCheckPolicyTest {
    @Test fun masterSwitchAlwaysBlocksChecks() {
        listOf(false, true).forEach { automatic ->
            listOf(false, true).forEach { manual ->
                assertFalse(UpdateCheckPolicy.allowed(true, automatic, false, manual))
            }
        }
    }

    @Test fun respectsAutomaticPreferenceAndInFlightCheck() {
        assertTrue(UpdateCheckPolicy.allowed(false, false, false, true))
        assertFalse(UpdateCheckPolicy.allowed(false, false, false, false))
        assertTrue(UpdateCheckPolicy.allowed(false, true, false, false))
        assertFalse(UpdateCheckPolicy.allowed(false, true, true, true))
    }
}
