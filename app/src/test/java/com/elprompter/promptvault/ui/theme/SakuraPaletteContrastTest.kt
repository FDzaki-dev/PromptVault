package com.elprompter.promptvault.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * [Batch 1.0.108] Kunci palet Sakura Midnight: kontras WCAG 2.x dihitung dari nilai warna sebenarnya (bukan dari angka di KDoc).
 * Teks/ikon aksen >= 4,5:1 di permukaan PALING TERANG (worst-case), teks di atas isian aksen >= 4,5:1, dan teks sekunder tetap
 * terbaca di titik terburuk tiap ornamen (alfa dari [SakuraTokens]). Warna privat ornamen (senja, halo bulan, bulan, ranting, gunung
 * jauh, gelombang) ditulis ulang di sini sebagai heksa dengan sengaja: mengubahnya di `SakuraTokens.kt` tanpa menghitung ulang = tes ini
 * perlu disesuaikan.
 */
class SakuraPaletteContrastTest {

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
        "lowest" to SakuraSurfaceLowest,
        "low" to SakuraSurfaceLow,
        "container" to SakuraSurfaceContainer,
        "high" to SakuraSurfaceHigh,
        "highest" to SakuraSurfaceHighest
    )

    private val dusk = Color(0xFFB0385F)
    private val moonHalo = Color(0xFF8A7BD6)
    private val moon = Color(0xFFF6E7C8)
    private val branch = Color(0xFF9C6B86)
    private val ridgeFar = Color(0xFF1E1836)
    private val cardBranch = Color(0xFFE9B9CC)
    private val wave = Color(0xFFB8C0E8)

    @Test
    fun `text and accents stay readable on every surface`() {
        for ((name, surface) in surfaces) {
            assertAtLeast("teks utama di $name", SakuraTextPrimary, surface, 7.0)
            assertAtLeast("teks sekunder di $name", SakuraTextSecondary, surface, 7.0)
            assertAtLeast("sakura di $name", SakuraBlossom, surface, 4.5)
            assertAtLeast("wisteria di $name", SakuraWisteria, surface, 4.5)
            assertAtLeast("emas di $name", SakuraGold, surface, 4.5)
            assertAtLeast("kabut di $name", SakuraMist, surface, 4.5)
            assertAtLeast("merah galat di $name", ErrorRed, surface, 4.5)
            assertAtLeast("outline di $name", SakuraOutline, surface, 3.0)
        }
        assertAtLeast("teks utama di latar", SakuraTextPrimary, SakuraBase, 7.0)
    }

    @Test
    fun `text on accent fills is readable`() {
        assertAtLeast("on-sakura", SakuraOnBlossom, SakuraBlossom, 4.5)
        assertAtLeast("on-sakura-container", SakuraOnBlossomContainer, SakuraBlossomContainer, 4.5)
        assertAtLeast("on-wisteria", SakuraOnWisteria, SakuraWisteria, 4.5)
        assertAtLeast("on-wisteria-container", SakuraOnWisteriaContainer, SakuraWisteriaContainer, 4.5)
        assertAtLeast("on-emas", SakuraOnGold, SakuraGold, 4.5)
        assertAtLeast("on-emas-container", SakuraOnGoldContainer, SakuraGoldContainer, 4.5)
        assertAtLeast("kabut di kontainer", SakuraMist, SakuraMistContainer, 4.5)
    }

    @Test
    fun `surfaces keep the indigo lean and stay ordered by brightness`() {
        val ordered = surfaces.map { luminance(it.second) }
        for (i in 0 until ordered.size - 1) assertTrue("urutan permukaan", ordered[i] < ordered[i + 1])
        for ((name, surface) in surfaces) assertTrue("$name condong indigo", surface.blue > surface.red && surface.blue > surface.green)
        // Sakura hangat (condong merah) vs wisteria dingin (condong biru).
        assertTrue(SakuraBlossom.red > SakuraBlossom.blue)
        assertTrue(SakuraBlossomContainer.red > SakuraBlossomContainer.blue)
        assertTrue(SakuraWisteria.blue > SakuraWisteria.green)
        assertTrue(SakuraMist.blue > SakuraMist.red)
    }

    @Test
    fun `backdrop ornaments never push secondary text below readable contrast`() {
        val ink = SakuraTextSecondary
        val glow = dusk.copy(alpha = SakuraTokens.DUSK_GLOW_ALPHA).compositeOver(SakuraBase)
        assertAtLeast("kabut senja", ink, glow, 4.5)
        val halo = moonHalo.copy(alpha = SakuraTokens.MOON_HALO_ALPHA).compositeOver(SakuraBase)
        assertAtLeast("halo bulan", ink, halo, 4.5)
        assertAtLeast("bunga ranting", ink, SakuraBlossom.copy(alpha = SakuraTokens.TOP_BLOSSOM_ALPHA).compositeOver(halo), 4.5)
        assertAtLeast("kelopak margin", ink, SakuraBlossom.copy(alpha = SakuraTokens.MARGIN_PETAL_ALPHA).compositeOver(SakuraBase), 4.5)
        assertAtLeast("ranting", ink, branch.copy(alpha = SakuraTokens.BRANCH_ALPHA).compositeOver(SakuraBase), 4.5)
        assertAtLeast("gunung jauh", ink, ridgeFar.copy(alpha = SakuraTokens.RIDGE_FAR_ALPHA).compositeOver(glow), 4.5)
        // Kartu: permukaan terterang + angkat putih 0.10 (alas sumur kartu), lalu kilau, ranting, bunga, gelombang, kelopak.
        val lifted = Color.White.copy(alpha = 0.10f).compositeOver(SakuraSurfaceHighest)
        assertAtLeast("kilau kartu", ink, moonHalo.copy(alpha = SakuraTokens.CARD_GLOW_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("ranting kartu", ink, cardBranch.copy(alpha = SakuraTokens.CARD_BRANCH_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("bunga kartu", ink, SakuraBlossom.copy(alpha = SakuraTokens.CARD_BLOSSOM_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("gelombang kartu", ink, wave.copy(alpha = SakuraTokens.CARD_WAVE_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("kelopak kartu", ink, SakuraBlossom.copy(alpha = SakuraTokens.CARD_PETAL_ALPHA).compositeOver(lifted), 4.5)
    }

    @Test
    fun `moon disc keeps status bar icons and top bar actions visible`() {
        val halo = moonHalo.copy(alpha = SakuraTokens.MOON_HALO_ALPHA).compositeOver(SakuraBase)
        val disc = moon.copy(alpha = SakuraTokens.MOON_DISC_ALPHA).compositeOver(halo)
        assertAtLeast("ikon status bar putih", Color.White, disc, 4.5)
        assertAtLeast("teks sekunder di bulan", SakuraTextSecondary, disc, 4.5)
        assertAtLeast("ikon aksi sakura", SakuraBlossom, disc, 3.0)
        val blossom = SakuraBlossom.copy(alpha = SakuraTokens.TOP_BLOSSOM_ALPHA).compositeOver(halo)
        assertAtLeast("ikon status bar putih di bunga", Color.White, blossom, 4.5)
        assertAtLeast("ikon aksi sakura di bunga", SakuraBlossom, blossom, 3.0)
    }
}
