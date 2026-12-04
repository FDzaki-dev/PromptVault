package com.elprompter.promptvault.shizuku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream

/**
 * Batch 1.0.99/1.0.101: logika murni instal diam-diam via Shizuku. Eksekusi proses memakai `/bin/sh` (ada di runner CI Linux)
 * sebagai pengganti `cmd package`; `cmd`, Binder, dan Shizuku sendiri tidak diuji di sini.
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
    fun `install command is fixed cmd package install replace with stdin size and nothing else`() {
        assertNull(SilentInstall.installCommand(0))
        assertNull(SilentInstall.installCommand(-5))
        val cmd = SilentInstall.installCommand(1234)
        assertNotNull(cmd)
        assertEquals(listOf("/system/bin/cmd", "package", "install", "-r", "-S", "1234"), cmd)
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

    /** Jalankan alur sisi app + service: [SilentInstall.pump] ke [SilentInstall.Session.write], lalu finish. */
    private fun drive(
        command: List<String>,
        data: InputStream,
        expected: Long = -1L,
        writeTimeoutMs: Long = 20_000,
        finishTimeoutMs: Long = 20_000
    ): String {
        val session = SilentInstall.Session.start(command, expected, writeTimeoutMs)
        data.use { SilentInstall.pump(it) { chunk -> session.write(chunk) } }
        return session.finish(finishTimeoutMs)
    }

    @Test
    fun `session streams the whole apk in chunks and reports success`() {
        val data = ByteArray(300_000) { (it % 251).toByte() }
        // Pengganti cmd: baca stdin sampai habis, hitung byte, lapor Success hanya bila jumlahnya cocok.
        val script = "n=\$(wc -c | tr -d ' '); if [ \"\$n\" = \"300000\" ]; then echo Success; else echo \"Failure bytes=\$n\"; exit 1; fi"
        val reply = drive(listOf("/bin/sh", "-c", script), ByteArrayInputStream(data), expected = 300_000)
        assertEquals(SilentInstall.RESULT_OK, reply)
    }

    @Test
    fun `session reports raw failure output and exit code`() {
        val script = "cat >/dev/null; echo 'Failure [INSTALL_FAILED_ALREADY_EXISTS]' 1>&2; exit 1"
        val reply = drive(listOf("/bin/sh", "-c", script), ByteArrayInputStream(ByteArray(10)))
        assertTrue(reply, reply.startsWith(SilentInstall.FAILURE_PREFIX))
        assertTrue(reply, reply.contains("INSTALL_FAILED_ALREADY_EXISTS"))
        assertTrue(reply, reply.contains("exit=1"))
    }

    @Test
    fun `short upload is reported with written and expected byte counts`() {
        val script = "cat >/dev/null; echo 'Failure [INSTALL_FAILED_INVALID_APK]'; exit 1"
        val reply = drive(listOf("/bin/sh", "-c", script), ByteArrayInputStream(ByteArray(100)), expected = 5_000)
        assertTrue(reply, reply.contains("tulis=100/5000"))
        assertTrue(reply, reply.contains("INSTALL_FAILED_INVALID_APK"))
    }

    @Test
    fun `session survives a process that exits without reading stdin and keeps the write error`() {
        val reply = drive(
            listOf("/bin/sh", "-c", "echo 'Failure [INSTALL_FAILED_INVALID_APK]'; exit 1"),
            ByteArrayInputStream(ByteArray(2_000_000)),
            expected = 2_000_000
        )
        assertFalse(reply == SilentInstall.RESULT_OK)
        assertTrue(reply, reply.contains("INSTALL_FAILED_INVALID_APK"))
        assertTrue(reply, reply.contains("galat="))
    }

    @Test
    fun `finish times out a hanging process`() {
        val reply = drive(listOf("/bin/sh", "-c", "exec sleep 30"), ByteArrayInputStream(ByteArray(0)), finishTimeoutMs = 300)
        assertTrue(reply, reply.startsWith(SilentInstall.FAILURE_PREFIX))
        assertTrue(reply, reply.contains("waktu habis"))
    }

    @Test
    fun `write times out when the process never reads stdin`() {
        val session = SilentInstall.Session.start(listOf("/bin/sh", "-c", "exec sleep 30"), 4_000_000L, 300)
        val accepted = session.write(ByteArray(4_000_000))
        assertFalse(accepted)
        assertTrue(session.writeError.orEmpty(), session.writeError.orEmpty().contains("waktu habis menulis"))
        val reply = session.finish(5_000)
        assertTrue(reply, reply.startsWith(SilentInstall.FAILURE_PREFIX))
        assertTrue(reply, reply.contains("galat=waktu habis menulis"))
    }

    @Test
    fun `start failure throws IOException`() {
        var thrown = false
        try {
            SilentInstall.Session.start(listOf("/nonexistent/dir/bin"))
        } catch (_: IOException) {
            thrown = true
        }
        assertTrue(thrown)
    }

    @Test
    fun `pump sends exact chunks and reports the total`() {
        val sizes = mutableListOf<Int>()
        val total = SilentInstall.pump(ByteArrayInputStream(ByteArray(300_000))) { chunk ->
            sizes.add(chunk.size)
            true
        }
        assertEquals(300_000L, total)
        assertEquals(listOf(SilentInstall.CHUNK_BYTES, SilentInstall.CHUNK_BYTES, 300_000 - 2 * SilentInstall.CHUNK_BYTES), sizes)
    }

    @Test
    fun `pump stops at the first rejected chunk`() {
        var calls = 0
        val total = SilentInstall.pump(ByteArrayInputStream(ByteArray(1_000_000))) {
            calls++
            calls < 2
        }
        assertEquals(2, calls)
        assertEquals(SilentInstall.CHUNK_BYTES.toLong(), total)
    }
}
