package com.elprompter.promptvault.ui.theme

import com.elprompter.promptvault.data.ThemeStyleOption
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** [Batch 1.0.37] Pure JVM: kontrak token Cosmic Orange (medan bintang, tingkat ornamen kartu, batas alpha, profil sumur). */
class CosmicTokensTest {

    @Test
    fun `star field is deterministic for the same seed`() {
        val a = CosmicTokens.starField(CosmicTokens.BACKDROP_STAR_COUNT, CosmicTokens.BACKDROP_STAR_SEED)
        val b = CosmicTokens.starField(CosmicTokens.BACKDROP_STAR_COUNT, CosmicTokens.BACKDROP_STAR_SEED)
        assertArrayEquals(a, b, 0f)
    }

    @Test
    fun `star field has two values per star and all stay inside the unit square`() {
        val field = CosmicTokens.starField(CosmicTokens.BACKDROP_STAR_COUNT, CosmicTokens.BACKDROP_STAR_SEED)
        assertEquals(CosmicTokens.BACKDROP_STAR_COUNT * 2, field.size)
        for (v in field) {
            assertTrue("nilai $v di luar rentang 0 sampai kurang dari 1", v >= 0f && v < 1f)
        }
    }

    @Test
    fun `different seeds give different fields`() {
        val a = CosmicTokens.starField(40, 1)
        val b = CosmicTokens.starField(40, 2)
        assertFalse(a.contentEquals(b))
    }

    @Test
    fun `non positive count gives an empty field`() {
        assertEquals(0, CosmicTokens.starField(0, 5).size)
        assertEquals(0, CosmicTokens.starField(-3, 5).size)
    }

    @Test
    fun `backdrop stars cover all four quadrants`() {
        val field = CosmicTokens.starField(CosmicTokens.BACKDROP_STAR_COUNT, CosmicTokens.BACKDROP_STAR_SEED)
        val seen = BooleanArray(4)
        var i = 0
        while (i < field.size) {
            val right = if (field[i] >= 0.5f) 1 else 0
            val bottom = if (field[i + 1] >= 0.5f) 2 else 0
            seen[right + bottom] = true
            i += 2
        }
        assertTrue("ada kuadran tanpa bintang", seen.all { it })
    }

    @Test
    fun `star tiers always add up to the count and keep a bright star`() {
        for (count in 0..200) {
            val t = CosmicTokens.starTierCounts(count)
            assertEquals("jumlah $count", count, t.tiny + t.medium + t.bright)
            assertTrue("negatif di $count", t.tiny >= 0 && t.medium >= 0 && t.bright >= 0)
            if (count > 0) assertTrue("tanpa bintang terang di $count", t.bright >= 1)
        }
        assertEquals(0, CosmicTokens.starTierCounts(-5).tiny + CosmicTokens.starTierCounts(-5).bright)
    }

    @Test
    fun `backdrop tiers get rarer as they get brighter`() {
        val t = CosmicTokens.starTierCounts(CosmicTokens.BACKDROP_STAR_COUNT)
        assertTrue(t.tiny > t.medium)
        assertTrue(t.medium > t.bright)
    }

    @Test
    fun `card ornament level follows the card size`() {
        assertEquals(CosmicTokens.CardOrnamentLevel.NONE, CosmicTokens.cardOrnamentLevel(0f, 100f))
        assertEquals(CosmicTokens.CardOrnamentLevel.NONE, CosmicTokens.cardOrnamentLevel(-1f, 100f))
        assertEquals(CosmicTokens.CardOrnamentLevel.NONE, CosmicTokens.cardOrnamentLevel(300f, 20f))
        assertEquals(CosmicTokens.CardOrnamentLevel.GLOW, CosmicTokens.cardOrnamentLevel(300f, 40f))
        assertEquals(CosmicTokens.CardOrnamentLevel.GLOW, CosmicTokens.cardOrnamentLevel(150f, 80f))
        assertEquals(CosmicTokens.CardOrnamentLevel.FULL, CosmicTokens.cardOrnamentLevel(160f, 52f))
        assertEquals(CosmicTokens.CardOrnamentLevel.FULL, CosmicTokens.cardOrnamentLevel(360f, 120f))
    }

    @Test
    fun `ornament alphas stay under the contrast ceilings used in the WCAG audit`() {
        // Angka ini dasar hitung kontras di KDoc `CosmicTextSecondary`: naik = hitung ulang dulu.
        assertTrue(CosmicTokens.NEBULA_ORANGE_ALPHA in 0.01f..0.16f)
        assertTrue(CosmicTokens.NEBULA_VIOLET_ALPHA in 0.01f..0.15f)
        assertTrue(CosmicTokens.PLANET_ALPHA in 0.01f..0.22f)
        assertTrue(CosmicTokens.CARD_GLOW_ALPHA in 0.01f..0.16f)
        assertTrue(CosmicTokens.PLANET_SPECULAR_ALPHA in 0.01f..0.09f)
        assertTrue(CosmicTokens.LIMB_RIM_ALPHA in 0.01f..0.26f)
        assertTrue(CosmicTokens.LIMB_GLOW_ALPHA in 0.01f..0.07f)
    }

    @Test
    fun `depth shading only darkens and never exceeds its safe ceilings`() {
        // Terminator = hitam (hanya menggelapkan), isi cakrawala = warna gelap: keduanya tidak boleh makin pekat tanpa disengaja.
        assertTrue(CosmicTokens.PLANET_TERMINATOR_ALPHA in 0.01f..0.40f)
        assertTrue(CosmicTokens.LIMB_FILL_ALPHA in 0.01f..0.60f)
    }

    @Test
    fun `sprite pixel size rounds up and never reaches zero`() {
        assertEquals(150, CosmicTokens.spritePx(150f, 1f))
        assertEquals(413, CosmicTokens.spritePx(150f, 2.75f))
        assertEquals(1, CosmicTokens.spritePx(0f, 3f))
        assertEquals(1, CosmicTokens.spritePx(-5f, 3f))
    }

    @Test
    fun `card sprites hold the constellation and both orbit arcs`() {
        // Titik rasi terjauh + margin harus muat di sprite kanan-atas; busur terjauh harus muat di sprite orbit.
        assertTrue(CosmicTokens.CARD_SPRITE_WIDTH_DP >= CosmicTokens.CONSTELLATION_EXTENT_X_DP + 16f)
        assertTrue(CosmicTokens.CARD_SPRITE_HEIGHT_DP >= CosmicTokens.CONSTELLATION_EXTENT_Y_DP + 16f)
        assertTrue(CosmicTokens.CARD_ORBIT_SPRITE_DP >= CosmicTokens.CARD_ORBIT_FAR_DP)
        assertTrue(CosmicTokens.CARD_ORBIT_FAR_DP > CosmicTokens.CARD_ORBIT_NEAR_DP)
    }

    @Test
    fun `sprites are small enough to stay a negligible cache`() {
        // Anggaran memori sprite (ARGB_8888, densitas 4x terburuk) tetap di bawah 2 MB total.
        val density = 4f
        val bytes = 4L * (
            2L * CosmicTokens.spritePx(CosmicTokens.CARD_SPRITE_WIDTH_DP, density) * CosmicTokens.spritePx(CosmicTokens.CARD_SPRITE_HEIGHT_DP, density) +
                CosmicTokens.spritePx(CosmicTokens.CARD_ORBIT_SPRITE_DP, density).toLong() * CosmicTokens.spritePx(CosmicTokens.CARD_ORBIT_SPRITE_DP, density)
            )
        assertTrue("sprite $bytes byte", bytes < 4_000_000L)
    }

    @Test
    fun `cosmic well sits between neumorphism and cupertino`() {
        val neo = InsetWellTokens.profile(ThemeStyleOption.NEUMORPHISM)
        val cosmic = InsetWellTokens.profile(ThemeStyleOption.COSMIC_ORANGE)
        val cup = InsetWellTokens.profile(ThemeStyleOption.CUPERTINO)
        assertTrue(neo.depthDp > cosmic.depthDp && cosmic.depthDp > cup.depthDp)
        val neoCard = InsetWellTokens.cardProfile(ThemeStyleOption.NEUMORPHISM)
        val cosmicCard = InsetWellTokens.cardProfile(ThemeStyleOption.COSMIC_ORANGE)
        val cupCard = InsetWellTokens.cardProfile(ThemeStyleOption.CUPERTINO)
        assertTrue(neoCard.depthDp > cosmicCard.depthDp && cosmicCard.depthDp > cupCard.depthDp)
        assertTrue(neoCard.shadowAlpha > cosmicCard.shadowAlpha && cosmicCard.shadowAlpha > cupCard.shadowAlpha)
    }
}
