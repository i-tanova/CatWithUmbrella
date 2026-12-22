package com.tacocat.catwithumbrella.domain.usecase

import com.tacocat.catwithumbrella.data.weather.WeatherRepository
import com.tacocat.catwithumbrella.domain.model.Day
import javax.inject.Inject

class CheckRainTomorrowUseCase @Inject constructor(
    private val refreshLocation: RefreshLocationUseCase,
    private val weather: WeatherRepository,
    private val interpreter: ForecastInterpreter,
) {
    suspend operator fun invoke(): Boolean {
        val location = refreshLocation(background = true) ?: return false
        return interpreter.byDay(weather.forecast(location)).getValue(Day.Tomorrow).rainExpected == true
    }
}
