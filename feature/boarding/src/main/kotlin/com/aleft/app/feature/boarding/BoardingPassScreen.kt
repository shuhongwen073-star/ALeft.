package com.aleft.app.feature.boarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.util.haversineKm
import com.aleft.app.core.designsystem.components.ALeftTopBar
import com.aleft.app.core.designsystem.components.AirportCode
import kotlin.random.Random

@Composable
fun BoardingPassScreen(
    departure: Airport,
    arrival: Airport,
    focusMinutes: Int,
    onBoard: (Airport, Airport, Int) -> Unit,
    onBack: () -> Unit,
) {
    val flightNo = remember { "AL%04d".format(Random.nextInt(1000, 9999)) }
    val gate = remember { "${('A' + Random.nextInt(0, 8))}${Random.nextInt(1, 30)}" }
    val seat = remember { "${Random.nextInt(1, 40)}${('A' + Random.nextInt(0, 6))}" }
    val distanceKm = haversineKm(departure.lat, departure.lng, arrival.lat, arrival.lng)
    val date = java.time.LocalDate.now().toString()

    Column(Modifier.fillMaxSize()) {
        ALeftTopBar(title = "登机牌", onBack = onBack)

        Column(Modifier.padding(16.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ALeft.",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "BOARDING PASS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            AirportCode(departure.code, fontSize = 32.sp)
                            Text(departure.city, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("─►", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            AirportCode(arrival.code, fontSize = 32.sp)
                            Text(arrival.city, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth()) {
                        BoardingField("航班", flightNo, Modifier.weight(1f))
                        BoardingField("日期", date, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth()) {
                        BoardingField("登机口", gate, Modifier.weight(1f))
                        BoardingField("座位", seat, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth()) {
                        BoardingField("专注时长", "${focusMinutes} 分钟", Modifier.weight(1f))
                        BoardingField("航程", "%.0f km".format(distanceKm), Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "QR",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.size(80.dp).padding(20.dp),
                        )
                        Spacer(Modifier.padding(start = 8.dp))
                        Column {
                            Text("二维码（演示占位）", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("正式版生成可识别登机码", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(onClick = { onBoard(departure, arrival, focusMinutes) }, modifier = Modifier.fillMaxWidth()) {
                Text("开始登机 ✈")
            }
        }
    }
}

@Composable
private fun BoardingField(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace),
        )
    }
}
