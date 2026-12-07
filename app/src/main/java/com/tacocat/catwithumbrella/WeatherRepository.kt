package com.tacocat.catwithumbrella

import com.tacocat.catwithumbrella.networking.ApiClient
import com.tacocat.catwithumbrella.networking.WeatherInfo
import java.util.Calendar

enum class Day { Today, Tomorrow, Weekend }

enum class WeatherCondition(val priority: Int) {
    Sunny(0),
    Cloudy(1),
    StrongWind(2),
    Snow(3),
    Rain(4),
}

object WeatherRepository {

    private const val STRONG_WIND_SPEED_METERS_PER_SECOND = 10.8

    suspend fun forecast(lat: Double, lng: Double): List<WeatherInfo> =
        ApiClient.weatherApi.getWeather("metric", lat, lng, Constants.API_KEY).list.orEmpty()

    private fun Long.toCalendar() = Calendar.getInstance().also { it.timeInMillis = this * 1000 }

    private fun sameDay(a: Calendar, b: Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    /** Returns true/false, or null when the forecast has no data for the requested day. */
    fun willRain(forecast: List<WeatherInfo>, day: Day): Boolean? {
        val entries = entriesForDay(forecast, day)
        // Today keeps the original behaviour: no entries means "NO".
        if (entries.isEmpty()) return if (day == Day.Today) false else null
        return entries.any { it.isRain }
    }

    fun condition(forecast: List<WeatherInfo>, day: Day): WeatherCondition? =
        entriesForDay(forecast, day)
            .map { it.weatherCondition() }
            .groupingBy { it }
            .eachCount()
            .maxWithOrNull(compareBy<Map.Entry<WeatherCondition, Int>>({ it.value }, { it.key.priority }))
            ?.key

    private fun entriesForDay(forecast: List<WeatherInfo>, day: Day): List<WeatherInfo> {
        val target = Calendar.getInstance()
        return when (day) {
            Day.Today -> forecast.filter { sameDay(it.dt.toCalendar(), target) }
            Day.Tomorrow -> {
                target.add(Calendar.DATE, 1)
                forecast.filter { sameDay(it.dt.toCalendar(), target) }
            }
            Day.Weekend -> forecast.filter {
                it.dt.toCalendar().get(Calendar.DAY_OF_WEEK) in listOf(Calendar.SATURDAY, Calendar.SUNDAY)
            }
        }
    }

    private fun WeatherInfo.weatherCondition(): WeatherCondition {
        val main = weather?.firstOrNull()?.main
        return when {
            main.equalsWeather("Rain", "Drizzle", "Thunderstorm") -> WeatherCondition.Rain
            main.equalsWeather("Snow") -> WeatherCondition.Snow
            listOfNotNull(wind?.speed, wind?.gust)
                .maxOrNull()
                ?.let { it >= STRONG_WIND_SPEED_METERS_PER_SECOND } == true -> WeatherCondition.StrongWind
            main.equalsWeather("Clear") -> WeatherCondition.Sunny
            else -> WeatherCondition.Cloudy
        }
    }

    private fun String?.equalsWeather(vararg values: String): Boolean =
        values.any { equals(it, ignoreCase = true) }
}
