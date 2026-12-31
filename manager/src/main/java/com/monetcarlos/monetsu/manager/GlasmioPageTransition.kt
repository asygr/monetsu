package com.monetcarlos.monetsu.manager

import android.app.Activity
import android.view.RoundedCorner
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.capsule.AbsoluteContinuousRoundedRectangle
import io.github.neoruaa.glasmio.glass.SkiaConvexShape
import io.github.neoruaa.glasmio.glass.createAnimatedBlurComposeRenderEffect
import io.github.neoruaa.glasmio.glass.navigationGlassDropShadow
import io.github.neoruaa.glasmio.scaffold.HeaderMotionDefaults
import java.lang.ref.WeakReference
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt

// Adapted from Glasmio 0.1.8 IosNavigationMotion, GlasmioNavDisplay and
// GlasmioNavigationScaffold (NEORUAA and contributors, Apache-2.0).
// Keep the existing Activity back stack, including predictive back cancellation.
internal const val PAGE_SLIDE_MS = 350
internal fun pageSlidePosition(fraction: Float): Float {
    if (fraction >= 1f) return 1f
    val t = 2.0 * PI / .30 * PAGE_SLIDE_MS * fraction.coerceAtLeast(0f) / 1000.0
    return (1.0 - (1.0 + t) * exp(-t)).toFloat()
}

internal fun pageParallax(width: Float, density: Float): Float =
    (width - (width / density * .7f).roundToInt() * density).roundToInt().toFloat()

// The preceding translucent Activity stays live. Share only the motion with
// the immediately covered window of the same task, never a bitmap of its UI.
private class PageWindow(activity: Activity) {
    val owner = WeakReference(activity)
    var cover by mutableStateOf<(() -> Float)?>(null)
}

private val windows = mutableListOf<PageWindow>()

@Composable
internal fun GlasmioWindowLayer(cover: (() -> Float)? = null, content: @Composable () -> Unit) {
    val activity = LocalActivity.current
    if (activity == null) return content()
    val current = remember(activity) { PageWindow(activity) }
    DisposableEffect(current, cover) {
        val previous = if (cover == null) null else windows.lastOrNull { candidate ->
            val owner = candidate.owner.get()
            owner != null && owner !== activity && !owner.isFinishing && !owner.isDestroyed &&
                owner.taskId == activity.taskId && owner.window.decorView.isAttachedToWindow
        }
        windows.add(current)
        previous?.cover = cover
        onDispose {
            windows.remove(current)
            if (previous != null && previous.cover === cover) previous.cover = null
        }
    }
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 1f else -1f
    // Keep the window registered across preference changes. While there is no
    // Glasmio page above it the host needs neither a layer nor a dim pass.
    val coverMotion = current.cover
    val backgroundMotion = if (coverMotion == null) Modifier else Modifier.graphicsLayer {
        val depth = coverMotion()
        translationX = sign * pageParallax(size.width, density) * depth
    }.drawWithContent {
        drawContent()
        val depth = coverMotion()
        if (depth > 0f) drawRect(Color.Black, alpha = .10f * depth)
    }
    Box(Modifier.fillMaxSize().then(backgroundMotion)) { content() }
}

internal class PageHeaderLayer(val button: GraphicsLayer, val progress: () -> Float) {
    var root: LayoutCoordinates? = null
    var anchor: LayoutCoordinates? = null
}

internal val LocalPageHeader = staticCompositionLocalOf<PageHeaderLayer?> { null }

// Keep the original measured hit target and semantics. During movement, paint
// the same button in window coordinates so the moving page cannot clip it.
internal fun Modifier.recordPageBack(header: PageHeaderLayer) = onPlaced {
    header.anchor = it
}.drawWithContent {
    if (header.progress() <= 0f) {
        drawContent()
    } else {
        val pad = 32.dp.roundToPx()
        header.button.record(size = IntSize(size.width.roundToInt() + 2 * pad, size.height.roundToInt() + 2 * pad)) {
            inset(pad.toFloat()) { this@drawWithContent.drawContent() }
        }
    }
}

private fun Modifier.paintPageBack(header: PageHeaderLayer) = drawWithContent {
    drawContent()
    val fraction = header.progress()
    if (fraction <= 0f || fraction >= 1f) return@drawWithContent
    val root = header.root?.takeIf { it.isAttached } ?: return@drawWithContent
    val anchor = header.anchor?.takeIf { it.isAttached } ?: return@drawWithContent
    val origin = root.localPositionOf(anchor, Offset.Zero)
    val pad = 32.dp.roundToPx()
    val button = header.button
    button.clip = true
    button.alpha = 1f - fraction
    button.scaleX = 1f + (HeaderMotionDefaults.MaterializeScale - 1f) * fraction
    button.scaleY = button.scaleX
    button.renderEffect = createAnimatedBlurComposeRenderEffect(HeaderMotionDefaults.BlurRadiusDp.dp.toPx() * fraction)
    translate(origin.x - pad, origin.y - pad) { drawLayer(button) }
}

@Composable
internal fun GlasmioSlidingPage(motion: BackMotion, animateEntry: Boolean, content: @Composable () -> Unit) {
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val entry = remember(motion) { Animatable(if (animateEntry) 1f else 0f) }
    LaunchedEffect(entry) {
        if (entry.value > 0f) entry.animateTo(0f, tween(PAGE_SLIDE_MS, easing = Easing(::pageSlidePosition)))
    }
    val displacement = remember(motion, entry) {
        { (entry.value * (1f - motion.progress) + motion.offset).coerceIn(0f, 1f) }
    }
    val moving by remember(displacement) { derivedStateOf { displacement() > 0f } }
    val insets = LocalView.current.rootWindowInsets
    val density = LocalDensity.current
    val shape = remember(insets, density) {
        with(density) {
            fun radius(corner: Int) = if (insets == null) 32.dp else (insets.getRoundedCorner(corner)?.radius ?: 0).toDp()
            AbsoluteContinuousRoundedRectangle(
                topLeft = radius(RoundedCorner.POSITION_TOP_LEFT), topRight = radius(RoundedCorner.POSITION_TOP_RIGHT),
                bottomRight = radius(RoundedCorner.POSITION_BOTTOM_RIGHT), bottomLeft = radius(RoundedCorner.POSITION_BOTTOM_LEFT),
            )
        }
    }
    val layer = rememberGraphicsLayer()
    val header = remember(layer, displacement) { PageHeaderLayer(layer, displacement) }
    val cover = remember(displacement) { { 1f - displacement() } }
    val nested = LocalPageHeader.current != null
    val page = @Composable {
        PageSwipeBack(motion = motion, onBack = motion::close) {
            Box(Modifier.fillMaxSize().paintPageBack(header)) {
                val edge = if (!moving) Modifier else Modifier.navigationGlassDropShadow(
                    shape = { shape }, cacheBlurResult = true, shadowRadius = 12.dp,
                    shadowOffsetY = (-3).dp, shadowAlpha = .04f,
                ).clip(SkiaConvexShape(shape))
                Box(Modifier.fillMaxSize().graphicsLayer {
                    translationX = sign * size.width * displacement()
                }.then(edge).onPlaced { header.root = it }.background(canvasColor())) {
                    CompositionLocalProvider(LocalPageHeader provides header, content = content)
                }
            }
        }
    }
    if (nested) page() else GlasmioWindowLayer(cover, page)
}
