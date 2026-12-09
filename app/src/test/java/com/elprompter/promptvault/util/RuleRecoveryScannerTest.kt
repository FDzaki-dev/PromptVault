package com.elprompter.promptvault.util

import com.elprompter.promptvault.data.Rule
import com.elprompter.promptvault.util.RuleRecoveryScanner.FoundFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * [Batch 1.0.31] Regresi pemindai pemulihan rule: penyaringan (rule yang sudah ada TIDAK
 * ditawarkan, jadi tidak ada yang ditimpa), prioritas file terbaru, deduplikasi, serta
 * penelusuran folder bertingkat. I/O Android (ContentResolver, SAF) diverifikasi di CI dan device.
 */
class RuleRecoveryScannerTest {

    private fun rule(id: String, folder: String = "Arsip", pattern: String = "*.zip") =
        Rule(id = id, folderName = folder, pattern = pattern)

    private fun file(name: String, modified: Long, vararg rules: Rule, damaged: Boolean = false) =
        FoundFile(name, modified, rules.toList(), damaged)

    @Test
    fun `missing rules are offered in file order`() {
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(file("a.json", 10, rule("1", "Foto", "*.jpg"), rule("2", "Video", "*.mp4"))),
            current = emptyList(),
            filesExamined = 1
        )
        assertEquals(listOf("1", "2"), result.candidates.map { it.rule.id })
        assertEquals(0, result.alreadyPresent)
        assertEquals(1, result.filesWithRules)
    }

    @Test
    fun `rule with an id already in the app is never offered even if its content differs`() {
        val current = listOf(rule("1", "Foto", "*.jpg"))
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(file("a.json", 10, rule("1", "FotoLama", "*.png"))),
            current = current,
            filesExamined = 1
        )
        assertTrue(result.candidates.isEmpty())
        assertEquals(1, result.alreadyPresent)
    }

    @Test
    fun `rule recreated with a new id but same folder and pattern counts as present`() {
        val current = listOf(rule("new", "Foto", "*.jpg, *.PNG"))
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(file("a.json", 10, rule("old", " foto ", "*.png,*.jpg"))),
            current = current,
            filesExamined = 1
        )
        assertTrue(result.candidates.isEmpty())
        assertEquals(1, result.alreadyPresent)
    }

    @Test
    fun `same pattern with a different folder is offered and flagged as conflict`() {
        val current = listOf(rule("1", "Foto", "*.jpg"))
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(file("a.json", 10, rule("2", "Galeri", "*.jpg"))),
            current = current,
            filesExamined = 1
        )
        assertEquals(1, result.candidates.size)
        assertEquals("Foto", result.candidates.first().conflictFolder)
    }

    @Test
    fun `without a pattern clash there is no conflict flag`() {
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(file("a.json", 10, rule("2", "Galeri", "*.gif"))),
            current = listOf(rule("1", "Foto", "*.jpg")),
            filesExamined = 1
        )
        assertNull(result.candidates.first().conflictFolder)
    }

    @Test
    fun `newest file wins when the same id appears in several files`() {
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(
                file("lama.json", 10, rule("1", "Arsip", "*.zip")),
                file("baru.json", 99, rule("1", "Arsip", "*.rar"))
            ),
            current = emptyList(),
            filesExamined = 2
        )
        assertEquals(1, result.candidates.size)
        assertEquals("*.rar", result.candidates.first().rule.pattern)
        assertEquals("baru.json", result.candidates.first().sourceName)
    }

    @Test
    fun `identical folder and pattern from two files is offered once`() {
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(
                file("a.json", 20, rule("1", "Arsip", "*.zip")),
                file("b.json", 10, rule("2", "Arsip", "*.zip"))
            ),
            current = emptyList(),
            filesExamined = 2
        )
        assertEquals(listOf("1"), result.candidates.map { it.rule.id })
    }

    @Test
    fun `invalid rules are counted and not offered`() {
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(file("a.json", 10, rule("1", "../keluar", "*.zip"), rule("2", "Ok", ""), rule("3", "Ok", "*.txt"))),
            current = emptyList(),
            filesExamined = 1
        )
        assertEquals(listOf("3"), result.candidates.map { it.rule.id })
        assertEquals(2, result.invalidSkipped)
    }

    @Test
    fun `damaged files are counted and marked on candidates`() {
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(
                file("rusak.json", 20, rule("1", "A", "*.a"), damaged = true),
                file("utuh.json", 10, rule("2", "B", "*.b"))
            ),
            current = emptyList(),
            filesExamined = 2
        )
        assertEquals(1, result.damagedFiles)
        assertTrue(result.candidates.first { it.rule.id == "1" }.sourceDamaged)
        assertFalse(result.candidates.first { it.rule.id == "2" }.sourceDamaged)
    }

    @Test
    fun `limit and examined count are passed through`() {
        val result = RuleRecoveryScanner.buildResult(emptyList(), emptyList(), filesExamined = 7, limitReached = true)
        assertEquals(7, result.filesExamined)
        assertTrue(result.limitReached)
        assertFalse(result.accessDenied)
        assertTrue(result.candidates.isEmpty())
    }

    @Test
    fun `empty result can flag access denied`() {
        assertTrue(RuleRecoveryScanner.emptyResult(accessDenied = true).accessDenied)
        assertFalse(RuleRecoveryScanner.emptyResult().accessDenied)
    }

    @Test
    fun `only json names are scan candidates`() {
        assertTrue(RuleRecoveryScanner.isCandidateJsonName("sortify_rules_20261129_0712.json"))
        assertTrue(RuleRecoveryScanner.isCandidateJsonName(".promptvault_config_backup.json"))
        assertTrue(RuleRecoveryScanner.isCandidateJsonName("BACKUP.JSON"))
        assertFalse(RuleRecoveryScanner.isCandidateJsonName("catatan.txt"))
        assertFalse(RuleRecoveryScanner.isCandidateJsonName("rules.json.zip"))
    }

    @Test
    fun `log folders are skipped`() {
        assertTrue(RuleRecoveryScanner.isSkippedDirectoryName("logs"))
        assertTrue(RuleRecoveryScanner.isSkippedDirectoryName("Logs"))
        assertFalse(RuleRecoveryScanner.isSkippedDirectoryName("PromptVault"))
    }

    @Test
    fun `file notes list readable files newest first then unreadable ones`() {
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(
                file("lama.json", 10, rule("1", "Foto", "*.jpg")),
                file("baru.json", 20, rule("2", "Video", "*.mp4"), rule("3", "Musik", "*.mp3"), damaged = true)
            ),
            current = emptyList(),
            filesExamined = 3,
            unreadableNames = listOf("PromptVault/.promptvault_config_backup.json")
        )
        assertEquals(
            listOf(
                RuleRecoveryScanner.FileNote("baru.json", 2, true),
                RuleRecoveryScanner.FileNote("lama.json", 1, false),
                RuleRecoveryScanner.FileNote("PromptVault/.promptvault_config_backup.json", 0, false)
            ),
            result.fileNotes
        )
    }

    @Test
    fun `describe explains totals duplicates and an unreadable backup`() {
        val same = rule("1", "Foto", "*.jpg")
        val result = RuleRecoveryScanner.buildResult(
            found = listOf(
                file("a.json", 20, same, rule("2", "Video", "*.mp4")),
                file("b.json", 10, same.copy(id = "9"), rule("3", "Musik", "*.mp3"))
            ),
            current = listOf(rule("7", "Arsip", "*.zip")),
            filesExamined = 4,
            unreadableNames = listOf(".promptvault_config_backup.json", "lain.json")
        )
        val text = RuleRecoveryScanner.describe(result)
        assertTrue(text.contains("4 file .json diperiksa, 2 berisi rule"))
        assertTrue(text.contains("Total 4 rule terbaca: 3 ditawarkan, 0 sudah ada di aplikasi, 0 tidak valid, 1 duplikat antar file."))
        assertTrue(text.contains("- a.json: 2 rule"))
        assertTrue(text.contains("- b.json: 2 rule"))
        assertTrue(text.contains("- .promptvault_config_backup.json: tidak ada rule yang terbaca"))
        assertTrue(text.contains("- 1 file .json lain tidak berisi rule yang terbaca"))
    }

    @Test
    fun `describe flags damage and limit and access denied`() {
        val limited = RuleRecoveryScanner.buildResult(
            found = listOf(file("a.json", 10, rule("1"), damaged = true)),
            current = emptyList(),
            filesExamined = 1,
            limitReached = true
        )
        val text = RuleRecoveryScanner.describe(limited)
        assertTrue(text.contains("1 rusak atau terpotong"))
        assertTrue(text.contains("BATAS TERCAPAI"))
        assertTrue(text.contains("- a.json: 1 rule (rusak, hanya sebagian selamat)"))
        assertTrue(RuleRecoveryScanner.describe(RuleRecoveryScanner.emptyResult(accessDenied = true)).contains("tidak bisa dibaca"))
    }

    @Test
    fun `describe caps the number of detailed files`() {
        val many = (1..12).map { n -> file("f$n.json", n.toLong(), rule("$n", "Folder$n", "*.x$n")) }
        val text = RuleRecoveryScanner.describe(RuleRecoveryScanner.buildResult(many, emptyList(), filesExamined = 12))
        assertEquals(10, text.lines().size)
        assertTrue(text.contains("- 4 file lain berisi rule (tidak dirinci)"))
    }

    @Test
    fun `isNoteworthy is false for an auto scan with nothing to offer`() {
        val quiet = RuleRecoveryScanner.buildResult(
            found = listOf(file("a.json", 10, rule("1", "Foto", "*.jpg"))),
            current = listOf(rule("1", "Foto", "*.jpg")),
            filesExamined = 3
        )
        assertEquals(0, quiet.candidates.size)
        assertFalse(RuleRecoveryScanner.isNoteworthy(quiet))
        assertFalse(RuleRecoveryScanner.isNoteworthy(RuleRecoveryScanner.emptyResult()))
    }

    @Test
    fun `isNoteworthy is true for offered rules damage or limit but not access denied`() {
        val offered = RuleRecoveryScanner.buildResult(
            found = listOf(file("a.json", 10, rule("1"))),
            current = emptyList(),
            filesExamined = 1
        )
        assertTrue(RuleRecoveryScanner.isNoteworthy(offered))
        val damaged = RuleRecoveryScanner.buildResult(
            found = listOf(file("a.json", 10, rule("1", "Foto", "*.jpg"), damaged = true)),
            current = listOf(rule("1", "Foto", "*.jpg")),
            filesExamined = 1
        )
        assertEquals(0, damaged.candidates.size)
        assertTrue(RuleRecoveryScanner.isNoteworthy(damaged))
        val limited = RuleRecoveryScanner.buildResult(found = emptyList(), current = emptyList(), filesExamined = 100, limitReached = true)
        assertTrue(RuleRecoveryScanner.isNoteworthy(limited))
        assertFalse(RuleRecoveryScanner.isNoteworthy(RuleRecoveryScanner.emptyResult(accessDenied = true)))
    }

    private fun touch(root: File, path: String) {
        val target = File(root, path)
        target.parentFile?.mkdirs()
        target.writeText("x")
    }

    @Test
    fun `collect finds nested json files within depth and skips logs and other extensions`() {
        val root = Files.createTempDirectory("rrs").toFile()
        try {
            touch(root, "a.json")
            touch(root, "catatan.txt")
            touch(root, "logs/crash.json")
            touch(root, "PromptVault/b.JSON")
            touch(root, "PromptVault/cadangan/c.json")
            touch(root, "l1/l2/l3/batas.json")
            touch(root, "l1/l2/l3/l4/terlalu_dalam.json")
            val names = RuleRecoveryScanner.collectJsonFiles(root).files.map { it.name }.toSet()
            assertEquals(setOf("a.json", "b.JSON", "c.json", "batas.json"), names)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `collect stops at the entry limit`() {
        val root = Files.createTempDirectory("rrs").toFile()
        try {
            for (i in 1..10) touch(root, "f$i.json")
            val collected = RuleRecoveryScanner.collectJsonFiles(root, maxEntries = 5)
            assertTrue(collected.limitReached)
            assertTrue(collected.files.size <= 5)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `collect on a missing folder returns nothing`() {
        val collected = RuleRecoveryScanner.collectJsonFiles(File("/tidak/ada/folder/ini"))
        assertTrue(collected.files.isEmpty())
        assertFalse(collected.limitReached)
    }
}
