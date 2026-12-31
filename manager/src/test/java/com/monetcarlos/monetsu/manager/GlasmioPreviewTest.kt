package com.monetcarlos.monetsu.manager

import io.github.neoruaa.glasmio.scaffold.navigation.IosSwipeBackRelease
import io.github.neoruaa.glasmio.scaffold.headerReached
import io.github.neoruaa.glasmio.scaffold.headerScrolled
import org.junit.Assert.*
import org.junit.Test

class GlasmioPreviewTest {
    @Test fun splitTrackColorsRespectLegacyAndIndividualResets() {
        assertNull(independentColor(null, null))
        assertEquals("#1668CD", independentColor(null, "#1668CD"))
        assertEquals("#8752CF", independentColor("#8752CF", "#1668CD"))
        assertNull(independentColor("", "#1668CD"))
        assertNull(AccentPreference.parse("#12345"))
        assertEquals(AccentPreference.parse("0088FF"), AccentPreference.parse("#0088ff"))
    }

    @Test fun windowMotionMatchesPhonePointsAndIsMonotonic() {
        assertEquals(366f, pageParallax(1216f, 3.5f), 0f)
        assertEquals(0f, pageSlidePosition(0f), 0f)
        assertEquals(1f, pageSlidePosition(1f), 0f)
        for (step in 1..100) {
            assertTrue(pageSlidePosition(step * .01f) >= pageSlidePosition((step - 1) * .01f))
        }
    }

    @Test fun reversingFingerBeforeReleaseCancelsThePagePop() {
        fun release(vararg progress: Float): Boolean {
            val decision = IosSwipeBackRelease(1216f / 3.5f)
            progress.forEachIndexed { i, p -> decision.sample(p, i * 72L) }
            return decision.shouldCommit(progress.last())
        }
        assertTrue(release(0f, .12f, .34f, .57f, .86f))
        assertFalse(release(0f, .23f, .51f, .35f, .13f, .01f))
    }

    @Test fun headerFollowsMeasuredFirstRowAndReturnsAtTop() {
        assertFalse(headerReached(0, 0, 0, 0f))
        assertFalse(headerReached(0, 99, 100, 0f))
        assertTrue(headerReached(0, 100, 100, 0f))
        assertTrue(headerReached(1, 0, 0, 0f))
        assertFalse(headerScrolled(0, 30, 30f))
        assertTrue(headerScrolled(0, 31, 30f))
    }
}
