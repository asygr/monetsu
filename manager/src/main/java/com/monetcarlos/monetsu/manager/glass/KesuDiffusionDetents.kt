package com.monetcarlos.monetsu.manager.glass

import kotlin.math.abs

/** Three tactile stops in the vivo/iQOO reference slider. Other sliders keep
 * the host's existing haptic implementation. */
internal object KesuDiffusionDetents {
    private val stops = listOf(0f, .5f, 1f)
    private const val SnapDistance = .02f
    fun snap(value: Float): Float {
        val normalized = value.coerceIn(0f, 1f)
        return stops.firstOrNull { abs(it - normalized) <= SnapDistance } ?: normalized
    }
    fun stop(value: Float): Float? = stops.firstOrNull { it == snap(value) }
}
