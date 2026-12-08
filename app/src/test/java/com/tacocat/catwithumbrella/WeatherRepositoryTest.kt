package com.tacocat.catwithumbrella

import com.google.gson.Gson
import com.tacocat.catwithumbrella.networking.Weather
import com.tacocat.catwithumbrella.networking.WeatherInfo
import com.tacocat.catwithumbrella.networking.WeatherResponse
import com.tacocat.catwithumbrella.networking.Wind
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherRepositoryTest {

    @Test
    fun parsesWeatherConditionAndWindFromForecastResponse() {
        val response = Gson().fromJson(
            """{"city":{"name":"San Francisco"},"list":[{"dt":1,"weather":[{"id":601,"main":"Snow","description":"light snow"}],"wind":{"speed":7.2,"gust":11.2}}]}""",
            WeatherResponse::class.java,
        )

        assertEquals("San Francisco", response.city?.name)
        val entry = response.list.orEmpty().single()
        assertEquals("Snow", entry.weather?.firstOrNull()?.main)
        assertEquals(7.2, entry.wind?.speed ?: 0.0, 0.0)
        assertEquals(11.2, entry.wind?.gust ?: 0.0, 0.0)
    }

    @Test
    fun conditionMapsClearCloudsSnowAndStrongWind() {
        val today = Calendar.getInstance().timeInMillis / 1000

        assertEquals(
            WeatherCondition.Sunny,
            WeatherRepository.condition(listOf(entry(today, "Clear")), Day.Today),
        )
        assertEquals(
            WeatherCondition.Cloudy,
            WeatherRepository.condition(listOf(entry(today, "Clouds")), Day.Today),
        )
        assertEquals(
            WeatherCondition.Snow,
            WeatherRepository.condition(listOf(entry(today, "Snow")), Day.Today),
        )
        assertEquals(
            WeatherCondition.StrongWind,
            WeatherRepository.condition(
                listOf(entry(today, "Clouds").copy(wind = Wind(gust = 10.8))),
                Day.Today,
            ),
        )
    }

    @Test
    fun precipitationConditionsCountAsRain() {
        val today = Calendar.getInstance().timeInMillis / 1000

        assertTrue(WeatherRepository.willRain(listOf(entry(today, "Drizzle")), Day.Today) == true)
        assertTrue(WeatherRepository.willRain(listOf(entry(today, "Thunderstorm")), Day.Today) == true)
    }

    private fun entry(timestamp: Long, main: String) =
        WeatherInfo(dt = timestamp, weather = listOf(Weather(main = main)))
}
