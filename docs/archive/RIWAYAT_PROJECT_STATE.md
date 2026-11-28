# Riwayat PROJECT_STATE (digest ringkas, diarsipkan di Batch 1.0.7)

> Arsip, BUKAN state aktif. Isi lama `PROJECT_STATE.md` (154 KB, 2152 baris, per Batch 1.0.6) diringkas ke sini; teks lengkapnya ada di
> riwayat Git (commit Batch 1.0.6 dan sebelumnya) dan `CHANGELOG.md`. Urutan descending (terbaru di atas). Aturan yang masih berlaku
> sudah dipindah ke `PROJECT_STATE.md`; baca file ini hanya bila butuh akar masalah suatu insiden lama.
> Era sebelum 2026-08-27 (versi manual `v8.x`): lihat `PROJECT_STATE_ARCHIVE.md` di folder ini.

## 2026-11-28 -- Batch CI/triase 1.0.0 s/d 1.0.6 (detail per batch: `CHANGELOG.md`)
- 1.0.6: triase 89 temuan SpotBugs; bug nyata `FileOpsUserService.moveFile` (`src.delete()` diabaikan, selalu `true` -> RENAME menggandakan file tiap scan); `ensureActive()` di 2 catch suspend. Run 7: SpotBugs 0.
- 1.0.5: triase 476 temuan SpotBugs (387 disaring dengan bukti per blok di `exclude.xml`); laporan CI memuat maks 80 lokasi/aturan.
- 1.0.4: peringatan kompilator terakhir (`SettingsScreen.kt`, ikon AutoMirrored); format laporan SpotBugs diperbaiki.
- 1.0.3: 8 dari 9 ikon deprecated -> `Icons.AutoMirrored`.
- 1.0.2: `lintDebug` 1 error `NewApi` (`CrashLogger`, `PackageInfoCompat`); `ScanWidgetProvider` tanpa `runBlocking` (`goAsync()` + IO); `!!` dihapus di `FileSorter`/`ShizukuManager`.
- 1.0.0: adaptasi workflow Boomly -> Sortify (detekt, ArchUnit, SpotBugs, laporan `laporan-untuk-claude.txt`, satu artifact `SRT_*`); baseline label Batch 1.0.0; `minSdk` tetap 26.

## 2026-09-12 -- Tema Material3 (gemstone/editorial/diagonal-notch)
- Rombak aksen + typography + shape Material3; motif "facet glint" (`Material3Tokens`), diperluas ke `TactileSurface`, dilewati saat recessed; `GlintAlpha` 0.35 -> 0.6 setelah konfirmasi device nyata.
- Koreksi asumsi dari screenshot dan 1 shape literal di `SegmentedControl` ditutup.

## 2026-08-29 -- Status, rebrand, tema, docs
- Proyek dilabeli DISCONTINUED atas keputusan user (Fase 1 dan 2 ROADMAP selesai; Fase 3 tetap "welcome" bila disebut by name).
- Rebrand tampilan PromptVault -> Sortify (repo/folder/package/applicationId tetap PromptVault).
- Neumorphism "Blade Runner 2049" (Teal & Amber): skema warna, shape cut-corner, typography, aksen ke-4 Neon Magenta (4/4 sumbu). Glassmorphism: typography, shape frosted-glass corner, colorScheme Ice/Frost/Prism, aksen ke-4 (4/4 sumbu).
- Root cause catatan Release GitHub basi: `CHANGELOG.md` tidak ikut ter-update; kini catatan Release = section teratas CHANGELOG.
- Riwayat batch usang diarsipkan; README dan CHANGELOG disinkronkan.

## 2026-08-27 s/d 08-28 -- Governance versioning, Cupertino, refactor
- GOVERNANCE (LOCKED): versi 100% otomatis dari `GITHUB_RUN_NUMBER`, bump manual dihapus permanen. CI sempat merah total pasca-governance; fix "Read app version" ternyata tidak pernah sampai repo asli (insiden+fix 08-28); catatan Release sempat nyangkut di entri lama.
- In-app updater sempat menganggap app usang = sudah versi terbaru (diperbaiki).
- Cupertino 3/3 sumbu (typography scale, dialog/crash-log ikut tema, warna sistem iOS); Stacked Cards (kiri-atas, 3 lapis) di semua `VaultCard`; aksi ke-3 "Simpan Perubahan" di sheet "Buang Perubahan?".
- Refactor tanpa ubah perilaku: ekstrak `SectionHeader` (8 pasang duplikat) dan `ToggleRow` (3 Row switch).

## Insiden lama (era v2.x, 2026-08-01 s/d 08-15) -- pelajaran yang masih dipakai
- **#8 (08-15) `NeumorphicSurface` memasang `modifier` di lapisan salah**: `weight()` dan sejenisnya (ParentDataModifier) hanya bekerja di anak langsung Row/Column; layar Riwayat Aktivitas rusak (pil melebar, tab hilang). Aturan: wrapper composable yang menerima `modifier` WAJIB memasangnya di elemen root yang dikembalikan.
- **v2.17.0 (08-12) SAF ditulis ulang** lewat syarat (c) Insiden #7 setelah konfirmasi user; klaim "0 sisa kode SAF" diverifikasi ulang dengan `grep`, bukan percaya log.
- **v2.16.1 (08-09)**: `shadowElevation` bukan parameter `ModalBottomSheet` (gagal build).
- **#7 (08-08) SAF dihapus total** setelah 6 versi berturut-turut bermasalah (v2.7.0-v2.12.0): gagal build 1x, 2 bug runtime (boolean `DocumentFile` `exists/canRead/isFile` jadi gerbang trust yang false-negatif), izin persisted bocor, mime type tidak reliabel. Akar masalah: kode SAF ditulis "blind" (sandbox tanpa Gradle/device) dan pelajaran satu bug tidak otomatis menular ke kode SAF lain. Syarat menerapkan ulang (salah satu): (a) ada akses Gradle/device asli, (b) user menerima risiko + scope spesifik, (c) reuse 100% jalur legacy tanpa implementasi SAF kedua yang independen.
- **v2.9.0 s/d v2.11.1 (08-07)**: Crash Logger bawaan + viewer di Diagnostik ditambahkan; 2 bug SAF nyata ditemukan dan diperbaiki; hasil UNDO palsu + pesan hardcode diperbaiki.
- **v2.8.0 (08-06) gagal build**: `async{}`/`awaitAll()` di `private suspend fun` polos tanpa receiver `CoroutineScope` (`scanAndSortSafLocked`); fix `coroutineScope{}`. Aturan: tiap `suspend fun` yang memakai `async`/`launch` harus punya receiver scope.
- **v2.6.0 (08-05) gagal build**: `--` di dalam komentar XML `AndroidManifest.xml`. Aturan: jangan pakai `--` dalam `<!-- -->`; preflight punya validasi XML well-formed.
- **Bug packaging (08-04)**: `zip -x '*.git*'` ikut membuang `.github/` dan `.gitignore`. Aturan: `unzip -l` hasil ZIP dan cek `.github/workflows` + `.gitignore` sebelum menyerahkan.
- **v2.4.0 (08-03)**: scan "kewalahan" di ratusan file (freeze/ANR); scan jadi paralel dengan batas konkurensi (kini dikonfigurasi dari Settings, default 6).
- **v2.3.7 (08-02) gagal build**: `animateItemPlacement` salah pakai + alias ikon salah; sesi penulis tidak punya akses compiler.
- **Regresi Home terpotong/ketumpuk (08-01)** setelah redesign v2.3.0: sempat dikira artefak screenshot; pelajaran: bila user bilang sesuatu nyata dan konsisten, jangan minta ulang bukti.
- Batch 1 dan 2 backend (sekitar 2026-06 s/d 08, sebelum file state dibuat): lihat `PROJECT_STATE_ARCHIVE.md` dan `CHANGELOG.md`.
