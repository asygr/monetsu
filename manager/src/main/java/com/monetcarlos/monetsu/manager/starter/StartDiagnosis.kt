package com.monetcarlos.monetsu.manager.starter

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.manager.Action
import com.monetcarlos.monetsu.manager.BuildConfig
import com.monetcarlos.monetsu.manager.Description
import com.monetcarlos.monetsu.manager.Label
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.adb.LocalNetworkAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Keep only stable reason codes. The optional second reason identifies the
// wireless leg of a failed fallback. No exception, command or log is retained.
internal data class StartProblem(
    val reason: StartFailure?,
    val fallback: StartFailure? = null,
) {
    val message get() = reason?.message ?: R.string.ms_lsposed_unavailable
    val code get() = listOfNotNull(reason?.name ?: "LSPOSED_UNAVAILABLE", fallback?.name).joinToString(" → ")

    companion object {
        fun from(error: StartException) = StartProblem(error.reason,
            if (error.reason == StartFailure.ROOT_ADB_FALLBACK_FAILED)
                (error.cause as? StartException)?.reason else null)
    }

    fun wireless(@StringRes method: Int) = when (reason) {
        StartFailure.ROOT_ADB_FALLBACK_FAILED, StartFailure.PAIR_REQUIRED,
        StartFailure.DEBUGGING_OFF, StartFailure.LOCAL_NETWORK_DENIED,
        StartFailure.DISCOVERY_TIMEOUT, StartFailure.DISCOVERY_FAILED -> true
        StartFailure.ROOT_DENIED, StartFailure.ROOT_DROP_FAILED, StartFailure.ROOT_BINDER_BLOCKED,
        StartFailure.OFFLINE_UNAVAILABLE, StartFailure.TCP_UNAVAILABLE, null -> false
        else -> method == R.string.ms_wireless_start
    }

    @StringRes fun advice(now: StartChecks): Int = when (fallback ?: reason) {
        StartFailure.ROOT_DENIED, StartFailure.ROOT_BINDER_BLOCKED, StartFailure.ROOT_DROP_FAILED ->
            R.string.ms_check_root
        StartFailure.PAIR_REQUIRED -> R.string.ms_check_pair
        StartFailure.LOCAL_NETWORK_DENIED -> R.string.ms_local_network_needed
        StartFailure.DEBUGGING_OFF -> R.string.ms_pair_step_wifi
        StartFailure.DISCOVERY_TIMEOUT, StartFailure.DISCOVERY_FAILED,
        StartFailure.ROOT_ADB_FALLBACK_FAILED, StartFailure.CONNECTION -> when {
            now.wifi == false || now.debugging == false -> R.string.ms_pair_step_wifi
            now.localAccess == false -> R.string.ms_local_network_needed
            now.wireless -> R.string.ms_wireless_port_hint
            else -> R.string.ms_check_report
        }
        StartFailure.OFFLINE_UNAVAILABLE -> R.string.ms_offline_hint
        StartFailure.TCP_UNAVAILABLE -> R.string.ms_tcp_discover_hint
        StartFailure.SERVICE_TIMEOUT -> R.string.ms_check_timeout
        StartFailure.KEY_STORE, StartFailure.STARTER_FAILED, StartFailure.UNKNOWN -> R.string.ms_check_report
        null -> R.string.ms_check_root
    }
}

internal data class StartChecks(
    val wireless: Boolean,
    val connected: Boolean? = null,
    val wifi: Boolean? = null,
    val debugging: Boolean? = null,
    val localRequired: Boolean = false,
    val localAccess: Boolean? = null,
)

private fun inspect(context: Context, wireless: Boolean): StartChecks {
    val connected = runCatching { MonetSU.pingBinder() }.getOrNull()
    if (!wireless) return StartChecks(false, connected)
    val required = LocalNetworkAccess.required(context)
    val wifi = runCatching {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        @Suppress("DEPRECATION")
        val nets = manager.allNetworks.map { manager.getNetworkCapabilities(it) }
        when {
            nets.any { it?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true } -> true
            nets.any { it == null } -> null
            else -> false
        }
    }.getOrNull()
    val debugging = when (runCatching {
        Settings.Global.getInt(context.contentResolver, DebuggingPreferences.WIFI_DEBUGGING)
    }.getOrNull()) {
        1 -> true
        0 -> false
        else -> null
    }
    return StartChecks(true, connected, wifi, debugging, required,
        if (required) runCatching { LocalNetworkAccess.granted(context) }.getOrNull() else null)
}

@Composable
internal fun StartDiagnosis(problem: StartProblem, @StringRes method: Int, lifecycle: Lifecycle) {
    var expanded by rememberSaveable(problem.code) { mutableStateOf(false) }
    Action(stringResource(if (expanded) R.string.ms_hide_diagnosis else R.string.ms_diagnose_start),
        Modifier.fillMaxWidth()) { expanded = !expanded }
    if (!expanded) return

    val context = LocalContext.current
    val resources = LocalResources.current
    var generation by remember { mutableIntStateOf(0) }
    val checks by produceState<StartChecks?>(null, problem, method, lifecycle, generation) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            value = null
            value = withContext(Dispatchers.IO) { inspect(context.applicationContext, problem.wireless(method)) }
        }
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label(problem.code, 14, weight = FontWeight.Medium)
        problem.fallback?.let { Description(stringResource(it.message)) }
        val current = checks ?: return@Column
        val tip = stringResource(problem.advice(current))
        Description(tip)
        val statusHeading = stringResource(R.string.ms_check_current)
        val methodName = stringResource(method)
        Label(statusHeading, 15, weight = FontWeight.Medium)
        if (current.connected == true) Description(stringResource(R.string.ms_check_connected))
        fun status(title: Int, flag: Boolean?, yes: Int = R.string.ms_debug_connected,
                   no: Int = R.string.ms_debug_disconnected): String {
            val label = when (flag) { true -> yes; false -> no; null -> R.string.ms_debug_unknown }
            return resources.getString(title) + " · " + resources.getString(label)
        }
        val lines = buildList {
            add(status(R.string.ms_log_service, current.connected))
            if (current.wireless) {
                add(status(R.string.ms_wifi_share_wifi, current.wifi))
                add(status(R.string.ms_wireless_debugging, current.debugging,
                    R.string.ms_debug_on, R.string.ms_debug_off))
                if (current.localRequired) add(status(R.string.ms_local_network_permission,
                    current.localAccess, R.string.ms_filter_granted, R.string.ms_filter_not_granted))
            }
        }
        lines.forEach { Description(it) }
        Action(stringResource(R.string.ms_refresh), Modifier.fillMaxWidth()) { generation++ }
        val copyLabel = stringResource(R.string.ms_copy_diagnosis)
        Action(copyLabel, Modifier.fillMaxWidth()) {
            // Allowlist the report. Exclude raw startup output, device identifiers,
            // pairing data, addresses, port numbers, paths and installed packages.
            val summary = listOf("MonetSU " + BuildConfig.VERSION_NAME + " · API " + Build.VERSION.SDK_INT,
                methodName, problem.code, tip, statusHeading)
                .plus(lines).joinToString("\n")
            runCatching {
                val clipboard = requireNotNull(context.getSystemService(ClipboardManager::class.java))
                clipboard.setPrimaryClip(ClipData.newPlainText(copyLabel, summary))
            }.onFailure {
                Toast.makeText(context, R.string.ms_log_action_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
