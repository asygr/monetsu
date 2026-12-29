package com.monetcarlos.monetsu.manager.tools

import org.junit.Assert.*
import org.junit.Test

class SavedTerminalCommandsTest {
    @Test fun roundTripPreservesExactTextAndMode() {
        val a = SavedTerminalCommands.create(TerminalMode.SHELL, "电池状态 🔋", "  id\n\tdumpsys battery ")
        val b = SavedTerminalCommands.create(TerminalMode.ADB, "连接", "adb get-state")
        val saved = listOf(a, b)
        assertEquals(saved, SavedTerminalCommands.decode(SavedTerminalCommands.encode(saved)))
    }
    @Test fun updateKeepsIdentityAndOtherEntries() {
        val a = SavedTerminalCommands.create(TerminalMode.SHELL, "First", "id")
        val b = SavedTerminalCommands.create(TerminalMode.ADB, "Second", "adb devices")
        val updated = a.copy(name = "Edited", command = "dumpsys battery")
        assertEquals(listOf(updated, b), SavedTerminalCommands.upsert(listOf(a, b), updated))
        assertNull(SavedTerminalCommands.upsert(listOf(a, b), a.copy(mode = TerminalMode.ADB, command = "adb devices")))
    }
    @Test fun refusesEmptyOversizedOrUnsupportedCommands() {
        assertFalse(SavedTerminalCommands.valid(" ", "id", TerminalMode.SHELL))
        assertFalse(SavedTerminalCommands.valid("n", "", TerminalMode.SHELL))
        assertFalse(SavedTerminalCommands.valid("n", "x".repeat(8193), TerminalMode.SHELL))
        assertFalse(SavedTerminalCommands.valid("n", "id\u0000", TerminalMode.SHELL))
        assertFalse(SavedTerminalCommands.valid("n", "adb install app.apk", TerminalMode.ADB))
        assertTrue(SavedTerminalCommands.valid("n", "adb shell id", TerminalMode.ADB))
    }
    @Test fun malformedAndDuplicateRecordsAreNotTreatedAsEmpty() {
        val a = SavedTerminalCommands.create(TerminalMode.SHELL, "n", "id")
        assertNull(SavedTerminalCommands.decode("bad record"))
        assertNull(SavedTerminalCommands.decode(SavedTerminalCommands.encode(listOf(a, a))))
        assertEquals(emptyList<SavedTerminalCommand>(), SavedTerminalCommands.decode(""))
    }
    @Test fun countBoundStillAllowsEdits() {
        val full = List(SavedTerminalCommands.MAX_COUNT) { SavedTerminalCommands.create(TerminalMode.SHELL, "n$it", "id") }
        assertNull(SavedTerminalCommands.upsert(full, SavedTerminalCommands.create(TerminalMode.SHELL, "extra", "id")))
        assertEquals(full.size, SavedTerminalCommands.upsert(full, full.first().copy(name = "edited"))?.size)
    }
}
