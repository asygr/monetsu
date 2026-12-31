package com.monetcarlos.monetsu.manager

import android.animation.ValueAnimator
import android.animation.TimeInterpolator
import io.github.neoruaa.glasmio.ui.IosAlertMotion
import android.os.Build
import android.os.Bundle
import android.view.animation.PathInterpolator
import androidx.activity.BackEventCompat
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.animation.doOnEnd
import com.kyant.shapes.RoundedRectangle
import com.monetcarlos.monetsu.manager.glass.GlassHdr
import com.monetcarlos.monetsu.manager.glass.LocalGlassHdr
import com.monetcarlos.monetsu.manager.glass.LocalSliderHdr
import kotlin.math.roundToInt

private val pageShape = RoundedRectangle(32.dp)

internal class BackMotion(
    private val animateEntrance: Boolean = false,
    private val onClose: () -> Unit,
) : OnBackPressedCallback(true) {
    // Resolve once per page. A drag and its release must use the same motion.
    val usesGlasmioSlide = !animateEntrance && InterfaceSettings.useGlasmioBack()
    var progress by mutableFloatStateOf(0f)
        private set
    var offset by mutableFloatStateOf(0f)
        private set
    var entrance by mutableFloatStateOf(if (animateEntrance) 0f else 1f)
        private set
    private var startProgress = 0f
    private var startOffset = 0f
    private var gestureInProgress = false
    var isClosing = false
        private set
    private var animation: ValueAnimator? = null

    fun enter() {
        if (!gestureInProgress && !isClosing && entrance < 1f) {
            animate(0f, 0f, DIALOG_ENTRANCE_MS, targetEntrance = 1f)
        }
    }

    override fun handleOnBackStarted(backEvent: BackEventCompat) {
        // Android delivers progress from either edge even for an app-drawn transition.
        beginGesture()
    }

    fun beginGesture() {
        if (isClosing) return
        cancelAnimation()
        gestureInProgress = true
        startProgress = progress
        startOffset = offset
    }

    override fun handleOnBackProgressed(backEvent: BackEventCompat) {
        if (gestureInProgress) seekGesture(backEvent.progress)
    }

    fun seekGesture(value: Float) {
        if (isClosing) return
        val fraction = value.coerceIn(0f, 1f)
        progress = interpolate(startProgress, 1f, fraction)
        // The edge selects the system gesture, not the physical exit direction.
        offset = interpolate(startOffset, 1f, fraction)
    }

    override fun handleOnBackCancelled() {
        if (!gestureInProgress) return
        gestureInProgress = false
        if (!isClosing) animate(0f, 0f, if (usesGlasmioSlide) PAGE_SLIDE_MS else 200, targetEntrance = 1f)
    }

    override fun handleOnBackPressed() = close()

    fun close() {
        if (isClosing) return
        isClosing = true
        val ordinaryAlertDismiss = animateEntrance && progress == 0f
        animate(1f, if (ordinaryAlertDismiss) 0f else 1f,
            if (usesGlasmioSlide) PAGE_SLIDE_MS
            else ((1f - progress) * if (animateEntrance) DIALOG_EXIT_MS else 250).roundToInt().coerceAtLeast(90),
            complete = onClose)
    }

    fun dispose() {
        remove()
        cancelAnimation()
    }

    private fun cancelAnimation() {
        val running = animation
        animation = null
        running?.cancel()
    }

    private fun animate(
        target: Float,
        targetOffset: Float,
        duration: Int,
        targetEntrance: Float = entrance,
        complete: (() -> Unit)? = null,
    ) {
        cancelAnimation()
        val fromProgress = progress
        val fromOffset = offset
        val fromEntrance = entrance
        val transition = ValueAnimator.ofFloat(0f, 1f).apply {
            this.duration = duration.toLong()
            interpolator = when {
                animateEntrance && target == 1f -> TimeInterpolator { dialogExitEasing.transform(it) }
                animateEntrance && targetEntrance > fromEntrance -> TimeInterpolator { IosAlertMotion.Timing.transform(it) }
                usesGlasmioSlide -> TimeInterpolator(::pageSlidePosition)
                else -> PathInterpolator(.4f, 0f, .2f, 1f)
            }
            addUpdateListener {
                val fraction = it.animatedValue as Float
                progress = interpolate(fromProgress, target, fraction)
                offset = interpolate(fromOffset, targetOffset, fraction)
                entrance = interpolate(fromEntrance, targetEntrance, fraction)
            }
            doOnEnd {
                if (animation === it) {
                    animation = null
                    complete?.invoke()
                }
            }
        }
        animation = transition
        transition.start()
    }

    private fun interpolate(from: Float, to: Float, fraction: Float): Float =
        from + (to - from) * fraction
}

abstract class SubpageActivity : LocalizedActivity() {
    private val backMotion by lazy { BackMotion { finish() } }
    private val hdr by lazy { GlassHdr(this) }
    private var animateEntry = true
    private val systemBack by lazy { InterfaceSettings.useSystemBack() }

    override fun onCreate(savedInstanceState: Bundle?) {
        if (systemBack) setTheme(R.style.MonetSUSystemPage)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // ScrollViewport consumes IME insets. A second system pan clips the pinned toolbar.
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
        if (systemBack) {
            // The manifest uses a translucent window for our slide. Let Android
            // own both surfaces and the default back callback in system mode.
            setTranslucent(false)
        } else {
            animateEntry = savedInstanceState == null
            if (Build.VERSION.SDK_INT >= 34) {
                overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
                overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
            }
            onBackPressedDispatcher.addCallback(this, backMotion)
        }
        hdr.applyPreferences()
    }

    override fun onResume() {
        super.onResume()
        hdr.applyPreferences()
    }

    override fun onStop() {
        hdr.stop()
        super.onStop()
    }

    protected fun showSubpage(content: @Composable () -> Unit) {
        setContentView(ComposeView(this).apply { setContent {
            CompositionLocalProvider(LocalGlassHdr provides hdr, LocalSliderHdr provides hdr) {
                if (systemBack) {
                    Box(Modifier.fillMaxSize().background(canvasColor())) {
                        MonetScreen {
                            // Leave the window transition to Android. An interior swipe
                            // still goes through the topmost back handler on this page.
                            PageSwipeBack(onBack = {
                                if (onBackPressedDispatcher.hasEnabledCallbacks()) {
                                    onBackPressedDispatcher.onBackPressed()
                                } else {
                                    returnToParent()
                                }
                            }, content = content)
                        }
                    }
                } else {
                    SlidingPage(backMotion, animateEntry) { MonetScreen(content) }
                }
            }
        } })
    }

    protected fun returnToParent() {
        if (systemBack) finish() else backMotion.close()
    }

    override fun onDestroy() {
        if (!systemBack) backMotion.dispose()
        super.onDestroy()
    }

    override fun finish() {
        super.finish()
        if (Build.VERSION.SDK_INT < 34) {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }
}

/** Shared by activities and details presented above an existing, still-scrolled list. */
@Composable
internal fun SlidingPage(backMotion: BackMotion, animateEntry: Boolean, content: @Composable () -> Unit) {
    if (backMotion.usesGlasmioSlide) return GlasmioSlidingPage(backMotion, animateEntry, content)
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val entry = remember(backMotion) { Animatable(if (animateEntry) 1f else 0f) }
    LaunchedEffect(entry) {
        if (entry.value != 0f) entry.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
    }
    PageSwipeBack(motion = backMotion, onBack = backMotion::close) {
        Box(Modifier.fillMaxSize().graphicsLayer {
            val progress = maxOf(backMotion.progress, entry.value)
            val offset = entry.value * direction * (1f - backMotion.progress) + backMotion.offset
            translationX = size.width * offset
            shape = pageShape
            clip = progress > 0f
            shadowElevation = if (progress > 0f) 10.dp.toPx() else 0f
        }.background(canvasColor())) {
            content()
        }
    }
}
