package com.elprompter.promptvault.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.R
import com.elprompter.promptvault.data.ConflictStrategy
import com.elprompter.promptvault.data.SettingsRepository
import com.elprompter.promptvault.ui.MainViewModel
import com.elprompter.promptvault.update.DownloadState
import com.elprompter.promptvault.update.GithubAssetDto
import com.elprompter.promptvault.update.UpdateCheckResult
import com.elprompter.promptvault.util.RuleConfigFile
import com.elprompter.promptvault.ui.components.GroupedList
import com.elprompter.promptvault.ui.components.GroupedListRow
import com.elprompter.promptvault.ui.components.SectionHeader
import com.elprompter.promptvault.ui.components.SectionLabel
import com.elprompter.promptvault.ui.components.ToggleRow
import com.elprompter.promptvault.ui.components.VaultActionSheet
import com.elprompter.promptvault.ui.components.VaultCard
import com.elprompter.promptvault.ui.components.VaultTopBar
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentIntervalMinutes: Int,
    onIntervalSelected: (Int) -> Unit,
    // [Fix Auto-Sort ON/OFF, 2026-08-21] Master switch scheduler background.
    autoSortEnabled: Boolean,
    onAutoSortEnabledChanged: (Boolean) -> Unit,
    currentConflictStrategy: ConflictStrategy,
    onConflictStrategySelected: (ConflictStrategy) -> Unit,
    currentScanConcurrency: Int,
    onScanConcurrencySelected: (Int) -> Unit,
    // [Batch 1.0.29] Export = file konfigurasi (SAF CreateDocument), bukan teks clipboard; callback
    // menerima jumlah rule tersimpan (null = gagal). Import file menerima format baru + array JSON lama.
    onExportRulesToFile: (Uri, (Int?) -> Unit) -> Unit,
    onImportRequested: (String, (RuleConfigFile.ImportFileOutcome) -> Unit) -> Unit,
    onImportRulesFromFile: (Uri, (RuleConfigFile.ImportFileOutcome) -> Unit) -> Unit,
    safTreeUri: String?,
    safAccessLost: Boolean,
    onPickSafFolder: () -> Unit,
    onClearSafFolder: () -> Unit,
    // [Fitur baru 2026-08-18, "selamatkan uninstall"] Tawaran restore
    // config lama (rule/log/riwayat) terdeteksi di folder tujuan kustom
    // yang baru dipilih -- lihat FileSorter.peekVaultBackup/MainViewModel.
    vaultRestoreOffer: MainViewModel.VaultRestoreOfferUi?,
    onConfirmVaultRestore: () -> Unit,
    onDismissVaultRestore: () -> Unit,
    // [Fitur baru, batch "Panduan User Baru" 2026-08-17] Entry point kedua ke
    // PanduanScreen (yang pertama ada di grouped menu Home) -- ditaruh di
    // sini juga krn Pengaturan adalah layar yang paling sering dibuka user
    // saat setup awal (SAF/Shizuku/konflik/interval), konteks paling wajar
    // utk menawarkan "baca panduan lengkap" tanpa harus balik ke Home dulu.
    onOpenPanduan: () -> Unit,
    // [Fitur baru 2026-08-19, Release Downloader Spec] In-app updater.
    updateCheckState: UpdateCheckResult?,
    downloadState: DownloadState,
    onCheckForUpdate: () -> Unit,
    onDismissUpdateCheck: () -> Unit,
    onDownloadUpdate: (GithubAssetDto) -> Unit,
    onInstallUpdate: (String) -> Unit,
    // [Fitur baru 2026-08-20] PAT GitHub opsional -- naikkan rate-limit
    // REST API 60/jam->5000/jam, TIDAK wajib diisi (repo publik).
    githubToken: String?,
    onGithubTokenChanged: (String) -> Unit,
    onClearGithubToken: () -> Unit,
    onBack: () -> Unit
) {
    var importText by remember { mutableStateOf("") }
    // [Fix audit P2 #UI-13, 2026-08-15] Sebelumnya String? polos ("$count rule
    // berhasil diimpor.") -- tidak ada perbedaan visual sukses/kosong/gagal.
    // Sekarang sealed state eksplisit + warna berbeda per kondisi.
    var importResult by remember { mutableStateOf<ImportResultUiState?>(null) }
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val uriHandler = LocalUriHandler.current
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    // [Batch 1.0.63] getString di lambda memakai LocalResources (configuration-aware); `context` tetap dipakai fileImportResultUi.
    val resources = LocalResources.current

    // [Batch 1.0.29] Backup/export rule = FILE konfigurasi di lokasi pilihan user. Teks panjang di
    // clipboard tidak selalu tersalin utuh sehingga rule lama ikut hilang saat dipulihkan.
    val exportRulesLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(RuleConfigFile.MIME_TYPE)
    ) { uri ->
        if (uri != null) {
            onExportRulesToFile(uri) { savedCount ->
                val message = if (savedCount != null) {
                    resources.getString(R.string.settings_backup_export_success_fmt, savedCount)
                } else {
                    resources.getString(R.string.settings_backup_export_failed)
                }
                scope.launch { snackbarHostState.showSnackbar(message) }
            }
        }
    }
    val importRulesFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportRulesFromFile(uri) { outcome -> importResult = fileImportResultUi(context, outcome) }
        }
    }

    // [Fitur baru 2026-08-18, "selamatkan uninstall"] Ditampilkan SEGERA
    // setelah user memilih folder tujuan kustom yang TERNYATA sudah pernah
    // dipakai app ini sebelumnya (root vault "PromptVault" + cermin backup
    // config masih ada di dalamnya) -- skenario utama: install ulang app.
    // Reuse VaultActionSheet yang sudah ada (pola konfirmasi standar app
    // ini), BUKAN AlertDialog baru.
    vaultRestoreOffer?.let { offer ->
        val fmt = remember { SimpleDateFormat("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID")) }
        VaultActionSheet(
            title = stringResource(R.string.settings_restore_title),
            message = stringResource(
                R.string.settings_restore_message,
                offer.rootFolderLabel,
                fmt.format(Date(offer.savedAtEpochMillis)),
                offer.ruleCount,
                offer.logCount,
                offer.historyCount
            ),
            confirmLabel = stringResource(R.string.settings_restore_confirm),
            dismissLabel = stringResource(R.string.settings_restore_dismiss),
            onConfirm = onConfirmVaultRestore,
            onDismiss = onDismissVaultRestore
        )
    }

    @Composable
    fun chipColors(dangerAccent: Boolean = false) = FilterChipDefaults.filterChipColors(
        selectedContainerColor = if (dangerAccent) colors.error else colors.primary,
        selectedLabelColor = if (dangerAccent) colors.onError else colors.onPrimary
    )

    Scaffold(
        topBar = { VaultTopBar(title = stringResource(R.string.settings_title), onBack = onBack) },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(snackbarData = data, containerColor = colors.primary, contentColor = colors.onPrimary)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // [Batch 1.0.81] Hierarki Pengaturan 3 tingkat: judul layar (top bar) > label kelompok ([SectionLabel], aksen primary)
            // > kartu (judul + deskripsi + kontrol). Dulu 3 blok teks/chip lepas di atas latar bercampur dengan kartu, tombol Panduan
            // besar membuka halaman, dan semua blok sejajar tanpa kelompok. Kini 5 kelompok berurutan dari yang paling sering dipakai:
            // Otomatisasi, Pemindahan File, Cadangan & Pemulihan, Lanjutan, Bantuan & Pembaruan (sejak Batch 1.0.82: Pembaruan paling atas, Bantuan tanpa kartu update). Semua kontrol/callback TIDAK berubah,
            // hanya dibungkus kartu dan dipindah urutannya. Panduan pindah dari tombol paling atas ke baris di kelompok Bantuan (tetap
            // ada juga di menu Beranda).
            // [Batch 1.0.82] Kartu Pembaruan Aplikasi dipindah dari dasar layar (dulu paling bawah di kelompok Bantuan, harus
            // menggulir melewati ~6 kartu) ke kelompok pertama. Aksi utama (cek/unduh/pasang) di atas, token GitHub opsional
            // dilipat di bawahnya. Beranda menampilkan kartu kecil "Update vX" yang membuka layar ini bila ada rilis baru.
            SettingsGroup(stringResource(R.string.settings_group_update)) {
                VaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = colors.primary)
                            Text(stringResource(R.string.settings_update_section_title), style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            stringResource(R.string.settings_update_section_desc),
                            style = MaterialTheme.typography.bodySmall
                        )

                        when (val state = updateCheckState) {
                            null -> {
                                OutlinedButton(
                                    onClick = onCheckForUpdate,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(stringResource(R.string.settings_update_check_button)) }
                            }
                            is UpdateCheckResult.Checking -> {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text(stringResource(R.string.settings_update_checking), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            is UpdateCheckResult.UpToDate -> {
                                Text(
                                    stringResource(R.string.settings_update_uptodate_fmt, state.currentVersion),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.primary
                                )
                                OutlinedButton(onClick = onDismissUpdateCheck, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.settings_update_close))
                                }
                            }
                            is UpdateCheckResult.NoApkAsset -> {
                                Text(
                                    stringResource(R.string.settings_update_no_apk_fmt, state.latestVersion),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.tertiary
                                )
                                OutlinedButton(onClick = onDismissUpdateCheck, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.settings_update_close))
                                }
                            }
                            is UpdateCheckResult.Error -> {
                                Text(state.message, style = MaterialTheme.typography.bodySmall, color = colors.error)
                                OutlinedButton(onClick = onCheckForUpdate, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.settings_update_retry))
                                }
                            }
                            is UpdateCheckResult.UpdateAvailable -> {
                                Text(
                                    stringResource(R.string.settings_update_available_fmt, state.latestVersion, state.currentVersion),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.primary
                                )
                                // Instruksi user 2026-08-21: jangan cuma banding
                                // nomor versi -- tampilkan potongan `body` rilis
                                // GitHub (`releaseNotes`, sudah ada di model sejak
                                // awal tapi belum pernah dirender). Dibatasi
                                // maxLines=4 (release notes markdown mentah bisa
                                // panjang) + tautan buka rilis lengkap di browser.
                                if (state.releaseNotes.isNotBlank()) {
                                    Text(
                                        state.releaseNotes.trim(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    TextButton(onClick = { uriHandler.openUri(state.releaseUrl) }) {
                                        Text(stringResource(R.string.settings_update_view_full_notes))
                                    }
                                }
                                when (val dl = downloadState) {
                                    is DownloadState.Idle -> {
                                        Button(
                                            onClick = { onDownloadUpdate(state.asset) },
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                                            modifier = Modifier.fillMaxWidth()
                                        ) { Text(stringResource(R.string.settings_update_download_install)) }
                                    }
                                    is DownloadState.Downloading -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (dl.percent in 0..100) {
                                                LinearProgressIndicator(
                                                    progress = { dl.percent / 100f },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Text(stringResource(R.string.settings_update_progress_percent_fmt, dl.percent, dl.bytesRead / 1024), style = MaterialTheme.typography.bodySmall)
                                            } else {
                                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                                Text(stringResource(R.string.settings_update_progress_bytes_fmt, dl.bytesRead / 1024), style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                    is DownloadState.Completed -> {
                                        Button(
                                            onClick = { onInstallUpdate(dl.filePath) },
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                                            modifier = Modifier.fillMaxWidth()
                                        ) { Text(stringResource(R.string.settings_update_install_now)) }
                                    }
                                    is DownloadState.Failed -> {
                                        Text(dl.message, style = MaterialTheme.typography.bodySmall, color = colors.error)
                                        OutlinedButton(
                                            onClick = { onDownloadUpdate(state.asset) },
                                            modifier = Modifier.fillMaxWidth()
                                        ) { Text(stringResource(R.string.settings_update_retry_download)) }
                                    }
                                }
                            }
                        }
                        // [Batch 1.0.82] Token GitHub itu OPSIONAL dan jarang dipakai (repo publik): dilipat di bawah aksi utama supaya
                        // tombol "Cek Pembaruan" / "Unduh" langsung terlihat tanpa melewati kolom token + keterangannya.
                        var tokenExpanded by remember { mutableStateOf(false) }
                        TextButton(onClick = { tokenExpanded = !tokenExpanded }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                stringResource(R.string.settings_update_token_toggle),
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                if (tokenExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant
                            )
                        }
                        if (tokenExpanded) {
                            // [Fitur baru 2026-08-20] UI input PAT GitHub -- titik ekstensi
                            // yang sudah disiapkan sejak v8.5.0 (UpdateRepository.checkLatestRelease/
                            // downloadApk sudah terima parameter githubToken: String? = null,
                            // 0 baris diubah di UpdateRepository.kt batch ini). Opsional murni --
                            // repo publik, rate-limit default 60/jam cukup utk pemakaian normal.
                            // [Batch 1.0.66] Field token memakai API berbasis TextFieldState: kelas
                            // VisualTransformation/PasswordVisualTransformation deprecated di Compose 1.13
                            // (pengganti resmi: OutlinedSecureTextField). `remember(githubToken)` dipertahankan
                            // agar isi field ter-reset saat token tersimpan berubah, seperti sebelumnya.
                            val tokenState = remember(githubToken) { TextFieldState(githubToken.orEmpty()) }
                            val tokenInput = tokenState.text.toString()
                            var tokenVisible by remember { mutableStateOf(false) }
                            OutlinedSecureTextField(
                                state = tokenState,
                                label = { Text(stringResource(R.string.settings_update_token_label)) },
                                placeholder = { Text(stringResource(R.string.settings_update_token_placeholder)) },
                                textObfuscationMode = if (tokenVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                trailingIcon = {
                                    IconButton(onClick = { tokenVisible = !tokenVisible }) {
                                        Icon(Icons.Filled.VpnKey, contentDescription = null, tint = colors.onSurfaceVariant)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                stringResource(R.string.settings_update_token_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { onGithubTokenChanged(tokenInput) },
                                    enabled = tokenInput.isNotBlank() && tokenInput != githubToken.orEmpty(),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                                    modifier = Modifier.weight(1f)
                                ) { Text(stringResource(R.string.action_save)) }
                                if (!githubToken.isNullOrBlank()) {
                                    OutlinedButton(
                                        onClick = { tokenState.clearText(); onClearGithubToken() },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
                                        modifier = Modifier.weight(1f)
                                    ) { Text(stringResource(R.string.action_delete)) }
                                }
                            }
                        }
                    }
                }
            }

            SettingsGroup(stringResource(R.string.settings_group_automation)) {
                // [Fix Auto-Sort ON/OFF, 2026-08-21] Master switch SEBELUM interval (interval tetap bisa diubah saat OFF, tapi tidak
                // menjadwalkan apa-apa sampai toggle ini ON lagi). `ToggleRow` bersama: style titleMedium & accentColor dipass eksplisit.
                VaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ToggleRow(
                                label = stringResource(R.string.settings_autosort_title),
                                checked = autoSortEnabled,
                                onCheckedChange = onAutoSortEnabledChanged,
                                style = MaterialTheme.typography.titleMedium,
                                accentColor = colors.primary
                            )
                            Text(
                                if (autoSortEnabled) stringResource(R.string.settings_autosort_desc_on) else stringResource(R.string.settings_autosort_desc_off),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        HorizontalDivider(color = colors.outline, thickness = 1.dp)
                        SectionHeader(
                            title = stringResource(R.string.settings_interval_section_title),
                            description = stringResource(R.string.settings_interval_section_desc),
                            spacing = 4.dp
                        )
                        // [Batch 1.0.129] Satu baris, tiap chip berbagi lebar (tanpa chip yatim di baris kedua).
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(CHIP_GAP)) {
                            SettingsRepository.ALLOWED_INTERVALS.forEach { minutes ->
                                OptionChip(
                                    selected = minutes == currentIntervalMinutes,
                                    onClick = { onIntervalSelected(minutes) },
                                    label = if (minutes < 60) stringResource(R.string.settings_interval_unit_minutes_fmt, minutes)
                                    else stringResource(R.string.settings_interval_unit_hours_fmt, minutes / 60),
                                    colors = chipColors()
                                )
                            }
                        }
                    }
                }
            }

            SettingsGroup(stringResource(R.string.settings_group_move)) {
                VaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = stringResource(R.string.settings_conflict_section_title),
                            description = stringResource(R.string.settings_conflict_section_desc),
                            spacing = 4.dp
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(CHIP_GAP)) {
                            val conflictLabels = mapOf(
                                ConflictStrategy.RENAME to stringResource(R.string.settings_conflict_rename),
                                ConflictStrategy.SKIP to stringResource(R.string.settings_conflict_skip),
                                ConflictStrategy.OVERWRITE to stringResource(R.string.settings_conflict_overwrite)
                            )
                            conflictLabels.forEach { (strategy, label) ->
                                OptionChip(
                                    selected = strategy == currentConflictStrategy,
                                    onClick = { onConflictStrategySelected(strategy) },
                                    label = label,
                                    colors = chipColors(dangerAccent = strategy == ConflictStrategy.OVERWRITE),
                                    weight = if (strategy == ConflictStrategy.RENAME) CHIP_WEIGHT_WIDE else 1f
                                )
                            }
                        }
                        if (currentConflictStrategy == ConflictStrategy.OVERWRITE) {
                            Text(
                                stringResource(R.string.settings_conflict_overwrite_warning),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.error
                            )
                        }
                    }
                }
                VaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = stringResource(R.string.settings_saf_section_title),
                            description = stringResource(R.string.settings_saf_section_desc)
                        )
                        if (safTreeUri != null) {
                            Text(
                                stringResource(R.string.settings_saf_active_folder_fmt, friendlySafFolderLabel(safTreeUri)),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.primary
                            )
                            // [Baru 2026-08-17 v2, temuan user saat diskusi duplikat
                            // root] Kalau folder yang dipilih adalah "Documents" ITU
                            // SENDIRI (bukan subfolder di dalamnya) -- path fisiknya
                            // SAMA PERSIS dengan "Documents/PromptVault/logs/" yang
                            // dipakai CrashLogger.kt (lewat MediaStore, subsistem
                            // BEDA dari SAF). Dua subsistem storage berbeda menulis
                            // ke folder bernama sama di lokasi sama -> potensi
                            // staleness silang tambahan. resolveCanonicalRootDirSaf
                            // di FileSorter SUDAH menangani (konvergen otomatis kalau
                            // sampai terjadi duplikat) -- ini cuma info pencegahan
                            // supaya user TAHU opsinya, bukan blocking/error.
                            if (isSafRootDocumentsFolder(safTreeUri)) {
                                Text(
                                    stringResource(R.string.settings_saf_documents_warning),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.tertiary
                                )
                            }
                            // [fix audit P0 #1/#2, 2026-08-12] Sebelumnya akses hilang
                            // cuma ketahuan diam-diam lewat Log setelah scan gagal --
                            // sekarang ditampilkan LANGSUNG di kartu ini (dicek reaktif
                            // di MainViewModel setiap URI berubah, termasuk saat app
                            // baru dibuka) supaya user tahu SEBELUM scan berikutnya.
                            if (safAccessLost) {
                                Text(
                                    stringResource(R.string.settings_saf_access_lost_warning),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.error
                                )
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = onPickSafFolder,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                                ) { Text(stringResource(R.string.settings_saf_change_folder)) }
                                OutlinedButton(
                                    onClick = onClearSafFolder,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error)
                                ) { Text(stringResource(R.string.settings_saf_reset_folder)) }
                            }
                        } else {
                            OutlinedButton(
                                onClick = onPickSafFolder,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                            ) { Text(stringResource(R.string.settings_saf_pick_folder)) }
                        }
                    }
                }
            }

            SettingsGroup(stringResource(R.string.settings_group_backup)) {
                VaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = stringResource(R.string.settings_backup_section_title),
                            description = stringResource(R.string.settings_backup_section_desc)
                        )
                        OutlinedButton(
                            onClick = { exportRulesLauncher.launch(RuleConfigFile.suggestedFileName(System.currentTimeMillis())) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                        ) {
                            Text(stringResource(R.string.settings_backup_export_file))
                        }
                    }
                }
                VaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = stringResource(R.string.settings_import_section_title),
                            description = stringResource(R.string.settings_import_section_desc)
                        )
                        OutlinedButton(
                            onClick = { importRulesFileLauncher.launch(arrayOf(RuleConfigFile.ANY_MIME_TYPE)) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                        ) { Text(stringResource(R.string.settings_import_pick_file)) }
                        // [Batch 1.0.128] Refaktor kartu tahap 3: alur utama impor = pilih file (tombol di atas). Kolom tempel JSON lama +
                        // tombol Import (dulu selalu tampil, tombol Import nonaktif hampir selalu) dilipat di bawah satu baris, pola yang
                        // sama dengan "Opsi lanjutan: token GitHub". Isi kolom tetap terjaga saat dilipat (importText ada di luar lipatan).
                        var pasteExpanded by remember { mutableStateOf(false) }
                        TextButton(onClick = { pasteExpanded = !pasteExpanded }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                stringResource(R.string.settings_import_paste_toggle),
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                if (pasteExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant
                            )
                        }
                        if (pasteExpanded) {
                            OutlinedTextField(
                                value = importText,
                                onValueChange = { importText = it },
                                label = { Text(stringResource(R.string.settings_import_field_label)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onImportRequested(importText) { outcome ->
                                        importResult = fileImportResultUi(context, outcome)
                                        // Kosongkan field HANYA kalau ada rule yang masuk atau teksnya valid-kosong
                                        // (biar user bisa perbaiki teks yang salah tanpa ngetik ulang dari nol).
                                        if (outcome is RuleConfigFile.ImportFileOutcome.Imported ||
                                            outcome == RuleConfigFile.ImportFileOutcome.EmptyFile
                                        ) {
                                            importText = ""
                                        }
                                    }
                                },
                                enabled = importText.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                            ) { Text(stringResource(R.string.settings_import_button)) }
                        }
                        importResult?.let { result ->
                            Text(
                                result.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = when (result) {
                                    is ImportResultUiState.Success -> colors.primary
                                    is ImportResultUiState.Warning -> colors.tertiary
                                    is ImportResultUiState.Error -> colors.error
                                }
                            )
                        }
                    }
                }
            }

            SettingsGroup(stringResource(R.string.settings_group_advanced)) {
                // [Technical debt #4, dieksekusi 2026-08-13] Dulu SCAN_CONCURRENCY hardcode 6 di FileSorter.kt. Configurable di sini,
                // default tetap 6 (SettingsRepository.DEFAULT_SCAN_CONCURRENCY), jadi user yang tidak membuka kartu ini tidak terdampak.
                VaultCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = stringResource(R.string.settings_concurrency_section_title),
                            description = stringResource(R.string.settings_concurrency_section_desc),
                            spacing = 4.dp
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(CHIP_GAP)) {
                            SettingsRepository.ALLOWED_SCAN_CONCURRENCY.forEach { value ->
                                val isDefault = value == SettingsRepository.DEFAULT_SCAN_CONCURRENCY
                                OptionChip(
                                    selected = value == currentScanConcurrency,
                                    onClick = { onScanConcurrencySelected(value) },
                                    label = if (isDefault) stringResource(R.string.settings_concurrency_default_fmt, value)
                                    else stringResource(R.string.settings_concurrency_value_fmt, value),
                                    colors = chipColors(),
                                    weight = if (isDefault) CHIP_WEIGHT_DEFAULT else 1f
                                )
                            }
                        }
                    }
                }
            }

            SettingsGroup(stringResource(R.string.settings_group_help)) {
                GroupedList(
                    rows = listOf(
                        { GroupedListRow(Icons.AutoMirrored.Filled.HelpOutline, stringResource(R.string.pandu_title), colors.tertiary, onOpenPanduan) }
                    )
                )
            }
        }
    }
}

/**
 * [Batch 1.0.81] Satu kelompok Pengaturan: [SectionLabel] di atas, lalu kartu-kartunya. Jarak 4dp + padding vertikal 4dp
 * bawaan `VaultCard` = jarak tampak 8dp label -> kartu dan 12dp antar-kartu; jarak antar-kelompok 16dp + 4dp + 4dp = 24dp.
 */
@Composable
private fun SettingsGroup(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionLabel(label)
        content()
    }
}

/** Status hasil import rule, dipisah biar warna/pesan tidak ambigu (fix #UI-13). */
private sealed class ImportResultUiState(val message: String) {
    class Success(message: String) : ImportResultUiState(message)
    class Warning(message: String) : ImportResultUiState(message)
    class Error(message: String) : ImportResultUiState(message)
}

/** [Batch 1.0.29] Pesan UI untuk hasil import dari file konfigurasi; rule yang ditolak validasi selalu dilaporkan. */
private fun fileImportResultUi(context: Context, outcome: RuleConfigFile.ImportFileOutcome): ImportResultUiState = when (outcome) {
    is RuleConfigFile.ImportFileOutcome.Imported -> when {
        outcome.importedCount == 0 ->
            ImportResultUiState.Warning(context.getString(R.string.settings_import_file_none_valid))
        outcome.recoveredFromDamage ->
            ImportResultUiState.Warning(context.getString(R.string.settings_import_recovered_fmt, outcome.importedCount))
        outcome.skippedInvalid > 0 ->
            ImportResultUiState.Warning(
                context.getString(R.string.settings_import_file_partial_fmt, outcome.importedCount, outcome.skippedInvalid)
            )
        else -> ImportResultUiState.Success(context.getString(R.string.settings_import_file_success_fmt, outcome.importedCount))
    }
    RuleConfigFile.ImportFileOutcome.EmptyFile -> ImportResultUiState.Warning(context.getString(R.string.settings_import_empty))
    RuleConfigFile.ImportFileOutcome.Invalid -> ImportResultUiState.Error(context.getString(R.string.settings_import_file_invalid))
    is RuleConfigFile.ImportFileOutcome.UnsupportedVersion ->
        ImportResultUiState.Error(context.getString(R.string.settings_import_file_unsupported_fmt, outcome.version))
    RuleConfigFile.ImportFileOutcome.Failed -> ImportResultUiState.Error(context.getString(R.string.settings_import_file_failed))
}

/**
 * [SAF] URI tree SAF berbentuk mis. "content://.../tree/primary%3ADownload%2FFoo"
 * -- tidak informatif ditampilkan mentah ke user non-teknis. Fungsi murni &
 * private -- kalau decode gagal/format tidak dikenali, tampilkan hasil decode
 * apa adanya daripada crash layar Pengaturan.
 *
 * [Fix audit P2 #UI-11, 2026-08-15] Versi LAMA cuma ambil bagian setelah ':'
 * TERAKHIR di seluruh string -- root/provider (mis. "primary" vs id kartu SD
 * lain) hilang total dari label. Dua folder di ROOT/PROVIDER BERBEDA tapi
 * path akhir sama (mis. "Download/Foo" di penyimpanan internal DAN di kartu
 * SD) akan tampil IDENTIK, ambigu bagi user yang punya lebih dari satu
 * penyimpanan. Sekarang: ambil segmen SETELAH "/tree/" dulu (root:path tetap
 * satu kesatuan, tidak ikut ':' dalam skema "content://"), root & path
 * relatif SAMA-SAMA ditampilkan (path duluan, root dlm kurung; Batch 1.0.131: kecuali penyimpanan utama) -- tetap
 * ringkas tapi tidak lagi kehilangan konteks.
 */
private fun friendlySafFolderLabel(treeUri: String): String {
    val decoded = runCatching { Uri.decode(treeUri) }.getOrDefault(treeUri)
    // Provider tree URI standar berakhir dgn segmen "root:path/relatif" tepat
    // setelah "/tree/" (mis. ".../tree/primary:Download/Foo", atau
    // ".../tree/1234-5678:Download/Foo" utk kartu SD). Ambil segmen SETELAH
    // "/tree/" biar root:path tetap satu kesatuan, bukan cuma cari ':' di
    // seluruh string (yang juga match ':' dalam skema "content://").
    val treeSegment = decoded.substringAfterLast("/tree/", missingDelimiterValue = decoded)
        .substringBefore("/document/")
    val colonIndex = treeSegment.indexOf(':')
    if (colonIndex < 0) return treeSegment.ifBlank { decoded }
    val root = treeSegment.substring(0, colonIndex).ifBlank { "?" }
    val path = treeSegment.substring(colonIndex + 1).ifBlank { "/" }
    // [Batch 1.0.131] Penyimpanan utama ("primary") tidak perlu disebut (istilah teknis yang membuat baris "Folder aktif" patah ke baris kedua);
    // root lain (kartu SD, OTG) tetap ditampilkan supaya dua folder berpath sama di penyimpanan berbeda tidak tampak identik (audit P2 UI-11).
    return if (root == "primary") path else "$path ($root)"
}

/**
 * [Baru 2026-08-17 v2] `true` kalau [treeUri] menunjuk PERSIS ke folder
 * "Documents" di storage utama (path relatif == "Documents", root == "primary"),
 * BUKAN subfolder di dalamnya. Dipakai [SettingsScreen] utk info non-blocking
 * soal folder ini jg dipakai CrashLogger.kt -- lihat KDoc di titik pemanggilan.
 * Parsing sengaja reuse pola yang sama dengan [friendlySafFolderLabel] (bukan
 * fungsi baru dari nol) supaya konsisten kalau format URI provider berubah.
 */
private fun isSafRootDocumentsFolder(treeUri: String): Boolean {
    val decoded = runCatching { Uri.decode(treeUri) }.getOrDefault(treeUri)
    val treeSegment = decoded.substringAfterLast("/tree/", missingDelimiterValue = decoded)
        .substringBefore("/document/")
    val colonIndex = treeSegment.indexOf(':')
    if (colonIndex < 0) return false
    val root = treeSegment.substring(0, colonIndex)
    val path = treeSegment.substring(colonIndex + 1).trim('/')
    return root == "primary" && path.equals("Documents", ignoreCase = true)
}

/** Jarak antar-chip pada baris pilihan satu baris (Interval, Nama file, Kecepatan Scan). */
private val CHIP_GAP = 6.dp

/** Bobot lebar chip dengan label panjang ("Ganti nama otomatis", "6 (default)") relatif terhadap chip biasa (1). */
private const val CHIP_WEIGHT_WIDE = 2f
private const val CHIP_WEIGHT_DEFAULT = 2.4f

/**
 * [Batch 1.0.129] Chip pilihan untuk baris SATU BARIS: lebar dibagi menurut [weight], label satu baris, rata tengah tanpa terpotong (video HP 1.0.128:
 * chip "2 jam"/"4 jam", "Timpa", dan "12" patah ke baris kedua karena `FlowRow`). Gaya label `labelMedium` (12sp) agar muat di layar sempit.
 */
@Composable
private fun RowScope.OptionChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    colors: SelectableChipColors,
    weight: Float = 1f
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                // Video HP 1.0.129: `FilterChip` menyisakan sekitar 16dp padding di kiri-kanan label, jadi pada chip 63dp teks "15 mnt" terpotong
                // ("15 m"). `unbounded = true` mengukur teks tanpa batas lebar lalu memusatkannya; kelebihannya jatuh ke area padding chip
                // (masih di dalam bentuk chip, tidak terpotong).
                modifier = Modifier.wrapContentWidth(align = Alignment.CenterHorizontally, unbounded = true)
            )
        },
        colors = colors,
        modifier = Modifier.weight(weight)
    )
}
