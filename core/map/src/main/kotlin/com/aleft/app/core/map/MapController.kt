package com.aleft.app.core.map

import android.content.Context
import android.graphics.BitmapFactory
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.common.util.greatCirclePolyline
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource

/**
 * MapLibre 控制器：封装地图样式、机场标记、航线、飞机图标与镜头操作。
 */
class MapController(private val context: Context) {

    private var map: MapLibreMap? = null
    private var style: Style? = null
    private var currentStyle: MapStyle = MapStyle.LIGHT

    private var airports: List<Airport> = emptyList()
    private var departure: Airport? = null
    private var destination: Airport? = null
    private var aircraftPos: Pair<Double, Double>? = null
    private var aircraftBearing: Double = 0.0
    private var followEnabled: Boolean = true

    fun bind(map: MapLibreMap) {
        this.map = map
        map.uiSettings.isAttributionEnabled = true
        applyStyle()
    }

    fun setTheme(theme: MapStyle) {
        currentStyle = theme
        applyStyle()
    }

    fun setAirports(list: List<Airport>) {
        airports = list
        refreshAirports()
    }

    fun setDeparture(airport: Airport) {
        departure = airport
        refreshRoute()
    }

    fun setDestination(airport: Airport) {
        destination = airport
        refreshRoute()
    }

    fun setAircraft(lat: Double, lng: Double, bearing: Double) {
        aircraftPos = lat to lng
        aircraftBearing = bearing
        refreshAircraft()
    }

    fun setFollow(enabled: Boolean) {
        followEnabled = enabled
    }

    fun zoomIn() = map?.animateCamera(CameraUpdateFactory.zoomIn(), 300)

    fun zoomOut() = map?.animateCamera(CameraUpdateFactory.zoomOut(), 300)

    fun rotateBy(degrees: Double) {
        val m = map ?: return
        val current = m.cameraPosition
        m.animateCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder(current).bearing(current.bearing + degrees).build(),
            ),
            300,
        )
    }

    fun resetNorth() {
        val m = map ?: return
        val current = m.cameraPosition
        m.animateCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder(current).bearing(0.0).build(),
            ),
            300,
        )
    }

    fun focusRoute() {
        val m = map ?: return
        val d = departure ?: return
        val a = destination ?: return
        val bounds = LatLngBounds.Builder()
            .include(LatLng(d.lat, d.lng))
            .include(LatLng(a.lat, a.lng))
            .build()
        m.easeCamera(CameraUpdateFactory.newLatLngBounds(bounds, 120), 800)
    }

    private fun applyStyle() {
        map?.setStyle(Style.Builder().fromJson(currentStyle.styleJson)) { style ->
            this.style = style
            addLayers(style)
            refreshAirports()
            refreshRoute()
            refreshAircraft()
            focusRoute()
        }
    }

    private fun addLayers(s: Style) {
        BitmapFactory.decodeResource(context.resources, R.drawable.ic_aircraft)?.let {
            s.addImage(AIRCRAFT_IMAGE, it)
        }

        s.addSource(GeoJsonSource(AIRPORTS_SOURCE_ID))
        s.addLayer(
            CircleLayer(AIRPORTS_LAYER_ID, AIRPORTS_SOURCE_ID).withProperties(
                PropertyFactory.circleColor("#4C9AFF"),
                PropertyFactory.circleRadius(4f),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(1f),
            ),
        )

        s.addSource(GeoJsonSource(DEPARTURE_SOURCE_ID))
        s.addLayer(
            CircleLayer(DEPARTURE_LAYER_ID, DEPARTURE_SOURCE_ID).withProperties(
                PropertyFactory.circleColor("#38D0C0"),
                PropertyFactory.circleRadius(8f),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(2f),
            ),
        )

        s.addSource(GeoJsonSource(DESTINATION_SOURCE_ID))
        s.addLayer(
            CircleLayer(DESTINATION_LAYER_ID, DESTINATION_SOURCE_ID).withProperties(
                PropertyFactory.circleColor("#FF6B6B"),
                PropertyFactory.circleRadius(8f),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(2f),
            ),
        )

        s.addSource(GeoJsonSource(ROUTE_SOURCE_ID))
        s.addLayer(
            LineLayer(ROUTE_CASING_LAYER_ID, ROUTE_SOURCE_ID).withProperties(
                PropertyFactory.lineColor("#0D1522"),
                PropertyFactory.lineWidth(6f),
            ),
        )
        s.addLayer(
            LineLayer(ROUTE_LAYER_ID, ROUTE_SOURCE_ID).withProperties(
                PropertyFactory.lineColor("#4C9AFF"),
                PropertyFactory.lineWidth(3f),
            ),
        )

        s.addSource(GeoJsonSource(AIRCRAFT_SOURCE_ID))
        s.addLayer(
            SymbolLayer(AIRCRAFT_LAYER_ID, AIRCRAFT_SOURCE_ID).withProperties(
                PropertyFactory.iconImage(AIRCRAFT_IMAGE),
                PropertyFactory.iconSize(1.1f),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconRotate(aircraftBearing.toFloat()),
            ),
        )
    }

    private fun refreshAirports() {
        val s = style ?: return
        val features = airports.map { pointFeature(it.lng, it.lat) }
        s.getSourceAs<GeoJsonSource>(AIRPORTS_SOURCE_ID)?.setGeoJson(featureCollection(features))
    }

    private fun refreshRoute() {
        val s = style ?: return
        val d = departure ?: return
        val a = destination ?: return
        val points = greatCirclePolyline(d.lat, d.lng, a.lat, a.lng, 120)
        s.getSourceAs<GeoJsonSource>(ROUTE_SOURCE_ID)?.setGeoJson(lineFeature(points))
        s.getSourceAs<GeoJsonSource>(DEPARTURE_SOURCE_ID)
            ?.setGeoJson(featureCollection(listOf(pointFeature(d.lng, d.lat))))
        s.getSourceAs<GeoJsonSource>(DESTINATION_SOURCE_ID)
            ?.setGeoJson(featureCollection(listOf(pointFeature(a.lng, a.lat))))
    }

    private fun refreshAircraft() {
        val s = style ?: return
        val pos = aircraftPos ?: return
        s.getSourceAs<GeoJsonSource>(AIRCRAFT_SOURCE_ID)
            ?.setGeoJson(featureCollection(listOf(pointFeature(pos.second, pos.first))))
        s.getLayerAs<SymbolLayer>(AIRCRAFT_LAYER_ID)?.setProperties(
            PropertyFactory.iconImage(AIRCRAFT_IMAGE),
            PropertyFactory.iconSize(1.1f),
            PropertyFactory.iconAllowOverlap(true),
            PropertyFactory.iconRotate(aircraftBearing.toFloat()),
        )
        if (followEnabled) {
            val m = map ?: return
            m.easeCamera(
                CameraUpdateFactory.newLatLngZoom(LatLng(pos.first, pos.second), m.cameraPosition.zoom),
                600,
            )
        }
    }

    private companion object {
        const val AIRCRAFT_IMAGE = "aircraft"
        const val AIRPORTS_SOURCE_ID = "airports-source"
        const val AIRPORTS_LAYER_ID = "airports-layer"
        const val DEPARTURE_SOURCE_ID = "departure-source"
        const val DEPARTURE_LAYER_ID = "departure-layer"
        const val DESTINATION_SOURCE_ID = "destination-source"
        const val DESTINATION_LAYER_ID = "destination-layer"
        const val ROUTE_SOURCE_ID = "route-source"
        const val ROUTE_LAYER_ID = "route-layer"
        const val ROUTE_CASING_LAYER_ID = "route-casing-layer"
        const val AIRCRAFT_SOURCE_ID = "aircraft-source"
        const val AIRCRAFT_LAYER_ID = "aircraft-layer"
    }
}
