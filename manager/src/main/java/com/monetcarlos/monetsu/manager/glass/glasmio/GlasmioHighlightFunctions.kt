/*
 * Copyright 2026 NEORUAA and contributors.
 * Adapted from Glasmio v0.1.7 (43e47b599e5d5765185e427be29cb29784381142).
 * https://github.com/NEORUAA/Glasmio — Apache License 2.0.
 * Modified for MonetSU: package and compatibility adapter only unless noted.
 */
package com.monetcarlos.monetsu.manager.glass.glasmio

internal const val NativeCasdfHighlightMaskFunctions = """
float nativeCasdfHighlightCoverage(float signedDistance, float2 gradient,
    float height, float angle, float curvature, float normalStrength) {
    float depth = -signedDistance;
    if (depth < -5.0 || normalStrength <= 0.0) return 0.0;
    float2 normal = normalize(gradient);
    float aa = max(abs(normal.x) + abs(normal.y), 0.0001);
    float alignment = dot(normal, float2(sin(angle), -cos(angle))) * normalStrength;
    float direct = nativeHighlightStrip(depth, height, curvature, aa);
    float diffuse = nativeHighlightStrip(depth, height * 8.0, 1.0, aa);
    float spread = cos(1.3962634015954636);
    float diffuseSpread = cos(1.3962634015954636 * 0.65);
    float key = direct * nativeHighlightAngular(alignment, spread);
    float fill = direct * nativeHighlightAngular(-alignment, spread);
    float diffuseKey = diffuse * nativeHighlightAngular(alignment, diffuseSpread);
    float diffuseFill = diffuse * nativeHighlightAngular(-alignment, diffuseSpread);
    return key + fill + nativeHighlightBias(diffuseKey, 11.333333333333334)
        + nativeHighlightBias(diffuseFill, 11.333333333333334);
}
float nativeCasdfHighlightCoverage(float signedDistance, float2 gradient,
    float height, float angle, float curvature) {
    return nativeCasdfHighlightCoverage(signedDistance, gradient, height, angle, curvature, 1.0);
}
"""

internal const val NativeCasdfHighlightFunctions = NativeGlassEdgeFunctions + NativeCasdfHighlightMaskFunctions + """
layout(color) uniform half4 color;
uniform float angle;
uniform float curvature;
uniform float height;
uniform float colorGain;
half4 nativeCasdfHighlightMask(float signedDistance, float2 gradient, float normalStrength) {
    return color * half(nativeCasdfHighlightCoverage(signedDistance, gradient, height, angle, curvature, normalStrength));
}
// Explicit custom highlight colors retain their existing gain; native white masks use vibrancy.
half4 nativeCasdfHighlight(float signedDistance, float2 gradient, float normalStrength) {
    half4 result = nativeCasdfHighlightMask(signedDistance, gradient, normalStrength);
    return half4(result.rgb * half(colorGain), result.a);
}
"""

