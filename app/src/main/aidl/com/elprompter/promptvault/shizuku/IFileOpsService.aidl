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

    // Batch 1.0.74, tab Shizuku: snapshot perizinan app (SEKALI JALAN, baca-saja) = `dumpsys package <paket>`
    // lalu `cmd appops get <paket>`. Ditaruh PALING AKHIR (nomor transaksi method lama tidak bergeser).
    // Perintah di-hardcode di service (whitelist), hanya argumen nama paket yang divalidasi regex.
    // null = nama paket tidak valid. Kegagalan tak terduga dikembalikan sebagai stacktrace mentah.
    String collectPermissionDump(String packageName);
}
