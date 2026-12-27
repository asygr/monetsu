package com.monetcarlos.monetsu.manager

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.neoruaa.glasmio.core.LocalGlassAppearance
import io.github.neoruaa.glasmio.ui.GlasmioIconButton

internal fun Modifier.consumePanelTaps(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope { while (true) awaitPointerEvent() }
}

/** Option pickers use the same material and fixed actions as confirmation alerts. */
@Composable
internal fun GlassMenuSheet(title: String, dismiss: () -> Unit, body: @Composable ColumnScope.() -> Unit) {
    AnimatedGlassDialog(onDismissRequest = dismiss) { entrance, closeDialog ->
        GlassDialogPanel(Modifier.dialogEntrance(entrance)) {
            FixedDialogLayout(
                padding = 20.dp, spacing = 15.dp,
                header = { DialogHeading(title) },
                footer = { DismissAction(click = closeDialog) },
                content = body,
            )
        }
    }
}

@Composable
internal fun <T> MenuShortcuts(
    options: List<T>,
    selection: T,
    label: @Composable (T) -> String,
    icon: @Composable (T) -> Unit,
    choose: (T) -> Unit,
) {
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            val title = label(option)
            val active = option == selection
            val tint = accent()
            val fill = tint.copy(alpha = if (active) .20f else .10f)
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { selected = active },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GlasmioIconButton(
                    onClick = { choose(option) }, size = 68.dp,
                    modifier = Modifier.semantics { contentDescription = title; selected = active },
                    sampleBackdrop = false,
                    navigationSurfaceColor = if (LocalGlassAppearance.current.usesBackdrop) fill else fill.compositeOver(paper()),
                    navigationSurfaceAlphaMultiplier = 1f,
                ) { icon(option) }
                BasicText(title, Modifier.clearAndSetSemantics {}.clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                ) { choose(option) }, style = TextStyle(color = if (active) tint else ink(),
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 14.sp, lineHeight = 18.sp, textAlign = TextAlign.Center),
                    maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
