package com.elprompter.promptvault

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.elprompter.promptvault.data.promptVaultDataStore
import com.elprompter.promptvault.data.ThemeStyleOption
import com.elprompter.promptvault.shizuku.ShizukuManager
import com.elprompter.promptvault.ui.MainViewModel
import com.elprompter.promptvault.ui.Routes
import com.elprompter.promptvault.ui.screens.ActivityLogScreen
import com.elprompter.promptvault.ui.screens.AddEditRuleScreen
import com.elprompter.promptvault.ui.screens.DiagnosticsScreen
import com.elprompter.promptvault.ui.screens.ShizukuTab
import com.elprompter.promptvault.ui.screens.HomeScreen
import com.elprompter.promptvault.ui.screens.OnboardingScreen
import com.elprompter.promptvault.ui.screens.PanduanScreen
import com.elprompter.promptvault.ui.screens.RuleListScreen
import com.elprompter.promptvault.ui.screens.SettingsScreen
import com.elprompter.promptvault.ui.screens.SkippedFilesScreen
import com.elprompter.promptvault.ui.theme.AppBackground
import com.elprompter.promptvault.ui.theme.LocalThemeStyle
import com.elprompter.promptvault.ui.theme.PromptVaultTheme
import com.elprompter.promptvault.ui.theme.burgundyBackdrop
import com.elprompter.promptvault.ui.theme.cosmicBackdrop
import com.elprompter.promptvault.ui.theme.desertBackdrop
import com.elprompter.promptvault.ui.theme.forestBackdrop
import com.elprompter.promptvault.ui.theme.sakuraBackdrop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

private val onboardingDoneKey = booleanPreferencesKey("onboarding_done")
private val notificationPermissionAskedKey = booleanPreferencesKey("notification_permission_asked")

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    // Hasil izin (granted/denied) tidak dipakai langsung -- state permission
    // sebenarnya selalu dibaca ulang lewat hasManageStoragePermission() lewat
    // trigger ini, supaya satu sumber kebenaran (menghindari state ganda yang
    // bisa tidak sinkron).
    private var legacyPermissionRecheckTrigger by mutableIntStateOf(0)

    private val legacyStoragePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> legacyPermissionRecheckTrigger++ }

    // [SAF, syarat (c) Insiden #7] Picker folder kustom -- SAF, jadi TIDAK
    // butuh permission runtime apa pun (beda dengan legacyStoragePermissionLauncher
    // di atas). `uri == null` berarti user membatalkan dialog picker, aman diabaikan.
    private val safTreePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri -> uri?.let { viewModel.setSafTreeUri(it) } }

    /**
     * [Fix audit permission edge-case, 2026-08-16] `POST_NOTIFICATIONS`
     * SUDAH dideklarasikan di `AndroidManifest.xml` sejak Batch §5 (untuk
     * notifikasi ongoing `AutoSortWorker` via `setForeground()`, lihat
     * `AutoSortNotification.kt`) TAPI TIDAK PERNAH diminta secara runtime --
     * di Android 13+ (API 33, `targetSdk = 34` app ini SUDAH di atas ambang
     * itu), deklarasi manifest SAJA TIDAK CUKUP, izin tetap "belum
     * diberikan" sampai diminta eksplisit lewat launcher spt ini. Tanpa
     * fix ini, notifikasi "Auto-sort sedang berjalan" (justru tujuan UTAMA
     * Batch §5 -- kasih user visibility scan latar belakang) kemungkinan
     * TIDAK PERNAH tampil di HP Android 13+ manapun, padahal foreground
     * service-nya sendiri tetap jalan diam-diam. Hasil (granted/denied)
     * SENGAJA diabaikan (`{ _ -> }`) -- ini fitur pelengkap (visibility),
     * BUKAN gate wajib spt izin storage; user yang menolak tidak boleh
     * "dipaksa" lewat dialog berulang (lihat flag one-shot di
     * `notificationPermissionAskedKey`, diminta MAKSIMAL sekali seumur
     * instalasi, bukan tiap buka app).
     */
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    // Lint ObsoleteSdkInt (AGP 8.10) salah menilai guard TIRAMISU di onCreate sebagai "selalu benar" padahal minSdk = 26: POST_NOTIFICATIONS
    // hanya ada di API 33+, jadi guard WAJIB dipertahankan. Suppress dibatasi ke method ini (satu-satunya SDK_INT di dalam kelas Activity).
    @SuppressLint("ObsoleteSdkInt")
    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash brand-in AMOLED sebelum konten Compose siap -- kesan pertama
        // yang konsisten, bukan layar putih kosong khas app "belum jadi".
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // v3.0.0: dark mode adalah satu-satunya mode aplikasi (lihat
        // PromptVaultTheme) -- status bar & nav bar SELALU pakai scrim gelap
        // (ikon terang), bukan lagi SystemBarStyle.auto yang ikut terang di
        // sistem terang. Ini mencegah chrome sistem "bocor" jadi terang saat
        // konten di baliknya sudah pasti AMOLED gelap.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AppBackground.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(AppBackground.toArgb())
        )

        setContent {
            // v2.16.0 -- ThemeMode (Terang/Sistem/Gelap) dihapus total.
            // v8.0.0 -- toggle preset ganda `useAltTheme` (v7.1.0) DIHAPUS
            // TOTAL (rombak tema ke Material 3 murni, lihat Theme.kt) --
            // status/nav bar sekarang statis `AppBackground`, tidak perlu
            // `SideEffect` reaktif lagi (cuma 1 warna, tidak pernah berubah).
            // v8.23.2 -- `themeStyle` dikoleksi di sini (Glassmorphism/
            // Neumorphism, DataStore via MainViewModel) & diteruskan ke
            // PromptVaultTheme supaya CompositionLocal (LocalThemeStyle,
            // Theme.kt) tersedia utk seluruh subtree, termasuk TactileSurface.
            val themeStyle by viewModel.themeStyle.collectAsStateWithLifecycle()
            PromptVaultTheme(themeStyle = themeStyle) {
                // [Batch 1.0.37] Cosmic Orange: `colorScheme.background` transparan, latar ruang angkasa + ornamen.
                // [Batch 1.0.39] Latar = layer offscreen statis yang dirender SEKALI (tiap frame cuma 1 blit), maka ia
                // WAJIB saudara (sibling) Surface, BUKAN modifier-nya: kalau menempel di Surface, seluruh isi layar ikut
                // masuk layer dan dirender ulang tiap frame scroll (lebih parah). Gaya lain: tidak ada node tambahan.
                Box(modifier = Modifier.fillMaxSize()) {
                if (themeStyle == ThemeStyleOption.COSMIC_ORANGE) {
                    Box(modifier = Modifier.fillMaxSize().cosmicBackdrop())
                } else if (themeStyle == ThemeStyleOption.MIDNIGHT_FOREST) {
                    // [Batch 1.0.43] Midnight Forest: aturan sama dengan Cosmic (layer offscreen statis, WAJIB saudara Surface).
                    Box(modifier = Modifier.fillMaxSize().forestBackdrop())
                } else if (themeStyle == ThemeStyleOption.DESERT_TITANIUM) {
                    // [Batch 1.0.98] Desert Titanium: aturan sama (layer offscreen statis, WAJIB saudara Surface).
                    Box(modifier = Modifier.fillMaxSize().desertBackdrop())
                } else if (themeStyle == ThemeStyleOption.BURGUNDY_FROST) {
                    // [Batch 1.0.100] Burgundy Frost: aturan sama (layer offscreen statis, WAJIB saudara Surface).
                    Box(modifier = Modifier.fillMaxSize().burgundyBackdrop())
                } else if (themeStyle == ThemeStyleOption.SAKURA_MIDNIGHT) {
                    // [Batch 1.0.108] Sakura Midnight: aturan sama (layer offscreen statis, WAJIB saudara Surface).
                    Box(modifier = Modifier.fillMaxSize().sakuraBackdrop())
                }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PromptVaultRoot(
                        viewModel = viewModel,
                        legacyPermissionRecheckTrigger = legacyPermissionRecheckTrigger,
                        onRequestLegacyStoragePermission = {
                            legacyStoragePermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.READ_EXTERNAL_STORAGE,
                                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                                )
                            )
                        },
                        onPickSafFolder = { safTreePickerLauncher.launch(null) },
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )
                }
                }
            }
        }
    }

    /**
     * [Batch 1.0.121] Tiap aplikasi kembali ke latar depan, cek ulang rilis terbaru untuk lencana "Update vX" di Beranda. Sebelumnya
     * cek hanya jalan sekali saat proses dibuat, jadi rilis yang terbit selagi proses masih hidup di recents tidak pernah tampil.
     * `refreshUpdateSilently` membatasi frekuensi sendiri (jeda minimum, satu putaran sekaligus), jadi aman dipanggil di sini.
     */
    override fun onStart() {
        super.onStart()
        viewModel.refreshUpdateSilently()
    }
}

/** Durasi transisi back (ms): layar keluar bergeser penuh ke tepi, layar tujuan bergeser paralaks dari belakangnya. */
private const val NAV_POP_MS = 320

/**
 * [Batch 1.0.82] Easing gestur back (predictive): awal landai (kemiringan awal 0,7) lalu melambat lembut sampai berhenti di
 * ujung. Sebelumnya `LinearEasing` (kecepatan konstan, berhenti mendadak), yang terasa kaku: pada video user (Android 16)
 * layar diam (offset 0) selama indikator back sistem ditarik, lalu meluncur linier ke kanan saat gestur dilepas. Penyebab
 * layar tidak ikut bergerak saat ditarik BELUM terbukti (sistem/OEM tidak mengirim progres, atau progres tidak diterapkan).
 */
private val NAV_POP_GESTURE_EASING = CubicBezierEasing(0.35f, 0.25f, 0.25f, 1f)

/**
 * [Batch 1.0.84] Easing back yang BENAR-BENAR dipakai saat gestur dilepas dan saat tombol back ditekan: spec `popEnter` /
 * `popExit`, bukan spec predictive. Dari sumber NavHost (androidx): spec predictive hanya berlaku selama sistem mengirim
 * progres sapuan (`inPredictiveBack`); begitu gestur selesai (atau bila sistem tidak mengirim progres, seperti pada video user:
 * layar diam sampai jari dilepas) `onBackCompleted` -> `popBackStack`, dan animasi berjalan dari awal dengan spec pop.
 * Batch 1.0.82 hanya mengubah spec predictive, jadi tidak terasa di HP itu. Dulu `FastOutSlowInEasing` (awal lambat: layar
 * "menempel" sesaat setelah jari dilepas). Kini kurva decelerate Material (`EmphasizedDecelerate`): bergerak seketika, lalu
 * melambat halus sampai berhenti.
 */
private val NAV_POP_COMMIT_EASING = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

/** Layar tujuan menunggu di -1/4 lebar layar lalu bergeser ke posisi akhir (paralaks ala iOS). */
private const val NAV_POP_PARALLAX_DIVISOR = 4

@Composable
private fun PromptVaultRoot(
    viewModel: MainViewModel,
    legacyPermissionRecheckTrigger: Int,
    onRequestLegacyStoragePermission: () -> Unit,
    onPickSafFolder: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // [Batch 1.0.104] `getString` lewat `LocalResources` (peka konfigurasi), bukan `context.getString`: lint LocalContextGetResourceValueCall (run 107).
    val resources = androidx.compose.ui.platform.LocalResources.current
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    var onboardingDone by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(Unit) {
        val prefs = context.promptVaultDataStore.data.first()
        onboardingDone = prefs[onboardingDoneKey] ?: false
    }

    var hasStoragePermission by remember { mutableStateOf(hasManageStoragePermission(context)) }

    // Recheck otomatis: (1) tiap kali user kembali dari dialog izin sistem
    // (API 26-29) lewat legacyPermissionRecheckTrigger, dan (2) tiap kali
    // Activity resume (mis. user balik dari layar "Izin Akses Semua File" di
    // Setelan Android untuk API 30+) -- supaya user tidak harus tekan tombol
    // "cek ulang" manual tiap kali, tapi tombolnya tetap ada sebagai fallback.
    LaunchedEffect(legacyPermissionRecheckTrigger) {
        hasStoragePermission = hasManageStoragePermission(context)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasStoragePermission = hasManageStoragePermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (onboardingDone == null) return // jeda singkat sebelum splash native selesai, hindari flicker

    if (!hasStoragePermission) {
        PermissionGate(
            onPrimaryAction = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        "package:${context.packageName}".toUri()
                    )
                    context.startActivity(intent)
                } else {
                    // API 26-29: minta dialog izin runtime langsung (lebih cepat
                    // & jelas daripada melempar user ke halaman Setelan umum).
                    onRequestLegacyStoragePermission()
                }
            },
            onOpenAppSettings = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
                context.startActivity(intent)
            },
            onRecheck = { hasStoragePermission = hasManageStoragePermission(context) },
            showAppSettingsFallback = Build.VERSION.SDK_INT < Build.VERSION_CODES.R
        )
        return
    }

    if (onboardingDone == false) {
        OnboardingScreen(onFinished = {
            scope.launch {
                context.promptVaultDataStore.edit { it[onboardingDoneKey] = true }
                onboardingDone = true
            }
        })
        return
    }

    // [Fix audit permission edge-case, 2026-08-16] Diminta SEKALI di sini
    // (bukan di dalam PermissionGate storage di atas -- POST_NOTIFICATIONS
    // BUKAN gate wajib, app tetap 100% fungsional tanpanya, cuma notifikasi
    // ongoing auto-sort yang tidak tampil). Titik ini tepat setelah user
    // resmi masuk ke app (storage granted + onboarding selesai) -- konteks
    // paling wajar utk Android best-practice "minta izin saat relevan",
    // BUKAN saat AutoSortWorker tiba-tiba jalan di background tanpa UI utk
    // menampilkan dialog sama sekali. Lihat javadoc lengkap di
    // `notificationPermissionLauncher`/`notificationPermissionAskedKey`.
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val alreadyAsked = context.promptVaultDataStore.data.first()[notificationPermissionAskedKey] ?: false
            val alreadyGranted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!alreadyAsked && !alreadyGranted) {
                context.promptVaultDataStore.edit { it[notificationPermissionAskedKey] = true }
                onRequestNotificationPermission()
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        // [Fix layout/inset 2026-08-27] `imePadding()` di 1 titik fondasi ini
        // (bukan disebar ke 9 file layar) -- efek menjalar OTOMATIS ke SEMUA
        // tab/layar tanpa perlu disentuh satu-satu, pola sama persis
        // `GlassPanel`/`TactileSurface` (1 primitif diubah, seluruh app ikut).
        // Root cause sebelumnya: `enableEdgeToEdge()` (MainActivity.onCreate)
        // aktif TANPA `imePadding()` di mana pun & TANPA `windowSoftInputMode`
        // di AndroidManifest.xml -- keyboard menimpa konten alih-alih
        // mendorongnya, field input di bagian bawah form (mis. Tambah/Edit
        // Rule, 5 field) jadi ketutup/tidak kebaca ("truncated") saat diketik.
        // Scaffold+VaultTopBar (status bar) & contentWindowInsets (system
        // bars di body) SUDAH benar di semua 9 layar (diverifikasi grep --
        // semua konsumsi `padding` dari Scaffold), gap SATU-SATUNYA yang
        // ditemukan murni di sisi IME/keyboard.
        modifier = Modifier.imePadding(),
        // Transisi halus antar layar (geser + fade tipis, 220ms) -- sebelumnya
        // navigasi antar layar langsung potong instan tanpa transisi sama
        // sekali, terasa kaku dibanding sisa app yang sudah banyak animasi
        // kecil (press-scale, segmented control). Arah geser mengikuti
        // konvensi umum: masuk dari kanan, keluar (pop/back) ke kanan.
        enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 10 } },
        exitTransition = { fadeOut(tween(180)) },
        // [Batch 1.0.80] Transisi BACK (tombol + gestur) = geser ala iOS: layar keluar bergeser penuh ke tepi
        // (mengikuti jari saat predictive back), layar tujuan bergeser paralaks dari -1/4 lebar. TANPA fade/scale.
        // Akar masalah (video user, Android 16): Batch 1.0.69 membuat back jadi fade-through berurutan (keluar 70 ms,
        // masuk 150 ms tertunda), sehingga saat gestur layar keluar sudah lenyap pada ~1/3 sapuan, layar kosong,
        // baru layar tujuan memudar masuk. Fade-through itu dulu dipakai karena layar Cosmic/Midnight Forest
        // transparan (latar digambar sekali di root): geseran biasa menumpuk isi dua layar. Penumpukan kini
        // dicegah di [PopSheet] (layar yang keluar karena back diberi latar sendiri). Gestur memakai
        // [NAV_POP_GESTURE_EASING] (hanya selama sistem mengirim progres sapuan), tombol back dan gestur yang dilepas memakai
        // [NAV_POP_COMMIT_EASING] (Batch 1.0.84; dulu FastOutSlowIn). Navigasi MAJU tidak diubah.
        // [Batch 1.0.81] Arah back SELALU ke kanan (layar keluar ke kanan, layar tujuan masuk dari kiri), sama untuk tombol
        // back, sapuan dari tepi kiri, DAN sapuan dari tepi kanan. Sebelumnya predictive back membalik arah menurut sisi
        // sapuan (tepi kanan -> layar keluar ke kiri), jadi gestur kiri dan kanan saling berlawanan. Parameter sisi sapuan
        // (`swipeEdge`) sengaja diabaikan; DILARANG dipakai lagi untuk membalik arah tanpa permintaan eksplisit user.
        popEnterTransition = {
            slideInHorizontally(tween(NAV_POP_MS, easing = NAV_POP_COMMIT_EASING)) { -it / NAV_POP_PARALLAX_DIVISOR }
        },
        popExitTransition = {
            slideOutHorizontally(tween(NAV_POP_MS, easing = NAV_POP_COMMIT_EASING)) { it }
        },
        predictivePopEnterTransition = { _ ->
            slideInHorizontally(tween(NAV_POP_MS, easing = NAV_POP_GESTURE_EASING)) { -it / NAV_POP_PARALLAX_DIVISOR }
        },
        predictivePopExitTransition = { _ ->
            slideOutHorizontally(tween(NAV_POP_MS, easing = NAV_POP_GESTURE_EASING)) { it }
        }
    ) {
        vaultComposable(navController, Routes.HOME) {
            val rules by viewModel.rules.collectAsStateWithLifecycle()
            val interval by viewModel.intervalMinutes.collectAsStateWithLifecycle()
            // [Fix Auto-Sort ON/OFF, 2026-08-21]
            val autoSortEnabledHome by viewModel.autoSortEnabled.collectAsStateWithLifecycle()
            val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
            val summary by viewModel.lastScanSummary.collectAsStateWithLifecycle()
            val skipped by viewModel.lastSkippedFiles.collectAsStateWithLifecycle()
            val scanFeedback by viewModel.scanFeedback.collectAsStateWithLifecycle()
            val homeStats by viewModel.homeStats.collectAsStateWithLifecycle()
            val themeStyleHome by viewModel.themeStyle.collectAsStateWithLifecycle()
            // [Batch 1.0.82, diperluas Batch 1.0.123] Lencana pembaruan di Beranda: "Update vX" (membuka Pengaturan) atau centang
            // "Versi terbaru" bila versi terpasang sudah terbaru.
            val updateBadge by viewModel.updateBadge.collectAsStateWithLifecycle()

            HomeScreen(
                ruleCount = rules.count { it.enabled },
                intervalMinutes = interval,
                autoSortEnabled = autoSortEnabledHome,
                isScanning = isScanning,
                lastScanSummary = summary,
                hasSkippedFiles = skipped.isNotEmpty(),
                homeStats = homeStats,
                scanFeedback = scanFeedback,
                onScanFeedbackConsumed = { viewModel.consumeScanFeedback() },
                onScanNow = { viewModel.runManualScan() },
                onOpenRules = { navController.navigate(Routes.RULES) },
                onOpenLog = { navController.navigate(Routes.ACTIVITY_LOG) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenDiagnostics = { navController.navigate(Routes.DIAGNOSTICS) },
                onOpenSkippedFiles = { navController.navigate(Routes.SKIPPED_FILES) },
                onOpenPanduan = { navController.navigate(Routes.PANDUAN) },
                onOpenStatistics = { navController.navigate(Routes.STATISTICS) },
                themeStyle = themeStyleHome,
                onSelectThemeStyle = { viewModel.setThemeStyle(it) },
                updateBadge = updateBadge,
                onOpenUpdate = { navController.navigate(Routes.SETTINGS) },
                // [Batch 1.0.103] Halaman Shizuku kini tab ketiga di navbar Beranda (dulu rute sendiri dari Pengaturan). State dikumpulkan
                // DI DALAM lambda ini: hanya terkomposisi (dan hanya mengumpulkan flow) saat tab Shizuku tampil.
                shizukuContent = {
                    val shizukuStatus by viewModel.shizukuStatus.collectAsStateWithLifecycle()
                    val shizukuDestPath by viewModel.shizukuDestPath.collectAsStateWithLifecycle()
                    val useShizuku by viewModel.useShizuku.collectAsStateWithLifecycle()
                    ShizukuTab(
                        shizukuStatus = shizukuStatus,
                        useShizuku = useShizuku,
                        shizukuDestPath = shizukuDestPath,
                        onUseShizukuChanged = { viewModel.setUseShizuku(it) },
                        onShizukuDestPathChanged = { viewModel.setShizukuDestPath(it) },
                        onRequestPermission = {
                            viewModel.requestShizukuPermission { showShizukuOutcome(context, it) }
                        },
                        onRefreshStatus = { viewModel.refreshShizukuStatus() },
                        onRecheckStatus = { viewModel.recheckShizukuStatus { showShizukuOutcome(context, it) } },
                        onOpenShizukuApp = { openShizukuApp(context) }
                    )
                }
            )
        }
        vaultComposable(navController, Routes.STATISTICS) {
            val statisticsData by viewModel.statisticsData.collectAsStateWithLifecycle()
            com.elprompter.promptvault.ui.screens.StatisticsScreen(
                data = statisticsData,
                onBack = { navController.popBackStack() }
            )
        }
        vaultComposable(navController, Routes.PANDUAN) {
            PanduanScreen(onBack = { navController.popBackStack() })
        }
        vaultComposable(navController, Routes.RULES) {
            val rules by viewModel.rules.collectAsStateWithLifecycle()
            var overlapIds by remember { mutableStateOf(setOf<String>()) }
            LaunchedEffect(rules) {
                overlapIds = viewModel.findAllOverlaps().keys.map { it.id }.toSet()
            }
            val ruleSaveFeedback by viewModel.ruleSaveFeedback.collectAsStateWithLifecycle()
            val ruleRecovery by viewModel.ruleRecovery.collectAsStateWithLifecycle()
            RuleListScreen(
                rules = rules,
                overlappingRuleIds = overlapIds,
                onToggleEnabled = { rule, enabled -> viewModel.saveRule(rule.copy(enabled = enabled)) },
                onMoveUp = { rule -> viewModel.moveRuleUp(rule.id) },
                onMoveDown = { rule -> viewModel.moveRuleDown(rule.id) },
                onEditRule = { rule -> navController.navigate(Routes.addEditRule(rule.id)) },
                onDeleteRule = { rule -> viewModel.deleteRule(rule.id) },
                onAddRule = { navController.navigate(Routes.addEditRule(null)) },
                ruleSaveFeedback = ruleSaveFeedback,
                onRuleSaveFeedbackConsumed = { viewModel.consumeRuleSaveFeedback() },
                recovery = ruleRecovery,
                onScanRecoveryDocuments = { viewModel.scanRuleRecoveryFromDocuments() },
                onScanRecoveryTree = { uri -> viewModel.scanRuleRecoveryFromTree(uri) },
                onDismissRecoveryBanner = { viewModel.dismissRuleRecoveryBanner() },
                onRestoreRecovered = { ids, onDone -> viewModel.restoreRecoveredRules(ids, onDone) },
                onBack = { navController.popBackStack() }
            )
        }
        vaultComposable(
            navController,
            Routes.ADD_EDIT_RULE,
            arguments = listOf(navArgument("ruleId") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val ruleId = backStackEntry.arguments?.getString("ruleId")?.ifBlank { null }
            val rules by viewModel.rules.collectAsStateWithLifecycle()
            val existing = rules.firstOrNull { it.id == ruleId }
            AddEditRuleScreen(
                existingRule = existing,
                onCheckBeforeSave = { rule -> viewModel.checkBeforeSave(rule) },
                onPreviewPattern = { pattern, excludePattern -> viewModel.previewPattern(pattern, excludePattern) },
                onSave = { rule, removeDuplicateRuleId ->
                    // announce=true: technical debt closure v2.16.0, lihat
                    // MainViewModel.RuleSaveFeedback -- Snackbar konfirmasi
                    // muncul di RuleListScreen setelah pop kembali ke sana.
                    // [Fix bug laporan user 2026-08-27] SEBELUMNYA popBackStack()
                    // dipanggil LANGSUNG tanpa menunggu tulis DataStore selesai --
                    // kalau user buka lagi Edit rule yang sama sebelum tulisan
                    // rampung, toggle (mis. "Tahan versi .zip terbaru") kelihatan
                    // balik OFF krn baca data lama. Sekarang tunggu Job simpan
                    // (saveRuleJob.join()) SEBELUM pindah layar -- lihat KDoc
                    // lengkap di MainViewModel.saveRule().
                    val saveRuleJob = viewModel.saveRule(rule, removeDuplicateRuleId, announce = true)
                    scope.launch {
                        saveRuleJob.join()
                        navController.popBackStack()
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }
        vaultComposable(navController, Routes.ACTIVITY_LOG) {
            val logEntries by viewModel.logEntries.collectAsStateWithLifecycle()
            val history by viewModel.undoableHistory.collectAsStateWithLifecycle()
            ActivityLogScreen(
                logEntries = logEntries,
                undoableHistory = history,
                onUndo = { entry -> viewModel.undoMove(entry) },
                onUndoMultiple = { entries -> viewModel.undoMultiple(entries) },
                onBack = { navController.popBackStack() }
            )
        }
        vaultComposable(navController, Routes.SETTINGS) {
            val interval by viewModel.intervalMinutes.collectAsStateWithLifecycle()
            // [Fix Auto-Sort ON/OFF, 2026-08-21]
            val autoSortEnabled by viewModel.autoSortEnabled.collectAsStateWithLifecycle()
            val conflictStrategy by viewModel.conflictStrategy.collectAsStateWithLifecycle()
            val scanConcurrency by viewModel.scanConcurrency.collectAsStateWithLifecycle()
            val safTreeUri by viewModel.safTreeUri.collectAsStateWithLifecycle()
            val safAccessLost by viewModel.safAccessLost.collectAsStateWithLifecycle()
            // [Fitur baru 2026-08-18, "selamatkan uninstall"] lihat KDoc lengkap di MainViewModel.
            val vaultRestoreOffer by viewModel.vaultRestoreOffer.collectAsStateWithLifecycle()
            // [Fitur baru 2026-08-19, Release Downloader Spec]
            val updateCheckState by viewModel.updateCheckState.collectAsStateWithLifecycle()
            val downloadState by viewModel.downloadState.collectAsStateWithLifecycle()
            // [Fitur baru 2026-08-20] PAT GitHub opsional, lihat KDoc lengkap di MainViewModel/SettingsRepository.
            val githubToken by viewModel.githubToken.collectAsStateWithLifecycle()
            SettingsScreen(
                currentIntervalMinutes = interval,
                onIntervalSelected = { viewModel.setIntervalMinutes(it) },
                autoSortEnabled = autoSortEnabled,
                onAutoSortEnabledChanged = { viewModel.setAutoSortEnabled(it) },
                currentConflictStrategy = conflictStrategy,
                onConflictStrategySelected = { viewModel.setConflictStrategy(it) },
                currentScanConcurrency = scanConcurrency,
                onScanConcurrencySelected = { viewModel.setScanConcurrency(it) },
                onExportRulesToFile = { uri, cb -> viewModel.exportRulesToFile(uri, cb) },
                onImportRequested = { text, cb -> viewModel.importRulesJson(text, cb) },
                onImportRulesFromFile = { uri, cb -> viewModel.importRulesFromFile(uri, cb) },
                safTreeUri = safTreeUri,
                safAccessLost = safAccessLost,
                onPickSafFolder = onPickSafFolder,
                onClearSafFolder = { viewModel.clearSafTreeUri() },
                vaultRestoreOffer = vaultRestoreOffer,
                onConfirmVaultRestore = { viewModel.confirmVaultRestore() },
                onDismissVaultRestore = { viewModel.dismissVaultRestoreOffer() },
                onOpenPanduan = { navController.navigate(Routes.PANDUAN) },
                updateCheckState = updateCheckState,
                downloadState = downloadState,
                onCheckForUpdate = { viewModel.checkForUpdate() },
                onDismissUpdateCheck = { viewModel.dismissUpdateCheck() },
                onDownloadUpdate = { asset -> viewModel.downloadUpdate(asset) },
                onInstallUpdate = { filePath ->
                    viewModel.installUpdate(
                        filePath = filePath,
                        onSilentStarted = {
                            Toast.makeText(context, R.string.update_silent_installing, Toast.LENGTH_LONG).show()
                        },
                        onSilentFailed = { detail ->
                            Toast.makeText(
                                context,
                                resources.getString(R.string.update_silent_failed, detail.take(SILENT_FAIL_TOAST_CHARS)),
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        onFallback = { installApk(context, filePath) }
                    )
                },
                githubToken = githubToken,
                onGithubTokenChanged = { viewModel.setGithubToken(it) },
                onClearGithubToken = { viewModel.clearGithubToken() },
                onBack = { navController.popBackStack() }
            )
        }
        vaultComposable(navController, Routes.DIAGNOSTICS) {
            var fileNames by remember { mutableStateOf<List<String>>(emptyList()) }
            LaunchedEffect(Unit) { fileNames = viewModel.listDownloadsFileNames() }
            DiagnosticsScreen(
                downloadsFileNames = fileNames,
                onBack = { navController.popBackStack() }
            )
        }
        vaultComposable(navController, Routes.SKIPPED_FILES) {
            val skipped by viewModel.lastSkippedFiles.collectAsStateWithLifecycle()
            // UI-09 fix: lastScanSummary null == belum pernah scan sekalipun
            // sekali sejak app dibuka -- diteruskan sbg sinyal eksplisit ke
            // SkippedFilesScreen supaya empty state tidak lagi ambigu.
            val summary by viewModel.lastScanSummary.collectAsStateWithLifecycle()
            SkippedFilesScreen(
                skipped = skipped,
                hasScannedBefore = summary != null,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

/**
 * [Batch 1.0.80] `composable` + [PopSheet]: pembungkus tunggal untuk semua tujuan NavHost, supaya layar yang keluar
 * karena back tidak menumpuk dengan layar tujuan pada tema berlatar transparan.
 */
private fun NavGraphBuilder.vaultComposable(
    navController: NavController,
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit
) {
    composable(route = route, arguments = arguments) { entry ->
        val animatedScope = this
        PopSheet(animatedScope, navController, entry) { animatedScope.content(entry) }
    }
}

/**
 * Layar yang sedang KELUAR karena back (gestur atau tombol) menggambar latar temanya sendiri di bawah isinya, jadi
 * opak saat bergeser: isi layar tujuan di baliknya tidak tembus (tidak ada teks dobel). Hanya untuk Cosmic Orange dan
 * Midnight Forest (latar `colorScheme.background` transparan); tema lain sudah opak lewat `Scaffold`. Latar disalin
 * hanya selama layar keluar (satu layer offscreen tambahan, dirender sekali), bukan di tiap layar.
 *
 * [Batch 1.0.81] Pembeda maju vs back memakai `NavController.previousBackStackEntry` (API publik), bukan
 * `currentBackStack.value` (API terbatas `RestrictedApi` + `StateFlowValueCalledInComposition`, 2 error lint run 84).
 * Layar yang keluar karena navigasi MAJU selalu persis entri sebelum yang teratas, jadi bukan "keluar karena back".
 * Layar yang keluar karena back bukan entri itu: saat gestur masih berjalan ia teratas, setelah pop ia sudah tidak ada.
 */
@Composable
private fun PopSheet(
    animatedScope: AnimatedContentScope,
    navController: NavController,
    entry: NavBackStackEntry,
    content: @Composable () -> Unit
) {
    val leaving = animatedScope.transition.targetState == EnterExitState.PostExit
    val leavingByBack = leaving && entry != navController.previousBackStackEntry
    val themeStyle = LocalThemeStyle.current
    Box(modifier = Modifier.fillMaxSize()) {
        if (leavingByBack) {
            when (themeStyle) {
                ThemeStyleOption.COSMIC_ORANGE -> Box(modifier = Modifier.fillMaxSize().cosmicBackdrop())
                ThemeStyleOption.MIDNIGHT_FOREST -> Box(modifier = Modifier.fillMaxSize().forestBackdrop())
                ThemeStyleOption.DESERT_TITANIUM -> Box(modifier = Modifier.fillMaxSize().desertBackdrop())
                ThemeStyleOption.BURGUNDY_FROST -> Box(modifier = Modifier.fillMaxSize().burgundyBackdrop())
                ThemeStyleOption.SAKURA_MIDNIGHT -> Box(modifier = Modifier.fillMaxSize().sakuraBackdrop())
                else -> Unit
            }
        }
        content()
    }
}

@Composable
private fun PermissionGate(
    onPrimaryAction: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRecheck: () -> Unit,
    showAppSettingsFallback: Boolean
) {
    val colors = MaterialTheme.colorScheme
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(colors.primary, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(32.dp))
            }
            Text(stringResource(R.string.permission_gate_title), style = MaterialTheme.typography.headlineSmall, color = colors.onBackground)
            Text(
                stringResource(R.string.permission_gate_message),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onBackground
            )
            Button(
                onClick = onPrimaryAction,
                colors = ButtonDefaults.buttonColors(containerColor = colors.secondary, contentColor = colors.onSecondary),
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.permission_gate_open_settings)) }
            OutlinedButton(
                onClick = onRecheck,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.permission_gate_recheck)) }
            // Fallback khusus API 26-29: kalau user pernah menolak dialog izin
            // dan Android tidak akan menampilkannya lagi otomatis (permanently
            // denied), satu-satunya jalan adalah pengaturan aplikasi manual.
            if (showAppSettingsFallback) {
                OutlinedButton(
                    onClick = onOpenAppSettings,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.permission_gate_denied_fallback)) }
            }
        }
    }
}

/**
 * SDK 30+ (R): dicek lewat MANAGE_EXTERNAL_STORAGE ("All files access").
 * SDK 26-29: TIDAK ADA all-files-access -- app harus benar-benar pakai izin
 * runtime READ/WRITE_EXTERNAL_STORAGE biasa. Sebelum v2.3.7 fungsi ini
 * hardcode `true` untuk seluruh rentang SDK 26-29, jadi layar "Izin
 * Diperlukan" tidak pernah muncul dan operasi file gagal diam-diam di device
 * lawas yang belum pernah memberi izin. Lihat PROJECT_STATE.md.
 */
private fun hasManageStoragePermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        val readGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        val writeGranted = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            // WRITE_EXTERNAL_STORAGE dideklarasikan maxSdkVersion=28 di manifest
            // (tidak relevan lagi di atas itu); READ saja cukup untuk API 29.
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        readGranted && writeGranted
    }
}

/** Batch 1.0.102: umpan balik nyata untuk aksi manual di halaman Shizuku (sebelumnya tombol tanpa toast sama sekali). */
private fun showShizukuOutcome(context: Context, outcome: ShizukuManager.Outcome) {
    val message = when (outcome.status) {
        ShizukuManager.Status.READY -> R.string.shizuku_fb_ready
        ShizukuManager.Status.PERMISSION_DENIED ->
            if (outcome.permanentlyDenied) R.string.shizuku_fb_denied_forever else R.string.shizuku_fb_denied
        ShizukuManager.Status.NOT_RUNNING, ShizukuManager.Status.NOT_INSTALLED -> R.string.shizuku_fb_not_running
        ShizukuManager.Status.BINDING -> R.string.shizuku_fb_binding
        ShizukuManager.Status.ERROR -> R.string.shizuku_fb_error
    }
    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
}

/** Batch 1.0.102: buka aplikasi Shizuku (izin bisa diberikan manual di sana); toast bila tidak terpasang/tidak terlihat. */
private fun openShizukuApp(context: Context) {
    val launch = context.packageManager.getLaunchIntentForPackage(ShizukuManager.MANAGER_PACKAGE)
    if (launch == null) {
        Toast.makeText(context, R.string.shizuku_open_app_missing, Toast.LENGTH_LONG).show()
    } else {
        context.startActivity(launch)
    }
}

/** Batch 1.0.101: panjang maksimum rincian kegagalan instal diam-diam di toast (rincian penuh ada di log Pemulihan). */
private const val SILENT_FAIL_TOAST_CHARS = 160

/**
 * [Fitur baru 2026-08-19, Release Downloader Spec] Picu instalasi APK yang
 * sudah selesai diunduh ke cacheDir/updates/ ([UpdateRepository.downloadApk])
 * lewat dialog installer sistem. Sejak Batch 1.0.99 ini jalur CADANGAN: bila
 * Shizuku siap, `MainViewModel.installUpdate` memasang diam-diam lewat
 * `pm install` dan baru memanggil fungsi ini bila gagal/tidak siap (tanpa
 * Shizuku, app pihak ketiga tidak boleh self-install tanpa konfirmasi user,
 * itu batasan OS). Reuse FileProvider yang SUDAH dideklarasikan di
 * manifest (authorities `${applicationId}.fileprovider`, sebelumnya
 * disiapkan tapi belum ada pemakai nyata) -- content:// URI wajib sejak
 * Android 7 (scoped file access), file:// URI langsung akan ditolak sistem.
 */
private fun installApk(context: Context, apkFilePath: String) {
    val apkFile = File(apkFilePath)
    val apkUri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
    val installIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(apkUri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(installIntent)
}
