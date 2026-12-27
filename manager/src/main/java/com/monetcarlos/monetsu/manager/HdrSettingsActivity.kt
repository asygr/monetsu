package com.monetcarlos.monetsu.manager

import android.content.Intent
import android.os.Bundle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.monetcarlos.monetsu.manager.glass.GlassHdr
import com.monetcarlos.monetsu.manager.glass.LocalGlassHdr
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioNavigationScrollState

class HdrSettingsActivity : SubpageActivity() {
    companion object {
        internal const val EXTRA_PAGE = "dock_page"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val hidden = MonetSUSettings.getPreferences().getStringSet(HIDDEN_DOCK_TABS_KEY, null).orEmpty().toSet()
        showSubpage {
            val title = R.string.ms_hdr_settings
            ShakeGuide(lifecycle, title, R.string.ms_hdr_settings_hint)
            val hdr = checkNotNull(LocalGlassHdr.current)
            val scroll = rememberScrollState()
            // The real navigation bar stays expanded as a live preview, including
            // when the user normally lets it collapse while scrolling.
            val dockScroll = rememberGlasmioNavigationScrollState(scrollState = scroll, enabled = false)
            ScrollViewport(
                header = { PageTitleBar(stringResource(title), ::returnToParent) },
                dock = { backdrop, bottom ->
                    PageDock(DockTab.SETTINGS.page, hidden, backdrop, dockScroll, bottom) { page ->
                        setResult(RESULT_OK, Intent().putExtra(EXTRA_PAGE, page))
                        returnToParent()
                    }
                },
            ) { top, bottom ->
                Column(
                    Modifier.fillMaxSize().verticalScroll(scroll)
                        .padding(start = 17.dp, top = top, end = 17.dp, bottom = bottom),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    HdrControls(hdr)
                }
            }
        }
    }
}

@Composable
private fun HdrControls(hdr: GlassHdr) {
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
        HdrBrightnessSetting(stringResource(R.string.ms_hdr_dock_brightness), hdr.dock, hdr.highlightsEnabled)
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
        OptionNote(stringResource(R.string.ms_hdr_unavailable), 13)
    }
}
