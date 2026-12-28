// Modified for MonetSU by MonetCarlos. See NOTICE.
package com.monetcarlos.monetsu.server;

public class ServerConstants {

    public static final int MANAGER_APP_NOT_FOUND = 50;

    public static final String PERMISSION = "moe.shizuku.manager.permission.API_V23";
    public static final String MANAGER_APPLICATION_ID = "com.monetcarlos.monetsu";
    public static final String REQUEST_PERMISSION_ACTION = MANAGER_APPLICATION_ID + ".intent.action.REQUEST_PERMISSION";

    public static final int BINDER_TRANSACTION_getApplications = 10001;
    public static final int BINDER_TRANSACTION_RUNTIME_LOG = 10002;
    public static final int BINDER_TRANSACTION_CLEAR_RUNTIME_LOG = 10003;
    public static final int BINDER_TRANSACTION_ROOT_DROPPED = 10004;
    public static final int BINDER_TRANSACTION_GET_INSTALLED_APPLICATIONS = 10005;
    public static final int BINDER_TRANSACTION_START_SCENE_ADB = 10006;
    public static final int BINDER_TRANSACTION_ADB_APP_STATUS = 10007;
    public static final int BINDER_TRANSACTION_START_ADB_APP = 10008;
    public static final int BINDER_TRANSACTION_STOP_ADB_APP = 10009;
    public static final int BINDER_TRANSACTION_AUTHORIZATION_DIAGNOSTICS = 10010;
    public static final int BINDER_TRANSACTION_FREEZE_APPS = 10011;
    public static final int BINDER_TRANSACTION_SET_APP_FROZEN = 10012;
    public static final int BINDER_TRANSACTION_SET_WATCHDOG = 10013;
    public static final int BINDER_TRANSACTION_ALLOWLIST_ONLY = 10014;
    public static final int BINDER_TRANSACTION_RECONNECT_AUTHORIZED_APP = 10015;
    public static final int BINDER_TRANSACTION_ACCESSIBILITY_TARGET_POLICY = 10016;
    // Optional request mode and result after the legacy booleans.
    public static final int FREEZE_ALLOW_COMPAT = 1;
    public static final int FREEZE_RESTORE_COMPAT = 2;
    public static final int FREEZE_ROW_COMPAT = 2;
    public static final int FREEZE_OK = 0;
    public static final int FREEZE_UNAVAILABLE = 1;
    public static final int FREEZE_DENIED = 2;
    public static final int FREEZE_ADB_SYSTEM_DENIED = 3;
    public static final int FREEZE_UNCONFIRMED = 4;
    public static final int FREEZE_ROOT_DROPPED = 5;
    public static final int FREEZE_COMPAT_OK = 6;
    public static final int FREEZE_COMPAT_FAILED = 7;
    public static final int FLAG_SESSION_ALLOWED = 1 << 16;
}
