package com.example.bookwyrm

import android.annotation.SuppressLint
import android.app.Application
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookwyrm.data.AppDatabase
import com.example.bookwyrm.data.entity.Favorite
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.example.bookwyrm.data.entity.Point as DbPoint
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.mapbox.geojson.Point
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val pointDao = AppDatabase.getDatabase(application).pointDao()
    private val favoriteDao = AppDatabase.getDatabase(application).favoriteDao()

    val points: StateFlow<List<DbPoint>> = pointDao.getAllPoints()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    //list of all favorites for FavoritesScreen
    val favorites: StateFlow<List<Favorite>> = favoriteDao.getAllFavorites()  // can be used in mapScreen using this line of code: val isAlreadySaved by viewModel.isFavorite(place.title).collectAsState(initial = false)

        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // check if a specific point is already in favorites (this is for the add-favorite button to get deactivated, and can show a message saying this is already a favorite)
    fun isFavorite(title: String): Flow<Boolean> {
        return favoriteDao.isFavorite(title)
    }

    // add a point to favorites (note can be null)
    fun addFavorite(point: DbPoint, note: String? = null) {
        viewModelScope.launch {
            val alreadySaved = favoriteDao.isFavorite(point.title).first()
            if (alreadySaved) return@launch

            favoriteDao.addFavorite(
                Favorite(
                    title = point.title,
                    category = point.category,
                    address = point.address,
                    image = point.image,
                    note = note?.takeIf { it.isNotBlank() }
                )
            )
        }
    }

    //delete a favorite
    fun deleteFavorite(favorite: Favorite) {
        viewModelScope.launch {
            favoriteDao.deleteFavorite(favorite)
        }
    }

    // update the user's personal note on an existing favorite
    fun updateFavoriteNote(id: Int, note: String?) {
        viewModelScope.launch {
            favoriteDao.updateNote(id, note?.takeIf { it.isNotBlank() })
        }
    }

    private val hasLocationPermission = MutableStateFlow(false)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val userLocation: StateFlow<Point?> = hasLocationPermission
        .flatMapLatest { granted ->
            if (granted) observeLocationUpdates() else flowOf(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // this is called from Navigation once permission is granted
    fun startLocationUpdates() {
        hasLocationPermission.value = true
    }

    @SuppressLint("MissingPermission")
    private fun observeLocationUpdates(): Flow<Point?> = callbackFlow {
        val client = LocationServices.getFusedLocationProviderClient(getApplication<Application>())

        //request an update every 3 seconds (or when moving at least 5 meters)
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
            .setMinUpdateDistanceMeters(5f)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    trySend(Point.fromLngLat(location.longitude, location.latitude))
                }
            }
        }
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())

        //automatically stop GPS tracking when no UI is observing (saves battery)
        awaitClose {
            client.removeLocationUpdates(callback)
        }
    }
}
