package com.monetcarlos.monetsu.manager.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import com.kyant.shapes.Capsule
import io.github.neoruaa.glasmio.glass.InteractiveHighlight
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.monetcarlos.monetsu.manager.LocalDialogFooter
import io.github.neoruaa.glasmio.ui.ControlLensOverlayHost
import io.github.neoruaa.glasmio.ui.LocalSheetLensHost
import io.github.neoruaa.glasmio.ui.rememberSheetControlLensOverlay
import kotlin.math.roundToInt

/** The same Glasmio overlay hosts switches, segments and sliders above the scrolling content. */
@Composable
internal fun LiftedControlHost(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val view = LocalView.current
    val host = remember(view) { ControlLensOverlayHost(view) }
    Box(modifier) {
        CompositionLocalProvider(LocalSheetLensHost provides host) { content() }
        with(host) { Render() }
    }
}

/** Keep hit testing in the original row. Only the pressed visual escapes its ancestors' clips. */
@Composable
internal fun Modifier.liftPressedButton(progress: State<Float>): Modifier {
    // A fixed footer has no scroll clip. Keep its feedback inside the moving, fading sheet.
    if (LocalDialogFooter.current) return this
    val overlay = rememberSheetControlLensOverlay() ?: return this
    val lifted by remember(progress) { derivedStateOf { progress.value > .001f } }
    val layer = rememberGraphicsLayer()
    overlay.Attach(active = { lifted }) {
        Box(Modifier.fillMaxSize().drawBehind {
            val margin = 48.dp.roundToPx().toFloat()
            translate(-margin, -margin) { drawLayer(layer) }
        })
    }
    return then(overlay.anchorModifier).drawWithContent {
        if (!lifted) {
            drawContent()
        } else {
            val margin = 48.dp.roundToPx()
            layer.record(size = IntSize(size.width.roundToInt() + 2 * margin, size.height.roundToInt() + 2 * margin)) {
                inset(margin.toFloat()) { this@drawWithContent.drawContent() }
            }
        }
    }
}

/**
 * Shade the actual contact outline, including the neck of a separating pair.
 * Keep the reflection in SDR so HDR strength only adjusts the extra glint.
 */
internal fun Modifier.toolbarGlassEdge(contour: (() -> Shape)? = null) = drawWithCache {
    if (size.isEmpty()) return@drawWithCache onDrawBehind {}
    val shape = contour?.invoke() ?: Capsule()
    val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    val edge = Brush.verticalGradient(
        0f to Color(0xECFFFFFF), .14f to Color(0x69FFFFFF),
        .33f to Color(0x3030333D), .5f to Color(0x4930333D), .67f to Color(0x3030333D),
        .86f to Color(0x63FFFFFF), 1f to Color(0xDFFFFFFF),
    )
    val rim = Stroke(.86.dp.toPx())
    val diffusion = Stroke(2.8.dp.toPx())
    onDrawBehind {
        drawPath(path, edge, alpha = .22f, style = diffusion)
        drawPath(path, edge, style = rim)
    }
}

/** Use Glasmio's pointer and spring independently of the full-surface dodge pass. */
internal fun Modifier.buttonTouchLight(press: InteractiveHighlight, dark: Boolean, header: Boolean) = drawWithCache {
    if (size.isEmpty()) return@drawWithCache onDrawBehind {}
    val radius = size.height * if (header) 1.45f else 1.08f
    val spread = (size.width * .36f).coerceIn(radius, maxOf(radius, 140.dp.toPx()))
    val area = Path().apply { addOutline(Capsule().createOutline(size, layoutDirection, this@drawWithCache)) }
    // Broad, flat crest with no bright point or dark halo. Reuse the same
    // shader across the drag, changing only the drawing transform.
    val peak = if (header) .115f else if (dark) .12f else .16f
    val light = Brush.radialGradient(
        0f to Color.White.copy(alpha = peak),
        .24f to Color.White.copy(alpha = peak * .96f),
        .50f to Color.White.copy(alpha = peak * .66f),
        .78f to Color.White.copy(alpha = peak * .20f),
        1f to Color.White.copy(alpha = 0f),
        center = Offset.Zero, radius = radius,
    )
    onDrawBehind {
        val progress = press.touchLightProgress.coerceIn(0f, 1f)
        if (progress > 0f) {
            val point = press.highlightPosition(size)
            clipPath(area) {
                translate(point.x.coerceIn(0f, size.width), point.y.coerceIn(0f, size.height)) {
                    scale(spread / radius, 1f, Offset.Zero) {
                        drawCircle(light, radius, Offset.Zero, alpha = progress)
                    }
                }
            }
        }
    }
}

/** Only correct outward overshoot. Gesture positions, scale and spring timing stay unchanged. */
internal fun lensEdgeCorrection(center: Float, halfWidth: Float, track: Float, gutter: Float): Float {
    val limit = (halfWidth - gutter).coerceAtMost(track / 2f)
    return center.coerceIn(limit, track - limit) - center
}

// Overtravel is visual only. Keep the checked state and the rail colour in [0, 1].
internal fun switchDragPosition(input: Float): Float {
    val endpoint = input.coerceIn(0f, 1f)
    val extra = input - endpoint
    return endpoint + .16f * extra / (.16f + kotlin.math.abs(extra))
}

// Keep the lift and the velocity response independent. Both renderers share the
// same deformation when the moving thumb changes from glass back to white.
internal fun switchStretch(velocity: Float) = (kotlin.math.abs(velocity) * .012f).coerceAtMost(.14f)

internal fun GraphicsLayerScope.switchFlex(velocity: Float) {
    val stretch = switchStretch(velocity)
    scaleX = 1f + stretch
    scaleY = 1f - stretch * .68f
}

// A released spring can travel farther than the 2dp inset. Absorb that motion
// by compressing the thumb against the inside edge, without clipping the raised lens.
internal fun switchCompression(position: Float, lift: Float): Float {
    val excess = kotlin.math.abs(position - position.coerceIn(0f, 1f))
    return 1f - (excess * .65f).coerceAtMost(.12f) * (1f - lift.coerceIn(0f, 1f))
}

internal fun switchThumbOffset(
    position: Float, travel: Float, width: Float, scale: Float, lift: Float,
): Float {
    val extension = ((scale - 1f) * width * .5f).coerceAtMost(travel * .5f)
    val raw = travel * position
    val inside = raw.coerceIn(extension, travel - extension)
    return inside + (raw - inside) * lift.coerceIn(0f, 1f)
}

internal fun GraphicsLayerScope.placeSwitchThumb(
    position: Float, lift: Float, innerScale: Float, trackWidth: Int, ltr: Boolean,
) {
    val inset = 2.dp.roundToPx().toFloat()
    val travel = (trackWidth - size.width - 2f * inset).coerceAtLeast(0f)
    val compression = switchCompression(position, lift)
    val x = inset + switchThumbOffset(position, travel, size.width, compression * innerScale, lift)
    scaleX = compression
    translationX = if (ltr) x else -x
}

// Thumb centres stop half a thumb short of the ends, but the fill must reach
// both ends continuously. Blend that inset away only under the moving lens.
internal fun sliderFillPosition(fraction: Float, inset: Float, travel: Float): Float {
    val distance = travel * fraction
    if (inset <= 0f) return distance
    val span = minOf(inset, travel * .5f)
    if (span <= 0f) return fraction * (travel + 2f * inset)
    val start = (1f - distance / span).coerceIn(0f, 1f)
    val end = (1f - (travel - distance) / span).coerceIn(0f, 1f)
    return distance + inset * (1f - start * start + end * end)
}
