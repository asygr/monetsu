/*
 * Copyright 2025 Kyant. Licensed under Apache-2.0.
 * Lens and PlaybackGlass equations adapted from the user's Kesu 1.3.4
 * GlassLens.kt and PlaybackGlass.kt reference. See NOTICE.
 *
 * Kesu uses a new Compose backdrop effect API for buttons. Retain the existing
 * host capture and single sampled layer on OriginOS, rather than upgrading
 * Compose for every device or importing an opaque third-party AAR.
 */
package com.monetcarlos.monetsu.manager.glass

import android.graphics.RenderEffect
import android.os.Build
import android.util.Log
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.BackdropEffectScope as KyantEffectScope
import com.kyant.backdrop.effects.lens as kyantFallbackLens
import io.github.neoruaa.glasmio.glass.render.BackdropEffectScope
import io.github.neoruaa.glasmio.glass.render.asAndroidRuntimeShader
import io.github.neoruaa.glasmio.glass.render.effects.effect
import io.github.neoruaa.glasmio.glass.render.effects.lens as glasmioFallbackLens
import kotlin.math.ceil

// Avoid repeated failing shader compilation on a vendor driver. This is an
// optical fallback, not a change to the saved normal/compatibility setting.
@Volatile private var kesuRejected = false
internal val kesuRuntimeAvailable: Boolean get() = Build.VERSION.SDK_INT >= 33 && !kesuRejected
internal fun rejectKesu(error: RuntimeException) {
    if (!kesuRejected) Log.w("KesuGlass", "Kesu shader unavailable; retaining stable sampled lens", error)
    kesuRejected = true
}

// Evaluate Kesu's curved refraction + playback material in one optical pass.
// Text and icons are composed later, never sampled into their own glass.
internal fun BackdropEffectScope.kesuCapsule(
    height: Float, amount: Float, light: Boolean, diffusion: Float,
    material: Boolean = true, dispersion: Float = .20f,
) {
    if (Build.VERSION.SDK_INT < 33 || size.minDimension <= 0 || height <= 0 || amount <= 0) return
    val originalPadding = padding
    if (!kesuRuntimeAvailable) {
        glasmioFallbackLens(height, amount)
        return
    }
    try {
        padding = ceil((padding - height).coerceAtLeast(0f))
        val shader = obtainRuntimeShader("MonetSU.KesuNormalCapsule", KESU_NORMAL_CAPSULE)
        shader.setFloatUniform("halfSize", size.width * .5f, size.height * .5f)
        shader.setFloatUniform("inset", padding)
        shader.setFloatUniform("height", height)
        shader.setFloatUniform("amount", amount)
        shader.setFloatUniform("dispersion", dispersion)
        shader.setFloatUniform("maxShift", 2.5.dp.toPx())
        shader.setFloatUniform("lightTheme", if (light) 1f else 0f)
        shader.setFloatUniform("fillStrength", kesuFillStrength(diffusion))
        shader.setFloatUniform("diffusion", diffusion.coerceIn(0f, 1f))
        shader.setFloatUniform("applyMaterial", if (material) 1f else 0f)
        shader.setFloatUniform("yBounds", padding, padding + size.height.coerceAtLeast(1f))
        effect(RenderEffect.createRuntimeShaderEffect(shader.asAndroidRuntimeShader(), "content").asComposeRenderEffect())
    } catch (error: RuntimeException) {
        padding = originalPadding
        rejectKesu(error)
        glasmioFallbackLens(height, amount)
    }
}

// Same equations on the existing Kyant dock capture. The renderer is only
// selected by the vivo/iQOO normal-mode branch; compatibility stays untouched.
internal fun KyantEffectScope.kesuDockCapsule(
    height: Float, amount: Float, light: Boolean, diffusion: Float,
    material: Boolean = true, dispersion: Float = .20f,
) {
    if (Build.VERSION.SDK_INT < 33 || size.minDimension <= 0 || height <= 0 || amount <= 0) return
    val originalPadding = padding
    if (!kesuRuntimeAvailable) {
        kyantFallbackLens(height, amount)
        return
    }
    try {
        padding = ceil((padding - height).coerceAtLeast(0f))
        val shader = obtainRuntimeShader("MonetSU.KesuNormalDock", KESU_NORMAL_CAPSULE)
        shader.setFloatUniform("halfSize", size.width * .5f, size.height * .5f)
        shader.setFloatUniform("inset", padding)
        shader.setFloatUniform("height", height)
        shader.setFloatUniform("amount", amount)
        shader.setFloatUniform("dispersion", dispersion)
        shader.setFloatUniform("maxShift", 2.5.dp.toPx())
        shader.setFloatUniform("lightTheme", if (light) 1f else 0f)
        shader.setFloatUniform("fillStrength", kesuFillStrength(diffusion))
        shader.setFloatUniform("diffusion", diffusion.coerceIn(0f, 1f))
        shader.setFloatUniform("applyMaterial", if (material) 1f else 0f)
        shader.setFloatUniform("yBounds", padding, padding + size.height.coerceAtLeast(1f))
        val lens = RenderEffect.createRuntimeShaderEffect(shader, "content")
        renderEffect = renderEffect?.let { RenderEffect.createChainEffect(lens, it) } ?: lens
    } catch (error: RuntimeException) {
        padding = originalPadding
        rejectKesu(error)
        kyantFallbackLens(height, amount)
    }
}

private fun kesuFillStrength(value: Float): Float {
    val diffusion = value.coerceIn(0f, 1f)
    val reference = .40f / .55f
    return if (diffusion <= .5f) reference * 2f * diffusion
    else reference + (1f - reference) * (2f * diffusion - 1f)
}

private const val KESU_NORMAL_CAPSULE = """
uniform shader content;
uniform float2 halfSize;
uniform float inset;
uniform float height;
uniform float amount;
uniform float dispersion;
uniform float maxShift;
uniform float lightTheme;
uniform float fillStrength;
uniform float diffusion;
uniform float applyMaterial;
uniform float2 yBounds;

half4 kesuCapsuleSample(float2 coord) {
    float2 p = coord - inset - halfSize;
    float radius = min(halfSize.x, halfSize.y);
    float2 line = halfSize - radius;
    float2 delta = p - clamp(p, -line, line);
    float len = length(delta);
    float inside = radius - len;
    if (inside >= height || len < 0.001) return content.eval(coord);
    float t = clamp(1.0 - inside / height, 0.0, 1.0);
    float d = amount * (1.0 - sqrt(max(0.0, 1.0 - t * t)));
    float2 normal = delta / len;
    float2 uv = coord - d * normal;
    float diagonal = (p.x * p.y) / max(1.0, halfSize.x * halfSize.y);
    float2 split = normal * clamp(d * diagonal * dispersion, -maxShift, maxShift);
    half4 center = content.eval(uv);
    half4 red = content.eval(uv - split);
    half4 blue = content.eval(uv + split);
    half alpha = max(center.a, max(red.a, blue.a));
    return half4(mix(center.rgb, half3(red.r, center.g, blue.b), 0.72), alpha);
}

half4 main(float2 coord) {
    half4 color = kesuCapsuleSample(coord);
    if (applyMaterial < 0.5 || color.a <= 0.001) return color;
    // The reference processes surface colours. Keep transparent capture edges
    // premultiplied to prevent black/bright fringes on the physical display.
    half3 rgb = clamp(color.rgb / color.a, 0.0, 1.0);
    if (lightTheme > 0.5) {
        half3 fill = rgb * (0.75 * 0.75) + (0.25 + 0.60 * 68.0 / 255.0);
        float lum = dot(fill, half3(0.30, 0.59, 0.11));
        half3 tinted = fill + 0.20 * (248.0 / 255.0 - lum);
        float slope = smoothstep(yBounds.x, yBounds.y, coord.y) - 0.5;
        rgb = mix(rgb, tinted, fillStrength) + slope * (6.0 / 255.0) * min(1.0, fillStrength / (0.40 / 0.55));
    } else {
        float luma = dot(rgb, half3(0.2126, 0.7152, 0.0722));
        float chroma = max(max(rgb.r, rgb.g), rgb.b) - min(min(rgb.r, rgb.g), rgb.b);
        float photo = smoothstep(0.08, 0.30, max(luma, chroma));
        float transmission = 0.83 - 0.54 * smoothstep(0.04, 0.80, luma);
        half3 regular = mix(half3(32.0 / 255.0), rgb * transmission + half3(0.102), photo);
        rgb = mix(rgb, regular, clamp(diffusion * 2.0, 0.0, 1.0));
    }
    return half4(clamp(rgb, 0.0, 1.0) * color.a, color.a);
}
"""
