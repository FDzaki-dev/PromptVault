package com.elprompter.promptvault.ui.components

import androidx.compose.ui.graphics.luminance
import com.elprompter.promptvault.data.ThemeStyleOption
import com.elprompter.promptvault.ui.theme.depthSpecFor
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 1.0.104: matematika tata letak `SegmentedControl` (lebar sel, posisi kiri sel, regangan lensa). Murni JVM tanpa Compose;
 * perilaku seret/animasi lensa dan tampilan kedalaman hanya bisa diuji di HP.
 */
class SegmentedLayoutTest {

    @Test
    fun equalWidths_fillAvailableExactlyIncludingGaps() {
        for (available in listOf(300, 301, 302, 357, 1080)) {
            val widths = tabEqualWidths(available, gap = 4, count = 3)
            assertEquals("available=$available", available, widths.sum() + 4 * 2)
        }
    }

    @Test
    fun equalWidths_remainderGoesToLeftmostCellsOnePixelEach() {
        // 3 sel, celah 4: ruang = 301 - 8 = 293 -> 97 * 3 = 291, sisa 2 -> dua sel kiri 98.
        assertArrayEquals(intArrayOf(98, 98, 97), tabEqualWidths(301, gap = 4, count = 3))
    }

    @Test
    fun equalWidths_neverNegative_andEmptyForNoCells() {
        assertTrue(tabEqualWidths(5, gap = 4, count = 3).all { it >= 0 })
        assertEquals(0, tabEqualWidths(100, gap = 4, count = 0).size)
    }

    @Test
    fun cellLefts_equalLayout_areContiguousWithGap() {
        val widths = tabEqualWidths(301, gap = 4, count = 3)
        val lefts = tabCellLefts(widths, gap = 4, layoutWidth = 301)
        assertArrayEquals(intArrayOf(0, 102, 204), lefts)
    }

    @Test
    fun cellLefts_slackIsSharedAcrossCountPlusOneSpaces() {
        // total = 60 + 60 + 60 + 2 * 4 = 188; layout 200 -> sisa 12 -> 3 per celah tambahan (4 celah).
        val lefts = tabCellLefts(intArrayOf(60, 60, 60), gap = 4, layoutWidth = 200)
        assertArrayEquals(intArrayOf(3, 70, 137), lefts)
        // Jarak antar-sel tetap = celah + bagian sisa.
        assertEquals(7, lefts[1] - (lefts[0] + 60))
    }

    @Test
    fun cellLefts_overflowPacksCellsWithGapOnly() {
        val lefts = tabCellLefts(intArrayOf(120, 80, 150), gap = 4, layoutWidth = 120 + 80 + 150 + 8)
        assertArrayEquals(intArrayOf(0, 124, 208), lefts)
    }

    @Test
    fun cellLefts_emptyForNoCells() {
        assertEquals(0, tabCellLefts(IntArray(0), gap = 4, layoutWidth = 100).size)
    }

    @Test
    fun stretchFraction_isZeroAtRest_symmetric_andCapped() {
        assertEquals(0f, tabStretchFraction(0f), 0f)
        assertEquals(tabStretchFraction(900f), tabStretchFraction(-900f), 0f)
        val max = tabStretchFraction(1_000_000f)
        // Batch 1.0.112: puncak regangan lensa dari video contoh sekitar 24 persen; batas atas 26 persen.
        assertEquals(0.26f, max, 1e-6f)
        assertTrue(tabStretchFraction(1150f) in 0.20f..0.26f)
    }

    @Test
    fun deepWell_isDarkerAndMoreShaded_forEveryStyle() {
        for (style in ThemeStyleOption.entries) {
            val base = depthSpecFor(style)
            val deep = base.deepWell()
            assertTrue("$style wellDark", deep.wellDark.luminance() < base.wellDark.luminance())
            assertTrue("$style wellLight", deep.wellLight.luminance() < base.wellLight.luminance())
            assertEquals("$style insetShadow", 1f, deep.insetShadowAlpha, 0f)
            assertTrue("$style insetHighlight", deep.insetHighlightAlpha >= base.insetHighlightAlpha && deep.insetHighlightAlpha <= 1f)
            assertTrue("$style lipDark", deep.lipDarkAlpha >= base.lipDarkAlpha && deep.lipDarkAlpha <= 1f)
            assertTrue("$style lipLight", deep.lipLightAlpha >= base.lipLightAlpha && deep.lipLightAlpha <= 1f)
        }
    }

    @Test
    fun deepWell_keepsBarBodyAndShadowColors() {
        for (style in ThemeStyleOption.entries) {
            val base = depthSpecFor(style)
            val deep = base.deepWell()
            assertEquals("$style bodyHi", base.bodyHi, deep.bodyHi)
            assertEquals("$style bodyLo", base.bodyLo, deep.bodyLo)
            assertEquals("$style shadow", base.shadow, deep.shadow)
            assertEquals("$style highlight", base.highlight, deep.highlight)
        }
    }

    @Test
    fun flatBar_hasOneBodyColorAndNoBevelOrSheen_forEveryStyle() {
        for (style in ThemeStyleOption.entries) {
            val flat = depthSpecFor(style).flatBar()
            assertEquals("$style body", flat.bodyHi, flat.bodyLo)
            assertEquals("$style highlight", 0f, flat.highlightAlpha, 0f)
            assertEquals("$style sheen", 0f, flat.sheenAlpha, 0f)
            assertEquals("$style rimLight", 0f, flat.rimLightAlpha, 0f)
            assertEquals("$style rimDark", 0f, flat.rimDarkAlpha, 0f)
        }
    }

    @Test
    fun flatBar_keepsThemeShadowAndWellColors() {
        for (style in ThemeStyleOption.entries) {
            val base = depthSpecFor(style)
            val flat = base.flatBar()
            assertEquals("$style shadow", base.shadow, flat.shadow)
            assertEquals("$style shadowAlpha", base.shadowAlpha, flat.shadowAlpha, 0f)
            assertEquals("$style highlight color", base.highlight, flat.highlight)
            assertEquals("$style wellDark", base.wellDark, flat.wellDark)
            assertEquals("$style wellLight", base.wellLight, flat.wellLight)
        }
    }

    @Test
    fun flatBar_bodyIsLiftedSlightlyButStaysDarkEnoughForLabels() {
        for (style in ThemeStyleOption.entries) {
            val base = depthSpecFor(style)
            val flat = base.flatBar()
            assertTrue("$style lifted", flat.bodyHi.luminance() >= base.bodyHi.luminance())
            assertTrue("$style ceiling ${flat.bodyHi.luminance()}", flat.bodyHi.luminance() <= 0.07f)
        }
    }
}
