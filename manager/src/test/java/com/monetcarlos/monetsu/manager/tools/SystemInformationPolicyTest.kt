package com.monetcarlos.monetsu.manager.tools

import com.monetcarlos.monetsu.manager.tools.SystemInformationPolicy.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SystemInformationPolicyTest {
    @Test fun selinuxReflectsOnlyRecognizedEnforceValues() {
        assertEquals(State.ENFORCING, SystemInformationPolicy.selinux("1\n"))
        assertEquals(State.PERMISSIVE, SystemInformationPolicy.selinux("0\n"))
        for (invalid in listOf(null, "", "2", "01", "0\n1", "Permission denied")) {
            assertEquals(State.UNKNOWN, SystemInformationPolicy.selinux(invalid))
        }
    }

    @Test fun seccompReflectsExactAppProcessMode() {
        for ((mode, expected) in listOf("0" to State.DISABLED, "1" to State.STRICT, "2" to State.FILTER)) {
            assertEquals(expected, SystemInformationPolicy.seccomp("Name:\tmonetsu\nSeccomp:\t$mode\nSeccomp_filters:\t1\n"))
        }
        assertEquals(State.FILTER, SystemInformationPolicy.seccomp("Seccomp: 2\r\n"))
    }

    @Test fun unknownOrConflictingSeccompIsNotInterpretedAsDisabled() {
        for (invalid in listOf(null, "", "Seccomp_filters:\t1", "Seccomp:\t3", "Seccomp:\t0 1",
            "Seccomp:\t1\nSeccomp:\t2", "Seccomp:\t2\nSeccomp:\t2", "Seccomp:")) {
            assertEquals(State.UNKNOWN, SystemInformationPolicy.seccomp(invalid))
        }
    }

    @Test fun visibleFirmwareValuesAreBoundedAndDoNotInjectRows() {
        assertEquals("a:b/c/d", SystemInformationPolicy.visibleValue(" a:b/c/d\n "))
        assertEquals("modelname", SystemInformationPolicy.visibleValue("model\u0000\u202ename"))
        assertEquals(1024, SystemInformationPolicy.visibleValue("x".repeat(2048))?.length)
        assertNull(SystemInformationPolicy.visibleValue("UNKNOWN"))
        assertNull(SystemInformationPolicy.visibleValue(" \n "))
        assertNull(SystemInformationPolicy.visibleValue(null))
    }
}
