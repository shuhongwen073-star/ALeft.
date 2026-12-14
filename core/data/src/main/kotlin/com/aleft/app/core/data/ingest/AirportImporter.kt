package com.aleft.app.core.data.ingest

import com.aleft.app.core.data.dao.AirportDao
import com.aleft.app.core.data.dao.DataMetaDao
import com.aleft.app.core.data.db.AirportEntity
import com.aleft.app.core.data.db.DataMetaEntity
import java.io.Reader
import javax.inject.Inject
import javax.inject.Singleton

/** 导入结果。 */
data class ImportResult(val count: Int)

/**
 * 机场数据导入器：解析 CSV → 全量替换入库 → 写入元信息（来源/许可/版本/时间）。
 * 更新机制：比对 dataVersion，版本变化即重导（幂等，REPLACE）。
 */
@Singleton
class AirportImporter @Inject constructor(
    private val airportDao: AirportDao,
    private val dataMetaDao: DataMetaDao,
) {

    suspend fun import(reader: Reader): ImportResult =
        import(CsvAirportParser.parse(reader))

    suspend fun import(records: List<AirportEntity>): ImportResult {
        airportDao.deleteAll()
        airportDao.insertAll(records)
        dataMetaDao.put(
            DataMetaEntity(
                metaKey = META_KEY,
                source = OurAirports.SOURCE_NAME,
                sourceUrl = OurAirports.SOURCE_URL,
                license = OurAirports.LICENSE_NAME,
                licenseUrl = OurAirports.LICENSE_URL,
                dataVersion = OurAirports.DATA_VERSION,
                importedAt = System.currentTimeMillis(),
                recordCount = records.size,
            ),
        )
        return ImportResult(records.size)
    }

    suspend fun currentMeta(): DataMetaEntity? = dataMetaDao.get(META_KEY)

    suspend fun needsUpdate(): Boolean {
        val meta = currentMeta() ?: return true
        return meta.dataVersion != OurAirports.DATA_VERSION
    }

    companion object {
        const val META_KEY = "airports"
    }
}
