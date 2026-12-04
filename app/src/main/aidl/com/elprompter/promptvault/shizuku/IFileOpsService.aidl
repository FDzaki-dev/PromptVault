package com.elprompter.promptvault.shizuku;

// Kontrak IPC ke proses UserService yang dijalankan Shizuku (UID shell/adb,
// atau root -- tergantung backend Shizuku aktif di device user), TERPISAH
// dari proses app ini dan TIDAK terikat sandbox Scoped Storage biasa.
// Semua path adalah path filesystem absolut polos (bukan content:// URI) --
// proses Shizuku memakai java.io.File langsung, bukan SAF/ContentResolver.
//
// [Fitur baru 2026-08-17, integrasi Shizuku] Lihat FileOpsUserService.kt
// (implementasi Stub, jalan di proses Shizuku) & ShizukuManager.kt (binder
// lifecycle di proses app) & FileSorter.kt (pemakai, jalur tujuan Shizuku).
interface IFileOpsService {
    boolean ping();
    boolean exists(String path);
    boolean isDirectory(String path);
    // HANYA dipakai untuk subfolder RULE di dalam root yang SUDAH ADA --
    // FileSorter SENGAJA tidak pernah memanggil ini untuk folder ROOT tujuan
    // kustom (lihat FileSorter.resolveShizukuRuleDestinations & permintaan
    // eksplisit user 2026-08-17: root TIDAK PERNAH dibuat otomatis).
    boolean mkdirs(String path);
    boolean moveFile(String srcPath, String destPath);
    boolean deleteFile(String path);
    long fileLength(String path);
    void destroy();

    // Batch 1.0.40/1.0.41, tab Diagnostik: pengumpulan SEKALI JALAN (snapshot, BUKAN
    // streaming). Method BARU sengaja ditaruh PALING AKHIR supaya nomor transaksi
    // method lama tidak bergeser. Perintah di sisi service di-hardcode (whitelist:
    // hanya logcat -d untuk satu pid), tidak ada eksekusi perintah bebas dari app.
    // Keluaran DISARING di service (hanya peringatan/error dan status app sendiri,
    // lihat DiagnosticCommands.isAppStatusLine) lalu dibatasi ukurannya (batas
    // transaksi Binder ~1 MB). null = argumen ditolak (pid <= 0 atau nama paket
    // tidak valid). Batch 1.0.41: parameter packageName ditambah, collectPermissionDump
    // dihapus (user hanya mau satu tombol logcat).
    String collectLogcat(int pid, int maxLines, String packageName);

    // Batch 1.0.101: instal APK diam-diam, TRANSFER PER POTONGAN lewat Binder (menggantikan installApk(fd) Batch 1.0.99:
    // fd berkas cacheDir app yang dikirim ke proses shell tidak terbukti bisa dibaca, dan galat bacanya tertelan).
    // installBegin(size) menjalankan `cmd package install -r -S <size>` (perintah di-hardcode di service, tidak ada
    // perintah bebas dari app) dan membalas "OK" atau "FAIL: <rincian>"; installWrite mengalirkan satu potongan ke stdin
    // (false = pipa putus/waktu habis, rincian ada di installFinish); installFinish menutup stdin, menunggu, lalu membalas
    // "OK" HANYA bila exit 0 dan baris Success, selain itu "FAIL: <keluaran mentah>". Method BARU di PALING AKHIR.
    String installBegin(long size);
    boolean installWrite(in byte[] chunk);
    String installFinish();

    // Batch 1.0.76: collectPermissionDump (dumpsys perizinan, Batch 1.0.74) dihapus atas permintaan user (hanya butuh
    // indikator izin Shizuku di layar). Method itu method TERAKHIR, jadi nomor transaksi method lain tidak bergeser.
}
