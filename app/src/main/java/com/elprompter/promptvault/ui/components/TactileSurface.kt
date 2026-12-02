package com.elprompter.promptvault.ui.components

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import com.elprompter.promptvault.ui.theme.DepthSize
import com.elprompter.promptvault.ui.theme.LocalDepthSpec
import com.elprompter.promptvault.ui.theme.TactileTokens
import com.elprompter.promptvault.ui.theme.VaultTheme
import com.elprompter.promptvault.ui.theme.depthInset
import com.elprompter.promptvault.ui.theme.depthOrnament
import com.elprompter.promptvault.ui.theme.depthPressInput
import com.elprompter.promptvault.ui.theme.depthRaised
import com.elprompter.promptvault.ui.theme.rememberDepthPress
import com.elprompter.promptvault.ui.theme.tinted
import com.elprompter.promptvault.data.ThemeStyleOption

/**
 * Batch 1.0.70: primitif permukaan SATU-SATUNYA app, kini bermesin kedalaman `ui/theme/Depth.kt` (port penuh Depth.kt VideoResizer) di SEMUA
 * gaya tema. Signature publik tetap (kecuali parameter lama `well`/`stackedCards*`, kini [card]) sehingga seluruh pemanggil otomatis ikut.
 * Menggantikan cabang per-gaya lama (Surface + border Neumorphism/Material3/Cupertino/Glass, sumur `insetWell`, efek kartu bertumpuk).
 *
 * - `recessed = true` tanpa `onClick` -> permukaan CEKUNG statis ([depthInset]): jalur tab, pegangan sheet.
 * - selain itu -> permukaan TIMBUL ([depthRaised]); dengan `onClick` ikut animasi tekan (timbul -> cekung, dibaca langsung dari sentuhan),
 *   dan `recessed` dinamis (mis. CTA `recessed = scanPressed`) ikut meleburkan ke cekung.
 * - Ukuran bayangan: [card] = LARGE (+ ornamen Cosmic/Forest); elevasi >= [TactileTokens.TactileElevationCta] = MEDIUM; selain itu SMALL.
 * - Warna: `color` = peran permukaan skema aktif -> badan netral tema ([LocalDepthSpec]); warna lain (aksen/kontainer semantik) -> badan berwarna itu
 *   dengan kontras teks terjaga (lihat `DepthSpec.tinted`).
 * - `border` eksplisit pemanggil tetap dihormati; tanpa itu tepi digambar bevel kedalaman.
 *
 * @param card kartu besar (VaultCard): bayangan LARGE + ornamen khas gaya.
 */
@Composable
fun TactileSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    color: Color = MaterialTheme.colorScheme.surface,
    elevation: Dp = TactileTokens.TactileElevationCard,
    recessed: Boolean = false,
    border: BorderStroke? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    card: Boolean = false,
    content: @Composable () -> Unit
) {
    val style = VaultTheme.style
    val scheme = MaterialTheme.colorScheme
    val baseSpec = LocalDepthSpec.current
    val contentColor = contentColorFor(color)
    val darkContent = contentColor.luminance() < DARK_CONTENT_LUMINANCE
    val neutral = scheme.isNeutralSurface(color)
    val spec = if (neutral) baseSpec else remember(baseSpec, color, darkContent) { baseSpec.tinted(color, darkContent) }
    val size = when {
        card -> DepthSize.LARGE
        elevation >= TactileTokens.TactileElevationCta -> DepthSize.MEDIUM
        else -> DepthSize.SMALL
    }
    val ornament = card && !recessed && (style == ThemeStyleOption.COSMIC_ORANGE || style == ThemeStyleOption.MIDNIGHT_FOREST)
    // Ornamen DI BELAKANG isi; `propagateMinConstraints = true` WAJIB (min-constraint Surface harus sampai ke isi, bila tidak isi menciut ke kiri-atas).
    val face: @Composable () -> Unit = if (ornament) {
        {
            Box(propagateMinConstraints = true) {
                Box(modifier = Modifier.matchParentSize().depthOrnament(style))
                content()
            }
        }
    } else {
        content
    }

    if (onClick == null) {
        val surface = if (recessed) modifier.depthInset(spec, shape, DepthSize.WELL) else modifier.depthRaised(spec, shape, size)
        Surface(
            modifier = surface,
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor,
            border = border,
            tonalElevation = ZERO,
            shadowElevation = ZERO,
            content = face
        )
    } else {
        val press = rememberDepthPress(interactionSource)
        // `recessed` dinamis (CTA `recessed = scanPressed`) ikut dilebur; dibaca saat MENGGAMBAR (tanpa rekomposisi per frame).
        val recess by animateFloatAsState(
            targetValue = if (recessed) 1f else 0f,
            animationSpec = tween(RECESS_ATTACK_MS, easing = LinearOutSlowInEasing),
            label = "tactileRecess"
        )
        // Sentuhan hanya dibaca saat aktif: permukaan nonaktif (mis. CTA saat memindai) tidak boleh tampak ditekan.
        val pressable = if (enabled) modifier.depthPressInput(press) else modifier
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = pressable.depthRaised(spec, shape, size, pressed = { maxOf(press.value, recess) }, prewarmPress = true),
            shape = shape,
            color = Color.Transparent,
            contentColor = contentColor,
            border = border,
            tonalElevation = ZERO,
            shadowElevation = ZERO,
            interactionSource = interactionSource,
            content = face
        )
    }
}

/** Durasi serang peleburan `recessed` dinamis (ms); selaras serang tekan langsung `Depth.kt`. */
private const val RECESS_ATTACK_MS = 40

/** Isi dengan luminans di bawah ini dianggap GELAP (mis. `onPrimary` di atas aksen terang): badan berwarna diterangkan, bukan digelapkan. */
private const val DARK_CONTENT_LUMINANCE = 0.5f

private val ZERO = Dp(0f)

/** Peran permukaan netral skema aktif (badan = spesifikasi netral tema); warna lain = permukaan berwarna semantik. */
private fun ColorScheme.isNeutralSurface(c: Color): Boolean =
    c == surface || c == surfaceVariant || c == surfaceContainer || c == surfaceContainerHigh ||
        c == surfaceContainerHighest || c == surfaceContainerLow || c == surfaceContainerLowest || c == background
