package com.monetcarlos.monetsu.server;

import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER;
import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED;

import static com.monetcarlos.monetsu.server.ServerConstants.FREEZE_ADB_SYSTEM_DENIED;
import static com.monetcarlos.monetsu.server.ServerConstants.FREEZE_DENIED;
import static com.monetcarlos.monetsu.server.ServerConstants.FREEZE_OK;
import static com.monetcarlos.monetsu.server.ServerConstants.FREEZE_UNAVAILABLE;
import static com.monetcarlos.monetsu.server.ServerConstants.FREEZE_UNCONFIRMED;

import android.content.ComponentName;
import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageManager;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Parcel;
import android.os.Process;
import android.os.ServiceManager;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import rikka.hidden.compat.PackageManagerApis;
import rikka.parcelablelist.ParcelableListSlice;

final class AppFreeze {
    private static final Set<String> PROTECTED = Set.of(
            ServerConstants.MANAGER_APPLICATION_ID, "moe.shizuku.privileged.api",
            "com.android.settings", "com.android.systemui",
            "com.android.packageinstaller", "com.google.android.packageinstaller",
            "com.android.permissioncontroller", "com.google.android.permissioncontroller");

    private AppFreeze() {}

    static void writeApps(Parcel reply, int userId) throws ReflectiveOperationException {
        IPackageManager pm = packageManager();
        HomePackages homes = homePackages(pm, userId);
        var readState = IPackageManager.class.getMethod("getApplicationEnabledSetting", String.class, int.class);
        ArrayList<PackageInfo> apps = new ArrayList<>();
        ArrayList<Integer> states = new ArrayList<>();
        ArrayList<Integer> selectable = new ArrayList<>();
        for (PackageInfo app : ClientPackages.read(PackageManager.GET_SERVICES, userId)) {
            ApplicationInfo info = app.applicationInfo;
            if (info == null) continue;
            int state;
            try {
                state = (int) readState.invoke(pm, app.packageName, userId);
            } catch (ReflectiveOperationException | RuntimeException error) {
                // The package may have been removed since enumeration.
                continue;
            }
            boolean available = !isProtected(app, homes) && (state == COMPONENT_ENABLED_STATE_DISABLED_USER ||
                    info.enabled && (state == COMPONENT_ENABLED_STATE_DEFAULT || state == COMPONENT_ENABLED_STATE_ENABLED));
            boolean compat = AdbFreeze.owned(app);
            if (AdbFreeze.suspended(app) && !compat) available = false;
            app.services = null;
            apps.add(app);
            states.add(state);
            selectable.add(!available ? 0 : compat ? ServerConstants.FREEZE_ROW_COMPAT : 1);
        }
        reply.writeNoException();
        new ParcelableListSlice<>(apps).writeToParcel(reply, 0);
        reply.writeIntArray(states.stream().mapToInt(Integer::intValue).toArray());
        reply.writeIntArray(selectable.stream().mapToInt(Integer::intValue).toArray());
    }

    static synchronized int change(int userId, String name, int uid, long installedAt,
                                   boolean freeze, int expectedState, int restoreState,
                                   boolean systemRiskAccepted, int mode, boolean rootDropped) {
        if (name == null) return FREEZE_UNAVAILABLE;
        try {
            IPackageManager pm = packageManager();
            PackageInfo app = PackageManagerApis.getPackageInfoNoThrow(name, PackageManager.GET_SERVICES, userId);
            if (!samePackage(app, name, uid, installedAt)) return FREEZE_UNAVAILABLE;
            // Re-read roles and flags here: a different launcher may have become
            // the default while the manager was showing the warning.
            if (isProtected(app, homePackages(pm, userId))) return FREEZE_UNAVAILABLE;
            if (freeze && isSystem(app.applicationInfo) && !systemRiskAccepted) return FREEZE_UNAVAILABLE;

            var readState = IPackageManager.class.getMethod("getApplicationEnabledSetting", String.class, int.class);
            int state = (int) readState.invoke(pm, name, userId);
            if (mode == ServerConstants.FREEZE_RESTORE_COMPAT) {
                if (freeze || state != expectedState || !isSystem(app.applicationInfo)) return FREEZE_UNAVAILABLE;
                return AdbFreeze.restore(pm, app, userId);
            }
            if (AdbFreeze.suspended(app)) return FREEZE_UNAVAILABLE;
            int target;
            if (freeze) {
                if (state != expectedState || !app.applicationInfo.enabled) return FREEZE_UNAVAILABLE;
                if (state != COMPONENT_ENABLED_STATE_DEFAULT && state != COMPONENT_ENABLED_STATE_ENABLED) return FREEZE_UNAVAILABLE;
                target = COMPONENT_ENABLED_STATE_DISABLED_USER;
            } else {
                if (state != COMPONENT_ENABLED_STATE_DISABLED_USER) return FREEZE_UNAVAILABLE;
                if (restoreState != COMPONENT_ENABLED_STATE_DEFAULT && restoreState != COMPONENT_ENABLED_STATE_ENABLED) return FREEZE_UNAVAILABLE;
                target = restoreState;
            }
            int failure = setViaBinder(pm, name, target, userId, freeze && isSystem(app.applicationInfo));
            int actual = (int) readState.invoke(pm, name, userId);
            if (actual == target) return FREEZE_OK;
            boolean allowCompat = Process.myUid() == Process.SHELL_UID && !rootDropped && freeze &&
                    systemRiskAccepted && mode == ServerConstants.FREEZE_ALLOW_COMPAT;
            // Only a service already running as root may try the platform CLI.
            // Never acquire su here, including when the user chose to drop privileges.
            if ((!allowCompat && Process.myUid() != 0) || !isSystem(app.applicationInfo) || actual != state) return failure;

            // Revalidate the confirmed package and its current role before a second attempt.
            PackageInfo current = PackageManagerApis.getPackageInfoNoThrow(name, PackageManager.GET_SERVICES, userId);
            if (!samePackage(current, name, uid, installedAt) || !isSystem(current.applicationInfo) ||
                    isProtected(current, homePackages(pm, userId)) || (freeze && !current.applicationInfo.enabled)) {
                return FREEZE_UNAVAILABLE;
            }
            if ((int) readState.invoke(pm, name, userId) != state) return FREEZE_UNCONFIRMED;
            if (allowCompat) return AdbFreeze.freeze(pm, current, userId);
            runRootPackageCommand(name, userId, target);
            // Some OEM builds return exit code 0 even when the setting was ignored.
            return (int) readState.invoke(pm, name, userId) == target ? FREEZE_OK : failure;
        } catch (ReflectiveOperationException | RuntimeException error) {
            return FREEZE_UNCONFIRMED;
        }
    }

    static PackageInfo refresh(PackageInfo expected, int userId) {
        PackageInfo current = PackageManagerApis.getPackageInfoNoThrow(expected.packageName, PackageManager.GET_SERVICES, userId);
        return samePackage(current, expected.packageName, expected.applicationInfo.uid, expected.firstInstallTime)
                ? current : null;
    }

    static boolean isProtectedNow(IPackageManager pm, PackageInfo app, int userId) throws ReflectiveOperationException {
        return isProtected(app, homePackages(pm, userId));
    }

    private static boolean samePackage(PackageInfo app, String name, int uid, long installedAt) {
        return app != null && app.applicationInfo != null && app.applicationInfo.uid == uid &&
                app.firstInstallTime == installedAt && name.equals(app.packageName);
    }

    // Report a denial only if the setter itself rejected the change. The caller always
    // reads the setting back before reporting success or considering a fallback.
    private static int setViaBinder(IPackageManager pm, String name, int target, int userId, boolean systemFreeze) {
        try {
            IPackageManager.class.getMethod("setApplicationEnabledSetting",
                    String.class, int.class, int.class, int.class, String.class)
                    .invoke(pm, name, target, 0, userId, Process.myUid() == 0 ? "root" : "com.android.shell");
        } catch (InvocationTargetException failure) {
            if (failure.getCause() instanceof SecurityException) {
                return systemFreeze && Process.myUid() == Process.SHELL_UID
                        ? FREEZE_ADB_SYSTEM_DENIED : FREEZE_DENIED;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The direct setter may not be available on this build.
        }
        return FREEZE_UNCONFIRMED;
    }

    private static void runRootPackageCommand(String name, int userId, int target) {
        String action = switch (target) {
            case COMPONENT_ENABLED_STATE_DISABLED_USER -> "disable-user";
            case COMPONENT_ENABLED_STATE_ENABLED -> "enable";
            case COMPONENT_ENABLED_STATE_DEFAULT -> "default-state";
            default -> throw new IllegalArgumentException("Unsupported package state");
        };
        command("package", action, "--user", Integer.toString(userId), name);
    }

    static boolean command(String... args) {
        ArrayList<String> argv = new ArrayList<>();
        argv.add("/system/bin/cmd");
        java.util.Collections.addAll(argv, args);
        File sink = new File("/dev/null");
        java.lang.Process process = null;
        try {
            process = new ProcessBuilder(argv.toArray(new String[0])).redirectInput(sink).redirectOutput(sink).redirectError(sink).start();
            return process.waitFor(5, TimeUnit.SECONDS) && process.exitValue() == 0;
        } catch (IOException ignored) {
            // The caller verifies the actual state, including when cmd is unavailable.
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } finally {
            if (process != null && process.isAlive()) process.destroyForcibly();
        }
        return false;
    }

    private static IPackageManager packageManager() {
        return IPackageManager.Stub.asInterface(ServiceManager.getService("package"));
    }

    private static final class HomePackages {
        final Set<String> candidates = new HashSet<>();
        String defaultHome;
    }

    private static HomePackages homePackages(IPackageManager pm, int userId) throws ReflectiveOperationException {
        ArrayList<ResolveInfo> homes = new ArrayList<>();
        ComponentName current = (ComponentName) IPackageManager.class.getMethod("getHomeActivities", java.util.List.class)
                .invoke(pm, homes);
        HomePackages result = new HomePackages();
        for (ResolveInfo home : homes) {
            if (home.activityInfo != null) result.candidates.add(home.activityInfo.packageName);
        }
        // getHomeActivities has no user parameter. Only trust a resolved
        // default for the owner and when it is among the reported candidates.
        if (current != null) {
            String name = current.getPackageName();
            if (userId == 0 && result.candidates.contains(name)) result.defaultHome = name;
            result.candidates.add(name);
        }
        return result;
    }

    private static boolean isSystem(ApplicationInfo info) {
        return (info.flags & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0;
    }

    private static boolean isProtected(PackageInfo app, HomePackages homes) {
        ApplicationInfo info = app.applicationInfo;
        if (PROTECTED.contains(app.packageName) || info.uid % 100_000 < Process.FIRST_APPLICATION_UID ||
                (info.flags & ApplicationInfo.FLAG_PERSISTENT) != 0) return true;
        if (homes.candidates.contains(app.packageName) &&
                (homes.defaultHome == null || homes.defaultHome.equals(app.packageName) || !isSystem(info))) return true;
        if (app.services != null) {
            for (var service : app.services) {
                if ("android.permission.BIND_INPUT_METHOD".equals(service.permission)) return true;
            }
        }
        return false;
    }
}
