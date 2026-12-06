import io.gitlab.arturbosch.detekt.Detekt
import java.util.Properties
import java.io.FileInputStream
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
    // [Batch 1.0.0, adaptasi CI Boomly] detekt dideklarasikan di modul ini (bukan root).
    // [Batch 1.0.15, toolchain tahap 3] detekt 1.23.6 -> 1.23.8 (dibangun thd Kotlin 2.0.21 = Kotlin proyek; 1.23.6 dibangun thd 1.9.23). Rollback: 1.23.6.
    // [Batch 1.0.57] Kotlin proyek 2.2.21 > Kotlin detekt 1.23.8 (2.0.21): detekt tidak dinaikkan (satu variabel per batch); false positive detekt typed pada Kotlin 2.2 dilaporkan komunitas -> baca laporan CI dulu.
    // [Batch 1.0.90] Kotlin proyek 2.3.21: komunitas melaporkan banyak false positive detekt 1.23.x TYPED di Kotlin 2.3 (detekt polos tak terdampak). Bila `detektDebug` melonjak: bukti dulu, baru putuskan.
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties()
if (keystorePropsFile.exists()) {
    keystoreProps.load(FileInputStream(keystorePropsFile))
}

android {
    namespace = "com.elprompter.promptvault"
    // [Batch 1.0.12, toolchain tahap 2] compileSdk 34 -> 35 (didukung AGP 8.7.3). targetSdk TETAP 34 (perilaku runtime tidak berubah).
    // Rollback: kembalikan ke 34 (dan `android-34` di config/spotbugs/spotbugs.gradle.kts).
    // [Batch 1.0.23, toolchain tahap 5] compileSdk 35 -> 36 (min AGP 8.9.1; dipakai AGP 8.10.1). targetSdk TETAP 35 (perilaku runtime tidak berubah).
    // Rollback: kembalikan ke 35 (dan `android-35` di config/spotbugs/spotbugs.gradle.kts, AGP 8.7.3, Gradle 8.9).
    // [Batch 1.0.52, toolchain tahap 9b] compileSdk 36 -> 36.1 (Android 16 QPR2; min AGP 8.13.0 = dipakai 8.13.2). DSL resmi: `release(36) { minorApiLevel = 1 }`.
    // Butuh platform `android-36.1`: dipasang lewat sdkmanager di build.yml + android-artifact.yml; path `android.jar` SpotBugs diperbarui (config/spotbugs/spotbugs.gradle.kts).
    // targetSdk TETAP 36 (perilaku runtime tidak berubah). Rollback: `compileSdk = 36`, hapus 2 langkah sdkmanager di workflow, kembalikan `android-36` di spotbugs.gradle.kts.
    // [Batch 1.0.60, toolchain tahap 9d-2] compileSdk 36.1 -> 37 (Android 17; maks API AGP 9.2 = 37.0, dipakai AGP 9.2.0). Syarat AAR core/core-ktx 1.19.1 (compileSdk >= 37 + AGP >= 9.1.0).
    // Platform Android 17 dipublikasikan bernama `android-37.0`: dipasang lewat sdkmanager di build.yml + android-artifact.yml (fallback `android-37`); path `android.jar` SpotBugs diperbarui.
    // targetSdk TETAP 36 (perilaku runtime tidak berubah; targetSdk 37 = batch terpisah + uji device). Rollback: `release(36) { minorApiLevel = 1 }`, platform `android-36.1` di workflow dan spotbugs.gradle.kts.
    // [Batch 1.0.64, toolchain tahap 9d-4] compileSdk 37 -> 37.1 (Android 17 QPR1). Syarat AAR Compose 1.13.0 / BOM 2026.11.01 (terbukti CI run 299: minimal compileSdk 37.1).
    // DSL resmi: `release(37) { minorApiLevel = 1 }` (pola sama dengan 36.1 di Batch 1.0.52). AGP 9.2.0 tertulis "maks API 37.0" (catatan rilis resmi): 37.1 DI LUAR yang diuji AGP;
    // peringatan itu ditekan lewat `android.suppressUnsupportedCompileSdk=37.1` di gradle.properties. Penerimaan 37.1 oleh AGP 9.2.0 = NOT VERIFIED sampai CI.
    // Platform `android-37.1` dipasang lewat sdkmanager di build.yml + android-artifact.yml; path `android.jar` SpotBugs diperbarui. targetSdk TETAP 36.
    // Rollback: `release(37)`, BOM 2026.09.00, hapus baris suppress, platform `android-37.0` di workflow dan spotbugs.gradle.kts (baseline hijau = CI run 67).
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    // [GOVERNANCE 2026-08-27] Versi WAJIB 100% otomatis dari GitHub, TIDAK
    // BOLEH ada bump manual lagi -- lihat rule pinned di PROJECT_STATE.md.
    // GITHUB_RUN_NUMBER = env var bawaan default tiap job GitHub Actions
    // (auto-tersedia ke semua step `run:` termasuk `./gradlew`, 0 setup
    // workflow tambahan diperlukan). Fallback hanya kepakai utk build DI
    // LUAR CI (mis. lint/test lokal Termux) -- APK release nyata SELALU
    // lewat workflow, jadi selalu dapat run number asli.
    val githubRunNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull()

    defaultConfig {
        applicationId = "com.elprompter.promptvault"
        minSdk = 26
        // [Batch 1.0.16, toolchain tahap 4] targetSdk 34 -> 35 (Android 15). Hanya angka ini yang berubah; butuh uji device (lihat PROJECT_STATE).
        // Rollback: kembalikan ke 34.
        // [Batch 1.0.26] targetSdk 35 -> 36 (Android 16). Orientasi portrait di layar >= 600dp dipertahankan lewat properti opt-out di AndroidManifest.xml.
        // Rollback: kembalikan ke 35 dan hapus properti PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY.
        targetSdk = 36
        versionCode = githubRunNumber ?: 1
        versionName = githubRunNumber?.let { "1.0.$it" } ?: "1.0.0-dev"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val ksPath = System.getenv("ANDROID_KEYSTORE_PATH") ?: keystoreProps.getProperty("storeFile")
            if (ksPath != null && file(ksPath).exists()) {
                storeFile = file(ksPath)
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD") ?: keystoreProps.getProperty("storePassword")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS") ?: keystoreProps.getProperty("keyAlias")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD") ?: keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // [Batch 1.0.73] R8 (shrink + optimize) dan resource shrinking AKTIF di release atas permintaan eksplisit user
            // ("jangan sampai merusak logika"). Pengaman: (1) obfuscation DIMATIKAN lewat `-dontobfuscate` di proguard-rules.pro, jadi
            // nama kelas/anggota tidak berubah (enum disimpan per nama, nama worker tersimpan di WorkManager, kelas Shizuku UserService,
            // nama kelas di pesan error/CrashLogger tetap utuh; stacktrace mentah terbaca tanpa mapping.txt); (2) keep rule
            // serialization/WorkManager/Shizuku/enum di proguard-rules.pro; (3) `debug` TIDAK diminify. Catatan lama: v8.34.0 mengaktifkan R8
            // lalu v8.34.1 (2026-08-27) me-rollback atas laporan regresi TANPA crash log; penyebabnya TIDAK pernah terbukti.
            // R8 hanya terbukti di `build.yml` (`assembleRelease`); perilaku di HP NOT VERIFIED.
            // Rollback: `isMinifyEnabled = false` dan `isShrinkResources = false` (proguard-rules.pro boleh dibiarkan).
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            isMinifyEnabled = false
        }
    }

    // [Batch 1.0.90, waktu build] `assembleRelease` (build.yml) otomatis menjalankan lintVital (lint varian release, hanya isu Fatal) sebelum APK jadi; lint penuh sudah jalan di
    // `android-artifact.yml` (`lintDebug`, paralel, non-blocking). Perkiraan hemat ~15-30 dtk: NOT VERIFIED (tak ada rincian per task build.yml). Isi APK tidak berubah; efek samping: isu Fatal
    // khusus varian release tak lagi menggagalkan build rilis. Rollback: hapus blok `lint {}` ini.
    lint {
        checkReleaseBuilds = false
        // [Batch 1.0.94, waktu CI] `lintDebug` menjalankan analisis terpisah untuk file tes (`lintAnalyzeDebugUnitTest`, `lintAnalyzeDebugAndroidTest`,
        // `generateDebug{UnitTest,AndroidTest}LintModel`) = ~29 dtk di run 97 (15 + 8 + 6). `ignoreTestSources = true` = saran resmi tim lint untuk
        // mempercepat ("lint should really ignore all test sources"). Konsekuensi (dokumentasi DSL): pemeriksaan khusus file tes dan penghitungan pemakaian
        // resource dari file tes ikut hilang. Dicek di sumber: satu-satunya tes yang memakai `R.*` (4 string notifikasi) juga dipakai di `src/main`, jadi
        // `UnusedResources` tidak diharapkan muncul; `src/androidTest` tidak ada. Penghematan = PERKIRAAN dari log, NOT VERIFIED. Rollback: hapus baris ini.
        ignoreTestSources = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        // [Fitur baru 2026-08-17, integrasi Shizuku] Wajib true supaya
        // app/src/main/aidl/.../IFileOpsService.aidl digenerate jadi
        // Stub/Proxy Kotlin oleh AGP -- lihat shizuku/ package.
        aidl = true
    }
    // [Batch 1.0.15, toolchain tahap 3] `composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }` dihapus: compiler Compose kini
    // plugin `org.jetbrains.kotlin.plugin.compose` (versi = Kotlin; 2.2.21 sejak Batch 1.0.57), lihat blok `kotlin { compilerOptions }` di bawah (strong skipping).
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    // [v8.22.21 ROLLBACK] Robolectric DIHAPUS LAGI -- exit value 10 (OOM
    // silent-crash) TERULANG PERSIS sama walau 2 lapis mitigasi v8.22.16
    // (maxParallelForks=1 + maxHeapSize=2048m + testDebugUnitTest-only)
    // SUDAH aktif jalan (baru bisa dites nyata sekarang, DSL-nya sempat
    // salah syntax di v8.22.19->20). Sesuai kontingensi yang SUDAH ditulis
    // eksplisit di v8.22.16: "kalau MASIH merah dgn sinyal OOM yang sama
    // meski sudah 2 lapis mitigasi -> skip Robolectric permanen, terima
    // reboot-survival end-to-end sbg gap test terdokumentasi". Runner CI
    // (~7GB) terbukti tidak cukup utk Robolectric shadow-classload Android
    // SDK + Gradle/Kotlin daemon resident, TERLEPAS dari tuning heap/fork.
}

// [Batch 1.0.15, toolchain tahap 3] Strong skipping DIMATIKAN sengaja: sejak Kotlin 2.0.20 aktif otomatis dan mengubah perilaku rekomposisi
// (composable dengan parameter tak stabil jadi bisa di-skip, lambda otomatis di-remember). Compiler 1.5.14 sebelumnya memakai default mati,
// jadi mematikannya = perilaku UI sama dengan sebelum batch ini (zero-regression; tak bisa diuji di device dari sandbox). Mengaktifkan
// strong skipping = batch terpisah.
// [Batch 1.0.22] `enableStrongSkippingMode = false` (deprecated sejak Kotlin 2.0.20) -> `featureFlags` (API pengganti resmi, "What's new in Kotlin 2.0.20").
// Efek sama: strong skipping tetap mati. Rollback: `enableStrongSkippingMode = false` + hapus import `ComposeFeatureFlag`.
// [Batch 1.0.57, toolchain tahap 9c] `android { kotlinOptions { jvmTarget = "17" } }` dipindah ke `kotlin { compilerOptions { jvmTarget } }`: DSL `kotlinOptions` DEPRECATED sejak
// Kotlin 2.0 dan menjadi ERROR di Kotlin 2.2 (compatibility guide 2.2). Nilai sama (JVM 17), selaras `compileOptions` Java 17. Rollback: Kotlin 2.1.20 + blok lama di dalam `android {}`.
// [Batch 1.0.97, langkah 3 ulang] `composeCompiler { featureFlags = setOf(ComposeFeatureFlag.StrongSkipping.disabled()) }` DIHAPUS: di Kotlin 2.4.21 DSL itu ERROR kompilasi skrip
// (CI run 333, Batch 1.0.95; \"flag should be enabled by default and will be removed with Kotlin 2.5.0\"). Strong skipping TETAP MATI (keputusan terkunci) lewat opsi kompilator langsung
// `featureFlag=-StrongSkipping` (bentuk `-` = disabled, sama dengan `disabled()` milik DSL; sintaks dari dokumentasi Kotlin \"Compose compiler options\"; enum FeatureFlag + opsi CLI
// masih ada di plugin compose-compiler kotlinc 2.4.21). `-P` dan nilainya DUA elemen terpisah. Efek akhir (strong skipping benar-benar mati) NOT VERIFIED; opsi hilang di Kotlin 2.5.0.
// Rollback: Kotlin 2.3.21 (build.gradle.kts akar) + pulihkan import `org.jetbrains.kotlin.compose.compiler.gradle.ComposeFeatureFlag` dan blok
// `composeCompiler { featureFlags = setOf(ComposeFeatureFlag.StrongSkipping.disabled()) }` lalu hapus dua elemen `freeCompilerArgs` di bawah.
kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        freeCompilerArgs.addAll(
            "-P",
            "plugin:androidx.compose.compiler.plugins.kotlin:featureFlag=-StrongSkipping"
        )
    }
}

// [Batch 1.0.25] Room 2.7.0+ menghasilkan kode KOTLIN secara bawaan (`room.generateKotlin` = true) dengan aturan nullability lebih ketat, dan kelas
// hasil generate Kotlin masuk ke `tmp/kotlin-classes/debug` yang dipindai SpotBugs. `false` = tetap kode Java seperti Room 2.6.1 (satu variabel
// risiko per batch: hanya versi Room yang berubah). Mengganti ke Kotlin codegen = batch terpisah.
ksp {
    arg("room.generateKotlin", "false")
}

dependencies {
    // [Batch 1.0.18, toolchain tahap 2b cluster 4] core-ktx 1.13.1 -> 1.15.0 (30 Okt 2024; butuh compileSdk 35 = sudah, Batch 1.0.12). 1.16+ ditunda:
    // 1.16 beralih ke anotasi nullness JSpecify (strict hanya default di Kotlin 2.1+), 1.17+ butuh Kotlin 2.0 language level. Rollback: 1.13.1.
    // [Batch 1.0.54] ROLLBACK core-ktx 1.19.1 -> 1.15.0. Batch 1.0.53 (core-ktx 1.19.1) GAGAL di CI run 291 pada `checkDebugAarMetadata`: AAR `core` dan `core-ktx` 1.19.1 mewajibkan
    // compileSdk >= 37 DAN AGP >= 9.1.0 (proyek: compileSdk 36.1, AGP 8.13.2). Persyaratan ini tidak tertulis di catatan rilis AndroidX; satu-satunya bukti = log CI. Dikerjakan di Tahap 9d
    // (AGP 9.2 + compileSdk 37). Lint `GradleDependency` core-ktx tetap terbuka sampai itu.
    // [Batch 1.0.60, toolchain tahap 9d-2] core-ktx 1.15.0 -> 1.19.1 (versi yang disebut lint di CI run 63). Syarat AAR (terbukti CI run 291): compileSdk >= 37 + AGP >= 9.1.0 = terpenuhi sejak Batch 1.0.59 + compileSdk 37 di atas.
    // Risiko: 1.16+ memakai anotasi nullness JSpecify; Kotlin 2.2.21 memperlakukannya strict (pelanggaran = error kompilasi). Pemakaian androidx.core app terbatas (toUri, PackageInfoCompat, FileProvider, ContextCompat,
    // NotificationCompat/ManagerCompat, splashscreen). Rollback: 1.15.0 + compileSdk 36.1 (1.15.0 tidak butuh compileSdk 37).
    implementation("androidx.core:core-ktx:1.19.1")
    // [Batch 1.0.13, toolchain tahap 2b cluster 1] lifecycle 2.8.4 -> 2.8.7 (rilis 2.8.x terakhir; 2.9+ ditunda ke tahap Kotlin 2.0.x).
    // Rollback: kembalikan ketiganya ke 2.8.4.
    // [Batch 1.0.61/1.0.62, toolchain tahap 9d-3] lifecycle 2.8.7 -> 2.11.1 (versi yang disebut lint di CI run 64; ketiganya satu versi). Syarat catatan rilis resmi: Compose compileSdk 37 butuh AGP >= 9.2.0 = terpenuhi.
    // Rollback: kembalikan ketiganya ke 2.8.7 (BERSAMA BOM, navigation-compose, activity-compose di bawah).
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    // [Batch 1.0.14, toolchain tahap 2b cluster 2] activity-compose 1.9.1 -> 1.9.3 (rilis 1.9.x terakhir, 16 Okt 2024; 1.10+ ditunda).
    // Rollback: kembalikan ke 1.9.1.
    // [Batch 1.0.61/1.0.62, toolchain tahap 9d-3] activity-compose 1.9.3 -> 1.13.0 (versi yang disebut lint). Syarat (temuan sumber AndroidX, POM NOT VERIFIED): core-ktx >= 1.18.0-rc01 (1.19.1 = terpenuhi), lifecycle 2.9.4+
    // (2.11.1 = terpenuhi), Compose runtime/ui 1.9.2+ lewat navigationevent-compose (BOM 2026.09.00 = Compose 1.12.1 = terpenuhi). Rollback: 1.9.3 BERSAMA BOM dan lifecycle.
    implementation("androidx.activity:activity-compose:1.13.0")
    // [Batch 1.0.20, toolchain tahap 2b cluster 6] core-splashscreen 1.0.1 -> 1.2.0 (rilis stabil terbaru; compileSdk 35 = sudah, Batch 1.0.12).
    // Dipakai hanya lewat installSplashScreen() + Theme.SplashScreen (themes.xml). Rollback: 1.0.1.
    implementation("androidx.core:core-splashscreen:1.2.0")
    // [Batch 1.0.116, jank cold-start] profileinstaller dideklarasikan eksplisit: memasang Baseline Profile (`src/main/baseline-prof.txt`, dikompilasi AGP menjadi
    // `assets/dexopt/baseline.prof`) pada peluncuran pertama. Instal di luar Play (updater dalam-app / `pm install` Shizuku) TIDAK mengompilasi profil saat instal:
    // log HP 1.0.353 memuat `primary.prof: No such file or directory` tepat setelah tiap PACKAGE_UPDATED, artinya kode app jalan interpreter/JIT. Kompilasi AOT dari
    // profil terjadi di dexopt latar berikutnya (idle + mengisi daya), BUKAN seketika. Rollback: hapus baris ini dan `app/src/main/baseline-prof.txt`.
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")

    // [Batch 1.0.21, toolchain tahap 2b cluster 7, DIGABUNG] compose-bom 2024.06.00 -> 2025.02.00 (Compose 1.6.8 -> 1.7.8, material3 1.2.1 -> 1.3.1;
    // BOM terakhir di jalur Compose 1.7.x) + navigation-compose 2.7.7 -> 2.8.9 (rilis 2.8.x terakhir). Satu batch karena navigation-compose 2.8.x
    // mensyaratkan Compose runtime/ui/animation >= 1.7.0: dinaikkan sendirian ia menyeret Compose inti ke 1.7 sementara BOM menahan 1.6.8 (versi campuran).
    // Compose 1.8+ dan navigation 2.9+ ditunda (belum terbukti terbaca Kotlin 2.0.21). Rollback: BOM 2024.06.00 DAN navigation-compose 2.7.7 sekaligus.
    // [Batch 1.0.62, toolchain tahap 9d-3 ulang] compose-bom 2025.02.00 -> 2026.09.00 (Compose 1.12.1; compileSdk 37 cukup) + navigation-compose 2.8.9 -> 2.10.2 (satu paket; rilis 2.10 memuat
    // Compose compileSdk 37 + syarat AGP >= 9.2.0 = terpenuhi). BOM 2026.11.01 (Compose 1.13.0) DITUNDA ke 9d-4: Batch 1.0.61 GAGAL di CI run 299 (`:app:checkDebugAarMetadata`): AAR Compose 1.13.0
    // mewajibkan compileSdk >= 37.1, proyek di android-37.0. Lint `GradleDependency` BOM tetap terbuka sampai 9d-4. Rollback: BOM 2025.02.00 DAN navigation-compose 2.8.9 DAN lifecycle 2.8.7 DAN
    // activity-compose 1.9.3 sekaligus; kode: `LocalClipboard` -> `LocalClipboardManager` (ActivityLogScreen) dan `offset` lambda -> `offset(y = ...)` (GroupedListRow) bila perlu.
    // [Batch 1.0.64, toolchain tahap 9d-4] compose-bom 2026.09.00 -> 2026.11.01 (Compose 1.13.0, material3 1.5.0; catatan rilis resmi: butuh Kotlin >= 2.2 = 2.2.21 sudah, dan compileSdk 37.1 = Batch ini).
    // Navigation/lifecycle/activity TIDAK disentuh. Dampak terbaca di kode: `VisualTransformation` deprecated (SettingsScreen, hanya peringatan kompilator, DITERIMA); `Slider`, `onFocusedBoundsChanged`, ConstraintLayout, Material 2 tidak dipakai.
    // Perilaku baru 1.13 (bunyi klik otomatis di `Modifier.clickable`) = NOT VERIFIED di device. Rollback: BOM 2026.09.00 DAN compileSdk 37 (keduanya sekaligus).
    // [Batch 1.0.89, kenaikan bertahap langkah 1] compose-bom 2026.11.01 -> 2026.12.00 (versi yang disebut lint di CI run 88 dan 92). Isi BOM 2026.12.00 NOT VERIFIED (pencarian tidak menemukan pemetaan);
    // dugaan: Compose 1.13.x patch di compileSdk 37.1 yang sama (BOM hanya memuat rilis stabil; Compose 1.14 masih alpha per 18 Nov 2026). Bila `checkDebugAarMetadata` menolak (compileSdk lebih tinggi) atau kompilasi/lint merah:
    // rollback = BOM 2026.11.01 (VERIFIED CI run 69-92). Navigation/lifecycle/activity/compileSdk TIDAK disentuh.
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    // [Batch 1.0.100, waktu build rilis] `material-icons-extended` DIGANTI `material-icons-core` (eksplisit; ikon inti: Add, Close, Delete, Edit, Lock, Refresh, Settings, KeyboardArrow*, AutoMirrored.ArrowBack).
    // Alasan: `minifyReleaseWithR8` = ~49 dtk dari 130 dtk jalur rilis (SRT_waktu-rilis_run337) dan R8 harus membaca seluruh isi AAR extended (ribuan kelas ikon) padahal app memakai 21 ikon extended.
    // 21 ikon itu kini lokal (`src/main/java/androidx/compose/material/icons/{filled,automirrored/filled}/AppIcons*.kt`, data SVG resmi Google, package sama supaya import/pemakaian di UI TIDAK berubah).
    // Efek ke waktu = PERKIRAAN, NOT VERIFIED (butuh run CI); tampilan ikon di HP NOT VERIFIED. Rollback: pulihkan baris `material-icons-extended` dan HAPUS kedua berkas AppIcons*.kt.
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.navigation:navigation-compose:2.10.2")

    // [Batch 1.0.19, toolchain tahap 2b cluster 5] datastore-preferences 1.1.1 -> 1.1.7 (20 Mei 2025; rilis 1.1.x terakhir, dependensi kompilasi tetap kotlin-stdlib 1.8.22).
    // [Batch 1.0.49, tutup lint GradleDependency] 1.1.7 -> 1.3.0 (21 Okt 2026 = versi stabil terbaru yang dibandingkan lint; lompat langsung karena versi antara tidak
    // menutup temuan). Catatan rilis resmi 1.2.0-1.3.0: tanpa breaking change, tanpa syarat compileSdk/Kotlin/AGP yang tertulis; app hanya memakai `preferencesDataStore` +
    // `data`/`edit` + `*PreferencesKey` (bukan DataStoreFactory/Builder). Klaim lama "1.2.0 regresi 16 KB page size" tidak ditemukan di catatan rilis resmi. Kotlin metadata dan
    // dependensi transitif (kotlin-stdlib, tracing) NOT VERIFIED: POM tak terjangkau sandbox. Rollback: kembalikan ke 1.1.7 (format file preferences tidak diumumkan berubah).
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    // [Batch 1.0.17, toolchain tahap 2b cluster 3] work-runtime-ktx 2.9.1 -> 2.10.0 (30 Okt 2024, dikompilasi SDK 35; catatan rilis resmi memuat
    // perbaikan foreground worker dataSync/shortService yang timeout tanpa stopSelf + stop reason STOP_REASON_FOREGROUND_SERVICE_TIMEOUT).
    // [Batch 1.0.47, tutup lint GradleDependency #1] 2.10.0 -> 2.12.0 (23 Sep 2026 = versi stabil terbaru yang dibandingkan lint; lompat langsung karena
    // versi antara tidak menutup temuan). Catatan rilis resmi: minSdk library 24 (proyek 26), compileSdk 33+, tanpa syarat Kotlin/AGP, tanpa perubahan API
    // yang dipakai app; 2.10.5 memuat perbaikan foreground service berhenti saat ada pending command. Dependensi transitif (POM) NOT VERIFIED: tak terjangkau sandbox.
    // Rollback: kembalikan ke 2.10.0.
    implementation("androidx.work:work-runtime-ktx:2.12.0")

    // [SAF, syarat (c) Insiden #7] Ditambahkan kembali khusus untuk fitur
    // Folder Kustom (DocumentFile) -- dibuang total di v2.13.0 waktu SAF lama
    // dihapus, lihat CHANGELOG.md & PROJECT_STATE.md.
    implementation("androidx.documentfile:documentfile:1.1.0")

    // Room: dipakai khusus untuk ActivityLog & MoveHistory (data yang bisa tumbuh
    // ribuan baris). Rules & Settings TETAP di DataStore -- keduanya kecil dan
    // tidak butuh query relasional.
    // [Batch 1.0.25, toolchain tahap 2b cluster 8] Room 2.6.1 -> 2.8.5 (3 artefak satu versi). 2.7.0+ butuh Kotlin 2.0+ (sudah 2.0.21, Batch 1.0.15);
    // 2.8.0 menaikkan minSdk library ke 23 (proyek 26). Rollback: 2.6.1 + `fallbackToDestructiveMigration()` di AppDatabase + hapus blok `ksp {}` di atas (setelah blok `kotlin`).
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    // [Batch 1.0.27, toolchain tahap 7] kotlinx-serialization-json 1.6.3 -> 1.8.1 (dibangun dengan Kotlin 2.1.20; metadata satu versi di atas kompilator 2.0.21 masih terbaca).
    // Plugin serialization dan Kotlin dinaikkan ke 2.1.20 di Batch 1.0.28 (tahap berikutnya). Rollback: 1.6.3.
    // [Batch 1.0.97, langkah 3 ulang] 1.8.1 -> 1.13.0 (10 Nov 2026; dibangun Kotlin 2.4.10, menutup lint NewerVersionAvailable) bersama Kotlin 2.4.21 (build.gradle.kts akar).
    // Rollback: 1.8.1 bersama Kotlin 2.3.21 (= Batch 1.0.96, VERIFIED CI run 100).
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    // [Fitur baru 2026-08-19, Release Downloader Spec] In-app updater: cek
    // rilis terbaru via GitHub Releases API + download APK streaming
    // chunk-by-chunk ke disk (Okio sink, BUKAN readBytes() penuh ke RAM).
    // okio dideklarasikan eksplisit walau ikut transitif dari okhttp --
    // dipakai LANGSUNG (File.sink()/buffer()) di UpdateRepository.kt, bukan
    // cuma dependency transitif diam-diam.
    // [Batch 1.0.67, tutup lint NewerVersionAvailable] okhttp 4.12.0 -> 5.5.1 (mayor; versi yang disebut lint di CI run 69-70). Dibangun dengan Kotlin 2.2.21 (sama dengan proyek), minSdk 21,
    // stdlib 2.1.21, okio >= 3.18.1 (proyek 3.18.2). Gradle memilih varian okhttp-android otomatis; tambahan transitif androidx.startup (initializer OkHttp). API yang dipakai
    // (OkHttpClient.Builder timeout/redirect, Request.Builder, newCall().execute(), body.source()/string()) tetap; BEDA: Response.body non-null (UpdateRepository.kt disesuaikan). Rollback: 4.12.0.
    implementation("com.squareup.okhttp3:okhttp:5.5.1")
    // [Batch 1.0.50, tutup lint GradleDependency] okio 3.9.0 -> 3.17.0 (versi yang disebut lint di CI run 53; terbaru di Maven Central = 3.18.2, 4 Sep 2026).
    // Catatan rilis resmi okio 3.10.0-3.17.0: tanpa perubahan pada API yang dipakai app (`Buffer`, `buffer()`, `sink()` di UpdateRepository.kt); perubahan breaking hanya di
    // artefak okio-fakefilesystem (tidak dipakai). 3.17.0 dibangun dengan Kotlin 2.2.21 (metadata 2.2.0, masih terbaca kompilator 2.1.20) tetapi bergantung pada kotlin-stdlib 2.1.21
    // (sengaja diturunkan agar Okio dan Kotlin bisa naik terpisah). Kotlin metadata dan dependensi transitif NOT VERIFIED: POM tak terjangkau sandbox. Rollback: kembalikan ke 3.9.0.
    // [Batch 1.0.55, tutup lint NewerVersionAvailable] okio 3.17.0 -> 3.18.2 (versi yang disebut lint di CI run 55-56). Catatan rilis resmi 3.18.0-3.18.2: hanya perbaikan dan fitur baru, tanpa perubahan pada
    // API yang dipakai app (`Buffer`, `buffer()`, `sink()`); dependensi kotlin-stdlib tidak berubah. Bug base64 tanpa padding di 3.18.1 (kode yang dikompilasi terhadap okio < 3.18, mis. OkHttp 4.12.0, dijalankan
    // di okio >= 3.18) diperbaiki di 3.18.2; app tidak memakai base64/Basic auth/WebSocket. Kompilasi dan unduh APK in-app NOT VERIFIED. Rollback: 3.17.0.
    implementation("com.squareup.okio:okio:3.18.2")

    // [Fitur baru 2026-08-17, integrasi Shizuku -- permintaan eksplisit user]
    // "api" = kelas Shizuku/ShizukuBinderWrapper/UserServiceArgs dkk, dipakai
    // ShizukuManager.kt. "provider" = ShizukuProvider (dideklarasikan manual
    // di AndroidManifest.xml, authorities pakai applicationId) supaya app ini
    // BISA menerima binder dari Shizuku (baik dari Shizuku Manager app biasa
    // MAUPUN dari mode `adb shell` langsung). Versi 13.1.5 dipilih (rilis
    // stabil terakhir yang dikenal luas dipakai per akhir masa training) --
    // BELUM diverifikasi lewat Gradle asli (tidak ada akses network di sini).
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")

    testImplementation("junit:junit:4.13.2")
    // [Batch 1.0.48, tutup lint GradleDependency kotlinx-coroutines-test] `testImplementation(kotlinx-coroutines-test:1.8.1)` dihapus: tidak ada satu pun tes di
    // app/src/test yang memakainya (0 referensi `coroutines`). Tambahkan lagi bila tes memakai runTest/TestDispatcher, dengan versi sama dengan kotlinx-coroutines-core yang ter-resolve.
    // [Batch 1.0.0] ArchUnit core (JUnit4 polos, report-only) -- dipakai ArchitectureTest.kt; lihat android-artifact.yml.
    // [Batch 1.0.56, tutup lint NewerVersionAvailable] 1.3.0 -> 1.5.1. Rollback: 1.3.0.
    testImplementation("com.tngtech.archunit:archunit:1.5.1")
    // [v8.22.21 ROLLBACK] testImplementation Robolectric/androidx.test/
    // work-testing DIHAPUS -- lihat catatan lengkap di `testOptions` block
    // atas (yang juga dihapus) & PROJECT_STATE.md v8.22.21.

    // [Batch 1.0.10] androidTestImplementation (androidx.test.ext:junit, espresso-core) dihapus: tidak ada
    // `src/androidTest`, jadi tidak terpakai (lint GradleDependency). Tambahkan lagi bila tes instrumentasi dibuat.
    debugImplementation("androidx.compose.ui:ui-tooling")
}

// [Batch 1.0.0, adaptasi CI Boomly Batch 142/164] detekt NON-BLOCKING, mode WHITELIST (config/detekt/detekt.yml).
// `detekt` = tanpa type-resolution; `detektDebug` = type-resolution + rule tambahan (config/detekt/detekt-typed.yml).
// Dipakai HANYA workflow android-artifact.yml (laporan non-blocking); build.yml (rilis) tidak memanggil task ini.
detekt {
    buildUponDefaultConfig = false
    config.setFrom(rootProject.files("config/detekt/detekt.yml"))
    ignoreFailures = true
}

tasks.withType<Detekt>().configureEach {
    reports {
        xml.required.set(true)
    }
    if (name == "detektDebug") {
        config.setFrom(rootProject.files("config/detekt/detekt.yml", "config/detekt/detekt-typed.yml"))
    }
}

// [Batch 1.0.0, adaptasi CI Boomly Batch 201] SpotBugs report-only: skrip hanya dimuat bila `-Psortify.spotbugs=true`
// (workflow android-artifact.yml). Build/rilis/lint/detekt/tes biasa tidak menyentuh file ini.
if (providers.gradleProperty("sortify.spotbugs").orNull == "true") {
    apply(from = rootProject.file("config/spotbugs/spotbugs.gradle.kts"))
}
