package com.monetcarlos.monetsu.manager.tools

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.BuildConfig
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.tools.SystemInformationPolicy.State
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/** Local, read-only system information. No privileged service, shell, or network is used. */
class SystemInformationActivity : SubpageActivity() {
    private data class Probe(val value: String? = null, val denied: Boolean = false)
    private data class Snapshot(
        val kernel: Probe,
        val selinux: State,
        val seccomp: State,
    )

    private var snapshot by mutableStateOf<Snapshot?>(null)
    private var refreshing by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSubpage {
            Page(stringResource(R.string.ms_system_information_title), ::returnToParent) {
                OptionNote(stringResource(R.string.ms_system_information_intro))
                val info = snapshot
                if (info != null) {
                    Block {
                        rows(info).forEachIndexed { index, (title, value) ->
                            if (index > 0) Rule()
                            // Detail text has no line limit; long fingerprints wrap on narrow screens.
                            Line(stringResource(title), value)
                        }
                    }
                }
                if (refreshing) OptionNote(stringResource(R.string.ms_log_loading))
                Action(stringResource(R.string.ms_refresh), Modifier.fillMaxWidth()) { refresh() }
                if (info != null && !refreshing) {
                    Action(stringResource(R.string.ms_system_information_copy), Modifier.fillMaxWidth(), primary = true) {
                        copy(info)
                    }
                }
            }
        }
        refresh()
    }

    private fun refresh() {
        if (refreshing) return
        refreshing = true
        lifecycleScope.launch {
            try {
                snapshot = withContext(Dispatchers.IO) { readSnapshot() }
            } finally {
                refreshing = false
            }
        }
    }

    private fun readSnapshot(): Snapshot {
        val kernel = probe { Os.uname().release }
        val enforce = probe { readBounded("/sys/fs/selinux/enforce") }
        val processStatus = probe { readBounded("/proc/self/status") }
        return Snapshot(
            kernel,
            if (enforce.denied) State.DENIED else SystemInformationPolicy.selinux(enforce.value),
            if (processStatus.denied) State.DENIED else SystemInformationPolicy.seccomp(processStatus.value),
        )
    }

    private fun probe(read: () -> String?): Probe = try {
        Probe(read())
    } catch (_: SecurityException) {
        Probe(denied = true)
    } catch (error: ErrnoException) {
        Probe(denied = error.errno == OsConstants.EACCES || error.errno == OsConstants.EPERM)
    } catch (_: Exception) {
        Probe()
    }

    private fun readBounded(path: String): String? {
        val descriptor = Os.open(path, OsConstants.O_RDONLY or OsConstants.O_CLOEXEC, 0)
        try {
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(1024)
            while (output.size() < 32 * 1024) {
                val count = Os.read(descriptor, buffer, 0, minOf(buffer.size, 32 * 1024 - output.size()))
                if (count == 0) return output.toString(Charsets.UTF_8.name())
                if (count < 0) return null
                output.write(buffer, 0, count)
            }
            // Never interpret potentially partial process status.
            return null
        } finally {
            Os.close(descriptor)
        }
    }

    private fun display(raw: String?): String = SystemInformationPolicy.visibleValue(raw)
        ?: getString(R.string.ms_system_information_unknown)

    private fun display(probe: Probe): String = if (probe.denied) {
        getString(R.string.ms_system_information_denied)
    } else display(probe.value)

    @StringRes
    private fun statusLabel(state: State): Int = when (state) {
        State.ENFORCING -> R.string.ms_system_information_enforcing
        State.PERMISSIVE -> R.string.ms_system_information_permissive
        State.DISABLED -> R.string.ms_system_information_disabled
        State.STRICT -> R.string.ms_system_information_strict
        State.FILTER -> R.string.ms_system_information_filter
        State.UNKNOWN -> R.string.ms_system_information_unknown
        State.DENIED -> R.string.ms_system_information_denied
    }

    private fun rows(info: Snapshot): List<Pair<Int, String>> = listOf(
        R.string.ms_system_information_manager to display(BuildConfig.VERSION_NAME),
        R.string.ms_system_information_android to getString(R.string.ms_system_information_android_value,
            display(Build.VERSION.RELEASE), Build.VERSION.SDK_INT),
        R.string.ms_system_information_kernel to display(info.kernel),
        R.string.ms_system_information_manufacturer to display(Build.MANUFACTURER),
        R.string.ms_system_information_model to display(Build.MODEL),
        R.string.ms_system_information_fingerprint to display(Build.FINGERPRINT),
        R.string.ms_system_information_selinux to getString(statusLabel(info.selinux)),
        R.string.ms_system_information_seccomp to getString(statusLabel(info.seccomp)),
    )

    private fun copy(info: Snapshot) {
        // Export only the displayed fields. Never capture a raw /proc status dump.
        val report = buildString {
            appendLine(getString(R.string.ms_system_information_title))
            rows(info).forEach { (label, value) ->
                appendLine("${getString(label)}: $value")
            }
        }.trimEnd()
        val copied = runCatching {
            val clip = ClipData.newPlainText(getString(R.string.ms_system_information_title), report)
            if (Build.VERSION.SDK_INT >= 33) {
                clip.description.extras = PersistableBundle().apply {
                    putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                }
            }
            getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
        }.isSuccess
        Toast.makeText(this, if (copied) R.string.ms_system_information_copied
            else R.string.ms_system_information_copy_failed, Toast.LENGTH_SHORT).show()
    }
}
