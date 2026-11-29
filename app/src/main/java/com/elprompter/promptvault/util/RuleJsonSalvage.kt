package com.elprompter.promptvault.util

import com.elprompter.promptvault.data.Rule
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.Reader
import java.io.StringReader

/**
 * [Batch 1.0.30] Penyelamat rule dari teks JSON yang tidak sempurna (terpotong di clipboard,
 * file tidak tuntas ditulis, penyimpanan rusak). Parser JSON biasa menolak SELURUH teks bila
 * ada satu karakter yang kurang, sehingga rule yang sebenarnya utuh ikut tidak muncul.
 *
 * Cara kerja: memindai karakter demi karakter (aware string dan escape, jadi kurung kurawal di
 * dalam nilai teks tidak mengacaukan), menangkap setiap objek `{...}` terdalam yang tertutup
 * sempurna, lalu mendekode masing-masing sebagai [Rule]. Rule bersifat objek datar tanpa objek
 * bersarang, sehingga cara ini berlaku untuk array polos (export lama) maupun amplop
 * [RuleConfigFile.Envelope]. Objek yang terpotong di tengah tidak dikarang ulang: dibuang dan
 * ditandai lewat [Result.truncated].
 *
 * Murni dan streaming ([salvage] menerima [Reader]); satu objek dibatasi [MAX_OBJECT_CHARS].
 */
object RuleJsonSalvage {

    private const val MAX_OBJECT_CHARS = 64 * 1024

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * [rules] = rule utuh yang berhasil didekode (urutan kemunculan, id unik).
     * [unreadableObjects] = objek tertutup sempurna tetapi bukan rule yang valid.
     * [truncated] = teks berakhir sebelum struktur JSON tertutup (rule setelah titik putus hilang).
     */
    data class Result(val rules: List<Rule>, val unreadableObjects: Int, val truncated: Boolean)

    fun salvage(text: String): Result = salvage(StringReader(text))

    fun salvage(reader: Reader): Result {
        val input = if (reader is BufferedReader) reader else BufferedReader(reader)
        val rules = mutableListOf<Rule>()
        var unreadable = 0
        var capture: StringBuilder? = null
        var inString = false
        var escaped = false
        var depth = 0
        while (true) {
            val code = input.read()
            if (code < 0) break
            val c = code.toChar()
            capture?.append(c)
            if (inString) {
                when {
                    escaped -> escaped = false
                    c == '\\' -> escaped = true
                    c == '"' -> inString = false
                }
            } else {
                when (c) {
                    '"' -> inString = true
                    '[' -> depth++
                    ']' -> depth--
                    '{' -> {
                        depth++
                        capture = StringBuilder().append(c)
                    }
                    '}' -> {
                        depth--
                        val finished = capture
                        if (finished != null) {
                            val rule = decodeRule(finished.toString())
                            if (rule != null) rules.add(rule) else unreadable++
                            capture = null
                        }
                    }
                    else -> Unit
                }
            }
            if ((capture?.length ?: 0) > MAX_OBJECT_CHARS) {
                capture = null
                unreadable++
            }
        }
        return Result(
            rules = rules.distinctBy { it.id },
            unreadableObjects = unreadable,
            truncated = depth > 0 || inString
        )
    }

    private fun decodeRule(objectText: String): Rule? =
        runCatching { json.decodeFromString(Rule.serializer(), objectText) }.getOrNull()
}
