plugins {
    // [Batch 1.0.23, toolchain tahap 5] AGP 8.7.3 -> 8.10.1 (8.10 = baris terendah yang MENYATAKAN dukungan maks API 36; 8.9.1 hanya "minimum untuk API 36").
    // Syarat: Gradle >= 8.11.1, JDK 17. [Batch 1.0.26] pin CI Gradle 8.11.1 -> 8.14.8 di build.yml + android-artifact.yml (AGP 8.11+ butuh Gradle 8.13: kini terpenuhi, tetapi AGP TIDAK dinaikkan).
    // Rollback tahap 5: AGP 8.7.3, Gradle 8.9 (rollback Batch 1.0.26 saja: Gradle 8.11.1), compileSdk 35, `android-35` di spotbugs.gradle.kts. Kotlin/KSP/Compose/detekt TIDAK disentuh (saat tahap 5; Kotlin 2.1.20 di Batch 1.0.28, lihat di bawah).
    // [Batch 1.0.51, toolchain tahap 9a] AGP 8.10.1 -> 8.13.2 (rilis 8.13.x terakhir yang tercatat di catatan rilis resmi; satu variabel: HANYA AGP). Syarat 8.13: Gradle >= 8.13 (CI 8.14.8 = terpenuhi),
    // JDK 17, Build Tools 35.0.0 (sama dengan 8.10), maks API 36.1 (compileSdk TETAP 36). Langkah 1 menuju AGP 9.2 (butuh Gradle 9.4.1, KGP >= 2.2.10, maks API 37.0; lihat PROJECT_STATE > Rencana toolchain).
    // Kotlin/KSP/Compose/detekt/Gradle/compileSdk TIDAK disentuh. Rollback: AGP 8.10.1.
    // [Batch 1.0.59, toolchain tahap 9d-1] AGP 8.13.2 -> 9.2.0 bersama Gradle 8.14.8 -> 9.4.1 (CI: build.yml + android-artifact.yml). Dipasang TEPAT 9.2.0, bukan 9.2.1: catatan rilis resmi memuat
    // "Update Kotlin Gradle plugin dependency to 2.3.10" di 9.2.1, sedangkan 9.2.0 bergantung KGP 2.2.10 (proyek 2.2.21 tidak ditarik naik). Syarat 9.2: Gradle >= 9.4.1, JDK 17, Build Tools 36.0.0, maks API 37.0.
    // Mode AGP 9 yang DIMATIKAN lewat gradle.properties (`android.builtInKotlin=false`, `android.newDsl=false`): plugin `org.jetbrains.kotlin.android` + KSP 2.2.21-2.0.5 tetap dipakai apa adanya; migrasi built-in Kotlin
    // = batch terpisah (opt-out dilepas di AGP 10). compileSdk TETAP 36.1, core-ktx TETAP 1.15.0 (9d-2). Rollback: AGP 8.13.2, Gradle 8.14.8 di kedua workflow, hapus 2 baris opt-out + build-tools di gradle.properties/workflow.
    id("com.android.application") version "9.2.0" apply false
    // [Batch 1.0.15, toolchain tahap 3] Kotlin 1.9.24 -> 2.0.21 (rilis 2.0.x terakhir) bersama: plugin Compose compiler baru (versi = Kotlin),
    // serialization 2.0.21, KSP 2.0.21-1.0.28 (KSP1). Rollback: Kotlin dan serialization 1.9.24, KSP 1.9.24-1.0.20, hapus plugin compose dan blok
    // `composeCompiler`, pulihkan `composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }` di app/build.gradle.kts, detekt 1.23.6.
    // [Batch 1.0.28, toolchain tahap 8] Kotlin 2.0.21 -> 2.1.20 bersama plugin yang wajib satu versi: Compose compiler, serialization, dan KSP1 2.1.20-1.0.32
    // (seri KSP1 terakhir; Kotlin 2.1.21 menuntut KSP seri 2.0.x = KSP2, variabel lain, sengaja tidak dipakai). 2.1.20 = Kotlin yang membangun kotlinx-serialization-json 1.8.1.
    // Rollback: semua kembali 2.0.21 dan KSP 2.0.21-1.0.28.
    // [Batch 1.0.57, toolchain tahap 9c] Kotlin 2.1.20 -> 2.2.21 (rilis 2.2.x terakhir; syarat AGP 9.2: KGP >= 2.2.10) bersama plugin yang wajib satu versi: Compose compiler,
    // serialization, dan KSP 2.2.21-2.0.5 (seri 2.0.x = KSP2 bawaan; KSP1 dilepas di KSP 2.3.0). Satu paket dengan migrasi `kotlinOptions` -> `compilerOptions` di app/build.gradle.kts
    // (DSL lama = error di KGP 2.2). Rollback: semua kembali 2.1.20 dan KSP 2.1.20-1.0.32 (KSP1), pulihkan blok `kotlinOptions { jvmTarget = "17" }`.
    // [Batch 1.0.90, kenaikan bertahap langkah 2] Kotlin 2.2.21 -> 2.3.21 (rilis 2.3.x terakhir, 23 Apr 2026) bersama plugin Compose compiler + serialization (versi sama)
    // dan KSP 2.2.21-2.0.5 -> 2.3.7 (sejak KSP 2.3.0 versi KSP tidak lagi berawalan versi Kotlin; 2.3.7 = pasangan 2.3.21 pada PR pembaruan dependensi proyek lain, BUKAN bukti CI proyek ini).
    // AGP 9.2.0 + Gradle 9.9.3 tidak disentuh. Efek yang diketahui: plugin `org.jetbrains.kotlin.android` deprecated (peringatan Gradle, bukan galat) untuk AGP >= 9.0 dengan builtInKotlin=false;
    // detekt 1.23.8 (dibangun Kotlin 2.0.21) dilaporkan komunitas memberi banyak false positive pada detekt TYPED di Kotlin 2.3 -> baca laporan CI dulu. kotlinx-serialization-json 1.8.1 tidak disentuh
    // (langkah 3: Kotlin 2.4.x + serialization 1.13.0). Rollback: tiga plugin Kotlin 2.2.21 + KSP 2.2.21-2.0.5 (VERIFIED CI run 61-93).
    // [Batch 1.0.97, langkah 3 ULANG] Kotlin 2.3.21 -> 2.4.21 + Compose compiler + serialization (versi sama) dan KSP 2.3.7 -> 2.3.11 (KSP 2.3.10 memperbaiki 'module name' berawalan ':'
    // pada Kotlin 2.4.0, jadi 2.3.7 tak dipakai di 2.4), kotlinx-serialization-json 1.8.1 -> 1.13.0 di app/build.gradle.kts. Batch 1.0.95 GAGAL di CI run 333: DSL `ComposeFeatureFlag.StrongSkipping`
    // ERROR di 2.4.21 (peringatan di 2.3.21). Diatasi TANPA mengaktifkan strong skipping: blok `composeCompiler { featureFlags }` diganti opsi kompilator `featureFlag=-StrongSkipping` lewat
    // `kotlin { compilerOptions { freeCompilerArgs } }` (app/build.gradle.kts). Dasar: plugin compose-compiler di kotlinc 2.4.21 masih memuat enum FeatureFlag.StrongSkipping + opsi CLI
    // `featureFlag` (dibaca dari jar kotlinc 2.4.21 di sandbox); efek akhirnya NOT VERIFIED di CI/HP. Opsi hilang di Kotlin 2.5.0. AGP 9.2.0 + Gradle 9.9.3 tidak disentuh.
    // Rollback: tiga plugin Kotlin 2.3.21 + KSP 2.3.7 + serialization-json 1.8.1 + blok `composeCompiler` lama (= Batch 1.0.96, VERIFIED CI run 100).
    id("org.jetbrains.kotlin.android") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21" apply false
    id("com.google.devtools.ksp") version "2.3.11" apply false
}
