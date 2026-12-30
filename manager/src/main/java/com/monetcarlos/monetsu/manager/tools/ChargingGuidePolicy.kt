package com.monetcarlos.monetsu.manager.tools

import java.util.Locale

/** Brand selects a guide only; it never asserts hardware support or changes charging state. */
internal object ChargingGuidePolicy {
    enum class Vendor { VIVO, SAMSUNG, PIXEL, OTHER }

    fun vendor(manufacturer: String, brand: String): Vendor {
        val names = setOf(manufacturer.trim().lowercase(Locale.ROOT), brand.trim().lowercase(Locale.ROOT))
        return when {
            "vivo" in names || "iqoo" in names -> Vendor.VIVO
            "samsung" in names -> Vendor.SAMSUNG
            "google" in names -> Vendor.PIXEL
            else -> Vendor.OTHER
        }
    }
}
