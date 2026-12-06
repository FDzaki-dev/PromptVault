package com.elprompter.promptvault.update

/**
 * [Batch 1.0.121] Kebijakan cek pembaruan SENYAP (lencana "Update vX" di Beranda): kapan cek boleh diulang, berapa kali
 * mencoba lagi saat gagal sementara, dan hasil mana yang dianggap jawaban pasti. Murni (tanpa Android dan tanpa jaringan)
 * supaya bisa diuji di JVM; semua I/O ada di `MainViewModel.refreshUpdateSilently`.
 *
 * Latar belakang: sebelum Batch 1.0.121 cek hanya jalan SEKALI per proses, tanpa percobaan ulang, dan semua hasil selain
 * "ada update" dibuang diam-diam. Jaringan yang belum siap saat aplikasi dibuka, batas laju GitHub (60/jam tanpa token),
 * rilis yang APK-nya belum terunggah, atau proses yang hidup lama di recents membuat lencana tidak muncul sepanjang
 * proses itu, padahal rilis baru ada.
 */
internal object UpdateRefreshPolicy {

    /** Jumlah percobaan maksimum dalam satu putaran cek (percobaan pertama + ulang). */
    const val MAX_ATTEMPTS = 3

    /** Jeda minimum antarcek sesudah jawaban pasti (hemat batas laju GitHub 60/jam tanpa token). */
    const val MIN_INTERVAL_AFTER_ANSWER_MS = 10L * 60_000L

    /** Jeda minimum antarcek sesudah putaran yang gagal total (lebih pendek: lencana harus cepat pulih). */
    const val MIN_INTERVAL_AFTER_FAILURE_MS = 60_000L

    /** Jeda sebelum percobaan ke-2 dan ke-3. Terbatas (bukan polling): habis daftar = putaran berakhir. */
    private val RETRY_DELAYS_MS = listOf(5_000L, 15_000L)

    /** HTTP 401 = GitHub menolak token tersimpan; repo publik tidak membutuhkannya. */
    private const val HTTP_UNAUTHORIZED = 401

    /**
     * `true` bila cek boleh dijalankan sekarang. [lastCheckAtMs] = waktu putaran cek terakhir selesai (jam monoton, mis.
     * `SystemClock.elapsedRealtime()`), `null` bila belum pernah; [lastAnswered] = putaran itu berakhir dengan jawaban pasti.
     * Jam mundur (selisih negatif) dianggap sudah waktunya supaya lencana tidak terkunci.
     */
    fun isDue(nowMs: Long, lastCheckAtMs: Long?, lastAnswered: Boolean): Boolean {
        if (lastCheckAtMs == null) return true
        val elapsed = nowMs - lastCheckAtMs
        if (elapsed < 0L) return true
        val minInterval = if (lastAnswered) MIN_INTERVAL_AFTER_ANSWER_MS else MIN_INTERVAL_AFTER_FAILURE_MS
        return elapsed >= minInterval
    }

    /** Jawaban pasti: versi terpasang sudah terbaru, atau ada rilis lebih baru lengkap dengan APK. Selain itu bisa dicoba lagi. */
    fun isAnswer(result: UpdateCheckResult): Boolean =
        result is UpdateCheckResult.UpdateAvailable || result is UpdateCheckResult.UpToDate

    /**
     * Jeda (ms) sebelum percobaan berikutnya sesudah percobaan ke-[attempt] (mulai dari 1) gagal; `null` = menyerah
     * (percobaan terakhir sudah terpakai).
     */
    fun retryDelayMs(attempt: Int): Long? =
        if (attempt < 1 || attempt >= MAX_ATTEMPTS) null else RETRY_DELAYS_MS.getOrNull(attempt - 1)

    /** `true` bila [result] adalah penolakan token (HTTP 401) padahal cek memakai token: ulangi SEKALI tanpa token. */
    fun shouldRetryWithoutToken(result: UpdateCheckResult, usedToken: Boolean): Boolean =
        usedToken && result is UpdateCheckResult.Error && result.httpCode == HTTP_UNAUTHORIZED
}
