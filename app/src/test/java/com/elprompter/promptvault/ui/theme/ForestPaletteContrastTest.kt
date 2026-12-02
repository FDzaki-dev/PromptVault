package com.elprompter.promptvault.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * [Batch 1.0.77/1.0.78] Kunci palet Midnight Forest (aksen hijau zamrud + ultramarine; netral navy-ultramarine sejak 1.0.78): kontras WCAG 2.x dihitung dari nilai
 * warna sebenarnya, bukan dari angka di KDoc. Teks/ikon aksen >= 4,5:1 di permukaan PALING TERANG (worst-case), teks di
 * atas isian aksen >= 4,5:1. Mengganti warna aksen tanpa menghitung ulang kontras = tes ini gagal.
 */
class ForestPaletteContrastTest {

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

    private fun assertAa(label: String, fg: Color, bg: Color) {
        val ratio = contrast(fg, bg)
        assertTrue("$label: kontras $ratio < 4,5", ratio >= 4.5)
    }

    @Test
    fun `accent colors stay readable on the brightest surface`() {
        assertAa("primary zamrud", ForestEmerald, ForestSurfaceHighest)
        assertAa("secondary ultramarine", ForestUltramarine, ForestSurfaceHighest)
        assertAa("tertiary kunang-kunang", ForestFirefly, ForestSurfaceHighest)
        assertAa("slot Pengaturan aquamarine", ForestAquamarine, ForestSurfaceHighest)
    }

    @Test
    fun `text on accent fills stays readable`() {
        assertAa("onPrimary", ForestOnEmerald, ForestEmerald)
        assertAa("onPrimaryContainer", ForestOnEmeraldContainer, ForestEmeraldContainer)
        assertAa("onSecondary", ForestOnUltramarine, ForestUltramarine)
        assertAa("onSecondaryContainer", ForestOnUltramarineContainer, ForestUltramarineContainer)
        assertAa("onTertiary", ForestOnFirefly, ForestFirefly)
    }

    @Test
    fun `neutral text and outline stay readable on every surface`() {
        // Batch 1.0.78: netral navy-ultramarine. Teks sekunder >= 7:1 (AAA) di permukaan terterang, teks utama >= 7:1 di latar,
        // outline fungsional >= 3:1 (WCAG 1.4.11) di permukaan terterang.
        for (surface in listOf(ForestSurfaceLowest, ForestSurfaceLow, ForestSurfaceContainer, ForestSurfaceHigh, ForestSurfaceHighest)) {
            val ratio = contrast(ForestTextSecondary, surface)
            assertTrue("teks sekunder $ratio < 7", ratio >= 7.0)
        }
        assertTrue(contrast(ForestTextPrimary, ForestBase) >= 7.0)
        assertTrue(contrast(ForestOutline, ForestSurfaceHighest) >= 3.0)
    }

    @Test
    fun `surfaces lean blue not green`() {
        // Hijau tidak boleh mendominasi netral: di setiap permukaan biru >= hijau.
        for (surface in listOf(ForestBase, ForestSurfaceLowest, ForestSurfaceLow, ForestSurfaceContainer, ForestSurfaceHigh, ForestSurfaceHighest)) {
            assertTrue(surface.blue > surface.green)
        }
    }

    @Test
    fun `primary is green and secondary is blue`() {
        // Identitas palet: zamrud = hijau dominan, ultramarine = biru dominan.
        assertTrue(ForestEmerald.green > ForestEmerald.red && ForestEmerald.green > ForestEmerald.blue)
        assertTrue(ForestUltramarine.blue > ForestUltramarine.red && ForestUltramarine.blue > ForestUltramarine.green)
    }
}
