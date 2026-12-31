package com.monetcarlos.monetsu.manager

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import com.monetcarlos.monetsu.manager.glass.useGlassCompatibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.focus.FocusRequester
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import io.github.neoruaa.glasmio.glass.GlasmioToolbarContactRow
import io.github.neoruaa.glasmio.ui.GlasmioSearchBar

/** Keep the editor out of the scrolling settings and list rows while the IME is visible. */
@Composable
internal fun SearchPageTitle(
    title: String,
    back: () -> Unit,
    expanded: MutableState<Boolean>,
    query: String,
    onQueryChange: (String) -> Unit,
    @StringRes placeholder: Int = R.string.ms_search_apps,
) {
    BackHandler(enabled = expanded.value) {
        expanded.value = false
        onQueryChange("")
    }
    SearchHeader(query, onQueryChange, Modifier.padding(horizontal = 18.dp),
        placeholder = placeholder, expandedState = expanded) {
        PageBackButton(back)
        PageHeaderTitle(title)
    }
}

/** Replace the header in place so opening search never adds a second toolbar. */
@Composable
internal fun SearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    @StringRes placeholder: Int = R.string.ms_search_apps,
    searchable: Boolean = true,
    prepareEditor: Boolean = false,
    pageActive: () -> Boolean = { true },
    expandedState: MutableState<Boolean> = remember(searchable) { mutableStateOf(query.isNotEmpty()) },
    actions: (@Composable RowScope.() -> Unit)? = null,
    header: @Composable RowScope.() -> Unit,
) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var editor by remember { mutableStateOf(TextFieldValue(query)) }
    var expanded by expandedState
    val hint = stringResource(placeholder)
    val retainEditor = prepareEditor && searchable && !useGlassCompatibility
    // Only the effects and the animation driver observe a retained editor’s
    // request. Opening it must not recompose the three-button header.
    val opening = !retainEditor && searchable && expanded
    if (useGlassCompatibility) {
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (opening && pageActive()) {
                ClassicSearchField(query, placeholder, onQueryChange) {
                    expanded = false
                    focus.clearFocus()
                    keyboard?.hide()
                }
            } else {
                header()
                actions?.invoke(this)
                if (searchable) PageHeaderIconButton(hint, "search") { expanded = true }
            }
        }
        return
    }
    val reveal = if (retainEditor) {
        val progress = remember(expandedState) { Animatable(if (expandedState.value) 1f else 0f) }
        LaunchedEffect(progress, expandedState) {
            snapshotFlow { expandedState.value }.collectLatest { target ->
                progress.animateTo(if (target) 1f else 0f, tween(if (target) 470 else 335, easing = LinearEasing))
            }
        }
        progress.asState()
    } else {
        val transition = updateTransition(opening, label = "Search header")
        transition.animateFloat(
            transitionSpec = { tween(if (targetState) 470 else 335, easing = LinearEasing) },
            label = "Search separation",
        ) { if (it) 1f else 0f }
    }
    val crossfadeEnd = if (prepareEditor) .22f else .32f
    val showHeader by remember(reveal, crossfadeEnd) { derivedStateOf { reveal.value < crossfadeEnd } }
    val showField by remember(reveal) { derivedStateOf { reveal.value > 0f } }
    val headerHeight = remember(LocalDensity.current) { mutableIntStateOf(0) }
    Box(modifier.fillMaxWidth().layout { measurable, constraints ->
        val minimum = headerHeight.intValue.coerceIn(constraints.minHeight, constraints.maxHeight)
        val child = measurable.measure(constraints.copy(minHeight = minimum))
        layout(child.width, child.height) { child.place(0, 0) }
    }, contentAlignment = Alignment.CenterEnd) {
        if (showHeader) {
            Row(Modifier.fillMaxWidth().onSizeChanged { headerHeight.intValue = it.height }
                .graphicsLayer { alpha = 1f - ramp(reveal.value, 0f, crossfadeEnd) }
                .then(if (opening) Modifier.clearAndSetSemantics {} else Modifier),
                horizontalArrangement = Arrangement.spacedBy(ControlGap),
                verticalAlignment = Alignment.CenterVertically) {
                header()
                if (searchable || actions != null) {
                    // Register the actual buttons, so one deformation drives glyph and glass.
                    GlasmioToolbarContactRow(
                        enabled = true,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        actions?.invoke(this)
                        if (searchable) PageHeaderIconButton(hint, "search") { expanded = true }
                    }
                }
            }
        }
        // An expanded field in a retained, unplaced tab must not own Back or
        // request keyboard focus. Keep closed editors warm across tab changes.
        if ((retainEditor || opening || showField) && (!showField && !opening || pageActive())) {
            // The field starts on top of the trailing button. Glasmio computes
            // the narrowing bridge from their actual bounds, in either direction.
            // Keep a retained field unplaced while hidden. Alpha alone would
            // leave its close button and text field in the hit test tree.
            val visibility = if (retainEditor) Modifier.layout { measurable, constraints ->
                val child = measurable.measure(constraints)
                layout(child.width, child.height) {
                    if (showField) child.place(0, 0)
                }
            } else Modifier
            GlasmioToolbarContactRow(Modifier.fillMaxWidth().then(visibility).padding(2.dp).graphicsLayer {
                alpha = ramp(reveal.value, 0f, .14f)
            }) {
                GlasmioSearchBar(
                    query = editor.copy(text = query),
                    onQueryChange = {
                        editor = it
                        if (it.text != query) onQueryChange(it.text)
                    },
                    active = true,
                    presented = if (retainEditor) expandedState else null,
                    reveal = reveal,
                    onActiveChange = { expanded = it },
                    onClose = {
                        expanded = false
                        editor = TextFieldValue()
                        if (query.isNotEmpty()) onQueryChange("")
                        focus.clearFocus()
                        keyboard?.hide()
                    },
                    searchIconSize = 20.dp,
                    placeholder = hint,
                    closeContentDescription = stringResource(R.string.ms_close),
                    modifier = Modifier.fillMaxWidth(),
                    onSearch = { keyboard?.hide() },
                )
            }
        }
    }
}

// This small scope owns Back and focus. The editor itself keeps its measured
// size, and a reversed opening cannot deliver a late keyboard request.
@Composable
internal fun PreparedSearchEffects(
    presented: State<Boolean>,
    reveal: State<Float>,
    focus: FocusRequester,
    close: () -> Unit,
) {
    val open by presented
    BackHandler(enabled = open, onBack = close)
    LaunchedEffect(open, reveal, focus) {
        if (open) {
            snapshotFlow { reveal.value >= .95f }.first { it }
            focus.requestFocus()
        }
    }
}

private fun ramp(progress: Float, start: Float, end: Float): Float {
    val t = ((progress - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/**
 * Both the shared material pass and the foreground read this geometry in the
 * same frame. Registering a new layout position each frame lags by one frame.
 */
@Composable
internal fun rememberSearchBounds(reveal: State<Float>?): ((Size) -> Rect)? {
    if (reveal == null) return null
    val gap = with(LocalDensity.current) { 12.dp.roundToPx().toFloat() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return remember(reveal, gap, rtl) {
        { size ->
            val t = reveal.value
            val diameter = size.minDimension
            val advance = ramp(t, .22f, .95f)
            val stretch = diameter * .24f * ramp(t, .06f, .32f) * (1f - advance)
            val width = (lerp(diameter, size.width, advance) + stretch).coerceAtMost(size.width)
            val separation = (diameter + gap) * (1f - ramp(t, 0f, .63f))
            val settle = gap * .25f * ramp(t, .5f, .70f) * (1f - ramp(t, .70f, 1f))
            val end = size.width + separation - settle
            val left = if (rtl) size.width - end else end - width
            Rect(left, 0f, left + width, size.height)
        }
    }
}
