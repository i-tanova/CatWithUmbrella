package com.tacocat.catwithumbrella.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tacocat.catwithumbrella.data.location.LocationRepository
import com.tacocat.catwithumbrella.domain.model.Day
import com.tacocat.catwithumbrella.domain.model.Location
import com.tacocat.catwithumbrella.domain.usecase.ForecastUpdate
import com.tacocat.catwithumbrella.domain.usecase.GetDayForecastsUseCase
import com.tacocat.catwithumbrella.domain.usecase.RefreshLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val locations: LocationRepository,
    private val refreshLocation: RefreshLocationUseCase,
    private val getDayForecasts: GetDayForecastsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = try {
                locations.savedLocation.first()
            } catch (e: IOException) {
                Timber.w("Could not read saved location")
                locationFailed(WeatherPhase.NeedsLocation, LocationRefreshError.Unavailable)
                return@launch
            }
            if (saved != null) {
                loadForecast(saved)
            } else {
                _uiState.update { it.copy(phase = WeatherPhase.NeedsLocation) }
                requestRefresh()
            }
        }
    }

    fun selectDay(day: Day) {
        _uiState.update { it.copy(selectedDay = day) }
    }

    fun onPermissionLaunched() {
        _uiState.update {
            when (it.permission) {
                PermissionStep.Notifications -> it.copy(permission = PermissionStep.AwaitingNotifications)
                PermissionStep.Foreground -> it.copy(permission = PermissionStep.AwaitingForeground)
                else -> it
            }
        }
    }

    fun onNotificationsResolved() {
        if (uiState.value.permission !in listOf(PermissionStep.Notifications, PermissionStep.AwaitingNotifications)) return
        _uiState.update { it.copy(permission = PermissionStep.None) }
        val state = uiState.value
        if (state.phase == WeatherPhase.NeedsLocation && state.locationRefreshError == null) {
            requestRefresh()
        }
    }

    fun requestRefresh() {
        val state = uiState.value
        if (state.permission != PermissionStep.None) return
        when (state.phase) {
            WeatherPhase.NeedsLocation, WeatherPhase.ForecastUnavailable, is WeatherPhase.Ready -> {
                if (locations.hasForegroundPermission()) {
                    resolveLocation()
                } else {
                    _uiState.update { it.copy(permission = PermissionStep.Foreground) }
                }
            }
            else -> Timber.d("Refresh skipped while loading")
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (uiState.value.permission != PermissionStep.AwaitingForeground) return
        Timber.d("Foreground location permission granted=%s", granted)
        if (granted) {
            resolveLocation()
        } else {
            _uiState.update {
                it.copy(permission = PermissionStep.None, locationRefreshError = LocationRefreshError.PermissionDenied)
            }
        }
    }

    fun dismissBackgroundRationale() {
        _uiState.update { it.copy(permission = PermissionStep.None) }
    }

    private fun resolveLocation() {
        val previous = uiState.value.phase
        val permission = if (locations.hasBackgroundPermission()) {
            PermissionStep.None
        } else {
            PermissionStep.BackgroundRationale
        }
        _uiState.update {
            it.copy(phase = WeatherPhase.ResolvingLocation, locationRefreshError = null, permission = permission)
        }
        viewModelScope.launch {
            Timber.d("Location refresh started")
            val location = try {
                refreshLocation()
            } catch (e: IOException) {
                Timber.w("Could not save location")
                null
            }
            if (location == null) {
                locationFailed(previous, LocationRefreshError.Unavailable)
            } else {
                loadForecast(location)
            }
        }
    }

    private fun locationFailed(previous: WeatherPhase, error: LocationRefreshError) {
        Timber.w("Location refresh failed: %s", error)
        _uiState.update { it.copy(phase = previous, locationRefreshError = error) }
    }

    private suspend fun loadForecast(location: Location) {
        _uiState.update { it.copy(phase = WeatherPhase.LoadingForecast, locationName = null) }
        getDayForecasts(location).collect { update ->
            _uiState.update { state ->
                when (update) {
                    is ForecastUpdate.Loading -> state.copy(locationName = update.city)
                    is ForecastUpdate.Available -> state.copy(
                        phase = WeatherPhase.Ready(update.days),
                        locationName = update.city,
                    )
                    is ForecastUpdate.Unavailable -> state.copy(
                        phase = WeatherPhase.ForecastUnavailable,
                        locationName = update.city,
                    )
                }
            }
        }
    }
}
