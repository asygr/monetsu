package com.monetcarlos.monetsu.manager

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import com.monetcarlos.monetsu.manager.glass.LiftedControlHost
import io.github.neoruaa.glasmio.core.GlasmioSwipeBackExclusionRegistry
import io.github.neoruaa.glasmio.core.LocalGlasmioSwipeBackExclusions

internal fun homeTitle(serviceRunning: Boolean) =
    if (serviceRunning) R.string.ms_home_pro else R.string.app_name

internal fun dockTranslation(page: Int, visible: Float): Float =
    (if (page == DockTab.HOME.page) -1f else 1f) * (1f - visible.coerceIn(0f, 1f))

// A tab keeps only its lazy viewport, never a screenshot or the full app list.
// Its swipe exclusions are separate because unplaced coordinates can stay attached.
@Stable
internal class DockPageCache {
    private val exclusions = List(DockTab.entries.size) { GlasmioSwipeBackExclusionRegistry() }
    fun registry(page: Int) = exclusions[page]

    // A data update does not invalidate the page, its list position or the editor.
    // Change the body key only for an explicit tap on the toolbar reload button.
    private var appsRevision by mutableIntStateOf(0)
    fun revision(page: Int) = if (page == DockTab.APPS.page) appsRevision else 0
    fun rebuildApps() { appsRevision++ }

    private var retained by mutableIntStateOf(0)
    fun contains(page: Int) = retained and (1 shl page) != 0
    fun add(page: Int) { retained = retained or (1 shl page) }
    fun releaseExcept(page: Int) { retained = 1 shl page }
}

// Share one set of animation clocks between the pinned header and the lazy
// viewport. Both read progress during placement/draw, not during composition.
@Stable
internal class DockMotion(
    private val transition: Transition<Int>,
    private val progress: Map<Int, State<Float>>,
    val sliding: Boolean,
) {
    val target get() = transition.targetState
    val current get() = transition.currentState
    operator fun get(page: Int) = progress.getValue(page)
}

@Composable
internal fun Transition<Int>.rememberDockMotion(sliding: Boolean): DockMotion {
    val values = DockTab.entries.associate { item ->
        item.page to animateFloat(
            transitionSpec = { if (sliding) tween(250, easing = LinearEasing) else tween(300) },
            label = item.name,
        ) { if (it == item.page) 1f else 0f }
    }
    return remember(this, values, sliding) { DockMotion(this, values, sliding) }
}

// Only place incoming and outgoing pages. Unplaced children cannot intercept
// taps, receive focus or contribute duplicate accessibility nodes.
@Composable
internal fun DockMotion.DockPages(
    cache: DockPageCache,
    header: Boolean = false,
    content: @Composable (Int) -> Unit,
) {
    val sizeModifier = if (header) Modifier.fillMaxWidth() else Modifier.fillMaxSize()
    Box(sizeModifier) {
        for (item in DockTab.entries) key(item) {
            val page = item.page
            if (cache.contains(page) || target == page || current == page) {
                val progress = get(page)
                val visible = remember(progress) { derivedStateOf { progress.value > 0f } }
                Layout(
                    modifier = sizeModifier,
                    content = {
                        CompositionLocalProvider(LocalGlasmioSwipeBackExclusions provides cache.registry(page)) {
                            if (header) {
                                Box(Modifier.fillMaxWidth()) { content(page) }
                            } else key(cache.revision(page)) {
                                LiftedControlHost(Modifier.fillMaxSize()) { content(page) }
                            }
                        }
                    },
                ) { children, constraints ->
                    val viewport = children.single().measure(constraints)
                    layout(viewport.width, viewport.height) {
                        val incoming = page == target
                        if (incoming || visible.value) {
                            viewport.placeWithLayer(0, 0, zIndex = if (incoming) 1f else 0f) {
                                if (sliding) {
                                    translationX = size.width * dockTranslation(page, progress.value)
                                    clip = true
                                } else {
                                    alpha = progress.value
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
