package com.monetcarlos.monetsu.manager

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.core.IosTypography
import io.github.neoruaa.glasmio.ui.glasmioTitleTransition

// Same measured first item and optics as Glasmio 0.1.8 SampleLargeTitle.
@Composable
internal fun ScrollingTitle(title: String, progress: State<Float>) {
    Text(title, color = ink(), style = IosTypography.largeTitle, fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth().glasmioTitleTransition(large = true) { progress.value }
            .offset(y = (-10).dp).padding(horizontal = 4.dp, vertical = 6.dp))
}

@Composable
internal fun RowScope.InlineTitle(title: String, progress: State<Float>, alignToStart: Boolean) {
    val window = LocalWindowInfo.current
    val visible by remember(progress) { derivedStateOf { progress.value > 0f } }
    if (!visible) {
        Spacer(Modifier.weight(1f))
        return
    }
    // Keep the apps title on the large title’s start inset even when its three
    // actions change. Other pages center in the window within the available row.
    Text(title, color = ink(), style = IosTypography.headline, maxLines = 1, overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).layout { measurable, constraints ->
            val text = measurable.measure(constraints.copy(minWidth = 0))
            val center = window.containerSize.width / 2 - 21.dp.roundToPx()
            val x = if (alignToStart) 0 else (center - text.width / 2).coerceIn(0, constraints.maxWidth - text.width)
            layout(constraints.maxWidth, text.height) { text.placeRelative(x, 0) }
        }.glasmioTitleTransition(large = false) { progress.value })
}
