package com.elprompter.promptvault.shizuku

import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Logika murni pengumpulan diagnostik di sisi service Shizuku (Batch 1.0.40).
 * Dipisah dari [FileOpsUserService] supaya bisa diuji JVM tanpa kelas Binder.
 *
 * Prinsip: SEKALI JALAN, bukan streaming. Perintah di-hardcode (whitelist), argumen
 * divalidasi ketat, keluaran dibatasi baris dan karakter, tiap perintah punya timeout.
 */
object DiagnosticCommands {

    const val LOGCAT_BIN = "/system/bin/logcat"
    const val DUMPSYS_BIN = "/system/bin/dumpsys"
    const val CMD_BIN = "/system/bin/cmd"

    const val MIN_LOGCAT_LINES = 100
    const val MAX_LOGCAT_LINES = 5000

    /** Batas karakter hasil logcat; String dikirim lewat Binder sebagai UTF-16 (2 byte/karakter). */
    const val LOGCAT_MAX_CHARS = 190_000
    const val DUMPSYS_PACKAGE_MAX_LINES = 3000
    const val DUMPSYS_PACKAGE_MAX_CHARS = 120_000
    const val APPOPS_MAX_LINES = 1000
    const val APPOPS_MAX_CHARS = 60_000
    const val MAX_LINE_CHARS = 2000

    const val COMMAND_TIMEOUT_MS = 10_000L
    private const val READER_JOIN_MS = 2_000L

    private val PACKAGE_NAME_REGEX = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")

    fun isValidPackageName(name: String?): Boolean =
        name != null && name.length <= 255 && PACKAGE_NAME_REGEX.matches(name)

    fun clampLogcatLines(requested: Int): Int = requested.coerceIn(MIN_LOGCAT_LINES, MAX_LOGCAT_LINES)

    /** `null` bila pid tidak valid. `-d` = dump buffer lalu keluar (bukan streaming). */
    fun logcatCommand(pid: Int): List<String>? =
        if (pid > 0) listOf(LOGCAT_BIN, "-d", "-v", "threadtime", "--pid=$pid") else null

    fun dumpsysPackageCommand(packageName: String): List<String>? =
        if (isValidPackageName(packageName)) listOf(DUMPSYS_BIN, "package", packageName) else null

    fun appOpsCommand(packageName: String): List<String>? =
        if (isValidPackageName(packageName)) listOf(CMD_BIN, "appops", "get", packageName) else null

    /**
     * Penampung baris berbatas. [keepTail] = true menyimpan baris TERBARU (logcat, yang lama
     * dibuang); false menyimpan baris PERTAMA lalu berhenti menerima (dumpsys). Aman dipanggil
     * dari thread pembaca dan thread pemanggil sekaligus.
     */
    class BoundedLines(
        private val maxLines: Int,
        private val maxChars: Int,
        private val keepTail: Boolean
    ) {
        private val lines = java.util.ArrayDeque<String>()
        private var chars = 0
        private var full = false

        /** Jumlah baris yang tidak ikut tersimpan karena melewati batas. */
        @get:Synchronized
        var dropped = 0
            private set

        @Synchronized
        fun add(rawLine: String) {
            val line = if (rawLine.length > MAX_LINE_CHARS) rawLine.substring(0, MAX_LINE_CHARS) else rawLine
            val cost = line.length + 1
            if (keepTail) {
                lines.addLast(line)
                chars += cost
                while (lines.isNotEmpty() && (lines.size > maxLines || chars > maxChars)) {
                    val removed = lines.pollFirst()
                    chars -= (removed?.length ?: 0) + 1
                    dropped++
                }
            } else if (!full && lines.size < maxLines && chars + cost <= maxChars) {
                lines.addLast(line)
                chars += cost
            } else {
                full = true
                dropped++
            }
        }

        @Synchronized
        fun text(): String = lines.joinToString("\n")

        @Synchronized
        fun size(): Int = lines.size
    }

    /** Hasil satu eksekusi: `exitCode` -1 bila timeout atau gagal start. */
    data class RunResult(val exitCode: Int, val timedOut: Boolean, val startFailure: String?)

    /**
     * Jalankan [command], gabungkan stdout+stderr ke [sink]. Pembaca di thread terpisah supaya
     * timeout tetap berlaku walau proses menggantung; proses dihentikan paksa saat lewat batas.
     */
    fun run(command: List<String>, sink: BoundedLines, timeoutMs: Long = COMMAND_TIMEOUT_MS): RunResult {
        val process = try {
            ProcessBuilder(command).redirectErrorStream(true).start()
        } catch (e: IOException) {
            return RunResult(-1, false, e.stackTraceToString())
        }
        runCatching { process.outputStream.close() }
        val reader = Thread({
            try {
                process.inputStream.bufferedReader(Charsets.UTF_8).use { input ->
                    while (true) {
                        val line = input.readLine() ?: break
                        sink.add(line)
                    }
                }
            } catch (_: IOException) {
                // Stream ditutup karena proses dihentikan (timeout): sisa keluaran memang tidak diambil.
            }
        }, "diag-reader")
        reader.isDaemon = true
        reader.start()
        val finished = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
        if (!finished) process.destroyForcibly()
        reader.join(READER_JOIN_MS)
        return RunResult(if (finished) process.exitValue() else -1, !finished, null)
    }

    /** Satu seksi hasil: header `## perintah`, baris metadata `# exit=...`, lalu keluaran mentah. */
    fun runSection(command: List<String>, maxLines: Int, maxChars: Int, keepTail: Boolean): String {
        val sink = BoundedLines(maxLines, maxChars, keepTail)
        val result = run(command, sink)
        return buildString {
            append("## ").append(command.joinToString(" ")).append('\n')
            append("# exit=").append(result.exitCode)
                .append(" timedOut=").append(result.timedOut)
                .append(" lines=").append(sink.size())
                .append(" dropped=").append(sink.dropped)
                .append(if (keepTail) " (dropped = baris TERLAMA)" else " (dropped = baris TERAKHIR)")
                .append('\n')
            if (result.startFailure != null) append(result.startFailure).append('\n')
            append(sink.text()).append('\n')
        }
    }

    /** Header umum hasil; kontrak format: baris pertama selalu `# promptvault diagnostic`. */
    fun header(kind: String): String = "# promptvault diagnostic kind=$kind\n"
}
