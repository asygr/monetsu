package com.monetcarlos.monetsu.manager.tools

import org.junit.Assert.*
import org.junit.Test

class NfcNdefPolicyTest {
    @Test fun supportsOnlyOrdinaryTextAndWebAddresses() {
        assertTrue(NfcNdefPolicy.validInput(NfcNdefPolicy.Kind.TEXT, "你好 · NFC"))
        assertFalse(NfcNdefPolicy.validInput(NfcNdefPolicy.Kind.TEXT, ""))
        assertFalse(NfcNdefPolicy.validInput(NfcNdefPolicy.Kind.TEXT, "x\u0000y"))
        assertFalse(NfcNdefPolicy.validInput(NfcNdefPolicy.Kind.TEXT, "x".repeat(4097)))
        assertTrue(NfcNdefPolicy.validInput(NfcNdefPolicy.Kind.URL, "https://example.org/"))
        assertTrue(NfcNdefPolicy.validInput(NfcNdefPolicy.Kind.URL, "http://example.org/"))
        for (value in listOf("file:///a", "intent://a", "http://user:pass@example.org",
                "https://", "javascript:alert(1)", "https://example.org/not valid")) {
            assertFalse(NfcNdefPolicy.validInput(NfcNdefPolicy.Kind.URL, value))
        }
    }

    @Test fun checksSerializedMessageAgainstTagCapacity() {
        assertTrue(NfcNdefPolicy.fits(32, 32))
        assertFalse(NfcNdefPolicy.fits(33, 32))
        assertFalse(NfcNdefPolicy.fits(0, 32))
        assertFalse(NfcNdefPolicy.fits(1, 0))
    }

    @Test fun needsSameNonemptyTagIdAndUnchangedContentsWithWritableCapacity() {
        val id = byteArrayOf(1, 2)
        val hash = byteArrayOf(3, 4)
        fun same(expectedId: ByteArray = id, actualId: ByteArray = id.copyOf(),
                 expectedHash: ByteArray = hash, actualHash: ByteArray = hash.copyOf(),
                 writable: Boolean = true, supported: Boolean = true, size: Int = 32) =
            NfcNdefPolicy.sameTarget(expectedId, actualId, expectedHash, actualHash, writable,
                supported, size, 32)
        assertTrue(same())
        assertFalse(same(expectedId = byteArrayOf(), actualId = byteArrayOf()))
        assertFalse(same(actualId = byteArrayOf(9)))
        assertFalse(same(actualHash = byteArrayOf(0)))
        assertFalse(same(writable = false))
        assertFalse(same(supported = false))
        assertFalse(same(size = 33))
    }

    @Test fun authorizationExpiresAndCannotRunBeforeConfirmation() {
        assertTrue(NfcNdefPolicy.armed(100, 100))
        assertTrue(NfcNdefPolicy.armed(45_099, 100))
        assertFalse(NfcNdefPolicy.armed(45_100, 100))
        assertFalse(NfcNdefPolicy.armed(99, 100))
    }
}
