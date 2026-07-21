package com.iu.spritfinder.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iu.spritfinder.favorites.FavoriteManager
import com.iu.spritfinder.model.StationDetailDto
import com.iu.spritfinder.repository.StationRepository
import com.iu.spritfinder.ui.theme.StarYellow
import kotlinx.coroutines.launch

private enum class FuelType(val label: String) {
    DIESEL("Diesel"), E5("Benzin (E5)"), E10("Benzin (E10)")
}

@Composable
fun StationDetailScreen(
    stationId: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { StationRepository() }
    val favoriteManager = remember { FavoriteManager(context) }
    val scope = rememberCoroutineScope()

    var detail by remember { mutableStateOf<StationDetailDto?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedFuel by remember { mutableStateOf(FuelType.DIESEL) }
    var isFavorite by remember { mutableStateOf(favoriteManager.isFavorite(stationId)) }

    LaunchedEffect(stationId) {
        isLoading = true
        errorMessage = null
        try {
            detail = repository.getStationDetail(stationId)
            if (detail == null) errorMessage = "Details konnten nicht geladen werden."
        } catch (e: Exception) {
            errorMessage = "Fehler beim Laden: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Schliessen")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val d = detail ?: return@IconButton
                        if (isFavorite) {
                            favoriteManager.clearFavorite()
                        } else {
                            favoriteManager.setFavorite(d.id, d.name)
                            d.diesel?.let { favoriteManager.setLastKnownPrice(it) }
                        }
                        isFavorite = !isFavorite
                    }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = "Favorit",
                            tint = if (isFavorite) StarYellow else Color.LightGray
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                errorMessage != null -> Text(
                    errorMessage ?: "",
                    modifier = Modifier.align(Alignment.Center).padding(24.dp)
                )
                detail != null -> StationDetailContent(detail!!, selectedFuel) { selectedFuel = it }
            }
        }
    }
}

@Composable
private fun StationDetailContent(
    detail: StationDetailDto,
    selectedFuel: FuelType,
    onFuelSelected: (FuelType) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {

        // Platzhalter fuer Kartenausschnitt (echte Karte optional per Maps SDK ergaenzbar)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE5E5EA)),
            contentAlignment = Alignment.Center
        ) {
            Text("Kartenausschnitt", color = Color.Gray)
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = listOfNotNull(detail.street, detail.houseNumber).joinToString(" ") +
                    (detail.place?.let { ", $it" } ?: ""),
            color = Color.Gray
        )

        Spacer(Modifier.height(16.dp))

        TabRow(selectedTabIndex = selectedFuel.ordinal) {
            FuelType.entries.forEach { fuel ->
                Tab(
                    selected = selectedFuel == fuel,
                    onClick = { onFuelSelected(fuel) },
                    text = { Text(fuel.label) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        val price = when (selectedFuel) {
            FuelType.DIESEL -> detail.diesel
            FuelType.E5 -> detail.e5
            FuelType.E10 -> detail.e10
        }

        Text(
            text = price?.let { "%.2f €".format(it) } ?: "Preis nicht verfügbar",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = if (detail.isOpen) "Geöffnet" else "Geschlossen",
            color = if (detail.isOpen) Color(0xFF2E7D32) else Color.Red,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
