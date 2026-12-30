package com.monetcarlos.monetsu.manager.adb

/** An untouched field may reflect a live pairing service; user edits always win. */
internal data class ManualPairingPort(val text: String = "", val userEdited: Boolean = false) {
    fun edited(input: String): ManualPairingPort =
        ManualPairingPort(input.filter { it in '0'..'9' }.take(5), true)

    fun discovered(port: Int?): ManualPairingPort = if (userEdited) this
        else copy(text = port?.takeIf { it in 1..65535 }?.toString().orEmpty())
}

/** Revision prevents a lost/reappearing identical numeric port from being conflated. */
internal data class PairingPortObservation(val port: Int? = null, val failed: Boolean = false,
                                           val revision: Long = 0, val notification: Boolean = false) {
    fun changed(port: Int? = null, failed: Boolean = false): PairingPortObservation =
        if (this.port == port && this.failed == failed) this
        else copy(port = port, failed = failed, revision = revision + 1)

    fun stillCurrent(other: PairingPortObservation): Boolean = port != null && !other.failed &&
        port == other.port && revision == other.revision && notification == other.notification
}

/** Only one page can independently discover; a notification search takes precedence. Main thread. */
internal class ManualPairingDiscoveryOwner {
    private var owner: Any? = null
    private var stop: (() -> Unit)? = null

    fun claim(newOwner: Any, cancel: () -> Unit): Boolean {
        if (owner != null) return false
        owner = newOwner
        stop = cancel
        return true
    }

    fun release(oldOwner: Any) {
        if (owner === oldOwner) {
            owner = null
            stop = null
        }
    }

    fun notificationStarting() {
        val cancel = stop
        owner = null
        stop = null
        cancel?.invoke()
    }
}

/** Ignore resolution results for an advertisement lost or replaced during an asynchronous NSD lookup. */
internal class MdnsResolutionPolicy {
    private var generation = 0L
    private val advertised = mutableMapOf<String, Long>()

    fun found(serviceName: String): Long = (++generation).also { advertised[serviceName] = it }
    fun lost(serviceName: String) { advertised.remove(serviceName) }
    fun current(serviceName: String, token: Long): Boolean = advertised[serviceName] == token
    fun clear() { advertised.clear() }

    companion object {
        private fun canonical(type: String): String = type.trim('.')
            .lowercase(java.util.Locale.ROOT).removeSuffix(".local")

        fun sameServiceType(expected: String, actual: String?): Boolean =
            actual?.let { canonical(it) == canonical(expected) } == true
    }
}
