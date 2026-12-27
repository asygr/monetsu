/*
 * Glasmio Button and IconButton host bindings (v0.1.7, Apache License 2.0).
 * MonetSU retains its original labels, icons, callbacks and authorization flow.
 */
package com.monetcarlos.monetsu.manager.glass

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.monetcarlos.monetsu.manager.glass.glasmio.*

/** Glasmio's shared GlassSurface host: native spring lift + dual glow + material tint. */
@Composable
private fun Modifier.glasmioButtonSurface(
    backdrop: Backdrop,
    dark: Boolean,
    shape: Shape,
    enabled: Boolean,
    interactive: Boolean,
    prominentTint: Color?,
    regularTint: Color?,
): Modifier {
    val scope = rememberCoroutineScope()
    val press = remember(scope) { GlasmioPressFeedback(scope) }
    val canPress = enabled && interactive
    return then(if (canPress) press.gestureModifier else Modifier)
        .drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                regularGlass(dark, if (canPress) press.pressProgress else 0f)
                if (prominentTint != null) glasmioProminentTint(prominentTint, dark)
                if (canPress) glasmioPressEffect(press, dark, prominentTint)
            },
            highlight = { regularGlassHighlight },
            shadow = { regularGlassShadow(dark) },
            layerBlock = if (canPress) ({
                applyGlassDragScale(
                    pressProgress = press.pressProgress,
                    offset = press.offset,
                    nativeButtonLift = true,
                    allowPressOvershoot = true,
                )
            }) else null,
            onDrawSurface = {
                if (!GlasmioRuntime.available) {
                    drawGlassSurface(shape, prominentTint ?: regularTint ?: regularGlassFallback(dark))
                }
            },
        )
}

@Composable
internal fun LiquidIconButton(
    backdrop: Backdrop,
    label: String,
    darkGlass: Boolean,
    onClick: () -> Unit,
    hdrIntensity: Float = 1f,
    hdrForeground: Boolean = false,
    icon: @Composable () -> Unit,
) {
    // Glasmio IconButton uses a 44dp circular material without the previous inset Kesu rim.
    Box(
        Modifier.size(44.dp)
            .semantics { contentDescription = label }
            .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
            .glasmioButtonSurface(backdrop, darkGlass, CircleShape, true, true, null, null)
            .hdrGlassHighlight(LocalGlassHdr.current, intensity = hdrIntensity, foreground = hdrForeground),
        contentAlignment = Alignment.Center,
    ) { icon() }
}

@Composable
fun LiquidButton(
    onClick: () -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    isInteractive: Boolean = true,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    castShadow: Boolean = true,
    contentPadding: Dp = 16.dp,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val prominent = if (enabled && (castShadow || surfaceColor == Color(0xFFD63C35) || tint.isSpecified)) {
        if (tint.isSpecified) tint else surfaceColor.takeIf { it.isSpecified }
    } else null
    Row(
        modifier
            .height(50.dp)
            .clickable(interactionSource = null, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .glasmioButtonSurface(backdrop, dark, GlassCapsule, enabled, isInteractive,
                prominent, surfaceColor.takeIf { it.isSpecified })
            .padding(horizontal = contentPadding.coerceAtLeast(12.dp)),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
