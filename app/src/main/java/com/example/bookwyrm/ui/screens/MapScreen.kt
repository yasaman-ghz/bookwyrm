package com.example.bookwyrm.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.CoordinateBounds
import com.mapbox.maps.toCameraOptions
import kotlinx.coroutines.awaitCancellation
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.Marker
import com.mapbox.maps.plugin.locationcomponent.location
import com.example.bookwyrm.data.entity.Point as PointEntity
import com.mapbox.geojson.Point as MapboxPoint

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    granted: Boolean,
    userLocation: Point?,  // can be null
    points: List<PointEntity>   // pass in from the ViewModel

) {
    val viewport = rememberMapViewportState()
    var visibleIds by remember { mutableStateOf(emptySet<Int>()) }

    LaunchedEffect(userLocation) {
        userLocation?.let { point ->
            viewport.flyTo(
                cameraOptions = CameraOptions.Builder()
                    .center(point)
                    .zoom(12.0)  // city-wide zoom
                    .pitch(50.0) // tilted perspective angle
                    .build()
            )
        }
    }

    MapboxMap(
        modifier = modifier.fillMaxSize(),
        mapViewportState = viewport,
    ) {
        MapEffect(granted) { mapView ->
            if (granted) {
                mapView.location.updateSettings { enabled = true }
            }
        }

        // Track which points are on screen. The set only changes when a marker
        // enters or leaves the view, so panning doesn't recompose every frame.
        // Keyed on points: they load from the database after the map opens.
        MapEffect(points) { mapView ->
            val map = mapView.mapboxMap
            fun update() {
                val bounds = map.coordinateBoundsForCamera(map.cameraState.toCameraOptions())
                val newIds = visibleIds(points, bounds)
                if (newIds != visibleIds) visibleIds = newIds
            }
            update()
            val subscription = map.subscribeCameraChanged { update() }
            try {
                awaitCancellation()
            } finally {
                subscription.cancel()
            }
        }

        points.filter { it.id in visibleIds }.forEach { place ->
            key(place.id) {
                Marker(
                    point = MapboxPoint.fromLngLat(place.longitude, place.latitude),
                    text = place.title
                )
            }
        }
    }
}

/** Fraction of the visible span added on each side, so markers appear just before they scroll in. */
private const val MARGIN = 0.15

private fun visibleIds(points: List<PointEntity>, bounds: CoordinateBounds): Set<Int> {
    val south = bounds.southwest.latitude()
    val north = bounds.northeast.latitude()
    val west = bounds.southwest.longitude()
    val east = bounds.northeast.longitude()
    val latPad = (north - south) * MARGIN
    val lngPad = (east - west) * MARGIN
    return points.filter {
        it.latitude in (south - latPad)..(north + latPad) &&
            it.longitude in (west - lngPad)..(east + lngPad)
    }.mapTo(HashSet()) { it.id }
}
