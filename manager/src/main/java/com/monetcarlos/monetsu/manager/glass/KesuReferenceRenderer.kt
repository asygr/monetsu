package com.monetcarlos.monetsu.manager.glass

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.monetcarlos.monetsu.manager.paper
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import com.monetcarlos.monetsu.manager.AccentPreference
import com.monetcarlos.monetsu.manager.accent
import dev.lumaglass.uikit.UISwitch
import dev.lumaglass.uikit.UISlider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.stringResource
import com.monetcarlos.monetsu.manager.DockTab
import com.monetcarlos.monetsu.manager.Glyph
import com.monetcarlos.monetsu.manager.LocalGlassDiffusion
import com.monetcarlos.monetsu.manager.glass.xavier.glassEdge
import com.monetcarlos.monetsu.manager.glass.xavier.glassReflection
import dev.lumaglass.ContinuousCapsuleShape
import dev.lumaglass.GlassBackdrop
import dev.lumaglass.LocalTabBarEdge
import dev.lumaglass.glassSource
import dev.lumaglass.rememberGlassBackdrop
import dev.lumaglass.uikit.UITab
import dev.lumaglass.uikit.UITabBar
import dev.lumaglass.uikit.UITabBarColors
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.LocalGlassAppearance
import io.github.neoruaa.glasmio.core.swipeBackExcluded

// Use the actual tab-bar renderer Kesu 1.3.4 calls in its MainTabs.kt,
// including the patched Clock profile and separate platter/rim capture.
@RequiresApi(33)
@Composable internal fun rememberKesuSceneApi33(): Any? = rememberGlassBackdrop()

@RequiresApi(33)
@Composable internal fun Modifier.kesuReferenceSourceApi33(scene: Any?): Modifier {
    val backdrop = scene as? GlassBackdrop ?: return this
    return glassSource(backdrop)
}

@RequiresApi(33)
@Composable internal fun KesuReferenceDockApi33(
    tab: Int, tabs: List<DockTab>, choose: (Int) -> Unit, modifier: Modifier,
): Boolean {
    val source = LocalKesuReferenceScene.current as? GlassBackdrop ?: return false
    if (!useKesuNormalGlass || !LocalGlassAppearance.current.usesRefraction) return false
    val selected = tabs.indexOfFirst { it.page == tab }
    if (selected !in tabs.indices) return false
    val dark = GlasmioTheme.colors.isDark
    val diffusion = LocalGlassDiffusion.current.floatValue.coerceIn(0f, 1f)
    val items = tabs.map { item ->
        UITab(stringResource(item.label)) { tint -> Glyph(item.icon, tint, 23) }
    }
    val rim = Modifier.clip(ContinuousCapsuleShape)
        .glassReflection(ContinuousCapsuleShape) { 1f }
        .glassEdge(light = !dark, shape = ContinuousCapsuleShape)
    val standard = UITabBarColors.standard(dark)
    val colors = if (AccentPreference.Interface.color != null) standard.copy(selectedIcon = accent(), selectedTitle = accent()) else standard
    CompositionLocalProvider(LocalTabBarEdge provides rim) {
        UITabBar(
            backdrop = source, items = items, selectedIndex = selected,
            onSelect = { index -> tabs.getOrNull(index)?.let { if (it.page != tab) choose(it.page) } },
            colors = colors, modifier = modifier.swipeBackExcluded(),
            dark = dark, tint = diffusion,
        )
    }
    return true
}

private val LocalKesuReferenceControl = staticCompositionLocalOf<GlassBackdrop?> { null }

// glassSource records into its own GraphicsLayer before drawing that layer.
// Clip only the source's presentation, not the recorded layer: the renderer can
// sample the material, while the actual parent (including translucent dialogs)
// remains the sole visible background. No rectangular paper wash or extra GPU
// saveLayer; never clip the sibling switch or slider.
private fun Modifier.captureOnly() = drawWithContent {
    clipRect(left = 0f, top = 0f, right = 0f, bottom = 0f) {
        this@drawWithContent.drawContent()
    }
}

@RequiresApi(33)
@Composable internal fun KesuReferencePanelApi33(surface: Color, content: @Composable () -> Unit) {
    if (Build.VERSION.SDK_INT < 33 || !useKesuNormalGlass ||
        !LocalGlassAppearance.current.usesRefraction) {
        content()
        return
    }
    val panel = rememberGlassBackdrop()
    // Exactly the Kesu ControlPanel rule: record only the base fill, then
    // lay moving controls on top. Do not capture their own glyphs/geometry.
    Box(Modifier.fillMaxWidth()) {
        Box(Modifier.matchParentSize().captureOnly().glassSource(panel).background(surface))
        CompositionLocalProvider(LocalKesuReferenceControl provides panel) { content() }
    }
}

/** The pinned local UIKit patch calls this for both switch and slider tracks,
 * so the existing user-selected track color is preserved. */
internal object KesuTrackBridge {
    private fun color(dark: Boolean): Color = AccentPreference.Tracks.color
        ?: if (dark) Color(0xFF30D158) else Color(0xFF34C759)
    @JvmStatic fun argb(dark: Boolean): Long = color(dark).toArgb().toLong() and 0xffffffffL
    @JvmStatic fun packed(dark: Boolean): Long = color(dark).value.toLong()
}

@RequiresApi(33)
@Composable internal fun KesuReferenceSwitchApi33(
    checked: Boolean, title: String, pendingChecked: Boolean?, change: (Boolean) -> Unit,
): Boolean {
    if (!useKesuNormalGlass || Build.VERSION.SDK_INT < 33 ||
        !LocalGlassAppearance.current.usesRefraction) return false
    val inherited = LocalKesuReferenceControl.current
    val view = LocalView.current
    // Kesu UISwitch clears its own drag preview on release and reads the
    // external checked value. No local optimistic state for service/grants.
    val render: @Composable (GlassBackdrop) -> Unit = { source ->
        UISwitch(source, pendingChecked ?: checked, { next ->
            if (pendingChecked == null && next != checked) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                change(next)
            }
        }, modifier = Modifier.swipeBackExcluded().semantics { contentDescription = title },
            dark = GlasmioTheme.colors.isDark, enabled = pendingChecked == null)
    }
    if (inherited != null) render(inherited) else {
        // Dialog/un-grouped switches get their own stationary material source.
        val panel = rememberGlassBackdrop()
        val base = paper()
        Box {
            Box(Modifier.matchParentSize().captureOnly().glassSource(panel).background(base))
            render(panel)
        }
    }
    return true
}

@RequiresApi(33)
@Composable internal fun KesuReferenceSliderApi33(
    value: Float, enabled: Boolean, modifier: Modifier, change: (Float) -> Unit,
    finished: () -> Unit,
): Boolean {
    val source = LocalKesuReferenceControl.current ?: return false
    if (!useKesuNormalGlass || !LocalGlassAppearance.current.usesRefraction) return false
    val update by rememberUpdatedState(change)
    val onFinished by rememberUpdatedState(finished)
    var holding by remember { mutableStateOf(false) }
    var lastStop by remember { mutableStateOf(KesuDiffusionDetents.stop(value)) }
    val view = LocalView.current
    val currentValue by rememberUpdatedState(value)
    // Observe only, never consume LumaGlass's pointer stream. Preserve the
    // existing preview-on-drag, persist-on-release behavior; talkback/keyboard
    // changes outside touch commit immediately.
    val observation = Modifier.pointerInput(Unit) {
        awaitPointerEventScope {
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val pressed = event.changes.any { it.pressed }
                    if (holding && !pressed) {
                        holding = false
                        onFinished()
                    } else if (pressed && !holding) {
                        lastStop = KesuDiffusionDetents.stop(currentValue)
                        holding = true
                    }
                }
            } finally {
                if (holding) {
                    holding = false
                    onFinished()
                }
            }
        }
    }
    UISlider(source, value, { next ->
        val snapped = KesuDiffusionDetents.snap(next)
        val stop = KesuDiffusionDetents.stop(snapped)
        if (stop != null && stop != lastStop) {
            val tick = if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_TICK
                else HapticFeedbackConstants.CLOCK_TICK
            if (!view.performHapticFeedback(tick) && tick != HapticFeedbackConstants.CLOCK_TICK)
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
        lastStop = stop
        update(snapped)
        if (!holding) onFinished()
    }, modifier = modifier.then(observation).swipeBackExcluded(),
        dark = GlasmioTheme.colors.isDark, enabled = enabled)
    return true
}
