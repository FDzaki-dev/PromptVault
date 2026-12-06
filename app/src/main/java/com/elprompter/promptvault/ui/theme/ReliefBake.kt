package com.elprompter.promptvault.ui.theme

import android.graphics.Bitmap
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.floor
import kotlin.math.min

/**
 * [Batch 1.0.109, diperkuat 1.0.110 dan 1.0.111] Relief (timbul) untuk ornamen kartu semua tema berornamen (Cosmic, Forest, Desert, Burgundy, Sakura).
 *
 * Tujuan: ornamen di atas kartu tampak TERANGKAT dari permukaan kartu, bukan sekadar tergambar datar. Seluruh relief
 * di-BAKE SEKALI ke dalam sprite `ImageBitmap` yang sudah ada (cache per densitas di tiap berkas tema): bayangan, tepi gelap, dan
 * pelemahan isi dihitung di CPU satu kali saat sprite pertama dibuat, lalu tiap kartu tetap hanya `drawImage` 1:1 seperti
 * sebelumnya. Tidak ada blur/RenderEffect/shader runtime, tidak ada layer offscreen baru, tidak ada kerja per frame, jadi beban GPU
 * tidak bertambah (ukuran sprite tidak berubah).
 *
 * Cara kerja (cahaya tunggal dari kiri-atas, searah bevel kartu dan sumur). Di permukaan gelap bayangan saja nyaris tak terlihat;
 * kesan timbul muncul dari KONTRAS tepi terang-gelap, jadi:
 *  1. Sprite dirender dua kali: `base` (kilau + bentuk) dan `shapes` (hanya bentuk keras: garis, busur, bunga, planet).
 *     Kilau halus TIDAK ikut timbul karena tidak masuk `shapes`.
 *  2. Siluet = alfa `shapes` yang dinormalkan ([SILHOUETTE_FULL_ALPHA] ke atas = penuh).
 *  3. Bayangan jatuh = siluet digeser [OFFSET_DP] ke kanan-bawah, diburamkan [BLUR_DP] dan dikuatkan ([CAST_GAIN]) agar garis tipis
 *     tetap tebal bayangannya, dipotong di bawah siluet (tidak menggelapkan isi bentuk), alfa maksimum [SHADOW_ALPHA].
 *  4. Aura gelap tipis ([HALO_DP], [HALO_ALPHA]) di SEMUA sisi bentuk memisahkan bentuk dari kartu; sisi kiri-atas jadi tampak terang
 *     relatif terhadap sekitarnya.
 *  5. Tepi bentuk tebal: isi dilemahkan ([INTERIOR_DIM]) kecuali tepi kiri-atas (tetap alfa asli = "tepi terang"), tepi bawah-kanan
 *     dilemahkan lagi ([SHADE_DIM]) dan digelapkan ([LOWLIGHT_ALPHA]). Garis lebih tipis dari offset tetap utuh (tepi kiri-atas).
 *
 * Kontras: alfa ornamen sudah di plafon kontras 4,5:1 teks sekunder (`*PaletteContrastTest`), jadi relief TIDAK boleh menambah
 * terang. Karena itu tidak ada sorot putih: lapisan tambahan hanya HITAM dan alfa isi hanya DIKURANGI. Untuk warna ornamen yang lebih
 * terang dari kartu (selalu begitu di semua tema), komposit sprite di atas permukaan apa pun tidak pernah lebih terang daripada
 * sebelum relief, jadi kontras teks hanya bisa naik (dijaga `ReliefMathTest`). Warna ornamen TIDAK diubah.
 */
internal object ReliefMath {
    /** Alfa maksimum bayangan jatuh (hitam). */
    const val SHADOW_ALPHA = 0.88f

    /** Alfa maksimum aura gelap tipis di semua sisi bentuk (hitam). */
    const val HALO_ALPHA = 0.58f

    /** Alfa maksimum penggelap tepi bawah-kanan bentuk tebal (hitam). */
    const val LOWLIGHT_ALPHA = 0.65f

    /** Pelemahan alfa isi bentuk tebal (bukan tepi kiri-atas); 0 = tak ada. */
    const val INTERIOR_DIM = 0.36f

    /** Pelemahan tambahan alfa di tepi bawah-kanan bentuk tebal. */
    const val SHADE_DIM = 0.44f

    /** Jarak bayangan ke kanan-bawah, dp (searah cahaya dari kiri-atas). */
    const val OFFSET_DP = 2.2f

    /** Jari-jari buram bayangan jatuh, dp. */
    const val BLUR_DP = 1.4f

    /** Jari-jari aura gelap di semua sisi, dp. */
    const val HALO_DP = 0.9f

    /** Alfa bentuk keras yang dianggap siluet penuh; di bawahnya siluet memudar linear (tepi antialias, gradien pudar). */
    const val SILHOUETTE_FULL_ALPHA = 0.04f

    private const val CAST_GAIN = 1.6f
    private const val HALO_GAIN = 3.0f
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

    /** Jari-jari aura gelap dalam piksel untuk [density]; minimal 1. */
    fun haloRadiusPx(density: Float): Int = floor(HALO_DP * density + ROUND_HALF).toInt().coerceAtLeast(1)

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
     * Sprite ber-relief: [base] di atas bayangan jatuh + aura gelap bentuk [shapes], dengan isi bentuk tebal dilemahkan kecuali tepi
     * kiri-atas dan tepi bawah-kanannya digelapkan. Kedua larik ARGB non-premultiplied `w * h`; hasil larik baru (masukan tidak
     * diubah). Tanpa bentuk = salinan [base].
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
        val halo = boxBlur(sil, w, h, haloRadiusPx(density))
        val out = IntArray(count)
        for (i in 0 until count) {
            val s = sil[i]
            val castShadow = SHADOW_ALPHA * min(1f, cast[i] * CAST_GAIN) * (1f - s)
            val haloShadow = HALO_ALPHA * min(1f, halo[i] * HALO_GAIN) * (1f - s)
            val shadow = 1f - (1f - castShadow) * (1f - haloShadow)
            val lit = s * (1f - down[i])
            val shade = s * (1f - away[i]) * (1f - lit)
            val lowlight = LOWLIGHT_ALPHA * shade
            val fill = (1f - INTERIOR_DIM * s * (1f - lit) - SHADE_DIM * shade).coerceIn(0f, 1f)
            out[i] = if (shadow <= 0f && lowlight <= 0f && fill >= 1f) base[i] else composite(base[i], shadow, lowlight, fill)
        }
        return out
    }

    /**
     * Piksel ARGB [argb] dengan alfa dikali [fill], di atas bayangan hitam beralfa [shadow], lalu penggelap hitam beralfa
     * [lowlight] di atasnya.
     */
    fun composite(argb: Int, shadow: Float, lowlight: Float, fill: Float): Int {
        val alpha = ((argb ushr SHIFT_ALPHA) and BYTE_MAX) / BYTE_MAX_F * fill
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
 * [Batch 1.0.109, diperkuat 1.0.110] Render satu sprite ornamen kartu ber-relief; dipanggil SEKALI per sprite per densitas dari cache tiap tema.
 * [glow] = kilau halus (tidak ikut timbul), [shapes] = bentuk keras yang diberi relief. Tanpa [shapes] (sprite kilau saja)
 * hasilnya sama dengan render biasa. Bila pembacaan piksel gagal, kembali ke sprite tanpa relief (tampilan lama).
 *
 * [Batch 1.0.117, kontingensi jank cold-start] PENGAMAN: bake relief (CPU berat, ~10 lintasan per piksel) TIDAK boleh berjalan di utas
 * utama. Bila fungsi ini dipanggil di utas utama (regresi: cache sinkron seperti sebelum 1.0.116, atau jalur baru yang melewati
 * [ReliefSpriteCache]), bake DILEWATI dan sprite tanpa relief dikembalikan (biayanya = render biasa seperti sebelum 1.0.109): kesalahan
 * serupa berakibat ornamen tanpa relief, bukan utas UI macet beberapa detik. Satu peringatan `Log.w` per proses (tag [BAKE_LOG_TAG]) ikut
 * terkumpul di laporan Diagnostik sebagai temuan `UI_THREAD_BAKE`. Jalur normal (utas latar [ReliefSpriteCache]) tidak terpengaruh.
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
    if (isMainThread()) {
        noteMainThreadBake()
        return base
    }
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

/** Tag log pengaman utas utama. HARUS sama dengan tag yang dicari `LogcatAnalyzer` (temuan `UI_THREAD_BAKE`): ubah keduanya bersama. */
private const val BAKE_LOG_TAG = "ReliefBake"

private val mainThreadBakeNoted = AtomicBoolean(false)

/** True bila dipanggil di utas utama aplikasi. Looper gagal dibaca = dianggap BUKAN utas utama (jalur normal tak pernah terganggu). */
private fun isMainThread(): Boolean = try {
    Looper.myLooper() === Looper.getMainLooper()
} catch (_: RuntimeException) {
    false
}

/** Satu peringatan per proses supaya log tak banjir bila pemanggil sinkron menggambar banyak sprite. */
private fun noteMainThreadBake() {
    if (mainThreadBakeNoted.compareAndSet(false, true)) {
        Log.w(BAKE_LOG_TAG, "renderReliefSprite dipanggil di utas utama: bake relief dilewati (sprite tanpa relief). Bake wajib lewat ReliefSpriteCache.")
    }
}

/**
 * [Batch 1.0.116, jank cold-start] Tempat hasil bake sprite. `value` = state Compose: `null` selama bake berjalan (atau gagal), dan gambar
 * yang membacanya di fase draw otomatis digambar ulang begitu sprite siap (pola sama dengan `BakeSlot` di Depth.kt).
 */
internal class SpriteSlot<T : Any> {
    var value: T? by mutableStateOf(null)
}

/** Utas latar tunggal untuk bake sprite relief: CPU berat ke `Dispatchers.Default`, satu utas supaya tak berebut inti dengan `DepthBakery`. */
private val spriteBakeScope = CoroutineScope(SupervisorJob() + Dispatchers.Default.limitedParallelism(1))

/**
 * [Batch 1.0.116, jank cold-start] Cache sprite ornamen kartu per densitas yang dibangun di LUAR utas UI.
 *
 * Akar masalah (terbukti dari sumber; HP NOT VERIFIED): sejak 1.0.109 [renderReliefSprite] menjalankan ~10 lintasan per piksel
 * ([ReliefMath.bake]: siluet, geser, buram kotak, komposit) pada sprite sampai ~110 ribu piksel, dan cache lama (`xSprites(density)` di tiap
 * berkas tema) memanggilnya SINKRON di dalam `drawWithCache` = utas UI saat kartu pertama digambar. Tepat setelah proses baru
 * (terutama sesudah instal ulang, saat ART belum punya profil terkompilasi: log HP `primary.prof: No such file or directory`) kode itu masih
 * diinterpretasi/JIT, sehingga utas UI macet sampai beberapa detik di tiap cold start.
 *
 * Kini [slot] hanya mendaftarkan bake SEKALI per densitas di [spriteBakeScope] dan langsung mengembalikan [SpriteSlot]; pemanggil menggambar
 * tanpa ornamen sampai `value` terisi (lalu otomatis digambar ulang). Kegagalan bake (mis. OOM) = `value` tetap `null` (kartu tanpa ornamen),
 * bukan crash. Peta [slots] hanya disentuh di dalam `synchronized`.
 */
internal class ReliefSpriteCache<T : Any>(private val build: (Density) -> T) {
    private val slots = HashMap<Float, SpriteSlot<T>>()

    /** Aman dipanggil dari fase komposisi/gambar; tidak pernah memblokir. */
    fun slot(density: Density): SpriteSlot<T> {
        val fresh = SpriteSlot<T>()
        val existing = synchronized(slots) { slots[density.density] ?: run { slots[density.density] = fresh; null } }
        if (existing != null) return existing
        val snapshot = Density(density.density, density.fontScale)
        spriteBakeScope.launch { fresh.value = runCatching { build(snapshot) }.getOrNull() }
        return fresh
    }
}
