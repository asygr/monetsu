package com.monetcarlos.monetsu.manager.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.neoruaa.glasmio.glass.InteractiveHighlight
import io.github.neoruaa.glasmio.glass.LiquidContactShape
import io.github.neoruaa.glasmio.glass.navigationContainerLens
import io.github.neoruaa.glasmio.glass.navigationGlassDropShadow
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop
import io.github.neoruaa.glasmio.glass.render.drawBackdrop
import io.github.neoruaa.glasmio.glass.render.effects.blur
import io.github.neoruaa.glasmio.glass.render.effects.vibrancy
import kotlin.math.tanh
import com.monetcarlos.monetsu.manager.glass.xavier.playbackGlass

// Header proportions and motion reference: Xavier-nai/MonetSU, LiquidButton.kt.
// The shared Glasmio contour and its foreground read the exact same transform.
internal fun GraphicsLayerScope.headerLift(press: InteractiveHighlight) {
    val rise = 3.dp.toPx() * press.pressProgress.coerceIn(0f, 1f)
    val width = size.width.coerceAtLeast(1f)
    val height = size.height.coerceAtLeast(1f)
    scaleX = 1f + rise / width
    scaleY = 1f + rise / height
    translationX = rise * tanh(press.offset.x / width)
    translationY = rise * tanh(press.offset.y / height)
}

/** One optical pass for a single button, a cluster or the separating search field. */
internal fun Modifier.headerGlass(
    backdrop: Backdrop,
    shape: () -> Shape,
    dark: Boolean,
    appearance: GlassAppearance,
    press: State<Float>,
    center: () -> Offset,
): Modifier {
    val diffusion = appearance.resolvedGlassDiffusion
    val kesu = useKesuNormalGlass && appearance.usesRefraction
    val tint = if (dark) Color(0xFF202020) else Color(0xFFF2F2F2)
    val opacity = if (appearance.reduceTransparency) 1f else
        (if (dark) .72f else .40f) + (diffusion - .5f) * .42f
    return navigationGlassDropShadow(
        shape, shadowRadius = 15.dp, shadowOffsetY = 8.dp,
        shadowAlpha = if (dark) .04f else .02f,
    ).drawBackdrop(
        backdrop = if (appearance.usesBackdrop) backdrop else emptyBackdrop(),
        shape = shape, highlight = null, shadow = null,
        effects = {
            if (appearance.usesBackdrop) {
                vibrancy(1.5f)
                val frost = if (kesu && diffusion <= .5f) 4f * diffusion else 2f
                if (frost > 0f) blur(frost.dp.toPx())
                val contact = shape() as? LiquidContactShape
                if (appearance.usesRefraction && contact != null) {
                    // Capture includes transparent padding, so depth follows the actual face.
                    val depth = contact.first.bounds.height
                    val lift = press.value.coerceIn(0f, 1f)
                    navigationContainerLens(contact, center(), depth * .18f,
                        depth * (.26f + .13f * lift), chromaticAberration = false)
                    if (kesu && kesuRuntimeAvailable && diffusion > 0f) {
                        try { playbackGlass(!dark, diffusion) }
                        catch (error: RuntimeException) { rejectKesu(error) }
                    }
                } else if (kesu) {
                    val depth = size.minDimension
                    kesuCapsule(depth * .18f, depth * (.26f + .13f * press.value.coerceIn(0f, 1f)),
                        !dark, diffusion)
                }
            }
        },
        onDrawBehind = if (kesu) ({ drawLensBase(dark) }) else null,
        onDrawSurface = { if (!kesu || !kesuRuntimeAvailable) drawRect(tint, alpha = opacity) },
    )
}

// Both the SDR reflection and the gain map must go dark at the same endpoint.
// Attach after the remembered optical material to avoid rebuilding it on a drag.
@Composable
internal fun Modifier.headerFinish(shape: () -> Shape, dark: Boolean): Modifier {
    val hdr = LocalGlassHdr.current
    return drawWithCache {
        val path = Path().apply { addOutline(shape().createOutline(size, layoutDirection, this@drawWithCache)) }
        val bounds = path.getBounds()
        if (bounds.isEmpty) return@drawWithCache onDrawBehind {}
        // Position the arcs against the live outline, not the oversized capture buffer.
        val side = Color.Black.copy(alpha = if (dark) .48f else .28f)
        val base = Color.Black.copy(alpha = if (dark) .32f else .10f)
        val line = Brush.verticalGradient(0f to base, .15f to base, .40f to side, .60f to side,
            .85f to base, 1f to base, startY = bounds.top, endY = bounds.bottom)
        val crest = Color.White.copy(alpha = if (dark) .27f else .92f)
        val sheen = Brush.verticalGradient(0f to crest, .12f to crest.copy(alpha = crest.alpha * .32f),
            .35f to Color.Transparent, .65f to Color.Transparent, .88f to crest.copy(alpha = crest.alpha * .32f),
            1f to crest, startY = bounds.top, endY = bounds.bottom)
        // A diffuse lift inside each face stays separate from the adjustable HDR rim.
        // Use the same vertical profile for circles, long capsules and their shared neck.
        val lift = if (dark) .038f else .22f
        val face = Brush.verticalGradient(
            0f to Color.Transparent,
            .46f to Color.White.copy(alpha = lift),
            1f to Color.Transparent,
            startY = bounds.top, endY = bounds.bottom,
        )
        val stroke = Stroke(1.dp.toPx())
        val reflection = Stroke(2.9.dp.toPx())
        onDrawBehind {
            clipPath(path) {
                drawPath(path, face)
                if (hdr != null && hdr.highlightsEnabled) {
                    val strength = hdr.headerEdge.fraction
                    if (strength > 0f) drawPath(path, sheen, alpha = strength, style = reflection)
                }
                drawPath(path, line, style = stroke)
            }
        }
    }.monetGlassHighlight(HdrSurface.Header, contour = shape)
}

/** The rim is part of the moving button, so no border is left behind when it lifts. */
internal fun Modifier.actionRim(primary: Boolean, dark: Boolean) = drawWithCache {
    if (size.isEmpty()) return@drawWithCache onDrawBehind {}
    val capsule = Capsule()
    val outline = Path().apply { addOutline(capsule.createOutline(size, layoutDirection, this@drawWithCache)) }
    // Keep both halves of a fine stroke inside the clip, including the flat spans.
    val width = .45.dp.toPx().coerceAtLeast(1f).coerceAtMost(size.minDimension * .5f)
    val rim = if (primary) outline else Path().apply {
        val inner = Size(size.width - width, size.height - width)
        addOutline(capsule.createOutline(inner, layoutDirection, this@drawWithCache))
        translate(Offset(width * .5f, width * .5f))
    }
    val stroke = Stroke(if (primary) 1.dp.toPx() else width)
    val shade = if (dark) Color.White.copy(alpha = .14f) else Color.Black.copy(alpha = .16f)
    val light = Brush.verticalGradient(
        0f to Color.White.copy(alpha = .50f), .045f to Color.White.copy(alpha = .10f),
        .12f to Color.Transparent, .88f to Color.Transparent,
        .955f to Color.White.copy(alpha = .08f), 1f to Color.White.copy(alpha = .42f),
    )
    onDrawWithContent {
        clipPath(outline) {
            drawPath(outline, light, alpha = if (primary) 1f else if (dark) .25f else .85f)
            if (primary) drawPath(outline, Color.Black.copy(alpha = .09f), style = stroke)
        }
        drawContent()
        // The moving reflection and HDR strip must not wash out the top and bottom edges.
        if (!primary) drawPath(rim, shade, style = stroke)
    }
}
