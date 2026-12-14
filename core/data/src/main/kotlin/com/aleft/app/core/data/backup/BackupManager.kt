package com.aleft.app.core.data.backup

import com.aleft.app.core.data.dao.AirportDao
import com.aleft.app.core.data.dao.BoardingPassDao
import com.aleft.app.core.data.dao.FlightRecordDao
import com.aleft.app.core.data.db.BoardingPassEntity
import com.aleft.app.core.data.db.FlightRecordEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/** 备份数据载荷。 */
@Serializable
data class BackupData(
    val version: Int = 1,
    val exportedAt: Long,
    val flightRecords: List<FlightRecordEntity> = emptyList(),
    val boardingPasses: List<BoardingPassEntity> = emptyList(),
    val favoriteAirportCodes: List<String> = emptyList(),
)

/**
 * 数据备份/恢复/导出（PRD §3.21）。JSON 序列化，全量导出、幂等恢复。
 */
@Singleton
class BackupManager @Inject constructor(
    private val flightRecordDao: FlightRecordDao,
    private val boardingPassDao: BoardingPassDao,
    private val airportDao: AirportDao,
) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    /** 导出为 JSON 字符串。 */
    suspend fun export(): String {
        val data = BackupData(
            exportedAt = System.currentTimeMillis(),
            flightRecords = flightRecordDao.all(),
            boardingPasses = boardingPassDao.all(),
            favoriteAirportCodes = airportDao.favoriteCodes(),
        )
        return json.encodeToString(data)
    }

    /** 从 JSON 恢复（清空后写入，返回恢复的飞行记录数）。 */
    suspend fun restore(jsonString: String): Int {
        val data = json.decodeFromString<BackupData>(jsonString)
        flightRecordDao.deleteAll()
        flightRecordDao.insertAll(data.flightRecords)
        boardingPassDao.deleteAll()
        boardingPassDao.insertAll(data.boardingPasses)
        airportDao.clearFavorites()
        data.favoriteAirportCodes.forEach { code -> airportDao.setFavoriteByIata(code, true) }
        return data.flightRecords.size
    }
}
