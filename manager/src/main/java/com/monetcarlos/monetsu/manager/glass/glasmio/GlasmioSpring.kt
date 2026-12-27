/*
 * Copyright 2026 NEORUAA and contributors.
 * Adapted from Glasmio v0.1.7, Apache License 2.0.
 * https://github.com/NEORUAA/Glasmio (43e47b599e5d5765185e427be29cb29784381142)
 * Modified for MonetSU's existing Android/Compose host.
 */
package com.monetcarlos.monetsu.manager.glass.glasmio

import kotlin.math.*

data class LiquidMenuSpringSpec(val dampingRatio: Float, val response: Float) {
    val omega = (2.0 * PI / response).toFloat()
    val alpha = dampingRatio * omega
    val frequency = if (dampingRatio >= 0.9999f) 0f else omega * sqrt(1f - dampingRatio * dampingRatio)
}

/** Closed-form damped oscillator; integrating a long frame never injects numerical energy. */
class LiquidMenuSpring(
    private val valueTolerance: Float = 0.2f,
    private val velocityTolerance: Float = 3f,
) {
    var value = 0f
        private set
    var velocity = 0f
        private set
    private var destination = 0f
    private var spec = LiquidMenuSpringSpec(1f, 0.3f)
    val isSettled: Boolean get() = abs(value - destination) < valueTolerance && abs(velocity) < velocityTolerance

    fun reset(value: Float) {
        this.value = value
        destination = value
        velocity = 0f
    }

    fun target(value: Float, spec: LiquidMenuSpringSpec) {
        destination = value
        this.spec = spec
    }

    @androidx.annotation.RestrictTo(androidx.annotation.RestrictTo.Scope.LIBRARY_GROUP)
    fun target(value: Float, spec: LiquidMenuSpringSpec, retargetImpulse: Float) {
        velocity += (value - destination) * spec.omega * spec.omega * retargetImpulse
        target(value, spec)
    }

    fun finish() {
        value = destination
        velocity = 0f
    }

    internal fun scaleVelocity(pace: Float) {
        velocity *= pace
    }

    fun advance(seconds: Float) = advance(seconds, snapWhenSettled = true)

    internal fun advance(seconds: Float, snapWhenSettled: Boolean) {
        val omega = spec.omega
        val displacement = value - destination
        val alpha = spec.alpha
        val decay = exp(-alpha * seconds)
        if (spec.dampingRatio >= 0.9999f) {
            val coefficient = velocity + omega * displacement
            val nextDisplacement = decay * (displacement + coefficient * seconds)
            velocity = decay * (velocity - omega * coefficient * seconds)
            value = destination + nextDisplacement
        } else {
            val frequency = spec.frequency
            val cosine = cos(frequency * seconds)
            val sine = sin(frequency * seconds)
            val coefficient = (velocity + alpha * displacement) / frequency
            val nextDisplacement = decay * (displacement * cosine + coefficient * sine)
            velocity = decay * (
                -alpha * (displacement * cosine + coefficient * sine) +
                    frequency * (-displacement * sine + coefficient * cosine)
                )
            value = destination + nextDisplacement
        }
        if (snapWhenSettled && isSettled) finish()
    }
}
