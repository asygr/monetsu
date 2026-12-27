package com.monetcarlos.monetsu.manager

import androidx.annotation.StringRes
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import io.github.neoruaa.glasmio.glass.GlasmioToolbarActionGroup
import io.github.neoruaa.glasmio.glass.GlasmioToolbarActionStyle
import io.github.neoruaa.glasmio.glass.GlasmioToolbarContactRow
import io.github.neoruaa.glasmio.ui.GlasmioSearchBar

/** Replace the header in place so opening search never adds a second toolbar. */
@Composable
internal fun SearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    @StringRes placeholder: Int = R.string.ms_search_apps,
    searchable: Boolean = true,
    actions: (@Composable RowScope.() -> Unit)? = null,
    header: @Composable RowScope.() -> Unit,
) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var editor by remember { mutableStateOf(TextFieldValue(query)) }
    var expanded by remember(searchable) { mutableStateOf(query.isNotEmpty()) }
    val hint = stringResource(placeholder)
    AnimatedContent(
        targetState = searchable && expanded,
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd,
        transitionSpec = {
            val enter = if (targetState) scaleIn(tween(210), initialScale = .84f) else scaleIn(tween(180), initialScale = .96f)
            ((enter + fadeIn(tween(160))) togetherWith fadeOut(tween(100))).using(SizeTransform(clip = false))
        },
        label = "Search header",
    ) { editing ->
        if (editing) {
            GlasmioSearchBar(
                query = editor.copy(text = query),
                onQueryChange = {
                    editor = it
                    if (it.text != query) onQueryChange(it.text)
                },
                active = expanded && searchable,
                onActiveChange = { expanded = it },
                onClose = {
                    expanded = false
                    editor = TextFieldValue()
                    if (query.isNotEmpty()) onQueryChange("")
                    focus.clearFocus()
                    keyboard?.hide()
                },
                placeholder = hint,
                closeContentDescription = stringResource(R.string.ms_close),
                modifier = Modifier.fillMaxWidth(),
                onSearch = { keyboard?.hide() },
            )
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ControlGap),
                verticalAlignment = Alignment.CenterVertically) {
                header()
                if (searchable || actions != null) {
                    // Separate hit targets share Glasmio's moving contact contour.
                    GlasmioToolbarContactRow(enabled = searchable && actions != null) {
                        GlasmioToolbarActionGroup(style = GlasmioToolbarActionStyle.Separated) {
                            actions?.invoke(this)
                            if (searchable) PageHeaderIconButton(hint, "search") { expanded = true }
                        }
                    }
                }
            }
        }
    }
}
