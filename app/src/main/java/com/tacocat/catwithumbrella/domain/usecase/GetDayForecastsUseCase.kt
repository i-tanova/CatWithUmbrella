package com.tacocat.catwithumbrella.domain.usecase

import com.tacocat.catwithumbrella.data.weather.WeatherRepository
import com.tacocat.catwithumbrella.domain.model.Day
import com.tacocat.catwithumbrella.domain.model.DayForecast
import com.tacocat.catwithumbrella.domain.model.Location
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber

sealed interface ForecastUpdate {
    data class Loading(val city: String?) : ForecastUpdate
    data class Available(val city: String?, val days: Map<Day, DayForecast>) : ForecastUpdate
    data class Unavailable(val city: String?) : ForecastUpdate
}

class GetDayForecastsUseCase @Inject constructor(
    private val weather: WeatherRepository,
    private val interpreter: ForecastInterpreter,
) {
    operator fun invoke(location: Location): Flow<ForecastUpdate> = flow {
        val name = weather.cityName(location)
        emit(ForecastUpdate.Loading(name))
        val forecast = try {
            weather.forecast(location)
        } catch (e: IOException) {
            Timber.w("Forecast request failed: %s", e.javaClass.simpleName)
            emit(ForecastUpdate.Unavailable(name))
            return@flow
        }
        val city = name ?: forecast.city
        Timber.d("Forecast loaded: %d entries", forecast.entries.size)
        if (forecast.entries.isEmpty()) {
            emit(ForecastUpdate.Unavailable(city))
        } else {
            emit(ForecastUpdate.Available(city, interpreter.byDay(forecast)))
        }
    }
}
