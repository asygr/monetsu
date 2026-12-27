/*
 * Copyright 2026 NEORUAA and contributors.
 * Adapted from Glasmio v0.1.7, Apache License 2.0.
 * https://github.com/NEORUAA/Glasmio (43e47b599e5d5765185e427be29cb29784381142)
 * Modified for MonetSU's existing Android/Compose host.
 */
package com.monetcarlos.monetsu.manager.glass.glasmio

import android.graphics.RenderEffect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.effects.effect

internal fun BackdropEffectScope.glasmioPressEffect(
    feedback: GlasmioPressFeedback,
    dark: Boolean,
    tint: Color? = null,
) {
    val progress = feedback.glowProgress.coerceIn(0f, 1f)
    if (progress <= .0001f || size.minDimension <= 0f) return
    GlasmioRuntime.safe {
        val shader = obtainRuntimeShader("Glasmio.NativePressGlow.SDR", PressShader)
        val center = feedback.highlightPosition(size)
        val t = nativeFlexSizeProgress(size, density)
        val compact = size.maxDimension / density < 120f
        val radius = minOf(size.minDimension * .75f, 80f * density)
        val expansion = 1f + 3f * feedback.dissipationProgress.coerceIn(0f, 1f)
        shader.setFloatUniform("pressCenter", center.x.coerceIn(0f, size.width), center.y.coerceIn(0f, size.height))
        shader.setFloatUniform("pressRadius", radius * expansion, radius * expansion)
        shader.setFloatUniform("pressOpacity", progress * (1f - t),
            progress * if (compact) 1f else .3f - .1f * t)
        shader.setFloatUniform("pressDodgeGain", nativePressDodgeGain(dark, tint, false))
        shader.setFloatUniform("pressBounds", 0f, 0f, size.width, size.height)
        shader.setFloatUniform("pressRoundBounds", 0f)
        shader.setFloatUniform("pressWashRadii", size.minDimension / 2f, size.minDimension / 2f)
        shader.setFloatUniform("capturePadding", padding)
        effect(RenderEffect.createRuntimeShaderEffect(shader, "content"))
    }
}
internal const val NativeVibrantColorMatrixTransferFunctions = """
float4 nativeVibrantColorMatrixApply(float4 mask, float4 sampledBackdrop,
    float4 row0, float4 row1, float4 row2, float4 row3, float4 bias, float2 clampParameters) {
    float4 inputColor = float4(sampledBackdrop.rgb / max(sampledBackdrop.a, 0.000001), sampledBackdrop.a);
    float4 transformed = float4(dot(row0, inputColor), dot(row1, inputColor),
        dot(row2, inputColor), dot(row3, inputColor)) + bias;
    float matrixAlpha = clamp(transformed.a, 0.0, 1.0);
    float4 result = float4(transformed.rgb * matrixAlpha, matrixAlpha) * mask.a;
    if (clampParameters.x > 0.0) {
        float3 straight = result.rgb / max(result.a, 0.000001);
        if (clampParameters.y > 0.0) {
            float maximum = max(max(straight.r, straight.g), straight.b);
            if (maximum > clampParameters.x) straight *= clampParameters.x / maximum;
        } else {
            straight = clamp(straight, float3(-0.75), float3(clampParameters.x));
        }
        result.rgb = straight * result.a;
    }
    return result;
}
float4 nativeVibrantColorMatrixApplyOver(float4 mask, float4 sampledBackdrop, float4 destination,
    float4 row0, float4 row1, float4 row2, float4 row3, float4 bias, float2 clampParameters) {
    float4 source = nativeVibrantColorMatrixApply(mask, sampledBackdrop,
        row0, row1, row2, row3, bias, clampParameters);
    return source + destination * (1.0 - source.a);
}
"""

internal const val NativePressGlowApplyFunctions = """
half4 nativeApplyPressGlow(half4 target, float bigOpacity, float littleOpacity, float gain) {
    float4 result = float4(target);
    result = nativeVibrantColorMatrixApplyOver(float4(0.0, 0.0, 0.0, bigOpacity), result, result,
        float4(1.1575000286, -0.1430999935, -0.0143999998, 0.0),
        float4(-0.0425000004, 1.0569999218, -0.0144999996, 0.0),
        float4(-0.0425999984, -0.1429999918, 1.1855999231, 0.0),
        float4(0.0, 0.0, 0.0, 1.0), float4(.0499999970, .0499999970, .0499999970, 0.0), float2(0.0, 0.0));
    result = nativeVibrantColorMatrixApplyOver(float4(0.0, 0.0, 0.0, littleOpacity), result, result,
        float4(float3(1.3937, -0.3577, -0.0360) * gain, 0.0),
        float4(float3(-0.1063, 1.1424, -0.0361) * gain, 0.0),
        float4(float3(-0.1064, -0.3575, 1.4639) * gain, 0.0),
        float4(0.0, 0.0, 0.0, 1.0), float4(0.0), float2(0.0, 0.0));
    return half4(result);
}
"""

internal const val NativePressGlowTransfer =
    NativeVibrantColorMatrixTransferFunctions + NativePressGlowApplyFunctions

/** CALayer's circular white shadow is the source alpha of the little vibrant matrix layer. */
private const val NativePressMaskStart = """
uniform float2 pressCenter;
uniform float2 pressRadius;
uniform float2 pressOpacity;
uniform float pressDodgeGain;
uniform float4 pressBounds;
uniform float pressRoundBounds;
uniform float2 pressWashRadii;
float nativePressBigMask(float2 p) {
"""
private const val NativePressCapsuleMask = """
    if (min(pressWashRadii.x, pressWashRadii.y) > 0.0) {
        float2 extent = (pressBounds.zw - pressBounds.xy) * 0.5;
        float3 field = nativeGlassRoundedField(p - pressBounds.xy - extent, extent, pressWashRadii, 0.0);
        float aa = max(abs(field.y) + abs(field.z), 0.0001);
        return clamp(0.5 - field.x / aa, 0.0, 1.0);
    }
"""
private const val NativePressMaskEnd = """
    if (pressRoundBounds > 0.5) {
        float2 halfSize = max((pressBounds.zw - pressBounds.xy) * 0.5, float2(0.0001));
        float2 local = (p - pressBounds.xy - halfSize) / halfSize;
        return clamp(0.5 + (1.0 - length(local)) * min(halfSize.x, halfSize.y), 0.0, 1.0);
    }
    return step(pressBounds.x, p.x) * step(pressBounds.y, p.y)
        * step(p.x, pressBounds.z) * step(p.y, pressBounds.w);
}
float nativePressShadow(float2 p) {
    float normalizedDistance = length((p - pressCenter) / max(pressRadius, float2(0.0001)));
    float x = min(normalizedDistance, 5.0);
    float z = x * x;
    // Collect the original eight-point Gauss-Legendre quadrature's fixed degree-eight
    // Bessel expansion into powers of x squared, preserving its nodes and truncation.
    float integral = 3.32834397e-16;
    integral = integral * z + 9.64113704e-14;
    integral = integral * z + 2.17530282e-11;
    integral = integral * z + 3.68878572e-9;
    integral = integral * z + 4.48217776e-7;
    integral = integral * z + 0.0000364921361;
    integral = integral * z + 0.00179845968;
    integral = integral * z + 0.0451020040;
    integral = integral * z + 0.393469334;
    return clamp(exp(-0.5 * z) * integral, 0.0, 1.0);
}
"""
internal const val NativePressGlowMaskFunctions = NativePressMaskStart + NativePressCapsuleMask + NativePressMaskEnd + """
half4 nativePressGlow(half4 target, float2 p) {
    return nativeApplyPressGlow(target, pressOpacity.x * nativePressBigMask(p), pressOpacity.y * nativePressShadow(p), pressDodgeGain);
}
"""

internal const val NativePressGlowFunctions = NativeGlassSdfFunctions + NativePressGlowTransfer + NativePressGlowMaskFunctions


private const val PressShader = NativePressGlowFunctions + """
uniform shader content;
uniform float capturePadding;
half4 main(float2 p) {
    return nativePressGlow(content.eval(p), p - capturePadding);
}
"""
