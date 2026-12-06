package com.elprompter.promptvault.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [Batch 1.0.125] Mengunci logika murni blok status kartu ringkasan Beranda (`HomeScreen.kt`): urutan prioritas keadaan, warna titik,
 * dan teks tiap keadaan. Tampilan Compose (titik, tinggi kartu, patah baris) hanya bisa dicek di HP.
 */
class HomeStatusLogicTest {

    @Test
    fun `no active rule wins over auto-sort state`() {
        assertEquals(HomeStatusKind.NO_RULES, homeStatusKind(activeRuleCount = 0, autoSortEnabled = true))
        assertEquals(HomeStatusKind.NO_RULES, homeStatusKind(activeRuleCount = 0, autoSortEnabled = false))
    }

    @Test
    fun `negative rule count is treated as no rule`() {
        assertEquals(HomeStatusKind.NO_RULES, homeStatusKind(activeRuleCount = -1, autoSortEnabled = true))
    }

    @Test
    fun `with rules the auto-sort switch decides`() {
        assertEquals(HomeStatusKind.AUTO_ON, homeStatusKind(activeRuleCount = 1, autoSortEnabled = true))
        assertEquals(HomeStatusKind.AUTO_OFF, homeStatusKind(activeRuleCount = 9, autoSortEnabled = false))
    }

    @Test
    fun `every kind has its own dot tone`() {
        val tones = HomeStatusKind.entries.map { homeStatusTone(it) }
        assertEquals(tones.size, tones.toSet().size)
        assertEquals(HomeStatusTone.WARN, homeStatusTone(HomeStatusKind.NO_RULES))
        assertEquals(HomeStatusTone.OK, homeStatusTone(HomeStatusKind.AUTO_ON))
        assertEquals(HomeStatusTone.NEUTRAL, homeStatusTone(HomeStatusKind.AUTO_OFF))
    }

    @Test
    fun `every kind has its own title and sentence`() {
        val titles = HomeStatusKind.entries.map { homeStatusTitleRes(it) }
        val bodies = HomeStatusKind.entries.map { homeStatusBodyRes(it) }
        assertEquals(titles.size, titles.toSet().size)
        assertEquals(bodies.size, bodies.toSet().size)
        for (kind in HomeStatusKind.entries) {
            assertNotEquals(kind.name, homeStatusTitleRes(kind), homeStatusBodyRes(kind))
        }
    }

    @Test
    fun `all kinds are covered by the mapping functions`() {
        assertTrue(HomeStatusKind.entries.size == 3)
        for (kind in HomeStatusKind.entries) {
            assertTrue(homeStatusTitleRes(kind) != 0)
            assertTrue(homeStatusBodyRes(kind) != 0)
        }
    }
}
