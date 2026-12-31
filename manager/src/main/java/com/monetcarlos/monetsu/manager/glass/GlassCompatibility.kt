package com.monetcarlos.monetsu.manager.glass

import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.exp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import com.monetcarlos.monetsu.manager.glass.xavier.outerGlassShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule
import com.monetcarlos.monetsu.manager.MonetSUSettings
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.neoruaa.glasmio.glass.render.Backdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.lens
import com.monetcarlos.monetsu.manager.asKyantSource

internal object GlassCompatibility {
    // Device-specific override. Deliberately excluded from portable settings backups.
    private const val KEY = "glass_compatibility"
    private const val LAST_RESULT = "glass_last_probe"
    private val preferences = MonetSUSettings.getPreferences()

    // OriginOS readback can look correct even when the visible result is black.
    // Keep the optical safety decision independent from classic/normal layout.
    private val profile = GlassDeviceProfile(
        Build.VERSION.SDK_INT, Build.MANUFACTURER, Build.BRAND, Build.MODEL, Build.SOC_MODEL,
        useUpstreamOnVivo = true,
    )
    val useUpstreamOnVivo: Boolean get() = profile.upstreamVivoActive
    // Keep the installed user's explicit mode. Old automatic probe results
    // must not force the previous vendor renderer back on.
    private const val preferenceKey = KEY
    // A manual rescue switch (or a confirmed startup crash) still restores
    // vendor-specific safe composition; normal mode keeps it disabled.
    val vendorCompositorRisk: Boolean
        get() = profile.vendorCompositorRisk || (useUpstreamOnVivo && enabled && profile.sdk >= 33)
    val stableVendorFamily: Boolean
        get() = profile.stableVendorFamily || (useUpstreamOnVivo && enabled)
    val legacyDock: Boolean get() = profile.useLegacyDock(enabled)
    val kesuNormal: Boolean get() = profile.useKesuNormal(enabled)

    private fun lastProbeFailed() = preferences.getBoolean(LAST_RESULT, false)

    private fun readOpticsRisk() = profile.stableOptics(lastProbeFailed())

    var needsStableOptics by mutableStateOf(readOpticsRisk())
        private set

    private fun automaticDefault() = profile.automaticLayout(lastProbeFailed())

    var enabled by mutableStateOf(
        profile.compatibilityLayout(if (preferences.contains(preferenceKey)) preferences.getBoolean(preferenceKey, false) else null,
            lastProbeFailed()),
    )
        private set
    var automatic by mutableStateOf(!preferences.contains(preferenceKey))
        private set
    var probePending by mutableStateOf(profile.shouldProbe(automatic))
        private set

    fun update(value: Boolean) {
        preferences.edit().putBoolean(preferenceKey, value).apply()
        automatic = false
        probePending = false
        enabled = value
    }

    fun restoreAuto() {
        preferences.edit().remove(preferenceKey).apply()
        automatic = true
        enabled = automaticDefault()
        probePending = profile.shouldProbe(automatic)
    }

    fun completeProbe(failed: Boolean?) {
        if (!automatic || !probePending) return
        probePending = false
        val prior = lastProbeFailed()
        val next = profile.acceptProbe(prior, failed, automatic, pending = true)
        if (failed != null && (!preferences.contains(LAST_RESULT) || next != prior)) {
            preferences.edit().putBoolean(LAST_RESULT, next).apply()
        }
        needsStableOptics = readOpticsRisk()
        enabled = automaticDefault()
        android.util.Log.i("GlassProbe", "Auto compatibility=$enabled, stable optics=$needsStableOptics, vendor risk=$vendorCompositorRisk")
    }
}

internal val useGlassCompatibility: Boolean get() = GlassCompatibility.enabled
internal val upstreamVivoNormal: Boolean get() = GlassCompatibility.useUpstreamOnVivo && !useGlassCompatibility
// Motion and live controls are shared by all brands. Keep the X300-specific
// white correction and saved compatibility override scoped to their device.
internal val normalGlassEffects: Boolean
    get() = !useGlassCompatibility && !GlassCompatibility.needsStableOptics
internal val kyantGlassEffects: Boolean
    get() = useGlassCompatibility && !GlassCompatibility.needsStableOptics
internal val useKesuNormalGlass: Boolean get() = GlassCompatibility.kesuNormal

internal val useStableOptics: Boolean
    get() = GlassCompatibility.needsStableOptics || useGlassCompatibility

internal fun DrawScope.drawLensBase(dark: Boolean) {
    drawRoundRect(
        if (dark) Color(0xFF323238) else Color(0xFFF2F2F6),
        cornerRadius = CornerRadius(size.minDimension / 2),
    )
}

// Glasmio's native lens already supplies the resting shadow. Match its 1dp
// offset and 14% opacity on the single-sample and non-refractive paths.
// Keep the shadow outside the capsule so the lifted rail remains transparent.
private val sliderShadow = Shadow(
    radius = 8.dp, offset = DpOffset(0.dp, 1.dp), color = Color.Black.copy(alpha = .14f),
)

internal fun Modifier.sliderOutlineShadow(appearance: GlassAppearance, lift: () -> Float): Modifier {
    if (!useStableOptics && appearance.usesRefraction) return this
    val liftedShadow = useXavierGlass && appearance.usesRefraction
    // OriginOS can mis-composite inverse-clipped hardware shadow textures. Draw
    // positive, non-overlapping capsule strokes around the face instead.
    if (GlassCompatibility.vendorCompositorRisk) return drawWithCache {
        val spread = 6.dp.toPx()
        val band = (spread / 16f).coerceAtLeast(.5f)
        val rings = (spread / band).toInt().coerceAtLeast(1)
        val radius = size.minDimension / 2f
        val offsets = (0 until rings).map { i ->
            val d = (i + .5f) * band
            d to (.08f * exp(-4.2f * (d / spread) * (d / spread)))
        }
        onDrawWithContent {
            val intensity = if (liftedShadow) 1f - .30f * lift().coerceIn(0f, 1f) else 1f
            for ((d, alpha) in offsets) {
                drawRoundRect(Color.Black, topLeft = Offset(-d, -d),
                    size = Size(size.width + 2f * d, size.height + 2f * d),
                    cornerRadius = CornerRadius(radius + d), alpha = alpha * intensity,
                    style = Stroke(band))
            }
            drawContent()
        }
    }
    return outerGlassShadow(GlassCapsule, sliderShadow) {
        // The pressed glass adds a lower, directional shadow as it rises.
        if (liftedShadow) 1f - .30f * lift().coerceIn(0f, 1f) else 1f
    }
}

// Sample only the actual switch or slider track. The solid backing remains
// present while the moving track recording is being attached or released.
internal fun Modifier.compatControlThumb(
    track: Backdrop,
    dark: Boolean,
    tint: Color,
    lift: () -> Float,
): Modifier = drawPlainBackdrop(
    backdrop = track.asKyantSource(),
    shape = { Capsule() },
    effects = {
        val held = lift().coerceIn(0f, 1f)
        // Non-dispersive refraction of the track only, no custom blend pass.
        if (kyantGlassEffects) lens(size.minDimension * .42f * held, size.minDimension * .19f * held, depthEffect = true)
        else lens(5.dp.toPx() * held, 10.dp.toPx() * held, depthEffect = true)
    },
    onDrawBehind = {
        if (kyantGlassEffects) drawRoundRect(
            if (dark) Color(0xFF232229) else Color.White, cornerRadius = CornerRadius(size.minDimension / 2),
        ) else drawLensBase(dark)
    },
    onDrawSurface = {
        val held = lift().coerceIn(0f, 1f)
        drawRect(tint, alpha = 1f - .91f * held)
        val r = CornerRadius(size.minDimension / 2)
        drawRoundRect(Color.Black, cornerRadius = r, alpha = .11f + .07f * held, style = Stroke(1.dp.toPx()))
        if (held > 0f) {
            drawRoundRect(Color.White, cornerRadius = r, alpha = .60f * held, style = Stroke(.48.dp.toPx()))
        }
    },
)
