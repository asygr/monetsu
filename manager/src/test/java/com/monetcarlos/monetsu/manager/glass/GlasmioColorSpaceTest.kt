package com.monetcarlos.monetsu.manager.glass

import io.github.neoruaa.glasmio.glass.NavigationShadowLiftShader
import io.github.neoruaa.glasmio.glass.render.GlassColorSpaceShaderFunctions
import org.junit.Assert.*
import org.junit.Test

class GlasmioColorSpaceTest {
    @Test fun otherDevicesAndManualCompatibilityKeepTheOriginalProgram() {
        val original = GlassColorSpaceShaderFunctions
        assertSame(original, glasmioColorSource(original, correctWhite = false))
    }

    @Test fun pureSdrWhiteDoesNotConsumeTheGainmapHeadroom() {
        val white = "half4 main(float2 p) { return half4(fromLinearSrgb(float3(1.0)), 1); }"
        assertSame(white, glasmioColorSource(white, correctWhite = true))
    }

    @Test fun geometryAndMasksDoNotAcquireColorConversions() {
        val mask = "half4 main(float2 p) { return half4(p, 0, 1); }"
        assertSame(mask, glasmioColorSource(mask, correctWhite = true))
    }

    @Test fun correctsSamplesAndLeavesMaterialWhiteAndAlphaAlone() {
        val glass = glasmioColorSource(GlassColorSpaceShaderFunctions, correctWhite = true)
        assertTrue(glass.contains("fromLinearSrgb(glassNativeGammaToLinear(straightNativeRgb))"))
        assertTrue(glass.contains("glassLinearToNativeGamma(monetGlassToLinear(straightWorkingRgb))"))
        assertTrue(glass.contains("toLinearSrgb(fromLinearSrgb(float3(1.0)))"))
        assertTrue(glass.contains("* value.a, value.a)"))
        val lift = glasmioColorSource(NavigationShadowLiftShader, correctWhite = true)
        assertTrue(lift.contains("monetGlassToLinear(float3(sampled.rgb) / alpha)"))
        assertTrue(lift.contains("fromLinearSrgb(min(linear + float3(lift), float3(1.0)))"))
    }
}
