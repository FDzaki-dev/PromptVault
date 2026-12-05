package com.elprompter.promptvault.ui.theme

import com.elprompter.promptvault.data.ThemeStyleOption
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** [Batch 1.0.108] Tes fungsi/angka murni tema Sakura Midnight ([SakuraTokens]) + posisinya di enum dan profil sumur. */
class SakuraTokensTest {

    @Test
    fun `scatter is deterministic bounded and sized by count`() {
        val a = SakuraTokens.scatter(14, 2718)
        assertEquals(28, a.size)
        assertArrayEquals(a, SakuraTokens.scatter(14, 2718), 0f)
        for (v in a) assertTrue("nilai $v di luar rentang 0 sampai kurang dari 1", v >= 0f && v < 1f)
        assertTrue(!a.contentEquals(SakuraTokens.scatter(14, 2719)))
        assertEquals(0, SakuraTokens.scatter(0, 3).size)
        assertEquals(0, SakuraTokens.scatter(-2, 3).size)
    }

    @Test
    fun `card ornament level follows the card size`() {
        assertEquals(SakuraTokens.CardOrnamentLevel.NONE, SakuraTokens.cardOrnamentLevel(300f, 27f))
        assertEquals(SakuraTokens.CardOrnamentLevel.NONE, SakuraTokens.cardOrnamentLevel(0f, 100f))
        assertEquals(SakuraTokens.CardOrnamentLevel.TWIG, SakuraTokens.cardOrnamentLevel(120f, 80f))
        assertEquals(SakuraTokens.CardOrnamentLevel.TWIG, SakuraTokens.cardOrnamentLevel(300f, 40f))
        assertEquals(SakuraTokens.CardOrnamentLevel.FULL, SakuraTokens.cardOrnamentLevel(300f, 80f))
    }

    @Test
    fun `sprite size rounds up and never drops below one pixel`() {
        assertEquals(264, SakuraTokens.spritePx(96f, 2.75f))
        assertEquals(1, SakuraTokens.spritePx(0f, 2.75f))
        assertEquals(1, SakuraTokens.spritePx(-5f, 3f))
    }

    @Test
    fun `bezier hits both ends and the cubic midpoint`() {
        assertEquals(4f, SakuraTokens.bezier(0f, 4f, 9f, 1f, 7f), 0.0001f)
        assertEquals(7f, SakuraTokens.bezier(1f, 4f, 9f, 1f, 7f), 0.0001f)
        // (p0 + 3 p1 + 3 p2 + p3) / 8 di t = 0,5
        assertEquals(5f, SakuraTokens.bezier(0.5f, 0f, 0f, 10f, 10f), 0.0001f)
        assertEquals(SakuraTokens.bezier(1f, 4f, 9f, 1f, 7f), SakuraTokens.bezier(2f, 4f, 9f, 1f, 7f), 0f)
        assertEquals(SakuraTokens.bezier(0f, 4f, 9f, 1f, 7f), SakuraTokens.bezier(-1f, 4f, 9f, 1f, 7f), 0f)
    }

    @Test
    fun `branch stem starts off the right edge and runs left and down`() {
        assertEquals(SakuraTokens.STEM_P0_DX, SakuraTokens.stemDx(0f), 0.0001f)
        assertEquals(SakuraTokens.STEM_P3_DX, SakuraTokens.stemDx(1f), 0.0001f)
        assertEquals(SakuraTokens.STEM_P0_Y, SakuraTokens.stemY(0f), 0.0001f)
        assertEquals(SakuraTokens.STEM_P3_Y, SakuraTokens.stemY(1f), 0.0001f)
        assertTrue("batang mulai di luar tepi kanan", SakuraTokens.stemDx(0f) < 0f)
        var t = 0f
        while (t < 1f) {
            assertTrue("batang bergerak ke kiri", SakuraTokens.stemDx(t + 0.05f) > SakuraTokens.stemDx(t))
            assertTrue("batang tidak naik lagi", SakuraTokens.stemY(t + 0.05f) >= SakuraTokens.stemY(t))
            t += 0.05f
        }
    }

    @Test
    fun `hero ornaments stay inside the band that cards never cover`() {
        val reach = SakuraTokens.heroReachDp()
        assertTrue("jangkauan hero $reach melewati pita ${SakuraTokens.HERO_BAND_MAX_DP}", reach <= SakuraTokens.HERO_BAND_MAX_DP)
        // Bulan sendiri (cakram + halo) juga di dalam pita, dan halo tidak lebih tinggi dari layar secara berlebihan.
        val moonBottom = SakuraTokens.MOON_CENTER_Y_DP + SakuraTokens.MOON_RADIUS_DP * SakuraTokens.MOON_HALO_FACTOR
        assertTrue(moonBottom <= SakuraTokens.HERO_BAND_MAX_DP)
        assertTrue(SakuraTokens.MOON_CENTER_Y_DP - SakuraTokens.MOON_RADIUS_DP > 0f)
        assertTrue(reach > SakuraTokens.MOON_CENTER_Y_DP)
    }

    @Test
    fun `margin petals sit outside the card padding`() {
        assertEquals(SakuraTokens.PETAL_MARGIN_MIN_DP, SakuraTokens.marginPetalXDp(0f), 0.0001f)
        assertEquals(SakuraTokens.PETAL_MARGIN_MAX_DP, SakuraTokens.marginPetalXDp(1f), 0.0001f)
        assertEquals(SakuraTokens.PETAL_MARGIN_MIN_DP, SakuraTokens.marginPetalXDp(-3f), 0.0001f)
        assertEquals(SakuraTokens.PETAL_MARGIN_MAX_DP, SakuraTokens.marginPetalXDp(9f), 0.0001f)
        // Padding horizontal kartu = 16 dp: kelopak (jari-jari <= 3,6 dp) tidak boleh masuk ke area kartu.
        assertTrue(SakuraTokens.PETAL_MARGIN_MAX_DP + 3.6f < 16f)
    }

    @Test
    fun `blossom petals are evenly spaced around the full circle`() {
        assertEquals(0f, SakuraTokens.petalAngleRad(0, 5, 0f), 0.0001f)
        assertEquals((2 * Math.PI / 5).toFloat(), SakuraTokens.petalAngleRad(1, 5, 0f), 0.0001f)
        assertEquals(0.5f + (2 * Math.PI * 4 / 5).toFloat(), SakuraTokens.petalAngleRad(4, 5, 0.5f), 0.0001f)
        assertEquals(0.7f, SakuraTokens.petalAngleRad(3, 0, 0.7f), 0f)
    }

    @Test
    fun `mountain rises to its peak at the center and is zero outside`() {
        assertEquals(54f, SakuraTokens.fujiRise(0.6f, 0.6f, 0.42f, 54f), 0.0001f)
        assertEquals(0f, SakuraTokens.fujiRise(0.18f, 0.6f, 0.42f, 54f), 0.0001f)
        assertEquals(0f, SakuraTokens.fujiRise(0.01f, 0.6f, 0.42f, 54f), 0f)
        assertEquals(0f, SakuraTokens.fujiRise(0.5f, 0.6f, 0f, 54f), 0f)
        assertEquals(0f, SakuraTokens.fujiRise(0.5f, 0.6f, 0.4f, 0f), 0f)
        var x = 0.6f
        while (x < 1.0f) {
            assertTrue("lereng turun menjauhi puncak", SakuraTokens.fujiRise(x + 0.02f, 0.6f, 0.42f, 54f) <= SakuraTokens.fujiRise(x, 0.6f, 0.42f, 54f))
            x += 0.02f
        }
    }

    @Test
    fun `hills stay between base and base plus amplitude`() {
        var x = 0f
        while (x <= 400f) {
            val r = SakuraTokens.hillRise(x, 6f, 7f, 120f)
            assertTrue("bukit $r di luar [6, 13]", r >= 6f - 0.0001f && r <= 13f + 0.0001f)
            x += 5f
        }
        assertEquals(6f, SakuraTokens.hillRise(50f, 6f, 7f, 0f), 0f)
    }

    @Test
    fun `seigaiha columns follow the width and fade runs from right to left`() {
        assertEquals(9, SakuraTokens.seigaihaColumns(132f, 9f))
        assertEquals(0, SakuraTokens.seigaihaColumns(0f, 9f))
        assertEquals(0, SakuraTokens.seigaihaColumns(132f, 0f))
        assertEquals(1f, SakuraTokens.seigaihaFade(0, 9), 0.0001f)
        assertEquals(SakuraTokens.SEIGAIHA_MIN_FADE, SakuraTokens.seigaihaFade(8, 9), 0.0001f)
        assertEquals(1f, SakuraTokens.seigaihaFade(0, 1), 0f)
        for (i in 0 until 8) assertTrue(SakuraTokens.seigaihaFade(i, 9) > SakuraTokens.seigaihaFade(i + 1, 9))
        assertEquals(SakuraTokens.SEIGAIHA_MIN_FADE, SakuraTokens.seigaihaFade(99, 9), 0.0001f)
    }

    @Test
    fun `sakura midnight keeps its slot after burgundy and has the card well profile`() {
        assertEquals(ThemeStyleOption.BURGUNDY_FROST.ordinal + 1, ThemeStyleOption.SAKURA_MIDNIGHT.ordinal)
        assertEquals(ThemeStyleOption.SAKURA_MIDNIGHT, ThemeStyleOption.values().last())
        assertEquals(ThemeStyleOption.SAKURA_MIDNIGHT, ThemeStyleOption.valueOf("SAKURA_MIDNIGHT"))
        assertTrue(InsetWellTokens.cardProfile(ThemeStyleOption.SAKURA_MIDNIGHT).depthDp > InsetWellTokens.profile(ThemeStyleOption.SAKURA_MIDNIGHT).depthDp)
        assertTrue(ThemeStyleOption.SAKURA_MIDNIGHT.hasCardOrnament())
    }

    @Test
    fun `sakura style has its own depth spec`() {
        val spec = depthSpecFor(ThemeStyleOption.SAKURA_MIDNIGHT)
        for (other in ThemeStyleOption.values()) {
            if (other != ThemeStyleOption.SAKURA_MIDNIGHT) assertTrue("$other sama dengan Sakura", depthSpecFor(other) != spec)
        }
    }
}
