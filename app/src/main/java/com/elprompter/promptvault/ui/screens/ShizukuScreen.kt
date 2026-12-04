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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.elprompter.promptvault.R
import com.elprompter.promptvault.shizuku.ShizukuManager
import com.elprompter.promptvault.ui.components.SectionHeader
import com.elprompter.promptvault.ui.components.ToggleRow
import com.elprompter.promptvault.ui.components.VaultCard
import com.elprompter.promptvault.ui.components.VaultTopBar
import com.elprompter.promptvault.ui.components.WarningBanner

/**
 * Nama rute layar Shizuku. Dideklarasikan di sini (bukan di `Routes`, Navigation.kt) supaya batch 1.0.74 tetap di
 * batas 8 file; pindahkan ke `Routes` bila batch berikutnya menyentuh Navigation.kt.
 */
const val ROUTE_SHIZUKU = "shizuku"

/**
 * [Batch 1.0.74] Halaman Shizuku TERPISAH dari Pengaturan umum. Isi: (1) indikator izin Shizuku, (2) path direktori
 * tujuan Shizuku (toggle + path). Sebelumnya (1) dan (2) satu kartu di Pengaturan: tombol izin berdampingan dengan
 * toggle yang mewajibkan path, sehingga mengaktifkan izin mudah berujung mode path aktif. Kini izin berdiri sendiri;
 * toggle path tidak berefek sebelum path disimpan (lihat `FileSorter.scanAndSort`).
 *
 * [Batch 1.0.76] Kartu snapshot perizinan `dumpsys` (log `diag_perm_*`) dihapus atas permintaan user; kartu status
 * kini menampilkan indikator izin Diberikan / Belum diberikan / Tidak diketahui ([ShizukuManager.Status.permissionGranted]).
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
    onRecheckStatus: () -> Unit,
    onOpenShizukuApp: () -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    // Segarkan status saat halaman dibuka supaya indikator izin tidak basi (aman: sama dengan tombol "Cek Ulang Status").
    LaunchedEffect(Unit) { onRefreshStatus() }
    // Batch 1.0.102: izin biasanya diberikan di aplikasi Shizuku lalu user kembali ke sini -> segarkan otomatis saat kembali.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { onRefreshStatus() }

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

            // (1) Indikator izin -- berdiri sendiri, TIDAK mengubah mode sortir.
            VaultCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(
                        title = stringResource(id = R.string.shizuku_perm_title),
                        description = stringResource(id = R.string.shizuku_perm_desc)
                    )
                    val (permLabel, permColor) = when (shizukuStatus.permissionGranted) {
                        true -> stringResource(R.string.shizuku_perm_granted) to colors.primary
                        false -> stringResource(R.string.shizuku_perm_denied) to colors.error
                        null -> stringResource(R.string.shizuku_perm_unknown) to colors.onSurfaceVariant
                    }
                    Text(
                        stringResource(R.string.shizuku_perm_indicator_fmt, permLabel),
                        style = MaterialTheme.typography.titleMedium,
                        color = permColor
                    )
                    // Rincian koneksi hanya bila ada yang perlu diketahui (READY dan izin-ditolak sudah jelas dari indikator).
                    val detailLabel: String? = when (shizukuStatus) {
                        ShizukuManager.Status.READY, ShizukuManager.Status.PERMISSION_DENIED -> null
                        ShizukuManager.Status.BINDING -> stringResource(R.string.settings_shizuku_status_binding)
                        ShizukuManager.Status.NOT_RUNNING -> stringResource(R.string.settings_shizuku_status_not_running)
                        ShizukuManager.Status.NOT_INSTALLED -> stringResource(R.string.settings_shizuku_status_not_installed)
                        ShizukuManager.Status.ERROR -> stringResource(R.string.settings_shizuku_status_error)
                    }
                    if (detailLabel != null) {
                        Text(
                            stringResource(R.string.settings_shizuku_status_fmt, detailLabel),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (shizukuStatus.permissionGranted != true) {
                            OutlinedButton(
                                onClick = onRequestPermission,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                            ) { Text(stringResource(R.string.settings_shizuku_request_permission)) }
                        }
                        if (shizukuStatus.permissionGranted != true) {
                            OutlinedButton(
                                onClick = onOpenShizukuApp,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                            ) { Text(stringResource(R.string.shizuku_open_app_button)) }
                        }
                        OutlinedButton(
                            onClick = onRecheckStatus,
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
        }
    }
}
