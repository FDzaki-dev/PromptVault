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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

// ── Palet "Desert Titanium" (Batch 1.0.98) ──────────────────────────────────────────────────────────────────────────
// Dua temperatur warna: titanium grafit dingin (permukaan, teks aksen netral) + emas champagne/ambar pasir hangat
// (aksen). Kontras WCAG dihitung terhadap permukaan TERTERANG (DesertSurfaceHighest, luminans 0,026):
//   teks utama 11,7:1 | teks sekunder 8,29:1 | outline 4,31:1 (komponen UI >= 3:1)
//   champagne 9,38:1 | oasis 7,46:1 | ambar 6,88:1 | titanium 7,41:1 | merah galat 5,97:1
//   on-champagne/champagne 10,92:1 | on-oasis/oasis 7,77:1 | on-ambar/ambar 7,62:1
// Aturan 4 aksen proyek tetap: primary = champagne, tertiary = ambar (peringatan), error = ErrorRed (bersama),
// slate = titanium; `secondary` = oasis turkuas hanya untuk aksen jarang (mis. tombol berkas dilewati) dan ornamen.
val DesertBase = Color(0xFF0D0E11)
val DesertSurfaceLowest = Color(0xFF09090C)
val DesertSurfaceLow = Color(0xFF121317)
val DesertSurfaceContainer = Color(0xFF181A20)
val DesertSurfaceHigh = Color(0xFF20232B)
val DesertSurfaceHighest = Color(0xFF292D37)
val DesertTextPrimary = Color(0xFFF1ECE2)
val DesertTextSecondary = Color(0xFFCFC8BC)
val DesertOutline = Color(0xFF8B909C)
val DesertOutlineVariant = Color(0xFF343843)
val DesertChampagne = Color(0xFFE9D3A1)
val DesertOnChampagne = Color(0xFF2A200A)
val DesertChampagneContainer = Color(0xFF4D3E18)
val DesertOnChampagneContainer = Color(0xFFFBEBC6)
val DesertOasis = Color(0xFF6FCFC2)
val DesertOnOasis = Color(0xFF06302B)
val DesertOasisContainer = Color(0xFF12514B)
val DesertOnOasisContainer = Color(0xFFCDF5EF)
val DesertAmber = Color(0xFFF0A94F)
val DesertOnAmber = Color(0xFF3A1F03)
val DesertAmberContainer = Color(0xFF5C3A0C)
val DesertOnAmberContainer = Color(0xFFFFE3BD)
val DesertTitanium = Color(0xFFB4BFD0)
val DesertTitaniumContainer = Color(0xFF2C3647)

private val DesertSkyTop = Color(0xFF0A0D17)
private val DesertGround = Color(0xFF060608)
private val DesertDusk = Color(0xFFB9773F)
private val DesertBrass = Color(0xFFC9AA6E)
private val DesertSunLit = Color(0xFFFFE7A8)
private val DesertSunShade = Color(0xFF8A6A3A)
private val DesertStar = Color(0xFFEDE6D6)
private val DesertGlint = Color(0xFFFFF3D6)
private val DesertDuneFar = Color(0xFF4A3A2E)
private val DesertDuneMid = Color(0xFF261D17)
private val DesertDuneNear = Color(0xFF0A0807)

private const val DESERT_HAIRLINE_DP = 0.8f
private const val DESERT_LCG_MULTIPLIER = 1664525L
private const val DESERT_LCG_INCREMENT = 1013904223L
private const val DESERT_LCG_MASK = 0xFFFFFFFFL
private const val DESERT_UNIT_SCALE = 16777216f

/**
 * [Batch 1.0.98] Token gaya `ThemeStyleOption.DESERT_TITANIUM` ("Desert Titanium"): angka dan fungsi murni (tanpa
 * Compose) supaya bisa diuji unit, pola sama dengan [ForestTokens]/[CosmicTokens]. Semua ornamen STATIS: digambar
 * sekali ke layer offscreen (latar) atau sprite `ImageBitmap` (kartu), tanpa animasi, blur, shader runtime, atau
 * bayangan. Komposisi: langit titanium-indigo dengan kilau satin diagonal dan serat sikat halus, medali matahari
 * ber-cincin + sinar (jam Art Deco) separuh keluar layar di kanan-atas, tiga lapis bukit pasir dengan garis puncak
 * emas, dan kipas Art Deco emas + riak pasir di kartu.
 *
 * Anggaran alfa (kontras teks sekunder [DesertTextSecondary] tetap >= 4,5:1 di titik terburuk):
 *  - tumpukan latar terburuk (kilau .05 + halo .10 + sinar .07 + serat .02): 7,02:1; kabut senja .15: 9,86:1
 *  - bukit jauh .55: 7,97:1; garis puncak bukit jauh .20: 4,80:1
 *  - kartu (permukaan terterang + angkat putih .10): glow .08 -> 5,04:1; garis kuningan .16 -> 4,64:1
 *    (perpotongan dua garis, sekitar 1 px, bisa sedikit di bawah itu; bukan area teks)
 *  - cakram matahari: ikon putih status bar 6,54:1, ikon champagne bilah atas 4,45:1 (komponen UI >= 3:1)
 */
internal object DesertTokens {
    const val SUN_DISC_ALPHA = 0.28f
    const val SUN_HALO_ALPHA = 0.10f
    const val SUN_RAY_ALPHA = 0.07f
    const val SHEEN_ALPHA = 0.05f
    const val GRAIN_ALPHA = 0.02f
    const val DUSK_GLOW_ALPHA = 0.15f
    const val FAR_DUNE_ALPHA = 0.55f
    const val MID_DUNE_ALPHA = 0.80f
    const val NEAR_DUNE_ALPHA = 0.94f
    const val FAR_CREST_ALPHA = 0.20f
    const val MID_CREST_ALPHA = 0.14f
    const val CARD_GLOW_ALPHA = 0.08f
    const val CARD_ARC_ALPHA = 0.12f
    const val CARD_RAY_ALPHA = 0.14f
    const val CARD_RIPPLE_ALPHA = 0.16f

    const val CARD_ORNAMENT_MIN_HEIGHT_DP = 28f
    const val CARD_ORNAMENT_FULL_MIN_WIDTH_DP = 160f
    const val CARD_ORNAMENT_FULL_MIN_HEIGHT_DP = 52f
    const val FAN_SPRITE_DP = 96f
    const val RIPPLE_SPRITE_WIDTH_DP = 132f
    const val RIPPLE_SPRITE_HEIGHT_DP = 40f
    const val MIN_DUNE_HEIGHT_FRACTION = 0.55f

    private const val SUN_RAY_FIRST_DEG = 6f
    private const val SUN_RAY_SPAN_DEG = 168f
    private const val FAN_RAY_FIRST_DEG = 94f
    private const val FAN_RAY_SPAN_DEG = 82f
    private const val DUNE_JITTER = 0.35f
    private const val DUNE_WINDWARD = 1.05f
    private const val DUNE_LEE = 0.55f
    private const val DUNE_SHARPNESS = 1.15f

    /** Tingkat ornamen kartu: tanpa (kartu pendek), kipas saja, atau kipas + riak pasir. */
    enum class CardOrnamentLevel { NONE, FAN, FULL }

    fun cardOrnamentLevel(widthDp: Float, heightDp: Float): CardOrnamentLevel = when {
        widthDp <= 0f || heightDp < CARD_ORNAMENT_MIN_HEIGHT_DP -> CardOrnamentLevel.NONE
        widthDp >= CARD_ORNAMENT_FULL_MIN_WIDTH_DP && heightDp >= CARD_ORNAMENT_FULL_MIN_HEIGHT_DP -> CardOrnamentLevel.FULL
        else -> CardOrnamentLevel.FAN
    }

    /** Ukuran sprite dalam piksel: dibulatkan ke atas, minimal 1. */
    fun spritePx(dp: Float, density: Float): Int = ceil(dp * density).toInt().coerceAtLeast(1)

    /** Deret acak deterministik, nilai 0 sampai kurang dari 1: `count * 2` nilai (LCG), supaya bentuk latar stabil antar peluncuran. */
    fun scatter(count: Int, seed: Int): FloatArray {
        val n = count.coerceAtLeast(0) * 2
        val out = FloatArray(n)
        var state = seed.toLong() and DESERT_LCG_MASK
        for (i in 0 until n) {
            state = (state * DESERT_LCG_MULTIPLIER + DESERT_LCG_INCREMENT) and DESERT_LCG_MASK
            out[i] = (state shr 8).toFloat() / DESERT_UNIT_SCALE
        }
        return out
    }

    /** Tinggi relatif tiap bukit pasir, dari MIN_DUNE_HEIGHT_FRACTION sampai kurang dari 1. */
    fun duneHeights(count: Int, seed: Int): FloatArray {
        val r = scatter(count, seed)
        return FloatArray(r.size / 2) { MIN_DUNE_HEIGHT_FRACTION + (1f - MIN_DUNE_HEIGHT_FRACTION) * r[it * 2] }
    }

    /** Jumlah bukit untuk lebar layar; minimal tiga. */
    fun duneCount(widthDp: Float, stepDp: Float): Int =
        if (widthDp <= 0f || stepDp <= 0f) 3 else ceil(widthDp / stepDp).toInt().coerceAtLeast(3)

    /**
     * Tinggi punggung bukit (dp di atas lembah) pada posisi [xDp]: gabungan (maks) kubah asimetris, sisi angin landai
     * ([DUNE_WINDWARD]) dan sisi lindung curam ([DUNE_LEE]) sehingga puncak terlihat tajam seperti bukit pasir.
     * [jitter] = hasil [scatter] (`heights.size` pasang) untuk menggeser pusat bukit.
     */
    fun duneRise(xDp: Float, widthDp: Float, stepDp: Float, heights: FloatArray, jitter: FloatArray, ampDp: Float): Float {
        val n = heights.size
        if (n == 0 || widthDp <= 0f || stepDp <= 0f || ampDp <= 0f || jitter.size < n * 2) return 0f
        val spread = widthDp / (n * stepDp)
        var best = 0f
        for (i in 0 until n) {
            val centre = (i + 0.5f + (jitter[i * 2] - 0.5f) * DUNE_JITTER) * stepDp * spread
            val half = if (xDp < centre) stepDp * DUNE_WINDWARD else stepDp * DUNE_LEE
            val t = (xDp - centre) / half
            if (abs(t) < 1f) {
                val v = ampDp * heights[i] * (1f - t * t).pow(DUNE_SHARPNESS)
                if (v > best) best = v
            }
        }
        return best
    }

    /** Sudut (radian) sinar matahari ke-[index] dari [count], menyebar di setengah bidang bawah matahari. */
    fun sunRayAngleRad(index: Int, count: Int): Float = degToRad(SUN_RAY_FIRST_DEG, SUN_RAY_SPAN_DEG, index, count)

    /** Sudut (radian) sinar kipas kartu ke-[index] dari [count], dari pojok kanan-atas ke arah kiri-bawah. */
    fun fanRayAngleRad(index: Int, count: Int): Float = degToRad(FAN_RAY_FIRST_DEG, FAN_RAY_SPAN_DEG, index, count)

    private fun degToRad(firstDeg: Float, spanDeg: Float, index: Int, count: Int): Float {
        val fraction = if (count <= 1) 0.5f else index.toFloat() / (count - 1)
        return ((firstDeg + spanDeg * fraction) * PI / 180.0).toFloat()
    }
}

private const val SUN_X_FRACTION = 0.88f
private const val SUN_Y_DP = 46f
private const val SUN_RADIUS_DP = 17f
private const val SUN_RAY_COUNT = 36
private const val STAR_COUNT = 26
private const val STAR_SEED = 2718
private const val SKY_ZONE_FRACTION = 0.30f
private const val GRAIN_PITCH_DP = 3f
private const val DUNE_SAMPLE_DP = 4f
private const val FAN_ARC_COUNT = 3
private const val FAN_RAY_COUNT = 7
private const val RIPPLE_LINE_COUNT = 5

/** Cincin matahari: (faktor jari-jari, alfa). */
private val SunRings = listOf(1.5f to 0.26f, 2.05f to 0.16f, 2.6f to 0.10f)

/** Kilau bintang 4 sudut: (posisi x sebagai fraksi lebar, posisi y dp, panjang jangkauan dp). */
private val Glints = listOf(Triple(0.58f, 30f, 5.5f), Triple(0.73f, 128f, 4f), Triple(0.95f, 196f, 6f))

/** Lapisan bukit: (dasar lembah dp, amplitudo dp, lebar langkah dp, seed, warna, alfa isi, alfa garis puncak). */
private class DuneLayer(
    val groundDp: Float,
    val ampDp: Float,
    val stepDp: Float,
    val seed: Int,
    val color: Color,
    val fillAlpha: Float,
    val crestAlpha: Float
)

private val DuneLayers = listOf(
    DuneLayer(40f, 96f, 150f, 11, DesertDuneFar, DesertTokens.FAR_DUNE_ALPHA, DesertTokens.FAR_CREST_ALPHA),
    DuneLayer(24f, 70f, 120f, 23, DesertDuneMid, DesertTokens.MID_DUNE_ALPHA, DesertTokens.MID_CREST_ALPHA),
    DuneLayer(6f, 46f, 170f, 37, DesertDuneNear, DesertTokens.NEAR_DUNE_ALPHA, 0f)
)

/** Bintang 4 sudut: belah ketupat vertikal + horizontal yang lebih pendek, lekukan kuadrat ke pusat. */
private fun Path.glint(cx: Float, cy: Float, reach: Float, waist: Float, vertical: Boolean) {
    val ax = if (vertical) 0f else reach
    val ay = if (vertical) reach else 0f
    val bx = if (vertical) waist else 0f
    val by = if (vertical) 0f else waist
    moveTo(cx - ax, cy - ay)
    quadraticTo(cx, cy, cx + bx, cy + by)
    quadraticTo(cx, cy, cx + ax, cy + ay)
    quadraticTo(cx, cy, cx - bx, cy - by)
    quadraticTo(cx, cy, cx - ax, cy - ay)
    close()
}

/** Siluet satu lapis bukit: [fill] tertutup sampai tepi bawah layar, [crest] hanya garis puncaknya. */
private fun duneSilhouette(layer: DuneLayer, wPx: Float, hPx: Float, density: Float, fill: Path, crest: Path) {
    val wDp = wPx / density
    val count = DesertTokens.duneCount(wDp, layer.stepDp)
    val heights = DesertTokens.duneHeights(count, layer.seed)
    val jitter = DesertTokens.scatter(count, layer.seed + 7)
    val samples = ceil(wDp / DUNE_SAMPLE_DP).toInt()
    for (k in 0..samples) {
        val xDp = minOf(wDp, k * DUNE_SAMPLE_DP)
        val rise = DesertTokens.duneRise(xDp, wDp, layer.stepDp, heights, jitter, layer.ampDp)
        val x = xDp * density
        val y = hPx - (layer.groundDp + rise) * density
        if (k == 0) {
            crest.moveTo(x, y)
            fill.moveTo(0f, hPx)
        } else {
            crest.lineTo(x, y)
        }
        fill.lineTo(x, y)
    }
    fill.lineTo(wPx, hPx)
    fill.close()
}

/**
 * [Batch 1.0.98] Latar Desert Titanium. Seluruh latar digambar SEKALI (`drawWithCache`) ke layer offscreen, lalu
 * hanya disalin ke layar; tidak ada animasi. Urutan: langit -> kabut senja -> kilau satin -> serat sikat -> bintang ->
 * medali matahari (halo, sinar, cincin, cakram) -> kilau 4 sudut -> tiga bukit pasir.
 */
internal fun Modifier.desertBackdrop(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithCache {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) {
            onDrawBehind { }
        } else {
            val d = density
            val sky = Brush.verticalGradient(0f to DesertSkyTop, 0.5f to DesertBase, 1f to DesertGround, startY = 0f, endY = h)
            val glowRadius = w * 0.95f
            val glowCenter = Offset(w * 0.62f, h * 0.80f)
            val glow = Brush.radialGradient(
                0f to DesertDusk.copy(alpha = DesertTokens.DUSK_GLOW_ALPHA),
                0.5f to DesertDusk.copy(alpha = DesertTokens.DUSK_GLOW_ALPHA * 0.37f),
                1f to Color.Transparent,
                center = glowCenter,
                radius = glowRadius
            )
            val sheen = Brush.linearGradient(
                0f to DesertTitanium.copy(alpha = 0f),
                0.30f to DesertTitanium.copy(alpha = 0f),
                0.42f to DesertTitanium.copy(alpha = DesertTokens.SHEEN_ALPHA),
                0.54f to DesertTitanium.copy(alpha = 0f),
                1f to DesertTitanium.copy(alpha = 0f),
                start = Offset.Zero,
                end = Offset(w, h)
            )
            val grainPitch = GRAIN_PITCH_DP * d
            val grainLines = ceil(h / grainPitch).toInt()
            val grain = ArrayList<Offset>(grainLines * 2)
            for (i in 0 until grainLines) {
                val y = i * grainPitch
                grain.add(Offset(0f, y))
                grain.add(Offset(w, y))
            }
            val starField = DesertTokens.scatter(STAR_COUNT, STAR_SEED)
            val stars = List(STAR_COUNT) { Offset(starField[it * 2] * w, starField[it * 2 + 1] * h * SKY_ZONE_FRACTION) }
            val sc = Offset(w * SUN_X_FRACTION, SUN_Y_DP * d)
            val sr = SUN_RADIUS_DP * d
            val halo = Brush.radialGradient(
                0f to DesertChampagne.copy(alpha = DesertTokens.SUN_HALO_ALPHA),
                0.3f to DesertChampagne.copy(alpha = DesertTokens.SUN_HALO_ALPHA * 0.4f),
                1f to Color.Transparent,
                center = sc,
                radius = sr * 5f
            )
            val disc = Brush.radialGradient(
                0f to DesertSunLit.copy(alpha = DesertTokens.SUN_DISC_ALPHA),
                0.5f to DesertChampagne.copy(alpha = DesertTokens.SUN_DISC_ALPHA * 0.71f),
                1f to DesertSunShade.copy(alpha = DesertTokens.SUN_DISC_ALPHA * 0.43f),
                center = Offset(sc.x - sr * 0.35f, sc.y - sr * 0.35f),
                radius = sr * 1.6f
            )
            val rays = Path()
            for (i in 0 until SUN_RAY_COUNT) {
                val a = DesertTokens.sunRayAngleRad(i, SUN_RAY_COUNT)
                val r0 = sr * 3f
                val r1 = r0 + if (i % 2 == 0) sr * 6.5f else sr * 3.6f
                rays.moveTo(sc.x - cos(a) * r0, sc.y + sin(a) * r0)
                rays.lineTo(sc.x - cos(a) * r1, sc.y + sin(a) * r1)
            }
            val glintLong = Path()
            val glintCross = Path()
            for (g in Glints) {
                val reach = g.third * d
                glintLong.glint(g.first * w, g.second * d, reach, reach * 0.30f, vertical = true)
                glintCross.glint(g.first * w, g.second * d, reach * 0.62f, reach * 0.16f, vertical = false)
            }
            val dunes = DuneLayers.map { layer ->
                val fill = Path()
                val crest = Path()
                duneSilhouette(layer, w, h, d, fill, crest)
                Triple(layer, fill, crest)
            }
            val hairline = DESERT_HAIRLINE_DP * d
            onDrawBehind {
                drawRect(brush = sky)
                drawRect(
                    brush = glow,
                    topLeft = Offset(glowCenter.x - glowRadius, glowCenter.y - glowRadius),
                    size = Size(glowRadius * 2f, glowRadius * 2f)
                )
                drawRect(brush = sheen)
                drawPoints(points = grain, pointMode = PointMode.Lines, color = DesertTitanium.copy(alpha = DesertTokens.GRAIN_ALPHA), strokeWidth = 1f)
                drawPoints(points = stars, pointMode = PointMode.Points, color = DesertStar.copy(alpha = 0.36f), strokeWidth = 1.2f * d, cap = StrokeCap.Round)
                drawCircle(brush = halo, radius = sr * 5f, center = sc)
                drawPath(path = rays, color = DesertChampagne.copy(alpha = DesertTokens.SUN_RAY_ALPHA), style = Stroke(width = 0.6f * d, cap = StrokeCap.Round))
                for (ring in SunRings) {
                    drawCircle(color = DesertChampagne.copy(alpha = ring.second), radius = sr * ring.first, center = sc, style = Stroke(width = hairline))
                }
                drawCircle(brush = disc, radius = sr, center = sc)
                drawPath(path = glintLong, color = DesertGlint.copy(alpha = 0.60f))
                drawPath(path = glintCross, color = DesertGlint.copy(alpha = 0.45f))
                for ((layer, fill, crest) in dunes) {
                    drawPath(path = fill, color = layer.color.copy(alpha = layer.fillAlpha))
                    if (layer.crestAlpha > 0f) {
                        drawPath(path = crest, color = DesertChampagne.copy(alpha = layer.crestAlpha), style = Stroke(width = hairline))
                    }
                }
            }
        }
    }

/** Sprite ornamen kartu hasil prarender: sekali per densitas, dipakai semua kartu. */
private class DesertSprites(
    val density: Float,
    val fan: ImageBitmap,
    val ripple: ImageBitmap
)

/** Hanya diakses dari thread UI (fase draw Compose); sengaja tanpa kunci. */
private var desertSpriteCache: DesertSprites? = null

private fun desertSprites(density: Density): DesertSprites {
    val cached = desertSpriteCache
    if (cached != null && cached.density == density.density) return cached
    val built = DesertSprites(
        density = density.density,
        fan = renderDesertSprite(density, DesertTokens.FAN_SPRITE_DP, DesertTokens.FAN_SPRITE_DP, glow = { spriteFanGlow() }) { spriteFan() },
        ripple = renderDesertSprite(density, DesertTokens.RIPPLE_SPRITE_WIDTH_DP, DesertTokens.RIPPLE_SPRITE_HEIGHT_DP) { spriteRipple() }
    )
    desertSpriteCache = built
    return built
}

/**
 * [Batch 1.0.109] Sprite dirender SEKALI lewat [renderReliefSprite]: [glow] = kilau halus (tanpa relief), [shapes] = bentuk keras yang
 * diberi relief timbul (bayangan jatuh + tepi bawah-kanan digelapkan, di-bake ke bitmap yang sama).
 */
private fun renderDesertSprite(
    density: Density,
    widthDp: Float,
    heightDp: Float,
    glow: (DrawScope.() -> Unit)? = null,
    shapes: (DrawScope.() -> Unit)? = null
): ImageBitmap = renderReliefSprite(
    density,
    DesertTokens.spritePx(widthDp, density.density),
    DesertTokens.spritePx(heightDp, density.density),
    glow,
    shapes
)

/** Kilau champagne di pojok kanan-atas sprite kipas: halus, TIDAK ikut diberi relief. */
private fun DrawScope.spriteFanGlow() {
    val corner = Offset(size.width, 0f)
    val glowR = DesertTokens.FAN_SPRITE_DP.dp.toPx()
    val glow = Brush.radialGradient(
        0f to DesertChampagne.copy(alpha = DesertTokens.CARD_GLOW_ALPHA),
        0.5f to DesertChampagne.copy(alpha = DesertTokens.CARD_GLOW_ALPHA * 0.31f),
        1f to Color.Transparent,
        center = corner,
        radius = glowR
    )
    drawRect(brush = glow, topLeft = Offset(size.width - glowR, 0f), size = Size(glowR, glowR))
}

/** Kipas Art Deco di pojok kanan-atas sprite: tiga busur konsentris, tujuh sinar bergantian panjang (bentuk keras, diberi relief). */
private fun DrawScope.spriteFan() {
    val corner = Offset(size.width, 0f)
    val stroke = Stroke(width = DESERT_HAIRLINE_DP.dp.toPx(), cap = StrokeCap.Round)
    val arcs = Path()
    for (i in 0 until FAN_ARC_COUNT) {
        val r = (30f + 22f * i).dp.toPx()
        arcs.arcTo(Rect(corner.x - r, corner.y - r, corner.x + r, corner.y + r), 90f, 90f, true)
    }
    drawPath(path = arcs, color = DesertBrass.copy(alpha = DesertTokens.CARD_ARC_ALPHA), style = stroke)
    val rays = Path()
    val inner = 30f.dp.toPx()
    for (i in 0 until FAN_RAY_COUNT) {
        val a = DesertTokens.fanRayAngleRad(i, FAN_RAY_COUNT)
        val outer = (if (i % 2 == 0) 74f else 52f).dp.toPx()
        rays.moveTo(corner.x + cos(a) * inner, corner.y + sin(a) * inner)
        rays.lineTo(corner.x + cos(a) * outer, corner.y + sin(a) * outer)
    }
    drawPath(path = rays, color = DesertBrass.copy(alpha = DesertTokens.CARD_RAY_ALPHA), style = Stroke(width = 0.7f.dp.toPx(), cap = StrokeCap.Round))
}

/** Riak pasir di pojok kanan-bawah sprite: lima garis gelombang yang memudar ke kiri. */
private fun DrawScope.spriteRipple() {
    val w = size.width
    val stroke = Stroke(width = DESERT_HAIRLINE_DP.dp.toPx(), cap = StrokeCap.Round)
    for (i in 0 until RIPPLE_LINE_COUNT) {
        val y = (8f + 6.5f * i).dp.toPx()
        val line = Path().apply {
            moveTo(0f, y)
            cubicTo(w * 0.30f, y - 5f.dp.toPx(), w * 0.55f, y + 5f.dp.toPx(), w, y - 2f.dp.toPx())
        }
        val brush = Brush.horizontalGradient(
            0f to DesertBrass.copy(alpha = 0f),
            1f to DesertBrass.copy(alpha = DesertTokens.CARD_RIPPLE_ALPHA - 0.015f * i),
            startX = 0f,
            endX = w
        )
        drawPath(path = line, brush = brush, style = stroke)
    }
}

/**
 * [Batch 1.0.98] Ornamen kartu Desert Titanium, digambar DI BELAKANG lapisan sumur (`insetWell`) seperti
 * [forestCardOrnament]. Sprite prarender: FULL = kipas + riak pasir (2 gambar), FAN = kipas saja (1 gambar), kartu
 * pendek = 0. Sprite lebih besar dari kartu kecil dipotong oleh bentuk Surface.
 */
internal fun Modifier.desertCardOrnament(): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val level = DesertTokens.cardOrnamentLevel(w / density, h / density)
    if (level == DesertTokens.CardOrnamentLevel.NONE) {
        onDrawBehind { }
    } else {
        val sprites = desertSprites(this)
        val fanOnly = level == DesertTokens.CardOrnamentLevel.FAN
        onDrawBehind {
            drawImage(sprites.fan, Offset(w - sprites.fan.width, 0f))
            if (!fanOnly) {
                drawImage(sprites.ripple, Offset(w - sprites.ripple.width, h - sprites.ripple.height))
            }
        }
    }
}
