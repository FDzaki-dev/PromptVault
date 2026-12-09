# Changelog Sortify (dulu PromptVault)

Semua versi dan alasan perubahannya, biar sesi Claude berikutnya (atau kamu)
punya konteks penuh tanpa perlu scroll chat lama.

## [UI] Gulir otomatis saat menyapu + rapatkan jarak nama-tujuan tab Undo -- Batch 1.0.137 (2026-12-10)

Permintaan user ("1&2") setelah sapuan Batch 1.0.136 terbukti di HP: sapuan hanya menjangkau baris yang tampak, dan jarak nama ke "Ke:" ~14dp pada nama satu baris.

- Sapuan: jari di 64dp tepi atas/bawah daftar menggulir otomatis (hingga 10dp per bingkai) selama sapuan berjalan; baris yang lewat ikut dipilih/dibatalkan walau jari diam. Berhenti saat jari dilepas, mode seleksi berakhir, atau jari menjauhi tepi.
- Kartu Undo: tata letak khusus (`UndoEntryBody`); tujuan + waktu tepat di bawah nama (2dp), tombol Undo tetap sasaran sentuh 48dp di dalam batas tata letak. Tinggi kartu kini mengikuti jumlah baris nama.
- 1 berkas kode. Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `ActivityLogScreen.kt` ke 1.0.136.

## [Fix] Sapuan pilih-banyak tab Undo + batalkan regresi spasi -- Batch 1.0.136 (2026-12-09)

Bukti: video HP 1.0.135 ("tab Undo tidak bisa drag to choose"). Menyeret jari di tab Undo tidak pernah memilih baris: daftar malah menggulir; setelah tekan-lama, daftar melompat naik dan sapuan lanjutan tidak dilacak. Baris hanya bisa dipilih lewat ketuk satu-satu. Nama dua baris menempel ke "Ke:" (regresi tarikan 8dp Batch 1.0.135).

- `ActivityLogScreen.kt`: gestur sapuan ditulis ulang (`awaitEachGesture`, pass Initial, tidak dikunci ke `selectionMode`, baris dihitung dari rentang y). Sapuan mulai dari tekan-lama + geser, atau dari zona kotak centang (72dp) saat mode seleksi aktif; sentuhan di sisi lain tetap menggulir.
- Tips tetap tampil saat mode seleksi dengan teks cara menyapu; `Modifier.pullUp` Batch 1.0.135 dihapus (jarak nama-tujuan kembali seperti 1.0.134).
- Belum ada: gulir otomatis di tepi layar saat menyapu. Status: CI NOT VERIFIED, HP VERIFIED (video 2026-12-09 17:09: tahan+geser, sapuan dari kotak centang turun/naik, geser sisi lain menggulir, nama 2 baris rapi). Rollback: `ActivityLogScreen.kt`, `strings.xml` ke 1.0.135.

## [UI] Diagnostik + Statistik, spam log pemindaian, rapikan Undo -- Batch 1.0.135 (2026-12-09)

Bukti: screenshot HP Diagnostik dan Statistik, permintaan "opsi 1+3+4". Tombol "Bagikan" terpotong jadi "Bag"; nama berkas panjang menyembunyikan tanggal/ukuran; catatan Statistik "hingga 200" tidak cocok dengan total 217 (pemangkasan riwayat tiap 20 penyisipan, jadi bisa sampai ~219); Log Aktivitas penuh baris "Pemindaian rule" berulang.

- Diagnostik: tombol Bagikan/Salin/Lihat utuh; berkas crash log/hasil pengumpulan = nama (2 baris) + tanggal dan ukuran di baris sendiri; nama berkas Downloads 2 baris; 5 langkah manual seragam; teks cara pakai dipadatkan; status worker menjelaskan "Auto-Sort NONAKTIF" alih-alih menyuruh buka Home.
- Statistik: catatan jadi "sekitar 200 entri", label total "dalam riwayat tersimpan"; nama folder per-rule tidak menimpa angka.
- Log: pemindaian rule otomatis dicatat hanya bila ada yang diperhatikan (kandidat, file rusak, batas tercapai); manual selalu dicatat. Pure `isNoteworthy` + 2 tes.
- Undo: pesan terlipat tanpa "…" setelah kalimat utuh (HP VERIFIED, video 1.0.135); perapatan jarak nama-tujuan menimbulkan regresi dan DIBATALKAN di 1.0.136.
- 7 berkas (3 permintaan digabung). Tes 411. Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: 7 berkas ke 1.0.134.

## [UI] Refaktor Riwayat Aktivitas: Log, Undo, Pemulihan -- Batch 1.0.134 (2026-12-09)

Bukti: video HP (layar Riwayat Aktivitas). Stempel SORTED menyempitkan teks sehingga kalimat dan nama file patah; nama file di tab Undo terpotong "..." (baris kembar tak bisa dibedakan) dan tujuan patah dua baris; tab Pemulihan berupa tembok teks sekitar 30 baris per kartu.

- Log: stempel pindah ke baris tanggal; pesan pemindahan dipecah jadi nama file dan "Ke: tujuan" (`SortedMoveMessage.kt`, tampilan saja, pesan asli/pencarian/salin tidak berubah).
- Pemulihan dan pesan panjang lain: dilipat 4 baris, tautan "Selengkapnya"/"Ciutkan" hanya muncul bila terpotong.
- Undo: nama file sampai 2 baris (bukan "..."), tujuan dan waktu selebar kartu; tinggi baris nama dikunci 48dp agar tidak melompat saat mode seleksi.
- Tes baru `SortedMoveMessageTest` (6 kasus). Status: CI NOT VERIFIED, HP VERIFIED (video 2026-12-09). Rollback: `ActivityLogScreen.kt`, `strings.xml` ke 1.0.133; hapus 2 berkas baru.

## [UI] Chip preset Tambah Rule tanpa chip yatim -- Batch 1.0.133 (2026-12-07)

Bukti: screenshot HP 1.0.132 (Kelola Rule + Tambah Rule). Tombol pemulihan satu baris dan petunjuk terbaca utuh (terbukti); sisa cacat: "Screenshot" jadi chip yatim di baris ketiga dan petunjuk "Tahan .zip terbaru" masih 5 baris.

- `AddEditRuleScreen.kt`: `FlowRow` diganti dua baris berisi tiga chip berlebar sama (`PresetChip`, label satu baris, tidak terpotong); bagian preset ~48dp lebih pendek.
- `strings.xml`: label "Arsip" dan "Dokumen" (dulu "Arsip (ZIP/RAR)", "Dokumen Office"); petunjuk "Tahan .zip terbaru" 200 -> 154 huruf (arti sama; perkiraan 5 -> 4 baris).
- Tes tidak berubah (403). Status: CI NOT VERIFIED, HP VERIFIED (video 2026-12-09). Rollback: 2 berkas ke 1.0.132.

## [UI] Refaktor kartu tahap 4: Kelola Rule -- Batch 1.0.132 (2026-12-07)

User memilih mulai dari layar yang paling sering dilihat (ditafsirkan: Kelola Rule). Bukti HP 1.0.131: Pengaturan sesuai rancangan (screenshot).

- `RuleListScreen.kt`: tombol \"Cari di Documents\" dan \"Pilih folder lain\" dijaga satu baris (padding 4dp, teks tanpa batas lebar dipusatkan).
- `strings.xml`: petunjuk layar Tambah/Edit Rule dipadatkan (preset, kecualikan, ukuran, tahan .zip, pratinjau kosong); judul saklar \"Tahan .zip terbaru\".
- Tes tidak berubah (403). Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: 2 berkas ke 1.0.131.

## [UI] Pemecahan baris seimbang untuk semua teks -- Batch 1.0.131 (2026-12-07)

Permintaan user: semua teks yang berpotensi membungkus dan tidak memenuhi standar UI harus diperbaiki.

- `Type.kt` + `Theme.kt`: `Typography.withBalancedLineBreaks()` (`LineBreak.Heading`) dipasang di keempat set tipografi, jadi tidak ada kata yatim di baris terakhir di semua layar.
- `SettingsScreen.kt`: label \"Folder aktif\" tanpa \"(primary)\" (kartu SD/OTG tetap ditampilkan).
- Tes baru `BalancedLineBreakTest` (tes 401 -> 403). Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: 3 berkas + hapus tes ke 1.0.130.

## [Fix] Label chip Pengaturan terpotong -- Batch 1.0.130 (2026-12-07)

Bukti: video HP 1.0.129 menunjukkan chip satu baris (benar), tetapi label terpotong: \"15 n\", \"2 ja\", \"4 jar\", \"Ganti nama otom\" (area teks chip tinggal sekitar 30dp karena padding bawaan `FilterChip`).

- `SettingsScreen.kt` (`OptionChip`): label memakai `wrapContentWidth(unbounded = true)` supaya teks utuh dan terpusat; kelebihan jatuh ke padding chip.
- Tes tidak berubah (401). Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `SettingsScreen.kt` ke 1.0.129.

## [UI] Refaktor kartu tahap 3 (bagian 2): chip Pengaturan satu baris -- Batch 1.0.129 (2026-12-07)

Bukti: video HP 1.0.128 menunjukkan chip \"2 jam\"/\"4 jam\" (Interval), \"Timpa\" (Nama file), dan \"12\" (Kecepatan Scan) patah ke baris kedua, serta judul \"Kalau Nama File Sudah Ada di Tujuan\" dua baris.

- `SettingsScreen.kt`: tiga `FlowRow` diganti `Row` + `OptionChip` ber-`weight` (satu baris, label 12sp rata tengah, jarak 6dp).
- `strings.xml`: chip Interval \"15 mnt\"; judul menjadi \"Jika Nama File Sudah Ada\" (teks Panduan ikut).
- Tes tidak berubah (401). Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: 2 berkas ke 1.0.128.

## [UI] Refaktor kartu tahap 3 (bagian 1): layar Pengaturan -- Batch 1.0.128 (2026-12-07)

Permintaan user: "Lanjut" (screenshot panjang layar Pengaturan Batch 1.0.127). Bukti HP Batch 1.0.127 (screenshot Beranda): label "Minggu ini"/"Bulan ini" satu baris, "57 file"/"217 file" sebaris, Diagnostik muat dengan sisa ruang ~58dp pada keadaan hasil scan + "Detail"; user melanjutkan ke tahap berikutnya tanpa keberatan.

- Pengamatan dari screenshot: Pengaturan adalah tembok teks; paling parah kartu "Folder Tujuan Kustom" (8 baris, berisi istilah "DIPINDAI", "KE MANA", "Storage Access Framework"), lalu Kecepatan Scan (5 baris), Backup (4 baris), Interval (3 baris), dan kolom tempel JSON + tombol Import nonaktif yang selalu tampil di kartu Import.
- `strings.xml`: 14 teks deskripsi dipadatkan tanpa menghapus informasi penting dan tanpa jargon: deskripsi Pembaruan ("Cek versi terbaru Sortify." tanpa "GitHub Releases"), Auto-Sort on/off, Interval, Nama file kembar, Kecepatan Scan, Folder Tujuan (+ peringatan Documents dan akses hilang), Backup, Import, hint token GitHub. Judul kartu dan label chip TIDAK diubah karena dirujuk Panduan dan Onboarding ("Kalau Nama File Sudah Ada di Tujuan", "Folder Tujuan Kustom", "Ganti nama otomatis"). Tombol "Kembali ke Downloads" -> "Pakai Downloads" (lebih pendek supaya berdampingan dengan "Ganti Folder").
- `SettingsScreen.kt`: di kartu Import, kolom tempel JSON lama + tombol Import dilipat di bawah satu baris "Tempel teks JSON lama" (pola sama dengan "Opsi lanjutan: token GitHub"); alur utama tetap tombol "Pilih file konfigurasi". Isi kolom (`importText`) ada di luar lipatan sehingga tidak hilang saat dilipat; pesan hasil impor tetap tampil di bawah. Perkiraan kartu Import ~60dp lebih pendek.
- Tidak berubah: semua kontrol, callback, signature `SettingsScreen`, urutan kelompok, kartu Pembaruan (kecuali satu kalimat), Shizuku.
- Sengaja TIDAK dikerjakan (bagian berikutnya bila diminta): chip yang patah dua baris (Interval 15 menit..4 jam, Nama file, Kecepatan Scan), judul "Kalau Nama File Sudah Ada di Tujuan" yang dua baris, pergantian ke kontrol segmen, teks Panduan.
- Berkas: `ui/screens/SettingsScreen.kt`, `res/values/strings.xml` (+`settings_import_paste_toggle`). Logika murni tidak berubah, tes tetap 401.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Terverifikasi di sandbox: `preflight_check.sh` hijau, XML valid. Rollback: dua berkas itu ke Batch 1.0.127.

## [UI] Label angka kartu ringkasan satu baris -- Batch 1.0.127 (2026-12-06)

Laporan user (screenshot HP 1080x2436, Batch 1.0.126): Diagnostik muat OK; daftar file dilewati terbuka saat diketuk OK; "Tidak patah jadi 2 baris" GAGAL.

- Bukti dari screenshot: kalimat hasil scan ("1 file dipindahkan, 28 dilewati.") + tautan "Detail" SATU baris, tidak patah. Satu-satunya teks di kartu yang patah dua baris adalah label angka "Dirapikan / minggu ini" dan "Dirapikan / bulan ini" (sedangkan "Rule aktif" satu baris, jadi tidak rata). Interpretasi: butir 3 menunjuk label itu (BELUM dikonfirmasi user; kalimat hasil scan sudah satu baris pada screenshot yang sama).
- Penyebab: sel metrik ~93dp lebar (satu pertiga kartu), sedangkan "Dirapikan minggu ini" ~138dp pada font ini; label itu tidak mungkin satu baris. Batch 1.0.125 memang sengaja memecahnya jadi dua baris, keputusan yang ditolak user.
- `MetricCell` kini punya `unit` kecil sebaris dengan angka (selaras garis dasar teks, tinggi baris angka tetap): "56 file", "216 file"; label menjadi "Minggu ini" / "Bulan ini" (~69dp, satu baris). Kata benda yang dulu ada di label pindah ke unit supaya angka tidak kehilangan arti. "Rule aktif" tidak berubah. Kata "Dirapikan" hilang dari label (tersirat dari aplikasi dan tombol Scan Sekarang).
- Efek samping: kartu ~16dp lebih pendek di semua keadaan (label dua baris -> satu baris), menambah sisa ruang tab Beranda.
- `strings.xml`: label diubah, +`home_stat_unit_file` ("file"). `HomeScreen.kt`: `MetricCell(unit)`. Logika murni tidak berubah, tes tetap 401.
- Sengaja TIDAK dikerjakan: menyingkat kalimat hasil scan, memberi sel pertama lebar berbeda, kartu Pengaturan (tahap 3).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Terverifikasi di sandbox: `preflight_check.sh` hijau, XML valid. Rollback: `HomeScreen.kt` dan `strings.xml` ke Batch 1.0.126.

## [Fix] Tab Beranda tidak muat satu layar setelah scan -- Batch 1.0.126 (2026-12-06)

Laporan user (video HP 720x1624): "Tab tidak muat sehingga harus menggulir sedikit", lalu "Dipercepat!!".

- Bukti dari video (posisi frame, kepadatan layar diasumsikan 2,0 = 360dp lebar; PERKIRAAN, bukan pengukuran langsung): keadaan idle muat (menu Diagnostik berakhir ~33 px-frame di atas tepi layar, kira-kira 50dp sisa). Setelah scan yang menyisakan file dilewati, tombol Scan Sekarang turun ~87dp (baris hasil scan terpisah + `TextButton` lebar penuh 48dp + dua jarak 12dp di dalam kartu) dan Diagnostik terdorong ~40dp keluar layar, sehingga halaman harus digulir. Kesalahan perkiraan Batch 1.0.125: anggaran tinggi hanya menghitung keadaan idle (blok status ternyata ~+15dp dari baris lama, bukan +22dp), tidak keadaan sesudah scan.
- `HomeStatusBlock` kini memuat hasil scan terakhir: kalimat = `lastScanSummary` bila ada (MENGGANTIKAN kalimat bantu keadaan, tidak menambah baris), dan baris hasil scan terpisah dihapus. Bila ada file dilewati, tautan teks "Detail" (`home_skipped_link`, warna `secondary`) berada di ujung baris kalimat yang sama, dan SELURUH blok menjadi satu tombol (`onClickLabel` = `home_skipped_files_button`, `Role.Button`, tinggi minimal 48dp, sudut 12dp) yang membuka daftar file dilewati. `TextButton` lebar penuh + ikon `ErrorOutline` dihapus dari Beranda. Hasil: kartu setelah scan ~+6dp dari idle (dulu +87dp); sisa ruang ~44dp.
- Konsekuensi yang disengaja: setelah scan, kalimat bantu keadaan (mis. interval Auto-Sort) tidak tampil sampai aplikasi dibuka ulang (judul keadaan tetap tampil). Lastscan dan daftar dilewati keduanya di memori (`MainViewModel`), jadi muncul bersamaan; bila `hasSkippedFiles` tanpa ringkasan (tidak terjadi lewat jalur normal), tautan "Detail" tampil di samping kalimat bantu.
- Berkas: `ui/screens/HomeScreen.kt` (impor `ErrorOutline` dan `TextButton` dihapus, `heightIn` ditambah), `res/values/strings.xml` (+`home_skipped_link`). Logika murni `homeStatusKind`/nada/teks tidak berubah, jadi tes tetap 401 (`HomeStatusLogicTest`); tampilan hanya bisa dicek di HP.
- Sengaja TIDAK dikerjakan: mengubah ukuran tombol Scan Sekarang, jarak antarbagian, atau tinggi baris menu; layar Pengaturan (tahap 3).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Terverifikasi di sandbox: `preflight_check.sh` hijau, XML valid. Rollback: `HomeScreen.kt` dan `strings.xml` ke Batch 1.0.125.

## [UI] Refaktor kartu tahap 2: kartu ringkasan tab Beranda -- Batch 1.0.125 (2026-12-06)

Permintaan user: "Fokus lanjut refactor layout aja deh" (lanjutan "refactor layout kartu bertahap agar lebih clean, premium vibes, dan tidak menyulitkan user awam"; tahap 1 = tab Shizuku, Batch 1.0.122). ZIP ini memuat juga Batch 1.0.124 (lencana lebih cepat + log `PromptVaultUpdate`).

- Kartu ringkasan Beranda: baris status satu-baris (ikon jam + "Auto-Sort aktif · tiap N menit" / "Auto-Sort nonaktif") diganti blok status gaya tab Shizuku: titik berwarna (penghias, 10dp), judul keadaan (`titleMedium`), dan SATU kalimat arti/langkah (`bodySmall`). Tiga keadaan (`homeStatusKind`): `NO_RULES` (titik error, "Belum ada rule aktif" / "Buat rule dulu di Kelola Rule."), `AUTO_ON` (titik primary, "Auto-Sort aktif" / "Downloads diperiksa tiap N menit."), `AUTO_OFF` (titik netral, "Auto-Sort nonaktif" / "Rapikan lewat tombol Scan Sekarang."). Tanpa rule aktif mengalahkan Auto-Sort (scan tidak memindahkan apa pun tanpa rule aktif, jadi "Auto-Sort aktif" saja menyesatkan). Digabung jadi satu elemen TalkBack.
- Label angka: "File minggu ini" / "File bulan ini" -> "Dirapikan minggu ini" / "Dirapikan bulan ini" (patah dua baris rapi di sel sempit; dulu "File minggu / ini" menyisakan satu kata, dan label kini menyebut apa yang dihitung).
- Tidak berubah: tiga angka, teks hasil scan terakhir, tombol file dilewati, tombol Scan Sekarang, dua daftar menu, signature `HomeScreen` dan semua callback.
- Anggaran tinggi (PERKIRAAN dari struktur, belum diukur di HP): blok status 24dp + 2dp + 16dp = 42dp menggantikan baris 20dp, jadi kartu ~22dp lebih tinggi. Dari video user (HP 720x1624), sisa ruang di bawah menu Diagnostik di tab Beranda sekitar 45-50dp pada keadaan tanpa baris hasil scan/file dilewati, jadi masih muat; bila kalimat patah dua baris (+16dp) atau ada baris hasil scan, halaman menggulir (sudah `verticalScroll`). Kalimat dijaga pendek (<= ~36 karakter).
- `ShizukuTab.kt`: `STATUS_DOT_SIZE` `private` -> `internal` (dipakai bersama; 10dp). `strings.xml`: -2 string (`home_stat_autoscan_*`), +6 string `home_status_*`, 2 label diubah. Ikon `Schedule` tidak lagi diimpor di `HomeScreen` (tetap dipakai Onboarding).
- Tes +6 (`HomeStatusLogicTest`: prioritas keadaan, jumlah rule negatif, nada titik unik, judul/kalimat unik); 395 -> 401 menurut hitungan `@Test`.
- Sengaja TIDAK dikerjakan: kartu Pengaturan (tahap 3), menu fitur/sistem Beranda (dua `GroupedList`), animasi, deskripsi di tiap baris menu (menambah tinggi).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Terverifikasi di sandbox: `preflight_check.sh` hijau, XML valid, hitungan `@Test`. Rollback: `HomeScreen.kt`, `ShizukuTab.kt`, `strings.xml` ke Batch 1.0.124 + hapus `HomeStatusLogicTest.kt`.

## [Fix] Lencana "Update vX" lambat/tidak tampil saat app dibuka panas -- Batch 1.0.124 (2026-12-06)

Laporan user (video HP, Android 16): "Lencana vX gagal tayang sebelum saya pindah langsung ke tab unduhan", lalu "Dipercepat!!".

- Bukti dari video (diurai frame demi frame): app dibuka PANAS dari launcher pada build 1.0.360 (tab Shizuku terpulihkan, animasi buka dari ikon); baris judul TANPA lencana selama ~6 detik sebelum user pindah layar; cek manual di Pengaturan sekitar detik ke-8,5 langsung menemukan v1.0.361 ("saat ini v1.0.360") dengan APK (rilis terbit 13,5 menit sebelumnya menurut `releases.atom`); sesudah dipasang lewat Shizuku, app dibuka dingin dan centang "Versi terbaru" (Batch 1.0.123) TAMPIL pada frame pertama.
- Penyebab lencana absen NOT VERIFIED: video tidak bisa membedakan (a) percobaan pertama gagal sementara lalu ulang baru 5 detik kemudian, sehingga lencana datang sesudah user meninggalkan Beranda; (b) cek dilewati karena putaran lama masih berjalan atau jeda 10 menit sesudah jawaban terakhir; (c) permintaan menggantung. Jalur cek senyap tidak mencatat apa pun, jadi tidak ada bukti. Cek manual yang berhasil dalam ~1 detik menyingkirkan jaringan mati dan batas laju pada detik itu.
- `UpdateRefreshPolicy`: percobaan 3 -> 4; jeda ulang 5/15 detik -> 1,5/4/12 detik (percobaan ke-2 kini ~1,5 detik setelah yang pertama, seluruh putaran tetap di bawah 20 detik); jeda antarcek sesudah jawaban pasti 10 -> 2 menit (cek foreground maksimum 30/jam, di bawah batas 60/jam tanpa token; 10 menit menyembunyikan rilis yang terbit sesudah cek terakhir). Jeda sesudah putaran gagal tetap 60 detik.
- `UpdateRefreshPolicy.describe(result)` (murni) + `MainViewModel`: tiap keputusan cek senyap kini dicatat SATU baris `Log.i` dengan tag `PromptVaultUpdate` (lolos penyaring diagnostik lewat awalan "PromptVault", level I tidak dihitung sebagai temuan): skip (putaran aktif / belum waktunya beserta selang), hasil tiap percobaan beserta lamanya (jenis hasil, kode HTTP, pesan galat 120 karakter), akhir putaran. Bila lencana absen lagi, `diag_logcat` kini membuktikan sebabnya.
- Sengaja TIDAK dikerjakan: ETag/permintaan bersyarat (dokumentasi GitHub: 304 tidak menghitung batas laju HANYA bila permintaan berotorisasi; tanpa token tetap terhitung), `callTimeout` per percobaan, callback jaringan untuk memicu ulang saat koneksi pulih, DataStore.
- Berkas: `update/UpdateRefreshPolicy.kt`, `ui/MainViewModel.kt`, `UpdateRefreshPolicyTest.kt` (+3 tes; total 392 -> 395 menurut `@Test`).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Terverifikasi di sandbox: `preflight_check.sh` hijau, hitungan `@Test`. Rollback: tiga berkas itu ke Batch 1.0.123.

## [UI] Lencana pembaruan: centang "Versi terbaru" saat sudah terbaru -- Batch 1.0.123 (2026-12-06)

Permintaan user (`Sortify_v1_0_122.zip` + screenshot tab Shizuku): "Lencana vX gercep sesuai ekspektasi. Tetapi alangkah baiknya jika versi app sudah terkini maka isi lencana diganti icon centang versi terbaru/apa kek gitu sampai muncul update selanjutnya".

- HP (laporan user): lencana "Update vX" tampil cepat sesuai ekspektasi setelah rilis Batch 1.0.122 terbit (perbaikan Batch 1.0.121, kasus tampil). Screenshot juga memperlihatkan tab Shizuku Batch 1.0.122 tampil sesuai rancangan (keadaan "Siap dipakai", toggle folder tujuan OFF); keadaan lain tetap NOT VERIFIED. Pada screenshot ruang lencana di sebelah judul kosong karena versi terpasang sudah terbaru: itu yang diubah.
- Lencana kini tiga keadaan (`UpdateBadge`, BARU, murni, `update/`): `Unknown` = belum ada jawaban pasti (tidak tampil), `Available(version)` = pil `primary` "Update vX" (tidak berubah), `Latest` = pil datar `surfaceVariant` dengan ikon centang (`TaskAlt`, `primary`) dan teks "Versi terbaru". `Latest` TETAP tampil sampai jawaban pasti berikutnya menyatakan ada rilis lebih baru, lalu berganti `Available`; sesudah pembaruan terpasang kembali jadi `Latest`.
- Aturan peralihan `UpdateBadge.after(current, result)`: hanya jawaban pasti (`UpdateAvailable`, `UpToDate`; sama dengan `UpdateRefreshPolicy.isAnswer`) yang mengubah lencana; `Checking`, `NoApkAsset`, dan `Error` mempertahankan isi terakhir (centang tidak berkedip saat jaringan putus atau GitHub membatasi laju). Lencana TIDAK pernah mengaku "terbaru" tanpa jawaban pasti: saat baru dibuka atau offline ia kosong sampai GitHub menjawab. Disimpan di memori saja (hilang bersama proses), konsisten dengan keputusan Batch 1.0.121 (tanpa DataStore).
- Perubahan perilaku: cek MANUAL di Pengaturan yang menjawab "sudah terbaru" kini juga menampilkan centang (dulu hanya cek senyap yang menyentuh lencana, dan hanya untuk `UpdateAvailable`); cek senyap yang menjawab "sudah terbaru" menampilkan centang (dulu mengosongkan lencana). Ketukan pada centang membuka Pengaturan, sama dengan "Update vX" (tempat tombol cek manual).
- Berkas: `update/UpdateBadge.kt` (BARU), `ui/MainViewModel.kt` (`availableUpdate` -> `updateBadge`), `MainActivity.kt`, `ui/screens/HomeScreen.kt` (parameter `availableUpdateVersion` -> `updateBadge`, komposabel `LatestChip` seukuran `UpdateChip` supaya baris judul tidak bergeser), `res/values/strings.xml` (+1 `home_update_latest_chip`), `UpdateBadgeTest.kt` (BARU, 10 tes). Pembenaran 6 berkas (di atas batas 5): kontrak state ViewModel dan tanda tangan `HomeScreen` berubah.
- Tes 382 -> 392 menurut hitungan `@Test`. Sengaja TIDAK dikerjakan: menyimpan "sudah terbaru" ke DataStore (centang akan muncul seketika walau offline, tetapi butuh invalidasi versi), animasi pergantian lencana, perubahan tab Beranda/Pengaturan.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Terverifikasi di sandbox: `preflight_check.sh` hijau, XML valid, hitungan `@Test` dari sumber. Rollback: `MainViewModel.kt`, `MainActivity.kt`, `HomeScreen.kt`, `strings.xml` ke Batch 1.0.122 + hapus `UpdateBadge.kt` dan `UpdateBadgeTest.kt`.

## [UI] Refaktor kartu tahap 1: tab Shizuku + temuan SpotBugs ditutup -- Batch 1.0.122 (2026-12-06)

Permintaan user (`Sortify_v1_0_121.zip`, laporan CI run 125): "Bukti perbaikan lencana update vX Not verified karena baru unduhan pertama. Beresin temuan spotbugs lalu lanjut refactor layout kartu bertahap agar lebih clean, premium vibes, dan tidak menyulitkan user awam".

- Lencana "Update vX": kode TIDAK diubah. Status HP tetap NOT VERIFIED (belum ada rilis lebih baru dari build terpasang); rilis Batch 1.0.122 menjadi ujian pertamanya.
- SpotBugs (run 125, 3 temuan): 2x `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` di `ThemeStyleToggle.kt:170` (`ThemeTile`) masuk regex Class grup G `exclude.xml` (pola Compose `remember { MutableInteractionSource() }` + `pressScale`, sama dengan `TactileSwitch`/`TabLens`; berkas tanpa `!!` dan tanpa API platform Java); 1x `MS_EXPOSE_REP` `THEME_GALLERY` ditutup Match F3b khusus `ThemeStyleToggleKt` (pola F3 `FileSorterKt`). Hilangnya baru terbukti oleh laporan CI berikutnya.
- Refaktor kartu bertahap, tahap 1 = tab Shizuku (`ShizukuTab.kt`, signature dan callback TETAP): paragraf pengantar dihapus; kartu status = judul + satu kalimat fungsi, titik status berwarna + judul status + satu kalimat langkah berikutnya, SATU tombol utama sesuai keadaan, sisanya tombol teks (himpunan aksi per status sama dengan tombol lama); kartu folder tujuan = toggle "Folder tujuan khusus (opsional)" + satu baris keadaan, sedangkan peringatan (dipersingkat), isian path, dan Simpan hanya tampil saat toggle ON; Simpan aktif hanya bila path berubah. Alur yang berubah disengaja: path tidak bisa diisi sebelum toggle dinyalakan.
- `strings.xml`: -12 string tak terpakai, +14 string baru, 2 diubah teksnya. Tes +10 (`ShizukuTabLogicTest`: himpunan aksi per status = tombol lama, tombol utama per keadaan, judul/kalimat unik, nada, keadaan folder, aturan tombol Simpan); 372 -> 382 menurut hitungan `@Test`.
- Sengaja TIDAK dikerjakan: kartu tab Beranda dan Pengaturan (tahap berikutnya), animasi tampil/sembunyi.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `ShizukuTab.kt`, `strings.xml`, `exclude.xml` ke Batch 1.0.121 + hapus `ShizukuTabLogicTest.kt`.

## [FIX] Lencana "Update vX" di Beranda muncul tidak konsisten -- Batch 1.0.121 (2026-12-06)

Permintaan user (video `1000093938.mp4`, `Sortify_v1_0_120.zip`, laporan CI run 124): "perbaiki mekanisme lencana shortcut update di ujung atas yang kemunculannya tidak konsisten tiap ada pembaruan app".

- Bukti dari sumber (Batch 1.0.82 s/d 1.0.120): `MainViewModel.checkForUpdateSilently()` dipanggil SEKALI dari `init` (satu GET ke GitHub Releases per proses). Semua hasil selain "ada update" (jaringan belum siap saat dibuka, HTTP 403/429 batas laju 60/jam tanpa token, rilis tanpa APK, token tersimpan ditolak 401) dibuang tanpa percobaan ulang, dan tidak ada pemicu cek lain. Akibatnya lencana tidak muncul sepanjang proses itu, termasuk bila rilis baru terbit selagi proses masih hidup di recents.
- Video: lencana "Update v1.0.358" tampil pada versi terpasang 1.0.357, lalu pembaruan lewat Shizuku jalan dan lencana hilang pada 1.0.358 (benar). Video hanya memuat kasus lencana MUNCUL; penyebab kasus tidak muncul di HP user NOT VERIFIED (tidak ada logcat kasus itu).
- Perbaikan: `refreshUpdateSilently()` (ganti nama dari `checkForUpdateSilently`) dipanggil dari `init` DAN `MainActivity.onStart` (tiap aplikasi kembali ke latar depan). Dibatasi `UpdateRefreshPolicy` (BARU, murni, `update/`): satu putaran sekaligus, jeda minimum 10 menit sesudah jawaban pasti dan 1 menit sesudah putaran gagal total; tiap putaran maksimum 3 percobaan (jeda 5 dan 15 detik) untuk galat dan rilis tanpa APK. Jawaban pasti = `UpdateAvailable` (lencana tampil) atau `UpToDate` (lencana dihapus); hasil lain tidak mengubah lencana yang sudah ada. HTTP 401 pada cek yang memakai token diulang SEKALI tanpa token (repo publik). Kartu Pembaruan di Pengaturan ikut diperbarui hanya bila kosong atau masih memuat rilis lama DAN tidak ada unduhan berjalan/selesai.
- `UpdateCheckResult.Error` mendapat field opsional `httpCode: Int? = null` (diisi `UpdateRepository` dari respons HTTP) supaya 401 bisa dibedakan dari batas laju dan jaringan putus; pemakai lama (`SettingsScreen`) tidak berubah.
- Tes +8 (`UpdateRefreshPolicyTest`: jeda, jam mundur, jawaban pasti, batas percobaan, fallback tanpa token); 364 -> 372 menurut hitungan `@Test`.
- Sengaja TIDAK dikerjakan: cek periodik/WorkManager/notifikasi (keputusan Batch 1.0.82 tetap), menyimpan hasil terakhir ke DataStore (lencana muncul seketika walau offline; butuh invalidasi versi), permintaan bersyarat ETag.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `MainViewModel.kt`, `MainActivity.kt`, `UpdateModels.kt`, `UpdateRepository.kt` ke Batch 1.0.120 + hapus `UpdateRefreshPolicy.kt` dan `UpdateRefreshPolicyTest.kt`.

## [UI] Galeri tema disederhanakan -- Batch 1.0.120 (2026-12-06)

Laporan user (screenshot HP tab Tampilan): "Masih terlalu ramai dan membingungkan. Tolong dirapihkan lagi!!"

- Dibuang: kartu "Sedang aktif" (menduplikasi tile terpilih), label "Semua gaya", tagline 9 gaya, motif/cahaya/bayangan di tile, bilah navigasi mini, patch label berwarna per gaya.
- Sisa: judul + satu kalimat + grid 3x3. Pratinjau tiap gaya = latar, satu kartu, satu garis teks, satu tombol aksen, satu titik aksen kedua (+ ciri permukaan Glass/Neumorphism dan kelengkungan sudut). Terpilih = cincin `primary` + centang.
- Nama gaya di luar tile (warna teks gaya aktif, `labelSmall`, 2 baris tetap); "Glassmorphism" tidak lagi terpotong di tengah kata pada font normal.
- Tanpa `AnimatedVisibility` (sumber galat build run 356). `strings.xml` -11 string; `ThemeGalleryTest` tetap 6 tes. Perilaku pemilihan tidak berubah (tepat satu gaya aktif, ketuk gaya aktif = tidak berbuat apa-apa, berlaku langsung).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `ThemeStyleToggle.kt`, `strings.xml`, `ThemeGalleryTest.kt` ke Batch 1.0.119.

## [FIX] Build rilis run 356 gagal: AnimatedVisibility di kartu tema -- Batch 1.0.119 (2026-12-06)

Laporan user: `log_fail_v1_0_356-release-run356.zip` (build.yml, commit 5a6c852f). `:app:compileReleaseKotlin` gagal dengan satu galat di `ThemeStyleToggle.kt:271:13`: `fun ColumnScope.AnimatedVisibility(...)` tidak boleh dipanggil dengan receiver implisit.

- Akar: `AnimatedVisibility` (lencana centang kartu tema terpilih) dipanggil langsung di lambda `Box` di dalam `Column`. `BoxScope` tidak punya overload `AnimatedVisibility`, jadi kompilator memilih `ColumnScope.AnimatedVisibility` lewat receiver `Column` luar, dan DslMarker `LayoutScopeMarker` menolaknya.
- Perbaikan (1 berkas, `ThemeStyleToggle.kt`): panggilan dipindah ke fungsi privat `BoxScope.SelectedBadgeLayer`; di sana hanya ada receiver `BoxScope`, sehingga overload tingkat atas terpilih. Animasi, parameter, dan tampilan sama dengan Batch 1.0.118.
- Dicek dari sumber: simbol palet, nilai enum, dan string galeri lengkap; tidak ada pemakaian `AnimatedVisibility` lain; kurung seimbang; preflight hijau.
- Status: CI NOT VERIFIED, HP NOT VERIFIED (kompilasi ulang hanya terbukti lewat CI). Tes tetap sama (tanpa tes baru). Rollback: `ThemeStyleToggle.kt` ke Batch 1.0.118 (build merah lagi).

## [UI] Galeri pemilih tema (Home > Tampilan) -- Batch 1.0.118 (2026-12-06)

Permintaan user (dengan screenshot): refactor layout pemilih tema supaya tidak bertumpuk ke bawah (9 baris saklar) dan lebih terasa aplikasi premium.

- `ThemeStyleToggle.kt` ditulis ulang. Dua bagian: (1) kartu "Sedang aktif" (miniatur besar + nama + tagline + 3 titik palet; isi berganti dengan crossfade, tinggi tetap), (2) grid 3 kolom kartu pratinjau (9 gaya = 3x3, diperkirakan muat satu layar tanpa gulir di HP umum). Tiap kartu menggambar miniatur gayanya sendiri (latar, kartu, bilah nav mini, aksen, motif khas: bintang/pinus/bukit pasir/garis es/kelopak) dari konstanta palet asli, bukan salinan heksa.
- Perilaku sama dengan versi saklar: tepat satu gaya aktif, mengetuk gaya aktif tidak berbuat apa-apa, pilihan berlaku langsung lewat `onSelect` (signature `ThemeStyleToggle` tidak berubah, `HomeScreen.kt` tidak disentuh). Tambahan: haptik tick ringan saat memilih, cincin + cahaya halus + lencana centang pada kartu terpilih, tekan-mengecil (`pressScale`), semantik `RadioButton` + `selectableGroup` untuk TalkBack.
- Performa: kartu pratinjau TIDAK memakai `TactileSurface` (tanpa bake kedalaman 9x), miniatur = primitif Canvas murah (tanpa blur/shader/bitmap); satu-satunya bayangan = cahaya kartu terpilih. Warna label/cincin/lencana kartu dari palet gaya yang dipratinjau, jadi kontras terjaga di gaya aktif mana pun.
- `strings.xml`: +11 string (`theme_gallery_*`, 9 `theme_tagline_*`). `ToggleRow.kt`: hanya komentar KDoc yang menyebut `ThemeStyleSwitchRow` (sudah tidak ada) dikoreksi.
- `ThemeGalleryTest.kt` (BARU, 6 tes JVM): tiap `ThemeStyleOption` punya tepat satu entri galeri (gaya baru tanpa entri = tes gagal), nama/tagline unik, grid 3x3 dan baris terakhir pendek, kontras label >= 4,5:1, cincin aksen dan centang >= 3:1 (nilai dihitung ulang di sandbox: label 14,77-15,61; cincin 6,83-11,84; centang 7,54-13,14). Tes 358 -> 364 menurut hitungan `@Test`.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Terverifikasi di sandbox hanya `preflight_check.sh` (hijau) dan hitungan kontras; kompilasi Compose TIDAK diverifikasi (tanpa kotlinc/Gradle di sesi ini). Risiko diketahui: SpotBugs bisa melaporkan `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` pada panggilan `Box(` kelas baru ini (pola sama dengan `SegmentedControl`/`GroupedListRow`/`TactileSwitch`, grup G `exclude.xml`); TIDAK dikecualikan di muka, tunggu bukti CI. Tampilan miniatur dan kerapatan 3 kolom di HP (label 2 baris di lebar ~94dp) belum terlihat. Rollback: `ThemeStyleToggle.kt`, `strings.xml`, `ToggleRow.kt` ke 1.0.117 + hapus `ThemeGalleryTest.kt`.

## [Performa] Kontingensi regresi jank cold start -- Batch 1.0.117 (2026-12-06)

Permintaan user: jank tiap muat ulang app sudah hilang (1.0.116, laporan user), tetapi minta kontingensi lebih supaya masalah serupa tidak terulang.

- `ReliefBake.kt` (`renderReliefSprite`): PENGAMAN runtime. Bila dipanggil di utas utama (regresi: cache sinkron atau jalur yang melewati `ReliefSpriteCache`), bake berat dilewati dan sprite tanpa relief dikembalikan; satu `Log.w` per proses (tag `ReliefBake`). Jalur normal (utas latar) tidak berubah.
- `LogcatAnalyzer.kt`: temuan baru `UI_THREAD_BAKE` (MASALAH) untuk peringatan itu, jadi laporan Diagnostik langsung menunjuk regresi dan langkah perbaikannya.
- `ReliefSpriteCacheTest.kt` (BARU, 5 tes JVM): `slot()` tidak membangun di utas pemanggil, bake sekali per densitas, kegagalan (OOM) mengosongkan slot tanpa crash/ulang, permintaan serentak membangun sekali.
- `ArchitectureTest.kt`: 8 -> 12 aturan (report-only): mesin bake relief hanya di `ui.theme`; tanpa `runBlocking` (dua bentuk); tanpa `Thread.sleep`. Diharapkan 0 pelanggaran.
- Tes +6 (`LogcatAnalyzerTest` +1). Status: CI NOT VERIFIED, HP NOT VERIFIED (pengaman tidur di jalur normal). Rollback: 4 berkas ke 1.0.116 + hapus `ReliefSpriteCacheTest.kt`.

## [Performa] Jank beberapa detik saat cold start -- Batch 1.0.116 (2026-12-06)

Permintaan user: perbaiki jank beberapa detik setiap kali aplikasi baru dimuat ulang. Bukti: logcat HP 1.0.353 BERSIH (tanpa `Skipped frames`), tetapi memuat `primary.prof: No such file or directory` setelah 4 instal ulang (ART tanpa profil = interpreter/JIT).

- Akar (dari sumber, belum diukur di HP): sprite relief ornamen kartu (`renderReliefSprite` -> `ReliefMath.bake`, sejak 1.0.109) dibangun SINKRON di utas UI saat kartu pertama digambar.
- `ReliefBake.kt`: `ReliefSpriteCache`/`SpriteSlot` membangun sprite SEKALI per densitas di `Dispatchers.Default.limitedParallelism(1)`; gambar kartu melewati ornamen sampai siap lalu digambar ulang otomatis. 5 berkas `*Tokens.kt` (Cosmic, Forest, Desert, Burgundy, Sakura) memakainya.
- `app/build.gradle.kts` + `app/src/main/baseline-prof.txt`: Baseline Profile + `profileinstaller 1.4.1` (dikompilasi di dexopt latar berikutnya pada instal luar-Play, bukan seketika).
- Tes tidak berubah (351). Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `ReliefBake.kt` + 5 `*Tokens.kt` ke 1.0.115; hapus profil/dependensi bila tugas profil gagal.

## [UI] Efek 3D pada sumur lensa navbar -- Batch 1.0.115 (2026-12-06)

Permintaan user: tambahkan efek 3D pada sumur kedalaman pil yang sekarang (1.0.114).

- `SegmentedControl.kt` (`lensWell`): profil dasar 1.0.114 tetap; ditambah dinding dalam melengkung mengikuti kontur pil, kilau tipis tepi dalam bawah, bibir terang luar bawah, dan bayangan luar atas (cahaya dari kiri-atas). Konstanta `WELL_*`.
- Tes tidak berubah (351). Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `SegmentedControl.kt` ke 1.0.114.

## [UI] Sumur lensa navbar memakai profil terukur dari video contoh -- Batch 1.0.114 (2026-12-06)

Umpan balik user: sumur harus sama dengan video contoh, bukan `deepWell` buatan Claude (1.0.113); 1.0.112 sebelumnya hanya pil hitam datar.

- Profil sumur contoh diukur per piksel: isi datar sekitar 38 persen terang bar, pita bayangan dalam di atas dan kiri, tepi bawah tipis gelap, sisi kanan sedikit terang; tanpa bibir terang/cincin luar.
- `SegmentedControl.kt`: `lensWell` (gambar sekali, dipotong ke pil) menggantikan `depthInset`/`deepWell`. Mekanisme 1.0.112 tidak berubah. Tes 353 -> 351 (2 tes `deepWell` dihapus).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `SegmentedControl.kt` + tes ke 1.0.113.

## [UI] Sumur cekung kedalaman dikembalikan di lensa navbar -- Batch 1.0.113 (2026-12-06)

Umpan balik user (video HP 1.0.112): lensa hanya pil hitam, efek sumur kedalaman hilang. Akar: 1.0.112 menjiplak lensa datar dari video contoh dan membuang sumur.

- `SegmentedControl.kt`: lensa kembali sumur cekung (`depthInset` + `deepWell()` + `depthPressOverlay`, bentuk pil); `lensWell` datar dihapus. Mekanisme 1.0.112 tidak berubah.
- Tes 351 -> 353 (`deepWell` x2 dipulihkan).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `SegmentedControl.kt` + `SegmentedLayoutTest.kt` ke 1.0.112.

## [UI] Navbar dijiplak ulang dari video contoh user -- Batch 1.0.112 (2026-12-06)

Umpan balik user: desain navbar 1.0.104-1.0.107 \"kurang memuaskan\"; user mengunggah video contoh untuk dijiplak sungguh-sungguh, gerak wajib real-time dengan telunjuk. Bukti 1.0.111: CI run 115 hijau (353 tes), logcat HP 1.0.349 vonis BERSIH.

- Video diukur frame demi frame: lensa melompat per tab ke tab di bawah jari (pegas ~0,25 dtk, regangan puncak ~24 persen), bar membesar seragam ~4,3 persen saat disentuh, aksen hanya di dalam lensa, bar pil datar bergaris tepi 1dp + bayangan bawah, lensa pil gelap datar dengan bayangan dalam tipis, ikon di atas label.
- `SegmentedControl.kt` ditulis ulang mengikuti itu. Parameter baru opsional `icons`; Beranda (Home/Settings/Build) dan Riwayat (History/Undo/Archive) memakainya. Tab dipilih langsung saat jari menyeret melewati batas tab (`SELECT_WHILE_DRAGGING`; false = saat lepas). Tinggi bar tetap 54dp.
- Tes 353 -> 351 (4 tes `deepWell`/`deepRaised` diganti 3 tes `flatBar`; batas regangan 0,26).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: 4 berkas kode ke 1.0.111.

## [UI+Diagnostik] Relief timbul disempurnakan + perbaikan hitung temuan logcat -- Batch 1.0.111 (2026-12-06)

Umpan balik user (HP): relief 1.0.110 "dikit lagi sempurna". CI run 114 (Batch 1.0.110): semua exit 0 kecuali tes unit (1 gagal dari 352), SpotBugs 0, detekt 0, lint 0 error. Tes gagal: `LogcatAnalyzerTest.known oem noise...` = bug nyata yang juga tampak di HP (log tetap "MASALAH" padahal bising sudah dikenali).

- Bug `LogcatAnalyzer.pick`: baris yang sudah diklaim satu temuan ikut dihitung lagi oleh temuan umum (`OTHER_ERRORS`/`OTHER_WARNINGS`), jadi bising OEM tetap menaikkan vonis. Kini satu baris hanya dihitung satu temuan; tes regresi baru (352 -> 353).
- Relief: sentuhan akhir, semua tetap hitam/pengurangan alfa (kontras aman): bayangan 0,80 -> 0,88, aura 0,50 -> 0,58, penggelap tepi bawah-kanan 0,55 -> 0,65, pelemahan isi 0,30 -> 0,36 dan tepi bawah-kanan 0,40 -> 0,44.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `ReliefBake.kt` ke 1.0.110; `LogcatAnalyzer.kt` + tes ke 1.0.110.

## [UI+Diagnostik] Relief timbul diperkuat + bising OEM tak lagi jadi "MASALAH" -- Batch 1.0.110 (2026-12-06)

Umpan balik user (HP): relief 1.0.109 "kurang banget" timbulnya. CI run 113 (Batch 1.0.109): semua exit 0, 349 tes LULUS, ArchUnit 8/0, detekt 0, lint 0 error; SpotBugs 2 (`RV_RETURN_VALUE_IGNORED_BAD_PRACTICE` `File.mkdirs()/delete()` di `buildShareIntent`), ditutup. Laporan logcat pertama dari HP berfungsi (vonis, konteks, riwayat proses) tetapi baris E bising OEM salah dihitung "MASALAH".

- Relief (`ReliefMath`): di permukaan gelap bayangan tipis nyaris tak terlihat, jadi diperkuat dengan KONTRAS tepi: bayangan jatuh jauh lebih besar (offset 2,2 dp, alfa maks 0,80, diperkuat agar garis tipis tetap tebal bayangannya), aura gelap tipis di semua sisi bentuk, isi bentuk tebal dilemahkan kecuali tepi kiri-atas (tepi terang), tepi bawah-kanan dilemahkan + digelapkan (alfa 0,55). Tetap di-bake sekali, `drawImage` 1:1, tanpa sorot putih: komposit tidak pernah lebih terang dari ornamen asli, kontras teks tidak turun.
- Logcat: baris bising OEM yang terbukti di logcat nyata (`ashmem Pinning is deprecated`, `[perfctl]`, `legacy_receive_flag`, `Access denied finding property`, `os.SingleLiceFactory`, `primary.prof`, `pending vsync`) masuk satu temuan INFO `SYSTEM_NOISE` dan tidak menaikkan vonis; crash log > 7 hari tidak dilaporkan; judul crash log diambil dari baris setelah `--- Stack Trace ---`.
- SpotBugs: hasil `mkdirs()`/`delete()` dipakai. Tes 349 -> 352 (+3 `LogcatAnalyzerTest`).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback relief: `ReliefBake.kt` + `ReliefMathTest.kt` ke 1.0.109.

## [UI+Diagnostik] Relief timbul ornamen kartu + laporan logcat terstruktur -- Batch 1.0.109 (2026-12-06)

Permintaan user: (1) ornamen/relief tiap tema difokuskan ke kartu dan dibuat lebih timbul dari kartu, di-bake sekali (statis, tanpa beban GPU); (2) restrukturisasi pengumpulan logcat agar actionable dan mudah dipakai. CI run 112 (Batch 1.0.108): semua exit 0, 319 tes, ArchUnit 8/0, detekt 0, lint 0 error; SpotBugs 1 temuan.

- Relief (`ReliefBake.kt` baru): bentuk keras sprite kartu Cosmic/Forest/Desert/Burgundy/Sakura diberi bayangan jatuh kanan-bawah + tepi bawah-kanan digelapkan, dihitung CPU SEKALI saat sprite dibuat (cache per densitas yang sudah ada). Kilau halus tidak ikut timbul. Per frame tetap `drawImage` 1:1; ukuran sprite, layer, dan alfa ornamen tidak berubah. Semua lapisan tambahan hitam: komposit tidak pernah lebih terang, jadi kontras teks tidak turun (tes `ReliefMathTest`).
- SpotBugs `FL_FLOATS_AS_LOOP_COUNTERS` (`SakuraTokens.heroReachDp`): loop pakai penghitung Int.
- Logcat: `LogcatAnalyzer.kt` (baru, murni) menganalisis hasil service menjadi vonis (KRITIS/MASALAH/PERHATIAN/BERSIH/TIDAK TERVERIFIKASI) + temuan berurut (crash, OOM, Binder, frame terlewat, Davey!, GC, StrictMode, WorkManager, Shizuku, panas, memori, proses sebelumnya mati, crash log terakhir) dengan bukti baris mentah dan langkah berikutnya. Kegagalan pengumpulan tidak pernah dibaca bersih. `DiagnosticContextReader.kt` (baru) menambah konteks sekali baca: panas, memori, `ApplicationExitInfo`, crash log terbaru.
- File diagnostik: laporan di atas, log mentah apa adanya di bawah `=== LOG`. Layar Diagnostik: vonis + temuan hasil terbaru, tombol Bagikan (FileProvider), Salin (ringkasan ke clipboard), Lihat. Service/AIDL/penyaring TIDAK berubah.
- Tes +30 menurut hitungan `@Test` (`ReliefMathTest`, `LogcatAnalyzerTest`, `DiagnosticCaptureStoreTest`).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: relief = 5 berkas tema ke Batch 1.0.108 + hapus `ReliefBake.kt`/`ReliefMathTest.kt`; logcat = `DiagnosticCaptureStore.kt`, `DiagnosticsScreen.kt`, `strings.xml` ke 1.0.108 + hapus `LogcatAnalyzer.kt`, `DiagnosticContextReader.kt`, `LogcatAnalyzerTest.kt`.

## [UI] Tema ke-9 Sakura Midnight + ornamen bebas-kartu -- Batch 1.0.108 (2026-12-05)

Permintaan user: pilih opsi 1 (Sakura Midnight) dari opsi tema berikutnya, sekalian memperbaiki ornamen yang terhalang kartu di atasnya.

- `ThemeStyleOption.SAKURA_MIDNIGHT` (ditambah di akhir, kompatibel mundur). Palet indigo malam + sakura (primer) + wisteria (sekunder) + emas pudar (peringatan) + kabut perak (slate); kontras dihitung di `SakuraPaletteContrastTest`.
- `SakuraTokens.kt` (baru): latar statis satu layer offscreen (langit, kabut senja, bintang, bulan purnama, ranting sakura, kelopak margin, gunung jauh, torii + pagoda, bukit dekat); sprite kartu prarender (ranting sakura kanan-atas, seigaiha kanan-bawah).
- Ornamen terhalang kartu (tema baru): bulan dan ranting hanya di pita atas 84dp (tak tertutup kartu, dijaga tes `heroReachDp`), kelopak jatuh di margin 3-11dp, motif yang sama diulang di atas kartu lewat sprite. Tema lama tidak diubah.
- Tes: `SakuraTokensTest` + `SakuraPaletteContrastTest` baru; `BurgundyTokensTest` (tak lagi "terakhir") dan `DepthTokensTest` (palet Sakura) disesuaikan.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: hapus `SakuraTokens.kt`, tes Sakura, dan baris `SAKURA_MIDNIGHT` di 6 berkas lain (= Batch 1.0.107).

## [UI] Bar navbar timbul diperkuat -- Batch 1.0.107 (2026-12-05)

Permintaan user: setelah sumur diperdalam (1.0.106), sekarang bagian TIMBUL-nya yang diperkuat.

- `SegmentedControl`: bar memakai `Surface` transparan + `depthRaised(LARGE)` (bayangan 8dp / blur 18dp, sebelumnya SMALL) dengan `DepthSpec.deepRaised()`: bayangan, sorot, kilau, dan tepi bevel lebih tegas, gradien badan lebih lebar; badan tetap gelap (luminans <= 0,06) sehingga kontras label terjaga. Tanpa ornamen kartu. Sumur lensa dan mekanisme seret tidak berubah.
- Tes +2 (`deepRaised` di `SegmentedLayoutTest`), 299 -> 301 menurut hitungan `@Test`.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `SegmentedControl.kt` ke Batch 1.0.106.

## [UI] Sumur lensa navbar diperdalam + tutup temuan SpotBugs run 109 -- Batch 1.0.106 (2026-12-05)

Permintaan user: "sumur cekung kurang berasa, perkuat". CI run 109 (Batch 1.0.105): 297 tes, ArchUnit, detekt, lint 0 error semuanya hijau; SpotBugs 4 temuan di `SegmentedControl.kt`.

- `SegmentedControl`: sumur lensa memakai `DepthSpec.deepWell()` (badan lebih gelap, bayangan dalam penuh, sorot/bibir diperkuat) + lapisan bayangan dalam kedua yang tebal (`depthPressOverlay` LARGE) di atas badan. Di-bake sekali, tanpa bake ulang saat seret; label aksen tidak ikut digelapkan.
- `FE_FLOATING_POINT_EQUALITY` (gestur): `x != lastX` diganti `change.positionChanged()`.
- `config/spotbugs/exclude.xml`: `SegmentedControl` masuk regex `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` grup G (3x di `TabLens`, panggilan `Box(`).
- Tes +2 (`deepWell` di `SegmentedLayoutTest`), 297 -> 299 menurut hitungan `@Test`.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `SegmentedControl.kt` ke Batch 1.0.105.

## [UI] Koreksi navbar: satu bar utuh, bukan sekat-sekat -- Batch 1.0.105 (2026-12-05)

Video hasil 1.0.104: lensa seret dan aksen berfungsi, tetapi tiap tab tampil sebagai kotak timbul terpisah. Ekspektasi user: satu navbar utuh seperti video referensi, hanya lensanya yang cekung.

- `SegmentedControl`: track = satu permukaan timbul (tanpa `recessed`), sel hanya label tanpa latar timbul, celah antar-tab 4dp -> 0dp. Lensa sumur cekung dan seluruh mekanisme seret/regang/aksen terpotong TIDAK berubah. Tinggi bar tetap 54dp.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `SegmentedControl.kt` ke Batch 1.0.104.

## [UI] Navbar lensa seret bergaya depth (Beranda + tab Riwayat) + perbaikan lint -- Batch 1.0.104 (2026-12-05)

Permintaan user: navbar menjiplak mekanisme video referensi (lensa yang bisa diseret), bedanya bergaya depth: tab dituju = sumur cekung, tab tak terpilih timbul; berlaku juga di tab Riwayat. Navbar 1.0.103 dinyatakan sudah semestinya. CI run 107 (1.0.103): kompilasi + 289 tes hijau; 1 error lint dan 2 temuan SpotBugs (lihat di bawah).

- `SegmentedControl` ditulis ulang (signature tetap, jadi Beranda dan Riwayat otomatis ikut): sel timbul + lensa sumur cekung berukuran tetap (digeser/diskalakan lewat layer grafis, tanpa bake ulang) + label beraksen yang hanya tampak di dalam lensa. Sentuh = bar membesar, lensa menyusul jari dan meregang menurut kecepatan; lepas = menetap di tab terdekat (pegas) dan baru memilih. Tab terpilih awal tetap beraksen selama seretan. Mode gulir (label tak muat): geseran tetap menggulir bar, ketukan memindahkan lensa.
- `MainActivity`: `context.getString` -> `LocalResources.current.getString` di callback gagal instal diam-diam (error lint `LocalContextGetResourceValueCall`, run 107).
- SpotBugs `NP_NULL` `SegmentedControl.kt:206` (`.pressScale`) hilang bersama kode lama; kebenarannya baru terlihat di laporan berikutnya.
- Tes baru `SegmentedLayoutTest` (8 tes): lebar sel, posisi kiri, regangan lensa. Tes 289 -> 297 menurut hitungan `@Test`.
- Tidak dilakukan: geser antar tab di Riwayat (sapuan baris Undo bisa bentrok).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Rollback: `SegmentedControl.kt` ke Batch 1.0.103 dan hapus `SegmentedLayoutTest.kt`.

## [UI] Tab Shizuku di navbar Beranda, geser antar tab, navbar bisa digulir -- Batch 1.0.103 (2026-12-05)

Permintaan user (instal diam-diam sudah berhasil di HP): (1) pindahkan tab Shizuku ke navbar Beranda, (2) tambah mekanisme slide antar tab (bukan hanya ketuk), (3) navbar bisa bergulir ke samping bila tidak muat.

- `HomeScreen`: navbar = 3 tab (Beranda, Tampilan, Shizuku) di atas `HorizontalPager`. Pager = sumber kebenaran: geser ATAU ketuk (`animateScrollToPage`), indikator navbar mengikuti `targetPage`, halaman tersimpan saat rotasi. Judul/subjudul/navbar tetap di atas; tiap halaman menggulir sendiri; padding horizontal 16dp pindah ke dalam halaman (bayangan kartu tidak terpotong klip pager). Jarak vertikal sama dengan sebelumnya.
- `ShizukuScreen.kt` -> `ShizukuTab.kt`: hanya isi halaman (tanpa Scaffold/tombol kembali/rute); logika dan string tidak berubah. Diisi ke `HomeScreen` lewat slot `shizukuContent` dari `MainActivity` (state Shizuku dikumpulkan di dalam slot). Rute `shizuku` dan kartu tautan "Buka Halaman Shizuku" di Pengaturan dihapus.
- `SegmentedControl`: bila label terpanjang tidak muat di bagian sama-rata (diukur dengan `rememberTextMeasurer`), segmen memakai lebar alami di `Row` `horizontalScroll`; segmen terpilih otomatis digulirkan ke area terlihat. Bila muat, tampilan lama tidak berubah. Berlaku juga untuk tab Log/Pemulihan/Undo.
- Teks petunjuk lokasi diperbarui ke "Beranda > tab Shizuku": `strings.xml` (4 string; 3 string tak terpakai dihapus), `FileSorter.kt` (5 pesan log), `MainViewModel.kt` (1 pesan).
- Tidak dilakukan: geser antar tab di `ActivityLogScreen` (sapuan baris Undo bisa bentrok).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Tes tetap 289 (tanpa tes baru; logika ukur/gulir butuh Compose). Rollback: kembalikan 8 berkas (`ShizukuScreen.kt` kembali, `ShizukuTab.kt` dihapus) ke Batch 1.0.102.

## [SHIZUKU] Izin otomatis + umpan balik nyata di halaman Shizuku -- Batch 1.0.102 (2026-12-05)

Laporan user + `diag_logcat_20261205_074227` (app 1.0.339, Android 16, Infinix X6855): "izin Shizuku tidak pernah didapat otomatis, dan sesudah diberikan tombol Cek Ulang Status tidak berguna, tanpa toast". Bukti log: `ShizukuProvider: binder received` tepat saat start, tetapi TIDAK ada permintaan izin sama sekali. Akar: status berhenti di `PERMISSION_DENIED` (tidak ada yang pernah memanggil `requestPermission`), padahal instal diam-diam (1.0.99/1.0.101) mensyaratkan `READY`; tombol-tombol halaman Shizuku tidak memberi umpan balik apa pun.

- `ShizukuManager`: izin diminta OTOMATIS sekali per proses saat binder pertama diterima; `requestPermissionAndWait` (menunggu hasil dialog, mendeteksi tolak-permanen lewat `shouldShowRequestPermissionRationale`), `recheck` (menunggu selesai menyambung), `Outcome`; `awaitReady` kini juga meminta izin dan menunggu dialog (maks 30 dtk) sebelum menyerah ke installer sistem.
- `ShizukuScreen`: status disegarkan otomatis saat kembali dari aplikasi Shizuku (`ON_RESUME`); tombol baru "Buka Aplikasi Shizuku"; "Minta Izin" dan "Cek Ulang Status" kini menampilkan toast hasil nyata (siap / izin belum diberikan / ditolak permanen / Shizuku belum jalan / masih menyambung / gagal).
- `AndroidManifest.xml`: `moe.shizuku.manager.permission.API_V23` dideklarasikan eksplisit + `<queries>` paket Shizuku. `strings.xml` 8 string baru.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Tanpa tes baru (logika bergantung API Shizuku); tes tetap 289. Penyebab tombol Cek Ulang "tidak berguna" setelah izin diberikan: dugaan = status tidak berubah karena izin memang belum pernah masuk + tanpa umpan balik; NOT VERIFIED.

## [SHIZUKU] Instal diam-diam: transfer APK per potongan + galat terlihat -- Batch 1.0.101 (2026-12-05)

Laporan user: instal diam-diam tidak aktif sama sekali padahal Shizuku aktif (dialog installer sistem tetap muncul). Bukti dari kode, bukan dari HP (log Pemulihan tidak dikirim): (a) jalur "Shizuku belum READY" jatuh ke dialog TANPA log/toast; (b) galat baca stdin di thread penulis ditelan (`catch IOException` kosong), jadi alasan asli hilang; (c) fd berkas `cacheDir` yang dikirim ke proses shell tidak pernah terbukti bisa dibaca; (d) `pm` memakai PATH env service.

- AIDL: `installApk(fd, size)` diganti `installBegin(size)` / `installWrite(byte[])` / `installFinish()`; UserService `.version(7)` -> `.version(8)`. APK dialirkan per 128 KB lewat Binder biasa (tanpa fd).
- `SilentInstall.kt`: `Session` (stdin per potongan, batas tulis 60 dtk, galat tulis + `tulis=N/M byte` ikut di balasan), `pump` (sisi app), perintah `/system/bin/cmd package install -r -S <ukuran>` (path absolut, setara `pm`); batas rincian 300 -> 400 karakter.
- `ShizukuManager.awaitReady`: segarkan status dan tunggu (maks 3 dtk) hanya selama BINDING. `MainViewModel.installUpdate`: tidak siap atau gagal -> log Pemulihan + toast alasan (`update_silent_failed`) -> installer sistem.
- Tes: `SilentInstallTest` 11 -> 15 (menurut hitungan `@Test`); tes 285 -> 289. Terverifikasi di sandbox: kotlinc 2.2.21 mengompilasi `SilentInstall.kt` + tes, 15/15 lulus di JVM nyata dengan `/bin/sh` sebagai pengganti `cmd`; berkas lain hanya diparse (galat = referensi pustaka Android).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Penyebab pasti di HP NOT VERIFIED; bila masih gagal, toast/log Pemulihan kini memuat alasannya.

## [TEMA + WAKTU BUILD] Burgundy Frost (tema ke-8) dan pemangkasan jalur rilis -- Batch 1.0.100 (2026-12-04)

Permintaan user: (1) tema Burgundy dipadukan skema warna cold, ornamen statis berkelas, kesan old money; (2) maksimalkan lagi waktu kompilasi sampai mentok. Catatan user: instal diam-diam (1.0.99) belum terverifikasi karena baru dipasang sekali. Bahan: `SRT_waktu-rilis_run337` = rilis 130 dtk (exit 0): R8 ~49, KSP ~25, konfigurasi 10.

- Tema `BURGUNDY_FROST`: permukaan navy-slate dingin, primary claret (rose-burgundy), secondary es baja biru, tertiary emas antik (peringatan), slate platina. Latar statis `burgundyBackdrop()`: garis kapur, bingkai ganda + berlian sudut, medali guilloche (rosette 12 lingkaran), kilau es, kabut anggur, dua lapis arkade; kartu: mahkota sudut + garis plakat. Kode: `BurgundyTokens.kt` baru + 6 berkas kode + `strings.xml`; tes baru `BurgundyTokensTest`, `BurgundyPaletteContrastTest`.
- Waktu build: (a) `material-icons-extended` diganti `material-icons-core` + 21 ikon lokal (`AppIcons*.kt`, SVG resmi Google, package sama: UI tidak berubah) agar R8 tak membaca ribuan kelas ikon; (b) `gradle.properties`: `-XX:+UseParallelGC` untuk daemon Gradle dan Kotlin; (c) `build.yml`: flag `--no-configuration-cache`, `kotlin.incremental=false`, `ksp.incremental=false`, Kotlin in-process; platform 37.0 tak dipasang; simpan cache Gradle dipindah SESUDAH Release terbit; laporan waktu memuat isi cache dan hitungan task.
- Sengaja TIDAK dilakukan: `-dontoptimize` R8 (menurunkan performa runtime, kandidat penyebab scroll lambat), lepas obfuscation-off, ganti Room ke codegen Kotlin.
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Efek waktu semua = PERKIRAAN; ikon dan tema belum dilihat di HP.

## [SHIZUKU] Instal diam-diam pembaruan app via Shizuku -- Batch 1.0.99 (2026-12-04)

Permintaan user: pasang mekanisme silent install pada app via Shizuku. Dibaca sebagai pembaruan app sendiri (updater GitHub sudah ada).

- `IFileOpsService.aidl`: `installApk(in ParcelFileDescriptor apk, long size)` di akhir antarmuka; UserService `.version(6)` -> `.version(7)`.
- `SilentInstall.kt` baru: perintah `pm install -r -S <ukuran>` di-hardcode, APK dialirkan lewat stdin, sukses hanya bila exit 0 dan baris `Success`, kegagalan = keluaran mentah `pm`; timeout 180 dtk menghentikan paksa proses.
- `FileOpsUserService.kt`, `ShizukuManager.kt` (`installApkSilently`), `MainViewModel.kt` (`installUpdate`: Shizuku READY -> diam-diam, selain itu atau gagal -> dialog installer sistem; kegagalan dicatat di log Pemulihan), `MainActivity.kt`, `strings.xml`.
- Tes: `SilentInstallTest` (11) baru; tes 257 -> 268. Dijalankan di sandbox pada JVM nyata dengan `/bin/sh` sebagai pengganti `pm` (shim JUnit).
- Status: CI NOT VERIFIED, HP NOT VERIFIED (`pm install` lewat UserService, kematian proses app setelah instal, nasib service non-daemon, penolakan OEM belum terbukti). Aplikasi tidak dibuka ulang otomatis setelah instal.

## [TEMA] Desert Titanium, tema ke-7 -- Batch 1.0.98 (2026-12-04)

Permintaan user: tema desert titanium, komposisi warna lebih dari satu, kesan mewah, ornamen statis yang khas. Laporan user atas Batch 1.0.97: `SRT_laporan-untuk-claude_run101` + `SRT_waktu-rilis_run335` = HIJAU (tes 237, ArchUnit 8/0, SpotBugs 0, detekt 0, lint 0 error + 1 warning, rilis sukses).

- Palet: grafit titanium + champagne (primary) + turkuas oasis (secondary, hemat) + ambar (tertiary) + perak titanium (slate); merah hanya error.
- Latar statis `desertBackdrop()` (satu layer offscreen, sibling `Surface` di root dan `PopSheet`): medalion matahari bercincin dan bersinar, kilau empat titik, bintang, tiga lapis bukit pasir bergaris puncak champagne, kilau satin diagonal, serat sikat.
- Kartu: kipas Art Deco (kanan-atas) dan riak pasir (kanan-bawah), sprite `ImageBitmap` prarender per densitas.
- Kode: `DesertTokens.kt` baru; `SettingsRepository.kt` (nilai enum `DESERT_TITANIUM` di akhir, kompatibel), `Theme.kt`, `Depth.kt`, `InsetWellTokens.kt`, `TactileSurface.kt`, `MainActivity.kt`, `ThemeStyleToggle.kt`, `strings.xml`. Tes: `DesertTokensTest` (15) dan `DesertPaletteContrastTest` (5) baru, `DepthTokensTest` diubah (tes 237 -> 257).
- Status: CI NOT VERIFIED, HP NOT VERIFIED. Kompilasi Compose, lint, detekt, SpotBugs, ArchUnit, R8, dan tampilan di HP belum terbukti; pratinjau sandbox = mock skia, bukan render Compose.
- Strong skipping: tetap mati lewat `featureFlag=-StrongSkipping` (Batch 1.0.97), tanpa perubahan; efeknya NOT VERIFIED.

## [TOOLCHAIN] Langkah 3 ulang: Kotlin 2.4.21, strong skipping tetap mati lewat opsi kompilator -- Batch 1.0.97 (2026-12-04)

Laporan user: `SRT_laporan-untuk-claude_run100.zip` = Batch 1.0.96 HIJAU (commit 1d8ee44): semua exit Gradle 0, ArchUnit 8/0, SpotBugs 0, detekt 0, detekt typed 0, tes 237 LULUS, lint 0 error + 2 warning, peringatan kompilator 2 (diterima); `build.yml` rilis sukses (APK ditandatangani 98 dtk, Release terbit). Pertanyaan "lanjut ke tahap mana?" dijawab user "Pilihkan untukku".

- Pilihan: melanjutkan Langkah 3 (Kotlin 2.4.x + serialization-json 1.13.0), permintaan eksplisit user sebelumnya. Alasan: aturan pinned 4 (DISCONTINUED) melarang kerja UI/fitur/performa baru tanpa permintaan eksplisit; "strong skipping aktif" ditolak karena mengubah perilaku rekomposisi tanpa uji HP (keputusan terkunci).
- `build.gradle.kts` akar: plugin `kotlin.android`, `kotlin.plugin.compose`, `kotlin.plugin.serialization` 2.3.21 -> 2.4.21; KSP 2.3.7 -> 2.3.11.
- `app/build.gradle.kts`: `kotlinx-serialization-json` 1.8.1 -> 1.13.0; import `ComposeFeatureFlag` dan blok `composeCompiler { featureFlags = setOf(ComposeFeatureFlag.StrongSkipping.disabled()) }` DIHAPUS (penyebab CI run 333); sebagai gantinya `kotlin { compilerOptions { freeCompilerArgs.addAll("-P", "plugin:androidx.compose.compiler.plugins.kotlin:featureFlag=-StrongSkipping") } }`. Efek yang dimaksud sama: strong skipping mati.
- Bukti di sandbox: kotlinc 2.4.21 (rilis GitHub) diunduh; jar `compose-compiler-plugin` memuat enum `FeatureFlag` (StrongSkipping, IntrinsicRemember, OptimizeNonSkippingGroups, PausableComposition), opsi CLI `featureFlag` dan bentuk disabled `-<nama>`. Kompilasi percobaan gagal di `VersionChecker` (butuh Compose Runtime di classpath, tak tersedia di sandbox), dan opsi dengan nama ngawur tidak menimbulkan galat CLI: percobaan TIDAK membuktikan opsi bekerja, hanya bahwa kompilator 2.4.21 masih membawa flag-nya.
- Tidak berubah: kode aplikasi, tes (237), workflow, AGP 9.2.0, Gradle 9.9.3, BOM 2026.12.00, Room 2.8.5, detekt 1.23.8, targetSdk 36.

NOT VERIFIED (hanya CI/HP): kompilasi penuh di Kotlin 2.4.21 (run 333 berhenti di skrip, jadi galat lain belum terlihat), KSP2 + Room 2.8.5, detekt typed, SpotBugs, R8 membaca metadata Kotlin 2.4 (hanya `build.yml`), serta apakah strong skipping benar-benar mati (tidak teramati dari laporan CI). Opsi `featureFlag` dihapus di Kotlin 2.5.0.
Harapan CI: semua exit 0, tes 237, ArchUnit 8/0, SpotBugs 0, detekt 0, detekt typed 0, lint 0 error + 1 warning (`OldTargetApi`), peringatan kompilator 1 (DSL `android`; `StrongSkipping` hilang). Bila merah: rollback dua berkas build ke Batch 1.0.96.

## [ROLLBACK] Kotlin 2.4.21 kembali ke 2.3.21 (CI run 333 merah) -- Batch 1.0.96 (2026-12-04)

Laporan user: `log_fail_v1_0_333-release-run333.zip` (build.yml rilis, commit 9dc204f = Batch 1.0.95) dan `SRT_waktu-rilis_run333.zip`. Sumber acuan: Sortify_v1_0_95.zip.

- Akar, dari `gradle-build-release.log`: build gagal 30 dtk di konfigurasi, `Script compilation error` di `app/build.gradle.kts` baris 162: `composeCompiler { featureFlags = setOf(ComposeFeatureFlag.StrongSkipping.disabled()) }` -> `'val StrongSkipping: ComposeFeatureFlag' is deprecated. This flag should be enabled by default and will be removed with Kotlin 2.5.0.` Di Kotlin 2.3.21 itu peringatan yang diterima; di 2.4.21 menjadi ERROR. Pengecekan Batch 1.0.95 hanya memastikan API masih ada, bukan LEVEL deprecation-nya.
- Mengapa rollback, bukan perbaikan maju: menghapus blok itu = strong skipping AKTIF = rekomposisi berubah, bertentangan dengan keputusan terkunci (aktif hanya atas permintaan eksplisit user + uji HP). Mempertahankan "mati" di 2.4 hanya lewat opsi kompilator manual yang belum terbukti dan hilang di Kotlin 2.5.0. Sesuai RESUME POINT Batch 1.0.95 ("bila merah rollback 1.0.95 saja").
- `build.gradle.kts` akar: plugin `kotlin.android`, `kotlin.plugin.compose`, `kotlin.plugin.serialization` 2.4.21 -> 2.3.21; KSP 2.3.11 -> 2.3.7.
- `app/build.gradle.kts`: `kotlinx-serialization-json` 1.13.0 -> 1.8.1 (dibangun Kotlin 2.4.10; tidak dipasangkan dengan kompilator 2.3.21).
- Isi sama dengan Batch 1.0.94 (memuat lint `ignoreTestSources`) untuk dua berkas itu. Kode aplikasi, tes, workflow, AGP 9.2.0, Gradle 9.9.3, BOM 2026.12.00, Room 2.8.5: tidak berubah.

NOT VERIFIED (hanya CI): hijaunya build setelah rollback (hanya `preflight_check.sh` dan perbandingan isi berkas dengan Batch 1.0.95 yang diperiksa di sandbox). Harapan: semua exit 0, tes 237, ArchUnit 8/0, SpotBugs 0, detekt 0, detekt typed 0, lint 0 error + 2 warning (`OldTargetApi`, `NewerVersionAvailable` serialization-json). Alur `android-artifact.yml` run 333 tidak dilampirkan, jadi tidak diketahui apakah ia gagal di titik yang sama (diduga ya, skripnya sama).
Maju lagi ke Kotlin 2.4: hanya setelah user memutuskan nasib strong skipping (lihat PROJECT_STATE, constraint Compose compiler).

## [TOOLCHAIN] Kotlin 2.4.21 + KSP 2.3.11 + serialization-json 1.13.0 (langkah 3) -- Batch 1.0.95 (2026-12-04)

Pilihan user: "Langkah 3: Kotlin 2.4.x + serialization-json 1.13.0". Dikerjakan SETELAH Batch 1.0.94 (lint); terapkan Batch 1.0.95 hanya bila CI 1.0.94 hijau.
Dicek di sumber luar (bukan di CI proyek): Kotlin 2.4.20 stabil 7 Sep 2026, 2.4.21 = perbaikan berikutnya; KSP 2.3.10 memperbaiki nama modul Kotlin 2.4.0 (jadi KSP 2.3.7 tak dipakai), 2.3.11 = rilis berikut; kotlinx-serialization-json 1.13.0 (10 Nov 2026) dibangun Kotlin 2.4.10; `ComposeFeatureFlag.StrongSkipping` masih ada (deprecated) di API terbaru.

- `build.gradle.kts` akar: plugin `kotlin.android`, `kotlin.plugin.compose`, `kotlin.plugin.serialization` 2.3.21 -> 2.4.21; KSP 2.3.7 -> 2.3.11.
- `app/build.gradle.kts`: `kotlinx-serialization-json` 1.8.1 -> 1.13.0 (menutup lint `NewerVersionAvailable`; lint diharapkan 0 error + 1 warning `OldTargetApi`).
- Tidak berubah: AGP 9.2.0, Gradle 9.9.3, Compose BOM 2026.12.00, Room 2.8.5, detekt 1.23.8, targetSdk 36, kode aplikasi.
- NOT VERIFIED (hanya CI): kompilasi penuh, KSP2 + Room 2.8.5 di Kotlin 2.4, detekt typed (false positive komunitas), SpotBugs, R8 membaca metadata Kotlin 2.4 (hanya `build.yml`), serialisasi JSON di device. Rollback: dua berkas build ke Batch 1.0.94 (Kotlin 2.3.21 + KSP 2.3.7 + serialization 1.8.1).

## [CI] Lint tidak menganalisis file tes -- Batch 1.0.94 (2026-12-04)

Pilihan user setelah laporan run 97 / `SRT_waktu-rilis_run331` (Batch 1.0.93, hijau): "Pangkas lint file tes".
Hasil Batch 1.0.93: Bootstrap wrapper HIT di kedua workflow (langkah tak muncul lagi; restore cache wrapper 1 dtk); job 5m10s -> 3m52s, Gradle 3m57s -> 2m48s, rilis 133 -> 94 dtk, R8 ~82 -> ~48 dtk.
Manfaat heap 6 GB TIDAK terbukti: hampir semua task ikut lebih cepat (SpotBugs 30 -> 20, ArchUnit 12 -> 9, tes 8 -> 5, yang tak memakai heap daemon), langkah jaringan malah lebih lambat (checkout 1 -> 6 dtk); R8 48 dtk setara run 95 di heap 3 GB (51 dtk). Heap 6 GB dibiarkan (tanpa OOM).

- `app/build.gradle.kts` blok `lint {}`: `ignoreTestSources = true`. Target: tiga task analisis file tes di `lintDebug` (`lintAnalyzeDebugUnitTest` ~15 dtk, `lintAnalyzeDebugAndroidTest`, dua `generate...LintModel`; total ~29 dtk di run 97). Perkiraan hemat ~25 dtk, NOT VERIFIED (bisa jadi task tetap ada tetapi lebih ringan).
- Konsekuensi (dokumentasi DSL lint): pemeriksaan khusus file tes hilang; pemakaian resource dari file tes tak dihitung. Dicek: 4 string yang dipakai tes (`*_notif_title`) juga dipakai di `src/main`; `src/androidTest` tidak ada. Harapan: lint tetap 0 error + 2 warning.
- Aplikasi tidak berubah. Rollback: hapus baris `ignoreTestSources` di Batch 1.0.93.

## [CI] Heap daemon Gradle 3 -> 6 GB (uji pemangkas R8) -- Batch 1.0.93 (2026-12-04)

Laporan CI run 96 (commit 24d61d9, Batch 1.0.92) dan `SRT_waktu-rilis_run330` HIJAU: semua exit Gradle 0, ArchUnit 8/0, SpotBugs 0, detekt 0, detekt typed 0, tes 237 LULUS, lint 0 error + 2 warning (`OldTargetApi`, serialization-json 1.13.0).
Waktu: job 5m10s, Gradle 3m57s (detekt+lint 2m42s, terbesar `lintAnalyzeDebug` ~64 dtk), cache HIT prefix 2177 MB; rilis 133 dtk, `minifyReleaseWithR8` ~82 dtk (62% jalur rilis; run 95: 51 dtk dari 98 dtk, run 94: 159 dtk).
Bootstrap wrapper masih 32 dtk (laporan) dan 24 dtk (rilis) = MISS yang DIHARAPKAN: run 96/330 adalah run pertama dengan cache wrapper (`build.yml` mencatat `Save wrapper cache` 1 dtk). HIT baru bisa diukur di run berikutnya.

- `gradle.properties`: `org.gradle.jvmargs` `-Xmx3072m` -> `-Xmx6144m`; `kotlin.daemon.jvmargs=-Xmx3072m` ditambahkan supaya daemon Kotlin tetap seperti sebelumnya (mewarisi nilai Gradle bila tak diisi). Satu variabel: heap daemon Gradle (R8 umumnya berjalan di sana; NOT VERIFIED di proyek ini).
- Aplikasi tidak berubah. Manfaat NOT VERIFIED: tak ada data GC, dan R8 bervariasi antar-run (51-82 dtk) tanpa perubahan sumber; bandingkan dengan beberapa run, bukan satu. Bila tak ada beda, hipotesis tekanan GC gugur dan pemangkas berikut = ikon (`material-icons-extended`, 31 ikon). Rollback: `gradle.properties` ke Batch 1.0.92.

## [CI] Cache hasil bootstrap wrapper -- Batch 1.0.92 (2026-12-04)

Keluhan user: job artifact CI naik ke ~5 menit. Laporan CI run 95 (Batch 1.0.91) HIJAU; Gradle justru 3m00 (run 94: 3m15). Penyebab kenaikan = langkah jaringan non-Gradle:
Bootstrap wrapper 36 dtk (run 93-94: 9-12), restore cache 13 dtk (7), install SDK 13 dtk (7). Jalur rilis: 98 dtk, R8 ~51 dtk (artifact `SRT_waktu-rilis_run329`).

- `build.yml` + `android-artifact.yml`: hasil bootstrap wrapper di-cache (`actions/cache` kunci `gradle-wrapper-9.9.3-v1`); langkah Bootstrap dilewati bila `gradlew` + jar + properties lengkap; disimpan sekali bila baru di-bootstrap.
- Aplikasi tidak berubah. Rollback: berkas workflow Batch 1.0.91.

## [CI] Pengukuran waktu jalur rilis + info runner -- Batch 1.0.91 (2026-12-04)

Laporan CI run 94 (Batch 1.0.90) HIJAU di jalur laporan: semua exit 0, 237 tes LULUS, detekt typed 0 temuan, lint 0 error + 2 warning. Langkah `Build signed release APK` 159 dtk (sebelumnya 180 dtk).
Job laporan tetap ~4 menit; keputusan pemangkas berikutnya butuh data per task jalur rilis (belum ada).

- `build.yml`: `assembleRelease` dialirkan lewat filter perl yang meneruskan keluaran ke konsol dan mencatat selisih waktu header task; langkah `Rakit rincian waktu rilis` + artifact `SRT_waktu-rilis_run<N>`. Status build tidak berubah (dibaca dari `PIPESTATUS[0]`).
- `build.yml` + `android-artifact.yml`: cetak jumlah vCPU dan RAM runner (`Runner:` di laporan).
- Aplikasi tidak berubah. Rollback: berkas workflow Batch 1.0.90.

## [TOOLCHAIN + CI] Kotlin 2.3.21 + KSP 2.3.7, lintVital rilis dimatikan -- Batch 1.0.90 (2026-12-04)

Laporan CI run 93 (Batch 1.0.89) HIJAU: semua exit Gradle 0, ArchUnit 8/0, SpotBugs 0, detekt 0, detekt typed 0, tes 237 LULUS, lint 0 error + 1 warning, peringatan kompilator 2.
Keluhan user: waktu build tetap ~4 menit walau cache HIT. Penyebab (dari laporan): cache hanya menghemat unduhan; kompilasi Kotlin + lint + R8 modul tunggal tetap penuh tiap push; overhead tetap ~55 dtk.

- `build.gradle.kts`: Kotlin + plugin Compose compiler + plugin serialization 2.2.21 -> 2.3.21; KSP 2.2.21-2.0.5 -> 2.3.7. Pra-uji kotlinc 2.2.21 vs 2.3.21 tanpa classpath Android: tak ada galat baru selain kaskade referensi pustaka (bukan pengganti build).
- `app/build.gradle.kts`: `lint { checkReleaseBuilds = false }` (lintVital tak lagi jalan di `assembleRelease`; lint penuh tetap di `android-artifact.yml`) + catatan risiko detekt typed di Kotlin 2.3.
- Risiko terbuka: false positive detekt typed, peringatan deprecated plugin `kotlin-android`, kecocokan KSP 2.3.7. Rollback: plugin Kotlin 2.2.21 + KSP 2.2.21-2.0.5; hapus blok `lint {}`.

## [LIBRARY] Compose BOM 2026.11.01 -> 2026.12.00 (langkah 1 kenaikan bertahap) -- Batch 1.0.89 (2026-12-03)

Laporan CI run 92 (commit 0b9209a = Batch 1.0.88) HIJAU: semua exit Gradle 0, ArchUnit 8/0, SpotBugs 0, detekt 0, detekt typed 0, tes 237 LULUS, lint 0 error + 3 warning, peringatan kompilator 2; plugin Kotlin ter-resolve, cache Gradle tersimpan (1367 MB), `build.yml` sukses dan merilis APK. Batch 1.0.88 VERIFIED CI.

Permintaan user: naikkan versi bertahap, kecuali targetSdk.

- `app/build.gradle.kts`: Compose BOM 2026.11.01 -> 2026.12.00 (versi yang disebut lint). Satu-satunya perubahan; navigation, lifecycle, activity-compose, compileSdk 37.1 tidak disentuh.
- Isi BOM 2026.12.00 NOT VERIFIED (pemetaan resmi tak ditemukan). Dugaan: Compose 1.13.x patch di compileSdk 37.1 yang sama (BOM hanya memuat rilis stabil; Compose 1.14 masih alpha per 18 Nov 2026). Bila `checkDebugAarMetadata` menolak karena compileSdk lebih tinggi, CI gagal cepat dan jelas (pola Batch 1.0.61).
- kotlinx-serialization-json TIDAK dinaikkan di langkah ini: 1.13.0 dibangun dengan Kotlin 2.4.10 (kompilator proyek 2.2.21 tak membaca metadata sejauh itu; keputusan yang sama dengan Batch 1.0.66). Jalur bertahap berikutnya: Kotlin 2.2.21 -> 2.3.x (bersama KSP, plugin Compose compiler, plugin serialization, uji detekt typed), lalu Kotlin 2.4.10 + serialization-json 1.13.0. 1.9.0 (dibangun Kotlin 2.2.0) cocok dengan 2.2.21 tetapi tidak menutup lint (lint menyebut 1.13.0), jadi tidak dikerjakan sendirian.
- targetSdk 36 SENGAJA tidak dinaikkan (perintah user); lint `OldTargetApi` diterima.

NOT VERIFIED: kompilasi dan lint terhadap BOM 2026.12.00, perilaku di HP. Harapan laporan CI: semua exit 0, 237 tes, ArchUnit 8/0, lint 0 error + 2 warning (`OldTargetApi`, serialization-json), peringatan kompilator 2. Rollback: BOM 2026.11.01.

## [CI] Mirror Maven Central Google didahulukan (plugin Kotlin tak ter-resolve di CI dingin) -- Batch 1.0.88 (2026-12-03)

Laporan user: "lagi dan lagi cache failed". Laporan CI run 91 (`android-artifact.yml`, commit 4e2fc07 = Batch 1.0.87): kelima invocation Gradle gagal identik, `Plugin [id: 'org.jetbrains.kotlin.android', version: '2.2.21'] was not found` di `build.gradle.kts` baris 1 (dicari di Google, MavenRepo, Gradle Central Plugin Repository); cache Gradle MISS 0 MB, simpan dilewati (< 200 MB). Cache BUKAN penyebab, melainkan gejala: cache tak pernah tersimpan karena run gagal, jadi tiap run dingin dan mengunduh penuh dari Maven Central, lalu gagal lagi (lingkaran). Retry + jeda Batch 1.0.87 tidak menolong.

- Penyebab sebenarnya NOT VERIFIED (log tak memuat status HTTP). Dugaan terkuat dari sumber luar (issue gradle/gradle 39756, laporan proyek lain, artikel DEV 11 Nov 2026): Maven Central membatasi IP runner GitHub (429/403); sejak Gradle 9.9.0 satu jawaban non-404 menghentikan pencarian dan tetap dilaporkan "not found". Sumber yang sama: retry dan cache tidak menyelesaikannya; mengurangi unduhan dari Maven Central yang menyelesaikannya.
- `settings.gradle.kts` (satu-satunya berkas yang berubah): mirror Maven Central milik Google (`https://maven-central.storage-download.googleapis.com/maven2/`) ditaruh sesudah `google()`. pluginManagement: google, mirror, Plugin Portal, Maven Central (terakhir). dependencyResolutionManagement: google, mirror, Maven Central (terakhir). Plugin Portal tidak diarahkan ke mirror.
- Batas jujur: mirror tanpa SLA dan terlambat sekitar 1 hari untuk artefak baru (cadangan Maven Central tetap ada); Portal masih bisa mengalihkan (303) artefak yang tak dimilikinya ke Maven Central, hanya bila mirror tak punya.
- Tanpa perubahan kode aplikasi, tes, atau workflow (retry Batch 1.0.87 dibiarkan).

NOT VERIFIED: apakah CI hijau dan cache tersimpan. Bila gagal lagi: kirim `gradle-plugin-probe.log` dari log_fail `build.yml` sebelum mengubah apa pun. Rollback: `settings.gradle.kts` ke Batch 1.0.87.

## [CI] Retry plugin Gradle tak ter-resolve diperkuat (jeda + probe HTTP) -- Batch 1.0.87 (2026-12-03)

Laporan user: `build.yml` run 324 gagal. Log: `Plugin [id: 'org.jetbrains.kotlin.android', version: '2.2.21'] was not found` di `build.gradle.kts` baris 1; percobaan 1 gagal 14 dtk, retry (modules-2 dibuang + `--refresh-dependencies`) gagal 7 dtk. Wrapper diunduh ulang di log = cache dingin (kunci cache baru Batch 1.0.86).

- Pola lama (run 255, 288): plugin sah dilaporkan tak ditemukan, pulih sendiri di run berikutnya. Retry lama berjalan beruntun tanpa jeda sehingga gangguan sesaat tak sempat reda; pesan Gradle tak memuat status HTTP, jadi penyebab selalu NOT VERIFIED.
- `build.yml` (langkah debug dan release): maksimal 3 percobaan, jeda 30 lalu 60 dtk (`RETRY_BASE_SECONDS`, default 30), percobaan ke-2/3 memakai `--refresh-dependencies --info`; sebelum tiap ulang, HTTP status POM penanda plugin (id/versi dibaca dari log gagal) di Google, Maven Central, dan Plugin Portal ditulis ke `gradle-plugin-probe.log`; log tiap percobaan gagal = `gradle-build-<varian>-attempt<N>.log`. Kegagalan lain tetap tanpa retry.
- Diuji dengan `gradlew` palsu: pulih di percobaan 3; selalu gagal = 3 percobaan lalu exit 1; galat kompilasi = 1 percobaan. actionlint bersih.
- Tak ada bukti perubahan cache Batch 1.0.86 menjadi penyebab (hanya membuat run ini dingin). Cache dingin + resolve plugin pernah terjadi sebelum batch itu (CHANGELOG Batch 1.0.18, run 255/288).
- 1 berkas CI (`build.yml`), kode aplikasi tak disentuh.

NOT VERIFIED: apakah jeda memulihkan; penyebab sebenarnya (baca `gradle-plugin-probe.log` bila gagal lagi). Rollback: `build.yml` ke Batch 1.0.86.

## [CI+UI] Pemantauan waktu kompilasi di laporan, cache Gradle diperbaiki, kartu Rule tak berpendar -- Batch 1.0.86 (2026-12-03)

Laporan user (CI run 89, Batch 1.0.85): anotasi "Basic caching failed to save entry" / "Unable to reserve cache ... another job may be creating this cache"; minta laporan memuat pemantauan waktu kompilasi. Nomor urut dan rule yang berpendar dinilai kurang sedap dipandang.

- Akar kegagalan cache (KOREKSI Batch 1.0.85): `cache-provider: basic` memakai strategi setup-java (kunci hash berkas `*.gradle*`, tanpa restore-keys, tak disimpan ulang bila kunci sama), BUKAN "simpan ulang tiap run" seperti ditulis 1.0.85. `build.yml` dan `android-artifact.yml` berbagi kunci dan jalan paralel: yang selesai belakangan gagal menyimpan, dan entri pemenang berisi dependensi workflow lain lalu membeku.
- Perbaikan di kedua workflow: `setup-gradle` hanya validasi wrapper (`cache-disabled: true`); `actions/cache/restore@v5` + `actions/cache/save@v5` dengan kunci per workflow + per commit dan `restore-keys` prefix; daemon dihentikan sebelum simpan; tidak disimpan bila `~/.gradle/caches` < 200 MB (heuristik tak lengkap), HIT persis, atau run dibatalkan.
- `android-artifact.yml`: laporan `laporan-untuk-claude.txt` punya bagian `WAKTU KOMPILASI & CACHE` + 1 baris ringkasan: status cache (HIT persis / HIT prefix / MISS dari output restore), ukuran cache sebelum/sesudah, detik tiap invocation Gradle, baris `BUILD` Gradle, jumlah task jalan/up-to-date/dari-cache, jumlah unduhan dependensi, status configuration cache, waktu sebelum task pertama, selisih waktu antar header `> Task` (PERKIRAAN lama task; paralel bisa menggeser), durasi per langkah workflow dari API Actions (izin `actions: read`), dan langkah `build.yml` commit yang sama (bisa belum selesai). Sumber hilang = `NOT VERIFIED`. Pewaktu: fungsi `timed_gradle` (log tetap utuh lewat `tee -p`, tanpa perl jatuh ke invocation polos).
- `build.yml`: ringkasan run memuat status cache, ukuran, dan detik build Gradle (artifact tetap satu: laporan).
- `ui/components/RuleCard.kt`: lencana prioritas = lekuk cekung netral (`depthInset` SMALL, 36dp, angka `onSurface`, tanpa tint hijau); saklar memakai aksen diredam `lerp(primary, surface, 0,25)` (kontras isi vs jalur >= 4,2:1 di 6 tema). Keadaan aktif dibawa saklar saja.
- Batas jujur: durasi langkah post tak ada di laporan; kompilasi android-artifact tetap penuh (`--no-build-cache`); cache mempercepat dependensi/transform, bukan kompilasi Kotlin. Run pertama MISS (kunci baru). Efek waktu dibaca dari laporan run ke-2.
- 3 berkas kode/CI (2 workflow + `RuleCard.kt`); tanpa tes baru (harapan CI 237).

NOT VERIFIED: hasil CI (cache, durasi, parser laporan di runner asli), tampilan kartu di HP. Rollback: `RuleCard.kt` dan 2 workflow ke Batch 1.0.85.

## [CI+UI] Cache Gradle persisten, build debug ganda dibuang; kartu Rule dirombak -- Batch 1.0.85 (2026-12-03)

Laporan user: menunggu ~5 menit untuk perbaikan kecil; layout kartu rule di Kelola Rule aneh dan kurang estetik. Dasar: CI run 88 (Batch 1.0.84) LULUS (tes 237, ArchUnit 8/0, SpotBugs 0, detekt 0, lint 0 error + 3 warning versi).

- Akar waktu tunggu, dari sumber workflow (durasi per langkah NOT VERIFIED: API GitHub kena rate limit di sandbox): (1) `build.yml` mengompilasi DUA kali, `assembleDebug` lalu `assembleRelease` (varian terpisah: KSP + Kotlin + resource dikerjakan dua kali), padahal varian debug sudah diperiksa `android-artifact.yml` di tiap push; (2) `cache: 'gradle'` milik setup-java hanya MENYIMPAN cache saat hash berkas Gradle berubah, jadi build-cache membeku di run pertama.
- `build.yml`: pemeriksaan + dekode secret keystore dipindah ke sebelum build; `assembleDebug` kini hanya jalan bila secret TIDAK lengkap (cadangan); retry "plugin tak ter-resolve" (Batch 1.0.18) dipindah ke langkah release (log percobaan pertama `gradle-build-release-attempt1.log`); step log gagal debug hanya bila step debug yang gagal.
- `build.yml` + `android-artifact.yml`: `setup-java cache: gradle` diganti `gradle/actions/setup-gradle@v6`, `cache-provider: basic` (open-source di atas actions/cache; BUKAN penyedia `enhanced` yang berlisensi Terms of Use Gradle), ditaruh sebelum bootstrap wrapper. Cache Gradle User Home kini disimpan ulang di tiap run main. Semua invocation `android-artifact.yml` tetap `--no-build-cache` (peringatan kompilator harus tercetak).
- Batas jujur: modul tunggal, jadi kompilasi Kotlin/KSP/R8 tetap penuh bila sumber berubah; cache hanya mempercepat dependensi/transform/tugas yang inputnya sama. Penghematan utama = build debug ganda dibuang. Run PERTAMA setelah batch ini dingin (cache baru dibangun, kunci berbeda dari cache lama): bandingkan durasi mulai run kedua.
- `ui/components/RuleCard.kt` (satu-satunya berkas UI): kartu dua zona. Kepala = lencana bulat nomor prioritas | nama folder + pola dalam chip monospace | saklar aktif di kanan atas (dulu di baris bawah, terpisah dari nama). Di bawah garis tipis: bilah aksi, naik/turun di kiri, ubah/hapus di kanan. Rule nonaktif sedikit redup (alpha 0,72); panah naik/turun yang tak bisa dipakai diredupkan (alpha 0,38). Label "PRIORITAS #n" dipertahankan sebagai deskripsi TalkBack lencana. Hitbox semua kontrol tetap minimum 48dp. Padding vertikal ganda 4dp dibuang (jarak antarkartu ~20dp -> 12dp; cukup untuk sorot kedalaman 8dp): lebih banyak kartu muat di layar. Tanpa perubahan logika, string, atau kontrak.
- 3 berkas kode/CI (2 workflow + `RuleCard.kt`), tanpa tes baru (harapan CI 237).

NOT VERIFIED: durasi CI, cache hit, tampilan kartu di HP (6 tema) dan kontras teks redup. Rollback: `RuleCard.kt` ke Batch 1.0.84; workflow: kembalikan `cache: 'gradle'` di setup-java, hapus langkah setup-gradle, kembalikan blok "Build debug APK" tanpa `if` di atas langkah secret.

## [FIX] Back: easing komit (jalur yang benar-benar dipakai) -- Batch 1.0.84 (2026-12-03)

Laporan user (video baru, build 1.0.83): gestur back masih perlu dihaluskan. Koreksi atas Batch 1.0.82.

- Akar, dari video (offset layar diukur per frame) + sumber NavHost androidx (`NavHostEventHandler`, `NavHost`): layar tetap diam (offset 0) selama jari bergeser >20% lebar layar dan indikator back sistem tampil, lalu meluncur saat jari dilepas. Spec predictive (`predictivePop*`) hanya dipakai selama sistem mengirim progres sapuan; saat gestur selesai (atau progres tidak pernah dikirim) `onBackCompleted` -> `popBackStack` dan animasi berjalan dari awal dengan spec POP (`popEnter`/`popExit`).
- Batch 1.0.82 hanya mengubah spec predictive: tidak terasa di HP ini. Pernyataan 1.0.82 bahwa komit "linier" juga keliru (spec pop sudah `FastOutSlowIn`, awal lambat = layar "menempel" sesaat setelah jari dilepas).
- `MainActivity.kt`: `popEnterTransition` / `popExitTransition` (tombol back + gestur yang dilepas) `FastOutSlowInEasing` -> `NAV_POP_COMMIT_EASING` = CubicBezier(0,05/0,7/0,1/1) (decelerate Material: bergerak seketika, melambat halus). Durasi tetap 320 ms. `NAV_POP_GESTURE_EASING` (predictive) tidak berubah dan hanya berlaku bila sistem mengirim progres.
- 1 berkas kode, tanpa tes baru (harapan CI 237).

NOT VERIFIED (hanya device): kemulusan di HP; penyebab sistem tidak mengirim progres (setelan/OEM vs aplikasi) tetap belum terbukti. Cek tanpa kode: bila Opsi Pengembang punya "Predictive back animations", aktifkan lalu coba gestur; bila layar jadi ikut jari, penyebabnya setelan sistem. Rollback: 1 berkas ke Batch 1.0.83.

## [UI] Kelola Rule: cari di atas, aksi satu baris; Riwayat: hierarki warna -- Batch 1.0.83 (2026-12-03)

Lanjutan hierarki UI setelah Batch 1.0.82 (CI run86 LULUS: tes 237, ArchUnit 8/0, SpotBugs 0, detekt 0, lint 0 error + 3 warning versi/toolchain yang ditunda).

- `RuleListScreen.kt`: kolom cari (tugas utama) dipindah tepat di bawah petunjuk prioritas; dua aksi pemulihan rule (jarang dipakai) satu baris di bawahnya dengan lebar sama (`weight(1f)`). Dulu "Pilih folder lain" terpotong jadi dua baris dan aksi pemulihan menekan kolom cari ke bawah (video user).
- `strings.xml`: `recovery_scan_button` "Cari rule di Documents" -> "Cari di Documents" (agar dua tombol muat satu baris di layar 360dp).
- `ActivityLogScreen.kt`: baris pemindahan file (SUCCESS + "->", sudah berstempel SORTED) kini bertinta netral `onSurface`; warna level hanya untuk ringkasan scan, peringatan, galat. Dulu semua baris hijau tebal sehingga ringkasan scan tidak menonjol. Logika data/filter/stempel tidak berubah.
- 3 berkas kode, tanpa tes baru (harapan CI 237). Transisi/animasi TIDAK disentuh.

NOT VERIFIED (hanya CI/device): kompilasi (kotlinc 2.2.21 parse: tidak ada galat sintaks baru, hanya referensi pustaka), tampilan di 6 tema, kontras teks netral di tema terang/gelap. Rollback: 3 berkas ke Batch 1.0.82.

## [UI + FIX] Kartu update terlihat, Pengaturan paling atas, back lebih halus -- Batch 1.0.82 (2026-12-03)

Laporan user (video layar + Sortify_v1_0_81): hierarki UI masih kurang mudah (kartu update terlalu tersembunyi) dan geseran layar setelah back terasa kaku.

- Akar kartu update, dari video + sumber: kartu "Pembaruan Aplikasi" ada di dasar Pengaturan (kelompok Bantuan), di bawah kolom token GitHub; pengecekan hanya manual.
- `MainViewModel.kt`: `availableUpdate` BARU + `checkForUpdateSilently()` (satu cek senyap per proses dari `init`, satu GET ke GitHub Releases). Hanya hasil "ada update" yang tampil (juga mengisi `updateCheckState` bila kosong supaya tombol Unduh langsung ada); "sudah terbaru"/galat dibuang. Cek manual juga mengisi `availableUpdate`.
- `HomeScreen.kt`: baris judul = `Row`; kartu kecil "Update vX" (pil `primary`, tanpa shadow/blur) di kanan HANYA bila ada rilis baru, membuka Pengaturan. Tinggi baris tidak bertambah (32dp < tinggi judul), jadi Beranda tetap muat satu layar.
- `SettingsScreen.kt`: kartu Pembaruan pindah ke kelompok pertama "Pembaruan" (dulu paling bawah); tombol cek/hasil/unduh di atas, token GitHub (opsional) dilipat lewat "Opsi lanjutan: token GitHub". Kelompok Bantuan kini hanya Panduan. Semua callback tidak berubah.
- `strings.xml`: +`settings_group_update`, +`settings_update_token_toggle`, +`home_update_chip_fmt`; `settings_group_help` = "Bantuan".
- Akar back kaku, dari video (offset layar diukur per frame): layar diam (offset 0) selama indikator back sistem ditarik, lalu meluncur LINIER 260 ms ke kanan. `MainActivity.kt`: easing gestur `LinearEasing` -> `NAV_POP_GESTURE_EASING` (CubicBezier 0,35/0,25/0,25/1: landai di awal, melambat sampai berhenti), `NAV_POP_MS` 260 -> 320 (tombol back tetap `FastOutSlowInEasing`). Penyebab layar tidak ikut jari BELUM terbukti (sistem/OEM tidak mengirim progres, atau tidak diterapkan).
- 5 berkas kode (`MainActivity.kt`, `MainViewModel.kt`, `HomeScreen.kt`, `SettingsScreen.kt`, `strings.xml`), tanpa tes baru (harapan CI 237).

NOT VERIFIED (hanya CI/device): kompilasi (sandbox tanpa Gradle/SDK; `preflight_check.sh` hijau, kotlinc 2.2.21 parse: error non-referensi identik dengan baseline di 4 berkas Kotlin), kemulusan back di HP, cek senyap di jaringan nyata, tampilan kartu update di 6 tema. Dugaan hitch frame pertama (latar `PopSheet` dirender saat gestur mulai) tetap tidak terbukti dan tidak diubah.
Rollback: 5 berkas ke Batch 1.0.81.

## [FIX + UI] Back selalu ke kanan, fix lint run 84, hierarki UI -- Batch 1.0.81 (2026-12-03)

Laporan user: gestur back saling lawan arah (kenapa tidak geser ke kanan semua), dan minta hierarki UI dirombak agar profesional dan ramah pengguna. Laporan CI run 84 membawa 2 error lint dari Batch 1.0.80.

- Akar arah back (`MainActivity.kt`): `predictivePopEnter/ExitTransition` membalik arah menurut `swipeEdge` (sapuan dari tepi kanan = layar keluar ke kiri, tepi kiri = ke kanan). Kini `swipeEdge` diabaikan: tombol back, sapuan tepi kiri, dan sapuan tepi kanan SAMA-SAMA menggeser layar keluar ke kanan, layar tujuan masuk paralaks dari kiri. Konstanta `NAV_SWIPE_EDGE_RIGHT` dihapus.
- Fix lint run 84 (`MainActivity.kt`, `PopSheet`): `navController.currentBackStack.value` (RestrictedApi + StateFlowValueCalledInComposition) diganti `entry != navController.previousBackStackEntry`. `previousBackStackEntry` publik (diverifikasi dari sumber androidx-main). Semantik tetap: layar yang keluar karena maju selalu persis entri sebelum teratas; keluar karena back = teratas (gestur berjalan) atau sudah tidak ada di back stack (setelah pop).
- `VaultTopBar.kt`: judul layar dalam memakai `titleLarge` huruf biasa, satu baris + elipsis (dulu `titleMedium` HURUF KAPITAL).
- `SectionHeader.kt`: `SectionLabel` BARU (label kelompok aksen `primary`, `heading()` untuk TalkBack).
- `HomeScreen.kt`: hierarki 3 tingkat. Kartu ringkasan = 3 angka besar sejajar (rule aktif, file minggu ini, file bulan ini) + 1 baris status Auto-Sort (ikon aksen saat aktif, netral saat nonaktif; menggantikan 4 baris ikon+label+nilai dengan ikon History ganda); CTA "Scan Sekarang" kini berikon; menu dipecah 2 kartu: fitur utama (Rule, Riwayat & Undo, Statistik) berwarna, sistem/bantuan (Pengaturan, Panduan, Diagnostik) netral. Diagnostik tidak lagi merah (merah dicadangkan untuk bahaya/galat). Anggaran tinggi PERKIRAAN ~10dp lebih pendek dari 1.0.79 (belum diukur di HP).
- `SettingsScreen.kt`: 5 kelompok berlabel (Otomatisasi, Pemindahan File, Cadangan & Pemulihan, Lanjutan, Bantuan & Pembaruan), tiap kontrol lepas dibungkus kartu; Panduan pindah dari tombol paling atas menjadi baris di kelompok Bantuan. Semua kontrol dan callback tidak berubah. Helper privat `SettingsGroup`.
- `strings.xml`: +5 label kelompok; judul "Kecepatan Scan" dan "Shizuku" tanpa "(Lanjutan)"; teks status Beranda ("Auto-Sort aktif · tiap N menit" / "Auto-Sort nonaktif"); label angka "File minggu ini/bulan ini"; kunci tak terpakai dihapus (`settings_open_guide`, `home_stat_autoscan`, `home_stat_sorted_value_fmt`) agar lint `UnusedResources` tidak bertambah.
- Verifikasi: kotlinc 2.2.21 parse 5 berkas = 0 error sintaks; `scripts/preflight_check.sh` hijau. Gradle, lint, tes, dan tampilan di HP NOT VERIFIED.

## [FIX UI] Gestur back geser ala iOS, bukan fade -- Batch 1.0.80 (2026-12-02)

Laporan user: transisi sudah bagus ala iOS, tetapi gestur back malah fade yang aneh.

- Akar, dari sumber + NavHost androidx-main: Batch 1.0.69 menjadikan back (tombol dan predictive back) fade-through berurutan (layar keluar memudar 70 ms, layar tujuan memudar masuk 150 ms tertunda). Saat gestur progres sapuan menyapu timeline itu: layar keluar sudah lenyap pada ~1/3 sapuan, layar kosong, baru layar tujuan muncul memudar. Fade-through dulu dipilih karena layar Cosmic Orange/Midnight Forest transparan (latar digambar sekali di root), sehingga geseran biasa menumpuk isi dua layar.
- `MainActivity.kt`, transisi: `popEnter/popExit` + `predictivePopEnter/predictivePopExit` = geser 260 ms tanpa fade dan tanpa scale. Layar keluar bergeser penuh ke tepi (`slideOutHorizontally { it }`), layar tujuan paralaks dari -1/4 lebar. Gestur memakai `LinearEasing` (posisi layar mengikuti jari), tombol back `FastOutSlowInEasing`; arah mengikuti sisi sapuan (tepi kanan -> ke kiri). Konstanta `NAV_POP_OUT_MS`/`NAV_POP_IN_MS`/`NAV_POP_TOTAL_MS` diganti `NAV_POP_MS` + `NAV_POP_PARALLAX_DIVISOR`. Navigasi MAJU tidak diubah.
- `MainActivity.kt`, `vaultComposable` + `PopSheet` (BARU, privat): semua 10 tujuan NavHost kini lewat pembungkus ini. Layar yang sedang keluar karena back (state keluar DAN teratas di `currentBackStack` saat gestur, atau sudah tidak ada di back stack setelah pop) menggambar `cosmicBackdrop()`/`forestBackdrop()` sendiri di bawah isinya, jadi opak saat bergeser dan teks layar tujuan di baliknya tidak tembus. Hanya untuk dua tema berlatar transparan; tema lain sudah opak lewat `Scaffold`. Layar yang keluar karena navigasi maju masih ada di back stack dan bukan yang teratas, jadi tidak terkena. Biaya: satu layer offscreen tambahan hanya selama layar keluar karena back.
- Dari sumber NavHost: back prediktif memakai `SeekableTransitionState.seekTo(progress, entriPrevious)` dan back stack baru dipop saat commit; layar tujuan ber-zIndex satu tingkat di bawah layar keluar, jadi layar keluar selalu di atas.
- 1 berkas kode, tanpa tes baru (harapan CI tetap 237). `FILE_MANIFEST.txt` diregenerasi dari isi disk (daftar lama kurang 32 berkas; daftar berkas ZIP tidak berubah dari Batch 1.0.79).

NOT VERIFIED (hanya CI/device): kompilasi (sandbox tanpa Gradle/SDK; hanya `preflight_check.sh` dan parse sintaks kotlinc 2.2.21 yang lolos), kemulusan frame pertama gestur (layer latar baru dirender saat gestur mulai), kecocokan easing saat gestur di-commit, tampilan di Midnight Forest dan Cosmic Orange. Cek di HP: sapuan back dari tepi kiri dan kanan, batalkan sapuan di tengah, tombol back, navigasi maju tetap seperti sebelumnya.
Rollback: `MainActivity.kt` ke Batch 1.0.79.

## [FIX UI] Beranda muat satu layar lagi + lekuk baris menu tampak pada ketukan biasa -- Batch 1.0.79 (2026-12-02)

Laporan user (screenshot Beranda): (1) dulu tab Beranda muat satu layar, kini menu Diagnostik baru terjangkau setelah menggulir sedikit; (2) efek sumur/lekuk pada kartu hanya tampak saat ditekan-tahan, pada ketukan biasa tidak terlihat.

- Akar (1), dari sumber + ukuran screenshot: Batch 1.0.70 menambah padding vertikal 4dp di sekeliling tiap `VaultCard` (Beranda punya 2 kartu = +16dp) sementara jarak antar-elemen `Column` tetap 16dp. Total tinggi Beranda ~885dp vs area tampil ~877dp (layar 2576 px, kerapatan ~2,75) -> melewati layar ~8dp. `HomeScreen.kt`: jarak antar-elemen 16 -> 12dp (+4dp padding kartu = jarak tampak antar-kartu TETAP 16dp, sama dgn sebelum 1.0.70), padding bawah 16 -> 12dp (+4dp kartu terakhir = 16dp tampak). Celah judul -> subjudul -> tab menyempit 16 -> 12dp. Hemat 24dp -> total ~861dp (sisa ~16dp). `verticalScroll` TETAP ada (layar pendek/font besar).
- Akar (2), dari sumber androidx + `Depth.kt`: `GroupedListRow` memakai status tekan `clickable` (`collectIsPressedAsState`). Di dalam kontainer gulir (`verticalScroll`), `clickable` menunda sinyal tekan sampai jari dilepas, jadi pada ketukan biasa lekuk digambar < 1 frame lalu layar berpindah; hanya tekan-tahan yang tampak. Kontrol lain (CTA Scan, saklar, chip) sudah memakai mesin tekan langsung `DepthPressState` (sentuhan dibaca di pass Initial + tahan minimal 150 md untuk ketukan berhasil); baris menu belum.
- `Depth.kt`: `Modifier.depthInsetOnPress(spec, shape, depth, pressed)` BARU (internal): bitmap lekuk + kunci bake SAMA dengan `depthInset`, digambar dengan alfa = progres tekan, dibaca saat menggambar (tanpa rekomposisi per frame). `depthInset` TIDAK diubah.
- `GroupedListRow.kt`: `rememberDepthPress` + `depthPressInput` + `depthInsetOnPress`; isi turun hingga 1dp lewat `graphicsLayer` (fase gambar), menggantikan `offset` + `collectIsPressedAsState`. Tampilan penuh-tekan identik versi sebelumnya; yang berubah hanya pemicunya (ketukan biasa kini muncul ~40 md naik, tahan sampai 150 md dari sentuhan, lalu memudar 170 md).
- 3 berkas kode, tanpa tes baru (harapan CI tetap 237). Kerapatan 2,75 dan inset navigasi gestur ~24dp adalah PERKIRAAN dari screenshot, bukan ukuran perangkat.

NOT VERIFIED (hanya CI/device): kompilasi penuh (sandbox: kotlinc 2.2.21 parse 0 error sintaks di 3 berkas; selisih error vs baseline hanya referensi pustaka tanpa classpath), Beranda tanpa gulir di HP user, lekuk terlihat pada ketukan biasa di 6 tema, tinggi Beranda di font besar. Rollback: 3 berkas ke Batch 1.0.78.

## [UI] Midnight Forest: netral dan latar ke navy-ultramarine, hijau tidak lagi dominan -- Batch 1.0.78 (2026-12-02)

Laporan user: "hijau terlalu dominan" (setelah Batch 1.0.77). Akar: yang berubah di 1.0.77 hanya aksen; netral permukaan, teks, outline, latar, glow, dan badan kedalaman kartu masih hijau-hitam.

- `ForestTokens.kt`: base 0xFF07100E -> 0xFF060A18; permukaan Lowest/Low/Container/High/Highest -> 0xFF04070F / 0xFF0A1020 / 0xFF111A30 / 0xFF18243F / 0xFF202F52; teks 0xFFEAF0FA (utama) dan 0xFFC2CDE4 (sekunder); outline 0xFF8392B8, variant 0xFF2E3A5C. Latar: langit 0xFF0A1638, tanah 0xFF03060F, pinus tengah 0xFF122E4C, pinus dekat 0xFF03060E, bulan/bintang/rim keperakan kebiruan, glow canopy 0xFF3A56F0 (ultramarine), kilau kartu 0xFF9DB2FF. Hijau tetap: primary zamrud, sulur + pinus mini kartu, rim zamrud, aquamarine.
- `Depth.kt`: `ForestDepth` badan 0xFF1C2A4A / 0xFF0F1730, sumur 0xFF070C1A / 0xFF17213A, sorot 0xFFBCCBFF. `InsetWellTokens.kt`: hanya komentar kontras.
- Kontras dihitung ulang (KDoc diperbarui): teks sekunder 12,61:1 .. 8,27:1; worst-case kilau kartu 6,67:1, daun 6,27:1, alas terang 5,70:1, bulan 5,70:1, kabut 5,30:1. Alpha, ornamen, anggaran GPU tidak berubah.
- Tes +2 (`ForestPaletteContrastTest`, harapan 237): teks/outline di semua permukaan, netral condong biru (biru > hijau).

NOT VERIFIED: kompilasi penuh dan 237 tes (CI), tampilan di HP (keseimbangan hijau/ultramarine, apakah terlalu biru). Rollback: Batch 1.0.77.

## [UI] Aksen Midnight Forest: hijau zamrud berpadu ultramarine -- Batch 1.0.77 (2026-12-02)

Permintaan user: rombak aksen warna Midnight Forest jadi hijau zamrud berpadu ultramarine.

- `ForestTokens.kt`: primary pakis 0xFF7ED9A0 -> zamrud 0xFF3DDC97 (onPrimary 0xFF03281A, container 0xFF10523A / 0xFFC2F5DC); secondary biru bulan pucat -> ultramarine 0xFF8BA0FF (onSecondary 0xFF0B1A5E, container 0xFF1F2F8A / 0xFFDCE3FF); slot Pengaturan foxglove ungu -> aquamarine 0xFF5AE0D0 (container 0xFF0F4A52). Tertiary kunang-kunang kuning tetap (peringatan).
- Latar: `ForestSkyTop` 0xFF0A1432 (navy-ultramarine), `RidgeFar` 0xFF27496B, `MistColor` 0xFFA8C8E0 (keduanya luminans lebih rendah dari sebelumnya: kontras teks sekunder tidak turun), rim kartu zamrud -> ultramarine (stop 0,50 alpha 0,20 -> 0,34).
- `Theme.kt`: hanya penyesuaian nama konstanta. Neutral permukaan, semua alpha ornamen, anggaran GPU, dan tes lama tidak berubah.
- Tes +3 (`ForestPaletteContrastTest`, harapan 235): teks/ikon aksen >= 4,5:1 di permukaan terterang, teks di atas isian aksen >= 4,5:1, primary dominan hijau dan secondary dominan biru.

NOT VERIFIED: kompilasi penuh dan 235 tes (CI), tampilan di HP (apakah ultramarine terlalu pucat/gelap di layar nyata). Rollback: Batch 1.0.76.

## [FITUR+FIX] Tab Pemulihan terpisah dari Log, indikator izin Shizuku (dumpsys dihapus), SpotBugs snapshot() -- Batch 1.0.76 (2026-12-02)

Permintaan user: (1) pisahkan riwayat pesan pemulihan rule dari tab Log sortir file; (2) tidak butuh log `diag_perm`, hanya indikator izin Shizuku diberikan/tidak; (3) bereskan temuan SpotBugs. Laporan CI run 79 (Batch 1.0.75): semua exit 0, 222 tes, ArchUnit 8/0, SpotBugs 3, lint 3 warning.

- Log: `ActivityLogRepository.addRecovery` (id diawali `rec-`, tabel + batas 500 sama) dipakai 10 titik pemulihan/impor (`MainViewModel` 9, `FileSorter.applyVaultRestore` 1). `ActivityLogEntry.isRecovery` = awalan id ATAU awalan pesan lama (daftar tertutup, untuk baris sebelum batch ini). Skema Room tidak berubah; klasifikasi ikut terbawa di cadangan vault SAF. `ActivityLogScreen`: segmen ketiga "Pemulihan" (daftar dipindah ke `LogEntryList`, dipakai tab Log dan Pemulihan); tombol salin menyalin tab yang terbuka; "Undo Pemindahan" -> "Undo" supaya 3 segmen muat. Pesan ekspor rule tetap di Log.
- Shizuku: dihapus `collectPermissionDump` (AIDL, `FileOpsUserService`), `DiagnosticCaptureStore.capturePermissions`/`Kind`, kartu dumpsys, 4 string dumpsys + 3 string tak terpakai. User-service versi 5 -> 6. Kartu status menampilkan "Izin Shizuku: Diberikan / Belum diberikan / Tidak diketahui" (`ShizukuManager.Status.permissionGranted`); status disegarkan saat halaman dibuka. File `diag_perm_*.txt` lama tidak dihapus.
- SpotBugs: `SettingsRepository.snapshot()` membaca dua enum ke variabel lokal sebelum `.name` (NP_NULL baris 340/342); temuan `ShizukuScreen.kt:82` hilang bersama lambda dumpsys. Bentuk lama direproduksi dan perbaikan diuji di SpotBugs 4.8.6 lokal (repro kecil, bukan build penuh).
- Tes +10 (harapan 232). NOT VERIFIED: kompilasi penuh, tes, SpotBugs di CI, perilaku tab/indikator di HP. Rollback: Batch 1.0.75.

## [FITUR] Cadangan JSON memuat SELURUH pengaturan (tema, Auto-Sort, Shizuku, interval, konflik, konkurensi) -- Batch 1.0.75 (2026-12-02)

Laporan user: setelah data aplikasi hilang, pengaturan kembali default (tujuan jatuh ke Download/PromptVault) dan backup JSON hanya memulihkan rule. Hasil pemeriksaan sumber (bukan asumsi): ekspor manual (`RuleConfigFile.Envelope`) hanya rule; cadangan vault SAF (`.promptvault_config_backup.json`) rule + 200 log + 200 riwayat + 3 pengaturan; `BackupManager` rule/log/riwayat; tema, Auto-Sort, toggle + path Shizuku tidak tercadang di mana pun. Penyebab reset itu sendiri belum terbukti (R8 tidak mengubah kunci DataStore; reset khas = data aplikasi terhapus).

- `data/SettingsRepository.kt`: `SettingsSnapshot` (7 field, semua nullable) + `snapshot()` + `applySnapshot()` lewat setter bervalidasi yang sudah ada; nilai tidak valid (opsi tema/strategi yang sudah dihapus, angka di luar daftar) dilewati; path Shizuku ditulis sebelum toggle.
- `util/RuleConfigFile.kt`: `Envelope.settings` opsional (skema tetap 1, aditif); `parseSettingsText/Element`, `readSettingsFromUri`. File lama tanpa `settings` tidak mengubah pengaturan.
- `util/VaultConfigBackup.kt` + `util/FileSorter.kt`: cadangan vault SAF memuat juga `themeStyle` dan `autoSortEnabled` (nullable, cadangan lama tetap terbaca). Shizuku tidak ikut di jalur SAF (mode eksklusif).
- `ui/MainViewModel.kt`: ekspor menyertakan `snapshot()`; impor file/tempel menerapkan pengaturan, menyelaraskan WorkManager (`WorkScheduler.syncFromSavedSettings`), dan mencatat 1 baris INFO di Log Aktivitas; restore vault SAF juga menyelaraskan scheduler.
- SENGAJA tidak dicadangkan: token GitHub (rahasia), URI folder SAF (izin dicabut Android saat uninstall), ringkasan widget + cache SAF, penanda onboarding/izin notifikasi.
- Tes +5 (`RuleConfigFileTest` 3, `VaultConfigBackupTest` 2); harapan 222.

NOT VERIFIED (hanya CI/HP): kompilasi, 222 tes, perilaku impor di HP, mode Shizuku setelah restore (izin Shizuku harus diberikan ulang). Rollback: 5 berkas kode ke Batch 1.0.74; file ekspor baru tetap terbaca versi lama (kunci `settings` diabaikan).

## [FITUR+FIX] Halaman Shizuku terpisah (izin, path direktori, dumpsys); Mode Shizuku tanpa path = sortir langsung -- Batch 1.0.74 (2026-12-02)

Laporan user (uji HP setelah R8 Batch 1.0.73): sortir yang dulu langsung kini minta path folder penyimpanan manual karena izin Shizuku aktif; minta halaman Shizuku khusus path direktori dan perizinan dumpsys. Laporan CI run 77 (commit 1e530b5 = Batch 1.0.73, sisi debug): hijau (tes 217, ArchUnit 8/0, SpotBugs 0, detekt 0, lint 0 error / 2 warning).

Akar masalah dari sumber (bukan asumsi): (a) path hanya diwajibkan lewat cabang `FileSorter.scanAndSort` -> `getUseShizuku()` = true -> `scanAndSortViaShizuku`, yang menolak scan bila path kosong; (b) tidak ada kode yang menyalakan toggle saat izin diberikan: satu-satunya penulis `use_shizuku` = toggle di kartu "Mode Shizuku" yang SATU KARTU dengan tombol "Minta Izin Shizuku" (Diagnostik juga mengarahkan user ke kartu itu untuk memberi izin); (c) R8 tidak menyentuh nilai DataStore (kunci string, `data.**` di-keep): sebab R8 -> regresi TIDAK terbukti dari sumber; penyebab pasti di HP NOT VERIFIED (dugaan: toggle sempat ON dari uji sebelumnya).

- Halaman baru `ShizukuScreen` (rute `shizuku`, dari Pengaturan > "Buka Halaman Shizuku"): kartu (1) status + izin (berdiri sendiri, tidak mengubah mode sortir), (2) toggle + path direktori tujuan, (3) "Kumpulkan Perizinan (dumpsys)". Kartu Mode Shizuku lama di Pengaturan diganti kartu tautan.
- `FileSorter.scanAndSort`: jalur Shizuku hanya bila toggle ON DAN path tersimpan tak kosong. Toggle ON + path kosong = sortir langsung ke tujuan biasa (analog SAF NotConfigured). Path terisi tapi folder tidak ada tetap menghentikan scan; root tidak dibuat otomatis (aturan 2026-08-17 tidak berubah). Teks pesan di Log dan string layar diarahkan ke "Pengaturan > Shizuku".
- Dumpsys kembali (dihapus dari Diagnostik di 1.0.41 atas permintaan satu tombol; kini di halaman Shizuku): kontrak IPC `collectPermissionDump(packageName)` (ditaruh paling akhir), service menjalankan `dumpsys package <paket>` lalu `cmd appops get <paket>` (baca-saja, hardcode, nama paket divalidasi regex, timeout 10 detik per perintah, total maks ~520 KB di bawah buffer Binder). `DiagnosticCaptureStore.capturePermissions` menyimpan `diag_perm_*.txt` (folder + FIFO 50 sama dengan logcat). User-service Shizuku versi 4 -> 5. Diagnostik tetap SATU tombol logcat.
- Berubah (8 berkas kode + `strings.xml`; pembenaran >5 berkas: kontrak AIDL berubah): `IFileOpsService.aidl`, `FileOpsUserService.kt`, `ShizukuManager.kt`, `DiagnosticCaptureStore.kt`, `FileSorter.kt`, `ShizukuScreen.kt` (BARU), `SettingsScreen.kt`, `MainActivity.kt`. Konstanta rute di `ShizukuScreen.kt` (bukan `Routes`) demi batas 8 berkas. Tanpa tes baru (batas 8 berkas).

Terverifikasi: kotlinc 2.1.20 0 parse error di 7 berkas; selisih error vs baseline hanya referensi pustaka (tanpa classpath Android); `strings.xml` valid XML. NOT VERIFIED: build penuh (CI), perilaku di HP, `dumpsys`/`cmd appops` lewat Shizuku di Android 12+, R8 release (`minifyReleaseWithR8` hanya di build.yml).
Rollback: 8 berkas kode di atas + `strings.xml` ke Batch 1.0.73.

## [BUILD] R8 minify + shrinkResources release AKTIF -- Batch 1.0.73 (2026-12-02)

Permintaan user: "Aktifkan R8/shrinking. Tapi jangan sampai merusak logika!!". Laporan CI run 76 (commit 88663b5 = Batch 1.0.72) TIDAK dapat dipakai: semua tugas gagal saat konfigurasi karena Maven Central membalas 429 (Too Many Requests) pada `kotlin-stdlib:2.4.21` (infrastruktur, bukan kode); filter SpotBugs 1.0.72 tetap NOT VERIFIED.

- `app/build.gradle.kts`: buildType `release` `isMinifyEnabled = true` dan `isShrinkResources = true` (komentar rollback 2026-08-27 diganti). `debug` tetap tanpa minify. Menutup lint `NotShrinkingResources`.
- `app/proguard-rules.pro`: + `-dontobfuscate` (shrink + optimize jalan, NAMA tidak berubah: enum disimpan per nama, nama worker tersimpan di WorkManager, kelas UserService Shizuku, nama kelas di pesan error; stacktrace CrashLogger terbaca tanpa mapping.txt), + `-keepattributes SourceFile,LineNumberTable,Signature,Exceptions`, + keep `values()`/`valueOf()` semua enum app. Blok lama (data.**, serialization, WorkManager, Shizuku) tidak diubah.
- Audit sumber (grep): tanpa `Class.forName`, `getIdentifier`, `Parcelable`, `java.io.Serializable`; nama-kelas-sebagai-string hanya `ShizukuManager` (`FileOpsUserService::class.java.name`) = tercakup keep `shizuku.**`; JSON `@Serializable` lewat `serializer()` statis/reified = tercakup keep `$$serializer` + aturan bawaan pustaka; manifest-kept: Activity, 2 receiver, 2 provider, service. Dokumen AGP: `proguard-android-optimize.txt` tetap didukung di AGP 9, resource shrinking optimized otomatis aktif bersama `isShrinkResources = true`.
- Berubah: 2 berkas kode/konfigurasi + 2 dokumen. Kode Kotlin, tes, workflow tidak berubah.

NOT VERIFIED: `:app:minifyReleaseWithR8` (hanya `build.yml` yang menjalankannya; sandbox tanpa Gradle/R8, Maven Google tak terjangkau), seluruh perilaku APK release di HP (v8.34.0 pernah aktif lalu di-rollback karena laporan regresi tanpa crash log, penyebab tidak terbukti). Harapan: `build.yml` hijau, `lintDebug` 3 -> 2 (`NotShrinkingResources` hilang). Uji HP: PROJECT_STATE > Risiko #18. Bila `build.yml` merah "Missing class": kirim artifact `log_fail_*-release-run*`.
Rollback: `isMinifyEnabled`/`isShrinkResources` = false di `app/build.gradle.kts`.

## [TRIASE] SpotBugs NP_NULL Depth.kt x12 disaring per metode -- Batch 1.0.72 (2026-12-02)

Laporan CI run 75 (commit 82baa0d = Batch 1.0.71) HIJAU dan SESUAI harapan: semua exit Gradle 0, tes unit 217 LULUS, ArchUnit 8 aturan LULUS, detekt 0, detekt typed 0, peringatan kompilator 2 (diterima). `lintDebug` 5 -> 3 isu (`UseKtx` x2 TUTUP, TERBUKTI): tersisa `OldTargetApi` (targetSdk 36 sengaja), `NotShrinkingResources` (R8/shrink mati, terkunci), `NewerVersionAvailable` kotlinx-serialization-json 1.13.0 (butuh Kotlin >= 2.3). SpotBugs 15 -> 12: `ST_WRITE_TO_STATIC` x3 hilang (TERBUKTI), tersisa 12x `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` dan kini laporan memuat nama metode per titik: `DepthCard` (949 x2), `DepthChip` (996 x2), `DepthIconButton` (1038 x2), `DepthSwitch` (1126 x2), `DepthSlider` (1222, 1228), `GpuCachedLayer` (224), lambda `depthPressInput` `invokeSuspend` (450).

- Triase dengan bukti sumber: `Depth.kt` tidak memiliki `!!` maupun cast `as`; dua belas baris itu hanya memanggil API Kotlin bertipe non-null (`rememberDepthPress`, `animateFloatAsState`, `Modifier.graphicsLayer/onSizeChanged`, `firstOrNull ... ?: break`) tanpa tipe platform Java; API Java di berkas ini (`SystemClock`, `android.graphics.*`) hanya di `DepthPressState` dan kit gambar. Jadi null tidak bisa lolos menurut sistem tipe Kotlin: bukan bug nyata. Penyebab tepat di bytecode NOT VERIFIED (callee `#?` di SARIF; dugaan: `Composer.rememberedValue()` bertipe `Any?` dan state mesin coroutine).
- Dikerjakan: SATU Match di `config/spotbugs/exclude.xml`, dibatasi per METODE (6 composable + 1 lambda), bukan seluruh kelas: temuan NP_NULL baru di metode/kelas lain (mis. `File.listFiles`) tetap tampil; kode baru di 6 composable itu ikut tersaring, jadi tinjau manual saat mengubahnya. Regex nama metode/kelas diuji lokal terhadap 6 nama termangkel + lambda yang dilaporkan.
- Berubah: hanya `config/spotbugs/exclude.xml` dan dokumen. Kode app, tes, workflow tidak berubah (217).

NOT VERIFIED: filter SpotBugs bekerja (sintaks `<Or><And>` + regex nama metode; XML valid, regex diuji di Python, tapi SpotBugs belum menjalankannya), perilaku 6 tema di HP. Harapan laporan CI: SpotBugs 0, lain tetap (217 tes, `lintDebug` 3). Bila SpotBugs masih 12: regex tidak cocok dengan nama bytecode; temuan tetap tampil (tidak ada yang tersembunyi), rollback = hapus Match.
Rollback: hapus blok Match Batch 1.0.72 di `exclude.xml`.

## [TRIASE] Temuan CI run 74 (Batch 1.0.70): UseKtx x2, SpotBugs ST_WRITE, laporan + nama metode -- Batch 1.0.71 (2026-12-02)

Permintaan user: lanjutkan progres terkini. Laporan CI run 74 (commit 262c9c2 = Batch 1.0.70, mesin kedalaman `Depth.kt`): semua exit Gradle 0 (kompilasi penuh `Depth.kt` TERBUKTI), tes unit 217 LULUS (209 -> 217 = `DepthTokensTest`), ArchUnit 8 aturan LULUS, detekt 0, detekt typed 0, peringatan kompilator 2 (diterima: `StrongSkipping`, `Project.android(...)`). Temuan BARU semuanya di `Depth.kt`: SpotBugs 15 (12x `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE`, 3x `ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD`; run 72 = 0) dan `lintDebug` 5 isu (3 lama + 2x `UseKtx` di `Depth.kt:542/579`). Perilaku 6 tema di HP tetap NOT VERIFIED.

- `UseKtx` x2 DITUTUP: `n.save()/restore()` -> `n.withSave { ... }` (`Depth.kt:541`) dan `save/translate/restore` -> `n.withTranslation(shift, shift) { ... }` (`Depth.kt:578`); semantik sama (restore di `finally`), tanpa perubahan visual.
- `ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD` x3 (`Depth.kt:728/729/746`) DISARING dengan bukti sumber: `internal object DepthBakery` (properti `object` = field static) dengan `totalBytes`/`evictions`/`directDraws` yang hanya diubah di `request()`/`noteDirectDraw()`, KDoc "hanya dipanggil dari utas utama", semua pemanggil di jalur komposisi/gambar; hasil bake dari utas latar ditulis ke `BakeSlot.image` (state Compose). Match di `config/spotbugs/exclude.xml` DIBATASI ke kelas `DepthBakery` (pola sama dengan F2 ShizukuManager).
- `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` x12 (`Depth.kt:222/448/948 x2/995 x2/1037 x2/1125 x2/1221/1227`) TIDAK disaring: belum terbukti bukan bug nyata (laporan hanya memuat nomor baris dan pesan generik, tanpa nama metode). Dugaan belum terbukti: pola bytecode Compose (`remember` dan fungsi `rememberDepthPress` yang mengembalikan hasil `remember`). Agar bisa dibuktikan, laporan SpotBugs di `android-artifact.yml` kini menambahkan nama kelas/metode (`logicalLocations`) per titik; ekspresi jq diuji lokal pada SARIF sintetis (dengan dan tanpa `logicalLocations`).
- Berubah: `ui/theme/Depth.kt` (2 blok + 2 import), `config/spotbugs/exclude.xml` (+1 Match), `.github/workflows/android-artifact.yml` (1 ekspresi jq), dokumen. Tes tidak berubah (217).

NOT VERIFIED: kompilasi (import `androidx.core.graphics.withSave`/`withTranslation`), `lintDebug` 5 -> 3, SpotBugs 15 -> 12, perilaku HP. Harapan laporan CI: semua exit 0, 217 tes, `lintDebug` 3 isu (`OldTargetApi`, `NotShrinkingResources`, serialization-json), SpotBugs 12 (hanya NP_NULL) dengan nama metode per titik.
Rollback: kembalikan 3 berkas ke Batch 1.0.70.

## [UI] Mesin kedalaman Depth.kt (port penuh, semua tema) -- Batch 1.0.70 (2026-12-02)

Permintaan user: adaptasi `Depth.kt` (VideoResizer) dengan konfigurasi maksimal ke Sortify.

- `ui/theme/Depth.kt` (BARU): port penuh: `DepthSpec` per gaya (6 gaya), `DepthSize` LARGE/MEDIUM/SMALL/WELL, bake bitmap di utas latar (`DepthBakery`, anggaran 48 MB, 3 paralel), keadaan tekan langsung (`DepthPressState`), `depthRaised`/`depthInset`/`depthPressOverlay`, `GpuCachedLayer`, `DepthCard`/`DepthChip`/`DepthChipFlow`/`DepthIconButton`/`DepthProgressBar`/`DepthWell`/`DepthSwitch`/`DepthSlider`. Alfa bayangan/sorot/bevel = nilai asli (tidak diturunkan).
- Beda dari sumber: warna badan tiap gaya dikalibrasi ke palet Sortify (teks sekunder >= 5,5:1, teks aksen/error >= 4,5:1 di titik terterang badan; nilai mentah VideoResizer menurunkan kontras aksen ke ~3,8:1). Utas bake = `Dispatchers.Default.limitedParallelism(3)` (bukan kolam utas sendiri). Kedalaman lekuk dibatasi 42% sisi terpendek (pegangan sheet 4dp). `DepthSpec` = data class (bake dibagi lintas elemen sewarna). Ornamen kartu Cosmic/Forest = sprite yang sudah ada.
- `TactileSurface.kt`: ditulis ulang di atas mesin kedalaman (semua gaya): cekung statis / timbul / timbul + tekan; warna non-permukaan (CTA, banner, pil terpilih) = badan berwarna dengan kontras terjaga. Parameter `well`/`stackedCards*` diganti `card`.
- `VaultCard.kt`: kartu timbul LARGE + jarak vertikal 4dp (sorot kartu bawah tidak jatuh di tepi kartu atas pada daftar rapat). `TactileSwitch.kt`: tubuh `DepthSwitchBody` di dalam area sentuh 48dp. `GroupedListRow.kt`: tekan = `depthInset`. `Theme.kt`: `LocalDepthSpec`.
- Tes baru `DepthTokensTest` (kontras, urutan terang/gelap, alfa 0..1, `tinted`). 7 berkas kode/tes (>5): kontrak primitif permukaan berubah untuk seluruh UI.

NOT VERIFIED (hanya CI/device): kompilasi (sandbox tanpa Gradle/SDK; hanya `preflight_check.sh` dan parse sintaks kotlinc 2.2.21 yang lolos), tampilan semua 6 tema di HP, kinerja gulir daftar berkartu tinggi beragam (bake per ukuran; sebelum bake siap kartu digambar langsung), temuan SpotBugs baru pada `DepthBakery` (state statis), jarak kartu pada layar. Harapan CI: semua exit 0, tes 209 + 8 baru, ArchUnit 0, `lintDebug` 0 error.
Rollback: 6 berkas kode ke Batch 1.0.69 + hapus `Depth.kt` dan `DepthTokensTest.kt`.

## [FIX UI] Transisi back tidak lazim + callback posisi per baris di tab Undo -- Batch 1.0.69 (2026-12-02)

Laporan user (video layar): "menggulir terasa delay" dan "transisi pasca gesture back tidak lazim". Laporan CI run 72 (commit 48f5144 = Batch 1.0.68, workflow analisis) HIJAU: semua exit Gradle 0, ArchUnit 0 pelanggaran (8 aturan), SpotBugs 0, detekt 0, tes unit 209 LULUS, `lintDebug` 0 error / 3 warning (`AndroidGradlePluginVersion` tertutup).

- `MainActivity.kt` (NavHost): akar masalah gestur back TERBUKTI dari video + sumber androidx: `predictivePopExitTransition` tidak pernah diisi, jadi Navigation Compose memakai default `scaleOut(targetScale = 0.7f)` (layar keluar mengecil jadi kartu kecil); ditambah semua layar app TRANSPARAN (latar kosmik digambar sekali di root) sehingga layar keluar dan layar tujuan yang sama-sama setengah transparan tampak menumpuk (teks dobel). Sekarang transisi back (tombol, gestur, predictive) = "fade through" berurutan tanpa scale: layar keluar memudar 70 ms sambil geser tipis, BARU layar tujuan memudar masuk 150 ms; keduanya tidak tampil bersamaan. Geser mengikuti sisi sapuan. Navigasi MAJU tidak diubah.
- `ActivityLogScreen.kt` (tab Undo): `onGloballyPositioned` per baris dibuang (callback + alokasi `Rect` per baris tiap frame scroll; rekaman baris yang sudah keluar layar juga tidak pernah dibuang). Sapuan pilih-banyak kini mencari baris dari `LazyListState.layoutInfo` hanya saat gestur berjalan. Perilaku sapuan tidak berubah.
- Tidak berubah: tab Log, Kelola Rule, kartu/tema, dependensi, build.

Scroll delay: penyebab TIDAK terbukti dari sandbox (tanpa device/profil). Perubahan di atas hanya menutup satu sumber kerja per-frame yang terbukti ada di kode. Kandidat lain BELUM diubah (butuh bukti): R8/minify mati dan tidak ada baseline profile aplikasi (`isMinifyEnabled = false`, tanpa `baseline-prof.txt`); `StrongSkipping` dimatikan sengaja; teks log multi-baris sangat panjang per kartu di tab Log.

NOT VERIFIED (hanya CI/device): kompilasi (sandbox tanpa Gradle/SDK; hanya `preflight_check.sh` statis yang lolos), tampilan transisi back di HP, sapuan pilih-banyak di tab Undo, perubahan rasa scroll. Default `scaleOut(0.7f)` dibaca dari cabang androidx-main, bukan tag 2.10.2. Harapan CI: semua exit 0, 209 tes, ArchUnit 0, `lintDebug` 0 error / 3 warning.
Rollback: `MainActivity.kt` dan `ActivityLogScreen.kt` Batch 1.0.68.

## [Toolchain 9e-2] Gradle 9.4.1 -> 9.9.3 (tutup lint AndroidGradlePluginVersion) -- Batch 1.0.68 (2026-12-02)

Laporan CI run 71 (commit f2901b6 = Batch 1.0.67) HIJAU: semua exit Gradle 0, ArchUnit 0 pelanggaran, SpotBugs 0, detekt 0, tes unit 209 LULUS, `lintDebug` 0 error / 4 warning (okhttp tertutup). Peringatan kompilator 2 = deprecation `StrongSkipping` dan `Project.android(...)` yang sudah diterima; muncul lagi hanya karena `app/build.gradle.kts` berubah sehingga skrip dikompilasi ulang. Batch 1.0.67 VERIFIED CI.

- `.github/workflows/build.yml` dan `.github/workflows/android-artifact.yml`: bootstrap wrapper `gradle wrapper --gradle-version 9.4.1` -> `9.9.3` (dua berkas, URL diagnostik ikut). Gradle 9.9.3 = patch ketiga seri 9.9.0 (27 Nov 2026), memuat perbaikan keamanan; syarat minimum AGP 9.2.0 (Gradle >= 9.4.1) tetap terpenuhi.
- Efek perubahan 9.9 yang diperiksa: filter tes `--tests` kini juga berlaku pada tes JUnit Platform non-metode (aturan ArchUnit JUnit5, Spek); `ArchitectureTest` proyek = satu `@Test` metode JUnit4 yang menulis laporan, jadi tidak terdampak. ID masalah Problems API berganti (hanya relevan untuk alat yang mencocokkan ID).
- Tidak berubah: kode aplikasi, library, AGP 9.2.0, Kotlin 2.2.21, `gradle.properties`.

NOT VERIFIED (hanya CI): kompatibilitas plugin (AGP 9.2.0, detekt 1.23.8, KSP2, Room, `spotbugs.gradle.kts`) dengan Gradle 9.9.3; unduhan distribusi 9.9.3 oleh `gradle wrapper`. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran (8 aturan), `lintDebug` 0 error / 3 warning, peringatan kompilator 0 sampai 2 (2 yang diterima).
Rollback: kedua workflow ke `--gradle-version 9.4.1` (Batch 1.0.67 = baseline hijau, run 71).

## [Toolchain 9e-1] okhttp 4.12.0 -> 5.5.1 (tutup lint NewerVersionAvailable okhttp) -- Batch 1.0.67 (2026-12-01)

Laporan CI run 70 (commit f2228de = Batch 1.0.66) HIJAU: semua exit Gradle 0, ArchUnit 0 pelanggaran, SpotBugs 0, detekt 0, tes unit 209 LULUS, `lintDebug` 0 error / 5 warning, peringatan kompilator 0. Batch 1.0.66 VERIFIED CI: 5 peringatan Compose 1.13 tertutup.

- `app/build.gradle.kts`: okhttp 4.12.0 -> 5.5.1. Riset: dibangun dengan Kotlin 2.2.21 (sama dengan proyek), minSdk 21, stdlib 2.1.21, okio >= 3.18.1 (proyek 3.18.2), tambahan transitif androidx.startup. API yang dipakai (timeout/redirect builder, Request.Builder, execute(), source(), string()) tidak berubah.
- `update/UpdateRepository.kt`: `Response.body` di OkHttp 5 non-null, jadi `?.` dan `?: return` dibuang. Cek respons kosong diganti `bodyText.isEmpty()` (pesan sama); cabang "Body kosong dari server" dihapus (tidak pernah tercapai; body kosong sudah ditangkap pengecekan file `.part` kosong).
- Tidak berubah: serialization-json 1.8.1. kotlinx-serialization-json 1.13.0 dibangun dengan Kotlin 2.4.10 (metadata di luar jangkauan kompilator 2.2.21), jadi butuh upgrade Kotlin lebih dulu; BUKAN cicilan satu variabel dan ditunda.

NOT VERIFIED (hanya CI/device): kompilasi terhadap 5.5.1, lint (tidak ada peringatan kompilator baru diharapkan), cek rilis dan unduh APK in-app di device (TLS, redirect GitHub ke CDN, progres). Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0, `lintDebug` 0 error / 4 warning, peringatan kompilator 0.
Rollback: okhttp 4.12.0 + `UpdateRepository.kt` Batch 1.0.66.

## [FIX 9d-4b] 5 peringatan kompilator Compose 1.13 (VisualTransformation + rememberModalBottomSheetState) -- Batch 1.0.66 (2026-12-01)

Laporan CI run 69 (commit ef81a51 = Batch 1.0.65) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS (0 pelanggaran), SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS, `lintDebug` 0 error / 5 warning. Batch 1.0.65 VERIFIED CI: kompilasi penuh terhadap Compose 1.13.0 / material3 1.5.0 dengan compileSdk 37.1 terbukti. Peringatan kompilator 5, semuanya deprecation Compose 1.13, ditutup batch ini:

- `ui/screens/SettingsScreen.kt` (4 peringatan: 2 import + 2 pemakaian `VisualTransformation` / `PasswordVisualTransformation`): field token GitHub `OutlinedTextField(value, visualTransformation)` -> `OutlinedSecureTextField(state = TextFieldState)`. Tampil/sembunyi = `textObfuscationMode` `Visible`/`Hidden` (disamarkan penuh seperti sebelumnya, tanpa reveal-last-typed); Hapus = `tokenState.clearText()`; `remember(githubToken)` dipertahankan (isi field reset saat token tersimpan berubah). Pengganti tertulis di pesan deprecation resmi (`BasicSecureTextField` dan composable SecureTextField lain).
- `ui/components/VaultActionSheet.kt` (1 peringatan): `rememberModalBottomSheetState()` -> `rememberBottomSheetState(initialValue = Hidden, enabledValues = {Hidden, Expanded})`. Catatan rilis material3 1.5.0-alpha20/21: API lama deprecated, dan API baru tidak lagi membuang anchor PartiallyExpanded secara otomatis; anchor itu tidak diaktifkan supaya sheet konfirmasi tetap terbuka setinggi isinya (perilaku API lama untuk sheet pendek).
- TIDAK berubah: library, compileSdk, `gradle.properties`, workflow, SpotBugs, tes (209).

NOT VERIFIED (hanya CI/device): kompilasi (signature `OutlinedSecureTextField`, `rememberBottomSheetState`, `TextObfuscationMode`, `clearText` dibaca dari sumber AndroidX `androidx-main`, referensi resmi, dan catatan rilis, bukan dikompilasi terhadap 1.5.0); lint; perilaku device: field token (sembunyi/tampil, hapus, keyboard), tinggi dan penutupan action sheet. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran, `lintDebug` 0 error dan 5 warning, peringatan kompilator 0.
Rollback: `SettingsScreen.kt` dan `VaultActionSheet.kt` ke Batch 1.0.65 (baseline hijau = run 69).

## [FIX 9d-4] asFrameworkPaint -> nativePaint (error kompilasi Compose 1.13) -- Batch 1.0.65 (2026-12-01)

Log gagal `build.yml` run 302 (commit 32030e6 = Batch 1.0.64): `:app:compileDebugKotlin` 1 error, `InsetWell.kt:152:5 'fun asFrameworkPaint(): Paint' is deprecated. Use platform-specific extension to get platform reference`. API itu deprecated sejak Compose 1.11 (peringatan di 1.12.1, run 67) dan menjadi ERROR di Compose 1.13.0 (BOM 2026.11.01).

Terbukti di log run 302: AGP 9.2.0 + Gradle 9.4.1 menerima compileSdk 37.1 (tanpa peringatan/galat), `:app:checkDebugAarMetadata` lolos (syarat compileSdk >= 37.1 AAR Compose 1.13.0 terpenuhi), KSP lolos. Satu-satunya kegagalan = error di atas.

Perbaikan (1 file kode, perilaku sama):

- `ui/components/InsetWell.kt` (`blurPaint`): `asFrameworkPaint().maskFilter = ...` -> `nativePaint.maskFilter = ...` dan `import androidx.compose.ui.graphics.nativePaint`. `Paint.nativePaint` = pengganti resmi (referensi Android: "Convert a Compose Paint instance into an android.graphics.Paint"). Jalur blur ini tetap mati (`InsetWellTokens.BLUR_MIN_SDK` = 99).
- TIDAK berubah: compileSdk 37.1, BOM 2026.11.01, `gradle.properties`, workflow, SpotBugs, AGP/Gradle/Kotlin, tes (209).

NOT VERIFIED (hanya CI): nama/paket `nativePaint` dibaca dari referensi resmi, belum dikompilasi; kompilasi sisa kode terhadap Compose 1.13.0 / material3 1.5.0 (error lain bisa muncul setelah error ini hilang), tes, lint Compose 1.13, ArchUnit, SpotBugs, perilaku device. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran, `lintDebug` 0 error dan sekitar 5 warning.
Rollback: `release(37)` + BOM 2026.09.00 + hapus `android.suppressUnsupportedCompileSdk=37.1` (baseline hijau = run 67).

## [TOOLCHAIN 9d-4] compileSdk 37.1 + Compose BOM 2026.11.01 -- Batch 1.0.64 (2026-12-01)

Laporan CI run 67 (commit 1f28772 = Batch 1.0.63) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS (0 pelanggaran), SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS, `lintDebug` 0 error / 6 warning (18 error `LocalContextGetResourceValueCall` tertutup), peringatan kompilator 1. Batch 1.0.63 VERIFIED CI.

Langkah 9d-4 (satu paket: compileSdk 37.1 adalah syarat AAR Compose 1.13.0, terbukti gagal di Batch 1.0.61 / run 299):

- `app/build.gradle.kts`: compileSdk 37 -> 37.1 (`release(37) { minorApiLevel = 1 }`); Compose BOM 2026.09.00 -> 2026.11.01 (Compose 1.13.0, material3 1.5.0; catatan rilis resmi: butuh Kotlin >= 2.2 dan compileSdk 37.1). targetSdk TETAP 36.
- `gradle.properties`: `android.suppressUnsupportedCompileSdk=37.1`. AGP 9.2.0 tertulis maks API 37.0 (catatan rilis resmi); properti ini hanya menekan peringatan "belum diuji".
- `build.yml` + `android-artifact.yml`: langkah sdkmanager memasang `platforms;android-37.1` + `android-37.0` + `build-tools;36.0.0`; bila 37.1 tidak terpasang, muncul peringatan dan AGP mencoba unduh otomatis.
- `config/spotbugs/spotbugs.gradle.kts`: `android-37.1` didahulukan di daftar path `android.jar`.
- Kode Kotlin TIDAK diubah. `VisualTransformation` (`SettingsScreen.kt`) deprecated di Compose 1.13: tambahan peringatan kompilator, diterima.

NOT VERIFIED (hanya CI): AGP 9.2.0 menerima compileSdk 37.1, id paket `platforms;android-37.1`, kompilasi terhadap Compose 1.13.0 / material3 1.5.0, lint Compose 1.13, bunyi klik otomatis `Modifier.clickable` (perilaku baru) di device. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran, `lintDebug` 0 error dan 5 warning, peringatan kompilator 2.
Rollback: `release(37)` + BOM 2026.09.00 + hapus baris suppress (baseline hijau = run 67). Bila AGP menolak 37.1: riset AGP lebih baru sebagai batch terpisah (AGP 9.4 butuh Gradle 9.6.0).

## [LINT 9d-3] LocalContext.getString -> LocalResources.getString (18 error lint) -- Batch 1.0.63 (2026-12-01)

Laporan CI run 66 (commit 0b4abb1 = Batch 1.0.62, Compose BOM 2026.09.00) : kompilasi, ArchUnit 8 aturan (0 pelanggaran), SpotBugs 0, detekt 0, detekt typed 0, dan tes unit 209 LULUS (Compose 1.12.1 terbaca Kotlin 2.2.21, compileSdk 37.0 cukup). `lintDebug` MERAH: 18 error + 6 warning. Warning turun 12 -> 6 (lifecycle, activity-compose, navigation-compose, `UseOfNonLambdaOffsetOverload` tertutup). Error baru = `LocalContextGetResourceValueCall` (lint compose-ui, ERROR sejak Compose 1.12): `LocalContext.current.getString(...)` tidak configuration-aware dan bisa mengembalikan string basi saat Configuration berubah.

Perbaikan (hanya kode UI, library tidak disentuh):

- `ActivityLogScreen.kt` (7 titik), `RuleListScreen.kt` (9 titik): `val context = LocalContext.current` -> `val resources = LocalResources.current`; `context.getString(...)` -> `resources.getString(...)` (lambda onClick/scope.launch tetap non-composable, jadi `stringResource()` tidak dipakai).
- `SettingsScreen.kt` (2 titik di lambda export): `resources.getString(...)`; `context` dipertahankan untuk `fileImportResultUi(context, ...)` (tidak ditandai lint).
- TIDAK berubah: build.gradle.kts, BOM 2026.09.00, AGP, Gradle, Kotlin, compileSdk, workflow, tes (209). Perilaku sama (teks string identik); hanya sumber `Resources` yang kini configuration-aware.
- Peringatan kompilator baru `Paint.asFrameworkPaint()` deprecated (`InsetWell.kt:152`, jalur blur yang dimatikan) DITERIMA: pengganti API belum diverifikasi, jalur tidak aktif.

NOT VERIFIED (hanya CI): kompilasi `LocalResources` (androidx.compose.ui.platform, Compose 1.8+), lint 0 error. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran, `lintDebug` 0 error dan 6 warning, peringatan kompilator 3.
Rollback: kembalikan `LocalContext` di 3 file (lint kembali ERROR). Berikutnya: 9d-4 (compileSdk 37.1 + BOM 2026.11.01) setelah CI hijau.

## [TOOLCHAIN 9d-3 ulang] Compose BOM 2026.09.00 (turun dari 2026.11.01) -- Batch 1.0.62 (2026-12-01)

Log gagal Batch 1.0.61 (`build.yml` run 299, commit d82b7eb): `:app:checkDebugAarMetadata` menemukan 6 isu, semuanya AAR Compose 1.13.0 (`animation-android`, `foundation-layout-android`, `foundation-android`, `ui-tooling-data-android`, `ui-tooling-android`, `ui-android`) yang mewajibkan compileSdk >= 37.1; proyek dikompilasi terhadap android-37.0. Penyebab: BOM 2026.11.01 = Compose 1.13.0 (terbukti log), bukan 1.12.1 seperti asumsi Batch 1.0.61. Navigation-compose 2.10.2, lifecycle 2.11.1, dan activity-compose 1.13.0 LOLOS cek AAR metadata di compileSdk 37.0.

Perbaikan (satu variabel: hanya BOM):

- `app/build.gradle.kts`: Compose BOM 2026.11.01 -> 2026.09.00 (Compose 1.12.1, compileSdk 37 cukup; sumber luar: issue/PR GitHub proyek lain yang memuat galat AAR 1.12.1 "version 37 or later" dan "BOM 2026.09.00 -> 2026.11.01 = Compose 1.13.0", BUKAN catatan rilis resmi). Perubahan lain Batch 1.0.61 dipertahankan: navigation-compose 2.10.2, lifecycle 2.11.1 (3 artefak), activity-compose 1.13.0, `LocalClipboard` di `ActivityLogScreen.kt`, `offset` lambda di `GroupedListRow.kt`.
- TIDAK berubah: AGP 9.2.0, Gradle 9.4.1, Kotlin 2.2.21, compileSdk 37, targetSdk 36, workflow, tes (209).
- Ditunda ke 9d-4: compileSdk 37.1 (`release(37) { minorApiLevel = 1 }`, platform `android-37.1`) + BOM 2026.11.01 (Compose 1.13.0, material3 1.5.0). Lint `GradleDependency` BOM tetap terbuka sampai itu.

NOT VERIFIED (hanya CI): kompilasi UI terhadap Compose 1.12.1, metadata Compose 1.12 terbaca Kotlin 2.2.21, `NavHost` di navigation 2.10.2, `BackHandler` di activity 1.13.0, tampilan di device. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran, `lintDebug` 0 error dan sekitar 6 warning, peringatan kompilator 2.
Rollback: BOM 2025.02.00 + navigation-compose 2.8.9 + lifecycle 2.8.7 + activity-compose 1.9.3 sekaligus.

## [TOOLCHAIN 9d-3, GAGAL CI run 299] Compose BOM 2026.11.01 + navigation-compose 2.10.2 + lifecycle 2.11.1 + activity-compose 1.13.0 -- Batch 1.0.61 (2026-12-01)

KOREKSI: section ini GAGAL di CI (`build.yml` run 299, `:app:checkDebugAarMetadata`). BOM 2026.11.01 = Compose 1.13.0 (BUKAN 1.12.1 seperti tertulis di bawah; pemetaan dibaca dari tabel yang terpotong): AAR Compose 1.13.0 mewajibkan compileSdk >= 37.1, proyek android-37.0. Diperbaiki di Batch 1.0.62 di atas section ini.

Laporan CI run 64 (commit f01b010 = Batch 1.0.60, compileSdk 37 + core-ktx 1.19.1) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS (0 pelanggaran), SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS. `lintDebug` 0 error / 12 warning (13 -> 12), peringatan kompilator 5 (perkiraan 2). Batch 1.0.60 VERIFIED CI. Temuan baru di run 64 (3 peringatan `ClipboardManager` deprecated + lint `UseOfNonLambdaOffsetOverload`) menandakan Compose ter-resolve lebih baru dari 1.7.8; penyebab pasti NOT VERIFIED.

Langkah 9d-3 (satu paket: paket Compose, navigation, lifecycle, dan activity tidak boleh campur versi):

- `app/build.gradle.kts`: Compose BOM 2025.02.00 -> 2026.11.01 (Compose 1.12.1, material3 1.4.0), navigation-compose 2.8.9 -> 2.10.2, lifecycle-runtime-ktx / viewmodel-compose / runtime-compose 2.8.7 -> 2.11.1, activity-compose 1.9.3 -> 1.13.0. Syarat AGP >= 9.2.0 dan compileSdk 37 terpenuhi sejak Batch 1.0.59/1.0.60.
- `ActivityLogScreen.kt`: tombol salin Log memakai `LocalClipboard.setClipEntry(ClipEntry(ClipData.newPlainText(null, text)))` di `scope.launch` (pengganti `LocalClipboardManager.setText`, deprecated); snackbar "tersalin" muncul setelah salin selesai.
- `GroupedListRow.kt`: `offset(y = ...)` -> `offset { IntOffset(0, ...) }` (lint `UseOfNonLambdaOffsetOverload`); visual sama (tenggelam 1dp saat ditekan).
- TIDAK berubah: AGP 9.2.0, Gradle 9.4.1, Kotlin 2.2.21, compileSdk 37, targetSdk 36, library lain, workflow, tes (209).

NOT VERIFIED (hanya CI): kompilasi UI terhadap Compose 1.12.1/material3 1.4.0, metadata Compose 1.12 terbaca Kotlin 2.2.21, `NavHost` string-route di navigation 2.10.2, `BackHandler` di activity 1.13.0 (berbasis NavigationEvent), tampilan material3 1.4.0 di device. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran, `lintDebug` 0 error dan sekitar 5 warning, peringatan kompilator 2.
Rollback: BOM 2025.02.00 + navigation-compose 2.8.9 + lifecycle 2.8.7 + activity-compose 1.9.3 sekaligus.

## [TOOLCHAIN 9d-2] compileSdk 36.1 -> 37 + core-ktx 1.15.0 -> 1.19.1 -- Batch 1.0.60 (2026-12-01)

Laporan CI run 63 (commit 550b50f = Batch 1.0.59, AGP 9.2.0 + Gradle 9.4.1) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS (0 pelanggaran), SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS. Plugin detekt 1.23.8 di Gradle 9.4.1, KSP2 + Room di AGP 9.2.0 (opt-out), dan SpotBugs (JavaExec) di Gradle 9 terbukti jalan. `lintDebug` 0 error / 13 warning (10 -> 13): `AndroidGradlePluginVersion` (Gradle 9.9.3 tersedia; wrapper TIDAK dinaikkan), `GradleDependency` compileSdk 37, dan `NotShrinkingResources` (R8/shrink mati = keputusan terkunci, diterima). Peringatan kompilator 2: `StrongSkipping` deprecated (diterima) + `Project.android(...)` deprecated (akibat opt-out DSL baru). Batch 1.0.59 VERIFIED CI.

Langkah 9d-2 (compileSdk + core-ktx, satu paket karena AAR core-ktx 1.19.1 mewajibkan compileSdk >= 37 dan AGP >= 9.1.0, terbukti CI run 291):

- `app/build.gradle.kts`: `compileSdk { version = release(37) }` (maks API AGP 9.2.0 = 37.0) dan `androidx.core:core-ktx:1.19.1` (versi yang disebut lint). targetSdk TETAP 36.
- `config/spotbugs/spotbugs.gradle.kts`: path `android.jar` mencoba `android-37.0`, `android-37`, lalu urutan lama.
- `build.yml` + `android-artifact.yml`: sdkmanager memasang `platforms;android-37.0` (fallback `android-37`) dan `build-tools;36.0.0`.
- TIDAK berubah: kode aplikasi, tes (209), AGP, Gradle, Kotlin, KSP, detekt, library lain.

NOT VERIFIED (hanya CI): id paket platform API 37 (sumber luar: `android-37.0`); core-ktx 1.19.1 di Kotlin 2.2.21 (anotasi nullness JSpecify strict: pelanggaran = error kompilasi; pemakaian androidx.core di app terbatas); isu lint baru dari platform 37; perilaku APK di device. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran, `lintDebug` 0 error dan sekitar 11 warning, peringatan kompilator 2.
Rollback: `release(36) { minorApiLevel = 1 }`, core-ktx 1.15.0, platform `android-36.1` di workflow dan `spotbugs.gradle.kts`. Bila hanya core-ktx bermasalah: kembalikan core-ktx saja.
Berikutnya: 9d-3 (Compose BOM 2026.11.01 + navigation-compose 2.10.2 + lifecycle 2.11.1), setelah CI hijau.

## [TOOLCHAIN 9d-1] AGP 8.13.2 -> 9.2.0 + Gradle 8.14.8 -> 9.4.1 -- Batch 1.0.59 (2026-12-01)

Laporan CI run 62 (commit 08e833c = Batch 1.0.58) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS (0 pelanggaran), SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS, `lintDebug` 0 error / 10 warning (sama dengan run 61). Peringatan kompilator 0 (perkiraan 1: peringatan deprecated `StrongSkipping` tidak tercatat di laporan; sebab NOT VERIFIED). Batch 1.0.58 VERIFIED CI.

Tahap 9d dipecah per variabel risiko; ini langkah 9d-1 (hanya AGP + Gradle):

- `build.gradle.kts` (root): AGP 9.2.0. Dipasang TEPAT 9.2.0, bukan 9.2.1: catatan rilis resmi memuat "Update Kotlin Gradle plugin dependency to 2.3.10" di 9.2.1, sedangkan 9.2.0 bergantung KGP 2.2.10 (Kotlin proyek 2.2.21 tidak ditarik naik).
- `gradle.properties`: `android.builtInKotlin=false` + `android.newDsl=false` (AGP 9 menyalakan keduanya secara bawaan). Plugin `org.jetbrains.kotlin.android` 2.2.21 dan KSP 2.2.21-2.0.5 tetap dipakai apa adanya. Opt-out ini dihapus di AGP 10: migrasi built-in Kotlin + DSL baru = batch terpisah.
- `build.yml` + `android-artifact.yml`: wrapper Gradle 9.4.1 (syarat minimum AGP 9.2) dan `build-tools;36.0.0` (syarat minimum AGP 9.2) ditambahkan ke langkah sdkmanager.
- TIDAK berubah: kode aplikasi, compileSdk 36.1, targetSdk 36, core-ktx 1.15.0, Kotlin, KSP, detekt 1.23.8, library, tes (209).
- Default AGP 9 lain yang ikut berubah dan dibiarkan: R non-final saat kompilasi aplikasi (tidak ada konstanta `R.*` di `when`/`const` di sumber), `android.dependency.useConstraints`, unit test hanya untuk build type teruji (workflow hanya memanggil `testDebugUnitTest`).

NOT VERIFIED (hanya CI): plugin detekt 1.23.8 di Gradle 9.4.1; KSP + Room di AGP 9.2 dengan opt-out; `spotbugs.gradle.kts` (JavaExec) di Gradle 9; jumlah isu `lintDebug` (lint AGP 9 bisa menambah/mengurangi isu); perilaku APK di device. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran, `lintDebug` 0 error.
Rollback: AGP 8.13.2, Gradle 8.14.8 di kedua workflow, hapus 2 baris opt-out di `gradle.properties` dan `build-tools;36.0.0` dari sdkmanager.
Berikutnya: 9d-2 (compileSdk 37 + core-ktx 1.19.1), lalu 9d-3 (Compose BOM + navigation-compose + lifecycle), masing-masing setelah CI hijau.

## [WARNING] Kotlin 2.2: anotasi StringRes eksplisit `@param:` -- Batch 1.0.58 (2026-12-01)

Laporan CI run 61 (commit 19a1fe3 = Batch 1.0.57, Kotlin 2.2.21 + KSP2) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS (0 pelanggaran), SpotBugs 0, detekt 0, detekt typed 0 (tidak ada false positive di Kotlin 2.2), tes unit 209 LULUS, `lintDebug` 0 error / 10 warning (sama dengan run 60). Tahap 9c VERIFIED CI (kompilasi, KSP2 + Room, tes, SpotBugs). Peringatan kompilator Kotlin naik 0 -> 2, keduanya dari Kotlin 2.2:

- `AddEditRuleScreen.kt:74` (`RulePreset`): anotasi `@StringRes` pada properti konstruktor kini diperingatkan akan ikut ke properti di masa depan. Dikerjakan: `@param:androidx.annotation.StringRes` (perilaku sekarang dipertahankan: hanya parameter). Satu baris kode + komentar; tidak ada perubahan perilaku.
- `app/build.gradle.kts:150`: `ComposeFeatureFlag.StrongSkipping` deprecated (dokumentasi resmi: flag seharusnya aktif bawaan dan akan dihapus di versi mendatang; masih ada di dokumentasi KGP 2.3.0). TIDAK diubah: strong skipping dimatikan adalah keputusan terkunci (mengaktifkannya = batch terpisah + uji device), jadi peringatan ini DITERIMA (1 `deprecated`). Bila flag suatu saat dihapus oleh versi Kotlin yang dipakai, build gagal di konfigurasi: putuskan di batch terpisah (aktifkan strong skipping atau tetap di versi Kotlin terakhir yang punya flag).
- Berubah: `AddEditRuleScreen.kt` (1 deklarasi + komentar) dan dokumen. Workflow, tes (209), build file tidak berubah.

NOT VERIFIED: kompilasi, tes, lint (hanya CI); perilaku runtime Kotlin 2.2.21 di device. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran, `lintDebug` 10 isu, peringatan kompilator 1 (1 `deprecated`: StrongSkipping, diterima, 0 lainnya).
Rollback: kembalikan `@androidx.annotation.StringRes` tanpa `param:` (peringatan kembali muncul).

## [TOOLCHAIN 9c] Kotlin 2.1.20 -> 2.2.21 + KSP2 + kotlinOptions -> compilerOptions -- Batch 1.0.57 (2026-12-01)

Laporan CI run 60 (commit 61e02c2 = Batch 1.0.56, archunit 1.5.1) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS (0 pelanggaran), SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS, peringatan kompilator 0; `lintDebug` 0 error / 10 warning (11 -> 10, `archunit` tertutup). Batch 1.0.56 VERIFIED CI.

Tahap 9c rencana AGP 9.2 (syarat: Kotlin Gradle plugin >= 2.2.10). Satu paket karena versi plugin Kotlin, Compose compiler, serialization, dan KSP harus sama:

- Kotlin, plugin Compose compiler, dan plugin serialization 2.1.20 -> 2.2.21 (rilis 2.2.x terakhir; Kotlin 2.2.21 = versi yang membangun okio 3.17.0+). KSP 2.1.20-1.0.32 (KSP1) -> 2.2.21-2.0.5 (seri 2.0.x = KSP2 bawaan; KSP 2.3.0 sudah melepas KSP1). Room 2.8.5 tetap, `room.generateKotlin=false` tetap.
- `android { kotlinOptions { jvmTarget = "17" } }` -> `kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }` (+ import `JvmTarget`). Alasan: DSL `kotlinOptions` deprecated sejak Kotlin 2.0 dan menjadi ERROR di Kotlin 2.2 (compatibility guide 2.2); nilai tetap JVM 17.
- Tidak berubah: kode app, tes (209), workflow, Gradle 8.14.8, AGP 8.13.2, detekt 1.23.8, SpotBugs 4.8.6, `composeCompiler { featureFlags }` (strong skipping tetap mati). Berubah: `build.gradle.kts` (root), `app/build.gradle.kts`, dokumen.
- Sumber bukti: compatibility guide Kotlin 2.2, issue/rilis google/ksp (2.2.21-2.0.5 ada; KSP2 bawaan 2.0.x). Selisih dependensi terhadap baseline hijau run 60 hanya toolchain Kotlin/KSP.

RISIKO diketahui (laporan komunitas, NOT VERIFIED di proyek ini): detekt 1.23.8 dibangun terhadap Kotlin 2.0.21; di proyek Kotlin 2.2 dilaporkan false positive pada detekt typed (mis. `UnusedPrivateMember`, `NullableToStringCall`). detekt tidak dinaikkan di batch ini; bila laporan CI menunjukkan temuan detekt baru, periksa dulu apakah false positive sebelum menyentuh kode. Compose compiler 2.2.21 + Compose runtime 1.7.8 (BOM 2025.02.00) dan kotlinx-serialization 1.8.1 + plugin 2.2.21 juga hanya terbukti lewat CI.
NOT VERIFIED: kompilasi, KSP2 + Room, tes, detekt, SpotBugs terhadap bytecode Kotlin 2.2, lint (hanya CI); perilaku runtime di device. Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 0 pelanggaran, kompilator 0 peringatan, `lintDebug` 10 isu (tidak berubah).
Rollback: Kotlin/Compose/serialization 2.1.20, KSP 2.1.20-1.0.32, pulihkan blok `kotlinOptions` di dalam `android {}`.

## [LINT] NewerVersionAvailable: archunit 1.3.0 -> 1.5.1 -- Batch 1.0.56 (2026-12-01)

Laporan CI run 59 (commit 282333d = Batch 1.0.55, okio 3.18.2) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS, SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS, peringatan kompilator 0; `lintDebug` 0 error / 11 warning (12 -> 11, `okio` tertutup). Batch 1.0.55 VERIFIED CI.

- Dikerjakan SATU temuan: `archunit` 1.3.0 -> 1.5.1 (scope tes, `app/build.gradle.kts`), tepat versi yang disebut lint. Catatan rilis resmi ArchUnit 1.4.0-1.5.1 (dibaca 2026-12-01): dukungan class file Java 24-27, performa cek dependensi transitif, `JavaClass.isSealed()`/`getPermittedSubclasses()`, `ArchConditions.haveAnyDependenciesThat`; tanpa penghapusan API. API yang dipakai `ArchitectureTest` (`ClassFileImporter.importPath`, `JavaClasses.size()`, `ArchRule.evaluate`, `hasViolation()`, `failureReport.details`, `noClasses()`) tidak disebut berubah.
- Satu perubahan perilaku yang relevan: 1.5.0/1.5.1 menghitung tipe exception pada `catch` sebagai dependensi tipe. Aturan ArchUnit proyek dapat menemukan pelanggaran BARU bila ada `catch` yang menarik tipe dari lapisan terlarang (data/util/worker -> ui, ui -> DAO). Tes tetap report-only (tidak pernah gagal karena pelanggaran), jadi risikonya hanya angka `VIOLATIONS` di laporan; bila naik, cek detailnya sebelum menganggapnya bug.
- Berubah: hanya `app/build.gradle.kts` (1 angka versi + komentar) dan dokumen. Kode app, tes, workflow tidak berubah (209).

NOT VERIFIED: kompilasi, tes, ArchUnit 1.5.1 terhadap bytecode Kotlin proyek, dependensi transitif ArchUnit 1.5.1 (POM tak terjangkau sandbox). Harapan laporan CI: semua exit 0, 209 tes, ArchUnit 8 aturan 0 pelanggaran, kompilator 0 peringatan, `lintDebug` 10 isu (archunit tutup).
Rollback: `archunit` kembali ke 1.3.0.

## [LINT] NewerVersionAvailable: okio 3.17.0 -> 3.18.2 -- Batch 1.0.55 (2026-12-01)

Permintaan user: cicil temuan lint yang tidak butuh toolchain (pilihan 1): `okio` 3.18.2 di batch ini, `archunit` 1.5.1 di batch berikutnya. Laporan CI Batch 1.0.54 (rollback core-ktx) BELUM ada; selisih dependensi terhadap baseline hijau terakhir (run 56, Batch 1.0.52) HANYA `okio` (1.0.54 identik dengan run 56), jadi bila CI merah penyebabnya `okio`.

- Dikerjakan SATU temuan: `okio` 3.17.0 -> 3.18.2, tepat versi yang disebut lint (`NewerVersionAvailable`, `app/build.gradle.kts`). Catatan rilis resmi okio 3.18.0-3.18.2 (dibaca 2026-12-01): perbaikan dan fitur baru (base64 tanpa padding opsional, hex abaikan spasi, `readUInt()`/`writeUInt()`, `Source.limit()`, `ByteString.equals(other, constantTime)`, perbaikan WASI/Windows/Asset); tanpa perubahan pada API yang dipakai app (`Buffer`, `buffer()`, `sink()` di `UpdateRepository.kt`); dependensi kotlin-stdlib tidak berubah dari 3.17.0 (2.1.21).
- Bug base64 3.18.1 (encode tanpa padding untuk kode yang dikompilasi terhadap okio < 3.18 dan dijalankan di okio >= 3.18, termasuk OkHttp 4.12.0 yang dikompilasi terhadap okio 3.6.0) diperbaiki di 3.18.2 (itulah alasan target 3.18.2, bukan 3.18.1). App tidak memakai base64, Basic auth, maupun WebSocket.
- Berubah: hanya `app/build.gradle.kts` (1 angka versi + komentar) dan dokumen. Kode app, tes, workflow tidak berubah (209).

NOT VERIFIED: kompilasi, tes, lint (hanya CI); metadata Kotlin dan dependensi transitif okio 3.18.2 (POM tak terjangkau sandbox); unduh APK in-app (`UpdateRepository`) di device. Harapan laporan CI: semua exit 0, 209 tes, kompilator 0 peringatan, `lintDebug` 11 isu (okio tutup).
Rollback: `okio` kembali ke 3.17.0.

## [ROLLBACK] core-ktx 1.19.1 -> 1.15.0 -- Batch 1.0.54 (2026-12-01)

`build.yml` run 291 (commit f154506 = Batch 1.0.53, core-ktx 1.19.1) GAGAL di `:app:checkDebugAarMetadata` (4 isu AAR metadata, semuanya dari `androidx.core:core` dan `core-ktx` 1.19.1): (1) wajib compileSdk >= 37 (proyek: 36.1; AGP 8.13.2 merekomendasikan maks 36), (2) wajib AGP >= 9.1.0 (proyek: 8.13.2). Tidak ada kegagalan lain di log (kompilasi belum sampai).

- Penyebab di sisi saya: Batch 1.0.53 mengasumsikan syarat core 1.19.1 = compileSdk 36.1 (dari catatan rilis 1.18.0) dan menyatakan "syarat terpenuhi". Syarat AAR sebenarnya (compileSdk 37 + AGP 9.1.0) TIDAK tertulis di catatan rilis yang dibaca, dan POM/AAR tak terjangkau sandbox, jadi hanya CI yang bisa membuktikannya. Untuk kandidat AndroidX berikutnya, syarat AAR dianggap NOT VERIFIED sampai CI.
- Dikerjakan: rollback `core-ktx` 1.19.1 -> 1.15.0 (versi baseline hijau run 56) di `app/build.gradle.kts`. Tidak ada perubahan lain. core-ktx 1.19.1 dipindah ke Tahap 9d (AGP 9.2 + compileSdk 37; syarat AGP >= 9.1.0 terpenuhi di sana).
- Berubah: hanya `app/build.gradle.kts` (1 angka versi + komentar) dan dokumen. Kode app, tes, workflow tidak berubah (209).

NOT VERIFIED: kompilasi, tes, lint (hanya CI). Harapan laporan CI: sama dengan run 56 (semua exit 0, 209 tes, kompilator 0 peringatan, `lintDebug` 12 isu).
Rollback: tidak ada (Batch ini sendiri adalah rollback ke baseline run 56).

## [LINT] GradleDependency: core-ktx 1.15.0 -> 1.19.1 -- Batch 1.0.53 (2026-12-01)

Laporan CI run 56 (commit d252cbb = Batch 1.0.52, compileSdk 36.1) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS, SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS, peringatan kompilator 0; `lintDebug` 0 error / 12 warning (sama dengan run 55, tidak bertambah). Tahap 9b VERIFIED: platform `android-36.1` tersedia dan build/tes/SpotBugs lulus dengan compileSdk 36.1. Langkah sdkmanager tidak terbukti perlu (log langkahnya tidak ada di laporan); dibiarkan.

- Dikerjakan SATU temuan: `core-ktx` 1.15.0 -> 1.19.1, tepat versi yang disebut lint. Catatan rilis resmi `androidx.core` (dibaca 2026-12-01): 1.18.0 menaikkan compileSdk 36 -> 36.1 (terpenuhi sejak Batch 1.0.52); 1.19.0-alpha01 menggabungkan API Kotlin ke artefak `core` (`core-ktx` jadi artefak kosong, import `androidx.core.*` tidak berubah); 1.19.1 memperbarui dependensi `lifecycle-runtime` ke 2.10.0. Alasan penundaan di Batch 1.0.18 kini terpenuhi: 1.16 memakai anotasi nullness JSpecify (strict default di Kotlin 2.1+; proyek Kotlin 2.1.20) dan 1.17+ butuh language level Kotlin 2.0.
- Efek transitif: `lifecycle-runtime` ter-resolve 2.10.0 sementara deklarasi `lifecycle-*` 2.8.7 tetap (Gradle memilih versi tertinggi); lifecycle campuran 2.8.7/2.10.0, antarmuka kompatibel biner, perilaku di device NOT VERIFIED.
- API `androidx.core` yang dipakai app: `toUri`, `PackageInfoCompat`, `installSplashScreen`, `FileProvider`, `ContextCompat`, `NotificationManagerCompat`, `NotificationCompat`. Perubahan per API 1.16-1.19 belum diperiksa satu-satu; JSpecify strict bisa memunculkan galat/peringatan nullness di kompilasi (terdeteksi CI).
- Berubah: hanya `app/build.gradle.kts` (1 angka versi + komentar) dan dokumen. Kode app dan tes tidak berubah (209).

NOT VERIFIED: kompilasi (JSpecify), tes, lint (hanya CI); dependensi transitif core 1.19.1 (POM tak terjangkau sandbox); notifikasi, FileProvider (unduh/instal APK), splash, dan Uri di device. Harapan laporan CI: semua exit 0, 209 tes, peringatan kompilator 0, `lintDebug` 11 isu (core-ktx tutup).
Rollback: `core-ktx` kembali ke 1.15.0.

## [TOOLCHAIN] Tahap 9b: compileSdk 36 -> 36.1 -- Batch 1.0.52 (2026-12-01)

Laporan CI run 55 (commit a3f612e = Batch 1.0.51, AGP 8.13.2) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS, SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS, peringatan kompilator 0. AGP 8.13.2 ter-resolve dan terbangun. `lintDebug` 0 error / 12 warning: 7 `GradleDependency` lama (tidak berubah) + 5 BARU dari lint AGP 8.13 (bukan regresi kode): `OldTargetApi` (`app/build.gradle.kts:47`, targetSdk 36; sebab pasti NOT VERIFIED, DIDUGA lint 8.13 menganggap API lebih baru sebagai terbaru) dan `NewerVersionAvailable` x4: kotlinx-serialization-json 1.8.1 -> 1.13.0, okhttp 4.12.0 -> 5.5.1 (versi mayor), okio 3.17.0 -> 3.18.2 (sesuai caveat Batch 1.0.50: 3.18.x terbit 4 Sep 2026), archunit 1.3.0 -> 1.5.1 (tes saja). targetSdk TETAP 36; kandidat library baru di atas dikerjakan terpisah.

- Dikerjakan SATU variabel (9b): compileSdk 36 -> 36.1 (Android 16 QPR2). DSL resmi dokumentasi Android: `compileSdk { version = release(36) { minorApiLevel = 1 } }`; syarat AGP >= 8.13.0 (terpenuhi). Platform `android-36.1` dipasang eksplisit lewat `sdkmanager` di `build.yml` dan `android-artifact.yml` (langkah `continue-on-error`: bila gagal, build di bawahnya tetap menentukan lulus/gagal dan AGP mencoba unduh otomatis). Path `android.jar` SpotBugs: coba `android-36.1`, fallback `android-36`. core-ktx 1.19.1 TIDAK ikut (variabel terpisah, batch berikutnya).
- Berubah: `app/build.gradle.kts` (blok compileSdk), `config/spotbugs/spotbugs.gradle.kts` (path android.jar), 2 workflow (+1 langkah), dokumen. Kode app dan tes tidak berubah (209).

NOT VERIFIED: id paket `platforms;android-36.1` di sdkmanager runner, ketersediaan Build Tools yang diminta untuk compileSdk 36.1 (dokumentasi QPR2 menyarankan Build-Tools 36.x; default AGP 8.13 = 35.0.0), kompilasi, tes, lint (hanya CI). Harapan laporan CI: semua exit 0, 209 tes lulus, `lintDebug` 12 isu (tidak bertambah). Bila build gagal karena platform/Build Tools: kirim log; rollback di bawah.
Rollback: `compileSdk = 36`, hapus 2 langkah sdkmanager, kembalikan `android-36` di `spotbugs.gradle.kts`.

## [TOOLCHAIN] Tahap 9a: AGP 8.10.1 -> 8.13.2 -- Batch 1.0.51 (2026-12-01)

Laporan CI run 54 (commit 2b69086 = Batch 1.0.50) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS, SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS, peringatan kompilator 0; `lintDebug` 0 error / 7 warning (okio TUTUP, sesuai harapan). Kegagalan `build.yml` run 288 (plugin Kotlin 2.1.20 "was not found", retry ikut gagal) sementara: plugin ter-resolve normal di run 54 pada commit yang sama; penyebab NOT VERIFIED (pola run 255).

- Permintaan user: pilihan 1 = migrasi toolchain AGP 9.2 + compileSdk 37 untuk menutup 7 isu lint tersisa. Syarat AGP 9.2.0 (catatan rilis resmi, dibaca 2026-12-01): Gradle >= 9.4.1, Kotlin Gradle plugin >= 2.2.10 (9.2.1 menarik KGP 2.3.10), JDK 17, Build Tools 36.0.0, maks API 37.0. Dari toolchain sekarang (AGP 8.10.1, Gradle 8.14.8, Kotlin 2.1.20, KSP1, detekt 1.23.8) itu = beberapa variabel risiko sekaligus, jadi DIPECAH per langkah (aturan: satu variabel per batch, lanjut hanya setelah CI hijau): 9a AGP 8.13.2 -> 9b compileSdk 36.1 + core-ktx 1.19.1 -> 9c Kotlin >= 2.2.10 + KSP2 -> 9d Gradle 9.4.1 + AGP 9.2.x + compileSdk 37 + BOM/navigation/lifecycle.
- Dikerjakan SATU variabel (9a): `build.gradle.kts` (root) AGP 8.10.1 -> 8.13.2. Catatan rilis resmi AGP 8.13: Gradle minimum 8.13 (CI 8.14.8), JDK 17, Build Tools 35.0.0 (sama dengan 8.10), maks API 36.1 (min AGP untuk API 36.1 = 8.13.0); 8.13.2 menambah dukungan Kotlin 2.3 di R8. compileSdk TETAP 36; Kotlin, KSP, Compose, detekt, Gradle tidak berubah.
- Temuan riset (sumber AndroidX era `activity` 1.13.0; POM Maven NOT VERIFIED): `activity-compose` 1.13.0 TIDAK aman di toolchain sekarang: -> `navigationevent-compose` 1.0.0 -> Compose runtime/ui 1.9.2 (BOM 2025.02.00 menahan 1.7.8, Compose berpotensi tercampur) dan `activity` -> core-ktx >= 1.18.0-rc01 + lifecycle 2.9.4 (compileSdk 36.1). Jadi dikerjakan setelah 9b dan bersama BOM setara (Compose >= 1.9.2).
- Berubah: hanya `build.gradle.kts` (root; 1 angka versi + komentar) dan dokumen. Kode app, tes, workflow tidak berubah (209).

NOT VERIFIED: resolusi AGP 8.13.2 dari Maven Google (tidak terjangkau sandbox), kompilasi, tes, lint (hanya CI); lint AGP 8.13 membawa pemeriksaan baru: isu baru mungkin muncul (non-blocking, triase per titik). Harapan laporan CI berikutnya: semua exit 0, 209 tes lulus, `lintDebug` 7 isu (boleh bertambah bila lint baru menemukan hal baru).
Rollback: `com.android.application` kembali ke 8.10.1.

## [LINT] GradleDependency: okio 3.9.0 -> 3.17.0 -- Batch 1.0.50 (2026-12-01)

Permintaan user: lanjut cicil temuan `lintDebug`. Laporan CI run 53 (commit b38276e = Batch 1.0.49) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS, SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS, peringatan kompilator 0; `lintDebug` 0 error / 8 warning. Temuan `datastore-preferences` TUTUP (baris itu hilang dari laporan; build dan 209 tes lulus dengan 1.3.0). Total tetap 8 karena 1 temuan BARU: `GradleDependency` `okio` 3.9.0 -> 3.17.0 (`app/build.gradle.kts:213`).

- Dikerjakan SATU temuan: `okio` 3.9.0 -> 3.17.0, tepat versi yang disebut lint. Catatan rilis resmi okio 3.10.0-3.17.0 (dibaca 2026-12-01): tanpa perubahan pada API yang dipakai app (`Buffer`, `buffer()`, `sink()`, hanya di `UpdateRepository.kt`); perubahan breaking (3.14/3.15) hanya di `okio-fakefilesystem` yang tidak dipakai. 3.17.0 dibangun dengan Kotlin 2.2.21 (metadata 2.2.0, masih terbaca kompilator 2.1.20) dan sengaja menurunkan dependensi kotlin-stdlib ke 2.1.21 agar Okio dan Kotlin naik terpisah. okhttp 4.12.0 tetap (memakai okio 3.x).
- Mengapa baru muncul di run 53 dan mengapa 3.17.0, bukan 3.18.2 (terbaru, 4 Sep 2026): penyebab pasti NOT VERIFIED. Dugaan (belum terbukti, pola sama dengan `kotlinx-coroutines-test` di Batch 1.0.48): `datastore` 1.3.0 membawa okio transitif yang ter-resolve ke 3.17.0 dan lint menyarankan versi ter-resolve itu. Bila benar, okio efektif di run 53 sudah 3.17.0 dan perubahan ini hanya menyelaraskan angka deklarasi (tanpa perubahan perilaku). Bila lint kelak menyebut 3.18.x, itu temuan terpisah.
- Berubah: hanya `app/build.gradle.kts` (1 angka versi + komentar) dan dokumen. Kode app dan tes tidak berubah (209).

NOT VERIFIED: kompilasi Gradle penuh, tes, lint (hanya CI); metadata Kotlin dan dependensi transitif okio 3.17.0 (Maven tidak terjangkau sandbox); unduh APK in-app (`UpdateRepository`) di device; baca/tulis Rules dan Settings (datastore 1.3.0) di device. Harapan laporan CI berikutnya: `lintDebug` 7 isu (core-ktx, lifecycle x3, activity-compose, Compose BOM, navigation-compose).
Rollback: `okio` kembali ke 3.9.0.

## [LINT] GradleDependency: datastore-preferences 1.1.7 -> 1.3.0 -- Batch 1.0.49 (2026-12-01)

Laporan CI run 52 (commit 305208b = Batch 1.0.48) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS, SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS, peringatan kompilator 0; `lintDebug` 0 error / 8 warning (turun dari 9, sesuai prediksi): penghapusan `kotlinx-coroutines-test` terbukti menutup temuan barunya. Sisa 8 = semua `GradleDependency` cluster library.

- Dikerjakan SATU temuan: `app/build.gradle.kts:176` `androidx.datastore:datastore-preferences` 1.1.7 -> 1.3.0 (stabil terbaru, 21 Okt 2026). Dipilih karena terisolasi: catatan rilis resmi 1.2.0-1.3.0 hanya menambah fitur baru yang tidak dipakai app (`datastore-guava`, direct boot, `DataStore.Builder`, web storage, enkripsi Tink, tracing) dan perbaikan bug (R8 `UnsatisfiedLinkError`, pesan `CorruptionException` memuat path file); tanpa breaking change. App hanya memakai `preferencesDataStore(name = "prompt_vault_store")` + `.data` + `edit {}` + `*PreferencesKey` (38 titik pemakaian di 5 file: `MainActivity` dan 4 file `data/`), tanpa `DataStoreFactory`/`Builder`, jadi tidak ada API terdampak. Klaim lama "1.2.0 regresi 16 KB page size" tidak ditemukan di catatan rilis resmi.
- Berubah: hanya `app/build.gradle.kts` (1 angka versi + komentar) dan dokumen. Kode app/tes tidak berubah (209).
- TEMUAN PENTING untuk sisa lint (belum dikerjakan): catatan rilis resmi lifecycle menyatakan "Updates to the Compose `compileSdk` require a minimum AGP version of `9.2.0`" (lifecycle 2.11.0; 2.11.0-beta01: compileSdk Compose = API 37; 2.12.0-alpha03: 37.1). Toolchain proyek = AGP 8.10.1, compileSdk 36, Gradle 8.14.8. Jadi 4 temuan (Compose BOM 2026.11.01, navigation-compose 2.10.2, lifecycle-viewmodel-compose, lifecycle-runtime-compose 2.11.1) DIDUGA tertahan migrasi AGP 9.2 + compileSdk 37 (batch besar tersendiri, hanya atas permintaan eksplisit; dugaan belum dibuktikan CI). Kandidat tanpa ganti toolchain yang tersisa: activity-compose 1.13.0 dan core-ktx 1.19.1 (riset persyaratan per cluster dulu; core 1.18+ compileSdk 36.1).

NOT VERIFIED: kompilasi Gradle penuh, tes, lint (hanya CI); metadata Kotlin dan dependensi transitif datastore 1.3.0 (Maven Google tidak terjangkau sandbox); baca/tulis Rules dan Settings di device. Harapan laporan CI berikutnya: `lintDebug` 7 isu (tanpa `datastore-preferences`). Bila kompilasi gagal membaca metadata Kotlin library: rollback 1.1.7, tidak ada data yang tersentuh.
Rollback: `datastore-preferences` kembali ke 1.1.7 (format file preferences tidak diumumkan berubah di catatan rilis).

## [LINT] Hapus kotlinx-coroutines-test yang tidak dipakai (temuan GradleDependency baru) -- Batch 1.0.48 (2026-12-01)

Laporan CI run 51 (commit 5867938 = Batch 1.0.47) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS, SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS (0 dilewati), peringatan kompilator 0. Temuan `work-runtime-ktx` TUTUP (terbukti: baris itu tidak lagi ada di laporan; build dan 209 tes lulus dengan 2.12.0). Total lint tetap 9 isu karena 1 temuan BARU muncul: `GradleDependency` `kotlinx-coroutines-test` 1.8.1 -> 1.9.0 (`app/build.gradle.kts:224`, test-only; tidak ada di run 50).

- Penyebab temuan dihapus, bukan dinaikkan: `kotlinx-coroutines-test` dideklarasikan tetapi TIDAK dipakai (0 referensi `coroutines` di 20 file `app/src/test`; tidak ada rujukan di file build/CI/config lain). Menghapus menutup temuan dengan pasti dan tanpa risiko ke APK (preseden: Batch 1.0.10 menghapus `androidTestImplementation` tak terpakai karena lint yang sama).
- Mengapa baru muncul di run 51: penyebab pasti NOT VERIFIED. Dugaan (belum terbukti): `work-runtime` 2.12.0 membawa `kotlinx-coroutines` transitif yang ter-resolve ke 1.9.0, dan 1.9.0 = versi yang disarankan lint (lebih rendah dari rilis terbaru kotlinx-coroutines, jadi bukan hasil pencarian versi terbaru). Dengan dependensi dihapus, dugaan ini tidak lagi menentukan.
- Berubah: hanya `app/build.gradle.kts` (hapus 1 baris + komentar) dan dokumen. Kode app dan tes tidak berubah (209).

NOT VERIFIED: kompilasi/tes/lint (hanya CI). Harapan laporan CI berikutnya: `lintDebug` 8 isu, semuanya library cluster yang tersisa (core-ktx, lifecycle x3, activity-compose, Compose BOM, navigation-compose, datastore-preferences). Bila tes gagal resolve `kotlinx.coroutines.test`, ada tes yang memakainya lewat jalur tak terdeteksi grep: kembalikan baris dan naikkan ke 1.9.0.
Rollback: tambahkan `testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")` di bawah `junit`.

## [LINT] GradleDependency 1/9: work-runtime-ktx 2.10.0 -> 2.12.0 -- Batch 1.0.47 (2026-12-01)

Permintaan user: cicil temuan `lintDebug` satu per satu. Laporan CI run 50 (commit 8fd95f9 = Batch 1.0.46) HIJAU: semua exit Gradle 0, ArchUnit 8 aturan LULUS, SpotBugs 0, detekt 0, detekt typed 0, tes unit 209 LULUS (0 dilewati), peringatan kompilator 0; `lintDebug` 0 error / 9 warning, semuanya `GradleDependency`. Lint membandingkan dengan versi TERBARU, jadi tiap temuan hanya tertutup bila library dinaikkan tepat ke versi yang disebut lint (versi antara tidak menutup, terbukti di run 35).

- Dikerjakan SATU temuan: `app/build.gradle.kts:180` `androidx.work:work-runtime-ktx` 2.10.0 -> 2.12.0 (versi stabil terbaru, 23 Sep 2026). Dipilih dulu karena risikonya paling kecil dari 9: catatan rilis resmi 2.10.1-2.12.0 hanya memuat perbaikan bug (jaringan/constraint, foreground service berhenti saat ada pending command di 2.10.5, restart periodic work), minSdk library 23 -> 24 (proyek 26), compileSdk minimum 33 (proyek 36), tanpa syarat Kotlin/AGP, tanpa penghapusan API; API eksperimental baru (`work-analytics`) tidak dipakai. Pemakaian app (`CoroutineWorker`, `ForegroundInfo`, `Constraints`, `PeriodicWorkRequestBuilder`, `WorkInfo`) tidak berubah; manifest `SystemForegroundService` (`dataSync`, `tools:node="merge"`) tidak disentuh; app tidak memakai `Configuration.Provider`.
- Berubah: hanya `app/build.gradle.kts` (1 angka versi + komentar) dan dokumen.
- Sengaja DITUNDA (tiap cluster butuh batch sendiri setelah CI hijau): `core-ktx` (1.18+ menaikkan compileSdk ke 36.1; 1.19.1 menarik lifecycle-runtime 2.10.0), `datastore` 1.3.0 (menyentuh penyimpanan Rules/Settings), lifecycle x3, `activity-compose`, lalu BOM + navigation-compose (satu paket, terakhir).

Tes tetap 209. NOT VERIFIED: kompilasi Gradle penuh, tes unit, lint, SpotBugs (hanya CI); dependensi transitif POM `work-runtime` 2.12.0 (Maven Google tidak terjangkau sandbox); perilaku worker/foreground service di device. Harapan laporan CI berikutnya: `lintDebug` 8 isu (tanpa `work-runtime-ktx`); bila muncul isu baru dari lint bawaan WorkManager, triase per titik.
Rollback: `work-runtime-ktx` kembali ke 2.10.0.

## [FIX] Lag sumur blur: jalur blur dimatikan, kembali ke gradien -- Batch 1.0.46 (2026-12-01)

Laporan user (uji device Batch 1.0.45, Infinix X6855, Android 16, versionName 1.0.283): "Lagging doang. Efek tetap sama kek sebelum konfigurasi", yaitu blur nyata hanya menambah lag dan tampilan sumur tidak berbeda dari jalur gradien. Logcat tersaring `diag_logcat_20261201_094522` (23 baris) hanya memuat satu `Choreographer: Skipped 33 frames` saat startup (09:42:18) dan tidak ada baris jank saat scroll; log ini tidak membuktikan penyebab karena `Choreographer` hanya mencatat jank thread utama, bukan beban GPU/RenderThread. Keputusan memakai rollback cepat yang sudah dicatat di Batch 1.0.44.

- `ui/theme/InsetWellTokens.kt`: `BLUR_MIN_SDK` 31 -> 99 (di atas API rilis mana pun), jadi semua perangkat memakai jalur gradien 5 `drawRect` (perilaku Batch 1.0.35). KDoc diperbarui.
- `ui/components/InsetWell.kt`: hanya KDoc (menandai jalur blur tidak aktif); jalur blur DIBIARKAN utuh, tanpa perubahan logika.
- `InsetWellTokensTest.kt`: tes `blur path starts at API 31` diganti `blur path is disabled on every released API level` (`BLUR_MIN_SDK > 36`).

Tes tetap 209. Terverifikasi lokal: `scripts/preflight_check.sh` exit 0 (14/14). NOT VERIFIED: kompilasi Gradle penuh, tes unit, lint, SpotBugs (hanya CI), dan hilangnya lag di device (kotlinc tidak tersedia di sandbox ini, jadi tes token juga tidak dijalankan lokal).
Rollback: kembalikan `BLUR_MIN_SDK` ke 31 dan tes ke versi 1.0.45.

## [FIX] Build gagal Batch 1.0.44: import asFrameworkPaint salah -- Batch 1.0.45 (2026-12-01)

Laporan CI run 282 (versionName 1.0.282, commit 3481d2b = Batch 1.0.44): `:app:compileDebugKotlin` GAGAL dengan 1 error, `InsetWell.kt:20:37 Unresolved reference 'asFrameworkPaint'`. Penyebab (terbukti dari log): `asFrameworkPaint()` adalah fungsi MEMBER antarmuka `Paint`, bukan fungsi top-level, jadi `import androidx.compose.ui.graphics.asFrameworkPaint` tidak ada. Pemanggilan `asFrameworkPaint().maskFilter = ...` di dalam `Paint().apply { }` sudah benar dan tetap. Log tidak memuat error lain dan 0 peringatan `w:`; API baru lain di `InsetWell.kt` (`Outline`, `Path.addPath`, `drawIntoCanvas`, `CacheDrawScope`, `DrawResult`) tidak dilaporkan bermasalah.

- Berubah: hanya `ui/components/InsetWell.kt` (hapus 1 baris import). Tanpa perubahan perilaku; perilaku Batch 1.0.44 (lihat section di bawah) tidak berubah.
- Tes tidak berubah (209). Terverifikasi lokal: `scripts/preflight_check.sh` exit 0. NOT VERIFIED: kompilasi penuh, tes unit, lint, SpotBugs (tahap setelah compile tidak pernah jalan di run 282), tampilan dan jank di device.
Rollback: `InsetWell.kt` tidak perlu dikembalikan sendirian; rollback sumur blur = 4 file ke Batch 1.0.43 (lihat Batch 1.0.44).

## [TEMA] Sumur/cekung: blur nyata mengikuti bentuk (API 31+), batasan GPU lama dicabut -- Batch 1.0.44 (2026-12-01)

Permintaan eksplisit user: kembalikan teknik yang membuat kedalaman sumur/cekung realistis; beban GPU dipantau lewat logcat app (Diagnostik > Kumpulkan Logcat App), bukan dibatasi di kode. Profil sumur Batch 1.0.33-1.0.35 (`InsetWellTokens.profile`/`cardProfile`/`pressProfile`) sudah utuh di source dan TIDAK diubah; yang dikembalikan = teknik blur nyata yang sebelumnya dilarang demi anggaran GPU. Penyebab tampilan kurang realistis di jalur lama (terbukti dari kode): bayangan/rim berupa pita persegi yang di-clip ke bentuk, jadi pita atas+kiri bertumpuk di sudut kiri-atas (terlalu gelap), pita bawah+kanan bertumpuk di sudut kanan-bawah (terlalu terang), pita bertemu tegas (bukan mengikuti lengkung) di dua sudut lain, dan penumbra hanya 3 titik gradien.

- `ui/components/InsetWell.kt`: `Modifier.insetWell(profile, shape, depthScale)` (parameter `shape` baru, default `RectangleShape`). API 31+: bayangan dalam gelap (kiri-atas) dan rim terang (kanan-bawah) = bingkai even-odd (persegi luar dikurangi shape yang digeser) diburamkan `BlurMaskFilter`, jadi penumbra halus dan mengikuti sudut shape apa pun (Rectangle/Rounded/Generic). Di bawah API 31: 5 `drawRect` bergradien persis jalur Batch 1.0.35 (fungsi `bandedWell`). Path/paint/brush dihitung di `drawWithCache`; alas menerang tetap gradien.
- `ui/theme/InsetWellTokens.kt`: fungsi murni baru untuk jalur blur (`shadowOffsetPx`, `shadowBlurPx`, `rimOffsetPx`, `rimBlurPx`, `blurShadowAlpha`, `blurRimAlpha`, `frameMarginPx`) + konstanta `BLUR_MIN_SDK = 31`. Angka profil per tema tidak berubah; alpha jalur blur = profil x gain kecil (dibatasi 1) supaya tepi buram setara kekuatan profil.
- `ui/components/TactileSurface.kt` dan `ui/components/GroupedListRow.kt`: hanya meneruskan `shape` ke `insetWell` (kartu/kontrol memakai shape Surface; baris tekan memakai `MaterialTheme.shapes.small`).
- GPU: API 31+ tiap sumur = 1 `drawRect` alas + 2 path buram (tanpa `RenderEffect`, tanpa layer offscreen). Biaya nyata NOT VERIFIED: ukur lewat Diagnostik > Kumpulkan Logcat App (baris `Choreographer`/`HWUI`) dan `adb shell dumpsys gfxinfo`.

Tes 209 (+6 di `InsetWellTokensTest`, total 17 kelas ini). Terverifikasi lokal: token murni + 17 tes lulus dengan kotlinc 2.1.20 nyata (stub JUnit); `InsetWell.kt`, `TactileSurface.kt`, `GroupedListRow.kt` tanpa error sintaks selain referensi pustaka Compose; `scripts/preflight_check.sh` exit 0 (14/14). NOT VERIFIED: kompilasi Gradle penuh (CI), tampilan dan jank di device, kebenaran API Compose `asFrameworkPaint`/`Path.addPath`/`Outline` (hanya dibaca dari pustaka, belum dikompilasi).
Rollback cepat tanpa mengembalikan file: naikkan `InsetWellTokens.BLUR_MIN_SDK` (mis. 99) supaya semua perangkat memakai jalur gradien (tes `blur path starts at API 31` ikut disesuaikan). Rollback penuh: 4 file ke Batch 1.0.43 (`InsetWell.kt`, `InsetWellTokens.kt`, `TactileSurface.kt`, `GroupedListRow.kt`) + `InsetWellTokensTest.kt`.

## [FITUR] Tema Midnight Forest (gaya ke-6, ornamen khas, hemat GPU) -- Batch 1.0.43 (2026-12-01)

Permintaan eksplisit user: tema baru "Midnight Forest" dengan ornamen khas dan tidak membebani GPU. Pola dan anggaran GPU sama dengan Cosmic Orange (Batch 1.0.37-1.0.39): pekerjaan mahal dikerjakan SEKALI, tiap frame hanya menempel hasilnya.

- Pilihan baru "Midnight Forest" di Home > Tampilan (`ThemeStyleOption.MIDNIGHT_FOREST`, kompatibel mundur; nilai tersimpan yang tak dikenal jatuh ke default).
- Palet hijau-hitam dingin: primary pakis, secondary cahaya bulan biru-pucat, tertiary kuning kunang-kunang (peringatan), aksen ke-4 foxglove. Typography/shapes tetap M3. Kontras dihitung W3C: teks utama >= 11,06:1, teks sekunder >= 7,02:1 di semua permukaan, worst-case ornamen >= 5,15:1.
- Latar (`forestBackdrop`, SATU layer offscreen statis, 14 op gambar, 1 blit per frame): bulan berbayang kiri-atas sebagai sumber cahaya tunggal (searah sumur/bevel kartu), tiga lapis siluet pinus (jauh terang -> dekat gelap, perspektif udara) dengan kabut tipis, kunang-kunang dan bintang statis.
- Kartu (`forestCardOrnament`, hanya `VaultCard`): sulur pakis + kilau foxfire + kunang-kunang kanan-atas, pinus mini kanan-bawah; 3 sprite prarender per densitas (< 2 MB di 4x), maks 2 `drawImage` per kartu. Border kartu = rim cahaya bulan (`ForestRimBrush`).
- Tanpa blur/RenderEffect/shadow native/animasi/sensor; kunang-kunang sengaja tidak beranimasi.
- Berubah (8 file kode, karena nilai enum baru = kontrak data): `SettingsRepository.kt`, `Theme.kt`, `InsetWellTokens.kt`, `ThemeStyleToggle.kt`, `strings.xml`, `TactileSurface.kt`, `MainActivity.kt`, file baru `ForestTokens.kt`; tes baru `ForestTokensTest.kt`.

Tes 203 (+19). Terverifikasi lokal: bagian murni `ForestTokens` + 19 tes baru + 11 tes `InsetWellTokensTest` lulus dengan kotlinc 2.1.20 nyata (stub JUnit); 4 file Compose 0 error sintaks (hanya referensi pustaka). CI dan device NOT VERIFIED (kompilasi Gradle penuh hanya di CI).
Rollback: 7 file di atas ke Batch 1.0.42 + hapus `ForestTokens.kt` dan `ForestTokensTest.kt`.

## [FIX] SpotBugs GroupedListRow + batas capture logcat naik -- Batch 1.0.42 (2026-12-01)

Permintaan user: beresin temuan SpotBugs dan naikkan max capture logcat app. Laporan CI run 45 (Batch 1.0.41) hijau: semua exit Gradle 0, ArchUnit 8 aturan LULUS, detekt 0, detekt typed 0, tes unit 181 LULUS, lintDebug 0 error / 9 `GradleDependency`, peringatan kompilator 0; SpotBugs 2 temuan.

- SpotBugs: 2x `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` di `GroupedListRow.kt:51` (`val pressed by interactionSource.collectIsPressedAsState()`) = artefak Compose `remember { MutableInteractionSource() }` (`Composer.rememberedValue()` bertanda nullable), pola yang sama dengan `TactileSwitch:64` dan `HomeScreen:208` yang sudah disaring blok G. `GroupedListRow` baru memakai state tekan sejak Batch 1.0.35 sehingga belum ada di daftar kelas blok G. `config/spotbugs/exclude.xml`: `GroupedListRow` ditambahkan ke regex blok G (hanya pola itu, hanya kelas itu); bukti per titik di komentar file. Tidak ada kode app yang berubah untuk ini.
- Logcat Diagnostik: batas karakter hasil 190.000 -> 300.000 (UTF-16 = ~600 KB, di bawah buffer Binder ~1 MB), batas baris service 5.000 -> 10.000, permintaan baris app 2.000 -> 10.000. Penyaring `isAppStatusLine`, retensi 50 file, kontrak AIDL tidak berubah.
- Pengaman: bila panggilan pertama melempar exception (mis. balasan melewati buffer Binder), `DiagnosticCaptureStore.capture` mengulang SEKALI dengan 1.500 baris (`LOGCAT_FALLBACK_LINES`) supaya capture tidak hilang total.
- Service Shizuku versi 3 -> 4 supaya proses lama dengan batas lama tidak dipakai ulang.
- Berubah (5 file kode/tes + config): `DiagnosticCommands.kt`, `DiagnosticCaptureStore.kt`, `ShizukuManager.kt`, `DiagnosticCommandsTest.kt`, `DiagnosticCaptureStoreTest.kt`, `config/spotbugs/exclude.xml`.

Tes 184 (+3). Terverifikasi lokal: `DiagnosticCommands` + 25 tes diagnostik lulus dengan kotlinc 2.1.20 nyata (stub JUnit); `DiagnosticCaptureStore.kt` dan `ShizukuManager.kt` 0 error sintaks (hanya referensi pustaka Android/Shizuku); `exclude.xml` well-formed dan regex diuji terhadap nama kelas; `scripts/preflight_check.sh` exit 0. Kompilasi Gradle penuh, SpotBugs, dan uji device = NOT VERIFIED (hanya CI/user).
Rollback: 5 file kode/tes di atas ke Batch 1.0.41; exclude.xml: kembalikan regex blok G ke `components\.TactileSwitch`.

## [UX] Diagnostik: satu tombol, logcat disaring ke status app sendiri -- Batch 1.0.41 (2026-12-01)

Laporan user (uji device Batch 1.0.40): "Saya gak suruh bikin dua tombol. Cukup 1 saja logcat yang disaring khusus informasi, status app Sortify itu sendiri". Bukti dari file hasil uji: `diag_logcat` (18 baris) seluruhnya kebisingan sistem/OEM pada pid app (BLASTBufferQueue, ViewRootImpl, InsetsController, ImeTracker, event sentuh, tag Transsion), tanpa satu pun baris milik app; `diag_perm` (405+56 baris dumpsys/appops) tidak diminta.

- Tombol "Kumpulkan Perizinan (dumpsys)" dihapus beserta jalurnya: `collectPermissionDump` (AIDL + service), perintah `dumpsys package` / `cmd appops get`, `Kind.PERMISSIONS`. Tersisa SATU tombol "Kumpulkan Logcat App". File `diag_perm_*` lama tetap muncul di daftar dan ikut hitungan FIFO 50.
- Logcat disaring DI SERVICE (`DiagnosticCommands.isAppStatusLine`) sebelum dibatasi ukuran: semua baris W/E/F/A dari pid app disimpan; baris V/D/I hanya bila tag termasuk status app: crash (`AndroidRuntime`, `System.err`, `StrictMode`), kinerja (`Choreographer`, `HWUI`, `OpenGLRenderer`), GC/JIT (`ART`/`art` dan tag nama proses 15 karakter terakhir, mis. `ter.promptvault`), `WM-*`, `Shizuku*`, `CrashLogger`. Penanda buffer dan baris kosong dibuang; baris non-threadtime (galat logcat sendiri) tetap disimpan.
- Audit: header hasil memuat catatan filter dan `filteredOut=<jumlah>`; bila tidak ada baris yang lolos, ditulis baris penjelas (bukan file kosong). Batas ukuran (5.000 baris / 190.000 karakter) kini dihitung atas baris yang lolos saring.
- Kontrak IPC: `collectLogcat(pid, maxLines, packageName)` (parameter ditambah, divalidasi regex), `collectPermissionDump` dihapus; user-service Shizuku versi 2 -> 3.
- Berubah (8 file kode/tes + `strings.xml`): `IFileOpsService.aidl`, `FileOpsUserService.kt`, `ShizukuManager.kt`, `DiagnosticCommands.kt`, `DiagnosticCaptureStore.kt`, `DiagnosticsScreen.kt`, `DiagnosticCommandsTest.kt`, `DiagnosticCaptureStoreTest.kt`.

Tes 181 (+9): penyaring diuji dengan baris nyata dari `diag_logcat` user (semua terbuang) dan baris status (Choreographer, GC proses, WM-, Shizuku, W/E/F tetap lolos), `BoundedLines`/`runSection` dengan filter. Terverifikasi: `DiagnosticCommands` + 27 tes diagnostik (termasuk `DiagnosticCaptureStoreTest`, bagian murni) dikompilasi dan lulus dengan kotlinc 2.1.20 nyata (stub JUnit); service/store/layar lolos cek sintaks (hanya error referensi pustaka); preflight 0 gagal. NOT VERIFIED: build penuh (CI), perilaku di device. Batas: app hanya memanggil `Log.*` di `CrashLogger`, jadi status scan/worker app tidak muncul di logcat; yang tampil hanya peringatan/error dan sinyal kinerja proses.
Rollback: 8 file di atas ke Batch 1.0.40 (+ `strings.xml`).

## [FITUR] Diagnostik: pengumpulan logcat app + dumpsys perizinan via Shizuku -- Batch 1.0.40 (2026-12-01)

Permintaan eksplisit user: menu pengumpulan logcat app dan monitoring perizinan dumpsys via Shizuku di tab Diagnostik, untuk melihat apa yang memberatkan performa. Murni PENGUMPULAN: snapshot sekali jalan per ketukan tombol, bukan streaming, tanpa jadwal/pemantauan latar belakang. Aturan pinned #4 (DISCONTINUED) tidak dicabut; batch ini sah karena diminta eksplisit.

- Kartu baru "Pengumpulan Performa (n/50)" di `DiagnosticsScreen`: tombol "Kumpulkan Logcat App" dan "Kumpulkan Perizinan (dumpsys)" (aktif hanya saat Shizuku READY), status hasil, daftar hasil (ketuk = pratinjau 12.000 karakter pertama; file lengkap utuh).
- Logcat: `logcat -d -v threadtime --pid=<pid app>` (hanya proses app ini; baris TERBARU dipertahankan, maks 5.000 baris / 190.000 karakter). Perizinan: `dumpsys package <paket>` lalu `cmd appops get <paket>` (baca-saja; baris PERTAMA dipertahankan).
- Hasil tersimpan di `Documents/PromptVault/diagnostics/diag_<jenis>_<waktu>_<id>.txt` via MediaStore (pola `CrashLogger`). Retensi FIFO maksimal 50 file: yang tertua dihapus saat file baru tersimpan (hanya penghapusan yang berhasil dihitung).
- Kontrak IPC: `IFileOpsService.aidl` + `collectLogcat(pid, maxLines)` dan `collectPermissionDump(packageName)` (ditaruh paling akhir, nomor transaksi lama tidak bergeser); `ShizukuManager` versi user-service 1 -> 2. Perintah di-hardcode di service (whitelist), nama paket divalidasi regex, tiap perintah timeout 10 detik, keluaran dibatasi karena batas Binder ~1 MB. Kegagalan service dikembalikan sebagai stacktrace mentah.
- File baru: `shizuku/DiagnosticCommands.kt` (logika murni + eksekusi proses), `util/DiagnosticCaptureStore.kt` (penyimpanan, FIFO, orkestrasi). Berubah: AIDL, `FileOpsUserService.kt`, `ShizukuManager.kt`, `DiagnosticsScreen.kt`, `strings.xml`. Total 8 file kode/tes karena kontrak IPC berubah.

Tes +18 (total 172): `DiagnosticCommandsTest` (validasi paket, perintah satu-kali, batas buffer, eksekusi proses `/bin/sh`, timeout) dan `DiagnosticCaptureStoreTest` (nama file, FIFO, pratinjau). Terverifikasi: bagian murni + 18 tes JVM lulus dengan kotlinc 2.1.20 nyata (stub JUnit); service/store/layar lolos cek sintaks kotlinc (hanya error referensi pustaka); preflight 14/14. NOT VERIFIED: build penuh (CI), perilaku Shizuku/logcat/dumpsys di device, MediaStore di device.
Rollback: AIDL, `FileOpsUserService.kt`, `ShizukuManager.kt`, `DiagnosticsScreen.kt`, `strings.xml` ke Batch 1.0.39; hapus `DiagnosticCommands.kt`, `DiagnosticCaptureStore.kt`, dan 2 tesnya.

## [PERF] Cosmic Orange: perbaikan stutter saat scroll -- Batch 1.0.39 (2026-11-30)

Laporan user: scroll stutter di gaya Cosmic Orange. Penyebab (analisis, BELUM diprofil di device): "statis di `drawWithCache`" hanya membuat objek dibangun sekali, tetapi display list tetap DIEKSEKUSI ULANG tiap frame scroll. Tiap frame latar menjalankan 23 op (dua gradien radial hampir layar penuh + beberapa goresan path ber-shader) dan tiap kartu menjalankan sampai 9 op (2 gradien, 3 path berstroke, bola, cincin). Jumlah op kecil menyesatkan; yang mahal adalah isi piksel dan tessellation yang berulang.

- Prinsip baru: kerja mahal SEKALI, tiap frame hanya menempel hasilnya.
- Latar: `cosmicBackdrop()` sekarang layer offscreen (`graphicsLayer` Offscreen) yang dirender sekali oleh GPU; tiap frame 1 blit tekstur. Dipasang sebagai sibling `Surface` di `MainActivity` (Box + node tersendiri), BUKAN modifier Surface: bila menempel di Surface, seluruh isi layar ikut masuk layer dan terrender ulang tiap frame. Gaya lain tidak mendapat node tambahan.
- Kartu: `cosmicCardOrnament()` sekarang `drawImage` sprite `ImageBitmap` prarender sekali per densitas (kanan-atas: kilau + rasi + planet mini bercincin; kanan-bawah: busur orbit + bulan). FULL = 2 gambar, GLOW = 1, kartu pendek = 0. Tanpa shader/path/goresan langsung per kartu per frame. Kilau ungu kiri-bawah dibuang (nilai visual kecil). Sprite total sekitar 1 MB, dibangun saat kartu pertama digambar.
- Tampilan 3D (bola berbayang, cincin depan/belakang, cakrawala, bevel border, planet mini) dipertahankan.
- Hanya `MainActivity.kt`, `ui/theme/CosmicTokens.kt`, `CosmicTokensTest.kt`, dan docs yang berubah.

Tes 154 total (hapus 3 tes glow-radius yang kodenya dibuang; +3 tes sprite: ukuran piksel, muat rasi/busur, anggaran memori). Terverifikasi: bagian murni + 25 tes JVM lulus dengan kotlinc 2.1.20 nyata (stub JUnit); `CosmicTokens.kt` dan `MainActivity.kt` lolos cek sintaks (hanya error referensi pustaka); preflight. NOT VERIFIED: build penuh (CI), kelancaran scroll dan tampilan di device.

## [TEMA] Cosmic Orange: efek 3D statis, tetap ringan di GPU -- Batch 1.0.38 (2026-11-30)

Permintaan eksplisit user: efek 3D terasa, tetap ringan di GPU. Hanya `ui/theme/CosmicTokens.kt` + `CosmicTokensTest.kt` + docs yang berubah; tidak ada file lain, tidak ada enum/kontrak baru.

- Prinsip: kedalaman lewat isyarat statis dengan SATU arah cahaya (kiri-atas) di semua objek. Tanpa sensor, animasi, parallax runtime, blur, RenderEffect, layer offscreen, atau bitmap runtime.
- Latar: planet kanan atas jadi bola berbayang (badan + terminator gelap kanan-bawah + kilap spekular + atmosfer bercahaya), cincin terbelah depan/belakang dengan cakram penutup sehingga cincin lewat di belakang dan di depan bola, bulan berbentuk bola, dan cakrawala planet raksasa di dasar layar (isi gelap + tepi bercahaya) sebagai lapisan terdekat di depan planet kecil di depan bintang.
- Kartu: border jadi bevel (kilap putih-hangat di sudut kiri-atas -> oranye -> ungu redup -> transparan), planet mini bercincin (bola berbayang) di rasi kanan atas.
- GPU: latar 23 op (dari 14), kartu maks 9 op (dari 7), semua statis di `drawWithCache`; tiap op hanya menyentuh areanya sendiri (cakrawala ~40-90dp terbawah).
- Kontras dihitung ulang: kilap planet dibatasi alpha 0,09 (teks sekunder 4,61:1, ikon primary 3,63:1 di titik terburuk); cakrawala: teks sekunder 6,23:1, FAB oranye 4,91:1; isi cakrawala menggelapkan (11,16:1).

Tes +1 (total 154). Terverifikasi: bagian murni + 25 tes JVM lulus dengan kotlinc 2.1.20 nyata (stub JUnit); `CosmicTokens.kt` lolos cek sintaks (hanya error referensi pustaka); preflight. NOT VERIFIED: build penuh (CI), tampilan 3D di device, performa scroll di device.

## [TEMA] Gaya baru Cosmic Orange (latar + kartu berornamen, hemat GPU) -- Batch 1.0.37 (2026-11-30)

Permintaan eksplisit user: tema baru "Cosmic Orange", lengkap dengan ornamen khas di background maupun kartu, dilarang keras membebani GPU. Aturan pinned #4 (DISCONTINUED) tidak dicabut; batch ini sah karena diminta eksplisit.

- `data/SettingsRepository.kt`: `ThemeStyleOption.COSMIC_ORANGE` (gaya ke-5, kompatibel mundur; `valueOf` fallback tidak berubah). `res/values/strings.xml` + `ui/components/ThemeStyleToggle.kt`: baris saklar ke-5.
- `ui/theme/CosmicTokens.kt` (BARU): token murni (medan bintang LCG deterministik, tingkat ornamen kartu, batas alpha), palet (ungu-hitam hangat; oranye `0xFFFF8F40`, ungu nebula, emas surya, pink pulsar), `Modifier.cosmicBackdrop()` dan `Modifier.cosmicCardOrnament()`.
- `ui/theme/Theme.kt`: `CosmicOrangeColors` + `CosmicExtra`; `background` TRANSPARAN sehingga semua Scaffold/Surface tembus ke latar yang digambar sekali di root; typography/shapes tetap M3. `MainActivity.kt`: pasang `cosmicBackdrop()` di Surface root hanya saat gaya aktif.
- `ui/components/TactileSurface.kt`: cabang MATERIAL3 dipakai ulang untuk Cosmic (border default `CosmicRimBrush`); ornamen kartu hanya `well && !recessed`, digambar DI BAWAH sumur. `ui/theme/InsetWellTokens.kt`: profil sumur Cosmic (kontrol 7dp, kartu 11dp).
- Latar: nebula oranye + ungu, planet bercincin redup kanan atas, 2 busur orbit + 2 bulan, 86 bintang (3 tingkat), 6 kilau. Kartu: rasi bintang bergaris tipis kanan atas, kilau nebula 2 pojok, busur orbit kanan bawah.
- GPU: statis, di-cache per ukuran (`drawWithCache`); latar 14 op, kartu maks 7 op, tiap op hanya menyentuh area sendiri. Tanpa blur/RenderEffect/offscreen layer/animasi/bitmap runtime.
- Kontras WCAG dihitung (rumus W3C): teks utama >= 12,5:1, sekunder >= 7,96:1 di semua permukaan; worst-case ornamen kartu 5,54:1, latar (planet di atas nebula) 5,80:1; ikon primary di atas planet 4,58:1; on-color >= 6,68:1.

Tes +13 (`CosmicTokensTest`, total 153); `InsetWellTokensTest` otomatis mencakup gaya baru. Terverifikasi: bagian murni `CosmicTokens` + `InsetWellTokens` + 24 tes (13 baru + 11 lama) dikompilasi dan lulus dengan kotlinc 2.1.20 nyata (stub JUnit); 7 file Compose lolos cek sintaks kotlinc (hanya error referensi pustaka); preflight 14/14. NOT VERIFIED: kompilasi penuh (CI), tampilan di device, kontras ornamen di device, kosmetik transisi NavHost (isi dua layar bertumpuk 180-220 ms karena latar transparan).
Rollback: 8 file ke Batch 1.0.36 (lihat PROJECT_STATE > Risiko terbuka #10) + hapus `CosmicTokens.kt` dan `CosmicTokensTest.kt`.

## [DOCS] Restrukturisasi PROJECT_STATE (live state only) -- Batch 1.0.36 (2026-11-30)

Permintaan eksplisit user: "restrukturisasi terhadap project_state". Batch ini HANYA dokumen: kode aplikasi, build, dan workflow = Batch 1.0.35 (section di bawah), tidak ada yang berubah. Aturan pinned #3 (tanpa ZIP docs-only) tidak dicabut; batch ini sah karena diminta eksplisit.
Masalah: `PROJECT_STATE.md` menumpuk (29,9 KB): narasi verifikasi per batch (urutan tidak descending), tangga toolchain yang sudah selesai, risiko #1 dengan sub-butir (a)-(j) bercampur butir yang sudah gugur, riwayat rollback per library yang sudah ada di komentar gradle.

- `PROJECT_STATE.md` 29,9 KB -> 19,2 KB, 10 section: `[RESUME POINT]` (satu baris, 192 karakter < batas potong CI 200), aturan pinned (isi 1-4 TIDAK diubah), Status verifikasi (descending), Konfigurasi (pin saat ini saja), Keputusan aktif, Rencana toolchain, Risiko terbuka (9 butir, digabung per area dengan checklist uji device), Sisa lint, Peta kode, Arsip.
- `docs/archive/RIWAYAT_PROJECT_STATE.md`: section baru di paling atas (tabel tangga toolchain tahap 1-8 + run CI, riwayat verifikasi CI run 28-35, digest Batch 1.0.29-1.0.35, risiko lama yang gugur). Teks lengkap lama: Git/ZIP Batch 1.0.35.
- `README.md`: deskripsi arsip disesuaikan (1 baris).
- Dicocokkan dengan sumber sebelum ditulis: pin toolchain/library (`build.gradle.kts`, `app/build.gradle.kts`), `minSdk`/`targetSdk`/`compileSdk`, Room v1, 8 aturan ArchUnit, 140 `@Test` (grep), nama artifact/retensi/runner/retry di workflow, penanda manifest (`launchMode`, portrait, predictive back, properti opt-out), keberadaan file Kotlin yang disebut, 0 berkas `.java`, `DEFAULT_SCAN_CONCURRENCY` = 6.
- Koreksi isi lama: run CI work-runtime-ktx 2.10.0 = 21 (bukan 22; sesuai CHANGELOG 1.0.18); klaim "cadangan vault ditimpa tiap daftar rule berubah" dipersempit ke yang terbukti dari kode (`VaultConfigBackup.writeBackup` hapus lalu tulis); "Batch 1.0.22 belum diuji CI" dihapus (kodenya terbangun di run 27+); sisa lint dibuat konsisten (naik ke versi antara tidak mengurangi temuan).

Terverifikasi: `scripts/preflight_check.sh` 0 gagal (13 butir lulus + butir 7 review manual); format `[RESUME POINT]` terbaca oleh awk `android-artifact.yml` baris 338 (192 karakter). NOT VERIFIED: tidak ada (tanpa perubahan kode); status CI dan device Batch 1.0.32-1.0.35 tetap NOT VERIFIED (lihat section di bawah).
Rollback: kembalikan `PROJECT_STATE.md`, `README.md`, `docs/archive/RIWAYAT_PROJECT_STATE.md`, dan section ini ke Batch 1.0.35.

## [TEMA] Sumur kartu dipertegas + efek tekan baris menu -- Batch 1.0.35 (2026-11-30)

Laporan user: "kartu masih aja datar, saat di-press cuma ripple". Penyebab (terbukti dari simulasi piksel dengan warna asli, `0xFF181A20` di atas latar `0xFF0D0E12`): sumur 1.0.34 memakai profil kontrol kecil x1.5, jadi bayangan hitam hanya turun ~10-25 level dari isi kartu dan tepi atas/kiri justru LEBIH GELAP dari latar (kartu menyatu dgn latar); shadow native + gradien fill Neumorphism dibuang untuk kartu, jadi tak ada isyarat kedalaman lain. Tekan: baris menu Home (`GroupedListRow`) hanya ripple `LocalIndication`.

- `ui/theme/InsetWellTokens.kt`: `cardProfile(style)` (profil khusus kartu: bayangan 8-14dp pekat 0.80-0.95, rim 0.24-0.38, alas menerang 0.08-0.12 ke kanan-bawah, urutan Neumorphism > Glass > Material3 > Cupertino) dan `pressProfile(style)` (turunan kartu, kedalaman x0.7, tanpa angkat alas). `CARD_DEPTH_SCALE` dihapus. Profil kontrol kecil (`profile`) TIDAK berubah. Simulasi: selisih bayangan ~10-25 -> ~25-36 level, rim ~13-41 -> ~35-69 level; kontras teks sekunder di alas terterang tetap ~7:1.
- `ui/components/TactileSurface.kt`: `well` kini memakai `cardProfile` (bukan profil kontrol x1.5). `ui/components/InsetWell.kt`: hanya KDoc.
- `ui/components/GroupedListRow.kt`: tekan = baris "tenggelam": alas digelapkan 16% + `insetWell(pressProfile)` + isi turun 1dp, area tekan diinset 8dp dan di-clip ke bentuk tema; ripple dilepas (`indication = null`). Padding total isi tetap (16 horizontal, 13 vertikal), indent garis pemisah 58dp tidak bergeser.
- GPU: tetap 5 `drawRect` bergradien di-cache per kartu; saat tekan 1 sumur kecil + 1 `background`. Tanpa blur/RenderEffect/shadow native/layer offscreen.

Tes: `InsetWellTokensTest` 7 -> 11 (harapan seluruh proyek 140). Terverifikasi: token + 11 tes dikompilasi dan lulus dengan kotlinc 2.1.20 nyata; 3 file Compose lolos cek sintaks kotlinc (hanya error "referensi tidak ditemukan"); preflight 14/14. NOT VERIFIED: kompilasi penuh (CI), tampilan dan rasa tekan di device, kontras teks di tepi kiri/atas kartu.
Rollback: 4 file ke Batch 1.0.34 (`InsetWellTokens.kt`, `TactileSurface.kt`, `InsetWell.kt`, `GroupedListRow.kt`) + tes.

## [TEMA] Sumur realistis juga untuk KARTU (VaultCard) -- Batch 1.0.34 (2026-11-30)

Laporan user: "kartu tetap datar, di mana efeknya?". Penyebab (terbukti dari kode): Batch 1.0.33 hanya memasang sumur di permukaan `recessed` (track SegmentedControl, track switch OFF, grabber pill, tombol Scan saat ditekan). `VaultCard`, yang dipakai di semua layar, adalah permukaan TIMBUL (`recessed=false`) sehingga tidak tersentuh. Salah cakupan, bukan bug render.

- `ui/components/TactileSurface.kt`: parameter opt-in baru `well` (default `false`, 0 dampak ke pemanggil lain). `well = true` = permukaan timbul diperlakukan sebagai sumur di SEMUA gaya: `insetWell` digambar di belakang konten, shadow luar dan tonal elevation 0 (kartu "terukir" ke latar), kedalaman x`InsetWellTokens.CARD_DEPTH_SCALE` (1.5, tetap dibatasi 42% sisi terpendek). Warna, alpha glass, border default M3 (glint)/Cupertino (hairline)/Glass, dan tumpukan kartu Neumorphism TETAP seperti kartu; Neumorphism tanpa border platinum (sama seperti `recessed`).
- `ui/components/VaultCard.kt`: `well = true` -> semua kartu (Home, Settings, Statistik, Diagnostik, Log Aktivitas, RuleCard, Panduan, dst) mendapat sumur. TIDAK berubah: kotak ikon, banner, dialog, ThemeStyleToggle, kontrol kecil.
- `ui/components/InsetWell.kt`: parameter `depthScale` (default 1). `ui/theme/InsetWellTokens.kt`: `CARD_DEPTH_SCALE`. Anggaran GPU sama dengan 1.0.33: 5 `drawRect` bergradien per kartu, di-cache, tanpa blur/RenderEffect/offscreen layer; shadow native 14dp kartu Neumorphism dan 2 layer gradien fill penuh justru dihapus untuk kartu.

Tes +1 (`InsetWellTokensTest`, total 7; harapan seluruh proyek 136). Terverifikasi: token + 7 tes dikompilasi dan lulus dengan kotlinc nyata; 3 file Compose lolos pengecekan sintaks kotlinc (hanya error "referensi tidak ditemukan" karena pustaka Compose tidak ada di sandbox). NOT VERIFIED: kompilasi penuh (CI), tampilan di device, kontras teks kartu di dekat tepi kiri/atas.
Rollback: 4 file ke Batch 1.0.33 (`TactileSurface.kt`, `VaultCard.kt`, `InsetWell.kt`, `InsetWellTokens.kt`).

## [TEMA] Efek sumur/cekung realistis di semua tema -- Batch 1.0.33 (2026-11-29)

Permintaan user: kedalaman sumur/cekung realistis ala Neumorphism, berlaku di SEMUA tema, tidak membebani GPU, dan bukan pencahayaan murahan yang menyatu dengan latar. Sebelumnya `recessed` hanya gradien fill terbalik (Neumorphism) atau fill lebih gelap tanpa cahaya (3 tema lain); di fill sangat gelap (`SurfaceContainerLowest` 0xFF090A0C, AMOLED) itu nyaris tak terbaca.

- Teknik: cahaya dari kiri-atas. Tepi atas dan kiri = bayangan dalam yang meluruh (3 titik gradien, seperti penumbra); tepi bawah dan kanan = rim terang bibir sumur; alas menerang pelan ke kanan-bawah (kecil, supaya sumur tetap lebih gelap dari kartu sekitarnya). Kontras datang dari arah cahaya + rim, bukan dari fill yang digelapkan, jadi tetap terbaca di fill hampir hitam.
- GPU: 5 `drawRect` bergradien kecil (alas + 4 pita tepi) lewat `drawWithCache`; TANPA blur, RenderEffect, shadow layer, offscreen layer, atau animasi; brush dihitung hanya saat ukuran berubah. Di Neumorphism recessed justru 2 layer gradien fill penuh dibuang (overdraw turun).
- Semua tema: `TactileSurface` `recessed=true` (track SegmentedControl, track switch OFF, grabber pill sheet, tombol Scan saat ditekan) di Neumorphism/Material3/Cupertino/Glass. Kekuatan per tema di `InsetWellTokens`: Neumorphism terdalam (10dp), Glass 8dp, Material3 6dp, Cupertino terhalus 4dp. Kedalaman dibatasi 42% sisi terpendek (grabber 4dp tetap proporsional).
- Neumorphism recessed tidak lagi memakai border platinum default (penanda timbul); border eksplisit pemanggil tetap dihormati. Permukaan timbul (`recessed=false`) TIDAK berubah di semua tema.
- `util`/data/logika tidak disentuh. File (3 non-dokumen + 1 tes): `ui/theme/InsetWellTokens.kt` (baru), `ui/components/InsetWell.kt` (baru), `ui/components/TactileSurface.kt`, `InsetWellTokensTest.kt` (baru, 6 tes).

Verifikasi: token + tes dikompilasi dan dijalankan dengan kotlinc nyata (6/6 lulus). Kode Compose (`InsetWell.kt`, `TactileSurface.kt`) NOT VERIFIED: tidak bisa dikompilasi di sandbox (tanpa pustaka Compose); hanya preflight statis. Tampilan di device belum dilihat: kekuatan bayangan/rim di fill 0xFF090A0C perlu dinilai langsung; mudah disetel lewat angka di `InsetWellTokens`.
Rollback: 3 file ke Batch 1.0.32 (hapus 2 file baru + tesnya, kembalikan `TactileSurface.kt`).

## [DIAGNOSTIK] Rincian pemindaian rule di Log Aktivitas + 5 temuan SpotBugs run 35 -- Batch 1.0.32 (2026-11-29)

Run laporan ke-35 (Batch 1.0.31, commit 9eb18b1) terverifikasi: semua exit Gradle 0, lint 9 isu (0 error; 9 `GradleDependency`), detekt 0 (typed 0), ArchUnit lulus (8 aturan), 125 tes lulus, peringatan kompilator 0. SpotBugs 5 temuan (di bawah).

Laporan user: folder di Documents ada 19, tetapi pemindaian hanya menemukan 13 rule. Analisis dari dua tangkapan layar dan sumber (isi file `.json` di perangkat TIDAK tersedia, jadi penyebab pasti belum terbukti): jumlah folder BUKAN jumlah rule. Pemindai hanya membaca definisi rule di dalam file `.json`, tidak menurunkan rule dari nama folder. Dari tangkapan layar: `logs` bukan folder rule; 10 dari 13 rule punya folder bernama sama; 3 rule (Boomly, Lagfix, Laporan) belum punya folder; 8 folder tidak punya rule (Adshield, AudioEnhancerPro, AudioPlayer, FloatingApps, GalleryCleaner, PromptVault, TXT Vault, VideoResizer). Rule SONIX memakai pattern `AudioPlayer*.zip` dan rule Snaply `GalleryCleaner*zip`, jadi folder lama kemungkinan nama sebelum rule diganti nama (dugaan).

Celah yang terbukti dari kode: (a) file `.json` yang tidak terbaca sama sekali (mis. `.promptvault_config_backup.json` terpotong; batas yang sudah tercatat di 1.0.31) dibuang diam-diam, tidak dihitung dan tidak terlihat; (b) hasil hanya menampilkan jumlah kandidat, tanpa rincian per file; (c) cadangan otomatis ditimpa tiap daftar rule berubah (hapus lalu tulis, tanpa pembanding), jadi cadangan hanya mencerminkan rule SAAT INI. (c) dicatat saja, tidak diubah.

- `util/RuleRecoveryScanner.kt`: `FileNote` dan `ScanResult.fileNotes` (default kosong), `buildResult(..., unreadableNames)` (default kosong), file yang tidak terbaca kini dicatat, fungsi pure `describe(result)`.
- `ui/MainViewModel.kt`: tiap pemindaian menulis `describe(result)` ke Log Aktivitas (INFO, best-effort; gagal menulis tidak mengganggu status pemindaian). Isinya: file diperiksa, rule terbaca per file, ditawarkan/sudah ada/tidak valid/duplikat, file rusak atau tidak terbaca, batas tercapai.
- SpotBugs run 35 (5 temuan dari kode Batch 1.0.31): `mapTo(HashSet())` x4 (`RuleRepository.planRuleRestore`, `RuleRecoveryScanner.buildResult`) diganti loop eksplisit; `when (c)` di `RuleJsonSalvage` diberi `else -> Unit`. Perilaku tidak berubah.
- Tidak diubah: penyaringan/dedupe, `restoreMissingRules`, UI dialog, cadangan otomatis, batas pemindaian.

Tes +4 (harapan 129). Status: NOT VERIFIED sampai run CI berikutnya dan uji device (Cari rule di Documents, lalu buka Log Aktivitas). Rollback: 4 file ke Batch 1.0.31.
File (4 non-dokumen + 1 tes): `data/RuleRepository.kt`, `util/RuleJsonSalvage.kt`, `util/RuleRecoveryScanner.kt`, `ui/MainViewModel.kt`, `RuleRecoveryScannerTest.kt`.

## [FITUR] Pindai Documents dan pulihkan rule yang belum ada (tanpa menimpa) -- Batch 1.0.31 (2026-11-29)

Permintaan user: setelah reset data atau uninstall, file rule yang masih ada di folder Documents (sebagian JSON-nya rusak) harus dipindai, lalu aplikasi menampilkan opsi memulihkan rule yang belum tersimpan di aplikasi, BUKAN menimpa dengan yang baru.

- `util/RuleRecoveryScanner.kt` (baru): menelusuri Documents (maks 3 tingkat, 100 file `.json` terbaru, file <= 1 MB, folder `logs` dilewati) atau folder pilihan user lewat SAF. Tiap file dibaca lewat `RuleConfigFile.readFromUri(lenient = true)`, jadi file rusak/terpotong tetap diselamatkan per rule (Batch 1.0.30). Pemindaian hanya membaca.
- Penyaringan: rule yang SUDAH ada di aplikasi (id sama, atau folder+pattern sama walau id berbeda) tidak ditawarkan sama sekali. Bila id sama muncul di beberapa file, versi di file terbaru yang dipakai; salinan identik ditawarkan sekali; rule tidak valid dihitung dan dibuang. Pattern sama dengan rule yang ada tetapi folder berbeda ditandai konflik dan tidak dicentang otomatis.
- `RuleRepository.restoreMissingRules` + fungsi pure `planRuleRestore`/`ruleSignature`: menambah HANYA rule yang belum ada, dalam satu transaksi DataStore, diletakkan di bawah daftar (prioritas rule lama tidak bergeser). Sengaja BUKAN `importRules` (merge by-id yang menimpa).
- `RuleConfigFile`: mode `lenient` (default mati, impor biasa tidak berubah) membaca snapshot cadangan (`rules`) dan cadangan vault (`rulesJson`).
- UI Kelola Rule: pindai otomatis sekali saat app dibuka (hanya membaca) memunculkan banner "N rule ditemukan"; tombol "Cari rule di Documents" dan "Pilih folder lain" untuk pindai manual; dialog dengan kotak centang, "Pilih semua", asal file/tanggal, penanda file rusak, dan konfirmasi hasil. Tanpa izin akses semua file di Android 11+, pesan jelas muncul dan folder bisa dipilih lewat SAF.
- File non-dokumen (8, kontrak data pemulihan rule dan parse lenient berubah): `util/RuleRecoveryScanner.kt` (baru), `ui/components/RuleRecoveryUi.kt` (baru), `util/RuleConfigFile.kt`, `data/RuleRepository.kt`, `ui/MainViewModel.kt`, `ui/screens/RuleListScreen.kt`, `MainActivity.kt`, `res/values/strings.xml`; tes: `RuleRecoveryScannerTest.kt` (baru, 16), `RuleRepositoryPureLogicTest.kt` (+6), `RuleConfigFileTest.kt` (+3).

Batas: `.promptvault_config_backup.json` yang file-nya sendiri terpotong tetap tidak terbaca; rule setelah titik putus tidak ada datanya. File di luar Documents hanya terjangkau lewat Pilih folder lain.
Risiko (NOT VERIFIED): kompilasi (sandbox tanpa SDK; hanya preflight statis 14/14 dan simulasi penelusuran folder), izin akses semua file, pindai SAF, perilaku di device. Rollback: kembalikan 8 file ke Batch 1.0.30.
Harapan CI: semua exit Gradle 0, 124 tes lulus (99 + 25 baru), lint 0 error / 9 isu, SpotBugs 0, detekt 0, peringatan kompilator 0.

## [FIX] Deteksi dan pemulihan rule dari JSON rusak/terpotong -- Batch 1.0.30 (2026-11-29)

Permintaan user: app harus bisa mendeteksi dan memulihkan rule yang sebenarnya ada tetapi tidak muncul karena teks JSON tidak sempurna atau terpotong.

- Akar masalah (terbukti dari sumber): `RuleRepository.rulesFlow` mendekode teks tersimpan yang rusak menjadi daftar KOSONG (semua rule "hilang" dari layar, dan simpan berikutnya menimpa teks aslinya); impor menolak SELURUH teks bila satu karakter kurang; satu rule tak terbaca menggugurkan semua rule di file.
- `util/RuleJsonSalvage.kt` (baru): pemindai streaming (aware string/escape) yang menangkap tiap objek rule yang tertutup sempurna dan mendekodenya satu per satu; objek yang terpotong tidak dikarang ulang dan ditandai `truncated`.
- Teks rule tersimpan: dibaca lewat salvage bila rusak; saat app dibuka `healStoredRulesIfDamaged` menulis ulang rule utuh sebagai JSON sah. Teks mentah SELALU dicadangkan lebih dulu (kunci `rules_json_damaged_backup`) sebelum ditimpa; bila tidak ada rule utuh, teks mentah tidak ditimpa. Hasilnya dicatat di Log Aktivitas.
- Impor file, tempel teks, dan restore vault: tidak lagi menolak semua. Rule utuh diimpor, hasil ditandai "dipulihkan" dengan pesan jelas; satu rule rusak tidak menggugurkan yang lain di file valid. Tempel teks memakai jalur yang sama dengan file (format baru dan array lama).
- File non-dokumen (6): `util/RuleJsonSalvage.kt` (baru), `util/RuleConfigFile.kt`, `data/RuleRepository.kt`, `ui/MainViewModel.kt`, `ui/screens/SettingsScreen.kt`, `res/values/strings.xml`; tes: `RuleJsonSalvageTest.kt` (baru, 9), `RuleConfigFileTest.kt` (diperbarui, 12).

Batas: rule setelah titik putus tidak bisa dipulihkan (datanya memang tidak ada); `.promptvault_config_backup.json` yang file-nya sendiri terpotong tetap tidak terbaca (tidak diubah).
Risiko (NOT VERIFIED): kompilasi (hanya preflight statis 14/14 dan simulasi algoritma), perilaku di device. Rollback: kembalikan 6 file ke Batch 1.0.29.
Harapan CI: semua exit Gradle 0, 99 tes lulus (88 + 11 baru), lint 0 error / 9 isu, SpotBugs 0, detekt 0, peringatan kompilator 0.

## [FIX] Penahan .zip terbaru di semua tujuan + export/import rule via file konfigurasi -- Batch 1.0.29 (2026-11-29)

Run laporan ke-32 (Batch 1.0.28, commit c7b6dbf) terverifikasi: semua exit Gradle 0, ArchUnit lulus (8 aturan), SpotBugs 0, detekt 0 (typed 0), 73 tes unit lulus, peringatan kompilator 0, lint 0 error / 9 isu (9 `GradleDependency`) = persis harapan. Kotlin 2.1.20 + KSP1 terbukti jalan di CI.
Laporan user atas perbaikan sebelumnya: (1) "tahan versi .zip terbaru" mogok, seluruh zip tetap tersortir setelah app di-reset; (2) export rule berupa teks di clipboard tidak tersalin utuh sehingga rule lama hilang.

- Akar masalah 1 (terbukti dari sumber): `computeLatestZipHeldBack` hanya dipanggil bila `destinationRoot != null` (tujuan SAF) dan jalur Shizuku tidak memanggilnya sama sekali. Setelah "Reset folder" (kembali ke Downloads/PromptVault) atau di mode Shizuku, semua zip dipindah walau toggle rule ON. Fix: dihitung untuk SEMUA tujuan; logika dipisah jadi fungsi pure `selectLatestZipHeldBack` (diuji JVM); hint toggle diperbarui. Rule dengan toggle OFF tidak berubah.
- Akar masalah 2: export hanya `OutlinedTextField` + salin ke clipboard. Fix: export = file konfigurasi `.json` (SAF `CreateDocument`, ditulis lewat stream, dibaca ulang dan dicocokkan jumlahnya sebelum dinyatakan sukses); import dari file (SAF `OpenDocument`, stream, batas 8 MB). Format baru `util/RuleConfigFile.kt` (penanda `sortify-rules`, `schemaVersion`, `ruleCount`, semua field rule eksplisit termasuk `holdBackLatestZip`); array JSON export lama tetap diterima (file maupun tempel teks). File terpotong = Invalid, tidak ada impor parsial; rule yang ditolak validasi dilaporkan jumlahnya.
- File non-dokumen (8, kontrak data export berubah): `util/FileSorter.kt`, `util/RuleConfigFile.kt` (baru), `data/RuleRepository.kt` (`importRules`), `ui/MainViewModel.kt`, `ui/screens/SettingsScreen.kt`, `MainActivity.kt`, `res/values/strings.xml`; tes: `RuleConfigFileTest.kt` (baru, 9), `FileSorterPureLogicTest.kt` (+6).

Risiko (NOT VERIFIED): kompilasi (sandbox tanpa SDK; hanya preflight statis 14/14), `decodeFromStream`/`encodeToStream` (opt-in eksperimental, versi 1.8.1), alur picker SAF di device, tulis ulang ke file yang sudah ada (mode `wt`). Rollback: kembalikan 7 file ke Batch 1.0.28.
Harapan CI: semua exit Gradle 0, 88 tes lulus, lint 0 error / 9 isu, SpotBugs 0, detekt 0, peringatan kompilator 0.
Status: NOT VERIFIED sampai run CI berikutnya; uji device (reset folder lalu scan, export lalu import file) belum.

## [TOOLCHAIN] Tahap 8: Kotlin 2.0.21 -> 2.1.20 (+ Compose compiler, serialization, KSP1) -- Batch 1.0.28 (2026-11-29)

Run laporan ke-31 (Batch 1.0.27, commit 401a053) terverifikasi: semua exit Gradle 0, ArchUnit lulus (8 aturan), SpotBugs 0, detekt 0 (typed 0), 73 tes unit lulus, peringatan kompilator 0,
lint 0 error / 9 isu (9 `GradleDependency`) = persis harapan; temuan `kotlinx-serialization-json` hilang. Kotlin 2.0.21 terbukti membaca library yang dibangun dengan Kotlin 2.1.20.
Pilihan user: "Kotlin 2.1.x saja" (opsi lain: lompatan penuh, berhenti).

- `build.gradle.kts` (root): `org.jetbrains.kotlin.android`, `plugin.compose`, `plugin.serialization` 2.0.21 -> 2.1.20; `com.google.devtools.ksp` 2.0.21-1.0.28 -> 2.1.20-1.0.32 (KSP1, seri 1.0.x terakhir; Kotlin 2.1.21 menuntut KSP seri 2.0.x = KSP2, sengaja tidak dipakai).
- `app/build.gradle.kts`: hanya 2 komentar. AGP, Gradle, library, detekt, Room (codegen Java), dan strong skipping (dimatikan) tidak disentuh.
- Tidak dikerjakan: 9 `GradleDependency` sisa; batch ini hanya membuka jalan (library tertunda dinilai ulang satu cluster per batch).

Risiko (NOT VERIFIED): Kotlin 2.1.20 di luar tabel dukungan KGP untuk AGP 8.10.1/Gradle 8.14.8; kecocokan Room 2.8.5, detekt 1.23.8, dan SpotBugs dengan Kotlin 2.1.20 baru terbukti di CI; peringatan K2 baru mungkin muncul; perilaku di device belum diuji. Rollback: 4 pin ke 2.0.21 / KSP 2.0.21-1.0.28.
Harapan CI: semua exit Gradle 0, lint 0 error dan 9 isu (9 `GradleDependency`), peringatan kompilator 0, 73 tes lulus, SpotBugs 0, detekt 0.
Status: NOT VERIFIED sampai run CI berikutnya; uji device ditunda.

File (2 non-dokumen): `build.gradle.kts` (root), `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 7: kotlinx-serialization-json 1.6.3 -> 1.8.1 -- Batch 1.0.27 (2026-11-29)

Run laporan ke-30 (Batch 1.0.26, commit e6664e5) terverifikasi: semua exit Gradle 0, ArchUnit lulus (8 aturan), SpotBugs 0, detekt 0 (typed 0), 73 tes unit lulus, peringatan kompilator 0,
lint 0 error / 10 isu (10 `GradleDependency`) = persis harapan; `OldTargetApi` dan `AndroidGradlePluginVersion` hilang. Gradle 8.14.8 dan targetSdk 36 terbukti jalan di CI.
Pilihan user: kotlinx-serialization-json 1.6.3 -> 1.8.1 saja (opsi lain: Kotlin 2.1.x, berhenti).

- `app/build.gradle.kts`: `kotlinx-serialization-json` 1.6.3 -> 1.8.1 (satu baris). Plugin serialization (2.0.21) dan Kotlin tidak dinaikkan.
- Dasar (rilis resmi): 1.8.0 dibangun dengan Kotlin 2.1.0, 1.8.1 dengan Kotlin 2.1.20; kompilator 2.0.21 membaca metadata satu versi di atasnya. API yang dipakai proyek stabil.
- Tidak dikerjakan: 9 `GradleDependency` sisa (butuh Kotlin 2.1.x).

Risiko (NOT VERIFIED): kompilasi dengan Kotlin 2.0.21 dan kecocokan plugin serialization 2.0.21 dengan runtime 1.8.1 baru terbukti di CI; backup/restore JSON dan cek update in-app di device belum diuji. Rollback: 1.6.3.
Harapan CI: semua exit Gradle 0, lint 0 error dan 9 isu (9 `GradleDependency`), peringatan kompilator 0, 73 tes lulus, SpotBugs 0.
Status: NOT VERIFIED sampai run CI berikutnya; uji device ditunda.

File (1 non-dokumen): `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 6: Gradle 8.11.1 -> 8.14.8 + targetSdk 35 -> 36 -- Batch 1.0.26 (2026-11-29)

Run laporan ke-29 (Batch 1.0.25, commit 98cf989) terverifikasi: semua exit Gradle 0, ArchUnit lulus (8 aturan), SpotBugs 0, detekt 0 (typed 0), 73 tes unit lulus, peringatan kompilator 0, Room 2.8.5 lolos KSP;
lint 0 error / 12 isu (10 `GradleDependency`, `OldTargetApi`, `AndroidGradlePluginVersion`): 3 temuan room hilang, 1 temuan baru `kotlinx-serialization-json` 1.6.3 -> 1.8.1 (penyebab tidak diketahui).
Pilihan user: "2&3" = Gradle 8.14.8 saja + targetSdk 36, dikerjakan bersamaan.

- `.github/workflows/build.yml` dan `android-artifact.yml`: bootstrap wrapper `--gradle-version 8.11.1` -> `8.14.8` (rilis 2026-11-19; URL diagnostik ikut). AGP 8.10.1 tidak dinaikkan.
- `app/build.gradle.kts`: `targetSdk` 35 -> 36 (Android 16).
- `AndroidManifest.xml`: properti `PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY` di `MainActivity` agar portrait terkunci tetap berlaku di layar >= 600dp (opt-out resmi sementara).
- `build.gradle.kts` (root): hanya komentar pin Gradle dan rollback.
- Audit sebelum edit (catatan resmi Android 16, perubahan untuk target 36): tidak ada opt-out edge-to-edge; predictive back sudah di-opt-in dan hanya `BackHandler` Compose yang dipakai; tidak ada `onBackPressed`/KEYCODE_BACK, `scheduleAtFixedRate`, BODY_SENSORS, `MediaStore.getVersion`, jaringan lokal.
- Tidak dikerjakan: 10 `GradleDependency` sisa (butuh lompatan Kotlin 2.1+).

Risiko (NOT VERIFIED): Gradle 8.14.8 dengan AGP 8.10.1/KGP 2.0.21/KSP/detekt baru terbukti di CI; Android 16 di device belum diuji. Rollback: pin Gradle 8.11.1 di 2 workflow, targetSdk 35, hapus properti di manifest.
Harapan CI: semua exit Gradle 0, lint 0 error dan 10 isu (10 `GradleDependency`), peringatan kompilator 0, 73 tes lulus, SpotBugs 0.
Status: NOT VERIFIED sampai run CI berikutnya; uji device ditunda.

File (5 non-dokumen): `build.yml`, `android-artifact.yml`, `app/build.gradle.kts`, `AndroidManifest.xml`, `build.gradle.kts`.

## [TOOLCHAIN] Tahap 2b cluster 8: Room 2.6.1 -> 2.8.5 -- Batch 1.0.25 (2026-11-29)

Run laporan ke-28 (Batch 1.0.24, commit f9ff755) terverifikasi: semua exit Gradle 0, ArchUnit lulus (8 aturan), SpotBugs 0, detekt 0 (typed 0), 73 tes unit lulus, peringatan kompilator 0,
lint 0 error / 14 isu (12 `GradleDependency` + `OldTargetApi` + `AndroidGradlePluginVersion`) = persis harapan; 6 `Locale`, 10 `UseKtx` dan `ObsoleteSdkInt` hilang.
Pilihan user: "yang high return" dari tiga opsi (Gradle 8.14.8 saja / targetSdk 36 / Room 2.8.5); dipilih Room karena menutup 3 temuan `GradleDependency` sekaligus.

- Temuan sebelum edit (catatan rilis resmi developer.android.com): Room 2.7.0+ butuh Kotlin 2.0+ (proyek 2.0.21); 2.8.0 menaikkan minSdk library 21 -> 23 (proyek 26); 2.8.5 (9 Sep 2026) = rilis stabil terbaru. DAO proyek hanya `Flow<List>` dan `suspend`.
- `app/build.gradle.kts`: `room-runtime`, `room-ktx`, `room-compiler` 2.6.1 -> 2.8.5 (satu versi untuk ketiganya).
- `AppDatabase.kt`: `fallbackToDestructiveMigration()` (deprecated sejak Room 2.7.0) -> `fallbackToDestructiveMigration(false)`; hasil sama untuk DB ini (hanya tabel Room).
- `app/build.gradle.kts`: `ksp { arg("room.generateKotlin", "false") }`. Room 2.7.0+ bawaannya menghasilkan kode Kotlin (nullability lebih ketat, kelasnya ikut dipindai SpotBugs); `false` = tetap Java seperti 2.6.1 (satu variabel risiko per batch).
- Tidak dikerjakan: 9 `GradleDependency` sisa, `OldTargetApi` (targetSdk 36), `AndroidGradlePluginVersion` (Gradle 8.14.8).

Risiko (NOT VERIFIED): kompatibilitas room-compiler 2.8.5 dengan KSP 2.0.21-1.0.28 baru terbukti di CI; di device `prompt_vault.db` lama harus terbuka tanpa reset (log dan riwayat Undo tetap ada). Rollback: 2 file ke Batch 1.0.24.
Harapan CI: semua exit Gradle 0, lint 0 error dan 11 isu (9 `GradleDependency` + `OldTargetApi` + `AndroidGradlePluginVersion`), peringatan kompilator 0, 73 tes lulus, SpotBugs 0.
Status: NOT VERIFIED sampai run CI berikutnya; uji device ditunda.

File (2 non-dokumen): `app/build.gradle.kts`, `AppDatabase.kt`.

## [FIX] Triase run 27: 6 Locale deprecated + 10 UseKtx + 1 ObsoleteSdkInt (false positive) -- Batch 1.0.24 (2026-11-29)

Run laporan ke-27 (Batch 1.0.23, commit 1e3ef9f) terverifikasi: AGP 8.10.1 + Gradle 8.11.1 + compileSdk 36 build sukses, semua exit Gradle 0, ArchUnit lulus (8 aturan), SpotBugs 0, detekt 0 (typed 0), 73 tes unit lulus,
lint 0 error / 25 isu (naik dari 13 karena lint AGP 8.10), peringatan kompilator 6 (naik dari 0 karena android.jar 36). Pilihan user: triase run 27 dalam 1 batch (7 file).

- Deprecated `Locale("id", "ID")` (6x: `ActivityLogScreen` 2, `DiagnosticsScreen` 2, `SettingsScreen` 1, `ScanExecution` 1) -> `Locale.forLanguageTag("id-ID")`. Locale sama (bahasa id, wilayah ID); format tanggal tidak berubah.
- Lint `UseKtx` (10x: `FileSorter` 7, `MainActivity` 2, `MainViewModel` 1): `Uri.parse(x)` -> `x.toUri()` (`androidx.core.net.toUri`, core-ktx 1.15.0 sudah dependensi). Hasil identik; semua argumen bertipe String non-null (dicek per baris).
- Lint `ObsoleteSdkInt` (1x, `MainActivity`:177) = FALSE POSITIVE: minSdk 26, guard `SDK_INT >= TIRAMISU` untuk `POST_NOTIFICATIONS` wajib dipertahankan. Penyebab diduga `tools:targetApi="33"` di manifest (belum diverifikasi);
  hanya SDK_INT di dalam kelas Activity yang ditandai. Diberi `@SuppressLint("ObsoleteSdkInt")` di `onCreate` (satu-satunya SDK_INT di method itu), bukan dihapus.
- Tidak dikerjakan: `AndroidGradlePluginVersion` (Gradle 8.14.8 tersedia; AGP 8.11+ butuh Gradle 8.13, di luar tahap ini), `GradleDependency` x12 dan `OldTargetApi` (butuh lompatan toolchain/versi library).

Risiko (NOT VERIFIED): kompilasi baru terbukti di CI; tampilan tanggal (Indonesia) dan alur SAF (`toUri`) di device. Rollback: kembalikan 7 file ke Batch 1.0.23.
Harapan CI: semua exit Gradle 0, lint 0 error dan 14 isu (12 `GradleDependency` + `OldTargetApi` + `AndroidGradlePluginVersion`), peringatan kompilator 0, 73 tes lulus.
Status: NOT VERIFIED sampai run CI berikutnya; uji device ditunda.

File (7 non-dokumen, di atas batas 5 atas pilihan eksplisit user; tiap perubahan mekanis): `MainActivity.kt`, `MainViewModel.kt`, `FileSorter.kt`, `ActivityLogScreen.kt`, `DiagnosticsScreen.kt`, `SettingsScreen.kt`, `ScanExecution.kt`.

## [TOOLCHAIN] Tahap 5: AGP 8.7.3 -> 8.10.1 + Gradle 8.9 -> 8.11.1 + compileSdk 35 -> 36 -- Batch 1.0.23 (2026-11-29)

Run laporan ke-26 (Batch 1.0.22, commit dfbd342) terverifikasi: semua exit Gradle 0, lint 13 isu (0 error: 12 `GradleDependency` + `OldTargetApi`), SpotBugs 0, detekt 0 (typed 0),
ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 0. Permintaan user: "mulai dari AGP + compileSdk 36".

- Temuan sebelum edit (dokumentasi resmi developer.android.com): API 36.0 butuh AGP >= 8.9.1; catatan rilis AGP 8.9 masih menyebut maks API 35, AGP 8.10 menyatakan maks API 36. AGP 8.9 dan 8.10 sama-sama
  butuh Gradle >= 8.11.1 dan JDK 17; AGP 8.11+ butuh Gradle 8.13. Dipilih AGP 8.10.1 (rilis 8.10 terakhir) + Gradle 8.11.1.
- `build.gradle.kts` (root): AGP 8.7.3 -> 8.10.1. `app/build.gradle.kts`: `compileSdk` 35 -> 36 (targetSdk TETAP 35, minSdk 26).
- `build.yml` + `android-artifact.yml`: bootstrap wrapper `--gradle-version 8.9` -> `8.11.1` (URL diagnostik ikut).
- `config/spotbugs/spotbugs.gradle.kts`: classpath bantu `platforms/android-35/android.jar` -> `android-36` (jar tak ada = dilewati tanpa error).
- Kode Kotlin/XML, library, Kotlin, KSP, detekt, Compose, manifest, signing tidak diubah.

Risiko (NOT VERIFIED): kompilasi/build penuh belum jalan (sandbox tanpa Gradle/SDK/Maven). Kotlin 2.0.21 resmi diuji sampai Gradle 8.8 (8.7-8.10 didukung) dan AGP 8.5 (kotlinlang.org); Gradle 8.11.1 dan AGP 8.10.1
di luar tabel itu (dokumen: bisa muncul peringatan deprecasi / fitur baru tak jalan). Gradle 8.9 + AGP 8.7.3 sudah di luar tabel dan lolos CI, tetapi lompatan ini belum terbukti. Gradle 8.11.1 tak terhindarkan untuk
compileSdk 36 di jalur AGP 8.x. Kompatibilitas detekt 1.23.8 dan KSP 2.0.21-1.0.28 dengan AGP 8.10.1/Gradle 8.11.1 tidak diperiksa dari sumber. Cache Gradle Actions dingin (kunci hash berubah): bila "was not found in
any of the following sources", lihat PROJECT_STATE (`build.yml` punya retry otomatis, `android-artifact.yml` tidak). Lint AGP 8.10 bisa menambah temuan baru. Platform `android-36` harus ada di runner (AGP mengunduh bila tak ada).
Harapan CI: semua exit Gradle 0, lint 0 error (13 isu +/- temuan baru bawaan lint 8.10), peringatan kompilator 0, 73 tes lulus.
Rollback: AGP 8.7.3, Gradle 8.9, compileSdk 35, `android-35` (5 file di bawah).
Status: NOT VERIFIED sampai run CI berikutnya; uji device ditunda.

File (5 non-dokumen, batas maks): `build.gradle.kts`, `app/build.gradle.kts`, `config/spotbugs/spotbugs.gradle.kts`, `.github/workflows/build.yml`, `.github/workflows/android-artifact.yml`.

## [FIX] Triase run 25: 3 temuan kode + 2 lint orientasi + 1 deprecated build -- Batch 1.0.22 (2026-11-29)

Run laporan ke-25 (Batch 1.0.21, Compose BOM 2025.02.00 + navigation-compose 2.8.9, commit b5cf431) terverifikasi: semua exit Gradle 0, lint 16 isu (0 error, 16 warning), SpotBugs 0, detekt 0 (typed 0),
ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 6 (4x `animateItemPlacement`, `LocalLifecycleOwner`, `enableStrongSkippingMode`). Permintaan user: tuntaskan seluruh temuan, uji device belakangan.

- `TactileSwitch.kt` (lint `UseOfNonLambdaOffsetOverload`): `offset(x = 3.dp + thumbOffset)` -> `offset { IntOffset((3.dp + thumbOffset).roundToPx(), 0) }`. Posisi piksel dan perilaku RTL sama; state animasi dibaca di fase layout.
- `MainActivity.kt` (deprecated): `LocalLifecycleOwner` dari `androidx.compose.ui.platform` -> `androidx.lifecycle.compose` (lifecycle-runtime-compose 2.8.7 sudah dependensi; objeknya sama).
- `ActivityLogScreen.kt` (2x), `SkippedFilesScreen.kt`, `RuleListScreen.kt` (deprecated): `animateItemPlacement()` -> `animateItem(fadeInSpec = null, fadeOutSpec = null)`. Padanan penggantian resmi:
  hanya animasi posisi item (spec posisi default sama), tanpa fade masuk/keluar, jadi tampilan list tidak berubah.
- `app/build.gradle.kts` (deprecated): `enableStrongSkippingMode = false` -> `featureFlags = setOf(ComposeFeatureFlag.StrongSkipping.disabled())` (pengganti resmi sejak Kotlin 2.0.20). Strong skipping tetap mati.
- `AndroidManifest.xml` (lint `LockedOrientationActivity` + `DiscouragedApi`): `tools:ignore` hanya di `MainActivity`. Portrait dikunci sengaja (keputusan produk); perilaku tidak berubah.

Tidak diselesaikan (butuh lompatan toolchain, bukan perbaikan kode): `GradleDependency` x12 dan `OldTargetApi`. Lint membandingkan dengan versi TERBARU (core-ktx 1.19.1, lifecycle 2.11.1, activity 1.13.0,
BOM 2026.11.01, navigation 2.10.2, datastore 1.3.0, work 2.12.0, room 2.8.5), jadi naik ke versi antara tidak menghilangkan satu pun temuan; targetSdk di atas 35 butuh compileSdk/AGP lebih baru. Tidak dikerjakan
buta (kompilasi/Maven tak terjangkau dari sandbox). Tidak disembunyikan lewat `lint.xml`.

Risiko (NOT VERIFIED): kompilasi (`animateItem`, `ComposeFeatureFlag`, `LocalLifecycleOwner` baru) baru terbukti di CI; signature `animateItem` dibaca dari memori + dokumen sekunder (halaman referensi terlalu besar untuk dibaca utuh);
tampilan di device. Rollback: kembalikan 7 file ke Batch 1.0.21.
Harapan CI: semua exit Gradle laporan 0, lint 0 error dan 13 isu (12 `GradleDependency` + `OldTargetApi`), peringatan kompilator 0, 73 tes lulus.
Status: NOT VERIFIED sampai run CI berikutnya dan uji device (ditunda atas perintah user).

File (7 non-dokumen, di atas batas 5 atas permintaan eksplisit user; tiap perubahan mekanis 1-3 baris): `TactileSwitch.kt`, `MainActivity.kt`, `ActivityLogScreen.kt`, `SkippedFilesScreen.kt`,
`RuleListScreen.kt`, `AndroidManifest.xml`, `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 2b cluster 7: navigation-compose 2.7.7 -> 2.8.9 + Compose BOM 2024.06.00 -> 2025.02.00 (digabung) -- Batch 1.0.21 (2026-11-29)

Run laporan ke-24 (Batch 1.0.20, core-splashscreen 1.2.0, commit e3f980e) terverifikasi: semua exit Gradle 0, lint 15 isu (0 error; entri splashscreen hilang), SpotBugs 0, detekt 0 (typed 0),
ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 1 (baseline). Cluster 7 dipilih user: navigation-compose.

- Temuan sebelum edit: navigation-compose 2.8.x mensyaratkan Compose runtime, runtime-saveable, ui, animation >= 1.7.0 (dibaca dari mirror AndroidX, commit 29 Agu 2024, cabang `androidx-main`, BUKAN tag
  rilis 2.8.9; serialization-core 1.6.3 = versi json proyek), sedangkan BOM 2024.06.00 menahan Compose 1.6.8. Naik sendirian = Compose inti campuran. Karena itu navigation dan BOM DIGABUNG (disetujui user).
- `app/build.gradle.kts`: `compose-bom` 2024.06.00 -> 2025.02.00 (pemetaan resmi: Compose 1.7.8, material3 1.3.1) dan `navigation-compose` 2.7.7 -> 2.8.9. Kode Kotlin tidak diubah.
- Hasil baca kode: `NavHost` (`enterTransition`/`exitTransition`, `navArgument` + route string) dan `ModalBottomSheet` (`VaultActionSheet`) memakai API yang masih ada. 4x `animateItemPlacement()`
  (ActivityLogScreen 2x, SkippedFilesScreen, RuleListScreen) deprecated di Compose 1.7: peringatan kompilator naik, perilaku sama; sengaja TIDAK diganti ke `animateItem()` (animasi fade ikut berubah).
- Tidak disentuh: AGP, Gradle, Kotlin, KSP, library lain, `compileSdk`, `targetSdk`, `minSdk`, workflow, manifest, signing, versi, `enableStrongSkippingMode`.

Risiko (NOT VERIFIED): dependensi tepat navigation-compose 2.8.9 (Maven Google tak terjangkau dari sandbox); kompilasi/tes nyata; catatan rilis menyebut masalah lint "Obsolete custom lint check" (AGP 8.4+) pada aturan
lint baru navigation 2.8.x dengan perbaikan tercatat di 2.8.4 (teks terpotong, tidak dibaca utuh); `kotlinx-serialization-core` transitif bisa naik di atas json 1.6.3; tampilan di device (ModalBottomSheet,
transisi NavHost, 4 gaya tema, material3 1.3). Rollback: BOM 2024.06.00 dan navigation-compose 2.7.7 sekaligus.
Harapan CI: `build.yml` hijau, semua exit Gradle laporan 0, lint 0 error (15 isu), peringatan kompilator naik dari 1 jadi sekitar 5 (4x `animateItemPlacement` deprecated), 73 tes lulus.
Status: NOT VERIFIED sampai run CI berikutnya dan uji device.

File (1 non-dokumen): `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 2b cluster 6: core-splashscreen 1.0.1 -> 1.2.0 -- Batch 1.0.20 (2026-11-29)

Run laporan ke-23 (Batch 1.0.19, datastore-preferences 1.1.7, commit d97f881) terverifikasi: semua exit Gradle 0, lint 16 isu (0 error, 16 warning), SpotBugs 0, detekt 0 (typed 0),
ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 1 (baseline). Batch ini = cluster 6 dari tahap 2b, satu variabel risiko:

- `app/build.gradle.kts`: `androidx.core:core-splashscreen` 1.0.1 -> 1.2.0 (rilis stabil terbaru; lint run 23 menunjuk 1.2.0). Dicek di sandbox terhadap mirror sumber AndroidX, cabang `androidx-main`
  yang masih memuat versi 1.2.0 (BUKAN tag rilis 1.2.0): `compileSdk` 35 (= proyek), dependensi `annotation` 1.8.1 dan `appcompat-resources` 1.7.0, API `Activity.installSplashScreen()` ada, atribut tema
  `windowSplashScreenBackground`, `windowSplashScreenAnimatedIcon`, `postSplashScreenTheme` dan style `Theme.SplashScreen` ada.
- Hasil baca kode: dipakai hanya di `MainActivity.onCreate` (`installSplashScreen()` polos, tanpa `setKeepOnScreenCondition`/`setOnExitAnimationListener`) dan `themes.xml` (`Theme.App.Starting`, induk
  `Theme.SplashScreen`, dipasang di manifest untuk `MainActivity`). Tidak ada perubahan kode.
- Tidak disentuh: AGP, Gradle, Kotlin, KSP, Compose, library lain, `compileSdk`, `targetSdk`, `minSdk`, workflow, manifest, signing, versi.

Risiko (NOT VERIFIED): catatan rilis 1.1.0 dan 1.2.0 tidak dibaca; tingkat bahasa Kotlin pustaka tidak diverifikasi (metadata <= 2.1 terbaca Kotlin 2.0.21); kompilasi/tes nyata; tampilan splash di device
(Android 12+: ikon animasi, latar AMOLED, transisi ke `Theme.PromptVault`). Rollback: 1.0.1.
Harapan CI: `build.yml` hijau, semua exit Gradle laporan 0, lint 0 error (15 isu bila `GradleDependency` splashscreen hilang; sisanya tetap), peringatan kompilator 1, 73 tes lulus.
Status: NOT VERIFIED sampai run CI berikutnya dan uji device (cold start di Android 12+ dan 15; uji adb Android 15 yang masih tertunda).

File (1 non-dokumen): `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 2b cluster 5: datastore-preferences 1.1.1 -> 1.1.7 -- Batch 1.0.19 (2026-11-29)

Run laporan ke-22 (Batch 1.0.18, core-ktx 1.15.0 + retry build.yml, commit 37f798a) terverifikasi: semua exit Gradle 0, lint 16 isu (0 error), SpotBugs 0, detekt 0 (typed 0), ArchUnit lulus (8 aturan),
73 tes unit lulus, peringatan kompilator 1 (baseline); `build.yml` hijau (dilaporkan user). Batch ini = cluster 5 dari tahap 2b, satu variabel risiko:

- `app/build.gradle.kts`: `androidx.datastore:datastore-preferences` 1.1.1 -> 1.1.7 (20 Mei 2025, rilis 1.1.x terakhir). Perbandingan dependensi artefak: 1.1.1 -> 1.1.2 dan 1.1.6 -> 1.1.7 hanya mengganti versi artefak
  datastore (kotlin-stdlib kompilasi tetap 1.8.22). Sengaja TIDAK ke 1.2+: 1.2.0-alpha01 menaikkan kotlin-stdlib ke 2.1.10 (proyek di Kotlin 2.0.21), dan satu plugin pihak ketiga mengembalikan 1.2.0 ke 1.1.7
  karena regresi dukungan 16 KB page size.
- Hasil baca kode: DataStore hanya dipakai lewat `preferencesDataStore`, `edit`, `booleanPreferencesKey`, `intPreferencesKey`, `stringPreferencesKey` (Rules, Settings, migrasi legacy); tanpa serializer atau
  corruption handler kustom. Tidak ada perubahan kode.
- Tidak disentuh: AGP, Gradle, Kotlin, KSP, Compose, library lain, `compileSdk`, `targetSdk`, `minSdk`, workflow, manifest, signing, versi.

Risiko (NOT VERIFIED): isi catatan rilis 1.1.2-1.1.7 tidak dibaca (hanya dependensi metadata dibandingkan); kompilasi/tes nyata; persistensi Rules dan Settings di device setelah update. Rollback: 1.1.1.
Harapan CI: `build.yml` hijau, semua exit Gradle laporan 0, lint 0 error (16 isu; `GradleDependency` datastore tetap muncul), peringatan kompilator 1, 73 tes lulus.
Status: NOT VERIFIED sampai run CI berikutnya dan uji device (pasang di atas versi lama, cek Rules/Settings tetap ada; plus uji adb Android 15 yang masih tertunda).

File (1 non-dokumen): `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 2b cluster 4: core-ktx 1.13.1 -> 1.15.0 + [CI] retry resolve plugin -- Batch 1.0.18 (2026-11-29)

Run laporan ke-21 (Batch 1.0.17, work-runtime-ktx 2.10.0, commit 13844a9) terverifikasi: semua exit Gradle 0, lint 16 isu (0 error), SpotBugs 0, detekt 0 (typed 0), ArchUnit lulus (8 aturan),
73 tes unit lulus, peringatan kompilator 1 (baseline). `build.yml` run 255 di commit yang sama gagal sekali: plugin KSP 2.0.21-1.0.28 tak ter-resolve di `build.gradle.kts` baris 1 (bukan kode: versinya
ada di rilis resmi google/ksp dan laporan di commit yang sama lolos; pola sama dengan run laporan 12-13, cache Actions rusak). Hijau setelah cache kecil dihapus + rerun (dilaporkan user). Dua perubahan terpisah:

- B. `app/build.gradle.kts`: `androidx.core:core-ktx` 1.13.1 -> 1.15.0 (30 Okt 2024). Butuh compileSdk 35 (sudah sejak Batch 1.0.12); catatan rilis: hapus outlining manual API platform baru (R8/D8 via AGP 8.1+, kita 8.7.3)
  dan parity kelas compat dengan SDK 35. Sengaja TIDAK ke 1.16+: 1.16 memakai anotasi nullness JSpecify (strict default baru di Kotlin 2.1), 1.17 butuh Kotlin 2.0 language level. Kode memakai `core.splashscreen`,
  `FileProvider`, `ContextCompat`, `PackageInfoCompat`, `NotificationCompat`, `NotificationManagerCompat`; tak ada API yang dihapus/diubah di 1.14-1.15 menurut catatan rilis.
- C. `.github/workflows/build.yml`, langkah "Build debug APK": bila gagal DAN log memuat "was not found in any of the following sources", ulang 1x setelah `./gradlew --stop`, buang `~/.gradle/caches/modules-2`,
  `--refresh-dependencies`. Kegagalan lain langsung gagal (tanpa retry). Log percobaan pertama = `gradle-build-debug-attempt1.log` (terunggah lewat `*.log`). Diuji dengan `gradlew` palsu (sukses, resolve lalu sukses,
  resolve terus = gagal, error kompilasi = tanpa retry). Tidak menyentuh langkah release, secret, tag, dan `android-artifact.yml`.
- Tidak disentuh: AGP, Gradle, Kotlin, KSP, Compose, library lain, `compileSdk`, `targetSdk`, `minSdk`, kode sumber, manifest, signing, versi.

Risiko (NOT VERIFIED): dependensi transitif core 1.15.0 dan kompilasi nyata; efektivitas pembersihan `modules-2` di runner tidak bisa diuji dari sandbox. Rollback B: core-ktx 1.13.1. Rollback C: blok kembali ke satu baris `./gradlew assembleDebug`.
Harapan CI: `build.yml` hijau, semua exit Gradle laporan 0, lint 0 error (16 isu), peringatan kompilator 1, 73 tes lulus. Status: NOT VERIFIED sampai run CI berikutnya dan uji device Android 15.

File (2 non-dokumen): `app/build.gradle.kts`, `.github/workflows/build.yml`.

## [TOOLCHAIN] Tahap 2b cluster 3: work-runtime-ktx 2.9.1 -> 2.10.0 -- Batch 1.0.17 (2026-11-28)

Run laporan ke-19 (Batch 1.0.16, targetSdk 35, commit a4a2185) terverifikasi: semua exit Gradle 0, lint 16 isu (0 error), SpotBugs 0, detekt 0 (typed 0), ArchUnit lulus (8 aturan),
73 tes unit lulus, peringatan kompilator 1 (deprecated strong skipping, sama dengan run 18). Tahap 4 lolos CI (uji device Android 15 belum). Batch ini = cluster 3 dari tahap 2b, satu variabel risiko:

- `app/build.gradle.kts`: `androidx.work:work-runtime-ktx` 2.9.1 -> 2.10.0 (30 Okt 2024). Catatan rilis resmi: dikompilasi dengan SDK 35, memuat perbaikan foreground worker bertipe dataSync/shortService
  yang timeout dan menyebabkan ANR karena `stopSelf()` tak dipanggil (berlaku di API 34 dan 35), serta stop reason `STOP_REASON_FOREGROUND_SERVICE_TIMEOUT`. Ini menutup dugaan risiko tahap 4 (batas dataSync 6 jam).
- Sengaja TIDAK dinaikkan ke 2.10.1+ atau 2.11+: dependensi (mis. versi Room transitif) dan metadata Kotlin belum terbukti kompatibel dengan Room 2.6.1 / Kotlin 2.0.21 / minSdk. 2.10.5 memuat perbaikan
  "foreground service berhenti saat ada pending command"; boleh dinilai ulang di batch terpisah.
- Hasil baca kode: tidak ada override API worker yang berubah (`coroutineContext`, `getForegroundInfo`, `onStopped`), tidak ada `Configuration.Provider`/initializer kustom; `AutoSortWorker` dan
  `ManualScanWorker` adalah `CoroutineWorker` sederhana. Tidak ada perubahan kode.
- Tidak disentuh: AGP, Gradle, Kotlin, KSP, Compose, Room, library lain, `compileSdk`, `targetSdk`, `minSdk`, manifest, workflow, signing, versi.

Risiko (NOT VERIFIED): daftar dependensi transitif work-runtime 2.10.0 tidak berhasil diambil (jika ia meminta Room di atas 2.6.1, room-runtime naik sementara room-compiler tetap 2.6.1); kompatibilitas
Kotlin 2.0.21 disimpulkan dari tanggal rilis (sebelum Kotlin 2.1.0 GA); perilaku timeout nyata hanya bisa dibuktikan di perangkat. Rollback: `work-runtime-ktx` kembali ke 2.9.1.
Harapan CI: `build.yml` hijau, semua exit Gradle laporan 0, lint 0 error (16 isu; `GradleDependency` work tetap muncul), peringatan kompilator 1, 73 tes lulus.
Status: NOT VERIFIED sampai run CI berikutnya dan uji device Android 15 (adb: `am compat enable FGS_INTRODUCE_TIME_LIMITS com.elprompter.promptvault`; BOOT_COMPLETED; cek visual edge-to-edge).

File (1 non-dokumen): `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 4: targetSdk 34 -> 35 -- Batch 1.0.16 (2026-11-28)

Run laporan ke-18 (Batch 1.0.15, Kotlin 2.0.21, commit 96b0f39) terverifikasi: semua exit Gradle 0, lint 16 isu (0 error), SpotBugs 0, detekt 0 (typed 0), ArchUnit lulus (8 aturan),
73 tes unit lulus. Peringatan kompilator 1 (baru): `enableStrongSkippingMode` ditandai deprecated di plugin Compose 2.0.21; properti tetap berfungsi, pengganti `featureFlags` belum terbukti ada di 2.0.21.
Tahap 3 selesai; batch ini = tahap 4 (pilihan eksplisit user), mengubah perilaku runtime di Android 15:

- `app/build.gradle.kts`: `targetSdk` 34 -> 35. Tidak ada perubahan kode, manifest, library, atau workflow.
- Hasil baca kode: `MainActivity` sudah memanggil `enableEdgeToEdge()` dan menangani insets (penegakan edge-to-edge Android 15 tidak mengubah layar utama); `setForeground()` di `runScanAndReport`
  dibungkus try/catch (penolakan FGS dataSync dari BOOT_COMPLETED pada target 35 hanya menjatuhkan scan ke worker biasa); `BootCompletedReceiver` hanya menjadwalkan ulang WorkManager.
- Risiko yang tersisa (dari dokumentasi resmi Android 15 untuk target 35): dataSync FGS dibatasi 6 jam per 24 jam lalu `Service.onTimeout`; WorkManager 2.9.1 (tetap) diduga belum menangani `onTimeout`
  (dugaan, tidak diverifikasi; penanganannya ada di WorkManager 2.10+, cluster 2b terpisah). Scan periodik default 240 menit berdurasi singkat sehingga batas 6 jam praktis tak tercapai.
- Tidak disentuh: AGP, Gradle, Kotlin, KSP, Compose, library, `compileSdk`, `minSdk`, workflow, signing, versi, kode sumber.

Rollback: `targetSdk = 34`.
Harapan CI: `build.yml` hijau, semua exit Gradle laporan 0, lint 0 error (16 isu; `OldTargetApi` tetap muncul), peringatan kompilator 1 (deprecated strong skipping), 73 tes lulus.
Status: NOT VERIFIED sampai run CI berikutnya DAN uji device di Android 15 (Gradle/SDK/device tidak ada di sandbox).
Uji device wajib (perintah dari dokumentasi resmi): `adb shell am compat enable FGS_BOOT_COMPLETED_RESTRICTIONS com.elprompter.promptvault` lalu
`adb shell am broadcast -a android.intent.action.BOOT_COMPLETED com.elprompter.promptvault` (scan tetap jalan tanpa crash); `adb shell am compat enable FGS_INTRODUCE_TIME_LIMITS com.elprompter.promptvault`
(batas waktu dataSync, tanpa crash); cek visual edge-to-edge (top bar, bottom bar, dialog, keyboard) di Android 15.

File (1 non-dokumen): `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 3: Kotlin 1.9.24 -> 2.0.21 -- Batch 1.0.15 (2026-11-28)

Run laporan ke-17 (Batch 1.0.14, activity-compose 1.9.3, commit abcc3c4) terverifikasi: semua exit Gradle 0, lint 16 isu (0 error), SpotBugs 0, detekt 0 (typed 0),
ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 0. Tahap 2b cluster 2 selesai. Batch ini = tahap 3 (pilihan eksplisit user), tahap paling berisiko:

- `build.gradle.kts` (root): plugin `org.jetbrains.kotlin.android` dan `plugin.serialization` 1.9.24 -> 2.0.21 (rilis 2.0.x terakhir); KSP 1.9.24-1.0.20 -> 2.0.21-1.0.28 (rilis google/ksp, KSP1);
  plugin baru `org.jetbrains.kotlin.plugin.compose` 2.0.21 (compiler Compose pindah ke repo Kotlin, versi = Kotlin).
- `app/build.gradle.kts`: terapkan plugin compose; hapus `composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }` (langkah migrasi resmi); detekt 1.23.6 -> 1.23.8
  (dibangun thd Kotlin 2.0.21; 1.23.6 dibangun thd 1.9.23); blok `composeCompiler { enableStrongSkippingMode = false }`.
- Strong skipping sengaja DIMATIKAN: sejak Kotlin 2.0.20 aktif otomatis dan mengubah perilaku rekomposisi; compiler 1.5.14 default mati, jadi UI berperilaku sama. Mengaktifkannya = batch terpisah.
- Tidak disentuh: AGP 8.7.3, Gradle 8.9, compileSdk/targetSdk/minSdk, Compose BOM 2024.06.00, kotlinx-serialization-json 1.6.3, Room 2.6.1, library lain, workflow, signing, versi, kode sumber.

Risiko (semua NOT VERIFIED): compiler K2 baru bisa memunculkan error/peringatan baru pada sumber yang tak diubah; properti `enableStrongSkippingMode` di plugin 2.0.21 disimpulkan ada;
AGP 8.7.3 di atas rentang uji resmi KGP 2.0.20-2.0.21 (AGP 7.1.3-8.5; Gradle 8.9 didukung); Compose runtime 1.6.8 (BOM 2024.06.00), serialization-json 1.6.3, dan Room 2.6.1 + KSP1 dengan Kotlin 2.0.21
belum terbukti; temuan SpotBugs/ArchUnit bisa bergeser karena bytecode Kotlin 2.0 berbeda (dugaan).
Rollback: Kotlin/serialization 1.9.24, KSP 1.9.24-1.0.20, hapus plugin compose + blok `composeCompiler`, pulihkan `composeOptions` 1.5.14, detekt 1.23.6.
Harapan CI: `build.yml` hijau, semua exit Gradle laporan 0, lint 0 error (16 isu), peringatan kompilator 0 (K2 boleh menambah; catat lokasi), 73 tes lulus, ArchUnit/SpotBugs/detekt bersih.
Status: NOT VERIFIED sampai run CI berikutnya (Gradle/SDK tidak ada di sandbox; dicek: dokumentasi resmi migrasi Compose compiler, tabel kompatibilitas KGP, rilis KSP, rilis detekt, `preflight_check.sh`, diff dibaca manual).

File (2 non-dokumen): `build.gradle.kts`, `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 2b cluster 2: activity-compose 1.9.1 -> 1.9.3 -- Batch 1.0.14 (2026-11-28)

Run laporan ke-16 (Batch 1.0.13, lifecycle 2.8.7, commit c0bbdf2) terverifikasi: semua exit Gradle 0, lint 16 isu (0 error, 16 warning), SpotBugs 0, detekt 0 (typed 0),
ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 0. Cluster 1 selesai; batch ini = cluster 2 dari tahap 2b, satu variabel risiko:

- `app/build.gradle.kts`: `androidx.activity:activity-compose` 1.9.1 -> 1.9.3 (rilis 1.9.x terakhir, 16 Okt 2024; patch dalam minor yang sama, catatan rilis: bug fix).
- Sengaja TIDAK dinaikkan ke 1.10+ (Jan 2025 ke atas): bukan patch dan belum terbukti kompatibel dengan Kotlin 1.9.24 / Compose BOM 2024.06.00. Ditunda ke tahap 3.
- Tidak disentuh: AGP, Gradle, Kotlin 1.9.24, KSP, Compose compiler 1.5.14, Compose BOM, library lain, `compileSdk`, `targetSdk`, `minSdk`, workflow, signing, versi.

Risiko: daftar dependensi transitif 1.9.3 tidak berhasil diambil (bisa menggeser versi core/lifecycle/Compose transitif); kompatibilitas Kotlin 1.9.24 hanya disimpulkan dari tanggal rilis
(sebelum Kotlin 2.1.0 GA) dan sifat patch-nya. Rollback: `activity-compose` kembali ke 1.9.1.
Harapan CI: `build.yml` hijau, semua exit Gradle laporan 0, lint 0 error (16 isu; `GradleDependency` activity tetap muncul karena versi target lint lebih tinggi), peringatan kompilator 0, 73 tes lulus.
Status: NOT VERIFIED sampai run CI berikutnya (Gradle/SDK tidak ada di sandbox; dicek: daftar rilis activity, `preflight_check.sh`, diff dibaca manual).

File (1 non-dokumen): `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 2b cluster 1: lifecycle 2.8.4 -> 2.8.7 -- Batch 1.0.13 (2026-11-28)

Run laporan ke-15 (Batch 1.0.12, compileSdk 35, commit a0efeb6) terverifikasi: semua exit Gradle 0, lint 16 isu (0 error, 16 warning), SpotBugs 0, detekt 0 (typed 0),
ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 0. Tahap 2 selesai; batch ini membuka tahap 2b (library AndroidX satu cluster per batch), satu variabel risiko:

- `app/build.gradle.kts`: `lifecycle-runtime-ktx`, `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose` 2.8.4 -> 2.8.7 (rilis 2.8.x terakhir, 30 Okt 2024; patch dalam minor yang sama).
  API yang dipakai kode (`AndroidViewModel`, `viewModelScope`, `collectAsStateWithLifecycle`, `Lifecycle`, `LifecycleEventObserver`) tidak berubah.
- Sengaja TIDAK dinaikkan ke 2.9+: dibangun untuk ekosistem Kotlin 2.x/Compose 1.8+ (artefak Compose 1.8 memakai kotlin-stdlib 2.1.20), tidak terbukti kompatibel dengan Kotlin 1.9.24. Ditunda ke tahap 3.
- Tidak disentuh: AGP, Gradle, Kotlin 1.9.24, KSP, Compose compiler 1.5.14, Compose BOM, library lain, `compileSdk`, `targetSdk`, `minSdk`, workflow, signing, versi.

Risiko: (a) 2.8.7 bisa menarik versi Compose transitif lebih tinggi dari BOM 2024.06.00; daftar dependensi 2.8.7 tidak berhasil diambil. (b) Kompatibilitas metadata Kotlin 1.9.24 hanya
disimpulkan dari tanggal rilis (sebelum Kotlin 2.1.0 GA). Rollback: ketiga baris lifecycle kembali ke 2.8.4.
Harapan CI: `build.yml` hijau, semua exit Gradle laporan 0, lint 0 error (16 isu; 3 `GradleDependency` lifecycle tetap muncul karena versi target lint lebih tinggi), peringatan kompilator 0, 73 tes lulus.
Status: NOT VERIFIED sampai run CI berikutnya (Gradle/SDK tidak ada di sandbox; dicek: daftar rilis lifecycle, pemakaian API di kode, `preflight_check.sh`, diff dibaca manual).

File (1 non-dokumen): `app/build.gradle.kts`.

## [TOOLCHAIN] Tahap 2: compileSdk 34 -> 35 -- Batch 1.0.12 (2026-11-28)

Run laporan ke-14 (Batch 1.0.11, AGP 8.7.3, commit fc98ca3) terverifikasi: semua exit Gradle 0, lint 16 isu (0 error), SpotBugs 0, detekt 0 (typed 0), ArchUnit lulus (8 aturan),
73 tes unit lulus, peringatan kompilator 0; `build.yml` run 249 di commit yang sama sukses (debug + release bertanda tangan). Run laporan 12-13 sempat NOT VERIFIED semua
(plugin KSP tak ter-resolve, cache Actions tersimpan hanya ~40 MB); lolos setelah cache itu dihapus. Batch ini = tahap 2 dari "naikkan toolchain bertahap", satu variabel risiko:

- `app/build.gradle.kts`: `compileSdk` 34 -> 35 (AGP 8.7.3 mendukung API 35 menurut catatan rilis resmi). `targetSdk` TETAP 34, jadi perilaku runtime aplikasi tidak berubah.
- `config/spotbugs/spotbugs.gradle.kts`: path aux classpath `platforms/android-34/android.jar` -> `android-35` (best effort; SpotBugs tetap jalan bila berkas tak ada).
- Tidak disentuh: AGP, Gradle, Kotlin 1.9.24, KSP, Compose compiler 1.5.14, library, `minSdk`, `targetSdk`, workflow, signing, versi.

Risiko: `android.jar` 35 bisa memunculkan isu lint baru atau ambiguitas overload (platform android-35 sudah ada di image `ubuntu-24.04` menurut daftar rilis runner-images). Rollback: `compileSdk` 34 dan `android-34` di skrip SpotBugs.
Harapan CI: `build.yml` hijau, semua exit Gradle laporan 0, lint 0 error (16 isu, boleh berubah), peringatan kompilator 0, 73 tes lulus, ArchUnit/SpotBugs/detekt tetap bersih.
Status: NOT VERIFIED sampai run CI berikutnya (Gradle/SDK tidak ada di sandbox; dicek: `preflight_check.sh`, diff dibaca manual).

File (2 non-dokumen): `app/build.gradle.kts`, `config/spotbugs/spotbugs.gradle.kts`.

## [TOOLCHAIN] Tahap 1: AGP 8.5.2 -> 8.7.3 -- Batch 1.0.11 (2026-11-28)

Run CI ke-11 (Batch 1.0.10, commit 7bcaa7a) terverifikasi: lint 19 -> 16 isu (0 error, 16 warning), SpotBugs 0, detekt 0 (typed 0), ArchUnit lulus (8 aturan),
73 tes unit lulus, peringatan kompilator 0, semua exit Gradle 0. Batch ini = tahap 1 dari rencana "naikkan toolchain bertahap" (pilihan eksplisit user), satu variabel risiko saja:

- `build.gradle.kts` (root): plugin `com.android.application` 8.5.2 -> 8.7.3. Menurut catatan rilis resmi AGP 8.7: min Gradle 8.9 (sama dengan pin CI, jadi workflow
  TIDAK berubah), JDK 17 (sama), maks API 35. `compileSdk`/`targetSdk` (34), Kotlin 1.9.24, KSP, Compose compiler 1.5.14, library, signing, versi tidak disentuh.
- Risiko yang diketahui: sejak AGP 8.7 `lintDebug` melempar exception bila ada `LintError` (bukan hanya peringatan); lint bawaan baru bisa menambah isu. Jalur rilis (`build.yml`)
  tidak menjalankan lint. Rollback: kembalikan versi AGP ke 8.5.2.
- Komentar lama di `gradle.properties` dan `build.yml` yang menyebut "AGP 8.5.2" bersifat historis, sengaja tidak diubah.

Harapan run 12: semua exit Gradle 0, lint 0 error (16 isu, boleh berubah bila lint baru menemukan hal baru), peringatan kompilator 0, 73 tes lulus, ArchUnit/SpotBugs/detekt tetap bersih.
Bila merah: salin akar masalah dari laporan, rollback tahap ini saja. Tahap berikut (compileSdk 35, lalu Kotlin 2.0.x, lalu targetSdk) tidak dimulai sebelum run 12 hijau.
Status: NOT VERIFIED sampai run CI berikutnya (Gradle/SDK tidak ada di sandbox; dicek: kompatibilitas AGP dari catatan rilis resmi, `preflight_check.sh`, diff dibaca manual).

File (1 non-dokumen): `build.gradle.kts`.

## [LINT] Dependency: hapus androidTest tak terpakai + documentfile 1.1.0 -- Batch 1.0.10 (2026-11-28)

Run CI ke-10 (Batch 1.0.9, commit b4e5a74) terverifikasi: lint 20 -> 19 isu (0 error; `MonochromeLauncherIcon` = 0), SpotBugs 0, detekt 0 (typed 0),
ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 0, semua exit Gradle 0. Batch ini (pilihan eksplisit user "1+2") menutup 3 dari 19 isu sisa:

- `app/build.gradle.kts`: `androidTestImplementation` `androidx.test.ext:junit:1.2.1` dan `espresso-core:3.6.1` dihapus (2 `GradleDependency`). Tidak ada
  `src/androidTest` dan tidak ada langkah workflow yang menjalankan tes instrumentasi, jadi tidak ada kode yang memakainya. `testInstrumentationRunner`
  di `defaultConfig` sengaja dibiarkan (hanya string konfigurasi, tidak memicu apa pun tanpa sumber androidTest).
- `app/build.gradle.kts`: `androidx.documentfile:documentfile` 1.0.1 -> 1.1.0 (1 `GradleDependency`). Library Java murni (tanpa dependensi Kotlin/Compose), tidak
  mengubah `compileSdk`/AGP/Kotlin. Menurut catatan rilis, 1.1.0 hanya memuat perbaikan `ClassVerificationFailures`, anotasi nullness JSpecify, dan perbaikan
  dokumentasi; API yang dipakai `FileSorter`/`VaultConfigBackup` (`fromTreeUri`, `listFiles`, `findFile`, `createFile`, dst.) tidak berubah. Jalur SAF sensitif (Insiden #7).

Harapan run 11: lint 19 -> 16 isu (0 error), peringatan kompilator tetap 0 (anotasi JSpecify pada Kotlin 1.9.24 bisa memunculkan peringatan nullness baru; bila muncul, catat
lokasinya, bukan error). Tidak disentuh: 13 `GradleDependency` lain (versi target lint jauh di atas toolchain sekarang: compileSdk 34, AGP 8.5.2, Kotlin 1.9.24;
kompatibilitas tidak bisa diperiksa di sandbox), `OldTargetApi`, portrait, `minSdk`, signing, workflow, versi.
Status: NOT VERIFIED sampai run CI berikutnya (Gradle/SDK tidak ada di sandbox; dicek: `preflight_check.sh`, diff dibaca manual, `build.gradle.kts` dibaca ulang).

File (1 non-dokumen): `app/build.gradle.kts`.

## [LINT] MonochromeLauncherIcon (layer themed icon) -- Batch 1.0.9 (2026-11-28)

Run CI ke-9 (Batch 1.0.8) terverifikasi: lint 27 -> 20 isu (0 error, 20 warning), SpotBugs 0, detekt 0 (typed 0), ArchUnit lulus (8 aturan),
73 tes unit lulus, peringatan kompilator 0, semua exit Gradle 0. Batch ini menutup 1 dari 20 isu sisa, tanpa perubahan perilaku aplikasi:

- `res/drawable/ic_launcher_monochrome.xml` (baru) + `<monochrome>` di `res/mipmap-anydpi/ic_launcher.xml` (`MonochromeLauncherIcon`): layer
  themed icon API 33+. Siluet = kartu manifest dari `ic_launcher_foreground` (geometri sama), tab dan 3 garis menjadi lubang transparan
  (`fillType="evenOdd"`; sistem hanya memakai alpha, warna diabaikan). Background dan foreground tidak berubah; device API < 33 mengabaikan layer ini.
  Manifest, widget (`@mipmap/ic_launcher`), splash, dan ikon notifikasi tidak disentuh.

Harapan run 10: lint 20 -> 19 isu (0 error). Sisa 19 = keputusan produk atau risiko tinggi: `GradleDependency` 16, `OldTargetApi` 1,
`LockedOrientationActivity` + `DiscouragedApi` 2. Tidak disentuh: `minSdk`, `targetSdk`, versi library, portrait, signing, workflow, versi.
Status: NOT VERIFIED sampai run CI berikutnya (Gradle/SDK tidak ada di sandbox; dicek: `xmllint`, `preflight_check.sh`, pratinjau siluet, diff dibaca manual).

File (2 non-dokumen): `res/drawable/ic_launcher_monochrome.xml` (baru), `res/mipmap-anydpi/ic_launcher.xml`.

## [LINT] Lint tahap 2: mipmap-anydpi, ellipsis, mutableIntStateOf -- Batch 1.0.8 (2026-11-28)

Run CI ke-8 (Batch 1.0.7) terverifikasi: lint 75 -> 27 isu (0 error; RedundantLabel, UnusedAttribute, TypographyDashes, PluralsCandidate = 0),
SpotBugs 0, detekt 0 (typed 0), ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 0. Batch ini menutup 7 dari 27 isu sisa,
semuanya mekanis dan tanpa perubahan perilaku:

- `res/mipmap-anydpi-v26/` -> `res/mipmap-anydpi/` (`ObsoleteSdkInt`; minSdk 26 sehingga qualifier `-v26` tidak berguna). `ic_launcher_round.xml`
  dihapus (`UnusedResources`): isinya identik dengan `ic_launcher.xml` dan tidak dirujuk (manifest memakai `@mipmap/ic_launcher` untuk `roundIcon`).
- `res/values/strings.xml`: 2 teks "..." -> "…" (`TypographyEllipsis`: "Menyambungkan…", "Memeriksa rilis terbaru…").
- `ui/screens/ActivityLogScreen.kt`, `HomeScreen.kt`, `OnboardingScreen.kt`: `remember { mutableStateOf(0) }` -> `mutableIntStateOf(0)` untuk `tab`,
  `selectedHomeTab`, `index` (`AutoboxingStateCreation`); `remember` biasa (bukan saveable), delegasi `by` tetap, tanpa boxing Int.

Harapan run 9: lint 27 -> 20 isu (0 error). Tidak disentuh: `minSdk`, `targetSdk`, versi library (`GradleDependency` 16), `OldTargetApi`, portrait,
`MonochromeLauncherIcon`, signing, workflow, versi. Status: NOT VERIFIED sampai run CI berikutnya (Gradle/SDK tidak ada di sandbox; dicek:
`xmllint`, `preflight_check.sh`, diff dibaca manual).

File (6, di atas batas 5; permintaan eksplisit "Lint tahap 2"): `res/mipmap-anydpi/ic_launcher.xml` (dipindah) + `ic_launcher_round.xml` (dihapus),
`res/values/strings.xml`, `ActivityLogScreen.kt`, `HomeScreen.kt`, `OnboardingScreen.kt`.

## [LINT] Lint ringan + restrukturisasi PROJECT_STATE -- Batch 1.0.7 (2026-11-28)

Run CI ke-7 (Batch 1.0.6) terverifikasi: SpotBugs 89 -> 0 (filter G-H dan perbaikan `moveFile`/`ensureActive()` bekerja), detekt 0 (typed 0),
ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 0, `lintDebug` 0 error (75 isu, 72 warning). Batch ini menyentuh
perbaikan lint yang aman dan tanpa perubahan perilaku (sisa isu = keputusan produk, dicatat di `PROJECT_STATE.md`):

- `AndroidManifest.xml`: label `MainActivity` yang sama dengan label aplikasi dihapus (`RedundantLabel`); `tools:targetApi="33"` di `<application>`
  untuk `enableOnBackInvokedCallback` (`UnusedAttribute`, minSdk 26).
- `res/xml/widget_scan_info.xml`: `tools:targetApi="31"` untuk atribut widget API 31+ (`maxResize*`, `targetCell*`, `previewLayout`; 5 `UnusedAttribute`).
  Atribut tidak berubah, device API < 31 tetap mengabaikannya seperti sebelumnya.
- `worker/AutoSortNotification.kt`: guard `SDK_INT < O` di `ensureChannel` dihapus (`ObsoleteSdkInt`; minSdk 26, tidak pernah tercapai).
- `res/values/strings.xml`: 21 teks UI " -- " -> " — " (`TypographyDashes`); hanya tipografi.
- `app/lint.xml` (baru): `PluralsCandidate` diabaikan hanya untuk `values/strings.xml` (Bahasa Indonesia tidak punya bentuk jamak, jadi `<plurals>`
  identik dengan `<string>`; 19+ isu false positive). Locale lain, bila ditambah, tetap diperiksa.
- Docs: `PROJECT_STATE.md` 154 KB -> live-state ringkas (identitas, aturan pinned, risiko terbuka, satu `[RESUME POINT]`); riwayat dipindah ke digest
  `docs/archive/RIWAYAT_PROJECT_STATE.md`; `PROJECT_STATE_ARCHIVE.md` dipindah ke `docs/archive/`. README/MAINTENANCE/TROUBLESHOOTING disesuaikan.

Tidak disentuh: `minSdk` (26), `targetSdk`, versi library (`GradleDependency`), orientasi portrait, `mipmap-anydpi-v26`, signing, workflow, versi.
Status: NOT VERIFIED sampai run CI berikutnya (Gradle/SDK tidak ada di sandbox; dicek: `xmllint`, `preflight_check.sh`, diff dibaca manual).

File: `AndroidManifest.xml`, `res/xml/widget_scan_info.xml`, `worker/AutoSortNotification.kt`, `res/values/strings.xml`, `app/lint.xml`.

## [FIX] Triase 89 temuan SpotBugs: bug move Shizuku + pembatalan coroutine -- Batch 1.0.6 (2026-11-28)

Run CI ke-6 (Batch 1.0.5) terverifikasi: SpotBugs 476 -> 89 persis sesuai prediksi (filter Batch 1.0.5 bekerja), lint 0 error (72 warning),
detekt 0 temuan (typed 0), ArchUnit lulus (8 aturan), 73 tes unit lulus, peringatan kompilator 0. Ke-89 temuan yang tersisa dibaca satu per satu di sumber:

- `shizuku/FileOpsUserService.kt` (bug nyata, RV_RETURN_VALUE_IGNORED_BAD_PRACTICE): `moveFile` memanggil `src.delete()` tanpa cek lalu selalu
  mengembalikan `true`. Bila file asli gagal dihapus setelah salinan sukses, app mencatat pemindahan berhasil sementara file masih di Downloads,
  sehingga scan berikutnya mensortirnya lagi (strategi RENAME = duplikat `_1`, `_2`, ... tiap scan). Kini: `true` hanya bila `src` benar-benar
  hilang; bila tidak, salinan di tujuan dibatalkan dan hasilnya `false` (app mencatat "Gagal memindahkan" seperti kegagalan Shizuku lain).
- `util/FileSorter.kt` (`syncConfigBackupToSafRoot`) dan `worker/ScanExecution.kt` (`logWorkerFailure`): `catch (Exception)` di fungsi suspend
  ikut menelan `CancellationException`. Handler tetap best-effort, tetapi kini memanggil `currentCoroutineContext().ensureActive()` sehingga
  pembatalan coroutine/worker tetap merambat; tanpa pembatalan, perilaku sama persis.
- `config/spotbugs/exclude.xml` (blok G-H, bukti per blok di komentar file): 76 NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE disaring di 18 kelas yang
  semua titiknya dibaca (artefak kompilator: `Composer.rememberedValue()` dari `remember`, dan nilai balik `Object` fungsi `suspend`; tidak ada
  satu pun panggilan API platform Java yang bisa null). 7 RV_RETURN_VALUE_IGNORED_BAD_PRACTICE (`mkdirs()`/`delete()` best-effort yang kegagalannya
  tertangkap di langkah berikutnya) dan 4 DE_MIGHT_IGNORE (`scanFile` kosmetik + catch backup config) disaring di `FileSorter`/`UpdateRepository`.

Harapan run 7: SpotBugs 89 -> 0. Status: NOT VERIFIED sampai run CI berikutnya (Gradle/SDK tidak tersedia di sandbox: Maven/Google diblokir;
dicek: preflight_check.sh lulus, xmllint, regex Class diuji terhadap nama kelas bytecode, sintaks Kotlin dibaca manual).

File: `shizuku/FileOpsUserService.kt`, `util/FileSorter.kt`, `worker/ScanExecution.kt`, `config/spotbugs/exclude.xml`.

## [FIX] Triase SpotBugs 476 temuan + batas lokasi laporan 80 -- Batch 1.0.5 (2026-11-28)

Run CI ke-5 (Batch 1.0.4) terverifikasi: lint 0 error, detekt 0 temuan (typed 0), ArchUnit lulus (8 aturan), 73 tes unit lulus,
peringatan kompilator 0. SpotBugs tetap 476 temuan, kini dengan contoh lokasi per aturan. Batch ini mentriase daftar itu:

- `config/spotbugs/exclude.xml`: 387 temuan disaring dengan bukti per blok (komentar di file): gaya penamaan (NM_*), artefak Compose/Kotlin
  (BC_VACUOUS_INSTANCEOF, BC_BAD_CAST_TO_ABSTRACT_COLLECTION, NP_PARAMETER_MUST_BE_NONNULL_BUT_MARKED_AS_NULLABLE, NP_NONNULL_PARAM_VIOLATION),
  dan temuan tunggal yang dibaca di sumber (DM_EXIT Shizuku `destroy`, `object ShizukuManager`, `TEMP_FILE_MARKERS`, pola `use {}` Kotlin).
  Tersisa 89 temuan yang sengaja tetap tampil: NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE 76, RV_RETURN_VALUE_IGNORED_BAD_PRACTICE 8, DE_MIGHT_IGNORE 5.
- `.github/workflows/android-artifact.yml`: laporan SpotBugs menampilkan maks 80 lokasi per aturan (sebelumnya 6) supaya 76 titik
  NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE bisa dibaca semuanya. Hanya format laporan; gerbang lulus/gagal dan task Gradle tidak berubah.

Tidak ada perubahan kode app maupun perilaku. Status: NOT VERIFIED sampai run CI berikutnya (filter diuji dengan SpotBugs 4.8.6 asli pada jar
sampel dan jq 1.7.1 pada SARIF sintetis; bytecode Sortify tidak bisa dikompilasi di sandbox).

File: `config/spotbugs/exclude.xml`, `.github/workflows/android-artifact.yml`.

## [FIX] Sisa deprecated ikon + laporan SpotBugs berisi contoh per aturan -- Batch 1.0.4 (2026-11-28)

Run CI ke-4 (Batch 1.0.3) mengonfirmasi hasil sebelumnya: lint 0 error, detekt 0 temuan (typed 0), ArchUnit lulus (8 aturan),
73 tes unit lulus, peringatan kompilator turun 9 -> 1. Batch ini:

- `SettingsScreen.kt`: `Icons.Filled.HelpOutline` -> `Icons.AutoMirrored.Filled.HelpOutline` (peringatan deprecated terakhir).
- `.github/workflows/android-artifact.yml`: bagian SpotBugs di `laporan-untuk-claude.txt` tidak lagi memotong 120 lokasi pertama
  secara alfabetis (aturan terbesar tak pernah kelihatan); kini tiap aturan menampilkan maks 6 lokasi + pesan SpotBugs (160 karakter).
  Hanya format laporan -- gerbang lulus/gagal, task Gradle, dan app tidak berubah.

Tidak ada perubahan perilaku app. Status: NOT VERIFIED sampai run CI berikutnya (filter jq diuji pada SARIF sintetis, workflow lolos
actionlint; Gradle tidak bisa dijalankan di sandbox).

File: `ui/screens/SettingsScreen.kt`, `.github/workflows/android-artifact.yml`.

## [FIX] Peringatan deprecated ikon -> Icons.AutoMirrored -- Batch 1.0.3 (2026-11-28)

Run CI ke-3 (Batch 1.0.2) mengonfirmasi perbaikan sebelumnya: lint 0 error, detekt 0 temuan (typed 0), ArchUnit lulus (8 aturan),
73 tes unit lulus. Sisa peringatan kompilator (9 deprecated) dikerjakan: 8 pemakaian ikon `Icons.Filled.*` (ArrowBack, Undo, Rule,
HelpOutline, CompareArrows, PlaylistAdd) pindah ke `Icons.AutoMirrored.Filled.*`. Tampilan di locale kiri-ke-kanan (Indonesia) sama
persis; ikon hanya ikut mencermin bila app dipakai di locale kanan-ke-kiri. Sisa 1 peringatan (`SettingsScreen.kt:202`, HelpOutline)
ditunda ke batch berikutnya karena batas 5 file per task.

File: `ui/components/VaultTopBar.kt`, `ui/screens/ActivityLogScreen.kt`, `ui/screens/HomeScreen.kt`, `ui/screens/OnboardingScreen.kt`,
`ui/screens/RuleListScreen.kt`. Status: NOT VERIFIED sampai run CI berikutnya (sandbox tanpa Gradle/SDK; hanya cek sintaks).

## [FIX] Lint NewApi + temuan detekt dari laporan CI run 2 -- Batch 1.0.2 (2026-11-28)

Run CI ke-2 (Batch 1.0.1): ArchUnit lulus (8 aturan), 73 tes unit lulus, tetapi `lintDebug` gagal karena 1 error `NewApi`
dan detekt melaporkan 2 temuan (typed: 5). Semua temuan itu diperbaiki tanpa mengubah perilaku yang terlihat user:

- `CrashLogger`: `longVersionCode` (API 28) diganti `PackageInfoCompat.getLongVersionCode` (minSdk 26) -- format log crash sama.
- `ScanExecution`: `catch (e: Exception)` + `e is SecurityException` dipecah jadi dua blok catch; hasil tetap
  `SecurityException` -> `Result.failure()`, lainnya -> `Result.retry()`, pencatatan ke Log Aktivitas tetap.
- `ScanWidgetProvider`: `runBlocking` di Main thread diganti `goAsync()` + `Dispatchers.IO` untuk membaca ringkasan scan terakhir.
- `FileSorter` (2 tempat) dan `ShizukuManager`: `!!` dihilangkan (nama dibaca sekali; `checkNotNull` dengan pesan jelas).

Tidak dikerjakan di batch ini: 475 temuan SpotBugs (sebagian besar bising bytecode Kotlin), 9 peringatan deprecated ikon
AutoMirrored, peringatan lint lain. Status: NOT VERIFIED sampai run CI berikutnya (sandbox tanpa Gradle/SDK; hanya cek sintaks).

File: `util/CrashLogger.kt`, `worker/ScanExecution.kt`, `widget/ScanWidgetProvider.kt`, `util/FileSorter.kt`, `shizuku/ShizukuManager.kt`.

## [CI] Satu artifact laporan + perbaikan tes ArchUnit -- Batch 1.0.1 (2026-11-28)

Artifact hasil mentah terpisah dihapus: workflow laporan kini hanya menghasilkan satu artifact `laporan-untuk-claude`.
Tes `ArchitectureTest` gagal dikompilasi di run CI pertama (`classes.size()` -> `classes.size`), sehingga ArchUnit dan seluruh tes unit
tidak berjalan; diperbaiki. Tidak ada perubahan perilaku app. Status: NOT VERIFIED sampai run CI berikutnya.

File: `.github/workflows/android-artifact.yml`, `app/src/test/.../ArchitectureTest.kt`, `config/spotbugs/exclude.xml` (komentar).

## [CI] Workflow Boomly diadaptasi ke Sortify -- Batch 1.0.0 (2026-11-28)

Build/rilis disederhanakan (build debug -> build signed release -> GitHub Release dengan jalur cadangan, runner dipin
`ubuntu-24.04`), dan analisis statis + tes unit pindah ke workflow paralel non-blocking yang menghasilkan
`laporan-untuk-claude.txt` (detekt, lint, SpotBugs, ArchUnit, tes, peringatan kompilator). Tidak ada perubahan perilaku app.
Tag Release, nama APK, dan judul Release tetap sama (dibaca updater in-app).

File: `.github/workflows/build.yml`, `.github/workflows/android-artifact.yml` (baru), `config/detekt/*` (baru),
`config/spotbugs/*` (baru), `app/build.gradle.kts`, `app/src/test/.../ArchitectureTest.kt` (baru).
Status: NOT VERIFIED -- belum ada run CI setelah perubahan ini.

## [UI][MATERIAL3] Kilau di tepi kartu dibuat lebih kelihatan (2026-09-12)

Kilau hijau lembut di tepi kartu/kontrol sebelumnya terlalu tipis, hampir
tidak terlihat di layar HP. Sekarang dinaikkan intensitasnya supaya lebih
jelas kelihatan tanpa jadi mencolok.

File diubah (1): `ui/theme/Material3Tokens.kt`.

## [UI][MATERIAL3] Perbaikan kecil: slot "tenggelam" tidak lagi ikut berkilau (2026-09-12)

Track tab "Beranda"/"Tampilan" (dan slot tenggelam lain sejenis) sempat ikut
tampil berkilau seperti kartu mengambang setelah pembaruan sebelumnya --
sekarang dikecualikan, slot tenggelam tetap terlihat rata/tenggelam
sepenuhnya, kilau hanya muncul di kartu/kontrol yang memang mengambang.

File diubah (2): `ui/theme/Material3Tokens.kt`, `ui/components/TactileSurface.kt`.

## [UI][MATERIAL3] Kartu & kontrol kini punya sentuhan visual sendiri -- "facet glint" (2026-09-12)

Gaya "Material 3 Murni" sebelumnya cuma polos di sisi permukaan kartu/kontrol
(beda dari 3 gaya lain yang masing-masing sudah punya sentuhan visual khas).
Sekarang tepi kartu & kontrol punya garis tipis hijau gemstone lembut yang
paling terang di satu sudut lalu meluruh -- kesan kilau satu sisi batu
potong, selaras arah sudut diagonal yang sudah ada. Tidak mengubah ukuran
atau layout apa pun.

File diubah (2): `ui/theme/Material3Tokens.kt` (baru), `ui/components/TactileSurface.kt`.

## [UI] Tab "Beranda"/"Tampilan" (segmented control) sekarang ikut shape tiap gaya (2026-09-12)

Sudut track & pil aktif tab Home (sebelumnya sudut bulat statis, sama di
ke-4 gaya) sekarang ikut identitas bentuk gaya yang aktif -- diagonal notch
di Material 3, sudut lebih membulat di Cupertino/Glassmorphism, sudut
dipotong tegas di Neumorphism. Ukuran radius tidak berubah, cuma bentuknya
yang sekarang theme-aware.

File diubah (2): `ui/components/SegmentedControl.kt`, `ui/theme/Shapes.kt`.

## [UI][MATERIAL3] Rombak total gaya "Material 3 Murni" -- gemstone, editorial, diagonal-notch (2026-09-12)

Atas permintaan user: warna aksen, typography, dan shape gaya "Material 3
Murni" dirombak total supaya lebih khas & tidak generik, tetap tenang/calm.
Warna aksen sekarang palet "gemstone" (Emerald/Amethyst/Topaz/Sapphire).
Judul & label besar pakai typeface serif bergaya editorial. Sudut kartu &
kontrol sekarang asimetris ("diagonal notch") -- signature baru yang beda
dari 3 gaya lain (Cupertino, Neumorphism, Glassmorphism). 3 gaya lain 0
berubah.

File diubah (3): `ui/theme/Color.kt`, `ui/theme/Type.kt`, `ui/theme/Shapes.kt`.

## [STATUS] Project dilabeli DISCONTINUED, Fase 3 tetap welcome (2026-08-29)

Atas instruksi user: badge status "DISCONTINUED" ditambah di `README.md` +
`PROJECT_STATE.md` + `ROADMAP.md`. Bukan proyek mati/diarsipkan -- app 100%
fungsional, Fase 1 & 2 sudah selesai semua sejak sebelumnya. Fase 3 di
`ROADMAP.md` TETAP terbuka sama seperti sebelumnya (dari awal memang sudah
butuh disebut eksplisit by name, status ini tidak mengubah itu). 0 kode
disentuh.

## [REBRAND] Nama tampilan PromptVault -> Sortify (2026-08-29)

Instruksi eksplisit user: nama app dinilai kurang "simpel, memorable, dan
konteks aplikasi langsung tersampaikan" -- dipilih **Sortify** dari 4
kandidat yang diajukan (Sortify/AutoSort/Tidyload/DropSort). Diaudit dulu
sebelum eksekusi: literal "PromptVault" ternyata bukan cuma branding, tapi
juga kontrak folder fungsional di banyak tempat (`SAF_ROOT_FOLDER_NAME`,
`BackupManager.ROOT_FOLDER_NAME`, `UpdateRepository.REPO`, class
`PromptVaultApp`/`PromptVaultRoot`). Scope rename jadi **cuma nama
tampilan** (`app_name` + 13 string murni-branding lain, judul dokumentasi)
-- `applicationId`, nama file/class Kotlin, nama folder default di
Downloads/SAF, dan nama repo GitHub **SENGAJA TETAP** `PromptVault` (zero
touch, sesuai instruksi user "jangan sentuh bagian vital/stable"). 8 string
lain yang menyebut "PromptVault" sebagai NAMA FOLDER ASLI (bukan brand)
sengaja TIDAK diubah -- ganti teksnya doang tanpa ganti foldernya beneran
malah bikin app "bohong" ke user. Detail audit lengkap per-string &
alasannya: `PROJECT_STATE.md`.

File diubah (2 kode): `strings.xml` (14 dari 22 string "PromptVault" jadi
"Sortify"), `settings.gradle.kts` (label Gradle kosmetik). Docs (VIP,
di luar limit): `README.md`, `PROJECT_STATE.md`, `MAINTENANCE.md`,
`ROADMAP.md`, `TROUBLESHOOTING.md`, `FILE_MANIFEST.txt`, `CHANGELOG.md`
ini sendiri -- semua cuma judul/header, 0 riwayat log lama ditulis ulang.

## [UI][GLASSMORPHISM] colorScheme & aksen ke-4 -- MENUTUP 4/4 sumbu Glass (2026-08-29)

Menyusul typography+shape di bawah: GLASSMORPHISM sekarang dapat
`colorScheme` sendiri (`GlassIce`/`GlassFrost`/`GlassPrism`, semua hue
dingin, kontras dihitung lulus AAA) + aksen ke-4 "Glacier" untuk ikon menu
Pengaturan. Dengan ini SEMUA 4 sumbu identitas visual Glassmorphism
(typography, shape, warna, aksen ke-4) sudah lengkap kondisional per
`themeStyle`, terpisah total dari MATERIAL3 -- pola sama seperti
Neumorphism/Blade Runner yang sudah menutup 4/4-nya duluan.

File diubah (3): `ui/theme/Color.kt` (+14 val warna baru), `ui/theme/Theme.kt`
(parsial, `colorScheme`/`extraColors` GLASSMORPHISM jadi cabang sendiri),
`ui/theme/GlassTokens.kt` (parsial, javadoc saja).

## [DOCS] Arsipkan riwayat batch usang + sinkronisasi README.md & CHANGELOG.md (2026-08-29)

Housekeeping dokumentasi, 0 kode disentuh. `PROJECT_STATE.md` dipangkas
dari riwayat batch versi manual pra-governance (`v8.35.6` s/d `Insiden #6`)
ke file baru `PROJECT_STATE_ARCHIVE.md` (0 histori hilang, cuma dipindah).
`README.md` disinkronkan (buang nomor versi hardcode yang usang, tambah
ringkasan status 4 gaya tema). Entri CHANGELOG ini sendiri + entri
colorScheme/aksen ke-4 di atas ditambahkan sekaligus karena sebelumnya
sempat ketinggalan tidak tercatat di sini (lihat detail lengkap di
`PROJECT_STATE.md`).

## [UI][GLASSMORPHISM] Shape "frosted-glass corner" -- pisah dari MATERIAL3 (2026-08-29)

Menyusul typography di bawah: GLASSMORPHISM sekarang dapat shape sendiri,
`GlassShapes` -- radius PALING besar/lembut dari 4 gaya (10/14/20/28/36dp)
untuk kesan "sudut kaca beku" yang lebih plush/bubble-like dibanding
Cupertino. MATERIAL3 tetap `PromptVaultShapes` lama, 0 berubah.

Progres Glass: typography + shape sudah dipisah dari MATERIAL3. colorScheme
& aksen ke-4 masih menyusul kalau diminta lanjut.

File diubah (3): `ui/theme/Shapes.kt` (+`GlassShapes`), `ui/theme/Theme.kt`
(parsial), `ui/theme/GlassTokens.kt` (parsial, javadoc saja).

## [UI][GLASSMORPHISM] Perkuat typography Glassmorphism murni -- pisah dari MATERIAL3 (2026-08-29)

GLASSMORPHISM & MATERIAL3 sebelumnya berbagi typography M3 baku yang sama
persis. Sekarang GLASSMORPHISM dapat `GlassTypography` sendiri: role
display/headline/titleLarge/labelLarge lebih tebal (Medium/SemiBold) +
letter-spacing sedikit lebih lebar untuk lebih menonjol di atas fill
translucent/blur, role body/label kecil tetap ringan (M3 baku) demi kesan
"kaca lapang". MATERIAL3 sendiri 0 berubah.

Catatan: syarat lama "typography Glassmorphism tidak boleh disentuh"
(v8.23.0) di-supersede eksplisit oleh instruksi user sesi ini -- dicatat
di `GlassTokens.kt` (paragraf lama TIDAK dihapus, cuma ditandai usang).

File diubah (3): `ui/theme/Type.kt` (+`GlassTypography`), `ui/theme/Theme.kt`
(parsial), `ui/theme/GlassTokens.kt` (parsial, javadoc saja).

## [UI][NEUMORPHISM] Aksen ke-4 "Pengaturan" -> Neon Magenta (BR2049) -- menutup 4/4 sumbu Blade Runner (2026-08-29)

Menyusul shape+typography di bawah: slot warna aksen ke-4 (ikon menu
"Pengaturan" di Home) khusus gaya Neumorphism sekarang pakai warna
sendiri, `NeoMagenta` (neon magenta/pink khas Blade Runner 2049, dipilih
user dari 4 opsi), bukan lagi reuse warna Cupertino/M3 lama. Dengan ini
identitas visual Blade Runner (warna + shape + tipografi + aksen ke-4)
sudah lengkap 4/4.

File diubah (2): `ui/theme/Color.kt` (+`NeoMagenta`/`NeoMagentaContainer`),
`ui/theme/Theme.kt` (parsial, `NeumorphismExtra` + wiring `when`).

**Catatan proses**: entri ini + 3 entri di bawahnya (shape+typography,
rebalance Amber, skema warna) di-backfill/ditambahkan sekaligus setelah
ditemukan CI selama ini publish body Release dari section TERATAS file
ini, bukan dari `PROJECT_STATE.md` -- 3 batch sebelumnya cuma tercatat di
`PROJECT_STATE.md` sehingga Release GitHub sempat nampilin deskripsi
batch lama (v1.0.225 nampilin judul batch 2026-08-28). Mulai sekarang,
tiap batch yang di-push wajib juga dapat entri singkat di sini.

## [UI][NEUMORPHISM] Shape + Typography ala Blade Runner, menyusul skema warna (2026-08-29)

`ui/theme/Shapes.kt`: `NeumorphismShapes` baru, keluarga `CutCornerShape`
(sudut potong tegas, kebalikan arah `CupertinoShapes` yang bulat/lembut) --
nilai dp per tingkat disamakan persis skala M3 baku (`PromptVaultShapes`,
4/8/12/16/28) demi 0 perubahan ukuran komponen.

`ui/theme/Type.kt`: `NeumorphismTypography` baru -- role
display/headline/titleLarge/label pakai `CodeFont` (monospace) + bold/
semibold + letter-spacing lebar ("signage neon/HUD terminal" khas Blade
Runner), role titleMedium/titleSmall/body tetap `Sans` demi keterbacaan.
Ukuran/line-height 100% reuse skala M3 baku.

`ui/theme/Theme.kt`: `typography`/`shapes` di `PromptVaultTheme` diubah
dari ternary `isCupertino` jadi `when(themeStyle)` 3-cabang (pola sama
persis `colorScheme`) -- NEUMORPHISM sekarang dapat 2 aset barunya
sendiri, 3 gaya lain 0 berubah.

File diubah (3): `ui/theme/Shapes.kt`, `ui/theme/Type.kt`, `ui/theme/Theme.kt`.

## [UI][NEUMORPHISM] Rebalance porsi Amber -- CTA "Scan Sekarang" (2026-08-29)

User lapor via screenshot: gaya Neumorphism (Blade Runner) kerasa lebih
dominan teal drpd amber walau kontras warna sudah seimbang -- akar
masalahnya bobot visual (elemen besar/filled pakai `primary` teal, amber
cuma di ikon kecil). Fix: tombol CTA "Scan Sekarang" (elemen paling
menonjol di Home) khusus gaya Neumorphism sekarang pakai
`colors.tertiary`/`onTertiary` (amber), 3 gaya lain tetap `primary`.

File diubah (1): `ui/screens/HomeScreen.kt` (parsial).

## [UI][NEUMORPHISM] Skema warna baru "Teal & Amber (Blade Runner)" -- khusus gaya Neumorphism (2026-08-29)

Instruksi eksplisit user: skema warna Teal & Amber ala Blade Runner,
khusus gaya Neumorphism saja. Palet baru di `Color.kt`
(`NeoTeal`/`NeoTealDeep`/`NeoAmber` + varian on/container, semua lulus
WCAG AA teks minimum, dihitung via script kontras). `Theme.kt`:
`colorScheme` di `PromptVaultTheme` diubah dari ternary `isCupertino` jadi
`when(themeStyle)` 3-cabang -- NEUMORPHISM dapat `NeumorphismColors`
sendiri. Neutral/background/surface/error/outline/shape/typography/aksen
ke-4 100% reuse token lama (0 berubah) -- scope sengaja cuma warna.

File diubah (2): `ui/theme/Color.kt` (+palet baru), `ui/theme/Theme.kt`
(parsial, `colorScheme` 3-cabang).

## [UI] Stacked Cards Effect kiri-atas/3-lapis -- diperluas ke SEMUA VaultCard (2026-08-28)

Lanjutan batch sebelumnya (efek awalnya cuma di 1 kartu manifest Home).
User tanya "kenapa cuman 1 yang dapat", ditawari pilihan, user pilih:
terapkan ke SEMUA `VaultCard` termasuk 2 `LazyColumn` rapat
(`RuleListScreen`, `ActivityLogScreen`), menerima konsekuensi jarak
antar-item jadi lebih renggang di situ.

`VaultCard.kt`: `stackedCards=true` diganti `stackedCardsTopLeft=true` (1
baris) -- menjalar otomatis ke semua >10 caller. `HomeScreen.kt`: workaround
`TactileSurface` langsung dibalik ke `VaultCard()` polos (sudah tidak perlu
lagi). `NeumorphTokens.kt`/`TactileSurface.kt` tidak disentuh -- infra
varian baru sudah ada dari batch sebelumnya.

Dampak yang DIKETAHUI & DITERIMA user: list Kelola Rule & tab Undo Riwayat
Aktivitas sekarang berjarak lebih renggang antar-kartu.

File diubah (2): `ui/components/VaultCard.kt` (parsial, 1 baris),
`ui/screens/HomeScreen.kt` (parsial, revert 1 call site).

## [UI] Stacked Cards Effect kartu manifest Home -- arah kiri-atas, 3 lapis, tanpa terpotong (2026-08-28)

Instruksi user (via screenshot): balik arah stacked-card effect kartu
manifest/statistik Home ke kiri-atas, 3 lapis (bekas 1), tanpa
kepotong/bocor ke elemen lain, dan tiap lapis wajib kontras jelas (tidak
"nyaru").

Efek lama dipakai bersama lewat `VaultCard` di >10 layar termasuk 2
`LazyColumn` rapat (`RuleListScreen`, `ActivityLogScreen`, gap cuma 4dp) --
menimpa langsung bakal merusak jarak antar-item di situ. Fix: opt-in KEDUA
yang terpisah total (`stackedCardsTopLeft`), token/fungsi lama 0 berubah,
dipasang HANYA di kartu manifest Home (panggil `TactileSurface` langsung,
bukan lewat `VaultCard`).

`NeumorphTokens.kt`: token baru `StackedCardOffsetTopLeft` (8dp/lapis),
`StackedCardInsetTopLeft` (28dp, ruang wajib via `Modifier.padding` supaya
lapis tidak bocor/kepotong), `StackedCardColorsTopLeft` (3 warna existing,
menaik terang makin jauh dari kartu: `SurfaceContainerHigh` ->
`SurfaceContainerHighest` -> `Outline`), `Modifier.stackedCardsTopLeft()`
(offset `Offset(-shift,-shift)`, arah dibalik dari versi lama). 

`TactileSurface.kt`: parameter baru `stackedCardsTopLeft: Boolean = false`,
padding inset ditempel SEBELUM draw di modifier chain (pola sama dgn efek
lama, 0 wrapper `Box` baru). `HomeScreen.kt`: 1 pemanggilan `VaultCard`
(kartu manifest) diganti `TactileSurface` langsung + flag baru, isi konten
0 berubah. `VaultCard.kt`: 0 disentuh -- semua caller lain tetap efek lama
(kanan-bawah, 1 lapis).

Belum diverifikasi build CI/device nyata (sandbox sesi ini tanpa akses
jaringan Gradle).

File diubah (3): `ui/theme/NeumorphTokens.kt` (parsial, additive),
`ui/components/TactileSurface.kt` (parsial), `ui/screens/HomeScreen.kt`
(parsial, 1 call site).

## [FIX] CI merah lagi di "Read app version" -- fix sesi lalu ternyata tidak pernah sampai ke repo (2026-08-28)

User upload log Actions asli: job `build` gagal di step "Read app version",
exit code 1, `assembleRelease` tidak pernah jalan. Root cause SAMA PERSIS
dgn insiden yg "sudah difix" sesi sebelumnya (regex `grep -oP` cuma cocok
literal string, sementara `versionName` sekarang ekspresi Kotlin) -- bedanya
fix itu ternyata tidak pernah benar2 nyampe ke repo (root cause proses:
`.github/workflows/*` dotfile, sengaja dikecualikan dari cleanup skrip
Termux, tapi sandbox Claude sesi lalu mewarisi versi BASI file ini dari
sesi sebelumnya lalu ikut ter-zip & menimpa balik fix yg sudah benar di
repo user).

Fix (ulang): `.github/workflows/build.yml` -- `VERSION=$(grep -oP
'versionName = "\K[^"]+' app/build.gradle.kts)` diganti
`VERSION="1.0.$GITHUB_RUN_NUMBER"` (identik formula fix sebelumnya, 1:1
sama dgn fallback di `app/build.gradle.kts`).

File diubah (1): `.github/workflows/build.yml` (parsial, 1 baris).

## [CUPERTINO] Warna sistem iOS -- tutup item TERAKHIR, restyling Cupertino murni tahap awal TUNTAS 3/3 (2026-08-28)

Instruksi user: "lanjut fase terakhir penyempurnaan theme Cupertino style
murni!!" -- 1 item tersisa dari 3 ("warna sistem", lihat entri di bawah).
Audit dulu: grep `Color(0x...)` di luar package `ui/theme` = 0 hasil,
seluruh app 100% konsumsi warna lewat `MaterialTheme.colorScheme`/
`VaultTheme.extraColors` -- aman full-swap kondisional tanpa sentuh call
site satu-satu, pola identik shapes/typography.

Hue diambil dari nilai publik Apple HIG (dark appearance): systemBlue
#0A84FF, systemTeal #64D2FF, systemOrange #FF9F0A, systemRed #FF453A,
systemIndigo #5E5CE6. Tone (S/L) DIHITUNG ULANG (bukan dipakai mentah) --
nilai Apple mentah gagal WCAG >=4.5:1 di surface app ini (dikalibrasi utk
`systemBackground` iOS asli yang lebih gelap); tone final lulus AA
(5.24-7.33:1 foreground, 6.75-8.37:1 on-fill/on-container).

`Color.kt`: 18 val baru (Blue/Teal/Orange/Red + on/container tiap satu,
Indigo + container utk aksen ke-4). `Theme.kt`: `CupertinoColors`
(`ColorScheme` baru, primary/secondary/tertiary/error = 4 warna sistem,
neutral 100% reuse `PromptVaultColors`) + `CupertinoExtra` (`slate` =
`CupertinoIndigo`); `colorScheme` & `LocalVaultExtraColors` di
`PromptVaultTheme` kondisional per `themeStyle`, pola identik
`shapes`/`typography`. `PromptVaultColors`/`VaultExtra` (3 gaya lain) 0
disentuh. `CupertinoTokens.kt`: javadoc diperbarui, 0 item wajib tersisa
dari checklist restyling Cupertino awal.

File diubah (3): `ui/theme/Color.kt` (parsial, 18 val baru), `ui/theme/
Theme.kt` (parsial, `CupertinoColors`/`CupertinoExtra` + kondisional),
`ui/theme/CupertinoTokens.kt` (parsial, javadoc only).

## [CUPERTINO] Typography scale iOS-ish (HIG) -- kondisional per gaya, pola identik shapes (2026-08-27)

Instruksi user: "sempurnakan Cupertino style murni!!" -- lanjutan 2 item
pending di javadoc `CupertinoTokens.kt` (typography scale, warna sistem).
Dipilih typography (bukan warna sistem) krn mekanismenya sudah ada preseden
persis: `shapes` di `Theme.kt` sudah kondisional per `themeStyle`
(`CupertinoShapes` vs `PromptVaultShapes`) -- tinggal replikasi pola yang
sama utk `typography`, scope 1 batch jelas. Warna sistem (`systemBlue` dst)
lebih luas (butuh audit tiap pemakaian warna lintas app dulu) -- tetap pending.

`CupertinoTypography` (BARU, `Type.kt`) memetakan 15 role M3 ke skala HIG
Apple (Large Title 34sp Bold .. Caption 2 11sp) -- tracking POSITIF tipis
di size besar (20-34sp), NEGATIF di size "workhorse" 15-17sp (ciri rapat
khas SF Pro), balik ke ~0/positif di size kecil (13sp ke bawah). `Theme.kt`:
`typography = if (CUPERTINO) CupertinoTypography else PromptVaultTypography`
(baris baru, persis pola `shapes` di sebelahnya). `PromptVaultTypography`
& `CupertinoShapes`/`PromptVaultShapes` 0 disentuh -- 3 gaya lain (Glass/
Neu/M3) render identik seperti sebelumnya.

File diubah (3): `ui/theme/Type.kt` (parsial, tambah `CupertinoTypography`),
`ui/theme/Theme.kt` (parsial, 1 baris cabang), `ui/theme/CupertinoTokens.kt`
(parsial, update daftar javadoc "belum dikerjakan").

## [CUPERTINO] Dialog crash log ikut sistem tema -- ganti `AlertDialog` M3 mentah di `DiagnosticsScreen` (2026-08-27)

Instruksi user: "lanjut sempurnakan theme Cupertino style murni!!". Audit
`CupertinoTokens.kt` menemukan 1 titik yang masih bypass total sistem tema:
dialog isi crash log di `DiagnosticsScreen.kt`, pakai `AlertDialog` M3 mentah
(0 treatment Glass/Neumorphism/Cupertino) -- kelas bug sama persis dgn
`WarningBanner` sebelum v8.29.0.

Fix: komponen baru `VaultAlertDialog` -- wadah `TactileSurface` (bukan
implementasi baru dari nol), shape `MaterialTheme.shapes.extraLarge`
(identik radius default M3 lama, 0 perubahan visual di 3 gaya non-Cupertino).
Cupertino dapat `HorizontalDivider` hairline sebelum tombol, pola sama
`VaultActionSheet`. `DiagnosticsScreen.kt` diganti pakai komponen ini, isi
(log scrollable) dipindah apa adanya ke slot `content`.

File diubah (3): BARU `ui/components/VaultAlertDialog.kt`, `ui/screens/
DiagnosticsScreen.kt` (parsial), `FILE_MANIFEST.txt` (1 baris baru).

## [FITUR] Aksi ke-3 "Simpan Perubahan" di sheet "Buang Perubahan?", gaya iOS (2026-08-27)

Instruksi user (dgn screenshot): tambah aksi ke-3 "Simpan Perubahan" di sheet
konfirmasi keluar tanpa simpan, gaya iOS.

`VaultActionSheet` (komponen bersama, 6 pemanggil) dapat 2 param opsional
baru (`neutralLabel`/`onNeutral`, default `null`) -- 5 pemanggil lain 100%
tidak berubah. Urutan 3 aksi ikut konvensi Apple: destructive ("Buang") ->
netral ("Simpan Perubahan", BARU) -> cancel ("Batal"). Logic simpan
diekstrak dari tombol "Simpan" utama (`performSave`, 0 logic diubah) supaya
dipakai ulang di aksi baru ini -- disembunyikan otomatis kalau form sedang
tidak valid utk disimpan (sama persis kondisi tombol Simpan utama).

File diubah (3): `ui/components/VaultActionSheet.kt` (parsial), `ui/screens/
AddEditRuleScreen.kt` (parsial), `res/values/strings.xml` (1 string baru).

## [REFACTOR] Ekstrak `SectionHeader` -- konsolidasi 8 pasangan Text title+desc duplikat, tanpa ubah behavior (2026-08-27)

Instruksi user: "lanjutkan progress refactor, kosmetik only" -- lanjutan
batch `ToggleRow` di bawah, scope dipersempit ke kosmetik murni (jadi
`FileSorter.kt` di Pending Queue TETAP tidak disentuh, itu bukan kosmetik).

Target: pola `Text(title, titleMedium)` + `Text(desc, bodySmall)` yang
diketik ulang identik di 8 tempat (`SettingsScreen.kt` x6, `DiagnosticsScreen.kt`
x2). Diekstrak jadi `ui/components/SectionHeader.kt`. Jarak title-desc asli
BEDA-BEDA per pemanggil (16.dp/8.dp/0.dp tergantung `verticalArrangement`
Column pemanggil) -- param `spacing` dipass eksplisit sesuai nilai asli tiap
titik (dicek satu-satu, lihat tabel di PROJECT_STATE.md), bukan diseragamkan,
supaya 0 perubahan visual. Section dgn pola beda (title+`Icon`, title+`ToggleRow`,
title+konten non-desc) SENGAJA tidak disentuh.

File diubah (3): `ui/components/SectionHeader.kt` (baru), `ui/screens/
SettingsScreen.kt` (parsial, 6 lokasi), `ui/screens/DiagnosticsScreen.kt`
(parsial, 2 lokasi). `FILE_MANIFEST.txt` diperbarui (1 file baru).

## [REFACTOR] Ekstrak `ToggleRow` -- konsolidasi 3 Row switch duplikat, tanpa ubah behavior (2026-08-27)

Instruksi user: "refactor rapi-rapi tanpa mengubah behavior". Target dipilih
dari yang paling rendah risiko & paling nyata duplikatnya: pola
`Row(SpaceBetween) { Text(weight=1f) ; TactileSwitch }` yang sebelumnya
diketik ulang identik di 3 tempat (`AddEditRuleScreen.kt` toggle hold-back-zip,
`SettingsScreen.kt` toggle Auto-Sort & Mode Shizuku -- ke-3nya ditambal
satu-satu di fix row-overlap v8.35.1).

Diekstrak jadi 1 composable baru `ui/components/ToggleRow.kt`. Parameter
default (`style`, `accentColor`) disamakan persis dengan nilai asli tiap
pemanggil (dicek satu-satu, bukan diseragamkan) -- 0 perubahan visual/
perilaku. `TactileSwitch` yang jadi tidak terpakai lagi di 2 file pemanggil
juga dibersihkan importnya. `ThemeStyleSwitchRow` (`ThemeStyleToggle.kt`)
SENGAJA tidak disentuh -- pola visualnya beda (kartu berwarna/elevasi).

File diubah (3): `ui/components/ToggleRow.kt` (baru), `ui/screens/
AddEditRuleScreen.kt` (parsial), `ui/screens/SettingsScreen.kt` (parsial, 2
lokasi). `FILE_MANIFEST.txt` diperbarui (1 file baru).

## v8.35.1 (2026-08-27) — FIX: in-app updater kira app usang = sudah versi terbaru

Root cause: efek samping governance versioning otomatis (versionName reset
dari skema semantic lama `8.x.y` ke `1.0.<run_number>`). `isNewerVersion()`
bandingin versi via tuple posisional (major dulu) — app lama yg masih
pegang versionName `8.x.y` kalah bandingin di posisi pertama (`1 < 8`)
lawan rilis baru `1.0.209`, jadi dianggap "sudah terbaru" SELAMANYA padahal
paling usang.

Fix: bandingkan segmen TERAKHIR version string saja (run number, satu-
satunya angka yg pernah berubah di skema baru), bukan tuple posisional
penuh. Kebal thd app skema lama yg masih beredar & thd perubahan skema
versi apa pun ke depan.

File diubah (1): `UpdateRepository.kt` (parsial, fungsi `isNewerVersion`).

## v8.35.0 (2026-08-27) — FIX: layout/inset keyboard (IME) ketutup di semua tab

Audit menyeluruh `contentWindowInsets` (Scaffold), `VaultTopBar` (status
bar), FAB (`RuleListScreen`) — semua SUDAH benar di 9/9 layar. Gap nyata
satu-satunya: `imePadding()` tidak pernah dipakai di mana pun & `AndroidManifest.xml`
tidak set `windowSoftInputMode` — keyboard menimpa (bukan mendorong) konten,
field input di bagian bawah form (Tambah/Edit Rule, 5 field) jadi tertutup
saat diketik.

Fix di 1 titik fondasi (`NavHost` di `MainActivity.kt`, `Modifier.imePadding()`)
— efek menjalar otomatis ke semua tab, bukan disebar ke 9 file layar.
`AndroidManifest.xml`: `android:windowSoftInputMode="adjustResize"`
dipasangkan (kombinasi resmi Android utk migrasi edge-to-edge).

File diubah (2): `MainActivity.kt` (parsial), `AndroidManifest.xml` (parsial).
Preflight 14/14 PASS. versionCode 190→191, versionName 8.34.1→8.35.0.

## v8.34.1 (2026-08-27) — ROLLBACK: R8 minify+shrinkResources dimatikan lagi

User laporkan regresi besar di APK release setelah v8.34.0 mengaktifkan
`isMinifyEnabled`/`isShrinkResources`. Tanpa crash log/stack trace
terlampir dan tanpa akses `./gradlew`/device asli di sandbox ini, tidak
ada cara aman untuk mendiagnosis area spesifik yang gagal — sesuai
STABILITY WINS, jalan paling terverifikasi adalah kembali ke state
sebelum v8.34.0 (nonaktif permanen, terbukti stabil sepanjang riwayat
project), bukan menambah keep rule tebakan tanpa bukti.

`app/build.gradle.kts` buildType `release`: `isMinifyEnabled`/
`isShrinkResources` true → false. `app/proguard-rules.pro` SENGAJA
tidak disentuh — 3 blok keep rule (kotlinx.serialization/WorkManager/
Shizuku) dari v8.34.0 tetap tersimpan dorman untuk dipakai lagi kalau
fitur ini diaktifkan ulang nanti dengan crash log asli untuk diagnosis
bertarget.

File diubah (1): `app/build.gradle.kts`. versionCode 189→190, versionName
8.34.0→8.34.1.

## v8.34.0 (2026-08-26) — FITUR BARU: R8 minify+shrinkResources aktif

Permintaan eksplisit user: "pangkas ukuran aplikasi sampai menyisakan
logic+struktur yang benar-benar kepakai". Pendekatan: R8 (code shrinker
resmi AGP) + resource shrinker, BUKAN audit manual per-file — memangkas
berdasar analisis reachability statis dari titik masuk nyata, jauh lebih
aman & menyeluruh untuk codebase 100+ file ini.

`app/build.gradle.kts` buildType `release`: `isMinifyEnabled` true,
`isShrinkResources` baru true (`debug` tetap false, sengaja). 3 blok keep
rule wajib ditambahkan ke `proguard-rules.pro` — masing-masing untuk area
yang gagalnya SILENT saat runtime (bukan compile error): kotlinx.serialization
(field JSON by-name), WorkManager (`AutoSortWorker`/`ManualScanWorker`,
diinstansiasi `Class.forName()` by-string), Shizuku (binder ke proses
eksternal).

File diubah (2): `app/build.gradle.kts`, `app/proguard-rules.pro`.
Preflight: 14/14 kategori PASS. **Risiko lebih tinggi dari compile-fix
biasa** — R8 bisa sukses compile tapi APK release rusak di runtime kalau
ada area lain yang terlewat. User wajib verifikasi menyeluruh APK RELEASE
(8 poin checklist di PROJECT_STATE.md v8.34.0), bukan cuma debug build.
versionCode 188→189, versionName 8.33.1→8.34.0.

## v8.33.1 (2026-08-26) — BATCH 2/2: UI toggle "tahan versi .zip terbaru"

Menutup batch 1 (v8.33.0): UI `TactileSwitch` baru di `AddEditRuleScreen.kt`
(pola sama dengan toggle Auto-Sort/Shizuku di `SettingsScreen.kt`), state
`rememberSaveable`, diteruskan ke `Rule(holdBackLatestZip = ...)` saat
simpan. Toggle SELALU tampil (tidak dikondisikan cek pattern ".zip") —
pattern bisa multi-ekstensi CSV, hint text di bawah toggle yang jelaskan
syarat scope aktualnya (.zip + tujuan SAF saja). 2 string baru
`strings.xml` (prefix `rule_edit_hold_back_zip_*`).

Fitur sekarang lengkap end-to-end (model batch 1 + UI batch 2), tidak ada
pending queue tersisa untuk toggle ini — masih menunggu verifikasi CI +
device asli dari user.

File diubah (3): `ui/screens/AddEditRuleScreen.kt`, `res/values/strings.xml`,
`app/build.gradle.kts` (versi). Preflight: 14/14 kategori PASS. versionCode
187→188, versionName 8.33.0→8.33.1.

## v8.33.0 (2026-08-26) — BATCH 1/2: Toggle per rule "tahan versi .zip terbaru"

Permintaan eksplisit user: fitur v8.32.0 sebelumnya otomatis berlaku ke
SEMUA rule yang cocok scope .zip+SAF tanpa kontrol — sekarang butuh opt-in
eksplisit per rule. Batch 1 (model + logika inti): `Rule.holdBackLatestZip:
Boolean = false` (field baru di akhir parameter list, aman untuk semua call
site & decode JSON rule lama), `computeLatestZipHeldBack()` di-gate 1 baris
`if (!topRule.holdBackLatestZip) continue`.

**Sementara sampai batch 2**: belum ada UI untuk menyalakan toggle, jadi
efek praktis batch ini sendirian = fitur "tahan versi terbaru" nonaktif
untuk semua rule (aman, setara perilaku sebelum v8.32.0 — bukan regresi).
Batch 2 (menyusul segera): UI `TactileSwitch` di `AddEditRuleScreen.kt` +
2 string baru `strings.xml`.

File diubah (3): `data/Rule.kt`, `util/FileSorter.kt`, `app/build.gradle.kts`
(versi). Preflight: 14/14 kategori PASS. versionCode 186→187, versionName
8.32.1→8.33.0.

## v8.32.1 (2026-08-26) — COMPILE-FIX: Array<File> vs List<File> di computeLatestZipHeldBack()

`build-failure-log-v8_32_0.zip`: `compileDebugKotlin`/`compileReleaseKotlin`
FAILED — `FileSorter.kt:849: Type mismatch: inferred type is Array<File> but
List<File> was expected`. `computeLatestZipHeldBack()` (v8.32.0) salah
dideklarasikan menerima `List<File>`, padahal `listCandidateFiles()`
mengembalikan `Array<File>` — Kotlin tidak auto-convert antara keduanya di
titik panggil. Fix: ganti tipe parameter ke `Array<File>`, isi fungsi tidak
berubah (for-loop & `maxByOrNull` identik untuk Array maupun List).

Preflight: 14/14 kategori PASS. versionCode 185→186, versionName 8.32.0→8.32.1.

## v8.32.0 (2026-08-26) — FITUR BARU: "Tahan versi terbaru" saat scan (.zip + SAF saja)

Permintaan eksplisit user: saat scan (manual atau auto-sort, sama-sama lewat
`scanAndSort()`), file yang cocok rule dipindah seperti biasa KECUALI 1 file
"versi paling baru" per rule dibiarkan di Downloads. Scope dibatasi eksplisit
ke **.zip + tujuan folder kustom SAF saja** — mode lokal & Shizuku tidak
disentuh, perilaku lama tetap 100% di luar 2 syarat itu.

2 keputusan desain diklarifikasi lewat `ask_user_input_v0` sebelum menulis
kode: "terbaru" = `File.lastModified()` (bukan parsing angka versi nama
file), dan pengelompokan **per rule** (bukan per keluarga nama file). Kalau
1 rule cuma dapat 1 file .zip di satu scan, file itu otomatis "terbaru"
satu-satunya dan tetap ditahan.

**Implementasi** (`FileSorter.kt` saja): fungsi baru `computeLatestZipHeldBack()`
— pure, tanpa I/O SAF — dipanggil sekali serial di `scanAndSortToDestination()`
sebelum fan-out paralel (pola sama dengan `resolveSafRuleDestinations()`,
menghindari race antar-coroutine). Hasilnya diteruskan sebagai parameter
`latestZipHeldBack` ke `processCandidate()`, dicek sebelum stability-check;
file yang ditahan masuk `CandidateOutcome.Skipped` dengan alasan eksplisit,
otomatis tampil di layar "Detail File Dilewati" yang sudah ada — tidak perlu
UI baru.

`scanAndSort()` (titik masuk MainViewModel maupun AutoSortWorker) tidak
berubah signature, jadi otomatis berlaku di kedua mode scan tanpa sentuh
caller manapun.

Preflight: 14/14 kategori PASS. versionCode 184→185, versionName 8.31.4→8.32.0.

## v8.31.4 (2026-08-25) — HOTFIX build gagal + RESTYLING HYBRID -> CUPERTINO

**Root cause build gagal v8.31.3** (dari `build-failure-log-v8_31_3.zip`
yang di-upload user, `:app:compileDebugKotlin FAILED` & `compileReleaseKotlin
FAILED`): `VaultActionSheet.kt` import `androidx.compose.ui.font.FontWeight`
-- package SALAH, yang benar `androidx.compose.ui.text.font.FontWeight`.
`preflight_check.sh` TIDAK bisa menangkap ini krn cuma cek statis
(brace/import-duplikat/dst), BUKAN compiler sungguhan -- keterbatasan yang
sudah dicatat berkali-kali di PROJECT_STATE.md, sekarang benar-benar
kejadian. Fixed: import dibetulkan.

**Restyling** -- keputusan eksplisit user: "mending restyling dari hybrid
-> Cupertino style murni total". `ThemeStyleOption.HYBRID` di-RENAME jadi
`CUPERTINO` (bukan gaya ke-5, tetap gaya ke-4 yang sama) -- arah
pengembangan ke depan sekarang PENUH identitas Cupertino, bukan cuma "M3 +
aksen". `HybridTokens.kt` -> `CupertinoTokens.kt`, `HybridShapes` ->
`CupertinoShapes`, `theme_toggle_hybrid` -> `theme_toggle_cupertino`
(string "Hybrid (Material 3 + Cupertino)" -> "Cupertino").

**Progres tambahan**: elevasi cabang Cupertino di `TactileSurface.kt`
sekarang DIPAKSA 0dp SELALU (sebelumnya `effectiveElevation`, masih kasih
shadow saat `recessed=false`) -- grouped list iOS asli FLAT TOTAL, tidak
pernah shadow, warna latar yang jadi penanda kartu vs background.

**⚠️ CATATAN MIGRASI JUJUR**: `ThemeStyleOption.valueOf()` sudah
`runCatching{}.getOrDefault(DEFAULT_THEME_STYLE)` sejak awal -- siapa pun
yang sempat pilih "Hybrid" sebelum rename ini (TERMASUK user sesi ini
sendiri, baru saja tes gaya itu) akan fallback ke default TANPA crash,
TAPI pilihannya ke-reset diam-diam. **User WAJIB pilih ulang "Cupertino"
manual di Pengaturan -> Tampilan** setelah update ini.

File diubah (8): rename `HybridTokens.kt`->`CupertinoTokens.kt`,
`TactileSurface.kt`, `VaultActionSheet.kt` (fix bug + rename),
`ThemeStyleToggle.kt`, `Shapes.kt`, `Theme.kt`, `SettingsRepository.kt`,
`strings.xml`. Atomic Change (rename enum TIDAK bisa dipecah batch tanpa
compile error di tengah). Verifikasi manual (BUKAN cuma preflight, krn
insiden barusan): grep 0 sisa `HybridTokens`/`HYBRID` aktif di kode (cuma
komentar historis), semua import `CupertinoTokens`/`FontWeight` dicek satu
per satu di titik pakai.

`preflight_check.sh` 14/14 lolos. Confidence Rating: **85%** (bug spesifik
sudah diperbaiki & diverifikasi manual, tapi TETAP belum lewat `./gradlew`
sungguhan -- **WAJIB tunggu CI hijau sebelum lanjut batch berikutnya**,
jangan ulangi insiden yang sama). versionCode 183->184, versionName
8.31.3->8.31.4.

## v8.31.3 (2026-08-25) — Lanjut sempurnakan HYBRID: action sheet gaya Cupertino asli

"masih lanjut" -- perluasan HYBRID berikutnya. `VaultActionSheet.kt`
(bottom sheet konfirmasi hapus/undo dst) sekarang BERCABANG per
`VaultTheme.style`: gaya lain TETAP `Button`+`OutlinedButton` filled (0
berubah). Khusus HYBRID: pola actionsheet Cupertino asli -- `TextButton`
polos TANPA fill solid, dipisah `HorizontalDivider` hairline
(`HybridTokens`), destructive merah, cancel bold di baris bawah. iOS
`UIAlertController(.actionSheet)` historisnya begini -- tombol filled
solid adalah bahasa visual Material, bukan Cupertino.

File diubah (1): `VaultActionSheet.kt`. `preflight_check.sh` 14/14 lolos.
Confidence Rating: **75%** (belum verifikasi device asli, sheet ini
dipakai di beberapa titik konfirmasi -- perlu dicek semua alur hapus/undo
masih berfungsi sama, cuma tampilan tombol yang beda). versionCode
182->183, versionName 8.31.2->8.31.3.

## v8.31.2 (2026-08-25) — Lanjut sempurnakan HYBRID: corner radius lebih besar ala Cupertino

"lanjut sempurnakan" -- perluasan MVP v8.31.1 (yang sengaja dibatasi ke
hairline border saja). Corner radius adalah trait Cupertino paling
signifikan berikutnya yang belum digarap.

**Teknik**: BUKAN override shape per-cabang di `TactileSurface.kt` (akan
perlu diulang di 11 titik `RoundedCornerShape()` literal + berkonflik dgn
default parameter yg sudah ada) -- `PromptVaultTheme` (`Theme.kt`) sekarang
pilih `shapes` KONDISIONAL: HYBRID pakai `HybridShapes` (baru, radius lebih
besar per tingkat: 8/12/18/24/32dp vs `PromptVaultShapes` 4/8/12/16/28dp),
gaya lain TETAP `PromptVaultShapes`. Efek MENJALAR OTOMATIS ke semua caller
`MaterialTheme.shapes.*` -- termasuk default parameter `TactileSurface.shape`
sendiri, jadi mayoritas kartu/kontrol app ikut lebih membulat tanpa 1 pun
file caller lain disentuh.

**Caveat jujur (dicatat, bukan disembunyikan)**: ~11 titik `RoundedCornerShape
(Xdp)` literal (bukan lewat `MaterialTheme.shapes.*`) TIDAK ikut berubah --
di luar cakupan batch ini, follow-up terpisah kalau diminta lanjut lebih
jauh.

File diubah (2): `Shapes.kt` (+`HybridShapes`), `Theme.kt` (shapes
kondisional). `preflight_check.sh` 14/14 lolos. Confidence Rating: **75%**
(perubahan theme-level murni, dampak visual luas tapi belum diverifikasi
device asli). versionCode 181->182, versionName 8.31.1->8.31.2.

## v8.31.1 (2026-08-24) — Gaya ke-4: HYBRID (Material 3 + aksen Cupertino)

Instruksi user: "terapkan hybrid style pada theme material 3" + klarifikasi
"Cupertino style yang mau di hybrid". BUKAN gaya dari nol -- kerangka
warna/tonal/shadow elevation 100% jalur MATERIAL3 flat (cabang identik di
`TactileSurface.kt`), + 1 aksen signature Cupertino: **hairline border
SELALU tampil** (iOS mengandalkan garis tipis pemisah list/card, bukan
shadow tebal), bahkan saat caller tidak kirim `border` eksplisit.

**MVP SENGAJA dibatasi 1 primitif** (`TactileSurface`, dipakai semua
kartu/kontrol) + togglenya -- corner radius lebih besar/"continuous" ala
iOS, cupertino-style bottom sheet/dialog: PERLUASAN terpisah, di luar scope
batch ini.

File diubah (4): `ThemeStyleOption` enum (+`HYBRID`, `SettingsRepository.kt`
-- `valueOf`/`.name` sudah backward-compatible, 0 migrasi perlu), BARU
`HybridTokens.kt`, `TactileSurface.kt` (+cabang HYBRID), `ThemeStyleToggle.kt`
(+baris ke-4), `strings.xml` (+1). Verifikasi: 0 `when`-exhaustive lain atas
`ThemeStyleOption` di codebase (grep, aman dari compile-error enum baru).

**Insiden minor + fix**: 1 iterasi preflight gagal kategori 14 (tag
`[vX.Y.Z]` di block comment KDoc, bug KSP lama v8.23.5) -- javadoc
`HybridTokens.kt` pakai kurung siku, diganti kurung biasa `(v8.31.1)`.
Semua `[vX.Y.Z]` lain yang ditambah batch ini ada di line comment `//`
(aman, di luar cakupan bug).

`preflight_check.sh` 14/14 lolos. Confidence Rating: **75%** (fitur baru,
gaya visual belum diverifikasi device asli -- MVP sengaja kecil,
kemungkinan besar user minta perluasan lanjutan spt corner radius/dialog
Cupertino). versionCode 180->181, versionName 8.30.9->8.31.1.

## v8.30.9 (2026-08-24) — Fix: sliver stacked card dibuat menyatu, bukan kelihatan kartu terpisah

User: "dibuat seakan-akan tersambung, bisa??". Root cause "keliatan
kepisah/mengambang": outline stroke (`StackedOutline`, v8.30.2) membungkus
seluruh sisi lapis-bawah termasuk sisi yang mengintip -- kebaca sbg "tepi
kartu LAIN yang berbatas jelas", kontradiktif dgn "1 lapis nyambung jadi
satu ketebalan" (v8.30.7). Fix: outline stroke dihapus total
(`StackedOutline`/`StackedOutlineWidth` ikut dihapus, sudah 0 pemakaian
lain). Sliver sekarang solid flat tanpa garis pembatas sendiri -- terbaca
sbg ketebalan menyatu, bukan objek terpisah. Fill/offset/warna (v8.30.8,
10dp) TIDAK berubah.

File diubah (1): `NeumorphTokens.kt` (+hapus import `Stroke` yang jadi
unused). `preflight_check.sh` 14/14 lolos. Confidence Rating: **85%**.
versionCode 179->180, versionName 8.30.8->8.30.9.

## v8.30.8 (2026-08-24) — Fix: stacked card offset kebablasan ke kanan+bawah

Laporan user via screenshot device asli: 15dp (v8.30.7) kelewatan, sliver
mengintip terlalu jauh. `StackedCardOffset` diturunkan 15dp -> 10dp -- tetap
lebih "tebal" drpd 9dp lama (yang itu bekas skema 2-lapis), tapi tidak lagi
berlebihan. Arah offset (kanan+bawah, dari `Offset(shift, shift)` positif)
TIDAK berubah -- itu memang arah aslinya sejak fitur dibuat, bukan bug baru.

File diubah (1): `NeumorphTokens.kt`. `preflight_check.sh` 14/14 lolos.
Confidence Rating: **80%** (nilai spesifik 10dp best-guess dari deskripsi
"jangan terlalu over", belum dikonfirmasi user pas di angka ini atau perlu
turun lagi). versionCode 178->179, versionName 8.30.7->8.30.8.

## v8.30.7 (2026-08-24) — Stacked cards: 1 lapis aja, tapi agak tebal

Instruksi langsung user. `StackedCardColors` dipersempit 2 warna -> 1
(`SurfaceContainerHighest` saja, paling kontras dari 2 opsi lama).
`StackedCardOffset` dinaikkan 9dp -> 15dp supaya sliver tunggal yang
mengintip tetap terasa "chunky", bukan makin tipis krn cuma 1 lapis.
`stackedCards()` (fungsi loop) 0 diubah -- sudah generik thd panjang list.

File diubah (1): `ui/theme/NeumorphTokens.kt`. `preflight_check.sh` 14/14
lolos. Confidence Rating: **85%** -- perubahan token murni, belum
verifikasi device asli. versionCode 177->178, versionName 8.30.6->8.30.7.

## v8.30.6 (2026-08-24) — Pending Queue #1: Saklar tenggelam-timbul ikut ON/OFF

Batas 1 task/batch. Track `TactileSwitch.kt` SEBELUMNYA `recessed = true`
PERMANEN (v8.0.0: warna yang sinyal status, bukan kedalaman) -- fix: track
ikut `recessed = !checked`, PERSIS pola yang sudah dipakai thumb sejak awal
(thumb 0 berubah). Hasil: OFF = track+thumb SAMA-SAMA cekung, ON =
track+thumb SAMA-SAMA timbul -- sinyal tactile 2x lebih tegas drpd sebelumnya
(cuma thumb yang berubah kedalaman). Warna track (penanda Accessibility) +
posisi/travel thumb TIDAK disentuh.

File diubah (1): `ui/components/TactileSwitch.kt`. `preflight_check.sh`
14/14 lolos.

**⏳ PENDING QUEUE (3 item tersisa dari 4, urutan bebas)**:
2. Tombol CTA -- efek "ketekan" visual saat ditap.
3. Kotak ikon menu (`GroupedListRow.kt`) -- concave/cekung.
4. Tab Beranda/Tampilan (`SegmentedControl.kt`) -- tab aktif "timbul".

Confidence Rating: **85%** (logic reuse pola yang SUDAH terbukti jalan di
thumb -- risiko utama cuma "kombinasi timbul+timbul kelihatan aneh secara
visual", belum ada verifikasi device asli). versionCode 176->177,
versionName 8.30.5->8.30.6.

## v8.30.5 (2026-08-24) — Revert rotasi kartu tumpuk ke flat + 4 item polish baru di pending queue

User minta revert rotasi ("gak miring lagi") + 4 elemen lain dipoles
(Switch, CTA button, kotak ikon, tab Beranda/Tampilan). Batas 1
task/batch: revert dikerjakan sekarang, `rotate()` dihapus total dari
`stackedCards()`, balik ke offset diagonal murni (v8.30.2). 4 item
polish lain masuk pending queue.

Preflight: 14/14 kategori PASS. versionCode 175→176, versionName
8.30.4→8.30.5.

## v8.30.4 (2026-08-24) — FIX: rotasi kipas "kasar & truncated" di kartu tinggi

Pivot rotasi di pojok (v8.30.3) bikin sapuan sebanding DIAGONAL PENUH
kartu -- kartu tinggi (grouped-list menu) sapuannya jadi ekstrem,
kepotong tepi layar. Fix: pivot pindah ke TENGAH kartu (setengah
diagonal) + sudut diperkecil 3.5°→1.2° -- sapuan max turun drastis,
proporsional di semua ukuran kartu.

Preflight: 14/14 kategori PASS. versionCode 174→175, versionName
8.30.3→8.30.4.

## v8.30.3 (2026-08-24) — Poles Stacked Cards Effect: rotasi kipas + offset diperbesar

Tiap lapis stacked-card sekarang dirotasi (`rotate()` DrawScope, pivot
kiri-atas, geometris murni -- tetap 0 pencahayaan) -- kesan "kartu
terfan/dikocok", bukan cuma geser sejajar. Offset 7dp→9dp.

Preflight: 14/14 kategori PASS. versionCode 173→174, versionName
8.30.2→8.30.3.

## v8.30.2 (2026-08-24) — Poles Stacked Cards Effect: tambah garis tepi per lapis

Tiap lapis stacked-card sekarang dapat `Stroke` outline 1dp (warna
`OutlineVariant`, reuse existing) di atas fill flat-nya -- kebaca sbg
kartu terpisah, bukan blok warna polos. Tetap flat solid, 0
shadow/gradient/alpha ditambahkan.

Preflight: 14/14 kategori PASS. versionCode 172→173, versionName
8.30.1→8.30.2.

## v8.30.1 (2026-08-24) — FIX: Stacked Cards Effect invisible, warna nyaris sama gelap

Bukan bug teknik (drawBehind+chain-order sudah benar) -- murni pilihan
warna. `SurfaceContainerLowest` (0x090A0C) LEBIH GELAP dari
`AppBackground` (0x0D0E12), `SurfaceContainerLow` cuma beda ~4-5
unit/channel -- lapis mengintip tenggelam invisible ke background.

Fix: `StackedCardColors` → `[SurfaceContainerHigh, SurfaceContainerHighest]`
(lebih terang dari warna kartu sendiri, kontras jelas vs background).
Tetap reuse token existing, tetap flat solid.

Preflight: 14/14 kategori PASS. versionCode 171→172, versionName
8.30.0→8.30.1.

## v8.30.0 (2026-08-24) — Stacked Cards Effect di Neumorphism (tanpa utak-atik pencahayaan & icon menu)
`NeumorphTokens.stackedCards()` -- `Modifier.drawBehind{}` ditempel langsung
ke chain `Surface` (bukan `Box` baru, aman dari regresi weight/align
v8.28.0). 2 lapis rounded-rect flat solid mengintip di sudut kanan-bawah
VaultCard. Opt-in param `stackedCards=false` default -- 0 dampak ke icon
menu/switch/dll, pencahayaan existing 0 baris berubah.

## v8.29.0 (2026-08-23) — Sempurnakan UI/UX: WarningBanner ikut tema aktif
`WarningBanner` (SAF custom destination & Mode Shizuku) dulu flat
`Modifier.background()` polos, bypass total sistem tema. Diganti
`TactileSurface(color=errorContainer)` -- sekarang ikut Glass/Neumorphism/
Material3 sesuai tema aktif. Teks tetap `colors.error`, WCAG 4.75:1 AA.

## v8.28.4 (2026-08-23) — Border Neumorphism: Ice Cyan → Platinum (nyaru, bukan aksen)

User minta tone yang "nyaru" (blend), bukan aksen kontras. Ganti
`IceCyan` → `Platinum` (0xFFC8CDD6, netral abu-terang, monokrom).
Gradient diagonal & nama fungsi tidak berubah.

Preflight: 14/14 kategori PASS. versionCode 168→169, versionName
8.28.3→8.28.4.

## v8.28.3 (2026-08-23) — Border Neumorphism: warna emas → Ice Cyan

User pilih "Ice Cyan" (0xFF7DD3E0) dari 5 opsi yang diusulkan Claude,
gradient diagonal (v8.28.2) dipertahankan. `NeumorphTokens.kt`: token
`IceCyan` baru, fungsi/nama di-rename (`goldBorderBrush`→`borderBrush`,
`GoldBorderWidth`→`BorderWidth`) biar tidak menyesatkan.

Preflight: 14/14 kategori PASS. versionCode 167→168, versionName
8.28.2→8.28.3.

## v8.28.2 (2026-08-23) — Border Neumorphism: solid → gradient diagonal fade

User lapor border v8.28.1 solid rata ("neon"), maunya fade kiri-atas ke
kanan-bawah. Fix: `GoldBorderColor` (Color) → `goldBorderBrush()`
(`Brush.linearGradient` default start/end, resolve jadi diagonal
otomatis lintas ukuran). `BorderStroke(width, brush)` di
`TactileSurface.kt`.

Preflight: 14/14 kategori PASS. versionCode 166→167, versionName
8.28.1→8.28.2.

## v8.28.1 (2026-08-23) — Border keemasan Neumorphism dikembalikan

Border sempat hilang tanpa sengaja saat emergency fix v8.28.0 (fokus
buang wrapper Box, tidak sadar `border` juga ikut tidak diteruskan).
Fix: `NeumorphTokens.GoldBorderColor` (pakai `Tertiary`, 0 hue baru) +
`GoldBorderWidth` (1.5dp), diwire ke kedua `Surface()` cabang
Neumorphism di `TactileSurface.kt` (hormati `border` caller eksplisit
kalau ada).

Preflight: 14/14 kategori PASS. versionCode 165→166, versionName
8.28.0→8.28.1.

## v8.28.0 (2026-08-23) — Fix regresi v8.27.0: tab "Tampilan" hilang + kartu blank
Root cause: wrapper `Box` (shadow-caster offset custom v8.27.0) bikin
`modifier` caller (mis. `Modifier.weight(1f)` di `SegmentedControl.kt`)
nempel di cucu Row, bukan anak langsung -- weight diabaikan, layout Row
rusak. Fix: wrapper `Box` + shadow offset custom dihapus total, balik ke
SATU `Surface(shadowElevation=)` polos (pola sama Glass/Material3). Fill
gradient tint (v8.27.0) tidak diubah, tetap sumber utama kesan timbul/cekung.

## v8.27.0 (2026-08-23) — Maksimalkan timbul/cekung Neumorphism (tanpa glow/blooming) + fix tone
Drop-shadow asli 1 sisi (`Surface.shadowElevation` default color, ikut bentuk
kartu) + tint gradient fill (Primary brand, bukan putih polos) -- 0 teknik
baru, 100% reuse primitif yang sudah stabil (shadow default + sheen brush
Glass). Border v8.26.0 dihapus (neumorphism otentik tidak pakai outline).
WCAG worst-case 5.13:1 AA.

## v8.26.0 (2026-08-23) — REVERT DARURAT: teknik shadow Neumorphism bikin seluruh UI washed-out

Laporan user (screenshot 2x + referensi rupa benar): Beranda dan Tampilan
sama-sama pudar total, hampir semua elemen nyaris tak terlihat. Root cause:
teknik "shadow ganda genuine" (v8.25.4, drawBehind+nativeCanvas+
setShadowLayer+gradient brush custom) — percobaan ke-4 efek "timbul"
Neumorphism, kali ini bukan cuma kurang kelihatan tapi merusak kontras di
SELURUH app (VaultTheme.style global → semua TactileSurface kena).

**Fix = revert total**: cabang NEUMORPHISM sekarang `Surface` M3 baku +
`BorderStroke` solid (1.5dp, putih 0.35f) — pola sama yang sudah stabil di
Material3 Murni. `NeumorphTokens.kt` ditulis ulang total, semua fungsi
brush/shadow custom dihapus, tinggal 2 token border.

2 file diubah. Confidence 85% — pakai API paling sederhana & terbukti
stabil, tapi belum bisa dites visual nyata.

**Pelajaran**: 4 percobaan efek timbul custom (v8.23.2→v8.23.6→v8.25.3→
v8.25.4) semua gagal dengan cara berbeda-beda. Kalau dicoba lagi:
verifikasi screenshot tiap iterasi, atau terima border-only sebagai batas
aman permanen.

versionCode 162->163, versionName 8.25.5->8.26.0.

## v8.25.5 (2026-08-23) — Fix compile error: 2 import hilang (ripple, toArgb)

Build failure log v8.25.4: compileDebugKotlin+compileReleaseKotlin FAILED,
6 error unik, semua "Unresolved reference" — real missing-import error,
bukan bug parser seperti batch sebelumnya.

`TactileSurface.kt`: `androidx.compose.material3.ripple.ripple` butuh
Material3 lebih baru dari compose-bom 2024.06.00 — ganti ke
`androidx.compose.material.ripple.rememberRipple()` (API lama, stabil).

`NeumorphTokens.kt`: 4x `.toArgb()` tanpa
`import androidx.compose.ui.graphics.toArgb` — ditambahkan.

2 file diubah. Confidence 90% — fix berdasar pesan compiler asli+presisi.

versionCode 161->162, versionName 8.25.4->8.25.5.

## v8.25.4 (2026-08-22) — GANTI TEKNIK KE-4: border bevel → dual soft-shadow genuine

User kirim palet+spec CSS literal (base #181a20, convex/concave dual
`box-shadow` eksak hex+offset+blur, accent neon 3-stop). Root cause
v8.25.3 (bevel border) masih "belum sempurna": garis tegas beda teknik
dari soft-shadow neumorphism genuine (2 shadow blur yg melebur ke
background, bukan garis presisi).

Fix: `Paint.setShadowLayer` dual-offset dual-warna (native Android,
terjemahan persis CSS box-shadow). `NeumorphTokens.kt` rewrite penuh
ke-4x (token 1:1 dari spec + `convexShadow()`/`concaveShadow()`
extension). `TactileSurface.kt` cabang Neumorphism: `Surface` M3 dilepas
(cuma solid Color) → `Box` + shadow drawBehind (layer bawah) +
clip+background brush (layer atas) + clickable+ripple manual.

Accent neon (pink-oranye-emas) DISEDIAKAN sbg token tapi TIDAK dipasang
ke elemen mana pun — brand accent app ini biru periwinkle konsisten
lintas seluruh app, ganti hue = rebrand global di luar scope. Dial
gauge/bottom-nav di image referensi murni mood-board gaya, bukan
permintaan fitur (app ini file-sorter, tidak relevan).

File diubah (2). Preflight 14/14 PASS langsung. versionCode 160→161,
versionName 8.25.3→8.25.4. **Paling kritis diverifikasi**: API native
`setShadowLayer` via Compose `drawIntoCanvas` belum ada preseden compile
di project ini — cek CI hijau dulu sebelum device test.

## v8.25.3 (2026-08-22) — GANTI TEKNIK: fill tint -> border bevel (Neumorphism)

Root cause final: fill wash (v8.24.0-v8.25.2) PASTI dibatasi alpha
rendah krn menimpa teks (WCAG) -- makanya selalu "flat"/tak kebaca.
Ganti teknik ke garis bingkai (border) 2dp diagonal terang->gelap di
TEPI shape saja -- area itu tidak pernah ditempati teks, jadi alpha bisa
0.65 (0 batas WCAG) & hasilnya jauh lebih terlihat sbg cekung/timbul.

## v8.25.2 (2026-08-22) — REVERT: glow-blob Neumorphism dihapus, fokus cekung+timbul

Teknik "glow blob luar kartu" (v8.25.0) bikin app "uncanny" (halo blur
acak vs referensi soft-UI genuine). Dihapus total -- kedalaman sekarang
murni dari tint gradient DI DALAM fill (highlight 0.16 = batas WCAG AA
presisi, shade 0.42, area gradient dilebarkan). Struktur `TactileSurface`
disederhanakan, konsisten dgn branch Glass/Material3.

## v8.25.1 (2026-08-22) — FIX build failure: regresi bug KDoc `[vX.Y.Z]`

Rewrite total `NeumorphTokens.kt` di v8.25.0 reintroduce bug KSP lama
(v8.23.5): tag `[v8.25.0]` di block comment tersandung parser referensi
KDoc. Fix: `(v8.25.0)`. + guard permanen baru di `preflight_check.sh`
(check #14) supaya kelas bug ini ketangkep otomatis ke depan.

## v8.25.0 (2026-08-23) — Root cause fix: shadow Neumorphism diganti total (Modifier.shadow -> Brush.radialGradient)
User bandingkan langsung dgn referensi desain asli -- kartu masih terlihat
flat walau v8.23.6 (naikkan alpha) + v8.24.0 (fill 3-lapis). Root cause:
`Modifier.shadow` (renderer Android View bawaan) tidak reliable render glow
warna terang di device fisik. Diganti `Brush.radialGradient` murni Compose
(3-stop falloff) + blob discale 1.7x & offset 16dp (naik dari 7dp) supaya
"meleber" jauh lebih luas & jelas kebaca. Fill 3-lapis v8.24.0 tidak disentuh.

## v8.24.0 (2026-08-23) — Neumorphism: fill "puffy" 3-lapis, shadow tidak disentuh
Fill Surface Neumorphism dulu 1 lapis flat polos -- ditambah 2 brush gradient
dekoratif (terang kiri-atas, gelap kanan-bawah) DI ATAS fill dasar, DI
BELAKANG content(), total 3 lapis per kartu -- kesan cembung/3D otentik ala
Neumorphism, bukan cuma shadow di tepi. Shadow ganda existing (v8.23.2/
v8.23.6) 0 baris diubah sesuai permintaan eksplisit. Alpha (0.14 terang/0.22
gelap) diverifikasi WCAG worst-case AA (4.84:1), margin sengaja disisakan.

## v8.23.6 (2026-08-23) — Fix: Neumorphism sama Material3 gak kelihatan beda

Laporan user (screenshot): toggle Neumorphism vs Material 3 Murni terlihat
identik. Root cause: kode branch sudah benar, tapi alpha shadow
`NeumorphTokens` (putih 0.06f/hitam 0.45f) jauh terlalu tipis — shadow cuma
kelihatan sebagai bleed tipis di luar konten, nyaris 0% kebaca di layar
nyata.

Fix: alpha putih 0.06f→0.35f, hitam 0.45f→0.70f, blur 12dp→18dp, offset
6dp→7dp. Teknik (offset Box + Modifier.shadow) tidak diubah, cuma kontras
dinaikkan.

1 file diubah: `ui/theme/NeumorphTokens.kt`. Confidence 70% — belum bisa
dites visual nyata di sesi ini.

versionCode 154->155, versionName 8.23.5->8.23.6.

## v8.23.5 (2026-08-23) — Fix root cause: bug parser KDoc KSP di tag [vX.Y.Z]

Build failure log v8.23.4: 6x "Closing bracket expected" di 4 file, semua
di baris komentar. Cek manual bracket per file — semua seimbang. Root cause
asli: KSP mem-parse `[...]` di KDoc sebagai referensi bernama, tersandung di
"." dalam tag `[v8.23.2]` (digit tidak valid sebagai lanjutan identifier
setelah titik). Tag `//` dengan pola sama di file lain tidak kena — KDoc
reference-parsing cuma aktif di `/** */`.

Fix: 6 tag `[v8.23.2]`/`[v8.23.4]` diganti `(v8.23.2)`/`(v8.23.4)` (kurung
biasa, bukan siku). 4 file diubah: SettingsRepository.kt, MainViewModel.kt,
ThemeStyleToggle.kt, Theme.kt.

Confidence 90% — pertama kali fix berdasar pesan compiler asli+posisi kolom
presisi, bukan tebakan.

versionCode 153->154, versionName 8.23.4->8.23.5.

## v8.23.4 (2026-08-23) — Saklar ON/OFF (bukan radio) + tema ke-3 (Material 3 Murni)

`ThemeStyleOption` tambah `MATERIAL3` (flat/opaque, restorasi perilaku
`TactileSurface` v8.0.0 pre-Glassmorphism). `ThemeStyleToggle.kt` ganti
UI dari radio-row jadi `TactileSwitch` per baris -- tetap mutually
exclusive (state tunggal dari DataStore), menyalakan 1 otomatis matikan
lainnya, menekan yang sedang ON di-ignore (cegah 0 gaya aktif).

Default tetap GLASSMORPHISM, 0 perubahan token warna/WCAG di batch ini.

Preflight: 13/13 kategori PASS. versionCode 152→153, versionName
8.23.3→8.23.4.

## v8.23.3 (2026-08-23) — FIX REGRESI: centering rusak akibat Glassmorphism

`Box` pembungkus sheen highlight (v8.23.1) tidak diberi
`propagateMinConstraints = true` -- memutus tight-constraint
(fillMaxWidth dll) yang tadinya mengalir otomatis lewat M3 `Surface`.
Efek: "Scan Sekarang" & ikon menu balik ke wrap-content, terlihat
nempel kiri-atas (bukan bug `contentAlignment`, tapi Box-nya sendiri
jadi sekecil kontennya).

Bug KEDUA ditemukan saat audit (belum sempat dilaporkan): cabang
Neumorphism (v8.23.2) 0 child anchor untuk ukuran Box (semua
`matchParentSize`), resiko collapse tinggi 0. Keduanya diperbaiki di
`TactileSurface.kt` -- 0 file caller disentuh.

Preflight: 13/13 kategori PASS. versionCode 151→152, versionName
8.23.2→8.23.3.

## v8.23.2 (2026-08-22) — Glassmorphism batch 2/N: toggle "Tampilan" LIVE + Neumorphism diimplementasikan penuh

`ThemeStyleOption` dipindah ke `SettingsRepository` (persisten DataStore,
default GLASSMORPHISM). `LocalThemeStyle` CompositionLocal baru di
`Theme.kt`, dikoleksi di `MainActivity.kt` & diteruskan ke seluruh app.

Neumorphism BARU diimplementasikan penuh (bukan placeholder):
`NeumorphTokens.kt` baru + `TactileSurface.kt` cabang total -- fill
opaque, sepasang shadow terarah (terang kiri-atas/gelap kanan-bawah),
0 border/sheen (beda total dari Glass, bukan varian dari itu).

Kedua gaya diaudit ulang 3 syarat user: murni (0 campur token), calm
(shadow netral, hue dasar tidak disentuh), WCAG (Neumorphism opaque =
kontras persis angka yang sudah diverifikasi).

Badge "Segera hadir" dihapus (sudah tidak akurat). `HomeScreen`/
`MainViewModel`/`MainActivity` diwire penuh (bukan lagi `remember` lokal).

Preflight: 13/13 kategori PASS. versionCode 150→151, versionName
8.23.1→8.23.2.

## v8.23.1 (2026-08-22) — Glassmorphism batch 1/N: engine visual di TactileSurface

File baru `GlassTokens.kt` (fill translucent alpha, border glass-edge,
sheen gradient). `TactileSurface.kt` diubah -- signature publik 0
berubah, semua call site otomatis dapat wajah glass. Hue/base color
TIDAK disentuh (tetap H222 calm, Color.kt v8.0.0 utuh).

Audit WCAG: backdrop app selalu sama-gelap-atau-lebih-gelap dari
surface manapun → translucency cuma bisa geser LEBIH gelap, kontras
teks selalu >= worst-case opaque yang sudah diverifikasi (termasuk
kasus terketat: label `SegmentedControl` di atas fill recessed).

⚠️ Glass berlaku global, BELUM diwire ke toggle `ThemeStyleToggle`
(scaffold v8.23.0, masih "Segera hadir" & 0 efek) -- butuh keputusan
user menyusul. Robolectric/test infra tetap dihapus permanen (v8.22.21).

Preflight: 13/13 kategori PASS. versionCode 149→150, versionName
8.23.0→8.23.1.

## v8.23.0 (2026-08-22) — Fitur baru (kerangka): tab "Tampilan" di Beranda, picker Glassmorphism/Neumorphism
Tab kedua di Beranda (`SegmentedControl` existing) berisi `ThemeStyleToggle`
baru -- 2 opsi selectable, badge "Segera hadir". KERANGKA MURNI sesuai
instruksi eksplisit: state cuma `remember` lokal, 0 wiring ke Theme.kt/
engine render, menekan opsi tidak mengubah tampilan app. Bug `--` di
komentar XML (kelas berulang ke-5) ketangkap preflight sebelum packaging.

## v8.22.21 (2026-08-22) — Rollback: Robolectric OOM terulang, sudah 2x mitigasi gagal
`testDebugUnitTest` exit 10 (OOM silent) identik v8.22.14 walau maxParallelForks=1
+ maxHeapSize=2048m sudah aktif jalan (baru bisa dites nyata sekarang). Sesuai
kontingensi tertulis v8.22.16: Robolectric + dependency terkait dihapus lagi,
`BootSurvivalWorkManagerTest.kt` dihapus (100% unreferenced). Reboot-survival
end-to-end jadi gap test terdokumentasi, bukan dites.

## v8.22.20 (2026-08-22) — Compile-fix: `unitTests.all{}` implicit receiver Kotlin DSL
`maxParallelForks`/`maxHeapSize` di `app/build.gradle.kts` diakses tanpa `it.`
prefix di dalam `all(Action<Test>)` -- Kotlin DSL tidak treat itu sbg implicit
receiver. Fix: `it.maxParallelForks` / `it.maxHeapSize`. 2 baris.

## v8.22.19 (2026-08-22) — Fix race condition di logging v8.22.18 sendiri

Log gagal v8.22.18 masih tanpa `decode-keystore.log`, padahal itu tepat
yang perlu dilihat. Root cause: `exec > >(tee file) 2>&1` (ditambahkan
v8.22.18) menjalankan tee di subshell background — kalau step exit cepat
(`exit 1` segera setelah baris exec), shell utama bisa selesai sebelum tee
sempat menulis apa pun ke disk. Race condition di fix sendiri, bukan bug
keystore.

**Fix**: ganti ke `{ block; } 2>&1 | tee file` (tee foreground, pipeline
biasa) di 4 step terkait — pola yang sudah terbukti reliable di "Compile,
test, build" sejak awal.

1 file diubah: `.github/workflows/build.yml`. Isi step-step itu sendiri
tidak diubah — belum ada bukti nyata sumber masalah aslinya.

versionCode 145->146, versionName 8.22.18->8.22.19.

## v8.22.18 (2026-08-22) — CI merah lagi, tapi fix v8.22.17 terbukti jalan (gap diagnostik, bukan bug baru)

Log gagal v8.22.17 masih tanpa `build-all.log` — tapi bukti kali ini beda:
`documentationLink` sekarang `docs.gradle.org/8.9/...` (bukan 9.7.0 lagi),
`totalProblemCount: 0`. **Fix v8.22.17 sukses** — step wrapper generation
jalan bersih pakai Gradle 8.9 yang benar.

Kegagalan sesungguhnya ada di step SETELAH itu (kemungkinan besar "Decode
keystore") — tapi tidak ada cara melihat errornya karena cuma step
"Compile, test, build" yang merekam output ke file sebelum ini.

**Fix batch ini**: semua step sekarang rekam stdout+stderr sendiri via
`exec > >(tee <nama>.log) 2>&1`, upload-on-failure ambil `*.log` (glob).
Logic step-step itu sendiri TIDAK diubah — belum ada bukti itu sumber
masalahnya.

1 file diubah: `.github/workflows/build.yml`. Kalau masih merah, log yang
di-upload sekarang akan berisi pesan error ASLI, bukan tebakan.

versionCode 144->145, versionName 8.22.17->8.22.18.

## v8.22.17 (2026-08-22) — Fix root cause CI: pin gradle-version (bukan bug Robolectric)

Build failure log v8.22.16 TIDAK punya `build-all.log` sama sekali — gagal
sebelum step compile/test/build sempat jalan. Fix Robolectric v8.22.16 belum
sempat diuji sama sekali.

**Root cause**: `configuration-cache-report.html` sisa di artifact menunjuk
ke docs Gradle 9.7.0 — runner image sudah bergeser ke Gradle ambien 9.7.0,
tidak kompatibel dengan AGP 8.5.2. Step "Setup Gradle" sebelumnya tanpa
`gradle-version:`, jadi step "Generate pinned Gradle Wrapper (8.9)" terpaksa
pakai Gradle ambien 9.7.0 untuk configure project dulu — crash sebelum
sempat generate wrapper 8.9.

**Fix**: `gradle-version: '8.9'` eksplisit di `setup-gradle@v3` — action
provision sendiri binary 8.9, tidak bergantung image runner. Permanen, bukan
tambal sekali kejadian.

1 file diubah: `.github/workflows/build.yml`. Confidence 70% — kalau lolos,
Robolectric v8.22.16 baru akan teruji pertama kali.

versionCode 143->144, versionName 8.22.16->8.22.17.

## v8.22.16 (2026-08-22) — Re-add Robolectric dengan fix OOM eksplisit

Lanjutan v8.22.15: reboot-survival test ditambah lagi, kali ini dengan 2
lapis mitigasi OOM (bukan cuma revert):

1. `testOptions.unitTests.all { maxParallelForks = 1; maxHeapSize = "2048m" }`
   di `app/build.gradle.kts` — eksplisit, bukan default Gradle.
2. CI (`build.yml`) sekarang cuma jalankan `testDebugUnitTest`, drop
   `testReleaseUnitTest` — project tidak punya test source set per-buildType,
   0 coverage hilang, cuma hilangkan 2 JVM Robolectric paralel.

Dependency sama persis dengan v8.22.14 (versi bukan penyebab OOM).
`worker/BootSurvivalWorkManagerTest.kt` ditulis ulang dari spesifikasi 4
skenario di log v8.22.14 (file lama sudah dihapus di rollback, tidak sempat
dibaca isinya) — reboot ON→ENQUEUED, reboot OFF→tidak ada worker aktif,
reboot ON→OFF→ON→konsisten, `AutoSortWorker.doWork()` nyata dieksekusi saat
OFF.

**Belum bisa diverifikasi compile/run nyata di sesi ini.** Confidence 75%.
**Pantau CI ekstra ketat** — kalau masih merah, opsi berikut: matikan
`org.gradle.parallel` global, atau terima reboot-survival end-to-end sebagai
gap test yang didokumentasikan.

versionCode 142->143, versionName 8.22.15->8.22.16.

## v8.22.15 (2026-08-22) — ROLLBACK: CI merah, Robolectric crash

CI benar-benar merah persis seperti diperingatkan di v8.22.14: `testReleaseUnitTest`
+ `testDebugUnitTest` gagal identik, "Gradle Test Executor... exit value 10",
0 assertion/stack trace — sinyal klasik Robolectric OOM (2 varian jalan
paralel via `org.gradle.parallel=true`, masing2 spawn JVM Robolectric berat
di atas runner CI terbatas).

**Rollback persis sesuai kontingensi yang sudah ditulis di v8.22.14**: hapus
4 dependency `testImplementation` Robolectric/androidx.test/work-testing +
block `testOptions.unitTests.isIncludeAndroidResources` di
`app/build.gradle.kts`, hapus `worker/BootSurvivalWorkManagerTest.kt`.
Kembali ke behavior v8.22.13. Tidak ada fitur lain yang kena — scope batch
v8.22.14 murni test infra.

Pending: kalau reboot-survival test diinginkan lagi, perlu `maxParallelForks`/heap
eksplisit di `testOptions.unitTests.all{}`, atau CI cuma jalankan 1 varian.

versionCode 141->142, versionName 8.22.14->8.22.15.

## v8.22.14 (2026-08-22) — Pending queue P2 #5-lanjutan: setup Robolectric + reboot survival test ⚠️

**RISIKO**: mengubah `app/build.gradle.kts` (dependency test baru) TANPA
verifikasi gradle/network di sesi ini. CI menjalankan test SEBELUM build
release DALAM SATU perintah — test gagal = release APK ikut gagal.
Confidence 80%. **Pantau run CI pertama ekstra ketat.**

Dependency baru (`testImplementation` saja, 0 pengaruh APK rilis):
`org.robolectric:robolectric:4.13`, `androidx.test:core:1.6.1`,
`androidx.test.ext:junit:1.2.1`, `androidx.work:work-testing:2.9.1`
(sinkron versi dgn `work-runtime-ktx`). + `testOptions.unitTests.isIncludeAndroidResources = true`.

Test baru `BootSurvivalWorkManagerTest.kt` (4 test, WorkManager ASLI via
Robolectric): reboot ON→ENQUEUED, reboot OFF→tidak ada worker aktif,
reboot berulang→state akhir konsisten, `AutoSortWorker.doWork()`
benar2 dieksekusi (bukan pure-logic gate) saat OFF→`Result.success()`.

Reboot disimulasikan panggil `WorkScheduler.rescheduleFromSavedSettings()`
langsung (badan kerja `BootCompletedReceiver`), bukan lewat
`onReceive()`/`goAsync()` (proteksi lifecycle proses OS, bukan logic
yang perlu diuji).

Preflight: 13/13 (cek statis, bukan `./gradlew test` beneran).
versionCode 140→141, versionName 8.22.13→8.22.14.

**Pending queue: KOSONG** — semua item audit 2026-08-22 tuntas.

## v8.22.13 (2026-08-22) — Pending queue P3 #6: Diagnostics bedakan toggle/WorkManager/next-run

`readWorkStatus()` (`DiagnosticsScreen.kt`) sekarang tampilkan 3 baris
terpisah: toggle Auto-Sort dari `SettingsRepository` (sumber kebenaran
Pengaturan, dibaca langsung), state WorkManager apa adanya, dan
`nextScheduleTimeMillis` (androidx.work 2.9.1) diformat jadi tanggal
atau "tidak diketahui". Fungsi jadi `suspend fun` (baca DataStore).

6 string baru, 1 string lama dihapus (`diag_status_fmt`, 100%
unreferenced setelah restrukturisasi). Scan logic/scheduling/worker
lain tidak disentuh.

Preflight: 13/13 kategori PASS. versionCode 139→140, versionName
8.22.12→8.22.13.

**Sisa pending**: P2 #5-lanjutan (setup Robolectric, reboot survival test).

## v8.22.12 (2026-08-22) — Pending queue P2 #5 (partial): pure-logic test lifecycle Auto-Sort

File baru `worker/AutoSortLifecycleLogic.kt` (5 fungsi pure) + rewire
`AutoSortWorker`/`WorkScheduler`/`AutoSortNotification` -- 0 perubahan
perilaku. Test baru `AutoSortLifecycleLogicTest.kt` (9 test JVM murni,
0 Robolectric): gate ON/OFF periodik, manual selalu jalan, scheduler
schedule/cancel, judul notif ongoing+hasil x manual/periodik.

Reboot survival end-to-end & eksekusi `doWork()` nyata TIDAK tercakup
(butuh Robolectric/work-testing, infra belum ada) -- diturunkan jadi
item pending baru yang lebih sempit. Diagnostics (P3 #6) tetap pending.

Preflight: 13/13 kategori PASS. versionCode 138→139, versionName
8.22.11→8.22.12.

## v8.22.11 (2026-08-22) — FIX: wording notifikasi Manual Scan (audit P2 #4)

`runScanAndReport` sekarang bawa parameter `isManual` -- notifikasi
widget/manual scan pakai title generik "Scan berjalan"/"Scan selesai",
auto-scan periodik tetap "Auto-sort berjalan"/"Auto-sort selesai". 2
item audit lain (test lifecycle, Diagnostics) masuk pending queue.

## v8.22.10 (2026-08-22) — FIX: validasi invariant Import Rule (audit P2 #3)

`RuleRepository.importFromJson` dulu percaya begitu saja isi JSON --
sekarang tiap rule difilter lewat `isValidImportedRule` (pakai
`validateRuleFolderName` yang sama dgn jalur manual) sebelum di-persist.
Rule invalid (folder traversal, pattern kosong, min>max) di-skip diam2.
+9 unit test baru. 3 item audit lain masuk pending queue.

## v8.22.9 (2026-08-22) — FIX: rename extensionless trailing dot (audit P1 #2)

`nextAvailableFileName` sekarang skip titik saat ekstensi kosong --
`README` (conflict) -> `README_1`, bukan `README_1.`. Test lama yang
mengunci bug ini diganti mengunci perilaku benar. 4 item audit lain
masuk pending queue.

## v8.22.8 (2026-08-22) — FIX: race condition scheduler ON/OFF (audit P1 #1)

`WorkScheduler` diserialkan pakai `Mutex` + baca DataStore FRESH di
dalam critical section (`syncFromSavedSettings`) -- toggle OFF user
tidak lagi bisa tertimpa coroutine startup/reboot yang telat jalan.
5 item audit lain (rename, validasi import rule, wording notif manual
scan, test lifecycle, diagnostics) masuk pending queue.

## v8.22.7 (2026-08-22) — Governance: proyek DISCONTINUED sampai bug baru

0 perubahan kode. Status proyek dibekukan atas permintaan user; lihat
`PROJECT_STATE.md` (section pinned teratas) untuk detail.

## v8.22.6 (2026-08-22) — FIX: dialog update gak informatif (cuma link)

Root cause: `generate_release_notes: true` di CI kosong isi krn repo push
langsung ke `main` (bukan alur PR). Fix: body Release sekarang diambil
dari section teratas `CHANGELOG.md` via `awk`, bukan auto-generate lagi.

## v8.22.5 (2026-08-22) — Tutup pending queue #2: chip preset stringResource

`RulePreset.label: String` (6 literal Kotlin) → `labelRes: @StringRes Int`
+ 6 string resource baru di `strings.xml`. Standar 100% stringResource
Fase 1.3 kembali penuh. Pending queue v8.15.0/v8.22.1: 0 item tersisa.

## v8.22.4 (2026-08-22) — FIX: sudut widget mismatch/ganggu vs system clip

Laporan user: sudut widget "ganggu banget" setelah fix resize v8.22.3.
Root cause: shape kita gambar radius+stroke sendiri (20dp + border warna
keras) DI DALAM area yang di Android 12+ sudah di-clip sistem dgn radius
berbeda — 2 rounding tidak match, dipertegas stroke solid.

Fix: stroke dihapus total, radius fallback API 26-30 turun ke 16dp. Baru
`drawable-v31/widget_scan_background.xml` — radius PERSIS ikut
`@android:dimen/system_app_widget_background_radius` (resmi API 31+),
0 mismatch krn sumber angka sama dgn launcher. 2 file terpisah krn dimen
sistem itu tidak exist di API<31 (qualifier `-v31/` cara resmi Android).

File diubah (1) + 1 baru. Preflight 13/13 PASS (1 iterasi fix `--` di
komentar, kelas bug berulang sama v8.5.0b/v8.6.0/v8.22.3). versionCode
130→131, versionName 8.22.3→8.22.4.

## v8.22.3 (2026-08-22) — FIX: widget di-resize jadi kotak kosong raksasa

Laporan user (screenshot): widget yang di-resize besar jadi kotak hitam
raksasa, icon+teks numpuk kiri-atas, sisa ruang kosong total. Fungsional
v8.22.2 (dynamic summary) sudah benar — ini murni cacat visual.

Root cause: `resizeMode` tanpa batas atas + konten RemoteViews fixed-size
tidak bisa scale. Fix: `maxResizeWidth="250dp"`/`maxResizeHeight="110dp"`
(API 31+, aman diabaikan di bawahnya) mengunci widget selalu ukuran
kartu shortcut ringkas — tidak bisa lagi dibesarkan jadi kotak kosong.
`gravity="center"` (2 sumbu) di layout sbg pelengkap utk device API<31.

File diubah (2): `widget_scan_info.xml`, `widget_scan.xml`. Preflight
13/13 PASS (1 iterasi fix `--` di komentar baru, kelas bug berulang sama
persis v8.5.0b/v8.6.0). versionCode 129→130, versionName 8.22.2→8.22.3.

## v8.22.2 (2026-08-22) — Tutup Pending Queue #1: widget dynamic scan summary

Widget dulu 100% stateless (teks aksi tidak pernah berubah walau scan
selesai). Sekarang `runScanAndReport` push ringkasan "N file • HH:mm" ke
`SettingsRepository` (key baru, pola persis `autoSortEnabledFlow`) +
langsung ke RemoteViews semua widget terpasang via `ScanWidgetProvider.
notifyScanCompleted` (no-op kalau tidak ada widget). `onUpdate` baca ulang
dari persistensi (`runBlocking`, DataStore lokal) supaya ringkasan
bertahan lintas resize/reboot. Builder RemoteViews di-refactor jadi 1
fungsi `buildWidgetViews` dipakai ulang kedua jalur update — wiring klik
tidak pernah beda.

File diubah (3) + 1 string baru: `data/SettingsRepository.kt`,
`worker/ScanExecution.kt`, `widget/ScanWidgetProvider.kt`, `strings.xml`.
Tidak disentuh: FileSorter, notifikasi sistem, `widget_scan.xml` layout.

Preflight 13/13 PASS. versionCode 128→129, versionName 8.22.1→8.22.2.
Pending Queue #2 (chip preset literal vs stringResource) tetap tertunda.

## v8.22.1 (2026-08-21) — Audit Polish: fix widget resize/distorsi (temuan lama belum tertutup)

"Audit polished 100%" — sweep menyeluruh (FILE_MANIFEST.txt vs disk 100%
akurat ✅, 0 hardcode Text() tersisa di screens ✅, 0 TODO aktif selain
catatan Fase 0 permanen ✅). 1 temuan konkret ditutup batch ini (sisanya
di-log sbg Pending Queue, lihat PROJECT_STATE.md — batas 1 task/batch):

**Widget resize/distorsi** (laporan user lama, screenshot resize — SEMPAT
disangka tertutup oleh fix "beta testing" v8.21.2, TERNYATA TIDAK): 2
TextView di `widget_scan.xml` masih `wrap_content` tanpa `maxLines`/
`ellipsize` sama sekali, dan layout horizontal v8.21.2 (icon+teks) malah
MENGURANGI ruang teks yang tersisa. Fix: `maxLines="1"`+`ellipsize="end"`
di KEDUA TextView, padding root 14dp->10dp. 1 file (`widget_scan.xml`).
`ScanWidgetProvider.kt` tidak disentuh (murni layout).

**Pending Queue (BELUM dikerjakan, ditunda batch berikutnya)**:
1. Widget masih 100% stateless — teks TIDAK PERNAH berubah walau scan
   selesai (laporan user lama, poin ke-3, juga belum tertutup).
2. Chip preset di `AddEditRuleScreen.kt` (v8.22.0) pakai label hardcoded
   Kotlin (`RulePreset("Gambar", ...)`), BUKAN `stringResource` — regresi
   kecil dari standar "100% stringResource" (Fase 1.3, SELESAI v8.16.2).

`preflight_check.sh` 13/13 lolos. Confidence Rating: **90%** (fix layout
sempit & mekanis). versionCode 127->128, versionName 8.22.0->8.22.1.

## v8.22.0 (2026-08-21) — Preset Cepat di tab Tambah Rule (edukasi user awam)

Instruksi eksplisit: "tambahkan preset cepat khusus tab tambah rule. biar
user awam ada gambaran gimana mekanisme rule sortir file yang benar".

**Fitur baru**: 6 chip preset (Gambar, PDF, Video, Arsip ZIP/RAR, Dokumen
Office, Screenshot) di atas form — HANYA tampil saat tambah rule baru (gate
`existingRule == null`, tidak muncul saat edit). Tap = isi `folderName`+
`pattern` otomatis, tetap bisa diedit manual, TIDAK menimpa exclude
pattern/filter ukuran yang sudah diisi user.

**Nilai edukasi (tujuan utama)**: pattern preset pakai CSV multi-ekstensi
(mis. `*.jpg, *.jpeg, *.png, *.webp, *.heic` — `GlobMatcher.matchesAny`
sudah mendukung ini dari awal, TIDAK ada perubahan di util/GlobMatcher.kt).
Begitu ditap, live preview yang SUDAH ADA (`onPreviewPattern`) langsung
jalan tunjukkan file Downloads mana yang cocok — user awam lihat loop
lengkap "pattern -> folder -> bukti file cocok" tanpa baca teks panjang.
Preset "Screenshot" SENGAJA beda gaya (prefix nama file `Screenshot_*.png`,
bukan cuma ekstensi) — menunjukkan 2 gaya pattern valid, bukan cuma satu
pola yang bisa disalahpahami user sbg satu-satunya cara.

**File diubah (2)**: `AddEditRuleScreen.kt` (+`RulePreset` data class,
`FlowRow`+`AssistChip`, pola sama dgn chip di SettingsScreen.kt), `strings.xml`
(+2 string). **Tidak disentuh**: FileSorter, GlobMatcher, Rule Engine,
validasi nama folder — preset cuma mengisi field yang sudah ada, nol logic
baru di layer data.

`preflight_check.sh` 13/13 lolos. Confidence Rating: **90%** (UI-only,
reuse pattern matcher & live preview yang sudah teruji). versionCode
126->127, versionName 8.21.3->8.22.0.

## v8.21.3 (2026-08-21) — FIX WAJIB: Auto-Sort OFF ikut blokir widget "Scan Sekarang"

Bug: `ScanWidgetProvider` enqueue `AutoSortWorker` untuk trigger manual --
padahal `AutoSortWorker` SENGAJA punya gate `autoSortEnabled` (v8.21.1).
Akibatnya "Auto-Sort OFF" ikut memblokir tombol widget, padahal manual scan
harus selalu jalan terlepas status auto-sort.

**Fix (pisahkan entry point, BUKAN sorting engine)**:
- BARU `worker/ScanExecution.kt`: extract-function `runScanAndReport()` --
  badan kerja scan+lapor (FileSorter/notifikasi/error-handling) PERSIS SAMA
  dgn isi lama `AutoSortWorker.doWork()`, dipakai ULANG oleh 2 worker di
  bawah. Nol logic sorting yang diduplikasi/diubah.
- `AutoSortWorker.kt`: gate `autoSortEnabled` DIPERTAHANKAN, badan kerja
  sekarang panggil `runScanAndReport()`.
- BARU `worker/ManualScanWorker.kt`: entry point manual (widget), TIDAK
  mengecek `autoSortEnabled` sama sekali, panggil `runScanAndReport()` yang
  SAMA.
- `widget/ScanWidgetProvider.kt`: enqueue `ManualScanWorker` (bukan
  `AutoSortWorker` lagi).

**Target final tercapai**: `AUTO: WorkManager -> AutoSortWorker -> gate ->
FileSorter` | `MANUAL: Widget -> ManualScanWorker -> FileSorter`.

**Tidak disentuh** (sesuai scope eksplisit): FileSorter, SAF, Shizuku, Rule
Engine, `WorkScheduler` (periodic tetap jadwalkan `AutoSortWorker`, tidak
berubah), sorting logic.

Test manual WAJIB di device (tidak bisa diverifikasi otomatis di sesi ini):
Auto-Sort OFF -> AutoSortWorker no-op; Auto-Sort OFF -> tap widget tetap
scan; Auto-Sort ON -> AutoSortWorker scan normal; tap widget -> notifikasi
hasil tetap muncul (lewat `runScanAndReport` yang sama).

`preflight_check.sh` 13/13 lolos. Confidence Rating: **88%** (logic gate
sederhana & straightforward, tapi WorkManager execution tetap butuh
verifikasi device asli). versionCode 125->126, versionName 8.21.2->8.21.3.

## v8.21.1 (2026-08-21) — FITUR: Auto-Sort ON/OFF benar-benar fungsional

Sumber: instruksi eksplisit user. Toggle master switch baru untuk scheduler
background: `SettingsRepository.autoSortEnabled` (default `true`, backward
compat). `WorkScheduler.rescheduleFromSavedSettings()` jadi titik pusat
ON→schedule/OFF→cancel — otomatis benarkan `PromptVaultApp`/`BootCompletedReceiver`
tanpa mengubah keduanya. `AutoSortWorker` dapat defensive gate untuk stale
worker. `setIntervalMinutes()` tidak lagi schedule diam-diam saat OFF. UI
toggle di SettingsScreen (reuse `TactileSwitch`), indikator Home tampil OFF.
`FileSorter.scanAndSort()` tidak disentuh — manual scan selalu jalan. Test
otomatis TIDAK ditambahkan (butuh Robolectric/mockk, tidak ada di project) —
dicatat sebagai technical debt. versionCode/versionName tetap 123/8.21.0.

## v8.21.2 (2026-08-21) — Fix cacat widget "vibes beta testing"

Instruksi langsung user. 3 cacat konkret diperbaiki: (1) `previewImage`
generik → tambah `previewLayout` (API 31+) supaya widget picker tampilkan
bentuk widget sebenarnya; (2) tidak ada feedback tap → background dibungkus
`<ripple>`; (3) tidak ada identitas visual → tambah icon app + layout
horizontal. `ScanWidgetProvider.kt` tidak disentuh (logic sudah benar).
3 file XML.

## v8.21.1 (2026-08-21) — Verifikasi build + lanjutan Audit UX 100%

Fitur Auto-Sort ON/OFF (batch sebelumnya) TERKONFIRMASI bekerja di device
asli via screenshot user. Lanjutan pending queue audit UX: OnboardingScreen
dikonfirmasi 0 TextField (N/A, bukan bug); predictive back gesture sudah OK
(manifest + nav-compose 2.7.7 native support, 0 BackHandler custom); kontras
disabled-state sudah OK (0 override eksplisit, default Material 3 dipakai).
Sisa pending queue (durasi animasi, landscape/tablet) — scope besar,
ditunda batch berikutnya. 0 file kode diubah, murni audit + version bump.

## v8.21.0 (2026-08-21) — Roadmap Fase 3.1: Widget Home Screen "Scan Sekarang"
User pilih eksplisit lewat 4 opsi Fase 3 (widget/cloud/lokalisasi/multi-profil).

**Fitur baru**: widget home screen 1-tap "Scan Sekarang" — trigger scan
Downloads tanpa buka app. SENGAJA stateless (tidak coba tampilkan hasil scan
langsung di widget) — hasil tetap lewat notifikasi sistem yang sudah ada
(`AutoSortNotification.resultNotification`), widget cukup Toast instan
konfirmasi tap diterima. Ini yang menjaga risiko tetap rendah dibanding
estimasi awal ROADMAP.md ("Tinggi" — gagal-diam sulit dideteksi tanpa device).

**File baru (4)**: `widget/ScanWidgetProvider.kt` (AppWidgetProvider,
`.enqueue()` biasa ke `AutoSortWorker` — class WorkManager yang SAMA PERSIS
dipakai auto-scan periodik, nol logic scan baru, aman dari race lewat
`scanMutex` statis existing di FileSorter), `res/layout/widget_scan.xml`
(RemoteViews, bukan Compose — platform tidak mendukung Compose di proses
widget), `res/xml/widget_scan_info.xml` (AppWidgetProviderInfo,
`updatePeriodMillis=0` — stateless, tidak perlu auto-refresh berkala),
`res/drawable/widget_scan_background.xml` (reuse warna `colors.xml` yang
sama dgn Compose `Color.kt`, biar tidak "beda app" di home screen).

**File diubah (3)**: `strings.xml` (+4 string, ikut konvensi 100%
stringResource sejak Fase 1.3), `AndroidManifest.xml` (protected asset, edit
parsial — 1 `<receiver>` baru), `app/build.gradle.kts` (versi).

**Nol dependency baru** — `AppWidgetProvider`/`RemoteViews` bagian framework
Android, konsisten prinsip yang sama dipakai `StatisticsScreen.kt` v8.20.0
(Canvas hand-rolled, bukan library chart).

**Insiden minor sesi ini**: 5 file XML baru awalnya GAGAL
`preflight_check.sh` kategori 10 (well-formedness) — komentar XML pakai "--"
(konvensi pemisah kalimat project ini), padahal spec XML MELARANG "--" di
dalam isi comment `<!-- -->` di mana saja, bukan cuma di ujung. Fix: semua
"--" di komentar XML diganti em dash "—". Kotlin/Markdown TIDAK kena aturan
ini (comment `/** */`/`//` bebas), jadi bug ini spesifik file XML baru saja.
**Pelajaran dicatat di sini supaya sesi berikutnya tidak mengulang** kalau
nambah file XML baru + komentar panjang gaya project ini.

`ROADMAP.md` diupdate: Fase 3.1 dicoret ✅ SELESAI. `preflight_check.sh`
13/13 lolos (setelah fix XML di atas). Confidence Rating: **80%** (lebih
rendah dari batch UI-only biasa — widget adalah surface Android BARU yang
sama sekali belum pernah diverifikasi visual/fungsional di sesi manapun,
device asli WAJIB sebelum dianggap benar-benar beres, sesuai peringatan
ROADMAP.md sendiri utk item ini).
versionCode 122->123, versionName 8.20.1->8.21.0.

## v8.20.1 (2026-08-21) — Fix cacat UI: chart Tren 14 Hari cuma tampil 4 batang
Laporan user + screenshot: layar Statistik judulnya "Tren 14 hari terakhir"
tapi cuma 4 batang terlihat di kanvas kosong -- kelihatan RUSAK ke user
beginner. Root cause: `TrendBarChart` di StatisticsScreen.kt gambar
`barHeight=0px` utk hari count=0 (0px = tidak terlihat), padahal data selalu
14 bucket lengkap (lihat `computeStatisticsData`). Fix: hari count=0 tetap
digambar stub pendek warna redup (bukan tinggi 0) -- 14 batang SELALU
terlihat, beda visual jelas 0-aktivitas vs ada-aktivitas. 1 file diubah
(StatisticsScreen.kt). preflight_check.sh lolos. Confidence: 92%.
versionCode 121->122, versionName 8.20.0->8.20.1.

## v8.20.0 (2026-08-21) — Roadmap Fase 2.3: halaman Statistik penuh

"Lanjutkan" setelah Fase 1-2.2 tuntas → ditanya dulu (prasyarat 2.3 belum
bisa dikonfirmasi Claude tanpa device asli) → user pilih lanjut, anggap 1.4
stabil.

- `StatisticsScreen.kt` baru: total sepanjang riwayat, grafik tren batang
  14 hari, breakdown per-rule — semua `Canvas` hand-rolled, nol library
  chart baru.
- Sumber data `MoveHistoryRepository`, pola sama `computeHomeStats()`
  v8.17.0 & `resultNotification` v8.19.0 (3 fitur share 1 sumber). Caveat
  cap 200 entri ditampilkan eksplisit di layar (caption), bukan cuma
  komentar kode.
- `MainViewModel.kt`: `StatisticsData` + `statisticsData` StateFlow +
  `computeStatisticsData()` murni.
- Protected Assets disentuh parsial: `Navigation.kt` (+1 route),
  `MainActivity.kt` (+1 composable, +1 param `HomeScreen`).
- Preflight 1 iterasi: kategori 5 false-positive dari komentar yang
  menyebut "LazyColumn"+"verticalScroll" sekaligus (menjelaskan kenapa
  tidak dipakai) — di-reword, bukan bug kode nyata.
- File: 6 diubah + 1 baru (`StatisticsScreen.kt`), 8 string baru.
- Preflight 13/13 PASS. **Belum lewat device asli** — user verifikasi: menu
  Statistik muncul di Home, grafik proporsional, breakdown per-rule urut
  desc, caption cap 200 kebaca.
- versionCode 120→121, versionName 8.19.0→8.20.0.

## v8.19.0 (2026-08-21) — Roadmap Fase 2.2: notifikasi hasil auto-scan per-rule

"Lanjutkan progress!!" tanpa area spesifik → dicek `ROADMAP.md`, item
berikutnya setelah 2.1 adalah 2.2: notifikasi hasil auto-scan diperkaya
ringkasan per-rule (sebelumnya tidak ada notifikasi hasil sama sekali,
cuma notifikasi ongoing "sedang berjalan").

- Breakdown per-rule diambil dari `MoveHistoryRepository` pasca-scan (pola
  sama `computeHomeStats()` v8.17.0) — `FileSorter.kt`/`ScanResult`/
  `MoveHistoryDao.kt` (Protected) nol disentuh, risiko regresi di jalur
  scan inti = nol.
- `AutoSortNotification.resultNotification()` baru, ID notifikasi terpisah
  (1002) dari ongoing (1001), `BigTextStyle` breakdown per-folder sort
  DESC by count.
- `AutoSortWorker.kt`: notif hasil HANYA kalau `filesMoved > 0` (cegah
  notification fatigue tiap siklus 240 menit kalau nihil). Try-catch
  terpisah termasuk `SecurityException` (POST_NOTIFICATIONS dicabut) —
  kegagalan notif tidak menggagalkan hasil scan yang sudah sukses.
- Caveat: breakdown per-rule derived by time-window
  (`timestampMillis >= scanStartMillis`), bukan dihitung langsung di titik
  pindah — praktis tidak meleset karena `scanMutex` mencegah 2 scan
  beriringan, dicatat apa adanya.
- File diubah (3): `AutoSortNotification.kt`, `AutoSortWorker.kt`,
  `strings.xml`. `ROADMAP.md` Fase 2.2 dicoret selesai.
- Preflight 13/13 PASS. **Belum lewat device asli** — user verifikasi:
  notifikasi hasil muncul terpisah dari ongoing, breakdown per-rule masuk
  akal, 0-file tidak memicu notifikasi.
- versionCode 119→120, versionName 8.18.0→8.19.0.

## v8.18.0 (2026-08-21) — Roadmap Fase 2.1: pencarian di Riwayat Aktivitas

Cross-check dulu ke kode: `RuleListScreen.kt` ternyata sudah punya search
lengkap (v2.24.0 lama) — cakupan nyata cuma `ActivityLogScreen.kt`. 1
search field shared 2 tab (filter `message` di Log, `fileName` di Undo),
disembunyikan saat mode seleksi-sapuan aktif, empty-state beda "data
kosong" vs "tidak ditemukan". Sweep-select & batch undo tidak terpengaruh
(tetap pakai `undoableHistory` param penuh).

`ROADMAP.md` Fase 2.1 dicoret selesai.

Preflight: 13/13 kategori PASS. versionCode 118→119, versionName 8.17.0→8.18.0.

## v8.17.0 (2026-08-21) — Roadmap Fase 1.4: statistik ringkas Home

Kartu ringkasan Home dapat 2 baris baru: jumlah file tersortir minggu
ini/bulan ini. Sumber `MoveHistoryRepository` (record per-file bersih),
dihitung regardless status undo. Caveat: repository di-cap 200 entri
(existing, utk fitur Undo) — bisa under-count kalau pemindahan bulan ini
melebihi 200 sebelum akhir bulan. Batas minggu/bulan pakai kalender via
`java.util.Calendar`, konsisten pola tanggal existing app.

`ROADMAP.md` Fase 1.4 dicoret selesai.

Preflight: 13/13 kategori PASS. versionCode 117→118, versionName 8.16.2→8.17.0.

## v8.16.2 (2026-08-21) — Roadmap Fase 1.3 batch 8/N (PENUTUP): ekstraksi string `MainActivity.kt`

Lanjutan `ROADMAP.md` Fase 1.3 — dicek ulang ke kode aktual dulu (bukan
percaya `ROADMAP.md` mentah yang belum sempat di-update): 7 screen lain
yang tercatat "sisa" ternyata sudah 100% `stringResource` (klaim v8.16.1
akurat). `MainActivity.kt`/`PermissionGate` (dialog izin runtime)
satu-satunya sisa nyata — 5 string dipindah ke `strings.xml` (prefix
`permission_gate_*`). Murni ekstraksi, nol perubahan perilaku.

Insiden minor sendiri, ketangkap preflight (kelas bug sama v8.5.0b/v8.6.0):
`--` di komentar XML baru, diganti `;`.

**Roadmap Fase 1.3 SEKARANG 100% SELESAI** — seluruh app (9 screen +
`MainActivity.kt`) sudah `stringResource` penuh, `ROADMAP.md` diupdate.

Preflight: 13/13 kategori PASS. versionCode 116→117, versionName 8.16.1→8.16.2.

## v8.16.1 (2026-08-21) — Audit UX area baru: hardcoded string/i18n

`SkippedFilesScreen.kt` satu-satunya screen terlewat migrasi
stringResource — 6 string dipindah ke `strings.xml`. Screen lain sudah
100% migrasi sebelumnya.

## v8.16.0 (2026-08-21) — Audit UX area baru: state restoration

Ketikan user di `AddEditRuleScreen.kt` (5 field) sebelumnya `remember`
biasa — hilang saat rotasi layar/process death. Fix: `rememberSaveable`.
Satu-satunya form input teks signifikan di app; state transient di
screen lain tidak terdampak.

## v8.15.6 (2026-08-21) — Tutup pending queue #3: disabled-contrast & animasi N/A, portrait lock

Kontras disabled-state & konsistensi durasi animasi diverifikasi N/A
(sudah sesuai/konsisten). Landscape/tablet: belum ada adaptive layout —
fix pragmatis `android:screenOrientation="portrait"` dikunci di
MainActivity untuk cegah layout pecah, adaptive tablet jadi roadmap
terpisah. Pending queue audit UX v8.15.0 kini tuntas.

## v8.15.5 (2026-08-21) — Aktifkan predictive back gesture

`targetSdk 34` tapi `android:enableOnBackInvokedCallback` belum
dideklarasikan (default false) — animasi preview swipe-back sistem
(Android 13+) tidak pernah jalan. Fix: 1 baris di `AndroidManifest.xml`.

## v8.15.4 (2026-08-21) — Tampilkan potongan release notes di Pembaruan

Layar Pengaturan > Pembaruan Aplikasi sebelumnya cuma bandingkan nomor
versi. `releaseNotes` (body GitHub Releases API) sudah ada di model tapi
belum pernah dirender — sekarang ditampilkan (maks 4 baris + ellipsis) +
tombol "Lihat rilis lengkap" buka halaman rilis di browser.

## v8.15.3 (2026-08-21) — Audit UX 100%, batch 3: OnboardingScreen verified N/A

Verifikasi manual `OnboardingScreen.kt` (pending queue v8.15.0 #2): murni
carousel info, 0 TextField — dikonfirmasi bukan bug. Tidak ada perubahan
kode.

## v8.15.2 (2026-08-21) — Pin aturan wajib sesi ke repo

Instruksi user: "Abadikan di repository". 2 rule (bump versi manual wajib
tiap sesi; box skrip commit tampil di atas heading "Update Harian:") kini
tertulis permanen di section pinned teratas `PROJECT_STATE.md`, bukan
cuma diingat via chat. Tidak ada perubahan kode.

## v8.15.1 (2026-08-21) — Audit UX 100%, batch 2: guard double-tap "Simpan"

Lanjutan pending queue v8.15.0. `AddEditRuleScreen.kt`: tombol "Simpan"
sekarang guard `isSaving` (pola sama seperti `undoInFlight` di
`ActivityLogScreen.kt`) supaya tap cepat 2x saat `onCheckBeforeSave`
(suspend) masih berjalan tidak memicu 2 proses cek/simpan bertumpuk.
Belum lewat gradlew/device asli — verifikasi manual diperlukan.

## v8.15.0 (2026-08-21) — Audit UX 100%, batch 1: fix nama file tanpa maxLines

Audit lintas semua layar+komponen. 1 bug nyata diperbaiki: nama file
mentah (`entry.fileName`/`info.fileName`/`entry.displayName`) tampil
tanpa `maxLines` di 3 layar -> word-break paksa di tengah token (bukti:
"AudioPlayer-v1.0.34-release-run146.apk" pecah 2 baris di screenshot
referensi sesi ini) + tinggi row tidak konsisten. Fix: `maxLines=1` +
`TextOverflow.Ellipsis` di `ActivityLogScreen.kt`, `SkippedFilesScreen.kt`,
`DiagnosticsScreen.kt` (4 titik). Pending queue (belum dikerjakan, batch
berikutnya): guard double-tap submit `AddEditRuleScreen.kt`, verifikasi
manual form `OnboardingScreen.kt`. Detail lengkap: `PROJECT_STATE.md`.

## v8.14.0 (2026-08-21) — Eksperimen percepatan kompilasi CI, batch 2

CI: 3 invocation `./gradlew` terpisah digabung jadi 1 step (config-cache
cuma configure project sekali, bukan per-invocation). Keystore decode
dipindah ke atas step gabungan (assembleRelease butuh signing sejak
awal). Log gabung ke `build-all.log`. `gradle.properties`: +
`ksp.incremental=true` (eksplisit, sudah default true, tidak ubah
perilaku). Detail + risiko: `PROJECT_STATE.md`.

**Update 2026-08-21**: CI CONFIRMED hijau (run #120, 6m23s, Success, 1
artifact) -- turun ~52s dari baseline v8.13.0 (7m15s). Tidak ada rollback
diperlukan.

## v8.13.0 (2026-08-21) — Eksperimen percepatan kompilasi CI

`gradle.properties`: `parallel`+`caching`+`vfs.watch` (stabil) +
`configuration-cache` (EKSPERIMENTAL, `problems=warn` supaya `System.getenv`
di `signingConfigs` cuma jadi warning bukan gagal build) + heap
2048m->3072m. Target: 3 invocation `./gradlew` terpisah per job CI
(compile->test->assembleRelease) saling reuse config cache. K2 compiler
SENGAJA tidak diaktifkan (belum stabil utk Compose di Kotlin 1.9.24).
Rollback kalau CI gagal: hapus 2 baris `configuration-cache*` saja.
Detail lengkap + alasan tiap baris: `PROJECT_STATE.md`.

**Update 2026-08-21**: CI CONFIRMED hijau oleh user (run #118, 7m15s,
Success, 1 artifact) -- tidak ada rollback diperlukan.

## v8.12.0 (2026-08-20) — Fitur: UI input PAT GitHub (opsional, hindari rate-limit updater)

Menyambungkan titik ekstensi yang sudah disiapkan sejak v8.5.0
(`UpdateRepository.checkLatestRelease()`/`downloadApk()` sudah terima
parameter `githubToken: String? = null`) — **0 baris `UpdateRepository.kt`
diubah** batch ini, murni penyimpanan + UI.

`SettingsRepository`: key DataStore baru `github_pat_token` (string,
nullable), pola identik `shizukuDestPathKey` (flow + get/set/clear).
`MainViewModel`: `StateFlow<String?> githubToken` + `setGithubToken()`/
`clearGithubToken()`, pola `stateIn` manual identik `shizukuDestPath`;
`checkForUpdate()`/`downloadUpdate()` diteruskan `githubToken.value`.
`MainActivity.kt` (protected asset, parsial): 1 `collectAsStateWithLifecycle`
+ 3 param baru diteruskan ke `SettingsScreen`.

`SettingsScreen.kt`: `OutlinedTextField` masked (toggle show/hide via ikon
`VpnKey`) di kartu "Pembaruan Aplikasi" (bawah deskripsi, atas tombol cek
update) + hint rate-limit + tombol Simpan (`action_save`, reuse) & Hapus
(`action_delete`, reuse, hanya muncul kalau token sudah tersimpan) — Simpan
disabled kalau input kosong/sama dgn tersimpan.

Preflight: 13/13 kategori PASS. versionCode 104→105, versionName 8.11.0→8.12.0.

**Belum diverifikasi CI hijau.**

## v8.11.0 (2026-08-20) — Roadmap Fase 1.3 (batch 7/N): ekstraksi string `ActivityLogScreen.kt`

26 string resource baru (`activitylog_*` + 1 `action_undo` generik)
menggantikan literal Kotlin di `ActivityLogScreen.kt` — MURNI ekstraksi,
nilai teks tetap sama persis.

Pola CAMPURAN (layar ini paling kompleks strukturnya sejauh Fase 1.3):
teks di scope composable langsung (topBar/actions lambda, `EmptyState`,
`items{}`, `pendingUndo?.let{}`/`pendingBatchUndo?.let{}` yang jalan
langsung di body composable) pakai `stringResource()` biasa. Teks di
dalam `onClick`/`onConfirm`/`scope.launch{}` (lambda non-composable) pakai
`context.getString()` — `val context = LocalContext.current` ditambah di
awal, pola identik `SettingsScreen.kt` v8.6.0.

`action_undo` REUSE 2x (label tombol `TextButton` per-baris & `confirmLabel`
`VaultActionSheet` konfirmasi tunggal) — teks identik "Undo", 1 sumber
kebenaran, konsisten pola `action_save`/`action_edit`/`action_delete`.

1 literal sempat terlewat di audit pertama (`SegmentedControl` tab
"Log"/"Undo Pemindahan") — ketangkap lewat re-grep manual sebelum ZIP
dipaket, ditambah sbg `activitylog_tab_log`/`activitylog_tab_undo`.

XML escaping: kutip literal nama file `\"%1$s\"` (preseden `pandu_section6_body`),
`&` di sweep hint → `&amp;`.

Preflight: 13/13 kategori PASS. versionCode 103→104, versionName 8.10.0→8.11.0.

**Belum diverifikasi CI hijau** — WAJIB dicek run Actions berikutnya.

**Sisa Fase 1.3**: `SkippedFilesScreen.kt`, `MainActivity.kt` (dialog
izin/error) — urutan bebas.

## v8.10.0 (2026-08-20) — Roadmap Fase 1.3 (batch 6/N): ekstraksi string `OnboardingScreen.kt`

18 string resource baru (`onboarding_*`) menggantikan literal Kotlin di
`OnboardingScreen.kt` — MURNI ekstraksi, nilai teks tetap sama persis.

Pola berbeda dari batch lain: `steps` sebelumnya `private val` top-level
(bukan di dalam scope composable) — `stringResource()` TIDAK BISA dipanggil
di situ. Diubah jadi `@Composable private fun onboardingSteps()`, dipanggil
sekali di awal body `OnboardingScreen` (list re-build murah, 7 item, tidak
perlu `remember`). Ini kandidat pola dipakai lagi kalau ada layar Fase 1.3
lain yang juga punya data top-level berisi teks (bukan cuma fungsi
non-composable seperti `DiagnosticsScreen`, tapi `val` murni).

XML escaping: `<nama rule>` → `&lt;nama rule&gt;` (preseden `pandu_section3_body`),
`&` → `&amp;` (2 titik), kutip literal `"PromptVault"`/`"Riwayat Aktivitas & Undo"`/
`"Panduan Penggunaan"` → `\"..\"` (preseden `pandu_section6_body`, bukan `&quot;`).
Tidak ada reuse string — semua teks Onboarding beda kalimat dari `pandu_*`
walau topiknya sama (Onboarding = ringkas per-langkah, Panduan = referensi
lengkap), sesuai keputusan v7.4.0 kedua konten SENGAJA berbeda gaya.

Preflight: 13/13 kategori PASS. versionCode 102→103, versionName 8.9.0→8.10.0.

**Belum diverifikasi CI hijau** — WAJIB dicek run Actions berikutnya.

**Sisa Fase 1.3**: `ActivityLogScreen.kt`, `SkippedFilesScreen.kt`,
`MainActivity.kt` (dialog izin/error) — urutan bebas.

## v8.9.0 (2026-08-19) — Roadmap Fase 1.3 (batch 5/N): ekstraksi string `HomeScreen.kt`

7 string resource baru (`home_*`) + 5 REUSE string yang sudah ada
menggantikan literal Kotlin di `HomeScreen.kt`.

Reuse (bukan duplikat): `"PromptVault"`→`app_name`, `"Kelola Rule"`→
`rule_list_title`, `"Panduan Penggunaan"`→`pandu_title`, `"Pengaturan"`→
`settings_title`, `"Diagnostik"`→`diag_title` — semuanya identik persis
dengan title layar tujuan navigasi masing-masing, jadi 1 sumber kebenaran.
`"Riwayat Aktivitas & Undo"` TIDAK direuse (beda dari title internal
`ActivityLogScreen` yang belum diverifikasi) — dibuat `home_menu_riwayat` baru.

`GroupedList.rows` adalah `List<@Composable () -> Unit>` (diverifikasi ke
source sebelum menulis kode) — `stringResource()` valid di dalam tiap
lambda karena lambda itu sendiri `@Composable`.

2 literal sengaja tidak diubah: `"$ruleCount"` (interpolasi dinamis) &
`"ctaScale"` (tag internal animasi, bukan teks user-facing).

Preflight: 13/13 kategori PASS. versionCode 101→102, versionName 8.8.0→8.9.0.

**Sisa Fase 1.3**: `OnboardingScreen.kt`, `ActivityLogScreen.kt`,
`SkippedFilesScreen.kt`, `MainActivity.kt`.

## v8.8.0 (2026-08-19) — Roadmap Fase 1.3 (batch 4/N): ekstraksi string `PanduanScreen.kt`

18 string resource baru (`pandu_*`) menggantikan literal Kotlin di
`PanduanScreen.kt` — MURNI ekstraksi, nilai teks tetap sama persis.

Beda karakter dari batch lain (dicatat sejak v8.3.0: paragraf besar,
batch tersendiri) — 100% dalam scope `@Composable`, tanpa fungsi
non-composable/callback, jadi pola paling sederhana sejauh ini:
`stringResource(R.string.pandu_*)` langsung di parameter.

XML entity escaping: `<nama rule>` → `&lt;nama rule&gt;`, 4 titik `&` →
`&amp;` (preseden `settings_shizuku_section_desc`). Divalidasi
`xml.dom.minidom.parse` sebelum preflight — 0 pelanggaran.

Preflight: 13/13 kategori PASS. versionCode 100→101, versionName 8.7.0→8.8.0.

**Sisa Fase 1.3**: `HomeScreen.kt`, `OnboardingScreen.kt`,
`ActivityLogScreen.kt`, `SkippedFilesScreen.kt`, `MainActivity.kt`.

## v8.7.0 (2026-08-19) — Roadmap Fase 1.3 (batch 3/N): ekstraksi string `DiagnosticsScreen.kt`

Lanjutan item ketiga `ROADMAP.md` setelah `SettingsScreen.kt` (v8.6.0).
Cakupan: `DiagnosticsScreen.kt` (25 string resource baru, prefix `diag_*`) —
MURNI ekstraksi, nilai teks tetap sama persis, tidak ada perubahan perilaku.

**Pola non-composable berbeda dari v8.6.0**: `readWorkStatus()` top-level
`private fun` (dipanggil dari `LaunchedEffect`, bukan callback lambda UI) —
3 string (none/fmt/error) di-resolve via `stringResource()` di badan
composable SEBELUM `LaunchedEffect` dimulai, diteruskan sbg parameter
fungsi biasa. Lebih sederhana dari `context.getString()` untuk kasus ini.

Fmt 3-parameter (`diag_crashlog_item_fmt`, `diag_status_fmt`) divalidasi
manual urutan `%1$s/%2$s/%3$d` cocok argumen `stringResource()`.

Preflight: 13/13 kategori PASS. `strings.xml` divalidasi
`xml.dom.minidom.parse` sebelum preflight — 0 pelanggaran, 0 `--` baru.
versionCode 99→100, versionName 8.6.0→8.7.0.

**Sisa Fase 1.3**: `PanduanScreen.kt`, `HomeScreen.kt`, `OnboardingScreen.kt`,
`ActivityLogScreen.kt`, `SkippedFilesScreen.kt`, `MainActivity.kt`.

## v8.6.0 (2026-08-19) — Roadmap Fase 1.3 (batch 2/N): ekstraksi string `SettingsScreen.kt`

Lanjutan item ketiga `ROADMAP.md` setelah cluster "Kelola Rule" (v8.3.0).
Cakupan: `SettingsScreen.kt` (layar terbesar dari sisa daftar, estimasi awal
~22 literal — realisasinya 70 string resource baru karena estimasi awal
tidak menghitung 6 status Shizuku + seluruh kartu updater v8.5.0 yang belum
ada saat roadmap ditulis). MURNI ekstraksi, nilai string tetap sama persis,
tidak ada perubahan perilaku.

**Pola non-composable-lambda** (3 titik, konsisten catatan teknis v8.3.0):
snackbar "disalin ke clipboard" jalan di dalam `scope.launch{}` dan hasil
import (`onImportRequested` callback) BUKAN scope `@Composable` — dipakai
`context.getString()` (`LocalContext.current`, val baru `context` di scope
fungsi) untuk pesan sukses import (butuh count dinamis saat callback jalan),
sedangkan 2 pesan gagal/kosong `import` di-resolve LEBIH AWAL sebagai
`stringResource()` di badan composable lalu ditangkap closure-nya (lebih
sederhana daripada `context.getString()` karena isinya statis).

**Insiden minor sendiri, langsung ketangkap**: komentar XML baru sempat
pakai `--` lagi (kelas bug berulang yang sama persis dengan v8.5.0b) —
ketahuan preflight kategori #10 SEBELUM commit, diganti `;`. Tidak
menyentuh string *content* (`--` di isi `<string>` aman, restriksi XML
cuma berlaku di dalam `<!-- -->`).

Preflight: 13/13 kategori PASS. versionCode 98→99, versionName 8.5.0→8.6.0.

**Sisa Fase 1.3** (independen, urutan bebas): `DiagnosticsScreen.kt` (~15),
`PanduanScreen.kt`, `HomeScreen.kt`, `OnboardingScreen.kt`,
`ActivityLogScreen.kt`, `SkippedFilesScreen.kt`, `MainActivity.kt`.

## v8.5.0c (2026-08-19) — COMPILE-FIX: `this@MainActivity` unresolved di `PromptVaultRoot`

CI run berikutnya: manifest fix (v8.5.0b) terkonfirmasi lolos, tapi
`compileDebugKotlin FAILED` — `Unresolved reference: @MainActivity` di
`MainActivity.kt:416`. `installApk(this@MainActivity, ...)` dipanggil dari
`PromptVaultRoot()`, fungsi `@Composable` top-level yang BUKAN member class
`MainActivity` — label itu tidak eksis di scope tersebut. Fix: pakai
`context` lokal (`LocalContext.current`, sudah ada di scope) — `installApk()`
memang cuma butuh `Context`. 1 baris, nol perubahan logika lain.
versionCode/versionName TIDAK naik (tetap 98/8.5.0). Belum diverifikasi CI
hijau.

## v8.5.0b (2026-08-19) — COMPILE-FIX: `"--"` di komentar `AndroidManifest.xml`

CI run #108 FAILED: `SAXParseException: "--" is not permitted within comments`,
baris 21 `AndroidManifest.xml` — komentar baru fitur in-app updater (poin
INTERNET/REQUEST_INSTALL_PACKAGES) pakai `--` sebagai pemisah kalimat.
Fix: ganti `--` jadi `;`, tidak ada perubahan logika/permission. Validasi:
`xml.dom.minidom.parse` (0 pelanggaran) + `preflight_check.sh` 13/13 kategori
PASS. versionCode/versionName TIDAK naik (tetap 98/8.5.0) — compile-fix murni.
Belum diverifikasi CI hijau — cek run Actions berikutnya.

## v8.5.0 (2026-08-19) — FITUR BARU: In-app Updater ("Release Downloader Spec")

Menutup gap audit rule preferensi: fitur auto-updater/downloader belum ada
sama sekali sebelumnya. Ditambahkan sesuai spesifikasi wajib proyek —
streaming chunk-by-chunk ke disk (Okio sink, BUKAN `readBytes()` penuh ke
RAM), timeout eksplisit (connect 15s, read 20s), `followRedirects(true)`
(asset GitHub Release selalu redirect 302 ke CDN S3), header
`Authorization: Bearer <token>` (opsional, repo publik) + `Accept:
application/octet-stream` saat request biner.

**Alur**: `UpdateRepository.checkLatestRelease()` — `GET
/repos/FDzaki-dev/PromptVault/releases/latest` (GitHub API), bandingkan
`tag_name` vs versionName terpasang (parsing numerik per-segmen, bukan
string compare polos — "8.10.0" > "8.9.0" ditangani benar), cari asset
pertama berakhiran `.apk`. `downloadApk()` — download ke
`cacheDir/updates/` via file sementara `.part` (baru di-rename ke final
SETELAH sukses penuh, gagal di tengah jalan tidak meninggalkan APK
"valid" palsu), progres dipancarkan tiap chunk 8 KB via callback.

**UI**: kartu baru "Pembaruan Aplikasi" di `SettingsScreen` — cek versi,
progress bar unduhan (determinate kalau server kirim Content-Length,
indeterminate kalau tidak), tombol "Pasang Sekarang" memicu dialog
installer sistem lewat `FileProvider` yang sudah dideklarasikan di
manifest sejak awal tapi belum ada pemakai nyata.

**Manifest**: tambah `INTERNET` (wajib utk network call) dan
`REQUEST_INSTALL_PACKAGES` (wajib Android 8+ utk memicu instal APK dari
luar Play Store).

**Versi**: 8.4.0 (97) → 8.5.0 (98). File baru: `update/UpdateModels.kt`,
`update/UpdateRepository.kt`. Bukan regresi — nol perubahan behavior utk
user yang tidak membuka kartu baru ini.

**Housekeeping terpisah, batch sama**: `FILE_MANIFEST.txt` diregenerasi
penuh dari isi disk sebenarnya — memperbaiki desync lama (`data/
BackupManager.kt` sempat tidak tercatat di manifest, ditemukan lewat audit
rule preferensi, BUKAN perubahan kode/fungsi apapun pada file itu sendiri).

## v8.4.0 (2026-08-18) — FITUR BARU: "Selamatkan Uninstall" — deteksi & restore config lama dari folder tujuan kustom SAF

Permintaan eksplisit user: kalau app tidak sengaja ter-uninstall lalu
diinstal ulang, dan user memilih folder tujuan kustom SAF yang SAMA (masih
berisi banyak file lama), app HARUS mendeteksi root folder yang sudah
pernah dibuat sebelumnya (bukan bikin duplikat baru) DAN menawarkan restore
config yang ikut hilang saat uninstall (rule, log, riwayat pemindahan, dsb).

**Bagian anti-duplikat folder**: SUDAH matang sejak v7.5.0/v8.x lewat
`FileSorter.resolveCanonicalRootDirSaf()` (self-healing regex+cache) —
TIDAK diulang/ditulis ulang di sini, sesuai pelajaran permanen Insiden #7.
Batch ini murni menambah lapisan BARU di atasnya: cermin/manifest config.

**Desain**: file JSON tersembunyi `.promptvault_config_backup.json`
(konstanta `VaultConfigBackup.BACKUP_FILE_NAME`) ditulis di root vault
"PromptVault" yang sama — berisi rule (string JSON, reuse
`RuleRepository.exportAsJson()`/`importFromJson()` yang sudah ada, bukan
skema baru), setting relevan (interval/conflict strategy/scan concurrency),
serta snapshot log aktivitas & riwayat pemindahan (masing-masing dibatasi
200 entri terbaru). BARU `util/VaultConfigBackup.kt` — murni I/O
serialisasi + 2 fungsi pure logic (`isPayloadWorthOffering`/`countRules`,
di-unit-test di `VaultConfigBackupTest.kt`).

**Tulis (opportunistic, best-effort)**: `FileSorter.syncConfigBackupToSaf()`
dipanggil dari 2 titik — (1) `MainViewModel` reaktif tiap rule berubah
(`rules` StateFlow, `drop(1)` supaya emisi awal tidak memicu sync palsu),
kalau folder SAF aktif; (2) `scanAndSortToDestination()` sendiri, setelah
tiap scan sukses ke tujuan SAF. Root vault TIDAK PERNAH dibuat lebih awal
cuma gara-gara sinkronisasi backup — dipakai varian peek-only
(`peekCanonicalRootDirSaf`, TIDAK pernah `createDirectory()`), root
"asli" tetap HANYA dibuat lewat jalur normal (`resolveCanonicalRootDirSaf`,
dipanggil scan). Kegagalan tulis SELALU ditelan diam-diam (try-catch) —
bukan gerbang yang boleh menggagalkan scan/simpan rule utama.

**Baca & tawarkan (SEKALI, dipicu picker)**: `MainViewModel.setSafTreeUri()`
memanggil `detectVaultRestoreOffer()` PERSIS SEKALI segera setelah URI baru
tersimpan (BUKAN reaktif berulang tiap buka Pengaturan). Kalau
`FileSorter.peekVaultBackup()` menemukan backup non-kosong, dialog
`VaultActionSheet` (reuse komponen konfirmasi standar app, BUKAN
`AlertDialog` baru) muncul di `SettingsScreen` menampilkan ringkasan
(jumlah rule/log/riwayat + tanggal backup) dengan 2 pilihan: "Pulihkan
Konfigurasi Lama" atau "Mulai Kosong Saja".

**Restore**: `FileSorter.applyVaultRestore()` — rule lewat
`RuleRepository.importFromJson()` yang sudah ada (merge by-id, di instalasi
baru = full restore otomatis); log & riwayat lewat `restoreEntries()` baru
di `ActivityLogRepository`/`MoveHistoryRepository` (insert via
`OnConflictStrategy.REPLACE` yang SUDAH ADA di DAO — dedupe otomatis
by-id, aman dipanggil 2x). Riwayat pemindahan (`MoveHistoryEntry`) SENGAJA
tetap direstore walau `destUri`/`originalParentUri` SAF berpotensi stale
pasca-reinstall — `FileSorter.undo()` SUDAH punya lapis try-catch/
verifikasi yang matang dari riwayat pengerasan berulang (v7.1.4 P0-3,
v7.1.9 OVERWRITE-delete, dst.), jadi kegagalan undo pada entri lama tetap
gagal DENGAN AMAN (hasil eksplisit, bukan crash), bukan risiko baru.

**Scope SENGAJA terbatas mode SAF saja** (bukan Shizuku) — Shizuku pakai
path manual, tidak ada titik "pilih folder" alami untuk memicu deteksi.

File diubah (6) + 2 baru: `util/FileSorter.kt` (6 fungsi baru + 1 hook di
`scanAndSortToDestination`), `data/ActivityLogRepository.kt`/
`data/MoveHistoryRepository.kt` (`restoreEntries` + mapper), `ui/MainViewModel.kt`
(StateFlow tawaran + detect/confirm/dismiss + hook reaktif), `ui/screens/SettingsScreen.kt`
(3 param baru + dialog `VaultActionSheet`), `MainActivity.kt` (protected
asset, edit parsial: 1 `collectAsStateWithLifecycle` + 3 param diteruskan),
`app/build.gradle.kts` (versi). BARU: `util/VaultConfigBackup.kt`,
`app/src/test/.../util/VaultConfigBackupTest.kt`.

Preflight check: 13/13 kategori PASS. **BELUM PERNAH lewat `./gradlew`
asli/device asli** (konsisten seluruh riwayat project) — risiko tambahan
di batch ini: (1) I/O `DocumentFile.createFile`/`openOutputStream` untuk
file JSON BELUM pernah dipakai project ini sebelumnya (SAF sebelumnya
hanya untuk memindahkan file user, bukan menulis manifest app sendiri),
(2) reactive `rules.drop(1).collect{}` di `MainViewModel` adalah pola baru
(StateFlow custom, bukan `Flow.combine`/`debounce` — sengaja dihindari
karena butuh anotasi eksperimental yang belum ada preseden di project ini).
**User WAJIB verifikasi**: (1) build CI hijau, (2) pilih folder SAF baru
(kosong) → isi rule → cek file `.promptvault_config_backup.json` muncul
di root "PromptVault" setelah scan pertama, (3) uninstall app (atau clear
data) → install ulang → pilih folder SAF yang SAMA → dialog "Konfigurasi
Lama Ditemukan" muncul dengan angka yang benar → konfirmasi → rule/log
lama kembali muncul di Kelola Rule/Riwayat Aktivitas, (4) pilih "Mulai
Kosong Saja" → pastikan TIDAK ada data yang berubah & root folder tetap
dipakai (bukan folder baru "(1)").

Confidence Rating: **80%** (arsitektur reuse jalur SAF yang sudah matang +
DAO conflict-replace yang sudah ada, tapi 2 permukaan I/O di atas baru
pertama kali dipakai project ini — lihat poin risiko di atas — turun dari
90%+ standar batch reuse-berat sampai lolos verifikasi CI/device pertama).

## v8.3.0-ci (2026-08-18) — FIX: Stale Run Guard di build.yml (anti-desync "Latest" release)

Debug session: user lapor "GitHub Release macet, masih app lama padahal fitur
baru selesai compile". Investigasi `gh run`/`gh release list` nemuin akar
masalah: re-run job Actions dari commit LAMA (v8.2.0, run 3209) sempat
jalan setelah v8.3.0 & v8.4.0 sudah publish -- `softprops/action-gh-release`
nandain v8.2.0 sebagai "Latest" (job hijau/sukses, bukan gagal, jadi gak
kelihatan di tab Actions).

**Fix**: step "Stale run guard (anti-desync)" ditambah di `build.yml` persis
setelah Checkout. Bandingkan `git ls-remote origin refs/heads/main` vs
`$GITHUB_SHA` -- kalau beda (stale re-run), `exit 1` sebelum compile/publish.

Tidak ada perubahan app (versionCode/versionName tetap 96/8.3.0). File
tersentuh: `.github/workflows/build.yml` saja (protected asset, edit
parsial 1 step). Immediate action user: `gh release edit v8.3.0 --latest`.

## v8.3.0 (2026-08-18) — Roadmap Fase 1.3 (batch 1/N): ekstraksi string cluster "Kelola Rule"

Item ketiga `ROADMAP.md`, batch pertama dari beberapa (sesuai catatan
roadmap "bertahap per layar"). Cakupan: `AddEditRuleScreen.kt`,
`RuleListScreen.kt`, `RuleCard.kt` -- MURNI ekstraksi (bukan lokalisasi,
nilai string tetap Bahasa Indonesia), 35 string resource baru di
`strings.xml` + 3 generik lintas-layar (`action_save`/`action_edit`/
`action_delete`).

**Detail teknis penting** (relevan utk batch string lanjutan di layar lain):
`stringResource()` HANYA valid dipanggil langsung di badan fungsi
`@Composable` atau di dalam lambda yang JUGA `@Composable` (mis. `label = {
Text(...) }` milik `OutlinedTextField`, atau argumen `title`/`message` yang
dievaluasi inline saat memanggil composable lain). **TIDAK valid** di dalam
lambda yang dieksekusi belakangan/non-composable: `LaunchedEffect { }`,
`onClick = { }`, `onConfirm = { }`. Untuk 2 kasus itu (snackbar di
`LaunchedEffect` & di `onConfirm` hapus rule, `RuleListScreen.kt`), dipakai
`LocalContext.current.getString(R.string.xxx, args)` sebagai gantinya --
`Context.getString()` fungsi biasa, bukan `@Composable`, jadi aman dipanggil
di mana saja asal ada referensi `Context`.

String dengan data dinamis pakai format positional Android baku (`%1$s`/
`%2$d`, dicek tipe argumen cocok Int/String) -- termasuk 3 kasus tricky:
`rule_edit_preview_summary` (2 argumen Int), `rule_edit_confirm_duplicate`
(2 argumen String dari 2 rule berbeda), `rule_list_delete_message` (2
argumen String dari 1 rule yang sama). XML comment sempat 1x salah (`--`
literal di dalam `<!-- -->`, terlarang di spec XML) -- ketahuan lewat
validasi `python3 -c "xml.dom.minidom.parse(...)"` sebelum commit, sudah
diperbaiki (diganti em dash `—`).

**Layar lain (Settings 22 literal, Diagnostics 15, Panduan 9 paragraf besar,
Home/Onboarding/ActivityLog/SkippedFiles/MainActivity) BELUM disentuh** --
menyusul di batch 1.3 berikutnya, urutan bebas (independen satu sama lain,
tidak ada dependency antar layar).

Preflight check: 12/13 kategori PASS otomatis (kategori 10 -- well-formedness
XML -- eksplisit mengonfirmasi `strings.xml` valid setelah fix di atas),
kategori #7 identik daftar baseline. versionCode 95→96, versionName
8.2.0→8.3.0.

## v8.2.0 (2026-08-18) — Roadmap Fase 1.2: audit aksesibilitas TalkBack menyeluruh

Item kedua `ROADMAP.md`. Audit MENYELURUH (bukan cuma 1 layar) atas semua
`Icon`/`IconButton`/elemen clickable custom di app -- 1 file diubah, karena
gap nyata yang ditemukan HANYA ada di 1 komponen (efisien, sesuai moto
low-risk/high-value: tidak menyentuh yang sudah benar).

**Diaudit (9 layar + semua komponen bersama)**: `HomeScreen`,
`RuleListScreen`, `AddEditRuleScreen`, `SettingsScreen`, `ActivityLogScreen`,
`SkippedFilesScreen`, `DiagnosticsScreen`, `OnboardingScreen`,
`PanduanScreen`, `MainActivity`, + `RuleCard`/`GroupedListRow`/`EmptyState`/
`WarningBanner`/`VaultTopBar`/`TactileSwitch`.

**Temuan**: label `contentDescription` SUDAH benar di semua 17 titik Icon/
IconButton yang diperiksa (ikon aksi standalone sudah berlabel jelas --
"Kembali", "Naikkan prioritas", "Salin Log", dst; `contentDescription = null`
HANYA dipakai pada ikon dekoratif yang selalu berdampingan teks, pola yang
sudah benar). Target sentuh 48dp juga sudah terpenuhi di semua tempat KECUALI
1: **`SegmentedControl`** (dipakai tab "Log"/"Undo Pemindahan" di
`ActivityLogScreen`).

**2 fix di `SegmentedControl.kt`** (murni aditif, TIDAK menyentuh
`onClick`/`interactionSource`/`pressScale` yang sudah teruji):
1. Tidak ada semantics `selected`/`Role.Tab` sama sekali -- screen reader
   cuma baca label polos tanpa tahu tab mana yang aktif. Ditambah
   `Modifier.semantics { role = Role.Tab; selected = ... }` per segmen +
   `Modifier.selectableGroup()` di Row induk.
2. Tinggi target sentuh ~38dp (padding vertikal 9dp), di bawah standar
   Android 48dp. Padding dinaikkan ke 14dp (14+14+lineHeight20dp=48dp).

Preflight check: 12/13 kategori PASS otomatis, kategori #7 identik daftar
baseline (0 entri baru). versionCode 94→95, versionName 8.1.0→8.2.0.

## v8.1.0 (2026-08-18) — Roadmap Fase 1.1: unit test untuk logika inti FileSorter

Item pertama `ROADMAP.md` (low-risk/high-value). 4 fungsi PURE diekstrak
MURNI (perilaku 100% identik, no-op refactor, bukan rewrite) dari method
private `FileSorter` jadi top-level function -- pola sama persis dgn
`mimeTypeForFileName` yang sudah ada (unit-testable tanpa
Context/Robolectric):
- `isTempOrPartialName` (dulu private instance method)
- `explainNoMatchByName` (dulu private instance method)
- `buildPreviewResult` (dulu private instance method)
- `nextAvailableFileName` -- **satu-satunya yang genuinely baru** (bukan
  cuma pindah lokasi): loop rename-saat-konflik di `moveFile` dulu inline
  baca `File.exists()` langsung (tidak bisa diuji terisolasi), sekarang
  predikat `exists` di-inject caller -- produksi tetap pakai `File.exists()`
  asli, test pakai `Set<String>` palsu. Bug-for-bug parity dipertahankan
  SENGAJA (nama file tanpa ekstensi tetap hasilkan trailing dot
  `"nama_1."`, bukan "diperbaiki" diam-diam -- fix perilaku itu di luar
  scope batch ini).

`FileSorterPureLogicTest.kt` baru (12 test case): temp-marker detection,
alasan no-match (exclude/size/no-match), preview pattern match+exclude,
rename-conflict counter (0/1/banyak konflik + kasus extensionless).

**Tidak disentuh** (di luar cakupan "pure logic"): `scanAndSort`,
`moveFile` (isi lain), semua jalur SAF/Shizuku -- masih butuh device asli/CI
seperti sebelumnya, lihat `MAINTENANCE.md`.

Preflight check: 12/13 kategori PASS otomatis, kategori #7 identik daftar
baseline (0 entri baru). versionCode 93→94, versionName 8.0.0→8.1.0.

## v8.0.0 (2026-08-18) — Rombak Total Tema: Material 3 Murni

Permintaan eksplisit user: "Rombak total theme aplikasi jadi default
Material 3 murni, pendekatan Premium Tactile experience, base warna calm
bukan warm, tetap sesuai standar WCAG." Atomic change, 19 file tersentuh
(1 file baru, 1 dihapus) -- batch limit 10 file dilampaui dgn justifikasi:
seluruh perubahan saling terikat erat, kompilasi gagal kalau parsial.

**Dihapus total:**
- `GlassPanel.kt` (primitif Glassmorphism: border kaca, gradient highlight,
  shadow warna kustom) → diganti `TactileSurface.kt` (Surface M3 baku,
  `tonalElevation`+`shadowElevation`)
- Toggle preset ganda `useAltTheme` (Deep Navy+Brass / Charcoal+Copper,
  v7.1.0) beserta seluruh infra-nya (`SettingsRepository` key/flow/setter,
  `MainViewModel` StateFlow/setter, seksi "Tema" di `SettingsScreen`,
  `SideEffect` reaktif di `MainActivity`) -- "default M3 murni" = SATU
  ColorScheme baku, bukan 2 preset kustom untuk dipilih
- Semua token literal `Glass*`/`Brass*`/`Copper*`/`Charcoal*`/
  `AmoledBackground`

**Diganti/ditambah:**
- `Color.kt`: 1 skema tonal M3 (seed biru calm H222 utk primary/neutral,
  amber H42 KHUSUS warning, merah H8 utk error). Semua pasangan teks/ikon
  diverifikasi WCAG manual (relative luminance W3C) -- lihat komentar
  kontras per grup warna di file
- `Shapes.kt`: skala corner radius baku M3 (4/8/12/16/28dp), dari skala
  kustom 8/12/16/20/28dp ("kesan iOS") sebelumnya
- `Type.kt`: 15-style type scale baku M3, dari gaya kustom "Apple large
  title" sebelumnya
- `TactileTokens.kt`: token elevasi `Glass*` → `Tactile*`, dikalibrasi ke
  nilai M3 Elevation Level asli (1dp/3dp/6dp; 6dp = elevasi default FAB
  M3 baku, dipakai utk CTA)
- `colors.xml`: `pv_amoled_background` & `pv_brass_accent`→`pv_primary_accent`
  diupdate ke hex baru selaras `Color.kt`

**Dark-only tidak diubah** (keputusan v3.0.0 dipertahankan -- user minta
rombak warna/tema, bukan Light mode baru).

versionCode 92→93, versionName 7.5.2→8.0.0. Preflight check: 12/13 kategori
lulus otomatis, 1 kategori (#7, review manual fungsi lokal) diperiksa manual
-- tidak ada temuan baru dari batch ini.

## v7.5.2b -- Docs-only: README/TROUBLESHOOTING ketinggalan selama saga SAF & duplikasi (2026-08-17)
User minta lanjut beresin dokumen Markdown yang terbengkalai (fokus dev
sesi-sesi sebelumnya habis di krisis SAF/duplikasi & crash). Tidak ada
perubahan kode/logic.

- `README.md`: header versi basi (v7.4.0) -> v7.5.2.
- `TROUBLESHOOTING.md`: 0 entri soal SAF/duplikasi folder & crash app
  meski itu saga terbesar project (v2.19.2-v7.5.2) -- ditambah §5 (folder
  "PromptVault (1)" duplikat, cara resolusi + kondisi "Documents" overlap)
  dan §6 (app crash saat Scan, cara pakai Diagnostik/crash log internal
  ketimbang minta Logcat manual).
- `preflight_check.sh` 13/13 lolos. versionCode/versionName TIDAK berubah
  (docs-only, no behavior change -- akhiran "b" cuma penanda batch di
  changelog, bukan versi rilis baru).

## v7.5.2 -- FIX crash pertama produksi: UnsupportedOperationException saat scan ke tujuan kustom SAF (2026-08-17)
User lapor crash pertama sepanjang project (log `crash_20260817_174626_f7fac68a.txt`,
device Infinix X6855, Android 16) -- terjadi persis saat tekan Scan setelah
edit rule. Stack trace: `SingleDocumentFile.listFiles` -> `DocumentFile.findFile`
-> `FileSorter.findOrCreateChildDirSaf:846`.

**Root cause**: `findOrCreateChildDirSaf()` dan `resolveCanonicalRootDirSaf()`
merekonstruksi folder ter-cache pakai `DocumentFile.fromSingleUri()`. Fungsi
itu SELALU menghasilkan `SingleDocumentFile`, yang `listFiles()`-nya
unconditionally `throw UnsupportedOperationException` (hardcoded di androidx,
BUKAN bergantung apakah URI-nya folder asli atau bukan). Objek "cached" itu
lalu dipakai lagi sbg `parent` di panggilan `findOrCreateChildDirSaf`
berikutnya (subfolder rule di bawah root vault) -> `parent.findFile(name)` ->
crash. Cache-by-Uri (v7.1.5) sendiri sudah benar secara desain, tinggal salah
pilih fungsi rekonstruksi.

**Fix (1 file, 2 titik)**: `FileSorter.kt` -- `fromSingleUri()` diganti
`DocumentFile.fromTreeUri()` di kedua titik rekonstruksi cache. URI yang
di-cache SELALU berasal dari `.uri` child `TreeDocumentFile` (mengandung
segmen `/tree/`), jadi `fromTreeUri()` membangun ulang `TreeDocumentFile`
yang benar -- `listFiles()`/`findFile()`/`createDirectory()` tetap normal.

**Terkait v7.5.1**: user memang pakai folder tujuan kustom = "Documents"
(overlap dgn `Documents/PromptVault/logs/` milik `CrashLogger.kt`, sudah
diberi info non-blocking di v7.5.1) -- overlap ITU SENDIRI bukan penyebab
crash ini (2 subsistem storage beda, tidak saling panggil `listFiles()` satu
sama lain), tapi kemungkinan memperbesar peluang cache folder sempat "dingin"/
dibaca ulang (app dibuka lagi setelah lama) sehingga jalur `fromSingleUri()`
yang buggy ini lebih sering terpakai dibanding kalau selalu createDirectory()
baru. Root cause sebenarnya murni salah pilih API DocumentFile, independen
dari lokasi folder yang dipilih user.

**Batas jujur**: belum lewat `./gradlew`/device asli (keterbatasan permanen
lingkungan Claude). Fix ini defensif & spesifik match stack trace yang
diberikan user (bukan tebakan luas) -- **user WAJIB verifikasi**: edit rule
lalu tekan Scan berkali-kali ke folder tujuan kustom yang sama, pastikan
tidak crash lagi & subfolder rule tetap konsisten (tidak duplikat).

versionCode 91->92, versionName 7.5.1->7.5.2.

## v7.5.1 -- Info non-blocking: folder tujuan kustom = "Documents" langsung overlap dgn folder crash log (2026-08-17)
User (setelah diskusi root cause v7.5.0) tanya & KONFIRMASI: folder tujuan
kustom yang dia pakai persis "Documents" (root storage utama), bukan
subfolder. Ini overlap PERSIS dengan `CrashLogger.kt` yang nulis ke
`Documents/PromptVault/logs/` lewat MediaStore -- subsistem storage BEDA
dari SAF yang dipakai FileSorter buat folder tujuan kustom.

**Perubahan (1 file)**:
- `ui/screens/SettingsScreen.kt`: BARU `isSafRootDocumentsFolder()` (reuse
  pola parsing `friendlySafFolderLabel`) -- deteksi kalau `safTreeUri`
  persis root "Documents" storage utama. Kalau `true`, tampilkan 1 baris
  info (`colors.tertiary`, BUKAN error/warning merah -- ini bukan masalah
  yang wajib ditindak) di kartu Folder Tujuan Kustom: menjelaskan overlap
  dgn crash log + `resolveCanonicalRootDirSaf` (v7.5.0) sudah menangani
  otomatis kalau bentrok, plus opsi pisah total (pilih subfolder).
- TIDAK mengubah `CrashLogger.kt` (path `Documents/PromptVault/logs/`
  adalah spek baku project ini utk SEMUA app, bukan bug lokal PromptVault
  -- ubah sepihak berisiko inkonsistensi lintas project) maupun logika
  `FileSorter.kt` (mekanisme self-heal v7.5.0 sudah cukup menangani
  skenario overlap ini, apapun subsistem yang bikin stale-nya).

`preflight_check.sh` 13/13 lolos. Confidence: integritas paket 100%; ini
murni penambahan UI info non-blocking (tidak menyentuh alur data/logika
scan), risiko regresi minimal.

## v7.5.0 -- Auto-buat folder root "PromptVault" di tujuan kustom SAF DIKEMBALIKAN + lapis anti-duplikat baru (2026-08-17)
User minta balik: fitur auto-buat root "PromptVault" (dihapus v7.2.0 karena
duplikat "(N)" berulang) dikembalikan, DENGAN syarat duplikat tidak boleh
terulang. Bukan sekadar revert v7.2.0 -- ditambah lapis proteksi yang BELUM
pernah dicoba di v7.1.5/v7.1.6 dulu.

**Perubahan (4 file, Atomic Change -- logika + SEMUA salinan dokumentasi
UI yang menyebut "root tidak auto-dibuat" saling terkait, harus konsisten
sekaligus)**:
- `util/FileSorter.kt`:
  - BARU `resolveCanonicalRootDirSaf()`: dipanggil sekali di awal
    `resolveSafRuleDestinations()`. Cache-by-Uri dulu (cepat) -> kalau
    kosong, LIST & cocokkan children ke regex `^PromptVault(\s\(\d+\))?$`
    -> 0 hasil = buat baru (lewat `findOrCreateChildDirSaf` yang sudah ada),
    1 hasil = pakai itu, **>1 hasil = pilih kanonik (prioritas nama persis
    "PromptVault", fallback `lastModified()` paling awal), log WARNING
    eksplisit ke Activity Log, folder lain TIDAK disentuh/dihapus**. Ini
    lapis SELF-HEALING baru: kalaupun provider SAF sempat "nakal" bikin
    folder ganda (di luar kendali app), scan berikutnya tetap konvergen ke
    SATU folder, tidak makin pecah.
  - `findOrCreateChildDirSaf()`: retry diperkuat dari 1x200ms jadi
    200ms+500ms bertahap -- window race paling rawan adalah saat root
    BELUM PERNAH ada (cache kosong), jadi retry lebih sabar di titik itu.
  - `resolveSafRuleDestinations()`: `vaultRootDoc` sekarang hasil
    `resolveCanonicalRootDirSaf()`, bukan `destinationRoot` mentah lagi.
- `ui/screens/SettingsScreen.kt`: `WarningBanner` "TIDAK PERNAH membuat
  folder root" di kartu Folder Tujuan Kustom (SAF) DIHAPUS, diganti 1
  kalimat info di deskripsi kartu: subfolder "PromptVault" dibuat otomatis.
  Kartu Shizuku TIDAK diubah -- mode Shizuku TETAP tidak auto-buat root
  (di luar scope permintaan user kali ini).
- `ui/screens/PanduanScreen.kt` & `ui/screens/OnboardingScreen.kt`: teks
  yang dulu bilang "KEDUA opsi lanjutan (SAF & Shizuku) tidak auto-buat
  root" dipecah -- SAF sekarang disebut auto-buat, warning "root harus
  sudah ada" dipersempit khusus untuk Shizuku saja.
- `app/build.gradle.kts`: versionCode 89->90, versionName 7.4.0->7.5.0.

**Batas jujur**: mekanisme deteksi+konvergensi (poin 5 di atas) BARU, belum
pernah diuji skenario nyata provider SAF OEM yang benar-benar bikin
duplikat lagi -- desainnya defensif (tidak bisa memperburuk keadaan: kalau
providernya nakal sekali, app langsung konsisten pakai 1 folder & warning
ke user, bukan diam-diam menyebar file ke banyak folder seperti insiden
lama). `preflight_check.sh` 13/13 lolos. Belum lewat `./gradlew`/device asli.
**User WAJIB verifikasi**: (1) build CI hijau, (2) pilih folder tujuan
kustom BARU (kosong) -> scan -> subfolder "PromptVault" muncul otomatis
tanpa perlu dibuat manual, (3) scan berkali-kali (manual & tunggu
auto-sort) ke folder yang SAMA -> pastikan HANYA SATU folder "PromptVault"
yang bertambah isi, tidak ada "(1)"/"(2)" baru.
Confidence Rating (integritas paket/struktur ZIP): **100%** -- semua
protected assets utuh, preflight 13/13. Confidence Rating (perilaku
fungsional fix anti-duplikat di device OEM nyata, di luar kendali sandbox
ini): **~75%** -- desain lebih kuat dari 2 percobaan sebelumnya, tapi
sifat provider SAF pihak ketiga tetap tidak bisa dipastikan 100% tanpa
device asli.

## v7.4.0 -- Panduan User Baru: onboarding dirombak total + layar Panduan persisten baru (2026-08-17)
User menyoroti: setelah rentetan perombakan besar (Shizuku, sweep-select-undo,
warning banner root-folder, dst di v7.3.0), user BARU nyaris tidak punya cara
mempelajari mekanisme app secara utuh -- gap ini harus ditutup tuntas.

**Root cause**: satu-satunya penjelasan mekanisme app adalah `OnboardingScreen`
yang HANYA tampil SEKALI SEUMUR HIDUP (gated `onboardingDone` di DataStore),
isinya pun basi (4 langkah generik, sama sekali tidak menyebut SAF vs
Shizuku, strategi konflik nama file, atau Undo) -- sudah tertinggal jauh dari
fitur aktual app sejak v7.2.0/v7.3.0. Sekali user menekan "Mulai" atau
lupa detailnya, tidak ada jalan balik di dalam app.

**Perubahan (6 file diubah + 1 file baru, Atomic Change -- onboarding,
entry point baru di 2 layar, dan wiring navigasi di MainActivity saling
tergantung, tidak bisa dipecah batch tanpa membuat build gagal di tengah)**:
- REWRITE `ui/screens/OnboardingScreen.kt`: 4 -> 7 langkah, urut sesuai alur
  pemakaian nyata (selamat datang -> rule -> izin -> ke mana file disortir
  + warning root-folder tidak auto-dibuat -> strategi konflik nama ->
  auto-sort & notifikasi -> undo + pointer ke Panduan). Struktur wizard
  step-by-step & animasi Crossfade lama DIPERTAHANKAN, cuma konten yang
  diperluas.
- BARU `ui/screens/PanduanScreen.kt`: versi REFERENSI (satu halaman scroll,
  bukan wizard) dari materi onboarding yang sama, plus 2 poin troubleshooting
  cepat (file tidak masuk folder yang diharapkan, dst). Bisa dibuka BERKALI-KALI
  kapan saja tanpa reset status onboarding -- inilah penutup gap utamanya.
  WarningBanner root-folder di-reuse persis sama dengan yang di SettingsScreen
  (satu sumber kebenaran, bukan teks duplikat yang bisa saling kontradiksi).
- `ui/Navigation.kt`: route baru `Routes.PANDUAN`.
- `ui/screens/HomeScreen.kt`: param baru `onOpenPanduan`, 1 `GroupedListRow`
  baru "Panduan Penggunaan" di grouped menu (antara "Kelola Rule" dan
  "Riwayat Aktivitas") -- tint SENGAJA reuse `colors.tertiary` (Amber),
  BUKAN aksen ke-5 baru (sistem warna app dibatasi 4 aksen, lihat Color.kt).
- `ui/screens/SettingsScreen.kt`: param baru `onOpenPanduan`, tombol "Buka
  Panduan Penggunaan" di paling atas Column (sebelum kartu Interval
  Auto-Scan) -- entry point kedua, krn Pengaturan adalah layar paling sering
  dibuka user saat setup awal (SAF/Shizuku/konflik).
- `MainActivity.kt` (protected asset, edit parsial): import `PanduanScreen`,
  `composable(Routes.PANDUAN)` baru, `onOpenPanduan` diteruskan ke pemanggilan
  `HomeScreen(...)` dan `SettingsScreen(...)` yang sudah ada. Tidak ada
  logika permission/lifecycle yang disentuh.
- `app/build.gradle.kts`: versi saja.

**Yang SENGAJA tidak diubah**: tidak menyentuh P0/P1/P2 dari audit fungsional
(`PromptVault_real_functional_polish_gap_audit.md`, 2026-08-16) -- itu bug
fungsional di FileSorter/undo/worker, scope batch ini murni gap informasi ke
user, tidak dicampur supaya masing-masing tetap Atomic Change yang jelas.

`preflight_check.sh` 13/13 lolos (kategori 1 keseimbangan kurung, 3 delegate
import, 4 import duplikat, 6 warna literal, semua bersih di file baru/diubah).
Confidence Rating: **90%** (perubahan UI-only + wiring navigasi murni,
tidak menyentuh FileSorter/DataStore/worker sama sekali -- risiko regresi
fungsional nyaris nol; belum lewat `./gradlew`/device asli seperti biasa,
lihat batasan jujur standar di tiap entri PROJECT_STATE.md).
versionCode 88->89, versionName 7.3.0->7.4.0.

## v7.3.0 -- 3 permintaan eksplisit user: integrasi Shizuku, sweep-select-to-undo, warning eksplisit root tidak auto-dibuat (2026-08-17)
User minta 3 hal sekaligus di 1 sesi: (1) integrasi Shizuku "100%" bukan
tempelan, (2) fitur pilih-banyak-sapu-jari buat undo massal biar "gak
ribet", (3) peringatan sejelas-jelasnya bahwa folder root tujuan kustom
TIDAK otomatis dibuat aplikasi.

**1. Integrasi Shizuku (fitur baru, menyentuh 9 file + 4 file baru, Atomic
Change -- 1 fitur kohesif, tidak bisa dipecah tanpa membuat build gagal
di tengah)**:
- BARU: `shizuku/IFileOpsService.aidl` (kontrak IPC: exists/isDirectory/
  mkdirs/moveFile/deleteFile/fileLength/ping/destroy, semua path filesystem
  absolut polos bukan content:// URI), `shizuku/FileOpsUserService.kt`
  (implementasi Stub yang JALAN DI PROSES SHIZUKU, UID shell/adb atau root
  tergantung backend aktif user -- `moveFile` pakai pola temp-file-lalu-rename
  yang SAMA dengan `copyThenDelete` fix P0-2 2026-08-16, supaya kelas bug
  "file parsial nyangkut" yang sudah pernah diperbaiki di jalur lokal TIDAK
  terulang di jalur privileged baru ini), `shizuku/ShizukuManager.kt`
  (singleton lifecycle binder/permission/service, StateFlow status:
  NOT_INSTALLED/NOT_RUNNING/PERMISSION_DENIED/BINDING/READY/ERROR).
- `app/build.gradle.kts`: `dev.rikka.shizuku:api:13.1.5` +
  `dev.rikka.shizuku:provider:13.1.5`, `buildFeatures.aidl = true`.
- `AndroidManifest.xml`: deklarasi manual `<provider android:name="rikka.shizuku.ShizukuProvider">`
  (authorities pakai applicationId, WAJIB dideklarasikan app-side, tidak
  otomatis dari manifest library).
- `PromptVaultApp.kt`: `ShizukuManager.init(this)` sekali di `onCreate()`
  (daftar listener binder, TIDAK minta izin otomatis -- izin diminta
  eksplisit lewat tombol user di Pengaturan, konsisten prinsip "minta izin
  saat relevan" yang sudah dipakai utk POST_NOTIFICATIONS).
- `SettingsRepository.kt`: `shizukuDestPathKey` (path absolut) +
  `useShizukuKey` (toggle) -- SALING EKSKLUSIF dengan `safTreeUriKey` by
  design, bukan campur/prioritas implisit.
- `FileSorter.kt`: cabang BARU `scanAndSortViaShizuku()` dicek PALING AWAL
  di `scanAndSort()` (sebelum cabang SAF) kalau `useShizuku=true`. Konsisten
  dengan ARSITEKTUR yang sudah jadi pelajaran permanen: sumber scan TETAP
  SELALU Downloads, Shizuku HANYA tujuan. Subfolder RULE di-resolve SEKALI
  SERIAL sebelum pemrosesan paralel (`resolveShizukuRuleDestinations` --
  PROAKTIF menghindari kelas bug race "folder duplikat" yang sudah pernah
  terjadi di SAF 2026-08-13, BUKAN ditemukan lewat insiden baru). Root
  folder TIDAK PERNAH dibuat -- HANYA divalidasi ADA lewat IPC, scan
  DIHENTIKAN + pesan error eksplisit kalau tidak ada (persis pola
  AccessLost SAF: tidak pernah silent-fallback ke Downloads). `undo()`
  dapat cabang baru dicek PALING AWAL: `destUri` berprefix palsu
  `"shizuku://"` (bukan skema URI asli, penanda saja, pola identik prefix
  `content://` utk SAF -- TIDAK butuh kolom/skema Room baru).
- `MainViewModel.kt`: expose `shizukuStatus`/`shizukuDestPath`/`useShizuku`
  StateFlow + `requestShizukuPermission()`/`refreshShizukuStatus()`/
  `setShizukuDestPath()`/`setUseShizuku()`.
- `SettingsScreen.kt`: kartu baru "Mode Shizuku (Lanjutan)" -- toggle,
  status berwarna, tombol "Minta Izin Shizuku"/"Cek Ulang Status", input
  path absolut (hanya tampil kalau toggle ON), + `WarningBanner` (lihat
  poin 3 di bawah).
- **Batas jujur (WAJIB dibaca sebelum klaim "Shizuku jalan")**: kode ini
  BELUM PERNAH lewat `./gradlew`/device asli/aplikasi Shizuku sungguhan --
  sandbox sesi ini tidak punya Android SDK/Gradle/Shizuku terpasang,
  konsisten dgn seluruh riwayat kode SAF project ini (lihat Insiden #7,
  PROJECT_STATE.md). Ditulis seketat mungkin dari permukaan API publik
  `dev.rikka.shizuku:api` yang terdokumentasi, TAPI kalau CI/build gagal di
  file `shizuku/`, itu BUKAN tanda ditulis ceroboh -- itu justru risiko yang
  sudah didokumentasikan eksplisit di sini sejak awal.

**2. Sweep-select-to-undo (fitur baru, `ActivityLogScreen.kt` -- rewrite
penuh file, `MainViewModel.kt`, `MainActivity.kt`)**:
- Tab "Undo Pemindahan" sekarang punya mode seleksi-banyak: tekan-lama 1
  baris -> masuk mode seleksi, LALU sapukan jari ke baris lain (drag,
  `detectDragGestures` di atas `Box` pembungkus LazyColumn, posisi tiap
  baris direkam via `onGloballyPositioned`+`boundsInWindow()`) utk
  toggle-pilih banyak baris SEKALIGUS tanpa tap satu-satu -- pola familiar
  ala Gmail/Files/Galeri. Checkbox per baris + tap biasa tetap berfungsi
  sbg alternatif non-sapuan. Top bar berubah jadi "N dipilih" + tombol
  "Undo Terpilih (N)" + tombol Batal.
- `MainViewModel.undoMultiple()` baru -- undo BANYAK entri sekuensial (bukan
  paralel, volume biasanya kecil dari seleksi manual), return
  (sukses, gagal), dipakai lewat konfirmasi `VaultActionSheet` yang sama
  persis dgn undo tunggal (1 langkah konfirmasi terakhir sebelum eksekusi
  batch, bukan langsung jalan).
- Hint 1 baris ditampilkan di atas list Undo (saat TIDAK dalam mode
  seleksi) supaya fitur ini tidak perlu ditemukan sendiri oleh user.
- **Batas jujur**: gestur sapuan lintas-elemen custom seperti ini juga
  BELUM PERNAH diuji device asli (sandbox tanpa Compose preview/emulator).

**3. Warning eksplisit "root tidak auto-dibuat" (`WarningBanner.kt` baru,
`SettingsScreen.kt`)**:
- Komponen `WarningBanner` baru (ikon + warna `colors.error`, bukan sekadar
  info) dipakai di KEDUA kartu tujuan kustom -- SAF (sudah ada sejak
  v7.2.0, tapi SEBELUMNYA cuma tercatat di dokumentasi teknis
  PROJECT_STATE.md/CHANGELOG.md, TIDAK ditampilkan di UI) dan Shizuku
  (baru). Pesan eksplisit: aplikasi TIDAK PERNAH membuat folder root
  tujuan kustom secara otomatis -- user WAJIB membuatnya sendiri lewat file
  manager LEBIH DULU. Bukan cuma teks pasif -- `FileSorter` (kedua jalur)
  MENOLAK scan dengan pesan error eksplisit kalau root belum ada, bukan
  membuatkannya diam-diam (perilaku ini SUDAH ada sejak v7.2.0 utk SAF,
  DITERAPKAN SAMA PERSIS ke jalur Shizuku baru).

File diubah (9) + 4 baru: `app/build.gradle.kts`, `AndroidManifest.xml`,
`PromptVaultApp.kt`, `data/SettingsRepository.kt`, `util/FileSorter.kt`,
`ui/MainViewModel.kt`, `MainActivity.kt`, `ui/screens/SettingsScreen.kt`,
`ui/screens/ActivityLogScreen.kt` (rewrite penuh); BARU
`shizuku/IFileOpsService.aidl`, `shizuku/FileOpsUserService.kt`,
`shizuku/ShizukuManager.kt`, `ui/components/WarningBanner.kt`.
`scripts/preflight_check.sh` 13/13 lolos.

Confidence Rating: **70%** -- SENGAJA lebih rendah dari batch-batch biasa.
Perubahan dokumentasi/UI-teks (poin 3) & pola undo batch sekuensial (poin
2, arsitekturnya straightforward) confidence tinggi; TAPI integrasi Shizuku
(poin 1) & gestur sapuan custom (poin 2) adalah 2 permukaan API yang BELUM
PERNAH dipakai di project ini SAMA SEKALI sebelumnya (beda dari SAF yang
setidaknya sudah py 7+ iterasi pengalaman) -- keduanya BELUM lewat
`./gradlew`/device asli. **User WAJIB verifikasi**: (1) build CI hijau
(prioritas #1 -- dependency Shizuku & AIDL codegen adalah risiko compile
paling nyata di batch ini), (2) kartu Mode Shizuku muncul & status
berubah sesuai kondisi Shizuku di HP (belum pasang/sudah pasang tapi belum
izin/siap), (3) sapuan jari di tab Undo benar-benar memilih banyak baris,
tidak "kalah" oleh scroll LazyColumn, (4) warning banner tampil jelas di
kedua kartu tujuan kustom.
versionCode 87->88, versionName 7.2.0->7.3.0.

## v7.2.0 -- PERUBAHAN ARSITEKTUR: app BERHENTI bikin folder root "PromptVault" sendiri di folder tujuan kustom (2026-08-17)
Setelah 2 ronde mitigasi (v7.1.5 cache-Uri, v7.1.6 retry+instrumentasi) TIDAK
berhasil membuktikan/menyingkirkan tuntas laporan duplikat "PromptVault (N)"
di folder tujuan kustom SAF -- **PERMINTAAN LANGSUNG USER**: hilangkan
pemicunya sepenuhnya, bukan tambal lagi. Terverifikasi lewat grep: SELURUH
codebase cuma punya 1 titik panggilan `createDirectory()`, yaitu di dalam
`findOrCreateChildDirSaf` yang dipanggil `resolveSafRuleDestinations` utk
folder root "PromptVault". Log Aktivitas user (16/08 11:44 - 17/08 07:16,
APK 7.1.6 terverifikasi terpasang) menunjukkan JALUR SUBFOLDER RULE (Apps
vault, Markdown vault, dst -- juga lewat `findOrCreateChildDirSaf`, fungsi
YANG SAMA) 0 masalah -- artinya fungsinya sendiri sudah cukup solid, TAPI
spesifik pemanggilan folder ROOT tetap jadi sumber ketidakpastian yang tidak
kunjung terbukti tuntas tanpa akses device langsung.

**Perubahan**: `resolveSafRuleDestinations` TIDAK LAGI memanggil
`findOrCreateChildDirSaf(destinationRoot, "PromptVault", ...)`.
`destinationRoot` (folder yang user pilih SENDIRI lewat SAF picker -- user
BIKIN & PILIH folder itu manual, mis. beri nama "PromptVault" sendiri kalau
mau) SEKARANG LANGSUNG dipakai sbg vault root. App HANYA membuat subfolder
RULE (Apps vault, dst) langsung di dalamnya -- jalur yang SUDAH TERBUKTI
bersih di log. Efek samping: konsumsi 1x lookup SAF lebih sedikit per scan
(1 folder lebih dikit yang perlu di-resolve), scan custom-destination
SEDIKIT lebih cepat.

**Konsekuensi behavioral (PENTING, WAJIB dibaca user)**:
- User yang sebelumnya sudah pakai folder tujuan kustom dgn subfolder
  "PromptVault" DI DALAMNYA: scan BARU nulis LANGSUNG ke root (rule folder
  langsung di bawah folder yang dipilih), TANPA subfolder "PromptVault" lagi.
  File LAMA di subfolder "PromptVault" lama TETAP DI SANA, TIDAK dipindah
  otomatis (di luar scope Strict Delete & Repack Guard -- ini file hasil
  sortir user, bukan file proyek). Kalau mau lanjutin struktur lama: arahkan
  SAF picker LANGSUNG ke folder "PromptVault" lama itu sendiri (bukan
  parent-nya) sbg Folder Tujuan Kustom yang baru.
- Jalur LOKAL (tanpa folder tujuan kustom, default Downloads) TIDAK berubah
  -- masih `Downloads/PromptVault/<rule>/` seperti biasa (jalur ini
  struktural TIDAK BISA kena bug "(N)" -- `File.mkdirs()` biasa, bukan SAF).
- `ActivityLogScreen` (tab Undo): label "Ke: ..." SEBELUMNYA hardcode
  "PromptVault/<rule>/" utk SEMUA entri -- sekarang dibedakan per `destUri`
  (`content://` = SAF -> "folder tujuan kustom/<rule>/", path absolut =
  lokal -> tetap "PromptVault/<rule>/"). Entri UNDO LAMA (sebelum update ini)
  tetap akurat krn dibaca dari `destUri` yang TERSIMPAN, bukan di-generate ulang.

**Cache Uri (v7.1.5) & retry+instrumentasi (v7.1.6) TETAP DIPERTAHANKAN**
utk subfolder rule -- keduanya sudah TERBUKTI bekerja baik di log, tidak ada
alasan dicabut. `cacheKey` subfolder disederhanakan dari `"PromptVault/<rule>"`
jadi `"<rule>"` langsung (entri cache lama dgn key format "PromptVault/..."
jadi orphan, harmless -- tidak pernah di-lookup lagi, tidak dibersihkan
otomatis, tidak berdampak fungsional).

File diubah (2): `util/FileSorter.kt`, `ui/screens/ActivityLogScreen.kt`,
`app/build.gradle.kts` (versi). `preflight_check.sh` 13/13 lolos.
Confidence Rating: **80%** -- perubahan strukturalnya SENDIRI straightforward
& low-risk (menghapus kode, bukan menambah logika baru rawan bug), TAPI tetap
BELUM lewat `./gradlew`/device asli spt biasa (batasan lingkungan kerja
Claude, sudah konsisten dicatat tiap sesi). **User WAJIB verifikasi**: (1)
scan ke folder tujuan kustom BARU (rule folder langsung di root, tanpa
subfolder "PromptVault") berjalan normal, (2) tab Undo tampilkan label
tujuan yang benar, (3) build CI hijau.
versionCode 86->87, versionName 7.1.6->7.2.0 (MINOR bump krn breaking
behavioral change, bukan cuma bugfix).

## v7.1.6 -- Duplikat "PromptVault (N)" MASIH terjadi setelah v7.1.5 -- retry+INSTRUMENTASI, JUJUR: root cause belum 100% terkonfirmasi (2026-08-16)
User konfirmasi: sudah update ke v7.1.5 (cache Uri), sudah rapikan folder lama,
test ulang -- **duplikat baru MUNCUL LAGI**. Artinya cache-by-Uri v7.1.5 SAJA
TIDAK CUKUP. Ditulis jujur di sini: tanpa Logcat/device asli, root cause
pastinya BELUM bisa dipastikan 100% -- dugaan terkuat (listing SAF stale) bisa
jadi juga bikin query `exists()` LANGSUNG on cache-hit false-negative, bukan
cuma `findFile()` yang dulu diasumsikan satu²nya titik lemah.

**Perubahan sesi ini (mitigasi + instrumentasi, BUKAN klaim "sudah pasti fix")**:
1. `findOrCreateChildDirSaf`: retry 1x + `delay(200)` sebelum menyerah &
   membuat folder baru kalau `findFile()` pertama null (jaga² staleness sesaat).
2. **Verifikasi nama pasca-`createDirectory()`**: kalau nama hasil TIDAK
   PERSIS sama dgn yang diminta (mis. provider balikin "PromptVault (1)"),
   dicatat `LogLevel.ERROR` ke Activity Log dgn detail lengkap (cacheKey, nama
   diminta, nama aktual) -- ini BUKTI KONKRET kalau kejadian lagi, bukan
   asumsi. Folder baru (nama match) dicatat `LogLevel.INFO` juga, supaya
   pola waktu kejadian kelihatan di log.
3. **User WAJIB reproduce sambil buka layar Log Aktivitas** (atau screenshot
   Log Aktivitas setelah kejadian) -- baris ERROR barunya PERSIS nunjukkin
   penyebabnya provider auto-suffix beneran atau bukan. Tanpa ini, sesi
   berikutnya masih akan nebak buta lagi.
4. **Pertanyaan terbuka yang BELUM terjawab**: apakah user pakai "Folder
   Tujuan Kustom" (SAF, di Pengaturan) atau default Downloads? Kalau default
   (java.io.File biasa) -- `File.mkdirs()` TIDAK PERNAH auto-suffix "(N)"
   secara struktural, artinya seluruh dugaan SAF di v7.1.4/v7.1.5/v7.1.6 SALAH
   ALAMAT dan sumber duplikat ada di TEMPAT LAIN yang belum diperiksa (custom
   destination path lokal, atau bukan dari app sama sekali). WAJIB dikonfirmasi
   sebelum sesi berikutnya lanjut fix lebih jauh -- jangan tambal lagi di jalur
   SAF kalau ternyata jalur yang dipakai bukan SAF.
File diubah (2): `util/FileSorter.kt`, `app/build.gradle.kts` (versi).
`preflight_check.sh` 13/13 lolos.
Confidence Rating: **50%** -- SENGAJA rendah, ini iterasi mitigasi+instrumentasi
kedua utk bug yang sama, BUKAN fix definitif. Jangan overclaim ke user.
versionCode 85->86, versionName 7.1.5->7.1.6.

## v7.1.5 -- FIX duplikat folder "PromptVault"/"(N)" BERULANG (beda root cause dari fix v-sebelumnya) (2026-08-16)
User lapor screenshot BARU: 7 folder "PromptVault"/"PromptVault (1)".."(6)" di
folder tujuan kustom, masing-masing ISI LENGKAP (9-10 item = semua subfolder
rule) -- BEDA POLA dari bug lama (v2.4.1-era, 1 item per duplikat, sudah
"selesai" difix 2026-08-13 dgn serialisasi `resolveSafRuleDestinations`
SEBELUM parallel processing). Fix lama itu TETAP BENAR & TETAP DIPERTAHANKAN
(menutup race ANTAR-coroutine dalam 1 scan) -- tapi tidak menutup celah lain.

**Root cause BARU**: `DocumentFile.findFile(name)` di `findOrCreateChildDirSaf`
query listing (`listFiles()`) provider SAF ULANG setiap scan. `scanMutex`
sudah pastikan scan SERIAL (tidak overlap) -- tapi pada sebagian provider/OEM,
listing children bisa STALE sesaat setelah `createDirectory()` scan
sebelumnya (lag FUSE/index). Scan berikutnya (mis. AutoSortWorker periodik,
menit² kemudian) query listing, tidak lihat folder yang SUDAH ADA secara
fisik -> `createDirectory()` dipanggil lagi -> provider deteksi tabrakan nama
di level FILESYSTEM (bukan di listing yang stale) -> auto-suffix "(1)", dst.
Pola "tiap folder isinya SET LENGKAP" cocok: tiap duplikat = 1 scan yang gagal
kenali root lama, bukan 1 file terpecah spt bug lama.

**Fix**: `SettingsRepository` (parsial, 2 fungsi+1 key baru: `getCachedFolderUri`/
`setCachedFolderUri`/`safFolderCacheKey`) -- cache Uri folder hasil resolve,
key = path relatif thd `safTreeUri` saat ini (auto-invalidate di
`setSafTreeUri`/`clearSafTreeUri` kalau root berubah). `FileSorter.
findOrCreateChildDirSaf` (jadi `suspend`, +param `cacheKey`) -- coba resolusi
LANGSUNG by-Uri (`DocumentFile.fromSingleUri` + `exists()`) dari cache DULU,
baru fallback ke `findFile()`/`createDirectory()` seperti semula kalau cache
kosong/basi. Resolusi by-Uri jauh lebih tahan stale drpd query listing
by-nama krn menyasar 1 dokumen spesifik, bukan cursor children penuh.
File diubah (2): `util/FileSorter.kt`, `data/SettingsRepository.kt`,
`app/build.gradle.kts` (versi). Tidak ada file baru -> `FILE_MANIFEST.txt`
tidak berubah. `scripts/preflight_check.sh` 13/13 lolos bersih.

**PENTING -- folder duplikat YANG SUDAH TERLANJUR ADA di device user TIDAK
otomatis digabung/dihapus oleh fix ini** (fix ini cuma cegah duplikat BARU
ke depan). User perlu gabung manual: pindahkan isi tiap "PromptVault (N)" ke
"PromptVault" asli via file manager, lalu hapus folder "(N)" yang sudah
kosong -- app sengaja tidak melakukan ini otomatis (lihat Strict Delete &
Repack Guard, ini file HASIL SORTIR user, bukan file proyek).

Confidence Rating: **85%** (root cause & fix logikanya sesuai bukti kuat di
kode+screenshot, tapi turun dari standar 90%+ krn: (1) BELUM PERNAH lewat
`./gradlew`/device asli spt biasa, (2) staleness listing SAF adalah perilaku
provider/OEM yang TIDAK BISA disimulasikan/diverifikasi tanpa device asli --
cache-by-Uri adalah mitigasi terbaik yang bisa ditulis dari kode, TAPI kalau
provider tertentu bahkan menolak `fromSingleUri` yang valid dlm kasus langka,
fallback ke jalur lama tetap jalan (tidak regresi), namun skenario itu sendiri
belum bisa dites end-to-end). **User WAJIB verifikasi**: (1) scan manual +
auto-sort periodik berulang kali (bbrp jam) TIDAK lagi bikin folder
"PromptVault (N)" baru, (2) rule folder normal tetap ke-scan & file tetap
sampai ke folder yang benar (nol regresi jalur normal), (3) build CI hijau.
versionCode 84->85, versionName 7.1.4->7.1.5.

## v7.1.4 -- FIX 3 GAP P0 dari audit eksternal (folder-name traversal, copy parsial, urutan undo SAF) -- Phase 1/4 (2026-08-16)
User upload `PromptVault_real_functional_polish_gap_audit.md` (audit statis
eksternal: 3 P0, 9 P1, 7 P2). Instruksi eksplisit: kerjakan BERTAHAP, jangan
sekaligus (`"kerjakan secara bertahap ... jangan greedy"`). Batch ini =
**Phase 1 penuh dari Priority Fix Order audit (item 1-3)** -- SEMUA 3 temuan
P0, BUKAN sebagian dari P1/P2 (yang sengaja ditunda ke batch berikutnya,
lihat daftar lengkap di bagian bawah audit md tsb, sisa Phase 2-4).

**P0-1 (folder rule tidak divalidasi, potensi path traversal)**: `rule.
folderName` sebelumnya cuma dicek `isNotBlank()` di UI lalu dipakai LANGSUNG
di `File(destDir, rule.folderName)` -- nama berisi `/`, `\`, atau `..` bisa
membuat destinasi KELUAR dari folder `PromptVault` yang dimaksud. Fix: file
baru `util/RuleFolderNameValidator.kt` (fungsi top-level murni, pola sama
`mimeTypeForFileName`/`GlobMatcher`, unit-testable tanpa Context) --
`validateRuleFolderName()` (tolak blank/`.`/`..`/karakter provider-unsafe
`/\:*?"<>|`+kontrol) dipasang di DUA lapis wajib: (1) `AddEditRuleScreen.kt`
inline (`isError`+`supportingText` di field, Save disabled kalau invalid --
sekalian menutup P2-2 "folder-name validation UX" dari audit yang sama), (2)
`FileSorter.moveFile()` & `resolveSafRuleDestinations()` sebagai GERBANG
TERAKHIR (WAJIB tetap ada supaya rule LAMA yang tersimpan sebelum fix ini
tetap aman dipakai scan, bukan cuma dicegah untuk rule baru). Ditambah
`isContainedIn()` -- pertahanan lapis-kedua canonical-path SETELAH `File`
tujuan dibangun, defense-in-depth sesuai required-fix audit.

**P0-2 (`copyThenDelete()` bisa nyisain file tujuan parsial)**: sebelumnya
`src.copyTo(dest, overwrite=false)` menulis LANGSUNG ke nama final -- copy
gagal di tengah jalan (disk penuh/I/O error) bisa nyisain file korup di nama
final, catch block cuma `return false` tanpa membersihkan. Fix: tulis ke
file sementara (`<nama>.tmp_<uuid>`, folder tujuan sama) dulu, verifikasi
selesai, BARU rename ke nama final; gagal di titik manapun -> file sementara
dihapus, nama final TIDAK PERNAH tersentuh sampai transfer tuntas. `src`
cuma dihapus SETELAH tujuan final terkonfirmasi lengkap; kegagalan hapus
sumber tetap tidak menggagalkan fungsi (perilaku lama dipertahankan,
konsisten filosofi `moveFileToSafDestination`) tapi sekarang DILOG sbg
WARNING (sebelumnya didiamkan total).

**P0-3 (urutan `markUndone()` salah di `undoSaf()`/`undoSafDestination()`)**:
sebelumnya `moveHistoryRepository.markUndone(entry.id)` dipanggil TANPA
SYARAT begitu salinan balik sukses, TIDAK PEDULI `current.delete()` (hapus
salinan lama di tujuan) berhasil atau tidak -- kalau provider SAF menolak
delete, riwayat SUDAH TERLANJUR ditandai "selesai di-undo" padahal 2 salinan
(lama + hasil restore) masih ada sekaligus, dan UI tidak lagi menawarkan
cara menindaklanjuti. Fix: `markUndone()` HANYA dipanggil kalau `delete()`
BENAR-BENAR sukses; kalau gagal, entri riwayat SENGAJA dibiarkan "belum
selesai" (state-machine, bukan silent-mark-done) + WARNING eksplisit "Undo
SEBAGIAN" di Activity Log supaya user tahu ada duplikat & entri tetap bisa
dicoba lagi. Pola sama diterapkan di kedua fungsi (legacy `undoSaf` & format
baru `undoSafDestination`).

**Sengaja TIDAK dikerjakan di batch ini** (di luar scope Phase 1, kandidat
Phase 2-4 sesuai Priority Fix Order di audit md): P1-1 (unit test FileSorter
lengkap -- baru ditambah 1 test file utk validator baru, BUKAN matrix
lengkap yang diminta P1-1), P1-2 (klasifikasi retry worker), P1-3 (kategori
skip lebih granular), P1-4 (promosi kegagalan resolusi folder SAF jadi scan
error eksplisit), P1-5/P1-6 (RuleRepository transactional + semantik
import), P1-8/P1-9 (OVERWRITE destruktif tanpa histori), semua P2. Ini
keputusan SADAR mengikuti instruksi user "bertahap, jangan greedy" -- BUKAN
lupa/terlewat, lihat "Priority Fix Order" di audit md untuk urutan Phase
2-4 lengkap kalau mau lanjut.

File diubah (4) + 2 baru: `util/FileSorter.kt`, `ui/screens/
AddEditRuleScreen.kt`, `app/build.gradle.kts` (versi), `FILE_MANIFEST.txt`;
BARU `util/RuleFolderNameValidator.kt` + `app/src/test/.../
RuleFolderNameValidatorTest.kt`. `scripts/preflight_check.sh` 13/13 lolos
bersih. **BELUM PERNAH lewat `./gradlew` asli/device asli** (konsisten
seluruh riwayat project). User WAJIB verifikasi: (1) coba isi nama folder
rule dengan `/` atau `..` di Tambah/Edit Rule -- field harus tampil error
merah & tombol Simpan nonaktif, (2) rule normal (tanpa karakter aneh) tetap
bisa disimpan & scan seperti biasa (nol regresi jalur normal), (3) build
CI hijau.

## v7.1.3 -- FIX GAP FUNGSIONAL NYATA: POST_NOTIFICATIONS tidak pernah diminta runtime (2026-08-16)
User minta audit lebih dalam (edge case DB/permission/migrasi), setelah item
pertama yang saya coba (`FileSorter.undo()` dispatcher) ternyata FALSE
POSITIVE -- sudah difix di v2.20.1, langsung direvert begitu ketahuan
(lihat commit sebelumnya utk detail koreksi).

**Audit DB (Room)**: `AppDatabase.kt` (version=1, fallbackToDestructiveMigration
terdokumentasi jelas & disengaja), `MoveHistoryDao`/`ActivityLogDao` (trim
FIFO 200/500 baris, debounce trim v2.4.1 sudah optimal), `Converters.kt`
(enum LogLevel<->String dgn fallback aman) -- **semua OK, tidak ada bug**.

**Audit permission -- GAP NYATA ditemukan**: `POST_NOTIFICATIONS` dideklarasikan
di `AndroidManifest.xml` sejak Batch §5 (utk notifikasi ongoing
`AutoSortWorker`, lihat `AutoSortNotification.kt`) TAPI **tidak pernah
diminta runtime** di kode manapun (`grep` konfirmasi 0 pemanggilan
`ActivityResultContracts.RequestPermission()` utk izin ini). App ini
`targetSdk=34` (Android 14), jauh di atas ambang API 33 tempat
`POST_NOTIFICATIONS` WAJIB diminta eksplisit -- deklarasi manifest SAJA
tidak cukup. **Dampak nyata**: notifikasi "Auto-sort sedang berjalan" --
tujuan UTAMA Batch §5 (kasih user visibility scan background) -- kemungkinan
TIDAK PERNAH tampil di HP Android 13+ manapun, padahal foreground service-nya
sendiri tetap jalan diam-diam (jadi bukan crash/gagal fungsi, tapi user
kehilangan visibility yang justru jadi alasan fitur ini dibuat).

**Fix**: `MainActivity.kt` (protected asset, parsial) -- launcher baru
`notificationPermissionLauncher`, diminta SEKALI (one-shot, flag DataStore
`notification_permission_asked`) tepat setelah user lolos gate storage
permission + onboarding (titik paling wajar "minta izin saat relevan").
Hasil grant/deny SENGAJA diabaikan -- ini fitur pelengkap (visibility),
BUKAN gate wajib spt storage, user yang menolak tidak dipaksa dialog
berulang.

**Audit migrasi**: `LegacyDataMigration.kt` sudah didesain aman-walau-tebakan-
salah (no-op murni kalau key tidak cocok, guard flag anti-retry) -- sudah
diverifikasi cukup di v2.20.2, tidak ada gap baru ditemukan sesi ini.

File diubah (2): `MainActivity.kt` (parsial), `app/build.gradle.kts` (versi).
`FILE_MANIFEST.txt` tidak berubah. `preflight_check.sh` 13/13 lolos bersih.
**BELUM PERNAH lewat `./gradlew` asli/device asli.** User WAJIB verifikasi:
(1) dialog izin notifikasi muncul SEKALI saat pertama masuk app (Android
13+ saja), (2) setelah accept, notifikasi "Auto-sort sedang berjalan"
benar-benar tampil saat auto-scan jalan di background.

## v7.1.2 -- Polish UI lanjutan: highlight GlassPanel diagonal->vertikal + fix Row Undo (2026-08-16)
User laporkan v7.1.1 belum cukup: toggle/saklar, kotak ikon menu, dan tombol
Undo masih terlihat asimetris.

**Root cause #1 (toggle + icon menu, 1 akar sama):** `GlassPanel.kt` overlay
highlight pakai `Brush.linearGradient(...)` tanpa `start`/`end` -- default
Compose menarik gradient DIAGONAL pojok kiri-atas ke kanan-bawah. Di elemen
kecil bulat (thumb switch 20dp, kotak ikon 30dp) ini kelihatan jelas sebagai
"satu pojok terang, pojok seberang gelap" walau posisi/ukuran elemen itu
sendiri sudah presisi center (diverifikasi ulang matematis). Fix: ganti ke
`Brush.verticalGradient` (atas->bawah, simetris kiri-kanan). 1 titik ubah,
otomatis berlaku ke semua pemakai primitif (thumb switch, kotak ikon menu,
pil SegmentedControl, VaultCard, dst.).

**Root cause #2 (tombol Undo, beda kelas):** `ActivityLogScreen.kt` tab
"Undo Pemindahan" -- `Row` pembungkus Column-teks (3 baris) + tombol "Undo"
tidak punya `verticalAlignment` (default Top). Column teks lebih tinggi dari
tombol -> tombol nempel rata atas, nyisa ruang kosong di bawah. Fix: tambah
`verticalAlignment = Alignment.CenterVertically`, sama seperti Row tab "Log"
di atasnya yang sudah benar.

File diubah (3): `ui/components/GlassPanel.kt`, `ui/screens/ActivityLogScreen.kt`,
`app/build.gradle.kts` (versi). `scripts/preflight_check.sh` 13/13 lolos
bersih. **BELUM PERNAH lewat `./gradlew` asli/device asli.** User WAJIB
verifikasi visual: thumb switch & kotak ikon Home terang merata dari atas
(bukan 1 pojok), tombol Undo center vertikal sejajar teks di sampingnya.
versionCode 81->82, versionName 7.1.1->7.1.2.

## v7.1.1 -- Polish UI: fix kontras border WCAG 1.4.11 + rapikan baris kontrol asimetris RuleCard (2026-08-16)
User kirim 4 screenshot build v7.1.0 nyata + minta 2 hal spesifik ("fokus
kerjakan yang sekarang", "no less no more"): (1) kembalikan layout
terdistorsi wajib WCAG, (2) khusus polish UI & rapikan layout asimetris --
BUKAN redesign ulang / ganti hue yang sudah dipatok user.

**Audit WCAG (formula relative luminance W3C, semua kombinasi token x
tingkat permukaan dihitung ulang, bukan tebakan):**
- `GlassBorder`/`HairlineGlass` (border 1dp semua `GlassPanel`, termasuk
  tepi `VaultCard` & FilterChip unselected di Pengaturan): alpha 0.14f cuma
  1.49-1.55:1 di 4 tingkat permukaan -- GAGAL ambang WCAG 1.4.11 (non-text/
  batas komponen, syarat 3:1). Naik ke 0.38f -> 3.00-3.80:1 (worst-case
  GlassSurfaceSheet 3.00:1), lulus di semua tingkat.
- `TextMuted` (alpha 0.42f): 3.45-3.81:1 di 5 tingkat permukaan -- GAGAL
  ambang teks normal 4.5:1. Token ini TIDAK ada pemanggil aktif (diverifikasi
  grep, dead code) tapi tetap diperbaiki ke 0.56f (4.81:1 worst-case) supaya
  aman dipakai kapan pun ke depan, bukan jebakan WCAG tertunda.
- `BrassAccent` (#B5A642, ikon "Kelola Rule"): dicek terpisah -- kontras
  7.44:1 (LULUS AAA), BUKAN pelanggaran WCAG. Saturasinya (47%) memang jauh
  di bawah 3 ikon lain (Amber/Slate/Rust, 77-100%) shg keliatan pudar
  berdampingan, tapi hex ini dipatok eksplisit user sesi sebelumnya
  ("dilarang keras ngide sendiri") -- DITANYAKAN ke user, dijawab fokus ke
  layout asimetris, jadi hex Brass TIDAK disentuh sesi ini.

**Fix asimetri layout (bukan soal warna):** `RuleCard.kt` baris kontrol aksi
(naik/turun prioritas, switch, edit, hapus) SEBELUMNYA `Arrangement.spacedBy(4.dp)`
+ 1 `Spacer(weight(1f))` disisipkan di TENGAH -- efeknya 2 tombol reorder
numpuk rapat di ujung kiri, 3 kontrol lain (switch/edit/hapus) numpuk rapat
di ujung kanan, nyisain 1 celah kosong lebar PERSIS di tengah (baris terlihat
asimetris/berat sebelah, bukan proporsional -- lihat screenshot user, layar
"Kelola Rule"). Diganti `Arrangement.SpaceEvenly` tanpa Spacer manual --
jarak antar SEMUA 5 kontrol sekarang merata di lebar penuh baris.

File diubah (3): `Color.kt` (2 token alpha), `RuleCard.kt` (1 Arrangement),
`app/build.gradle.kts` (versi). Tidak ada file baru/dihapus, `FILE_MANIFEST.txt`
tidak berubah. `preflight_check.sh` 13/13 kategori lolos bersih. Confidence
Rating: **96%** (2 fix WCAG murni numerik/terverifikasi formula, 1 fix layout
straightforward Arrangement swap, TIDAK ada logika baru berisiko -- turun
dari 97%+ semata krn seperti biasa BELUM PERNAH lewat `./gradlew` asli/device
asli, sandbox tanpa Android SDK). User WAJIB verifikasi visual: (1) border
kartu/chip kelihatan jelas tapi tidak mengganggu, (2) baris kontrol RuleCard
di "Kelola Rule" sekarang seimbang kiri-kanan.

## v7.1.0 -- FITUR BARU: toggle tema (Deep Navy+Brass <-> Charcoal+Copper) di Pengaturan (2026-08-15)
User upload state repo terkini (`PromptVault-main.zip`, sudah v7.0.1 -- lompat
dari v7.0.0 Glassmorphism-Navy-Brass, jadi konteks kerja sesi ini BUKAN
lanjutan draft Neumorphism `drawBehind`+`setShadowLayer` yang sempat digarap
sesi sebelumnya & TIDAK PERNAH sempat di-deliver/push -- itu draft SEPENUHNYA
DITINGGALKAN, sesi lain sudah ambil arah berbeda [balik Glassmorphism] &
sudah di-push+CI-hotfix duluan). Minta lanjut sbg "toggle saklar tema custom".

**Klarifikasi (ditanya via pilihan, dijawab user)**: toggle SIMPEL ON/OFF
antara 2 preset TETAP -- BUKAN color picker bebas, BUKAN banyak preset.

**Preset ke-2 ("Charcoal + Copper") -- BARU dirancang sesi ini**, BUKAN
rekonstruksi Platinum/Ruby v6.0.0 lama (sudah dihapus total di v7.0.0, hex
persisnya tidak tercatat presisi di mana pun utk direkonstruksi dgn aman).
Root `#12100E` (charcoal HANGAT, H=30 -- sengaja beda arah hue dari Navy
H=225 spy 2 preset kerasa beda, bukan cuma gelap/terang yg sama), aksen
`#C97B4A` (Copper). WCAG dihitung manual (formula relative luminance W3C):
teks di atas Charcoal ~19:1 (AAA), teks gelap di atas Copper 5,80:1 (AA) --
LULUS di kedua pasangan, sama rigor-nya dgn preset default.

**Implementasi (BUKAN switch UI kosong -- pelajaran wajib dari Insiden
`ThemeMode` v2.16.0 yang dihapus krn togglenya tidak pernah benar-benar
mengubah apa pun)**:
- `SettingsRepository`: `useAltThemeFlow`/`getUseAltTheme`/`setUseAltTheme`
  (DataStore boolean, pola identik `intervalMinutesFlow` dkk).
- `MainViewModel`: `useAltTheme: StateFlow<Boolean>` + `setUseAltTheme()`,
  pola identik `scanConcurrency`/`setScanConcurrency`.
- `Color.kt`: token `Charcoal*`/`Copper*` baru (5 tingkat elevasi Charcoal
  dihitung HSL->RGB manual, pola sama persis Navy). Semantik Amber/Rust/Slate
  TIDAK berubah di preset ke-2 (konsisten prinsip v7.0.0: di luar scope
  toggle "warna dominan+aksen tombol").
- `Theme.kt`: `VaultDarkColorsDefault`/`VaultDarkColorsAlt` (2 `ColorScheme`
  struktur-identik, cuma token beda) + `PromptVaultTheme(useAltTheme: Boolean)`
  BENAR-BENAR `@Composable` yg memilih skema reaktif tiap recomposition --
  BUKAN parameter mati spt `ThemeMode` lama. `resolveBackgroundColor()` baru,
  1 sumber kebenaran warna bg dipakai bareng status/nav bar + Compose.
- `SettingsScreen.kt`: section "Tema" baru (`TactileSwitch` + label preset
  aktif), param `useAltTheme`/`onUseAltThemeChanged`.
- `MainActivity.kt` (protected asset, edit PARSIAL): `setContent` collect
  `viewModel.useAltTheme`, teruskan ke `PromptVaultTheme(useAltTheme=...)`.
  `SideEffect` BARU memanggil ulang `enableEdgeToEdge` pakai
  `resolveBackgroundColor(useAltTheme)` tiap state berubah -- TANPA ini,
  status/nav bar (disetel sekali di `onCreate` SEBELUM state DataStore
  termuat) bisa "nyangkut" di preset lama walau konten Compose sudah pindah.

File diubah (6): `SettingsRepository.kt`, `MainViewModel.kt`, `Color.kt`,
`Theme.kt`, `SettingsScreen.kt`, `MainActivity.kt` (parsial). Tidak ada file
baru/dihapus -- `FILE_MANIFEST.txt` TIDAK perlu berubah. `preflight_check.sh`
13/13 kategori lolos bersih (termasuk #13, kategori dari hotfix v7.0.1, jadi
KDoc panjang batch ini otomatis tervalidasi tidak mengulang bug yang sama).
**BELUM PERNAH lewat `./gradlew` asli / device asli.** User WAJIB
verifikasi: (1) toggle di Pengaturan benar-benar mengganti seluruh tampilan
app (bukan cuma 1 layar), (2) status/nav bar ikut berubah warna, (3) tidak
ada teks tak terbaca di preset manapun.

## v7.0.1 -- HOTFIX build CI gagal total: KDoc tertutup prematur di TactileTokens.kt (2026-08-15)
User upload log CI gagal (`build-failure-log-v7_0_0.zip`, `kspDebugKotlin FAILED`,
ratusan error "Expecting a top level declaration" mulai `TactileTokens.kt:10`).

**Root cause**: KDoc header v7.0.0 di `TactileTokens.kt` menulis
`(Neu*/Glass*)` -- substring `*/` DI TENGAH kalimat menutup block comment
`/** ... */` lebih awal dari yang dimaksud. Sisa isi KDoc (baris 10 s.d.
`*/` sebenarnya di baris 20) ke-parse compiler sbg KODE KOTLIN SUNGGUHAN,
bukan lagi komentar -> parser bingung total, berantai jadi ratusan error
"Expecting a top level declaration" di seluruh sisa file. Kelas bug ini
TIDAK kelihatan dari preflight kategori #1 (hitung kurung `{}()`) krn
jumlah kurung tetap seimbang -- comment-nesting bukan brace-nesting.

**Fix**: `(Neu*/Glass*)` -> `(Neu*, Glass*)` di `TactileTokens.kt` (1 baris,
makna tidak berubah). Preflight `scripts/preflight_check.sh` kategori #12
lama (baseColor gradient, sudah obsolete sejak `baseColor` dihapus v7.0.0)
dipensiunkan jadi no-op permanen; kategori #13 BARU ditambahkan: deteksi
`*/` yang diikuti langsung karakter bukan-spasi di baris yang sama (comment
penutup ASLI selalu diikuti akhir baris/spasi) -- kelas bug ini sekarang
KEPANTAU OTOMATIS ke depan, bukan cuma ditambal titik ini.

File diubah (2): `ui/theme/TactileTokens.kt`, `scripts/preflight_check.sh`
(kategori #12 dipensiunkan + #13 baru). `app/build.gradle.kts` (versi).

## v7.0.0 -- Neumorphism DIHAPUS TOTAL, kembali ke Glassmorphism Deep Navy + Brass (2026-08-15)
User: gaya visual Neumorphism ("shadow ganda offset-Box", riwayat Insiden
#3/#8/#9/#10) dinilai **"ultra buggy"** -- minta hapus total & kembali ke
Glassmorphism secara eksplisit, dengan 2 hex dipatok: `#0B132B` (Deep Navy
Blue, 60-70% latar dominan) & `#B5A642` (Brass, 10-30% aksen tombol utama).
Instruksi tegas: **"dilarang keras untuk ngide sendiri"** -- TIDAK ADA hue
baru ditambahkan di luar 2 hex ini.

**Perubahan arsitektur (Atomic Change, 13 file -- lihat Impact Report sesi
ini utk justifikasi melebihi batas 10 file/batch):**
- `Neumorphic.kt` **DIHAPUS**, digantikan `GlassPanel.kt` (primitif baru,
  jauh lebih sederhana): `Modifier.shadow` standar 1 lapis + border hairline
  + overlay highlight diagonal tipis, TANPA teknik shadow-caster offset-Box
  ganda. Ini menghilangkan 2 SUMBER BUG STRUKTURAL sekaligus (bukan cuma
  ditambal): (1) parameter `baseColor` yang harus "menyamar" dgn latar
  (root cause Insiden #9 & #10, gagal total di atas gradient) -- SUDAH TIDAK
  ADA lagi krn shadow standar valid di atas latar apapun; (2) `modifier`
  pemanggil yang harus dipasang di `Box` pembungkus terpisah dari `Surface`
  (root cause Insiden #8, `weight()` nyasar) -- SUDAH TIDAK ADA lagi krn
  `modifier` sekarang dipasang LANGSUNG di `Surface` (satu-satunya root
  composable primitif ini, tidak ada Box tambahan).
- `Color.kt`: palet direstrukturisasi total ke Deep Navy (`AmoledBackground`,
  nama token TIDAK diubah -- lihat di bawah) + Brass (`BrassAccent`, baru).
  `RubyGlow`/`PlatinumAccent`/`PlatinumTint` (blend gradient CTA v6.0.0)
  **DIHAPUS**. Token semantik lama (`AmberGlow`/`RustGlow`/`SlateGlow`) TIDAK
  diubah hex-nya -- di luar cakupan 2 constraint user ("latar dominan" +
  "aksen tombol utama"), dipertahankan apa adanya.
- `Theme.kt`: `primary` & `secondary` SEKARANG SAMA-SAMA `BrassAccent` (CTA
  tidak lagi blend 2 aksen). `SortedStamp` (pakai `colors.secondary`)
  otomatis jadi stempel Brass -- cocok tematik ("stempel kuningan"), bukan
  penambahan warna baru.
- `TactileTokens.kt`: token `Neu*` (elevasi+offset shadow ganda,
  `NeuPressedDarkAlpha`/`NeuPressedLightAlpha`) DIHAPUS, digantikan
  `Glass*` (1 nilai elevasi per komponen, bukan pasangan).
- `VaultCard.kt`, `GroupedListRow.kt`, `TactileSwitch.kt`,
  `SegmentedControl.kt`, `EmptyState.kt`, `VaultActionSheet.kt`,
  `HomeScreen.kt`: seluruh pemanggilan `NeumorphicSurface` diganti
  `GlassPanel`. Parameter `baseColor` di `VaultCard` **DIHAPUS** (0 call
  site pernah override, dikonfirmasi grep sebelum audit hapus) -- API lebih
  sederhana, kelas bug baseColor tidak mungkin terulang krn parameternya
  sendiri sudah tidak ada.
- CTA "Scan Sekarang" (`HomeScreen.kt`): gradient blend Ruby->Platinum
  (v6.0.0) **DIHAPUS TOTAL**, sekarang 1 warna solid Brass (`colors.primary`)
  sesuai instruksi eksplisit "aksen tombol utama" tunggal, bukan blend.
- `colors.xml`: `pv_amoled_background` diisi hex Deep Navy (nama TIDAK
  diubah -- `MainActivity.kt`, protected asset, jadi TIDAK PERLU disentuh
  sama sekali, status bar/nav bar/splash otomatis ikut Deep Navy tanpa edit
  manual). `pv_platinum_accent` -> `pv_brass_accent`.

**Keputusan interpretasi (dicatat supaya transparan, lihat PROJECT_STATE.md
untuk detail penuh)**: instruksi user membatasi 2 hal SAJA -- warna latar
dominan & warna aksen tombol utama. Warna semantik non-tombol-utama (error/
warning/menu Pengaturan) sengaja TIDAK disentuh krn di luar 2 constraint
itu & sudah ada sebelum instruksi ini (bukan penambahan baru).

## v2.24.4 -- FIX AKAR Insiden #9 (v2.24.3 TERBUKTI TIDAK CUKUP di device asli): hapus wash gradient, HomeScreen kembali latar solid (2026-08-15)
User kirim 3 screenshot device asli v2.24.3 (termasuk App Info yg konfirmasi
versi terpasang) + laporan tegas: fix v2.24.3 GAGAL -- "ekor shadow" masih
nongol & sekarang malah kentara HIJAU, "Neumorphism real" yg diminta belum
tercapai.

**Analisis ulang (Insiden #10)**: v2.24.3 mencoba `baseColor` =
`colors.surfaceVariant.copy(alpha=0.55f).compositeOver(colors.background)`
(estimasi warna gradient di titik y=0) -- PENDEKATAN INI SALAH SECARA
KONSEP, bukan cuma kurang presisi: `Brush.verticalGradient` DIAM di Box
terluar (fillMaxSize, tidak scroll), sedangkan `VaultCard`/CTA ada di dalam
`Column` yang verticalScroll DI ATAS Box itu -- posisi relatif kartu vs
gradient BERUBAH terus setiap discroll, jadi TIDAK ADA satu `baseColor`
statis yang bisa akurat di semua posisi. Warna hasil composite yg dipilih
(dekat titik teratas gradient, alpha 0.55 penuh) menyerap porsi besar
`colors.surfaceVariant` (`GlassSurfaceElevated`, `0xFF0D2622` -- HIJAU tua),
jadi bukannya menyamar makin baik, badan shadow-caster malah makin kentara
beda warna dari sekitarnya yang sebagian besar sudah meluruh ke
`AmoledBackground` (near-black). **Kesimpulan**: teknik shadow neumorphism
di `Neumorphic.kt` (badan shadow-caster diisi solid `baseColor` supaya
"menyatu" dgn latar) secara DESAIN cuma valid di atas latar SOLID SERAGAM --
bukan gradient apapun, presisi berapa pun perhitungannya.

**Fix (akar, bukan tambal lagi)**: wash gradient di `HomeScreen` (fitur lama
`UI-10`, ditambahkan SEBELUM redesign Neumorphism v5.0.0 ada, tujuannya
dulu murni mengatasi keluhan "monoton") **DIHAPUS TOTAL** -- latar
`HomeScreen` sekarang `colors.background` solid, IDENTIK dgn 12 layar lain
di app ini (yang semua sudah solid AmoledBackground sejak awal & TIDAK
PERNAH kena kelas bug ini). `VaultCard`/CTA Scan kembali pakai `baseColor`
DEFAULT (tidak perlu compositeOver/parameter tambahan lagi) -- kelas bug ini
sekarang TIDAK BISA terulang di layar ini sama sekali, bukan cuma diredam.
Variasi visual "anti-monoton" yang dulu jadi alasan wash gradient itu ada
SEKARANG sudah cukup terwakili oleh gradient CTA Platinum->Ruby + shadow
ganda timbul neumorphism itu sendiri -- SESUAI permintaan eksplisit user
"Neumorphism real dengan accent Platinum+Ruby nge-blend" (bukan flat +
tempelan wash gradient yang justru bentrok teknis dgn neumorphism-nya).

`VaultCard.kt` param `baseColor` (ditambah v2.24.3) TETAP disimpan (tidak
di-revert) -- tidak salah/berbahaya, cuma jadi tidak dipakai lagi di
`HomeScreen` saat ini, tetap berguna kalau suatu saat ada layar solid non-
default butuh baseColor custom.

File diubah (3): `ui/screens/HomeScreen.kt` (hapus gradient, hapus
`homeCardBaseColor`/2 pemanggilan baseColor, hapus import `compositeOver`
yg jadi tidak terpakai), `app/build.gradle.kts` (versi).
`scripts/preflight_check.sh` TIDAK diubah lagi -- kategori #12 (v2.24.3)
TETAP relevan sbg jaring pengaman ke depan (sekarang lolos trivial krn 0
layar bergradient tersisa, bukan krn kategorinya dihapus). Lolos bersih
12/12. **BELUM PERNAH lewat `./gradlew` asli / device asli.** User WAJIB
verifikasi ulang di HP: kartu stat & tombol Scan Sekarang BENAR-BENAR bersih
dari potongan persegi mengintip di kanan/bawah, di SEMUA posisi scroll
(bukan cuma posisi awal seperti pengecekan v2.24.3 kemarin).

## v2.24.3 -- FIX bug visual nyata (screenshot user): "kartu hantu" mengintip di HomeScreen (2026-08-15)
User kirim 2 screenshot HP asli v2.24.2 + instruksi "fokus perbaiki kerusakan
asimetris & cacat ulah sesi lain" -- diaudit langsung dari gejala visual
kedua screenshot (bukan tebakan), BUKAN melanjutkan technical debt list sesi
sebelumnya (instruksi eksplisit: lupakan progres sebelumnya).

**Bug (Insiden #9)**: kartu statistik "Rule aktif/Auto-scan" & tombol "Scan
Sekarang" di `HomeScreen` sama-sama menampakkan potongan persegi "hantu" di
sisi kanan(-bawah), tidak simetris dgn sisi kiri. Root cause: keduanya lewat
`NeumorphicSurface` (lihat `Neumorphic.kt`) yang butuh `baseColor` = warna
LATAR SESUNGGUHNYA supaya badan shadow-caster-nya (persegi solid yg digeser
`shadowOffset` ke kanan-bawah) menyatu tak terlihat dgn sekitarnya -- kedua
pemanggil ini diam-diam pakai default `AmoledBackground`, padahal `HomeScreen`
(SATU-SATUNYA layar di app ini berlatar gradient, `Brush.verticalGradient`
`colors.surfaceVariant` 55% alpha -> `colors.background`, ditambahkan sejak
fix UI-10) TIDAK berlatar solid AmoledBackground di area itu -- badan
shadow-caster jadi nongol sbg persegi salah warna, gejala visual "kartu
hantu" mengintip persis sisi geser shadow (kanan-bawah = asimetris, bukan
simetris di semua sisi seperti seharusnya cuma shadow tipis biasa). TIDAK
terjadi di 12 pemanggil `VaultCard` lain (semua berlatar solid, tidak kena
kelas bug ini).

**Fix**: `VaultCard` sekarang menerima parameter `baseColor` opsional
(default TETAP `AmoledBackground`, 0 perubahan di 12 call site lain).
`HomeScreen` menghitung warna latar EFEKTIF di titik gradient teratas
(`colors.surfaceVariant.copy(alpha=0.55f).compositeOver(colors.background)`,
pakai `Color.compositeOver()` bawaan Compose, bukan pendekatan manual) lalu
mengoper itu ke `VaultCard` (kartu stat) & `NeumorphicSurface` CTA (tombol
Scan Sekarang) -- 2 satu-satunya pemanggil di layar bergradient itu. Tidak
sempurna 100% di semua posisi scroll (background gradient diam, konten
scroll di atasnya), tapi menghilangkan artefak di posisi normal/tanpa-scroll
(persis kondisi screenshot user) & jauh lebih dekat drpd default polos.

**Preflight ditambah kategori #12** (`scripts/preflight_check.sh`): tiap
file layar dgn `Brush.*Gradient` di latar, cek ADA pemanggilan
`baseColor` di file yg sama -- heuristik per-file (bukan presisi per-baris),
supaya kelas bug ini (baseColor default meleset dari latar non-solid)
kepantau otomatis di masa depan, bukan cuma titik ini.

**Ditinjau & DIBIARKAN (bukan bug)**: screenshot 1 (Kelola Rule) menampilkan
FAB "+" menumpuk ikon hapus kartu rule #3 dari 6 -- ini perilaku FAB
mengambang standar Android SAAT BELUM di-scroll penuh (kartu TERAKHIR sudah
diberi `contentPadding(bottom=88dp)` sejak v2.24.0 #UI-20 supaya tetap bisa
di-tap penuh setelah discroll -- itu fix yg relevan, sudah ada). Tidak ada
kode yang diubah utk gejala ini -- bukan regresi, bukan kelas bug yang sama
dgn Insiden #9.

File diubah (4): `ui/components/VaultCard.kt` (param `baseColor`),
`ui/screens/HomeScreen.kt` (hitung & pasang `homeCardBaseColor`),
`scripts/preflight_check.sh` (kategori #12 baru), `app/build.gradle.kts`
(versi). `scripts/preflight_check.sh` lolos bersih 12/12. **BELUM PERNAH
lewat `./gradlew` asli / device asli.** User WAJIB verifikasi di HP: kartu
stat & tombol Scan Sekarang di layar utama tidak lagi ada potongan persegi
mengintip di sisi kanan/bawah.

## v2.24.2 -- FIX BUG NYATA (laporan user + screenshot): tab "Undo Pemindahan" hilang, "Log" melebar + kotak kosong raksasa di Riwayat Aktivitas (2026-08-15)

User kirim 2 screenshot HP asli v2.24.1 (dibandingkan ke screenshot v2.20.3
sebagai referensi struktur lama): layar "Riwayat Aktivitas" -- segmented
control cuma menampilkan pil "Log" MELEBAR SELEBAR LAYAR, tab "Undo
Pemindahan" hilang total, DAN ada kotak hijau gelap kosong raksasa di
bawahnya sebelum daftar log mulai muncul.

**Root cause (`ui/components/Neumorphic.kt`, `NeumorphicSurface`)**:
`SegmentedControl.kt` memanggil `NeumorphicSurface(modifier =
Modifier.weight(1f), ...)` untuk segment yang SEDANG TERPILIH (di dalam
`Row` tab Log/Undo). `NeumorphicSurface` SEBELUMNYA memasang `modifier`
parameter ini ke `Surface` KONTEN yang letaknya beberapa lapis `Box` DI
DALAM, bukan ke `Box` TERLUAR yang benar-benar jadi anak langsung `Row`
pemanggil. `RowScope.weight()` adalah `ParentDataModifier` -- HANYA
terbaca oleh `Row` kalau nempel di modifier chain anak LANGSUNG-nya. Karena
`weight()` di sini nyasar ke `Surface` (bukan `Box` terluar), `Row` sama
sekali TIDAK menganggap segment itu "punya weight" -- diperlakukan sebagai
child tak-berbobot yang lebar internalnya (lewat `Text(Modifier
.fillMaxWidth())` di dalam) malah mengambil SELURUH lebar `Row` yang
tersedia, menyisakan NOL ruang untuk segment "Undo Pemindahan" (yang
weight-nya justru valid tapi kehabisan sisa ruang) -- match PERSIS gejala
di screenshot (satu pil melebar penuh, satunya lenyap).

**Ini KELAS BUG BARU yang belum pernah tercatat di project ini** -- mirip
semangatnya dengan Insiden #3 lama (modifier di lapisan wrapper yang salah
menyebabkan ukuran kacau), tapi soal `ParentDataModifier`/`weight()`,
bukan soal `fillMaxSize()`. Dicatat sebagai **Insiden #8** di
`PROJECT_STATE.md`.

**Fix**: `modifier` parameter sekarang dipasang LANGSUNG di `Box` terluar
`NeumorphicSurface` (root komposabel sesuai konvensi resmi Compose), bukan
lagi di `Surface` konten. `Surface` konten SENGAJA TETAP bukan
`matchParentSize()` (beda dari shadow-caster) -- ia anak `Box` biasa yang
mewarisi constraints yang sama, supaya kasus umum (`modifier` cuma
mengunci lebar, mis. `fillMaxWidth()`/`weight()`, tanpa tinggi eksplisit)
`Box` TETAP wrap-content tinggi mengikuti `Surface` persis seperti
sebelumnya -- **0 perubahan visual utk 6 pemanggil lain** (`VaultCard`,
`GroupedListRow`, `TactileSwitch` x2, `EmptyState`, `VaultActionSheet`,
CTA `HomeScreen`), semua sudah pakai modifier ukuran biasa (size/
fillMaxWidth/padding/offset/scale, bukan `weight()`) -- diverifikasi
manual satu-satu (lihat grep cross-check di bawah) sebelum ZIP dipaket.

**Verifikasi sebelum paket**: `grep -rn "\.weight("` di seluruh `ui/` --
HANYA 1 titik di seluruh codebase yang mengoper `weight()` sebagai
`modifier` PARAMETER ke dalam `NeumorphicSurface` (persis titik bug ini,
`SegmentedControl.kt` segment terpilih); semua pemakaian `weight()`
lainnya (`GroupedListRow`, `RuleCard` Spacer, `ActivityLogScreen` x2,
`AddEditRuleScreen` x2, `DiagnosticsScreen`, `OnboardingScreen`) dipasang
LANGSUNG ke elemen native (`Row`/`Column`/`Spacer`), tidak lewat wrapper
apa pun -- tidak kena kelas bug yang sama. `scripts/preflight_check.sh`
lolos bersih 11/11.

File diubah (2): `ui/components/Neumorphic.kt` (fix inti + javadoc
diperbarui), `app/build.gradle.kts` (versi).

**BELUM PERNAH lewat `./gradlew` asli / device asli.** User WAJIB
verifikasi di HP: buka "Riwayat Aktivitas", pastikan pil "Log" dan "Undo
Pemindahan" tampil BERDAMPINGAN (bukan satu melebar penuh), tidak ada
kotak kosong di bawahnya, dan kedua tab tetap bisa di-tap normal. Kalau
masih ada gejala serupa (elemen melebar tak wajar / hilang) di komponen
LAIN yang juga pakai `NeumorphicSurface` + `weight()` di masa depan,
kemungkinan pola bug yang sama -- cek dulu `modifier` param-nya dipasang
di `Box` terluar, bukan lapisan dalam.

## v2.24.1 -- COMPILE-FIX: `"--"` di komentar `colors.xml` + rapikan urutan seluruh dokumentasi (2026-08-15)

User upload `build-failure-log-v2_24_0.zip`. `:app:mergeDebugResources FAILED`
-- `SAXParseException: The string "--" is not permitted within comments`,
`colors.xml:11`. Root cause: komentar riwayat re-palette token `pv_platinum_
accent` (v6.0.0) memakai `--` sebagai pemisah kalimat di badan `<!-- -->` --
PERSIS kelas bug yang sama dengan Insiden `v2.6.0` (2026-08-05,
`AndroidManifest.xml`) yang sudah didokumentasikan sebagai pelajaran
permanen di `PROJECT_STATE.md`, tapi terulang lagi di file `.xml` lain.

**Fix**: ganti `--` jadi koma di komentar `colors.xml`, tidak ada perubahan
logika/warna. Scan ulang SEMUA `res/**/*.xml` + `AndroidManifest.xml` pakai
`xml.dom.minidom.parse` (kategori #10 `preflight_check.sh`) -- 0 pelanggaran
lain ditemukan.

**Dokumentasi dirapikan (permintaan eksplisit user)**: `CHANGELOG.md` dan
`PROJECT_STATE.md` diaudit ulang urutannya -- beberapa entri lama ternyata
tidak strictly newest-first (mis. `v2.11.x`/`v2.9.x` di `CHANGELOG.md`
sempat ke-append di bawah entri `v2.1.x` yang lebih lama; entri Insiden
`v2.24.0` di `PROJECT_STATE.md` sempat nyangkut di baris PALING BAWAH file
alih-alih jadi status teratas). Semua entri diurutkan ulang murni
berdasarkan versi/tanggal (descending), TIDAK ADA teks/riwayat yang dihapus
atau ditulis ulang isinya -- hanya reposisi. `README.md` (versi di judul
sempat basi, "v2.1.4") disamakan ke `versionName` aktual.

File diubah (3): `app/src/main/res/values/colors.xml` (fix bug), `app/
build.gradle.kts` (versi), `README.md` (sinkron versi judul). Reorder murni
(0 perubahan isi kalimat) di `CHANGELOG.md` & `PROJECT_STATE.md`.

**Belum diverifikasi CI** -- fix ini murni syntax XML (well-formedness
sudah divalidasi lokal via parser), risiko regresi sangat rendah, tapi tetap
WAJIB dicek build hijau di Actions sebelum dianggap final.

## v2.24.0 -- Debug + polish: fix bug FAB nutup aksi kartu, re-palette Platinum+Ruby (2026-08-15)
User kirim 3 screenshot: (1) riwayat aktivitas normal, (2) layar "Kelola
Rule" -- tombol "+" (FAB tambah rule) MENUTUPI ikon Hapus di kartu rule
terakhir ("FileManager project"), (3) Home normal. Diminta debug bug UI +
redesign palet jadi "Platinum + Ruby blend" premium, "anti gagal".

- **Bug nyata #UI-20 (`RuleListScreen.kt`)**: `LazyColumn` daftar rule TIDAK
  punya `contentPadding` bawah -- `Scaffold` M3 TIDAK otomatis menghindarkan
  `floatingActionButton` dari konten (FAB by design melayang DI ATAS,
  content harus kasih padding sendiri). Akibatnya kartu rule terakhir
  (khususnya tombol Edit/Hapus) ketutup fisik & optik oleh FAB "+" --
  PERSIS match screenshot #2 user. Fix: `contentPadding = PaddingValues
  (bottom = 88.dp)` (56dp tinggi FAB M3 + margin aman).
- **Bug laten #UI-21 (`Color.kt`, ditemukan saat audit warna sebelum
  re-palette)**: token lama `StampGlow` (`#FF6E52`, badge sukses) vs
  `RustGlow` (`#FF6B5C`, error) HAMPIR IDENTIK hex-nya -- 2 makna semantik
  beda (sukses vs error) nyaris tak terbedakan mata. Tertutup otomatis oleh
  re-palette di bawah (Ruby baru digeser jauh ke hue crimson).
- **Re-palette v6.0.0 (`Color.kt`, `Theme.kt`)**: "Transformative Teal" ->
  "Platinum + Ruby" (permintaan eksplisit). `TealAccent*` -> `PlatinumAccent*`
  (primary, silver-platinum dingin `#DCE2E9`), `StampGlow*` -> `RubyGlow*`
  (secondary, crimson jenuh `#E23A55`). `AmberGlow`/`RustGlow`/`SlateGlow`
  TIDAK diubah nilainya (sudah cukup beda hue). `onSecondary` sekarang
  `RubyOn` baru (terang) -- BUKAN reuse `PlatinumAccentOn` (gelap) seperti
  pola lama, krn Ruby cukup jenuh/gelap-value shg teks terang kontrasnya
  lebih baik (a11y).
- **CTA "Scan Sekarang" (`HomeScreen.kt`)**: gradient diganti dari (Stamp ->
  Amber) jadi (Ruby -> Platinum) dgn `colorStops` TIDAK merata (0f/0.65f/1f)
  -- 65% area tengah (tempat label teks) tetap solid Ruby demi kontras teks
  aman, 35% sisi kanan "meleleh" ke Platinum terang utk kesan blend premium
  nyata (bukan cuma 2 warna solid berdampingan).
- **`colors.xml`**: `pv_teal_accent` -> `pv_platinum_accent` (`#DCE2E9`) --
  disamakan walau saat ini tidak direferensikan XML lain, supaya tidak jadi
  sisa hex basi.
- Verifikasi sebelum ZIP: `grep -rn "TealAccent\|StampGlow\|TealTint"` di
  seluruh `app/src/main/java` & `res` -- 0 referensi kode aktif tersisa
  (hanya komentar historis penjelas rename). `grep -rn "0xFF"` di seluruh
  `ui/` di luar `Color.kt` -- 0 hasil (tidak ada hex hardcode lain yang
  perlu ikut diubah, semua komponen sudah theme-aware sejak lama).
- File diubah (6): `ui/theme/Color.kt`, `ui/theme/Theme.kt`,
  `ui/screens/HomeScreen.kt`, `ui/screens/RuleListScreen.kt`,
  `ui/components/VaultCard.kt` (komentar saja), `app/build.gradle.kts`
  (versi) + `res/values/colors.xml`. `AndroidManifest.xml`/`MainActivity.kt`
  (Protected Assets) **TIDAK disentuh** -- keduanya cuma referensi
  `AmoledBackground` yang nilainya tidak berubah.
- **Belum diverifikasi**: build CI + tampilan nyata di device (Termux tidak
  attach ke compiler Android/preview Compose) -- kontras Ruby/teks & efek
  blend CTA perlu dicek visual oleh user pasca-install.

## v2.23.0 -- Fix 9 temuan P2 dari audit statis UI v2.21.1 (batch 2/2, PENUTUP audit) (2026-08-15)
Lanjutan v2.22.0 (P1). Audit ulang ke kode aktual dulu: 2 dari 9 item P2
ternyata SUDAH tertutup co-located di batch P1 (#UI-14, #UI-16), dan #UI-15
sudah tergabung eksekusinya dengan #UI-08. 6 item sisanya dieksekusi di sini.

- **#UI-11 (`SettingsScreen.kt`)**: `friendlySafFolderLabel()` sebelumnya
  cuma ambil bagian setelah ':' TERAKHIR di seluruh string URI -- root/
  provider (mis. "primary" vs id kartu SD) hilang dari label, 2 folder beda
  storage dgn path akhir sama tampil identik/ambigu. Fix: ambil segmen
  setelah "/tree/" dulu, tampilkan `path (root)` -- root & path relatif
  sama-sama terlihat.
- **#UI-12 (`SettingsScreen.kt`)**: tombol "Salin JSON" + Snackbar
  konfirmasi ditambah di kartu Export (field read-only preview tetap ada).
  Pola identik "Salin Log" `ActivityLogScreen.kt` (`ClipboardManager` +
  `AnnotatedString`, Insiden #6).
- **#UI-13 (`RuleRepository.kt`, `MainViewModel.kt`, `SettingsScreen.kt`)**:
  `RuleRepository.importFromJson()` return `Int` -> data class
  `ImportOutcome(parseSuccess: Boolean, importedCount: Int)` -- sebelumnya
  "0 rule diimpor" ambigu (parse gagal total vs JSON valid tapi array
  kosong). `MainViewModel.importRulesJson()` callback jadi `(Boolean, Int)
  -> Unit` (pass-through murni). `SettingsScreen` dapat sealed private
  `ImportResultUiState` (Success/Warning/Error) dgn warna beda
  (primary/tertiary/error). `MainActivity.kt` (Protected Asset) **TIDAK
  disentuh** -- lambda wiring `{ text, cb -> viewModel.importRulesJson(text,
  cb) }` type-infer otomatis cocok di kedua sisi, diverifikasi via grep
  cross-reference semua caller sebelum diklaim aman.
- **#UI-14, #UI-16**: sudah tertutup di v2.22.0 (co-located dgn batch P1,
  lihat entri di bawah) -- tidak ada perubahan lagi di sini.
- **#UI-15**: sudah tertutup di v2.22.0 (digabung eksekusinya dgn #UI-08 di
  `DiagnosticsScreen.kt`) -- tidak ada perubahan lagi di sini.
- **#UI-17 (audit, `HomeScreen.kt`/`GroupedListRow.kt`/`ManifestRow()`)**:
  diaudit manual ulang sesuai catatan audit sendiri ("prioritas P2 hanya
  bila TalkBack tidak dapat konteks cukup"). Semua icon `contentDescription
  = null` di 3 lokasi itu decoratif, bersebelahan langsung dgn `Text` yang
  membawa makna sama, atau chevron affordance yang redundan dgn state
  clickable Row. **TIDAK ada gap nyata -- nol perubahan kode untuk item
  ini**, ditutup sbg "diverifikasi", bukan "diasumsikan aman".
- **#UI-18 (`SegmentedControl.kt`)**: `selectedIndex` di-`coerceIn(0,
  options.lastIndex)` sebelum dibandingkan per-segment -- sebelumnya index
  di luar range = tidak ada segment yang terlihat terpilih (hardening,
  belum ada laporan bug aktif).
- **#UI-19 (`SegmentedControl.kt`)**: audit ulang menemukan gap NYATA (bukan
  cuma beda gaya) -- segment TIDAK terpilih sebelumnya nol feedback tekan
  (`indication = null`, tanpa scale), beda dgn segment terpilih yang
  otomatis dapat ripple bawaan `NeumorphicSurface(onClick=...)`. Fix: reuse
  `pressScale()` (sudah ada di `PressScale.kt`) di segment tidak-terpilih --
  scale dipilih (bukan ripple) supaya konsisten dgn keluarga kontrol
  neumorphic lain (CTA Home, TactileSwitch). Keputusan eksplisit: 2 keluarga
  feedback (ripple utk row list flat, scale utk kontrol neumorphic)
  DIPERTAHANKAN sbg desain sengaja, bukan diseragamkan paksa jadi 1 pola.
- File diubah (5): `data/RuleRepository.kt`, `ui/MainViewModel.kt`,
  `ui/screens/SettingsScreen.kt`, `ui/components/SegmentedControl.kt`,
  `app/build.gradle.kts` (versi). `scripts/preflight_check.sh` lolos bersih
  11/11. 1 typo ketangkap sendiri sebelum ZIP dipaket (parameter type
  `onImportRequested` di signature `SettingsScreen` sempat telat diupdate
  dari `(Int)->Unit`, ketahuan via grep cross-reference semua caller/callee
  terkait import, bukan lolos ke user) + 1 unused import (`IconButton`)
  dibersihkan. **BELUM PERNAH lewat `./gradlew` asli.**
- versionCode 71->72, versionName 2.22.0->2.23.0.
- **STATUS: audit UI v2.21.1 (19 temuan: 10 P1 + 9 P2) SEKARANG TERTUTUP
  SEMUA** antara v2.22.0 dan v2.23.0 ini.

## v2.22.0 -- Fix 10 temuan P1 dari audit statis UI v2.21.1 (batch 1/2, semua P1) (2026-08-15)
User upload `PromptVault_v2_21_1_UI_Audit.txt` (audit statis UI eksternal,
10 temuan P1 + 9 P2, 0 P0). Batch ini menuntaskan SEMUA 10 P1 (P2 menyusul
batch terpisah sesuai catatan audit "sebaiknya masuk batch berikutnya").

- **#UI-01 (HomeScreen.kt)**: Column body Home sekarang `verticalScroll` --
  sebelumnya `fillMaxSize()` tanpa scroll berisiko menu bawah terdorong
  keluar viewport di layar pendek/landscape/font scale besar.
- **#UI-02 (OnboardingScreen.kt)**: area konten step (`ProgressDots` +
  ikon+teks) dipisah dari area tombol lewat `Modifier.weight(1f, fill =
  false).verticalScroll(...)` -- tombol tetap di area aman bawah, konten
  scroll kalau diperlukan.
- **#UI-03 (RuleCard.kt)**: redesign 2-baris -- metadata (nama folder/
  pattern/exclude/warning) di baris atas dgn `maxLines`+`TextOverflow.
  Ellipsis` terencana, kontrol aksi (reorder/switch/edit/delete) di baris
  bawah, masing-masing `sizeIn(minWidth/minHeight = 48.dp)`. Sebelumnya
  semua kontrol dipaksa dalam 1 Row sempit.
- **#UI-04 (TactileSwitch.kt)**: hitbox `toggleable` dipindah ke `Box`
  pembungkus `sizeIn(minWidth/minHeight = 48.dp)`, track visual TETAP
  46x26dp (tampilan tidak berubah) di-center di dalamnya -- sebelumnya
  toggleable dipasang langsung di track 46x26dp, area sentuh lebih kecil
  dari target nyaman.
- **#UI-05 (GroupedListRow.kt)**: `selectable(..., indication = null)`
  diganti `clickable(indication = LocalIndication.current, ...)` -- row
  sekarang punya ripple/pressed state, sebelumnya tap tidak memberi sinyal
  visual sama sekali.
- **#UI-06 & #UI-07 (OnboardingScreen.kt)**: teks step "Buat rule" sekarang
  eksplisit menyebut default Downloads/PromptVault/ DAN opsi folder tujuan
  kustom SAF (sebelumnya cuma menyebut Downloads/PromptVault/, membentuk
  ekspektasi salah pasca fitur SAF diperluas). Teks step "Izin penyimpanan"
  diganti jadi generik ("izin penyimpanan yang sesuai versi Android kamu"),
  sebelumnya klaim "izin akses semua file" tidak akurat untuk semua API yang
  didukung (minSdk 26 dgn cabang izin API lama).
- **#UI-08 & #UI-15 (DiagnosticsScreen.kt)**: entry crash log dibungkus
  `Row` `sizeIn(minHeight = 48.dp)` + `clickable(indication = LocalIndication.
  current, ...)` + ikon chevron sbg affordance -- sebelumnya `clickable`
  langsung di `Text` tanpa indication & tanpa touch target eksplisit.
- **#UI-09 (SkippedFilesScreen.kt)**: parameter baru `hasScannedBefore:
  Boolean` (diisi caller dari `lastScanSummary != null` di `MainActivity.
  kt`) -- empty state sekarang beda pesan untuk "belum pernah scan" vs
  "sudah scan, 0 skipped", sebelumnya digabung jadi 1 pesan ambigu.
- **#UI-10 (HomeScreen.kt)**: `Brush.verticalGradient(..., endY = 900f)`
  hardcode pixel absolut dihapus, dibiarkan default (`Float.
  POSITIVE_INFINITY`, resolve otomatis ke tinggi area gambar sesungguhnya
  saat draw) -- sebelumnya distribusi gradient tidak proporsional lintas
  device/densitas berbeda.
- **Sekalian (P2 ringan, co-located, tidak menambah file)**: #UI-14
  (`RuleCard.kt`, `rule.folderName.uppercase()` dihapus, casing asli
  dipertahankan) & #UI-16 (`HomeScreen.kt` `ManifestRow`, alignment
  berbasis whitespace string diganti `Row`+`Spacer` eksplisit).

File diubah (8): `ui/screens/{HomeScreen,OnboardingScreen,
DiagnosticsScreen,SkippedFilesScreen}.kt`, `ui/components/{RuleCard,
TactileSwitch,GroupedListRow}.kt`, `MainActivity.kt` (Protected Asset, edit
parsial -- 1 titik: teruskan `hasScannedBefore` ke `SkippedFilesScreen`),
`app/build.gradle.kts` (versi). `scripts/preflight_check.sh` lolos bersih
11/11 (1 iterasi fix: `import androidx.compose.foundation.layout.weight`
sempat ditambahkan salah di 3 file -- `weight()` itu member extension
`RowScope`/`ColumnScope`, BUKAN top-level function, tidak butuh import
eksplisit di dalam lambda `Row{}`/`Column{}` -- persis kelas bug yang sama
dgn insiden `animateItemPlacement` v2.3.7 lama; dikoreksi sebelum ZIP
di-package, bukan lolos ke user). **BELUM PERNAH lewat `./gradlew` asli.**
Sisa 9 temuan P2 dari audit (copy JSON export, status import lebih
eksplisit, dll) BELUM dieksekusi di batch ini -- kandidat batch berikutnya.

## v2.21.1 -- Merge 3-way: redesign Neumorphism (cabang v2.21.0) + fix teknis (cabang v2.20.3), TANPA regresi (2026-08-14)
User minta merge hasil & dokumentasi dari paket `v2_21_0` ke `v2_20_3` tanpa
regresi. Root cause: kedua paket ZIP adalah 2 cabang independen yang sama-sama
lanjut dari v2.20.1 (versionCode 67) tapi divergen --
`v2_21_0` (versionCode 68) lompat langsung ke redesign Neumorphism TANPA
melewati v2.20.2/v2.20.3, sedangkan `v2_20_3` (versionCode 69) berisi 2 fix
teknis (`SCAN_CONCURRENCY` configurable + migrasi legacy DataStore + fix
import `decodeFromString`) tapi TIDAK punya redesign Neumorphism.

**Verifikasi sebelum merge** (`diff -rq` penuh + grep silang): dipastikan 9
file redesign Neumorphism (`VaultCard`, `GroupedListRow`, `TactileSwitch`,
`VaultActionSheet`, `EmptyState`, `SegmentedControl`, `HomeScreen`, `Color.kt`,
`TactileTokens.kt`) + 1 file baru (`Neumorphic.kt`) MURNI perubahan visual --
tidak menyentuh/menghapus apa pun yang berkaitan dengan `SCAN_CONCURRENCY`
atau `LegacyDataMigration`. Token lama `TactileTokens.Elevation{Card,Cta,
CtaPressed,Icon,Thumb}` DIHAPUS & diganti `Neu*` di batch Neumorphism --
dicek tidak ada file lain (`SettingsScreen.kt`, dll) yang masih memakai nama
token lama sebelum merge (aman, tidak ada dangling reference).

**Strategi merge**: base diambil dari `v2_20_3` (punya seluruh fix teknis
terbaru), lalu 10 file redesign Neumorphism di atas di-copy utuh dari
`v2_21_0` menimpa versi lama. 9 file lain yang tadinya SAMA-SAMA berubah di
kedua cabang (`PromptVaultApp.kt`, `RuleRepository.kt`,
`SettingsRepository.kt`, `MainViewModel.kt`, `MainActivity.kt`,
`FileSorter.kt`, `SettingsScreen.kt`, `scripts/preflight_check.sh`,
`app/build.gradle.kts`) TETAP pakai versi `v2_20_3` (base) karena
`v2_21_0` untuk file-file itu justru versi LEBIH LAMA (pre-2.20.2) --
mengambilnya akan jadi regresi (hilang `LegacyDataMigration`, hilang
`SCAN_CONCURRENCY` configurable, hilang import `decodeFromString`).

File diubah (10, semua neumorphism, dari cabang `v2_21_0`):
`ui/components/{VaultCard,GroupedListRow,TactileSwitch,VaultActionSheet,
EmptyState,SegmentedControl,Neumorphic(baru)}.kt`, `ui/screens/HomeScreen.kt`,
`ui/theme/{Color,TactileTokens}.kt`. File dipertahankan dari `v2_20_3` (9,
supaya nol regresi): `PromptVaultApp.kt`, `data/{RuleRepository,
SettingsRepository,LegacyDataMigration}.kt`, `ui/MainViewModel.kt`,
`MainActivity.kt`, `util/FileSorter.kt`, `ui/screens/SettingsScreen.kt`,
`scripts/preflight_check.sh`. `scripts/preflight_check.sh` lolos bersih
(11/11) setelah merge. **BELUM PERNAH lewat `./gradlew` asli** -- WAJIB
verifikasi CI + smoke test manual (redesign Neumorphism + migrasi legacy +
scan concurrency setting) di HP asli sebelum rilis produksi.

versionCode 69->70, versionName 2.20.3->2.21.1 (2.21.x krn base fitur
Neumorphism v2.21.0 + patch merge; bukan 2.20.4 krn perubahan visual besar,
bukan cuma technical debt).

## v2.20.3 -- FIX bug compile laten nyata: `RuleRepository.kt` decodeFromString tanpa import (2026-08-14)
Eksekusi item yang sebelumnya dicatat sbg "Observasi TIDAK dieksekusi" di
v2.20.2 -- user minta lanjutkan penyempurnaan bertahap (trigger valid sesuai
catatan lama: instruksi eksplisit lanjut, bukan tebakan proaktif).

**Bug**: `RuleRepository.kt` memanggil `json.decodeFromString<List<Rule>>(...)`
(2 titik: `rulesFlow` & `importFromJson`) tapi cuma mengimpor
`kotlinx.serialization.encodeToString` & `kotlinx.serialization.json.Json` --
`decodeFromString<T>()` reified generic BUTUH import eksplisit terpisah
(`kotlinx.serialization.decodeFromString`), tidak otomatis ikut dari import
`Json`. Berpotensi `Unresolved reference` di compiler asli -- belum pernah
ketahuan krn project ini belum pernah lewat `./gradlew` asli.

**Fix**: tambah 1 baris import di `RuleRepository.kt`. Tidak ada perubahan
logika lain.

**Preflight ditambah kategori #11** (`scripts/preflight_check.sh`): grep semua
file yang pakai `.decodeFromString<` lalu pastikan pasangan importnya ada --
supaya kelas bug ini (generic reified tanpa import) tidak lolos lagi ke kode
manapun di masa depan, bukan cuma fix titik ini.

File diubah (2): `data/RuleRepository.kt` (1 baris import),
`scripts/preflight_check.sh` (kategori #11 baru), `app/build.gradle.kts`
(versi). `scripts/preflight_check.sh` lolos bersih (11/11). **BELUM PERNAH
lewat `./gradlew` asli.** Risiko regresi: sangat rendah (murni tambah import,
tidak ada logika disentuh).

## v2.20.2 -- Eksekusi 2 technical debt tercatat: SCAN_CONCURRENCY configurable + migrasi best-effort DataStore lama (2026-08-13)
User minta lanjutkan 2 item pending spesifik (bukan testing), atas instruksi
eksplisit "kerjakan tanpa regresi".

**1. `SCAN_CONCURRENCY` configurable** (`SettingsRepository.kt`,
`FileSorter.kt`, `SettingsScreen.kt`, `MainViewModel.kt`, `MainActivity.kt`):
konstanta hardcode `6` (v2.4.0, "asumsi teknis AI belum divalidasi
profiling") sekarang bisa diatur dari kartu baru "Kecepatan Scan (Lanjutan)"
di Pengaturan, pilihan `[2, 4, 6, 8, 12]`. Default TETAP 6 -- nol dampak
untuk siapa pun yang tidak membuka setting ini. Pola FilterChip meniru
persis interval auto-scan yang sudah ada, rentang 2..12 dipilih berdasar
alasan teknis (di bawah 2 nyaris menghilangkan manfaat paralelisme; di atas
12 berisiko terlalu banyak file handle bersamaan di HP kelas bawah), bukan
data profiling baru (memang belum ada, tidak diklaim ada).

**2. Migrasi best-effort DataStore lama -> Room** (`LegacyDataMigration.kt`,
baru; dipanggil sekali dari `PromptVaultApp.onCreate()`): item ini SEBELUMNYA
sengaja tidak dieksekusi karena berisiko jadi "migrasi buta" (lihat catatan
lama di PROJECT_STATE.md). Setelah diperiksa ulang: `ActivityLogEntry`/
`MoveHistoryEntry` (domain model) sudah `@Serializable` sejak awal dengan
bentuk field IDENTIK ke entity Room sekarang -- jadi BENTUK JSON kemungkinan
besar benar. Yang TIDAK bisa diverifikasi: nama key literal DataStore era
pre-v2.2.0 (kode lamanya sudah terhapus total sejak migrasi Room, snapshot
project ini juga tanpa riwayat git). Key yang dipakai (`"activity_log_json"`,
`"move_history_json"`) adalah INFERENSI dari konvensi penamaan konsisten
project ini (pola `{noun}_json`, lihat `RuleRepository` -- `"rules_json"`),
BUKAN nilai terkonfirmasi. **Didesain aman walau tebakan key salah**: kalau
key tidak ketemu/JSON tidak valid, hasilnya nol baris termigrasi (no-op),
persis situasi status quo sejak v2.2.0 -- BUKAN crash atau data korup.
Guard flag di DataStore memastikan proses ini jalan sekali seumur install,
di-set `true` di blok `finally` APAPUN hasilnya (termasuk gagal) supaya
tidak retry-loop tiap app dibuka kalau data memang tidak kompatibel.
Dibungkus try-catch total (fail-safe, non-kritis).

**Observasi TIDAK dieksekusi (di luar scope 2 item ini)**: `RuleRepository.kt`
memanggil `json.decodeFromString<List<Rule>>(...)` tapi hanya mengimpor
`kotlinx.serialization.encodeToString`/`Json`, TANPA impor
`kotlinx.serialization.decodeFromString` -- fungsi generic reified itu
biasanya butuh impor eksplisit itu utk resolve. Berpotensi compile error
laten yang belum pernah ketahuan karena project ini belum pernah lewat
`./gradlew` asli di sandbox manapun. TIDAK diperbaiki di batch ini (di luar
2 item yang diminta) -- dicatat di sini + PROJECT_STATE.md supaya tidak
lupa, valid dicek/dikerjakan kalau build CI berikutnya gagal di titik ini
atau user eksplisit minta.

File diubah (8): `SettingsRepository.kt`, `FileSorter.kt`,
`SettingsScreen.kt`, `MainViewModel.kt`, `MainActivity.kt`,
`PromptVaultApp.kt`, `LegacyDataMigration.kt` (baru), `app/build.gradle.kts`
(versi). Preflight lolos bersih. **BELUM PERNAH lewat `./gradlew` asli** --
user WAJIB verifikasi: (1) kartu "Kecepatan Scan" di Pengaturan tersimpan &
scan tetap jalan normal di tiap pilihan, (2) tab Log/Undo setelah update --
kalau user ini memang punya riwayat sangat lama, cek apakah data lama
muncul lagi (indikasi tebakan key BENAR) atau tetap kosong (indikasi
tebakan key salah, laporkan balik supaya bisa dikoreksi dgn data nyata).

versionCode 67->68, versionName 2.20.1->2.20.2.

## v2.20.1 -- Fix technical debt: undo() jalan di Main thread, bukan IO (2026-08-13)
User minta lanjutkan item pending tercatat (bukan testing). Ditemukan 2
kandidat di `PROJECT_STATE.md`: dispatcher `undo()` & snackbar "Simpan".

**Snackbar "Simpan"**: dicek ulang ke kode aktual -- TERNYATA sudah
diimplementasi sejak v2.16.0 (`RuleSaveFeedback` + `RuleListScreen`).
Catatan lama yang bilang ini masih gap sudah usang, tidak dieksekusi ulang.

**Dispatcher `undo()` (yang genuinely dieksekusi)**: `MainViewModel.undoMove()`
dibungkus `withContext(Dispatchers.IO) { fileSorter.undo(entry) }` -- pola
identik `checkSafAccessLost()` di file yang sama. Sebelumnya, karena caller
(`ActivityLogScreen` via `rememberCoroutineScope()`) default ke
`Dispatchers.Main`, seluruh I/O undo (baca/tulis file lokal maupun
`DocumentFile`/`ContentResolver` untuk folder kustom SAF) jalan di main
thread -- berisiko ANR di file besar/provider SAF lambat. Fix di 1 titik
(ViewModel), `FileSorter.kt` (3 fungsi undo di dalamnya) TIDAK disentuh.

File diubah (2): `ui/MainViewModel.kt`, `app/build.gradle.kts` (versi).
`scripts/preflight_check.sh` lolos bersih. **BELUM PERNAH lewat `./gradlew`
asli** -- perlu verifikasi CI + undo manual di HP asli (lokal & SAF).

## v2.20.0 -- Rebrand palet total "Midnight Blue" -> "Transformative Teal" + sistem depth/3D ultra immersive (2026-08-13)
Permintaan eksplisit user: ganti seluruh palet warna lama + tambah efek
depth/3D immersive. Ini Atomic Change (9 file, di luar batas normal 10
file/1 modul, tapi 1 layer visual yang saling terkait -- sama persis
precedent v2.14.0 yang juga menyentuh 9 file untuk redesign total).

**Palet** (`Color.kt`): seluruh token `MidnightBlue*` (indigo dingin)
di-rename + di-re-hex jadi `Teal*` (biru-hijau). `TealGradientAlpha`
dinaikkan dari 0.06f -> 0.10f (permintaan "ultra immersive" butuh tint
lebih terasa, tetap ambient bukan warna dominan). `SlateGlow` (aksen
"Pengaturan") digeser dari keluarga biru murni ke indigo-periwinkle
supaya tidak mirip lagi dengan TealAccent baru (jaga Keputusan Arsitektur
#3: 4 aksen menu harus beda hue). `AmoledBackground`/`pv_amoled_background`
(colors.xml, dipakai splash + launcher icon background) ikut di-retint;
`pv_midnight_blue_accent` -> `pv_teal_accent`. `ic_launcher_foreground.xml`
(vektor "kartu index/manifest" krem/rust) SENGAJA TIDAK disentuh -- itu
keputusan desain terpisah dari v2.14.0 (ikon tetap krem di atas background
AMOLED), bukan bagian dari sistem token warna UI ini; asumsi diambil kalau
user MAKSUD "palet warna lama" itu skema UI Compose yang sudah beberapa
kali diiterasi (Midnight Blue), bukan artwork launcher icon.

**Depth/3D** (token baru `TactileTokens.ElevationCard/Cta/CtaPressed/Icon/
Thumb`): `VaultCard`, CTA "Scan Sekarang" (`HomeScreen.kt`), kotak ikon
`GroupedListRow`, dan thumb `TactileSwitch` (saat ON) sekarang punya
elevasi bayangan NYATA (v3.0.0 semua flat, `shadowElevation=0.dp`).

**Kenapa BUKAN sekadar `Modifier.shadow(...).background(brush)` langsung**
(ini bagian paling penting untuk sesi berikutnya): kombinasi itu PERSIS
yang menyebabkan regresi nyata di v2.14.0 (CTA Home jadi kotak pucat/
glitch di banyak GPU/skin), yang di-fix v2.14.1 dengan MELEPAS shadow
total dari CTA. Supaya elevasi nyata bisa dihidupkan lagi TANPA mengulang
bug yang sama, dipakai pola baru konsisten di semua 4 tempat: `Surface`
(atau `Modifier.shadow` untuk thumb switch yang bukan Surface) dengan
`color`/`.background()` dasar SOLID (bukan `Color.Transparent` + brush
langsung di node yang sama) -- shadow RenderNode menggambar bayangan dari
warna solid yang aman, lalu gradient/tint (Teal ambient, Stamp->Amber,
radial highlight) ditumpuk sebagai layer Box TERPISAH di atas/di dalam,
tidak pernah di-chain ke node yang sama dengan shadow. Kalau di masa
depan mau tambah elevasi ke komponen ber-gradient lain, WAJIB pakai pola
solid-base-lalu-overlay ini, jangan `Modifier.shadow` langsung ke Brush.

GroupedListRow icon box: v3.0.1 sebelumnya SENGAJA melarang shadow
berwarna tint di situ (dianggap "glow permanen", pelanggaran bab 18).
v4.0.0 ini MENGGANTI keputusan itu -- ikon sekarang dapat shadow NETRAL
kecil (`ElevationIcon = 3.dp`, warna default Material3, bukan `spotColor`
tint) supaya secara semantik ini "bayangan terangkat", bukan "cahaya
menyala" -- jadi tidak melanggar semangat bab 18 (glow BERWARNA dilarang,
shadow netral kecil untuk depth diizinkan berdasarkan instruksi baru).

1 file diubah: `app/build.gradle.kts` (versi). Preflight lolos bersih.
**BELUM PERNAH lewat `./gradlew` asli / device asli** -- konsisten seluruh
riwayat project. User WAJIB verifikasi visual di HP asli sebelum anggap
selesai, terutama: (1) CTA "Scan Sekarang" idle & saat ditekan (paling
berisiko -- riwayat regresi persis di titik ini), (2) VaultCard & icon
GroupedListRow tidak flicker/pucat saat scroll, (3) kontras teks di atas
TealAccent baru masih terbaca jelas.

versionCode 65->66, versionName 2.19.3->2.20.0.

## v2.19.3 -- Fix bug NYATA: file/apk bernama diawali "PromptVault" tidak pernah terdeteksi scan (2026-08-13)
User laporkan: file/apk dengan nama persis "PromptVault" (atau apa pun yang
DIAWALI teks itu, mis. "PromptVault.apk", "PromptVault-release.apk") yang
ditaruh langsung di Downloads tidak pernah ke-detect sebagai kandidat scan,
walau rule/pattern-nya cocok.

**Root cause**: `listCandidateFiles()` mengecualikan folder output app
sendiri lewat `f.absolutePath.startsWith(vaultRootDir.absolutePath)` --
ini STRING-PREFIX match, bukan path-containment check. Karena
`vaultRootDir.absolutePath` = ".../Downloads/PromptVault" (tanpa separator
akhir), path file SIBLING seperti ".../Downloads/PromptVault.apk" juga
lolos `startsWith(...)` itu (string "PromptVault.apk" diawali "PromptVault"),
padahal file itu bukan isi folder "PromptVault", cuma kebetulan namanya
diawali teks yang sama -- jadi ikut ter-exclude dari kandidat scan tanpa
alasan valid. Bug kelas sama juga ditemukan di `cleanupGhostMediaStoreEntries()`
(query `LIKE '<path>%'` punya masalah prefix-match identik).

**Fix**: tambah `File.separator` di akhir prefix pembanding pada kedua
tempat (`listCandidateFiles` & `cleanupGhostMediaStoreEntries`), supaya
hanya path yang BENAR-BENAR di dalam folder "PromptVault/" yang cocok,
bukan sekadar diawali string yang sama.

1 file diubah: `util/FileSorter.kt` (2 titik fix + doc), `app/build.gradle.kts`
(versi). `scripts/preflight_check.sh` lolos bersih. **BELUM PERNAH lewat
`./gradlew` asli** -- konsisten seluruh riwayat project (sandbox tanpa
Gradle/device asli). User DIMINTA konfirmasi di HP asli: taruh file/apk
bernama diawali "PromptVault" di Downloads, buat rule yang cocok, scan,
pastikan file itu SEKARANG terdeteksi & terpindah normal.

versionCode 64->65, versionName 2.19.2->2.19.3.

## v2.19.2 -- Fix bug NYATA: folder "PromptVault" terduplikat (1)/(2)/(3) di tujuan SAF (2026-08-13)
User laporkan screenshot: folder tujuan kustom berisi 4 folder --
"PromptVault", "PromptVault (1)", "PromptVault (2)", "PromptVault (3)",
masing-masing cuma 1 item, tanggal sama.

**Root cause**: `findOrCreateChildDirSaf(destinationRoot, "PromptVault")`
dipanggil terpisah PER-FILE, di dalam tiap coroutine paralel
(`scanAndSortToDestination` memproses file kandidat lewat `async` +
`Semaphore(SCAN_CONCURRENCY=6)`, arsitektur performa sejak v2.4.0).
`DocumentFile.createDirectory()` tidak atomik/idempoten seperti
`File.mkdirs()` -- 2+ coroutine bisa sama-sama melihat "folder belum ada"
sebelum salah satu selesai membuatnya, lalu keduanya createDirectory() ->
provider SAF tidak menolak, malah auto-suffix nama biar tetap unik -> N
folder terpisah, masing-masing cuma kebagian file dari coroutine yang
menciptakannya duluan. Classic TOCTOU race; `scanMutex` yang sudah ada TIDAK
mencegah ini (cuma menyerialkan antar scan, bukan antar file dalam satu
scan yang sengaja diparalelkan).

**Fix struktural**: folder tujuan SAF (root "PromptVault" + subfolder tiap
rule aktif) sekarang di-resolve SEKALI, SERIAL, lewat fungsi baru
`resolveSafRuleDestinations()` -- dipanggil SEBELUM `async{}` mana pun
dimulai. Hasilnya (`Map<namaFolderRule, DocumentFile?>`) dibagikan ke semua
coroutine paralel sebagai data baca-saja, jadi tidak ada lagi 2 coroutine
yang bisa balapan menciptakan folder yang sama. `moveFileToSafDestination()`
& `processCandidate()` disesuaikan untuk menerima folder yang sudah
di-resolve, bukan resolve sendiri lagi.

**Folder duplikat yang SUDAH ada** (dari sebelum fix ini) TIDAK dibereskan
otomatis -- perlu digabung manual oleh user lewat file manager kalau mau
rapi. Scan berikutnya SUDAH konsisten pakai satu folder "PromptVault" saja.

2 file diubah: `util/FileSorter.kt`, `app/build.gradle.kts`.
`scripts/preflight_check.sh` lolos bersih. **BELUM PERNAH lewat `./gradlew`
asli.**

versionCode 63->64, versionName 2.19.1->2.19.2.

## v2.19.1 -- Debug+polish SAF: overwrite ke folder kustom sekarang verifikasi delete() (2026-08-13)
User minta audit umum "debugging+polish feature SAF". Audit manual menyeluruh
seluruh kode SAF (bukan cuma cek dead-code) -- arsitektur v2.19.0 terverifikasi
konsisten, semua wiring (dispatcher undo, resolusi 3-state, opt-in Compose
experimental) sudah benar. 1 bug nyata ditemukan & diperbaiki:

**Bug**: `FileSorter.moveFileToSafDestination()` -- strategi konflik OVERWRITE
memanggil `existingAtTarget.delete()` tanpa cek hasil, lalu langsung lanjut
`createFile()` dengan nama sama seolah pasti berhasil dihapus. Provider SAF
kalau delete diam-diam gagal, umumnya auto-suffix nama file baru ("target
(1).ext") alih-alih menimpa -- hasil: file lama tetap ada, file baru bernama
beda dari yang diminta rule, tapi app melaporkan sukses seolah overwrite
normal.

**Fix**: hasil `delete()` sekarang dicek eksplisit. Gagal -> log
`LogLevel.ERROR` + return `MoveOutcome.FAILED`, tidak lagi diam-diam lanjut.
Pola ini konsisten dengan pelajaran permanen project ini (Insiden #6): jangan
percaya method boolean provider DocumentFile tanpa verifikasi.

**Di luar scope (dicatat, tidak dieksekusi)**: `moveFile()` (jalur lokal
java.io.File, strategi OVERWRITE) punya gap identik (`destFile.delete()`
juga tidak diverifikasi) -- tidak diubah karena user secara eksplisit minta
scope "feature SAF", dan risiko delete() gagal jauh lebih rendah di
filesystem lokal milik app sendiri dibanding provider SAF pihak ketiga.

1 file logika (`util/FileSorter.kt`) + `app/build.gradle.kts` (versi).
`scripts/preflight_check.sh` lolos bersih. **BELUM PERNAH lewat `./gradlew`
asli** -- sandbox sesi ini tetap tanpa akses Gradle/device asli (Insiden #7
syarat (a) belum terpenuhi).

versionCode 62->63, versionName 2.19.0->2.19.1.

## v2.19.0 -- SAF direstrukturisasi total: folder kustom = TUJUAN, bukan sumber scan (2026-08-13)
User upload `SAF_FINAL_VERDICT_FIX.txt` -- spec/verdict yang menyimpulkan
seluruh siklus SAF v2.17.0-v2.18.1 salah menafsirkan requirement dari awal.
Instruksi user singkat "folder scan file untuk dipindahkan tetap hardcode
'download'" menegaskan bagian yang benar dari spec itu: sumber scan harus
SELALU Downloads.

**Root cause (dari dokumen)**: SAF = mekanisme akses ke folder TUJUAN
penyimpanan kustom yang dipilih user, BUKAN sumber scan alternatif. Implementasi
sejak v2.17.0 memperlakukan folder kustom sebagai scanner mandiri (dipindai
SENDIRI, terpisah dari Downloads) -- arsitektur yang salah dari awal, bukan
bug detail yang bisa ditambal.

**Restrukturisasi** (`util/FileSorter.kt`):
- `scanAndSort()` sekarang SATU sumber scan ([listCandidateFiles], Downloads,
  tidak pernah berubah sejak awal project) + SATU cabang TUJUAN (lokal atau
  SAF), bukan lagi dua scanner independen.
- **Dihapus total**: `scanAndSortSafLocked()`, `listCandidateFilesSaf()`,
  `processCandidateSaf()`, `isLikelyStillWritingSaf()` -- semua fungsi yang
  memperlakukan DocumentFile/folder kustom sebagai SUMBER kandidat scan.
- **Rename** (bukan kosmetik -- akar masalah adalah konsep yang ambigu):
  `SafRootResolution` -> `SafDestinationResolution`, `resolveSafRoot()` ->
  `resolveSafDestinationRoot()`. Perilaku/validasi (persistable permission,
  cek exists/isDirectory, SecurityException) TIDAK berubah -- itu sudah benar.
- **Baru**: `moveFileToSafDestination(file: File, ...)` menggantikan
  `moveFileSaf(doc: DocumentFile, ...)` -- sumbernya sekarang SELALU
  `java.io.File` lokal, disalin ke `DocumentFile` tujuan lewat
  ContentResolver (bukan lagi DocumentFile-ke-DocumentFile).
- `processCandidate()` dapat parameter baru `destinationRoot: DocumentFile?`
  -- satu-satunya titik cabang tersisa antara tujuan lokal ([moveFile]) vs
  tujuan SAF ([moveFileToSafDestination]); sumbernya (`file: File`, dari
  Downloads) sama untuk keduanya.
- `previewPatternMatches()` disederhanakan drastis: TIDAK ADA LAGI cabang SAF
  sama sekali (sumber scan cuma satu sekarang). Ini efek samping positif --
  kelas bug "preview vs scan lihat folder beda" (v2.18.1) jadi STRUKTURAL
  tidak mungkin terulang, bukan cuma disinkronkan ulang.

**Kompatibilitas mundur untuk undo**: `MoveHistoryEntry` yang SUDAH tersimpan
di Room dari SEBELUM update ini (format lama: sumber & tujuan sama-sama URI
`content://`) tetap bisa di-undo lewat `undoSaf()` (logika lama, tidak
disentuh sama sekali). Entri BARU (tujuan `content://`, sumber path lokal
biasa) lewat `undoSafDestination()` yang baru ditambahkan. `undo()` membedakan
dua format ini lewat `originalParentUri` (bukan skema/kolom DB baru).

**UI**: `SettingsScreen.kt` -- "Folder Kustom (Opsional)" jadi "Folder Tujuan
Kustom (Opsional)", teks deskripsi diubah dari "Pindai folder pilihanmu
sendiri..." (bahasa SUMBER, salah) jadi "File tetap DIPINDAI dari Downloads
seperti biasa. Folder ini cuma menentukan KE MANA hasil sortir disimpan..."
(bahasa TUJUAN, benar). Doc comment `SettingsRepository.safTreeUriFlow` &
`MainViewModel.safTreeUri`/`clearSafTreeUri` diperjelas senada. `MainActivity.kt`
(picker wiring, `ActivityResultContracts.OpenDocumentTree()`) TIDAK disentuh
sama sekali -- murni memilih URI, tidak peduli peran sumber/tujuan.

`scripts/preflight_check.sh` lolos bersih (2 iterasi -- iterasi 1 sempat
menyisakan import `CancellationException` tak terpakai setelah
`processCandidateSaf` dihapus, karena fungsi itu dulu satu-satunya pemakai
guard cancellation-safe; dibersihkan di iterasi 2 setelah dikonfirmasi jalur
baru tidak butuh guard yang sama -- lihat komentar `isTempOrPartialName` &
komentar di atas `processCandidate`). **BELUM PERNAH lewat `./gradlew` asli**
-- CI run berikutnya WAJIB dicek, konsisten dengan seluruh riwayat SAF
sebelumnya (Insiden #7 syarat (c): blind tapi disiplin, bukan berarti prosedur
gagal kalau CI merah -- lanjutkan dengan fix normal).

versionCode 61->62, versionName 2.18.1->2.19.0.

## v2.18.1 -- Fix bug NYATA: preview Rule cek Downloads, scan cek folder kustom (2026-08-13)
User klarifikasi laporan sebelumnya: "saat bikin rule semua file yang cocok
MUNCUL di preview, tapi saat discan malah 'tidak ada file cocok'." Ini BUKAN
salah paham user, BUKAN juga soal ekstensi (sudah dibenerin di v2.18.0) --
ini **bug nyata terpisah**, baru ketahuan lewat testing asli user (tidak
kena di audit eksternal maupun review kode sebelumnya).

**Root cause**: `FileSorter.previewPatternMatches()` (dipanggil layar
Tambah/Edit Rule, live tiap 400ms debounce ketik pattern) HARDCODE selalu
cek `downloadsDir` (java.io.File biasa) -- SAMA SEKALI TIDAK PEDULI folder
kustom SAF sudah dipilih user atau belum. Sementara `scanAndSort()` yang
sesungguhnya SUDAH BENAR (sejak fix P0 audit SAF v2.17.1) mengarah ke folder
kustom kalau dikonfigurasi. Akibatnya: preview & scan mengecek DUA folder
BERBEDA TOTAL -- preview "cocok" (dari isi Downloads, mungkin file lama/tak
relevan yang kebetulan cocok pattern luas), scan asli "tidak ada" (dari
folder kustom yang sungguhan berisi file user, tapi preview tidak pernah
melihatnya).

**Fix**: `previewPatternMatches()` diubah jadi `suspend fun`, reuse
`resolveSafRoot()` PERSIS SAMA seperti `scanAndSort()` -- satu logika
pemilihan sumber untuk preview & scan sungguhan, supaya kelas bug ini tidak
bisa terulang lewat cabang logika kedua yang independen. Folder
"PromptVault" di jalur SAF preview dicari lewat `findFile()` (baca-saja,
TIDAK dibuat) -- preview tidak boleh bikin folder muncul sebagai efek
samping ngetik pattern sebelum rule disimpan. `listCandidateFilesSaf()`
parameter `vaultRootDoc` jadi nullable untuk mendukung ini (scan
sungguhan tetap pakai versi yang sudah dibuat lewat
`findOrCreateChildDirSaf`, tidak berubah perilakunya).

**Rantai perubahan signature** (suspend menjalar ke atas, WAJIB semua
diubah bersamaan supaya kompil): `FileSorter.previewPatternMatches` ->
`MainViewModel.previewPattern` -> parameter `onPreviewPattern` di
`AddEditRuleScreen` (tipe lambda `suspend (String,String)->...`).
Pemanggilnya sudah di dalam `LaunchedEffect` (coroutine), jadi tidak perlu
ubah titik panggil di UI.

File diubah (3, 1 modul "preview/scan parity"): `util/FileSorter.kt`,
`ui/MainViewModel.kt`, `ui/screens/AddEditRuleScreen.kt`.
`scripts/preflight_check.sh` lolos bersih. **BELUM PERNAH lewat `./gradlew`
asli** -- CI run berikutnya WAJIB dicek.

## v2.18.0 -- Dukung SEMUA ekstensi file, bukan cuma ZIP/TXT (2026-08-13)
User laporan "sudah pilih folder custom untuk pindahkan file project, tapi
selalu 'tidak ada file cocok'" -- root cause: scanner HARDCODE hanya terima
`.zip`/`.txt` sejak awal project, sementara file project user "campuran"
(bukan zip/txt). Dikonfirmasi ke user: mau app diperluas dukung SEMUA
ekstensi (bukan whitelist tertentu) -- dieksekusi sebagai 1 batch atomic.

**Perubahan inti** (`util/FileSorter.kt`): `listCandidateFiles()` (Downloads)
dan `listCandidateFilesSaf()` (folder kustom) SEBELUMNYA filter ekstensi
`.zip`/`.txt` duluan sebelum pattern rule sempat dicek sama sekali -- filter
itu DIHAPUS TOTAL. Sekarang [GlobMatcher] (pattern glob per Rule, mis.
`*.kt`, `*` untuk semua) SATU-SATUNYA penentu file mana yang cocok. Guard
lain (file sementara/partial, exclude folder `PromptVault` sendiri,
non-rekursif top-level-only) TIDAK berubah -- tidak terkait ekstensi.

**`mimeTypeForFileName()` diperluas**: dari 2 entri (zip/txt) jadi ~15 tipe
umum (pdf, jpg/png/gif/webp, mp4, mp3, json, xml, md, csv, apk, doc/docx,
kt/java/gradle/kts/py/js/html/css -> text/plain). `application/octet-stream`
TETAP fallback untuk ekstensi apa pun di luar tabel -- SAF `createFile()`
tetap sukses untuk ekstensi manapun, tabel ini cuma soal fidelity MIME,
BUKAN syarat "ekstensi itu didukung". Test `MimeTypeForFileNameTest`
diupdate (assertion lama `.pdf -> octet-stream` sudah tidak berlaku,
diganti ekstensi genuinely-tidak-terdaftar `.xyz123` + test baru untuk tipe
yang baru ditambah).

**String UI** ("ZIP/TXT", "ZIP & TXT") digenerickan di 5 layar/file supaya
tidak lagi menyesatkan: `HomeScreen.kt`, `OnboardingScreen.kt`,
`DiagnosticsScreen.kt`, `AddEditRuleScreen.kt`, `MainActivity.kt` (teks izin
storage), plus 2 pesan log di `FileSorter.kt`.

**Batasan yang SENGAJA tidak diubah** (di luar scope user, dicatat supaya
tidak dianggap lupa): scan tetap non-rekursif (cuma level teratas folder,
sama seperti sebelumnya) -- kalau file project ada di sub-folder, tetap
tidak ke-scan. Kalau ini juga perlu, itu batch terpisah (perubahan lebih
besar: rekursi + risiko match folder itu sendiri).

File diubah (9, 1 modul "matching engine"): `util/FileSorter.kt`,
`ui/MainViewModel.kt`, `ui/screens/HomeScreen.kt`,
`ui/screens/OnboardingScreen.kt`, `ui/screens/DiagnosticsScreen.kt`,
`ui/screens/AddEditRuleScreen.kt`, `MainActivity.kt`,
`test/.../MimeTypeForFileNameTest.kt`. `scripts/preflight_check.sh` lolos
bersih. **BELUM PERNAH lewat `./gradlew` asli** -- CI run berikutnya WAJIB
dicek (pola sama seperti v2.17.0/v2.17.1).

## v2.17.1 -- Fix 2 bug P0 fatal SAF (audit eksternal) (2026-08-13)
User upload `SAF_FINAL_LOGIC_AUDIT.md` (audit eksternal atas SAF v2.17.0):
2 P0 fatal + 6 P1 + 3 P2. Batch ini HANYA eksekusi 2 P0 (atomic change, scope
sengaja dipersempit -- P1/P2 belum dikerjakan, lihat PROJECT_STATE.md).

**P0 #1 -- "validasi permission saat startup" belum ada**: akuisisi
`takePersistableUriPermission` di `MainViewModel.setSafTreeUri()` sendiri
sudah benar (dicek ulang, tidak ada bug di situ), tapi TIDAK ADA validasi
proaktif -- akses hilang (dicabut dari luar app, folder dihapus/dipindah)
baru ketahuan diam-diam saat scan berikutnya gagal. Fix: `FileSorter`
expose `checkSafAccessLost(): Boolean` (I/O check tanpa scan), dipanggil
`MainViewModel` reaktif setiap kali `safTreeUri` berubah (StateFlow replay
nilai terakhir ke collector baru = otomatis mencakup startup, tanpa init
block terpisah yang gampang lupa dipanggil). `SettingsScreen` tampilkan
warning merah langsung di kartu "Folder Kustom" kalau `safAccessLost=true`.

**P0 #2 -- silent fallback ke Downloads saat SAF rusak**: `resolveSafRoot()`
lama collapse "belum diset" DAN "sudah diset tapi rusak/izin dicabut" jadi
`DocumentFile?` yang sama-sama `null` -> scan fallback diam-diam ke
Downloads di KEDUA kasus. User bisa mengira file masuk folder kustom
padahal sebenarnya masuk Downloads (atau sebaliknya, salah kira gagal
padahal cuma pindah jalur). Fix: `resolveSafRoot()` return sealed class
`SafRootResolution` (`Active` / `NotConfigured` / `AccessLost(reason)`).
`scanAndSort()` HANYA fallback ke Downloads kalau `NotConfigured`;
`AccessLost` menghentikan scan + log `LogLevel.ERROR` eksplisit +
`ScanResult.safAccessLost=true` (field baru, default `false` -- tidak
mengubah signature caller lain seperti `AutoSortWorker`). `MainViewModel.
runManualScan()` prioritaskan pesan `safAccessLost` di atas pesan Downloads
generik.

File diubah (4, 1 modul "SAF"): `util/FileSorter.kt`, `ui/MainViewModel.kt`,
`ui/screens/SettingsScreen.kt`, `MainActivity.kt` (thread param baru).
`scripts/preflight_check.sh` lolos bersih. **BELUM PERNAH lewat `./gradlew`
asli** -- sama seperti v2.17.0, CI run pertama WAJIB dicek.

Sisa scope audit (6 P1 + 3 P2, BELUM dieksekusi, kandidat batch terpisah):
P1 -- race re-entrancy folder ganti saat scan jalan, tidak ada retry/backoff
saat provider transient error, `DocumentFile.findFile()` linear-scan tiap
file (potensi lambat di folder besar), copy-then-verify tidak cek ukuran
byte-exact, tidak ada UI loading state saat validasi SAF jalan, nama file
hasil `createFile()` SAF tidak divalidasi ulang match rule (celah rename
provider). P2 -- 3 item kosmetik/minor, lihat `SAF_FINAL_LOGIC_AUDIT.md`
asli (tidak disalin ke repo, hanya referensi upload user) untuk detail.

## v2.17.0 -- SAF ditulis ulang: Folder Kustom (2026-08-12)
User minta fitur SAF ditambahkan lagi, eksplisit "penuh dedikasi bukan asal
jadi". SESUAI PROSEDUR yang didokumentasikan sendiri di `PROJECT_STATE.md`
("Insiden #7"): dibaca dulu SELURUH riwayat SAF sebelum menulis kode apa pun,
lalu dikonfirmasi ke user karena sandbox sesi ini TIDAK punya akses
Gradle/emulator/device asli (syarat "a" gugur). User pilih lanjut. Dieksekusi
di bawah **syarat (c)**: blind (tanpa compiler asli), TAPI disiplin -- reuse
persis path/arsitektur legacy (v2.7.0-v2.12.0, dari catatan penghapusan
v2.13.0), BUKAN modul independen baru seperti "Zip Sorter" dulu (scope itu
SENGAJA tidak diulang batch ini), dan SETIAP bug dari Insiden #4/#6/#7
diaudit satu-satu supaya tidak terulang dengan cara yang sama:

- **Bug CI v2.8.0** (fungsi SAF suspend polos manggil `async{}` tanpa
  CoroutineScope receiver): dihindari dari desain awal --
  `scanAndSortSafLocked()` punya `withContext(Dispatchers.IO){}` MILIKNYA
  SENDIRI, struktur 1:1 sama dengan `scanAndSortLocked()` yang sudah terbukti
  kompil, dipanggil dari `scanAndSort()` yang jadi TITIK CABANG TUNGGAL
  (SAF vs Downloads) -- signature tidak berubah, jadi `AutoSortWorker.kt`
  otomatis dapat dukungan SAF tanpa disentuh sama sekali.
- **Bug #2 v2.10.0** (mime type dipercaya dari provider sumber): mime type
  SEKARANG SELALU dari ekstensi nama file (`mimeTypeForFileName()`, fungsi
  murni top-level supaya unit-testable TANPA Context Android -- lihat
  `MimeTypeForFileNameTest.kt`, SATU-SATUNYA bagian fitur ini yang benar-benar
  tereksekusi, bukan cuma dibaca, sebelum sampai ke CI asli). Nama aktual
  pasca-`createFile()` diverifikasi, WARNING dicatat kalau provider ubah nama.
- **Bug #1 v2.10.0** (`releasePersistableUriPermission()` didokumentasikan
  tapi tidak pernah dipanggil): sekarang BENAR-BENAR dipanggil dari
  `MainViewModel.setSafTreeUri()` (lepas folder lama SETELAH folder baru
  sukses tersimpan, urutan sengaja) & `clearSafTreeUri()`.
- **Insiden #4/#6** (boolean DocumentFile jadi trust-gate tanpa sinyal
  nyata): Dual Stability Guard versi SAF SENGAJA cuma 2/3 sinyal
  (`lastModified()` + kestabilan ukuran, TANPA file-lock check -- tidak ada
  API konsisten untuk itu di `content://` lintas provider/OEM), dicatat
  eksplisit sebagai known limitation, BUKAN diklaim setara versi Downloads.
- **DocumentsContract.moveDocument() SENGAJA TIDAK dipakai** (dukungan tidak
  konsisten antar provider/OEM, alasan sama seperti poin di atas) -- pakai
  copy-lalu-delete lewat ContentResolver, konsisten dgn `copyThenDelete` lama.
- **DB Schema/DAO (protected asset) TIDAK disentuh sama sekali** -- URI SAF
  disimpan di kolom `String` polos yang sudah ada (`originalParentUri`/
  `destUri` di `MoveHistoryEntry`), dibedakan dari path File biasa lewat
  prefix `"content://"` saat undo. Nol migrasi Room.
- **Ditemukan & diperbaiki SELAMA batch ini** (bukan bug lama): draf pertama
  `processCandidateSaf()` membungkus SELURUH badan (termasuk `delay(1 detik)`
  di `isLikelyStillWritingSaf`) dalam `catch (e: Exception)` polos -- akan
  menelan `CancellationException` kalau scan dibatalkan tepat di jendela itu.
  Diperbaiki: `catch (e: CancellationException) { throw e }` eksplisit
  sebelum `catch (e: Exception)`.

File diubah/ditambah:
- `util/FileSorter.kt`: `mimeTypeForFileName()` (top-level baru),
  `isTempOrPartialName()` (diekstrak dari `isTempOrPartialFile()`, direuse),
  `resolveSafRoot()`, `scanAndSortSafLocked()`, `listCandidateFilesSaf()`,
  `isLikelyStillWritingSaf()`, `findOrCreateChildDirSaf()`,
  `copyDocumentBytes()`, `processCandidateSaf()`, `moveFileSaf()`,
  `undoSaf()` (baru semua); `scanAndSort()`/`undo()` (cabang baru, minimal).
- `data/SettingsRepository.kt`: `safTreeUriFlow`/`getSafTreeUri()`/
  `setSafTreeUri()`/`clearSafTreeUri()` (DataStore key baru, tanpa skema DB).
- `ui/MainViewModel.kt`: `safTreeUri` StateFlow, `setSafTreeUri()`,
  `clearSafTreeUri()`, `releaseSafPermission()`.
- `MainActivity.kt` (protected, edit parsial): `safTreePickerLauncher`
  (`ActivityResultContracts.OpenDocumentTree`), param `onPickSafFolder`
  di-thread lewat `PromptVaultRoot` -> `Routes.SETTINGS`.
- `ui/screens/SettingsScreen.kt`: card "Folder Kustom (Opsional)" + 3 param
  (`safTreeUri`, `onPickSafFolder`, `onClearSafFolder`) + `friendlySafFolderLabel()`.
- `app/build.gradle.kts` (protected, edit parsial): dependency
  `androidx.documentfile:documentfile:1.0.1` ditambah balik; versionCode 58,
  versionName 2.17.0.
- `app/src/test/java/.../MimeTypeForFileNameTest.kt` (baru, 5 test case).
- **SENGAJA TIDAK disentuh**: `ui/screens/DiagnosticsScreen.kt` (card "Zip
  Sorter" dulu HANYA untuk modul Zip Sorter yang independen -- di luar scope
  batch ini by design, lihat syarat (c) di atas), `data/db/**` (lihat poin DB
  Schema di atas), `AndroidManifest.xml` (SAF tidak butuh permission apa pun
  di manifest -- justru itu alasan utama SAF ada).

Verifikasi yang BENAR-BENAR dijalankan sebelum ZIP ini dikirim (bukan cuma
diklaim): `scripts/preflight_check.sh` -- awalnya FAIL (1 paren tak seimbang,
typo di komentar dokumentasi `copyDocumentBytes()`, sudah diperbaiki), lolos
bersih di run kedua. Ditambah review manual baris-per-baris untuk tipe/
nullability/signature (kelas kesalahan yang preflight TIDAK bisa deteksi,
sesuai catatan root-cause Insiden #7) -- lihat detail di section "STATUS SAF"
di bawah. **BELUM PERNAH lewat `./gradlew` asli** -- confidence report ada di
pesan chat, JANGAN dianggap 100% pasti kompil di percobaan pertama.

Temuan sampingan (DICATAT, TIDAK DIEKSEKUSI -- di luar scope "tambah fitur
SAF"): `FileSorter.undo()` (kedua jalur, File maupun SAF) tidak punya
`withContext(Dispatchers.IO)` sendiri, kemungkinan berjalan di dispatcher
pemanggil (Main, lewat `rememberCoroutineScope()` di `ActivityLogScreen`) --
karakteristik ini SUDAH ADA sebelum batch ini (bukan regresi baru), sengaja
TIDAK diperbaiki di sini supaya tetap 1 scope per batch.

## v2.16.1 -- Hotfix: build gagal, `shadowElevation` bukan param ModalBottomSheet (2026-08-09)
CI gagal 2x berturut-turut (attempt sebelumnya) di `compileDebugKotlin`:
`VaultActionSheet.kt:53: Cannot find a parameter with this name: shadowElevation`.
Root cause: `ModalBottomSheet` pada `compose-bom = 2024.06.00` (material3 1.2.x)
TIDAK punya parameter `shadowElevation` -- itu cuma ada di `Surface` (dipakai
benar di `VaultCard.kt`). Fix: ganti jadi `tonalElevation = 0.dp` di
`VaultActionSheet.kt` (efek visual sama -- flat, tanpa elevation Material
default), komentar diperbarui biar sesi depan tidak salah tiru pola ini lagi
ke composable lain yang bukan `Surface`.
- File diubah: `VaultActionSheet.kt` (1 baris param), `app/build.gradle.kts`
  (versionCode 57, versionName 2.16.1).

## v2.16.0 -- Technical debt audit & atomic closure (2026-08-09)
User minta daftar SEMUA technical debt kode/fitur (bukan testing) yang belum
kesampaian sejak awal project, dieksekusi jadi 1 batch atomic. Audit penuh
`PROJECT_STATE.md` (semua insiden & roadmap) + grep TODO/FIXME/known-limitation
di seluruh kode. Hasil & keputusan per item -- lihat pesan chat untuk tabel
lengkap "dieksekusi vs tidak + alasan". Yang DIEKSEKUSI di batch ini (2 item,
saling terkait erat -> 1 atomic change, bukan digabung asal-asalan):

1. **Opsi tema "Terang"/"Ikuti Sistem" DIHAPUS TOTAL** (dead feature sejak
   v2.14.0 -- `PromptVaultTheme` sudah hardcode 1 skema gelap, opsi di
   Pengaturan tidak lagi mengubah apapun, UI berbohong ke user). Bukan
   diimplementasi ulang (kontradiksi spesifikasi desain "dark mode adalah
   satu-satunya mode"), tapi dicabut sampai akar:
   - `data/SettingsRepository.kt`: `enum ThemeMode`, `themeModeFlow`,
     `setThemeMode()`, key DataStore `theme_mode` dihapus.
   - `ui/theme/Theme.kt`: `PromptVaultTheme(darkTheme: Boolean)` ->
     `PromptVaultTheme()` (parameter mati dibuang, bukan cuma diabaikan).
   - `ui/screens/SettingsScreen.kt`: section "Tampilan" (FlowRow 3 FilterChip)
     dihapus, param `currentThemeMode`/`onThemeModeSelected` dibuang.
   - `ui/MainViewModel.kt`: `themeMode` StateFlow + `setThemeMode()` dihapus.
   - `MainActivity.kt`: `effectiveDark`/`isSystemInDarkTheme()`/wiring
     `ThemeMode` di 2 composable (root theme + Routes.SETTINGS) dihapus.
2. **Konfirmasi sukses simpan rule ditambahkan** (gap didokumentasikan sejak
   audit v2.4.3, sengaja dibiarkan waktu itu -- "GAP dicatat, SENGAJA belum
   difix"). Tombol "Simpan" di AddEditRuleScreen sebelumnya nol sinyal sukses
   selain navigasi balik implisit.
   - Pola one-shot SAMA seperti `ScanFeedback` (v2.4.4, eventId bukan isi
     teks) -- **disimpan di ViewModel, dikonsumsi di RuleListScreen**
     (layar TUJUAN setelah pop), BUKAN di AddEditRuleScreen sendiri, karena
     form itu langsung di-dispose sesaat setelah simpan (persis kelas bug
     Snackbar Home v2.4.4 kalau state-nya lokal ke composable yang dibuang).
   - `ui/MainViewModel.kt`: `RuleSaveFeedback` data class baru +
     `ruleSaveFeedback` StateFlow + `consumeRuleSaveFeedback()`. `saveRule()`
     dapat parameter `announce: Boolean = false` -- default false supaya
     toggle enable/disable Switch (yang juga lewat `saveRule()`) TIDAK ikut
     memicu Snackbar "disimpan" tiap digeser (noise, bukan feedback berguna).
   - `ui/screens/RuleListScreen.kt`: param `ruleSaveFeedback` +
     `onRuleSaveFeedbackConsumed`, `LaunchedEffect` tampilkan Snackbar
     `Rule "X" disimpan`.
   - `MainActivity.kt`: Routes.RULES collect+wire `ruleSaveFeedback`;
     Routes.ADD_EDIT_RULE panggil `saveRule(rule, id, announce = true)`.
- File diubah (6): `data/SettingsRepository.kt`, `ui/theme/Theme.kt`,
  `ui/screens/SettingsScreen.kt`, `ui/MainViewModel.kt`, `MainActivity.kt`,
  `ui/screens/RuleListScreen.kt`. Tidak ada file baru/dihapus.
- Item debt YANG TIDAK dieksekusi (dicatat, bukan diabaikan) -- lihat
  PROJECT_STATE.md bagian "Technical debt audit 2026-08-09" untuk alasan
  masing-masing: migrasi data DataStore lama pre-v2.2.0 ke Room,
  `SCAN_CONCURRENCY=6` hardcoded/belum diprofilkan, §6 CI dependency-lock
  (terhambat struktural, sama seperti sebelumnya).
- versionCode 55->56, versionName 2.15.0->2.16.0.
- **Belum ada konfirmasi CI/device dari user untuk versi ini.**

## v2.15.0 -- Audit kepatuhan 100% ke spesifikasi tema (gap closure) (2026-08-09)
User minta tema di-override ulang "100% sesuai markdown, jangan ada celah
setitik pun". Audit ulang file-per-file v2.14.1 vs spesifikasi menemukan 3
pelanggaran nyata + 2 penyesuaian token nilai persis:
- **Pelanggaran bab 18 (Glow System) di `GroupedListRow.kt`**: SETIAP baris
  menu Home (4 ikon sekaligus) pakai `Modifier.shadow()` berwarna tint
  sebagai glow permanen -- persis masuk daftar "Forbidden: Every icon" di
  spesifikasi. Diganti kotak ikon glass datar (fill tint alpha rendah +
  border rambut `GlassBorder`, tanpa shadow berwarna sama sekali).
- **Pelanggaran bab 12 (Tactile Switch) di `RuleCard.kt`**: toggle enable
  rule masih `Switch` Material3 polos, bukan kontrol tactile recessed sesuai
  spesifikasi. Komponen baru `TactileSwitch.kt` dibuat (track recessed saat
  OFF, terangkat + tint aksen + glow lokal SATU titik di thumb saat ON,
  posisi thumb sebagai penanda kedua di luar warna/kedalaman -- bab 21
  Accessibility), dipakai gantikan `Switch` di `RuleCard`.
- **Gap bab 7/8 (Frosted Glass / Glass Edge) di `VaultActionSheet.kt`**: sheet
  konfirmasi (hapus/undo) sebelumnya panel flat `surfaceVariant` tanpa tepi
  glass sama sekali. Ditambah highlight rambut 1dp di top (bukan border
  penuh -- sesuai arah cahaya bab 9) + `shadowElevation=0` supaya tidak jatuh
  ke shadow Material default yang tidak sesuai bahasa visual glass.
- **Presisi token di `Color.kt`**: `MidnightBlueGradientAlpha` 0.08f->0.06f
  (persis nilai `MidnightBlueAmbientAlpha` di spesifikasi bab 6, bukan
  didekati). Tambah `TextMuted` (0xFF737E8C) yang sebelumnya belum ada
  padahal disebut eksplisit di bab 16.
- **TIDAK diubah** (di luar cakupan lapisan visual/tema, risiko blast-radius
  lebih besar dari 1 batch tema): opsi "Terang"/"Ikuti Sistem" yang belum
  fungsional di `SettingsScreen.kt` -- ini keputusan fitur/UX (`ThemeMode`,
  `SettingsRepository`, wiring `MainActivity`), bukan pelanggaran dokumen
  desain visual yang jadi acuan batch ini. Tetap tercatat sebagai known
  limitation di PROJECT_STATE.md, belum dihapus.
- File diubah (5) + 1 file baru: `ui/theme/Color.kt`,
  `ui/components/GroupedListRow.kt`, `ui/components/RuleCard.kt`,
  `ui/components/VaultActionSheet.kt`, `app/build.gradle.kts` (versi), +
  BARU `ui/components/TactileSwitch.kt`.
- Nol perubahan logika bisnis/data layer -- murni lapisan visual/komponen,
  sama seperti batch v2.14.0.
- versionCode 54->55, versionName 2.14.1->2.15.0.
- **Belum ada konfirmasi CI/device dari user untuk versi ini.**

## v2.14.1 -- Fix regresi: CTA "Scan Sekarang" pucat/glitch (2026-08-08)
`tactilePress()` (shadow 4dp saat idle) di CTA Home menyebabkan kotak pucat
translusen di beberapa device (fallback render shadow di atas gradient
custom). Revert CTA ke `.pressScale()` polos. Lihat PROJECT_STATE.md.
- `ui/screens/HomeScreen.kt`: ganti `tactilePress` -> `pressScale`.
- versionCode 53->54, versionName 2.14.0->2.14.1.

## v2.14.0 -- Tema visual diganti total: AMOLED Glassmorphism Hybrid + Midnight Blue Gradient (2026-08-08)
User upload spesifikasi desain dan minta tema default ditimpa sampai bersih,
100% sesuai isi dokumen. Lihat PROJECT_STATE.md untuk detail & known
limitation (toggle "Terang" di Pengaturan kini tidak berfungsi, dark AMOLED
adalah satu-satunya mode).
- `ui/theme/Color.kt`: hapus total palet terang & obsidian lama, ganti token
  baru (`AmoledBackground`, `GlassSurface[Elevated/Sheet/Pressed]`,
  `MidnightBlueTint`/`MidnightBlueAccent[Container/On]`, `TextPrimary/
  Secondary`, `GlassHighlight/Border/Shadow`, aksen semantik `StampGlow`/
  `AmberGlow`/`RustGlow`/`SlateGlow` ditata ulang warnanya).
- `ui/theme/Theme.kt`: satu `darkColorScheme` saja (tidak ada lagi
  `lightColorScheme`), `darkTheme` param diabaikan secara sengaja.
- `ui/theme/TactileTokens.kt` (baru): elevasi/skala/durasi tactile terpusat.
- `ui/components/VaultCard.kt`: gradient glass 3-stop (Elevated -> tint
  Midnight Blue alpha 0.08 -> Surface) + border rambut translusen.
- `ui/components/PressScale.kt`: tambah `tactilePress()` (skala + elevasi
  turun ke 0 saat ditekan), dipakai di CTA "Scan Sekarang" (`HomeScreen.kt`).
- `values/colors.xml`, `values/themes.xml`: parent tema non-light, splash
  screen AMOLED.
- `mipmap-anydpi-v26/ic_launcher*.xml`: background ikon AMOLED (ganti dari
  `pv_pine`).
- `MainActivity.kt` (partial): status/nav bar scrim gelap permanen
  (`SystemBarStyle.dark`), bukan lagi `SystemBarStyle.auto`.
- versionCode 52->53, versionName 2.13.0->2.14.0.

## v2.13.0 -- SAF dihapus total ke akar, atas permintaan eksplisit user (2026-08-08)
User minta: hapus SEMUA fitur terkait SAF sampai bersih ke akarnya, dan HANYA
diterapkan kembali kalau root cause kesalahan fatal sudah benar-benar
dipahami. Lihat PROJECT_STATE.md bagian "Insiden #7" untuk analisis lengkap
kenapa jawabannya, untuk sekarang, TIDAK diterapkan kembali.
- **Dihapus total** (§1 roadmap backend "SAF/Scoped Storage" + modul "Zip
  Sorter" v2.12.0, keduanya berbasis SAF/`DocumentFile`):
  - `util/FileSorter.kt`: `resolveSafRoot`, `scanAndSortSafLocked`,
    `listCandidateFilesSaf`, `isLikelyStillWritingSaf`, `processCandidateSaf`,
    `mimeTypeForFileName`, `findOrCreateChildDirSaf`, `copyDocumentBytes`,
    `moveFileSaf`, `undoSaf` -- `scanAndSortLocked()`/`undo()` kembali ke
    jalur java.io.File/Downloads murni, sama seperti sebelum v2.7.0.
  - `data/SettingsRepository.kt`: `safTreeUriKey`/`safTreeUriFlow`/get-set.
  - `ui/MainViewModel.kt`: `safTreeUri`, `setSafTreeUri`, `clearSafTreeUri`,
    `releaseSafPermission`.
  - `MainActivity.kt`: `safTreePickerLauncher`, `zipSorterViewModel`, param
    `onPickSafFolder`, route `Routes.ZIP_SORTER` + composable-nya.
  - `ui/screens/SettingsScreen.kt`: card UI "Folder Kustom (Opsional)" +
    3 parameter terkait.
  - `ui/screens/DiagnosticsScreen.kt`: card "Zip Sorter (modul terpisah)" +
    param `onOpenZipSorter`.
  - File dihapus utuh: `ui/ZipSorterViewModel.kt`,
    `ui/screens/ZipSorterScreen.kt`, seluruh folder `zipsorter/` (model,
    repository, util, worker -- 4 file).
  - `app/build.gradle.kts`: dependency `androidx.documentfile:documentfile`
    dibuang (sudah tidak dipakai kode manapun).
- **TIDAK dihapus/berubah**: rule engine utama (`data/Rule*`, UI Kelola
  Rule), Room DB (log & history), worker auto-sort, crash logger, tema. Semua
  ini 100% independen dari SAF, nol risiko regresi dari batch ini.
- **Perilaku user-facing setelah update**: aplikasi HANYA memindai/memindah
  file di Downloads (java.io.File + `MANAGE_EXTERNAL_STORAGE`), persis
  seperti v2.6.0 ke bawah. Tidak ada lagi opsi "Folder Kustom" di Pengaturan,
  tidak ada lagi menu "Zip Sorter" di Diagnostik. Kalau ada user yang sempat
  set folder kustom, settingnya otomatis diabaikan (key dihapus dari
  DataStore) -- scan kembali ke Downloads tanpa perlu aksi user apapun.
- versionCode 51->52, versionName 2.12.0->2.13.0 (perubahan perilaku runtime
  nyata, bukan cuma compile-fix -- wajib bump per kebijakan CHANGELOG v2.8.1).
- **Belum diverifikasi CI/device** -- ini murni operasi hapus/subtraksi kode
  (bukan fitur baru), risiko regresi jalur Downloads/java.io.File rendah
  karena jalur itu sendiri sudah stabil sejak v2.4.0 dan TIDAK disentuh sama
  sekali di batch ini (SAF selalu jadi cabang paralel opsional, dihapus
  cabangnya saja).

## v2.12.1 -- COMPILE-FIX: `zipSorterViewModel` Unresolved reference di NavHost (2026-08-07)
User upload `build-failure-log-v2_12_0.zip`. `:app:compileDebugKotlin FAILED`
-- 4x "Unresolved reference: zipSorterViewModel" di `MainActivity.kt` (baris
composable ZIP_SORTER).
- **Root cause (kesalahan Claude)**: `NavHost`/semua `composable{}` route
  ternyata TIDAK berada langsung di dalam class `MainActivity` -- sudah lama
  diekstrak ke fungsi top-level `private fun PromptVaultRoot(viewModel:
  MainViewModel, ...)` (dipanggil dari `setContent{}`). Properti activity
  `zipSorterViewModel` yang ditambah batch v2.12.0 TIDAK otomatis kebawa ke
  scope fungsi terpisah itu -- beda dengan `viewModel` (`MainViewModel`) yang
  memang sudah jadi parameter resmi `PromptVaultRoot` sejak awal.
- **Fix**: tambah parameter `zipSorterViewModel: ZipSorterViewModel` ke
  `PromptVaultRoot`, teruskan dari `setContent{}` (`zipSorterViewModel =
  zipSorterViewModel`). Tidak ada perubahan logika lain -- 1 file,
  `MainActivity.kt`, murni compile-fix.
- **Pelajaran**: kalau nambah state/viewModel baru yang dipakai di dalam
  `composable{}`, WAJIB cek dulu apakah `NavHost` ada di scope class Activity
  atau sudah diekstrak ke fungsi Composable terpisah -- jangan asumsikan
  properti activity otomatis in-scope.
- versionCode/versionName TETAP 51/2.12.0 (compile-fix, belum pernah publish
  sukses di versi ini).

## v2.12.0 -- Fitur baru: modul Zip Sorter (engine kategori file + auto-extract ZIP) (2026-08-07)
User upload dokumen boilerplate "Android File & Zip Auto-Sorter Core Engine"
(package asli `com.example.filesorter`) dan minta diterapkan ke PromptVault
dengan package disesuaikan + contoh ViewModel/Screen SAF. Diimplementasi
sebagai modul **terisolasi total** `zipsorter/` (model, util, repository,
worker) -- TIDAK menyentuh/menggantikan rule engine utama (`util/FileSorter.kt`)
supaya risiko nol terhadap fitur existing yang sudah SELESAI/STABLE.

**File baru (6, 1 modul, dalam Batch Lock):**
- `zipsorter/model/FileSortModels.kt` -- FileCategory/SortState/SortConfig.
- `zipsorter/util/ZipFileUriHelper.kt` -- helper SAF (unique filename, folder).
- `zipsorter/repository/ZipSorterRepository.kt` -- scan+extract+move via DocumentFile.
- `zipsorter/worker/ZipSortWorker.kt` -- CoroutineWorker (opsional, belum dijadwalkan).
- `ui/ZipSorterViewModel.kt` -- AndroidViewModel, state via StateFlow.
- `ui/screens/ZipSorterScreen.kt` -- contoh Compose screen + `ActivityResultContracts.OpenDocumentTree()`.

**Bug di dokumen sumber user, DIPERBAIKI saat diadaptasi (bukan disalin mentah):**
1. `ZipSortWorker` (draft: `FileSortWorker`) -- `override async suspend fun doWork()`
   BUKAN syntax Kotlin valid (`async` bukan keyword deklarasi fungsi). Fix: `override suspend fun doWork()`.
2. `ZipSorterRepository`: gerbang `doc.isFile` berisiko false-negative sama
   persis dengan insiden #6 di `FileSorter.kt` lama (MIME kosong/salah dari
   provider). Fix: pola `!doc.isDirectory` (positive check via MIME_TYPE_DIR
   yang lebih reliable), konsisten dengan pelajaran permanen di PROJECT_STATE.md.
3. `extractZip()` deklarasi return `Boolean` tapi tidak pernah return `false`
   saat exception (exception cuma di-print, fungsi lanjut seolah sukses).
   Fix: dibungkus try-catch, return `false` eksplisit di jalur gagal.
4. `getUniqueTargetFile()` (util lama) berpotensi infinite-loop/create-lalu-cek-ulang
   pada file yang baru saja dibuatnya sendiri. Ditulis ulang jadi lurus:
   cek nama tersedia dulu (loop counter), baru `createFile()` sekali di akhir.
5. `processFolder()` tidak menangani folder target invalid/kosong dengan rapi
   (bisa div/0 di perhitungan progress `totalFiles`). Fix: early-return
   `SortState.Error`/`SortState.Success(0,0)` eksplisit.

**Wiring (parsial, protected assets, minimal):**
- `ui/Navigation.kt`: tambah `Routes.ZIP_SORTER`.
- `MainActivity.kt`: tambah `zipSorterViewModel` + 1 `composable(Routes.ZIP_SORTER)`.
- `ui/screens/DiagnosticsScreen.kt`: tambah 1 `VaultCard` + tombol "Buka Zip Sorter"
  (param `onOpenZipSorter` default no-op, tidak mengubah pemanggilan lama manapun).
- `app/build.gradle.kts`: TIDAK ada dependency baru -- `androidx.documentfile:documentfile:1.0.1`
  & `androidx.work:work-runtime-ktx` sudah ada dari batch §1/§5 lama. AndroidManifest.xml
  TIDAK diubah -- SAF `OpenDocumentTree` tidak butuh permission tambahan.

**Keterbatasan sengaja / belum dikerjakan (di luar scope, jangan diasumsikan bug):**
- `ZipSortWorker` dibuat tapi belum didaftarkan ke WorkManager/scheduler manapun --
  murni disediakan sebagai komponen siap pakai kalau user mau jadwalkan nanti.
- Modul ini TIDAK terhubung ke `Rule`/`ActivityLogRepository`/`MoveHistoryRepository`
  milik engine utama -- kategori & log-nya independen, by design (isolasi modul).
- **BELUM diverifikasi runtime** (sandbox tanpa Gradle/device) -- WAJIB build CI +
  test manual (pilih folder, taruh file campuran+ZIP, cek hasil grouping & extract)
  sebelum dianggap matang.

## v2.11.1 -- Bersihkan label TODO basi (docs-only, no behavior change)
- Diaudit ulang: TODO #1 (Undo), #2 (interval), #3 (overlap warning), #7
  (export), #9 (konfirmasi duplikat) SEMUA sudah lengkap fungsional di kode --
  labelnya cuma lupa dihapus, berisiko menyesatkan sesi Claude berikutnya
  kalau dikira masih ada kerjaan tersisa. Diganti jadi komentar deskriptif
  biasa (bukan TODO).
- TODO #4 & #5 (`DiagnosticsScreen.kt`) DIBIARKAN -- itu memang masih
  pending nyata: PromptVault belum pernah diuji di HP fisik oleh Claude.
- Tidak ada perubahan behavior/logic apapun di batch ini.

## v2.11.0 -- Fix bug UNDO (hasil palsu + pesan hardcode Downloads)
- **Konteks**: fitur UNDO di tab "Undo Pemindahan" sebenarnya SUDAH lengkap
  fungsional (list, konfirmasi, panggil `FileSorter.undo()`) -- komentar
  "TODO #1" di kode sudah basi/tidak akurat, dihapus.
- **Bug nyata yang ditemukan**: `MainViewModel.undoMove()` sebelumnya
  fire-and-forget (`viewModelScope.launch { fileSorter.undo(entry) }`, hasil
  `Boolean` dibuang). `ActivityLogScreen` menampilkan snackbar "berhasil
  dikembalikan ke Downloads" SELALU, tanpa peduli undo aslinya sukses atau
  gagal -- dan teksnya hardcode "Downloads" padahal tujuan bisa folder SAF
  kustom (lihat v2.10.0).
- **Fix**: `undoMove()` jadi `suspend fun` mengembalikan `Boolean` asli;
  `ActivityLogScreen.onUndo` diubah jadi `suspend (MoveHistoryEntry) ->
  Boolean`; snackbar sekarang JUJUR (beda pesan sukses/gagal) dan pesan tidak
  lagi hardcode "Downloads". Tambah guard `undoInFlight` supaya tombol Undo
  tidak bisa di-tap dobel selagi proses berjalan.
- **Belum diverifikasi build CI di sesi ini.**

## v2.10.0 -- Debugging & pematangan SAF (2 bug nyata diperbaiki)
- **Bug #1 (kebocoran izin persisted, FATAL jangka panjang)**: komentar lama di
  `clearSafTreeUri()` bilang pelepasan `releasePersistableUriPermission()`
  "dilakukan di pemanggil (MainActivity)" -- ternyata TIDAK PERNAH benar-benar
  dipanggil di mana pun. Tiap kali user ganti/hapus folder kustom, izin lama
  menumpuk selamanya. Android membatasi jumlah persisted URI permission per
  app (~128) -- kalau limit tercapai, `takePersistableUriPermission()`
  berikutnya lempar `SecurityException` dan fitur folder kustom berhenti bisa
  dipakai TANPA pesan error jelas ke user (silently fallback ke Downloads
  lewat catch block yang sudah ada). **Fix**: `MainViewModel.setSafTreeUri()`
  & `clearSafTreeUri()` sekarang eksplisit `releasePersistableUriPermission()`
  ke URI lama sebelum ganti/hapus (best-effort, gagal-pun diabaikan aman).
- **Bug #2 (mime type tidak reliable, sama kelas insiden #4/#6)**:
  `moveFileSaf`/`undoSaf` sebelumnya pakai `doc.type`/`current.type` (MIME dari
  provider SUMBER) buat `createFile()` di TUJUAN. Provider SAF beda-beda
  (Google Drive, SD card, dll) kadang isi MIME_TYPE generik/salah, dan
  beberapa provider tujuan menambah/ubah ekstensi otomatis sesuai mime saat
  `createFile()` -- berisiko nama dobel-ekstensi (`laporan.txt.txt`) TANPA
  exception apapun. **Fix**: MIME sekarang diturunkan dari ekstensi nama file
  sendiri (`mimeTypeForFileName()`, zip/txt eksplisit, bukan dipercaya dari
  provider), plus verifikasi pasca-`createFile()`: kalau nama aktual di
  storage != nama yang diminta, dicatat WARNING ke Activity Log (bukan
  di-assume berhasil diam-diam).
- **Belum diverifikasi build CI di sesi ini.**

## v2.9.1 -- Viewer crash log di Diagnostik
- **Fitur baru**: `DiagnosticsScreen` sekarang tampilkan daftar crash log
  tersimpan (10 terbaru, total count di judul), pakai `CrashLogger.listLogs()`
  (baru, query MediaStore) berjalan di `Dispatchers.IO`.
- Ketuk satu log -> `AlertDialog` isi lengkap stack trace via
  `CrashLogger.readLog()` (baru), juga di IO thread, fail-safe (query/baca
  dibungkus try-catch, list kosong kalau gagal -- tidak crash layar sendiri).
- Selaras `MAINTENANCE.md`/instruksi baku: "prioritaskan baca crash log
  sebelum minta Logcat/ADB" -- sekarang bisa langsung dari dalam app, tidak
  perlu file manager/adb pull lagi.
- **Belum diverifikasi build CI di sesi ini.**

## v2.9.0 -- Crash Logger bawaan (MediaStore, tanpa permission legacy)
- **Fitur baru**: `util/CrashLogger.kt` -- uncaught exception handler global,
  dipasang paling awal di `PromptVaultApp.onCreate()` (sebelum apapun lain).
  Setiap crash otomatis ditulis ke
  `Documents/PromptVault/logs/crash_<yyyyMMdd_HHmmss>_<uuid8>.txt` lewat
  `MediaStore.Files` (API 29+, scoped storage resmi) -- TIDAK butuh
  `WRITE_EXTERNAL_STORAGE`.
- Metadata lengkap per log: App Version+versionCode, OS (release+SDK),
  Device (manufacturer+model), Thread, timestamp, full stack trace.
- **Fail-safe**: penulisan log dibungkus try-catch penuh; kalau logger
  sendiri gagal, tidak menutupi crash asli -- handler default sistem tetap
  SELALU dipanggil lewat blok `finally`.
- **FIFO retention**: query `MediaStore` untuk file `crash_*.txt` di folder
  log, urut `DATE_ADDED ASC`, hapus yang tertua kalau total > 50.
- Belum ada UI viewer di app (di luar scope batch ini) -- untuk debugging,
  tarik file log langsung dari `Documents/PromptVault/logs/` (file manager
  atau `adb pull`). Prioritaskan baca file ini sebelum minta Logcat/ADB.
- **Belum diverifikasi build CI di sesi ini** -- `preflight_check.sh` lolos
  bersih + review manual, tapi tunggu konfirmasi APK CI sukses.

## v2.8.3 -- Fix: listCandidateFilesSaf gagal detect file, MIME false-negative (2026-08-06)
Kelas bug SAMA dgn v2.8.1 (`resolveSafRoot`). `listCandidateFilesSaf()`
syaratkan `doc.isFile` -- query MIME type provider, false-negatif kalau MIME
kosong/salah (umum tergantung asal file). Hasil: sebagian file di folder
custom ke-skip TOTAL dari deteksi scan (acak per file, tergantung MIME-nya).
Fix: syarat ganti ke `!doc.isDirectory` (MIME_TYPE_DIR jauh lebih konsisten
diisi provider drpd MIME detail). versionCode 44->45. PELAJARAN: audit semua
pemakaian method boolean DocumentFile (isFile/canRead/canWrite/exists) di
FileSorter.kt -- kelas bug ini bisa berulang di tempat lain yg belum ketauan.

## v2.8.2 -- Fitur: tombol Salin Log (2026-08-06)
`ActivityLogScreen` tab "Log" dapat tombol copy di top bar -- nyalin semua
entri log ke clipboard (`[timestamp] LEVEL: pesan`), biar user bisa cepat
ekstrak & kirim log ERROR utk diagnosa (mis. SAF gagal vs folder custom
emang kosong) tanpa perlu ADB/Logcat. versionCode 43->44.

## v2.8.1 -- Bump versi + fix GitHub Release "stuck" (2026-08-06)
Tag release ikut `versionName`; 2 hotfix sebelumnya (return@coroutineScope,
resolveSafRoot) tidak naikkan versi -> tag sama `v2.8.0` -> Release cuma
di-UPDATE in-place, tampilan tidak berubah, user kira stuck/gagal publish.
Bump versionCode 42->43, versionName ->2.8.1 supaya dapat tag & entri
Release baru yang jelas -- termasuk membawa fix resolveSafRoot (SAF gagal
baca folder custom, silent fallback) ke build yang bisa diverifikasi.

## Fix runtime: SAF gagal baca folder custom (2026-08-06)
Verifikasi runtime pertama §1 Fase 2 GAGAL: folder custom dipilih, file
ditaruh, scan tetap bilang "tidak ada file cocok" tanpa error. Root cause:
`resolveSafRoot()` pakai `doc.exists()`/`doc.canRead()` sbg gerbang --
keduanya false-negative dikenal luas di banyak `DocumentProvider` (SD card
dll). Gerbang gagal -> `return null` diam-diam -> fallback ke Downloads,
scan folder yang salah tanpa jejak. Fix: gerbang jadi `doc.isDirectory` +
`doc.listFiles()` sbg probe akses nyata di try-catch, dan tambah log ERROR
eksplisit di ActivityLog untuk kedua jalur gagal (sebelumnya 100% silent).
versionCode/versionName tetap 42/2.8.0. BELUM dikonfirmasi user pasca-fix.

## Compile-fix v2.8.0 ronde 2 (2026-08-06)
CI FAILED lagi setelah fix ronde 1 (di bawah): `FileSorter.kt:357` &
`:364` -- 2 baris early-return (`rules.isEmpty()` / `candidateFiles.isEmpty()`)
masih pakai `return` polos di dalam `coroutineScope{}`. Koreksi klaim ronde 1:
`coroutineScope`'s `block` param di kotlinx.coroutines itu `crossinline`,
BUKAN sekadar `inline` -- jadi non-local `return` polos DILARANG compiler
("'return' is not allowed here"), hanya `return@coroutineScope` (labeled)
yang valid. Baris terakhir fungsi (:394) sudah benar; 2 baris awal
kelewatan. Fix: `return` -> `return@coroutineScope` di kedua baris. Tidak
ada perubahan logika. versionCode/versionName tetap 42/2.8.0.

## Compile-fix v2.8.0 ronde 1 (2026-08-06)
CI gagal di `scanAndSortSafLocked()`: fungsi ini `private suspend fun` biasa
(bukan `withContext{}`/`coroutineScope{}`), jadi `async{}`/`awaitAll()` di
dalamnya tidak punya receiver `CoroutineScope` -> unresolved reference.
Beda dari `scanAndSortLocked()` legacy yang sudah dibungkus
`withContext(Dispatchers.IO){}`. Fix: bungkus body dengan `coroutineScope{}`
+ import `kotlinx.coroutines.coroutineScope`, `return` awal jadi
`return@coroutineScope` di ujung fungsi. Tidak ada perubahan logika/behavior,
versionCode tetap 42 / versionName tetap 2.8.0 (Fase 2 SAF masih BELUM
dikonfirmasi runtime, jadi tidak layak naik versi baru dari compile-fix
murni).

## v2.8.0 -- §1 Roadmap backend Fase 2/2 (HYBRID): FileSorter pakai DocumentFile
Lanjutan v2.7.0 (Fase 1, dikonfirmasi jalan di HP asli: picker muncul, izin
persist lintas restart app). §1 SEKARANG FUNGSIONAL PENUH: kalau user pilih
folder kustom lewat SAF, `FileSorter` scan/move/undo di folder ITU lewat
`DocumentFile`, bukan lagi cuma nyimpen URI yang dormant.

**Desain**: `scanAndSortLocked()` panggil `resolveSafRoot()` di awal --
kalau ada URI SAF tersimpan DAN masih valid (`exists()`, `canRead()`,
`isDirectory`), delegasikan SELURUH scan ke `scanAndSortSafLocked()` (jalur
baru, DocumentFile). Kalau tidak ada/tidak valid, lanjut ke jalur Downloads/
java.io.File PERSIS SEPERTI SEBELUM Fase 2 ada -- fallback otomatis & diam-
diam, tidak pernah error ke user hanya gara-gara SAF gagal.

**Kenapa jalur SAF DIDUPLIKASI (bukan digabung generic)**: supaya jalur
Downloads/java.io.File yang sudah stabil sejak v2.4.0 nol risiko regresi --
tidak ada satu baris pun logikanya yang disentuh. Fungsi baru (semua
suffix `Saf`): `scanAndSortSafLocked`, `listCandidateFilesSaf`,
`isLikelyStillWritingSaf`, `processCandidateSaf`, `moveFileSaf`, `undoSaf`,
plus helper `findOrCreateChildDirSaf` & `copyDocumentBytes`.

**Kejutan baik**: `MoveHistoryEntity`/`MoveHistoryEntry` (Protected: DB
Schema/DAO) TIDAK PERLU diubah sama sekali -- `originalParentUri`/`destUri`
sudah bertipe `String` generik dari awal (komentar di source-nya bahkan
sudah menyebut "SAF / MediaStore" sebagai kemungkinan). Jadi entry SAF
tinggal menyimpan `content://...` di situ, dan `undo()` publik jadi
dispatcher: `destUri.startsWith("content://")` -> `undoSaf()`, selain itu
-> `undoLegacy()` (isi asli `undo()`, cuma diganti nama).

**Keterbatasan yang SENGAJA diterima batch ini** (didokumentasikan sebagai
trade-off, bukan bug yang lolos tanpa sadar):
1. `previewPatternMatches()` & `listDownloadsCandidateFileNames()` (layar
   Tambah/Edit Rule & Diagnostik) TETAP baca Downloads/java.io.File walau
   mode SAF aktif -- keduanya fungsi non-suspend dipanggil sinkron dari UI;
   baca setting SAF butuh suspend. Kalau dibutuhkan, ini batch terpisah.
2. Dual Stability Guard versi SAF cuma 2 dari 3 sinyal legacy (age +
   size-delta, TANPA file-lock check) -- SAF/`ParcelFileDescriptor` tidak
   punya padanan `RandomAccessFile.tryLock()` yang konsisten lintas
   document provider.
3. §2 (cleanup ghost MediaStore) tidak dipanggil di jalur SAF -- query
   berbasis path java.io.File, tidak relevan untuk `content://`.
4. Move & undo pakai copy-lalu-hapus (konsisten dengan fallback
   `copyThenDelete` yang sudah dipakai jalur legacy), BUKAN
   `DocumentsContract.moveDocument` -- lebih portable lintas provider.

**Perubahan**: `FileSorter.kt` (perubahan besar, lihat di atas) +
`build.gradle.kts` (dependency baru `androidx.documentfile:documentfile:1.0.1`,
Protected File, edit parsial/tambah 1 baris). 2 file, tapi **DIDEKLARASIKAN
SEBAGAI ATOMIC CHANGE** (migrasi arsitektur inti) sesuai Batch Lock rule --
tidak dipecah lebih lanjut karena scan/move/undo untuk 1 mode (SAF) memang
satu kesatuan fungsional yang tidak masuk akal displit ke commit terpisah.

**Verifikasi runtime TIDAK BISA dilakukan sama sekali** (sandbox tanpa
Android SDK/device) -- **INI BATCH PALING BERISIKO SEJAUH INI**, ditandai
eksplisit di sini karena `FileSorter` adalah fungsi inti aplikasi. Preflight
statis lolos 10/10 (kurung seimbang, import benar, XML valid), TAPI itu
TIDAK sama dengan kompilasi Kotlin sukses apalagi behavior benar di
runtime. **Checklist WAJIB di HP asli sebelum dianggap stabil**:
1. Mode Downloads (TANPA pilih folder SAF) -- scan/move/undo masih persis
   seperti sebelumnya (regression check jalur legacy).
2. Mode SAF aktif: taruh file ZIP/TXT di folder kustom, scan manual,
   pastikan file pindah ke `<folder kustom>/PromptVault/<rule>/`.
3. Undo pada entry SAF -- file balik ke folder kustom asal.
4. Auto-sort background (`AutoSortWorker`) dengan SAF aktif -- pastikan
   tidak crash (worker jalan di proses terpisah dari UI, akses
   `DocumentFile`/`ContentResolver` harus tetap valid di context Application).
5. Konflik nama file (RENAME/SKIP/OVERWRITE) di folder SAF.

## v2.7.0 -- §1 Roadmap backend Fase 1/2 (HYBRID): SAF folder picker (dormant, belum dipakai FileSorter)
Keputusan user 2026-08-05: §1 SAF terlalu berisiko untuk full-replace (tidak
bisa di-compile-test di sandbox, nyentuh hampir semua fungsi inti). Approach
yang dipilih: **HYBRID** -- SAF cuma opsi TAMBAHAN, MANAGE_EXTERNAL_STORAGE
tetap jadi mekanisme default/fallback. Dipecah jadi 2 fase supaya risiko
kecil per batch (bukan satu rombakan raksasa):

- **Fase 1 (batch ini, v2.7.0)**: infrastruktur SAF picker + penyimpanan URI
  saja. TIDAK ADA perubahan ke `FileSorter.kt` sama sekali -- scan/move/undo
  TETAP 100% java.io.File seperti sekarang, untuk SEMUA user (termasuk yang
  memilih folder SAF). URI yang dipilih baru DISIMPAN, belum DIPAKAI.
- **Fase 2 (batch berikutnya, terpisah)**: `FileSorter` baca URI tersimpan --
  kalau ada & masih valid, pakai `DocumentFile` untuk scan/move/undo di folder
  itu; kalau tidak ada/tidak valid lagi, fallback ke Downloads/java.io.File
  seperti sekarang. Ini bagian paling berisiko, sengaja dipisah supaya Fase 1
  bisa dikonfirmasi jalan dulu (picker muncul, izin persist, URI tersimpan)
  sebelum logic scan/move/undo yang jauh lebih kompleks disentuh.

**Kenapa dipecah begini**: kalau Fase 1+2 digabung sekaligus dan ada bug di
manapun, tidak jelas apakah masalahnya di UI picker atau di logic scan --
menyulitkan debug tanpa akses Gradle/device. Dengan Fase 1 terisolasi (tidak
menyentuh FileSorter), risiko regresi ke fitur sortir yang sudah stabil = 0.

**Perubahan**:
- `SettingsRepository.kt`: field baru `safTreeUriFlow`/`getSafTreeUri()`/
  `setSafTreeUri()` (DataStore, nullable String, simpan `Uri.toString()`).
- `MainViewModel.kt`: expose `safTreeUri: StateFlow<String?>` +
  `setSafTreeUri()`/`clearSafTreeUri()`.
- `MainActivity.kt` (Protected File, edit parsial): launcher baru
  `ActivityResultContracts.OpenDocumentTree()` -- panggil
  `contentResolver.takePersistableUriPermission()` SEBELUM simpan URI (wajib,
  kalau tidak izin hilang begitu proses app mati). `PromptVaultRoot` dapat 1
  parameter baru `onPickSafFolder`.
- `SettingsScreen.kt`: section baru "Folder Kustom (Opsional)" -- tampilkan
  folder terpilih (decode nama dari URI) atau "Belum ada folder kustom
  dipilih (pakai Downloads)", tombol Pilih/Ganti Folder & Hapus.

File yang diubah: `SettingsRepository.kt`, `MainViewModel.kt`,
`MainActivity.kt` (parsial), `SettingsScreen.kt`. 4 file, dalam Batch Lock.
Tidak ada perubahan ke `AndroidManifest.xml` -- `OpenDocumentTree()` adalah
system picker, tidak butuh permission tambahan di manifest.

**Verifikasi runtime TIDAK BISA dilakukan** (sandbox tanpa Android
SDK/device). Preflight statis lolos 10/10. **Yang PALING PENTING
dikonfirmasi di HP asli sebelum lanjut Fase 2**: (1) tombol "Pilih Folder"
di Pengaturan memunculkan picker sistem, (2) setelah pilih folder & buka
app lagi (restart proses), nama folder masih muncul di layar Pengaturan
(bukti persisted permission benar-benar tersimpan lintas proses), (3) tombol
"Hapus, Kembali ke Downloads" mengosongkan lagi. Kalau salah satu gagal,
JANGAN lanjut ke Fase 2 sebelum ini beres -- Fase 2 bergantung total ke
fondasi ini benar.

## v2.6.0 -- §5 Roadmap backend selesai: Coroutine lifecycle & Foreground Service
Lanjutan dari v2.5.0 (§2 selesai). Urutan roadmap: §2 -> §5 -> §1 (§6 tetap
diskip, butuh akses Gradle nyata).

**Masalah**: `AutoSortWorker` (CoroutineWorker periodic via WorkManager) jalan
murni sebagai background worker biasa. Di Android 12+ ada batasan eksekusi
background yang lebih agresif -- worker yang jalan lama (scan ratusan file,
tiap kandidat ada stability-check 1 detik, lihat v2.4.0) beresiko
dijeda/dibunuh OS di device yang agresif membatasi baterai (device utama
user, Infinix custom ROM XOS, termasuk kategori ini), tanpa notifikasi
apapun ke user kenapa auto-sort kadang tidak tuntas.

**Audit coroutine lifecycle**: `scanAndSortLocked()` sudah `withContext
(Dispatchers.IO)` + `async`/`awaitAll()` (v2.4.0) -- ini sudah cooperative
cancellation gratis lewat structured concurrency kotlinx.coroutines: kalau
WorkManager memanggil `onStopped()` (constraints tidak lagi terpenuhi / OS
minta stop), `CoroutineWorker` otomatis cancel coroutine `doWork()`, dan
seluruh child coroutine di `scanAndSortLocked()` ikut ter-cancel otomatis di
titik suspensinya masing-masing (delay stability-check, I/O). **Tidak ada
bug ditemukan di sektor ini** -- tidak perlu perubahan kode untuk bagian
lifecycle-nya, murni foreground service yang jadi gap nyata.

**Fix (foreground service)**:
- File baru `worker/AutoSortNotification.kt`: notification channel
  (`IMPORTANCE_LOW`, tanpa suara, `setShowBadge(false)`) + builder
  `ForegroundInfo` (pakai `FOREGROUND_SERVICE_TYPE_DATA_SYNC` di API 29+,
  constructor 2-argumen tanpa type di API < 29).
- `AutoSortWorker.doWork()`: panggil `setForeground(...)` SEBELUM
  `sorter.scanAndSort()`. Dibungkus try-catch best-effort -- kalau OS
  menolak promosi foreground (skenario tak terduga), auto-sort TETAP lanjut
  sebagai background worker biasa, tidak menggagalkan seluruh proses.
- `PromptVaultApp.onCreate()`: panggil `AutoSortNotification.ensureChannel()`
  sekali di awal proses (idempoten) supaya channel sudah ada sebelum worker
  pertama kali butuh `setForeground()`.
- `AndroidManifest.xml` (Protected File, edit parsial): tambah permission
  `FOREGROUND_SERVICE_DATA_SYNC` (wajib sejak targetSdk 34 untuk service
  type dataSync), dan override eksplisit
  `<service android:name="androidx.work.impl.foreground.SystemForegroundService"
  android:foregroundServiceType="dataSync" tools:node="merge" />` supaya
  type-nya PASTI ter-set, bukan bergantung default manifest merge WorkManager.
- `strings.xml`: 4 string baru (nama+deskripsi channel, judul+teks
  notifikasi).

File yang diubah: `AutoSortWorker.kt`, `PromptVaultApp.kt`,
`AndroidManifest.xml`, `strings.xml` (edit parsial) + 1 file baru
(`AutoSortNotification.kt`). 5 file, dalam Batch Lock (1 modul: `worker/`
+ pendukungnya).

**Verifikasi runtime TIDAK BISA dilakukan** (sandbox tanpa Android
SDK/device). Preflight statis lolos 9/9. Yang PALING PENTING dikonfirmasi
di HP asli: (1) notifikasi "Auto-sort berjalan" benar-benar muncul saat
scan otomatis jalan (bukan cuma manual "Scan Sekarang" yang tidak lewat
worker ini), (2) tidak ada crash/`ForegroundServiceStartNotAllowedException`
di Logcat/crash log app saat worker jalan di background murni (app tidak
dibuka user sebelumnya) -- ini skenario paling beresiko untuk restriksi
Android 12+, walau secara teori dokumentasi resmi Android WorkManager +
`setForeground()` termasuk jalur yang diizinkan.

**[COMPILE-FIX 2026-08-05]** CI build v2.6.0 gagal: `processDebugMainManifest`
error `SAXParseException` -- `The string "--" is not permitted within
comments` di `AndroidManifest.xml` baris 14. Sebab: 2 komentar penjelasan
yang ditambahkan di batch §5 (izin `FOREGROUND_SERVICE_DATA_SYNC` & override
`<service>`) memakai `--` sebagai pemisah kalimat di dalam teks komentar --
valid di komentar Kotlin (`//`) tapi XML MELARANG KERAS substring `--` di
badan komentar `<!-- -->` (aturan spec XML 1.0, bukan quirk Android). Fix:
ganti `--` di kedua komentar itu jadi koma biasa, tidak ada perubahan logika
apapun. Preflight statis sebelumnya LOLOS karena kategori #8 cuma cek
validitas YAML workflow, bukan well-formedness XML manifest -- gap ini
dicatat untuk preflight_check.sh ke depan (lihat PROJECT_STATE.md).
`versionCode`/`versionName` TIDAK dibumping (build sebelumnya tidak pernah
sukses jadi APK, sama seperti pola compile-fix v2.5.0).

## v2.5.0 -- §2 Roadmap backend selesai: MediaStore ghost-file cleanup
User eksplisit minta tuntaskan SEMUA item roadmap backend yang sebelumnya
sengaja DIJEDA (§1 SAF, §2 MediaStore, §5 Foreground Service, §6 CI
dependency lock). Spec asli "BACKEND & CI/CD EXECUTABLE SPECIFICATION"
TIDAK ada teksnya di repo (cuma ringkasan 1 baris di PROJECT_STATE.md) --
user konfirmasi desain ulang dari standar Android + konteks app. Dieksekusi
BERTAHAP per item (bukan sekaligus, sesuai Batch Lock -- 4 item ini masing-
masing atomic change terpisah, beda area arsitektur). §2 duluan karena
paling mandiri & risikonya paling terukur secara statis (murni logic Kotlin,
tidak butuh Gradle/network buat verifikasi seperti §6, tidak seberat §1/§5).

**Masalah**: app pindah file lewat `java.io.File.renameTo()`/copy langsung
(BUKAN SAF/MediaStore API -- keputusan arsitektur #2 yang sudah ada di
PROJECT_STATE.md). Efek samping: index MediaStore (dipakai file manager
bawaan, app lain yang baca lewat Content Provider bukan filesystem langsung)
TIDAK otomatis update. Dua gejala: (a) file yang baru dipindah baru muncul
di app lain setelah reboot/scan manual, (b) entri "hantu" nyangkut di
MediaStore menunjuk ke path lama yang filenya sudah tidak ada.

- **Fix (a)**: `MediaScannerConnection.scanFile()` dipanggil untuk path lama
  + baru setiap kali `moveFile()` atau `undo()` sukses -- MediaStore langsung
  disuruh re-index kedua lokasi. Non-fatal by design: kalau scanFile gagal,
  pemindahan filenya SENDIRI tetap dianggap sukses (jangan sampai indexing
  kosmetik menggagalkan hasil nyata).
- **Fix (b)**: fungsi baru `cleanupGhostMediaStoreEntries()` -- query
  `MediaStore.Files` untuk baris di bawah `Downloads/PromptVault/`, cek tiap
  baris apakah file fisiknya masih ada (`File(path).exists()`), hapus baris
  yang tidak ada filenya. Dipanggil SEKALI per scan (bukan per file, jaga
  performa sesuai prinsip v2.4.0/v2.4.1), non-fatal kalau query/delete gagal.
  Pakai `MediaStore.Files.FileColumns.DATA` (deprecated API 29+ tapi tetap
  jalan untuk app dengan `MANAGE_EXTERNAL_STORAGE`, yang app ini sudah
  pakai) -- dipilih daripada migrasi ke SAF karena itu §1 yang terpisah.

File yang diubah: `FileSorter.kt` (Core File, edit parsial -- cuma tambah
2 blok kecil + 1 fungsi baru, tidak ubah logika match/rule/conflict yang
sudah ada). 1 file, jauh di bawah Batch Lock.

**Verifikasi runtime TIDAK BISA dilakukan** (sandbox tanpa Android SDK,
tidak ada device buat lihat MediaStore beneran ke-update). Preflight statis
lolos 9/9, tapi ini murni jaring pengaman sintaks -- TIDAK bisa konfirmasi
`MediaScannerConnection`/`ContentResolver.query` benar-benar berperilaku
seperti didokumentasikan di device asli. **Tolong konfirmasi setelah build:
pindahkan 1 file, cek muncul di file manager LAIN (bukan PromptVault)
tanpa reboot.**

**[COMPILE-FIX 2026-08-04]** CI build v2.5.0 gagal: `compileDebugKotlin`
error di `FileSorter.kt:272` -- "Suspend function 'add' should be called
only from a coroutine or another suspend function". Sebab: fungsi baru
`cleanupGhostMediaStoreEntries()` di atas ke-deklarasi `private fun` biasa
(lupa `suspend`), padahal isinya manggil `activityLogRepository.add()`
(suspend). Fix: tambah keyword `suspend` di deklarasinya -- pemanggilnya
(`scanAndSortLocked`) sudah suspend context, jadi aman, tidak ada
pemanggil lain yang perlu disesuaikan. HANYA 1 baris di `FileSorter.kt`
diubah, tidak ada logika lain disentuh. Static scan ulang seluruh fungsi
di file ini (semua pemanggilan `activityLogRepository.add`/
`moveHistoryRepository.*`) -- tidak ada mismatch suspend lain ditemukan.

## v2.4.4 -- Fix bug regresi v2.4.3: Snackbar hasil scan muncul berulang
User laporkan gejala nyata: tiap habis pencet "Lihat detail file yang
dilewati" (navigasi ke SkippedFilesScreen) lalu balik, Snackbar hasil scan
yang di v2.4.3 muncul lagi -- padahal scan baru tidak dijalankan.

**Root cause**: `scanFeedback` di-model StateFlow yang isinya menempel terus
di ViewModel (survive navigasi, sesuai tujuan awal), TAPI `LaunchedEffect
(scanFeedback?.eventId)` yang menampilkannya cuma "one-shot" selama
`HomeScreen` itu sendiri tetap hidup di composition. Navigation Compose
men-dispose `HomeScreen` saat pindah layar dan MEMBUAT ULANG saat balik --
instance baru itu tidak tahu event `eventId` yang sama sudah pernah
ditampilkan sebelumnya, jadi efeknya jalan lagi. Ini regresi yang lolos dari
preflight statis karena preflight tidak (dan tidak bisa) mendeteksi bug
siklus-hidup Compose seperti ini -- murni ketahuan dari laporan gejala nyata
user, sesuai proses yang benar.

- **Fix**: state "sudah dikonsumsi" dipindah ke ViewModel lewat
  `MainViewModel.consumeScanFeedback()` (set `_scanFeedback.value = null`),
  dipanggil dari `HomeScreen` SEBELUM `snackbarHostState.showSnackbar(...)`
  (bukan sesudah -- `showSnackbar` suspend sampai dismiss/timeout, kalau
  konsumsi ditunda ke situ ada celah waktu user sempat gonta-ganti layar
  sebelum Snackbar pertama kelar & re-trigger tetap bisa kejadian).
- **Efek samping yang ikut difix**: karena `scanFeedback` sekarang di-null-
  kan LEBIH AWAL dari sebelumnya, warna Snackbar (merah utk error) yang tadinya
  dibaca langsung dari `scanFeedback?.isError` bisa balik ke warna normal
  padahal Snackbar error masih tampil di layar. Ditambah `activeIsError`
  (local state di HomeScreen, di-snapshot di awal LaunchedEffect) supaya
  warna tetap konsisten selama durasi tampil Snackbar itu.

File yang diubah: `MainViewModel.kt`, `HomeScreen.kt`, `MainActivity.kt`
(wiring 1 param baru `onScanFeedbackConsumed`). 3 file, dalam Batch Lock.

**Verifikasi runtime TIDAK BISA dilakukan** (sandbox tanpa Gradle) --
preflight lolos 9/9, tapi tunggu konfirmasi kamu: pencet Scan Sekarang ->
buka Lihat Detail File yang Dilewati -> balik -> Snackbar TIDAK boleh
muncul lagi.

## v2.4.3 -- Audit sektor "feedback interaksi": Snackbar + haptic hasil Scan Sekarang
User minta audit tuntas khusus sektor feedback: apa yang diharapkan user saat
berinteraksi dengan app. Audit statis menyisir semua 8 screen + MainViewModel
untuk pola Snackbar/Toast/haptic. Temuan: RuleListScreen (hapus rule) dan
ActivityLogScreen (undo) SUDAH punya Snackbar. Tapi aksi PALING SERING dipakai
di app ini -- tombol "Scan Sekarang" di HomeScreen -- cuma update teks pasif
`lastScanSummary` di dalam card. Kalau hasil scan kali ini teksnya sama persis
dengan scan sebelumnya (mis. "Tidak ada file cocok" dua kali berturut), user
TIDAK dapat sinyal apapun bahwa scan barusan benar-benar jalan -- terasa
seperti tombol tidak merespons.

- **Fix**: `MainViewModel` sekarang expose `scanFeedback: StateFlow<ScanFeedback?>`
  terpisah dari `lastScanSummary`, dibedakan lewat `eventId` (timestamp) supaya
  tetap trigger ulang walau teks pesan identik dengan sebelumnya.
- **HomeScreen**: tambah `SnackbarHost` + haptic yang bereaksi ke `scanFeedback`
  -- `HapticFeedbackType.TextHandleMove` (halus) untuk hasil normal,
  `HapticFeedbackType.LongPress` (sama seperti pola konfirmasi destruktif di
  `VaultActionSheet`) untuk kasus error (folder Downloads tidak terbaca / izin
  bermasalah), plus warna Snackbar ikut berubah jadi `colors.error` saat error.
- **Urutan sinyal**: `_scanFeedback` sengaja di-emit PALING TERAKHIR di
  `runManualScan()`, setelah `isScanning` balik ke false -- supaya user selalu
  lihat: spinner hilang dulu, baru Snackbar muncul (bukan bertabrakan).
- **Tidak diubah** (dicek, dianggap cukup): highlight FilterChip di
  SettingsScreen sudah jadi feedback visual yang wajar untuk pilihan tema/
  interval/conflict strategy; import rule di SettingsScreen sudah punya teks
  hasil persisten di layar. Tombol "Simpan" di AddEditRuleScreen tidak diubah
  karena feedback-nya sudah implisit lewat navigasi kembali ke list (rule baru
  langsung terlihat) -- di luar scope batch ini, dicatat sebagai kandidat
  audit lanjutan di PROJECT_STATE.md kalau user minta lain kali.

File yang diubah: `MainViewModel.kt`, `HomeScreen.kt`, `MainActivity.kt` (wiring
1 baris param), `app/build.gradle.kts` (version bump). 4 file, dalam batas
Batch Lock.

**Verifikasi runtime TIDAK BISA dilakukan** (sandbox tanpa Android SDK/Gradle)
-- preflight_check.sh (kurung seimbang, delegate `by`, import, dst) LOLOS
100%, tapi tetap cuma jaring pengaman statis. Tunggu konfirmasi kamu setelah
build asli bahwa Snackbar + getaran muncul benar setelah tap "Scan Sekarang".

## [Dokumentasi] v2.4.2 dinyatakan STABLE RELEASE (2026-08-04)
Tidak ada perubahan kode/build. User konfirmasi APK sudah muncul di sidebar
Releases dan minta project dinyatakan "selesai" secara resmi. Lihat
PROJECT_STATE.md bagian "STATUS PROJECT: SELESAI / STABLE" untuk kriteria
Definition of Done dan aturan permanen sesi berikutnya (stop audit proaktif).

## v2.4.2 -- Fix CI: APK sekarang publish ke GitHub Release (bukan cuma Actions Artifact)
User cek repo, APK signed tidak muncul di sidebar Releases seperti seharusnya
(sesuai aturan proyek "GitHub Release Rule"). Audit `.github/workflows/build.yml`
konfirmasi: workflow SELAMA INI cuma pakai `actions/upload-artifact@v4` --
Actions Artifact biasa (butuh login GitHub, expired 90 hari, tidak muncul di
Releases repo), TIDAK PERNAH benar-benar publish ke GitHub Release. Ini gap
yang lolos sejak workflow pertama kali dibuat, tidak ketahuan karena preflight
lama tidak punya kategori yang mengecek ini.

- **Fix**: tambah `permissions: contents: write` di level workflow (wajib
  untuk action bisa buat Release), dan step baru `softprops/action-gh-release@v2`
  setelah step upload-artifact (artifact lama TETAP dipertahankan sebagai
  fallback, tidak dihapus) -- tag dibuat otomatis `v<versionName>`, APK
  ter-attach ke Release itu. Kalau tag versi yang sama sudah ada (re-run),
  action ini UPDATE release yang sama, bukan gagal/duplikat.
- **Preflight**: ditambah kategori #9 -- cek `build.yml` mengandung step
  publish Release (`softprops/action-gh-release`/`actions/create-release`/
  `gh release`), FAIL kalau tidak ada. Supaya gap seperti ini tidak lolos
  lagi ke rilis berikutnya.

File yang diubah: `.github/workflows/build.yml`, `scripts/preflight_check.sh`
(2 file, dalam batas Batch Lock). Tidak ada perubahan kode aplikasi.

**Verifikasi runtime TIDAK BISA dilakukan** (sandbox tanpa akses GitHub
Actions) -- step `softprops/action-gh-release@v2` adalah action pihak
ketiga yang umum dipakai & terdokumentasi, tapi tetap tunggu konfirmasi user
setelah CI jalan bahwa Release + APK benar-benar muncul di sidebar repo.

## v2.4.1 -- Kurangi write-contention SQLite saat scan paralel (lanjutan optimasi v2.4.0)
User konfirmasi v2.4.0 (scan paralel + IO dispatcher) sudah terasa cepat di
HP asli, lalu diminta lanjut fokus performa. Audit lanjutan ke jalur yang
DIPANGGIL selama scan (bukan scan-nya sendiri) menemukan bottleneck baru:

- **`ActivityLogRepository.add()` dan `MoveHistoryRepository.record()`
  memanggil `dao.trimToMax()` di SETIAP insert, tanpa terkecuali.**
  `trimToMax()` adalah `DELETE ... WHERE id NOT IN (SELECT id ... ORDER BY
  timestampMillis DESC LIMIT :maxEntries)` -- query yang scan+sort seluruh
  tabel tiap kali dipanggil. Selama scan v2.4.0 memproses banyak file
  paralel lewat `Semaphore(6)`, tiap kandidat file bisa memicu 1+ log line
  (skip reason / overlap warning / hasil pindah) -- untuk scan 300 file,
  ini berarti ratusan `trimToMax()` beruntun, masing-masing memperebutkan
  write-lock SQLite (Room menyerialkan write transaction secara internal).
  Efeknya: paralelisme yang baru ditambahkan di `FileSorter` sebagian
  "dimakan lagi" oleh serialisasi di sisi database.
- **Fix**: trim sekarang berkala, bukan tiap insert -- `AtomicInteger`
  per-instance repository, trim dijalankan tiap kelipatan
  `TRIM_CHECK_INTERVAL = 20` insert (aman dipanggil concurrent lintas
  coroutine tanpa Mutex tambahan). Konsekuensinya tabel boleh melebihi
  `MAX_ENTRIES` sampai maksimal 19 baris ekstra di antara dua trim -- tidak
  terlihat user (log/riwayat undo tetap tampil normal, cuma retensi
  membulat ke kelipatan 20), jauh lebih murah daripada trim tiap baris.

File yang diubah: `ActivityLogRepository.kt`, `MoveHistoryRepository.kt`
(2 file, dalam batas Batch Lock). Tidak ada perubahan API publik/schema,
`FileSorter`/`MainViewModel`/`AutoSortWorker` tidak perlu disentuh.

**Verifikasi runtime TIDAK BISA dilakukan** (sandbox tanpa Android
SDK/Gradle) -- murni audit statis + reasoning tentang pola concurrency
Room/SQLite. Confidence tinggi (perubahan idiomatik, isolated ke 2
repository), tapi tetap tunggu konfirmasi user setelah build CI sukses.

## v2.4.0 -- Overhaul performa scan (fokus 100% permintaan user, bukan finishing biasa)
User laporan: app "kewalahan" scan bahkan cuma dengan ratusan file di
Downloads (100-500), gejalanya freeze/lag lama, force close, DAN auto-sort
background jadi lambat/telat -- ketiganya sekaligus. Audit `FileSorter.kt`
menemukan 3 akar masalah independen yang saling memperparah:

1. **Semua I/O jalan di Main thread**: `scanAndSort()` dipanggil dari
   `MainViewModel.runManualScan()` lewat `viewModelScope.launch` (default ke
   Main dispatcher). Karena fungsi ini TIDAK PERNAH pindah dispatcher, setiap
   `File.listFiles()`, buka `RandomAccessFile` untuk cek lock, `renameTo()`,
   `copyTo()` -- semua I/O blocking sinkron -- dulunya jalan LANGSUNG di UI
   thread. Ini penyebab utama freeze & force-close (ANR). Fix: seluruh isi
   `scanAndSortLocked()` sekarang dibungkus `withContext(Dispatchers.IO)`.
2. **Urutan pengecekan terbalik**: fungsi `isLikelyStillWriting()` (delay 1
   detik + buka file handle untuk cek lock) dulu dijalankan untuk SEMUA file
   kandidat ZIP/TXT di Downloads, TERMASUK file yang tidak cocok rule
   manapun dan tidak akan pernah dipindah. Fix: cek rule match (murah,
   in-memory) sekarang jalan duluan; stability check cuma untuk file yang
   memang akan dipindah.
3. **Scan sekuensial, satu file per satu file**: `for (file in
   candidateFiles)` berarti 300 file yang lolos ke stability check = ~300
   detik (1 detik delay/file berturutan, tanpa paralelisme sama sekali).
   Fix: tiap kandidat sekarang diproses lewat `async` + `Semaphore` (batas 6
   proses bersamaan -- **asumsi teknis AI**, lihat PROJECT_STATE.md), hasil
   digabung lewat `awaitAll()` lalu diagregasi SEKUENSIAL di luar coroutine
   paralel (bukan mutable var dibagi lintas coroutine) supaya tidak perlu
   Mutex tambahan untuk `moved`/`skipped`/`overlapWarnings`.

**Tidak ada perubahan behavior/UI yang terlihat user** (pesan Log, alasan
skip, hasil scan tetap identik) -- murni performa. `ActivityLogRepository`
& `MoveHistoryRepository` sudah Room-backed sejak v2.2.0 sehingga aman
dipanggil concurrent tanpa perubahan tambahan di kedua file itu.

File yang diubah: `FileSorter.kt` saja (1 file, dalam batas Batch Lock).
`MainViewModel.kt`/`AutoSortWorker.kt` TIDAK perlu disentuh karena
`scanAndSort()` tetap `suspend fun` dengan signature sama persis --
`withContext(Dispatchers.IO)` bekerja transparan dari dispatcher pemanggil
manapun.

**Verifikasi runtime TIDAK BISA dilakukan** (sandbox Claude tanpa Android
SDK/Gradle) -- ini murni audit statis + reasoning tentang model concurrency
Kotlin coroutines. Confidence tinggi karena perubahan idiomatik & didukung
langsung oleh dokumentasi resmi kotlinx.coroutines, tapi tetap tunggu
konfirmasi user setelah build CI sukses DAN scan beberapa ratus file di HP
asli terasa jauh lebih cepat.

## v2.3.9 -- Konsistensi visual: padding seragam + animasi Onboarding
Lanjutan batch finishing (bagian "konsistensi visual" yang tadinya belum
disentuh). User konfirmasi CI v2.3.8 sukses build, lalu diaudit ulang sisi
konsistensi visual -- ditemukan 2 hal nyata:

- **Padding luar layar tidak konsisten**: separuh layar pakai `16.dp`,
  separuh `20.dp` untuk konteks yang sama (padding utama konten di bawah
  TopBar). Distandarkan ke **16dp** di semua layar (`HomeScreen`,
  `AddEditRuleScreen`, `DiagnosticsScreen`, `SettingsScreen` yang tadinya
  20dp/20dp horizontal, disamakan dengan `RuleListScreen`,
  `ActivityLogScreen`, `SkippedFilesScreen` yang sudah 16dp) -- 16dp dipilih
  karena itu keyline margin standar Material Design untuk layar ponsel
  (bukan tablet), pas untuk target device (Infinix Android 15/16).
  `OnboardingScreen` sengaja TETAP 24dp (konteks beda -- full-bleed flow
  sekali jalan, bukan layar dengan TopBar seperti yang lain).
- **`OnboardingScreen` belum ikut dapat animasi transisi state** padahal
  semua layar lain sekarang punya `Crossfade` -- step 1->2->3->4 tadinya
  potong instan. Ditambah `Crossfade` (220ms) yang membungkus ikon + judul
  + body tiap step, konsisten dengan pola yang sudah dipakai di 4 layar
  lain sejak v2.3.7.

Tidak ada perubahan logika/fitur. Murni kosmetik, resiko rendah (tidak
menyentuh modul yang sudah diaudit logic sebelumnya).

## v2.3.8 -- Fix build gagal dari v2.3.7 (animateItemPlacement + alias ikon salah)
⚠️ **v2.3.7 GAGAL BUILD di CI.** User upload log build gagal, dua bug nyata
ditemukan -- keduanya murni kesalahan Claude sendiri karena tidak ada akses
Gradle/jaringan di sandbox untuk verifikasi kompilasi asli sebelum v2.3.7
dikirim (sudah diperingatkan di catatan v2.3.7, dan benar terjadi).

- **`Modifier.animateItemPlacement()` di 3 file (`RuleListScreen`,
  `ActivityLogScreen`, `SkippedFilesScreen`) gagal kompilasi total:**
  1. Import `androidx.compose.foundation.lazy.animateItemPlacement` yang
     dipakai kemarin SALAH -- fungsi ini bukan top-level function yang bisa
     di-import, melainkan member extension dari `LazyItemScope` (otomatis
     tersedia di dalam lambda `items { }`, tanpa perlu import sama sekali).
     Error: "Unresolved reference: animateItemPlacement" di baris import.
  2. Fungsi ini juga ber-anotasi `@ExperimentalFoundationApi` -- tanpa
     opt-in eksplisit, Kotlin menolaknya sebagai ERROR (bukan cuma
     warning). Fix: hapus import yang salah, tambah
     `@OptIn(ExperimentalFoundationApi::class)` di ketiga fungsi Composable
     yang memakainya.
- **Alias ikon `Rule` di `RuleListScreen` (fix tabrakan nama versi
  sebelumnya) ternyata salah juga:** `Icons.Filled.Rule` adalah *extension
  property*, jadi alias `import ... as RuleIcon` tetap butuh receiver-nya
  (`Icons.Filled.RuleIcon`), bukan `RuleIcon` polos -- ini yang bikin error
  "receiver type mismatch". Daripada bergantung ke alias yang gampang salah
  lagi ke depan, ikon empty-state di `RuleListScreen` diganti total ke
  `Icons.Filled.PlaylistAdd` (tidak collide dengan `data.Rule`, tidak perlu
  alias sama sekali).
- Tidak ada perubahan fitur/UI baru di rilis ini -- murni perbaikan supaya
  v2.3.7 (fix izin legacy + empty state + animasi) benar-benar bisa di-build.

## v2.3.7 -- Finishing batch: fix izin legacy (Android 8-10) + UI polish pertama
User konfirmasi regresi Home v2.3.1 sudah normal, lalu minta lanjut tahap
"finishing": audit menyeluruh + robustness + polish UI, digabung satu ZIP.

**Robustness -- izin runtime Android 8-10 (API 26-29), sebelumnya sengaja
ditunda, sekarang dibenerin atas pilihan user:**
- `hasManageStoragePermission()` di `MainActivity.kt` sebelumnya hardcode
  `true` untuk seluruh rentang SDK di bawah 30, padahal `minSdk = 26`.
  Sekarang benar-benar mengecek `ContextCompat.checkSelfPermission()` untuk
  `READ_EXTERNAL_STORAGE` (dan `WRITE_EXTERNAL_STORAGE` khusus API <= 28,
  sesuai `maxSdkVersion` di manifest).
- Ditambah `ActivityResultLauncher` (`RequestMultiplePermissions`) di
  `MainActivity` supaya device API 26-29 langsung dapat dialog izin sistem
  saat menekan "Buka Pengaturan Izin", bukan cuma dilempar ke halaman
  Setelan Aplikasi umum seperti sebelumnya.
- `PermissionGate` dapat tombol fallback tambahan "Izin ditolak permanen?
  Buka Pengaturan Aplikasi" (hanya tampil di API < 30) untuk kasus user
  sudah pernah menolak dialog izin dan Android tidak akan menampilkannya
  otomatis lagi.
- Ditambah auto-recheck status izin lewat `DisposableEffect` +
  `Lifecycle.Event.ON_RESUME`, supaya begitu user balik dari Setelan
  (baik alur API 30+ maupun API 26-29), status langsung ke-refresh tanpa
  wajib pencet tombol "cek ulang" manual (tombolnya tetap ada sebagai
  fallback).

**UI polish -- empty state konsisten:**
- Komponen baru `ui/components/EmptyState.kt`: ikon bulat bertema warna
  aksen + judul + pesan, menggantikan `Text()` polos yang sebelumnya gaya
  beda-beda di tiap layar (padding top tidak konsisten, tanpa ikon).
- Dipasang di `RuleListScreen` (accent hijau/primary, 2 varian pesan: rule
  kosong total vs hasil pencarian kosong), `ActivityLogScreen` tab Log &
  tab Undo (accent amber/tertiary), `SkippedFilesScreen` (accent
  stamp/secondary).

**UI polish -- animasi:**
- `Crossfade` (220ms) untuk transisi kosong<->berisi konten di keempat
  layar di atas, supaya tidak lagi potong instan saat state berubah.
- `Modifier.animateItemPlacement()` di semua `LazyColumn` (daftar rule,
  log aktivitas, riwayat undo, file dilewati) supaya item yang
  bertambah/berkurang/pindah posisi (mis. reorder prioritas rule)
  beranimasi halus, bukan lompat tiba-tiba.
- Transisi fade+slide (`enterTransition`/`exitTransition`/
  `popEnterTransition`/`popExitTransition`, ~200ms) di `NavHost` untuk
  semua perpindahan layar -- sebelumnya navigasi antar layar potong instan
  tanpa animasi sama sekali, kontras dengan bagian lain app yang sudah
  banyak animasi kecil (press-scale, segmented control).

**Perubahan arsitektur kecil:**
- `RuleCard` (`ui/components/RuleCard.kt`) sekarang menerima parameter
  `modifier: Modifier = Modifier` (diteruskan ke `VaultCard` internal).
  Sebelumnya tidak ada -- wajib ditambah supaya `RuleListScreen` bisa
  memasang `animateItemPlacement()` langsung ke card yang sebenarnya,
  bukan ke wrapper kosong. Konvensi ini sekarang jadi standar untuk
  komponen list-item baru ke depannya (lihat catatan di
  `PROJECT_STATE.md`).

**Catatan verifikasi:** perubahan sudah lolos `preflight_check.sh` +
review manual menyeluruh (cross-check semua call-site yang terdampak
perubahan signature `RuleCard`/`PromptVaultRoot`/`hasManageStoragePermission`).
Belum di-build & dijalankan nyata di device pada sesi ini (tidak ada akses
jaringan Gradle di sandbox Claude) -- mohon konfirmasi hasil build CI +
tampilan di HP setelah update.

## v2.3.6 -- Catatan penutup: audit "pematangan fitur" selesai total
Tidak ada perubahan kode fungsional. Rilis ini murni menutup batch audit
yang diminta user ("stop nambah fitur, fokus bersihkan kecacatan logika")
dengan mencatat hasil akhir di `PROJECT_STATE.md`:

- Dua modul terakhir yang belum diperiksa (`data/db/` -- Room DAO/Entity/
  Converters/AppDatabase/Repository, dan `ui/theme/` -- Color/Shapes/Theme/
  Type, termasuk verifikasi wiring toggle Terang/Gelap/Ikuti Sistem) sudah
  diaudit. **Tidak ada bug ditemukan** di keduanya.
- Dengan ini SELURUH source code app sudah diperiksa modul per modul sejak
  v2.3.3: file-move core, semua layar UI + komponen, worker lifecycle,
  database, theme. Total 3 bug nyata ditemukan & diperbaiki di sepanjang
  batch ini -- lihat entri v2.3.3, v2.3.4, v2.3.5 di bawah untuk detail.
- Catatan di `PROJECT_STATE.md` diperbarui supaya sesi Claude berikutnya
  tidak perlu mengulang audit dari nol.

## v2.3.5 -- Pembersihan logika: worker lifecycle (AutoSortWorker + boot receiver)
Lanjutan batch pematangan fitur, audit mendalam ke `AutoSortWorker`,
`WorkScheduler`, `BootCompletedReceiver`, `PromptVaultApp`. Dua bug
korektnes nyata ditemukan & diperbaiki:

- **`AutoSortWorker.doWork()` sebelumnya menelan SEMUA exception diam-diam
  dan selalu `Result.retry()` tanpa batas.** Kalau penyebabnya permanen
  (mis. izin `MANAGE_EXTERNAL_STORAGE` dicabut user dari Setelan Android),
  worker retry setiap periode SELAMANYA tanpa pernah berhasil -- boros
  baterai, dan user tidak pernah tahu kenapa karena nol baris masuk Log
  Aktivitas. Sekarang: kegagalan level-worker selalu dicatat ke Log
  Aktivitas dulu, dan `SecurityException` (khas izin dicabut) dianggap
  permanen -> `Result.failure()` (tidak retry sia-sia). Error lain (mis.
  I/O sementara) tetap `Result.retry()` seperti semula.
- **`WorkScheduler.rescheduleFromSavedSettings()` yang dipanggil dari
  `BootCompletedReceiver` berisiko tidak selesai sebelum proses app
  dimatikan Android.** Fungsi lama membuka coroutine sendiri secara
  fire-and-forget; `onReceive()` kembali seketika, dan khususnya saat boot
  (proses baru dibuat cuma untuk broadcast ini) Android boleh mematikan
  proses SEBELUM coroutine sempat baca DataStore + enqueue WorkManager --
  auto-sort bisa gagal terjadwal ulang setelah reboot di sebagian
  device/timing, padahal "survive reboot" adalah fitur inti yang
  dijanjikan. Fix: fungsi sekarang `suspend fun` biasa; `BootCompletedReceiver`
  memakai `goAsync()` supaya proses ditahan hidup sampai reschedule
  benar-benar selesai. `PromptVaultApp.onCreate()` tidak butuh `goAsync()`
  (proses app sudah pasti hidup di titik itu), tetap fire-and-forget lewat
  coroutine scope miliknya sendiri.
- Tidak ada perubahan UI/visual, tidak ada fitur baru.

## v2.3.4 -- Pembersihan logika: "Timpa rule?" sekarang benar-benar menimpa
Lanjutan batch pematangan fitur, hasil audit menyeluruh layar UI & komponen
(`AddEditRuleScreen`, `RuleListScreen`, `ActivityLogScreen`, `SettingsScreen`,
`DiagnosticsScreen`, `SkippedFilesScreen`, `OnboardingScreen`, semua
komponen di `ui/components/`). Satu bug korektnes nyata ditemukan & diperbaiki:

- **Dialog konfirmasi "Pattern sudah dipakai rule X. Timpa rule tersebut?"
  sebelumnya TIDAK benar-benar menimpa apa pun.** Rule baru disimpan dengan
  id acak baru, rule lama yang duplikat tetap ada -- hasilnya dua rule
  dengan pattern identik hidup berdampingan, padahal user sudah bilang
  "iya, timpa". `RuleRepository` sekarang punya `upsertRule(rule, removeRuleId)`
  yang menghapus rule lama DAN menyimpan rule baru dalam satu operasi
  baca-ubah-simpan atomik (bukan dua panggilan terpisah yang berisiko race
  di DataStore). `AddEditRuleScreen` hanya mengirim `removeRuleId` untuk
  kasus DuplicatePattern -- kasus OverlapsWithOthers TETAP menyimpan
  keduanya berdampingan (memang begitu desainnya: urutan prioritas yang
  menentukan pemenang, bukan salah satu dihapus).
- Semua layar/komponen UI lain diperiksa satu per satu -- tidak ditemukan
  kecacatan logika lain. Tidak ada perubahan visual, tidak ada fitur baru.

## v2.3.3 -- Pembersihan logika: race condition scan manual vs auto-scan
Batch pematangan fitur (bukan fitur baru), hasil audit menyeluruh kode inti
atas permintaan user "fokus pematangan fitur & bersihkan kecacatan logika
sampai ke akar". Satu bug korektnes nyata ditemukan & diperbaiki:

- **`FileSorter.scanAndSort()` sekarang diserialisasi lewat `Mutex` bersama**
  (companion object, dibagi lintas semua instance `FileSorter` dalam proses
  yang sama). Sebelumnya, scan manual (tombol "Scan Sekarang" di
  `MainViewModel`) dan auto-scan latar belakang (`AutoSortWorker` via
  WorkManager) masing-masing membuat instance `FileSorter` sendiri tanpa
  koordinasi apa pun. Kalau keduanya kebetulan jalan bersamaan, dua proses
  bisa mencoba memindahkan file Downloads yang sama di saat yang sama --
  proses yang kalah race pada `File.renameTo()` tercatat sebagai "Gagal
  dipindahkan" di Log Aktivitas, padahal file itu sebenarnya sudah aman
  dipindahkan oleh proses yang menang. Sekarang panggilan kedua otomatis
  menunggu giliran (bukan gagal), lalu scan ulang dengan kondisi folder yang
  sudah terbaru.
- Tidak ada perubahan UI/visual, tidak ada fitur baru. `undo()` sengaja TIDAK
  ikut dikunci mutex yang sama di batch ini (di luar scope race condition
  yang dilaporkan) -- kalau ke depan ada gejala konflik undo-vs-scan
  berbarengan, itu trigger untuk batch terpisah.

## v2.3.2 -- Persiapan lanjut sesi lain: PROJECT_STATE.md & FILE_MANIFEST.txt
Tidak ada perubahan kode/perilaku app. Murni dokumentasi supaya sesi Claude
berikutnya bisa lanjut tanpa kehilangan konteks.

- **`PROJECT_STATE.md` (baru)** -- versi/batch terakhir, status tiap bagian
  roadmap backend (mana yang selesai vs sengaja dijeda + trigger kapan
  lanjut), struktur package, keputusan arsitektur utama, dan riwayat insiden
  kronologis lengkap (termasuk insiden regresi v2.3.0→v2.3.1 kemarin, ditulis
  detail supaya tidak terulang).
- **`FILE_MANIFEST.txt` (baru)** -- snapshot daftar file yang ditrack.
- `README.md` & `MAINTENANCE.md` diperbarui untuk merujuk 2 file baru ini di
  alur onboarding sesi baru.

## v2.3.1 -- FIX REGRESI: layar Home terpotong/ketumpuk setelah redesign v2.3.0
⚠️ Peringatan: v2.3.0 memasukkan 2 bug yang membuat tombol "Scan Sekarang" dan
menu di bawahnya hilang dari layar (dilaporkan lewat screenshot). Keduanya
sudah diperbaiki, tanpa mengubah desain visual yang sudah disepakati:

1. **`VaultCard` (bug utama)** -- implementasi gradient di v2.3.0 salah pakai
   `Modifier.fillMaxSize()` di dalam Box pembungkus. Karena Surface aslinya
   wrap-content, ini membuat kartu "Rule aktif / Auto-scan" merebut SISA
   SELURUH tinggi layar, mendorong tombol Scan & menu ke luar area yang
   terlihat. Diperbaiki: gradient sekarang digambar langsung via
   `Modifier.background(brush, shape)` pada Surface itu sendiri, tanpa Box
   tambahan -- kartu kembali mengikuti ukuran kontennya seperti semula.
2. **`AndroidManifest.xml` -- `MainActivity` tidak punya `launchMode`.**
   Tanpa ini, membuka app dari launcher saat instance lama masih berjalan di
   background (umum terjadi di XOS) berisiko membuat instance Activity BARU
   menumpuk di atas yang lama dalam task yang sama, menyebabkan layar terlihat
   "dobel" dengan konten terpotong. Ditambahkan `android:launchMode="singleTask"`
   supaya app selalu memakai satu instance Activity yang sama.
- Tidak ada perubahan desain/warna dari v2.3.0 -- ini murni perbaikan bug.

## v2.3.0 -- Redesign Visual: variasi aksen & kedalaman (murni visual, nol perubahan logika)
Respons atas feedback "desain terlalu monoton, bikin mata cepat lelah". SEMUA
perubahan di bawah murni tampilan -- tidak ada file logika/data/worker yang
disentuh.

- **4 warna aksen dipakai bergantian** di menu Home (sebelumnya nyaris semua
  hijau): Kelola Rule = hijau (Pine/PineGlow), Riwayat = amber, Pengaturan =
  aksen BARU "Slate" (biru batu tenang), Diagnostik = merah (error/Rust).
- **Peran warna Material3 yang sebelumnya kosong** (`primaryContainer`,
  `secondaryContainer`, `tertiaryContainer`, `errorContainer`, `outlineVariant`,
  `inverseSurface`, dst.) sekarang diisi eksplisit dari palet brand sendiri --
  sebelumnya diam-diam jatuh ke default ungu Material bawaan kalau ada
  komponen yang memakainya.
- **Kartu (`VaultCard`)** kini gradient vertikal sangat halus (bukan warna
  solid rata) supaya terasa berlapis/"bernapas", dipakai otomatis di semua
  layar yang pakai VaultCard (Home, Log, Rule, dst.) karena ini komponen
  bersama.
- **Chip ikon di menu list** kini gradient + bayangan lembut senada warna
  aksennya (bukan kotak warna flat), memberi sedikit kedalaman tanpa
  berlebihan.
- **Latar Home** diberi wash gradient tipis di bagian atas.
- **Tombol "Scan Sekarang"** sekarang gradient hangat (Stamp -> Amber),
  jadi titik fokus visual yang lebih jelas dibanding sebelumnya (blok
  oranye datar).
- Kartu ringkasan ("Rule aktif" / "Auto-scan") ditambah ikon kecil
  berwarna di depan tiap baris untuk penanda visual yang lebih cepat dibaca.
- Tidak ada perubahan pada `MainViewModel`, `FileSorter`, Room, WorkManager,
  atau CI -- murni file di `ui/theme` dan `ui/components`/`ui/screens/HomeScreen.kt`.

## v2.2.1 -- Batch 2: File Writing Stability & Temp-File Filter (§4)
- **`isLikelyStillWriting()` sekarang "Dual Stability Guard"**: sebelumnya
  cuma cek `lastModified()`. Sekarang tambah 2 sinyal lagi -- ukuran file
  diverifikasi tidak berubah dalam jeda 1 detik, lalu dicoba `FileChannel
  .tryLock()` untuk deteksi apakah masih dikunci proses lain (downloader/
  browser yang belum selesai flush ke disk). Kalau salah satu gagal, file
  ditunda ke scan berikutnya -- bukan dipaksa pindah dalam kondisi berisiko.
- **Filter file sementara/partial-download**: file berakhiran `.crdownload`,
  `.tmp`, `.part`, `.download`, `.downloading` sekarang TIDAK PERNAH masuk
  daftar kandidat sama sekali (bukan cuma "ditunda"), dicek dari nama
  lengkap file (bukan cuma ekstensi Kotlin) supaya pola akhiran ganda
  seperti `prompt.zip.crdownload` ikut tertangkap.
- Tidak ada perubahan pada `MoveOutcome`, `ScanResult`, atau API publik
  `FileSorter` lain -- `MainViewModel` tidak perlu disentuh.

## v2.2.0 -- Batch 1: Migrasi ActivityLog & MoveHistory ke Room SQLite
Batch pertama dari roadmap backend spec (SAF, MediaStore sync, Room, file
stability, coroutine lifecycle, CI/CD). Batch ini KHUSUS §3 (Room DB), sisanya
menyusul di batch terpisah (anti "rombak total" sekali jalan).

- **`ActivityLogRepository` & `MoveHistoryRepository`** kini disimpan di Room
  SQLite (tabel `activity_log` & `move_history`), bukan lagi JSON blob di
  DataStore. Alasan: decode ulang JSON ratusan/ribuan baris tiap ada 1 entri
  baru jadi lambat & boros memori seiring riwayat menumpuk.
- **`SettingsRepository` & `RuleRepository` TETAP di DataStore** -- keduanya
  kecil (key-value ringan), tidak ada alasan dipindah. Sesuai batas scope
  yang disepakati.
- **API publik kedua repository TIDAK BERUBAH** (`logFlow`, `add`, `clear`,
  `historyFlow`, `record`, `markUndone`, `getUndoableEntries`) -- artinya
  `MainViewModel`, `FileSorter`, dan `AutoSortWorker` tidak perlu disentuh
  sama sekali. Nol risiko regresi di layer UI/business logic.
- Penambahan `androidx.room` (runtime + ktx + compiler via KSP) dan plugin
  `com.google.devtools.ksp` di `build.gradle.kts` (root & `app/`).
- **Trim otomatis** tetap dipertahankan: log dipangkas ke 500 baris terbaru,
  riwayat undo ke 200 baris terbaru -- sekarang lewat query SQL `DELETE ...
  NOT IN (...)`, bukan `.take()` di memori.
- **Data lama di DataStore TIDAK dimigrasikan** ke Room (disepakati: bukan
  data kritis, tidak urgent). Konsekuensinya: setelah update ke versi ini,
  tab "Log" dan "Undo Pemindahan" akan kosong lagi untuk sekali ini saja.
  File yang SUDAH dipindah sebelumnya tetap aman di lokasi barunya --
  hanya riwayatnya di tab Undo yang tidak lagi tampil.

## v2.1.4 -- Konsolidasi Maintainability (final pass)
- **`scripts/preflight_check.sh`** -- semua 7 audit statis yang sebelumnya
  cuma tertulis sebagai command manual di `MAINTENANCE.md` sekarang jadi
  SATU script executable (`bash scripts/preflight_check.sh`). Konsisten,
  tidak perlu direkonstruksi ulang tiap sesi, exit code jelas (0=aman, 1=ada
  masalah)
- **Panduan onboarding sesi baru** di `MAINTENANCE.md` & `README.md`: cara
  tercepat Claude di sesi manapun dapat konteks penuh project ini adalah
  `web_fetch` langsung `CHANGELOG.md`/`MAINTENANCE.md` dari repo publik
  GitHub, TANPA perlu minta user upload ZIP ulang -- hemat waktu & token
- `README.md` dirombak jadi pintu masuk yang jelas: link repo, daftar
  dokumen, instruksi eksplisit "lanjutkan sesi baru"

## v2.1.3 -- Fix compile error SettingsScreen (bukti CI logging-nya sekarang jalan)
- **Ini pembuktian nyata perbaikan CI di v2.1.1/v2.1.2 berhasil**: kali ini
  log kegagalan yang ter-upload berisi error compile ASLI dan jelas:
  `e: SettingsScreen.kt:56:9 Functions which invoke @Composable functions
  must be marked with the @Composable annotation`
- Root cause: fungsi lokal `chipColors()` di dalam `SettingsScreen` manggil
  `FilterChipDefaults.filterChipColors(...)` (fungsi `@Composable`) tapi
  `chipColors()`-nya sendiri lupa ditandai `@Composable`. Sudah diperbaiki.
- Diaudit ulang seluruh proyek untuk pola yang sama (fungsi lokal manggil
  API `@Composable` tanpa anotasi) -- cuma satu kejadian, sudah bersih.
  Ditambahkan ke `MAINTENANCE.md` poin 7 sebagai pola bug baru yang dicek
  otomatis ke depannya.

## v2.1.2 -- Fix CI (pipefail masking + diagnostik APK hilang)
- **Root cause "cp: cannot stat app-release.apk"**: step `assembleRelease`
  di v2.1.1 pakai `... 2>&1 | tee file.log` TANPA `set -o pipefail`. Di bash,
  exit code sebuah pipeline ikut command TERAKHIR (`tee`, yang selalu
  sukses), bukan `gradlew`. Akibatnya kalau gradlew gagal, GitHub Actions
  tetap menganggap step itu SUKSES dan lanjut ke step berikutnya (rename
  APK), yang jelas gagal karena APK-nya memang tidak pernah dihasilkan
- Semua step yang pakai `| tee` sekarang diawali `set -euo pipefail`
- `Decode keystore` sekarang memverifikasi keystore benar-benar valid
  (non-kosong + bisa dibuka `keytool -list`) SEBELUM lanjut build, dengan
  pesan error jelas kalau secret salah/kosong
- Step diagnostik baru yang SELALU jalan: `ls -la` isi folder output APK,
  supaya kalau nama file ternyata beda dugaan (mis. `app-release-unsigned.apk`
  karena signing tidak terpasang), langsung ketahuan dari log
- Pencarian APK sekarang dinamis (`find ... -name "*.apk"`), bukan hardcode
  nama file, dan otomatis warning kalau APK yang ketemu tidak bertanda tangan

## v2.1.1 -- Fix CI (Gradle version mismatch + logging yang gak kepakai)
- **Root cause build v2.1.0 gagal**: runner GitHub Actions memakai Gradle
  9.6.1 (sangat baru), tidak kompatibel dengan AGP 8.5.2 yang dipakai project
  ini (resmi cuma didukung sampai ~Gradle 8.9). CI sekarang generate Gradle
  Wrapper terkunci ke versi 8.9 di awal job, semua langkah pakai `./gradlew`
- **Fix logging CI yang ternyata gak kepakai**: perbaikan "auto-upload log
  kegagalan" di v2.0.1 ternyata cuma menangkap laporan deprecation warning,
  BUKAN error compile asli (yang dicetak ke konsol/stdout, bukan ke file
  report). Sekarang output tiap langkah penting di-redirect ke file log lewat
  `tee` dan itu yang di-upload -- baris `e: file:///...` (lokasi error
  sesungguhnya) sekarang benar-benar ke-capture

## v2.1.0 -- Dark Mode Ultra Premium
- Skema gelap didesain dari nol (bukan invert warna terang): 3 lapisan
  permukaan (background hampir hitam OLED, surface, surfaceVariant "raised"),
  aksen dicerahkan (PineGlow/StampGlow/AmberGlow) biar tetap hidup di gelap
- Pengaturan tema baru: Ikuti Sistem / Terang / Gelap (tersimpan permanen)
- **Refactor besar**: HAMPIR SEMUA komponen & layar sebelumnya hardcode warna
  literal terang langsung (bukan lewat `MaterialTheme.colorScheme`), yang
  berarti dark mode tidak akan berfungsi kalau tidak dibenahi. Semua sudah
  diganti ke referensi theme-aware -- lihat `MAINTENANCE.md` poin 6 untuk cara
  cek pola ini ke depannya
- Status bar & nav bar edge-to-edge otomatis ikut terang/gelap sistem

## v2.0.1 -- Maintainability Pass
- CI dipecah: compile-check cepat dulu (fail fast, hitungan detik) sebelum
  proses assembleRelease yang lambat (signing, packaging)
- Log build otomatis jadi artifact yang bisa diunduh kalau ada langkah CI
  yang gagal -- tidak perlu lagi copy-paste manual
- Tambah `CHANGELOG.md`, `TROUBLESHOOTING.md`, `MAINTENANCE.md` -- dokumentasi
  hidup yang jadi jaring pengaman & konteks lintas-sesi
- Audit ulang seluruh kode untuk pola bug yang sudah pernah terjadi (import
  `weight`/`align` salah, delegate `by` tanpa `getValue`/`setValue`)
- Tambah `@OptIn(ExperimentalMaterial3Api::class)` di `SettingsScreen` (jaga-jaga
  untuk `FilterChip`, mencegah potensi compile error tergantung versi Material3)

## v2.0.0
- Fix build gagal v1.9.0 (root cause: import `weight` salah + `getValue` hilang)
- Multi-pattern per rule (dipisah koma)
- Filter ukuran file min/max per rule
- Strategi konflik nama file (Ganti nama otomatis / Lewati / Timpa)

## v1.9.0
- Polish "Apple-style": large title, grouped list ala Settings iOS,
  action sheet dari bawah, segmented control, haptic feedback, animasi tekan
- **(build ini yang gagal, diperbaiki di v2.0.0)**

## v1.8.0
- Prioritas rule eksplisit + reorder naik/turun
- Exclude pattern per rule
- File-stability check (jangan pindahkan file yang masih ditulis/didownload)

## v1.7.0
- Fix glyph panah unicode `→` yang render jadi `'n` di font monospace
  (diganti Icon Compose asli)
- Penamaan artifact/APK CI dibuat dinamis dari `versionName`, bukan manual

## v1.6.0
- Audit navigasi: top bar + tombol back konsisten di semua layar
- Splash screen, edge-to-edge, snackbar feedback aksi

## v1.5.0
- Tema visual "Manifest Arsip": kraft/pine/stamp, tipografi monospace,
  VaultCard signature, ikon app baru

## v1.4.0
- Live preview pattern rule terhadap isi Downloads nyata
- Detail file dilewati per-scan dengan alasan spesifik
- Diagnostik: sample nama file asli di Downloads

## v1.3.0 (baseline awal iterasi lanjutan)
- Undo pemindahan file
- Interval auto-scan bisa diatur (15/30/60/120/240 menit)
- Peringatan rule tumpang tindih
- Backup/export & import rule (JSON)
- Pencarian/filter rule
- Konfirmasi pattern duplikat
- Layar Diagnostik (status WorkManager)
- Unit test dasar (GlobMatcher, RuleOverlapChecker)
