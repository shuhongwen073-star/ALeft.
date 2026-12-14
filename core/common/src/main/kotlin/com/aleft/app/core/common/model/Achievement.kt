package com.aleft.app.core.common.model

/**
 * 成就模型（PRD §3.16）。
 * [iconKey] 为语义图标键，由 UI 层映射为矢量图标（统一图标系统）。
 */
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val progress: Int,
    val target: Int,
    val unlocked: Boolean,
)
