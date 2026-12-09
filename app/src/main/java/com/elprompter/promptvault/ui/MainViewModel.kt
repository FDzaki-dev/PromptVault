package com.elprompter.promptvault.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.elprompter.promptvault.data.ActivityLogEntry
import com.elprompter.promptvault.data.ActivityLogRepository
import com.elprompter.promptvault.data.ConflictStrategy
import com.elprompter.promptvault.data.LogLevel
import com.elprompter.promptvault.data.MoveHistoryEntry
import com.elprompter.promptvault.data.MoveHistoryRepository
import com.elprompter.promptvault.data.Rule
import com.elprompter.promptvault.data.RuleRepository
import com.elprompter.promptvault.data.RuleRestorePlan
import com.elprompter.promptvault.data.SaveRuleCheck
import com.elprompter.promptvault.data.SettingsRepository
import com.elprompter.promptvault.data.SettingsSnapshot
import com.elprompter.promptvault.data.ThemeStyleOption
import com.elprompter.promptvault.shizuku.ShizukuManager
import com.elprompter.promptvault.update.DownloadState
import com.elprompter.promptvault.update.GithubAssetDto
import com.elprompter.promptvault.update.UpdateBadge
import com.elprompter.promptvault.update.UpdateCheckResult
import com.elprompter.promptvault.update.UpdateRefreshPolicy
import com.elprompter.promptvault.update.UpdateRepository
import com.elprompter.promptvault.util.FileSorter
import com.elprompter.promptvault.util.PatternPreviewResult
import com.elprompter.promptvault.util.RuleConfigFile
import com.elprompter.promptvault.util.RuleRecoveryScanner
import com.elprompter.promptvault.util.SkippedFileInfo
import com.elprompter.promptvault.util.VaultConfigBackup
import com.elprompter.promptvault.worker.WorkScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.text.SimpleDateFormat

/** Batch 1.0.101: batas tunggu Shizuku berstatus BINDING sebelum instal diam-diam menyerah ke installer sistem. */
private const val SILENT_READY_WAIT_MS = 3_000L

/** Batch 1.0.102: batas tunggu dialog izin Shizuku (user harus mengetuk Izinkan di aplikasi Shizuku). */
private const val SHIZUKU_PERMISSION_WAIT_MS = 30_000L

/** Batch 1.0.124: tag log cek pembaruan senyap; awalan "PromptVault" lolos penyaring logcat diagnostik di semua prioritas. */
private const val UPDATE_LOG_TAG = "PromptVaultUpdate"

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val ruleRepository = RuleRepository(application)
    private val activityLogRepository = ActivityLogRepository(application)
    private val moveHistoryRepository = MoveHistoryRepository(application)
    private val settingsRepository = SettingsRepository(application)
    private val fileSorter = FileSorter(application, ruleRepository, activityLogRepository, moveHistoryRepository, settingsRepository)
    private val updateRepository = UpdateRepository(application)

    val rules: StateFlow<List<Rule>> = ruleRepository.rulesFlow
        .let { flow ->
            val state = MutableStateFlow<List<Rule>>(emptyList())
            viewModelScope.launch { flow.collect { state.value = it } }
            // [Fitur baru 2026-08-18, "selamatkan uninstall"] Tiap rule
            // berubah (tambah/edit/hapus/reorder/toggle) DAN folder tujuan
            // kustom SAF aktif, tulis ulang cermin backup config
            // (VaultConfigBackup) secara opportunistic -- best-effort,
            // FileSorter.syncConfigBackupToSaf() SENGAJA menelan semua error
            // sendiri (lihat KDoc di sana), jadi tidak ada try-catch di sini.
            // drop(1): lewati emisi PERTAMA (nilai awal MutableStateFlow di
            // atas, SEBELUM ruleRepository.rulesFlow sempat memuat data asli
            // dari DataStore) -- bukan perubahan nyata dari user.
            viewModelScope.launch {
                state.asStateFlow().drop(1).collect {
                    if (settingsRepository.getSafTreeUri() != null) fileSorter.syncConfigBackupToSaf()
                }
            }
            state.asStateFlow()
        }

    val logEntries: StateFlow<List<ActivityLogEntry>> = activityLogRepository.logFlow
        .let { flow ->
            val state = MutableStateFlow<List<ActivityLogEntry>>(emptyList())
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    val undoableHistory: StateFlow<List<MoveHistoryEntry>> = moveHistoryRepository.historyFlow
        .let { flow ->
            val state = MutableStateFlow<List<MoveHistoryEntry>>(emptyList())
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    /**
     * [Roadmap Fase 1.4, 2026-08-21] Statistik ringkas Home -- jumlah file
     * berhasil disortir minggu ini/bulan ini. Sumber: [MoveHistoryRepository]
     * (record per-file bersih, BUKAN [ActivityLogRepository] yang isinya
     * pesan bebas -- hindari parsing string utk hitung, rapuh). Dihitung
     * REGARDLESS status `undone` -- pemindahannya TETAP TERJADI, undo itu
     * aksi terpisah, bukan "batalkan riwayat statistik".
     *
     * Caveat JUJUR (bukan disembunyikan): [MoveHistoryRepository] di-cap
     * `MAX_ENTRIES = 200` (utk fitur Undo, lihat KDoc di sana) -- kalau
     * total pemindahan bulan ini pernah melebihi 200 SEBELUM akhir bulan,
     * entri terlama ikut ter-trim & angka "bulan ini" bisa under-count.
     * Trade-off yang SUDAH ADA & diterima utk fitur Undo, bukan regresi
     * baru dari fitur ini -- kalau user butuh statistik akurat jangka
     * panjang tanpa cap, itu scope terpisah (Fase 2.3 "Statistik penuh").
     */
    data class HomeStats(val thisWeek: Int, val thisMonth: Int)

    val homeStats: StateFlow<HomeStats> = moveHistoryRepository.historyFlow
        .map { entries -> computeHomeStats(entries) }
        .let { flow ->
            val state = MutableStateFlow(HomeStats(thisWeek = 0, thisMonth = 0))
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    /**
     * [Roadmap Fase 2.3, 2026-08-21] Statistik PENUH -- grafik tren + total
     * per-rule sepanjang riwayat tersimpan. Sumber data SAMA dgn [homeStats]
     * ([MoveHistoryRepository], BUKAN [ActivityLogRepository]) dan caveat cap
     * `MAX_ENTRIES = 200` yang SAMA TETAP BERLAKU di sini (bahkan lebih
     * terasa dari [homeStats] krn window waktu lebih panjang/tidak terbatas
     * minggu-ini/bulan-ini) -- ditampilkan eksplisit di [StatisticsScreen]
     * lewat caption, BUKAN disembunyikan.
     */
    data class StatisticsData(
        val totalAllTime: Int,
        val dailyTrend: List<DayBucket>,
        val perRule: List<RuleBucket>
    ) {
        data class DayBucket(val dayLabel: String, val count: Int)
        data class RuleBucket(val folderName: String, val count: Int)
    }

    val statisticsData: StateFlow<StatisticsData> = moveHistoryRepository.historyFlow
        .map { entries -> computeStatisticsData(entries) }
        .let { flow ->
            val state = MutableStateFlow(StatisticsData(totalAllTime = 0, dailyTrend = emptyList(), perRule = emptyList()))
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    val intervalMinutes: StateFlow<Int> = settingsRepository.intervalMinutesFlow
        .let { flow ->
            val state = MutableStateFlow(SettingsRepository.DEFAULT_INTERVAL_MINUTES)
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    /** [Fix Auto-Sort ON/OFF, 2026-08-21] Master switch scheduler background -- lihat dokumentasi lengkap di SettingsRepository.autoSortEnabledFlow. */
    val autoSortEnabled: StateFlow<Boolean> = settingsRepository.autoSortEnabledFlow
        .let { flow ->
            val state = MutableStateFlow(true)
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    val conflictStrategy: StateFlow<ConflictStrategy> = settingsRepository.conflictStrategyFlow
        .let { flow ->
            val state = MutableStateFlow(SettingsRepository.DEFAULT_CONFLICT_STRATEGY)
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    /** (v8.23.2) Gaya Glassmorphism/Neumorphism -- pola StateFlow manual PERSIS sama dgn [conflictStrategy] di atas (bukan `.stateIn`, konsisten dgn konvensi file ini). */
    val themeStyle: StateFlow<ThemeStyleOption> = settingsRepository.themeStyleFlow
        .let { flow ->
            val state = MutableStateFlow(SettingsRepository.DEFAULT_THEME_STYLE)
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    /** [Technical debt #4] Lihat dokumentasi lengkap di SettingsRepository.DEFAULT_SCAN_CONCURRENCY. */
    val scanConcurrency: StateFlow<Int> = settingsRepository.scanConcurrencyFlow
        .let { flow ->
            val state = MutableStateFlow(SettingsRepository.DEFAULT_SCAN_CONCURRENCY)
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }


    /** [SAF] URI folder TUJUAN kustom aktif (tree URI, `null` = belum diset / tujuan tetap Downloads/PromptVault). Sumber scan SELALU Downloads, lihat FileSorter.scanAndSort. */
    val safTreeUri: StateFlow<String?> = settingsRepository.safTreeUriFlow
        .let { flow ->
            val state = MutableStateFlow<String?>(null)
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    /**
     * [SAF, fix audit P0 #1 -- "validasi permission saat startup",
     * SAF_FINAL_LOGIC_AUDIT.md 2026-08-12] `true` kalau folder kustom SUDAH
     * DIKONFIGURASI tapi tidak bisa diakses lagi. Dicek ULANG setiap kali
     * [safTreeUri] berubah nilainya -- termasuk emisi PERTAMA saat app baru
     * dibuka (StateFlow selalu replay nilai terakhir ke collector baru),
     * jadi ini otomatis mencakup "validasi saat startup" TANPA butuh init
     * block terpisah yang gampang lupa dipanggil. `false` kalau memang
     * belum pernah diset (bukan error) atau folder aktif & sehat --
     * SettingsScreen HANYA menampilkan warning saat benar-benar `true`.
     */
    val safAccessLost: StateFlow<Boolean> = safTreeUri
        .let { flow ->
            val state = MutableStateFlow(false)
            viewModelScope.launch {
                flow.collect { uri ->
                    state.value = if (uri == null) {
                        false
                    } else {
                        withContext(Dispatchers.IO) { fileSorter.checkSafAccessLost() }
                    }
                }
            }
            state.asStateFlow()
        }

    /** [Fitur baru 2026-08-17, integrasi Shizuku] Status binder/permission -- langsung dari singleton, sudah StateFlow. */
    val shizukuStatus: StateFlow<ShizukuManager.Status> = ShizukuManager.status

    /** [Fitur baru 2026-08-17, integrasi Shizuku] `null` = belum diisi -- lihat peringatan lengkap di SettingsRepository.shizukuDestPathFlow. */
    val shizukuDestPath: StateFlow<String?> = settingsRepository.shizukuDestPathFlow
        .let { flow ->
            val state = MutableStateFlow<String?>(null)
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    /** [Fitur baru 2026-08-17, integrasi Shizuku] `true` = tujuan kustom lewat Shizuku aktif, mengesampingkan cabang SAF. */
    val useShizuku: StateFlow<Boolean> = settingsRepository.useShizukuFlow
        .let { flow ->
            val state = MutableStateFlow(false)
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    /** [Fitur baru 2026-08-20] `null`/kosong = tidak diisi (default, rate-limit publik 60/jam
     * tetap berlaku) -- lihat SettingsRepository.githubTokenFlow utk detail lengkap kenapa opsional. */
    val githubToken: StateFlow<String?> = settingsRepository.githubTokenFlow
        .let { flow ->
            val state = MutableStateFlow<String?>(null)
            viewModelScope.launch { flow.collect { state.value = it } }
            state.asStateFlow()
        }

    fun setGithubToken(token: String) {
        viewModelScope.launch { settingsRepository.setGithubToken(token) }
    }

    fun clearGithubToken() {
        viewModelScope.launch { settingsRepository.clearGithubToken() }
    }

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _lastScanSummary = MutableStateFlow<String?>(null)
    val lastScanSummary: StateFlow<String?> = _lastScanSummary.asStateFlow()

    /**
     * Sinyal one-shot terpisah dari [lastScanSummary]. Dibedakan lewat [ScanFeedback.eventId]
     * (bukan isi teks) supaya Snackbar TETAP muncul walau hasil scan kali ini teksnya
     * sama persis dengan scan sebelumnya (mis. "Tidak ada file cocok" dua kali berturut) --
     * StateFlow biasa tidak akan re-trigger LaunchedEffect kalau value-nya identik.
     */
    data class ScanFeedback(val message: String, val isError: Boolean, val eventId: Long)

    private val _scanFeedback = MutableStateFlow<ScanFeedback?>(null)
    val scanFeedback: StateFlow<ScanFeedback?> = _scanFeedback.asStateFlow()

    /**
     * Dipanggil UI SEGERA setelah Snackbar ditampilkan. Wajib ada supaya event
     * tidak nyangkut di StateFlow -- kalau tidak di-null-kan, HomeScreen yang
     * di-dispose+dibuat ulang oleh Navigation Compose (mis. pergi ke
     * SkippedFilesScreen lalu balik) akan menganggapnya event BARU dan
     * menampilkan Snackbar yang sama lagi (bug yang dilaporkan user 2026-08-04).
     */
    fun consumeScanFeedback() {
        _scanFeedback.value = null
    }

    /** Detail file yang dilewati pada scan TERAKHIR, lengkap dengan alasannya. */
    private val _lastSkippedFiles = MutableStateFlow<List<SkippedFileInfo>>(emptyList())
    val lastSkippedFiles: StateFlow<List<SkippedFileInfo>> = _lastSkippedFiles.asStateFlow()

    /**
     * v2.16.0 -- technical debt closure: tombol "Simpan" di AddEditRuleScreen
     * sebelumnya TIDAK PERNAH punya konfirmasi sukses eksplisit (gap yang
     * sudah dicatat sejak audit v2.4.3, sengaja belum difix). Pola one-shot
     * sama seperti [ScanFeedback] (eventId, BUKAN isi teks, supaya tetap
     * trigger walau nama folder sama persis dgn save sebelumnya) --
     * DISIMPAN DI SINI (ViewModel), bukan state lokal AddEditRuleScreen,
     * karena layar itu langsung di-pop/dispose sesaat setelah simpan
     * (persis kelas bug yang sama dgn Snackbar Home v2.4.4: composable yang
     * sudah dibuang tidak bisa lagi menampilkan Snackbar-nya sendiri).
     * Dikonsumsi oleh RuleListScreen (layar TUJUAN setelah pop back), yang
     * bertahan hidup lintas navigasi tsb.
     */
    data class RuleSaveFeedback(val folderName: String, val eventId: Long)

    private val _ruleSaveFeedback = MutableStateFlow<RuleSaveFeedback?>(null)
    val ruleSaveFeedback: StateFlow<RuleSaveFeedback?> = _ruleSaveFeedback.asStateFlow()

    fun consumeRuleSaveFeedback() {
        _ruleSaveFeedback.value = null
    }

    fun runManualScan() {
        viewModelScope.launch {
            _isScanning.value = true
            val result = fileSorter.scanAndSort()
            // [fix audit P0 #2] safAccessLost dicek PALING AWAL -- dua kegagalan
            // ini butuh pesan beda (fix izin storage vs pilih ulang folder kustom
            // di Pengaturan), jangan sampai tertutup pesan Downloads generik.
            val isError = result.foldersUnreadable || result.safAccessLost
            val summary = when {
                result.safAccessLost -> "Folder kustom tidak bisa diakses. Pilih ulang folder atau kembali ke Downloads lewat Pengaturan."
                result.foldersUnreadable -> "Folder Downloads tidak terbaca. Cek izin penyimpanan."
                result.filesMoved == 0 && result.filesSkippedNoMatch == 0 -> "Tidak ada file cocok yang ditemukan."
                else -> "${result.filesMoved} file dipindahkan, ${result.filesSkippedNoMatch} dilewati."
            }
            _lastScanSummary.value = summary
            _lastSkippedFiles.value = result.skippedDetails
            _isScanning.value = false
            // Dikirim TERAKHIR, setelah isScanning kembali false, supaya urutan
            // yang diterima UI selalu: spinner hilang -> baru Snackbar/haptic muncul.
            _scanFeedback.value = ScanFeedback(summary, isError, System.currentTimeMillis())
        }
    }

    suspend fun checkBeforeSave(rule: Rule): SaveRuleCheck = ruleRepository.checkBeforeSave(rule)

    /**
     * [announce]=true HANYA dipakai jalur simpan eksplisit dari form
     * AddEditRuleScreen (lihat [RuleSaveFeedback]) -- default false supaya
     * toggle enable/disable Switch di RuleCard (yang juga lewat fungsi ini)
     * TIDAK memicu Snackbar "disimpan" berulang tiap kali digeser, yang
     * justru jadi noise bukan feedback berguna.
     */
    // [Fix bug laporan user 2026-08-27] Saklar per-rule (mis. holdBackLatestZip
    // "Tahan versi .zip terbaru") kelihatan "balik OFF sendiri" saat Edit rule
    // dibuka lagi dari daftar. Root cause: fungsi ini SEBELUMNYA fire-and-forget
    // (Job dari viewModelScope.launch dibuang, fungsi return Unit) -- pemanggil
    // di MainActivity.kt langsung navController.popBackStack() TANPA menunggu
    // tulisan DataStore selesai. Kalau user cepat buka lagi Edit rule yang sama
    // sebelum tulisan itu rampung, `rules` StateFlow yang dibaca AddEditRuleScreen
    // masih versi LAMA (toggle belum ON) -- persis gejala yang dilaporkan.
    // Fix: kembalikan Job dari launch ini supaya pemanggil yang PERLU menunggu
    // (jalur Simpan eksplisit di AddEditRuleScreen, lihat MainActivity.kt) bisa
    // `.join()` sebelum pindah layar. Pemanggil yang tidak butuh menunggu (mis.
    // toggle enable/disable per-rule di RuleCard) TETAP boleh abaikan Job hasil
    // kembalian ini -- 0 perubahan perilaku di titik itu.
    fun saveRule(rule: Rule, removeDuplicateRuleId: String? = null, announce: Boolean = false): Job =
        viewModelScope.launch {
            ruleRepository.upsertRule(rule, removeDuplicateRuleId)
            if (announce) {
                _ruleSaveFeedback.value = RuleSaveFeedback(rule.folderName, System.currentTimeMillis())
            }
        }

    fun deleteRule(ruleId: String) {
        viewModelScope.launch { ruleRepository.deleteRule(ruleId) }
    }

    fun moveRuleUp(ruleId: String) {
        viewModelScope.launch { ruleRepository.moveRuleUp(ruleId) }
    }

    fun moveRuleDown(ruleId: String) {
        viewModelScope.launch { ruleRepository.moveRuleDown(ruleId) }
    }

    fun setIntervalMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsRepository.setIntervalMinutes(minutes)
            // [Fix race ON/OFF, 2026-08-22] Dulu langsung panggil schedule()
            // dgn nilai `minutes` lokal + cek enabled terpisah -- sekarang
            // delegasi penuh ke syncFromSavedSettings (baca ulang state
            // TERBARU di dalam mutex WorkScheduler), konsisten dgn semua
            // jalur apply lain (startup/reboot/toggle).
            WorkScheduler.syncFromSavedSettings(getApplication())
        }
    }

    /**
     * [Fix Auto-Sort ON/OFF, 2026-08-21] Urutan WAJIB: persist state dulu,
     * baru update scheduler -- kalau proses mati di antara keduanya, state
     * tersimpan tetap konsisten (scheduler akan disinkronkan ulang lewat
     * WorkScheduler.rescheduleFromSavedSettings saat app dibuka lagi/reboot).
     * TIDAK menyentuh FileSorter.scanAndSort() -- manual scan selalu jalan
     * terlepas dari nilai ini.
     * [Fix race ON/OFF, 2026-08-22] Panggil syncFromSavedSettings (bukan
     * schedule()/cancel() langsung dgn parameter `enabled` lokal) -- fungsi
     * itu baca ulang DataStore FRESH di dalam mutex WorkScheduler, jadi
     * kalau ada coroutine startup/reboot lain yang "telat" jalan, dia juga
     * akan baca state OFF yang baru saja dipersist, bukan menimpanya balik.
     */
    fun setAutoSortEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAutoSortEnabled(enabled)
            WorkScheduler.syncFromSavedSettings(getApplication())
        }
    }

    fun setConflictStrategy(strategy: ConflictStrategy) {
        viewModelScope.launch { settingsRepository.setConflictStrategy(strategy) }
    }

    fun setThemeStyle(option: ThemeStyleOption) {
        viewModelScope.launch { settingsRepository.setThemeStyle(option) }
    }

    /** [Technical debt #4] Lihat dokumentasi lengkap di SettingsRepository.setScanConcurrency. */
    fun setScanConcurrency(value: Int) {
        viewModelScope.launch { settingsRepository.setScanConcurrency(value) }
    }

    /** Batch 1.0.102: minta izin Shizuku, tunggu hasil dialog, lalu laporkan hasilnya ke UI (toast). Callback di thread utama. */
    fun requestShizukuPermission(onResult: (ShizukuManager.Outcome) -> Unit) {
        viewModelScope.launch { onResult(ShizukuManager.requestPermissionAndWait(SHIZUKU_PERMISSION_WAIT_MS)) }
    }

    /** Batch 1.0.102: tombol "Cek Ulang Status": segarkan, tunggu selesai menyambung, laporkan hasil nyata ke UI. */
    fun recheckShizukuStatus(onResult: (ShizukuManager.Outcome) -> Unit) {
        viewModelScope.launch { onResult(ShizukuManager.recheck(SILENT_READY_WAIT_MS)) }
    }

    /** [Fitur baru 2026-08-17, integrasi Shizuku] Cek ulang status manual, mis. setelah user balik dari app Shizuku Manager. */
    fun refreshShizukuStatus() = ShizukuManager.refreshStatus()

    /**
     * [Fitur baru 2026-08-17, integrasi Shizuku] Simpan path folder tujuan
     * Shizuku APA ADANYA (trim spasi saja, lihat SettingsRepository) --
     * TIDAK divalidasi/dibuat di sini. Validasi keberadaan folder terjadi
     * saat scan ([FileSorter.scanAndSortViaShizuku]), BUKAN saat disimpan --
     * user boleh isi path folder yang BELUM dibuat dulu, lalu buat foldernya
     * belakangan lewat file manager, baru scan. Peringatan lengkap ada di
     * kartu "Mode Shizuku" (SettingsScreen).
     */
    fun setShizukuDestPath(path: String) {
        viewModelScope.launch { settingsRepository.setShizukuDestPath(path) }
    }

    fun clearShizukuDestPath() {
        viewModelScope.launch { settingsRepository.clearShizukuDestPath() }
    }

    fun setUseShizuku(value: Boolean) {
        viewModelScope.launch { settingsRepository.setUseShizuku(value) }
    }

    /**
     * [SAF, syarat (c) Insiden #7] Simpan folder kustom baru dari hasil
     * `ActivityResultContracts.OpenDocumentTree()` di MainActivity.
     * `takePersistableUriPermission` WAJIB dipanggil di sini SEBELUM URI
     * disimpan -- kalau provider menolak (SecurityException), URI TIDAK
     * disimpan sama sekali, supaya user tidak pernah lihat state "folder
     * aktif" yang sebenarnya tidak akan bertahan lintas restart app.
     * Folder LAMA (kalau ada) baru dilepas SETELAH folder baru sukses
     * tersimpan -- urutan ini sengaja, mencegah window singkat tanpa izin
     * valid sama sekali kalau app mati di antara dua operasi.
     */
    fun setSafTreeUri(uri: Uri) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val previous = settingsRepository.getSafTreeUri()
            try {
                app.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                return@launch
            }
            settingsRepository.setSafTreeUri(uri.toString())
            if (previous != null && previous != uri.toString()) {
                releaseSafPermission(previous)
            }
            // [Fitur baru 2026-08-18, "selamatkan uninstall"] Lihat KDoc
            // lengkap FileSorter.peekVaultBackup(). Dipanggil PERSIS SEKALI,
            // segera setelah URI baru sukses tersimpan -- BUKAN reaktif
            // berulang.
            detectVaultRestoreOffer(uri)
        }
    }

    /**
     * [Fitur baru 2026-08-18, "selamatkan uninstall" -- permintaan eksplisit
     * user] Ringkasan UI-facing dari [FileSorter.peekVaultBackup] -- payload
     * mentah ([VaultConfigBackup.Payload]) SENGAJA TIDAK diekspos ke
     * Composable (pemisahan layer UI/domain); disimpan privat di
     * [pendingVaultRestorePayload], hanya angka ringkasan yang sampai ke
     * [com.elprompter.promptvault.ui.screens.SettingsScreen].
     */
    data class VaultRestoreOfferUi(
        val rootFolderLabel: String,
        val savedAtEpochMillis: Long,
        val ruleCount: Int,
        val logCount: Int,
        val historyCount: Int
    )

    private var pendingVaultRestorePayload: VaultConfigBackup.Payload? = null

    private val _vaultRestoreOffer = MutableStateFlow<VaultRestoreOfferUi?>(null)
    val vaultRestoreOffer: StateFlow<VaultRestoreOfferUi?> = _vaultRestoreOffer.asStateFlow()

    private fun detectVaultRestoreOffer(treeUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            val parent = DocumentFile.fromTreeUri(app, treeUri) ?: return@launch
            val payload = fileSorter.peekVaultBackup(parent) ?: return@launch
            pendingVaultRestorePayload = payload
            _vaultRestoreOffer.value = VaultRestoreOfferUi(
                rootFolderLabel = parent.name ?: "folder tujuan kustom",
                savedAtEpochMillis = payload.savedAtEpochMillis,
                ruleCount = VaultConfigBackup.countRules(payload.rulesJson),
                logCount = payload.activityLog.size,
                historyCount = payload.moveHistory.size
            )
        }
    }

    /** User pilih "Mulai Kosong Saja" pada dialog tawaran restore -- buang tawaran, TIDAK mengubah data apa pun. */
    fun dismissVaultRestoreOffer() {
        pendingVaultRestorePayload = null
        _vaultRestoreOffer.value = null
    }

    /** User pilih "Pulihkan Konfigurasi Lama" -- lihat FileSorter.applyVaultRestore untuk detail penerapannya. */
    fun confirmVaultRestore() {
        val payload = pendingVaultRestorePayload ?: return
        viewModelScope.launch {
            fileSorter.applyVaultRestore(payload)
            // [Batch 1.0.75] Interval + Auto-Sort hasil restore harus diselaraskan ke WorkManager (util dilarang memakai worker).
            WorkScheduler.syncFromSavedSettings(getApplication())
            pendingVaultRestorePayload = null
            _vaultRestoreOffer.value = null
        }
    }

    /** [SAF] Kembali menyimpan hasil sortir ke Downloads/PromptVault biasa; lepas persistable permission folder tujuan yang sedang aktif. */
    fun clearSafTreeUri() {
        viewModelScope.launch {
            val previous = settingsRepository.getSafTreeUri()
            settingsRepository.clearSafTreeUri()
            if (previous != null) releaseSafPermission(previous)
        }
    }

    /**
     * [SAF, fix Bug #1 v2.10.0] Sebelumnya "release" ini terdokumentasi di
     * komentar tapi TIDAK PERNAH benar-benar dipanggil di kode manapun --
     * setiap ganti folder kustom membiarkan izin folder lama menumpuk tanpa
     * batas (leak). Di sini fungsi ini BENAR-BENAR dipanggil dari
     * [setSafTreeUri] & [clearSafTreeUri], bukan cuma didokumentasikan.
     */
    private fun releaseSafPermission(uriString: String) {
        try {
            getApplication<Application>().contentResolver.releasePersistableUriPermission(
                uriString.toUri(),
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            // Izin memang sudah tidak ada/sudah dilepas sebelumnya -- aman diabaikan.
        }
    }

    /**
     * BUG lama (ditemukan & diperbaiki 2026-08-07): sebelumnya fire-and-forget
     * (`viewModelScope.launch { fileSorter.undo(entry) }`), jadi caller (UI)
     * TIDAK PERNAH tahu hasil sebenarnya -- `ActivityLogScreen` menampilkan
     * snackbar "berhasil" SELALU, walau undo aslinya gagal (mis. file tujuan
     * sudah tidak ada). Sekarang `suspend` dan mengembalikan hasil asli dari
     * [FileSorter.undo], supaya UI bisa menampilkan pesan yang jujur.
     *
     * [Dispatcher fix, sesi ini] `FileSorter.undo()` (dan kedua turunan SAF-nya,
     * `undoSaf`/`undoSafDestination`) TIDAK punya `withContext` sendiri --
     * catatan lama di PROJECT_STATE.md soal ini SENGAJA tidak diubah di
     * [FileSorter] biar tidak menyentuh 3 fungsi sekaligus (batas file/modul).
     * Caller di `MainActivity.kt` (`onUndo = { entry -> viewModel.undoMove(entry) }`)
     * dipanggil dari `rememberCoroutineScope()` Compose -- scope itu default ke
     * `Dispatchers.Main`, jadi tanpa pembungkus ini SEMUA I/O undo (baca/tulis
     * file lokal, atau `DocumentFile`/`ContentResolver` utk SAF) jalan di
     * main thread. Sama pola & alasan dgn [checkSafAccessLost] di atas: bungkus
     * di titik pemanggilan (ViewModel), bukan ubah signature [FileSorter.undo].
     */
    suspend fun undoMove(entry: MoveHistoryEntry): Boolean =
        withContext(Dispatchers.IO) { fileSorter.undo(entry) }

    /**
     * [Fitur baru 2026-08-17 -- "sweep-select to undo", permintaan eksplisit
     * user] Undo BANYAK entri sekaligus, dipanggil dari mode seleksi-sapuan
     * di ActivityLogScreen (drag jari di atas beberapa baris utk pilih,
     * bukan tap tombol Undo satu-satu). SENGAJA sekuensial (bukan
     * `async`/paralel spt scan) -- volume undo batch biasanya kecil (user
     * pilih manual lewat sapuan jari, bukan ratusan file spt scan), dan
     * sekuensial menghindari kompleksitas tambahan menggabungkan hasil
     * paralel utk kasus yang tidak butuh performa setinggi itu. Mengembalikan
     * (jumlah sukses, jumlah gagal) -- UI menampilkan ringkasan, bukan
     * per-file (detail tetap ada di tab Log seperti biasa).
     */
    suspend fun undoMultiple(entries: List<MoveHistoryEntry>): Pair<Int, Int> = withContext(Dispatchers.IO) {
        var success = 0
        var failed = 0
        for (entry in entries) {
            if (fileSorter.undo(entry)) success++ else failed++
        }
        success to failed
    }

    /**
     * [Batch 1.0.29] Export rule = FILE konfigurasi ([RuleConfigFile]) ke [uri] pilihan user
     * (SAF `CreateDocument`), bukan teks di clipboard. Setelah ditulis, file dibaca ulang dan
     * jumlah rule dicocokkan; `onDone(jumlah)` HANYA bila cocok, `onDone(null)` bila gagal
     * (kegagalan dicatat mentah ke Log Aktivitas).
     * [Batch 1.0.75] File juga memuat SELURUH pengaturan ([SettingsSnapshot]) di kunci `settings`; token GitHub dan
     * folder SAF sengaja tidak ikut.
     */
    fun exportRulesToFile(uri: Uri, onDone: (Int?) -> Unit) {
        viewModelScope.launch {
            val savedCount: Int? = try {
                withContext(Dispatchers.IO) {
                    val resolver = getApplication<Application>().contentResolver
                    val rules = ruleRepository.getRules()
                    val envelope = RuleConfigFile.buildEnvelope(
                        rules,
                        currentVersionName(),
                        System.currentTimeMillis(),
                        settingsRepository.snapshot()
                    )
                    RuleConfigFile.writeToUri(resolver, uri, envelope)
                    val check = RuleConfigFile.readFromUri(resolver, uri)
                    if (check is RuleConfigFile.ParseResult.Success && check.rules.size == rules.size) {
                        rules.size
                    } else {
                        activityLogRepository.add(
                            LogLevel.ERROR,
                            "Export rule ke file tidak lolos verifikasi baca-ulang (${rules.size} rule ditulis); file tujuan tidak dianggap valid."
                        )
                        null
                    }
                }
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                activityLogRepository.add(LogLevel.ERROR, "Export rule ke file gagal: $e")
                null
            }
            onDone(savedCount)
        }
    }

    /**
     * [Batch 1.0.29] Import rule dari FILE konfigurasi di [uri] (SAF `OpenDocument`). Menerima
     * format baru ([RuleConfigFile.Envelope]) dan array JSON polos export lama.
     * [Batch 1.0.30] File rusak/terpotong tidak ditolak seluruhnya: rule utuh diselamatkan dan
     * hasilnya ditandai [RuleConfigFile.ImportFileOutcome.Imported.recoveredFromDamage].
     */
    fun importRulesFromFile(uri: Uri, onDone: (RuleConfigFile.ImportFileOutcome) -> Unit) {
        viewModelScope.launch {
            val outcome: RuleConfigFile.ImportFileOutcome = try {
                withContext(Dispatchers.IO) {
                    val resolver = getApplication<Application>().contentResolver
                    val imported = importParsedRules(RuleConfigFile.readFromUri(resolver, uri))
                    if (imported is RuleConfigFile.ImportFileOutcome.Imported || imported == RuleConfigFile.ImportFileOutcome.EmptyFile) {
                        restoreImportedSettings(RuleConfigFile.readSettingsFromUri(resolver, uri))
                    }
                    imported
                }
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                activityLogRepository.addRecovery(LogLevel.ERROR, "Import rule dari file gagal: $e")
                RuleConfigFile.ImportFileOutcome.Failed
            }
            onDone(outcome)
        }
    }

    /**
     * Import rule dari teks yang ditempel (export lama atau isi file konfigurasi). Jalur yang
     * sama dengan file: teks terpotong/rusak diselamatkan sebagian, bukan ditolak seluruhnya.
     */
    fun importRulesJson(text: String, onDone: (RuleConfigFile.ImportFileOutcome) -> Unit) {
        viewModelScope.launch {
            val outcome: RuleConfigFile.ImportFileOutcome = try {
                withContext(Dispatchers.IO) {
                    val imported = importParsedRules(RuleConfigFile.parseText(text))
                    if (imported is RuleConfigFile.ImportFileOutcome.Imported || imported == RuleConfigFile.ImportFileOutcome.EmptyFile) {
                        restoreImportedSettings(RuleConfigFile.parseSettingsText(text))
                    }
                    imported
                }
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                activityLogRepository.addRecovery(LogLevel.ERROR, "Import rule dari teks gagal: $e")
                RuleConfigFile.ImportFileOutcome.Failed
            }
            onDone(outcome)
        }
    }

    /** Merge by-id lewat [RuleRepository.importRules]; rule yang ditolak validasi dihitung, tidak hilang diam-diam. */
    private suspend fun importParsedRules(parsed: RuleConfigFile.ParseResult): RuleConfigFile.ImportFileOutcome =
        when (parsed) {
            is RuleConfigFile.ParseResult.Success -> importRuleList(parsed.rules, recoveredFromDamage = false)
            is RuleConfigFile.ParseResult.Recovered -> importRuleList(parsed.rules, recoveredFromDamage = true)
            is RuleConfigFile.ParseResult.UnsupportedVersion -> RuleConfigFile.ImportFileOutcome.UnsupportedVersion(parsed.version)
            RuleConfigFile.ParseResult.Invalid -> RuleConfigFile.ImportFileOutcome.Invalid
        }

    /**
     * [Batch 1.0.75] Terapkan pengaturan dari file impor (null = file lama tanpa pengaturan, tidak ada yang berubah),
     * lalu selaraskan scheduler (interval / Auto-Sort) dan catat ke Log Aktivitas apa saja yang dipulihkan.
     */
    private suspend fun restoreImportedSettings(snapshot: SettingsSnapshot?) {
        if (snapshot == null) return
        val applied = settingsRepository.applySnapshot(snapshot)
        if (applied.isEmpty()) return
        WorkScheduler.syncFromSavedSettings(getApplication())
        val shizukuNote = if (snapshot.useShizuku == true) {
            " Mode Shizuku ikut dipulihkan: berikan ulang izin Shizuku bila scan berhenti."
        } else {
            ""
        }
        activityLogRepository.addRecovery(LogLevel.INFO, "Pengaturan dipulihkan dari file konfigurasi: ${applied.joinToString(", ")}.$shizukuNote")
    }

    private suspend fun importRuleList(rules: List<Rule>, recoveredFromDamage: Boolean): RuleConfigFile.ImportFileOutcome {
        if (rules.isEmpty()) return RuleConfigFile.ImportFileOutcome.EmptyFile
        val result = ruleRepository.importRules(rules)
        return RuleConfigFile.ImportFileOutcome.Imported(
            importedCount = result.importedCount,
            skippedInvalid = rules.size - result.importedCount,
            recoveredFromDamage = recoveredFromDamage
        )
    }

    /**
     * [Batch 1.0.31] Status pemulihan rule dari file di penyimpanan (folder Documents atau folder
     * pilihan user). [result] = null berarti belum pernah dipindai. [manualEventId] naik HANYA
     * saat pemindaian manual selesai (pola eventId seperti [ScanFeedback]) sehingga layar tahu
     * kapan harus menampilkan hasilnya. [bannerDismissed] menyembunyikan banner sampai pemindaian
     * manual berikutnya atau sampai app dibuka ulang.
     */
    data class RuleRecoveryState(
        val scanning: Boolean = false,
        val result: RuleRecoveryScanner.ScanResult? = null,
        val scanFailed: Boolean = false,
        val bannerDismissed: Boolean = false,
        val manualEventId: Long = 0L
    )

    private val _ruleRecovery = MutableStateFlow(RuleRecoveryState())
    val ruleRecovery: StateFlow<RuleRecoveryState> = _ruleRecovery.asStateFlow()

    /** Pindai folder Documents (butuh izin akses semua file di Android 11+; tanpa izin hasilnya `accessDenied`). */
    fun scanRuleRecoveryFromDocuments() {
        viewModelScope.launch { runRuleRecoveryScan(manual = true) { app -> scanDocumentsForRecovery(app) } }
    }

    /** Pindai folder pilihan user (SAF), untuk lokasi ekspor di luar Documents atau saat izin akses semua file tidak ada. */
    fun scanRuleRecoveryFromTree(treeUri: Uri) {
        viewModelScope.launch {
            runRuleRecoveryScan(manual = true) { app ->
                RuleRecoveryScanner.scanTree(app, treeUri, ruleRepository.getRules())
            }
        }
    }

    fun dismissRuleRecoveryBanner() {
        _ruleRecovery.update { it.copy(bannerDismissed = true) }
    }

    private suspend fun scanDocumentsForRecovery(app: Application): RuleRecoveryScanner.ScanResult =
        RuleRecoveryScanner.scanDocuments(app.contentResolver, ruleRepository.getRules())

    private suspend fun runRuleRecoveryScan(
        manual: Boolean,
        source: suspend (Application) -> RuleRecoveryScanner.ScanResult
    ) {
        _ruleRecovery.update { it.copy(scanning = true) }
        val result = try {
            source(getApplication<Application>())
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            activityLogRepository.addRecovery(LogLevel.ERROR, "Pemindaian rule di penyimpanan gagal: $e")
            null
        }
        if (result != null) {
            // [Batch 1.0.32] Rincian per file (berapa rule terbaca, rusak, tidak terbaca) supaya jumlah rule yang ditemukan bisa dijelaskan.
            // Best-effort: gagal menulis log TIDAK boleh membuat status pemindaian tersangkut.
            // [Batch 1.0.135] Pemindaian otomatis hanya dicatat bila ada yang perlu diperhatikan; manual selalu dicatat.
            if (manual || RuleRecoveryScanner.isNoteworthy(result)) {
                try {
                    activityLogRepository.addRecovery(LogLevel.INFO, RuleRecoveryScanner.describe(result))
                } catch (e: Exception) {
                    currentCoroutineContext().ensureActive()
                }
            }
        }
        _ruleRecovery.update { state ->
            state.copy(
                scanning = false,
                result = result ?: state.result,
                scanFailed = result == null,
                bannerDismissed = if (manual) false else state.bannerDismissed,
                manualEventId = if (manual) System.currentTimeMillis() else state.manualEventId
            )
        }
    }

    /**
     * [Batch 1.0.31] Tambahkan rule pilihan user ([selectedIds] = id rule kandidat) lewat
     * [RuleRepository.restoreMissingRules]: rule yang sudah ada TIDAK ditimpa. Rule yang dipilih
     * dikeluarkan dari daftar tawaran; `onDone(null)` bila gagal (dicatat mentah ke Log Aktivitas).
     */
    fun restoreRecoveredRules(selectedIds: Set<String>, onDone: (RuleRestorePlan?) -> Unit) {
        viewModelScope.launch {
            val plan: RuleRestorePlan? = try {
                val chosen = _ruleRecovery.value.result?.candidates.orEmpty().filter { it.rule.id in selectedIds }
                val outcome = withContext(Dispatchers.IO) { ruleRepository.restoreMissingRules(chosen.map { it.rule }) }
                activityLogRepository.addRecovery(
                    LogLevel.INFO,
                    "Pemulihan rule dari file di penyimpanan: ${outcome.toAdd.size} rule ditambahkan tanpa menimpa rule yang ada, " +
                        "${outcome.skippedExisting} sudah ada, ${outcome.skippedInvalid} tidak valid."
                )
                _ruleRecovery.update { state ->
                    val remaining = state.result?.candidates.orEmpty().filter { it.rule.id !in selectedIds }
                    state.copy(result = state.result?.copy(candidates = remaining))
                }
                outcome
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                activityLogRepository.addRecovery(LogLevel.ERROR, "Pemulihan rule dari file di penyimpanan gagal: $e")
                null
            }
            onDone(plan)
        }
    }

    suspend fun findAllOverlaps() = ruleRepository.findAllOverlaps()

    /** Uji pattern include+exclude langsung terhadap isi Downloads saat ini (belum tersimpan sebagai rule). */
    suspend fun previewPattern(pattern: String, excludePattern: String = ""): PatternPreviewResult =
        fileSorter.previewPatternMatches(pattern, excludePattern)

    /** Nama file asli (semua ekstensi, sejak fix 2026-08-13) di Downloads, untuk layar Diagnostik. */
    fun listDownloadsFileNames(): List<String> = fileSorter.listDownloadsCandidateFileNames()

    // [Fitur baru 2026-08-19, Release Downloader Spec] In-app updater --
    // cek rilis terbaru GitHub + download APK streaming, lihat
    // update/UpdateRepository.kt untuk implementasi lengkap sesuai spec
    // (Okio sink, timeout 15s/20s, followRedirects, header Authorization/
    // Accept). State di sini murni pass-through hasil repository ke UI
    // (SettingsScreen), pola sama dengan StateFlow lain di file ini.

    private val _updateCheckState = MutableStateFlow<UpdateCheckResult?>(null)
    val updateCheckState: StateFlow<UpdateCheckResult?> = _updateCheckState.asStateFlow()

    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()

    /**
     * [Batch 1.0.82, diperluas Batch 1.0.123] Isi lencana pembaruan di baris judul Beranda (cek senyap saat aplikasi dibuka, atau
     * cek manual di Pengaturan). [UpdateBadge.Unknown] = belum ada jawaban pasti (tidak tampil); [UpdateBadge.Available] = ada rilis
     * baru ("Update vX"); [UpdateBadge.Latest] = GitHub menjawab pasti bahwa versi terpasang sudah terbaru (centang, tetap tampil
     * sampai ada rilis lebih baru). Peralihan diatur [UpdateBadge.after]: hanya jawaban pasti yang mengubah isi; galat dan jaringan
     * putus pada cek senyap sengaja diabaikan (tidak ada pesan, tidak ada log). Disimpan di memori saja (hilang bersama proses).
     */
    private val _updateBadge = MutableStateFlow<UpdateBadge>(UpdateBadge.Unknown)
    val updateBadge: StateFlow<UpdateBadge> = _updateBadge.asStateFlow()

    /** Versi terpasang saat ini, dibaca dari PackageManager -- pola sama dgn [CrashLogger.writeCrashLog]
     * (bukan BuildConfig.VERSION_NAME, karena `buildFeatures.buildConfig` sengaja tidak diaktifkan). */
    private fun currentVersionName(): String = try {
        val app = getApplication<Application>()
        app.packageManager.getPackageInfo(app.packageName, 0).versionName ?: "0.0.0"
    } catch (_: Exception) {
        "0.0.0"
    }

    fun checkForUpdate() {
        viewModelScope.launch {
            _updateCheckState.value = UpdateCheckResult.Checking
            val result = updateRepository.checkLatestRelease(currentVersionName(), githubToken.value)
            _updateCheckState.value = result
            _updateBadge.value = UpdateBadge.after(_updateBadge.value, result)
        }
    }

    /** Putaran cek senyap yang sedang berjalan; mencegah dua putaran paralel (mis. `init` dan `MainActivity.onStart` berurutan). */
    private var silentUpdateJob: Job? = null

    /** Jam monoton ([SystemClock.elapsedRealtime]) saat putaran cek senyap terakhir selesai; `null` = belum pernah. */
    private var silentCheckAtMs: Long? = null

    /** Putaran cek senyap terakhir berakhir dengan jawaban pasti (lihat [UpdateRefreshPolicy.isAnswer]). */
    private var silentCheckAnswered = false

    /**
     * [Batch 1.0.82, direvisi Batch 1.0.121] Cek senyap rilis terbaru GitHub untuk lencana "Update vX" di Beranda. Dipanggil dari
     * `init` dan tiap `MainActivity.onStart` (aplikasi kembali ke latar depan), dibatasi [UpdateRefreshPolicy.isDue] supaya hemat
     * batas laju GitHub. Sebelumnya hanya SEKALI per proses dan tanpa percobaan ulang, sehingga rilis baru yang terbit saat proses
     * masih hidup, atau jaringan yang belum siap saat dibuka, membuat lencana tidak muncul. Sekarang: sampai
     * [UpdateRefreshPolicy.MAX_ATTEMPTS] percobaan (jeda 1,5 / 4 / 12 detik, Batch 1.0.124) untuk galat dan rilis tanpa APK; hasil
     * lain-lain tidak mengubah lencana (nilai terakhir yang diketahui dipertahankan). Hanya jawaban pasti yang diterapkan lewat
     * [applySilentUpdateResult]; tidak ada pesan ke layar. Batch 1.0.124: tiap keputusan dicatat SATU baris `Log.i` (tag
     * [UPDATE_LOG_TAG], lolos penyaring diagnostik lewat awalan "PromptVault"): dilewati (job aktif / belum waktunya), hasil tiap
     * percobaan beserta lamanya, dan akhir putaran. Dulu seluruh jalur ini senyap total, sehingga lencana yang tidak muncul tidak
     * bisa dibuktikan penyebabnya (laporan user: video 6 Des 2026).
     */
    fun refreshUpdateSilently() {
        if (silentUpdateJob?.isActive == true) {
            Log.i(UPDATE_LOG_TAG, "skip: putaran sebelumnya masih berjalan")
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (!UpdateRefreshPolicy.isDue(now, silentCheckAtMs, silentCheckAnswered)) {
            val sinceMs = now - (silentCheckAtMs ?: now)
            Log.i(UPDATE_LOG_TAG, "skip: belum waktunya (sejak cek terakhir $sinceMs ms, jawaban pasti=$silentCheckAnswered)")
            return
        }
        silentUpdateJob = viewModelScope.launch {
            var answered = false
            try {
                for (attempt in 1..UpdateRefreshPolicy.MAX_ATTEMPTS) {
                    val startedAt = SystemClock.elapsedRealtime()
                    val result = fetchLatestForSilentCheck()
                    Log.i(
                        UPDATE_LOG_TAG,
                        "percobaan $attempt/${UpdateRefreshPolicy.MAX_ATTEMPTS}: ${UpdateRefreshPolicy.describe(result)} " +
                            "(${SystemClock.elapsedRealtime() - startedAt} ms)"
                    )
                    answered = applySilentUpdateResult(result)
                    if (answered) break
                    delay(UpdateRefreshPolicy.retryDelayMs(attempt) ?: break)
                }
            } finally {
                silentCheckAtMs = SystemClock.elapsedRealtime()
                silentCheckAnswered = answered
                Log.i(UPDATE_LOG_TAG, "putaran selesai: jawaban pasti=$answered, lencana=${_updateBadge.value}")
            }
        }
    }

    /**
     * Satu permintaan GET ke GitHub Releases. Token tersimpan dipakai bila sudah termuat (saat `init` DataStore belum terbaca,
     * jadi percobaan pertama bisa tanpa token); bila GitHub menolaknya (HTTP 401) diulang SEKALI tanpa token, sebab repo ini
     * publik dan token kedaluwarsa tidak boleh mematikan lencana.
     */
    private suspend fun fetchLatestForSilentCheck(): UpdateCheckResult {
        val current = currentVersionName()
        val token = githubToken.value
        val first = updateRepository.checkLatestRelease(current, token)
        return if (UpdateRefreshPolicy.shouldRetryWithoutToken(first, usedToken = !token.isNullOrBlank())) {
            updateRepository.checkLatestRelease(current, null)
        } else {
            first
        }
    }

    /**
     * Menerapkan hasil cek senyap. Lencana diperbarui lewat [UpdateBadge.after]: [UpdateCheckResult.UpdateAvailable] = "Update vX",
     * [UpdateCheckResult.UpToDate] = centang "Versi terbaru" (Batch 1.0.123; dulu lencana dikosongkan), hasil lain tidak mengubah
     * lencana. Khusus [UpdateCheckResult.UpdateAvailable], kartu Pembaruan di Pengaturan ikut terisi bila kosong atau masih memuat
     * rilis lama DAN tidak ada unduhan yang berjalan/selesai (jangan merusak instal yang sedang berlangsung). Mengembalikan
     * `true` bila hasilnya jawaban pasti.
     */
    private fun applySilentUpdateResult(result: UpdateCheckResult): Boolean {
        _updateBadge.value = UpdateBadge.after(_updateBadge.value, result)
        if (result is UpdateCheckResult.UpdateAvailable) {
            val shown = _updateCheckState.value
            val shownIsReplaceable = shown == null || shown is UpdateCheckResult.UpdateAvailable
            if (shownIsReplaceable && _downloadState.value is DownloadState.Idle) _updateCheckState.value = result
        }
        return UpdateRefreshPolicy.isAnswer(result)
    }

    /** Reset state pengecekan (mis. saat user menutup kartu hasil "sudah versi terbaru"/error). */
    fun dismissUpdateCheck() {
        _updateCheckState.value = null
    }

    fun downloadUpdate(asset: GithubAssetDto) {
        viewModelScope.launch {
            _downloadState.value = DownloadState.Downloading(0L, 0L)
            _downloadState.value = updateRepository.downloadApk(asset, githubToken.value) { progress ->
                _downloadState.value = progress
            }
        }
    }

    /** `true` selama satu pemasangan berjalan; mencegah ketukan ganda memulai dua instal. */
    private var silentInstallRunning = false

    /**
     * Batch 1.0.101: pasang APK pembaruan di [filePath]. Shizuku dipastikan siap lebih dulu ([ShizukuManager.awaitReady],
     * menunggu hanya selama BINDING). Siap: instal diam-diam ([ShizukuManager.installApkSilently]); [onSilentStarted] dipanggil
     * lebih dulu (UI memberi tahu bahwa aplikasi akan tertutup). Instal sukses pada paket app sendiri mematikan proses app,
     * jadi tidak ada langkah sesudahnya. Tidak siap atau gagal: alasan mentah dicatat di log Pemulihan dan dikirim ke
     * [onSilentFailed] (UI menampilkannya), lalu [onFallback] membuka installer sistem. Callback jalan di thread utama.
     */
    fun installUpdate(
        filePath: String,
        onSilentStarted: () -> Unit,
        onSilentFailed: (String) -> Unit,
        onFallback: () -> Unit
    ) {
        if (silentInstallRunning) return
        silentInstallRunning = true
        viewModelScope.launch {
            try {
                val failure: String? = if (!ShizukuManager.awaitReady(SILENT_READY_WAIT_MS, SHIZUKU_PERMISSION_WAIT_MS)) {
                    val status = ShizukuManager.status.value
                    "Shizuku belum siap (status $status)" +
                        if (status == ShizukuManager.Status.PERMISSION_DENIED) ": izin belum diberikan, buka Beranda > tab Shizuku" else ""
                } else {
                    onSilentStarted()
                    val result = withContext(Dispatchers.IO) { ShizukuManager.installApkSilently(filePath) }
                    if (result.success) null else result.detail
                }
                if (failure != null) {
                    activityLogRepository.addRecovery(
                        LogLevel.WARNING,
                        "Instal diam-diam via Shizuku gagal, memakai installer sistem. $failure"
                    )
                    onSilentFailed(failure)
                    onFallback()
                }
            } finally {
                silentInstallRunning = false
            }
        }
    }

    fun resetDownloadState() {
        _downloadState.value = DownloadState.Idle
    }

    // [Batch 1.0.30] Di akhir kelas supaya semua properti sudah terinisialisasi. Satu kali saat
    // ViewModel dibuat: deteksi teks rule tersimpan yang rusak/terpotong lalu pulihkan rule yang utuh.
    init {
        viewModelScope.launch {
            try {
                ruleRepository.healStoredRulesIfDamaged()?.let { heal ->
                    val message = if (heal.healed) {
                        "Teks rule tersimpan terdeteksi rusak/terpotong: ${heal.recovered} rule utuh dipulihkan, teks mentah dicadangkan. " +
                            "Rule yang rusak atau berada setelah titik putus tidak bisa dibaca."
                    } else {
                        "Teks rule tersimpan terdeteksi rusak dan tidak ada rule utuh yang bisa dipulihkan; teks mentah dibiarkan utuh (tidak ditimpa)."
                    }
                    activityLogRepository.addRecovery(if (heal.healed) LogLevel.WARNING else LogLevel.ERROR, message)
                }
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                activityLogRepository.addRecovery(LogLevel.ERROR, "Pemeriksaan teks rule tersimpan gagal: $e")
            }
            // [Batch 1.0.31] Setelah pemeriksaan di atas (rule tersimpan sudah dipulihkan semaksimal mungkin):
            // cari rule di Documents yang belum ada di aplikasi. Hanya membaca; hasilnya jadi banner di Kelola Rule.
            runRuleRecoveryScan(manual = false) { app -> scanDocumentsForRecovery(app) }
        }
        // [Batch 1.0.82] Terpisah dari coroutine di atas supaya cek jaringan tidak menunggu / menahan pemulihan rule.
        refreshUpdateSilently()
    }
}

/**
 * Fungsi murni (bukan member class, gampang di-reason-about) -- lihat KDoc
 * lengkap di [MainViewModel.homeStats] soal sumber data & caveat cap 200
 * entri. `nowMillis` diparameterkan (bukan `System.currentTimeMillis()`
 * inline) supaya fungsi ini gampang dites tanpa mock waktu sistem, walau
 * belum ada test unit utk ini di batch ini.
 */
private fun computeHomeStats(entries: List<MoveHistoryEntry>, nowMillis: Long = System.currentTimeMillis()): MainViewModel.HomeStats {
    val weekStart = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val monthStart = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    var week = 0
    var month = 0
    entries.forEach { entry ->
        if (entry.timestampMillis >= monthStart) month++
        if (entry.timestampMillis >= weekStart) week++
    }
    return MainViewModel.HomeStats(thisWeek = week, thisMonth = month)
}

/**
 * Fungsi murni (bukan member class), pola sama dgn [computeHomeStats] --
 * lihat KDoc lengkap di [MainViewModel.statisticsData]. Bucket harian
 * dibangun MUNDUR dari hari ini (offset 13..0, jadi array hasil urut
 * KRONOLOGIS lama->baru, siap dipakai langsung sbg sumbu-X grafik tanpa
 * perlu sort ulang di layer UI). Entri di luar window 14 hari TETAP masuk
 * [totalAllTime]/[perRule] (tidak dibuang), cuma tidak ikut [dailyTrend].
 */
private fun computeStatisticsData(entries: List<MoveHistoryEntry>, nowMillis: Long = System.currentTimeMillis()): MainViewModel.StatisticsData {
    val dayFormat = SimpleDateFormat("d/M", Locale.getDefault())
    val dayStarts = (13 downTo 0).map { offset ->
        Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -offset)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val counts = IntArray(dayStarts.size)
    entries.forEach { entry ->
        for (i in dayStarts.indices.reversed()) {
            if (entry.timestampMillis >= dayStarts[i]) {
                counts[i]++
                break
            }
        }
    }
    val dailyTrend = dayStarts.indices.map { i ->
        MainViewModel.StatisticsData.DayBucket(dayFormat.format(Date(dayStarts[i])), counts[i])
    }
    val perRule = entries.groupingBy { it.ruleFolderName }.eachCount()
        .map { (folder, count) -> MainViewModel.StatisticsData.RuleBucket(folder, count) }
        .sortedByDescending { it.count }
    return MainViewModel.StatisticsData(totalAllTime = entries.size, dailyTrend = dailyTrend, perRule = perRule)
}
