package com.elprompter.promptvault.ui.components

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativePaint
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.ui.theme.InsetWellTokens

/**
 * Lapisan sumur/cekung di BELAKANG konten Surface (cahaya kiri-atas): bayangan dalam gelap di tepi
 * atas/kiri, rim terang bibir sumur di tepi bawah/kanan, alas menerang pelan ke kanan-bawah.
 * Pemanggil WAJIB sudah me-clip ke [shape] (Surface M3 dan `clip()` melakukannya); fungsi ini tidak clip sendiri.
 *
 * [Batch 1.0.46] Jalur blur di bawah TIDAK aktif: [InsetWellTokens.BLUR_MIN_SDK] = 99, jadi semua perangkat memakai
 * jalur gradien (blur di device hanya menambah lag tanpa beda tampilan).
 *
 * [Batch 1.0.44] API 31+ (kini mati): bayangan dalam dan rim = bingkai (persegi luar dikurangi [shape] yang digeser)
 * diburamkan dengan `BlurMaskFilter`, jadi penumbra halus dan mengikuti sudut membulat. Di bawah API 31:
 * 5 `drawRect` bergradien (jalur 1.0.33-1.0.35). Path, paint, dan brush dihitung di `drawWithCache`
 * (hanya saat ukuran/shape/profil berubah). Kekuatan dari [InsetWellTokens.profile]/[InsetWellTokens.cardProfile];
 * [depthScale] (default 1) menskalakan kedalaman profil.
 */
internal fun Modifier.insetWell(
    profile: InsetWellTokens.Profile,
    shape: Shape = RectangleShape,
    depthScale: Float = 1f
): Modifier = this.drawWithCache {
    val depth = InsetWellTokens.effectiveDepthPx(profile.depthDp.dp.toPx() * depthScale, size.width, size.height)
    when {
        depth <= 0f -> onDrawBehind { }
        Build.VERSION.SDK_INT >= InsetWellTokens.BLUR_MIN_SDK -> blurredWell(profile, shape, depth)
        else -> bandedWell(profile, depth)
    }
}

/** Jalur API 31+: dua bingkai buram (rim terang lalu bayangan gelap di atasnya) + alas menerang. */
private fun CacheDrawScope.blurredWell(profile: InsetWellTokens.Profile, shape: Shape, depth: Float): DrawResult {
    val w = size.width
    val h = size.height
    val base = shape.createOutline(size, layoutDirection, this).toPath()
    val margin = InsetWellTokens.frameMarginPx(depth)
    val shadowShift = InsetWellTokens.shadowOffsetPx(depth)
    val rimShift = InsetWellTokens.rimOffsetPx(depth)
    val shadowFrame = frameAround(base, shadowShift, shadowShift, w, h, margin)
    val rimFrame = frameAround(base, -rimShift, -rimShift, w, h, margin)
    val shadowPaint = blurPaint(
        Color.Black.copy(alpha = InsetWellTokens.blurShadowAlpha(profile.shadowAlpha)),
        InsetWellTokens.shadowBlurPx(depth)
    )
    val rimPaint = blurPaint(
        Color.White.copy(alpha = InsetWellTokens.blurRimAlpha(profile.rimAlpha)),
        InsetWellTokens.rimBlurPx(depth)
    )
    val floor = Brush.linearGradient(
        0f to Color.Transparent,
        1f to Color.White.copy(alpha = profile.floorLiftAlpha),
        start = Offset.Zero,
        end = Offset(w, h)
    )
    return onDrawBehind {
        drawRect(brush = floor)
        drawIntoCanvas { canvas ->
            canvas.drawPath(rimFrame, rimPaint)
            canvas.drawPath(shadowFrame, shadowPaint)
        }
    }
}

/** Jalur di bawah API 31 (dan cadangan): 5 `drawRect` bergradien, tanpa blur. Perilaku identik Batch 1.0.35. */
private fun CacheDrawScope.bandedWell(profile: InsetWellTokens.Profile, depth: Float): DrawResult {
    val w = size.width
    val h = size.height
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
    return onDrawBehind {
        drawRect(brush = floor)
        drawRect(brush = top, size = Size(w, depth))
        drawRect(brush = left, size = Size(depth, h))
        drawRect(brush = bottom, topLeft = Offset(0f, h - rim), size = Size(w, rim))
        drawRect(brush = right, topLeft = Offset(w - rim, 0f), size = Size(rim, h))
    }
}

/** Outline bentuk -> [Path] (Rectangle/Rounded/Generic), supaya bingkai mengikuti sudut shape apa pun. */
private fun Outline.toPath(): Path = when (this) {
    is Outline.Rectangle -> Path().apply { addRect(rect) }
    is Outline.Rounded -> Path().apply { addRoundRect(roundRect) }
    is Outline.Generic -> path
}

/**
 * Bingkai even-odd: persegi luar (lebih besar [margin] dari elemen) dikurangi [base] yang digeser ([dx], [dy]).
 * Bagian bingkai yang jatuh di dalam bentuk = pita di sisi yang berlawanan dengan arah geser.
 */
private fun frameAround(base: Path, dx: Float, dy: Float, w: Float, h: Float, margin: Float): Path = Path().apply {
    fillType = PathFillType.EvenOdd
    addRect(Rect(-margin, -margin, w + margin, h + margin))
    addPath(base, Offset(dx, dy))
}

/**
 * Cat isi dengan `BlurMaskFilter` NORMAL; [blurPx] > 0 dijamin token ([InsetWellTokens.MIN_BLUR_PX]).
 * [Batch 1.0.65] `Paint.asFrameworkPaint()` deprecated sejak Compose 1.11 dan menjadi ERROR di 1.13 (CI run 302); pengganti resmi = `Paint.nativePaint`.
 */
private fun blurPaint(color: Color, blurPx: Float): Paint = Paint().apply {
    isAntiAlias = true
    this.color = color
    nativePaint.maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
}
