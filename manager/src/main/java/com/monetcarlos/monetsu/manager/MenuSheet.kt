package com.monetcarlos.monetsu.manager

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import io.github.neoruaa.glasmio.core.LocalGlassAppearance
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import kotlinx.coroutines.launch

internal val sheetWidth = 420.dp

/** Only the header owns downward dismissal. The body keeps its scroll and slider gestures. */
internal class MenuDrag {
    val offset = Animatable(0f).apply { updateBounds(lowerBound = 0f) }
}

@Composable
internal fun MenuHeading(title: String, drag: MenuDrag, dismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val offset = drag.offset
    val state = rememberDraggableState { dy ->
        val next = (offset.value + dy).coerceAtLeast(0f)
        scope.launch { offset.snapTo(next) }
    }
    Column(
        Modifier.fillMaxWidth().draggable(state, Orientation.Vertical, onDragStopped = { velocity ->
            if (offset.value > with(density) { 72.dp.toPx() } ||
                (offset.value > with(density) { 12.dp.toPx() } && velocity > 950f * density.density)) {
                dismiss()
            } else {
                offset.animateTo(0f, spring(dampingRatio = .8f, stiffness = 480f))
            }
        }),
        verticalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        Box(Modifier.align(Alignment.CenterHorizontally).size(56.dp, 4.dp)
            .background(ink().copy(alpha = .27f), CircleShape))
        Label(title, 21, weight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 5.dp))
    }
}

internal fun Modifier.menuMotion(drag: MenuDrag): Modifier = graphicsLayer {
    translationY = drag.offset.value
}

internal fun Modifier.consumePanelTaps(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope { while (true) awaitPointerEvent() }
}

/** Option pickers use the same material and fixed actions as confirmation alerts. */
@Composable
internal fun GlassMenuSheet(title: String, dismiss: () -> Unit, body: @Composable ColumnScope.() -> Unit) {
    AnimatedGlassDialog(onDismissRequest = dismiss, sheet = true,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) { entrance, closeDialog ->
        val drag = remember { MenuDrag() }
        Box(Modifier.fillMaxSize()) {
            // Composite the dim and panel in the same frame, without a WindowManager
            // attribute update for each tick of the entrance/exit.
            Box(Modifier.matchParentSize()
                .drawBehind { drawRect(Color.Black, alpha = DIALOG_DIM * entrance.value.coerceIn(0f, 1f)) }
                .clickable(remember { MutableInteractionSource() }, indication = null, onClick = closeDialog)
                .semantics { hideFromAccessibility() })
            Box(Modifier.align(Alignment.BottomCenter).safeDrawingPadding().imePadding()
                .padding(horizontal = 10.dp, vertical = 8.dp).widthIn(max = sheetWidth)) {
                GlassDialogPanel(
                    Modifier.menuMotion(drag).graphicsLayer {
                        translationY = (1f - entrance.value) * size.height
                        alpha = entrance.value
                    }.consumePanelTaps(),
                    maxWidth = sheetWidth, drawsOwnDim = true,
                ) {
                    FixedDialogLayout(
                        padding = 15.dp, spacing = 14.dp,
                        header = { MenuHeading(title, drag, closeDialog) },
                        footer = { DismissAction(click = closeDialog) },
                        content = body,
                    )
                }
            }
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
