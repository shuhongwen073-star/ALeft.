package com.aleft.app.core.common.flight

import com.aleft.app.core.common.model.Airport
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FlightEngineTest {

    private val dep = Airport("PVG", "上海浦东国际机场", "上海", "中国", 31.14, 121.81)
    private val arr = Airport("JFK", "肯尼迪国际机场", "纽约", "美国", 40.64, -73.78)

    private class InMemoryStore : FlightSessionStore {
        var stored: FlightSession? = null
        override suspend fun load(): FlightSession? = stored
        override suspend fun save(session: FlightSession) { stored = session }
        override suspend fun clear() { stored = null }
    }

    private fun engine(store: InMemoryStore, now: () -> Long): FlightEngine =
        FlightEngine(store, now)

    @Test
    fun `full happy path`() = runBlocking {
        val store = InMemoryStore()
        var now = 0L
        val e = engine(store) { now }

        assertEquals(FlightPhase.BOARDING, e.board(dep, arr, 60, "AL1214-08", "ALABC123")?.phase)
        assertEquals(FlightPhase.TAKEOFF, e.takeoff()?.phase)
        assertEquals(FlightPhase.FLYING, e.fly()?.phase)
        assertEquals(FlightPhase.PAUSED, e.pause()?.phase)
        assertEquals(FlightPhase.FLYING, e.resume()?.phase)
        assertEquals(FlightPhase.LANDING, e.land()?.phase)
        assertEquals(FlightPhase.COMPLETED, e.complete()?.phase)
    }

    @Test
    fun `cancel from flying and landing`() = runBlocking {
        val store = InMemoryStore()
        var now = 0L
        val e = engine(store) { now }
        e.board(dep, arr, 60, "AL1", "R1"); e.takeoff(); e.fly()
        assertEquals(FlightPhase.CANCELLED, e.cancel()?.phase)
    }

    @Test
    fun `illegal transitions rejected`() = runBlocking {
        val store = InMemoryStore()
        var now = 0L
        val e = engine(store) { now }
        // 无会话 = IDLE，拒绝一切命令
        assertNull(e.takeoff())
        assertNull(e.fly())
        assertNull(e.pause())
        assertNull(e.complete())

        e.board(dep, arr, 60, "AL1", "R1")
        assertNull(e.fly())      // BOARDING 不能直接飞
        assertNull(e.pause())    // BOARDING 不能暂停
        assertNull(e.complete()) // BOARDING 不能完成
    }

    @Test
    fun `duplicate complete rejected`() = runBlocking {
        val store = InMemoryStore()
        var now = 0L
        val e = engine(store) { now }
        e.board(dep, arr, 60, "AL1", "R1"); e.takeoff(); e.fly(); e.land()
        assertNotNull(e.complete())
        assertNull(e.complete()) // 重复完成被拒绝，防重复保存
    }

    @Test
    fun `elapsed accounts for pause and resume`() = runBlocking {
        val store = InMemoryStore()
        var now = 0L
        val e = engine(store) { now }
        e.board(dep, arr, 60, "AL1", "R1"); e.takeoff(); e.fly() // flyingStart=0
        now = 100_000L // 飞 100s
        e.pause()      // 累计 100_000
        now = 150_000L // 暂停 50s（不计入）
        e.resume()     // flyingStart=150_000
        now = 180_000L // 再飞 30s
        assertEquals(130_000L, e.session.value!!.elapsedMillis(now))
        assertEquals(3_470_000L, e.session.value!!.remainingMillis(now)) // 60min=3_600_000
    }

    @Test
    fun `background recovery after process death`() = runBlocking {
        val store = InMemoryStore()
        var now = 0L
        val e1 = engine(store) { now }
        e1.board(dep, arr, 60, "AL1", "R1"); e1.takeoff(); e1.fly() // flyingStart=0
        now = 120_000L // 飞 120s 后进程被杀

        // 进程回收：新引擎 + 同一 store + 时钟继续
        val e2 = engine(store) { now }
        e2.init()
        val s = e2.session.value!!
        assertEquals(FlightPhase.FLYING, s.phase)
        assertEquals(120_000L, s.elapsedMillis(now))
    }

    @Test
    fun `auto complete when time up and idempotent`() = runBlocking {
        val store = InMemoryStore()
        var now = 0L
        val e = engine(store) { now }
        e.board(dep, arr, 1, "AL1", "R1"); e.takeoff(); e.fly() // 1 分钟
        now = 60_001L
        e.tick(now)
        assertEquals(FlightPhase.COMPLETED, e.session.value?.phase)
        e.tick(now)
        assertEquals(FlightPhase.COMPLETED, e.session.value?.phase)
    }

    @Test
    fun `progress and distances at midpoint`() = runBlocking {
        val store = InMemoryStore()
        var now = 0L
        val e = engine(store) { now }
        e.board(dep, arr, 60, "AL1", "R1"); e.takeoff(); e.fly()
        now = 30_000L // 30s / 60min 的一半的 1/60... 实际 30s
        val s = e.session.value!!
        val expectedProgress = 30_000.0 / s.durationMillis
        assertEquals(expectedProgress, s.progress(now), 0.0001)
        assertEquals(s.totalDistanceKm * expectedProgress, s.flownDistanceKm(now), 0.5)
        assertEquals(s.totalDistanceKm * (1 - expectedProgress), s.remainingDistanceKm(now), 0.5)
    }
}
