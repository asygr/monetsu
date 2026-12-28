package com.monetcarlos.monetsu.manager

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.ui.text.font.FontWeight
import com.monetcarlos.monetsu.manager.glass.useGlassCompatibility
import androidx.compose.animation.core.LinearEasing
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
        Label(title, 26, weight = FontWeight.Bold, modifier = Modifier.weight(1f), lines = 2)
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
    expandedState: MutableState<Boolean> = remember(searchable) { mutableStateOf(query.isNotEmpty()) },
    actions: (@Composable RowScope.() -> Unit)? = null,
    header: @Composable RowScope.() -> Unit,
) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var editor by remember { mutableStateOf(TextFieldValue(query)) }
    var expanded by expandedState
    val hint = stringResource(placeholder)
    val opening = searchable && expanded
    if (useGlassCompatibility) {
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (opening) {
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
    val transition = updateTransition(opening, label = "Search header")
    val reveal = transition.animateFloat(
        transitionSpec = { tween(if (targetState) 470 else 335, easing = LinearEasing) },
        label = "Search separation",
    ) { if (it) 1f else 0f }
    val showHeader by remember { derivedStateOf { reveal.value < .32f } }
    val showField by remember { derivedStateOf { reveal.value > 0f } }
    val headerHeight = remember(LocalDensity.current) { mutableIntStateOf(0) }
    Box(modifier.fillMaxWidth().layout { measurable, constraints ->
        val minimum = headerHeight.intValue.coerceIn(constraints.minHeight, constraints.maxHeight)
        val child = measurable.measure(constraints.copy(minHeight = minimum))
        layout(child.width, child.height) { child.place(0, 0) }
    }, contentAlignment = Alignment.CenterEnd) {
        if (showHeader) {
            Row(Modifier.fillMaxWidth().onSizeChanged { headerHeight.intValue = it.height }
                .graphicsLayer { alpha = 1f - ramp(reveal.value, 0f, .32f) }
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
        if (opening || showField) {
            // The field starts on top of the trailing button. Glasmio computes
            // the narrowing bridge from their actual bounds, in either direction.
            GlasmioToolbarContactRow(Modifier.fillMaxWidth().padding(2.dp).graphicsLayer {
                alpha = ramp(reveal.value, 0f, .14f)
            }) {
                GlasmioSearchBar(
                    query = editor.copy(text = query),
                    onQueryChange = {
                        editor = it
                        if (it.text != query) onQueryChange(it.text)
                    },
                    active = true,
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
