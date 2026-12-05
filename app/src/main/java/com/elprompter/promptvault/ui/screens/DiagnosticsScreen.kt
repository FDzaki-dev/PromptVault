package com.elprompter.promptvault.ui.screens

import android.content.ClipData
import android.content.Context
import com.elprompter.promptvault.R
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.elprompter.promptvault.ui.components.SectionHeader
import com.elprompter.promptvault.ui.components.VaultAlertDialog
import com.elprompter.promptvault.ui.components.VaultCard
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.elprompter.promptvault.shizuku.ShizukuManager
import com.elprompter.promptvault.util.CrashLogger
import com.elprompter.promptvault.util.DiagnosticCaptureStore
import com.elprompter.promptvault.util.LogcatAnalyzer
import com.elprompter.promptvault.data.SettingsRepository
import com.elprompter.promptvault.worker.AutoSortWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * TODO #4 & #5: PromptVault belum pernah diuji nyata di HP, dan status auto-sort
 * setelah reboot belum bisa diverifikasi selain lewat kode. Layar ini tidak
 * menggantikan pengujian nyata, tapi memberi bukti langsung dari perangkat
 * (status WorkManager & jadwal berikutnya) tanpa perlu adb/dev tools.
 */
@Composable
fun DiagnosticsScreen(
    downloadsFileNames: List<String>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var statusText by remember { mutableStateOf("") }
    var crashLogs by remember { mutableStateOf<List<CrashLogger.CrashLogEntry>>(emptyList()) }
    var selectedLog by remember { mutableStateOf<CrashLogger.CrashLogEntry?>(null) }
    var openedLogContent by remember { mutableStateOf<String?>(null) }

    // Batch 1.0.40/1.0.41: pengumpulan logcat app (tersaring status app sendiri) via Shizuku (snapshot sekali jalan).
    val shizukuStatus by ShizukuManager.status.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var captures by remember { mutableStateOf<List<DiagnosticCaptureStore.Entry>>(emptyList()) }
    var captureBusy by remember { mutableStateOf(false) }
    var captureStatus by remember { mutableStateOf("") }
    var selectedCapture by remember { mutableStateOf<DiagnosticCaptureStore.Entry?>(null) }
    var openedCapture by remember { mutableStateOf<DiagnosticCaptureStore.Preview?>(null) }
    // [Batch 1.0.109] Bagian laporan (vonis + temuan) dari hasil TERBARU: dibaca dari kepala file, jadi tetap tampil setelah layar dibuka lagi.
    var latestHead by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboard.current
    val captureCopiedText = stringResource(id = R.string.diag_report_copied)
    val captureShareFailedText = stringResource(id = R.string.diag_report_share_failed)
    val captureRunningText = stringResource(id = R.string.diag_capture_running)
    val captureSavedFmt = stringResource(id = R.string.diag_capture_saved_fmt)
    val captureNotReadyText = stringResource(id = R.string.diag_capture_err_not_ready)
    val captureRejectedText = stringResource(id = R.string.diag_capture_err_rejected)
    val captureServiceFmt = stringResource(id = R.string.diag_capture_err_service_fmt)
    val captureStorageText = stringResource(id = R.string.diag_capture_err_storage)
    val onCapture: () -> Unit = {
        scope.launch {
            captureBusy = true
            captureStatus = captureRunningText
            val result = withContext(Dispatchers.IO) { DiagnosticCaptureStore.capture(context) }
            captureStatus = when (result.outcome) {
                DiagnosticCaptureStore.Outcome.SAVED -> String.format(captureSavedFmt, result.fileName.orEmpty())
                DiagnosticCaptureStore.Outcome.SHIZUKU_NOT_READY -> captureNotReadyText
                DiagnosticCaptureStore.Outcome.REJECTED -> captureRejectedText
                DiagnosticCaptureStore.Outcome.SERVICE_ERROR -> String.format(captureServiceFmt, result.detail.orEmpty())
                DiagnosticCaptureStore.Outcome.STORAGE_FAILED -> captureStorageText
            }
            captures = withContext(Dispatchers.IO) { DiagnosticCaptureStore.list(context) }
            latestHead = withContext(Dispatchers.IO) { captures.firstOrNull()?.let { DiagnosticCaptureStore.readSummary(context, it.uri) } }
            captureBusy = false
        }
    }
    val onShareLatest: () -> Unit = {
        val entry = captures.firstOrNull()
        if (entry != null) {
            scope.launch {
                val intent = withContext(Dispatchers.IO) { DiagnosticCaptureStore.buildShareIntent(context, entry) }
                if (intent != null) context.startActivity(intent) else captureStatus = captureShareFailedText
            }
        }
    }
    val onCopyLatest: () -> Unit = {
        val head = latestHead
        if (head != null) {
            scope.launch {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(null, head)))
                captureStatus = captureCopiedText
            }
        }
    }

    val loadingStatusText = stringResource(id = R.string.diag_loading_status)
    val loadingLogText = stringResource(id = R.string.diag_loading_log)
    val statusNoneText = stringResource(id = R.string.diag_status_none)
    val statusErrorFmt = stringResource(id = R.string.diag_status_error_fmt)
    val toggleFmt = stringResource(id = R.string.diag_status_toggle_fmt)
    val toggleOnText = stringResource(id = R.string.diag_toggle_on)
    val toggleOffText = stringResource(id = R.string.diag_toggle_off)
    val workInfoFmt = stringResource(id = R.string.diag_status_workinfo_fmt)
    val nextRunUnknownText = stringResource(id = R.string.diag_next_run_unknown)
    val checkedFmt = stringResource(id = R.string.diag_status_checked_fmt)

    LaunchedEffect(Unit) {
        statusText = loadingStatusText
        statusText = readWorkStatus(
            context = context,
            toggleFmt = toggleFmt,
            toggleOnText = toggleOnText,
            toggleOffText = toggleOffText,
            noneText = statusNoneText,
            workInfoFmt = workInfoFmt,
            nextRunUnknownText = nextRunUnknownText,
            checkedFmt = checkedFmt,
            errorFmt = statusErrorFmt
        )
        crashLogs = withContext(Dispatchers.IO) { CrashLogger.listLogs(context) }
        captures = withContext(Dispatchers.IO) { DiagnosticCaptureStore.list(context) }
        latestHead = withContext(Dispatchers.IO) { captures.firstOrNull()?.let { DiagnosticCaptureStore.readSummary(context, it.uri) } }
    }

    LaunchedEffect(selectedLog) {
        val entry = selectedLog
        if (entry != null) {
            openedLogContent = loadingLogText
            openedLogContent = withContext(Dispatchers.IO) { CrashLogger.readLog(context, entry.uri) }
        }
    }

    LaunchedEffect(selectedCapture) {
        val entry = selectedCapture
        if (entry != null) {
            openedCapture = DiagnosticCaptureStore.Preview(loadingLogText, false)
            openedCapture = withContext(Dispatchers.IO) { DiagnosticCaptureStore.readPreview(context, entry.uri) }
        }
    }

    if (selectedCapture != null) {
        VaultAlertDialog(
            title = selectedCapture?.displayName ?: "",
            dismissLabel = stringResource(id = R.string.diag_dialog_close),
            onDismissRequest = { selectedCapture = null; openedCapture = null }
        ) {
            Column(modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
                Text(openedCapture?.text.orEmpty(), style = MaterialTheme.typography.bodySmall)
                if (openedCapture?.truncated == true) {
                    Text(
                        stringResource(id = R.string.diag_capture_preview_truncated),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }

    if (selectedLog != null) {
        VaultAlertDialog(
            title = selectedLog?.displayName ?: "",
            dismissLabel = stringResource(id = R.string.diag_dialog_close),
            onDismissRequest = { selectedLog = null; openedLogContent = null }
        ) {
            Column(modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
                Text(openedLogContent ?: "", style = MaterialTheme.typography.bodySmall)
            }
        }
    }

    androidx.compose.material3.Scaffold(
        topBar = { com.elprompter.promptvault.ui.components.VaultTopBar(title = stringResource(id = R.string.diag_title), onBack = onBack) }
    ) { padding ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            stringResource(id = R.string.diag_intro),
            style = MaterialTheme.typography.bodyMedium
        )

        VaultCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionHeader(
                    title = stringResource(id = R.string.diag_downloads_title),
                    description = stringResource(id = R.string.diag_downloads_desc),
                    spacing = 0.dp
                )
                if (downloadsFileNames.isEmpty()) {
                    Text(stringResource(id = R.string.diag_downloads_empty), style = MaterialTheme.typography.bodySmall)
                } else {
                    downloadsFileNames.take(20).forEach { name ->
                        // [Fix Audit UX, 2026-08-21] konsisten dgn fix ActivityLogScreen/
                        // SkippedFilesScreen -- nama file mentah tanpa maxLines.
                        Text(
                            stringResource(id = R.string.diag_downloads_item_fmt, name),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (downloadsFileNames.size > 20) {
                        Text(stringResource(id = R.string.diag_downloads_more_fmt, downloadsFileNames.size - 20), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        VaultCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(id = R.string.diag_worker_status_title), style = MaterialTheme.typography.titleMedium)
                Text(statusText, style = MaterialTheme.typography.bodyMedium)
            }
        }

        VaultCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = stringResource(id = R.string.diag_crashlog_title_fmt, crashLogs.size),
                    description = stringResource(id = R.string.diag_crashlog_desc)
                )
                if (crashLogs.isEmpty()) {
                    Text(stringResource(id = R.string.diag_crashlog_empty), style = MaterialTheme.typography.bodySmall)
                } else {
                    val fmt = remember { SimpleDateFormat("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID")) }
                    // UI-08 & UI-15 fix: sebelumnya clickable dipasang langsung
                    // ke Text tanpa indication & tanpa touch target eksplisit --
                    // tinggi baris cuma ikut intrinsic text, terasa seperti teks
                    // biasa. Sekarang dibungkus Row min-height 48dp + padding +
                    // indication default (ripple) + chevron sebagai affordance
                    // jelas bahwa baris ini bisa diketuk.
                    crashLogs.take(10).forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .sizeIn(minHeight = 48.dp)
                                .clickable(indication = LocalIndication.current, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { selectedLog = entry }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(
                                    id = R.string.diag_crashlog_item_fmt,
                                    entry.displayName,
                                    fmt.format(Date(entry.dateAddedEpochSeconds * 1000)),
                                    entry.sizeBytes
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.sizeIn(minWidth = 20.dp, minHeight = 20.dp)
                            )
                        }
                    }
                    if (crashLogs.size > 10) {
                        Text(stringResource(id = R.string.diag_crashlog_more_fmt, crashLogs.size - 10), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        VaultCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = stringResource(
                        id = R.string.diag_capture_title_fmt,
                        captures.size,
                        DiagnosticCaptureStore.MAX_CAPTURES
                    ),
                    description = stringResource(id = R.string.diag_capture_desc)
                )
                val shizukuReady = shizukuStatus == ShizukuManager.Status.READY
                if (!shizukuReady) {
                    Text(
                        stringResource(id = R.string.diag_capture_shizuku_required),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedButton(
                    onClick = onCapture,
                    enabled = shizukuReady && !captureBusy,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) { Text(stringResource(id = R.string.diag_capture_logcat_button)) }
                if (captureStatus.isNotEmpty()) {
                    Text(captureStatus, style = MaterialTheme.typography.bodySmall)
                }
                val digest = remember(latestHead) { latestHead?.let { LogcatAnalyzer.digest(it) } }
                if (digest != null && captures.isNotEmpty()) {
                    Text(stringResource(id = R.string.diag_report_latest_title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        digest.verdictLine ?: stringResource(id = R.string.diag_report_no_verdict),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    digest.findingLines.take(REPORT_FINDINGS_SHOWN).forEach { line ->
                        Text(line, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                    if (digest.findingLines.size > REPORT_FINDINGS_SHOWN) {
                        Text(
                            stringResource(id = R.string.diag_report_more_fmt, digest.findingLines.size - REPORT_FINDINGS_SHOWN),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onShareLatest, modifier = Modifier.weight(1f)) {
                            Text(stringResource(id = R.string.diag_report_share), maxLines = 1)
                        }
                        OutlinedButton(onClick = onCopyLatest, modifier = Modifier.weight(1f)) {
                            Text(stringResource(id = R.string.diag_report_copy), maxLines = 1)
                        }
                        OutlinedButton(onClick = { selectedCapture = captures.firstOrNull() }, modifier = Modifier.weight(1f)) {
                            Text(stringResource(id = R.string.diag_report_view), maxLines = 1)
                        }
                    }
                }
                if (captures.isEmpty()) {
                    Text(stringResource(id = R.string.diag_capture_empty), style = MaterialTheme.typography.bodySmall)
                } else {
                    val captureDateFmt = remember { SimpleDateFormat("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID")) }
                    captures.take(10).forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .sizeIn(minHeight = 48.dp)
                                .clickable(indication = LocalIndication.current, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { selectedCapture = entry }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(
                                    id = R.string.diag_capture_item_fmt,
                                    entry.displayName,
                                    captureDateFmt.format(Date(entry.dateAddedEpochSeconds * 1000)),
                                    entry.sizeBytes
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.sizeIn(minWidth = 20.dp, minHeight = 20.dp)
                            )
                        }
                    }
                    if (captures.size > 10) {
                        Text(stringResource(id = R.string.diag_capture_more_fmt, captures.size - 10), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        VaultCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(id = R.string.diag_manual_verify_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(id = R.string.diag_manual_step1))
                Text(stringResource(id = R.string.diag_manual_step2))
                Text(stringResource(id = R.string.diag_manual_step3))
                Text(stringResource(id = R.string.diag_manual_step4))
                Text(stringResource(id = R.string.diag_manual_step5))
            }
        }

    }
    }
}

/** Jumlah baris judul temuan yang ditampilkan di kartu hasil terbaru (sisanya ada di pratinjau/berkas). */
private const val REPORT_FINDINGS_SHOWN = 5

/**
 * [Pending queue P3 #6, dituntaskan 2026-08-22] Sebelumnya cuma tampilkan
 * `WorkInfo.state` mentah -- tidak jelas apakah state itu MEMANG
 * merefleksikan toggle Auto-Sort user (SettingsRepository, sumber
 * kebenaran UI Pengaturan) atau WorkManager belum sempat sinkron, dan
 * tidak ada info kapan scan berikutnya benar-benar akan jalan. Sekarang
 * 3 hal ditampilkan terpisah & eksplisit: (1) toggle tersimpan di
 * DataStore, (2) state WorkManager APA ADANYA (bisa beda sesaat dari
 * toggle kalau baru saja diubah, WorkManager punya latency propagasi),
 * (3) `nextScheduleTimeMillis` (androidx.work 2.9.1+) -- `Long.MAX_VALUE`
 * berarti tidak ada jadwal berikut yang diketahui (worker CANCELLED atau
 * one-shot beres), diformat sbg teks "tidak diketahui" alih-alih angka
 * mentah yang membingungkan.
 */
private suspend fun readWorkStatus(
    context: Context,
    toggleFmt: String,
    toggleOnText: String,
    toggleOffText: String,
    noneText: String,
    workInfoFmt: String,
    nextRunUnknownText: String,
    checkedFmt: String,
    errorFmt: String
): String {
    return try {
        val autoSortEnabled = SettingsRepository(context).getAutoSortEnabled()
        val toggleLine = String.format(toggleFmt, if (autoSortEnabled) toggleOnText else toggleOffText)

        val infos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(AutoSortWorker.WORK_NAME)
            .get()
        val fmt = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"))
        val workInfoLine = if (infos.isNullOrEmpty()) {
            noneText
        } else {
            val info: WorkInfo = infos.first()
            val nextRunText = if (info.nextScheduleTimeMillis != Long.MAX_VALUE) {
                fmt.format(Date(info.nextScheduleTimeMillis))
            } else {
                nextRunUnknownText
            }
            String.format(workInfoFmt, info.state, info.runAttemptCount, nextRunText)
        }
        val checkedLine = String.format(checkedFmt, fmt.format(Date()))

        "$toggleLine\n\n$workInfoLine\n\n$checkedLine"
    } catch (e: Exception) {
        String.format(errorFmt, e.message)
    }
}
