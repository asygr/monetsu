package com.monetcarlos.monetsu.manager

internal object UpdateCheckPolicy {
    fun allowed(disabled: Boolean, automatic: Boolean, alreadyChecking: Boolean, manual: Boolean): Boolean =
        !disabled && !alreadyChecking && (manual || automatic)
}
