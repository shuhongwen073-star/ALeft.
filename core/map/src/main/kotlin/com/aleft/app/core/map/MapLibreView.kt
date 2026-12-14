package com.aleft.app.core.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView

/**
 * 将 MapLibre MapView 嵌入 Compose（含生命周期管理）。
 */
@Composable
fun MapLibreView(
    controller: MapController,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mapView = remember {
        // 初始化 MapLibre（无 API Key，使用内嵌 CARTO 样式；幂等）
        MapLibre.getInstance(context)
        MapView(context).apply {
            getMapAsync { map -> controller.bind(map) }
        }
    }

    DisposableEffect(Unit) {
        mapView.onStart()
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    AndroidView(factory = { mapView }, modifier = modifier)
}
