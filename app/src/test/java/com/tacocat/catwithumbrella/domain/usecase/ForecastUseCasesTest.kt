package com.tacocat.catwithumbrella.domain.usecase

import com.tacocat.catwithumbrella.FakeLocations
import com.tacocat.catwithumbrella.FakeWeather
import com.tacocat.catwithumbrella.current
import com.tacocat.catwithumbrella.domain.model.Day
import com.tacocat.catwithumbrella.domain.model.DayForecast
import com.tacocat.catwithumbrella.domain.model.Forecast
import com.tacocat.catwithumbrella.domain.model.ForecastEntry
import com.tacocat.catwithumbrella.domain.model.ResolvedLocation
import com.tacocat.catwithumbrella.domain.model.WeatherCondition
import com.tacocat.catwithumbrella.friday
import com.tacocat.catwithumbrella.saved
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastUseCasesTest {
    private val locations = FakeLocations(saved)
    private val weather = FakeWeather()
    private val refresh = RefreshLocationUseCase(locations)
    private val checkRain = CheckRainTomorrowUseCase(refresh, weather, ForecastInterpreter(friday))

    @Test
    fun groupsByLocalDayAndKeepsRainSeparateFromDominantCondition() {
        val interpreter = ForecastInterpreter(friday.withZone(ZoneId.of("Europe/Amsterdam")))
        val days = interpreter.byDay(
            Forecast(
                null,
                listOf(
                    ForecastEntry(Instant.parse("2026-12-18T23:00:00Z"), WeatherCondition.Cloudy),
                    ForecastEntry(Instant.parse("2026-12-19T02:00:00Z"), WeatherCondition.Rain),
                    ForecastEntry(Instant.parse("2026-12-20T02:00:00Z"), WeatherCondition.Cloudy),
                ),
            ),
        )
        assertEquals(DayForecast(false, null), days[Day.Today])
        assertEquals(DayForecast(true, WeatherCondition.Rain), days[Day.Tomorrow])
        assertEquals(DayForecast(true, WeatherCondition.Cloudy), days[Day.Weekend])
    }

    @Test
    fun backgroundWithoutPermissionUsesSavedLocationAndDoesNotOverwriteIt() = runTest {
        locations.background = false
        assertTrue(checkRain())
        assertEquals(listOf(saved), weather.requests)
        assertEquals(saved, locations.savedLocation.value)
        locations.savedLocation.value = null
        assertFalse(checkRain())
        assertEquals(1, weather.requests.size)
    }

    @Test
    fun onlyForegroundRefreshPersistsLastKnownFix() = runTest {
        locations.fix = ResolvedLocation(current, isFresh = false)
        assertTrue(checkRain())
        assertEquals(listOf(current), weather.requests)
        assertEquals(saved, locations.savedLocation.value)
        assertEquals(current, refresh())
        assertEquals(current, locations.savedLocation.value)
        assertEquals(listOf(true, false), locations.requests)
    }

    @Test
    fun backgroundSavesFreshFixButDoesNotNotifyForRainOnlyToday() = runTest {
        weather.response = { Forecast(null, listOf(ForecastEntry(friday.instant(), WeatherCondition.Rain))) }
        assertFalse(checkRain())
        assertEquals(current, locations.savedLocation.value)
    }
}
