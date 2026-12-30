package com.monetcarlos.monetsu.manager.starter

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.UserManager
import android.provider.Settings
import com.monetcarlos.monetsu.manager.MonetSUSettings
import com.monetcarlos.monetsu.manager.tools.DebugPauseService
import com.monetcarlos.monetsu.manager.utils.UserHandleCompat

/** A foreground route preference and first-authorization guide, not a new privilege. */
internal object CaesarMode {
    const val ENABLED = "caesar_mode"
    const val DEFAULT = false

    fun enabled(): Boolean = MonetSUSettings.getPreferences().getBoolean(ENABLED, DEFAULT)

    fun hasWifi(context: Context): Boolean = runCatching {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        manager.allNetworks.any {
            manager.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }
    }.getOrDefault(false)

    fun localRoute(context: Context): CaesarRoutePolicy.Route? = runCatching {
        CaesarRoutePolicy.route(
            helperReady = mayUseHelper(context),
            tcpAuthorized = TcpDebugging.hasAuthorization(),
            candidatePort = TcpDebugging.selectedPort() ?: TcpDebugging.rememberedPort(),
        )
    }.getOrNull()

    // Prepared helper still belongs to the existing Android user, current boot,
    // signed manager and original Shell grant. Never turn debugging on here.
    fun mayUseHelper(context: Context): Boolean = runCatching {
        val user = context.getSystemService(UserManager::class.java)
        UserHandleCompat.myUserId() == 0 && user.isUserUnlocked &&
            !user.hasUserRestriction(UserManager.DISALLOW_DEBUGGING_FEATURES) &&
            Settings.Global.getInt(context.contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1 &&
            !DebugPauseService.isPausingDeveloperOptions(context) &&
            OfflineAccess.canStart()
    }.getOrDefault(false)
}
