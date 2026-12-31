package com.monetcarlos.monetsu.manager.accessibility

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.database.ContentObserver
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.R

class AccessibilityManagerActivity : SubpageActivity() {
    private data class Service(
        val name: String,
        val appLabel: String,
        val component: ComponentName,
        val granted: Boolean,
        val reportedActive: Boolean,
        val app: ApplicationInfo,
        val identity: String?,
    )
    private var services by mutableStateOf<List<Service>>(emptyList())
    private var locked by mutableStateOf(emptySet<String>())
    private var keepalive by mutableStateOf(false)
    private var boot by mutableStateOf(false)
    private var notificationAllowed by mutableStateOf(false)
    private var pendingEnable by mutableStateOf<Service?>(null)
    private var readableGrantState by mutableStateOf(false)
    private val handler = Handler(Looper.getMainLooper())
    private val manager by lazy { getSystemService(AccessibilityManager::class.java) }
    private val observer = object : ContentObserver(handler) {
        override fun onChange(selfChange: Boolean) { refresh() }
    }
    private val stateListener by lazy {
        AccessibilityManager.AccessibilityServicesStateChangeListener { refresh() }
    }
    private val poll = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, 5_000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSubpage {
            var query by rememberSaveable { mutableStateOf("") }
            val visible = remember(services, query, locked) {
                val term = query.trim()
                services.filter { service ->
                    service.name.contains(term, ignoreCase = true) ||
                        service.appLabel.contains(term, ignoreCase = true) ||
                        service.component.flattenToString().contains(term, ignoreCase = true)
                }.sortedByDescending { it.component.flattenToString() in locked }
            }
            val searching = rememberSaveable { mutableStateOf(query.isNotEmpty()) }
            val pageScroll = rememberScrollState()
            val searchScroll = rememberScrollState()
            LaunchedEffect(query, searching.value) {
                if (searching.value) searchScroll.scrollTo(0)
            }
            ScrollViewport(scroll = if (searching.value) searchScroll else pageScroll, header = {
                SearchPageTitle(stringResource(R.string.ms_accessibility_manager), ::returnToParent,
                    searching, query, { query = it }, R.string.ms_accessibility_search)
            }) { top, bottom ->
                Column(
                    Modifier.fillMaxSize().verticalScroll(if (searching.value) searchScroll else pageScroll)
                        .padding(start = 18.dp, top = top, end = 18.dp, bottom = bottom),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (!searching.value) {
                        OptionNote(stringResource(R.string.ms_access_watch_hint))
                        Block {
                            Column(Modifier.padding(horizontal = ListRowInset, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Label(stringResource(R.string.ms_access_watch), 18, weight = FontWeight.SemiBold)
                                        Description(stringResource(when {
                                            !AccessibilityWatchService.running.value -> R.string.ms_access_watch_inactive
                                            locked.isEmpty() -> R.string.ms_access_watch_waiting
                                            else -> R.string.ms_access_watch_active
                                        }))
                                    }
                                    Switch(keepalive, stringResource(R.string.ms_access_watch), optimistic = false) { value ->
                                        val change = {
                                            AccessibilityWatch.setEnabled(value)
                                            keepalive = value
                                            AccessibilityWatch.syncFromForeground(this@AccessibilityManagerActivity)
                                            refresh()
                                        }
                                        if (value) identity.run(action = change) else change()
                                    }
                                }
                                Rule()
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Label(stringResource(R.string.ms_access_watch_boot), 17, weight = FontWeight.Medium)
                                        Description(stringResource(R.string.ms_access_watch_boot_hint))
                                    }
                                    Switch(boot, stringResource(R.string.ms_access_watch_boot), optimistic = false) { value ->
                                        val change = {
                                            AccessibilityWatch.setOnBoot(value)
                                            boot = value
                                        }
                                        if (value) identity.run(action = change) else change()
                                    }
                                }
                                val missing = services.count { it.component.flattenToString() in locked && !it.reportedActive }
                                Description(stringResource(R.string.ms_access_watch_counts, locked.size, missing))
                                if (!notificationAllowed) {
                                    Description(stringResource(R.string.ms_access_watch_notice_required))
                                    Action(stringResource(R.string.ms_notification_settings), Modifier.fillMaxWidth()) {
                                        runCatching { startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)) }
                                    }
                                }
                            }
                        }
                        OptionNote(stringResource(R.string.ms_access_watch_switch_hint))
                        Action(stringResource(R.string.ms_accessibility_settings), Modifier.fillMaxWidth(), primary = true) {
                            openAccessibilitySettings()
                        }
                    }
                    Label(stringResource(R.string.ms_accessibility_count, visible.size), 18)
                    if (services.isEmpty()) Description(stringResource(R.string.ms_accessibility_empty))
                    else if (visible.isEmpty()) Description(stringResource(R.string.ms_accessibility_search_empty))
                    if (visible.isNotEmpty()) Block {
                        visible.forEachIndexed { index, service ->
                            if (index > 0) Rule()
                            val key = service.component.flattenToString()
                            val selected = key in locked
                            val state = stringResource(when {
                                !readableGrantState -> R.string.ms_access_watch_unknown
                                !service.granted -> R.string.ms_accessibility_disabled
                                service.reportedActive -> R.string.ms_access_watch_reported
                                else -> R.string.ms_access_watch_missing
                            })
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Match the application authorization row: the
                                // icon and labels share one rounded press target,
                                // while the lock and switch remain independent.
                                Row(
                                    Modifier.weight(1f).clip(optionShape)
                                        .clickable { openAccessibilitySettings(service.component) },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppRowIcon(service.app, accent())
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Label(service.name, 16, weight = FontWeight.Medium)
                                        Description(state)
                                        Label(service.component.flattenToShortString(), 12, muted())
                                    }
                                }
                                if (service.granted && readableGrantState) {
                                    val lockLabel = stringResource(if (selected) R.string.ms_access_watch_unlock else R.string.ms_access_watch_lock, service.name)
                                    PageHeaderIconButton(lockLabel, if (selected) "lock" else "unlock", onClick = {
                                        if (selected) {
                                            if (!AccessibilityWatch.unlock(key))
                                                Toast.makeText(this@AccessibilityManagerActivity, R.string.ms_permission_update_failed, Toast.LENGTH_SHORT).show()
                                            afterSelection()
                                        } else identity.run {
                                            if (!AccessibilityWatch.lock(this@AccessibilityManagerActivity, key))
                                                Toast.makeText(this@AccessibilityManagerActivity, R.string.ms_permission_update_failed, Toast.LENGTH_SHORT).show()
                                            afterSelection()
                                        }
                                    })
                                }
                                Switch(service.granted, service.name, optimistic = false) { value ->
                                    if (!value) {
                                        AccessibilityWatch.unlock(key)
                                        applyGrant(service, false)
                                        afterSelection()
                                    } else if (readableGrantState) {
                                        pendingEnable = service
                                    } else {
                                        showGrantResult(AccessibilityWatch.GrantResult.FAILED)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            pendingEnable?.let { service ->
                AnimatedGlassDialog(onDismissRequest = { pendingEnable = null }) { entrance, closeDialog ->
                    GlassDialogPanel(Modifier.dialogEntrance(entrance)) {
                        FixedDialogLayout(
                            padding = 20.dp, spacing = 12.dp,
                            header = {
                                Label(service.name, 20, weight = FontWeight.Bold)
                            },
                            footer = {
                                Action(stringResource(R.string.ms_continue_start), Modifier.fillMaxWidth(), primary = true) {
                                    identity.run {
                                        pendingEnable = null
                                        applyGrant(service, true)
                                        refresh()
                                    }
                                }
                                DismissAction(click = closeDialog)
                            },
                        ) {
                            Description(stringResource(R.string.ms_access_watch_enable_confirm))
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        runCatching {
            contentResolver.registerContentObserver(Settings.Secure.getUriFor(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES), false, observer)
            contentResolver.registerContentObserver(Settings.Secure.getUriFor(Settings.Secure.ACCESSIBILITY_ENABLED), false, observer)
        }
        if (Build.VERSION.SDK_INT >= 33) manager.addAccessibilityServicesStateChangeListener(mainExecutor, stateListener)
        refresh()
        if (keepalive) AccessibilityWatch.syncFromForeground(this)
        handler.postDelayed(poll, 5_000)
    }

    override fun onPause() {
        handler.removeCallbacks(poll)
        runCatching { contentResolver.unregisterContentObserver(observer) }
        if (Build.VERSION.SDK_INT >= 33) manager.removeAccessibilityServicesStateChangeListener(stateListener)
        super.onPause()
    }

    private fun showGrantResult(result: AccessibilityWatch.GrantResult) {
        if (result == AccessibilityWatch.GrantResult.SUCCESS) return
        val message = when (result) {
            AccessibilityWatch.GrantResult.MISSING_PERMISSION -> R.string.ms_access_watch_permission_needed
            AccessibilityWatch.GrantResult.RESTRICTED -> R.string.ms_access_watch_policy_blocked
            AccessibilityWatch.GrantResult.CHANGED -> R.string.ms_access_watch_identity_changed
            else -> R.string.ms_permission_update_failed
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun applyGrant(service: Service, enable: Boolean) {
        if (!readableGrantState) showGrantResult(AccessibilityWatch.GrantResult.FAILED)
        else showGrantResult(AccessibilityWatch.changeGrant(this, service.component, enable, service.identity))
    }

    private fun afterSelection() {
        refresh()
        if (keepalive) AccessibilityWatch.syncFromForeground(this)
    }

    private fun refresh() {
        val grants = AccessibilityWatch.granted(this)
        readableGrantState = grants != null
        val reported = AccessibilityWatch.reported(this)
        locked = AccessibilityWatch.verifiedLocks(this)
        keepalive = AccessibilityWatch.enabled()
        boot = AccessibilityWatch.onBoot()
        notificationAllowed = AccessibilityWatch.canNotify(this)
        services = manager.installedAccessibilityServiceList.orEmpty().mapNotNull { info ->
            val service = info.resolveInfo?.serviceInfo ?: return@mapNotNull null
            val component = ComponentName(service.packageName, service.name)
            val key = component.flattenToString()
            Service(info.resolveInfo.loadLabel(packageManager).toString(),
                service.applicationInfo.loadLabel(packageManager).toString(),
                component, grants?.contains(key) ?: (key in reported), key in reported, service.applicationInfo, AccessibilityWatch.fingerprint(this, key))
        }.sortedWith(compareByDescending<Service> { it.granted }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }
}

internal fun Activity.openAccessibilitySettings(component: ComponentName? = null) {
    val settings = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    component?.let {
        settings.putExtra(":settings:fragment_args_key", it.flattenToString())
        settings.putExtra(":settings:show_fragment_args", Bundle().apply {
            putString(":settings:fragment_args_key", it.flattenToString())
        })
    }
    runCatching { startActivity(settings) }
}
