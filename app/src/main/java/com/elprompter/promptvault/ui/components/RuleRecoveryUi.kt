package com.elprompter.promptvault.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.R
import com.elprompter.promptvault.util.RuleRecoveryScanner
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * [Batch 1.0.31] Banner di layar Kelola Rule: ada rule di file penyimpanan (Documents atau folder
 * pilihan) yang belum ada di aplikasi. Hanya menawarkan; tidak menambah apa pun sebelum user
 * meninjau dan memilih lewat [RuleRecoveryDialog].
 */
@Composable
fun RuleRecoveryBanner(
    count: Int,
    onReview: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    TactileSurface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.primaryContainer
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                stringResource(R.string.recovery_banner_fmt, count),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimaryContainer
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.recovery_banner_dismiss)) }
                TextButton(onClick = onReview) {
                    Text(stringResource(R.string.recovery_banner_review), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * [Batch 1.0.31] Daftar rule yang bisa dipulihkan, masing-masing dengan kotak centang. Rule yang
 * pattern-nya sama dengan rule di aplikasi (nama folder beda) tidak dicentang otomatis. [onRestore]
 * menerima id rule yang dicentang; penambahannya TIDAK menimpa rule yang sudah ada.
 */
@Composable
fun RuleRecoveryDialog(
    result: RuleRecoveryScanner.ScanResult,
    onRestore: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val candidates = result.candidates
    var selected by remember(candidates) {
        mutableStateOf(candidates.filter { it.conflictFolder == null }.map { it.rule.id }.toSet())
    }
    val allSelected = candidates.isNotEmpty() && selected.size == candidates.size
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()) }
    VaultAlertDialog(
        title = stringResource(R.string.recovery_dialog_title),
        dismissLabel = stringResource(R.string.recovery_close),
        onDismissRequest = onDismiss
    ) {
        Text(stringResource(R.string.recovery_dialog_intro), style = MaterialTheme.typography.bodySmall)
        if (result.damagedFiles > 0) {
            Text(
                stringResource(R.string.recovery_damaged_note_fmt, result.damagedFiles),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (result.limitReached) {
            Text(stringResource(R.string.recovery_limit_note), style = MaterialTheme.typography.bodySmall)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { selected = if (allSelected) emptySet() else candidates.map { it.rule.id }.toSet() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = allSelected,
                onCheckedChange = { selected = if (it) candidates.map { c -> c.rule.id }.toSet() else emptySet() },
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
            )
            Text(stringResource(R.string.recovery_select_all), style = MaterialTheme.typography.titleSmall)
        }
        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
            items(candidates, key = { it.rule.id }) { candidate ->
                RecoveryCandidateRow(
                    candidate = candidate,
                    dateText = dateFormat.format(Date(candidate.sourceModifiedMillis)),
                    checked = candidate.rule.id in selected,
                    onCheckedChange = { checked ->
                        selected = if (checked) selected + candidate.rule.id else selected - candidate.rule.id
                    }
                )
            }
        }
        Button(
            onClick = { onRestore(selected) },
            enabled = selected.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.recovery_confirm_fmt, selected.size))
        }
    }
}

@Composable
private fun RecoveryCandidateRow(
    candidate: RuleRecoveryScanner.Candidate,
    dateText: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = colors.primary)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                candidate.rule.folderName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                candidate.rule.pattern,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val sourceRes = if (candidate.sourceDamaged) R.string.recovery_source_damaged_fmt else R.string.recovery_source_fmt
            Text(
                stringResource(sourceRes, candidate.sourceName, dateText),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            candidate.conflictFolder?.let { folder ->
                Text(
                    stringResource(R.string.recovery_conflict_fmt, folder),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.error
                )
            }
        }
    }
}
