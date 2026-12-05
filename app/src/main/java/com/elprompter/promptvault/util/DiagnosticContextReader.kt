package com.elprompter.promptvault.util

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock
import androidx.core.content.pm.PackageInfoCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * [Batch 1.0.109] Konteks perangkat untuk laporan logcat Diagnostik ([LogcatAnalyzer.DeviceContext]): SEKALI baca saat tombol
 * Kumpulkan diketuk, tanpa izin tambahan, tanpa Shizuku, tanpa pemantauan latar belakang. Tiap sumber dibungkus sendiri-sendiri:
 * gagal/tidak tersedia di perangkat = field null, tidak pernah menggagalkan pengumpulan.
 *
 * Isi: versi app + OS + perangkat, umur proses, status panas (PowerManager API 29+, headroom API 30+, suhu baterai),
 * memori (RAM bebas, lowMemory, heap app), riwayat kematian proses (`ApplicationExitInfo`, API 30+: crash/ANR/low memory proses
 * SEBELUMNYA yang tidak ada di logcat proses sekarang), dan judul crash log terbaru dari [CrashLogger].
 */
object DiagnosticContextReader {

    private const val EXIT_HISTORY_MAX = 5
    private const val THERMAL_FORECAST_SECONDS = 10
    private const val BYTES_PER_MB = 1024L * 1024L
    private const val TENTHS = 10f
    private const val MS_PER_HOUR = 3_600_000L
    private const val MS_PER_SECOND = 1000L
    private const val CRASH_HEAD_LINES = 14

    fun read(context: Context): LogcatAnalyzer.DeviceContext {
        val app = context.applicationContext
        val mem = readMemory(app)
        return LogcatAnalyzer.DeviceContext(
            capturedAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()),
            app = app.packageName,
            version = readVersion(app),
            pid = Process.myPid(),
            os = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
            device = "${Build.MANUFACTURER} ${Build.MODEL}",
            uptimeSeconds = (SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()) / MS_PER_SECOND,
            thermalStatus = readThermalStatus(app),
            thermalHeadroom = readThermalHeadroom(app),
            batteryTempC = readBatteryTemp(app),
            memAvailMb = mem?.availMem?.div(BYTES_PER_MB),
            memTotalMb = mem?.totalMem?.div(BYTES_PER_MB),
            lowMemory = mem?.lowMemory,
            heapUsedMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / BYTES_PER_MB,
            heapMaxMb = Runtime.getRuntime().maxMemory() / BYTES_PER_MB,
            exits = readExits(app),
            crashNote = readCrashNote(app)
        )
    }

    private fun readVersion(context: Context): String = try {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        "${info.versionName} (${PackageInfoCompat.getLongVersionCode(info)})"
    } catch (_: Exception) {
        "unknown"
    }

    private fun readThermalStatus(context: Context): Int? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return try {
            context.getSystemService(PowerManager::class.java)?.currentThermalStatus
        } catch (_: Exception) {
            null
        }
    }

    private fun readThermalHeadroom(context: Context): Float? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return try {
            val value = context.getSystemService(PowerManager::class.java)?.getThermalHeadroom(THERMAL_FORECAST_SECONDS)
            if (value == null || value.isNaN()) null else value
        } catch (_: Exception) {
            null
        }
    }

    private fun readBatteryTemp(context: Context): Float? = try {
        val sticky: Intent? = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tenths = sticky?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
        if (tenths == Int.MIN_VALUE) null else tenths / TENTHS
    } catch (_: Exception) {
        null
    }

    private fun readMemory(context: Context): ActivityManager.MemoryInfo? = try {
        val manager = context.getSystemService(ActivityManager::class.java)
        val info = ActivityManager.MemoryInfo()
        manager?.getMemoryInfo(info)
        if (manager == null) null else info
    } catch (_: Exception) {
        null
    }

    private fun readExits(context: Context): List<LogcatAnalyzer.ExitRecord> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return emptyList()
        return try {
            val manager = context.getSystemService(ActivityManager::class.java)
            val infos = manager?.getHistoricalProcessExitReasons(context.packageName, 0, EXIT_HISTORY_MAX).orEmpty()
            infos.map {
                LogcatAnalyzer.ExitRecord(
                    reason = it.reason,
                    description = it.description.orEmpty(),
                    timestampMs = it.timestamp,
                    rssKb = it.rss
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun readCrashNote(context: Context): LogcatAnalyzer.CrashNote? = try {
        val newest = CrashLogger.listLogs(context).firstOrNull()
        if (newest == null) {
            null
        } else {
            val lines = CrashLogger.readLog(context, newest.uri).lineSequence().filter { it.isNotBlank() }.take(CRASH_HEAD_LINES).toList()
            // Format CrashLogger: judul exception = baris tepat setelah "--- Stack Trace ---".
            val marker = lines.indexOfFirst { it.startsWith("--- Stack Trace") }
            val headline = lines.getOrNull(marker + 1)?.takeIf { marker >= 0 }
                ?: lines.firstOrNull { it.contains("Exception") || it.contains("Error") }
                ?: lines.firstOrNull().orEmpty()
            val ageHours = (System.currentTimeMillis() - newest.dateAddedEpochSeconds * MS_PER_SECOND) / MS_PER_HOUR
            LogcatAnalyzer.CrashNote(newest.displayName, ageHours.coerceAtLeast(0L), headline)
        }
    } catch (_: Exception) {
        null
    }
}
