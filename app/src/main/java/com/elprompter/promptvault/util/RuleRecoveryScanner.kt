package com.elprompter.promptvault.util

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import com.elprompter.promptvault.data.Rule
import com.elprompter.promptvault.data.isValidImportedRule
import com.elprompter.promptvault.data.rulePatternKey
import com.elprompter.promptvault.data.ruleSignature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * [Batch 1.0.31] Pemulihan rule dari file di penyimpanan setelah data aplikasi direset atau
 * aplikasi dipasang ulang. Rule di DataStore ikut terhapus, tetapi file hasil ekspor atau
 * cadangan di folder Documents tetap ada, dan sebagian bisa rusak atau terpotong.
 *
 * Alur: (1) kumpulkan file .json di Documents (atau folder pilihan user lewat SAF) dengan batas
 * kedalaman dan jumlah, (2) baca tiap file lewat [RuleConfigFile.readFromUri] mode lenient (file
 * rusak diselamatkan per rule lewat [RuleJsonSalvage]), (3) [buildResult] menyaring: rule yang
 * SUDAH ada di aplikasi (id sama atau folder+pattern sama) tidak ditawarkan sama sekali, jadi
 * tidak ada yang ditimpa. Pemindaian TIDAK PERNAH menulis apa pun; penambahan rule terjadi hanya
 * setelah user memilih, lewat RuleRepository.restoreMissingRules.
 *
 * Bagian pure ([buildResult], [collectJsonFiles], [isCandidateJsonName], [isSkippedDirectoryName])
 * diuji JVM. I/O Android ([scanDocuments], [scanTree]) diverifikasi di CI dan device.
 *
 * Batas jujur: cadangan konfigurasi vault (`.promptvault_config_backup.json`) yang file-nya
 * sendiri terpotong tidak terbaca (rule ada di dalam teks bersarang); file valid terbaca penuh.
 */
object RuleRecoveryScanner {

    const val MAX_DEPTH = 3
    const val MAX_JSON_FILES = 100
    const val MAX_ENTRIES_VISITED = 4000

    /** File lebih besar dari ini dilewati: file rule dan cadangan jauh lebih kecil. */
    const val MAX_SCAN_FILE_BYTES = 1L * 1024 * 1024

    /** Folder log crash tidak berisi rule. */
    private val SKIPPED_DIR_NAMES = setOf("logs")

    /** Rule yang terbaca dari satu file. [damaged] = file rusak atau terpotong, hanya sebagian yang selamat. */
    data class FoundFile(val name: String, val modifiedMillis: Long, val rules: List<Rule>, val damaged: Boolean)

    /**
     * Satu rule yang bisa dipulihkan. [conflictFolder] != null = di aplikasi sudah ada rule dengan
     * pattern identik tetapi nama folder berbeda; ditandai agar user menimbang sebelum memilih.
     */
    data class Candidate(
        val rule: Rule,
        val sourceName: String,
        val sourceModifiedMillis: Long,
        val sourceDamaged: Boolean,
        val conflictFolder: String?
    )

    data class ScanResult(
        val candidates: List<Candidate>,
        val filesExamined: Int,
        val filesWithRules: Int,
        val damagedFiles: Int,
        val alreadyPresent: Int,
        val invalidSkipped: Int,
        val limitReached: Boolean,
        val accessDenied: Boolean
    )

    /** Hasil [collectJsonFiles]. */
    data class FileCollection(val files: List<File>, val limitReached: Boolean)

    fun emptyResult(accessDenied: Boolean = false): ScanResult = ScanResult(
        candidates = emptyList(),
        filesExamined = 0,
        filesWithRules = 0,
        damagedFiles = 0,
        alreadyPresent = 0,
        invalidSkipped = 0,
        limitReached = false,
        accessDenied = accessDenied
    )

    fun isCandidateJsonName(name: String): Boolean = name.endsWith(".json", ignoreCase = true)

    fun isSkippedDirectoryName(name: String): Boolean = name.lowercase(Locale.ROOT) in SKIPPED_DIR_NAMES

    /**
     * Pure. File diurutkan dari yang TERBARU; bila id yang sama muncul di beberapa file, versi di
     * file terbaru yang dipakai. Rule dilewati (dihitung di [ScanResult.alreadyPresent]) bila id
     * ATAU folder+pattern-nya sudah ada di [current]; rule tidak valid dihitung di
     * [ScanResult.invalidSkipped]; salinan identik (folder+pattern) dari file lain ditawarkan sekali.
     */
    fun buildResult(
        found: List<FoundFile>,
        current: List<Rule>,
        filesExamined: Int,
        limitReached: Boolean = false
    ): ScanResult {
        val currentIds = current.mapTo(HashSet()) { it.id }
        val currentSignatures = current.mapTo(HashSet()) { ruleSignature(it) }
        val folderByPattern = HashMap<String, String>()
        for (rule in current) folderByPattern.putIfAbsent(rulePatternKey(rule), rule.folderName)

        val seenIds = HashSet<String>()
        val offeredSignatures = HashSet<String>()
        val candidates = mutableListOf<Candidate>()
        var present = 0
        var invalid = 0
        for (file in found.sortedByDescending { it.modifiedMillis }) {
            for (rule in file.rules) {
                if (!seenIds.add(rule.id)) continue
                val signature = ruleSignature(rule)
                if (!isValidImportedRule(rule)) {
                    invalid++
                } else if (rule.id in currentIds || signature in currentSignatures) {
                    present++
                } else if (offeredSignatures.add(signature)) {
                    val conflict = folderByPattern[rulePatternKey(rule)]
                    candidates.add(Candidate(rule, file.name, file.modifiedMillis, file.damaged, conflict))
                }
            }
        }
        return ScanResult(
            candidates = candidates,
            filesExamined = filesExamined,
            filesWithRules = found.size,
            damagedFiles = found.count { it.damaged },
            alreadyPresent = present,
            invalidSkipped = invalid,
            limitReached = limitReached,
            accessDenied = false
        )
    }

    /**
     * Pure (java.io saja). Telusuri [root] secara melebar sampai [maxDepth] dan maksimal
     * [maxEntries] entri; kumpulkan file .json, lewati folder log. [FileCollection.limitReached] =
     * penelusuran berhenti karena batas entri.
     */
    fun collectJsonFiles(root: File, maxDepth: Int = MAX_DEPTH, maxEntries: Int = MAX_ENTRIES_VISITED): FileCollection {
        val files = ArrayList<File>()
        val queue = ArrayList<Pair<File, Int>>()
        queue.add(root to 0)
        var visited = 0
        var index = 0
        var limit = false
        while (index < queue.size && !limit) {
            val (dir, depth) = queue[index++]
            val children = dir.listFiles() ?: continue
            for (child in children) {
                if (++visited > maxEntries) {
                    limit = true
                    break
                }
                if (child.isDirectory) {
                    if (depth < maxDepth && !isSkippedDirectoryName(child.name)) queue.add(child to depth + 1)
                } else if (isCandidateJsonName(child.name)) {
                    files.add(child)
                }
            }
        }
        return FileCollection(files, limit)
    }

    /** Folder Documents publik. Dibaca langsung lewat java.io (app memiliki izin akses semua file). */
    @Suppress("DEPRECATION")
    private fun documentsDir(): File = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)

    /** Android 11+ butuh izin akses semua file untuk membaca file buatan instalasi lama. */
    fun canReadDocumentsDirectly(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Environment.isExternalStorageManager() else true

    /** Pindai Documents (rekursif terbatas). Hanya membaca; [current] = rule yang tersimpan di aplikasi saat ini. */
    suspend fun scanDocuments(resolver: ContentResolver, current: List<Rule>): ScanResult = withContext(Dispatchers.IO) {
        if (!canReadDocumentsDirectly()) return@withContext emptyResult(accessDenied = true)
        val root = documentsDir()
        if (!root.isDirectory) return@withContext emptyResult()
        val collected = collectJsonFiles(root)
        val eligible = collected.files
            .filter { it.length() in 1..MAX_SCAN_FILE_BYTES }
            .sortedByDescending { it.lastModified() }
        val toRead = eligible.take(MAX_JSON_FILES)
        val found = ArrayList<FoundFile>()
        for (file in toRead) {
            currentCoroutineContext().ensureActive()
            val displayName = file.relativeTo(root).path
            readFile(resolver, file.toUri(), displayName, file.lastModified())?.let { found.add(it) }
        }
        buildResult(found, current, toRead.size, collected.limitReached || eligible.size > toRead.size)
    }

    private class DocEntry(val doc: DocumentFile, val name: String, val modifiedMillis: Long)

    /** Pindai folder pilihan user (SAF tree Uri) dengan batas yang sama seperti [scanDocuments]. */
    suspend fun scanTree(context: Context, treeUri: Uri, current: List<Rule>): ScanResult = withContext(Dispatchers.IO) {
        val root = runCatching { DocumentFile.fromTreeUri(context, treeUri) }.getOrNull()
        if (root == null || !root.isDirectory) return@withContext emptyResult(accessDenied = true)
        val entries = ArrayList<DocEntry>()
        val queue = ArrayList<Pair<DocumentFile, Int>>()
        queue.add(root to 0)
        var visited = 0
        var index = 0
        var limit = false
        while (index < queue.size && !limit) {
            currentCoroutineContext().ensureActive()
            val (dir, depth) = queue[index++]
            for (child in dir.listFiles()) {
                if (++visited > MAX_ENTRIES_VISITED) {
                    limit = true
                    break
                }
                val name = child.name ?: continue
                if (child.isDirectory) {
                    if (depth < MAX_DEPTH && !isSkippedDirectoryName(name)) queue.add(child to depth + 1)
                } else if (isCandidateJsonName(name) && child.length() in 1..MAX_SCAN_FILE_BYTES) {
                    entries.add(DocEntry(child, name, child.lastModified()))
                }
            }
        }
        val sorted = entries.sortedByDescending { it.modifiedMillis }
        val toRead = sorted.take(MAX_JSON_FILES)
        val found = ArrayList<FoundFile>()
        for (entry in toRead) {
            currentCoroutineContext().ensureActive()
            readFile(context.contentResolver, entry.doc.uri, entry.name, entry.modifiedMillis)?.let { found.add(it) }
        }
        buildResult(found, current, toRead.size, limit || sorted.size > toRead.size)
    }

    /** `null` = file tidak berisi rule yang bisa dibaca (atau gagal dibaca; satu file buruk tidak menghentikan pemindaian). */
    private suspend fun readFile(resolver: ContentResolver, uri: Uri, name: String, modifiedMillis: Long): FoundFile? {
        val parsed = try {
            RuleConfigFile.readFromUri(resolver, uri, lenient = true)
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            return null
        }
        return when (parsed) {
            is RuleConfigFile.ParseResult.Success ->
                if (parsed.rules.isEmpty()) null else FoundFile(name, modifiedMillis, parsed.rules, damaged = false)
            is RuleConfigFile.ParseResult.Recovered -> FoundFile(name, modifiedMillis, parsed.rules, damaged = true)
            else -> null
        }
    }
}
