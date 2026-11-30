package com.elprompter.promptvault.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 1.0.40: logika murni [DiagnosticCaptureStore] (penamaan, retensi FIFO, pratinjau).
 * I/O MediaStore dan panggilan Shizuku butuh perangkat, tidak diuji di sini.
 */
class DiagnosticCaptureStoreTest {

    @Test
    fun `file name matches the query pattern for both kinds`() {
        val regex = Regex("^diag_(logcat|perm)_\\d{8}_\\d{6}_[0-9a-f]{8}\\.txt$")
        val a = DiagnosticCaptureStore.buildFileName(DiagnosticCaptureStore.Kind.LOGCAT, "20261201_101500", "0a1b2c3d")
        val b = DiagnosticCaptureStore.buildFileName(DiagnosticCaptureStore.Kind.PERMISSIONS, "20261201_101500", "0a1b2c3d")
        assertTrue(regex.matches(a))
        assertTrue(regex.matches(b))
        assertEquals("diag_logcat_20261201_101500_0a1b2c3d.txt", a)
        assertEquals("diag_perm_20261201_101500_0a1b2c3d.txt", b)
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
}
