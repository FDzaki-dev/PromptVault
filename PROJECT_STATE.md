# PROJECT_STATE.md -- Sortify (repo/folder/package tetap PromptVault, lihat README.md)
> Snapshot operasional TERKINI (live state only), dibaca di awal tiap sesi. Bukan changelog/arsip/transcript: riwayat per batch ada di
> `CHANGELOG.md`; riwayat insiden dan keputusan lama di `docs/archive/`. Saat fakta berubah, GANTI barisnya; jangan menumpuk log per task.
> Urutan prioritas sumber: ZIP/source terbaru > file ini > README > CHANGELOG.

## [RESUME POINT]
Batch 1.0.10 (hapus 2 androidTestImplementation tak terpakai + documentfile 1.0.1 -> 1.1.0) -> KODE SELESAI, CI NOT VERIFIED -> user jalankan DAILY UPDATE, kirim `laporan-untuk-claude.txt` run 11; langkah berikutnya: cek lint 19 -> 16 isu (0 error), peringatan kompilator tetap 0, tak ada regresi; lalu tawarkan: sisa GradleDependency (butuh naik toolchain) atau item Fase 3 ROADMAP

## Aturan pinned (LOCKED atas perintah eksplisit user; sesi mana pun dilarang mencabut tanpa instruksi baru)
1. **Dilarang bump versi manual.** `versionCode`/`versionName` di `app/build.gradle.kts` 100% otomatis dari `GITHUB_RUN_NUMBER` (`versionName` = `1.0.<run>`, fallback `1.0.0-dev` hanya di luar CI). Label Batch (1.0.x) hanya label deliverable/commit/ZIP, tidak terkait versi aplikasi. (LOCKED 2026-08-27)
2. **Setiap balasan** menampilkan versionName/batch file + ringkasan singkat, SEBELUM skrip Termux. (LOCKED 2026-08-27; selaras urutan output konstitusi: ringkasan -> ZIP -> skrip)
3. **Dilarang melampirkan ZIP/file yang hanya berisi perubahan docs.** Bila sesi tidak menghasilkan perubahan kode, tawarkan beberapa pilihan tahap lanjutan.
4. **Status proyek DISCONTINUED (2026-08-29)** atas keputusan user: jangan memulai kerjaan baru tanpa permintaan eksplisit. Fase 3 `ROADMAP.md` tetap "welcome" bila disebut by name; permintaan eksplisit user (batch CI, triase, lint) sah dikerjakan.

## Verifikasi terakhir
- **CI run 10 (commit b4e5a74, Batch 1.0.9) = VERIFIED**: ArchUnit LULUS (8 aturan), SpotBugs 0, detekt 0, detekt typed 0, tes unit 73 LULUS, peringatan kompilator 0, `lintDebug` 0 error / 19 isu (19 warning; 20 -> 19: `MonochromeLauncherIcon` = 0). Semua exit Gradle 0. Tampilan themed icon di device (API 33+) belum diverifikasi.
- **Batch 1.0.10**: belum dijalankan di CI (NOT VERIFIED). Dicek di sandbox: `scripts/preflight_check.sh`, diff dibaca manual. Gradle/Android SDK tidak ada di sandbox: build, lint, detekt, SpotBugs, tes tidak bisa dijalankan di sini. Menyentuh 1 file non-dokumen. Perilaku jalur SAF dengan documentfile 1.1.0 belum dicoba di device.
- Penanda laporan CI harus cocok sebelum dipakai: `APP_NAME=Sortify`, `APPLICATION_ID=com.elprompter.promptvault`, `GRADLE_ROOT_PROJECT=Sortify`, `PROJECT=PromptVault`. `RUN_NUMBER` = counter workflow laporan, BUKAN versionCode.

## Konfigurasi proyek (diverifikasi dari sumber 2026-11-28)
- Identitas: nama tampilan Sortify; repo `PromptVault`; `applicationId`/namespace `com.elprompter.promptvault`. Placeholder Termux: `[BRANDING_NAME]`=Sortify, `[TERMUX_ROOT]`=PromptVault. ZIP: `Sortify_v<Batch>.zip`.
- Build: compileSdk 34, targetSdk 34, **minSdk 26 (tidak dinaikkan; prioritas pengembangan API 31+)**, Kotlin 1.9.24, AGP 8.5.2, Compose compiler 1.5.14, Java 17, KSP. R8/shrinkResources release dimatikan (rollback 2026-08-27 karena regresi besar); aktifkan lagi hanya dengan crash log asli.
- Release: tag `v1.0.<run>`, APK `PromptVault-v1.0.<n>.apk` (kontrak `UpdateRepository`, jangan diubah), judul `PromptVault v...`, pemicu hanya `main`, runner `ubuntu-24.04`, catatan Release = section teratas `CHANGELOG.md` (maks 40 baris; tiap batch WAJIB menambah section baru di paling atas).
- CI: `build.yml` (rilis) dan `android-artifact.yml` (non-blocking: detekt 1.23.6, `lintDebug`, ArchUnit 1.3.0, SpotBugs 4.8.6, tes unit; HANYA satu artifact `SRT_laporan-untuk-claude_run<N>`, retensi 7 hari). Laporan membaca baris pertama non-kosong setelah `## [RESUME POINT]` (dipotong 200 karakter): pertahankan format satu baris ini. Secret keystore: nama baru (`KEYSTORE_*`, `KEYALIAS`|`KEY_ALIAS`) dan lama (`ANDROID_KEYSTORE_*`) sama-sama dikenali.
- Lint: `app/lint.xml` mengabaikan `PluralsCandidate` hanya untuk `src/main/res/values/strings.xml` (default Bahasa Indonesia, tanpa bentuk jamak) (terbukti cocok di CI run 8).

## Keputusan aktif dan constraint kode (masih berlaku)
- **Penyimpanan**: Rules dan Settings = DataStore Preferences; ActivityLog dan MoveHistory = Room (`AppDatabase` v1, `exportSchema=false`).
- **FileSorter**: tiga jalur pemindahan (java.io.File/Downloads = default, SAF `DocumentFile` untuk folder kustom opsional, Shizuku `FileOpsUserService`). Perubahan BESAR di jalur SAF: baca dulu Insiden #7 di `docs/archive/RIWAYAT_PROJECT_STATE.md`. Scan paralel, konkurensi dari Settings (default `SettingsRepository.DEFAULT_SCAN_CONCURRENCY` = 6); Dual Stability Guard (file baru/masih ditulis dilewati) jangan dihapus.
- **Tema**: 4 gaya (`ThemeStyleOption`: GLASSMORPHISM, NEUMORPHISM, MATERIAL3, CUPERTINO), semua sumbu identitas selesai; Material3 = baseline. App dark-only (semua `ColorScheme` = `darkColorScheme`); light mode tidak direncanakan.
- **UI**: `VaultCard` wrap-content, DILARANG `Modifier.fillMaxSize()` di Box pembungkus. Composable wrapper yang menerima `modifier` WAJIB memasangnya di elemen root (Insiden #8). `MainActivity` `launchMode="singleTask"` jangan dihapus. Portrait dikunci.
- **Kode/XML**: dilarang `--` di dalam komentar `<!-- -->` (merusak build). Tiap `suspend fun` yang memakai `async`/`launch` harus punya receiver `CoroutineScope`. Catch best-effort di fungsi suspend memanggil `currentCoroutineContext().ensureActive()` (bukan catch-rethrow, agar detekt bersih).
- **SpotBugs `config/spotbugs/exclude.xml`**: filter pola-luas (NM, BC_*, NP_PARAMETER, NP_NONNULL, blok G-H) hanya valid selama sumber 100% Kotlin tanpa `!!` dan tanpa berkas `.java`. Blok G-H menyembunyikan pola yang sama di kelas terkait: tinjau manual bila menambah `delete()`/`mkdirs()`/catch kosong/panggilan API platform di sana.
- **Packaging**: jalankan `scripts/preflight_check.sh` sebelum ZIP; `unzip -l` hasil ZIP dan pastikan `.github/workflows` dan `.gitignore` ada (JANGAN `zip -x '*.git*'`).

## Risiko terbuka
1. **Batch 1.0.10 belum diuji CI.** (a) `documentfile` 1.1.0 dipakai jalur SAF (`FileSorter`, `VaultConfigBackup`; Insiden #7): perilaku diharapkan identik (catatan rilis: perbaikan `ClassVerificationFailures`, anotasi JSpecify, dokumentasi), belum dicoba di device; anotasi JSpecify pada Kotlin 1.9.24 bisa memunculkan peringatan nullness baru. Bila SAF bermasalah, kembalikan ke 1.0.1. (b) `androidTestImplementation` dihapus: bila `src/androidTest` dibuat, tambahkan lagi `androidx.test.ext:junit` dan `espresso-core` (`testInstrumentationRunner` masih terpasang). (c) Layer monochrome ikon adaptif (Batch 1.0.9) terverifikasi CI, bukan di device. `mipmap-anydpi` (tanpa `-v26`) aman selama minSdk 26; bila minSdk pernah diturunkan di bawah 26, kembalikan ke `-v26`.
2. `tools:targetApi="33"` di `<application>` (Batch 1.0.7) berlaku untuk seluruh subtree manifest dan menyembunyikan `UnusedAttribute` lain di sana.
3. Perilaku Shizuku `moveFile` baru (rollback salinan bila `src` tak terhapus, Batch 1.0.6) belum dicoba di device.
4. Widget memperbarui asinkron (`goAsync`, Batch 1.0.2), belum dicek di device.
5. `FILE_MANIFEST.txt` usang (tidak diregenerasi sejak sebelum Batch 1.0.0; masih menyebut `mipmap-anydpi-v26`). Verifikasi di device asli = gap permanen (sandbox tanpa SDK).

## Sisa lint (sengaja belum disentuh, keputusan produk bukan bug)
- `GradleDependency` (13: Compose BOM 2024.06.00, AndroidX core/lifecycle/activity/splashscreen/navigation/datastore/work/room; versi target lint jauh di atas toolchain sekarang, naik versi harus kompatibel dengan compileSdk 34/Kotlin 1.9.24/AGP 8.5.2 dan tidak bisa dicek di sandbox), `OldTargetApi` (targetSdk 34), `LockedOrientationActivity` + `DiscouragedApi` (portrait dikunci).

## Peta kode (`app/src/main/java/com/elprompter/promptvault/`)
- `data/` (DataStore: Rule, `SettingsRepository`, repositori log/history), `data/db/` (Room: AppDatabase, Entity, Dao), `shizuku/` (`ShizukuManager`, `FileOpsUserService`), `update/` (in-app updater), `widget/` (`ScanWidgetProvider`), `worker/` (WorkManager: `AutoSortWorker`, `ManualScanWorker`, `ScanExecution`, `AutoSortNotification`, `WorkScheduler`, `BootCompletedReceiver`).
- `util/FileSorter.kt` = logika inti scan dan pindah file (HATI-HATI: file besar); `ui/screens/` (Home, RuleList, AddEditRule, ActivityLog, Statistics, Settings, Diagnostics, SkippedFiles, Panduan, Onboarding), `ui/components/` (dipakai lintas layar: bug di sini menyebar), `ui/theme/`.
- Tes: `app/src/test/` (73 tes unit + 8 aturan ArchUnit); tanpa Robolectric (OOM di runner, dicabut permanen).

## Arsip dan dokumen
- `CHANGELOG.md` (descending), `ROADMAP.md`, `MAINTENANCE.md`, `TROUBLESHOOTING.md`.
- `docs/archive/RIWAYAT_PROJECT_STATE.md` (digest insiden dan keputusan lama), `docs/archive/PROJECT_STATE_ARCHIVE.md` (era pra-governance, tidak wajib dibaca).
