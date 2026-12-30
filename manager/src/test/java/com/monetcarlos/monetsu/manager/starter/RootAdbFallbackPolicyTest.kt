package com.monetcarlos.monetsu.manager.starter

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RootAdbFallbackPolicyTest {
    private fun eligible(source: StartSource = StartSource.MANUAL,
                         failure: StartFailure = StartFailure.ROOT_DENIED,
                         requested: Boolean = true, ready: Boolean = true,
                         replacing: Boolean = false, specialRoute: Boolean = false) =
        RootAdbFallbackPolicy.eligible(source, failure, requested, ready, replacing, specialRoute)

    private fun ready(optedIn: Boolean = true, primaryUser: Boolean = true, unlocked: Boolean = true,
                      automaticAllowed: Boolean = true, developerOptionsEnabled: Boolean = true,
                      wirelessEnabled: Boolean = true, debuggingPaused: Boolean = false,
                      debuggingRestricted: Boolean = false, paired: Boolean = true) =
        RootAdbFallbackPolicy.ready(optedIn, primaryUser, unlocked, automaticAllowed,
            developerOptionsEnabled, wirelessEnabled, debuggingPaused, debuggingRestricted, paired)

    @Test fun disabledByDefaultAndExplicitlyRequested() {
        assertFalse(RootAdbFallbackPolicy.DEFAULT)
        assertFalse(ready(optedIn = false))
        assertFalse(eligible(requested = false))
        assertFalse(eligible(ready = false))
        assertTrue(ready())
        assertTrue(eligible())
        assertTrue(eligible(source = StartSource.BOOT))
    }

    @Test fun onlyEarlyRootDenialCanFallback() {
        for (failure in StartFailure.entries) {
            if (failure != StartFailure.ROOT_DENIED) assertFalse(failure.name, eligible(failure = failure))
        }
        assertFalse(StartFailure.ROOT_ADB_FALLBACK_FAILED.retryable)
        assertFalse(eligible(replacing = true))
        assertFalse(eligible(specialRoute = true))
        assertFalse(eligible(source = StartSource.RECOVERY))
        assertFalse(eligible(source = StartSource.FOREGROUND_RECONNECT))
    }

    @Test fun readyRequiresAnExistingAllowedShellRoute() {
        assertFalse(ready(primaryUser = false))
        assertFalse(ready(unlocked = false))
        assertFalse(ready(automaticAllowed = false))
        assertFalse(ready(developerOptionsEnabled = false))
        assertFalse(ready(wirelessEnabled = false))
        assertFalse(ready(debuggingPaused = true))
        assertFalse(ready(debuggingRestricted = true))
        assertFalse(ready(paired = false))
    }
}
