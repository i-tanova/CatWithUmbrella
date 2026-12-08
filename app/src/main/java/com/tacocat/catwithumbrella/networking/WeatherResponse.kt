package com.tacocat.catwithumbrella.networking

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("list") val list: List<WeatherInfo>? = null,
    @SerializedName("city") val city: ForecastCity? = null,
)

data class ForecastCity(
    @SerializedName("name") val name: String? = null,
)

data class WeatherInfo(
    @SerializedName("dt") val dt: Long = 0,
    @SerializedName("weather") val weather: List<Weather>? = null,
    @SerializedName("dt_txt") val dtTxt: String? = null,
    @SerializedName("wind") val wind: Wind? = null,
) {
    val isRain: Boolean
        get() = weather?.firstOrNull()?.main?.let {
            it.equals("Rain", ignoreCase = true) ||
                it.equals("Drizzle", ignoreCase = true) ||
                it.equals("Thunderstorm", ignoreCase = true)
        } == true
}

data class Weather(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("main") val main: String? = null,
    @SerializedName("description") val description: String? = null,
)

data class Wind(
    @SerializedName("speed") val speed: Double? = null,
    @SerializedName("gust") val gust: Double? = null,
)
