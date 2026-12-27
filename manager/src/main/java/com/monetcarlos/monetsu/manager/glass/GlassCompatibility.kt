package com.monetcarlos.monetsu.manager.glass

import android.graphics.RenderEffect
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule
import com.monetcarlos.monetsu.manager.MonetSUSettings
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.neoruaa.glasmio.glass.navigationGlassDropShadow
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.BackdropEffectScope
import io.github.neoruaa.glasmio.glass.render.asAndroidRuntimeShader
import io.github.neoruaa.glasmio.glass.render.drawPlainBackdrop
import io.github.neoruaa.glasmio.glass.render.effects.effect

internal object GlassCompatibility {
    // Device-specific override. Deliberately excluded from portable settings backups.
    private const val KEY = "glass_compatibility"
    private const val LAST_RESULT = "glass_last_probe"
    private val preferences = MonetSUSettings.getPreferences()

    // The SDR readback on this exact OriginOS build returned a normal 204/226
    // for the dock even though the display compositor showed a black indicator.
    // Keep this exception narrow. A manual false still overrides both checks.
    private val affectedDisplay = Build.VERSION.SDK_INT == 37 &&
        Build.MANUFACTURER.equals("vivo", ignoreCase = true) &&
        Build.MODEL.equals("V2509A", ignoreCase = true) &&
        Build.SOC_MODEL.equals("MT6993", ignoreCase = true)

    private fun automaticDefault() = affectedDisplay ||
        (Build.VERSION.SDK_INT >= 33 && preferences.getBoolean(LAST_RESULT, false))

    var enabled by mutableStateOf(preferences.getBoolean(KEY, automaticDefault()))
        private set
    var automatic by mutableStateOf(!preferences.contains(KEY))
        private set
    var probePending by mutableStateOf(automatic && Build.VERSION.SDK_INT >= 33)
        private set

    fun update(value: Boolean) {
        preferences.edit().putBoolean(KEY, value).apply()
        automatic = false
        probePending = false
        enabled = value
    }

    fun restoreAuto() {
        preferences.edit().remove(KEY).apply()
        automatic = true
        enabled = automaticDefault()
        probePending = Build.VERSION.SDK_INT >= 33
    }

    fun completeProbe(failed: Boolean?) {
        if (!automatic || !probePending) return
        probePending = false
        if (failed != null && preferences.getBoolean(LAST_RESULT, !failed) != failed) {
            preferences.edit().putBoolean(LAST_RESULT, failed).apply()
        }
        enabled = automaticDefault()
        android.util.Log.i("GlassProbe", "Auto compatibility=$enabled, affected display=$affectedDisplay")
    }
}

internal val useGlassCompatibility: Boolean get() = GlassCompatibility.enabled

internal fun DrawScope.drawLensBase(dark: Boolean) {
    drawRoundRect(
        if (dark) Color(0xFF323238) else Color(0xFFF2F2F6),
        cornerRadius = CornerRadius(size.minDimension / 2),
    )
}

// The multi-plane slider normally supplies its own shadow. Match it on the
// single-pass and Android 12 paths without doubling the regular shadow.
internal fun Modifier.sliderOutlineShadow(appearance: GlassAppearance): Modifier {
    if (!useGlassCompatibility && appearance.usesRefraction) return this
    return navigationGlassDropShadow(
        shape = { Capsule() }, shadowRadius = 4.dp, shadowOffsetY = 1.5.dp,
        shadowAlpha = .17f, cacheBlurResult = true,
    )
}

// Sample only the actual switch or slider track. The solid backing remains
// present while the moving track recording is being attached or released.
internal fun Modifier.compatControlThumb(
    track: Backdrop,
    dark: Boolean,
    tint: Color,
    lift: () -> Float,
): Modifier = drawPlainBackdrop(
    backdrop = track,
    shape = { Capsule() },
    effects = {
        padding = 10.dp.toPx()
        if (Build.VERSION.SDK_INT >= 33) thumbRefraction(lift().coerceIn(0f, 1f))
    },
    onDrawBehind = { drawLensBase(dark) },
    onDrawSurface = {
        val held = lift().coerceIn(0f, 1f)
        drawRect(tint, alpha = 1f - .91f * held)
        val r = CornerRadius(size.minDimension / 2)
        drawRoundRect(Color.Black, cornerRadius = r, alpha = .11f + .07f * held, style = Stroke(1.dp.toPx()))
        if (held > 0f) {
            drawRoundRect(Color.White, cornerRadius = r, alpha = .60f * held, style = Stroke(.48.dp.toPx()))
        }
    },
)

// Magnify the colored track and bend its ends back toward the capsule rim.
// One source, one coordinate lookup, no framebuffer blend or atlas.
@androidx.annotation.RequiresApi(33)
private fun BackdropEffectScope.thumbRefraction(held: Float) {
    if (held <= 0f || size.isEmpty()) return
    val shader = obtainRuntimeShader("MonetSU.ThumbRefraction", ThumbRefraction).asAndroidRuntimeShader()
    shader.setFloatUniform("extent", size.width, size.height)
    shader.setFloatUniform("insetPx", padding)
    shader.setFloatUniform("lift", held)
    effect(RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect())
}

private const val ThumbRefraction = """
uniform shader content;
uniform float2 extent;
uniform float insetPx;
uniform float lift;
half4 main(float2 xy) {
    float2 p = xy - insetPx - extent * 0.5;
    float radius = max(1.0, min(extent.x, extent.y) * 0.5);
    float2 q = max(abs(p) - extent * 0.5 + radius, 0.0);
    float depth = clamp(1.0 - length(q) / radius, 0.0, 1.0);
    float magnify = smoothstep(0.0, 0.94, depth);
    float edge = 4.0 * depth * (1.0 - depth);
    float2 offset = p * (float2(0.24, 0.54) * magnify - float2(0.07, 0.16) * edge);
    return content.eval(xy - offset * lift);
}
"""
