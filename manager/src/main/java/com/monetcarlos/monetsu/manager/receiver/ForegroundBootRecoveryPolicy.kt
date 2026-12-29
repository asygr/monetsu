package com.monetcarlos.monetsu.manager.receiver

internal object ForegroundBootRecoveryPolicy {
    fun allowed(boot: Int, lastConnected: Int, lastScheduled: Int,
        lastForegroundAttempt: Int, automaticAllowed: Boolean): Boolean =
        boot > 0 && automaticAllowed && lastConnected != boot &&
            lastForegroundAttempt != boot &&
            ((lastConnected in 1 until boot) || lastScheduled == boot)
}
