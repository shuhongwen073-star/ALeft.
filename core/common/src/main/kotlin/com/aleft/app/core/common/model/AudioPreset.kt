package com.aleft.app.core.common.model

/**
 * 白噪音音源预设（PRD §3.17）。
 */
data class AudioPreset(
    val id: String,
    val name: String,
    val iconKey: String,
    val enabled: Boolean,
    val volume: Float,
)
