package com.aleft.app.feature.flight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import com.aleft.app.core.common.flight.FlightPhase
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.util.bearingDeg
import com.aleft.app.core.common.util.greatCirclePoint
import com.aleft.app.core.designsystem.components.ALeftTopBar
import com.aleft.app.core.designsystem.components.AirportCode
import com.aleft.app.core.map.MapController
import com.aleft.app.core.map.MapLibreView
import com.aleft.app.core.map.MapStyle
import kotlinx.coroutines.delay

@Composable
fun FlightScreen(
    departure: Airport,
    arrival: Airport,
    focusMinutes: Int,
    flightNumber: String,
    recordNumber: String,
    onBack: () -> Unit,
    onFinish: (Long, Boolean) -> Unit,
    viewModel: FlightViewModel = hiltViewModel(),
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.ensureStarted(departure, arrival, focusMinutes, flightNumber, recordNumber)
    }

    val phase = session?.phase ?: FlightPhase.IDLE
    val elapsed = session?.elapsedMillis(now) ?: 0L
    val remaining = session?.remainingMillis(now) ?: 0L
    val progress = session?.progress(now) ?: 0.0
    val flownKm = session?.flownDistanceKm(now) ?: 0.0
    val remainingKm = session?.remainingDistanceKm(now) ?: 0.0

    val context = LocalContext.current
    val controller = remember { MapController(context) }
    var mapStyle by remember { mutableStateOf(MapStyle.LIGHT) }
    var follow by remember { mutableStateOf(true) }

    val aircraft = greatCirclePoint(departure.lat, departure.lng, arrival.lat, arrival.lng, progress)
    val bearing = bearingDeg(departure.lat, departure.lng, arrival.lat, arrival.lng)

    LaunchedEffect(mapStyle) { controller.setTheme(mapStyle) }
    LaunchedEffect(departure, arrival) {
        controller.setDeparture(departure)
        controller.setDestination(arrival)
    }
    LaunchedEffect(aircraft, bearing, follow) {
        controller.setAircraft(aircraft.first, aircraft.second, bearing)
        controller.setFollow(follow)
    }
    // 起飞后自动进入飞行
    LaunchedEffect(phase) {
        if (phase == FlightPhase.TAKEOFF) {
            delay(2_000)
            viewModel.fly()
        }
    }

    Column(Modifier.fillMaxSize()) {
        ALeftTopBar(title = "飞行", onBack = onBack)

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
                text = phase.label(),
                style = MaterialTheme.typography.labelLarge,
                color = when (phase) {
                    FlightPhase.PAUSED -> MaterialTheme.colorScheme.tertiary
                    FlightPhase.CANCELLED -> MaterialTheme.colorScheme.error
                    FlightPhase.COMPLETED, FlightPhase.FLYING -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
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
                ) { mapStyle = if (mapStyle == MapStyle.DARK) MapStyle.LIGHT else MapStyle.DARK }
            }

            if (phase == FlightPhase.TAKEOFF) {
                PhaseOverlay("正在起飞…")
            }
            if (phase == FlightPhase.LANDING) {
                PhaseOverlay("正在降落…")
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = formatMillis(elapsed),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "已飞 ${formatMillis(elapsed)} · 剩余 ${formatMillis(remaining)} · 进度 ${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "已飞 %.0f km · 剩余 %.0f km".format(flownKm, remainingKm),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))

            when (phase) {
                FlightPhase.IDLE -> {
                    Text("准备中…", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                FlightPhase.BOARDING -> {
                    Button(onClick = viewModel::takeoff, modifier = Modifier.fillMaxWidth()) { Text("开始起飞") }
                }
                FlightPhase.TAKEOFF -> {
                    Text("起飞中，请稍候…", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                FlightPhase.FLYING, FlightPhase.PAUSED -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (phase) {
                            FlightPhase.FLYING -> Button(onClick = viewModel::pause, Modifier.weight(1f)) { Text("暂停") }
                            FlightPhase.PAUSED -> Button(onClick = viewModel::resume, Modifier.weight(1f)) { Text("恢复") }
                            else -> {}
                        }
                        Button(onClick = viewModel::land, modifier = Modifier.weight(1f)) { Text("降落") }
                    }
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = viewModel::cancel, Modifier.fillMaxWidth()) {
                        Text("取消飞行", color = MaterialTheme.colorScheme.error)
                    }
                }
                FlightPhase.LANDING -> {
                    Button(onClick = viewModel::complete, modifier = Modifier.fillMaxWidth()) { Text("完成降落") }
                }
                FlightPhase.COMPLETED, FlightPhase.CANCELLED -> {
                    Text(
                        text = if (phase == FlightPhase.COMPLETED) "✓ 本次飞行已完成" else "本次飞行已取消",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (phase == FlightPhase.COMPLETED) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onFinish(elapsed, phase == FlightPhase.CANCELLED) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("查看结果") }
                }
            }
        }
    }
}

@Composable
private fun BoxScope.PhaseOverlay(text: String) {
    Card(
        Modifier
            .align(Alignment.Center)
            .padding(24.dp),
    ) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(text, style = MaterialTheme.typography.bodyLarge)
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

private fun FlightPhase.label(): String = when (this) {
    FlightPhase.IDLE -> "待机"
    FlightPhase.BOARDING -> "登机中"
    FlightPhase.TAKEOFF -> "起飞中"
    FlightPhase.FLYING -> "飞行中"
    FlightPhase.PAUSED -> "已暂停"
    FlightPhase.LANDING -> "降落中"
    FlightPhase.COMPLETED -> "已完成"
    FlightPhase.CANCELLED -> "已取消"
}

private fun formatMillis(ms: Long): String {
    val total = ms / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
