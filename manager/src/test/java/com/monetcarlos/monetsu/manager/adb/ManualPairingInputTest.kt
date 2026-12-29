package com.monetcarlos.monetsu.manager.adb

import org.junit.Assert.*
import org.junit.Test

class ManualPairingInputTest {
    @Test fun codeIsSixAsciiDigitsAndPortIsBounded() {
        assertEquals(ManualPairingInput("001234", 43869), ManualPairingInput.parse("001234", "43869"))
        assertNull(ManualPairingInput.parse("12345", "5555"))
        assertNull(ManualPairingInput.parse("1234567", "5555"))
        assertNull(ManualPairingInput.parse("１２３４５６", "5555"))
        assertNull(ManualPairingInput.parse("123456", "0"))
        assertNull(ManualPairingInput.parse("123456", "65536"))
        assertNull(ManualPairingInput.parse("123456", "127.0.0.1:5555"))
    }
}
