package com.aleft.app.core.data.repository

import com.aleft.app.core.common.model.BoardingPass
import com.aleft.app.core.data.db.BoardingPassEntity
import kotlinx.coroutines.flow.Flow

/**
 * 登机牌仓库接口（PRD §3.7「登机牌保存」）。
 */
interface BoardingPassRepository {
    suspend fun save(pass: BoardingPass): Long
    fun observeAll(): Flow<List<BoardingPassEntity>>
}
