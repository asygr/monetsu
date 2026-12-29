package com.monetcarlos.monetsu.manager.tools

/** Documented public Termux RUN_COMMAND API, with no embedded Termux runtime. */
internal object TermuxCommandPolicy {
    const val DEFAULT_RISH_KEY = "termux_default_rish_uid_2000"
    const val PACKAGE = "com.termux"
    const val PERMISSION = "com.termux.permission.RUN_COMMAND"
    const val SERVICE = "com.termux.app.RunCommandService"
    const val ACTION = "com.termux.RUN_COMMAND"
    const val EXTRA_PATH = "com.termux.RUN_COMMAND_PATH"
    const val EXTRA_ARGUMENTS = "com.termux.RUN_COMMAND_ARGUMENTS"
    const val EXTRA_WORKDIR = "com.termux.RUN_COMMAND_WORKDIR"
    const val EXTRA_BACKGROUND = "com.termux.RUN_COMMAND_BACKGROUND"
    const val EXTRA_PENDING_INTENT = "com.termux.RUN_COMMAND_PENDING_INTENT"
    const val RESULT_BUNDLE = "result"
    const val MAX_COMMAND = 8192
    const val MAX_STREAM = 32 * 1024

    data class Command(val executable: String, val arguments: List<String>)

    fun valid(command: String): Boolean =
        command.isNotBlank() && command.length <= MAX_COMMAND && '\u0000' !in command

    fun external(command: String): Command {
        require(valid(command))
        // The typed command is intentionally a shell program, passed as one argument.
        // No login shell, profile sourcing, or generated commands are added.
        return Command("\$PREFIX/bin/sh", listOf("-c", command))
    }

    private val digestPattern = Regex("[0-9a-f]{64}")
    private val systemEnvironment = listOf(
        "ANDROID_ROOT", "ANDROID_DATA", "ANDROID_RUNTIME_ROOT", "ANDROID_ART_ROOT",
        "ANDROID_I18N_ROOT", "ANDROID_TZDATA_ROOT", "BOOTCLASSPATH", "DEX2OATBOOTCLASSPATH",
        "SYSTEMSERVERCLASSPATH", "STANDALONE_SYSTEMSERVER_JARS",
    )

    /**
     * The user must place the current, unmodified exported rish + dex in Termux's
     * private home. Check both before running the known script, never fetch or
     * install a script. No Termux LD_PRELOAD, PATH, environment hooks, or user
     * shell config are passed to the privileged host. An identity check in the
     * remote shell also refuses a Root handoff if the service changes in flight.
     */
    fun rish(command: String, scriptDigest: String, dexDigest: String, environment: Map<String, String>): Command {
        require(valid(command) && digestPattern.matches(scriptDigest) && digestPattern.matches(dexDigest))
        val cleanEnvironment = listOf(
            "PATH=/system/bin", "HOME=/data/local/tmp", "TMPDIR=/data/local/tmp",
            "RISH_APPLICATION_ID=$PACKAGE",
        ) + systemEnvironment.mapNotNull { key ->
            val value = environment[key]
            if (value.isNullOrBlank() || value.length > 32 * 1024 || '\u0000' in value) null
            else "$key=$value"
        }
        return Command("\$PREFIX/bin/sh",
            listOf("-c", RISH_WRAPPER, "monetsu-termux", command, scriptDigest, dexDigest) + cleanEnvironment)
    }

    private const val RISH_WRAPPER = """
set -eu
script="${'$'}PWD/rish"
dex="${'$'}PWD/rish_monetsu.dex"
if [ ! -f "${'$'}script" ] || [ -L "${'$'}script" ] || [ ! -f "${'$'}dex" ] || [ -L "${'$'}dex" ]; then
    printf '%s\n' 'MonetSU rish: export the current unmodified rish and rish_monetsu.dex to Termux home' >&2
    exit 125
fi
script_hash=${'$'}(/system/bin/toybox sha256sum "${'$'}script")
dex_hash=${'$'}(/system/bin/toybox sha256sum "${'$'}dex")
if [ "${'$'}{script_hash%% *}" != "${'$'}2" ] || [ "${'$'}{dex_hash%% *}" != "${'$'}3" ]; then
    printf '%s\n' 'MonetSU rish: exported file hash mismatch; update both exports' >&2
    exit 125
fi
command=${'$'}1
shift 3
printf '%s\n' "${'$'}command" | /system/bin/env -i "${'$'}@" /system/bin/sh "${'$'}script" -c '
if [ "${'$'}(/system/bin/id -u)" != 2000 ]; then
    printf "%s\n" "MonetSU rish: expected Shell UID 2000; command was not run" >&2
    exit 126
fi
cd /data/local/tmp || exit 126
exec /system/bin/sh
' monetsu-rish
"""
}
