package com.elprompter.promptvault.ui.screens

import com.elprompter.promptvault.shizuku.ShizukuManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [Batch 1.0.122] Mengunci logika murni tab Shizuku (`ShizukuTab.kt`): pemetaan status -> isi kartu tidak boleh menghilangkan aksi
 * yang dulu selalu tersedia (Minta Izin, Buka Aplikasi Shizuku, Cek Ulang Status), tiap status punya judul/kalimat sendiri, dan
 * aturan tampil isian path. Tampilan Compose (titik, tombol utama, sembunyi/tampil isian) hanya bisa dicek di HP.
 */
class ShizukuTabLogicTest {

    private fun actionsOf(ui: ShizukuStatusUi): List<ShizukuAction> = listOfNotNull(ui.primary) + ui.secondary

    @Test
    fun `every status keeps exactly the buttons of the old layout`() {
        for (status in ShizukuManager.Status.entries) {
            val expected = if (status.permissionGranted != true) {
                setOf(ShizukuAction.REQUEST_PERMISSION, ShizukuAction.OPEN_APP, ShizukuAction.RECHECK)
            } else {
                setOf(ShizukuAction.RECHECK)
            }
            assertEquals(status.name, expected, actionsOf(shizukuStatusUi(status)).toSet())
        }
    }

    @Test
    fun `no action is listed twice for any status`() {
        for (status in ShizukuManager.Status.entries) {
            val actions = actionsOf(shizukuStatusUi(status))
            assertEquals(status.name, actions.size, actions.toSet().size)
        }
    }

    @Test
    fun `denied permission leads with the permission request`() {
        assertEquals(ShizukuAction.REQUEST_PERMISSION, shizukuStatusUi(ShizukuManager.Status.PERMISSION_DENIED).primary)
    }

    @Test
    fun `not running leads with opening the shizuku app`() {
        assertEquals(ShizukuAction.OPEN_APP, shizukuStatusUi(ShizukuManager.Status.NOT_RUNNING).primary)
    }

    @Test
    fun `unchecked and error states lead with a recheck`() {
        assertEquals(ShizukuAction.RECHECK, shizukuStatusUi(ShizukuManager.Status.NOT_INSTALLED).primary)
        assertEquals(ShizukuAction.RECHECK, shizukuStatusUi(ShizukuManager.Status.ERROR).primary)
    }

    @Test
    fun `ready and binding have no primary button`() {
        assertNull(shizukuStatusUi(ShizukuManager.Status.READY).primary)
        assertNull(shizukuStatusUi(ShizukuManager.Status.BINDING).primary)
        assertNotNull(shizukuStatusUi(ShizukuManager.Status.ERROR).primary)
    }

    @Test
    fun `each status has its own title and sentence`() {
        val uis = ShizukuManager.Status.entries.map { shizukuStatusUi(it) }
        assertEquals(uis.size, uis.map { it.titleRes }.toSet().size)
        assertEquals(uis.size, uis.map { it.bodyRes }.toSet().size)
    }

    @Test
    fun `tone follows severity`() {
        assertEquals(ShizukuTone.OK, shizukuStatusUi(ShizukuManager.Status.READY).tone)
        assertEquals(ShizukuTone.WARN, shizukuStatusUi(ShizukuManager.Status.PERMISSION_DENIED).tone)
        assertEquals(ShizukuTone.WARN, shizukuStatusUi(ShizukuManager.Status.ERROR).tone)
        assertEquals(ShizukuTone.NEUTRAL, shizukuStatusUi(ShizukuManager.Status.BINDING).tone)
        assertEquals(ShizukuTone.NEUTRAL, shizukuStatusUi(ShizukuManager.Status.NOT_RUNNING).tone)
        assertEquals(ShizukuTone.NEUTRAL, shizukuStatusUi(ShizukuManager.Status.NOT_INSTALLED).tone)
    }

    @Test
    fun `destination state follows toggle then saved path`() {
        assertEquals(ShizukuDestState.OFF, shizukuDestState(useShizuku = false, savedPath = ""))
        assertEquals(ShizukuDestState.OFF, shizukuDestState(useShizuku = false, savedPath = "/storage/emulated/0/X"))
        assertEquals(ShizukuDestState.BLANK, shizukuDestState(useShizuku = true, savedPath = ""))
        assertEquals(ShizukuDestState.BLANK, shizukuDestState(useShizuku = true, savedPath = "   "))
        assertEquals(ShizukuDestState.ON, shizukuDestState(useShizuku = true, savedPath = "/storage/emulated/0/X"))
    }

    @Test
    fun `save is enabled only when the typed path differs from the saved one`() {
        assertFalse(canSaveShizukuPath(typed = "/a", saved = "/a"))
        assertFalse(canSaveShizukuPath(typed = "", saved = ""))
        assertTrue(canSaveShizukuPath(typed = "/b", saved = "/a"))
        assertTrue(canSaveShizukuPath(typed = "/a", saved = ""))
        // Mengosongkan path yang tersimpan tetap perubahan yang sah.
        assertTrue(canSaveShizukuPath(typed = "", saved = "/a"))
    }
}
