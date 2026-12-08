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
        if (_state.value.isLoadingSavedLocation || _state.value.isRefreshingLocation) return

        viewModelScope.launch {
            _state.update { it.copy(isRefreshingLocation = true, locationRefreshError = null) }
            try {
                val context = getApplication<Application>()
                val location = LocationRepository.freshLocation(context)
                if (location == null) {
                    _state.update { it.copy(locationRefreshError = LocationRefreshError.Unavailable) }
                    return@launch
                }

                LocationRepository.saveLastLocation(context, location)
                _state.update {
                    it.copy(
                        hasLocation = true,
                        locationName = null,
                        dayForecasts = null,
                        locationRefreshError = null,
                    )
                }
                loadForecast(location)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Failed to refresh location and forecast")
                _state.update { it.copy(locationRefreshError = LocationRefreshError.Unavailable) }
            } finally {
                _state.update { it.copy(isRefreshingLocation = false) }
            }
        }
    }

    fun onLocationPermissionDenied() {
        _state.update { it.copy(locationRefreshError = LocationRefreshError.PermissionDenied) }
    }

    private suspend fun loadForecast(location: SavedLocation) {
        val context = getApplication<Application>()
        val locationName = WeatherRepository.cityName(context, location.latitude, location.longitude)
        val forecast = WeatherRepository.forecast(location.latitude, location.longitude)
        Timber.d("Forecast loaded: %d entries", forecast.size)
        val dayForecasts = Day.entries.associateWith { day ->
            DayForecastUiState(
                rainExpected = forecast.takeIf { it.isNotEmpty() }
                    ?.let { WeatherRepository.willRain(it, day) },
                condition = WeatherRepository.condition(forecast, day),
            )
        }
        _state.update {
            it.copy(
                locationName = locationName,
                dayForecasts = dayForecasts,
            )
        }
    }
}
