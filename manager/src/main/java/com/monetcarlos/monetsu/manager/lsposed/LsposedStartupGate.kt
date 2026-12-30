package com.monetcarlos.monetsu.manager.lsposed

import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.os.UserManager
import com.monetcarlos.monetsu.manager.BuildConfig
import com.monetcarlos.monetsu.manager.MonetSUSettings
import com.monetcarlos.monetsu.manager.utils.UserHandleCompat

internal object LsposedStartupGate {
    fun optedIn(): Boolean = MonetSUSettings.getPreferences().getBoolean(
        LsposedStartupPolicy.ENABLED, LsposedStartupPolicy.DEFAULT)

    @Suppress("DEPRECATION")
    fun status(context: Context): LsposedStartupPolicy.Status = runCatching {
        val user = context.getSystemService(UserManager::class.java)
        if (context.packageName != LsposedStartupPolicy.HOST_PACKAGE ||
            Application.getProcessName() != LsposedStartupPolicy.HOST_PACKAGE ||
            UserHandleCompat.myUserId() != 0 || !user.isUserUnlocked ||
            user.hasUserRestriction(UserManager.DISALLOW_DEBUGGING_FEATURES)) {
            return@runCatching LsposedStartupPolicy.Status.UNAVAILABLE
        }

        val pm = context.packageManager
        val module = try {
            pm.getPackageInfo(LsposedStartupPolicy.MODULE_PACKAGE, 0)
        } catch (_: PackageManager.NameNotFoundException) {
            return@runCatching LsposedStartupPolicy.Status.MISSING
        }
        LsposedStartupPolicy.status(
            hostProcess = true,
            primaryUnlockedUser = true,
            modulePresent = module.applicationInfo?.enabled == true,
            matchingSignature = pm.checkSignatures(
                context.packageName, LsposedStartupPolicy.MODULE_PACKAGE) == PackageManager.SIGNATURE_MATCH,
            matchingVersion = module.longVersionCode == BuildConfig.VERSION_CODE.toLong(),
            loadedMarker = LsposedStartupBridge.loadedVersion() == BuildConfig.VERSION_CODE,
        )
    }.getOrDefault(LsposedStartupPolicy.Status.UNAVAILABLE)

    fun allowed(context: Context, requestedExplicitly: Boolean): Boolean =
        LsposedStartupPolicy.allowed(status(context), optedIn(), requestedExplicitly)
}
