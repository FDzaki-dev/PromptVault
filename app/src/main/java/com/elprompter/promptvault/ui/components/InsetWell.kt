package com.elprompter.promptvault.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.ui.theme.InsetWellTokens

/**
 * [Batch 1.0.33] Lapisan sumur/cekung: bayangan dalam arah cahaya (atas/kiri, meluruh 3 titik supaya
 * terasa seperti penumbra, bukan garis keras), rim terang bibir sumur (bawah/kanan), dan alas yang
 * menerang pelan ke kanan-bawah. Dipasang di BELAKANG konten Surface (sudah ter-clip ke bentuk
 * Surface, jadi sudut membulat otomatis benar) -- lihat `TactileSurface`.
 *
 * Murah: 5 `drawRect` bergradien kecil, tanpa blur/RenderEffect/offscreen layer. Brush dan ukuran
 * dihitung di `drawWithCache` (hanya saat ukuran berubah); gambarnya masuk display list sekali.
 * Parameter dari [InsetWellTokens.profile] sehingga kekuatan efek berbeda per gaya tema.
 * [depthScale] (default 1) menskalakan kedalaman profil bila dibutuhkan; kartu memakai [InsetWellTokens.cardProfile].
 */
internal fun Modifier.insetWell(profile: InsetWellTokens.Profile, depthScale: Float = 1f): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val depth = InsetWellTokens.effectiveDepthPx(profile.depthDp.dp.toPx() * depthScale, w, h)
    if (depth <= 0f) {
        onDrawBehind { }
    } else {
        val rim = InsetWellTokens.rimDepthPx(depth)
        val dark = profile.shadowAlpha
        val top = Brush.verticalGradient(
            0f to Color.Black.copy(alpha = dark),
            0.35f to Color.Black.copy(alpha = dark * 0.45f),
            1f to Color.Transparent,
            startY = 0f,
            endY = depth
        )
        val left = Brush.horizontalGradient(
            0f to Color.Black.copy(alpha = dark),
            0.35f to Color.Black.copy(alpha = dark * 0.45f),
            1f to Color.Transparent,
            startX = 0f,
            endX = depth
        )
        val bottom = Brush.verticalGradient(
            0f to Color.Transparent,
            1f to Color.White.copy(alpha = profile.rimAlpha),
            startY = h - rim,
            endY = h
        )
        val right = Brush.horizontalGradient(
            0f to Color.Transparent,
            1f to Color.White.copy(alpha = profile.rimAlpha),
            startX = w - rim,
            endX = w
        )
        val floor = Brush.linearGradient(
            0f to Color.Transparent,
            1f to Color.White.copy(alpha = profile.floorLiftAlpha),
            start = Offset.Zero,
            end = Offset(w, h)
        )
        onDrawBehind {
            drawRect(brush = floor)
            drawRect(brush = top, size = Size(w, depth))
            drawRect(brush = left, size = Size(depth, h))
            drawRect(brush = bottom, topLeft = Offset(0f, h - rim), size = Size(w, rim))
            drawRect(brush = right, topLeft = Offset(w - rim, 0f), size = Size(rim, h))
        }
    }
}
