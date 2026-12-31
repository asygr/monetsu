package com.monetcarlos.monetsu.manager.tools

import android.app.usage.UsageEvents.Event

/** Keep only the current foreground identity, in memory and for this session. */
internal class DebugPauseForeground {
    var packageName: String? = null
        private set

    private var activityName: String? = null

    fun clear() {
        activityName = null
        packageName = null
    }

    fun accept(type: Int, pkg: String?, activity: String?) {
        when (type) {
            Event.ACTIVITY_RESUMED -> {
                packageName = pkg
                activityName = activity
            }
            Event.ACTIVITY_PAUSED, Event.ACTIVITY_STOPPED -> {
                // A splash activity can stop after the main one has resumed.
                // If either class is missing, favor restoring device settings.
                if (pkg == packageName &&
                    (activity.isNullOrEmpty() || activityName.isNullOrEmpty() || activity == activityName)
                ) clear()
            }
        }
    }
}
