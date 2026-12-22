package com.tacocat.catwithumbrella.ui.weather

import com.tacocat.catwithumbrella.FakeLocations
import com.tacocat.catwithumbrella.FakeWeather
import com.tacocat.catwithumbrella.current
import com.tacocat.catwithumbrella.domain.model.Day
import com.tacocat.catwithumbrella.domain.model.Forecast
import com.tacocat.catwithumbrella.domain.usecase.ForecastInterpreter
import com.tacocat.catwithumbrella.domain.usecase.GetDayForecastsUseCase
import com.tacocat.catwithumbrella.domain.usecase.RefreshLocationUseCase
import com.tacocat.catwithumbrella.friday
import com.tacocat.catwithumbrella.saved
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {
    private val locations = FakeLocations()
    private val weather = FakeWeather()

    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = WeatherViewModel(
        locations,
        RefreshLocationUseCase(locations),
        GetDayForecastsUseCase(weather, ForecastInterpreter(friday)),
    )

    @Test
    fun savedLocationSkipsDeviceAndKeepsForecastWhenRefreshFails() = runTest {
        locations.savedLocation.value = saved
        val vm = viewModel()
        vm.onNotificationsResolved()
        runCurrent()
        val loaded = vm.uiState.value
        assertTrue(loaded.phase is WeatherPhase.Ready)
        assertEquals("Forecast city", loaded.locationName)
        assertEquals(listOf(saved), weather.requests)
        assertTrue(locations.requests.isEmpty())

        locations.fix = null
        vm.selectDay(Day.Weekend)
        vm.requestRefresh()
        runCurrent()
        assertEquals(
            loaded.copy(selectedDay = Day.Weekend, locationRefreshError = LocationRefreshError.Unavailable),
            vm.uiState.value,
        )
    }

    @Test
    fun firstLaunchWaitsForNotificationResultAndDoesNotRepeatDeniedPermission() = runTest {
        locations.foreground = false
        val vm = viewModel()
        vm.onPermissionLaunched()
        runCurrent()
        assertEquals(PermissionStep.AwaitingNotifications, vm.uiState.value.permission)
        vm.onNotificationsResolved()
        assertEquals(PermissionStep.Foreground, vm.uiState.value.permission)
        vm.onPermissionLaunched()
        vm.onLocationPermissionResult(false)
        vm.onNotificationsResolved()
        runCurrent()
        assertEquals(PermissionStep.None, vm.uiState.value.permission)
        assertEquals(LocationRefreshError.PermissionDenied, vm.uiState.value.locationRefreshError)
        assertTrue(locations.requests.isEmpty())
    }

    @Test
    fun grantedForegroundRefreshContinuesWithoutBackgroundPermission() = runTest {
        locations.foreground = false
        locations.background = false
        val vm = viewModel()
        vm.onNotificationsResolved()
        runCurrent()
        vm.onPermissionLaunched()
        locations.foreground = true
        vm.onLocationPermissionResult(true)
        assertEquals(PermissionStep.BackgroundRationale, vm.uiState.value.permission)
        vm.dismissBackgroundRationale()
        vm.requestRefresh()
        runCurrent()
        assertEquals(listOf(false), locations.requests)
        assertEquals(current, locations.savedLocation.value)
        assertTrue(vm.uiState.value.phase is WeatherPhase.Ready)
    }

    @Test
    fun showsGeocodedNameWhileLoadingAndDistinguishesForecastFailureFromLocationFailure() = runTest {
        val pending = CompletableDeferred<Forecast>()
        weather.geocoded = "Geocoded city"
        weather.response = { pending.await() }
        val vm = viewModel()
        vm.onNotificationsResolved()
        runCurrent()
        assertEquals(WeatherPhase.LoadingForecast, vm.uiState.value.phase)
        assertEquals("Geocoded city", vm.uiState.value.locationName)
        vm.requestRefresh()
        pending.completeExceptionally(IOException())
        runCurrent()
        assertEquals(WeatherPhase.ForecastUnavailable, vm.uiState.value.phase)
        assertEquals("Geocoded city", vm.uiState.value.locationName)
        assertNull(vm.uiState.value.locationRefreshError)
        assertEquals(listOf(current), weather.requests)
    }
}
