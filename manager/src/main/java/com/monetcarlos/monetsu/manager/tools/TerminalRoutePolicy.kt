package com.monetcarlos.monetsu.manager.tools

internal enum class TerminalIdentity(val label: String) { ADB("ADB"), ROOT("Root") }

internal object TerminalRoutePolicy {
    fun canRun(identity: TerminalIdentity, mode: TerminalMode, serviceUid: Int?, pairedAdb: Boolean): Boolean =
        when (identity) {
            TerminalIdentity.ROOT -> serviceUid == 0
            TerminalIdentity.ADB -> mode == TerminalMode.ADB || serviceUid == SHELL_UID || pairedAdb
        }
}
