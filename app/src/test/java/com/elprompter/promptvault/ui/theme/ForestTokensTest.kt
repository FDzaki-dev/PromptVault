package com.elprompter.promptvault.ui.theme

import com.elprompter.promptvault.data.ThemeStyleOption
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** [Batch 1.0.43] Pure JVM: kontrak token Midnight Forest (sebaran, siluet pinus, tingkat ornamen kartu, batas alpha, profil sumur). */
class ForestTokensTest {

    @Test
    fun `scatter is deterministic for the same seed`() {
        val a = ForestTokens.scatter(ForestTokens.BACKDROP_STAR_COUNT, ForestTokens.BACKDROP_STAR_SEED)
        val b = ForestTokens.scatter(ForestTokens.BACKDROP_STAR_COUNT, ForestTokens.BACKDROP_STAR_SEED)
        assertArrayEquals(a, b, 0f)
    }

    @Test
    fun `scatter has two values per point and all stay inside the unit square`() {
        val field = ForestTokens.scatter(ForestTokens.BACKDROP_FIREFLY_COUNT, ForestTokens.BACKDROP_FIREFLY_SEED)
        assertEquals(ForestTokens.BACKDROP_FIREFLY_COUNT * 2, field.size)
        for (v in field) {
            assertTrue("nilai $v di luar rentang 0 sampai kurang dari 1", v >= 0f && v < 1f)
        }
    }

    @Test
    fun `different seeds give different fields`() {
        assertFalse(ForestTokens.scatter(40, 1).contentEquals(ForestTokens.scatter(40, 2)))
    }

    @Test
    fun `non positive count gives an empty field`() {
        assertEquals(0, ForestTokens.scatter(0, 5).size)
        assertEquals(0, ForestTokens.scatter(-3, 5).size)
    }

    @Test
    fun `fireflies spread over both halves of the screen`() {
        val field = ForestTokens.scatter(ForestTokens.BACKDROP_FIREFLY_COUNT, ForestTokens.BACKDROP_FIREFLY_SEED)
        var left = 0
        var right = 0
        var i = 0
        while (i < field.size) {
            if (field[i] < 0.5f) left++ else right++
            i += 2
        }
        assertTrue("kunang-kunang hanya di satu sisi: $left kiri, $right kanan", left >= 3 && right >= 3)
    }

    @Test
    fun `star tiers always add up to the count and keep a bright star`() {
        for (count in 0..200) {
            val t = ForestTokens.starTierCounts(count)
            assertEquals("jumlah $count", count, t.tiny + t.bright)
            assertTrue(t.tiny >= 0 && t.bright >= 0)
            if (count > 0) assertTrue("tanpa bintang terang di $count", t.bright >= 1)
        }
        assertEquals(0, ForestTokens.starTierCounts(-5).tiny + ForestTokens.starTierCounts(-5).bright)
    }

    @Test
    fun `pine heights stay inside the silhouette range and are deterministic`() {
        val a = ForestTokens.pineHeights(14, 11)
        val b = ForestTokens.pineHeights(14, 11)
        assertEquals(14, a.size)
        assertArrayEquals(a, b, 0f)
        for (v in a) {
            assertTrue("tinggi $v di luar rentang", v >= ForestTokens.MIN_PINE_HEIGHT_FRACTION && v < 1f)
        }
        assertTrue("semua pohon sama tinggi", a.max() - a.min() > 0.05f)
    }

    @Test
    fun `non positive pine count gives no trees`() {
        assertEquals(0, ForestTokens.pineHeights(0, 3).size)
        assertEquals(0, ForestTokens.pineHeights(-4, 3).size)
    }

    @Test
    fun `pine count follows the screen width with a floor of three`() {
        assertEquals(14, ForestTokens.pineCount(390f, 28f))
        assertEquals(10, ForestTokens.pineCount(390f, 39f))
        assertEquals(7, ForestTokens.pineCount(390f, 56f))
        assertEquals(3, ForestTokens.pineCount(50f, 56f))
        assertEquals(3, ForestTokens.pineCount(0f, 28f))
        assertEquals(3, ForestTokens.pineCount(390f, 0f))
    }

    @Test
    fun `zone fraction maps the unit range and clamps outside it`() {
        assertEquals(0.36f, ForestTokens.zoneFraction(0f, 0.36f, 0.94f), 0.0001f)
        assertEquals(0.94f, ForestTokens.zoneFraction(1f, 0.36f, 0.94f), 0.0001f)
        assertEquals(0.65f, ForestTokens.zoneFraction(0.5f, 0.36f, 0.94f), 0.0001f)
        assertEquals(0.36f, ForestTokens.zoneFraction(-2f, 0.36f, 0.94f), 0.0001f)
        assertEquals(0.94f, ForestTokens.zoneFraction(7f, 0.36f, 0.94f), 0.0001f)
    }

    @Test
    fun `quadratic curve hits its end points and midpoint`() {
        assertEquals(2f, ForestTokens.quadAt(0f, 2f, 9f, 6f), 0.0001f)
        assertEquals(6f, ForestTokens.quadAt(1f, 2f, 9f, 6f), 0.0001f)
        assertEquals(5f, ForestTokens.quadAt(0.5f, 0f, 10f, 0f), 0.0001f)
    }

    @Test
    fun `quadratic tangent follows the curve direction`() {
        assertEquals(0f, ForestTokens.quadTangentRad(0.4f, 0f, 0f, 5f, 0f, 10f, 0f), 0.0001f)
        assertEquals((Math.PI / 2).toFloat(), ForestTokens.quadTangentRad(0.7f, 0f, 0f, 0f, 5f, 0f, 10f), 0.0001f)
        assertEquals(Math.PI.toFloat(), Math.abs(ForestTokens.quadTangentRad(0.5f, 10f, 0f, 5f, 0f, 0f, 0f)), 0.0001f)
    }

    @Test
    fun `card ornament level depends on card size`() {
        assertEquals(ForestTokens.CardOrnamentLevel.NONE, ForestTokens.cardOrnamentLevel(0f, 100f))
        assertEquals(ForestTokens.CardOrnamentLevel.NONE, ForestTokens.cardOrnamentLevel(-1f, 100f))
        assertEquals(ForestTokens.CardOrnamentLevel.NONE, ForestTokens.cardOrnamentLevel(300f, 20f))
        assertEquals(ForestTokens.CardOrnamentLevel.GLOW, ForestTokens.cardOrnamentLevel(300f, 40f))
        assertEquals(ForestTokens.CardOrnamentLevel.GLOW, ForestTokens.cardOrnamentLevel(150f, 80f))
        assertEquals(ForestTokens.CardOrnamentLevel.FULL, ForestTokens.cardOrnamentLevel(160f, 52f))
        assertEquals(ForestTokens.CardOrnamentLevel.FULL, ForestTokens.cardOrnamentLevel(360f, 120f))
    }

    @Test
    fun `sprite pixel size rounds up and never reaches zero`() {
        assertEquals(140, ForestTokens.spritePx(140f, 1f))
        assertEquals(385, ForestTokens.spritePx(140f, 2.75f))
        assertEquals(1, ForestTokens.spritePx(0f, 3f))
        assertEquals(1, ForestTokens.spritePx(-5f, 3f))
    }

    @Test
    fun `alpha ceilings keep secondary text readable`() {
        // Batas dihitung WCAG terhadap ForestTextSecondary (lihat KDoc-nya): naik = hitung ulang kontras.
        assertTrue(ForestTokens.MOON_ALPHA in 0.01f..0.14f)
        assertTrue(ForestTokens.MOON_HALO_ALPHA in 0.01f..0.10f)
        assertTrue(ForestTokens.MOON_TERMINATOR_ALPHA in 0.01f..0.40f)
        assertTrue(ForestTokens.CANOPY_GLOW_ALPHA in 0.01f..0.12f)
        assertTrue(ForestTokens.MIST_ALPHA in 0.01f..0.07f)
        assertTrue(ForestTokens.FIREFLY_HALO_ALPHA in 0.01f..0.08f)
        assertTrue(ForestTokens.CARD_GLOW_ALPHA in 0.01f..0.10f)
        assertTrue(ForestTokens.CARD_LEAF_ALPHA in 0.01f..0.14f)
        assertTrue(ForestTokens.CARD_TREE_ALPHA in 0.01f..0.14f)
    }

    @Test
    fun `forest layers get darker as they get closer`() {
        assertTrue(ForestTokens.FAR_RIDGE_ALPHA < ForestTokens.MID_RIDGE_ALPHA)
        assertTrue(ForestTokens.MID_RIDGE_ALPHA < ForestTokens.NEAR_RIDGE_ALPHA)
        assertTrue(ForestTokens.NEAR_RIDGE_ALPHA <= 1f)
    }

    @Test
    fun `card sprites hold the vine and the mini pines`() {
        assertTrue(ForestTokens.CARD_SPRITE_WIDTH_DP >= ForestTokens.VINE_EXTENT_X_DP + 16f)
        assertTrue(ForestTokens.CARD_SPRITE_HEIGHT_DP >= ForestTokens.VINE_EXTENT_Y_DP + 16f)
        assertTrue(ForestTokens.CARD_SPRITE_WIDTH_DP >= ForestTokens.CARD_GLOW_RADIUS_DP)
        assertTrue(ForestTokens.CARD_SPRITE_HEIGHT_DP >= ForestTokens.CARD_GLOW_RADIUS_DP)
        assertTrue(ForestTokens.TREELINE_SPRITE_HEIGHT_DP >= ForestTokens.TREELINE_MAX_TREE_DP)
        // Pohon tidak boleh lebih tinggi dari kartu terpendek yang masih diberi ornamen penuh.
        assertTrue(ForestTokens.TREELINE_MAX_TREE_DP < ForestTokens.CARD_ORNAMENT_FULL_MIN_HEIGHT_DP)
    }

    @Test
    fun `sprites are small enough to stay a negligible cache`() {
        // Anggaran memori sprite (ARGB_8888, densitas 4x terburuk) tetap di bawah 2 MB total.
        val density = 4f
        val glow = ForestTokens.spritePx(ForestTokens.CARD_GLOW_RADIUS_DP, density).toLong()
        val bytes = 4L * (
            glow * glow +
                ForestTokens.spritePx(ForestTokens.CARD_SPRITE_WIDTH_DP, density).toLong() * ForestTokens.spritePx(ForestTokens.CARD_SPRITE_HEIGHT_DP, density) +
                ForestTokens.spritePx(ForestTokens.TREELINE_SPRITE_WIDTH_DP, density).toLong() * ForestTokens.spritePx(ForestTokens.TREELINE_SPRITE_HEIGHT_DP, density)
            )
        assertTrue("sprite $bytes byte", bytes < 2_000_000L)
    }

    @Test
    fun `forest well sits between neumorphism and cupertino`() {
        val neo = InsetWellTokens.profile(ThemeStyleOption.NEUMORPHISM)
        val forest = InsetWellTokens.profile(ThemeStyleOption.MIDNIGHT_FOREST)
        val cup = InsetWellTokens.profile(ThemeStyleOption.CUPERTINO)
        assertTrue(neo.depthDp > forest.depthDp && forest.depthDp > cup.depthDp)
        val neoCard = InsetWellTokens.cardProfile(ThemeStyleOption.NEUMORPHISM)
        val forestCard = InsetWellTokens.cardProfile(ThemeStyleOption.MIDNIGHT_FOREST)
        val cupCard = InsetWellTokens.cardProfile(ThemeStyleOption.CUPERTINO)
        assertTrue(neoCard.depthDp > forestCard.depthDp && forestCard.depthDp > cupCard.depthDp)
        assertTrue(neoCard.shadowAlpha > forestCard.shadowAlpha && forestCard.shadowAlpha > cupCard.shadowAlpha)
    }
}
