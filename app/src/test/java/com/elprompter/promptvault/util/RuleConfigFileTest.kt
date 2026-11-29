package com.elprompter.promptvault.util

import com.elprompter.promptvault.data.Rule
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [Batch 1.0.29] Regresi format file konfigurasi rule (pure parse; I/O stream butuh ContentResolver
 * dan diverifikasi di CI/device). Menguji: roundtrip tanpa kehilangan field, kompatibilitas array
 * JSON export lama, dan file terpotong/rusak = Invalid (bukan impor parsial diam-diam).
 */
class RuleConfigFileTest {

    private val encoder = Json { encodeDefaults = true; prettyPrint = true }

    private val sampleRules = listOf(
        Rule(id = "r1", folderName = "Arsip", pattern = "*.zip", holdBackLatestZip = true),
        Rule(id = "r2", folderName = "Foto", pattern = "*.jpg, *.png", excludePattern = "tmp_*", minSizeKb = 10, maxSizeKb = 5000, enabled = false)
    )

    private fun encode(rules: List<Rule>, schemaVersion: Int = RuleConfigFile.SCHEMA_VERSION): String =
        encoder.encodeToString(
            RuleConfigFile.Envelope.serializer(),
            RuleConfigFile.Envelope(
                schemaVersion = schemaVersion,
                exportedAtEpochMillis = 1_000L,
                appVersionName = "1.0.29",
                ruleCount = rules.size,
                rules = rules
            )
        )

    @Test
    fun `envelope roundtrip keeps every rule field including hold back toggle and order`() {
        val parsed = RuleConfigFile.parseText(encode(sampleRules))
        assertTrue(parsed is RuleConfigFile.ParseResult.Success)
        val success = parsed as RuleConfigFile.ParseResult.Success
        assertFalse(success.isLegacyArray)
        assertEquals(sampleRules, success.rules)
        assertTrue(success.rules.first().holdBackLatestZip)
    }

    @Test
    fun `buildEnvelope records rule count`() {
        val envelope = RuleConfigFile.buildEnvelope(sampleRules, "1.0.29", 5L)
        assertEquals(2, envelope.ruleCount)
        assertEquals(RuleConfigFile.FORMAT_ID, envelope.format)
        assertEquals(RuleConfigFile.SCHEMA_VERSION, envelope.schemaVersion)
    }

    @Test
    fun `legacy plain json array from old text export is accepted`() {
        val legacy = Json { prettyPrint = true }.encodeToString(ListSerializer(Rule.serializer()), sampleRules)
        val parsed = RuleConfigFile.parseText(legacy)
        assertTrue(parsed is RuleConfigFile.ParseResult.Success)
        val success = parsed as RuleConfigFile.ParseResult.Success
        assertTrue(success.isLegacyArray)
        assertEquals(sampleRules, success.rules)
    }

    @Test
    fun `truncated file is invalid and never a partial import`() {
        val full = encode(sampleRules)
        val truncated = full.substring(0, full.length / 2)
        assertEquals(RuleConfigFile.ParseResult.Invalid, RuleConfigFile.parseText(truncated))
    }

    @Test
    fun `non json and unrelated json are invalid`() {
        assertEquals(RuleConfigFile.ParseResult.Invalid, RuleConfigFile.parseText("bukan json"))
        assertEquals(RuleConfigFile.ParseResult.Invalid, RuleConfigFile.parseText("{\"foo\":1}"))
        assertEquals(RuleConfigFile.ParseResult.Invalid, RuleConfigFile.parseText("42"))
        assertEquals(RuleConfigFile.ParseResult.Invalid, RuleConfigFile.parseText(""))
    }

    @Test
    fun `wrong format marker is invalid`() {
        val text = encode(sampleRules).replace(RuleConfigFile.FORMAT_ID, "something-else")
        assertEquals(RuleConfigFile.ParseResult.Invalid, RuleConfigFile.parseText(text))
    }

    @Test
    fun `newer schema version is reported as unsupported`() {
        val parsed = RuleConfigFile.parseText(encode(sampleRules, schemaVersion = RuleConfigFile.SCHEMA_VERSION + 1))
        assertEquals(RuleConfigFile.ParseResult.UnsupportedVersion(RuleConfigFile.SCHEMA_VERSION + 1), parsed)
    }

    @Test
    fun `empty rule list is a valid file with zero rules`() {
        val parsed = RuleConfigFile.parseText(encode(emptyList()))
        assertTrue(parsed is RuleConfigFile.ParseResult.Success)
        assertTrue((parsed as RuleConfigFile.ParseResult.Success).rules.isEmpty())
    }

    @Test
    fun `suggested file name is a json file with sortify prefix`() {
        val name = RuleConfigFile.suggestedFileName(0L)
        assertTrue(name.matches(Regex("sortify_rules_\\d{8}_\\d{4}\\.json")))
    }
}
