package com.elprompter.promptvault.shizuku

import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Logika murni pengumpulan diagnostik di sisi service Shizuku (Batch 1.0.40, disederhanakan di 1.0.41
 * menjadi SATU jenis: logcat app yang disaring). Dipisah dari [FileOpsUserService] supaya bisa diuji
 * JVM tanpa kelas Binder.
 *
 * Prinsip: SEKALI JALAN, bukan streaming. Perintah di-hardcode (whitelist), argumen
 * divalidasi ketat, keluaran dibatasi baris dan karakter, tiap perintah punya timeout.
 */
object DiagnosticCommands {

    const val LOGCAT_BIN = "/system/bin/logcat"

    const val MIN_LOGCAT_LINES = 100

    /** Batas atas baris yang boleh diminta app (Batch 1.0.42: 5000 -> 10_000). */
    const val MAX_LOGCAT_LINES = 10_000

    /**
     * Batas karakter hasil logcat (Batch 1.0.42: 190_000 -> 300_000). String dikirim lewat Binder sebagai
     * UTF-16 (2 byte/karakter): 300_000 karakter = ~600 KB, di bawah buffer transaksi Binder (~1 MB, ~1015 KB
     * di perangkat halaman 16 KB). Jangan dinaikkan mendekati 500_000: balasan yang melewati buffer gagal total
     * (hasil hilang), lebih buruk daripada terpotong. Bila perangkat menolak, app mengulang dengan baris lebih
     * sedikit (`DiagnosticCaptureStore.LOGCAT_FALLBACK_LINES`).
     */
    const val LOGCAT_MAX_CHARS = 300_000
    const val MAX_LINE_CHARS = 2000

    const val COMMAND_TIMEOUT_MS = 10_000L
    private const val READER_JOIN_MS = 2_000L

    /**
     * Catatan di hasil logcat: apa yang disimpan. Jumlah baris yang dibuang ada di baris `# exit=...`
     * (`filteredOut=`), supaya penyaringan bisa diaudit dan hasil kosong tidak terbaca sebagai tombol rusak.
     */
    const val LOGCAT_FILTER_NOTE =
        "# filter=status-app: semua baris W/E/F dari proses app + tag status (crash, frame terlewat, " +
            "GC/ART, WorkManager, Shizuku, tag app); baris sistem/OEM lain dibuang (jumlah: filteredOut)\n"

    private val PACKAGE_NAME_REGEX = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")

    fun isValidPackageName(name: String?): Boolean =
        name != null && name.length <= 255 && PACKAGE_NAME_REGEX.matches(name)

    fun clampLogcatLines(requested: Int): Int = requested.coerceIn(MIN_LOGCAT_LINES, MAX_LOGCAT_LINES)

    /** `null` bila pid tidak valid. `-d` = dump buffer lalu keluar (bukan streaming). */
    fun logcatCommand(pid: Int): List<String>? =
        if (pid > 0) listOf(LOGCAT_BIN, "-d", "-v", "threadtime", "--pid=$pid") else null

    // ---- Penyaring logcat: hanya informasi/status app sendiri (Batch 1.0.41) ----

    /** `MM-DD HH:MM:SS.mmm PID TID P TAG: pesan` (format `-v threadtime`); grup 1 = prioritas, grup 2 = tag. */
    private val THREADTIME_REGEX =
        Regex("^\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}\\s+\\d+\\s+\\d+\\s+([VDIWEFA])\\s+(.*?)\\s*:(?:\\s|$)")

    /** Prioritas yang SELALU disimpan: peringatan dan di atasnya adalah masalah nyata, bukan kebisingan. */
    private const val ALWAYS_KEEP_PRIORITIES = "WEFA"

    private const val BUFFER_MARKER = "--------- beginning of"

    /**
     * ART memberi tag log = nama proses dipotong 15 karakter TERAKHIR (batas nama thread kernel),
     * mis. `ter.promptvault`. Baris GC/JIT app ada di tag ini.
     */
    private const val PROCESS_TAG_MAX_CHARS = 15

    /** Tag status/kinerja yang disimpan di semua prioritas (V/D/I ikut). */
    private val STATUS_TAGS = setOf(
        "AndroidRuntime", "System.err", "StrictMode", // crash, exception, pelanggaran thread
        "Choreographer", "HWUI", "OpenGLRenderer", // frame terlewat / jank
        "ART", "art", // GC, JIT, lock contention
        "CrashLogger" // tag milik app sendiri
    )

    /** Awalan tag status: WorkManager (`WM-...`), Shizuku, dan tag app bila nanti ditambah. */
    private val STATUS_TAG_PREFIXES = listOf("WM-", "Shizuku", "PromptVault", "Sortify")

    /**
     * `true` = baris logcat (format threadtime) disimpan. Aturan: (1) penanda buffer dan baris kosong
     * dibuang; (2) baris yang BUKAN format threadtime (mis. pesan galat logcat sendiri) disimpan, tidak
     * boleh menyembunyikan kegagalan; (3) prioritas W/E/F/A selalu disimpan; (4) V/D/I hanya bila tag
     * termasuk status app: [processTag], [STATUS_TAGS], atau [STATUS_TAG_PREFIXES]. Sisanya (BLASTBufferQueue,
     * ViewRootImpl, InsetsController, event sentuh, tag OEM) dibuang.
     */
    fun isAppStatusLine(line: String, processTag: String): Boolean {
        if (line.isBlank() || line.startsWith(BUFFER_MARKER)) return false
        val match = THREADTIME_REGEX.find(line) ?: return true
        if (ALWAYS_KEEP_PRIORITIES.contains(match.groupValues[1])) return true
        val tag = match.groupValues[2]
        return tag == processTag || tag in STATUS_TAGS || STATUS_TAG_PREFIXES.any { tag.startsWith(it) }
    }

    /** Penyaring siap pakai untuk [packageName] (nama proses app = nama paket). */
    fun appStatusFilter(packageName: String): (String) -> Boolean {
        val processTag = packageName.takeLast(PROCESS_TAG_MAX_CHARS)
        return { line -> isAppStatusLine(line, processTag) }
    }

    /**
     * Penampung baris berbatas. [keepTail] = true menyimpan baris TERBARU (logcat, yang lama
     * dibuang); false menyimpan baris PERTAMA lalu berhenti menerima (tidak dipakai logcat). [accept] =
     * penyaring opsional: baris yang ditolak tidak dihitung ke batas dan dicatat di [filteredOut]. Aman
     * dipanggil dari thread pembaca dan thread pemanggil sekaligus.
     */
    class BoundedLines(
        private val maxLines: Int,
        private val maxChars: Int,
        private val keepTail: Boolean,
        private val accept: ((String) -> Boolean)? = null
    ) {
        private val lines = java.util.ArrayDeque<String>()
        private var chars = 0
        private var full = false

        /** Jumlah baris yang tidak ikut tersimpan karena melewati batas. */
        @get:Synchronized
        var dropped = 0
            private set

        /** Jumlah baris yang dibuang oleh penyaring [accept] (bukan karena batas ukuran). */
        @get:Synchronized
        var filteredOut = 0
            private set

        @Synchronized
        fun add(rawLine: String) {
            if (accept != null && !accept.invoke(rawLine)) {
                filteredOut++
                return
            }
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

    /**
     * Satu seksi hasil: header `## perintah`, baris metadata `# exit=...`, lalu keluaran mentah (setelah
     * [accept], bila ada). Bila tidak ada baris yang lolos, ditulis baris penjelas, bukan file kosong.
     */
    fun runSection(
        command: List<String>,
        maxLines: Int,
        maxChars: Int,
        keepTail: Boolean,
        accept: ((String) -> Boolean)? = null
    ): String {
        val sink = BoundedLines(maxLines, maxChars, keepTail, accept)
        val result = run(command, sink)
        return buildString {
            append("## ").append(command.joinToString(" ")).append('\n')
            append("# exit=").append(result.exitCode)
                .append(" timedOut=").append(result.timedOut)
                .append(" lines=").append(sink.size())
                .append(" dropped=").append(sink.dropped)
                .append(" filteredOut=").append(sink.filteredOut)
                .append(if (keepTail) " (dropped = baris TERLAMA)" else " (dropped = baris TERAKHIR)")
                .append('\n')
            if (result.startFailure != null) append(result.startFailure).append('\n')
            if (sink.size() == 0 && result.startFailure == null) {
                append("# (tidak ada baris yang lolos saring pada snapshot ini)\n")
            }
            append(sink.text()).append('\n')
        }
    }

    /** Header umum hasil; kontrak format: baris pertama selalu `# promptvault diagnostic`. */
    fun header(kind: String): String = "# promptvault diagnostic kind=$kind\n"
}
