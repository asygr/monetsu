/*
 * Copyright 2026 NEORUAA and contributors.
 * Adapted from Glasmio v0.1.7, Apache License 2.0.
 * https://github.com/NEORUAA/Glasmio (43e47b599e5d5765185e427be29cb29784381142)
 * Modified for MonetSU's existing Android/Compose host.
 */
package com.monetcarlos.monetsu.manager.glass.glasmio

import android.graphics.RenderEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.effects.effect
import kotlin.math.*
internal fun navigationTintMatrix(tint: Color, isDark: Boolean = false): FloatArray {
    val rgb = tint.convert(ColorSpaces.Srgb)
    val color = floatArrayOf(rgb.red, rgb.green, rgb.blue)
    val highest = max(color[0], max(color[1], color[2]))
    val lowest = min(color[0], min(color[1], color[2]))
    val chroma = highest - lowest
    val lightness = (highest + lowest) * .5f
    val saturation = if (chroma == 0f) 0f else chroma / (1f - abs(2f * lightness - 1f))
    val hue = if (chroma == 0f) 0f else when (highest) {
        color[0] -> ((color[1] - color[2]) / chroma + 6f) % 6f
        color[1] -> (color[2] - color[0]) / chroma + 2f
        else -> (color[0] - color[1]) / chroma + 4f
    }
    val mappedLightness = (if (isDark) 1.1f else .6f) * lightness
    val mappedChroma = (1f - abs(2f * mappedLightness - 1f)) * ((if (isDark) .95f else 1.2f) * saturation)
    val secondary = mappedChroma * (1f - abs(hue % 2f - 1f))
    val base = mappedLightness - mappedChroma * .5f
    val endpoint = when {
        hue < 1f -> floatArrayOf(mappedChroma, secondary, 0f)
        hue < 2f -> floatArrayOf(secondary, mappedChroma, 0f)
        hue < 3f -> floatArrayOf(0f, mappedChroma, secondary)
        hue < 4f -> floatArrayOf(0f, secondary, mappedChroma)
        hue < 5f -> floatArrayOf(secondary, 0f, mappedChroma)
        else -> floatArrayOf(mappedChroma, 0f, secondary)
    }.map { (it + base).coerceIn(0f, 1f) }
    val result = FloatArray(12)
    repeat(3) { row ->
        val scale = if (isDark) (endpoint[row] - color[row]) / .6f
            else (color[row] - endpoint[row]) / .85f
        result[row * 4] = scale * .2126f
        result[row * 4 + 1] = scale * .7152f
        result[row * 4 + 2] = scale * .0722f
        result[row * 4 + 3] = (if (isDark) color[row] else endpoint[row]) - .15f * scale
    }
    return result
}


internal fun BackdropEffectScope.glasmioProminentTint(tint: Color, dark: Boolean) {
    GlasmioRuntime.safe {
        val shader = obtainRuntimeShader("Glasmio.NativeProminentTint", TintShader)
        val matrix = navigationTintMatrix(tint, dark)
        shader.setFloatUniform("tintRow0", matrix.copyOfRange(0, 4))
        shader.setFloatUniform("tintRow1", matrix.copyOfRange(4, 8))
        shader.setFloatUniform("tintRow2", matrix.copyOfRange(8, 12))
        effect(RenderEffect.createRuntimeShaderEffect(shader, "content"))
    }
}
private const val TintShader = """
uniform shader content;
uniform float4 tintRow0;
uniform float4 tintRow1;
uniform float4 tintRow2;
half4 main(float2 p) {
    half4 sample = content.eval(p);
    float4 backdrop = float4(float3(sample.rgb) / max(float(sample.a), .00001), 1.0);
    return half4(float3(dot(tintRow0, backdrop), dot(tintRow1, backdrop), dot(tintRow2, backdrop)), 1.0);
}
"""
