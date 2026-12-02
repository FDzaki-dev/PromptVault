package com.elprompter.promptvault.data

import kotlinx.serialization.Serializable

enum class LogLevel { SUCCESS, INFO, WARNING, ERROR }

@Serializable
data class ActivityLogEntry(
    val id: String,
    val timestampMillis: Long,
    val level: LogLevel,
    val message: String
)

/**
 * [Batch 1.0.76] Awalan `id` untuk pesan PEMULIHAN RULE (pemindaian, pemulihan, impor, perbaikan teks rule, restore vault).
 * Dipasang oleh [ActivityLogRepository.addRecovery]. Pembeda lewat `id` (bukan kolom baru) supaya skema Room tidak berubah
 * (tanpa migrasi) dan klasifikasi ikut terbawa di cadangan vault SAF, yang menyimpan `id` apa adanya.
 */
const val RECOVERY_LOG_ID_PREFIX = "rec-"

/**
 * Awalan pesan pemulihan yang ditulis SEBELUM Batch 1.0.76 (belum punya [RECOVERY_LOG_ID_PREFIX]). Daftar tertutup: pesan
 * lama tidak akan bertambah, jadi cukup dicocokkan awalannya. Pesan baru TIDAK memakai daftar ini, hanya awalan `id`.
 */
private val LEGACY_RECOVERY_MESSAGE_PREFIXES = listOf(
    "Pemindaian rule",
    "Pemulihan rule dari file di penyimpanan",
    "Pengaturan dipulihkan dari file konfigurasi",
    "Konfigurasi lama dipulihkan dari folder tujuan kustom",
    "Teks rule tersimpan terdeteksi",
    "Pemeriksaan teks rule tersimpan gagal",
    "Import rule dari file gagal",
    "Import rule dari teks gagal"
)

/** `true` = pesan pemulihan rule (tab "Pemulihan"); `false` = log sortir file (tab "Log"). */
val ActivityLogEntry.isRecovery: Boolean
    get() = id.startsWith(RECOVERY_LOG_ID_PREFIX) || LEGACY_RECOVERY_MESSAGE_PREFIXES.any { message.startsWith(it) }
