package com.monetcarlos.monetsu.manager.tools

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.os.Parcel
import android.os.ParcelFileDescriptor
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.MonetSUApiConstants
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.utils.UserHandleCompat
import com.monetcarlos.monetsu.server.ServerConstants
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.shizuku.server.IShizukuService
import java.io.File

class SystemToolsActivity : SubpageActivity() {
    private enum class Activation(val title: String, val pkg: String, val permission: String? = null) {
        SCENE("Scene", "com.omarea.vtools"),
        BATTERY_GURU("Battery Guru", "com.paget96.batteryguru", "android.permission.DUMP"),
        TASKER("Tasker", "net.dinglisch.android.taskerm", "android.permission.WRITE_SECURE_SETTINGS"),
        ICE_BOX("Ice Box", "com.catchingnow.icebox");
    }

    private data class Downgrade(val file: File, val pkg: String, val old: Long, val current: Long)
    private var pending by mutableStateOf<Downgrade?>(null)
    private enum class ChargingGuide { BYPASS, LIMIT }
    private var chargingGuide by mutableStateOf<ChargingGuide?>(null)
    private var activation by mutableStateOf<Activation?>(null)
    private var busy by mutableStateOf(false)
    private var output by mutableStateOf("")
    @get:StringRes private var message by mutableIntStateOf(0)

    private val picker = registerForActivityResult(OpenDocument()) { uri ->
        if (uri != null) execute { prepareApk(uri) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSubpage {
            ShakeGuide(lifecycle, R.string.ms_system_tools, R.string.ms_system_tools_hint)
            Page(stringResource(R.string.ms_system_tools), ::returnToParent) {
                if (busy) Description(stringResource(R.string.ms_tools_running))
                if (message != 0) Description(stringResource(message))
                if (output.isNotBlank()) Label(output, 13, muted())
                Block {
                    Line(stringResource(R.string.ms_downgrade), stringResource(R.string.ms_downgrade_hint)) {
                        if (!busy) picker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream"))
                    }
                    Rule()
                    Line(stringResource(R.string.ms_battery_settings)) {
                        openBatterySettings()
                    }
                }
                Label(stringResource(R.string.ms_tools_activation), 18, weight = FontWeight.SemiBold)
                Block {
                    Activation.entries.forEachIndexed { index, option ->
                        if (index > 0) Rule()
                        Line(option.title, option.pkg) { if (!busy) activation = option }
                    }
                }
                Block {
                    Line(stringResource(R.string.ms_power_tools), stringResource(R.string.ms_power_tools_hint)) {
                        if (!busy) startActivity(Intent(this@SystemToolsActivity, PowerToolsActivity::class.java))
                    }
                }
                Block {
                    Line(stringResource(R.string.ms_charge_bypass),
                        stringResource(R.string.ms_charge_bypass_hint)) {
                        if (!busy) chargingGuide = ChargingGuide.BYPASS
                    }
                    Rule()
                    Line(stringResource(R.string.ms_charge_limit),
                        stringResource(R.string.ms_charge_limit_hint)) {
                        if (!busy) chargingGuide = ChargingGuide.LIMIT
                    }
                }
            }
            chargingGuide?.let { kind ->
                val isBypass = kind == ChargingGuide.BYPASS
                Confirmation(stringResource(if (isBypass) R.string.ms_charge_bypass else R.string.ms_charge_limit),
                    { chargingGuide = null }) {
                    OptionNote(stringResource(R.string.ms_charge_native_only))
                    val vendor = ChargingGuidePolicy.vendor(Build.MANUFACTURER, Build.BRAND)
                    Description(stringResource(if (isBypass) when (vendor) {
                        ChargingGuidePolicy.Vendor.VIVO -> R.string.ms_charge_bypass_vivo
                        ChargingGuidePolicy.Vendor.SAMSUNG -> R.string.ms_charge_bypass_samsung
                        else -> R.string.ms_charge_bypass_other
                    } else when (vendor) {
                        ChargingGuidePolicy.Vendor.SAMSUNG -> R.string.ms_charge_limit_samsung
                        ChargingGuidePolicy.Vendor.PIXEL -> R.string.ms_charge_limit_pixel
                        else -> R.string.ms_charge_limit_other
                    }))
                    if (!isBypass) Action(stringResource(R.string.ms_battery_settings),
                        Modifier.fillMaxWidth(), primary = true) {
                        chargingGuide = null
                        openBatterySettings()
                    }
                }
            }
            pending?.let { apk ->
                Confirmation(stringResource(R.string.ms_downgrade), {
                    if (!busy) { pending = null; apk.file.delete() }
                }) {
                    Label(apk.pkg, 15, weight = FontWeight.Medium)
                    Description(stringResource(R.string.ms_downgrade_versions, apk.current, apk.old))
                    Description(stringResource(R.string.ms_downgrade_confirm))
                    Action(stringResource(R.string.ms_downgrade), Modifier.fillMaxWidth(), danger = true) {
                        identity.run {
                            pending = null
                            execute {
                                try { installDowngrade(apk) } finally { apk.file.delete() }
                            }
                        }
                    }
                }
            }
            activation?.let { option ->
                Confirmation(option.title, { activation = null }) {
                    Label(option.permission ?: option.pkg, 14, muted())
                    if (option == Activation.ICE_BOX) Description(stringResource(R.string.ms_ice_box_hint))
                    Action(stringResource(R.string.ms_start), Modifier.fillMaxWidth(), primary = true) {
                        identity.run {
                            activation = null
                            execute {
                                withContext(Dispatchers.IO) { activate(option) }
                                message = R.string.ms_tools_activation_complete
                            }
                        }
                    }
                }
            }

        }
    }

    private fun openBatterySettings() {
        // Public settings intents only. The OS remains the sole charging
        // controller; no hidden vendor components, writes, or fake battery state.
        for (action in listOf(Intent.ACTION_POWER_USAGE_SUMMARY, Settings.ACTION_BATTERY_SAVER_SETTINGS,
            Settings.ACTION_SETTINGS)) {
            if (runCatching { startActivity(Intent(action)) }.isSuccess) return
        }
        message = R.string.ms_system_settings_unavailable
    }

    @Composable
    private fun Confirmation(title: String, close: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
        AnimatedGlassDialog(onDismissRequest = close) { entrance, closeDialog ->
            GlassDialogPanel(Modifier.dialogEntrance(entrance)) {
                FixedDialogLayout(
                    padding = 20.dp, spacing = 12.dp,
                    header = {
                        Label(title, 21, weight = FontWeight.Bold)
                    },
                    footer = {
                        DismissAction(click = closeDialog)
                    },
                ) {
                    content()
                }
            }
        }
    }

    private fun execute(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        output = ""
        message = 0
        lifecycleScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: ToolError) {
                message = failure.text
                output = failure.details
            } catch (_: Exception) {
                message = R.string.ms_tools_run_failed
            } finally {
                busy = false
            }
        }
    }

    private fun service(): IShizukuService {
        val binder = MonetSU.getBinder()?.takeIf { it.isBinderAlive }
            ?: throw ToolError(R.string.ms_tools_need_adb)
        return IShizukuService.Stub.asInterface(binder)
    }

    private suspend fun runCommand(command: String, allowRoot: Boolean = false) {
        val result = runShell(service(), command, allowRoot)
        if (result.exitCode != 0) throw ToolError(R.string.ms_tools_run_failed, result.output.take(2500))
    }

    private suspend fun activate(option: Activation) {
        val pkg = option.pkg
        val installed = try { packageManager.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS) }
        catch (_: PackageManager.NameNotFoundException) { throw ToolError(R.string.ms_adb_activation_not_installed) }
        when (option) {
            Activation.SCENE -> {
                val request = Parcel.obtain()
                val reply = Parcel.obtain()
                try {
                    request.writeInterfaceToken(MonetSUApiConstants.BINDER_DESCRIPTOR)
                    request.writeString(pkg)
                    check(service().asBinder().transact(ServerConstants.BINDER_TRANSACTION_START_ADB_APP, request, reply, 0))
                    reply.readException()
                    when (reply.readString()) {
                        "STARTED" -> Unit
                        "NEEDS_ADB" -> throw ToolError(R.string.ms_adb_activation_needs_shell)
                        "UNSUPPORTED" -> throw ToolError(R.string.ms_adb_activation_unsupported)
                        else -> throw ToolError(R.string.ms_adb_activation_failed)
                    }
                } finally {
                    request.recycle()
                    reply.recycle()
                }
            }
            Activation.ICE_BOX -> {
                if (UserHandleCompat.myUserId() != 0) throw ToolError(R.string.ms_adb_activation_unsupported)
                runCommand("/system/bin/sh /sdcard/Android/data/com.catchingnow.icebox/files/start.sh")
            }
            else -> {
                val permission = checkNotNull(option.permission)
                if (installed.requestedPermissions?.contains(permission) != true) {
                    throw ToolError(R.string.ms_adb_activation_unsupported)
                }
                if (packageManager.checkPermission(permission, pkg) != PackageManager.PERMISSION_GRANTED) {
                    runCommand("/system/bin/pm grant --user ${UserHandleCompat.myUserId()} $pkg $permission", allowRoot = true)
                }
                if (packageManager.checkPermission(permission, pkg) != PackageManager.PERMISSION_GRANTED) {
                    throw ToolError(R.string.ms_permission_update_failed)
                }
            }
        }
    }

    private suspend fun prepareApk(uri: Uri) {
        pending = withContext(Dispatchers.IO) {
            val stage = File.createTempFile("downgrade-", ".apk", cacheDir)
            try {
                checkNotNull(contentResolver.openInputStream(uri)).use { input ->
                    stage.outputStream().use { file ->
                        val buffer = ByteArray(64 * 1024)
                        var total = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            total += read
                            if (total > 512L * 1024 * 1024) throw ToolError(R.string.ms_downgrade_invalid)
                            file.write(buffer, 0, read)
                        }
                    }
                }
                val flags = PackageManager.GET_SIGNING_CERTIFICATES
                val archive = packageManager.getPackageArchiveInfo(stage.path, flags)
                    ?: throw ToolError(R.string.ms_downgrade_invalid)
                val installed = try { packageManager.getPackageInfo(archive.packageName, flags) }
                    catch (_: PackageManager.NameNotFoundException) { throw ToolError(R.string.ms_downgrade_invalid) }
                val signers = archive.signingInfo?.apkContentsSigners?.toSet()
                if (archive.packageName == packageName || archive.longVersionCode >= installed.longVersionCode ||
                    signers.isNullOrEmpty() || signers != installed.signingInfo?.apkContentsSigners?.toSet()
                ) throw ToolError(R.string.ms_downgrade_invalid)
                Downgrade(stage, installed.packageName, archive.longVersionCode, installed.longVersionCode)
            } catch (e: Exception) {
                stage.delete()
                throw e
            }
        }
    }

    private suspend fun installDowngrade(apk: Downgrade) = withContext(Dispatchers.IO) {
        if (packageManager.getPackageInfo(apk.pkg, 0).longVersionCode != apk.current) {
            throw ToolError(R.string.ms_downgrade_invalid)
        }
        val server = service()
        check(server.uid == SHELL_UID || server.uid == 0)
        val stagingCommand = """
            exec 2>&1
            umask 077
            directory=${'$'}(/system/bin/mktemp -d /data/local/tmp/monetsu-downgrade.XXXXXX) || exit 1
            staged="${'$'}directory/base.apk"
            trap '/system/bin/rm -f "${'$'}staged"; /system/bin/rmdir "${'$'}directory"' EXIT
            /system/bin/cat > "${'$'}staged" || exit 1
            [ "${'$'}(/system/bin/stat -c %s "${'$'}staged")" = "${'$'}1" ] || exit 1
            /system/bin/pm install -r -d --user "${'$'}2" "${'$'}staged"
        """.trimIndent()
        val process = server.newProcess(arrayOf("/system/bin/sh", "-c", stagingCommand, "monetsu-downgrade",
            apk.file.length().toString(), UserHandleCompat.myUserId().toString()), null, null)
        try {
            val stdin = ParcelFileDescriptor.AutoCloseOutputStream(process.outputStream)
            try { stdin.use { target -> apk.file.inputStream().use { it.copyTo(target) } } }
            catch (_: java.io.IOException) { /* PackageManager can close stdin when rejecting a session. */ }
            if (!process.waitForTimeout(90, "SECONDS")) throw ToolError(R.string.ms_tools_run_failed)
            ParcelFileDescriptor.AutoCloseInputStream(process.inputStream).use { input ->
                val result = input.bufferedReader().readText().take(2500)
                if (process.exitValue() != 0 || packageManager.getPackageInfo(apk.pkg, 0).longVersionCode != apk.old) {
                    throw ToolError(R.string.ms_tools_run_failed, result)
                }
            }
            message = R.string.ms_downgrade_complete
        } finally {
            runCatching { process.destroy() }
        }
    }

    override fun onDestroy() {
        pending?.file?.delete()
        super.onDestroy()
    }

    private class ToolError(@param:StringRes val text: Int, val details: String = "") : Exception()
}
