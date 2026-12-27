/*
 * Glasmio v0.1.7 material / refraction and key-fill renderer integrated by MonetCarlos.
 * See glass/glasmio/ and NOTICE for provenance and Apache-2.0 notices.
 */
package com.monetcarlos.monetsu.manager.glass

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.shadow.Shadow
import com.monetcarlos.monetsu.manager.glass.glasmio.GlasmioRuntime
import com.monetcarlos.monetsu.manager.glass.glasmio.glasmioNavigationOptics
import com.monetcarlos.monetsu.manager.glass.glasmio.glasmioFace
import com.monetcarlos.monetsu.manager.glass.glasmio.glasmioHighlight

internal fun Modifier.regularGlassControl(
    backdrop: Backdrop,
    darkGlass: Boolean,
    shadow: Shadow,
    pressProgress: () -> Float,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
): Modifier = drawBackdrop(
    backdrop = backdrop,
    shape = { GlassCapsule },
    effects = { regularGlass(darkGlass, pressProgress()) },
    highlight = { regularGlassHighlight },
    shadow = { shadow },
    layerBlock = layerBlock,
    onDrawSurface = { if (!GlasmioRuntime.available) drawRect(regularGlassFallback(darkGlass)) },
).regularGlassRim(darkGlass)

internal fun BackdropEffectScope.regularGlass(darkGlass: Boolean, press: Float, wide: Boolean = false) {
    // Glasmio Regular glass uses five-point frost and distinct inner and outer rays.
    blur(5.dp.toPx())
    glasmioNavigationOptics(press = press)
    glasmioFace(darkGlass, wide = wide)
}
internal val regularGlassHighlight = glasmioHighlight

internal fun regularGlassShadow(darkGlass: Boolean, wide: Boolean = false) = Shadow(
    radius = if (wide) 16.dp else 4.dp,
    offset = DpOffset(0.dp, if (wide) 8.dp else 3.dp),
    color = Color.Black.copy(alpha = if (wide) .18f else .04f),
)

internal fun regularGlassFallback(darkGlass: Boolean): Color =
    if (darkGlass) Color(0xFF303035).copy(alpha = .76f) else Color(0xFFF8F8F8).copy(alpha = .72f)

// Glasmio's crisp key/fill is normally drawn by the runtime highlight. Keep
// a small continuous-outline fallback for Android 12 and unsupported drivers.
internal fun Modifier.regularGlassRim(darkGlass: Boolean) = drawWithCache {
    val width = .53.dp.toPx()
    val edge = Brush.verticalGradient(
        0f to Color.White.copy(alpha = if (darkGlass) .46f else .72f),
        .52f to Color.White.copy(alpha = if (darkGlass) .12f else .24f),
        1f to Color.White.copy(alpha = if (darkGlass) .32f else .52f),
    )
    onDrawWithContent {
        drawContent()
        if (size.minDimension > 2f * width) {
            inset(width / 2f) {
                drawOutline(GlassCapsule.createOutline(size, layoutDirection, this),
                    edge, style = Stroke(width))
            }
        }
    }
}
