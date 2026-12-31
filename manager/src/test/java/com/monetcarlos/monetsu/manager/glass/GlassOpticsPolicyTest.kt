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
    @Test fun legacyDockAppliesToAllCompatibilityLayoutsAndVivoFamilyVersions() {
        for (sdk in 31..37) {
            assertTrue(iqoo.copy(sdk = sdk).useLegacyDock(false))
            assertTrue(original.copy(sdk = sdk).useLegacyDock(false))
            assertTrue(other.copy(sdk = sdk).useLegacyDock(true))
            assertFalse(other.copy(sdk = sdk).useLegacyDock(false))
        }
    }
    @Test fun nubiaAndRedmiNoteUseTheSameNormalPolicyAsOtherBrands() {
        val profiles = listOf(
            GlassDeviceProfile(37, "nubia", "nubia", "NX-test", "test"),
            GlassDeviceProfile(37, "ZTE", "ZTE", "nubia Z series", "test"),
            GlassDeviceProfile(37, "Xiaomi", "Redmi", "Redmi Note 10 Pro", "test"),
            GlassDeviceProfile(37, "Xiaomi", "Redmi", "REDMI Note 15 Pro", "test"),
            GlassDeviceProfile(37, "Xiaomi", "Redmi", "numeric-test", "test"),
            GlassDeviceProfile(37, "ZTE", "ZTE", "ZTE Axon", "test"),
            GlassDeviceProfile(37, "Xiaomi", "POCO", "chopin", "test"),
        )
        for (profile in profiles) for (sdk in 31..37) {
            val device = profile.copy(sdk = sdk)
            val generic = other.copy(sdk = sdk)
            assertFalse(device.stableVendorFamily)
            assertFalse(device.vendorCompositorRisk)
            assertFalse(device.useLegacyDock(false))
            assertTrue(device.useLegacyDock(true))
            assertFalse(device.stableOptics(false))
            assertFalse(device.automaticLayout(false))
            assertTrue(device.compatibilityLayout(true, false))
            assertFalse(device.compatibilityLayout(false, true))
            assertTrue(device.stableOptics(true) == generic.stableOptics(true))
            assertTrue(device.automaticLayout(true) == generic.automaticLayout(true))
        }
    }

    @Test fun kesuSourceOpticsAreRestrictedToNormalVivoFamily() {
        for (sdk in 31..37) {
            for (device in listOf(original, iqoo, iqoo.copy(manufacturer = "iQOO", brand = "unknown"))) {
                assertTrue(device.copy(sdk = sdk).useKesuNormal(false))
                assertFalse(device.copy(sdk = sdk).useKesuNormal(true))
            }
            for (device in listOf(other, other.copy(manufacturer = "nubia", brand = "nubia"),
                other.copy(manufacturer = "OPPO", brand = "OnePlus"))) {
                assertFalse(device.copy(sdk = sdk).useKesuNormal(false))
                assertFalse(device.copy(sdk = sdk).useKesuNormal(true))
            }
        }
    }

    @Test fun vivoSpecificBehaviorIsIndependentOfOtherVendorChanges() {
        for (sdk in 31..37) {
            val device = iqoo.copy(sdk = sdk)
            assertTrue(device.stableVendorFamily)
            assertTrue(device.useLegacyDock(false))
            assertTrue(device.vendorCompositorRisk == (sdk >= 33))
            assertTrue(device.stableOptics(false) == (sdk >= 33))
        }
    }

    @Test fun upstreamPreviewBypassesOnlyVivoVendorPathsAndOldProbeFailures() {
        for (device in listOf(original, iqoo)) for (sdk in 31..37) {
            val preview = device.copy(sdk = sdk, useUpstreamOnVivo = true)
            assertTrue(preview.upstreamVivoActive)
            assertFalse(preview.stableVendorFamily)
            assertFalse(preview.vendorCompositorRisk)
            assertFalse(preview.useLegacyDock(false))
            assertFalse(preview.useKesuNormal(false))
            assertFalse(preview.stableOptics(true))
            assertFalse(preview.automaticLayout(true))
            assertFalse(preview.compatibilityLayout(null, true))
            assertFalse(preview.shouldProbe(true))
            // Manual rescue is still available; it only affects preview preferences.
            assertTrue(preview.compatibilityLayout(true, false))
            assertTrue(preview.useLegacyDock(true))
        }
    }

    @Test fun upstreamPreviewDoesNotChangeOtherBrands() {
        val preview = other.copy(useUpstreamOnVivo = true)
        assertFalse(preview.upstreamVivoActive)
        for (failed in listOf(false, true)) {
            assertTrue(preview.stableOptics(failed) == other.stableOptics(failed))
            assertTrue(preview.automaticLayout(failed) == other.automaticLayout(failed))
        }
        assertTrue(preview.shouldProbe(true) == other.shouldProbe(true))
        assertTrue(preview.useLegacyDock(false) == other.useLegacyDock(false))
    }
}
