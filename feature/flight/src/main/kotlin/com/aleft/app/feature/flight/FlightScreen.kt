package com.aleft.app.feature.flight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.model.FlightState
import com.aleft.app.core.common.util.bearingDeg
import com.aleft.app.core.common.util.greatCirclePoint
import com.aleft.app.core.common.util.haversineKm
import com.aleft.app.core.designsystem.components.ALeftTopBar
import com.aleft.app.core.designsystem.components.AirportCode
import com.aleft.app.core.map.MapController
import com.aleft.app.core.map.MapLibreView
import com.aleft.app.core.map.MapStyle

@Composable
fun FlightScreen(
    departure: Airport,
    arrival: Airport,
    focusMinutes: Int,
    onBack: () -> Unit,
    onFinish: (Long, Boolean) -> Unit,
    viewModel: FlightViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val elapsed by viewModel.elapsedSeconds.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val controller = remember { MapController(context) }
    var mapStyle by remember { mutableStateOf(MapStyle.DARK) }
    var follow by remember { mutableStateOf(true) }

    val airports = viewModel.airports
    val totalSeconds = focusMinutes * 60
    val progress = if (totalSeconds > 0) (elapsed.toDouble() / totalSeconds).coerceIn(0.0, 1.0) else 0.0
    val aircraft = greatCirclePoint(departure.lat, departure.lng, arrival.lat, arrival.lng, progress)
    val bearing = bearingDeg(departure.lat, departure.lng, arrival.lat, arrival.lng)
    val distanceKm = haversineKm(departure.lat, departure.lng, arrival.lat, arrival.lng)

    LaunchedEffect(mapStyle) { controller.setTheme(mapStyle) }
    LaunchedEffect(airports) { controller.setAirports(airports) }
    LaunchedEffect(departure, arrival) {
        controller.setDeparture(departure)
        controller.setDestination(arrival)
    }
    LaunchedEffect(aircraft, bearing, follow) {
        controller.setAircraft(aircraft.first, aircraft.second, bearing)
        controller.setFollow(follow)
    }

    Column(Modifier.fillMaxSize()) {
        ALeftTopBar(title = "飞行中", onBack = onBack)

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AirportCode(departure.code, fontSize = 20.sp)
            Text(" → ", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            AirportCode(arrival.code, fontSize = 20.sp)
            Spacer(Modifier.weight(1f))
            Text(
                text = state.label(),
                style = MaterialTheme.typography.labelLarge,
                color = if (state == FlightState.Paused) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
            )
        }

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            MapLibreView(controller = controller, modifier = Modifier.fillMaxSize())
            Column(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MapControlButton(Icons.Filled.Add, "放大") { controller.zoomIn() }
                MapControlButton(Icons.Filled.Remove, "缩小") { controller.zoomOut() }
                MapControlButton(Icons.Filled.RotateRight, "旋转") { controller.rotateBy(30.0) }
                MapControlButton(Icons.Filled.Navigation, "回正北") { controller.resetNorth() }
                MapControlButton(Icons.Filled.MyLocation, "跟随", active = follow) { follow = !follow }
                MapControlButton(
                    if (mapStyle == MapStyle.DARK) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    "地图主题",
                ) {
                    mapStyle = if (mapStyle == MapStyle.DARK) MapStyle.LIGHT else MapStyle.DARK
                }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = formatDuration(elapsed),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "计划 $focusMinutes 分钟 · 航程 %.0f km".format(distanceKm),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))

            val canControl = state == FlightState.Cruising || state == FlightState.Paused
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                when (state) {
                    FlightState.Cruising -> Button(onClick = viewModel::pause, Modifier.weight(1f)) { Text("暂停") }
                    FlightState.Paused -> Button(onClick = viewModel::resume, Modifier.weight(1f)) { Text("恢复") }
                    else -> {}
                }
                Button(
                    onClick = viewModel::land,
                    enabled = canControl,
                    modifier = Modifier.weight(1f),
                ) { Text("降落") }
            }

            if (state == FlightState.Landing) {
                Spacer(Modifier.height(12.dp))
                Button(onClick = viewModel::complete, Modifier.fillMaxWidth()) { Text("完成降落") }
            }

            if (state == FlightState.Cruising || state == FlightState.Paused) {
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = viewModel::abandon, Modifier.fillMaxWidth()) {
                    Text("放弃本次飞行", color = MaterialTheme.colorScheme.error)
                }
            }

            if (state == FlightState.Completed || state == FlightState.Abandoned) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (state == FlightState.Completed) "✓ 本次飞行已完成" else "本次飞行已放弃",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (state == FlightState.Completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onFinish(elapsed, state == FlightState.Abandoned) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("查看结果")
                }
            }
        }
    }
}

@Composable
private fun MapControlButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    FilledIconButton(onClick = onClick, modifier = Modifier.size(42.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun FlightState.label(): String = when (this) {
    FlightState.Idle -> "待机"
    FlightState.Planning -> "规划中"
    FlightState.Boarding -> "登机中"
    FlightState.Takeoff -> "起飞中"
    FlightState.Cruising -> "巡航中"
    FlightState.Paused -> "已暂停"
    FlightState.Landing -> "降落中"
    FlightState.Completed -> "已完成"
    FlightState.Abandoned -> "已放弃"
}

private fun formatDuration(totalSeconds: Long): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return "%02d:%02d:%02d".format(h, m, s)
}
