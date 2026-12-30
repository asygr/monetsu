package com.monetcarlos.monetsu.manager.glass

import android.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import io.github.neoruaa.glasmio.glass.render.asAndroidRuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.BackdropEffectScope
import io.github.neoruaa.glasmio.glass.render.drawPlainBackdrop
import io.github.neoruaa.glasmio.glass.render.effects.blur
import io.github.neoruaa.glasmio.glass.render.effects.effect
import kotlin.math.ceil

internal fun Modifier.progressiveEdgeBackdrop(
    backdrop: Backdrop, color: Color, hdrEdges: Boolean, bottom: Boolean = false,
    kesuDiffusion: (() -> Float)? = null,
): Modifier {
    fun blurStrength() = kesuDiffusion?.invoke()?.let { (it * 2f).coerceIn(0f, 1f) } ?: 1f
    val tinted = drawWithCache {
        val edge = arrayOf(
            0f to color, .26f to color, .43f to color.copy(alpha = .9f * color.alpha),
            .66f to color.copy(alpha = (if (bottom) .55f else .72f) * color.alpha),
            .87f to color.copy(alpha = (if (bottom) .16f else .26f) * color.alpha),
            1f to color.copy(alpha = 0f)
        )
        val tint = if (bottom) Brush.verticalGradient(*edge.reversed().map { (stop, tint) -> 1f - stop to tint }.toTypedArray())
            else Brush.verticalGradient(*edge)
        onDrawWithContent {
            drawContent()
            val strength = blurStrength()
            // On the scoped clear Kesu setting retain a legibility fade but
            // avoid an opaque wash hiding the sharper page behind the dock.
            val baseline = if (bottom) .16f else .38f
            drawRect(tint, alpha = baseline + (1f - baseline) * strength)
        }
    }
    // HDR card gain maps must not enter the two-pass SDR shader. Use the native
    // blur and composite its falloff separately at full resolution on both edges.
    if (!hdrEdges && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        // Sample only the blur at reduced resolution. The tint ramp, controls and
        // text stay at display resolution while the slider or lists are moving.
        return tinted.drawPlainBackdrop(backdrop, { RectangleShape },
            effects = { progressiveBlur(bottom, blurStrength()) },
            samplingScale = { _, density -> if (blurStrength() <= .001f) 1f
                else (1.25f / density.density).coerceIn(.5f, 1f) })
    }
    val feather = when {
        !bottom -> .24f // Keep underlying text out of the toolbar's hit targets.
        hdrEdges -> .43f
        else -> .70f
    }
    val mask = if (bottom) Brush.verticalGradient(0f to Color.Transparent, feather to Color.Black)
        else Brush.verticalGradient(1f - feather to Color.Black, 1f to Color.Transparent)
    return tinted
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            drawRect(mask, blendMode = BlendMode.DstIn)
        }
        .drawPlainBackdrop(backdrop, { RectangleShape }, effects = { blur(14.dp.toPx() * blurStrength()) },
            samplingScale = { _, density -> if (blurStrength() <= .001f) 1f
                else (1.5f / density.density).coerceIn(.5f, 1f) })
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun BackdropEffectScope.progressiveBlur(bottom: Boolean, strength: Float = 1f) {
    if (size == Size.Unspecified || size.isEmpty() || strength <= .001f) return
    val radius = 22.dp.toPx() * strength
    padding = ceil(radius)
    progressiveBlurPass("edgeHorizontal", radius, 1f, 0f, bottom)
    progressiveBlurPass("edgeVertical", radius, 0f, 1f, bottom)
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun BackdropEffectScope.progressiveBlurPass(name: String, radius: Float, x: Float, y: Float, bottom: Boolean) {
    val shader = obtainRuntimeShader(name, ProgressiveBlur)
    shader.setFloatUniform("direction", x, y)
    shader.setFloatUniform("radius", radius)
    shader.setFloatUniform("height", size.height)
    shader.setFloatUniform("origin", padding)
    shader.setFloatUniform("firstPixel", padding + .5f, padding + .5f)
    shader.setFloatUniform("lastPixel", padding + size.width - .5f, 2f * padding + size.height - .5f)
    shader.setFloatUniform("bottomEdge", if (bottom) 1f else 0f)
    shader.setFloatUniform("fadeStrength", 0f)
    shader.setFloatUniform("trailingStrength", if (bottom) 1f else 0f)
    shader.setFloatUniform("leadingHeight", 1f)
    shader.setFloatUniform("leadingStrength", 0f)
    shader.setFloatUniform("leadingFade", 0f)
    effect(RenderEffect.createRuntimeShaderEffect(shader.asAndroidRuntimeShader(), "source").asComposeRenderEffect())
}

internal const val ProgressiveBlur = """
uniform shader source;
uniform float2 direction;
uniform float radius;
uniform float height;
uniform float origin;
uniform float2 firstPixel;
uniform float2 lastPixel;
uniform float bottomEdge;
uniform float fadeStrength;
uniform float trailingStrength;
uniform float leadingHeight;
uniform float leadingStrength;
uniform float leadingFade;

half4 sampleAt(float2 position) {
    return source.eval(clamp(position, firstPixel, lastPixel));
}

half4 main(float2 position) {
    float depth = (position.y - origin) / height;
    float leadingDepth = 1.0 - position.y / leadingHeight;
    float blur = bottomEdge > 0.5
        ? max(trailingStrength * smoothstep(0.0, 1.0, depth), leadingStrength * smoothstep(0.0, 1.0, leadingDepth))
        : 1.0 - smoothstep(0.12, 1.0, depth);
    float stepSize = (radius / 5.0) * blur;
    float opacity = (1.0 - fadeStrength * smoothstep(0.24, 1.0, depth))
        * (1.0 - leadingFade * smoothstep(0.24, 1.0, leadingDepth));
    if (stepSize < 0.1) {
        return sampleAt(position) * opacity;
    }
    float2 offset = direction * stepSize;
    return opacity * (sampleAt(position) * 0.187399
        + (sampleAt(position - offset) + sampleAt(position + offset)) * 0.168186
        + (sampleAt(position - 2.0 * offset) + sampleAt(position + 2.0 * offset)) * 0.121580
        + (sampleAt(position - 3.0 * offset) + sampleAt(position + 3.0 * offset)) * 0.070792
        + (sampleAt(position - 4.0 * offset) + sampleAt(position + 4.0 * offset)) * 0.033201
        + (sampleAt(position - 5.0 * offset) + sampleAt(position + 5.0 * offset)) * 0.012542);
}
"""
