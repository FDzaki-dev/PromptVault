package com.elprompter.promptvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.R
import com.elprompter.promptvault.data.Rule
import com.elprompter.promptvault.ui.theme.DepthSize
import com.elprompter.promptvault.ui.theme.LocalDepthSpec
import com.elprompter.promptvault.ui.theme.depthInset

private val PatternChipShape = RoundedCornerShape(6.dp)
private val TouchTarget = 48.dp
private val BadgeMinSize = 36.dp
private val BadgePadding = 8.dp
private const val DISABLED_RULE_ALPHA = 0.72f
private const val DISABLED_CONTROL_ALPHA = 0.38f
private const val SWITCH_ACCENT_MUTE = 0.25f
private const val CHIP_TINT_ALPHA = 0.08f
private const val DIVIDER_ALPHA = 0.25f

/**
 * Kartu satu rule di daftar Kelola Rule. Dua zona: kepala (lencana prioritas, nama folder, pola dalam chip monospace,
 * saklar aktif di kanan) dan bilah aksi di bawah garis tipis (naik/turun di kiri, ubah/hapus di kanan). Rule nonaktif
 * ditampilkan sedikit redup. Semua kontrol interaktif tetap berhitbox minimum 48dp. Wrap-content, tanpa `fillMaxSize`.
 *
 * Batch 1.0.86: tidak ada elemen yang "berpendar" lagi. Lencana prioritas = lekuk cekung netral (bahasa kedalaman yang sama dengan jalur
 * saklar), angka berwarna teks biasa; keadaan aktif dibawa HANYA oleh saklar, yang isinya diredam sedikit dari warna aksen penuh.
 */
@Composable
fun RuleCard(
    rule: Rule,
    priority: Int,
    hasOverlapWarning: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    VaultCard(modifier = modifier.fillMaxWidth()) {
        Column {
            RuleCardHeader(
                rule = rule,
                priority = priority,
                hasOverlapWarning = hasOverlapWarning,
                onToggleEnabled = onToggleEnabled
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = DIVIDER_ALPHA)
            )
            RuleCardActions(
                canMoveUp = canMoveUp,
                canMoveDown = canMoveDown,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
    }
}

/** Kepala kartu: lencana prioritas | nama folder + pola (+ pengecualian, peringatan tumpang tindih) | saklar aktif. */
@Composable
private fun RuleCardHeader(
    rule: Rule,
    priority: Int,
    hasOverlapWarning: Boolean,
    onToggleEnabled: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val contentAlpha = if (rule.enabled) 1f else DISABLED_RULE_ALPHA
    val switchAccent = lerp(colors.primary, colors.surface, SWITCH_ACCENT_MUTE)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PriorityBadge(priority = priority, active = rule.enabled)
        // maxLines + overflow: nama/pola panjang tidak boleh memaksa kartu melebar (UI-03); casing asli dipertahankan (UI-14).
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                rule.folderName,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface.copy(alpha = contentAlpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                rule.pattern,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                color = colors.onSurfaceVariant.copy(alpha = contentAlpha),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .background(colors.onSurface.copy(alpha = CHIP_TINT_ALPHA), PatternChipShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
            if (rule.excludePattern.isNotBlank()) {
                Text(
                    stringResource(R.string.rule_card_exclude_prefix, rule.excludePattern),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = colors.onSurfaceVariant.copy(alpha = contentAlpha),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (hasOverlapWarning) {
                Text(
                    stringResource(R.string.rule_card_overlap_warning),
                    color = colors.tertiary,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        TactileSwitch(
            checked = rule.enabled,
            onCheckedChange = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggleEnabled(it)
            },
            accentColor = switchAccent
        )
    }
}

/**
 * Lencana bulat bernomor urutan prioritas: lekuk cekung ([depthInset], ukuran SMALL seperti jalur saklar) dengan angka berwarna teks biasa.
 * Tanpa warna aksen/tint: keadaan aktif ditunjukkan saklar, bukan lencana. Rule nonaktif = angka sedikit redup. Angka 2 digit melebarkan
 * lencana jadi pil. Teks dibaca TalkBack lewat string "PRIORITAS #n", bukan angka polos.
 */
@Composable
private fun PriorityBadge(priority: Int, active: Boolean) {
    val spec = LocalDepthSpec.current
    val description = stringResource(R.string.rule_card_priority_label, priority)
    val numberAlpha = if (active) 1f else DISABLED_RULE_ALPHA
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = BadgeMinSize, minHeight = BadgeMinSize)
            .depthInset(spec, CircleShape, DepthSize.SMALL)
            .padding(horizontal = BadgePadding)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(
            priority.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = numberAlpha)
        )
    }
}

/** Bilah aksi: kelompok urutan (naik/turun) di kiri, kelompok ubah/hapus di kanan. */
@Composable
private fun RuleCardActions(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val activeMove = colors.primary
    val inactiveMove = colors.onSurfaceVariant.copy(alpha = DISABLED_CONTROL_ALPHA)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row {
            ActionIcon(
                icon = Icons.Filled.KeyboardArrowUp,
                description = stringResource(R.string.rule_card_move_up_cd),
                tint = if (canMoveUp) activeMove else inactiveMove,
                enabled = canMoveUp,
                onClick = onMoveUp
            )
            ActionIcon(
                icon = Icons.Filled.KeyboardArrowDown,
                description = stringResource(R.string.rule_card_move_down_cd),
                tint = if (canMoveDown) activeMove else inactiveMove,
                enabled = canMoveDown,
                onClick = onMoveDown
            )
        }
        Row {
            ActionIcon(
                icon = Icons.Filled.Edit,
                description = stringResource(R.string.action_edit),
                tint = colors.onSurfaceVariant,
                enabled = true,
                onClick = onEdit
            )
            ActionIcon(
                icon = Icons.Filled.Delete,
                description = stringResource(R.string.action_delete),
                tint = colors.onSurfaceVariant,
                enabled = true,
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun ActionIcon(
    icon: ImageVector,
    description: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.sizeIn(minWidth = TouchTarget, minHeight = TouchTarget)
    ) {
        Icon(icon, contentDescription = description, tint = tint)
    }
}
