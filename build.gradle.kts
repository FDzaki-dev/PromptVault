plugins {
    // [Batch 1.0.11, toolchain tahap 1] AGP 8.5.2 -> 8.7.3: min Gradle 8.9 (= pin CI, workflow tak berubah), JDK 17, maks API 35.
    // Rollback: kembalikan ke 8.5.2. compileSdk/Kotlin/KSP/Compose compiler sengaja TIDAK disentuh (satu variabel risiko per batch).
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.24" apply false
    id("com.google.devtools.ksp") version "1.9.24-1.0.20" apply false
}
