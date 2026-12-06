package com.elprompter.promptvault.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
 * [Batch 1.0.120] Pemilih gaya tema, versi TENANG. Batch 1.0.118 memuat kartu "Sedang aktif" + grid miniatur penuh (garis judul, kartu,
 * tombol, bilah navigasi, motif bintang/pinus/bukit/embun/kelopak, cahaya, bayangan) + 3 teks pengantar; user menilai "terlalu ramai
 * dan membingungkan" (screenshot HP, 2026-12-06). Kini hanya: judul + satu kalimat + grid 3x3 pratinjau SEDERHANA.
 *
 * Yang dibuang: kartu "Sedang aktif" (menduplikasi tile terpilih), label "Semua gaya", tagline 9 gaya, motif, cahaya/bayangan tile,
 * bilah navigasi mini, patch label berwarna per gaya. Yang tersisa per tile: latar gaya, satu kartu, satu garis teks, satu tombol
 * aksen, satu titik aksen kedua (+ ciri permukaan Glass/Neumorphism dan kelengkungan sudut). Pembeda terpilih: cincin `primary` + centang
 * (tanpa animasi lencana); nama gaya berada DI LUAR tile, memakai warna teks gaya AKTIF supaya kontras sama dengan teks lain di layar.
 *
 * Perilaku TIDAK berubah dari versi saklar: tepat satu gaya aktif; mengetuk gaya yang sedang aktif tidak berbuat apa-apa (tidak pernah
 * ada kondisi "0 gaya"); pemilihan berlaku langsung ke seluruh app lewat `onSelect`. Tile tanpa `TactileSurface` (tanpa bake kedalaman
 * per kartu) dan tanpa blur/shader/bitmap.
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
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(GRID_ROW_GAP)) {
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

/**
 * Satu tile: pratinjau (berbingkai tipis; cincin `primary` + centang bila terpilih) dan nama gaya di bawahnya. Nama selalu 2 baris
 * (kosong di baris kedua bila pendek) supaya tinggi baris grid seragam; nama satu kata panjang ("Glassmorphism") tidak terpotong
 * di lebar ~100dp pada ukuran font normal.
 */
@Composable
private fun ThemeTile(
    entry: ThemeGalleryEntry,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val ring by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.onSurface.copy(alpha = 0.14f),
        animationSpec = tween(RING_MS),
        label = "themeTileRing"
    )
    Column(
        modifier = modifier
            .pressScale(interaction)
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(PREVIEW_ASPECT)
                .clip(PREVIEW_SHAPE)
                .border(2.dp, ring, PREVIEW_SHAPE)
        ) {
            ThemePreviewArt(entry = entry, modifier = Modifier.fillMaxSize())
            if (selected) {
                Box(modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)) {
                    SelectedBadge(fill = colors.primary, mark = colors.onPrimary)
                }
            }
        }
        Text(
            stringResource(entry.nameRes),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) colors.primary else colors.onBackground,
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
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

internal enum class PreviewSurface { FLAT, GLASS, SOFT }

/**
 * Isi satu tile galeri. `base` = latar pratinjau, `card` = kartu di dalamnya, `text` = garis teks di atas kartu,
 * `accent`/`accent2` = tombol dan titik aksen gaya itu. Semua diambil dari konstanta palet asli gaya (bukan salinan heksa).
 */
@Immutable
internal class ThemeGalleryEntry(
    val option: ThemeStyleOption,
    @StringRes val nameRes: Int,
    val base: Color,
    val card: Color,
    val text: Color,
    val accent: Color,
    val accent2: Color,
    val surface: PreviewSurface,
    val cornerFraction: Float = 0.14f
)

internal val THEME_GALLERY: List<ThemeGalleryEntry> = listOf(
    ThemeGalleryEntry(
        ThemeStyleOption.GLASSMORPHISM, R.string.theme_toggle_glassmorphism,
        base = AppBackground, card = SurfaceContainer, text = TextPrimary, accent = GlassIce, accent2 = GlassFrost,
        surface = PreviewSurface.GLASS
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.NEUMORPHISM, R.string.theme_toggle_neumorphism,
        base = AppBackground, card = SurfaceContainer, text = TextPrimary, accent = NeoTeal, accent2 = NeoAmber,
        surface = PreviewSurface.SOFT, cornerFraction = 0.16f
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.MATERIAL3, R.string.theme_toggle_material3,
        base = AppBackground, card = SurfaceContainer, text = TextPrimary, accent = Primary, accent2 = Secondary,
        surface = PreviewSurface.FLAT, cornerFraction = 0.12f
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.CUPERTINO, R.string.theme_toggle_cupertino,
        base = AppBackground, card = SurfaceContainer, text = TextPrimary, accent = CupertinoBlue, accent2 = CupertinoTeal,
        surface = PreviewSurface.FLAT, cornerFraction = 0.20f
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.COSMIC_ORANGE, R.string.theme_toggle_cosmic_orange,
        base = CosmicBase, card = CosmicSurfaceContainer, text = CosmicTextPrimary, accent = CosmicOrange, accent2 = CosmicNebula,
        surface = PreviewSurface.FLAT
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.MIDNIGHT_FOREST, R.string.theme_toggle_midnight_forest,
        base = ForestBase, card = ForestSurfaceContainer, text = ForestTextPrimary, accent = ForestEmerald, accent2 = ForestUltramarine,
        surface = PreviewSurface.FLAT
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.DESERT_TITANIUM, R.string.theme_toggle_desert_titanium,
        base = DesertBase, card = DesertSurfaceContainer, text = DesertTextPrimary, accent = DesertChampagne, accent2 = DesertOasis,
        surface = PreviewSurface.FLAT
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.BURGUNDY_FROST, R.string.theme_toggle_burgundy_frost,
        base = BurgundyBase, card = BurgundySurfaceContainer, text = BurgundyTextPrimary, accent = BurgundyClaret, accent2 = BurgundyIce,
        surface = PreviewSurface.FLAT
    ),
    ThemeGalleryEntry(
        ThemeStyleOption.SAKURA_MIDNIGHT, R.string.theme_toggle_sakura_midnight,
        base = SakuraBase, card = SakuraSurfaceContainer, text = SakuraTextPrimary, accent = SakuraBlossom, accent2 = SakuraWisteria,
        surface = PreviewSurface.FLAT
    )
)

// ---------------------------------------------------------------------------------------------------------------------
// Gambar pratinjau (koordinat relatif: x terhadap lebar, y terhadap tinggi)
// ---------------------------------------------------------------------------------------------------------------------

private val GRID_GAP = 12.dp
private val GRID_ROW_GAP = 14.dp
private val PREVIEW_SHAPE = RoundedCornerShape(16.dp)
private const val PREVIEW_ASPECT = 1.15f
private const val RING_MS = 200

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
    val topLeft = Offset(w * 0.12f, h * 0.20f)
    val cardSize = Size(w * 0.76f, h * 0.60f)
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
        PreviewSurface.FLAT -> {
            drawRoundRect(e.card, topLeft, cardSize, corner)
            // Garis tepi tipis supaya kartu (kontras ~1,1:1 terhadap latar) tetap terbaca bentuknya.
            drawRoundRect(e.text.copy(alpha = 0.14f), topLeft, cardSize, corner, style = Stroke(w * 0.012f))
        }
    }
    bar(0.22f, 0.32f, 0.40f, 0.06f, e.text.copy(alpha = 0.85f))
    bar(0.22f, 0.52f, 0.30f, 0.12f, e.accent)
    drawCircle(e.accent2, radius = w * 0.05f, center = Offset(w * 0.68f, h * 0.58f))
}
