package com.elprompter.promptvault.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.elprompter.promptvault.ui.theme.DepthSwitchBody
import com.elprompter.promptvault.ui.theme.depthPressInput
import com.elprompter.promptvault.ui.theme.rememberDepthPress

/**
 * Switch tactile -- pengganti `Switch` Material3 polos.
 *
 * Batch 1.0.70: visual = [DepthSwitchBody] (`Depth.kt`): jalur CEKUNG berisi aksen yang "menyala" dari kiri sampai kenop, kenop TIMBUL yang
 * bergeser dan masuk ke dalam saat disentuh. Menggantikan dua `TactileSurface` bersarang (jalur+kenop yang bergantian timbul/cekung per ON/OFF).
 * ON/OFF tetap tidak bergantung pada kedalaman saja: posisi kenop kiri/kanan + isi aksen jadi penanda kedua (Accessibility).
 *
 * UI-04: hitbox (toggleable) TERPISAH dari ukuran visual (60x34dp) -- wrapper luar minimum 48dp x 48dp, visual di-center.
 */
@Composable
fun TactileSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val press = rememberDepthPress(interactionSource)
    Box(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.Center
    ) {
        DepthSwitchBody(
            checked = checked,
            press = press,
            modifier = Modifier.depthPressInput(press),
            accent = accentColor
        )
    }
}
