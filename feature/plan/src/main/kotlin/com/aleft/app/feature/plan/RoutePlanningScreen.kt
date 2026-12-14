package com.aleft.app.feature.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.util.haversineKm
import com.aleft.app.core.designsystem.components.ALeftTopBar
import com.aleft.app.core.designsystem.components.AirportCode

@Composable
fun RoutePlanningScreen(
    departure: Airport,
    arrival: Airport,
    onNext: (Airport, Airport, Int) -> Unit,
    onBack: () -> Unit,
) {
    val distanceKm = haversineKm(departure.lat, departure.lng, arrival.lat, arrival.lng)
    val estimatedMinutes = (distanceKm / 800.0 * 60.0).toInt()

    var focusMinutes by remember { mutableIntStateOf(45) }
    val presets = listOf(25, 45, 60, 90)

    Column(Modifier.fillMaxSize()) {
        ALeftTopBar(title = "航线规划", onBack = onBack)

        Column(Modifier.padding(16.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        AirportCode(departure.code, fontSize = 28.sp)
                        Text(departure.city, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("───►", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        AirportCode(arrival.code, fontSize = 28.sp)
                        Text(arrival.city, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "航程 %.0f km · 预估飞行 %d 小时 %d 分钟".format(
                    distanceKm, estimatedMinutes / 60, estimatedMinutes % 60,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(20.dp))
            Text("专注时长", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = focusMinutes == preset,
                        onClick = { focusMinutes = preset },
                        label = { Text("$preset 分钟") },
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "地图区域（MapLibre 待接入）",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Box(Modifier.padding(16.dp)) {
            Button(
                onClick = { onNext(departure, arrival, focusMinutes) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("领取登机牌")
            }
        }
    }
}
