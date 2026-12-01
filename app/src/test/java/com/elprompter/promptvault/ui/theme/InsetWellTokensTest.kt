package com.elprompter.promptvault.ui.theme

import com.elprompter.promptvault.data.ThemeStyleOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** [Batch 1.0.33, +1.0.35, +1.0.44] Pure JVM: kontrak token sumur (kekuatan per gaya, profil kartu/tekan, pembatasan ukuran, parameter blur). */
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
    fun `card profile is stronger than control profile in every style`() {
        for (style in ThemeStyleOption.values()) {
            val control = InsetWellTokens.profile(style)
            val card = InsetWellTokens.cardProfile(style)
            assertTrue("$style kartu harus lebih dalam", card.depthDp > control.depthDp)
            assertTrue("$style bayangan kartu harus lebih pekat", card.shadowAlpha > control.shadowAlpha && card.shadowAlpha <= 1f)
            assertTrue("$style rim kartu harus lebih terang", card.rimAlpha > control.rimAlpha && card.rimAlpha <= 1f)
            assertTrue("$style alas kartu harus lebih terang dari kontrol", card.floorLiftAlpha > control.floorLiftAlpha)
        }
    }

    @Test
    fun `card floor lift stays under the text contrast ceiling`() {
        // 0.12 di fill 0xFF181A20 -> alas ~0xFF34353B: teks sekunder 0xFFC1C5CD tetap ~7:1 (WCAG AAA).
        for (style in ThemeStyleOption.values()) {
            val card = InsetWellTokens.cardProfile(style)
            assertTrue("$style alas terlalu terang", card.floorLiftAlpha <= 0.12f)
            assertTrue("$style alas harus lebih redup dari rim", card.floorLiftAlpha < card.rimAlpha)
        }
    }

    @Test
    fun `card profile keeps the style ordering`() {
        val order = listOf(
            ThemeStyleOption.NEUMORPHISM,
            ThemeStyleOption.GLASSMORPHISM,
            ThemeStyleOption.MATERIAL3,
            ThemeStyleOption.CUPERTINO
        ).map { InsetWellTokens.cardProfile(it) }
        for (i in 0 until order.size - 1) {
            assertTrue(order[i].depthDp > order[i + 1].depthDp)
            assertTrue(order[i].shadowAlpha > order[i + 1].shadowAlpha)
            assertTrue(order[i].rimAlpha > order[i + 1].rimAlpha)
            assertTrue(order[i].floorLiftAlpha > order[i + 1].floorLiftAlpha)
        }
    }

    @Test
    fun `card depth is clamped on a short card`() {
        assertEquals(8.4f, InsetWellTokens.effectiveDepthPx(15f, 100f, 20f), 0.0001f)
    }

    @Test
    fun `press profile is shallower than card and has no floor lift`() {
        for (style in ThemeStyleOption.values()) {
            val card = InsetWellTokens.cardProfile(style)
            val press = InsetWellTokens.pressProfile(style)
            assertEquals("$style kedalaman tekan", card.depthDp * InsetWellTokens.PRESS_DEPTH_FRACTION, press.depthDp, 0.0001f)
            assertTrue("$style tekan lebih dangkal", press.depthDp < card.depthDp)
            assertEquals("$style alas tidak diangkat saat tekan", 0f, press.floorLiftAlpha, 0f)
            assertEquals("$style bayangan sama", card.shadowAlpha, press.shadowAlpha, 0f)
            assertEquals("$style rim sama", card.rimAlpha, press.rimAlpha, 0f)
        }
        assertTrue(InsetWellTokens.PRESS_FLOOR_DARKEN_ALPHA > 0f && InsetWellTokens.PRESS_FLOOR_DARKEN_ALPHA < 0.4f)
    }

    @Test
    fun `rim band is thinner than the shadow band`() {
        assertEquals(4.5f, InsetWellTokens.rimDepthPx(10f), 0.0001f)
        assertTrue(InsetWellTokens.rimDepthPx(10f) < 10f)
    }

    @Test
    fun `blur path offsets and radii follow the depth`() {
        assertEquals(3f, InsetWellTokens.shadowOffsetPx(10f), 0.0001f)
        assertEquals(6f, InsetWellTokens.shadowBlurPx(10f), 0.0001f)
        assertEquals(1.6f, InsetWellTokens.rimOffsetPx(10f), 0.0001f)
        assertEquals(2.5f, InsetWellTokens.rimBlurPx(10f), 0.0001f)
    }

    @Test
    fun `blur radius never drops below one pixel`() {
        assertEquals(InsetWellTokens.MIN_BLUR_PX, InsetWellTokens.shadowBlurPx(0.5f), 0f)
        assertEquals(InsetWellTokens.MIN_BLUR_PX, InsetWellTokens.rimBlurPx(0.5f), 0f)
        assertTrue(InsetWellTokens.MIN_BLUR_PX > 0f)
    }

    @Test
    fun `blur rim is shallower than the blur shadow in every style`() {
        for (style in ThemeStyleOption.values()) {
            val depth = InsetWellTokens.cardProfile(style).depthDp
            val shadowReach = InsetWellTokens.shadowOffsetPx(depth) + InsetWellTokens.shadowBlurPx(depth)
            val rimReach = InsetWellTokens.rimOffsetPx(depth) + InsetWellTokens.rimBlurPx(depth)
            assertTrue("$style rim harus lebih tipis dari bayangan", rimReach < shadowReach)
        }
    }

    @Test
    fun `blur alpha gain keeps edge strength and is capped at one`() {
        assertEquals(0.575f, InsetWellTokens.blurShadowAlpha(0.5f), 0.0001f)
        assertEquals(0.418f, InsetWellTokens.blurRimAlpha(0.38f), 0.0001f)
        for (style in ThemeStyleOption.values()) {
            val p = InsetWellTokens.cardProfile(style)
            assertTrue("$style bayangan blur >= profil", InsetWellTokens.blurShadowAlpha(p.shadowAlpha) >= p.shadowAlpha)
            assertTrue("$style bayangan blur <= 1", InsetWellTokens.blurShadowAlpha(p.shadowAlpha) <= 1f)
            assertTrue("$style rim blur >= profil", InsetWellTokens.blurRimAlpha(p.rimAlpha) >= p.rimAlpha)
            assertTrue("$style rim blur <= 1", InsetWellTokens.blurRimAlpha(p.rimAlpha) <= 1f)
        }
    }

    @Test
    fun `frame margin keeps the blurred frame edge outside the shape`() {
        val depth = 12f
        val margin = InsetWellTokens.frameMarginPx(depth)
        assertTrue(margin >= InsetWellTokens.shadowOffsetPx(depth) + 3f * InsetWellTokens.shadowBlurPx(depth))
        assertTrue(margin > InsetWellTokens.rimOffsetPx(depth) + 3f * InsetWellTokens.rimBlurPx(depth))
    }

    @Test
    fun `blur path is disabled on every released API level`() {
        // Batch 1.0.46: blur nyata hanya menambah lag di device; compileSdk/targetSdk proyek = 36.
        assertTrue(InsetWellTokens.BLUR_MIN_SDK > 36)
    }
}
