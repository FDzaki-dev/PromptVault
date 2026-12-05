package com.elprompter.promptvault.ui.theme

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.floor
import kotlin.math.min

/**
 * [Batch 1.0.109] Relief (timbul) untuk ornamen kartu semua tema berornamen (Cosmic, Forest, Desert, Burgundy, Sakura).
 *
 * Tujuan: ornamen di atas kartu tampak TERANGKAT dari permukaan kartu, bukan sekadar tergambar datar. Seluruh relief
 * di-BAKE SEKALI ke dalam sprite `ImageBitmap` yang sudah ada (cache per densitas di tiap berkas tema): bayangan jatuh
 * dan tepi bawah-kanan bentuk dihitung di CPU satu kali saat sprite pertama dibuat, lalu tiap kartu tetap hanya
 * `drawImage` 1:1 seperti sebelumnya. Tidak ada blur/RenderEffect/shader runtime, tidak ada layer offscreen baru, tidak ada
 * kerja per frame, jadi beban GPU tidak bertambah (ukuran sprite tidak berubah).
 *
 * Cara kerja (cahaya tunggal dari kiri-atas, searah bevel kartu dan sumur):
 *  1. Sprite dirender dua kali: `base` (kilau + bentuk) dan `shapes` (hanya bentuk keras: garis, busur, bunga, planet).
 *     Kilau halus TIDAK ikut timbul karena tidak masuk `shapes`.
 *  2. Siluet = alfa `shapes` yang dinormalkan ([SILHOUETTE_FULL_ALPHA] ke atas = penuh).
 *  3. Bayangan jatuh = siluet digeser [OFFSET_DP] ke kanan-bawah, diburamkan [BLUR_DP], dipotong di bawah siluet itu sendiri
 *     (tidak menggelapkan isi bentuk), alfa maksimum [SHADOW_ALPHA].
 *  4. Tepi bawah-kanan bentuk yang cukup tebal digelapkan ([LOWLIGHT_ALPHA]); garis tipis (lebih tipis dari offset) tidak
 *     kena karena kedua tepinya sekaligus tepi terang.
 *  5. `base` ditaruh di atas bayangan, lalu penggelap tepi di atasnya.
 *
 * Kontras: SEMUA lapisan tambahan berwarna HITAM, jadi komposit sprite di atas permukaan apa pun tidak pernah lebih
 * terang daripada sebelum relief. Teks terang di atas ornamen (kontras WCAG di `*PaletteContrastTest`) hanya bisa
 * naik, tidak turun. Warna dan alfa bentuk ornamen TIDAK diubah.
 */
internal object ReliefMath {
    /** Alfa maksimum bayangan jatuh (hitam). */
    const val SHADOW_ALPHA = 0.42f

    /** Alfa maksimum penggelap tepi bawah-kanan bentuk tebal (hitam). */
    const val LOWLIGHT_ALPHA = 0.30f

    /** Jarak bayangan ke kanan-bawah, dp (searah cahaya dari kiri-atas). */
    const val OFFSET_DP = 1.3f

    /** Jari-jari buram bayangan, dp. */
    const val BLUR_DP = 0.9f

    /** Alfa bentuk keras yang dianggap siluet penuh; di bawahnya siluet memudar linear (tepi antialias, gradien pudar). */
    const val SILHOUETTE_FULL_ALPHA = 0.04f

    private const val BYTE_MAX = 255
    private const val BYTE_MAX_F = 255f
    private const val ROUND_HALF = 0.5f
    private const val SHIFT_ALPHA = 24
    private const val SHIFT_RED = 16
    private const val SHIFT_GREEN = 8

    /** Offset bayangan dalam piksel untuk [density]; minimal 1. */
    fun offsetPx(density: Float): Int = floor(OFFSET_DP * density + ROUND_HALF).toInt().coerceAtLeast(1)

    /** Jari-jari buram dalam piksel untuk [density]; minimal 1. */
    fun blurRadiusPx(density: Float): Int = floor(BLUR_DP * density + ROUND_HALF).toInt().coerceAtLeast(1)

    /** Siluet 0..1 dari alfa piksel ARGB [shapes] (non-premultiplied). */
    fun silhouette(shapes: IntArray, count: Int): FloatArray {
        val out = FloatArray(count)
        for (i in 0 until count) {
            val alpha = ((shapes[i] ushr SHIFT_ALPHA) and BYTE_MAX) / BYTE_MAX_F
            out[i] = min(1f, alpha / SILHOUETTE_FULL_ALPHA)
        }
        return out
    }

    /** Hasil `out(x, y) = src(x - dx, y - dy)`; di luar bingkai = 0. Isi bergeser ke kanan-bawah untuk dx, dy positif. */
    fun shifted(src: FloatArray, w: Int, h: Int, dx: Int, dy: Int): FloatArray {
        val out = FloatArray(src.size)
        for (y in 0 until h) {
            val sy = y - dy
            if (sy < 0 || sy >= h) continue
            for (x in 0 until w) {
                val sx = x - dx
                if (sx >= 0 && sx < w) out[y * w + x] = src[sy * w + sx]
            }
        }
        return out
    }

    /** Buram kotak terpisah (horizontal lalu vertikal), jendela `2 * radius + 1`, nol di luar bingkai. */
    fun boxBlur(src: FloatArray, w: Int, h: Int, radius: Int): FloatArray {
        if (radius <= 0) return src.copyOf()
        val scale = 1f / (2 * radius + 1)
        val horizontal = FloatArray(src.size)
        for (y in 0 until h) blurLine(src, horizontal, y * w, 1, w, radius, scale)
        val out = FloatArray(src.size)
        for (x in 0 until w) blurLine(horizontal, out, x, w, h, radius, scale)
        return out
    }

    private fun blurLine(src: FloatArray, dst: FloatArray, base: Int, step: Int, count: Int, radius: Int, scale: Float) {
        var sum = 0f
        var next = 0
        while (next <= radius && next < count) {
            sum += src[base + next * step]
            next++
        }
        for (k in 0 until count) {
            dst[base + k * step] = if (sum > 0f) sum * scale else 0f
            val add = k + radius + 1
            if (add < count) sum += src[base + add * step]
            val remove = k - radius
            if (remove >= 0) sum -= src[base + remove * step]
        }
    }

    /**
     * Sprite ber-relief: [base] di atas bayangan jatuh bentuk [shapes], dengan tepi bawah-kanan bentuk tebal digelapkan.
     * Kedua larik ARGB non-premultiplied `w * h`; hasil larik baru (masukan tidak diubah). Tanpa bentuk = salinan [base].
     */
    fun bake(base: IntArray, shapes: IntArray, w: Int, h: Int, density: Float): IntArray {
        val count = w * h
        if (count <= 0 || base.size < count || shapes.size < count) return base.copyOf()
        val sil = silhouette(shapes, count)
        var any = false
        for (i in 0 until count) {
            if (sil[i] > 0f) {
                any = true
                break
            }
        }
        if (!any) return base.copyOf()
        val offset = offsetPx(density)
        val down = shifted(sil, w, h, offset, offset)
        val away = shifted(sil, w, h, -offset, -offset)
        val cast = boxBlur(down, w, h, blurRadiusPx(density))
        val out = IntArray(count)
        for (i in 0 until count) {
            val shadow = SHADOW_ALPHA * cast[i] * (1f - sil[i])
            val lit = sil[i] * (1f - down[i])
            val lowlight = LOWLIGHT_ALPHA * sil[i] * (1f - away[i]) * (1f - lit)
            out[i] = if (shadow <= 0f && lowlight <= 0f) base[i] else composite(base[i], shadow, lowlight)
        }
        return out
    }

    /** Piksel ARGB [argb] di atas bayangan hitam beralfa [shadow], lalu penggelap hitam beralfa [lowlight] di atasnya. */
    fun composite(argb: Int, shadow: Float, lowlight: Float): Int {
        val alpha = ((argb ushr SHIFT_ALPHA) and BYTE_MAX) / BYTE_MAX_F
        val keep = 1f - lowlight
        val withShadow = alpha + shadow * (1f - alpha)
        val outAlpha = lowlight + withShadow * keep
        if (outAlpha <= 0f) return 0
        val k = alpha * keep / outAlpha
        val r = channel(argb, SHIFT_RED) * k
        val g = channel(argb, SHIFT_GREEN) * k
        val b = channel(argb, 0) * k
        return (toByte(outAlpha) shl SHIFT_ALPHA) or (toByte(r) shl SHIFT_RED) or (toByte(g) shl SHIFT_GREEN) or toByte(b)
    }

    private fun channel(argb: Int, shift: Int): Float = ((argb ushr shift) and BYTE_MAX) / BYTE_MAX_F

    private fun toByte(value: Float): Int = floor(value * BYTE_MAX_F + ROUND_HALF).toInt().coerceIn(0, BYTE_MAX)
}

/**
 * [Batch 1.0.109] Render satu sprite ornamen kartu ber-relief; dipanggil SEKALI per sprite per densitas dari cache tiap tema.
 * [glow] = kilau halus (tidak ikut timbul), [shapes] = bentuk keras yang diberi relief. Tanpa [shapes] (sprite kilau saja)
 * hasilnya sama dengan render biasa. Bila pembacaan piksel gagal, kembali ke sprite tanpa relief (tampilan lama).
 */
internal fun renderReliefSprite(
    density: Density,
    widthPx: Int,
    heightPx: Int,
    glow: (DrawScope.() -> Unit)?,
    shapes: (DrawScope.() -> Unit)?
): ImageBitmap {
    val size = Size(widthPx.toFloat(), heightPx.toFloat())
    val base = ImageBitmap(widthPx, heightPx)
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(base), size) {
        glow?.invoke(this)
        shapes?.invoke(this)
    }
    if (shapes == null) return base
    val shapesOnly = ImageBitmap(widthPx, heightPx)
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(shapesOnly), size, shapes)
    return try {
        val basePixels = IntArray(widthPx * heightPx)
        val shapePixels = IntArray(widthPx * heightPx)
        base.readPixels(basePixels)
        shapesOnly.readPixels(shapePixels)
        val baked = ReliefMath.bake(basePixels, shapePixels, widthPx, heightPx, density.density)
        Bitmap.createBitmap(baked, widthPx, heightPx, Bitmap.Config.ARGB_8888).asImageBitmap()
    } catch (_: RuntimeException) {
        base
    }
}
