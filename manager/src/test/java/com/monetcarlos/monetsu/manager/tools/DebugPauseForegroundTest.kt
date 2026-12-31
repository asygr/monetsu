package com.monetcarlos.monetsu.manager.tools

import android.app.usage.UsageEvents.Event
import org.junit.Assert.*
import org.junit.Test

class DebugPauseForegroundTest {
    private val foreground = DebugPauseForeground()

    @Test fun previousActivityStopsAfterMainResumes() {
        foreground.accept(Event.ACTIVITY_RESUMED, "sample", "Launch")
        foreground.accept(Event.ACTIVITY_PAUSED, "sample", "Launch")
        foreground.accept(Event.ACTIVITY_RESUMED, "sample", "Main")
        foreground.accept(Event.ACTIVITY_STOPPED, "sample", "Launch")
        assertEquals("sample", foreground.packageName)
        foreground.accept(Event.ACTIVITY_PAUSED, "sample", "Main")
        assertNull(foreground.packageName)
    }

    @Test fun latePauseDoesNotCloseCurrentActivity() {
        foreground.accept(Event.ACTIVITY_RESUMED, "sample", "Main")
        foreground.accept(Event.ACTIVITY_PAUSED, "sample", "Launch")
        assertEquals("sample", foreground.packageName)
        foreground.accept(Event.ACTIVITY_STOPPED, "sample", "Main")
        assertNull(foreground.packageName)
    }

    @Test fun genuineExitOrAmbiguousIdentitiesAllowRestore() {
        foreground.accept(Event.ACTIVITY_RESUMED, "sample", "Main")
        foreground.accept(Event.ACTIVITY_RESUMED, "launcher", "Home")
        foreground.accept(Event.ACTIVITY_STOPPED, "sample", "Main")
        assertEquals("launcher", foreground.packageName)
        foreground.accept(Event.ACTIVITY_STOPPED, "launcher", null)
        assertNull(foreground.packageName)
        foreground.accept(Event.ACTIVITY_RESUMED, "sample", null)
        foreground.accept(Event.ACTIVITY_PAUSED, "sample", "Main")
        assertNull(foreground.packageName)
    }

    @Test fun screenOffResetsIdentityAndRepeatedEventsAreSafe() {
        repeat(2) { foreground.accept(Event.ACTIVITY_RESUMED, "sample", "Main") }
        foreground.clear()
        foreground.accept(Event.ACTIVITY_STOPPED, "sample", "Main")
        assertNull(foreground.packageName)
    }
}
