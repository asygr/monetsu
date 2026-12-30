package com.monetcarlos.monetsu.manager.starter

import android.Manifest.permission.WRITE_SECURE_SETTINGS
import android.content.pm.PackageManager
import android.net.Network
import android.os.IBinder
import android.os.Parcel
import android.os.UserManager
import android.os.SystemClock
import com.monetcarlos.monetsu.manager.tools.DebugPauseService
import android.provider.Settings
import androidx.annotation.StringRes
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.MonetSUApiConstants
import com.monetcarlos.monetsu.server.ServerConstants
import com.monetcarlos.monetsu.manager.MonetSUSettings
import com.monetcarlos.monetsu.manager.MonetSUSettings.LaunchMethod
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.adb.AdbClient
import com.monetcarlos.monetsu.manager.adb.AdbKey
import com.monetcarlos.monetsu.manager.adb.AdbKeyException
import com.monetcarlos.monetsu.manager.adb.AdbMdns
import com.monetcarlos.monetsu.manager.adb.PairingStatus
import com.monetcarlos.monetsu.manager.adb.LocalNetworkAccess
import com.monetcarlos.monetsu.manager.adb.PreferenceAdbKeyStore
import com.monetcarlos.monetsu.manager.application
import com.monetcarlos.monetsu.manager.diagnostics.StartupJournal
import com.monetcarlos.monetsu.manager.diagnostics.StartupJournal.Event
import com.monetcarlos.monetsu.manager.utils.UserHandleCompat
import com.monetcarlos.monetsu.manager.utils.EnvironmentUtils
import com.topjohnwu.superuser.Shell
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLException

internal data class StartupIdentity(val rootDropped: Boolean, val pid: Int?, val sessionId: String?)

internal enum class StartMode(val preference: Int, val uid: Int) {
    ROOT(LaunchMethod.ROOT, 0),
    WIRELESS(LaunchMethod.ADB, 2000);

    companion object {
        fun last(): StartMode? = entries.firstOrNull { it.preference == MonetSUSettings.getLastLaunchMode() }

        fun connected(): StartMode? {
            val uid = runCatching { if (MonetSU.pingBinder()) MonetSU.getUid() else -1 }.getOrDefault(-1)
            return if (uid == 2000 && readStartupIdentity()?.rootDropped == true) ROOT
            else entries.firstOrNull { it.uid == uid }
        }

        fun readStartupIdentity(binder: IBinder? = MonetSU.getBinder()): StartupIdentity? {
            binder ?: return null
            val request = Parcel.obtain()
            val reply = Parcel.obtain()
            return try {
                request.writeInterfaceToken(MonetSUApiConstants.BINDER_DESCRIPTOR)
                if (!binder.transact(ServerConstants.BINDER_TRANSACTION_ROOT_DROPPED, request, reply, 0)) return null
                reply.readException()
                val rootDropped = reply.readBoolean()
                // Older services return only the launch identity flag.
                val pid = if (reply.dataAvail() >= Int.SIZE_BYTES) reply.readInt().takeIf { it > 0 } else null
                val session = if (reply.dataAvail() > 0) reply.readString() else null
                StartupIdentity(rootDropped, pid, session)
            } catch (_: Exception) {
                null
            } finally {
                reply.recycle()
                request.recycle()
            }
        }
    }
}

internal enum class StartSource { MANUAL, BOOT, RECOVERY, FOREGROUND_RECONNECT }

internal enum class StartFailure(val retryable: Boolean, @param:StringRes val message: Int) {
    ROOT_DENIED(false, R.string.start_with_root_failed),
    ROOT_ADB_FALLBACK_FAILED(false, R.string.ms_root_adb_fallback_failed),
    ROOT_DROP_FAILED(false, R.string.ms_root_drop_failed),
    ROOT_BINDER_BLOCKED(false, R.string.ms_root_binder_blocked),
    PAIR_REQUIRED(false, R.string.ms_pair_required),
    DEBUGGING_OFF(false, R.string.ms_diag_debugging_off),
    LOCAL_NETWORK_DENIED(false, R.string.ms_local_network_needed),
    DISCOVERY_TIMEOUT(true, R.string.ms_diag_discovery_timeout),
    DISCOVERY_FAILED(true, R.string.ms_diag_discovery_failed),
    CONNECTION(true, R.string.cannot_connect_port),
    KEY_STORE(true, R.string.adb_error_key_store),
    STARTER_FAILED(true, R.string.ms_diag_starter_failed),
    SERVICE_TIMEOUT(true, R.string.ms_diag_service_timeout),
    OFFLINE_UNAVAILABLE(false, R.string.ms_offline_unavailable),
    TCP_UNAVAILABLE(false, R.string.ms_tcp_unverified),
    UNKNOWN(true, R.string.ms_start_failed)
}

internal class StartException(val reason: StartFailure, cause: Exception? = null) : Exception(reason.name, cause)

/** Every app-initiated command goes through one lock. Automatic starts never replace a live service. */
internal object ServiceStartup {
    const val DISABLE_USB_AFTER_START = "disable_usb_debugging_after_start"
    private const val WIFI_DEBUGGING = "adb_wifi_enabled"
    private const val CONNECT_ATTEMPTS = 3
    private const val SERVICE_READY_TIMEOUT_MS = 18_000L
    private val launchLock = Mutex()
    private val exitLine = Regex("monetsu_starter exit with (-?\\d+)")
    private data class AdbRoute(val port: Int, val legacy: Boolean, val launchMode: StartMode = StartMode.WIRELESS)

    suspend fun <T> withTcpChange(block: suspend () -> T): T = launchLock.withLock { block() }

    suspend fun pairedWirelessPort(): Int =
        findWirelessPort(StartSource.MANUAL, null, allowed = { true }, onWirelessEnabled = {})

    suspend fun start(
        mode: StartMode,
        source: StartSource,
        network: Network? = null,
        allowed: () -> Boolean = { true },
        offline: Boolean = false,
        prepareOnly: Boolean = false,
        replaceRunning: Boolean = false,
        temporaryWireless: Boolean = false,
        requireTcp: Boolean = false,
        allowRootAdbFallback: Boolean = source == StartSource.BOOT,
        output: (String) -> Unit = {},
    ): Boolean {
        val atRequest = liveBinder()
        var rootFallbackAttempted = false
        val origin = "${source.name} / ${when {
            offline -> "OFFLINE"
            prepareOnly -> "WARMUP"
            else -> mode.name
        }}"
        try {
            if (source == StartSource.MANUAL && launchLock.isLocked) {
                output(application.getString(R.string.ms_waiting_service))
            }
            return launchLock.withLock {
                ensureAllowed(allowed)
                if (prepareOnly && OfflineAccess.connection.value != null) return@withLock false
                val before = liveBinder()
                val replace = before != null && before == atRequest && replaceRunning &&
                    !offline && source == StartSource.MANUAL
                if (before != null && !replace) return@withLock false

                var enabledByMonetSU = false
                try {
                    StartupJournal.record(Event.START, origin)
                    val recoveryOutput = StarterRecoveryOutput()
                    val recordOutput: (String) -> Unit = { line ->
                        recoveryOutput.append(if (mode == StartMode.ROOT) "$line\n" else line)
                        output(line)
                    }
                    val route = withContext(Dispatchers.IO) {
                        if (mode == StartMode.ROOT) {
                            try {
                                startRoot(recordOutput, allowed, replace)
                                null
                            } catch (denied: StartException) {
                                ensureAllowed(allowed)
                                if (!RootAdbFallbackPolicy.eligible(source, denied.reason,
                                        requested = allowRootAdbFallback,
                                        ready = rootAdbFallbackReady(),
                                        replacing = replaceRunning || before != null || liveBinder() != null,
                                        specialRoute = offline || prepareOnly || requireTcp || temporaryWireless)) {
                                    throw denied
                                }
                                // ROOT_DENIED is emitted only before sending the native
                                // starter. A later exit or timeout is never a retry signal.
                                // Keep the same launch mutex and force a previously paired,
                                // already enabled TLS route. Never probe su in this branch.
                                rootFallbackAttempted = true
                                StartupJournal.record(Event.RETRY, "$origin / ROOT_DENIED / WIRELESS")
                                output(application.getString(R.string.ms_root_adb_fallback_active))
                                val ready = { allowed() && rootAdbFallbackReady() }
                                startWirelessCommand(network, recordOutput, ready, source,
                                    prepareOnly = false, replace = false, rootRequested = false,
                                    onWirelessEnabled = {}, allowTransportRestore = false,
                                    requireShellIdentity = true)
                            }
                        } else {
                            startAdbCommand(network, recordOutput, allowed, source, offline, prepareOnly,
                                replace, requireTcp) { enabledByMonetSU = true }
                        }
                    }
                    if (prepareOnly) {
                        withTimeoutOrNull(SERVICE_READY_TIMEOUT_MS) { OfflineAccess.connection.filterNotNull().first() }
                            ?: throw StartException(StartFailure.SERVICE_TIMEOUT)
                        ensureAllowed(allowed)
                        StartupJournal.record(Event.OFFLINE_READY, origin)
                        return@withLock true
                    }
                    StartupJournal.record(Event.WAIT_BINDER, origin)
                    output(application.getString(R.string.ms_waiting_service))
                    val expectedMode = if (rootFallbackAttempted) StartMode.WIRELESS else route?.launchMode ?: mode
                    var staleRecovery = false
                    if (!awaitNewBinder(before, expectedMode,
                            acceptAnyMode = !rootFallbackAttempted && !replace && expectedMode == mode)) {
                        val candidate = recoveryOutput.candidate()
                        // One manual retry only after the native starter proved it
                        // skipped this particular process, not after an uncertain send.
                        ensureAllowed(allowed)
                        if (rootFallbackAttempted) throw StartException(StartFailure.SERVICE_TIMEOUT)
                        if (liveBinder() == null) {
                            if (!StarterRecoveryOutput.canRetry(source == StartSource.MANUAL,
                                    before != null, offline, replace, liveBinder() != null,
                                    candidate != null && (mode == StartMode.ROOT || route != null))) {
                                throw StartException(StartFailure.SERVICE_TIMEOUT)
                            }
                            staleRecovery = true
                            StartupJournal.record(Event.RETRY, "$origin / STALE_SERVER")
                            withContext(Dispatchers.IO) {
                                ensureAllowed(allowed)
                                if (liveBinder() != null) return@withContext
                                val token = requireNotNull(candidate)
                                if (mode == StartMode.ROOT) {
                                    startRoot(output, allowed, false, token)
                                } else {
                                    val previous = requireNotNull(route)
                                    val client = if (previous.legacy) TcpDebugging.connectSelected(previous.port)
                                        else AdbClient("127.0.0.1", previous.port,
                                            AdbKey(PreferenceAdbKeyStore(MonetSUSettings.getPreferences()), "monetsu")).also {
                                                try { it.connect() } catch (e: Exception) { it.close(); throw e }
                                            }
                                    client.use {
                                        ensureAllowed(allowed)
                                        if (liveBinder() == null) sendAdbStarter(it, output, allowed, false, false,
                                            rootRequested = previous.launchMode == StartMode.ROOT &&
                                                wirelessRootRequested(StartSource.MANUAL, offline = false, prepareOnly = false),
                                            rootProbe = { openProbe(previous.port, previous.legacy) },
                                            recoverPid = token)
                                    }
                                }
                            }
                        }
                        if (!awaitNewBinder(before, mode, acceptAnyMode = true)) throw StartException(StartFailure.SERVICE_TIMEOUT)
                    }
                    StartupJournal.record(Event.CONNECTED,
                        if (rootFallbackAttempted) "${source.name} / WIRELESS" else origin)
                    // A successful service binder can arrive before the authorized
                    // offline helper. Let it publish before displaying startup success.
                    if ((mode == StartMode.WIRELESS || rootFallbackAttempted) && StartMode.connected() == StartMode.WIRELESS &&
                        OfflineAccess.isEnabled() && !OfflineAccess.canStart()) {
                        val ready = withTimeoutOrNull(5_000L) { OfflineAccess.connection.filterNotNull().first() }
                        if (ready != null && OfflineAccess.canStart()) {
                            StartupJournal.record(Event.OFFLINE_READY, origin)
                        } else {
                            StartupJournal.record(Event.FAILED, "$origin / OFFLINE_UNAVAILABLE")
                            output(application.getString(R.string.ms_offline_unavailable))
                        }
                    }
                    if (source != StartSource.FOREGROUND_RECONNECT && !rootFallbackAttempted && !offline) {
                        disableUsbDebuggingIfRequested()
                        if (source == StartSource.MANUAL) DebuggingPreferences.enableUsbAfterManualStart(application)
                    }
                    // Only a genuinely successful explicit TLS start can invoke
                    // the independently opted-in, existing authenticated TCP path.
                    if (source == StartSource.MANUAL && !offline && !prepareOnly && !temporaryWireless &&
                        !staleRecovery && !rootFallbackAttempted && route != null && !route.legacy) {
                        TcpDebugging.maybeActivateAfterWirelessStartLocked(route.port, allowed, output)
                    }
                    true
                } finally {
                    if (temporaryWireless && enabledByMonetSU) {
                        runCatching {
                            Settings.Global.putInt(application.contentResolver, WIFI_DEBUGGING, 0)
                        }
                    }
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            val failure = when (error) {
                is StartException -> error
                is TcpFailure -> StartException(StartFailure.TCP_UNAVAILABLE, error)
                is AdbKeyException -> StartException(StartFailure.KEY_STORE, error)
                is ConnectException -> StartException(StartFailure.CONNECTION, error)
                is SSLException -> {
                    // A temporary TLS/daemon startup failure is not a revocation.
                    val rejected = generateSequence<Throwable>(error) { it.cause }.take(4).any { cause ->
                        listOf("certificate_unknown", "bad_certificate", "certificate_required").any {
                            cause.message?.lowercase(java.util.Locale.ROOT)?.replace(' ', '_')?.contains(it) == true
                        }
                    }
                    StartException(if (source == StartSource.MANUAL && rejected) StartFailure.PAIR_REQUIRED
                        else StartFailure.CONNECTION, error)
                }
                is IOException -> StartException(StartFailure.CONNECTION, error)
                else -> StartException(StartFailure.UNKNOWN, error)
            }
            val technical = failure.cause?.javaClass?.simpleName?.let { " / $it" }.orEmpty()
            StartupJournal.record(Event.FAILED,
                "$origin${if (rootFallbackAttempted) " / WIRELESS" else ""} / ${failure.reason.name}$technical")
            // Never schedule another Root/ADB pair from a failed fallback. The
            // fallback starter might already have been delivered over ADB.
            throw if (rootFallbackAttempted) StartException(StartFailure.ROOT_ADB_FALLBACK_FAILED, failure)
                else failure
        }
    }

    private fun rootAdbFallbackReady(): Boolean = runCatching {
        val user = application.getSystemService(UserManager::class.java)
        RootAdbFallbackPolicy.ready(
            optedIn = MonetSUSettings.getPreferences().getBoolean(RootAdbFallbackPolicy.ENABLED,
                RootAdbFallbackPolicy.DEFAULT),
            primaryUser = UserHandleCompat.myUserId() == 0,
            unlocked = user.isUserUnlocked,
            automaticAllowed = ServiceRecovery.automaticAllowed(),
            developerOptionsEnabled = Settings.Global.getInt(application.contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1,
            wirelessEnabled = Settings.Global.getInt(application.contentResolver, WIFI_DEBUGGING, 0) == 1,
            debuggingPaused = DebugPauseService.isPausingUsb(application),
            debuggingRestricted = user.hasUserRestriction(UserManager.DISALLOW_DEBUGGING_FEATURES),
            paired = PairingStatus.isPaired(),
        )
    }.getOrDefault(false)

    private fun disableUsbDebuggingIfRequested() {
        if (!MonetSUSettings.getPreferences().getBoolean(DISABLE_USB_AFTER_START, false)) return
        if (application.checkSelfPermission(WRITE_SECURE_SETTINGS) != PackageManager.PERMISSION_GRANTED) {
            StartupJournal.record(Event.FAILED, "USB_DEBUGGING_PERMISSION")
            return
        }
        runCatching { Settings.Global.putInt(application.contentResolver, Settings.Global.ADB_ENABLED, 0) }
            .onFailure { StartupJournal.record(Event.FAILED, "USB_DEBUGGING_PERMISSION") }
            .onSuccess { if (!it) StartupJournal.record(Event.FAILED, "USB_DEBUGGING_PERMISSION") }
    }

    private suspend fun ensureAllowed(allowed: () -> Boolean) {
        kotlin.coroutines.coroutineContext.ensureActive()
        if (!allowed()) throw CancellationException("Startup disabled")
    }

    private suspend fun startRoot(output: (String) -> Unit, allowed: () -> Boolean, replace: Boolean,
                                  recoverPid: String? = null) {
        ensureAllowed(allowed)
        output(application.getString(R.string.ms_root_diag_request))
        // The main libsu shell is cached, including a non-root fallback.
        // Retrying must ask the root manager again rather than reuse a denial.
        val shell = try {
            Shell.Builder.create().build()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            output(application.getString(R.string.ms_root_diag_unavailable, error.javaClass.simpleName))
            throw StartException(StartFailure.ROOT_DENIED, error)
        }
        try {
            if (!shell.isRoot) {
                output(application.getString(R.string.ms_root_diag_denied))
                throw StartException(StartFailure.ROOT_DENIED)
            }
            ensureAllowed(allowed)
            output(application.getString(R.string.ms_root_diag_authorized))
            if (recoverPid != null && liveBinder() != null) return
            val command = buildString {
                append(Starter.internalCommand)
                if (recoverPid != null) append(" --recover-pid=").append(recoverPid)
                else if (!replace) append(" --if-stopped")
                if (MonetSUSettings.getPreferences().getBoolean(MonetSUSettings.ROOT_DROP_TO_SHELL, false)) {
                    append(" --drop-root-to-shell")
                }
            }
            val stdout = mutableListOf<String>()
            val stderr = mutableListOf<String>()
            // Use the same shell whose root identity was checked, and retain
            // stderr rather than hiding native starter failures.
            val result = shell.newJob().add(command).to(stdout, stderr).exec()
            stdout.forEach(output)
            stderr.forEach(output)
            output(application.getString(R.string.ms_root_diag_exit, result.code))
            if (!result.isSuccess) {
                StartupJournal.record(Event.FAILED, "Root / exit=${result.code}")
                throw StartException(when (result.code) {
                    10 -> StartFailure.ROOT_BINDER_BLOCKED
                    11 -> StartFailure.ROOT_DROP_FAILED
                    else -> StartFailure.STARTER_FAILED
                })
            }
        } finally {
            runCatching { shell.close() }
        }
    }

    /**
     * Manual restart may use either previously authorized local transport.
     * A failed connection is safe to fall back from; a sent command is not
     * automatically repeated. Strict TCP boot mode retains its own semantics.
     */
    private suspend fun startAdbCommand(
        network: Network?, output: (String) -> Unit, allowed: () -> Boolean,
        source: StartSource, offline: Boolean, prepareOnly: Boolean, replace: Boolean,
        requireTcp: Boolean, onWirelessEnabled: () -> Unit
    ): AdbRoute? {
        val manualFallback = source == StartSource.MANUAL && !prepareOnly && !replace && !requireTcp
        val rootRequested = wirelessRootRequested(source, offline, prepareOnly)
        suspend fun startOfflineIfReady(): Boolean {
            ensureAllowed(allowed)
            if (!CaesarMode.mayUseHelper(application)) return false
            output(application.getString(R.string.ms_offline_start))
            // Once the helper has received the start request, its failure or
            // timeout might mean the starter was already sent. Do not retry a
            // different transport on that ambiguous result.
            val started = try {
                OfflineAccess.start()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                throw StartException(StartFailure.OFFLINE_UNAVAILABLE, error)
            }
            if (!started) throw StartException(StartFailure.OFFLINE_UNAVAILABLE)
            return true
        }
        if ((offline || (!prepareOnly && !replace && !requireTcp && manualFallback &&
                !CaesarMode.hasWifi(application))) && startOfflineIfReady()) return null

        // An offline request may also use a previously authenticated TCP
        // listener even after its selection expired at reboot. Never create a
        // listener or enroll a new key here.
        if (!prepareOnly && TcpDebugging.selectedPort() == null &&
            TcpDebugging.rememberedPort() != null && TcpDebugging.hasAuthorization() &&
            (offline || source == StartSource.MANUAL || requireTcp || PairingStatus.isLegacyAuthorized())) {
            try {
                TcpDebugging.reconnectRememberedLocked { allowed() && liveBinder() == null }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (offline || requireTcp || !PairingStatus.isPaired())
                    throw StartException(StartFailure.TCP_UNAVAILABLE)
            }
        }
        val port = if (prepareOnly) null else TcpDebugging.selectedPort()
        if (port != null) {
            ensureAllowed(allowed)
            output(application.getString(R.string.ms_tcp_connecting, port))
            val client = try {
                TcpDebugging.connectSelected(port)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (!manualFallback) throw error
                // Keep the journal and listener ownership; only its live
                // verification is stale. Never change daemon properties here.
                TcpDebugging.markUnavailable(port)
                StartupJournal.record(Event.RETRY, "MANUAL / TCP_UNAVAILABLE")
                null
            }
            if (client != null) {
                client.use {
                    ensureAllowed(allowed)
                    val actual = sendAdbStarter(it, output, allowed, false, replace,
                        rootRequested, rootProbe = { openProbe(port, legacy = true) })
                    return AdbRoute(port, true, actual)
                }
            }
        }
        if (offline) throw StartException(StartFailure.OFFLINE_UNAVAILABLE)
        if (requireTcp || (!prepareOnly && PairingStatus.isLegacyAuthorized() && !PairingStatus.isPaired()))
            throw StartException(StartFailure.TCP_UNAVAILABLE)
        if (manualFallback &&
            Settings.Global.getInt(application.contentResolver, WIFI_DEBUGGING, 0) != 1 &&
            startOfflineIfReady()) return null

        // No new pairing or debugging authorization is granted automatically.
        // Existing preferences still govern restoration of wireless debugging.
        output(application.getString(R.string.ms_wireless_start))
        return startWirelessCommand(network, output, allowed, source, prepareOnly, replace, rootRequested, onWirelessEnabled)
    }

    private suspend fun startWirelessCommand(
        network: Network?,
        output: (String) -> Unit,
        allowed: () -> Boolean,
        source: StartSource,
        prepareOnly: Boolean,
        replace: Boolean,
        rootRequested: Boolean,
        onWirelessEnabled: () -> Unit,
        allowTransportRestore: Boolean = true,
        requireShellIdentity: Boolean = false,
    ): AdbRoute? {
        val key by lazy(LazyThreadSafetyMode.NONE) {
            try {
                AdbKey(PreferenceAdbKeyStore(MonetSUSettings.getPreferences()), "monetsu")
            } catch (error: Exception) {
                throw AdbKeyException(error)
            }
        }
        // The listener can be advertised before adbd is ready to accept a newly paired client.
        // Retry only the connection. Once a command is sent, wait for its result.
        repeat(CONNECT_ATTEMPTS) { attempt ->
            ensureAllowed(allowed)
            if (!replace && !prepareOnly && liveBinder() != null) return null
            output(application.getString(R.string.ms_wireless_discovery))
            val endpoint = findWirelessPort(source, network, allowed, onWirelessEnabled,
                allowManualRestore = source == StartSource.MANUAL, preferSystemPort = attempt <= 1,
                useConfiguredPort = attempt == 0, allowTransportRestore = allowTransportRestore)
            if (endpoint !in 1..65535) throw StartException(StartFailure.DISCOVERY_FAILED)
            output(application.getString(R.string.ms_connecting_port, endpoint))
            AdbClient("127.0.0.1", endpoint, key).use { client ->
                try {
                    client.connect()
                } catch (error: IOException) {
                    if (attempt == CONNECT_ATTEMPTS - 1) throw error
                    StartupJournal.record(Event.RETRY, "${source.name} / CONNECTION / ${attempt + 2}/$CONNECT_ATTEMPTS")
                    return@use
                }
                ensureAllowed(allowed)
                if (requireShellIdentity) {
                    // This is only a continuation of existing authorization,
                    // not a new pair or a way to run an already-rooted adbd.
                    if (!PairingStatus.isPaired()) throw StartException(StartFailure.PAIR_REQUIRED)
                    if (boundedRead(client, "/system/bin/id -u") != "2000")
                        throw StartException(StartFailure.ROOT_ADB_FALLBACK_FAILED)
                } else if (!PairingStatus.confirm()) throw StartException(StartFailure.KEY_STORE)
                ensureAllowed(allowed)
                if (!replace && !prepareOnly && liveBinder() != null) return null
                val actual = sendAdbStarter(client, output, allowed, prepareOnly, replace, rootRequested,
                    rootProbe = { openProbe(endpoint, legacy = false) })
                return AdbRoute(endpoint, false, actual)
            }
            delay(600L * (attempt + 1))
        }
        throw StartException(StartFailure.CONNECTION)
    }

    private fun wirelessRootRequested(source: StartSource, offline: Boolean, prepareOnly: Boolean): Boolean =
        WirelessRootPolicy.eligible(
            optedIn = MonetSUSettings.getPreferences().getBoolean(WirelessRootPolicy.ENABLED, WirelessRootPolicy.DEFAULT),
            manual = source == StartSource.MANUAL,
            offline = offline,
            prepareOnly = prepareOnly,
            dropRoot = MonetSUSettings.getPreferences().getBoolean(MonetSUSettings.ROOT_DROP_TO_SHELL, false),
        ) && runCatching {
            val manager = application.getSystemService(UserManager::class.java)
            UserHandleCompat.myUserId() == 0 && manager.isUserUnlocked &&
                !manager.hasUserRestriction(UserManager.DISALLOW_DEBUGGING_FEATURES) &&
                !DebugPauseService.isPausingDeveloperOptions(application) &&
                Settings.Global.getInt(application.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1
        }.getOrDefault(false)

    private fun openProbe(port: Int, legacy: Boolean): AdbClient =
        if (legacy) TcpDebugging.connectSelected(port) else {
            AdbClient("127.0.0.1", port, AdbKey(PreferenceAdbKeyStore(MonetSUSettings.getPreferences()), "monetsu")).also {
                try { it.connect() } catch (error: Exception) { it.close(); throw error }
            }
        }

    private fun boundedRead(client: AdbClient, command: String): String {
        val start = SystemClock.elapsedRealtime()
        val result = StringBuilder()
        client.shellCommand(command) { chunk ->
            if (result.length + chunk.size > 4096 || SystemClock.elapsedRealtime() - start > 15_000L)
                throw SocketTimeoutException("Root authorization probe limit")
            result.append(chunk.toString(Charsets.UTF_8))
        }
        return result.toString().trim()
    }

    private suspend fun sendAdbStarter(
        client: AdbClient, output: (String) -> Unit, allowed: () -> Boolean,
        prepareOnly: Boolean, replace: Boolean, rootRequested: Boolean,
        rootProbe: () -> AdbClient, recoverPid: String? = null,
    ): StartMode {
        if (rootRequested && !prepareOnly && wirelessRootRequested(StartSource.MANUAL, false, false)) {
            ensureAllowed(allowed)
            output(application.getString(R.string.ms_wireless_root_try))
            // Probe only id on a separate authenticated connection. If the user
            // denies su, or the probe times out, no starter has been sent and
            // the original Shell connection remains available.
            val approved = try {
                rootProbe().use { probe ->
                    val shell = boundedRead(probe, "/system/bin/id -u") == "2000"
                    ensureAllowed(allowed)
                    shell && wirelessRootRequested(StartSource.MANUAL, false, false) &&
                        boundedRead(probe, "su -c '/system/bin/id -u'") == "0"
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) { false }
            ensureAllowed(allowed)
            if (approved && wirelessRootRequested(StartSource.MANUAL, false, false)) {
                val before = liveBinder()
                val command = buildString {
                    append(Starter.internalCommand)
                    if (recoverPid != null) append(" --recover-pid=").append(recoverPid)
                    else if (!replace) append(" --if-stopped")
                    // Never prepare an offline Shell helper from a Root starter.
                }
                val observation = WirelessRootPolicy.Observation()
                var completed = false
                val start = SystemClock.elapsedRealtime()
                try {
                    client.shellCommand(WirelessRootPolicy.command(command)) { bytes ->
                        val line = bytes.toString(Charsets.UTF_8)
                        observation.append(line)
                        output(line)
                        if (SystemClock.elapsedRealtime() - start > 30_000L) throw SocketTimeoutException()
                    }
                    completed = true
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // Root starter may already have been sent. Never send a
                    // second service start following an ambiguous socket exit.
                }
                when (observation.decision(completed, liveBinder()?.let { it != before } == true)) {
                    WirelessRootPolicy.Decision.ROOT_PENDING -> return StartMode.ROOT
                    WirelessRootPolicy.Decision.FAILED_AFTER_ENTRY -> throw StartException(StartFailure.STARTER_FAILED)
                    WirelessRootPolicy.Decision.SAFE_FALLBACK -> Unit
                }
            }
            output(application.getString(R.string.ms_wireless_root_fallback))
        }
        ensureAllowed(allowed)
        try {
            sendWirelessCommand(client, output, prepareOnly, replace, recoverPid)
        } catch (_: SocketTimeoutException) {
            // The Shell starter may already be executing. Await its binder.
        }
        return StartMode.WIRELESS
    }

    private fun sendWirelessCommand(client: AdbClient, output: (String) -> Unit, prepareOnly: Boolean, replace: Boolean,
                                    recoverPid: String? = null) {
        val command = buildString {
            append(Starter.internalCommand)
            if (recoverPid != null) append(" --recover-pid=").append(recoverPid)
            else if (!replace) append(" --if-stopped")
            if (prepareOnly || (OfflineAccess.isEnabled() && OfflineAccess.connection.value == null)) {
                append(if (prepareOnly) " --prepare-offline-only=" else " --prepare-offline=")
                append(UserHandleCompat.myUserId())
            }
        }
        var exitCode: Int? = null
        val tail = StringBuilder()
        client.shellCommand(command) { bytes ->
            val text = bytes.toString(Charsets.UTF_8)
            output(text)
            tail.append(text)
            exitLine.find(tail)?.let { exitCode = it.groupValues[1].toIntOrNull() }
            if (tail.length > 512) tail.delete(0, tail.length - 512)
        }
        if (exitCode?.let { it != 0 } == true) {
            StartupJournal.record(Event.FAILED, "ADB / exit=$exitCode")
            throw StartException(StartFailure.STARTER_FAILED)
        }
    }

    private suspend fun findWirelessPort(
        source: StartSource, network: Network?, allowed: () -> Boolean, onWirelessEnabled: () -> Unit,
        allowManualRestore: Boolean = false,
        preferSystemPort: Boolean = false,
        useConfiguredPort: Boolean = true,
        allowTransportRestore: Boolean = true,
    ): Int = withContext(Dispatchers.Main.immediate) {
            if (!application.getSystemService(UserManager::class.java).isUserUnlocked) throw StartException(StartFailure.KEY_STORE)
            if (!PairingStatus.isPaired()) throw StartException(StartFailure.PAIR_REQUIRED)
            if ((!useConfiguredPort || MonetSUSettings.getWirelessPort() == null) && !LocalNetworkAccess.granted(application)) {
                throw StartException(StartFailure.LOCAL_NETWORK_DENIED)
            }
            val resolver = application.contentResolver
            if (Settings.Global.getInt(resolver, WIFI_DEBUGGING, 0) != 1) {
                if (!CaesarMode.hasWifi(application)) throw StartException(StartFailure.OFFLINE_UNAVAILABLE)
                if (!allowTransportRestore) throw StartException(StartFailure.DEBUGGING_OFF)
                // A configured boot start may restore a previously authorized
                // wireless transport on all supported Android versions. Manual
                // startup still requires the separate restore preference.
                val bootRestore = source == StartSource.BOOT &&
                    DebuggingPreferences.canRestoreWirelessAtBoot(application)
                val manualRestore = allowManualRestore && DebuggingPreferences.canRestoreWireless(application)
                if (!bootRestore && !manualRestore) {
                    if (source == StartSource.BOOT && !DebuggingPreferences.hasPermission(application))
                        StartupJournal.record(Event.FAILED, "BOOT / WIRELESS_RESTORE_PERMISSION_REQUIRED")
                    throw StartException(StartFailure.DEBUGGING_OFF)
                }
                ensureAllowed(allowed)
                val enabled = try {
                    Settings.Global.putInt(resolver, WIFI_DEBUGGING, 1)
                } catch (error: SecurityException) {
                    throw StartException(StartFailure.DEBUGGING_OFF, error)
                }
                if (!enabled) throw StartException(StartFailure.DEBUGGING_OFF)
                onWirelessEnabled()
            }
            if (useConfiguredPort) MonetSUSettings.getWirelessPort()?.let { return@withContext it }
            // A system-reported local TLS port is only a first candidate; the
            // existing TLS handshake validates the key. Retrying uses mDNS.
            if (preferSystemPort) EnvironmentUtils.getAdbTlsPort()?.let {
                return@withContext it
            }
            StartupJournal.record(Event.DISCOVER, source.name)
            try {
                discoverWirelessPort(source, network, 12_000)
            } catch (error: StartException) {
                StartupJournal.record(Event.RETRY, "${source.name} / ${error.reason.name}")
                delay(500)
                ensureAllowed(allowed)
                // OEMs can publish the local record on an interface other than the job's Wi-Fi network.
                discoverWirelessPort(source, null, 14_000)
            }
        }

    private suspend fun discoverWirelessPort(source: StartSource, network: Network?, timeout: Long): Int {
        val found = CompletableDeferred<Int>()
        val discovery = AdbMdns(application, AdbMdns.TLS_CONNECT) { port ->
            if (port in 1..65535) found.complete(port)
        }
        discovery.discoveryFailed = { code ->
            StartupJournal.record(Event.RETRY, "${source.name} / mDNS=$code")
            found.completeExceptionally(StartException(StartFailure.DISCOVERY_FAILED))
        }
        return try {
            try {
                discovery.start(network)
            } catch (error: RuntimeException) {
                throw StartException(StartFailure.DISCOVERY_FAILED, error)
            }
            withTimeoutOrNull(timeout) { found.await() }
                ?: throw StartException(StartFailure.DISCOVERY_TIMEOUT)
        } finally {
            discovery.discoveryFailed = null
            runCatching { discovery.stop() }
        }
    }

    private fun liveBinder(): IBinder? = MonetSU.getBinder()?.takeIf { it.isBinderAlive }

    private suspend fun awaitNewBinder(previous: IBinder?, mode: StartMode, acceptAnyMode: Boolean): Boolean =
        withTimeoutOrNull(SERVICE_READY_TIMEOUT_MS) {
            var connected = false
            while (!connected) {
                delay(150)
                val current = liveBinder()
                connected = current != null && current != previous && (acceptAnyMode || StartMode.connected() == mode)
            }
            true
        } ?: false
}
