package com.monetcarlos.monetsu.manager

import android.os.Bundle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.monetcarlos.monetsu.manager.glass.GlassHdr
import com.monetcarlos.monetsu.manager.glass.LocalGlassHdr
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioNavigationScrollState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HdrSettingsActivity : SubpageActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSubpage {
            val title = R.string.ms_hdr_settings
            ShakeGuide(lifecycle, title, R.string.ms_hdr_settings_hint)
            val hdr = checkNotNull(LocalGlassHdr.current)
            val scroll = rememberScrollState()
            val scope = rememberCoroutineScope()
            val preview = remember(scope) { DockPreview(scope) }
            ScrollViewport(
                scroll = scroll,
                header = { PageTitleBar(stringResource(title), ::returnToParent) },
                overlay = { backdrop, bottom ->
                    AnimatedVisibility(
                        visible = preview.visible && hdr.highlightsEnabled,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        enter = fadeIn(tween(110)), exit = fadeOut(tween(160)),
                    ) {
                        val hidden = remember {
                            MonetSUSettings.getPreferences().getStringSet(HIDDEN_DOCK_TABS_KEY, null).orEmpty().toSet()
                        }
                        val dockScroll = rememberGlasmioNavigationScrollState(scrollState = scroll, enabled = false)
                        // Keep the live preview clear of the slider on short screens.
                        val inset = with(LocalDensity.current) {
                            if (preview.spaceBelow.toDp() < bottom + 96.dp) preview.spaceAbove.toDp() else bottom
                        }
                        Box(Modifier.behindModal(true)) {
                            PageDock(DockTab.SETTINGS.page, hidden, backdrop, dockScroll, inset) {}
                            Box(Modifier.matchParentSize().consumePanelTaps())
                        }
                    }
                },
            ) { top, bottom ->
                Column(
                    Modifier.fillMaxSize().verticalScroll(scroll)
                        .padding(start = 17.dp, top = top, end = 17.dp, bottom = bottom),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    HdrControls(hdr, preview)
                }
            }
        }
    }
}

private class DockPreview(private val scope: CoroutineScope) {
    var visible by mutableStateOf(false)
        private set
    var spaceBelow by mutableIntStateOf(0)
    var spaceAbove by mutableIntStateOf(0)
    private var dismissal: Job? = null

    fun adjust(dragging: Boolean) {
        dismissal?.cancel()
        visible = true
        dismissal = if (dragging) null else scope.launch {
            delay(650)
            visible = false
        }
    }
}

@Composable
private fun HdrControls(hdr: GlassHdr, preview: DockPreview) {
    Block {
        PreferenceFlag(MonetSUSettings.GLASS_HDR_HIGHLIGHTS, true,
            R.string.ms_hdr_glass, R.string.ms_hdr_glass_hint, hdr::applyPreferences)
        Rule()
        HdrBrightnessSetting(stringResource(R.string.ms_hdr_button_brightness), hdr.buttons, hdr.highlightsEnabled)
        Rule()
        HdrBrightnessSetting(stringResource(R.string.ms_hdr_header_brightness), hdr.header, hdr.highlightsEnabled)
        Rule()
        HdrBrightnessSetting(stringResource(R.string.ms_hdr_header_edge_brightness), hdr.headerEdge, hdr.highlightsEnabled)
        Rule()
        Box(Modifier.onGloballyPositioned {
            val distanceToTop = it.findRootCoordinates().size.height - it.positionInRoot().y.toInt()
            preview.spaceAbove = distanceToTop
            preview.spaceBelow = distanceToTop - it.size.height
        }) {
            HdrBrightnessSetting(stringResource(R.string.ms_hdr_dock_brightness), hdr.dock,
                hdr.highlightsEnabled, onAdjusting = preview::adjust)
        }
    }
    Block {
        PreferenceFlag(MonetSUSettings.HDR_SLIDERS, MonetSUSettings.DEFAULT_HDR_SLIDERS,
            R.string.ms_hdr_sliders, R.string.ms_hdr_sliders_hint, hdr::applyPreferences)
        Rule()
        HdrBrightnessSetting(stringResource(R.string.ms_hdr_slider_brightness), hdr.slider, hdr.slidersEnabled)
    }
    Block {
        PreferenceFlag(MonetSUSettings.HDR_OPTION_BACKGROUNDS, MonetSUSettings.DEFAULT_HDR_OPTION_BACKGROUNDS,
            R.string.ms_hdr_options, R.string.ms_hdr_options_hint, hdr::applyPreferences)
    }
    if (!hdr.supported()) {
        OptionNote(stringResource(R.string.ms_hdr_unavailable))
    }
}
