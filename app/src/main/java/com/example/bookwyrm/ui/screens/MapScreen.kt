package com.example.bookwyrm.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookwyrm.MainViewModel
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.example.bookwyrm.R
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.rememberIconImage
import com.mapbox.maps.extension.style.expressions.dsl.generated.switchCase


@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    granted: Boolean,
    userLocation: Point?,  // can be null
    viewModel: MainViewModel = viewModel()
) {

    val points by viewModel.points.collectAsState()
    val viewport = rememberMapViewportState()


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
        modifier = Modifier.fillMaxSize(),
        mapViewportState = viewport
    ) {
        //should place rememberIconImage INSIDE MapboxMap
        val markerIcon = rememberIconImage(
            resourceId = R.drawable.baseline_location_on_24
        )
        val libraryIcon = rememberIconImage(
            resourceId = R.drawable.baseline_location_on_24_orange
        )

        val cafeIcon = rememberIconImage(
            resourceId = R.drawable.baseline_location_on_24_brown
        )

        val comicIcon = rememberIconImage(
            resourceId = R.drawable.baseline_location_on_24_green
        )

        val littleIcon = rememberIconImage(
            resourceId = R.drawable.baseline_location_on_24_grey
        )

        //now loop through your points INSIDE MapboxMap
        points.forEach { point ->
            PointAnnotation(
                point = Point.fromLngLat(point.longitude, point.latitude)
            ) {
                if (point.category == "Library") {
                    iconImage = libraryIcon
                } else if (point.category == "Bookshop/Cafe") {
                    iconImage = cafeIcon
                } else if (point.category == "Comic Store/LGS") {
                    iconImage = comicIcon
                } else if (point.category == "Mini free Library") {
                    iconImage = littleIcon
                } else {
                    iconImage = markerIcon
                }
                iconSize = 1.2

                interactionsState.onClicked {
                    viewModel.addFavorite(point)
                    true // return true to consume the click event
                }

            }
        }
    }

}
