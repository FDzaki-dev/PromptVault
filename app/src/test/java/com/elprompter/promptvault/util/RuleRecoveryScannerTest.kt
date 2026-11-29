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
