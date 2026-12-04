package com.elprompter.promptvault.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import java.io.File

/**
 * [Fitur baru 2026-08-17 -- integrasi Shizuku] Titik tunggal siklus hidup
 * binder Shizuku + [IFileOpsService] privileged -- singleton object karena
 * binder Shizuku bersifat proses-lebar (filosofi sama dengan
 * `FileSorter.scanMutex` di companion object).
 *
 * **Batas jujur (konsisten dengan seluruh riwayat kode SAF project ini,
 * lihat Insiden #7 di PROJECT_STATE.md)**: kelas ini BELUM PERNAH
 * dikompilasi/diuji di device asli -- sandbox kerja sesi ini tidak punya
 * Android SDK/Gradle/Shizuku terpasang. Ditulis seketat mungkin mengikuti
 * permukaan API publik `dev.rikka.shizuku:api` (dipakai app.build.gradle.kts),
 * TAPI tidak ada jaminan lolos compiler asli sampai `./gradlew` sungguhan
 * dijalankan. Kalau CI/build gagal di file ini, itu bukan tanda proses
 * ditulis ceroboh -- itu justru alasan kenapa batasan ini didokumentasikan
 * eksplisit di sini, bukan diklaim "pasti jalan".
 */
object ShizukuManager {

    /** Status yang ditampilkan ke user di halaman Shizuku ([com.elprompter.promptvault.ui.screens.ShizukuScreen]). */
    enum class Status {
        NOT_INSTALLED, NOT_RUNNING, PERMISSION_DENIED, BINDING, READY, ERROR;

        /**
         * [Batch 1.0.76] Indikator izin Shizuku untuk UI: `true` = sudah diberikan, `false` = belum, `null` = tidak bisa
         * diketahui (Shizuku tidak jalan / belum terpasang / belum dicek). [BINDING] dan [ERROR] hanya bisa tercapai
         * SETELAH izin terbukti diberikan (`bindService()` dipanggil dari jalur izin-granted), jadi keduanya `true`.
         */
        val permissionGranted: Boolean?
            get() = when (this) {
                READY, BINDING, ERROR -> true
                PERMISSION_DENIED -> false
                NOT_RUNNING, NOT_INSTALLED -> null
            }
    }

    private const val REQUEST_CODE = 9100

    private val _status = MutableStateFlow(Status.NOT_INSTALLED)
    val status: StateFlow<Status> = _status.asStateFlow()

    /** `null` selama belum ter-bind -- SEMUA pemanggil (FileSorter) WAJIB null-check sebelum pakai. */
    var service: IFileOpsService? = null
        private set

    private var appContext: Context? = null
    private var listenersRegistered = false

    private val userServiceArgs by lazy {
        Shizuku.UserServiceArgs(
            ComponentName(
                checkNotNull(appContext) { "ShizukuManager.init() belum dipanggil" }.packageName,
                FileOpsUserService::class.java.name
            )
        )
            .daemon(false)
            .processNameSuffix("fileops")
            .debuggable(false)
            // Batch 1.0.41: naik 2 -> 3 karena kontrak collectLogcat berubah (parameter packageName) dan
            // collectPermissionDump dihapus; proses user-service lama (kontrak/penyaring lama) tidak boleh
            // dipakai ulang. Batch 1.0.40: 1 -> 2 (collectLogcat/collectPermissionDump ditambah).
            // Batch 1.0.42: 3 -> 4 karena batas baris/karakter logcat di service naik (kontrak AIDL tetap).
            // Batch 1.0.74: 4 -> 5 karena collectPermissionDump ditambah di AIDL (tab Shizuku).
            // Batch 1.0.76: 5 -> 6 karena collectPermissionDump dihapus lagi dari AIDL; proses user-service lama tidak dipakai ulang.
            // Batch 1.0.99: 6 -> 7 karena installApk ditambah di AIDL (instal diam-diam); proses lama tidak punya method itu.
            // Batch 1.0.101: 7 -> 8 karena installApk diganti installBegin/installWrite/installFinish (transfer per potongan).
            .version(8)
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            service = if (binder.pingBinder()) IFileOpsService.Stub.asInterface(binder) else null
            _status.value = if (service != null) Status.READY else Status.ERROR
        }

        override fun onServiceDisconnected(name: ComponentName) {
            service = null
            refreshStatus()
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener { refreshStatus() }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        service = null
        _status.value = Status.NOT_RUNNING
    }

    private val permissionResultListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == REQUEST_CODE) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) bindService() else _status.value = Status.PERMISSION_DENIED
            }
        }

    /** Dipanggil SEKALI dari `PromptVaultApp.onCreate()` -- daftar listener seumur proses app. */
    fun init(context: Context) {
        if (listenersRegistered) return
        appContext = context.applicationContext
        try {
            Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
            Shizuku.addBinderDeadListener(binderDeadListener)
            Shizuku.addRequestPermissionResultListener(permissionResultListener)
            listenersRegistered = true
        } catch (e: Exception) {
            // Shizuku library gagal dimuat sepenuhnya -- status tetap NOT_INSTALLED (default),
            // kartu Pengaturan menampilkan itu apa adanya, bukan crash.
        }
        refreshStatus()
    }

    /** Dipanggil manual dari SettingsScreen (mis. resume setelah user pasang/buka app Shizuku). */
    fun refreshStatus() {
        val available = try {
            Shizuku.pingBinder()
        } catch (e: Exception) {
            false
        }
        if (!available) {
            _status.value = Status.NOT_RUNNING
            service = null
            return
        }
        val granted = try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
        if (!granted) {
            _status.value = Status.PERMISSION_DENIED
            return
        }
        if (service == null) bindService() else _status.value = Status.READY
    }

    fun requestPermission() {
        try {
            if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(REQUEST_CODE)
            }
        } catch (e: Exception) {
            // Shizuku tidak terpasang/tidak jalan -- diam, status sudah NOT_RUNNING dari refreshStatus().
        }
    }

    /**
     * Batch 1.0.101: pastikan service siap sebelum instal diam-diam. Bila status bukan READY, segarkan (ping + izin + bind
     * ulang bila perlu) dan tunggu paling lama [timeoutMs] hanya selama BINDING; NOT_RUNNING/izin ditolak/dll tidak ditunggu.
     */
    suspend fun awaitReady(timeoutMs: Long): Boolean {
        if (_status.value != Status.READY) refreshStatus()
        if (_status.value == Status.BINDING) withTimeoutOrNull(timeoutMs) { _status.first { it != Status.BINDING } }
        return _status.value == Status.READY
    }

    /**
     * Batch 1.0.101: instal APK di [apkPath] diam-diam lewat service Shizuku; APK dialirkan per potongan lewat Binder
     * ([SilentInstall.pump]), bukan fd berkas. BLOKIR (menunggu instal, bisa belasan detik): panggil dari `Dispatchers.IO`.
     * Pada instal sukses untuk paket app sendiri, sistem mematikan proses app sebelum balasan tiba, jadi fungsi ini mungkin
     * tidak pernah kembali: itu hasil normal. Tidak melempar; semua kegagalan menjadi [SilentInstall.Result] success = false.
     */
    fun installApkSilently(apkPath: String): SilentInstall.Result {
        val svc = service
            ?: return SilentInstall.Result(false, SilentInstall.failure("service Shizuku belum siap (status=${_status.value})"))
        var began = false
        return try {
            val file = File(apkPath)
            val size = file.length()
            val begin = if (SilentInstall.isValidApkSize(size)) {
                SilentInstall.parseReply(svc.installBegin(size))
            } else {
                SilentInstall.Result(false, SilentInstall.failure("ukuran APK tidak valid: $size"))
            }
            if (!begin.success) {
                begin
            } else {
                began = true
                file.inputStream().use { input -> SilentInstall.pump(input) { chunk -> svc.installWrite(chunk) } }
                began = false
                SilentInstall.parseReply(svc.installFinish())
            }
        } catch (e: Exception) {
            if (began) runCatching { svc.installFinish() }
            SilentInstall.Result(false, SilentInstall.failure(e.stackTraceToString()))
        }
    }

    private fun bindService() {
        if (appContext == null) return
        _status.value = Status.BINDING
        try {
            Shizuku.bindUserService(userServiceArgs, serviceConnection)
        } catch (e: Exception) {
            _status.value = Status.ERROR
        }
    }
}
