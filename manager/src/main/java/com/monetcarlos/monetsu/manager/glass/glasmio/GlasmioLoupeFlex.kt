/*
 * Copyright 2026 NEORUAA and contributors.
 * Adapted from Glasmio v0.1.7, Apache License 2.0.
 * https://github.com/NEORUAA/Glasmio (43e47b599e5d5765185e427be29cb29784381142)
 * Modified for MonetSU's existing Android/Compose host.
 */
package com.monetcarlos.monetsu.manager.glass.glasmio

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import kotlin.math.*
private const val ReferenceFrameSeconds = 1f / 60f
private const val MaxFrameSeconds = .1f

@Immutable
data class GlasmioLoupeFlexMotion(
    /** Lower bound of the compression factor. */
    val minScale: Float = 0.75f,
    /** Upper bound of the stretch factor. */
    val maxScale: Float = 1.15f,
    /** Absolute deformation budget in dp; only constrains views smaller than twice this. */
    val scalePoints: Float = 100f,
    /** Acceleration, in dp/s², that saturates the deformation. */
    val normalization: Float = 2500f,
    /** Damping ratio of the spring that lands the deformation. */
    val dampingRatio: Float = 1f,
    /** Response of the deformation spring, in seconds. */
    val responseSeconds: Float = 0.5f,
    /** Damping ratio used while the drag is still tracking. */
    val trackingDampingRatio: Float = 0.9f,
    /**
     * Peak compression of the motion axis when the interaction activates, as a fraction of the body.
     *
     * UIKit gets this from `scaleSpring.retargetImpulse`, which injects a velocity the first time the
     * interaction targets a new state instead of easing in from rest. The loupe variant leaves
     * `retargetImpulse` at its default and the runtime value is unverified, so the port reproduces the
     * envelope UIKit's impulse produces (a small non-uniform scale that settles in [responseSeconds])
     * instead of the impulse itself.
     */
    val activationSquash: Float = 0.02f,
    /** Peak stretch of the perpendicular axis when the interaction activates. */
    val activationStretch: Float = 0.012f,
    /** Whether the activation pulse runs at all. */
    val activationEnabled: Boolean = true,
    /** Whether the lens deforms at all. */
    val enabled: Boolean = true,
) {
    init {
        require(minScale > 0f && maxScale > 0f) { "Flex scales must be positive." }
        require(scalePoints >= 0f) { "Flex scale points must be non-negative." }
        require(normalization > 0f) { "Flex normalization must be positive." }
        require(dampingRatio > 0f && trackingDampingRatio > 0f) { "Flex damping ratios must be positive." }
        require(responseSeconds > 0f) { "Flex response must be positive." }
        require(activationSquash >= 0f && activationSquash < 1f) { "Activation squash must be in [0, 1)." }
        require(activationStretch >= 0f && activationStretch < 1f) { "Activation stretch must be in [0, 1)." }
    }
}

/** Non-uniform scale and leading-edge drift of the loupe body. Identity when nothing moves. */
@Immutable
data class GlasmioLoupeFlex(
    val scale: Offset = Offset(1f, 1f),
    val drift: Offset = Offset.Zero,
) {
    val isIdentity: Boolean get() = scale == Offset(1f, 1f) && drift == Offset.Zero
}


internal fun loupeLowPassAlpha(alphaPerFrame: Float, elapsedSeconds: Float): Float {
    val frame = elapsedSeconds.coerceIn(0f, MaxFrameSeconds) / ReferenceFrameSeconds
    return 1f - (1f - alphaPerFrame).pow(frame)
}


internal fun loupeLerp(amount: Float, from: Float, to: Float): Float = (1f - amount) * from + amount * to

/** Initial slope of UIKit's soft-clamp shoulder (`0x1c553f980`). */
private const val SoftClampSlope = 0.55f

/**
 * UIKit's soft clamp around an axis range (`sub_1C553F980`): exact inside `[lower, upper]`, then a
 * `tanh` shoulder whose initial slope is 0.55 and whose asymptotes sit one third of the range
 * outside the bounds. The loupe's `[0.75, 1.15]` therefore saturates at `0.617 / 1.283`, so neither
 * a hard flick nor its exact reverse can drive the body past roughly ±30%. UIKit applies it to each
 * interpolated term, not to the sum.
 */
internal fun loupeSoftClamp(value: Float, lower: Float, upper: Float): Float {
    val margin = (upper - lower) / 3f
    if (margin <= 0f) return value.coerceIn(lower, upper)
    return when {
        value > upper -> upper + margin * tanh((value - upper) / margin * SoftClampSlope)
        value < lower -> {
            val floor = lower - margin
            floor + margin * (tanh((value - floor) / margin * SoftClampSlope - SoftClampSlope) + 1f)
        }
        else -> value
    }
}

private fun flexLowerBound(dimension: Float, motion: GlasmioLoupeFlexMotion): Float =
    max(motion.minScale, (dimension - motion.scalePoints) / dimension)

private fun flexUpperBound(dimension: Float, motion: GlasmioLoupeFlexMotion): Float =
    min(motion.maxScale, (dimension + motion.scalePoints) / dimension)

/**
 * `_UIFlexInteraction`'s loupe deformation. [acceleration] and [velocity] are in dp per second and
 * dp per second squared; [width] and [height] are the lens body in dp at its resting size, and
 * [bodyScale] is the current opening or closing scale of that body.
 *
 * The normalized acceleration is interpolated as UIKit does, signed: positive acceleration stretches
 * the motion axis towards [GlasmioLoupeFlexMotion.maxScale] and compresses the perpendicular one
 * towards [GlasmioLoupeFlexMotion.minScale], and a negative value interpolates the other way. Each
 * interpolated term then passes through [loupeSoftClamp], which is what keeps the mirrored halves
 * near ±30% instead of letting a hard flick collapse the body.
 *
 * The sign is not the direction of travel. UIKit feeds a directionless acceleration
 * ([loupeDirectionlessAcceleration]), so a positive entry means the finger is speeding up and a
 * negative one means it is slowing down; dragging left and dragging right flatten the same way, and
 * only the drift's `sign(velocity)` mirrors. Callers must not differentiate raw pointer positions:
 * sub-pixel quantisation turns into thousands of dp/s² and would leave the body permanently
 * deformed.
 *
 * `_UIFlexInteraction.update` reads the interaction view's live `bounds` every frame, so both the
 * absolute budget and the drift length follow the body while the opening pass grows it from the
 * caret. [bodyScale] is that live size; passing the resting size during the opening pass makes the
 * drift up to twenty times too large, which reads as the small opening body being flung sideways.
 */
internal fun loupeFlex(
    acceleration: Offset,
    velocity: Offset,
    width: Float,
    height: Float,
    motion: GlasmioLoupeFlexMotion,
    bodyScale: Offset = Offset(1f, 1f),
): GlasmioLoupeFlex {
    if (!motion.enabled || acceleration == Offset.Zero) return GlasmioLoupeFlex()
    val liveWidth = (width * bodyScale.x).coerceAtLeast(1f)
    val liveHeight = (height * bodyScale.y).coerceAtLeast(1f)
    val nx = acceleration.x / motion.normalization
    val ny = acceleration.y / motion.normalization
    var scaleX = 1f
    var scaleY = 1f
    var driftX = 0f
    var driftY = 0f
    if (nx != 0f) {
        val widthLower = flexLowerBound(liveWidth, motion)
        val widthUpper = flexUpperBound(liveWidth, motion)
        val stretch = loupeSoftClamp(loupeLerp(nx, 1f, widthUpper), widthLower, widthUpper)
        scaleX += stretch - 1f
        val heightLower = flexLowerBound(liveHeight, motion)
        val heightUpper = flexUpperBound(liveHeight, motion)
        val squeeze = loupeSoftClamp(loupeLerp(nx, 1f, heightLower), heightLower, heightUpper)
        scaleY += squeeze - 1f
        driftX = (1f - stretch) * 0.5f * liveWidth * sign(velocity.x)
    }
    if (ny != 0f) {
        val heightLower = flexLowerBound(liveHeight, motion)
        val heightUpper = flexUpperBound(liveHeight, motion)
        val stretch = loupeSoftClamp(loupeLerp(ny, 1f, heightUpper), heightLower, heightUpper)
        scaleY += stretch - 1f
        driftY = (1f - stretch) * 0.5f * liveHeight * sign(velocity.y)
    }
    return GlasmioLoupeFlex(scale = Offset(scaleX, scaleY), drift = Offset(driftX, driftY))
}
