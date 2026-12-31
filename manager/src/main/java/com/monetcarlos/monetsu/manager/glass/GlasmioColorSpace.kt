package com.monetcarlos.monetsu.manager.glass

import android.graphics.RuntimeShader
import android.graphics.RuntimeXfermode
import androidx.annotation.RequiresApi

// On the X300, AGSL reads SDR white as 1 / display headroom. Two
// uncorrected round trips returned 209 and 170 from an opaque 255 swatch.
// Normalize the *sample* before Glasmio mixes in its authored SDR colours.
// Boosting the output also boosts literal white (e.g. the resting thumb) to
// peak HDR, leaving no headroom for the user-controlled gain maps.
private const val inputFunction = """
float3 monetGlassToLinear(float3 workingRgb) {
    float3 linearRgb = toLinearSrgb(workingRgb);
    float3 white = toLinearSrgb(fromLinearSrgb(float3(1.0)));
    if (white.g > 0.125 && white.g < 0.99) {
        linearRgb /= max(white, float3(0.125));
    }
    return linearRgb;
}
"""

private const val inputCall = "toLinearSrgb("

internal fun glasmioColorSource(source: String, correctWhite: Boolean): String {
    if (!correctWhite || inputCall !in source) return source
    return inputFunction + source.replace(inputCall, "monetGlassToLinear(")
}

// RuntimeShader and RuntimeXfermode must agree. The lens and effect pools
// key by complete source, so select the program before either pool looks it up.
// Avoid copying long optical programs on every animation frame.
private class Programs : LinkedHashMap<String, String>(48, .75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?) = size > 48
}

private val programs = ThreadLocal.withInitial { Programs() }

internal fun glasmioProgram(source: String): String {
    if (!upstreamVivoNormal) return source
    return programs.get()!!.getOrPut(source) { glasmioColorSource(source, correctWhite = true) }
}

@RequiresApi(33)
internal fun glasmioShader(source: String) = RuntimeShader(glasmioProgram(source))

@RequiresApi(36)
internal fun glasmioBlender(source: String) = RuntimeXfermode(glasmioProgram(source))
