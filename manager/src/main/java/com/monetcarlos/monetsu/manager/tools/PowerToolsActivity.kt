package com.monetcarlos.monetsu.manager.tools

import android.app.KeyguardManager
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.os.UserManager
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.utils.UserHandleCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.shizuku.server.IShizukuService

/** Local, user-confirmed device power controls. Never starts or elevates a service. */
class PowerToolsActivity : SubpageActivity() {
    private data class Availability(val binder: IBinder, val uid: Int, val granted: Set<String>)
    private data class Request(val action: PowerAction, val service: Availability)

    private var availability by mutableStateOf<Availability?>(null)
    private var pending by mutableStateOf<Request?>(null)
    private var checking by mutableStateOf(false)
    private var busy by mutableStateOf(false)
    @get:StringRes private var message by mutableStateOf(0)
    private var output by mutableStateOf("")
    private var refreshJob: Job? = null
    @Volatile private var resumed = false

    private val connected = MonetSU.OnBinderReceivedListener {
        pending = null
        refresh()
    }
    private val disconnected = MonetSU.OnBinderDeadListener {
        pending = null
        availability = null
        refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSubpage {
            Page(stringResource(R.string.ms_power_tools), ::returnToParent) {
                OptionNote(stringResource(R.string.ms_power_tools_intro))
                if (checking) OptionNote(stringResource(R.string.ms_update_checking))
                else if (availability == null) OptionNote(stringResource(R.string.ms_power_service_required))
                if (busy) OptionNote(stringResource(R.string.ms_tools_running))
                if (message != 0) OptionNote(stringResource(message))
                if (output.isNotBlank()) Label(output, 13, muted())

                Block {
                    PowerAction.entries.forEachIndexed { index, action ->
                        if (index > 0) Rule()
                        val state = availability
                        val permissionGranted = state != null && action.permissions.all { it in state.granted }
                        val ready = permissionGranted && state != null && !checking && !busy
                        val unavailable = when {
                            checking -> stringResource(R.string.ms_update_checking)
                            busy -> stringResource(R.string.ms_tools_running)
                            state == null -> stringResource(R.string.ms_power_service_required)
                            !permissionGranted -> stringResource(R.string.ms_power_denied)
                            else -> null
                        }
                        Line(
                            title = stringResource(title(action)),
                            detail = stringResource(hint(action)),
                            value = unavailable,
                            click = if (ready && state != null) {{
                                if (!busy && availability === state && state.binder.isBinderAlive &&
                                    MonetSU.getBinder() == state.binder) {
                                    pending = Request(action, state)
                                } else {
                                    message = R.string.ms_power_service_changed
                                    refresh()
                                }
                            }} else null,
                        )
                    }
                }
            }

            pending?.let { request ->
                AnimatedGlassDialog(onDismissRequest = { pending = null }) { entrance, closeDialog ->
                    GlassDialogPanel(Modifier.dialogEntrance(entrance)) {
                        FixedDialogLayout(
                            padding = 20.dp,
                            header = {
                                Label(stringResource(title(request.action)), 21, weight = FontWeight.Bold)
                            },
                            footer = {
                                Action(stringResource(title(request.action)), Modifier.fillMaxWidth(), danger = true) {
                                    // Device identity protection, if enabled, stays in force.
                                    identity.run {
                                        if (pending === request && !busy) {
                                            pending = null
                                            if (foreground() && unlockedPrimary()) execute(request)
                                            else message = R.string.ms_power_confirm_again
                                        }
                                    }
                                }
                                DismissAction(click = closeDialog)
                            },
                        ) {
                            Description(stringResource(confirmation(request.action)))
                        }
                    }
                }
            }
        }
        MonetSU.addBinderReceivedListener(connected)
        MonetSU.addBinderDeadListener(disconnected)
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        refresh()
    }

    override fun onPause() {
        resumed = false
        super.onPause()
    }

    override fun onDestroy() {
        resumed = false
        refreshJob?.cancel()
        MonetSU.removeBinderReceivedListener(connected)
        MonetSU.removeBinderDeadListener(disconnected)
        super.onDestroy()
    }

    private fun unlockedPrimary(): Boolean = runCatching {
        val keyguard = getSystemService(KeyguardManager::class.java)
        UserHandleCompat.myUserId() == 0 &&
            getSystemService(UserManager::class.java).isUserUnlocked &&
            !keyguard.isDeviceLocked && !keyguard.isKeyguardLocked
    }.getOrDefault(false)

    private fun foreground() = resumed && !isFinishing && !isDestroyed &&
        lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

    private fun sameBinder(binder: IBinder) = binder.isBinderAlive && MonetSU.getBinder() == binder

    private fun refresh() {
        refreshJob?.cancel()
        checking = true
        refreshJob = lifecycleScope.launch {
            try {
                availability = withContext(Dispatchers.IO) {
                    runCatching {
                        if (!unlockedPrimary()) return@runCatching null
                        val binder = MonetSU.getBinder()?.takeIf { it.isBinderAlive } ?: return@runCatching null
                        val service = IShizukuService.Stub.asInterface(binder)
                        val uid = service.uid
                        if (uid != SHELL_UID && uid != 0) return@runCatching null
                        val granted = PowerAction.entries.flatMap { it.permissions }.toSet().filterTo(mutableSetOf()) {
                            service.checkPermission(it) == PackageManager.PERMISSION_GRANTED
                        }
                        if (sameBinder(binder)) Availability(binder, uid, granted) else null
                    }.getOrNull()
                }
            } finally {
                checking = false
            }
        }
    }

    private fun execute(request: Request) {
        if (busy) return
        if (!foreground() || !unlockedPrimary()) {
            message = R.string.ms_power_confirm_again
            return
        }
        busy = true
        output = ""
        message = 0
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    val selected = request.service
                    if (!foreground() || !unlockedPrimary()) throw PowerError(R.string.ms_power_confirm_again)
                    if (!sameBinder(selected.binder)) throw PowerError(R.string.ms_power_service_changed)
                    val service = IShizukuService.Stub.asInterface(selected.binder)
                    val uid = service.uid
                    if (uid != selected.uid) throw PowerError(R.string.ms_power_service_changed)
                    val granted = request.action.permissions.filterTo(mutableSetOf()) {
                        service.checkPermission(it) == PackageManager.PERMISSION_GRANTED
                    }
                    if (!foreground() || !unlockedPrimary()) throw PowerError(R.string.ms_power_confirm_again)
                    if (!sameBinder(selected.binder)) throw PowerError(R.string.ms_power_service_changed)
                    if (!PowerActionPolicy.permitted(request.action, uid, sameBinder(selected.binder),
                            UserHandleCompat.myUserId() == 0, unlockedPrimary(), foreground(),
                            confirmed = true, grantedPermissions = granted)) {
                        throw PowerError(R.string.ms_power_denied)
                    }
                    // The command is selected from a fixed enum. Privilege is the
                    // live service UID, not a requested mode, and may not change
                    // after confirmation. No enrollment, Root escalation or retry.
                    runShell(service, request.action.command, allowRoot = uid == 0, requiredUid = uid)
                }
                val outcome = PowerActionPolicy.outcome(result.completed, result.exitCode, result.truncated, result.output)
                message = when (outcome) {
                    PowerActionPolicy.Outcome.REQUEST_SENT -> R.string.ms_power_request_sent
                    PowerActionPolicy.Outcome.FAILED -> R.string.ms_power_denied
                    PowerActionPolicy.Outcome.UNKNOWN -> R.string.ms_power_unconfirmed
                }
                if (outcome != PowerActionPolicy.Outcome.REQUEST_SENT) output = result.output.take(2500)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: PowerError) {
                message = failure.text
            } catch (_: SecurityException) {
                message = R.string.ms_power_denied
            } catch (_: Exception) {
                // A service disconnect can be a successful power transition in
                // progress. Tell the user to check; never send the request again.
                message = R.string.ms_power_unconfirmed
            } finally {
                busy = false
                refresh()
            }
        }
    }

    @StringRes private fun title(action: PowerAction): Int = when (action) {
        PowerAction.REBOOT -> R.string.ms_power_reboot
        PowerAction.RECOVERY -> R.string.ms_reboot_recovery
        PowerAction.BOOTLOADER -> R.string.ms_power_bootloader
        PowerAction.SHUTDOWN -> R.string.ms_power_shutdown
        PowerAction.SLEEP -> R.string.ms_power_sleep
    }

    @StringRes private fun hint(action: PowerAction): Int = when (action) {
        PowerAction.REBOOT -> R.string.ms_power_reboot_hint
        PowerAction.RECOVERY -> R.string.ms_power_recovery_hint
        PowerAction.BOOTLOADER -> R.string.ms_power_bootloader_hint
        PowerAction.SHUTDOWN -> R.string.ms_power_shutdown_hint
        PowerAction.SLEEP -> R.string.ms_power_sleep_hint
    }

    @StringRes private fun confirmation(action: PowerAction): Int = when (action) {
        PowerAction.REBOOT -> R.string.ms_power_reboot_confirm
        PowerAction.RECOVERY -> R.string.ms_reboot_recovery_confirm
        PowerAction.BOOTLOADER -> R.string.ms_power_bootloader_confirm
        PowerAction.SHUTDOWN -> R.string.ms_power_shutdown_confirm
        PowerAction.SLEEP -> R.string.ms_power_sleep_confirm
    }

    private class PowerError(@param:StringRes val text: Int) : Exception()
}
