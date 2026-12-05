package com.elprompter.promptvault.ui.theme

import com.elprompter.promptvault.data.ThemeStyleOption
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** [Batch 1.0.100] Tes fungsi/angka murni tema Burgundy Frost ([BurgundyTokens]) + posisinya di enum dan profil sumur. */
class BurgundyTokensTest {

    @Test
    fun `scatter is deterministic bounded and sized by count`() {
        val a = BurgundyTokens.scatter(14, 3141)
        assertEquals(28, a.size)
        assertArrayEquals(a, BurgundyTokens.scatter(14, 3141), 0f)
        for (v in a) assertTrue("nilai $v di luar rentang 0 sampai kurang dari 1", v >= 0f && v < 1f)
        assertTrue(!a.contentEquals(BurgundyTokens.scatter(14, 3142)))
        assertEquals(0, BurgundyTokens.scatter(0, 3).size)
        assertEquals(0, BurgundyTokens.scatter(-2, 3).size)
    }

    @Test
    fun `stripe count covers the width and is zero for invalid input`() {
        assertEquals(29, BurgundyTokens.stripeCount(390f, 14f))
        assertEquals(2, BurgundyTokens.stripeCount(10f, 14f))
        assertEquals(0, BurgundyTokens.stripeCount(0f, 14f))
        assertEquals(0, BurgundyTokens.stripeCount(390f, 0f))
    }

    @Test
    fun `arcade count follows the width with a floor of three`() {
        assertEquals(6, BurgundyTokens.arcadeCount(390f, 72f))
        assertEquals(5, BurgundyTokens.arcadeCount(390f, 96f))
        assertEquals(3, BurgundyTokens.arcadeCount(100f, 96f))
        assertEquals(3, BurgundyTokens.arcadeCount(0f, 72f))
        assertEquals(3, BurgundyTokens.arcadeCount(390f, 0f))
    }

    @Test
    fun `arch rise is a half ellipse that meets at the joins`() {
        // lebar 300, 3 lengkung -> lebar 100 per lengkung, tinggi 40
        assertEquals(40f, BurgundyTokens.archRise(50f, 300f, 3, 40f), 0.001f)
        assertEquals(40f, BurgundyTokens.archRise(250f, 300f, 3, 40f), 0.001f)
        assertEquals(0f, BurgundyTokens.archRise(100f, 300f, 3, 40f), 0.001f)
        assertEquals(0f, BurgundyTokens.archRise(0f, 300f, 3, 40f), 0.001f)
        var x = 0f
        while (x <= 300f) {
            val r = BurgundyTokens.archRise(x, 300f, 3, 40f)
            assertTrue("rise $r di luar [0, tinggi]", r >= 0f && r <= 40f)
            x += 3f
        }
        assertEquals(0f, BurgundyTokens.archRise(10f, 0f, 3, 40f), 0f)
        assertEquals(0f, BurgundyTokens.archRise(10f, 300f, 0, 40f), 0f)
        assertEquals(0f, BurgundyTokens.archRise(-1f, 300f, 3, 40f), 0f)
        assertEquals(0f, BurgundyTokens.archRise(301f, 300f, 3, 40f), 0f)
    }

    @Test
    fun `rosette angles are evenly spaced around the full circle`() {
        assertEquals(0f, BurgundyTokens.rosetteAngleRad(0, 12), 0.0001f)
        assertEquals((Math.PI / 6).toFloat(), BurgundyTokens.rosetteAngleRad(1, 12), 0.0001f)
        assertEquals((2 * Math.PI * 11 / 12).toFloat(), BurgundyTokens.rosetteAngleRad(11, 12), 0.0001f)
        assertEquals(0f, BurgundyTokens.rosetteAngleRad(3, 0), 0f)
    }

    @Test
    fun `crest rays fan from the top right corner toward the lower left`() {
        assertEquals(Math.toRadians(94.0).toFloat(), BurgundyTokens.crestRayAngleRad(0, 7), 0.0001f)
        assertEquals(Math.toRadians(176.0).toFloat(), BurgundyTokens.crestRayAngleRad(6, 7), 0.0001f)
        assertEquals(Math.toRadians(135.0).toFloat(), BurgundyTokens.crestRayAngleRad(0, 1), 0.0001f)
        for (i in 0 until 6) assertTrue(BurgundyTokens.crestRayAngleRad(i, 7) < BurgundyTokens.crestRayAngleRad(i + 1, 7))
    }

    @Test
    fun `card ornament level follows the card size`() {
        assertEquals(BurgundyTokens.CardOrnamentLevel.NONE, BurgundyTokens.cardOrnamentLevel(300f, 27f))
        assertEquals(BurgundyTokens.CardOrnamentLevel.NONE, BurgundyTokens.cardOrnamentLevel(0f, 100f))
        assertEquals(BurgundyTokens.CardOrnamentLevel.CREST, BurgundyTokens.cardOrnamentLevel(120f, 80f))
        assertEquals(BurgundyTokens.CardOrnamentLevel.CREST, BurgundyTokens.cardOrnamentLevel(300f, 40f))
        assertEquals(BurgundyTokens.CardOrnamentLevel.FULL, BurgundyTokens.cardOrnamentLevel(300f, 80f))
    }

    @Test
    fun `sprite size rounds up and never drops below one pixel`() {
        assertEquals(264, BurgundyTokens.spritePx(96f, 2.75f))
        assertEquals(1, BurgundyTokens.spritePx(0f, 2.75f))
        assertEquals(1, BurgundyTokens.spritePx(-5f, 3f))
    }

    @Test
    fun `burgundy frost keeps its slot and has the card well profile`() {
        assertEquals(ThemeStyleOption.BURGUNDY_FROST.ordinal + 1, ThemeStyleOption.SAKURA_MIDNIGHT.ordinal)
        assertEquals(ThemeStyleOption.BURGUNDY_FROST, ThemeStyleOption.valueOf("BURGUNDY_FROST"))
        assertTrue(InsetWellTokens.cardProfile(ThemeStyleOption.BURGUNDY_FROST).depthDp > InsetWellTokens.profile(ThemeStyleOption.BURGUNDY_FROST).depthDp)
        assertTrue(ThemeStyleOption.BURGUNDY_FROST.hasCardOrnament())
    }
}
