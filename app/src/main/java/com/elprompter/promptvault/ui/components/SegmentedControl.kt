package com.elprompter.promptvault.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.ui.theme.TactileTokens

/**
 * Segmented control (pil berisi, bukan garis bawah tab Material biasa) --
 * lebih jelas mana yang aktif, dan terasa lebih "sentuh" di layar sempit.
 * Semua warna theme-aware supaya kontrasnya tetap benar.
 *
 * v8.0.0 -- Glassmorphism -> Material 3 murni: wadah track sekarang
 * [TactileSurface] `recessed = true` (Surface M3 baku, tonal+shadow
 * elevation, TANPA border kaca) supaya terbaca sebagai "slot" -- pilihan
 * aktif digambar sebagai pil [TactileSurface] TIMBUL kecil di atasnya
 * ([TactileTokens.TactileElevationControl]), pilihan tidak-aktif rata tanpa
 * elevasi. Warna `colors.primary`/`colors.surfaceVariant` TIDAK berubah.
 *
 * [Roadmap Fase 1.2, 2026-08-18] 2 fix TalkBack/touch-target, KEDUANYA
 * ADITIF (tidak menyentuh `onClick`/`interactionSource`/`pressScale` yang
 * sudah teruji, nol risiko regresi interaksi):
 * 1. Dulu TIDAK ADA semantics `selected`/`Role.Tab` sama sekali -- screen
 *    reader cuma baca label polos ("Log", "Undo Pemindahan") tanpa pernah
 *    bilang mana yang aktif atau bahwa ini grup pilihan tunggal. Ditambah
 *    `Modifier.semantics { role = Role.Tab; selected = ... }` per segmen +
 *    `Modifier.selectableGroup()` di Row induk.
 * 2. Padding vertikal tiap segmen 9dp -> 14dp (tinggi total ~38dp -> 48dp,
 *    titleSmall lineHeight 20dp + 14+14 = 48dp) -- di bawah standar target
 *    sentuh minimum Android (48dp) sebelumnya.
 *
 * (2026-09-12, lanjutan "matangkan" rombak MATERIAL3 gemstone/diagonal-notch)
 * Track & pil aktif SEBELUMNYA `RoundedCornerShape(12.dp)`/`(10.dp)` literal
 * TETAP (0 ikut berubah opsi gaya apapun) -- salah satu dari "~11 titik
 * literal" yang sengaja ditunda, dicatat eksplisit di javadoc
 * `CupertinoShapes`/`GlassShapes` (`Shapes.kt`). Component ini PALING
 * kentara/prominent (segmented control tab "Beranda"/"Tampilan" di Home,
 * selalu terlihat di 4 gaya) -- diprioritaskan ditutup duluan saat diminta
 * lanjut. Diganti `MaterialTheme.shapes.medium` (track)/`.small` (pil aktif)
 * -- radius PERSIS sama utk MATERIAL3 di skala M3 baku lama (12dp/~8dp,
 * "parity footprint" thd tampilan sebelum rombak shape), TAPI sekarang
 * genuinely ikut identitas shape MASING-MASING dari ke-4 gaya (diagonal
 * notch/Cupertino membulat besar/CutCorner Neumorphism/RoundedCorner besar
 * Glass) -- bukan cuma warna+tipografi yang berubah per gaya, sekarang shape
 * track/pil paling menonjol di Home ikut juga. 0 breaking, `MaterialTheme`
 * sudah di-import & dipakai (`colors`) di file ini sebelumnya.
 *
 * [Batch 1.0.103] Navbar BISA DIGULIR ke samping bila label tidak muat. Ukuran dipastikan dari pengukuran teks nyata
 * (`rememberTextMeasurer`, gaya `titleSmall`, sama dengan label yang digambar): bila label TERPANJANG masih muat di bagian
 * sama-rata tiap segmen (dengan jarak minimal [EQUAL_MIN_SIDE_PADDING] di kiri-kanan), tata letak LAMA dipakai apa adanya
 * (segmen sama lebar, `weight(1f)`, tanpa gulir). Bila tidak muat (layar sempit, font besar, atau opsi bertambah): segmen
 * memakai lebar alami + [SCROLL_SIDE_PADDING] kiri-kanan di dalam `Row` yang `horizontalScroll`; bila ternyata total lebar alami
 * masih lebih kecil dari lebar track, sisa ruang dibagi rata (`SpaceEvenly`) sehingga track tetap terisi. Segmen terpilih otomatis
 * digulirkan ke area terlihat (`BringIntoViewRequester`), mis. saat tab berpindah karena geser halaman. Semantics TalkBack
 * (`Role.Tab`, `selected`, `selectableGroup`), feedback tekan, dan bentuk track/pil TIDAK berubah. Efek gulir BELUM terverifikasi di HP.
 */
@Composable
fun SegmentedControl(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    // [Fix audit P2 #UI-18, 2026-08-15] Sebelumnya `selected = index ==
    // selectedIndex` polos -- kalau caller kirim index di luar range
    // options (mis. 0-based vs 1-based ketukar, atau options berubah tapi
    // state index belum di-reset), TIDAK ADA segment yang keliatan
    // terpilih, bukan crash tapi state visual jadi hilang tanpa jejak.
    // Diklem ke range valid di sini (boundary component, bukan di tiap
    // caller) supaya selalu ada 1 segment terpilih selama `options` tidak
    // kosong -- hardening, belum ada laporan bug aktif dari ini.
    val effectiveIndex = if (options.isEmpty()) -1 else selectedIndex.coerceIn(0, options.lastIndex)
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.titleSmall
    // [Batch 1.0.103] Lebar label terpanjang (px) dari pengukuran nyata; dihitung ulang hanya bila opsi/gaya/kerapatan berubah.
    val longestLabelPx = remember(options, labelStyle, density, textMeasurer) {
        options.maxOfOrNull { label ->
            textMeasurer.measure(text = label, style = labelStyle, softWrap = false, maxLines = 1).size.width
        } ?: 0
    }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val trackInnerPx = constraints.maxWidth - with(density) { (TRACK_PADDING * 2).roundToPx() }
        val equalSharePx = if (options.isEmpty()) 0 else trackInnerPx / options.size
        val minRoomPx = with(density) { (EQUAL_MIN_SIDE_PADDING * 2).roundToPx() }
        val fitsEqually = !constraints.hasBoundedWidth || longestLabelPx + minRoomPx <= equalSharePx
        TactileSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = colors.surfaceVariant,
            recessed = true
        ) {
            if (fitsEqually) {
                Row(modifier = Modifier.padding(TRACK_PADDING).selectableGroup()) {
                    options.forEachIndexed { index, label ->
                        Segment(
                            label = label,
                            selected = index == effectiveIndex,
                            scrollable = false,
                            onClick = { onSelect(index) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                // `fillMaxWidth()` SEBELUM `horizontalScroll`: batas bawah lebar (min) = lebar track tetap diteruskan ke Row,
                // jadi `SpaceEvenly` hanya membagi sisa ruang bila total lebar segmen < track; bila lebih lebar, Row menggulir.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(TRACK_PADDING)
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    options.forEachIndexed { index, label ->
                        Segment(
                            label = label,
                            selected = index == effectiveIndex,
                            scrollable = true,
                            onClick = { onSelect(index) },
                            modifier = Modifier
                        )
                    }
                }
            }
        }
    }
}

/**
 * Satu segmen. [scrollable] = false: dipasang di `Row` sama-rata (caller memberi `weight(1f)` lewat [modifier]); true: lebar alami
 * + [SCROLL_SIDE_PADDING] kiri-kanan, dan segmen terpilih digulirkan ke area terlihat.
 */
@Composable
private fun Segment(
    label: String,
    selected: Boolean,
    scrollable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val bringIntoView = remember { BringIntoViewRequester() }
    // Hanya di mode gulir; di mode sama-rata tidak ada yang perlu digulirkan (dan tidak boleh menggeser induk lain).
    LaunchedEffect(selected, scrollable) {
        if (scrollable && selected) bringIntoView.bringIntoView()
    }
    val horizontalPadding = if (scrollable) SCROLL_SIDE_PADDING else 0.dp
    if (selected) {
        TactileSurface(
            modifier = modifier
                .bringIntoViewRequester(bringIntoView)
                .semantics { role = Role.Tab; this.selected = true },
            shape = MaterialTheme.shapes.small,
            color = colors.primary,
            elevation = TactileTokens.TactileElevationControl,
            onClick = onClick,
            interactionSource = interactionSource
        ) {
            Text(
                label,
                color = colors.onPrimary,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = (if (scrollable) Modifier else Modifier.fillMaxWidth())
                    .padding(horizontal = horizontalPadding, vertical = 14.dp)
            )
        }
    } else {
        // [Fix audit P2 #UI-19, 2026-08-15] Sebelumnya segment TIDAK
        // terpilih benar-benar NOL feedback tekan (indication=null,
        // tanpa scale) -- beda dari segment terpilih yang otomatis
        // dapat ripple bawaan `TactileSurface(onClick=...)`. Bukan sekadar
        // "beda gaya" (ripple di list biasa vs scale di kontrol
        // tactile itu memang pola desain sengaja, lihat dokumentasi
        // `PressScale.kt`) -- ini gap NYATA: segment ini sama sekali
        // tidak dapat KEDUANYA. `pressScale()` dipakai (bukan ripple)
        // supaya konsisten dgn keluarga kontrol tactile lain (CTA
        // Home, TactileSwitch), bukan menambah pola feedback ketiga.
        Box(
            modifier = modifier
                .bringIntoViewRequester(bringIntoView)
                .semantics { role = Role.Tab; this.selected = false }
                .pressScale(interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = horizontalPadding, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(label, color = colors.primary, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        }
    }
}

/** Padding dalam track (sama dengan nilai literal lama `padding(3.dp)`). */
private val TRACK_PADDING = 3.dp

/** Jarak minimal kiri-kanan label di mode sama-rata; di bawah ini beralih ke mode gulir. */
private val EQUAL_MIN_SIDE_PADDING = 8.dp

/** Jarak kiri-kanan label di mode gulir. */
private val SCROLL_SIDE_PADDING = 16.dp
