// [Batch 1.0.88] Mirror Maven Central milik Google DIDAHULUKAN, Maven Central ASLI paling akhir (cadangan).
// Latar: run CI dingin berulang gagal `Plugin [id: 'org.jetbrains.kotlin.android', version: '2.2.21'] was not found`
// (run 324 build.yml, run 91 android-artifact.yml; cache Gradle MISS tiap run, tak pernah tersimpan karena run gagal).
// Sumber luar (BUKAN bukti dari log proyek ini): Maven Central membatasi IP runner GitHub (429/403) sejak 2026 dan
// Gradle 9.9.x berhenti mencari saat satu repositori menjawab selain 404, lalu tetap melapor "not found"; retry dan
// cache tidak menyelesaikannya, mengurangi unduhan dari Maven Central yang menyelesaikannya.
// Mirror terlambat sekitar 1 hari untuk artefak baru, jadi Maven Central tetap ada di urutan terakhir.
// Plugin Portal SENGAJA TIDAK diarahkan ke mirror (mirror hanya berisi Maven Central, bukan penanda plugin Portal).
// Rollback: hapus dua baris `maven { ... }` di bawah dan kembalikan urutan pluginManagement ke google(), mavenCentral(), gradlePluginPortal().
pluginManagement {
    repositories {
        google()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        gradlePluginPortal()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
    }
}
rootProject.name = "Sortify"
include(":app")
