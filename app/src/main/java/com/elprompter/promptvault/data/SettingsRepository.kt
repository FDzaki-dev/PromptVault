package com.elprompter.promptvault.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

/** Apa yang terjadi kalau file tujuan sudah ada nama yang sama persis. */
enum class ConflictStrategy {
    RENAME,     // default lama: tambah _1, _2, dst
    SKIP,       // biarkan file di Downloads, jangan dipindah
    OVERWRITE   // timpa file yang ada di tujuan (destruktif, tidak bisa di-undo file lamanya)
}

/**
 * (v8.23.2) Gaya visual primitif `TactileSurface` -- DIPINDAH ke sini dari
 * `ui/components/ThemeStyleToggle.kt` (v8.23.0, kerangka) supaya lapisan
 * data yang punya persistensi, bukan komponen UI. Default GLASSMORPHISM
 * (sudah jadi visual de facto app sejak v8.23.1 -- bukan perubahan default
 * baru, cuma sekarang eksplisit tersimpan & bisa diganti user).
 *
 * (v8.23.4) `MATERIAL3` ditambah -- gaya ke-3, flat/opaque (perilaku
 * `TactileSurface` v8.0.0 sebelum Glassmorphism dihidupkan lagi), diminta
 * eksplisit user ("biar 3 theme bisa digunakan").
 *
 * (v8.31.1) `HYBRID` ditambah -- gaya ke-4, permintaan eksplisit user:
 * "terapkan hybrid style pada theme Material 3" + klarifikasi "Cupertino
 * style yang mau di hybrid". Kerangka warna/elevasi tetap 100% jalur M3
 * flat (SAMA PERSIS cabang MATERIAL3 di `TactileSurface`), + 1 aksen
 * signature Cupertino: hairline border SELALU tampil (lihat
 * `HybridTokens.kt`) -- gaya list/card iOS yang mengandalkan garis tipis
 * utk pemisah, bukan shadow tebal. "Hybrid" = kerangka M3 + aksen
 * Cupertino itu, BUKAN gaya ke-5 dari nol.
 *
 * (v8.31.4) RESTYLING -- keputusan eksplisit user: "mending restyling dari
 * hybrid -> Cupertino style murni total". `HYBRID` -> `CUPERTINO`
 * (rename konstanta, BUKAN gaya ke-5 baru -- tetap gaya ke-4 yang sama,
 * cuma arah pengembangan lanjutannya sekarang penuh identitas Cupertino,
 * bukan cuma "M3 + aksen"). CATATAN MIGRASI JUJUR: `valueOf()` di bawah
 * SUDAH `runCatching{}.getOrDefault(DEFAULT_THEME_STYLE)` sejak awal --
 * siapa pun yang sempat memilih "HYBRID" sebelum rename ini (persis kasus
 * user sesi ini sendiri, baru saja tes gaya itu) akan otomatis fallback ke
 * [DEFAULT_THEME_STYLE] tanpa crash, TAPI pilihannya akan ke-reset diam-diam
 * -- WAJIB pilih ulang "Cupertino" manual di Pengaturan -> Tampilan setelah
 * update ini.
 *
 * (Batch 1.0.37) `COSMIC_ORANGE` ditambah -- gaya ke-5, permintaan eksplisit user ("Cosmic Orange" lengkap
 * dengan ornamen khas di background dan kartu, tanpa membebani GPU). Nilai baru ini kompatibel mundur:
 * `valueOf()` di bawah tidak berubah, instalasi lama yang menyimpan 4 nilai lama tetap terbaca.
 *
 * (Batch 1.0.43) `MIDNIGHT_FOREST` ditambah -- gaya ke-6, permintaan eksplisit user (tema "Midnight Forest" dengan
 * ornamen khas, tanpa membebani GPU). Kompatibel mundur dengan alasan yang sama.
 *
 * (Batch 1.0.98) `DESERT_TITANIUM` ditambah -- gaya ke-7, permintaan eksplisit user (tema "Desert Titanium": palet
 * titanium + emas champagne + ambar + turkuas, ornamen statis khas). Ditambah di AKHIR dan kompatibel mundur: nilai lama
 * tetap terbaca, nama enum yang tersimpan tidak berubah.
 *
 * (Batch 1.0.100) `BURGUNDY_FROST` ditambah -- gaya ke-8, permintaan eksplisit user (tema Burgundy dipadukan skema warna dingin,
 * ornamen statis berkelas, kesan old money). Ditambah di AKHIR dan kompatibel mundur, alasan sama dengan Desert Titanium.
 *
 * (Batch 1.0.108) `SAKURA_MIDNIGHT` ditambah -- gaya ke-9, pilihan user dari opsi tema berikutnya (indigo malam + sakura + wisteria + emas
 * pudar, bulan purnama, ranting sakura, siluet torii/pagoda). Ditambah di AKHIR dan kompatibel mundur, alasan sama dengan Burgundy Frost.
 */
enum class ThemeStyleOption {
    GLASSMORPHISM, NEUMORPHISM, MATERIAL3, CUPERTINO, COSMIC_ORANGE, MIDNIGHT_FOREST, DESERT_TITANIUM, BURGUNDY_FROST, SAKURA_MIDNIGHT
}

/**
 * [Batch 1.0.75] Cuplikan SELURUH pengaturan pengguna yang ikut dicadangkan ke file JSON (ekspor manual
 * [com.elprompter.promptvault.util.RuleConfigFile.Envelope] dan cadangan konfigurasi vault
 * [com.elprompter.promptvault.util.VaultConfigBackup]). Semua field nullable: `null` = tidak ada di file
 * (file versi lama) sehingga pengaturan itu TIDAK disentuh saat pemulihan.
 *
 * SENGAJA TIDAK termasuk: token GitHub (rahasia), URI folder SAF (izin URI dicabut Android saat uninstall,
 * tidak portabel), ringkasan widget dan cache folder SAF (data turunan), penanda onboarding / izin
 * notifikasi (state, bukan konfigurasi).
 */
@Serializable
data class SettingsSnapshot(
    val intervalMinutes: Int? = null,
    val conflictStrategy: String? = null,
    val scanConcurrency: Int? = null,
    val themeStyle: String? = null,
    val autoSortEnabled: Boolean? = null,
    val useShizuku: Boolean? = null,
    val shizukuDestPath: String? = null
)

/**
 * Menyimpan interval auto-scan dan strategi konflik nama file.
 *
 * v2.16.0 -- `ThemeMode` (SYSTEM/LIGHT/DARK) DIHAPUS TOTAL (technical debt
 * closure). Sejak tema di-override ke AMOLED Glassmorphism Hybrid (v2.14.0),
 * `PromptVaultTheme` sudah HARDCODE satu skema gelap -- `darkTheme` di sana
 * cuma parameter mati yang selalu diabaikan. Opsi "Terang"/"Ikuti Sistem" di
 * Pengaturan TIDAK PERNAH benar-benar mengubah tampilan sejak saat itu (known
 * limitation yang tercatat di PROJECT_STATE.md). Daripada terus dibiarkan
 * sebagai UI yang berbohong ke user, opsinya dihapus sampai ke akar -- kalau
 * suatu saat mode terang beneran diminta lagi, itu FITUR BARU (implementasi
 * ulang dari nol di Theme.kt + Color.kt), bukan "mengaktifkan lagi" kode ini.
 */
class SettingsRepository(private val context: Context) {

    private val intervalKey = intPreferencesKey("auto_scan_interval_minutes")
    private val conflictKey = stringPreferencesKey("conflict_strategy")
    private val themeStyleKey = stringPreferencesKey("theme_style_option")
    private val safTreeUriKey = stringPreferencesKey("saf_tree_uri")
    private val autoSortEnabledKey = booleanPreferencesKey("auto_sort_enabled")
    private val scanConcurrencyKey = intPreferencesKey("scan_concurrency")
    // [Fitur baru 2026-08-17, integrasi Shizuku] Path filesystem absolut
    // (BUKAN content:// URI -- Shizuku bypass SAF sepenuhnya) folder tujuan
    // kustom via Shizuku. `useShizukuKey` menentukan mode ini AKTIF atau
    // tidak -- kalau true, FileSorter SAMA SEKALI tidak menyentuh cabang SAF
    // lama (lihat FileSorter.scanAndSort), jadi kedua mode ini SALING
    // EKSKLUSIF by design (bukan campur/prioritas implisit).
    private val shizukuDestPathKey = stringPreferencesKey("shizuku_dest_path")
    private val useShizukuKey = booleanPreferencesKey("use_shizuku")
    private val githubTokenKey = stringPreferencesKey("github_pat_token")
    private val widgetSummaryKey = stringPreferencesKey("widget_last_scan_summary")
    companion object {
        const val DEFAULT_INTERVAL_MINUTES = 15
        val ALLOWED_INTERVALS = listOf(15, 30, 60, 120, 240)
        val DEFAULT_CONFLICT_STRATEGY = ConflictStrategy.RENAME
        val DEFAULT_THEME_STYLE = ThemeStyleOption.GLASSMORPHISM

        /**
         * [Technical debt #4 di PROJECT_STATE.md, dieksekusi 2026-08-13 atas
         * instruksi eksplisit user] `SCAN_CONCURRENCY` dulunya konstanta mati
         * `private const val SCAN_CONCURRENCY = 6` di FileSorter.kt (v2.4.0),
         * DICATAT sebagai "asumsi teknis AI, belum divalidasi profiling nyata,
         * belum configurable" -- sengaja TIDAK diubah waktu itu karena tidak
         * ada data profiling utk pilih angka lain yang lebih benar (ganti
         * tebakan dengan tebakan lain = tidak ada gunanya).
         *
         * Fix ini TIDAK mengklaim akhirnya ada data profiling (tetap tidak
         * ada) -- yang berubah HANYA "belum configurable" jadi "configurable".
         * `DEFAULT_SCAN_CONCURRENCY` tetap 6 (nilai lama, PERILAKU DEFAULT
         * TIDAK BERUBAH utk siapa pun yang tidak pernah membuka setting ini --
         * nol regresi utk mayoritas user). User yang device-nya kelas
         * atas/Downloads-nya berisi ribuan file sekarang BISA menaikkan
         * sendiri tanpa perlu rilis baru; yang device-nya lemah bisa
         * menurunkan kalau scan terasa berat. `ALLOWED_SCAN_CONCURRENCY`
         * dibatasi 2..12 (bukan bebas/unbounded): di bawah 2 nyaris
         * menghilangkan manfaat paralelisme yang jadi alasan fitur ini ada
         * (v2.4.0), di atas 12 berisiko membuka terlalu banyak file handle/
         * RandomAccessFile bersamaan di HP kelas bawah (alasan asli angka 6
         * dipilih, lihat komentar lama di FileSorter.kt) -- rentang ini
         * MEMBATASI risiko tanpa perlu data profiling utk menentukan batas
         * amannya (batas atas & bawah masuk akal secara teknis, bukan cuma
         * tebakan sembarang).
         */
        const val DEFAULT_SCAN_CONCURRENCY = 6
        val ALLOWED_SCAN_CONCURRENCY = listOf(2, 4, 6, 8, 12)

        // v8.0.0 -- Toggle tema `useAltTheme` (2026-08-15, 2 preset tetap)
        // DIHAPUS TOTAL bersama seluruh key/flow/getter/setter-nya (lihat
        // Theme.kt/Color.kt): rombak total ke "default Material 3 murni" =
        // SATU ColorScheme baku, bukan lagi toggle antar 2 preset kustom.
    }

    val intervalMinutesFlow: Flow<Int> = context.promptVaultDataStore.data.map { prefs ->
        prefs[intervalKey] ?: DEFAULT_INTERVAL_MINUTES
    }

    suspend fun getIntervalMinutes(): Int = intervalMinutesFlow.first()

    suspend fun setIntervalMinutes(minutes: Int) {
        val safe = if (minutes in ALLOWED_INTERVALS) minutes else DEFAULT_INTERVAL_MINUTES
        context.promptVaultDataStore.edit { prefs -> prefs[intervalKey] = safe }
    }

    val conflictStrategyFlow: Flow<ConflictStrategy> = context.promptVaultDataStore.data.map { prefs ->
        runCatching { ConflictStrategy.valueOf(prefs[conflictKey] ?: "") }.getOrDefault(DEFAULT_CONFLICT_STRATEGY)
    }

    suspend fun getConflictStrategy(): ConflictStrategy = conflictStrategyFlow.first()

    suspend fun setConflictStrategy(strategy: ConflictStrategy) {
        context.promptVaultDataStore.edit { prefs -> prefs[conflictKey] = strategy.name }
    }

    val themeStyleFlow: Flow<ThemeStyleOption> = context.promptVaultDataStore.data.map { prefs ->
        runCatching { ThemeStyleOption.valueOf(prefs[themeStyleKey] ?: "") }.getOrDefault(DEFAULT_THEME_STYLE)
    }

    suspend fun getThemeStyle(): ThemeStyleOption = themeStyleFlow.first()

    suspend fun setThemeStyle(option: ThemeStyleOption) {
        context.promptVaultDataStore.edit { prefs -> prefs[themeStyleKey] = option.name }
    }

    /**
     * [Fix Auto-Sort ON/OFF, 2026-08-21] Master switch scheduler background --
     * default `true` (backward compatibility: user existing yang belum pernah
     * menyentuh toggle ini tetap dapat perilaku lama, auto-sort tetap jalan).
     * Ini murni scheduler concern (WorkManager schedule/cancel) -- TIDAK
     * menyentuh [FileSorter.scanAndSort] sama sekali, manual scan selalu
     * berfungsi terlepas dari nilai ini.
     */
    val autoSortEnabledFlow: Flow<Boolean> = context.promptVaultDataStore.data.map { prefs ->
        prefs[autoSortEnabledKey] ?: true
    }

    suspend fun getAutoSortEnabled(): Boolean = autoSortEnabledFlow.first()

    suspend fun setAutoSortEnabled(enabled: Boolean) {
        context.promptVaultDataStore.edit { prefs -> prefs[autoSortEnabledKey] = enabled }
    }

    /**
     * [PENDING QUEUE #1, v8.22.1 -> dieksekusi 2026-08-22] Ringkasan hasil
     * scan TERAKHIR (auto-sort periodik ATAU manual widget), dipush ke
     * RemoteViews widget lewat [ScanWidgetProvider.notifyScanCompleted]
     * segera setelah scan selesai (lihat ScanExecution.kt), DAN dibaca
     * ulang dari sini saat widget di-resize/reboot/baru ditambahkan
     * (`onUpdate`) supaya tidak balik ke teks statis lama begitu proses
     * widget di-restart OS. `null` = belum pernah ada scan sejak install.
     */
    val widgetLastScanSummaryFlow: Flow<String?> = context.promptVaultDataStore.data.map { prefs ->
        prefs[widgetSummaryKey]
    }

    suspend fun getWidgetLastScanSummary(): String? = widgetLastScanSummaryFlow.first()

    suspend fun setWidgetLastScanSummary(summary: String) {
        context.promptVaultDataStore.edit { prefs -> prefs[widgetSummaryKey] = summary }
    }

    /**
     * [SAF, syarat (c) Insiden #7] URI folder TUJUAN kustom (tree URI dari
     * ACTION_OPEN_DOCUMENT_TREE), disimpan sebagai String biar reuse
     * DataStore yang sama seperti setting lain -- tidak butuh tabel/skema
     * baru. [Klarifikasi peran, 2026-08-13, SAF_FINAL_VERDICT_FIX.txt] URI
     * ini HANYA menentukan KE MANA hasil sortir ditulis -- SUMBER scan tetap
     * SELALU Downloads, tidak pernah folder ini (lihat [FileSorter.scanAndSort]).
     * `null` = belum pernah diset ATAU sudah dikosongkan user
     * ([clearSafTreeUri]) -> [FileSorter] pakai Downloads/PromptVault biasa
     * sebagai tujuan.
     */
    val safTreeUriFlow: Flow<String?> = context.promptVaultDataStore.data.map { prefs -> prefs[safTreeUriKey] }

    suspend fun getSafTreeUri(): String? = safTreeUriFlow.first()

    suspend fun setSafTreeUri(uri: String) {
        context.promptVaultDataStore.edit { prefs ->
            if (prefs[safTreeUriKey] != uri) prefs.remove(safFolderCacheKey) // root beda -> cache lama tidak valid
            prefs[safTreeUriKey] = uri
        }
    }

    suspend fun clearSafTreeUri() {
        context.promptVaultDataStore.edit { prefs ->
            prefs.remove(safTreeUriKey)
            prefs.remove(safFolderCacheKey) // cache folder di bawah root lama jadi tidak relevan
        }
    }

    /**
     * [Fix duplikat folder "PromptVault"/"PromptVault (N)" berulang, 2026-08-16]
     * ROOT CAUSE BARU (beda dari race-fix 2026-08-13 yang sudah menyerialkan
     * pembuatan folder DALAM satu scan): `DocumentFile.findFile(name)` di
     * [FileSorter.findOrCreateChildDirSaf] melakukan `listFiles()` (query
     * cursor children) ULANG setiap scan dipanggil -- pada sebagian provider
     * (cache FUSE/indexing OEM tertentu), listing ini bisa STALE sesaat
     * setelah `createDirectory()` sukses di scan sebelumnya. Scan berikutnya
     * (mis. AutoSortWorker periodik, TETAP serial berkat `scanMutex` --
     * ini BUKAN race antar-coroutine) query listing, tidak melihat folder
     * yang SUDAH ADA secara fisik, lalu memanggil `createDirectory()` lagi --
     * provider mendeteksi tabrakan nama di level FILESYSTEM (bukan di level
     * listing yang stale tadi) -> auto-suffix "(1)", "(2)", dst. Pola ini
     * konsisten dgn laporan user: beberapa folder "PromptVault"/"(N)" utuh
     * (bukan 1 file terpecah spt bug lama), tiap folder isinya SET LENGKAP
     * subfolder rule -- tiap kemunculan adalah 1 scan yang gagal menemukan
     * root lama, bukan 1 file yang salah folder.
     *
     * Fix: cache `Uri` folder hasil resolve (root "PromptVault" + tiap
     * subfolder rule) di sini, key = path relatif thd `safTreeUri` saat ini.
     * Scan berikutnya resolve LANGSUNG lewat `DocumentFile.fromSingleUri()`
     * (query 1 dokumen spesifik by Uri) -- BUKAN query listing by-nama lagi
     * -- baru fallback ke `findFile()`/`createDirectory()` kalau cache
     * kosong/URI ternyata sudah tidak valid. Cache otomatis dibuang saat
     * `safTreeUri` berubah/dihapus ([setSafTreeUri]/[clearSafTreeUri]) --
     * mencegah cache "nyasar" nunjuk folder di root lama.
     */
    private val safFolderCacheKey = stringPreferencesKey("saf_folder_uri_cache")

    suspend fun getCachedFolderUri(relativePath: String): String? {
        val raw = context.promptVaultDataStore.data.map { prefs -> prefs[safFolderCacheKey] }.first() ?: return null
        return raw.lineSequence()
            .map { line -> line.split("::", limit = 2) }
            .firstOrNull { it.size == 2 && it[0] == relativePath }
            ?.get(1)
    }

    suspend fun setCachedFolderUri(relativePath: String, uri: String) {
        context.promptVaultDataStore.edit { prefs ->
            val existing = prefs[safFolderCacheKey].orEmpty()
            val filtered = existing.lineSequence().filterNot { it.startsWith("$relativePath::") }
            prefs[safFolderCacheKey] = (filtered + "$relativePath::$uri").joinToString("\n")
        }
    }

    /** Lihat dokumentasi lengkap di [DEFAULT_SCAN_CONCURRENCY]/[ALLOWED_SCAN_CONCURRENCY]. */
    val scanConcurrencyFlow: Flow<Int> = context.promptVaultDataStore.data.map { prefs ->
        prefs[scanConcurrencyKey]?.takeIf { it in ALLOWED_SCAN_CONCURRENCY } ?: DEFAULT_SCAN_CONCURRENCY
    }

    suspend fun getScanConcurrency(): Int = scanConcurrencyFlow.first()

    /** Nilai di luar [ALLOWED_SCAN_CONCURRENCY] diam-diam jatuh ke default -- pola sama seperti [setIntervalMinutes]. */
    suspend fun setScanConcurrency(value: Int) {
        val safe = if (value in ALLOWED_SCAN_CONCURRENCY) value else DEFAULT_SCAN_CONCURRENCY
        context.promptVaultDataStore.edit { prefs -> prefs[scanConcurrencyKey] = safe }
    }

    /**
     * [Fitur baru 2026-08-17, integrasi Shizuku] Lihat dokumentasi lengkap
     * di [shizukuDestPathKey]/[useShizukuKey] di atas.
     *
     * **PERINGATAN WAJIB DIBACA USER (permintaan eksplisit 2026-08-17)**:
     * path di sini HARUS berupa folder yang SUDAH ADA secara fisik di
     * storage device -- app INI TIDAK PERNAH membuat folder root secara
     * otomatis lewat Shizuku (persis pelajaran yang sama dengan folder
     * tujuan kustom SAF sejak v7.2.0, lihat [FileSorter.resolveSafRuleDestinations]).
     * User WAJIB membuat folder itu sendiri lewat file manager SEBELUM
     * mengisi path ini -- kalau belum ada, [FileSorter] akan MENOLAK scan
     * dengan pesan error eksplisit, BUKAN membuatkannya diam-diam.
     */
    val shizukuDestPathFlow: Flow<String?> = context.promptVaultDataStore.data.map { prefs -> prefs[shizukuDestPathKey] }

    suspend fun getShizukuDestPath(): String? = shizukuDestPathFlow.first()

    suspend fun setShizukuDestPath(path: String) {
        context.promptVaultDataStore.edit { prefs -> prefs[shizukuDestPathKey] = path.trim() }
    }

    suspend fun clearShizukuDestPath() {
        context.promptVaultDataStore.edit { prefs -> prefs.remove(shizukuDestPathKey) }
    }

    /**
     * [Batch 1.0.75] Baca seluruh pengaturan yang dicadangkan ([SettingsSnapshot]). [includeShizuku] = false
     * mengosongkan field Shizuku (dipakai cadangan vault SAF: mode SAF dan Shizuku saling eksklusif).
     */
    suspend fun snapshot(includeShizuku: Boolean = true): SettingsSnapshot {
        // [Batch 1.0.76] Dua enum dibaca ke variabel lokal dulu, baru `.name`. Bentuk lama (`getX().name` langsung di dalam
        // argumen konstruktor) memicu SpotBugs NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE x2 (run 79: baris 340 dan 342). Perilaku
        // sama: kedua getter bertipe non-null (`getOrDefault`), tidak ada nilai null yang bisa lolos.
        val conflict = getConflictStrategy()
        val theme = getThemeStyle()
        return SettingsSnapshot(
            intervalMinutes = getIntervalMinutes(),
            conflictStrategy = conflict.name,
            scanConcurrency = getScanConcurrency(),
            themeStyle = theme.name,
            autoSortEnabled = getAutoSortEnabled(),
            useShizuku = if (includeShizuku) getUseShizuku() else null,
            shizukuDestPath = if (includeShizuku) getShizukuDestPath()?.takeIf { it.isNotBlank() } else null
        )
    }

    /**
     * [Batch 1.0.75] Terapkan [snapshot] lewat setter bervalidasi yang SUDAH ADA. Field `null` atau bernilai tidak
     * valid (opsi tema/strategi yang sudah dihapus, angka di luar daftar izin) dilewati, tidak melempar.
     * Path Shizuku ditulis SEBELUM toggle supaya toggle ON tidak pernah sempat membaca path kosong. Mengembalikan
     * label pengaturan yang benar-benar diterapkan; pemanggil WAJIB menyelaraskan scheduler
     * (`WorkScheduler.syncFromSavedSettings`) bila daftar tidak kosong.
     */
    suspend fun applySnapshot(snapshot: SettingsSnapshot): List<String> {
        val applied = mutableListOf<String>()
        snapshot.intervalMinutes?.takeIf { it in ALLOWED_INTERVALS }?.let {
            setIntervalMinutes(it)
            applied += "interval scan"
        }
        snapshot.conflictStrategy?.let { name -> runCatching { ConflictStrategy.valueOf(name) }.getOrNull() }?.let {
            setConflictStrategy(it)
            applied += "strategi konflik"
        }
        snapshot.scanConcurrency?.takeIf { it in ALLOWED_SCAN_CONCURRENCY }?.let {
            setScanConcurrency(it)
            applied += "konkurensi scan"
        }
        snapshot.themeStyle?.let { name -> runCatching { ThemeStyleOption.valueOf(name) }.getOrNull() }?.let {
            setThemeStyle(it)
            applied += "tema"
        }
        snapshot.autoSortEnabled?.let {
            setAutoSortEnabled(it)
            applied += "Auto-Sort"
        }
        snapshot.shizukuDestPath?.takeIf { it.isNotBlank() }?.let {
            setShizukuDestPath(it)
            applied += "path Shizuku"
        }
        snapshot.useShizuku?.let {
            setUseShizuku(it)
            applied += "mode Shizuku"
        }
        return applied
    }

    /** `true` = tujuan kustom lewat Shizuku aktif (mengesampingkan cabang SAF lama sepenuhnya). Default `false`, nol regresi untuk user yang tidak pernah menyentuh fitur ini. */
    val useShizukuFlow: Flow<Boolean> = context.promptVaultDataStore.data.map { prefs -> prefs[useShizukuKey] ?: false }

    suspend fun getUseShizuku(): Boolean = useShizukuFlow.first()

    suspend fun setUseShizuku(value: Boolean) {
        context.promptVaultDataStore.edit { prefs -> prefs[useShizukuKey] = value }
    }

    /**
     * [Fitur baru 2026-08-20, titik ekstensi siap pakai sejak v8.5.0 --
     * lihat PROJECT_STATE.md] PAT (Personal Access Token) GitHub OPSIONAL,
     * murni menaikkan rate-limit REST API 60/jam -> 5000/jam saat user cek
     * pembaruan manual sering (repo publik, TIDAK wajib diisi utk fungsi
     * dasar cek/unduh update tetap jalan). `UpdateRepository.checkLatestRelease()`/
     * `downloadApk()` SUDAH menerima parameter `githubToken: String? = null`
     * sejak v8.5.0 -- batch ini HANYA menyambungkan penyimpanan + UI, TIDAK
     * mengubah `UpdateRepository.kt` sama sekali (0 baris).
     */
    val githubTokenFlow: Flow<String?> = context.promptVaultDataStore.data.map { prefs -> prefs[githubTokenKey] }

    suspend fun getGithubToken(): String? = githubTokenFlow.first()

    suspend fun setGithubToken(token: String) {
        context.promptVaultDataStore.edit { prefs -> prefs[githubTokenKey] = token.trim() }
    }

    suspend fun clearGithubToken() {
        context.promptVaultDataStore.edit { prefs -> prefs.remove(githubTokenKey) }
    }
}
