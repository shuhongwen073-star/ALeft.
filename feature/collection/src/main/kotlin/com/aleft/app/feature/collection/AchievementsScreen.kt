package com.aleft.app.feature.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleft.app.core.data.achievement.AchievementState
import com.aleft.app.core.designsystem.components.ALeftTopBar
import com.aleft.app.core.designsystem.components.Tag
import com.aleft.app.core.designsystem.components.iconFor

@Composable
fun AchievementsScreen(
    onBack: () -> Unit,
    viewModel: AchievementsViewModel = hiltViewModel(),
) {
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        ALeftTopBar(title = "成就", onBack = onBack)
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(achievements, key = { it.id }) { achievement ->
                AchievementCard(achievement)
            }
        }
    }
}

@Composable
private fun AchievementCard(achievement: AchievementState) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = iconFor(achievement.iconKey),
                contentDescription = null,
                tint = if (achievement.unlocked) MaterialTheme.colorScheme.primary else muted,
                modifier = Modifier.size(36.dp),
            )
            Spacer(Modifier.padding(start = 12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(achievement.title, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.padding(start = 8.dp))
                    when {
                        achievement.unlocked -> Tag("已解锁", containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        achievement.target > 1 -> Tag("${achievement.progress}/${achievement.target}")
                        else -> Tag("未解锁")
                    }
                }
                Text(achievement.description, style = MaterialTheme.typography.bodySmall, color = muted)
                if (!achievement.unlocked && achievement.target > 1) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { achievement.progress / achievement.target.toFloat() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (!achievement.unlocked && achievement.target <= 1) {
                Icon(Icons.Filled.Lock, contentDescription = "未解锁", tint = muted)
            }
        }
    }
}
