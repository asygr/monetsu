// Adapted from Xavier-nai/MonetSU (KeSu), Apache-2.0.
// https://github.com/Xavier-nai/MonetSU/tree/409f9a4bb60db604bdada695c667e02de912d122
// Modified for MonetSU's Glasmio backdrop, compositing and gesture pipeline.
package com.monetcarlos.monetsu.manager.glass.xavier

import android.graphics.RenderEffect
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.util.lerp
import io.github.neoruaa.glasmio.glass.render.BackdropEffectScope
import io.github.neoruaa.glasmio.glass.render.asAndroidRuntimeShader
import io.github.neoruaa.glasmio.glass.render.effects.effect
import kotlin.math.ceil

internal enum class DockWarp(val heightDp: Float, private val amount: Float) {
    Artwork(11.2f, -17.5f),
    Backdrop(36f, 9f);

    // This port uses 0.5 as neutral, with extrema at ±amount / 2.
    fun shiftPx(density: Float, lift: Float) =
        .5f * amount * density * lift.coerceIn(0f, 1f)
}

internal enum class ControlMaterial(
    val depthRatio: Float,
    val amountRatio: Float,
    val aberrationRatio: Float
) {
    Segment(.10f, -.15f, 1f / 19f),
    Switch(.18f, -.30f, 0f),
    Slider(.18f, -.30f, 0f);

    // Spec.Refraction ranges are in points, independent of display density.
    fun innerDepthPx(height: Float, density: Float) = (depthRatio * height).coerceAtMost(20f * density)
    fun innerShiftPx(height: Float, density: Float) = (amountRatio * height).coerceAtLeast(-60f * density)
}

internal fun backdropShiftPx(density: Float, lift: Float) =
    lerp(.5f * 50f * density, DockWarp.Backdrop.shiftPx(density, 1f), lift)
internal fun backdropBlur(lift: Float) = 6f * (1f - lift)

@RequiresApi(33)
internal fun BackdropEffectScope.belowGlassWarp(
    material: ControlMaterial, lift: Float, scaleX: Float, scaleY: Float
) {
    // The centre of the rail stays narrow, the ends fan out through the lens.
    // Limit the transient offset as the thumb lifts to avoid losing the rail.
    val shift = backdropShiftPx(density, lift).coerceAtMost(size.height * .24f)
    val height = size.height * scaleY
    val spread = height * material.aberrationRatio
    // Include the real surface beyond the rail when sampling near its edge.
    padding = maxOf(padding, ceil((shift + spread) / minOf(scaleX, scaleY)))
    val shader = obtainRuntimeShader("KesuControlBelowGlass", BELOW_GLASS)
    shader.setFloatUniform("centre", size.width * .5f + padding, size.height * .5f + padding)
    shader.setFloatUniform("halfSize", size.width * .5f, size.height * .5f)
    shader.setFloatUniform("stretch", scaleX, scaleY)
    shader.setFloatUniform("depth", DockWarp.Backdrop.heightDp * density)
    shader.setFloatUniform("shift", shift)
    shader.setFloatUniform("innerDepth", material.innerDepthPx(height, density))
    shader.setFloatUniform("innerShift", material.innerShiftPx(height, density))
    // Spec.backdropLensing has a -15 degree angle and a -0.2 .. 0 edge interval.
    shader.setFloatUniform("spread", spread)
    shader.setFloatUniform("edgeWidth", .2f * height)
    shader.setFloatUniform("angle", -0.2617994f)
    val effect = RenderEffect.createRuntimeShaderEffect(shader.asAndroidRuntimeShader(), "content")
    this.effect(effect.asComposeRenderEffect())
}

private const val LENS = """
uniform shader content;
uniform float2 centre;
uniform float2 halfSize;
uniform float2 stretch;
uniform float depth;
uniform float shift;

float3 lensSurface(float2 p) {
    float r = min(halfSize.x, halfSize.y);
    float2 line = halfSize - r;
    float2 delta = p - clamp(p, -line, line);
    float len = length(delta);
    if (len < .001) return float3(0.0, 0.0, r * stretch.y);
    float2 gradient = delta / (len * stretch);
    return float3(gradient, r - len) / length(gradient);
}
"""

private const val BELOW_GLASS = LENS + """
uniform float innerDepth;
uniform float innerShift;
uniform float spread;
uniform float edgeWidth;
uniform float angle;

half4 main(float2 coord) {
    float3 lens = lensSurface(coord - centre);
    float d = max(0.0, lens.z);
    // Cap the SDF ramp where the two normals meet in a short control.
    float ramp = min(depth, min(halfSize.x * stretch.x, halfSize.y * stretch.y));
    float warp = shift * max(0.0, 1.0 - d / max(ramp, .001));
    float edge = clamp(1.0 - d / max(innerDepth, .001), 0.0, 1.0);
    float refraction = innerShift * (1.0 - sqrt(1.0 - edge * edge));
    float2 uv = coord + lens.xy / stretch * (warp + refraction);
    half4 base = content.eval(uv);
    if (spread == 0.0 || d >= edgeWidth) return base;

    // Approximate the material's aberration by separating backdrop samples.
    // The independently warped labels keep their original colour.
    float2 tangent = float2(-lens.y, lens.x);
    float2 ray = lens.xy * cos(angle) + tangent * sin(angle);
    float2 delta = ray / stretch * (spread * (1.0 - d / edgeWidth));
    // Keep the refracted brightness at the centre sample. Offset only
    // red-green and blue-green differences so a grey step stays grey.
    half4 outer = content.eval(uv + delta);
    half4 inner = content.eval(uv - delta);
    half2 chroma = half2(outer.r - outer.g, inner.b - inner.g);
    // Premultiplied samples blend back to the centre as coverage falls.
    half2 rb = base.rb + chroma * base.a - (base.rb - base.gg) * half2(outer.a, inner.a);
    rb = clamp(rb, half2(0.0), half2(base.a));
    return half4(rb.x, base.g, rb.y, base.a);
}
"""


@RequiresApi(33)
internal fun BackdropEffectScope.artwork(lift: Float, dark: Boolean) {
    val shader = obtainRuntimeShader("XavierArtwork", CONTENT_WARP)
    shader.setFloatUniform("radius", size.minDimension * .5f)
    shader.setFloatUniform("straight", (size.width - size.height).coerceAtLeast(0f) * .5f)
    shader.setFloatUniform("edge", DockWarp.Artwork.heightDp * density)
    shader.setFloatUniform("pixel", density * lift / 3f)
    shader.setFloatUniform("paper", if (dark) .14f else .98f)
    shader.setFloatUniform("shift", DockWarp.Artwork.shiftPx(density, lift))
    shader.setFloatUniform("stretch", 1f, 1f)
    shader.setFloatUniform("centre", size.width * .5f + padding, size.height * .5f + padding)
    effect(RenderEffect.createRuntimeShaderEffect(shader.asAndroidRuntimeShader(), "content").asComposeRenderEffect())
}

private const val ArtworkCurve = 1.38f
private const val LENS_SURFACE = """
uniform float2 stretch;

float3 surface(float2 p, float straight, float radius) {
    float2 delta = p - float2(clamp(p.x, -straight, straight), 0.0);
    float len = length(delta);
    if (len < 0.001) return float3(0.0, 0.0, radius * stretch.y);
    float2 gradient = delta / (len * stretch);
    return float3(gradient, radius - len) / length(gradient);
}
"""

private const val LENS_IN_ROW = LENS_SURFACE + """
uniform shader content;
uniform float2 centre;
uniform float radius;
uniform float straight;
uniform float edge;
uniform float pixel;
"""

private const val CONTENT_WARP = LENS_IN_ROW + """
uniform float shift;
uniform float paper;

half4 main(float2 coord) {
    float3 lens = surface((coord - centre) / stretch, straight, radius);
    if (lens.z >= edge) return content.eval(coord);
    float t = max(0.0, lens.z / edge);
    float bend = (1.0 - t) * (1.0 - t) * (1.0 + $ArtworkCurve * t);
    float2 uv = coord + lens.xy * (shift * bend);
    // In the recording, fine strokes fan out and soften in the final
    // few pixels. Sample the glyph here, before the aperture cuts it.
    float spread = pixel * (1.0 - t) * (1.0 + 2.0 * (1.0 - smoothstep(0.0, 0.25, t)));
    float2 stepX = float2(spread, spread);
    float2 stepY = float2(-spread, spread);
    half4 base = (content.eval(uv + stepX) + content.eval(uv - stepX) +
                  content.eval(uv + stepY) + content.eval(uv - stepY)) * 0.25;
    // KeSu DockLens spectrum, evaluated on the transparent glyph layer. Keep
    // each wavelength's coverage so an uncovered stroke cannot turn black.
    float side = lens.x * lens.x;
    float angle = -2.0 * lens.x * lens.y;
    float2 ray = pixel * lens.xy * (1.0 - t * t);
    float2 offset = ray * (4.0 * side + 7.0 * angle);
    float2 tangent = float2(-lens.y, lens.x);
    float arc = lens.x * (1.0 - 4.0 * lens.y * lens.y);
    float2 skew = tangent * pixel * (1.0 - t);
    float2 redUV = uv + skew * (4.0 * arc);
    half4 red = (content.eval(redUV - skew * 2.0) + content.eval(redUV + skew * 2.0)) * 0.5;
    half4 blue = (content.eval(uv + offset * 0.5) + content.eval(uv + offset)
                + content.eval(uv + offset * 1.5)) / 3.0;
    half a = max(base.a, max(red.a, blue.a));
    half3 rgb = half3(red.r, base.g, blue.b) + paper * (a - half3(red.a, base.a, blue.a));
    float mask = smoothstep(0.0, 0.09, t) * (1.0 - smoothstep(0.45, 1.0, t));
    return mix(base, half4(min(rgb, half3(a)), a), mask);
}
"""

// Adapt KeSu's outward edge pass to Glasmio, which measures its lifted lens
// at the expanded size. Keep the sample inset separate from that expansion.
@RequiresApi(33)
internal fun BackdropEffectScope.refractDockEdge(barHeight: Float, lift: Float) {
    val shift = DockWarp.Backdrop.shiftPx(density, lift)
    if (shift <= 0f) return
    padding = ceil(shift + 1f)
    val depth = minOf(size.minDimension * .5f, DockWarp.Backdrop.heightDp * density)
    val overhang = ((size.height - barHeight) * .5f).coerceAtLeast(0f)
    val crossing = (overhang + shift) / (1f + shift / depth.coerceAtLeast(1f))
    val shader = obtainRuntimeShader("XavierDockEdge", DOCK_EDGE_REFRACTION)
    shader.setFloatUniform("halfSize", size.width * .5f, size.height * .5f)
    shader.setFloatUniform("stretch", 1f, 1f)
    shader.setFloatUniform("inset", padding)
    shader.setFloatUniform("depth", depth.coerceAtLeast(1f))
    shader.setFloatUniform("crossing", crossing.coerceAtLeast(1f))
    shader.setFloatUniform("unitPx", density)
    shader.setFloatUniform("shift", shift)
    effect(RenderEffect.createRuntimeShaderEffect(shader.asAndroidRuntimeShader(), "content").asComposeRenderEffect())
}

private const val DOCK_EDGE_REFRACTION = LENS_SURFACE + """
uniform shader content;
uniform float2 halfSize;
uniform float inset;
uniform float depth;
uniform float crossing;
uniform float unitPx;
uniform float shift;

half4 main(float2 coord) {
    float2 p = coord - inset - halfSize;
    float radius = min(halfSize.x, halfSize.y);
    float3 lens = surface(p, halfSize.x - radius, radius);
    float t = clamp(lens.z / depth, 0.0, 1.0);
    float entry = smoothstep(0.0, crossing * 0.85, lens.z);
    float x = p.x / max(halfSize.x, 1.0);
    float bow = 1.0 - 0.6 * x * x;
    float2 ray = lens.xy * (shift * (1.0 - t) * entry * bow);
    half4 c = content.eval(coord + ray);
    // A soft occlusion under the upper lip and a narrow rim on the curved
    // flanks. Use signed distance so the shading follows the expanding lens.
    float d = max(lens.z / unitPx, 0.0);
    float shade = smoothstep(0.2, 6.0, d) * (1.0 - smoothstep(7.0, 16.0, d));
    float upper = clamp(-lens.y, 0.0, 1.0);
    c.rgb *= 1.0 - shade * (0.018 + 0.054 * upper);
    float rim = smoothstep(0.3, 1.1, d) * (1.0 - smoothstep(1.2, 4.0, d));
    float diagonal = -2.0 * lens.x * lens.y;
    half3 hue = half3(0.13 + 0.08 * diagonal, 0.28, 0.13 - 0.08 * diagonal);
    c.rgb *= 1.0 - hue * rim * abs(diagonal) * 0.34;
    return c;
}
"""
