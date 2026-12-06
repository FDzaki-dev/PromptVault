package com.elprompter.promptvault.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.elprompter.promptvault.ui.theme.DepthSize
import com.elprompter.promptvault.ui.theme.DepthSpec
import com.elprompter.promptvault.ui.theme.LocalDepthSpec
import com.elprompter.promptvault.ui.theme.depthRaised
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Navbar/tab segmen dengan "lensa" yang mengikuti telunjuk secara langsung. Batch 1.0.112: DIJIPLAK ULANG dari video contoh user
 * (bar pil datar + lensa sumur gelap + ikon di atas label), setelah desain kedalaman 1.0.104-1.0.107 dinilai kurang memuaskan.
 *
 * Perilaku (diukur frame demi frame dari video contoh):
 * - Sentuh di mana saja pada bar: seluruh bar membesar seragam sekitar 4,3 persen dengan pegas cepat (sekitar 0,1 detik), lepas = kembali.
 * - Lensa TIDAK mengikuti jari secara kontinu: ia pindah per tab ke tab yang sedang berada di bawah jari, dengan pegas cepat nyaris tanpa
 *   pantulan (sekitar 0,25 detik untuk satu tab) dan lebarnya meregang menurut kecepatan (puncak sekitar 24 persen di tengah lompatan).
 * - Pindah tab terjadi SAAT jari menyeret (real-time): begitu jari melewati batas tab, [onSelect] dipanggil seketika bila
 *   [SELECT_WHILE_DRAGGING] true (false = baru dipilih saat jari dilepas). Ketukan di tab lain = lensa pindah saat sentuh, tab dipilih saat lepas.
 * - Warna aksen (ikon + label) HANYA tampak di dalam lensa (salinan beraksen dipotong ke area lensa); tab lama tidak mempertahankan aksen
 *   begitu lensa meninggalkannya, dan huruf yang separuh tertutup lensa separuh beraksen.
 *
 * Tampilan: bar = pil penuh, permukaan DATAR (bukan gradien/bevel) dengan garis tepi tipis 1dp dan bayangan jatuh di bawahnya (bake
 * `depthRaised` SMALL, spesifikasi [flatBar]); lensa = sumur cekung dengan profil bayangan dalam yang DIUKUR dari video contoh ([lensWell]; Batch 1.0.114: 1.0.112 salah memakai pil hitam datar, 1.0.113 salah memakai `deepWell` buatan Claude), ikon di atas label bila [icons] diberikan.
 * Ukuran lensa = sel dikurangi [LENS_SIDE_INSET] kiri-kanan dan [LENS_VERTICAL_INSET] atas-bawah (terukur dari video).
 *
 * Mode gulir: bila label terpanjang + [EQUAL_MIN_SIDE_PADDING] x 2 tidak muat di bagian sama-rata (diukur dengan teks nyata), tab memakai
 * lebar alami di `horizontalScroll` dan tab terpilih digulirkan ke area terlihat (perilaku Batch 1.0.103). Di mode ini geseran jari
 * TETAP menggulir bar (tidak menyeret lensa); ketukan tetap memindahkan lensa. Pada layar normal mode sama-rata dipakai.
 *
 * [icons] opsional: bila ukurannya sama dengan [options], tiap tab menampilkan ikon di atas label (gaya contoh); selain itu hanya label.
 * Semantics TalkBack: `Role.Tab` + `selected` + aksi klik per tab, `selectableGroup` di grup. Tinggi total bar tetap 54dp seperti sebelumnya.
 * Perilaku di HP BELUM terverifikasi.
 */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    icons: List<ImageVector>? = null
) {
    val colors = MaterialTheme.colorScheme
    // Indeks di luar rentang diklem supaya selalu ada satu tab terpilih selama `options` tidak kosong (hardening audit P2 UI-18).
    val effectiveIndex = if (options.isEmpty()) -1 else selectedIndex.coerceIn(0, options.lastIndex)
    val tabIcons = icons?.takeIf { it.size == options.size }
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = if (tabIcons != null) {
        MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
    } else {
        MaterialTheme.typography.titleSmall
    }
    // Lebar label terpanjang (px) dari pengukuran nyata; dihitung ulang hanya bila opsi/gaya/kerapatan berubah.
    val longestLabelPx = remember(options, labelStyle, density, textMeasurer) {
        options.maxOfOrNull { label ->
            textMeasurer.measure(text = label, style = labelStyle, softWrap = false, maxLines = 1).size.width
        } ?: 0
    }
    val baseSpec = LocalDepthSpec.current
    val barSpec = remember(baseSpec) { baseSpec.flatBar() }
    val barShape = remember { RoundedCornerShape(percent = BAR_CORNER_PERCENT) }
    val barRim = colors.onSurface.copy(alpha = BAR_RIM_ALPHA)
    val scope = rememberCoroutineScope()
    val state = remember(options.size) { LensState(options.size, scope) }
    val selectedState = rememberUpdatedState(effectiveIndex)
    val onSelectState = rememberUpdatedState(onSelect)
    val readSelected: () -> Int = remember { { selectedState.value } }
    val dispatchSelect: (Int) -> Unit = remember { { index: Int -> onSelectState.value(index) } }
    // Lensa menuju tab terpilih bila tidak sedang disentuh: pertama kali tata letak siap (tanpa animasi), saat pilihan berubah dari luar,
    // dan saat tata letak berubah (rotasi, ukuran font).
    LaunchedEffect(state, effectiveIndex, state.layoutStamp) {
        if (effectiveIndex >= 0 && state.layoutStamp > 0 && !state.pressed) state.settle(effectiveIndex)
    }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val trackPaddingPx = with(density) { TRACK_PADDING.toPx() }
        val trackInnerPx = constraints.maxWidth - with(density) { (TRACK_PADDING * 2).roundToPx() }
        val gapPx = with(density) { CELL_GAP.roundToPx() }
        val equalSharePx = if (options.isEmpty()) 0 else (trackInnerPx - gapPx * (options.size - 1)) / options.size
        val minRoomPx = with(density) { (EQUAL_MIN_SIDE_PADDING * 2).roundToPx() }
        val fitsEqually = !constraints.hasBoundedWidth || longestLabelPx + minRoomPx <= equalSharePx
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val p = state.press.value
                    scaleX = 1f + BAR_PRESS_SCALE_X * p
                    scaleY = 1f + BAR_PRESS_SCALE_Y * p
                }
                .depthRaised(barSpec, barShape, DepthSize.SMALL),
            shape = barShape,
            color = Color.Transparent,
            contentColor = colors.onSurface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = BorderStroke(BAR_RIM_WIDTH, barRim)
        ) {
            if (fitsEqually) {
                TabLens(
                    options = options,
                    icons = tabIcons,
                    labelStyle = labelStyle,
                    selectedIndex = effectiveIndex,
                    scrollable = false,
                    minContentWidthPx = trackInnerPx,
                    state = state,
                    onSelect = dispatchSelect,
                    modifier = Modifier
                        .fillMaxWidth()
                        .lensGestures(state, dragEnabled = true, insetPx = trackPaddingPx, selectedIndex = readSelected, onSelect = dispatchSelect)
                        .padding(TRACK_PADDING)
                        .selectableGroup()
                )
            } else {
                // `fillMaxWidth()` SEBELUM `horizontalScroll`: batas bawah lebar = lebar track diteruskan ke isi, jadi sisa ruang hanya dibagi
                // bila total lebar tab lebih kecil dari track; bila lebih lebar, isi menggulir.
                Box(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    TabLens(
                        options = options,
                        icons = tabIcons,
                        labelStyle = labelStyle,
                        selectedIndex = effectiveIndex,
                        scrollable = true,
                        minContentWidthPx = trackInnerPx,
                        state = state,
                        onSelect = dispatchSelect,
                        modifier = Modifier
                            .lensGestures(state, dragEnabled = false, insetPx = trackPaddingPx, selectedIndex = readSelected, onSelect = dispatchSelect)
                            .padding(TRACK_PADDING)
                            .selectableGroup()
                    )
                }
            }
        }
    }
}

/**
 * Tata letak satu kesatuan: urutan anak = [options].size sel (hanya ikon + label biasa, tanpa latar sendiri), 1 lensa (sumur cekung), lalu [options].size salinan beraksen.
 * Urutan penempatan = urutan gambar, jadi lensa menutupi sel di bawahnya dan salinan beraksen (dipotong ke lensa) ada di atas lensa.
 * Posisi tiap sel dihitung di sini dan diumumkan ke [state] (dibaca fase gambar), bukan diukur ulang dari luar.
 */
@Composable
private fun TabLens(
    options: List<String>,
    icons: List<ImageVector>?,
    labelStyle: TextStyle,
    selectedIndex: Int,
    scrollable: Boolean,
    minContentWidthPx: Int,
    state: LensState,
    onSelect: (Int) -> Unit,
    modifier: Modifier
) {
    val colors = MaterialTheme.colorScheme
    val baseSpec = LocalDepthSpec.current
    // Isi sumur = badan bar datar digelapkan ke warna bayangan tema (video contoh: isi sumur sekitar 38 persen terang bar, BUKAN hitam pekat).
    val lensFill = remember(baseSpec) { lerpColor(baseSpec.flatBar().bodyHi, baseSpec.shadow, WELL_FILL_DARKEN) }
    Layout(
        modifier = modifier,
        content = {
            options.forEachIndexed { index, label ->
                val isSelected = index == selectedIndex
                val bringIntoView = remember { BringIntoViewRequester() }
                // Hanya di mode gulir; di mode sama-rata tidak ada yang perlu digulirkan.
                LaunchedEffect(isSelected, scrollable) {
                    if (scrollable && isSelected) bringIntoView.bringIntoView()
                }
                Box(
                    modifier = Modifier
                        .bringIntoViewRequester(bringIntoView)
                        .semantics(mergeDescendants = true) {
                            role = Role.Tab
                            this.selected = isSelected
                            onClick {
                                onSelect(index)
                                true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    TabFace(label, icons?.get(index), colors.onSurface, labelStyle, scrollable)
                }
            }
            Box(modifier = Modifier.lensWell(fill = lensFill, shade = baseSpec.shadow, lift = baseSpec.highlight))
            options.forEachIndexed { index, label ->
                Box(
                    modifier = Modifier.clearAndSetSemantics { }.accentClip(state, index),
                    contentAlignment = Alignment.Center
                ) {
                    TabFace(label, icons?.get(index), colors.primary, labelStyle, scrollable)
                }
            }
        }
    ) { measurables, constraints ->
        val count = options.size
        if (count == 0 || measurables.size < 2 * count + 1) {
            return@Layout layout(0, 0) { }
        }
        val gap = CELL_GAP.roundToPx()
        val equal = !scrollable && constraints.hasBoundedWidth
        val cells = ArrayList<Placeable>(count)
        if (equal) {
            val widths = tabEqualWidths(constraints.maxWidth, gap, count)
            for (i in 0 until count) cells.add(measurables[i].measure(Constraints.fixedWidth(widths[i])))
        } else {
            for (i in 0 until count) cells.add(measurables[i].measure(Constraints()))
        }
        val cellWidths = IntArray(count) { cells[it].width }
        val layoutWidth = if (equal) constraints.maxWidth else maxOf(cellWidths.sum() + gap * (count - 1), minContentWidthPx)
        val lefts = tabCellLefts(cellWidths, gap, layoutWidth)
        val height = cells.maxOf { it.height }
        val sideInset = LENS_SIDE_INSET.roundToPx()
        val verticalInset = LENS_VERTICAL_INSET.roundToPx()
        val lens = measurables[count].measure(
            Constraints.fixed((cellWidths.max() - 2 * sideInset).coerceAtLeast(0), (height - 2 * verticalInset).coerceAtLeast(0))
        )
        val accents = ArrayList<Placeable>(count)
        for (i in 0 until count) accents.add(measurables[count + 1 + i].measure(Constraints.fixed(cellWidths[i], height)))
        state.commit(lefts, cellWidths, sideInset.toFloat())
        layout(layoutWidth, height) {
            for (i in 0 until count) cells[i].place(lefts[i], 0)
            lens.placeWithLayer(0, verticalInset) {
                val baseWidth = lens.width.toFloat()
                translationX = state.center.value - baseWidth / 2f
                scaleX = if (baseWidth > 0f) state.lensWidth(density) / baseWidth else 1f
                alpha = if (state.ready) 1f else 0f
            }
            for (i in 0 until count) accents[i].place(lefts[i], 0)
        }
    }
}

/** Isi satu tab: ikon di atas label (bila [icon] ada) atau hanya label. Dipakai untuk sel biasa dan salinan beraksen supaya ukurannya identik. */
@Composable
private fun TabFace(label: String, icon: ImageVector?, color: Color, style: TextStyle, scrollable: Boolean) {
    Column(
        modifier = Modifier.padding(
            horizontal = if (scrollable) SCROLL_SIDE_PADDING else 0.dp,
            vertical = if (icon != null) FACE_VERTICAL_PADDING else CELL_VERTICAL_PADDING
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(ICON_SIZE))
            Spacer(modifier = Modifier.height(ICON_LABEL_GAP))
        }
        Text(label, color = color, style = style, maxLines = 1)
    }
}

/**
 * Keadaan lensa (utas utama saja). [center] = pusat lensa di koordinat isi (px), [press] = progres sentuh 0..1 (membesarkan bar).
 * Posisi/lebar sel disimpan sebagai state supaya fase gambar/layer ikut ter-update saat tata letak berubah, tanpa rekomposisi per frame.
 */
@Stable
private class LensState(val count: Int, private val scope: CoroutineScope) {
    val center = Animatable(0f)
    val press = Animatable(0f)

    /** Lensa baru tampak setelah posisi tab pertama kali diketahui. */
    var ready by mutableStateOf(false)

    /** Naik tiap kali posisi/lebar sel berubah (kunci efek penyelaras lensa). */
    var layoutStamp by mutableIntStateOf(0)
        private set

    /** True selama jari menyentuh bar; efek penyelaras tidak boleh menggerakkan lensa saat ini. */
    var pressed = false
        private set

    /** Tab tempat lensa berada atau sedang menuju; [NO_INDEX] sebelum siap. */
    var lensIndex = NO_INDEX
        private set

    /** Jarak kiri-kanan lensa terhadap sel (px), diumumkan tata letak. */
    var sideInsetPx = 0f
        private set

    private val lefts: List<MutableFloatState> = List(count) { mutableFloatStateOf(0f) }
    private val widths: List<MutableFloatState> = List(count) { mutableFloatStateOf(0f) }
    private val seenLefts = IntArray(count) { -1 }
    private val seenWidths = IntArray(count) { -1 }
    private var stamp = 0

    fun leftOf(index: Int): Float = lefts[index].floatValue

    fun centerOf(index: Int): Float = lefts[index].floatValue + widths[index].floatValue / 2f

    /** Menyimpan hasil ukur; menulis state hanya bila ada yang berubah (hindari pengukuran ulang berulang). */
    fun commit(newLefts: IntArray, newWidths: IntArray, newSideInsetPx: Float) {
        sideInsetPx = newSideInsetPx
        var changed = false
        for (i in 0 until count) {
            if (seenLefts[i] != newLefts[i] || seenWidths[i] != newWidths[i]) {
                seenLefts[i] = newLefts[i]
                seenWidths[i] = newWidths[i]
                lefts[i].floatValue = newLefts[i].toFloat()
                widths[i].floatValue = newWidths[i].toFloat()
                changed = true
            }
        }
        if (changed) {
            stamp += 1
            layoutStamp = stamp
        }
    }

    /** Lebar sel di bawah pusat [cx]: diinterpolasi antar-pusat supaya lensa melebar/menyempit mulus di antara tab berlebar beda. */
    fun widthAt(cx: Float): Float {
        if (count == 0) return 0f
        if (cx <= centerOf(0)) return widths[0].floatValue
        for (i in 0 until count - 1) {
            val c0 = centerOf(i)
            val c1 = centerOf(i + 1)
            if (cx <= c1) {
                val t = if (c1 > c0) (cx - c0) / (c1 - c0) else 0f
                return lerp(widths[i].floatValue, widths[i + 1].floatValue, t)
            }
        }
        return widths[count - 1].floatValue
    }

    /** Lebar lensa tergambar (px): lebar sel di pusatnya dikurangi jarak kiri-kanan, dikali regangan menurut kecepatan. */
    fun lensWidth(density: Float): Float {
        val speedDp = abs(center.velocity) / density
        val base = (widthAt(center.value) - 2f * sideInsetPx).coerceAtLeast(0f)
        return base * (1f + tabStretchFraction(speedDp))
    }

    fun nearestIndex(x: Float): Int {
        var best = 0
        var bestDistance = Float.MAX_VALUE
        for (i in 0 until count) {
            val distance = abs(centerOf(i) - x)
            if (distance < bestDistance) {
                bestDistance = distance
                best = i
            }
        }
        return best
    }

    /** Lensa ke tab [index]; pertama kali tanpa animasi. */
    suspend fun settle(index: Int) {
        if (index !in 0 until count) return
        lensIndex = index
        val target = centerOf(index)
        if (ready) {
            center.animateTo(target, LENS_SPEC)
        } else {
            center.snapTo(target)
            ready = true
        }
    }

    /** Lensa melompat (pegas) ke tab [index] bila berbeda dari yang sekarang; true bila berpindah. */
    fun moveTo(index: Int): Boolean {
        if (!ready || index !in 0 until count || index == lensIndex) return false
        lensIndex = index
        scope.launch { center.animateTo(centerOf(index), LENS_SPEC) }
        return true
    }

    fun beginPress(index: Int) {
        pressed = true
        scope.launch { press.animateTo(1f, PRESS_SPEC) }
        moveTo(index)
    }

    fun endPress(index: Int) {
        pressed = false
        scope.launch { press.animateTo(0f, RELEASE_SPEC) }
        scope.launch { settle(index) }
    }
}

/**
 * Salinan beraksen (ikon + label): hanya digambar di dalam area lensa (dipotong); tab yang ditinggalkan lensa kembali netral.
 * Koordinat potong = area lensa dikurangi posisi kiri sel ini.
 */
private fun Modifier.accentClip(state: LensState, index: Int): Modifier = this.drawWithContent {
    if (state.ready) {
        val half = state.lensWidth(density) / 2f
        val mid = state.center.value - state.leftOf(index)
        val clipLeft = mid - half
        val clipRight = mid + half
        if (clipRight > 0f && clipLeft < size.width) {
            clipRect(left = clipLeft, top = 0f, right = clipRight, bottom = size.height) {
                this@drawWithContent.drawContent()
            }
        }
    }
}

/**
 * Lensa: sumur cekung ala video contoh + efek 3D (Batch 1.0.115). Dasar (profil terukur dari video): isi [fill] datar + bayangan dalam [shade] di atas dan
 * kiri, tepi bawah tipis gelap, sisi kanan sedikit terangkat ([lift]). Tambahan 3D: (1) dinding dalam melengkung mengikuti kontur pil (bayangan tebal di
 * atas memudar ke bawah, ikut membulat di kedua ujung); (2) kilau tipis di tepi dalam bawah; (3) bibir terang di LUAR bawah sumur dan bayangan di LUAR atas
 * (bevel cekung: cahaya dari kiri-atas); semua dipotong ke bentuk pil kecuali bibir luar. Digambar sekali (ukuran lensa tetap), lalu digeser/diskalakan
 * lewat layer grafis.
 */
private fun Modifier.lensWell(fill: Color, shade: Color, lift: Color): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val radius = h / 2f
    val lip = WELL_LIP_WIDTH.toPx()
    val wall = h * WELL_WALL_WIDTH
    val outline = Path().apply { addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(radius, radius))) }
    val rightLift = Brush.horizontalGradient(
        0f to lift.copy(alpha = 0f),
        1f to lift.copy(alpha = WELL_RIGHT_LIFT_ALPHA),
        startX = 0f,
        endX = w
    )
    val topAndBottom = Brush.verticalGradient(
        0f to shade.copy(alpha = WELL_TOP_ALPHA),
        WELL_TOP_PLATEAU to shade.copy(alpha = WELL_TOP_PLATEAU_ALPHA),
        WELL_TOP_END to shade.copy(alpha = 0f),
        1f - WELL_BOTTOM_SPAN to shade.copy(alpha = 0f),
        1f to shade.copy(alpha = WELL_BOTTOM_ALPHA),
        startY = 0f,
        endY = h
    )
    val leftWall = Brush.horizontalGradient(
        0f to shade.copy(alpha = WELL_LEFT_ALPHA),
        (h * WELL_LEFT_PLATEAU / w).coerceIn(0.001f, 0.5f) to shade.copy(alpha = WELL_LEFT_ALPHA),
        (h * WELL_LEFT_END / w).coerceIn(0.002f, 0.6f) to shade.copy(alpha = 0f),
        startX = 0f,
        endX = w
    )
    val curvedWall = Brush.verticalGradient(
        0f to shade.copy(alpha = WELL_WALL_TOP_ALPHA),
        WELL_WALL_MID to shade.copy(alpha = WELL_WALL_MID_ALPHA),
        1f to shade.copy(alpha = 0f),
        startY = 0f,
        endY = h
    )
    val innerLip = Brush.verticalGradient(
        0f to lift.copy(alpha = 0f),
        WELL_INNER_LIP_START to lift.copy(alpha = 0f),
        1f to lift.copy(alpha = WELL_INNER_LIP_ALPHA),
        startY = 0f,
        endY = h
    )
    val outerLip = Brush.verticalGradient(
        0f to lift.copy(alpha = 0f),
        WELL_OUTER_LIP_START to lift.copy(alpha = 0f),
        1f to lift.copy(alpha = WELL_OUTER_LIP_ALPHA),
        startY = 0f,
        endY = h + lip
    )
    val outerShade = Brush.verticalGradient(
        0f to shade.copy(alpha = WELL_OUTER_SHADE_ALPHA),
        WELL_OUTER_SHADE_END to shade.copy(alpha = 0f),
        startY = -lip,
        endY = h
    )
    onDrawBehind {
        // Bibir luar dulu (di bawah isi): cincin selebar [lip] tepat di luar tepi sumur.
        val outerTopLeft = Offset(-lip / 2f, -lip / 2f)
        val outerSize = Size(w + lip, h + lip)
        val outerCorner = CornerRadius(radius + lip / 2f)
        drawRoundRect(brush = outerLip, topLeft = outerTopLeft, size = outerSize, cornerRadius = outerCorner, style = Stroke(width = lip))
        drawRoundRect(brush = outerShade, topLeft = outerTopLeft, size = outerSize, cornerRadius = outerCorner, style = Stroke(width = lip))
        drawRoundRect(color = fill, cornerRadius = CornerRadius(radius, radius))
        clipPath(outline) {
            drawRect(brush = rightLift)
            drawRect(brush = topAndBottom)
            drawRect(brush = leftWall)
            // Dinding dalam melengkung: cincin selebar 2 x [wall] berpusat di tepi, separuh luarnya terpotong.
            drawRoundRect(brush = curvedWall, size = Size(w, h), cornerRadius = CornerRadius(radius, radius), style = Stroke(width = 2f * wall))
        }
        drawRoundRect(
            brush = innerLip,
            topLeft = Offset(lip / 2f, lip / 2f),
            size = Size((w - lip).coerceAtLeast(1f), (h - lip).coerceAtLeast(1f)),
            cornerRadius = CornerRadius((radius - lip / 2f).coerceAtLeast(0f)),
            style = Stroke(width = lip)
        )
    }
}

/**
 * Gestur bar. Dibaca di pass Main tanpa mengonsumsi apa pun. [dragEnabled] = true: lensa melompat ke tab di bawah jari dan, bila jari
 * menyeret melewati touchSlop, tab itu langsung dipilih ([SELECT_WHILE_DRAGGING]); saat lepas tab di bawah jari dipilih bila belum.
 * false (mode gulir): hanya ketukan; geseran melewati touchSlop atau yang sudah dikonsumsi penggulir membatalkan sentuhan.
 * [insetPx] = padding track (koordinat sentuh dihitung dari tepi luar, koordinat sel dari tepi dalam).
 */
private fun Modifier.lensGestures(
    state: LensState,
    dragEnabled: Boolean,
    insetPx: Float,
    selectedIndex: () -> Int,
    onSelect: (Int) -> Unit
): Modifier = this.pointerInput(state, dragEnabled, insetPx) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val slop = viewConfiguration.touchSlop
        var lastX = down.position.x - insetPx
        state.beginPress(if (dragEnabled) state.nearestIndex(lastX) else selectedIndex())
        var dragged = false
        var released = false
        try {
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                    lastX = change.position.x - insetPx
                    released = true
                    break
                }
                if (dragEnabled) {
                    if (change.positionChanged()) {
                        lastX = change.position.x - insetPx
                        if (!dragged && (change.position - down.position).getDistance() > slop) dragged = true
                        val index = state.nearestIndex(lastX)
                        if (state.moveTo(index) && dragged && SELECT_WHILE_DRAGGING && index != selectedIndex()) onSelect(index)
                    }
                } else if (change.isConsumed || (change.position - down.position).getDistance() > slop) {
                    break
                }
            }
        } finally {
            val target = if (released) state.nearestIndex(lastX) else selectedIndex()
            state.endPress(target)
            if (released && target != selectedIndex()) onSelect(target)
        }
    }
}

/**
 * Lebar tiap sel pada mode sama-rata: ruang [available] dikurangi celah antar-sel dibagi [count]; sisa piksel dibagikan satu-satu ke sel
 * paling kiri sehingga jumlah lebar + celah persis [available]. Tidak pernah negatif.
 */
internal fun tabEqualWidths(available: Int, gap: Int, count: Int): IntArray {
    if (count <= 0) return IntArray(0)
    val room = (available - gap * (count - 1)).coerceAtLeast(0)
    val base = room / count
    val extra = room - base * count
    return IntArray(count) { index -> base + if (index < extra) 1 else 0 }
}

/**
 * Posisi kiri tiap sel. Bila total lebar + celah lebih kecil dari [layoutWidth], sisa ruang dibagi rata ke count + 1 celah tambahan
 * (kiri, antar-sel, kanan; seperti `SpaceEvenly`); bila tidak, sel dirapatkan dengan celah [gap].
 */
internal fun tabCellLefts(cellWidths: IntArray, gap: Int, layoutWidth: Int): IntArray {
    val count = cellWidths.size
    if (count == 0) return IntArray(0)
    val total = cellWidths.sum() + gap * (count - 1)
    val space = (layoutWidth - total).coerceAtLeast(0) / (count + 1)
    var x = space
    return IntArray(count) { index ->
        val left = x
        x += cellWidths[index] + gap + space
        left
    }
}

/**
 * Spesifikasi bar DATAR (gaya video contoh): badan satu warna (ujung terang [DepthSpec.bodyHi] diangkat sedikit ke arah sorot tema), TANPA
 * kilau, sorot, atau tepi bevel; yang tersisa hanya bayangan jatuh tema (warna dan alfa tema TIDAK diubah). Garis tepi tipis digambar
 * terpisah lewat `BorderStroke`. Badan tetap sangat gelap, jadi kontras label yang sudah diaudit tidak turun.
 */
internal fun DepthSpec.flatBar(): DepthSpec {
    val body = lerpColor(bodyHi, highlight, BAR_BODY_LIFT)
    return copy(
        bodyHi = body,
        bodyLo = body,
        highlightAlpha = 0f,
        sheenAlpha = 0f,
        rimLightAlpha = 0f,
        rimDarkAlpha = 0f
    )
}

/** Regangan lensa 0..[LENS_STRETCH_MAX] menurut kecepatan ([speedDpPerSecond] dp per detik); mencapai maksimum di [STRETCH_FULL_DP_PER_S]. */
internal fun tabStretchFraction(speedDpPerSecond: Float): Float =
    (abs(speedDpPerSecond) / STRETCH_FULL_DP_PER_S).coerceIn(0f, 1f) * LENS_STRETCH_MAX

/** Padding dalam track (sama dengan nilai lama). */
private val TRACK_PADDING = 3.dp

/** Celah antar-tab: NOL, bar harus tampak satu permukaan utuh (bukan sekat-sekat). */
private val CELL_GAP = 0.dp

/** Jarak vertikal label di dalam sel mode teks saja (tinggi sel 48dp dengan lineHeight 20dp). */
private val CELL_VERTICAL_PADDING = 14.dp

/** Mode ikon: ikon 20dp + celah 2dp + label 16dp (labelMedium) + 5dp atas-bawah = sel 48dp, tinggi bar tetap 54dp. */
private val FACE_VERTICAL_PADDING = 5.dp
private val ICON_SIZE = 20.dp
private val ICON_LABEL_GAP = 2.dp

/** Jarak minimal kiri-kanan label di mode sama-rata; di bawah ini beralih ke mode gulir. */
private val EQUAL_MIN_SIDE_PADDING = 8.dp

/** Jarak kiri-kanan label di mode gulir. */
private val SCROLL_SIDE_PADDING = 16.dp

/** Bentuk bar: pil penuh (sudut = setengah tinggi). */
private const val BAR_CORNER_PERCENT = 50

/** Garis tepi bar: 1dp, onSurface beralfa (video contoh: garis terang tipis seragam di atas dan bawah). */
private val BAR_RIM_WIDTH = 1.dp
private const val BAR_RIM_ALPHA = 0.16f

/** Badan bar: porsi pengangkatan warna badan tema ke arah sorot (permukaan datar sedikit lebih terang dari latar). */
private const val BAR_BODY_LIFT = 0.08f

/** Jarak lensa terhadap sel (terukur dari video: sekitar 4dp kiri-kanan, sekitar 1dp atas-bawah). */
private val LENS_SIDE_INSET = 4.dp
private val LENS_VERTICAL_INSET = 1.dp

/**
 * Profil sumur lensa, terukur per piksel dari video contoh (tinggi lensa 74 px): isi datar; pita bayangan dalam di atas (alfa ~0,30-0,34 sampai 9 persen
 * tinggi, pudar penuh di 17 persen), di kiri (~0,35 sampai 8 persen tinggi, pudar di 13 persen), tepi bawah tipis gelap (~0,20 di 4 persen terakhir),
 * dan sisi kanan sedikit lebih terang (isi kiri 21 -> kanan 25 dari 255).
 */
private const val WELL_FILL_DARKEN = 0.62f
private const val WELL_TOP_ALPHA = 0.34f
private const val WELL_TOP_PLATEAU_ALPHA = 0.30f
private const val WELL_TOP_PLATEAU = 0.09f
private const val WELL_TOP_END = 0.17f
private const val WELL_BOTTOM_ALPHA = 0.20f
private const val WELL_BOTTOM_SPAN = 0.04f
private const val WELL_LEFT_ALPHA = 0.35f
private const val WELL_LEFT_PLATEAU = 0.08f
private const val WELL_LEFT_END = 0.13f
private const val WELL_RIGHT_LIFT_ALPHA = 0.03f

/** Efek 3D tambahan (Batch 1.0.115, bukan dari video contoh): dinding dalam melengkung, kilau tepi dalam bawah, bibir terang luar bawah, bayangan luar atas. */
private const val WELL_WALL_WIDTH = 0.12f
private const val WELL_WALL_TOP_ALPHA = 0.55f
private const val WELL_WALL_MID = 0.45f
private const val WELL_WALL_MID_ALPHA = 0.18f
private val WELL_LIP_WIDTH = 1.5.dp
private const val WELL_INNER_LIP_START = 0.6f
private const val WELL_INNER_LIP_ALPHA = 0.16f
private const val WELL_OUTER_LIP_START = 0.45f
private const val WELL_OUTER_LIP_ALPHA = 0.30f
private const val WELL_OUTER_SHADE_ALPHA = 0.5f
private const val WELL_OUTER_SHADE_END = 0.5f

/** Pembesaran bar saat disentuh (terukur dari video contoh: lebar 4,1 persen, tinggi 4,6 persen). Lensa ikut membesar bersama bar, tanpa tambahan. */
private const val BAR_PRESS_SCALE_X = 0.041f
private const val BAR_PRESS_SCALE_Y = 0.046f

/** Regangan lebar maksimum lensa (video: puncak sekitar 24 persen di tengah lompatan) dan kecepatan (dp per detik) yang dianggap penuh. */
private const val LENS_STRETCH_MAX = 0.26f
private const val STRETCH_FULL_DP_PER_S = 1300f

/** true = tab dipilih (halaman berganti) SAAT jari menyeret melewati batas tab; false = baru saat jari dilepas. */
private const val SELECT_WHILE_DRAGGING = true

private const val NO_INDEX = -1

private val PRESS_SPEC: SpringSpec<Float> = spring(dampingRatio = 0.8f, stiffness = 1500f)
private val RELEASE_SPEC: SpringSpec<Float> = spring(dampingRatio = 0.85f, stiffness = 1100f)

/** Lompatan lensa antar-tab: nyaris teredam kritis, sekitar 0,25 detik untuk satu tab (diukur dari video). */
private val LENS_SPEC: SpringSpec<Float> = spring(dampingRatio = 0.92f, stiffness = 520f)
