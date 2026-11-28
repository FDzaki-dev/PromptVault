# PROJECT_STATE.md -- Sortify (repo/folder/package tetap PromptVault, lihat README.md)
> Snapshot operasional TERKINI (live state only), dibaca di awal tiap sesi. Bukan changelog/arsip/transcript: riwayat per batch ada di
> `CHANGELOG.md`; riwayat insiden dan keputusan lama di `docs/archive/`. Saat fakta berubah, GANTI barisnya; jangan menumpuk log per task.
> Urutan prioritas sumber: ZIP/source terbaru > file ini > README > CHANGELOG.

## [RESUME POINT]
Batch 1.0.13 (toolchain tahap 2b, cluster 1: lifecycle 2.8.4 -> 2.8.7) -> KODE SELESAI, CI NOT VERIFIED -> user DAILY UPDATE, kirim laporan; lalu cluster 2b berikutnya

## Aturan pinned (LOCKED atas perintah eksplisit user; sesi mana pun dilarang mencabut tanpa instruksi baru)
1. **Dilarang bump versi manual.** `versionCode`/`versionName` di `app/build.gradle.kts` 100% otomatis dari `GITHUB_RUN_NUMBER` (`versionName` = `1.0.<run>`, fallback `1.0.0-dev` hanya di luar CI). Label Batch (1.0.x) hanya label deliverable/commit/ZIP, tidak terkait versi aplikasi. (LOCKED 2026-08-27)
2. **Setiap balasan** menampilkan versionName/batch file + ringkasan singkat, SEBELUM skrip Termux. (LOCKED 2026-08-27; selaras urutan output konstitusi: ringkasan -> ZIP -> skrip)
3. **Dilarang melampirkan ZIP/file yang hanya berisi perubahan docs.** Bila sesi tidak menghasilkan perubahan kode, tawarkan beberapa pilihan tahap lanjutan.
4. **Status proyek DISCONTINUED (2026-08-29)** atas keputusan user: jangan memulai kerjaan baru tanpa permintaan eksplisit. Fase 3 `ROADMAP.md` tetap "welcome" bila disebut by name; permintaan eksplisit user (batch CI, triase, lint) sah dikerjakan.

## Verifikasi terakhir
- **CI run 15 (commit a0efeb6, Batch 1.0.12, compileSdk 35, AGP 8.7.3) = VERIFIED**: ArchUnit LULUS (8 aturan), SpotBugs 0, detekt 0, detekt typed 0, tes unit 73 LULUS, peringatan kompilator 0, `lintDebug` 0 error / 16 isu (16 warning); semua exit Gradle 0. `build.yml` (debug + release bertanda tangan) pada commit itu tidak tercakup laporan: NOT VERIFIED dari sini. Run laporan 12-13 sempat gagal (plugin KSP tak ter-resolve, cache Actions ~40 MB; penanganan di bagian CI). Perilaku jalur SAF (documentfile 1.1.0) dan themed icon (API 33+) di device belum diverifikasi.
- **Batch 1.0.13**: belum dijalankan di CI (NOT VERIFIED). Dicek di sandbox: daftar rilis lifecycle (2.8.7 = rilis 2.8.x terakhir, 30 Okt 2024), pemakaian API lifecycle di kode (`AndroidViewModel`, `viewModelScope`, `collectAsStateWithLifecycle`, `Lifecycle`, `LifecycleEventObserver`; tak berubah di patch 2.8.x), `scripts/preflight_check.sh`, diff dibaca manual. TIDAK terverifikasi: daftar dependensi transitif 2.8.7 (versi Compose yang diminta `lifecycle-viewmodel-compose`) dan versi Kotlin pembuat artefak 2.8.7 (kompatibilitas dengan Kotlin 1.9.24 hanya disimpulkan dari tanggal rilis, sebelum Kotlin 2.1.0 GA). Gradle/Android SDK tidak ada di sandbox. Menyentuh 1 file non-dokumen (`app/build.gradle.kts`).
- Penanda laporan CI harus cocok sebelum dipakai: `APP_NAME=Sortify`, `APPLICATION_ID=com.elprompter.promptvault`, `GRADLE_ROOT_PROJECT=Sortify`, `PROJECT=PromptVault`. `RUN_NUMBER` = counter workflow laporan, BUKAN versionCode.

## Konfigurasi proyek (diverifikasi dari sumber 2026-11-28)
- Identitas: nama tampilan Sortify; repo `PromptVault`; `applicationId`/namespace `com.elprompter.promptvault`. Placeholder Termux: `[BRANDING_NAME]`=Sortify, `[TERMUX_ROOT]`=PromptVault. ZIP: `Sortify_v<Batch>.zip`.
- Build: compileSdk 35 (naik dari 34 di Batch 1.0.12, terverifikasi CI run 15), targetSdk 34, **minSdk 26 (tidak dinaikkan; prioritas pengembangan API 31+)**, lifecycle 2.8.7 (Batch 1.0.13, menunggu CI), Kotlin 1.9.24, AGP 8.7.3 (terverifikasi CI run 15), Gradle 8.9 (pin di workflow), Compose compiler 1.5.14, Java 17, KSP 1.9.24-1.0.20. R8/shrinkResources release dimatikan (rollback 2026-08-27 karena regresi besar); aktifkan lagi hanya dengan crash log asli.
- Release: tag `v1.0.<run>`, APK `PromptVault-v1.0.<n>.apk` (kontrak `UpdateRepository`, jangan diubah), judul `PromptVault v...`, pemicu hanya `main`, runner `ubuntu-24.04`, catatan Release = section teratas `CHANGELOG.md` (maks 40 baris; tiap batch WAJIB menambah section baru di paling atas).
- CI: `build.yml` (rilis) dan `android-artifact.yml` (non-blocking: detekt 1.23.6, `lintDebug`, ArchUnit 1.3.0, SpotBugs 4.8.6, tes unit; HANYA satu artifact `SRT_laporan-untuk-claude_run<N>`, retensi 7 hari). Laporan membaca baris pertama non-kosong setelah `## [RESUME POINT]` (dipotong 200 karakter): pertahankan format satu baris ini. Secret keystore: nama baru (`KEYSTORE_*`, `KEYALIAS`|`KEY_ALIAS`) dan lama (`ANDROID_KEYSTORE_*`) sama-sama dikenali. Cache Actions (`setup-java cache: gradle`, kunci = hash berkas gradle): bila laporan gagal resolve plugin padahal `build.yml` hijau dan cache Gradle yang tersimpan sangat kecil (~40 MB, normal ~700 MB), hapus cache itu (`gh api --method DELETE "repos/{owner}/{repo}/actions/caches/<id>"`, id dari `.../actions/caches`) lalu jalankan ulang `android-artifact.yml` lewat workflow_dispatch.
- Lint: `app/lint.xml` mengabaikan `PluralsCandidate` hanya untuk `src/main/res/values/strings.xml` (default Bahasa Indonesia, tanpa bentuk jamak) (terbukti cocok di CI run 8).

## Keputusan aktif dan constraint kode (masih berlaku)
- **Penyimpanan**: Rules dan Settings = DataStore Preferences; ActivityLog dan MoveHistory = Room (`AppDatabase` v1, `exportSchema=false`).
- **FileSorter**: tiga jalur pemindahan (java.io.File/Downloads = default, SAF `DocumentFile` untuk folder kustom opsional, Shizuku `FileOpsUserService`). Perubahan BESAR di jalur SAF: baca dulu Insiden #7 di `docs/archive/RIWAYAT_PROJECT_STATE.md`. Scan paralel, konkurensi dari Settings (default `SettingsRepository.DEFAULT_SCAN_CONCURRENCY` = 6); Dual Stability Guard (file baru/masih ditulis dilewati) jangan dihapus.
- **Tema**: 4 gaya (`ThemeStyleOption`: GLASSMORPHISM, NEUMORPHISM, MATERIAL3, CUPERTINO), semua sumbu identitas selesai; Material3 = baseline. App dark-only (semua `ColorScheme` = `darkColorScheme`); light mode tidak direncanakan.
- **UI**: `VaultCard` wrap-content, DILARANG `Modifier.fillMaxSize()` di Box pembungkus. Composable wrapper yang menerima `modifier` WAJIB memasangnya di elemen root (Insiden #8). `MainActivity` `launchMode="singleTask"` jangan dihapus. Portrait dikunci.
- **Kode/XML**: dilarang `--` di dalam komentar `<!-- -->` (merusak build). Tiap `suspend fun` yang memakai `async`/`launch` harus punya receiver `CoroutineScope`. Catch best-effort di fungsi suspend memanggil `currentCoroutineContext().ensureActive()` (bukan catch-rethrow, agar detekt bersih).
- **SpotBugs `config/spotbugs/exclude.xml`**: filter pola-luas (NM, BC_*, NP_PARAMETER, NP_NONNULL, blok G-H) hanya valid selama sumber 100% Kotlin tanpa `!!` dan tanpa berkas `.java`. Blok G-H menyembunyikan pola yang sama di kelas terkait: tinjau manual bila menambah `delete()`/`mkdirs()`/catch kosong/panggilan API platform di sana.
- **Packaging**: jalankan `scripts/preflight_check.sh` sebelum ZIP; `unzip -l` hasil ZIP dan pastikan `.github/workflows` dan `.gitignore` ada (JANGAN `zip -x '*.git*'`).

## Tangga toolchain (rencana aktif, dipilih user 2026-11-28: bertahap, beberapa batch CI, risiko tinggi)
Aturan: satu variabel risiko per batch; lanjut ke tahap berikut HANYA setelah laporan CI tahap sebelumnya hijau (semua exit 0, 0 error lint); bila merah, rollback tahap itu saja.
1. SELESAI: AGP 8.5.2 -> 8.7.3, Gradle 8.9 tetap (Batch 1.0.11, terverifikasi CI run 14).
2. compileSdk 34 -> 35 + `android-35` di skrip SpotBugs, targetSdk tetap 34: SELESAI (Batch 1.0.12, terverifikasi CI run 15). Lanjut (2b): library AndroidX satu cluster per batch, hanya versi yang terbukti kompatibel dengan Kotlin 1.9.24. Cluster 1 = lifecycle 2.8.4 -> 2.8.7 (Batch 1.0.13, menunggu CI). Sisa cluster (urutan belum dipilih): core-ktx, activity-compose, splashscreen, navigation-compose, datastore, work, room, Compose BOM. Versi yang dibangun dengan Kotlin 2.1 (mis. lifecycle 2.9+, Compose 1.8+) ditunda ke tahap 3.
3. Kotlin 1.9.24 -> 2.0.x bersama plugin Compose compiler, KSP, dan cek detekt 1.23.6: batch terpisah, paling berisiko.
4. targetSdk: batch terpisah setelah compileSdk stabil (uji perilaku di device).

## Risiko terbuka
1. **Batch 1.0.13 (lifecycle 2.8.7) belum diuji CI.** (a) `lifecycle-viewmodel-compose`/`lifecycle-runtime-compose` 2.8.7 bisa menarik versi Compose transitif lebih tinggi dari BOM 2024.06.00 (Gradle memilih versi tertinggi); daftar dependensi 2.8.7 tidak terverifikasi (untuk 2.8.0 terverifikasi Compose 1.6.0). (b) Kompatibilitas metadata Kotlin 1.9.24 hanya disimpulkan dari tanggal rilis; bila build gagal dengan "compiled with an incompatible version of Kotlin" atau resolusi Compose bergeser, rollback ketiga baris lifecycle ke 2.8.4. (c) `documentfile` 1.1.0 lolos CI tetapi jalur SAF belum dicoba di device; bila bermasalah, kembalikan ke 1.0.1. (d) `androidTestImplementation` dihapus: bila `src/androidTest` dibuat, tambahkan lagi `androidx.test.ext:junit` dan `espresso-core` (`testInstrumentationRunner` masih terpasang). (e) Layer monochrome ikon adaptif (Batch 1.0.9) terverifikasi CI, bukan di device. `mipmap-anydpi` (tanpa `-v26`) aman selama minSdk 26; bila minSdk pernah diturunkan di bawah 26, kembalikan ke `-v26`.
2. `tools:targetApi="33"` di `<application>` (Batch 1.0.7) berlaku untuk seluruh subtree manifest dan menyembunyikan `UnusedAttribute` lain di sana.
3. Perilaku Shizuku `moveFile` baru (rollback salinan bila `src` tak terhapus, Batch 1.0.6) belum dicoba di device.
4. Widget memperbarui asinkron (`goAsync`, Batch 1.0.2), belum dicek di device.
5. `FILE_MANIFEST.txt` usang (tidak diregenerasi sejak sebelum Batch 1.0.0; masih menyebut `mipmap-anydpi-v26`). Verifikasi di device asli = gap permanen (sandbox tanpa SDK).

## Sisa lint (sengaja belum disentuh, keputusan produk bukan bug)
- `GradleDependency` (13, jumlah tidak turun walau lifecycle naik ke 2.8.7 karena versi target lint lebih tinggi: Compose BOM 2024.06.00, AndroidX core/lifecycle/activity/splashscreen/navigation/datastore/work/room; versi target lint jauh di atas toolchain sekarang; naik versi harus kompatibel dengan compileSdk/Kotlin/AGP yang berlaku dan tidak bisa dicek di sandbox: dikerjakan lewat Tangga toolchain), `OldTargetApi` (targetSdk 34), `LockedOrientationActivity` + `DiscouragedApi` (portrait dikunci).

## Peta kode (`app/src/main/java/com/elprompter/promptvault/`)
- `data/` (DataStore: Rule, `SettingsRepository`, repositori log/history), `data/db/` (Room: AppDatabase, Entity, Dao), `shizuku/` (`ShizukuManager`, `FileOpsUserService`), `update/` (in-app updater), `widget/` (`ScanWidgetProvider`), `worker/` (WorkManager: `AutoSortWorker`, `ManualScanWorker`, `ScanExecution`, `AutoSortNotification`, `WorkScheduler`, `BootCompletedReceiver`).
- `util/FileSorter.kt` = logika inti scan dan pindah file (HATI-HATI: file besar); `ui/screens/` (Home, RuleList, AddEditRule, ActivityLog, Statistics, Settings, Diagnostics, SkippedFiles, Panduan, Onboarding), `ui/components/` (dipakai lintas layar: bug di sini menyebar), `ui/theme/`.
- Tes: `app/src/test/` (73 tes unit + 8 aturan ArchUnit); tanpa Robolectric (OOM di runner, dicabut permanen).

## Arsip dan dokumen
- `CHANGELOG.md` (descending), `ROADMAP.md`, `MAINTENANCE.md`, `TROUBLESHOOTING.md`.
- `docs/archive/RIWAYAT_PROJECT_STATE.md` (digest insiden dan keputusan lama), `docs/archive/PROJECT_STATE_ARCHIVE.md` (era pra-governance, tidak wajib dibaca).
