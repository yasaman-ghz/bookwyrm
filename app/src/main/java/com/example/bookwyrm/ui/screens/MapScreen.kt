package com.example.bookwyrm.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookwyrm.MainViewModel
import com.example.bookwyrm.R
import com.example.bookwyrm.ui.theme.CharcoalGrey
import com.example.bookwyrm.ui.theme.EspressoBrown
import com.example.bookwyrm.ui.theme.MutedSage
import com.example.bookwyrm.ui.theme.WarmTan
import com.example.bookwyrm.data.entity.Point as DbPoint
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.rememberIconImage
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.plugin.locationcomponent.location
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.input.pointer.pointerInput


private data class CategoryGuideItem(
    val category: String,
    val label: String,
    val iconRes: Int
)
@SuppressLint("DiscouragedApi", "LocalContextResourcesRead")
@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    granted: Boolean,
    userLocation: Point?,
    viewModel: MainViewModel = viewModel()
) {
    val favorites by viewModel.favorites.collectAsState()
    val points by viewModel.points.collectAsState()


    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedPoint by remember { mutableStateOf<DbPoint?>(null) }
    var showRecommendationsSheet by remember { mutableStateOf(false) }

    val guideItems = remember {
        listOf(
            CategoryGuideItem("Library", "Library", R.drawable.baseline_location_on_24_orange),
            CategoryGuideItem(
                "Bookshop/Cafe",
                "Book/Café",
                R.drawable.baseline_location_on_24_brown
            ),
            CategoryGuideItem(
                "Comic Store/LGS",
                "Comic/LGS",
                R.drawable.baseline_location_on_24_green
            ),
            CategoryGuideItem(
                "Mini free Library",
                "Mini Free",
                R.drawable.baseline_location_on_24_grey
            )
        )
    }

    val filteredPoints = remember(points, selectedCategory) {
        selectedCategory?.let { active -> points.filter { it.category == active } } ?: points
    }

    val recommendedSpots = remember(points) {
        points.take(5)
    }

    val relatedSpots = remember(points, selectedPoint) {
        val current = selectedPoint ?: return@remember emptyList()
        val sameCategory = points.filter { it.id != current.id && it.category == current.category }
        val others = points.filter { it.id != current.id && it.category != current.category }
        (sameCategory + others).take(4)
    }

    val viewport = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(-63.5752, 44.6488))
            zoom(11.5)
        }
    }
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, WarmTan.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
        ) {
            MapboxMap(
                modifier = Modifier.fillMaxSize(),
                mapViewportState = viewport
            ) {
                val defaultIcon = rememberIconImage(resourceId = R.drawable.baseline_location_on_24)
                val libraryIcon =
                    rememberIconImage(resourceId = R.drawable.baseline_location_on_24_orange)
                val cafeIcon =
                    rememberIconImage(resourceId = R.drawable.baseline_location_on_24_brown)
                val comicIcon =
                    rememberIconImage(resourceId = R.drawable.baseline_location_on_24_green)
                val littleIcon =
                    rememberIconImage(resourceId = R.drawable.baseline_location_on_24_grey)

                @Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
                MapEffect(granted) { mapView ->
                    if (granted) {
                        mapView.location.updateSettings {
                            enabled = true
                        }
                    }
                }

                filteredPoints.forEach { point ->
                    PointAnnotation(
                        point = Point.fromLngLat(point.longitude, point.latitude)
                    ) {
                        iconImage = when (point.category) {
                            "Library" -> libraryIcon
                            "Bookshop/Cafe" -> cafeIcon
                            "Comic Store/LGS" -> comicIcon
                            "Mini free Library" -> littleIcon
                            else -> defaultIcon
                        }
                        iconSize = 1.2

                        interactionsState.onClicked {
                            selectedPoint = point
                            true
                        }
                    }
                }
            }

            CategorySideGuide(
                items = guideItems,
                selectedCategory = selectedCategory,
                onSelectCategory = { category ->
                    selectedCategory = if (selectedCategory == category) null else category
                    if (selectedPoint != null && selectedPoint?.category != category) {
                        selectedPoint = null
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            )

            // Spot details card when a marker is tapped
            selectedPoint?.let { point ->
                val matchingFavorite = favorites.find { it.title == point.title }
                InfoCard(
                    point = point,
                    isFavorite = matchingFavorite != null,
                    relatedSpots = relatedSpots,
                    onSelectRelated = { nextSpot -> selectedPoint = nextSpot },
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
                        .fillMaxHeight(0.58f)
                )
            }
        }

        // Pullable recommended spots sheet
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .pointerInput(showRecommendationsSheet) {
                    var dragDelta = 0f
                    detectVerticalDragGestures(
                        onDragStart = { dragDelta = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            dragDelta += dragAmount
                        },
                        onDragEnd = {
                            // Dragging up (negative delta) opens; dragging down (positive delta) hides
                            if (dragDelta < -24f) {
                                showRecommendationsSheet = true
                            } else if (dragDelta > 24f) {
                                showRecommendationsSheet = false
                            }
                        }
                    )
                }
                .clickable { showRecommendationsSheet = !showRecommendationsSheet },
            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
            color = CharcoalGrey,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
//                    Box(
//                        modifier = Modifier
//                            .width(36.dp)
//                            .height(4.dp)
//                            .clip(RoundedCornerShape(999.dp))
//                            .background(Color.White.copy(alpha = 0.45f))
//                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "See our recommended spots below!",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                        Icon(
                            imageVector = if (showRecommendationsSheet) {
                                Icons.Default.KeyboardArrowDown
                            } else {
                                Icons.Default.KeyboardArrowUp
                            },
                            contentDescription = if (showRecommendationsSheet) {
                                "Hide recommendations"
                            } else {
                                "Show recommendations"
                            },
                            tint = Color.White
                        )
                    }
                }

                // Expandable recommendations tray
                AnimatedVisibility(
                    visible = showRecommendationsSheet,
                    enter = expandVertically(expandFrom = Alignment.Bottom),
                    exit = shrinkVertically(shrinkTowards = Alignment.Bottom)
                ) {
                    val context = LocalContext.current
                    val configuration = LocalConfiguration.current

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CharcoalGrey)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recommendedSpots, key = { it.id }) { spot ->
                            val spotImageRes = remember(spot.image, configuration) {
                                context.resources.getIdentifier(
                                    spot.image,
                                    "drawable",
                                    context.packageName
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(104.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MutedSage)
                                    .clickable { selectedPoint = spot }
                            ) {
                                if (spotImageRes != 0) {
                                    Image(
                                        painter = painterResource(id = spotImageRes),
                                        contentDescription = spot.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                0.0f to MutedSage.copy(alpha = 0.18f),
                                                0.42f to MutedSage.copy(alpha = 0.72f),
                                                0.65f to MutedSage.copy(alpha = 0.96f),
                                                1.0f to MutedSage
                                            )
                                        )
                                )

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = spot.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = spot.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

        //Moved composables down
        @Composable
        private fun CategorySideGuide(
            items: List<CategoryGuideItem>,
            selectedCategory: String?,
            onSelectCategory: (String) -> Unit,
            modifier: Modifier = Modifier
        ) {
            Surface(
                modifier = modifier.widthIn(max = 132.dp),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFAF9F7).copy(alpha = 0.95f),
                shadowElevation = 4.dp,
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GUIDE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EspressoBrown
                        )
                        if (selectedCategory != null) {
                            Text(
                                text = "All",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = WarmTan,
                                modifier = Modifier.clickable { onSelectCategory(selectedCategory) }
                            )
                        }
                    }

                    items.forEach { item ->
                        val isSelected = selectedCategory == item.category
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) WarmTan.copy(alpha = 0.28f) else Color.Transparent)
                                .clickable { onSelectCategory(item.category) }
                                .padding(horizontal = 4.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(id = item.iconRes),
                                contentDescription = item.label,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = EspressoBrown,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

@SuppressLint("DiscouragedApi", "LocalContextResourcesRead")
@Composable
fun InfoCard(
    point: DbPoint,
    isFavorite: Boolean,
    relatedSpots: List<DbPoint>,
    onSelectRelated: (DbPoint) -> Unit,
    onClose: () -> Unit,
    onAddFavoriteOrRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val uriHandler = LocalUriHandler.current

    val imageResId = remember(point.image, configuration) {
        val id = context.resources.getIdentifier(point.image, "drawable", context.packageName)
        if (id != 0) id else R.drawable.baseline_location_on_24
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFAF9F7),
            contentColor = EspressoBrown
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 52.dp)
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
                        .height(135.dp)
                        .clip(RoundedCornerShape(10.dp))
                )

                Text(
                    text = point.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = EspressoBrown
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MutedSage.copy(alpha = 0.22f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = point.category,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = EspressoBrown
                    )
                }

                Text(
                    text = point.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CharcoalGrey
                )
                Text(
                    text = "Address: ${point.address}, ${point.postalCode}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EspressoBrown
                )
                Text(
                    text = "Hours: ${point.hours}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CharcoalGrey
                )

                point.website?.takeIf { it.isNotBlank() }?.let { rawUrl ->
                    val targetUrl = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
                        rawUrl
                    } else {
                        "https://$rawUrl"
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { uriHandler.openUri(targetUrl) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open website",
                            tint = WarmTan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = rawUrl,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = WarmTan,
                            textDecoration = TextDecoration.Underline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (relatedSpots.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Other places you may be interested in",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = EspressoBrown
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(relatedSpots, key = { it.id }) { suggestion ->
                            Surface(
                                modifier = Modifier
                                    .widthIn(max = 170.dp)
                                    .clickable { onSelectRelated(suggestion) },
                                shape = RoundedCornerShape(8.dp),
                                color = MutedSage.copy(alpha = 0.2f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = suggestion.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = EspressoBrown,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = suggestion.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CharcoalGrey,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopEnd)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onAddFavoriteOrRemove) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (isFavorite) WarmTan else CharcoalGrey
                    )
                }

                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = EspressoBrown
                    )
                }
            }
        }
    }
}