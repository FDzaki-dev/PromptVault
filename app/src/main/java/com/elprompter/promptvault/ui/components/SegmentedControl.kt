package com.elprompter.promptvault.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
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
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.elprompter.promptvault.ui.theme.DepthSize
import com.elprompter.promptvault.ui.theme.DepthSpec
import com.elprompter.promptvault.ui.theme.LocalDepthSpec
import com.elprompter.promptvault.ui.theme.depthInset
import com.elprompter.promptvault.ui.theme.depthPressOverlay
import com.elprompter.promptvault.ui.theme.depthRaised
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Navbar/tab segmen dengan "lensa" yang bisa diseret (mekanisme dijiplak dari video referensi user, Batch 1.0.104), bergaya kedalaman.
 *
 * Mekanisme:
 * - Sentuh di mana saja pada bar: bar membesar sedikit dan lensa menyusul jari. Seret: lensa mengikuti jari dan meregang menurut kecepatan.
 *   Lepas: lensa menetap di tab terdekat (pegas) dan tab itu BARU dipilih saat itu ([onSelect]); tab terpilih sebelum sentuhan tetap
 *   beraksen selama seretan. Ketukan biasa = sentuh-lepas di satu tab. Pilihan yang berubah dari luar (mis. geser halaman) menggerakkan lensa ke tab itu.
 * - Warna aksen label HANYA tampak di dalam lensa (salinan label beraksen dipotong ke area lensa), sehingga huruf yang separuh
 *   tertutup lensa separuh beraksen, sama seperti video.
 * - Kedalaman: bar adalah SATU permukaan timbul utuh (tanpa sekat atau blok per tab), DIPERKUAT (Batch 1.0.107): bayangan LARGE (8dp, blur 18dp)
 *   dan spesifikasi [deepRaised] (sorot, tepi, bayangan lebih tegas, gradien badan lebih lebar); lensa = satu-satunya sumur CEKUNG ([depthInset]) di
 *   dalamnya. Sumur DIPERDALAM (Batch 1.0.106): badan lebih gelap ([deepWell]), bayangan dalam penuh, bibir bawah-kanan lebih terang, plus
 *   lapisan bayangan dalam kedua yang tebal ([depthPressOverlay] LARGE) di atas badan. Lensa berukuran tetap (di-bake sekali) lalu
 *   digeser/diskalakan lewat layer grafis, jadi tidak ada bake ulang selama seretan.
 *
 * Mode gulir: bila label terpanjang + [EQUAL_MIN_SIDE_PADDING] x 2 tidak muat di bagian sama-rata (diukur dengan teks nyata), tab memakai
 * lebar alami di `horizontalScroll` dan tab terpilih digulirkan ke area terlihat (perilaku Batch 1.0.103). Di mode ini geseran jari
 * TETAP menggulir bar (tidak menyeret lensa); ketukan tetap memindahkan lensa. Pada layar normal mode sama-rata dipakai.
 *
 * Semantics TalkBack: `Role.Tab` + `selected` + aksi klik per tab, `selectableGroup` di grup. Tinggi tab 48dp (14 + 20 + 14, target sentuh minimum).
 * Tinggi total bar tetap 54dp seperti sebelumnya. Perilaku di HP BELUM terverifikasi.
 */
@Composable
fun SegmentedControl(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    // Indeks di luar rentang diklem supaya selalu ada satu tab terpilih selama `options` tidak kosong (hardening audit P2 UI-18).
    val effectiveIndex = if (options.isEmpty()) -1 else selectedIndex.coerceIn(0, options.lastIndex)
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.titleSmall
    // Lebar label terpanjang (px) dari pengukuran nyata; dihitung ulang hanya bila opsi/gaya/kerapatan berubah.
    val longestLabelPx = remember(options, labelStyle, density, textMeasurer) {
        options.maxOfOrNull { label ->
            textMeasurer.measure(text = label, style = labelStyle, softWrap = false, maxLines = 1).size.width
        } ?: 0
    }
    val baseSpec = LocalDepthSpec.current
    val raisedSpec = remember(baseSpec) { baseSpec.deepRaised() }
    val trackShape = MaterialTheme.shapes.medium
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
                .depthRaised(raisedSpec, trackShape, DepthSize.LARGE),
            shape = trackShape,
            color = Color.Transparent,
            contentColor = colors.onSurface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            if (fitsEqually) {
                TabLens(
                    options = options,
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
 * Tata letak satu kesatuan: urutan anak = [options].size sel (hanya label biasa, tanpa latar sendiri), 1 lensa (sumur cekung), lalu [options].size label beraksen.
 * Urutan penempatan = urutan gambar, jadi lensa menutupi sel di bawahnya dan label beraksen (dipotong ke lensa) ada di atas lensa.
 * Posisi tiap sel dihitung di sini dan diumumkan ke [state] (dibaca fase gambar), bukan diukur ulang dari luar.
 */
@Composable
private fun TabLens(
    options: List<String>,
    selectedIndex: Int,
    scrollable: Boolean,
    minContentWidthPx: Int,
    state: LensState,
    onSelect: (Int) -> Unit,
    modifier: Modifier
) {
    val colors = MaterialTheme.colorScheme
    val baseSpec = LocalDepthSpec.current
    val wellSpec = remember(baseSpec) { baseSpec.deepWell() }
    val cellShape = MaterialTheme.shapes.small
    val labelStyle = MaterialTheme.typography.titleSmall
    val labelModifier = Modifier.padding(
        horizontal = if (scrollable) SCROLL_SIDE_PADDING else 0.dp,
        vertical = CELL_VERTICAL_PADDING
    )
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
                    Text(label, color = colors.onSurface, style = labelStyle, maxLines = 1, modifier = labelModifier)
                }
            }
            Box(
                modifier = Modifier
                    .depthInset(wellSpec, cellShape, DepthSize.WELL)
                    .depthPressOverlay(wellSpec, cellShape, DepthSize.LARGE) { 1f }
            )
            options.forEachIndexed { index, label ->
                Box(
                    modifier = Modifier.clearAndSetSemantics { }.accentClip(state, index),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = colors.primary, style = labelStyle, maxLines = 1, modifier = labelModifier)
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
        val lens = measurables[count].measure(Constraints.fixed(cellWidths.max(), height))
        val accents = ArrayList<Placeable>(count)
        for (i in 0 until count) accents.add(measurables[count + 1 + i].measure(Constraints.fixed(cellWidths[i], height)))
        state.commit(lefts, cellWidths)
        layout(layoutWidth, height) {
            for (i in 0 until count) cells[i].place(lefts[i], 0)
            lens.placeWithLayer(0, 0) {
                val baseWidth = lens.width.toFloat()
                translationX = state.center.value - baseWidth / 2f
                scaleX = if (baseWidth > 0f) state.lensWidth(density) / baseWidth else 1f
                scaleY = state.lensScaleY()
                alpha = if (state.ready) 1f else 0f
            }
            for (i in 0 until count) accents[i].place(lefts[i], 0)
        }
    }
}

/**
 * Keadaan lensa (utas utama saja). [center] = pusat lensa di koordinat isi (px), [press] = progres sentuh 0..1 (membesarkan bar dan lensa).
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

    /** Tab yang tetap beraksen selama seretan (tab terpilih saat sentuhan dimulai); [NO_INDEX] bila tidak ada. */
    var keepIndex by mutableIntStateOf(NO_INDEX)

    /** True selama jari menyentuh bar; efek penyelaras tidak boleh menggerakkan lensa saat ini. */
    var pressed = false
        private set

    private val lefts: List<MutableFloatState> = List(count) { mutableFloatStateOf(0f) }
    private val widths: List<MutableFloatState> = List(count) { mutableFloatStateOf(0f) }
    private val seenLefts = IntArray(count) { -1 }
    private val seenWidths = IntArray(count) { -1 }
    private var stamp = 0

    fun leftOf(index: Int): Float = lefts[index].floatValue

    fun centerOf(index: Int): Float = lefts[index].floatValue + widths[index].floatValue / 2f

    /** Menyimpan hasil ukur; menulis state hanya bila ada yang berubah (hindari pengukuran ulang berulang). */
    fun commit(newLefts: IntArray, newWidths: IntArray) {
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

    /** Skala tegak lensa: membesar sedikit saat disentuh. */
    fun lensScaleY(): Float = 1f + LENS_PRESS_SCALE * press.value

    /** Lebar lensa tergambar (px): lebar sel di pusatnya x skala sentuh x regangan menurut kecepatan. */
    fun lensWidth(density: Float): Float {
        val speedDp = abs(center.velocity) / density
        return widthAt(center.value) * lensScaleY() * (1f + tabStretchFraction(speedDp))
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
        val target = centerOf(index)
        if (ready) {
            center.animateTo(target, SETTLE_SPEC)
        } else {
            center.snapTo(target)
            ready = true
        }
    }

    /** Lensa menyusul jari ([x] di koordinat isi); dibatasi ke pusat tab pertama/terakhir. */
    fun follow(x: Float) {
        if (!ready || count == 0) return
        val target = x.coerceIn(centerOf(0), centerOf(count - 1))
        scope.launch { center.animateTo(target, FOLLOW_SPEC) }
    }

    fun beginPress(selected: Int, keepSelectedAccent: Boolean) {
        pressed = true
        keepIndex = if (keepSelectedAccent) selected else NO_INDEX
        scope.launch { press.animateTo(1f, PRESS_SPEC) }
    }

    fun endPress(index: Int) {
        pressed = false
        keepIndex = NO_INDEX
        scope.launch { press.animateTo(0f, RELEASE_SPEC) }
        scope.launch { settle(index) }
    }
}

/**
 * Salinan label beraksen: hanya digambar di dalam area lensa (dipotong), ditambah utuh bila ini tab yang dipertahankan selama seretan.
 * Koordinat potong = area lensa dikurangi posisi kiri sel ini.
 */
private fun Modifier.accentClip(state: LensState, index: Int): Modifier = this.drawWithContent {
    if (index == state.keepIndex) {
        drawContent()
    } else if (state.ready) {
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
 * Gestur bar. Dibaca di pass Main tanpa mengonsumsi apa pun. [dragEnabled] = true: lensa menyusul jari dan tab terdekat dipilih saat
 * jari dilepas. false (mode gulir): hanya ketukan; geseran melewati touchSlop atau yang sudah dikonsumsi penggulir membatalkan sentuhan.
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
        state.beginPress(selectedIndex(), keepSelectedAccent = dragEnabled)
        var lastX = down.position.x - insetPx
        if (dragEnabled) state.follow(lastX)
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
                        state.follow(lastX)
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
 * Spesifikasi sumur lensa yang diperdalam: badan digelapkan ke arah warna bayangan tema, bayangan dalam penuh (alfa 1), sorot dan bibir
 * terang bawah-kanan diperkuat supaya dinding sumur terbaca jelas di atas bar timbul. Warna badan bar dan bayangan tema TIDAK berubah.
 */
internal fun DepthSpec.deepWell(): DepthSpec = copy(
    wellDark = lerpColor(wellDark, shadow, DEEP_BODY_DARKEN),
    wellLight = lerpColor(wellLight, shadow, DEEP_BODY_DARKEN * DEEP_LIGHT_END_SHARE),
    insetShadowAlpha = 1f,
    insetHighlightAlpha = (insetHighlightAlpha * DEEP_HIGHLIGHT_BOOST).coerceAtMost(1f),
    lipDarkAlpha = (lipDarkAlpha * DEEP_LIP_DARK_BOOST).coerceAtMost(1f),
    lipLightAlpha = (lipLightAlpha * DEEP_LIP_LIGHT_BOOST).coerceAtMost(1f)
)

/**
 * Spesifikasi bar timbul yang diperkuat: bayangan, sorot, kilau, dan tepi bevel dipertegas; gradien badan dilebarkan (ujung kiri-atas sedikit
 * lebih terang ke arah sorot, ujung kanan-bawah lebih gelap ke arah bayangan) sehingga bar tampak menonjol dari latar. Badan tetap sangat gelap
 * (luminans ujung terang <= 0,06), jadi kontras label yang sudah diaudit tidak turun. Spesifikasi sumur lensa TIDAK diubah di sini ([deepWell]).
 */
internal fun DepthSpec.deepRaised(): DepthSpec = copy(
    bodyHi = lerpColor(bodyHi, highlight, RAISED_BODY_LIFT),
    bodyLo = lerpColor(bodyLo, shadow, RAISED_BODY_SINK),
    shadowAlpha = (shadowAlpha * RAISED_SHADOW_BOOST).coerceAtMost(1f),
    highlightAlpha = (highlightAlpha * RAISED_HIGHLIGHT_BOOST).coerceAtMost(1f),
    sheenAlpha = (sheenAlpha * RAISED_SHEEN_BOOST).coerceAtMost(1f),
    rimLightAlpha = (rimLightAlpha * RAISED_RIM_LIGHT_BOOST).coerceAtMost(1f),
    rimDarkAlpha = (rimDarkAlpha * RAISED_RIM_DARK_BOOST).coerceAtMost(1f)
)

/** Regangan lensa 0..[LENS_STRETCH_MAX] menurut kecepatan ([speedDpPerSecond] dp per detik); mencapai maksimum di [STRETCH_FULL_DP_PER_S]. */
internal fun tabStretchFraction(speedDpPerSecond: Float): Float =
    (abs(speedDpPerSecond) / STRETCH_FULL_DP_PER_S).coerceIn(0f, 1f) * LENS_STRETCH_MAX

/** Padding dalam track (sama dengan nilai lama). */
private val TRACK_PADDING = 3.dp

/** Celah antar-tab: NOL, bar harus tampak satu permukaan utuh (bukan sekat-sekat). */
private val CELL_GAP = 0.dp

/** Jarak vertikal label di dalam sel (tinggi sel 48dp dengan lineHeight 20dp). */
private val CELL_VERTICAL_PADDING = 14.dp

/** Jarak minimal kiri-kanan label di mode sama-rata; di bawah ini beralih ke mode gulir. */
private val EQUAL_MIN_SIDE_PADDING = 8.dp

/** Jarak kiri-kanan label di mode gulir. */
private val SCROLL_SIDE_PADDING = 16.dp

/** Pembesaran bar saat disentuh (terukur dari video referensi: lebar sekitar 5,0 persen, tinggi sekitar 3,3 persen). */
private const val BAR_PRESS_SCALE_X = 0.05f
private const val BAR_PRESS_SCALE_Y = 0.033f

/** Pembesaran lensa saat disentuh (perkiraan dari video, belum dicocokkan di HP). */
private const val LENS_PRESS_SCALE = 0.06f

/** Regangan lebar maksimum lensa pada kecepatan seret tinggi, dan kecepatan (dp per detik) yang dianggap penuh. */
private const val LENS_STRETCH_MAX = 0.12f
private const val STRETCH_FULL_DP_PER_S = 2400f

private const val NO_INDEX = -1

/** Penguatan bar timbul (lihat [deepRaised]): porsi badan diangkat/ditenggelamkan dan pengali bayangan, sorot, kilau, tepi terang/gelap. */
private const val RAISED_BODY_LIFT = 0.10f
private const val RAISED_BODY_SINK = 0.30f
private const val RAISED_SHADOW_BOOST = 1.25f
private const val RAISED_HIGHLIGHT_BOOST = 1.6f
private const val RAISED_SHEEN_BOOST = 1.4f
private const val RAISED_RIM_LIGHT_BOOST = 1.5f
private const val RAISED_RIM_DARK_BOOST = 1.3f

/** Penguatan sumur lensa (lihat [deepWell]): porsi penggelapan badan, bagian ujung terang yang ikut digelapkan, dan pengali sorot/bibir. */
private const val DEEP_BODY_DARKEN = 0.55f
private const val DEEP_LIGHT_END_SHARE = 0.7f
private const val DEEP_HIGHLIGHT_BOOST = 1.6f
private const val DEEP_LIP_DARK_BOOST = 1.3f
private const val DEEP_LIP_LIGHT_BOOST = 1.8f

private val PRESS_SPEC: SpringSpec<Float> = spring(dampingRatio = 0.62f, stiffness = 420f)
private val RELEASE_SPEC: SpringSpec<Float> = spring(dampingRatio = 0.72f, stiffness = 380f)
private val FOLLOW_SPEC: SpringSpec<Float> = spring(dampingRatio = 0.9f, stiffness = 900f)
private val SETTLE_SPEC: SpringSpec<Float> = spring(dampingRatio = 0.66f, stiffness = 340f)
