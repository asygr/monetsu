package com.monetcarlos.monetsu.manager

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import io.github.neoruaa.glasmio.ui.GlasmioSearchBar

@Composable
internal fun AppSearchField(
    query: String,
    @StringRes placeholder: Int = R.string.ms_search_apps,
    onQueryChange: (String) -> Unit,
) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var editor by remember { mutableStateOf(TextFieldValue(query)) }
    var active by remember { mutableStateOf(false) }
    GlasmioSearchBar(
        query = editor.copy(text = query),
        onQueryChange = {
            editor = it
            if (it.text != query) onQueryChange(it.text)
        },
        active = active || query.isNotEmpty(),
        onActiveChange = { active = it },
        onClose = {
            active = false
            editor = TextFieldValue()
            onQueryChange("")
            focus.clearFocus()
            keyboard?.hide()
        },
        placeholder = stringResource(placeholder),
        closeContentDescription = stringResource(R.string.ms_clear_search),
        modifier = Modifier.fillMaxWidth(),
        onSearch = { keyboard?.hide() },
    )
}
