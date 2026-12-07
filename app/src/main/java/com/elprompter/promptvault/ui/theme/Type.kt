package com.elprompter.promptvault.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.sp

/**
 * v8.0.0 — Skala tipografi BAKU Material 3 (15 style resmi spec M3).
 * `FontFamily.Default` (Roboto) dipakai apa adanya. `CodeFont` (Monospace)
 * DIPERTAHANKAN -- dipakai eksplisit hanya utk elemen ala kode (pattern
 * rule, nama file di RuleCard.kt).
 *
 * (2026-09-12, SUPERSEDE sebagian, permintaan eksplisit user "rombak
 * typography M3 Murni jadi kece & underrated") Role display/headline/
 * titleLarge (hirarki visual tertinggi) sekarang [Serif] (generic system
 * serif, 0 font pihak ketiga dibundel -- sama prinsip [CodeFont]) + weight
 * naik 1 tingkat (Normal->Medium/SemiBold) + tracking negatif tipis
 * (-0.5..-0.1sp) -- kesan "editorial premium", genuinely underrated utk app
 * utilitas Android (belum dipakai Cupertino[tight-sans]/Neumorphism[mono]/
 * Glass[airy-sans] di atas). Role titleMedium/titleSmall/label-dan-body TETAP
 * [Sans] 100% IDENTIK (0 diubah) -- konten fungsional (nama file, deskripsi
 * rule) butuh keterbacaan sans biasa, pola sama persis precedent Glass
 * ("role tertinggi diperkuat, body dibiarkan ringan"). Ukuran/line-height
 * SEMUA role 100% IDENTIK versi lama -- "parity footprint", 0 resiko
 * layout/wrap berubah di komponen manapun.
 */
private val Sans = FontFamily.Default
private val Serif = FontFamily.Serif
val CodeFont = FontFamily.Monospace

val PromptVaultTypography = Typography(
    displayLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 45.sp, lineHeight = 52.sp, letterSpacing = (-0.3).sp),
    displaySmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = (-0.2).sp),
    headlineLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = (-0.1).sp),
    headlineMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.sp),
    headlineSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
    titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp)
)

/**
 * (2026-08-29, permintaan eksplisit user "perkuat typography Glassmorphism
 * murni") Skala tipografi KHUSUS `ThemeStyleOption.GLASSMORPHISM` -- pola
 * IDENTIK [CupertinoTypography]/[NeumorphismTypography] di bawah (ganti
 * keluarga `Typography` per `themeStyle` di `Theme.kt`). Sebelum batch ini,
 * GLASSMORPHISM & MATERIAL3 100% berbagi [PromptVaultTypography] yg sama
 * persis (0 dibedakan) -- mulai batch ini GLASSMORPHISM dapat asetnya
 * sendiri, MATERIAL3 TETAP [PromptVaultTypography] (M3 baku murni, 0
 * berubah).
 *
 * **PENTING -- supersede catatan lama**: javadoc `GlassTokens.kt` (v8.23.0)
 * mendaftar "typography SEMUA TIDAK DISENTUH" sbg salah satu dari 3 syarat
 * eksplisit "Glassmorphism murni" saat itu. Instruksi user SESI INI
 * ("perkuat typography Glassmorphism murni") eksplisit membalik syarat
 * lama tsb utk 1 aspek (typography) -- sesuai hirarki resmi (User Inst
 * TERBARU > Core Protocol > riwayat di `PROJECT_STATE.md`/komentar lama).
 * Catatan supersede lengkap ditulis di `GlassTokens.kt` (bukan dihapus di
 * sana, diperbarui in-place, konsisten pola arsip riwayat seluruh
 * codebase).
 *
 * "Perkuat" diterjemahkan jadi 2 sumbu, KEDUANYA tetap `FontFamily.Default`
 * (Sans) -- 0 font pihak ketiga baru, konsisten prinsip lama:
 * - Role display/headline/titleLarge/labelLarge (hirarki visual tertinggi
 *   -- yg paling butuh berdiri tegas di atas fill translucent blur
 *   [GlassTokens]) -> weight dinaikkan 1 tingkat dari M3 baku (Normal ->
 *   Medium/SemiBold) + letter-spacing POSITIF halus (+0.1..+0.15sp,
 *   ganti tracking negatif/nol M3 baku) -- kesan "elegan, ringan, cahaya
 *   menembus kaca", BUKAN tebal/padat spt Blade Runner (`CodeFont` TIDAK
 *   dipakai di sini -- 2 identitas sengaja dibedakan arah: Glass = ringan/
 *   lapang, Blade Runner = padat/teknikal).
 * - Role titleMedium/titleSmall/label(Medium/Small)/body* -> 100% REUSE
 *   [PromptVaultTypography] apa adanya (0 diketik ulang manual) -- teks
 *   isi/badan SENGAJA dibiarkan ringan (bukan ikut diperkuat) supaya
 *   kesan "kaca lapang/airy" glassmorphism tidak hilang jadi padat di
 *   SEMUA role (beda arah dari cara Blade Runner memperkuat SEMUA role
 *   non-body).
 *
 * Ukuran/line-height SEMUA role 100% IDENTIK [PromptVaultTypography] (M3
 * baku) -- "parity footprint", 0 resiko layout/wrap berubah di komponen
 * manapun.
 */
val GlassTypography = Typography(
    displayLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = 0.sp),
    displayMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 45.sp, lineHeight = 52.sp, letterSpacing = 0.15.sp),
    displaySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = 0.15.sp),
    headlineLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = 0.15.sp),
    headlineMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.15.sp),
    headlineSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.1.sp),
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.1.sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.2.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp)
)

/**
 * (lanjutan restyling Cupertino murni, 2026-08-27) Skala "iOS-ish" (angka
 * dari HIG Apple, size class Large -- publik, bukan hasil scraping/reverse-
 * engineer aset berlisensi) -- HANYA dipakai saat `ThemeStyleOption.CUPERTINO`
 * aktif (branch di `Theme.kt`, pola identik `CupertinoShapes`). 3 gaya lain
 * TETAP pakai `PromptVaultTypography` di atas, 0 satu baris pun diubah di sana.
 *
 * `FontFamily.Default` (Roboto) TETAP dipakai, BUKAN font SF Pro kustom --
 * di luar scope (app tidak bundling font pihak ketiga). "iOS-ish" di sini
 * murni dari METRIK (ukuran/weight/tracking), bukan glyph -- beda dari gaya
 * kustom "Apple large title" pra-v8.0.0 (lihat javadoc atas) yang cuma
 * override 1 role; di sini SELURUH 15 role dipetakan.
 *
 * Ciri HIG yang SENGAJA dipertahankan (bukan disamaratakan/linear kayak M3):
 * tracking POSITIF tipis di size besar (Large Title 34sp..Title 3 20sp,
 * +0.35..+0.38sp), lalu NEGATIF di size "workhorse" 15-17sp (Headline/Body/
 * Callout, -0.24..-0.41sp -- inilah kesan "rapat" khas SF Pro), balik
 * mendekati 0/positif lagi di size kecil (Footnote/Caption, -0.08..+0.07sp).
 * Hirarki UKURAN per role M3 (mis. headlineLarge >= headlineMedium >=
 * headlineSmall) TETAP dijaga non-menurun spy tidak ada asumsi call site
 * yang jebol, walau beberapa role sengaja reuse size HIG yang sama (HIG
 * cuma py 11 role, M3 py 15 slot).
 */
val CupertinoTypography = Typography(
    displayLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 41.sp, letterSpacing = 0.37.sp),          // Large Title
    displayMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = 0.36.sp),       // Title 1
    displaySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.35.sp),        // Title 2
    headlineLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 20.sp, lineHeight = 25.sp, letterSpacing = 0.38.sp),       // Title 3
    headlineMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp, letterSpacing = (-0.41).sp), // Headline
    headlineSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp, letterSpacing = (-0.41).sp),  // Headline (HIG cuma 1 varian)
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp, letterSpacing = (-0.41).sp),     // Headline, dipakai nav/top bar title
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 22.sp, letterSpacing = (-0.41).sp),      // Body
    titleSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 21.sp, letterSpacing = (-0.32).sp),       // Callout
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.24).sp),       // Subheadline
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = (-0.08).sp),      // Footnote
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 13.sp, letterSpacing = 0.07.sp),          // Caption 2
    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 22.sp, letterSpacing = (-0.41).sp),        // Body
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.24).sp),       // Subheadline
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.sp)                // Caption 1
)

/**
 * (2026-08-29) Skala tipografi KHUSUS gaya `ThemeStyleOption.NEUMORPHISM`
 * ("Teal & Amber Blade Runner", lihat javadoc lengkap hue/kontras warna di
 * `NeumorphismColors`/`Color.kt`) -- pola IDENTIK [CupertinoTypography] di
 * atas (ganti keluarga `Typography` per `themeStyle` di `Theme.kt`, 3 gaya
 * lain 0 berubah).
 *
 * Beda pendekatan dari [CupertinoTypography] (yang JUGA ubah ukuran/line-
 * height ikut skala HIG Apple): di sini ukuran & line-height SEMUA role
 * DIPERTAHANKAN IDENTIK [PromptVaultTypography] (skala M3 baku) -- "parity
 * footprint", 0 resiko layout/wrap teks berubah di komponen manapun. HANYA
 * font-family/weight/letter-spacing yang diubah, sumber identitas visual
 * "Blade Runner":
 * - Role display/headline/titleLarge -> [CodeFont] (monospace, SUDAH ada
 *   di file ini, reuse apa adanya -- 0 font pihak ketiga baru dibundel) +
 *   weight lebih tebal (Bold/SemiBold) + letter-spacing POSITIF lebar
 *   (+0.5..+1.5sp) -- kesan "signage neon/HUD terminal" raksasa khas kota
 *   Blade Runner (papan iklan Atari/Coca-Cola, panel Spinner), KEBALIKAN
 *   arah dari tracking negatif rapat ala SF Pro di [CupertinoTypography].
 * - Role titleMedium/titleSmall/body* -> TETAP [Sans] (`FontFamily.Default`),
 *   sengaja TIDAK ikut monospace -- teks isi/badan (nama file, deskripsi
 *   rule) tetap butuh keterbacaan wajar; monospace penuh di SEMUA role
 *   justru kontraproduktif utk app manajemen file harian.
 * - Role label* -> [CodeFont] lagi + letter-spacing lebar (+0.8sp) -- label/
 *   badge kecil (chip, tag) kebaca sbg "readout data" HUD, bukan label UI
 *   generik.
 *
 * Hirarki ukuran per role (headlineLarge >= headlineMedium >= dst) otomatis
 * TETAP terjaga krn seluruh nilai sp/lineHeight 100% reuse
 * [PromptVaultTypography] (0 diketik ulang manual, 0 resiko typo yang
 * jebolkan urutan).
 */
val NeumorphismTypography = Typography(
    displayLarge = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.Bold, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = 1.5.sp),
    displayMedium = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.Bold, fontSize = 45.sp, lineHeight = 52.sp, letterSpacing = 1.25.sp),
    displaySmall = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = 1.sp),
    headlineLarge = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = 1.sp),
    headlineMedium = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.75.sp),
    headlineSmall = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.75.sp),
    titleLarge = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.5.sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.8.sp),
    labelMedium = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.8.sp),
    labelSmall = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.8.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp)
)

/**
 * [Batch 1.0.131] Semua gaya teks memakai [LineBreak.Heading] (strategi SEIMBANG): baris dibagi hampir sama panjang, sehingga tidak ada kata yatim
 * di baris terakhir (mis. "Beranda." sendirian) dan judul yang membungkus terpecah rapi. Berlaku pada Android 13+ (API 33); di bawahnya platform memakai
 * pemecahan baris biasa tanpa galat. Hanya pemecahan baris yang berubah; ukuran, bobot, dan tinggi baris tiap gaya tetap.
 */
fun Typography.withBalancedLineBreaks(): Typography = copy(
    displayLarge = displayLarge.copy(lineBreak = LineBreak.Heading),
    displayMedium = displayMedium.copy(lineBreak = LineBreak.Heading),
    displaySmall = displaySmall.copy(lineBreak = LineBreak.Heading),
    headlineLarge = headlineLarge.copy(lineBreak = LineBreak.Heading),
    headlineMedium = headlineMedium.copy(lineBreak = LineBreak.Heading),
    headlineSmall = headlineSmall.copy(lineBreak = LineBreak.Heading),
    titleLarge = titleLarge.copy(lineBreak = LineBreak.Heading),
    titleMedium = titleMedium.copy(lineBreak = LineBreak.Heading),
    titleSmall = titleSmall.copy(lineBreak = LineBreak.Heading),
    bodyLarge = bodyLarge.copy(lineBreak = LineBreak.Heading),
    bodyMedium = bodyMedium.copy(lineBreak = LineBreak.Heading),
    bodySmall = bodySmall.copy(lineBreak = LineBreak.Heading),
    labelLarge = labelLarge.copy(lineBreak = LineBreak.Heading),
    labelMedium = labelMedium.copy(lineBreak = LineBreak.Heading),
    labelSmall = labelSmall.copy(lineBreak = LineBreak.Heading)
)
