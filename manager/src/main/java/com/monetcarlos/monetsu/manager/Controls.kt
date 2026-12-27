package com.monetcarlos.monetsu.manager

import android.content.pm.ApplicationInfo
import androidx.annotation.StringRes
import io.github.neoruaa.glasmio.core.*
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.glass.GlasmioBackdropProvider
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberCanvasBackdrop
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.*
import io.github.neoruaa.glasmio.scaffold.GlasmioProgressIndicator
import io.github.neoruaa.glasmio.scaffold.GlasmioNavigationScrollState

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.kyant.shapes.RoundedRectangle
import com.monetcarlos.monetsu.manager.glass.*
import com.monetcarlos.monetsu.manager.utils.AppIconCache
import kotlinx.coroutines.withContext

@Composable internal fun ink() = colorResource(R.color.ink)
@Composable internal fun muted() = colorResource(R.color.muted)
@Composable internal fun accent(): Color {
    val custom = AccentPreference.color ?: return colorResource(R.color.link)
    val background = colorResource(R.color.soft)
    return remember(custom, background) { readableColor(custom, background) }
}
@Composable internal fun paper() = colorResource(R.color.surface)
@Composable internal fun canvasColor() = colorResource(R.color.page)
internal val ControlGap = 10.dp
internal val cardShape = RoundedRectangle(26.dp)
internal val optionShape = RoundedRectangle(14.dp)

@Composable
internal fun MonetTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val tint = if (AccentPreference.color != null) accent()
        else if (dark) Color(0xFF0091FF) else Color(0xFF0088FF)
    val scheme = remember(dark, tint) { glasmioColorScheme(dark, tint) }
    val settings = rememberInterfaceSettings()
    CompositionLocalProvider(LocalInterfaceSettings provides settings) {
        GlasmioTheme(isDark = dark, colorScheme = scheme, appearance = settings.glass) {
            // Scrolling controls must never sample the layer that contains themselves.
            GlasmioBackdropProvider(rememberCanvasBackdrop(canvasColor()), content)
        }
    }
}

@Composable
internal fun MonetScreen(content: @Composable () -> Unit) = MonetTheme {
    GlasmioTextSelectionHost(
        labels = GlasmioTextSelectionLabels(
            cut = stringResource(android.R.string.cut),
            copy = stringResource(android.R.string.copy),
            paste = stringResource(android.R.string.paste),
            selectAll = stringResource(android.R.string.selectAll),
            autofill = stringResource(android.R.string.autofill),
            more = stringResource(R.string.ms_details),
            expanded = stringResource(R.string.ms_hide_details),
            collapsed = stringResource(R.string.ms_details),
        ),
    ) {
        Box(Modifier.fillMaxSize()) {
            content()
            if (LocalInterfaceSettings.current.fps) FrameCounter()
        }
    }
}

@Composable internal fun Label(value: String, size: Int = 16, color: Color = ink(),
    weight: FontWeight = FontWeight.Normal, modifier: Modifier = Modifier, lines: Int = Int.MAX_VALUE) =
    BasicText(value, modifier, style = TextStyle(color = color, fontSize = size.sp, lineHeight = (size * 1.36f).sp,
        fontWeight = weight), maxLines = lines, overflow = TextOverflow.Ellipsis)

@Composable
internal fun AppListProgress(modifier: Modifier = Modifier, @StringRes message: Int = R.string.ms_loading_apps) {
    Row(
        modifier.padding(vertical = 4.dp).semantics(mergeDescendants = true) {
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GlasmioProgressIndicator(color = muted(), size = 20.dp)
        Label(stringResource(message), 14, muted())
    }
}

@Composable internal fun Glyph(name: String, color: Color = ink(), side: Int = 23) {
    val context = LocalContext.current
    val glyph = remember(context,name) { StudioUi.Glyph(context, name, color.toArgb()) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(Modifier.size(side.dp)) {
        glyph.tint(color.toArgb())
        glyph.drawAt(drawContext.canvas.nativeCanvas, size.width, size.height, rtl)
    }
}

@Composable internal fun Tile(icon: String, color: Color) {
    Box(Modifier.size(36.dp).background(Brush.verticalGradient(listOf(lerp(color, Color.White, .19f),color)),
        RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) { Glyph(icon,Color.White,21) }
}

@Composable
internal fun AppRowIcon(app: ApplicationInfo, placeholderColor: Color) {
    val context = LocalContext.current.applicationContext
    val icon by produceState<ImageBitmap?>(null, app.uid, app.packageName, app.sourceDir) {
        value = withContext(AppIconCache.dispatcher()) {
            runCatching {
                AppIconCache.getOrLoadBitmap(context, app, app.uid / 100000, 120)?.asImageBitmap()
            }.getOrNull()
        }
    }
    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
        val bitmap = icon
        if (bitmap != null) {
            Image(bitmap, contentDescription = null, modifier = Modifier.fillMaxSize())
        } else {
            Tile("app_grid", placeholderColor)
        }
    }
}

@Composable internal fun Block(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val surface = if (LocalDialogContent.current) colorResource(R.color.soft) else GlasmioTheme.colors.elevatedBackground
    CompositionLocalProvider(LocalGlassColors provides GlasmioTheme.colors.copy(elevatedBackground = surface)) {
        GlasmioGroupedList(modifier) {
            GlasmioBackdropProvider(rememberCanvasBackdrop(surface)) {
                Column(Modifier.fillMaxWidth().hdrOptionFill(LocalGlassHdr.current), content = content)
            }
        }
    }
}

@Composable internal fun Rule() {
    Box(Modifier.fillMaxWidth().height(1.dp)
        .glasmioGroupedListSeparator(GlasmioTheme.colors.separator, horizontalInset = 20.dp))
}

@Composable
internal fun <T> FilterOptions(
    options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit,
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
        .padding(horizontal = 4.dp, vertical = 4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ControlGap)) {
        options.forEach { option ->
            val active = option == selected
            GlasmioButton(
                onClick = { onSelect(option) },
                modifier = Modifier.semantics { this.selected = active },
                emphasis = if (active) GlassEmphasis.Prominent else GlassEmphasis.Regular,
                size = GlasmioButtonSize.Medium,
            ) { Label(label(option), 14, if (active) Color.White else ink(), lines = 1) }
        }
    }
}

@Composable
internal fun <T> SegmentedOptions(
    options: List<T>, selection: T, label: @Composable (T) -> String, onSelect: (T) -> Unit,
) {
    if (options.isEmpty()) return
    val labels = options.map { it to label(it) }
    GlasmioSegmentedControl(
        items = labels, selected = selection, onSelected = onSelect, modifier = Modifier.fillMaxWidth(),
        height = 44.dp, deferSelection = true,
    ) { option, active ->
        BasicText(labels.first { it.first == option }.second,
            style = TextStyle(color = ink(), fontSize = 13.sp, lineHeight = 16.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                textAlign = TextAlign.Center), maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun StatusFilterButton(label: String, active: Boolean, description: String? = null, onClick: () -> Unit) {
    val color = if (active) Color.White else ink()
    GlasmioButton(
        onClick = onClick,
        modifier = Modifier.widthIn(max = 160.dp).semantics {
            if (description != null) contentDescription = description
        },
        emphasis = if (active) GlassEmphasis.Prominent else GlassEmphasis.Regular,
        size = GlasmioButtonSize.Medium,
    ) {
        Label(label, 13, color, FontWeight.Medium, Modifier.weight(1f, fill = false), lines = 2)
        Glyph("chevron_down", color, 14)
    }
}

@Composable
internal fun <T> ChoiceOptions(
    options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit,
) {
    Block(Modifier.selectableGroup()) {
        options.forEachIndexed { index, option ->
            val active = option == selected
            GlasmioListRow(
                titleContent = { GlasmioListRowText(label(option), Modifier.fillMaxWidth(), maxLines = 2) },
                modifier = Modifier.selectable(active, role = Role.RadioButton) { onSelect(option) },
                showTopSeparator = index > 0,
                trailing = { if (active) Glyph("check", accent(), 20) },
            )
        }
    }
}

@Composable
internal fun Line(
    title: String, detail: String = "", leading: (@Composable () -> Unit)? = null,
    value: String? = null, click: (() -> Unit)? = null,
) {
    val secondary: (@Composable () -> Unit)? = if (detail.isBlank() && value.isNullOrBlank()) null else {
        {
            if (detail.isNotBlank()) GlasmioListRowText(detail, Modifier.fillMaxWidth(), secondary = true, maxLines = Int.MAX_VALUE)
            if (!value.isNullOrBlank()) Label(value, 12, accent(), modifier = Modifier.padding(top = 3.dp))
        }
    }
    GlasmioListRow(
        titleContent = { GlasmioListRowText(title, Modifier.fillMaxWidth(), maxLines = 2) },
        subtitleContent = secondary, leading = leading, onClick = click, showTopSeparator = false,
    )
}

@Composable internal fun Action(text: String, modifier: Modifier = Modifier, primary: Boolean = false,
    danger: Boolean = false, click: () -> Unit) {
    if (LocalDialogContent.current) {
        val role = when {
            danger -> GlasmioAlertButtonRole.Destructive
            primary -> GlasmioAlertButtonRole.Default
            else -> GlasmioAlertButtonRole.Cancel
        }
        GlasmioAlertButton(text, click, modifier, role) {
            val color = when {
                danger -> GlasmioTheme.colors.destructive
                primary -> Color.White
                else -> GlasmioTheme.colors.content
            }
            Label(text, 16, color, FontWeight.SemiBold, lines = 2)
        }
    } else {
        GlasmioButton(
            onClick = click, modifier = modifier.hdrGlassHighlight(LocalGlassHdr.current),
            emphasis = if (primary || danger) GlassEmphasis.Prominent else GlassEmphasis.Regular,
            destructive = danger,
        ) {
            Label(text, 16, if (primary || danger) Color.White else accent(), FontWeight.SemiBold, lines = 2)
        }
    }
}

@Composable
internal fun Switch(value: Boolean, title: String, optimistic: Boolean = true, toggle: (Boolean) -> Unit) {
    val view = LocalView.current
    GlasmioSwitch(
        checked = value, modifier = Modifier.semantics { contentDescription = title },
        optimistic = optimistic,
        onCheckedChange = { next ->
            if (next != value) {
                view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                toggle(next)
            }
        },
    )
}

internal enum class DockTab(val page: Int, val label: Int, val icon: String) {
    HOME(0, R.string.ms_home, "home"),
    APPS(1, R.string.ms_apps, "app_grid"),
    PLUGINS(3, R.string.ms_tools_addons_tab, "plug"),
    TERMINAL(4, R.string.ms_tools_terminal, "code"),
    SETTINGS(2, R.string.ms_settings, "gear"),
}

@Composable internal fun Dock(tab: Int, tabs: List<DockTab>, choose: (Int) -> Unit, back: Backdrop,
    scroll: GlasmioNavigationScrollState, modifier: Modifier) {
    if (tabs.isEmpty()) return
    GlasmioNavigationBar(
        items = tabs.map { GlasmioTabItem(it.page, stringResource(it.label), SfSymbol(it.icon)) },
        selectedKey = tab,
        onSelected = { if (it != tab) choose(it) },
        onExpand = scroll::expand,
        compactProgress = scroll.compactProgress,
        compactSize = CompactBottomControlSize,
        modifier = modifier.hdrGlassHighlight(LocalGlassHdr.current),
        backdrop = back,
    )
}

@Composable
internal fun PageBackButton(back: () -> Unit) {
    PageHeaderIconButton(stringResource(R.string.ms_back), "back", back, hdrForeground = true)
}

@Composable
internal fun RefreshIconButton(onClick: () -> Unit) {
    PageHeaderIconButton(stringResource(R.string.ms_refresh), "refresh", onClick)
}

@Composable
internal fun PageHeaderIconButton(label: String, icon: String, onClick: () -> Unit,
    hdrForeground: Boolean = false, color: Color = ink()) {
    GlasmioIconButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label }
            .hdrGlassHighlight(LocalGlassHdr.current, foreground = hdrForeground),
        nativeNavigationFlex = true,
    ) { Glyph(icon, color) }
}

@Composable
internal fun Page(title: String, back: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ScrollViewport { top, bottom ->
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 18.dp, top = top + 18.dp, end = 18.dp, bottom = bottom),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PageBackButton(back)
            Label(title, 32, weight = FontWeight.Bold)
            content()
        }
    }
}
