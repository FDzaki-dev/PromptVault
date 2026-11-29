package com.elprompter.promptvault.util

import com.elprompter.promptvault.data.Rule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [Fase 1.1 roadmap, 2026-08-18] Regresi untuk 4 fungsi pure yang diekstrak
 * MURNI (perilaku 100% identik, no-op refactor) dari `FileSorter.kt` --
 * pola yang sama persis dengan `MimeTypeForFileNameTest` (fungsi top-level,
 * unit test JVM biasa, TANPA Context/Robolectric). Logika inti pemindahan
 * file (`FileSorter.moveFile`, `scanAndSort`, dll -- yang butuh
 * `android.content.Context`/SAF/Shizuku nyata) SENGAJA TIDAK ikut di sini,
 * itu tetap butuh device asli/CI seperti sebelumnya (lihat MAINTENANCE.md).
 */
class FileSorterPureLogicTest {

    // ---- isTempOrPartialName ----

    @Test
    fun `known temp markers detected regardless of case`() {
        assertTrue(isTempOrPartialName("video.crdownload"))
        assertTrue(isTempOrPartialName("VIDEO.CRDOWNLOAD"))
        assertTrue(isTempOrPartialName("arsip.zip.tmp"))
        assertTrue(isTempOrPartialName("berkas.part"))
        assertTrue(isTempOrPartialName("berkas.download"))
        assertTrue(isTempOrPartialName("berkas.downloading"))
    }

    @Test
    fun `normal completed file names are not flagged as temp`() {
        assertFalse(isTempOrPartialName("laporan.pdf"))
        assertFalse(isTempOrPartialName("foto.jpg"))
        // Nama yang MENGANDUNG kata "tmp" tapi tidak DIAKHIRI marker -- harus
        // tetap lolos (endsWith, bukan contains).
        assertFalse(isTempOrPartialName("tmp_report_final.pdf"))
    }

    // ---- explainNoMatchByName ----

    @Test
    fun `excluded by excludePattern reports the specific rule`() {
        val rule = Rule(id = "1", folderName = "Invoice", pattern = "invoice_*.pdf", excludePattern = "invoice_draft_*.pdf")
        val reason = explainNoMatchByName("invoice_draft_agustus.pdf", sizeKb = 100, rules = listOf(rule))
        assertTrue(reason.contains("dikecualikan"))
        assertTrue(reason.contains("Invoice"))
    }

    @Test
    fun `size mismatch reports the configured range`() {
        val rule = Rule(id = "1", folderName = "Video Besar", pattern = "*.mp4", minSizeKb = 500_000)
        val reason = explainNoMatchByName("klip_pendek.mp4", sizeKb = 100, rules = listOf(rule))
        assertTrue(reason.contains("Video Besar"))
        assertTrue(reason.contains("min 500000KB"))
    }

    @Test
    fun `no matching pattern at all lists the active patterns`() {
        val rules = listOf(
            Rule(id = "1", folderName = "Foto", pattern = "*.jpg"),
            Rule(id = "2", folderName = "Dok", pattern = "*.pdf")
        )
        val reason = explainNoMatchByName("catatan.txt", sizeKb = 10, rules = rules)
        assertTrue(reason.contains("*.jpg"))
        assertTrue(reason.contains("*.pdf"))
        assertTrue(reason.contains("Tidak cocok"))
    }

    // ---- buildPreviewResult ----

    @Test
    fun `preview counts total candidates and lists only matched names`() {
        val names = listOf("invoice_1.pdf", "invoice_2.pdf", "foto.jpg", "catatan.txt")
        val result = buildPreviewResult(names, pattern = "invoice_*.pdf", excludePattern = "")
        assertEquals(4, result.totalCandidateFiles)
        assertEquals(listOf("invoice_1.pdf", "invoice_2.pdf"), result.matchedFileNames)
    }

    @Test
    fun `preview respects excludePattern on top of the include pattern`() {
        val names = listOf("invoice_1.pdf", "invoice_draft.pdf")
        val result = buildPreviewResult(names, pattern = "invoice_*.pdf", excludePattern = "invoice_draft*.pdf")
        assertEquals(listOf("invoice_1.pdf"), result.matchedFileNames)
    }

    // ---- nextAvailableFileName ----

    @Test
    fun `no conflict returns the original name untouched`() {
        val name = nextAvailableFileName("laporan.pdf") { false }
        assertEquals("laporan.pdf", name)
    }

    @Test
    fun `single conflict appends counter 1 before the extension`() {
        val existing = setOf("laporan.pdf")
        val name = nextAvailableFileName("laporan.pdf") { it in existing }
        assertEquals("laporan_1.pdf", name)
    }

    @Test
    fun `multiple conflicts increment the counter until a free name is found`() {
        val existing = setOf("laporan.pdf", "laporan_1.pdf", "laporan_2.pdf")
        val name = nextAvailableFileName("laporan.pdf") { it in existing }
        assertEquals("laporan_3.pdf", name)
    }

    @Test
    fun `extensionless file name gets counter without trailing dot`() {
        // [Fix audit P1 #2, 2026-08-22] Dulu test ini justru MENGUNCI bug
        // "README_1." (titik trailing nyasar) sbg "bug-for-bug parity yang
        // disengaja". Audit user konfirmasi itu bug nyata -- sekarang
        // mengunci perilaku BENAR: tanpa ekstensi, tidak ada titik trailing.
        val existing = setOf("README")
        val name = nextAvailableFileName("README") { it in existing }
        assertEquals("README_1", name)
    }

    @Test
    fun `extensionless file name increments counter across multiple conflicts`() {
        val existing = setOf("README", "README_1", "README_2")
        val name = nextAvailableFileName("README") { it in existing }
        assertEquals("README_3", name)
    }

    // ---- selectLatestZipHeldBack ([Batch 1.0.29]: berlaku di semua tujuan, bukan hanya SAF) ----

    private fun zip(name: String, modified: Long, sizeKb: Long = 10) =
        HoldBackCandidate(path = "/dl/$name", name = name, sizeKb = sizeKb, lastModifiedMillis = modified)

    @Test
    fun `latest zip of an opt-in rule is held and older ones are released`() {
        val rules = listOf(Rule(id = "1", folderName = "Arsip", pattern = "*.zip", holdBackLatestZip = true))
        val held = selectLatestZipHeldBack(
            listOf(zip("a_v1.zip", 100), zip("a_v3.zip", 300), zip("a_v2.zip", 200)),
            rules
        )
        assertEquals(setOf("/dl/a_v3.zip"), held)
    }

    @Test
    fun `single zip of an opt-in rule is still held until a newer one arrives`() {
        val rules = listOf(Rule(id = "1", folderName = "Arsip", pattern = "*.zip", holdBackLatestZip = true))
        assertEquals(setOf("/dl/solo.zip"), selectLatestZipHeldBack(listOf(zip("solo.zip", 50)), rules))
    }

    @Test
    fun `rule without the toggle never holds anything`() {
        val rules = listOf(Rule(id = "1", folderName = "Arsip", pattern = "*.zip"))
        assertTrue(selectLatestZipHeldBack(listOf(zip("a.zip", 100), zip("b.zip", 200)), rules).isEmpty())
    }

    @Test
    fun `non zip files and zips without a matching rule are ignored`() {
        val rules = listOf(Rule(id = "1", folderName = "Arsip", pattern = "proj_*.zip", holdBackLatestZip = true))
        val held = selectLatestZipHeldBack(
            listOf(
                zip("proj_1.zip", 100),
                zip("lain.zip", 900),
                HoldBackCandidate("/dl/proj_2.rar", "proj_2.rar", 10, 800)
            ),
            rules
        )
        assertEquals(setOf("/dl/proj_1.zip"), held)
    }

    @Test
    fun `each opt-in rule holds its own latest zip`() {
        val rules = listOf(
            Rule(id = "1", folderName = "Alpha", pattern = "alpha_*.zip", holdBackLatestZip = true),
            Rule(id = "2", folderName = "Beta", pattern = "beta_*.zip", holdBackLatestZip = true)
        )
        val held = selectLatestZipHeldBack(
            listOf(zip("alpha_1.zip", 10), zip("alpha_2.zip", 20), zip("beta_1.zip", 5), zip("beta_2.zip", 6)),
            rules
        )
        assertEquals(setOf("/dl/alpha_2.zip", "/dl/beta_2.zip"), held)
    }

    @Test
    fun `zip extension check is case insensitive`() {
        val rules = listOf(Rule(id = "1", folderName = "Arsip", pattern = "*.zip", holdBackLatestZip = true))
        val held = selectLatestZipHeldBack(listOf(zip("A.ZIP", 1), zip("B.Zip", 2)), rules)
        assertEquals(setOf("/dl/B.Zip"), held)
    }
}
