package com.monetcarlos.monetsu.manager.glass

/**
 * Device/compositor decisions are independent of the user's layout selection.
 * A readback can miss a physical display-compositor failure, especially on
 * OriginOS. Prefer a stable optical pass without forcing the classic layout.
 *
 * No Android or Compose dependency: keep these decisions JVM-testable.
 */
internal data class GlassDeviceProfile(
    val sdk: Int,
    val manufacturer: String,
    val brand: String,
    val model: String,
    val soc: String,
    val marketName: String = "",
    val device: String = "",
) {
    val vivoFamily: Boolean
        get() = isVivoFamily(manufacturer) || isVivoFamily(brand)

    val nubiaFamily: Boolean
        get() = isNubiaFamily(manufacturer) || isNubiaFamily(brand) ||
            ((manufacturer.equals("ZTE", true) || brand.equals("ZTE", true)) &&
                (model.contains("nubia", true) || marketName.contains("nubia", true) ||
                    model.contains("努比亚") || marketName.contains("努比亚")))

    val redmiNoteFamily: Boolean
        get() {
            // Numeric model IDs on some China ROMs do not carry the retail name.
            // Do not classify other Xiaomi/Redmi families or POCO by their SoC.
            if (brand.equals("POCO", true)) return false
            if (!isXiaomiFamily(manufacturer) && !isXiaomiFamily(brand)) return false
            if (redmiNoteName.containsMatchIn(model) || redmiNoteName.containsMatchIn(marketName)) return true
            if (brand.equals("Redmi", true) &&
                (noteOnlyName.containsMatchIn(model) || noteOnlyName.containsMatchIn(marketName))) return true
            // Redmi Note 10 Pro regional variants; do not include POCO's shared chopin device.
            if (device.equals("sweet", true) || device.equals("sweetin", true)) return true
            if (brand.equals("Redmi", true) && device.equals("chopin", true)) return true
            return false
        }

    val stableVendorFamily: Boolean
        get() = vivoFamily || nubiaFamily || redmiNoteFamily

    val vendorCompositorRisk: Boolean
        get() = sdk >= 33 && stableVendorFamily

    fun useLegacyDock(compatibilityLayout: Boolean): Boolean = compatibilityLayout || stableVendorFamily

    // Preserve the already validated default layout on the original device.
    val originalAffectedDisplay: Boolean
        get() = sdk == 37 && manufacturer.equals("vivo", true) &&
            model.equals("V2509A", true) && soc.equals("MT6993", true)

    fun stableOptics(lastProbeFailed: Boolean): Boolean =
        vendorCompositorRisk || originalAffectedDisplay || (sdk >= 33 && lastProbeFailed)

    fun automaticLayout(lastProbeFailed: Boolean): Boolean =
        originalAffectedDisplay || (sdk >= 33 && lastProbeFailed)

    fun compatibilityLayout(manualOverride: Boolean?, lastProbeFailed: Boolean): Boolean =
        manualOverride ?: automaticLayout(lastProbeFailed)

    fun shouldProbe(automatic: Boolean): Boolean = automatic && sdk >= 33

    fun acceptProbe(previous: Boolean, failed: Boolean?, automatic: Boolean, pending: Boolean): Boolean =
        if (shouldProbe(automatic) && pending) failed ?: previous else previous
}

private fun isVivoFamily(value: String): Boolean =
    value.trim().equals("vivo", true) || value.trim().equals("iQOO", true)

private fun isNubiaFamily(value: String): Boolean =
    value.trim().equals("nubia", true) || value.trim() == "努比亚"

private fun isXiaomiFamily(value: String): Boolean =
    value.trim().equals("xiaomi", true) || value.trim().equals("redmi", true) ||
        value.trim() == "小米" || value.trim() == "红米"

private val redmiNoteName = Regex("(?:redmi|红米)\\s*note(?:\\s|\\d|$)", RegexOption.IGNORE_CASE)
private val noteOnlyName = Regex("(?:^|[; ]+)note\\s*\\d", RegexOption.IGNORE_CASE)
