package com.aleft.app.feature.boarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.util.haversineKm
import com.aleft.app.core.designsystem.components.ALeftTopBar
import com.aleft.app.core.designsystem.components.AirportCode

@Composable
fun LandingResultScreen(
    departure: Airport,
    arrival: Airport,
    focusMinutes: Int,
    elapsedSeconds: Long,
    abandoned: Boolean,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onBack: () -> Unit,
) {
    val distanceKm = haversineKm(departure.lat, departure.lng, arrival.lat, arrival.lng)
    val actualMinutes = (elapsedSeconds / 60).toInt()

    Column(Modifier.fillMaxSize()) {
        ALeftTopBar(title = if (abandoned) "飞行已放弃" else "飞行完成", onBack = onBack)

        Column(Modifier.padding(16.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (abandoned) "本次飞行已放弃" else "✓ 已抵达 ${arrival.city}",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (abandoned) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            AirportCode(departure.code, fontSize = 26.sp)
                            Text(departure.city, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("─►", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            AirportCode(arrival.code, fontSize = 26.sp)
                            Text(arrival.city, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    ResultField("计划时长", "$focusMinutes 分钟")
                    Spacer(Modifier.height(8.dp))
                    ResultField("实际专注", "$actualMinutes 分钟")
                    Spacer(Modifier.height(8.dp))
                    ResultField("航程", "%.0f km".format(distanceKm))
                }
            }

            Spacer(Modifier.height(12.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("本次收获（演示数据）", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text("新解锁机场 1 · 成就 2 · 里程已计入统计", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
                Text("返回首页")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onHistory, modifier = Modifier.fillMaxWidth()) {
                Text("查看飞行记录")
            }
        }
    }
}

@Composable
private fun ResultField(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
