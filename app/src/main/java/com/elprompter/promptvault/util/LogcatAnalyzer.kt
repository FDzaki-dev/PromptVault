package com.elprompter.promptvault.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * [Batch 1.0.109] Analisis hasil logcat Diagnostik menjadi laporan yang langsung bisa ditindaklanjuti (logika murni, tanpa
 * Android, diuji JVM). Dulu file diagnostik = daftar baris mentah yang harus dibaca manual; sekarang bagian ATAS file berisi
 * vonis, konteks perangkat, dan TEMUAN berurut keparahan (tiap temuan: apa, bukti baris mentah, langkah berikutnya), lalu
 * baris mentah dari service Shizuku apa adanya di bawah penanda [LOG_MARKER] (audit).
 *
 * Prinsip (sejalan dengan gerbang PASS/FAIL/NOT VERIFIED proyek): kegagalan mengumpulkan log (exit bukan 0, timeout, exception
 * service, atau keluaran tanpa baris meta) TIDAK PERNAH dibaca sebagai bersih; vonisnya [Verdict.UNVERIFIED]. Vonis [Verdict.CLEAN]
 * hanya berarti "tidak ada temuan pada snapshot proses yang sedang berjalan", bukan jaminan app sehat (crash proses sebelumnya
 * ada di riwayat proses dan crash log, yang juga dilaporkan di sini).
 */
object LogcatAnalyzer {

    const val REPORT_VERSION = 2

    /** Pemisah antara bagian laporan (atas) dan log mentah service (bawah). Kontrak format: jangan diubah tanpa menaikkan [REPORT_VERSION]. */
    const val LOG_MARKER = "=== LOG (mentah dari service Shizuku; bagian di atas ini ringkasan analisis) ==="

    private const val VERDICT_PREFIX = "# VERDICT:"
    private const val EVIDENCE_CHARS = 200
    private const val JANK_SEVERE_FRAMES = 60
    private const val DAVEY_SEVERE_MS = 700
    private const val GC_ALLOC_WARN_COUNT = 3
    private const val GC_TOTAL_WARN_MS = 100.0
    private const val THERMAL_LIGHT = 1
    private const val THERMAL_MODERATE = 2
    private const val THERMAL_SEVERE = 3
    private const val HEADROOM_WARN = 0.85f
    private const val HEADROOM_SEVERE = 1.0f
    private const val BATTERY_WARN_C = 42f
    private const val BATTERY_SEVERE_C = 45f
    private const val HEAP_WARN_RATIO = 0.85
    private const val CRASH_RECENT_HOURS = 24L
    private const val CRASH_RELEVANT_HOURS = 168L
    private const val OTHER_TAGS_SHOWN = 4
    private const val HEAD_FALLBACK_LINES = 40
    private const val MS_PER_SECOND = 1000.0
    private const val MS_PER_MICRO = 1000.0

    /** Tingkat keparahan temuan, urut dari terparah (urutan enum dipakai untuk mengurutkan laporan). */
    enum class Severity(val label: String) { CRITICAL("KRITIS"), PROBLEM("MASALAH"), WARNING("PERHATIAN"), INFO("INFO") }

    /** Vonis keseluruhan snapshot. */
    enum class Verdict(val label: String) {
        CRITICAL("KRITIS"),
        PROBLEM("MASALAH"),
        WARNING("PERHATIAN"),
        CLEAN("BERSIH (pada snapshot ini)"),
        UNVERIFIED("TIDAK TERVERIFIKASI")
    }

    /** Satu temuan: [code] stabil untuk dicari/dibandingkan antar laporan, [action] = langkah berikutnya, [evidence] = baris mentah. */
    data class Finding(
        val code: String,
        val severity: Severity,
        val title: String,
        val action: String,
        val evidence: List<String> = emptyList()
    )

    /** Satu catatan `ApplicationExitInfo` (API 30+): kenapa proses app sebelumnya mati. */
    data class ExitRecord(val reason: Int, val description: String, val timestampMs: Long, val rssKb: Long)

    /** Crash log terbaru milik app (CrashLogger): nama berkas, umur, dan baris judul exception-nya. */
    data class CrashNote(val fileName: String, val ageHours: Long, val headline: String)

    /** Konteks perangkat saat pengambilan; semua opsional karena API/izin berbeda antar perangkat. */
    data class DeviceContext(
        val capturedAt: String = "",
        val app: String = "",
        val version: String = "",
        val pid: Int = 0,
        val os: String = "",
        val device: String = "",
        val uptimeSeconds: Long? = null,
        val thermalStatus: Int? = null,
        val thermalHeadroom: Float? = null,
        val batteryTempC: Float? = null,
        val memAvailMb: Long? = null,
        val memTotalMb: Long? = null,
        val lowMemory: Boolean? = null,
        val heapUsedMb: Long? = null,
        val heapMaxMb: Long? = null,
        val exits: List<ExitRecord> = emptyList(),
        val crashNote: CrashNote? = null
    )

    /** Satu baris logcat format threadtime yang berhasil diurai. */
    data class LogLine(val time: String, val level: Char, val tag: String, val message: String, val raw: String)

    /** Baris meta `# exit=... lines=... dropped=... filteredOut=...` dari service. */
    data class Meta(val exit: Int, val timedOut: Boolean, val lines: Int, val dropped: Int, val filteredOut: Int)

    data class Parsed(val lines: List<LogLine>, val meta: Meta?, val serviceException: Boolean)

    /** Hasil analisis: [head] = bagian atas file (siap ditulis/disalin), [headline] = satu baris vonis. */
    data class Report(val verdict: Verdict, val findings: List<Finding>, val headline: String, val head: String)

    /** Ringkasan yang dibaca ulang dari bagian atas file lama: baris vonis dan baris judul temuan. */
    data class Digest(val verdictLine: String?, val findingLines: List<String>)

    private val LINE_REGEX =
        Regex("^(\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3})\\s+\\d+\\s+\\d+\\s+([VDIWEFA])\\s+(.*?)\\s*:\\s?(.*)$")
    private val META_REGEX = Regex("exit=(-?\\d+) timedOut=(true|false) lines=(\\d+) dropped=(\\d+) filteredOut=(\\d+)")
    private val SKIPPED_REGEX = Regex("Skipped (\\d+) frames")
    private val DAVEY_REGEX = Regex("Davey! duration=(\\d+)ms")
    private val GC_TOTAL_REGEX = Regex("total (\\d+(?:\\.\\d+)?)(us|ms|s)\\b")
    private val FINDING_LINE_REGEX = Regex("^\\[\\d+\\] .*")

    private val EXIT_NAMES = mapOf(
        1 to "EXIT_SELF", 2 to "SIGNALED", 3 to "LOW_MEMORY", 4 to "CRASH", 5 to "CRASH_NATIVE", 6 to "ANR",
        7 to "INITIALIZATION_FAILURE", 8 to "PERMISSION_CHANGE", 9 to "EXCESSIVE_RESOURCE_USAGE", 10 to "USER_REQUESTED",
        11 to "USER_STOPPED", 12 to "DEPENDENCY_DIED", 13 to "OTHER", 14 to "FREEZER", 15 to "PACKAGE_STATE_CHANGE",
        16 to "PACKAGE_UPDATED"
    )
    private val EXIT_PROBLEM = setOf(4, 5, 6)
    private val EXIT_WARNING = setOf(2, 3, 7, 9)
    private val THERMAL_NAMES = listOf("NONE", "LIGHT", "MODERATE", "SEVERE", "CRITICAL", "EMERGENCY", "SHUTDOWN")

    fun exitReasonName(reason: Int): String = EXIT_NAMES[reason] ?: "REASON_$reason"

    fun thermalName(status: Int): String = THERMAL_NAMES.getOrNull(status) ?: "STATUS_$status"

    /** Nama proses = nama paket; ART memberi tag log 15 karakter TERAKHIR nama itu (lihat `DiagnosticCommands`). */
    fun processTag(app: String): String = app.takeLast(PROCESS_TAG_CHARS)

    private const val PROCESS_TAG_CHARS = 15

    fun parse(raw: String): Parsed {
        val lines = ArrayList<LogLine>()
        var meta: Meta? = null
        var exception = false
        for (line in raw.lineSequence()) {
            if (line.startsWith("# EXCEPTION")) exception = true
            if (line.startsWith("# exit=")) {
                val m = META_REGEX.find(line)
                if (m != null && meta == null) {
                    val g = m.groupValues
                    meta = Meta(g[1].toInt(), g[2] == "true", g[3].toInt(), g[4].toInt(), g[5].toInt())
                }
                continue
            }
            val m = LINE_REGEX.find(line) ?: continue
            val g = m.groupValues
            lines.add(LogLine(g[1], g[2][0], g[3], g[4], line))
        }
        return Parsed(lines, meta, exception)
    }

    /** Analisis lengkap: [raw] = keluaran `collectLogcat` apa adanya, [ctx] = konteks perangkat. */
    fun analyze(raw: String, ctx: DeviceContext): Report {
        val parsed = parse(raw)
        val failure = collectFailure(parsed)
        val findings = ArrayList<Finding>()
        if (failure != null) findings.add(failure)
        findings.addAll(logFindings(parsed.lines, processTag(ctx.app)))
        findings.addAll(deviceFindings(ctx))
        findings.addAll(exitFindings(ctx.exits))
        crashFinding(ctx.crashNote)?.let { findings.add(it) }
        val meta = parsed.meta
        if (meta != null && meta.dropped > 0) findings.add(truncatedFinding(meta))
        val sorted = findings.sortedBy { it.severity.ordinal }
        val verdict = verdictOf(sorted, failure != null)
        val headline = headlineOf(verdict, sorted)
        return Report(verdict, sorted, headline, buildHead(headline, ctx, parsed, sorted))
    }

    private fun collectFailure(parsed: Parsed): Finding? {
        val meta = parsed.meta
        val reason = when {
            parsed.serviceException -> "service Shizuku melempar exception saat mengambil logcat"
            meta == null -> "keluaran service tidak memuat baris meta (# exit=...)"
            meta.timedOut -> "logcat melewati batas waktu 10 detik"
            meta.exit != 0 -> "logcat keluar dengan kode ${meta.exit}"
            else -> null
        } ?: return null
        return Finding(
            "COLLECT_FAILED",
            Severity.PROBLEM,
            "Pengumpulan logcat gagal: $reason",
            "Jangan simpulkan app sehat dari file ini. Pastikan Shizuku READY lalu ulangi; bila tetap gagal, kirim bagian LOG di bawah apa adanya."
        )
    }

    private fun logFindings(lines: List<LogLine>, processTag: String): List<Finding> {
        val used = BooleanArray(lines.size)
        val out = ArrayList<Finding>()
        crashFindings(lines, used)?.let { out.add(it) }
        binderFinding(lines, used)?.let { out.add(it) }
        out.addAll(jankFindings(lines, used))
        gcFinding(lines, used, processTag)?.let { out.add(it) }
        tagFinding(lines, used, "STRICTMODE", Severity.WARNING, "StrictMode: pelanggaran thread/IO",
            "Buka baris bukti: cari pemanggil di main thread (disk/jaringan) dan pindahkan ke Dispatchers.IO.") { it.tag == "StrictMode" }?.let { out.add(it) }
        // Tag "ReliefBake" HARUS sama dengan BAKE_LOG_TAG di ui/theme/ReliefBake.kt (util tak boleh bergantung pada ui, jadi string diulang).
        tagFinding(lines, used, "UI_THREAD_BAKE", Severity.PROBLEM, "Bake relief ornamen terpanggil di utas UI (regresi jank cold start)",
            "Pengaman melewati bake sehingga ornamen tampil tanpa relief. Cari pemanggil sinkron renderReliefSprite di ui/theme/*Tokens.kt " +
                "dan pindahkan ke ReliefSpriteCache (utas latar).") { it.tag == "ReliefBake" }?.let { out.add(it) }
        tagFinding(lines, used, "WORKMANAGER", Severity.WARNING, "WorkManager melaporkan W/E",
            "Cek worker terkait (AutoSortWorker/ManualScanWorker) dan status di Diagnostik > Status Auto-Sort Worker.") {
            it.tag.startsWith("WM-") && it.level in WARN_UP
        }?.let { out.add(it) }
        tagFinding(lines, used, "SHIZUKU", Severity.WARNING, "Shizuku melaporkan W/E",
            "Cek status Shizuku di Beranda > tab Shizuku (izin, service berjalan) lalu ulangi pengumpulan.") {
            it.tag.startsWith("Shizuku") && it.level in WARN_UP
        }?.let { out.add(it) }
        tagFinding(lines, used, "CRASHLOGGER", Severity.WARNING, "CrashLogger gagal/menulis peringatan",
            "Periksa izin penyimpanan dan folder Documents/PromptVault/logs.") { it.tag == "CrashLogger" && it.level in WARN_UP }?.let { out.add(it) }
        noiseFinding(lines, used)?.let { out.add(it) }
        otherFindings(lines, used).forEach { out.add(it) }
        return out
    }

    private fun noiseFinding(lines: List<LogLine>, used: BooleanArray): Finding? {
        val hits = pick(lines, used) { it.level in WARN_UP && isKnownNoise(it) }
        if (hits.isEmpty()) return null
        val errors = hits.count { it.level in ERROR_UP }
        return Finding(
            "SYSTEM_NOISE",
            Severity.INFO,
            "Bising sistem/OEM dikenal: ${hits.size} baris (E=$errors, W=${hits.size - errors}); tidak memengaruhi vonis",
            "Tidak perlu ditindaklanjuti. Pola baru ditambah ke LogcatAnalyzer.NOISE_MARKERS hanya dengan bukti logcat nyata.",
            evidenceOf(hits.take(1))
        )
    }

    /**
     * Bising sistem/OEM yang TERBUKTI muncul di logcat nyata perangkat (Infinix, Android 16; diag 2026-12-06) tanpa gejala di app:
     * tidak ikut menaikkan vonis. Tambah pola/tag hanya dengan bukti logcat nyata, jangan menebak.
     */
    private val NOISE_MARKERS = listOf(
        "Pinning is deprecated", "[perfctl]", "legacy_receive_flag", "Access denied finding property",
        "Could not open the profile file", "Already have a pending vsync event"
    )
    private val NOISE_TAGS = setOf("os.SingleLiceFactory")

    private fun isKnownNoise(line: LogLine): Boolean = line.tag in NOISE_TAGS || NOISE_MARKERS.any { line.message.contains(it) }

    private val WARN_UP = setOf('W', 'E', 'F', 'A')
    private val ERROR_UP = setOf('E', 'F', 'A')

    /** Ambil baris yang lolos [test] dan BELUM diklaim temuan lain, lalu tandai terpakai: satu baris hanya dihitung satu temuan. */
    private fun pick(lines: List<LogLine>, used: BooleanArray, test: (LogLine) -> Boolean): List<LogLine> {
        val out = ArrayList<LogLine>()
        for (i in lines.indices) {
            if (!used[i] && test(lines[i])) {
                out.add(lines[i])
                used[i] = true
            }
        }
        return out
    }

    private fun crashFindings(lines: List<LogLine>, used: BooleanArray): Finding? {
        val hits = pick(lines, used) {
            it.message.contains("FATAL EXCEPTION") || it.message.contains("Fatal signal") ||
                it.message.contains("OutOfMemoryError") || (it.tag == "AndroidRuntime" && it.level in ERROR_UP)
        }
        if (hits.isEmpty()) return null
        val oom = hits.any { it.message.contains("OutOfMemoryError") }
        return Finding(
            if (oom) "OOM" else "CRASH",
            Severity.CRITICAL,
            if (oom) "OutOfMemoryError terdeteksi (${hits.size} baris)" else "Crash terdeteksi di proses ini (${hits.size} baris AndroidRuntime/libc)",
            if (oom) "Cari alokasi besar di baris bukti (bitmap, muat seluruh file ke memori); pakai stream berbuffer."
            else "Kirim bagian stacktrace ini; cocokkan dengan crash log di Documents/PromptVault/logs.",
            evidenceOf(hits)
        )
    }

    private fun binderFinding(lines: List<LogLine>, used: BooleanArray): Finding? {
        val hits = pick(lines, used) {
            it.message.contains("TransactionTooLargeException") || it.message.contains("Transaction failed") ||
                it.message.contains("DeadObjectException")
        }
        if (hits.isEmpty()) return null
        return Finding(
            "BINDER",
            Severity.PROBLEM,
            "Masalah Binder/IPC (${hits.size} baris): transaksi terlalu besar atau service mati",
            "Turunkan DiagnosticCommands.LOGCAT_MAX_CHARS bila TransactionTooLarge; bila DeadObject, mulai ulang Shizuku lalu ulangi.",
            evidenceOf(hits)
        )
    }

    private fun jankFindings(lines: List<LogLine>, used: BooleanArray): List<Finding> {
        val out = ArrayList<Finding>()
        val frames = pick(lines, used) { it.tag == "Choreographer" && SKIPPED_REGEX.containsMatchIn(it.message) }
        if (frames.isNotEmpty()) {
            val counts = frames.map { firstInt(SKIPPED_REGEX, it.message) }
            val worst = counts.max()
            out.add(
                Finding(
                    "JANK_FRAMES",
                    if (worst >= JANK_SEVERE_FRAMES) Severity.PROBLEM else Severity.WARNING,
                    "Frame terlewat: ${frames.size}x \"Skipped N frames\" (terparah $worst frame, total ${counts.sum()})",
                    "Main thread terblokir. Cocokkan waktu dengan aksi yang kamu lakukan (scroll, ganti tema, scan); " +
                        "ukur lanjut dengan `adb shell dumpsys gfxinfo <paket>` bila terus muncul.",
                    evidenceOf(frames)
                )
            )
        }
        val davey = pick(lines, used) { (it.tag == "HWUI" || it.tag == "OpenGLRenderer") && DAVEY_REGEX.containsMatchIn(it.message) }
        if (davey.isNotEmpty()) {
            val worst = davey.maxOf { firstInt(DAVEY_REGEX, it.message) }
            out.add(
                Finding(
                    "JANK_DAVEY",
                    if (worst >= DAVEY_SEVERE_MS) Severity.PROBLEM else Severity.WARNING,
                    "Render lambat (HWUI Davey!): ${davey.size}x, terparah ${worst} ms",
                    "Frame render melewati anggaran. Curigai beban gambar (ornamen tema, shadow/blur, daftar panjang); " +
                        "bandingkan dengan tema Material3 untuk mengisolasi.",
                    evidenceOf(davey)
                )
            )
        }
        return out
    }

    private fun gcFinding(lines: List<LogLine>, used: BooleanArray, processTag: String): Finding? {
        val gc = pick(lines, used) { it.message.contains(" GC freed") && (it.tag == processTag || it.tag == "ART" || it.tag == "art") }
        if (gc.isEmpty()) return null
        val alloc = gc.count { it.message.startsWith("Alloc") || it.message.startsWith("NativeAlloc") }
        val worst = gc.maxOf { gcTotalMs(it.message) }
        if (alloc < GC_ALLOC_WARN_COUNT && worst < GC_TOTAL_WARN_MS) return null
        return Finding(
            "GC_PRESSURE",
            Severity.WARNING,
            "Tekanan memori: ${gc.size} GC (${alloc}x dipicu alokasi), jeda total terlama ${worst.toInt()} ms",
            "Ada alokasi berulang. Cari objek besar/sementara di jalur yang sedang dipakai; bandingkan dengan heap di konteks perangkat.",
            evidenceOf(gc)
        )
    }

    private fun firstInt(regex: Regex, message: String): Int = regex.find(message)?.groupValues?.get(1)?.toIntOrNull() ?: 0

    /** Total jeda satu baris GC ART dalam ms (`total 12ms`, `total 1.5s`, `total 800us`); 0 bila tidak ada. */
    fun gcTotalMs(message: String): Double {
        val m = GC_TOTAL_REGEX.find(message) ?: return 0.0
        val value = m.groupValues[1].toDouble()
        return when (m.groupValues[2]) {
            "s" -> value * MS_PER_SECOND
            "us" -> value / MS_PER_MICRO
            else -> value
        }
    }

    private fun tagFinding(
        lines: List<LogLine>,
        used: BooleanArray,
        code: String,
        severity: Severity,
        title: String,
        action: String,
        test: (LogLine) -> Boolean
    ): Finding? {
        val hits = pick(lines, used, test)
        if (hits.isEmpty()) return null
        val worst = if (hits.any { it.level in ERROR_UP }) Severity.PROBLEM else severity
        return Finding(code, worst, "$title (${hits.size} baris)", action, evidenceOf(hits))
    }

    private fun otherFindings(lines: List<LogLine>, used: BooleanArray): List<Finding> {
        val out = ArrayList<Finding>()
        val errors = pick(lines, used) { it.level in ERROR_UP }
        if (errors.isNotEmpty()) {
            out.add(
                Finding(
                    "OTHER_ERRORS",
                    Severity.PROBLEM,
                    "Error/fatal lain: ${errors.size} baris (${topTags(errors)})",
                    "Baca baris bukti; kirim file ini bila penyebabnya tidak jelas.",
                    evidenceOf(errors)
                )
            )
        }
        val warnings = pick(lines, used) { it.level == 'W' }
        if (warnings.isNotEmpty()) {
            out.add(
                Finding(
                    "OTHER_WARNINGS",
                    Severity.INFO,
                    "Peringatan lain: ${warnings.size} baris (${topTags(warnings)})",
                    "Biasanya kebisingan sistem; periksa hanya bila bertepatan dengan keluhan.",
                    evidenceOf(warnings)
                )
            )
        }
        return out
    }

    private fun topTags(lines: List<LogLine>): String =
        lines.groupingBy { it.tag }.eachCount().entries.sortedByDescending { it.value }.take(OTHER_TAGS_SHOWN)
            .joinToString(", ") { "${it.key}x${it.value}" }

    private fun deviceFindings(ctx: DeviceContext): List<Finding> {
        val out = ArrayList<Finding>()
        val status = ctx.thermalStatus
        val headroom = ctx.thermalHeadroom
        val temp = ctx.batteryTempC
        val thermalSeverity = when {
            (status != null && status >= THERMAL_SEVERE) || (headroom != null && headroom >= HEADROOM_SEVERE) ||
                (temp != null && temp >= BATTERY_SEVERE_C) -> Severity.PROBLEM
            (status != null && status >= THERMAL_MODERATE) || (headroom != null && headroom >= HEADROOM_WARN) ||
                (temp != null && temp >= BATTERY_WARN_C) -> Severity.WARNING
            status != null && status >= THERMAL_LIGHT -> Severity.INFO
            else -> null
        }
        if (thermalSeverity != null) {
            out.add(
                Finding(
                    "THERMAL",
                    thermalSeverity,
                    "Perangkat panas: ${thermalSummary(ctx)}",
                    "Bila bersamaan dengan frame terlewat/Davey!, curigai beban GPU (ornamen/shadow); dinginkan perangkat lalu ulangi untuk membandingkan.",
                )
            )
        }
        val heapUsed = ctx.heapUsedMb
        val heapMax = ctx.heapMaxMb
        val heapHigh = heapUsed != null && heapMax != null && heapMax > 0 && heapUsed.toDouble() / heapMax >= HEAP_WARN_RATIO
        if (ctx.lowMemory == true || heapHigh) {
            out.add(
                Finding(
                    "MEMORY",
                    Severity.WARNING,
                    "Memori ketat: ${memorySummary(ctx)}",
                    "Tutup aplikasi lain dan ulangi; bila heap app tinggi, cari objek besar yang tertahan.",
                )
            )
        }
        return out
    }

    private fun exitFindings(exits: List<ExitRecord>): List<Finding> {
        val bad = exits.filter { it.reason in EXIT_PROBLEM || it.reason in EXIT_WARNING }
        if (bad.isEmpty()) return emptyList()
        val severe = bad.any { it.reason in EXIT_PROBLEM }
        val names = bad.joinToString(", ") { exitReasonName(it.reason) }
        return listOf(
            Finding(
                "PREVIOUS_EXIT",
                if (severe) Severity.PROBLEM else Severity.WARNING,
                "Proses app sebelumnya berakhir tidak normal: $names",
                "Logcat proses sekarang TIDAK memuat sebab itu. Lihat bagian RIWAYAT PROSES di bawah dan crash log di Documents/PromptVault/logs.",
                bad.take(2).map { exitLine(it) }
            )
        )
    }

    private fun crashFinding(note: CrashNote?): Finding? {
        if (note == null || note.ageHours >= CRASH_RELEVANT_HOURS) return null
        val recent = note.ageHours < CRASH_RECENT_HOURS
        return Finding(
            "LAST_CRASH_LOG",
            if (recent) Severity.WARNING else Severity.INFO,
            "Crash log terakhir ${note.fileName} (${note.ageHours} jam lalu): ${trim(note.headline)}",
            "Buka Diagnostik > Crash Log untuk stacktrace lengkap dan kirim bersama file ini."
        )
    }

    private fun truncatedFinding(meta: Meta): Finding = Finding(
        "TRUNCATED",
        Severity.INFO,
        "Log terpotong: ${meta.dropped} baris TERLAMA dibuang karena batas ukuran",
        "Kejadian awal mungkin hilang; ulangi pengumpulan lebih cepat setelah masalah muncul."
    )

    private fun verdictOf(findings: List<Finding>, failed: Boolean): Verdict = when {
        failed -> Verdict.UNVERIFIED
        findings.any { it.severity == Severity.CRITICAL } -> Verdict.CRITICAL
        findings.any { it.severity == Severity.PROBLEM } -> Verdict.PROBLEM
        findings.any { it.severity == Severity.WARNING } -> Verdict.WARNING
        else -> Verdict.CLEAN
    }

    private fun headlineOf(verdict: Verdict, findings: List<Finding>): String {
        val actionable = findings.count { it.severity != Severity.INFO }
        val codes = findings.filter { it.severity != Severity.INFO }.take(OTHER_TAGS_SHOWN).joinToString(", ") { it.code }
        return if (actionable == 0) verdict.label else "${verdict.label}: $actionable temuan ($codes)"
    }

    private fun evidenceOf(hits: List<LogLine>): List<String> {
        if (hits.size <= EVIDENCE_MAX) return hits.map { trim(it.raw) }
        return listOf(hits.first(), hits[1], hits.last()).map { trim(it.raw) }
    }

    private const val EVIDENCE_MAX = 3

    private fun trim(text: String): String = if (text.length <= EVIDENCE_CHARS) text else text.substring(0, EVIDENCE_CHARS) + "..."

    private fun exitLine(e: ExitRecord): String {
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(e.timestampMs))
        val desc = if (e.description.isBlank()) "-" else trim(e.description)
        return "$time ${exitReasonName(e.reason)} rss=${e.rssKb}KB desc=$desc"
    }

    private fun thermalSummary(ctx: DeviceContext): String {
        val parts = ArrayList<String>()
        ctx.thermalStatus?.let { parts.add("status ${thermalName(it)}") }
        ctx.thermalHeadroom?.let { parts.add("headroom ${"%.2f".format(Locale.US, it)}") }
        ctx.batteryTempC?.let { parts.add("baterai ${"%.1f".format(Locale.US, it)}C") }
        return parts.joinToString(", ")
    }

    private fun memorySummary(ctx: DeviceContext): String {
        val parts = ArrayList<String>()
        if (ctx.memAvailMb != null && ctx.memTotalMb != null) parts.add("RAM bebas ${ctx.memAvailMb}/${ctx.memTotalMb} MB")
        ctx.lowMemory?.let { parts.add("lowMemory=$it") }
        if (ctx.heapUsedMb != null && ctx.heapMaxMb != null) parts.add("heap app ${ctx.heapUsedMb}/${ctx.heapMaxMb} MB")
        return parts.joinToString(", ")
    }

    private fun buildHead(headline: String, ctx: DeviceContext, parsed: Parsed, findings: List<Finding>): String {
        val sb = StringBuilder()
        sb.append("# promptvault diagnostic kind=logcat report=").append(REPORT_VERSION).append('\n')
        sb.append(VERDICT_PREFIX).append(' ').append(headline).append('\n')
        sb.append("# captured=").append(ctx.capturedAt).append(" app=").append(ctx.app).append(" version=").append(ctx.version)
            .append(" pid=").append(ctx.pid).append(" os=").append(ctx.os).append(" device=").append(ctx.device).append('\n')
        ctx.uptimeSeconds?.let { sb.append("# uptime_proses=").append(it).append("s\n") }
        val thermal = thermalSummary(ctx)
        val memory = memorySummary(ctx)
        if (thermal.isNotEmpty()) sb.append("# panas: ").append(thermal).append('\n')
        if (memory.isNotEmpty()) sb.append("# memori: ").append(memory).append('\n')
        sb.append("# snapshot: ").append(statsLine(parsed)).append('\n')
        sb.append("\n## TEMUAN (urut keparahan; bukti = baris logcat mentah)\n")
        if (findings.isEmpty()) {
            sb.append("(tidak ada temuan pada snapshot proses yang sedang berjalan; crash proses sebelumnya hanya terlihat di RIWAYAT PROSES / Crash Log)\n")
        }
        findings.forEachIndexed { index, f ->
            sb.append('[').append(index + 1).append("] ").append(f.severity.label).append(' ').append(f.code).append(" - ").append(f.title).append('\n')
            sb.append("    Tindakan: ").append(f.action).append('\n')
            f.evidence.forEach { sb.append("    Bukti: ").append(it).append('\n') }
        }
        if (ctx.exits.isNotEmpty()) {
            sb.append("\n## RIWAYAT PROSES (ApplicationExitInfo, terbaru dulu)\n")
            ctx.exits.forEach { sb.append("- ").append(exitLine(it)).append('\n') }
        }
        return sb.toString()
    }

    private fun statsLine(parsed: Parsed): String {
        val counts = parsed.lines.groupingBy { it.level }.eachCount()
        val levels = "VDIWEFA".toList().filter { (counts[it] ?: 0) > 0 }.joinToString(" ") { "$it=${counts[it]}" }
        val span = if (parsed.lines.isEmpty()) "-" else "${parsed.lines.first().time}..${parsed.lines.last().time}"
        val meta = parsed.meta
        val metaText = if (meta == null) "meta=tidak ada" else
            "exit=${meta.exit} timedOut=${meta.timedOut} baris=${meta.lines} dibuangBatas=${meta.dropped} disaring=${meta.filteredOut}"
        return "$metaText rentang=$span level[${levels.ifEmpty { "-" }}]"
    }

    /** Bagian atas file (sebelum [LOG_MARKER]); file format lama tanpa penanda = [HEAD_FALLBACK_LINES] baris pertama. */
    fun reportHead(fileText: String): String {
        val cut = fileText.indexOf(LOG_MARKER)
        if (cut >= 0) return fileText.substring(0, cut).trimEnd() + "\n"
        return fileText.lineSequence().take(HEAD_FALLBACK_LINES).joinToString("\n") + "\n"
    }

    /** Baris vonis dan baris judul temuan (`[n] ...`) dari [head], untuk ditampilkan ringkas di layar. */
    fun digest(head: String): Digest {
        val lines = head.lines()
        val verdict = lines.firstOrNull { it.startsWith(VERDICT_PREFIX) }?.removePrefix(VERDICT_PREFIX)?.trim()
        return Digest(verdict, lines.filter { FINDING_LINE_REGEX.matches(it) })
    }
}
