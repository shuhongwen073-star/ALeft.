package com.aleft.app.feature.audio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleft.app.core.common.model.AudioPreset
import com.aleft.app.core.designsystem.components.ALeftTopBar
import com.aleft.app.core.designsystem.components.iconFor

@Composable
fun AudioScreen(
    onBack: () -> Unit,
    viewModel: AudioViewModel = hiltViewModel(),
) {
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    val voiceEnabled by viewModel.voiceEnabled.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        ALeftTopBar(title = "音频", onBack = onBack)

        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("白噪音混音", style = MaterialTheme.typography.titleMedium)
            }
            items(presets, key = { it.id }) { preset ->
                AudioPresetRow(
                    preset = preset,
                    onToggle = { viewModel.toggle(preset.id) },
                    onVolume = { viewModel.setVolume(preset.id, it) },
                )
            }
            item {
                Spacer(Modifier.padding(top = 8.dp))
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("语音播报", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "起飞 / 巡航 / 降落节点自动播报",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = voiceEnabled, onCheckedChange = viewModel::setVoiceEnabled)
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioPresetRow(
    preset: AudioPreset,
    onToggle: () -> Unit,
    onVolume: (Float) -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = iconFor(preset.iconKey),
                    contentDescription = null,
                    tint = if (preset.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.padding(start = 12.dp))
                Text(preset.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(checked = preset.enabled, onCheckedChange = { onToggle() })
            }
            if (preset.enabled) {
                Slider(
                    value = preset.volume,
                    onValueChange = onVolume,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
