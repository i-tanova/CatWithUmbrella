package com.tacocat.catwithumbrella.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.tacocat.catwithumbrella.BuildConfig
import com.tacocat.catwithumbrella.Day
import com.tacocat.catwithumbrella.DayForecastUiState
import com.tacocat.catwithumbrella.LocationRefreshError
import com.tacocat.catwithumbrella.R
import com.tacocat.catwithumbrella.WeatherCondition
import com.tacocat.catwithumbrella.WeatherUiState
import timber.log.Timber

private const val MIN_DROPS_LOADING_SCREEN_DURATION_NANOS = 2_000_000_000L
private const val SCREEN_TRANSITION_DURATION_MILLIS = 350

@Composable
fun WeatherScreen(
    state: WeatherUiState,
    onDaySelected: (Day) -> Unit,
    onLocationRefresh: () -> Unit,
) {
    val showDropsLoadingScreen = remember { mutableStateOf(false) }
    val dropsLoadingStartedAtNanos = remember { mutableLongStateOf(0L) }

    LaunchedEffect(state) {
        if (BuildConfig.DEBUG) {
            Timber.tag("WeatherScreen").d(
                "State changed: hasLocation=%s, hasLocationName=%s, selectedDay=%s, hasForecast=%s, " +
                    "isLoadingForecast=%s, isRefreshingLocation=%s, refreshError=%s",
                state.hasLocation,
                state.locationName != null,
                state.selectedDay,
                state.dayForecasts != null,
                state.isLoadingForecast,
                state.isRefreshingLocation,
                state.locationRefreshError,
            )
        }
    }

    LaunchedEffect(state.isLoadingForecast) {
        if (state.isLoadingForecast) {
            showDropsLoadingScreen.value = true
            dropsLoadingStartedAtNanos.longValue = withFrameNanos { it }
        } else if (showDropsLoadingScreen.value) {
            val nowNanos = withFrameNanos { it }
            val elapsedNanos = nowNanos - dropsLoadingStartedAtNanos.longValue
            val remainingNanos = MIN_DROPS_LOADING_SCREEN_DURATION_NANOS - elapsedNanos
            if (remainingNanos > 0) {
                delay((remainingNanos + 999_999L) / 1_000_000L)
            }
            showDropsLoadingScreen.value = false
        }
    }

    val screenMode = when {
        state.isLoadingForecast || showDropsLoadingScreen.value -> WeatherScreenMode.ForecastLoading
        !state.hasLocation || state.isLoadingSavedLocation || state.isRefreshingLocation ->
            WeatherScreenMode.LocationLoading
        else -> WeatherScreenMode.Weather
    }

    AnimatedContent(
        targetState = screenMode,
        transitionSpec = {
            (
                fadeIn(tween(SCREEN_TRANSITION_DURATION_MILLIS)) +
                    slideInVertically(
                        animationSpec = tween(SCREEN_TRANSITION_DURATION_MILLIS),
                        initialOffsetY = { height -> height / 24 },
                    )
                ) togetherWith fadeOut(tween(SCREEN_TRANSITION_DURATION_MILLIS))
        },
        label = "weather screen transition",
    ) { targetMode ->
        when (targetMode) {
            WeatherScreenMode.ForecastLoading -> {
                DropsLoadingScreen(locationName = state.locationName)
            }

            WeatherScreenMode.LocationLoading -> {
                LocationLoadingScreen(
                    isLoadingSavedLocation = state.isLoadingSavedLocation,
                    isRefreshingLocation = state.isRefreshingLocation,
                    locationRefreshError = state.locationRefreshError,
                    onRefreshLocation = onLocationRefresh,
                )
            }

            WeatherScreenMode.Weather -> {
                WeatherContent(state, onDaySelected, onLocationRefresh)
            }
        }
    }
}

private enum class WeatherScreenMode {
    ForecastLoading,
    LocationLoading,
    Weather,
}

@Composable
private fun WeatherContent(
    state: WeatherUiState,
    onDaySelected: (Day) -> Unit,
    onLocationRefresh: () -> Unit,
) {
    val selectedForecast = state.dayForecasts?.get(state.selectedDay)
    val isRaining = selectedForecast?.rainExpected
    val selectedCondition = selectedForecast?.condition

    Surface(modifier = Modifier.fillMaxSize(), color = ScreenBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(56.dp))
            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(6.dp),
                color = ScreenBackground,
                border = BorderStroke(1.dp, DividerColor),
            ) {
                Image(
                    painter = painterResource(R.drawable.umbrella_app_icon),
                    contentDescription = stringResource(R.string.app_icon_description),
                    modifier = Modifier.padding(8.dp),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.do_i_need_umbrella),
                color = SecondaryTextColor,
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(state.selectedDay.label),
                color = SecondaryTextColor,
                fontSize = 24.sp,
            )
            Text(
                text = stringResource(
                    when (isRaining) {
                        true -> R.string.answer_yes
                        false -> R.string.answer_no
                        null -> R.string.answer_not_sure
                    }
                ),
                color = MainTextColor,
                fontSize = 60.sp,
                lineHeight = 68.sp,
            )
            Text(
                text = stringResource(
                    when {
                        isRaining == true -> R.string.condition_rain_expected
                        state.dayForecasts == null -> R.string.forecast_unavailable
                        selectedCondition == null -> R.string.forecast_unavailable
                        else -> selectedCondition.label
                    }
                ),
                color = SecondaryTextColor,
                fontSize = 14.sp,
            )

            Spacer(modifier = Modifier.height(40.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = DividerColor)
                Day.entries.forEach { day ->
                    DayForecastRow(
                        day = day,
                        forecast = state.dayForecasts?.get(day),
                        selected = state.selectedDay == day,
                        onClick = { onDaySelected(day) },
                    )
                    HorizontalDivider(color = DividerColor)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            LocationRefreshControl(
                label = state.locationName ?: stringResource(R.string.current_location),
                isRefreshing = state.isRefreshingLocation,
                enabled = !state.isLoadingSavedLocation && !state.isLoadingForecast,
                onClick = onLocationRefresh,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            state.locationRefreshError?.let { error ->
                Text(
                    text = stringResource(
                        when (error) {
                            LocationRefreshError.PermissionDenied -> R.string.location_permission_denied
                            LocationRefreshError.Unavailable -> R.string.location_unavailable
                        }
                    ),
                    color = SecondaryTextColor,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun DayForecastRow(
    day: Day,
    forecast: DayForecastUiState?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val condition = forecast?.condition ?: WeatherCondition.Cloudy
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .background(if (selected) SelectedRowBackground else ScreenBackground)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(day.rowLabel),
            color = SecondaryTextColor,
            fontSize = 18.sp,
        )
        WeatherConditionIcon(condition = condition)
    }
}

@Preview
@Composable
private fun WeatherScreenPreview() {
    CatTheme {
        WeatherScreen(
            WeatherUiState(
                hasLocation = true,
                locationName = "San Francisco",
                selectedDay = Day.Weekend,
                dayForecasts = mapOf(
                    Day.Today to DayForecastUiState(false, WeatherCondition.Sunny),
                    Day.Tomorrow to DayForecastUiState(false, WeatherCondition.Cloudy),
                    Day.Weekend to DayForecastUiState(true, WeatherCondition.Rain),
                ),
            ),
            onDaySelected = {},
            onLocationRefresh = {},
        )
    }
}

private val Day.label: Int
    get() = when (this) {
        Day.Today -> R.string.day_today
        Day.Tomorrow -> R.string.day_tomorrow
        Day.Weekend -> R.string.day_weekend
    }

private val Day.rowLabel: Int
    get() = when (this) {
        Day.Today -> R.string.day_today_lowercase
        Day.Tomorrow -> R.string.day_tomorrow_lowercase
        Day.Weekend -> R.string.day_weekend_lowercase
    }

private val WeatherCondition.label: Int
    get() = when (this) {
        WeatherCondition.Sunny -> R.string.condition_clear_sky
        WeatherCondition.Cloudy -> R.string.condition_overcast
        WeatherCondition.Rain -> R.string.condition_rain_expected
        WeatherCondition.Snow -> R.string.condition_snow_expected
        WeatherCondition.StrongWind -> R.string.condition_gusts
    }
