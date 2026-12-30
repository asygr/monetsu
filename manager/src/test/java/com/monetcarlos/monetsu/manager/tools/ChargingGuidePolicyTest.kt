package com.monetcarlos.monetsu.manager.tools

import org.junit.Assert.assertEquals
import org.junit.Test

class ChargingGuidePolicyTest {
    @Test fun onlyExactBrandIdentifiersSelectOfficialGuides() {
        assertEquals(ChargingGuidePolicy.Vendor.VIVO, ChargingGuidePolicy.vendor("vivo", "iQOO"))
        assertEquals(ChargingGuidePolicy.Vendor.SAMSUNG, ChargingGuidePolicy.vendor(" SAMSUNG ", "samsung"))
        assertEquals(ChargingGuidePolicy.Vendor.PIXEL, ChargingGuidePolicy.vendor("Google", "google"))
        assertEquals(ChargingGuidePolicy.Vendor.OTHER, ChargingGuidePolicy.vendor("Xiaomi", "Redmi"))
        assertEquals(ChargingGuidePolicy.Vendor.OTHER, ChargingGuidePolicy.vendor("unknown", "not-vivo"))
    }
}
