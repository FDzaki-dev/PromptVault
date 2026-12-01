package com.elprompter.promptvault.shizuku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 1.0.40/1.0.41: logika murni pengumpulan diagnostik (logcat tersaring) di sisi service Shizuku. Eksekusi proses
 * memakai `/bin/sh` (ada di runner CI Linux); binder dan Shizuku sendiri tidak diuji di sini.
 */
class DiagnosticCommandsTest {

    @Test
    fun `package name validation accepts real names and rejects injection`() {
        assertTrue(DiagnosticCommands.isValidPackageName("com.elprompter.promptvault"))
        assertTrue(DiagnosticCommands.isValidPackageName("a.b_c.d9"))
        assertFalse(DiagnosticCommands.isValidPackageName(null))
        assertFalse(DiagnosticCommands.isValidPackageName(""))
        assertFalse(DiagnosticCommands.isValidPackageName("com"))
        assertFalse(DiagnosticCommands.isValidPackageName("com..promptvault"))
        assertFalse(DiagnosticCommands.isValidPackageName("1com.promptvault"))
        assertFalse(DiagnosticCommands.isValidPackageName("com.x;rm -rf /"))
        assertFalse(DiagnosticCommands.isValidPackageName("com.x y"))
        assertFalse(DiagnosticCommands.isValidPackageName("\$(id).x"))
        assertFalse(DiagnosticCommands.isValidPackageName("com." + "a".repeat(300)))
    }

    @Test
    fun `logcat command is one-shot dump for a single pid and never clears`() {
        assertNull(DiagnosticCommands.logcatCommand(0))
        assertNull(DiagnosticCommands.logcatCommand(-5))
        val cmd = DiagnosticCommands.logcatCommand(1234)
        assertNotNull(cmd)
        assertEquals(DiagnosticCommands.LOGCAT_BIN, cmd!![0])
        assertTrue(cmd.contains("-d"))
        assertTrue(cmd.contains("--pid=1234"))
        assertFalse(cmd.contains("-c"))
        assertFalse(cmd.contains("-f"))
    }

    // Baris nyata dari diag_logcat_20261201_081018 (Infinix, Android 16, Batch 1.0.40): semuanya kebisingan
    // sistem/OEM pada pid app, TIDAK ada satu pun status milik app.
    private val noiseLines = listOf(
        "--------- beginning of system",
        "12-01 08:06:50.486 25963 25963 D TranClassInfo: instance successfully. com.transsion.hubcore.app.TranAppImpl@5e66b63 from com.transsion.hubcore.app.ITranApp",
        "12-01 08:06:50.498 25963 25963 D ViewRootImpl: setView appearance:0 com.elprompter.promptvault/com.elprompter.promptvault.MainActivity",
        "12-01 08:06:53.298 25963 25963 I TranScrollOptimizer: Optimizer temporarily enabled",
        "--------- beginning of main",
        "12-01 08:10:14.550 25963 25963 D BufferQueueConsumer: [](id:656b00000004,api:0,p:-1,c:25963) connect: controlledByApp=false",
        "12-01 08:10:14.551 25963 25963 D BLASTBufferQueue: [VRI[MainActivity]#4](f:0,a:0) constructor()",
        "12-01 08:10:14.601 25963 25963 D InsetsController: hide(ime(), fromIme=false)",
        "12-01 08:10:14.601 25963 25963 I ImeTracker: com.elprompter.promptvault:fbd4fb3c: onCancelled at PHASE_CLIENT_ALREADY_HIDDEN",
        "12-01 08:10:17.355 25963 25963 I VRI[MainActivity]: enqueueInputEvent: event = MotionEvent { action=ACTION_DOWN }",
        "12-01 08:10:17.426 25963 26121 I PowerHalMgrImpl: hdl:4210, pid:25963 "
    )

    private val processTag = "ter.promptvault"

    @Test
    fun `status filter drops all framework and OEM noise from the real device log`() {
        noiseLines.forEach { assertFalse(it, DiagnosticCommands.isAppStatusLine(it, processTag)) }
    }

    @Test
    fun `status filter keeps warnings and errors from any tag`() {
        assertTrue(DiagnosticCommands.isAppStatusLine("12-01 08:10:14.601 25963 25963 W SomeOemTag: slow thing", processTag))
        assertTrue(DiagnosticCommands.isAppStatusLine("12-01 08:10:14.601 25963 25963 E AndroidRuntime: FATAL EXCEPTION: main", processTag))
        assertTrue(DiagnosticCommands.isAppStatusLine("12-01 08:10:14.601 25963 25963 F libc    : Fatal signal 11", processTag))
        assertTrue(DiagnosticCommands.isAppStatusLine("12-01 08:10:14.601 25963 25963 E CrashLogger: Gagal menulis crash log", processTag))
    }

    @Test
    fun `status filter keeps performance and status tags at info level`() {
        val kept = listOf(
            "12-01 08:10:14.601 25963 25963 I Choreographer: Skipped 45 frames!  The application may be doing too much work on its main thread.",
            "12-01 08:10:14.601 25963 25990 I ter.promptvault: Background concurrent mark compact GC freed 3MB AllocSpace bytes",
            "12-01 08:10:14.601 25963 25990 I ART     : Do partial code cache collection",
            "12-01 08:10:14.601 25963 26001 I WM-WorkerWrapper: Worker result SUCCESS for Work [ id=abc ]",
            "12-01 08:10:14.601 25963 26001 D WM-Processor: Processor: processing abc",
            "12-01 08:10:14.601 25963 26001 D ShizukuProvider: onCreate",
            "12-01 08:10:14.601 25963 26001 I HWUI    : Davey! duration=1200ms",
            "12-01 08:10:14.601 25963 26001 D StrictMode: StrictMode policy violation"
        )
        kept.forEach { assertTrue(it, DiagnosticCommands.isAppStatusLine(it, processTag)) }
    }

    @Test
    fun `status filter drops buffer markers and blank lines but never hides unparsable lines`() {
        assertFalse(DiagnosticCommands.isAppStatusLine("--------- beginning of crash", processTag))
        assertFalse(DiagnosticCommands.isAppStatusLine("", processTag))
        assertFalse(DiagnosticCommands.isAppStatusLine("   ", processTag))
        assertTrue(DiagnosticCommands.isAppStatusLine("logcat: Unexpected EOF!", processTag))
    }

    @Test
    fun `status filter only matches the exact process tag, not other tags that merely look similar`() {
        val other = "12-01 08:10:14.601 25963 25990 I other.process: Background concurrent mark compact GC freed 3MB"
        assertFalse(DiagnosticCommands.isAppStatusLine(other, processTag))
    }

    @Test
    fun `appStatusFilter derives the ART tag from the last 15 chars of the package name`() {
        val filter = DiagnosticCommands.appStatusFilter("com.elprompter.promptvault")
        assertTrue(filter("12-01 08:10:14.601 25963 25990 I ter.promptvault: GC freed 1MB"))
        assertFalse(filter("12-01 08:10:14.601 25963 25990 I r.promptvault: GC freed 1MB"))
        val short = DiagnosticCommands.appStatusFilter("a.b")
        assertTrue(short("12-01 08:10:14.601 25963 25990 I a.b: GC freed 1MB"))
    }

    @Test
    fun `clampLogcatLines stays inside bounds`() {
        assertEquals(DiagnosticCommands.MIN_LOGCAT_LINES, DiagnosticCommands.clampLogcatLines(5))
        assertEquals(DiagnosticCommands.MAX_LOGCAT_LINES, DiagnosticCommands.clampLogcatLines(99_999))
        assertEquals(2000, DiagnosticCommands.clampLogcatLines(2000))
    }

    @Test
    fun `logcat caps stay inside the binder budget`() {
        // Batch 1.0.42: String dikirim UTF-16 (2 byte/karakter); buffer transaksi Binder ~1 MB (~1015 KB di halaman 16 KB).
        assertEquals(10_000, DiagnosticCommands.MAX_LOGCAT_LINES)
        assertEquals(300_000, DiagnosticCommands.LOGCAT_MAX_CHARS)
        assertTrue(DiagnosticCommands.LOGCAT_MAX_CHARS * 2 <= 650_000)
        assertEquals(10_000, DiagnosticCommands.clampLogcatLines(10_000))
    }

    @Test
    fun `tail buffer keeps all lines up to the raised caps`() {
        val b = DiagnosticCommands.BoundedLines(
            DiagnosticCommands.MAX_LOGCAT_LINES,
            DiagnosticCommands.LOGCAT_MAX_CHARS,
            keepTail = true
        )
        // ~49 karakter/baris: 5500 baris = ~270k karakter, di atas batas lama (190k) tetapi di bawah batas baru (300k).
        (1..5_500).forEach { b.add("12-01 08:10:14.601 25963 25990 W tag: baris-$it") }
        assertEquals(5_500, b.size())
        assertEquals(0, b.dropped)
    }

    @Test
    fun `tail buffer keeps newest lines and counts dropped`() {
        val b = DiagnosticCommands.BoundedLines(maxLines = 3, maxChars = 1000, keepTail = true)
        (1..5).forEach { b.add(it.toString()) }
        assertEquals("3\n4\n5", b.text())
        assertEquals(2, b.dropped)
        assertEquals(3, b.size())
    }

    @Test
    fun `tail buffer enforces char budget`() {
        val b = DiagnosticCommands.BoundedLines(maxLines = 100, maxChars = 10, keepTail = true)
        b.add("aaaa")
        b.add("bbbb")
        b.add("cccc")
        assertEquals("bbbb\ncccc", b.text())
        assertEquals(1, b.dropped)
    }

    @Test
    fun `head buffer keeps first lines and stops accepting once full`() {
        val b = DiagnosticCommands.BoundedLines(maxLines = 3, maxChars = 1000, keepTail = false)
        (1..5).forEach { b.add(it.toString()) }
        assertEquals("1\n2\n3", b.text())
        assertEquals(2, b.dropped)
    }

    @Test
    fun `head buffer does not resume after char budget is hit`() {
        val b = DiagnosticCommands.BoundedLines(maxLines = 100, maxChars = 8, keepTail = false)
        b.add("aaaa")
        b.add("bbbbbbbb")
        b.add("c")
        assertEquals("aaaa", b.text())
        assertEquals(2, b.dropped)
    }

    @Test
    fun `over-long line is truncated`() {
        val b = DiagnosticCommands.BoundedLines(maxLines = 10, maxChars = 100_000, keepTail = true)
        b.add("x".repeat(DiagnosticCommands.MAX_LINE_CHARS + 500))
        assertEquals(DiagnosticCommands.MAX_LINE_CHARS, b.text().length)
    }

    @Test
    fun `run merges stdout and stderr and reports exit code`() {
        val sink = DiagnosticCommands.BoundedLines(10, 1000, keepTail = true)
        val result = DiagnosticCommands.run(listOf("/bin/sh", "-c", "echo one; echo two 1>&2; exit 3"), sink)
        assertEquals(3, result.exitCode)
        assertFalse(result.timedOut)
        assertNull(result.startFailure)
        assertEquals(setOf("one", "two"), sink.text().lines().toSet())
    }

    @Test
    fun `run stops a hanging process at the timeout`() {
        val sink = DiagnosticCommands.BoundedLines(10, 1000, keepTail = true)
        val startedAt = System.nanoTime()
        val result = DiagnosticCommands.run(listOf("/bin/sh", "-c", "exec sleep 30"), sink, timeoutMs = 300)
        val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
        assertTrue(result.timedOut)
        assertEquals(-1, result.exitCode)
        assertTrue("elapsed=$elapsedMs", elapsedMs < 5000)
    }

    @Test
    fun `run reports start failure as raw stacktrace`() {
        val sink = DiagnosticCommands.BoundedLines(10, 1000, keepTail = true)
        val result = DiagnosticCommands.run(listOf("/nonexistent/dir/bin"), sink)
        assertEquals(-1, result.exitCode)
        assertNotNull(result.startFailure)
        assertTrue(result.startFailure!!.contains("IOException"))
    }

    @Test
    fun `filtered lines do not count against limits and are tallied separately`() {
        val b = DiagnosticCommands.BoundedLines(maxLines = 2, maxChars = 1000, keepTail = true, accept = { it.startsWith("k") })
        listOf("k1", "x", "k2", "y", "z", "k3").forEach { b.add(it) }
        assertEquals("k2\nk3", b.text())
        assertEquals(3, b.filteredOut)
        assertEquals(1, b.dropped)
    }

    @Test
    fun `runSection output carries command, metadata line and raw output`() {
        val text = DiagnosticCommands.runSection(listOf("/bin/sh", "-c", "echo hello"), 10, 1000, keepTail = true)
        val lines = text.lines()
        assertTrue(lines[0].startsWith("## /bin/sh -c echo hello"))
        assertTrue(lines[1].startsWith("# exit=0 timedOut=false lines=1 dropped=0 filteredOut=0"))
        assertEquals("hello", lines[2])
    }

    @Test
    fun `runSection applies the filter and reports filteredOut`() {
        val script = "echo 'a W keep'; echo 'b D drop'; echo 'c W keep'"
        val text = DiagnosticCommands.runSection(
            listOf("/bin/sh", "-c", script), 10, 1000, keepTail = true, accept = { it.contains("keep") }
        )
        val lines = text.lines()
        assertTrue(lines[1].startsWith("# exit=0 timedOut=false lines=2 dropped=0 filteredOut=1"))
        assertEquals("a W keep", lines[2])
        assertEquals("c W keep", lines[3])
    }

    @Test
    fun `runSection explains an empty result instead of leaving a bare file`() {
        val text = DiagnosticCommands.runSection(
            listOf("/bin/sh", "-c", "echo noise"), 10, 1000, keepTail = true, accept = { false }
        )
        val lines = text.lines()
        assertTrue(lines[1].contains("lines=0"))
        assertTrue(lines[1].contains("filteredOut=1"))
        assertTrue(lines[2].contains("tidak ada baris yang lolos saring"))
    }

    @Test
    fun `filter note is a comment line ending with a newline`() {
        assertTrue(DiagnosticCommands.LOGCAT_FILTER_NOTE.startsWith("# filter=status-app"))
        assertTrue(DiagnosticCommands.LOGCAT_FILTER_NOTE.endsWith("\n"))
        assertEquals(1, DiagnosticCommands.LOGCAT_FILTER_NOTE.lines().filter { it.isNotEmpty() }.size)
    }

    @Test
    fun `header starts with the fixed marker line`() {
        assertEquals("# promptvault diagnostic kind=logcat\n", DiagnosticCommands.header("logcat"))
    }
}
