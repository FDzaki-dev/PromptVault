package com.elprompter.promptvault.ui.theme

import com.elprompter.promptvault.data.ThemeStyleOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** [Batch 1.0.33] Pure JVM: kontrak token sumur (kekuatan per gaya, pembatasan ukuran). */
class InsetWellTokensTest {

    @Test
    fun `every theme style has a usable profile`() {
        for (style in ThemeStyleOption.values()) {
            val p = InsetWellTokens.profile(style)
            assertTrue("$style depth", p.depthDp > 0f)
            assertTrue("$style shadow", p.shadowAlpha > 0f && p.shadowAlpha <= 1f)
            assertTrue("$style rim", p.rimAlpha > 0f && p.rimAlpha <= 1f)
            assertTrue("$style floor", p.floorLiftAlpha >= 0f && p.floorLiftAlpha < 0.10f)
        }
    }

    @Test
    fun `well never blends in - rim stays visible and floor lift stays small`() {
        for (style in ThemeStyleOption.values()) {
            val p = InsetWellTokens.profile(style)
            assertTrue("$style rim terlalu redup", p.rimAlpha >= 0.10f)
            assertTrue("$style shadow terlalu lemah", p.shadowAlpha >= 0.40f)
            assertTrue("$style alas terlalu terang dibanding rim", p.floorLiftAlpha < p.rimAlpha)
        }
    }

    @Test
    fun `neumorphism is deepest and cupertino is subtlest`() {
        val order = listOf(
            ThemeStyleOption.NEUMORPHISM,
            ThemeStyleOption.GLASSMORPHISM,
            ThemeStyleOption.MATERIAL3,
            ThemeStyleOption.CUPERTINO
        ).map { InsetWellTokens.profile(it) }
        for (i in 0 until order.size - 1) {
            assertTrue(order[i].depthDp > order[i + 1].depthDp)
            assertTrue(order[i].shadowAlpha > order[i + 1].shadowAlpha)
            assertTrue(order[i].rimAlpha > order[i + 1].rimAlpha)
        }
    }

    @Test
    fun `depth is clamped by the smallest side`() {
        assertEquals(1.68f, InsetWellTokens.effectiveDepthPx(30f, 100f, 4f), 0.0001f)
        assertEquals(30f, InsetWellTokens.effectiveDepthPx(30f, 400f, 200f), 0.0001f)
        assertEquals(42f, InsetWellTokens.effectiveDepthPx(60f, 100f, 100f), 0.0001f)
    }

    @Test
    fun `invalid sizes give zero depth`() {
        assertEquals(0f, InsetWellTokens.effectiveDepthPx(0f, 100f, 100f), 0f)
        assertEquals(0f, InsetWellTokens.effectiveDepthPx(10f, 0f, 100f), 0f)
        assertEquals(0f, InsetWellTokens.effectiveDepthPx(10f, 100f, -1f), 0f)
    }

    @Test
    fun `card well is deeper than a control well but stays clamped`() {
        assertTrue(InsetWellTokens.CARD_DEPTH_SCALE > 1f && InsetWellTokens.CARD_DEPTH_SCALE <= 2f)
        for (style in ThemeStyleOption.values()) {
            val base = InsetWellTokens.profile(style).depthDp
            val card = InsetWellTokens.effectiveDepthPx(base * InsetWellTokens.CARD_DEPTH_SCALE, 400f, 300f)
            assertTrue("$style kartu harus lebih dalam", card > base)
        }
        assertEquals(8.4f, InsetWellTokens.effectiveDepthPx(15f, 100f, 20f), 0.0001f)
    }

    @Test
    fun `rim band is thinner than the shadow band`() {
        assertEquals(4.5f, InsetWellTokens.rimDepthPx(10f), 0.0001f)
        assertTrue(InsetWellTokens.rimDepthPx(10f) < 10f)
    }
}
