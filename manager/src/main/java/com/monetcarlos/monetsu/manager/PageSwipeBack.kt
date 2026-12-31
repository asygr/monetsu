package com.monetcarlos.monetsu.manager

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.core.GlasmioSwipeBackExclusionRegistry
import io.github.neoruaa.glasmio.core.LocalGlasmioSwipeBackExclusions
import io.github.neoruaa.glasmio.core.swipeBackExcluded
import kotlin.math.abs
import androidx.compose.ui.unit.LayoutDirection
import io.github.neoruaa.glasmio.scaffold.navigation.IosSwipeBackRelease

private class PageBounds {
    var coordinates: LayoutCoordinates? = null
}

/** Keep the detector stationary while the page under the finger translates. */
@Composable
internal fun PageSwipeBack(
    enabled: Boolean = true,
    motion: BackMotion? = null,
    activeExclusions: (() -> GlasmioSwipeBackExclusionRegistry)? = null,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val excluded = remember { GlasmioSwipeBackExclusionRegistry() }
    val bounds = remember { PageBounds() }
    val commit = rememberUpdatedState(onBack)
    val currentExclusions by rememberUpdatedState(activeExclusions)
    // Never start a second drag when Android owns a predictive edge gesture.
    val edges = WindowInsets.systemGestures
    val direction = LocalLayoutDirection.current
    // A nested detail page owns the whole hit region in the parent's registry.
    Box(Modifier.fillMaxSize().clipToBounds().swipeBackExcluded().onGloballyPositioned { bounds.coordinates = it }
        .pointerInput(enabled, motion, edges, direction) {
            if (!enabled) return@pointerInput
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (down.type != PointerType.Touch || motion?.isClosing == true) return@awaitEachGesture
                val coordinates = bounds.coordinates?.takeIf { it.isAttached } ?: return@awaitEachGesture
                val position = coordinates.localToWindow(down.position)
                if (position.x < edges.getLeft(this, direction) ||
                    position.x >= size.width - edges.getRight(this, direction)
                ) return@awaitEachGesture
                fun excludedHere() = excluded.hitTest(position) || currentExclusions?.invoke()?.hitTest(position) == true
                if (excludedHere()) return@awaitEachGesture
                val glasmio = motion?.usesGlasmioSlide == true
                val sign = if (glasmio && direction == LayoutDirection.Rtl) -1f else 1f
                val slop = if (glasmio) maxOf(viewConfiguration.touchSlop, 10.dp.toPx()) else viewConfiguration.touchSlop
                val width = size.width.coerceAtLeast(1).toFloat()
                val release = if (glasmio) IosSwipeBackRelease(width / density).apply {
                    sample(0f, down.uptimeMillis, 0f)
                } else null
                val velocity = VelocityTracker()
                velocity.addPosition(down.uptimeMillis, down.position)
                var dragging = false
                var complete = false
                try {
                    while (true) {
                        // Child controls and vertical lists get first refusal until
                        // direction is locked. Then cancel their pending click.
                        val event = awaitPointerEvent(if (dragging) PointerEventPass.Initial else PointerEventPass.Main)
                        val change = event.changes.singleOrNull() ?: break
                        if (change.id != down.id || change.isConsumed) break
                        val delta = change.position - down.position
                        velocity.addPosition(change.uptimeMillis, change.position)
                        if (!dragging) {
                            // A child may be remeasured while its thumb is lifted.
                            // Re-check the original down region before claiming the drag.
                            if (excludedHere()) break
                            if (!change.pressed || change.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis) break
                            if (delta.getDistance() < slop) continue
                            if (sign * delta.x <= abs(delta.y) * (if (glasmio) 1f else 1.4f)) break
                            dragging = true
                            motion?.beginGesture()
                        }
                        val released = change.changedToUp()
                        change.consume()
                        val distance = (sign * delta.x - slop).coerceAtLeast(0f)
                        motion?.seekGesture(distance / width)
                        release?.sample(motion?.progress ?: 0f, change.uptimeMillis, sign * velocity.calculateVelocity().x / width)
                        if (released) {
                            val speed = velocity.calculateVelocity().x
                            val fling = 700.dp.toPx()
                            complete = release?.shouldCommit(motion?.progress ?: 0f)
                                ?: (speed > -fling && (distance >= width * .3f ||
                                    (distance >= 48.dp.toPx() && speed > fling)))
                            break
                        }
                    }
                } finally {
                    if (complete) commit.value()
                    else if (dragging) motion?.handleOnBackCancelled()
                }
            }
        }) {
        CompositionLocalProvider(LocalGlasmioSwipeBackExclusions provides excluded, content = content)
    }
}
