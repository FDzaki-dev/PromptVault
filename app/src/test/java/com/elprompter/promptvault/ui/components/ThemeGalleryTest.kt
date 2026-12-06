package com.elprompter.promptvault.ui.components

import androidx.compose.ui.graphics.Color
import com.elprompter.promptvault.data.ThemeStyleOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * [Batch 1.0.118] Mengunci data galeri pemilih tema (`ThemeStyleToggle.kt`): setiap gaya punya TEPAT satu kartu (gaya baru tanpa
 * entri = tes gagal, bukan gaya yang diam-diam tak bisa dipilih), pemecahan baris grid benar, dan unsur pratinjau (garis teks,
 * tombol aksen, titik aksen kedua) terbaca di atas kartunya dengan kontras WCAG 2.x yang dihitung dari nilai warna sebenarnya.
 * [Batch 1.0.120] Tagline dihapus (tile kini hanya pratinjau + nama); cincin/centang terpilih memakai `primary` gaya aktif, jadi
 * kontrasnya dijaga tema aktif, bukan data galeri.
 */
class ThemeGalleryTest {

    private fun channel(c: Float): Double {
        val v = c.toDouble()
        return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }

    private fun luminance(c: Color): Double = 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    @Test
    fun `every theme option has exactly one gallery entry`() {
        val options = THEME_GALLERY.map { it.option }
        assertEquals(ThemeStyleOption.entries.toSet(), options.toSet())
        assertEquals("opsi ganda di galeri", options.size, options.toSet().size)
    }

    @Test
    fun `names are distinct string resources`() {
        assertEquals(THEME_GALLERY.size, THEME_GALLERY.map { it.nameRes }.toSet().size)
    }

    @Test
    fun `nine themes fill a three by three grid`() {
        val rows = galleryRows(THEME_GALLERY)
        assertEquals(listOf(3, 3, 3), rows.map { it.size })
        assertEquals(THEME_GALLERY, rows.flatten())
    }

    @Test
    fun `a short last row keeps order and size`() {
        val rows = galleryRows((1..10).toList())
        assertEquals(listOf(3, 3, 3, 1), rows.map { it.size })
        assertEquals((1..10).toList(), rows.flatten())
        assertTrue(galleryRows(emptyList<Int>()).isEmpty())
    }

    @Test
    fun `preview text line is readable on its card`() {
        for (e in THEME_GALLERY) {
            val ratio = contrast(e.text, e.card)
            assertTrue("${e.option}: teks/kartu $ratio < 4.5", ratio >= 4.5)
        }
    }

    @Test
    fun `preview accent button and dot are visible on the card`() {
        for (e in THEME_GALLERY) {
            val button = contrast(e.accent, e.card)
            assertTrue("${e.option}: tombol aksen/kartu $button < 3", button >= 3.0)
            val dot = contrast(e.accent2, e.card)
            assertTrue("${e.option}: titik aksen kedua/kartu $dot < 3", dot >= 3.0)
        }
    }
}
