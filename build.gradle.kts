plugins {
    // [Batch 1.0.11, toolchain tahap 1] AGP 8.5.2 -> 8.7.3: min Gradle 8.9 (= pin CI, workflow tak berubah), JDK 17, maks API 35.
    // Rollback: kembalikan ke 8.5.2. compileSdk/Kotlin/KSP/Compose compiler sengaja TIDAK disentuh (satu variabel risiko per batch).
    id("com.android.application") version "8.7.3" apply false
    // [Batch 1.0.15, toolchain tahap 3] Kotlin 1.9.24 -> 2.0.21 (rilis 2.0.x terakhir) bersama: plugin Compose compiler baru (versi = Kotlin),
    // serialization 2.0.21, KSP 2.0.21-1.0.28 (KSP1). Rollback: Kotlin dan serialization 1.9.24, KSP 1.9.24-1.0.20, hapus plugin compose dan blok
    // `composeCompiler`, pulihkan `composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }` di app/build.gradle.kts, detekt 1.23.6.
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.28" apply false
}
