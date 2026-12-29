package com.monetcarlos.monetsu.manager.tools

import org.junit.Assert.assertEquals
import org.junit.Test

class ModuleAccessModeTest {
    @Test fun defaultAndUnknownModeAreSafe() {
        for (value in listOf(null, "", "UNKNOWN", "full"))
            assertEquals(ModuleAccessMode.SAFE, ModuleAccessMode.fromStored(value))
    }
    @Test fun preserveEveryExplicitSavedChoice() {
        for (mode in ModuleAccessMode.entries) assertEquals(mode, ModuleAccessMode.fromStored(mode.name))
    }
}
