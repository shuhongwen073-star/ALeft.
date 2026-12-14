package com.aleft.app.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleft.app.core.common.model.BoardingPassTheme
import com.aleft.app.core.common.settings.AircraftTheme
import com.aleft.app.core.common.settings.AppLanguage
import com.aleft.app.core.common.settings.MapTheme
import com.aleft.app.core.common.settings.ThemeMode

@Composable
fun SettingsScreen(
    onAudio: () -> Unit,
    onAchievements: () -> Unit,
    onAllowlist: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val interruptionCount by viewModel.interruptionCount.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text("设置", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        SectionCard("外观") {
            EnumChips("深色模式", ThemeMode.entries, settings.themeMode, { it.label() }) { viewModel.setThemeMode(it) }
            EnumChips("地图主题", MapTheme.entries, settings.mapTheme, { it.label() }) { viewModel.setMapTheme(it) }
            EnumChips("飞机主题", AircraftTheme.entries, settings.aircraftTheme, { it.label() }) { viewModel.setAircraftTheme(it) }
            EnumChips("登机牌主题", BoardingPassTheme.entries, settings.boardingPassTheme, { it.displayName }) { viewModel.setBoardingPassTheme(it) }
        }

        Spacer(Modifier.height(12.dp))
        SectionCard("语言与反馈") {
            EnumChips("语言", AppLanguage.entries, settings.language, { it.label() }) { viewModel.setLanguage(it) }
            ToggleRow("震动", settings.vibrationEnabled) { viewModel.setVibrationEnabled(it) }
        }

        Spacer(Modifier.height(12.dp))
        SectionCard("音频与通知") {
            ToggleRow("环境音", settings.audioEnabled) { viewModel.setAudioEnabled(it) }
            ToggleRow("通知", settings.notificationsEnabled) { viewModel.setNotificationsEnabled(it) }
            EntryRow("音频（白噪音 / 播报）", onAudio)
        }

        Spacer(Modifier.height(12.dp))
        SectionCard("专注辅助") {
            ToggleRow("专注提醒", settings.focusReminderEnabled) { viewModel.setFocusReminderEnabled(it) }
            EntryRow("允许名单", onAllowlist)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("专注中断记录", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text("$interruptionCount 次", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = viewModel::clearInterruptions, modifier = Modifier.fillMaxWidth()) {
                Text("清空中断记录")
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "专注辅助仅提醒 + 记录中断，不监控、不强制关闭其他应用，可随时关闭。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(12.dp))
        SectionCard("其他") {
            EntryRow("成就", onAchievements)
            Text("数据管理：备份 / 恢复 / 导出见「数据系统」，中断记录可在此清空。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Spacer(Modifier.height(12.dp))
        SectionCard("关于 ALeft.") {
            Text("ALeft. v0.1.0", style = MaterialTheme.typography.bodyLarge)
            Text("把每次专注，变成一次起飞。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Spacer(Modifier.height(12.dp))
        SectionCard("开源协议") {
            Text("MapLibre Native · BSD-2-Clause", style = MaterialTheme.typography.bodyMedium)
            Text("Media3 (androidx.media3) · Apache-2.0", style = MaterialTheme.typography.bodyMedium)
            Text("机场数据 OurAirports · Public Domain", style = MaterialTheme.typography.bodyMedium)
            Text("地图 © OpenStreetMap contributors © CARTO", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun EntryRow(title: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onClick) { Text("进入") }
    }
}

@Composable
private fun <T> EnumChips(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = selected == option,
                    onClick = { onSelect(option) },
                    label = { Text(label(option)) },
                )
            }
        }
    }
}

private fun ThemeMode.label(): String = when (this) {
    ThemeMode.DARK -> "深色"
    ThemeMode.LIGHT -> "浅色"
    ThemeMode.SYSTEM -> "跟随系统"
}

private fun MapTheme.label(): String = when (this) {
    MapTheme.DARK -> "深色"
    MapTheme.LIGHT -> "浅色"
}

private fun AircraftTheme.label(): String = when (this) {
    AircraftTheme.DEFAULT -> "默认"
    AircraftTheme.GOLD -> "金色"
    AircraftTheme.RED -> "红色"
}

private fun AppLanguage.label(): String = when (this) {
    AppLanguage.FOLLOW_SYSTEM -> "跟随系统"
    AppLanguage.ZH -> "中文"
    AppLanguage.EN -> "English"
}
