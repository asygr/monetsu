package com.monetcarlos.monetsu.manager.glass

import android.graphics.BlendMode
import android.graphics.LinearGradient
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.glass.createProgressiveBackdropBlurRenderEffect
import kotlin.math.roundToInt

/**
 * Record the viewport once. Replace only the clipped ends with feathered, blurred
 * strips of that recording. A transparent background stays transparent. No copies
 * of the header or footer enter the blur, and a short body needs no layers at all.
 */
internal fun Modifier.dialogScrollEdges(before: Dp, after: Dp): Modifier = drawWithCache {
    val height = size.height.roundToInt()
    val width = size.width.roundToInt()
    val topBand = IntSize(width, before.roundToPx())
    val bottomBand = IntSize(width, after.roundToPx())
    val bottomY = (height - bottomBand.height).toFloat()
    if (width <= 0 || bottomY <= topBand.height) return@drawWithCache onDrawWithContent { drawContent() }
    val source = obtainGraphicsLayer()
    val top = obtainGraphicsLayer()
    val bottom = obtainGraphicsLayer()
    top.renderEffect = edgeEffect(topBand, 12.dp.toPx(), bottom = false)
    bottom.renderEffect = edgeEffect(bottomBand, 15.dp.toPx(), bottom = true)
    onDrawWithContent {
        source.record { this@onDrawWithContent.drawContent() }
        clipRect(top = topBand.height.toFloat(), bottom = bottomY) { drawLayer(source) }
        top.record(size = topBand) { drawLayer(source) }
        bottom.record(size = bottomBand) {
            translate(top = -bottomY) { drawLayer(source) }
        }
        drawLayer(top)
        translate(top = bottomY) { drawLayer(bottom) }
    }
}

private fun edgeEffect(band: IntSize, radius: Float, bottom: Boolean): androidx.compose.ui.graphics.RenderEffect {
    val height = band.height.toFloat()
    val outer = if (bottom) height else 0f
    val inner = height - outer
    fun mask(from: Int, to: Int) = RenderEffect.createShaderEffect(
        LinearGradient(0f, outer, 0f, inner, from, to, Shader.TileMode.CLAMP)
    )
    fun masked(image: RenderEffect, alpha: RenderEffect) =
        RenderEffect.createBlendModeEffect(image, alpha, BlendMode.DST_IN)
    val blur = checkNotNull(createProgressiveBackdropBlurRenderEffect(
        size = Size(band.width.toFloat(), height), maxRadius = radius,
        // Reach full blur beneath the heading and first action. Keep the long
        // side of the gradient translucent so the moving rows still show through.
        startYFraction = if (bottom) 0f else .54f,
        endYFraction = if (bottom) .39f else 1f,
        startIntensity = if (bottom) 0f else 1f,
        endIntensity = if (bottom) 1f else 0f,
    )).asAndroidRenderEffect()
    // Android 12 uses a fixed-radius blur. Cross-fade to the sharp source at
    // the inner edge so it meets the unfiltered center without a seam.
    val filtered = if (Build.VERSION.SDK_INT >= 33) blur else {
        val sharp = RenderEffect.createOffsetEffect(0f, 0f)
        RenderEffect.createBlendModeEffect(
            masked(sharp, mask(0, -1)), masked(blur, mask(-1, 0)), BlendMode.PLUS
        )
    }
    return masked(filtered, mask(0, -1)).asComposeRenderEffect()
}
