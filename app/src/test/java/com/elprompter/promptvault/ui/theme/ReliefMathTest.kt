package com.elprompter.promptvault.ui.theme

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

/**
 * [Batch 1.0.109] Relief timbul ornamen kartu ([ReliefMath]): logika murni JVM (tanpa Compose/Android). Angka harapan
 * dicocokkan dengan replika numpy independen (blok 6x6 alfa 38/255 di kanvas 20x20, densitas 1).
 */
class ReliefMathTest {

    private val size = 20
    private val ornamentAlpha = 38
    private val white = 0x00FFFFFF

    private fun pixel(alpha: Int): Int = (alpha shl 24) or white

    private fun alphaOf(argb: Int): Int = (argb ushr 24) and 0xFF

    private fun rgbOf(argb: Int): Int = argb and 0x00FFFFFF

    private fun canvas(fill: (Int, Int) -> Boolean): IntArray {
        val out = IntArray(size * size)
        for (y in 0 until size) for (x in 0 until size) if (fill(x, y)) out[y * size + x] = pixel(ornamentAlpha)
        return out
    }

    private fun block() = canvas { x, y -> x in 6..11 && y in 6..11 }

    private fun at(array: IntArray, x: Int, y: Int): Int = array[y * size + x]

    @Test
    fun `offset blur and halo radius scale with density and never drop below one pixel`() {
        assertEquals(2, ReliefMath.offsetPx(1f))
        assertEquals(6, ReliefMath.offsetPx(2.75f))
        assertEquals(1, ReliefMath.offsetPx(0.1f))
        assertEquals(1, ReliefMath.blurRadiusPx(1f))
        assertEquals(4, ReliefMath.blurRadiusPx(2.75f))
        assertEquals(1, ReliefMath.blurRadiusPx(0.1f))
        assertEquals(1, ReliefMath.haloRadiusPx(1f))
        assertEquals(2, ReliefMath.haloRadiusPx(2.75f))
        assertEquals(1, ReliefMath.haloRadiusPx(0.1f))
    }

    @Test
    fun `strengths stay in a sane range`() {
        for (v in listOf(ReliefMath.SHADOW_ALPHA, ReliefMath.HALO_ALPHA, ReliefMath.LOWLIGHT_ALPHA)) assertTrue(v > 0f && v <= 0.9f)
        for (v in listOf(ReliefMath.INTERIOR_DIM, ReliefMath.SHADE_DIM)) assertTrue(v >= 0f && v < 0.6f)
        assertTrue(ReliefMath.INTERIOR_DIM + ReliefMath.SHADE_DIM < 1f)
        assertTrue(ReliefMath.SILHOUETTE_FULL_ALPHA > 0f && ReliefMath.SILHOUETTE_FULL_ALPHA < 0.2f)
    }

    @Test
    fun `shifted moves content right and down and leaves zeros behind`() {
        val src = FloatArray(9)
        src[0] = 1f // (0,0) di bingkai 3x3
        val moved = ReliefMath.shifted(src, 3, 3, 1, 1)
        assertEquals(1f, moved[1 * 3 + 1], 0f)
        assertEquals(0f, moved[0], 0f)
        // Digeser keluar bingkai = hilang.
        val gone = ReliefMath.shifted(src, 3, 3, 3, 0)
        assertTrue(gone.all { it == 0f })
    }

    @Test
    fun `box blur spreads one pixel into a 3x3 block and conserves weight`() {
        val src = FloatArray(49)
        src[3 * 7 + 3] = 1f
        val blurred = ReliefMath.boxBlur(src, 7, 7, 1)
        assertEquals(1f / 9f, blurred[3 * 7 + 3], 0.0001f)
        assertEquals(1f / 9f, blurred[2 * 7 + 2], 0.0001f)
        assertEquals(0f, blurred[0], 0f)
        assertEquals(1f, blurred.sum(), 0.001f)
    }

    @Test
    fun `no hard shapes means the sprite is returned unchanged`() {
        val base = block()
        val out = ReliefMath.bake(base, IntArray(size * size), size, size, 1f)
        assertArrayEquals(base, out)
    }

    @Test
    fun `shadow is strongest to the lower right and fades to nothing far away`() {
        val base = block()
        val out = ReliefMath.bake(base, base, size, size, 1f)
        assertEquals(0, at(out, 2, 2))
        val lowerRight = at(out, 12, 12)
        assertTrue(alphaOf(lowerRight) > 0)
        assertEquals("bayangan hitam", 0, rgbOf(lowerRight))
        assertTrue("sisi cahaya hanya aura tipis", alphaOf(at(out, 5, 5)) < alphaOf(lowerRight))
        val limit = Math.round((1f - (1f - ReliefMath.SHADOW_ALPHA) * (1f - ReliefMath.HALO_ALPHA)) * 255f)
        for ((x, y) in listOf(12 to 12, 9 to 13, 13 to 9)) assertTrue(alphaOf(at(out, x, y)) <= limit)
    }

    @Test
    fun `lit top left rim keeps its pixels while the interior is dimmed`() {
        val base = block()
        val out = ReliefMath.bake(base, base, size, size, 1f)
        assertEquals(at(base, 6, 6), at(out, 6, 6))
        assertEquals(at(base, 6, 9), at(out, 6, 9))
        assertEquals(at(base, 9, 6), at(out, 9, 6))
        val interior = alphaOf(at(out, 8, 8))
        assertTrue(interior < alphaOf(at(base, 8, 8)))
        assertTrue(interior * 10 >= alphaOf(at(base, 8, 8)) * 6)
    }

    @Test
    fun `lower right rim of a thick shape is darkened`() {
        val base = block()
        val out = ReliefMath.bake(base, base, size, size, 1f)
        val before = at(base, 11, 11)
        val after = at(out, 11, 11)
        assertTrue(alphaOf(after) > alphaOf(before))
        assertTrue((after and 0xFF) < (before and 0xFF) / 2)
    }

    @Test
    fun `lines thinner than the offset are never darkened`() {
        val line = canvas { x, y -> y == 10 && x in 4..15 }
        val out = ReliefMath.bake(line, line, size, size, 1f)
        assertEquals(at(line, 8, 10), at(out, 8, 10))
        // Tetapi bayangannya jatuh tepat di bawah-kanan garis.
        assertTrue(alphaOf(at(out, 8, 11)) > 0)
    }

    @Test
    fun `glow only pixels outside the shapes get no relief`() {
        val glow = IntArray(size * size) { pixel(20) }
        val shapes = IntArray(size * size)
        val out = ReliefMath.bake(glow, shapes, size, size, 1f)
        assertArrayEquals(glow, out)
    }

    @Test
    fun `relief never makes ornament pixels brighter over a darker surface`() {
        val rnd = Random(7)
        val base = IntArray(size * size)
        for (y in 4 until 16) for (x in 4 until 16) {
            if (rnd.nextInt(3) == 0) {
                // Warna ornamen lebih terang dari kartu (selalu begitu di semua tema): tiap kanal 0xA0..0xFF.
                val a = 12 + rnd.nextInt(60)
                val rgb = ((0xA0 + rnd.nextInt(0x60)) shl 16) or ((0xA0 + rnd.nextInt(0x60)) shl 8) or (0xA0 + rnd.nextInt(0x60))
                base[y * size + x] = (a shl 24) or rgb
            }
        }
        val out = ReliefMath.bake(base, base, size, size, 1f)
        for (backdrop in listOf(0f, 0.15f, 0.3f, 0.5f)) {
            for (i in base.indices) {
                for (shift in intArrayOf(16, 8, 0)) {
                    val before = over(base[i], shift, backdrop)
                    val after = over(out[i], shift, backdrop)
                    assertTrue("piksel $i kanal $shift lebih terang: $before -> $after", after <= before + 0.01f)
                }
            }
        }
    }

    /** Satu kanal piksel ARGB non-premultiplied di atas latar abu-abu opak [backdrop] (ruang sRGB, seperti Compose). */
    private fun over(argb: Int, shift: Int, backdrop: Float): Float {
        val a = alphaOf(argb) / 255f
        val c = ((argb ushr shift) and 0xFF) / 255f
        return c * a + backdrop * (1f - a)
    }
}
