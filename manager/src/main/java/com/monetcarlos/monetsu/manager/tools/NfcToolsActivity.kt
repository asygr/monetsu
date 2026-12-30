package com.monetcarlos.monetsu.manager.tools

import android.app.KeyguardManager
import android.content.Intent
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.NfcManager
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.R
import io.github.neoruaa.glasmio.core.swipeBackExcluded
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.security.MessageDigest

/** Foreground-only NFC reader/writer. Uses no MonetSU service, network, or credential APIs. */
class NfcToolsActivity : SubpageActivity(), NfcAdapter.ReaderCallback {
    private data class Record(val kind: NfcNdefPolicy.Kind, val content: String)
    private data class Scan(
        val id: ByteArray, val fingerprint: ByteArray, val technologies: String,
        val type: String?, val capacity: Int, val writable: Boolean,
        val records: List<Record>, val unsupported: Int,
    ) {
        val writeAllowed get() = id.isNotEmpty() && type != null && writable && unsupported == 0
    }
    private data class Draft(val target: Scan, val kind: NfcNdefPolicy.Kind, val text: String, val message: NdefMessage)
    private data class Arm(val draft: Draft, val confirmedAt: Long)
    private data class Result(val scan: Scan?, val status: Int)

    private var adapter: NfcAdapter? = null
    private var available by mutableStateOf(false)
    private var enabled by mutableStateOf(false)
    private var busy by mutableStateOf(false)
    private var scanned by mutableStateOf<Scan?>(null)
    private var kind by mutableStateOf(NfcNdefPolicy.Kind.TEXT)
    private var content by mutableStateOf("")
    private var draft by mutableStateOf<Draft?>(null)
    private var waiting by mutableStateOf(false)
    private var status by mutableStateOf(R.string.ms_nfc_scan_hint)
    @Volatile private var resumed = false
    @Volatile private var arm: Arm? = null
    @Volatile private var generation = 0L
    private var expiration: Job? = null
    private var readerEnabled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adapter = runCatching { getSystemService(NfcManager::class.java)?.defaultAdapter }.getOrNull()
        available = adapter != null
        showSubpage {
            Page(stringResource(R.string.ms_nfc_title), ::returnToParent) {
                OptionNote(stringResource(R.string.ms_nfc_intro))
                if (!available) {
                    OptionNote(stringResource(R.string.ms_nfc_unavailable))
                } else if (!enabled) {
                    OptionNote(stringResource(R.string.ms_nfc_off))
                    Action(stringResource(R.string.ms_nfc_settings), Modifier.fillMaxWidth()) {
                        runCatching { startActivity(Intent(Settings.ACTION_NFC_SETTINGS)) }
                            .onFailure { status = R.string.ms_nfc_failed }
                    }
                }
                if (available) OptionNote(stringResource(status))
                scanned?.let { scan ->
                    Block {
                        Column(Modifier.padding(horizontal = ListRowInset, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Label(stringResource(R.string.ms_nfc_tag_info), 17, weight = FontWeight.SemiBold)
                            Description(stringResource(R.string.ms_nfc_technology, scan.technologies))
                            if (scan.type != null) {
                                Description(stringResource(R.string.ms_nfc_type, scan.type))
                                Description(stringResource(R.string.ms_nfc_capacity, scan.capacity))
                                Description(stringResource(if (scan.writable) R.string.ms_nfc_writable else R.string.ms_nfc_readonly))
                            } else {
                                Description(stringResource(R.string.ms_nfc_no_ndef))
                            }
                            scan.records.forEach { record ->
                                Rule()
                                Label(stringResource(if (record.kind == NfcNdefPolicy.Kind.TEXT) R.string.ms_nfc_text else R.string.ms_nfc_url), 14, weight = FontWeight.Medium)
                                Label(record.content, 14)
                            }
                            if (scan.unsupported > 0) Description(stringResource(R.string.ms_nfc_unsupported))
                            if (scan.type != null && scan.records.isEmpty() && scan.unsupported == 0)
                                Description(stringResource(R.string.ms_nfc_empty))
                        }
                    }

                    if (enabled && scan.writeAllowed && !waiting && !busy && draft == null) {
                        Block {
                            Column(Modifier.padding(horizontal = ListRowInset, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Label(stringResource(R.string.ms_nfc_write), 17, weight = FontWeight.SemiBold)
                                Action(stringResource(R.string.ms_nfc_text), Modifier.fillMaxWidth(),
                                    primary = kind == NfcNdefPolicy.Kind.TEXT) { kind = NfcNdefPolicy.Kind.TEXT }
                                Action(stringResource(R.string.ms_nfc_url), Modifier.fillMaxWidth(),
                                    primary = kind == NfcNdefPolicy.Kind.URL) { kind = NfcNdefPolicy.Kind.URL }
                                InputFrame {
                                    BasicTextField(content, onValueChange = { content = it.take(NfcNdefPolicy.MAX_TEXT_LENGTH) },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp, max = 180.dp)
                                            .padding(12.dp).swipeBackExcluded(),
                                        textStyle = TextStyle(color = ink(), fontSize = 15.sp),
                                        cursorBrush = SolidColor(accent()))
                                }
                                if (kind == NfcNdefPolicy.Kind.URL) Description(stringResource(R.string.ms_nfc_url_hint))
                                val message = buildMessage(kind, content)
                                if (message != null) {
                                    if (!NfcNdefPolicy.fits(message.toByteArray().size, scan.capacity)) {
                                        Description(stringResource(R.string.ms_nfc_too_large))
                                    } else {
                                        Action(stringResource(R.string.ms_nfc_preview), Modifier.fillMaxWidth(), primary = true) {
                                            if (resumed && scanned === scan && !busy && !waiting)
                                                draft = Draft(scan, kind, content, message)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (waiting) Action(stringResource(R.string.ms_nfc_cancel), Modifier.fillMaxWidth()) { cancelArm() }
            }
            draft?.let { pending ->
                AnimatedGlassDialog(onDismissRequest = { draft = null }) { entrance, closeDialog ->
                    GlassDialogPanel(Modifier.dialogEntrance(entrance)) {
                        FixedDialogLayout(padding = 20.dp, header = {
                            Label(stringResource(R.string.ms_nfc_preview), 21, weight = FontWeight.Bold)
                        }, footer = {
                            Action(stringResource(R.string.ms_nfc_confirm), Modifier.fillMaxWidth(), danger = true) {
                                if (resumed && unlocked() && scanned === pending.target && !busy) {
                                    arm = Arm(pending, SystemClock.elapsedRealtime())
                                    waiting = true
                                    status = R.string.ms_nfc_rescan
                                    expiration?.cancel()
                                    expiration = lifecycleScope.launch {
                                        delay(NfcNdefPolicy.ARM_WINDOW_MS)
                                        if (waiting) cancelArm()
                                    }
                                }
                                draft = null
                            }
                            DismissAction(stringResource(R.string.ms_nfc_cancel), click = closeDialog)
                        }) {
                            Description(stringResource(R.string.ms_nfc_overwrite))
                            Label(stringResource(if (pending.kind == NfcNdefPolicy.Kind.TEXT) R.string.ms_nfc_text else R.string.ms_nfc_url), 14)
                            Label(pending.text, 15)
                            Description(stringResource(R.string.ms_nfc_capacity, pending.target.capacity))
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        enabled = adapter?.isEnabled == true
        if (enabled) {
            readerEnabled = runCatching {
                adapter?.enableReaderMode(this, this, NfcAdapter.FLAG_READER_NFC_A or
                    NfcAdapter.FLAG_READER_NFC_B or NfcAdapter.FLAG_READER_NFC_F or
                    NfcAdapter.FLAG_READER_NFC_V or NfcAdapter.FLAG_READER_NFC_BARCODE, null)
                true
            }.getOrDefault(false)
            if (!readerEnabled) status = R.string.ms_nfc_failed
        }
    }

    override fun onPause() {
        resumed = false
        generation++
        arm = null
        waiting = false
        draft = null
        scanned = null
        status = R.string.ms_nfc_scan_hint
        expiration?.cancel()
        if (readerEnabled) runCatching { adapter?.disableReaderMode(this) }
        readerEnabled = false
        super.onPause()
    }

    private fun unlocked() = runCatching {
        val km = getSystemService(KeyguardManager::class.java)
        !km.isDeviceLocked && !km.isKeyguardLocked
    }.getOrDefault(false)

    private fun cancelArm() {
        arm = null
        waiting = false
        expiration?.cancel()
        status = R.string.ms_nfc_cancelled
    }

    override fun onTagDiscovered(tag: Tag) {
        val observedGeneration = generation
        val observedAt = SystemClock.elapsedRealtime()
        val observedArm = arm
        lifecycleScope.launch {
            if (!resumed || generation != observedGeneration || busy || !unlocked()) return@launch
            // Each arm is single-use and applies only to a future discovery, never
            // the old Tag object. Removing and reapproaching the tag triggers this.
            // A callback queued before confirmation may never consume a later arm.
            if (arm !== observedArm || (observedArm != null && observedAt <= observedArm.confirmedAt)) return@launch
            val selected = observedArm
            arm = null
            waiting = false
            expiration?.cancel()
            draft = null
            busy = true
            status = R.string.ms_nfc_processing
            try {
                val outcome = withContext(Dispatchers.IO) { process(tag, selected, observedGeneration) }
                if (resumed && observedGeneration == generation) {
                    scanned = outcome.scan
                    status = outcome.status
                    if (outcome.status == R.string.ms_nfc_written) content = ""
                }
            } finally {
                busy = false
            }
        }
    }

    private fun process(tag: Tag, selected: Arm?, expectedGeneration: Long): Result {
        val technologies = tag.techList.joinToString(", ") { it.substringAfterLast('.') }
        val ndef = Ndef.get(tag) ?: return Result(
            Scan(tag.id ?: byteArrayOf(), byteArrayOf(), technologies, null, 0, false, emptyList(), 0),
            if (selected != null) R.string.ms_nfc_target_changed else R.string.ms_nfc_no_ndef)
        return try {
            ndef.connect()
            val scanned = readConnected(tag, technologies, ndef)
            if (selected == null) return Result(scanned, R.string.ms_nfc_read)
            val requested = selected.draft
            val size = requested.message.toByteArray().size
            if (!NfcNdefPolicy.sameTarget(requested.target.id, scanned.id, requested.target.fingerprint,
                    scanned.fingerprint, scanned.writable, scanned.unsupported == 0, size, scanned.capacity))
                return Result(scanned, R.string.ms_nfc_target_changed)
            if (!resumed || generation != expectedGeneration || !unlocked() ||
                !NfcNdefPolicy.armed(SystemClock.elapsedRealtime(), selected.confirmedAt))
                return Result(scanned, R.string.ms_nfc_cancelled)
            ndef.writeNdefMessage(requested.message)
            val readback = readConnected(tag, technologies, ndef)
            val expectedDigest = fingerprint(requested.message)
            Result(readback, if (expectedDigest.contentEquals(readback.fingerprint)) R.string.ms_nfc_written else R.string.ms_nfc_verify_failed)
        } catch (_: Exception) {
            Result(null, if (selected != null) R.string.ms_nfc_verify_failed else R.string.ms_nfc_failed)
        } finally {
            runCatching { ndef.close() }
        }
    }

    private fun fingerprint(message: NdefMessage?): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(message?.toByteArray() ?: byteArrayOf())

    private fun readConnected(tag: Tag, technologies: String, ndef: Ndef): Scan {
        val message = ndef.ndefMessage
        val raw = message?.records.orEmpty()
        val supported = raw.mapNotNull(::publicRecord)
        return Scan(tag.id?.copyOf() ?: byteArrayOf(), fingerprint(message), technologies,
            ndef.type, ndef.maxSize, ndef.isWritable, supported, raw.size - supported.size)
    }

    private fun publicRecord(record: NdefRecord): Record? {
        if (record.tnf != NdefRecord.TNF_WELL_KNOWN) return null
        return runCatching {
            when {
                record.type.contentEquals(NdefRecord.RTD_TEXT) -> {
                    val p = record.payload
                    if (p.isEmpty() || p.size > NfcNdefPolicy.MAX_TEXT_LENGTH * 4 + 64) return@runCatching null
                    val langLength = p[0].toInt() and 0x3f
                    if (langLength + 1 > p.size || p[0].toInt() and 0x40 != 0) return@runCatching null
                    val charset = if (p[0].toInt() and 0x80 != 0) Charsets.UTF_16 else Charsets.UTF_8
                    val text = charset.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(p, langLength + 1, p.size - langLength - 1)).toString()
                    if (!NfcNdefPolicy.validInput(NfcNdefPolicy.Kind.TEXT, text)) null
                    else Record(NfcNdefPolicy.Kind.TEXT, text)
                }
                record.type.contentEquals(NdefRecord.RTD_URI) -> {
                    val url = record.toUri()?.toString() ?: return@runCatching null
                    if (!NfcNdefPolicy.validInput(NfcNdefPolicy.Kind.URL, url)) null
                    else Record(NfcNdefPolicy.Kind.URL, url)
                }
                else -> null
            }
        }.getOrNull()
    }

    private fun buildMessage(kind: NfcNdefPolicy.Kind, value: String): NdefMessage? {
        if (!NfcNdefPolicy.validInput(kind, value)) return null
        return runCatching {
            NdefMessage(arrayOf(if (kind == NfcNdefPolicy.Kind.TEXT) NdefRecord.createTextRecord(resources.configuration.locales[0].language, value)
                else NdefRecord.createUri(value)))
        }.getOrNull()
    }
}
