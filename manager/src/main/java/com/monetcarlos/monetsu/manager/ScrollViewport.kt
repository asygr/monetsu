package com.monetcarlos.monetsu.manager

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.ui.platform.LocalDensity
import io.github.neoruaa.glasmio.glass.GlasmioTopBarBackground
import io.github.neoruaa.glasmio.glass.rememberGlasmioHeaderReveal
import io.github.neoruaa.glasmio.scaffold.GlasmioTitleTransitionState
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioHeaderScrollEdgeState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import com.monetcarlos.monetsu.manager.glass.LiftedControlHost
import com.monetcarlos.monetsu.manager.glass.LocalGlassHdr
import com.monetcarlos.monetsu.manager.glass.progressiveEdgeBackdrop
import com.monetcarlos.monetsu.manager.glass.useKesuNormalGlass

private enum class ViewportSlot { Header, Scene }

/** Insets are scroll padding, so content continues to draw behind the blurred bars. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ScrollViewport(
    scroll: ScrollableState? = null,
    titleMotion: GlasmioTitleTransitionState? = null,
    dock: (@Composable BoxScope.(Backdrop, Dp) -> Unit)? = null,
    overlay: (@Composable BoxScope.(Backdrop, Dp) -> Unit)? = null,
    header: @Composable () -> Unit,
    content: @Composable (top: Dp, bottom: Dp) -> Unit,
) {
    val classic = LocalInterfaceSettings.current.classicHeader
    val edge: (() -> Float)? = when {
        classic -> null
        titleMotion != null -> titleMotion
        scroll is LazyListState -> {
            val state = rememberGlasmioHeaderScrollEdgeState(scroll, 10.dp)
            remember(state) { { state.value } }
        }
        scroll is ScrollState -> {
            val gap = with(LocalDensity.current) { 10.dp.roundToPx() }
            val raised by remember(scroll, gap) { derivedStateOf { scroll.value > gap } }
            val state = rememberGlasmioHeaderReveal(raised)
            remember(state) { { state.value } }
        }
        else -> null
    }
    val scene = canvasColor()
    val diffusion = LocalGlassDiffusion.current
    val kesuDiffusion: (() -> Float)? = if (useKesuNormalGlass) ({ diffusion.floatValue }) else null
    val hdrEdges = LocalGlassHdr.current?.optionBackgroundsEnabled == true
    val backdrop = rememberLayerBackdrop()
    val safeDrawing = WindowInsets.safeDrawing.union(WindowInsets.systemBarsIgnoringVisibility)
    val top = safeDrawing.asPaddingValues().calculateTopPadding()
    val navigation = WindowInsets.navigationBarsIgnoringVisibility.union(WindowInsets.mandatorySystemGestures)
        .only(WindowInsetsSides.Bottom).asPaddingValues().calculateBottomPadding()
    val keyboard = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > navigation
    val dockVisible = dock != null && !keyboard
    val bottom = if (keyboard) 0.dp else navigation

    // Measure the pinned controls first so the first list frame already clears
    // the toolbar, including translated titles and larger system text sizes.
    SubcomposeLayout(
        Modifier.fillMaxSize().background(scene)
            .windowInsetsPadding(safeDrawing.only(WindowInsetsSides.Horizontal))
            .imePadding()
    ) { constraints ->
        val toolbar = subcompose(ViewportSlot.Header) {
            Box(Modifier.fillMaxWidth().consumePanelTaps().padding(top = top + if (classic) 18.dp else 10.dp)) {
                header()
            }
        }.single().measure(constraints.copy(minHeight = 0))
        val headerHeight = toolbar.height.toDp()
        val inset = headerHeight + if (classic) 15.dp else 10.dp
        val body = subcompose(ViewportSlot.Scene) {
            Box(Modifier.fillMaxSize()) {
                // Lifted controls may escape card/scroll clips for press feedback,
                // but must stay in the scene sampled by the pinned header and dock.
                // Rendering them in the outer page host would paint over both bars.
                Box(Modifier.matchParentSize().layerBackdrop(backdrop, reuseContent = true)
                    .background(scene)) {
                    LiftedControlHost(Modifier.fillMaxSize()) {
                        content(inset, bottom + if (dockVisible) 116.dp else 18.dp)
                    }
                }
                if (edge != null) {
                    val active by remember(edge) { derivedStateOf { edge() > 0f } }
                    GlasmioTopBarBackground(
                        backdrop, Modifier.align(Alignment.TopCenter).fillMaxWidth(), active, edge,
                        headerHeight = headerHeight, headerTop = top, backgroundColor = scene,
                    )
                } else {
                    Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(inset)
                        .progressiveEdgeBackdrop(backdrop, scene, hdrEdges, kesuDiffusion = kesuDiffusion))
                }
                if (!keyboard) {
                    Box(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            .height(bottom + if (dockVisible) 94.dp else 12.dp)
                            .progressiveEdgeBackdrop(backdrop, scene, hdrEdges, bottom = true, kesuDiffusion = kesuDiffusion)
                    )
                }
                if (dockVisible) dock.invoke(this, backdrop, bottom)
                // Transient previews sample the scene without changing its scroll range.
                if (!keyboard) overlay?.invoke(this, backdrop, bottom)
            }
        }.single().measure(constraints)
        layout(body.width, body.height) {
            body.place(0, 0)
            toolbar.place(0, 0)
        }
    }
}
