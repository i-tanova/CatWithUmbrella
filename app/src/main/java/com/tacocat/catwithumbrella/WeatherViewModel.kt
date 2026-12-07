package com.tacocat.catwithumbrella

import android.annotation.SuppressLint
import android.app.Application
import android.location.Geocoder
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Locale

data class WeatherUiState(
    val hasLocation: Boolean = false,
    val locationName: String? = null,
    val selectedDay: Day = Day.Today,
    val dayForecasts: Map<Day, DayForecastUiState>? = null,
)

data class DayForecastUiState(
    val rainExpected: Boolean?,
    val condition: WeatherCondition?,
)

class WeatherViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(WeatherUiState())
    val state: StateFlow<WeatherUiState> = _state.asStateFlow()

    private var loading = false

    fun selectDay(day: Day) {
        _state.update { it.copy(selectedDay = day) }
    }

    @SuppressLint("MissingPermission")
    fun load() {
        if (loading || _state.value.dayForecasts != null) return
        loading = true
        viewModelScope.launch {
            try {
                val client = LocationServices.getFusedLocationProviderClient(getApplication<Application>())
                val request = CurrentLocationRequest.Builder().setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY).build()
                Timber.d("Requesting location")
                val location = client.getCurrentLocation(request, null).await()
                    ?: client.lastLocation.await()
                if (location == null) {
                    Timber.w("No location available; set a location in the emulator or enable device location")
                    return@launch
                }
                Timber.d("Location: %s,%s", location.latitude, location.longitude)
                _state.value = _state.value.copy(hasLocation = true)
                _state.value = _state.value.copy(locationName = locationName(location))
                val forecast = WeatherRepository.forecast(location.latitude, location.longitude)
                Timber.d("Forecast loaded: %d entries", forecast.size)
                val dayForecasts = Day.entries.associateWith { day ->
                    DayForecastUiState(
                        rainExpected = forecast.takeIf { it.isNotEmpty() }
                            ?.let { WeatherRepository.willRain(it, day) },
                        condition = WeatherRepository.condition(forecast, day),
                    )
                }
                _state.value = _state.value.copy(dayForecasts = dayForecasts)
            } catch (e: Exception) {
                Timber.e(e, "Failed to load weather")
            } finally {
                loading = false
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun locationName(location: Location): String? = withContext(Dispatchers.IO) {
        try {
            val address = Geocoder(getApplication(), Locale.getDefault())
                .getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()
            address?.getAddressLine(0)?.split(",")?.takeLast(2)?.joinToString(",")?.trim()
        } catch (e: Exception) {
            Timber.e(e, "Geocoding failed")
            null
        }
    }
}
