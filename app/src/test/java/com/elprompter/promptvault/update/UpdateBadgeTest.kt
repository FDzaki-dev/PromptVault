package com.elprompter.promptvault.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * Batch 1.0.123: aturan peralihan isi lencana pembaruan di Beranda ("Update vX" / centang "Versi terbaru" / kosong). Murni JVM;
 * tampilan lencana dan alirannya dari `MainViewModel` hanya bisa diuji di HP.
 */
class UpdateBadgeTest {

    private val asset = GithubAssetDto(name = "Sortify-v1.0.358.apk", browserDownloadUrl = "https://example.invalid/a.apk")

    private fun available(latest: String) = UpdateCheckResult.UpdateAvailable(
        currentVersion = "1.0.357",
        latestVersion = latest,
        releaseNotes = "",
        releaseUrl = "https://example.invalid/r",
        asset = asset
    )

    private val upToDate = UpdateCheckResult.UpToDate(currentVersion = "1.0.358")

    /** Semua hasil yang BUKAN jawaban pasti: tidak boleh mengubah lencana apa pun isinya. */
    private val notAnAnswer: List<UpdateCheckResult> = listOf(
        UpdateCheckResult.Checking,
        UpdateCheckResult.NoApkAsset(latestVersion = "1.0.359", releaseUrl = "https://example.invalid/r"),
        UpdateCheckResult.Error("Tidak bisa terhubung ke GitHub"),
        UpdateCheckResult.Error("GitHub API gagal (HTTP 403)", httpCode = 403)
    )

    @Test
    fun unknown_afterUpdateAvailable_showsAvailableWithLatestVersion() {
        assertEquals(UpdateBadge.Available("1.0.358"), UpdateBadge.after(UpdateBadge.Unknown, available("1.0.358")))
    }

    @Test
    fun unknown_afterUpToDate_showsLatest() {
        assertEquals(UpdateBadge.Latest, UpdateBadge.after(UpdateBadge.Unknown, upToDate))
    }

    @Test
    fun latest_whenNewReleaseAppears_switchesToAvailable() {
        assertEquals(UpdateBadge.Available("1.0.359"), UpdateBadge.after(UpdateBadge.Latest, available("1.0.359")))
    }

    @Test
    fun available_whenInstalledVersionIsNowLatest_switchesToLatest() {
        assertEquals(UpdateBadge.Latest, UpdateBadge.after(UpdateBadge.Available("1.0.358"), upToDate))
    }

    @Test
    fun available_whenEvenNewerReleaseAppears_updatesVersion() {
        assertEquals(UpdateBadge.Available("1.0.360"), UpdateBadge.after(UpdateBadge.Available("1.0.359"), available("1.0.360")))
    }

    @Test
    fun latest_staysLatest_onRepeatedUpToDate() {
        assertSame(UpdateBadge.Latest, UpdateBadge.after(UpdateBadge.Latest, upToDate))
    }

    @Test
    fun latest_isKept_whenResultIsNotAnAnswer() {
        for (result in notAnAnswer) {
            assertSame("hasil $result", UpdateBadge.Latest, UpdateBadge.after(UpdateBadge.Latest, result))
        }
    }

    @Test
    fun available_isKept_whenResultIsNotAnAnswer() {
        val current = UpdateBadge.Available("1.0.358")
        for (result in notAnAnswer) {
            assertEquals("hasil $result", current, UpdateBadge.after(current, result))
        }
    }

    @Test
    fun unknown_neverBecomesLatest_withoutDefiniteAnswer() {
        for (result in notAnAnswer) {
            assertSame("hasil $result", UpdateBadge.Unknown, UpdateBadge.after(UpdateBadge.Unknown, result))
        }
    }

    @Test
    fun answerResults_matchUpdateRefreshPolicyDefinitionOfAnAnswer() {
        // Selaras dengan UpdateRefreshPolicy.isAnswer: hanya dua hasil itu yang mengubah lencana dari Unknown.
        val answers = listOf(available("1.0.358"), upToDate)
        for (result in answers + notAnAnswer) {
            val changed = UpdateBadge.after(UpdateBadge.Unknown, result) != UpdateBadge.Unknown
            assertEquals("hasil $result", UpdateRefreshPolicy.isAnswer(result), changed)
        }
    }
}
