package com.elprompter.promptvault.shizuku

import java.io.File

/**
 * Implementasi [IFileOpsService.Stub] -- dijalankan Shizuku di PROSES
 * TERPISAH dengan UID shell/adb (atau root, tergantung backend Shizuku
 * aktif di device user), BUKAN di proses app ini. Karena itu java.io.File
 * biasa di sini bisa membaca/menulis path yang mungkin ditolak Scoped
 * Storage kalau dipanggil langsung dari proses app (mis. Android/data
 * milik app lain, atau folder tujuan kustom tanpa lewat SAF picker).
 *
 * WAJIB constructor tanpa argumen -- kontrak Shizuku UserService.
 *
 * [Requirement eksplisit user, 2026-08-17] Kelas ini SENGAJA TIDAK punya
 * method semacam "createRootIfMissing" -- app-side ([FileSorter]) yang
 * memutuskan kapan [mkdirs] dipanggil, dan SENGAJA TIDAK PERNAH
 * memanggilnya untuk folder ROOT tujuan kustom (lihat
 * FileSorter.resolveShizukuRuleDestinations) -- hanya untuk subfolder RULE
 * di dalam root yang sudah dipastikan ADA lebih dulu lewat [exists]/[isDirectory].
 */
class FileOpsUserService : IFileOpsService.Stub() {

    override fun ping(): Boolean = true

    override fun exists(path: String): Boolean = try {
        File(path).exists()
    } catch (e: Exception) {
        false
    }

    override fun isDirectory(path: String): Boolean = try {
        File(path).isDirectory
    } catch (e: Exception) {
        false
    }

    override fun mkdirs(path: String): Boolean = try {
        val f = File(path)
        (f.exists() && f.isDirectory) || f.mkdirs()
    } catch (e: Exception) {
        false
    }

    /**
     * Pola sama dengan [FileSorter.copyThenDelete] (pelajaran P0-2 project
     * ini, 2026-08-16): tulis ke file sementara di folder tujuan yang sama
     * dulu, verifikasi, BARU rename ke nama final -- `dest` (nama final)
     * tidak pernah tersentuh sampai transfer benar-benar tuntas, supaya
     * tidak ada file parsial nyangkut kalau proses ini mati di tengah jalan.
     *
     * Mengembalikan `true` hanya bila `src` benar-benar sudah tidak ada. Bila
     * `src` gagal dihapus setelah salinan sukses, salinan di `dest` dibatalkan
     * dan hasilnya `false`: kalau tidak, app mencatat move sukses sementara
     * file asli masih di Downloads dan ikut tersortir ulang di scan berikutnya.
     */
    override fun moveFile(srcPath: String, destPath: String): Boolean = try {
        val src = File(srcPath)
        val dest = File(destPath)
        if (src.renameTo(dest)) {
            true
        } else {
            val destDir = dest.parentFile
            if (destDir == null) {
                false
            } else {
                val tempDest = File(destDir, "${dest.name}.tmp_${System.nanoTime()}")
                src.copyTo(tempDest, overwrite = false)
                if (!tempDest.renameTo(dest)) {
                    runCatching { tempDest.delete() }
                    false
                } else if (src.delete() || !src.exists()) {
                    true
                } else {
                    runCatching { dest.delete() }
                    false
                }
            }
        }
    } catch (e: Exception) {
        false
    }

    override fun deleteFile(path: String): Boolean = try {
        File(path).delete()
    } catch (e: Exception) {
        false
    }

    override fun fileLength(path: String): Long = try {
        File(path).length()
    } catch (e: Exception) {
        -1L
    }

    /**
     * Batch 1.0.40/1.0.41 (Diagnostik): `logcat -d` terbatas pada proses [pid] (pid app, dari sisi app),
     * DISARING ke peringatan/error dan status app sendiri ([DiagnosticCommands.isAppStatusLine]; jumlah
     * baris yang dibuang dicatat di header), baris TERBARU yang dipertahankan. Snapshot sekali jalan, bukan
     * streaming. `null` = pid atau nama paket tidak valid. Kegagalan tak terduga dikembalikan sebagai
     * stacktrace mentah (bukan melempar lewat Binder).
     */
    override fun collectLogcat(pid: Int, maxLines: Int, packageName: String?): String? {
        val command = DiagnosticCommands.logcatCommand(pid) ?: return null
        if (!DiagnosticCommands.isValidPackageName(packageName)) return null
        return try {
            DiagnosticCommands.header("logcat") + DiagnosticCommands.LOGCAT_FILTER_NOTE +
                DiagnosticCommands.runSection(
                    command = command,
                    maxLines = DiagnosticCommands.clampLogcatLines(maxLines),
                    maxChars = DiagnosticCommands.LOGCAT_MAX_CHARS,
                    keepTail = true,
                    accept = DiagnosticCommands.appStatusFilter(packageName.orEmpty())
                )
        } catch (e: Exception) {
            DiagnosticCommands.header("logcat") + "# EXCEPTION\n" + e.stackTraceToString()
        }
    }

    private val installLock = Any()
    private var installSession: SilentInstall.Session? = null

    /**
     * Batch 1.0.101: mulai instal diam-diam ([SilentInstall.Session]). Sesi usang yang belum selesai dihentikan lebih dulu.
     * Perintah di-hardcode ([SilentInstall.installCommand]); kegagalan dikembalikan sebagai teks (bukan lewat Binder).
     */
    override fun installBegin(size: Long): String {
        val command = SilentInstall.installCommand(size) ?: return SilentInstall.failure("ukuran APK tidak valid: $size")
        synchronized(installLock) {
            installSession?.abort()
            installSession = null
            return try {
                installSession = SilentInstall.Session.start(command, size)
                SilentInstall.RESULT_OK
            } catch (e: Exception) {
                SilentInstall.failure("gagal menjalankan ${command.first()}: $e")
            }
        }
    }

    /** Satu potongan APK ke stdin; `false` = tak ada sesi, potongan null, atau pipa putus/waktu habis (rincian di [installFinish]). */
    override fun installWrite(chunk: ByteArray?): Boolean {
        val session = synchronized(installLock) { installSession }
        return session != null && chunk != null && session.write(chunk)
    }

    /** Akhiri sesi: balasan [SilentInstall.RESULT_OK] atau [SilentInstall.failure] dengan keluaran mentah dan jumlah byte tertulis. */
    override fun installFinish(): String {
        val session = synchronized(installLock) { installSession.also { installSession = null } }
            ?: return SilentInstall.failure("tidak ada sesi instal")
        return try {
            session.finish()
        } catch (e: Exception) {
            SilentInstall.failure(e.stackTraceToString())
        }
    }

    /** Dipanggil ShizukuManager saat unbind -- matikan proses ini sendiri, jangan jadi proses menggantung. */
    override fun destroy() {
        System.exit(0)
    }
}
