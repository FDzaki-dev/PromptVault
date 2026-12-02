package com.elprompter.promptvault.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.ui.theme.TactileTokens

/**
 * Permukaan kartu utama app. Struktur wrap-content dipertahankan (kartu TIDAK BOLEH merebut sisa tinggi layar, lihat Insiden #3 lama di
 * PROJECT_STATE.md). `color` = `colorScheme.surfaceContainer` (peran M3 baku untuk kartu).
 *
 * Batch 1.0.70: kartu kini TIMBUL (mesin kedalaman `Depth.kt`, bayangan LARGE + ornamen Cosmic/Forest lewat `TactileSurface(card = true)`),
 * menggantikan sumur (`well`) dan efek kartu bertumpuk Neumorphism lama. Jarak vertikal 4dp ditambahkan di sekeliling kartu: sorot terang kartu
 * di bawah (offset -8dp ke kiri-atas) kalau tidak akan jatuh di tepi bawah kartu di atasnya pada daftar rapat (`spacedBy(4.dp)`).
 */
@Composable
fun VaultCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    TactileSurface(
        modifier = modifier.padding(vertical = 4.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        elevation = TactileTokens.TactileElevationCard,
        card = true,
        content = content
    )
}
