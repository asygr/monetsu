package com.monetcarlos.monetsu.manager

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex

/**
 * A collapsing action must not clip its enlarged pressed pill, including
 * during the fade. The default size transition clips, and the usual alpha
 * layer can also clip offscreen content when alpha is less than one. Animate
 * layout without a clip and modulate draw alpha without an offscreen layer.
 * The next sibling moves normally; the exiting pill fades above it.
 */
@Composable
internal fun UnclippedActionVisibility(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.fillMaxWidth().zIndex(1f),
        enter = expandVertically(tween(230), expandFrom = Alignment.Top, clip = false),
        exit = shrinkVertically(tween(230), shrinkTowards = Alignment.Top, clip = false),
    ) {
        val opacity by transition.animateFloat(
            transitionSpec = { tween(if (targetState == EnterExitState.Visible) 180 else 150) },
            label = "unclipped-action-opacity",
        ) { if (it == EnterExitState.Visible) 1f else 0f }
        Box(Modifier.fillMaxWidth().graphicsLayer {
            alpha = opacity
            clip = false
            compositingStrategy = CompositingStrategy.ModulateAlpha
        }) { content() }
    }
}
