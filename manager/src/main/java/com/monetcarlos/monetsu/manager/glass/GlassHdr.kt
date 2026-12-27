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
import android.graphics.drawable.Drawable
import android.graphics.Shader
import android.os.Build
import android.view.Display
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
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
    internal val dock = HdrBrightness(MonetSUSettings.HDR_DOCK_BRIGHTNESS, MonetSUSettings.DEFAULT_HDR_DOCK_BRIGHTNESS)
    internal val highlightsEnabled: Boolean get() = glassOn.value
    private val headroom = mutableStateOf(false)
    private val glassOn = mutableStateOf(false)
    private val darkMode = mutableStateOf(false)
    private val sliderOn = mutableStateOf(false)
    private val optionOn = mutableStateOf(false)
    private val optionBackgrounds = WeakHashMap<Drawable, Unit>()
    internal val hasHeadroom: Boolean get() = headroom.value
    internal val optionBackgroundsEnabled: Boolean get() = optionOn.value
    internal val canDrawSliders: Boolean get() = sliderOn.value && hasHeadroom
    internal val canDrawOptions: Boolean get() = optionOn.value && hasHeadroom
    internal val glintOpacity: Float get() = if (darkMode.value) DARK_GLINT_OPACITY else 1f

    internal fun trackOptionBackground(background: Drawable) {
        optionBackgrounds[background] = Unit
    }

    private fun invalidateOptionBackgrounds() {
        optionBackgrounds.keys.forEach { it.invalidateSelf() }
    }

    private fun setHeadroom(available: Boolean) {
        if (headroom.value == available) return
        headroom.value = available
        if (optionOn.value) invalidateOptionBackgrounds()
    }

    private var observedDisplay: Display? = null
    private val listener = Consumer<Display> { display ->
        if (display.displayId == observedDisplay?.displayId) {
            setHeadroom(display.hdrSdrRatio > 1.01f)
        }
    }

    fun supported(): Boolean = Build.VERSION.SDK_INT >= 34 && activity.display?.isHdr == true

    fun applyPreferences() {
        val preferences = MonetSUSettings.getPreferences()
        buttons.load(preferences)
        dock.load(preferences)
        // Seed exactly once, including a fresh installation. A later dock change must
        // never become the header default when the activity next resumes.
        if (!preferences.contains(MonetSUSettings.HDR_HEADER_BRIGHTNESS)) {
            preferences.edit().putInt(MonetSUSettings.HDR_HEADER_BRIGHTNESS, dock.percent).apply()
        }
        header.load(preferences)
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
        val display = activity.display
        val window = activity.window
        val useHdr = (glassEnabled || optionsEnabled || slidersEnabled) && supported()
        val wasHdr = window.colorMode == ActivityInfo.COLOR_MODE_HDR
        if (useHdr != wasHdr) {
            window.colorMode = if (useHdr) ActivityInfo.COLOR_MODE_HDR else ActivityInfo.COLOR_MODE_DEFAULT
        }
        if (Build.VERSION.SDK_INT >= 35) {
            val requested = when {
                !useHdr -> 0f
                !glassEnabled -> if (slidersEnabled) SLIDER_HEADROOM else OPTION_HEADROOM
                darkMode.value -> DARK_GLASS_HEADROOM
                else -> GLASS_HEADROOM
            }
            if (window.desiredHdrHeadroom != requested) window.setDesiredHdrHeadroom(requested)
        }
        if (Build.VERSION.SDK_INT >= 34 && useHdr && display != null) {
            if (display.isHdrSdrRatioAvailable) {
                if (observedDisplay?.displayId != display.displayId) {
                    stop()
                    display.registerHdrSdrRatioChangedListener(activity.mainExecutor, listener)
                    observedDisplay = display
                }
                setHeadroom(display.hdrSdrRatio > 1.01f)
            } else {
                stop()
                // Some HDR displays leave the ratio calculation entirely to the compositor.
                setHeadroom(true)
            }
        } else {
            stop()
        }
    }

    fun stop() {
        if (Build.VERSION.SDK_INT >= 34) observedDisplay?.unregisterHdrSdrRatioChangedListener(listener)
        observedDisplay = null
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
    return drawWithCache {
        if (!hdr.highlightsEnabled || size.minDimension <= 6.dp.toPx()) return@drawWithCache onDrawBehind {}
        // The joined toolbar owns one highlight, including the neck between two controls.
        val shape = contour?.invoke() ?: com.kyant.shapes.Capsule()
        val clip = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
        val bounds = Rect(0, 0, ceil(size.width).toInt(), ceil(size.height).toInt())
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        val strip = if (dragProgress == null) GlassGlintGainmap.face else GlassGlintGainmap.lens
        onDrawBehind {
            // Read the level at draw time. Never change the window headroom during a drag.
            val lift = dragProgress?.invoke()?.coerceIn(0f, 1f) ?: 1f
            val levelFraction = level.fraction
            val strength = if (surface == HdrSurface.Button) levelFraction * levelFraction else levelFraction
            // A display with no available headroom still shows the SDR part of the reflection.
            val opacity = if (hdr.hasHeadroom) hdr.glintOpacity else hdr.glintOpacity * .60f
            paint.alpha = (255f * lift * strength * opacity).roundToInt()
            if (paint.alpha > 0) clipPath(clip) {
                drawIntoCanvas { it.nativeCanvas.drawBitmap(strip, null, bounds, paint) }
            }
        }
    }
}

@RequiresApi(34)
private object GlassGlintGainmap {
    private val white = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
    // A narrow core and broad, low-opacity falloff stay visible on a white card.
    // Reuse two small strips at every size, including while the control deforms.
    private fun glint(horizontal: Boolean): Bitmap {
        val width = if (horizontal) 256 else 1
        val height = if (horizontal) 1 else 256
        val ramp = intArrayOf(0xE6FFFFFF.toInt(), 0x70FFFFFF, 0x36FFFFFF, 0x1CFFFFFF,
            0x1CFFFFFF, 0x36FFFFFF, 0x70FFFFFF, 0xE6FFFFFF.toInt())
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
    val face = glint(horizontal = false)
    val lens = glint(horizontal = true)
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
            val opacity = 1f - lift().coerceIn(0f, 1f)
            if (opacity > 0f) clipPath(outline) {
                paint.alpha = (opacity * 156f).toInt()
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
