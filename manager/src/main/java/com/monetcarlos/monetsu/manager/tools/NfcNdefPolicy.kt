package com.monetcarlos.monetsu.manager.tools

import java.net.URI

/** Standard, public NDEF content only. Never accepts raw commands or authenticates cards. */
internal object NfcNdefPolicy {
    const val MAX_TEXT_LENGTH = 4096
    const val ARM_WINDOW_MS = 45_000L

    enum class Kind { TEXT, URL }

    fun validInput(kind: Kind, value: String): Boolean {
        if (value.isBlank() || value.length > MAX_TEXT_LENGTH || '\u0000' in value) return false
        if (kind == Kind.TEXT) return true
        return runCatching {
            val uri = URI(value)
            uri.scheme?.lowercase(java.util.Locale.ROOT) in setOf("http", "https") &&
                !uri.host.isNullOrBlank() && uri.rawUserInfo == null
        }.getOrDefault(false)
    }

    fun fits(messageSize: Int, tagCapacity: Int): Boolean =
        messageSize > 0 && tagCapacity > 0 && messageSize <= tagCapacity

    /** A tag ID alone is not sufficient: also require its unchanged NDEF contents.
     * This is an accidental-write guard, not cryptographic tag authentication. */
    fun sameTarget(
        expectedId: ByteArray, actualId: ByteArray,
        expectedFingerprint: ByteArray, actualFingerprint: ByteArray,
        writable: Boolean, supportedContents: Boolean, messageSize: Int, capacity: Int,
    ): Boolean = expectedId.isNotEmpty() && expectedId.contentEquals(actualId) &&
        expectedFingerprint.contentEquals(actualFingerprint) && writable && supportedContents &&
        fits(messageSize, capacity)

    fun armed(now: Long, confirmedAt: Long): Boolean =
        now >= confirmedAt && now - confirmedAt < ARM_WINDOW_MS
}
