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
) {
    val vivoFamily: Boolean
        get() = isVivoFamily(manufacturer) || isVivoFamily(brand)

    // Only vivo/iQOO keep the dedicated normal-mode optical path.
    // Other brands use the same renderer, probe and compatibility controls.
    val stableVendorFamily: Boolean
        get() = vivoFamily

    val vendorCompositorRisk: Boolean
        get() = sdk >= 33 && stableVendorFamily

    fun useLegacyDock(compatibilityLayout: Boolean): Boolean = compatibilityLayout || stableVendorFamily

    // The Kesu source optics are a normal-layout-only choice for the vivo family.
    fun useKesuNormal(compatibilityLayout: Boolean): Boolean =
        sdk >= 31 && vivoFamily && !compatibilityLayout

    // The binary renderer uses Android 13 platform shader APIs. The ordinary
    // source-based layout stays available independently of this route.
    fun useLumaRenderer(compatibilityLayout: Boolean): Boolean =
        sdk >= 33 && vivoFamily && !compatibilityLayout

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
