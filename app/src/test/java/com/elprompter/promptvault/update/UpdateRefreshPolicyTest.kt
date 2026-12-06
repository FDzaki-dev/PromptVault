package com.elprompter.promptvault.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 1.0.121: kebijakan cek pembaruan senyap (lencana "Update vX" di Beranda). Murni JVM; I/O jaringan, StateFlow, dan
 * pemicu `onStart` hanya bisa diuji di HP.
 */
class UpdateRefreshPolicyTest {

    private val asset = GithubAssetDto(name = "PromptVault-v1.0.358.apk", browserDownloadUrl = "https://example.invalid/a.apk")

    private val available = UpdateCheckResult.UpdateAvailable(
        currentVersion = "1.0.357",
        latestVersion = "1.0.358",
        releaseNotes = "",
        releaseUrl = "https://example.invalid/r",
        asset = asset
    )

    @Test
    fun isDue_neverChecked_isDueRegardlessOfAnswered() {
        assertTrue(UpdateRefreshPolicy.isDue(nowMs = 0L, lastCheckAtMs = null, lastAnswered = true))
        assertTrue(UpdateRefreshPolicy.isDue(nowMs = 0L, lastCheckAtMs = null, lastAnswered = false))
    }

    @Test
    fun isDue_afterAnswer_waitsMinIntervalExactly() {
        val at = 1_000_000L
        val interval = UpdateRefreshPolicy.MIN_INTERVAL_AFTER_ANSWER_MS
        assertFalse(UpdateRefreshPolicy.isDue(at + interval - 1L, at, lastAnswered = true))
        assertTrue(UpdateRefreshPolicy.isDue(at + interval, at, lastAnswered = true))
    }

    @Test
    fun isDue_afterFailure_retriesSoonerThanAfterAnswer() {
        val at = 1_000_000L
        val failureWait = UpdateRefreshPolicy.MIN_INTERVAL_AFTER_FAILURE_MS
        assertFalse(UpdateRefreshPolicy.isDue(at + failureWait - 1L, at, lastAnswered = false))
        assertTrue(UpdateRefreshPolicy.isDue(at + failureWait, at, lastAnswered = false))
        assertTrue(failureWait < UpdateRefreshPolicy.MIN_INTERVAL_AFTER_ANSWER_MS)
        // Pada titik yang sama, putaran yang gagal sudah boleh diulang sedangkan yang berjawaban pasti belum.
        assertFalse(UpdateRefreshPolicy.isDue(at + failureWait, at, lastAnswered = true))
    }

    @Test
    fun isDue_clockWentBackwards_isDueSoBadgeIsNeverLocked() {
        assertTrue(UpdateRefreshPolicy.isDue(nowMs = 500L, lastCheckAtMs = 1_000L, lastAnswered = true))
    }

    @Test
    fun isAnswer_onlyUpdateAvailableAndUpToDate() {
        assertTrue(UpdateRefreshPolicy.isAnswer(available))
        assertTrue(UpdateRefreshPolicy.isAnswer(UpdateCheckResult.UpToDate("1.0.358")))
        assertFalse(UpdateRefreshPolicy.isAnswer(UpdateCheckResult.Error("x")))
        assertFalse(UpdateRefreshPolicy.isAnswer(UpdateCheckResult.NoApkAsset("1.0.358", "https://example.invalid/r")))
        assertFalse(UpdateRefreshPolicy.isAnswer(UpdateCheckResult.Checking))
    }

    @Test
    fun retryDelay_isBoundedByMaxAttempts() {
        assertEquals(5_000L, UpdateRefreshPolicy.retryDelayMs(1))
        assertEquals(15_000L, UpdateRefreshPolicy.retryDelayMs(2))
        assertNull(UpdateRefreshPolicy.retryDelayMs(UpdateRefreshPolicy.MAX_ATTEMPTS))
        assertNull(UpdateRefreshPolicy.retryDelayMs(0))
        assertNull(UpdateRefreshPolicy.retryDelayMs(UpdateRefreshPolicy.MAX_ATTEMPTS + 1))
    }

    @Test
    fun retryDelay_everyAttemptBeforeTheLastHasAWait() {
        for (attempt in 1 until UpdateRefreshPolicy.MAX_ATTEMPTS) {
            assertNotNull("attempt=$attempt", UpdateRefreshPolicy.retryDelayMs(attempt))
        }
    }

    @Test
    fun retryWithoutToken_onlyForUnauthorizedWhenATokenWasUsed() {
        val unauthorized = UpdateCheckResult.Error("HTTP 401", httpCode = 401)
        assertTrue(UpdateRefreshPolicy.shouldRetryWithoutToken(unauthorized, usedToken = true))
        assertFalse(UpdateRefreshPolicy.shouldRetryWithoutToken(unauthorized, usedToken = false))
        // Batas laju (403/429) bukan salah token: dicoba lagi lewat jeda, bukan tanpa token.
        assertFalse(UpdateRefreshPolicy.shouldRetryWithoutToken(UpdateCheckResult.Error("HTTP 403", httpCode = 403), usedToken = true))
        assertFalse(UpdateRefreshPolicy.shouldRetryWithoutToken(UpdateCheckResult.Error("jaringan putus"), usedToken = true))
        assertFalse(UpdateRefreshPolicy.shouldRetryWithoutToken(available, usedToken = true))
    }
}
