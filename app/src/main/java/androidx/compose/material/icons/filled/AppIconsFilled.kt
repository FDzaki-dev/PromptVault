package androidx.compose.material.icons.filled

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

// Ikon Material lokal pengganti `androidx.compose.material:material-icons-extended` (16 ikon yang dipakai app).
// Data path = SVG resmi google/material-design-icons (lisensi Apache 2.0, https://github.com/google/material-design-icons),
// varian `materialicons` (Filled) 24 px, dikonversi mekanis ke panggilan `PathBuilder` (pola yang sama dengan ikon bawaan Compose).
// Sengaja berada di package `androidx.compose.material.icons.filled` supaya `import androidx.compose.material.icons.filled.<Nama>`
// dan pemakaian `Icons.Filled.<Nama>` di seluruh UI TIDAK berubah. Tanpa dependensi `material-icons-extended`, R8 tidak perlu lagi
// membaca ribuan kelas ikon yang tidak terpakai (alasan: waktu build rilis, lihat CHANGELOG Batch 1.0.100).
// Bila `material-icons-extended` dipasang lagi: HAPUS berkas ini (nama yang sama akan bentrok).

private fun icon(name: String, build: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = false
    ).apply(build).build()

private fun ImageVector.Builder.shape(build: PathBuilder.() -> Unit) {
    path(fill = SolidColor(Color.Black), pathBuilder = build)
}

// archive: src/content/archive/materialicons/24px.svg
private val ArchiveVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.Archive") {
        shape {
            moveTo(20.54f, 5.23f)
            lineToRelative(-1.39f, -1.68f)
            curveTo(18.88f, 3.21f, 18.47f, 3f, 18f, 3f)
            horizontalLineTo(6f)
            curveToRelative(-0.47f, 0f, -0.88f, 0.21f, -1.16f, 0.55f)
            lineTo(3.46f, 5.23f)
            curveTo(3.17f, 5.57f, 3f, 6.02f, 3f, 6.5f)
            verticalLineTo(19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(6.5f)
            curveToRelative(0f, -0.48f, -0.17f, -0.93f, -0.46f, -1.27f)
            close()
            moveTo(12f, 17.5f)
            lineTo(6.5f, 12f)
            horizontalLineTo(10f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(3.5f)
            lineTo(12f, 17.5f)
            close()
            moveTo(5.12f, 5f)
            lineToRelative(0.81f, -1f)
            horizontalLineToRelative(12f)
            lineToRelative(0.94f, 1f)
            horizontalLineTo(5.12f)
            close()
        }
    }
}

val Icons.Filled.Archive: ImageVector get() = ArchiveVector

// bar_chart: src/editor/bar_chart/materialicons/24px.svg
private val BarChartVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.BarChart") {
        shape {
            moveTo(4f, 9f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(11f)
            horizontalLineToRelative(-4f)
            close()
        }
        shape {
            moveTo(16f, 13f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(7f)
            horizontalLineToRelative(-4f)
            close()
        }
        shape {
            moveTo(10f, 4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(16f)
            horizontalLineToRelative(-4f)
            close()
        }
    }
}

val Icons.Filled.BarChart: ImageVector get() = BarChartVector

// bug_report: src/action/bug_report/materialicons/24px.svg
private val BugReportVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.BugReport") {
        shape {
            moveTo(20f, 8f)
            horizontalLineToRelative(-2.81f)
            curveToRelative(-0.45f, -0.78f, -1.07f, -1.45f, -1.82f, -1.96f)
            lineTo(17f, 4.41f)
            lineTo(15.59f, 3f)
            lineToRelative(-2.17f, 2.17f)
            curveTo(12.96f, 5.06f, 12.49f, 5f, 12f, 5f)
            curveToRelative(-0.49f, 0f, -0.96f, 0.06f, -1.41f, 0.17f)
            lineTo(8.41f, 3f)
            lineTo(7f, 4.41f)
            lineToRelative(1.62f, 1.63f)
            curveTo(7.88f, 6.55f, 7.26f, 7.22f, 6.81f, 8f)
            horizontalLineTo(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2.09f)
            curveToRelative(-0.05f, 0.33f, -0.09f, 0.66f, -0.09f, 1f)
            verticalLineToRelative(1f)
            horizontalLineTo(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(1f)
            curveToRelative(0f, 0.34f, 0.04f, 0.67f, 0.09f, 1f)
            horizontalLineTo(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2.81f)
            curveToRelative(1.04f, 1.79f, 2.97f, 3f, 5.19f, 3f)
            reflectiveCurveToRelative(4.15f, -1.21f, 5.19f, -3f)
            horizontalLineTo(20f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2.09f)
            curveToRelative(0.05f, -0.33f, 0.09f, -0.66f, 0.09f, -1f)
            verticalLineToRelative(-1f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-1f)
            curveToRelative(0f, -0.34f, -0.04f, -0.67f, -0.09f, -1f)
            horizontalLineTo(20f)
            verticalLineTo(8f)
            close()
            moveToRelative(-6f, 8f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            close()
            moveToRelative(0f, -4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            close()
        }
    }
}

val Icons.Filled.BugReport: ImageVector get() = BugReportVector

// chevron_right: src/navigation/chevron_right/materialicons/24px.svg
private val ChevronRightVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.ChevronRight") {
        shape {
            moveTo(10f, 6f)
            lineTo(8.59f, 7.41f)
            lineTo(13.17f, 12f)
            lineToRelative(-4.58f, 4.59f)
            lineTo(10f, 18f)
            lineToRelative(6f, -6f)
            close()
        }
    }
}

val Icons.Filled.ChevronRight: ImageVector get() = ChevronRightVector

// content_copy: src/content/content_copy/materialicons/24px.svg
private val ContentCopyVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.ContentCopy") {
        shape {
            moveTo(16f, 1f)
            horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(2f)
            verticalLineTo(3f)
            horizontalLineToRelative(12f)
            verticalLineTo(1f)
            close()
            moveToRelative(3f, 4f)
            horizontalLineTo(8f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(11f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(7f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveToRelative(0f, 16f)
            horizontalLineTo(8f)
            verticalLineTo(7f)
            horizontalLineToRelative(11f)
            verticalLineToRelative(14f)
            close()
        }
    }
}

val Icons.Filled.ContentCopy: ImageVector get() = ContentCopyVector

// error_outline: src/alert/error_outline/materialicons/24px.svg
private val ErrorOutlineVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.ErrorOutline") {
        shape {
            moveTo(11f, 15f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            close()
            moveToRelative(0f, -8f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(-2f)
            close()
            moveToRelative(0.99f, -5f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            reflectiveCurveToRelative(3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f)
            close()
        }
    }
}

val Icons.Filled.ErrorOutline: ImageVector get() = ErrorOutlineVector

// expand_less: src/navigation/expand_less/materialicons/24px.svg
private val ExpandLessVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.ExpandLess") {
        shape {
            moveTo(12f, 8f)
            lineToRelative(-6f, 6f)
            lineToRelative(1.41f, 1.41f)
            lineTo(12f, 10.83f)
            lineToRelative(4.59f, 4.58f)
            lineTo(18f, 14f)
            close()
        }
    }
}

val Icons.Filled.ExpandLess: ImageVector get() = ExpandLessVector

// expand_more: src/navigation/expand_more/materialicons/24px.svg
private val ExpandMoreVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.ExpandMore") {
        shape {
            moveTo(16.59f, 8.59f)
            lineTo(12f, 13.17f)
            lineTo(7.41f, 8.59f)
            lineTo(6f, 10f)
            lineToRelative(6f, 6f)
            lineToRelative(6f, -6f)
            close()
        }
    }
}

val Icons.Filled.ExpandMore: ImageVector get() = ExpandMoreVector

// folder_open: src/file/folder_open/materialicons/24px.svg
private val FolderOpenVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.FolderOpen") {
        shape {
            moveTo(20f, 6f)
            horizontalLineToRelative(-8f)
            lineToRelative(-2f, -2f)
            horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(2f, 18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(8f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveToRelative(0f, 12f)
            horizontalLineTo(4f)
            verticalLineTo(8f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(10f)
            close()
        }
    }
}

val Icons.Filled.FolderOpen: ImageVector get() = FolderOpenVector

// history: src/action/history/materialicons/24px.svg
private val HistoryVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.History") {
        shape {
            moveTo(13f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            horizontalLineTo(1f)
            lineToRelative(3.89f, 3.89f)
            lineToRelative(0.07f, 0.14f)
            lineTo(9f, 12f)
            horizontalLineTo(6f)
            curveToRelative(0f, -3.87f, 3.13f, -7f, 7f, -7f)
            reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
            reflectiveCurveToRelative(-3.13f, 7f, -7f, 7f)
            curveToRelative(-1.93f, 0f, -3.68f, -0.79f, -4.94f, -2.06f)
            lineToRelative(-1.42f, 1.42f)
            curveTo(8.27f, 19.99f, 10.51f, 21f, 13f, 21f)
            curveToRelative(4.97f, 0f, 9f, -4.03f, 9f, -9f)
            reflectiveCurveToRelative(-4.03f, -9f, -9f, -9f)
            close()
            moveToRelative(-1f, 5f)
            verticalLineToRelative(5f)
            lineToRelative(4.28f, 2.54f)
            lineToRelative(0.72f, -1.21f)
            lineToRelative(-3.5f, -2.08f)
            verticalLineTo(8f)
            horizontalLineTo(12f)
            close()
        }
    }
}

val Icons.Filled.History: ImageVector get() = HistoryVector

// schedule: src/action/schedule/materialicons/24px.svg
private val ScheduleVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.Schedule") {
        shape {
            moveTo(11.99f, 2f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            reflectiveCurveToRelative(3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f)
            close()
        }
        shape {
            moveTo(12.5f, 7f)
            horizontalLineTo(11f)
            verticalLineToRelative(6f)
            lineToRelative(5.25f, 3.15f)
            lineToRelative(0.75f, -1.23f)
            lineToRelative(-4.5f, -2.67f)
            close()
        }
    }
}

val Icons.Filled.Schedule: ImageVector get() = ScheduleVector

// search_off: src/action/search_off/materialicons/24px.svg
private val SearchOffVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.SearchOff") {
        shape {
            moveTo(15.5f, 14f)
            horizontalLineToRelative(-0.79f)
            lineToRelative(-0.28f, -0.27f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            curveTo(6.08f, 3f, 3.28f, 5.64f, 3.03f, 9f)
            horizontalLineToRelative(2.02f)
            curveTo(5.3f, 6.75f, 7.18f, 5f, 9.5f, 5f)
            curveTo(11.99f, 5f, 14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            curveToRelative(-0.17f, 0f, -0.33f, -0.03f, -0.5f, -0.05f)
            verticalLineToRelative(2.02f)
            curveTo(9.17f, 15.99f, 9.33f, 16f, 9.5f, 16f)
            curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
            lineTo(14f, 14.71f)
            verticalLineToRelative(0.79f)
            lineToRelative(5f, 4.99f)
            lineTo(20.49f, 19f)
            lineTo(15.5f, 14f)
            close()
        }
        shape {
            moveTo(6.47f, 10.82f)
            lineTo(4f, 13.29f)
            lineTo(1.53f, 10.82f)
            lineTo(0.82f, 11.53f)
            lineTo(3.29f, 14f)
            lineTo(0.82f, 16.47f)
            lineTo(1.53f, 17.18f)
            lineTo(4f, 14.71f)
            lineTo(6.47f, 17.18f)
            lineTo(7.18f, 16.47f)
            lineTo(4.71f, 14f)
            lineTo(7.18f, 11.53f)
            close()
        }
    }
}

val Icons.Filled.SearchOff: ImageVector get() = SearchOffVector

// system_update: src/notification/system_update/materialicons/24px.svg
private val SystemUpdateVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.SystemUpdate") {
        shape {
            moveTo(17f, 1.01f)
            lineTo(7f, 1f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(10f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(3f)
            curveToRelative(0f, -1.1f, -0.9f, -1.99f, -2f, -1.99f)
            close()
            moveTo(17f, 19f)
            horizontalLineTo(7f)
            verticalLineTo(5f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(14f)
            close()
            moveToRelative(-1f, -6f)
            horizontalLineToRelative(-3f)
            verticalLineTo(8f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(5f)
            horizontalLineTo(8f)
            lineToRelative(4f, 4f)
            lineToRelative(4f, -4f)
            close()
        }
    }
}

val Icons.Filled.SystemUpdate: ImageVector get() = SystemUpdateVector

// task_alt: src/action/task_alt/materialicons/24px.svg
private val TaskAltVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.TaskAlt") {
        shape {
            moveTo(22f, 5.18f)
            lineTo(10.59f, 16.6f)
            lineToRelative(-4.24f, -4.24f)
            lineToRelative(1.41f, -1.41f)
            lineToRelative(2.83f, 2.83f)
            lineToRelative(10f, -10f)
            lineTo(22f, 5.18f)
            close()
            moveTo(19.79f, 10.22f)
            curveTo(19.92f, 10.79f, 20f, 11.39f, 20f, 12f)
            curveToRelative(0f, 4.42f, -3.58f, 8f, -8f, 8f)
            reflectiveCurveToRelative(-8f, -3.58f, -8f, -8f)
            curveToRelative(0f, -4.42f, 3.58f, -8f, 8f, -8f)
            curveToRelative(1.58f, 0f, 3.04f, 0.46f, 4.28f, 1.25f)
            lineToRelative(1.44f, -1.44f)
            curveTo(16.1f, 2.67f, 14.13f, 2f, 12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            curveToRelative(0f, 5.52f, 4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            curveToRelative(0f, -1.19f, -0.22f, -2.33f, -0.6f, -3.39f)
            lineTo(19.79f, 10.22f)
            close()
        }
    }
}

val Icons.Filled.TaskAlt: ImageVector get() = TaskAltVector

// vpn_key: src/communication/vpn_key/materialicons/24px.svg
private val VpnKeyVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.VpnKey") {
        shape {
            moveTo(12.65f, 10f)
            curveTo(11.83f, 7.67f, 9.61f, 6f, 7f, 6f)
            curveToRelative(-3.31f, 0f, -6f, 2.69f, -6f, 6f)
            reflectiveCurveToRelative(2.69f, 6f, 6f, 6f)
            curveToRelative(2.61f, 0f, 4.83f, -1.67f, 5.65f, -4f)
            horizontalLineTo(17f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-4f)
            horizontalLineTo(12.65f)
            close()
            moveTo(7f, 14f)
            curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
            reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
            reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
            reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
            close()
        }
    }
}

val Icons.Filled.VpnKey: ImageVector get() = VpnKeyVector

// warning_amber: src/alert/warning_amber/materialicons/24px.svg
private val WarningAmberVector: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Filled.WarningAmber") {
        shape {
            moveTo(12f, 5.99f)
            lineTo(19.53f, 19f)
            horizontalLineTo(4.47f)
            lineTo(12f, 5.99f)
            moveTo(12f, 2f)
            lineTo(1f, 21f)
            horizontalLineToRelative(22f)
            lineTo(12f, 2f)
            lineTo(12f, 2f)
            close()
        }
        shape {
            moveTo(13f, 16f)
            lineTo(11f, 16f)
            lineTo(11f, 18f)
            lineTo(13f, 18f)
            close()
        }
        shape {
            moveTo(13f, 10f)
            lineTo(11f, 10f)
            lineTo(11f, 15f)
            lineTo(13f, 15f)
            close()
        }
    }
}

val Icons.Filled.WarningAmber: ImageVector get() = WarningAmberVector
