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

    /** [Batch 1.0.35] Saat baris ditekan, kedalaman sumur = porsi dari kedalaman profil kartu (baris jauh lebih kecil dari kartu). */
    const val PRESS_DEPTH_FRACTION = 0.7f

    /** [Batch 1.0.35] Alas baris yang ditekan digelapkan (hitam) sebesar ini supaya terbaca "tenggelam", bukan sekadar bergaris tepi. */
    const val PRESS_FLOOR_DARKEN_ALPHA = 0.16f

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

    /** [Batch 1.0.37] Cosmic Orange: setara Material3 (sumur sedang); ornamen kartu memberi kesan ruang, bukan kedalaman ekstra. */
    private val CosmicWell = Profile(depthDp = 7f, shadowAlpha = 0.66f, rimAlpha = 0.16f, floorLiftAlpha = 0.04f)

    /** [Batch 1.0.43] Midnight Forest: sama dengan Cosmic Orange (sumur sedang); ornamen hutan memberi kesan ruang, bukan kedalaman ekstra. */
    private val ForestWell = Profile(depthDp = 7f, shadowAlpha = 0.66f, rimAlpha = 0.16f, floorLiftAlpha = 0.04f)

    /**
     * [Batch 1.0.35] Profil KHUSUS kartu (`VaultCard`, `well = true`). Penyebab kartu terlihat datar di 1.0.34:
     * bayangan hitam di atas fill gelap (0xFF181A20) hanya turun ~10-25 level dan tepi atas/kiri jadi LEBIH
     * GELAP dari latar (0xFF0D0E12), jadi kartu menyatu dgn latar. Perbaikan: bayangan lebih lebar dan pekat,
     * rim bibir sumur jauh lebih terang, dan alas menerang jelas ke kanan-bawah (sumber kontras = alas terang
     * vs tepi gelap, bukan hitam vs hampir-hitam). Profil kontrol kecil ([profile]) TIDAK berubah.
     */
    private val CardNeumorphism = Profile(depthDp = 14f, shadowAlpha = 0.95f, rimAlpha = 0.38f, floorLiftAlpha = 0.12f)
    private val CardGlass = Profile(depthDp = 12f, shadowAlpha = 0.92f, rimAlpha = 0.34f, floorLiftAlpha = 0.11f)
    private val CardMaterial3 = Profile(depthDp = 11f, shadowAlpha = 0.90f, rimAlpha = 0.30f, floorLiftAlpha = 0.10f)
    private val CardCupertino = Profile(depthDp = 8f, shadowAlpha = 0.80f, rimAlpha = 0.24f, floorLiftAlpha = 0.08f)

    /** [Batch 1.0.37] Kartu Cosmic Orange. Alas 0.10 di fill 0xFF1B1526: teks sekunder 0xFFC9BFC4 tetap >= 7:1. */
    private val CardCosmicWell = Profile(depthDp = 11f, shadowAlpha = 0.90f, rimAlpha = 0.30f, floorLiftAlpha = 0.10f)

    /** [Batch 1.0.43] Kartu Midnight Forest. Alas 0.10 di fill 0xFF14211C: teks sekunder 0xFFB4C4BB tetap >= 5,1:1 (lihat `ForestTokens.kt`). */
    private val CardForestWell = Profile(depthDp = 11f, shadowAlpha = 0.90f, rimAlpha = 0.30f, floorLiftAlpha = 0.10f)

    /** Pure. Neumorphism paling dalam; Cupertino paling halus (flat iOS). */
    fun profile(style: ThemeStyleOption): Profile = when (style) {
        ThemeStyleOption.NEUMORPHISM -> Neumorphism
        ThemeStyleOption.GLASSMORPHISM -> Glass
        ThemeStyleOption.MATERIAL3 -> Material3
        ThemeStyleOption.CUPERTINO -> Cupertino
        ThemeStyleOption.COSMIC_ORANGE -> CosmicWell
        ThemeStyleOption.MIDNIGHT_FOREST -> ForestWell
    }

    /** Pure. Profil sumur untuk kartu besar; urutan kekuatan antar gaya sama dgn [profile]. */
    fun cardProfile(style: ThemeStyleOption): Profile = when (style) {
        ThemeStyleOption.NEUMORPHISM -> CardNeumorphism
        ThemeStyleOption.GLASSMORPHISM -> CardGlass
        ThemeStyleOption.MATERIAL3 -> CardMaterial3
        ThemeStyleOption.CUPERTINO -> CardCupertino
        ThemeStyleOption.COSMIC_ORANGE -> CardCosmicWell
        ThemeStyleOption.MIDNIGHT_FOREST -> CardForestWell
    }

    /**
     * Pure. Profil sumur untuk baris yang sedang ditekan (mis. `GroupedListRow`): turunan [cardProfile],
     * lebih dangkal ([PRESS_DEPTH_FRACTION]) dan tanpa pengangkatan alas (alas justru digelapkan, lihat
     * [PRESS_FLOOR_DARKEN_ALPHA]).
     */
    fun pressProfile(style: ThemeStyleOption): Profile {
        val card = cardProfile(style)
        return card.copy(depthDp = card.depthDp * PRESS_DEPTH_FRACTION, floorLiftAlpha = 0f)
    }

    /** Pure. Kedalaman efektif (px) setelah dibatasi ukuran elemen; 0 bila ukuran tidak valid. */
    fun effectiveDepthPx(depthPx: Float, widthPx: Float, heightPx: Float): Float {
        if (depthPx <= 0f || widthPx <= 0f || heightPx <= 0f) return 0f
        return minOf(depthPx, minOf(widthPx, heightPx) * MAX_DEPTH_FRACTION)
    }

    /** Pure. Lebar pita rim terang (px) untuk kedalaman bayangan [depthPx]. */
    fun rimDepthPx(depthPx: Float): Float = depthPx * RIM_DEPTH_FRACTION
}
