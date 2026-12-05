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
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// ── Palet "Burgundy Frost" (Batch 1.0.100) ──────────────────────────────────────────────────────────────────────────
// Burgundy (anggur tua) bertemu skema DINGIN: permukaan navy-slate kebiruan, aksen es/baja biru dan platina perak, emas antik
// hanya untuk peringatan. Burgundy hadir di aksen primer (rose-claret terang agar terbaca di latar gelap), wadah primer anggur tua,
// kabut anggur di cakrawala bawah, dan ornamen. Kontras WCAG dihitung terhadap permukaan TERTERANG (BurgundySurfaceHighest):
//   teks utama 12,2:1 | teks sekunder 8,8:1 | outline 4,5:1 (komponen UI >= 3:1) | rose-claret >= 5,4:1 | es 7,7:1 | emas 7,8:1 | platina 8,7:1
// Aturan 4 aksen proyek tetap: primary = rose-claret, tertiary = emas antik (peringatan), error = ErrorRed (bersama), slate = platina;
// `secondary` = es baja biru (aksen jarang + ornamen dingin).
val BurgundyBase = Color(0xFF0B0D14)
val BurgundySurfaceLowest = Color(0xFF080A10)
val BurgundySurfaceLow = Color(0xFF0F121A)
val BurgundySurfaceContainer = Color(0xFF151922)
val BurgundySurfaceHigh = Color(0xFF1D222D)
val BurgundySurfaceHighest = Color(0xFF262C39)
val BurgundyTextPrimary = Color(0xFFEDEFF5)
val BurgundyTextSecondary = Color(0xFFC8CDDA)
val BurgundyOutline = Color(0xFF8A93A8)
val BurgundyOutlineVariant = Color(0xFF323949)
val BurgundyClaret = Color(0xFFDE88A3)
val BurgundyOnClaret = Color(0xFF3A0A17)
val BurgundyClaretContainer = Color(0xFF5B1628)
val BurgundyOnClaretContainer = Color(0xFFFFD9E0)
val BurgundyIce = Color(0xFF9EC4E8)
val BurgundyOnIce = Color(0xFF0A2438)
val BurgundyIceContainer = Color(0xFF1E3E5A)
val BurgundyOnIceContainer = Color(0xFFD3E8FA)
val BurgundyGold = Color(0xFFE3BC6A)
val BurgundyOnGold = Color(0xFF3A2803)
val BurgundyGoldContainer = Color(0xFF5A410E)
val BurgundyOnGoldContainer = Color(0xFFFFE6B3)
val BurgundyPlatinum = Color(0xFFC3CCDD)
val BurgundyPlatinumContainer = Color(0xFF2A3345)

private val BurgundySkyTop = Color(0xFF080B14)
private val BurgundyGround = Color(0xFF0C0509)
private val BurgundyWine = Color(0xFF8A1F3A)
private val BurgundyWineLit = Color(0xFFF3C9D3)
private val BurgundyThread = Color(0xFFC9D3E3)
private val BurgundyFrost = Color(0xFFBFD3EA)
private val BurgundyArcadeFar = Color(0xFF2B1420)
private val BurgundyArcadeNear = Color(0xFF0A0509)

private const val BURGUNDY_HAIRLINE_DP = 0.8f
private const val BURGUNDY_LCG_MULTIPLIER = 1664525L
private const val BURGUNDY_LCG_INCREMENT = 1013904223L
private const val BURGUNDY_LCG_MASK = 0xFFFFFFFFL
private const val BURGUNDY_UNIT_SCALE = 16777216f

/**
 * [Batch 1.0.100] Token gaya `ThemeStyleOption.BURGUNDY_FROST` ("Burgundy Frost"): angka dan fungsi murni (tanpa Compose)
 * supaya bisa diuji unit, pola sama dengan [DesertTokens]. Semua ornamen STATIS: digambar sekali ke layer offscreen (latar) atau
 * sprite `ImageBitmap` (kartu), tanpa animasi, blur, shader runtime, atau bayangan. Komposisi bergaya "old money": garis
 * kapur (pinstripe) halus, bingkai ganda dengan berlian di sudut, medali guilloche (rosette 12 lingkaran) separuh keluar layar di
 * kanan-atas, kilau es 4 sudut, dan dua lapis arkade lengkung di dasar layar dengan kabut anggur; kartu = mahkota sudut (busur +
 * sinar benang perak) dan garis plakat buku (dua garis + berlian).
 *
 * Anggaran alfa (kontras teks sekunder [BurgundyTextSecondary] tetap >= 4,5:1 di titik terburuk; dihitung di tes kontras):
 *  - latar: garis kapur .03 + kilau .05 + kabut anggur .20; arkade jauh .55 dan garis puncaknya .16
 *  - kartu (permukaan terterang + angkat putih .10): kilau .07, busur .12, sinar .12, garis plakat .16
 *  - cakram medali: ikon putih status bar >= 4,5:1
 */
internal object BurgundyTokens {
    const val STRIPE_ALPHA = 0.03f
    const val SHEEN_ALPHA = 0.05f
    const val WINE_GLOW_ALPHA = 0.20f
    const val FRAME_OUTER_ALPHA = 0.12f
    const val FRAME_INNER_ALPHA = 0.07f
    const val MEDALLION_HALO_ALPHA = 0.14f
    const val MEDALLION_DISC_ALPHA = 0.22f
    const val MEDALLION_LINE_ALPHA = 0.16f
    const val ARCADE_FAR_ALPHA = 0.55f
    const val ARCADE_NEAR_ALPHA = 0.92f
    const val ARCADE_CREST_ALPHA = 0.16f
    const val CARD_GLOW_ALPHA = 0.07f
    const val CARD_ARC_ALPHA = 0.12f
    const val CARD_RAY_ALPHA = 0.12f
    const val CARD_RULE_ALPHA = 0.12f

    const val CARD_ORNAMENT_MIN_HEIGHT_DP = 28f
    const val CARD_ORNAMENT_FULL_MIN_WIDTH_DP = 160f
    const val CARD_ORNAMENT_FULL_MIN_HEIGHT_DP = 52f
    const val CREST_SPRITE_DP = 96f
    const val RULE_SPRITE_WIDTH_DP = 132f
    const val RULE_SPRITE_HEIGHT_DP = 40f

    private const val CREST_RAY_FIRST_DEG = 94f
    private const val CREST_RAY_SPAN_DEG = 82f

    /** Tingkat ornamen kartu: tanpa (kartu pendek), mahkota sudut saja, atau mahkota + garis plakat. */
    enum class CardOrnamentLevel { NONE, CREST, FULL }

    fun cardOrnamentLevel(widthDp: Float, heightDp: Float): CardOrnamentLevel = when {
        widthDp <= 0f || heightDp < CARD_ORNAMENT_MIN_HEIGHT_DP -> CardOrnamentLevel.NONE
        widthDp >= CARD_ORNAMENT_FULL_MIN_WIDTH_DP && heightDp >= CARD_ORNAMENT_FULL_MIN_HEIGHT_DP -> CardOrnamentLevel.FULL
        else -> CardOrnamentLevel.CREST
    }

    /** Ukuran sprite dalam piksel: dibulatkan ke atas, minimal 1. */
    fun spritePx(dp: Float, density: Float): Int = ceil(dp * density).toInt().coerceAtLeast(1)

    /** Deret acak deterministik, nilai 0 sampai kurang dari 1: `count * 2` nilai (LCG), supaya bentuk latar stabil antar peluncuran. */
    fun scatter(count: Int, seed: Int): FloatArray {
        val n = count.coerceAtLeast(0) * 2
        val out = FloatArray(n)
        var state = seed.toLong() and BURGUNDY_LCG_MASK
        for (i in 0 until n) {
            state = (state * BURGUNDY_LCG_MULTIPLIER + BURGUNDY_LCG_INCREMENT) and BURGUNDY_LCG_MASK
            out[i] = (state shr 8).toFloat() / BURGUNDY_UNIT_SCALE
        }
        return out
    }

    /** Jumlah garis kapur vertikal untuk lebar layar; 0 bila masukan tidak valid. */
    fun stripeCount(widthDp: Float, pitchDp: Float): Int =
        if (widthDp <= 0f || pitchDp <= 0f) 0 else ceil(widthDp / pitchDp).toInt() + 1

    /** Jumlah lengkung arkade untuk lebar layar; minimal tiga. */
    fun arcadeCount(widthDp: Float, archDp: Float): Int =
        if (widthDp <= 0f || archDp <= 0f) 3 else ceil(widthDp / archDp).toInt().coerceAtLeast(3)

    /**
     * Tinggi lengkung arkade (dp di atas pangkal) pada posisi [xDp]: tiap lengkung = setengah elips selebar [archDp] dan setinggi
     * [heightDp]; lebar total dibagi rata ke [count] lengkung supaya pas dengan [widthDp] (pangkal bertemu di sambungan = 0).
     */
    fun archRise(xDp: Float, widthDp: Float, count: Int, heightDp: Float): Float {
        if (widthDp <= 0f || count <= 0 || heightDp <= 0f || xDp < 0f || xDp > widthDp) return 0f
        val span = widthDp / count
        val local = (xDp % span) / span
        val u = local * 2f - 1f
        return heightDp * sqrt((1f - u * u).coerceAtLeast(0f))
    }

    /** Sudut (radian) tiap lingkaran rosette ke-[index] dari [count], merata mengelilingi pusat medali. */
    fun rosetteAngleRad(index: Int, count: Int): Float =
        if (count <= 0) 0f else (2.0 * PI * index / count).toFloat()

    /** Sudut (radian) sinar mahkota kartu ke-[index] dari [count], dari pojok kanan-atas ke arah kiri-bawah. */
    fun crestRayAngleRad(index: Int, count: Int): Float {
        val fraction = if (count <= 1) 0.5f else index.toFloat() / (count - 1)
        return ((CREST_RAY_FIRST_DEG + CREST_RAY_SPAN_DEG * fraction) * PI / 180.0).toFloat()
    }
}

private const val MEDALLION_X_FRACTION = 0.86f
private const val MEDALLION_Y_DP = 62f
private const val MEDALLION_RADIUS_DP = 28f
private const val ROSETTE_CIRCLES = 12
private const val TICK_COUNT = 24
private const val STRIPE_PITCH_DP = 14f
private const val FRAME_OUTER_INSET_DP = 6f
private const val FRAME_INNER_INSET_DP = 9.5f
private const val FRAME_DIAMOND_DP = 3.2f
private const val ARCADE_SAMPLE_DP = 3f
private const val CREST_ARC_COUNT = 3
private const val CREST_RAY_COUNT = 7
private const val RULE_LINE_COUNT = 2

/** Kilau es 4 sudut: (posisi x sebagai fraksi lebar, posisi y dp, panjang jangkauan dp). */
private val Glints = listOf(Triple(0.52f, 34f, 5f), Triple(0.70f, 150f, 4f), Triple(0.94f, 214f, 5.5f))

/** Lapisan arkade: (dasar dp, tinggi lengkung dp, lebar lengkung dp, warna, alfa isi, alfa garis puncak). */
private class ArcadeLayer(
    val groundDp: Float,
    val heightDp: Float,
    val archDp: Float,
    val color: Color,
    val fillAlpha: Float,
    val crestAlpha: Float
)

private val ArcadeLayers = listOf(
    ArcadeLayer(26f, 40f, 72f, BurgundyArcadeFar, BurgundyTokens.ARCADE_FAR_ALPHA, BurgundyTokens.ARCADE_CREST_ALPHA),
    ArcadeLayer(4f, 24f, 96f, BurgundyArcadeNear, BurgundyTokens.ARCADE_NEAR_ALPHA, 0f)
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

private fun Path.diamond(cx: Float, cy: Float, s: Float) {
    moveTo(cx, cy - s)
    lineTo(cx + s, cy)
    lineTo(cx, cy + s)
    lineTo(cx - s, cy)
    close()
}

/** Siluet satu lapis arkade: [fill] tertutup sampai tepi bawah layar, [crest] hanya garis puncak lengkungnya. */
private fun arcadeSilhouette(layer: ArcadeLayer, wPx: Float, hPx: Float, density: Float, fill: Path, crest: Path) {
    val wDp = wPx / density
    val count = BurgundyTokens.arcadeCount(wDp, layer.archDp)
    val samples = ceil(wDp / ARCADE_SAMPLE_DP).toInt()
    for (k in 0..samples) {
        val xDp = minOf(wDp, k * ARCADE_SAMPLE_DP)
        val rise = BurgundyTokens.archRise(xDp, wDp, count, layer.heightDp)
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
 * [Batch 1.0.100] Latar Burgundy Frost. Seluruh latar digambar SEKALI (`drawWithCache`) ke layer offscreen, lalu hanya disalin
 * ke layar; tidak ada animasi. Urutan: langit -> kabut anggur -> kilau es diagonal -> garis kapur -> bingkai ganda + berlian
 * sudut -> medali guilloche (halo, cincin, tanda jam, rosette, cakram) -> kilau 4 sudut -> dua lapis arkade.
 */
internal fun Modifier.burgundyBackdrop(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithCache {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) {
            onDrawBehind { }
        } else {
            val d = density
            val hairline = BURGUNDY_HAIRLINE_DP * d
            val sky = Brush.verticalGradient(0f to BurgundySkyTop, 0.55f to BurgundyBase, 1f to BurgundyGround, startY = 0f, endY = h)
            val glowRadius = w * 0.95f
            val glowCenter = Offset(w * 0.30f, h * 0.94f)
            val glow = Brush.radialGradient(
                0f to BurgundyWine.copy(alpha = BurgundyTokens.WINE_GLOW_ALPHA),
                0.5f to BurgundyWine.copy(alpha = BurgundyTokens.WINE_GLOW_ALPHA * 0.35f),
                1f to Color.Transparent,
                center = glowCenter,
                radius = glowRadius
            )
            val sheen = Brush.linearGradient(
                0f to BurgundyFrost.copy(alpha = 0f),
                0.28f to BurgundyFrost.copy(alpha = 0f),
                0.40f to BurgundyFrost.copy(alpha = BurgundyTokens.SHEEN_ALPHA),
                0.52f to BurgundyFrost.copy(alpha = 0f),
                1f to BurgundyFrost.copy(alpha = 0f),
                start = Offset.Zero,
                end = Offset(w, h)
            )
            val pitch = STRIPE_PITCH_DP * d
            val stripes = ArrayList<Offset>()
            for (i in 0 until BurgundyTokens.stripeCount(w / d, STRIPE_PITCH_DP)) {
                stripes.add(Offset(i * pitch, 0f))
                stripes.add(Offset(i * pitch, h))
            }
            val outerInset = FRAME_OUTER_INSET_DP * d
            val innerInset = FRAME_INNER_INSET_DP * d
            val frameOuter = Path().apply { addRect(Rect(outerInset, outerInset, w - outerInset, h - outerInset)) }
            val frameInner = Path().apply { addRect(Rect(innerInset, innerInset, w - innerInset, h - innerInset)) }
            val diamonds = Path().apply {
                val s = FRAME_DIAMOND_DP * d
                diamond(outerInset, outerInset, s)
                diamond(w - outerInset, outerInset, s)
                diamond(outerInset, h - outerInset, s)
                diamond(w - outerInset, h - outerInset, s)
            }
            val mc = Offset(w * MEDALLION_X_FRACTION, MEDALLION_Y_DP * d)
            val mr = MEDALLION_RADIUS_DP * d
            val halo = Brush.radialGradient(
                0f to BurgundyWine.copy(alpha = BurgundyTokens.MEDALLION_HALO_ALPHA),
                0.4f to BurgundyWine.copy(alpha = BurgundyTokens.MEDALLION_HALO_ALPHA * 0.4f),
                1f to Color.Transparent,
                center = mc,
                radius = mr * 3.4f
            )
            val disc = Brush.radialGradient(
                0f to BurgundyWineLit.copy(alpha = BurgundyTokens.MEDALLION_DISC_ALPHA),
                0.6f to BurgundyWine.copy(alpha = BurgundyTokens.MEDALLION_DISC_ALPHA * 0.8f),
                1f to BurgundyWine.copy(alpha = BurgundyTokens.MEDALLION_DISC_ALPHA * 0.3f),
                center = Offset(mc.x - mr * 0.12f, mc.y - mr * 0.12f),
                radius = mr * 0.42f
            )
            val rosette = Path()
            val petal = mr * 0.5f
            for (i in 0 until ROSETTE_CIRCLES) {
                val a = BurgundyTokens.rosetteAngleRad(i, ROSETTE_CIRCLES)
                val px = mc.x + cos(a) * petal
                val py = mc.y + sin(a) * petal
                rosette.addOval(Rect(px - petal, py - petal, px + petal, py + petal))
            }
            val ticks = Path()
            for (i in 0 until TICK_COUNT) {
                val a = BurgundyTokens.rosetteAngleRad(i, TICK_COUNT)
                val r0 = mr * 1.2f
                val r1 = r0 + if (i % 2 == 0) mr * 0.22f else mr * 0.12f
                ticks.moveTo(mc.x + cos(a) * r0, mc.y + sin(a) * r0)
                ticks.lineTo(mc.x + cos(a) * r1, mc.y + sin(a) * r1)
            }
            val glintLong = Path()
            val glintCross = Path()
            for (g in Glints) {
                val reach = g.third * d
                glintLong.glint(g.first * w, g.second * d, reach, reach * 0.30f, vertical = true)
                glintCross.glint(g.first * w, g.second * d, reach * 0.62f, reach * 0.16f, vertical = false)
            }
            val arcades = ArcadeLayers.map { layer ->
                val fill = Path()
                val crest = Path()
                arcadeSilhouette(layer, w, h, d, fill, crest)
                Triple(layer, fill, crest)
            }
            onDrawBehind {
                drawRect(brush = sky)
                drawRect(
                    brush = glow,
                    topLeft = Offset(glowCenter.x - glowRadius, glowCenter.y - glowRadius),
                    size = Size(glowRadius * 2f, glowRadius * 2f)
                )
                drawRect(brush = sheen)
                drawPoints(points = stripes, pointMode = PointMode.Lines, color = BurgundyFrost.copy(alpha = BurgundyTokens.STRIPE_ALPHA), strokeWidth = 1f)
                drawPath(path = frameOuter, color = BurgundyThread.copy(alpha = BurgundyTokens.FRAME_OUTER_ALPHA), style = Stroke(width = hairline))
                drawPath(path = frameInner, color = BurgundyThread.copy(alpha = BurgundyTokens.FRAME_INNER_ALPHA), style = Stroke(width = hairline))
                drawPath(path = diamonds, color = BurgundyThread.copy(alpha = 0.22f))
                drawCircle(brush = halo, radius = mr * 3.4f, center = mc)
                drawCircle(color = BurgundyThread.copy(alpha = BurgundyTokens.MEDALLION_LINE_ALPHA), radius = mr, center = mc, style = Stroke(width = hairline))
                drawCircle(color = BurgundyThread.copy(alpha = BurgundyTokens.MEDALLION_LINE_ALPHA * 0.6f), radius = mr * 1.2f, center = mc, style = Stroke(width = hairline))
                drawPath(path = ticks, color = BurgundyThread.copy(alpha = BurgundyTokens.MEDALLION_LINE_ALPHA * 0.8f), style = Stroke(width = 0.6f * d, cap = StrokeCap.Round))
                drawPath(path = rosette, color = BurgundyThread.copy(alpha = BurgundyTokens.MEDALLION_LINE_ALPHA), style = Stroke(width = hairline))
                drawCircle(brush = disc, radius = mr * 0.42f, center = mc)
                drawPath(path = glintLong, color = BurgundyFrost.copy(alpha = 0.55f))
                drawPath(path = glintCross, color = BurgundyFrost.copy(alpha = 0.40f))
                for ((layer, fill, crest) in arcades) {
                    drawPath(path = fill, color = layer.color.copy(alpha = layer.fillAlpha))
                    if (layer.crestAlpha > 0f) {
                        drawPath(path = crest, color = BurgundyThread.copy(alpha = layer.crestAlpha), style = Stroke(width = hairline))
                    }
                }
            }
        }
    }

/** Sprite ornamen kartu hasil prarender: sekali per densitas, dipakai semua kartu. */
private class BurgundySprites(
    val density: Float,
    val crest: ImageBitmap,
    val rule: ImageBitmap
)

/** Hanya diakses dari thread UI (fase draw Compose); sengaja tanpa kunci. */
private var burgundySpriteCache: BurgundySprites? = null

private fun burgundySprites(density: Density): BurgundySprites {
    val cached = burgundySpriteCache
    if (cached != null && cached.density == density.density) return cached
    val built = BurgundySprites(
        density = density.density,
        crest = renderBurgundySprite(density, BurgundyTokens.CREST_SPRITE_DP, BurgundyTokens.CREST_SPRITE_DP, glow = { spriteCrestGlow() }) { spriteCrest() },
        rule = renderBurgundySprite(density, BurgundyTokens.RULE_SPRITE_WIDTH_DP, BurgundyTokens.RULE_SPRITE_HEIGHT_DP) { spriteRule() }
    )
    burgundySpriteCache = built
    return built
}

/**
 * [Batch 1.0.109] Sprite dirender SEKALI lewat [renderReliefSprite]: [glow] = kilau halus (tanpa relief), [shapes] = bentuk keras yang
 * diberi relief timbul (bayangan jatuh + tepi bawah-kanan digelapkan, di-bake ke bitmap yang sama).
 */
private fun renderBurgundySprite(
    density: Density,
    widthDp: Float,
    heightDp: Float,
    glow: (DrawScope.() -> Unit)? = null,
    shapes: (DrawScope.() -> Unit)? = null
): ImageBitmap = renderReliefSprite(
    density,
    BurgundyTokens.spritePx(widthDp, density.density),
    BurgundyTokens.spritePx(heightDp, density.density),
    glow,
    shapes
)

/** Kilau anggur di pojok kanan-atas sprite mahkota: halus, TIDAK ikut diberi relief. */
private fun DrawScope.spriteCrestGlow() {
    val corner = Offset(size.width, 0f)
    val glowR = BurgundyTokens.CREST_SPRITE_DP.dp.toPx()
    val glow = Brush.radialGradient(
        0f to BurgundyWine.copy(alpha = BurgundyTokens.CARD_GLOW_ALPHA),
        0.5f to BurgundyWine.copy(alpha = BurgundyTokens.CARD_GLOW_ALPHA * 0.3f),
        1f to Color.Transparent,
        center = corner,
        radius = glowR
    )
    drawRect(brush = glow, topLeft = Offset(size.width - glowR, 0f), size = Size(glowR, glowR))
}

/** Mahkota sudut di pojok kanan-atas sprite: tiga busur konsentris, tujuh sinar benang perak, berlian di ujung diagonal (bentuk keras, diberi relief). */
private fun DrawScope.spriteCrest() {
    val corner = Offset(size.width, 0f)
    val stroke = Stroke(width = BURGUNDY_HAIRLINE_DP.dp.toPx(), cap = StrokeCap.Round)
    val arcs = Path()
    for (i in 0 until CREST_ARC_COUNT) {
        val r = (30f + 22f * i).dp.toPx()
        arcs.arcTo(Rect(corner.x - r, corner.y - r, corner.x + r, corner.y + r), 90f, 90f, true)
    }
    drawPath(path = arcs, color = BurgundyThread.copy(alpha = BurgundyTokens.CARD_ARC_ALPHA), style = stroke)
    val rays = Path()
    val inner = 30f.dp.toPx()
    for (i in 0 until CREST_RAY_COUNT) {
        val a = BurgundyTokens.crestRayAngleRad(i, CREST_RAY_COUNT)
        val outer = (if (i % 2 == 0) 74f else 52f).dp.toPx()
        rays.moveTo(corner.x + cos(a) * inner, corner.y + sin(a) * inner)
        rays.lineTo(corner.x + cos(a) * outer, corner.y + sin(a) * outer)
    }
    drawPath(path = rays, color = BurgundyThread.copy(alpha = BurgundyTokens.CARD_RAY_ALPHA), style = Stroke(width = 0.7f.dp.toPx(), cap = StrokeCap.Round))
    val gem = Path().apply { diamond(corner.x - 46f.dp.toPx(), 46f.dp.toPx(), 2.6f.dp.toPx()) }
    drawPath(path = gem, color = BurgundyFrost.copy(alpha = BurgundyTokens.CARD_ARC_ALPHA + 0.02f))
}

/** Garis plakat buku di pojok kanan-bawah sprite: dua garis yang memudar ke kiri, berlian kecil di ujung kanan. */
private fun DrawScope.spriteRule() {
    val w = size.width
    val stroke = Stroke(width = BURGUNDY_HAIRLINE_DP.dp.toPx(), cap = StrokeCap.Round)
    for (i in 0 until RULE_LINE_COUNT) {
        val y = (14f + 5f * i).dp.toPx()
        val brush = Brush.horizontalGradient(
            0f to BurgundyThread.copy(alpha = 0f),
            1f to BurgundyThread.copy(alpha = BurgundyTokens.CARD_RULE_ALPHA - 0.04f * i),
            startX = 0f,
            endX = w - 16f.dp.toPx()
        )
        val line = Path().apply {
            moveTo(0f, y)
            lineTo(w - 16f.dp.toPx(), y)
        }
        drawPath(path = line, brush = brush, style = stroke)
    }
    val gem = Path().apply { diamond(w - 9f.dp.toPx(), 16.5f.dp.toPx(), 3f.dp.toPx()) }
    drawPath(path = gem, color = BurgundyFrost.copy(alpha = BurgundyTokens.CARD_RULE_ALPHA + 0.02f))
}

/**
 * [Batch 1.0.100] Ornamen kartu Burgundy Frost, digambar DI BELAKANG lapisan sumur (`insetWell`) seperti [desertCardOrnament].
 * Sprite prarender: FULL = mahkota + garis plakat (2 gambar), CREST = mahkota saja (1 gambar), kartu pendek = 0.
 */
internal fun Modifier.burgundyCardOrnament(): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val level = BurgundyTokens.cardOrnamentLevel(w / density, h / density)
    if (level == BurgundyTokens.CardOrnamentLevel.NONE) {
        onDrawBehind { }
    } else {
        val sprites = burgundySprites(this)
        val crestOnly = level == BurgundyTokens.CardOrnamentLevel.CREST
        onDrawBehind {
            drawImage(sprites.crest, Offset(w - sprites.crest.width, 0f))
            if (!crestOnly) {
                drawImage(sprites.rule, Offset(w - sprites.rule.width, h - sprites.rule.height))
            }
        }
    }
}
