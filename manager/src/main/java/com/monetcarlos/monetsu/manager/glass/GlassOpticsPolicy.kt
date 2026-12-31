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
    val useUpstreamOnVivo: Boolean = false,
) {
    val vivoFamily: Boolean
        get() = isVivoFamily(manufacturer) || isVivoFamily(brand)

    // Use the upstream renderer without letting an old probe failure or
    // vendor override silently select a different normal-mode renderer.
    val upstreamVivoActive: Boolean get() = useUpstreamOnVivo && vivoFamily

    // Only vivo/iQOO keep the dedicated normal-mode optical path.
    // Other brands use the same renderer, probe and compatibility controls.
    val stableVendorFamily: Boolean
        get() = vivoFamily && !upstreamVivoActive

    val vendorCompositorRisk: Boolean
        get() = sdk >= 33 && stableVendorFamily

    fun useLegacyDock(compatibilityLayout: Boolean): Boolean = compatibilityLayout || stableVendorFamily

    // The Kesu source optics are a normal-layout-only choice for the vivo family.
    fun useKesuNormal(compatibilityLayout: Boolean): Boolean =
        sdk >= 31 && stableVendorFamily && !compatibilityLayout

    // Preserve the already validated default layout on the original device.
    val originalAffectedDisplay: Boolean
        get() = !upstreamVivoActive && sdk == 37 && manufacturer.equals("vivo", true) &&
            model.equals("V2509A", true) && soc.equals("MT6993", true)

    fun stableOptics(lastProbeFailed: Boolean): Boolean =
        !upstreamVivoActive && (vendorCompositorRisk || originalAffectedDisplay || (sdk >= 33 && lastProbeFailed))

    fun automaticLayout(lastProbeFailed: Boolean): Boolean =
        !upstreamVivoActive && (originalAffectedDisplay || (sdk >= 33 && lastProbeFailed))

    fun compatibilityLayout(manualOverride: Boolean?, lastProbeFailed: Boolean): Boolean =
        manualOverride ?: automaticLayout(lastProbeFailed)

    fun shouldProbe(automatic: Boolean): Boolean = !upstreamVivoActive && automatic && sdk >= 33

    fun acceptProbe(previous: Boolean, failed: Boolean?, automatic: Boolean, pending: Boolean): Boolean =
        if (shouldProbe(automatic) && pending) failed ?: previous else previous
}

private fun isVivoFamily(value: String): Boolean =
    value.trim().equals("vivo", true) || value.trim().equals("iQOO", true)
