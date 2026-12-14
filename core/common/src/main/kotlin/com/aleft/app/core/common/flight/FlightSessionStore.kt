package com.aleft.app.core.common.flight

/** 飞行会话持久化接口（进程回收后恢复）。 */
interface FlightSessionStore {
    suspend fun load(): FlightSession?
    suspend fun save(session: FlightSession)
    suspend fun clear()
}
