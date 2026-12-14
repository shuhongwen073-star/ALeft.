package com.aleft.app.core.data.repository

import com.aleft.app.core.data.achievement.AchievementState

/** 成就仓库接口（PRD §3.16）。 */
interface AchievementRepository {
    suspend fun achievements(): List<AchievementState>
}
