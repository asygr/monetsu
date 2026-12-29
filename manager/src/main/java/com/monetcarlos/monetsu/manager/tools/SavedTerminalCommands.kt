package com.monetcarlos.monetsu.manager.tools

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.util.Base64
import java.util.UUID

internal enum class TerminalMode(val label: String) { SHELL("Shell"), ADB("ADB") }

internal data class SavedTerminalCommand(val id: String, val mode: TerminalMode, val name: String, val command: String)

/** Bounded, local-only data; decoding never executes or imports a command. */
internal object SavedTerminalCommands {
    const val MAX_COUNT = 50
    const val MAX_NAME = 80
    const val MAX_COMMAND = 8192

    fun valid(name: String, command: String, mode: TerminalMode): Boolean =
        name.isNotBlank() && name.length <= MAX_NAME && name.none { it.isISOControl() } &&
            command.isNotBlank() && command.length <= MAX_COMMAND && '\u0000' !in command &&
            (mode != TerminalMode.ADB || LocalAdbCommand.parse(command) != null)

    fun create(mode: TerminalMode, name: String, command: String) =
        SavedTerminalCommand(UUID.randomUUID().toString(), mode, name.trim(), command)

    fun upsert(list: List<SavedTerminalCommand>, item: SavedTerminalCommand): List<SavedTerminalCommand>? {
        if (!validId(item.id) || !valid(item.name, item.command, item.mode)) return null
        val index = list.indexOfFirst { it.id == item.id }
        if (index < 0 && list.size >= MAX_COUNT) return null
        if (index >= 0 && list[index].mode != item.mode) return null
        return if (index < 0) list + item else list.toMutableList().apply { set(index, item) }
    }

    private fun validId(id: String) = runCatching { UUID.fromString(id).toString() == id }.getOrDefault(false)
    private fun encodeField(value: String) = Base64.getEncoder().encodeToString(value.toByteArray(Charsets.UTF_8))
    private fun decodeField(value: String) = Base64.getDecoder().decode(value).toString(Charsets.UTF_8)

    fun encode(list: List<SavedTerminalCommand>): String = list.joinToString("\n") {
        listOf(it.id, it.mode.name, encodeField(it.name), encodeField(it.command)).joinToString("\t")
    }

    // Fail closed on damaged/foreign content: callers do not overwrite unreadable data.
    fun decode(raw: String): List<SavedTerminalCommand>? {
        if (raw.isEmpty()) return emptyList()
        if (raw.length > 4_000_000) return null
        return runCatching {
            val rows = raw.split('\n'); require(rows.size <= MAX_COUNT)
            val ids = mutableSetOf<String>()
            rows.map { row ->
                val fields = row.split('\t'); require(fields.size == 4)
                val command = SavedTerminalCommand(fields[0], TerminalMode.valueOf(fields[1]),
                    decodeField(fields[2]), decodeField(fields[3]))
                require(validId(command.id) && ids.add(command.id) && valid(command.name, command.command, command.mode))
                command
            }
        }.getOrNull()
    }
}

/** Kept out of shared settings backups: commands may contain private values. */
internal class SavedTerminalCommandStore(context: Context) {
    private val file = AtomicFile(File(context.filesDir, "terminal_saved_commands_v1"))
    @Synchronized fun read(): List<SavedTerminalCommand>? = try {
        val data = file.openRead().use { input ->
            require(input.channel.size() <= 4_000_000L)
            input.readBytes().toString(Charsets.UTF_8)
        }
        SavedTerminalCommands.decode(data)
    } catch (_: FileNotFoundException) {
        if (file.baseFile.exists()) null else emptyList()
    } catch (_: Exception) { null }

    // Before a mutation, compare the last known stored data and do not overwrite a failed read.
    // AtomicFile preserves the preceding complete version if a write is interrupted.
    @Synchronized fun replace(expected: List<SavedTerminalCommand>, updated: List<SavedTerminalCommand>): Boolean {
        val encoded = SavedTerminalCommands.encode(updated)
        if (read() != expected || SavedTerminalCommands.decode(encoded) != updated) return false
        val output = runCatching { file.startWrite() }.getOrNull() ?: return false
        return try {
            output.write(encoded.toByteArray(Charsets.UTF_8))
            file.finishWrite(output)
            read() == updated
        } catch (_: Exception) {
            runCatching { file.failWrite(output) }
            false
        }
    }
}
