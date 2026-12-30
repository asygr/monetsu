package com.monetcarlos.monetsu.manager.lsposed;

import android.app.Application;

/**
 * Stable in-process LSPosed status entry point. This stores only a diagnostic
 * marker; it cannot start a service, grant privileges, modify settings, or
 * authorize an app. The actual root authorization is always performed by
 * MonetSU's existing starter. This is not a trust boundary against injected code.
 */
public final class LsposedStartupBridge {
    private LsposedStartupBridge() {}

    private static final String HOST_PACKAGE = "com.monetcarlos.monetsu";
    private static final String MODULE_PACKAGE = HOST_PACKAGE + ".lsposed";
    static final int PROTOCOL = 1;
    private static volatile int loadedVersion;

    public static void reportLoaded(String modulePackage, int protocol, int versionCode,
                                    String framework, int frameworkApi) {
        if (HOST_PACKAGE.equals(Application.getProcessName())
                && MODULE_PACKAGE.equals(modulePackage) && protocol == PROTOCOL
                && versionCode > 0 && "LSPosed".equalsIgnoreCase(framework)
                && frameworkApi >= 102) {
            loadedVersion = versionCode;
        }
    }

    static int loadedVersion() {
        return loadedVersion;
    }
}
