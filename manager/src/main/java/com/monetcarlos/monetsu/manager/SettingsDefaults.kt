package com.monetcarlos.monetsu.manager

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reset only the allowlisted presentation/general overrides in one durable
 * preference transaction. Does not invoke services, alter Android settings,
 * read credentials, remove authorization state, or delete files.
 */
internal object SettingsDefaults {
    suspend fun restore(): Boolean = withContext(Dispatchers.IO) {
        val prefs = MonetSUSettings.getPreferences()
        val editor = prefs.edit()
        SettingsDefaultsPolicy.removeDefaults { key -> editor.remove(key) }
        editor.commit() && SettingsDefaultsPolicy.removalKeys().none { prefs.contains(it) }
    }
}
