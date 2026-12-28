// Modified for MonetSU by MonetCarlos. See NOTICE.
package com.monetcarlos.monetsu.server;

import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageManager;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.os.IBinder;
import android.os.ServiceManager;
import android.os.UserHandle;

import static com.monetcarlos.monetsu.server.ServerConstants.*;

/** Shell suspension is distinct from disabling. Never adopt an existing suspension. */
final class AdbFreeze {
    private static final String EXTRA = ServerConstants.MANAGER_APPLICATION_ID + ".freeze.v1";

    private AdbFreeze() {}

    static boolean suspended(PackageInfo app) {
        return (app.applicationInfo.flags & ApplicationInfo.FLAG_SUSPENDED) != 0;
    }

    private static boolean stopped(PackageInfo app) {
        return (app.applicationInfo.flags & ApplicationInfo.FLAG_STOPPED) != 0;
    }

    // Launcher extras live and expire with the suspension, including across service restarts.
    private static String marker(PackageInfo app, boolean stopped) {
        return app.packageName + ":" + app.applicationInfo.uid + ":" + app.firstInstallTime + ":" + stopped;
    }

    private static String readMarker(PackageInfo app) throws ReflectiveOperationException {
        Class<?> api = Class.forName("android.content.pm.ILauncherApps");
        Object launcher = Class.forName("android.content.pm.ILauncherApps$Stub")
                .getMethod("asInterface", IBinder.class).invoke(null, ServiceManager.getService("launcherapps"));
        Bundle extras = (Bundle) api.getMethod("getSuspendedPackageLauncherExtras", String.class, UserHandle.class)
                .invoke(launcher, app.packageName, UserHandle.getUserHandleForUid(app.applicationInfo.uid));
        return extras == null ? null : extras.getString(EXTRA);
    }

    static boolean owned(PackageInfo app) {
        if (!suspended(app)) return false;
        try {
            String value = readMarker(app);
            return marker(app, false).equals(value) || marker(app, true).equals(value);
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return false;
        }
    }

    static int freeze(IPackageManager pm, PackageInfo app, int user) throws ReflectiveOperationException {
        String name = app.packageName;
        String userArg = Integer.toString(user);
        if (suspended(app) || readMarker(app) != null) return FREEZE_UNAVAILABLE;
        String value = marker(app, stopped(app));
        boolean sent = AppFreeze.command("package", "suspend", "--user", userArg, "--les", EXTRA, value, name);
        PackageInfo paused = AppFreeze.refresh(app, user);
        if (paused == null || !suspended(paused)) return FREEZE_COMPAT_FAILED;
        if (!owned(paused)) {
            // An OEM may ignore --les. Roll back only a fresh suspension made by shell.
            if (sent && "com.android.shell".equals(IPackageManager.class
                    .getMethod("getSuspendingPackage", String.class, int.class).invoke(pm, name, user))) {
                AppFreeze.command("package", "unsuspend", "--user", userArg, name);
            }
            return FREEZE_UNCONFIRMED;
        }
        boolean complete = false;
        try {
            if (!AppFreeze.isProtectedNow(pm, paused, user)) {
                if (!stopped(paused)) AppFreeze.command("activity", "force-stop", "--user", userArg, name);
                PackageInfo after = AppFreeze.refresh(app, user);
                complete = after != null && stopped(after) && owned(after);
            }
            if (complete) return FREEZE_COMPAT_OK;
        } finally {
            if (!complete) restore(pm, app, user);
        }
        return FREEZE_COMPAT_FAILED;
    }

    static int restore(IPackageManager pm, PackageInfo app, int user) throws ReflectiveOperationException {
        String name = app.packageName;
        PackageInfo current = AppFreeze.refresh(app, user);
        if (current == null || !suspended(current)) return FREEZE_UNAVAILABLE;
        String value = readMarker(app);
        boolean wasStopped = marker(app, true).equals(value);
        if (!wasStopped && !marker(app, false).equals(value)) return FREEZE_UNAVAILABLE;
        AppFreeze.command("package", "unsuspend", "--user", Integer.toString(user), name);
        PackageInfo after = AppFreeze.refresh(app, user);
        if (after == null || suspended(after)) return FREEZE_UNCONFIRMED;
        if (!wasStopped && stopped(after)) {
            // Clear only the stopped bit we set. Do not launch the app.
            AppFreeze.command("package", "unstop", "--user", Integer.toString(user), name);
            after = AppFreeze.refresh(app, user);
            if (after == null || suspended(after)) return FREEZE_UNCONFIRMED;
            if (stopped(after)) {
                // Older package shells lack "unstop".
                IPackageManager.class.getMethod("setPackageStoppedState", String.class, boolean.class, int.class)
                        .invoke(pm, name, false, user);
                after = AppFreeze.refresh(app, user);
                if (after == null || stopped(after) || suspended(after)) return FREEZE_UNCONFIRMED;
            }
        }
        return FREEZE_OK;
    }
}
