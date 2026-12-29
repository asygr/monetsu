package com.monetcarlos.monetsu.manager.starter

/** Optional su path, reached only following an explicitly authenticated manual ADB start. */
internal object WirelessRootPolicy {
    const val ENABLED = "wireless_start_with_root"
    const val DEFAULT = false
    private const val ENTER = "MONETSU_WIRELESS_ROOT_ENTERED"
    private const val EXIT = "MONETSU_WIRELESS_ROOT_EXIT"
    private const val SU_EXIT = "MONETSU_WIRELESS_SU_EXIT"

    fun eligible(optedIn: Boolean, manual: Boolean, offline: Boolean, prepareOnly: Boolean,
        dropRoot: Boolean): Boolean = optedIn && manual && !offline && !prepareOnly && !dropRoot

    fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"

    fun command(starter: String): String {
        // The outer status proves the su process returned; the inner marker is
        // emitted only after verifying UID 0 and before invoking our starter.
        // All strings come from the installed package and fixed flags.
        val script = "if [ \"\$(/system/bin/id -u)\" != 0 ]; then exit 126; fi; " +
            "printf '%s\\n' $ENTER; $starter; rc=\$?; " +
            "printf '$EXIT=%s\\n' \"\$rc\"; exit \"\$rc\""
        return "su -c " + quote(script) + "; rc=\$?; printf '$SU_EXIT=%s\\n' \"\$rc\""
    }

    enum class Decision { ROOT_PENDING, SAFE_FALLBACK, FAILED_AFTER_ENTRY }

    class Observation {
        private val tail = StringBuilder()
        var entered = false
            private set
        var rootStatus: Int? = null
            private set
        var suStatus: Int? = null
            private set
        private val entry = Regex("(?:^|[\\r\\n])$ENTER(?=[\\r\\n])")
        private val rootExit = Regex("(?:^|[\\r\\n])$EXIT=([0-9]{1,3})(?=[\\r\\n])")
        private val suExit = Regex("(?:^|[\\r\\n])$SU_EXIT=([0-9]{1,3})(?=[\\r\\n])")

        fun append(value: String) {
            tail.append(value)
            if (entry.containsMatchIn(tail)) entered = true
            rootExit.findAll(tail).lastOrNull()?.groupValues?.get(1)?.toIntOrNull()?.let { rootStatus = it }
            suExit.findAll(tail).lastOrNull()?.groupValues?.get(1)?.toIntOrNull()?.let { suStatus = it }
            if (tail.length > 512) tail.delete(0, tail.length - 512)
        }

        fun decision(completed: Boolean, binderChanged: Boolean): Decision {
            if (!completed || binderChanged) return Decision.ROOT_PENDING
            if (!entered) {
                // The shell finished before the verified Root starter entered.
                // A missing/ambiguous status is not proof of denial.
                return if (rootStatus == null && suStatus in setOf(1, 126, 127)) Decision.SAFE_FALLBACK
                else Decision.ROOT_PENDING
            }
            // These native exits (UID, APK path, SELinux binder preflight)
            // occur before retiring or starting a service. All later failures
            // are ambiguous and must not trigger an automatic duplicate launch.
            if (rootStatus == suStatus && rootStatus in setOf(6, 7, 10)) return Decision.SAFE_FALLBACK
            if (rootStatus != null && rootStatus != 0 && rootStatus == suStatus) return Decision.FAILED_AFTER_ENTRY
            return Decision.ROOT_PENDING
        }
    }
}
