package com.tacocat.catwithumbrella.data.weather

import com.tacocat.catwithumbrella.domain.model.Forecast
import com.tacocat.catwithumbrella.domain.model.Location
import javax.inject.Inject

interface WeatherRepository {
    suspend fun cityName(location: Location): String?
    suspend fun forecast(location: Location): Forecast
}

class DefaultWeatherRepository @Inject constructor(
    private val geocoder: GeocoderDataSource,
    private val remote: WeatherRemoteDataSource,
) : WeatherRepository {
    override suspend fun cityName(location: Location) = geocoder.cityName(location)
    override suspend fun forecast(location: Location) = remote.forecast(location)
}
