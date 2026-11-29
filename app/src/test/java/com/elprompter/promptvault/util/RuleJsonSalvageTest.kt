package com.elprompter.promptvault.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [Batch 1.0.30] Regresi penyelamat rule dari JSON rusak/terpotong: rule utuh sebelum titik putus
 * harus selamat, objek yang terpotong tidak dikarang ulang, dan karakter kurung di dalam nilai
 * teks tidak boleh mengacaukan pemindaian.
 */
class RuleJsonSalvageTest {

    private val ruleA = """{"id":"a","folderName":"Arsip","pattern":"*.zip","holdBackLatestZip":true}"""
    private val ruleB = """{"id":"b","folderName":"Foto","pattern":"*.jpg, *.png","minSizeKb":10}"""

    @Test
    fun `intact array is fully recovered and not truncated`() {
        val result = RuleJsonSalvage.salvage("[$ruleA,$ruleB]")
        assertEquals(listOf("a", "b"), result.rules.map { it.id })
        assertEquals(0, result.unreadableObjects)
        assertFalse(result.truncated)
        assertTrue(result.rules.first().holdBackLatestZip)
    }

    @Test
    fun `cut in the middle of the last rule keeps earlier rules and flags truncation`() {
        val result = RuleJsonSalvage.salvage("[$ruleA,${ruleB.substring(0, 30)}")
        assertEquals(listOf("a"), result.rules.map { it.id })
        assertTrue(result.truncated)
    }

    @Test
    fun `cut right after the last complete rule still flags truncation`() {
        val result = RuleJsonSalvage.salvage("[$ruleA,$ruleB")
        assertEquals(listOf("a", "b"), result.rules.map { it.id })
        assertTrue(result.truncated)
    }

    @Test
    fun `envelope cut in the middle is salvaged`() {
        val text = """{"format":"sortify-rules","schemaVersion":1,"ruleCount":2,"rules":[$ruleA,${ruleB.substring(0, 20)}"""
        val result = RuleJsonSalvage.salvage(text)
        assertEquals(listOf("a"), result.rules.map { it.id })
        assertTrue(result.truncated)
    }

    @Test
    fun `braces and escaped quotes inside values do not confuse the scan`() {
        val tricky = """{"id":"t","folderName":"Aneh","pattern":"file_{1}.zip","excludePattern":"a\"}b"}"""
        val result = RuleJsonSalvage.salvage("[$tricky,$ruleA")
        assertEquals(listOf("t", "a"), result.rules.map { it.id })
        assertEquals("file_{1}.zip", result.rules.first().pattern)
        assertEquals("a\"}b", result.rules.first().excludePattern)
    }

    @Test
    fun `complete but invalid object is counted as unreadable and others survive`() {
        val result = RuleJsonSalvage.salvage("""[$ruleA,{"folderName":"tanpa id"},$ruleB]""")
        assertEquals(listOf("a", "b"), result.rules.map { it.id })
        assertEquals(1, result.unreadableObjects)
        assertFalse(result.truncated)
    }

    @Test
    fun `duplicate ids keep the first occurrence`() {
        val result = RuleJsonSalvage.salvage("[$ruleA,$ruleA]")
        assertEquals(1, result.rules.size)
    }

    @Test
    fun `garbage and empty input recover nothing`() {
        assertTrue(RuleJsonSalvage.salvage("bukan json sama sekali").rules.isEmpty())
        val empty = RuleJsonSalvage.salvage("")
        assertTrue(empty.rules.isEmpty())
        assertFalse(empty.truncated)
    }

    @Test
    fun `cut inside a string value is flagged truncated`() {
        val result = RuleJsonSalvage.salvage("[$ruleA,{\"id\":\"x\",\"folderName\":\"Pot")
        assertEquals(listOf("a"), result.rules.map { it.id })
        assertTrue(result.truncated)
    }
}
