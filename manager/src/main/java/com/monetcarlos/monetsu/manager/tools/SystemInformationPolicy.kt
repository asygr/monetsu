package com.monetcarlos.monetsu.manager.tools

/** Interpret the observed kernel values only; do not infer missing security state. */
internal object SystemInformationPolicy {
    enum class State { ENFORCING, PERMISSIVE, DISABLED, STRICT, FILTER, UNKNOWN, DENIED }

    fun selinux(value: String?): State = when (value?.trim()) {
        "1" -> State.ENFORCING
        "0" -> State.PERMISSIVE
        else -> State.UNKNOWN
    }

    fun seccomp(status: String?): State {
        val values = status.orEmpty().lineSequence()
            .mapNotNull { line ->
                val separator = line.indexOf(':')
                if (separator >= 0 && line.substring(0, separator).trim() == "Seccomp") {
                    line.substring(separator + 1).trim()
                } else null
            }
            .take(2)
            .toList()
        // Seccomp_filters is not a mode indicator. Refuse ambiguous / malformed data.
        return when (values.singleOrNull()) {
            "0" -> State.DISABLED
            "1" -> State.STRICT
            "2" -> State.FILTER
            else -> State.UNKNOWN
        }
    }

    /** Remove control characters and cap firmware strings displayed or copied. */
    fun visibleValue(value: String?): String? {
        val clean = value?.take(1024)?.filterNot {
            Character.isISOControl(it) || it in '\u202a'..'\u202e' || it in '\u2066'..'\u2069'
        }?.trim()
        return clean?.takeIf { it.isNotEmpty() && !it.equals("unknown", ignoreCase = true) }
    }
}
