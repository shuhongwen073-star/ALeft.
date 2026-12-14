package com.aleft.app.core.data.ingest

import javax.inject.Inject
import javax.inject.Singleton

/**
 * 首次启动时导入 OurAirports 机场数据（幂等：版本未变则不重导）。
 */
@Singleton
class AirportDataInitializer @Inject constructor(
    private val importer: AirportImporter,
    private val dataSource: AssetAirportDataSource,
) {
    suspend fun ensureImported() {
        try {
            if (importer.needsUpdate()) {
                dataSource.open().bufferedReader().use { reader -> importer.import(reader) }
            }
        } catch (_: Exception) {
            // 机场数据导入失败不阻塞应用启动
        }
    }
}
