package com.monetcarlos.monetsu.manager.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import com.monetcarlos.monetsu.manager.diagnostics.Diagnostics
import com.monetcarlos.monetsu.manager.diagnostics.RuntimeLogsActivity
import com.monetcarlos.monetsu.manager.shell.ShellTutorialActivity
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.focusProperties
import androidx.compose.foundation.background
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import io.github.neoruaa.glasmio.ui.GlasmioEditableText
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

internal class ToolsPanels(private val context: LocalizedActivity, private val scope: CoroutineScope) {
    private val terminal = ShellSession(scope)
    private val commandStore = SavedTerminalCommandStore(context)
    private var savedCommands by mutableStateOf<List<SavedTerminalCommand>?>(null)
    private var commandsLoaded by mutableStateOf(false)
    private var commandMutationBusy by mutableStateOf(false)
    private val moduleProcess = ShellSession(scope)
    private val store = AdbModuleStore(context)
    private var terminalMode by mutableStateOf(TerminalMode.SHELL)
    // The terminal is a lazy item. Keep each mode's editor and chip position
    // independent of its composition so an off-screen item cannot reset a draft.
    private val commandEditors = mutableStateMapOf<TerminalMode, TextFieldValue>()
    private val exampleScrolls = TerminalMode.entries.associateWith { ScrollState(0) }
    private var modules by mutableStateOf(emptyList<AdbModuleStore.Module>())
    private var moduleId by mutableStateOf<String?>(null)
    private var runningEntry: ModuleEntry? = null
    private var policyRevision by mutableIntStateOf(0)
    private var busy by mutableStateOf(false)
    private var selectedModule by mutableStateOf<AdbModuleStore.Module?>(null)
    val hasModuleSelection: Boolean get() = selectedModule != null

    init {
        scope.launch { modules = store.list() }
        scope.launch {
            savedCommands = withContext(Dispatchers.IO) { commandStore.read() }
            commandsLoaded = true
        }
    }

    @Composable
    fun Terminal(shellAvailable: Boolean) {
        val mode = terminalMode
        val adb = mode == TerminalMode.ADB
        val editor = commandEditors[mode] ?: TextFieldValue()
        val command = editor.text
        val focus = LocalFocusManager.current
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Block {
                Line(stringResource(R.string.ms_console_title), stringResource(R.string.ms_console_hint)) {
                    if (Diagnostics.isLoggingEnabled()) context.startActivity(Intent(context, RuntimeLogsActivity::class.java))
                    else showMessage(R.string.ms_console_disabled)
                }
                Rule()
                Line(stringResource(R.string.ms_terminal), stringResource(R.string.ms_terminal_subtitle)) {
                    context.startActivity(Intent(context, ShellTutorialActivity::class.java))
                }
            }
            SegmentedOptions(TerminalMode.entries, terminalMode, { it.label }) {
                if (!terminal.active) {
                    terminalMode = it
                    terminal.clear()
                }
            }
            if (adb) OptionNote(stringResource(R.string.ms_tools_local_adb_hint))
            else if (!shellAvailable) OptionNote(stringResource(R.string.ms_tools_need_adb))
            SavedCommandsPanel(mode, shellAvailable)
            Block {
                Column(Modifier.padding(horizontal = ListRowInset, vertical = 15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Label(stringResource(if (adb) R.string.ms_saved_command_content else R.string.ms_tools_command),
                        16, weight = FontWeight.SemiBold)
                    InputFrame {
                        key(mode) {
                            GlasmioEditableText(
                                value = editor,
                                onValueChange = { value ->
                                    // One canonical TextFieldValue prevents the old IME selection
                                    // from being copied over a newly chosen quick command.
                                    commandEditors[mode] = if (value.text.length <= 8192) value else
                                        value.copy(text = value.text.take(8192), composition = null)
                                },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).heightIn(min = 40.dp),
                                textStyle = TextStyle(color = ink(), fontSize = 15.sp, fontFamily = FontFamily.Monospace),
                                cursorBrush = SolidColor(accent()),
                                singleLine = false,
                                maxLines = 5,
                            )
                        }
                    }
                    val examples = if (adb) listOf("adb devices", "adb get-state", "adb shell id")
                        else listOf("id", "dumpsys battery")
                    key(mode) {
                        FilterOptions(examples, command, { it }, scrollState = exampleScrolls.getValue(mode)) { selected ->
                            // A released tap only fills the editor; execution still requires Run
                            // and the existing identity/connection checks.
                            focus.clearFocus(force = true)
                            commandEditors[mode] = TextFieldValue(selected, selection = TextRange(selected.length))
                        }
                    }
                    if (terminal.active) {
                        Action(stringResource(R.string.ms_stop), Modifier.fillMaxWidth(), danger = true, click = terminal::stop)
                    } else if ((adb || shellAvailable) && command.isNotBlank()) {
                        Action(stringResource(R.string.ms_tools_run), Modifier.fillMaxWidth(), primary = true) {
                            executeTerminalCommand(mode, command)
                        }
                    }
                }
            }
            OutputPanel(terminal)
        }
    }

    private fun executeTerminalCommand(mode: TerminalMode, command: String) {
        if (terminal.active || terminalMode != mode || command.isBlank() || '\u0000' in command) return
        context.identity.run {
            if (terminal.active || terminalMode != mode) return@run
            if (mode == TerminalMode.ADB) {
                val parsed = LocalAdbCommand.parse(command)
                if (parsed == null) showMessage(R.string.ms_tools_local_adb_hint)
                else terminal.start { parsed.execute() }
            } else if (!terminal.start(command)) showMessage(R.string.ms_tools_need_adb)
        }
    }

    private fun updateSavedCommands(updated: List<SavedTerminalCommand>, onSuccess: () -> Unit) {
        val expected = savedCommands ?: return
        if (commandMutationBusy) return
        commandMutationBusy = true
        scope.launch {
            try {
                if (withContext(Dispatchers.IO) { commandStore.replace(expected, updated) }) {
                    savedCommands = updated
                    onSuccess()
                } else showMessage(R.string.ms_saved_command_storage_error)
            } finally { commandMutationBusy = false }
        }
    }

    @Composable
    private fun SavedCommandsPanel(mode: TerminalMode, shellAvailable: Boolean) {
        val entries = savedCommands
        val current = entries.orEmpty().filter { it.mode == mode }
        var expanded by remember(mode) { mutableStateOf(true) }
        var editing by remember(mode) { mutableStateOf<SavedTerminalCommand?>(null) }
        var adding by remember(mode) { mutableStateOf(false) }
        var removing by remember(mode) { mutableStateOf<SavedTerminalCommand?>(null) }
        var running by remember(mode) { mutableStateOf<SavedTerminalCommand?>(null) }
        Block {
            Line(stringResource(R.string.ms_saved_commands), stringResource(R.string.ms_saved_commands_hint),
                value = current.size.toString()) { expanded = !expanded }
            if (commandsLoaded && entries == null) {
                OptionNote(stringResource(R.string.ms_saved_command_storage_error))
            } else if (commandsLoaded) {
                Column(Modifier.padding(horizontal = ListRowInset, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (entries.orEmpty().size < SavedTerminalCommands.MAX_COUNT) {
                        Action(stringResource(R.string.ms_saved_command_add), Modifier.fillMaxWidth(), primary = false) {
                            if (!commandMutationBusy) { expanded = true; adding = true }
                        }
                    } else OptionNote(stringResource(R.string.ms_saved_command_limit))
                    if (expanded) current.forEach { item ->
                        key(item.id) {
                            Rule()
                            Label(item.name, 16, weight = FontWeight.SemiBold, lines = 2)
                            Description(item.command, lines = 3)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MonetButton(onClick = { running = item }, modifier = Modifier.weight(1f),
                                    enabled = !terminal.active && !commandMutationBusy && (mode == TerminalMode.ADB || shellAvailable),
                                    tone = ButtonTone.Primary) { Label(stringResource(R.string.ms_tools_run), 14, color = ButtonTone.Primary.labelColor(), lines = 1) }
                                MonetButton(onClick = { editing = item }, modifier = Modifier.weight(1f),
                                    enabled = !commandMutationBusy, tone = ButtonTone.Secondary) {
                                    Label(stringResource(R.string.ms_saved_command_edit), 14, color = ButtonTone.Secondary.labelColor(), lines = 1)
                                }
                                MonetButton(onClick = { removing = item }, modifier = Modifier.weight(1f),
                                    enabled = !commandMutationBusy, tone = ButtonTone.Destructive) {
                                    Label(stringResource(R.string.ms_saved_command_delete), 14, color = ButtonTone.Destructive.labelColor(), lines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (adding || editing != null) {
            val original = editing
            SavedCommandEditor(mode, original, commandEditors[mode]?.text.orEmpty(), commandMutationBusy, dismiss = { adding = false; editing = null }) { name, command, close ->
                val item = original?.copy(name = name.trim(), command = command) ?: SavedTerminalCommands.create(mode, name, command)
                val updated = entries?.let { SavedTerminalCommands.upsert(it, item) }
                if (updated != null) updateSavedCommands(updated, close)
            }
        }
        removing?.let { item ->
            SavedCommandConfirmation(stringResource(R.string.ms_saved_command_delete), item,
                stringResource(R.string.ms_saved_command_delete_hint), stringResource(R.string.ms_saved_command_delete),
                danger = true, busy = commandMutationBusy, dismiss = { removing = null }) { close ->
                entries?.let { updateSavedCommands(it.filterNot { saved -> saved.id == item.id }, close) }
            }
        }
        running?.let { item ->
            SavedCommandConfirmation(stringResource(R.string.ms_tools_run), item,
                stringResource(R.string.ms_saved_command_run_hint), stringResource(R.string.ms_tools_run),
                danger = false, busy = terminal.active || commandMutationBusy, dismiss = { running = null }) { close ->
                // A saved command never runs merely by loading, editing, or selecting it.
                if (terminalMode == item.mode && !terminal.active && entries?.contains(item) == true) {
                    commandEditors[mode] = TextFieldValue(item.command, selection = TextRange(item.command.length))
                    close()
                    executeTerminalCommand(mode, item.command)
                }
            }
        }
    }

    fun LazyListScope.Modules(shellAvailable: Boolean, serviceRunning: Boolean, openPicker: () -> Unit) {
        item {
            Block {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = ListRowInset, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painterResource(R.drawable.ic_launcher),
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val title = when {
                            shellAvailable -> R.string.ms_tools_module_ready
                            serviceRunning -> R.string.ms_tools_module_waiting_adb
                            else -> R.string.ms_stopped
                        }
                        Label(stringResource(title), 17, weight = FontWeight.SemiBold)
                        Description(stringResource(R.string.ms_tools_module_count, modules.size))
                        if (!shellAvailable) Description(stringResource(R.string.ms_tools_need_adb))
                    }
                }
            }
        }
        item { ModulePolicyPanel() }
        item {
            if (modules.isEmpty()) {
                Block {
                    Column(Modifier.padding(horizontal = ListRowInset, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Label(stringResource(R.string.ms_tools_modules_empty), 17, weight = FontWeight.SemiBold)
                        Description(stringResource(R.string.ms_tools_modules_hint))
                        if (!busy) {
                            Action(stringResource(R.string.ms_tools_import_zip), Modifier.fillMaxWidth(),
                                primary = true, click = openPicker)
                        }
                    }
                }
            } else if (!busy) {
                Action(stringResource(R.string.ms_tools_import_zip), Modifier.fillMaxWidth(),
                    primary = true, click = openPicker)
            }
        }
        items(modules, key = { it.id }) { module ->
            val running = moduleId == module.id && moduleProcess.active
            Block {
                val details = moduleMetadata(module, running)
                val opener = remember { FocusRequester() }
                var restoreFocus by remember { mutableStateOf(false) }
                // Only the originating row observes dismissal. A removed item cannot regain focus.
                if (restoreFocus && selectedModule == null) LaunchedEffect(opener) {
                    opener.requestFocus()
                    restoreFocus = false
                }
                GlasmioListRow(
                    modifier = Modifier.focusRequester(opener),
                    titleContent = { Label(module.name, 17, weight = FontWeight.SemiBold, lines = 1) },
                    subtitleContent = {
                        if (details.isNotEmpty()) Description(details, lines = 2)
                        if (module.description.isNotEmpty()) Description(module.description, lines = 2)
                    },
                    onClick = { restoreFocus = true; selectedModule = module },
                    showTopSeparator = false,
                )
            }
        }
    }

    private fun policyChanged() {
        policyRevision++
        if (moduleProcess.active && runningEntry?.let { !ModuleAccessPolicy.allows(it) } == true) moduleProcess.stop()
    }

    fun onBackground() {
        if (!ModuleAccessPolicy.allowsBackground() && moduleProcess.active) moduleProcess.stop()
    }

    @Composable
    private fun ModulePolicyPanel() {
        // Revision keeps all policy rows and open module dialogs in sync.
        val revision = policyRevision
        val mode = remember(revision) { ModuleAccessPolicy.mode() }
        var chooseMode by remember { mutableStateOf(false) }
        var pendingMode by remember { mutableStateOf<ModuleAccessMode?>(null) }
        var confirmDisableAction by remember { mutableStateOf(false) }

        Block {
            Line(stringResource(R.string.ms_module_access_mode), stringResource(mode.hint),
                value = stringResource(mode.label)) { chooseMode = true }
            if (mode == ModuleAccessMode.CUSTOM) {
                ModuleEntry.entries.forEach { entry ->
                    Rule()
                    Row(Modifier.fillMaxWidth().padding(horizontal = ListRowInset, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        val label = stringResource(if (entry == ModuleEntry.ACTION) R.string.ms_module_allow_action else R.string.ms_module_allow_service)
                        Label(label, 17, modifier = Modifier.weight(1f))
                        Switch(ModuleAccessPolicy.customAllowed(entry), label, optimistic = false) { value ->
                            val change = { ModuleAccessPolicy.setCustom(entry, value); policyChanged() }
                            if (value) context.identity.run(action = change) else change()
                        }
                    }
                }
            }
            if (mode == ModuleAccessMode.FULL) {
                Rule()
                Row(Modifier.fillMaxWidth().padding(horizontal = ListRowInset, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Label(stringResource(R.string.ms_module_background), 17)
                        Description(stringResource(R.string.ms_module_background_hint))
                    }
                    Switch(ModuleAccessPolicy.backgroundPreference(), stringResource(R.string.ms_module_background), optimistic = false) { value ->
                        val change = { ModuleAccessPolicy.setBackground(value); policyChanged() }
                        if (value) context.identity.run(action = change) else change()
                    }
                }
            }
            Rule()
            Row(Modifier.fillMaxWidth().padding(horizontal = ListRowInset, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Label(stringResource(R.string.ms_module_action_confirm), 17)
                    Description(stringResource(R.string.ms_module_action_confirm_hint))
                }
                Switch(ModuleAccessPolicy.confirmAction(), stringResource(R.string.ms_module_action_confirm), optimistic = false) { value ->
                    if (value) { ModuleAccessPolicy.setConfirmAction(true); policyChanged() }
                    else confirmDisableAction = true
                }
            }
        }
        if (chooseMode) GlassMenuSheet(stringResource(R.string.ms_module_access_mode), { chooseMode = false }) {
            Block {
                ModuleAccessMode.entries.forEachIndexed { index, candidate ->
                    if (index > 0) Rule()
                    val icon = when (candidate) {
                        ModuleAccessMode.SAFE -> "lock"
                        ModuleAccessMode.CUSTOM -> "gear"
                        ModuleAccessMode.FULL -> "unlock"
                    }
                    Line(stringResource(candidate.label), stringResource(candidate.hint),
                        leading = { Glyph(icon, accent()) },
                        value = if (candidate == mode) stringResource(R.string.ms_module_mode_selected) else null) {
                        if (candidate == ModuleAccessMode.SAFE) {
                            ModuleAccessPolicy.setMode(candidate)
                            policyChanged()
                            chooseMode = false
                        } else if (candidate != mode) {
                            chooseMode = false
                            pendingMode = candidate
                        } else chooseMode = false
                    }
                }
            }
        }
        pendingMode?.let { candidate ->
            ModuleDialog(stringResource(candidate.label), { pendingMode = null }) {
                Description(stringResource(R.string.ms_module_risk))
                Action(stringResource(R.string.ms_continue_start), Modifier.fillMaxWidth(), primary = true) {
                    context.identity.run {
                        ModuleAccessPolicy.setMode(candidate)
                        policyChanged()
                        pendingMode = null
                    }
                }
            }
        }
        if (confirmDisableAction) ModuleDialog(stringResource(R.string.ms_module_action_confirm), { confirmDisableAction = false }) {
            Description(stringResource(R.string.ms_module_confirm_off_warning))
            Action(stringResource(R.string.ms_continue_start), Modifier.fillMaxWidth(), primary = true) {
                context.identity.run {
                    ModuleAccessPolicy.setConfirmAction(false)
                    policyChanged()
                    confirmDisableAction = false
                }
            }
        }
    }

    private fun executeModule(module: AdbModuleStore.Module, entry: ModuleEntry, command: String) {
        if (!ModuleAccessPolicy.allows(entry) || !context.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
            || context.isFinishing || context.isDestroyed) {
            showMessage(R.string.ms_module_access_blocked)
            return
        }
        if (moduleProcess.start(command)) {
            moduleId = module.id
            runningEntry = entry
        } else showMessage(R.string.ms_tools_need_adb)
    }

    @Composable
    fun ModuleDetails(shellAvailable: Boolean, backdrop: Backdrop) {
        val module = selectedModule ?: return
        var remove by remember(module.id) { mutableStateOf(false) }
        var script by remember(module.id) { mutableStateOf<Pair<ModuleEntry, String>?>(null) }
        val revision = policyRevision
        val allowedEntries = remember(module, revision) { module.entries.filter(ModuleAccessPolicy::allows) }
        var codeFiles by remember(module.id) { mutableStateOf<List<String>?>(null) }
        var currentCode by remember(module.id) { mutableStateOf<Pair<String, String>?>(null) }
        val isRunning = moduleId == module.id && moduleProcess.active
        when {
            remove -> ModuleDialog(stringResource(R.string.ms_tools_remove_title, module.name), { remove = false }) {
                Action(stringResource(R.string.ms_tools_uninstall), Modifier.fillMaxWidth(), danger = true) {
                    context.identity.run {
                        remove = false
                        changeModules {
                            check(store.uninstall(module))
                            if (moduleId == module.id) {
                                moduleId = null
                                moduleProcess.clear()
                            }
                            modules = store.list()
                            selectedModule = null
                        }
                    }
                }
            }
            script != null -> ModuleDialog(module.name, { script = null }) {
                Description(stringResource(R.string.ms_tools_script_confirm))
                val (entry, command) = checkNotNull(script)
                Label(entry.path, 13, muted())
                ConsoleText(command, 160)
                Action(stringResource(R.string.ms_start), Modifier.fillMaxWidth(), primary = true) {
                    context.identity.run {
                        val (selectedEntry, selectedCommand) = script ?: return@run
                        script = null
                        executeModule(module, selectedEntry, selectedCommand)
                    }
                }
            }
            currentCode != null -> {
                val (path, source) = checkNotNull(currentCode)
                ModuleDialog(path, { currentCode = null }) {
                    ConsoleText(source, 340)
                    Action(stringResource(R.string.ms_tools_copy_code), Modifier.fillMaxWidth()) {
                        copyToClipboard(source)
                    }
                }
            }
            codeFiles != null -> GlassMenuSheet(stringResource(R.string.ms_tools_view_code), { codeFiles = null }) {
                Block {
                    checkNotNull(codeFiles).forEachIndexed { index, path ->
                        if (index > 0) Rule()
                        Line(path, leading = { Glyph("file", accent()) }) { changeModules { currentCode = path to store.source(module, path) } }
                    }
                }
            }
            else -> ModuleOverview(module, backdrop) {
                Label(module.id, 13, muted())
                val details = moduleMetadata(module)
                if (details.isNotEmpty()) Description(details)
                if (module.description.isNotBlank()) Description(module.description)
                if (!busy) {
                    Action(stringResource(R.string.ms_tools_view_code), Modifier.fillMaxWidth()) {
                        changeModules { codeFiles = store.codeFiles(module) }
                    }
                }
                if (isRunning) {
                    Action(stringResource(R.string.ms_stop), Modifier.fillMaxWidth(), danger = true, click = moduleProcess::stop)
                } else if (shellAvailable && !busy && !moduleProcess.active) {
                    if (allowedEntries.isEmpty() && module.entries.isNotEmpty()) {
                        Description(stringResource(R.string.ms_module_access_blocked))
                    }
                    allowedEntries.forEach { entry ->
                        Action(stringResource(entry.label), Modifier.fillMaxWidth(), primary = allowedEntries.size == 1) {
                            changeModules {
                                val command = store.script(module, entry)
                                if (!ModuleAccessPolicy.allows(entry)) showMessage(R.string.ms_module_access_blocked)
                                else if (ModuleAccessPolicy.requiresConfirm(entry)) script = entry to command
                                else context.identity.run { executeModule(module, entry, command) }
                            }
                        }
                    }
                }
                if (!isRunning && !busy) {
                    Action(stringResource(R.string.ms_tools_uninstall), Modifier.fillMaxWidth(), danger = true) { remove = true }
                }
                if (moduleId == module.id) OutputPanel(moduleProcess)
            }
        }
    }

    // Only the overview lives in the activity. Confirmations retain their own
    // focus, identity checks and dismissal callbacks.
    @Composable
    private fun ModuleOverview(
        module: AdbModuleStore.Module,
        backdrop: Backdrop,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val motion = remember(module.id) { BackMotion(animateEntrance = true) { selectedModule = null } }
        DisposableEffect(motion) {
            context.onBackPressedDispatcher.addCallback(context, motion)
            onDispose { motion.dispose() }
        }
        val heading = remember { FocusRequester() }
        val close = remember { FocusRequester() }
        val focus = LocalFocusManager.current
        LaunchedEffect(motion) {
            focus.clearFocus(force = true)
            heading.requestFocus()
        }
        PageGlassDialog(backdrop, motion) {
            ModuleDialogBody(module.name, motion::close, content,
                titleModifier = Modifier.focusRequester(heading).focusProperties { previous = close }.focusable(),
                closeModifier = Modifier.focusRequester(close).focusProperties { next = heading })
        }
    }

    fun importModules(uris: List<Uri>) = changeModules {
        var failed = false
        for (uri in uris.distinct()) {
            try {
                store.install(uri)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                failed = true
            }
        }
        modules = store.list()
        if (failed) showMessage(R.string.ms_tools_module_failed)
    }

    private fun changeModules(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                showMessage(R.string.ms_tools_module_failed)
            } finally {
                busy = false
            }
        }
    }

    private fun showMessage(message: Int) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    private fun copyToClipboard(value: String) {
        context.getSystemService(ClipboardManager::class.java)
            .setPrimaryClip(ClipData.newPlainText("MonetSU", value))
    }

    @Composable
    private fun OutputPanel(session: ShellSession) {
        Block {
            Column(Modifier.padding(horizontal = ListRowInset, vertical = 15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Label(stringResource(R.string.ms_tools_output), 16, weight = FontWeight.SemiBold)
                when {
                    session.active -> Description(stringResource(R.string.ms_tools_running))
                    session.failed -> Description(stringResource(R.string.ms_tools_run_failed))
                    session.stopped -> Description(stringResource(R.string.ms_tools_ended))
                    else -> session.result?.let { result ->
                        if (result.output.isNotEmpty()) ConsoleText(result.output, 240)
                        val code = result.exitCode
                        val status = when {
                            code != null -> stringResource(R.string.ms_tools_exit, code)
                            result.completed -> stringResource(R.string.ms_tools_completed)
                            else -> stringResource(R.string.ms_tools_timeout)
                        }
                        Label(status, 13, muted())
                        if (result.truncated) Description(stringResource(R.string.ms_tools_truncated))
                        if (result.output.isNotEmpty()) {
                            Action(stringResource(R.string.ms_tools_copy), Modifier.fillMaxWidth()) {
                                copyToClipboard(result.output)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun moduleMetadata(module: AdbModuleStore.Module, running: Boolean = false): String =
    buildList {
        if (module.author.isNotEmpty()) add(stringResource(R.string.ms_tools_module_author, module.author))
        if (module.version.isNotEmpty()) add(stringResource(R.string.ms_tools_module_version, module.version))
        if (running) add(stringResource(R.string.ms_tools_running))
    }.joinToString(" · ")

@Composable
private fun ConsoleText(value: String, height: Int) {
    BasicText(
        value,
        Modifier.fillMaxWidth().heightIn(max = height.dp)
            .background(canvasColor(), RoundedCornerShape(12.dp))
            .verticalScroll(rememberScrollState()).padding(10.dp),
        style = TextStyle(color = ink(), fontSize = 13.sp, lineHeight = 18.sp, fontFamily = FontFamily.Monospace),
    )
}

@Composable
private fun ModuleDialog(title: String, dismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AnimatedGlassDialog(onDismissRequest = dismiss) { entrance, closeDialog ->
        GlassDialogPanel(Modifier.dialogEntrance(entrance)) {
            ModuleDialogBody(title, closeDialog, content)
        }
    }
}

@Composable
private fun ModuleDialogBody(
    title: String,
    closeDialog: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    titleModifier: Modifier = Modifier,
    closeModifier: Modifier = Modifier,
) {
    FixedDialogLayout(
        padding = 20.dp, spacing = 12.dp,
        header = {
            Label(title, 20, weight = FontWeight.Bold, modifier = titleModifier.semantics { paneTitle = title })
        },
        footer = {
            Box(closeModifier) { DismissAction(click = closeDialog) }
        },
    ) {
        content()
    }
}

/** A local command is only saved after the user explicitly confirms the editor. */
@Composable
private fun SavedCommandEditor(
    mode: TerminalMode, original: SavedTerminalCommand?, draft: String, busy: Boolean, dismiss: () -> Unit,
    save: (String, String, () -> Unit) -> Unit,
) {
    var name by remember(original) { mutableStateOf(TextFieldValue(original?.name.orEmpty())) }
    var command by remember(original) { mutableStateOf(TextFieldValue(original?.command ?: draft)) }
    val valid = SavedTerminalCommands.valid(name.text.trim(), command.text, mode)
    AnimatedGlassDialog(onDismissRequest = dismiss) { entrance, close ->
        GlassDialogPanel(Modifier.dialogEntrance(entrance)) {
            FixedDialogLayout(header = {
                DialogHeading(stringResource(if (original == null) R.string.ms_saved_command_add else R.string.ms_saved_command_edit))
            }, footer = {
                MonetButton(onClick = { save(name.text, command.text, close) }, modifier = Modifier.fillMaxWidth(),
                    enabled = valid && !busy, tone = ButtonTone.Primary) {
                    Label(stringResource(R.string.ms_saved_command_save), 16, ButtonTone.Primary.labelColor(), FontWeight.SemiBold)
                }
                Action(stringResource(android.R.string.cancel), Modifier.fillMaxWidth(), click = close)
            }) {
                Label(mode.label, 14, muted())
                Label(stringResource(R.string.ms_saved_command_name), 14, weight = FontWeight.SemiBold)
                InputFrame {
                    GlasmioEditableText(value = name, onValueChange = { if (it.text.length <= SavedTerminalCommands.MAX_NAME) name = it },
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        textStyle = TextStyle(color = ink(), fontSize = 16.sp), cursorBrush = SolidColor(accent()), singleLine = true)
                }
                Label(stringResource(R.string.ms_saved_command_content), 14, weight = FontWeight.SemiBold)
                InputFrame {
                    GlasmioEditableText(value = command, onValueChange = { if (it.text.length <= SavedTerminalCommands.MAX_COMMAND) command = it },
                        modifier = Modifier.fillMaxWidth().padding(12.dp).heightIn(min = 72.dp),
                        textStyle = TextStyle(color = ink(), fontSize = 15.sp, fontFamily = FontFamily.Monospace),
                        cursorBrush = SolidColor(accent()), singleLine = false, maxLines = 7)
                }
                if (mode == TerminalMode.ADB) Description(stringResource(R.string.ms_tools_local_adb_hint))
            }
        }
    }
}

@Composable
private fun SavedCommandConfirmation(
    title: String, item: SavedTerminalCommand, detail: String, action: String,
    danger: Boolean, busy: Boolean, dismiss: () -> Unit, confirm: (() -> Unit) -> Unit,
) {
    AnimatedGlassDialog(onDismissRequest = dismiss) { entrance, close ->
        GlassDialogPanel(Modifier.dialogEntrance(entrance)) {
            FixedDialogLayout(header = { DialogHeading(title) }, footer = {
                val tone = if (danger) ButtonTone.DestructivePrimary else ButtonTone.Primary
                MonetButton(onClick = { confirm(close) }, modifier = Modifier.fillMaxWidth(), enabled = !busy, tone = tone) {
                    Label(action, 16, tone.labelColor(), FontWeight.SemiBold)
                }
                Action(stringResource(android.R.string.cancel), Modifier.fillMaxWidth(), click = close)
            }) {
                Label(item.name, 16, weight = FontWeight.SemiBold)
                Label(item.mode.label, 14, muted())
                ConsoleText(item.command, 220)
                Description(detail)
            }
        }
    }
}
