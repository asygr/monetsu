/*
 * Copyright 2025 Kyant.
 * From AndroidLiquidGlass 1.0.6, licensed under Apache License 2.0.
 * https://github.com/Kyant0/AndroidLiquidGlass/tree/1.0.6/catalog
 * Adapted package and app integration are part of Super Monet.
 */
package com.monetcarlos.monetsu.manager.glass

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.shadow.Shadow
import com.kyant.backdrop.shadow.InnerShadow
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs

private const val EDGE_TRAVEL = .22f

@Composable
fun LiquidToggle(
    selected: () -> Boolean,
    onSelect: (Boolean) -> Unit,
    background: Color,
    modifier: Modifier = Modifier,
    optimistic: Boolean = true,
) {
    val isLightTheme = !isSystemInDarkTheme()
    val kyantPreview = kyantGlassEffects
    val accentColor = com.monetcarlos.monetsu.manager.trackColor()
    val trackColor =
        if (isLightTheme) Color(0xFF787878).copy(0.2f)
        else Color(0xFF787880).copy(0.36f)

    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val dragWidth = with(density) { 20f.dp.toPx() }
    val animationScope = rememberCoroutineScope()
    var didDrag by remember { mutableStateOf(false) }
    var fraction by remember { mutableFloatStateOf(if (selected()) 1f else 0f) }
    var dragFraction by remember { mutableFloatStateOf(fraction) }
    val dampedDragAnimation = remember(animationScope, dragWidth, isLtr, optimistic, kyantPreview) {
        DampedDragAnimation(
            animationScope = animationScope,
            initialValue = fraction,
            valueRange = -EDGE_TRAVEL..(1f + EDGE_TRAVEL),
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = 1.5f,
            onDragStarted = {
                didDrag = false
                dragFraction = value.coerceIn(0f, 1f)
            },
            onDragStopped = {
                val target = if (didDrag) dragFraction >= .5f else !selected()
                val visibleSelection = if (optimistic) target else selected()
                fraction = if (visibleSelection) 1f else 0f
                didDrag = false
                onSelect(target)
            },
            onDragCancelled = {
                didDrag = false
                fraction = if (selected()) 1f else 0f
            },
            onDrag = { _, dragAmount ->
                if (!didDrag) {
                    didDrag = dragAmount.x != 0f
                }
                val delta = (if (isLtr) dragAmount.x else -dragAmount.x) / dragWidth
                dragFraction = (dragFraction + delta).coerceIn(-1f, 2f)
                val endpoint = dragFraction.coerceIn(0f, 1f)
                val excess = dragFraction - endpoint
                // Keep the state within the track while allowing the lens to yield at each end.
                fraction = endpoint + EDGE_TRAVEL * excess / (EDGE_TRAVEL + abs(excess))
            }
        ).apply {
            if (kyantPreview) switchMotion = SwitchLensMotion(animationScope, density.density, fraction, 20f, 40f)
        }
    }
    LaunchedEffect(dampedDragAnimation) {
        snapshotFlow { fraction }
            .collectLatest { fraction ->
                dampedDragAnimation.updateValue(fraction)
            }
    }
    LaunchedEffect(selected) {
        snapshotFlow { selected() }
            .collectLatest { isSelected ->
                val target = if (isSelected) 1f else 0f
                if (target != fraction) {
                    fraction = target
                    dampedDragAnimation.animateToValue(target)
                }
            }
    }

    val trackBackdrop = rememberLayerBackdrop()
    val motion = dampedDragAnimation.switchMotion
    val horizontalScale = {
        if (motion != null) (1f + .43f * motion.lift.value) * motion.scaleX
        else dampedDragAnimation.horizontalScale(50f).coerceAtMost(1.3f)
    }

    Box(
        modifier.height(44.dp).then(dampedDragAnimation.modifier),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .layerBackdrop(trackBackdrop)
                .drawBehind {
                    val progress = dampedDragAnimation.value.coerceIn(0f, 1f)
                    drawCapsuleSurface(lerp(trackColor, accentColor, progress))
                }
                .size(64f.dp, 28f.dp)
        )

        Box(
            Modifier
                .graphicsLayer {
                    placeSwitchThumb(dampedDragAnimation.value, dampedDragAnimation.pressProgress,
                        horizontalScale(), 64.dp.roundToPx(), isLtr)
                    if (motion != null) translationX += motion.drift(isLtr)
                }
                .semantics {
                    role = Role.Switch
                }
                .hdrSliderFill { dampedDragAnimation.pressProgress }
                .drawBackdrop(
                    // Track only. Keep an opaque base outside the sampled layer
                    // so a missing recording cannot expose black during lift.
                    backdrop = rememberBackdrop(trackBackdrop) { drawTrack ->
                        val lift = dampedDragAnimation.pressProgress.coerceIn(0f, 1f)
                        // The layer is magnified as the thumb lifts. Leave the edges
                        // clear so the original track can bend inside the lens.
                        if (kyantPreview && lift > 0f) {
                            scale(lerp(1f, .76f, lift), lerp(1f, .74f, lift)) { drawTrack() }
                        } else if (lift > 0f) scale(lerp(2f / 3f, .75f, lift), .75f * lift) {
                            drawTrack()
                        }
                    },
                    shape = { GlassCapsule },
                    effects = {
                        val lift = dampedDragAnimation.pressProgress.coerceIn(0f, 1f)
                        if (kyantPreview) lens(7.dp.toPx() * lift, 6.dp.toPx() * lift, depthEffect = true)
                        else lens(5.dp.toPx() * lift, 10.dp.toPx() * lift, depthEffect = true)
                    },
                    highlight = null,
                    innerShadow = {
                        if (motion != null) InnerShadow(radius = 6.dp, alpha = .68f * motion.lift.value.coerceIn(0f, 1f))
                        else null
                    },
                    shadow = { Shadow(radius = 4.dp, color = Color.Black.copy(alpha = .08f)) },
                    onDrawBehind = { drawCapsuleSurface(background) },
                    layerBlock = {
                        scaleX = horizontalScale()
                        scaleY = if (motion != null) (1f + .56f * motion.lift.value) * motion.scaleY
                        else dampedDragAnimation.verticalScale(50f).coerceAtMost(1.65f)
                    },
                    onDrawSurface = {
                        val progress = dampedDragAnimation.pressProgress
                        drawCapsuleSurface(Color.White.copy(alpha = 1f - .91f * progress.coerceIn(0f, 1f)))
                    },
                    onDrawFront = {
                        drawGlassEdge(GlassCapsule, .5f + .45f * dampedDragAnimation.pressProgress)
                    }
                )
                .size(40f.dp, 24f.dp)
        )
    }
}
