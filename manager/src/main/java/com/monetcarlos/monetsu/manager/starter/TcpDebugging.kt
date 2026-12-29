package com.monetcarlos.monetsu.manager.starter

import android.provider.Settings
import android.os.UserManager
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.manager.tools.runShell
import moe.shizuku.server.IShizukuService
import com.monetcarlos.monetsu.manager.MonetSUSettings
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.adb.AdbClient
import com.monetcarlos.monetsu.manager.adb.AdbKey
import com.monetcarlos.monetsu.manager.adb.PairingStatus
import com.monetcarlos.monetsu.manager.adb.PreferenceAdbKeyStore
import com.monetcarlos.monetsu.manager.application
import com.monetcarlos.monetsu.manager.tools.DebugPauseService
import com.monetcarlos.monetsu.manager.utils.UserHandleCompat
import com.monetcarlos.monetsu.manager.utils.EnvironmentUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.net.InetSocketAddress
import java.net.ConnectException
import java.net.Socket
import java.security.SecureRandom

/**
 * Explicitly requested, authenticated legacy ADB transport. This object does
 * not write daemon properties; Root-only persistence is handled separately.
 * A journal is recorded before sending tcpip so an interrupted action never
 * leaves a listener falsely labelled disabled.
 */
internal object TcpDebugging {
    const val AUTO_ENABLE_AFTER_WIRELESS_START = "tcp_auto_enable_after_wireless_start"
    fun autoEnableAfterWirelessStart(): Boolean = prefs.getBoolean(AUTO_ENABLE_AFTER_WIRELESS_START, false)

    private const val CONFIG_PORT = "tcp_config_port"
    private const val RANDOM = "tcp_random_port"
    private const val PORT = "tcp_requested_port"
    private const val BOOT = "tcp_requested_boot"
    private const val OWNED = "tcp_owned"
    private const val VERIFIED = "tcp_verified"
    private const val LAST_AUTHENTICATED = "tcp_last_authenticated_port"
    private val prefs get() = MonetSUSettings.getPreferences()
    private fun boot() = Settings.Global.getInt(application.contentResolver, Settings.Global.BOOT_COUNT, -1)
    fun configuredPort() = prefs.getInt(CONFIG_PORT, 30475)
    fun random() = prefs.getBoolean(RANDOM, false)
    fun setConfiguration(port: Int, random: Boolean) {
        require(port in 1024..65535)
        prefs.edit().putInt(CONFIG_PORT, port).putBoolean(RANDOM, random).apply()
    }
    fun recordedPort(): Int? = prefs.getInt(PORT, -1).takeIf {
        it in 1024..65535 && boot() >= 0 && prefs.getInt(BOOT, -2) == boot()
    }
    fun selectedPort(): Int? = recordedPort()?.takeIf { prefs.getBoolean(VERIFIED, false) }
    // A previous verified value is only a candidate, not a valid connection.
    // Android may remove its listener at reboot. Never recreate it automatically.
    fun rememberedPort(): Int? =
        prefs.getInt(LAST_AUTHENTICATED, -1).takeIf { it in 1024..65535 }
            ?: prefs.getInt(PORT, -1).takeIf { it in 1024..65535 && prefs.getBoolean(VERIFIED, false) }

    fun hasAuthorization() = PairingStatus.isPaired() || PairingStatus.isLegacyAuthorized()

    suspend fun reconnectRemembered(allowed: () -> Boolean): Boolean =
        ServiceStartup.withTcpChange { reconnectRememberedLocked(allowed) }

    /** Caller already holds ServiceStartup's launch lock. Never opens a listener. */
    suspend fun reconnectRememberedLocked(allowed: () -> Boolean): Boolean {
        safeContext()
        val port = rememberedPort() ?: return false
        if (!allowed()) return false
        val previouslyOwned = owned() && recordedPort() == port
        val persistentOwned = withContext(Dispatchers.IO) {
            connectVerified(port).use { it.isOurPersistentPort(port) }
        }
        if (!allowed()) return false
        record(port, true, owned = previouslyOwned || persistentOwned)
        return true
    }
    // The app's property reader can be restricted by an OEM. When an already
    // connected Shell identity exists, read only the two documented TCP port
    // properties via that same service. This is read-only and never enables adbd.
    private suspend fun shellReportedTcpPorts(): List<Int> {
        val binder = MonetSU.getBinder() ?: return emptyList()
        return try {
            val service = IShizukuService.Stub.asInterface(binder)
            val result = withTimeoutOrNull(3_000L) {
                runShell(service, "getprop service.adb.tcp.port; getprop persist.adb.tcp.port")
            } ?: return emptyList()
            if (result.exitCode != 0 || !result.completed || result.truncated) emptyList()
            else LegacyTcpDiscoveryPolicy.parseReportedPorts(result.output)
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { emptyList() }
    }

    /** Only known local ports are considered; no LAN or range scan, no new key enrollment. */
    suspend fun discoverExisting(enteredPort: Int? = null): Int? = ServiceStartup.withTcpChange {
        safeContext()
        val current = recordedPort()
        val candidates = LegacyTcpDiscoveryPolicy.candidates(current, enteredPort,
            EnvironmentUtils.getAdbTcpCandidatePorts(), if (current == null) shellReportedTcpPorts() else emptyList(),
            rememberedPort(), PersistentTcpDebugging.recordedPort(), configuredPort())
        val found = withContext(Dispatchers.IO) {
            for (port in candidates) {
                if (portClosed(port)) continue
                try {
                    val persisted = connectVerified(port).use { it.isOurPersistentPort(port) }
                    return@withContext port to persisted
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // Not an authenticated listener for our own key. Never enroll a key.
                }
            }
            null
        }
        if (found != null) {
            val (port, persistentOwned) = found
            record(port, true, owned() && current == port || persistentOwned)
        } else if (current != null) {
            record(current, false)
        }
        found?.first
    }

    // Called under ServiceStartup's launch lock after a failed authenticated connection.
    fun markUnavailable(port: Int) {
        if (recordedPort() == port) record(port, false)
    }

    fun owned(): Boolean = recordedPort() != null && prefs.getBoolean(OWNED, false)
    private fun record(port: Int, verified: Boolean, owned: Boolean = owned()) {
        val edit = prefs.edit().putInt(PORT, port).putInt(BOOT, boot()).putBoolean(VERIFIED, verified).putBoolean(OWNED, owned)
        if (verified || (rememberedPort() == port && !prefs.contains(LAST_AUTHENTICATED))) {
            edit.putInt(LAST_AUTHENTICATED, port)
        }
        check(edit.commit())
    }
    private fun forget() { check(prefs.edit().remove(PORT).remove(BOOT).remove(VERIFIED).remove(OWNED).remove(LAST_AUTHENTICATED).commit()) }
    private fun key(allowKeyCreation: Boolean = false) = AdbKey(PreferenceAdbKeyStore(prefs), "monetsu", allowKeyCreation = allowKeyCreation)
    private fun safeContext(requireTls: Boolean = false, allowEnrollment: Boolean = false) {
        val user = application.getSystemService(UserManager::class.java)
        if (UserHandleCompat.myUserId() != 0 || boot() < 0 || !user.isUserUnlocked ||
            user.hasUserRestriction(UserManager.DISALLOW_DEBUGGING_FEATURES) ||
            (!allowEnrollment && !(if (requireTls) PairingStatus.isPaired() else hasAuthorization())) ||
            DebugPauseService.isPausingDeveloperOptions(application) ||
            Settings.Global.getInt(application.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) != 1) {
            throw TcpFailure(R.string.ms_tcp_pair_required)
        }
    }

    private fun AdbClient.readFixed(command: String): String {
        val result = StringBuilder()
        shellCommand(command) { chunk ->
            if (result.length + chunk.size > 4096) throw IOException("Unexpected ADB response")
            result.append(chunk.toString(Charsets.UTF_8))
        }
        return result.toString().trim()
    }

    // Each fixed read is bounded; no shell text supplied by the user.
    // Do not activate on debuggable/no-auth builds, even when TLS paired.
    private fun AdbClient.checkSecureShell() {
        if (readFixed("id -u") != "2000" || readFixed("getprop ro.adb.secure") != "1") {
            throw TcpFailure(R.string.ms_tcp_insecure)
        }
    }

    private fun AdbClient.isOurPersistentPort(port: Int) =
        PersistentTcpDebugging.recordedPort() == port &&
            PersistentTcpDebugging.lastVerified() &&
            readFixed("getprop persist.adb.tcp.port") == port.toString()

    private fun AdbClient.checkPort(port: Int) {
        checkSecureShell()
        val servicePort = readFixed("getprop service.adb.tcp.port").toIntOrNull()?.takeIf { it > 0 }
        val persistentPort = readFixed("getprop persist.adb.tcp.port").toIntOrNull()?.takeIf { it > 0 }
        if ((servicePort ?: persistentPort) != port) throw TcpFailure(R.string.ms_tcp_unverified)
    }

    private fun portClosed(port: Int): Boolean = try {
        Socket().use { it.connect(InetSocketAddress("127.0.0.1", port), 500) }
        false
    } catch (_: ConnectException) { true } catch (_: IOException) { false }

    private fun pickPort(fixed: Int, random: Boolean): Int {
        if (!random) {
            if (!portClosed(fixed)) throw TcpFailure(R.string.ms_tcp_port_busy)
            return fixed
        }
        val rng = SecureRandom()
        repeat(16) {
            val port = 49152 + rng.nextInt(16384)
            if (portClosed(port)) return port
        }
        throw TcpFailure(R.string.ms_tcp_port_busy)
    }

    /** Uses TLS only for activation, never a fallback to cleartext. */
    suspend fun activate(fixed: Int, random: Boolean) = ServiceStartup.withTcpChange {
        activateLocked(fixed, random, tlsPort = null)
    }

    /**
     * The caller holds the launch lock and supplies the exact authenticated TLS
     * endpoint from a successful, user-initiated wireless launch. This method
     * never discovers a new endpoint or enrolls keys, or retries on a legacy route.
     * A TCP activation error is distinct from successful service startup.
     */
    suspend fun maybeActivateAfterWirelessStartLocked(
        tlsPort: Int,
        allowed: () -> Boolean,
        output: (String) -> Unit,
    ) {
        val binder = MonetSU.getBinder()
        fun permitted(): Boolean = TcpAutoActivationPolicy.permitted(
            optedIn = autoEnableAfterWirelessStart(),
            allowed = allowed(),
            tlsPort = tlsPort,
            sameBinder = binder != null && binder == MonetSU.getBinder(),
            binderUid = runCatching {
                if (MonetSU.pingBinder()) MonetSU.getUid() else -1
            }.getOrDefault(-1),
        )
        if (!permitted() || recordedPort() != null) return
        try {
            activateLocked(configuredPort(), random(), tlsPort) {
                if (!permitted()) throw TcpFailure(R.string.ms_tcp_pair_required)
            }
            output(application.getString(R.string.ms_tcp_auto_after_wireless_success, recordedPort() ?: -1))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            val detail = application.getString((error as? TcpFailure)?.label ?: R.string.ms_tcp_unverified)
            output(application.getString(R.string.ms_tcp_auto_after_wireless_failed, detail))
        }
    }

    private suspend fun activateLocked(
        fixed: Int,
        random: Boolean,
        tlsPort: Int?,
        guard: () -> Unit = {},
    ) {
        safeContext(requireTls = true)
        guard()
        require(fixed in 1024..65535)
        if (recordedPort() != null) throw TcpFailure(R.string.ms_tcp_unverified)
        val port = withContext(Dispatchers.IO) { pickPort(fixed, random) }
        val wirelessPort = tlsPort ?: ServiceStartup.pairedWirelessPort()
        withContext(Dispatchers.IO) {
            AdbClient("127.0.0.1", wirelessPort, key()).use { client ->
                client.connect()
                client.checkSecureShell()
                // Don't take ownership of a listener configured independently.
                val existing = client.readFixed("getprop service.adb.tcp.port")
                val persistent = client.readFixed("getprop persist.adb.tcp.port")
                val addrs = client.readFixed("getprop service.adb.listen_addrs")
                if (existing !in listOf("", "0", "-1") || persistent !in listOf("", "0", "-1") || addrs.isNotEmpty()) {
                    throw TcpFailure(R.string.ms_tcp_existing)
                }
                if (!portClosed(port)) throw TcpFailure(R.string.ms_tcp_port_busy)
                // Recheck the user's choice and system debugging policy immediately
                // before journalling and changing adbd. Keep the ownership journal
                // if verification is interrupted or the listener fails to reply.
                currentCoroutineContext().ensureActive()
                safeContext(requireTls = true)
                guard()
                record(port, false, owned = true)
                currentCoroutineContext().ensureActive()
                guard()
                // adbd restart may drop this socket before its reply closes.
                runCatching { client.switchTcpPort(port) {} }
            }
            var verified = false
            repeat(8) {
                if (!verified) {
                    delay(700L)
                    verified = runCatching { connectSelected(port).close() }.isSuccess
                }
            }
            if (!verified) throw TcpFailure(R.string.ms_tcp_unverified)
            record(port, true)
        }
    }

    /** Select an already configured listener without changing daemon state. */
    suspend fun useExisting(port: Int, allowEnrollment: Boolean = false) = ServiceStartup.withTcpChange {
        safeContext(allowEnrollment = allowEnrollment)
        require(port in 1024..65535)
        if (recordedPort() != null) throw TcpFailure(R.string.ms_tcp_unverified)
        withContext(Dispatchers.IO) {
            if (allowEnrollment) {
                // This path is reachable only from an explicit foreground consent action.
                AdbClient("127.0.0.1", port, key(allowKeyCreation = true)).use { client ->
                    client.connectLegacyAuthenticated(allowEnrollment = true)
                    client.checkPort(port)
                }
            }
            // A distinct connection proves the saved key is accepted without a prompt.
            connectVerified(port).close()
        }
        if (allowEnrollment && !PairingStatus.confirmLegacy()) throw TcpFailure(R.string.adb_error_key_store)
        record(port, true, owned = false)
    }

    /** Legacy client is loopback-only, requires already-known key and shell UID. */
    fun connectSelected(port: Int): AdbClient {
        safeContext()
        if (recordedPort() != port) throw TcpFailure(R.string.ms_tcp_unverified)
        return connectVerified(port)
    }

    private fun connectVerified(port: Int): AdbClient {
        val client = AdbClient("127.0.0.1", port, key())
        try {
            client.connectLegacyAuthenticated()
            client.checkPort(port)
            return client
        } catch (e: Exception) {
            client.close()
            throw e
        }
    }

    suspend fun verify(): Boolean = ServiceStartup.withTcpChange {
        val port = recordedPort() ?: return@withTcpChange false
        val ok = withContext(Dispatchers.IO) { runCatching { connectSelected(port).close() }.isSuccess }
        record(port, ok)
        ok
    }

    /** Stop selecting TCP immediately, but retain the journal until closure is verified. */
    suspend fun deactivate() = ServiceStartup.withTcpChange {
        if (PersistentTcpDebugging.recordedPort() != null) throw TcpFailure(R.string.ms_tcp_persist_disable_first)
        val port = recordedPort() ?: return@withTcpChange
        if (!owned()) {
            forget()
            return@withTcpChange
        }
        record(port, false)
        // If legacy was rejected, an existing authenticated TLS connection can
        // still safely request USB mode, but only if the daemon reports our port.
        val sent = withContext(Dispatchers.IO) {
            runCatching {
                connectSelected(port).use { client -> runCatching { client.returnToUsb {} } }
            }.isSuccess
        }
        if (!sent) {
            val tlsPort = ServiceStartup.pairedWirelessPort()
            withContext(Dispatchers.IO) {
                AdbClient("127.0.0.1", tlsPort, key()).use { client ->
                    client.connect()
                    client.checkSecureShell()
                    val current = client.readFixed("getprop service.adb.tcp.port")
                    if (current == port.toString()) runCatching { client.returnToUsb {} }
                    else if (current !in listOf("", "0", "-1")) throw TcpFailure(R.string.ms_tcp_existing)
                }
            }
        }
        delay(1500L)
        val tlsPort = ServiceStartup.pairedWirelessPort()
        withContext(Dispatchers.IO) {
            AdbClient("127.0.0.1", tlsPort, key()).use { client ->
                client.connect()
                client.checkSecureShell()
                if (client.readFixed("getprop service.adb.tcp.port") !in listOf("", "0", "-1") ||
                    client.readFixed("getprop persist.adb.tcp.port") !in listOf("", "0", "-1") ||
                    client.readFixed("getprop service.adb.listen_addrs").isNotEmpty() || !portClosed(port)) {
                    throw TcpFailure(R.string.ms_tcp_unverified)
                }
            }
            forget()
        }
    }
}

internal class TcpFailure(val label: Int): IOException()
