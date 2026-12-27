/*
 * Adapted from GlasmioSearchBar (v0.1.7, Apache License 2.0).
 * MonetSU retains its string resources, Glyph artwork and local search callbacks.
 */
package com.monetcarlos.monetsu.manager

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.monetcarlos.monetsu.manager.glass.*

private const val GlassSearchTransitionMillis = 300

@Composable
internal fun AppSearchField(
    query: String,
    @StringRes placeholder: Int = R.string.ms_search_apps,
    onQueryChange: (String) -> Unit,
) {
    val scene = canvasColor()
    val backdrop = rememberCanvasBackdrop { drawRect(scene) }
    val dark = isSystemInDarkTheme()
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var hasFocus by remember { mutableStateOf(false) }
    val active = hasFocus || query.isNotEmpty()
    val material by animateFloatAsState(
        if (active) 1f else 0f,
        tween(GlassSearchTransitionMillis, easing = FastOutSlowInEasing),
        label = "Glasmio Search material",
    )
    val track = if (dark) Color.White.copy(alpha = .12f) else Color(0x1F767680)
    Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            modifier = Modifier.weight(1f).height(44.dp).onFocusChanged { hasFocus = it.isFocused },
            textStyle = TextStyle(color = ink(), fontSize = 16.sp, fontWeight = FontWeight.Medium),
            cursorBrush = SolidColor(accent()),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            decorationBox = { inner ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                    Box(Modifier.matchParentSize().graphicsLayer { alpha = 1f - material }.background(track, GlassCapsule))
                    if (material > .001f) {
                        Box(Modifier.matchParentSize().graphicsLayer { alpha = material }
                            .regularGlassControl(backdrop, dark, regularGlassShadow(dark), pressProgress = { 0f })
                            .hdrGlassHighlight(LocalGlassHdr.current))
                    }
                    Row(Modifier.fillMaxSize().padding(start = 11.dp, end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(20.dp), contentAlignment = Alignment.Center) { Glyph("search", ink(), 16) }
                        Spacer(Modifier.width(4.dp))
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) Label(stringResource(placeholder),16,muted(),FontWeight.Medium,lines=1)
                            inner()
                        }
                    }
                }
            },
        )
        // Native Glasmio close: the trailing circular button emerges from the edge
        // and the text field yields smoothly instead of showing an inline X.
        AnimatedVisibility(
            visible = active,
            enter = expandHorizontally(tween(GlassSearchTransitionMillis, easing = FastOutSlowInEasing), expandFrom = Alignment.End) +
                slideInHorizontally(tween(GlassSearchTransitionMillis, easing = FastOutSlowInEasing)) { it } +
                fadeIn(tween(GlassSearchTransitionMillis)),
            exit = shrinkHorizontally(tween(GlassSearchTransitionMillis, easing = FastOutSlowInEasing), shrinkTowards = Alignment.End) +
                slideOutHorizontally(tween(GlassSearchTransitionMillis, easing = FastOutSlowInEasing)) { it } +
                fadeOut(tween(GlassSearchTransitionMillis)),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(12.dp))
                LiquidIconButton(backdrop, stringResource(R.string.ms_clear_search), dark, {
                    onQueryChange("")
                    focus.clearFocus()
                    keyboard?.hide()
                }) { Glyph("close", ink(), 20) }
            }
        }
    }
}
