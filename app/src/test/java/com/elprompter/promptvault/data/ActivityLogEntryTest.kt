package com.elprompter.promptvault.data

import com.elprompter.promptvault.util.RuleRecoveryScanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 1.0.76: pemisahan pesan pemulihan rule (tab "Pemulihan") dari log sortir file (tab "Log").
 * Logika murni [isRecovery]; penulisan Room/UI butuh perangkat, tidak diuji di sini.
 */
class ActivityLogEntryTest {

    private fun entry(id: String, message: String) =
        ActivityLogEntry(id = id, timestampMillis = 0L, level = LogLevel.INFO, message = message)

    @Test
    fun `id with the recovery prefix is recovery whatever the message says`() {
        assertTrue(entry(RECOVERY_LOG_ID_PREFIX + "0a1b2c3d", "pesan apa saja").isRecovery)
    }

    @Test
    fun `plain uuid id with a sorting message stays in the sort log`() {
        assertFalse(entry("0a1b2c3d-0000-4000-8000-000000000000", "\"a.apk\" -> PromptVault/APK/").isRecovery)
    }

    @Test
    fun `legacy recovery messages written before the id prefix existed are recovery`() {
        val legacy = listOf(
            "Konfigurasi lama dipulihkan dari folder tujuan kustom (.promptvault_config_backup.json): 13 rule, 200 log, 163 riwayat pemindahan.",
            "Pengaturan dipulihkan dari file konfigurasi: interval scan, strategi konflik, konkurensi scan, tema, Auto-Sort, path Shizuku, mode Shizuku.",
            "Pemindaian rule: 8 file .json diperiksa, 5 berisi rule. Total 61 rule terbaca: 13 ditawarkan, 0 sudah ada di aplikasi, 0 tidak valid, 48 duplikat antar file.",
            "Pemulihan rule dari file di penyimpanan: 3 rule ditambahkan tanpa menimpa rule yang ada, 0 sudah ada, 0 tidak valid.",
            "Teks rule tersimpan terdeteksi rusak/terpotong: 4 rule utuh dipulihkan, teks mentah dicadangkan.",
            "Pemeriksaan teks rule tersimpan gagal: java.io.IOException",
            "Import rule dari file gagal: java.io.IOException",
            "Import rule dari teks gagal: java.lang.IllegalStateException"
        )
        legacy.forEach { assertTrue(it, entry("0a1b2c3d-0000-4000-8000-000000000000", it).isRecovery) }
    }

    @Test
    fun `sorting undo and export messages stay in the sort log`() {
        val sorting = listOf(
            "\"foto.jpg\" -> folder tujuan kustom/Gambar/",
            "Scan selesai: tidak ada file baru yang cocok pattern rule manapun.",
            "Undo gagal: \"foto.jpg\" sudah tidak ada di tujuan.",
            "Export rule ke file gagal: java.io.IOException",
            "Scan gagal dijalankan: SecurityException - tanpa pesan"
        )
        sorting.forEach { assertFalse(it, entry("0a1b2c3d-0000-4000-8000-000000000000", it).isRecovery) }
    }

    @Test
    fun `scanner summary text is still recognised by the legacy prefix list`() {
        // Menjaga daftar awalan lama tetap selaras dengan teks yang benar-benar dihasilkan kode.
        val normal = RuleRecoveryScanner.describe(RuleRecoveryScanner.emptyResult())
        val denied = RuleRecoveryScanner.describe(RuleRecoveryScanner.emptyResult(accessDenied = true))
        assertTrue(normal, entry("x", normal).isRecovery)
        assertTrue(denied, entry("x", denied).isRecovery)
    }

    @Test
    fun `recovery id prefix constant is stable because stored ids depend on it`() {
        assertEquals("rec-", RECOVERY_LOG_ID_PREFIX)
    }
}
