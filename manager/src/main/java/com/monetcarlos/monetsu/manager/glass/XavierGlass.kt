package com.monetcarlos.monetsu.manager.glass

import android.os.Build
import androidx.compose.runtime.FloatState
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.monetcarlos.monetsu.manager.glass.xavier.*
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.drawPlainBackdrop
import io.github.neoruaa.glasmio.glass.render.effects.blur
import io.github.neoruaa.glasmio.glass.render.effects.vibrancy

// KeSu recipes adapted from Xavier-nai/MonetSU (Apache-2.0, see NOTICE).
// Keep Glasmio's input, animation and live backdrop. Only change the optics.
internal val useXavierGlass: Boolean
    get() = (GlassCompatibility.needsStableOptics || useKesuNormalGlass) && !useGlassCompatibility

internal fun Modifier.xavierSurface(
    scene: Backdrop,
    contour: () -> Shape,
    dark: Boolean,
    transform: GraphicsLayerScope.() -> Unit,
    diffusion: FloatState,
    fill: Color? = null,
    prominent: Boolean = false,
    dock: Boolean = false,
    press: () -> Float,
): Modifier {
    val light = !dark
    val shape = contour()
    val shadow = if (dock) Shadow(radius = 14.dp, offset = DpOffset(0.dp, 4.dp),
        color = Color.Black.copy(alpha = if (light) .055f else .18f)) else glassShadow(light)
    val unsafeCompositor = GlassCompatibility.vendorCompositorRisk
    val kesu = useKesuNormalGlass
    // Keep the transformed optical content inside the actual outline on OriginOS.
    val face = graphicsLayer(transform).outerGlassShadow(shape, shadow)
        .then(if (unsafeCompositor || kesu) Modifier.clip(shape) else Modifier)
    val glass = if (fill != null) face.drawBehind { drawGlassSurface(shape, fill) }
    else face.drawPlainBackdrop(
        backdrop = scene, shape = contour,
        effects = {
            vibrancy(1.5f)
            val amount = diffusion.floatValue
            val radius = if (dock) 1f + 16f * amount * amount else .5f + 6f * amount * amount
            if (kesu) {
                // Kesu 1.3.4 LiquidButton: 2dp reference blur with the user's
                // diffusion adjustment, capsule displacement and playback fill.
                // One effect samples the captured page, not the foreground.
                val frost = if (dock) 16f * amount * amount else if (amount <= .5f) 4f * amount else 2f + 6f * (amount - .5f)
                if (frost > 0f) blur(frost.dp.toPx())
                kesuCapsule(size.minDimension * .18f,
                    size.minDimension * (.26f + .13f * press().coerceIn(0f, 1f)),
                    light, amount)
            } else {
                blur(radius.dp.toPx())
                if (dock) lens(24.dp.toPx(), 24.dp.toPx())
                else if (unsafeCompositor) lens(size.minDimension * .18f,
                    size.minDimension * (.26f + .13f * press().coerceIn(0f, 1f)))
                else capsuleLens(size.minDimension * .18f,
                    size.minDimension * (.26f + .13f * press().coerceIn(0f, 1f)))
                if (!unsafeCompositor) playbackGlass(light, amount)
            }
        },
        onDrawBehind = { drawLensBase(dark) },
        onDrawSurface = {
            if (Build.VERSION.SDK_INT < 33 || (unsafeCompositor && (!kesu || !kesuRuntimeAvailable))) drawRect(glassFallback(light))
            val tint = (2f * diffusion.floatValue - 1f).coerceIn(0f, 1f)
            if (tint > 0f) drawRect(if (light) Color(0xFFE3E3E9) else Color(0xFF29292D), alpha = tint * .78f)
            if (dock && dark) drawRect(Color.White, alpha = (16f / 223f) * press().coerceIn(0f, 1f))
        },
    )
    val reflected = if (Build.VERSION.SDK_INT >= 33 && !unsafeCompositor)
        glass.glassReflection(shape) { if (prominent) .72f else 1f } else glass
    return reflected.glassEdge(light, if (prominent) GlassFinish.Prominent else GlassFinish.Regular, shape)
}

internal fun Modifier.xavierDialog(
    scene: Backdrop?, shape: Shape, dark: Boolean, paper: Color, windowBlur: Boolean,
    diffusion: FloatState,
): Modifier {
    val amount = diffusion.floatValue
    val kesu = useKesuNormalGlass
    val referenceTint = if (kesu && scene != null) .40f else if (dark) .76f else .73f
    val tint = paper.copy(alpha = if (kesu && scene != null && amount <= .5f) referenceTint * amount * 2f
        else (referenceTint + (amount - .5f) * .40f).coerceIn(.20f, .96f))
    val panel = outerGlassShadow(shape, Shadow(radius = 18.dp, offset = DpOffset(0.dp, 6.dp),
        color = Color.Black.copy(alpha = .16f))).clip(shape)
    val face = if (scene == null) panel.background(if (windowBlur) tint else paper)
    else panel.drawPlainBackdrop(
        backdrop = scene, shape = { shape },
        effects = {
            vibrancy(1.5f)
            val frost = if (kesu && amount <= .5f) 40f * amount else 8f + 24f * amount
            if (frost > 0f) blur(frost.dp.toPx())
            lens(12.dp.toPx(), 17.dp.toPx(), 34.dp.toPx())
        },
        onDrawBehind = { drawRect(paper) },
        onDrawSurface = { drawRect(tint) },
    )
    return face.drawWithCache {
        val edge = shape.createOutline(size, layoutDirection, this)
        val bright = Color.White.copy(if (dark) .26f else .8f)
        val sides = Color.Black.copy(if (dark) .30f else .18f)
        val light = Brush.verticalGradient(0f to bright, .20f to sides, .80f to sides, 1f to bright)
        val rim = Stroke(1.3.dp.toPx())
        onDrawBehind { drawOutline(edge, light, style = rim) }
    }
}

internal fun Modifier.xavierThumb(
    track: Backdrop, dark: Boolean, tint: Color, material: ControlMaterial, lift: () -> Float,
): Modifier {
    // Keep the stationary thumb opaque. Only the lifted lens casts the lower shadow.
    val floating = outerGlassShadow(GlassCapsule, Shadow(
        radius = 6.dp, offset = DpOffset(0.dp, 5.dp),
        color = Color.Black.copy(alpha = if (material == ControlMaterial.Switch) .14f else .07f),
    ), lift)
    val thumb = floating.drawPlainBackdrop(
        backdrop = track, shape = { GlassCapsule },
        effects = {
            val raised = lift().coerceIn(0f, 1f)
            if (raised > 0f) {
                blur(backdropBlur(raised).dp.toPx())
                if (useKesuNormalGlass && Build.VERSION.SDK_INT >= 33) {
                    // Kesu ControlLens uses the signed inner and outer
                    // displacements of the track, without a second page sample.
                    val oldPadding = padding
                    try {
                        belowGlassWarp(material, raised, 1f, 1f)
                    } catch (_: RuntimeException) {
                        padding = oldPadding
                        lens(5.dp.toPx() * raised, 10.dp.toPx() * raised)
                    }
                } else if (GlassCompatibility.vendorCompositorRisk) lens(5.dp.toPx() * raised, 10.dp.toPx() * raised)
                else if (Build.VERSION.SDK_INT >= 33) belowGlassWarp(material, raised, 1f, 1f)
            }
        },
        onDrawBehind = { drawCapsuleSurface(if (dark) Color(0xFF29292E) else Color.White) },
        onDrawSurface = { drawRect(tint, alpha = 1f - lift().coerceIn(0f, 1f)) },
    )
    return thumb.drawWithCache {
        val outline = GlassCapsule.createOutline(size, layoutDirection, this)
        val clip = Path().apply { addOutline(outline) }
        val shade = Color.Black.copy(alpha = if (dark) .20f else .092f)
        val top = Brush.verticalGradient(
            0f to Color.Transparent, .22f to shade, .48f to Color.Transparent,
        )
        val side = Color.Black.copy(alpha = if (dark) .45f else .27f)
        val edge = Color.Black.copy(alpha = .16f)
        val contour = Brush.verticalGradient(0f to edge, .45f to side, .65f to side, 1f to edge)
        val rim = Stroke(1.35.dp.toPx())
        val inner = Stroke(3.0.dp.toPx())
        val shine = Brush.verticalGradient(
            0f to Color.White.copy(.9f), .30f to Color.Transparent,
            .72f to Color.Transparent, 1f to Color.White.copy(.64f),
        )
        onDrawBehind {
            val raised = lift().coerceIn(0f, 1f)
            if (raised > 0f) clipPath(clip) {
                drawRect(top, alpha = raised)
                drawPath(clip, shine, alpha = raised, style = inner)
                drawPath(clip, contour, alpha = raised, style = rim)
            }
        }
    }
}

internal fun Modifier.xavierDockIndicator(
    bar: Backdrop?, labels: Backdrop, barHeight: Dp, dark: Boolean,
    transform: GraphicsLayerScope.() -> Unit, lift: () -> Float,
): Modifier {
    val resting = graphicsLayer(transform).drawBehind {
        val tint = if (dark) Color(0xFFB9BBC5) else Color(0xFF838590)
        drawCapsuleSurface(tint.copy(alpha = .17f * (1f - lift().coerceIn(0f, 1f))))
    }
    if (bar == null) return resting
    // The composite bar already contains the page and current labels. On
    // vivo/iQOO use one sample and a shaped, non-additive lens rather than
    // two independently recorded and refracted layers.
    if (GlassCompatibility.vendorCompositorRisk) {
        return resting.clip(GlassCapsule).drawPlainBackdrop(
            backdrop = bar, shape = { GlassCapsule },
            effects = {
                val raised = lift().coerceIn(0f, 1f)
                blur(2.dp.toPx() * raised)
                if (useKesuNormalGlass) kesuCapsule(
                    size.minDimension * .32f * raised, size.minDimension * .48f * raised,
                    !dark, .5f, material = false,
                ) else lens(14.dp.toPx() * raised, 10.dp.toPx() * raised)
            },
            onDrawBehind = { drawLensBase(dark) },
            onDrawSurface = {
                val tint = if (dark) Color(0xFFB9BBC5) else Color(0xFF838590)
                drawCapsuleSurface(tint.copy(alpha = .17f * (1f - lift().coerceIn(0f, 1f))))
            },
        ).glassEdge(!dark, shape = GlassCapsule)
    }
    // The two sources have opposite displacement. The bar looks outward, across
    // its rim into the page. The transparent symbol layer bends inward over it.
    return resting.outerGlassShadow(GlassCapsule, Shadow(
        radius = 8.dp, offset = DpOffset(0.dp, 4.dp),
        color = Color.Black.copy(alpha = if (dark) .25f else .085f),
    ), lift).graphicsLayer { alpha = lift().coerceIn(0f, 1f) }
        .drawPlainBackdrop(
            backdrop = bar, shape = { GlassCapsule },
            effects = {
                if (Build.VERSION.SDK_INT >= 33) refractDockEdge(barHeight.toPx(), lift().coerceIn(0f, 1f))
            },
            onDrawBehind = { drawLensBase(dark) },
        ).drawPlainBackdrop(
            backdrop = labels, shape = { GlassCapsule },
            effects = {
                if (Build.VERSION.SDK_INT >= 33) artwork(lift().coerceIn(0f, 1f), dark)
            },
        ).then(
            if (Build.VERSION.SDK_INT >= 33) Modifier.glassReflection(GlassCapsule) {
                if (dark) .75f else .25f
            } else Modifier
        ).glassEdge(!dark, shape = GlassCapsule)
}
