package com.monetcarlos.monetsu.manager.glass

import android.app.Activity
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Gainmap
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.graphics.Shader
import android.os.Build
import android.view.Display
import android.view.ViewTreeObserver
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.monetcarlos.monetsu.manager.InterfaceSettings
import com.monetcarlos.monetsu.manager.MonetSUSettings
import java.util.WeakHashMap
import java.util.function.Consumer
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val GLASS_HEADROOM = 1.55f
private const val SLIDER_HEADROOM = 1.24f
private const val OPTION_HEADROOM = 1.22f
private const val DARK_GLASS_HEADROOM = 1.25f
private const val DARK_GLINT_OPACITY = .50f
// Sheets suppress bright card backgrounds but still use the same thumb setting.
internal val LocalSliderHdr = staticCompositionLocalOf<GlassHdr?> { null }
internal val LocalGlassHdr = staticCompositionLocalOf<GlassHdr?> { null }

/** Only draw observers and the corresponding settings row follow a live drag. */
internal class HdrBrightness(private val key: String, private val defaultPercent: Int) {
    // Keep the optical animation and the slider at the same subpixel position on release.
    var fraction by mutableFloatStateOf(defaultPercent / 100f)
        private set
    val percent: Int get() = (fraction * 100f).roundToInt()

    fun load(preferences: SharedPreferences) {
        preview(preferences.getInt(key, defaultPercent) / 100f)
    }

    fun reset() {
        preview(defaultPercent / 100f)
        save()
    }

    fun preview(value: Float) {
        fraction = value.coerceIn(0f, 1f)
    }

    fun save() {
        MonetSUSettings.getPreferences().edit().putInt(key, percent).apply()
    }
}

class GlassHdr(private val activity: Activity) {
    internal val buttons = HdrBrightness(MonetSUSettings.HDR_BUTTON_BRIGHTNESS, MonetSUSettings.DEFAULT_HDR_BUTTON_BRIGHTNESS)
    internal val header = HdrBrightness(MonetSUSettings.HDR_HEADER_BRIGHTNESS, MonetSUSettings.DEFAULT_HDR_HEADER_BRIGHTNESS)
    internal val headerEdge = HdrBrightness(MonetSUSettings.HDR_HEADER_EDGE_BRIGHTNESS, MonetSUSettings.DEFAULT_HDR_HEADER_EDGE_BRIGHTNESS)
    internal val slider = HdrBrightness(MonetSUSettings.HDR_SLIDER_BRIGHTNESS, MonetSUSettings.DEFAULT_HDR_SLIDER_BRIGHTNESS)
    internal val dock = HdrBrightness(MonetSUSettings.HDR_DOCK_BRIGHTNESS, MonetSUSettings.DEFAULT_HDR_DOCK_BRIGHTNESS)
    internal val highlightsEnabled: Boolean get() = glassOn.value
    // A recreated surface can report the same ratio as the old one. Allow
    // explicit invalidation of the gain-map draws without rebuilding the page.
    private val headroom = mutableStateOf(false, neverEqualPolicy())
    private val glassOn = mutableStateOf(false)
    private val darkMode = mutableStateOf(false)
    private val sliderOn = mutableStateOf(false)
    private val optionOn = mutableStateOf(false)
    private val optionBackgrounds = WeakHashMap<Drawable, Unit>()
    internal val hasHeadroom: Boolean get() = headroom.value
    internal val optionBackgroundsEnabled: Boolean get() = optionOn.value
    internal val slidersEnabled: Boolean get() = sliderOn.value
    internal val canDrawSliders: Boolean get() = slidersEnabled && hasHeadroom
    internal val canDrawOptions: Boolean get() = optionOn.value && hasHeadroom
    internal val glintOpacity: Float get() = if (darkMode.value) DARK_GLINT_OPACITY else 1f

    internal fun trackOptionBackground(background: Drawable) {
        optionBackgrounds[background] = Unit
    }

    private fun invalidateOptionBackgrounds() {
        optionBackgrounds.keys.forEach { it.invalidateSelf() }
    }

    private fun setHeadroom(available: Boolean, redraw: Boolean = false) {
        if (!redraw && headroom.value == available) return
        headroom.value = available
        if (optionOn.value) invalidateOptionBackgrounds()
    }

    private var observedDisplay: Display? = null
    private var watching = false
    private val listener = Consumer<Display> { display ->
        if (Build.VERSION.SDK_INT >= 34 && display === observedDisplay) {
            val available = display.hdrSdrRatio > 1.01f
            setHeadroom(available)
            // The ratio may dip and recover without crossing the SDR threshold.
            // Re-record the cached layers once when the display settles.
            refreshAfterTransition()
        }
    }
    private val focusListener = ViewTreeObserver.OnWindowFocusChangeListener { focused ->
        if (focused) refreshAfterTransition()
    }
    private val recheck = Runnable {
        if (watching && !activity.isDestroyed) syncWindow(redraw = true)
    }

    // Focus and the HDR ratio can settle after onResume, especially after
    // unlocking or removing an offscreen dialog layer. Coalesce the rechecks.
    internal fun refreshAfterTransition() {
        if (!watching) return
        activity.window.decorView.run {
            removeCallbacks(recheck)
            postOnAnimationDelayed(recheck, 320L)
        }
    }

    // Device-specific SDR glass safety path. Keep preferences intact so other
    // devices (or a future driver fix) retain the existing HDR settings.
    fun supported(): Boolean = !GlassCompatibility.vendorCompositorRisk &&
        Build.VERSION.SDK_INT >= 34 && activity.display?.isHdr == true

    fun applyPreferences() {
        val preferences = MonetSUSettings.getPreferences()
        buttons.load(preferences)
        dock.load(preferences)
        header.load(preferences)
        headerEdge.load(preferences)
        slider.load(preferences)
        val glassEnabled = !preferences.getBoolean(InterfaceSettings.REDUCE, false) &&
            preferences.getBoolean(MonetSUSettings.GLASS_HDR_HIGHLIGHTS, true)
        darkMode.value = (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val optionsEnabled = !darkMode.value &&
            preferences.getBoolean(MonetSUSettings.HDR_OPTION_BACKGROUNDS, MonetSUSettings.DEFAULT_HDR_OPTION_BACKGROUNDS)
        val slidersEnabled = preferences.getBoolean(MonetSUSettings.HDR_SLIDERS, MonetSUSettings.DEFAULT_HDR_SLIDERS)
        sliderOn.value = slidersEnabled
        glassOn.value = glassEnabled
        if (optionOn.value != optionsEnabled) {
            optionOn.value = optionsEnabled
            invalidateOptionBackgrounds()
        }
        if (Build.VERSION.SDK_INT >= 34 && (glassEnabled || optionsEnabled || slidersEnabled)) {
            if (!watching) {
                activity.window.decorView.viewTreeObserver.addOnWindowFocusChangeListener(focusListener)
                watching = true
            }
            refreshAfterTransition()
        } else stop()
        syncWindow()
    }

    private fun syncWindow(redraw: Boolean = false) {
        val display = activity.display
        val window = activity.window
        val useHdr = watching && supported()
        val wasHdr = window.colorMode == ActivityInfo.COLOR_MODE_HDR
        if (useHdr != wasHdr) {
            window.colorMode = if (useHdr) ActivityInfo.COLOR_MODE_HDR else ActivityInfo.COLOR_MODE_DEFAULT
        }
        if (Build.VERSION.SDK_INT >= 35) {
            val requested = when {
                !useHdr -> 0f
                !highlightsEnabled -> if (slidersEnabled) SLIDER_HEADROOM else OPTION_HEADROOM
                darkMode.value -> DARK_GLASS_HEADROOM
                else -> GLASS_HEADROOM
            }
            if (window.desiredHdrHeadroom != requested) window.setDesiredHdrHeadroom(requested)
        }
        if (Build.VERSION.SDK_INT < 34 || !useHdr || display == null) {
            detachDisplay()
            setHeadroom(false)
            return
        }
        val reportsRatio = display.isHdrSdrRatioAvailable
        if (observedDisplay !== display || !reportsRatio) detachDisplay()
        if (observedDisplay == null && reportsRatio) {
            try {
                display.registerHdrSdrRatioChangedListener(activity.mainExecutor, listener)
                observedDisplay = display
            } catch (_: IllegalStateException) {
                // The ratio became unavailable between the query and registration.
                if (!redraw) refreshAfterTransition()
            }
        }
        // Some displays let the compositor handle HDR without reporting a ratio.
        setHeadroom(!reportsRatio || display.hdrSdrRatio > 1.01f, redraw)
    }

    private fun detachDisplay() {
        if (Build.VERSION.SDK_INT >= 34) observedDisplay?.unregisterHdrSdrRatioChangedListener(listener)
        observedDisplay = null
    }

    fun stop() {
        if (watching) {
            watching = false
            activity.window.decorView.run {
                removeCallbacks(recheck)
                viewTreeObserver.removeOnWindowFocusChangeListener(focusListener)
            }
        }
        detachDisplay()
        setHeadroom(false)
    }
}

internal enum class HdrSurface { Button, Header, Dock }

/** Draw inside the actual transformed surface, including the moving navigation lens. */
@Composable
internal fun Modifier.monetGlassHighlight(
    surface: HdrSurface = HdrSurface.Dock,
    contour: (() -> Shape)? = null,
    dragProgress: (() -> Float)? = null,
): Modifier {
    val hdr = LocalGlassHdr.current ?: return this
    if (Build.VERSION.SDK_INT < 34) return this
    val level = when (surface) {
        HdrSurface.Button -> hdr.buttons
        HdrSurface.Header -> hdr.header
        HdrSurface.Dock -> hdr.dock
    }
    if (GlassCompatibility.vendorCompositorRisk) {
        // Preserve a moving highlight as an ordinary shaped SDR gradient.
        // Never record a Gainmap bitmap or additive highlight on the risky GPU.
        return drawWithCache {
            if (!hdr.highlightsEnabled || size.minDimension <= 6.dp.toPx()) return@drawWithCache onDrawBehind {}
            val shape = contour?.invoke() ?: com.kyant.shapes.Capsule()
            val outline = shape.createOutline(size, layoutDirection, this)
            val path = Path().apply { addOutline(outline) }
            val white = androidx.compose.ui.graphics.Color.White
            val brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                0f to white.copy(alpha = .36f), .20f to white.copy(alpha = .06f),
                .50f to white.copy(alpha = .015f), .80f to white.copy(alpha = .06f),
                1f to white.copy(alpha = .32f),
            )
            onDrawBehind {
                val lift = dragProgress?.invoke()?.coerceIn(0f, 1f) ?: 1f
                val fraction = level.fraction
                val alpha = lift * (if (surface == HdrSurface.Button) fraction * fraction else fraction)
                if (alpha > 0f) drawPath(path, brush, alpha = alpha.coerceIn(0f, 1f))
            }
        }
    }
    return drawWithCache {
        if (!hdr.highlightsEnabled || size.minDimension <= 6.dp.toPx()) return@drawWithCache onDrawBehind {}
        // The joined toolbar owns one highlight, including the neck between two controls.
        val shape = contour?.invoke() ?: com.kyant.shapes.Capsule()
        // Leave the anti-aliased rim to the button material. The brightest
        // texels of the gain map otherwise spill over both curved shoulders.
        val inset = if (surface == HdrSurface.Button) .65.dp.toPx() else 0f
        val face = Size(size.width - 2f * inset, size.height - 2f * inset)
        val clip = Path().apply {
            addOutline(shape.createOutline(face, layoutDirection, this@drawWithCache))
            if (inset > 0f) translate(Offset(inset, inset))
        }
        // Contact surfaces include extra space for dragging. Anchor both light
        // profiles to the moving outline, otherwise the brightest pixels miss it.
        val bounds = if (surface == HdrSurface.Header) {
            val region = clip.getBounds()
            RectF(region.left, region.top, region.right, region.bottom)
        } else RectF(0f, 0f, size.width, size.height)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        val strip = when {
            surface == HdrSurface.Header -> GlassGlintGainmap.header
            dragProgress != null -> GlassGlintGainmap.lens
            else -> GlassGlintGainmap.face
        }
        onDrawBehind {
            // Read the level at draw time. Never change the window headroom during a drag.
            val lift = dragProgress?.invoke()?.coerceIn(0f, 1f) ?: 1f
            val levelFraction = level.fraction
            val strength = if (surface == HdrSurface.Button) levelFraction * levelFraction else levelFraction
            // A display with no available headroom still shows the SDR part of the reflection.
            val opacity = if (hdr.hasHeadroom) hdr.glintOpacity else hdr.glintOpacity * .60f
            val alpha = (255f * lift * strength * opacity).roundToInt()
            val edgeAlpha = if (surface == HdrSurface.Header)
                (255f * opacity * hdr.headerEdge.fraction).roundToInt() else 0
            if (alpha > 0 || edgeAlpha > 0) clipPath(clip) {
                drawIntoCanvas { canvas ->
                    if (alpha > 0) {
                        paint.alpha = alpha
                        canvas.nativeCanvas.drawBitmap(strip, null, bounds, paint)
                    }
                    if (edgeAlpha > 0) {
                        paint.alpha = edgeAlpha
                        canvas.nativeCanvas.drawBitmap(GlassGlintGainmap.headerEdge, null, bounds, paint)
                    }
                }
            }
        }
    }
}

@RequiresApi(34)
private object GlassGlintGainmap {
    private val white = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
    // A narrow core and broad, low-opacity falloff stay visible on a white card.
    // Cache small gain maps. Dragging only changes the paint opacity.
    private fun glint(horizontal: Boolean, edge: Int, shoulder: Int, inner: Int, center: Int): Bitmap {
        val width = if (horizontal) 256 else 1
        val height = if (horizontal) 1 else 256
        val ramp = intArrayOf(edge, shoulder, inner, center, center, inner, shoulder, edge)
        for (i in ramp.indices) ramp[i] = Color.argb(ramp[i], 255, 255, 255)
        val stops = floatArrayOf(0f, .045f, .14f, .36f, .64f, .86f, .955f, 1f)
        val paint = Paint().apply {
            shader = LinearGradient(0f, 0f, (width - 1).toFloat(), (height - 1).toFloat(),
                ramp, stops, Shader.TileMode.CLAMP)
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            Canvas(this).drawPaint(paint)
            setGainmap(sdrGainmap(white, GLASS_HEADROOM))
        }
    }
    val face = glint(false, 230, 112, 54, 28)
    val lens = glint(true, 230, 112, 54, 28)
    val header = glint(false, 0, 6, 32, 58)
    val headerEdge = glint(false, 230, 112, 22, 0)
    val slider = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
        eraseColor(Color.WHITE)
        setGainmap(sdrGainmap(white, SLIDER_HEADROOM))
    }
}

/** Brighten only the white resting fill. Leave the lifted, refracting lens completely clear. */
@Composable
internal fun Modifier.hdrSliderFill(lift: () -> Float = { 0f }): Modifier {
    val hdr = LocalSliderHdr.current ?: return this
    if (Build.VERSION.SDK_INT < 34) return this
    return drawWithCache {
        if (!hdr.canDrawSliders || size.isEmpty()) return@drawWithCache onDrawBehind {}
        val outline = Path().apply { addOutline(com.kyant.shapes.Capsule().createOutline(size, layoutDirection, this@drawWithCache)) }
        val bounds = Rect(0, 0, ceil(size.width).toInt(), ceil(size.height).toInt())
        val paint = Paint()
        onDrawWithContent {
            drawContent()
            val opacity = hdr.slider.fraction * (1f - lift().coerceIn(0f, 1f))
            if (opacity > 0f) clipPath(outline) {
                paint.alpha = (opacity * 255f).roundToInt()
                drawIntoCanvas {
                    if (it.nativeCanvas.isHardwareAccelerated) {
                        it.nativeCanvas.drawBitmap(GlassGlintGainmap.slider, null, bounds, paint)
                    }
                }
            }
        }
    }
}

internal fun Modifier.hdrOptionFill(hdr: GlassHdr?): Modifier = drawWithCache {
    if (Build.VERSION.SDK_INT < 34 || hdr?.canDrawOptions != true) return@drawWithCache onDrawBehind {}
    val bounds = Rect(0, 0, ceil(size.width).toInt(), ceil(size.height).toInt())
    val paint = Paint().apply { alpha = 126 }
    onDrawBehind {
        drawIntoCanvas { canvas ->
            if (canvas.nativeCanvas.isHardwareAccelerated) HdrOptionFill.draw(canvas.nativeCanvas, bounds, paint)
        }
    }
}

@RequiresApi(34)
internal object HdrOptionFill {
    // A constant gain keeps every row equally bright regardless of the group height.
    private val fill = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
        eraseColor(Color.WHITE)
        val gain = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
        setGainmap(sdrGainmap(gain, OPTION_HEADROOM))
    }

    fun draw(canvas: Canvas, bounds: Rect, paint: Paint) {
        canvas.drawBitmap(fill, null, bounds, paint)
    }
}

@RequiresApi(34)
private fun sdrGainmap(gain: Bitmap, ratio: Float) = Gainmap(gain).apply {
    setRatioMin(1f, 1f, 1f)
    setRatioMax(ratio, ratio, ratio)
    setGamma(1f, 1f, 1f)
    setEpsilonSdr(0f, 0f, 0f)
    setEpsilonHdr(0f, 0f, 0f)
    setMinDisplayRatioForHdrTransition(1f)
    setDisplayRatioForFullHdr(ratio)
}
