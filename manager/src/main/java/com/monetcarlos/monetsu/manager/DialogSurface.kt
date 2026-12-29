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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.ui.text.font.FontWeight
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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.offset
import androidx.compose.ui.zIndex
import io.github.neoruaa.glasmio.glass.rememberStationaryBackdrop
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.kyant.capsule.ContinuousRoundedRectangle
import com.monetcarlos.monetsu.manager.glass.LiftedControlHost
import com.monetcarlos.monetsu.manager.glass.dialogScrollEdges
import com.monetcarlos.monetsu.manager.glass.LocalGlassHdr
import io.github.neoruaa.glasmio.core.LocalGlassAppearance
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.glass.LocalControlLensBackdrop
import io.github.neoruaa.glasmio.glass.NavigationGlassMaterial
import io.github.neoruaa.glasmio.glass.drawNavigationGlassMaterial
import io.github.neoruaa.glasmio.glass.rememberSettledBackdrop
import io.github.neoruaa.glasmio.glass.render.drawBackdrop
import io.github.neoruaa.glasmio.glass.render.effects.blur
import io.github.neoruaa.glasmio.glass.render.effects.lens
import io.github.neoruaa.glasmio.glass.rememberRasterizedBackdrop
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.emptyBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberCanvasBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.glass.trackBackdropPosition
import io.github.neoruaa.glasmio.ui.GlasmioAlertSurface
import com.monetcarlos.monetsu.manager.glass.useGlassCompatibility
import com.monetcarlos.monetsu.manager.glass.useXavierGlass
import com.monetcarlos.monetsu.manager.glass.xavierDialog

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

@Composable
internal fun DialogHeading(title: String) = Label(title, 22, weight = FontWeight.Bold)

private val dialogWidth = 420.dp

/** Center the complete card in the usable viewport, including when the keyboard opens. */
internal fun Modifier.dialogFrame(): Modifier = safeDrawingPadding().imePadding()
    .padding(horizontal = 18.dp, vertical = 14.dp).widthIn(max = dialogWidth).fillMaxWidth()

/** Both in-page and window dialogs composite the dim layer with the card in a single frame. */
@Composable
internal fun CenteredDialogHost(
    closing: () -> Boolean,
    dismiss: () -> Unit,
    dim: () -> Float,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().blockWhileClosing(closing), contentAlignment = Alignment.Center) {
        Box(Modifier.matchParentSize()
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.ModulateAlpha
                alpha = DIALOG_DIM * dim().coerceIn(0f, 1f)
            }
            .background(Color.Black)
            .focusProperties { canFocus = false }
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = dismiss)
            .semantics { hideFromAccessibility() })
        content()
    }
}

@Composable
internal fun PageGlassDialog(
    backdrop: Backdrop,
    motion: BackMotion,
    replacing: Boolean = false,
    keepDim: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Keep the sampled page stationary while the centered panel scales and fades.
    val anchor = remember(motion) { mutableStateOf<LayoutCoordinates?>(null) }
    val source = rememberStationaryBackdrop(backdrop, remember(anchor) { { anchor.value } })
    val visible = remember(motion) { derivedStateOf { motion.entrance * (1f - motion.progress) } }
    LaunchedEffect(motion) { motion.enter() }
    val pageHdr = LocalGlassHdr.current
    DisposableEffect(pageHdr) {
        onDispose { pageHdr?.refreshAfterTransition() }
    }
    CompositionLocalProvider(LocalDialogContent provides true, LocalGlassHdr provides null,
        LocalDialogVisibility provides visible) {
        LiftedControlHost(Modifier.fillMaxSize()
            .focusProperties { onExit = { cancelFocusChange() } }.focusGroup()) {
            CenteredDialogHost(
                closing = { motion.isClosing }, dismiss = motion::close,
                dim = {
                    val entered = if (replacing) 1f else motion.entrance
                    entered * if (keepDim) 1f else (1f - motion.progress)
                },
            ) {
                PageDialogSurface(
                    backdrop = source,
                    visibility = visible,
                    modifier = Modifier.dialogFrame().onPlaced { anchor.value = it }
                        .graphicsLayer {
                            applyDialogEntrance(motion.entrance)
                            translationX = 22.dp.toPx() * motion.offset
                            scaleX *= 1f - .08f * kotlin.math.abs(motion.offset)
                            scaleY = scaleX
                            alpha *= 1f - motion.progress
                        }.consumePanelTaps().semantics { dialog() },
                    content = content,
                )
            }
        }
    }
}

/**
 * In-window panels already have a measured width, a fixed sampling anchor and
 * their own transition. Only the glass layer needs an optical pass. Keep text,
 * scroll masks and controls native resolution, with a separate lens source.
 */
@Composable
private fun PageDialogSurface(
    modifier: Modifier,
    backdrop: Backdrop,
    visibility: State<Float>,
    content: @Composable ColumnScope.() -> Unit,
) {
    val appearance = LocalGlassAppearance.current
    val colors = GlasmioTheme.colors
    if (useXavierGlass) {
        val scene = if (appearance.usesBackdrop) backdrop else null
        Column(modifier.xavierDialog(scene, dialogShape, colors.isDark, paper(), false, LocalGlassDiffusion.current)
            .padding(14.dp), content = content)
    } else if (useGlassCompatibility) {
        val source = if (appearance.usesBackdrop) backdrop.classicBackdrop() else null
        Column(modifier.classicDialogGlass(source).padding(14.dp), content = content)
    } else if (appearance.usesBackdrop) {
        val source = rememberSettledBackdrop(backdrop, LocalView.current) { visibility.value >= 1f }
        // Keep underlying text from competing with the heading on busy pages.
        val coating = alertCoating(!colors.isDark, false, appearance.resolvedGlassDiffusion).let {
            it.copy(alpha = it.alpha + (if (colors.isDark) .11f else .20f))
        }
        val frost = (11f + 7f * appearance.resolvedGlassDiffusion).dp
        val lenses = rememberLayerBackdrop()
        val surface = remember(source, appearance, colors, lenses) {
            Modifier.drawBackdrop(
                backdrop = source,
                shape = { dialogShape },
                exportedBackdrop = lenses,
                shadow = null,
                samplingScale = { _, _ -> .25f },
                effects = {
                    blur(frost.toPx())
                    if (appearance.usesRefraction) lens(12.dp.toPx(), 6.dp.toPx(), depthEffect = true)
                },
                onDrawSurface = {
                    drawNavigationGlassMaterial(colors.container, colors.isDark,
                        material = NavigationGlassMaterial.RegularMedium, alpha = .18f)
                    drawRect(coating)
                },
            )
        }
        CompositionLocalProvider(LocalControlLensBackdrop provides lenses) {
            Column(modifier.then(surface).padding(14.dp), content = content)
        }
    } else {
        Column(modifier.background(colors.elevatedBackground, dialogShape).padding(14.dp), content = content)
    }
}

/** Native Dialogs keep their own window, focus handling and dismissal behavior. */
@Composable
internal fun GlassDialogPanel(
    modifier: Modifier = Modifier,
    dialogWindow: Window? = null,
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
        // Standalone authorization activities retain the platform dim and touch policy.
        val drawsOwnDim = dialogWindow == null && visibility != null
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
                if (useXavierGlass) {
                    val scene = if (page != null && transparent) source else null
                    Column(modifier.widthIn(max = dialogWidth).fillMaxWidth()
                        .xavierDialog(scene, dialogShape, GlasmioTheme.colors.isDark, paper(), systemBlur, LocalGlassDiffusion.current)
                        .padding(14.dp), content = content)
                } else if (useGlassCompatibility) {
                    val classicSource = if (page != null && transparent) source.classicBackdrop() else null
                    Column(modifier.widthIn(max = dialogWidth).fillMaxWidth()
                        .classicDialogGlass(classicSource, systemBlur).padding(14.dp), content = content)
                } else GlasmioAlertSurface(modifier.widthIn(max = dialogWidth).fillMaxWidth(), title = "",
                    backdrop = source, dimAmount = if (visibility == null) DIALOG_DIM else null, content = content)
            }
        }
    }
}

/** Keep the title and actions interactive above the blurred ends of the scrolling body. */
@Composable
internal fun FixedDialogLayout(
    padding: Dp = 22.dp,
    spacing: Dp = 12.dp,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    // GlasmioAlertSurface already supplies the outer 14dp.
    val scroll = rememberScrollState()
    val overflowing by remember(scroll) { derivedStateOf { scroll.maxValue in 1 until Int.MAX_VALUE } }
    val before = spacing + 28.dp
    val after = spacing + 44.dp
    // Include the side gutters in the recording as well as the scroll clip. The
    // inverse padding keeps the layout and touch targets at their original x.
    val gutter = padding.coerceAtLeast(14.dp)
    Column(Modifier.fillMaxWidth().padding((padding - 14.dp).coerceAtLeast(0.dp))) {
        Column(
            Modifier.fillMaxWidth().zIndex(1f).consumePanelTaps().padding(bottom = spacing),
            verticalArrangement = Arrangement.spacedBy(spacing), content = header,
        )
        // Extend the viewport behind the fixed controls. Matching scroll padding
        // preserves the visible bounds of the first/last item and the scroll range.
        // Scope the lifted lenses to the same masked scrolling body. The
        // fixed title and footer remain above the body, including press feedback.
        LiftedControlHost(
            Modifier.fillMaxWidth().weight(1f, fill = false)
                .layout { measurable, bounds ->
                    val start = before.roundToPx()
                    val extra = start + after.roundToPx()
                    val side = gutter.roundToPx()
                    val body = measurable.measure(bounds.offset(horizontal = side * 2, vertical = extra))
                    layout(body.width - side * 2, body.height - extra) { body.place(-side, -start) }
                }
                .clipToBounds()
                .then(if (overflowing) Modifier.dialogScrollEdges(before, after) else Modifier)
        ) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(scroll)
                    .padding(start = gutter, top = before, end = gutter, bottom = after),
                verticalArrangement = Arrangement.spacedBy(spacing),
                content = content,
            )
        }
        CompositionLocalProvider(LocalDialogFooter provides true) {
            Column(
                Modifier.fillMaxWidth().zIndex(1f).consumePanelTaps().padding(top = spacing),
                verticalArrangement = Arrangement.spacedBy(spacing), content = footer,
            )
        }
    }
}
