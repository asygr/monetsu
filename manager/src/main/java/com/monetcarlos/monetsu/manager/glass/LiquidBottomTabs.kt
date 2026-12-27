/*
 * Glasmio v0.1.7 GlassBottomBar fixed expanded-navigation host.
 * NavigationTabMotion, spring/loupe physics, gesture ownership, optical lens
 * geometry and native control transfer are from the upstream implementation.
 * The optional compact bar/search companion is not used by MonetSU.
 * Copyright 2026 NEORUAA and contributors, Apache-2.0; see NOTICE.
 */
package com.monetcarlos.monetsu.manager.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.monetcarlos.monetsu.manager.glass.glasmio.*
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

internal val LiquidBottomTabsHeight = 58.dp
private val NavigationInset = 4.dp
private val IndicatorHeight = LiquidBottomTabsHeight - NavigationInset * 2

@Composable
fun LiquidBottomTabs(
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    showSelection: Boolean = true,
    content: @Composable RowScope.(selection: () -> Float, reflection: Boolean, lensBlend: () -> Float) -> Unit,
) {
    if (tabsCount <= 0) return
    val dark = isSystemInDarkTheme()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val currentSelected = rememberUpdatedState(selectedTabIndex)
    val callback = rememberUpdatedState(onTabSelected)
    val selected = selectedTabIndex().coerceIn(0, tabsCount - 1)
    val platterSource = rememberLayerBackdrop()
    val accentSource = rememberLayerBackdrop()
    val lensSource = rememberCombinedBackdrop(backdrop, platterSource, accentSource)
    val idleSource = rememberCombinedBackdrop(backdrop, platterSource)
    val layoutCoordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val panelOffset = remember { Animatable(0f) }

    BoxWithConstraints(modifier.height(LiquidBottomTabsHeight).onGloballyPositioned { layoutCoordinates.value = it }) {
        val width = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val inset = with(density) { NavigationInset.toPx() }
        val step = ((width - inset * 2f) / tabsCount).coerceAtLeast(1f)
        val itemHeightPx = with(density) { IndicatorHeight.toPx() }
        val itemWidth = with(density) { step.toDp() }
        fun center(i: Int) = (i + .5f) * step
        fun logicalX(position: Offset) = (if (ltr) position.x else width - position.x) - inset
        fun indexAt(x: Float) = (x / step).toInt().coerceIn(0, tabsCount - 1)
        fun drift(): Float {
            val v = (panelOffset.value / width).coerceIn(-1f, 1f)
            val easeOut = 1f - (1f - abs(v)) * (1f - abs(v))
            return inset * v.sign * easeOut
        }
        val motion = remember(scope, width, step, tabsCount, ltr, density.density, itemHeightPx) {
            var touchAnchor = 0f
            fun settle() { scope.launch { panelOffset.animateTo(0f, spring(1f, 300f, .5f)) } }
            NavigationTabMotion(
                animationScope = scope, isTopBar = false, density = density.density,
                initialCenterPx = center(selected), initialWidthPx = step, heightPx = itemHeightPx,
                dragCoordinateSpace = { layoutCoordinates.value },
                onDragStarted = { position ->
                    val x = logicalX(position)
                    val i = indexAt(x)
                    touchAnchor = ((x - center(i)) / step).coerceIn(-.5f, .5f)
                    moveTo(center(i), step)
                },
                onDragStopped = { position, _ ->
                    val i = indexAt(logicalX(position))
                    moveTo(center(i), step)
                    if (i != currentSelected.value().coerceIn(0, tabsCount - 1)) callback.value(i)
                    settle()
                },
                onDragCancelled = {
                    moveTo(center(currentSelected.value().coerceIn(0, tabsCount - 1)), step)
                    settle()
                },
                onDrag = { position, displacement ->
                    val x = (logicalX(position) - touchAnchor * step).coerceIn(center(0), center(tabsCount - 1))
                    moveTo(x, step, tracking = true)
                    scope.launch { panelOffset.snapTo(displacement.x) }
                },
            )
        }
        LaunchedEffect(motion, selected) { if (!motion.isDragging) motion.moveTo(center(selected), step) }
        val feedback = remember(scope, motion, width, ltr) {
            GlasmioPressFeedback(scope) { size, _ ->
                Offset((if (ltr) inset + motion.centerPx else width - inset - motion.centerPx) + drift(), size.height / 2f)
            }
        }
        val pressed = feedback.isPressed
        val expandedLength = with(density) { width.toDp().value }.coerceAtLeast(LiquidBottomTabsHeight.value)
        // Glasmio's independent platter puff, not the indicator's lift spring.
        val springProgress = if (expandedLength < 120f) 0f else ((expandedLength - 44f) / 116f).coerceIn(0f, 1f)
        val response = if (pressed) .262 + (.314 - .262) * springProgress else .4 + (.36 - .4) * springProgress
        val damping = if (pressed) .625f else lerp(.375f, .6f, springProgress)
        val puff by animateFloatAsState(if (pressed) 1f else 0f,
            spring(damping, (4.0 * PI * PI / (response * response)).toFloat(), .001f), label = "Glasmio platter press")
        fun platterScale(): Float {
            val lift = if (expandedLength < 120f) 16f else
                16f - 12f * ((LiquidBottomTabsHeight.value - 44f) / 116f).coerceIn(0f, 1f)
            return 1f + lift * puff / expandedLength.coerceAtLeast(1f)
        }
        fun glassProgress() = if (showSelection) motion.pressProgress.coerceIn(0f, 1f) else 0f
        fun selectionPosition() = (motion.centerPx / step - .5f).coerceIn(0f, (tabsCount - 1).toFloat())
        val liveSelection = remember(motion, step) { { selectionPosition() } }
        val liftActive by remember(motion) { derivedStateOf { motion.pressProgress > .001f } }

        // Keep the input plane stationary. Only the actual drawn platter, lenses and
        // caption planes puff, so a fast drag cannot jump or execute another action.
        Box(Modifier.matchParentSize().graphicsLayer {
            val scale = platterScale()
            scaleX = scale; scaleY = scale; translationX = drift()
        }) {
            Box(Modifier.matchParentSize().layerBackdrop(platterSource)
                .drawBackdrop(
                    backdrop = backdrop, shape = { GlassCapsule },
                    effects = {
                        regularGlass(dark, glassProgress(), wide = true)
                        glasmioPressEffect(feedback, dark)
                    },
                    highlight = { regularGlassHighlight },
                    shadow = { regularGlassShadow(dark, wide = true) },
                    onDrawSurface = { if (!GlasmioRuntime.available) drawCapsuleSurface(regularGlassFallback(dark)) },
                )
                .hdrGlassHighlight(LocalGlassHdr.current))
            fun Modifier.indicatorPosition() = align(AbsoluteAlignment.CenterLeft)
                .offset {
                    val x = if (ltr) inset + motion.centerPx - step / 2f
                        else width - inset - motion.centerPx - step / 2f
                    IntOffset(x.roundToInt(), 0)
                }
                .width(itemWidth).height(IndicatorHeight)
            if (showSelection) {
                // Real idle color matrix from the NativeControlLens, not a separate
                // opaque gray pill painted over an otherwise glass bar.
                Box(Modifier.indicatorPosition().graphicsLayer { alpha = 1f - glassProgress() }
                    .drawBackdrop(
                        backdrop = idleSource, shape = { GlassCapsule },
                        effects = { blur(2.dp.toPx()); glasmioTabIndicator(0f, dark) },
                        highlight = { null }, shadow = { null },
                        onDrawSurface = {
                            if (!GlasmioRuntime.available) drawCapsuleSurface(if (dark) Color.White.copy(alpha=.1f) else Color.Black.copy(alpha=.1f))
                        },
                    ))
            }
            Row(Modifier.fillMaxSize().padding(NavigationInset), verticalAlignment = Alignment.CenterVertically) {
                content(liveSelection, false, ::glassProgress)
            }
            if (showSelection && liftActive) {
                // Separate accent glyph plane captured before the visible lifted lens.
                // The hold lens samples this plane; it is not a fake magnified pill or flat tint.
                CompositionLocalProvider(LocalLiquidBottomTabScale provides { lerp(1f, 1.16f, glassProgress()) }) {
                    Row(Modifier.fillMaxSize().padding(NavigationInset)
                        .clearAndSetSemantics { }.graphicsLayer { alpha = 0f }.layerBackdrop(accentSource),
                        verticalAlignment = Alignment.CenterVertically) {
                        content(liveSelection, true) { 1f }
                    }
                }
                Box(Modifier.indicatorPosition().graphicsLayer {
                    val p = glassProgress()
                    alpha = (p / .15f).coerceIn(0f, 1f)
                    scaleX = motion.scaleX
                    scaleY = motion.scaleY
                    translationX = if (ltr) motion.flexOffsetPx else -motion.flexOffsetPx
                }.glasmioLensGeometry(::glassProgress)
                    .drawBackdrop(
                        backdrop = lensSource, shape = { GlassCapsule },
                        effects = { blur(2.dp.toPx()); glasmioTabIndicator(glassProgress(), dark) },
                        highlight = { regularGlassHighlight.copy(alpha = glassProgress()) },
                        shadow = { regularGlassShadow(dark) },
                        onDrawSurface = {
                            if (!GlasmioRuntime.available) drawCapsuleSurface(Color.White.copy(alpha=.25f * glassProgress()))
                        },
                    ).hdrGlassHighlight(LocalGlassHdr.current))
            }
        }
        // Matches upstream GlassBottomBar: one stable full-width gesture owner
        // over exposed per-item accessibility click actions.
        Box(Modifier.matchParentSize()
            .then(motion.gestureModifier(feedback)))
    }
}
