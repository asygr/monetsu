package com.monetcarlos.monetsu.manager

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.vibrancy
import com.kyant.shapes.RoundedRectangle

private val dialogRadius = 28.dp
internal val classicDialogShape = RoundedRectangle(dialogRadius)

@Composable
internal fun Modifier.classicDialogGlass(backdrop: Backdrop? = null, windowBlur: Boolean = false): Modifier {
    val dark = isSystemInDarkTheme()
    val tint = paper().copy(alpha = if (dark) .89f else .84f)
    val side = Color.White.copy(alpha = if (dark) .08f else .06f)
    val rim = Brush.verticalGradient(
        0f to Color.White.copy(alpha = if (dark) .52f else .96f),
        .18f to side,
        .82f to side,
        1f to Color.White.copy(alpha = if (dark) .45f else .86f),
    )
    val surface = if (backdrop != null) {
        Modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { classicDialogShape },
            effects = {
                vibrancy()
                blur(32.dp.toPx())
            },
            highlight = { null },
            // The outer rounded layer owns clipping; a separate backdrop shadow
            // can briefly expose its rectangular offscreen buffer while fading.
            shadow = { null },
            onDrawSurface = { drawRect(tint) },
        )
    } else {
        Modifier.background(if (windowBlur) tint else paper())
    }
    // Clip the backdrop, rim, HDR bitmap and descendants as one surface.
    // Clipping only the plain-background branch leaves the glass branch's
    // offscreen render target unmasked during the first animation frames.
    return clip(classicDialogShape).then(surface).border(1.dp, rim, classicDialogShape)
}
