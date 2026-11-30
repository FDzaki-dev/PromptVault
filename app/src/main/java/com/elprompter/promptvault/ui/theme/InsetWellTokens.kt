package com.elprompter.promptvault.ui.theme

import com.elprompter.promptvault.data.ThemeStyleOption

/**
 * [Batch 1.0.33] Token efek "sumur"/cekung realistis untuk semua permukaan `recessed`
 * ([com.elprompter.promptvault.ui.components.TactileSurface]) di SEMUA gaya tema.
 *
 * Cahaya datang dari KIRI-ATAS (konsisten dgn gradien fill Neumorphism lama): tepi atas & kiri
 * sumur gelap (bayangan dalam, meluruh ke dalam), tepi bawah & kanan membentuk bibir sumur yang
 * TERANG (rim light), alas menerang pelan ke kanan-bawah. Sumber kontras = bayangan arah + rim
 * terang, BUKAN sekadar fill yang digelapkan/digradasi, jadi sumur tetap terbaca walau fill dasarnya
 * nyaris hitam (AMOLED, `SurfaceContainerLowest` = 0xFF090A0C) dan tidak menyatu dgn latar.
 *
 * Anggaran GPU: digambar [com.elprompter.promptvault.ui.components.insetWell] = 5 `drawRect`
 * bergradien kecil (alas + 4 pita tepi), TANPA blur/RenderEffect/shadow layer/offscreen layer/animasi,
 * di-cache (`drawWithCache`) dan hanya digambar ulang saat ukuran berubah. Angka di bawah murni
 * kekuatan visual; semuanya dp atau alpha 0..1.
 */
object InsetWellTokens {
    /** Pita bayangan dalam tidak boleh menutup lebih dari porsi ini dari sisi terpendek (kontrol kecil, mis. grabber pill). */
    const val MAX_DEPTH_FRACTION = 0.42f

    /**
     * [Batch 1.0.34] Kartu (`VaultCard`, `well = true`) jauh lebih besar dari track/switch, jadi kedalaman
     * profil dikali skala ini supaya sumur terlihat di kartu; tetap dibatasi [MAX_DEPTH_FRACTION].
     */
    const val CARD_DEPTH_SCALE = 1.5f

    /** Lebar pita rim terang (bawah/kanan) = porsi dari kedalaman bayangan; rim sengaja lebih tipis. */
    const val RIM_DEPTH_FRACTION = 0.45f

    /**
     * Satu profil per gaya.
     * @property depthDp lebar pita bayangan dalam di tepi atas/kiri.
     * @property shadowAlpha kegelapan bayangan dalam (hitam) tepat di tepi atas/kiri.
     * @property rimAlpha terang rim bibir sumur (putih) tepat di tepi bawah/kanan.
     * @property floorLiftAlpha seberapa alas menerang ke kanan-bawah (putih); sengaja kecil supaya sumur
     *   TETAP lebih gelap dari kartu di sekitarnya dan memberi lawan kontras bagi bayangan dalam.
     */
    data class Profile(
        val depthDp: Float,
        val shadowAlpha: Float,
        val rimAlpha: Float,
        val floorLiftAlpha: Float
    )

    private val Neumorphism = Profile(depthDp = 10f, shadowAlpha = 0.85f, rimAlpha = 0.22f, floorLiftAlpha = 0.05f)
    private val Glass = Profile(depthDp = 8f, shadowAlpha = 0.70f, rimAlpha = 0.20f, floorLiftAlpha = 0.045f)
    private val Material3 = Profile(depthDp = 6f, shadowAlpha = 0.60f, rimAlpha = 0.14f, floorLiftAlpha = 0.035f)
    private val Cupertino = Profile(depthDp = 4f, shadowAlpha = 0.42f, rimAlpha = 0.12f, floorLiftAlpha = 0.03f)

    /** Pure. Neumorphism paling dalam; Cupertino paling halus (flat iOS). */
    fun profile(style: ThemeStyleOption): Profile = when (style) {
        ThemeStyleOption.NEUMORPHISM -> Neumorphism
        ThemeStyleOption.GLASSMORPHISM -> Glass
        ThemeStyleOption.MATERIAL3 -> Material3
        ThemeStyleOption.CUPERTINO -> Cupertino
    }

    /** Pure. Kedalaman efektif (px) setelah dibatasi ukuran elemen; 0 bila ukuran tidak valid. */
    fun effectiveDepthPx(depthPx: Float, widthPx: Float, heightPx: Float): Float {
        if (depthPx <= 0f || widthPx <= 0f || heightPx <= 0f) return 0f
        return minOf(depthPx, minOf(widthPx, heightPx) * MAX_DEPTH_FRACTION)
    }

    /** Pure. Lebar pita rim terang (px) untuk kedalaman bayangan [depthPx]. */
    fun rimDepthPx(depthPx: Float): Float = depthPx * RIM_DEPTH_FRACTION
}
