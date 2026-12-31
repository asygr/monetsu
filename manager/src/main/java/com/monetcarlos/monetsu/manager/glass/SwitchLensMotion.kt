package com.monetcarlos.monetsu.manager.glass

import androidx.compose.ui.graphics.GraphicsLayerScope
import io.github.neoruaa.glasmio.ui.NavigationTabMotion
import kotlinx.coroutines.CoroutineScope

// The slider already uses Glasmio's NavigationTabMotion. Feed it the travel
// of the *thumb* in pixels so it computes acceleration and drift in points.
// The switch's original drag recognizer still owns the decision and haptics.
internal class SwitchLensMotion(
    scope: CoroutineScope,
    density: Float,
    initial: Float,
    travelDp: Float,
    widthDp: Float,
) {
    private val travel = travelDp * density
    private val width = widthDp * density
    private val motion = NavigationTabMotion(
        animationScope = scope, isTopBar = false, density = density,
        initialCenterPx = initial * travel, initialWidthPx = width, heightPx = 24f * density,
        dragCoordinateSpace = { null }, onDragStarted = {}, onDragStopped = { _, _ -> },
        onDragCancelled = {}, onDrag = { _, _ -> },
    )

    private var tracking = false
    var target = initial
        private set
    val value get() = motion.centerPx / travel
    val lift get() = motion.pressProgressState
    val scaleX get() = motion.scaleX
    val scaleY get() = motion.scaleY

    fun press() {
        tracking = true
        motion.press()
    }

    fun moveTo(position: Float) {
        target = position
        motion.moveTo(position * travel, width, tracking)
    }

    fun release() {
        tracking = false
        moveTo(target)
        motion.release()
    }

    fun drift(ltr: Boolean) = (if (ltr) 1f else -1f) * motion.flexOffsetPx * lift.value

    fun applyFlex(layer: GraphicsLayerScope, ltr: Boolean) {
        layer.scaleX = scaleX
        layer.scaleY = scaleY
        layer.translationX = drift(ltr)
    }
}
