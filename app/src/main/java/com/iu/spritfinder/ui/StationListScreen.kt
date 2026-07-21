package com.iu.spritfinder.ui

import android.location.Location
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iu.spritfinder.favorites.FavoriteManager
import com.iu.spritfinder.location.LocationHelper
import com.iu.spritfinder.model.Station
import com.iu.spritfinder.repository.StationRepository
import com.iu.spritfinder.ui.theme.StarYellow
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun StationListScreen(
    hasLocationPermission: Boolean,
    onRequestPermission: () -> Unit,
    onStationClick: (Station) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { StationRepository() }
    val locationHelper = remember { LocationHelper(context) }
    val favoriteManager = remember { FavoriteManager(context) }
    val scope = rememberCoroutineScope()

    var stations by remember { mutableStateOf<List<Station>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var favoriteVersion by remember { mutableStateOf(0) } // erzwingt Recompose nach Favoriten-Klick

    fun loadStations() {
        if (!hasLocationPermission) {
            onRequestPermission()
            return
        }
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                val location: Location? = locationHelper.getCurrentLocation()
                if (location == null) {
                    errorMessage = "Aktuelle Position konnte nicht ermittelt werden."
                } else {
                    stations = repository.getNearbyStations(location.latitude, location.longitude)
                }
            } catch (e: Exception) {
                errorMessage = "Fehler beim Laden: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) loadStations()
    }

    val filteredStations = remember(stations, searchQuery) {
        if (searchQuery.isBlank()) stations
        else stations.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Search") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = { loadStations() }) {
                        Icon(Icons.Default.Settings, contentDescription = "Aktualisieren")
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
                errorMessage != null -> {
                    Column(
                        Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(errorMessage ?: "", textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { loadStations() }) { Text("Erneut versuchen") }
                    }
                }
                filteredStations.isEmpty() -> {
                    Text(
                        "Keine Tankstellen gefunden.",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        items(filteredStations, key = { it.id }) { station ->
                            key(favoriteVersion) {
                                StationRow(
                                    station = station,
                                    isFavorite = favoriteManager.isFavorite(station.id),
                                    onFavoriteClick = {
                                        if (favoriteManager.isFavorite(station.id)) {
                                            favoriteManager.clearFavorite()
                                        } else {
                                            favoriteManager.setFavorite(station.id, station.name)
                                            station.diesel?.let { favoriteManager.setLastKnownPrice(it) }
                                        }
                                        favoriteVersion++
                                    },
                                    onClick = { onStationClick(station) }
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StationRow(
    station: Station,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = station.name,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        station.dist?.let { dist ->
            Text(
                text = "${formatDistance(dist)}km",
                color = Color.Gray,
                modifier = Modifier.padding(end = 8.dp)
            )
        }
        IconButton(onClick = onFavoriteClick) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription = "Favorit",
                tint = if (isFavorite) StarYellow else Color.LightGray
            )
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
    }
}

private fun formatDistance(dist: Double): String {
    return if (dist < 1) {
        ((dist * 10).roundToInt() / 10.0).toString()
    } else {
        dist.toString()
    }
}
