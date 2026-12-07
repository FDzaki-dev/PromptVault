package com.elprompter.promptvault.ui.screens

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.R
import com.elprompter.promptvault.data.ThemeStyleOption
import com.elprompter.promptvault.ui.MainViewModel
import com.elprompter.promptvault.ui.components.GroupedList
import com.elprompter.promptvault.ui.components.GroupedListRow
import com.elprompter.promptvault.ui.components.SegmentedControl
import com.elprompter.promptvault.ui.components.TactileSurface
import com.elprompter.promptvault.ui.components.ThemeStyleToggle
import com.elprompter.promptvault.ui.components.VaultCard
import com.elprompter.promptvault.ui.theme.TactileTokens
import com.elprompter.promptvault.ui.theme.VaultTheme
import com.elprompter.promptvault.update.UpdateBadge
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    ruleCount: Int,
    intervalMinutes: Int,
    // [Fix Auto-Sort ON/OFF, 2026-08-21] supaya indikator tidak menampilkan
    // interval seolah aktif saat auto-sort sebenarnya OFF.
    autoSortEnabled: Boolean,
    isScanning: Boolean,
    lastScanSummary: String?,
    hasSkippedFiles: Boolean,
    // [Roadmap Fase 1.4, 2026-08-21] Statistik ringkas -- lihat KDoc lengkap
    // (sumber data + caveat cap 200 entri) di `MainViewModel.homeStats`.
    homeStats: MainViewModel.HomeStats,
    scanFeedback: MainViewModel.ScanFeedback?,
    onScanFeedbackConsumed: () -> Unit,
    onScanNow: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenLog: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenSkippedFiles: () -> Unit,
    // [Roadmap Fase 2.3, 2026-08-21] Jalan pintas ke StatisticsScreen.
    onOpenStatistics: () -> Unit,
    // [Fitur baru, batch "Panduan User Baru" 2026-08-17] Jalan pintas paling
    // discoverable ke PanduanScreen -- ditaruh di grouped menu Home (bukan
    // cuma di Pengaturan) supaya user baru yang belum pernah buka Pengaturan
    // sama sekali tetap gampang menemukan referensi lengkap kapan saja.
    onOpenPanduan: () -> Unit,
    // [v8.23.2] Toggle gaya tema LIVE -- lihat ThemeStyleToggle.kt.
    themeStyle: com.elprompter.promptvault.data.ThemeStyleOption,
    onSelectThemeStyle: (com.elprompter.promptvault.data.ThemeStyleOption) -> Unit,
    // [Batch 1.0.82, diperluas Batch 1.0.123] Isi lencana pembaruan di baris judul (tanpa menambah tinggi Beranda); ketukan membuka
    // Pengaturan, tempat kartu Pembaruan berada paling atas. Available = "Update vX", Latest = centang "Versi terbaru", Unknown = kosong.
    updateBadge: UpdateBadge = UpdateBadge.Unknown,
    onOpenUpdate: () -> Unit = {},
    // [Batch 1.0.103] Isi tab ketiga (Shizuku). Berupa slot supaya HomeScreen tidak bergantung pada ShizukuManager/ViewModel: pemanggil
    // (MainActivity) mengumpulkan state Shizuku DI DALAM lambda ini, jadi hanya tab Shizuku yang terkomposisi ulang saat statusnya berubah.
    shizukuContent: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    // [v8.0.0] Riwayat panjang Insiden #9/#10 (baseColor vs wash gradient,
    // lihat PROJECT_STATE.md) sepenuhnya MOOT: `TactileSurface` (Surface M3
    // baku, pengganti `GlassPanel`, lihat `TactileSurface.kt`) tidak pakai
    // teknik shadow-caster sama sekali -- `shadowElevation`/`tonalElevation`
    // Compose asli, valid di atas latar apapun. Latar layar ini tetap solid
    // `colors.background` (konsisten dgn seluruh app).
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    // Warna Snackbar yang SEDANG tayang di-snapshot terpisah dari scanFeedback
    // -- supaya begitu onScanFeedbackConsumed() men-null-kan scanFeedback di
    // ViewModel (lihat komentar di LaunchedEffect di bawah), warna Snackbar
    // yang masih tampil di layar tidak ikut berubah balik ke warna normal.
    var activeIsError by remember { mutableStateOf(false) }

    // Keyed ke eventId (bukan teks pesan) -- supaya scan kedua dengan hasil
    // teks identik ("Tidak ada file cocok" dua kali berturut) tetap memicu
    // Snackbar + haptic baru, bukan cuma diam karena StateFlow value sama.
    LaunchedEffect(scanFeedback?.eventId) {
        val feedback = scanFeedback ?: return@LaunchedEffect
        activeIsError = feedback.isError
        haptics.performHapticFeedback(
            if (feedback.isError) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
        )
        // Konsumsi SEBELUM showSnackbar (bukan sesudah) -- showSnackbar itu
        // suspend dan baru return setelah dismiss/timeout. Kalau di-null-kan
        // sesudahnya, ada jendela waktu di mana user sempat navigasi
        // pergi-pulang SEBELUM Snackbar pertama selesai, dan re-trigger tetap
        // bisa kejadian. Konsumsi lebih awal menutup celah itu.
        onScanFeedbackConsumed()
        snackbarHostState.showSnackbar(feedback.message)
    }

    // [Batch 1.0.103] Pager = sumber kebenaran tab aktif (geser ATAU ketuk). `rememberPagerState` menyimpan halaman saat rotasi.
    val pagerState = rememberPagerState(pageCount = { HOME_TAB_COUNT })
    val pagerScope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (activeIsError) colors.error else colors.primary,
                    contentColor = if (activeIsError) colors.onError else colors.onPrimary
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                // [v8.0.0] Latar tetap solid `colors.background` (biru-calm
                // gelap, lihat Color.kt) -- konsisten dgn seluruh layar app,
                // bukan wash gradient/tekstur.
        ) {
        // UI-01 fix: isi tiap tab scrollable (verticalScroll). Sebelumnya fillMaxSize() tanpa scroll -- di layar pendek/landscape/
        // font scale besar, menu bawah bisa terdorong keluar viewport.
        //
        // [Batch 1.0.79] Tab Beranda kembali MUAT satu layar (menu Diagnostik tanpa menggulir). Akar: Batch 1.0.70 menambah padding vertikal
        // 4dp di sekeliling tiap `VaultCard` (2 kartu di sini = +16dp) sementara jarak antar-elemen tetap 16dp, sehingga total tinggi
        // melewati layar ~8dp. Kini jarak antar-elemen 12dp + padding kartu 4dp = jarak tampak antar-kartu TETAP 16dp (sama dgn sebelum 1.0.70);
        // celah judul -> subjudul -> tab menyempit 16 -> 12dp, dan padding bawah 16 -> 12dp (+4dp padding kartu terakhir = 16dp tampak).
        //
        // [Batch 1.0.81] Hierarki Beranda 3 tingkat: (1) ringkasan = 3 angka besar (rule aktif, file minggu ini, file bulan ini) + 1 baris status
        // Auto-Sort, lalu CTA "Scan Sekarang"; (2) menu fitur utama (Rule, Riwayat & Undo, Statistik) berwarna aksen; (3) menu sistem/bantuan
        // (Pengaturan, Panduan, Diagnostik) dalam kartu terpisah dan berwarna netral. Anggaran tinggi (PERKIRAAN dari struktur, belum diukur di HP):
        // kartu ringkasan 142 -> 112dp (4 baris teks jadi 1 baris angka + 1 baris status), kartu menu kedua +20dp (8dp padding kartu + 12dp jarak),
        // jadi total sekitar 10dp LEBIH PENDEK dari Batch 1.0.79. Jangan menambah baris/label di Beranda tanpa menghitung ulang.
        //
        // [Batch 1.0.103] Navbar = 3 tab (Beranda, Tampilan, Shizuku) di atas `HorizontalPager`: bisa digeser ke kiri/kanan DAN diketuk
        // (pager = sumber kebenaran; indikator navbar mengikuti `targetPage`, ketukan memanggil `animateScrollToPage`). Judul, subjudul, dan
        // navbar sekarang tetap di atas (tidak ikut menggulir); tiap halaman menggulir sendiri. Geometri vertikal SAMA dengan sebelumnya: jarak antar-elemen
        // 12dp, padding atas 12dp, padding bawah halaman 12dp, sehingga tab Beranda tetap muat satu layar seperti hitungan 1.0.81. Padding horizontal 16dp
        // dipindah KE DALAM halaman (pager selebar layar) supaya bayangan/ornamen kartu di sisi kiri-kanan tidak terpotong klip pager.
        // Posisi halaman ikut tersimpan saat rotasi (saver bawaan `rememberPagerState`).
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // [Batch 1.0.82] Baris judul: nama aplikasi di kiri, kartu update (hanya bila ada rilis baru) di kanan. Tinggi baris =
                // tinggi judul (kartu 32dp < baris `headlineMedium`), jadi Beranda tetap muat satu layar.
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    when (updateBadge) {
                        is UpdateBadge.Available -> UpdateChip(version = updateBadge.version, onClick = onOpenUpdate)
                        UpdateBadge.Latest -> LatestChip(onClick = onOpenUpdate)
                        UpdateBadge.Unknown -> Unit
                    }
                }
                Text(stringResource(R.string.home_subtitle), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)

                // [v8.23.2] Tab "Tampilan" LIVE -- ThemeStyleToggle baca/tulis lewat param themeStyle/onSelectThemeStyle
                // (dari MainViewModel.themeStyle, DataStore), bukan remember lokal.
                val tabLabels = listOf(
                    stringResource(R.string.home_tab_beranda),
                    stringResource(R.string.home_tab_tampilan),
                    stringResource(R.string.shizuku_title)
                )
                // [Batch 1.0.112] Ikon di atas label (gaya video contoh user): Beranda, Tampilan, Shizuku. Urutan = urutan `tabLabels`.
                val tabIcons = remember { listOf(Icons.Filled.Home, Icons.Filled.Settings, Icons.Filled.Build) }
                SegmentedControl(
                    options = tabLabels,
                    selectedIndex = pagerState.targetPage,
                    onSelect = { index -> pagerScope.launch { pagerState.animateScrollToPage(index) } },
                    icons = tabIcons
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalAlignment = Alignment.Top
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (page) {
                        HOME_TAB_TAMPILAN -> ThemeStyleToggle(
                            selected = themeStyle,
                            onSelect = onSelectThemeStyle
                        )
                        HOME_TAB_SHIZUKU -> shizukuContent()
                        else -> {
                            // [v8.36.1] Balik ke `VaultCard()` polos -- `VaultCard` sendiri
                            // sekarang sudah pakai `stackedCardsTopLeft` (lihat `VaultCard.
                            // kt`), jadi pemanggilan `TactileSurface` langsung khusus di
                            // sini (batch sebelumnya) sudah tidak perlu lagi.
                            VaultCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // [Batch 1.0.81] Level 1: tiga angka besar sejajar (mudah dipindai) menggantikan 4 baris ikon + label + nilai.
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        MetricCell(value = "$ruleCount", label = stringResource(R.string.home_stat_rule_active), modifier = Modifier.weight(1f))
                                        MetricCell(value = "${homeStats.thisWeek}", unit = stringResource(R.string.home_stat_unit_file), label = stringResource(R.string.home_stat_sorted_week_label), modifier = Modifier.weight(1f))
                                        MetricCell(value = "${homeStats.thisMonth}", unit = stringResource(R.string.home_stat_unit_file), label = stringResource(R.string.home_stat_sorted_month_label), modifier = Modifier.weight(1f))
                                    }
                                    // [Batch 1.0.125] Refaktor kartu tahap 2: status-dulu seperti tab Shizuku (titik berwarna + judul keadaan + satu
                                    // kalimat langkah/arti), menggantikan satu baris ikon jam + teks. Keadaan: belum ada rule aktif (peringatan),
                                    // Auto-Sort aktif, Auto-Sort nonaktif (lihat `homeStatusKind`).
                                    // [Batch 1.0.126] Hasil scan terakhir MENGGANTIKAN kalimat bantu di blok yang sama dan tautan "Detail" file yang
                                    // dilewati ikut satu baris dengannya (dulu: baris hasil terpisah + TextButton 48dp = kartu +87dp setelah scan,
                                    // sehingga tab tidak muat satu layar; video user 2026-12-06).
                                    HomeStatusBlock(
                                        kind = homeStatusKind(ruleCount, autoSortEnabled),
                                        intervalMinutes = intervalMinutes,
                                        scanSummary = lastScanSummary,
                                        hasSkippedFiles = hasSkippedFiles,
                                        onOpenSkippedFiles = onOpenSkippedFiles
                                    )
                                }
                            }

                            // v8.0.0 -- Glassmorphism -> Material 3 murni: `TactileSurface`
                            // dgn tonal+shadow elevation M3 baku ([TactileTokens.TactileElevationCta],
                            // == elevasi default FAB M3) saat idle, `recessed = scanPressed`
                            // saat ditekan (elevasi hilang, terasa "masuk"). CTA warna solid
                            // `colors.primary` (biru calm, lihat Theme.kt).
                            val scanInteraction = remember { MutableInteractionSource() }
                            val scanPressed by scanInteraction.collectIsPressedAsState()
                            val ctaScale by animateFloatAsState(
                                targetValue = if (scanPressed) TactileTokens.PressScale else 1f,
                                animationSpec = tween(TactileTokens.PressAnimationMillis),
                                label = "ctaScale"
                            )
                            // [2026-08-29, permintaan eksplisit user, lanjutan skema "Teal &
                            // Amber (Blade Runner)" khusus Neumorphism] User lapor via
                            // screenshot: teal (colors.primary) kerasa jauh lebih dominan
                            // drpd amber (colors.tertiary) di gaya Neumorphism -- primary
                            // dipakai di lebih banyak elemen BESAR (segmented control, kartu
                            // ikon "Kelola Rule"/"Statistik", CTA ini), sedangkan tertiary
                            // cuma nongol di ikon-ikon kecil (clock/history/help). Ditanya
                            // balik cara rebalance yang diinginkan (3 opsi) -- user pilih:
                            // kasih amber porsi ELEMEN BESAR juga, contoh konkret yang
                            // disebut sendiri = tombol "Scan Sekarang" ini. CTA paling
                            // menonjol di Home, jadi pilihan paling efektif utk nambah
                            // "bobot visual" amber tanpa nyentuh banyak file. KHUSUS
                            // Neumorphism -- 3 gaya lain (Glass/M3/Cupertino) TETAP
                            // colors.primary/colors.onPrimary, 0 berubah.
                            val isNeumorphismCta = VaultTheme.style == ThemeStyleOption.NEUMORPHISM
                            val ctaColor = if (isNeumorphismCta) colors.tertiary else colors.primary
                            val ctaContentColor = if (isNeumorphismCta) colors.onTertiary else colors.onPrimary
                            TactileSurface(
                                onClick = onScanNow,
                                enabled = !isScanning,
                                interactionSource = scanInteraction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .scale(ctaScale),
                                shape = MaterialTheme.shapes.large,
                                color = ctaColor,
                                elevation = TactileTokens.TactileElevationCta,
                                recessed = scanPressed
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 15.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isScanning) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ctaContentColor)
                                    } else {
                                        // [Batch 1.0.81] Ikon + label (tinggi baris tetap 24dp = lineHeight titleMedium): aksi utama lebih jelas sebagai tombol.
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = ctaContentColor, modifier = Modifier.size(20.dp))
                                            Text(stringResource(R.string.home_scan_now_button), color = ctaContentColor, style = MaterialTheme.typography.titleMedium)
                                        }
                                    }
                                }
                            }

                            val extraColors = VaultTheme.extraColors
                            // [Batch 1.0.81] Level 2: fitur utama (aksen berwarna). Tint tetap dalam sistem 4 aksen
                            // (primary/tertiary/error/slate, lihat Color.kt & EmptyState.kt); aksen ke-5 DILARANG.
                            GroupedList(
                                rows = listOf(
                                    { GroupedListRow(Icons.AutoMirrored.Filled.Rule, stringResource(R.string.rule_list_title), colors.primary, onOpenRules) },
                                    { GroupedListRow(Icons.Filled.History, stringResource(R.string.home_menu_riwayat), colors.tertiary, onOpenLog) },
                                    { GroupedListRow(Icons.Filled.BarChart, stringResource(R.string.home_menu_statistik), colors.primary, onOpenStatistics) }
                                )
                            )
                            // [Batch 1.0.81] Level 3: sistem dan bantuan, kartu terpisah dan netral (slate) supaya tidak bersaing dengan fitur utama.
                            // Diagnostik dulu memakai `colors.error` (merah): merah dicadangkan untuk bahaya/galat, bukan alat bantu. Panduan tetap
                            // tertiary (Amber, reuse aksen "Riwayat") supaya pengguna baru mudah menemukannya.
                            GroupedList(
                                rows = listOf(
                                    { GroupedListRow(Icons.Filled.Settings, stringResource(R.string.settings_title), extraColors.slate, onOpenSettings) },
                                    { GroupedListRow(Icons.AutoMirrored.Filled.HelpOutline, stringResource(R.string.pandu_title), colors.tertiary, onOpenPanduan) },
                                    { GroupedListRow(Icons.Filled.BugReport, stringResource(R.string.diag_title), extraColors.slate, onOpenDiagnostics) }
                                )
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

/**
 * [Batch 1.0.81] Satu angka ringkasan: nilai besar (`headlineSmall`) di atas label kecil (`labelMedium`, maks 2 baris supaya aman di
 * layar sempit/font besar). Digabung jadi satu elemen TalkBack ("12, Rule aktif"). [modifier] dipasang di elemen root.
 */
@Composable
private fun MetricCell(value: String, label: String, modifier: Modifier = Modifier, unit: String? = null) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.semantics(mergeDescendants = true) {}) {
        // [Batch 1.0.127] [unit] kecil sebaris angka ("216 file") membawa kata benda yang dulu ada di label dua baris, sehingga label
        // cukup satu baris ("Bulan ini"). Disejajarkan lewat garis dasar teks, tinggi baris angka tidak berubah.
        Row {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = colors.onSurface, modifier = Modifier.alignByBaseline())
            if (unit != null) {
                Text(
                    unit,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .alignByBaseline()
                )
            }
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant, maxLines = 2)
    }
}

/**
 * [Batch 1.0.125] Blok status kartu ringkasan: titik berwarna (penghias; keadaan dibaca dari teks judul), judul keadaan, dan satu
 * kalimat. Digabung jadi satu elemen TalkBack. Gaya sama dengan kartu status tab Shizuku (titik 10dp, jarak 12dp); judul `titleMedium`
 * (bukan `titleLarge`) supaya kartu Beranda tidak terlalu tinggi.
 *
 * [Batch 1.0.126] Kalimat = [scanSummary] (hasil scan terakhir, bila ada) menggantikan kalimat bantu keadaan, supaya setelah scan kartu
 * tidak bertambah satu baris. Bila [hasSkippedFiles], seluruh blok menjadi satu tombol ([onOpenSkippedFiles]; label TalkBack =
 * `home_skipped_files_button`) setinggi minimal 48dp (target sentuh), dengan tautan teks "Detail" di ujung baris kalimat. Ini menggantikan
 * `TextButton` lebar penuh 48dp + jarak 12dp di bawah baris hasil (kartu dulu +87dp setelah scan, kini ~+6dp dari keadaan idle).
 */
@Composable
private fun HomeStatusBlock(
    kind: HomeStatusKind,
    intervalMinutes: Int,
    scanSummary: String?,
    hasSkippedFiles: Boolean,
    onOpenSkippedFiles: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val dotColor = when (homeStatusTone(kind)) {
        HomeStatusTone.OK -> colors.primary
        HomeStatusTone.WARN -> colors.error
        HomeStatusTone.NEUTRAL -> colors.onSurfaceVariant
    }
    val hint = if (kind == HomeStatusKind.AUTO_ON) {
        stringResource(homeStatusBodyRes(kind), intervalMinutes)
    } else {
        stringResource(homeStatusBodyRes(kind))
    }
    val clickLabel = stringResource(R.string.home_skipped_files_button).trim()
    val rowModifier = if (hasSkippedFiles) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClickLabel = clickLabel, role = Role.Button, onClick = onOpenSkippedFiles)
            .heightIn(min = 48.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
    }
    Row(modifier = rowModifier, verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = HOME_STATUS_DOT_TOP_PADDING)
                .size(STATUS_DOT_SIZE)
                .background(dotColor, CircleShape)
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(homeStatusTitleRes(kind)), style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Text(
                    scanSummary ?: hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (scanSummary != null) colors.onSurface else colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (hasSkippedFiles) {
                    Text(stringResource(R.string.home_skipped_link), style = MaterialTheme.typography.labelMedium, color = colors.secondary)
                }
            }
        }
    }
}

/**
 * [Batch 1.0.125] Keadaan blok status. Urutan prioritas: tanpa rule aktif mengalahkan Auto-Sort (scan tidak memindahkan apa pun tanpa
 * rule aktif, jadi menyebut "Auto-Sort aktif" saja menyesatkan).
 */
internal enum class HomeStatusKind { NO_RULES, AUTO_ON, AUTO_OFF }

/** Warna titik: `OK` = berjalan, `WARN` = perlu tindakan, `NEUTRAL` = tenang/tidak aktif. */
internal enum class HomeStatusTone { OK, WARN, NEUTRAL }

/** [activeRuleCount] = jumlah rule yang `enabled` (nilai <= 0 dianggap tidak ada). */
internal fun homeStatusKind(activeRuleCount: Int, autoSortEnabled: Boolean): HomeStatusKind = when {
    activeRuleCount <= 0 -> HomeStatusKind.NO_RULES
    autoSortEnabled -> HomeStatusKind.AUTO_ON
    else -> HomeStatusKind.AUTO_OFF
}

internal fun homeStatusTone(kind: HomeStatusKind): HomeStatusTone = when (kind) {
    HomeStatusKind.NO_RULES -> HomeStatusTone.WARN
    HomeStatusKind.AUTO_ON -> HomeStatusTone.OK
    HomeStatusKind.AUTO_OFF -> HomeStatusTone.NEUTRAL
}

@StringRes
internal fun homeStatusTitleRes(kind: HomeStatusKind): Int = when (kind) {
    HomeStatusKind.NO_RULES -> R.string.home_status_no_rules_title
    HomeStatusKind.AUTO_ON -> R.string.home_status_auto_on_title
    HomeStatusKind.AUTO_OFF -> R.string.home_status_auto_off_title
}

/** Kalimat keadaan; hanya [HomeStatusKind.AUTO_ON] memakai argumen (interval menit). */
@StringRes
internal fun homeStatusBodyRes(kind: HomeStatusKind): Int = when (kind) {
    HomeStatusKind.NO_RULES -> R.string.home_status_no_rules_body
    HomeStatusKind.AUTO_ON -> R.string.home_status_auto_on_body_fmt
    HomeStatusKind.AUTO_OFF -> R.string.home_status_auto_off_body
}

/**
 * [Batch 1.0.82] Kartu kecil "Update vX": pil `primary` (sama dengan CTA, paling mencolok di layar) dengan ikon pembaruan.
 * Tanpa shadow/blur/efek kedalaman (anggaran GPU tema): hanya `clip` + `background` datar. [modifier] dipasang di elemen root.
 */
@Composable
private fun UpdateChip(version: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colors.primary)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(16.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(6.dp))
        Text(
            stringResource(R.string.home_update_chip_fmt, version),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onPrimary,
            maxLines = 1
        )
    }
}

/**
 * [Batch 1.0.123] Lencana "Versi terbaru" untuk keadaan sudah terbaru: pil datar `surfaceVariant` (lebih tenang daripada pil `primary`
 * milik [UpdateChip], karena tidak ada yang perlu dilakukan) dengan ikon centang `primary` dan teks `onSurfaceVariant` (pasangan
 * yang sama dengan teks sekunder di permukaan kartu). Ukuran dan padding SAMA dengan [UpdateChip] supaya baris judul tidak bergeser
 * saat lencana berganti. Tanpa shadow/blur/efek kedalaman (anggaran GPU tema). [modifier] dipasang di elemen root.
 */
@Composable
private fun LatestChip(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colors.surfaceVariant)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.TaskAlt, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(6.dp))
        Text(
            stringResource(R.string.home_update_latest_chip),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
            maxLines = 1
        )
    }
}

/** [Batch 1.0.103] Indeks halaman pager Beranda; urutan HARUS sama dengan `tabLabels` di [HomeScreen]. Beranda = 0 (cabang `else`). */
/** Titik sejajar tengah baris pertama judul `titleMedium` (lineHeight 24sp): (24 - 10) / 2. */
private val HOME_STATUS_DOT_TOP_PADDING = 7.dp

private const val HOME_TAB_TAMPILAN = 1
private const val HOME_TAB_SHIZUKU = 2
private const val HOME_TAB_COUNT = 3
