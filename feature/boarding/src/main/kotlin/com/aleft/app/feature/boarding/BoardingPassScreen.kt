package com.aleft.app.feature.boarding

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleft.app.core.common.boarding.BoardingPassFactory
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.model.BoardingPass
import com.aleft.app.core.common.model.BoardingPassTheme
import com.aleft.app.core.designsystem.components.ALeftTopBar
import com.aleft.app.core.designsystem.components.AirportCode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BoardingPassScreen(
    departure: Airport,
    arrival: Airport,
    focusMinutes: Int,
    onBoard: (Airport, Airport, Int, String, String) -> Unit,
    onBack: () -> Unit,
    viewModel: BoardingPassViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 登机牌信息全部来自真实用户选择（起降机场 + 专注时长 + 当前时间）
    val pass = remember(departure, arrival, focusMinutes) {
        BoardingPassFactory.create(departure, arrival, focusMinutes)
    }
    var theme by remember { mutableStateOf(BoardingPassTheme.STANDARD) }
    var checkedIn by remember { mutableStateOf(false) }

    // 值机动画
    LaunchedEffect(Unit) {
        delay(1200)
        checkedIn = true
    }
    LaunchedEffect(saved) {
        if (saved) snackbarHostState.showSnackbar("登机牌已保存")
    }

    Column(Modifier.fillMaxSize()) {
        ALeftTopBar(title = "登机牌", onBack = onBack)
        SnackbarHost(snackbarHostState, Modifier.padding(horizontal = 16.dp))

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AnimatedVisibility(visible = !checkedIn, exit = fadeOut()) {
                CheckInLoading()
            }
            AnimatedVisibility(
                visible = checkedIn,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ThemeSelector(theme) { theme = it }
                    Spacer(Modifier.height(12.dp))
                    BoardingPassCard(pass.copy(theme = theme))
                }
            }
        }

        Column(Modifier.padding(16.dp)) {
            Button(
                onClick = { onBoard(departure, arrival, focusMinutes, pass.flightNumber, pass.recordNumber) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("开始登机 ✈")
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { viewModel.save(pass.copy(theme = theme)) },
                    enabled = !saved,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (saved) "已保存 ✓" else "保存")
                }
                OutlinedButton(
                    onClick = { shareBoardingPass(context, pass.copy(theme = theme)) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("分享")
                }
            }
        }
    }
}

@Composable
private fun CheckInLoading() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "正在为您值机…",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ThemeSelector(selected: BoardingPassTheme, onSelect: (BoardingPassTheme) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BoardingPassTheme.entries.forEach { t ->
            FilterChip(
                selected = selected == t,
                onClick = { onSelect(t) },
                label = { Text(t.displayName) },
            )
        }
    }
}

@Composable
private fun BoardingPassCard(pass: BoardingPass) {
    val palette = pass.theme.palette()
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(palette.top, palette.bottom))),
    ) {
        Column(Modifier.padding(20.dp)) {
            // 头部
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "ALeft.",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.accent,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "BOARDING PASS",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onCard.copy(alpha = 0.7f),
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = pass.flightNumber,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.onCard,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = pass.departure.code,
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.onCard,
                    )
                    Text(pass.departure.city, style = MaterialTheme.typography.bodySmall, color = palette.onCard.copy(alpha = 0.8f))
                    Text("登机 " + pass.boardingTime, style = MaterialTheme.typography.labelSmall, color = palette.accent)
                }
                Text("──►", color = palette.accent, style = MaterialTheme.typography.titleLarge)
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = pass.arrival.code,
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.onCard,
                    )
                    Text(pass.arrival.city, style = MaterialTheme.typography.bodySmall, color = palette.onCard.copy(alpha = 0.8f))
                    Text("预计抵达 " + pass.estimatedArrival, style = MaterialTheme.typography.labelSmall, color = palette.accent)
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = palette.onCard.copy(alpha = 0.25f))

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    BoardingField("日期", pass.date, palette)
                    Spacer(Modifier.height(8.dp))
                    BoardingField("登机口", pass.gate, palette)
                    Spacer(Modifier.height(8.dp))
                    BoardingField("座位", pass.seat, palette)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    BoardingField("专注时长", "${pass.focusMinutes} 分钟", palette)
                    Spacer(Modifier.height(8.dp))
                    BoardingField("航程", "%.0f km".format(pass.distanceKm), palette)
                    Spacer(Modifier.height(8.dp))
                    BoardingField("记录编号", pass.recordNumber, palette)
                }
                Spacer(Modifier.width(16.dp))
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, palette.onCard.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("QR", color = palette.onCard, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun BoardingField(label: String, value: String, palette: ThemePalette) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.onCard.copy(alpha = 0.6f))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace), color = palette.onCard)
    }
}

private fun shareBoardingPass(context: Context, pass: BoardingPass) {
    val text = buildString {
        appendLine("ALeft. 登机牌")
        appendLine("航班 ${pass.flightNumber} · 记录 ${pass.recordNumber}")
        appendLine("${pass.departure.code} ${pass.departure.city} → ${pass.arrival.code} ${pass.arrival.city}")
        appendLine("日期 ${pass.date} · 登机 ${pass.boardingTime} · 预计抵达 ${pass.estimatedArrival}")
        appendLine("专注 ${pass.focusMinutes} 分钟 · 航程 %.0f km".format(pass.distanceKm))
        appendLine("登机口 ${pass.gate} · 座位 ${pass.seat}")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "ALeft. 登机牌")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "分享登机牌"))
}

private data class ThemePalette(val top: Color, val bottom: Color, val accent: Color, val onCard: Color)

private fun BoardingPassTheme.palette(): ThemePalette = when (this) {
    BoardingPassTheme.STANDARD -> ThemePalette(Color(0xFF0D1B2E), Color(0xFF1B3A6B), Color(0xFF4C9AFF), Color.White)
    BoardingPassTheme.AURORA -> ThemePalette(Color(0xFF1A2B4A), Color(0xFF2C6E8F), Color(0xFF38D0C0), Color.White)
    BoardingPassTheme.GOLD -> ThemePalette(Color(0xFF3A2A10), Color(0xFF6B4A1B), Color(0xFFFFB44D), Color.White)
}
