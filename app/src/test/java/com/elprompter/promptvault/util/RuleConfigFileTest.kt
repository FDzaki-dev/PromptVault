package com.elprompter.promptvault.util

import com.elprompter.promptvault.data.Rule
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import com.elprompter.promptvault.data.SettingsSnapshot
import org.junit.Assert.assertNull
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

    // Ditulis sebagai escape unicode supaya heuristik kurung di scripts/preflight_check.sh tidak salah hitung.
    private val OPEN_BRACE = '\u007B'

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
    fun `truncated file recovers complete rules before the cut and reports truncation`() {
        val full = encode(sampleRules)
        val truncated = full.substring(0, full.lastIndexOf(OPEN_BRACE) + 10)
        val parsed = RuleConfigFile.parseText(truncated)
        assertEquals(RuleConfigFile.ParseResult.Recovered(listOf(sampleRules[0]), unreadable = 0, truncated = true), parsed)
    }

    @Test
    fun `truncated before any complete rule is invalid`() {
        val full = encode(sampleRules)
        val firstRuleStart = full.indexOf(OPEN_BRACE, 1)
        assertEquals(RuleConfigFile.ParseResult.Invalid, RuleConfigFile.parseText(full.substring(0, firstRuleStart + 5)))
    }

    @Test
    fun `one malformed rule does not discard the others in a valid file`() {
        val text = """{"format":"sortify-rules","schemaVersion":1,"rules":[
            {"id":"a","folderName":"A","pattern":"*.a"},
            {"folderName":"tanpa id","pattern":"*.b"},
            {"id":"c","folderName":"C","pattern":"*.c","holdBackLatestZip":true}
        ]}"""
        val parsed = RuleConfigFile.parseText(text)
        assertTrue(parsed is RuleConfigFile.ParseResult.Recovered)
        val recovered = parsed as RuleConfigFile.ParseResult.Recovered
        assertEquals(listOf("a", "c"), recovered.rules.map { it.id })
        assertEquals(1, recovered.unreadable)
        assertFalse(recovered.truncated)
        assertTrue(recovered.rules.last().holdBackLatestZip)
    }

    @Test
    fun `legacy array cut in the middle recovers leading rules`() {
        val complete = """[{"id":"a","folderName":"A","pattern":"*.a"},{"id":"b","folderName":"B","pattern":"*.b"}]"""
        val legacy = complete.dropLast(15)
        val parsed = RuleConfigFile.parseText(legacy)
        assertEquals(
            RuleConfigFile.ParseResult.Recovered(
                listOf(Rule(id = "a", folderName = "A", pattern = "*.a")),
                unreadable = 0,
                truncated = true
            ),
            parsed
        )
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

    // --- [Batch 1.0.31] Mode lenient untuk pemindai pemulihan ---

    private val oneRuleArrayText = "[" + "\u007B" + "\"id\":\"a\",\"folderName\":\"A\",\"pattern\":\"*.a\"" + "\u007D" + "]"

    @Test
    fun `lenient reads a backup snapshot object holding a rules array`() {
        val root = buildJsonObject {
            put("schemaVersion", JsonPrimitive(1))
            put("rules", Json.parseToJsonElement(oneRuleArrayText))
        }
        val parsed = RuleConfigFile.parseElement(root, lenient = true)
        assertTrue(parsed is RuleConfigFile.ParseResult.Success)
        assertEquals(listOf("a"), (parsed as RuleConfigFile.ParseResult.Success).rules.map { it.id })
        assertEquals(RuleConfigFile.ParseResult.Invalid, RuleConfigFile.parseElement(root))
    }

    @Test
    fun `lenient reads a vault config backup with rules as nested json text`() {
        val root = buildJsonObject {
            put("schemaVersion", JsonPrimitive(1))
            put("rulesJson", JsonPrimitive(oneRuleArrayText))
        }
        val parsed = RuleConfigFile.parseElement(root, lenient = true)
        assertTrue(parsed is RuleConfigFile.ParseResult.Success)
        assertEquals(listOf("a"), (parsed as RuleConfigFile.ParseResult.Success).rules.map { it.id })
        assertEquals(RuleConfigFile.ParseResult.Invalid, RuleConfigFile.parseElement(root))
    }

    @Test
    fun `lenient still rejects unrelated objects and keeps proper envelopes working`() {
        val unrelated = buildJsonObject { put("foo", JsonPrimitive(1)) }
        assertEquals(RuleConfigFile.ParseResult.Invalid, RuleConfigFile.parseElement(unrelated, lenient = true))
        val envelope = Json.parseToJsonElement(encode(sampleRules))
        val parsed = RuleConfigFile.parseElement(envelope, lenient = true)
        assertTrue(parsed is RuleConfigFile.ParseResult.Success)
        assertEquals(2, (parsed as RuleConfigFile.ParseResult.Success).rules.size)
    }

    // [Batch 1.0.75] Seluruh pengaturan ikut di file ekspor (kunci `settings`).
    private val sampleSettings = SettingsSnapshot(
        intervalMinutes = 30,
        conflictStrategy = "RENAME",
        scanConcurrency = 8,
        themeStyle = "MATERIAL3",
        autoSortEnabled = false,
        useShizuku = true,
        shizukuDestPath = "/storage/emulated/0/Tujuan"
    )

    @Test
    fun `settings survive envelope roundtrip and rules still parse`() {
        val text = encoder.encodeToString(
            RuleConfigFile.Envelope.serializer(),
            RuleConfigFile.buildEnvelope(sampleRules, "1.0.75", 5L, sampleSettings)
        )
        assertEquals(sampleSettings, RuleConfigFile.parseSettingsText(text))
        val parsed = RuleConfigFile.parseText(text)
        assertTrue(parsed is RuleConfigFile.ParseResult.Success)
        assertEquals(sampleRules, (parsed as RuleConfigFile.ParseResult.Success).rules)
    }

    @Test
    fun `file without settings key or legacy array gives null settings`() {
        assertNull(RuleConfigFile.parseSettingsText(encode(sampleRules)))
        val legacy = Json { prettyPrint = true }.encodeToString(ListSerializer(Rule.serializer()), sampleRules)
        assertNull(RuleConfigFile.parseSettingsText(legacy))
        assertNull(RuleConfigFile.parseSettingsText("bukan json"))
    }

    @Test
    fun `unknown settings keys are ignored and known ones are kept`() {
        val text = "{\"format\":\"sortify-rules\",\"schemaVersion\":1,\"rules\":[],\"settings\":{\"themeStyle\":\"COSMIC_ORANGE\",\"kunciMasaDepan\":1}}"
        assertEquals(SettingsSnapshot(themeStyle = "COSMIC_ORANGE"), RuleConfigFile.parseSettingsText(text))
    }
}
