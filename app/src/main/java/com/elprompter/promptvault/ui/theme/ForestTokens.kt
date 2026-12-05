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
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

// <pure-begin> (tanpa tipe Compose; dikompilasi/diuji terpisah di sandbox)

/**
 * [Batch 1.0.43] Token gaya `ThemeStyleOption.MIDNIGHT_FOREST` ("Midnight Forest"): angka dan fungsi murni.
 *
 * Identitas: hutan pinus di tengah malam. Latar app = langit navy-ultramarine (Batch 1.0.78; dulu hijau-hitam), bulan purnama berbayang di kiri atas
 * (satu-satunya sumber cahaya, searah dengan sumur/bevel kartu), tiga lapis siluet pinus dengan kabut tipis di
 * antaranya (makin dekat makin gelap = perspektif udara), kunang-kunang, dan segelintir bintang. Kartu = sumur
 * `insetWell` biasa + ornamen sulur pakis (kanan-atas) dengan kilau foxfire dan kunang-kunang, serta deretan
 * pinus mini (kanan-bawah).
 *
 * ANGGARAN GPU (SYARAT KERAS user; aturan sama dengan Cosmic Orange, pelajaran Batch 1.0.39): pekerjaan mahal
 * dikerjakan SEKALI, tiap frame hanya menempel hasilnya.
 * - Latar: SATU layer offscreen (`graphicsLayer` Offscreen) yang dirender sekali (14 op gambar); tiap frame =
 *   1 blit tekstur. Layer ini SATU-SATUNYA yang boleh offscreen, dan WAJIB saudara (sibling) Surface di root
 *   (`MainActivity`), bukan modifier-nya.
 * - Kartu: ornamen di-prarender SEKALI per densitas ke `ImageBitmap` kecil (kilau, sulur, deretan pinus); tiap kartu
 *   hanya 1-2 `drawImage` 1:1 tanpa shader. Cache sprite global (< 2 MB di densitas 4x), dibangun saat kartu pertama digambar.
 * - DILARANG: blur, RenderEffect, shadow native, animasi/infinite transition, sensor, layer offscreen per kartu, dan
 *   gradien/path/goresan yang digambar langsung per kartu per frame. Kunang-kunang SENGAJA statis.
 *
 * Batas alpha di bawah dihitung WCAG terhadap [ForestTextSecondary] (lihat KDoc di sana): menaikkannya tanpa
 * menghitung ulang kontras = regresi keterbacaan.
 */
object ForestTokens {
    /** Alpha puncak kilap bulan (kiri-atas bola). Di atas halo: teks sekunder >= 5,6:1, ikon primary >= 5,9:1. */
    const val MOON_ALPHA = 0.14f

    /** Alpha puncak halo bulan (jatuh ke 0 di tepi radius). */
    const val MOON_HALO_ALPHA = 0.10f

    /** Alpha hitam terminator (sisi gelap bola bulan); hanya menggelapkan, tidak menurunkan kontras. */
    const val MOON_TERMINATOR_ALPHA = 0.34f

    /** Alpha puncak pendar ultramarine di tengah-kanan layar. */
    const val CANOPY_GLOW_ALPHA = 0.09f

    /** Alpha puncak kabut di antara lapisan pinus. */
    const val MIST_ALPHA = 0.05f

    /** Alpha isi tiga lapis pinus: jauh (terang, biru-hijau) -> dekat (hampir hitam). Lapisan dekat menggelapkan = kontras naik. */
    const val FAR_RIDGE_ALPHA = 0.55f
    const val MID_RIDGE_ALPHA = 0.78f
    const val NEAR_RIDGE_ALPHA = 0.92f

    /** Kunang-kunang: halo lembut dan inti kecil. */
    const val FIREFLY_HALO_ALPHA = 0.06f
    const val FIREFLY_CORE_ALPHA = 0.75f

    /** Alpha puncak kilau foxfire di pojok kanan-atas kartu. */
    const val CARD_GLOW_ALPHA = 0.10f

    /** Alpha daun sulur dan pinus mini di kartu. */
    const val CARD_LEAF_ALPHA = 0.14f
    const val CARD_TREE_ALPHA = 0.14f

    /** Tebal border kartu ("rim cahaya bulan"), dp. */
    const val RIM_WIDTH_DP = 1f

    /** Bintang latar (hanya di sepertiga atas) dan kunang-kunang: jumlah dan benih tetap (hasil identik tiap proses). */
    const val BACKDROP_STAR_COUNT = 34
    const val BACKDROP_STAR_SEED = 2718
    const val BACKDROP_FIREFLY_COUNT = 16
    const val BACKDROP_FIREFLY_SEED = 3141

    /** Sprite kartu kanan-atas (kilau + sulur + kunang-kunang), dp. */
    const val CARD_SPRITE_WIDTH_DP = 140f
    const val CARD_SPRITE_HEIGHT_DP = 96f

    /** Radius kilau foxfire, dp; harus muat di sprite kanan-atas dan sprite kilau (persegi sebesar radius). */
    const val CARD_GLOW_RADIUS_DP = 88f

    /** Jangkauan sulur + kunang-kunang dari pojok kanan-atas kartu, dp (titik terjauh); harus muat di sprite kanan-atas. */
    const val VINE_EXTENT_X_DP = 84f
    const val VINE_EXTENT_Y_DP = 58f

    /** Sprite deretan pinus mini kanan-bawah, dp, dan tinggi pohon tertinggi; pohon harus muat di sprite. */
    const val TREELINE_SPRITE_WIDTH_DP = 120f
    const val TREELINE_SPRITE_HEIGHT_DP = 44f
    const val TREELINE_MAX_TREE_DP = 38f

    /** Di bawah tinggi ini kartu TANPA ornamen sama sekali. */
    const val CARD_ORNAMENT_MIN_HEIGHT_DP = 28f

    /** Ornamen penuh (sulur + pinus mini) hanya bila kartu minimal selebar/setinggi ini; di bawahnya kilau saja. */
    const val CARD_ORNAMENT_FULL_MIN_WIDTH_DP = 160f
    const val CARD_ORNAMENT_FULL_MIN_HEIGHT_DP = 52f

    /** Pohon terpendek = porsi ini dari tinggi maksimum lapisannya (variasi siluet). */
    const val MIN_PINE_HEIGHT_FRACTION = 0.55f

    private const val LCG_MULTIPLIER = 1664525L
    private const val LCG_INCREMENT = 1013904223L
    private const val LCG_MASK = 0xFFFFFFFFL
    private const val LCG_SHIFT = 8
    private const val LCG_RANGE = 16777216f
    private const val BRIGHT_STAR_FRACTION = 0.12f

    /** Seberapa banyak ornamen yang digambar untuk kartu berukuran tertentu. */
    enum class CardOrnamentLevel { NONE, GLOW, FULL }

    /** Jumlah bintang per tingkat: redup kecil dan terang. Jumlahnya selalu sama dengan `count` (0 bila `count <= 0`). */
    data class StarTiers(val tiny: Int, val bright: Int)

    /** Pure. Tingkat ornamen kartu menurut ukuran (dp). */
    fun cardOrnamentLevel(widthDp: Float, heightDp: Float): CardOrnamentLevel = when {
        widthDp <= 0f || heightDp < CARD_ORNAMENT_MIN_HEIGHT_DP -> CardOrnamentLevel.NONE
        widthDp < CARD_ORNAMENT_FULL_MIN_WIDTH_DP || heightDp < CARD_ORNAMENT_FULL_MIN_HEIGHT_DP -> CardOrnamentLevel.GLOW
        else -> CardOrnamentLevel.FULL
    }

    /** Pure. Ukuran sprite dalam piksel: dp x densitas dibulatkan ke atas, minimal 1 px. */
    fun spritePx(dp: Float, density: Float): Int = ceil(dp * density).toInt().coerceAtLeast(1)

    /**
     * Pure. Sebaran deterministik (LCG 32-bit): `[x0, y0, x1, y1, ...]` ternormalisasi, tiap nilai >= 0 dan < 1.
     * Benih sama = hasil sama, sehingga latar tidak "berkedip" antar rekomposisi/proses dan tes bisa membuktikannya.
     */
    fun scatter(count: Int, seed: Int): FloatArray {
        if (count <= 0) return FloatArray(0)
        val out = FloatArray(count * 2)
        var state = seed.toLong() and LCG_MASK
        for (i in out.indices) {
            state = (state * LCG_MULTIPLIER + LCG_INCREMENT) and LCG_MASK
            out[i] = (state ushr LCG_SHIFT).toFloat() / LCG_RANGE
        }
        return out
    }

    /** Pure. Tinggi relatif tiap pohon, di [MIN_PINE_HEIGHT_FRACTION] sampai < 1; deterministik per benih. */
    fun pineHeights(count: Int, seed: Int): FloatArray {
        val raw = scatter(count, seed)
        return FloatArray(count.coerceAtLeast(0)) { i ->
            MIN_PINE_HEIGHT_FRACTION + (1f - MIN_PINE_HEIGHT_FRACTION) * raw[i * 2]
        }
    }

    /** Pure. Jumlah pohon satu lapisan untuk lebar layar [widthDp] dengan jarak antar-pohon [stepDp]; minimal 3. */
    fun pineCount(widthDp: Float, stepDp: Float): Int {
        if (widthDp <= 0f || stepDp <= 0f) return MIN_PINE_COUNT
        return ceil(widthDp / stepDp).toInt().coerceAtLeast(MIN_PINE_COUNT)
    }

    private const val MIN_PINE_COUNT = 3

    /** Pure. Bagi [count] bintang ke dua tingkat; selalu ada >= 1 bintang terang bila [count] > 0. */
    fun starTierCounts(count: Int): StarTiers {
        if (count <= 0) return StarTiers(0, 0)
        val bright = (count * BRIGHT_STAR_FRACTION).toInt().coerceAtLeast(1)
        return StarTiers(tiny = (count - bright).coerceAtLeast(0), bright = bright)
    }

    /** Pure. Petakan nilai ternormalisasi [unit] (0..1) ke zona vertikal [topFraction]..[bottomFraction] dari tinggi layar. */
    fun zoneFraction(unit: Float, topFraction: Float, bottomFraction: Float): Float =
        topFraction + unit.coerceIn(0f, 1f) * (bottomFraction - topFraction)

    /** Pure. Satu sumbu kurva Bezier kuadrat pada [t] (0..1) dengan titik kontrol [a], [c], [b]. */
    fun quadAt(t: Float, a: Float, c: Float, b: Float): Float {
        val u = 1f - t
        return u * u * a + 2f * u * t * c + t * t * b
    }

    /** Pure. Sudut singgung (radian) kurva Bezier kuadrat pada [t], titik (ax,ay) kontrol (cx,cy) akhir (bx,by). */
    fun quadTangentRad(t: Float, ax: Float, ay: Float, cx: Float, cy: Float, bx: Float, by: Float): Float {
        val u = 1f - t
        val dx = 2f * u * (cx - ax) + 2f * t * (bx - cx)
        val dy = 2f * u * (cy - ay) + 2f * t * (by - cy)
        return atan2(dy, dx)
    }
}

// <pure-end>

// ---- Palet Midnight Forest. Neutral = navy-ultramarine gelap (Batch 1.0.78; sebelumnya hijau-hitam); aksen = hijau zamrud (primary) berpadu ultramarine (secondary),
// kunang-kunang kuning (tertiary/peringatan), aquamarine (slot Pengaturan, jembatan zamrud-ultramarine). Batch 1.0.77: aksen
// sebelumnya pakis / biru bulan pucat / foxglove ungu diganti atas permintaan user.
// Kontras dihitung manual (rumus luminans relatif W3C), worst-case di permukaan PALING TERANG (Highest), sama
// metodologi dengan palet gaya lain di Color.kt. ----

/** Latar hutan malam (digambar `forestBackdrop`; `colorScheme.background` sendiri TRANSPARAN agar ornamen terlihat). */
val ForestBase = Color(0xFF060A18)
val ForestSurfaceLowest = Color(0xFF04070F)
val ForestSurfaceLow = Color(0xFF0A1020)
val ForestSurface = Color(0xFF0A1020)
val ForestSurfaceContainer = Color(0xFF111A30)
val ForestSurfaceHigh = Color(0xFF18243F)
val ForestSurfaceHighest = Color(0xFF202F52)

/** Teks utama vs permukaan Lowest..Highest: 17,60:1 .. 11,54:1; vs latar 17,23:1. */
val ForestTextPrimary = Color(0xFFEAF0FA)

/**
 * Teks sekunder vs permukaan Lowest..Highest: 12,61:1 .. 8,27:1. Worst-case ornamen kartu (kilau foxfire 0,10 +
 * angkat alas putih 0,10): 6,67:1; daun/pinus mini (0,14 + angkat 0,10): 6,27:1; alas kartu terterang (putih 0,12): 5,70:1.
 * Worst-case latar (kilap bulan 0,14 di atas halo 0,10): 5,70:1; kabut di atas pinus jauh: 5,30:1.
 * (Batch 1.0.78: dihitung ulang setelah netral hijau-hitam diganti navy-ultramarine.)
 */
val ForestTextSecondary = Color(0xFFC2CDE4)

/** Outline fungsional vs permukaan: 6,49:1 (Lowest) .. 4,26:1 (Highest), >= 3:1 (WCAG 1.4.11). */
val ForestOutline = Color(0xFF8392B8)
val ForestOutlineVariant = Color(0xFF2E3A5C) // divider dekoratif, tidak wajib 3:1 (kebijakan sama dgn OutlineVariant)

/** Primary: hijau zamrud. vs Lowest..Highest 11,40:1 .. 7,47:1; onPrimary 8,99:1 (teks di container 7,59:1). */
val ForestEmerald = Color(0xFF3DDC97)
val ForestOnEmerald = Color(0xFF03281A)
val ForestEmeraldContainer = Color(0xFF10523A)
val ForestOnEmeraldContainer = Color(0xFFC2F5DC)

/** Secondary: ultramarine (terang untuk latar gelap; lawan hue zamrud). vs Lowest..Highest 8,22:1 .. 5,39:1; onSecondary 6,47:1 (teks di container 8,99:1). */
val ForestUltramarine = Color(0xFF8BA0FF)
val ForestOnUltramarine = Color(0xFF0B1A5E)
val ForestUltramarineContainer = Color(0xFF1F2F8A)
val ForestOnUltramarineContainer = Color(0xFFDCE3FF)

/** Tertiary (dipakai sbg peringatan di app): kuning kunang-kunang, tetap terbaca sbg amber. vs Highest 8,16:1; onTertiary 9,36:1 (container 8,85:1). */
val ForestFirefly = Color(0xFFE9C95B)
val ForestOnFirefly = Color(0xFF2F2500)
val ForestFireflyContainer = Color(0xFF4D3F0E)
val ForestOnFireflyContainer = Color(0xFFFFEDB0)

/** Aksen ke-4 (slot "Pengaturan"): aquamarine, jembatan zamrud-ultramarine. vs Lowest..Highest 12,48:1 .. 8,18:1; teks/ikon di container 8,92:1 (D4FBF6). */
val ForestAquamarine = Color(0xFF5AE0D0)
val ForestAquamarineContainer = Color(0xFF0F4A52)

private val ForestSkyTop = Color(0xFF0A1638) // langit navy-ultramarine, turun ke navy-hitam
private val ForestGround = Color(0xFF03060F)
private val CanopyGlow = Color(0xFF3A56F0) // pendar ultramarine (Batch 1.0.78; dulu zamrud)
private val MoonLit = Color(0xFFF2F5FF)
private val MoonBody = Color(0xFFD3DCF0)
private val MoonShade = Color(0xFF6F82A8)
private val StarMoon = Color(0xFFE6ECFF)
private val FireflyGlow = Color(0xFFE4F59A)
private val MistColor = Color(0xFFA8C8E0) // lebih biru: luminans turun (0,597 -> 0,550), kontras teks tidak berkurang
private val RidgeFar = Color(0xFF27496B) // biru-ultramarine redup; luminans turun (0,084 -> 0,063) = kontras teks naik
private val RidgeMid = Color(0xFF122E4C)
private val RidgeNear = Color(0xFF03060E)
private val Foxfire = Color(0xFF9DB2FF) // kilau kartu ultramarine pucat (Batch 1.0.78; dulu mint)
private val LeafMoss = Color(0xFF6FBF8E)
private val RimSilver = Color(0xFFE6ECFF)

/**
 * Border kartu "rim cahaya bulan" = bevel: kilap perak di sudut kiri-atas -> zamrud -> ultramarine redup -> transparan,
 * lalu semburat zamrud tipis di sudut kanan-bawah (sisi itu juga diterangi rim sumur). Arah cahaya kiri-atas, sama
 * dengan bulan di latar. Satu instance dipakai bersama semua kartu; shader dibuat per ukuran saat digambar.
 */
internal val ForestRimBrush: Brush = Brush.linearGradient(
    0f to RimSilver.copy(alpha = 0.62f),
    0.18f to ForestEmerald.copy(alpha = 0.70f),
    0.50f to ForestUltramarine.copy(alpha = 0.34f),
    0.75f to Color.Transparent,
    1f to ForestEmerald.copy(alpha = 0.22f)
)

private const val MOON_RADIUS_DP = 30f
private const val MOON_CENTER_X_FRACTION = 0.20f
private const val MOON_CENTER_Y_DP = 92f
private const val MOON_HALO_RADIUS_FACTOR = 4.2f
private const val SKY_ZONE_FRACTION = 0.34f
private const val FIREFLY_ZONE_TOP = 0.36f
private const val FIREFLY_ZONE_BOTTOM = 0.94f
private const val PINE_FAR_STEP_DP = 28f
private const val PINE_MID_STEP_DP = 39f
private const val PINE_NEAR_STEP_DP = 56f
private const val PINE_FAR_HEIGHT_DP = 84f
private const val PINE_MID_HEIGHT_DP = 70f
private const val PINE_NEAR_HEIGHT_DP = 60f
private const val PINE_FAR_GROUND_DP = 52f
private const val PINE_MID_GROUND_DP = 30f
private const val PINE_NEAR_GROUND_DP = 8f
private const val PINE_FAR_SEED = 11
private const val PINE_MID_SEED = 23
private const val PINE_NEAR_SEED = 37
private const val PINE_HALF_FAR = 0.62f
private const val PINE_HALF_MID = 0.62f
private const val PINE_HALF_NEAR = 0.50f
private const val MIST_TOP_DP = 168f
private const val MIST_BOTTOM_DP = 40f
private const val LEAF_SPREAD_RAD = 0.9f
private const val LEAF_WIDTH_RATIO = 0.42f
private const val HAIRLINE_DP = 0.8f

/** Siluet pinus 3 tingkat, koordinat relatif (x terhadap setengah lebar, y terhadap tinggi), sisi kiri dari kaki ke pucuk. */
private val PineLeftProfile = listOf(
    -1.00f to 0.00f,
    -0.50f to 0.36f,
    -0.76f to 0.36f,
    -0.34f to 0.68f,
    -0.52f to 0.68f
)

private fun sphereBrush(center: Offset, radius: Float, lit: Color, mid: Color, shade: Color): Brush =
    Brush.radialGradient(
        0f to lit,
        0.5f to mid,
        1f to shade,
        center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f),
        radius = radius * 1.6f
    )

private fun starPoints(field: FloatArray, from: Int, count: Int, w: Float, zoneH: Float): List<Offset> =
    List(count) { i -> Offset(field[(from + i) * 2] * w, field[(from + i) * 2 + 1] * zoneH) }

/** Tambahkan satu pinus (kiri -> pucuk -> kanan) ke jalur yang sedang berjalan; kaki pohon di [baseY], tinggi [height]. */
private fun Path.pineOutline(cx: Float, baseY: Float, height: Float, half: Float) {
    for (p in PineLeftProfile) lineTo(cx + p.first * half, baseY - p.second * height)
    lineTo(cx, baseY - height)
    for (i in PineLeftProfile.indices.reversed()) {
        val p = PineLeftProfile[i]
        lineTo(cx - p.first * half, baseY - p.second * height)
    }
}

/** Satu lapis hutan penuh lebar: tanah di [groundY], isi sampai [bottomY]; tinggi tiap pohon = [maxHeight] x tinggi relatifnya. */
private fun Path.pineRidge(w: Float, groundY: Float, bottomY: Float, maxHeight: Float, half: Float, heights: FloatArray) {
    if (heights.isEmpty()) return
    val step = w / heights.size
    moveTo(0f, bottomY)
    lineTo(0f, groundY)
    for (i in heights.indices) {
        pineOutline((i + 0.5f) * step, groundY, maxHeight * heights[i], half * step)
    }
    lineTo(w, groundY)
    lineTo(w, bottomY)
    close()
}

/** Satu daun: pangkal [bx],[by], arah [angle], panjang [length]; dua kurva kuadrat simetris. */
private fun Path.leaf(bx: Float, by: Float, angle: Float, length: Float) {
    val tipX = bx + length * cos(angle)
    val tipY = by + length * sin(angle)
    val midX = (bx + tipX) * 0.5f
    val midY = (by + tipY) * 0.5f
    val offset = length * LEAF_WIDTH_RATIO
    val px = -sin(angle) * offset
    val py = cos(angle) * offset
    moveTo(bx, by)
    quadraticTo(midX + px, midY + py, tipX, tipY)
    quadraticTo(midX - px, midY - py, bx, by)
    close()
}

/**
 * [Batch 1.0.43] Latar Midnight Forest, dipasang SEKALI di root (`MainActivity`) hanya saat gaya aktif. Layar-layar
 * transparan (`ForestColors.background` = Transparent) sehingga tidak perlu menyentuh satu pun `Scaffold`.
 * Ornamen paling terlihat di status bar, top bar, margin, dan celah antar kartu (kartu opak menutup sisanya).
 *
 * Layer offscreen yang dirender sekali (tiap frame cuma 1 blit tekstur), pola yang sama dengan `cosmicBackdrop`.
 * SYARAT: dipasang sebagai node SENDIRI (saudara Surface) -- bila menempel di node yang membungkus isi layar,
 * seluruh isi ikut terrender ulang tiap frame. Tidak ada state yang dibaca di sini, jadi layer tidak pernah
 * di-invalidasi kecuali ukuran berubah.
 */
internal fun Modifier.forestBackdrop(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithCache {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) {
            onDrawBehind { }
        } else {
            val sky = Brush.verticalGradient(
                0f to ForestSkyTop,
                0.55f to ForestBase,
                1f to ForestGround,
                startY = 0f,
                endY = h
            )
            val canopyCenter = Offset(w * 0.88f, h * 0.46f)
            val canopyRadius = w * 0.80f
            val canopy = Brush.radialGradient(
                0f to CanopyGlow.copy(alpha = ForestTokens.CANOPY_GLOW_ALPHA),
                0.55f to CanopyGlow.copy(alpha = ForestTokens.CANOPY_GLOW_ALPHA * 0.35f),
                1f to Color.Transparent,
                center = canopyCenter,
                radius = canopyRadius
            )

            // Bulan: halo + bola berbayang (kilap kiri-atas, terminator kanan-bawah) + tiga kawah.
            val mr = MOON_RADIUS_DP.dp.toPx()
            val mc = Offset(w * MOON_CENTER_X_FRACTION, MOON_CENTER_Y_DP.dp.toPx())
            val haloRadius = mr * MOON_HALO_RADIUS_FACTOR
            val halo = Brush.radialGradient(
                0f to StarMoon.copy(alpha = ForestTokens.MOON_HALO_ALPHA),
                0.35f to StarMoon.copy(alpha = ForestTokens.MOON_HALO_ALPHA * 0.45f),
                1f to Color.Transparent,
                center = mc,
                radius = haloRadius
            )
            val moonBody = sphereBrush(
                mc,
                mr,
                MoonLit.copy(alpha = ForestTokens.MOON_ALPHA),
                MoonBody.copy(alpha = ForestTokens.MOON_ALPHA * 0.85f),
                MoonShade.copy(alpha = ForestTokens.MOON_ALPHA * 0.55f)
            )
            val lightSpot = Offset(mc.x - mr * 0.38f, mc.y - mr * 0.38f)
            val terminator = Brush.radialGradient(
                0f to Color.Transparent,
                0.6f to Color.Transparent,
                1f to Color.Black.copy(alpha = ForestTokens.MOON_TERMINATOR_ALPHA),
                center = lightSpot,
                radius = mr * 1.9f
            )
            val craters = Path().apply {
                addOval(Rect(Offset(mc.x + mr * 0.22f, mc.y - mr * 0.18f), mr * 0.20f))
                addOval(Rect(Offset(mc.x - mr * 0.10f, mc.y + mr * 0.34f), mr * 0.14f))
                addOval(Rect(Offset(mc.x + mr * 0.46f, mc.y + mr * 0.30f), mr * 0.11f))
            }
            val craterColor = Color.Black.copy(alpha = 0.10f)

            // Bintang: hanya di sepertiga atas langit.
            val skyH = h * SKY_ZONE_FRACTION
            val starField = ForestTokens.scatter(ForestTokens.BACKDROP_STAR_COUNT, ForestTokens.BACKDROP_STAR_SEED)
            val tiers = ForestTokens.starTierCounts(ForestTokens.BACKDROP_STAR_COUNT)
            val tinyStars = starPoints(starField, 0, tiers.tiny, w, skyH)
            val brightStars = starPoints(starField, tiers.tiny, tiers.bright, w, skyH)
            val tinyColor = StarMoon.copy(alpha = 0.35f)
            val brightColor = StarMoon.copy(alpha = 0.70f)
            val tinyWidth = 1.2.dp.toPx()
            val brightWidth = 2.0.dp.toPx()

            // Tiga lapis pinus (jauh -> dekat) dan kabut di antara lapis jauh dan tengah.
            val wDp = w / density
            val farHeights = ForestTokens.pineHeights(ForestTokens.pineCount(wDp, PINE_FAR_STEP_DP), PINE_FAR_SEED)
            val midHeights = ForestTokens.pineHeights(ForestTokens.pineCount(wDp, PINE_MID_STEP_DP), PINE_MID_SEED)
            val nearHeights = ForestTokens.pineHeights(ForestTokens.pineCount(wDp, PINE_NEAR_STEP_DP), PINE_NEAR_SEED)
            val farRidge = Path().apply {
                pineRidge(w, h - PINE_FAR_GROUND_DP.dp.toPx(), h, PINE_FAR_HEIGHT_DP.dp.toPx(), PINE_HALF_FAR, farHeights)
            }
            val midRidge = Path().apply {
                pineRidge(w, h - PINE_MID_GROUND_DP.dp.toPx(), h, PINE_MID_HEIGHT_DP.dp.toPx(), PINE_HALF_MID, midHeights)
            }
            val nearRidge = Path().apply {
                pineRidge(w, h - PINE_NEAR_GROUND_DP.dp.toPx(), h, PINE_NEAR_HEIGHT_DP.dp.toPx(), PINE_HALF_NEAR, nearHeights)
            }
            val farColor = RidgeFar.copy(alpha = ForestTokens.FAR_RIDGE_ALPHA)
            val midColor = RidgeMid.copy(alpha = ForestTokens.MID_RIDGE_ALPHA)
            val nearColor = RidgeNear.copy(alpha = ForestTokens.NEAR_RIDGE_ALPHA)
            val mistTop = h - MIST_TOP_DP.dp.toPx()
            val mistBottom = h - MIST_BOTTOM_DP.dp.toPx()
            val mist = Brush.verticalGradient(
                0f to Color.Transparent,
                0.5f to MistColor.copy(alpha = ForestTokens.MIST_ALPHA),
                1f to Color.Transparent,
                startY = mistTop,
                endY = mistBottom
            )

            // Kunang-kunang: statis, di antara lapis jauh dan tengah (sebagian tertutup pinus = kedalaman).
            val flyField = ForestTokens.scatter(ForestTokens.BACKDROP_FIREFLY_COUNT, ForestTokens.BACKDROP_FIREFLY_SEED)
            val flies = List(ForestTokens.BACKDROP_FIREFLY_COUNT) { i ->
                Offset(
                    flyField[i * 2] * w,
                    h * ForestTokens.zoneFraction(flyField[i * 2 + 1], FIREFLY_ZONE_TOP, FIREFLY_ZONE_BOTTOM)
                )
            }
            val flyHaloColor = FireflyGlow.copy(alpha = ForestTokens.FIREFLY_HALO_ALPHA)
            val flyCoreColor = FireflyGlow.copy(alpha = ForestTokens.FIREFLY_CORE_ALPHA)
            val flyHaloWidth = 10.dp.toPx()
            val flyCoreWidth = 2.2.dp.toPx()

            onDrawBehind {
                drawRect(brush = sky)
                drawRect(
                    brush = canopy,
                    topLeft = Offset(canopyCenter.x - canopyRadius, canopyCenter.y - canopyRadius),
                    size = Size(canopyRadius * 2f, canopyRadius * 2f)
                )
                drawPoints(points = tinyStars, pointMode = PointMode.Points, color = tinyColor, strokeWidth = tinyWidth, cap = StrokeCap.Round)
                drawPoints(points = brightStars, pointMode = PointMode.Points, color = brightColor, strokeWidth = brightWidth, cap = StrokeCap.Round)
                drawCircle(brush = halo, radius = haloRadius, center = mc)
                drawCircle(brush = moonBody, radius = mr, center = mc)
                drawCircle(brush = terminator, radius = mr, center = mc)
                drawPath(path = craters, color = craterColor)
                drawPath(path = farRidge, color = farColor)
                drawRect(brush = mist, topLeft = Offset(0f, mistTop), size = Size(w, mistBottom - mistTop))
                drawPoints(points = flies, pointMode = PointMode.Points, color = flyHaloColor, strokeWidth = flyHaloWidth, cap = StrokeCap.Round)
                drawPoints(points = flies, pointMode = PointMode.Points, color = flyCoreColor, strokeWidth = flyCoreWidth, cap = StrokeCap.Round)
                drawPath(path = midRidge, color = midColor)
                drawPath(path = nearRidge, color = nearColor)
            }
        }
    }

/** Sprite ornamen kartu hasil prarender: sekali per densitas, dipakai semua kartu. */
private class ForestSprites(
    val density: Float,
    val glow: ImageBitmap,
    val full: ImageBitmap,
    val treeline: ImageBitmap
)

/** Hanya diakses dari thread UI (fase draw Compose); sengaja tanpa kunci. */
private var forestSpriteCache: ForestSprites? = null

private fun forestSprites(density: Density): ForestSprites {
    val cached = forestSpriteCache
    if (cached != null && cached.density == density.density) return cached
    val built = ForestSprites(
        density = density.density,
        glow = renderForestSprite(density, ForestTokens.CARD_GLOW_RADIUS_DP, ForestTokens.CARD_GLOW_RADIUS_DP, glow = { spriteFoxfire() }),
        full = renderForestSprite(density, ForestTokens.CARD_SPRITE_WIDTH_DP, ForestTokens.CARD_SPRITE_HEIGHT_DP, glow = { spriteFoxfire() }) {
            spriteVine()
        },
        treeline = renderForestSprite(density, ForestTokens.TREELINE_SPRITE_WIDTH_DP, ForestTokens.TREELINE_SPRITE_HEIGHT_DP) { spriteTreeline() }
    )
    forestSpriteCache = built
    return built
}

/**
 * [Batch 1.0.109] Sprite dirender SEKALI lewat [renderReliefSprite]: [glow] = kilau halus (tanpa relief), [shapes] = bentuk keras yang
 * diberi relief timbul (bayangan jatuh + tepi bawah-kanan digelapkan, di-bake ke bitmap yang sama).
 */
private fun renderForestSprite(
    density: Density,
    widthDp: Float,
    heightDp: Float,
    glow: (DrawScope.() -> Unit)? = null,
    shapes: (DrawScope.() -> Unit)? = null
): ImageBitmap = renderReliefSprite(
    density,
    ForestTokens.spritePx(widthDp, density.density),
    ForestTokens.spritePx(heightDp, density.density),
    glow,
    shapes
)

/** Kilau foxfire di pojok kanan-atas sprite (seperempat lingkaran berjari-jari [ForestTokens.CARD_GLOW_RADIUS_DP]). */
private fun DrawScope.spriteFoxfire() {
    val r = ForestTokens.CARD_GLOW_RADIUS_DP.dp.toPx()
    val brush = Brush.radialGradient(
        0f to Foxfire.copy(alpha = ForestTokens.CARD_GLOW_ALPHA),
        0.5f to Foxfire.copy(alpha = ForestTokens.CARD_GLOW_ALPHA * 0.31f),
        1f to Color.Transparent,
        center = Offset(size.width, 0f),
        radius = r
    )
    drawRect(brush = brush, topLeft = Offset(size.width - r, 0f), size = Size(r, r))
}

/** Sulur pakis menjuntai dari tepi atas kanan (batang + daun di sisi bawah) dan dua kunang-kunang, diukur dari pojok kanan-atas. */
private fun DrawScope.spriteVine() {
    val w = size.width
    val ax = w - 6.dp.toPx()
    val ay = 5.dp.toPx()
    val cx = w - 46.dp.toPx()
    val cy = 1.dp.toPx()
    val bx = w - 80.dp.toPx()
    val by = 30.dp.toPx()
    val stem = Path().apply {
        moveTo(ax, ay)
        quadraticTo(cx, cy, bx, by)
    }
    drawPath(
        path = stem,
        color = LeafMoss.copy(alpha = 0.22f),
        style = Stroke(width = HAIRLINE_DP.dp.toPx(), cap = StrokeCap.Round)
    )
    val leaves = Path()
    val leafCount = 7
    for (i in 0 until leafCount) {
        val t = 0.12f + 0.80f * i / (leafCount - 1)
        val px = ForestTokens.quadAt(t, ax, cx, bx)
        val py = ForestTokens.quadAt(t, ay, cy, by)
        val angle = ForestTokens.quadTangentRad(t, ax, ay, cx, cy, bx, by) - LEAF_SPREAD_RAD
        val length = (11f - 5f * i / (leafCount - 1)).dp.toPx()
        leaves.leaf(px, py, angle, length)
    }
    drawPath(path = leaves, color = LeafMoss.copy(alpha = ForestTokens.CARD_LEAF_ALPHA))
    val flies = listOf(Offset(w - 28.dp.toPx(), 46.dp.toPx()), Offset(w - 62.dp.toPx(), 52.dp.toPx()))
    drawPoints(flies, PointMode.Points, FireflyGlow.copy(alpha = ForestTokens.FIREFLY_HALO_ALPHA + 0.02f), 8.dp.toPx(), StrokeCap.Round)
    drawPoints(flies, PointMode.Points, FireflyGlow.copy(alpha = ForestTokens.FIREFLY_CORE_ALPHA), 2.dp.toPx(), StrokeCap.Round)
}

/** Deretan pinus mini di pojok kanan-bawah sprite; memudar ke kiri (alpha penuh hanya di sisi kanan). */
private fun DrawScope.spriteTreeline() {
    val w = size.width
    val h = size.height
    val trees = listOf(
        Triple(16f, 38f, 8f),
        Triple(31f, 26f, 6.5f),
        Triple(47f, 33f, 7.5f),
        Triple(62f, 20f, 5.5f),
        Triple(76f, 28f, 6.5f),
        Triple(92f, 16f, 4.5f),
        Triple(104f, 22f, 5f)
    )
    val path = Path()
    for (tree in trees) {
        val cx = w - tree.first.dp.toPx()
        path.moveTo(cx, h)
        path.pineOutline(cx, h, tree.second.dp.toPx(), tree.third.dp.toPx())
        path.close()
    }
    val brush = Brush.horizontalGradient(
        0f to Color.Transparent,
        1f to LeafMoss.copy(alpha = ForestTokens.CARD_TREE_ALPHA),
        startX = 0f,
        endX = w
    )
    drawPath(path = path, brush = brush)
}

/**
 * [Batch 1.0.43] Ornamen kartu Midnight Forest, digambar DI BELAKANG lapisan sumur (`insetWell`) supaya bayangan
 * dalam tepi atas/kiri tetap meredamnya. Semuanya sprite `ImageBitmap` prarender (lihat [ForestSprites]); tiap
 * kartu hanya `drawImage` 1:1 (FULL = 2 gambar, GLOW = 1 gambar, kartu pendek = 0). Sprite lebih besar dari kartu
 * kecil dipotong oleh bentuk Surface. Bevel kartu = [ForestRimBrush] (border).
 */
internal fun Modifier.forestCardOrnament(): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val level = ForestTokens.cardOrnamentLevel(w / density, h / density)
    if (level == ForestTokens.CardOrnamentLevel.NONE) {
        onDrawBehind { }
    } else {
        val sprites = forestSprites(this)
        val glowOnly = level == ForestTokens.CardOrnamentLevel.GLOW
        onDrawBehind {
            if (glowOnly) {
                drawImage(sprites.glow, Offset(w - sprites.glow.width, 0f))
            } else {
                drawImage(sprites.full, Offset(w - sprites.full.width, 0f))
                drawImage(sprites.treeline, Offset(w - sprites.treeline.width, h - sprites.treeline.height))
            }
        }
    }
}
