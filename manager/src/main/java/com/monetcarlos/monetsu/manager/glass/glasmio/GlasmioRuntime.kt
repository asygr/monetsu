/*
 * Copyright 2026 NEORUAA and contributors.
 * Adapted from Glasmio v0.1.7 (43e47b599e5d5765185e427be29cb29784381142).
 * https://github.com/NEORUAA/Glasmio — Apache License 2.0.
 * Modified for MonetSU: package and compatibility adapter only unless noted.
 */
package com.monetcarlos.monetsu.manager.glass.glasmio

import android.graphics.RenderEffect
import android.os.Build
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.RuntimeShaderCache
import com.kyant.backdrop.effects.effect
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import kotlin.math.min
import kotlin.math.max

/** The renderer is optional on older or restricted OEM GPU drivers. */
internal object GlasmioRuntime {
    @Volatile private var failed = false
    val available get() = Build.VERSION.SDK_INT >= 33 && !failed
    inline fun safe(block: () -> Unit) {
        if (!available) return
        try { block() } catch (failure: RuntimeException) {
            disable(failure)
        }
    }
    fun disable(failure: RuntimeException) {
        if (!failed) Log.w("MonetSU-Glasmio", "Runtime glass unavailable; using standard blur", failure)
        failed = true
    }
}

internal enum class GlasmioMaterial { Regular, Clear }

/** Bounded calibration from NavigationGlassGeometry.kt (v0.1.7). */
internal fun BackdropEffectScope.glasmioNavigationOptics(
    material: GlasmioMaterial = GlasmioMaterial.Regular,
    press: Float = 0f,
) {
    val extent = (size.minDimension / density).takeIf { it.isFinite() && it > 0f } ?: 50f
    val progress = press.coerceIn(0f, 1f)
    val clear = material == GlasmioMaterial.Clear
    val height = if (clear) 18f else min(extent * .25f, 20f)
    val amount = if (clear) 32.5f else min(extent * .5f, 60f)
    val outerHeight = if (clear) 6.25f else max(16f, extent * .2f)
    val outerAmount = if (clear) 10f else max(16f, extent * .25f)
    glasmioLens(
        refractionHeight = height.dp.toPx(),
        refractionAmount = (amount * (1f + .18f * progress)).dp.toPx(),
        depthEffect = false,
        chromaticAberration = progress > .05f,
        outerRefractionHeight = outerHeight.dp.toPx(),
        outerRefractionAmount = outerAmount.dp.toPx(),
        refractionOpacity = if (clear) 0f else .6f,
    )
}

/**
 * Regular glass color response from Glasmio's endpoint_navigationMaterialFaceRaw.
 * Kyant supplies an SDR backdrop; keep this transfer in that existing working space
 * (the full Glasmio renderer also supports multi-plane HDR/color management).
 */
internal fun BackdropEffectScope.glasmioFace(
    dark: Boolean,
    wide: Boolean = false,
    clear: Boolean = false,
) {
    GlasmioRuntime.safe {
        val shader = obtainRuntimeShader("MonetSU.Glasmio.RegularFace", GlasmioFaceShader)
        shader.setFloatUniform("face", if (clear) 1.06f else if (dark) 1.3f else 1.2f,
            if (clear || dark) .125f else .4f, if (clear) 1.08f else if (dark) 1.125f else 1.03f, 1f)
        shader.setFloatUniform("faceFill", 1f, 1f, 1f, if (clear || dark) 0f else .2f)
        shader.setFloatUniform("luminanceRollOff", if (clear || !dark) 0f else if (wide) .65f else .4f)
        effect(RenderEffect.createRuntimeShaderEffect(shader, "content"))
    }
}

private const val GlasmioFaceShader = """
uniform shader content;
uniform float4 face;
uniform float4 faceFill;
uniform float luminanceRollOff;
float materialLum(float3 color) { return dot(color, float3(.2126, .7152, .0722)); }
half4 main(float2 p) {
    half4 sampled = content.eval(p);
    float alpha = float(sampled.a);
    float3 color = float3(sampled.rgb) / max(alpha, .00001);
    float luminance = materialLum(color);
    if (luminanceRollOff > 0.0) {
        float gain = clamp(1.0 - luminance * luminanceRollOff, 0.0, 1.0);
        color = mix(float3(luminance * gain), color * gain, 1.0 + .3 * (1.0 - gain));
        luminance = materialLum(color);
    }
    color = (luminance * (face.z - face.y) + face.y) + (color - luminance) * face.x;
    color = mix(color, faceFill.rgb, faceFill.a);
    float resultAlpha = max(alpha, faceFill.a);
    return half4(color * resultAlpha, resultAlpha);
}
"""

private object GlasmioKeyFill : HighlightStyle {
    override val color = Color.White
    override val blendMode = BlendMode.SrcOver
    override fun DrawScope.createShader(shape: Shape, runtimeShaderCache: RuntimeShaderCache): Shader? {
        if (!GlasmioRuntime.available || size.minDimension <= 0f) return null
        return try {
            runtimeShaderCache.obtainRuntimeShader("MonetSU.Glasmio.KeyFill", GlasmioKeyFillShader).apply {
                setFloatUniform("size", size.width, size.height)
                setFloatUniform("cornerRadii", glassCornerRadii(shape, size, layoutDirection, this@createShader))
                setColorUniform("color", color.toArgb())
                setFloatUniform("angle", 0f)
                setFloatUniform("curvature", .75f)
                setFloatUniform("height", density)
                setFloatUniform("colorGain", 1.0589f)
            }
        } catch (failure: RuntimeException) {
            GlasmioRuntime.disable(failure)
            null
        }
    }
}

private const val GlasmioKeyFillShader = GlassSdfShader + NativeCasdfHighlightFunctions + """
half4 main(float2 p) {
    float3 field = glassField(p, 0.0);
    return nativeCasdfHighlight(field.x, field.yz, 1.0);
}
"""

internal val glasmioHighlight = Highlight(width = 1.dp, blurRadius = 0.dp, style = GlasmioKeyFill)

internal fun BackdropEffectScope.glasmioControlLens(press: Float, small: Boolean = false) {
    val p = press.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f
    if (p <= .001f) return
    val safeHeight = min(size.minDimension * .48f, 18.dp.toPx()) * p
    // Shared signed displacement/spectral kernel from Glasmio. The app retains
    // its existing recorded backdrop and separate resting and lifted layers.
    glasmioLens(
        refractionHeight = safeHeight,
        refractionAmount = (if (small) 9.dp else 14.dp).toPx() * p,
        chromaticAberration = true,
        outerRefractionHeight = min(size.minDimension * .24f, 6.25.dp.toPx()) * p,
        outerRefractionAmount = 10.dp.toPx() * p,
        refractionOpacity = .6f,
    )
}
