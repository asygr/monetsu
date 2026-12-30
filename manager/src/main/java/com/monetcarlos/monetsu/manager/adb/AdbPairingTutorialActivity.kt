// Modified for MonetSU by MonetCarlos. See NOTICE.
package com.monetcarlos.monetsu.manager.adb

import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.lifecycleScope
import io.github.neoruaa.glasmio.ui.GlasmioTextField
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.net.ConnectException
import com.monetcarlos.monetsu.RuntimeLog
import com.monetcarlos.monetsu.manager.diagnostics.StartupJournal
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.manager.starter.StarterActivity
import com.monetcarlos.monetsu.manager.accessibility.MonetSUAccessibilityService

class AdbPairingTutorialActivity : SubpageActivity() {
    companion object {
        const val EXTRA_MANUAL = "manual_pairing"
        const val NUMERIC_KEYBOARD = "pair_numeric_keyboard"
        const val PREFER_MANUAL_PAIRING = "pair_prefer_manual"
        private const val SAVED_MANUAL = "pair_manual_visible"
        private const val SAVED_EDITED_PORT = "pair_edited_port"
        private const val SAVED_SCAN_REQUEST = "pair_scan_request"
        private const val DISCOVERY_TIMEOUT_MS = 10_000L
        private const val RESULT_WATCH_TIMEOUT_MS = 60_000L
    }

    private enum class PortStatus { SEARCHING, FOUND, MANUAL }

    private var ready by mutableStateOf(false)
    private var localNetworkGranted by mutableStateOf(false)
    private val permissionRequest = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        localNetworkGranted = LocalNetworkAccess.granted(this)
        if (localNetworkGranted && manualVisible) requestManualPortScan()
        else if (localNetworkGranted && ready && PairingStatus.phase.value == PairingStatus.Phase.READY) search()
    }
    private var foreground by mutableStateOf(false)
    private var startArmed by mutableStateOf(false)
    private var armedGeneration = -1L
    private var manualVisible by mutableStateOf(false)
    private var manualError by mutableStateOf<Int?>(null)
    private var manualPort by mutableStateOf(ManualPairingPort())
    private var portStatus by mutableStateOf(PortStatus.MANUAL)
    private var manualScanRequested = false
    private var manualScan: Job? = null
    private var independentMdns: AdbMdns? = null
    private var scanGeneration = 0L
    private var autoPortObservation: PairingPortObservation? = null
    private var livePortObservation: (() -> PairingPortObservation)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        manualVisible = savedInstanceState?.getBoolean(SAVED_MANUAL) ?: (
            intent.getBooleanExtra(EXTRA_MANUAL, false) ||
                MonetSUSettings.getPreferences().getBoolean(PREFER_MANUAL_PAIRING, false))
        savedInstanceState?.getString(SAVED_EDITED_PORT)?.let { manualPort = manualPort.edited(it) }
        manualScanRequested = savedInstanceState?.getBoolean(SAVED_SCAN_REQUEST) ?: manualVisible
        showSubpage {
            ShakeGuide(lifecycle, R.string.ms_pair_guide,
                if (manualVisible) R.string.ms_pair_manual_hint else R.string.ms_pair_step_submit)
            val stage by PairingStatus.phase.collectAsState()
            val generation by PairingStatus.generation.collectAsState()
            val accessibility by MonetSUAccessibilityService.connection.collectAsState()
            LaunchedEffect(stage) {
                if (stage == PairingStatus.Phase.CONNECTING) stopManualPortScan()
            }
            LaunchedEffect(stage, foreground, startArmed, generation) {
                if (foreground && startArmed && stage == PairingStatus.Phase.PAIRED && generation > armedGeneration) {
                    startArmed = false
                    if (MonetSUSettings.getPreferences().getBoolean(PairingStatus.START_AFTER_PAIR, false) &&
                        !MonetSU.pingBinder()) identity.run {
                        startActivity(Intent(this@AdbPairingTutorialActivity, StarterActivity::class.java)
                            .putExtra(StarterActivity.EXTRA_IS_ROOT, false))
                        finish()
                    }
                }
            }
            Page(stringResource(R.string.ms_pair_title),::returnToParent) {
                Block {
                    Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
                        if (!localNetworkGranted) {
                            Label(stringResource(R.string.ms_local_network_permission), 19, weight = FontWeight.SemiBold)
                            Description(stringResource(R.string.ms_local_network_needed))
                            Action(stringResource(R.string.ms_local_network_request), Modifier.fillMaxWidth(), true) {
                                if (MonetSUSettings.getPreferences().getBoolean(LocalNetworkAccess.REQUESTED, false) &&
                                    !shouldShowRequestPermissionRationale(LocalNetworkAccess.PERMISSION)) {
                                    runCatching { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", packageName, null))) }
                                } else {
                                    MonetSUSettings.getPreferences().edit().putBoolean(LocalNetworkAccess.REQUESTED, true).apply()
                                    permissionRequest.launch(LocalNetworkAccess.PERMISSION)
                                }
                            }
                        } else if (stage == PairingStatus.Phase.PAIRED) {
                            Label(stringResource(R.string.notification_adb_pairing_succeed_title), 19, weight = FontWeight.SemiBold)
                            Description(stringResource(R.string.notification_adb_pairing_succeed_text))
                            Action(stringResource(R.string.ms_return_home), Modifier.fillMaxWidth(), true) { returnToParent() }
                            Action(stringResource(R.string.ms_pair_again), Modifier.fillMaxWidth()) { search() }
                        } else if (!ready && !manualVisible) {
                            Label(stringResource(R.string.ms_allow_notifications),19,weight=FontWeight.SemiBold)
                            Description(stringResource(R.string.ms_notification_hint))
                            Action(stringResource(R.string.ms_notification_settings),Modifier.fillMaxWidth(),true) {
                                startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,packageName))
                            }
                        } else {
                            val title = when (stage) {
                                PairingStatus.Phase.SEARCHING -> R.string.ms_pair_waiting
                                PairingStatus.Phase.CODE_FOUND -> R.string.notification_adb_pairing_service_found_title
                                PairingStatus.Phase.CONNECTING -> R.string.notification_adb_pairing_working_title
                                PairingStatus.Phase.FAILED -> R.string.notification_adb_pairing_failed_title
                                else -> R.string.ms_pair_ready
                            }
                            Label(stringResource(title), 19, weight = FontWeight.SemiBold)
                            Action(stringResource(R.string.ms_open_developer),Modifier.fillMaxWidth(),true) {
                                MonetSUAccessibilityService.connection.value?.cancelPairingAssist()
                                openDeveloperSettings(assisted = false)
                            }
                            if (!manualVisible && accessibility != null && PairingAssistSettings.enabled() &&
                                stage in setOf(PairingStatus.Phase.SEARCHING, PairingStatus.Phase.CODE_FOUND)) {
                                Description(stringResource(R.string.ms_pair_assist_session_hint))
                                Action(stringResource(R.string.ms_pair_assist_open), Modifier.fillMaxWidth()) {
                                    val service = MonetSUAccessibilityService.connection.value
                                    if (service?.armPairingAssist() == true) {
                                        if (!openDeveloperSettings(assisted = true)) {
                                            service.cancelPairingAssist()
                                            Toast.makeText(this@AdbPairingTutorialActivity, R.string.ms_pair_assist_fallback, Toast.LENGTH_LONG).show()
                                        }
                                    } else {
                                        Toast.makeText(this@AdbPairingTutorialActivity, R.string.ms_pair_assist_fallback, Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                            if (stage != PairingStatus.Phase.CONNECTING && stage != PairingStatus.Phase.CODE_FOUND) {
                                Action(stringResource(R.string.ms_scan_again), Modifier.fillMaxWidth()) { search() }
                            }
                        }
                    }
                }
                if (localNetworkGranted && stage != PairingStatus.Phase.CONNECTING) {
                    Block {
                        PreferenceFlag(PairingStatus.START_AFTER_PAIR, false,
                            R.string.ms_start_after_pair, R.string.ms_start_after_pair_hint) {
                            if (!MonetSUSettings.getPreferences().getBoolean(PairingStatus.START_AFTER_PAIR, false)) {
                                startArmed = false
                            } else if (AdbPairingService.hasLocalPairingSession()) {
                                // Only arm the active, real notification pairing session.
                                // Manual discovery never changes the pairing generation.
                                armedGeneration = PairingStatus.generation.value
                                startArmed = true
                            }
                        }
                    }
                    Block {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (!manualVisible) {
                                Action(stringResource(R.string.ms_pair_manual_title), Modifier.fillMaxWidth()) {
                                    manualVisible = true
                                    manualPort = ManualPairingPort()
                                    manualError = null
                                    requestManualPortScan()
                                }
                            } else {
                                var code by remember { mutableStateOf("") }
                                Label(stringResource(R.string.ms_pair_manual_title), 19, weight = FontWeight.SemiBold)
                                Description(stringResource(R.string.ms_pair_manual_hint))
                                Action(stringResource(R.string.ms_open_developer), Modifier.fillMaxWidth()) { openDeveloperSettings(false) }
                                Label(stringResource(R.string.dialog_adb_pairing_paring_code), 15)
                                InputFrame {
                                    GlasmioTextField(value = code, onValueChange = { text ->
                                        code = text.filter { it in '0'..'9' }.take(6)
                                        manualError = null
                                    }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = if (MonetSUSettings.getPreferences().getBoolean(NUMERIC_KEYBOARD, true)) KeyboardType.Number else KeyboardType.Text))
                                }
                                Label(stringResource(R.string.dialog_adb_port), 15)
                                InputFrame {
                                    GlasmioTextField(value = manualPort.text, onValueChange = { text ->
                                        manualPort = manualPort.edited(text)
                                        manualError = null
                                    }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = if (MonetSUSettings.getPreferences().getBoolean(NUMERIC_KEYBOARD, true)) KeyboardType.Number else KeyboardType.Text))
                                }
                                Description(stringResource(when {
                                    manualPort.userEdited -> R.string.ms_pair_port_auto_manual
                                    portStatus == PortStatus.SEARCHING -> R.string.ms_pair_port_auto_searching
                                    portStatus == PortStatus.FOUND -> R.string.ms_pair_port_auto_found
                                    else -> R.string.ms_pair_port_auto_manual
                                }))
                                if (portStatus != PortStatus.SEARCHING) {
                                    Action(stringResource(R.string.ms_scan_again), Modifier.fillMaxWidth()) {
                                        requestManualPortScan()
                                    }
                                }
                                if (ready) Action(stringResource(R.string.ms_pair_use_notification), Modifier.fillMaxWidth()) {
                                    code = ""
                                    stopManualPortScan()
                                    manualScanRequested = false
                                    manualPort = ManualPairingPort()
                                    manualError = null
                                    manualVisible = false
                                    search()
                                }
                                manualError?.let { Description(stringResource(it)) }
                                val input = ManualPairingInput.parse(code, manualPort.text)
                                if (input != null) Action(stringResource(R.string.ms_pair), Modifier.fillMaxWidth(), true) {
                                    // Re-read the live field in case a loss callback arrived
                                    // before Compose rendered the new disabled state.
                                    val submitted = ManualPairingInput.parse(code, manualPort.text)
                                    if (submitted != null && manualPair(submitted)) code = ""
                                }
                            }
                        }
                    }
                }
                Block {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        Label(stringResource(R.string.ms_pair_guide), 19, weight = FontWeight.SemiBold)
                        val steps = listOf(
                            R.string.ms_pair_step_developer, R.string.ms_pair_step_wifi,
                            R.string.ms_pair_step_code,
                            if (manualVisible) R.string.ms_pair_manual_hint else R.string.ms_pair_step_submit,
                        )
                        steps.forEachIndexed { index, step ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Label((index + 1).toString(), 15, accent(), FontWeight.SemiBold)
                                Description(stringResource(step), color = ink(), modifier = Modifier.weight(1f))
                            }
                        }
                        val linkLabel = stringResource(R.string.ms_pair_reference)
                        Action(linkLabel, Modifier.fillMaxWidth()) { openWebLink(referenceUri(), linkLabel) }
                    }
                }
            }
        }
    }

    private fun openDeveloperSettings(assisted: Boolean): Boolean = runCatching {
        val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
            .putExtra(":settings:fragment_args_key", "toggle_adb_wireless")
        if (assisted) intent.setPackage(PairingAssistGate.SETTINGS_PACKAGE)
        startActivity(intent)
        // The explicit navigation may open a new Android pairing dialog. Allow
        // one fresh bounded scan on return; simply resuming the app does not retry.
        if (manualVisible && !assisted) manualScanRequested = true
        true
    }.getOrElse {
        if (!assisted) Toast.makeText(this, R.string.ms_enable_developer, Toast.LENGTH_SHORT).show()
        false
    }

    private fun referenceUri(): Uri {
        val locale = resources.configuration.locales[0]
        val section = when {
            locale.language != "zh" -> ""
            locale.script == "Hant" || locale.country in listOf("TW", "HK", "MO") -> "zh-hant/"
            else -> "zh-hans/"
        }
        return Uri.parse("https://shizuku.rikka.app/${section}guide/setup/")
    }
    private fun manualPair(input: ManualPairingInput): Boolean {
        if (!foreground || !LocalNetworkAccess.granted(this)) return false
        if (!manualPort.userEdited) {
            // Validate the immutable observation before submitting even if a
            // loss callback has not yet been rendered in Compose.
            val current = livePortObservation?.invoke()
            if (current == null || autoPortObservation?.stillCurrent(current) != true || current.port != input.port) {
                stopManualPortScan()
                return false
            }
        }
        if (!PairingAttempt.beginManual()) return false
        stopManualPortScan()
        manualScanRequested = false
        manualPort = ManualPairingPort()
        armedGeneration = PairingStatus.generation.value
        startArmed = MonetSUSettings.getPreferences().getBoolean(PairingStatus.START_AFTER_PAIR, false)
        lifecycleScope.launch {
            try {
                AdbPairingService.stopForManual(this@AdbPairingTutorialActivity)
                if (PairingAttempt.pair(input)) {
                    manualVisible = false
                    RuntimeLog.add("Manual wireless pairing succeeded")
                    StartupJournal.record(StartupJournal.Event.PAIR_OK)
                } else {
                    manualError = R.string.ms_pair_failed_hint
                    PairingStatus.update(PairingStatus.Phase.FAILED)
                    StartupJournal.record(StartupJournal.Event.PAIR_FAILED)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                PairingStatus.update(PairingStatus.Phase.FAILED)
                manualError = when (error) {
                    is ConnectException -> R.string.cannot_connect_port
                    is AdbInvalidPairingCodeException -> R.string.paring_code_is_wrong
                    is AdbKeyException -> R.string.adb_error_key_store
                    else -> R.string.ms_pair_failed_hint
                }
                StartupJournal.record(StartupJournal.Event.PAIR_FAILED, error.javaClass.simpleName)
            } finally {
                PairingAttempt.endManual()
            }
        }
        return true
    }

    private fun requestManualPortScan() {
        stopManualPortScan()
        manualScanRequested = true
        maybeStartManualPortScan()
    }

    private fun stopIndependentMdns() {
        val previous = independentMdns
        independentMdns = null
        AdbPairingService.releaseManualDiscovery(this)
        previous?.discoveryFailed = null
        runCatching { previous?.stop() }
    }

    private fun stopManualPortScan() {
        ++scanGeneration
        manualScan?.cancel()
        manualScan = null
        stopIndependentMdns()
        autoPortObservation = null
        livePortObservation = null
        manualPort = manualPort.discovered(null)
        portStatus = PortStatus.MANUAL
    }

    private fun maybeStartManualPortScan() {
        if (!manualScanRequested || !foreground || !manualVisible ||
            !LocalNetworkAccess.granted(this) || PairingAttempt.manualActive ||
            PairingStatus.phase.value == PairingStatus.Phase.CONNECTING) return
        manualScanRequested = false
        val session = ++scanGeneration
        portStatus = PortStatus.SEARCHING
        val local = MutableStateFlow(PairingPortObservation(failed = true))

        // Notification pairing owns its existing discovery when active. If a
        // notification search starts later, abandon the page listener synchronously.
        if (AdbPairingService.claimManualDiscovery(this) {
                stopIndependentMdns()
                local.value = local.value.changed(failed = true)
            }) {
            local.value = local.value.changed()
            lateinit var discovery: AdbMdns
            try {
                discovery = AdbMdns(this, AdbMdns.TLS_PAIRING) { port ->
                    mainExecutor.execute {
                        if (session == scanGeneration && independentMdns === discovery &&
                            foreground && manualVisible && LocalNetworkAccess.granted(this)) {
                            local.value = local.value.changed(port.takeIf { it in 1..65535 })
                        }
                    }
                }
                independentMdns = discovery
                discovery.discoveryFailed = { mainExecutor.execute {
                    if (session == scanGeneration && independentMdns === discovery) {
                        local.value = local.value.changed(failed = true)
                    }
                } }
                discovery.start()
            } catch (_: RuntimeException) {
                stopIndependentMdns()
                local.value = local.value.changed(failed = true)
            }
        }

        val observations = combine(AdbPairingService.notificationDiscovery, local) { notification, page ->
            if (notification.searching) PairingPortObservation(notification.port,
                revision = notification.revision, notification = true) else page
        }
        fun liveObservation(): PairingPortObservation {
            val notification = AdbPairingService.notificationDiscovery.value
            return if (notification.searching) PairingPortObservation(notification.port,
                revision = notification.revision, notification = true) else local.value
        }
        livePortObservation = ::liveObservation
        manualScan = lifecycleScope.launch {
            try {
                val result = withTimeoutOrNull(DISCOVERY_TIMEOUT_MS) {
                    observations.first { it.port != null || it.failed }
                } ?: return@launch
                val found = result.port ?: return@launch
                if (session != scanGeneration || !foreground || !manualVisible ||
                    !result.stillCurrent(liveObservation())) return@launch
                autoPortObservation = result
                manualPort = manualPort.discovered(found)
                portStatus = PortStatus.FOUND
                // Retain a found result only while its advertisement stays live.
                // A changed/lost service requires a fresh, user-initiated scan.
                withTimeoutOrNull(RESULT_WATCH_TIMEOUT_MS) {
                    observations.first { !result.stillCurrent(it) }
                }
            } finally {
                if (session == scanGeneration) {
                    stopIndependentMdns()
                    autoPortObservation = null
                    livePortObservation = null
                    manualPort = manualPort.discovered(null)
                    portStatus = PortStatus.MANUAL
                }
            }
        }
    }

    private fun search() {
        if (manualVisible) {
            requestManualPortScan()
            return
        }
        if (!LocalNetworkAccess.granted(this) || PairingAttempt.manualActive) return
        stopManualPortScan()
        manualScanRequested = false
        armedGeneration = PairingStatus.generation.value
        val started = runCatching { startForegroundService(AdbPairingService.startIntent(this)) != null }.getOrDefault(false)
        startArmed = started && MonetSUSettings.getPreferences().getBoolean(PairingStatus.START_AFTER_PAIR, false)
        if (!started) Toast.makeText(this, R.string.ms_pair_start_failed, Toast.LENGTH_LONG).show()
    }
    override fun onResume() {
        super.onResume()
        foreground = true
        // Leaving System Settings and returning to the tutorial ends the one-shot assist.
        MonetSUAccessibilityService.connection.value?.cancelPairingAssist()
        localNetworkGranted = LocalNetworkAccess.granted(this)
        val nm = getSystemService(NotificationManager::class.java)
        val channel = nm.getNotificationChannel(AdbPairingService.notificationChannel)
        ready = nm.areNotificationsEnabled() && channel?.importance != NotificationManager.IMPORTANCE_NONE
        if (manualVisible) maybeStartManualPortScan()
        else if (ready && localNetworkGranted && PairingStatus.phase.value == PairingStatus.Phase.READY) search()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(SAVED_MANUAL, manualVisible)
        outState.putBoolean(SAVED_SCAN_REQUEST, manualScanRequested)
        // Keep explicit port edits (including an empty field) across recreation.
        // Do not save the pairing code or a transient discovered endpoint.
        if (manualPort.userEdited) outState.putString(SAVED_EDITED_PORT, manualPort.text)
    }

    override fun onPause() {
        foreground = false
        stopManualPortScan()
        super.onPause()
    }

    override fun onDestroy() {
        stopManualPortScan()
        if (isFinishing) MonetSUAccessibilityService.connection.value?.cancelPairingAssist()
        super.onDestroy()
    }
}
