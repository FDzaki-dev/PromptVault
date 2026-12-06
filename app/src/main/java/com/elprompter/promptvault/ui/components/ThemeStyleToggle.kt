package com.elprompter.promptvault.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.R
import com.elprompter.promptvault.data.ThemeStyleOption
import com.elprompter.promptvault.ui.theme.AppBackground
import com.elprompter.promptvault.ui.theme.BurgundyBase
import com.elprompter.promptvault.ui.theme.BurgundyClaret
import com.elprompter.promptvault.ui.theme.BurgundyIce
import com.elprompter.promptvault.ui.theme.BurgundySurfaceContainer
import com.elprompter.promptvault.ui.theme.BurgundyTextPrimary
import com.elprompter.promptvault.ui.theme.CosmicBase
import com.elprompter.promptvault.ui.theme.CosmicNebula
import com.elprompter.promptvault.ui.theme.CosmicOrange
import com.elprompter.promptvault.ui.theme.CosmicSurfaceContainer
import com.elprompter.promptvault.ui.theme.CosmicTextPrimary
import com.elprompter.promptvault.ui.theme.CupertinoBlue
import com.elprompter.promptvault.ui.theme.CupertinoTeal
import com.elprompter.promptvault.ui.theme.DesertBase
import com.elprompter.promptvault.ui.theme.DesertChampagne
import com.elprompter.promptvault.ui.theme.DesertOasis
import com.elprompter.promptvault.ui.theme.DesertSurfaceContainer
import com.elprompter.promptvault.ui.theme.DesertTextPrimary
import com.elprompter.promptvault.ui.theme.ForestBase
import com.elprompter.promptvault.ui.theme.ForestEmerald
import com.elprompter.promptvault.ui.theme.ForestSurfaceContainer
import com.elprompter.promptvault.ui.theme.ForestTextPrimary
import com.elprompter.promptvault.ui.theme.ForestUltramarine
import com.elprompter.promptvault.ui.theme.GlassFrost
import com.elprompter.promptvault.ui.theme.GlassIce
import com.elprompter.promptvault.ui.theme.NeoAmber
import com.elprompter.promptvault.ui.theme.NeoTeal
import com.elprompter.promptvault.ui.theme.Primary
import com.elprompter.promptvault.ui.theme.SakuraBase
import com.elprompter.promptvault.ui.theme.SakuraBlossom
import com.elprompter.promptvault.ui.theme.SakuraSurfaceContainer
import com.elprompter.promptvault.ui.theme.SakuraTextPrimary
import com.elprompter.promptvault.ui.theme.SakuraWisteria
import com.elprompter.promptvault.ui.theme.Secondary
import com.elprompter.promptvault.ui.theme.SurfaceContainer
import com.elprompter.promptvault.ui.theme.TextPrimary

/**
 * [Batch 1.0.118] Pemilih gaya tema didesain ulang dari 9 baris saklar bertumpuk ke bawah menjadi galeri:
 * (1) kartu "Sedang aktif" (pratinjau besar + nama + tagline + palet) dan (2) grid [GALLERY_COLUMNS] kolom kartu pratinjau
 * (9 gaya = 3x3, muat satu layar tanpa gulir di HP umum). Tiap kartu menggambar miniatur gayanya SENDIRI (latar, kartu, aksen,
 * motif khas) dari konstanta palet aslinya, jadi tampilan tiap gaya terlihat sebelum dipilih, bukan sekadar nama.
 *
 * Perilaku TIDAK berubah dari versi saklar: tepat satu gaya aktif; mengetuk gaya yang sedang aktif tidak berbuat apa-apa
 * (tidak pernah ada kondisi "0 gaya"); pemilihan berlaku langsung ke seluruh app lewat `onSelect`.
 *
 * Performa: kartu pratinjau TIDAK memakai `TactileSurface` (tanpa bake kedalaman per kartu); miniatur digambar dengan primitif
 * Canvas murah (tanpa blur/shader/bitmap). Satu-satunya efek bayangan = cahaya halus kartu terpilih.
 *
 * Menambah gaya baru: tambah nilai di [ThemeStyleOption] DAN satu entri di [THEME_GALLERY]; `ThemeGalleryTest` menggagalkan
 * build bila ada gaya yang tidak punya entri.
 */
@Composable
fun ThemeStyleToggle(
    selected: ThemeStyleOption,
    onSelect: (ThemeStyleOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val active = THEME_GALLERY.firstOrNull { it.option == selected } ?: THEME_GALLERY.first()
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.theme_toggle_title),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onBackground
            )
            Text(
                stringResource(R.string.theme_toggle_description),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        ActiveThemeCard(entry = active)
        SectionLabel(stringResource(R.string.theme_gallery_section))
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(GRID_GAP)) {
            galleryRows(THEME_GALLERY).forEach { rowEntries ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(GRID_GAP)) {
                    rowEntries.forEach { entry ->
                        ThemeTile(
                            entry = entry,
                            selected = entry.option == selected,
                            onClick = {
                                if (entry.option != selected) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(entry.option)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(GALLERY_COLUMNS - rowEntries.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** Kartu fitur: tema yang sedang dipakai. Isinya berganti dengan crossfade; tinggi isi tetap supaya kartu tidak melompat. */
@Composable
private fun ActiveThemeCard(entry: ThemeGalleryEntry) {
    val colors = MaterialTheme.colorScheme
    VaultCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Crossfade(targetState = entry, animationSpec = tween(CROSSFADE_MS), label = "themeHeroArt") { shown ->
                ThemePreviewArt(
                    entry = shown,
                    modifier = Modifier
                        .size(width = HERO_ART_WIDTH, height = HERO_ART_HEIGHT)
                        .clip(HERO_ART_SHAPE)
                        .border(1.dp, shown.text.copy(alpha = 0.16f), HERO_ART_SHAPE)
                )
            }
            Crossfade(
                targetState = entry,
                modifier = Modifier.weight(1f),
                animationSpec = tween(CROSSFADE_MS),
                label = "themeHeroText"
            ) { shown ->
                Column(
                    modifier = Modifier.fillMaxWidth().height(HERO_ART_HEIGHT),
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                ) {
                    Text(
                        stringResource(R.string.theme_gallery_active_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary
                    )
                    Text(
                        stringResource(shown.nameRes),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        stringResource(shown.taglineRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(modifier = Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaletteDot(shown.accent)
                        PaletteDot(shown.accent2)
                        PaletteDot(shown.card)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteDot(color: Color) {
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f), CircleShape)
    )
}

/**
 * Satu kartu pratinjau. Warna kartu (latar, label, cincin, lencana) SEMUANYA dari palet gaya yang dipratinjau, bukan dari gaya
 * aktif, jadi kontras label terjaga di gaya mana pun yang sedang aktif (dijaga `ThemeGalleryTest`).
 */
@Composable
private fun ThemeTile(
    entry: ThemeGalleryEntry,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = TILE_SHAPE
    val interaction = remember { MutableInteractionSource() }
    val ring by animateColorAsState(
        targetValue = if (selected) entry.accent else entry.text.copy(alpha = 0.12f),
        animationSpec = tween(CROSSFADE_MS),
        label = "themeTileRing"
    )
    val glow by animateDpAsState(
        targetValue = if (selected) 12.dp else 0.dp,
        animationSpec = tween(CROSSFADE_MS),
        label = "themeTileGlow"
    )
    Column(
        modifier = modifier
            .pressScale(interaction)
            .shadow(elevation = glow, shape = shape, ambientColor = entry.accent, spotColor = entry.accent)
            .clip(shape)
            .background(entry.card)
            .border(1.5.dp, ring, shape)
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick
            )
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
            ThemePreviewArt(entry = entry, modifier = Modifier.fillMaxSize())
            SelectedBadgeLayer(selected = selected, entry = entry)
        }
        Text(
            stringResource(entry.nameRes),
            style = MaterialTheme.typography.labelMedium,
            color = entry.text,
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 7.dp)
        )
    }
}

/**
 * [Batch 1.0.119] Lencana terpilih dengan animasi masuk/keluar. SENGAJA fungsi ber-receiver [BoxScope] (bukan dipanggil langsung di
 * lambda `Box` di dalam `Column` pada [ThemeTile]): di sana `AnimatedVisibility` ter-resolve ke overload `ColumnScope.AnimatedVisibility`
 * lewat receiver implisit `Column` luar, dan kompilator menolaknya (DslMarker `LayoutScopeMarker`: "cannot be called in this context
 * with an implicit receiver", `build.yml` run 356). Di fungsi ini hanya ada receiver `BoxScope`, jadi yang terpilih overload tingkat atas.
 */
@Composable
private fun BoxScope.SelectedBadgeLayer(selected: Boolean, entry: ThemeGalleryEntry) {
    AnimatedVisibility(
        visible = selected,
        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
        enter = scaleIn(animationSpec = tween(BADGE_MS)) + fadeIn(animationSpec = tween(BADGE_MS)),
        exit = scaleOut(animationSpec = tween(BADGE_MS)) + fadeOut(animationSpec = tween(BADGE_MS))
    ) {
        SelectedBadge(fill = entry.accent, mark = entry.base)
    }
}

/** Lencana bulat bertanda centang (digambar langsung, tanpa dependensi ikon). */
@Composable
private fun SelectedBadge(fill: Color, mark: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val s = size.minDimension
        drawCircle(fill)
        val tick = Path().apply {
            moveTo(s * 0.27f, s * 0.52f)
            lineTo(s * 0.44f, s * 0.68f)
            lineTo(s * 0.73f, s * 0.34f)
        }
        drawPath(tick, mark, style = Stroke(width = s * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun ThemePreviewArt(entry: ThemeGalleryEntry, modifier: Modifier = Modifier) {
    Spacer(modifier = modifier.drawBehind { drawThemePreview(entry) })
}

// ---------------------------------------------------------------------------------------------------------------------
// Data galeri (murni; diuji di ThemeGalleryTest)
// ---------------------------------------------------------------------------------------------------------------------

internal const val GALLERY_COLUMNS = 3

/** Memecah daftar jadi baris berisi paling banyak [columns] item (baris terakhir boleh pendek; UI mengisinya dengan Spacer). */
internal fun <T> galleryRows(items: List<T>, columns: Int = GALLERY_COLUMNS): List<List<T>> = items.chunked(columns)

internal enum class PreviewMotif { NONE, STARS, PINES, DUNES, FROST, PETALS }

internal enum class PreviewSurface { FLAT, GLASS, SOFT }

/**
 * Isi satu kartu galeri. `base` = latar miniatur, `card` = kartu miniatur sekaligus latar label, `text` = teks di atas keduanya,
 * `accent`/`accent2` = aksen utama/kedua gaya itu. Semua diambil dari konstanta palet asli gaya (bukan salinan heksa).
 */
@Immutable
internal class ThemeGalleryEntry(
    val option: ThemeStyleOption,
    @StringRes val nameRes: Int,
    @StringRes val taglineRes: Int,
    val base: Color,
    val card: Color,
    val text: Color,
    val accent: Color,
    val accent2: Color,
    val motif: PreviewMotif,
    val surface: PreviewSurface,
    val cornerFraction: Float = 0.14f
)

internal val THEME_GALLERY: List<ThemeGalleryEntry> = listOf(
    ThemeGalleryEntry(
        ThemeStyleOption.GLASSMORPHISM, R.string.theme_toggle_glassmorphism, R.string.theme_tagline_glassmorphism,
        base = AppBackground, card = SurfaceContainer, text = TextPrimary, accent = GlassIce, accent2 = GlassFrost,
        motif = PreviewMotif.NONE, surface = PreviewSurface.GLASS
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.NEUMORPHISM, R.string.theme_toggle_neumorphism, R.string.theme_tagline_neumorphism,
        base = AppBackground, card = SurfaceContainer, text = TextPrimary, accent = NeoTeal, accent2 = NeoAmber,
        motif = PreviewMotif.NONE, surface = PreviewSurface.SOFT, cornerFraction = 0.16f
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.MATERIAL3, R.string.theme_toggle_material3, R.string.theme_tagline_material3,
        base = AppBackground, card = SurfaceContainer, text = TextPrimary, accent = Primary, accent2 = Secondary,
        motif = PreviewMotif.NONE, surface = PreviewSurface.FLAT, cornerFraction = 0.12f
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.CUPERTINO, R.string.theme_toggle_cupertino, R.string.theme_tagline_cupertino,
        base = AppBackground, card = SurfaceContainer, text = TextPrimary, accent = CupertinoBlue, accent2 = CupertinoTeal,
        motif = PreviewMotif.NONE, surface = PreviewSurface.FLAT, cornerFraction = 0.20f
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.COSMIC_ORANGE, R.string.theme_toggle_cosmic_orange, R.string.theme_tagline_cosmic_orange,
        base = CosmicBase, card = CosmicSurfaceContainer, text = CosmicTextPrimary, accent = CosmicOrange, accent2 = CosmicNebula,
        motif = PreviewMotif.STARS, surface = PreviewSurface.FLAT
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.MIDNIGHT_FOREST, R.string.theme_toggle_midnight_forest, R.string.theme_tagline_midnight_forest,
        base = ForestBase, card = ForestSurfaceContainer, text = ForestTextPrimary, accent = ForestEmerald, accent2 = ForestUltramarine,
        motif = PreviewMotif.PINES, surface = PreviewSurface.FLAT
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.DESERT_TITANIUM, R.string.theme_toggle_desert_titanium, R.string.theme_tagline_desert_titanium,
        base = DesertBase, card = DesertSurfaceContainer, text = DesertTextPrimary, accent = DesertChampagne, accent2 = DesertOasis,
        motif = PreviewMotif.DUNES, surface = PreviewSurface.FLAT
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.BURGUNDY_FROST, R.string.theme_toggle_burgundy_frost, R.string.theme_tagline_burgundy_frost,
        base = BurgundyBase, card = BurgundySurfaceContainer, text = BurgundyTextPrimary, accent = BurgundyClaret, accent2 = BurgundyIce,
        motif = PreviewMotif.FROST, surface = PreviewSurface.FLAT
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.SAKURA_MIDNIGHT, R.string.theme_toggle_sakura_midnight, R.string.theme_tagline_sakura_midnight,
        base = SakuraBase, card = SakuraSurfaceContainer, text = SakuraTextPrimary, accent = SakuraBlossom, accent2 = SakuraWisteria,
        motif = PreviewMotif.PETALS, surface = PreviewSurface.FLAT
    )
)

// ---------------------------------------------------------------------------------------------------------------------
// Gambar miniatur (koordinat relatif: x terhadap lebar, y terhadap tinggi, jari-jari terhadap lebar)
// ---------------------------------------------------------------------------------------------------------------------

private val GRID_GAP = 10.dp
private val TILE_SHAPE = RoundedCornerShape(18.dp)
private val HERO_ART_SHAPE = RoundedCornerShape(16.dp)
private val HERO_ART_WIDTH = 96.dp
private val HERO_ART_HEIGHT = 112.dp
private const val CROSSFADE_MS = 240
private const val BADGE_MS = 180

/** Titik bintang Cosmic: (x, y, alfa) berurutan. */
private val STAR_POINTS = floatArrayOf(
    0.58f, 0.06f, 0.90f, 0.93f, 0.09f, 0.60f, 0.70f, 0.26f, 0.50f, 0.06f, 0.28f, 0.50f,
    0.05f, 0.80f, 0.60f, 0.94f, 0.78f, 0.70f, 0.10f, 0.95f, 0.50f, 0.88f, 0.93f, 0.80f
)

/** Kelopak Sakura: (x, y, jari-jari) berurutan. */
private val PETAL_POINTS = floatArrayOf(
    0.62f, 0.07f, 0.020f, 0.78f, 0.14f, 0.026f, 0.92f, 0.22f, 0.018f,
    0.07f, 0.27f, 0.016f, 0.05f, 0.82f, 0.022f, 0.93f, 0.80f, 0.018f
)

private fun DrawScope.bar(x: Float, y: Float, barWidth: Float, barHeight: Float, color: Color) {
    val h = barHeight * size.height
    drawRoundRect(
        color = color,
        topLeft = Offset(x * size.width, y * size.height),
        size = Size(barWidth * size.width, h),
        cornerRadius = CornerRadius(h / 2f)
    )
}

private fun DrawScope.drawThemePreview(e: ThemeGalleryEntry) {
    val w = size.width
    val h = size.height
    drawRect(e.base)
    drawRect(
        Brush.radialGradient(
            colors = listOf(e.accent.copy(alpha = 0.30f), Color.Transparent),
            center = Offset(w * 0.86f, h * 0.04f),
            radius = w * 0.95f
        )
    )
    drawMotif(e)
    bar(0.12f, 0.09f, 0.36f, 0.055f, e.text.copy(alpha = 0.86f))
    bar(0.12f, 0.18f, 0.52f, 0.032f, e.text.copy(alpha = 0.36f))
    drawPreviewCard(e)
    // Bilah navigasi mini: jalur kartu + sumur gelap + label aksen (gema segmented control app).
    bar(0.18f, 0.83f, 0.64f, 0.09f, e.card)
    bar(0.20f, 0.845f, 0.20f, 0.06f, e.base)
    bar(0.24f, 0.867f, 0.12f, 0.016f, e.accent)
}

private fun DrawScope.drawPreviewCard(e: ThemeGalleryEntry) {
    val w = size.width
    val h = size.height
    val topLeft = Offset(w * 0.10f, h * 0.32f)
    val cardSize = Size(w * 0.80f, h * 0.41f)
    val corner = CornerRadius(w * e.cornerFraction)
    when (e.surface) {
        PreviewSurface.SOFT -> {
            val d = w * 0.022f
            drawRoundRect(Color.White.copy(alpha = 0.07f), Offset(topLeft.x - d, topLeft.y - d), cardSize, corner)
            drawRoundRect(Color.Black.copy(alpha = 0.55f), Offset(topLeft.x + d, topLeft.y + d), cardSize, corner)
            drawRoundRect(e.card, topLeft, cardSize, corner)
        }
        PreviewSurface.GLASS -> {
            drawRoundRect(e.card.copy(alpha = 0.62f), topLeft, cardSize, corner)
            drawRoundRect(Color.White.copy(alpha = 0.06f), topLeft, cardSize, corner)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.04f)),
                    start = topLeft,
                    end = Offset(topLeft.x + cardSize.width, topLeft.y + cardSize.height)
                ),
                topLeft = topLeft,
                size = cardSize,
                cornerRadius = corner,
                style = Stroke(w * 0.012f)
            )
        }
        PreviewSurface.FLAT -> drawRoundRect(e.card, topLeft, cardSize, corner)
    }
    if (e.motif != PreviewMotif.NONE) {
        // Tepi atas beraksen (rim) khas gaya berornamen.
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(e.accent.copy(alpha = 0.55f), Color.Transparent),
                startY = topLeft.y,
                endY = topLeft.y + cardSize.height * 0.6f
            ),
            topLeft = topLeft,
            size = cardSize,
            cornerRadius = corner,
            style = Stroke(w * 0.010f)
        )
    }
    bar(0.16f, 0.385f, 0.46f, 0.034f, e.text.copy(alpha = 0.82f))
    bar(0.16f, 0.455f, 0.32f, 0.026f, e.text.copy(alpha = 0.34f))
    bar(0.16f, 0.60f, 0.30f, 0.065f, e.accent)
    drawCircle(e.accent2, radius = w * 0.034f, center = Offset(w * 0.64f, h * 0.6325f))
}

private fun DrawScope.drawMotif(e: ThemeGalleryEntry) {
    val w = size.width
    val h = size.height
    when (e.motif) {
        PreviewMotif.NONE -> Unit
        PreviewMotif.STARS -> {
            for (i in STAR_POINTS.indices step 3) {
                drawCircle(
                    e.text.copy(alpha = STAR_POINTS[i + 2]),
                    radius = w * 0.011f,
                    center = Offset(w * STAR_POINTS[i], h * STAR_POINTS[i + 1])
                )
            }
            val planet = Offset(w * 0.80f, h * 0.17f)
            drawCircle(e.accent.copy(alpha = 0.30f), radius = w * 0.075f, center = planet)
            drawCircle(e.accent2.copy(alpha = 0.70f), radius = w * 0.075f, center = planet, style = Stroke(w * 0.008f))
        }
        PreviewMotif.PINES -> {
            drawCircle(e.accent2.copy(alpha = 0.42f), radius = w * 0.06f, center = Offset(w * 0.82f, h * 0.15f))
            val pines = Path().apply {
                pine(w * 0.07f, h, w * 0.10f, h * 0.30f)
                pine(w * 0.19f, h, w * 0.08f, h * 0.20f)
                pine(w * 0.93f, h, w * 0.10f, h * 0.28f)
                pine(w * 0.81f, h, w * 0.07f, h * 0.18f)
            }
            drawPath(pines, e.accent.copy(alpha = 0.26f))
        }
        PreviewMotif.DUNES -> {
            drawCircle(e.accent.copy(alpha = 0.50f), radius = w * 0.055f, center = Offset(w * 0.80f, h * 0.15f))
            val far = Path().apply {
                moveTo(0f, h * 0.86f)
                quadraticTo(w * 0.30f, h * 0.74f, w * 0.60f, h * 0.88f)
                quadraticTo(w * 0.82f, h * 0.96f, w, h * 0.84f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(far, e.accent.copy(alpha = 0.16f))
            val near = Path().apply {
                moveTo(0f, h * 0.94f)
                quadraticTo(w * 0.40f, h * 0.84f, w * 0.74f, h * 0.96f)
                quadraticTo(w * 0.90f, h * 1.00f, w, h * 0.92f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(near, e.accent2.copy(alpha = 0.12f))
        }
        PreviewMotif.FROST -> {
            for (i in 0..2) {
                val x = w * (0.52f + 0.16f * i)
                drawLine(e.accent2.copy(alpha = 0.30f), Offset(x, 0f), Offset(x + w * 0.34f, h * 0.30f), strokeWidth = w * 0.006f)
            }
            val spark = Offset(w * 0.82f, h * 0.15f)
            val arm = w * 0.07f
            drawLine(e.accent2.copy(alpha = 0.85f), Offset(spark.x - arm, spark.y), Offset(spark.x + arm, spark.y), strokeWidth = w * 0.008f, cap = StrokeCap.Round)
            drawLine(e.accent2.copy(alpha = 0.85f), Offset(spark.x, spark.y - arm), Offset(spark.x, spark.y + arm), strokeWidth = w * 0.008f, cap = StrokeCap.Round)
        }
        PreviewMotif.PETALS -> {
            val branch = Path().apply {
                moveTo(w, h * 0.10f)
                quadraticTo(w * 0.80f, h * 0.12f, w * 0.60f, h * 0.24f)
            }
            drawPath(branch, e.text.copy(alpha = 0.22f), style = Stroke(w * 0.012f, cap = StrokeCap.Round))
            for (i in PETAL_POINTS.indices step 3) {
                drawCircle(
                    e.accent.copy(alpha = 0.75f),
                    radius = w * PETAL_POINTS[i + 2],
                    center = Offset(w * PETAL_POINTS[i], h * PETAL_POINTS[i + 1])
                )
            }
        }
    }
}

/** Segitiga pinus: alas di [baseY] selebar 2 x [halfWidth], puncak setinggi [treeHeight] di atas alas. */
private fun Path.pine(centerX: Float, baseY: Float, halfWidth: Float, treeHeight: Float) {
    moveTo(centerX - halfWidth, baseY)
    lineTo(centerX, baseY - treeHeight)
    lineTo(centerX + halfWidth, baseY)
    close()
}
