
package com.example.bookwyrm

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookwyrm.ui.theme.EspressoBrown
import com.example.bookwyrm.ui.theme.WarmTan
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookwyrm.ui.screens.FavoritesScreen
import com.example.bookwyrm.ui.screens.MapScreen
import com.example.bookwyrm.ui.theme.CharcoalGrey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navigation(mainViewModel: MainViewModel = viewModel()) {

    val userLocation by mainViewModel.userLocation.collectAsState()

    var granted by remember { mutableStateOf(false) }

    // Request location permissions
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) {
            mainViewModel.startLocationUpdates()
        }
    }

    LaunchedEffect(Unit) {
        launcher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }


    // Tracks which screen is currently displayed
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    when (selectedTab) {
                        0 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = "HELLO, BOOKWYRMS!",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.1.sp,
                                    color = EspressoBrown.copy(alpha = 0.75f)
                                )
                                Text(
                                    text = "Browse book spots",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = EspressoBrown
                                )
                            }
                        }

                        1 -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "YOUR COLLECTION",
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 1.1.sp,
                                        color = EspressoBrown.copy(alpha = 0.75f)
                                    )
                                    Text(
                                        text = "Saved book spots",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = EspressoBrown
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WarmTan
                )
            )
        },

        // Bottom navigation bar with the Map/Location + Favorites icon
        bottomBar = {
            NavigationBar(
                containerColor = WarmTan
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = "Map"
                        )
                    },
                    label = {
                        Text(
                            text = "Map",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EspressoBrown,
                        selectedTextColor = EspressoBrown,
                        indicatorColor = Color.White,
                        unselectedIconColor = CharcoalGrey,
                        unselectedTextColor = CharcoalGrey
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Favorites"
                        )
                    },
                    label = {
                        Text(
                            text = "Favorites",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EspressoBrown,
                        selectedTextColor = EspressoBrown,
                        indicatorColor = Color.White,
                        unselectedIconColor = CharcoalGrey,
                        unselectedTextColor = CharcoalGrey
                    )
                )
            }
        },

        // Background color of the main screen
        containerColor = Color(0xFFF5F5F5)

    ) { innerPadding ->

        // Area between the navigation bars
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                1 -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    FavoritesScreen(
                        viewModel = mainViewModel
                    )
                }

                else -> MapScreen(
                    modifier = Modifier.fillMaxSize(),
                    granted = granted,
                    userLocation = userLocation,
                    viewModel = mainViewModel
                )
            }
        }
    }
}