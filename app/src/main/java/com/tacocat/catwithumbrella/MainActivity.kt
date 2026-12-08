package com.tacocat.catwithumbrella

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tacocat.catwithumbrella.ui.BackgroundLocationRationaleDialog
import com.tacocat.catwithumbrella.ui.CatTheme
import com.tacocat.catwithumbrella.ui.WeatherScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatTheme {
                val viewModel: WeatherViewModel = viewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                var showBackgroundLocationRationale by remember { mutableStateOf(false) }
                var notificationPermissionResolved by remember { mutableStateOf(false) }
                var automaticLocationRequestStarted by remember { mutableStateOf(false) }

                fun showBackgroundLocationRationaleIfNeeded() {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                        !LocationRepository.hasBackgroundLocationPermission(this@MainActivity)
                    ) {
                        showBackgroundLocationRationale = true
                    }
                }

                val locationPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    if (permissions.values.any { it }) {
                        viewModel.refreshLocation()
                        showBackgroundLocationRationaleIfNeeded()
                    } else {
                        viewModel.onLocationPermissionDenied()
                    }
                }
                val backgroundLocationPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) {}
                val backgroundLocationSettingsLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) {}
                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) {
                    notificationPermissionResolved = true
                }

                fun refreshLocation() {
                    if (LocationRepository.hasLocationPermission(this@MainActivity)) {
                        viewModel.refreshLocation()
                        showBackgroundLocationRationaleIfNeeded()
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            )
                        )
                    }
                }

                LaunchedEffect(Unit) {
                    viewModel.loadSavedLocation()
                    if (Build.VERSION.SDK_INT >= 33 &&
                        ContextCompat.checkSelfPermission(
                            this@MainActivity,
                            Manifest.permission.POST_NOTIFICATIONS,
                        ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        notificationPermissionResolved = true
                    }
                }

                LaunchedEffect(
                    state.isLoadingSavedLocation,
                    state.hasLocation,
                    notificationPermissionResolved,
                ) {
                    if (
                        notificationPermissionResolved &&
                        !state.isLoadingSavedLocation &&
                        !state.hasLocation &&
                        !automaticLocationRequestStarted
                    ) {
                        automaticLocationRequestStarted = true
                        refreshLocation()
                    }
                }

                WeatherScreen(
                    state = state,
                    onDaySelected = viewModel::selectDay,
                    onLocationRefresh = ::refreshLocation,
                )

                if (showBackgroundLocationRationale) {
                    BackgroundLocationRationaleDialog(
                        onDismiss = { showBackgroundLocationRationale = false },
                        onContinue = {
                            showBackgroundLocationRationale = false
                            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
                                backgroundLocationPermissionLauncher.launch(
                                    Manifest.permission.ACCESS_BACKGROUND_LOCATION
                                )
                            } else {
                                backgroundLocationSettingsLauncher.launch(
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", packageName, null)
                                    }
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}
