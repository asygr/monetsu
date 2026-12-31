package com.monetcarlos.monetsu.manager

import android.content.SharedPreferences
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.monetcarlos.monetsu.manager.glass.HdrBrightness
import io.github.neoruaa.glasmio.core.swipeBackExcluded
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import com.monetcarlos.monetsu.manager.glass.normalGlassEffects
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.neoruaa.glasmio.core.LocalGlassAppearance
import io.github.neoruaa.glasmio.ui.GlasmioListRowText
import io.github.neoruaa.glasmio.ui.GlasmioSlider
import io.github.neoruaa.glasmio.ui.LocalSheetLensHost
import io.github.neoruaa.glasmio.ui.GlasmioSliderTrackConfiguration
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

internal data class InterfaceSettings(
    val glass: GlassAppearance = GlassAppearance(),
    val alwaysExpand: Boolean = true,
    val boldText: Boolean = false,
    val fps: Boolean = false,
    val classicHeader: Boolean = false,
) {
    companion object {
        const val DIFFUSION = "glass_diffusion"
        const val REDUCE = "reduce_transparency"
        const val BOLD_TEXT = "bold_text"
        const val EXPAND = "always_expand_dock"
        const val FPS = "show_fps"
        const val CLASSIC_HEADER = "classic_header"
        const val PREDICTIVE_BACK = "predictive_back"
        const val GLASMIO_BACK = "glasmio_back_animation"

        fun useGlasmioBack(prefs: SharedPreferences = MonetSUSettings.getPreferences()): Boolean =
            prefs.getBoolean(GLASMIO_BACK, true) && !useSystemBack(prefs)

        // This setting selects the cross-activity transition. In-app pages always
        // follow back progress when the system supplies it (Android 14+).
        fun useSystemBack(prefs: SharedPreferences = MonetSUSettings.getPreferences()): Boolean =
            Build.VERSION.SDK_INT >= 34 && prefs.getBoolean(PREDICTIVE_BACK, false)

        fun read(prefs: SharedPreferences) = InterfaceSettings(
            glass = GlassAppearance(
                reduceTransparency = prefs.getBoolean(REDUCE, false),
                glassDiffusion = prefs.getInt(DIFFUSION, 50).coerceIn(0, 100) / 100f,
            ),
            alwaysExpand = prefs.getBoolean(EXPAND, true),
            boldText = prefs.getBoolean(BOLD_TEXT, false),
            fps = prefs.getBoolean(FPS, false),
            classicHeader = prefs.getBoolean(CLASSIC_HEADER, false),
        )
    }
}

// The active window owns a draw-time preview. Only the final value goes to preferences.
internal val LocalGlassDiffusion = staticCompositionLocalOf { mutableFloatStateOf(.5f) }
internal val LocalInterfaceSettings = compositionLocalOf { InterfaceSettings() }

// Observe the drag in material consumers only. Updating the static theme
// would invalidate the entire screen, including the slider that owns the gesture.
@Composable
internal fun liveGlassAppearance(appearance: GlassAppearance): GlassAppearance {
    if (!normalGlassEffects || !appearance.usesBackdrop) return appearance
    val diffusion = LocalGlassDiffusion.current.floatValue
    return if (diffusion == appearance.resolvedGlassDiffusion) appearance
    else appearance.copy(glassDiffusion = diffusion)
}

@Composable
internal fun rememberInterfaceSettings(): InterfaceSettings {
    val prefs = MonetSUSettings.getPreferences()
    var settings by remember(prefs) { mutableStateOf(InterfaceSettings.read(prefs)) }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { store, key ->
            when (key) {
                null, InterfaceSettings.DIFFUSION, InterfaceSettings.REDUCE,
                InterfaceSettings.EXPAND, InterfaceSettings.BOLD_TEXT, InterfaceSettings.CLASSIC_HEADER, InterfaceSettings.FPS -> settings = InterfaceSettings.read(store)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return settings
}

// The system transition and the app transition cannot own one Activity at
// the same time. Preserve any explicit system choice until the user opts in.
@Composable
internal fun ReturnAnimationSetting() {
    val prefs = MonetSUSettings.getPreferences()
    var system by remember(prefs) { mutableStateOf(InterfaceSettings.useSystemBack(prefs)) }
    var checked by remember(prefs) { mutableStateOf(InterfaceSettings.useGlasmioBack(prefs)) }
    PreferenceSwitch(
        R.string.ms_glasmio_back,
        if (system) R.string.ms_glasmio_back_system else R.string.ms_glasmio_back_hint,
        checked,
    ) { value ->
        val edit = prefs.edit().putBoolean(InterfaceSettings.GLASMIO_BACK, value)
        if (value && system) {
            edit.putBoolean(InterfaceSettings.PREDICTIVE_BACK, false)
            system = false
        }
        edit.apply()
        checked = value
    }
}

@Composable
internal fun GlassDiffusionSetting() {
    val glass = LocalGlassAppearance.current
    val diffusion = LocalGlassDiffusion.current
    var preview by diffusion
    DisposableEffect(diffusion) {
        onDispose { diffusion.floatValue = glass.resolvedGlassDiffusion }
    }
    val title = stringResource(R.string.ms_liquid_glass)
    val labels = listOf(stringResource(R.string.ms_glass_clear), stringResource(R.string.ms_glass_default),
        stringResource(R.string.ms_glass_tinted))
    // Keep the slider node mounted as it crosses a detent. Publish the localized
    // tick description on the stable outer semantics node instead of swapping titles.
    val track = remember { GlasmioSliderTrackConfiguration(numberOfTicks = 3, allowsTickValuesOnly = false) }
    val percentLabel by remember(diffusion) { derivedStateOf { "${(preview * 100).roundToInt()}%" } }
    // Exclude the stable whole adjustment row, including the lifted thumb
    // and its wider touch target, before any horizontal drag starts.
    Column(Modifier.fillMaxWidth().swipeBackExcluded().graphicsLayer()
        .padding(horizontal = ListRowInset, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlasmioListRowText(title, Modifier.weight(1f), maxLines = 2)
            Box(Modifier.widthIn(min = 48.dp), contentAlignment = Alignment.CenterEnd) {
                Label(percentLabel, 14, muted())
            }
        }
        val finish = {
            // Live glass reads preview in its drawing pass. Persist only on release.
            val percent = (preview * 100).roundToInt()
            preview = percent / 100f
            MonetSUSettings.getPreferences().edit().putInt(InterfaceSettings.DIFFUSION, percent).apply()
        }
        val sliderModifier = Modifier.fillMaxWidth().swipeBackExcluded().semantics {
            contentDescription = title
            stateDescription = when (preview) {
                0f -> labels[0]
                .5f -> labels[1]
                1f -> labels[2]
                else -> percentLabel
            }
        }
        GlasmioSlider(
            value = preview, minimumTrackTintColor = sliderColor(),
            onValueChange = { preview = it }, onValueChangeFinished = finish,
            enabled = glass.usesBackdrop, trackConfiguration = track,
            modifier = sliderModifier,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach { Label(it, 12, muted()) }
        }
    }
}

@Composable
internal fun HdrBrightnessSetting(
    title: String,
    brightness: HdrBrightness,
    enabled: Boolean,
    onAdjusting: ((Boolean) -> Unit)? = null,
) {
    val percent = brightness.percent
    val label = "$percent%"
    val reset = stringResource(R.string.ms_hdr_reset)
    Column(Modifier.fillMaxWidth().swipeBackExcluded().graphicsLayer()
        .padding(horizontal = ListRowInset, vertical = 10.dp)) {
        // Reserve room for the localized reset action (e.g. Uyghur) without
        // squeezing the title into a narrow column at larger font scales.
        val measurer = rememberTextMeasurer()
        // A shrinking percent label must never reflow a long title under the finger.
        val percentStyle = TextStyle(fontSize = 14.sp, lineHeight = 19.sp, fontFeatureSettings = "tnum")
        val percentWidth = remember(measurer) {
            // Include proportional fallback fonts that have a particularly narrow '1'.
            listOf("100%", "88%", "99%").maxOf { measurer.measure(it, percentStyle, maxLines = 1).size.width }
        }
        val resetWidth = remember(measurer, reset) {
            measurer.measure(reset, TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium)).size.width
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = with(LocalDensity.current) {
                maxWidth < 188.sp.toDp() + 24.dp + resetWidth.toDp()
            }
            val titleColor = if (enabled) ink() else muted()
            Column {
                if (stacked) GlasmioListRowText(title, color = titleColor, maxLines = Int.MAX_VALUE)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!stacked) GlasmioListRowText(title, Modifier.weight(1f), maxLines = Int.MAX_VALUE, color = titleColor)
                    Box(
                        modifier = if (stacked) Modifier.weight(1f)
                            else Modifier.width(with(LocalDensity.current) { percentWidth.toDp() }),
                        contentAlignment = if (stacked) Alignment.CenterStart else Alignment.CenterEnd,
                    ) {
                        BasicText(label, style = percentStyle.copy(color = muted()), maxLines = 1)
                    }
                    MonetButton(
                        onClick = {
                            brightness.reset()
                            onAdjusting?.invoke(false)
                        },
                        modifier = Modifier.semantics { contentDescription = "$reset $title" },
                        tone = ButtonTone.Secondary, size = GlasmioButtonSize.Medium, enabled = enabled,
                    ) { Label(reset, 14, if (enabled) accent() else muted(), FontWeight.Medium, lines = 1) }
                }
            }
        }
        // This row has room for the expanded lens. Keep the same renderer through
        // release instead of moving the thumb between two differently lit layers.
        CompositionLocalProvider(LocalSheetLensHost provides null) {
            GlasmioSlider(
                value = brightness.fraction,
                onValueChange = {
                    brightness.preview(it)
                    onAdjusting?.invoke(true)
                },
                onValueChangeFinished = {
                    brightness.save()
                    onAdjusting?.invoke(false)
                },
                enabled = enabled,
                thumbTintColor = if (enabled) Color.Unspecified else Color.White,
                minimumTrackTintColor = if (enabled) sliderColor() else muted().copy(alpha = .5f),
                modifier = Modifier.fillMaxWidth().swipeBackExcluded().semantics {
                    contentDescription = title
                    stateDescription = label
                },
            )
        }
    }
}

/** Measure frames actually drawn by this window, without driving a continuous render loop. */
@Composable
internal fun BoxScope.FrameCounter() {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    var fps by remember(activity) { mutableIntStateOf(0) }
    LaunchedEffect(activity) {
        activity.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var frames = 0
            var start = SystemClock.elapsedRealtime()
            val listener = Window.OnFrameMetricsAvailableListener { _, _, dropped -> frames += dropped + 1 }
            activity.window.addOnFrameMetricsAvailableListener(listener, Handler(Looper.getMainLooper()))
            try {
                while (isActive) {
                    delay(1000)
                    val now = SystemClock.elapsedRealtime()
                    fps = (frames * 1000f / (now - start).coerceAtLeast(1)).roundToInt()
                    frames = 0
                    start = now
                }
            } finally {
                activity.window.removeOnFrameMetricsAvailableListener(listener)
            }
        }
    }
    BasicText("$fps FPS", Modifier.align(Alignment.TopCenter).statusBarsPadding()
        .background(Color.Black.copy(alpha = .72f), RoundedCornerShape(8.dp))
        .padding(horizontal = 8.dp, vertical = 1.dp),
        style = TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium))
}
