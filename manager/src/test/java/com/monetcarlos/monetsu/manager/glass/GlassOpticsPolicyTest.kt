package com.monetcarlos.monetsu.manager.glass

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassOpticsPolicyTest {
    private val original = GlassDeviceProfile(37, "vivo", "vivo", "V2509A", "MT6993")
    private val iqoo = GlassDeviceProfile(37, "vivo", "iQOO", "different", "different")
    private val other = GlassDeviceProfile(37, "Xiaomi", "Redmi", "test", "MT6993")

    @Test fun originalKnownDeviceKeepsItsDefaultAndSafeOptics() {
        assertTrue(original.automaticLayout(false))
        assertTrue(original.stableOptics(false))
    }

    @Test fun otherVivoAndIqooDevicesKeepNormalLayoutAndSelectStableOptics() {
        assertFalse(iqoo.automaticLayout(false))
        assertTrue(iqoo.stableOptics(false))
        assertTrue(iqoo.copy(manufacturer = "iQOO", brand = "unknown", sdk = 33).stableOptics(false))
        assertTrue(iqoo.copy(manufacturer = "unknown", brand = "VIVO").stableOptics(false))
    }

    @Test fun unrelatedBrandsDoNotSwitchWithoutAFailedProbe() {
        assertFalse(other.stableOptics(false))
        assertFalse(other.automaticLayout(false))
        assertTrue(other.stableOptics(true))
        assertTrue(other.automaticLayout(true))
    }

    @Test fun manualLayoutDoesNotDisableSafetyAndLateProbeCannotOverrideIt() {
        assertFalse(original.compatibilityLayout(false, true))
        assertTrue(original.stableOptics(true))
        assertFalse(iqoo.compatibilityLayout(false, false))
        assertTrue(iqoo.stableOptics(false))
        assertTrue(iqoo.acceptProbe(true, false, automatic = false, pending = true))
        assertFalse(iqoo.acceptProbe(false, true, automatic = true, pending = false))
        assertTrue(iqoo.compatibilityLayout(true, false))
    }

    @Test fun unavailableReadbackRetainsPreviousResultAndVendorSafety() {
        assertTrue(iqoo.acceptProbe(true, null, automatic = true, pending = true))
        val good = iqoo.acceptProbe(true, false, automatic = true, pending = true)
        assertFalse(good)
        assertTrue(iqoo.stableOptics(good))
        assertFalse(iqoo.compatibilityLayout(null, good))
        assertTrue(original.compatibilityLayout(null, good))
    }

    @Test fun olderAndroidDoesNotProbeOrUseTheApi33OpticalPolicy() {
        val api31 = iqoo.copy(sdk = 31)
        assertFalse(api31.shouldProbe(true))
        assertFalse(api31.vendorCompositorRisk)
        assertFalse(api31.automaticLayout(true))
        assertFalse(api31.stableOptics(true))
        assertFalse(api31.acceptProbe(false, true, automatic = true, pending = true))
    }
}
