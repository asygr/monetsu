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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.monetcarlos.monetsu.manager.InterfaceSettings
import com.monetcarlos.monetsu.manager.MonetSUSettings
import java.util.WeakHashMap
import java.util.function.Consumer
import kotlin.math.ceil

private const val GLASS_HEADROOM = 1.55f
private const val BUTTON_HEADROOM = 1.08f
private const val SLIDER_HEADROOM = 1.24f
private const val OPTION_HEADROOM = 1.22f
private const val DARK_GLASS_HEADROOM = 1.25f
private const val DARK_GLINT_OPACITY = .50f
// Sheets suppress bright card backgrounds but still use the same thumb setting.
internal val LocalSliderHdr = staticCompositionLocalOf<GlassHdr?> { null }
internal val LocalGlassHdr = staticCompositionLocalOf<GlassHdr?> { null }

/** Only draw observers and the corresponding settings row follow a live drag. */
internal class HdrBrightness(private val key: String) {
    var percent by mutableIntStateOf(MonetSUSettings.DEFAULT_HDR_BRIGHTNESS)
        private set

    fun load(preferences: SharedPreferences) {
        preview(preferences.getInt(key, MonetSUSettings.DEFAULT_HDR_BRIGHTNESS))
    }

    fun preview(value: Int) {
        percent = value.coerceIn(0, 100)
    }

    fun save() {
        MonetSUSettings.getPreferences().edit().putInt(key, percent).apply()
    }
}

class GlassHdr(private val activity: Activity) {
    internal val buttons = HdrBrightness(MonetSUSettings.HDR_BUTTON_BRIGHTNESS)
    internal val dock = HdrBrightness(MonetSUSettings.HDR_DOCK_BRIGHTNESS)
    internal val highlightsEnabled: Boolean get() = glassOn.value
    private val headroom = mutableStateOf(false)
    private val glassOn = mutableStateOf(false)
    private val darkMode = mutableStateOf(false)
    private val sliderOn = mutableStateOf(false)
    private val optionOn = mutableStateOf(false)
    private val optionBackgrounds = WeakHashMap<Drawable, Unit>()
    internal val hasHeadroom: Boolean get() = headroom.value
    internal val canDraw: Boolean get() = glassOn.value && hasHeadroom
    internal val canDrawSliders: Boolean get() = sliderOn.value && hasHeadroom
    internal val canDrawOptions: Boolean get() = optionOn.value && hasHeadroom
    internal val glintOpacity: Float get() = if (darkMode.value) DARK_GLINT_OPACITY else .78f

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

/** Draw inside the actual transformed surface, including the moving navigation lens. */
@Composable
internal fun Modifier.monetGlassHighlight(button: Boolean = false, dragProgress: (() -> Float)? = null): Modifier {
    val hdr = LocalGlassHdr.current ?: return this
    if (Build.VERSION.SDK_INT < 34) return this
    return drawWithCache {
        if (!hdr.canDraw || size.minDimension <= 6.dp.toPx()) return@drawWithCache onDrawBehind {}
        val level = if (button) hdr.buttons else hdr.dock
        val glint = glassGlint(dragProgress != null, button).asImageBitmap()
        // The midpoint reproduces the previous material exactly. Only brighter button
        // settings need the wider, higher-gain rim. Never allocate a bitmap per move.
        val brightRim by lazy(LazyThreadSafetyMode.NONE) {
            glassGlint(refracted = false, button = false).asImageBitmap()
        }
        onDrawWithContent {
            drawContent()
            val strength = level.percent / MonetSUSettings.DEFAULT_HDR_BRIGHTNESS.toFloat()
            val lift = dragProgress?.invoke()?.coerceIn(0f, 1f) ?: 1f
            if (strength <= 0f || lift <= 0f) return@onDrawWithContent
            val opacity = lift * hdr.glintOpacity
            if (button) {
                drawImage(glint, alpha = opacity * .30f * strength.coerceAtMost(1f))
                if (strength > 1f) drawImage(brightRim, alpha = opacity * (strength - 1f))
            } else {
                val alpha = if (strength <= 1f) opacity * strength
                    else opacity + lift * .22f * (strength - 1f)
                drawImage(glint, alpha = alpha.coerceIn(0f, 1f))
            }
        }
    }
}

@RequiresApi(34)
private fun CacheDrawScope.glassGlint(refracted: Boolean, button: Boolean): Bitmap {
    val bitmap = Bitmap.createBitmap(ceil(size.width).toInt(), ceil(size.height).toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        // Fade to transparent white to avoid a dark interpolation fringe on the sides.
        val ramp = intArrayOf(Color.WHITE, 0x00FFFFFF, 0x00FFFFFF, Color.WHITE)
        val stops = floatArrayOf(0f, .32f, .68f, 1f)
        shader = if (refracted) LinearGradient(0f, 0f, size.width, 0f, ramp, stops, Shader.TileMode.CLAMP)
            else LinearGradient(0f, 0f, 0f, size.height, ramp, stops, Shader.TileMode.CLAMP)
    }
    // Overlap a broad, feathered reflection with a narrow core instead of outlining the edge.
    fun reflection(width: Float, opacity: Int) {
        paint.strokeWidth = width.dp.toPx()
        paint.alpha = opacity
        val inset = .28.dp.toPx() + paint.strokeWidth / 2
        val outline = com.kyant.shapes.Capsule().createOutline(
            Size(size.width - 2 * inset, size.height - 2 * inset), layoutDirection, this)
        val rim = Path().apply { addOutline(outline) }.asAndroidPath().apply { offset(inset, inset) }
        canvas.drawPath(rim, paint)
    }
    if (button) {
        // Avoid a second white outline over the normal glass rim on small buttons.
        reflection(1.8f, 40)
        reflection(.75f, 128)
    } else {
        reflection(3.6f, 32)
        reflection(2.1f, 61)
        reflection(if (refracted) 1.35f else .96f, if (refracted) 214 else 166)
    }
    bitmap.setGainmap(if (button) GlassGlintGainmap.button else GlassGlintGainmap.value)
    return bitmap
}

@RequiresApi(34)
private object GlassGlintGainmap {
    private val white = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
    val value = sdrGainmap(white, GLASS_HEADROOM)
    val button = sdrGainmap(white, BUTTON_HEADROOM)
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
