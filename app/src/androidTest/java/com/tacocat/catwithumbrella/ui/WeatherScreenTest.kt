package com.tacocat.catwithumbrella.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tacocat.catwithumbrella.Day
import com.tacocat.catwithumbrella.DayForecastUiState
import com.tacocat.catwithumbrella.WeatherCondition
import com.tacocat.catwithumbrella.WeatherUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun showsUnknownResultWhenForecastIsUnavailable() {
        composeTestRule.setContent {
            CatTheme {
                WeatherScreen(
                    state = WeatherUiState(hasLocation = true, isLoadingSavedLocation = false),
                    onDaySelected = {},
                    onLocationRefresh = {},
                )
            }
        }

        composeTestRule.onNodeWithText("NOT SURE").assertIsDisplayed()
        composeTestRule.onNodeWithText("FORECAST UNAVAILABLE").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Refresh location: Current location").assertIsDisplayed()
    }

    @Test
    fun showsLoadingScreenWhileForecastIsLoading() {
        composeTestRule.setContent {
            CatTheme {
                WeatherScreen(
                    state = WeatherUiState(hasLocation = true, isLoadingForecast = true),
                    onDaySelected = {},
                    onLocationRefresh = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Checking sky").assertIsDisplayed()
        composeTestRule.onNodeWithText("READING LOCAL FORECAST").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("NOT SURE").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("FORECAST UNAVAILABLE").assertCountEquals(0)
    }

    @Test
    fun keepsForecastLoadingScreenVisibleForAtLeastTwoSeconds() {
        composeTestRule.mainClock.autoAdvance = false
        val state = mutableStateOf(
            WeatherUiState(hasLocation = true, isLoadingForecast = true)
        )
        composeTestRule.setContent {
            CatTheme {
                WeatherScreen(
                    state = state.value,
                    onDaySelected = {},
                    onLocationRefresh = {},
                )
            }
        }

        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.onNodeWithText("Checking sky").assertIsDisplayed()

        state.value = state.value.copy(isLoadingForecast = false)
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.mainClock.advanceTimeBy(1_983L, ignoreFrameDuration = true)
        composeTestRule.onNodeWithText("Checking sky").assertIsDisplayed()

        composeTestRule.mainClock.advanceTimeBy(1L, ignoreFrameDuration = true)
        composeTestRule.mainClock.advanceTimeBy(400L, ignoreFrameDuration = true)
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("Checking sky").assertCountEquals(0)
        composeTestRule.onNodeWithText("NOT SURE").assertIsDisplayed()
    }

    @Test
    fun showsLoadingScreenWhileLocationIsLoading() {
        composeTestRule.setContent {
            CatTheme {
                WeatherScreen(
                    state = WeatherUiState(isLoadingSavedLocation = true),
                    onDaySelected = {},
                    onLocationRefresh = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Finding location").assertIsDisplayed()
        composeTestRule.onNodeWithText("GETTING YOUR LOCATION").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("NOT SURE").assertCountEquals(0)
    }

    @Test
    fun transitionsFromLocationLoadingToWeatherScreen() {
        composeTestRule.mainClock.autoAdvance = false
        val state = mutableStateOf(WeatherUiState(isLoadingSavedLocation = true))
        composeTestRule.setContent {
            CatTheme {
                WeatherScreen(
                    state = state.value,
                    onDaySelected = {},
                    onLocationRefresh = {},
                )
            }
        }

        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.onNodeWithText("Finding location").assertIsDisplayed()

        state.value = WeatherUiState(hasLocation = true, isLoadingSavedLocation = false)
        composeTestRule.mainClock.advanceTimeBy(400L, ignoreFrameDuration = true)

        composeTestRule.onNodeWithText("NOT SURE").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Finding location").assertCountEquals(0)
    }

    @Test
    fun showsAllDaysAndSelectsTheMatchingForecast() {
        var refreshRequested = false
        composeTestRule.setContent {
            CatTheme {
                var state by remember {
                    mutableStateOf(
                        WeatherUiState(
                            hasLocation = true,
                            locationName = "San Francisco",
                            isLoadingSavedLocation = false,
                            dayForecasts = mapOf(
                                Day.Today to DayForecastUiState(true, WeatherCondition.Rain),
                                Day.Tomorrow to DayForecastUiState(false, WeatherCondition.StrongWind),
                                Day.Weekend to DayForecastUiState(false, WeatherCondition.Snow),
                            ),
                        )
                    )
                }
                WeatherScreen(
                    state = state,
                    onDaySelected = { state = state.copy(selectedDay = it) },
                    onLocationRefresh = { refreshRequested = true },
                )
            }
        }

        composeTestRule.onNodeWithText("today").assertIsDisplayed()
        composeTestRule.onNodeWithText("tomorrow").assertIsDisplayed()
        composeTestRule.onNodeWithText("weekend").assertIsDisplayed()
        composeTestRule.onNodeWithText("San Francisco").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("RAIN EXPECTED").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("GUSTS").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("SNOW EXPECTED").assertIsDisplayed()

        composeTestRule.onNodeWithText("tomorrow").performClick()
        composeTestRule.onNodeWithText("Tomorrow").assertIsDisplayed()
        composeTestRule.onNodeWithText("NO").assertIsDisplayed()
        composeTestRule.onNodeWithText("GUSTS").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Refresh location: San Francisco").performClick()
        assertTrue(refreshRequested)
    }
}
