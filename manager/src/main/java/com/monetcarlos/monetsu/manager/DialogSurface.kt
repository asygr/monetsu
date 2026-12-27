package com.monetcarlos.monetsu.manager

import android.graphics.drawable.GradientDrawable
import android.view.Window
import android.view.WindowManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.kyant.capsule.ContinuousRoundedRectangle
import com.monetcarlos.monetsu.manager.glass.LiftedControlHost
import io.github.neoruaa.glasmio.ui.GlasmioAlertSurface

internal const val DIALOG_DIM = .32f
internal val LocalDialogContent = staticCompositionLocalOf { false }
private val dialogRadius = 34.dp
internal val dialogShape = ContinuousRoundedRectangle(dialogRadius)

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
    DisposableEffect(window, density) {
        val original = window?.decorView?.background
        val originalDim = window?.attributes?.dimAmount
        val originalBlur = window?.attributes?.blurBehindRadius ?: 0
        val flags = WindowManager.LayoutParams.FLAG_DIM_BEHIND or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
        val addedFlags = flags and (window?.attributes?.flags ?: 0).inv()
        if (window != null) {
            window.addFlags(flags)
            window.attributes = window.attributes.apply {
                blurBehindRadius = with(density) { 16.dp.roundToPx() }.coerceAtMost(64)
            }
            window.setDimAmount(DIALOG_DIM)
            window.setBackgroundDrawable(GradientDrawable().apply {
                cornerRadius = with(density) { dialogRadius.toPx() }
                setColor(android.graphics.Color.TRANSPARENT)
            })
            window.setBackgroundBlurRadius(with(density) { 16.dp.roundToPx() }.coerceAtMost(120))
        }
        onDispose {
            if (window != null) {
                window.setBackgroundBlurRadius(0)
                window.setBackgroundDrawable(original)
                originalDim?.let(window::setDimAmount)
                window.clearFlags(addedFlags)
                window.attributes = window.attributes.apply { blurBehindRadius = originalBlur }
            }
        }
    }
    MonetTheme {
        CompositionLocalProvider(LocalDialogContent provides true) {
            LiftedControlHost {
                GlasmioAlertSurface(modifier.widthIn(max = 300.dp).fillMaxWidth(), title = "",
                    dimAmount = DIALOG_DIM, content = content)
            }
        }
    }
}

/**
 * Reserve the title and action area before measuring scrollable content.
 * The non-filling weight keeps short dialogs compact and limits long bodies
 * to the remaining safe height, with no scrolling or edge fade over actions.
 */
@Composable
internal fun FixedDialogLayout(
    padding: Dp = 22.dp,
    spacing: Dp = 12.dp,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    // GlasmioAlertSurface already supplies the outer 14dp.
    Column(
        Modifier.fillMaxWidth().padding((padding - 14.dp).coerceAtLeast(0.dp)),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing), content = header)
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false)
                .clipToBounds().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing),
            content = content,
        )
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing), content = footer)
    }
}
