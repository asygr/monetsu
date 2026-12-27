/*
 * Copyright 2026 NEORUAA and contributors.
 * Adapted from Glasmio v0.1.7, Apache License 2.0.
 * https://github.com/NEORUAA/Glasmio (43e47b599e5d5765185e427be29cb29784381142)
 * Modified for MonetSU's existing Android/Compose host.
 */
package com.monetcarlos.monetsu.manager.glass.glasmio

import android.graphics.RenderEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.effects.effect

/** Glasmio lifted TabBar/Segment measurement happens before the AGSL contour is resolved. */
internal fun Modifier.glasmioLensGeometry(progress: () -> Float, segmented: Boolean = false): Modifier = layout { measurable, constraints ->
    val restingWidth = constraints.maxWidth
    val restingHeight = constraints.maxHeight
    val lift = progress().coerceIn(0f, 1f)
    val width = (restingWidth + (if (segmented) 24.dp else 16.dp).toPx() * lift).roundToInt().coerceAtLeast(1)
    val height = (restingHeight + 16.dp.toPx() * lift).roundToInt().coerceAtLeast(1)
    val placeable = measurable.measure(Constraints.fixed(width, height))
    layout(restingWidth, restingHeight) {
        placeable.place((restingWidth - width) / 2, (restingHeight - height) / 2)
    }
}

internal fun BackdropEffectScope.glasmioTabIndicator(lift: Float, dark: Boolean) {
    GlasmioRuntime.safe {
        if (size.minDimension <= 0f) return@safe
        val progress = lift.coerceIn(0f, 1f)
        val shader = obtainRuntimeShader("Glasmio.ControlLens.TabBarIndicator.SDR", ControlShader)
        shader.setFloatUniform("size", size.width, size.height)
        shader.setFloatUniform("cornerRadii", glassCornerRadii(shape, size, layoutDirection, this))
        shader.setFloatUniform("capturePadding", padding)
        shader.setFloatUniform("lensDensity", density)
        shader.setFloatUniform("lensLift", progress)
        val rows = if (dark) NativeTabIdleDarkRows else NativeTabIdleLightRows
        rows.forEachIndexed { row, values -> shader.setFloatUniform(NativeTabIdleRowNames[row], values) }
        effect(RenderEffect.createRuntimeShaderEffect(shader, "content"))
    }
}
private val NativeTabIdleRowNames = arrayOf("lensIdleRow0", "lensIdleRow1", "lensIdleRow2")
private val NativeTabIdleLightRows = arrayOf(
    floatArrayOf(1.1850999594f, -.0502000004f, -.0049999999f, -.1999999881f),
    floatArrayOf(-.0148999998f, 1.1498999596f, -.0050999997f, -.1999999881f),
    floatArrayOf(-.0148999998f, -.0499999970f, 1.1948999166f, -.1999999881f),
)
private val NativeTabIdleDarkRows = arrayOf(
    floatArrayOf(1.1297999620f, -.2360999882f, -.0236999989f, -.0700000003f),
    floatArrayOf(-.0700999945f, .9639999866f, -.0237999987f, -.0700000003f),
    floatArrayOf(-.0701999962f, -.2360000014f, 1.1761999130f, -.0700000003f),
)


private const val ControlShader = GlassSdfShader + NativeControlDisplacementFunctions + NativeGlassRefractionFunctions + """
uniform shader content;
uniform float capturePadding;
uniform float lensDensity;
uniform float lensLift;
uniform float4 lensIdleRow0;
uniform float4 lensIdleRow1;
uniform float4 lensIdleRow2;
float4 nativeControlForegroundSource(float2 p) {
    float3 f = glassField(p, 0.0);
    float4 portal = nativeControlDisplacementMap(float4(f, 1.0), 11.2 * lensDensity, 1.0, 0.0, 0.0, float2(1.0, 0.0));
    return float4(content.eval(p + capturePadding + portal.rg * (-17.5 * lensDensity * lensLift)));
}
""" + NativeControlForegroundFunctions + """
half4 main(float2 coordinate) {
    float2 p = coordinate - capturePadding;
    float3 f = glassField(p, 0.0);
    half4 original = content.eval(coordinate);
    float4 straight = float4(float3(original.rgb) / max(float(original.a), .00001), 1.0);
    float3 idle = clamp(float3(dot(lensIdleRow0, straight), dot(lensIdleRow1, straight), dot(lensIdleRow2, straight)), 0.0, 1.0);
    if (lensLift <= .0001) return half4(idle, 1.0);
    float4 map = nativeControlDisplacementMap(float4(f, 1.0), 36.0 * lensDensity, 1.0, 0.0, 0.0, float2(1.0, 0.0));
    float inner = nativeGlassDisplacement(f.x, 1.0 / max(.1 * size.y * lensLift, .001), -.15 * size.y * lensLift);
    float2 below = p + f.yz * inner + map.rg * 9.0 * lensDensity * lensLift;
    float4 natural = float4(content.eval(below + capturePadding));
    float4 foreground = nativeControlForeground(p, float4(f, 1.0), float4(1.0, 0.0, 0.0, 1.0),
        float3(0.0), float2(1.0, 0.0), float3(size.y / 19.0 * lensLift, -1.0, size.y / 1.8),
        float2(.9659258262890683, -.2588190451025207), float4(-size.y / 5.0, 0.0, 1.0, 0.0), 1.0);
    float4 lifted = foreground + natural * (1.0 - foreground.a);
    return half4(mix(float4(idle, 1.0), lifted, lensLift));
}
"""
