package com.elprompter.promptvault.ui.theme

import com.elprompter.promptvault.data.ThemeStyleOption
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** [Batch 1.0.98] Tes fungsi/angka murni tema Desert Titanium ([DesertTokens]) + posisi profil sumurnya. */
class DesertTokensTest {

    @Test
    fun `scatter is deterministic bounded and sized by count`() {
        val a = DesertTokens.scatter(26, 2718)
        val b = DesertTokens.scatter(26, 2718)
        assertEquals(52, a.size)
        assertArrayEquals(a, b, 0f)
        for (v in a) assertTrue("nilai $v di luar rentang 0 sampai kurang dari 1", v >= 0f && v < 1f)
        assertTrue("seed berbeda harus beda", !a.contentEquals(DesertTokens.scatter(26, 2719)))
        assertEquals(0, DesertTokens.scatter(0, 3).size)
        assertEquals(0, DesertTokens.scatter(-4, 3).size)
    }

    @Test
    fun `dune heights stay inside the range and are deterministic`() {
        val a = DesertTokens.duneHeights(6, 11)
        assertEquals(6, a.size)
        assertArrayEquals(a, DesertTokens.duneHeights(6, 11), 0f)
        for (v in a) assertTrue("tinggi $v di luar rentang", v >= DesertTokens.MIN_DUNE_HEIGHT_FRACTION && v < 1f)
        assertTrue("semua bukit sama tinggi", a.max() - a.min() > 0.05f)
        assertEquals(0, DesertTokens.duneHeights(0, 3).size)
    }

    @Test
    fun `dune count follows the screen width with a floor of three`() {
        assertEquals(3, DesertTokens.duneCount(390f, 150f))
        assertEquals(4, DesertTokens.duneCount(390f, 120f))
        assertEquals(3, DesertTokens.duneCount(390f, 170f))
        assertEquals(3, DesertTokens.duneCount(50f, 150f))
        assertEquals(3, DesertTokens.duneCount(0f, 150f))
        assertEquals(3, DesertTokens.duneCount(390f, 0f))
    }

    @Test
    fun `dune rise is zero without input and never exceeds the amplitude`() {
        assertEquals(0f, DesertTokens.duneRise(10f, 390f, 150f, FloatArray(0), FloatArray(0), 90f), 0f)
        assertEquals(0f, DesertTokens.duneRise(10f, 0f, 150f, floatArrayOf(1f), floatArrayOf(0.5f, 0.5f), 90f), 0f)
        assertEquals(0f, DesertTokens.duneRise(10f, 390f, 150f, floatArrayOf(1f), floatArrayOf(0.5f), 90f), 0f)
        val count = DesertTokens.duneCount(390f, 150f)
        val heights = DesertTokens.duneHeights(count, 11)
        val jitter = DesertTokens.scatter(count, 18)
        var peak = 0f
        var x = 0f
        while (x <= 390f) {
            val r = DesertTokens.duneRise(x, 390f, 150f, heights, jitter, 96f)
            assertTrue("rise $r di luar [0, amp]", r >= 0f && r <= 96f)
            if (r > peak) peak = r
            x += 4f
        }
        assertTrue("tidak ada bukit terlihat", peak > 20f)
    }

    @Test
    fun `dune windward slope is gentler than the lee slope`() {
        // Satu bukit: n = 1, lebar 400, langkah 100 -> pusat di x = 200; sisi angin 105 dp, sisi lindung 55 dp.
        val h = floatArrayOf(1f)
        val j = floatArrayOf(0.5f, 0.5f)
        assertEquals(100f, DesertTokens.duneRise(200f, 400f, 100f, h, j, 100f), 0.01f)
        assertTrue(DesertTokens.duneRise(120f, 400f, 100f, h, j, 100f) > 0f)
        assertEquals(0f, DesertTokens.duneRise(280f, 400f, 100f, h, j, 100f), 0f)
    }

    @Test
    fun `sun rays fan across the lower half plane`() {
        val first = DesertTokens.sunRayAngleRad(0, 36)
        val last = DesertTokens.sunRayAngleRad(35, 36)
        assertEquals(Math.toRadians(6.0).toFloat(), first, 0.0001f)
        assertEquals(Math.toRadians(174.0).toFloat(), last, 0.0001f)
        assertEquals(Math.toRadians(90.0).toFloat(), DesertTokens.sunRayAngleRad(0, 1), 0.0001f)
        for (i in 0 until 35) assertTrue(DesertTokens.sunRayAngleRad(i, 36) < DesertTokens.sunRayAngleRad(i + 1, 36))
    }

    @Test
    fun `card fan rays sweep from straight down to nearly left`() {
        assertEquals(Math.toRadians(94.0).toFloat(), DesertTokens.fanRayAngleRad(0, 7), 0.0001f)
        assertEquals(Math.toRadians(176.0).toFloat(), DesertTokens.fanRayAngleRad(6, 7), 0.0001f)
        assertEquals(Math.toRadians(135.0).toFloat(), DesertTokens.fanRayAngleRad(3, 7), 0.0001f)
    }

    @Test
    fun `card ornament level depends on card size`() {
        assertEquals(DesertTokens.CardOrnamentLevel.NONE, DesertTokens.cardOrnamentLevel(0f, 100f))
        assertEquals(DesertTokens.CardOrnamentLevel.NONE, DesertTokens.cardOrnamentLevel(-1f, 100f))
        assertEquals(DesertTokens.CardOrnamentLevel.NONE, DesertTokens.cardOrnamentLevel(300f, 20f))
        assertEquals(DesertTokens.CardOrnamentLevel.FAN, DesertTokens.cardOrnamentLevel(300f, 40f))
        assertEquals(DesertTokens.CardOrnamentLevel.FAN, DesertTokens.cardOrnamentLevel(150f, 80f))
        assertEquals(DesertTokens.CardOrnamentLevel.FULL, DesertTokens.cardOrnamentLevel(160f, 52f))
        assertEquals(DesertTokens.CardOrnamentLevel.FULL, DesertTokens.cardOrnamentLevel(360f, 120f))
    }

    @Test
    fun `sprite pixel size rounds up and never reaches zero`() {
        assertEquals(96, DesertTokens.spritePx(96f, 1f))
        assertEquals(264, DesertTokens.spritePx(96f, 2.75f))
        assertEquals(1, DesertTokens.spritePx(0f, 3f))
        assertEquals(1, DesertTokens.spritePx(-5f, 3f))
    }

    @Test
    fun `alpha ceilings keep secondary text readable`() {
        // Batas dihitung WCAG terhadap DesertTextSecondary (lihat KDoc DesertTokens dan DesertPaletteContrastTest).
        assertTrue(DesertTokens.SUN_DISC_ALPHA in 0.05f..0.30f)
        assertTrue(DesertTokens.SUN_HALO_ALPHA in 0.01f..0.10f)
        assertTrue(DesertTokens.SUN_RAY_ALPHA in 0.01f..0.08f)
        assertTrue(DesertTokens.SHEEN_ALPHA in 0.01f..0.06f)
        assertTrue(DesertTokens.GRAIN_ALPHA in 0.005f..0.03f)
        assertTrue(DesertTokens.DUSK_GLOW_ALPHA in 0.01f..0.16f)
        assertTrue(DesertTokens.FAR_CREST_ALPHA in 0.01f..0.20f)
        assertTrue(DesertTokens.CARD_GLOW_ALPHA in 0.01f..0.08f)
        assertTrue(DesertTokens.CARD_ARC_ALPHA in 0.01f..0.16f)
        assertTrue(DesertTokens.CARD_RAY_ALPHA in 0.01f..0.16f)
        assertTrue(DesertTokens.CARD_RIPPLE_ALPHA in 0.01f..0.16f)
    }

    @Test
    fun `dune layers get darker and more opaque as they get closer`() {
        assertTrue(DesertTokens.FAR_DUNE_ALPHA < DesertTokens.MID_DUNE_ALPHA)
        assertTrue(DesertTokens.MID_DUNE_ALPHA < DesertTokens.NEAR_DUNE_ALPHA)
        assertTrue(DesertTokens.NEAR_DUNE_ALPHA <= 1f)
        assertTrue(DesertTokens.FAR_CREST_ALPHA > DesertTokens.MID_CREST_ALPHA)
    }

    @Test
    fun `card sprites hold the fan and the ripples`() {
        // Busur terbesar 74 dp (30 + 22 * 2) dari pojok kanan-atas.
        assertTrue(DesertTokens.FAN_SPRITE_DP >= 74f)
        // Garis riak terbawah 8 + 6.5 * 4 dp, ditambah simpangan kurva 5 dp.
        assertTrue(DesertTokens.RIPPLE_SPRITE_HEIGHT_DP >= 8f + 6.5f * 4f + 5f)
        // Sprite riak harus lebih pendek dari kartu terpendek yang masih diberi riak (tidak menutupi kipas di atasnya).
        assertTrue(DesertTokens.RIPPLE_SPRITE_HEIGHT_DP < DesertTokens.CARD_ORNAMENT_FULL_MIN_HEIGHT_DP)
    }

    @Test
    fun `sprites are small enough to stay a negligible cache`() {
        // Anggaran memori sprite (ARGB_8888, densitas 4x terburuk) tetap di bawah 2 MB total.
        val density = 4f
        val fan = DesertTokens.spritePx(DesertTokens.FAN_SPRITE_DP, density).toLong()
        val bytes = 4L * (
            fan * fan +
                DesertTokens.spritePx(DesertTokens.RIPPLE_SPRITE_WIDTH_DP, density).toLong() * DesertTokens.spritePx(DesertTokens.RIPPLE_SPRITE_HEIGHT_DP, density)
            )
        assertTrue("sprite $bytes byte", bytes < 2_000_000L)
    }

    @Test
    fun `desert well sits between material and cupertino for controls and cards`() {
        val desert = InsetWellTokens.profile(ThemeStyleOption.DESERT_TITANIUM)
        val cup = InsetWellTokens.profile(ThemeStyleOption.CUPERTINO)
        val neo = InsetWellTokens.profile(ThemeStyleOption.NEUMORPHISM)
        assertTrue(neo.depthDp > desert.depthDp && desert.depthDp > cup.depthDp)
        val desertCard = InsetWellTokens.cardProfile(ThemeStyleOption.DESERT_TITANIUM)
        val neoCard = InsetWellTokens.cardProfile(ThemeStyleOption.NEUMORPHISM)
        val cupCard = InsetWellTokens.cardProfile(ThemeStyleOption.CUPERTINO)
        assertTrue(neoCard.depthDp > desertCard.depthDp && desertCard.depthDp > cupCard.depthDp)
        assertTrue(neoCard.shadowAlpha > desertCard.shadowAlpha && desertCard.shadowAlpha > cupCard.shadowAlpha)
    }

    @Test
    fun `desert style has its own depth spec and card ornament`() {
        val spec = depthSpecFor(ThemeStyleOption.DESERT_TITANIUM)
        for (other in ThemeStyleOption.values()) {
            if (other != ThemeStyleOption.DESERT_TITANIUM) assertTrue("$other sama dengan Desert", depthSpecFor(other) != spec)
        }
        assertTrue(ThemeStyleOption.DESERT_TITANIUM.hasCardOrnament())
        assertTrue(ThemeStyleOption.COSMIC_ORANGE.hasCardOrnament())
        assertTrue(ThemeStyleOption.MIDNIGHT_FOREST.hasCardOrnament())
        assertTrue(!ThemeStyleOption.MATERIAL3.hasCardOrnament())
        assertTrue(!ThemeStyleOption.GLASSMORPHISM.hasCardOrnament())
    }
}
