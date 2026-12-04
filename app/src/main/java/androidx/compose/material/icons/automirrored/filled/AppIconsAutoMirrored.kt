package androidx.compose.material.icons.automirrored.filled

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

// Ikon Material lokal pengganti `androidx.compose.material:material-icons-extended` (5 ikon yang dipakai app).
// Data path = SVG resmi google/material-design-icons (lisensi Apache 2.0, https://github.com/google/material-design-icons),
// varian `materialicons` (Filled) 24 px, dikonversi mekanis ke panggilan `PathBuilder` (pola yang sama dengan ikon bawaan Compose).
// Sengaja berada di package `androidx.compose.material.icons.automirrored.filled` supaya `import androidx.compose.material.icons.automirrored.filled.<Nama>`
// dan pemakaian `Icons.AutoMirrored.Filled.<Nama>` di seluruh UI TIDAK berubah. Tanpa dependensi `material-icons-extended`, R8 tidak perlu lagi
// membaca ribuan kelas ikon yang tidak terpakai (alasan: waktu build rilis, lihat CHANGELOG Batch 1.0.100).
// Bila `material-icons-extended` dipasang lagi: HAPUS berkas ini (nama yang sama akan bentrok).

private fun icon(name: String, build: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = true
    ).apply(build).build()

private fun ImageVector.Builder.shape(build: PathBuilder.() -> Unit) {
    path(fill = SolidColor(Color.Black), pathBuilder = build)
}

// compare_arrows: src/action/compare_arrows/materialicons/24px.svg
private val CompareArrowsVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("AutoMirrored.Filled.CompareArrows") {
        shape {
            moveTo(9.01f, 14f)
            horizontalLineTo(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(7.01f)
            verticalLineToRelative(3f)
            lineTo(13f, 15f)
            lineToRelative(-3.99f, -4f)
            verticalLineTo(14f)
            close()
            moveTo(14.99f, 13f)
            verticalLineToRelative(-3f)
            horizontalLineTo(22f)
            verticalLineTo(8f)
            horizontalLineToRelative(-7.01f)
            verticalLineTo(5f)
            lineTo(11f, 9f)
            lineTo(14.99f, 13f)
            close()
        }
    }
}

val Icons.AutoMirrored.Filled.CompareArrows: ImageVector get() = CompareArrowsVector

// help_outline: src/action/help_outline/materialicons/24px.svg
private val HelpOutlineVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("AutoMirrored.Filled.HelpOutline") {
        shape {
            moveTo(11f, 18f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveToRelative(1f, -16f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveToRelative(0f, 18f)
            curveToRelative(-4.41f, 0f, -8f, -3.59f, -8f, -8f)
            reflectiveCurveToRelative(3.59f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.59f, 8f, 8f)
            reflectiveCurveToRelative(-3.59f, 8f, -8f, 8f)
            close()
            moveToRelative(0f, -14f)
            curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
            horizontalLineToRelative(2f)
            curveToRelative(0f, -1.1f, 0.9f, -2f, 2f, -2f)
            reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
            curveToRelative(0f, 2f, -3f, 1.75f, -3f, 5f)
            horizontalLineToRelative(2f)
            curveToRelative(0f, -2.25f, 3f, -2.5f, 3f, -5f)
            curveToRelative(0f, -2.21f, -1.79f, -4f, -4f, -4f)
            close()
        }
    }
}

val Icons.AutoMirrored.Filled.HelpOutline: ImageVector get() = HelpOutlineVector

// playlist_add: src/av/playlist_add/materialicons/24px.svg
private val PlaylistAddVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("AutoMirrored.Filled.PlaylistAdd") {
        shape {
            moveTo(14f, 10f)
            horizontalLineTo(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(11f)
            verticalLineTo(10f)
            close()
            moveTo(14f, 6f)
            horizontalLineTo(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(11f)
            verticalLineTo(6f)
            close()
            moveTo(18f, 14f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-2f)
            horizontalLineTo(18f)
            close()
            moveTo(3f, 16f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(-2f)
            horizontalLineTo(3f)
            verticalLineTo(16f)
            close()
        }
    }
}

val Icons.AutoMirrored.Filled.PlaylistAdd: ImageVector get() = PlaylistAddVector

// rule: src/action/rule/materialicons/24px.svg
private val RuleVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("AutoMirrored.Filled.Rule") {
        shape {
            moveTo(16.54f, 11f)
            lineTo(13f, 7.46f)
            lineToRelative(1.41f, -1.41f)
            lineToRelative(2.12f, 2.12f)
            lineToRelative(4.24f, -4.24f)
            lineToRelative(1.41f, 1.41f)
            lineTo(16.54f, 11f)
            close()
            moveTo(11f, 7f)
            horizontalLineTo(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(9f)
            verticalLineTo(7f)
            close()
            moveTo(21f, 13.41f)
            lineTo(19.59f, 12f)
            lineTo(17f, 14.59f)
            lineTo(14.41f, 12f)
            lineTo(13f, 13.41f)
            lineTo(15.59f, 16f)
            lineTo(13f, 18.59f)
            lineTo(14.41f, 20f)
            lineTo(17f, 17.41f)
            lineTo(19.59f, 20f)
            lineTo(21f, 18.59f)
            lineTo(18.41f, 16f)
            lineTo(21f, 13.41f)
            close()
            moveTo(11f, 15f)
            horizontalLineTo(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(9f)
            verticalLineTo(15f)
            close()
        }
    }
}

val Icons.AutoMirrored.Filled.Rule: ImageVector get() = RuleVector

// undo: src/content/undo/materialicons/24px.svg
private val UndoVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("AutoMirrored.Filled.Undo") {
        shape {
            moveTo(12.5f, 8f)
            curveToRelative(-2.65f, 0f, -5.05f, 0.99f, -6.9f, 2.6f)
            lineTo(2f, 7f)
            verticalLineToRelative(9f)
            horizontalLineToRelative(9f)
            lineToRelative(-3.62f, -3.62f)
            curveToRelative(1.39f, -1.16f, 3.16f, -1.88f, 5.12f, -1.88f)
            curveToRelative(3.54f, 0f, 6.55f, 2.31f, 7.6f, 5.5f)
            lineToRelative(2.37f, -0.78f)
            curveTo(21.08f, 11.03f, 17.15f, 8f, 12.5f, 8f)
            close()
        }
    }
}

val Icons.AutoMirrored.Filled.Undo: ImageVector get() = UndoVector
