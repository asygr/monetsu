package com.monetcarlos.monetsu.manager.diagnostics

internal object StartupCrashPolicy {
    const val WINDOW_MS = 15_000L
    const val SETTLE_MS = 8_000L

    fun confirmedStartupCrash(
        startedAt: Long, previousPid: Int, currentPid: Int, exitAt: Long?, exitPid: Int,
        crashReason: Boolean,
    ): Boolean = startedAt > 0L && previousPid > 0 && previousPid != currentPid &&
        exitAt != null && exitPid == previousPid && crashReason &&
        exitAt >= startedAt && exitAt - startedAt <= WINDOW_MS
}
