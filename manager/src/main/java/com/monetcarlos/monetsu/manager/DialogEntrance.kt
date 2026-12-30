package com.monetcarlos.monetsu.manager

import androidx.compose.animation.core.Animatable
import io.github.neoruaa.glasmio.ui.IosAlertMotion
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.CubicBezierEasing
import android.view.Window
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer

internal const val DIALOG_ENTRANCE_MS = IosAlertMotion.DurationMillis
internal const val DIALOG_EXIT_MS = 230
internal val dialogExitEasing = CubicBezierEasing(.28f, 0f, .64f, 1f)
internal val LocalDialogVisibility = staticCompositionLocalOf<State<Float>?> { null }

/** Keep the window and its sampled page alive until the panel and dim layer have left together. */
@Composable
internal fun AnimatedGlassDialog(
    onDismissRequest: () -> Unit,
    content: @Composable (visibility: State<Float>, close: () -> Unit) -> Unit,
) {
    val dismiss by rememberUpdatedState(onDismissRequest)
    val visibility = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }
    val close = remember { { closing = true } }
    Dialog(onDismissRequest = close,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        LaunchedEffect(closing) {
            if (closing) {
                visibility.animateTo(0f, tween(DIALOG_EXIT_MS, easing = dialogExitEasing))
                dismiss()
            } else {
                visibility.animateTo(1f, tween(DIALOG_ENTRANCE_MS,
                    easing = IosAlertMotion.Timing))
            }
        }
        val state = visibility.asState()
        CompositionLocalProvider(LocalDialogVisibility provides state) {
            CenteredDialogHost(closing = { closing }, dismiss = close, dim = { state.value }) {
                Box(Modifier.dialogFrame().consumePanelTaps()) { content(state, close) }
            }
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
    // Cache the content in panel coordinates during movement. The alpha and
    // transform can then change without reapplying the blur to the whole panel.
    compositingStrategy = if (visibility < 1f) CompositingStrategy.Offscreen else CompositingStrategy.Auto
    val remaining = 1f - visibility
    translationY = 0f
    scaleX = 1f + .065f * remaining
    scaleY = scaleX
    alpha = visibility
}

/** A floating authorization Activity keeps its platform window (and obscured-touch
 * protection). Only its own card and dim animate, using the same timing as in-app alerts.
 * The caller delivers the authorization result immediately, exactly once. */
@Composable
internal fun AnimatedPermissionPanel(
    window: Window,
    closing: Boolean,
    onClosed: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val visibility = remember { Animatable(0f) }
    val latestClosing = rememberUpdatedState(closing)
    val latestClosed = rememberUpdatedState(onClosed)
    LaunchedEffect(closing) {
        if (closing) {
            visibility.animateTo(0f, tween(DIALOG_EXIT_MS, easing = dialogExitEasing))
            latestClosed.value()
        } else {
            visibility.animateTo(1f, tween(DIALOG_ENTRANCE_MS, easing = IosAlertMotion.Timing))
        }
    }
    val state = visibility.asState()
    CompositionLocalProvider(LocalDialogVisibility provides state) {
        GlassDialogPanel(
            Modifier.blockWhileClosing { latestClosing.value }.dialogEntrance(state),
            dialogWindow = window,
            content = content,
        )
    }
}

internal fun Modifier.dialogEntrance(entrance: State<Float>): Modifier = graphicsLayer {
    applyDialogEntrance(entrance.value)
}
