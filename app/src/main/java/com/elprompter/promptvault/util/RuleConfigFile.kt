package com.elprompter.promptvault.util

import android.content.ContentResolver
import android.net.Uri
import com.elprompter.promptvault.data.Rule
import com.elprompter.promptvault.data.SettingsSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.encodeToStream
import kotlinx.serialization.json.intOrNull
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * [Batch 1.0.29] Laporan user: backup/export rule berupa FILE konfigurasi,
 * bukan teks mentah di papan klip. Teks panjang tidak selalu tersalin utuh
 * ke clipboard sehingga rule lama ikut hilang saat dipulihkan; file ditulis
 * lewat stream ke lokasi pilihan user (SAF `CreateDocument`) dan dibaca
 * ulang untuk verifikasi sebelum dinyatakan berhasil.
 *
 * Format: 1 objek JSON ([Envelope]) berisi penanda `format`, `schemaVersion`,
 * `ruleCount`, dan daftar `rules` (urutan = prioritas rule). `encodeDefaults`
 * aktif supaya SEMUA field rule (termasuk `holdBackLatestZip`, `enabled`)
 * tertulis eksplisit. Impor tetap menerima array JSON polos hasil export lama
 * ([ParseResult.Success.isLegacyArray]).
 *
 * [Batch 1.0.30] Teks/file yang rusak atau terpotong tidak lagi ditolak seluruhnya: rule yang utuh
 * diselamatkan lewat [RuleJsonSalvage] dan dilaporkan sebagai [ParseResult.Recovered]. Satu rule
 * yang tidak terbaca juga tidak lagi menggugurkan rule lain di file yang sama.
 *
 * Parsing ([parseText]/[parseElement]) murni dan bisa diuji JVM; I/O stream
 * ([writeToUri]/[readFromUri]) tidak memuat seluruh isi file sebagai String
 * dan dibatasi [MAX_FILE_BYTES].
 */
object RuleConfigFile {

    const val FORMAT_ID = "sortify-rules"
    const val SCHEMA_VERSION = 1
    const val MIME_TYPE = "application/json"
    const val MAX_FILE_BYTES = 8L * 1024 * 1024

    /** Filter picker "semua jenis" (provider sering memberi tipe aneh pada .json). Dirakit dari potongan agar tidak memuat urutan penutup komentar. */
    val ANY_MIME_TYPE: String = "*" + "/" + "*"

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true; encodeDefaults = true }

    @Serializable
    data class Envelope(
        val format: String = FORMAT_ID,
        val schemaVersion: Int = SCHEMA_VERSION,
        val exportedAtEpochMillis: Long,
        val appVersionName: String,
        val ruleCount: Int,
        val rules: List<Rule>,
        /** [Batch 1.0.75] Seluruh pengaturan (lihat [SettingsSnapshot]); `null` pada file lama. Skema tetap 1 (aditif). */
        val settings: SettingsSnapshot? = null
    )

    sealed class ParseResult {
        /** [isLegacyArray] = true bila file berupa array JSON polos (export teks versi lama). */
        data class Success(val rules: List<Rule>, val isLegacyArray: Boolean) : ParseResult()
        /**
         * Teks rusak/terpotong atau sebagian rule tidak terbaca; [rules] = yang utuh. [unreadable] =
         * objek tertutup tapi bukan rule valid, [truncated] = rule setelah titik putus hilang.
         */
        data class Recovered(val rules: List<Rule>, val unreadable: Int, val truncated: Boolean) : ParseResult()
        /** Bukan JSON, bukan format konfigurasi rule, atau isi rule tidak terbaca. */
        data object Invalid : ParseResult()
        /** File dibuat versi app yang lebih baru (skema lebih tinggi dari [SCHEMA_VERSION]). */
        data class UnsupportedVersion(val version: Int) : ParseResult()
    }

    /** Hasil impor dari file, dipetakan ke pesan UI oleh pemanggil. */
    sealed class ImportFileOutcome {
        /** [skippedInvalid] = rule di file yang ditolak validasi impor (folder/pattern tidak valid, dst). */
        data class Imported(
            val importedCount: Int,
            val skippedInvalid: Int,
            /** true bila sumbernya rusak/terpotong dan hanya sebagian yang berhasil diselamatkan. */
            val recoveredFromDamage: Boolean = false
        ) : ImportFileOutcome()
        data object EmptyFile : ImportFileOutcome()
        data object Invalid : ImportFileOutcome()
        data class UnsupportedVersion(val version: Int) : ImportFileOutcome()
        data object Failed : ImportFileOutcome()
    }

    fun buildEnvelope(
        rules: List<Rule>,
        appVersionName: String,
        nowMillis: Long,
        settings: SettingsSnapshot? = null
    ): Envelope = Envelope(
        exportedAtEpochMillis = nowMillis,
        appVersionName = appVersionName,
        ruleCount = rules.size,
        rules = rules,
        settings = settings
    )

    /**
     * [Batch 1.0.75] Ambil pengaturan dari kunci `settings` amplop. `null` bila kunci tidak ada (file lama / array
     * polos) atau tidak terbaca; pengaturan yang tidak dikenal diabaikan (`ignoreUnknownKeys`).
     */
    fun parseSettingsElement(root: JsonElement): SettingsSnapshot? {
        val element = (root as? JsonObject)?.get("settings") as? JsonObject ?: return null
        return runCatching { json.decodeFromJsonElement(SettingsSnapshot.serializer(), element) }.getOrNull()
    }

    /** Versi teks dari [parseSettingsElement] (impor tempel). Teks bukan JSON valid = `null`. */
    fun parseSettingsText(text: String): SettingsSnapshot? =
        runCatching { json.parseToJsonElement(text) }.getOrNull()?.let { parseSettingsElement(it) }

    /** Baca pengaturan dari file di [uri] (batas [MAX_FILE_BYTES]); gagal baca / bukan JSON valid / tanpa kunci = `null`. */
    @OptIn(ExperimentalSerializationApi::class)
    suspend fun readSettingsFromUri(resolver: ContentResolver, uri: Uri): SettingsSnapshot? = withContext(Dispatchers.IO) {
        val root = runCatching {
            val input = resolver.openInputStream(uri) ?: return@runCatching null
            BufferedInputStream(LimitedInputStream(input, MAX_FILE_BYTES)).use { buffered ->
                json.decodeFromStream(JsonElement.serializer(), buffered)
            }
        }.getOrNull()
        root?.let { parseSettingsElement(it) }
    }

    /** Nama file saran untuk dialog simpan, mis. `sortify_rules_20261129_0712.json`. */
    fun suggestedFileName(nowMillis: Long): String =
        "sortify_rules_" + SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date(nowMillis)) + ".json"

    /**
     * Parse teks (paste export lama, uji). JSON valid diproses ketat per elemen; teks yang bukan
     * JSON valid (terpotong/rusak) diselamatkan lewat [RuleJsonSalvage]; tanpa rule utuh = `Invalid`.
     */
    fun parseText(text: String): ParseResult {
        val root = runCatching { json.parseToJsonElement(text) }.getOrNull()
            ?: return fromSalvage(RuleJsonSalvage.salvage(text))
        return parseElement(root)
    }

    /**
     * [lenient] (Batch 1.0.31, dipakai pemindai pemulihan) = objek yang BUKAN amplop konfigurasi
     * tetap diperiksa untuk cadangan versi lain: snapshot cadangan (kunci `rules` berupa array)
     * dan cadangan konfigurasi vault (kunci `rulesJson` berupa teks JSON). Default false: perilaku
     * impor biasa tidak berubah.
     */
    fun parseElement(root: JsonElement, lenient: Boolean = false): ParseResult = when (root) {
        is JsonArray -> resultFor(root, isLegacyArray = true)
        is JsonObject -> if (lenient) parseObjectLenient(root) else parseEnvelope(root)
        else -> ParseResult.Invalid
    }

    private fun parseObjectLenient(root: JsonObject): ParseResult {
        val strict = parseEnvelope(root)
        if (strict !is ParseResult.Invalid) return strict
        val rulesArray = root["rules"] as? JsonArray
        if (rulesArray != null) return resultFor(rulesArray, isLegacyArray = false)
        val embedded = (root["rulesJson"] as? JsonPrimitive)?.takeIf { it.isString }?.content
        return if (embedded != null) parseText(embedded) else ParseResult.Invalid
    }

    /** Hasil penyelamatan -> [ParseResult]; `Invalid` bila tidak ada satu pun rule utuh. */
    fun fromSalvage(salvage: RuleJsonSalvage.Result): ParseResult =
        if (salvage.rules.isEmpty()) {
            ParseResult.Invalid
        } else {
            ParseResult.Recovered(salvage.rules, salvage.unreadableObjects, salvage.truncated)
        }

    private fun parseEnvelope(root: JsonObject): ParseResult {
        val format = (root["format"] as? JsonPrimitive)?.contentOrNull
        val version = (root["schemaVersion"] as? JsonPrimitive)?.intOrNull
        val rulesElement = root["rules"] as? JsonArray
        return when {
            format != FORMAT_ID || version == null || rulesElement == null -> ParseResult.Invalid
            version > SCHEMA_VERSION -> ParseResult.UnsupportedVersion(version)
            else -> resultFor(rulesElement, isLegacyArray = false)
        }
    }

    /** Dekode per elemen: satu rule rusak tidak menggugurkan yang lain. */
    private fun resultFor(array: JsonArray, isLegacyArray: Boolean): ParseResult {
        val decoded = array.map { runCatching { json.decodeFromJsonElement(Rule.serializer(), it) }.getOrNull() }
        val rules = decoded.filterNotNull()
        val unreadable = decoded.size - rules.size
        return when {
            unreadable == 0 -> ParseResult.Success(rules, isLegacyArray)
            rules.isNotEmpty() -> ParseResult.Recovered(rules, unreadable, truncated = false)
            else -> ParseResult.Invalid
        }
    }

    /**
     * Tulis [envelope] ke [uri] lewat stream (mode `wt` = potong isi lama, supaya menimpa file
     * yang lebih panjang tidak menyisakan sampah). Melempar exception mentah bila gagal;
     * pemanggil yang mencatat ke log.
     */
    @OptIn(ExperimentalSerializationApi::class)
    suspend fun writeToUri(resolver: ContentResolver, uri: Uri, envelope: Envelope): Unit = withContext(Dispatchers.IO) {
        val out = resolver.openOutputStream(uri, "wt") ?: throw IOException("openOutputStream null: $uri")
        BufferedOutputStream(out).use { buffered ->
            json.encodeToStream(Envelope.serializer(), envelope, buffered)
        }
    }

    /**
     * Baca & parse file di [uri] lewat stream, maksimal [MAX_FILE_BYTES]. File terlalu besar
     * atau bukan konfigurasi rule = [ParseResult.Invalid]; kegagalan I/O dilempar mentah.
     * [lenient]: lihat [parseElement].
     */
    @OptIn(ExperimentalSerializationApi::class)
    suspend fun readFromUri(resolver: ContentResolver, uri: Uri, lenient: Boolean = false): ParseResult = withContext(Dispatchers.IO) {
        // Panjang tidak dilaporkan semua provider: gagal baca panjang BUKAN alasan menolak file
        // (batas ukuran tetap dijaga LimitedInputStream di bawah).
        val declared = runCatching { resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } }.getOrNull() ?: -1L
        if (declared > MAX_FILE_BYTES) return@withContext ParseResult.Invalid
        val input = resolver.openInputStream(uri) ?: throw IOException("openInputStream null: $uri")
        val root = try {
            BufferedInputStream(LimitedInputStream(input, MAX_FILE_BYTES)).use { buffered ->
                json.decodeFromStream(JsonElement.serializer(), buffered)
            }
        } catch (e: SerializationException) {
            // Bukan JSON valid (terpotong/rusak): baca ulang lewat stream dan selamatkan rule yang utuh.
            return@withContext salvageFromUri(resolver, uri)
        } catch (e: LimitExceededException) {
            return@withContext ParseResult.Invalid
        }
        parseElement(root, lenient)
    }

    private fun salvageFromUri(resolver: ContentResolver, uri: Uri): ParseResult {
        val input = resolver.openInputStream(uri) ?: throw IOException("openInputStream null: $uri")
        return try {
            InputStreamReader(LimitedInputStream(input, MAX_FILE_BYTES), Charsets.UTF_8).buffered().use { reader ->
                fromSalvage(RuleJsonSalvage.salvage(reader))
            }
        } catch (e: LimitExceededException) {
            ParseResult.Invalid
        }
    }

    private class LimitExceededException : IOException("file melebihi batas $MAX_FILE_BYTES byte")

    /** Pembatas ukuran untuk provider yang tidak melaporkan panjang file. */
    private class LimitedInputStream(source: InputStream, private val limit: Long) : FilterInputStream(source) {
        private var consumed = 0L

        override fun read(): Int {
            val b = super.read()
            if (b >= 0) count(1)
            return b
        }

        override fun read(buffer: ByteArray, off: Int, len: Int): Int {
            val n = super.read(buffer, off, len)
            if (n > 0) count(n.toLong())
            return n
        }

        private fun count(n: Long) {
            consumed += n
            if (consumed > limit) throw LimitExceededException()
        }
    }
}
