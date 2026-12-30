package com.monetcarlos.monetsu.manager.adb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManualPairingPortPolicyTest {
    @Test fun discoveredOnlyFillsUntouchedFieldAndLossClearsIt() {
        val initial = ManualPairingPort()
        assertEquals("", initial.discovered(0).text)
        assertEquals("", initial.discovered(65536).text)
        val found = initial.discovered(37451)
        assertEquals("37451", found.text)
        assertFalse(found.userEdited)
        assertEquals("", found.discovered(null).text)
        assertEquals("65535", found.discovered(65535).text)
    }

    @Test fun anExplicitEditIncludingClearIsNeverOverwrittenOrCleared() {
        val typed = ManualPairingPort().discovered(37451).edited("123a4")
        assertTrue(typed.userEdited)
        assertEquals("1234", typed.text)
        assertEquals(typed, typed.discovered(22222))
        assertEquals(typed, typed.discovered(null))
        val cleared = typed.edited("")
        assertTrue(cleared.userEdited)
        assertEquals("", cleared.text)
        assertEquals(cleared, cleared.discovered(5555))
        assertEquals(cleared, cleared.discovered(null))
    }

    @Test fun notificationTakesExclusiveOwnershipWithoutLeavingStaleRelease() {
        val manager = ManualPairingDiscoveryOwner()
        val first = Any()
        val second = Any()
        var canceled = 0
        assertTrue(manager.claim(first) { canceled++ })
        assertFalse(manager.claim(second) { canceled += 100 })
        manager.release(second)
        assertFalse(manager.claim(second) { canceled += 100 })
        manager.notificationStarting()
        assertEquals(1, canceled)
        manager.notificationStarting()
        assertEquals(1, canceled)
        assertTrue(manager.claim(second) { canceled++ })
        manager.release(first)
        assertFalse(manager.claim(first) { canceled += 100 })
        manager.release(second)
        manager.notificationStarting()
        assertEquals(1, canceled)
    }

    @Test fun anIdenticalNumericPortAfterLossOrSourceChangeIsNotTheSameObservation() {
        val found = PairingPortObservation().changed(37451)
        assertTrue(found.stillCurrent(found.changed(37451)))
        assertFalse(found.stillCurrent(found.changed(null).changed(37451)))
        assertFalse(found.stillCurrent(found.copy(notification = true)))
        assertFalse(found.stillCurrent(found.changed(failed = true)))
    }

    @Test fun lostAndReplacedServiceTokensCannotBeUsedEvenAfterAnotherScan() {
        val entries = MdnsResolutionPolicy()
        val pairing = entries.found("adb-pairing")
        assertTrue(entries.current("adb-pairing", pairing))
        val newer = entries.found("adb-pairing")
        assertFalse(entries.current("adb-pairing", pairing))
        assertTrue(entries.current("adb-pairing", newer))
        entries.lost("adb-pairing")
        assertFalse(entries.current("adb-pairing", newer))
        val rediscovered = entries.found("adb-pairing")
        assertFalse(entries.current("adb-pairing", newer))
        entries.clear()
        assertFalse(entries.current("adb-pairing", rediscovered))
        val afterStop = entries.found("adb-pairing")
        assertFalse(entries.current("adb-pairing", rediscovered))
        assertTrue(entries.current("adb-pairing", afterStop))
    }

    @Test fun onlyRequestedTlsPairingServiceTypeMatches() {
        val expected = "_adb-tls-pairing._tcp"
        assertTrue(MdnsResolutionPolicy.sameServiceType(expected, "_adb-tls-pairing._tcp."))
        assertTrue(MdnsResolutionPolicy.sameServiceType(expected, "_adb-tls-pairing._tcp.local."))
        assertTrue(MdnsResolutionPolicy.sameServiceType(expected, "._ADB-TLS-PAIRING._TCP.LOCAL."))
        assertFalse(MdnsResolutionPolicy.sameServiceType(expected, "_adb-tls-connect._tcp."))
        assertFalse(MdnsResolutionPolicy.sameServiceType(expected, "_adb._tcp."))
        assertFalse(MdnsResolutionPolicy.sameServiceType(expected, null))
    }
}
