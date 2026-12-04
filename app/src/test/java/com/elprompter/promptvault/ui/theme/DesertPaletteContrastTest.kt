package com.elprompter.promptvault.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * [Batch 1.0.98] Kunci palet Desert Titanium: kontras WCAG 2.x dihitung dari nilai warna sebenarnya (bukan dari angka di
 * KDoc). Teks/ikon aksen >= 4,5:1 di permukaan PALING TERANG (worst-case), teks di atas isian aksen >= 4,5:1, dan teks
 * sekunder tetap terbaca di titik terburuk tiap ornamen (alfa dari [DesertTokens]). Warna privat ornamen (kuningan,
 * kubah jauh) ditulis ulang di sini sebagai heksa dengan sengaja: mengubahnya di `DesertTokens.kt` tanpa menghitung ulang
 * = tes ini perlu disesuaikan.
 */
class DesertPaletteContrastTest {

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

    private fun assertAtLeast(label: String, fg: Color, bg: Color, min: Double) {
        val ratio = contrast(fg, bg)
        assertTrue("$label: kontras $ratio < $min", ratio >= min)
    }

    private val surfaces = listOf(
        "lowest" to DesertSurfaceLowest,
        "low" to DesertSurfaceLow,
        "container" to DesertSurfaceContainer,
        "high" to DesertSurfaceHigh,
        "highest" to DesertSurfaceHighest
    )

    @Test
    fun `text and accents stay readable on every surface`() {
        for ((name, surface) in surfaces) {
            assertAtLeast("teks utama di $name", DesertTextPrimary, surface, 7.0)
            assertAtLeast("teks sekunder di $name", DesertTextSecondary, surface, 7.0)
            assertAtLeast("champagne di $name", DesertChampagne, surface, 4.5)
            assertAtLeast("oasis di $name", DesertOasis, surface, 4.5)
            assertAtLeast("ambar di $name", DesertAmber, surface, 4.5)
            assertAtLeast("titanium di $name", DesertTitanium, surface, 4.5)
            assertAtLeast("merah galat di $name", ErrorRed, surface, 4.5)
            assertAtLeast("outline di $name", DesertOutline, surface, 3.0)
        }
        assertAtLeast("teks utama di latar", DesertTextPrimary, DesertBase, 7.0)
    }

    @Test
    fun `text on accent fills is readable`() {
        assertAtLeast("on-champagne", DesertOnChampagne, DesertChampagne, 4.5)
        assertAtLeast("on-champagne-container", DesertOnChampagneContainer, DesertChampagneContainer, 4.5)
        assertAtLeast("on-oasis", DesertOnOasis, DesertOasis, 4.5)
        assertAtLeast("on-oasis-container", DesertOnOasisContainer, DesertOasisContainer, 4.5)
        assertAtLeast("on-ambar", DesertOnAmber, DesertAmber, 4.5)
        assertAtLeast("on-ambar-container", DesertOnAmberContainer, DesertAmberContainer, 4.5)
        assertAtLeast("titanium di kontainer", DesertTitanium, DesertTitaniumContainer, 4.5)
    }

    @Test
    fun `surfaces keep the cool titanium lean and stay ordered by brightness`() {
        val ordered = surfaces.map { luminance(it.second) }
        for (i in 0 until ordered.size - 1) assertTrue("urutan permukaan", ordered[i] < ordered[i + 1])
        for ((name, surface) in surfaces) assertTrue("$name condong dingin", surface.blue > surface.red)
        // Warna aksen hangat vs titanium dingin: champagne harus lebih merah dari biru, titanium sebaliknya.
        assertTrue(DesertChampagne.red > DesertChampagne.blue)
        assertTrue(DesertTitanium.blue > DesertTitanium.red)
    }

    @Test
    fun `backdrop ornaments never push secondary text below readable contrast`() {
        val ink = DesertTextSecondary
        val brass = Color(0xFFC9AA6E)
        val duneFar = Color(0xFF4A3A2E)
        val dusk = Color(0xFFB9773F)
        // Tumpukan latar terburuk di area teks: kilau + halo + sinar + serat di atas latar.
        val stack = DesertTitanium.copy(alpha = DesertTokens.GRAIN_ALPHA)
            .compositeOver(DesertChampagne.copy(alpha = DesertTokens.SUN_RAY_ALPHA)
                .compositeOver(DesertChampagne.copy(alpha = DesertTokens.SUN_HALO_ALPHA)
                    .compositeOver(DesertTitanium.copy(alpha = DesertTokens.SHEEN_ALPHA).compositeOver(DesertBase))))
        assertAtLeast("tumpukan latar", ink, stack, 4.5)
        val glow = dusk.copy(alpha = DesertTokens.DUSK_GLOW_ALPHA).compositeOver(DesertBase)
        assertAtLeast("kabut senja", ink, glow, 4.5)
        val far = duneFar.copy(alpha = DesertTokens.FAR_DUNE_ALPHA).compositeOver(glow)
        assertAtLeast("bukit jauh", ink, far, 4.5)
        assertAtLeast("garis puncak bukit jauh", ink, DesertChampagne.copy(alpha = DesertTokens.FAR_CREST_ALPHA).compositeOver(far), 4.5)
        // Kartu: permukaan terterang + angkat putih 0.10 (alas sumur kartu), lalu kilau dan garis kuningan.
        val lifted = Color.White.copy(alpha = 0.10f).compositeOver(DesertSurfaceHighest)
        assertAtLeast("kilau kartu", ink, DesertChampagne.copy(alpha = DesertTokens.CARD_GLOW_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("busur kartu", ink, brass.copy(alpha = DesertTokens.CARD_ARC_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("sinar kartu", ink, brass.copy(alpha = DesertTokens.CARD_RAY_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("riak pasir", ink, brass.copy(alpha = DesertTokens.CARD_RIPPLE_ALPHA).compositeOver(lifted), 4.5)
    }

    @Test
    fun `sun disc keeps status bar icons and top bar actions visible`() {
        val disc = Color(0xFFFFE7A8).copy(alpha = DesertTokens.SUN_DISC_ALPHA)
            .compositeOver(DesertChampagne.copy(alpha = DesertTokens.SUN_HALO_ALPHA).compositeOver(DesertBase))
        assertAtLeast("ikon status bar putih", Color.White, disc, 4.5)
        assertAtLeast("ikon aksi champagne", DesertChampagne, disc, 3.0)
    }
}
