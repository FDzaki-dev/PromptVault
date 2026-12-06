package com.elprompter.promptvault.ui.theme

import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/**
 * [Batch 1.0.117, kontingensi jank cold-start] Kontrak [ReliefSpriteCache] yang menutup akar jank Batch 1.0.116: `slot()` TIDAK PERNAH
 * membangun sprite di utas pemanggil (utas UI saat kartu pertama digambar), membangun SEKALI per densitas, dan kegagalan bake (mis. OOM)
 * hanya mengosongkan slot tanpa menjatuhkan app. Semua tes deterministik: bake sengaja ditahan oleh gerbang (latch), bukan oleh waktu.
 */
class ReliefSpriteCacheTest {

    private fun <T : Any> awaitValue(slot: SpriteSlot<T>, expected: T) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(WAIT_SECONDS)
        while (slot.value == null && System.nanoTime() < deadline) Thread.sleep(POLL_MS)
        assertEquals(expected, slot.value)
    }

    @Test
    fun `slot returns before the bake finishes and builds off the calling thread`() {
        val buildThread = AtomicReference<Thread?>(null)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val cache = ReliefSpriteCache<String> {
            buildThread.set(Thread.currentThread())
            entered.countDown()
            release.await(WAIT_SECONDS, TimeUnit.SECONDS)
            "baked"
        }
        val slot = cache.slot(Density(2f))
        // Bake tertahan sampai `release`: bila slot() membangun sinkron di utas pemanggil, nilai sudah terisi di sini (dan tes lambat gagal).
        assertNull(slot.value)
        assertTrue(entered.await(WAIT_SECONDS, TimeUnit.SECONDS))
        assertNotSame(Thread.currentThread(), buildThread.get())
        release.countDown()
        awaitValue(slot, "baked")
    }

    @Test
    fun `same density builds once and returns the same slot`() {
        val builds = AtomicInteger(0)
        val cache = ReliefSpriteCache<String> {
            builds.incrementAndGet()
            "baked"
        }
        val first = cache.slot(Density(2f))
        val second = cache.slot(Density(2f))
        assertSame(first, second)
        awaitValue(first, "baked")
        assertSame(first, cache.slot(Density(2f)))
        assertEquals(1, builds.get())
    }

    @Test
    fun `different densities get separate slots each built once`() {
        val builds = AtomicInteger(0)
        val cache = ReliefSpriteCache<String> { density ->
            builds.incrementAndGet()
            density.density.toString()
        }
        val low = cache.slot(Density(2f))
        val high = cache.slot(Density(3f))
        assertNotSame(low, high)
        awaitValue(low, "2.0")
        awaitValue(high, "3.0")
        assertEquals(2, builds.get())
    }

    @Test
    fun `failed bake leaves the slot empty without crashing and without rebuilding`() {
        val builds = AtomicInteger(0)
        val cache = ReliefSpriteCache<String> { density ->
            builds.incrementAndGet()
            if (density.density == FAILING_DENSITY) throw OutOfMemoryError("simulasi") else "baked"
        }
        val failing = cache.slot(Density(FAILING_DENSITY))
        val healthy = cache.slot(Density(2f))
        awaitValue(healthy, "baked")
        assertNull(failing.value)
        // Slot gagal tetap dipakai ulang (tidak membangun ulang tanpa henti); bake satu utas berurutan, jadi bake ke-3 selesai SETELAH
        // bake ulang yang keliru (bila ada) dan hitungan terbaca pasti.
        assertSame(failing, cache.slot(Density(FAILING_DENSITY)))
        awaitValue(cache.slot(Density(3f)), "baked")
        assertNull(failing.value)
        assertEquals(3, builds.get())
    }

    @Test
    fun `concurrent requests for one density build exactly once`() {
        val builds = AtomicInteger(0)
        val cache = ReliefSpriteCache<String> {
            builds.incrementAndGet()
            "baked"
        }
        val gate = CountDownLatch(1)
        val results = Collections.synchronizedList(ArrayList<SpriteSlot<String>>())
        val threads = List(CALLERS) {
            Thread {
                gate.await()
                results.add(cache.slot(Density(3f)))
            }
        }
        threads.forEach { thread -> thread.start() }
        gate.countDown()
        threads.forEach { thread -> thread.join(TimeUnit.SECONDS.toMillis(WAIT_SECONDS)) }
        assertEquals(CALLERS, results.size)
        results.forEach { assertSame(results[0], it) }
        awaitValue(results[0], "baked")
        assertEquals(1, builds.get())
    }

    private companion object {
        const val WAIT_SECONDS = 10L
        const val POLL_MS = 10L
        const val CALLERS = 8
        const val FAILING_DENSITY = 1f
    }
}
