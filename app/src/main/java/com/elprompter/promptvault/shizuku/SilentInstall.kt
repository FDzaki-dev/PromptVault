package com.elprompter.promptvault.shizuku

import java.io.IOException
import java.io.InputStream
import java.util.concurrent.TimeUnit

/**
 * Batch 1.0.99: logika instal APK diam-diam lewat Shizuku. APK dialirkan ke `pm install -r -S <ukuran>` lewat stdin
 * oleh [FileOpsUserService.installApk] (proses UID shell/root), jadi proses itu tidak perlu membaca folder privat app.
 * Tanpa import Android supaya bisa diuji di JVM; pembungkus `ParcelFileDescriptor` ada di service.
 *
 * Balasan service ke app berupa satu String: [RESULT_OK] bila `pm` melapor `Success` dengan exit 0, selain itu
 * [FAILURE_PREFIX] + keluaran mentah `pm` (dibatasi [MAX_DETAIL_CHARS]) tanpa tafsiran. Setelah instal sukses pada paket
 * app sendiri, sistem mematikan proses app, jadi balasan bisa saja tidak pernah sampai: itu bukan kegagalan.
 */
object SilentInstall {

    const val RESULT_OK = "OK"
    const val FAILURE_PREFIX = "FAIL: "

    /** Batas ukuran APK yang diterima; APK app ini puluhan MB, nilai ini hanya pagar terhadap berkas salah. */
    const val MAX_APK_BYTES = 512L * 1024 * 1024
    const val INSTALL_TIMEOUT_MS = 180_000L
    const val MAX_DETAIL_CHARS = 300

    private const val MAX_OUTPUT_CHARS = 8_192
    private const val COPY_BUFFER_BYTES = 64 * 1024
    private const val READER_JOIN_MS = 2_000L
    private const val SUCCESS_LINE = "Success"

    /** Hasil di sisi app: [success] `true` hanya untuk [RESULT_OK]; [detail] = teks mentah dari service untuk log. */
    data class Result(val success: Boolean, val detail: String)

    fun isValidApkSize(size: Long): Boolean = size in 1..MAX_APK_BYTES

    /** `null` bila ukuran tidak valid. `-r` = timpa paket yang sama (data tetap); APK dibaca dari stdin sepanjang [size] byte. */
    fun installCommand(size: Long): List<String>? =
        if (isValidApkSize(size)) listOf("pm", "install", "-r", "-S", size.toString()) else null

    fun failure(detail: String): String = FAILURE_PREFIX + detail.trim().take(MAX_DETAIL_CHARS)

    /** Sukses HANYA bila exit 0 dan ada baris `Success` persis; selain itu keluaran mentah ikut dilaporkan. */
    fun interpretOutput(output: String, exitCode: Int, timedOut: Boolean): String {
        if (timedOut) return failure("waktu habis (${INSTALL_TIMEOUT_MS / 1000} dtk), exit=$exitCode")
        val lines = output.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (exitCode == 0 && lines.any { it == SUCCESS_LINE }) return RESULT_OK
        val raw = if (lines.isEmpty()) "(tanpa keluaran)" else lines.joinToString(" | ")
        return failure("exit=$exitCode $raw")
    }

    /** Balasan service -> [Result]; `null`/kosong dianggap gagal (service lama atau balasan hilang). */
    fun parseReply(reply: String?): Result = when {
        reply == RESULT_OK -> Result(true, RESULT_OK)
        reply.isNullOrBlank() -> Result(false, failure("tanpa balasan dari service"))
        reply.startsWith(FAILURE_PREFIX) -> Result(false, reply)
        else -> Result(false, failure(reply))
    }

    /**
     * Jalankan [command] dengan [apk] sebagai stdin dan gabungan stdout+stderr dibaca di thread lain, supaya tidak ada
     * deadlock pipa dan [timeoutMs] tetap berlaku bila `pm` menggantung (proses dihentikan paksa, pipa tertutup).
     * [apk] SELALU ditutup. Mengembalikan balasan siap kirim ([RESULT_OK] atau [failure]).
     */
    fun run(command: List<String>, apk: InputStream, timeoutMs: Long = INSTALL_TIMEOUT_MS): String {
        val process = try {
            ProcessBuilder(command).redirectErrorStream(true).start()
        } catch (e: IOException) {
            runCatching { apk.close() }
            return failure("gagal menjalankan ${command.firstOrNull()}: ${e.stackTraceToString()}")
        }
        val output = StringBuffer()
        val reader = Thread({
            try {
                process.inputStream.bufferedReader(Charsets.UTF_8).use { input ->
                    val buffer = CharArray(1024)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        if (output.length < MAX_OUTPUT_CHARS) output.append(buffer, 0, n)
                    }
                }
            } catch (_: IOException) {
                // Pipa ditutup karena proses dihentikan (timeout): sisa keluaran memang tidak diambil.
            }
        }, "install-reader")
        val writer = Thread({
            try {
                apk.use { input -> process.outputStream.use { out -> input.copyTo(out, COPY_BUFFER_BYTES) } }
            } catch (_: IOException) {
                // `pm` berhenti membaca (gagal lebih awal / dihentikan): alasannya ada di keluaran `pm`.
            }
        }, "install-writer")
        reader.isDaemon = true
        writer.isDaemon = true
        reader.start()
        writer.start()
        val finished = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
        if (!finished) process.destroyForcibly()
        writer.join(READER_JOIN_MS)
        reader.join(READER_JOIN_MS)
        return interpretOutput(output.toString(), if (finished) process.exitValue() else -1, !finished)
    }
}
