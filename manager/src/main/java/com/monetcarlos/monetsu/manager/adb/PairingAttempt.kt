package com.monetcarlos.monetsu.manager.adb

import com.monetcarlos.monetsu.manager.MonetSUSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.net.ConnectException

internal data class ManualPairingInput(val code: String, val port: Int) {
    override fun toString(): String = "ManualPairingInput(port=$port, code=redacted)"
    companion object {
        fun parse(code: String, port: String): ManualPairingInput? =
            if (code.length == 6 && code.all { it in '0'..'9' } &&
                port.isNotEmpty() && port.all { it in '0'..'9' }) {
                port.toIntOrNull()?.takeIf { it in 1..65535 }?.let { ManualPairingInput(code, it) }
            } else null
    }
}

/** One authenticated loopback pairing implementation for notification and manual entry. */
internal object PairingAttempt {
    // Set/cleared on the main thread. A manual attempt owns the local pairing
    // state until it completes; a queued notification must not start a second one.
    var manualActive = false
        private set

    fun beginManual(): Boolean {
        if (manualActive || PairingStatus.phase.value == PairingStatus.Phase.CONNECTING) return false
        manualActive = true
        PairingStatus.update(PairingStatus.Phase.CONNECTING)
        return true
    }

    fun endManual() {
        manualActive = false
        PairingStatus.finishSearch()
    }

    suspend fun pair(input: ManualPairingInput): Boolean = withContext(Dispatchers.IO) {
        val key = try {
            AdbKey(PreferenceAdbKeyStore(MonetSUSettings.getPreferences()), "monetsu", allowKeyCreation = true)
        } catch (error: Exception) {
            throw AdbKeyException(error)
        }
        var paired: Boolean? = null
        for (backoff in listOf(400L, 800L)) {
            try {
                paired = AdbPairingClient("127.0.0.1", input.port, input.code, key).use { it.start() }
                break
            } catch (_: ConnectException) {
                delay(backoff)
            }
        }
        val confirmed = paired ?: AdbPairingClient("127.0.0.1", input.port, input.code, key).use { it.start() }
        currentCoroutineContext().ensureActive()
        if (confirmed && !PairingStatus.confirm()) throw AdbKeyException(IllegalStateException("Unable to persist wireless pairing"))
        confirmed
    }
}
