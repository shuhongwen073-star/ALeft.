package com.aleft.app.core.common.settings

import com.aleft.app.core.common.model.BoardingPassTheme

enum class ThemeMode { DARK, LIGHT, SYSTEM }

enum class MapTheme { DARK, LIGHT }

enum class AircraftTheme { DEFAULT, GOLD, RED }

enum class AppLanguage { FOLLOW_SYSTEM, ZH, EN }

/**
 * 应用设置（全部持久化于 DataStore）。
 * 专注辅助相关项可随时关闭，不影响基本飞行功能。
 */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val mapTheme: MapTheme = MapTheme.DARK,
    val aircraftTheme: AircraftTheme = AircraftTheme.DEFAULT,
    val boardingPassTheme: BoardingPassTheme = BoardingPassTheme.STANDARD,
    val language: AppLanguage = AppLanguage.FOLLOW_SYSTEM,
    val vibrationEnabled: Boolean = true,
    val audioEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val focusReminderEnabled: Boolean = true,
    val allowlist: Set<String> = emptySet(),
)

/** 解析主题模式为深色布尔值。 */
fun resolveDarkTheme(mode: ThemeMode, systemDark: Boolean): Boolean = when (mode) {
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
    ThemeMode.SYSTEM -> systemDark
}
