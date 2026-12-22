package com.tacocat.catwithumbrella.domain.usecase

import com.tacocat.catwithumbrella.domain.model.Day
import com.tacocat.catwithumbrella.domain.model.DayForecast
import com.tacocat.catwithumbrella.domain.model.Forecast
import com.tacocat.catwithumbrella.domain.model.WeatherCondition
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject

class ForecastInterpreter @Inject constructor(private val clock: Clock) {
    fun byDay(forecast: Forecast): Map<Day, DayForecast> {
        val today = LocalDate.now(clock)
        val dates = forecast.entries.groupBy { it.time.atZone(clock.zone).toLocalDate() }
        return Day.entries.associateWith { day ->
            val entries = when (day) {
                Day.Today -> dates[today].orEmpty()
                Day.Tomorrow -> dates[today.plusDays(1)].orEmpty()
                Day.Weekend -> dates.filterKeys {
                    it.dayOfWeek == DayOfWeek.SATURDAY || it.dayOfWeek == DayOfWeek.SUNDAY
                }.values.flatten()
            }
            val counts = entries.groupingBy { it.condition }.eachCount()
            val dominant = counts.maxWithOrNull(
                compareBy<Map.Entry<WeatherCondition, Int>>({ it.value }, { it.key.priority }),
            )?.key
            // A nonempty forecast with no intervals left today still means "NO" for today.
            val rain = when {
                entries.isNotEmpty() -> WeatherCondition.Rain in counts
                day == Day.Today && forecast.entries.isNotEmpty() -> false
                else -> null
            }
            DayForecast(rain, dominant)
        }
    }
}
