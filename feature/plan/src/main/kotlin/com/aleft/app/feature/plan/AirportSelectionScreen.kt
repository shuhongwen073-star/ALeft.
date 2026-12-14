package com.aleft.app.feature.plan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.designsystem.components.ALeftTopBar
import com.aleft.app.core.designsystem.components.AirportCode

@Composable
fun AirportSelectionScreen(
    onNext: (Airport, Airport) -> Unit,
    onBack: () -> Unit,
    viewModel: AirportSelectionViewModel = hiltViewModel(),
) {
    val departure by viewModel.departure.collectAsStateWithLifecycle()
    val arrival by viewModel.arrival.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val activeField by viewModel.activeField.collectAsStateWithLifecycle()
    val airports by viewModel.airports.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        ALeftTopBar(title = "选择航线", onBack = onBack)

        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AirportFieldCard(
                    label = "出发",
                    airport = departure,
                    active = activeField == 0,
                    onClick = { viewModel.selectField(0) },
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = viewModel::swap) {
                    Icon(Icons.Filled.SwapVert, contentDescription = "交换")
                }
                AirportFieldCard(
                    label = "到达",
                    airport = arrival,
                    active = activeField == 1,
                    onClick = { viewModel.selectField(1) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("搜索机场 / 城市 / IATA 代码") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
        }

        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(airports, key = { it.code }) { airport ->
                AirportRow(airport = airport, onClick = { viewModel.selectAirport(airport) })
            }
        }

        Box(Modifier.padding(16.dp)) {
            Button(
                onClick = {
                    val d = departure
                    val a = arrival
                    if (d != null && a != null) onNext(d, a)
                },
                enabled = departure != null && arrival != null && departure?.code != arrival?.code,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("下一步")
            }
        }
    }
}

@Composable
private fun AirportFieldCard(
    label: String,
    airport: Airport?,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            if (airport == null) {
                Text(
                    text = "请选择",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                AirportCode(airport.code, fontSize = 22.sp)
                Text(
                    text = airport.city,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AirportRow(
    airport: Airport,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AirportCode(airport.code, fontSize = 24.sp)
            Spacer(Modifier.padding(start = 12.dp))
            Column(Modifier.weight(1f)) {
                Text(airport.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${airport.city} · ${airport.country}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (airport.isFavorite) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = "已收藏",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}
