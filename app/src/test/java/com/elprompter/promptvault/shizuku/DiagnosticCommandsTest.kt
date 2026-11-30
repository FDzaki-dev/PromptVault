package com.elprompter.promptvault.shizuku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 1.0.40: logika murni pengumpulan diagnostik di sisi service Shizuku. Eksekusi proses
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

    @Test
    fun `permission commands are read-only and reject invalid package`() {
        assertNull(DiagnosticCommands.dumpsysPackageCommand("bad name"))
        assertNull(DiagnosticCommands.appOpsCommand("x"))
        assertEquals(
            listOf(DiagnosticCommands.DUMPSYS_BIN, "package", "com.a.b"),
            DiagnosticCommands.dumpsysPackageCommand("com.a.b")
        )
        assertEquals(
            listOf(DiagnosticCommands.CMD_BIN, "appops", "get", "com.a.b"),
            DiagnosticCommands.appOpsCommand("com.a.b")
        )
    }

    @Test
    fun `clampLogcatLines stays inside bounds`() {
        assertEquals(DiagnosticCommands.MIN_LOGCAT_LINES, DiagnosticCommands.clampLogcatLines(5))
        assertEquals(DiagnosticCommands.MAX_LOGCAT_LINES, DiagnosticCommands.clampLogcatLines(99_999))
        assertEquals(2000, DiagnosticCommands.clampLogcatLines(2000))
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
    fun `runSection output carries command, metadata line and raw output`() {
        val text = DiagnosticCommands.runSection(listOf("/bin/sh", "-c", "echo hello"), 10, 1000, keepTail = true)
        val lines = text.lines()
        assertTrue(lines[0].startsWith("## /bin/sh -c echo hello"))
        assertTrue(lines[1].startsWith("# exit=0 timedOut=false lines=1 dropped=0"))
        assertEquals("hello", lines[2])
    }

    @Test
    fun `header starts with the fixed marker line`() {
        assertEquals("# promptvault diagnostic kind=logcat\n", DiagnosticCommands.header("logcat"))
    }
}
