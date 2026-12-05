package com.elprompter.promptvault.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

// ── Palet "Sakura Midnight" (Batch 1.0.108) ─────────────────────────────────────────────────────────────────────────
// Indigo malam (permukaan biru-ungu gelap) + sakura (aksen primer) + wisteria (sekunder) + emas pudar (peringatan, tersier) +
// kabut perak (slate). Kontras WCAG dihitung terhadap permukaan TERTERANG (SakuraSurfaceHighest, luminans 0,029):
//   teks utama 11,6:1 | teks sekunder 8,4:1 | outline 4,2:1 (komponen UI >= 3:1) | sakura 7,0:1 | wisteria 6,1:1 | emas 6,7:1
//   | kabut 7,9:1 | merah galat 5,7:1 | on-sakura/sakura 8,7:1 | on-wisteria/wisteria 7,0:1 | on-emas/emas 7,1:1
// Aturan 4 aksen proyek tetap: primary = sakura, tertiary = emas pudar (peringatan), error = ErrorRed (bersama), slate = kabut;
// `secondary` = wisteria (aksen jarang + ornamen dingin).
val SakuraBase = Color(0xFF0E1020)
val SakuraSurfaceLowest = Color(0xFF0A0B18)
val SakuraSurfaceLow = Color(0xFF12142A)
val SakuraSurfaceContainer = Color(0xFF181B33)
val SakuraSurfaceHigh = Color(0xFF21243E)
val SakuraSurfaceHighest = Color(0xFF2A2E49)
val SakuraTextPrimary = Color(0xFFF3EEF6)
val SakuraTextSecondary = Color(0xFFCFCBE0)
val SakuraOutline = Color(0xFF8D90AB)
val SakuraOutlineVariant = Color(0xFF363A56)
val SakuraBlossom = Color(0xFFF4A6C0)
val SakuraOnBlossom = Color(0xFF3B0F20)
val SakuraBlossomContainer = Color(0xFF5A2338)
val SakuraOnBlossomContainer = Color(0xFFFFD9E5)
val SakuraWisteria = Color(0xFFB8A6E8)
val SakuraOnWisteria = Color(0xFF2A1A55)
val SakuraWisteriaContainer = Color(0xFF3A2F66)
val SakuraOnWisteriaContainer = Color(0xFFE6DEFF)
val SakuraGold = Color(0xFFD9B26F)
val SakuraOnGold = Color(0xFF3A2803)
val SakuraGoldContainer = Color(0xFF5A430F)
val SakuraOnGoldContainer = Color(0xFFFFE6B3)
val SakuraMist = Color(0xFFC2C8DC)
val SakuraMistContainer = Color(0xFF2D3350)

private val SakuraSkyTop = Color(0xFF0A0C1E)
private val SakuraGround = Color(0xFF140B17)
private val SakuraDusk = Color(0xFFB0385F)
private val SakuraMoonHalo = Color(0xFF8A7BD6)
private val SakuraMoon = Color(0xFFF6E7C8)
private val SakuraBranch = Color(0xFF9C6B86)
private val SakuraRidgeFar = Color(0xFF1E1836)
private val SakuraSilhouette = Color(0xFF07050C)
private val SakuraCardBranch = Color(0xFFE9B9CC)
private val SakuraWave = Color(0xFFB8C0E8)

private const val SAKURA_HAIRLINE_DP = 0.8f
private const val SAKURA_LCG_MULTIPLIER = 1664525L
private const val SAKURA_LCG_INCREMENT = 1013904223L
private const val SAKURA_LCG_MASK = 0xFFFFFFFFL
private const val SAKURA_UNIT_SCALE = 16777216f

private const val BLOSSOM_PETALS = 5
private const val BLOSSOM_PETAL_SPREAD_RAD = 0.62f
private const val BLOSSOM_PETAL_BULGE = 0.95f
private const val DEG_TO_RAD = 0.017453292f

private const val STAR_COUNT = 44
private const val STAR_SEED = 2718
private const val STAR_BAND_FRACTION = 0.55f
private const val MOON_X_FRACTION = 0.80f
private const val PETAL_PER_SIDE = 9
private const val PETAL_SEED_LEFT = 1618
private const val PETAL_SEED_RIGHT = 3141
private const val PETAL_BASE_RADIUS_DP = 2.4f
private const val PETAL_STEP_RADIUS_DP = 0.6f
private const val PETAL_ROTATION_STEP_DEG = 37f
private const val RIDGE_SAMPLE_DP = 4f
private const val FUJI_CENTER_FRACTION = 0.60f
private const val FUJI_HALF_WIDTH_FRACTION = 0.42f
private const val FUJI_HEIGHT_DP = 54f
private const val FUJI_BASE_DP = 20f
private const val TORII_X_FRACTION = 0.14f
private const val PAGODA_X_FRACTION = 0.88f
private const val SILHOUETTE_BASE_DP = 14f
private const val PAGODA_TIERS = 3
private const val HILL_BASE_DP = 6f
private const val HILL_AMPLITUDE_DP = 7f
private const val HILL_PERIOD_DP = 120f
private const val WAVE_ROWS = 3
private const val WAVE_ARCS = 3
private const val CARD_STEM_P0_DX = -4f
private const val CARD_STEM_P0_Y = 8f
private const val CARD_STEM_P1_DX = 24f
private const val CARD_STEM_P1_Y = 10f
private const val CARD_STEM_P2_DX = 48f
private const val CARD_STEM_P2_Y = 24f
private const val CARD_STEM_P3_DX = 72f
private const val CARD_STEM_P3_Y = 32f

/** Bunga di sepanjang ranting: posisi pada batang (parameter 0..1), geser (dp), jari-jari (dp), putaran (derajat). */
private class BlossomSpec(
    val t: Float,
    val offsetXDp: Float,
    val offsetYDp: Float,
    val radiusDp: Float,
    val rotationDeg: Float
)

/** Bunga ranting latar (zona bebas kartu): semua di dalam pita atas, dijaga [SakuraTokens.heroReachDp]. */
private val TopBlossoms = listOf(
    BlossomSpec(0.16f, 2f, 10f, 7.0f, 10f),
    BlossomSpec(0.42f, -3f, -7f, 6.0f, 25f),
    BlossomSpec(0.66f, 4f, 9f, 5.5f, 40f),
    BlossomSpec(0.92f, -2f, 8f, 4.5f, 15f)
)

/** Kuntum kecil di batang latar: (parameter batang, geser x dp, geser y dp). */
private val TopBuds = listOf(Triple(0.30f, 3f, -4f), Triple(0.56f, -3f, 5f), Triple(0.80f, 3f, -4f))

/** Bunga ranting kartu (sprite 96 dp di pojok kanan-atas). */
private val CardBlossoms = listOf(
    BlossomSpec(0.35f, 0f, 7f, 6.2f, 15f),
    BlossomSpec(0.65f, 1f, -6f, 5.2f, 35f),
    BlossomSpec(0.95f, 0f, 6f, 4.2f, 10f)
)

/** Kelopak jatuh di sprite kartu: (jarak dari tepi kanan dp, y dp, jari-jari dp, putaran derajat). */
private val CardPetals = listOf(
    floatArrayOf(30f, 58f, 3.0f, 20f),
    floatArrayOf(54f, 72f, 2.6f, 50f)
)

/**
 * [Batch 1.0.108] Token gaya `ThemeStyleOption.SAKURA_MIDNIGHT` ("Sakura Midnight"): angka dan fungsi murni (tanpa Compose) supaya
 * bisa diuji unit, pola sama dengan [BurgundyTokens]. Semua ornamen STATIS: digambar sekali ke layer offscreen (latar) atau sprite
 * `ImageBitmap` (kartu), tanpa animasi, blur, shader runtime, atau bayangan. Komposisi: langit indigo bertabur bintang, bulan purnama
 * dan ranting sakura di kanan-atas, kelopak jatuh di margin kiri-kanan, siluet gunung/torii/pagoda di dasar; kartu = ranting sakura
 * (pojok kanan-atas) dan pola gelombang seigaiha (pojok kanan-bawah).
 *
 * Perbaikan "ornamen terhalang kartu": ornamen latar yang besar (bulan, ranting) SELALU berada di pita atas [HERO_BAND_MAX_DP]
 * (status bar + top bar, tidak pernah tertutup kartu) dan kelopak jatuh di margin samping, bukan di tengah layar tempat kartu
 * menutupinya; motif yang sama diulang DI atas kartu lewat sprite, jadi tetap terlihat saat kartu menutupi latar. Batas pita dijaga
 * tes ([heroReachDp]).
 *
 * Anggaran alfa (kontras teks sekunder [SakuraTextSecondary] tetap >= 4,5:1 di titik terburuk; dihitung di tes kontras):
 *  - latar: kabut senja .16, halo bulan .16, cakram bulan .26, bunga ranting .28, ranting .40, kelopak margin .30, gunung jauh .55
 *  - kartu (permukaan terterang + angkat putih .10): kilau .06, ranting .14, bunga .15, gelombang .10, kelopak .15
 */
internal object SakuraTokens {
    const val STAR_ALPHA = 0.50f
    const val DUSK_GLOW_ALPHA = 0.16f
    const val MOON_HALO_ALPHA = 0.16f
    const val MOON_DISC_ALPHA = 0.26f
    const val TOP_BLOSSOM_ALPHA = 0.28f
    const val BRANCH_ALPHA = 0.40f
    const val MARGIN_PETAL_ALPHA = 0.30f
    const val RIDGE_FAR_ALPHA = 0.55f
    const val RIDGE_NEAR_ALPHA = 0.92f
    const val SILHOUETTE_ALPHA = 0.92f
    const val CARD_GLOW_ALPHA = 0.06f
    const val CARD_BRANCH_ALPHA = 0.14f
    const val CARD_BLOSSOM_ALPHA = 0.15f
    const val CARD_WAVE_ALPHA = 0.10f
    const val CARD_PETAL_ALPHA = 0.15f

    /** Batas bawah pita atas yang tidak pernah tertutup kartu (dp dari tepi atas layar): status bar + top bar. */
    const val HERO_BAND_MAX_DP = 84f
    const val MOON_CENTER_Y_DP = 44f
    const val MOON_RADIUS_DP = 16f
    const val MOON_HALO_FACTOR = 2.4f

    const val STEM_P0_DX = -6f
    const val STEM_P0_Y = 6f
    const val STEM_P1_DX = 30f
    const val STEM_P1_Y = 10f
    const val STEM_P2_DX = 70f
    const val STEM_P2_Y = 46f
    const val STEM_P3_DX = 130f
    const val STEM_P3_Y = 56f

    /** Kelopak margin: jarak dari tepi layar (dp). Garis gambar ini di luar jangkauan padding kartu 16 dp. */
    const val PETAL_MARGIN_MIN_DP = 3f
    const val PETAL_MARGIN_MAX_DP = 11f

    const val CARD_ORNAMENT_MIN_HEIGHT_DP = 28f
    const val CARD_ORNAMENT_FULL_MIN_WIDTH_DP = 160f
    const val CARD_ORNAMENT_FULL_MIN_HEIGHT_DP = 52f
    const val TWIG_SPRITE_DP = 96f
    const val WAVE_SPRITE_WIDTH_DP = 132f
    const val WAVE_SPRITE_HEIGHT_DP = 40f
    const val WAVE_RADIUS_DP = 9f
    const val SEIGAIHA_MIN_FADE = 0.25f

    private const val FUJI_SLOPE_EXPONENT = 1.6f
    private const val TOP_REACH_STEPS = 20

    /** Tingkat ornamen kartu: tanpa (kartu pendek), ranting saja, atau ranting + gelombang. */
    enum class CardOrnamentLevel { NONE, TWIG, FULL }

    fun cardOrnamentLevel(widthDp: Float, heightDp: Float): CardOrnamentLevel = when {
        widthDp <= 0f || heightDp < CARD_ORNAMENT_MIN_HEIGHT_DP -> CardOrnamentLevel.NONE
        widthDp >= CARD_ORNAMENT_FULL_MIN_WIDTH_DP && heightDp >= CARD_ORNAMENT_FULL_MIN_HEIGHT_DP -> CardOrnamentLevel.FULL
        else -> CardOrnamentLevel.TWIG
    }

    /** Ukuran sprite dalam piksel: dibulatkan ke atas, minimal 1. */
    fun spritePx(dp: Float, density: Float): Int = ceil(dp * density).toInt().coerceAtLeast(1)

    /** Deret acak deterministik, nilai 0 sampai kurang dari 1: `count * 2` nilai (LCG), supaya bentuk latar stabil antar peluncuran. */
    fun scatter(count: Int, seed: Int): FloatArray {
        val n = count.coerceAtLeast(0) * 2
        val out = FloatArray(n)
        var state = seed.toLong() and SAKURA_LCG_MASK
        for (i in 0 until n) {
            state = (state * SAKURA_LCG_MULTIPLIER + SAKURA_LCG_INCREMENT) and SAKURA_LCG_MASK
            out[i] = (state shr 8).toFloat() / SAKURA_UNIT_SCALE
        }
        return out
    }

    /** Titik pada kurva bezier kubik satu dimensi untuk parameter [t] (0..1, dibatasi). */
    fun bezier(t: Float, p0: Float, p1: Float, p2: Float, p3: Float): Float {
        val u = t.coerceIn(0f, 1f)
        val v = 1f - u
        return v * v * v * p0 + 3f * v * v * u * p1 + 3f * v * u * u * p2 + u * u * u * p3
    }

    /** Jarak horizontal (dp, dari tepi kanan layar ke kiri) titik batang ranting latar pada parameter [t]. */
    fun stemDx(t: Float): Float = bezier(t, STEM_P0_DX, STEM_P1_DX, STEM_P2_DX, STEM_P3_DX)

    /** Posisi vertikal (dp dari tepi atas layar) titik batang ranting latar pada parameter [t]. */
    fun stemY(t: Float): Float = bezier(t, STEM_P0_Y, STEM_P1_Y, STEM_P2_Y, STEM_P3_Y)

    /**
     * Jangkauan terbawah (dp dari tepi atas) seluruh ornamen utama latar: halo bulan, batang, dan tiap bunga. Harus <= [HERO_BAND_MAX_DP]
     * supaya tidak ada yang tertutup kartu.
     */
    fun heroReachDp(): Float {
        var reach = maxOf(MOON_CENTER_Y_DP + MOON_RADIUS_DP * MOON_HALO_FACTOR, STEM_P3_Y)
        for (step in 0..TOP_REACH_STEPS) {
            reach = maxOf(reach, stemY(step.toFloat() / TOP_REACH_STEPS))
        }
        for (b in TopBlossoms) {
            reach = maxOf(reach, stemY(b.t) + b.offsetYDp + b.radiusDp)
        }
        for (bud in TopBuds) {
            reach = maxOf(reach, stemY(bud.first) + bud.third)
        }
        return reach
    }

    /** Jarak kelopak margin dari tepi layar (dp) untuk nilai acak [fraction] 0..1 (dibatasi). */
    fun marginPetalXDp(fraction: Float): Float =
        PETAL_MARGIN_MIN_DP + fraction.coerceIn(0f, 1f) * (PETAL_MARGIN_MAX_DP - PETAL_MARGIN_MIN_DP)

    /** Sudut (radian) kelopak ke-[index] dari [count] pada satu bunga, merata mengelilingi pusat mulai dari [rotationRad]. */
    fun petalAngleRad(index: Int, count: Int, rotationRad: Float): Float =
        if (count <= 0) rotationRad else rotationRad + (2.0 * PI * index / count).toFloat()

    /** Tinggi gunung jauh (dp di atas pangkal) pada posisi [xFraction]: kerucut dengan lereng melengkung, nol di luar [halfWidthFraction]. */
    fun fujiRise(xFraction: Float, centerFraction: Float, halfWidthFraction: Float, heightDp: Float): Float {
        if (halfWidthFraction <= 0f || heightDp <= 0f) return 0f
        val u = abs(xFraction - centerFraction) / halfWidthFraction
        return if (u >= 1f) 0f else heightDp * (1f - u).pow(FUJI_SLOPE_EXPONENT)
    }

    /** Tinggi bukit dekat (dp di atas dasar layar) pada posisi [xDp]: gelombang halus antara [baseDp] dan [baseDp] + [amplitudeDp]. */
    fun hillRise(xDp: Float, baseDp: Float, amplitudeDp: Float, periodDp: Float): Float =
        if (periodDp <= 0f) baseDp else baseDp + amplitudeDp * (0.5f + 0.5f * sin((2.0 * PI * xDp / periodDp).toFloat()))

    /** Jumlah kolom skala seigaiha untuk lebar sprite; 0 bila masukan tidak valid. */
    fun seigaihaColumns(widthDp: Float, radiusDp: Float): Int =
        if (widthDp <= 0f || radiusDp <= 0f) 0 else ceil(widthDp / (2f * radiusDp)).toInt() + 1

    /** Pengali alfa kolom ke-[indexFromRight]: 1 di kolom paling kanan, turun linear sampai [SEIGAIHA_MIN_FADE] di paling kiri. */
    fun seigaihaFade(indexFromRight: Int, count: Int): Float =
        if (count <= 1) 1f else 1f - (1f - SEIGAIHA_MIN_FADE) * indexFromRight.coerceIn(0, count - 1) / (count - 1)
}

/** Bunga sakura lima kelopak (kelopak = lensa dari pusat ke ujung), digambar sebagai isian. */
private fun Path.blossom(cx: Float, cy: Float, r: Float, rotationRad: Float) {
    for (i in 0 until BLOSSOM_PETALS) {
        val a = SakuraTokens.petalAngleRad(i, BLOSSOM_PETALS, rotationRad)
        val lx = cx + cos(a - BLOSSOM_PETAL_SPREAD_RAD) * r * BLOSSOM_PETAL_BULGE
        val ly = cy + sin(a - BLOSSOM_PETAL_SPREAD_RAD) * r * BLOSSOM_PETAL_BULGE
        val rx = cx + cos(a + BLOSSOM_PETAL_SPREAD_RAD) * r * BLOSSOM_PETAL_BULGE
        val ry = cy + sin(a + BLOSSOM_PETAL_SPREAD_RAD) * r * BLOSSOM_PETAL_BULGE
        moveTo(cx, cy)
        quadraticTo(lx, ly, cx + cos(a) * r, cy + sin(a) * r)
        quadraticTo(rx, ry, cx, cy)
        close()
    }
}

/** Siluet satu lapisan bukit/gunung: isian tertutup sampai tepi bawah layar; [rise] = tinggi dp di atas dasar pada posisi (xDp, lebarDp). */
private fun ridgeSilhouette(wPx: Float, hPx: Float, density: Float, rise: (Float, Float) -> Float): Path {
    val fill = Path()
    val wDp = wPx / density
    val samples = ceil(wDp / RIDGE_SAMPLE_DP).toInt()
    for (k in 0..samples) {
        val xDp = minOf(wDp, k * RIDGE_SAMPLE_DP)
        if (k == 0) fill.moveTo(0f, hPx)
        fill.lineTo(xDp * density, hPx - rise(xDp, wDp) * density)
    }
    fill.lineTo(wPx, hPx)
    fill.close()
    return fill
}

/** Gerbang torii: dua tiang, balok bawah, dan balok atas yang ujungnya melengkung ke atas. */
private fun Path.torii(cx: Float, baseY: Float, d: Float) {
    val halfSpan = 14f * d
    val pillar = 2.6f * d
    val top = baseY - 34f * d
    addRect(Rect(cx - halfSpan - pillar / 2f, top, cx - halfSpan + pillar / 2f, baseY))
    addRect(Rect(cx + halfSpan - pillar / 2f, top, cx + halfSpan + pillar / 2f, baseY))
    addRect(Rect(cx - halfSpan, top + 9f * d, cx + halfSpan, top + 11.2f * d))
    moveTo(cx - 25f * d, top - 4f * d)
    quadraticTo(cx, top + 1.5f * d, cx + 25f * d, top - 4f * d)
    lineTo(cx + 22f * d, top + 2.5f * d)
    quadraticTo(cx, top + 7f * d, cx - 22f * d, top + 2.5f * d)
    close()
}

/** Pagoda bertingkat: tiap tingkat = badan + atap melebar, makin ke atas makin sempit, ditutup tiang puncak. */
private fun Path.pagoda(cx: Float, baseY: Float, d: Float) {
    var y = baseY
    var half = 13f * d
    repeat(PAGODA_TIERS) {
        val bodyH = 6f * d
        val roofH = 4.5f * d
        val bodyHalf = half * 0.62f
        addRect(Rect(cx - bodyHalf, y - bodyH, cx + bodyHalf, y))
        moveTo(cx - half - 2f * d, y - bodyH)
        quadraticTo(cx - half * 0.5f, y - bodyH - roofH * 0.35f, cx, y - bodyH - roofH)
        quadraticTo(cx + half * 0.5f, y - bodyH - roofH * 0.35f, cx + half + 2f * d, y - bodyH)
        close()
        y -= bodyH + roofH * 0.6f
        half *= 0.78f
    }
    addRect(Rect(cx - 0.7f * d, y - 9f * d, cx + 0.7f * d, y))
}

/**
 * [Batch 1.0.108] Latar Sakura Midnight. Seluruh latar digambar SEKALI (`drawWithCache`) ke layer offscreen, lalu hanya disalin ke
 * layar; tidak ada animasi. Urutan: langit -> kabut senja -> bintang -> bulan (halo, cakram, kawah) -> gunung jauh -> pagoda + torii ->
 * bukit dekat -> ranting sakura (batang, ranting kecil, kuntum, bunga) -> kelopak jatuh di margin. Ornamen besar hanya di pita atas
 * ([SakuraTokens.HERO_BAND_MAX_DP]) dan dasar layar; tengah layar (tempat kartu) hanya berisi bintang dan kelopak margin.
 */
internal fun Modifier.sakuraBackdrop(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithCache {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) {
            onDrawBehind { }
        } else {
            val d = density
            val sky = Brush.verticalGradient(0f to SakuraSkyTop, 0.55f to SakuraBase, 1f to SakuraGround, startY = 0f, endY = h)
            val glowRadius = w * 0.95f
            val glowCenter = Offset(w * 0.28f, h * 0.96f)
            val glow = Brush.radialGradient(
                0f to SakuraDusk.copy(alpha = SakuraTokens.DUSK_GLOW_ALPHA),
                0.5f to SakuraDusk.copy(alpha = SakuraTokens.DUSK_GLOW_ALPHA * 0.35f),
                1f to Color.Transparent,
                center = glowCenter,
                radius = glowRadius
            )
            val starSeed = SakuraTokens.scatter(STAR_COUNT, STAR_SEED)
            val stars = ArrayList<Offset>()
            for (i in 0 until STAR_COUNT) {
                stars.add(Offset(starSeed[i * 2] * w, starSeed[i * 2 + 1] * h * STAR_BAND_FRACTION))
            }
            val mc = Offset(w * MOON_X_FRACTION, SakuraTokens.MOON_CENTER_Y_DP * d)
            val mr = SakuraTokens.MOON_RADIUS_DP * d
            val halo = Brush.radialGradient(
                0f to SakuraMoonHalo.copy(alpha = SakuraTokens.MOON_HALO_ALPHA),
                0.45f to SakuraMoonHalo.copy(alpha = SakuraTokens.MOON_HALO_ALPHA * 0.4f),
                1f to Color.Transparent,
                center = mc,
                radius = mr * SakuraTokens.MOON_HALO_FACTOR
            )
            val disc = Brush.radialGradient(
                0f to SakuraMoon.copy(alpha = SakuraTokens.MOON_DISC_ALPHA),
                0.8f to SakuraMoon.copy(alpha = SakuraTokens.MOON_DISC_ALPHA * 0.85f),
                1f to SakuraMoon.copy(alpha = SakuraTokens.MOON_DISC_ALPHA * 0.6f),
                center = Offset(mc.x - mr * 0.18f, mc.y - mr * 0.18f),
                radius = mr * 1.25f
            )
            val craters = listOf(
                Triple(-0.30f, -0.20f, 0.26f),
                Triple(0.28f, 0.10f, 0.20f),
                Triple(-0.05f, 0.42f, 0.16f)
            )
            val farRidge = ridgeSilhouette(w, h, d) { xDp, wDp ->
                val x = xDp / wDp
                FUJI_BASE_DP + maxOf(
                    SakuraTokens.fujiRise(x, FUJI_CENTER_FRACTION, FUJI_HALF_WIDTH_FRACTION, FUJI_HEIGHT_DP),
                    SakuraTokens.fujiRise(x, 0.16f, 0.30f, 22f),
                    SakuraTokens.fujiRise(x, 0.96f, 0.25f, 18f)
                )
            }
            val nearHills = ridgeSilhouette(w, h, d) { xDp, _ ->
                SakuraTokens.hillRise(xDp, HILL_BASE_DP, HILL_AMPLITUDE_DP, HILL_PERIOD_DP)
            }
            val landmarks = Path().apply {
                torii(w * TORII_X_FRACTION, h - SILHOUETTE_BASE_DP * d, d)
                pagoda(w * PAGODA_X_FRACTION, h - SILHOUETTE_BASE_DP * d, d)
            }
            val stem = Path().apply {
                moveTo(w - SakuraTokens.STEM_P0_DX * d, SakuraTokens.STEM_P0_Y * d)
                cubicTo(
                    w - SakuraTokens.STEM_P1_DX * d, SakuraTokens.STEM_P1_Y * d,
                    w - SakuraTokens.STEM_P2_DX * d, SakuraTokens.STEM_P2_Y * d,
                    w - SakuraTokens.STEM_P3_DX * d, SakuraTokens.STEM_P3_Y * d
                )
            }
            val twigs = Path()
            val blossoms = Path()
            val centers = ArrayList<Offset>()
            for (b in TopBlossoms) {
                val sx = w - SakuraTokens.stemDx(b.t) * d
                val sy = SakuraTokens.stemY(b.t) * d
                val bx = w - (SakuraTokens.stemDx(b.t) + b.offsetXDp) * d
                val by = (SakuraTokens.stemY(b.t) + b.offsetYDp) * d
                twigs.moveTo(sx, sy)
                twigs.lineTo(bx, by)
                blossoms.blossom(bx, by, b.radiusDp * d, b.rotationDeg * DEG_TO_RAD)
                centers.add(Offset(bx, by))
            }
            val buds = ArrayList<Offset>()
            for (bud in TopBuds) {
                buds.add(Offset(w - (SakuraTokens.stemDx(bud.first) + bud.second) * d, (SakuraTokens.stemY(bud.first) + bud.third) * d))
            }
            val petals = Path()
            for (side in 0..1) {
                val v = SakuraTokens.scatter(PETAL_PER_SIDE, if (side == 0) PETAL_SEED_LEFT else PETAL_SEED_RIGHT)
                for (i in 0 until PETAL_PER_SIDE) {
                    val edge = SakuraTokens.marginPetalXDp(v[i * 2]) * d
                    val px = if (side == 0) edge else w - edge
                    val radius = (PETAL_BASE_RADIUS_DP + (i % 3) * PETAL_STEP_RADIUS_DP) * d
                    petals.blossom(px, v[i * 2 + 1] * h, radius, i * PETAL_ROTATION_STEP_DEG * DEG_TO_RAD)
                }
            }
            onDrawBehind {
                drawRect(brush = sky)
                drawRect(
                    brush = glow,
                    topLeft = Offset(glowCenter.x - glowRadius, glowCenter.y - glowRadius),
                    size = Size(glowRadius * 2f, glowRadius * 2f)
                )
                drawPoints(
                    points = stars,
                    pointMode = PointMode.Points,
                    color = SakuraMoon.copy(alpha = SakuraTokens.STAR_ALPHA),
                    strokeWidth = 1.4f * d,
                    cap = StrokeCap.Round
                )
                drawCircle(brush = halo, radius = mr * SakuraTokens.MOON_HALO_FACTOR, center = mc)
                drawCircle(brush = disc, radius = mr, center = mc)
                for (c in craters) {
                    drawCircle(color = SakuraBase.copy(alpha = 0.10f), radius = mr * c.third, center = Offset(mc.x + mr * c.first, mc.y + mr * c.second))
                }
                drawPath(path = farRidge, color = SakuraRidgeFar.copy(alpha = SakuraTokens.RIDGE_FAR_ALPHA))
                drawPath(path = landmarks, color = SakuraSilhouette.copy(alpha = SakuraTokens.SILHOUETTE_ALPHA))
                drawPath(path = nearHills, color = SakuraSilhouette.copy(alpha = SakuraTokens.RIDGE_NEAR_ALPHA))
                drawPath(path = stem, color = SakuraBranch.copy(alpha = SakuraTokens.BRANCH_ALPHA), style = Stroke(width = 1.5f * d, cap = StrokeCap.Round))
                drawPath(path = twigs, color = SakuraBranch.copy(alpha = SakuraTokens.BRANCH_ALPHA), style = Stroke(width = 1f * d, cap = StrokeCap.Round))
                drawPoints(points = buds, pointMode = PointMode.Points, color = SakuraBlossom.copy(alpha = SakuraTokens.TOP_BLOSSOM_ALPHA), strokeWidth = 3.2f * d, cap = StrokeCap.Round)
                drawPath(path = blossoms, color = SakuraBlossom.copy(alpha = SakuraTokens.TOP_BLOSSOM_ALPHA))
                drawPoints(points = centers, pointMode = PointMode.Points, color = SakuraMoon.copy(alpha = 0.45f), strokeWidth = 2f * d, cap = StrokeCap.Round)
                drawPath(path = petals, color = SakuraBlossom.copy(alpha = SakuraTokens.MARGIN_PETAL_ALPHA))
            }
        }
    }

/** Sprite ornamen kartu hasil prarender: sekali per densitas, dipakai semua kartu. */
private class SakuraSprites(
    val density: Float,
    val twig: ImageBitmap,
    val waves: ImageBitmap
)

/** Hanya diakses dari thread UI (fase draw Compose); sengaja tanpa kunci. */
private var sakuraSpriteCache: SakuraSprites? = null

private fun sakuraSprites(density: Density): SakuraSprites {
    val cached = sakuraSpriteCache
    if (cached != null && cached.density == density.density) return cached
    val built = SakuraSprites(
        density = density.density,
        twig = renderSakuraSprite(density, SakuraTokens.TWIG_SPRITE_DP, SakuraTokens.TWIG_SPRITE_DP, glow = { spriteTwigGlow() }) { spriteTwig() },
        waves = renderSakuraSprite(density, SakuraTokens.WAVE_SPRITE_WIDTH_DP, SakuraTokens.WAVE_SPRITE_HEIGHT_DP) { spriteWaves() }
    )
    sakuraSpriteCache = built
    return built
}

/**
 * [Batch 1.0.109] Sprite dirender SEKALI lewat [renderReliefSprite]: [glow] = kilau halus (tanpa relief), [shapes] = bentuk keras yang
 * diberi relief timbul (bayangan jatuh + tepi bawah-kanan digelapkan, di-bake ke bitmap yang sama).
 */
private fun renderSakuraSprite(
    density: Density,
    widthDp: Float,
    heightDp: Float,
    glow: (DrawScope.() -> Unit)? = null,
    shapes: (DrawScope.() -> Unit)? = null
): ImageBitmap = renderReliefSprite(
    density,
    SakuraTokens.spritePx(widthDp, density.density),
    SakuraTokens.spritePx(heightDp, density.density),
    glow,
    shapes
)

/** Kilau wisteria di pojok kanan-atas sprite ranting: halus, TIDAK ikut diberi relief. */
private fun DrawScope.spriteTwigGlow() {
    val w = size.width
    val glowR = SakuraTokens.TWIG_SPRITE_DP * density
    val glow = Brush.radialGradient(
        0f to SakuraMoonHalo.copy(alpha = SakuraTokens.CARD_GLOW_ALPHA),
        0.5f to SakuraMoonHalo.copy(alpha = SakuraTokens.CARD_GLOW_ALPHA * 0.3f),
        1f to Color.Transparent,
        center = Offset(w, 0f),
        radius = glowR
    )
    drawRect(brush = glow, topLeft = Offset(w - glowR, 0f), size = Size(glowR, glowR))
}

/** Ranting sakura di pojok kanan-atas sprite: batang melengkung, tiga bunga berkuntum, dua kelopak jatuh (bentuk keras, diberi relief). */
private fun DrawScope.spriteTwig() {
    val d = density
    val w = size.width
    val stem = Path().apply {
        moveTo(w - CARD_STEM_P0_DX * d, CARD_STEM_P0_Y * d)
        cubicTo(
            w - CARD_STEM_P1_DX * d, CARD_STEM_P1_Y * d,
            w - CARD_STEM_P2_DX * d, CARD_STEM_P2_Y * d,
            w - CARD_STEM_P3_DX * d, CARD_STEM_P3_Y * d
        )
    }
    drawPath(path = stem, color = SakuraCardBranch.copy(alpha = SakuraTokens.CARD_BRANCH_ALPHA), style = Stroke(width = SAKURA_HAIRLINE_DP * d, cap = StrokeCap.Round))
    val twigs = Path()
    val blossoms = Path()
    for (b in CardBlossoms) {
        val sx = w - SakuraTokens.bezier(b.t, CARD_STEM_P0_DX, CARD_STEM_P1_DX, CARD_STEM_P2_DX, CARD_STEM_P3_DX) * d
        val sy = SakuraTokens.bezier(b.t, CARD_STEM_P0_Y, CARD_STEM_P1_Y, CARD_STEM_P2_Y, CARD_STEM_P3_Y) * d
        val bx = sx - b.offsetXDp * d
        val by = sy + b.offsetYDp * d
        twigs.moveTo(sx, sy)
        twigs.lineTo(bx, by)
        blossoms.blossom(bx, by, b.radiusDp * d, b.rotationDeg * DEG_TO_RAD)
    }
    drawPath(path = twigs, color = SakuraCardBranch.copy(alpha = SakuraTokens.CARD_BRANCH_ALPHA), style = Stroke(width = 0.6f * d, cap = StrokeCap.Round))
    drawPath(path = blossoms, color = SakuraBlossom.copy(alpha = SakuraTokens.CARD_BLOSSOM_ALPHA))
    val petals = Path()
    for (p in CardPetals) {
        petals.blossom(w - p[0] * d, p[1] * d, p[2] * d, p[3] * DEG_TO_RAD)
    }
    drawPath(path = petals, color = SakuraBlossom.copy(alpha = SakuraTokens.CARD_PETAL_ALPHA))
}

/** Pola seigaiha di pojok kanan-bawah sprite: baris skala setengah lingkaran bersusun, memudar ke kiri. */
private fun DrawScope.spriteWaves() {
    val d = density
    val r = SakuraTokens.WAVE_RADIUS_DP * d
    val columns = SakuraTokens.seigaihaColumns(size.width / d, SakuraTokens.WAVE_RADIUS_DP)
    val stroke = Stroke(width = SAKURA_HAIRLINE_DP * d, cap = StrokeCap.Round)
    for (c in 0 until columns) {
        val path = Path()
        for (row in 0 until WAVE_ROWS) {
            val cx = size.width - r - c * 2f * r - (row % 2) * r
            val cy = size.height - row * r * 0.55f
            for (k in 0 until WAVE_ARCS) {
                val rr = r * (1f - k * 0.32f)
                path.arcTo(Rect(cx - rr, cy - rr, cx + rr, cy + rr), 180f, 180f, true)
            }
        }
        val alpha = SakuraTokens.CARD_WAVE_ALPHA * SakuraTokens.seigaihaFade(c, columns)
        drawPath(path = path, color = SakuraWave.copy(alpha = alpha), style = stroke)
    }
}

/**
 * [Batch 1.0.108] Ornamen kartu Sakura Midnight, digambar DI BELAKANG isi kartu seperti [burgundyCardOrnament].
 * Sprite prarender: FULL = ranting + gelombang (2 gambar), TWIG = ranting saja (1 gambar), kartu pendek = 0.
 * [Batch 1.0.109] Bentuk keras sprite memakai relief timbul yang di-bake sekali (lihat [ReliefMath]); per-frame tetap `drawImage` 1:1.
 */
internal fun Modifier.sakuraCardOrnament(): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val level = SakuraTokens.cardOrnamentLevel(w / density, h / density)
    if (level == SakuraTokens.CardOrnamentLevel.NONE) {
        onDrawBehind { }
    } else {
        val sprites = sakuraSprites(this)
        val twigOnly = level == SakuraTokens.CardOrnamentLevel.TWIG
        onDrawBehind {
            drawImage(sprites.twig, Offset(w - sprites.twig.width, 0f))
            if (!twigOnly) {
                drawImage(sprites.waves, Offset(w - sprites.waves.width, h - sprites.waves.height))
            }
        }
    }
}
