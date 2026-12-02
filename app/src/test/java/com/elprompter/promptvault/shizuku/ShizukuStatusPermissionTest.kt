package com.elprompter.promptvault.shizuku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 1.0.76: pemetaan [ShizukuManager.Status] -> indikator izin Shizuku di layar (Diberikan / Belum diberikan /
 * Tidak diketahui). Enum murni, tidak menyentuh binder Shizuku.
 */
class ShizukuStatusPermissionTest {

    @Test
    fun `granted states report permission granted`() {
        assertEquals(true, ShizukuManager.Status.READY.permissionGranted)
        // BINDING dan ERROR hanya tercapai setelah izin terbukti diberikan.
        assertEquals(true, ShizukuManager.Status.BINDING.permissionGranted)
        assertEquals(true, ShizukuManager.Status.ERROR.permissionGranted)
    }

    @Test
    fun `permission denied reports not granted`() {
        assertEquals(false, ShizukuManager.Status.PERMISSION_DENIED.permissionGranted)
    }

    @Test
    fun `unreachable shizuku reports unknown`() {
        assertNull(ShizukuManager.Status.NOT_RUNNING.permissionGranted)
        assertNull(ShizukuManager.Status.NOT_INSTALLED.permissionGranted)
    }

    @Test
    fun `every status is classified`() {
        // Status baru wajib ikut dipetakan eksplisit (when di enum exhaustive); tes ini mengunci jumlahnya.
        assertTrue(ShizukuManager.Status.entries.size == 6)
    }
}
