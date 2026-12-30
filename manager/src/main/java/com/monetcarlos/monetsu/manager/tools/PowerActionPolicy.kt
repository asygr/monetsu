package com.monetcarlos.monetsu.manager.tools

/** Closed set of OS-supported device power requests; no custom shell input. */
internal enum class PowerAction(
    val command: String,
    val permissions: Set<String>,
) {
    REBOOT("/system/bin/svc power reboot", setOf("android.permission.REBOOT")),
    RECOVERY("/system/bin/svc power reboot recovery",
        setOf("android.permission.REBOOT", "android.permission.RECOVERY")),
    BOOTLOADER("/system/bin/svc power reboot bootloader", setOf("android.permission.REBOOT")),
    SHUTDOWN("/system/bin/svc power shutdown", setOf("android.permission.REBOOT")),
    SLEEP("/system/bin/input keyevent KEYCODE_SLEEP", setOf("android.permission.INJECT_EVENTS"))
}

internal object PowerActionPolicy {
    enum class Outcome { REQUEST_SENT, FAILED, UNKNOWN }

    fun permitted(
        action: PowerAction,
        serviceUid: Int?,
        sameLiveBinder: Boolean,
        primaryUser: Boolean,
        unlocked: Boolean,
        foreground: Boolean,
        confirmed: Boolean,
        grantedPermissions: Set<String>,
    ): Boolean = sameLiveBinder && (serviceUid == 0 || serviceUid == 2000) &&
        primaryUser && unlocked && foreground && confirmed &&
        grantedPermissions.containsAll(action.permissions)

    // svc may print diagnostics yet return zero, and a power transition can
    // terminate the service before it reports a status. Never claim the device
    // has rebooted (or retry automatically) based on a process result alone.
    fun outcome(completed: Boolean, exitCode: Int?, truncated: Boolean, output: String): Outcome =
        when {
            !completed || exitCode == null || truncated -> Outcome.UNKNOWN
            exitCode != 0 -> Outcome.FAILED
            output.isNotBlank() -> Outcome.UNKNOWN
            else -> Outcome.REQUEST_SENT
        }
}
