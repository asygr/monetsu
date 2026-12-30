package com.monetcarlos.monetsu.manager.starter

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Network
import android.net.NetworkRequest
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.UserManager
import android.provider.Settings
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.manager.MonetSUSettings
import com.monetcarlos.monetsu.manager.adb.LocalNetworkAccess
import com.monetcarlos.monetsu.manager.adb.PairingStatus
import com.monetcarlos.monetsu.manager.diagnostics.StartupJournal
import com.monetcarlos.monetsu.manager.receiver.BootMode
import com.monetcarlos.monetsu.manager.receiver.BootStartupJob
import com.monetcarlos.monetsu.manager.tools.DebugPauseService
import com.monetcarlos.monetsu.manager.utils.EnvironmentUtils
import com.monetcarlos.monetsu.manager.utils.UserHandleCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

/** User-configurable foreground action, enabled by default for previously authorized connections. Never enables debugging, requests
 * permission, creates keys, opens TCP ports or replaces a live service. */
internal object SmartReconnect {
    const val ENABLED = "smart_foreground_reconnect"
    const val DEFAULT = SmartReconnectPolicy.DEFAULT
    const val WAIT_WIFI = "smart_reconnect_wait_wifi"
    const val DEFAULT_WAIT_WIFI = true
    private const val STARTUP_BUDGET_MS = 45_000L
    private val gate = SmartReconnectPolicy.AttemptGate()
    private var wifiWait: CompletableDeferred<Boolean>? = null

    // Only abandon the passive wait; do not cancel a boot/manual starter
    // that may already have dispatched its command. Called on the main thread.
    fun cancelWifiWait() { wifiWait?.complete(false) }

    /** Returns true only when a permitted foreground attempt was consumed. */
    suspend fun reconnectOnForeground(context: Context, localOnly: Boolean = false,
                                      stillForeground: () -> Boolean): Boolean {
        val app = context.applicationContext
        val prefs = MonetSUSettings.getPreferences()
        fun allowed(localRoute: Boolean): Boolean {
            if (!prefs.getBoolean(ENABLED, DEFAULT) || !stillForeground()) return false
            return runCatching {
                val user = app.getSystemService(UserManager::class.java)
                SmartReconnectPolicy.eligible(
                    optedIn = prefs.getBoolean(ENABLED, DEFAULT),
                    foreground = stillForeground(),
                    primaryUser = UserHandleCompat.myUserId() == 0,
                    unlocked = user.isUserUnlocked,
                    lastAdb = StartMode.last() == StartMode.WIRELESS,
                    serviceStopped = !MonetSU.pingBinder(),
                    automaticAllowed = ServiceRecovery.automaticAllowed(),
                    developerOptionsEnabled = Settings.Global.getInt(app.contentResolver,
                        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1,
                    debuggingPaused = DebugPauseService.isPausingUsb(app),
                    debuggingRestricted = user.hasUserRestriction(UserManager.DISALLOW_DEBUGGING_FEATURES),
                    bootKnown = ServiceRecovery.bootNumber() > 0,
                    bootStartupPending = CaesarRoutePolicy.blockedByPendingBoot(
                        BootStartupJob.hasPendingStart(app), localRoute),
                    rootBootSelected = BootStartupJob.currentMode(app) == BootMode.ROOT,
                    recoveryPending = ServiceRecovery.ownsRecoveryAttempt(),
                )
            }.getOrDefault(false)
        }

        fun route(): SmartReconnectPolicy.Route? = runCatching {
            // Evaluate local TCP independently; do not need wireless debugging
            // or mDNS permission for a previously verified loopback listener.
            if (CaesarMode.mayUseHelper(app)) return@runCatching SmartReconnectPolicy.Route.OFFLINE
            val tcpPort = TcpDebugging.selectedPort() ?: TcpDebugging.rememberedPort()
            val tcpAuthorized = TcpDebugging.hasAuthorization()
            if (tcpAuthorized && tcpPort != null && tcpPort in 1024..65535) {
                return@runCatching SmartReconnectPolicy.Route.TCP
            }
            val paired = PairingStatus.isPaired()
            val wirelessEnabled = Settings.Global.getInt(app.contentResolver,
                DebuggingPreferences.WIFI_DEBUGGING, 0) == 1
            if (!paired || !wirelessEnabled) return@runCatching null
            val configuredPort = MonetSUSettings.getWirelessPort()
            val localNetwork = LocalNetworkAccess.granted(app)
            val systemPort = if (localNetwork) EnvironmentUtils.getAdbTlsPort() else null
            val wifi = if (localNetwork && systemPort == null && configuredPort == null) {
                val manager = app.getSystemService(ConnectivityManager::class.java)
                manager.allNetworks.any {
                    manager.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
                }
            } else false
            SmartReconnectPolicy.route(
                tcpAuthorized = tcpAuthorized, rememberedTcpPort = tcpPort,
                paired = paired, wirelessEnabled = wirelessEnabled,
                configuredTlsPort = configuredPort, localNetworkGranted = localNetwork,
                systemTlsPort = systemPort, wifiConnected = wifi,
            )
        }.getOrNull()

        if (!allowed(localRoute = true)) return false
        var candidate = route()
        // A queued boot job already waits for Wi-Fi. Otherwise let the
        // existing foreground reconnect wait for one network arrival rather
        // than create another scheduler, poller or background service.
        if (!localOnly && SmartReconnectPolicy.shouldWaitForWifi(
                enabled = prefs.getBoolean(WAIT_WIFI, DEFAULT_WAIT_WIFI),
                eligible = allowed(localRoute = false),
                paired = PairingStatus.isPaired(),
                wifiConnected = CaesarMode.hasWifi(app),
                localRouteReady = candidate != null && candidate != SmartReconnectPolicy.Route.TLS,
                discoveryAllowed = MonetSUSettings.getWirelessPort() != null || LocalNetworkAccess.granted(app),
            )) {
            if (!awaitWifi(app)) return false
            // Allow the existing network-triggered wireless restoration
            // observer to finish before looking for a system listener.
            delay(1_000)
            if (!prefs.getBoolean(WAIT_WIFI, DEFAULT_WAIT_WIFI) || !allowed(localRoute = false)) return false
            candidate = route()
        }
        val requestedRoute = candidate ?: return false
        val localRoute = requestedRoute != SmartReconnectPolicy.Route.TLS
        if (localOnly && !localRoute) return false
        if (!allowed(localRoute)) return false
        if (!gate.tryBegin(SystemClock.elapsedRealtime())) return false
        try {
            // A concurrent manual/boot recovery may install a Binder first. The
            // existing startup lock/no-replacement rules and this repeated guard
            // prevent a second start. Recheck consent and debugger state during
            // startup, not just before the potentially slow connection.
            fun startAllowed() = allowed(localRoute) && route() == requestedRoute
            if (!startAllowed()) return false
            val started = withTimeoutOrNull(STARTUP_BUDGET_MS) {
                ServiceStartup.start(
                    StartMode.WIRELESS, StartSource.FOREGROUND_RECONNECT,
                    allowed = ::startAllowed,
                    offline = requestedRoute == SmartReconnectPolicy.Route.OFFLINE,
                    requireTcp = requestedRoute == SmartReconnectPolicy.Route.TCP,
                )
            }
            if (started == null) {
                StartupJournal.record(StartupJournal.Event.FAILED, "FOREGROUND_RECONNECT / TIMEOUT")
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: StartException) {
            // ServiceStartup records the failure. Do not try a new transport or
            // prompt for authorization when the existing key was rejected.
        } catch (error: Exception) {
            StartupJournal.record(StartupJournal.Event.FAILED,
                "FOREGROUND_RECONNECT / ${error.javaClass.simpleName}")
        } finally {
            gate.finish()
        }
        return true
    }

    private suspend fun awaitWifi(context: Context): Boolean {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        if (wifiWait != null) return false
        val ready = CompletableDeferred<Boolean>()
        wifiWait = ready
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { ready.complete(true) }
        }
        return try {
            manager.registerNetworkCallback(NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build(), callback,
                Handler(Looper.getMainLooper()))
            // Registration precedes the second check, avoiding a missed arrival.
            if (CaesarMode.hasWifi(context)) ready.complete(true)
            ready.await()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        } finally {
            if (wifiWait === ready) wifiWait = null
            runCatching { manager.unregisterNetworkCallback(callback) }
        }
    }
}
