package com.monetcarlos.monetsu.manager

import android.content.Context
import android.os.SystemProperties
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.MonetSUSystemProperties
import com.monetcarlos.monetsu.manager.accessibility.MonetSUAccessibilityService
import com.monetcarlos.monetsu.manager.adb.AdbMdns
import com.monetcarlos.monetsu.manager.adb.LocalNetworkAccess
import com.monetcarlos.monetsu.manager.starter.DebuggingPreferences
import com.monetcarlos.monetsu.manager.starter.StartMode
import io.github.neoruaa.glasmio.ui.GlasmioListRowText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

private data class DebugSnapshot(
    val usb: Boolean?,
    val wifi: Boolean?,
    val mode: StartMode?,
    val serviceAlive: Boolean,
    val daemonStopped: Boolean,
    val wirelessPort: Int?,
    val tcpPort: Int?,
    val savedPort: Int?,
)

// Android can redact ADB_ENABLED to 0. Only accept "off" when the persistent
// USB function list corroborates it. Cable presence is not the debug switch.
private fun usbDebugging(reported: Boolean?, functions: String?): Boolean? {
    if (reported == true) return true
    if (functions.isNullOrBlank()) return null
    val configured = functions.split(',').map { it.trim() }
    if ("adb" in configured) return true
    return if (reported == false && configured.any { it.isNotEmpty() }) false else null
}

private fun readDebugStatus(context: Context): DebugSnapshot {
    fun flag(key: String) = when (runCatching { Settings.Global.getInt(context.contentResolver, key) }.getOrNull()) {
        1 -> true
        0 -> false
        else -> null
    }
    val alive = MonetSU.pingBinder()
    fun property(key: String): String? {
        val local = runCatching { SystemProperties.get(key, "") }.getOrNull()
        if (!local.isNullOrBlank() || !alive) return local
        return runCatching { MonetSUSystemProperties.get(key, "") }.getOrNull()
    }
    fun port(key: String) = property(key)?.toIntOrNull()?.takeIf { it in 1..65535 }
    val usb = flag(Settings.Global.ADB_ENABLED)
    return DebugSnapshot(
        usb = usbDebugging(usb, if (usb == true) null else property("persist.sys.usb.config")),
        wifi = flag(DebuggingPreferences.WIFI_DEBUGGING),
        mode = if (alive) StartMode.connected() else null,
        serviceAlive = alive,
        daemonStopped = property("init.svc.adbd") == "stopped",
        wirelessPort = port("service.adb.tls.port"),
        tcpPort = port("service.adb.tcp.port"),
        savedPort = MonetSUSettings.getWirelessPort(),
    )
}

@Composable
internal fun DebugStatus(lifecycle: Lifecycle) {
    val context = LocalContext.current.applicationContext
    val accessibility by MonetSUAccessibilityService.connection.collectAsState()
    val status by produceState<DebugSnapshot?>(null, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive) {
                value = withContext(Dispatchers.IO) { readDebugStatus(context) }
                delay(2500)
            }
        }
    }
    val snapshot = status
    val findWireless = snapshot?.wifi == true && snapshot.wirelessPort == null && LocalNetworkAccess.granted(context)
    // Some devices omit the TLS property. Only observe this device's published
    // connection port. Do not pair, open a session, or change debugging settings.
    var announcedPort by remember(findWireless) { mutableStateOf<Int?>(null) }
    LaunchedEffect(findWireless, lifecycle) {
        if (!findWireless) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            val discovery = runCatching {
                AdbMdns(context, AdbMdns.TLS_CONNECT) { port ->
                    if (isActive) announcedPort = port.takeIf { it in 1..65535 }
                }
            }.getOrNull() ?: return@repeatOnLifecycle
            try {
                // Local discovery may be rejected by the OS despite permission.
                if (runCatching { discovery.start() }.isSuccess) awaitCancellation()
            } finally {
                runCatching { discovery.stop() }
                announcedPort = null
            }
        }
    }

    val unknown = stringResource(R.string.ms_debug_unknown)
    val pending = if (snapshot == null) "…" else unknown
    val off = stringResource(R.string.ms_debug_off)
    val on = stringResource(R.string.ms_debug_on)
    val disconnected = stringResource(R.string.ms_debug_disconnected)
    fun switchState(flag: Boolean?) = when (flag) { true -> on; false -> off; null -> pending }
    val launch = when {
        snapshot == null -> pending
        snapshot.mode == StartMode.WIRELESS -> "ADB"
        snapshot.mode == StartMode.ROOT -> "Root"
        snapshot.serviceAlive -> unknown
        accessibility != null -> stringResource(R.string.ms_accessibility_mode)
        else -> stringResource(R.string.ms_stopped)
    }
    val adb = when {
        snapshot == null -> pending
        snapshot.mode == StartMode.WIRELESS -> stringResource(R.string.ms_debug_connected)
        !snapshot.serviceAlive || snapshot.mode == StartMode.ROOT -> disconnected
        else -> unknown
    }
    // A running adbd, a configured USB function and an open port do not
    // establish that an external host has an authenticated ADB connection.
    val external = if (snapshot?.daemonStopped == true) disconnected else pending
    Block {
        StatusRow(R.string.ms_wireless_debugging, switchState(snapshot?.wifi))
        Rule()
        StatusRow(R.string.ms_debug_usb, switchState(snapshot?.usb))
        Rule()
        StatusRow(R.string.ms_debug_service, adb)
        Rule()
        StatusRow(R.string.ms_debug_external, external)
        Rule()
        StatusRow(R.string.ms_start_methods, launch)
    }
    Block {
        val tlsPort = snapshot?.wirelessPort ?: announcedPort
        StatusRow(R.string.ms_debug_tls_port, if (snapshot?.wifi == false) off else tlsPort?.toString() ?: pending)
        Rule()
        StatusRow(R.string.ms_debug_tcp_port, snapshot?.tcpPort?.toString() ?: pending)
        snapshot?.savedPort?.let {
            Rule()
            StatusRow(R.string.ms_debug_saved_port, it.toString())
        }
    }
}

@Composable
private fun StatusRow(label: Int, value: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = ListRowInset, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        GlasmioListRowText(stringResource(label), Modifier.weight(1.5f), maxLines = Int.MAX_VALUE)
        GlasmioListRowText(value, Modifier.weight(1f), secondary = true, textAlign = TextAlign.End, maxLines = Int.MAX_VALUE)
    }
}
