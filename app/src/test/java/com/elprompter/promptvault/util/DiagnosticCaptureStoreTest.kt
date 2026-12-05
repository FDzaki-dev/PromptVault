package com.elprompter.promptvault.util

import com.elprompter.promptvault.shizuku.DiagnosticCommands
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 1.0.40: logika murni [DiagnosticCaptureStore] (penamaan, retensi FIFO, pratinjau; Batch 1.0.41: satu jenis, logcat).
 * I/O MediaStore dan panggilan Shizuku butuh perangkat, tidak diuji di sini.
 */
class DiagnosticCaptureStoreTest {

    @Test
    fun `file name matches the query pattern`() {
        val regex = Regex("^diag_logcat_\\d{8}_\\d{6}_[0-9a-f]{8}\\.txt$")
        val name = DiagnosticCaptureStore.buildFileName("20261201_101500", "0a1b2c3d")
        assertTrue(regex.matches(name))
        assertEquals("diag_logcat_20261201_101500_0a1b2c3d.txt", name)
    }

    @Test
    fun `fifo limit is 50 and excess is never negative`() {
        assertEquals(50, DiagnosticCaptureStore.MAX_CAPTURES)
        assertEquals(0, DiagnosticCaptureStore.excessCount(0))
        assertEquals(0, DiagnosticCaptureStore.excessCount(50))
        assertEquals(1, DiagnosticCaptureStore.excessCount(51))
        assertEquals(10, DiagnosticCaptureStore.excessCount(60))
        assertEquals(0, DiagnosticCaptureStore.excessCount(3, max = 5))
    }

    @Test
    fun `logcat request lines are raised and the fallback is smaller but inside the service clamp`() {
        // Batch 1.0.42: permintaan 2000 -> 10_000 baris; ulang dengan 1500 bila panggilan pertama gagal.
        assertEquals(10_000, DiagnosticCaptureStore.LOGCAT_REQUEST_LINES)
        assertTrue(DiagnosticCaptureStore.LOGCAT_REQUEST_LINES <= DiagnosticCommands.MAX_LOGCAT_LINES)
        assertTrue(DiagnosticCaptureStore.LOGCAT_FALLBACK_LINES >= DiagnosticCommands.MIN_LOGCAT_LINES)
        assertTrue(DiagnosticCaptureStore.LOGCAT_FALLBACK_LINES < DiagnosticCaptureStore.LOGCAT_REQUEST_LINES)
    }

    @Test
    fun `preview keeps short text untouched`() {
        val p = DiagnosticCaptureStore.truncatePreview("abc", maxChars = 3)
        assertEquals("abc", p.text)
        assertFalse(p.truncated)
    }

    @Test
    fun `preview cuts to the head and flags truncation`() {
        val p = DiagnosticCaptureStore.truncatePreview("abcdef", maxChars = 4)
        assertEquals("abcd", p.text)
        assertTrue(p.truncated)
    }

    @Test
    fun `composed file keeps the report on top and the raw log verbatim below the marker`() {
        val file = DiagnosticCaptureStore.composeFile("# head\n", "# raw\nline")
        assertTrue(file.startsWith("# head"))
        assertTrue(file.endsWith("# raw\nline"))
        assertTrue(file.indexOf(LogcatAnalyzer.LOG_MARKER) in 1 until file.indexOf("# raw"))
    }
}
