package com.aleft.app.feature.stats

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleft.app.core.designsystem.components.StatCard

@Composable
fun StatsScreen(
    onAchievements: () -> Unit,
    onHistory: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val s by viewModel.summary.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text("统计", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(label = "累计专注", value = "%d 分钟".format(s.totalFocusMinutes), modifier = Modifier.weight(1f))
            StatCard(label = "飞行次数", value = "${s.totalFlights}", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(label = "总里程", value = "%.0f km".format(s.totalDistanceKm), modifier = Modifier.weight(1f))
            StatCard(label = "飞抵机场", value = "${s.collectedAirports}", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        StatCard(label = "连续专注", value = "${s.streakDays} 天", caption = "连续完成飞行的自然日")

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onAchievements, modifier = Modifier.weight(1f)) { Text("查看成就") }
            OutlinedButton(onClick = onHistory, modifier = Modifier.weight(1f)) { Text("飞行记录") }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "图表（临时数据阶段，柱状图待接入）",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
