package com.tacocat.catwithumbrella.ui.weather

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tacocat.catwithumbrella.domain.model.Day
import com.tacocat.catwithumbrella.ui.components.BackgroundLocationRationaleDialog
import com.tacocat.catwithumbrella.ui.theme.CatTheme

@Composable
fun WeatherRoute(viewModel: WeatherViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    WeatherRouteContent(
        state = state,
        onDaySelected = viewModel::selectDay,
        onLocationRefresh = viewModel::requestRefresh,
        onPermissionLaunched = viewModel::onPermissionLaunched,
        onNotificationsResolved = viewModel::onNotificationsResolved,
        onLocationPermissionResult = viewModel::onLocationPermissionResult,
        onDismissRationale = viewModel::dismissBackgroundRationale,
    )
}

@Composable
internal fun WeatherRouteContent(
    state: WeatherUiState,
    onDaySelected: (Day) -> Unit,
    onLocationRefresh: () -> Unit,
    onPermissionLaunched: () -> Unit,
    onNotificationsResolved: () -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onDismissRationale: () -> Unit,
) {
    val context = LocalContext.current
    val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onNotificationsResolved()
    }
    val location = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        onLocationPermissionResult(it.values.any { granted -> granted })
    }
    val background = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}

    LaunchedEffect(state.permission) {
        when (state.permission) {
            PermissionStep.Notifications -> {
                if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS,
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    onPermissionLaunched()
                    notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    onNotificationsResolved()
                }
            }
            PermissionStep.Foreground -> {
                onPermissionLaunched()
                location.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            }
            else -> Unit
        }
    }

    WeatherScreen(state, onDaySelected, onLocationRefresh)
    if (state.permission == PermissionStep.BackgroundRationale) {
        BackgroundLocationRationaleDialog(
            onDismiss = onDismissRationale,
            onContinue = {
                onDismissRationale()
                if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
                    background.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                } else {
                    settings.launch(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                    )
                }
            },
        )
    }
}

@PreviewLightDark
@Composable
private fun WeatherRoutePreview() {
    CatTheme {
        WeatherRouteContent(
            state = WeatherUiState(phase = WeatherPhase.ResolvingLocation, permission = PermissionStep.BackgroundRationale),
            onDaySelected = {},
            onLocationRefresh = {},
            onPermissionLaunched = {},
            onNotificationsResolved = {},
            onLocationPermissionResult = {},
            onDismissRationale = {},
        )
    }
}
