package com.monetcarlos.monetsu.manager

import androidx.compose.animation.core.Animatable
import io.github.neoruaa.glasmio.ui.IosAlertMotion
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer

internal const val DIALOG_ENTRANCE_MS = IosAlertMotion.DurationMillis
internal const val DIALOG_EXIT_MS = 230
// A sheet travels its entire height. Give its first visible frames more of the
// travel interval than the short scale-in used by a centered alert.
internal val sheetEntranceEasing = CubicBezierEasing(.25f, .46f, .27f, 1f)
internal val dialogExitEasing = CubicBezierEasing(.28f, 0f, .64f, 1f)
internal val LocalDialogVisibility = staticCompositionLocalOf<State<Float>?> { null }

/** Keep the window and its sampled page alive until the panel and dim layer have left together. */
@Composable
internal fun AnimatedGlassDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    sheet: Boolean = false,
    content: @Composable (visibility: State<Float>, close: () -> Unit) -> Unit,
) {
    val dismiss by rememberUpdatedState(onDismissRequest)
    val visibility = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }
    val close = remember { { closing = true } }
    Dialog(onDismissRequest = close, properties = properties) {
        LaunchedEffect(closing) {
            if (closing) {
                visibility.animateTo(0f, tween(DIALOG_EXIT_MS, easing = dialogExitEasing))
                dismiss()
            } else {
                visibility.animateTo(1f, tween(DIALOG_ENTRANCE_MS,
                    easing = if (sheet) sheetEntranceEasing else IosAlertMotion.Timing))
            }
        }
        val state = visibility.asState()
        CompositionLocalProvider(LocalDialogVisibility provides state) {
            Box(Modifier.blockWhileClosing { closing }) { content(state, close) }
        }
    }
}

internal fun Modifier.blockWhileClosing(closing: () -> Boolean) = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (closing()) event.changes.forEach { it.consume() }
        }
    }
}

internal fun GraphicsLayerScope.applyDialogEntrance(visibility: Float) {
    // Keep the actual animated compositing layer rounded, not just its child
    // background. This mask also applies during alpha/scale and predictive back.
    shape = dialogShape
    clip = true
    val remaining = 1f - visibility
    translationY = 0f
    scaleX = 1f + (IosAlertMotion.InitialScale - 1f) * remaining
    scaleY = scaleX
    alpha = visibility
}

@Composable
internal fun rememberDialogEntrance(): State<Float> {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(entrance) {
        entrance.animateTo(1f, tween(DIALOG_ENTRANCE_MS, easing = IosAlertMotion.Timing))
    }
    return entrance.asState()
}

internal fun Modifier.dialogEntrance(entrance: State<Float>): Modifier = graphicsLayer {
    applyDialogEntrance(entrance.value)
}
