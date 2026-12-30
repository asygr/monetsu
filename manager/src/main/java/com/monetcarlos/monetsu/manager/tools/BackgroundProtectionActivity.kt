package com.monetcarlos.monetsu.manager.tools

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.R

/** Only user-visible system settings; never silently change other apps' power policies. */
class BackgroundProtectionActivity : SubpageActivity() {
    private data class App(val name: String, val packageName: String, val exempt: Boolean?)
    private var installed by mutableStateOf(emptyList<App>())
    private var ownExempt by mutableStateOf<Boolean?>(null)
    private val companions = listOf(
        "Termux" to "com.termux", "Termux:API" to "com.termux.api",
        "Termux:Boot" to "com.termux.boot", "Termux:Widget" to "com.termux.widget",
        "Termux:Tasker" to "com.termux.tasker", "Termux:Float" to "com.termux.float"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSubpage {
            Page(stringResource(R.string.ms_background_protection_title), ::returnToParent) {
                Block {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Description(stringResource(R.string.ms_background_protection_hint))
                        Description(stringResource(R.string.ms_background_power_note))
                    }
                }
                Block {
                    Line(stringResource(R.string.app_name), status(ownExempt)) {
                        appInfo(packageName)
                    }
                    Rule()
                    Line(stringResource(R.string.ms_oem_autostart), stringResource(R.string.ms_oem_autostart_hint)) {
                        if (!OemStartupNavigation.openVendorSettings(this@BackgroundProtectionActivity)) {
                            startActivity(Intent(this@BackgroundProtectionActivity, OemStartupGuideActivity::class.java))
                        }
                    }
                    Rule()
                    Line(stringResource(R.string.ms_battery_exemption)) {
                        if (!open(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))) appInfo(packageName)
                    }
                }
                Block {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Label(stringResource(R.string.ms_termux_power_title), 19)
                        Description(stringResource(R.string.ms_termux_power_hint))
                        if (installed.isEmpty()) Description(stringResource(R.string.ms_termux_power_none))
                    }
                    installed.forEachIndexed { index, app ->
                        if (index > 0) Rule()
                        Line(app.name, status(app.exempt)) { appInfo(app.packageName) }
                    }
                }
                Block {
                    Line(stringResource(R.string.ms_phantom_title), stringResource(R.string.ms_phantom_hint)) {
                        if (!open(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)))
                            Toast.makeText(this@BackgroundProtectionActivity, R.string.ms_system_settings_unavailable, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    @Composable private fun status(exempt: Boolean?): String = stringResource(when (exempt) {
        true -> R.string.ms_battery_exempted
        false -> R.string.ms_battery_not_exempt
        null -> R.string.ms_debug_unknown
    })

    override fun onResume() {
        super.onResume()
        val power = getSystemService(PowerManager::class.java)
        fun exempt(pkg: String) = runCatching { power.isIgnoringBatteryOptimizations(pkg) }.getOrNull()
        ownExempt = exempt(packageName)
        installed = companions.mapNotNull { (name, pkg) ->
            try {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(pkg, 0)
                App(name, pkg, exempt(pkg))
            } catch (_: PackageManager.NameNotFoundException) {
                null
            } catch (_: SecurityException) {
                null
            }
        }
    }

    private fun open(intent: Intent) = OemStartupNavigation.openSystemSettings(this, intent)
    private fun appInfo(pkg: String) {
        if (!open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", pkg, null))))
            Toast.makeText(this, R.string.ms_system_settings_unavailable, Toast.LENGTH_SHORT).show()
    }
}
