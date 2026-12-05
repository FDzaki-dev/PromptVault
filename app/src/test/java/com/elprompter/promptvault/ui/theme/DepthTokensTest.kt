package com.elprompter.promptvault.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.compositeOver
import com.elprompter.promptvault.data.ThemeStyleOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 1.0.70: invarian spesifikasi kedalaman (`Depth.kt`) per gaya tema. Murni JVM (tanpa Android).
 * Kontras dihitung di titik TERTERANG badan: `bodyHi` + kilau radial (`highlight` x `sheenAlpha`), rumus WCAG.
 */
class DepthTokensTest {

    private data class Palette(val secondary: Color, val accents: List<Color>)

    private val neutral = Palette(
        secondary = Color(0xFFC1C5CD),
        accents = listOf(Color(0xFF8BD0AD), Color(0xFFC9A7D2), Color(0xFFDAC881), Color(0xFFE4978B))
    )

    private fun palette(style: ThemeStyleOption): Palette = when (style) {
        ThemeStyleOption.CUPERTINO -> Palette(neutral.secondary, listOf(Color(0xFF80B7EF), Color(0xFF77CCEE), Color(0xFFF2B85F), Color(0xFFF08B84)))
        ThemeStyleOption.NEUMORPHISM -> Palette(neutral.secondary, listOf(Color(0xFF4BC2D2), Color(0xFF7FC5BC), Color(0xFFEAB980), Color(0xFFE4978B)))
        ThemeStyleOption.GLASSMORPHISM -> Palette(neutral.secondary, listOf(Color(0xFFA8D8EA), Color(0xFF8FE3D9), Color(0xFFC3B8EA), Color(0xFFE4978B)))
        ThemeStyleOption.COSMIC_ORANGE -> Palette(Color(0xFFC9BFC4), listOf(Color(0xFFFF8F40), Color(0xFFC1A8FF), Color(0xFFFFC95C), Color(0xFFE4978B)))
        ThemeStyleOption.MIDNIGHT_FOREST -> Palette(Color(0xFFB4C4BB), listOf(Color(0xFF7ED9A0), Color(0xFF9CCFE3), Color(0xFFE9C95B), Color(0xFFE4978B)))
        ThemeStyleOption.DESERT_TITANIUM -> Palette(Color(0xFFCFC8BC), listOf(Color(0xFFE9D3A1), Color(0xFF6FCFC2), Color(0xFFF0A94F), Color(0xFFE4978B)))
        ThemeStyleOption.BURGUNDY_FROST -> Palette(Color(0xFFC8CDDA), listOf(Color(0xFFDE88A3), Color(0xFF9EC4E8), Color(0xFFE3BC6A), Color(0xFFE4978B)))
        ThemeStyleOption.SAKURA_MIDNIGHT -> Palette(Color(0xFFCFCBE0), listOf(Color(0xFFF4A6C0), Color(0xFFB8A6E8), Color(0xFFD9B26F), Color(0xFFE4978B)))
        ThemeStyleOption.MATERIAL3 -> neutral
    }

    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private fun brightestBody(s: DepthSpec): Color = s.highlight.copy(alpha = s.sheenAlpha).compositeOver(s.bodyHi)

    @Test
    fun everyStyleHasSpec() {
        ThemeStyleOption.values().forEach { style -> depthSpecFor(style) }
    }

    @Test
    fun textContrastOnBrightestBodyPointStaysReadable() {
        ThemeStyleOption.values().forEach { style ->
            val body = brightestBody(depthSpecFor(style))
            val p = palette(style)
            assertTrue("$style teks sekunder", contrast(p.secondary, body) >= 5.5)
            p.accents.forEachIndexed { i, c -> assertTrue("$style aksen#$i", contrast(c, body) >= 4.5) }
        }
    }

    @Test
    fun bodyIsLighterAtTopLeftAndWellIsDarkerThanBody() {
        ThemeStyleOption.values().forEach { style ->
            val s = depthSpecFor(style)
            assertTrue("$style bodyHi > bodyLo", s.bodyHi.luminance() > s.bodyLo.luminance())
            assertTrue("$style wellDark < bodyLo", s.wellDark.luminance() < s.bodyLo.luminance())
            assertTrue("$style wellDark < wellLight", s.wellDark.luminance() < s.wellLight.luminance())
        }
    }

    @Test
    fun alphasAreProbabilities() {
        ThemeStyleOption.values().forEach { style ->
            val s = depthSpecFor(style)
            listOf(
                s.shadowAlpha, s.highlightAlpha, s.insetShadowAlpha, s.insetHighlightAlpha,
                s.sheenAlpha, s.rimLightAlpha, s.rimDarkAlpha, s.lipDarkAlpha, s.lipLightAlpha
            ).forEach { assertTrue("$style alfa di luar 0..1", it in 0f..1f) }
        }
    }

    @Test
    fun specsAreDistinctPerStyleAndStructurallyEqual() {
        val all = ThemeStyleOption.values().map { depthSpecFor(it) }
        assertEquals(all.size, all.toSet().size)
        assertEquals(depthSpecFor(ThemeStyleOption.COSMIC_ORANGE), depthSpecFor(ThemeStyleOption.COSMIC_ORANGE).copy())
    }

    @Test
    fun tintedDarkContentLightensBodyAndKeepsWellReadable() {
        val base = depthSpecFor(ThemeStyleOption.MATERIAL3)
        val accent = Color(0xFF8BD0AD)
        val onAccent = Color(0xFF192E24)
        val t = base.tinted(accent, darkContent = true)
        assertEquals(0f, t.sheenAlpha, 0f)
        assertTrue(t.bodyHi.luminance() > accent.luminance())
        assertEquals(accent, t.bodyLo)
        assertTrue(contrast(onAccent, t.bodyLo) >= 4.5)
        assertTrue(contrast(onAccent, t.wellDark) >= 4.5)
        assertNotSame(base, t)
    }

    @Test
    fun tintedLightContentNeverLightensBody() {
        val container = Color(0xFF59322C)
        val t = depthSpecFor(ThemeStyleOption.CUPERTINO).tinted(container, darkContent = false)
        assertEquals(container, t.bodyHi)
        assertTrue(t.bodyLo.luminance() < container.luminance())
        assertTrue(contrast(Color(0xFFE4978B), t.bodyHi) >= 4.5)
    }

    @Test
    fun depthSizesGrowWithElementClass() {
        assertTrue(DepthSize.LARGE.distance > DepthSize.MEDIUM.distance)
        assertTrue(DepthSize.MEDIUM.distance > DepthSize.SMALL.distance)
        assertTrue(DepthSize.LARGE.blur > DepthSize.MEDIUM.blur)
    }
}
