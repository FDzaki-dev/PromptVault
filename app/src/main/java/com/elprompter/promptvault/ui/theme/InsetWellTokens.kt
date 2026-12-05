package com.elprompter.promptvault.ui.theme

import com.elprompter.promptvault.data.ThemeStyleOption

/**
 * [Batch 1.0.33] Token efek "sumur"/cekung realistis untuk semua permukaan `recessed`
 * ([com.elprompter.promptvault.ui.components.TactileSurface]) di SEMUA gaya tema.
 *
 * Cahaya datang dari KIRI-ATAS: tepi atas & kiri sumur gelap (bayangan dalam), tepi bawah & kanan
 * membentuk bibir sumur TERANG (rim light), alas menerang pelan ke kanan-bawah. Sumber kontras =
 * bayangan arah + rim terang, BUKAN sekadar fill yang digelapkan, jadi sumur tetap terbaca walau fill
 * dasarnya nyaris hitam (AMOLED, `SurfaceContainerLowest` = 0xFF090A0C).
 *
 * [Batch 1.0.44, dimatikan 1.0.46] Jalur render ([com.elprompter.promptvault.ui.components.insetWell]): bila
 * `SDK_INT >= BLUR_MIN_SDK` = bayangan dalam + rim dengan BLUR NYATA yang mengikuti bentuk (sudut membulat) lewat
 * `BlurMaskFilter`; selain itu 5 `drawRect` bergradien (jalur 1.0.33-1.0.35). Sejak 1.0.46 `BLUR_MIN_SDK` = 99, jadi
 * semua perangkat memakai jalur gradien. Batasan GPU lama (tanpa blur) dicabut atas
 * permintaan user; beban GPU dipantau lewat Diagnostik > Kumpulkan Logcat App. Angka profil di bawah murni
 * kekuatan visual (dp atau alpha 0..1) dan dipakai kedua jalur.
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
     * [Batch 1.0.44] API minimum jalur blur nyata (`BlurMaskFilter` di kanvas hardware); di bawahnya jalur gradien dipakai.
     * [Batch 1.0.46] DIPAKSA mati (99 = di atas API rilis mana pun): uji device Batch 1.0.45 melaporkan hanya lag, tampilan
     * sumur sama dengan jalur gradien. Semua perangkat memakai jalur gradien; jalur blur dibiarkan utuh untuk dihidupkan lagi
     * (turunkan ke 31) hanya bila ada pendekatan blur yang terukur ringan.
     */
    const val BLUR_MIN_SDK = 99

    /** [Batch 1.0.44] Bayangan dalam: lubang digeser sebesar porsi ini dari kedalaman, diburamkan sebesar [SHADOW_BLUR_FRACTION]. Jangkauan terlihat = geser + ~2 sigma = ~kedalaman. */
    const val SHADOW_OFFSET_FRACTION = 0.30f
    const val SHADOW_BLUR_FRACTION = 0.60f

    /** [Batch 1.0.44] Rim terang lebih tipis dari bayangan (selaras [RIM_DEPTH_FRACTION]). */
    const val RIM_OFFSET_FRACTION = 0.16f
    const val RIM_BLUR_FRACTION = 0.25f

    /** [Batch 1.0.44] Tepi buram tepat di tepi bentuk hanya ~80-86% pekat; pengali ini menjaga kegelapan/terang tepi setara profil (dibatasi 1). */
    const val SHADOW_ALPHA_GAIN = 1.15f
    const val RIM_ALPHA_GAIN = 1.10f

    /** [Batch 1.0.44] Radius blur minimum (px); `BlurMaskFilter` menolak radius <= 0 (kontrol sangat kecil, mis. grabber 4dp). */
    const val MIN_BLUR_PX = 1f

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

    /** [Batch 1.0.98] Desert Titanium: sumur sedang (di antara Cosmic dan Cupertino-card), rim sedikit lebih terang = tepi logam. */
    private val DesertWell = Profile(depthDp = 6f, shadowAlpha = 0.64f, rimAlpha = 0.20f, floorLiftAlpha = 0.04f)

    /** [Batch 1.0.100] Burgundy Frost: sama dengan Desert Titanium (sumur sedang, rim sedikit lebih terang = tepi benang perak). */
    private val BurgundyWell = Profile(depthDp = 6f, shadowAlpha = 0.64f, rimAlpha = 0.20f, floorLiftAlpha = 0.04f)

    /** [Batch 1.0.108] Sakura Midnight: sama dengan Burgundy Frost (sumur sedang, rim sedikit lebih terang = tepi kelopak pucat). */
    private val SakuraWell = Profile(depthDp = 6f, shadowAlpha = 0.64f, rimAlpha = 0.20f, floorLiftAlpha = 0.04f)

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

    /** [Batch 1.0.43] Kartu Midnight Forest. Alas 0.10 di fill 0xFF111A30: teks sekunder 0xFFC2CDE4 tetap >= 6,6:1 (lihat `ForestTokens.kt`). */
    private val CardForestWell = Profile(depthDp = 11f, shadowAlpha = 0.90f, rimAlpha = 0.30f, floorLiftAlpha = 0.10f)

    /** [Batch 1.0.98] Kartu Desert Titanium. Alas 0.10 di permukaan terterang 0xFF292D37: teks sekunder 0xFFCFC8BC tetap 6,05:1 (lihat `DesertTokens.kt`). */
    private val CardDesertWell = Profile(depthDp = 11f, shadowAlpha = 0.90f, rimAlpha = 0.34f, floorLiftAlpha = 0.10f)

    /** [Batch 1.0.100] Kartu Burgundy Frost. Alas 0.10 di permukaan terterang 0xFF262C39: teks sekunder 0xFFC8CDDA tetap >= 7:1 (lihat `BurgundyTokens.kt`). */
    private val CardBurgundyWell = Profile(depthDp = 11f, shadowAlpha = 0.90f, rimAlpha = 0.34f, floorLiftAlpha = 0.10f)

    /** [Batch 1.0.108] Kartu Sakura Midnight. Alas 0.10 di permukaan terterang 0xFF2A2E49: teks sekunder 0xFFCFCBE0 tetap >= 6:1 (lihat `SakuraTokens.kt`). */
    private val CardSakuraWell = Profile(depthDp = 11f, shadowAlpha = 0.90f, rimAlpha = 0.34f, floorLiftAlpha = 0.10f)

    /** Pure. Neumorphism paling dalam; Cupertino paling halus (flat iOS). */
    fun profile(style: ThemeStyleOption): Profile = when (style) {
        ThemeStyleOption.NEUMORPHISM -> Neumorphism
        ThemeStyleOption.GLASSMORPHISM -> Glass
        ThemeStyleOption.MATERIAL3 -> Material3
        ThemeStyleOption.CUPERTINO -> Cupertino
        ThemeStyleOption.COSMIC_ORANGE -> CosmicWell
        ThemeStyleOption.MIDNIGHT_FOREST -> ForestWell
        ThemeStyleOption.DESERT_TITANIUM -> DesertWell
        ThemeStyleOption.BURGUNDY_FROST -> BurgundyWell
        ThemeStyleOption.SAKURA_MIDNIGHT -> SakuraWell
    }

    /** Pure. Profil sumur untuk kartu besar; urutan kekuatan antar gaya sama dgn [profile]. */
    fun cardProfile(style: ThemeStyleOption): Profile = when (style) {
        ThemeStyleOption.NEUMORPHISM -> CardNeumorphism
        ThemeStyleOption.GLASSMORPHISM -> CardGlass
        ThemeStyleOption.MATERIAL3 -> CardMaterial3
        ThemeStyleOption.CUPERTINO -> CardCupertino
        ThemeStyleOption.COSMIC_ORANGE -> CardCosmicWell
        ThemeStyleOption.MIDNIGHT_FOREST -> CardForestWell
        ThemeStyleOption.DESERT_TITANIUM -> CardDesertWell
        ThemeStyleOption.BURGUNDY_FROST -> CardBurgundyWell
        ThemeStyleOption.SAKURA_MIDNIGHT -> CardSakuraWell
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

    /** [Batch 1.0.44] Pure. Geser lubang bayangan dalam (px, ke kanan-bawah) untuk kedalaman efektif [depthPx]. */
    fun shadowOffsetPx(depthPx: Float): Float = depthPx * SHADOW_OFFSET_FRACTION

    /** [Batch 1.0.44] Pure. Radius blur bayangan dalam (px), minimal [MIN_BLUR_PX]. */
    fun shadowBlurPx(depthPx: Float): Float = maxOf(MIN_BLUR_PX, depthPx * SHADOW_BLUR_FRACTION)

    /** [Batch 1.0.44] Pure. Geser lubang rim terang (px, ke kiri-atas) sehingga rim muncul di tepi bawah/kanan. */
    fun rimOffsetPx(depthPx: Float): Float = depthPx * RIM_OFFSET_FRACTION

    /** [Batch 1.0.44] Pure. Radius blur rim terang (px), minimal [MIN_BLUR_PX]. */
    fun rimBlurPx(depthPx: Float): Float = maxOf(MIN_BLUR_PX, depthPx * RIM_BLUR_FRACTION)

    /** [Batch 1.0.44] Pure. Alpha cat bayangan dalam jalur blur (profil x [SHADOW_ALPHA_GAIN], maks 1). */
    fun blurShadowAlpha(shadowAlpha: Float): Float = minOf(1f, shadowAlpha * SHADOW_ALPHA_GAIN)

    /** [Batch 1.0.44] Pure. Alpha cat rim jalur blur (profil x [RIM_ALPHA_GAIN], maks 1). */
    fun blurRimAlpha(rimAlpha: Float): Float = minOf(1f, rimAlpha * RIM_ALPHA_GAIN)

    /** [Batch 1.0.44] Pure. Margin persegi luar bingkai (px): cukup besar agar tepi buram bingkai jatuh di luar bentuk. */
    fun frameMarginPx(depthPx: Float): Float = shadowOffsetPx(depthPx) + 3f * shadowBlurPx(depthPx)
}
