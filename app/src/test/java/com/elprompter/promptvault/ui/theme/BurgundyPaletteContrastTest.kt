package com.elprompter.promptvault.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * [Batch 1.0.100] Kunci palet Burgundy Frost: kontras WCAG 2.x dihitung dari nilai warna sebenarnya (bukan dari angka di KDoc).
 * Teks/ikon aksen >= 4,5:1 di permukaan PALING TERANG (worst-case), teks di atas isian aksen >= 4,5:1, dan teks sekunder tetap
 * terbaca di titik terburuk tiap ornamen (alfa dari [BurgundyTokens]). Warna privat ornamen (anggur, benang perak, es, arkade
 * jauh) ditulis ulang di sini sebagai heksa dengan sengaja: mengubahnya di `BurgundyTokens.kt` tanpa menghitung ulang = tes ini perlu disesuaikan.
 */
class BurgundyPaletteContrastTest {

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
        "lowest" to BurgundySurfaceLowest,
        "low" to BurgundySurfaceLow,
        "container" to BurgundySurfaceContainer,
        "high" to BurgundySurfaceHigh,
        "highest" to BurgundySurfaceHighest
    )

    private val wine = Color(0xFF8A1F3A)
    private val wineLit = Color(0xFFF3C9D3)
    private val thread = Color(0xFFC9D3E3)
    private val frost = Color(0xFFBFD3EA)
    private val arcadeFar = Color(0xFF2B1420)

    @Test
    fun `text and accents stay readable on every surface`() {
        for ((name, surface) in surfaces) {
            assertAtLeast("teks utama di $name", BurgundyTextPrimary, surface, 7.0)
            assertAtLeast("teks sekunder di $name", BurgundyTextSecondary, surface, 7.0)
            assertAtLeast("claret di $name", BurgundyClaret, surface, 4.5)
            assertAtLeast("es di $name", BurgundyIce, surface, 4.5)
            assertAtLeast("emas di $name", BurgundyGold, surface, 4.5)
            assertAtLeast("platina di $name", BurgundyPlatinum, surface, 4.5)
            assertAtLeast("merah galat di $name", ErrorRed, surface, 4.5)
            assertAtLeast("outline di $name", BurgundyOutline, surface, 3.0)
        }
        assertAtLeast("teks utama di latar", BurgundyTextPrimary, BurgundyBase, 7.0)
    }

    @Test
    fun `text on accent fills is readable`() {
        assertAtLeast("on-claret", BurgundyOnClaret, BurgundyClaret, 4.5)
        assertAtLeast("on-claret-container", BurgundyOnClaretContainer, BurgundyClaretContainer, 4.5)
        assertAtLeast("on-es", BurgundyOnIce, BurgundyIce, 4.5)
        assertAtLeast("on-es-container", BurgundyOnIceContainer, BurgundyIceContainer, 4.5)
        assertAtLeast("on-emas", BurgundyOnGold, BurgundyGold, 4.5)
        assertAtLeast("on-emas-container", BurgundyOnGoldContainer, BurgundyGoldContainer, 4.5)
        assertAtLeast("platina di kontainer", BurgundyPlatinum, BurgundyPlatinumContainer, 4.5)
    }

    @Test
    fun `surfaces keep the cold lean and stay ordered by brightness`() {
        val ordered = surfaces.map { luminance(it.second) }
        for (i in 0 until ordered.size - 1) assertTrue("urutan permukaan", ordered[i] < ordered[i + 1])
        for ((name, surface) in surfaces) assertTrue("$name condong dingin", surface.blue > surface.red)
        // Burgundy hangat (claret condong merah) vs es dingin (condong biru).
        assertTrue(BurgundyClaret.red > BurgundyClaret.blue)
        assertTrue(BurgundyClaretContainer.red > BurgundyClaretContainer.blue)
        assertTrue(BurgundyIce.blue > BurgundyIce.red)
        assertTrue(BurgundyPlatinum.blue > BurgundyPlatinum.red)
    }

    @Test
    fun `backdrop ornaments never push secondary text below readable contrast`() {
        val ink = BurgundyTextSecondary
        val glow = wine.copy(alpha = BurgundyTokens.WINE_GLOW_ALPHA).compositeOver(BurgundyBase)
        val stack = frost.copy(alpha = BurgundyTokens.STRIPE_ALPHA)
            .compositeOver(frost.copy(alpha = BurgundyTokens.SHEEN_ALPHA).compositeOver(glow))
        assertAtLeast("kabut anggur", ink, glow, 4.5)
        assertAtLeast("tumpukan latar", ink, stack, 4.5)
        val far = arcadeFar.copy(alpha = BurgundyTokens.ARCADE_FAR_ALPHA).compositeOver(glow)
        assertAtLeast("arkade jauh", ink, far, 4.5)
        assertAtLeast("garis puncak arkade", ink, thread.copy(alpha = BurgundyTokens.ARCADE_CREST_ALPHA).compositeOver(far), 4.5)
        assertAtLeast("bingkai luar", ink, thread.copy(alpha = BurgundyTokens.FRAME_OUTER_ALPHA).compositeOver(BurgundyBase), 4.5)
        val halo = wine.copy(alpha = BurgundyTokens.MEDALLION_HALO_ALPHA).compositeOver(BurgundyBase)
        assertAtLeast("halo medali", ink, halo, 4.5)
        assertAtLeast("garis medali", ink, thread.copy(alpha = BurgundyTokens.MEDALLION_LINE_ALPHA).compositeOver(halo), 4.5)
        // Kartu: permukaan terterang + angkat putih 0.10 (alas sumur kartu), lalu kilau, busur, sinar, garis plakat, berlian.
        val lifted = Color.White.copy(alpha = 0.10f).compositeOver(BurgundySurfaceHighest)
        assertAtLeast("kilau kartu", ink, wine.copy(alpha = BurgundyTokens.CARD_GLOW_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("busur kartu", ink, thread.copy(alpha = BurgundyTokens.CARD_ARC_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("sinar kartu", ink, thread.copy(alpha = BurgundyTokens.CARD_RAY_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("garis plakat", ink, thread.copy(alpha = BurgundyTokens.CARD_RULE_ALPHA).compositeOver(lifted), 4.5)
        assertAtLeast("berlian mahkota", ink, frost.copy(alpha = BurgundyTokens.CARD_ARC_ALPHA + 0.02f).compositeOver(lifted), 4.5)
        assertAtLeast("berlian plakat", ink, frost.copy(alpha = BurgundyTokens.CARD_RULE_ALPHA + 0.02f).compositeOver(lifted), 4.5)
    }

    @Test
    fun `medallion disc keeps status bar icons and top bar actions visible`() {
        val halo = wine.copy(alpha = BurgundyTokens.MEDALLION_HALO_ALPHA).compositeOver(BurgundyBase)
        val disc = wineLit.copy(alpha = BurgundyTokens.MEDALLION_DISC_ALPHA).compositeOver(halo)
        assertAtLeast("ikon status bar putih", Color.White, disc, 4.5)
        assertAtLeast("ikon aksi claret", BurgundyClaret, disc, 3.0)
    }
}
