package com.elprompter.promptvault.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.elprompter.promptvault.data.ThemeStyleOption

/**
 * v8.0.0 — ROMBAK TOTAL tema (lihat javadoc lengkap di Color.kt). Toggle
 * `useAltTheme` (v7.1.0, 2 preset kustom Navy+Brass/Charcoal+Copper)
 * DIHAPUS TOTAL bersama `VaultDarkColorsAlt`/`resolveBackgroundColor` --
 * "default Material 3 murni" berarti SATU ColorScheme baku, bukan toggle
 * antar 2 identitas kustom. `PromptVaultTheme` sekarang TIDAK punya
 * parameter lagi (dulu `useAltTheme: Boolean`) -- call site cukup
 * `PromptVaultTheme { content() }`.
 *
 * Dark mode TETAP satu-satunya mode (keputusan v3.0.0 tidak diubah -- user
 * minta rombak TEMA/warna, bukan minta Light mode baru; lihat
 * PROJECT_STATE.md utk histori & app/src/main/res/values/themes.xml utk
 * native theme non-Light yang selaras).
 */
private val PromptVaultColors: ColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceDefault,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceContainerHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainerLowest = SurfaceContainerLowest,
    inverseSurface = TextPrimary,
    inverseOnSurface = AppBackground,
    inversePrimary = Primary,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    outline = Outline,
    outlineVariant = OutlineVariant,
    scrim = Color.Black
)

/**
 * (2026-08-28) Skema warna khusus gaya CUPERTINO -- tutup item TERAKHIR
 * dari 3 pending restyling Cupertino murni (lihat javadoc lengkap hue di
 * `Color.kt` & progres di `CupertinoTokens.kt`). Neutral/background/surface
 * SENGAJA 100% REUSE dari [PromptVaultColors] (0 token baru) -- "warna
 * sistem" cuma soal 4 slot AKSEN (primary/secondary/tertiary/error),
 * bukan rombak background; shape ([CupertinoShapes]) & typography
 * ([CupertinoTypography]) yang sudah ada di batch sebelumnya SUDAH cukup
 * membedakan identitas visual Cupertino tanpa perlu background terpisah.
 */
private val CupertinoColors: ColorScheme = darkColorScheme(
    primary = CupertinoBlue,
    onPrimary = CupertinoOnBlue,
    primaryContainer = CupertinoBlueContainer,
    onPrimaryContainer = CupertinoOnBlueContainer,
    secondary = CupertinoTeal,
    onSecondary = CupertinoOnTeal,
    secondaryContainer = CupertinoTealContainer,
    onSecondaryContainer = CupertinoOnTealContainer,
    tertiary = CupertinoOrange,
    onTertiary = CupertinoOnOrange,
    tertiaryContainer = CupertinoOrangeContainer,
    onTertiaryContainer = CupertinoOnOrangeContainer,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceDefault,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceContainerHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainerLowest = SurfaceContainerLowest,
    inverseSurface = TextPrimary,
    inverseOnSurface = AppBackground,
    inversePrimary = CupertinoBlue,
    error = CupertinoRed,
    onError = CupertinoOnRed,
    errorContainer = CupertinoRedContainer,
    onErrorContainer = CupertinoOnRedContainer,
    outline = Outline,
    outlineVariant = OutlineVariant,
    scrim = Color.Black
)

/**
 * (2026-08-29) Skema warna khusus gaya NEUMORPHISM -- "Teal & Amber (Blade
 * Runner)", permintaan eksplisit user (lihat javadoc lengkap hue/kontras di
 * `Color.kt`). Pola IDENTIK [CupertinoColors] di atas: neutral/background/
 * surface/error/outline 100% REUSE dari [PromptVaultColors] (0 token baru)
 * -- cuma 3 slot aksen (primary/secondary/tertiary) yang diganti.
 */
private val NeumorphismColors: ColorScheme = darkColorScheme(
    primary = NeoTeal,
    onPrimary = NeoOnTeal,
    primaryContainer = NeoTealContainer,
    onPrimaryContainer = NeoOnTealContainer,
    secondary = NeoTealDeep,
    onSecondary = NeoOnTealDeep,
    secondaryContainer = NeoTealDeepContainer,
    onSecondaryContainer = NeoOnTealDeepContainer,
    tertiary = NeoAmber,
    onTertiary = NeoOnAmber,
    tertiaryContainer = NeoAmberContainer,
    onTertiaryContainer = NeoOnAmberContainer,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceDefault,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceContainerHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainerLowest = SurfaceContainerLowest,
    inverseSurface = TextPrimary,
    inverseOnSurface = AppBackground,
    inversePrimary = NeoTeal,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    outline = Outline,
    outlineVariant = OutlineVariant,
    scrim = Color.Black
)

/**
 * (2026-08-29, lanjutan sesi Glass) Skema warna khusus gaya GLASSMORPHISM
 * -- MENUTUP sumbu ke-3 dari 4 sumbu identitas visual Glass (typography &
 * shape sudah lebih dulu selesai, lihat javadoc lengkap di
 * [PromptVaultTheme] & `Color.kt`). Pola IDENTIK [CupertinoColors]/
 * [NeumorphismColors] di atas -- neutral/background/surface/error/outline
 * SENGAJA 100% REUSE dari [PromptVaultColors] (0 token baru), cuma 3 slot
 * AKSEN (primary/secondary/tertiary) yang diganti.
 */
private val GlassColors: ColorScheme = darkColorScheme(
    primary = GlassIce,
    onPrimary = GlassOnIce,
    primaryContainer = GlassIceContainer,
    onPrimaryContainer = GlassOnIceContainer,
    secondary = GlassFrost,
    onSecondary = GlassOnFrost,
    secondaryContainer = GlassFrostContainer,
    onSecondaryContainer = GlassOnFrostContainer,
    tertiary = GlassPrism,
    onTertiary = GlassOnPrism,
    tertiaryContainer = GlassPrismContainer,
    onTertiaryContainer = GlassOnPrismContainer,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceDefault,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceContainerHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainerLowest = SurfaceContainerLowest,
    inverseSurface = TextPrimary,
    inverseOnSurface = AppBackground,
    inversePrimary = GlassIce,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    outline = Outline,
    outlineVariant = OutlineVariant,
    scrim = Color.Black
)

/**
 * Aksen ke-4 di luar peran M3 baku, khusus menu "Pengaturan" (pola
 * "sistem 4-aksen" dipertahankan, lihat Color.kt). Nama field `slate`/
 * `slateContainer` SENGAJA TIDAK di-rename (walau sumber warnanya sekarang
 * SettingsAccent, bukan lagi SlateGlow) -- satu-satunya call site
 * (`HomeScreen.kt`) tetap valid tanpa perlu disentuh, satu titik saja yang
 * berubah (di sini).
 *
 * (2026-08-28) `CupertinoExtra` -- varian kedua, `slate` diganti
 * [CupertinoIndigo] (systemIndigo) khusus gaya Cupertino, pola identik
 * `CupertinoColors` di atas. 3 gaya lain (Glass/Neumorphism/M3) tetap
 * pakai `VaultExtra` lama, 0 berubah.
 *
 * (2026-08-29, lanjutan sesi Blade Runner) `NeumorphismExtra` -- varian
 * ketiga, `slate` diganti [NeoMagenta] (neon magenta/pink BR2049, dipilih
 * user dari 4 opsi) khusus gaya Neumorphism, pola identik 2 varian di
 * atas. Javadoc lama [PromptVaultTheme] yg bilang aksen ke-4 "TETAP TIDAK
 * berubah utk NEUMORPHISM" SEKARANG usang -- diperbarui di sana, bukan
 * dihapus.
 *
 * (2026-08-29, lanjutan sesi Glass) `GlassExtra` -- varian keempat,
 * `slate` diganti [GlassGlacier] (glacier mint, dingin -- lihat javadoc
 * lengkap hue di `Color.kt`) khusus gaya Glassmorphism, pola identik 3
 * varian di atas. MENUTUP sumbu ke-4 (TERAKHIR) dari 4 sumbu identitas
 * visual Glass.
 */
data class VaultExtraColors(
    val slate: Color,
    val slateContainer: Color
)

/**
 * [Batch 1.0.37] Skema Cosmic Orange. `background` TRANSPARAN dengan sengaja: latar nyata (ruang angkasa + ornamen)
 * digambar sekali oleh `cosmicBackdrop` di root `MainActivity`, dan semua `Scaffold`/`Surface` yang memakai
 * `colorScheme.background` (default Compose) jadi tembus pandang tanpa menyentuh satu layar pun. Konsekuensi yang
 * diketahui: saat transisi NavHost (fade 180-220 ms) isi dua layar sempat bertumpuk. `inverseOnSurface` memakai
 * [CosmicBase] (warna solid) karena Transparent tidak bisa dipakai sebagai warna isi. Neutral/aksen/kontras:
 * lihat `CosmicTokens.kt`; error memakai palet bersama.
 */
private val CosmicOrangeColors: ColorScheme = darkColorScheme(
    primary = CosmicOrange,
    onPrimary = CosmicOnOrange,
    primaryContainer = CosmicOrangeContainer,
    onPrimaryContainer = CosmicOnOrangeContainer,
    secondary = CosmicNebula,
    onSecondary = CosmicOnNebula,
    secondaryContainer = CosmicNebulaContainer,
    onSecondaryContainer = CosmicOnNebulaContainer,
    tertiary = CosmicSolar,
    onTertiary = CosmicOnSolar,
    tertiaryContainer = CosmicSolarContainer,
    onTertiaryContainer = CosmicOnSolarContainer,
    background = Color.Transparent,
    onBackground = CosmicTextPrimary,
    surface = CosmicSurface,
    onSurface = CosmicTextPrimary,
    surfaceVariant = CosmicSurfaceHigh,
    onSurfaceVariant = CosmicTextSecondary,
    surfaceContainer = CosmicSurfaceContainer,
    surfaceContainerHigh = CosmicSurfaceHigh,
    surfaceContainerHighest = CosmicSurfaceHighest,
    surfaceContainerLow = CosmicSurfaceLow,
    surfaceContainerLowest = CosmicSurfaceLowest,
    inverseSurface = CosmicTextPrimary,
    inverseOnSurface = CosmicBase,
    inversePrimary = CosmicOrange,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    outline = CosmicOutline,
    outlineVariant = CosmicOutlineVariant,
    scrim = Color.Black
)

/**
 * [Batch 1.0.43] Skema Midnight Forest. Pola PERSIS [CosmicOrangeColors]: `background` TRANSPARAN dengan sengaja, latar
 * nyata (hutan pinus malam + ornamen) digambar sekali oleh `forestBackdrop` di root `MainActivity`; `inverseOnSurface`
 * memakai [ForestBase] (warna solid). Neutral/aksen/kontras: lihat `ForestTokens.kt`; error memakai palet bersama.
 */
private val ForestColors: ColorScheme = darkColorScheme(
    primary = ForestEmerald,
    onPrimary = ForestOnEmerald,
    primaryContainer = ForestEmeraldContainer,
    onPrimaryContainer = ForestOnEmeraldContainer,
    secondary = ForestUltramarine,
    onSecondary = ForestOnUltramarine,
    secondaryContainer = ForestUltramarineContainer,
    onSecondaryContainer = ForestOnUltramarineContainer,
    tertiary = ForestFirefly,
    onTertiary = ForestOnFirefly,
    tertiaryContainer = ForestFireflyContainer,
    onTertiaryContainer = ForestOnFireflyContainer,
    background = Color.Transparent,
    onBackground = ForestTextPrimary,
    surface = ForestSurface,
    onSurface = ForestTextPrimary,
    surfaceVariant = ForestSurfaceHigh,
    onSurfaceVariant = ForestTextSecondary,
    surfaceContainer = ForestSurfaceContainer,
    surfaceContainerHigh = ForestSurfaceHigh,
    surfaceContainerHighest = ForestSurfaceHighest,
    surfaceContainerLow = ForestSurfaceLow,
    surfaceContainerLowest = ForestSurfaceLowest,
    inverseSurface = ForestTextPrimary,
    inverseOnSurface = ForestBase,
    inversePrimary = ForestEmerald,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    outline = ForestOutline,
    outlineVariant = ForestOutlineVariant,
    scrim = Color.Black
)

/**
 * [Batch 1.0.98] Skema Desert Titanium. Pola PERSIS [ForestColors]: `background` TRANSPARAN dengan sengaja, latar nyata
 * (langit titanium, medali matahari, bukit pasir) digambar sekali oleh `desertBackdrop` di root `MainActivity`;
 * `inverseOnSurface` memakai [DesertBase]. Neutral/aksen/kontras: lihat `DesertTokens.kt`; error memakai palet bersama.
 */
private val DesertColors: ColorScheme = darkColorScheme(
    primary = DesertChampagne,
    onPrimary = DesertOnChampagne,
    primaryContainer = DesertChampagneContainer,
    onPrimaryContainer = DesertOnChampagneContainer,
    secondary = DesertOasis,
    onSecondary = DesertOnOasis,
    secondaryContainer = DesertOasisContainer,
    onSecondaryContainer = DesertOnOasisContainer,
    tertiary = DesertAmber,
    onTertiary = DesertOnAmber,
    tertiaryContainer = DesertAmberContainer,
    onTertiaryContainer = DesertOnAmberContainer,
    background = Color.Transparent,
    onBackground = DesertTextPrimary,
    surface = DesertSurfaceLow,
    onSurface = DesertTextPrimary,
    surfaceVariant = DesertSurfaceHigh,
    onSurfaceVariant = DesertTextSecondary,
    surfaceContainer = DesertSurfaceContainer,
    surfaceContainerHigh = DesertSurfaceHigh,
    surfaceContainerHighest = DesertSurfaceHighest,
    surfaceContainerLow = DesertSurfaceLow,
    surfaceContainerLowest = DesertSurfaceLowest,
    inverseSurface = DesertTextPrimary,
    inverseOnSurface = DesertBase,
    inversePrimary = DesertChampagne,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    outline = DesertOutline,
    outlineVariant = DesertOutlineVariant,
    scrim = Color.Black
)

/**
 * [Batch 1.0.100] Skema Burgundy Frost. Pola PERSIS [DesertColors]: `background` TRANSPARAN dengan sengaja, latar nyata (langit navy,
 * kabut anggur, medali guilloche, arkade) digambar sekali oleh `burgundyBackdrop` di root `MainActivity`; `inverseOnSurface` memakai
 * [BurgundyBase]. Neutral/aksen/kontras: lihat `BurgundyTokens.kt`; error memakai palet bersama.
 */
private val BurgundyColors: ColorScheme = darkColorScheme(
    primary = BurgundyClaret,
    onPrimary = BurgundyOnClaret,
    primaryContainer = BurgundyClaretContainer,
    onPrimaryContainer = BurgundyOnClaretContainer,
    secondary = BurgundyIce,
    onSecondary = BurgundyOnIce,
    secondaryContainer = BurgundyIceContainer,
    onSecondaryContainer = BurgundyOnIceContainer,
    tertiary = BurgundyGold,
    onTertiary = BurgundyOnGold,
    tertiaryContainer = BurgundyGoldContainer,
    onTertiaryContainer = BurgundyOnGoldContainer,
    background = Color.Transparent,
    onBackground = BurgundyTextPrimary,
    surface = BurgundySurfaceLow,
    onSurface = BurgundyTextPrimary,
    surfaceVariant = BurgundySurfaceHigh,
    onSurfaceVariant = BurgundyTextSecondary,
    surfaceContainer = BurgundySurfaceContainer,
    surfaceContainerHigh = BurgundySurfaceHigh,
    surfaceContainerHighest = BurgundySurfaceHighest,
    surfaceContainerLow = BurgundySurfaceLow,
    surfaceContainerLowest = BurgundySurfaceLowest,
    inverseSurface = BurgundyTextPrimary,
    inverseOnSurface = BurgundyBase,
    inversePrimary = BurgundyClaret,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    outline = BurgundyOutline,
    outlineVariant = BurgundyOutlineVariant,
    scrim = Color.Black
)

/**
 * [Batch 1.0.108] Skema Sakura Midnight. Pola PERSIS [BurgundyColors]: `background` TRANSPARAN dengan sengaja, latar nyata (langit indigo, bintang,
 * bulan, ranting sakura, gunung/torii/pagoda, kelopak margin) digambar sekali oleh `sakuraBackdrop` di root `MainActivity`; `inverseOnSurface`
 * memakai [SakuraBase]. Neutral/aksen/kontras: lihat `SakuraTokens.kt`; error memakai palet bersama.
 */
private val SakuraColors: ColorScheme = darkColorScheme(
    primary = SakuraBlossom,
    onPrimary = SakuraOnBlossom,
    primaryContainer = SakuraBlossomContainer,
    onPrimaryContainer = SakuraOnBlossomContainer,
    secondary = SakuraWisteria,
    onSecondary = SakuraOnWisteria,
    secondaryContainer = SakuraWisteriaContainer,
    onSecondaryContainer = SakuraOnWisteriaContainer,
    tertiary = SakuraGold,
    onTertiary = SakuraOnGold,
    tertiaryContainer = SakuraGoldContainer,
    onTertiaryContainer = SakuraOnGoldContainer,
    background = Color.Transparent,
    onBackground = SakuraTextPrimary,
    surface = SakuraSurfaceLow,
    onSurface = SakuraTextPrimary,
    surfaceVariant = SakuraSurfaceHigh,
    onSurfaceVariant = SakuraTextSecondary,
    surfaceContainer = SakuraSurfaceContainer,
    surfaceContainerHigh = SakuraSurfaceHigh,
    surfaceContainerHighest = SakuraSurfaceHighest,
    surfaceContainerLow = SakuraSurfaceLow,
    surfaceContainerLowest = SakuraSurfaceLowest,
    inverseSurface = SakuraTextPrimary,
    inverseOnSurface = SakuraBase,
    inversePrimary = SakuraBlossom,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    outline = SakuraOutline,
    outlineVariant = SakuraOutlineVariant,
    scrim = Color.Black
)

private val VaultExtra = VaultExtraColors(slate = SettingsAccent, slateContainer = SettingsAccentContainer)
private val CupertinoExtra = VaultExtraColors(slate = CupertinoIndigo, slateContainer = CupertinoIndigoContainer)
private val NeumorphismExtra = VaultExtraColors(slate = NeoMagenta, slateContainer = NeoMagentaContainer)
private val GlassExtra = VaultExtraColors(slate = GlassGlacier, slateContainer = GlassGlacierContainer)
private val CosmicExtra = VaultExtraColors(slate = CosmicPulsar, slateContainer = CosmicPulsarContainer)
private val ForestExtra = VaultExtraColors(slate = ForestAquamarine, slateContainer = ForestAquamarineContainer)
private val DesertExtra = VaultExtraColors(slate = DesertTitanium, slateContainer = DesertTitaniumContainer)
private val BurgundyExtra = VaultExtraColors(slate = BurgundyPlatinum, slateContainer = BurgundyPlatinumContainer)
private val SakuraExtra = VaultExtraColors(slate = SakuraMist, slateContainer = SakuraMistContainer)

val LocalVaultExtraColors = staticCompositionLocalOf { VaultExtra }

/** (v8.23.2) Gaya visual aktif (`TactileSurface` konsumsi ini) -- default GLASSMORPHISM, sama seperti v8.23.1 sebelum toggle nyata ada. */
val LocalThemeStyle = staticCompositionLocalOf { ThemeStyleOption.GLASSMORPHISM }

object VaultTheme {
    val extraColors: VaultExtraColors
        @Composable get() = LocalVaultExtraColors.current

    val style: ThemeStyleOption
        @Composable get() = LocalThemeStyle.current
}

/**
 * (v8.23.2) Parameter `themeStyle` baru -- default `GLASSMORPHISM` supaya
 * call site lama (`MainActivity.kt` sebelum wiring) tetap valid tanpa
 * ubah signature secara breaking. Pemanggil sekarang (`MainActivity.kt`)
 * mengirim nilai nyata dari `MainViewModel.themeStyle` (DataStore).
 *
 * (v8.31.2) `shapes` sekarang KONDISIONAL thd `themeStyle` -- gaya
 * Cupertino (rename dari HYBRID di v8.31.4) pakai [CupertinoShapes] (radius
 * lebih besar, kesan Cupertino), gaya lain TETAP [PromptVaultShapes] (skala
 * M3 baku, TIDAK berubah). Lihat javadoc lengkap alasan teknik ini (bukan
 * override per-cabang di `TactileSurface`) di [CupertinoShapes].
 *
 * (lanjutan restyling Cupertino murni, 2026-08-27) `typography` KINI juga
 * KONDISIONAL, pola identik persis baris `shapes` di atas -- Cupertino
 * pakai [CupertinoTypography] (skala HIG iOS-ish), 3 gaya lain TETAP
 * [PromptVaultTypography] (M3 baku, 0 berubah). Lihat javadoc lengkap di
 * [CupertinoTypography] (`Type.kt`).
 *
 * (fase terakhir restyling Cupertino murni, 2026-08-28) `colorScheme` &
 * `LocalVaultExtraColors` KINI juga KONDISIONAL, pola identik persis 2
 * baris di atas -- Cupertino pakai [CupertinoColors]/`CupertinoExtra`
 * (warna sistem iOS: systemBlue/Teal/Orange/Red/Indigo), 3 gaya lain TETAP
 * [PromptVaultColors]/`VaultExtra` (M3 calm biru lama, 0 berubah). Ini
 * MENUTUP SEMUA 3 item pending restyling Cupertino murni (typography,
 * custom dialog, warna sistem) -- lihat [CupertinoTokens] utk daftar
 * lengkap progres.
 *
 * (2026-08-29, permintaan eksplisit user) `colorScheme` sekarang 3-cabang
 * (bukan cuma cabang boolean `isCupertino`) -- NEUMORPHISM dapat skema
 * warna sendiri, [NeumorphismColors] ("Teal & Amber (Blade Runner)", lihat
 * javadoc lengkap di [NeumorphismColors] & `Color.kt`). `shapes`/
 * `typography`/`LocalVaultExtraColors` TIDAK ikut berubah utk NEUMORPHISM
 * (TETAP [PromptVaultShapes]/[PromptVaultTypography]/`VaultExtra`, sama
 * persis GLASSMORPHISM/MATERIAL3) -- user cuma minta "kombinasi warna",
 * bukan rombak shape/tipografi/aksen ke-4 spt restyling Cupertino murni di
 * atas; scope sengaja dijaga sempit sesuai yang diminta.
 *
 * (2026-08-29, lanjutan sesi sama) SUSUL: `shapes`/`typography` KINI *juga*
 * 3-cabang, pola PERSIS `colorScheme` di atas -- NEUMORPHISM dapat
 * [NeumorphismShapes] (`Shapes.kt`, keluarga `CutCornerShape` -- sudut
 * potong tegas, kebalikan arah bulat/lembut Cupertino) & [NeumorphismTypography]
 * (`Type.kt`, [CodeFont] monospace+tebal+tracking lebar utk role
 * display/headline/label -- kesan "signage/HUD terminal" khas Blade
 * Runner). Paragraf di atas ("shapes/typography TIDAK ikut berubah")
 * SEKARANG USANG -- diperbarui di sini alih-alih dihapus, konsisten pola
 * arsip riwayat di seluruh file ini. Trigger: user eksplisit minta
 * "shape/typography ala Blade Runner, seperti tema warnanya" (menyusul
 * `NeumorphismColors` yang sudah lebih dulu ada) -- scope sekarang
 * melengkapi 2 sumbu identitas visual yang tadinya sengaja ditunda.
 * `LocalVaultExtraColors` (aksen ke-4 "Pengaturan") TETAP TIDAK berubah --
 * di luar cakupan permintaan sesi ini (cuma shape+tipografi), tetap reuse
 * `VaultExtra` sama seperti GLASSMORPHISM/MATERIAL3.
 *
 * (2026-08-29, sesi lanjutan lagi) SUSUL LAGI, MENUTUP 4/4: aksen ke-4
 * (`LocalVaultExtraColors`) SEKARANG *juga* 3-cabang, pola PERSIS 3 baris
 * di atas -- NEUMORPHISM dapat `NeumorphismExtra` (slot "Pengaturan" ->
 * [NeoMagenta], neon magenta/pink BR2049, lihat javadoc lengkap di
 * `Color.kt`). Paragraf tepat di atas ("LocalVaultExtraColors TETAP TIDAK
 * berubah") SEKARANG jg usang -- diperbarui di sini. Dengan ini SEMUA 4
 * sumbu identitas visual Neumorphism (warna, shape, tipografi, aksen ke-4)
 * sudah lengkap kondisional per `themeStyle`, menutup permintaan
 * bertahap sepanjang sesi hari ini. Var lokal `isCupertino` (dipakai
 * ternary boolean lama) DIHAPUS -- sudah 0 pemakai lagi stlh baris
 * terakhir ini ikut pindah ke `when`.
 *
 * (2026-08-29, sesi baru) `typography` SEKARANG bercabang 4-arah (bukan 3)
 * -- GLASSMORPHISM dapat asetnya sendiri, [GlassTypography] (`Type.kt`,
 * javadoc lengkap di sana termasuk catatan SUPERSEDE thd syarat lama
 * `GlassTokens.kt` v8.23.0 yg pernah bilang typography Glass tidak boleh
 * disentuh). MATERIAL3 sekarang SATU-SATUNYA gaya yg pakai
 * [PromptVaultTypography] via `else` (sebelumnya GLASSMORPHISM ikut
 * numpang cabang `else` yg sama, sekarang sudah dipisah).
 * `colorScheme`/`shapes`/`extraColors` GLASSMORPHISM TIDAK ikut berubah
 * sesi ini -- scope sengaja cuma typography sesuai yg diminta.
 *
 * (2026-08-29, sesi lanjutan lagi) SUSUL: `shapes` KINI *juga* bercabang
 * 4-arah, pola PERSIS `typography` di atas -- GLASSMORPHISM dapat
 * [GlassShapes] (`Shapes.kt`, `RoundedCornerShape` PALING besar/lembut
 * dari 4 gaya -- kesan "sudut kaca beku/frosted", javadoc lengkap di sana
 * termasuk supersede lanjutan thd `GlassTokens.kt`). Paragraf tepat di
 * atas ("shapes GLASSMORPHISM TIDAK ikut berubah") SEKARANG usang --
 * diperbarui di sini. MATERIAL3 tetap satu2nya pemakai [PromptVaultShapes]
 * via `else`. `colorScheme`/`extraColors` GLASSMORPHISM MASIH belum
 * berubah -- scope sesi ini baru shape, warna/aksen-4 nyusul kalau
 * diminta lanjut.
 *
 * (2026-08-29, sesi lanjutan lagi) SUSUL LAGI, MENUTUP 4/4: `colorScheme`
 * & `extraColors` SEKARANG *juga* bercabang 4-arah, pola PERSIS
 * `typography`/`shapes` di atas -- GLASSMORPHISM dapat [GlassColors]
 * (slot primary/secondary/tertiary: Ice Blue/Frost Aqua/Pale Prism
 * Violet, SEMUA dingin -- syarat "calm, gak boleh warm" `GlassTokens.kt`
 * v8.23.0 TETAP dihormati penuh) & `GlassExtra` (aksen ke-4 "Pengaturan"
 * -> [GlassGlacier], glacier mint). Paragraf tepat di atas ("colorScheme/
 * extraColors GLASSMORPHISM MASIH belum berubah") SEKARANG usang --
 * diperbarui di sini. MATERIAL3 tetap satu2nya pemakai [PromptVaultColors]/
 * `VaultExtra` via `else`. Dengan ini SEMUA 4 sumbu identitas visual Glass
 * (warna, shape, tipografi, aksen ke-4) sudah lengkap kondisional per
 * `themeStyle`, menutup permintaan bertahap Glassmorphism sepanjang sesi
 * ini -- lihat javadoc lengkap hue & kontras di `Color.kt`.
 *
 * (Batch 1.0.37) COSMIC_ORANGE: `colorScheme` dan `extraColors` bercabang sendiri ([CosmicOrangeColors],
 * `CosmicExtra`); `typography` dan `shapes` SENGAJA tetap jatuh ke `else` (skala M3 baku, sama dengan MATERIAL3)
 * supaya cakupan tetap sempit: yang diminta warna + ornamen, bukan rombak tipografi/bentuk.
 *
 * (Batch 1.0.43) MIDNIGHT_FOREST: pola identik COSMIC_ORANGE ([ForestColors], `ForestExtra`; typography/shapes via `else`).
 */
@Composable
fun PromptVaultTheme(themeStyle: ThemeStyleOption = ThemeStyleOption.GLASSMORPHISM, content: @Composable () -> Unit) {
    val colorScheme = when (themeStyle) {
        ThemeStyleOption.CUPERTINO -> CupertinoColors
        ThemeStyleOption.NEUMORPHISM -> NeumorphismColors
        ThemeStyleOption.GLASSMORPHISM -> GlassColors
        ThemeStyleOption.COSMIC_ORANGE -> CosmicOrangeColors
        ThemeStyleOption.MIDNIGHT_FOREST -> ForestColors
        ThemeStyleOption.DESERT_TITANIUM -> DesertColors
        ThemeStyleOption.BURGUNDY_FROST -> BurgundyColors
        ThemeStyleOption.SAKURA_MIDNIGHT -> SakuraColors
        else -> PromptVaultColors
    }
    // [Batch 1.0.131] Pemecahan baris SEIMBANG untuk semua teks di semua gaya (tanpa kata yatim di baris terakhir); dihitung sekali per gaya.
    val typography = remember(themeStyle) {
        when (themeStyle) {
            ThemeStyleOption.CUPERTINO -> CupertinoTypography
            ThemeStyleOption.NEUMORPHISM -> NeumorphismTypography
            ThemeStyleOption.GLASSMORPHISM -> GlassTypography
            else -> PromptVaultTypography
        }.withBalancedLineBreaks()
    }
    val shapes = when (themeStyle) {
        ThemeStyleOption.CUPERTINO -> CupertinoShapes
        ThemeStyleOption.NEUMORPHISM -> NeumorphismShapes
        ThemeStyleOption.GLASSMORPHISM -> GlassShapes
        else -> PromptVaultShapes
    }
    val extraColors = when (themeStyle) {
        ThemeStyleOption.CUPERTINO -> CupertinoExtra
        ThemeStyleOption.NEUMORPHISM -> NeumorphismExtra
        ThemeStyleOption.GLASSMORPHISM -> GlassExtra
        ThemeStyleOption.COSMIC_ORANGE -> CosmicExtra
        ThemeStyleOption.MIDNIGHT_FOREST -> ForestExtra
        ThemeStyleOption.DESERT_TITANIUM -> DesertExtra
        ThemeStyleOption.BURGUNDY_FROST -> BurgundyExtra
        ThemeStyleOption.SAKURA_MIDNIGHT -> SakuraExtra
        else -> VaultExtra
    }
    CompositionLocalProvider(
        LocalVaultExtraColors provides extraColors,
        LocalThemeStyle provides themeStyle,
        // Batch 1.0.70: spesifikasi kedalaman per gaya (`Depth.kt`), dibaca TactileSurface/TactileSwitch/GroupedListRow.
        LocalDepthSpec provides depthSpecFor(themeStyle)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
