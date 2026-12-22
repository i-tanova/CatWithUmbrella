package com.tacocat.catwithumbrella.data.weather

import com.google.gson.JsonParseException
import com.tacocat.catwithumbrella.data.network.ApiInterface
import com.tacocat.catwithumbrella.data.network.WeatherInfo
import com.tacocat.catwithumbrella.domain.model.Forecast
import com.tacocat.catwithumbrella.domain.model.ForecastEntry
import com.tacocat.catwithumbrella.domain.model.Location
import com.tacocat.catwithumbrella.domain.model.WeatherCondition
import java.io.IOException
import java.time.DateTimeException
import java.time.Instant
import retrofit2.HttpException

class WeatherRemoteDataSource(
    private val api: ApiInterface,
    private val apiKey: String,
) {
    suspend fun forecast(location: Location): Forecast {
        return try {
            val response = api.getWeather("metric", location.latitude, location.longitude, apiKey)
                ?: throw IOException("Missing forecast response")
            Forecast(
                city = response.city?.name?.takeIf(String::isNotBlank),
                entries = response.list.orEmpty().map { entry ->
                    val timestamp = entry?.dt ?: throw IOException("Missing forecast timestamp")
                    ForecastEntry(Instant.ofEpochSecond(timestamp), entry.condition())
                },
            )
        } catch (e: HttpException) {
            throw IOException("Forecast HTTP error ${e.code()}", e)
        } catch (e: JsonParseException) {
            throw IOException("Invalid forecast response", e)
        } catch (e: DateTimeException) {
            throw IOException("Invalid forecast timestamp", e)
        }
    }
}

private const val STRONG_WIND_METERS_PER_SECOND = 10.8

private fun WeatherInfo.condition(): WeatherCondition {
    val main = weather?.firstOrNull()?.main?.lowercase()
    return when {
        main == "rain" || main == "drizzle" || main == "thunderstorm" -> WeatherCondition.Rain
        main == "snow" -> WeatherCondition.Snow
        maxOf(wind?.speed ?: 0.0, wind?.gust ?: 0.0) >= STRONG_WIND_METERS_PER_SECOND ->
            WeatherCondition.StrongWind
        main == "clear" -> WeatherCondition.Sunny
        else -> WeatherCondition.Cloudy
    }
}
