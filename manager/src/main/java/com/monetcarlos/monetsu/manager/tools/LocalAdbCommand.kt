package com.monetcarlos.monetsu.manager.tools

import android.os.SystemClock
import com.monetcarlos.monetsu.manager.MonetSUSettings
import com.monetcarlos.monetsu.manager.adb.AdbClient
import com.monetcarlos.monetsu.manager.adb.AdbKey
import com.monetcarlos.monetsu.manager.adb.PreferenceAdbKeyStore
import com.monetcarlos.monetsu.manager.starter.ServiceStartup
import com.monetcarlos.monetsu.manager.starter.TcpDebugging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.ByteArrayOutputStream
import java.net.SocketTimeoutException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal class LocalAdbCommand private constructor(private val name: String, private val argument: String) {
    val shellArgument: String? get() = argument.takeIf { name == "shell" }

    suspend fun execute(): ShellSession.Result {
        val legacy = TcpDebugging.selectedPort()
        val port = legacy ?: ServiceStartup.pairedWirelessPort()
        val scope = CoroutineScope(currentCoroutineContext())
        return suspendCancellableCoroutine { continuation ->
            scope.launch(Dispatchers.IO) {
                try {
                    val client = if (legacy != null) TcpDebugging.connectSelected(port) else {
                        val key = AdbKey(PreferenceAdbKeyStore(MonetSUSettings.getPreferences()), "monetsu")
                        AdbClient("127.0.0.1", port, key)
                    }
                    client.use {
                        continuation.invokeOnCancellation { client.close() }
                        if (!continuation.isActive) return@launch
                        if (legacy == null) client.connect()
                        if (!continuation.isActive) return@launch
                        val result = when (name) {
                            "devices" -> ShellSession.Result("List of devices attached\n127.0.0.1:$port\tdevice", 0, false)
                            "get-state" -> ShellSession.Result("device", 0, false)
                            else -> {
                                // ADB mode is UID 2000, not an accidentally root adbd.
                                val uid = ByteArrayOutputStream()
                                client.shellCommand("id -u") { bytes ->
                                    check(uid.size() + bytes.size <= 32)
                                    uid.write(bytes)
                                }
                                check(uid.toString(Charsets.UTF_8.name()).trim() == SHELL_UID.toString())
                                if (!continuation.isActive) return@launch
                                readShell(client)
                            }
                        }
                        continuation.resume(result)
                    }
                } catch (error: Exception) {
                    if (continuation.isActive) continuation.resumeWithException(error)
                }
            }
        }
    }

    private fun readShell(client: AdbClient): ShellSession.Result {
        val output = ByteArrayOutputStream()
        val limit = 64 * 1024
        val start = SystemClock.elapsedRealtime()
        var truncated = false
        val completed = try {
            client.shellCommand(argument) { bytes ->
                if (SystemClock.elapsedRealtime() - start >= 60_000L) throw SocketTimeoutException()
                val count = minOf(bytes.size, limit - output.size())
                output.write(bytes, 0, count)
                truncated = truncated || count < bytes.size
            }
            true
        } catch (_: SocketTimeoutException) {
            false
        }
        return ShellSession.Result(output.toString(Charsets.UTF_8.name()), null, truncated, completed)
    }

    companion object {
        fun forShell(command: String): LocalAdbCommand? =
            if (command.isNotBlank() && '\u0000' !in command) LocalAdbCommand("shell", command) else null

        fun parse(input: String): LocalAdbCommand? {
            val command = input.trim().split(Regex("\\s+"), limit = 2)
            val adb = if (command.first() == "adb") command.getOrNull(1).orEmpty() else input.trim()
            val parts = adb.split(Regex("\\s+"), limit = 2)
            val name = parts.first()
            val argument = parts.getOrNull(1).orEmpty()
            return when {
                name == "shell" && argument.isNotBlank() && '\u0000' !in argument -> LocalAdbCommand(name, argument)
                name == "devices" && argument.isEmpty() -> LocalAdbCommand(name, "")
                name == "get-state" && argument.isEmpty() -> LocalAdbCommand(name, "")
                else -> null
            }
        }
    }
}
