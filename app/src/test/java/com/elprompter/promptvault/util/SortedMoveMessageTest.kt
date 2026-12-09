package com.elprompter.promptvault.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * [Batch 1.0.134] Regresi parser pesan log pemindahan file untuk layar Riwayat Aktivitas. Tiga format tujuan di bawah sama
 * persis dengan yang ditulis `FileSorter` (lokal, folder tujuan kustom SAF, Shizuku); format lain harus `null` supaya tetap
 * tampil sebagai kalimat utuh.
 */
class SortedMoveMessageTest {

    @Test
    fun `local destination is split into file name and destination`() {
        val parts = parseSortedMoveMessage("\"Sortify_v1_0_76.zip\" -> PromptVault/Gambar/")
        assertNotNull(parts)
        assertEquals("Sortify_v1_0_76.zip", parts!!.fileName)
        assertEquals("PromptVault/Gambar/", parts.destination)
    }

    @Test
    fun `custom folder destination keeps its full label`() {
        val parts = parseSortedMoveMessage("\"SRT_laporan-untuk-claude_run59.zip\" -> folder tujuan kustom/Laporan Vault/")
        assertEquals(SortedMoveParts("SRT_laporan-untuk-claude_run59.zip", "folder tujuan kustom/Laporan Vault/"), parts)
    }

    @Test
    fun `shizuku destination is split`() {
        val parts = parseSortedMoveMessage("\"video.mp4\" -> folder Shizuku/Video download vault/")
        assertEquals(SortedMoveParts("video.mp4", "folder Shizuku/Video download vault/"), parts)
    }

    @Test
    fun `last separator wins when the file name itself contains one`() {
        val parts = parseSortedMoveMessage("\"a\" -> b.zip\" -> PromptVault/Arsip/")
        assertEquals(SortedMoveParts("a\" -> b.zip", "PromptVault/Arsip/"), parts)
    }

    @Test
    fun `other log messages are not parsed`() {
        assertNull(parseSortedMoveMessage("Scan selesai: 1 file dipindahkan, 28 dilewati. Buka \"Detail File Dilewati\" untuk lihat nama filenya."))
        assertNull(parseSortedMoveMessage("Undo berhasil: \"a.zip\" dikembalikan ke Downloads."))
        assertNull(parseSortedMoveMessage("Folder SAF baru dibuat: \"Boomly project\" (cacheKey=Boomly project)."))
        assertNull(parseSortedMoveMessage(""))
    }

    @Test
    fun `malformed move messages are not parsed`() {
        assertNull(parseSortedMoveMessage("\"\" -> PromptVault/Gambar/"))
        assertNull(parseSortedMoveMessage("\"a.zip\" -> "))
        assertNull(parseSortedMoveMessage("\"a.zip\" PromptVault/Gambar/"))
        assertNull(parseSortedMoveMessage("a.zip\" -> PromptVault/Gambar/"))
    }
}
