package com.monetcarlos.monetsu.manager.starter

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.UserManager
import android.provider.Settings
import com.monetcarlos.monetsu.manager.MonetSUSettings
import com.monetcarlos.monetsu.manager.utils.UserHandleCompat
import com.monetcarlos.monetsu.manager.adb.PairingStatus
import com.monetcarlos.monetsu.manager.diagnostics.StartupJournal
import com.monetcarlos.monetsu.manager.diagnostics.StartupJournal.Event
import com.monetcarlos.monetsu.manager.tools.DebugPauseService
import com.monetcarlos.monetsu.manager.receiver.BootStartupJob
import com.monetcarlos.monetsu.manager.receiver.BootMode

/** Opt-in real system settings, not a simulated or app-specific debugging state. */
internal object DebuggingPreferences {
    const val REFRESH_ON_RESUME = "refresh_status_on_resume"
    const val RESTORE_WIRELESS = "restore_wireless_debugging"
    const val DEFAULT_RESTORE_WIRELESS = true
    const val USB_ON_MANUAL_START = "enable_usb_on_manual_start"
    const val DISABLE_USB_AT_BOOT = "disable_usb_debugging_at_boot"
    const val WIFI_DEBUGGING = "adb_wifi_enabled"
    private const val LAST_USB_BOOT = "last_usb_debugging_boot"
    private val prefs get() = MonetSUSettings.getPreferences()

    fun hasPermission(context: Context): Boolean =
        UserHandleCompat.myUserId() == 0 &&
                context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    fun restoreWirelessEnabled(): Boolean = prefs.getBoolean(RESTORE_WIRELESS, DEFAULT_RESTORE_WIRELESS)

    fun canRestoreWireless(context: Context): Boolean =
        canRestoreWireless(context, requested = restoreWirelessEnabled())

    // An explicit wireless boot-start selection authorizes restoration. The
    // implicit default does not override a user's explicit restore-off setting.
    // The caller must still be a configured boot path, after unlock and Wi-Fi.
    fun canRestoreWirelessAtBoot(context: Context): Boolean =
        canRestoreWireless(context, requested = BootMode.mayRestoreWireless(
            BootStartupJob.hasExplicitBootSelection(context), restoreWirelessEnabled()))

    private fun canRestoreWireless(context: Context, requested: Boolean): Boolean {
        if (!requested || !hasPermission(context)) return false
        val user = context.getSystemService(UserManager::class.java)
        return WirelessRestorePolicy.allowed(
            sdk = Build.VERSION.SDK_INT,
            requested = requested,
            primaryUser = UserHandleCompat.myUserId() == 0,
            unlocked = user.isUserUnlocked,
            paired = PairingStatus.isPaired(),
            hasSettingsPermission = hasPermission(context),
            developerOptionsEnabled = Settings.Global.getInt(context.contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1,
            developerOptionsPaused = DebugPauseService.isPausingDeveloperOptions(context),
            debuggingRestricted = user.hasUserRestriction(UserManager.DISALLOW_DEBUGGING_FEATURES),
        )
    }

    // Never watch or re-enable USB after the user manually turns it off.
    // Only apply at a successful user-initiated start; respect existing disable rules.
    fun enableUsbAfterManualStart(context: Context) {
        if (!prefs.getBoolean(USB_ON_MANUAL_START, false) ||
            prefs.getBoolean(DISABLE_USB_AT_BOOT, false) ||
            prefs.getBoolean(ServiceStartup.DISABLE_USB_AFTER_START, false) ||
            !hasPermission(context) || DebugPauseService.isPausingUsb(context) ||
            Settings.Global.getInt(context.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) != 1) return
        runCatching {
            if (Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 0 &&
                !Settings.Global.putInt(context.contentResolver, Settings.Global.ADB_ENABLED, 1)) {
                StartupJournal.record(Event.FAILED, "MANUAL / USB_DEBUGGING_PERMISSION")
            }
        }.onFailure { StartupJournal.record(Event.FAILED, "MANUAL / USB_DEBUGGING_PERMISSION") }
    }

    fun disableUsbAfterReboot(context: Context) {
        if (!prefs.getBoolean(DISABLE_USB_AT_BOOT, false) || !hasPermission(context)) return
        val boot = ServiceRecovery.bootNumber()
        if (prefs.getInt(LAST_USB_BOOT, -1) == boot) return
        runCatching {
            if (Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 0 ||
                Settings.Global.putInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0)) {
                prefs.edit().putInt(LAST_USB_BOOT, boot).apply()
            }
        }.onFailure { StartupJournal.record(Event.FAILED, "BOOT / USB_DEBUGGING_PERMISSION") }
    }

    // Register only while opted in and the manager process is alive. The first
    // observed connection is not a reconnect. Respect a manual off while online.
    private val handler = Handler(Looper.getMainLooper())
    private var callback: ConnectivityManager.NetworkCallback? = null
    private var observer: ContentObserver? = null
    private val wifi = mutableSetOf<Network>()
    private var lastEnabled = false
    private var pending = false

    private fun wifiEnabled(context: Context) =
        Settings.Global.getInt(context.contentResolver, WIFI_DEBUGGING, 0) == 1

    // Optional OEM services and permission changes must not escape an async
    // network callback as an uncaught exception in the manager process.
    private inline fun safeObservation(block: () -> Unit) {
        try {
            block()
        } catch (error: Exception) {
            pending = false
            lastEnabled = false
            runCatching { StartupJournal.record(Event.FAILED, "WIFI / ${error.javaClass.simpleName}") }
        } catch (error: LinkageError) {
            pending = false
            lastEnabled = false
            runCatching { StartupJournal.record(Event.FAILED, "WIFI / ${error.javaClass.simpleName}") }
        }
    }

    fun sync(context: Context) {
        val app = context.applicationContext
        // No lookup of network services for an unpaired or unauthorized app.
        if (!runCatching { canRestoreWireless(app) }.getOrDefault(false)) {
            callback?.let { runCatching {
                app.getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(it)
            } }
            observer?.let { runCatching { app.contentResolver.unregisterContentObserver(it) } }
            callback = null
            observer = null
            wifi.clear()
            pending = false
            lastEnabled = false
            return
        }
        if (callback != null) return
        val manager = app.getSystemService(ConnectivityManager::class.java)
        val watch = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) = safeObservation {
                if (observer === this && wifi.isNotEmpty()) lastEnabled = wifiEnabled(app)
            }
        }
        val networkWatch = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = safeObservation {
                if (callback !== this) return@safeObservation
                val wasOffline = wifi.isEmpty()
                wifi.add(network)
                if (!wasOffline) return@safeObservation
                // The first observation does not restore or change any settings.
                if (pending && ServiceRecovery.automaticAllowed() && canRestoreWireless(app) && !wifiEnabled(app)) {
                    val restored = runCatching {
                        Settings.Global.putInt(app.contentResolver, WIFI_DEBUGGING, 1)
                    }.getOrDefault(false)
                    if (!restored) StartupJournal.record(Event.FAILED, "WIFI / DEBUGGING_PERMISSION")
                }
                pending = false
                lastEnabled = wifiEnabled(app)
            }

            override fun onLost(network: Network) = safeObservation {
                if (callback !== this || !wifi.remove(network) || wifi.isNotEmpty()) return@safeObservation
                pending = lastEnabled && ServiceRecovery.automaticAllowed() && canRestoreWireless(app)
                lastEnabled = false
            }
        }
        try {
            observer = watch
            callback = networkWatch
            app.contentResolver.registerContentObserver(Settings.Global.getUriFor(WIFI_DEBUGGING), false, watch)
            manager.registerNetworkCallback(NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build(), networkWatch, handler)
        } catch (error: RuntimeException) {
            runCatching { app.contentResolver.unregisterContentObserver(watch) }
            runCatching { manager.unregisterNetworkCallback(networkWatch) }
            observer = null
            callback = null
            wifi.clear()
            pending = false
            lastEnabled = false
            runCatching { StartupJournal.record(Event.FAILED, "WIFI / ${error.javaClass.simpleName}") }
        } catch (error: LinkageError) {
            runCatching { app.contentResolver.unregisterContentObserver(watch) }
            runCatching { manager.unregisterNetworkCallback(networkWatch) }
            observer = null
            callback = null
            wifi.clear()
            pending = false
            lastEnabled = false
            runCatching { StartupJournal.record(Event.FAILED, "WIFI / ${error.javaClass.simpleName}") }
        }
    }
}
