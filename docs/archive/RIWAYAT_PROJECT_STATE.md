# Riwayat PROJECT_STATE (digest ringkas; diarsipkan di Batch 1.0.7, diperbarui di Batch 1.0.36)

> Arsip, BUKAN state aktif. Isi lama `PROJECT_STATE.md` (154 KB, 2152 baris, per Batch 1.0.6; 29,8 KB per Batch 1.0.35) diringkas ke sini; teks lengkapnya ada di
> riwayat Git (commit Batch 1.0.6 dan 1.0.35) dan `CHANGELOG.md`. Urutan descending (terbaru di atas). Aturan yang masih berlaku
> sudah dipindah ke `PROJECT_STATE.md`; baca file ini hanya bila butuh akar masalah suatu insiden lama atau asal-usul suatu pin toolchain.
> Era sebelum 2026-08-27 (versi manual `v8.x`): lihat `PROJECT_STATE_ARCHIVE.md` di folder ini.

## 2026-11-30 -- Dipindah dari PROJECT_STATE saat restrukturisasi Batch 1.0.36 (per batch: `CHANGELOG.md`; rollback per pin: komentar `Rollback:` di file gradle)
### Tangga toolchain (rencana 2026-11-28: bertahap, satu variabel risiko per batch, risiko tinggi; semua SELESAI)
| Tahap | Perubahan | Batch | Bukti CI |
|---|---|---|---|
| 1 | AGP 8.5.2 -> 8.7.3 (Gradle 8.9 tetap) | 1.0.11 | run 14 |
| 2 | compileSdk 34 -> 35 + `android-35` di skrip SpotBugs (targetSdk tetap 34) | 1.0.12 | run 15 |
| 2b-1 | lifecycle 2.8.4 -> 2.8.7 | 1.0.13 | run 16 |
| 2b-2 | activity-compose 1.9.1 -> 1.9.3 | 1.0.14 | run 17 |
| 3 | Kotlin 1.9.24 -> 2.0.21 + plugin Compose compiler, KSP 2.0.21-1.0.28, detekt 1.23.8, strong skipping dimatikan | 1.0.15 | run 18 |
| 4 | targetSdk 34 -> 35 | 1.0.16 | run 19 |
| 2b-3 | work-runtime-ktx 2.9.1 -> 2.10.0 | 1.0.17 | run 21 (PROJECT_STATE lama sempat menulis run 22 di satu tempat; CHANGELOG 1.0.18 menyebut run 21) |
| 2b-4 | core-ktx 1.13.1 -> 1.15.0 + retry resolve plugin di `build.yml` | 1.0.18 | run 22 |
| 2b-5 | datastore-preferences 1.1.1 -> 1.1.7 | 1.0.19 | run 23 |
| 2b-6 | core-splashscreen 1.0.1 -> 1.2.0 | 1.0.20 | run 24 |
| 2b-7 | navigation-compose 2.7.7 -> 2.8.9 DIGABUNG Compose BOM 2024.06.00 -> 2025.02.00 (dipilih user 2026-11-29; tak bisa dipisah: navigation 2.8.x menyeret Compose >= 1.7.0) | 1.0.21 | run 25 |
| - | perbaikan temuan run 25: strong skipping lewat `featureFlags`, `animateItem(fadeInSpec = null, fadeOutSpec = null)` | 1.0.22 | tak ada laporan terpisah; kodenya ikut terbangun di run 27 dan sesudahnya |
| 5 | AGP 8.7.3 -> 8.10.1 + Gradle 8.9 -> 8.11.1 + compileSdk 35 -> 36 (digabung atas permintaan user 2026-11-29: compileSdk 36 butuh AGP >= 8.9.1 yang butuh Gradle 8.11.1); targetSdk tetap 35 | 1.0.23 | run 27 |
| - | triase run 27: 6 Locale deprecated, 10 UseKtx, 1 ObsoleteSdkInt (`@SuppressLint`) | 1.0.24 | run 28 |
| 2b-8 | Room 2.6.1 -> 2.8.5 (codegen Java lewat `room.generateKotlin=false`) | 1.0.25 | run 29 |
| 6 | Gradle 8.11.1 -> 8.14.8 + targetSdk 35 -> 36 | 1.0.26 | run 30 |
| 7 | kotlinx-serialization-json 1.6.3 -> 1.8.1 | 1.0.27 | run 31 |
| 8 | Kotlin 2.0.21 -> 2.1.20 + plugin Compose/serialization + KSP1 2.1.20-1.0.32 (dipilih user 2026-11-29) | 1.0.28 | run 32 |

Alasan penundaan yang tercatat saat itu: core-ktx 1.16 beralih ke anotasi nullness JSpecify (strict default di Kotlin 2.1+), 1.17+ butuh Kotlin 2.0 language level; datastore 1.2.0-alpha01 menaikkan kotlin-stdlib ke 2.1.10 dan 1.2.0 dilaporkan regresi dukungan 16 KB page size; work 2.10.1+/2.11+ belum terbukti dependensi/metadata Kotlinnya. Compose 1.8+/navigation 2.9+ ditunda karena belum terbukti terbaca Kotlin 2.0.21 (kini Kotlin proyek 2.1.20). Kotlin 2.1.21 menuntut KSP seri 2.0.x = KSP2 (variabel lain, sengaja tidak dipakai). Strong skipping: default aktif sejak Kotlin 2.0.20; dimatikan agar rekomposisi sama dengan compiler 1.5.14; `enableStrongSkippingMode = false` (deprecated sejak 2.0.20) dipakai Batch 1.0.15-1.0.21 dan lolos CI run 18-25.

### Riwayat verifikasi CI (laporan `android-artifact.yml` kecuali dinyatakan lain)
- Run 35 (commit 9eb18b1, Batch 1.0.31): semua exit 0, ArchUnit 8 aturan, detekt 0/0, tes 125, lint 0 error / 9 `GradleDependency`, kompilator 0; SpotBugs 5 (diperbaiki di 1.0.32).
- Run 32 (c7b6dbf, Batch 1.0.28): ArchUnit 8, SpotBugs 0, detekt 0/0, tes 73, lint 0 error / 9, exit 0, kompilator 0.
- Run 31 (401a053, Batch 1.0.27): sama dengan run 32; terbukti Kotlin 2.0.21 membaca library yang dibangun dengan Kotlin 2.1.20 (serialization-json 1.8.1).
- Run 30 (Batch 1.0.26), 29 (Room 2.8.5), 28 (Batch 1.0.24): hijau.
- `build.yml` Batch 1.0.17 (run 255): gagal sekali karena plugin KSP 2.0.21-1.0.28 tak ter-resolve (pola cache Actions rusak, bukan kode; cache Gradle tersimpan ~40 MB, normal ~700 MB); hijau setelah cache kecil dihapus + rerun. Batch 1.0.18 hijau (dilaporkan user, lognya tidak dilihat). Batch 1.0.19-1.0.24: status `build.yml` tidak dilaporkan.
- Snapshot versi TERBARU yang dibandingkan lint (run 26): core-ktx 1.19.1, lifecycle 2.11.1, activity 1.13.0, BOM 2026.11.01, navigation 2.10.2, datastore 1.3.0, work 2.12.0, room 2.8.5. Temuan lint yang sudah tertutup: `OldTargetApi` (targetSdk 36, run 30), `AndroidGradlePluginVersion` (Gradle 8.14.8, run 30), `kotlinx-serialization-json` (run 31), 3 temuan Room (run 29).

### Digest Batch 1.0.29-1.0.35 (detail dan rollback: `CHANGELOG.md`)
- 1.0.35: sumur kartu dipertegas (`InsetWellTokens.cardProfile`) + efek tekan baris menu (`GroupedListRow`, `pressProfile`, ripple dilepas). Penyebab: sumur 1.0.34 (profil kontrol x1.5) terlalu tipis di fill gelap (selisih bayangan ~10-25 level; tepi kiri/atas lebih gelap dari latar).
- 1.0.34: opt-in `well` di `TactileSurface` supaya `VaultCard` ikut sumur (1.0.33 hanya menyentuh permukaan `recessed`).
- 1.0.33: efek sumur/cekung ala Neumorphism di semua tema, ringan GPU (`InsetWellTokens` + `Modifier.insetWell`: 5 `drawRect` bergradien lewat `drawWithCache`).
- 1.0.32: `describe(result)` + `ScanResult.fileNotes` di `RuleRecoveryScanner`, rincian pemindaian ke Log Aktivitas; 5 temuan SpotBugs run 35 diperbaiki.
- 1.0.31: pindai Documents + pulihkan rule tanpa menimpa (`RuleRecoveryScanner`, `RuleRepository.restoreMissingRules`, `RuleRecoveryUi`); batas pindai maks 3 tingkat / 100 file terbaru / file <= 1 MB / 4000 entri, lewati folder `logs`, baca lewat `RuleConfigFile.readFromUri(lenient = true)`.
- 1.0.30: salvage JSON rule rusak (`RuleJsonSalvage`, `healStoredRulesIfDamaged`); 6 file non-dokumen (batas 8: kontrak data penyimpanan rule berubah).
- 1.0.29: tahan-zip berlaku di SEMUA tujuan (`selectLatestZipHeldBack`); export rule = file `.json` via SAF + import dari file; 8 file non-dokumen (kontrak data export berubah).

### Detail risiko lama yang tidak lagi berlaku
- Isi catatan rilis datastore 1.1.2-1.1.7 dan splashscreen 1.1.0/1.2.0 tidak dibaca saat upgrade (versi sudah lolos CI).
- `kotlinx-serialization-core` transitif navigation bisa naik di atas json 1.6.3: gugur sejak json 1.8.1 (Batch 1.0.27).
- Batch 1.0.22 "belum diuji CI": gugur, kodenya terbangun di run 27 dan sesudahnya.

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
