package com.monetcarlos.monetsu.lsposed;

import android.content.pm.ApplicationInfo;
import android.os.Process;

import io.github.libxposed.api.XposedModule;

/**
 * A minimal opt-in integration that reports the actual module load to its own host.
 * It installs no hooks and performs no privileged operations; the host always asks
 * for the ordinary Root authorization separately via its existing starter.
 */
public final class MonetSUStartupModule extends XposedModule {
    private boolean processAllowed;

    @Override
    public void onModuleLoaded(ModuleLoadedParam param) {
        processAllowed = ModuleScopePolicy.processAllowed(param.getProcessName(),
                param.isSystemServer(), getFrameworkName(), getApiVersion());
    }

    @Override
    public void onPackageReady(PackageReadyParam param) {
        if (!processAllowed) return;
        ApplicationInfo app = param.getApplicationInfo();
        ApplicationInfo module = getModuleApplicationInfo();
        if (app == null || module == null || !ModuleScopePolicy.packageAllowed(
                param.getPackageName(), app.packageName, module.packageName,
                param.isFirstPackage(), app.uid, Process.myUid())) return;

        // This is an ordinary call into a stable, app-owned bridge, not a
        // modification of any authorization/UID checks or framework method.
        try {
            Class<?> bridge = Class.forName(
                    "com.monetcarlos.monetsu.manager.lsposed.LsposedStartupBridge",
                    false, param.getClassLoader());
            if (bridge.getClassLoader() != param.getClassLoader()) return;
            bridge.getMethod("reportLoaded", String.class, int.class, int.class,
                    String.class, int.class).invoke(null, module.packageName,
                    ModuleScopePolicy.PROTOCOL, BuildConfig.VERSION_CODE,
                    getFrameworkName(), getApiVersion());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // Older/unsupported host, absent entry or unexpected class loader:
            // leave the host's optional startup entry unavailable.
        }
    }
}
