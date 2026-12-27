@file:Suppress("UNUSED_PARAMETER")

package io.github.neoruaa.glasmio.icons

import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.monetcarlos.monetsu.manager.Glyph
import io.github.neoruaa.glasmio.core.LocalGlassColors

// The Glasmio control slots draw MonetSU artwork. No external font or symbol data.
internal val LocalSfToolbarSymbols = staticCompositionLocalOf { false }
internal val LocalSfIconVariableWeight = compositionLocalOf<Float?> { null }
internal val LocalOptionTrailingIconInset = staticCompositionLocalOf { 0.dp }
internal val LocalGlasmioSymbolTypeface = staticCompositionLocalOf<Typeface?> { null }

data class SfSymbol(val name: String) {
    // Used only by the optional font-based measurement path, disabled above.
    val codePoint get() = 0
    companion object { val Search = SfSymbol("search") }
}

@Composable
internal fun SfIcon(
    symbol: SfSymbol, contentDescription: String?, modifier: Modifier = Modifier,
    tint: Color = LocalGlassColors.current.content, size: Dp = 22.dp,
    fontSize: TextUnit = TextUnit.Unspecified, weight: FontWeight? = null, mirrored: Boolean = false,
    fontFeatureSettings: String? = null, fitGlyphToBounds: Boolean = true, inkHeight: Dp? = null,
) = SfIcon(symbol.name, contentDescription, modifier, tint, size)

@Composable
internal fun SfIcon(
    systemName: String, contentDescription: String?, modifier: Modifier = Modifier,
    tint: Color = LocalGlassColors.current.content, size: Dp = 22.dp,
    fontSize: TextUnit = TextUnit.Unspecified, weight: FontWeight? = null, mirrored: Boolean = false,
    fontFeatureSettings: String? = null, fitGlyphToBounds: Boolean = true, inkHeight: Dp? = null,
) {
    val icon = when (systemName) {
        "magnifyingglass" -> "search"
        "xmark", "xmark.circle" -> "close"
        "chevron.forward", "chevron.right" -> "chevron"
        "chevron.left" -> "back"
        "chevron.down" -> "chevron_down"
        "checkmark" -> "check"
        "scissors" -> "cut"
        "document.on.document" -> "copy"
        "document.on.clipboard", "character" -> "file"
        "square.dashed" -> "scan"
        else -> systemName
    }
    Box(Modifier.offset(x = -LocalOptionTrailingIconInset.current).then(modifier).size(size)
        .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center) {
        if (icon == "progress.indicator") {
            Canvas(Modifier.fillMaxSize()) {
                val radius = this.size.minDimension / 2f
                repeat(8) { i ->
                    rotate(45f * i) {
                        drawLine(tint, center - Offset(0f, radius * .48f), center - Offset(0f, radius * .88f),
                            strokeWidth = radius * .2f, cap = StrokeCap.Round)
                    }
                }
            }
        } else Glyph(icon, tint, size.value.toInt())
    }
}

@Composable
internal fun SfLeadingCheckmark(size: Dp, weight: FontWeight, tint: Color, modifier: Modifier = Modifier) =
    SfIcon("checkmark", null, modifier, tint, size)
