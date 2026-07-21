package com.iu.spritfinder

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.iu.spritfinder.notification.NotificationHelper
import com.iu.spritfinder.ui.StationDetailScreen
import com.iu.spritfinder.ui.StationListScreen
import com.iu.spritfinder.ui.theme.SpritFinderTheme
import com.iu.spritfinder.worker.PriceCheckWorker

class MainActivity : ComponentActivity() {

    private var hasLocationPermission by mutableStateOf(false)

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasLocationPermission = results.values.any { it }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Ergebnis wird nicht zwingend benoetigt, App funktioniert auch ohne */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        hasLocationPermission = isLocationPermissionGranted()

        NotificationHelper.createChannel(this)
        requestNotificationPermissionIfNeeded()

        // Stündlicher Hintergrund-Preischeck der Favoriten-Tankstelle
        PriceCheckWorker.schedule(applicationContext)

        setContent {
            SpritFinderTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "list") {
                    composable("list") {
                        StationListScreen(
                            hasLocationPermission = hasLocationPermission,
                            onRequestPermission = { requestLocationPermission() },
                            onStationClick = { station ->
                                navController.navigate("detail/${station.id}")
                            }
                        )
                    }
                    composable("detail/{stationId}") { backStackEntry ->
                        val stationId = backStackEntry.arguments?.getString("stationId") ?: return@composable
                        StationDetailScreen(
                            stationId = stationId,
                            onClose = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        if (!hasLocationPermission) {
            requestLocationPermission()
        }
    }

    private fun isLocationPermissionGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
