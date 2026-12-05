package com.elprompter.promptvault.util

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Process
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.elprompter.promptvault.shizuku.ShizukuManager
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Pengumpulan diagnostik performa untuk tab Diagnostik (Batch 1.0.40; Batch 1.0.41: satu jenis saja):
 * snapshot logcat proses app ini yang DISARING ke informasi/status app sendiri (penyaring ada di
 * service Shizuku, lihat `DiagnosticCommands.isAppStatusLine`). SEKALI JALAN per ketukan tombol,
 * BUKAN streaming, tanpa jadwal/pemantauan latar belakang.
 *
 * Penyimpanan: MediaStore.Files, `Documents/PromptVault/diagnostics/diag_logcat_<waktu>_<uuid8>.txt`
 * (pola sama dengan [CrashLogger], tanpa izin storage legacy). Retensi FIFO: maksimal [MAX_CAPTURES]
 * file `diag_*.txt`; yang tertua dihapus saat file baru tersimpan. Batch 1.0.76: pengumpulan perizinan
 * (`diag_perm_*`, dumpsys; Batch 1.0.74) dihapus lagi atas permintaan user. File `diag_perm_*.txt` lama di Documents
 * TIDAK dihapus otomatis: tetap tampil di daftar Diagnostik dan ikut retensi FIFO.
 *
 * [Batch 1.0.109] Restrukturisasi: file bukan lagi logcat mentah saja. Bagian ATAS = laporan analisis ([LogcatAnalyzer]: vonis,
 * konteks perangkat dari [DiagnosticContextReader], temuan berurut keparahan beserta bukti dan langkah berikutnya, riwayat
 * proses), bagian BAWAH (setelah [LogcatAnalyzer.LOG_MARKER]) = keluaran service Shizuku apa adanya. Mudah dipakai: [readSummary]
 * (untuk disalin ke chat) dan [buildShareIntent] (bagikan file tanpa mencari di file manager). Tetap SEKALI JALAN, tanpa
 * streaming/pemantauan latar belakang; kontrak AIDL/service tidak berubah.
 */
object DiagnosticCaptureStore {

    const val RELATIVE_DIR = "Documents/PromptVault/diagnostics/"
    const val MAX_CAPTURES = 50

    /** Jumlah baris logcat yang diminta ke service (service membatasi lagi lewat karakter). Batch 1.0.42: 2000 -> 10_000. */
    const val LOGCAT_REQUEST_LINES = 10_000

    /**
     * Permintaan ulang bila panggilan pertama melempar exception (mis. balasan melewati buffer Binder): baris lebih
     * sedikit supaya capture tidak hilang total. Hanya dipakai setelah [LOGCAT_REQUEST_LINES] gagal.
     */
    const val LOGCAT_FALLBACK_LINES = 1500

    /** Batas karakter yang ditampilkan di dialog pratinjau; file lengkap tetap utuh di Documents. */
    const val PREVIEW_MAX_CHARS = 12_000

    private const val FILE_PREFIX = "diag_logcat_"
    private const val SHARE_DIR = "diag_share"
    private const val FILE_PATTERN = "diag_%.txt"

    enum class Outcome { SAVED, SHIZUKU_NOT_READY, REJECTED, SERVICE_ERROR, STORAGE_FAILED }

    data class CaptureResult(val outcome: Outcome, val fileName: String? = null, val detail: String? = null)

    data class Entry(
        val uri: Uri,
        val displayName: String,
        val dateAddedEpochSeconds: Long,
        val sizeBytes: Long
    )

    data class Preview(val text: String, val truncated: Boolean)

    /**
     * `diag_logcat_<yyyyMMdd_HHmmss>_<id8>.txt`; cocok dengan [FILE_PATTERN] untuk query dan retensi.
     */
    fun buildFileName(timestamp: String, shortId: String): String = "$FILE_PREFIX${timestamp}_$shortId.txt"

    /** Jumlah file tertua yang harus dihapus agar total tersisa <= [max]. */
    fun excessCount(total: Int, max: Int = MAX_CAPTURES): Int = (total - max).coerceAtLeast(0)

    /** Potong teks untuk pratinjau (kepala teks); [Preview.truncated] = masih ada isi yang tidak ditampilkan. */
    fun truncatePreview(text: String, maxChars: Int = PREVIEW_MAX_CHARS): Preview =
        if (text.length <= maxChars) Preview(text, false) else Preview(text.substring(0, maxChars), true)

    /**
     * Kumpulkan SATU snapshot logcat tersaring lewat Shizuku lalu simpan. BLOCKING (menunggu service
     * sampai ~10 detik per percobaan; percobaan kedua dengan [LOGCAT_FALLBACK_LINES] hanya bila yang pertama
     * melempar exception): WAJIB dipanggil dari Dispatchers.IO.
     */
    fun capture(context: Context): CaptureResult {
        val service = ShizukuManager.service ?: return CaptureResult(Outcome.SHIZUKU_NOT_READY)
        val appContext = context.applicationContext
        val pid = Process.myPid()
        var raw: String? = null
        var failure: Exception? = null
        for (lines in intArrayOf(LOGCAT_REQUEST_LINES, LOGCAT_FALLBACK_LINES)) {
            try {
                raw = service.collectLogcat(pid, lines, appContext.packageName)
                failure = null
                break
            } catch (e: Exception) {
                failure = e
            }
        }
        failure?.let { return CaptureResult(Outcome.SERVICE_ERROR, detail = it.message ?: it.javaClass.simpleName) }
        if (raw == null) return CaptureResult(Outcome.REJECTED)
        return store(appContext, raw)
    }

    /** Analisis [raw] bersama konteks perangkat, simpan laporan + log mentah ke Documents, lalu terapkan retensi FIFO. */
    private fun store(appContext: Context, raw: String): CaptureResult {
        val fileName = buildFileName(
            timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()),
            shortId = UUID.randomUUID().toString().substring(0, 8)
        )
        val report = LogcatAnalyzer.analyze(raw, DiagnosticContextReader.read(appContext))
        return if (save(appContext, fileName, composeFile(report.head, raw))) {
            enforceRetention(appContext)
            CaptureResult(Outcome.SAVED, fileName)
        } else {
            CaptureResult(Outcome.STORAGE_FAILED)
        }
    }

    /** Isi berkas: [head] (laporan analisis), [LogcatAnalyzer.LOG_MARKER], lalu [raw] apa adanya. */
    fun composeFile(head: String, raw: String): String = head + "\n" + LogcatAnalyzer.LOG_MARKER + "\n" + raw

    /** Tulis file ke MediaStore; gagal tulis = baris MediaStore dibatalkan agar tidak ada file kosong. */
    private fun save(context: Context, fileName: String, content: String): Boolean {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            put(MediaStore.MediaColumns.RELATIVE_PATH, RELATIVE_DIR)
        }
        return try {
            val uri = resolver.insert(MediaStore.Files.getContentUri("external"), values) ?: return false
            val written = try {
                resolver.openOutputStream(uri)?.use { it.write(content.toByteArray(Charsets.UTF_8)) } != null
            } catch (e: Exception) {
                false
            }
            if (!written) runCatching { resolver.delete(uri, null, null) }
            written
        } catch (e: Exception) {
            false
        }
    }

    /** FIFO: hapus file tertua sampai jumlah tersisa <= [MAX_CAPTURES]. Hitung hanya penghapusan yang berhasil. */
    private fun enforceRetention(context: Context) {
        try {
            val resolver = context.contentResolver
            val collection = MediaStore.Files.getContentUri("external")
            val selection = "${MediaStore.MediaColumns.RELATIVE_PATH} = ? AND " +
                "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?"
            val sortOrder = "${MediaStore.MediaColumns.DATE_ADDED} ASC, ${MediaStore.MediaColumns._ID} ASC"
            resolver.query(
                collection,
                arrayOf(MediaStore.MediaColumns._ID),
                selection,
                arrayOf(RELATIVE_DIR, FILE_PATTERN),
                sortOrder
            )?.use { cursor ->
                var excess = excessCount(cursor.count)
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                while (excess > 0 && cursor.moveToNext()) {
                    val uri = ContentUris.withAppendedId(collection, cursor.getLong(idColumn))
                    val deleted = try {
                        resolver.delete(uri, null, null)
                    } catch (e: Exception) {
                        0
                    }
                    if (deleted > 0) excess--
                }
            }
        } catch (e: Exception) {
            // Best-effort: gagal retensi tidak boleh menggagalkan capture yang sudah tersimpan.
        }
    }

    /** Daftar hasil pengumpulan, terbaru dulu. Aman dipanggil dari IO thread. */
    fun list(context: Context): List<Entry> {
        val resolver = context.contentResolver
        val collection = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.SIZE
        )
        val selection = "${MediaStore.MediaColumns.RELATIVE_PATH} = ? AND " +
            "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?"
        val sortOrder = "${MediaStore.MediaColumns.DATE_ADDED} DESC, ${MediaStore.MediaColumns._ID} DESC"
        val results = mutableListOf<Entry>()
        try {
            resolver.query(collection, projection, selection, arrayOf(RELATIVE_DIR, FILE_PATTERN), sortOrder)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                while (cursor.moveToNext()) {
                    results.add(
                        Entry(
                            uri = ContentUris.withAppendedId(collection, cursor.getLong(idCol)),
                            displayName = cursor.getString(nameCol),
                            dateAddedEpochSeconds = cursor.getLong(dateCol),
                            sizeBytes = cursor.getLong(sizeCol)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Fail-safe: list kosong daripada crash layar Diagnostik (pola sama CrashLogger.listLogs).
        }
        return results
    }

    /**
     * Bagian laporan (sebelum log mentah) satu hasil, siap disalin ke chat; file format lama = 40 baris pertama. Hanya kepala
     * file yang dibaca ([readPreview]). Aman dipanggil dari IO thread.
     */
    fun readSummary(context: Context, uri: Uri): String = LogcatAnalyzer.reportHead(readPreview(context, uri).text)

    /**
     * Intent bagikan untuk [entry]: berkas disalin (stream berbuffer) ke cache `diag_share/` lalu dibagikan lewat FileProvider yang
     * sudah ada (`file_paths.xml` cache-path); salinan lama dihapus supaya cache tidak menumpuk. `null` bila gagal baca/salin.
     * BLOCKING: panggil dari IO thread.
     */
    fun buildShareIntent(context: Context, entry: Entry): Intent? = try {
        val dir = File(context.cacheDir, SHARE_DIR)
        // Hasil mkdirs()/delete() dipakai (SpotBugs RV_RETURN_VALUE_IGNORED): gagal buat folder = batal; salinan lama yang gagal dihapus dijadwalkan.
        if (!dir.isDirectory && !dir.mkdirs() && !dir.isDirectory) throw IOException("cache share dir")
        dir.listFiles()?.forEach { if (!it.delete()) it.deleteOnExit() }
        val target = File(dir, entry.displayName)
        val copied = context.contentResolver.openInputStream(entry.uri)?.use { input ->
            target.outputStream().buffered().use { output -> input.copyTo(output) }
            true
        } ?: false
        if (!copied) {
            null
        } else {
            val shared = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", target)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, shared)
                putExtra(Intent.EXTRA_SUBJECT, entry.displayName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Intent.createChooser(send, entry.displayName)
        }
    } catch (_: Exception) {
        null
    }

    /**
     * Baca pratinjau satu hasil: hanya kepala file (maks [PREVIEW_MAX_CHARS] karakter) lewat stream
     * berbuffer, file tidak dimuat utuh ke memori. Aman dipanggil dari IO thread.
     */
    fun readPreview(context: Context, uri: Uri): Preview = try {
        val head = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
            val buffer = CharArray(PREVIEW_MAX_CHARS + 1)
            var filled = 0
            while (filled < buffer.size) {
                val read = reader.read(buffer, filled, buffer.size - filled)
                if (read < 0) break
                filled += read
            }
            String(buffer, 0, filled)
        }
        if (head == null) Preview("(gagal buka file)", false) else truncatePreview(head)
    } catch (e: Exception) {
        Preview("(gagal baca file: ${e.message})", false)
    }
}
