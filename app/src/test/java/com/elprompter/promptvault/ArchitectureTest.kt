package com.elprompter.promptvault

import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.Test
import java.io.File

/**
 * Pengujian arsitektur ArchUnit, REPORT-ONLY (adaptasi pola workflow Boomly `android-artifact.yml`).
 *
 * Test ini TIDAK PERNAH gagal karena pelanggaran aturan; pelanggaran dicatat ke
 * `app/build/reports/archunit/archunit-report.txt`, yang dibaca langkah "Create Compact Report for Claude".
 * Format laporan (kontrak dengan workflow): `ARCHUNIT_STATUS=OK|ERROR`, `RULES=<n>`, `VIOLATIONS=<n>`, lalu
 * satu baris `[PASS]`/`[FAIL]` per aturan (+ detail pelanggaran). Status selain OK atau laporan yang tak
 * terbentuk dibaca workflow sebagai `NOT VERIFIED`, bukan lulus.
 *
 * Aturan memakai dependensi nyata paket proyek (dipetakan dari import per paket pada v1.0.237): lapisan
 * `data`/`util`/`worker` tidak boleh menarik `ui`, UI tidak menyentuh DAO langsung, dan unduhan tidak
 * memuat seluruh body ke memori (guard streaming). Sejak Batch 1.0.117 ditambah guard blokir utas: mesin bake relief hanya di
 * `ui.theme`, dan kode aplikasi tanpa `runBlocking`/`Thread.sleep`.
 */
class ArchitectureTest {

    @Test
    fun architectureReport() {
        val report = StringBuilder()
        try {
            val classesDir = listOf("build/tmp/kotlin-classes/debug", "app/build/tmp/kotlin-classes/debug")
                .map { File(it) }
                .firstOrNull { it.isDirectory }
            if (classesDir == null) {
                writeReport(
                    "ARCHUNIT_STATUS=ERROR\n" +
                        "Direktori kelas Kotlin debug tidak ditemukan (cwd=${File(".").absoluteFile.normalize()}).\n"
                )
                return
            }
            val classes: JavaClasses = ClassFileImporter().importPath(classesDir.toPath())
            if (classes.size == 0) {
                writeReport("ARCHUNIT_STATUS=ERROR\n0 kelas ter-import dari ${classesDir.absolutePath}.\n")
                return
            }

            val rules = rules()
            var violations = 0
            val body = StringBuilder()
            for ((label, rule) in rules) {
                val result = rule.evaluate(classes)
                if (result.hasViolation()) {
                    val details = result.failureReport.details
                    violations += details.size
                    body.append("[FAIL] ").append(label).append(" (").append(details.size).append(" pelanggaran)\n")
                    details.take(MAX_DETAIL_PER_RULE).forEach { body.append("  - ").append(it).append('\n') }
                    if (details.size > MAX_DETAIL_PER_RULE) {
                        body.append("  ... +").append(details.size - MAX_DETAIL_PER_RULE).append(" lainnya\n")
                    }
                } else {
                    body.append("[PASS] ").append(label).append('\n')
                }
            }
            report.append("ARCHUNIT_STATUS=OK\n")
                .append("RULES=").append(rules.size).append('\n')
                .append("VIOLATIONS=").append(violations).append('\n')
                .append("CLASSES=").append(classes.size).append('\n')
                .append(body)
            writeReport(report.toString())
        } catch (t: Throwable) {
            // Raw stacktrace apa adanya (tanpa penjelasan buatan); status ERROR -> workflow mencatat NOT VERIFIED.
            writeReport("ARCHUNIT_STATUS=ERROR\n${t.stackTraceToString()}")
        }
    }

    private fun rules(): List<Pair<String, ArchRule>> = listOf(
        "data tidak bergantung pada ui/worker/widget" to
            noClasses().that().resideInAPackage("$ROOT.data..")
                .should().dependOnClassesThat().resideInAnyPackage("$ROOT.ui..", "$ROOT.worker..", "$ROOT.widget.."),
        "util tidak bergantung pada ui/worker/widget" to
            noClasses().that().resideInAPackage("$ROOT.util..")
                .should().dependOnClassesThat().resideInAnyPackage("$ROOT.ui..", "$ROOT.worker..", "$ROOT.widget.."),
        "worker tidak bergantung pada ui" to
            noClasses().that().resideInAPackage("$ROOT.worker..")
                .should().dependOnClassesThat().resideInAPackage("$ROOT.ui.."),
        "shizuku dan update mandiri (tanpa ui/data/worker/widget)" to
            noClasses().that().resideInAnyPackage("$ROOT.shizuku..", "$ROOT.update..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("$ROOT.ui..", "$ROOT.data..", "$ROOT.worker..", "$ROOT.widget.."),
        "ui.screens dan ui.components tidak mengakses data.db (DAO/entity) langsung" to
            noClasses().that().resideInAnyPackage("$ROOT.ui.screens..", "$ROOT.ui.components..")
                .should().dependOnClassesThat().resideInAPackage("$ROOT.data.db.."),
        "ui.components tidak bergantung pada ui.screens" to
            noClasses().that().resideInAPackage("$ROOT.ui.components..")
                .should().dependOnClassesThat().resideInAPackage("$ROOT.ui.screens.."),
        "ui.theme tidak bergantung pada ui.components/ui.screens" to
            noClasses().that().resideInAPackage("$ROOT.ui.theme..")
                .should().dependOnClassesThat().resideInAnyPackage("$ROOT.ui.components..", "$ROOT.ui.screens.."),
        "tidak memanggil okhttp3.ResponseBody.bytes() (wajib streaming source()/byteStream())" to
            noClasses().should().callMethod("okhttp3.ResponseBody", "bytes"),
        // [Batch 1.0.117, kontingensi jank cold-start] Bake relief (CPU berat) hanya milik ui.theme lewat ReliefSpriteCache (utas latar).
        // Jank multi-detik di cold start (Batch 1.0.109-1.0.115) berasal dari bake sinkron di utas UI; layar/komponen tidak boleh
        // menyentuh mesin bake sama sekali. Aturan ini kasar: pemanggil sinkron DI DALAM ui.theme ditangkap pengaman runtime di
        // `renderReliefSprite` dan tes `ReliefSpriteCacheTest`, bukan di sini.
        "mesin bake relief (ReliefBake/ReliefMath/ReliefSpriteCache) hanya dipakai di ui.theme" to
            noClasses().that().resideOutsideOfPackage("$ROOT.ui.theme..")
                .should().dependOnClassesThat()
                .haveNameMatching(".*\\.ui\\.theme\\.(ReliefBakeKt|ReliefMath|ReliefSpriteCache|SpriteSlot)"),
        "tidak memakai runBlocking (memblokir utas pemanggil; utas utama dilarang diblokir)" to
            noClasses().should().callMethod(
                "kotlinx.coroutines.BuildersKt",
                "runBlocking",
                "kotlin.coroutines.CoroutineContext",
                "kotlin.jvm.functions.Function2"
            ),
        "tidak memakai runBlocking dengan konteks bawaan (bentuk \$default)" to
            noClasses().should().callMethod(
                "kotlinx.coroutines.BuildersKt",
                "runBlocking\$default",
                "kotlin.coroutines.CoroutineContext",
                "kotlin.jvm.functions.Function2",
                "int",
                "java.lang.Object"
            ),
        "tidak memakai Thread.sleep (memblokir utas; pakai delay atau event)" to
            noClasses().should().callMethod("java.lang.Thread", "sleep", "long")
    )

    private fun writeReport(text: String) {
        val file = File("build/reports/archunit/archunit-report.txt")
        file.parentFile?.mkdirs()
        file.writeText(text)
    }

    private companion object {
        const val ROOT = "com.elprompter.promptvault"
        const val MAX_DETAIL_PER_RULE = 20
    }
}
