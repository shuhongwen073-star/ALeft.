package com.aleft.app.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 数据元信息：记录数据来源、许可、版本与导入时间（PRD §3.3「记录数据来源/更新时间/许可」）。
 */
@Entity(tableName = "data_meta")
data class DataMetaEntity(
    @PrimaryKey val metaKey: String,
    val source: String,
    val sourceUrl: String,
    val license: String,
    val licenseUrl: String,
    val dataVersion: String,
    val importedAt: Long,
    val recordCount: Int,
)
