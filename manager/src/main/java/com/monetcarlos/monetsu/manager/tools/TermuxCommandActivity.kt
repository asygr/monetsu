package com.monetcarlos.monetsu.manager.tools

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.shell.ShellTutorialActivity
import io.github.neoruaa.glasmio.core.swipeBackExcluded
import kotlinx.coroutines.launch

/** Explicit bridge to the installed Termux app; does not host or install Termux. */
class TermuxCommandActivity : SubpageActivity() {
    private var installed by mutableStateOf(false)
    private var permitted by mutableStateOf(false)
    private var shellReady by mutableStateOf(false)

    private val requestTermuxPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            refresh()
            // A permission decision never runs a command automatically.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refresh()
        showSubpage { TermuxPage() }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onDestroy() {
        if (isFinishing) TermuxCommandRunner.abandon(clear = true)
        super.onDestroy()
    }

    private fun refresh() {
        installed = TermuxCommandRunner.available(this)
        permitted = TermuxCommandRunner.authorized(this)
        shellReady = TermuxCommandRunner.shellAvailable()
    }

    private fun openTermux() {
        val launched = runCatching {
            val intent = packageManager.getLaunchIntentForPackage(TermuxCommandPolicy.PACKAGE)
                ?: return@runCatching false
            startActivity(intent)
            true
        }.getOrDefault(false)
        if (!launched) Toast.makeText(this, R.string.ms_termux_unavailable, Toast.LENGTH_SHORT).show()
    }

    private fun openPermissionSettings() {
        runCatching {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }.onFailure {
            Toast.makeText(this, R.string.ms_termux_permission, Toast.LENGTH_SHORT).show()
        }
    }

    @Composable
    private fun TermuxPage() {
        var mode by remember {
            mutableStateOf(if (MonetSUSettings.getPreferences().getBoolean(TermuxCommandPolicy.DEFAULT_RISH_KEY, false))
                TermuxMode.RISH else TermuxMode.EXTERNAL)
        }
        var command by remember { mutableStateOf("") }
        val state by TermuxCommandRunner.state.collectAsState()
        val running = state is TermuxCommandRunner.State.Running
        val focus = LocalFocusManager.current

        Page(stringResource(R.string.ms_termux_title), ::returnToParent) {
            OptionNote(stringResource(R.string.ms_termux_external_notice))
            Block {
                Column(Modifier.padding(horizontal = ListRowInset, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Description(stringResource(R.string.ms_termux_setup))
                    if (!installed) {
                        Description(stringResource(R.string.ms_termux_unavailable))
                        Action(stringResource(R.string.ms_termux_install), Modifier.fillMaxWidth()) {
                            openWebLink(Uri.parse("https://github.com/termux/termux-app#installation"), "Termux")
                        }
                    } else {
                        Action(stringResource(R.string.ms_termux_open), Modifier.fillMaxWidth(), click = ::openTermux)
                        if (!permitted) {
                            Action(stringResource(R.string.ms_termux_permission), Modifier.fillMaxWidth()) {
                                requestTermuxPermission.launch(TermuxCommandPolicy.PERMISSION)
                            }
                        }
                    }
                    Action(stringResource(R.string.ms_termux_permission_settings), Modifier.fillMaxWidth(),
                        click = ::openPermissionSettings)
                }
            }

            SegmentedOptions(TermuxMode.entries, mode, { stringResource(it.label) }) {
                if (!running) {
                    mode = it
                    TermuxCommandRunner.abandon(clear = true)
                    refresh()
                }
            }

            if (mode == TermuxMode.RISH) {
                Block {
                    Column(Modifier.padding(horizontal = ListRowInset, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Description(stringResource(R.string.ms_termux_rish_setup))
                        if (!shellReady) Description(stringResource(R.string.ms_termux_rish_need_shell))
                        Action(stringResource(R.string.ms_termux_rish_export), Modifier.fillMaxWidth()) {
                            startActivity(Intent(this@TermuxCommandActivity, ShellTutorialActivity::class.java))
                        }
                    }
                }
            }

            Block {
                Column(Modifier.padding(horizontal = ListRowInset, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Label(stringResource(R.string.ms_tools_command), 16, weight = FontWeight.SemiBold)
                    InputFrame {
                        BasicTextField(
                            value = command,
                            onValueChange = {
                                if (!running) command = it.take(TermuxCommandPolicy.MAX_COMMAND)
                            },
                            readOnly = running,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp, max = 180.dp)
                                .padding(12.dp).swipeBackExcluded(),
                            cursorBrush = SolidColor(accent()),
                            textStyle = TextStyle(color = ink(), fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp, lineHeight = 19.sp),
                        )
                    }
                    if (running) {
                        Action(stringResource(R.string.ms_termux_stop_waiting), Modifier.fillMaxWidth()) {
                            TermuxCommandRunner.abandon()
                        }
                        Description(stringResource(R.string.ms_termux_wait_notice))
                    } else if (installed && permitted && (mode != TermuxMode.RISH || shellReady) &&
                        TermuxCommandPolicy.valid(command)) {
                        Action(stringResource(R.string.ms_tools_run), Modifier.fillMaxWidth(), primary = true) {
                            focus.clearFocus()
                            val selectedMode = mode
                            val submitted = command
                            // Use the app's existing optional sensitive-operation identity check.
                            this@TermuxCommandActivity.identity.run {
                                lifecycleScope.launch {
                                    TermuxCommandRunner.start(this@TermuxCommandActivity, selectedMode, submitted)
                                }
                            }
                        }
                    } else if (command.isNotBlank() && !TermuxCommandPolicy.valid(command)) {
                        Description(stringResource(R.string.ms_termux_command_invalid))
                    }
                }
            }

            Block {
                Column(Modifier.padding(horizontal = ListRowInset, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Label(stringResource(R.string.ms_tools_output), 16, weight = FontWeight.SemiBold)
                    when (val current = state) {
                        TermuxCommandRunner.State.Idle -> Description(stringResource(R.string.ms_termux_output_empty))
                        TermuxCommandRunner.State.Running -> Description(stringResource(R.string.ms_tools_running))
                        TermuxCommandRunner.State.Abandoned -> Description(stringResource(R.string.ms_termux_wait_notice))
                        is TermuxCommandRunner.State.Failed -> Description(stringResource(current.message))
                        is TermuxCommandRunner.State.Finished -> TermuxOutput(current.result)
                    }
                }
            }
        }
    }

    @Composable
    private fun TermuxOutput(result: TermuxCommandRunner.Result) {
        if (result.stdout.isNotEmpty()) {
            Label(stringResource(R.string.ms_termux_stdout), 14, weight = FontWeight.SemiBold)
            OutputText(result.stdout)
        }
        if (result.stderr.isNotEmpty()) {
            Label(stringResource(R.string.ms_termux_stderr), 14, weight = FontWeight.SemiBold)
            OutputText(result.stderr)
        }
        result.exitCode?.let { Description(stringResource(R.string.ms_tools_exit, it)) }
        result.errorCode?.let { Description(stringResource(R.string.ms_termux_error_code, it)) }
        if (result.error.isNotEmpty()) OutputText(result.error)
        if (result.stdout.isEmpty() && result.stderr.isEmpty() && result.error.isEmpty()) {
            Description(stringResource(R.string.ms_termux_output_empty))
        }
        if (result.truncated) Description(stringResource(R.string.ms_tools_truncated))
        if (result.stdout.isNotEmpty() || result.stderr.isNotEmpty() || result.error.isNotEmpty()) {
            Action(stringResource(R.string.ms_tools_copy), Modifier.fillMaxWidth()) {
                val contents = listOf(result.stdout, result.stderr, result.error)
                    .filter { it.isNotEmpty() }.joinToString("\n")
                val clip = ClipData.newPlainText(getString(R.string.ms_termux_title), contents)
                if (Build.VERSION.SDK_INT >= 33) {
                    clip.description.extras = PersistableBundle().apply {
                        putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                    }
                }
                getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
            }
        }
    }

    @Composable
    private fun OutputText(value: String) {
        BasicText(value, Modifier.fillMaxWidth().heightIn(max = 240.dp)
            .background(canvasColor(), RoundedCornerShape(12.dp))
            .verticalScroll(rememberScrollState()).padding(10.dp),
            style = TextStyle(color = ink(), fontSize = 13.sp, lineHeight = 18.sp,
                fontFamily = FontFamily.Monospace))
    }
}
