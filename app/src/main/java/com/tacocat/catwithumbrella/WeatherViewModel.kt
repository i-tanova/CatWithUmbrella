package com.tacocat.catwithumbrella

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import timber.log.Timber

data class WeatherUiState(
    val hasLocation: Boolean = false,
    val locationName: String? = null,
    val selectedDay: Day = Day.Today,
    val dayForecasts: Map<Day, DayForecastUiState>? = null,
    val isLoadingForecast: Boolean = false,
    val isLoadingSavedLocation: Boolean = false,
    val isRefreshingLocation: Boolean = false,
    val locationRefreshError: LocationRefreshError? = null,
)

data class DayForecastUiState(
    val rainExpected: Boolean?,
    val condition: WeatherCondition?,
)

enum class LocationRefreshError {
    PermissionDenied,
    Unavailable,
}

class WeatherViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(WeatherUiState(isLoadingSavedLocation = true))
    val state: StateFlow<WeatherUiState> = _state.asStateFlow()

    private var savedLocationLoadStarted = false

    fun selectDay(day: Day) {
        _state.update { it.copy(selectedDay = day) }
    }

    fun loadSavedLocation() {
        if (savedLocationLoadStarted) return
        savedLocationLoadStarted = true

        viewModelScope.launch {
            try {
                val location = LocationRepository.lastLocation(getApplication())
                if (location != null) {
                    _state.update { it.copy(hasLocation = true) }
                    loadForecast(location)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Failed to load saved location")
            } finally {
                _state.update { it.copy(isLoadingSavedLocation = false) }
            }
        }
    }

    fun refreshLocation() {
        val currentState = _state.value
        if (currentState.isLoadingSavedLocation) {
            logRefresh("Skipped: saved location is still loading")
            return
        }
        if (currentState.isRefreshingLocation) {
            logRefresh("Skipped: refresh already in progress")
            return
        }
        if (currentState.isLoadingForecast) {
            logRefresh("Skipped: forecast is still loading")
            return
        }

        logRefresh("Started")
        viewModelScope.launch {
            _state.update { it.copy(isRefreshingLocation = true, locationRefreshError = null) }
            try {
                val context = getApplication<Application>()
                logRefresh("Requesting fresh location")
                val resolvedLocation = LocationRepository.currentLocation(context)
                if (resolvedLocation == null) {
                    logRefresh("No current or last-known location available")
                    _state.update { it.copy(locationRefreshError = LocationRefreshError.Unavailable) }
                    return@launch
                }

                val location = resolvedLocation.location
                logRefresh(if (resolvedLocation.isFresh) "Fresh location received" else "Using last-known location")
                LocationRepository.saveLastLocation(context, location)
                logRefresh("Location saved; loading forecast")
                _state.update {
                    it.copy(
                        hasLocation = true,
                        locationName = null,
                        dayForecasts = null,
                        isLoadingForecast = true,
                        isRefreshingLocation = false,
                        locationRefreshError = null,
                    )
                }
                loadForecast(location)
                logRefresh("Forecast refresh completed")
            } catch (e: CancellationException) {
                logRefresh("Cancelled")
                throw e
            } catch (e: Exception) {
                logRefresh("Failed: ${e.javaClass.simpleName}")
                _state.update { it.copy(locationRefreshError = LocationRefreshError.Unavailable) }
            } finally {
                _state.update { it.copy(isRefreshingLocation = false) }
                logRefresh("Finished")
            }
        }
    }

    fun onLocationPermissionDenied() {
        _state.update { it.copy(locationRefreshError = LocationRefreshError.PermissionDenied) }
    }

    private suspend fun loadForecast(location: SavedLocation) {
        _state.update { it.copy(isLoadingForecast = true) }
        try {
            val context = getApplication<Application>()
            val geocodedLocationName = WeatherRepository.cityName(context, location.latitude, location.longitude)
                ?.takeIf(String::isNotBlank)
            _state.update { it.copy(locationName = geocodedLocationName) }

            val response = WeatherRepository.forecastResponse(location.latitude, location.longitude)
            val locationName = geocodedLocationName
                ?: response.city?.name?.takeIf(String::isNotBlank)
            _state.update { it.copy(locationName = locationName) }
            val forecast = response.list.orEmpty()
            Timber.d("Forecast loaded: %d entries", forecast.size)
            val dayForecasts = Day.entries.associateWith { day ->
                DayForecastUiState(
                    rainExpected = forecast.takeIf { it.isNotEmpty() }
                        ?.let { WeatherRepository.willRain(it, day) },
                    condition = WeatherRepository.condition(forecast, day),
                )
            }
            _state.update { it.copy(dayForecasts = dayForecasts) }
        } finally {
            _state.update { it.copy(isLoadingForecast = false) }
        }
    }

    private fun logRefresh(message: String) {
        if (BuildConfig.DEBUG) {
            Timber.tag("WeatherViewModel").d("refreshLocation: %s", message)
        }
    }
}
