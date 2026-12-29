package com.monetcarlos.monetsu.manager.starter

import org.junit.Assert.*
import org.junit.Test

class WirelessRestorePolicyTest {
    private fun allowed(sdk: Int = 31, requested: Boolean = true, primary: Boolean = true,
        unlocked: Boolean = true, paired: Boolean = true, permission: Boolean = true,
        developer: Boolean = true, paused: Boolean = false, restricted: Boolean = false) =
        WirelessRestorePolicy.allowed(sdk, requested, primary, unlocked, paired, permission, developer, paused, restricted)

    @Test fun eligibleDeviceMayRestoreOnAndroid12AndNewer() {
        for (sdk in 31..37) assertTrue("SDK $sdk", allowed(sdk = sdk))
        assertFalse(allowed(sdk = 29))
    }

    @Test fun noRestoreWithoutExplicitRequestOrSecureSettingsGrant() {
        assertFalse(allowed(requested = false))
        assertFalse(allowed(permission = false))
    }

    @Test fun noRestoreWithoutTrustedIdentityAndFirstUnlock() {
        assertFalse(allowed(primary = false))
        assertFalse(allowed(unlocked = false))
        assertFalse(allowed(paired = false))
    }

    @Test fun noRestoreWhenDebuggingIsDisabledPausedOrRestricted() {
        assertFalse(allowed(developer = false))
        assertFalse(allowed(paused = true))
        assertFalse(allowed(restricted = true))
    }
}
