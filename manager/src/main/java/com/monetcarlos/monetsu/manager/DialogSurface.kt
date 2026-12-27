package com.monetcarlos.monetsu.manager

import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.Window
import java.util.function.Consumer
import android.view.WindowManager
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.background
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.dialog
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import io.github.neoruaa.glasmio.glass.rememberStationaryBackdrop
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.kyant.capsule.ContinuousRoundedRectangle
import com.monetcarlos.monetsu.manager.glass.LiftedControlHost
import com.monetcarlos.monetsu.manager.glass.LocalGlassHdr
import io.github.neoruaa.glasmio.core.LocalGlassAppearance
import io.github.neoruaa.glasmio.glass.rememberRasterizedBackdrop
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberCanvasBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.glass.trackBackdropPosition
import io.github.neoruaa.glasmio.ui.GlasmioAlertSurface

internal const val DIALOG_DIM = .32f
internal val LocalDialogFooter = staticCompositionLocalOf { false }
internal val LocalDialogContent = staticCompositionLocalOf { false }
private val dialogRadius = 34.dp
internal val dialogShape = ContinuousRoundedRectangle(dialogRadius)

/** Record only while a separate dialog window needs the presenting page. */
internal class DialogPage(val view: View, val backdrop: Backdrop, count: MutableIntState) {
    var consumers by count
}
internal val LocalDialogPage = staticCompositionLocalOf<DialogPage?> { null }

@Composable
internal fun DialogPageHost(content: @Composable () -> Unit) {
    val view = LocalView.current
    val backdrop = rememberLayerBackdrop()
    // Reuse the blurred scene across the sheet and its controls. The visible page,
    // foreground, stroke and text stay at display resolution.
    val count = remember(view) { mutableIntStateOf(0) }
    val active = count.intValue > 0
    val sampled = rememberRasterizedBackdrop(backdrop, enabled = active)
    val page = remember(view, sampled) { DialogPage(view, sampled, count) }
    val capture = if (!active) Modifier else
        Modifier.layerBackdrop(backdrop, reuseContent = true).trackBackdropPosition(backdrop)
    CompositionLocalProvider(LocalDialogPage provides page) {
        Box(Modifier.fillMaxSize().then(capture)) { content() }
    }
}

// A neutral wash over the sampled page. Standalone authorization windows use
// Android's own blur and need more contrast against arbitrary backgrounds.
internal fun alertCoating(light: Boolean, systemBlur: Boolean, diffusion: Float): Color {
    val base = if (light) Color(0xFFFAF9FC) else Color(0xFF24232A)
    val alpha = if (systemBlur) .70f else if (light) .26f else .42f
    return base.copy(alpha = alpha + .16f * diffusion)
}

/** A same-window modal must exclude the page from both Tab and TalkBack navigation. */
internal fun Modifier.behindModal(visible: Boolean) = this
    .focusProperties { onEnter = { if (visible) cancelFocusChange() } }
    .focusGroup()
    .then(if (visible) Modifier.clearAndSetSemantics { hideFromAccessibility() } else Modifier)

/** Share a single frame clock, dim layer and page source with the activity. */
@Composable
internal fun PageGlassDialog(
    backdrop: Backdrop,
    motion: BackMotion,
    drag: MenuDrag? = null,
    replacing: Boolean = false,
    keepDim: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val menu = drag != null
    // Anchor the blur at the sheet's resting coordinates. The moving layer can
    // reuse its image instead of sampling the whole page at each translation.
    val anchor = remember(motion) { mutableStateOf<LayoutCoordinates?>(null) }
    val source = if (menu) rememberStationaryBackdrop(backdrop, remember(anchor) { { anchor.value } }) else backdrop
    val visible = remember(motion) { derivedStateOf { motion.entrance * (1f - motion.progress) } }
    LaunchedEffect(motion) { motion.enter() }
    CompositionLocalProvider(LocalDialogContent provides true, LocalGlassHdr provides null,
        LocalDialogVisibility provides visible) {
        LiftedControlHost(Modifier.fillMaxSize().blockWhileClosing { motion.isClosing }
            .focusProperties { onExit = { cancelFocusChange() } }.focusGroup()) {
            Box(Modifier.matchParentSize()
                .graphicsLayer {
                    // A single solid rect needs neither a new buffer nor a page redraw.
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                    val dim = if (replacing) 1f else motion.entrance
                    alpha = DIALOG_DIM * dim * if (keepDim) 1f else (1f - motion.progress)
                }
                .background(Color.Black)
                .focusProperties { canFocus = false }
                .clickable(remember { MutableInteractionSource() }, indication = null, onClick = motion::close)
                .semantics { hideFromAccessibility() })
            GlasmioAlertSurface(
                title = "",
                backdrop = source,
                modifier = Modifier.align(if (menu) Alignment.BottomCenter else Alignment.Center)
                    .systemBarsPadding().imePadding().padding(if (menu) 10.dp else 24.dp)
                    .widthIn(max = if (menu) sheetWidth else 300.dp).fillMaxWidth()
                    .then(if (drag != null) Modifier.onPlaced { anchor.value = it }.menuMotion(drag) else Modifier)
                    .graphicsLayer {
                        val progress = motion.progress
                        if (menu) {
                            // Enter fully from below the safe area. Avoid an extra
                            // translucent render target for the whole sheet on every frame.
                            translationY = (size.height + 64.dp.toPx()) * (1f - motion.entrance + progress)
                            alpha = (motion.entrance * 6f).coerceIn(0f, 1f)
                        } else {
                            applyDialogEntrance(motion.entrance)
                            translationX = 22.dp.toPx() * motion.offset
                            scaleX *= 1f - .08f * kotlin.math.abs(motion.offset)
                            scaleY = scaleX
                        }
                        alpha *= 1f - progress
                    }.consumePanelTaps().semantics { dialog() },
                content = content,
            )
        }
    }
}

/** Native Dialogs keep their own window, focus handling and dismissal behavior. */
@Composable
internal fun GlassDialogPanel(
    modifier: Modifier = Modifier,
    dialogWindow: Window? = null,
    maxWidth: Dp = 300.dp,
    drawsOwnDim: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val view = LocalView.current
    val window = dialogWindow ?: (view.parent as? DialogWindowProvider)?.window
    val density = LocalDensity.current
    val page = LocalDialogPage.current?.takeIf { it.view.rootView !== view.rootView }
    MonetTheme {
        val transparent = LocalGlassAppearance.current.usesBackdrop
        val manager = window?.windowManager?.takeIf { transparent && page == null }
        var systemBlur by remember(manager) { mutableStateOf(manager?.isCrossWindowBlurEnabled == true) }
        DisposableEffect(manager) {
            val listener = Consumer<Boolean> { systemBlur = it }
            manager?.addCrossWindowBlurEnabledListener(listener)
            onDispose { manager?.removeCrossWindowBlurEnabledListener(listener) }
        }
        DisposableEffect(page, transparent) {
            if (page != null && transparent) page.consumers++
            onDispose { if (page != null && transparent) page.consumers-- }
        }
        val visibility = LocalDialogVisibility.current
        LaunchedEffect(window, visibility, drawsOwnDim) {
            if (!drawsOwnDim && visibility != null && window != null) {
                snapshotFlow { visibility.value }.collect { window.setDimAmount(DIALOG_DIM * it.coerceIn(0f, 1f)) }
            }
        }
        DisposableEffect(window, density, systemBlur, visibility, drawsOwnDim) {
            val original = window?.decorView?.background
            val originalDim = window?.attributes?.dimAmount
            val dimFlag = WindowManager.LayoutParams.FLAG_DIM_BEHIND
            val addedDim = (window?.attributes?.flags ?: 0) and dimFlag == 0
            if (window != null) {
                if (drawsOwnDim) window.clearFlags(dimFlag) else window.addFlags(dimFlag)
                if (visibility != null) window.setWindowAnimations(0)
                if (!drawsOwnDim) window.setDimAmount(DIALOG_DIM * (visibility?.value ?: 1f))
                window.setBackgroundDrawable(GradientDrawable().apply {
                    cornerRadius = with(density) { dialogRadius.toPx() }
                    setColor(android.graphics.Color.TRANSPARENT)
                })
                if (systemBlur) window.setBackgroundBlurRadius(with(density) { 24.dp.roundToPx() }.coerceAtMost(120))
            }
            onDispose {
                if (window != null && visibility == null) {
                    if (systemBlur) window.setBackgroundBlurRadius(0)
                    window.setBackgroundDrawable(original)
                    originalDim?.let(window::setDimAmount)
                    if (addedDim) window.clearFlags(dimFlag)
                }
            }
        }
        val source = when {
            !transparent -> emptyBackdrop()
            page != null -> page.backdrop
            systemBlur -> emptyBackdrop()
            else -> rememberCanvasBackdrop(paper())
        }
        CompositionLocalProvider(LocalDialogContent provides true, LocalGlassHdr provides null) {
            LiftedControlHost {
                GlasmioAlertSurface(modifier.widthIn(max = maxWidth).fillMaxWidth(), title = "",
                    backdrop = source, dimAmount = if (visibility == null) DIALOG_DIM else null, content = content)
            }
        }
    }
}

/**
 * Reserve the title and action area before measuring scrollable content.
 * The non-filling weight keeps short dialogs compact and limits long bodies
 * to the remaining safe height, with no scrolling or edge fade over actions.
 */
@Composable
internal fun FixedDialogLayout(
    padding: Dp = 22.dp,
    spacing: Dp = 12.dp,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    // GlasmioAlertSurface already supplies the outer 14dp.
    Column(
        Modifier.fillMaxWidth().padding((padding - 14.dp).coerceAtLeast(0.dp)),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing), content = header)
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false)
                .clipToBounds().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing),
            content = content,
        )
        CompositionLocalProvider(LocalDialogFooter provides true) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing), content = footer)
        }
    }
}
