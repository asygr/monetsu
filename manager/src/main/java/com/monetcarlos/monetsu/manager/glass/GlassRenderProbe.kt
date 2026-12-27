package com.monetcarlos.monetsu.manager.glass

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule
import io.github.neoruaa.glasmio.glass.NativeControlLensStyle
import io.github.neoruaa.glasmio.glass.nativeControlLens
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.glass.render.drawPlainBackdrop
import io.github.neoruaa.glasmio.glass.render.highlight.NativeVibrantColorMatrix
import io.github.neoruaa.glasmio.glass.render.highlight.NativeVibrantColorMatrixBlender
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

// Only this synthetic swatch is recorded. It is never drawn into the window.
// Test the normal renderer even if a prior launch selected compatibility mode.
@Composable
internal fun GlassRenderProbe() {
    if (!GlassCompatibility.probePending || Build.VERSION.SDK_INT < 33) return
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        ready = true
    }
    if (!ready) return
    val layer = rememberGraphicsLayer()
    val recorded = remember { CompletableDeferred<Unit>() }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        ProbeSwatch(Modifier.requiredSize(112.dp, 56.dp).drawWithContent {
            try {
                layer.record { this@drawWithContent.drawContent() }
                recorded.complete(Unit)
            } catch (failure: RuntimeException) {
                recorded.completeExceptionally(failure)
            }
        })
    }
    LaunchedEffect(layer) {
        val bad = try {
            withTimeoutOrNull(2000L) {
                recorded.await()
                val pixels = layer.toImageBitmap().toPixelMap()
                fun green(x: Int, y: Int) = (pixels[x * pixels.width / 112, y * pixels.height / 56].green * 255).toInt()
                // Compare patches, ignoring isolated antialiasing or color rounding.
                fun median(cx: Int, cy: Int) = (-2..2).flatMap { dx ->
                    (-2..2).map { dy -> green(cx + 2 * dx, cy + 2 * dy) }
                }.sorted()[12]
                val base = median(84, 46)
                val slider = median(28, 20)
                val dock = median(84, 20)
                val edge = median(28, 46)
                Log.i("GlassProbe", "reference=$base slider=$slider dock=$dock edge=$edge")
                if (base !in 200..245) null
                else slider < base - 75 || dock < base - 75 || edge < base - 18
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null // Unsupported readback is not evidence of a driver failure.
        }
        if (bad == null) Log.i("GlassProbe", "Readback unavailable, keeping device default or last result")
        GlassCompatibility.completeProbe(bad)
    }
}

@Composable
private fun ProbeSwatch(modifier: Modifier) {
    val source = rememberLayerBackdrop()
    Box(modifier) {
        Box(Modifier.matchParentSize().layerBackdrop(source, reuseContent = true).background(Color(0xFFE2E2E6)))
        // White reference field with a raised slider and a resting tab.
        Box(Modifier.offset(6.dp, 6.dp).requiredSize(44.dp, 28.dp).drawPlainBackdrop(
            backdrop = source, shape = { Capsule() },
            effects = { nativeControlLens(NativeControlLensStyle.SliderThumb, 1f, false, tint = Color.Green) },
        ))
        Box(Modifier.offset(62.dp, 6.dp).requiredSize(44.dp, 28.dp).drawPlainBackdrop(
            backdrop = source, shape = { Capsule() },
            effects = { nativeControlLens(NativeControlLensStyle.TabBarIndicator, 0f, false) },
        ))
        if (Build.VERSION.SDK_INT >= 36) {
            val paint = remember { try { highlightPaint() } catch (_: RuntimeException) { android.graphics.Paint() } }
            Box(Modifier.matchParentSize().drawWithContent {
                drawIntoCanvas {
                    it.nativeCanvas.drawRect(6.dp.toPx(), 39.dp.toPx(), 50.dp.toPx(), 53.dp.toPx(), paint)
                }
            })
        }
    }
}

@RequiresApi(36)
private fun highlightPaint() = android.graphics.Paint().apply {
    color = 0x66FFFFFF
    val blender = NativeVibrantColorMatrixBlender()
    blender.prepare(NativeVibrantColorMatrix.RegularHighlight)
    xfermode = blender.shader
}
