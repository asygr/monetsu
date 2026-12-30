package com.monetcarlos.monetsu.lsposed;

/** No Android system/package-spoofing hooks; only the named first-package host process. */
final class ModuleScopePolicy {
    private ModuleScopePolicy() {}

    static final String HOST_PACKAGE = "com.monetcarlos.monetsu";
    static final String MODULE_PACKAGE = HOST_PACKAGE + ".lsposed";
    static final int PROTOCOL = 1;
    static final int MIN_API = 102;

    static boolean processAllowed(String processName, boolean systemServer, String framework, int api) {
        return !systemServer && HOST_PACKAGE.equals(processName) && api >= MIN_API
                && "LSPosed".equalsIgnoreCase(framework);
    }

    static boolean packageAllowed(String packageName, String applicationPackage,
                                  String modulePackage, boolean firstPackage, int appUid, int processUid) {
        return firstPackage && HOST_PACKAGE.equals(packageName)
                && HOST_PACKAGE.equals(applicationPackage) && MODULE_PACKAGE.equals(modulePackage)
                && appUid == processUid;
    }
}
