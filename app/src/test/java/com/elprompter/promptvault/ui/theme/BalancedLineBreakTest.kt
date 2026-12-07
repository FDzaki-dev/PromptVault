package com.elprompter.promptvault.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Batch 1.0.131: [withBalancedLineBreaks] harus memberi SEMUA 15 gaya pemecahan baris seimbang di keempat set tipografi, tanpa mengubah
 * ukuran, bobot, atau tinggi baris. Murni JVM (tanpa Compose runtime).
 */
class BalancedLineBreakTest {

    private fun styles(t: Typography): List<Pair<String, TextStyle>> = listOf(
        "displayLarge" to t.displayLarge, "displayMedium" to t.displayMedium, "displaySmall" to t.displaySmall,
        "headlineLarge" to t.headlineLarge, "headlineMedium" to t.headlineMedium, "headlineSmall" to t.headlineSmall,
        "titleLarge" to t.titleLarge, "titleMedium" to t.titleMedium, "titleSmall" to t.titleSmall,
        "bodyLarge" to t.bodyLarge, "bodyMedium" to t.bodyMedium, "bodySmall" to t.bodySmall,
        "labelLarge" to t.labelLarge, "labelMedium" to t.labelMedium, "labelSmall" to t.labelSmall
    )

    private val sets: Map<String, Typography> = mapOf(
        "PromptVault" to PromptVaultTypography,
        "Glass" to GlassTypography,
        "Cupertino" to CupertinoTypography,
        "Neumorphism" to NeumorphismTypography
    )

    @Test
    fun everyStyleInEverySet_usesBalancedLineBreak() {
        for ((setName, typography) in sets) {
            for ((name, style) in styles(typography.withBalancedLineBreaks())) {
                assertEquals("$setName.$name", LineBreak.Heading, style.lineBreak)
            }
        }
    }

    @Test
    fun sizeWeightAndLineHeight_areUnchanged() {
        for ((setName, typography) in sets) {
            val before = styles(typography)
            val after = styles(typography.withBalancedLineBreaks())
            for (i in before.indices) {
                val (name, b) = before[i]
                val a = after[i].second
                assertEquals("$setName.$name fontSize", b.fontSize, a.fontSize)
                assertEquals("$setName.$name fontWeight", b.fontWeight, a.fontWeight)
                assertEquals("$setName.$name lineHeight", b.lineHeight, a.lineHeight)
                assertEquals("$setName.$name letterSpacing", b.letterSpacing, a.letterSpacing)
            }
        }
    }
}
