package com.elprompter.promptvault.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.R
import com.elprompter.promptvault.shizuku.ShizukuManager
import com.elprompter.promptvault.ui.components.SectionHeader
import com.elprompter.promptvault.ui.components.ToggleRow
import com.elprompter.promptvault.ui.components.VaultCard
import com.elprompter.promptvault.ui.components.VaultTopBar
import com.elprompter.promptvault.ui.components.WarningBanner
import com.elprompter.promptvault.util.DiagnosticCaptureStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Nama rute layar Shizuku. Dideklarasikan di sini (bukan di `Routes`, Navigation.kt) supaya batch 1.0.74 tetap di
 * batas 8 file; pindahkan ke `Routes` bila batch berikutnya menyentuh Navigation.kt.
 */
const val ROUTE_SHIZUKU = "shizuku"

/**
 * [Batch 1.0.74] Halaman Shizuku TERPISAH dari Pengaturan umum. Isi: (1) status + izin Shizuku, (2) path direktori
 * tujuan Shizuku (toggle + path), (3) snapshot perizinan `dumpsys` (sekali jalan, baca-saja). Sebelumnya (1) dan (2)
 * satu kartu di Pengaturan: tombol izin berdampingan dengan toggle yang mewajibkan path, sehingga mengaktifkan izin
 * mudah berujung mode path aktif. Kini izin berdiri sendiri; toggle path tidak berefek sebelum path disimpan
 * (lihat `FileSorter.scanAndSort`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShizukuScreen(
    shizukuStatus: ShizukuManager.Status,
    useShizuku: Boolean,
    shizukuDestPath: String?,
    onUseShizukuChanged: (Boolean) -> Unit,
    onShizukuDestPathChanged: (String) -> Unit,
    onRequestPermission: () -> Unit,
    onRefreshStatus: () -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var dumpBusy by remember { mutableStateOf(false) }
    var dumpStatus by remember { mutableStateOf("") }
    val runningText = stringResource(id = R.string.diag_capture_running)
    val savedFmt = stringResource(id = R.string.diag_capture_saved_fmt)
    val notReadyText = stringResource(id = R.string.diag_capture_err_not_ready)
    val rejectedText = stringResource(id = R.string.diag_capture_err_rejected)
    val serviceFmt = stringResource(id = R.string.diag_capture_err_service_fmt)
    val storageText = stringResource(id = R.string.diag_capture_err_storage)
    val onCollectPermissions: () -> Unit = {
        scope.launch {
            dumpBusy = true
            dumpStatus = runningText
            val result = withContext(Dispatchers.IO) { DiagnosticCaptureStore.capturePermissions(context) }
            dumpStatus = when (result.outcome) {
                DiagnosticCaptureStore.Outcome.SAVED -> String.format(savedFmt, result.fileName.orEmpty())
                DiagnosticCaptureStore.Outcome.SHIZUKU_NOT_READY -> notReadyText
                DiagnosticCaptureStore.Outcome.REJECTED -> rejectedText
                DiagnosticCaptureStore.Outcome.SERVICE_ERROR -> String.format(serviceFmt, result.detail.orEmpty())
                DiagnosticCaptureStore.Outcome.STORAGE_FAILED -> storageText
            }
            dumpBusy = false
        }
    }

    Scaffold(
        topBar = { VaultTopBar(title = stringResource(id = R.string.shizuku_title), onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(id = R.string.shizuku_intro), style = MaterialTheme.typography.bodyMedium)

            // (1) Status & izin -- berdiri sendiri, TIDAK mengubah mode sortir.
            VaultCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(
                        title = stringResource(id = R.string.shizuku_perm_title),
                        description = stringResource(id = R.string.shizuku_perm_desc)
                    )
                    val (statusLabel, statusColor) = when (shizukuStatus) {
                        ShizukuManager.Status.READY -> stringResource(R.string.settings_shizuku_status_ready) to colors.primary
                        ShizukuManager.Status.BINDING -> stringResource(R.string.settings_shizuku_status_binding) to colors.tertiary
                        ShizukuManager.Status.PERMISSION_DENIED -> stringResource(R.string.settings_shizuku_status_permission_denied) to colors.error
                        ShizukuManager.Status.NOT_RUNNING -> stringResource(R.string.settings_shizuku_status_not_running) to colors.error
                        ShizukuManager.Status.NOT_INSTALLED -> stringResource(R.string.settings_shizuku_status_not_installed) to colors.onSurfaceVariant
                        ShizukuManager.Status.ERROR -> stringResource(R.string.settings_shizuku_status_error) to colors.error
                    }
                    Text(
                        stringResource(R.string.settings_shizuku_status_fmt, statusLabel),
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (shizukuStatus != ShizukuManager.Status.READY) {
                            OutlinedButton(
                                onClick = onRequestPermission,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                            ) { Text(stringResource(R.string.settings_shizuku_request_permission)) }
                        }
                        OutlinedButton(
                            onClick = onRefreshStatus,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurfaceVariant)
                        ) { Text(stringResource(R.string.settings_shizuku_recheck_status)) }
                    }
                }
            }

            // (2) Path direktori tujuan -- toggle + path. Toggle ON tanpa path tersimpan = sortir tetap langsung.
            VaultCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleRow(
                        label = stringResource(R.string.shizuku_dest_toggle),
                        checked = useShizuku,
                        onCheckedChange = onUseShizukuChanged,
                        style = MaterialTheme.typography.titleMedium,
                        accentColor = colors.primary
                    )
                    val savedPath = shizukuDestPath.orEmpty()
                    val stateText = when {
                        !useShizuku -> stringResource(R.string.shizuku_dest_state_off)
                        savedPath.isBlank() -> stringResource(R.string.shizuku_dest_state_blank)
                        else -> stringResource(R.string.shizuku_dest_state_on_fmt, savedPath)
                    }
                    Text(stateText, style = MaterialTheme.typography.bodySmall)
                    WarningBanner(stringResource(R.string.settings_shizuku_path_warning))
                    var pathText by remember(shizukuDestPath) { mutableStateOf(savedPath) }
                    OutlinedTextField(
                        value = pathText,
                        onValueChange = { pathText = it },
                        label = { Text(stringResource(R.string.settings_shizuku_path_label)) },
                        placeholder = { Text(stringResource(R.string.settings_shizuku_path_placeholder)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { onShizukuDestPathChanged(pathText) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                    ) { Text(stringResource(R.string.settings_shizuku_save_path)) }
                }
            }

            // (3) Perizinan dumpsys -- snapshot sekali jalan lewat service Shizuku (hanya saat READY).
            VaultCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(
                        title = stringResource(id = R.string.shizuku_dump_title),
                        description = stringResource(id = R.string.shizuku_dump_desc)
                    )
                    val ready = shizukuStatus == ShizukuManager.Status.READY
                    if (!ready) {
                        Text(
                            stringResource(id = R.string.shizuku_dump_not_ready),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error
                        )
                    }
                    OutlinedButton(
                        onClick = onCollectPermissions,
                        enabled = ready && !dumpBusy,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                    ) { Text(stringResource(id = R.string.shizuku_dump_button)) }
                    if (dumpStatus.isNotEmpty()) {
                        Text(dumpStatus, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
