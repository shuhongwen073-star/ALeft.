package com.aleft.app.core.common.flight

import com.aleft.app.core.common.model.Airport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 核心飞行引擎。
 *
 * 时间系统采用「持久化时间戳 + 单调时钟」，不依赖每秒递减变量：
 * - 已飞时间由 totalFlyingMillis + (now - flyingStartRealtime) 推导；
 * - 暂停/恢复/取消/降落通过 freeze() 累加飞行时长；
 * - 状态与时间戳在每次转移时持久化，进程回收后可恢复；
 * - 单调时钟（elapsedRealtime）对系统时间修改免疫。
 */
class FlightEngine(
    private val store: FlightSessionStore,
    private val monotonicMillis: () -> Long,
    private val wallMillis: () -> Long = { System.currentTimeMillis() },
) {
    private val _session = MutableStateFlow<FlightSession?>(null)
    val session: StateFlow<FlightSession?> = _session.asStateFlow()

    /** 恢复上次未完成/已完成的会话（进程回收后调用）。 */
    suspend fun init() {
        _session.value = store.load()
    }

    /** 登机：创建会话（IDLE → BOARDING）。 */
    suspend fun board(
        departure: Airport,
        arrival: Airport,
        focusMinutes: Int,
        flightNumber: String,
        recordNumber: String,
    ): FlightSession? {
        val cur = _session.value
        if (cur != null && cur.phase != FlightPhase.IDLE) return null
        val s = FlightSession(
            phase = FlightPhase.BOARDING,
            departure = departure,
            arrival = arrival,
            focusMinutes = focusMinutes,
            flightNumber = flightNumber,
            recordNumber = recordNumber,
            startedAtWall = wallMillis(),
        )
        _session.value = s
        store.save(s)
        return s
    }

    suspend fun takeoff() = dispatch(FlightCommand.TAKEOFF)
    suspend fun fly() = dispatch(FlightCommand.FLY)
    suspend fun pause() = dispatch(FlightCommand.PAUSE)
    suspend fun resume() = dispatch(FlightCommand.RESUME)
    suspend fun land() = dispatch(FlightCommand.LAND)
    suspend fun complete() = dispatch(FlightCommand.COMPLETE)
    suspend fun cancel() = dispatch(FlightCommand.CANCEL)
    suspend fun reset() = dispatch(FlightCommand.RESET)

    /** 分发命令；非法转移返回 null（幂等，不重复保存）。 */
    suspend fun dispatch(command: FlightCommand): FlightSession? {
        if (command == FlightCommand.RESET) {
            val cur = _session.value ?: return null
            if (cur.phase == FlightPhase.COMPLETED || cur.phase == FlightPhase.CANCELLED) {
                store.clear()
                _session.value = null
            }
            return null
        }
        val cur = _session.value ?: return null
        val next = transition(cur, command, monotonicMillis()) ?: return null
        _session.value = next
        store.save(next)
        return next
    }

    /** 标记飞行记录已保存（幂等，防进程回收后重复保存）。 */
    suspend fun markRecordSaved(at: Long = wallMillis()) {
        val s = _session.value ?: return
        if ((s.phase == FlightPhase.COMPLETED || s.phase == FlightPhase.CANCELLED) && s.recordSavedAt == null) {
            val next = s.copy(recordSavedAt = at)
            _session.value = next
            store.save(next)
        }
    }

    /** 定时检查：飞行时间到则自动完成（FLYING → COMPLETED，幂等）。 */
    suspend fun tick(now: Long = monotonicMillis()) {
        val s = _session.value ?: return
        if (s.phase == FlightPhase.FLYING && s.elapsedMillis(now) >= s.durationMillis) {
            val next = s.copy(
                phase = FlightPhase.COMPLETED,
                totalFlyingMillis = s.durationMillis,
                flyingStartRealtime = null,
            )
            _session.value = next
            store.save(next)
        }
    }

    private fun transition(current: FlightSession, cmd: FlightCommand, now: Long): FlightSession? {
        fun freeze(s: FlightSession): FlightSession =
            if (s.flyingStartRealtime != null) {
                s.copy(
                    totalFlyingMillis = s.totalFlyingMillis + (now - s.flyingStartRealtime).coerceAtLeast(0),
                    flyingStartRealtime = null,
                )
            } else {
                s
            }

        fun startFlying(s: FlightSession): FlightSession = s.copy(flyingStartRealtime = now)

        return when (cmd) {
            FlightCommand.TAKEOFF -> if (current.phase == FlightPhase.BOARDING) current.copy(phase = FlightPhase.TAKEOFF) else null
            FlightCommand.FLY -> if (current.phase == FlightPhase.TAKEOFF) startFlying(current.copy(phase = FlightPhase.FLYING)) else null
            FlightCommand.PAUSE -> if (current.phase == FlightPhase.FLYING) freeze(current).copy(phase = FlightPhase.PAUSED) else null
            FlightCommand.RESUME -> if (current.phase == FlightPhase.PAUSED) startFlying(current.copy(phase = FlightPhase.FLYING)) else null
            FlightCommand.LAND ->
                if (current.phase == FlightPhase.FLYING || current.phase == FlightPhase.PAUSED) {
                    freeze(current).copy(phase = FlightPhase.LANDING)
                } else null
            FlightCommand.COMPLETE -> if (current.phase == FlightPhase.LANDING) freeze(current).copy(phase = FlightPhase.COMPLETED) else null
            FlightCommand.CANCEL ->
                if (current.phase == FlightPhase.TAKEOFF || current.phase == FlightPhase.FLYING ||
                    current.phase == FlightPhase.PAUSED || current.phase == FlightPhase.LANDING
                ) {
                    freeze(current).copy(phase = FlightPhase.CANCELLED)
                } else null
            FlightCommand.RESET -> null
        }
    }
}
