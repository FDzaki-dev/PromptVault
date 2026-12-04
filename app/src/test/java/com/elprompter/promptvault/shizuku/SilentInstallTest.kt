package com.elprompter.promptvault.shizuku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.InputStream

/**
 * Batch 1.0.99: logika murni instal diam-diam via Shizuku. Eksekusi proses memakai `/bin/sh` (ada di runner CI Linux)
 * sebagai pengganti `pm`; `pm`, Binder, dan Shizuku sendiri tidak diuji di sini.
 */
class SilentInstallTest {

    @Test
    fun `size validation rejects empty negative and oversized`() {
        assertFalse(SilentInstall.isValidApkSize(0))
        assertFalse(SilentInstall.isValidApkSize(-1))
        assertTrue(SilentInstall.isValidApkSize(1))
        assertTrue(SilentInstall.isValidApkSize(SilentInstall.MAX_APK_BYTES))
        assertFalse(SilentInstall.isValidApkSize(SilentInstall.MAX_APK_BYTES + 1))
    }

    @Test
    fun `install command is fixed pm install replace with stdin size and nothing else`() {
        assertNull(SilentInstall.installCommand(0))
        assertNull(SilentInstall.installCommand(-5))
        val cmd = SilentInstall.installCommand(1234)
        assertNotNull(cmd)
        assertEquals(listOf("pm", "install", "-r", "-S", "1234"), cmd)
    }

    @Test
    fun `output is success only with exit 0 and an exact Success line`() {
        assertEquals(SilentInstall.RESULT_OK, SilentInstall.interpretOutput("Success\n", 0, false))
        assertEquals(SilentInstall.RESULT_OK, SilentInstall.interpretOutput("Performing Streamed Install\n  Success  \n", 0, false))
        assertFalse(SilentInstall.interpretOutput("Success\n", 1, false) == SilentInstall.RESULT_OK)
        assertFalse(SilentInstall.interpretOutput("", 0, false) == SilentInstall.RESULT_OK)
        assertFalse(SilentInstall.interpretOutput("Successful? no\n", 0, false) == SilentInstall.RESULT_OK)
        assertFalse(SilentInstall.interpretOutput("Success\n", 0, true) == SilentInstall.RESULT_OK)
    }

    @Test
    fun `failure keeps raw pm output and exit code without interpretation`() {
        val reply = SilentInstall.interpretOutput("Failure [INSTALL_FAILED_VERSION_DOWNGRADE]\n", 1, false)
        assertTrue(reply.startsWith(SilentInstall.FAILURE_PREFIX))
        assertTrue(reply.contains("exit=1"))
        assertTrue(reply.contains("Failure [INSTALL_FAILED_VERSION_DOWNGRADE]"))
        val empty = SilentInstall.interpretOutput("", 2, false)
        assertTrue(empty.contains("exit=2"))
        assertTrue(empty.contains("(tanpa keluaran)"))
    }

    @Test
    fun `failure detail is capped`() {
        val reply = SilentInstall.failure("x".repeat(5000))
        assertEquals(SilentInstall.FAILURE_PREFIX.length + SilentInstall.MAX_DETAIL_CHARS, reply.length)
    }

    @Test
    fun `parse reply maps OK to success and everything else to failure`() {
        val ok = SilentInstall.parseReply(SilentInstall.RESULT_OK)
        assertTrue(ok.success)
        assertEquals(SilentInstall.RESULT_OK, ok.detail)

        val fail = SilentInstall.parseReply("FAIL: exit=1 Failure [INSTALL_FAILED_INVALID_APK]")
        assertFalse(fail.success)
        assertEquals("FAIL: exit=1 Failure [INSTALL_FAILED_INVALID_APK]", fail.detail)

        assertFalse(SilentInstall.parseReply(null).success)
        assertFalse(SilentInstall.parseReply("").success)
        assertFalse(SilentInstall.parseReply("   ").success)
        val odd = SilentInstall.parseReply("something else")
        assertFalse(odd.success)
        assertTrue(odd.detail.startsWith(SilentInstall.FAILURE_PREFIX))
    }

    @Test
    fun `run streams the whole apk to stdin and reports success`() {
        val data = ByteArray(300_000) { (it % 251).toByte() }
        // Pengganti pm: baca stdin sampai habis, hitung byte, lapor Success hanya bila jumlahnya cocok.
        val script = "n=\$(wc -c | tr -d ' '); if [ \"\$n\" = \"300000\" ]; then echo Success; else echo \"Failure bytes=\$n\"; exit 1; fi"
        val reply = SilentInstall.run(listOf("/bin/sh", "-c", script), ByteArrayInputStream(data), timeoutMs = 20_000)
        assertEquals(SilentInstall.RESULT_OK, reply)
    }

    @Test
    fun `run reports raw failure output and exit code`() {
        val script = "cat >/dev/null; echo 'Failure [INSTALL_FAILED_ALREADY_EXISTS]' 1>&2; exit 1"
        val reply = SilentInstall.run(listOf("/bin/sh", "-c", script), ByteArrayInputStream(ByteArray(10)), timeoutMs = 20_000)
        assertTrue(reply, reply.startsWith(SilentInstall.FAILURE_PREFIX))
        assertTrue(reply, reply.contains("INSTALL_FAILED_ALREADY_EXISTS"))
        assertTrue(reply, reply.contains("exit=1"))
    }

    @Test
    fun `run survives a process that exits without reading stdin`() {
        val reply = SilentInstall.run(
            listOf("/bin/sh", "-c", "echo 'Failure [INSTALL_FAILED_INVALID_APK]'; exit 1"),
            ByteArrayInputStream(ByteArray(2_000_000)),
            timeoutMs = 20_000
        )
        assertFalse(reply == SilentInstall.RESULT_OK)
        assertTrue(reply, reply.contains("INSTALL_FAILED_INVALID_APK"))
    }

    @Test
    fun `run times out a hanging process and closes the apk stream`() {
        var closed = false
        val stream = object : InputStream() {
            override fun read(): Int = -1
            override fun close() {
                closed = true
            }
        }
        val reply = SilentInstall.run(listOf("/bin/sh", "-c", "exec sleep 30"), stream, timeoutMs = 300)
        assertTrue(reply, reply.startsWith(SilentInstall.FAILURE_PREFIX))
        assertTrue(reply, reply.contains("waktu habis"))
        assertTrue("stream APK harus ditutup", closed)
    }

    @Test
    fun `run reports start failure and closes the apk stream`() {
        var closed = false
        val stream = object : InputStream() {
            override fun read(): Int = -1
            override fun close() {
                closed = true
            }
        }
        val reply = SilentInstall.run(listOf("/nonexistent/dir/bin"), stream, timeoutMs = 1_000)
        assertTrue(reply, reply.startsWith(SilentInstall.FAILURE_PREFIX))
        assertTrue("stream APK harus ditutup", closed)
    }
}
