package com.tacocat.catwithumbrella

import com.tacocat.catwithumbrella.data.location.LocationRepository
import com.tacocat.catwithumbrella.data.weather.WeatherRepository
import com.tacocat.catwithumbrella.domain.model.Forecast
import com.tacocat.catwithumbrella.domain.model.ForecastEntry
import com.tacocat.catwithumbrella.domain.model.Location
import com.tacocat.catwithumbrella.domain.model.ResolvedLocation
import com.tacocat.catwithumbrella.domain.model.WeatherCondition
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.MutableStateFlow

val friday: Clock = Clock.fixed(Instant.parse("2026-12-18T12:00:00Z"), ZoneOffset.UTC)
val saved = Location(1.0, 2.0)
val current = Location(3.0, 4.0)

class FakeLocations(initial: Location? = null) : LocationRepository {
    override val savedLocation = MutableStateFlow(initial)
    var foreground = true
    var background = true
    var fix: ResolvedLocation? = ResolvedLocation(current, isFresh = true)
    val requests = mutableListOf<Boolean>()

    override fun hasForegroundPermission() = foreground
    override fun hasBackgroundPermission() = background
    override suspend fun currentLocation(requireBackground: Boolean): ResolvedLocation? {
        requests.add(requireBackground)
        return fix.takeIf { foreground && (!requireBackground || background) }
    }

    override suspend fun save(location: Location) {
        savedLocation.value = location
    }
}

class FakeWeather : WeatherRepository {
    var geocoded: String? = null
    val requests = mutableListOf<Location>()
    var response: suspend () -> Forecast = {
        Forecast("Forecast city", listOf(ForecastEntry(friday.instant().plusSeconds(86400), WeatherCondition.Rain)))
    }

    override suspend fun cityName(location: Location) = geocoded
    override suspend fun forecast(location: Location): Forecast {
        requests.add(location)
        return response()
    }
}
