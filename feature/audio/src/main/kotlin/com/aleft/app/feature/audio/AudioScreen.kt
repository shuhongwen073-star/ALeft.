package com.aleft.app.feature.audio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleft.app.core.designsystem.components.ALeftTopBar
import com.aleft.app.core.designsystem.components.iconFor
import com.aleft.app.core.media.AmbientSound

@Composable
fun AudioScreen(
    onBack: () -> Unit,
    viewModel: AudioViewModel = hiltViewModel(),
) {
    val sounds = viewModel.sounds
    val current by viewModel.current.collectAsStateWithLifecycle()
    val playing by viewModel.playing.collectAsStateWithLifecycle()
    val volume by viewModel.volume.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        ALeftTopBar(title = "音频", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("白噪音（程序化原创音频）", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "循环播放 · 后台播放（飞行时由前台服务保持）",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(sounds, key = { it.name }) { sound ->
                SoundRow(
                    sound = sound,
                    isCurrent = current == sound && playing,
                    volume = volume,
                    onToggle = { viewModel.toggle(sound) },
                    onVolume = viewModel::setVolume,
                )
            }
            item {
                Spacer(Modifier.padding(top = 8.dp))
                Text("语音播报（TextToSpeech）", style = MaterialTheme.typography.titleMedium)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = viewModel::testBoarding, modifier = Modifier.weight(1f)) {
                        Text("试听登机播报")
                    }
                    OutlinedButton(onClick = viewModel::testLanding, modifier = Modifier.weight(1f)) {
                        Text("试听降落播报")
                    }
                }
            }
        }
    }
}

@Composable
private fun SoundRow(
    sound: AmbientSound,
    isCurrent: Boolean,
    volume: Float,
    onToggle: () -> Unit,
    onVolume: (Float) -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = iconFor(sound.iconKey),
                    contentDescription = null,
                    tint = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.padding(start = 12.dp))
                Text(sound.displayName, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                FilledIconButton(onClick = onToggle) {
                    Icon(
                        imageVector = if (isCurrent) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isCurrent) "暂停" else "播放",
                    )
                }
            }
            Slider(value = volume, onValueChange = onVolume, modifier = Modifier.fillMaxWidth())
        }
    }
}
