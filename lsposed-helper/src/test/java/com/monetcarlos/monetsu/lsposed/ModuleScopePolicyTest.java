package com.monetcarlos.monetsu.lsposed;

import org.junit.Test;
import static org.junit.Assert.*;

public class ModuleScopePolicyTest {
    private static final String HOST = ModuleScopePolicy.HOST_PACKAGE;
    private static final String MODULE = ModuleScopePolicy.MODULE_PACKAGE;

    @Test public void onlyMainHostProcessAndSupportedFramework() {
        assertTrue(ModuleScopePolicy.processAllowed(HOST, false, "LSPosed", 102));
        assertFalse(ModuleScopePolicy.processAllowed(HOST, true, "LSPosed", 102));
        assertFalse(ModuleScopePolicy.processAllowed("system_server", true, "LSPosed", 102));
        assertFalse(ModuleScopePolicy.processAllowed(HOST + ":remote", false, "LSPosed", 102));
        assertFalse(ModuleScopePolicy.processAllowed(HOST, false, "Unknown", 102));
        assertFalse(ModuleScopePolicy.processAllowed(HOST, false, "LSPosed", 101));
        assertFalse(ModuleScopePolicy.processAllowed(null, false, "LSPosed", 102));
    }

    @Test public void onlyMatchingFirstPackageInItsOwnUid() {
        assertTrue(ModuleScopePolicy.packageAllowed(HOST, HOST, MODULE, true, 10001, 10001));
        assertFalse(ModuleScopePolicy.packageAllowed(HOST, HOST, MODULE, false, 10001, 10001));
        assertFalse(ModuleScopePolicy.packageAllowed(HOST, HOST, MODULE, true, 10001, 0));
        assertFalse(ModuleScopePolicy.packageAllowed(HOST, HOST, MODULE, true, 10001, 2000));
        assertFalse(ModuleScopePolicy.packageAllowed("android", HOST, MODULE, true, 10001, 10001));
        assertFalse(ModuleScopePolicy.packageAllowed(HOST, "android", MODULE, true, 10001, 10001));
        assertFalse(ModuleScopePolicy.packageAllowed(HOST, HOST, "other", true, 10001, 10001));
    }
}
