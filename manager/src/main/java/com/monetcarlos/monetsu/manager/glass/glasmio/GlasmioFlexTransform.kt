/*
 * Copyright 2026 NEORUAA and contributors.
 * Adapted from Glasmio v0.1.7, Apache License 2.0.
 * https://github.com/NEORUAA/Glasmio (43e47b599e5d5765185e427be29cb29784381142)
 * Modified for MonetSU's existing Android/Compose host.
 */
package com.monetcarlos.monetsu.manager.glass.glasmio

import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.lerp
import kotlin.math.*
internal fun nativeFlexSizeProgress(size: Size, density: Float): Float =
    if (size.maxDimension / density < 120f) 0f
    else ((size.minDimension / density - 44f) / 116f).coerceIn(0f, 1f)

internal fun nativeFlexLiftPoints(size: Size, density: Float): Float =
    16f - 12f * nativeFlexSizeProgress(size, density)

internal fun nativePressDodgeGain(isDark: Boolean, tint: Color?, clear: Boolean): Float {
    val white = if (tint != null) {
        val rgb = tint.convert(ColorSpaces.Srgb)
        val luma = (.2126f * rgb.red + .7152f * rgb.green + .0722f * rgb.blue).coerceIn(0f, 1f)
        .7f - .45f * luma.pow(1.25f)
    } else if (clear) .7f else if (isDark) .75f else .4f
    return 1f / (1f - white)
}


fun GraphicsLayerScope.applyGlassDragScale(
    pressProgress: Float,
    offset: Offset,
    nativeButtonLift: Boolean = false,
    allowPressOvershoot: Boolean = false,
) {
    val progress = if (allowPressOvershoot) pressProgress else pressProgress.coerceIn(0f, 1f)
    val controlHeight = size.height.coerceAtLeast(1f)
    val lift = if (nativeButtonLift) nativeFlexLiftPoints(size, density) * density / size.maxDimension.coerceAtLeast(1f)
        else 4.dp.toPx() / controlHeight
    val scale = lerp(1f, 1f + lift, progress)
    val maxOffset = size.minDimension.coerceAtLeast(1f)
    translationX = maxOffset * tanh(0.05f * offset.x / maxOffset)
    translationY = maxOffset * tanh(0.05f * offset.y / maxOffset)
    val maxDragScale = 4.dp.toPx() / controlHeight
    val angle = atan2(offset.y, offset.x)
    scaleX = scale
    scaleY = scale
    scaleX += maxDragScale * abs(cos(angle) * offset.x / size.maxDimension.coerceAtLeast(1f)) *
        (size.width / controlHeight).fastCoerceAtMost(1f)
    scaleY += maxDragScale * abs(sin(angle) * offset.y / size.maxDimension.coerceAtLeast(1f)) *
        (controlHeight / size.width.coerceAtLeast(1f)).fastCoerceAtMost(1f)
}
