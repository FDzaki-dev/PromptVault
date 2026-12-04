package com.elprompter.promptvault.shizuku

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * Batch 1.0.99/1.0.101: logika instal APK diam-diam lewat Shizuku. APK dialirkan PER POTONGAN lewat Binder
 * ([pump] di sisi app -> [IFileOpsService.installWrite]) ke stdin `cmd package install -r -S <ukuran>` yang dijalankan
 * [Session] di proses UID shell/root; tidak ada fd berkas app yang dikirim ke proses lain. Tanpa import Android supaya
 * bisa diuji di JVM.
 *
 * Balasan service ke app berupa satu String: [RESULT_OK] bila perintah melapor `Success` dengan exit 0, selain itu
 * [FAILURE_PREFIX] + rincian (keluaran mentah, jumlah byte tertulis, galat tulis) dibatasi [MAX_DETAIL_CHARS]. Setelah instal
 * sukses pada paket app sendiri, sistem mematikan proses app, jadi balasan bisa saja tidak pernah sampai: itu bukan kegagalan.
 */
object SilentInstall {

    const val RESULT_OK = "OK"
    const val FAILURE_PREFIX = "FAIL: "

    /** Batas ukuran APK yang diterima; APK app ini puluhan MB, nilai ini hanya pagar terhadap berkas salah. */
    const val MAX_APK_BYTES = 512L * 1024 * 1024
    const val INSTALL_TIMEOUT_MS = 180_000L
    const val WRITE_TIMEOUT_MS = 60_000L
    const val MAX_DETAIL_CHARS = 400

    /** Ukuran satu potongan Binder (batas buffer transaksi ~1 MB per proses). */
    const val CHUNK_BYTES = 128 * 1024

    /** `pm` hanyalah skrip `cmd package "$@"` yang mencari `cmd` lewat PATH; path absolut tidak bergantung pada env service. */
    const val CMD_BIN = "/system/bin/cmd"

    private const val MAX_OUTPUT_CHARS = 8_192
    private const val READER_JOIN_MS = 2_000L
    private const val SUCCESS_LINE = "Success"

    /** Hasil di sisi app: [success] `true` hanya untuk [RESULT_OK]; [detail] = teks mentah dari service untuk log. */
    data class Result(val success: Boolean, val detail: String)

    fun isValidApkSize(size: Long): Boolean = size in 1..MAX_APK_BYTES

    /** `null` bila ukuran tidak valid. `-r` = timpa paket yang sama (data tetap); APK dibaca dari stdin sepanjang [size] byte. */
    fun installCommand(size: Long): List<String>? =
        if (isValidApkSize(size)) listOf(CMD_BIN, "package", "install", "-r", "-S", size.toString()) else null

    fun failure(detail: String): String = FAILURE_PREFIX + detail.trim().take(MAX_DETAIL_CHARS)

    /**
     * Sukses HANYA bila exit 0 dan ada baris `Success` persis; selain itu keluaran mentah ikut dilaporkan. [extra] = rincian
     * tambahan (mis. byte tertulis) yang hanya ikut pada kegagalan.
     */
    fun interpretOutput(output: String, exitCode: Int, timedOut: Boolean, extra: String = ""): String {
        val suffix = if (extra.isBlank()) "" else " $extra"
        if (timedOut) return failure("waktu habis (${INSTALL_TIMEOUT_MS / 1000} dtk), exit=$exitCode$suffix")
        val lines = output.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (exitCode == 0 && lines.any { it == SUCCESS_LINE }) return RESULT_OK
        val raw = if (lines.isEmpty()) "(tanpa keluaran)" else lines.joinToString(" | ")
        return failure("exit=$exitCode$suffix $raw")
    }

    /** Balasan service -> [Result]; `null`/kosong dianggap gagal (service lama atau balasan hilang). */
    fun parseReply(reply: String?): Result = when {
        reply == RESULT_OK -> Result(true, RESULT_OK)
        reply.isNullOrBlank() -> Result(false, failure("tanpa balasan dari service"))
        reply.startsWith(FAILURE_PREFIX) -> Result(false, reply)
        else -> Result(false, failure(reply))
    }

    /**
     * Sisi app: baca [input] per [CHUNK_BYTES] dan serahkan ke [write]; berhenti bila [write] mengembalikan `false`.
     * Mengembalikan jumlah byte yang diterima [write]. Stream TIDAK ditutup di sini.
     */
    fun pump(input: InputStream, write: (ByteArray) -> Boolean): Long {
        val buffer = ByteArray(CHUNK_BYTES)
        var sent = 0L
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            val chunk = if (n == buffer.size) buffer else buffer.copyOf(n)
            if (!write(chunk)) break
            sent += n
        }
        return sent
    }

    /**
     * Satu proses instal: stdin diisi potongan demi potongan lewat [write], gabungan stdout+stderr dibaca di thread lain
     * supaya tidak ada deadlock pipa. Tiap tulis dibatasi [writeTimeoutMs] (proses dihentikan paksa bila macet) dan
     * [finish] dibatasi `timeoutMs`. Galat tulis TIDAK ditelan: ikut dilaporkan di [finish].
     */
    class Session private constructor(
        private val process: Process,
        private val expectedBytes: Long,
        private val writeTimeoutMs: Long
    ) {
        private val output = StringBuffer()
        private val stdin: OutputStream = process.outputStream
        private val writer = Executors.newSingleThreadExecutor { r -> Thread(r, "install-writer").apply { isDaemon = true } }
        private val reader = Thread({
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
                // Pipa ditutup karena proses dihentikan (timeout/abort): sisa keluaran memang tidak diambil.
            }
        }, "install-reader").apply { isDaemon = true }

        @Volatile
        var bytesWritten = 0L
            private set

        @Volatile
        var writeError: String? = null
            private set

        @Volatile
        private var stdinClosed = false

        init {
            reader.start()
        }

        /** `false` = pipa putus / waktu habis; alasannya disimpan di [writeError] dan ikut di balasan [finish]. */
        fun write(chunk: ByteArray): Boolean {
            if (stdinClosed) return false
            val task = writer.submit(Runnable { stdin.write(chunk) })
            val error = try {
                task.get(writeTimeoutMs, TimeUnit.MILLISECONDS)
                null
            } catch (_: TimeoutException) {
                task.cancel(true)
                process.destroyForcibly()
                "waktu habis menulis stdin (${writeTimeoutMs / 1000} dtk)"
            } catch (e: ExecutionException) {
                (e.cause ?: e).toString()
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                "dihentikan"
            }
            if (error == null) {
                bytesWritten += chunk.size
                return true
            }
            writeError = error
            closeStdin()
            return false
        }

        /** Tutup stdin, tunggu proses, lalu balas [RESULT_OK] atau [failure]. Sesi selesai sesudah ini. */
        fun finish(timeoutMs: Long = INSTALL_TIMEOUT_MS): String {
            closeStdin()
            val finished = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
            if (!finished) process.destroyForcibly()
            reader.join(READER_JOIN_MS)
            writer.shutdownNow()
            return interpretOutput(output.toString(), if (finished) process.exitValue() else -1, !finished, diagnostics())
        }

        /** Hentikan paksa (sesi usang diganti sesi baru). */
        fun abort() {
            process.destroyForcibly()
            closeStdin()
            writer.shutdownNow()
            reader.join(READER_JOIN_MS)
        }

        private fun diagnostics(): String {
            val err = writeError
            val complete = expectedBytes <= 0 || bytesWritten == expectedBytes
            if (err == null && complete) return ""
            val sent = if (expectedBytes > 0) "$bytesWritten/$expectedBytes" else "$bytesWritten"
            return "[tulis=$sent byte" + (if (err != null) ", galat=$err" else "") + "]"
        }

        private fun closeStdin() {
            if (stdinClosed) return
            stdinClosed = true
            runCatching { stdin.close() }
        }

        companion object {
            /** Melempar [IOException] bila proses tidak bisa dimulai. */
            fun start(command: List<String>, expectedBytes: Long = -1L, writeTimeoutMs: Long = WRITE_TIMEOUT_MS): Session =
                Session(ProcessBuilder(command).redirectErrorStream(true).start(), expectedBytes, writeTimeoutMs)
        }
    }
}
