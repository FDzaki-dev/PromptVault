package com.elprompter.promptvault.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.ui.graphics.vector.ImageVector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [Batch 1.0.100] Ikon Material lokal pengganti `material-icons-extended` (`AppIconsFilled.kt`, `AppIconsAutoMirrored.kt`): tiap ikon
 * harus terbentuk (tanpa galat), berukuran 24 dp pada kanvas 24 x 24, bernama sesuai, dan punya isi gambar. Bentuk visual TIDAK diuji
 * di sini (hanya CI/HP); geometri diverifikasi terhadap parser SVG independen saat berkas dibuat.
 */
class AppIconsTest {

    private fun check(icon: ImageVector, name: String, autoMirror: Boolean) {
        assertEquals(name, icon.name)
        assertEquals("$name lebar", 24f, icon.defaultWidth.value, 0f)
        assertEquals("$name tinggi", 24f, icon.defaultHeight.value, 0f)
        assertEquals("$name viewport", 24f, icon.viewportWidth, 0f)
        assertEquals("$name viewport", 24f, icon.viewportHeight, 0f)
        assertEquals("$name autoMirror", autoMirror, icon.autoMirror)
        assertTrue("$name kosong", icon.root.size > 0)
    }

    @Test
    fun `filled icons build`() {
        check(Icons.Filled.Archive, "Filled.Archive", false)
        check(Icons.Filled.BarChart, "Filled.BarChart", false)
        check(Icons.Filled.BugReport, "Filled.BugReport", false)
        check(Icons.Filled.ChevronRight, "Filled.ChevronRight", false)
        check(Icons.Filled.ContentCopy, "Filled.ContentCopy", false)
        check(Icons.Filled.ErrorOutline, "Filled.ErrorOutline", false)
        check(Icons.Filled.ExpandLess, "Filled.ExpandLess", false)
        check(Icons.Filled.ExpandMore, "Filled.ExpandMore", false)
        check(Icons.Filled.FolderOpen, "Filled.FolderOpen", false)
        check(Icons.Filled.History, "Filled.History", false)
        check(Icons.Filled.Schedule, "Filled.Schedule", false)
        check(Icons.Filled.SearchOff, "Filled.SearchOff", false)
        check(Icons.Filled.SystemUpdate, "Filled.SystemUpdate", false)
        check(Icons.Filled.TaskAlt, "Filled.TaskAlt", false)
        check(Icons.Filled.VpnKey, "Filled.VpnKey", false)
        check(Icons.Filled.WarningAmber, "Filled.WarningAmber", false)
    }

    @Test
    fun `auto mirrored icons build and mirror`() {
        check(Icons.AutoMirrored.Filled.CompareArrows, "AutoMirrored.Filled.CompareArrows", true)
        check(Icons.AutoMirrored.Filled.HelpOutline, "AutoMirrored.Filled.HelpOutline", true)
        check(Icons.AutoMirrored.Filled.PlaylistAdd, "AutoMirrored.Filled.PlaylistAdd", true)
        check(Icons.AutoMirrored.Filled.Rule, "AutoMirrored.Filled.Rule", true)
        check(Icons.AutoMirrored.Filled.Undo, "AutoMirrored.Filled.Undo", true)
    }

    @Test
    fun `icon instances are cached`() {
        assertTrue(Icons.Filled.History === Icons.Filled.History)
        assertTrue(Icons.AutoMirrored.Filled.Undo === Icons.AutoMirrored.Filled.Undo)
    }
}
