// MIT applies to the separately bundled LumaGlass libraries. MonetSU integration
// remains part of the Apache-2.0 application.
package com.monetcarlos.monetsu.manager.glass

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.monetcarlos.monetsu.manager.DockTab
import io.github.neoruaa.glasmio.core.LocalGlassAppearance

// Never resolve or load renderer classes on Android 12/12L. Only the gated
// implementation file imports the API-33-only LumaGlass symbols.
internal val LocalKesuReferenceScene = staticCompositionLocalOf<Any?> { null }
@ChecksSdkIntAtLeast(api = 33)
@Composable private fun lumaAllowed() = Build.VERSION.SDK_INT >= 33 &&
    GlassCompatibility.lumaRendererAllowed && LocalGlassAppearance.current.usesRefraction

@Composable internal fun rememberKesuReferenceScene(): Any? =
    if (lumaAllowed()) rememberKesuSceneApi33() else null

@Composable internal fun Modifier.kesuReferenceSource(scene: Any?): Modifier =
    if (scene != null && lumaAllowed()) kesuReferenceSourceApi33(scene) else this

@Composable internal fun KesuReferenceDock(
    tab: Int, tabs: List<DockTab>, choose: (Int) -> Unit, modifier: Modifier,
): Boolean = lumaAllowed() && KesuReferenceDockApi33(tab, tabs, choose, modifier)

@Composable internal fun KesuReferencePanel(surface: Color, content: @Composable () -> Unit) {
    if (lumaAllowed()) KesuReferencePanelApi33(surface, content) else content()
}

@Composable internal fun KesuReferenceSwitch(
    checked: Boolean, title: String, pendingChecked: Boolean?, change: (Boolean) -> Unit,
): Boolean = lumaAllowed() && KesuReferenceSwitchApi33(checked, title, pendingChecked, change)

@Composable internal fun KesuReferenceSlider(
    value: Float, enabled: Boolean, modifier: Modifier, change: (Float) -> Unit, finished: () -> Unit,
): Boolean = lumaAllowed() && KesuReferenceSliderApi33(value, enabled, modifier, change, finished)
