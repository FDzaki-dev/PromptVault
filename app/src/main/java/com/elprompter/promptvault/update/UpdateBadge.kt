package com.elprompter.promptvault.update

/**
 * [Batch 1.0.123] Isi lencana pembaruan di baris judul Beranda. Murni (tanpa Android dan tanpa jaringan) supaya aturan
 * peralihannya bisa diuji di JVM; semua I/O ada di `MainViewModel`.
 *
 * Sebelumnya lencana hanya dua keadaan (ada rilis baru / kosong), jadi saat versi terpasang sudah terbaru ruangnya kosong dan
 * tidak terlihat bedanya dengan "belum dicek". Sekarang tiga keadaan:
 * - [Unknown]: belum ada jawaban pasti dari GitHub (baru dibuka, jaringan belum siap, galat, rilis tanpa APK): tidak tampil.
 * - [Available]: ada rilis lebih baru lengkap dengan APK: lencana "Update vX".
 * - [Latest]: GitHub menjawab pasti bahwa versi terpasang sudah terbaru: lencana centang "Versi terbaru", tetap tampil sampai
 *   jawaban pasti berikutnya menyatakan ada rilis lebih baru.
 */
sealed interface UpdateBadge {

    /** Belum ada jawaban pasti; lencana tidak ditampilkan (tidak boleh mengaku "terbaru" tanpa bukti). */
    data object Unknown : UpdateBadge

    /** Ada rilis [version] yang lebih baru dari versi terpasang dan APK-nya sudah terunggah. */
    data class Available(val version: String) : UpdateBadge

    /** Versi terpasang sudah terbaru (jawaban pasti GitHub). */
    data object Latest : UpdateBadge

    companion object {
        /**
         * Isi lencana sesudah [result] diterima, dihitung dari isi [current]. Hanya jawaban pasti
         * ([UpdateCheckResult.UpdateAvailable], [UpdateCheckResult.UpToDate]) yang mengubah lencana; hasil lain (sedang memeriksa,
         * rilis tanpa APK, galat) mempertahankan isi terakhir supaya lencana tidak berkedip saat jaringan putus atau GitHub
         * membatasi laju.
         */
        fun after(current: UpdateBadge, result: UpdateCheckResult): UpdateBadge = when (result) {
            is UpdateCheckResult.UpdateAvailable -> Available(result.latestVersion)
            is UpdateCheckResult.UpToDate -> Latest
            UpdateCheckResult.Checking, is UpdateCheckResult.NoApkAsset, is UpdateCheckResult.Error -> current
        }
    }
}
