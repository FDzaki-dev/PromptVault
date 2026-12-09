package com.elprompter.promptvault.ui.screens

import android.content.ClipData
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import com.elprompter.promptvault.ui.components.VaultCard
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.R
import com.elprompter.promptvault.data.ActivityLogEntry
import com.elprompter.promptvault.data.LogLevel
import com.elprompter.promptvault.data.MoveHistoryEntry
import com.elprompter.promptvault.data.isRecovery
import com.elprompter.promptvault.ui.components.EmptyState
import com.elprompter.promptvault.ui.components.VaultActionSheet
import com.elprompter.promptvault.ui.components.SortedStamp
import com.elprompter.promptvault.ui.components.VaultTopBar
import com.elprompter.promptvault.util.parseSortedMoveMessage
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/** [Batch 1.0.76] Indeks segmen: Log (sortir file), Undo Pemindahan, Pemulihan (rule). Urutan = urutan di SegmentedControl. */
private const val TAB_LOG = 0
private const val TAB_UNDO = 1
private const val TAB_RECOVERY = 2

/**
 * [Fitur baru 2026-08-17 -- "sweep-select to undo", permintaan eksplisit
 * user: "biar gak ribet buat user"] Tab "Undo Pemindahan" sekarang punya
 * mode seleksi-banyak yang bisa dipilih dengan DUA cara:
 *  1. Tekan-lama (long-press) 1 baris -> masuk mode seleksi, baris itu
 *     langsung terpilih.
 *  2. SELAGI jari masih menempel, atau lewat sentuhan baru yang MULAI di zona
 *     kotak centang ([UNDO_SWEEP_ZONE]) setelah mode seleksi aktif (Batch 1.0.136;
 *     sentuhan di sisi lain tetap menggulir), SAPUKAN jari ke atas/bawah melewati baris lain
 *     -- setiap baris yang "disapu" ikut ter-toggle otomatis, TANPA perlu
 *     tap satu-satu. Arah toggle (pilih vs batal-pilih) mengikuti status
 *     baris PERTAMA yang disentuh saat sapuan itu dimulai -- sama seperti
 *     pola "sweep select" yang familiar di Gmail/Files/Galeri.
 * Setelah beberapa baris terpilih, tombol "Undo Terpilih (N)" di top bar
 * menjalankan [onUndoMultiple] sekali untuk semuanya -- user tidak perlu
 * menekan tombol Undo per baris berulang-ulang.
 *
 * Implementasi: gestur sapuan (`awaitEachGesture` pass Initial, Batch 1.0.136) dipasang di
 * [Box] pembungkus LazyColumn dan HANYA mengonsumsi sentuhan selagi sapuan berjalan
 * (mode seleksi menyala) -- di luar itu, sentuhan diteruskan apa adanya ke LazyColumn
 * (scroll & tap normal, TIDAK terganggu). Baris yang disentuh dicari dari `LazyListState.layoutInfo` SAAT
 * gestur berjalan ([Batch 1.0.69]; sebelumnya tiap baris merekam posisinya lewat
 * `onGloballyPositioned` -> callback + alokasi `Rect` per baris per frame scroll,
 * dan rekaman baris yang sudah keluar layar tidak pernah dibuang).
 *
 * **Batas jujur**: gestur sapuan lintas-elemen seperti ini belum pernah
 * lolos `./gradlew`/device asli di project ini (konsisten dengan seluruh
 * kode UI project yang ditulis tanpa akses compiler -- lihat PROJECT_STATE.md).
 * Kalau di device asli sapuan terasa "kalah" oleh scroll LazyColumn, itu
 * kandidat pertama untuk disetel ulang (mis. batas jarak minimum sebelum
 * dianggap sapuan, bukan tap).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ActivityLogScreen(
    logEntries: List<ActivityLogEntry>,
    undoableHistory: List<MoveHistoryEntry>,
    onUndo: suspend (MoveHistoryEntry) -> Boolean,
    onUndoMultiple: suspend (List<MoveHistoryEntry>) -> Pair<Int, Int>,
    onBack: () -> Unit
) {
    var tab by remember { mutableIntStateOf(TAB_LOG) }
    // [Batch 1.0.76] Pesan pemulihan rule dipisah dari log sortir file; sumber tetap SATU tabel (lihat ActivityLogEntry.isRecovery).
    val (recoveryEntries, sortLogEntries) = remember(logEntries) { logEntries.partition { it.isRecovery } }
    // [Roadmap Fase 2.1, 2026-08-21] Search lintas 2 tab (Log & Undo) --
    // 1 field dipakai bersama (bukan per-tab terpisah, biar tidak nambah
    // state), filter kolom BEDA per tab (message vs fileName) di titik
    // pemakaiannya masing-masing di bawah.
    var query by remember { mutableStateOf("") }
    var pendingUndo by remember { mutableStateOf<MoveHistoryEntry?>(null) }
    var pendingBatchUndo by remember { mutableStateOf<List<MoveHistoryEntry>?>(null) }
    var undoInFlight by remember { mutableStateOf(false) }
    val formatter = remember { SimpleDateFormat("dd MMM HH:mm", Locale.forLanguageTag("id-ID")) }
    val logExportFormatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.forLanguageTag("id-ID")) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    // [Batch 1.0.61] LocalClipboardManager/ClipboardManager DEPRECATED (peringatan kompilator CI run 64); pengganti resmi `Clipboard` (suspend).
    val clipboard = LocalClipboard.current
    // [Roadmap Fase 1.3 batch 7/N] resources.getString() dipakai di dalam
    // lambda non-composable (onClick/onConfirm/scope.launch) -- stringResource()
    // TIDAK valid di situ, sama pola dgn SettingsScreen v8.6.0.
    val resources = LocalResources.current

    // --- State mode seleksi-sapuan (tab Undo saja) ---
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var sweepAdding by remember { mutableStateOf(true) }

    fun exitSelectionMode() {
        selectionMode = false
        selectedIds = emptySet()
    }

    Scaffold(
        topBar = {
            VaultTopBar(
                title = if (selectionMode) stringResource(R.string.activitylog_selected_count_fmt, selectedIds.size) else stringResource(R.string.activitylog_title),
                onBack = { if (selectionMode) exitSelectionMode() else onBack() },
                actions = {
                    if (selectionMode) {
                        // [Fitur baru, sweep-select] "Batal" -- keluar mode
                        // seleksi tanpa melakukan apa pun, supaya user selalu
                        // punya jalan mundur yang jelas (bukan cuma back
                        // sistem, yang biasanya berarti "keluar layar").
                        IconButton(onClick = { exitSelectionMode() }) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.activitylog_cancel_select_desc), tint = colors.onSurfaceVariant)
                        }
                        TextButton(
                            onClick = {
                                val toUndo = undoableHistory.filter { it.id in selectedIds && !it.undone }
                                if (toUndo.isNotEmpty()) pendingBatchUndo = toUndo
                            },
                            enabled = selectedIds.isNotEmpty() && !undoInFlight
                        ) { Text(stringResource(R.string.activitylog_undo_selected_fmt, selectedIds.size)) }
                    } else if (tab != TAB_UNDO) {
                        // Batch fix (2026-08-06): user butuh cara cepat ekspor log utk
                        // analisis bug tanpa ADB/Logcat -- copy SEMUA entri log
                        // (bukan cuma yg kelihatan di layar) sbg teks plain ke clipboard,
                        // format [timestamp] LEVEL: pesan, urutan terbaru dulu (sama spt
                        // tampilan). Hanya tampil di tab "Log" (tab==0), tidak relevan
                        // utk tab Undo. Kosong -> tombol tetap ada tapi salin string
                        // placeholder, bukan disable, biar konsisten & tidak butuh state
                        // tambahan.
                        IconButton(onClick = {
                            // [Batch 1.0.76] Salin isi tab yang sedang terbuka (Log atau Pemulihan).
                            val copyEntries = if (tab == TAB_RECOVERY) recoveryEntries else sortLogEntries
                            val text = if (copyEntries.isEmpty()) {
                                resources.getString(R.string.activitylog_no_log_placeholder)
                            } else {
                                copyEntries.joinToString("\n") { entry ->
                                    resources.getString(
                                        R.string.activitylog_log_export_fmt,
                                        logExportFormatter.format(Date(entry.timestampMillis)),
                                        entry.level,
                                        entry.message
                                    )
                                }
                            }
                            scope.launch {
                                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(null, text)))
                                snackbarHostState.showSnackbar(resources.getString(R.string.activitylog_log_copied))
                            }
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.activitylog_copy_log_desc), tint = colors.primary)
                        }
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(snackbarData = data, containerColor = colors.primary, contentColor = colors.onPrimary)
            }
        }
    ) { padding ->
    Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
        // [Batch 1.0.112] Ikon di atas label (gaya video contoh user): Log, Undo, Pemulihan. Urutan = urutan `options`.
        val tabIcons = remember { listOf(Icons.Filled.History, Icons.AutoMirrored.Filled.Undo, Icons.Filled.Archive) }
        com.elprompter.promptvault.ui.components.SegmentedControl(
            options = listOf(
                stringResource(R.string.activitylog_tab_log),
                stringResource(R.string.activitylog_tab_undo),
                stringResource(R.string.activitylog_tab_recovery)
            ),
            selectedIndex = tab,
            onSelect = {
                tab = it
                exitSelectionMode() // ganti tab -> keluar mode seleksi, hindari state nyangkut
            },
            icons = tabIcons
        )

        // Disembunyikan saat mode seleksi aktif -- top bar sudah ganti fokus ke
        // aksi "Undo Terpilih", search bar di situ cuma nambah ramai tanpa guna
        // (mode seleksi cuma ada di tab Undo, sweep-select butuh fokus penuh).
        if (!selectionMode) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.activitylog_search_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }

        if (tab == TAB_LOG) {
            LogEntryList(
                entries = sortLogEntries,
                query = query,
                emptyTitle = stringResource(R.string.activitylog_empty_log_title),
                emptyMessage = stringResource(R.string.activitylog_empty_log_message),
                formatter = formatter
            )
        } else if (tab == TAB_RECOVERY) {
            LogEntryList(
                entries = recoveryEntries,
                query = query,
                emptyTitle = stringResource(R.string.activitylog_empty_recovery_title),
                emptyMessage = stringResource(R.string.activitylog_empty_recovery_message),
                formatter = formatter
            )
        } else {
            // Fitur UNDO: file yang salah pindah bisa dikembalikan dari dalam app,
            // tanpa perlu file manager manual. Selesai & jalan penuh (bukan lagi TODO) --
            // lihat blok `pendingUndo` di bawah untuk alur konfirmasi & hasil asli.
            val undoable = undoableHistory.filter { !it.undone }
            val filteredUndoable = remember(undoable, query) {
                if (query.isBlank()) undoable
                else undoable.filter { it.fileName.contains(query, ignoreCase = true) }
            }
            Crossfade(targetState = filteredUndoable.isEmpty(), label = "undoHistoryEmptyState", animationSpec = tween(220)) { isEmpty ->
                if (isEmpty) {
                    if (undoable.isEmpty()) {
                        EmptyState(
                            icon = Icons.AutoMirrored.Filled.Undo,
                            title = stringResource(R.string.activitylog_empty_undo_title),
                            message = stringResource(R.string.activitylog_empty_undo_message),
                            accentColor = colors.tertiary,
                            accentContainerColor = colors.tertiaryContainer
                        )
                    } else {
                        EmptyState(
                            icon = Icons.Filled.SearchOff,
                            title = stringResource(R.string.activitylog_no_results_title),
                            message = stringResource(R.string.activitylog_no_results_message_fmt, query),
                            accentColor = colors.tertiary,
                            accentContainerColor = colors.tertiaryContainer
                        )
                    }
                } else {
                    Column {
                        // [Fitur baru, sweep-select] Hint singkat -- SATU kalimat, cukup sekali di atas list, supaya user tahu fiturnya ADA
                        // tanpa perlu menemukannya sendiri. [Batch 1.0.136] Tetap tampil saat mode seleksi, dengan teks cara menyapu
                        // (zona kotak centang) karena sapuan kini hanya mulai dari sana dan sisi lain tetap menggulir.
                        Text(
                            stringResource(if (selectionMode) R.string.activitylog_sweep_hint_selecting else R.string.activitylog_sweep_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                        // [Batch 1.0.69] Jarak atas LazyColumn dipakai ganda: padding layout DAN koreksi koordinat
                        // sentuhan (koordinat gestur relatif ke Box, `layoutInfo` relatif ke viewport LazyColumn).
                        val undoListTopPadding = 4.dp
                        val undoListState = rememberLazyListState()
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                // [Batch 1.0.136] Gestur sapuan ditulis ulang. Akar (video HP 1.0.135): (1) `detectDragGestures` di induk memakai pass Main,
                                // jadi LazyColumn (anak) mengonsumsi geseran vertikal lebih dulu dan sapuan TIDAK PERNAH mulai (jari malah menggulir daftar);
                                // (2) kunci `pointerInput(selectionMode)` me-restart gestur tepat saat tekan-lama menyalakan mode seleksi, sehingga jari
                                // yang masih menempel tidak dilacak, dan daftar melompat naik (kolom cari + tips disembunyikan) di bawah jari.
                                // Kini: pass Initial (induk melihat sentuhan sebelum anak), tidak dikunci ke selectionMode, dan baris yang dilewati
                                // dihitung sebagai RENTANG y (bukan satu titik) sehingga baris tidak terlewat saat jari cepat atau daftar melompat.
                                // Sapuan dimulai bila: (a) tekan-lama baru menyalakan mode seleksi lalu jari bergeser, atau (b) mode seleksi sudah aktif
                                // dan sentuhan mulai di zona [UNDO_SWEEP_ZONE] lalu bergeser vertikal. Sentuhan lain tidak dikonsumsi (gulir/ketuk normal).
                                .pointerInput(Unit) {
                                    val listTopPx = undoListTopPadding.toPx()
                                    val sweepZonePx = UNDO_SWEEP_ZONE.toPx()
                                    val slop = viewConfiguration.touchSlop
                                    val edgePx = UNDO_SWEEP_EDGE.toPx()
                                    val maxSpeedPx = UNDO_SWEEP_MAX_SPEED.toPx()
                                    // [Batch 1.0.137] Gulir otomatis: kecepatan (px per bingkai, negatif = ke atas) menurut kedekatan jari ke tepi atas/bawah
                                    // daftar. Hanya berisi nilai tak-nol selama sapuan berjalan; pada nol tidak ada pekerjaan berjalan (collectLatest).
                                    val edgeVelocity = MutableStateFlow(0f)
                                    var fingerY = 0f
                                    fun edgeVelocityFor(y: Float): Float {
                                        val h = size.height.toFloat()
                                        if (h <= edgePx * 2) return 0f
                                        return when {
                                            y < edgePx -> -maxSpeedPx * ((edgePx - y) / edgePx).coerceIn(0f, 1f)
                                            y > h - edgePx -> maxSpeedPx * ((y - (h - edgePx)) / edgePx).coerceIn(0f, 1f)
                                            else -> 0f
                                        }
                                    }
                                    // Id baris yang bersinggungan dengan rentang y [fromY, toY] (koordinat Box; `layoutInfo` relatif ke viewport LazyColumn).
                                    fun idsBetween(fromY: Float, toY: Float): List<String> {
                                        val lo = minOf(fromY, toY) - listTopPx
                                        val hi = maxOf(fromY, toY) - listTopPx
                                        return undoListState.layoutInfo.visibleItemsInfo
                                            .filter { it.offset + it.size > lo && it.offset <= hi }
                                            .mapNotNull { it.key as? String }
                                    }
                                    fun centerYOf(id: String): Float? =
                                        undoListState.layoutInfo.visibleItemsInfo
                                            .firstOrNull { it.key == id }
                                            ?.let { it.offset + it.size / 2f + listTopPx }
                                    fun applySweep(ids: List<String>) {
                                        if (ids.isEmpty()) return
                                        selectedIds = if (sweepAdding) selectedIds + ids else selectedIds - ids.toSet()
                                        if (selectedIds.isEmpty()) selectionMode = false
                                    }
                                    coroutineScope {
                                    launch {
                                        edgeVelocity.collectLatest { v ->
                                            while (v != 0f && selectionMode) {
                                                undoListState.scrollBy(v)
                                                // Baris yang baru bergeser ke bawah jari ikut dipilih/dibatalkan walau jari diam.
                                                applySweep(idsBetween(fingerY, fingerY))
                                                delay(UNDO_SWEEP_FRAME_MS)
                                            }
                                        }
                                    }
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                        val startedInSelection = selectionMode
                                        val fromSweepZone = startedInSelection && down.position.x <= sweepZonePx
                                        var sweeping = false
                                        var lastY = down.position.y
                                        try {
                                        while (true) {
                                            val event = awaitPointerEvent(PointerEventPass.Initial)
                                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                            if (!change.pressed) break
                                            if (!selectionMode) {
                                                // Mode seleksi berakhir di tengah gestur (semua baris dibatalkan): lepaskan; sentuhan kembali normal.
                                                sweeping = false
                                                edgeVelocity.value = 0f
                                                continue
                                            }
                                            if (!sweeping) {
                                                val canSweep = fromSweepZone || !startedInSelection
                                                if (!canSweep || abs(change.position.y - down.position.y) <= slop) continue
                                                sweeping = true
                                                if (fromSweepZone) {
                                                    // Arah (pilih vs batal-pilih) mengikuti status baris pertama yang disentuh.
                                                    val startId = idsBetween(down.position.y, down.position.y).firstOrNull()
                                                    if (startId != null) {
                                                        sweepAdding = startId !in selectedIds
                                                        applySweep(listOf(startId))
                                                    }
                                                } else {
                                                    // Tekan-lama baru menyalakan mode seleksi: baris yang ditekan sudah terpilih. Daftar sudah bergeser,
                                                    // jadi mulai dari posisi baris itu SEKARANG supaya baris di antaranya ikut terpilih.
                                                    sweepAdding = true
                                                    lastY = selectedIds.firstOrNull()?.let { centerYOf(it) } ?: down.position.y
                                                }
                                            }
                                            if (!selectionMode) continue // applySweep bisa mematikan mode seleksi
                                            val y = change.position.y
                                            applySweep(idsBetween(lastY, y))
                                            lastY = y
                                            fingerY = y
                                            edgeVelocity.value = edgeVelocityFor(y)
                                            change.consume() // cegah LazyColumn menggulir selama sapuan
                                        }
                                        } finally {
                                            edgeVelocity.value = 0f
                                        }
                                    }
                                    }
                                }
                        ) {
                            LazyColumn(
                                state = undoListState,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = undoListTopPadding)
                            ) {
                                items(filteredUndoable, key = { it.id }) { entry ->
                                    val isSelected = entry.id in selectedIds
                                    VaultCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem(fadeInSpec = null, fadeOutSpec = null)
                                            .combinedClickable(
                                                onClick = {
                                                    if (selectionMode) {
                                                        selectedIds = if (isSelected) selectedIds - entry.id else selectedIds + entry.id
                                                        if (selectedIds.isEmpty()) selectionMode = false
                                                    } else {
                                                        pendingUndo = entry
                                                    }
                                                },
                                                onLongClick = {
                                                    if (!selectionMode) {
                                                        selectionMode = true
                                                        selectedIds = setOf(entry.id)
                                                    }
                                                }
                                            )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                        ) {
                                            if (selectionMode) {
                                                Checkbox(
                                                    checked = isSelected,
                                                    onCheckedChange = {
                                                        selectedIds = if (isSelected) selectedIds - entry.id else selectedIds + entry.id
                                                        if (selectedIds.isEmpty()) selectionMode = false
                                                    },
                                                    colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                                                )
                                            }
                                            // [Batch 1.0.137] Badan kartu Undo memakai tata letak khusus ([UndoEntryBody]): nama (sampai DUA baris, Batch 1.0.134)
                                            // dan tombol Undo sejajar di atas, tujuan + waktu tepat di bawah nama (jarak [UNDO_BODY_GAP]). Dulu nama berada di
                                            // tengah baris setinggi 48dp sehingga jarak nama ke "Ke: ..." ~14dp (nama satu baris); percobaan menarik blok ke atas
                                            // (Batch 1.0.135, 8dp) membuat nama dua baris menempel ke "Ke:" (video HP 1.0.135) dan DIBATALKAN. Tinggi blok tombol
                                            // dikunci [UNDO_ACTION_HEIGHT] (48dp, sasaran sentuh tombol) dan tombol tetap di DALAM batas tata letak, jadi sentuhan
                                            // sampai ke tombol.
                                            UndoEntryBody(
                                                modifier = Modifier.weight(1f),
                                                showAction = !selectionMode,
                                                name = {
                                                    Text(
                                                        entry.fileName,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                action = {
                                                    TextButton(
                                                        onClick = { pendingUndo = entry },
                                                        enabled = !undoInFlight
                                                    ) { Text(stringResource(R.string.action_undo)) }
                                                },
                                                details = {
                                                    Column {
                                                        Text(
                                                            // [Fix 2026-08-17] Label ini SEBELUMNYA hardcode "PromptVault/<rule>/" untuk SEMUA entri; kini dibedakan
                                                            // menurut destUri: Shizuku (prefix palsu "shizuku://"), SAF (content://), dan lokal (path absolut).
                                                            text = when {
                                                                entry.destUri.startsWith("shizuku://") -> stringResource(R.string.activitylog_dest_shizuku_fmt, entry.ruleFolderName)
                                                                entry.destUri.startsWith("content://") -> stringResource(R.string.activitylog_dest_saf_fmt, entry.ruleFolderName)
                                                                else -> stringResource(R.string.activitylog_dest_local_fmt, entry.ruleFolderName)
                                                            },
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                        Text(formatter.format(Date(entry.timestampMillis)), style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }

    pendingUndo?.let { entry ->
        VaultActionSheet(
            title = stringResource(R.string.activitylog_undo_confirm_title),
            message = stringResource(R.string.activitylog_undo_confirm_message_fmt, entry.fileName),
            confirmLabel = stringResource(R.string.action_undo),
            onConfirm = {
                pendingUndo = null
                undoInFlight = true
                scope.launch {
                    // BUG lama diperbaiki (2026-08-07): sebelumnya snackbar "berhasil"
                    // SELALU muncul di sini terlepas hasil asli `onUndo` (fire-and-forget).
                    // Sekarang menunggu hasil ASLI & pesan sesuai kenyataan -- detail
                    // alasan gagal tetap ada di tab Log kalau user butuh tahu lebih
                    // spesifik.
                    val success = onUndo(entry)
                    undoInFlight = false
                    snackbarHostState.showSnackbar(
                        if (success) resources.getString(R.string.activitylog_undo_success_fmt, entry.fileName)
                        else resources.getString(R.string.activitylog_undo_failed_fmt, entry.fileName)
                    )
                }
            },
            onDismiss = { pendingUndo = null }
        )
    }

    // [Fitur baru 2026-08-17 -- sweep-select to undo] Konfirmasi BATCH,
    // pola sama persis dengan pendingUndo tunggal di atas (VaultActionSheet
    // yang sama, cuma pesan & aksi beda) -- supaya user tetap dapat 1
    // langkah konfirmasi terakhir sebelum banyak file sekaligus dipindahkan
    // balik, bukan langsung eksekusi begitu tombol top bar ditekan.
    pendingBatchUndo?.let { entries ->
        VaultActionSheet(
            title = stringResource(R.string.activitylog_batch_undo_title_fmt, entries.size),
            message = stringResource(R.string.activitylog_batch_undo_message_fmt, entries.size),
            confirmLabel = stringResource(R.string.activitylog_batch_undo_confirm),
            onConfirm = {
                pendingBatchUndo = null
                undoInFlight = true
                scope.launch {
                    val (success, failed) = onUndoMultiple(entries)
                    undoInFlight = false
                    exitSelectionMode()
                    snackbarHostState.showSnackbar(
                        if (failed == 0) resources.getString(R.string.activitylog_batch_undo_success_fmt, success)
                        else resources.getString(R.string.activitylog_batch_undo_partial_fmt, success, failed)
                    )
                }
            },
            onDismiss = { pendingBatchUndo = null }
        )
    }
}

/**
 * [Batch 1.0.76] Daftar pesan log + empty state + pencarian, dipakai DUA tab: "Log" (sortir file) dan "Pemulihan"
 * (pemindaian/pemulihan/impor rule). Isi dipindah apa adanya dari blok tab Log lama; hanya sumber [entries] dan teks
 * empty state yang jadi parameter.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LogEntryList(
    entries: List<ActivityLogEntry>,
    query: String,
    emptyTitle: String,
    emptyMessage: String,
    formatter: SimpleDateFormat
) {
    val colors = MaterialTheme.colorScheme
    val filteredLogEntries = remember(entries, query) {
        if (query.isBlank()) entries
        else entries.filter { it.message.contains(query, ignoreCase = true) }
    }
    Crossfade(targetState = filteredLogEntries.isEmpty(), label = "activityLogEmptyState", animationSpec = tween(220)) { isEmpty ->
        if (isEmpty) {
            if (entries.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.History,
                    title = emptyTitle,
                    message = emptyMessage,
                    accentColor = colors.tertiary,
                    accentContainerColor = colors.tertiaryContainer
                )
            } else {
                EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = stringResource(R.string.activitylog_no_results_title),
                    message = stringResource(R.string.activitylog_no_results_message_fmt, query),
                    accentColor = colors.tertiary,
                    accentContainerColor = colors.tertiaryContainer
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 8.dp)) {
                items(filteredLogEntries, key = { it.id }) { entry ->
                    // [Batch 1.0.83] Baris pemindahan file (SUCCESS + "->") sudah ditandai stempel SORTED, jadi teksnya netral
                    // (`onSurface`); warna level hanya untuk ringkasan scan, peringatan, dan galat. Dulu semua baris hijau
                    // tebal sehingga ringkasan scan tidak menonjol (video user).
                    val isSortedMove = entry.level == LogLevel.SUCCESS && entry.message.contains("->")
                    val entryColor = when {
                        isSortedMove -> colors.onSurface
                        else -> when (entry.level) {
                            LogLevel.SUCCESS -> colors.primary
                            LogLevel.WARNING -> colors.tertiary
                            LogLevel.ERROR -> colors.error
                            LogLevel.INFO -> colors.onSurfaceVariant
                        }
                    }
                    // [Batch 1.0.134] Pesan pemindahan (`"nama" -> tujuan`) dipecah jadi nama file dan "Ke: tujuan" di baris masing-masing; stempel
                    // SORTED pindah ke baris tanggal. Dulu stempel di samping kalimat menyisakan ~60% lebar sehingga kalimat patah di tengah
                    // ("-> folder / tujuan kustom/...") dan nama file panjang patah di tengah kata (video HP 1.0.133). Hanya tampilan: pesan asli
                    // (pencarian, salin) tidak berubah. Pesan lain tampil utuh, dilipat bila lebih dari empat baris.
                    val move = if (isSortedMove) parseSortedMoveMessage(entry.message) else null
                    VaultCard(modifier = Modifier.fillMaxWidth().animateItem(fadeInSpec = null, fadeOutSpec = null)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    formatter.format(Date(entry.timestampMillis)),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSortedMove) {
                                    SortedStamp()
                                }
                            }
                            if (move != null) {
                                Text(
                                    move.fileName,
                                    color = entryColor,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    stringResource(R.string.activitylog_dest_fmt, move.destination),
                                    color = colors.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            } else {
                                ExpandableLogMessage(entryId = entry.id, message = entry.message, color = entryColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Jumlah baris pesan log yang tampil sebelum dilipat; ringkasan scan (3 baris) dan ringkasan pemindaian rule (4 baris) muat utuh. */
private const val LOG_COLLAPSED_LINES = 4

/** Tinggi blok tombol Undo (= tinggi sasaran sentuh tombol). Dicadangkan juga saat tombol disembunyikan (mode seleksi) agar tinggi minimal sama. */
private val UNDO_ACTION_HEIGHT = 48.dp

/** Jarak nama file ke blok tujuan + waktu di kartu Undo (Batch 1.0.137). */
private val UNDO_BODY_GAP = 2.dp

/** Zona tepi atas/bawah daftar Undo tempat sapuan memicu gulir otomatis, kecepatan maksimum per bingkai, dan jeda antar bingkai (Batch 1.0.137). */
private val UNDO_SWEEP_EDGE = 64.dp
private val UNDO_SWEEP_MAX_SPEED = 10.dp
private const val UNDO_SWEEP_FRAME_MS = 16L

private enum class UndoSlot { Name, Action, Details }

/**
 * [Batch 1.0.137] Badan kartu Undo: [name] di kiri atas, [action] (tombol) di kanan sejajar vertikal dengan nama, [details] tepat di bawah
 * nama. Nama memakai lebar sisa setelah tombol; [details] selebar penuh. Tombol dipusatkan pada blok setinggi [UNDO_ACTION_HEIGHT] dan nama
 * dipusatkan di blok yang sama, tetapi [details] naik langsung ke bawah nama (bukan ke bawah blok 48dp). Seluruh anak tetap berada di dalam
 * batas tata letak ini, sehingga sentuhan tombol tidak terpotong. Saat [showAction] false (mode seleksi) nama memakai lebar penuh dan tinggi
 * minimal tetap [UNDO_ACTION_HEIGHT].
 */
@Composable
private fun UndoEntryBody(
    showAction: Boolean,
    name: @Composable () -> Unit,
    action: @Composable () -> Unit,
    details: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Layout(
        content = {
            Box(Modifier.layoutId(UndoSlot.Name)) { name() }
            if (showAction) Box(Modifier.layoutId(UndoSlot.Action)) { action() }
            Box(Modifier.layoutId(UndoSlot.Details)) { details() }
        },
        modifier = modifier
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val actionHeight = UNDO_ACTION_HEIGHT.roundToPx()
        val gap = UNDO_BODY_GAP.roundToPx()
        val actionPlaceable = measurables.firstOrNull { it.layoutId == UndoSlot.Action }
            ?.measure(Constraints(maxWidth = width))
        val namePlaceable = measurables.first { it.layoutId == UndoSlot.Name }
            .measure(Constraints(maxWidth = (width - (actionPlaceable?.width ?: 0)).coerceAtLeast(0)))
        val detailsPlaceable = measurables.first { it.layoutId == UndoSlot.Details }
            .measure(Constraints(maxWidth = width))
        val nameTop = ((actionHeight - namePlaceable.height) / 2).coerceAtLeast(0)
        val detailsTop = nameTop + namePlaceable.height + gap
        val height = maxOf(actionHeight, detailsTop + detailsPlaceable.height)
        layout(width, height) {
            namePlaceable.placeRelative(0, nameTop)
            if (actionPlaceable != null) {
                actionPlaceable.placeRelative(width - actionPlaceable.width, (actionHeight - actionPlaceable.height) / 2)
            }
            detailsPlaceable.placeRelative(0, detailsTop)
        }
    }
}

/**
 * [Batch 1.0.136] Lebar zona sapuan di tepi kiri kartu Undo (kotak centang + padding). Saat mode seleksi aktif, sentuhan yang MULAI di
 * zona ini lalu bergeser vertikal = sapuan pilih-banyak; sentuhan di luar zona tetap menggulir daftar (video HP 1.0.135: sapuan
 * dari mana pun selalu kalah oleh gulir LazyColumn sehingga tidak pernah memilih).
 */
private val UNDO_SWEEP_ZONE = 72.dp

/**
 * [Batch 1.0.134] Pesan log yang bisa dilipat. Pesan panjang (mis. hasil pemindaian rule di tab Pemulihan: ringkasan + satu baris per
 * file, sekitar 30 baris) dulu tampil utuh sebagai tembok teks di tiap kartu (video HP 1.0.133). Kini hanya [LOG_COLLAPSED_LINES] baris
 * pertama (ringkasan) yang tampil dan tautan "Selengkapnya"/"Ciutkan" muncul HANYA bila teks benar-benar terpotong. Keadaan lipat
 * disimpan per entri ([entryId]) selama kartu ada di komposisi; tidak perlu bertahan lewat rotasi (default = terlipat).
 */
@Composable
private fun ExpandableLogMessage(entryId: String, message: String, color: Color) {
    var expanded by remember(entryId) { mutableStateOf(false) }
    var overflows by remember(entryId) { mutableStateOf(false) }
    Text(
        message,
        color = color,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = if (expanded) Int.MAX_VALUE else LOG_COLLAPSED_LINES,
        // [Batch 1.0.135] Clip, bukan Ellipsis: pemotongan jatuh di batas baris, jadi "…" tampil janggal sesudah kalimat utuh
        // ("…duplikat antar file.…"). Tautan "Selengkapnya" sudah menandai ada teks lanjutan.
        overflow = TextOverflow.Clip,
        onTextLayout = { result -> if (!expanded) overflows = result.hasVisualOverflow }
    )
    if (overflows || expanded) {
        TextButton(onClick = { expanded = !expanded }) {
            Text(stringResource(if (expanded) R.string.activitylog_collapse else R.string.activitylog_expand))
        }
    }
}
