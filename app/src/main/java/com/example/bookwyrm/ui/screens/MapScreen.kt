package com.example.bookwyrm.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookwyrm.MainViewModel
import com.example.bookwyrm.R
import com.example.bookwyrm.data.entity.Point as DbPoint
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.rememberIconImage

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    granted: Boolean,
    userLocation: Point?,
    viewModel: MainViewModel = viewModel()
) {
    val favorites by viewModel.favorites.collectAsState()
    val points by viewModel.points.collectAsState()
    val viewport = rememberMapViewportState {
        // Default camera centered on Halifax in case userLocation is null
        setCameraOptions {
            center(Point.fromLngLat(-63.5752, 44.6488))
            zoom(11.5)
        }
    }

    // Store the clicked DbPoint (null = hide InfoCard, non-null = show InfoCard)
    var selectedPoint by remember { mutableStateOf<DbPoint?>(null) }

    LaunchedEffect(userLocation) {
        userLocation?.let { point ->
            viewport.flyTo(
                cameraOptions = CameraOptions.Builder()
                    .center(point)
                    .zoom(12.0)
                    .pitch(50.0)
                    .build()
            )
        }
    }

    // Wrap MapboxMap and InfoCard in a Box so InfoCard floats on top at the bottom
    Box(modifier = modifier.fillMaxSize()) {
        MapboxMap(
            modifier = Modifier.fillMaxSize(),
            mapViewportState = viewport
        ) {
            val markerIcon = rememberIconImage(resourceId = R.drawable.baseline_location_on_24)
            val libraryIcon = rememberIconImage(resourceId = R.drawable.baseline_location_on_24_orange)
            val cafeIcon = rememberIconImage(resourceId = R.drawable.baseline_location_on_24_brown)
            val comicIcon = rememberIconImage(resourceId = R.drawable.baseline_location_on_24_green)
            val littleIcon = rememberIconImage(resourceId = R.drawable.baseline_location_on_24_grey)

            points.forEach { point ->
                PointAnnotation(
                    point = Point.fromLngLat(point.longitude, point.latitude)
                ) {
                    iconImage = when (point.category) {
                        "Library" -> libraryIcon
                        "Bookshop/Cafe" -> cafeIcon
                        "Comic Store/LGS" -> comicIcon
                        "Mini free Library" -> littleIcon
                        else -> markerIcon
                    }
                    iconSize = 1.2

                    interactionsState.onClicked {
                        selectedPoint = point // Open InfoCard with this specific point's data
                        true
                    }
                }
            }
        }

        // Render InfoCard OUTSIDE MapboxMap and OUTSIDE points.forEach
        selectedPoint?.let { point ->
            val matchingFavorite = favorites.find { it.title == point.title }
            val isAlreadySaved = matchingFavorite != null

            InfoCard(
                point = point,
                isFavorite = isAlreadySaved,
                onClose = { selectedPoint = null },
                onAddFavoriteOrRemove = {
                    if (matchingFavorite == null) {
                        viewModel.addFavorite(point)
                    } else {
                        viewModel.deleteFavorite(matchingFavorite)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.5f)
            )
        }
    }
}

@SuppressLint("DiscouragedApi")
@Composable
fun InfoCard(
    point: DbPoint,
    isFavorite: Boolean,
    onClose: () -> Unit,
    onAddFavoriteOrRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageResId = remember(point.image) {
        val id = context.resources.getIdentifier(point.image, "drawable", context.packageName)
        if (id != 0) id else R.drawable.baseline_location_on_24
    }

    Card(
        modifier = modifier, // Apply the passed modifier (align + height) to the Card!
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
            contentColor = Color.Black
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            // Scrollable details column
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 56.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = point.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(8.dp))
                )

                Text(
                    text = point.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = point.category,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = point.description,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Address: ${point.address}, ${point.postalCode}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Hours: ${point.hours}",
                    style = MaterialTheme.typography.bodySmall
                )
                point.website?.let { url ->
                    Text(
                        text = "Website: $url",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Fixed top row with Heart (Add to Favorites) & Close ("X") buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopEnd)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onAddFavoriteOrRemove) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Add to favorites",
                        tint = if (isFavorite) Color.Red else Color.Gray
                    )
                }

                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close"
                    )
                }
            }
        }
    }
}
