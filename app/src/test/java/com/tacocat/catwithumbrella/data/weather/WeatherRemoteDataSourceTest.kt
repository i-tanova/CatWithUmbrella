package com.tacocat.catwithumbrella.data.weather

import com.google.gson.Gson
import com.tacocat.catwithumbrella.data.network.ApiInterface
import com.tacocat.catwithumbrella.data.network.WeatherResponse
import com.tacocat.catwithumbrella.domain.model.Location
import com.tacocat.catwithumbrella.domain.model.WeatherCondition
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherRemoteDataSourceTest {
    @Test(expected = IOException::class)
    fun malformedIntervalIsNotInterpretedAsDryWeather() = runTest {
        val api = object : ApiInterface {
            override suspend fun getWeather(units: String, lat: Double, lng: Double, apiKey: String) =
                Gson().fromJson("""{"list":[{}]}""", WeatherResponse::class.java)
        }
        WeatherRemoteDataSource(api, "").forecast(Location(0.0, 0.0))
    }

    @Test
    fun mapsNetworkConditionsAndWindWithoutExposingTheResponse() = runTest {
        val json = """
            {"city":{"name":"San Francisco"},"list":[
                {"dt":1,"weather":[{"main":"Snow"}],"wind":{"speed":7.2,"gust":11.2}},
                {"dt":2,"weather":[{"main":"Clear"}]},
                {"dt":3,"weather":[{"main":"Clouds"}]},
                {"dt":4,"weather":[{"main":"Clear"}],"wind":{"gust":10.8}},
                {"dt":5,"weather":[{"main":"Drizzle"}]},
                {"dt":6,"weather":[{"main":"Thunderstorm"}]},
                {"dt":7,"weather":[{"main":"RAIN"}],"wind":{"speed":12}}
            ]}
        """.trimIndent()
        val api = object : ApiInterface {
            override suspend fun getWeather(units: String, lat: Double, lng: Double, apiKey: String) =
                Gson().fromJson(json, WeatherResponse::class.java)
        }
        val forecast = WeatherRemoteDataSource(api, "").forecast(Location(0.0, 0.0))

        assertEquals("San Francisco", forecast.city)
        assertEquals(Instant.ofEpochSecond(1), forecast.entries.first().time)
        assertEquals(
            listOf(
                WeatherCondition.Snow, WeatherCondition.Sunny, WeatherCondition.Cloudy,
                WeatherCondition.StrongWind, WeatherCondition.Rain, WeatherCondition.Rain, WeatherCondition.Rain,
            ),
            forecast.entries.map { it.condition },
        )
    }
}
