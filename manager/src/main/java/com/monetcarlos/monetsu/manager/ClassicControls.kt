package com.monetcarlos.monetsu.manager

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.*
import com.kyant.shapes.RoundedRectangle
import com.monetcarlos.monetsu.manager.glass.*
import kotlin.math.abs
import kotlin.math.roundToInt

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import io.github.neoruaa.glasmio.glass.render.Backdrop as Scene
import io.github.neoruaa.glasmio.core.LocalGlassAppearance
import io.github.neoruaa.glasmio.core.swipeBackExcluded

// Visuals from v46.26.1227 (35f6622), using the current window, settings and actions.
// Adapt the existing page recording instead of drawing the page a second time.
@Composable
internal fun Scene.classicBackdrop(): Backdrop {
    val source = this
    val background = canvasColor()
    if (!LocalGlassAppearance.current.usesBackdrop) return rememberCanvasBackdrop { drawRect(background) }
    return remember(source) { source.asKyantSource() }
}

// Adapt an existing recording without rendering a second scene.
internal fun Scene.asKyantSource(): Backdrop = object : Backdrop {
    override val isCoordinatesDependent = this@asKyantSource.isCoordinatesDependent
    override fun DrawScope.drawBackdrop(
        density: Density, coordinates: LayoutCoordinates?, layerBlock: (GraphicsLayerScope.() -> Unit)?,
    ) {
        with(this@asKyantSource) { drawBackdrop(density, coordinates, layerBlock) }
    }
}

private val cardShape46 = RoundedCornerShape(24.dp)
private val dialogGroupShape = RoundedRectangle(20.dp)
private val LocalDialogGroup = staticCompositionLocalOf { false }

@Composable internal fun ClassicBlock(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val inDialog = LocalDialogContent.current
    val shape = if (inDialog) dialogGroupShape else cardShape46
    val background = if (inDialog) colorResource(R.color.soft) else paper()
    val outline = if (inDialog) {
        Modifier.drawWithContent {
            drawContent()
            drawGlassEdge(shape)
        }
    } else Modifier
    Column(
        modifier.fillMaxWidth().clip(shape).background(background)
            .hdrOptionFill(LocalGlassHdr.current).then(outline),
    ) {
        if (inDialog) {
            CompositionLocalProvider(LocalDialogGroup provides true) { content() }
        } else {
            content()
        }
    }
}

@Composable internal fun ClassicRule() {
    val inDialog = LocalDialogContent.current
    val color = if (inDialog) ink().copy(alpha = .14f) else colorResource(R.color.divider)
    Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(if (inDialog) .8.dp else .6.dp)
        .background(color))
}

@Composable
internal fun <T> ClassicSegmentedOptions(
    options: List<T>,
    selection: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    if (options.isEmpty()) return
    val dark = isSystemInDarkTheme()
    val track = lerp(canvasColor(), ink(), if (dark) .10f else .08f)
    val thumb = if (dark) lerp(colorResource(R.color.soft), ink(), .13f) else paper()
    val index = options.indexOf(selection)
    val movingThumb = remember(options) { Animatable(index.coerceAtLeast(0).toFloat()) }
    var dragPosition by remember(options) { mutableStateOf<Float?>(null) }
    var dragFinished by remember(options) { mutableIntStateOf(0) }
    val selectedIndex by rememberUpdatedState(index)
    val select by rememberUpdatedState(onSelect)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    LaunchedEffect(movingThumb, index, dragFinished) {
        dragPosition?.let { movingThumb.snapTo(it) }
        dragPosition = null
        movingThumb.animateTo(index.coerceAtLeast(0).toFloat(), tween(durationMillis = 240))
    }
    BoxWithConstraints(
        Modifier.fillMaxWidth().swipeBackExcluded()
            .background(track, GlassCapsule)
            .padding(4.dp)
            .selectableGroup()
            .pointerInput(options, rtl) {
                fun moveThumb(x: Float) {
                    val segmentWidth = size.width.toFloat() / options.size
                    val distance = if (rtl) size.width - x else x
                    dragPosition = (distance / segmentWidth - .5f).coerceIn(0f, options.lastIndex.toFloat())
                }
                detectHorizontalDragGestures(
                    onDragStart = { moveThumb(it.x) },
                    onDragCancel = { dragFinished++ },
                    onDragEnd = {
                        val target = dragPosition?.roundToInt()
                        if (target != null && target != selectedIndex) select(options[target])
                        dragFinished++
                    },
                ) { change, _ -> moveThumb(change.position.x) }
            }
    ) {
        if (index >= 0 || dragPosition != null) {
            val segmentWidth = maxWidth / options.size
            Box(Modifier.matchParentSize()) {
                Box(
                    Modifier.offset {
                        IntOffset((segmentWidth.toPx() * (dragPosition ?: movingThumb.value)).roundToInt(), 0)
                    }
                        .width(segmentWidth).fillMaxHeight()
                        .shadow(3.dp, GlassCapsule, clip = false)
                        .background(thumb, GlassCapsule)
                        .then(if (!dark) Modifier.hdrSliderFill() else Modifier)
                )
            }
        }
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            options.forEachIndexed { optionIndex, option ->
                val selected = optionIndex == index
                val highlighted = (dragPosition?.roundToInt() ?: index) == optionIndex
                Box(
                    Modifier.weight(1f).fillMaxHeight().heightIn(min = 44.dp)
                        .clip(GlassCapsule)
                        .selectable(selected, role = Role.RadioButton) { onSelect(option) }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        label(option),
                        style = TextStyle(
                            color = if (highlighted) accent() else ink(),
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ClassicStatusFilterButton(
    label: String,
    active: Boolean,
    description: String? = null,
    onClick: () -> Unit,
) {
    val color = if (active) accent() else muted()
    Box(
        Modifier.widthIn(max = 160.dp).heightIn(min = 44.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.background(if (active) color.copy(alpha = .13f) else paper(), CircleShape)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Label(label, 13, color, FontWeight.Medium, Modifier.weight(1f, fill = false), lines = 2)
            Glyph("chevron_down", color, 14)
        }
    }
}

@Composable
internal fun <T> ClassicChoiceOptions(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        options.forEach { option ->
            val isSelected = option == selected
            Row(
                modifier = Modifier.fillMaxWidth()
                    .clip(optionShape)
                    .selectable(isSelected, role = Role.RadioButton) { onSelect(option) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Label(label(option), modifier = Modifier.weight(1f))
                if (isSelected) Glyph("check", accent(), 20)
            }
        }
    }
}

@Composable
internal fun ClassicLine(
    title: String,
    detail: String = "",
    leading: (@Composable () -> Unit)? = null,
    value: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    click: (() -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth().clip(optionShape)
            .then(if (click != null) Modifier.clickable(onClick = click) else Modifier)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            Label(title,17,weight=FontWeight.Medium)
            if (detail.isNotBlank()) Description(detail)
            if (!value.isNullOrBlank()) Label(value, 12, accent(), modifier = Modifier.padding(top = 3.dp))
        }
        if (trailing != null) trailing()
        else if (click != null) Glyph("chevron",colorResource(R.color.chevron),17)
        else Spacer(Modifier.size(17.dp))
    }
}

@Composable
internal fun ClassicSwitch(value: Boolean, title: String, optimistic: Boolean = true, toggle: (Boolean) -> Unit) {
    val base = if (kyantGlassEffects && LocalDialogGroup.current) colorResource(R.color.soft) else paper()
    val current = rememberUpdatedState(value)
    val act = rememberUpdatedState(toggle)
    val view = LocalView.current
    val change = remember(view) { { v:Boolean ->
        if (v != current.value) {
            view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
            act.value(v)
        }
    } }
    LiquidToggle({ current.value }, change, base, Modifier.swipeBackExcluded().semantics {
        contentDescription = title
        role = Role.Switch
        toggleableState = androidx.compose.ui.state.ToggleableState(value)
        onClick { change(!value); true }
    }, optimistic = optimistic)
}

@Composable internal fun ClassicDock(tab: Int, tabs: List<DockTab>, choose: (Int) -> Unit, back: Backdrop, modifier: Modifier) {
    val selectedTab = rememberUpdatedState(tab)
    val callback = rememberUpdatedState(choose)
    val read = remember(tabs) { { tabs.indexOfFirst { it.page == selectedTab.value }.coerceAtLeast(0) } }
    val write = remember(tabs) { { index: Int -> tabs[index].page.let { if (it != selectedTab.value) callback.value(it) } } }
    val visibleSelection = tabs.any { it.page == tab }
    val normal = ink()
    val selectedColor = if (AccentPreference.Interface.color != null) accent()
        else if (isSystemInDarkTheme()) Color(0xFF0091FF) else Color(0xFF0088FF)
    LiquidBottomTabs(read, write, back, tabs.size, modifier, showSelection = visibleSelection) { selection, reflection, lensBlend ->
        val blend = rememberUpdatedState(lensBlend)
        val safeForeground = !kyantGlassEffects && (GlassCompatibility.stableVendorFamily || GlassCompatibility.needsStableOptics)
        tabs.forEachIndexed { i, item ->
            val strength by remember(selection,i,safeForeground) { derivedStateOf {
                (1f - abs(selection() - i).coerceAtMost(1f)) * (if (safeForeground) 1f else 1f - blend.value())
            } }
            val color = if (reflection) selectedColor else lerp(normal, selectedColor, if (visibleSelection) strength else 0f)
            val inheritedScale = LocalLiquidBottomTabScale.current
            CompositionLocalProvider(LocalLiquidBottomTabScale provides {
                if (safeForeground) 1f + .20f * strength * blend.value() else inheritedScale()
            }) {
                LiquidBottomTab({write(i)},Modifier.semantics(mergeDescendants=true) { selected = tab == item.page },!reflection) {
                    Glyph(item.icon,color)
                    Label(stringResource(item.label),11,color,FontWeight.Medium,lines=1)
                }
            }
        }
    }
}

@Composable
internal fun ClassicPageHeaderIconButton(label: String, icon: String, onClick: () -> Unit, hdrForeground: Boolean = false) {
    val surface = canvasColor()
    val backdrop = rememberCanvasBackdrop { drawRect(surface) }
    LiquidIconButton(backdrop, label, isSystemInDarkTheme(), onClick, hdrForeground = hdrForeground) {
        Glyph(icon)
    }
}


@Composable
internal fun ClassicButton(
    onClick: () -> Unit, modifier: Modifier, enabled: Boolean, tone: ButtonTone,
    compact: Boolean, content: @Composable RowScope.() -> Unit,
) {
    val inGroup = LocalDialogGroup.current
    val soft = colorResource(R.color.soft)
    val base = if (inGroup) soft else paper()
    val scene = rememberCanvasBackdrop { drawRect(base) }
    val fill = when (tone) {
        ButtonTone.Primary -> actionFill(tone) ?: accent()
        ButtonTone.Destructive, ButtonTone.DestructivePrimary -> Color(0xFFD63C35)
        ButtonTone.Glass -> paper()
        else -> if (inGroup) lerp(soft, ink(), if (isSystemInDarkTheme()) .13f else .09f) else soft
    }
    LiquidButton(
        onClick, scene, modifier.swipeBackExcluded(), enabled = enabled, compact = compact,
        surfaceColor = fill, contentPadding = if (compact) 10.dp else 12.dp,
        castShadow = tone == ButtonTone.Primary || tone == ButtonTone.DestructivePrimary,
        content = content,
    )
}
