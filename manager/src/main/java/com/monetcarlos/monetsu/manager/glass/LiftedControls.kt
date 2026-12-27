package com.monetcarlos.monetsu.manager.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.monetcarlos.monetsu.manager.LocalDialogFooter
import io.github.neoruaa.glasmio.ui.ControlLensOverlayHost
import io.github.neoruaa.glasmio.ui.LocalSheetLensHost
import io.github.neoruaa.glasmio.ui.rememberSheetControlLensOverlay
import kotlin.math.roundToInt

/** The same Glasmio overlay hosts switches, segments and sliders above the scrolling content. */
@Composable
internal fun LiftedControlHost(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val view = LocalView.current
    val host = remember(view) { ControlLensOverlayHost(view) }
    Box(modifier) {
        CompositionLocalProvider(LocalSheetLensHost provides host) { content() }
        with(host) { Render() }
    }
}

/** Keep hit testing in the original row. Only the pressed visual escapes its ancestors' clips. */
@Composable
internal fun Modifier.liftPressedButton(progress: State<Float>): Modifier {
    // A fixed footer has no scroll clip. Keep its feedback inside the moving, fading sheet.
    if (LocalDialogFooter.current) return this
    val overlay = rememberSheetControlLensOverlay() ?: return this
    val lifted by remember(progress) { derivedStateOf { progress.value > .001f } }
    val layer = rememberGraphicsLayer()
    overlay.Attach(active = { lifted }) {
        Box(Modifier.fillMaxSize().drawBehind {
            val margin = 48.dp.roundToPx().toFloat()
            translate(-margin, -margin) { drawLayer(layer) }
        })
    }
    return then(overlay.anchorModifier).drawWithContent {
        if (!lifted) {
            drawContent()
        } else {
            val margin = 48.dp.roundToPx()
            layer.record(size = IntSize(size.width.roundToInt() + 2 * margin, size.height.roundToInt() + 2 * margin)) {
                inset(margin.toFloat()) { this@drawWithContent.drawContent() }
            }
        }
    }
}
