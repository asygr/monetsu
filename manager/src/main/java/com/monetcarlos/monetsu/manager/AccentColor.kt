package com.monetcarlos.monetsu.manager

import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.ui.GlasmioTextField
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

internal enum class AccentPreference(val key: String) {
    Interface("accent_color_hex"),
    Tracks("track_color_hex"),
    Slider("slider_color_hex"),
    Switch("switch_color_hex");

    companion object {
        private val format = Regex("[0-9a-fA-F]{6}")
        fun parse(value: String): Color? =
            value.removePrefix("#").takeIf { it.matches(format) }
                ?.toInt(16)?.let { Color(it or 0xff000000.toInt()) }
    }

    private val preferences by lazy { MonetSUSettings.getPreferences() }
    private var stored by mutableStateOf<String?>(null)
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, changed ->
        if (changed == key || changed == null) stored = prefs.getString(key, null)
    }
    private val initialized by lazy {
        preferences.registerOnSharedPreferenceChangeListener(listener)
        stored = preferences.getString(key, null)
    }

    val hex: String?
        get() {
            initialized
            // Preserve a shared colour from an older install until that particular
            // control is edited. An explicit reset must not revive the shared value.
            return if (this == Slider || this == Switch) independentColor(stored, Tracks.hex) else stored
        }

    val color: Color? get() = hex?.let { parse(it) }

    fun set(value: String?) {
        val resetOverride = (this == Slider || this == Switch) && Tracks.hex != null
        preferences.edit().putString(key, value ?: if (resetOverride) "" else null).apply()
    }
}

internal fun independentColor(override: String?, shared: String?): String? =
    (override ?: shared)?.takeIf { it.isNotEmpty() }

@Composable
internal fun trackColor(): Color = AccentPreference.Switch.color ?: defaultTrackColor()

@Composable
private fun defaultSliderColor() =
    if (GlasmioTheme.colors.isDark) Color(0xFF0091FF) else Color(0xFF0088FF)

@Composable
internal fun sliderColor(): Color = AccentPreference.Slider.color ?: defaultSliderColor()

@Composable
private fun defaultTrackColor() =
    if (GlasmioTheme.colors.isDark) Color(0xFF30D158) else Color(0xFF34C759)

@Composable
internal fun AccentSample(color: Color) {
    Box(Modifier.size(20.dp).background(color, CircleShape)
        .border(1.dp, ink().copy(alpha = .12f), CircleShape))
}

internal fun readableColor(color: Color, background: Color): Color {
    if (contrast(color, background) >= 4.5f) return color
    val opposite = if (contrast(Color.Black, background) > contrast(Color.White, background)) Color.Black else Color.White
    var low = 0f
    var high = 1f
    repeat(12) {
        val mix = (low + high) / 2
        if (contrast(lerp(color, opposite, mix), background) >= 4.5f) high = mix else low = mix
    }
    return lerp(color, opposite, high)
}

private fun contrast(first: Color, second: Color): Float {
    val a = first.luminance()
    val b = second.luminance()
    return (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
}

private val swatches = listOf("#1668CD", "#00845D", "#8752CF", "#B63F70", "#AF521F")

@Composable
internal fun AccentColorOptions(preference: AccentPreference, close: () -> Unit) {
    val default = when (preference) {
        AccentPreference.Slider -> defaultSliderColor()
        AccentPreference.Switch, AccentPreference.Tracks -> defaultTrackColor()
        AccentPreference.Interface -> androidx.compose.ui.res.colorResource(R.color.link)
    }
    var input by rememberSaveable(preference) { mutableStateOf(preference.hex.orEmpty()) }
    val custom = AccentPreference.parse(input)
    val hint = stringResource(R.string.ms_accent_hex_hint)
    Label(hint, 14, muted())
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceBetween) {
        for (hex in swatches) {
            val swatch = checkNotNull(AccentPreference.parse(hex))
            val selected = custom == swatch
            GlasmioIconButton(
                onClick = { input = hex },
                modifier = Modifier.semantics { contentDescription = hex; this.selected = selected },
                size = 40.dp,
            ) {
                Box(
                    Modifier.size(34.dp).background(swatch, CircleShape)
                        .border(1.dp, ink().copy(alpha = .15f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) Glyph("check", readableColor(Color.White, swatch), 17)
                }
            }
        }
    }
    InputFrame {
        GlasmioTextField(
            value = input, onValueChange = { input = it },
            modifier = Modifier.semantics { contentDescription = hint },
            placeholder = "#%06X".format(default.toArgb() and 0xffffff),
            trailing = {
                AccentSample(custom ?: default)
            },
        )
    }
    if (custom != null) {
        Action(stringResource(R.string.ms_accent_apply), Modifier.fillMaxWidth(), primary = true) {
            preference.set("#" + input.removePrefix("#").uppercase())
            close()
        }
    } else if (input.isNotEmpty()) {
        Description(stringResource(R.string.ms_accent_invalid))
    }
    if (preference.hex != null) {
        Action(stringResource(R.string.ms_accent_default), Modifier.fillMaxWidth()) {
            preference.set(null)
            close()
        }
    }
}
