package com.aleft.app.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 专注中断记录：飞行期间应用切到后台（用户离开）时记录一次「中断」。
 * 仅记录本应用自身生命周期，不监控其他应用。
 */
@Entity(tableName = "interruptions")
data class InterruptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flightNumber: String,
    val timestamp: Long,
    val durationSeconds: Long,
)
