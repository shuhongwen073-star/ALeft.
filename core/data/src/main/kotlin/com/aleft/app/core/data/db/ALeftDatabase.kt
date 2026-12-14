package com.aleft.app.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.aleft.app.core.data.dao.AirportDao
import com.aleft.app.core.data.dao.BoardingPassDao
import com.aleft.app.core.data.dao.DataMetaDao
import com.aleft.app.core.data.dao.FlightRecordDao
import com.aleft.app.core.data.dao.FlightSessionDao
import com.aleft.app.core.data.dao.InterruptionDao

/**
 * ALeft 数据库。版本 1；schema 导出与迁移在后续迭代启用（ARCHITECTURE §5.4）。
 */
@Database(
    entities = [
        FlightRecordEntity::class,
        AirportEntity::class,
        DataMetaEntity::class,
        BoardingPassEntity::class,
        FlightSessionEntity::class,
        InterruptionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ALeftDatabase : RoomDatabase() {
    abstract fun flightRecordDao(): FlightRecordDao
    abstract fun airportDao(): AirportDao
    abstract fun dataMetaDao(): DataMetaDao
    abstract fun boardingPassDao(): BoardingPassDao
    abstract fun flightSessionDao(): FlightSessionDao
    abstract fun interruptionDao(): InterruptionDao
}
