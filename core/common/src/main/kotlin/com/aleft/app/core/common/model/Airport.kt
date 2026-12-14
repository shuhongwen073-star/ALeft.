package com.aleft.app.core.common.model

import kotlinx.serialization.Serializable

/**
 * 机场领域模型（PRD §3.3）。
 * 注意：本任务使用临时数据填充；正式实现由 CatalogRepository 替换为 Room/网络数据源。
 */
@Serializable
data class Airport(
    val code: String,
    val name: String,
    val city: String,
    val country: String,
    val lat: Double,
    val lng: Double,
    val isFavorite: Boolean = false,
    val isCollected: Boolean = false,
)
