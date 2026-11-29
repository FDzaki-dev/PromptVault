package com.elprompter.promptvault.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [Fix audit P2 #3, 2026-08-22] Regresi untuk [isValidImportedRule] --
 * gerbang validasi baru sebelum rule hasil import JSON di-persist. Pola
 * sama dgn `FileSorterPureLogicTest` (fungsi top-level pure, JVM biasa,
 * tanpa Context/DataStore).
 */
class RuleRepositoryPureLogicTest {

    private fun validRule(
        id: String = "1",
        folderName: String = "Gambar",
        pattern: String = "*.jpg",
        minSizeKb: Long? = null,
        maxSizeKb: Long? = null
    ) = Rule(id = id, folderName = folderName, pattern = pattern, minSizeKb = minSizeKb, maxSizeKb = maxSizeKb)

    @Test
    fun `well-formed rule passes`() {
        assertTrue(isValidImportedRule(validRule()))
    }

    @Test
    fun `blank id is rejected`() {
        assertFalse(isValidImportedRule(validRule(id = "")))
    }

    @Test
    fun `blank pattern is rejected`() {
        assertFalse(isValidImportedRule(validRule(pattern = "")))
    }

    @Test
    fun `path traversal folder name is rejected`() {
        assertFalse(isValidImportedRule(validRule(folderName = "../../etc")))
        assertFalse(isValidImportedRule(validRule(folderName = "a/b")))
        assertFalse(isValidImportedRule(validRule(folderName = "..")))
    }

    @Test
    fun `blank folder name is rejected`() {
        assertFalse(isValidImportedRule(validRule(folderName = "  ")))
    }

    @Test
    fun `negative size bounds are rejected`() {
        assertFalse(isValidImportedRule(validRule(minSizeKb = -1)))
        assertFalse(isValidImportedRule(validRule(maxSizeKb = -1)))
    }

    @Test
    fun `min greater than max is rejected`() {
        assertFalse(isValidImportedRule(validRule(minSizeKb = 500, maxSizeKb = 100)))
    }

    @Test
    fun `min equal to max is accepted`() {
        assertTrue(isValidImportedRule(validRule(minSizeKb = 100, maxSizeKb = 100)))
    }

    @Test
    fun `null size bounds are accepted`() {
        assertTrue(isValidImportedRule(validRule(minSizeKb = null, maxSizeKb = null)))
    }

    // --- [Batch 1.0.31] Pemulihan rule tanpa menimpa ---

    private fun r(id: String, folder: String = "Arsip", pattern: String = "*.zip") =
        Rule(id = id, folderName = folder, pattern = pattern)

    @Test
    fun `pattern key ignores case spacing and order`() {
        assertEquals(rulePatternKey(r("1", pattern = "*.JPG, *.png")), rulePatternKey(r("2", pattern = " *.png,*.jpg ")))
    }

    @Test
    fun `signature combines normalized folder and pattern`() {
        assertEquals(ruleSignature(r("1", "Foto", "*.jpg")), ruleSignature(r("2", " FOTO ", "*.JPG")))
        assertFalse(ruleSignature(r("1", "Foto", "*.jpg")) == ruleSignature(r("1", "Video", "*.jpg")))
    }

    @Test
    fun `restore plan adds only missing rules in order and below existing ones`() {
        val plan = planRuleRestore(
            current = listOf(r("1", "Foto", "*.jpg")),
            selected = listOf(r("2", "Video", "*.mp4"), r("3", "Dokumen", "*.pdf"))
        )
        assertEquals(listOf("2", "3"), plan.toAdd.map { it.id })
        assertEquals(0, plan.skippedExisting)
        assertEquals(0, plan.skippedInvalid)
    }

    @Test
    fun `restore plan never replaces an existing rule with the same id`() {
        val plan = planRuleRestore(
            current = listOf(r("1", "Foto", "*.jpg")),
            selected = listOf(r("1", "FotoLama", "*.png"))
        )
        assertTrue(plan.toAdd.isEmpty())
        assertEquals(1, plan.skippedExisting)
    }

    @Test
    fun `restore plan skips a rule with the same folder and pattern under another id`() {
        val plan = planRuleRestore(
            current = listOf(r("1", "Foto", "*.jpg")),
            selected = listOf(r("9", "foto", "*.JPG"))
        )
        assertTrue(plan.toAdd.isEmpty())
        assertEquals(1, plan.skippedExisting)
    }

    @Test
    fun `restore plan counts invalid rules and adds duplicates in the selection once`() {
        val plan = planRuleRestore(
            current = emptyList(),
            selected = listOf(r("1", "../x", "*.a"), r("2", "Ok", "*.b"), r("2", "Ok", "*.b"), r("3", "Ok", "*.b"))
        )
        assertEquals(listOf("2"), plan.toAdd.map { it.id })
        assertEquals(1, plan.skippedInvalid)
        assertEquals(2, plan.skippedExisting)
    }
}
