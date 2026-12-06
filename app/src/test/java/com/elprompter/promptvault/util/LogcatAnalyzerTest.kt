package com.elprompter.promptvault.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [Batch 1.0.109] Analisis logcat Diagnostik ([LogcatAnalyzer]): logika murni JVM. Baris contoh meniru format `-v threadtime`
 * yang dihasilkan service (lihat `DiagnosticCommandsTest`).
 */
class LogcatAnalyzerTest {

    private val app = "com.elprompter.promptvault"
    private val ctx = LogcatAnalyzer.DeviceContext(app = app, version = "1.0.340 (340)", pid = 4321, os = "Android 16 (SDK 36)", device = "Infinix X6855")

    private fun line(level: Char, tag: String, message: String, time: String = "12-05 08:10:14.601"): String =
        "$time  4321  4321 $level $tag: $message"

    private fun raw(vararg lines: String, exit: Int = 0, dropped: Int = 0, timedOut: Boolean = false): String =
        "# promptvault diagnostic kind=logcat\n" +
            "## /system/bin/logcat -d -v threadtime --pid=4321\n" +
            "# exit=$exit timedOut=$timedOut lines=${lines.size} dropped=$dropped filteredOut=277 (dropped = baris TERLAMA)\n" +
            lines.joinToString("\n") + "\n"

    private fun codes(report: LogcatAnalyzer.Report): List<String> = report.findings.map { it.code }

    @Test
    fun `parse reads meta and threadtime lines and ignores continuation lines`() {
        val parsed = LogcatAnalyzer.parse(raw(line('W', "SomeTag", "slow"), "\tat foo.Bar(Bar.kt:1)"))
        assertEquals(1, parsed.lines.size)
        assertEquals('W', parsed.lines[0].level)
        assertEquals("SomeTag", parsed.lines[0].tag)
        assertEquals("slow", parsed.lines[0].message)
        assertNotNull(parsed.meta)
        assertEquals(277, parsed.meta!!.filteredOut)
        assertFalse(parsed.serviceException)
    }

    @Test
    fun `clean snapshot has no findings and is never called healthy beyond the snapshot`() {
        val report = LogcatAnalyzer.analyze(raw(), ctx)
        assertEquals(LogcatAnalyzer.Verdict.CLEAN, report.verdict)
        assertTrue(report.findings.isEmpty())
        assertTrue(report.headline.contains("pada snapshot ini"))
    }

    @Test
    fun `failed collection is unverified and never clean`() {
        assertEquals(LogcatAnalyzer.Verdict.UNVERIFIED, LogcatAnalyzer.analyze(raw(exit = 1), ctx).verdict)
        assertEquals(LogcatAnalyzer.Verdict.UNVERIFIED, LogcatAnalyzer.analyze(raw(timedOut = true), ctx).verdict)
        assertEquals(LogcatAnalyzer.Verdict.UNVERIFIED, LogcatAnalyzer.analyze("# promptvault diagnostic kind=logcat\n# EXCEPTION\njava.io.IOException", ctx).verdict)
        assertEquals(LogcatAnalyzer.Verdict.UNVERIFIED, LogcatAnalyzer.analyze("", ctx).verdict)
        assertTrue(codes(LogcatAnalyzer.analyze(raw(exit = 1), ctx)).contains("COLLECT_FAILED"))
    }

    @Test
    fun `skipped frames are counted with the worst case and severity follows it`() {
        val mild = LogcatAnalyzer.analyze(raw(line('I', "Choreographer", "Skipped 12 frames!  The application may be doing too much work on its main thread.")), ctx)
        val jank = mild.findings.single { it.code == "JANK_FRAMES" }
        assertEquals(LogcatAnalyzer.Severity.WARNING, jank.severity)
        assertTrue(jank.title.contains("1x"))
        assertTrue(jank.title.contains("12 frame"))
        val severe = LogcatAnalyzer.analyze(
            raw(
                line('I', "Choreographer", "Skipped 45 frames!  The application may be doing too much work on its main thread."),
                line('I', "Choreographer", "Skipped 130 frames!  The application may be doing too much work on its main thread.")
            ),
            ctx
        )
        val worst = severe.findings.single { it.code == "JANK_FRAMES" }
        assertEquals(LogcatAnalyzer.Severity.PROBLEM, worst.severity)
        assertTrue(worst.title.contains("terparah 130"))
        assertEquals(LogcatAnalyzer.Verdict.PROBLEM, severe.verdict)
    }

    @Test
    fun `davey render slowness is parsed from HWUI`() {
        val report = LogcatAnalyzer.analyze(raw(line('I', "HWUI", "Davey! duration=1234ms; Flags=0, FrameTimelineVsyncId=1")), ctx)
        val davey = report.findings.single { it.code == "JANK_DAVEY" }
        assertEquals(LogcatAnalyzer.Severity.PROBLEM, davey.severity)
        assertTrue(davey.title.contains("1234 ms"))
    }

    @Test
    fun `crash lines are critical and win the verdict`() {
        val report = LogcatAnalyzer.analyze(
            raw(line('E', "AndroidRuntime", "FATAL EXCEPTION: main"), line('W', "Other", "noise")),
            ctx
        )
        assertEquals(LogcatAnalyzer.Verdict.CRITICAL, report.verdict)
        assertEquals("CRASH", report.findings.first().code)
        assertEquals(LogcatAnalyzer.Severity.CRITICAL, report.findings.first().severity)
    }

    @Test
    fun `gc only becomes a finding under allocation pressure or long pauses`() {
        val quiet = raw(line('I', "ter.promptvault", "Background concurrent mark compact GC freed 3MB AllocSpace bytes, 49% free, 3MB/6MB, paused 1.2ms,2.0ms total 30ms"))
        assertFalse(codes(LogcatAnalyzer.analyze(quiet, ctx)).contains("GC_PRESSURE"))
        val slow = raw(line('I', "ter.promptvault", "Background concurrent mark compact GC freed 3MB AllocSpace bytes, paused 1.2ms,2.0ms total 250ms"))
        assertTrue(codes(LogcatAnalyzer.analyze(slow, ctx)).contains("GC_PRESSURE"))
        val allocs = raw(*Array(3) { line('I', "ter.promptvault", "Alloc concurrent mark compact GC freed 1MB AllocSpace bytes, paused 1ms total 20ms") })
        assertTrue(codes(LogcatAnalyzer.analyze(allocs, ctx)).contains("GC_PRESSURE"))
    }

    @Test
    fun `gc total is converted to milliseconds`() {
        assertEquals(30.0, LogcatAnalyzer.gcTotalMs("paused 1ms total 30ms"), 0.0001)
        assertEquals(1500.0, LogcatAnalyzer.gcTotalMs("paused 1ms total 1.5s"), 0.0001)
        assertEquals(0.8, LogcatAnalyzer.gcTotalMs("paused 1us total 800us"), 0.0001)
        assertEquals(0.0, LogcatAnalyzer.gcTotalMs("no total here"), 0.0001)
    }

    @Test
    fun `tag rules claim lines before the generic bucket and errors upgrade severity`() {
        val report = LogcatAnalyzer.analyze(
            raw(
                line('W', "WM-WorkerWrapper", "Worker result RETRY"),
                line('E', "Shizuku", "binderDied"),
                line('W', "libc", "something"),
                line('E', "Weird", "bad thing")
            ),
            ctx
        )
        assertEquals(LogcatAnalyzer.Severity.WARNING, report.findings.single { it.code == "WORKMANAGER" }.severity)
        assertEquals(LogcatAnalyzer.Severity.PROBLEM, report.findings.single { it.code == "SHIZUKU" }.severity)
        assertTrue(report.findings.single { it.code == "OTHER_ERRORS" }.title.contains("Weird"))
        assertEquals(LogcatAnalyzer.Severity.INFO, report.findings.single { it.code == "OTHER_WARNINGS" }.severity)
    }

    @Test
    fun `findings are sorted most severe first and evidence keeps raw lines`() {
        val report = LogcatAnalyzer.analyze(
            raw(
                line('W', "libc", "something"),
                line('I', "Choreographer", "Skipped 99 frames!  x"),
                line('E', "AndroidRuntime", "FATAL EXCEPTION: main")
            ),
            ctx
        )
        val order = report.findings.map { it.severity.ordinal }
        assertEquals(order.sorted(), order)
        assertTrue(report.findings.first().evidence.first().contains("FATAL EXCEPTION"))
    }

    @Test
    fun `evidence is capped at three raw lines and trimmed`() {
        val many = Array(6) { line('I', "Choreographer", "Skipped ${10 + it} frames! " + "x".repeat(400)) }
        val finding = LogcatAnalyzer.analyze(raw(*many), ctx).findings.single { it.code == "JANK_FRAMES" }
        assertEquals(3, finding.evidence.size)
        assertTrue(finding.evidence.all { it.length <= 203 })
    }

    @Test
    fun `truncated log is reported as info only`() {
        val report = LogcatAnalyzer.analyze(raw(dropped = 50), ctx)
        assertEquals(LogcatAnalyzer.Severity.INFO, report.findings.single { it.code == "TRUNCATED" }.severity)
        assertEquals(LogcatAnalyzer.Verdict.CLEAN, report.verdict)
    }

    @Test
    fun `thermal and memory context raise findings from real thresholds`() {
        val cool = LogcatAnalyzer.analyze(raw(), ctx.copy(thermalStatus = 0, thermalHeadroom = 0.5f, batteryTempC = 33f))
        assertFalse(codes(cool).contains("THERMAL"))
        val warm = LogcatAnalyzer.analyze(raw(), ctx.copy(thermalStatus = 2))
        assertEquals(LogcatAnalyzer.Severity.WARNING, warm.findings.single { it.code == "THERMAL" }.severity)
        val hot = LogcatAnalyzer.analyze(raw(), ctx.copy(thermalHeadroom = 1.05f))
        assertEquals(LogcatAnalyzer.Severity.PROBLEM, hot.findings.single { it.code == "THERMAL" }.severity)
        val battery = LogcatAnalyzer.analyze(raw(), ctx.copy(batteryTempC = 46f))
        assertEquals(LogcatAnalyzer.Severity.PROBLEM, battery.findings.single { it.code == "THERMAL" }.severity)
        val low = LogcatAnalyzer.analyze(raw(), ctx.copy(lowMemory = true))
        assertTrue(codes(low).contains("MEMORY"))
        val heap = LogcatAnalyzer.analyze(raw(), ctx.copy(heapUsedMb = 230, heapMaxMb = 256))
        assertTrue(codes(heap).contains("MEMORY"))
        assertFalse(codes(LogcatAnalyzer.analyze(raw(), ctx.copy(heapUsedMb = 100, heapMaxMb = 256))).contains("MEMORY"))
    }

    @Test
    fun `previous process death is reported but normal exits are not`() {
        val normal = LogcatAnalyzer.analyze(raw(), ctx.copy(exits = listOf(LogcatAnalyzer.ExitRecord(10, "user request", 1_700_000_000_000L, 1000))))
        assertFalse(codes(normal).contains("PREVIOUS_EXIT"))
        val crash = LogcatAnalyzer.analyze(raw(), ctx.copy(exits = listOf(LogcatAnalyzer.ExitRecord(4, "crash", 1_700_000_000_000L, 1000))))
        assertEquals(LogcatAnalyzer.Severity.PROBLEM, crash.findings.single { it.code == "PREVIOUS_EXIT" }.severity)
        assertTrue(crash.head.contains("RIWAYAT PROSES"))
        assertEquals("CRASH", LogcatAnalyzer.exitReasonName(4))
        assertEquals("ANR", LogcatAnalyzer.exitReasonName(6))
        assertEquals("REASON_99", LogcatAnalyzer.exitReasonName(99))
        assertEquals("SEVERE", LogcatAnalyzer.thermalName(3))
    }

    @Test
    fun `recent crash log is a warning and an old one is info`() {
        val recent = LogcatAnalyzer.analyze(raw(), ctx.copy(crashNote = LogcatAnalyzer.CrashNote("crash_1.txt", 2, "java.lang.IllegalStateException: x")))
        assertEquals(LogcatAnalyzer.Severity.WARNING, recent.findings.single { it.code == "LAST_CRASH_LOG" }.severity)
        val old = LogcatAnalyzer.analyze(raw(), ctx.copy(crashNote = LogcatAnalyzer.CrashNote("crash_0.txt", 90, "java.lang.Error")))
        assertEquals(LogcatAnalyzer.Severity.INFO, old.findings.single { it.code == "LAST_CRASH_LOG" }.severity)
    }

    @Test
    fun `head carries identity verdict and numbered findings and digest reads them back`() {
        val report = LogcatAnalyzer.analyze(raw(line('I', "Choreographer", "Skipped 80 frames!  x")), ctx)
        assertTrue(report.head.startsWith("# promptvault diagnostic kind=logcat report=${LogcatAnalyzer.REPORT_VERSION}"))
        assertTrue(report.head.contains("app=$app version=1.0.340 (340) pid=4321"))
        assertTrue(report.head.contains("[1] MASALAH JANK_FRAMES"))
        assertFalse(report.head.contains(LogcatAnalyzer.LOG_MARKER))
        val digest = LogcatAnalyzer.digest(report.head)
        assertEquals(report.headline, digest.verdictLine)
        assertEquals(1, digest.findingLines.size)
        assertTrue(digest.findingLines[0].startsWith("[1] MASALAH JANK_FRAMES"))
    }

    @Test
    fun `report head is cut at the marker and old files fall back to the first lines`() {
        val file = DiagnosticCaptureStore.composeFile("# head\n[1] x\n", "RAW LINE")
        val head = LogcatAnalyzer.reportHead(file)
        assertTrue(head.contains("[1] x"))
        assertFalse(head.contains("RAW LINE"))
        val old = (1..100).joinToString("\n") { "old $it" }
        val fallback = LogcatAnalyzer.reportHead(old)
        assertTrue(fallback.contains("old 40"))
        assertFalse(fallback.contains("old 41"))
        assertNull(LogcatAnalyzer.digest("# captured=x").verdictLine)
    }

    @Test
    fun `a log line is counted by one finding only`() {
        val report = LogcatAnalyzer.analyze(
            raw(line('E', "Shizuku", "binderDied"), line('W', "WM-WorkerWrapper", "retry"), line('W', "libc", "x")),
            ctx
        )
        assertTrue(codes(report).contains("SHIZUKU"))
        assertTrue(codes(report).contains("WORKMANAGER"))
        assertFalse(codes(report).contains("OTHER_ERRORS"))
        assertTrue(report.findings.single { it.code == "OTHER_WARNINGS" }.title.contains("1 baris"))
    }

    @Test
    fun `known oem noise is info only and never raises the verdict`() {
        val report = LogcatAnalyzer.analyze(
            raw(
                line('E', "ashmem", "Pinning is deprecated since Android Q. Please use trim or other methods."),
                line('E', app.takeLast(15), "[perfctl] 24791 24791 FPSGO ver:7"),
                line('E', app.takeLast(15), "legacy_receive_flag: 1"),
                line('W', "libc", "Access denied finding property \"ro.vendor.scaler_version\""),
                line('W', "os.SingleLiceFactory", "instance failed. com.transsion.x"),
                line('W', app.takeLast(15), "Could not open the profile file: /data/misc/profiles/ref/x/primary.prof: No such file or directory"),
                line('W', "Choreographer", "Already have a pending vsync event.  There should only be one at a time.")
            ),
            ctx
        )
        assertEquals(LogcatAnalyzer.Verdict.CLEAN, report.verdict)
        val noise = report.findings.single { it.code == "SYSTEM_NOISE" }
        assertEquals(LogcatAnalyzer.Severity.INFO, noise.severity)
        assertTrue(noise.title.contains("7 baris (E=3, W=4)"))
        assertFalse(codes(report).contains("OTHER_ERRORS"))
    }

    @Test
    fun `an unknown error next to noise still raises a problem`() {
        val report = LogcatAnalyzer.analyze(
            raw(line('E', "ashmem", "Pinning is deprecated since Android Q."), line('E', "MyFeature", "kaboom")),
            ctx
        )
        assertEquals(LogcatAnalyzer.Verdict.PROBLEM, report.verdict)
        assertTrue(report.findings.single { it.code == "OTHER_ERRORS" }.title.contains("MyFeature"))
    }

    @Test
    fun `crash log older than a week is not reported`() {
        val report = LogcatAnalyzer.analyze(raw(), ctx.copy(crashNote = LogcatAnalyzer.CrashNote("crash_old.txt", 2651, "java.lang.Error")))
        assertFalse(codes(report).contains("LAST_CRASH_LOG"))
        assertEquals(LogcatAnalyzer.Verdict.CLEAN, report.verdict)
    }

    @Test
    fun `relief bake guard warning becomes its own problem finding and claims the line first`() {
        val report = LogcatAnalyzer.analyze(
            raw(line('W', "ReliefBake", "renderReliefSprite dipanggil di utas utama: bake relief dilewati (sprite tanpa relief).")),
            ctx
        )
        val finding = report.findings.single { it.code == "UI_THREAD_BAKE" }
        assertEquals(LogcatAnalyzer.Severity.PROBLEM, finding.severity)
        assertTrue(finding.title.contains("1 baris"))
        assertTrue(finding.evidence.first().contains("renderReliefSprite"))
        assertEquals(LogcatAnalyzer.Verdict.PROBLEM, report.verdict)
        assertFalse(codes(report).contains("OTHER_WARNINGS"))
        assertFalse(codes(report).contains("OTHER_ERRORS"))
    }

    @Test
    fun `process tag is the last fifteen characters of the package`() {
        assertEquals("ter.promptvault", LogcatAnalyzer.processTag(app))
        assertEquals("a.b", LogcatAnalyzer.processTag("a.b"))
    }
}
