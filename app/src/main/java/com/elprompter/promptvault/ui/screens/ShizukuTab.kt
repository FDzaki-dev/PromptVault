package com.elprompter.promptvault.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.elprompter.promptvault.R
import com.elprompter.promptvault.shizuku.ShizukuManager
import com.elprompter.promptvault.ui.components.ToggleRow
import com.elprompter.promptvault.ui.components.VaultCard
import com.elprompter.promptvault.ui.components.WarningBanner

/**
 * [Batch 1.0.74] Halaman Shizuku TERPISAH dari Pengaturan umum. Isi: (1) indikator izin Shizuku, (2) path direktori
 * tujuan Shizuku (toggle + path). Sebelumnya (1) dan (2) satu kartu di Pengaturan: tombol izin berdampingan dengan
 * toggle yang mewajibkan path, sehingga mengaktifkan izin mudah berujung mode path aktif. Kini izin berdiri sendiri;
 * toggle path tidak berefek sebelum path disimpan (lihat `FileSorter.scanAndSort`).
 *
 * [Batch 1.0.76] Kartu snapshot perizinan `dumpsys` (log `diag_perm_*`) dihapus atas permintaan user; kartu status
 * kini menampilkan indikator izin Diberikan / Belum diberikan / Tidak diketahui ([ShizukuManager.Status.permissionGranted]).
 *
 * [Batch 1.0.103] Dipindah dari layar sendiri (rute `shizuku`, dibuka dari Pengaturan) menjadi TAB ketiga di navbar Beranda
 * ([HomeScreen]). Hanya isi kolom yang berpindah: tanpa `Scaffold`/`VaultTopBar`/tombol kembali, dan tanpa `verticalScroll`
 * sendiri (halaman pager Beranda yang menggulir). Logika, string, dan kontrak callback TIDAK berubah. Efek penyegaran status
 * (`LaunchedEffect` + `ON_RESUME`) hidup selama tab ini tampil di komposisi: pager hanya menyusun halaman yang terlihat
 * (+ tetangga saat digeser), jadi status disegarkan tiap tab dibuka dan tiap kembali dari aplikasi Shizuku.
 *
 * [Batch 1.0.122] Tata letak kartu dirapikan untuk pengguna awam (signature `ShizukuTab` dan semua callback TETAP, `MainActivity` tidak
 * disentuh). (1) Paragraf pengantar panjang dihapus; kartu status kini: judul + satu kalimat fungsi, titik status berwarna + judul status
 * + satu kalimat langkah berikutnya, satu tombol utama sesuai kondisi, sisanya tombol teks. Himpunan aksi per status SAMA dengan
 * tombol lama (diuji di `ShizukuTabLogicTest`). (2) Kartu folder tujuan: toggle + satu baris keadaan; peringatan, isian path, dan
 * tombol Simpan baru tampil saat toggle aktif, dan Simpan hanya aktif bila path berubah. Tanpa animasi (menghindari jebakan
 * `AnimatedVisibility` bersarang di `Column`, Batch 1.0.119).
 */
@Composable
fun ShizukuTab(
    shizukuStatus: ShizukuManager.Status,
    useShizuku: Boolean,
    shizukuDestPath: String?,
    onUseShizukuChanged: (Boolean) -> Unit,
    onShizukuDestPathChanged: (String) -> Unit,
    onRequestPermission: () -> Unit,
    onRefreshStatus: () -> Unit,
    onRecheckStatus: () -> Unit,
    onOpenShizukuApp: () -> Unit
) {
    // Segarkan status saat halaman dibuka supaya indikator izin tidak basi (aman: sama dengan tombol "Cek Ulang Status").
    LaunchedEffect(Unit) { onRefreshStatus() }
    // Batch 1.0.102: izin biasanya diberikan di aplikasi Shizuku lalu user kembali ke sini -> segarkan otomatis saat kembali.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { onRefreshStatus() }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShizukuStatusCard(
            ui = shizukuStatusUi(shizukuStatus),
            onAction = { action ->
                when (action) {
                    ShizukuAction.REQUEST_PERMISSION -> onRequestPermission()
                    ShizukuAction.OPEN_APP -> onOpenShizukuApp()
                    ShizukuAction.RECHECK -> onRecheckStatus()
                }
            }
        )
        ShizukuDestinationCard(
            useShizuku = useShizuku,
            shizukuDestPath = shizukuDestPath,
            onUseShizukuChanged = onUseShizukuChanged,
            onShizukuDestPathChanged = onShizukuDestPathChanged
        )
    }
}

/**
 * Kartu status: judul + fungsi Shizuku, lalu satu blok status (titik berwarna, judul status, satu kalimat langkah berikutnya),
 * satu tombol utama (bila ada) dan tombol teks sisanya. Titik hanya penghias; keadaan dibaca dari teks judul (TalkBack membaca
 * judul + kalimat sebagai satu elemen).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShizukuStatusCard(ui: ShizukuStatusUi, onAction: (ShizukuAction) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val dotColor = when (ui.tone) {
        ShizukuTone.OK -> colors.primary
        ShizukuTone.WARN -> colors.error
        ShizukuTone.NEUTRAL -> colors.onSurfaceVariant
    }
    val primary = ui.primary
    VaultCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.shizuku_card_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    stringResource(R.string.shizuku_card_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = STATUS_DOT_TOP_PADDING)
                        .size(STATUS_DOT_SIZE)
                        .background(dotColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(stringResource(ui.titleRes), style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Text(stringResource(ui.bodyRes), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
            if (primary != null) {
                Button(onClick = { onAction(primary) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(primary.labelRes))
                }
            }
            if (ui.secondary.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ui.secondary.forEach { action ->
                        TextButton(onClick = { onAction(action) }) { Text(stringResource(action.labelRes)) }
                    }
                }
            }
        }
    }
}

/**
 * Kartu folder tujuan Shizuku (opsional): toggle + satu baris keadaan. Peringatan, isian path, dan Simpan hanya tampil saat toggle
 * aktif. Toggle ON tanpa path tersimpan = sortir tetap langsung (lihat `FileSorter.scanAndSort`), jadi menyembunyikan isian saat
 * toggle mati tidak mengubah data atau perilaku sortir.
 */
@Composable
private fun ShizukuDestinationCard(
    useShizuku: Boolean,
    shizukuDestPath: String?,
    onUseShizukuChanged: (Boolean) -> Unit,
    onShizukuDestPathChanged: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val savedPath = shizukuDestPath.orEmpty()
    val stateText = when (shizukuDestState(useShizuku, savedPath)) {
        ShizukuDestState.OFF -> stringResource(R.string.shizuku_dest_state_off)
        ShizukuDestState.BLANK -> stringResource(R.string.shizuku_dest_state_blank)
        ShizukuDestState.ON -> stringResource(R.string.shizuku_dest_state_on_fmt, savedPath)
    }
    VaultCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ToggleRow(
                label = stringResource(R.string.shizuku_dest_toggle),
                checked = useShizuku,
                onCheckedChange = onUseShizukuChanged,
                style = MaterialTheme.typography.titleMedium,
                accentColor = colors.primary
            )
            Text(stateText, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            if (useShizuku) {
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
                Button(
                    onClick = { onShizukuDestPathChanged(pathText) },
                    enabled = canSaveShizukuPath(pathText, savedPath),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.settings_shizuku_save_path)) }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// Logika murni (diuji di ShizukuTabLogicTest)
// ---------------------------------------------------------------------------------------------------------------------

internal val STATUS_DOT_SIZE = 10.dp

/** Titik 10dp dijajarkan ke tengah baris pertama `titleLarge` (tinggi baris 28dp): (28 - 10) / 2. */
private val STATUS_DOT_TOP_PADDING = 9.dp

/** Aksi yang boleh muncul di kartu status; tiap aksi memanggil callback `ShizukuTab` yang sama dengan tombol versi lama. */
internal enum class ShizukuAction(@StringRes val labelRes: Int) {
    REQUEST_PERMISSION(R.string.settings_shizuku_request_permission),
    OPEN_APP(R.string.shizuku_open_app_button),
    RECHECK(R.string.settings_shizuku_recheck_status)
}

/** Warna titik status: `OK` = siap, `WARN` = perlu tindakan atau galat, `NEUTRAL` = menunggu atau belum diketahui. */
internal enum class ShizukuTone { OK, WARN, NEUTRAL }

/** Isi kartu status untuk satu [ShizukuManager.Status]: [primary] = tombol utama (null bila tak ada), [secondary] = tombol teks. */
@Immutable
internal class ShizukuStatusUi(
    @StringRes val titleRes: Int,
    @StringRes val bodyRes: Int,
    val tone: ShizukuTone,
    val primary: ShizukuAction?,
    val secondary: List<ShizukuAction>
)

/**
 * Pemetaan status -> isi kartu. Himpunan aksi per status = tombol versi lama: Minta Izin dan Buka Aplikasi Shizuku selama izin belum
 * terbukti diberikan (`permissionGranted != true`), Cek Ulang Status selalu ada. Yang baru hanya urutan: satu aksi paling relevan jadi
 * tombol utama.
 */
internal fun shizukuStatusUi(status: ShizukuManager.Status): ShizukuStatusUi = when (status) {
    ShizukuManager.Status.READY -> ShizukuStatusUi(
        R.string.shizuku_ui_ready_title, R.string.shizuku_ui_ready_body,
        ShizukuTone.OK, null, listOf(ShizukuAction.RECHECK)
    )
    ShizukuManager.Status.BINDING -> ShizukuStatusUi(
        R.string.shizuku_ui_binding_title, R.string.shizuku_ui_binding_body,
        ShizukuTone.NEUTRAL, null, listOf(ShizukuAction.RECHECK)
    )
    ShizukuManager.Status.PERMISSION_DENIED -> ShizukuStatusUi(
        R.string.shizuku_ui_denied_title, R.string.shizuku_ui_denied_body,
        ShizukuTone.WARN, ShizukuAction.REQUEST_PERMISSION, listOf(ShizukuAction.OPEN_APP, ShizukuAction.RECHECK)
    )
    ShizukuManager.Status.NOT_RUNNING -> ShizukuStatusUi(
        R.string.shizuku_ui_not_running_title, R.string.shizuku_ui_not_running_body,
        ShizukuTone.NEUTRAL, ShizukuAction.OPEN_APP, listOf(ShizukuAction.REQUEST_PERMISSION, ShizukuAction.RECHECK)
    )
    ShizukuManager.Status.NOT_INSTALLED -> ShizukuStatusUi(
        R.string.shizuku_ui_unchecked_title, R.string.shizuku_ui_unchecked_body,
        ShizukuTone.NEUTRAL, ShizukuAction.RECHECK, listOf(ShizukuAction.REQUEST_PERMISSION, ShizukuAction.OPEN_APP)
    )
    ShizukuManager.Status.ERROR -> ShizukuStatusUi(
        R.string.shizuku_ui_error_title, R.string.shizuku_ui_error_body,
        ShizukuTone.WARN, ShizukuAction.RECHECK, emptyList()
    )
}

/** Keadaan folder tujuan Shizuku: mati, nyala tanpa path (sortir tetap langsung), atau nyala dengan path tersimpan. */
internal enum class ShizukuDestState { OFF, BLANK, ON }

internal fun shizukuDestState(useShizuku: Boolean, savedPath: String): ShizukuDestState = when {
    !useShizuku -> ShizukuDestState.OFF
    savedPath.isBlank() -> ShizukuDestState.BLANK
    else -> ShizukuDestState.ON
}

/** Tombol Simpan hanya aktif bila isian berbeda dari yang tersimpan (mengosongkan path yang tersimpan tetap dihitung berubah). */
internal fun canSaveShizukuPath(typed: String, saved: String): Boolean = typed != saved
