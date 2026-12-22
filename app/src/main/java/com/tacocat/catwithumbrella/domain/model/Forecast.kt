package com.tacocat.catwithumbrella.domain.model

import java.time.Instant

enum class Day { Today, Tomorrow, Weekend }

enum class WeatherCondition(val priority: Int) {
    Sunny(0), Cloudy(1), StrongWind(2), Snow(3), Rain(4),
}

data class ForecastEntry(val time: Instant, val condition: WeatherCondition)

data class Forecast(val city: String?, val entries: List<ForecastEntry>)

data class DayForecast(val rainExpected: Boolean?, val condition: WeatherCondition?)
