package com.monetcarlos.monetsu.manager.tools

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.annotation.StringRes
import androidx.lifecycle.Lifecycle
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.manager.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.UUID

internal enum class TermuxMode(@param:StringRes val label: Int) {
    EXTERNAL(R.string.ms_termux_external),
    RISH(R.string.ms_termux_rish),
}

/**
 * One user-started request at a time, per process. Results stay in memory only.
 * The external app's command cannot be silently retried, stopped or replaced.
 */
internal object TermuxCommandRunner {
    private const val CALLBACK_ACTION = "com.monetcarlos.monetsu.TERMUX_COMMAND_RESULT"

    data class Result(
        val stdout: String,
        val stderr: String,
        val exitCode: Int?,
        val errorCode: Int?,
        val error: String,
        val truncated: Boolean,
    )

    sealed interface State {
        data object Idle : State
        data object Running : State
        data object Abandoned : State
        data class Finished(val result: Result) : State
        data class Failed(@param:StringRes val message: Int) : State
    }

    private class Request(val uri: Uri) {
        var callback: PendingIntent? = null
    }

    private var request: Request? = null
    private val mutableState = MutableStateFlow<State>(State.Idle)
    val state = mutableState.asStateFlow()

    private val termuxService = ComponentName(TermuxCommandPolicy.PACKAGE, TermuxCommandPolicy.SERVICE)

    fun available(context: Context): Boolean = runCatching {
        val info = context.packageManager.getServiceInfo(termuxService, 0)
        val version = context.packageManager.getPackageInfo(TermuxCommandPolicy.PACKAGE, 0).versionName.orEmpty()
        val minor = Regex("^0\\.(\\d+)").find(version)?.groupValues?.get(1)?.toIntOrNull()
        info.enabled && info.exported && info.permission == TermuxCommandPolicy.PERMISSION &&
                (minor == null || minor >= 109)
    }.getOrDefault(false)

    fun authorized(context: Context): Boolean =
        context.checkSelfPermission(TermuxCommandPolicy.PERMISSION) == PackageManager.PERMISSION_GRANTED

    fun shellAvailable(): Boolean = runCatching {
        MonetSU.pingBinder() && MonetSU.getUid() == SHELL_UID
    }.getOrDefault(false)

    suspend fun start(activity: TermuxCommandActivity, mode: TermuxMode, command: String) {
        if (request != null) return
        if (!TermuxCommandPolicy.valid(command)) {
            mutableState.value = State.Failed(R.string.ms_termux_command_invalid)
            return
        }
        if (!available(activity)) {
            mutableState.value = State.Failed(R.string.ms_termux_unavailable)
            return
        }
        if (!authorized(activity)) {
            mutableState.value = State.Failed(R.string.ms_termux_permission)
            return
        }
        if (mode == TermuxMode.RISH && !shellAvailable()) {
            mutableState.value = State.Failed(R.string.ms_termux_rish_need_shell)
            return
        }

        val pending = Request(Uri.Builder().scheme("monetsu-termux-result").authority("command")
            .appendPath(UUID.randomUUID().toString()).build())
        request = pending
        mutableState.value = State.Running
        try {
            val plan = if (mode == TermuxMode.EXTERNAL) TermuxCommandPolicy.external(command)
            else withContext(Dispatchers.IO) {
                TermuxCommandPolicy.rish(command, assetDigest(activity, "rish"),
                    assetDigest(activity, "rish_monetsu.dex"), System.getenv())
            }
            if (request !== pending) return
            if (activity.isFinishing || !activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                finishFailure(pending, R.string.ms_termux_run_failed)
                return
            }
            // The user can revoke permission or restart the service while assets are checked.
            if (!authorized(activity)) {
                finishFailure(pending, R.string.ms_termux_permission)
                return
            }
            if (mode == TermuxMode.RISH && !shellAvailable()) {
                finishFailure(pending, R.string.ms_termux_rish_need_shell)
                return
            }
            val callbackIntent = Intent(activity, TermuxResultReceiver::class.java)
                .setAction(CALLBACK_ACTION).setData(pending.uri)
            // Termux needs fill-in result extras. Explicit non-exported component, immutable
            // routing fields, random URI, one-shot capability, and in-memory request matching.
            val callback = PendingIntent.getBroadcast(activity, 0, callbackIntent,
                PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_MUTABLE)
            pending.callback = callback
            val intent = Intent(TermuxCommandPolicy.ACTION).setComponent(termuxService)
                .putExtra(TermuxCommandPolicy.EXTRA_PATH, plan.executable)
                .putExtra(TermuxCommandPolicy.EXTRA_ARGUMENTS, plan.arguments.toTypedArray())
                .putExtra(TermuxCommandPolicy.EXTRA_WORKDIR, "~/")
                .putExtra(TermuxCommandPolicy.EXTRA_BACKGROUND, true)
                .putExtra(TermuxCommandPolicy.EXTRA_PENDING_INTENT, callback)
            // Call only while the Activity is foreground and after explicit user action.
            if (activity.startService(intent) == null) {
                finishFailure(pending, R.string.ms_termux_run_failed)
            }
        } catch (cancelled: CancellationException) {
            if (request === pending) abandon(clear = true)
            throw cancelled
        } catch (_: Exception) {
            finishFailure(pending, R.string.ms_termux_run_failed)
        }
    }

    fun abandon(clear: Boolean = false) {
        request?.callback?.cancel()
        request = null
        mutableState.value = if (clear) State.Idle else State.Abandoned
    }

    private fun finishFailure(pending: Request, @StringRes message: Int) {
        if (request !== pending) return
        pending.callback?.cancel()
        request = null
        mutableState.value = State.Failed(message)
    }

    fun receive(intent: Intent) {
        val pending = request ?: return
        if (intent.action != CALLBACK_ACTION || intent.data != pending.uri) return
        val result = runCatching {
            val bundle = requireNotNull(intent.getBundleExtra(TermuxCommandPolicy.RESULT_BUNDLE))
            parseResult(bundle)
        }.getOrNull()
        pending.callback?.cancel()
        request = null
        mutableState.value = if (result != null) State.Finished(result)
        else State.Failed(R.string.ms_termux_result_missing)
    }

    private fun parseResult(bundle: Bundle): Result {
        var truncated = false
        fun text(key: String): String {
            val value = bundle.getString(key).orEmpty()
            truncated = truncated || value.length > TermuxCommandPolicy.MAX_STREAM
            val original = bundle.getString("${key}_original_length")?.toLongOrNull()
            truncated = truncated || (original != null && original > value.length.toLong())
            return value.takeLast(TermuxCommandPolicy.MAX_STREAM)
        }
        val stdout = text("stdout")
        val stderr = text("stderr")
        val error = text("errmsg")
        val exit = if (bundle.containsKey("exitCode")) bundle.getInt("exitCode") else null
        val internal = if (bundle.containsKey("err")) bundle.getInt("err") else null
        return Result(stdout, stderr, exit, internal?.takeUnless { it == Activity.RESULT_OK }, error, truncated)
    }

    private fun assetDigest(context: Context, name: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        context.assets.open(name).use { input ->
            val bytes = ByteArray(8192)
            while (true) {
                val count = input.read(bytes)
                if (count < 0) break
                digest.update(bytes, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }
}

/** Not exported; callback capability only, no command parsing or execution here. */
class TermuxResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = TermuxCommandRunner.receive(intent)
}
