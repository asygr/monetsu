package com.monetcarlos.monetsu.manager.lsposed

import android.content.Intent
import android.os.Bundle
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.monetcarlos.monetsu.MonetSU
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.starter.StarterActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** User-facing optional guide. Opening this page or loading a module never starts the service. */
class LsposedStartupActivity : SubpageActivity() {
    private var status by mutableStateOf(LsposedStartupPolicy.Status.UNAVAILABLE)
    private var enabled by mutableStateOf(false)
    private var busy by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enabled = LsposedStartupGate.optedIn()
        showSubpage {
            Page(stringResource(R.string.ms_lsposed_start_title), ::returnToParent) {
                Block {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Description(stringResource(R.string.ms_lsposed_start_hint))
                        Description(stringResource(R.string.ms_lsposed_setup_guide))
                        Description(stringResource(when (status) {
                            LsposedStartupPolicy.Status.UNAVAILABLE -> R.string.ms_lsposed_unavailable
                            LsposedStartupPolicy.Status.MISSING -> R.string.ms_lsposed_missing
                            LsposedStartupPolicy.Status.MISMATCHED -> R.string.ms_lsposed_mismatch
                            LsposedStartupPolicy.Status.NOT_LOADED -> R.string.ms_lsposed_not_loaded
                            LsposedStartupPolicy.Status.READY -> R.string.ms_lsposed_loaded
                        }))
                    }
                }
                if (status == LsposedStartupPolicy.Status.READY || enabled) {
                    Block {
                        PreferenceSwitch(R.string.ms_lsposed_opt_in, R.string.ms_lsposed_opt_in_hint, enabled) { requested ->
                            if (!requested || status == LsposedStartupPolicy.Status.READY) {
                                MonetSUSettings.getPreferences().edit()
                                    .putBoolean(LsposedStartupPolicy.ENABLED, requested).apply()
                                enabled = requested
                            }
                        }
                    }
                }
                if (LsposedStartupPolicy.allowed(status, enabled, requestedExplicitly = true) && !busy) {
                    Block {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (runCatching { MonetSU.pingBinder() }.getOrDefault(false)) {
                                Description(stringResource(R.string.ms_running))
                            } else {
                                Action(stringResource(R.string.ms_continue_start), Modifier.fillMaxWidth(), primary = true) {
                                    busy = true
                                    lifecycleScope.launch {
                                        val ready = withContext(Dispatchers.IO) {
                                            LsposedStartupGate.allowed(this@LsposedStartupActivity, requestedExplicitly = true) &&
                                                !MonetSU.pingBinder()
                                        }
                                        busy = false
                                        if (ready) {
                                            identity.run {
                                                startActivity(Intent(this@LsposedStartupActivity, StarterActivity::class.java)
                                                    .putExtra(StarterActivity.EXTRA_IS_ROOT, true)
                                                    .putExtra(StarterActivity.EXTRA_LSPOSED, true))
                                            }
                                        } else refreshState()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun refreshState() {
        enabled = LsposedStartupGate.optedIn()
        lifecycleScope.launch {
            status = withContext(Dispatchers.IO) { LsposedStartupGate.status(this@LsposedStartupActivity) }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshState()
    }
}
