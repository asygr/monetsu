package com.monetcarlos.monetsu.manager.diagnostics

import org.junit.Assert.*
import org.junit.Test

class StartupInitializationPolicyTest {
    @Test fun guardIsOptIn() = assertFalse(StartupInitializationPolicy.GUARD_DEFAULT)

    @Test fun discoveryPermissionIsRequiredOnlyForDiscovery() {
        val policy = StartupInitializationPolicy
        for (required in listOf(false, true, null)) {
            for (granted in listOf(false, true, null)) {
                assertFalse(policy.needsDiscoveryPermission(30475, null, required, granted))
                assertFalse(policy.needsDiscoveryPermission(null, 37123, required, granted))
                assertEquals(required != false && granted != true,
                    policy.needsDiscoveryPermission(null, null, required, granted))
            }
        }
    }
}
