package com.elprompter.promptvault.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.data.ThemeStyleOption
import com.elprompter.promptvault.ui.theme.CupertinoTokens
import com.elprompter.promptvault.ui.theme.VaultTheme

/**
 * Pengganti AlertDialog kotak di tengah layar -- muncul dari bawah sebagai
 * action sheet. Untuk konfirmasi aksi (hapus, undo, dsb) yang butuh
 * perhatian penuh tapi tetap terasa ringan, bukan modal yang "mengunci" layar.
 * containerColor pakai surfaceVariant (lapisan "terangkat") supaya sheet
 * terasa mengambang di atas layar, terutama kontras jelas di dark mode.
 *
 * v8.0.0 -- Glassmorphism -> Material 3 murni: grabber pill tetap bentuk
 * cekung di tengah-atas ([TactileSurface] `recessed = true`, isi
 * `colorScheme.surfaceContainerLowest`, peran M3 baku) -- pola drag-handle
 * standar, sekarang lewat primitif Surface M3 yang sama dengan seluruh app.
 *
 * (v8.31.3, "masih lanjut" -- perluasan gaya Cupertino) Tombol aksi sekarang
 * BERCABANG per `VaultTheme.style`: gaya lain TETAP `Button`+`OutlinedButton`
 * filled (0 berubah). Khusus CUPERTINO (rename dari HYBRID di v8.31.4):
 * pola actionsheet Cupertino asli -- `TextButton` polos (BUKAN filled)
 * dipisah `HorizontalDivider` hairline ([CupertinoTokens]), destructive
 * merah TANPA background solid, cancel bold terpisah di baris paling
 * bawah. iOS `UIAlertController` (style `.actionSheet`) historisnya SELALU
 * begini -- tombol filled solid ala Material adalah bahasa visual
 * Material, bukan Cupertino.
 *
 * [Fitur baru, permintaan eksplisit user 2026-08-27] Aksi ke-3 opsional
 * (`neutralLabel`/`onNeutral`, default `null`) -- pola Apple standar utk
 * sheet "ada perubahan belum disimpan" (mis. Notes/Mail: Delete Draft/
 * Save Draft/Cancel). Urutan baku iOS diikuti persis: [destructive] ->
 * [netral/regular] -> [cancel paling bawah]. Kalau `neutralLabel`/
 * `onNeutral` TIDAK dipass (default `null`, kondisi 5 dari 6 pemanggil
 * project ini saat ditulis), sheet render 100% IDENTIK dgn sebelumnya --
 * 0 divider/tombol tambahan, 0 pemanggil lama yang perlu diubah.
 * Warna netral pakai `colors.primary` (beda dari destructive `colors.error`
 * & cancel `colors.onSurfaceVariant`) supaya 3 aksi tetap kebeda jelas
 * tanpa nambah token warna baru.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultActionSheet(
    title: String,
    message: String,
    confirmLabel: String = "Lanjutkan",
    dismissLabel: String = "Batal",
    isDestructive: Boolean = false,
    neutralLabel: String? = null,
    onNeutral: (() -> Unit)? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    // [Batch 1.0.66] `rememberModalBottomSheetState()` deprecated di material3 1.5.0 (Compose 1.13);
    // pengganti resmi `rememberBottomSheetState`. Anchor PartiallyExpanded SENGAJA tidak diaktifkan:
    // API lama otomatis membuangnya untuk sheet pendek (< setengah layar), jadi sheet konfirmasi ini
    // tetap langsung terbuka setinggi isinya, sama seperti sebelumnya.
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val isCupertino = VaultTheme.style == ThemeStyleOption.CUPERTINO
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceVariant,
        // tonalElevation=0 -- sheet tetap terbaca sbg permukaan neumorphic
        // tenang di atas AMOLED, bukan panel Material solid dgn tonal tint.
        // Catatan: ModalBottomSheet pada material3-bom 2024.06.00 tidak
        // memiliki parameter shadowElevation (hanya Surface yang punya).
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TactileSurface(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp),
                shape = RoundedCornerShape(50),
                color = colors.surfaceContainerLowest,
                recessed = true,
                content = {}
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)

            if (isCupertino) {
                HorizontalDivider(
                    modifier = Modifier.padding(top = 8.dp),
                    thickness = CupertinoTokens.HairlineWidth,
                    color = CupertinoTokens.hairlineColor()
                )
                TextButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirm()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        confirmLabel,
                        color = if (isDestructive) colors.error else colors.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                HorizontalDivider(thickness = CupertinoTokens.HairlineWidth, color = CupertinoTokens.hairlineColor())
                if (neutralLabel != null && onNeutral != null) {
                    TextButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNeutral()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(neutralLabel, color = colors.primary, fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(thickness = CupertinoTokens.HairlineWidth, color = CupertinoTokens.hairlineColor())
                }
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text(dismissLabel, color = colors.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirm()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDestructive) colors.error else colors.primary,
                        contentColor = if (isDestructive) colors.onError else colors.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) { Text(confirmLabel) }

                if (neutralLabel != null && onNeutral != null) {
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNeutral()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(neutralLabel) }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(dismissLabel) }
            }
        }
    }
}
