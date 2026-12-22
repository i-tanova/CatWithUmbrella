package com.tacocat.catwithumbrella.ui.weather

import com.tacocat.catwithumbrella.domain.model.Day
import com.tacocat.catwithumbrella.domain.model.DayForecast

data class WeatherUiState(
    val phase: WeatherPhase = WeatherPhase.LoadingSavedLocation,
    val locationName: String? = null,
    val selectedDay: Day = Day.Today,
    val locationRefreshError: LocationRefreshError? = null,
    val permission: PermissionStep = PermissionStep.Notifications,
)

sealed interface WeatherPhase {
    data object LoadingSavedLocation : WeatherPhase
    data object NeedsLocation : WeatherPhase
    data object ResolvingLocation : WeatherPhase
    data object LoadingForecast : WeatherPhase
    data class Ready(val days: Map<Day, DayForecast>) : WeatherPhase
    data object ForecastUnavailable : WeatherPhase
}

enum class LocationRefreshError { PermissionDenied, Unavailable }

enum class PermissionStep {
    Notifications, AwaitingNotifications, Foreground, AwaitingForeground, BackgroundRationale, None,
}
