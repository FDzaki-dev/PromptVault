package com.elprompter.promptvault.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// <pure-begin> (tanpa tipe Compose; dikompilasi/diuji terpisah di sandbox)

/**
 * [Batch 1.0.37] Token gaya `ThemeStyleOption.COSMIC_ORANGE` ("Cosmic Orange"): angka dan fungsi murni.
 *
 * Identitas: oranye kosmik di atas ruang angkasa ungu-hitam. Latar app = nebula oranye + nebula ungu,
 * planet berbulan-cincin redup di pojok kanan atas, orbit tipis, dan medan bintang. Kartu = sumur
 * `insetWell` biasa + ornamen "rasi bintang" (garis bintang) kanan-atas, kilau nebula di dua pojok,
 * dan busur orbit kanan-bawah.
 *
 * Anggaran GPU (SYARAT KERAS user, jangan dilanggar): semua ornamen = op `draw*` statis di `drawWithCache`
 * (brush/path/titik dibangun SEKALI per ukuran, digambar ulang hanya saat ukuran berubah). DILARANG:
 * blur, RenderEffect, `graphicsLayer` offscreen, shadow native, animasi/infinite transition, bitmap runtime.
 * Latar (23 op): 1 `drawRect` solid + 2 nebula (gradien radial, hanya persegi pembatasnya) + cakrawala planet raksasa
 * (1 path isi + 2 goresan, hanya ~40-90dp terbawah) + planet bola (cincin belakang 2, cakram penutup 1, badan 1,
 * terminator 1, kilap 1, atmosfer 1, cincin depan 2) + 2 busur + 2 bulan bola + 3 `drawPoints` + 1 `drawPath` (kilau).
 * Kartu (maks 9 op): 2 kilau pojok, busur orbit, rasi + bintang, kilau, dan planet mini bercincin; tiap op hanya
 * menyentuh pojoknya sendiri.
 *
 * Efek 3D = isyarat kedalaman STATIS dengan satu arah cahaya konsisten (kiri-atas): bola berbayang (kilap + terminator
 * + atmosfer), cincin depan/belakang dengan cakram penutup (oklusi), cakrawala planet raksasa di depan planet kecil
 * di depan bintang (3 lapis jarak), bevel border kartu terang di kiri-atas. Tanpa sensor/animasi/parallax runtime.
 *
 * Batas alpha di bawah dihitung WCAG terhadap TextSecondary (lihat KDoc `CosmicTextSecondary`): menaikkannya
 * tanpa menghitung ulang kontras = regresi keterbacaan.
 */
object CosmicTokens {
    /** Alpha puncak nebula oranye di latar (jatuh ke 0 di tepi radius). */
    const val NEBULA_ORANGE_ALPHA = 0.16f

    /** Alpha puncak nebula ungu di latar. */
    const val NEBULA_VIOLET_ALPHA = 0.15f

    /** Alpha puncak planet. Di atas nebula (maks ~0.12 di lokasi planet) kontras teks sekunder tetap >= 5,8:1. */
    const val PLANET_ALPHA = 0.22f

    /** Alpha puncak kilap spekular planet (kiri-atas bola). Di atas badan planet+nebula: teks sekunder >= 4,5:1, ikon primary >= 3,5:1. */
    const val PLANET_SPECULAR_ALPHA = 0.09f

    /** Alpha hitam terminator (sisi gelap bola planet); hanya menggelapkan, tidak menurunkan kontras. */
    const val PLANET_TERMINATOR_ALPHA = 0.38f

    /** Cakrawala planet raksasa di dasar layar: isi gelap (menggelapkan = kontras naik), goresan tepi, dan kilau tepi. */
    const val LIMB_FILL_ALPHA = 0.55f
    const val LIMB_RIM_ALPHA = 0.26f
    const val LIMB_GLOW_ALPHA = 0.07f

    /** Alpha puncak kilau nebula oranye di pojok kanan-atas kartu. */
    const val CARD_GLOW_ALPHA = 0.16f

    /** Alpha puncak kilau ungu di pojok kiri-bawah kartu. */
    const val CARD_GLOW_VIOLET_ALPHA = 0.09f

    /** Tebal border kartu ("rim orbit"), dp. */
    const val RIM_WIDTH_DP = 1f

    /** Jumlah bintang latar total (3 tingkat, lihat [starTierCounts]) dan benih tetapnya (hasil identik tiap proses). */
    const val BACKDROP_STAR_COUNT = 86
    const val BACKDROP_STAR_SEED = 7461

    /** Radius maksimum kilau pojok kartu, dp (kartu lebar tidak boleh menyebar jadi kabut penuh). */
    const val CARD_GLOW_MAX_DP = 160f

    /** Di bawah tinggi ini kartu TANPA ornamen sama sekali. */
    const val CARD_ORNAMENT_MIN_HEIGHT_DP = 28f

    /** Ornamen penuh (rasi + busur orbit) hanya bila kartu minimal selebar/setinggi ini; di bawahnya kilau saja. */
    const val CARD_ORNAMENT_FULL_MIN_WIDTH_DP = 160f
    const val CARD_ORNAMENT_FULL_MIN_HEIGHT_DP = 52f

    private const val LCG_MULTIPLIER = 1664525L
    private const val LCG_INCREMENT = 1013904223L
    private const val LCG_MASK = 0xFFFFFFFFL
    private const val LCG_SHIFT = 8
    private const val LCG_RANGE = 16777216f
    private const val BRIGHT_FRACTION = 0.09f
    private const val MEDIUM_FRACTION = 0.26f
    private const val GLOW_WIDTH_FRACTION = 0.6f
    private const val GLOW_HEIGHT_FACTOR = 1.2f

    /** Seberapa banyak ornamen yang digambar untuk kartu berukuran tertentu. */
    enum class CardOrnamentLevel { NONE, GLOW, FULL }

    /** Jumlah bintang per tingkat: redup kecil, sedang, terang. Jumlahnya selalu sama dengan `count` (0 bila `count <= 0`). */
    data class StarTiers(val tiny: Int, val medium: Int, val bright: Int)

    /** Pure. Tingkat ornamen kartu menurut ukuran (dp). */
    fun cardOrnamentLevel(widthDp: Float, heightDp: Float): CardOrnamentLevel = when {
        widthDp <= 0f || heightDp < CARD_ORNAMENT_MIN_HEIGHT_DP -> CardOrnamentLevel.NONE
        widthDp < CARD_ORNAMENT_FULL_MIN_WIDTH_DP || heightDp < CARD_ORNAMENT_FULL_MIN_HEIGHT_DP -> CardOrnamentLevel.GLOW
        else -> CardOrnamentLevel.FULL
    }

    /** Pure. Radius kilau pojok kartu (px): tidak melebihi 60% lebar, 120% tinggi, maupun [maxPx]; 0 bila ukuran tidak valid. */
    fun cardGlowRadiusPx(widthPx: Float, heightPx: Float, maxPx: Float): Float {
        if (widthPx <= 0f || heightPx <= 0f || maxPx <= 0f) return 0f
        return minOf(widthPx * GLOW_WIDTH_FRACTION, heightPx * GLOW_HEIGHT_FACTOR, maxPx)
    }

    /**
     * Pure. Medan bintang deterministik (LCG 32-bit): `[x0, y0, x1, y1, ...]` ternormalisasi, tiap nilai >= 0 dan < 1.
     * Benih sama = hasil sama, sehingga latar tidak "berkedip" antar rekomposisi/proses dan tes bisa membuktikannya.
     */
    fun starField(count: Int, seed: Int): FloatArray {
        if (count <= 0) return FloatArray(0)
        val out = FloatArray(count * 2)
        var state = seed.toLong() and LCG_MASK
        for (i in out.indices) {
            state = (state * LCG_MULTIPLIER + LCG_INCREMENT) and LCG_MASK
            out[i] = (state ushr LCG_SHIFT).toFloat() / LCG_RANGE
        }
        return out
    }

    /** Pure. Bagi [count] bintang ke tiga tingkat; selalu ada >= 1 bintang terang bila [count] > 0. */
    fun starTierCounts(count: Int): StarTiers {
        if (count <= 0) return StarTiers(0, 0, 0)
        val bright = (count * BRIGHT_FRACTION).toInt().coerceAtLeast(1)
        val medium = (count * MEDIUM_FRACTION).toInt()
        val tiny = (count - bright - medium).coerceAtLeast(0)
        return StarTiers(tiny = tiny, medium = medium, bright = bright)
    }
}

// <pure-end>

// ---- Palet Cosmic Orange. Neutral = ungu-hitam hangat; aksen = oranye / ungu nebula / emas surya / pink pulsar.
// Kontras dihitung manual (rumus luminans relatif W3C), worst-case di permukaan PALING TERANG (Highest), sama
// metodologi dengan palet gaya lain di Color.kt. ----

/** Latar ruang angkasa (digambar `cosmicBackdrop`; `colorScheme.background` sendiri TRANSPARAN agar ornamen terlihat). */
val CosmicBase = Color(0xFF0B0813)
val CosmicSurfaceLowest = Color(0xFF090610)
val CosmicSurfaceLow = Color(0xFF120D1B)
val CosmicSurface = Color(0xFF120D1B)
val CosmicSurfaceContainer = Color(0xFF1B1526)
val CosmicSurfaceHigh = Color(0xFF251D32)
val CosmicSurfaceHighest = Color(0xFF30263F)

/** Teks utama vs permukaan Lowest..Highest: 17,66:1 .. 12,51:1; vs latar 17,44:1. */
val CosmicTextPrimary = Color(0xFFF6EFEA)

/**
 * Teks sekunder vs permukaan Lowest..Highest: 11,23:1 .. 7,96:1. Worst-case ornamen kartu (kilau oranye 0,16 +
 * angkat alas putih 0,10): 5,54:1; alas kartu terterang (putih 0,12): 7,02:1. Worst-case latar (planet 0,22 di atas
 * nebula 0,12): 5,80:1.
 */
val CosmicTextSecondary = Color(0xFFC9BFC4)

/** Outline fungsional vs permukaan: 5,67:1 (Lowest) .. 4,02:1 (Highest), >= 3:1 (WCAG 1.4.11). */
val CosmicOutline = Color(0xFF8F8499)
val CosmicOutlineVariant = Color(0xFF3F3450) // divider dekoratif, tidak wajib 3:1 (kebijakan sama dgn OutlineVariant)

/** Primary: oranye kosmik. vs Highest 6,28:1; onPrimary 7,82:1 (container 9,04:1). */
val CosmicOrange = Color(0xFFFF8F40)
val CosmicOnOrange = Color(0xFF2B1100)
val CosmicOrangeContainer = Color(0xFF5C2B0C)
val CosmicOnOrangeContainer = Color(0xFFFFDCC8)

/** Secondary: ungu nebula (lawan hue oranye). vs Highest 6,99:1; onSecondary 8,40:1 (container 8,78:1). */
val CosmicNebula = Color(0xFFC1A8FF)
val CosmicOnNebula = Color(0xFF241042)
val CosmicNebulaContainer = Color(0xFF42306E)
val CosmicOnNebulaContainer = Color(0xFFEADFFF)

/** Tertiary (dipakai sbg peringatan di app): emas surya, tetap terbaca sbg amber. vs Highest 9,33:1; onTertiary 10,40:1 (container 8,46:1). */
val CosmicSolar = Color(0xFFFFC95C)
val CosmicOnSolar = Color(0xFF2E2000)
val CosmicSolarContainer = Color(0xFF54400F)
val CosmicOnSolarContainer = Color(0xFFFFEBC2)

/** Aksen ke-4 (slot "Pengaturan"): pink pulsar. vs Highest 6,62:1; ikon/teks di container 9,37:1 (FFE0EC). */
val CosmicPulsar = Color(0xFFFF8DB9)
val CosmicPulsarContainer = Color(0xFF5E2640)

private val StarWarmWhite = Color(0xFFFFE9D6)
private val StarGold = Color(0xFFFFD58A)
private val PlanetHighlight = Color(0xFFFFB066)
private val PlanetBody = Color(0xFFFF7A2E)
private val PlanetShade = Color(0xFF8A3A12)
private val ConstellationLine = Color(0xFFFFB27A)
private val OrbitViolet = Color(0xFFB08CFF)
private val SpecWhite = Color(0xFFFFE0C2)
private val LimbFillColor = Color(0xFF090610)

/**
 * Border kartu "rim orbit" = bevel: kilap putih-hangat di sudut kiri-atas -> oranye -> ungu redup -> transparan,
 * lalu semburat ungu tipis di sudut kanan-bawah (sisi itu juga diterangi rim sumur). Arah cahaya kiri-atas, sama
 * dengan bola-bola di latar. Satu instance dipakai bersama semua kartu; shader dibuat per ukuran saat digambar.
 */
internal val CosmicRimBrush: Brush = Brush.linearGradient(
    0f to SpecWhite.copy(alpha = 0.70f),
    0.18f to CosmicOrange.copy(alpha = 0.80f),
    0.50f to OrbitViolet.copy(alpha = 0.22f),
    0.75f to Color.Transparent,
    1f to OrbitViolet.copy(alpha = 0.26f)
)

private const val PLANET_RADIUS_DP = 62f
private const val PLANET_INSET_X_DP = 30f
private const val PLANET_CENTER_Y_DP = 70f
private const val LIMB_EDGE_DP = 40f
private const val LIMB_PEAK_DP = 92f
private const val RING_TILT_DEGREES = -20f
private const val RING_STROKE_DP = 1.2f
private const val HAIRLINE_DP = 1f
private const val SPARKLE_INNER_RATIO = 0.22f
private const val MOON_NEAR_DEGREES = 150.0
private const val MOON_FAR_DEGREES = 125.0
private const val HALF_TURN_DEGREES = 180.0

private val SparkleSpots = listOf(
    Triple(0.10f, 0.065f, 7f),
    Triple(0.52f, 0.032f, 5f),
    Triple(0.90f, 0.40f, 6f),
    Triple(0.06f, 0.52f, 5f),
    Triple(0.80f, 0.88f, 7f),
    Triple(0.34f, 0.94f, 5f)
)

/** Bola berbayang: terang di kiri-atas ([lit]), badan ([mid]), gelap di tepi kanan-bawah ([shade]). Satu gradien radial. */
private fun sphereBrush(center: Offset, radius: Float, lit: Color, mid: Color, shade: Color): Brush =
    Brush.radialGradient(
        0f to lit,
        0.5f to mid,
        1f to shade,
        center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f),
        radius = radius * 1.6f
    )

private fun starPoints(field: FloatArray, from: Int, count: Int, w: Float, h: Float): List<Offset> =
    List(count) { i -> Offset(field[(from + i) * 2] * w, field[(from + i) * 2 + 1] * h) }

private fun Path.sparkle(cx: Float, cy: Float, outer: Float) {
    val inner = outer * SPARKLE_INNER_RATIO
    moveTo(cx, cy - outer)
    lineTo(cx + inner, cy - inner)
    lineTo(cx + outer, cy)
    lineTo(cx + inner, cy + inner)
    lineTo(cx, cy + outer)
    lineTo(cx - inner, cy + inner)
    lineTo(cx - outer, cy)
    lineTo(cx - inner, cy - inner)
    close()
}

/**
 * [Batch 1.0.37] Latar Cosmic Orange, dipasang SEKALI di root (`MainActivity`) hanya saat gaya aktif. Layar-layar
 * transparan (`CosmicOrangeColors.background` = Transparent) sehingga tidak perlu menyentuh satu pun `Scaffold`.
 * Ornamen paling terlihat di status bar, top bar, margin, dan celah antar kartu (kartu opak menutup sisanya).
 * Statis, di-cache per ukuran; 23 op gambar total (lihat [CosmicTokens]).
 */
internal fun Modifier.cosmicBackdrop(): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) {
        onDrawBehind { }
    } else {
        val orangeCenter = Offset(w * 0.80f, h * 0.30f)
        val orangeRadius = w * 0.70f
        val orangeNebula = Brush.radialGradient(
            0f to CosmicOrange.copy(alpha = CosmicTokens.NEBULA_ORANGE_ALPHA),
            0.55f to CosmicOrange.copy(alpha = CosmicTokens.NEBULA_ORANGE_ALPHA * 0.375f),
            1f to Color.Transparent,
            center = orangeCenter,
            radius = orangeRadius
        )
        val violetCenter = Offset(w * 0.06f, h * 0.68f)
        val violetRadius = w * 0.75f
        val violetNebula = Brush.radialGradient(
            0f to OrbitViolet.copy(alpha = CosmicTokens.NEBULA_VIOLET_ALPHA),
            0.55f to OrbitViolet.copy(alpha = CosmicTokens.NEBULA_VIOLET_ALPHA * 0.33f),
            1f to Color.Transparent,
            center = violetCenter,
            radius = violetRadius
        )

        val pr = PLANET_RADIUS_DP.dp.toPx()
        val pc = Offset(w - PLANET_INSET_X_DP.dp.toPx(), PLANET_CENTER_Y_DP.dp.toPx())
        val lightSpot = Offset(pc.x - pr * 0.38f, pc.y - pr * 0.38f)
        val planetBody = Brush.radialGradient(
            0f to PlanetHighlight.copy(alpha = CosmicTokens.PLANET_ALPHA),
            0.55f to PlanetBody.copy(alpha = CosmicTokens.PLANET_ALPHA * 0.82f),
            1f to PlanetShade.copy(alpha = CosmicTokens.PLANET_ALPHA * 0.64f),
            center = lightSpot,
            radius = pr * 1.7f
        )
        val terminator = Brush.radialGradient(
            0f to Color.Transparent,
            0.6f to Color.Transparent,
            1f to Color.Black.copy(alpha = CosmicTokens.PLANET_TERMINATOR_ALPHA),
            center = lightSpot,
            radius = pr * 1.9f
        )
        val specularR = pr * 0.5f
        val specular = Brush.radialGradient(
            0f to SpecWhite.copy(alpha = CosmicTokens.PLANET_SPECULAR_ALPHA),
            1f to Color.Transparent,
            center = lightSpot,
            radius = specularR
        )
        val atmosphere = Brush.linearGradient(
            0f to CosmicOrange.copy(alpha = 0.55f),
            0.5f to CosmicOrange.copy(alpha = 0.12f),
            1f to Color.Transparent,
            start = Offset(pc.x - pr, pc.y - pr),
            end = Offset(pc.x + pr, pc.y + pr)
        )
        val ringStroke = Stroke(width = RING_STROKE_DP.dp.toPx())
        val hairStroke = Stroke(width = HAIRLINE_DP.dp.toPx())
        val atmosphereStroke = Stroke(width = 1.5.dp.toPx())
        val ringNearTopLeft = Offset(pc.x - pr * 1.9f, pc.y - pr * 0.5f)
        val ringNearSize = Size(pr * 3.8f, pr)
        val ringFarTopLeft = Offset(pc.x - pr * 2.4f, pc.y - pr * 0.66f)
        val ringFarSize = Size(pr * 4.8f, pr * 1.32f)
        val ringBackNear = CosmicOrange.copy(alpha = 0.14f)
        val ringBackFar = CosmicOrange.copy(alpha = 0.08f)
        val ringFrontNear = CosmicOrange.copy(alpha = 0.38f)
        val ringFrontFar = CosmicOrange.copy(alpha = 0.20f)

        // Cakrawala planet raksasa di dasar layar (lapisan terdekat): isi gelap + goresan tepi + kilau tepi.
        val limbEdgeY = h - LIMB_EDGE_DP.dp.toPx()
        val limbPeakY = h - LIMB_PEAK_DP.dp.toPx()
        val limbControlY = 2f * limbPeakY - limbEdgeY
        val limbFill = Path().apply {
            moveTo(0f, h)
            lineTo(0f, limbEdgeY)
            quadraticTo(w * 0.5f, limbControlY, w, limbEdgeY)
            lineTo(w, h)
            close()
        }
        val limbCurve = Path().apply {
            moveTo(0f, limbEdgeY)
            quadraticTo(w * 0.5f, limbControlY, w, limbEdgeY)
        }
        val limbRim = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.5f to CosmicOrange.copy(alpha = CosmicTokens.LIMB_RIM_ALPHA),
            1f to Color.Transparent,
            startX = 0f,
            endX = w
        )
        val limbGlow = Brush.horizontalGradient(
            0f to Color.Transparent,
            0.5f to CosmicOrange.copy(alpha = CosmicTokens.LIMB_GLOW_ALPHA),
            1f to Color.Transparent,
            startX = 0f,
            endX = w
        )
        val limbFillColor = LimbFillColor.copy(alpha = CosmicTokens.LIMB_FILL_ALPHA)
        val limbRimStroke = Stroke(width = 2.dp.toPx())
        val limbGlowStroke = Stroke(width = 9.dp.toPx())

        val orbitNear = 150.dp.toPx()
        val orbitFar = 230.dp.toPx()
        val orbitNearColor = OrbitViolet.copy(alpha = 0.13f)
        val orbitFarColor = OrbitViolet.copy(alpha = 0.09f)
        val moonNearAngle = MOON_NEAR_DEGREES * PI / HALF_TURN_DEGREES
        val moonFarAngle = MOON_FAR_DEGREES * PI / HALF_TURN_DEGREES
        val moonNear = Offset(
            pc.x + orbitNear * cos(moonNearAngle).toFloat(),
            pc.y + orbitNear * sin(moonNearAngle).toFloat()
        )
        val moonFar = Offset(
            pc.x + orbitFar * cos(moonFarAngle).toFloat(),
            pc.y + orbitFar * sin(moonFarAngle).toFloat()
        )
        val moonNearRadius = 5.dp.toPx()
        val moonFarRadius = 3.5.dp.toPx()
        val moonNearBrush = sphereBrush(moonNear, moonNearRadius, SpecWhite.copy(alpha = 0.95f), StarGold.copy(alpha = 0.80f), PlanetShade.copy(alpha = 0.90f))
        val moonFarBrush = sphereBrush(moonFar, moonFarRadius, SpecWhite.copy(alpha = 0.95f), OrbitViolet.copy(alpha = 0.75f), PlanetShade.copy(alpha = 0.90f))

        val field = CosmicTokens.starField(CosmicTokens.BACKDROP_STAR_COUNT, CosmicTokens.BACKDROP_STAR_SEED)
        val tiers = CosmicTokens.starTierCounts(CosmicTokens.BACKDROP_STAR_COUNT)
        val tinyStars = starPoints(field, 0, tiers.tiny, w, h)
        val mediumStars = starPoints(field, tiers.tiny, tiers.medium, w, h)
        val brightStars = starPoints(field, tiers.tiny + tiers.medium, tiers.bright, w, h)
        val tinyColor = StarWarmWhite.copy(alpha = 0.38f)
        val mediumColor = StarWarmWhite.copy(alpha = 0.55f)
        val brightColor = StarGold.copy(alpha = 0.80f)
        val tinyWidth = 1.2.dp.toPx()
        val mediumWidth = 1.8.dp.toPx()
        val brightWidth = 2.6.dp.toPx()

        val sparkles = Path()
        for (spot in SparkleSpots) {
            sparkles.sparkle(spot.first * w, spot.second * h, spot.third.dp.toPx())
        }
        val sparkleColor = StarWarmWhite.copy(alpha = 0.85f)

        onDrawBehind {
            drawRect(color = CosmicBase)
            drawRect(
                brush = orangeNebula,
                topLeft = Offset(orangeCenter.x - orangeRadius, orangeCenter.y - orangeRadius),
                size = Size(orangeRadius * 2f, orangeRadius * 2f)
            )
            drawRect(
                brush = violetNebula,
                topLeft = Offset(violetCenter.x - violetRadius, violetCenter.y - violetRadius),
                size = Size(violetRadius * 2f, violetRadius * 2f)
            )
            // Lapisan terdekat: cakrawala planet raksasa (isi gelap + tepi bercahaya).
            drawPath(path = limbFill, color = limbFillColor)
            drawPath(path = limbCurve, brush = limbGlow, style = limbGlowStroke)
            drawPath(path = limbCurve, brush = limbRim, style = limbRimStroke)
            // Planet bola: cincin belakang -> cakram penutup (oklusi) -> badan, terminator, kilap, atmosfer -> cincin depan.
            rotate(degrees = RING_TILT_DEGREES, pivot = pc) {
                drawArc(color = ringBackNear, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = ringNearTopLeft, size = ringNearSize, style = ringStroke)
                drawArc(color = ringBackFar, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = ringFarTopLeft, size = ringFarSize, style = hairStroke)
            }
            drawCircle(color = CosmicBase, radius = pr, center = pc)
            drawCircle(brush = planetBody, radius = pr, center = pc)
            drawCircle(brush = terminator, radius = pr, center = pc)
            drawCircle(brush = specular, radius = specularR, center = lightSpot)
            drawCircle(brush = atmosphere, radius = pr, center = pc, style = atmosphereStroke)
            rotate(degrees = RING_TILT_DEGREES, pivot = pc) {
                drawArc(color = ringFrontNear, startAngle = 0f, sweepAngle = 180f, useCenter = false, topLeft = ringNearTopLeft, size = ringNearSize, style = ringStroke)
                drawArc(color = ringFrontFar, startAngle = 0f, sweepAngle = 180f, useCenter = false, topLeft = ringFarTopLeft, size = ringFarSize, style = hairStroke)
            }
            drawArc(
                color = orbitNearColor,
                startAngle = 92f,
                sweepAngle = 86f,
                useCenter = false,
                topLeft = Offset(pc.x - orbitNear, pc.y - orbitNear),
                size = Size(orbitNear * 2f, orbitNear * 2f),
                style = hairStroke
            )
            drawArc(
                color = orbitFarColor,
                startAngle = 92f,
                sweepAngle = 86f,
                useCenter = false,
                topLeft = Offset(pc.x - orbitFar, pc.y - orbitFar),
                size = Size(orbitFar * 2f, orbitFar * 2f),
                style = hairStroke
            )
            drawCircle(brush = moonNearBrush, radius = moonNearRadius, center = moonNear)
            drawCircle(brush = moonFarBrush, radius = moonFarRadius, center = moonFar)
            drawPoints(points = tinyStars, pointMode = PointMode.Points, color = tinyColor, strokeWidth = tinyWidth, cap = StrokeCap.Round)
            drawPoints(points = mediumStars, pointMode = PointMode.Points, color = mediumColor, strokeWidth = mediumWidth, cap = StrokeCap.Round)
            drawPoints(points = brightStars, pointMode = PointMode.Points, color = brightColor, strokeWidth = brightWidth, cap = StrokeCap.Round)
            drawPath(path = sparkles, color = sparkleColor)
        }
    }
}

/**
 * [Batch 1.0.37] Ornamen kartu Cosmic Orange, digambar DI BELAKANG lapisan sumur (`insetWell`) supaya bayangan
 * dalam tepi atas/kiri tetap meredam ornamen (kesan "dasar sumur dihiasi nebula", kedalaman tidak hilang).
 * Kanan-atas: kilau oranye + rasi bintang bergaris tipis + planet mini bercincin (bola berbayang, cahaya kiri-atas);
 * kiri-bawah: kilau ungu halus; kanan-bawah: busur orbit. Bevel kartu = `CosmicRimBrush` (border).
 * Teks umumnya rata kiri dan kontrol di kanan-tengah, jadi garis tipis ditaruh di pojok kosong. Level ornamen
 * mengikuti ukuran ([CosmicTokens.cardOrnamentLevel]); kartu sangat pendek tidak diberi apa pun.
 */
internal fun Modifier.cosmicCardOrnament(): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val level = CosmicTokens.cardOrnamentLevel(w / density, h / density)
    if (level == CosmicTokens.CardOrnamentLevel.NONE) {
        onDrawBehind { }
    } else {
        val glowR = CosmicTokens.cardGlowRadiusPx(w, h, CosmicTokens.CARD_GLOW_MAX_DP.dp.toPx())
        val glowOrange = Brush.radialGradient(
            0f to CosmicOrange.copy(alpha = CosmicTokens.CARD_GLOW_ALPHA),
            0.5f to CosmicOrange.copy(alpha = CosmicTokens.CARD_GLOW_ALPHA * 0.31f),
            1f to Color.Transparent,
            center = Offset(w, 0f),
            radius = glowR
        )
        val glowVioletR = glowR * 0.8f
        val glowViolet = Brush.radialGradient(
            0f to OrbitViolet.copy(alpha = CosmicTokens.CARD_GLOW_VIOLET_ALPHA),
            1f to Color.Transparent,
            center = Offset(0f, h),
            radius = glowVioletR
        )

        val full = level == CosmicTokens.CardOrnamentLevel.FULL
        val hair = Stroke(width = 0.8.dp.toPx())
        val p0 = Offset(w - 16.dp.toPx(), 14.dp.toPx())
        val p1 = Offset(w - 38.dp.toPx(), 22.dp.toPx())
        val p2 = Offset(w - 30.dp.toPx(), 40.dp.toPx())
        val p3 = Offset(w - 62.dp.toPx(), 12.dp.toPx())
        val p4 = Offset(w - 52.dp.toPx(), 36.dp.toPx())
        val lines = Path()
        val sparkle = Path()
        val orbits = Path()
        val brightDots = listOf(p0, p3)
        val softDots = listOf(p2, p4)
        val orbRadius = 6.dp.toPx()
        val orbBrush = sphereBrush(
            p1,
            orbRadius,
            SpecWhite.copy(alpha = 0.95f),
            PlanetBody.copy(alpha = 0.90f),
            PlanetShade.copy(alpha = 0.90f)
        )
        val orbRingColor = CosmicOrange.copy(alpha = 0.55f)
        val orbRingTopLeft = Offset(p1.x - orbRadius * 2.1f, p1.y - orbRadius * 0.55f)
        val orbRingSize = Size(orbRadius * 4.2f, orbRadius * 1.1f)
        if (full) {
            lines.moveTo(p3.x, p3.y)
            lines.lineTo(p1.x, p1.y)
            lines.lineTo(p0.x, p0.y)
            lines.moveTo(p1.x, p1.y)
            lines.lineTo(p2.x, p2.y)
            sparkle.sparkle(p0.x, p0.y, 6.dp.toPx())
            val near = minOf(h * 0.85f, 64.dp.toPx())
            val far = near * 1.55f
            orbits.arcTo(Rect(center = Offset(w, h), radius = near), 180f, 90f, true)
            orbits.arcTo(Rect(center = Offset(w, h), radius = far), 180f, 90f, true)
        }
        val lineColor = ConstellationLine.copy(alpha = 0.22f)
        val orbitColor = OrbitViolet.copy(alpha = 0.20f)
        val brightColor = StarGold.copy(alpha = 0.80f)
        val softColor = StarWarmWhite.copy(alpha = 0.60f)
        val sparkleColor = StarWarmWhite.copy(alpha = 0.85f)
        val brightWidth = 2.6.dp.toPx()
        val softWidth = 1.8.dp.toPx()

        onDrawBehind {
            drawRect(brush = glowOrange, topLeft = Offset(w - glowR, 0f), size = Size(glowR, glowR))
            drawRect(brush = glowViolet, topLeft = Offset(0f, h - glowVioletR), size = Size(glowVioletR, glowVioletR))
            if (full) {
                drawPath(path = orbits, color = orbitColor, style = hair)
                drawPath(path = lines, color = lineColor, style = hair)
                drawPoints(points = softDots, pointMode = PointMode.Points, color = softColor, strokeWidth = softWidth, cap = StrokeCap.Round)
                drawPoints(points = brightDots, pointMode = PointMode.Points, color = brightColor, strokeWidth = brightWidth, cap = StrokeCap.Round)
                drawPath(path = sparkle, color = sparkleColor)
                drawCircle(brush = orbBrush, radius = orbRadius, center = p1)
                rotate(degrees = RING_TILT_DEGREES, pivot = p1) {
                    drawOval(color = orbRingColor, topLeft = orbRingTopLeft, size = orbRingSize, style = hair)
                }
            }
        }
    }
}
