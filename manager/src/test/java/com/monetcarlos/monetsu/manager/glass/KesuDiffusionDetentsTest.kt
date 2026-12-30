package com.monetcarlos.monetsu.manager.glass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KesuDiffusionDetentsTest {
    @Test fun snapsOnlyNearTheThreeStops() {
        assertEquals(0f, KesuDiffusionDetents.snap(.012f), 0f)
        assertEquals(.5f, KesuDiffusionDetents.snap(.49f), 0f)
        assertEquals(1f, KesuDiffusionDetents.snap(.993f), 0f)
        assertEquals(.42f, KesuDiffusionDetents.snap(.42f), 0f)
        assertNull(KesuDiffusionDetents.stop(.25f))
    }
}
